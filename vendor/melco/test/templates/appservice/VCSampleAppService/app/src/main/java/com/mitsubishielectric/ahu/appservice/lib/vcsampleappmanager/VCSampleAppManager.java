/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.vcsampleappmanager;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vcsampleappservice.IVCSampleAppService;


public class VCSampleAppManager {

    private static final String TAG = "VCSampleAppManager";
    private static VCSampleAppManager sInstance;
    private static IVCSampleAppService sService;

    /**
     * This function returns an instance of VCSampleAppManager class.
     * @return Instance of VCSampleAppManager class.
     */
    public static synchronized VCSampleAppManager getInstance() {
        if (sInstance == null) {
            sInstance = new VCSampleAppManager();
        }

        return sInstance;
    }

    /**
     * This function sets IBinder of SampleAppService as interface.
     * @param iBinder IBinder of SampleAppService.
     */
    public static void setBinder(IBinder iBinder) {
        if (iBinder == null) {
            throw new NullPointerException("binder is null.");
        }

        sService = IVCSampleAppService.Stub.asInterface(iBinder);
    }

    /**
     * This function reads a vehicle config value .
     * @param configName string key for reading config value.
     * @param type type of config value (INT/BYTE/ARRAY/STRING).
     * @param configValue Bundle object in which value returns.
     * @return int result. 0/-1 on success/error
     * @throws RemoteException
     */
    public int getVehicleConfig(String configName, int type, Bundle configValue) throws RemoteException {
        if (sService == null) {
            throw new RemoteException("sService is null.");
        }
        return  sService.getVehicleConfig(configName, type, configValue);
    }
}
