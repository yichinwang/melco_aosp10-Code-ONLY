/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.lockoutlib;

import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutService;

import com.fca.uconnect.managers.ILockoutManager;

public final class LockoutManager implements ILockoutManager {

    public final static long TIME_INVALID = -1;

    private final String mVersion = "PersistFileManager v0.1";

    private final IFcaLockoutService mService;

    public LockoutManager(IFcaLockoutService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public boolean getLockoutState() {
        return false;
    }

    @Override
    public void registerLockoutListener(FcaLockoutCallback callBack) {

    }

    @Override
    public void unregisterLockoutListener(FcaLockoutCallback callBack) {

    }

}
