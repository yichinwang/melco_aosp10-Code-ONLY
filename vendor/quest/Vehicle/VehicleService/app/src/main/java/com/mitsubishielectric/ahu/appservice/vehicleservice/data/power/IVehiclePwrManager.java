/**
 * @file       IVehiclePwrManager.java
 * @brief      IVehiclePwrManager is the interface implementation of VehiclePwrManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.power;

import android.os.IBinder;

/**
 * @brief IVehiclePwrManager is the interface implementation of VehiclePwrManager.
 */
public interface IVehiclePwrManager {

    /**
     * @brief Method to set binder of VehiclePowerService.
     * @param binder : VehiclePowerService binder
     */
    void setVehiclePowerServiceBinder(IBinder binder);

    /**
     * @brief Method to notify app process completion.
     */
    void stopProcessingComplete();

    /**
     * @brief Interface to subscribe for the notification related to VehiclePwrManager.
     * @param vehiclePwrServiceNotifier : Instance of IVehiclePwrServiceListener.
     */
    void subscribeVehiclePwrManager(IVehiclePwrServiceListener vehiclePwrServiceNotifier);

    /**
     * @brief Interface to know app stop is received
     * @return boolean : App stop reception status
     */
    boolean onAppStopReceived();

}
