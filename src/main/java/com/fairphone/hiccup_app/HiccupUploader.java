package com.fairphone.hiccup_app;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.support.v4.content.LocalBroadcastManager;

/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 * <p>
 * Copyright 2016 Fairphone B.V.
 */

/**
 * This is convenience class for uploading reports. It wraps the synchronous
 * interface of {@link HiccupAPIClient } into a asynchronous interface that
 * can be called from services and UI threads.
 */

public class HiccupUploader {

    private class UploaderTask extends AsyncTask<Long, Integer, Long> {
        @Override
        protected Long doInBackground(Long... unused) {
            HiccupAPIClient client = null;
            long ids[] = new HiccupReportDB(mContext).getIdsOfNotUploadedReports();
            long uploaded_count = 0;
            long size = ids.length;
            if (size > 0) {
               sendUploadStartedBroadcast(size);
            }
            try {
                client = new HiccupAPIClient(mContext);
                for (long id : ids) {
                    client.uploadReport(id);
                    uploaded_count++;
                    sendUploadProgressBroadcast(uploaded_count, size);
                }
            } catch (HiccupAPIClient.SendingOverMobileDataProhibitedException e) {
                e.printStackTrace();
            } catch (HiccupAPIClient.HiccupServerProtocolViolationException e) {
                e.printStackTrace();
            } catch (HiccupAPIClient.HiccupServerCommunicationException e) {
                e.printStackTrace();
            }
            sendUploadFinishedBroadcast(uploaded_count);
            return uploaded_count;
        }
    }

    public static final  String upload_started_action = "com.fairphone.hiccup.UPLOAD_STARTED";
    public static final  String upload_progress_action = "com.fairphone.hiccup.UPLOAD_PROGRESS";
    public static final  String upload_finished_action = "com.fairphone.hiccup.UPLOAD_FINISHED";

    private static HiccupUploader instance = null;

    private Context mContext;
    private final LocalBroadcastManager broadcastManager;
    private UploaderTask mUploaderTask;

    private void sendUploadStartedBroadcast(long count) {
        Intent intent = new Intent(upload_started_action);
        intent.putExtra("total", count);
        broadcastManager.sendBroadcast(intent);
    }

    private void sendUploadProgressBroadcast(long count, long total) {
        Intent intent = new Intent(upload_progress_action);
        intent.putExtra("count", count);
        intent.putExtra("total", total);
        broadcastManager.sendBroadcast(intent);
    }

    private void sendUploadFinishedBroadcast(long total) {
        Intent intent = new Intent(upload_finished_action);
        intent.putExtra("total", total);
        broadcastManager.sendBroadcast(intent);
    }

    private HiccupUploader(Context ctx) {
        this.mContext = ctx;
        mUploaderTask = new UploaderTask();
        broadcastManager = LocalBroadcastManager.getInstance(ctx);
    }

    /**
     * This will cause the {@link HiccupUploader} to upload all pending crash reports.
     * The progress, success or failure of the upload will be communicated through the
     * upload_finished_action, upload_progress_action and upload_finished_action.
     *
     * @param ctx
     */
    public static void trigger(Context ctx) {
        if (instance == null) {
            instance = new HiccupUploader(ctx);
        }
        instance.mUploaderTask.executeOnExecutor(AsyncTask.SERIAL_EXECUTOR);
    }

}
