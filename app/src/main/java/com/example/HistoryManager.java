package com.example;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HistoryManager {
    private static final String PREFS_NAME = "HistoryPrefs";
    private static final String KEY_HISTORY = "history_json";
    private SharedPreferences prefs;

    public HistoryManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void addHistoryItem(HistoryItem item) {
        List<HistoryItem> currentList = getHistory();
        if (item.id == null) item.id = UUID.randomUUID().toString();
        currentList.add(0, item); // Add to top
        saveHistory(currentList);
    }

    public void saveHistory(List<HistoryItem> list) {
        try {
            JSONArray array = new JSONArray();
            for (HistoryItem item : list) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.id);
                obj.put("type", item.type);
                obj.put("activityName", item.activityName);
                obj.put("category", item.category);
                obj.put("duration", item.duration);
                obj.put("actualTime", item.actualTime);
                obj.put("date", item.date);
                obj.put("startTime", item.startTime);
                obj.put("endTime", item.endTime);
                obj.put("status", item.status);
                obj.put("laps", item.laps);
                array.put(obj);
            }
            prefs.edit().putString(KEY_HISTORY, array.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<HistoryItem> getHistory() {
        List<HistoryItem> list = new ArrayList<>();
        try {
            String json = prefs.getString(KEY_HISTORY, "[]");
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                HistoryItem item = new HistoryItem();
                item.id = obj.optString("id", UUID.randomUUID().toString());
                item.type = obj.optString("type", "");
                item.activityName = obj.optString("activityName", "");
                item.category = obj.optString("category", "");
                item.duration = obj.optString("duration", "");
                item.actualTime = obj.optString("actualTime", "");
                item.date = obj.optString("date", "");
                item.startTime = obj.optString("startTime", "");
                item.endTime = obj.optString("endTime", "");
                item.status = obj.optString("status", "");
                item.laps = obj.optInt("laps", 0);
                list.add(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteItem(String id) {
        List<HistoryItem> list = getHistory();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(id)) {
                list.remove(i);
                break;
            }
        }
        saveHistory(list);
    }

    public void clearAll() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }
}
