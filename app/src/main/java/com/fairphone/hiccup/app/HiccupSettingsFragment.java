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
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import java.text.SimpleDateFormat;

public class HiccupSettingsFragment extends PreferenceFragmentCompat implements SharedPreferences.OnSharedPreferenceChangeListener {

    private BroadcastReceiver mReceiver;

    private Preference mUuidPreference;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.settings, rootKey);
        initViews();
        updateView();
        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
        if(HiccupUtil.isForceEnabledHiccup()) {
            disablePreference(R.string.PREF_KEY_CRASH_REPORTING_ENABLED, R.string.pref_force_enable_reporting_note);
            disablePreference(R.string.PREF_KEY_LOGGING_OPTIONS, R.string.pref_force_include_log_files_note);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        registerBroadcastReceiver();
    }

    @Override
    public void onStop() {
        super.onStop();
        unregisterBroadcastReceiver();
    }


    @Override
    public void onResume() {
        super.onResume();
        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onPause() {
        super.onPause();
        getPreferenceScreen().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
    }

    private void registerBroadcastReceiver() {
        mReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                updateView();
            }
        };
        LocalBroadcastManager
                .getInstance(requireContext())
                .registerReceiver((mReceiver), new IntentFilter(HiccupReportDB.db_changed_action));
    }

    private void unregisterBroadcastReceiver() {
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mReceiver);
    }

    private void initViews() {
        mUuidPreference = findPreference(getString(R.string.PREF_KEY_UUID));
        mUuidPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() {
            @Override
            public boolean onPreferenceClick(Preference preference) {
                HiccupUtil.copyUuidToClipboard(requireContext());
                return true;
            }
        });
    }

    private void updateView() {
        HiccupReportDB hiccupReportDB = new HiccupReportDB(requireContext());

        updateUuidPreference();
        String boardDateString = new SimpleDateFormat("yyyy-MM-dd").format(HiccupUtil.getBoardDate());
        String lastSyncDateString = new SimpleDateFormat("yyyy-MM-dd").format(HiccupSettings.getLastSyncDate(requireContext()));

        if (lastSyncDateString.startsWith("19")) {
            lastSyncDateString = "Never";
        }

        Preference boardDatePreference = findPreference(getString(R.string.PREF_BOARD_DATE));
        boardDatePreference.setSummary(boardDateString);

        Preference statisticsPreference = findPreference(getString(R.string.PREF_STATISTICS));
        int notUploadedCrashReports = hiccupReportDB.getNumNotUploadedCrashReports();
        int total = notUploadedCrashReports + hiccupReportDB.getNumUploadedCrashReports();
        statisticsPreference.setSummary("" +
                total + " crashreports generated\n" +
                notUploadedCrashReports + " crashreports not yet uploaded\n" +
                "Last sync: " + lastSyncDateString);

        Preference logFilePreference = findPreference(getString(R.string.PREF_KEY_LOGGING_OPTIONS));
        String logfileChoice = getResources().getStringArray(R.array.include_logfile_choices)[HiccupSettings.getIncludeLogFilesConfiguration(requireContext()).ordinal()];

        logFilePreference.setSummary(getString(R.string.pref_desc_include_log_files) +"\n" +
                "Current setting: " + logfileChoice);
    }

    private void updateUuidPreference() {
        String uuid = HiccupUtil.getUuid(requireContext());
        String summary = TextUtils.isEmpty(uuid) ? getString(R.string.no_UUID_assigned_yet) : uuid;
        mUuidPreference.setSummary(summary);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        updateView();
    }

    private void disablePreference(int preferenceKey, int newSummaryKey) {
        Preference preference = findPreference(getString(preferenceKey));
        preference.setEnabled(false);
        preference.setSummary(Html.fromHtml(getString(newSummaryKey)));
    }
}
