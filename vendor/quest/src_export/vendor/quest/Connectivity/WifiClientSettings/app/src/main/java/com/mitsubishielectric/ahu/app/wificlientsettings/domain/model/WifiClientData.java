package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

/**
 * Created by quest on 14/1/19.
 */

public class WifiClientData {

    /**
     * Software country code
     */
    static int sCountryCode = 0;

    /**
     * Software Vehicle model
     */
    static String sVehicleModel = "";

    /**
     * Type of the popup
     */
    int mPopupType;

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
    int mPhase;

    /**
     * Software update count down
     */
    long mTimeRemaining;

    /**
     * Software update progress
     */
    int mProgress;

    /**
     * Software update reboot timeout
     */
    int mTimeout;

    /**
     * Software update details
     */
    String mUpdateDetails;

    /**
     * Software update error code
     */
    int mErrorCode;

    /**
     * Software update error messages
     */
    String mErrorMessage;

    /**
     * @brief Default constructor.
     */
    public WifiClientData() {

    }

    /**
     * @param popupType                 : type of the popup
     * @param popupReqInfo              : Instance of ExtPopupReqInfo
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener
     * @brief Parameterized constructor for WifiClientData.
     */
    public WifiClientData(int popupType, ExtPopupReqInfo popupReqInfo,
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
     * @brief Method used to get error message
     * @return String : Error message
     */
    public String getErrorMessage() {
        return mErrorMessage;
    }

    /**
     * @brief Method used to get disclaimer popup timeout
     */
    public long getmTimeRemaining() {
        return mTimeRemaining;
    }

    /**
     * @brief Method used to get disclaimer popup timeout
     * @param  mTimeRemaining : time remaining
     */
    public void setmTimeRemaining(long mTimeRemaining) {
        this.mTimeRemaining = mTimeRemaining;
    }

    /**
     * @brief Method used to set error message
     * @param  errorMessage : Error message
     */
    public void setErrorMessage(String errorMessage) {
        this.mErrorMessage = errorMessage;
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

    /**
     * @brief Method used to get vehicleModel
     * @return String : vehicleModel
     */
    public static String getVehicleModel() {
        return sVehicleModel;
    }

    /**
     * @brief Method used to set vehicleModel
     * @param  vehicleModel : vehicleModel
     */
    public static void setVehicleModel(String vehicleModel) {
        WifiClientData.sVehicleModel = vehicleModel;
    }
}
