/**
 * @file        IDeviceListItemClickListener.java
 * @brief       Interface class used to communicate Device list item clicks to fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nimitha
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief This is an interface class used to communicate Device list item clicks to fragment.
 */
public interface IDeviceListItemClickListener {

    /**
     * @brief Method to handle device list function icon clicks. On clicking the device function
     *        icon, it will be informed to the DeviceList fragment to update the screen.
     * @param deviceData : Contains the device details
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     */
    void onClickDeviceList(DeviceData deviceData, int functionType, int state);

    /**
     * @brief Method to handle device list media function icon clicks. On clicking the device
     *        function icon, it will be informed to the DeviceList fragment to update the screen.
     * @param deviceData : Contains the device details
     * @param functionType : The type of the function Media
     * @param state : Status of the profile
     */
    void onClickAudioIcon(DeviceData deviceData, int functionType, int state);

    /**
     * @brief Method to handle device list projection function icon clicks.
     *        On clicking the device function icon, it will be informed to the DeviceList
     *        fragment to update the screen.
     * @param deviceData : Contains the device details
     * @param functionType : The type of the function Projection
     * @param state : Status of the profile
     * @param projectionProfileType : Contains the projection profile type
     */
    void onClickProjectionIcon(DeviceData deviceData, int functionType, int state,
                               int projectionProfileType);

    /**
     * @brief Method to handle device setting icon clicks.
     * @param listData : Contains the Device list item instance
     */
    void onClickDeviceSettings(ListData listData);

    /**
     * @brief Method to handle global DND option clicks.
     * @param status : store global DND status
     */
    void onClickGlobalDndOption(boolean status);

    /**
     * @brief Method to update the device list.
     * @param devicesList : Details of devices list.
     */
    void updateDeviceList(List<ListData> devicesList);

    /**
     * @brief Method to handle multiPhone support option clicks.
     * @param status : store multiPhone support status
     */
    void onClickMultiPhoneSupportOption(boolean status);

    /**
     * @brief Method to handle device name clicks.
     * @param listData : Contains the Device list item instance
     */
    void onClickDeviceName(ListData listData);

    /**
     * @brief onTouch listener
     */
    void onTouch();
}
