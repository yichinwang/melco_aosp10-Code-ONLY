/**
 * @file        PhoneData.java
 * @brief       This file is used get the device connection information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief This class is used get the device connection information.
 */
public class PhoneData {

    /**
     * Device connection status
     */
    private int mDeviceConnectionStatus;

    /**
     * Pairing request code
     */
    private int mDevicePairRequestCode;

    /**
     * Connected device data details
     */
    private DeviceData mDeviceData;

    /**
     * Connected device id.
     */
    private String mDeviceId = "";

    /**
     * Profile type.
     */
    private int mProfileType;

    /**
     * Active call audio transfer state
     */
    private int mState;

    /**
     * Active call Id
     */
    private int mCallId;

    /**
     * Active call duration
     */
    private long mCallDuration;

    /**
     * Global DND status
     */
    private boolean mDndStatus;

    /**
     * Multi phone support status
     */
    private boolean mMultiPhoneStatus;

    /**
     * Represents the contacts list size.
     */
    private int mContactsListSize;

    /**
     * Represents the recents list size.
     */
    private int mRecentsListSize;

    /**
     * Device Profile status
     */
    private int mProfileStatus = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Represents the search text.
     */
    private String mSearchText;

    /**
     * Represents the search type.
     */
    private int mSearchType;

    /**
     * Represents the search result count.
     */
    private int mSearchResultCount;

    /**
     * Represents the download state.
     */
    private int mDownloadState;

    /**
     *True if deleted device is least used device otherwise false
     */
    private boolean mIsLeastUsedDevice;

    /**
     * Represents the intent
     */
    private Intent mIntent;

    /**
     * Represents the context
     */
    private Context mContext;

    /**
     * @brief Constructor of PhoneData class
     *
     */
    public PhoneData() {

        // Empty constructor to hide the implicit public one(SonarQube).
    }

    /**
     * @brief Method is used to get the device details.
     * @return DeviceData : Device details.
     */
    public DeviceData getDeviceData() {
        return mDeviceData;
    }

    /**
     * @brief Method is used to get the device connection status.
     * @return int : Connection status.
     */
    public int getDeviceConnectionStatus() {
        return mDeviceConnectionStatus;
    }

    /**
     * @brief Method is used to get the device pair request code.
     * @return int : Returns the SSP pair-code.
     */
    public int getPairRequestCode() {
        return mDevicePairRequestCode;
    }

    /**
     * @brief Method is used to get the audio transfer state.
     * @return String : Audio transfer state.
     */
    public int getAudioState() {
        return mState;
    }

    /**
     * @brief Method is used to get the device id.
     * @return String : Returns the device id.
     */
    public @NonNull String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief Method is used to get the call id.
     * @return int : Returns the call id.
     */
    public int getCallId() {
        return mCallId;
    }

    /**
     * @brief Method is used to get the call duration.
     * @return long : Returns the call duration.
     */
    public long getCallDuration() {
        return mCallDuration;
    }

    /**
     * @brief Method is used to get the global DND status.
     * @return boolean : Returns the global DND status.
     */
    public boolean getGlobalDndStatus() {
        return mDndStatus;
    }

    /**
     * @brief Method is used to get the multi phone status.
     * @return boolean : Returns the multi phone status.
     */
    public boolean getMultiPhoneStatus() {
        return mMultiPhoneStatus;
    }

    /**
     * @brief Method is used to get the profile status.
     * @return int : Returns the profile status.
     */
    public @NonNull int getProfileStatus() {
        return mProfileStatus;
    }

    /**
     * @brief Method is used to get the profile type.
     * @return int : Returns the profile type.
     */
    public int getProfileType() {
        return mProfileType;
    }

    /**
     * @brief Method for storing paired device details
     * @param status : Device connection status
     * @param deviceData : Device data
     */
    public void setPairingDetails(int status, DeviceData deviceData) {
        mDeviceConnectionStatus = status;
        mDeviceData = deviceData;
    }

    /**
     * @brief Method for storing pairing request device details
     * @param pairCode : SSP pair-code from service.
     * @param deviceData : Device data
     */
    public void setPairingRequestDetails(int pairCode, DeviceData deviceData) {
        mDevicePairRequestCode = pairCode;
        mDeviceData = deviceData;
    }

    /**
     * @brief Method used for getting contacts list size.
     * @return int : Returns the contacts list size.
     */
    public int getContactsListSize() {
        return mContactsListSize;
    }

