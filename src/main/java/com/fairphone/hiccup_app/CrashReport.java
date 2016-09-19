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

import android.content.Context;

import java.util.Date;


public class CrashReport {
    private long id;

    private String logfilesPath;
    private String bootReason;
    private String powerOnReason;
    private String powerOffReason;
    private String buildFingerPrint;
    private String uptime;
    private Date date;
    private boolean alreadySent;
    private String auxData;
    private String reportType;

    public enum ReportType {
        CRASH_REPORT,
        FAKE_CRASH_REPORT,
        PING_BACK_REPORT
    }

    public static CrashReport createCrashReport(Context ctx, ReportType type) {
        CrashReport ret = new CrashReport();
        ret.buildFingerPrint = HiccupUtil.getBuildFingerPrint();

        switch (type) {
            case CRASH_REPORT:      ret.reportType = "CRASH_REPORT"; break;
            case FAKE_CRASH_REPORT: ret.reportType = "FAKE_CRASH_REPORT"; break;
            case PING_BACK_REPORT:  ret.reportType = "PING_REPORT"; break;
        }

        ret.bootReason = HiccupUtil.getBootReason();
        ret.powerOnReason = HiccupUtil.getPowerOnReason();
        ret.powerOffReason = HiccupUtil.getPowerOffReason();

        ret.date = new Date();
        ret.alreadySent = false;

        ret.setAuxData(HiccupPreferences.getAuxData(ctx));
        ret.setUptime(HiccupUtil.getUptime());
        ret.logfilesPath = "";

        getLogfilesIfNeeded(ctx, ret);

        CrashReportDB db = new CrashReportDB(ctx);
        return db.putCrashReport(ret);
    }

    private static void getLogfilesIfNeeded(Context ctx, CrashReport report) {
        if ("PING_REPORT".equals(report.reportType))
            return; /* no logs for pingbacks */
        HiccupPreferences.IncludeLogfilesConfiguration configuration = HiccupPreferences.getIncludeLogfilesConfiguration(ctx);
        CrashReportLogFiles logfiles;
        switch (configuration) {
            case NONE:
                break;
            case LAST_KMSG:
            case ALL:
                 logfiles = CrashReportLogFiles.fetchCrashReportLogfiles(ctx,configuration);
                if (logfiles != null)
                    report.logfilesPath = logfiles.getCrashReportFile().getAbsolutePath();
                break;
        }
    }

    public static void createCrashReport(Context ctx) {
        createCrashReport(ctx, ReportType.CRASH_REPORT);
    }

    public static void createFakeCrashReport(Context ctx) {
        createCrashReport(ctx, ReportType.FAKE_CRASH_REPORT);
    }

    public static void createPingBackReport(Context ctx) {
        createCrashReport(ctx, ReportType.FAKE_CRASH_REPORT);
    }


    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getPowerOnReason() {
        return powerOnReason;
    }

    public void setPowerOnReason(String powerOnReason) {
        this.powerOnReason = powerOnReason;
    }

    public String getPowerOffReason() {
        return powerOffReason;
    }

    public void setPowerOffReason(String powerOffReason) {
        this.powerOffReason = powerOffReason;
    }

    public String getAuxData() {
        return auxData;
    }

    public void setAuxData(String auxData) {
        this.auxData = auxData;
    }

    public String getUptime() {
        return uptime;
    }

    public void setUptime(String uptime) {
        this.uptime = uptime;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLogFilesPath() {
        return logfilesPath;
    }

    public void setLogFilesPath(String logfilesPath) {
        this.logfilesPath = logfilesPath;
    }

    public String getBootReason() {
        return bootReason;
    }

    public void setBootReason(String bootReason) {
        this.bootReason = bootReason;
    }

    public String getBuildFingerPrint() {
        return buildFingerPrint;
    }

    public void setBuildFingerPrint(String buildFingerPrint) {
        this.buildFingerPrint = buildFingerPrint;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public boolean isAlreadySent() {
        return alreadySent;
    }

    public void setAlreadySent(boolean alreadySent) {
        this.alreadySent = alreadySent;
    }
}
