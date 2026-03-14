/**
 * @file  IVehicleCfgManager.java
 * @brief Contains interfaces for VehicleConfigManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Mounika
 */

package com.mitsubishielectric.ahu.app.engmode.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;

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

    /**
     * @brief Method to set the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     */
    void setByte(String key, byte value);

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    int getString(String key, VCString value);

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of byte to store the config value.
     * @return int : Error status.
     */
    int getByteArray(String key, byte[] value);

    /**
     * @brief Method to set the vehicle Proxy parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of byte[] to set the config value.
     */
    void setByteArray(String key, byte[] value);

}
