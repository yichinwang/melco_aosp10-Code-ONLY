/**
 * @file        IRefreshDeviceSettingsDialogListener.java
 * @brief       Interface class between DeviceSettingFragment and DndSettingListFragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * Interface class between DeviceSettingFragment and DndSettingListFragment
 */
public interface IRefreshDeviceSettingsDialogListener {
    /**
     * @brief : Method to refresh DeviceSettingDialog
     */
    void refreshDeviceSettingsDialog();

    /**
     * @brief Method used to set the device settings display status.
     * @param status : device settings display status.
     */
    void setDeviceSettingsDisplayStatus(boolean status);
}
