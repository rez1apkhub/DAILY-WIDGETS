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
    static final Class<? extends Base>[] TYPES=new Class[]{LockCard.class,ShiftCard.class,AgendaCard.class,ReminderCard.class,RamadanCard.class,SunCard.class,QiblaCard.class,FaithCard.class,FocusCard.class,ContactsCard.class,HabitCard.class,AlarmCard.class,UsageCard.class,StepsCard.class,QrCard.class,CurrencyCard.class,BirthdayCard.class,BillCard.class,ComposerCard.class};
    static final String[] KEYS={"lock","shift","agenda","reminders","ramadan","sun","qibla","faith","focus","contacts","habit","alarm","usage","steps","qr","currency","birthdays","bills","composer"};
    static final String[] LABELS={"One Touch Lock","Office Duty / Shift","Daily Agenda","Smart Reminders","Ramadan Sehri & Iftar","Sunrise & Sunset","Qibla Direction","Daily Quran & Hadith","Focus Timer","Quick Contacts","Habit Tracker","Next Alarm","Data Usage","Daily Steps","QR Card","Currency Converter","Birthday & Anniversary","Bill Tracker","Smart Widget Composer"};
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
        @Override public void onReceive(Context c,Intent i){PendingResult p=goAsync();new Thread(()->{try{work(c,true);}finally{p.finish();}}).start();}
    }
    static class State{
        String main="",sub="",body="",foot="";long end;int progress=-1;Bitmap image;float size=23;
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
            float scale=Math.max(.65f,Math.min(1.2f,Math.min(w/200f,h/145f)));
            s.size*=bounded(c,widgetId,"fontSize",22,12,32)/22f;
            String title=label(key());v.setTextViewText(R.id.life_title,title);
            v.setTextColor(R.id.life_main,color);v.setTextColor(R.id.life_timer,color);
            for(int id:new int[]{R.id.life_main,R.id.life_timer})v.setTextViewTextSize(id,2,s.size*scale);
            for(int id:new int[]{R.id.life_title,R.id.life_sub,R.id.life_body,R.id.life_foot})v.setTextViewTextSize(id,2,(id==R.id.life_foot?9:id==R.id.life_body?11:12)*scale);
            set(v,R.id.life_main,s.end>System.currentTimeMillis()?"":s.main);set(v,R.id.life_sub,s.sub);set(v,R.id.life_body,s.body);set(v,R.id.life_foot,s.foot);
            boolean running=s.end>System.currentTimeMillis();v.setViewVisibility(R.id.life_timer,running?View.VISIBLE:View.GONE);
            if(running){v.setChronometerCountDown(R.id.life_timer,true);v.setChronometer(R.id.life_timer,SystemClock.elapsedRealtime()+s.end-System.currentTimeMillis(),null,true);}
            v.setViewVisibility(R.id.life_image,s.image==null?View.GONE:View.VISIBLE);if(s.image!=null)v.setImageViewBitmap(R.id.life_image,s.image);
            v.setViewVisibility(R.id.life_progress,s.progress<0?View.GONE:View.VISIBLE);if(s.progress>=0)v.setProgressBar(R.id.life_progress,100,Math.min(100,s.progress),false);
            boolean any=false;int[] ids={R.id.life_button0,R.id.life_button1,R.id.life_button2};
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
            Bitmap b=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(b);Paint p=new Paint(3);p.setColor(setting(c,widgetId,"textColor",GREEN));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(9);p.setStrokeCap(Paint.Cap.ROUND);p.setShadowLayer(7,0,0,p.getColor());
            cv.drawArc(45,18,99,87,180,180,false,p);cv.drawLine(45,51,45,63,p);cv.drawLine(99,51,99,63,p);cv.drawRoundRect(31,60,113,125,15,15,p);p.setStyle(Paint.Style.FILL);cv.drawCircle(72,87,6,p);cv.drawRoundRect(69,88,75,106,3,3,p);
            v.setImageViewBitmap(R.id.lock_icon,b);v.setContentDescription(R.id.lock_icon,adminEnabled(c)?"Lock screen":"Set up screen lock");v.setOnClickPendingIntent(R.id.root,adminEnabled(c)?tap(c,ACTION,0):settings(c,"lock",widgetId));return v;
        }
        @Override public void onReceive(Context c,Intent i){if(ACTION.equals(i.getAction())){try{if(adminEnabled(c))((DevicePolicyManager)c.getSystemService(Context.DEVICE_POLICY_SERVICE)).lockNow();}catch(SecurityException ignored){}Base.refresh(c,LockCard.class);return;}super.onReceive(c,i);}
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
    public static class AlarmCard extends Card{
        String key(){return "alarm";}
        State content(Context c){AlarmManager.AlarmClockInfo a=alarm(c);if(a==null)return new State("No alarm","Tap to open alarms");return new State("",LifeData.dateTime(a.getTriggerTime())).timer(a.getTriggerTime()).foot("Next system alarm");}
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
    static final String[] MODULES={"Clock","Weather","Namaz","Holiday","Shift","Focus","Tasks","Steps","Battery","Calendar","Habit","Alarm"};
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
            case "Alarm":AlarmManager.AlarmClockInfo alarm=alarm(c);return new String[]{alarm==null?"—":LifeData.dateTime(alarm.getTriggerTime()),"Next alarm"};
            default:return new String[]{"",d.toString()};
        }
    }
    public static class ComposerCard extends Base{
        @Override RemoteViews build(Context c,int w,int h){
            RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_composer);int[] title={R.id.slotTitle0,R.id.slotTitle1,R.id.slotTitle2,R.id.slotTitle3},value={R.id.slotValue0,R.id.slotValue1,R.id.slotValue2,R.id.slotValue3},sub={R.id.slotSub0,R.id.slotSub1,R.id.slotSub2,R.id.slotSub3},clock={R.id.slotClock0,R.id.slotClock1,R.id.slotClock2,R.id.slotClock3};
            for(int i=0;i<4;i++){String name=slot(c,widgetId,i);String[] data;try{data=module(c,name);}catch(Exception e){data=new String[]{"—","Unavailable"};}v.setTextViewText(title[i],name);v.setTextViewText(value[i],data[0]);v.setTextViewText(sub[i],data[1]);v.setTextColor(value[i],setting(c,widgetId,"textColor",GREEN));v.setTextColor(clock[i],setting(c,widgetId,"textColor",GREEN));v.setViewVisibility(clock[i],"Clock".equals(name)?View.VISIBLE:View.GONE);v.setViewVisibility(value[i],"Clock".equals(name)?View.GONE:View.VISIBLE);}
            v.setOnClickPendingIntent(R.id.root,settings(c,"composer",widgetId));return v;
        }
        @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){super.onUpdate(c,m,ids);LifeData.schedule(c);}
    }
    private LifeWidgets(){}
}
