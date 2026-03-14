/**
 * @file IVehicleSettingsInfoListener.java
 * @brief IVehicleSettingsInfoListener loads information view for Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

/**
 * @brief IVehicleSettingsInfoListener loads information view for Settings.
 */
public interface IVehicleSettingsInfoListener {

    /**
     * @brief Interface to notify setting value
     * @param value : Setting Value
     */
    void notify(int value);
}
