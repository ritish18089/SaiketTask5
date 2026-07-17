package com.example;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlannerManager {
    private static final String PREFS_NAME = "PlannerPrefs";
    private static final String KEY_ACTIVITIES = "activities";
    private static final String KEY_ACTIVE_ID = "active_activity_id";
    private SharedPreferences prefs;

    public PlannerManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void setActiveActivityId(String id) {
        prefs.edit().putString(KEY_ACTIVE_ID, id).apply();
    }

    public String getActiveActivityId() {
        return prefs.getString(KEY_ACTIVE_ID, null);
    }

    public PlannerActivityItem getActiveActivity() {
        String id = getActiveActivityId();
        if (id == null) return null;
        for (PlannerActivityItem item : getActivities()) {
            if (id.equals(item.id)) return item;
        }
        return null;
    }

    public void updateActivity(PlannerActivityItem item) {
        List<PlannerActivityItem> activities = getActivities();
        for (int i = 0; i < activities.size(); i++) {
            if (activities.get(i).id.equals(item.id)) {
                activities.set(i, item);
                break;
            }
        }
        saveActivities(activities);
    }

    public void addActivity(PlannerActivityItem item) {
        List<PlannerActivityItem> activities = getActivities();
        activities.add(item);
        saveActivities(activities);
    }

    public void deleteActivity(String id) {
        List<PlannerActivityItem> activities = getActivities();
        activities.removeIf(a -> a.id.equals(id));
        if (id.equals(getActiveActivityId())) {
            setActiveActivityId(null);
        }
        saveActivities(activities);
    }

    public void updateActivityStatus(String id, String status, long remaining) {
        List<PlannerActivityItem> activities = getActivities();
        for (PlannerActivityItem item : activities) {
            if (item.id.equals(id)) {
                item.status = status;
                item.remainingSeconds = remaining;
                break;
            }
        }
        saveActivities(activities);
    }

    public void saveActivities(List<PlannerActivityItem> activities) {
        try {
            JSONArray array = new JSONArray();
            for (PlannerActivityItem item : activities) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.id != null ? item.id : UUID.randomUUID().toString());
                obj.put("name", item.name);
                obj.put("duration", item.durationSeconds);
                obj.put("remaining", item.remainingSeconds);
                obj.put("status", item.status);
                obj.put("color", item.color != null ? item.color : "");
                obj.put("category", item.category != null ? item.category : "");
                obj.put("notes", item.notes != null ? item.notes : "");
                obj.put("startTime", item.startTime != null ? item.startTime : "");
                obj.put("endTime", item.endTime != null ? item.endTime : "");
                obj.put("order", item.order);
                array.put(obj);
            }
            prefs.edit().putString(KEY_ACTIVITIES, array.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<PlannerActivityItem> getActivities() {
        List<PlannerActivityItem> list = new ArrayList<>();
        try {
            String jsonStr = prefs.getString(KEY_ACTIVITIES, "[]");
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                PlannerActivityItem item = new PlannerActivityItem();
                item.id = obj.getString("id");
                item.name = obj.getString("name");
                item.durationSeconds = obj.getLong("duration");
                item.remainingSeconds = obj.optLong("remaining", item.durationSeconds);
                item.status = obj.getString("status");
                item.color = obj.optString("color", "");
                item.category = obj.optString("category", "");
                item.notes = obj.optString("notes", "");
                item.startTime = obj.optString("startTime", "");
                item.endTime = obj.optString("endTime", "");
                item.order = obj.optInt("order", 0);
                list.add(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
