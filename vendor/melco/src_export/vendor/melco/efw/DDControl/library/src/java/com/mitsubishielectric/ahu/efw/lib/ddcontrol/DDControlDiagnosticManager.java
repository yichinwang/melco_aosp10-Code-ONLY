/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ddcontrol;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * This class is a wrapper over a part of IDdContolService aidl interface. It provides API to
 * temporary disable/enable DDC restrictions, while not disabling DDC itself.
 */
public final class DDControlDiagnosticManager {
    private final IDdControlService mService;
    private static IBinder sIBinder = null;
    private static DDControlDiagnosticManager sInstance = null;

    private DDControlDiagnosticManager() {
        if (sIBinder != null) {
            mService = IDdControlService.Stub.asInterface(sIBinder);
            if (mService == null) {
                throw new IllegalStateException("Failed to find DdControlService");
            }
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    public static DDControlDiagnosticManager getInstance() {
        if (sInstance == null) {
            sInstance = new DDControlDiagnosticManager();
        }

        return sInstance;
    }

    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
    }
    /**
     * Temporary disable DDControl Restrictions for all types
     *
     * @throws RemoteException in case of service unavailiblity
     */
    public void disable() throws RemoteException {
        mService.disable();
    }
    /**
     * Enable DDControl Restrictions for all types after disable
     *
     * @throws RemoteException in case of service unavailiblity
     */
    public void enable() throws RemoteException {
        mService.enable();
    }
    /**
     * Get current DDControl mode
     *
     * @throws RemoteException in case of service unavailiblity
     */
    public boolean isDdControlEnabled() throws RemoteException {
        return mService.isDdControlEnabled();
    }
}
