package com.essential.widgets;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.util.TypedValue;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;

/** A real launcher collection, not a page of fixed text slots. */
public class TaskCollectionService extends RemoteViewsService {
    private static final int[] COLORS={R.drawable.todo_row_0,R.drawable.todo_row_1,R.drawable.todo_row_2,R.drawable.todo_row_3,R.drawable.todo_row_4,R.drawable.todo_row_5};
    static float font(Context c,int widgetId,int width){
        return Math.min(width<155?10f:11f,Base.bounded(c,widgetId,"fontSize",22,9,32));
    }
    static String snippet(JSONObject item){
        String task=item.optString("text");
        return (item.optBoolean("done")?"☑  ":"☐  ")+(task.length()>240?task.substring(0,240)+"…":task);
    }
    // Estimate actual wrapped row height, so the scroll cue covers long tasks as well.
    static boolean overflows(Context c,int widgetId,JSONArray tasks,int width,int available){
        float d=c.getResources().getDisplayMetrics().density;
        android.text.TextPaint paint=new android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,font(c,widgetId,width),c.getResources().getDisplayMetrics()));
        int px=Math.max(1,Math.round((width-24)*d));
        float total=0;
        for(int i=0;i<tasks.length();i++){
            JSONObject item=tasks.optJSONObject(i);if(item==null)continue;
            String text=snippet(item);
            android.text.StaticLayout layout=android.text.StaticLayout.Builder.obtain(text,0,text.length(),paint,px)
                .setIncludePad(false).setMaxLines(2).setEllipsize(android.text.TextUtils.TruncateAt.END).build();
            total+=Math.max(27,layout.getHeight()/d+8)+2;
            if(total-2>available)return true;
        }
        return false;
    }
    static RemoteViews row(Context c,int widgetId,JSONArray list,int index){
        JSONObject item=list.optJSONObject(index);
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_task_scroll_row);
        if(item==null)return v;
        String task=item.optString("text");
        boolean done=item.optBoolean("done");
        String text=snippet(item);
        SpannableString label=new SpannableString(text);
        if(done&&text.length()>3)label.setSpan(new StrikethroughSpan(),3,text.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        v.setTextViewText(R.id.task_scroll_text,label);
        v.setTextColor(R.id.task_scroll_text,done?0xff86ffb8:Base.widgetColor(c,widgetId));
        v.setTextViewTextSize(R.id.task_scroll_text,TypedValue.COMPLEX_UNIT_SP,font(c,widgetId,AppWidgetManager.getInstance(c).getAppWidgetOptions(widgetId).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,180)));
        v.setInt(R.id.task_scroll_text,"setBackgroundResource",done?R.drawable.todo_row_done:COLORS[index%COLORS.length]);
        v.setOnClickFillInIntent(R.id.task_scroll_text,new Intent().putExtra("index",index).putExtra("taskHash",task.hashCode()));
        return v;
    }
    @Override public RemoteViewsFactory onGetViewFactory(Intent intent){
        final Context c=getApplicationContext();
        final int widgetId=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);
        return new RemoteViewsFactory(){
            JSONArray tasks=new JSONArray();
            public void onCreate(){tasks=Tasks.all(c);}
            public void onDataSetChanged(){tasks=Tasks.all(c);}
            public void onDestroy(){tasks=new JSONArray();}
            public int getCount(){return tasks.length();}
            public RemoteViews getViewAt(int position){return row(c,widgetId,tasks,position);}
            public RemoteViews getLoadingView(){return null;}
            public int getViewTypeCount(){return 1;}
            public long getItemId(int position){return position;}
            public boolean hasStableIds(){return false;}
        };
    }
}
