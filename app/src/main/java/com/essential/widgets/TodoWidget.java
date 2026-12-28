package com.essential.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

/** Interactive, paginated task list with a completion meter; all existing tasks are preserved. */
public class TodoWidget extends Base {
    private static final String TOGGLE="com.essential.widgets.TOGGLE";
    private static final String PAGE="com.essential.widgets.TODO_PAGE";
    private static final int[] ROWS={R.id.task0,R.id.task1,R.id.task2,R.id.task3,R.id.task4,R.id.task5};
    private static final int[] BACKGROUNDS={R.drawable.todo_row_0,R.drawable.todo_row_1,R.drawable.todo_row_2,R.drawable.todo_row_3,R.drawable.todo_row_4,R.drawable.todo_row_5};
    private String pageKey(int widgetId){return "widget."+widgetId+".taskPage";}
    private PendingIntent action(Context c,String action,int value){
        Intent i=new Intent(c,TodoWidget.class).setAction(action)
            .setData(Uri.parse("essentialwidgets://todo/"+widgetId+"/"+action+"/"+value))
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId).putExtra("index",value);
        return PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    @Override RemoteViews build(Context c,int width,int height){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_todo_prism);
        JSONArray list=Tasks.all(c);
        String note=prefs(c).getString("note","");
        boolean showNote=!note.isEmpty()&&height>=190;
        int total=list.length(),done=0;
        for(int i=0;i<total;i++){JSONObject t=list.optJSONObject(i);if(t!=null&&t.optBoolean("done"))done++;}
        int fit=TaskPaging.capacity(height,total,showNote), pages=TaskPaging.pages(total,fit);
        int saved=prefs(c).getInt(pageKey(widgetId),0),page=TaskPaging.clamp(saved,pages);
        if(saved!=page)prefs(c).edit().putInt(pageKey(widgetId),page).apply();
        v.setTextViewText(R.id.todo_count,done+" / "+total);
        v.setProgressBar(R.id.todo_progress,Math.max(1,total),done,false);
        int textColor=widgetColor(c,widgetId);
        float font=Math.max(10f,Math.min(15f,Math.min(width/17f,bounded(c,widgetId,"fontSize",22,12,32))));
        for(int row=0;row<ROWS.length;row++){
            int index=page*fit+row,id=ROWS[row];
            JSONObject t=list.optJSONObject(index);
            boolean empty=total==0&&row==0;
            boolean visible=row<fit&&(t!=null||empty);
            v.setViewVisibility(id,visible?View.VISIBLE:View.GONE);
            if(!visible)continue;
            boolean completed=t!=null&&t.optBoolean("done");
            String text=empty?"No tasks yet. Tap +":(completed?"☑  ":"☐  ")+t.optString("text");
            if(completed&&text.length()>3){
                SpannableString strike=new SpannableString(text);
                strike.setSpan(new StrikethroughSpan(),3,text.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                v.setTextViewText(id,strike);
            }else v.setTextViewText(id,text);
            v.setTextViewTextSize(id,TypedValue.COMPLEX_UNIT_SP,font);
            v.setTextColor(id,completed?0xff86ffb8:textColor);
            v.setInt(id,"setBackgroundResource",completed?R.drawable.todo_row_done:BACKGROUNDS[row]);
            v.setOnClickPendingIntent(id,empty?openApp(c):action(c,TOGGLE,index));
        }
        v.setViewVisibility(R.id.todo_pager,pages>1?View.VISIBLE:View.GONE);
        v.setTextViewText(R.id.todo_page,(page+1)+" / "+pages);
        v.setTextColor(R.id.todo_prev,page>0?0xffffffff:0x559cc1d7);
        v.setTextColor(R.id.todo_next,page<pages-1?0xffffffff:0x559cc1d7);
        v.setOnClickPendingIntent(R.id.todo_prev,action(c,PAGE,Math.max(0,page-1)));
        v.setOnClickPendingIntent(R.id.todo_next,action(c,PAGE,Math.min(pages-1,page+1)));
        v.setViewVisibility(R.id.note,showNote?View.VISIBLE:View.GONE);
        v.setTextViewText(R.id.note,note);
        v.setOnClickPendingIntent(R.id.add,openApp(c));
        v.setOnClickPendingIntent(R.id.note,openApp(c));
        return v;
    }
    @Override public void onReceive(Context c,Intent i){
        super.onReceive(c,i);
        if(TOGGLE.equals(i.getAction()))Tasks.toggle(c,i.getIntExtra("index",-1));
        else if(PAGE.equals(i.getAction())){
            int id=i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);
            if(id<0)return;
            boolean owned=false;
            AppWidgetManager m=AppWidgetManager.getInstance(c);
            for(int own:m.getAppWidgetIds(new android.content.ComponentName(c,TodoWidget.class)))if(own==id)owned=true;
            if(owned){prefs(c).edit().putInt(pageKey(id),Math.max(0,i.getIntExtra("index",0))).apply();draw(c,m,id);}
        }
    }
}
