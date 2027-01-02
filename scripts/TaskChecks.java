package com.essential.widgets;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;

public final class TaskChecks {
    static void check(boolean condition,String message){
        if(!condition)throw new AssertionError(message);
    }
    public static void main(String[] args){
        // V2.5 JSON entries had no IDs; duplicate task names must remain independent.
        TaskListModel model=new TaskListModel(List.of(
            new TaskListModel.Task("","SOP of SAP",false),
            new TaskListModel.Task("","SOP of SAP",false),
            new TaskListModel.Task("","Already finished",true),
            new TaskListModel.Task("","Packaging plan",false)));
        check(model.migrated,"Legacy migration");
        check(model.tasks.size()==4&&model.group(false).size()==3&&model.group(true).size()==1,"Preserve all text and statuses");
        String a=model.tasks.get(0).id,b=model.tasks.get(1).id,c=model.tasks.get(2).id,d=model.tasks.get(3).id;
        check(new HashSet<>(List.of(a,b,c,d)).size()==4,"Distinct durable IDs");
        check(model.tasks.get(2).text.equals("Already finished")&&model.tasks.get(2).done,"Completed legacy task retained");
        check(model.setDone(b,true),"Complete selected duplicate");
        check(!model.find(a).done&&model.find(b).done,"Correct duplicate");
        check(model.group(false).size()==2&&model.completedCount()==2&&model.tasks.size()==4,"Hidden, not removed");
        check(!model.setDone(b,true),"Repeated completion is idempotent");
        check(model.setDone(b,false)&&model.group(false).size()==3,"Uncheck restores");
        check(model.move(d,-1)&&model.group(false).get(1).id.equals(d),"Move within pending across completed");
        check(model.setDone(b,true),"Stale position still uses correct ID");
        check(model.find(d).text.equals("Packaging plan")&&!model.find(d).done,"Other item unaffected");
        check(model.edit(b," SOP revised ")&&model.find(b).text.equals("SOP revised")&&model.find(b).done,"Edit completed without restoring");
        check(!model.edit(b,"   ")&&!model.edit("missing","new"),"Reject invalid edits");
        check(!model.move(a,-1)&&!model.move(c,0),"Move bounds");
        check(model.setDone(b,false)&&model.group(false).stream().anyMatch(t->t.id.equals(b)),"Edited task restores with same identity");
        check(model.add("New task")&&!model.add(" "),"Add validation");
        TaskListModel persisted=new TaskListModel(model.tasks);
        check(!persisted.migrated&&persisted.tasks.size()==5&&persisted.find(b).text.equals("SOP revised"),"Persisted IDs stable across reload");
        check(persisted.remove(b)&&persisted.tasks.size()==4&&!persisted.setDone(b,true),"Stale deleted task cannot affect another task");
        check(!persisted.remove(b)&&!persisted.setDone(null,true),"Missing IDs safe");
        for(TaskListModel.Task task:persisted.group(false))persisted.setDone(task.id,true);
        check(persisted.group(false).isEmpty()&&persisted.completedCount()==4&&persisted.tasks.size()==4,"All-done empty widget retains saved tasks");
        check(persisted.setDone(c,false)&&persisted.group(false).size()==1,"Recover after all completed");
        // Imported/legacy duplicate IDs must not alias one another.
        TaskListModel duplicate=new TaskListModel(List.of(new TaskListModel.Task("same","a",true),new TaskListModel.Task("same","b",false)));
        check(duplicate.migrated&&!duplicate.tasks.get(0).id.equals(duplicate.tasks.get(1).id),"Repair duplicate IDs");
        // Match both widget adapter paths across the 40-pending-item boundary.
        TaskListModel large=new TaskListModel(new ArrayList<>());
        for(int i=0;i<70;i++)large.add("Task "+i);
        for(int i=0;i<31;i++)large.setDone(large.tasks.get(i).id,true);
        check(large.group(false).size()==39&&large.completedCount()==31&&large.tasks.size()==70,"Pending size independent of total");
        check(large.setDone(large.tasks.get(0).id,false)&&large.group(false).size()==40,"Boundary at 40");
        check(large.setDone(large.tasks.get(1).id,false)&&large.group(false).size()==41,"Large-list adapter boundary");
        // The glass card uses exactly one to four slots, independently of total task history.
        for(int count=0;count<=100;count++){
            TaskPaging.Viewport v=TaskPaging.viewport(500,count);
            int expected=Math.max(1,Math.min(4,count));
            check(v.slots==expected&&v.listSlots==expected,"Pending-count based card size");
            check(v.cardHeight==48+33*expected&&v.cardHeight<=180,"Four-row card cap");
            check(v.overflow==(count>4),"Scroll indicator reflects pending overflow");
        }
        check(TaskPaging.viewport(81,10).listSlots==1&&TaskPaging.viewport(81,10).overflow,"Small launcher slot");
        check(TaskPaging.viewport(114,10).listSlots==2&&TaskPaging.viewport(147,10).listSlots==3,"Responsive slot boundaries");
        check(TaskPaging.viewport(179,4).listSlots==3&&TaskPaging.viewport(180,4).listSlots==4,"Maximum-fit boundary");
        check(TaskPaging.viewport(180,0).cardHeight==81,"All-complete card shrinks to message");
        check(TaskPaging.viewport(180,70).cardHeight==180,"Large task lists never enlarge card");
        System.out.println("PASS: adaptive 1–4 task slots, 81–180dp height, overflow and completed empty state.");
                System.out.println("PASS: legacy migration, duplicate task identity, completion filtering, undo, editing, reordering, deletion, empty and large lists.");
    }
}
