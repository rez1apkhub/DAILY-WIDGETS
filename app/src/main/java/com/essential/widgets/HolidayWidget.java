package com.essential.widgets;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.time.*;
import java.util.List;

/** Bangladesh national holiday snapshot: next date and the complete current month. */
public class HolidayWidget extends Base {
    private static final String REFRESH="com.essential.widgets.HOLIDAY_MIDNIGHT";
    private static final int GREEN=0xff2bff7e,WHITE=0xffffffff,RED=0xffffb0b7;
    private static final int[] ROW={R.id.holiday_row0,R.id.holiday_row1,R.id.holiday_row2,R.id.holiday_row3,R.id.holiday_row4};
    private static final int[] RANGE={R.id.holiday_range0,R.id.holiday_range1,R.id.holiday_range2,R.id.holiday_range3,R.id.holiday_range4};
    private static final int[] EVENT={R.id.holiday_event0,R.id.holiday_event1,R.id.holiday_event2,R.id.holiday_event3,R.id.holiday_event4};
    private static String bn(long value){return PrayerTable.digits(Long.toString(value));}
    private static String date(LocalDate value,boolean compact){return PrayerTable.gregorian(value,compact);}
    private static String name(BangladeshHolidays.Holiday h){return h.name+(h.tentative?"*":"");}
    private static String groupName(BangladeshHolidays.Group g){return g.name+(g.tentative?"*":"");}

