/**
 * @file       IVehiclePwrManager.java
 * @brief      IVehiclePwrManager is the interface implementation of VehiclePwrManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

/**
 * @brief IVehiclePwrManager is the interface implementation of VehiclePwrManager.
 */
public interface IVehiclePwrManager {

    /**
     * @brief This interface is used to notify listeners that VehiclePwrManager Binder is received.
     * @param vehiclePwrBinderReceiver : Instance of IVehiclePwrBinderReceiver.
     */
    void registerVehiclePwrBinderListener(IVehiclePwrBinderReceiver vehiclePwrBinderReceiver);

    /**
     * @brief Method to set binder of VehiclePowerService.
     * @param binder : VehiclePowerService binder
     */
    void setVehiclePowerServiceBinder(IBinder binder);

    /**
     * @brief Methos to subscribe app for VehiclePowerServiceListener.
     * @param vehiclePowerServiceListener : Instance of IVehiclePowerServiceListener.
     */
    void subscribeService(IVehiclePowerServiceListener vehiclePowerServiceListener);

    /**
     * @brief Method to notify app process completion.
     */
    void stopProcessingComplete();

}
