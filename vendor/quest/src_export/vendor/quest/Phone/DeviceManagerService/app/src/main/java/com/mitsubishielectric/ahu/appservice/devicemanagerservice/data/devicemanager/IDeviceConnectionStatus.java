/**
 * @file        IDeviceConnectionStatus.java
 * @brief       Interface used to inform various profile connection status to
 *              corresponding ConnectionManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothDevice;
import android.os.Bundle;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief This interface contains the methods to notify profile
 *        connection status to corresponding ConnectionManager class
 */
public interface IDeviceConnectionStatus {


    /**
     * @brief Call back triggered when A2dp proxy is obtained.
     */
    void onA2dpProxyObtained();

    /**
     * @brief Call back triggered when Pbap proxy is obtained.
     */
    void onPbapProxyObtained();

    /**
     * @brief Call back triggered when HFP proxy is obtained.
     */
    void onHfpProxyObtained();

    /**
     * @brief Method for notifying device details change
     * @param deviceDetails : Connected device details
     */
    void notifyDeviceDetailsChange(DeviceData deviceDetails);

    /**
     * @brief Function used to notifyBroadcasts to HMI
     * @param notificationType : Type of notification
     * @param bundle           : Bundle that includes the notifyBroadcast parameters
     */
    void notifyBroadCastCallbacks(int notificationType, Bundle bundle);

    /**
     * @brief Function used to process profile from queue
     * @param deviceId                   : Address of a device
     * @param finalStatus                : Final status(Connect/Disconnect)
     * @param profileType                :  Profile type
     * @param isProjectionAutoConnection : true if projection auto connection request, else false
     * @param isLastModeRequest          : boolean denote if the request is from last mode or not
     * @param lastActiveCapability       : String denotes last active capability
     * @param isAutoconnection           : true if the request is HFP or A2DP auto connection otherwise false
     */
    void processProfileFromMap(String deviceId, int finalStatus, String profileType,
                               boolean isProjectionAutoConnection, String connectionRequestType,
                               boolean isLastModeRequest, String lastActiveCapability, boolean isAutoconnection);

    /**
     * @brief Function used to validate profile connection change
     * @param deviceId    : Address of a device
     * @param finalStatus : Final status(Connect/Disconnect)
     * @param profileType :  Profile type
     */
    boolean validateConnectionChange(String deviceId, int finalStatus, String profileType);

    /**
     * @brief Function used to get sorted connected device list.
     * @param deviceList :  connected device list
     * @return List&lt;BluetoothDevice&gt; : list of BluetoothDevices
     */
    List<BluetoothDevice> getSortedConnectedDeviceList(List<BluetoothDevice> deviceList);

    /**
     * @brief Method to check whether intermediate status is ongoing or not
     * @return boolean : true if intermediate process is ongoing , else false
     */
    boolean isIntermediateProcessInProgress();

    /**
     * @brief Method to check whether the given profile is enabled
     * @param deviceId    : Address of a device
     * @param profileType :  Profile type
     * @return boolean : true if profile is enabled, else false
     */
    boolean isDeviceProfileEnabled(String deviceId, int profileType);

    /**
     * @brief Method to check whether charge only mode is enabled.
     * @param deviceId : Address of a device
     * @return boolean : true if charge only mode is enabled, else false
     */
    boolean isChargeOnlyModeEnabled(String deviceId);

    /**
     * @brief Function to get the connection status of a particular device
     * @param deviceId : deviceId of the device
     * @return int : Connection status
     */
    int getConnectionStatus(String deviceId, int profileType);

    /**
     * @brief Method to get connected list
     * @return List&lt;DeviceData&gt; : connected device list
     */
    List<DeviceData> getConnectedList(int profile);

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  If maximum Hfp devices (2 if multiphone enabled else 1)
     *     connected true will return , else false
     */
    boolean isMaximumHfpConnected();

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  true if any hfp connected , else false
     */
    boolean isAnyHfpConnected();

    /**
     * @brief Method for check Projection is Active or not.
     * @param deviceId : Device Mac address.
     * @return boolean : If Projection connection status is Active it will return true
     *     otherwise false.
     */
    boolean isProjectionActive(String deviceId);

    /**
     * @brief Method to check if same profile is processing in the Queue
     * @param deviceId : device ID
     * @return boolean : If same profile is already in queue it will return true
     *     otherwise false.
     */
    boolean isSameProfileProcessingInQueue(String deviceId);

    /**
     * @brief Method used check if the device is present in HFP connected Map.
     * @param deviceId : device id of the device
     * @return boolean: status value used to check whether the device is present in Hfp map.
     *     true if device present in map else return false.
     */
    boolean isDevicePresentInHfpConnectedMap(String deviceId);

    /**
     * @brief Method used to remove device from HFP connected Map.
     * @param deviceId : device address
     */
    void removeDeviceFromHfpMap(String deviceId);

