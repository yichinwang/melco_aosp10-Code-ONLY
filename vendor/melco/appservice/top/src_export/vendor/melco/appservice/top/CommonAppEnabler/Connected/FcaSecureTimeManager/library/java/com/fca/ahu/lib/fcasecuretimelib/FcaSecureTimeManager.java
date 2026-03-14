/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcasecuretimelib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcasecuretimeserviceinterface.IFcaSecureTimeService;

import com.fca.uconnect.managers.IFcaSecureTimeManager;

public final class FcaSecureTimeManager implements IFcaSecureTimeManager {

    public final static long TIME_INVALID = 0;

    private final IFcaSecureTimeService mService;

    public FcaSecureTimeManager(IFcaSecureTimeService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public long getTimeMilli() {
        try {
            return mService.getTimeMilli();
        } catch (RemoteException e) {
            return TIME_INVALID;
        }
    }
}
