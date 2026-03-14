/**
 * @file       IVehicleSettingsModel.java
 * @brief      IVehicleSettingsModel class provides notify interface definitions of
 *             VehicleSettingsModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.content.Context;

/**
 * @brief IVehicleSettingsModel class provides interface definitions of
 *        VehicleSettingsModel class.
 */
public interface IVehicleSettingsModel {

    /**
     * @brief Interface to get the active Settings view.
     * @param clearList : clear list status.
     */
    int getActiveSettingsView(boolean clearList);

    /**
     * @brief Interface to initialize binding Vsm Service
     */
    void initializeSettings(Context context);

    /**
     * @breif Interface to be invoked when Vsm Service is Connected.
     */
    void onSystemSettingServiceConnected();

    /**
     * @brief Interface to reset to main list.
     */
    void resetToMain();

    /**
     * @brief Method to update setting view display status
     * @param status : Display status.
     */
    void changeSettingDisplayStatus(int status);
}
