/**
 * @file        PreviousConnectionData.java
 * @brief       Class to store previous connection data
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * Class handles all previous connection related data.
 */
public class PreviousConnectionData {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Instance to store device id
     */
    private String mPreviousDeviceId;

    /**
     * Instance to store previous device id
     */
    private String mPreviousHfpDeviceId;

    /**
     * Instance to store previous device id
     */
    private String mPreviousA2dpDeviceId;

    /**
     * Instance to store previous profile
     */
    private int mPreviousProfile;

    /**
     * Instance to store previous A2dp profile
     */
    private int mPreviousA2dpProfile;

    /**
     * Instance to store previous device id
     */
    private int mPreviousStatus;

    /**
     * Instance to store hfp when adeed to the queue
     */
    private boolean mIsHfpInQueue;

    /**
     * Instance to store hfp when adeed to the queue
     */
    private boolean mIsA2dpInQueue;

    /**
     * Instance to store hfp after disconnection
     */
    private boolean mIsHfpConnected = false;

    /**
     * Instance to store A2dp after disconnection
     */
    private boolean mIsA2dpConnected = false;

    /**
     * Variable to store A2dp connected deviceId
     */
    private String mA2dpDeviceId;

    /**
     * Instance to store HFP connected device id
     */
    private String mHfpDeviceId;

    /**
     * @brief Default constructor
     */
    public PreviousConnectionData() {
        this.mPreviousDeviceId = DeviceConstants.STRING_EMPTY;
        this.mPreviousHfpDeviceId = DeviceConstants.STRING_EMPTY;
        this.mPreviousA2dpDeviceId = DeviceConstants.STRING_EMPTY;
        this.mPreviousProfile = DeviceConstants.FUNCTION_INVALID;
        this.mPreviousA2dpProfile = DeviceConstants.FUNCTION_INVALID;
        this.mPreviousStatus = DeviceConstants.FUNCTION_INVALID;
        this.mIsHfpInQueue = false;
        this.mIsA2dpInQueue = false;
        this.mIsHfpConnected = false;
        this.mIsA2dpConnected = false;
        this.mA2dpDeviceId = DeviceConstants.STRING_EMPTY;
        this.mHfpDeviceId = DeviceConstants.STRING_EMPTY;
    }

    /**
     * @brief getter method to get previous connection status
     * @return int : Previous connection status of A2dp will be returned
     */
    public int getPreviousA2dpProfile() {
        return mPreviousA2dpProfile;
    }

    /**
     * @brief setter method to set previous A2dp status
     * @param  mPreviousA2dpProfile : Previous A2dp profile
     */
    public void setPreviousA2dpProfile(int mPreviousA2dpProfile) {
        this.mPreviousA2dpProfile = mPreviousA2dpProfile;
    }

    /**
     * @brief getter method to get hfp status when added to queue
     * @return boolean : hfp connection status will be returned
     */
    public boolean isHfpInQueue() {
        return mIsHfpInQueue;
    }

    /**
     * @brief setter method to set hfp status when hfp added to queue
     * @param mIsHfpInQueue : hfp status when hfp added to queue
     */
    public void setIsHfpInQueue(boolean mIsHfpInQueue) {
        this.mIsHfpInQueue = mIsHfpInQueue;
    }

    /**
     * @brief getter method to get hfp conn status after previous conn lost
     * @return boolean : true when hfp connects after disconnection else false
     */
    public boolean isHfpConnected() {
        return mIsHfpConnected;
    }

    /**
     * @brief setter method to set hfp connection status when prev conn lost
     * @param hfpConnected : hfp connection status when prev conn lost
     */
    public void setHfpConnected(boolean hfpConnected) {
        mIsHfpConnected = hfpConnected;
    }

    /**
     * @brief getter method to get A2dp conn status after previous conn lost
     * @return  boolean : true when A2dp connects after disconnection else false
     */
    public boolean isA2dpConnected() {
        return mIsA2dpConnected;
    }

    /**
     * @brief setter method to set a2dp connection status when prev conn lost
     * @param a2dpConnected : a2dp connection status when prev conn lost
     */
    public void setA2dpConnected(boolean a2dpConnected) {
        mIsA2dpConnected = a2dpConnected;
        sLogUtility.info(DeviceManagerServiceLogIds.PCD_SET_A2DP_CONNECT_STATUS, mIsA2dpConnected);
    }

