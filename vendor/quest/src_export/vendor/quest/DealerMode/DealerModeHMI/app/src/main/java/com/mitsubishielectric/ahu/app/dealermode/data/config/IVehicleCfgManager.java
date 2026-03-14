/**
 * @file        IVehicleCfgManager.java
 * @brief       Contains interfaces for VehicleConfigManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data.config;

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
    void setVehicleConfigBinder(IBinder readerBinder);

    /**
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCString to store the config value.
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
     * @brief Method to get the vehicle configuration parameter.
     * @param key : Vehicle Config Proxy Constant Parameter
     * @param value : Instance of VCByte to store the config value.
     * @return int : Error status.
     */
    int getByte(String key, VCByte value);

}
