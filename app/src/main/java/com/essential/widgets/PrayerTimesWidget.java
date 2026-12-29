package com.essential.widgets;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import java.time.*;

/** Bengali start/end timetable with a launcher-native live countdown and boundary refreshes. */
public class PrayerTimesWidget extends Base {
    private static final String REFRESH="com.essential.widgets.PRAYER_REFRESH";
    private static final int GREEN=0xff2bff7e,WHITE=0xffffffff;
    private static final int[] ROW={R.id.prayer_row0,R.id.prayer_row1,R.id.prayer_row2,R.id.prayer_row3,R.id.prayer_row4};
    private static final int[] NAME={R.id.prayer_name0,R.id.prayer_name1,R.id.prayer_name2,R.id.prayer_name3,R.id.prayer_name4};
    private static final int[] START={R.id.prayer_time0,R.id.prayer_time1,R.id.prayer_time2,R.id.prayer_time3,R.id.prayer_time4};
    private static final int[] END={R.id.prayer_end0,R.id.prayer_end1,R.id.prayer_end2,R.id.prayer_end3,R.id.prayer_end4};
    private static final int[] REMAIN={R.id.prayer_remain0,R.id.prayer_remain1,R.id.prayer_remain2,R.id.prayer_remain3,R.id.prayer_remain4};
    private static final int[] COUNTDOWN={R.id.prayer_countdown0,R.id.prayer_countdown1,R.id.prayer_countdown2,R.id.prayer_countdown3,R.id.prayer_countdown4};
    private static final int[] HEADER={R.id.prayer_col0,R.id.prayer_col1,R.id.prayer_col2,R.id.prayer_col3};
    private static final String[] LABELS={"ওয়াক্ত","শুরু","শেষ","শেষ হতে বাকি"};

    private static String city(String raw){
        if("Dhaka".equalsIgnoreCase(raw.trim()))return "ঢাকা";
        return raw;
    }
    @Override RemoteViews build(Context c,int w,int h){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_prayer_times);
        String[] values=PrayerSettingsActivity.read(c);
        v.setTextViewText(R.id.prayer_city,city(values[0]));
        float scale=Math.max(1f,c.getResources().getDisplayMetrics().scaledDensity/c.getResources().getDisplayMetrics().density);
        float rowHeight=(h-14f)/9.15f;
        float size=Math.max(7f,Math.min(13f,Math.min((w-16f)/23f,rowHeight*.66f)/scale));
        float header=Math.max(7f,Math.min(size,Math.min((w-16f)/28f,rowHeight*.61f)/scale));
        v.setTextViewTextSize(R.id.prayer_title,TypedValue.COMPLEX_UNIT_SP,Math.max(8f,Math.min(size+1,14f)));
        v.setTextViewTextSize(R.id.prayer_city,TypedValue.COMPLEX_UNIT_SP,size);
        for(int id:new int[]{R.id.prayer_date,R.id.prayer_hijri,R.id.prayer_next})v.setTextViewTextSize(id,TypedValue.COMPLEX_UNIT_SP,header);
        for(int i=0;i<4;i++)v.setTextViewTextSize(HEADER[i],TypedValue.COMPLEX_UNIT_SP,header);
        v.setTextViewText(R.id.prayer_col3,w<225?"বাকি সময়":LABELS[3]);

