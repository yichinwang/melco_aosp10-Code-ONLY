/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.hmi;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.RegularUpdateHMINotifier;

public class UsbHmINotifier extends RegularUpdateHMINotifier {

    private boolean mIsZeroProgressShowed = false;

    public UsbHmINotifier(HMIAdapter hmiAdapter) {
        super(hmiAdapter, Const.CATEGORY_USB_UPDATE);
    }

    public void startUpdateProgress() {
        super.progressMessageToHMI(0, 0, 0);
    }

    @Override
    public void progressMessageToHMI(int progress, int phase, int attempt) {
        // Zero percent is sent once before update
        if (progress > 0) {
            super.progressMessageToHMI(progress, phase, attempt);
        } else {
            if (!mIsZeroProgressShowed) {
                mIsZeroProgressShowed = true;
                super.progressMessageToHMI(progress, phase, attempt);
            }
        }
    }

    @Override
    public void errorMessageToHMI(String message, int code) {
        Intent intent = new Intent(Const.ACTION_OTA_ERROR_MSG);
        intent.putExtra(Const.EXTRA_OTA_ERROR_INT, code);
        intent.putExtra(Const.EXTRA_OTA_ERROR_STRING, message);
        sendEventToHMI(intent);
    }
}
