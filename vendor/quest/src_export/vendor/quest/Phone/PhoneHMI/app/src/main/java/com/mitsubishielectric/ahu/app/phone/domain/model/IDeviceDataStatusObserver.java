/**
 * @file      IDeviceDataStatusObserver.java
 * @brief     Connection status observer interface
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief This Interface class is used to handle device data status change.
 */
public interface IDeviceDataStatusObserver extends IPhoneBaseObserver {
    /**
     * @brief This method will be invoked when a device data status change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    void onDeviceDataStatusChanged(DeviceData deviceData);

    /**
     * @brief Function used to notify the bind status changes.
     */
    void rebindSuccessDeviceManager();

    /**
     * @brief This method will be invoked when a device details status change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    void onAudioGatewayStateChanged(DeviceData deviceData);

    /**
     * @brief This method will be invoked when a supported profile list change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    void onSupportedProfileListChanged(@NonNull DeviceData deviceData);

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    void onActivePhoneChanged(String deviceId);

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    void onHfpConnectionStatusChanged(String deviceId, int hfpStatus);

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    void onPbapConnectionStatusChanged(String deviceId, int pbapStatus);

    /**
     * @brief This method will be invoked when A2DP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    void onA2dpConnectionStatusChanged(String deviceId, int a2dpStatus);

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : Avrcp status.
     */
    void onAvrcpConnectionStatusChanged(String deviceId, int avrcpStatus);

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
            profileType);

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device
     */
    void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData);

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    void onBtDeviceCapabilitiesChanged(String deviceId);

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    void notifyTbmCallStateChanged(int eCallStatus);

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    default void packageNameOnTopActivityChanged(String packageName) {

    }

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    default void notifyScreenOffStatusChanged(int screenOffStatus) {
        //Default
    }

    /**
     * @brief Method to notify any change in vehicle power state
     * @param powerState : represents the newly changed power state
     */
    default void onPowerStatusChanged(int powerState) {
        //Default
    }

    /**
     * @brief Method used to notify HeadUnit Name
     * @param huName : represents the HeadUnit Name
     */
    default void notifyHeadUnitName(String huName) {
        //Default
    }

    /**
     * @brief Notification to set highlight to Menubar icon and launch DM
     * @param packageName : package name
     */
    default void notifyMenuBarHighlight(String packageName) {
        //Default
    }
}
