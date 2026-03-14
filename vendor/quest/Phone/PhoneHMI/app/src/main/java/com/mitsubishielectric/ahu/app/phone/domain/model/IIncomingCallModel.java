/**
 * @file      IIncomingCallModel.java
 * @brief     Interface model class to update Incoming Call Details.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.os.Bundle;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;

/**
 * @brief This is a model interface class used to handle the Incoming call details.
 */

public interface IIncomingCallModel {

    /**
     * @brief Method used to set listener object.
     * @param listener : Model interface reference to update incoming call deatils from model to
     *                  presenter.
     */
    void setIIncomingStatusChangeListener(IIncomingStatusChange listener);

    /**
     * @brief Function used to send call details to service when call accepted.
     * @param callData : Contains the call details
     */
    void incomingCallAccept(CallData callData);

    /**
     * @brief Function used to send call details to service when multi phone call accepted.
     * @param callData : Contains the call details
     */
    void acceptMultiPhoneIncomingCall(CallData callData);

    /**
     * @brief Function used to send call details to service when call rejected.
     * @param callData : Contains the call details
     */
    void incomingCallReject(CallData callData);

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    void setActiveStatus(boolean isActive);

    /**
     * @brief sets incoming call open status
     * @param isIncomingOpen : incoming call open status
     */
    void setIsIncomingCallOpen(boolean isIncomingOpen);

    /**
     * @brief get function for receipt number
     * @return int : receipt number
     */
    int getReceiptNumber();

    /**
     * @brief get function call on two phones
     * @return boolean : Returns true if call from two phones are available,otherwise false
     */
    boolean getIsCallOnTwoPhones();

    /**
     * @brief set function for call on two phones
     * @param isCallOnTwoPhones : store call on two phone status.
     */
    void setIsCallOnTwoPhones(boolean isCallOnTwoPhones);

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    boolean getActiveStatus();

    /**
     * @brief Sets the instance of incoming call data
     * @param callData : Represents the call data.
     */
    void setIncomingCallData(CallData callData);

    /**
     * @brief Sets incoming call receipt number
     * @param receiptNumber : receipt number.
     */
    void setIncomingCallReceiptNumber(int receiptNumber);

    /**
     * @brief Return the current incoming call data instance
     * @return CallData : instance of incoming call data
     */
    CallData getIncomingCallData();

    /**
     * @brief Function used to send call details to service when call transferred.
     * @param callData : Contains the call details
     */
    void incomingCallTransfer(CallData callData);

    /**
     *  @brief Method for close incoming call notification
     * @param callData : Contains incoming call details
     */
    void closeIncomingCall(CallData callData);

    /**
     * @brief Method for close incoming call notification
     */
    void closeIncomingCallPopup();

    /**
     * @brief Method for transfer incoming call notification
     * @param callData : Contains incoming call details
     */
    void incomingCallTransferCheck(CallData callData);

    /**
     * @brief Method used to check incoming call status
     * @param callDataList : Contains active call list
     * @return callData : return call details
     */
    CallData incomingCallStatusCheck(List<CallData> callDataList);

    /**
     * @brief Method used to close incoming call popup
     * @param bundle : Contains call data
     */
    void closeIncomingCallPopupBroadcast(Bundle bundle);

    /**
     * @brief Method used to accept incoming call when phone button is pressed
     */
    void acceptIncomingCallOnPhoneButton();


    /**
     * @brief Method used to perform incoming call ringtone mute operations.
     */
    void changeRingtoneMuteStatus();

    /**
     * @brief Function used to get the ringtone mute status of incoming call
     * @return boolean : Status true or false
     */
    boolean getRingtoneMuteStatus();

    /**
     * @brief Function used to update ringtone mute status to the view.
     */
    void unMuteRingtone();

    /**
     * @brief Get call data which needs to be transfer
     * @return CallData : Returns the CallData
     */
    CallData getCallWaitingForAudioTransfer();

    /**
     * @brief Sets call data which needs to be transfer.
     * @param callData : Contains the CallData
     */
    void setCallWaitingForAudioTransfer(CallData callData);

    /**
     * @brief Method to get call list size except terminated calls.
     * @param callDataList : List of call data.
     * @return int : number of valid calls.
     */
    int getValidCallListSize(List<CallData> callDataList);

    /**
     * @brief Method to update ringtone mute status to popup.
     * @param muteStatus : True id muted.
     */
    void updateRingtoneMuteStatus(boolean muteStatus);

    /**
     * @brief This is an model interface class used to update incoming call details from model to
     *        presenter.
     */
    interface IIncomingStatusChange {
        /**
         * @brief Function used to notify call on two phones available.
         */
        void notifyCallOnTwoPhonesStatus();

        /**
         * @brief Function used to notify more than one call available.
         * @param callListSize : call list size
         */
        void notifyMoreThanOneCallAvailable(int callListSize);

        /**
         * @brief Function used to notify incoming call accept
         */
        void notifyIncomingCallAccept();

        /**
         * @brief This is an model interface class used to update incoming call details from model to presenter.
         * @param muteStatus : Status true or false
         */
        void updateRingtoneMuteStatus(boolean muteStatus);

        /**
         * @brief Function used to notify incoming call accept when phone key is pressed
         */
        void notifyAcceptIncomingCallOnPhone();
    }

    /**
     * @brief Method to set incoming call display status to phone service
     * @param status : Display status true or false
     */
    void setIncomingCallDisplayStatus(boolean status);

    /**
     * @brief Function used to identify any other calls available in the HU.
     */
    boolean isAnyOtherCallAvailable();
}
