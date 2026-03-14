/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.powermodemanagerlib;

import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFcaPowerModeService;

import com.fca.uconnect.managers.IPowerModeManager;

public final class PowerModeManager implements IPowerModeManager {

    public final static long TIME_INVALID = -1;

    private final String mVersion = "PowerModeManager v0.1";

    private final IFcaPowerModeService mService;

    public PowerModeManager(IFcaPowerModeService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public boolean setPopupState(int popupTypeID, int popupState) { return false; }
    
    @Override
    public boolean registerPowerStateChange(FCAPowerStateCallback callBack) { return false; }

    @Override
    public boolean unregisterPowerStateChange(FCAPowerStateCallback callBack) { return false; }

}
