package com.essential.widgets;

import android.Manifest;
import android.app.*;
import android.app.admin.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.*;
import android.hardware.*;
import android.net.Uri;
import android.os.*;
import android.provider.AlarmClock;
import android.view.View;
import android.widget.RemoteViews;
import org.json.*;
import java.time.*;
import java.time.chrono.HijrahDate;
import java.time.temporal.ChronoField;
import java.util.*;
import com.google.zxing.*;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;

/** Native glass widgets. All private data stays in Android app storage. */
public final class LifeWidgets {
    static final Class<? extends Base>[] TYPES=new Class[]{LockCard.class,ShiftCard.class,AgendaCard.class,ReminderCard.class,RamadanCard.class,SunCard.class,QiblaCard.class,FaithCard.class,FocusCard.class,ContactsCard.class,HabitCard.class,AlarmCard.class,UsageCard.class,StepsCard.class,QrCard.class,CurrencyCard.class,BirthdayCard.class,BillCard.class,ComposerCard.class,StopwatchCard.class,TimerCard.class,ProgressCard.class};
    static final String[] KEYS={"lock","shift","agenda","reminders","ramadan","sun","qibla","faith","focus","contacts","habit","alarm","usage","steps","qr","currency","birthdays","bills","composer","stopwatch","timer","progress"};
    static final String[] LABELS={"One Touch Screen Lock","Office Duty / Shift","Daily Agenda","Smart Reminders","Ramadan Sehri & Iftar","Sunrise & Sunset","Qibla Direction","Daily Quran & Hadith","Focus Timer","Quick Contacts","Habit Tracker","Smart Alarm","Data Usage","Daily Steps","QR Card","Currency Converter","Birthday & Anniversary","Bill Tracker","Smart Widget Composer","Live Stopwatch","Quick Timer","Day Progress"};
    static final String ACTION="com.essential.widgets.LIFE_ACTION";
    static final int FLAGS=PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE;
    static final int GREEN=0xff2bff7e;
    static String get(Context c,String k,String d){return LifeData.get(c,k,d);}
    static String label(String key){int i=Arrays.asList(KEYS).indexOf(key);return i<0?"Widget settings":LABELS[i];}
    static Intent config(Context c,String key,int id){return new Intent(c,LifeSettings.class).putExtra("kind",key).putExtra("widgetId",id).setData(Uri.parse("dailywidgets://settings/"+key+"/"+id));}
    static PendingIntent settings(Context c,String key,int id){return PendingIntent.getActivity(c,0,config(c,key,id),FLAGS);}
    static void update(Context c){for(Class<? extends Base> t:TYPES)Base.refresh(c,t);LifeData.schedule(c);}
    static boolean installed(Context c,Class<?> t){return LifeData.installed(c,t);}
    static void work(Context c,boolean cached){if(!StepService.running&&LifeData.bool(c,"stepTracking"))LifeData.put(c,"stepTracking",false);LifeData.processDue(c);if(cached){if(installed(c,AgendaCard.class))LifeData.agenda(c);if(installed(c,UsageCard.class))LifeData.usage(c);}update(c);}
    public static class Refresh extends BroadcastReceiver{
        @Override public void onReceive(Context c,Intent i){PendingResult p=goAsync();new Thread(()->{try{if(AlarmEngine.isReschedule(i.getAction()))AlarmEngine.reschedule(c,i.getAction());work(c,true);}finally{p.finish();}}).start();}
    }
    static class State{
        String main="",sub="",body="",foot="";long end,elapsed;boolean countUp;int progress=-1;Bitmap image;float size=23;
        String[] buttons=new String[3];PendingIntent[] intents=new PendingIntent[3];
        State(String m,String s){main=m;sub=s;}
        State body(String s){body=s;return this;} State foot(String s){foot=s;return this;}
        State timer(long e){end=e;return this;} State btn(int i,String s){buttons[i]=s;return this;}
    }
    public abstract static class Card extends Base{
        abstract String key();abstract State content(Context c);
        void action(Context c,int i){}
        @Override RemoteViews build(Context c,int w,int h){
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_life);State s;
            try{s=content(c);}catch(Exception ex){s=new State("Unavailable","Tap to check settings");}
            int color=setting(c,widgetId,"textColor",GREEN);
            float scale=Math.max(.55f,Math.min(1.2f,Math.min(w/200f,h/145f)));
            s.size*=bounded(c,widgetId,"fontSize",22,12,32)/22f;
            String title=label(key());v.setTextViewText(R.id.life_title,title);
            v.setTextColor(R.id.life_main,color);v.setTextColor(R.id.life_timer,color);
            for(int id:new int[]{R.id.life_main,R.id.life_timer})v.setTextViewTextSize(id,2,s.size*scale);
            for(int id:new int[]{R.id.life_title,R.id.life_sub,R.id.life_body,R.id.life_foot})v.setTextViewTextSize(id,2,(id==R.id.life_foot?9:id==R.id.life_body?11:12)*scale);
            set(v,R.id.life_main,(s.countUp||s.end>System.currentTimeMillis())?"":s.main);set(v,R.id.life_sub,s.sub);set(v,R.id.life_body,s.body);set(v,R.id.life_foot,s.foot);
            boolean running=s.countUp||s.end>System.currentTimeMillis();v.setViewVisibility(R.id.life_timer,running?View.VISIBLE:View.GONE);
            if(running){v.setChronometerCountDown(R.id.life_timer,!s.countUp);v.setChronometer(R.id.life_timer,s.countUp?SystemClock.elapsedRealtime()-s.elapsed:SystemClock.elapsedRealtime()+s.end-System.currentTimeMillis(),null,true);}
            v.setViewVisibility(R.id.life_image,s.image==null?View.GONE:View.VISIBLE);if(s.image!=null)v.setImageViewBitmap(R.id.life_image,s.image);
            v.setViewVisibility(R.id.life_progress,s.progress<0?View.GONE:View.VISIBLE);if(s.progress>=0)v.setProgressBar(R.id.life_progress,100,Math.min(100,s.progress),false);
            boolean any=false;int[] ids={R.id.life_button0,R.id.life_button1,R.id.life_button2};
            for(int id:ids)v.setTextViewTextSize(id,2,Math.max(7f,10f*scale));
            for(int i=0;i<3;i++){set(v,ids[i],s.buttons[i]);if(s.buttons[i]!=null){any=true;v.setOnClickPendingIntent(ids[i],s.intents[i]==null?tap(c,ACTION,i):s.intents[i]);}}
            v.setViewVisibility(R.id.life_buttons,any?View.VISIBLE:View.GONE);v.setOnClickPendingIntent(R.id.root,settings(c,key(),widgetId));return v;
        }
        static void set(RemoteViews v,int id,String s){boolean show=s!=null&&!s.isEmpty();v.setViewVisibility(id,show?View.VISIBLE:View.GONE);if(show)v.setTextViewText(id,s);}
        @Override public void onReceive(Context c,Intent i){
            if(ACTION.equals(i.getAction())){action(c,i.getIntExtra("index",0));LifeData.processDue(c);Base.refresh(c,getClass());Base.refresh(c,ComposerCard.class);LifeData.schedule(c);return;}super.onReceive(c,i);
        }
        @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){
            LifeData.processDue(c);super.onUpdate(c,m,ids);LifeData.schedule(c);
            if(key().equals("agenda")||key().equals("usage")){PendingResult p=goAsync();new Thread(()->{try{if(key().equals("agenda"))LifeData.agenda(c);else LifeData.usage(c);Base.refresh(c,getClass());}finally{p.finish();}}).start();}
        }
        @Override public void onDisabled(Context c){LifeData.schedule(c);}
    }
    public static class LockAdmin extends DeviceAdminReceiver{
        @Override public void onEnabled(Context c,Intent i){Base.refresh(c,LockCard.class);}
        @Override public void onDisabled(Context c,Intent i){Base.refresh(c,LockCard.class);}
    }
    static ComponentName admin(Context c){return new ComponentName(c,LockAdmin.class);}
    static boolean adminEnabled(Context c){DevicePolicyManager d=(DevicePolicyManager)c.getSystemService(Context.DEVICE_POLICY_SERVICE);return d!=null&&d.isAdminActive(admin(c));}
    public static class LockCard extends Base{
        @Override RemoteViews build(Context c,int w,int h){
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_lock);
            // Geometrically centered icon in a square canvas. Thin soft halo, crisp solid core.
            Bitmap b=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(b);
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            Path shackle=new Path();shackle.moveTo(64,86);shackle.lineTo(64,65);shackle.cubicTo(64,23,128,23,128,65);shackle.lineTo(128,86);
            for(int pass=0;pass<2;pass++){
                p.setColor(pass==0?0x662bff7e:0xff2bff7e);p.setStrokeWidth(pass==0?12:7.5f);
                if(pass==0)p.setShadowLayer(5,0,0,0x882bff7e);else p.clearShadowLayer();
                cv.drawPath(shackle,p);cv.drawRoundRect(43,83,149,151,13,13,p);
            }
            p.setStyle(Paint.Style.FILL);p.setColor(0xffb1ffd0);p.clearShadowLayer();cv.drawCircle(96,108,6,p);cv.drawRoundRect(93,109,99,126,3,3,p);
            v.setImageViewBitmap(R.id.lock_icon,b);
            v.setContentDescription(R.id.lock_icon,LockAccess.ready(c)?"Lock screen":"Set up screen lock");
            // A user-initiated Activity pending intent can display setup if permission is missing.
            PendingIntent click=PendingIntent.getActivity(c,381,new Intent(c,ShortcutActivity.class).setAction("com.essential.widgets.LOCK_NOW").putExtra("code",12),FLAGS);
            v.setOnClickPendingIntent(R.id.lock_icon,click);v.setOnClickPendingIntent(R.id.root,click);return v;
        }
        @Override void draw(Context c,AppWidgetManager m,int id){
            widgetId=id;Bundle o=m.getAppWidgetOptions(id);
            int w=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,48),h=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,48);
            int side=Math.max(32,Math.min(w>0?w:48,h>0?h:48));
            RemoteViews v=build(c,side,side);v.setImageViewBitmap(R.id.bg,background(c,id,side,side));m.updateAppWidget(id,v);
        }
        @Override public void onReceive(Context c,Intent i){
            // Old pre-update home-screen PendingIntents must never silently use secure Device Admin.
            if(ACTION.equals(i.getAction())){
                if(!LockAccess.lock(c))android.widget.Toast.makeText(c,"Tap the refreshed lock widget to set up Screen Lock.",android.widget.Toast.LENGTH_LONG).show();
                Base.refresh(c,LockCard.class);return;
            }
            super.onReceive(c,i);
        }
    }
    public static class ShiftCard extends Card{
        String key(){return "shift";}
        State content(Context c){LifeLogic.Shift s=LifeData.shift(c,ZonedDateTime.now());return new State("",get(c,"shiftName","Office duty")+" • "+s.start.format(LifeData.HM)+" – "+s.end.format(LifeData.HM)).timer(s.nextBoundary.toInstant().toEpochMilli()).body(s.active?"Duty ends in":"Next duty starts in").foot(s.active?"ON DUTY":"OFF DUTY");}
    }
    public static class AgendaCard extends Card{
        String key(){return "agenda";}
        State content(Context c){
            if(!LifeData.permission(c,Manifest.permission.READ_CALENDAR))return new State("Connect calendar","Tap to grant access");
            List<JSONObject> list=LifeData.records(c,"agendaCache");long now=System.currentTimeMillis();StringBuilder b=new StringBuilder();int n=0;
            for(JSONObject j:list)if(j.optLong("end")>=now&&n++<4)b.append(j.optBoolean("all")?"All day":LifeData.dateTime(j.optLong("at"))).append("  ").append(j.optString("title")).append("\n");
            String error=get(c,"agendaStatus","");return new State(n+" event"+(n==1?"":"s"),"Today & tomorrow").body(b.length()>0?b.toString().trim():error.isEmpty()?"No upcoming events":error).foot("Synced Android calendars • tap to refresh");
        }
    }
    public static class ReminderCard extends Card{
        String key(){return "reminders";}
        State content(Context c){long now=System.currentTimeMillis();List<JSONObject> all=LifeData.timed(c,"reminders");StringBuilder b=new StringBuilder();JSONObject next=null;int n=0;for(JSONObject j:all){if(j.optLong("at")>now&&next==null)next=j;if(n++<3)b.append(j.optLong("at")<=now?"Due ":LifeData.dateTime(j.optLong("at"))+" ").append(j.optString("title")).append("\n");}State s=new State(next==null?"No upcoming": "Upcoming",next==null?"Tap to add or edit":next.optString("title")).body(b.toString().trim());if(next!=null)s.timer(next.optLong("at"));return s.foot("Tap to manage reminders");}
    }
    static ZonedDateTime prayerNow(Context c){return ZonedDateTime.now(ZoneId.of(PrayerSettingsActivity.read(c)[3]));}
    public static class RamadanCard extends Card{
        String key(){return "ramadan";}
        State content(Context c){String[] v=PrayerSettingsActivity.read(c);ZonedDateTime z=ZonedDateTime.now(ZoneId.of(v[3]));LocalDate day=z.toLocalDate();int offset=Integer.parseInt(v[9]);HijrahDate h=HijrahDate.from(day.plusDays(offset));int month=h.get(ChronoField.MONTH_OF_YEAR),year=h.get(ChronoField.YEAR);
            int[] t=PrayerSettingsActivity.times(v,day);String times="Sehri ends  "+PrayerSchedule.format(t[0],true)+"\nIftar  "+PrayerSchedule.format(t[3],true);
            if(month!=9){LocalDate first=LocalDate.from(HijrahDate.of(year+(month>9?1:0),9,1)).minusDays(offset);return new State(LifeLogic.remainingDays(day,first)+" days","Until estimated Ramadan").body(v[0]+" • "+first).foot("Lunar estimate • verify locally");}
            int min=z.getHour()*60+z.getMinute();boolean iftar=min>=t[0]&&min<t[3];LocalDate nextDay=min>=t[3]?day.plusDays(1):day;int target=iftar?t[3]:PrayerSettingsActivity.times(v,nextDay)[0];long end=nextDay.atStartOfDay(z.getZone()).plusMinutes(target).toInstant().toEpochMilli();
            return new State("", "Ramadan "+h.get(ChronoField.DAY_OF_MONTH)+" • "+(iftar?"Iftar in":"Sehri ends in")).timer(end).body(times).foot(v[0]+" • verify local timings");
        }
    }
    public static class SunCard extends Card{
        String key(){return "sun";}
        State content(Context c){String[] v=PrayerSettingsActivity.read(c);ZoneId z=ZoneId.of(v[3]);LocalDate d=LocalDate.now(z);double lat=Double.parseDouble(v[1]),lon=Double.parseDouble(v[2]);int a=PrayerSchedule.sunrise(d,lat,lon,z,0),b=PrayerSchedule.sunset(d,lat,lon,z);return new State(PrayerSchedule.format(a,true)+"  /  "+PrayerSchedule.format(b,true),"Sunrise  /  Sunset").body(v[0]+" • "+(b-a)/60+"h "+(b-a)%60+"m daylight").foot("Solar estimate");}
    }
    static double qibla(Context c){String[] v=PrayerSettingsActivity.read(c);return LifeLogic.bearing(Double.parseDouble(v[1]),Double.parseDouble(v[2]));}
    static Bitmap compass(double relative){
        Bitmap b=Bitmap.createBitmap(180,180,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);Paint p=new Paint(3);p.setColor(0xffb5d6e5);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(90,90,72,p);p.setStyle(Paint.Style.FILL);p.setTextSize(16);p.setTextAlign(Paint.Align.CENTER);c.drawText("N",90,16,p);c.drawText("S",90,177,p);c.drawText("W",8,96,p);c.drawText("E",172,96,p);c.save();c.rotate((float)relative,90,90);p.setColor(GREEN);Path a=new Path();a.moveTo(90,25);a.lineTo(109,108);a.lineTo(90,93);a.lineTo(71,108);a.close();c.drawPath(a,p);c.restore();return b;
    }
    public static class QiblaCard extends Card{
        String key(){return "qibla";}
        State content(Context c){double deg=qibla(c);String[] v=PrayerSettingsActivity.read(c);State s=new State(Math.round(deg)+"° "+LifeLogic.compass(deg),v[0]+" • "+Math.round(LifeLogic.distanceKm(Double.parseDouble(v[1]),Double.parseDouble(v[2])))+" km");s.image=compass(deg);return s.foot("True north • tap for live compass");}
    }
    static final String[][] FAITH={
        {"فَإِنَّ مَعَ الْعُسْرِ يُسْرًا","কষ্টের সঙ্গে স্বস্তি রয়েছে।","কুরআন ৯৪:৫"},
        {"قُلْ هُوَ اللَّهُ أَحَدٌ","বলুন, আল্লাহ এক।","কুরআন ১১২:১"},
        {"فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ","তোমরা তোমাদের রবের কোন অনুগ্রহ অস্বীকার করবে?","কুরআন ৫৫:১৩"},
        {"إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ","কাজের মূল্যায়ন নিয়তের ওপর নির্ভর করে।","সহিহ বুখারি ১ • অংশ"},
        {"المسلم من سلم المسلمون من لسانه ويده","মুসলিমের কথা ও হাত থেকে অন্য মুসলিম নিরাপদ থাকে।","সহিহ বুখারি ১০ • অংশ"},
        {"فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ","ভালো কথা বলুন, নতুবা নীরব থাকুন।","সহিহ বুখারি ৬০১৮ • অংশ"}
    };
    static String[] faith(){return FAITH[(int)Math.floorMod(LocalDate.now().toEpochDay(),FAITH.length)];}
    public static class FaithCard extends Card{
        String key(){return "faith";}
        State content(Context c){String[] f=faith();State s=new State(f[0],f[1]).foot(f[2]);s.size=19;return s;}
    }
    public static class FocusCard extends Card{
        String key(){return "focus";}
        State content(Context c){long end=LifeData.focusEnd(c);State s=new State(LifeLogic.duration(LifeData.focusRemaining(c,System.currentTimeMillis())),LifeData.focusRest(c)?"Break session":"Focus session");if(end>System.currentTimeMillis())s.timer(end);return s.btn(0,"Start").btn(1,"Pause").btn(2,"Reset").foot(end>0?"Running":"Ready / paused");}
        void action(Context c,int i){LifeData.focus(c,i);}
    }
    public static class ContactsCard extends Card{
        String key(){return "contacts";}
        State content(Context c){State s=new State("Speed dial","Tap a name to open phone dialer");StringBuilder b=new StringBuilder();int n=0;for(int i=0;i<3;i++){String name=get(c,"contactName"+i,""),number=get(c,"contactNumber"+i,"");if(name.isEmpty()||number.isEmpty())continue;n++;b.append(name).append("  ").append(number).append("\n");s.btn(i,name);s.intents[i]=PendingIntent.getActivity(c,0,new Intent(Intent.ACTION_DIAL,Uri.fromParts("tel",number,null)),FLAGS);}if(n==0)s.sub="Tap to choose up to 3 contacts";return s.body(b.toString().trim());}
    }
    public static class HabitCard extends Card{
        String key(){return "habit";}
        State content(Context c){LocalDate d=LocalDate.now();int n=LifeData.habitCount(c,d);State s=new State(n+" / 3","Today • "+LifeData.streak(c,d)+" day streak");s.progress=n*100/3;for(int i=0;i<3;i++)s.btn(i,(LifeData.bool(c,LifeData.habitKey(i,d))?"✓ ":"○ ")+LifeData.habitName(c,i));return s;}
        void action(Context c,int i){if(i>=0&&i<3){String k=LifeData.habitKey(i,LocalDate.now());LifeData.put(c,k,!LifeData.bool(c,k));}}
    }
    static AlarmManager.AlarmClockInfo alarm(Context c){return ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).getNextAlarmClock();}
    public static class AlarmCard extends Base{
        private static final String PAGE="com.essential.widgets.ALARM_PAGE";
        private static String pageKey(int id){return "widget."+id+".alarmPage";}
        private PendingIntent page(Context c,int next){
            Intent intent=new Intent(c,AlarmCard.class).setAction(PAGE).setData(Uri.parse("dailywidgets://alarm-page/"+widgetId+"/"+next))
                  .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId).putExtra("next",next);
            return PendingIntent.getBroadcast(c,0,intent,FLAGS);
        }
        @Override RemoteViews build(Context c,int w,int h){
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_alarm);
            v.setOnClickPendingIntent(R.id.alarm_clock,AlarmEngine.clock(c));
            v.setOnClickPendingIntent(R.id.alarm_header,AlarmEngine.clock(c));
            v.setOnClickPendingIntent(R.id.alarm_settings,settings(c,"alarm",widgetId));
            v.setOnClickPendingIntent(R.id.root,settings(c,"alarm",widgetId));
            v.setTextViewText(R.id.alarm_header,w<178?"Alarm":"SMART ALARM");
            AlarmManager.AlarmClockInfo next=alarm(c);String warn=AlarmEngine.blocked(c);
            v.setTextViewText(R.id.alarm_status,!warn.isEmpty()?(w<178?"Setup needed":warn):next==null?"No next alarm":w<178?"Next alarm":LifeData.dateTime(next.getTriggerTime()));
            v.setOnClickPendingIntent(R.id.alarm_status,settings(c,"alarm",widgetId));
            v.setTextColor(R.id.alarm_status,warn.isEmpty()?0xffd1f7ff:0xffffbd69);
            int[] rows={R.id.alarm_row0,R.id.alarm_row1,R.id.alarm_row2,R.id.alarm_row3,R.id.alarm_row4};
            int[] times={R.id.alarm_time0,R.id.alarm_time1,R.id.alarm_time2,R.id.alarm_time3,R.id.alarm_time4};
            int[] labels={R.id.alarm_label0,R.id.alarm_label1,R.id.alarm_label2,R.id.alarm_label3,R.id.alarm_label4};
            int[] toggles={R.id.alarm_toggle0,R.id.alarm_toggle1,R.id.alarm_toggle2,R.id.alarm_toggle3,R.id.alarm_toggle4};
            int visible=LifeLogic.alarmVisibleRows(h);
            int start=LifeLogic.alarmPageStart(prefs(c).getInt(pageKey(widgetId),0),visible);
            int end=Math.min(AlarmEngine.COUNT,start+visible);
            v.setTextViewText(R.id.alarm_page,visible<AlarmEngine.COUNT?(start+1)+"–"+end+"/5 ›":"5/5");
            v.setViewVisibility(R.id.alarm_page,visible<AlarmEngine.COUNT?View.VISIBLE:View.GONE);
            v.setOnClickPendingIntent(R.id.alarm_page,page(c,LifeLogic.alarmNextPage(start,visible)));
            for(int row=0;row<rows.length;row++){
                int i=start+row;
                boolean show=i<end;v.setViewVisibility(rows[row],show?View.VISIBLE:View.GONE);
                if(!show)continue;
                boolean snoozed=AlarmEngine.snoozed(c,i),enabled=AlarmEngine.enabled(c,i),scheduled=enabled&&warn.isEmpty()&&LifeData.lng(c,AlarmEngine.k(i,"due"),0)>System.currentTimeMillis();
                v.setTextViewText(times[row],AlarmEngine.textTime(c,i));
                v.setTextViewTextSize(times[row],2,w<178?13:16);
                v.setViewVisibility(labels[row],w<155?View.GONE:View.VISIBLE);
                v.setTextViewText(labels[row],snoozed?"Snoozed • "+LifeData.dateTime(AlarmEngine.snoozeAt(c,i)):AlarmEngine.label(c,i)+" • "+AlarmEngine.repeatText(AlarmEngine.repeat(c,i)));
                v.setTextViewText(toggles[row],snoozed?(warn.isEmpty()?"SNZ":"WAIT"):scheduled?"ON":enabled?"WAIT":"OFF");v.setTextColor(toggles[row],snoozed?0xffffbd69:scheduled?GREEN:enabled?0xffffbd69:0xffaac2ca);
                v.setTextViewTextSize(toggles[row],2,w<178?10:12);
                v.setInt(toggles[row],"setBackgroundResource",scheduled?R.drawable.clock_today_glow:R.drawable.clock_week_cell);
                v.setOnClickPendingIntent(toggles[row],tap(c,ACTION,i));
                v.setContentDescription(toggles[row],"Alarm "+(i+1)+" "+AlarmEngine.textTime(c,i)+((enabled||snoozed)?", turn off":", turn on"));
                v.setOnClickPendingIntent(times[row],settings(c,"alarm",widgetId));v.setOnClickPendingIntent(labels[row],settings(c,"alarm",widgetId));
            }
            return v;
        }
        @Override public void onReceive(Context c,Intent i){
            if(PAGE.equals(i.getAction())){
                int id=i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1),next=i.getIntExtra("next",0);
                AppWidgetManager m=AppWidgetManager.getInstance(c);
                if(next>=0&&next<AlarmEngine.COUNT)for(int own:m.getAppWidgetIds(new ComponentName(c,AlarmCard.class)))if(own==id){prefs(c).edit().putInt(pageKey(id),next).apply();draw(c,m,id);break;}
                return;
            }
            if(ACTION.equals(i.getAction())){
                int slot=i.getIntExtra("index",-1);
                if(slot>=0&&slot<AlarmEngine.COUNT&&!AlarmEngine.toggle(c,slot))android.widget.Toast.makeText(c,AlarmEngine.blocked(c).isEmpty()?"Alarm could not be scheduled":"Tap alarm settings: "+AlarmEngine.blocked(c),android.widget.Toast.LENGTH_LONG).show();
                AlarmEngine.refresh(c);return;
            }
            super.onReceive(c,i);
        }
    }
    static long stopwatchElapsed(Context c){
        long a=Math.max(0,LifeData.lng(c,"stopwatch.elapsed",0)),start=LifeData.lng(c,"stopwatch.start",0);
        if(start>0&&LifeData.integer(c,"stopwatch.boot",-1,-1,Integer.MAX_VALUE)==AlarmEngine.boot(c)&&SystemClock.elapsedRealtime()>=start)return a+SystemClock.elapsedRealtime()-start;
        return a;
    }
    static boolean stopwatchRunning(Context c){long start=LifeData.lng(c,"stopwatch.start",0);return start>0&&SystemClock.elapsedRealtime()>=start&&LifeData.integer(c,"stopwatch.boot",-1,-1,Integer.MAX_VALUE)==AlarmEngine.boot(c);}
    static synchronized void stopwatchAction(Context c,int i){
        if(i==0&&!stopwatchRunning(c)){LifeData.put(c,"stopwatch.boot",AlarmEngine.boot(c));LifeData.put(c,"stopwatch.start",Math.max(1,SystemClock.elapsedRealtime()));}
        else if(i==1){LifeData.put(c,"stopwatch.elapsed",stopwatchElapsed(c));LifeData.put(c,"stopwatch.start",0);}
        else if(i==2){LifeData.put(c,"stopwatch.elapsed",0);LifeData.put(c,"stopwatch.start",0);}
        Base.refresh(c,StopwatchCard.class);
    }
    public static class StopwatchCard extends Card{
        String key(){return "stopwatch";}
        State content(Context c){State s=new State(LifeLogic.duration(stopwatchElapsed(c)),stopwatchRunning(c)?"Running":"Ready / paused");s.countUp=stopwatchRunning(c);s.elapsed=stopwatchElapsed(c);return s.btn(0,"Start").btn(1,"Pause").btn(2,"Reset").foot("Monotonic elapsed time");}
        void action(Context c,int i){stopwatchAction(c,i);}
    }
    public static class TimerCard extends Card{
        String key(){return "timer";}
        State content(Context c){long remain=AlarmEngine.timerRemaining(c);String warn=AlarmEngine.blocked(c);State s=new State(remain>0?"": "Quick timer",remain>0?"Counting down":"Choose a preset");if(remain>0&&!warn.isEmpty())return new State("Permission needed",warn).btn(0,"Cancel");if(remain>0)return s.timer(System.currentTimeMillis()+remain).btn(0,"Cancel").foot("Audible alert when finished");return s.btn(0,"1 min").btn(1,"5 min").btn(2,"15 min").foot(warn.isEmpty()?"Tap a preset to start":warn+" • tap settings");}
        void action(Context c,int i){if(AlarmEngine.timerRemaining(c)>0){if(i==0)AlarmEngine.stopTimer(c);}else if(i>=0&&i<3&&!AlarmEngine.startTimer(c,new int[]{1,5,15}[i]))android.widget.Toast.makeText(c,AlarmEngine.blocked(c).isEmpty()?"Timer could not be scheduled":AlarmEngine.blocked(c),android.widget.Toast.LENGTH_LONG).show();}
    }
    public static class ProgressCard extends Card{
        String key(){return "progress";}
        State content(Context c){ZonedDateTime now=ZonedDateTime.now();LocalDate d=now.toLocalDate();int day=LifeLogic.dayProgress(now);double frac=day/100.0;int month=(int)Math.floor((d.getDayOfMonth()-1+frac)*100/d.lengthOfMonth()),year=(int)Math.floor((d.getDayOfYear()-1+frac)*100/d.lengthOfYear());State s=new State(day+"%","Today elapsed");s.progress=day;return s.body("Month  "+month+"%   •   Year  "+year+"%").btn(0,"Refresh").foot("As of "+now.format(LifeData.HM));}
    }
    public static class UsageCard extends Card{
        String key(){return "usage";}
        State content(Context c){if(!LifeData.usageAllowed(c))return new State("Allow usage access","Tap to set up");String err=get(c,"usageError","");if(!err.isEmpty())return new State("Unavailable",err);return new State(LifeData.usageValue(c,"mobileDay"),"Mobile data today").body("Wi-Fi today  "+LifeData.usageValue(c,"wifiDay")+"\nThis month: "+LifeData.usageValue(c,"mobileMonth")+" mobile\n"+LifeData.usageValue(c,"wifiMonth")+" Wi-Fi").foot(LifeData.lng(c,"usageUpdated",0)>0?"Updated "+LifeData.dateTime(LifeData.lng(c,"usageUpdated",0)):"Tap to refresh");}
    }
    static long steps(Context c){return LocalDate.now().toString().equals(get(c,"stepsDay",""))?LifeData.lng(c,"steps",0):0;}
    public static class StepsCard extends Card{
        String key(){return "steps";}
        State content(Context c){long n=steps(c);int goal=LifeData.integer(c,"stepsGoal",8000,100,100000);State s=new State(String.format(Locale.US,"%,d",n),"Steps • goal "+goal);s.progress=(int)Math.min(100,n*100/goal);return s.foot(StepService.running?"Sensor tracking":"Tap to start sensor tracking");}
    }
    public static class StepService extends Service implements SensorEventListener{
        static volatile boolean running;SensorManager manager;long lastDraw;
        @Override public IBinder onBind(Intent i){return null;}
        @Override public int onStartCommand(Intent i,int flags,int startId){
            if(Build.VERSION.SDK_INT>=29&&!LifeData.permission(this,Manifest.permission.ACTIVITY_RECOGNITION)){stopSelf();return START_NOT_STICKY;}
            NotificationManager n=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);n.createNotificationChannel(new NotificationChannel("daily_steps","Step tracking",NotificationManager.IMPORTANCE_LOW));
            startForeground(210,new Notification.Builder(this,"daily_steps").setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("Daily Widgets • Steps").setContentText("Tap to manage sensor tracking").setContentIntent(settings(this,"steps",-1)).setOngoing(true).build());
            manager=(SensorManager)getSystemService(SENSOR_SERVICE);Sensor sensor=manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);if(sensor==null||!manager.registerListener(this,sensor,SensorManager.SENSOR_DELAY_NORMAL)){stopSelf();return START_NOT_STICKY;}
            running=true;LifeData.put(this,"stepRaw",-1);LifeData.put(this,"stepTracking",true);Base.refresh(this,StepsCard.class);return START_NOT_STICKY;
        }
        @Override public void onSensorChanged(SensorEvent e){long raw=(long)e.values[0],prev=LifeData.lng(this,"stepRaw",-1);String day=LocalDate.now().toString();long n=steps(this);if(prev>=0&&raw>=prev&&day.equals(get(this,"stepsDay","")))n+=raw-prev;Base.prefs(this).edit().putString("life.stepsDay",day).putString("life.steps",""+n).putString("life.stepRaw",""+raw).apply();if(SystemClock.elapsedRealtime()-lastDraw>=10000){lastDraw=SystemClock.elapsedRealtime();Base.refresh(this,StepsCard.class);Base.refresh(this,ComposerCard.class);}}
        @Override public void onAccuracyChanged(Sensor s,int accuracy){}
        @Override public void onDestroy(){running=false;if(manager!=null)manager.unregisterListener(this);LifeData.put(this,"stepTracking",false);Base.refresh(this,StepsCard.class);super.onDestroy();}
    }
    static Bitmap qr(String data)throws Exception{Map<EncodeHintType,Object> hints=new EnumMap<>(EncodeHintType.class);hints.put(EncodeHintType.CHARACTER_SET,"UTF-8");hints.put(EncodeHintType.MARGIN,3);BitMatrix m=new QRCodeWriter().encode(data,BarcodeFormat.QR_CODE,256,256,hints);int[] p=new int[m.getWidth()*m.getHeight()];for(int y=0;y<m.getHeight();y++)for(int x=0;x<m.getWidth();x++)p[y*m.getWidth()+x]=m.get(x,y)?Color.BLACK:Color.WHITE;return Bitmap.createBitmap(p,m.getWidth(),m.getHeight(),Bitmap.Config.ARGB_8888);}
    public static class QrCard extends Card{
        String key(){return "qr";}
        State content(Context c){String data=get(c,"qrData","");if(data.isEmpty())return new State("Create QR","Tap to enter text or link");State s=new State("","");try{s.image=qr(data);}catch(Exception e){s.main="QR data too long";}return s.foot(get(c,"qrLabel","Scan QR"));}
    }
    public static class CurrencyCard extends Card{
        String key(){return "currency";}
        State content(Context c){long t=LifeData.lng(c,"rateUpdated",0);return new State(get(c,"rateAmount","1000")+" "+get(c,"rateBase","BDT"),t>0?"Reference rates • "+LifeData.dateTime(t):"No cached rates").body(LifeData.converted(c)).foot("Rates by ExchangeRate-API");}
    }
    static List<JSONObject> birthdays(Context c){List<JSONObject> list=LifeData.records(c,"birthdays");list.removeIf(j->{try{MonthDay.parse(j.optString("day"));return false;}catch(Exception e){return true;}});list.sort(Comparator.comparing(j->LifeLogic.anniversary(MonthDay.parse(j.optString("day")),LocalDate.now())));return list;}
    public static class BirthdayCard extends Card{
        String key(){return "birthdays";}
        State content(Context c){List<JSONObject> list=birthdays(c);if(list.isEmpty())return new State("Add occasion","Birthdays & anniversaries");LocalDate today=LocalDate.now();JSONObject first=list.get(0);LocalDate d=LifeLogic.anniversary(MonthDay.parse(first.optString("day")),today);long remain=LifeLogic.remainingDays(today,d);StringBuilder b=new StringBuilder();for(int i=1;i<Math.min(4,list.size());i++){JSONObject j=list.get(i);b.append(LifeLogic.anniversary(MonthDay.parse(j.optString("day")),today)).append("  ").append(j.optString("title")).append("\n");}return new State(remain==0?"Today":remain+" days",first.optString("title")+" • "+d).body(b.toString().trim());}
    }
    public static class BillCard extends Card{
        String key(){return "bills";}
        State content(Context c){List<JSONObject> all=LifeData.records(c,"bills");List<JSONObject> list=new ArrayList<>();for(JSONObject j:all)if(!j.optBoolean("paid"))list.add(j);list.sort(Comparator.comparing(j->j.optString("day")));if(list.isEmpty())return new State("No unpaid bills","Tap to add a bill");JSONObject j=list.get(0);long days=LifeLogic.remainingDays(LocalDate.now(),LocalDate.parse(j.optString("day")));StringBuilder b=new StringBuilder();for(int i=0;i<Math.min(4,list.size());i++){JSONObject bill=list.get(i);b.append(bill.optString("day")).append("  ").append(bill.optString("title")).append(" ৳").append(bill.optString("amount")).append("\n");}return new State(days<0?(-days)+"d overdue":days==0?"Due today":days+" days",list.size()+" unpaid • "+j.optString("title")).body(b.toString().trim());}
    }
    static final String[] MODULES={"Clock","Weather","Namaz","Holiday","Shift","Focus","Tasks","Steps","Battery","Calendar","Habit","Alarm","Day progress"};
    static String slot(Context c,int id,int i){return Base.prefs(c).getString("widget."+id+".composer.slot."+i,MODULES[i]);}
    static String[] module(Context c,String name){
        LocalDate d=LocalDate.now();switch(name){
            case "Weather":return new String[]{Extra.get(c,"temp","—"),Extra.get(c,"city","Dhaka")};
            case "Namaz":try{String[] v=PrayerSettingsActivity.read(c);ZonedDateTime z=prayerNow(c);int[] ts=PrayerSettingsActivity.times(v,z.toLocalDate());int i=PrayerSchedule.next(ts,z);return new String[]{i<0?"Fajr "+PrayerSchedule.format(PrayerSettingsActivity.times(v,z.toLocalDate().plusDays(1))[0],true):PrayerSchedule.NAMES[i]+" "+PrayerSchedule.format(ts[i],true),v[0]+" • calculated"};}catch(Exception e){return new String[]{"Unavailable","Check prayer settings"};}
            case "Holiday":BangladeshHolidays.Holiday h=BangladeshHolidays.next(LocalDate.now(BangladeshHolidays.ZONE));return h==null?new String[]{"—","No published date"}:new String[]{BangladeshHolidays.remaining(LocalDate.now(BangladeshHolidays.ZONE),h)+" days",h.name+(h.tentative?"*":"")};
            case "Shift":LifeLogic.Shift s=LifeData.shift(c,ZonedDateTime.now());return new String[]{s.active?"ON DUTY":"OFF DUTY","Until "+s.nextBoundary.format(LifeData.HM)};
            case "Focus":return new String[]{LifeLogic.duration(LifeData.focusRemaining(c,System.currentTimeMillis())),LifeData.focusRest(c)?"Break":"Focus"};
            case "Tasks":JSONArray a=Tasks.all(c);int n=0;for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);if(j!=null&&j.optBoolean("done"))n++;}return new String[]{n+" / "+a.length(),"Completed"};
            case "Steps":return new String[]{""+steps(c),"Today"};
            case "Battery":return new String[]{Extra.battery(c),"Remaining"};
            case "Calendar":return new String[]{d.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")),d.getDayOfWeek().toString()};
            case "Habit":return new String[]{LifeData.habitCount(c,d)+" / 3","Today"};
            case "Day progress":return new String[]{LifeLogic.dayProgress(ZonedDateTime.now())+"%","Today elapsed"};
            case "Alarm":AlarmManager.AlarmClockInfo alarm=alarm(c);return new String[]{alarm==null?"—":LifeData.dateTime(alarm.getTriggerTime()),"Next alarm"};
            default:return new String[]{"",d.toString()};
        }
    }
    public static class ComposerCard extends Base{
        @Override RemoteViews build(Context c,int w,int h){
            RemoteViews v=new RemoteViews(c.getPackageName(),w<205?R.layout.widget_composer_compact:R.layout.widget_composer);int[] title={R.id.slotTitle0,R.id.slotTitle1,R.id.slotTitle2,R.id.slotTitle3},value={R.id.slotValue0,R.id.slotValue1,R.id.slotValue2,R.id.slotValue3},sub={R.id.slotSub0,R.id.slotSub1,R.id.slotSub2,R.id.slotSub3},clock={R.id.slotClock0,R.id.slotClock1,R.id.slotClock2,R.id.slotClock3};
            for(int i=0;i<4;i++){String name=slot(c,widgetId,i);String[] data;try{data=module(c,name);}catch(Exception e){data=new String[]{"—","Unavailable"};}v.setTextViewText(title[i],name);v.setTextViewText(value[i],data[0]);v.setTextViewText(sub[i],data[1]);v.setTextColor(value[i],setting(c,widgetId,"textColor",GREEN));v.setTextColor(clock[i],setting(c,widgetId,"textColor",GREEN));v.setViewVisibility(clock[i],"Clock".equals(name)?View.VISIBLE:View.GONE);v.setViewVisibility(value[i],"Clock".equals(name)?View.GONE:View.VISIBLE);}
            v.setOnClickPendingIntent(R.id.root,settings(c,"composer",widgetId));return v;
        }
        @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){super.onUpdate(c,m,ids);LifeData.schedule(c);}
    }
    private LifeWidgets(){}
}
