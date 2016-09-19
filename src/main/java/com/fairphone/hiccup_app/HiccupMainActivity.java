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
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.ActionBarActivity;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import com.fairphone.hiccup.HiccupdService;

public class HiccupMainActivity extends ActionBarActivity implements CompoundButton.OnCheckedChangeListener, View.OnClickListener, TextWatcher {

    private BroadcastReceiver mReceiver;
    private Switch mEnableLoggingSwitch;
    private Button mUploadNowButton;
    private Button mFakecrashButton;
    private TextView mDevInfoTextField;
    private Switch mEnableCrashReportSwitch;
    private EditText mAuxEditText;
    private CrashReportDB crashReportDB;
    private Switch mEnableNotificationSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hiccup_main);
        crashReportDB = new CrashReportDB(this);

        mEnableLoggingSwitch = (Switch) findViewById(R.id.enableLoggingSwitch);
        mEnableLoggingSwitch.setOnCheckedChangeListener(this);

        mEnableCrashReportSwitch = (Switch) findViewById(R.id.sendCrashReportSwitch);
        mEnableCrashReportSwitch.setOnCheckedChangeListener(this);

        mEnableNotificationSwitch = (Switch) findViewById(R.id.enableNotificationsSwitch);
        mEnableNotificationSwitch.setOnCheckedChangeListener(this);

        mUploadNowButton = (Button) findViewById(R.id.uploadButton);
        mUploadNowButton.setOnClickListener(this);

        if (crashReportDB.getNumNotUploadedCrashReports() == 0) {
            mUploadNowButton.setEnabled(false);
        } else {
            mUploadNowButton.setEnabled(true);
        }

        mFakecrashButton = (Button) findViewById(R.id.fakecrashButton);
        mFakecrashButton.setOnClickListener(this);

        mDevInfoTextField = (TextView) findViewById(R.id.dev_info_textview);

        mAuxEditText = (EditText) findViewById(R.id.auxEditText);
        mAuxEditText.addTextChangedListener(this);

        updateAll();
    }

    private void updateAll() {
        devInfoTextFieldUpdate();
        enableCrashReportSwitchUpdate();
        enableLoggingSwitchUpdate();
        enableNotificationSwitchUpdate();
        auxEditTextUpdate();
    }

    private void auxEditTextUpdate() {
        mAuxEditText.setText(HiccupPreferences.getAuxData(this));
    }

    private void enableCrashReportSwitchUpdate() {
        boolean isEnabled = HiccupPreferences.isCrashReportingEnabled(this);
        mEnableCrashReportSwitch.setChecked(isEnabled);
    }

    private void devInfoTextFieldUpdate() {
        mDevInfoTextField.setText(Html.fromHtml("<b>UUID:</b>\t" + HiccupPreferences.getUUID(this) + "<br>" +
                "<b>Build-Fingerprint:</b>\t" + HiccupUtil.getBuildFingerPrint() + "<br>" +
                "<b>Crashreports:</b>\t" + crashReportDB.getNumNotUploadedCrashReports() + " (new),  " + crashReportDB.getNumUploadedCrashReports() + "(uploaded)"));
    }

    private void enableLoggingSwitchUpdate() {
        boolean isActive = HiccupUtil.isHiccupLogging();
        mEnableLoggingSwitch.setChecked(isActive);
    }

    private void enableNotificationSwitchUpdate() {
        boolean isActive = HiccupPreferences.isNotificationEnabled(this);
        mEnableNotificationSwitch.setChecked(isActive);
    }

    private void enableLoggingSwitchCheckedChanged(boolean isChecked) {
        HiccupdService hiccupd = HiccupdService.getInstance();
        HiccupPreferences.setLoggingEnabled(this, isChecked);
        if (isChecked)
            hiccupd.startLogging();
        else {
            hiccupd.stopLogging();
        }
    }

    private void enableNotificationSwitchChanged(boolean isChecked) {
        HiccupPreferences.setNotificationEnabled(this, isChecked);
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (buttonView == mEnableLoggingSwitch) {
            enableLoggingSwitchCheckedChanged(isChecked);
        } else if (buttonView == mEnableCrashReportSwitch) {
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
                new IntentFilter(CrashReportDB.db_changed_action)
        );
    }

    @Override
    protected void onStop() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mReceiver);
        super.onStop();
    }

}
