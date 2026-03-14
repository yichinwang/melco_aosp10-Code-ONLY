/**
 * @file        VehiclePowerServiceListener.java.java
 * Class used to manage all VPS related implementation.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;


/**
 * Implementation for VehiclePowerServiceListener.java class.
 */
public class VehiclePowerServiceListener extends IVehiclePowerServiceListener.Stub {

    /**
     * Variable store the instance of IVehiclePowerServiceListener.
     */
    private VehiclePowerManager.IVehiclePowerServiceListener mVehiclePowerListener;

    /**
     * Application start
     */
    @Override
    public void onAppStart() {
        mVehiclePowerListener.onAppStart();
    }

    /**
     * Application restart
     */
    @Override
    public void onAppRestart() {
        mVehiclePowerListener.onAppRestart();
    }

    /**
     * Application stop
     */
    @Override
    public void onAppStop() {
        mVehiclePowerListener.onAppStop();
    }

    /**
     * Application resume
     */
    @Override
    public void onAppResume() {
        mVehiclePowerListener.onAppResume();
    }

    /**
     * Method to register vps events callback.
     * @param listener : vps event callback.
     */
    public void registerVpsCallbackListener(VehiclePowerManager.IVehiclePowerServiceListener listener) {
        mVehiclePowerListener = listener;
    }
}
