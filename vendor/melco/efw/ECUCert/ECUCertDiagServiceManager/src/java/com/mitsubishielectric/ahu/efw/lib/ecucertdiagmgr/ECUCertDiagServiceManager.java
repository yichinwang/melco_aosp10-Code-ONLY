/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CSRType;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertType;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.IECUCertService;

/*
 * ECUCertDiagServiceManager is wrapper class of ECUCertService
 */
public final class ECUCertDiagServiceManager {

    private static IECUCertService mService;
    private static IBinder sIBinder = null;
    private static ECUCertDiagServiceManager sInstance = null;

    /*
     * Constructor of ECUCertDiagServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private ECUCertDiagServiceManager() {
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
     * This method is entry point to get instance of ECUCertDiagServiceManager
     *
     * @return ECUCertDiagServiceManager instance.
     */
    public static synchronized ECUCertDiagServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ECUCertDiagServiceManager();
        }
        return sInstance;
    }

    /*
     * This method set binder interface to ECUCertDiagServiceManager.
     *
     * @param iBinder This is binder interface to ECUCertDiagServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (sInstance != null && mService != null) {
            sInstance.updateBinder(iBinder);
        }
    }

    /*
     * Export certificate signing request (CSR)
     *
     * @param type - CSR type
     *
     * @return CSR
     */
    public byte[] exportCSR(CSRType type) throws RemoteException {
        return mService.exportCSR(type);
    }

    /*
     * Import certificate
     *
     * @return operation result
     */
    public DetailErrorCode importCertificate(byte[] cert) throws RemoteException {
        return mService.importCertificate(cert);
    }

    /*
     * Export certificate
     *
     * @return certificate
     */
    public byte[] exportCertificate() throws RemoteException {
        return mService.exportCertificate(CertType.DER);
    }
}
