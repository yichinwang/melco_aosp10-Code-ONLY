/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

import android.os.IBinder;
import android.os.RemoteException;

public final class UpdateStatusServiceManager {
    private IUpdateStatusService mService = null;
    private static IBinder sIBinder = null;
    private static UpdateStatusServiceManager sInstance = null;

    private UpdateStatusServiceManager() {
        if (sIBinder != null) {
            updateBinder();
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    private void updateBinder() {
        mService = IUpdateStatusService.Stub.asInterface(sIBinder);

        if (mService == null) {
            throw new IllegalStateException("Failed to find UpdateStatusService");
        }
    }

    public static UpdateStatusServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new UpdateStatusServiceManager();
        }

        return sInstance;
    }

    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
    }

    /*
     * @RemoteException could be thrown in the case of the service unavailiblity
     */
    public void subscribeListener(IUpdateStatusListener listener) throws RemoteException {
        mService.subscribeListener(listener);
    }

    /*
     * @RemoteException could be thrown in the case of the service unavailiblity
     */
    public void requestResult() throws RemoteException {
        mService.requestResult();
    }

}