    /**
     * @brief Method used to check and return the device details from connection request MAP.
     * @param profile : Device Connection profile.
     * @param deviceId : DeviceId of the device.
     * @return String : device details.
     */
    String getContainsConnectionRequestKey(int profile, String deviceId);

    /**
     * @brief Function used to validate profile connection change
     * @return boolean :  If maximum Btsa devices (1)
     *     connected true will return , else false
     */
    boolean isMaximumBtsaConnected();

    /**
     * @brief Method to start Autoconnection from queue
     */
    void startAutoConnectionFromQueue();

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId       : Represents the device id.
     * @param downloadStatus : Represents the download status.
     */
    void notifyDownloadStateChanged(String deviceId, int downloadStatus);

    /**
     * @brief Method used for notifying size's of phone book.
     * @param deviceId  : Represents the device id.
     * @param path  : Represents the path.
     * @param size  : Represents the size.
     */
    void notifyDownloadPhoneBookSize(String deviceId, String path, int size);

    /**
     * @brief Method used to get Bt-ON status.
     * @return boolean : Status for Bt-ON state.
     */
    boolean getBtOnStatus();

    /**
     * @brief Method used to notify when the A2dp connection triggered.
     * @param deviceId : DeviceId of the current device.
     */
    void notifyA2dpConnectionCalled(String deviceId);

    /**
     * @brief Method used to clear current device data from map.
     * @param deviceId : Device Id.
     */
    void clearDeviceIdFromMap(String deviceId);

    /**
     * @brief Method used to set the connection lost popup disconnection device details
     * @param disconnectionProgress : device details
     */
    void setLostDisconnectionProgress(String disconnectionProgress);

    /**
     * @brief Method used to notify device phone number
     * @param deviceId    : Id of device
     * @param phoneNumber : phone number of device
     */
    void notifyDevicePhoneNumber(String deviceId, String phoneNumber);

    /*
     * @brief Method used to call cancel projection request
     * @param profile : Profile
     * @param deviceId : Device Id.
     */
    void cancelProjectionRequest(String profile, String deviceId);

    /**
     * @brief Method to get deviceData using DeviceId
     * @param deviceId : Device Id.
     * @return DeviceData : DeviceData
     */
    DeviceData getDeviceDataFromDevId(int deviceId);

    /**
     * @brief Method used to disconnect bt profiles.
     * @param currentDeviceId    : device id
     * @param currentProfileType : profile type.
     */
    void forceDisconnectProfile(String currentDeviceId, String currentProfileType);

    /**
     * @brief Method used to check siri enabled status.
     * @param device : Bluetooth device
     */
    void initializeSiriEnableAtCommand(BluetoothDevice device);

    /**
     * @brief Method used to start siri eyes free mode.
     * @param device : Bluetooth device
     */
    void initializeSiriEyeFreeAtCommand(BluetoothDevice device);

    /**
     * @brief Method used to notify siri available status.
     * @param device : Bluetooth device
     * @param res : siri enable/disable status
     */
    void  notifySiriAvaialbleOrNot(BluetoothDevice device, int res);

    /**
     * @brief Method used to check if projection request ongoing for the device.
     * @param deviceId : deviceId for the same.
     * @return boolean : status for the same.
     */
    boolean isAnyProjectionRequestOngoingForDevice(String deviceId);

    /**
     * @brief Method to check whether any profile for the same device is connected or not.
     * @param deviceId : Device id for the device.
     * @param profile : represents the profile.
     * @return boolean : true if any profile for the device is connected else false.
     */
    boolean isAnyOtherProfileConnectedForDevice(String deviceId, int profile);

    /**
     * @brief Method used to check whether any other CP/AA projection is active or not.
     * @param deviceId : device id
     * @return boolean :  Projection active status.
     */
    boolean isAnyOtherProjectionActiveOrOngoing(String deviceId);

    /**
     * @brief Connect PBAP profile to device
     * @param deviceId : DeviceId of device
     */
    void connectPbap(String deviceId);

    /**
     * @brief Method to check whether connection is valid connection
     * @param deviceId : represents the device ID
     * @param profile : represents the profile type.
     * @return Boolean : returns false, if DM should accept the connection.
     */
    boolean isEnabledAndValidConnection(String deviceId, int profile);

    /**
     * @brief Method used to check whether the E call is in progress
     * @return boolean : returns true if E call is active.
     */
    boolean getIsECallInProgress();

    /**
     * @brief Checks whether a deviceId is present in excluded list for auto-connection
     * @param deviceId : BT address of a device
     * @return true if device is present in excluded list
     */
    boolean isExcludedListContains(String deviceId);

    /**
     * @brief Method used to get mStopProjectionDeletedDeviceId
     * @return int : mStopProjectionDeletedDeviceId
     */
    int getStopProjectionDeletedDeviceId();

    /**
     * @brief Method for check Pairing  is in progress or not.
     * @return boolean : If Pairing is in progress it will return true otherwise false.
     */
    boolean getPairingProgress();
}
