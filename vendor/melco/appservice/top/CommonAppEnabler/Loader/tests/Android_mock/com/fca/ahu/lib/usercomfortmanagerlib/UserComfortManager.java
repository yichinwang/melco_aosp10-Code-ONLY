/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.usercomfortmanagerlib;

import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFcaUserComfortService;

import com.fca.uconnect.managers.IUserComfortManager;

public final class UserComfortManager implements IUserComfortManager {

    private final String mVersion = "3.1";

    private final IFcaUserComfortService mService;

    public UserComfortManager(IFcaUserComfortService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public LumbarInOutStatus getLumbarInOutRequestStatus(boolean isDriver) {
        return null;
    }

    @Override
    public LumbarUpDownStatus getLumbarUpDownRequestStatus(boolean isDriver) {
        return null;
    }

    @Override
    public BolsterBackStatus getBolsterBackRequestStatus(boolean isDriver) {
        return null;
    }

    @Override
    public BolsterThighStatus getBolsterThighRequestStatus(boolean isDriver) {
        return null;
    }

    @Override
    public CurrentMassageStatus getMassageStatus(boolean isDriver, MassageControl massageControl) {
        return null;
    }

    @Override
    public boolean registerUserComfortCallback(FCAIUserComfortCallback callback) {
        return true;
    }

    @Override
    public boolean unregisterUserComfortCallback(FCAIUserComfortCallback callback) {
        return true;
    }
}
