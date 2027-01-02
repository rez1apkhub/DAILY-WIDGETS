package com.essential.widgets;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import java.util.ArrayList;
import java.util.List;

/** A real launcher collection, not a page of fixed text slots. */
public class TaskCollectionService extends RemoteViewsService {
    private static final int[] COLORS={R.drawable.todo_row_0,R.drawable.todo_row_1,R.drawable.todo_row_2,R.drawable.todo_row_3,R.drawable.todo_row_4,R.drawable.todo_row_5};
    static float font(Context c,int widgetId,int width){
        float sp=Math.min(width<155?10f:11f,Base.bounded(c,widgetId,"fontSize",22,9,32));
        // Keep two wrapped lines inside the fixed 32dp row on devices with larger system fonts.
        android.util.DisplayMetrics dm=c.getResources().getDisplayMetrics();
        float physicalDp=TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,sp,dm)/dm.density;
        return physicalDp>11.5f?sp*11.5f/physicalDp:sp;
    }
    static String snippet(TaskListModel.Task item){
        String task=item.text;
        return "☐  "+(task.length()>240?task.substring(0,240)+"…":task);
    }
    static RemoteViews row(Context c,int widgetId,List<TaskListModel.Task> list,int index){
        TaskListModel.Task item=index>=0&&index<list.size()?list.get(index):null;
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_task_scroll_row);
        if(item==null)return v;
        v.setTextViewText(R.id.task_scroll_text,snippet(item));
        v.setTextColor(R.id.task_scroll_text,Base.widgetColor(c,widgetId));
        v.setTextViewTextSize(R.id.task_scroll_text,TypedValue.COMPLEX_UNIT_SP,font(c,widgetId,AppWidgetManager.getInstance(c).getAppWidgetOptions(widgetId).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,180)));
        int material=Base.glassStyle(c,widgetId);
        v.setInt(R.id.task_scroll_text,"setBackgroundResource",GlassTheme.isTransparent(material)?0:material>=GlassTheme.LEGACY_COUNT?R.drawable.clock_week_cell:COLORS[index%COLORS.length]);
        v.setOnClickFillInIntent(R.id.task_scroll_text,new Intent().putExtra("taskId",item.id));
        return v;
    }
    @Override public RemoteViewsFactory onGetViewFactory(Intent intent){
        final Context c=getApplicationContext();
        final int widgetId=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);
        return new RemoteViewsFactory(){
            List<TaskListModel.Task> tasks=new ArrayList<>();
            public void onCreate(){tasks=Tasks.snapshot(c).group(false);}
            public void onDataSetChanged(){tasks=Tasks.snapshot(c).group(false);}
            public void onDestroy(){tasks=new ArrayList<>();}
            public int getCount(){return tasks.size();}
            public RemoteViews getViewAt(int position){return row(c,widgetId,tasks,position);}
            public RemoteViews getLoadingView(){return null;}
            public int getViewTypeCount(){return 1;}
            public long getItemId(int position){return position;}
            public boolean hasStableIds(){return false;}
        };
    }
}
