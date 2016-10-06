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

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.annotation.ArrayRes;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.ActionBarActivity;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import java.text.SimpleDateFormat;

public class HiccupActivity extends ActionBarActivity implements CompoundButton.OnCheckedChangeListener, View.OnClickListener, TextWatcher, AdapterView.OnItemSelectedListener {

    private BroadcastReceiver mReceiver;
    private Button mUploadNowButton;
    private Spinner mIncludeLogfilesSpinner;
    private Button mFakecrashButton;
    private TextView mDevInfoTextField;
    private Switch mEnableCrashReportSwitch;
    private EditText mAuxEditText;
    private HiccupReportDB hiccupReportDB;
    private Switch mEnableNotificationSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /* Everything below here we only want to do if Hiccupd is running */
        if (!HiccupUtil.isHiccupdRunning()) {
            setContentView(R.layout.activity_hiccup_main_not_supported);
            return;
        }

        setContentView(R.layout.activity_hiccup_main);
        hiccupReportDB = new HiccupReportDB(this);


        mEnableCrashReportSwitch = (Switch) findViewById(R.id.sendCrashReportSwitch);
        mEnableCrashReportSwitch.setOnCheckedChangeListener(this);

        mEnableNotificationSwitch = (Switch) findViewById(R.id.enableNotificationsSwitch);
        mEnableNotificationSwitch.setOnCheckedChangeListener(this);

        mUploadNowButton = (Button) findViewById(R.id.uploadButton);
        mUploadNowButton.setOnClickListener(this);

        mFakecrashButton = (Button) findViewById(R.id.fakecrashButton);
        mFakecrashButton.setOnClickListener(this);

        mDevInfoTextField = (TextView) findViewById(R.id.dev_info_textview);

        mAuxEditText = (EditText) findViewById(R.id.auxEditText);
        mAuxEditText.addTextChangedListener(this);

        int choices_res = R.array.include_logfile_choices_userdebug;

        if (!HiccupUtil.isUserDebugBuild()) {
            mUploadNowButton.setVisibility(View.GONE);
            mFakecrashButton.setVisibility(View.GONE);
            choices_res = R.array.include_logfile_choices;
        }

        createIncludeLogfilesSpinner(choices_res);
        updateAll();
    }

    private void createIncludeLogfilesSpinner(@ArrayRes int choices_res) {
        mIncludeLogfilesSpinner = (Spinner) findViewById(R.id.include_logfile_spinner);
        mIncludeLogfilesSpinner.setOnItemSelectedListener(this);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                choices_res, android.R.layout.simple_spinner_item);
        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // Apply the adapter to the spinner
        mIncludeLogfilesSpinner.setAdapter(adapter);
    }

    private void updateAll() {
        devInfoTextFieldUpdate();
        enableCrashReportSwitchUpdate();
        enableNotificationSwitchUpdate();
        auxEditTextUpdate();
        includeLogfilesSpinnerUpdate();
        if (hiccupReportDB.getNumNotUploadedCrashReports() == 0) {
            mUploadNowButton.setEnabled(false);
        } else {
            mUploadNowButton.setEnabled(true);
        }
    }


    private void auxEditTextUpdate() {
        mAuxEditText.setText(HiccupPreferences.getAuxData(this));
    }

    private void enableCrashReportSwitchUpdate() {
        boolean isEnabled = HiccupPreferences.isCrashReportingEnabled(this);
        mEnableCrashReportSwitch.setChecked(isEnabled);
    }

    private void devInfoTextFieldUpdate() {
        String boardDateString = new SimpleDateFormat("yyyy-MM-dd").format(HiccupUtil.getBoardDate());
        mDevInfoTextField.setText(Html.fromHtml("<b>UUID:</b>\t" + HiccupPreferences.getUUID(this) + "<br>" +
                        "<b>Board-Date:</b>\t" + boardDateString + "<br>" +
                "<b>Build-Fingerprint:</b>\t" + HiccupUtil.getBuildFingerPrint() + "<br>" +
                "<b>Crashreports:</b>\t" + hiccupReportDB.getNumNotUploadedCrashReports() + " (new),  " + hiccupReportDB.getNumUploadedCrashReports() + "(uploaded)"));
    }

    private void enableNotificationSwitchUpdate() {
        boolean isActive = HiccupPreferences.isNotificationEnabled(this);
        mEnableNotificationSwitch.setChecked(isActive);
    }

    private void enableNotificationSwitchChanged(boolean isChecked) {
        HiccupPreferences.setNotificationEnabled(this, isChecked);
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (buttonView == mEnableCrashReportSwitch) {
            enableCrashReportSwitchChanged(isChecked);
        } else if (buttonView == mEnableNotificationSwitch) {
            enableNotificationSwitchChanged(isChecked);
        }
    }

    private void enableCrashReportSwitchChanged(boolean isChecked) {
        HiccupPreferences.setCrashReportingEnabled(this, isChecked);
        enableCrashReportSwitchUpdate();
    }

    @Override
    public void onClick(View v) {
        if (v == mUploadNowButton) {
            onUploadButtonClick();
        } else if (v == mFakecrashButton) {
            onGetLogsButtonClick();
        }
    }

    private void onGetLogsButtonClick() {
        Intent pushIntent = new Intent(this, HiccupService.class);
        pushIntent.setAction(HiccupService.ACTION_GENERATE_FAKE_CRASHREPORT);
        startService(pushIntent);
    }

    private boolean onUploadButtonClick() {
        Intent pushIntent = new Intent(this, HiccupService.class);
        pushIntent.setAction(HiccupService.ACTION_CHECK_UPLOAD);
        this.startService(pushIntent);
        return true;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {

    }

    @Override
    public void afterTextChanged(Editable s) {
        HiccupPreferences.setAuxData(this, mAuxEditText.getText().toString());
    }

    protected void onStart() {
        super.onStart();
        mReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                updateAll();
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver((mReceiver),
                new IntentFilter(HiccupReportDB.db_changed_action)
        );
    }

    @Override
    protected void onStop() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mReceiver);
        super.onStop();
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        HiccupPreferences.IncludeLogfilesConfiguration newSetting = HiccupPreferences.IncludeLogfilesConfiguration.values()[position];
        HiccupPreferences.setIncludeLogfilesConfiguration(this, newSetting);
        HiccupUtil.enablePersistentLogcatIfNeeded(this, newSetting);
        includeLogfilesSpinnerUpdate();
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
    }

    private void includeLogfilesSpinnerUpdate() {
        HiccupPreferences.IncludeLogfilesConfiguration currentSetting = HiccupPreferences.getIncludeLogfilesConfiguration(this);
        mIncludeLogfilesSpinner.setSelection(currentSetting.ordinal());
    }
}
