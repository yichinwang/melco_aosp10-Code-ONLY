/**
 * @file        IPhoneServiceManager.java
 * @brief       Interface implementation for PhoneServiceManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Neethu Mannath
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.telecom.Call;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Interface implementation for PhoneServiceManager class.
 */
public interface IPhoneServiceManager {

    /**
     * @brief Method to get user connected devices.
     */
    CopyOnWriteArrayList<String> getUserConnectedDevices();

    /**
     * @brief Method to set User connected devices
     */
    void setUserConnectedDevices(String deviceId, boolean status);

    /**
     * @brief Method to set paired device id
     * @param deviceId : Represents the device id.
     */
    void setPairedDeviceId(String deviceId);

    /**
     *  @brief Function used to get the audio state of active call
     *  @param deviceId : Contains the bluetooth device address
     *  @return int : Status TRANSFER_SPEAKER or TRANSFER_PHONE
     */
    int getAudioState(String deviceId);

    /**
     * @brief Method used for getting pbap connection status
     * @param deviceId : Represents the device id.
     * @return boolean: returns true if pbap connected otherwise false.
     */
    boolean getPbapConnectionStatus(String deviceId);

    /**
     *  @brief Function used to get active projection profile
     *  @return int : Projection profile
     */
    int getActiveProjectionProfile();

    /**
     *  @brief Function used to disconnect audio
     *  @param deviceId : Contains the bluetooth device address
     */
    void disconnectAudio(String deviceId);

    /**
     *  @brief Function used to connect audio
     *  @param deviceId : Contains the bluetooth device address
     */
    void connectAudio(String deviceId);

    /**
     *  @brief Function used to Notify call status
     */
    void notifyPhoneCallStatus();

    /**
     *  @brief Function used to set phoneCallStatus
     *  @param callStatus : Contains the call status
     */
    void setDevicePhoneCallStatusMap(Map<String, String> callStatus);

    /**
     *  @brief Function used to get connected device map
     */
    Map<String, Integer> getDeviceProfileMap();

    /**
     * @brief Returns the list of paired device list.
     * @return Map&lt;String, DeviceData&gt; : List of paired device
     */
    Map<String, DeviceData> getPairedDeviceList();

    /**
     * @brief To get  PhoneInfotainmentStateManager.
     */
    PhoneInfotainmentStateManager getIsmManager();

    /**
     *  @brief Function used to disconnect audio
     *  @param call : call
     *  @return return true if call from connected phone number
     */
    boolean getOwnPhoneNumber(Call call);

    /**
     * @brief Notify call State to DMM
     * @param isCallActive : call active state
     */
    void notifyCallStateToDmm(boolean isCallActive);

    /**
     * @brief Method to broadcast Vr for fake call
     * @param call : call
     */
    void clearFakeCallStatus(Call call);

    /**
     * @brief Method to find if projection is active
     * @param deviceId : DeviceId
     * @return  boolean : True if projection is active else false
     */
    boolean isProjectionActive(String deviceId);

    /**
     * @brief Method to find if projection request is ongoing
     * @param deviceId : DeviceId
     * @return  boolean : True if projection request is ongoing else false
     */
    boolean isProjectionRequestOngoing(String deviceId);

    /**
     * @brief Function to check if the Car play projection is active for the device
     * @return boolean : True if Car play projection is active, False otherwise
     */
    boolean isCarPlayProjectionActive();

    /**
     * @brief Function to check if the Android Auto projection is active for the device
     * @return boolean : True if Android Auto projection is active, False otherwise
     */
    boolean isAndroidAutoProjectionActive();

    /**
     * @brief Function to check if the Android Auto or Carplay projection is active
     * @return boolean : True if projection is active, False otherwise
     */
    boolean isAnyProjectionActive();

    /**
     * @brief Function to set the current VR status
     * @param  state : current VR status
     */
    void setVrState(int state);

    /**
     * @brief Method to broadcast Vr for fake call
     * @param call : call
     */
    void broadCastVrStatus(Call call);

    /**
     * @brief To get connected device list.
     * @param profile : Bluetooth profile constant.
     * @return List&lt;DeviceData&gt;: List of DeviceData.
     */
    List<DeviceData> getConnectedList(int profile);

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    void notifyScreenOffStatus(int screenOffStatus);

    /**
     * @brief Method used for getting contact data using phone number
     * @param deviceId : Represents the device id.
     * @param number : Represents the phone number.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getContactDataFromNumber(String deviceId, String number);

    /**
     * @brief Method to get DeviceData using device id.
     * @param deviceId : Represents the device id.
     * @return DeviceData: DeviceData object instance.
     */
    DeviceData getDeviceDataforHfpEnabled(String deviceId);

}