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
import java.time.ZonedDateTime;
import java.time.chrono.HijrahDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** A month grid and three-date section in one responsive glass panel. */
abstract class CalendarWidget extends Base {
    private static final String MIDNIGHT = "com.essential.widgets.CALENDAR_MIDNIGHT";
    private static final int[] DAYS = {
        R.id.calendar_day_0, R.id.calendar_day_1, R.id.calendar_day_2, R.id.calendar_day_3, R.id.calendar_day_4, R.id.calendar_day_5, R.id.calendar_day_6, R.id.calendar_day_7, R.id.calendar_day_8, R.id.calendar_day_9, R.id.calendar_day_10, R.id.calendar_day_11, R.id.calendar_day_12, R.id.calendar_day_13, R.id.calendar_day_14, R.id.calendar_day_15, R.id.calendar_day_16, R.id.calendar_day_17, R.id.calendar_day_18, R.id.calendar_day_19, R.id.calendar_day_20, R.id.calendar_day_21, R.id.calendar_day_22, R.id.calendar_day_23, R.id.calendar_day_24, R.id.calendar_day_25, R.id.calendar_day_26, R.id.calendar_day_27, R.id.calendar_day_28, R.id.calendar_day_29, R.id.calendar_day_30, R.id.calendar_day_31, R.id.calendar_day_32, R.id.calendar_day_33, R.id.calendar_day_34, R.id.calendar_day_35, R.id.calendar_day_36, R.id.calendar_day_37, R.id.calendar_day_38, R.id.calendar_day_39, R.id.calendar_day_40, R.id.calendar_day_41
    };
    private static final int[] ROWS = {R.id.calendar_row_0, R.id.calendar_row_1, R.id.calendar_row_2, R.id.calendar_row_3, R.id.calendar_row_4, R.id.calendar_row_5};
    private static final int[] HEADERS = {R.id.calendar_weekday_0, R.id.calendar_weekday_1, R.id.calendar_weekday_2, R.id.calendar_weekday_3, R.id.calendar_weekday_4, R.id.calendar_weekday_5, R.id.calendar_weekday_6};
    private static final String[] SHORT_WEEK = {"Mo","Tu","We","Th","Fr","Sa","Su"};
    private static final String[] LONG_WEEK = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};

    @Override RemoteViews build(Context c, int width, int height) {
        width = Math.max(100,width);
        height = Math.max(100,height);
        boolean expanded = CalendarGrid.expanded(width,height);
        int inner=width-14;
        int monthWidth = expanded ? Math.round((inner-4)*.60f) : inner;
        int detailWidth = Math.max(68,inner-monthWidth-4);
        LocalDate now = LocalDate.now();
        int[] dates = CalendarGrid.cells(now);
        int rows = CalendarGrid.rows(now);
        int textColor = widgetColor(c,widgetId);
        // Base font can be customized; adapt to the tightest cell dimension.
        float requested = bounded(c,widgetId,"fontSize",22,12,32);
        float rowHeight = (height-46f)/rows;
        // Account for the launcher font scale and leave clear space between all columns.
        float scale=Math.max(1f,c.getResources().getDisplayMetrics().scaledDensity/c.getResources().getDisplayMetrics().density);
        float cell=(monthWidth-14f)/7f;
        float daySize = Math.max(8f,Math.min(Math.min(14f,requested),Math.min((cell-3f)*.59f/scale,(rowHeight-2f)*.62f/scale)));
        float titleSize = Math.max(10f,Math.min(14f,Math.min(requested,(monthWidth-14f)/10f/scale)));
        float headerSize = Math.max(7f,Math.min(10f,(cell-2f)*.43f/scale));
        float detailSize = Math.max(8f,Math.min(13f,Math.min((detailWidth-12f)/8.5f/scale,(height-25f)/10.5f/scale)));
        float labelSize = Math.max(8f,Math.min(11f,detailSize*.80f));
        RemoteViews v = new RemoteViews(c.getPackageName(),R.layout.widget_calendar);
        v.setViewVisibility(R.id.calendar_date_card, expanded ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.calendar_section_divider,expanded?View.VISIBLE:View.GONE);
        v.setImageViewBitmap(R.id.bg,background(c,widgetId,width,height));
        v.setTextViewText(R.id.calendar_month_title,now.format(DateTimeFormatter.ofPattern(monthWidth<165?"MMM yyyy":"MMMM yyyy",Locale.ENGLISH)));
        v.setTextColor(R.id.calendar_month_title,textColor);
        v.setTextViewTextSize(R.id.calendar_month_title,TypedValue.COMPLEX_UNIT_SP,titleSize);
        for(int i=0;i<7;i++){
            v.setTextViewText(HEADERS[i],cell>=25f&&scale<=1.1f?LONG_WEEK[i]:SHORT_WEEK[i]);
            v.setTextColor(HEADERS[i],0xffc6efff);
            v.setTextViewTextSize(HEADERS[i],TypedValue.COMPLEX_UNIT_SP,headerSize);
        }
        for(int r=0;r<ROWS.length;r++)v.setViewVisibility(ROWS[r],r<rows?View.VISIBLE:View.GONE);
        for(int i=0;i<DAYS.length;i++){
            int day=dates[i];
            boolean selected=day==now.getDayOfMonth();
            v.setTextViewText(DAYS[i],day==0?"":Integer.toString(day));
            v.setTextViewTextSize(DAYS[i],TypedValue.COMPLEX_UNIT_SP,daySize);
            v.setTextColor(DAYS[i], selected ? 0xff062914 : textColor);
            v.setInt(DAYS[i],"setBackgroundResource",selected?R.drawable.calendar_today:0);
            v.setContentDescription(DAYS[i], day==0?"":(now.withDayOfMonth(day).format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH))+(selected?", today":"")));
        }
        if(expanded){
            String english=now.format(DateTimeFormatter.ofPattern("EEEE",Locale.ENGLISH))+"\n"+now.format(DateTimeFormatter.ofPattern("d MMM yyyy",Locale.ENGLISH));
            String hijri;
            try{ hijri=HijrahDate.from(now).format(DateTimeFormatter.ofPattern("d MMM yyyy",Locale.ENGLISH))+" AH"; }
            catch(java.time.DateTimeException e){hijri="Unavailable";}
            int[] labels={R.id.calendar_label_english,R.id.calendar_label_bangla,R.id.calendar_label_hijri};
            int[] values={R.id.calendar_value_english,R.id.calendar_value_bangla,R.id.calendar_value_hijri};
            String[] content={english,BanglaDate.format(now),hijri};
            for(int i=0;i<3;i++){
                v.setTextViewTextSize(labels[i],TypedValue.COMPLEX_UNIT_SP,labelSize);
                v.setTextViewTextSize(values[i],TypedValue.COMPLEX_UNIT_SP,detailSize);
                v.setTextColor(values[i],textColor);
                v.setTextViewText(values[i],content[i]);
            }
        }
        v.setOnClickPendingIntent(R.id.calendar_month_card,openApp(c));
        v.setOnClickPendingIntent(R.id.calendar_date_card,openApp(c));
        return v;
    }

    @Override void draw(Context c, AppWidgetManager manager, int id) {
        // Preserve the existing widget provider ID and its independent style settings.
        widgetId = id;
        Bundle options=manager.getAppWidgetOptions(id);
        int width=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,0);
        int height=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,0);
        // On newer launchers, the exact size list lets RemoteViews select the correct
        // card arrangement across portrait/landscape and foldable layouts.
        if(android.os.Build.VERSION.SDK_INT>=31){
            java.util.ArrayList<android.util.SizeF> sizes=options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES);
            if(sizes!=null&&!sizes.isEmpty()){
                java.util.Map<android.util.SizeF,RemoteViews> variants=new java.util.LinkedHashMap<>();
                for(android.util.SizeF size:sizes){
                    if(size==null||size.getWidth()<=0||size.getHeight()<=0)continue;
                    variants.put(size,build(c,Math.round(size.getWidth()),Math.round(size.getHeight())));
                    if(variants.size()>=4)break;
                }
                if(!variants.isEmpty()){manager.updateAppWidget(id,new RemoteViews(variants));return;}
            }
        }
        manager.updateAppWidget(id,build(c,width>0?width:320,height>0?height:160));
    }

    @Override public void onUpdate(Context c,AppWidgetManager manager,int[] ids){
        super.onUpdate(c,manager,ids);scheduleMidnight(c);
    }
    @Override public void onEnabled(Context c){scheduleMidnight(c);}
    @Override public void onDisabled(Context c){
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am!=null)am.cancel(midnight(c));
    }
    private PendingIntent midnight(Context c){return PendingIntent.getBroadcast(c,72,new Intent(c,getClass()).setAction(MIDNIGHT),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    private void scheduleMidnight(Context c){
        AppWidgetManager manager=AppWidgetManager.getInstance(c);
        if(manager.getAppWidgetIds(new ComponentName(c,getClass())).length==0)return;
        ZonedDateTime next=LocalDate.now().plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).plusSeconds(3);
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am!=null)am.set(AlarmManager.RTC,next.toInstant().toEpochMilli(),midnight(c));
    }
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        String action=i.getAction();
        if(MIDNIGHT.equals(action)||Intent.ACTION_DATE_CHANGED.equals(action)||Intent.ACTION_TIME_CHANGED.equals(action)
                ||Intent.ACTION_TIMEZONE_CHANGED.equals(action)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)){
            Base.refresh(c,getClass());scheduleMidnight(c);
        }
    }
}
