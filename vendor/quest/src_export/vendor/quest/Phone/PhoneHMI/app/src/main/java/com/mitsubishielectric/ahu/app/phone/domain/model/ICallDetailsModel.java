/**
 * @file        ICallDetailsModel.java
 * @brief       Interface class used to get call details from presenter to
 *              model and vice versa.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import java.util.List;

/**
 * @brief This is an model interface class used to get call details from presenter to
 *        model and vice versa.
 */
public interface ICallDetailsModel {
    /**
     * @brief Constructor used to set call status change listener object.
     * @param listener : Model interface reference to update call details from model to
     *        presenter.
     */
    void setCallStatusChangeListener(ICallStatusChange listener);

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Method used for setting callData of currently visible active call
     * @param callData : CallData of currently visible active call
     */
    void setVisibleCallData(CallData callData);

    /**
     * @brief Method used for getting callData of currently visible active call
     * @return CallData : CallData of currently visible active call
     */
    CallData getVisibleCallData();

    /**
     * @brief sets screen call visibility status
     * @param isScreenVisible : screen visibility status
     */
    void setCallScreenVisibleStatus(boolean isScreenVisible);

    /**
     * @brief sets active status of call end notification
     * @param isActive : Active status
     */
    void setCallEndNotificationActiveStatus(boolean isActive);

    /**
     * @brief gets active status of call end notification
     * @return boolean : Active status
     */
    boolean getCallEndNotificationActiveStatus();


    /**
     * @brief get function for call screen visibility status
     * @return boolean : screen visibility status
     */
    boolean getCallScreenVisibleStatus();

    /**
     * @brief Function used to send dial request to service.
     * @param phoneNumber : Contains the number to be dialed
     * @param deviceId : Contains the bluetooth device address
     */
    void dial(String phoneNumber, String deviceId);

    /**
     * @brief Function used to get current call list from service.
     * @return List&lt;CallData&gt; : deviceDetails Model object
     */
    List<CallData> getCurrentCalls();

    /**
     * @brief Function used to get current call list from service.
     * @return List&lt;CallData&gt; : deviceDetails Model object
     */
    List<CallData> getAllCurrentCalls();

    /**
     * @brief Overridden function used to update the current call details.
     * @param callList : List of calls
     */
    void updateCurrentCalls(List<CallData> callList);

    /**
     * @brief Overridden function used to start the timer for empty call.
     */
    void startEmptyCallTimer();

    /**
     * @brief Overridden function used to reset end call timer.
     */
    void resetEndCallTimer();

    /**
     * @brief Function used to send the call terminate request to service.
     * @param callData : object of CallData class for the call
     */
    void terminateCall(CallData callData);

    /**
     *  @brief Function used to hold an active call
     *  @param callData : object of CallData class for the call
     */
    void holdCall(CallData callData);

    /**
     *  @brief Function used to unHold an active call
     *  @param callData : object of CallData class for the call
     */
    void unHoldCall(CallData callData);

    /**
     *  @brief Function used to merge two calls to make a conference
     *  @param parentCall : object of CallData class of the parent call
     *  @param childCall : object of CallData class of the child call
     */
    void makeConference(CallData parentCall, CallData childCall);

    /**
     *  @brief Function used to set mute status an active call
     *  @param status : Status true or false
     */
    void setMuteStatus(boolean status);

    /**
     *  @brief Function used to get the mute status of active call
     *  @return boolean : Status true or false
     */
    boolean getMuteStatus();

    /**
     *  @brief Function used to get the audio state of active call
     *  @param deviceId : Contains the bluetooth device address
     *  @return int : Status TRANSFER_SPEAKER or TRANSFER_PHONE
     */
    int getAudioState(String deviceId);

    /**
     *  @brief Overridden function used to update the audio state of active call
     *  @param deviceId : Contains the bluetooth device address
     *  @param state : Contains the audio state
     */
    void updateAudioState(String deviceId, int state);

    /**
     * @brief Function used to disconnect the speaker audio and transfer audio to phone.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    boolean disconnectAudio(String deviceId);

    /**
     * @brief Function used to disconnect the phone audio and transfer audio to device.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    boolean connectAudio(String deviceId);

    /**
     * @brief Function used to play DTMF tone.
     * @param callData : Contains call information
     * @param digit : The digit corresponding to the tone.
     */
    void playDtmfTone(CallData callData, char digit);

    /**
     * @brief method for switch to call tab
     * @param callDataList : contains list of call data
     */
    void switchToCallTab(List<CallData> callDataList);

    /**
     * @brief method for Incoming Call Fragment for disconnecting calls in the other device
     * @param deviceIdOfIncomingCall : contains device id of incoming call
     */
    List<CallData> getCallsToTerminateForIncomingFragment(String deviceIdOfIncomingCall);

