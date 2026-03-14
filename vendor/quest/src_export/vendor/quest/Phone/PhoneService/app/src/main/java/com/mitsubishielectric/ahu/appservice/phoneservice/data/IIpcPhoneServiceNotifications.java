/**
 * @file      IIpcPhoneServiceNotifications.java
 * @brief     This is the interface which contains all the notifications which is
 *            passing by IPC service manager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.DisplayInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;

/**
 * @brief Interfaces for the IPC service notifications to Phone service.
 */
public interface IIpcPhoneServiceNotifications {

    /**
     * @brief This interface received value from call status changed.
     * @param callList : List of CallData instance
     */
    void notifyIpcCallStatus(List<CallData> callList);

    /**
     * @brief This interface received value from call status changed.
     * @param status : bluetooth connection status
     * @param profile : profile of the device
     * @param deviceId : device id of the device
     */
    void notifyIpcPhoneConnectionStatus(int status, int profile, String deviceId);

    /**
     * @brief This interface used to get the phone status.
     * @param deviceId : bluetooth device address
     * @return PhoneStatus : Returns the PhoneStatus object
     */
    PhoneStatus getPhoneBrowsingStatus(String deviceId);

    /**
     * @brief Method to get the contact name for given callData.
     * @param callData : represents the callData.
     * @return String : Returns Contact name of saved contact
     */
    String getContactNameForNumber(CallData callData);

    /**
     * @brief Overridden method to getDeviceData from service.
     * @param deviceId : String - The device Id of the connected device.
     * @return DeviceData: The deviceData object instance.
     */
    DeviceData getDeviceDataForIpc(String deviceId);

    /**
     * @brief This interface used to get the display notification.
     * @param displayInformation : DisplayInformation object
     */
    void notifyDisplayInfo(DisplayInformation displayInformation);

    /**
     * @brief This interface used to check vehicle model prior to sending data to IPC.
     * @param type : Type of action for IPC
     * @return  boolean : Vehicle model supported for the type or not
     */
    boolean checkVehicleSupportToNotifyIpc(int type);

    /**
     * @brief  Method To get Car play active status.
     * @return boolean : returns true if car play is active.
     */
    boolean getCarPlayActiveStatus();

    /**
     * @brief  Method To get any projection is active or connecting.
     * @return boolean : returns the connection status of AA/CP.
     */
    boolean checkAnyProjectionActiveOrConnectingStatus();

    /**
     * @brief Function to get the size of connected device list
     * @return int : size of connected device list
     */
    int connectedDeviceListSize();

    /**
     * @brief  Method To get audio status.
     * @param deviceId Device address of selected device
     * @return int : returns audio connected state.
     */
    int getAudioStateOfPhone(String deviceId);

    /**
     * @brief Function to get the last disconnected device id
     * @return int : Device id for last disconnected device
     */
    int getLastDisconnectedDeviceId();

    /**
     * @brief Overridden method to get Active Phone
     * @return String : Returns active phone Id
     */
    String getActivePhoneId();

    /**
     * @brief Overridden method to clear Active Phone
     */
    void clearActivePhoneId();

    /**
     * @breif Function to get the value of phone information on cluster proxi.
     * @return proxyPhoneInformationOnCluster : Status of proxi Phone information on cluster
     */
    int getProxyPhoneInformationOnCluster();

    /**
     * @brief Function to check whether multi phone support enabled
     * @return boolean : Status of whether multi phone support enabled
     */
    boolean getMultiPhoneSupport();

    /**
     * @brief Method get device id of HFP Connected device
     * @return String : Returns device id of HFP connected device
     */
    String getConnectedDeviceId();

    /**
     * @brief Method to notify downloaded recent list to IpcManager
     * @param deviceId : represents the device id.
     */
    void notifyIpcFullListLastCallDetails(String deviceId);

    /**
     * Method to notify downloaded favorite list to IpcManager
     * @param deviceId : Contains the connected device Id.
     */
    void notifyIpcDownloadedFavoriteDetails(String deviceId);
}
