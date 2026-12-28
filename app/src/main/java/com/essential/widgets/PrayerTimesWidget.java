package com.essential.widgets;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.widget.RemoteViews;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Five calculated prayer times, refreshed at day and prayer boundaries as Android permits. */
public class PrayerTimesWidget extends Base {
    private static final String REFRESH="com.essential.widgets.PRAYER_REFRESH";
    private static final int[] ROW={R.id.prayer_row0,R.id.prayer_row1,R.id.prayer_row2,R.id.prayer_row3,R.id.prayer_row4};
    private static final int[] NAME={R.id.prayer_name0,R.id.prayer_name1,R.id.prayer_name2,R.id.prayer_name3,R.id.prayer_name4};
    private static final int[] TIME={R.id.prayer_time0,R.id.prayer_time1,R.id.prayer_time2,R.id.prayer_time3,R.id.prayer_time4};
    @Override RemoteViews build(Context c,int w,int h){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_prayer_times);
        String[] values=PrayerSettingsActivity.read(c);
        v.setTextViewText(R.id.prayer_title,"Namaz • "+values[0]);
        float size=Math.max(9f,Math.min(14f,Math.min((w-18)/13f,(h-46)/8f)));
        boolean use24=android.text.format.DateFormat.is24HourFormat(c);
        int[] times=null;int next=-1;
        String upcoming="Check prayer settings";
        try{
            ZonedDateTime now=ZonedDateTime.now(ZoneId.of(values[3]));
            v.setTextViewText(R.id.prayer_date,now.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy",Locale.ENGLISH)));
            times=PrayerSettingsActivity.times(values,now.toLocalDate());
            next=PrayerSchedule.next(times,now);
            if(next>=0)upcoming="Next: "+PrayerSchedule.NAMES[next];
            else{
                try{int[] tomorrow=PrayerSettingsActivity.times(values,now.toLocalDate().plusDays(1));upcoming="Next: Fajr tomorrow "+PrayerSchedule.format(tomorrow[0],use24);}
                catch(Exception e){upcoming="Next: verify local schedule";}
            }
        }catch(Exception e){v.setTextViewText(R.id.prayer_date,"Times unavailable");}
        for(int i=0;i<5;i++){
            boolean active=i==next;
            v.setTextViewText(TIME[i],times==null?"—":PrayerSchedule.format(times[i],use24));
            v.setTextViewTextSize(NAME[i],TypedValue.COMPLEX_UNIT_SP,size);
            v.setTextViewTextSize(TIME[i],TypedValue.COMPLEX_UNIT_SP,size);
            int color=active?0xff2bff7e:0xffffffff;
            v.setTextColor(NAME[i],color);v.setTextColor(TIME[i],color);
            v.setInt(ROW[i],"setBackgroundResource",active?R.drawable.clock_today_glow:0);
        }
        v.setTextViewText(R.id.prayer_next,upcoming);
        v.setOnClickPendingIntent(R.id.prayer_panel,PendingIntent.getActivity(c,0,new Intent(c,PrayerSettingsActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        return v;
    }
    @Override void draw(Context c,AppWidgetManager m,int id){super.draw(c,m,id);schedule(c);}
    private void schedule(Context c){
        if(AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,getClass())).length==0)return;
        String[] values=PrayerSettingsActivity.read(c);
        try{
            ZonedDateTime now=ZonedDateTime.now(ZoneId.of(values[3]));
            ZonedDateTime when=now.toLocalDate().plusDays(1).atStartOfDay(now.getZone()).plusSeconds(2);
            try{
                int[] times=PrayerSettingsActivity.times(values,now.toLocalDate());int next=PrayerSchedule.next(times,now);
                if(next>=0)when=now.toLocalDate().atTime(times[next]/60,times[next]%60).atZone(now.getZone()).plusSeconds(2);
            }catch(IllegalArgumentException ignored){}
            AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
            if(am!=null&&when.isAfter(now))am.set(AlarmManager.RTC,when.toInstant().toEpochMilli(),tap(c,REFRESH,0));
        }catch(Exception ignored){}
    }
    @Override public void onDisabled(Context c){AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(am!=null)am.cancel(tap(c,REFRESH,0));}
    @Override public void onEnabled(Context c){schedule(c);}
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        String a=i.getAction();
        if(REFRESH.equals(a)||Intent.ACTION_DATE_CHANGED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||Intent.ACTION_TIMEZONE_CHANGED.equals(a)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(a))refresh(c,PrayerTimesWidget.class);
    }
}
