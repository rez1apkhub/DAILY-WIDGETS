package com.essential.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;
import java.util.List;

/** A compact, natively scrollable task collection. */
public class TodoWidget extends Base {
    private static final String TOGGLE="com.essential.widgets.COMPLETE_TASK";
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
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_todo_scroll);
        TaskListModel model=Tasks.snapshot(c);
        List<TaskListModel.Task> list=model.group(false);
        String note=prefs(c).getString("note","");
        boolean showNote=!note.isEmpty()&&height>=190&&width>=150;
        int total=model.tasks.size(),done=model.completedCount(),pending=list.size();
        v.setTextViewText(R.id.todo_count,done+" / "+total);
        v.setTextViewTextSize(R.id.todo_heading,2,width<155?11:13);
        v.setTextViewTextSize(R.id.todo_count,2,width<155?9:10);
        v.setProgressBar(R.id.todo_progress,Math.max(1,total),done,false);
        int listHeight=Math.max(1,height-48-(showNote?26:0));
        v.setViewVisibility(R.id.todo_down,TaskCollectionService.overflows(c,widgetId,list,width,listHeight)?View.VISIBLE:View.GONE);
        v.setViewVisibility(R.id.note,showNote?View.VISIBLE:View.GONE);
        v.setTextViewText(R.id.note,note);
        v.setOnClickPendingIntent(R.id.add,manage(c,true));
        v.setOnClickPendingIntent(R.id.todo_edit,manage(c,false));
        v.setOnClickPendingIntent(R.id.todo_heading,manage(c,false));
        v.setOnClickPendingIntent(R.id.note,manage(c,false));
        v.setOnClickPendingIntent(R.id.todo_empty,manage(c,false));
        v.setOnClickPendingIntent(R.id.todo_down,manage(c,false));
        v.setTextViewText(R.id.todo_empty,total==0?"No tasks yet. Tap +":"All tasks completed ✓");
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
        super.draw(c,m,id);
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
