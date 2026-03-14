/*
 * Copyright (C) 2019 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.car.developeroptions.development;


import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.SwitchPreference;

import com.android.car.developeroptions.core.PreferenceControllerMixin;
import com.android.settingslib.development.AbstractEnableAdbPreferenceController;

import android.text.TextUtils;

public class AdbPreferenceController extends AbstractEnableAdbPreferenceController implements
        PreferenceControllerMixin {

    private static final String TAG = "AdbPreferenceController";

    private final DevelopmentSettingsDashboardFragment mFragment;
    private final VendorUtils mVendorUtils;

    public AdbPreferenceController(Context context, DevelopmentSettingsDashboardFragment fragment) {
        super(context);
        mFragment = fragment;
        mVendorUtils = new VendorUtils(context);
    }

    public void onAdbDialogConfirmed() {
        writeAdbSetting(true);
    }

    public void onAdbDialogDismissed() {
        updateState(mPreference);
    }

    @Override
    public void showConfirmationDialog(@Nullable Preference preference) {
        EnableAdbWarningDialog.show(mFragment);
    }

    @Override
    public void dismissConfirmationDialog() {
        // intentional no-op
    }

    @Override
    public boolean isConfirmationDialogShowing() {
        // intentional no-op
        return false;
    }

    @Override
    protected void onDeveloperOptionsSwitchDisabled() {
        super.onDeveloperOptionsSwitchDisabled();
        writeAdbSetting(false);
        mPreference.setChecked(false);
    }

    @Override
    public boolean handlePreferenceTreeClick(Preference preference) {
        Log.i(TAG, "handlePreferenceTreeClick");
        if (TextUtils.equals(super.KEY_ENABLE_ADB, preference.getKey()) &&
                mVendorUtils.forbidAdbDebugging() ) {
            Log.i(TAG, "Forbidden to enable USB debugging.");
            ((SwitchPreference)preference).setChecked(false);
            super.writeAdbSetting(false);
            return true;
        } else {
            return super.handlePreferenceTreeClick(preference);
        }
    }
}
