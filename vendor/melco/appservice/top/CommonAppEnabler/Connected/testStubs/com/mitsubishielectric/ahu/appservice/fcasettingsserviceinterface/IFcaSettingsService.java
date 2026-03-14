/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaSettingsService.aidl
package com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaISettingsManagerCallback;

public interface IFcaSettingsService {

    /**
     * Get the vehicle setting Drive Mode Transition Popups.
     *
     * @return true (on) or false (off)
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_SETTINGS_READ_LOW)
     */
    boolean getDriveModeTransitionPopups() throws RemoteException;

    /**
     * Register callback for settings changes.
     *
     * @param callback to register.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_SETTINGS_READ_LOW)
     */
    void registerSettingsManagerCallback(IFcaISettingsManagerCallback callBack) throws RemoteException;

    /**
     * Unregister callback for settings changes.
     *
     * @param callback to unregister.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_SETTINGS_READ_LOW)
     */
    void unregisterSettingsManagerCallback(IFcaISettingsManagerCallback callBack) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaSettingsService {

    }
}
