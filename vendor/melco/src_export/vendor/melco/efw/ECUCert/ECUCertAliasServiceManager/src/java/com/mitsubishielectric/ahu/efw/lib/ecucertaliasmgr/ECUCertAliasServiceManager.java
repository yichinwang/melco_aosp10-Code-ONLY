/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.IECUCertService;

/*
 * ECUCertAliasServiceManager is wrapper class of ECUCertService
 */
public final class ECUCertAliasServiceManager {

    private static IECUCertService mService;
    private static IBinder sIBinder = null;
    private static ECUCertAliasServiceManager sInstance = null;

    /*
     * Constructor of ECUCertAliasServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private ECUCertAliasServiceManager() {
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
    public static synchronized ECUCertAliasServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new ECUCertAliasServiceManager();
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
     * @param appId In this implementation it should be package name
     * @return Keystore alias to be used for crypto operations
     */
    public String getKeyAlias(String appId) throws RemoteException {
        return mService.getKeyAlias(appId);
    }
}
