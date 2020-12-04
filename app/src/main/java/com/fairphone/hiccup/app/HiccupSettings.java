/*
 * Copyright (C) 2016-2020 Fairphone B.V.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.fairphone.hiccup.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

import java.util.Date;


public class HiccupSettings extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hiccup_settings);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.settings_container, new HiccupSettingsFragment())
                .commit();
    }

    public static boolean isCrashReportingEnabled(Context ctx) {
        if(HiccupUtil.isForceEnabledHiccup()) {
            return true;
        }
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        return preferences.getBoolean(ctx.getString(R.string.PREF_KEY_CRASH_REPORTING_ENABLED), true);
    }

    public static String getAuxData(Context ctx) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        return preferences.getString(ctx.getString(R.string.PREF_KEY_AUXDATA), "N/A");
    }

    public static boolean isMobileDataAllowed(Context ctx) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        return preferences.getBoolean(ctx.getString(R.string.PREF_KEY_ALLOW_MOBILE_DATA), false);
    }

    public static void setLastHeartbeatDate(Context ctx, Date date) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putLong("com.fairphone.hiccup.last_heartbeat_date", date.getTime());
        editor.apply();
    }

    public static Date getLastHeartbeatDate(Context ctx) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        return new Date(preferences.getLong("com.fairphone.hiccup.last_heartbeat_date", 0));
    }


    public static void setLastSyncDate(Context ctx, Date date) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putLong("com.fairphone.hiccup.last_sync_date", date.getTime());
        editor.apply();
    }

    public static Date getLastSyncDate(Context ctx) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        return new Date(preferences.getLong("com.fairphone.hiccup.last_sync_date", 0));
    }

    public static IncludeLogFilesConfiguration getIncludeLogFilesConfiguration(Context ctx) {
        if(HiccupUtil.isForceEnabledHiccup()) {
            return IncludeLogFilesConfiguration.LAST_KMSG;
        }

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        String setting = preferences.getString(ctx.getString(R.string.PREF_KEY_LOGGING_OPTIONS), "last_kmsg");
        switch (setting){
            case "none": return IncludeLogFilesConfiguration.NONE;
            case "last_kmsg": return IncludeLogFilesConfiguration.LAST_KMSG;
            case "ALL": return IncludeLogFilesConfiguration.LAST_KMSG; // The ALL option was removed.
            default: return IncludeLogFilesConfiguration.NONE;
        }
    }

    public static void setCrashReportingEnabled(Context context, boolean isChecked) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(context.getString(R.string.PREF_KEY_CRASH_REPORTING_ENABLED), isChecked);
        editor.apply();
    }

    enum IncludeLogFilesConfiguration {
        NONE,
        LAST_KMSG,
    }
}
