/**
 * @file       IVehicleCfgServiceListener.java
 * @brief      IVehicleCfgServiceListener notifies the values received from VehicleConfigService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config;

/**
 * @brief IVehicleCfgServiceListener notifies the values received from VehicleConfigService.
 */
public interface IVehicleCfgServiceListener {

    /**
     * @brief Interface to notify the received config value.
     * @param configConstant : Config constant.
     * @param value : Config value.
     */
    void onConfigValueReceived(String configConstant, int value);

    /**
     * @brief Interface to notify the received config value.
     * @param configConstant : Config constant.
     * @param value : Config value.
     */
    void onConfigValueReceived(int configConstant, int value);

    /**
     * @brief Interface to notify the received config value.
     * @param configConstant : Config constant.
     * @param value : Config value.
     */
    void onConfigValueReceived(String configConstant, String value);

}
