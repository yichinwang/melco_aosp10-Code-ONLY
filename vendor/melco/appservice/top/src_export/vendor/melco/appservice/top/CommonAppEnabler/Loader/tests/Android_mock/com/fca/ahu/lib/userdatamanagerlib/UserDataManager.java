/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.userdatamanagerlib;

import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFcaUserDataService;

import com.fca.uconnect.managers.IUserDataManager;

import java.util.HashMap;

public final class UserDataManager implements IUserDataManager {

    private final String mVersion = "3.1";

    private final IFcaUserDataService mService;

    public UserDataManager(IFcaUserDataService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    public boolean getProjectionStatus() {
        return true;
    }

    public HashMap<String,Float> getUSBPowerLoadStatus() {
        return null;
    }

    public HashMap<String,USBPortUsage> getUSBPortUsage() {
        return null;
    }

    public HashMap<String, BTProfile> getConnectedDevices() {
        return null;
    }

    public HashMap<String, PhoneCallStatus> getDevicePhoneCallStatus() {
        return null;
    }

    public boolean registerUserDataCallback(FCAIUserDataCallback callback) {
        return true;
    }

    public boolean unregisterUserDataCallback(FCAIUserDataCallback callback) {
        return true;
    }
}
