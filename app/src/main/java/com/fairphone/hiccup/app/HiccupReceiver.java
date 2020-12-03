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

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;

public class HiccupReceiver extends BroadcastReceiver {

    private static final String ACTION_CONNECTIVITY_CHANGE = "android.net.conn.CONNECTIVITY_CHANGE";
    private static final String ACTION_SECRET_CODE = "android.provider.Telephony.SECRET_CODE";
    private static final String ACTION_GENERATE_FAKE_REPORT = "com.fairphone.hiccup.app.action.SIMULATE_CRASH";

    @Override
    public void onReceive(Context context, Intent intent) {
        HiccupUtil.LOG("ACTION: " + intent.getAction() + " received");
        if (!HiccupUtil.isOwner(context)) {
            return;
        }

        if (ACTION_CONNECTIVITY_CHANGE.equals(intent.getAction())) {
            checkUpload(context);
        }

        if (ACTION_SECRET_CODE.equals(intent.getAction())) {
            Intent activityIntent = new Intent(context, HiccupSettings.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(activityIntent);
        }

        /* Everything below here we only want to do if Hiccupd is running */
        if (!HiccupUtil.isHiccupdRunning()) {
            HiccupUtil.LOG("Hiccup is not running.");
            return;
        }

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            handleBootComplete(context);
        }

        if (Intent.ACTION_SHUTDOWN.equals(intent.getAction())) {
            handleShutdown(context);
        }

        if (ACTION_GENERATE_FAKE_REPORT.equals(intent.getAction())) {
            HiccupReport.createFakeCrashReport(context);
        }
    }

    private void checkUpload(@NonNull Context context) {
        HiccupUploader.trigger(context);
    }

    private void handleBootComplete(@NonNull Context context) {
        HiccupUtil.detectAndRegisterCrash(context);
        HiccupUtil.checkAndSetHeartbeatTimer(context);
        HiccupUtil.setWasProperlyShutdown(context, false);
    }

    private void handleShutdown(@NonNull Context context) {
        HiccupUtil.setWasProperlyShutdown(context, true);
    }
}
