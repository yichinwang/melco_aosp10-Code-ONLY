/**
 * @file      UserInteractionManager.java
 * @brief     This Class is used to handle UserInteraction on popup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.TbmFotaUpdatePopupPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to handle UserInteractions on popups
 */
public class UserInteractionManager {

    /**
     * Singleton instance of StatusBarManager.
     */
    private static UserInteractionManager sUserInteractionManager;

    /**
     * instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * instance of Context
     */
    private Context mContext;

    /**
     * variable to hold current status of TBM
     */
    private int mTbmUpdateStatus;

    /**
     * Instance of TbmFotaUpdatePopupPresenter
     */
    private TbmFotaUpdatePopupPresenter mTbmFotaUpdatePopupPresenter;

    /**
     * variable to hold System State
     */
    private int mSystemState;

    /**
     * Object of handler to start runnable
     */
    private Handler mOneMinuteTimeOutHandler = new Handler();

    /**
     * Instance of OneMinuteTimeOutThread
     */
    private OneMinuteTimeOutThread mOneMinuteTimeOutThread;

    /**
     * boolean variable to check is user pressed power button
     */
    private boolean mIsUserPressedPowerButton = false;

    /**
     * boolean variable to check userOnOff status
     */
    private boolean mUserOnOff = true;

    /**
     * @brief Constructor of UserInteractionManager
     * @param mContext : Context instance
     */
    private UserInteractionManager(Context mContext) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);
        this.mContext = mContext;
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_INSTANCE_CREATED_FOR_USERINTERACTION_MANAGER);
        mTbmFotaUpdatePopupPresenter
                = (TbmFotaUpdatePopupPresenter) TbmFotaUpdatePopupPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get singleton instance.
     * @param context : Context instance
     */
    public static synchronized UserInteractionManager getInstance(Context context) {
        TraceLog.entryLog();
        if (sUserInteractionManager == null) {
            synchronized (UserInteractionManager.class) {
                if (sUserInteractionManager == null) {
                    sUserInteractionManager = new UserInteractionManager(context);
                }
            }
        }
        TraceLog.exitLog();
        return sUserInteractionManager;
    }

    /**
     * @brief Method used to restart timer when user interacted on popup.
     */
    public void restartTimer() {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RESTART_TIMER);
        if (mOneMinuteTimeOutHandler != null && mOneMinuteTimeOutThread != null) {
            mOneMinuteTimeOutHandler.removeCallbacks(mOneMinuteTimeOutThread);
            mOneMinuteTimeOutThread = null;
            startTimer();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start timer when popup for TBM shows.
     */
    public void startTimer() {
        TraceLog.entryLog();
        if (mOneMinuteTimeOutHandler != null && mOneMinuteTimeOutThread != null) {
            mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_STOP_TIMER_WHILE_POPUP_CLOSED);
            mOneMinuteTimeOutHandler.removeCallbacks(mOneMinuteTimeOutThread);
            mOneMinuteTimeOutThread = null;
        }
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_START_TIMER);
        if (mOneMinuteTimeOutHandler != null) {
            mOneMinuteTimeOutThread = new OneMinuteTimeOutThread();
            mOneMinuteTimeOutHandler.postDelayed(mOneMinuteTimeOutThread,
                    TbmFotaHmiConstants.TBM_USERINTERACTION_TIMEOUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stop timer when user exits from TBM popups.
     */
    public void stopTimer() {
        TraceLog.entryLog();
        if (mOneMinuteTimeOutHandler != null && mOneMinuteTimeOutThread != null) {
            mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_STOP_TIMER);
            mOneMinuteTimeOutHandler.removeCallbacks(mOneMinuteTimeOutThread);
            mOneMinuteTimeOutThread = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stop timer when one minute time-out expired.
     */
    private void oneMinuteTimeExpired() {
        TraceLog.entryLog();
        if (mOneMinuteTimeOutHandler != null && mOneMinuteTimeOutThread != null) {
            mOneMinuteTimeOutHandler.removeCallbacks(mOneMinuteTimeOutThread);
            mOneMinuteTimeOutThread = null;
        }
        notifyToTbmService();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_USER_INTERACTION_ONE_MINUTE_TIMEOUT_EXPIRED,
                " TbmUpdateStatus : " + mTbmUpdateStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current tbm status.
     * @param tbmUpdateStatus : Context instance
     */
    public void setTbmUpdateStatus(int tbmUpdateStatus) {
        mTbmUpdateStatus = tbmUpdateStatus;
    }

    /**
     * @brief Method to get TbmUpdateStatus
     * @return int : current TbmStatus
     */
    public int getmTbmUpdateStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTbmUpdateStatus;
    }

    /**
     * @brief Method used to notify TbmFotaService
     */
    private void notifyToTbmService() {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds
                        .TBMFOTAHMI_ONE_MINUTE_TIMEOUT_EXPIRED_IN_TBM_POPUP_SO_NOTIFYING_TO_TBM_SERVICE,
                    " mTbmUpdateStatus: " + mTbmUpdateStatus);
        if (mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_START) {
            sendBroadcastToTbmService(TbmFotaHmiConstants.ACTION_TBM_UPDATE_TIMEOUT);
        } else {
            sendBroadcastToTbmService(TbmFotaHmiConstants.ACTION_TBM_UPDATE_NOT_AVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether the timer needs to start
     */
    public void timerNeedsToStart() {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_ONE_MINUTE_TIMER_NEEDS_TO_START,
                " mTbmUpdateStatus: " + mTbmUpdateStatus);
        boolean isTimerStart;
        if (mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_SILENT_UPDATE
                || mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_START
                || mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_END
                || mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL) {
            if (mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_SILENT_UPDATE
                    || mTbmFotaUpdatePopupPresenter.isShowing(mTbmUpdateStatus)) {
                isTimerStart = true;
                startTimer();
            } else {
                isTimerStart = false;
            }
        } else {
            isTimerStart = false;
        }
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_ONE_MINUTE_TIMER_NEEDS_TO_START_FOR_TBM_STATUS,
                " mTbmUpdateStatus: " + mTbmUpdateStatus +  " isTimerStart: " + isTimerStart);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current SystemState.
     * @param systemState : SystemState
     */
    public void setSystemStateStatus(int systemState) {
        TraceLog.entryLog();
        this.mSystemState = systemState;
        dismissUpdateAvailOrForcedPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get current SystemState.
     */
    public int getSystemStateStatus() {
        return mSystemState;
    }

    /**
     * @brief Class is resposible for initiating one minute timer
     */
    private class OneMinuteTimeOutThread implements Runnable {

        @Override
        public void run() {
            TraceLog.entryLog();
            if (mOneMinuteTimeOutHandler != null) {
                mOneMinuteTimeOutHandler.removeCallbacks(mOneMinuteTimeOutThread);
                oneMinuteTimeExpired();
                mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_ONE_MINUTE_TIMEOUT_HANDLER_NOT_NULL_SO_TIMER_EXPIRED);
            } else {
                mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_ONE_MINUTE_TIMEOUT_HANDLER_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method called when user pressed on power button.
     */
    public void userPressedPowerButton() {
        TraceLog.entryLog();
        mIsUserPressedPowerButton = true;
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_USER_PRESSED_POWER_BUTTON_IN_TBM_POPUP_SO_NOTIFYING_TO_TBM_SERVICE,
                " mTbmUpdateStatus: " + mTbmUpdateStatus);
        if (mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE
                || mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_FORCED_UPDATE) {
            mTbmFotaUpdatePopupPresenter.dismissPopup(mTbmUpdateStatus);
        } else if (mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_START) {
            sendBroadcastToTbmService(TbmFotaHmiConstants.ACTION_TBM_UPDATE_TIMEOUT);
        } else {
            sendBroadcastToTbmService(TbmFotaHmiConstants.ACTION_TBM_UPDATE_NOT_AVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns boolean value of user power button pressed.
     */
    public boolean isPowerButtonPressed() {
        return mIsUserPressedPowerButton;
    }

    /**
     * @brief Method to set boolean value of user power button pressed.
     * @param isPowerButtonPressed : boolean value set for user power button
     */
    public void setPowerButtonPressed(boolean isPowerButtonPressed) {
        TraceLog.entryLog();
        mIsUserPressedPowerButton = isPowerButtonPressed;
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SET_USER_POWER_BUTTON_BOOLEAN_VALUE,
                " mIsUserPressedPowerButton: " + mIsUserPressedPowerButton);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send broadcast to TBM Service
     * @param action : action value to receive in TBM Service receiver
     */
    private void sendBroadcastToTbmService(String action) {
        TraceLog.entryLog();
        Intent newIntent = new Intent();
        newIntent.addCategory(TbmFotaHmiConstants.CATEGORY_TBM_UPDATE_RESULT);
        newIntent.setPackage(TbmFotaHmiConstants.TBM_FOTA_SERVICE_PACKAGE_NAME);
        newIntent.setAction(action);
        mContext.sendBroadcast(newIntent);
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SENT_BROADCAST_TO_TBM_SERVICE_IN_TIMEOUT_OR_POWERBUTTON_PRESSED);
        TraceLog.exitLog();
    }

    /**
     * @brief This method dismiss updateAvailable or forced popup when mSystemState not TIMED
     */
    private void dismissUpdateAvailOrForcedPopup() {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_DISMISS_UPDATEAVAIL_OR_FORCED_POPUP_CALLED,
                " TbmUpdateStatus: " + mTbmUpdateStatus + " ESystemState: " + mSystemState);
        if ((mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE
                || mTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_FORCED_UPDATE)
                && (mSystemState != TbmFotaHmiConstants.SYSTEM_STATE_TIMED)) {
            TbmFotaUpdatePopupPresenter.getInstance().dismissAllPopup();
            mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_DISMISS_UPDATEAVAIL_OR_FORCED_WHEN_NOT_TIMED);
        } else {
            mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_NOT_DISMISS_UPDATEAVAIL_OR_FORCED_WHEN_TIMED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set UserOnOFF
     * @param isUserOnOff : boolean value for UserOnOFF
     */
    public void setUserOnOffStaus(boolean isUserOnOff) {
        TraceLog.entryLog();
        mUserOnOff = isUserOnOff;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get status of UserOnOff
     * @return boolean : isUserOnOff
     */
    public boolean getUserOnOffStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mUserOnOff;

    }
}