        PrayerTable table=null;
        ZonedDateTime now=null;
        try{
            now=ZonedDateTime.now(ZoneId.of(values[3]));
            v.setTextViewText(R.id.prayer_date,PrayerTable.gregorian(now.toLocalDate(),w<300));
            try{v.setTextViewText(R.id.prayer_hijri,PrayerTable.hijri(now.toLocalDate(),Integer.parseInt(values[9])));}
            catch(Exception ignored){v.setTextViewText(R.id.prayer_hijri,"হিজরি অনুপলব্ধ");}
            table=PrayerSettingsActivity.table(values,now);
        }catch(Exception e){v.setTextViewText(R.id.prayer_date,"সময় যাচাই করুন");}
        for(int i=0;i<5;i++){
            boolean active=table!=null&&table.current==i;
            v.setTextViewText(NAME[i],PrayerTable.NAMES[i]+(table!=null&&table.previousIsha&&i==4?"*":""));
            v.setTextViewText(START[i],table==null?"—":PrayerTable.time(table.rows[i].start,now.getZone()));
            v.setTextViewText(END[i],table==null?"—":PrayerTable.time(table.rows[i].end,now.getZone()));
            for(int id:new int[]{NAME[i],START[i],END[i],REMAIN[i],COUNTDOWN[i]})
                v.setTextViewTextSize(id,TypedValue.COMPLEX_UNIT_SP,size);
            for(int id:new int[]{NAME[i],START[i],END[i]})v.setTextColor(id,active?GREEN:WHITE);
            v.setInt(ROW[i],"setBackgroundResource",active?R.drawable.clock_today_glow:0);
            v.setViewVisibility(REMAIN[i],active?View.GONE:View.VISIBLE);
            v.setViewVisibility(COUNTDOWN[i],active?View.VISIBLE:View.GONE);
            v.setChronometerCountDown(COUNTDOWN[i],true);
            if(active){
                long remaining=Math.max(0,table.rows[i].end.toEpochMilli()-System.currentTimeMillis());
                v.setChronometer(COUNTDOWN[i],SystemClock.elapsedRealtime()+remaining,null,true);
            }else v.setChronometer(COUNTDOWN[i],SystemClock.elapsedRealtime(),null,false);
        }
        String footer;
        if(table==null)footer="সময় অনুপলব্ধ • সেটিংস দেখুন";
        else footer="পরবর্তী ওয়াক্ত: "+PrayerTable.NAMES[table.next]+(table.tomorrowNext?" (আগামীকাল)":"")+(table.previousIsha?" • *গত রাত":"");
        v.setTextViewText(R.id.prayer_next,footer);
        v.setContentDescription(R.id.prayer_next,footer+"। সময় হিসাব করা; স্থানীয় মসজিদের সঙ্গে মিলিয়ে নিন। সময় হালনাগাদ করতে চাপুন।");
        PendingIntent settings=PendingIntent.getActivity(c,0,new Intent(c,PrayerSettingsActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.prayer_city,settings);
        v.setOnClickPendingIntent(R.id.prayer_title,tap(c,REFRESH,0));
        v.setOnClickPendingIntent(R.id.prayer_next,tap(c,REFRESH,0));
        return v;
    }
    @Override void draw(Context c,AppWidgetManager m,int id){super.draw(c,m,id);schedule(c);}
    private void schedule(Context c){
        if(AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,getClass())).length==0)return;
        String[] values=PrayerSettingsActivity.read(c);
        try{
            ZonedDateTime now=ZonedDateTime.now(ZoneId.of(values[3]));
            Instant when=now.toLocalDate().plusDays(1).atStartOfDay(now.getZone()).toInstant();
            try{when=PrayerSettingsActivity.table(values,now).transition;}catch(Exception ignored){}
            AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
            if(am==null)return;
            long ms=Math.max(System.currentTimeMillis()+1000,when.toEpochMilli()+2000);
            PendingIntent alarm=tap(c,REFRESH,0);
            // Exact boundary refresh is optional: user may grant alarm special access in prayer settings.
            if(Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms()){
                try{am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,ms,alarm);return;}
                catch(SecurityException ignored){}
            }
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,ms,alarm);
        }catch(Exception ignored){}
    }
    @Override public void onDisabled(Context c){
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am!=null)am.cancel(tap(c,REFRESH,0));
    }
    @Override public void onEnabled(Context c){schedule(c);}
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        String a=i.getAction();
        if(REFRESH.equals(a)||Intent.ACTION_DATE_CHANGED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||
            Intent.ACTION_TIMEZONE_CHANGED.equals(a)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)||
            Intent.ACTION_BOOT_COMPLETED.equals(a)||AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED.equals(a))
            refresh(c,PrayerTimesWidget.class);
    }
}
