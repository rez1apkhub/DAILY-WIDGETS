package com.essential.widgets;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.widget.Toast;
import java.time.*;
import java.util.Locale;

/** Five user-owned alarm slots and one preset timer. Never reads another Clock app's data. */
public final class AlarmEngine {
    static final int COUNT=LifeLogic.ALARM_COUNT, TIMER=LifeLogic.TIMER_ID;
    static final String FIRE="com.essential.widgets.SMART_ALARM_FIRE",STOP="com.essential.widgets.SMART_ALARM_STOP";
    static final String CHANNEL="daily_widgets_ringing",FALLBACK="daily_widgets_alarm_alert";
    static final int NOTIFICATION=7340;
    static String k(int i,String part){return "smartAlarm."+i+"."+part;}
    static int time(Context c,int i){return LifeData.integer(c,k(i,"time"),new int[]{420,720,1080,360,1320}[i],0,1439);}
    static int repeat(Context c,int i){return LifeData.integer(c,k(i,"repeat"),1,0,2);}
    static String label(Context c,int i){return LifeData.get(c,k(i,"label"),new String[]{"Wake up","Midday","Evening","Alarm 4","Alarm 5"}[i]);}
    static boolean enabled(Context c,int i){return LifeData.bool(c,k(i,"enabled"));}
    static String textTime(Context c,int i){int m=time(c,i);return String.format(Locale.US,"%02d:%02d",m/60,m%60);}
    static String repeatText(int mode){return mode==0?"Once":mode==2?"Sun–Thu":"Daily";}
    static AlarmManager manager(Context c){return (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);}
    static boolean exact(Context c){AlarmManager a=manager(c);return a!=null&&(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms());}
    static boolean alerts(Context c){
        NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if(n==null||!n.areNotificationsEnabled()||(Build.VERSION.SDK_INT>=33&&!LifeData.permission(c,Manifest.permission.POST_NOTIFICATIONS)))return false;
        NotificationChannel existing=n.getNotificationChannel(CHANNEL);
        return existing==null||existing.getImportance()!=NotificationManager.IMPORTANCE_NONE;
    }
    static String blocked(Context c){return !exact(c)?"Allow precise alarms":!alerts(c)?"Allow notifications":"";}
    static boolean ready(Context c){return blocked(c).isEmpty();}
    static PendingIntent fire(Context c,int id,long due){
        Intent i=new Intent(c,Receiver.class).setAction(FIRE).setData(Uri.parse("dailywidgets://alarm/"+id))
                .putExtra("id",id).putExtra("due",due);
        return PendingIntent.getBroadcast(c,550+id,i,LifeWidgets.FLAGS);
    }
    static PendingIntent stop(Context c){
        return PendingIntent.getBroadcast(c,560,new Intent(c,Receiver.class).setAction(STOP),LifeWidgets.FLAGS);
    }
    static void cancel(Context c,int id){AlarmManager a=manager(c);if(a!=null)a.cancel(fire(c,id,0));}
    static synchronized boolean schedule(Context c,int i){
        cancel(c,LifeLogic.alarmWireId(i));LifeData.put(c,k(i,"due"),0);
        if(!enabled(c,i)||!ready(c))return false;
        long due=LifeLogic.nextUserAlarm(ZonedDateTime.now().plusSeconds(1),time(c,i),repeat(c,i)).toInstant().toEpochMilli();
        try{
            LifeData.put(c,k(i,"due"),due);
            manager(c).setAlarmClock(new AlarmManager.AlarmClockInfo(due,LifeWidgets.settings(c,"alarm",-1)),fire(c,LifeLogic.alarmWireId(i),due));return true;
        }catch(RuntimeException e){LifeData.put(c,k(i,"due"),0);return false;}
    }
    static synchronized boolean toggle(Context c,int i){
        if(i<0||i>=COUNT)return false;
        if(enabled(c,i)){LifeData.put(c,k(i,"enabled"),false);cancel(c,LifeLogic.alarmWireId(i));LifeData.put(c,k(i,"due"),0);return true;}
        if(!ready(c))return false;
        LifeData.put(c,k(i,"enabled"),true);
        if(schedule(c,i))return true;
        LifeData.put(c,k(i,"enabled"),false);return false;
    }
    static void save(Context c,int i,int time,int repeat,String label){
        LifeData.put(c,k(i,"time"),time);LifeData.put(c,k(i,"repeat"),repeat);LifeData.put(c,k(i,"label"),label);
        if(enabled(c,i))schedule(c,i);
    }
    static void ensureScheduled(Context c){
        if(!ready(c))return;
        for(int i=0;i<COUNT;i++)if(enabled(c,i)&&LifeData.lng(c,k(i,"due"),0)<=0)schedule(c,i);
    }
    static void refresh(Context c){Base.refresh(c,LifeWidgets.AlarmCard.class);Base.refresh(c,LifeWidgets.TimerCard.class);Base.refresh(c,LifeWidgets.ComposerCard.class);}
    static void reschedule(Context c,String action){
        if(Intent.ACTION_BOOT_COMPLETED.equals(action)){LifeData.put(c,"quickTimer.end",0);LifeData.put(c,"quickTimer.boot",-1);}
        for(int i=0;i<COUNT;i++)if(enabled(c,i))schedule(c,i);
        if(timerRemaining(c)>0&&ready(c)){
            try{manager(c).setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,timerEnd(c),fire(c,TIMER,timerEnd(c)));}
            catch(RuntimeException e){LifeData.put(c,"quickTimer.end",0);}
        }
    }
    static boolean isReschedule(String a){
        return Intent.ACTION_BOOT_COMPLETED.equals(a)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)
                ||Intent.ACTION_TIME_CHANGED.equals(a)||Intent.ACTION_TIMEZONE_CHANGED.equals(a)
                ||"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(a);
    }
    static int boot(Context c){return Settings.Global.getInt(c.getContentResolver(),Settings.Global.BOOT_COUNT,-1);}
    static long timerEnd(Context c){
        return LifeData.integer(c,"quickTimer.boot",-1,-1,Integer.MAX_VALUE)==boot(c)?LifeData.lng(c,"quickTimer.end",0):0;
    }
    static long timerRemaining(Context c){return Math.max(0,timerEnd(c)-SystemClock.elapsedRealtime());}
    static synchronized boolean startTimer(Context c,int minutes){
        if(minutes<1||minutes>180||!ready(c))return false;
        cancel(c,TIMER);long end=SystemClock.elapsedRealtime()+minutes*60000L;
        LifeData.put(c,"quickTimer.boot",boot(c));LifeData.put(c,"quickTimer.end",end);
        try{manager(c).setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,end,fire(c,TIMER,end));return true;}
        catch(RuntimeException e){LifeData.put(c,"quickTimer.end",0);return false;}
    }
    static void stopTimer(Context c){cancel(c,TIMER);LifeData.put(c,"quickTimer.end",0);}
    static void openClock(Context c){
        try{c.startActivity(new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
        catch(ActivityNotFoundException e){Toast.makeText(c,"No compatible system Clock app",Toast.LENGTH_SHORT).show();}
    }
    static PendingIntent clock(Context c){
        // Explicit in-app router catches missing Clock intent handlers.
        return PendingIntent.getActivity(c,570,new Intent(c,ShortcutActivity.class).setAction("com.essential.widgets.OPEN_ALARMS").putExtra("code",13),LifeWidgets.FLAGS);
    }
    static void channels(Context c){
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel ring=new NotificationChannel(CHANNEL,"Ringing alarms and timers",NotificationManager.IMPORTANCE_HIGH);
        ring.setSound(null,null);ring.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);nm.createNotificationChannel(ring);
        NotificationChannel fallback=new NotificationChannel(FALLBACK,"Alarm sound fallback",NotificationManager.IMPORTANCE_HIGH);
        fallback.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        nm.createNotificationChannel(fallback);
    }
    static Notification notification(Context c,String title,String channel){
        return new Notification.Builder(c,channel).setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title).setContentText("Tap Stop to silence").setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(true)
                .setContentIntent(LifeWidgets.settings(c,"alarm",-1))
                .addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Stop",stop(c)).build()).build();
    }
    static void ring(Context c,String title){
        if(!alerts(c))return;channels(c);
        try{c.startForegroundService(new Intent(c,RingService.class).putExtra("title",title));}
        catch(RuntimeException e){
            try{((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(NOTIFICATION,notification(c,title,FALLBACK));}catch(RuntimeException ignored){}
        }
    }
    public static final class Receiver extends BroadcastReceiver{
        @Override public void onReceive(Context c,Intent intent){
            if(STOP.equals(intent.getAction())){
                c.stopService(new Intent(c,RingService.class));((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION);return;
            }
            if(!FIRE.equals(intent.getAction()))return;
            int wire=intent.getIntExtra("id",-1),i=LifeLogic.alarmSlot(wire);long due=intent.getLongExtra("due",0);
            if(wire==TIMER){
                if(due<=0||due!=timerEnd(c)||SystemClock.elapsedRealtime()+1000<due)return;
                LifeData.put(c,"quickTimer.end",0);ring(c,"Timer finished");
            }else if(i>=0&&i<COUNT&&enabled(c,i)&&due>0&&due==LifeData.lng(c,k(i,"due"),0)&&System.currentTimeMillis()+1000>=due){
                String title=label(c,i)+" • "+textTime(c,i);
                if(repeat(c,i)==0){LifeData.put(c,k(i,"enabled"),false);LifeData.put(c,k(i,"due"),0);}else schedule(c,i);
                ring(c,title);
            }
            refresh(c);
        }
    }
    public static final class RingService extends Service{
        MediaPlayer player;Handler handler=new Handler(Looper.getMainLooper());
        @Override public IBinder onBind(Intent i){return null;}
        @Override public int onStartCommand(Intent i,int flags,int id){
            channels(this);String title=i==null?"Daily Widgets alarm":i.getStringExtra("title");
            if(title==null)title="Daily Widgets alarm";
            try{startForeground(NOTIFICATION,notification(this,title,CHANNEL));}
            catch(RuntimeException e){stopSelf();return START_NOT_STICKY;}
            // Do not stack simultaneous alarm audio. The later alarm updates the visible title.
            if(player==null){
                try{
                    Uri sound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                    if(sound==null)sound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                    player=new MediaPlayer();player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                    player.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);player.setDataSource(this,sound);player.setLooping(true);
                    player.setOnPreparedListener(mp->{try{mp.start();}catch(RuntimeException ex){stopSelf();}});
                    player.setOnErrorListener((mp,what,extra)->{stopSelf();return true;});player.prepareAsync();
                }catch(Exception e){stopSelf();}
            }
            handler.removeCallbacksAndMessages(null);handler.postDelayed(this::stopSelf,120000L);return START_NOT_STICKY;
        }
        @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);if(player!=null){try{player.release();}catch(RuntimeException ignored){}player=null;}stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
    }
}
