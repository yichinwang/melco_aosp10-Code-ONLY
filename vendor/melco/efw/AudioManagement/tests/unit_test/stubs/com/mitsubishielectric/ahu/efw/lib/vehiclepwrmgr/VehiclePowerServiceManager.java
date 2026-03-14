/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import android.os.IBinder;
import android.os.RemoteException;

public class VehiclePowerServiceManager {
    public static void setBinder(IBinder cpuComService) {

    }

    public static VehiclePowerServiceManager getInstance() {
        return new VehiclePowerServiceManager();
    }

    public void subscribeFWService(
            com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener listener, String className)
            throws android.os.RemoteException {

    }

    public void stopCompleteEfw(String canonicalName) throws android.os.RemoteException {
    }

    public void startComplete(String canonicalName) throws android.os.RemoteException {
    }

    public void restartCompleteEfw(String className) throws RemoteException {
    }

    public void resumeCompleteEfw(String className) throws RemoteException {
    }
}
