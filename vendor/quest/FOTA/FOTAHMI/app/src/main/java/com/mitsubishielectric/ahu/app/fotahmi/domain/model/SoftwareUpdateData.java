/**
 * @file      SoftwareUpdateData.java
 * @brief     This class is used to store software update related information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

/**
 * @brief This class is used to store software update related information.
 */
public class SoftwareUpdateData {

    /**
     * Software update country code
     */
    static int sCountryCode = 0;

    /**
     * Software update Ecall Value
     */
    static int sEcallValue = 0;

    /**
     * Software update fota locked state
     */
    static boolean sFotaLockedState = false;

    /**
     * Software update TimePicket context
     */
    static Context sTimePickerContext;

    /**
     * Type of the popup
     */
    int mPopupType = -1;

    /**
     * Instance of ExtPopupReqInfo.
     */
    ExtPopupReqInfo mPopupReqInfo;

    /**
     * Instance of ExtPopupNotificationListener
     */
    ExtPopupNotificationListener mPopupNotificationListener;

    /**
     * Software update phase
     */
    int mPhase = 0;

    /**
     * Software update same version
     */
    boolean mSameVersion = false;

    /**
     * Software update disclaimer time remaining
     */
    long mDisclaimerTimeRemaining = -1;

    /**
     * Software update count down
     */
    long mProgressTimeRemaining = -1;

    /**
     * Software update progress
     */
    int mProgress = -1;

    /**
     * Software update reboot timeout
     */
    int mTimeout = 0;

    /**
     * Software update details
     */
    String mUpdateDetails = "";

    /**
     * Software update error code
     */
    int mErrorCode = -1;

    /**
     * Software update picker type
     */
    int mPickerType = 0;

    /**
     * Software update error messages
     */
    String mErrorMessage = "";

    /**
     * Software update intent category
     */
    String mCategory = "";

    /**
     * @brief Default constructor.
     */
    public SoftwareUpdateData() {
    }

    /**
     * @param popupType                 : type of the popup
     * @param popupReqInfo              : Instance of ExtPopupReqInfo
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener
     * @brief Parameterized constructor for SoftwareUpdateData.
     */
    public SoftwareUpdateData(int popupType, ExtPopupReqInfo popupReqInfo,
                              ExtPopupNotificationListener popupNotificationListener) {
        this.mPopupType = popupType;
        this.mPopupReqInfo = popupReqInfo;
        this.mPopupNotificationListener = popupNotificationListener;
    }

    /**
     * @brief Method used to get error code
     * @return int : Error code
     */
    public int getErrorCode() {
        return mErrorCode;
    }

    /**
     * @brief Method used to set error code
     * @param  errorCode : Error code
     */
    public void setErrorCode(int errorCode) {
        this.mErrorCode = errorCode;
    }

    /**
     * @brief Method used to get error message
     * @return String : Error message
     */
    public String getErrorMessage() {
        return mErrorMessage;
    }


    /**
     * @brief Method used to get country code
     * @return int : Country code
     */
    public static int getCountryCode() {
        return sCountryCode;
    }

    /**
     * @brief Method used to set country code
     * @param  countryCode : Country Code
     */
    public static void setCountryCode(int countryCode) {
        sCountryCode = countryCode;
    }

    /**
     * @brief Method used to get country code
     * @return int : Ecall Value
     */
    public static int getEcallValue() {
        return sEcallValue;
    }

    /**
     * @brief Method used to set country code
     * @param  ecallValue : Ecall value
     */
    public static void setEcallValue(int ecallValue) {
        sEcallValue = ecallValue;
    }

    /**
     * @brief Method used to get TimePicker Context
     * @return context : TimePickerContext
     */
    public static Context getTimePickerContext() {
        return sTimePickerContext;
    }

    /**
     * @brief Method used to set TimePickerContext
     * @param  mContext : TimePickerContext
     */
    public static void setTimePickerContext(Context mContext) {
        sTimePickerContext = mContext;
    }

