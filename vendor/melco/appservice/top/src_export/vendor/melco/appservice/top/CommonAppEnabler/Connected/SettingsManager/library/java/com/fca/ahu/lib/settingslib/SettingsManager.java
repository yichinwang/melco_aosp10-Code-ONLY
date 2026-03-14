/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.settingslib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaSettingsService;
import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaISettingsManagerCallback;

import com.fca.uconnect.managers.ISettingsManager;
import com.fca.uconnect.PropertyNotSupported;

public final class SettingsManager implements ISettingsManager {

    private final IFcaSettingsService mService;

    private final IFcaISettingsManagerCallback mIFcaISettingsManagerCallback =
            new IFcaISettingsManagerCallback.Stub() {

        @Override
        public void onDriveModeTransitionPopupsChange(boolean value) {}
    };

    public SettingsManager(IFcaSettingsService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean getDriveModeTransitionPopups() throws PropertyNotSupported  {
        try {
            boolean result = mService.getDriveModeTransitionPopups();
        } catch (RemoteException e) {
        }
        throw new PropertyNotSupported();
    }

    @Override
    public void registerSettingsManagerCallback(FcaISettingsManagerCallback callBack) throws PropertyNotSupported {
        try {
            mService.registerSettingsManagerCallback(mIFcaISettingsManagerCallback);
        } catch (RemoteException e) {
        }
        throw new PropertyNotSupported();
    }

    @Override
    public void unregisterSettingsManagerCallback(FcaISettingsManagerCallback callBack)
            throws PropertyNotSupported {
        try {
            mService.unregisterSettingsManagerCallback(mIFcaISettingsManagerCallback);
        } catch (RemoteException e) {
        }
        throw new PropertyNotSupported();
    }
}
