package com.essential.widgets;

import android.content.Context;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The to-do list, stored under the existing JSON preference with durable task IDs. */
final class Tasks {
    static synchronized TaskListModel snapshot(Context c) {
        ArrayList<TaskListModel.Task> records=new ArrayList<>();
        try {
            JSONArray list=new JSONArray(Base.prefs(c).getString("tasks","[]"));
            for(int i=0;i<list.length();i++){
                JSONObject task=list.optJSONObject(i);
                if(task!=null)records.add(new TaskListModel.Task(task.optString("id",""),task.optString("text"),task.optBoolean("done")));
            }
        } catch(JSONException ignored) {}
        TaskListModel model=new TaskListModel(records);
        // Upgrade legacy entries in place, without changing their text, order or checked state.
        if(model.migrated)write(c,model);
        return model;
    }

    static JSONArray all(Context c){return json(snapshot(c));}

    private static JSONArray json(TaskListModel model){
        JSONArray list=new JSONArray();
        try {
            for(TaskListModel.Task task:model.tasks)
                list.put(new JSONObject().put("id",task.id).put("text",task.text).put("done",task.done));
        }catch(JSONException e){throw new IllegalStateException(e);}
        return list;
    }

    private static void write(Context c,TaskListModel model){
        Base.prefs(c).edit().putString("tasks",json(model).toString()).apply();
    }
    private static void save(Context c,TaskListModel model){
        write(c,model);
        Base.refresh(c,TodoWidget.class);
        Base.refresh(c,LifeWidgets.ComposerCard.class);
    }
    static synchronized void add(Context c,String text){
        TaskListModel model=snapshot(c);
        if(model.add(text))save(c,model);
    }
    static synchronized boolean setDone(Context c,String id,boolean done){
        TaskListModel model=snapshot(c);
        if(!model.setDone(id,done))return false;
        save(c,model);return true;
    }
    static synchronized boolean edit(Context c,String id,String text){
        TaskListModel model=snapshot(c);
        if(!model.edit(id,text))return false;
        save(c,model);return true;
    }
    static synchronized boolean move(Context c,String id,int direction){
        TaskListModel model=snapshot(c);
        if(!model.move(id,direction))return false;
        save(c,model);return true;
    }
    static synchronized boolean remove(Context c,String id){
        TaskListModel model=snapshot(c);
        if(!model.remove(id))return false;
        save(c,model);return true;
    }
}
