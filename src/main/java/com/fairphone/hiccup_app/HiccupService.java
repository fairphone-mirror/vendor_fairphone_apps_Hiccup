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

import android.app.IntentService;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.support.v4.app.NotificationCompat;


public class HiccupService extends IntentService implements HiccupUtil.CrashReportUploadCallback {
    static final String ACTION_REBOOT_COMPLETE = "com.fairphone.hiccup.action.REBOOT_COMPLETED";
    static final String ACTION_SHUTDOWN        = "com.fairphone.hiccup.action.SHUTDOWN";
    static final String ACTION_CHECK_UPLOAD    = "com.fairphone.hiccup.action.CHECK_UPLOAD";
    static final String ACTION_SIMULATE_CRASH  = "com.fairphone.hiccup.action.SIMULATE_CRASH";

    static private final int mNotificationIDUpload = 1;
    static private final int mNotificationIDReport = 1;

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
            if (ACTION_SIMULATE_CRASH.equals(action)) {
                simulate_crash();
            }
        }
    }

    private void simulate_crash() {
        showNewCrashReportNotification();
        CrashReport.createCrashReport(this, true);
        checkUpload();
    }

    private void checkUpload() {
        /* do we have s/t to upload */
        CrashReportDB crashReportDB = new CrashReportDB(this);

        if (crashReportDB.getNumNotUploadedCrashReports() == 0) {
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
        if (!wasProperlyShutdown() && HiccupUtil.isCrashReportingEnabled(this)) {
            registerCrash();
        }
        SharedPreferences preferences = getSharedPreferences(getString(R.string.PREF_NAME), 0);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(getString(R.string.WAS_PROPERLY_SHUTDOWN), false);
        editor.apply();
    }

    private void registerCrash() {
        showNewCrashReportNotification();
        CrashReport.createCrashReport(this);
        checkUpload();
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
            Intent pushIntent = new Intent(this, HiccupService.class);
            pushIntent.setAction(HiccupService.ACTION_CHECK_UPLOAD);
            this.startService(pushIntent);
        } else {
            showUploadErrorNotification();
        }
    }

    private void showUploadNotification() {
        if (!HiccupUtil.isNotificationEnabled(this)) {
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
        if (!HiccupUtil.isNotificationEnabled(this)) {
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
        if (!HiccupUtil.isNotificationEnabled(this)) {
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