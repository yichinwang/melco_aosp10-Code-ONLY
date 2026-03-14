/**
 * @file       IVehiclePwrManager.java
 * @brief      IVehiclePwrManager is the interface implementation of VehiclePwrManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power;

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
     * @brief Interface to subscribe for the notification related to VehiclePwrManager.
     * @param vehiclePwrServiceNotifier : Instance of IVehiclePwrServiceListener.
     */
    void subscribeVehiclePwrManager(IVehiclePwrServiceListener vehiclePwrServiceNotifier);

}
