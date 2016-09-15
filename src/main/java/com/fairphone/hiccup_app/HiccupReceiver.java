/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 *
 * Copyright 2016 Fairphone B.V.
 */

package com.fairphone.hiccup_app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class HiccupReceiver extends BroadcastReceiver {
    public HiccupReceiver() {
    }

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent.getAction().equals("android.net.conn.CONNECTIVITY_CHANGE")) {
            Intent pushIntent = new Intent(context, HiccupService.class);
            pushIntent.setAction(HiccupService.ACTION_CHECK_UPLOAD);
            context.startService(pushIntent);
        }

        /* Everything below here we only want to do if Hiccupd is running */
        if (!HiccupUtil.isHiccupdRunning()) {
            return;
        }

        if (intent.getAction().equals(Intent.ACTION_BOOT_COMPLETED)) {
            Intent pushIntent = new Intent(context, HiccupService.class);
            pushIntent.setAction(HiccupService.ACTION_REBOOT_COMPLETE);
            context.startService(pushIntent);
        }

        if (intent.getAction().equals(Intent.ACTION_SHUTDOWN)) {
            Intent pushIntent = new Intent(context, HiccupService.class);
            pushIntent.setAction(HiccupService.ACTION_SHUTDOWN);
            context.startService(pushIntent);
        }

    }
}
