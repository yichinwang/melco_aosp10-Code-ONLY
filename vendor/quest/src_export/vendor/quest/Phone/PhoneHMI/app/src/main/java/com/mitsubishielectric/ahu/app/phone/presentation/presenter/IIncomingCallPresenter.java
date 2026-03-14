/**
 * @file      IIncomingCallPresenter.java
 * @brief     Interface class to update Incoming Call values to the model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import com.mitsubishielectric.ahu.app.phone.presentation.view.IIncomingCallView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import java.util.List;

/**
 * @brief This is an Interface presenter class used to update Incoming Call values to the model.
 */

public interface IIncomingCallPresenter {
    /**
     * @brief The function is to add the view.
     * @param incomingCallView : incoming call view class reference .
     */
    void addView(IIncomingCallView incomingCallView);

    /**
     * @brief The function is to remove the view.
     * @param incomingCallView : incoming call view class interface object to be removed
     */
    void removeView(IIncomingCallView incomingCallView);

    /**
     * @brief Function used to send call details to model when call accepted.
     * @param callData : Contains the details
     */
    void incomingCallAccept(CallData callData);

    /**
     * @brief Function used to send call details to model when multi phone call accepted.
     * @param callData : Contains the details
     */
    void acceptMultiPhoneIncomingCall(CallData callData);

    /**
     * @brief Function used to send all details to the model when call rejected.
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
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    boolean getActiveStatus();

    /**
     * @brief get function for receipt number
     * @return int : receipt number
     */
    int getReceiptNumber();

    /**
     * @brief get function for call on two phones
     * @return boolean : Returns true if call from two phones are available,otherwise false
     */
    boolean getIsCallOnTwoPhones();

    /**
     * @brief set function for call on two phones
     * @param isCallOnTwoPhones : store call on two phone status.
     */
    void setIsCallOnTwoPhones(boolean isCallOnTwoPhones);

    /**
     * @brief Sets the incoming call data instance
     * @param callData : Represents the call data.
     */
    void setIncomingCallData(CallData callData);

    /**
     * @brief Sets the incoming call data instance
     * @param receiptNumber : receipt number.
     */
    void setIncomingCallReceiptNumber(int receiptNumber);

    /**
     * @brief This method returns the calldata instance of incoming call.
     * @return CallData : calldata instance of incoming call
     */
    CallData getIncomingCallData();

    /**
     * @brief Function used to send call details to the model when call transferred.
     * @param callData : Contains the call details
     */
    void incomingCallTransfer(CallData callData);

    /**
     * @brief Function used to close incoming call
     * @param callData : Contains the call details
     */
    void closeIncomingCall(CallData callData);

    /**
     * @brief Function used to perform speaker mute operations.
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
     * @brief Method to set incoming call display status
     * @param status : Display status true or false
     */
    void setIncomingCallDisplayStatus(boolean status);

    /**
     * @brief Method to get call list size except terminated calls.
     * @param callDataList : List of call data.
     * @return int : number of valid calls.
     */
    int getValidCallListSize(List<CallData> callDataList);

    /**
     * @brief Method to get mute button hide status.
     * @return boolean : mute button hide status.
     */
    boolean getMuteButtonHideStatus();

    /**
     * @brief Method to set mute button hide status.
     * @param status : mute button hide status.
     */
    void setMuteButtonHideStatus(boolean status);

    /**
     * @brief Function used to get the status of other call availability in HU.
     */
    boolean getOtherCallAvailable();

}
