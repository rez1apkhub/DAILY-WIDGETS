package com.essential.widgets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

/** Shared task-list logic, independent of Android and JSON storage. */
final class TaskListModel {
    static final class Task {
        final String id;
        String text;
        boolean done;
        Task(String id,String text,boolean done){this.id=id;this.text=text;this.done=done;}
    }
    final List<Task> tasks=new ArrayList<>();
    final boolean migrated;
    TaskListModel(List<Task> source){
        HashSet<String> ids=new HashSet<>();
        boolean changed=false;
        for(Task task:source){
            String id=task.id;
            if(id==null||id.isEmpty()||!ids.add(id)){
                do{id=UUID.randomUUID().toString();}while(!ids.add(id));
                changed=true;
            }
            tasks.add(new Task(id,task.text,task.done));
        }
        migrated=changed;
    }
    List<Task> group(boolean done){
        List<Task> group=new ArrayList<>();
        for(Task task:tasks)if(task.done==done)group.add(task);
        return group;
    }
    int completedCount(){
        int count=0;
        for(Task task:tasks)if(task.done)count++;
        return count;
    }
    Task find(String id){
        if(id!=null&&!id.isEmpty())for(Task task:tasks)if(id.equals(task.id))return task;
        return null;
    }
    boolean add(String text){
        if(text==null||text.trim().isEmpty())return false;
        String id;
        do{id=UUID.randomUUID().toString();}while(find(id)!=null);
        tasks.add(new Task(id,text.trim(),false));
        return true;
    }
    boolean setDone(String id,boolean done){
        Task task=find(id);
        if(task==null||task.done==done)return false;
        task.done=done;
        return true;
    }
    boolean edit(String id,String text){
        Task task=find(id);
        if(task==null||text==null||text.trim().isEmpty()||task.text.equals(text.trim()))return false;
        task.text=text.trim();
        return true;
    }
    boolean move(String id,int direction){
        Task task=find(id);
        if(task==null||(direction!=1&&direction!=-1))return false;
        int origin=tasks.indexOf(task);
        for(int i=origin+direction;i>=0&&i<tasks.size();i+=direction){
            if(tasks.get(i).done==task.done){
                Task other=tasks.get(i);
                tasks.set(i,task);
                tasks.set(origin,other);
                return true;
            }
        }
        return false;
    }
    boolean remove(String id){Task task=find(id);return task!=null&&tasks.remove(task);}
}
