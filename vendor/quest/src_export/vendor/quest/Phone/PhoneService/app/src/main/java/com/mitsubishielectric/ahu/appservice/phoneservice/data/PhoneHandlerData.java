/**
 * @file        PhoneHandlerData.java
 * @brief       This file is used get and set the callbacks related information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.net.Uri;
import android.os.Bundle;
import android.telecom.Call;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;

/**
 * @brief This class is used get and set the callbacks related information.
 */
public class PhoneHandlerData {

    /**
     * Represents the SourceId.
     */
    private int mSourceId;

    /**
     * Represents the InterruptCallback.
     */
    private PhoneAudioManager.InterruptCallback mInterruptCallback;

    /**
     * Represents the phone URI to for the call.
     */
    private Uri mPhoneUri;

    /**
     * Represents bundle extras to place a call.
     */
    private Bundle mDialExtras;

    /**
     * Represents incoming call data
     */
    private Call mIncomingCall;

    /**
     * Represents incoming call acceptance mode
     */
    private int mAcceptVideoState;

    /**
     * Represents parent call
     */
    private Call mParentCall;

    /**
     * Represents child call
     */
    private Call mChildCall;

    /**
     * Represents notification type for broadcast
     */
    private int mNotificationType;

    /**
     * Represents bundle extras for broadcast
     */
    private Bundle mNotificationBundle;

    /**
     * Represents index position of emergency number
     */
    private int mEmergencyType;

    /**
     * Represents emergency number to change
     */
    private String mNewEmergencyNumber;

    /**
     * Represents deviceId
     */
    private String mDeviceId;

    /**
     * Represents search text
     */
    private String mSearchText;

    /**
     * Represents the search type
     */
    private int mSearchType;

    /**
     * Represents connected devices status
     */
    private boolean mConnectedDevicesStatus;

    /**
     * @brief Constructor of PhoneData class
     */
    public PhoneHandlerData() {
        //Empty Constructor.
    }

    /**
     * @brief Method used for setting download state.
     * @param sourceId : Represents the source Id.
     * @param interruptCallback : Represents the interrupt Callback.
     */
    public void setStartStopInterrupt(int sourceId,
                                  PhoneAudioManager.InterruptCallback interruptCallback) {
        mSourceId = sourceId;
        mInterruptCallback = interruptCallback;
    }

    /**
     * @brief Method used for getting the usb port number.
     * @return int : Returns the reason.
     */
    public int getSourceId() {
        return mSourceId;
    }

    /**
     * @brief Method used for getting the usb port number.
     * @return int : Returns the reason.
     */
    public PhoneAudioManager.InterruptCallback getInterruptCallback() {
        return mInterruptCallback;
    }

    /**
     * @brief Method used for setting dial handling datas
     * @param phoneUri phoneuri contains the number to dial
     * @param extras bundle extras for dial
     */
    public void setDialHandleBundleExtras(Uri phoneUri, Bundle extras) {
        mPhoneUri = phoneUri;
        mDialExtras = extras;
    }

    /**
     * @brief Method used for setting datas related to accept an incoming call
     * @param call incoming call data
     * @param videoState video state for accepting the call
     */
    public void setAcceptIncomingCall(Call call, int videoState) {
        mIncomingCall = call;
        mAcceptVideoState = videoState;
    }

    /**
     * @brief Method used for setting conference call related datas
     * @param parentCall parent call data
     * @param childCall child call data
     */
    public void setConferenceCall(Call parentCall, Call childCall) {
        mParentCall = parentCall;
        mChildCall = childCall;
    }

    /**
     * @brief Method used to get the phone uri for dialing
     * @return phoneuri
     */
    public Uri getPhoneUri() {
        return mPhoneUri;
    }

    /**
     * @brief Method used to getdial extras
     * @return dial extra bundle
     */
    public Bundle getDialExtras() {
        return mDialExtras;
    }

    /**
     * @brief Method used to return incoming call details
     * @return incoming call data
     */
    public Call getIncomingCall() {
        return mIncomingCall;
    }

    /**
     * @brief Method used to get call accept video state
     * @return call accepting video state
     */
    public int getAcceptVideoState() {
        return mAcceptVideoState;
    }

    /**
     * @brief Method to get parent call data from conference call
     * @return parent call data
     */
    public Call getParentCall() {
        return mParentCall;
    }

    /**
     * @brief Method to get child call data from conference call
     * @return child call data
     */
    public Call getChildCall() {
        return mChildCall;
    }

    /**
     * @brief Method to get notification callback type
     * @return notification callback type
     */
    public int getNotificationType() {
        return mNotificationType;
    }

    /**
     * @brief Method to return notification callback bundle
     * @return notification callback bundle
     */
    public Bundle getNotificationBundle() {
        return mNotificationBundle;
    }

    /**
     * @brief Method to set notification callback type and bundle extras
     * @param notificationType notification callback type
     * @param bundle notification callback bundle
     */
    public void setCallbackDatas(int notificationType, Bundle bundle) {
        mNotificationBundle = bundle;
        mNotificationType = notificationType;
    }

    /**
     * @brief Method to set emergency number
     * @param type index of the emergency number to change
     * @param changeNumber new emergency number to change
     */
    public void setEmergencyNumbersData(int type, String changeNumber) {
        mEmergencyType = type;
        mNewEmergencyNumber = changeNumber;
    }

    /**
     * @brief Method to get index of emergency number to change
     * @return index of the emergency number to change
     */
    public int getEmergencyType() {
        return mEmergencyType;
    }

    /**
     * @brief Method to get new emergency number to change
     * @return new emergency number to change
     */
    public String getNewEmergencyNumber() {
        return mNewEmergencyNumber;
    }

    /**
     * @brief Method to request set contact search parameters
     * @param deviceId device Id
     * @param searchText search text
     * @param searchType search type
     */
    public void setRequestSearchData(String deviceId, String searchText, int searchType) {
        mDeviceId = deviceId;
        mSearchText = searchText;
        mSearchType = searchType;
    }

    /**
     * @brief Method to get search text
     * @return search text
     */
    public String getSearchText() {
        return mSearchText;
    }

    /**
     * @brief Method to get searchType
     * @return searchType
     */
    public int getSearchType() {
        return mSearchType;
    }

    /**
     * @brief Method to set user connected devices data
     * @param deviceId device id
     * @param status status
     */
    public void setUserConnectedDevicesData(String deviceId, boolean status) {
        mDeviceId = deviceId;
        mConnectedDevicesStatus = status;
    }

    /**
     * @brief Method to get connected devices status
     * @return connected devices status
     */
    public boolean getConnectedDevicesStatus() {
        return mConnectedDevicesStatus;
    }

    /**
     * @brief Method to get device id
     * @return device id
     */
    public String getDeviceId() {
        return mDeviceId;
    }
}