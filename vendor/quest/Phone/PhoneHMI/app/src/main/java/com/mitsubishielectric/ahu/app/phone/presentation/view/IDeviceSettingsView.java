/**
 * @file      IDeviceSettingsView.java
 * @brief     Interface between DeviceSettingsFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief Interface used for the communication from DeviceSettingsPresenter and
 *        DeviceSettingsFragment.
 */
public interface IDeviceSettingsView {
    /**
     * @brief Overridden function used for screen changing.
     * @param screenId : Screen id of Device List screen
     */
    void onChangeScreen(int screenId);

    /**
     * @brief Method used for notifying device data status change from DeviceSettingsPresenter to
     *        DeviceSettingsView.
     * @param deviceData : Instance of DeviceData.
     */
    void onDeviceDataStatusChanged(DeviceData deviceData);

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    void onGlobalDndStatusChange(boolean status);

    /**
     * @brief Function used to close dnd settings screen
     */
    void closeDndSettingsDialog();

    /**
     * @brief Function used to close device info popup
     */
    default void closeInfoPopup() {
    }
}
