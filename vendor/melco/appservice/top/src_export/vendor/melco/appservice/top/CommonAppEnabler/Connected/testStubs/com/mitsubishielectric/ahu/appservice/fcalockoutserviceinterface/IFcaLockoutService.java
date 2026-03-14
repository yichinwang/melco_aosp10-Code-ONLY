/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaLockoutService.aidl
package com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutCallback;

public interface IFcaLockoutService {

    /**
     * Get cached value of lockout state (last polled or last callback value returned)
     *
     * @return true (locked out) or false ( not locked out)
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_LOCKOUT_READ_HIGH)
     */
    boolean getLockoutState() throws RemoteException;

    /**
     * Register callback
     *
     * @param callback to be notified of lockout changes.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_LOCKOUT_READ_HIGH)
     */
    void registerLockoutListener(IFcaLockoutCallback callBack) throws RemoteException;

    /**
     * Unregister callback
     *
     * @param listener to unregister.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_LOCKOUT_READ_HIGH)
     */
    void unregisterLockoutListener(IFcaLockoutCallback callBack) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaLockoutService {

    }
}
