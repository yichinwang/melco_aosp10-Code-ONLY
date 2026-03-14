/**
 * @file        IDeviceManagerServiceStatus.java
 * @brief       This interface class contains the methods to communicate with DeviceManagerService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Alen
 */

package com.mitsubishielectric.ahu.appservice.phoneservice;

import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief Interface class used to communicate with DeviceManagerService.
 */
public interface IDeviceManagerServiceStatus {

    /**
     * @brief Method to get DeviceData using device id.
     * @param deviceId : Represents the device id.
     * @return DeviceData: DeviceData object instance.
     * @throws RemoteException : Method throws RemoteException.
     */
    DeviceData getDeviceData(String deviceId) throws RemoteException;

    /**
     * @brief Method to get HFP profile status.
     * @param deviceId : Represents the device id.
     * @return int: Returns the connection status of HFP profile.
     * @throws RemoteException : Method throws RemoteException.
     */
    int getHfpConnectionStatus(String deviceId) throws RemoteException;

    /**
     * @brief Method to broadCastCallback.
     * @param notificationType : Represents notificationType.
     * @param bundle : Instance of bundle.
     */
    void broadCastCallbacks(int notificationType, Bundle bundle);

    /**
     * @brief Method to notify miss call alert.
     * @param bundle : Instance of bundle.
     */
    void notifyMissCallAlert(Bundle bundle);

    /**
     * @brief Method to broadCastVehicleCallbacks.
     * @param notificationType : Represents notificationType.
     * @param bundle : Instance of bundle.
     */
    void broadCastVehicleCallbacks(int notificationType, Bundle bundle);

    /**
     *  @brief Method to get connected device list.
     *  @param profile : Bluetooth profile constant.
     *  @return List&lt;DeviceData&gt;: List of DeviceData.
     */
    List<DeviceData> getConnectedDeviceList(int profile);

    /**
     * @brief Method for notifying Voice Recognition change
     * @param vrStatus : Voice recognition status
     */
    void notifyVoiceRecognitionStatusChange(int vrStatus);

    /**
     * @brief Method for notifying Voice Recognition change to Media
     * @param intent : Intent being received
     * @param vrStatus : Voice recognition status
     */
    void notifyVoiceRecognitionStatusToMedia(Intent intent, int vrStatus);

    /**
     * @brief Method for notifying Voice Recognition enable disable
     * @param vrStatus : Voice recognition status
     */
    void notifyVoiceRecognitionEnableDisable(int vrStatus);

    /**
     * @brief Method to broadcast media call back.
     * @param notificationType : Represents notificationType.
     * @param bundle : Instance of bundle.
     */
    void broadCastMediaCallbacks(int notificationType, Bundle bundle);


    /**
     *  @brief Method to get the current audio state of Audio Gateway
     *  @param deviceId : Device address
     *  @return int : Current audio state of device
     */
    int getAudioState(String deviceId);

    /**
     * @brief Method for notifying contacts save completed to db.
     * @param deviceId : Represents the device id.
     */
    void notifyContactsSavedToDb(String deviceId);


}
