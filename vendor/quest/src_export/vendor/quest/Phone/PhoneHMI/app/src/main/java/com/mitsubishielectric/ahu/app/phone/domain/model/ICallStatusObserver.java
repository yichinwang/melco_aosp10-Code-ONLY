/**
 * @file        ICallStatusObserver.java
 * @brief       Observer class for handling call detail change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;

/**
 * @brief This class is a Interface class used to handle call detail changes.
 */
public interface ICallStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to notify the call status changes.
     * @param callDataList : Contains the call detail list
     */
    void callStatusChanged(List<CallData> callDataList);

    /**
     * @brief Function used to notify the bind status changes.
     */
    void rebindSuccessPhoneService();

    /**
     * @brief Function used to notify the call duration changes.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration
     */
    void callDurationChanged(int callId, long duration);

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    void callAudioTransferStatusChanged(String deviceId, int state);

    /**
     * @brief Function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    void callMuteStatusChanged(int micMuteStatus);
}
