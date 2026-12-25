package com.example.campuslostfound.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * 浏览记录：用 SharedPreferences 保存最近浏览过的 item id（去重、最多 20 条）。
 */
public final class HistoryStore {

    private static final String PREFS = "history_prefs";
    private static final String KEY_IDS = "ids";
    private static final int MAX_SIZE = 20;

    private HistoryStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void add(Context context, long itemId) {
        List<Long> ids = getIds(context);
        ids.remove(itemId);
        ids.add(0, itemId);
        while (ids.size() > MAX_SIZE) {
            ids.remove(ids.size() - 1);
        }
        save(context, ids);
    }

    public static List<Long> getIds(Context context) {
        List<Long> ids = new ArrayList<>();
        String raw = prefs(context).getString(KEY_IDS, "");
        if (raw == null || raw.trim().isEmpty()) {
            return ids;
        }
        String[] parts = raw.split(",");
        for (String part : parts) {
            try {
                ids.add(Long.parseLong(part.trim()));
            } catch (NumberFormatException ignored) {
                // 忽略损坏的数据
            }
        }
        return ids;
    }

    public static void remove(Context context, long itemId) {
        List<Long> ids = getIds(context);
        if (ids.remove(itemId)) {
            save(context, ids);
        }
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY_IDS).apply();
    }

    private static void save(Context context, List<Long> ids) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(ids.get(i));
        }
        prefs(context).edit().putString(KEY_IDS, sb.toString()).apply();
    }
}
