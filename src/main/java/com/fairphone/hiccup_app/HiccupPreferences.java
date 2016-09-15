package com.fairphone.hiccup_app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Date;
import java.util.UUID;

public class HiccupPreferences {
    static void initIfNecessary(Context ctx) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        if (preferences.getString("com.fairphone.hiccup.UUID", null) == null) {
            editor.putString("com.fairphone.hiccup.UUID", UUID.randomUUID().toString());
            editor.putBoolean(ctx.getString(R.string.WAS_PROPERLY_SHUTDOWN), true);
            editor.apply();
        }
    }

    public static boolean isNotificationEnabled(Context ctx) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        return preferences.getBoolean(ctx.getString(R.string.NOTIFICATION_ENABLED), false);
    }

    public static void setNotificationEnabled(Context ctx, boolean enabled) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(ctx.getString(R.string.NOTIFICATION_ENABLED), enabled);
        editor.apply();
    }

    public static boolean isCrashReportingEnabled(Context ctx) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        return preferences.getBoolean(ctx.getString(R.string.CRASH_REPORTING_ENABLED), true);
    }

    public static void setCrashReportingEnabled(Context ctx, boolean enabled) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(ctx.getString(R.string.CRASH_REPORTING_ENABLED), enabled);
        editor.apply();
    }

    public static boolean isLoggingEnabled(Context ctx) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        return preferences.getBoolean(ctx.getString(R.string.LOGGING_ENABLED), false);
    }

    public static void setLoggingEnabled(Context ctx, boolean enabled) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(ctx.getString(R.string.LOGGING_ENABLED), enabled);
        editor.apply();
    }

    public static String getAuxData(Context ctx) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        return preferences.getString(ctx.getString(R.string.AUXDATA), "N/A");
    }

    public static void setAuxData(Context ctx, String newVal) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(ctx.getString(R.string.AUXDATA), newVal);
        editor.apply();
    }

    static public String getUUID(Context ctx) {
        initIfNecessary(ctx);
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        return preferences.getString("com.fairphone.hiccup.UUID", "NO_UUID");
    }

    public static void setLastPingBackDate(Context ctx, Date date) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putLong("com.fairphone.hiccup.last_pingback_date", date.getTime());
        editor.apply();
    }

    public static Date getLastPingBackDate(Context ctx) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        return new Date(preferences.getLong("com.fairphone.hiccup.hiccup.last_pingback_date", 0));
    }

}