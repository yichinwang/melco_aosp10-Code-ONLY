/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucerttestmgr;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.IECUCertService;
import java.io.IOException;

/*
 * ECUCertTestServiceManager is wrapper class of ECUCertService
 */
public final class ECUCertTestServiceManager {

    private static IECUCertService mService;
    private static IBinder sIBinder = null;
    private static ECUCertTestServiceManager sInstance = null;

    /*
     * Constructor of ECUCertTestServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private ECUCertTestServiceManager() {
        if (sIBinder != null) {
            updateBinder(sIBinder);
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    private void updateBinder(IBinder iBinder) {
        mService = IECUCertService.Stub.asInterface(iBinder);
        if (mService == null) {
            throw new IllegalStateException(
                    "Failed to create instance IECUCertService, service"
                            + " is NULL, setBinder() has to be called");
        }
    }

    /*
     * This method is entry point to get instance of ECUCertTestServiceManager
     *
     * @return ECUCertTestServiceManager instance.
     */
    public static synchronized ECUCertTestServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ECUCertTestServiceManager();
        }
        return sInstance;
    }

    /*
     * This method set binder interface to ECUCertTestServiceManager.
     *
     * @param iBinder This is binder interface to ECUCertTestServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (sInstance != null && mService != null) {
            sInstance.updateBinder(iBinder);
        }
    }

    /*
     * Remove key store file from persistent and data storage, and reset ECU installation state
     *
     * @return operation result
     */
    public boolean resetInstallState() throws RemoteException {
        return mService.resetInstallState();
    }

    /*
     * Remove key store file from persistent and data storage
     *
     * @return operation result
     */
    public boolean removeKeyStore() throws RemoteException {
        return mService.removeKeyStore();
    }

    /*
     * @param appId In this implementation it should be package name
     * @return operation status
     */
    public boolean removeAppKeyStore(String appId) throws RemoteException {
        return mService.removeAppKeyStore(appId);
    }

    /*
     * Get ECU certificate installation status
     *
     * @return ECU certificate installation status
     * 0 - ECU Cert chain never downloaded;
     * 1 - ECU Cert chain downloaded and installed successfully;
     * 3 - Private key is invalid;
     * 4 - Cert chain invalid;
     *
     * @throws IOException if Happened I/O error with ECU cert status file
     */
    public int getECUCertStatus() throws RemoteException, IOException {
        final int ioError = 5;
        int status = mService.getECUCertStatus();
        if (ioError == status) {
            throw new IOException("One of I/O operations with ECU cert status failed");
        }
        return status;
    }
}
