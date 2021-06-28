/*
 * Copyright (C) 2016-2021 Fairphone B.V.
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

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.UserHandle;
import android.os.UserManager;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.fairphone.hiccup.HiccupdService;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class HiccupUtil {
    private static final String FILENAME_PROC_CPUINFO = "/proc/cpuinfo";
    private static final String BINARY_GETPROP = "/system/bin/getprop";
    private static final String CLIPBOARD_LABEL_UUID = "HICCUP_UUID";
    private static final String SYSTEM_PROP_FINGERPRINT = "ro.build.fingerprint";
    private static final String SYSTEM_PROP_BASEBAND_VERSION = "gsm.version.baseband";
    private static final String SYSTEM_PROP_FORCE_ENABLE_HICCUP = "ro.fp.hiccup.force_enable";
    private static final String SYSTEM_PROP_SHUTDOWN_CLEAN = "runtime.last_shutdown_was_clean";
    // Send a heartbeat once within 24h (HEARTBEAT_INTERVAL_MS). Try keeping mostly identical
    // intervals by setting a small HEARTBEAT_FLEX_MS.
    private static final long HEARTBEAT_INTERVAL_MS = 24*60*60*1000;
    private static final long HEARTBEAT_FLEX_MS = 15*60*1000;

    static void LOG(String msg) {
        Log.i("HICCUP", msg);
    }

    public static String getBuildFingerPrint() {
        return HiccupUtil.getSystemProperty(SYSTEM_PROP_FINGERPRINT);
    }

    public static String getRadioVersion() {
        return HiccupUtil.getSystemProperty(SYSTEM_PROP_BASEBAND_VERSION);
    }

    public static boolean isForceEnabledHiccup() {
        return "1".equals(HiccupUtil.getSystemProperty(SYSTEM_PROP_FORCE_ENABLE_HICCUP));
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

    @NonNull
    public static String getUuid(@NonNull Context ctx) {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        return preferences.getString(ctx.getString(R.string.PREF_KEY_UUID), "");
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

    public static boolean isHiccupdRunning() {
        return HiccupdService.getInstance() != null;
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

    public static int getVersionCode(Context ctx) {
        PackageInfo pInfo = null;
        try {
            pInfo = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return pInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return -1;
        }
    }

    static boolean isUserDebugBuild() {
        return getBuildFingerPrint().contains("userdebug");
    }

    static public Date getBoardDate() {
        return BoardDate.getBoardDate();
    }

    /**
     * Returns the Hardware value in /proc/cpuinfo, else returns "Unknown".
     * @return a string that describes the processor
     */
    public static String getDeviceProcessorInfo() {
        // Hardware : XYZ
        final String PROC_HARDWARE_REGEX = "Hardware\\s*:\\s*(.*)$"; /* hardware string */

        try {
            BufferedReader reader = new BufferedReader(new FileReader(FILENAME_PROC_CPUINFO));
            String cpuinfo;

            try {
                while (null != (cpuinfo = reader.readLine())) {
                    if (cpuinfo.startsWith("Hardware")) {
                        Matcher m = Pattern.compile(PROC_HARDWARE_REGEX).matcher(cpuinfo);
                        if (m.matches()) {
                            return m.group(1);
                        }
                    }
                }
                return "Unknown";
            } finally {
                reader.close();
            }
        } catch (IOException e) {
            LOG("IO Exception when getting cpuinfo for Device Info screen");
            return "Unknown";
        }
    }


    public static boolean isOwner(Context ctx) {
        UserHandle userHandle = android.os.Process.myUserHandle();
        UserManager userManager = (UserManager) ctx.getSystemService(Context.USER_SERVICE);
        if(null != userManager)
        {
            long userSerialNumber = userManager.getSerialNumberForUser(userHandle);
            return 0 == userSerialNumber;
        }
        else
            return false;
    }

    private static String getSystemProperty(String key) {
        Process proc = null;
        try {
            proc = Runtime.getRuntime().exec(new String[]{BINARY_GETPROP, key});
            BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            return reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void copyUuidToClipboard(@NonNull Context ctx) {
        copyTextToClipboard(ctx, CLIPBOARD_LABEL_UUID, getUuid(ctx));
        Toast.makeText(ctx, R.string.uuid_copied_to_clipboard, Toast.LENGTH_SHORT).show();
    }

    public static void copyTextToClipboard(@NonNull Context ctx,
                                           @NonNull String label,
                                           @NonNull String text) {
        ClipboardManager clipboard = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        ClipData clip = ClipData.newPlainText(label, text);
        clipboard.setPrimaryClip(clip);
    }

    public static boolean wasProperlyShutdown() {
        return "1".equals(HiccupUtil.getSystemProperty(SYSTEM_PROP_SHUTDOWN_CLEAN));
    }

    public static void checkAndSetHeartbeatTimer(@NonNull Context context) {
        // Ensure to create a heartbeat once directly after boot if needed.
        checkAndCreateHeartbeatReport(context);
        scheduleHeartbeatTimer(context);
    }

    public static void registerNetworkChangeReceiver(@NonNull Context context) {
        HiccupReceiver receiver = new HiccupReceiver();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        context.registerReceiver(receiver, filter);
    }

    public static void checkAndCreateHeartbeatReport(@NonNull Context context) {
        Date lastHeartbeatDate = HiccupSettings.getLastHeartbeatDate(context);
        Date now = new Date();
        if (now.getTime() - lastHeartbeatDate.getTime() > HEARTBEAT_INTERVAL_MS - HEARTBEAT_FLEX_MS
            || now.getTime() < lastHeartbeatDate.getTime()) {
            HiccupUtil.LOG("Creating heartbeat");
            HiccupReport.createHeartbeatReport(context);
            HiccupSettings.setLastHeartbeatDate(context, now);
        } else {
            HiccupUtil.LOG("Skipping heartbeat, not due yet.");
        }
    }

    private static void scheduleHeartbeatTimer(@NonNull Context context) {
        ComponentName serviceName = new ComponentName(context.getPackageName(), HiccupService.class.getName());
        JobInfo jobInfo = new JobInfo.Builder(0, serviceName)
                .setPeriodic(HEARTBEAT_INTERVAL_MS, HEARTBEAT_FLEX_MS)
                .build();
        JobScheduler jobScheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        jobScheduler.schedule(jobInfo);
    }

    public static void detectAndRegisterCrash(@NonNull Context context) {
        HiccupUtil.LOG("Reboot complete: Checking reboot state.");
        boolean wasProperlyShutdown = HiccupUtil.wasProperlyShutdown();
        boolean isCrashReportingEnabled = HiccupSettings.isCrashReportingEnabled(context);
        boolean isHiccupdRunning = HiccupUtil.isHiccupdRunning();
        HiccupUtil.LOG(
                "wasProperlyShutdown: " + wasProperlyShutdown + ", " +
                "isCrashReportingEnabled: " + isCrashReportingEnabled + ", " +
                "isHiccupdRunning: " + isHiccupdRunning);
        if (!wasProperlyShutdown && isCrashReportingEnabled && isHiccupdRunning) {
            HiccupUtil.LOG("Reboot complete: Crash detected.");
            HiccupReport.createCrashReport(context);
        } else {
            HiccupUtil.LOG("Reboot complete: No Crash detected.");
        }
    }
}
