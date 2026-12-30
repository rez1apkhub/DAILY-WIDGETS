package com.essential.widgets;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** A month grid and three-date section in one responsive glass panel. */
abstract class CalendarWidget extends Base {
    private static final int HOLIDAY_RED=0xffff6373;
    private static final String NAV = "com.essential.widgets.CALENDAR_NAVIGATE";
    private static String monthKey(int id){return "widget."+id+".calendarMonth";}
    private YearMonth displayed(Context c,LocalDate today,int id){return CalendarGrid.viewed(YearMonth.from(today),prefs(c).getString(monthKey(id),""));}
    private PendingIntent nav(Context c,int direction){
        Intent i=new Intent(c,getClass()).setAction(NAV).setData(Uri.parse("dailywidgets://calendar/"+widgetId+"/"+direction))
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId).putExtra("direction",direction);
        return PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    private static final String MIDNIGHT = "com.essential.widgets.CALENDAR_MIDNIGHT";
    private static final int[] DAYS = {
        R.id.calendar_day_0, R.id.calendar_day_1, R.id.calendar_day_2, R.id.calendar_day_3, R.id.calendar_day_4, R.id.calendar_day_5, R.id.calendar_day_6, R.id.calendar_day_7, R.id.calendar_day_8, R.id.calendar_day_9, R.id.calendar_day_10, R.id.calendar_day_11, R.id.calendar_day_12, R.id.calendar_day_13, R.id.calendar_day_14, R.id.calendar_day_15, R.id.calendar_day_16, R.id.calendar_day_17, R.id.calendar_day_18, R.id.calendar_day_19, R.id.calendar_day_20, R.id.calendar_day_21, R.id.calendar_day_22, R.id.calendar_day_23, R.id.calendar_day_24, R.id.calendar_day_25, R.id.calendar_day_26, R.id.calendar_day_27, R.id.calendar_day_28, R.id.calendar_day_29, R.id.calendar_day_30, R.id.calendar_day_31, R.id.calendar_day_32, R.id.calendar_day_33, R.id.calendar_day_34, R.id.calendar_day_35, R.id.calendar_day_36, R.id.calendar_day_37, R.id.calendar_day_38, R.id.calendar_day_39, R.id.calendar_day_40, R.id.calendar_day_41
    };
    private static final int[] ROWS = {R.id.calendar_row_0, R.id.calendar_row_1, R.id.calendar_row_2, R.id.calendar_row_3, R.id.calendar_row_4, R.id.calendar_row_5};
    private static final int[] HEADERS = {R.id.calendar_weekday_0, R.id.calendar_weekday_1, R.id.calendar_weekday_2, R.id.calendar_weekday_3, R.id.calendar_weekday_4, R.id.calendar_weekday_5, R.id.calendar_weekday_6};
    private static final String[] SHORT_WEEK = {"Su","Mo","Tu","We","Th","Fr","Sa"};
    private static final String[] LONG_WEEK = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};

    @Override RemoteViews build(Context c, int width, int height) {
        width = Math.max(100,width);
        height = Math.max(100,height);
        boolean expanded = CalendarGrid.expanded(width,height);
        int inner=width-14;
        int monthWidth = expanded ? Math.round((inner-4)*.60f) : inner;
        int detailWidth = Math.max(68,inner-monthWidth-4);
        LocalDate now = LocalDate.now();
        LocalDate viewing=displayed(c,now,widgetId).atDay(1);
        int[] dates = CalendarGrid.cells(viewing);
        int rows = CalendarGrid.rows(viewing);
        int textColor = widgetColor(c,widgetId);
        // Base font can be customized; adapt to the tightest cell dimension.
        float requested = bounded(c,widgetId,"fontSize",22,12,32);
        float rowHeight = (height-54f)/rows;
        // Account for the launcher font scale and leave clear space between all columns.
        float scale=Math.max(1f,c.getResources().getDisplayMetrics().scaledDensity/c.getResources().getDisplayMetrics().density);
        float cell=(monthWidth-7f)/7f;
        float daySize = Math.max(6.5f,Math.min(Math.min(14f,requested),Math.min((cell-2f)*.66f/scale,(rowHeight-1f)*.65f/scale)));
        float titleSize = Math.max(8f,Math.min(14f,Math.min(requested,(monthWidth-44f)/6.4f/scale)));
        float headerSize = Math.max(6f,Math.min(10f,(cell-1f)*.48f/scale));
        float detailSize = Math.max(8f,Math.min(13f,Math.min((detailWidth-12f)/8.5f/scale,(height-25f)/10.5f/scale)));
        float labelSize = Math.max(8f,Math.min(11f,detailSize*.80f));
        RemoteViews v = new RemoteViews(c.getPackageName(),R.layout.widget_calendar);
        v.setViewVisibility(R.id.calendar_date_card, expanded ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.calendar_section_divider,expanded?View.VISIBLE:View.GONE);
        v.setImageViewBitmap(R.id.bg,background(c,widgetId,width,height));
        v.setTextViewText(R.id.calendar_month_title,viewing.format(DateTimeFormatter.ofPattern(monthWidth<165?"MMM yyyy":"MMMM yyyy",Locale.ENGLISH)));
        v.setTextColor(R.id.calendar_month_title,textColor);
        v.setTextViewTextSize(R.id.calendar_month_title,TypedValue.COMPLEX_UNIT_SP,titleSize);
        for(int i=0;i<7;i++){
            v.setTextViewText(HEADERS[i],cell>=25f&&scale<=1.1f?LONG_WEEK[i]:SHORT_WEEK[i]);
            v.setTextColor(HEADERS[i],i>=5?HOLIDAY_RED:0xffc6efff);
            v.setTextViewTextSize(HEADERS[i],TypedValue.COMPLEX_UNIT_SP,headerSize);
        }
        for(int r=0;r<ROWS.length;r++)v.setViewVisibility(ROWS[r],r<rows?View.VISIBLE:View.GONE);
        for(int i=0;i<DAYS.length;i++){
            int day=dates[i];
            LocalDate date=day==0?null:viewing.withDayOfMonth(day);
            boolean selected=CalendarGrid.todayCell(now,date);
            boolean red=date!=null&&BangladeshHolidays.red(date);
            boolean official=date!=null&&BangladeshHolidays.governmentHoliday(date);
            v.setTextViewText(DAYS[i],day==0?"":Integer.toString(day));
            v.setTextViewTextSize(DAYS[i],TypedValue.COMPLEX_UNIT_SP,daySize);
            // Red holiday typography is retained even if today is a holiday.
            v.setTextColor(DAYS[i],red?HOLIDAY_RED:selected?0xff062914:textColor);
            v.setInt(DAYS[i],"setBackgroundResource",selected?(red?R.drawable.calendar_holiday_today:R.drawable.calendar_today):0);
            String desc=date==null?"":date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH))+
                (selected?", today":"")+(official?", scheduled Bangladesh government holiday":"")+
                (date!=null&&BangladeshHolidays.weekend(date)?", weekend":"");
            v.setContentDescription(DAYS[i],desc);
        }
        if(expanded){
            String english=now.format(DateTimeFormatter.ofPattern("EEEE",Locale.ENGLISH))+"\n"+now.format(DateTimeFormatter.ofPattern("d MMM yyyy",Locale.ENGLISH));
            String hijri;
            try{
                int correction=Integer.parseInt(prefs(c).getString("prayerHijriOffset","0"));
                if(correction < -2 || correction > 2)correction=0;
                String full=PrayerTable.hijri(now,correction);
                hijri=full.endsWith(" হিজরি")?full.substring(0,full.length()-" হিজরি".length()):full;
                if(hijri.length()>19&&detailWidth<125){
                    int lastSpace=hijri.lastIndexOf(' ');
                    if(lastSpace>0)hijri=hijri.substring(0,lastSpace)+"\n"+hijri.substring(lastSpace+1);
                }
            }catch(Exception e){hijri="অনুপলব্ধ";}
            int[] labels={R.id.calendar_label_bangla,R.id.calendar_label_hijri};
            int[] values={R.id.calendar_value_english,R.id.calendar_value_bangla,R.id.calendar_value_hijri};
            String[] content={english,BanglaDate.format(now),hijri};
            for(int label:labels)v.setTextViewTextSize(label,TypedValue.COMPLEX_UNIT_SP,labelSize);
            for(int i=0;i<3;i++){
                v.setTextViewTextSize(values[i],TypedValue.COMPLEX_UNIT_SP,detailSize);
                v.setTextColor(values[i],textColor);
                v.setTextViewText(values[i],content[i]);
            }
        }
        v.setOnClickPendingIntent(R.id.calendar_prev,nav(c,-1));
        v.setOnClickPendingIntent(R.id.calendar_next,nav(c,1));
        v.setOnClickPendingIntent(R.id.calendar_month_title,nav(c,0));
        v.setContentDescription(R.id.calendar_month_title,viewing.format(DateTimeFormatter.ofPattern("MMMM yyyy",Locale.ENGLISH))+". Tap to return to current month.");
        v.setContentDescription(R.id.calendar_date_card,"Today's English, Bangla and Hijri dates");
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
        String action=i.getAction();
        if(NAV.equals(action)){
            int id=i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);
            int direction=i.getIntExtra("direction",99);
            if(direction < -1 || direction > 1)return;
            AppWidgetManager m=AppWidgetManager.getInstance(c);
            for(int own:m.getAppWidgetIds(new ComponentName(c,getClass())))if(own==id){
                LocalDate today=LocalDate.now();
                YearMonth current=YearMonth.from(today),viewing=displayed(c,today,id);
                YearMonth target=CalendarGrid.move(current,viewing,direction);
                android.content.SharedPreferences.Editor e=prefs(c).edit();
                if(target.equals(current))e.remove(monthKey(id));else e.putString(monthKey(id),target.toString());
                e.apply();draw(c,m,id);break;
            }
            return;
        }
        super.onReceive(c,i);
        if(MIDNIGHT.equals(action)||Intent.ACTION_DATE_CHANGED.equals(action)||Intent.ACTION_TIME_CHANGED.equals(action)
                ||Intent.ACTION_TIMEZONE_CHANGED.equals(action)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)){
            Base.refresh(c,getClass());scheduleMidnight(c);
        }
    }
}
