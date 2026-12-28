package com.essential.widgets;
import android.content.Context;
import android.widget.RemoteViews;
/** Android's platform clock view maintains its own time. */
public class AnalogCard extends Base {
    @Override RemoteViews build(Context c,int w,int h){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_analog);
        v.setTextColor(R.id.analog_date,widgetColor(c,widgetId));
        v.setOnClickPendingIntent(R.id.root,openApp(c));return v;
    }
}
