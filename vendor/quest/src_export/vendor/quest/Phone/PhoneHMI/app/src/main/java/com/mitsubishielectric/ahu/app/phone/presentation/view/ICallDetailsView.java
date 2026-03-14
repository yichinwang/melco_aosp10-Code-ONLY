/**
 * @file      ICallDetailsView.java
 * @brief     Presenter class which passes current call details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;

/**
 * @brief Interface used for the communication from CallDetailsPresenter and CallDetailsFragment.
 */
public interface ICallDetailsView {
    /**
     * @brief Function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    void callStatusChanged(List<CallData> callDataList);

    /**
     * @brief Function used to update call duration.
     * @param callId  : Contains the active call Id
     * @param duration : Contains the call duration
     */
    void updateCallDuration(int callId, long duration);

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    void callAudioTransferStatusChanged(String deviceId, int state);

    /**
     * @brief Function used to notify the mute status changes.
     * @param micMuteStatus : mic mute status.
     *
     */
    void callMuteStatusChanged(int micMuteStatus);

    /**
     * @brief Overridden function used to remove the multi call screen.
     * @param callDataList : Contains the call detail list
     */
    void removeMultiCallScreen(List<CallData> callDataList);

    /**
     * @brief Function used to notify PU0047 popup for close.
     */
    void closePU0047Popup();

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    void closeEndCallAndDialPopup();

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    void dismissEndCallAndDialPopup();
}
