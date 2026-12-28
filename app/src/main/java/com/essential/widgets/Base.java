package com.essential.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RemoteViews;

/** Shared code for all four widgets. */
public abstract class Base extends AppWidgetProvider {
    int widgetId = -1;
    static int setting(Context c,int id,String key,int fallback) {
        return prefs(c).getInt("widget."+id+"."+key,prefs(c).getInt(key,fallback));
    }
    static int bounded(Context c,int id,String key,int fallback,int min,int max){
        return Math.min(max,Math.max(min,setting(c,id,key,fallback)));
    }
    static int widgetColor(Context c,int id){return setting(c,id,"textColor",prefs(c).contains("theme")?accent(c):0xffffffff);}
    static android.graphics.Bitmap background(Context c,int id,int w,int h){
        return Glass.render(c,w,h,bounded(c,id,"glassStyle",0,0,5),bounded(c,id,"opacity",75,0,100),
            bounded(c,id,"radius",25,4,48),bounded(c,id,"thickness",65,0,100),bounded(c,id,"shadow",55,0,100),
            setting(c,id,"tint",0));
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("widgets", Context.MODE_PRIVATE);
    }

    /** Glow colors: green (default), cyan, pink, yellow. */
    static final int[] COLORS = {0xFF2BFF7E, 0xFF22F0FF, 0xFFFF4FD8, 0xFFFFE61F};

    static int theme(Context c) {
        return Math.max(0, Math.min(COLORS.length - 1, prefs(c).getInt("theme", 0)));
    }

    static int accent(Context c) {
        return COLORS[theme(c)];
    }

    /** Builds the view for one widget of the given size (dp). */
    abstract RemoteViews build(Context c, int width, int height);

    void draw(Context c, AppWidgetManager m, int id) {
        widgetId = id;
        Bundle o = m.getAppWidgetOptions(id);
        // Portrait size: minimum width and maximum height.
        int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        RemoteViews v = build(c, w == 0 ? 300 : w, h == 0 ? 200 : h);
        v.setImageViewBitmap(R.id.bg, background(c,id,w==0?300:w,h==0?200:h));
        if(this instanceof ClockWidget) color(v,c,id,R.id.time,R.id.seconds,R.id.ampm,R.id.weekday,R.id.date);
        else if(this instanceof WeatherWidget) color(v,c,id,R.id.city,R.id.temp,R.id.condition,R.id.range);
        else if(this instanceof SystemWidget) color(v,c,id,R.id.battery,R.id.storage);
        else if(this instanceof TodoWidget) color(v,c,id,R.id.task0,R.id.task1,R.id.task2,R.id.task3,R.id.task4,R.id.task5,R.id.note);
        m.updateAppWidget(id, v);
    }

    private static void color(RemoteViews v,Context c,int id,int... views){
        for(int view:views)v.setTextColor(view,widgetColor(c,id));
    }
    @Override public void onDeleted(Context c,int[] ids){
        SharedPreferences.Editor edit=prefs(c).edit();
        for(int id:ids)for(String k:prefs(c).getAll().keySet())if(k.startsWith("widget."+id+"."))edit.remove(k);
        edit.apply();
    }
    static void refresh(Context c, Class<? extends Base> type) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, type));
        if (ids.length == 0) return;
        try {
            Base widget = type.newInstance();
            for (int id : ids) widget.draw(c, m, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void refreshAll(Context c) {
        refresh(c, ClockWidget.class);
        refresh(c, WeatherWidget.class);
        refresh(c, TodoWidget.class);
        refresh(c, SystemWidget.class);
        for(Class<? extends Base> type:Extra.TYPES)refresh(c,type);
    }

    PendingIntent tap(Context c, String action, int code) {
        Intent i = new Intent(c, getClass()).setAction(action).putExtra("index", code);
        return PendingIntent.getBroadcast(c, code, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static PendingIntent openApp(Context c) {
        return PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) draw(c, m, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        draw(c, m, id);
    }
}