    /**
     * @brief Method used to check whether it is same version name
     * @return String : version name
     */
    public boolean isSameVersion() {
        return mSameVersion;
    }

    /**
     * @brief Method used to set version name
     */
    public void setSameVersion(boolean sameVersion) {
        this.mSameVersion = sameVersion;
    }

    /**
     * @brief Method used to check whether it is locked state
     * @return boolean : fota locked state
     */
    public static boolean isFotaLockedState() {
        return sFotaLockedState;
    }

    /**
     * @brief Method used to set fota lock state
     */
    public static void setFotaLockedState(boolean fotaLockedState) {
        sFotaLockedState = fotaLockedState;
    }

    /**
     * @brief Method used to get update progress time remaining
     */
    public long getProgressTimeRemaining() {
        return mProgressTimeRemaining;
    }

    /**
     * @brief Method used to set update progress time remaining
     * @param  progressTimeRemaining : time remaining
     */
    public void setProgressTimeRemaining(long progressTimeRemaining) {
        this.mProgressTimeRemaining = progressTimeRemaining;
    }

    /**
     * @brief Method used to get disclaimer popup time remaining
     */
    public long getDisclaimerTimeRemaining() {
        return mDisclaimerTimeRemaining;
    }

    /**
     * @brief Method used to set disclaimer popup time remaining
     */
    public void setDisclaimerTimeRemaining(long disclaimerTimeRemaining) {
        this.mDisclaimerTimeRemaining = disclaimerTimeRemaining;
    }

    /**
     * @brief Method used to set error message
     * @param  errorMessage : Error message
     */
    public void setErrorMessage(String errorMessage) {
        this.mErrorMessage = errorMessage;
    }

    /**
     * @brief Method used to gettime picker type
     */
    public int getmPickerType() {
        return mPickerType;
    }

    /**
     * @brief Method used to set time picker type
     * @param  mPickerType : Picker type
     */
    public void setmPickerType(int mPickerType) {
        this.mPickerType = mPickerType;
    }

    /**
     * @brief Method used to get popup type.
     * @return int : Popup type
     */
    public int getPopupType() {
        return mPopupType;
    }

    /**
     * @brief Method used to get ExtPopupReqInfo.
     * @return ExtPopupReqInfo : Popup details
     */
    public ExtPopupReqInfo getPopupReqInfo() {
        return mPopupReqInfo;
    }

    /**
     * @brief Method used to get popup notification listener instance.
     * @return ExtPopupNotificationListener : Popup notification listener instance
     */
    public ExtPopupNotificationListener getPopupNotificationListener() {
        return mPopupNotificationListener;
    }

    /**
     * @brief Method used to get update phase.
     * @return int : Software update phase.
     */
    public int getPhase() {
        return mPhase;
    }

    /**
     * @brief Method used to get update progress.
     * @return int : Software update progress.
     */
    public int getProgress() {
        return mProgress;
    }

    /**
     * @brief Method used to set update phase
     * @param  phase : Software update phase
     */
    public void setPhase(int phase) {
        this.mPhase = phase;
    }

    /**
     * @brief Method used to set update progress
     * @param  progress : Software update progress
     */
    public void setProgress(int progress) {
        this.mProgress = progress;
    }

    /**
     * @brief Method used to get reboot timeout.
     * @return int : Reboot timeout in seconds.
     */
    public int getTimeout() {
        return mTimeout;
    }

    /**
     * @brief Method used to set update reboot timeout
     * @param  timeout : Software update reboot timeout
     */
    public void setTimeout(int timeout) {
        this.mTimeout = timeout;
    }

    /**
     * @brief Method used to get update details.
     * @return String : Software update details.
     */
    public String getUpdateDetails() {
        return mUpdateDetails;
    }

    /**
     * @brief Method used to set update updateDetails
     * @param  updateDetails : Software update updateDetails
     */
    public void setUpdateDetails(String updateDetails) {
        this.mUpdateDetails = updateDetails;
    }

    public String getCategory() {
        return mCategory;
    }

    public void setCategory(String category) {
        this.mCategory = category;
    }
}
