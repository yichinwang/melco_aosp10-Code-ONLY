/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.common.Const;

public class SilentUpdateHMINotifier implements IHMINotifier {

    private HMIAdapter mHMIAdapter;

    public SilentUpdateHMINotifier(HMIAdapter hmiAdapter) {
        mHMIAdapter = hmiAdapter;
    }

    @Override
    public void errorMessageToHMI(String message, int code) {}

    @Override
    public void progressMessageToHMI(int progress, int phase, int attempt) {}

    @Override
    public void sendEventToHMI(Intent intent) {}

    @Override
    public void updateCompleteToHMI(String text) {}

    @Override
    public void updateRebootToHMI() {}

    @Override
    public void updateRequestToHMI() {
        Intent intent = new Intent();
        intent.setAction(Const.ACTION_OTA_UPDATE_REQUEST);
        if (mHMIAdapter != null) {
            intent.addCategory(Const.CATEGORY_WIFI_UPDATE);
            mHMIAdapter.sendEventToHMI(intent);
        }
    }

    @Override
    public void setInstallationTime(int time) {}

    @Override
    public void rollBackProgressToHMI(int progress, int code) {}
}
