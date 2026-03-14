/**
 * @file      IDeviceDetailsView.java
 * @brief     Interface between DeviceDetailsFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief Interface used for the communication from DeviceDetailsPresenter and
 *        DeviceDetailsFragment.
 */
public interface IDeviceDetailsView {
    /**
     * @brief Method to notify the screen change status.
     * @param screenId : id of the screen.
     */
    void onChangeScreen(int screenId);

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList);

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    void onBluetoothDeviceFound(List<DeviceData> deviceDataList);

    /**
     * @brief Method invoked when device data status is changed.
     *@param deviceData : Instance of DeviceData.
     */
    void onDeviceDataStatusChanged(DeviceData deviceData);

    /**
     * @brief This method is used for handling the paired device list change event from service.
     *@param deviceDataList : Paired device list.
     */
    void onPairedDeviceListChanged(List<DeviceData> deviceDataList);

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the favorite device list.
     */
    void onSortedDeviceListChanged(List<String> sortedDeviceList);

    /**
     * @brief This method is used to handle the connected device details events
     * @param deviceData : instance of DeviceData
     */
    void onAudioGatewayStateChanged(DeviceData deviceData);

    /**
     * @brief This method is used to handle the multi phone support status
     * @param status : Multi phone support status
     */
    void onMultiPhoneStatusChanged(boolean status);

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    void onDiscoveryFinished(boolean isDeviceFound);

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    void onPersonalAccountStatusChanged(int updateStatus);

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    void onAddDeviceButtonStateChanged(boolean enableStatus);

    /**
     * @brief This method is used to close device manager screen
     */
    void switchToMultiPagerFragment();

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    default void notifyTbmCallStateChanged(int eCallStatus) {

    }

    /**
     * @brief Method used to update device list.
     */
    default void updateListItems() {
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    default void notifyPackageNameOnTopActivityChanged(String packageName) {
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    default void onPowerStatusChanged(int powerState) {
        //Default
    }

    /**
     * @brief Method used for updating DND status forcefully.
     * @param dndStatus : Hold the global DND status value.
     */
    default void notifyForceDndStatusChanged(boolean dndStatus) {
        //Default
    }

    /**
     * @brief Method used to close device inquiry fragment
     */
    default void dismissInquiry() {
        //Default
    }
}
