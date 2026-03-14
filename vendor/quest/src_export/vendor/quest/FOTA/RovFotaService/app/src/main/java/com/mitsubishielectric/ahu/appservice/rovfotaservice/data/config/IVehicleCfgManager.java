/**
 * @file IVehicleCfgManager.java
 * @brief Contains interfaces for VehicleConfigManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;

/**
 * @brief Interface implementation of VehicleCfgManager class.
 */
public interface IVehicleCfgManager {
    /**
     * @param readerBinder : VehicleConfigServiceReader binder
     * @brief Method to set binder of VehicleConfigService.
     */
    void setVehicleConfigReaderBinder(IBinder readerBinder);

    /**
     * @param writerBinder : VehicleConfigServiceWriter binder
     * @brief Method to set binder of VehicleConfigService.
     */
    void setVehicleConfigWriterBinder(IBinder writerBinder);

    /**
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     * @brief Method to get the vehicle configuration parameter.
     */
    int getByte(String key, VCByte value);

    /**
     * @param key   : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCString to store the config value.
     * @return int : Error status.
     * @brief Method to get the vehicle configuration parameter.
     */
    int getString(String key, VCString value);
}
