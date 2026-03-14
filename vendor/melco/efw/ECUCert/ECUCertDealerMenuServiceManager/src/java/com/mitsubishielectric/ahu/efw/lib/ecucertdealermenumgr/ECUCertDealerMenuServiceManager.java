/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertdealermenumgr;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.ExportDetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.IECUCertService;
import java.io.IOException;

/*
 * ECUCertDealerMenuServiceManager is wrapper class of ECUCertService
 */
public final class ECUCertDealerMenuServiceManager {
    private static IECUCertService mService;
    private static IBinder sIBinder = null;
    private static ECUCertDealerMenuServiceManager sInstance = null;
    /*
     * Constructor of ECUCertDealerMenuServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized
     */
    private ECUCertDealerMenuServiceManager() {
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
     * This method is entry point to get instance of ECUCertDealerMenuServiceManager
     *
     * @return ECUCertDealerMenuServiceManager instance.
     */
    public static synchronized ECUCertDealerMenuServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ECUCertDealerMenuServiceManager();
        }
        return sInstance;
    }
    /*
     * This method sets binder interface to ECUCertDealerMenuServiceManager.
     *
     * @param iBinder binder interface to ECUCertDealerMenuServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (sInstance != null && mService != null) {
            sInstance.updateBinder(iBinder);
        }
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
    /*
     * Import "ecuLeafCrt.der" certificate from USB storage.
     * Certificate should be in DER format.
     *
     * @return operation result
     */
    public DetailErrorCode importCertificate() throws RemoteException {
        return mService.importCertificateFromUSB();
    }
    /*
     * Export "ecuLeafCrt.der" certificate to USB storage.
     * Exported certificate is in DER format.
     *
     * @return operation result
     */
    public ExportDetailErrorCode exportCertificate() throws RemoteException {
        return mService.exportCertificateToUSB();
    }
    /*
     * Start downloading of certificate from the remote server.
     *
     * @return operation result
     */
    public DetailErrorCode startDownloading() throws RemoteException {
        return mService.downloadCertificate();
    }
}
