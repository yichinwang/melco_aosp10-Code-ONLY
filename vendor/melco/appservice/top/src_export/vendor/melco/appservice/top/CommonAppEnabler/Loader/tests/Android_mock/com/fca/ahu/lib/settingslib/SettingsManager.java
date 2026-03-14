/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.settingslib;

import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaSettingsService;

import android.content.Context;
import com.fca.uconnect.managers.ISettingsManager;
import java.util.ArrayList;
import java.util.Arrays;

public final class SettingsManager implements ISettingsManager {

    private final String mVersion = "SettingsManager v2.3";

    private final IFcaSettingsService mService;

    public SettingsManager(IFcaSettingsService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public boolean getDriveModeTransitionPopups() {
        return true;
    }

    @Override
    public void registerSettingsManagerCallback(FcaISettingsManagerCallback callBack) {
    }

    @Override
    public void unregisterSettingsManagerCallback(FcaISettingsManagerCallback callBack) {
    }
}
