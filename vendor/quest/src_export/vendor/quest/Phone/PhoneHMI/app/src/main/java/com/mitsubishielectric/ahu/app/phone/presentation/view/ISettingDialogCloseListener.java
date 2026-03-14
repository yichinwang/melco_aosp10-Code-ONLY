/**
 * @file        ISettingDialogCloseListener.java
 * @brief       Interface class between deleteDeviceHandler and DeviceSettingFragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * Interface class between deleteDeviceHandler and DeviceSettingFragment
 */
public interface ISettingDialogCloseListener {
    /**
     * Method to close DeviceSettingFragment
     */
    void closeSettingsDialog();
}
