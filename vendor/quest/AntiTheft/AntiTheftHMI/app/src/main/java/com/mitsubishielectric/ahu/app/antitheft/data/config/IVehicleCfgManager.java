/**
 * @file      IVehicleCfgManager.java
 * @brief     Contains interfaces for VehicleConfigManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Shilpy
 */

package com.mitsubishielectric.ahu.app.antitheft.data.config;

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
    void setVehicleConfigReaderBinder(IBinder readerBinder);

    /**
     * @brief Method to set binder of VehicleConfigService.
     * @param writerBinder : VehicleConfigServiceWriter binder
     */
    void setVehicleConfigWriterBinder(IBinder writerBinder);

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    int getByte(String key, VCByte value);

}
