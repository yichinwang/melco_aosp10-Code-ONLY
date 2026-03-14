/**
 * @file      TbmFotaHmiUpdateReceiver.java
 * @brief     Receiver class for tbm update intents.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.UserInteractionManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdateData;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.TbmFotaUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaForcedUpdatePopup;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaOngoingUpdatePopup;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaUpdateAvailablePopup;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaUpdateCompletePopup;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view.TbmFotaUpdateErrorPopup;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief TbmFotaHmiUpdateReceiver is responsible for receiving Tbm Update Status.
 */
public class TbmFotaHmiUpdateReceiver extends BroadcastReceiver {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);

    /**
     * Instance of TbmFotaOngoingUpdatePopup
     */
    private TbmFotaOngoingUpdatePopup mTbmOngoingUpdatePopup = null;

    /**
     * Boolean value for userOn/Off state
     */
    private boolean mIsUserOnOff = true;

    /**
     * integer value used to get help/sos
     */
    private int mECallValue;

    /**
     * Instance of UserInteractionManager
     */
    private UserInteractionManager mUserInteractionManager;

    /**
     * Instance of PrevTbmUpdateStatus to check it is silent
     */
    private int mPrevTbmUpdateStatus = TbmFotaHmiConstants.POPUP_TBM_NO_UPDATE;


    /**
     * This method is called when the BroadcastReceiver is receiving an Intent
     * broadcast.  During this time you can use the other methods on
     * BroadcastReceiver to view/modify the current result values.
     * @param context The Context in which the receiver is running.
     * @param intent  The Intent being received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_UPDATERECEIVER_ONRECEIVE_ACTION,
                "TbmFotaHmiUpdateReceiver " + intent.getAction());
        mUserInteractionManager = UserInteractionManager.getInstance(context);

        TbmFotaUpdatePopupPresenter mTbmFotaUpdatePopupPresenter
                = (TbmFotaUpdatePopupPresenter) TbmFotaUpdatePopupPresenter.getInstance();

        if (intent.hasCategory(TbmFotaHmiConstants.CATEGORY_TBM_UPDATE_NOTIFICATION)
                && intent.getAction() == TbmFotaHmiConstants.ACTION_TBM_UPDATE_NOTIFICATION) {

            int data = intent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_STATUS_CODE, 0);
            mUserInteractionManager.setTbmUpdateStatus(data);

            mECallValue = intent.getIntExtra(TbmFotaHmiConstants.TBM_UPDATE_ECALL_BUTTON_VALUE, 0);
            mIsUserOnOff = mUserInteractionManager.getUserOnOffStatus();
            TraceLog.log(Log.INFO, TbmFotaHmiConstants.TAG + " onReceive all condition satisfied ",
                    " UserOnOffStatus: " + mIsUserOnOff
                            + " tbmUpdateStatus: " + data + " TbmFotaOngoingUpdatePopup: " + mTbmOngoingUpdatePopup
                            + " mECallValue: " + mECallValue);
            mLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_UPDATERECEIVER_ONRECEIVE_INTENT_STATUS,
                    " UserOnOffStatus: " + mIsUserOnOff
                            + " tbmUpdateStatus: " + data + " TbmFotaOngoingUpdatePopup: " + mTbmOngoingUpdatePopup
                            + " mECallValue: " + mECallValue);

            int systemState = mUserInteractionManager.getSystemStateStatus();

            switch (data) {
                case TbmFotaHmiConstants.POPUP_TBM_NO_UPDATE:
                    if (mTbmOngoingUpdatePopup != null) {
                        StatusBarManager.getInstance(context.getApplicationContext()).hideTbmUpdateStatus();
                        mTbmOngoingUpdatePopup.setCurrentTbmUpdateStat(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END);
                    }
                    mTbmFotaUpdatePopupPresenter.dismissAllPopup();
                    break;
                case TbmFotaHmiConstants.POPUP_TBM_UPDATE_SILENT_UPDATE:
                    if (systemState == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                        mUserInteractionManager.startTimer();
                    }
                    break;
                case TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE:
                    TbmFotaUpdateAvailablePopup tbmUpdateAvailablePopup = new
                            TbmFotaUpdateAvailablePopup(context.getApplicationContext());

                    tbmUpdateAvailablePopup.setECallValue(mECallValue);
                    tbmUpdateAvailablePopup.setIsUserOnOff(mIsUserOnOff);
                    tbmUpdateAvailablePopup.show(new TbmFotaUpdateData());
                    mUserInteractionManager.setPowerButtonPressed(false);
                    break;
                case TbmFotaHmiConstants.POPUP_TBM_UPDATE_START:
                    mTbmOngoingUpdatePopup = TbmFotaOngoingUpdatePopup.getInstance(context.getApplicationContext());
                    StatusBarManager.getInstance(context.getApplicationContext()).setUserOnOffState(mIsUserOnOff);
                    mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVER_TBM_STATUS_ONGOING,
                            " PreviousUserOnOffStatus for Ongoing: " + mTbmOngoingUpdatePopup.getUserOnOff()
                                    + " CurrentUserOnOffStatus: " + mIsUserOnOff);
                    if (!isPreviousTbmUpdateStatusSilent(data, systemState)) {
                        mTbmOngoingUpdatePopup
                                .setCurrentTbmUpdateStat(TbmFotaHmiConstants.CURRENT_TBM_STATUS_IN_ONGOING_DISMISSAL);
                        mTbmOngoingUpdatePopup.setECallValue(mECallValue);
                        mTbmOngoingUpdatePopup.setIsUserOnOff(mIsUserOnOff);
                        mTbmOngoingUpdatePopup.show(new TbmFotaUpdateData());
                        if (systemState == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                            mUserInteractionManager.startTimer();
                        }
                        mUserInteractionManager.setPowerButtonPressed(false);
                    }
                    break;
                case TbmFotaHmiConstants.POPUP_TBM_UPDATE_END:
                    if (mTbmOngoingUpdatePopup != null) {
                        mTbmOngoingUpdatePopup.setCurrentTbmUpdateStat(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END);
                        if (!mIsUserOnOff) {
                            mTbmFotaUpdatePopupPresenter.dismissAllPopup();
                            StatusBarManager.getInstance(context.getApplicationContext()).hideTbmUpdateStatus();
                            mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVES_UPDATE_COMPLETE_IN_USER_OFF);
                            break;
                        }
                    }
                    if (mIsUserOnOff) {
                        TbmFotaUpdateCompletePopup tbmUpdateCompletePopup =
                                new TbmFotaUpdateCompletePopup(context.getApplicationContext());
                        tbmUpdateCompletePopup.show(new TbmFotaUpdateData());
                        if (systemState == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                            mUserInteractionManager.startTimer();
                        }
                        mUserInteractionManager.setPowerButtonPressed(false);
                    }
                    break;
                case TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL:
                    if (mTbmOngoingUpdatePopup != null) {
                        mTbmOngoingUpdatePopup.setCurrentTbmUpdateStat(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END);
                    }

                    TbmFotaUpdateErrorPopup tbmUpdateErrorPopup = TbmFotaUpdateErrorPopup
                            .getInstance(context.getApplicationContext());
                    mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVER_TBM_STATUS_ERROR,
                            " PreviousUserOnOffStatus for Error: " + tbmUpdateErrorPopup.getUserOnOff()
                                    + " CurrentUserOnOffStatus: " + mIsUserOnOff);

                    if (!isPreviousTbmUpdateStatusSilent(data, systemState)) {
                        tbmUpdateErrorPopup.setIsUserOnOff(mIsUserOnOff);
                        tbmUpdateErrorPopup.show(new TbmFotaUpdateData());
                        if (systemState == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                            mUserInteractionManager.startTimer();
                        }
                        mUserInteractionManager.setPowerButtonPressed(false);
                    }
                    break;
                case TbmFotaHmiConstants.POPUP_TBM_UPDATE_FORCED_UPDATE:
                    TbmFotaForcedUpdatePopup tbmForcedUpdatePopup = new
                            TbmFotaForcedUpdatePopup(context.getApplicationContext());
                    tbmForcedUpdatePopup.setECallValue(mECallValue);
                    tbmForcedUpdatePopup.setIsUserOnOff(mIsUserOnOff);
                    tbmForcedUpdatePopup.show(new TbmFotaUpdateData());
                    mUserInteractionManager.setPowerButtonPressed(false);
                    break;
                default:
                    break;
            }
        } else if (intent.getAction() == TbmFotaHmiConstants.ACTION_TBM_UPDATE_GREY_OUT_ICON_CLICK) {
            mTbmOngoingUpdatePopup = TbmFotaOngoingUpdatePopup.getInstance(context.getApplicationContext());
            StatusBarManager.getInstance(context.getApplicationContext()).setUserOnOffState(mIsUserOnOff);
            mTbmOngoingUpdatePopup
                    .setCurrentTbmUpdateStat(TbmFotaHmiConstants.CURRENT_TBM_STATUS_IN_ONGOING_DISMISSAL);
            mTbmOngoingUpdatePopup.setECallValue(mECallValue);
            mTbmOngoingUpdatePopup.setIsUserOnOff(mIsUserOnOff);
            mTbmOngoingUpdatePopup.show(new TbmFotaUpdateData());
            if (mUserInteractionManager.getSystemStateStatus() == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) {
                mUserInteractionManager.startTimer();
            }
            mUserInteractionManager.setPowerButtonPressed(false);
        } else if (intent.getAction() == TbmFotaHmiConstants.ACTION_TBM_USER_INTERACTION) {
            String message = intent.getStringExtra("message");
            mLogUtility.warn(TbmFotaHmiLogIds.TBM_FOTA_HMI_UPDATE_RECEIVE_ACTION_TBM_USER_INTERACTION,
                    "User Action Received from Common Control: " + message);
            mUserInteractionManager.restartTimer();

        } else {
            mLogUtility.warn(TbmFotaHmiLogIds.TBM_FOTA_HMI_UPDATERECEIVER_ONRECEIVE_NO_CATEGORY,
                    "intent doesn't have Categories");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to check whether the previous Tbm Status is Silent or not
     * @param currentStatus : Tbm current status
     * @param systemState : systemState
     */
    private boolean isPreviousTbmUpdateStatusSilent(int currentStatus, int systemState) {
        boolean status;
        TraceLog.entryLog();
        mLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_RECEIVER_CHECKS_PREV_TBM_UPDATE_STATUS_IS_SILENT,
                " IsPreviousTbmUpdateStatusSilent: " + mPrevTbmUpdateStatus
                        + ", CurrentStatus: " + currentStatus + ", SystemState: " + systemState);
        TraceLog.exitLog();
        if ((systemState == TbmFotaHmiConstants.SYSTEM_STATE_TIMED) && (!mIsUserOnOff)
                && (mPrevTbmUpdateStatus == TbmFotaHmiConstants.POPUP_TBM_UPDATE_SILENT_UPDATE)) {
            status = true;
        } else {
            status = false;
        }
        return status;
    }
}
