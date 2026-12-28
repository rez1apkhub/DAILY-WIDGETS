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
    static RemoteViews row(Context c,int widgetId,JSONArray list,int index){
        JSONObject item=list.optJSONObject(index);
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_task_scroll_row);
        if(item==null)return v;
        String task=item.optString("text");
        boolean done=item.optBoolean("done");
        String snippet=task.length()>240?task.substring(0,240)+"…":task;
        String text=(done?"☑  ":"☐  ")+snippet;
        SpannableString label=new SpannableString(text);
        if(done&&text.length()>3)label.setSpan(new StrikethroughSpan(),3,text.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        v.setTextViewText(R.id.task_scroll_text,label);
        v.setTextColor(R.id.task_scroll_text,done?0xff86ffb8:Base.widgetColor(c,widgetId));
        v.setTextViewTextSize(R.id.task_scroll_text,TypedValue.COMPLEX_UNIT_SP,Math.min(11f,Base.bounded(c,widgetId,"fontSize",22,9,32)));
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