    /**
     * @brief Method used for getting recents list size.
     * @return int : Returns the recents list size.
     */
    public int getRecentsListSize() {
        return mRecentsListSize;
    }

    /**
     * @brief Method for storing call mute details
     * @param deviceId : Device id.
     * @param state : Audio transfer state.
     */
    public void setCallAudioTransferDetails(String deviceId, int state) {
        mState = state;
        mDeviceId = deviceId;
    }

    /**
     * @brief Method for storing call duration details
     * @param callId : Call id.
     * @param duration : Call duration.
     */
    public void setCallDurationDetails(int callId, long duration) {
        mCallId = callId;
        mCallDuration = duration;
    }

    /**
     * @brief Method for storing global DND status
     * @param status : Global DND status
     */
    public void setGlobalDndStatus(boolean status) {
        mDndStatus = status;
    }

    /**
     * @brief Method for storing multi phone support status
     * @param status : status of multi phone support
     */
    public void setMultiPhoneSupportStatus(boolean status) {
        mMultiPhoneStatus = status;
    }

    /**
     * @brief Method for storing contacts list.
     * @param deviceId : Represents the device id.
     * @param contactsListSize : Represents the contacts list size.
     */
    public void setContactsListDetails(String deviceId, int contactsListSize) {
        mDeviceId = deviceId;
        mContactsListSize = contactsListSize;
    }

    /**
     * @brief Method for storing recents list.
     * @param deviceId : Represents the device id.
     * @param recentsListSize : Represents the recents list size.
     */
    public void setRecentsListDetails(String deviceId, int recentsListSize) {
        mDeviceId = deviceId;
        mRecentsListSize = recentsListSize;
    }

    /**
     * @brief Method for storing profile status and type of particular device.
     * @param deviceId : Represents the device id.
     * @param profileType : Represents the profile type.
     * @param profileStatus : Represents the profile status.
     */
    public void setProfileStatus(@NonNull String deviceId, int profileType,
                                 @NonNull int profileStatus) {
        mProfileType = profileType;
        mDeviceId = deviceId;
        mProfileStatus = profileStatus;
    }

    /**
     * @brief Method used to set deleted device details
     * @param deviceId : Device address
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device
     */
    public void setDeletedDeviceDetails(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        mDeviceId = deviceId;
        mIsLeastUsedDevice = isLeastUsedDevice;
        mDeviceData = deviceData;

    }

    /**
     * @brief Method for notifying search finished status.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     * @param searchType : Represents the search type.
     */
    public void setSearchDetails(String deviceId, String searchText, int searchResultCount,
                                 int searchType) {
        mDeviceId = deviceId;
        mSearchText = searchText;
        mSearchResultCount = searchResultCount;
        mSearchType = searchType;
    }

    /**
     * @brief Method used for getting the search text.
     * @return String : Returns the search text.
     */
    public String getSearchText() {
        return mSearchText;
    }

    /**
     * @brief Method used for getting the search result count.
     * @return int : Returns the search result count.
     */
    public int getSearchResultCount() {
        return mSearchResultCount;
    }

    /**
     * @brief Method used for getting the search type.
     * @return int : Returns the search type.
     */
    public int getSearchType() {
        return mSearchType;
    }

    /**
     * @brief Method used get least used device status
     * @return boolean : True if deleted device is least used device otherwise false
     */
    public boolean getLeastUsedDevice() {
        return mIsLeastUsedDevice;
    }

    /**
     * @brief Method used for setting download state.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    public void setDownloadState(String deviceId, int downloadState) {
        mDeviceId = deviceId;
        mDownloadState = downloadState;
    }

    /**
     * @brief Method used for getting the download state.
     * @return int : Returns the download state.
     */
    public int getDownloadState() {
        return mDownloadState;
    }

    /**
     * @brief Method used to store the phone broadcast receiver data.
     * @param context : Context of the using class.
     * @param intent : Intent received from the broadcast.
     */
    public void setPhoneBroadcastReceiverData(Context context, Intent intent) {
        mContext = context;
        mIntent = intent;
    }

    /**
     * @brief Method used for getting the context of phone broadcast receiver.
     * @return Context : Returns the stored context data.
     */
    public Context getContextPhoneBroadcastReceiver() {
        return mContext;
    }

    /**
     * @brief Method used for getting the intent of phone broadcast receiver.
     * @return Intent : Returns the stored intent data.
     */
    public Intent getIntentPhoneBroadcastReceiver() {
        return mIntent;
    }
}
