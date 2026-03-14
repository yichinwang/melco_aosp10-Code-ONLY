/**
 * @file IVehicleCfgManager.java
 * @brief Contains interfaces for VehicleConfigManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.config;

import android.os.IBinder;

/**
 * @brief Interface implementation of VehicleCfgManager class.
 */
public interface IVehicleCfgManager {

    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param readerBinder : VehicleConfigServiceReader binder
     */
    void setVehicleConfigBinder(IBinder readerBinder);

    /**
     * @brief This interface is used to subscribe for the Config value received.
     * @param vehicleCfgServiceListener : Instance of IVehicleCfgServiceListener.
     */
    void subscribeCfgListener(IVehicleCfgServiceListener vehicleCfgServiceListener);
}
