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
import java.util.ArrayDeque;
import java.util.List;

/** Five user-owned alarm slots and one preset timer. Never reads another Clock app's data. */
public final class AlarmEngine {
    static final int COUNT=LifeLogic.ALARM_COUNT, TIMER=LifeLogic.TIMER_ID;
    static final String FIRE="com.essential.widgets.SMART_ALARM_FIRE",STOP="com.essential.widgets.SMART_ALARM_STOP", SNOOZE="com.essential.widgets.SMART_ALARM_SNOOZE";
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
    static long snoozeAt(Context c,int i){return LifeData.lng(c,k(i,"snoozeDue"),0);}
    static boolean snoozed(Context c,int i){return snoozeAt(c,i)>System.currentTimeMillis();}
    static synchronized void cancelSnooze(Context c,int i){cancel(c,LifeLogic.snoozeWireId(i));LifeData.put(c,k(i,"snoozeDue"),0);}
    static synchronized boolean armSnooze(Context c,int i,long due){
        if(i<0||i>=COUNT||due<=System.currentTimeMillis()||!ready(c))return false;
        int wire=LifeLogic.snoozeWireId(i);
        cancel(c,wire);
        try{LifeData.put(c,k(i,"snoozeDue"),due);
            manager(c).setAlarmClock(new AlarmManager.AlarmClockInfo(due,LifeWidgets.settings(c,"alarm",-1)),fire(c,wire,due));return true;
        }catch(RuntimeException e){LifeData.put(c,k(i,"snoozeDue"),0);return false;}
    }
    static boolean snooze(Context c,int i,int minutes){return minutes>0&&armSnooze(c,i,LifeLogic.snoozeDue(System.currentTimeMillis(),minutes));}
    static synchronized boolean toggle(Context c,int i){
        if(i<0||i>=COUNT)return false;
        if(enabled(c,i)||snoozed(c,i)){LifeData.put(c,k(i,"enabled"),false);cancel(c,LifeLogic.alarmWireId(i));LifeData.put(c,k(i,"due"),0);cancelSnooze(c,i);return true;}
        if(!ready(c))return false;
        cancelSnooze(c,i);LifeData.put(c,k(i,"enabled"),true);
        if(schedule(c,i))return true;
        LifeData.put(c,k(i,"enabled"),false);return false;
    }
    static void save(Context c,int i,int time,int repeat,String label){
        cancelSnooze(c,i);LifeData.put(c,k(i,"time"),time);LifeData.put(c,k(i,"repeat"),repeat);LifeData.put(c,k(i,"label"),label);
        if(enabled(c,i))schedule(c,i);
    }
    static void ensureScheduled(Context c){
        if(!ready(c))return;
        for(int i=0;i<COUNT;i++)if(enabled(c,i)&&LifeData.lng(c,k(i,"due"),0)<=0)schedule(c,i);
    }
    static void refresh(Context c){Base.refresh(c,LifeWidgets.AlarmCard.class);Base.refresh(c,LifeWidgets.TimerCard.class);Base.refresh(c,LifeWidgets.ComposerCard.class);}
    static synchronized void reschedule(Context c,String action){
        if(Intent.ACTION_BOOT_COMPLETED.equals(action)){LifeData.put(c,"quickTimer.end",0);LifeData.put(c,"quickTimer.boot",-1);}
        for(int i=0;i<COUNT;i++){
            if(enabled(c,i))schedule(c,i);
            long snooze=snoozeAt(c,i);
            if(snooze>System.currentTimeMillis()){if(ready(c))armSnooze(c,i,snooze);}
            else if(snooze>0)cancelSnooze(c,i);
        }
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
    static final class RingEvent{
        final int slot;final String title;final long token;
        RingEvent(int slot,String title){this.slot=slot;this.title=title;this.token=EVENT_TOKENS.incrementAndGet();}
    }
    private static final java.util.concurrent.atomic.AtomicLong EVENT_TOKENS=new java.util.concurrent.atomic.AtomicLong(System.nanoTime());
    static PendingIntent command(Context c,String action,RingEvent event){
        Intent i=new Intent(c,Receiver.class).setAction(action).setData(Uri.parse("dailywidgets://ring/"+event.token+"/"+action))
            .putExtra("token",event.token);
        return PendingIntent.getBroadcast(c,561,i,LifeWidgets.FLAGS);
    }
    static Notification notification(Context c,RingEvent event,String channel,String message,boolean actions){
        Notification.Builder b=new Notification.Builder(c,channel).setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(event.title).setContentText(message).setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(true).setOnlyAlertOnce(true)
            .setContentIntent(LifeWidgets.settings(c,"alarm",-1))
            .addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Stop",actions?command(c,STOP,event):stop(c)).build());
        int minutes=AlarmSound.snooze(c,event.slot);
        if(actions&&minutes>0)b.addAction(new Notification.Action.Builder(android.R.drawable.ic_lock_idle_alarm,"Snooze "+minutes+"m",command(c,SNOOZE,event)).build());
        return b.build();
    }
    static void ring(Context c,String title,int slot){
        if(!alerts(c))return;channels(c);
        try{c.startForegroundService(new Intent(c,RingService.class).putExtra("title",title).putExtra("slot",slot));}
        catch(RuntimeException e){
            try{((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(NOTIFICATION,notification(c,new RingEvent(slot,title),AlarmSound.volume(c,slot)==100&&!AlarmSound.gradual(c,slot)?FALLBACK:CHANNEL,"Alarm playback service unavailable • check settings",false));}catch(RuntimeException ignored){}
        }
    }
    public static final class Receiver extends BroadcastReceiver{
        @Override public void onReceive(Context c,Intent intent){
            String action=intent.getAction();
            if(STOP.equals(action)||SNOOZE.equals(action)){
                RingService service=RingService.live;
                if(intent.hasExtra("token")){
                    if(service!=null)service.control(intent.getLongExtra("token",0),SNOOZE.equals(action));
                }else if(STOP.equals(action)){
                    c.stopService(new Intent(c,RingService.class));
                    ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(NOTIFICATION);
                }
                return;
            }
            if(!FIRE.equals(action))return;
            int wire=intent.getIntExtra("id",-1),i=LifeLogic.alarmSlot(wire),sn=LifeLogic.snoozeSlot(wire);
            long due=intent.getLongExtra("due",0),now=System.currentTimeMillis();
            if(wire==TIMER){
                if(due<=0||due!=timerEnd(c)||SystemClock.elapsedRealtime()+1000<due)return;
                LifeData.put(c,"quickTimer.end",0);ring(c,"Timer finished",-1);
            }else if(sn>=0){
                if(due<=0||due!=snoozeAt(c,sn)||now+1000<due)return;
                LifeData.put(c,k(sn,"snoozeDue"),0);
                ring(c,label(c,sn)+" • Snoozed alarm",sn);
            }else if(i>=0&&i<COUNT&&enabled(c,i)&&due>0&&due==LifeData.lng(c,k(i,"due"),0)&&now+1000>=due){
                String title=label(c,i)+" • "+textTime(c,i);
                cancelSnooze(c,i); // A new regular occurrence supersedes an outstanding snooze.
                if(repeat(c,i)==0){LifeData.put(c,k(i,"enabled"),false);LifeData.put(c,k(i,"due"),0);}else schedule(c,i);
                ring(c,title,i);
            }
            refresh(c);
        }
    }
    /** A single ringing session at a time. Simultaneous alarms queue instead of overwriting each other's tone. */
    public static final class RingService extends Service{
        static RingService live;
        private final Handler handler=new Handler(Looper.getMainLooper());
        private final ArrayDeque<RingEvent> queue=new ArrayDeque<>();
        private MediaPlayer player;private Vibrator vibrator;private RingEvent event;
        private List<Uri> sounds;private int candidate;
        private long started;private int level;private boolean ramp;
        @Override public void onCreate(){super.onCreate();live=this;}
        @Override public IBinder onBind(Intent i){return null;}
        @Override public int onStartCommand(Intent i,int flags,int id){
            if(i==null){stopSelf();return START_NOT_STICKY;}
            String title=i.getStringExtra("title");if(title==null)title="Daily Widgets alarm";
            int slot=i.getIntExtra("slot",-1);if(!AlarmSound.valid(slot))slot=-1;
            RingEvent incoming=new RingEvent(slot,title);
            if(event==null){event=incoming;begin();}else queue.addLast(incoming);
            return START_NOT_STICKY;
        }
        private void begin(){
            channels(this);
            try{startForeground(NOTIFICATION,notification(this,event,CHANNEL,AlarmSound.snooze(this,event.slot)>0?"Tap Stop or Snooze":"Tap Stop to silence",true));}
            catch(RuntimeException e){stopSelf();return;}
            level=AlarmSound.volume(this,event.slot);ramp=AlarmSound.gradual(this,event.slot);
            sounds=AlarmSound.candidates(this,event.slot);candidate=0;
            started=SystemClock.elapsedRealtime();
            if(AlarmSound.vibrate(this,event.slot)){
                try{vibrator=(Vibrator)getSystemService(VIBRATOR_SERVICE);
                    if(vibrator!=null&&vibrator.hasVibrator())vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0,650,450,650,900},0),AlarmSound.attributes());
                }catch(RuntimeException ignored){}
            }
            // End even if decoding encounters an error.
            handler.postDelayed(()->finishCurrent(),120000L);
            playNext();
        }
        private void updateMessage(String msg){
            if(event!=null)try{((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).notify(NOTIFICATION,notification(this,event,CHANNEL,msg,true));}catch(RuntimeException ignored){}
        }
        private void releasePlayer(){MediaPlayer old=player;player=null;if(old!=null)try{old.release();}catch(RuntimeException ignored){}}
        private void playNext(){
            releasePlayer();
            while(event!=null&&candidate<sounds.size()){
                Uri sound=sounds.get(candidate++);
                try{
                    MediaPlayer mp=new MediaPlayer();player=mp;
                    mp.setAudioAttributes(AlarmSound.attributes());mp.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
                    mp.setDataSource(this,sound);mp.setLooping(true);
                    mp.setOnPreparedListener(p->{
                        if(player!=p||event==null)return;
                        try{float gain=LifeLogic.alarmGain(level,ramp,0);p.setVolume(gain,gain);p.start();started=SystemClock.elapsedRealtime();if(ramp)handler.post(rampStep);}
                        catch(RuntimeException ex){playNext();}
                    });
                    mp.setOnErrorListener((p,what,extra)->{if(player==p){handler.removeCallbacks(rampStep);playNext();}return true;});
                    mp.prepareAsync();
                    if(candidate>1)updateMessage("Selected sound unavailable • using fallback");
                    return;
                }catch(Exception e){releasePlayer();}
            }
            updateMessage("No playable alarm tone • check Sound Settings");
        }
        private final Runnable rampStep=new Runnable(){@Override public void run(){
            MediaPlayer p=player;if(p==null||event==null)return;
            long elapsed=SystemClock.elapsedRealtime()-started;float gain=LifeLogic.alarmGain(level,true,elapsed);
            try{p.setVolume(gain,gain);}catch(RuntimeException ignored){}
            if(elapsed<30000)handler.postDelayed(this,500);
        }};
        void control(long token,boolean snooze){
            if(event==null||event.token!=token)return;
            if(snooze){
                int minutes=AlarmSound.snooze(this,event.slot);
                if(minutes<=0||!AlarmEngine.snooze(this,event.slot,minutes)){updateMessage("Snooze could not be scheduled • check permissions");return;}
            }
            refresh(this);finishCurrent();
        }
        private void cleanup(){
            handler.removeCallbacksAndMessages(null);releasePlayer();
            if(vibrator!=null){try{vibrator.cancel();}catch(RuntimeException ignored){}vibrator=null;}
        }
        private void finishCurrent(){
            cleanup();event=queue.pollFirst();
            if(event==null){stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
            else begin();
        }
        @Override public void onDestroy(){cleanup();queue.clear();event=null;if(live==this)live=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
    }
}
