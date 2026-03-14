/**
 * @file        MediaPopupInfo.java
 * @brief       This class is responsible for storing popup properties.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;

/**
 * @brief Class for storing popup properties.
 */
public class MediaPopupInfo {

    /**
     * Member variable to store popup Id.
     */
    private int mPopupId;

    /**
     * Member variable to store popup type.
     */
    private int mPopupType;

    /**
     * Member variable to store popup title.
     */
    private String mPopupTitle;

    /**
     * Member variable to store popup message.
     */
    private String mPopupMessage;

    /**
     * Member variable to store timeout.
     */
    private int mTimeout;

    /**
     * Member variable to store closeable button available status.
     */
    private int mCloseableStatus;

    /**
     * Member variable to store buttons related text.
     */
    private String[] mButtonText;

    /**
     * Member variable to store source list.
     */
    private int[] mSourceList;

    /**
     * Member variable to store priority for popup.
     */
    private int mPriority;

    /**
     * Member variable to hold instance of MediaMetaData.
     */
    private MediaMetaData mMediaMetaData;

    /**
     * Member variable to hold deviceType.
     */
    private int mDeviceType;

    /**
     * Member variable to hold projection type.
     */
    private int mProjectionType;

    /**
     * @brief Constructor for this class
     *
     * @param popupId : popup ID
     * @param popupType : popup type
     * @param popupTitle : popup title
     * @param popupMessage : popup message
     * @param timeout : popup timeout
     * @param closeableStatus : closeable button status
     * @param buttonText : button text
     * @param priority : priority
     * @param sourceList : source list
     * @param deviceType : deviceType
     * @param projectionType : projection type
     */
    public MediaPopupInfo(int popupId, int popupType, String popupTitle, String popupMessage,
                          int timeout, int closeableStatus, String[] buttonText, int priority,
                          int[] sourceList, int deviceType, int projectionType) {
        mPopupId = popupId;
        mPopupType = popupType;
        mPopupTitle = popupTitle;
        mPopupMessage = popupMessage;
        mTimeout = timeout;
        mCloseableStatus = closeableStatus;
        mButtonText = buttonText.clone();
        mPriority = priority;
        mSourceList = sourceList.clone();
        mDeviceType = deviceType;
        mProjectionType = projectionType;
    }

    /**
     * @brief Constructor for MediaPopupInfo
     */
    public MediaPopupInfo(){
    }

    /**
     * @brief to get popup id
     * @return int : popup id
     */
    public int getPopupId() {
        return mPopupId;
    }

    /**
     * @brief to set popup id
     * @param popupId : popup id
     */
    public void setPopupId(int popupId) {
        mPopupId = popupId;
    }

    /**
     * @brief to get popup type
     * @return int : popup type
     */
    public int getPopupType() {
        return mPopupType;
    }

    /**
     * @brief to set popup type
     * @param popupType : popup type
     */
    public void setPopupType(int popupType) {
        mPopupType = popupType;
    }

    /**
     * @brief to get popup title
     * @return String : popup title
     */
    public String getPopupTitle() {
        return mPopupTitle;
    }

    /**
     * @brief to set popup title
     * @param popupTitle : popup title
     */
    public void setPopupTitle(String popupTitle) {
        mPopupTitle = popupTitle;
    }

    /**
     * @brief to get popup message
     * @return String : popup message
     */
    public String getPopupMessage() {
        return mPopupMessage;
    }

    /**
     * @brief to set popup message
     * @param popupMessage : popup message
     */
    public void setPopupMessage(String popupMessage) {
        mPopupMessage = popupMessage;
    }

    /**
     * @brief to get popup timeout
     * @return int : popup timeout
     */
    public int getTimeout() {
        return mTimeout;
    }

    /**
     * @brief to set popup timeout
     * @param timeout : popup timeout
     */
    public void setTimeout(int timeout) {
        mTimeout = timeout;
    }

    /**
     * @brief to get closing status
     * @return int : closing status
     */
    public int getCloseableStatus() {
        return mCloseableStatus;
    }

    /**
     * @brief to set closing status
     * @param closeableStatus : closing status
     */
    public void setCloseableStatus(int closeableStatus) {
        mCloseableStatus = closeableStatus;
    }

    /**
     * @brief to set button text
     * @return String[] : button texts in an array
     */
    public String[] getButtonText() {
        return mButtonText.clone();
    }

    /**
     * @brief to get button texts
     * @param mButtonText : button texts
     */
    public void setButtonText(String[] mButtonText) {
        this.mButtonText = mButtonText.clone();
    }

    /**
     * @brief to get priority
     * @return int : priority
     */
    public int getPriority() {
        return mPriority;
    }

    /**
     * @brief to set priority
     * @param priority : priority
     */
    public void setPriority(int priority) {
        mPriority = priority;
    }

    /**
     * @brief to get MediaMetadata
     */
    public MediaMetaData getMediaMetaData() {
        return mMediaMetaData;
    }

    /**
     * @brief to set MediaMetadata
     * @param mMediaMetaData : MediaMetaData
     */
    public void setMediaMetaData(MediaMetaData mMediaMetaData) {
        this.mMediaMetaData = mMediaMetaData;
    }

    /**
     * @brief to get source list
     * @return int[] : sourceList
     */
    public int[] getRecentList() {
        return mSourceList.clone();
    }

    /**
     * @brief to set Source list
     * @param sourceList : source list
     */
    public void setRecentSourceList(int[] sourceList) {
        mSourceList = sourceList.clone();
    }

    /**
     * @brief to get device type
     * @return int : deviceType
     */
    public int getDeviceType() {
        return mDeviceType;
    }

    /**
     * @brief to set device type
     * @param deviceType : int
     */
    public void setDeviceType(int deviceType) {
        mDeviceType = deviceType;
    }

    /**
     * @brief to get projection Type
     * @return int : projectionType
     */
    public int getProjectionType() {
        return mProjectionType;
    }

    /**
     * @brief to set device type
     * @param projectionType : int
     */
    public void setProjectionType(int projectionType) {
        mProjectionType = projectionType;
    }
}
