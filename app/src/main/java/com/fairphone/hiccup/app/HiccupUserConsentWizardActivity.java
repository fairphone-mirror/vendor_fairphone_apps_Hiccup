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

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.setupwizardlib.util.WizardManagerHelper;
import com.android.setupwizardlib.util.ResultCodes;

public class HiccupUserConsentWizardActivity extends AppCompatActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    static final int REQUEST_CODE = 1;

    private Button mButtonNext;

    private CheckBox mIWantToHelpCheckBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final boolean isOwner = HiccupUtil.isOwner(this);

        if (!isOwner) {
            navigateNext(ResultCodes.RESULT_SKIP);
        }

        setContentView(R.layout.consent_wizard);
        mButtonNext = (Button) findViewById(R.id.button_next);
        mButtonNext.setOnClickListener(this);

        mIWantToHelpCheckBox = (CheckBox) findViewById(R.id.iWantToHelpcheckBox);
        mIWantToHelpCheckBox.setOnCheckedChangeListener(this);

        TextView textViewMain = (TextView) findViewById(R.id.instructions);
        textViewMain.setText(Html.fromHtml(getString(R.string.wizard_consent_question)));

        if (HiccupUtil.isForceEnabledHiccup()) {
            mIWantToHelpCheckBox.setEnabled(false);
            TextView textViewInstructionsNote = (TextView) findViewById(R.id.instructions_note);
            textViewInstructionsNote.setText(getString(R.string.pref_force_enable_reporting_note));
        }
    }

    @Override
    protected void onDestroy() {
        HiccupSettings.setCrashReportingEnabled(this, mIWantToHelpCheckBox.isChecked());
        super.onDestroy();
    }

    @Override
    public void onClick(View v) {
        if (v==mButtonNext) {
            navigateNext(RESULT_OK);
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (buttonView == mIWantToHelpCheckBox) {
            HiccupSettings.setCrashReportingEnabled(this, isChecked);
        }
    }

    private void navigateNext(int resultCode) {
        /* Go to next step if setup wizard is not complete yet. Completed setup
         * indicates that this activity was not started as a step of setup wizard.
         */
        if (!WizardManagerHelper.isUserSetupComplete(this)) {
            Intent nextIntent = WizardManagerHelper.getNextIntent(getIntent(), resultCode);
            startActivityForResult(nextIntent, REQUEST_CODE);
        }
        finish();
    }
}
