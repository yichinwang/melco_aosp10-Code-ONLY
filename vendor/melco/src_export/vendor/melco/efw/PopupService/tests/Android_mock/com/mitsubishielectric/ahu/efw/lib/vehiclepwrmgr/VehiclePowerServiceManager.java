/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import android.os.IBinder;
import android.os.RemoteException;

public class VehiclePowerServiceManager {

    public static VehiclePowerServiceManager TEST_getInstance_ret = null;
    public static IVehiclePowerServiceListener TEST_subscribeFWService_vehiclePowerSrvListener= null;

    public static VehiclePowerServiceManager getInstance() {
        return TEST_getInstance_ret;
    }

    public static void setBinder(IBinder a) {

    }

    public void startComplete(String a) throws RemoteException {

    }

    public void restartCompleteEfw(String a) throws RemoteException {

    }

    public void stopCompleteEfw(String a) throws RemoteException {

    }

    public void resumeCompleteEfw(String a) throws RemoteException {

    }

    public void subscribeFWService(IVehiclePowerServiceListener a, String b) {
        TEST_subscribeFWService_vehiclePowerSrvListener = a;
    }
}