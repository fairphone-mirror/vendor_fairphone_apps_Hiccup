/*
 * Copyright (C) 2016 Fairphone B.V.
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

package com.fairphone.hiccup_app;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.fairphone.hiccup.HiccupdService;
import com.fairphone.hiccup_app.R;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.UUID;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

class HiccupUtil {
    static void LOG(String msg) {
        Log.i("HICCUP", msg);
    }

    public static String getBuildFingerPrint() {
        Process proc = null;
        try {
            proc = Runtime.getRuntime().exec(new String[]{"/system/bin/getprop", "ro.build.fingerprint"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            return reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getUptime() {
        Process proc = null;
        try {
            proc = Runtime.getRuntime().exec(new String[]{"/system/bin/uptime"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            return reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void initIfNecessary(Context ctx) {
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

    public static String getBootReason() {
        String ret = null;
        try {
            HiccupdService hiccupd = HiccupdService.getInstance();
            ret = hiccupd.getBootReason();
            LOG("BOOTREASON: " + ret);
        } catch (Exception e) {
            HiccupUtil.LOG("error talking to Hiccupd\n" + e.toString());
        }
        return ret;
    }

    public static String getPowerOnReason() {
        String ret = null;
        try {
            HiccupdService hiccupd = HiccupdService.getInstance();
            ret = hiccupd.getPowerOnReason();
            LOG("PON_REASON: " + ret);
        } catch (Exception e) {
            HiccupUtil.LOG("error talking to Hiccupd\n" + e.toString());
        }
        return ret;
    }

    public static String getPowerOffReason() {
        String ret = null;
        try {
            HiccupdService hiccupd = HiccupdService.getInstance();
            ret = hiccupd.getPowerOffReason();
            LOG("POFF_REASON: " + ret);
        } catch (Exception e) {
            HiccupUtil.LOG("error talking to Hiccupd\n" + e.toString());
        }
        return ret;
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

    static public boolean isHiccupLogging() {
        Process proc;
        try {
            proc = Runtime.getRuntime().exec(new String[]{"/system/bin/getprop", "persist.fp.hiccup.logging"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            return reader.readLine().equals("1");
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    static private String getHiccupURL(Context ctx) {
        String ret = "https://api.fairphone.com/hiccup/crashreport/";
        try {
            Process proc = Runtime.getRuntime().exec(new String[]{"/system/bin/getprop", "persist.fp.hiccup.url"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            String output = reader.readLine();
            if (!output.isEmpty()) {
                ret = output;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ret;
    }

    static void uploadCrashReport(Context ctx, final CrashReport crashReport, final CrashReportUploadCallback cb) {
        URL upLoadServerUrl;
        String uuid = getUUID(ctx);
        try {
            String urlString = getHiccupURL(ctx);

            upLoadServerUrl = new URL(urlString);

        } catch (MalformedURLException e) {
            e.printStackTrace();
            return;
        }

        OkHttpClient httpClient = new OkHttpClient();

        MultipartBody.Builder builder = new MultipartBody.Builder();
        builder.setType(MultipartBody.FORM);

        if (!"".equals(crashReport.getLogFilesPath())) {
            File file = new File(crashReport.getLogFilesPath());
            LOG("Uploading: " + crashReport.getLogFilesPath());
            builder.addFormDataPart("crashreport", file.getName(),
                    RequestBody.create(MediaType.parse("application/zip"), file));
        } else {
            LOG("No logs to upload...");
        }

        builder.addFormDataPart("uuid", uuid);
        builder.addFormDataPart("uptime", crashReport.getUptime());
        builder.addFormDataPart("aux_data", crashReport.getAuxData());
        builder.addFormDataPart("power_on_reason", crashReport.getPowerOnReason());
        builder.addFormDataPart("power_off_reason", crashReport.getPowerOffReason());
        builder.addFormDataPart("boot_reason", crashReport.getBootReason());
        builder.addFormDataPart("build_fingerprint", crashReport.getBuildFingerPrint());
        builder.addFormDataPart("date", new java.sql.Timestamp(crashReport.getDate().getTime()).toString());

        MultipartBody body = builder.build();

        Request request = new Request.Builder().url(upLoadServerUrl).post(body).build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                HiccupUtil.LOG("Error uploading file (1)");
                HiccupUtil.LOG(e.toString());
                cb.onCrashReportUploadFinish(crashReport, false);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    // TODO: retry?
                    HiccupUtil.LOG("Error uploading File (2)");
                    cb.onCrashReportUploadFinish(crashReport, false);
                } else {
                    HiccupUtil.LOG("File Successfully uploaded");
                    cb.onCrashReportUploadFinish(crashReport, true);
                }
                response.close();
            }
        });
    }

    static public String getUUID(Context ctx) {
        initIfNecessary(ctx);
        SharedPreferences preferences = ctx.getSharedPreferences(ctx.getString(R.string.PREF_NAME), 0);
        return preferences.getString("com.fairphone.hiccup.UUID", "NO_UUID");
    }

    static public boolean isConnectedToWifi(Context ctx) {
        ConnectivityManager connMgr = (ConnectivityManager)
                ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connMgr.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        return networkInfo.isConnected();
    }

    interface CrashReportUploadCallback {
        void onCrashReportUploadFinish(CrashReport crashReportLogFiles, boolean success);
    }
}
