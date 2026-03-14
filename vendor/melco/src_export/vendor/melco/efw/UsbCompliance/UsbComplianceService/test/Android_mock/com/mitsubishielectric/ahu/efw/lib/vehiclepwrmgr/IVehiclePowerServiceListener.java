/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import android.os.IInterface;
import android.os.IBinder;

/**
 * VehiclePowerService callback listener for other application
 */
public interface IVehiclePowerServiceListener extends IInterface {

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

    public void onAppRestart();

    public void onAppStart();

    public void onAppResume();

    public void onAppStop();
}
