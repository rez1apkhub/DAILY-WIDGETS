package com.essential.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import java.util.List;

/** A compact, natively scrollable task collection. */
public class TodoWidget extends Base {
    private static final String TOGGLE="com.essential.widgets.COMPLETE_TASK";
    private static final int[] VIEWS={R.layout.widget_todo_scroll_1,R.layout.widget_todo_scroll_2,R.layout.widget_todo_scroll_3,R.layout.widget_todo_scroll};
    private PendingIntent template(Context c){
        Intent i=new Intent(c,TodoWidget.class).setAction(TOGGLE)
            .setData(Uri.parse("essentialwidgets://todo/"+widgetId+"/toggle"))
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId);
        return PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0));
    }
    private boolean inline(int total){return Build.VERSION.SDK_INT>=31&&total<=40;}
    private PendingIntent manage(Context c,boolean add){
        Intent i=new Intent(c,MainActivity.class).setAction(MainActivity.OPEN_TASKS)
            .setData(Uri.parse("essentialwidgets://todo/"+(add?"add":"manage")))
            .putExtra("focusNewTask",add)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c,add?601:602,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    @Override RemoteViews build(Context c,int width,int height){
        TaskListModel model=Tasks.snapshot(c);
        List<TaskListModel.Task> list=model.group(false);
        String note=prefs(c).getString("note","");
        int total=model.tasks.size(),done=model.completedCount(),pending=list.size();
        TaskPaging.Viewport viewport=TaskPaging.viewport(height,pending);
        RemoteViews v=new RemoteViews(c.getPackageName(),VIEWS[viewport.slots-1]);
        v.setImageViewBitmap(R.id.bg,background(c,widgetId,width,viewport.cardHeight));
        v.setTextViewText(R.id.todo_count,done+" / "+total);
        v.setTextViewTextSize(R.id.todo_heading,2,width<155?11:13);
        v.setTextViewTextSize(R.id.todo_count,2,width<155?9:10);
        v.setProgressBar(R.id.todo_progress,Math.max(1,total),done,false);
        v.setViewVisibility(R.id.todo_down,viewport.overflow?View.VISIBLE:View.GONE);
        v.setViewVisibility(R.id.note,View.GONE);
        v.setTextViewText(R.id.note,note);
        v.setOnClickPendingIntent(R.id.add,manage(c,true));
        v.setOnClickPendingIntent(R.id.todo_edit,manage(c,false));
        v.setOnClickPendingIntent(R.id.todo_heading,manage(c,false));
        v.setOnClickPendingIntent(R.id.note,manage(c,false));
        v.setOnClickPendingIntent(R.id.todo_empty,manage(c,false));
        v.setOnClickPendingIntent(R.id.todo_down,manage(c,false));
        String empty=total==0?"No tasks yet. Tap +":"All tasks completed ✓";
        if(pending==0&&!note.isEmpty()&&width>=150){
            String noteLine=note.replaceAll("\\s+"," ").trim();
            if(noteLine.length()>80)noteLine=noteLine.substring(0,80)+"…";
            if(!noteLine.isEmpty())empty+="\n"+noteLine;
        }
        v.setTextViewText(R.id.todo_empty,empty);
        v.setEmptyView(R.id.todo_list,R.id.todo_empty);
        v.setPendingIntentTemplate(R.id.todo_list,template(c));
        if(inline(pending)){
            RemoteViews.RemoteCollectionItems.Builder items=new RemoteViews.RemoteCollectionItems.Builder().setViewTypeCount(1).setHasStableIds(false);
            for(int i=0;i<pending;i++)items.addItem(i,TaskCollectionService.row(c,widgetId,list,i));
            v.setRemoteAdapter(R.id.todo_list,items.build());
        }else{
            Intent adapter=new Intent(c,TaskCollectionService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId);
            adapter.setData(Uri.parse("essentialwidgets://tasks/"+widgetId));
            v.setRemoteAdapter(R.id.todo_list,adapter);
        }
        return v;
    }
    @Override void draw(Context c,AppWidgetManager m,int id){
        widgetId=id;
        Bundle options=m.getAppWidgetOptions(id);
        int w=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,0);
        int h=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,0);
        // Render the card at its own content height, not the launcher's entire reserved rectangle.
        m.updateAppWidget(id,build(c,w>0?w:300,h>0?h:TaskPaging.MAX_CARD_DP));
        if(!inline(Tasks.snapshot(c).group(false).size()))m.notifyAppWidgetViewDataChanged(id,R.id.todo_list);
    }
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())){refresh(c,TodoWidget.class);return;}
        if(!TOGGLE.equals(i.getAction()))return;
        int id=i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);
        boolean owned=false;
        for(int own:AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,TodoWidget.class)))if(own==id)owned=true;
        if(!owned)return;
        // Completing is idempotent: repeated or delayed taps never restore a task.
        String taskId=i.getStringExtra("taskId");
        if(!Tasks.setDone(c,taskId,true))refresh(c,TodoWidget.class);
    }
}
