/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertonlinemgr;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.IECUCertService;

/*
 * ECUCertOnlineServiceManager is wrapper class of ECUCertService
 */
public final class ECUCertOnlineServiceManager {

    private static IECUCertService mService;
    private static IBinder sIBinder = null;
    private static ECUCertOnlineServiceManager sInstance = null;

    /*
     * Constructor of ECUCertOnlineServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private ECUCertOnlineServiceManager() {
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
     * This method is entry point to get instance of ECUCertAliasServiceManager
     *
     * @return ECUCertAliasServiceManager instance.
     */
    public static synchronized ECUCertOnlineServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ECUCertOnlineServiceManager();
        }
        return sInstance;
    }

    /*
     * This method set binder interface to ECUCertAliasServiceManager.
     *
     * @param iBinder This is binder interface to ECUCertAliasServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (sInstance != null && mService != null) {
            sInstance.updateBinder(iBinder);
        }
    }

    /*
     * Import certificate chain
     *
     * @return operation result
     */
    public DetailErrorCode importCertChain(CertificateChain certChain) throws RemoteException {
        DetailErrorCode errorCode = mService.importCertChain(certChain);
        return errorCode;
    }

    /*
     * Get ECU identity number
     *
     * @return ECU identity number
     */
    public String getECUIdentityNumber() throws RemoteException {
        return mService.getECUIdentityNumber();
    }

    /*
     * Get ECU certificate chain installation status
     *
     * @return ECU certificate chain installation status
     */
    public CertChainInstallStatus getInstallationStatus() throws RemoteException {
        return mService.getInstallationStatus();
    }

    /*
     * Counter of the overall attempts spent to download certificate is overloaded
     *
     * @return Operation result
     */
    public boolean raiseDTC() throws RemoteException {
        return mService.raiseDTC();
    }
}
