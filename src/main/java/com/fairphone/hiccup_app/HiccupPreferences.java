package com.fairphone.hiccup_app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Date;
import java.util.UUID;

public class HiccupPreferences {

    enum IncludeLogfilesConfiguration {
        NONE,
        LAST_KMSG,
        ALL,
    }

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

    public static IncludeLogfilesConfiguration getIncludeLogfilesConfiguration(Context ctx) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        String setting = preferences.getString("com.fairphone.hiccup.include_logfiles", "LAST_KMSG");
        switch (setting){
            case "NONE": return IncludeLogfilesConfiguration.NONE;
            case "LAST_KMSG": return IncludeLogfilesConfiguration.LAST_KMSG;
            case "ALL": return IncludeLogfilesConfiguration.ALL;
            default: return IncludeLogfilesConfiguration.NONE;
        }
    }

    public static void  setIncludeLogfilesConfiguration(Context ctx, IncludeLogfilesConfiguration newSetting) {
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("com.fairphone.hiccup.include_logfiles", newSetting.toString());
        editor.apply();
    }


}