    /**
     * @brief setter method to set a2dp connected device Id
     * @param deviceId : device Id of A2dp connected profile
     */
    public void setA2dpDeviceId(String deviceId) {
        mA2dpDeviceId = deviceId;
        if (mA2dpDeviceId != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.PCD_SET_A2DP_DEV_ID, mA2dpDeviceId);
        }
    }

    /**
     * @brief getter method to get a2dp connected device Id
     * @return mA2dpDeviceId : device Id of A2dp connected profile will be returned
     */
    public String getA2dpDeviceId() {
        return mA2dpDeviceId;
    }

    /**
     * @brief Setter method to set previous device id
     * @param deviceId : Device id as string
     */
    public void setPreviousDeviceId(String deviceId) {
        mPreviousDeviceId = deviceId;
    }

    /**
     * @brief Setter method to set previous connection status
     * @param status : status as integer
     */
    public void setPreviousStatus(int status) {
        mPreviousStatus = status;
    }

    /**
     * @brief Setter method to set previous profile
     * @param profile : profile as integer
     */
    public void setPreviousProfile(int profile) {
        mPreviousProfile = profile;
    }

    /**
     * @brief Getter method to get device id
     * @return String : device id will be returned
     */
    public String getPreviousDeviceId() {
        return mPreviousDeviceId;
    }

    /**
     * @brief Getter method to get previous profile
     * @return int : Previous profile of hfp will be returned
     */
    public int getPreviousProfile() {
        return mPreviousProfile;
    }

    /**
     * @brief getter method to get previous connection status
     * @return int : Previous connection status will be returned
     */
    public int getPreviousStatus() {
        return mPreviousStatus;
    }

    /**
     * @brief Setter method to set connected HFP device id
     * @param hfpConnectedId : Device id as string
     */
    public void setHfpConnectedId(String hfpConnectedId) {
        this.mHfpDeviceId = hfpConnectedId;
    }

    /**
     * @brief getter method to get connected HFP connection status
     * @return String : return string.
     */
    public String getHfpDeviceId() {
        return this.mHfpDeviceId;
    }

    /**
     * @brief getter method to get hfp status when added to queue
     * @return boolean : a2dp connection status will be returned
     */
    public boolean isA2dpInQueue() {
        return mIsA2dpInQueue;
    }

    /**
     * @brief setter method to set hfp status when a2dp added to queue
     * @param isA2dpInQueue : hfp status when hfp added to queue
     */
    public void setIsA2dpInQueue(boolean isA2dpInQueue) {
        this.mIsA2dpInQueue = isA2dpInQueue;
    }

    /**
     * @brief getter method to get disconnected HFP device id
     * @return String : return string.
     */
    public String getPreviousHfpDeviceId() {
        return mPreviousHfpDeviceId;
    }

    /**
     * @brief setter method to set disconnected HFp device id
     * @param previousHfpDeviceId : hfp status when hfp added to queue
     */
    public void setPreviousHfpDeviceId(String previousHfpDeviceId) {
        this.mPreviousHfpDeviceId = previousHfpDeviceId;
    }


    /**
     * @brief getter method to get disconnected HFP device id
     * @return String : return string.
     */
    public String getPreviousA2dpDeviceId() {
        return this.mPreviousA2dpDeviceId;
    }

    /**
     * @brief setter method to set disconnected A2dp device id
     * @param previousA2dpDeviceId : hfp status when hfp added to queue
     */
    public void setPreviousA2dpDeviceId(String previousA2dpDeviceId) {
        this.mPreviousA2dpDeviceId = previousA2dpDeviceId;
    }

    /**
     * @brief Method to get the previous device id
     * @param profile : represents the profile
     * @return Sting : return the device address.
     */
    public String getPrvDisconnectedId(int profile) {
        TraceLog.entryLog();
        String deviceId = DeviceConstants.STRING_EMPTY;
        if (profile == DeviceConstants.PROFILE_HFP) {
            deviceId = getPreviousHfpDeviceId();
        } else if (profile == DeviceConstants.PROFILE_A2DP) {
            deviceId = getPreviousA2dpDeviceId();
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Method to print previous connection details
     * @return String : represents the string data
     */
    public String printData() {
        return "mPDId " + mPreviousDeviceId
                + ", mPH : " + mPreviousHfpDeviceId
                + ", mPA : " + mPreviousA2dpDeviceId
                + ", mPHP : " + mPreviousProfile
                + ", mPAP : " + mPreviousA2dpProfile
                + ", mPS : " + mPreviousStatus
                + ", mIHQ : " + mIsHfpInQueue
                + ", mIAQ : " + mIsA2dpInQueue
                + ", mIHC : " + mIsHfpConnected
                + ", mIAC : " + mIsA2dpConnected
                + ", mAD : " + mA2dpDeviceId
                + ", mHD : " + mHfpDeviceId;
    }
}