    @Override RemoteViews build(Context c,int width,int height){
        boolean compact=width<205||height<150;
        RemoteViews v=new RemoteViews(c.getPackageName(),compact?R.layout.widget_holiday_compact:R.layout.widget_holiday);
        LocalDate today=LocalDate.now(BangladeshHolidays.ZONE);
        YearMonth month=YearMonth.from(today);
        BangladeshHolidays.Holiday next=BangladeshHolidays.next(today);
        List<BangladeshHolidays.Holiday> days=BangladeshHolidays.month(month);
        List<BangladeshHolidays.Group> groups=BangladeshHolidays.groups(month);
        boolean footnote=next!=null&&next.tentative;
        for(BangladeshHolidays.Group g:groups)footnote|=g.tentative;
        float scale=Math.max(1f,c.getResources().getDisplayMetrics().scaledDensity/c.getResources().getDisplayMetrics().density);
        float main=Math.max(compact?7.8f:9f,Math.min(15f,Math.min((width-22f)/21f,(height-32f)*.095f)/scale));
        float title=Math.max(8f,Math.min(12f,main*.85f));
        float dateFont=Math.max(8f,Math.min(12f,main*.78f));
        float number=Math.max(15f,Math.min(compact?21f:36f,Math.min((width-20f)*.115f,(height-40f)*.23f)/scale));
        float rowFont=Math.max(7f,Math.min(12f,Math.min((width-20f)/24f,(height-48f)*.47f/Math.max(2,groups.size())*.79f)/scale));
        v.setTextViewTextSize(R.id.holiday_top_label,TypedValue.COMPLEX_UNIT_SP,title);
        v.setTextViewTextSize(R.id.holiday_days,TypedValue.COMPLEX_UNIT_SP,number);
        v.setTextViewTextSize(R.id.holiday_remaining_label,TypedValue.COMPLEX_UNIT_SP,dateFont);
        v.setTextViewTextSize(R.id.holiday_name,TypedValue.COMPLEX_UNIT_SP,main);
        v.setTextViewTextSize(R.id.holiday_date,TypedValue.COMPLEX_UNIT_SP,dateFont);
        v.setTextViewTextSize(R.id.holiday_month_title,TypedValue.COMPLEX_UNIT_SP,title);
        v.setTextViewTextSize(R.id.holiday_month_count,TypedValue.COMPLEX_UNIT_SP,dateFont);
        v.setTextViewTextSize(R.id.holiday_empty,TypedValue.COMPLEX_UNIT_SP,rowFont);
        v.setTextViewTextSize(R.id.holiday_footnote,TypedValue.COMPLEX_UNIT_SP,Math.max(7f,Math.min(9f,rowFont*.8f)));
        v.setTextViewText(R.id.holiday_month_title,compact?"এই মাসের ছুটি":(width>=300?"এই মাসের ছুটি · ":"")+BangladeshHolidays.monthTitle(month)+(width<300?"-এর ছুটি":""));
        v.setTextViewText(R.id.holiday_month_count,BangladeshHolidays.covered(today.getYear())?bn(days.size())+" দিন":"—");
        if(next!=null){
            long remaining=BangladeshHolidays.remaining(today,next);
            v.setTextViewText(R.id.holiday_top_label,remaining==0?"আজকের সরকারি ছুটি":"পরবর্তী সরকারি ছুটি");
            v.setTextViewText(R.id.holiday_days,remaining==0?"আজ":bn(remaining));
            v.setTextViewText(R.id.holiday_remaining_label,remaining==0?"সরকারি ছুটি":"দিন বাকি");
            v.setTextViewText(R.id.holiday_name,name(next));
            v.setTextViewText(R.id.holiday_date,compact?date(next.date,true).split(",")[0]+", "+PrayerTable.digits(next.date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))):date(next.date,width<285));
            v.setContentDescription(R.id.holiday_name,name(next)+", "+date(next.date,false)+", "+bn(remaining)+" দিন বাকি");
        }else{
            v.setTextViewText(R.id.holiday_top_label,"পরবর্তী সরকারি ছুটি");
            v.setTextViewText(R.id.holiday_days,"—");
            v.setTextViewText(R.id.holiday_remaining_label,"দিন বাকি");
            v.setTextViewText(R.id.holiday_name,"তালিকা হালনাগাদ প্রয়োজন");
            v.setTextViewText(R.id.holiday_date,"পরবর্তী ঘোষিত তারিখ যোগ হয়নি");
        }
        v.setViewVisibility(R.id.holiday_empty,groups.isEmpty()?View.VISIBLE:View.GONE);
        v.setTextViewText(R.id.holiday_empty,BangladeshHolidays.covered(today.getYear())?"এ মাসে তালিকাভুক্ত সরকারি ছুটি নেই":"এ বছরের সরকারি ছুটির তালিকা যোগ হয়নি");
        int limit=compact?Math.max(1,Math.min(ROW.length,(height-94)/18)):ROW.length;
        for(int i=0;i<ROW.length;i++){
            boolean show=i<groups.size()&&i<limit;
            v.setViewVisibility(ROW[i],show?View.VISIBLE:View.GONE);
            if(!show)continue;
            BangladeshHolidays.Group g=groups.get(i);
            boolean active=!today.isBefore(g.start)&&!today.isAfter(g.end);
            v.setTextViewText(RANGE[i],BangladeshHolidays.groupDates(g));
            v.setTextViewText(EVENT[i],groupName(g));
            v.setTextViewTextSize(RANGE[i],TypedValue.COMPLEX_UNIT_SP,rowFont);
            v.setTextViewTextSize(EVENT[i],TypedValue.COMPLEX_UNIT_SP,rowFont);
            v.setTextColor(RANGE[i],active?GREEN:RED);
            v.setTextColor(EVENT[i],active?GREEN:WHITE);
            v.setInt(ROW[i],"setBackgroundResource",active?R.drawable.clock_today_glow:0);
            v.setContentDescription(ROW[i],date(g.start,false)+(g.start.equals(g.end)?"":" থেকে "+date(g.end,false))+" "+groupName(g));
        }
        String note=groups.size()>limit?(footnote?"* চাঁদ সাপেক্ষ · আরও ›":"আরও ছুটি দেখতে চাপুন ›"):"* চাঁদ দেখা সাপেক্ষ";
        v.setViewVisibility(R.id.holiday_footnote,footnote||groups.size()>limit?View.VISIBLE:View.GONE);
        v.setTextViewText(R.id.holiday_footnote,note);
        PendingIntent details=PendingIntent.getActivity(c,51,new Intent(c,Details.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.holiday_panel,details);
        return v;
    }
    @Override void draw(Context c,AppWidgetManager m,int id){super.draw(c,m,id);schedule(c);}
    private void schedule(Context c){
        if(AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,getClass())).length==0)return;
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am==null)return;
        long next=LocalDate.now(BangladeshHolidays.ZONE).plusDays(1).atStartOfDay(BangladeshHolidays.ZONE).plusSeconds(2).toInstant().toEpochMilli();
        PendingIntent alarm=tap(c,REFRESH,0);
        if(Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms()){
            try{am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,alarm);return;}
            catch(SecurityException ignored){}
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,alarm);
    }
    @Override public void onEnabled(Context c){schedule(c);}
    @Override public void onDisabled(Context c){
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(am!=null)am.cancel(tap(c,REFRESH,0));
    }
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        String a=i.getAction();
        if(REFRESH.equals(a)||Intent.ACTION_DATE_CHANGED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||Intent.ACTION_TIMEZONE_CHANGED.equals(a)||
           Intent.ACTION_BOOT_COMPLETED.equals(a)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)||AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED.equals(a))
            refresh(c,HolidayWidget.class);
    }

    /** Tap the widget to see full names and all dates, including on compact launchers. */
    public static class Details extends Activity {
        private LinearLayout page;
        private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
        private TextView line(String s,float size,int color,boolean bold){
            TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(size);
            if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setPadding(dp(6),dp(5),dp(6),dp(5));page.addView(t,new LinearLayout.LayoutParams(-1,-2));
            return t;
        }
        @Override protected void onCreate(Bundle b){
            super.onCreate(b);
            ScrollView scroll=new ScrollView(this);scroll.setFitsSystemWindows(true);scroll.setFillViewport(true);
            scroll.setBackgroundColor(0xff0e1b2e);
            page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(16),dp(16),dp(16),dp(24));
            scroll.addView(page);setContentView(scroll);
        }
        @Override protected void onResume(){
            super.onResume();if(page==null)return;
            Base.refresh(this,HolidayWidget.class);page.removeAllViews();
            LocalDate today=LocalDate.now(BangladeshHolidays.ZONE);
            YearMonth month=YearMonth.from(today);
            BangladeshHolidays.Holiday next=BangladeshHolidays.next(today);
            line("সরকারি ছুটির তালিকা",24,GREEN,true);
            if(next!=null){
                long remain=BangladeshHolidays.remaining(today,next);
                line(remain==0?"আজকের ছুটি":"পরবর্তী ছুটি · "+bn(remain)+" দিন বাকি",16,0xffb9e9ff,true);
                line(name(next),21,WHITE,true);
                line(date(next.date,false),15,0xffd0edff,false);
            }else line("পরবর্তী তারিখের জন্য নতুন সরকারি তালিকা প্রয়োজন",16,0xffd0edff,false);
            List<BangladeshHolidays.Holiday> days=BangladeshHolidays.month(month);
            line(BangladeshHolidays.monthTitle(month)+" · এই মাসের ছুটি"+(BangladeshHolidays.covered(today.getYear())?" ("+bn(days.size())+" দিন)":" (তালিকা অনুপলব্ধ)"),18,GREEN,true);
            if(days.isEmpty())line(BangladeshHolidays.covered(today.getYear())?"এই মাসে তালিকাভুক্ত সরকারি ছুটি নেই।":"এই বছরের তালিকা সংযোজিত হয়নি।",15,WHITE,false);
            for(BangladeshHolidays.Holiday item:days){
                boolean active=item.date.equals(today);
                line(date(item.date,false)+" — "+name(item),14,active?GREEN:WHITE,active);
            }
            line("২০২৬–২০২৭ সালের প্রকাশিত দেশব্যাপী সরকারি ছুটির তালিকা। সাপ্তাহিক ছুটি ও ঐচ্ছিক ছুটি এই তালিকায় নেই, তবে সরকারি ছুটির সঙ্গে মিললে তারিখটি দেখানো হয়। *চাঁদ দেখা ও পরবর্তী সরকারি আদেশ সাপেক্ষ।",13,0xffc4d8e8,false);
            Button back=new Button(this);back.setText("বন্ধ করুন");back.setOnClickListener(v->finish());page.addView(back);
        }
    }
}
