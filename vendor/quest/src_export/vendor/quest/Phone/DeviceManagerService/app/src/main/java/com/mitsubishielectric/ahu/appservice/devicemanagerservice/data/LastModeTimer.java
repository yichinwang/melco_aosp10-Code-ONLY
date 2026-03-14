/**
 * @file LastModeTimer.java
 * @brief This class is used to handle Last Mode Timer related functions
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Aniruth V Kumar
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class is used to handle Last Mode Timer related functions
 */

public class LastModeTimer {

    /**
     * Static instance of {@link LogUtility}
     */
    private static LogUtility sLoggerInstance;

    /**
     * LastModeTimer instance
     */
    private static LastModeTimer sInstance;

    /**
     * true if LastMode is triggered once in current IGN cycle
     */
    private boolean mIsLastModeAlreadyTriggered = false;

    /**
     * true if last mode device capability received
     */
    private boolean mIsLastModeDeviceCapReceived = false;

    /**
     * true if timerExpired
     */
    private boolean mLastModeTimerExpired = false;

    /**
     * Handler system last mode timer
     */
    private Handler mLastModeTimerHandler = null;

    /**
     * @brief Constructor
     */
    private LastModeTimer() {
        sLoggerInstance = LogUtility.getLogUtilityInstance(DeviceManagerServiceLogIds
                .LMT_LAST_MODE_TIMER_FUNCTION);
    }

    /**
     * @brief To get the instance of LastModeTimer.
     * @return LastModeTimer : Instance of LastModeTimer.
     */
    public static synchronized LastModeTimer getInstance() {
        if (sInstance == null) {
            sInstance = new LastModeTimer();
        }
        return sInstance;
    }

    /**
     * @brief This method will return last mode timer handler
     * @return Handler: Returns the last mode timer handler
     */
    public Handler getLastModeTimerHandler() {
        return mLastModeTimerHandler;
    }

    /**
     * @brief This method will set the last mode timer handler
     * @param lastModeTimerHandler : Last mode timer handler
     */
    public void setLastModeTimerHandler(Handler lastModeTimerHandler) {
        this.mLastModeTimerHandler = lastModeTimerHandler;
    }

    /**
     * @brief This method will return mIsLastModeAlreadyTriggered flag
     * @return boolean: True : if last mode is already triggered
     */
    public boolean isIsLastModeAlreadyTriggered() {
        return mIsLastModeAlreadyTriggered;
    }

    /**
     * @brief This method will set the mIsLastModeAlreadyTriggered flag
     * @param isLastModeAlreadyTriggered : Last mode timer needed flag
     */
    public void setIsLastModeAlreadyTriggered(boolean isLastModeAlreadyTriggered) {
        this.mIsLastModeAlreadyTriggered = isLastModeAlreadyTriggered;
    }

    /**
     * @brief This method will return mIsLastModeDeviceCapReceived flag
     * @return boolean: True : if last mode device capability received
     */
    public boolean isIsLastModeDeviceCapReceived() {
        return mIsLastModeDeviceCapReceived;
    }

    /**
     * @brief This method will set the mIsLastModeDeviceCapReceived flag
     * @param isLastModeDeviceCapReceived : Last mode timer needed flag
     */
    public void setIsLastModeDeviceCapReceived(boolean isLastModeDeviceCapReceived) {
        this.mIsLastModeDeviceCapReceived = isLastModeDeviceCapReceived;
    }

    /**
     * @brief This method will return mLastModeTimerExpired flag
     * @return boolean: True : if last mode timer is expired
     */
    public boolean isLastModeTimerExpired() {
        return mLastModeTimerExpired;
    }

    /**
     * @brief This method will set the mIsLastModeDeviceCapReceived flag
     * @param lastModeTimerExpired : Last mode timer needed flag
     */
    public void setLastModeTimerExpired(boolean lastModeTimerExpired) {
        this.mLastModeTimerExpired = lastModeTimerExpired;
    }

    /**
     * @brief Function to cancel timer
     */
    public void cancelTimer() {
        sLoggerInstance.info(DeviceManagerServiceLogIds.LMT_CANCEL_TIMER);
        mLastModeTimerExpired = true;
        if (mLastModeTimerHandler != null) {
            mLastModeTimerHandler.removeCallbacksAndMessages(null);
            mLastModeTimerHandler = null;
        }
    }

    /**
     * @brief Function used to reset Last mode Status
     */
    public void resetLastModeStatusVariables() {
        sLoggerInstance.info(DeviceManagerServiceLogIds.LMT_RESET_LAST_MODE);
        cancelTimer();
        setLastModeTimerExpired(false);
        setIsLastModeAlreadyTriggered(false);
        setIsLastModeDeviceCapReceived(false);
    }
}
