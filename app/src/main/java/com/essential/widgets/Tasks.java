package com.essential.widgets;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The to-do list, saved as JSON in the app's private storage. */
final class Tasks {
    static JSONArray all(Context c) {
        try {
            return new JSONArray(Base.prefs(c).getString("tasks", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private static void save(Context c, JSONArray list) {
        Base.prefs(c).edit().putString("tasks", list.toString()).apply();
        Base.refresh(c, TodoWidget.class);Base.refresh(c,LifeWidgets.ComposerCard.class);
    }

    static void add(Context c, String text) {
        try {
            save(c, all(c).put(new JSONObject().put("text", text).put("done", false)));
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    static void toggle(Context c, int index) {
        JSONArray list = all(c);
        JSONObject task = list.optJSONObject(index);
        if (task == null) return;
        try {
            task.put("done", !task.optBoolean("done"));
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        save(c, list);
    }

    static void remove(Context c, int index) {
        JSONArray list = all(c);
        list.remove(index);
        save(c, list);
    }
}
