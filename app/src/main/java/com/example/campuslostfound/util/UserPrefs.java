package com.example.campuslostfound.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences 封装：当前用户资料、数据变化提示开关。
 */
public final class UserPrefs {

    private static final String PREFS = "user_prefs";
    private static final String KEY_NICKNAME = "nickname";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_BROADCAST_TIP = "broadcast_tip";

    private UserPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String getNickname(Context context) {
        return prefs(context).getString(KEY_NICKNAME, "校园用户");
    }

    public static String getPhone(Context context) {
        return prefs(context).getString(KEY_PHONE, "13800000000");
    }

    public static long getUserId(Context context) {
        return prefs(context).getLong(KEY_USER_ID, 1L);
    }

    public static void saveProfile(Context context, String nickname, String phone) {
        prefs(context).edit()
                .putString(KEY_NICKNAME, nickname)
                .putString(KEY_PHONE, phone)
                .putLong(KEY_USER_ID, 1L)
                .apply();
    }

    public static boolean isBroadcastTipEnabled(Context context) {
        return prefs(context).getBoolean(KEY_BROADCAST_TIP, true);
    }

    public static void setBroadcastTipEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_BROADCAST_TIP, enabled).apply();
    }
}
