/**
 * @file       IVehicleSettingsModelNotify.java
 * @brief      IVehicleSettingsModelNotify class provides notify interface definitions of
 *             VehicleSettingsModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

/**
 * @brief IVehicleSettingsModelNotify class provides notify interface definitions of
 *        VehicleSettingsModel class.
 */
public interface IVehicleSettingsModelNotify {

    /**
     * @brief Interface to notify when view is changed.
     * @param id : View ID.
     */
    void onViewChanged(int id);

    /**
     * @brief Interface to notify presenter the Vsm Service is Connected.
     */
    void onSystemSettingServiceConnected();

}
