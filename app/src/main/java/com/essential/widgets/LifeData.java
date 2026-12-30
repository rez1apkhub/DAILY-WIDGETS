package com.essential.widgets;

import android.Manifest;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.app.usage.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.*;
import android.os.Build;
import android.provider.CalendarContract;
import org.json.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Local private settings; external data cached only after explicit permission/refresh. */
final class LifeData {
    static final String P="life.";
    static final String CHANNEL="daily_events";
    static final String REFRESH="com.essential.widgets.LIFE_REFRESH";
    static final DateTimeFormatter DT=DateTimeFormatter.ofPattern("dd.MM HH:mm",Locale.ENGLISH);
    static final DateTimeFormatter HM=DateTimeFormatter.ofPattern("HH:mm",Locale.ENGLISH);
    static String get(Context c,String key,String fallback){return Base.prefs(c).getString(P+key,fallback);}
    static int integer(Context c,String key,int fallback,int min,int max){try{return Math.max(min,Math.min(max,Integer.parseInt(get(c,key,""+fallback))));}catch(Exception e){return fallback;}}
    static long lng(Context c,String key,long fallback){try{return Long.parseLong(get(c,key,""+fallback));}catch(Exception e){return fallback;}}
    static boolean bool(Context c,String key){return "true".equals(get(c,key,"false"));}
    static void put(Context c,String key,Object val){Base.prefs(c).edit().putString(P+key,String.valueOf(val)).apply();}
    static JSONObject obj(String raw){try{return new JSONObject(raw);}catch(Exception e){return new JSONObject();}}
    static JSONArray list(Context c,String key){try{return new JSONArray(get(c,key,"[]"));}catch(Exception e){return new JSONArray();}}
    static void list(Context c,String key,JSONArray values){put(c,key,values.toString());}
    static JSONObject entry(String title){JSONObject j=new JSONObject();try{j.put("id",UUID.randomUUID().toString());j.put("title",title);}catch(Exception ignored){}return j;}
    static JSONObject field(JSONObject j,String k,Object v){try{j.put(k,v);}catch(Exception ignored){}return j;}
    static void add(Context c,String key,JSONObject j){JSONArray a=list(c,key);if(a.length()>=200)throw new IllegalStateException("Maximum 200 entries");a.put(j);list(c,key,a);}
    static void remove(Context c,String key,int index){JSONArray a=list(c,key);if(index>=0&&index<a.length()){a.remove(index);list(c,key,a);}}
    static List<JSONObject> records(Context c,String key){
        ArrayList<JSONObject> out=new ArrayList<>();JSONArray a=list(c,key);
        for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);if(j!=null)out.add(j);}return out;
    }
    static List<JSONObject> timed(Context c,String key){
        List<JSONObject> out=records(c,key);out.sort(Comparator.comparingLong(j->j.optLong("at",Long.MAX_VALUE)));return out;
    }
    static String dateTime(long ms){return Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(DT);}
    static boolean permission(Context c,String p){return c.checkSelfPermission(p)==PackageManager.PERMISSION_GRANTED;}
    static LifeLogic.Shift shift(Context c,ZonedDateTime now){
        try{return LifeLogic.shift(now,LocalTime.parse(get(c,"shiftStart","07:00")),LocalTime.parse(get(c,"shiftEnd","15:00")));}
        catch(Exception e){return LifeLogic.shift(now,LocalTime.of(7,0),LocalTime.of(15,0));}
    }
    static long focusDuration(Context c,boolean rest){return integer(c,rest?"focusBreakMin":"focusWorkMin",rest?5:25,1,180)*60000L;}
    static boolean focusRest(Context c){return bool(c,"focusRest");}
    static long focusEnd(Context c){return lng(c,"focusEnd",0);}
    static long focusRemaining(Context c,long now){
        long end=focusEnd(c);return end>0?Math.max(0,end-now):Math.max(0,lng(c,"focusRemaining",focusDuration(c,focusRest(c))));
    }
    static void finishFocus(Context c,long now){
        long end=focusEnd(c);
        if(end>0&&end<=now){
            boolean rest=focusRest(c);
            Base.prefs(c).edit().putString(P+"focusEnd","0").putString(P+"focusRest",String.valueOf(!rest)).putString(P+"focusRemaining",String.valueOf(focusDuration(c,!rest))).apply();
            notify(c,110,rest?"Break finished":"Focus session complete",rest?"Ready for work":"Time for a break");
        }
    }
    static void focus(Context c,int action){
        long now=System.currentTimeMillis();finishFocus(c,now);
        if(action==2){Base.prefs(c).edit().putString(P+"focusEnd","0").putString(P+"focusRest","false").putString(P+"focusRemaining",String.valueOf(focusDuration(c,false))).apply();}
        else if(action==1){long left=focusRemaining(c,now);Base.prefs(c).edit().putString(P+"focusEnd","0").putString(P+"focusRemaining",Long.toString(left)).apply();}
        else if(focusEnd(c)<=0){long left=focusRemaining(c,now);if(left<=0)left=focusDuration(c,focusRest(c));put(c,"focusEnd",now+left);}
    }
    static void notify(Context c,int id,String title,String body){
        if(Build.VERSION.SDK_INT>=33&&!permission(c,Manifest.permission.POST_NOTIFICATIONS))return;
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(nm==null)return;
        nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Daily Widgets reminders",NotificationManager.IMPORTANCE_DEFAULT));
        Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(title).setContentText(body).setContentIntent(Base.openApp(c)).setAutoCancel(true).build();
        try{nm.notify(id,n);}catch(SecurityException ignored){}
    }
    static void processDue(Context c){
        long now=System.currentTimeMillis();finishFocus(c,now);
        JSONArray reminders=list(c,"reminders");boolean changed=false;
        for(int i=0;i<reminders.length();i++){
            JSONObject j=reminders.optJSONObject(i);if(j==null||j.optBoolean("notified")||j.optLong("at",Long.MAX_VALUE)>now)continue;
            notify(c,j.optString("id").hashCode(),j.optString("title"),"Scheduled reminder • "+dateTime(j.optLong("at")));
            field(j,"notified",true);changed=true;
        }
        if(changed)list(c,"reminders",reminders);
    }
    static boolean installed(Context c,Class<?> type){
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,type)).length>0;
    }
    static void schedule(Context c){
        long now=System.currentTimeMillis();ZonedDateTime z=ZonedDateTime.now();
        long when=z.toLocalDate().plusDays(1).atStartOfDay(z.getZone()).toInstant().toEpochMilli()+2000;
        boolean needed=focusEnd(c)>0;
        if(focusEnd(c)>now)when=Math.min(when,focusEnd(c)+1000);
        for(JSONObject j:records(c,"reminders"))if(!j.optBoolean("notified")&&j.optLong("at",0)>now){needed=true;when=Math.min(when,j.optLong("at")+1000);}
        if(installed(c,LifeWidgets.ShiftCard.class)||installed(c,LifeWidgets.ComposerCard.class)){
            needed=true;when=Math.min(when,shift(c,z).nextBoundary.toInstant().toEpochMilli()+1000);
        }
        for(Class<? extends Base> type:LifeWidgets.TYPES)needed|=installed(c,type);
        if(installed(c,LifeWidgets.RamadanCard.class)||installed(c,LifeWidgets.ComposerCard.class)){
            try{
                String[] v=PrayerSettingsActivity.read(c);
                ZonedDateTime local=ZonedDateTime.now(ZoneId.of(v[3]));
                for(int day=0;day<=1;day++){
                    LocalDate date=local.toLocalDate().plusDays(day);
                    for(int minute:PrayerSettingsActivity.times(v,date)){
                        long boundary=date.atStartOfDay(local.getZone()).plusMinutes(minute).toInstant().toEpochMilli()+1000;
                        if(boundary>now)when=Math.min(when,boundary);
                    }
                }
            }catch(Exception ignored){}
        }
        if(installed(c,LifeWidgets.AgendaCard.class)){
            for(JSONObject j:records(c,"agendaCache"))for(String k:new String[]{"at","end"}){
                long boundary=j.optLong(k,0)+1000;if(boundary>now)when=Math.min(when,boundary);
            }
        }
        if(installed(c,LifeWidgets.AlarmCard.class)){
            try{AlarmManager.AlarmClockInfo next=LifeWidgets.alarm(c);if(next!=null&&next.getTriggerTime()>now)when=Math.min(when,next.getTriggerTime()+1000);}catch(Exception ignored){}
        }
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(am==null)return;
        PendingIntent pi=PendingIntent.getBroadcast(c,83,new Intent(c,LifeWidgets.Refresh.class).setAction(REFRESH),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        if(!needed){am.cancel(pi);return;}
        when=Math.max(now+1000,when);
        try{if(Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms()){am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);return;}}catch(SecurityException ignored){}
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);
    }
    static void agenda(Context c){
        if(!permission(c,Manifest.permission.READ_CALENDAR)){put(c,"agendaStatus","Calendar access required");put(c,"agendaCache","[]");return;}
        JSONArray data=new JSONArray();long now=System.currentTimeMillis();
        ZonedDateTime z=ZonedDateTime.now();long start=z.toLocalDate().atStartOfDay(z.getZone()).toInstant().toEpochMilli(),end=z.toLocalDate().plusDays(2).atStartOfDay(z.getZone()).toInstant().toEpochMilli();
        Uri.Builder builder=CalendarContract.Instances.CONTENT_URI.buildUpon();ContentUris.appendId(builder,start);ContentUris.appendId(builder,end);
        try(Cursor q=c.getContentResolver().query(builder.build(),new String[]{"title","begin","end","allDay","event_id"},null,null,"begin ASC")){
            if(q==null)throw new IOException("Calendar unavailable");
            while(q.moveToNext()&&data.length()<30){
                long a=q.getLong(1),b=q.getLong(2);if(b<now)continue;
                JSONObject j=entry(q.getString(0)==null?"Calendar event":q.getString(0));field(j,"at",a);field(j,"end",b);field(j,"all",q.getInt(3)!=0);data.put(j);
            }
            put(c,"agendaCache",data.toString());put(c,"agendaStatus","");put(c,"agendaUpdated",now);
        }catch(Exception e){put(c,"agendaStatus","Calendar unavailable");put(c,"agendaCache","[]");}
    }
    static boolean usageAllowed(Context c){
        AppOpsManager a=(AppOpsManager)c.getSystemService(Context.APP_OPS_SERVICE);
        if(a==null)return false;
        try{return a.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;}catch(Exception e){return false;}
    }
    static long bytes(NetworkStatsManager m,int type,long start,long end){
        try{NetworkStats.Bucket b=m.querySummaryForDevice(type,null,start,end);return b==null?-1:Math.max(0,b.getRxBytes()+b.getTxBytes());}catch(Exception e){return -1;}
    }
    static void usage(Context c){
        if(!usageAllowed(c)){put(c,"usageError","Usage access required");return;}
        try{
            NetworkStatsManager m=(NetworkStatsManager)c.getSystemService(Context.NETWORK_STATS_SERVICE);
            ZonedDateTime z=ZonedDateTime.now();long now=System.currentTimeMillis(),day=z.toLocalDate().atStartOfDay(z.getZone()).toInstant().toEpochMilli(),month=z.toLocalDate().withDayOfMonth(1).atStartOfDay(z.getZone()).toInstant().toEpochMilli();
            long md=bytes(m,ConnectivityManager.TYPE_MOBILE,day,now),wd=bytes(m,ConnectivityManager.TYPE_WIFI,day,now),mm=bytes(m,ConnectivityManager.TYPE_MOBILE,month,now),wm=bytes(m,ConnectivityManager.TYPE_WIFI,month,now);
            if(md<0&&wd<0)throw new IOException("Stats unavailable");
            Base.prefs(c).edit().putString(P+"mobileDay",""+md).putString(P+"wifiDay",""+wd).putString(P+"mobileMonth",""+mm).putString(P+"wifiMonth",""+wm).putString(P+"usageError","").putString(P+"usageUpdated",""+now).apply();
        }catch(Exception e){put(c,"usageError","Device counters unavailable");}
    }
    static String usageValue(Context c,String key){long value=lng(c,key,-1);return value<0?"—":LifeLogic.size(value);}
    static void rates(Context c)throws Exception{
        HttpURLConnection hc=(HttpURLConnection)new URL("https://open.er-api.com/v6/latest/BDT").openConnection();
        hc.setConnectTimeout(7000);hc.setReadTimeout(7000);hc.setRequestProperty("Accept","application/json");
        try{if(hc.getResponseCode()!=200)throw new IOException("HTTP "+hc.getResponseCode());
            StringBuilder sb=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(hc.getInputStream(),"UTF-8"))){String l;while((l=r.readLine())!=null){sb.append(l);if(sb.length()>100000)throw new IOException("Response too large");}}
            JSONObject j=new JSONObject(sb.toString());if(!"success".equals(j.optString("result")))throw new IOException("No rates");
            JSONObject all=j.getJSONObject("rates"),save=new JSONObject();save.put("BDT",1.0);
            for(String sym:new String[]{"USD","SAR","EUR"}){double val=all.getDouble(sym);if(!Double.isFinite(val)||val<=0)throw new IOException("Invalid rate");save.put(sym,val);}
            put(c,"rates",save.toString());put(c,"rateUpdated",j.optLong("time_last_update_unix",System.currentTimeMillis()/1000)*1000);
        }finally{hc.disconnect();}
    }
    static String converted(Context c){
        JSONObject r=obj(get(c,"rates","{}"));String base=get(c,"rateBase","BDT");double amount;
        try{amount=Double.parseDouble(get(c,"rateAmount","1000"));if(!Double.isFinite(amount)||amount<0)throw new Exception();double b=r.getDouble(base);StringBuilder out=new StringBuilder();for(String code:new String[]{"BDT","USD","SAR","EUR"})if(!base.equals(code))out.append(code).append("  ").append(LifeLogic.money(amount/b*r.getDouble(code))).append("\n");return out.toString().trim();}
        catch(Exception e){return "Refresh to load exchange rates";}
    }
    static String habitKey(int index,LocalDate d){return "habit."+index+"."+d;}
    static int habitCount(Context c,LocalDate d){int n=0;for(int i=0;i<3;i++)if(bool(c,habitKey(i,d)))n++;return n;}
    static int streak(Context c,LocalDate d){int n=0;if(habitCount(c,d)<3)d=d.minusDays(1);while(n<366&&habitCount(c,d)==3){n++;d=d.minusDays(1);}return n;}
    static String habitName(Context c,int i){return get(c,"habitName"+i,new String[]{"Read","Exercise","Plan tomorrow"}[i]);}
    private LifeData(){}
}
