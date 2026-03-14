/**
 * @file        ICallDetailsPresenter.java
 * @brief       Interface class to update Call Details from presenter to views.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import java.util.List;

/**
 * @brief This is an Interface presenter class used to get call details from presenter to
 *        views.
 */
public interface ICallDetailsPresenter {
    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Function used to send dial request to service.
     * @param phoneNumber : Contains the number to be dialed
     * @param deviceId : Contains the bluetooth device address
     */
    void dial(String phoneNumber, String deviceId);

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
     * @brief Overridden function used to get the dial feature status.
     * @return boolean : Return the dial feature status.
     *                   If dial feature enable then return true otherwise false.
     */
    boolean isDialFeatureEnable();

    /**
     * @brief Overridden function used to get incoming call available details.
     * @return boolean : Return true if incoming call available otherwise false
     */
    boolean isIncomingCallAvailableOnAnyPhone();

    /**
     * @brief Function used to send the call terminate request to service.
     * @param callData : object of CallData class for the call
     */
    void terminateCall(CallData callData);

    /**
     * @brief The function is to add the view.
     * @param callDetailsView : View class reference
     */
    void addView(ICallDetailsView callDetailsView);

    /**
     * @brief The function is to remove the view.
     * @param callDetailsView : View class object to be removed
     */
    void removeView(ICallDetailsView callDetailsView);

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
     * @brief The function is to close PU0047 popup.
     */
    void closePU0047Popup();

    /**
     * @brief Function used to play DTMF tone.
     * @param callData : Contains call information
     * @param digit : The digit corresponding to the tone.
     */
    void playDtmfTone(CallData callData, char digit);

    /**
     * @brief Function used for checking call available on two phones.
     * @param callList : Contains the call detail list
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
     * @param callData : call data.
     */
    void setEndCallDialPopupCurrentCall(CallData callData);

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

    /* @brief Method used to show end call popup.
     * @param context : Instance of Context.
     * @param calldata : Instance of call data
     * @param phoneNumber : phone number.
     * @param deviceId : device id.
     */
    void showCallEndPopup(Context context, CallData calldata, String phoneNumber, String deviceId);

    /**
     * @brief Function used to send the call terminate request to service.
     * @param callData : object of CallData class for the end call
     * @param selectedPhoneNumber : Selected phone number
     * @param selectedDeviceId : Selected device id for new call
     */
    void terminateAllCalls(CallData callData, String selectedPhoneNumber, String selectedDeviceId);

    /**
     * @brief Method is used to dial a number.
     * @param context : Instance of context.
     * @param deviceId : device id.
     * @param dialNumber : dial number.
     */
    void processDial(Context context, String deviceId, String dialNumber);

    /**
     * @brief Method is used to dial a number.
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
     * @brief Method to remove favorite contact of the device.
     * @param favoriteContactData : Details of the contact.
     */
    void removeFavoriteContact(FavoriteContactData favoriteContactData);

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
     * @brief Method to hold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    void unHoldCarPlayCall(CallData mCallData, int touchEvent);

    /**
     * @brief Method to unhold carplay call.
     * @param mCallData : call details.
     * @param touchEvent : touch event.
     */
    void holdCarPlayCall(CallData mCallData, int touchEvent);

    /**
     * @brief Method used for checking whether the incoming call is available or not
     * @return boolean : TRUE if incoming call available, FALSE otherwise
     */
    boolean isIncomingCallAvailable();

    /**
     * @brief Method used to set the incoming call display status
     * @param status : Display Status for the same.
     */
    void setIncomingCallDisplayStatus(int status);

    /**
     * @brief Method used to get the incoming call display status
     * @return int : represents the display status. 0-show/1-remain/2-dispose
     */
    int getIncomingCallDisplayStatus();

    /**
     * @brief Method to get call fragment active status.
     * @return : active status.
     */
    boolean getActiveStatus();

    /**
     * @brief Method to set call fragment active status.
     * @param mIsActive : active status.
     */
    void setActiveStatus(boolean mIsActive);

    /**
     * @brief Method to set callId to check mic mute status.
     * @param callId : incoming call id.
     */
    void setIncomingCallId(int callId);

    /**
     * @brief Method to set callId to check mic mute status.
     * @return int : incoming call id.
     */
    int getIncomingCallId();

    /**
     * @breif Method to notify call screen status to service
     * @param screenTransitionStatus : Call screen status for carlife
     */
    void checkAndNotifyCallScreenShowStatusToService(boolean
            screenTransitionStatus);

    /**
     * @breif Method to check whether active call is in progress
     * @return Boolean : returns true, if active call is in progress.
     */
    boolean checkActiveCallIsInProgress();

    /**
     * @breif Method to set theme change in incoming call
     * @param themeChange : Theme change status.
     */
    void setThemeChangeStatus(Boolean themeChange);

    /**
     * @breif Method to get theme change in incoming call
     * @return Boolean : Theme change status.
     */
    boolean getThemeChangeStatus();

    /**
     * @brief Method to check whether Replace popup need to show during pairing
     */
    void checkForReplacePopupDuringPairing();
}
