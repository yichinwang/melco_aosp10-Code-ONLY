/**
 * @file IVehicleCfgManager.java
 * @brief Contains interfaces for VehicleConfigManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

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
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    int getByte(String key, VCByte value);

    /**
     * @brief This interface is used to subscribe for the Config value received.
     * @param vehicleCfgServiceListener : Instance of IVehicleCfgServiceListener.
     */
    void subscribeCfgListener(IVehicleCfgServiceListener vehicleCfgServiceListener);
}
