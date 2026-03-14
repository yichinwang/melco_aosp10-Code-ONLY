/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.keyinstalldiagservicemanager;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.IKeyMasterWrapperService;

/*
 *  KeyInstallDiagManager class provide status of installed keys
 */
public final class KeyInstallDiagServiceManager {
    private static IKeyMasterWrapperService mService;
    private static IBinder sIBinder = null;
    private static KeyInstallDiagServiceManager sInstance = null;

    /*
     * Constructor of KeyInstallDiagManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private KeyInstallDiagServiceManager() {
        if (sIBinder != null) {
            updateBinder(sIBinder);
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    private void updateBinder(IBinder iBinder) {
        mService = IKeyMasterWrapperService.Stub.asInterface(iBinder);
        if (mService == null) {
            throw new IllegalStateException(
                    "Failed to create instance of IKeyMasterWrapperService, service"
                            + " is NULL, setBinder() has to be called");
        }
    }

    /*
     * This method is entry point to get instance of KeyInstallDiagManager
     *
     * @return KeyMasterWrapperServiceManager instance.
     */
    public static synchronized KeyInstallDiagServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new KeyInstallDiagServiceManager();
        }
        return sInstance;
    }
    /*
     * This method set binder interface to KeyInstallDiagManager.
     *
     * @param iBinder This is binder interface to KeyInstallDiagManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (sInstance != null && mService != null) {
            sInstance.updateBinder(iBinder);
        }
    }

    /*
     * Get installed keys status
     *
     * byte[0] - reserved
     * byte[1] - reserved
     * byte[2] - reserved
     * byte[3] - reserved
     * byte[4] - reserved
     * byte[5] - reserved
     * byte[6] - reserved
     * byte[7] - error code
     *
     * @return installed keys status
     */
    public long getInstalledKeysStatus() throws RemoteException {
        return mService.getInstalledKeysStatus();
    }
}
