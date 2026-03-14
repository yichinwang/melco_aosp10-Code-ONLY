/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.onlineservicemgr;

import android.os.IBinder;
import android.os.RemoteException;

/*
 * ECUOnlineServiceManager is wrapper class of ECUCertService
 */
public final class ECUOnlineServiceManager {
    private static IECUOnlineService mService;
    private static IBinder sIBinder = null;
    private static ECUOnlineServiceManager sInstance = null;
    /*
     * Constructor of ECUOnlineServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private ECUOnlineServiceManager() {
        if (sIBinder != null) {
            updateBinder(sIBinder);
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    private static void updateBinder(IBinder iBinder) {
        mService = IECUOnlineService.Stub.asInterface(iBinder);
        if (mService == null) {
            throw new IllegalStateException(
                    "Failed to create instance IECUOnlineService, "
                            + "service is NULL, setBinder() has to be called");
        }
    }

    /*
     * This method is entry point to get instance of ECUOnlineServiceManager
     *
     * @return ECUOnlineServiceManager instance.
     */
    public static synchronized ECUOnlineServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ECUOnlineServiceManager();
        }
        return sInstance;
    }

    /*
     * This method set binder interface to ECUOnlineServiceManager.
     *
     * @param iBinder This is binder interface to ECUOnlineServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (sInstance != null && mService != null) {
            sInstance.updateBinder(iBinder);
        }
    }
    /*
     * Download certificate from the remote server.
     *
     * @return certificate or empty byte in error case
     */
    public byte[] downloadCertificate() throws RemoteException {
        return mService.downloadCertificate();
    }
    /*
     * Send report to remote server.
     *
     * @return operation result
     */
    public boolean sendReport(int errorId) throws RemoteException {
        return mService.sendReport(errorId);
    }
}
