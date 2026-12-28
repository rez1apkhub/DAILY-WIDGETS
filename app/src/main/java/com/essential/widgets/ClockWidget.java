package com.essential.widgets;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Live TextClock and Sunday-first week in one continuous glass panel. */
public class ClockWidget extends Base {
    private static final String MIDNIGHT = "com.essential.widgets.MIDNIGHT";
    private static final int GREEN=0xff2bff7e,WHITE=0xffffffff,RED=0xffff6270;
    private static final int[] DAYS={R.id.day0,R.id.day1,R.id.day2,R.id.day3,R.id.day4,R.id.day5,R.id.day6};
    private static final int[] ACTIVE={R.id.clock_active_day0,R.id.clock_active_day1,R.id.clock_active_day2,R.id.clock_active_day3,R.id.clock_active_day4,R.id.clock_active_day5,R.id.clock_active_day6};
    private static final int[] NUMBERS={R.id.clock_day_number0,R.id.clock_day_number1,R.id.clock_day_number2,R.id.clock_day_number3,R.id.clock_day_number4,R.id.clock_day_number5,R.id.clock_day_number6};
    private static final int[] ACTIVE_NUMBERS={R.id.clock_active_number0,R.id.clock_active_number1,R.id.clock_active_number2,R.id.clock_active_number3,R.id.clock_active_number4,R.id.clock_active_number5,R.id.clock_active_number6};
    private static final int[] NORMAL_BOX={R.id.clock_day_box0,R.id.clock_day_box1,R.id.clock_day_box2,R.id.clock_day_box3,R.id.clock_day_box4,R.id.clock_day_box5,R.id.clock_day_box6};
    private static final int[] ACTIVE_BOX={R.id.clock_active_box0,R.id.clock_active_box1,R.id.clock_active_box2,R.id.clock_active_box3,R.id.clock_active_box4,R.id.clock_active_box5,R.id.clock_active_box6};
    @Override RemoteViews build(Context c,int width,int height){
        width=Math.max(100,width);height=Math.max(75,height);
        boolean expanded=WeekGrid.expanded(width,height);
        int inner=width-14;int left=expanded?(inner-3)/2:inner,right=inner-left-3;
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_clock_dual);
        v.setViewVisibility(R.id.clock_week_card,expanded?View.VISIBLE:View.GONE);
        v.setViewVisibility(R.id.clock_section_divider,expanded?View.VISIBLE:View.GONE);
        v.setImageViewBitmap(R.id.bg,background(c,widgetId,width,height));
        // The semantic colors are intentional: glass text-color overrides do not replace them.
        float timeSize=Math.max(22f,Math.min(48f,Math.min((left-12f)/3.45f,(height-15f)*.49f)));
        float secondsSize=Math.max(9f,Math.min(16f,timeSize*.33f));
        float dateSize=Math.max(10f,Math.min(17f,Math.min((left-12f)/9.2f,(height-10f)*.16f)));
        v.setTextViewTextSize(R.id.time,TypedValue.COMPLEX_UNIT_SP,timeSize);
        v.setTextViewTextSize(R.id.seconds,TypedValue.COMPLEX_UNIT_SP,secondsSize);
        v.setTextViewTextSize(R.id.ampm,TypedValue.COMPLEX_UNIT_SP,Math.max(8f,secondsSize*.72f));
        v.setTextViewTextSize(R.id.weekday,TypedValue.COMPLEX_UNIT_SP,dateSize);
        v.setTextViewTextSize(R.id.date,TypedValue.COMPLEX_UNIT_SP,dateSize);
        v.setTextColor(R.id.time,GREEN);v.setTextColor(R.id.seconds,GREEN);v.setTextColor(R.id.ampm,GREEN);
        v.setTextColor(R.id.weekday,WHITE);v.setTextColor(R.id.date,WHITE);
        LocalDate today=LocalDate.now();
        LocalDate[] days=WeekGrid.days(today);
        float cellWidth=Math.max(14f,(right-8f)/4f);
        float scale=Math.max(1f,c.getResources().getDisplayMetrics().scaledDensity/c.getResources().getDisplayMetrics().density);
        float weekSize=Math.max(7f,Math.min(11f,(cellWidth-4f)*.46f/scale));
        float numberSize=Math.max(9f,Math.min(14f,weekSize*1.22f));
        for(int i=0;i<7;i++){
            LocalDate d=days[i];
            boolean current=d.equals(today);
            String day=d.format(DateTimeFormatter.ofPattern("EEE",Locale.ENGLISH)).toUpperCase(Locale.ENGLISH);
            // Use a two-letter label on unusually narrow/high-font-scale launchers.
            if(cellWidth<23f||scale>1.20f)day=day.substring(0,2);
            String number=Integer.toString(d.getDayOfMonth());
            v.setTextViewText(DAYS[i],day);v.setTextViewText(ACTIVE[i],day);
            v.setTextViewText(NUMBERS[i],number);v.setTextViewText(ACTIVE_NUMBERS[i],number);
            v.setTextViewTextSize(DAYS[i],TypedValue.COMPLEX_UNIT_SP,weekSize);
            v.setTextViewTextSize(ACTIVE[i],TypedValue.COMPLEX_UNIT_SP,weekSize);
            v.setTextViewTextSize(NUMBERS[i],TypedValue.COMPLEX_UNIT_SP,numberSize);
            v.setTextViewTextSize(ACTIVE_NUMBERS[i],TypedValue.COMPLEX_UNIT_SP,numberSize);
            int color=WeekGrid.holiday(d)?RED:WHITE;
            v.setTextColor(DAYS[i],color);v.setTextColor(NUMBERS[i],color);
            v.setViewVisibility(NORMAL_BOX[i],current?View.GONE:View.VISIBLE);
            v.setViewVisibility(ACTIVE_BOX[i],current?View.VISIBLE:View.GONE);
            String desc=d.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",Locale.ENGLISH));
            v.setContentDescription(DAYS[i],desc+(WeekGrid.holiday(d)?", holiday":""));
            v.setContentDescription(ACTIVE[i],desc+", today"+(WeekGrid.holiday(d)?", holiday":""));
        }
        v.setOnClickPendingIntent(R.id.clock_time_card,openApp(c));
        v.setOnClickPendingIntent(R.id.clock_week_card,openApp(c));
        return v;
    }
    @Override void draw(Context c,AppWidgetManager m,int id){
        widgetId=id;
        Bundle o=m.getAppWidgetOptions(id);
        if(android.os.Build.VERSION.SDK_INT>=31){
            java.util.ArrayList<android.util.SizeF> sizes=o.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES);
            if(sizes!=null&&!sizes.isEmpty()){
                java.util.Map<android.util.SizeF,RemoteViews> variants=new java.util.LinkedHashMap<>();
                for(android.util.SizeF s:sizes){
                    if(s==null||s.getWidth()<=0||s.getHeight()<=0)continue;
                    variants.put(s,build(c,Math.round(s.getWidth()),Math.round(s.getHeight())));
                    if(variants.size()>=4)break;
                }
                if(!variants.isEmpty()){m.updateAppWidget(id,new RemoteViews(variants));return;}
            }
        }
        int w=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,0);
        int h=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,0);
        m.updateAppWidget(id,build(c,w>0?w:320,h>0?h:140));
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){super.onUpdate(c,m,ids);scheduleMidnight(c);}
    @Override public void onEnabled(Context c){scheduleMidnight(c);}
    @Override public void onDisabled(Context c){
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am!=null)am.cancel(tap(c,MIDNIGHT,0));
    }
    private void scheduleMidnight(Context c){
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        if(m.getAppWidgetIds(new ComponentName(c,getClass())).length==0)return;
        ZonedDateTime next=LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).plusSeconds(3);
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am!=null)am.set(AlarmManager.RTC,next.toInstant().toEpochMilli(),tap(c,MIDNIGHT,0));
    }
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        String a=i.getAction();
        if(MIDNIGHT.equals(a)||Intent.ACTION_DATE_CHANGED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)
            ||Intent.ACTION_TIMEZONE_CHANGED.equals(a)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)){
            refresh(c,ClockWidget.class);scheduleMidnight(c);
        }
    }
}
