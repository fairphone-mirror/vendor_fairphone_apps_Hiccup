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

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.support.v4.content.LocalBroadcastManager;

import java.util.ArrayList;

class CrashReportDB {

    static final public String db_changed_action = "com.fairphone.hiccup.CRASHREPORT_DB_CHANGED";
    private CrashReportDBHelper crashReportHelper = null;
    private final LocalBroadcastManager broadcastManager;

    CrashReportDB(Context ctx) {
        crashReportHelper = new CrashReportDBHelper(ctx);
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();
        broadcastManager = LocalBroadcastManager.getInstance(ctx);
    }


    SQLiteDatabase getDB(Context ctx) {
        SQLiteDatabase database = crashReportHelper.getWritableDatabase();
        if (database == null)
            HiccupUtil.LOG("Could not get Database");
        return database;
    }

    private void sendBroadcast() {
        Intent intent = new Intent(db_changed_action);
        broadcastManager.sendBroadcast(intent);
    }

    public CrashReport putCrashReport(CrashReport report) {
        // Create a new map of values, where column names are the keys
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BUILDFINGERPRINT, report.getBuildFingerPrint());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_DATE, new java.sql.Timestamp(report.getDate().getTime()).toString());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_LOGFILE_PATH, report.getLogFilesPath());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BOOTREASON, report.getBootReason());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWERONREASON, report.getPowerOnReason());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWEROFFREASON, report.getPowerOffReason());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_AUX_DATA, report.getAuxData());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_UPTIME, report.getUptime());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT, report.isAlreadySent());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_REPORT_TYPE, report.getReportType());
        long id;
        id = db.insert(CrashReportDBContract.CrashReportEntry.TABLE_NAME, null, values);
        report.setId(id);
        sendBroadcast();
        db.close();
        return report;
    }

    public CrashReport getCrashReport(long id) {
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();

        // Create a new map of values, where column names are the keys
        String[] projection = {
                CrashReportDBContract.CrashReportEntry._ID,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BUILDFINGERPRINT,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_LOGFILE_PATH,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BOOTREASON,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWERONREASON,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWEROFFREASON,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_DATE,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_AUX_DATA,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_UPTIME,
                CrashReportDBContract.CrashReportEntry.COLUMN_NAME_REPORT_TYPE,
        };

        String selection = CrashReportDBContract.CrashReportEntry._ID + " LIKE ?";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor c = db.query(CrashReportDBContract.CrashReportEntry.TABLE_NAME,

                projection, selection, selectionArgs, null, null, null);
        if (c.getCount() != 1) {
            return null;
        }
        c.moveToNext();

        CrashReport ret = new CrashReport();
        ret.setId(c.getLong(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry._ID)));
        ret.setBootReason(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BOOTREASON)));
        ret.setLogFilesPath(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_LOGFILE_PATH)));
        ret.setDate(java.sql.Timestamp.valueOf(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_DATE))));
        ret.setAlreadySent(Boolean.valueOf(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT))));
        ret.setBuildFingerPrint(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BUILDFINGERPRINT)));
        ret.setUptime(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_UPTIME)));
        ret.setAuxData(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_AUX_DATA)));
        ret.setPowerOnReason(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWERONREASON)));
        ret.setPowerOffReason(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWEROFFREASON)));
        ret.setReportType(c.getString(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_REPORT_TYPE)));

        c.close();
        sendBroadcast();
        db.close();

        return ret;
    }

    public CrashReport updateCrashReport(CrashReport report) {
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();

        // Create a new map of values, where column names are the keys
        ContentValues values = new ContentValues();
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BUILDFINGERPRINT, report.getBuildFingerPrint());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_DATE, new java.sql.Timestamp(report.getDate().getTime()).toString());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_LOGFILE_PATH, report.getLogFilesPath());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_BOOTREASON, report.getBootReason());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_AUX_DATA, report.getAuxData());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_UPTIME, report.getUptime());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT, report.isAlreadySent());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWERONREASON, report.getPowerOnReason());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_POWEROFFREASON, report.getPowerOffReason());
        values.put(CrashReportDBContract.CrashReportEntry.COLUMN_NAME_REPORT_TYPE, report.getReportType());

        String selection = CrashReportDBContract.CrashReportEntry._ID + " LIKE ?";
        String[] selectionArgs = {String.valueOf(report.getId())};

        db.update(CrashReportDBContract.CrashReportEntry.TABLE_NAME, values, selection, selectionArgs);
        sendBroadcast();
        db.close();

        return report;
    }

    public void deleteCrashReport(CrashReport report) {
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();
        String selection = CrashReportDBContract.CrashReportEntry._ID + " LIKE ?";
        String[] selectionArgs = {String.valueOf(report.getId())};
        db.delete(CrashReportDBContract.CrashReportEntry.TABLE_NAME,selection, selectionArgs);
        sendBroadcast();
        db.close();
    }


    public long[] getIdsOfNotUploadedCrashReports() {
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();

        String[] projection = {
                CrashReportDBContract.CrashReportEntry._ID,
        };

        // Define 'where' part of query.
        String selection = CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT + " LIKE ?";
        // Specify arguments in placeholder order.
        String[] selectionArgs = {"0"};

        Cursor c = db.query(CrashReportDBContract.CrashReportEntry.TABLE_NAME,
                projection, selection, selectionArgs, null, null, null);

        long ret[] = new long[c.getCount()];
        int i = 0;

        while (c.moveToNext()) {
            ret[i] = c.getLong(c.getColumnIndexOrThrow(CrashReportDBContract.CrashReportEntry._ID));
        }
        c.close();
        db.close();
        return ret;
    }

    public int getNumNotUploadedCrashReportsExcludingPingBacks() {
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();

        String[] projection = {
                CrashReportDBContract.CrashReportEntry._ID,
        };

        String selection = CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT + " LIKE ? AND " + CrashReportDBContract.CrashReportEntry.COLUMN_NAME_REPORT_TYPE + " NOT LIKE ?";
        // Specify arguments in placeholder order.
        String[] selectionArgs ={"0", "PING_REPORT"};

        Cursor c = db.query(CrashReportDBContract.CrashReportEntry.TABLE_NAME,
                projection, selection, selectionArgs, null, null, null);

        int ret = c.getCount();
        c.close();
        db.close();

        return ret;
    }

    public int getNumNotUploadedCrashReportsIncludingPingBacks() {
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();

        String[] projection = {
                CrashReportDBContract.CrashReportEntry._ID,
        };

        String selection = CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT + " LIKE ?";
        // Specify arguments in placeholder order.
        String[] selectionArgs ={"0"};

        Cursor c = db.query(CrashReportDBContract.CrashReportEntry.TABLE_NAME,
                projection, selection, selectionArgs, null, null, null);

        int ret = c.getCount();
        c.close();
        db.close();

        return ret;
    }

    public int getNumUploadedCrashReportsExcludingPingBacks() {
        SQLiteDatabase db = crashReportHelper.getWritableDatabase();

        String[] projection = {
                CrashReportDBContract.CrashReportEntry._ID,
        };

        // Define 'where' part of query.
        String selection = CrashReportDBContract.CrashReportEntry.COLUMN_NAME_ALREADY_SENT + " LIKE ? AND "+ CrashReportDBContract.CrashReportEntry.COLUMN_NAME_REPORT_TYPE + " NOT LIKE ?";
        // Specify arguments in placeholder order.
        String[] selectionArgs = {"1", "PING_REPORT"};

        Cursor c = db.query(CrashReportDBContract.CrashReportEntry.TABLE_NAME,
                projection, selection, selectionArgs, null, null, null);

        int ret = c.getCount();
        c.close();
        db.close();

        return ret;
    }
}


