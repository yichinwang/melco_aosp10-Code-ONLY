/**
 * @file        PortDeviceDetailsOfMtp.java
 * @brief       This class is used to store device port related information of a connected device
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

/**
 *@bref This class is for storing device related information
 */
public class PortDeviceDetailsOfMtp {

    /**
     * Variable to store source type
     */
    private int mSourceType;
    /**
     * Variable to store port number
     */
    private String mPortNumber;
    /**
     * Variable to store device id
     */
    private String mDeviceId;
    /**
     * Variable to store device connection status
     */
    private boolean mDeviceConnected;
    /**
     * Variable to store scn status
     */
    private boolean mScanCompleted;
    /**
     * Variable to store play back started status
     */
    private boolean mPlayBackStarted;

    /**
     * Variable to store the status of subscribe for ROOT for this device
     */
    private boolean mSubscribedForRoot;

    /**
     * Member variable for keeping the status of mtp playable file found notification.
     */
    private boolean mPlayableFilesFound = false;

    /**
     * Member variable for keeping the status of mtp resume playback
     */
    private boolean mResumePlaybackFailed = false;

    /**
     * @brief Method to get source type
     * @return int: source type
     */
    public int getSourceType() {
        return mSourceType;
    }

    /**
     * @brief Method to set source type
     * @param sourceType : source type
     */
    public void setSourceType(int sourceType) {
        mSourceType = sourceType;
    }

    /**
     * @brief Method to get port number
     * @return String: port number
     */
    public String getPortNumber() {
        return mPortNumber;
    }

    /**
     * @brief Method to set port number
     * @param portNumber : port number
     */
    public void setPortNumber(String portNumber) {
        mPortNumber = portNumber;
    }

    /**
     * @brief Method to get device id
     * @return String: device id
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief Method to set device id
     * @param deviceId : device id
     */
    public void setDeviceId(String deviceId) {
        mDeviceId = deviceId;
    }

    /**
     * @brief Method to get device connection status
     * @return boolean : connection status
     */
    public boolean isDeviceConnected() {
        return mDeviceConnected;
    }

    /**
     *  @brief Method to set connection status
     * @param deviceConnected : device connection status
     */
    public void setDeviceConnected(boolean deviceConnected) {
        mDeviceConnected = deviceConnected;
    }

    /**
     * @brief Method to get device scan status
     * @return boolean : scan status
     */
    public boolean isScanCompleted() {
        return mScanCompleted;
    }

    /**
     * @brief Method to set scan status
     * @param scanCompleted : scan completion status
     */
    public void setScanCompleted(boolean scanCompleted) {
        mScanCompleted = scanCompleted;
    }

    /**
     * @brief Method to get play back status
     * @return boolean: play back status
     */
    public boolean isPlayBackStarted() {
        return mPlayBackStarted;
    }

    /**
     * @brief Method to set play back status
     * @param playBackStarted : playback status
     */
    public void setPlayBackStarted(boolean playBackStarted) {
        mPlayBackStarted = playBackStarted;
    }

    /**
     * @brief Method to get subscribed for ROOT status
     * @return boolean: subscribed for ROOT status
     */
    public boolean isSubscribedForRoot() {
        return mSubscribedForRoot;
    }

    /**
     * @brief Method to set subscribed for ROOT status
     * @param subscribedForRoot : subscribed for ROOT status
     */
    public void setSubscribedForRoot(boolean subscribedForRoot) {
        mSubscribedForRoot = subscribedForRoot;
    }

    /**
     * @brief Method to get Playable Files Found status
     * @return boolean: Playable Files Found
     */
    public boolean isPlayableFilesFound() {
        return mPlayableFilesFound;
    }

    /**
     * @brief Method to set Playable Files Found status
     * @param playableFilesFound : Playable Files Found status
     */
    public void setPlayableFilesFound(boolean playableFilesFound) {
        mPlayableFilesFound = playableFilesFound;
    }

    /**
     * @brief Method to get ResumePlaybackFailed status
     * @return boolean: Resume Playback Failed status
     */
    public boolean isResumePlaybackFailed() {
        return mResumePlaybackFailed;
    }

    /**
     * @brief Method to set ResumePlaybackFailed status
     * @param resumePlaybackFailed : Resume Playback Failed status
     */
    public void setResumePlaybackFailed(boolean resumePlaybackFailed) {
        mResumePlaybackFailed = resumePlaybackFailed;
    }
}
