package com.essential.widgets;

import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.BitmapFactory;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import android.widget.RemoteViews;
import android.net.*;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.chrono.HijrahDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Independent native widget providers sharing the glass material. */
public abstract class Extra extends Base {
    static final Class<? extends Base>[] TYPES=new Class[]{CalendarCard.class,BatteryCard.class,DeviceCard.class,ControlsCard.class,NoteCard.class,EventCard.class,PhotoCard.class,PrayerCard.class,FitnessCard.class,FinanceCard.class,NetworkCard.class,QuoteCard.class,LauncherCard.class,DashboardCard.class,WorldClockCard.class,MusicCard.class,AnalogCard.class,PrayerTimesWidget.class,HolidayWidget.class,LifeWidgets.LockCard.class,LifeWidgets.ShiftCard.class,LifeWidgets.AgendaCard.class,LifeWidgets.ReminderCard.class,LifeWidgets.RamadanCard.class,LifeWidgets.SunCard.class,LifeWidgets.QiblaCard.class,LifeWidgets.FaithCard.class,LifeWidgets.FocusCard.class,LifeWidgets.ContactsCard.class,LifeWidgets.HabitCard.class,LifeWidgets.AlarmCard.class,LifeWidgets.UsageCard.class,LifeWidgets.StepsCard.class,LifeWidgets.QrCard.class,LifeWidgets.CurrencyCard.class,LifeWidgets.BirthdayCard.class,LifeWidgets.BillCard.class,LifeWidgets.ComposerCard.class,LifeWidgets.StopwatchCard.class,LifeWidgets.TimerCard.class,LifeWidgets.ProgressCard.class};
    static final String[] LABELS={"Calendar","Battery","Device monitor","Quick controls","Sticky note","Countdown","Photo frame","Islamic / Tasbih","Water & activity","Budget","Network","Daily inspiration","App shortcuts","Smart dashboard","World clock","Music controls","Analog clock","Namaz times","Bangladesh holidays","One Touch Screen Lock","Office Duty / Shift","Daily Agenda","Smart Reminders","Ramadan Sehri & Iftar","Sunrise & Sunset","Qibla Direction","Daily Quran & Hadith","Focus Timer","Quick Contacts","Habit Tracker","Smart Alarm","Data Usage","Daily Steps","QR Card","Currency Converter","Birthday & Anniversary","Bill Tracker","Smart Widget Composer","Live Stopwatch","Quick Timer","Day Progress"};
    static final String ACTION="com.essential.widgets.EXTRA_ACTION";
    abstract int kind();
    public static class CalendarCard extends CalendarWidget {}
    public static class BatteryCard extends Extra{int kind(){return 1;}}
    public static class DeviceCard extends Extra{int kind(){return 2;}}
    public static class ControlsCard extends Extra{int kind(){return 3;}}
    public static class NoteCard extends Extra{int kind(){return 4;}}
    public static class EventCard extends Extra{int kind(){return 5;}}
    public static class PhotoCard extends Extra{int kind(){return 6;}}
    public static class PrayerCard extends Extra{int kind(){return 7;}}
    public static class FitnessCard extends Extra{int kind(){return 8;}}
    public static class FinanceCard extends Extra{int kind(){return 9;}}
    public static class NetworkCard extends Extra{int kind(){return 10;}}
    public static class QuoteCard extends Extra{int kind(){return 11;}}
    public static class LauncherCard extends Extra{int kind(){return 12;}}
    public static class DashboardCard extends Extra{int kind(){return 13;}}
    public static class WorldClockCard extends Extra{int kind(){return 14;}}
    public static class MusicCard extends Extra{int kind(){return 15;}}
    static String get(Context c,String key,String fallback){return prefs(c).getString(key,fallback);}
    static int number(Context c,String key,int fallback){return prefs(c).getInt(key,fallback);}
    static String battery(Context c){
        BatteryManager b=(BatteryManager)c.getSystemService(Context.BATTERY_SERVICE);
        int n=b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);return n>=0&&n<=100?n+"%":"Unavailable";
    }
    static String gb(long n){return String.format(Locale.US,"%.1f GB",n/1e9);}
    static String today(){return LocalDate.now().toString();}
    @Override RemoteViews build(Context c,int w,int h){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_extra);
        int k=kind(), color=widgetColor(c,widgetId);
        v.setTextViewText(R.id.extra_title,LABELS[k]);
        for(int i:new int[]{R.id.extra_title,R.id.extra_value,R.id.extra_detail,R.id.extra_clock,R.id.extra_a,R.id.extra_b,R.id.extra_c})v.setTextColor(i,color);
        v.setOnClickPendingIntent(R.id.root,openApp(c));
        String value="",detail="";
        int size=bounded(c,widgetId,"fontSize",22,12,32);
        switch(k){
            case 1:
                value=battery(c);
                Intent b=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if(b!=null){int status=b.getIntExtra(BatteryManager.EXTRA_STATUS,0);
                    detail=(status==BatteryManager.BATTERY_STATUS_CHARGING||status==BatteryManager.BATTERY_STATUS_FULL?"Charging / full":"Not charging")+" · "+(b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,0)/10f)+"°C · "+b.getIntExtra(BatteryManager.EXTRA_VOLTAGE,0)+" mV";}
                button(v,c,R.id.extra_a,"Refresh",0);break;
            case 2:
                ActivityManager am=(ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE);ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
                StatFs fs=new StatFs(Environment.getDataDirectory().getPath());value=gb(mi.availMem)+" RAM free";
                detail=gb(fs.getAvailableBytes())+" storage free · "+Build.MODEL;size=18;button(v,c,R.id.extra_a,"Refresh",0);break;
            case 3:
                value="Quick settings";button(v,c,R.id.extra_a,"Wi-Fi",1);button(v,c,R.id.extra_b,"Bluetooth",2);button(v,c,R.id.extra_c,"Display",3);break;
            case 4:
                value=get(c,"note","");if(value.isEmpty())value="Tap to write a note";size=18;break;
            case 5:
                value=get(c,"eventName","My event");String date=get(c,"eventDate","");
                try{long days=java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(),LocalDate.parse(date));detail=days>=0?days+" days remaining":(-days)+" days ago";}catch(Exception e){detail="Set a date in the app";}break;
            case 6:
                android.graphics.Bitmap photo=BitmapFactory.decodeFile(new java.io.File(c.getFilesDir(),"widget-photo.jpg").getPath());
                if(photo!=null){v.setImageViewBitmap(R.id.extra_photo,photo);v.setViewVisibility(R.id.extra_photo,View.VISIBLE);v.setViewVisibility(R.id.extra_value,View.GONE);}
                else value="Choose a photo in the app";break;
            case 7:
                value="Tasbih  "+number(c,"tasbih",0);
                detail="Hijri: "+HijrahDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy",Locale.ENGLISH))+" AH";
                String times=get(c,"prayerTimes","");if(!times.isEmpty())detail+="\n"+times;
                button(v,c,R.id.extra_a,"+1",4);button(v,c,R.id.extra_b,"Reset",5);size=18;break;
            case 8:
                int cups=get(c,"waterDay","").equals(today())?number(c,"water",0):0;value=cups+" glasses";
                detail="Today's manual water log";button(v,c,R.id.extra_a,"+1",6);button(v,c,R.id.extra_b,"−1",7);break;
            case 9:
                value=get(c,"currency","৳")+" "+get(c,"expense","0");detail="Manual spending · Budget "+get(c,"budget","0");break;
            case 10:
                ConnectivityManager cm=(ConnectivityManager)c.getSystemService(Context.CONNECTIVITY_SERVICE);NetworkCapabilities cap=cm.getNetworkCapabilities(cm.getActiveNetwork());
                value=cap==null?"Offline":cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)?"Mobile data":"Connected";detail="Current network connection";button(v,c,R.id.extra_a,"Settings",1);break;
            case 11:
                String[] quotes={"Make room for what matters.","Small steps make lasting progress.","Begin again with patience.","Focus on what you can do today."};
                value=get(c,"quote","").trim();if(value.isEmpty())value=quotes[(int)Math.floorMod(LocalDate.now().toEpochDay(),quotes.length)];size=18;break;
            case 12:
                value="Favorite shortcuts";button(v,c,R.id.extra_a,"Camera",8);button(v,c,R.id.extra_b,"Clock",9);button(v,c,R.id.extra_c,"Settings",10);break;
            case 13:
                v.setViewVisibility(R.id.extra_clock,View.VISIBLE);
                value=battery(c)+" battery · "+get(c,"temp","--°")+" "+get(c,"city","Dhaka");detail=today()+" · "+Tasks.all(c).length()+" tasks";size=16;break;
            case 14:
                String tz=get(c,"worldZone","Asia/Dhaka");
                v.setViewVisibility(R.id.extra_clock,View.VISIBLE);v.setString(R.id.extra_clock,"setTimeZone",tz);value=tz.replace('_',' ');size=16;break;
            case 15:
                {
                android.media.session.MediaController media=MediaAccess.current(c);
                if(media==null){value="No active music session";detail="Open a player and allow optional media access";button(v,c,R.id.extra_a,"Music",11);}
                else{
                    android.media.MediaMetadata md=media.getMetadata();
                    value=md==null?"Music":md.getString(android.media.MediaMetadata.METADATA_KEY_TITLE);if(value==null)value="Music";
                    detail=md==null?"":md.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST);if(detail==null)detail="";
                    android.media.session.PlaybackState ps=media.getPlaybackState();boolean playing=ps!=null&&ps.getState()==android.media.session.PlaybackState.STATE_PLAYING;
                    button(v,c,R.id.extra_a,"Previous",20);button(v,c,R.id.extra_b,playing?"Pause":"Play",21);button(v,c,R.id.extra_c,"Next",22);size=18;
                }
                break;
                }
        }
        v.setTextViewText(R.id.extra_value,value);v.setTextViewTextSize(R.id.extra_value,android.util.TypedValue.COMPLEX_UNIT_SP,size);
        v.setTextViewText(R.id.extra_detail,detail);
        v.setViewVisibility(R.id.extra_detail,detail.isEmpty()?View.GONE:View.VISIBLE);
        return v;
    }
    private void button(RemoteViews v,Context c,int view,String label,int code){
        v.setViewVisibility(view,View.VISIBLE);v.setTextViewText(view,label);
        if(code==1||code==2||code==3||(code>=8&&code<=11)){
            Intent i=new Intent(c,ShortcutActivity.class).putExtra("code",code);
            v.setOnClickPendingIntent(view,PendingIntent.getActivity(c,code,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        }else v.setOnClickPendingIntent(view,tap(c,ACTION,code));
    }
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);if(!ACTION.equals(i.getAction()))return;
        int code=i.getIntExtra("index",0);
        if(code>=20&&code<=22){
            android.media.session.MediaController mc=MediaAccess.current(c);
            if(mc!=null)try{
                android.media.session.MediaController.TransportControls tc=mc.getTransportControls();
                if(code==20)tc.skipToPrevious();else if(code==22)tc.skipToNext();else{
                    android.media.session.PlaybackState ps=mc.getPlaybackState();
                    if(ps!=null&&ps.getState()==android.media.session.PlaybackState.STATE_PLAYING)tc.pause();else tc.play();
                }
            }catch(Exception ignored){}
            refresh(c,getClass());return;
        }
        android.content.SharedPreferences.Editor e=prefs(c).edit();
        if(code==4)e.putInt("tasbih",number(c,"tasbih",0)+1);if(code==5)e.putInt("tasbih",0);
        if(code==6||code==7){int n=get(c,"waterDay","").equals(today())?number(c,"water",0):0;e.putString("waterDay",today()).putInt("water",Math.max(0,n+(code==6?1:-1)));}
        e.apply();refresh(c,getClass());
    }
}
