package com.essential.widgets;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

/** Tap a task to mark it done. Tap + to add tasks in the app. */
public class TodoWidget extends Base {
    private static final String TOGGLE = "com.essential.widgets.TOGGLE";

    private static final int[] LAYOUTS = {
            R.layout.widget_todo_0, R.layout.widget_todo_1, R.layout.widget_todo_2, R.layout.widget_todo_3};

    @Override
    RemoteViews build(Context c, int width, int height) {
        RemoteViews v = new RemoteViews(c.getPackageName(), LAYOUTS[theme(c)]);
        int[] rows = {R.id.task0, R.id.task1, R.id.task2, R.id.task3, R.id.task4, R.id.task5};
        JSONArray list = Tasks.all(c);
        String note = prefs(c).getString("note", "");
        boolean showNote = !note.isEmpty() && height >= 170;
        // As many rows as fit: 60dp for padding and title, 32dp per row, 40dp for the note.
        int fit = Math.max(1, (height - 60 - (showNote ? 40 : 0)) / 32);
        for (int i = 0; i < rows.length; i++) {
            JSONObject task = list.optJSONObject(i);
            boolean empty = i == 0 && task == null;
            v.setViewVisibility(rows[i], (task != null || empty) && i < fit ? View.VISIBLE : View.GONE);
            if (task != null) {
                v.setTextViewText(rows[i], (task.optBoolean("done") ? "☑  " : "☐  ") + task.optString("text"));
                v.setOnClickPendingIntent(rows[i], tap(c, TOGGLE, i));
            } else if (empty) {
                v.setTextViewText(rows[i], "No tasks yet. Tap + to add");
                v.setOnClickPendingIntent(rows[i], openApp(c));
            }
        }
        v.setViewVisibility(R.id.note, showNote ? View.VISIBLE : View.GONE);
        v.setTextViewText(R.id.note, note);
        v.setOnClickPendingIntent(R.id.add, openApp(c));
        v.setOnClickPendingIntent(R.id.note, openApp(c));
        return v;
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (TOGGLE.equals(i.getAction())) Tasks.toggle(c, i.getIntExtra("index", -1));
    }
}
