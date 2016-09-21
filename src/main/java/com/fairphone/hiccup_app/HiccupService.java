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

import android.app.AlarmManager;
import android.app.IntentService;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.support.v4.app.NotificationCompat;

import java.util.Date;

public class HiccupService extends IntentService implements HiccupUtil.CrashReportUploadCallback {
    static final String ACTION_REBOOT_COMPLETE = "com.fairphone.hiccup.action.REBOOT_COMPLETED";
    static final String ACTION_SHUTDOWN        = "com.fairphone.hiccup.action.SHUTDOWN";
    static final String ACTION_CHECK_UPLOAD    = "com.fairphone.hiccup.action.CHECK_UPLOAD";
    static final String ACTION_GENERATE_FAKE_CRASHREPORT = "com.fairphone.hiccup.action.SIMULATE_CRASH";
    static final String ACTION_CHECK_PINGBACK  = "com.fairphone.hiccup.action.CHECK_PING_BACK";


    static private final int mNotificationIDUpload = 1;
    static private final int mNotificationIDReport = 1;

    static private final long PINGBACK_INTERVAL_MILLIES = 24*60*60*1000;


    private NotificationManager mNotificationManager;

    public HiccupService() {
        super("HiccupService");
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        mNotificationManager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (intent != null) {
            final String action = intent.getAction();
            if (ACTION_REBOOT_COMPLETE.equals(action)) {
                handleRebootComplete();
            }
            if (ACTION_SHUTDOWN.equals(action)) {
                handleShutdown();
            }
            if (ACTION_CHECK_UPLOAD.equals(action)) {
                checkUpload();
            }
            if (ACTION_GENERATE_FAKE_CRASHREPORT.equals(action)) {
                generateFakeCrashReport();
            }
            if (ACTION_CHECK_PINGBACK.equals(action)) {
                checkAndSetPingBackTimer();
            }
        }
    }

    private void generateFakeCrashReport() {
        showNewCrashReportNotification();
        CrashReport.createFakeCrashReport(this);
        checkUpload();
    }

    private void checkUpload() {
        /* do we have s/t to upload */
        CrashReportDB crashReportDB = new CrashReportDB(this);
        if (crashReportDB.getNumNotUploadedCrashReportsIncludingPingBacks() == 0) {
            mNotificationManager.cancel(mNotificationIDUpload);
            return;
        }
        SystemClock.sleep(2000);
        if (!HiccupUtil.isConnectedToWifi(this)) {
            return;
        }
        uploadCrashReports();
    }

    private synchronized void uploadCrashReports() {
        CrashReportDB crashReportDB = new CrashReportDB(this);

        long ids[] = crashReportDB.getIdsOfNotUploadedCrashReports();
        if (ids.length == 0) {
            mNotificationManager.cancel(mNotificationIDUpload);
            return;
        }
        showUploadNotification();
        CrashReport crashReport = crashReportDB.getCrashReport(ids[0]);
        HiccupUtil.uploadCrashReport(this, crashReport, this);
    }

    private boolean wasProperlyShutdown() {
        SharedPreferences preferences = getSharedPreferences(getString(R.string.PREF_NAME), 0);
        return preferences.getBoolean(getString(R.string.WAS_PROPERLY_SHUTDOWN), true);
    }

    private void handleRebootComplete() {
        detectAndRegisterCrash();
        checkAndSetPingBackTimer();
        prepareCrashDetection();
    }

    private void checkAndSetPingBackTimer() {
        Date lastPingBackDate = HiccupPreferences.getLastPingBackDate(this);
        Date now = new Date();
        if (now.getTime() - lastPingBackDate.getTime() > PINGBACK_INTERVAL_MILLIES) {
            CrashReport.createPingBackReport(this);
            HiccupPreferences.setLastPingBackDate(this, now);
            lastPingBackDate = now;
        }
        setPingBackTimer(lastPingBackDate);
    }

    private void setPingBackTimer(Date lastPingBackDate) {
        Intent intent = new Intent(this, HiccupService.class).setAction(ACTION_CHECK_PINGBACK);
        PendingIntent pendingIntent = PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager alarmManager = (AlarmManager) this.getSystemService(Context.ALARM_SERVICE);
        alarmManager.setInexactRepeating(AlarmManager.ELAPSED_REALTIME,
                lastPingBackDate.getTime()+ PINGBACK_INTERVAL_MILLIES,
                AlarmManager.INTERVAL_DAY, pendingIntent);
    }

    private void detectAndRegisterCrash() {
        if (!wasProperlyShutdown()
                && HiccupPreferences.isCrashReportingEnabled(this)
                && HiccupUtil.isHiccupdRunning()) {
            showNewCrashReportNotification();
            CrashReport.createCrashReport(this);
            checkUpload();
        }
    }

    private void prepareCrashDetection() {
        SharedPreferences preferences = getSharedPreferences(getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(getString(R.string.WAS_PROPERLY_SHUTDOWN), false);
        editor.apply();
    }

    private void handleShutdown() {
        SharedPreferences preferences = getSharedPreferences(getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(getString(R.string.WAS_PROPERLY_SHUTDOWN), true);
        editor.apply();
    }

    @Override
    public void onCrashReportUploadFinish(CrashReport crashReport, boolean success) {
        CrashReportDB crashReportDB = new CrashReportDB(this);
        if (success) {
            crashReport.setAlreadySent(true);
            crashReportDB.updateCrashReport(crashReport);

            if (crashReport.getReportType() == "PING_REPORT")
                crashReportDB.deleteCrashReport(crashReport);

            Intent pushIntent = new Intent(this, HiccupService.class);

            pushIntent.setAction(HiccupService.ACTION_CHECK_UPLOAD);
            this.startService(pushIntent);
        } else {
            showUploadErrorNotification();
        }
    }

    private void showUploadNotification() {
        if (!HiccupPreferences.isNotificationEnabled(this)) {
            return;
        }
        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(this)
                        .setSmallIcon(R.drawable.ic_hiccup_notification)
                        .setContentTitle(getString(R.string.upload_crashreport_notification_title))
                        .setContentText(getString(R.string.upload_crashreport_notification_text));
        mBuilder.setAutoCancel(true);
        mBuilder.setOngoing(true);
        mNotificationManager.notify(mNotificationIDUpload, mBuilder.build());
    }

    private void showUploadErrorNotification() {
        if (!HiccupPreferences.isNotificationEnabled(this)) {
            return;
        }
        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(this)
                        .setSmallIcon(R.drawable.ic_hiccup_notification)
                        .setContentTitle(getString(R.string.upload_error_notification_title))
                        .setContentText(getString(R.string.upload_error_notification_text));
        mBuilder.setAutoCancel(true);
        mBuilder.setOngoing(false);
        mNotificationManager.notify(mNotificationIDUpload, mBuilder.build());
    }

    private void showNewCrashReportNotification() {
        if (!HiccupPreferences.isNotificationEnabled(this)) {
            return;
        }
        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(this)
                        .setSmallIcon(R.drawable.ic_hiccup_notification)
                        .setContentTitle(getString(R.string.crash_detected_notification_title))
                        .setContentText(getString(R.string.crash_detected_notification_text));
        mBuilder.setAutoCancel(true);
        mNotificationManager.notify(mNotificationIDReport, mBuilder.build());
    }
}