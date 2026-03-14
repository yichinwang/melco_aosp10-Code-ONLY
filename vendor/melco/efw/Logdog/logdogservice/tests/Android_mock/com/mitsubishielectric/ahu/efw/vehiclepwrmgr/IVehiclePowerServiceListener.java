/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import android.os.IBinder;
import android.os.IInterface;

/**
 * VehiclePowerService callback listener for other application
 */
public interface IVehiclePowerServiceListener extends IInterface {

    public void onAppRestart();

    public void onAppStart();

    public void onAppResume();

    public void onAppStop();

    public class Stub implements IVehiclePowerServiceListener {

        @Override
        public IBinder asBinder() {
            return null;
        }

        public void onAppRestart() {
        }

        public void onAppStart() {
        }

        public void onAppResume() {
        }

        public void onAppStop() {
        }
    }
}
