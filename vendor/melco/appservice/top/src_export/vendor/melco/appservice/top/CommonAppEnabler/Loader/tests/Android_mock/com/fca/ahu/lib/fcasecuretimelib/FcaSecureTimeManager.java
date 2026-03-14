/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcasecuretimelib;

import com.mitsubishielectric.ahu.appservice.fcasecuretimeserviceinterface.IFcaSecureTimeService;

import com.fca.uconnect.managers.IFcaSecureTimeManager;

public final class FcaSecureTimeManager implements IFcaSecureTimeManager {

    public final static long TIME_INVALID = -1;

    private final String mVersion = "FcaSecureTimeManager v0.1";

    private final IFcaSecureTimeService mService;

    public FcaSecureTimeManager(IFcaSecureTimeService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public long getTimeMilli() {
        return 1;
    }
}
