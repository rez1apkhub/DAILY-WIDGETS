package com.essential.widgets;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** TextClock follows the phone's 12/24 hour setting and ticks every second by itself. */
public class ClockWidget extends Base {
    private static final String MIDNIGHT = "com.essential.widgets.MIDNIGHT";

    private static final int[] LAYOUTS = {
            R.layout.widget_clock_0, R.layout.widget_clock_1, R.layout.widget_clock_2, R.layout.widget_clock_3};

    @Override
    RemoteViews build(Context c, int width, int height) {
        RemoteViews v = new RemoteViews(c.getPackageName(), LAYOUTS[theme(c)]);
        boolean narrow = width < 250;
        v.setTextViewTextSize(R.id.time, TypedValue.COMPLEX_UNIT_SP, narrow ? 30 : 40);
        v.setTextViewTextSize(R.id.seconds, TypedValue.COMPLEX_UNIT_SP, narrow ? 14 : 20);
        v.setViewVisibility(R.id.date_box, width >= 250 ? View.VISIBLE : View.GONE);
        v.setViewVisibility(R.id.week, width >= 250 && height >= 130 ? View.VISIBLE : View.GONE);

        int[] days = {R.id.day0, R.id.day1, R.id.day2, R.id.day3, R.id.day4, R.id.day5, R.id.day6};
        Calendar day = Calendar.getInstance();
        SimpleDateFormat name = new SimpleDateFormat("EEE", Locale.getDefault());
        for (int i = 0; i < days.length; i++) {
            v.setTextViewText(days[i], name.format(day.getTime()) + "\n" + day.get(Calendar.DAY_OF_MONTH));
            day.add(Calendar.DAY_OF_MONTH, 1);
        }
        v.setOnClickPendingIntent(R.id.root, openApp(c));
        scheduleMidnight(c);
        return v;
    }

    /** Redraws the week row when the date changes. */
    private void scheduleMidnight(Context c) {
        Calendar next = Calendar.getInstance();
        next.add(Calendar.DAY_OF_MONTH, 1);
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 5);
        AlarmManager alarms = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent p = tap(c, MIDNIGHT, 0);
        alarms.set(AlarmManager.RTC, next.getTimeInMillis(), p);
    }

    @Override public void onDisabled(Context c){ ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(tap(c,MIDNIGHT,0)); }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (MIDNIGHT.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            refresh(c, ClockWidget.class);
        }
    }
}