    /**
     * @brief method for checking available status of call on two phones
     * @param callList : contains call list
     */
    boolean isCallAvailableOnTwoPhones(List<CallData> callList);

    /**
     * @brief Sets the receipt number and device id for PU0047 popup
     * @param receiptNumber : receipt number.
     * @param deviceId : device id.
     */
    void setPU0047PopupReceiptNumber(int receiptNumber, String deviceId);

    /**
     * @brief Sets the current call data of end call and dial popup
     * @param calldata : call data.
     */
    void setEndCallDialPopupCurrentCall(CallData calldata);

    /**
     * @brief Sets the visibility status of end call and dial popup
     * @param isShowing : Visibility status
     */
    void setEndCallPopupIsShowing(boolean isShowing);

    /**
     * @brief Sets the visibility status of end call and dial popup
     * @return  boolean : Visibility status
     */
    boolean getEndCallPopupIsShowing();

    /**
     * @brief Close End and Dial popup
     */
    void dismissEndAndDialPopup();

    /**
     * @brief Method used to show end call popup.
     * @param context : Instance of Context.
     * @param calldata : Instance of call data
     * @param phoneNumber : phone number.
     * @param deviceId : device id.
     */
    void showCallEndPopup(Context context, CallData calldata, String phoneNumber, String deviceId);

    /**
     * @brief Method is used to get call duration
     * @return String : call duration
     */
    String getCallDuration();

    /**
     * @brief Method is used to set call duration
     * @pararm duration : call duration
     */
    void setCallDuration(String duration);

    /**
     * @brief Method used for checking whether the contact is already
     *        marked favorite for the device.
     * @param groupPosition : Position of contact.
     * @param childPosition : Position of the contact Number.
     * @param deviceId : Device id of the connected phone.
     * @return boolean : Return True if contact already marked Favorite
     *                   for the given device else False
     */
    boolean checkIsFavoriteContact(int groupPosition, int childPosition, String deviceId);

    /**
     * @brief Method to add favorite contact to the device.
     * @param favoriteContactData : Details of the contact.
     * @return boolean : TRUE if add favorite possible, FALSE if max count reached
     */
    boolean addFavoriteContact(FavoriteContactData favoriteContactData);

    /**
     * @brief Method used for getting the timer status of call end screen
     * @return boolean : Timer status of call end screen
     */
    boolean getTimerRunningStatus();

    /**
     * @brief Method used for getting the timer status of call screen
     * @return boolean : Timer status of call screen
     */
    boolean getEndTimerRunningStatus();

    /**
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    void removeFavoriteContact(FavoriteContactData favoriteContactData);

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device
     */
    void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData);

    /**
     * @brief Method for terminating car play call.
     * @param touchEvent : touch event.
     */
    void terminateCarPlayCall(int touchEvent);

    /**
     * @brief Method for mic mute car play call.
     * @param touchEvent : touch event.
     */
    void muteCarPlayCall(int touchEvent);

    /**
     * @brief Method to unhold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    void unHoldCarPlayCall(CallData mCallData, int touchEvent);

    /**
     * @brief Method to hold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    void holdCarPlayCall(CallData mCallData, int touchEvent);

    /**

     * @brief Function used to send the call terminate request to service.
     * @param callData : object of CallData class for the end call
     * @param selectedPhoneNumber : Selected phone number
     * @param selectedDeviceId : Selected device id for new call
     */
    void terminateAllCalls(CallData callData, String selectedPhoneNumber, String selectedDeviceId);

    /**
     * @brief Method used for checking whether the incoming call is available or not
     * @return boolean : TRUE if incoming call available, FALSE otherwise
     */
    boolean isIncomingCallAvailable();

    /**
     * @breif Method to notify call screen status to service
     * @param screenTransitionStatus : Call screen status for carlife
     */
    void checkAndNotifyCallScreenShowStatusToService(boolean
            screenTransitionStatus);

    /**
     * @brief Function used to get current call list from service.
     * @return List&lt;CallData&gt; : Call details Model object
     */
    List<CallData> getCurrentCallsFromMap();

    interface ICallStatusChange {
        /**
         * @brief Function used to notify the call status changes.
         * @param callDataList : Contains the call detail list
         */
        void callStatusChanged(List<CallData> callDataList);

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
         * @brief This method used to notify the mute status changes.
         * @param micMuteStatus : mic mute status.
         */
        void callMuteStatusChanged(int micMuteStatus);

        /**
         * @brief Function used to remove the multi call screen.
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

        /**
         * @brief Function used to get current call list from service.
         * @return List&lt;CallData&gt; : Call details Model object
         */
        List<CallData> getCurrentCallsFromMap();
    }
}
