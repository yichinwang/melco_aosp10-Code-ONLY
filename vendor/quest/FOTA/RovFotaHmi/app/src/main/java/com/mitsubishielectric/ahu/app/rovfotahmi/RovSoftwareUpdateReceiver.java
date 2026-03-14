/**
 * @file RovSoftwareUpdateReceiver.java
 * @brief Receiver class for software update intents.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi;

import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.ACTION_FINISH;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.RovSoftwareUpdatePopupModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateAvailablePopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateAvailableSecondPopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateErrorPopupPU0969;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateErrorPopupPU0970;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateForcedFotaPopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateInstallDonePopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateNoConnectivityPopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateProgressPopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateScheduleConfirmationPopup;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.RovSoftwareUpdateWaitingProgressPopup;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class RovSoftwareUpdateReceiver extends BroadcastReceiver {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

    /**
     * Constant for deafault value
     */
    private int mDeaultValue = 0;

    /**
     * This method is called when the BroadcastReceiver is receiving an Intent
     * broadcast.  During this time you can use the other methods on
     * BroadcastReceiver to view/modify the current result values.
     *
     * @param context The Context in which the receiver is running.
     * @param intent  The Intent being received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + " RovSoftwareUpdateReceiver ", intent.getAction());
        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ACTION,
                "RovSoftwareUpdateReceiver " + intent.getAction(),
                RovFotaHmiConstants.TAG + " RovSoftwareUpdateReceiver " + intent.getAction());
        Bundle extras;
        if (intent.hasCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION)) {
            switch (intent.getAction()) {
                case RovFotaHmiConstants.ACTION_ROV_UPDATE_NOTIFICATION:
                    extras = intent.getExtras();
                    if (extras != null) {
                        int data = intent.getIntExtra(
                                RovFotaHmiConstants.ROV_UPDATE_STATUS_CODE, mDeaultValue);
                        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                        switch (data) {
                            case RovFotaHmiConstants.POPUP_ROV_UPDATE_AVAILABLE:
                                RovSoftwareUpdateAvailablePopup rovSoftwareUpdateAvailablePopup = new
                                        RovSoftwareUpdateAvailablePopup(context.getApplicationContext());
                                rovSoftwareUpdateAvailablePopup.show(softwareUpdateData);
                                break;

                            case RovFotaHmiConstants.POPUP_ROV_FORCED_UPDATE:
                                SoftwareUpdateData.setRovFotaLockStatus(true);
                                RovSoftwareUpdateForcedFotaPopup rovSoftwareUpdateForcedFotaPopup = new
                                        RovSoftwareUpdateForcedFotaPopup(context.getApplicationContext());
                                rovSoftwareUpdateForcedFotaPopup.show(softwareUpdateData);
                                break;

                            default:
                                break;
                        }
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_STATUS_CODE,
                                "Statuscode: " + data,
                                RovFotaHmiConstants.TAG + " statuscode: " + data
                                        + " vehicleLine: " + SoftwareUpdateData.getBrandValue()
                                        + " rovLockStatus: " + SoftwareUpdateData.getRovFotaLockStatus());
                    }

                    break;

                case RovFotaHmiConstants.ACTION_ROV_UPDATE_PROGRESS_MSG:
                    extras = intent.getExtras();
                    if (extras != null) {
                        int progress = intent.getExtras().getInt(
                                RovFotaHmiConstants.EXTRA_OTA_PROGRESS_INT);
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_PROGRESS_DETAILS,
                                " Progress " + progress,
                                RovFotaHmiConstants.TAG + " Progress " + progress);
                        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                        softwareUpdateData.setProgress(progress);
                        TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " Progresss: " + progress);
                        if (progress != RovFotaHmiConstants.SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER) {
                            TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " Show update progresss popup: ");
                            RovSoftwareUpdateProgressPopup rovSoftwareUpdateProgressPopup = new
                                    RovSoftwareUpdateProgressPopup(context.getApplicationContext());
                            rovSoftwareUpdateProgressPopup.show(softwareUpdateData);
                        } else {
                            RovSoftwareUpdateWaitingProgressPopup rovSoftwareUpdateWaitingProgressPopup = new
                                    RovSoftwareUpdateWaitingProgressPopup(context.getApplicationContext());
                            rovSoftwareUpdateWaitingProgressPopup.show(softwareUpdateData);
                        }

                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "SoftwareUpdateReceiver WIFI ACTION_OTA_PROGRESS_MSG extras : null",
                                RovFotaHmiConstants.TAG
                                        + " SoftwareUpdateReceiver WIFI ACTION_OTA_PROGRESS_MSG extras : null");
                    }
                    break;

                case RovFotaHmiConstants.ACTION_ROV_UPDATE_COMPLETE:
                    extras = intent.getExtras();
                    if (extras != null) {
                        String updateDetails = intent.getExtras().getString(RovFotaHmiConstants.ROV_UPDATE_DESCRIPTION);

                        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                        softwareUpdateData.setUpdateDetails(updateDetails);
                        RovSoftwareUpdateInstallDonePopup rovSoftwareUpdateInstallDonePopup = new
                                RovSoftwareUpdateInstallDonePopup(context.getApplicationContext());
                        rovSoftwareUpdateInstallDonePopup.show(softwareUpdateData);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "SoftwareUpdateReceiver USB ACTION_OTA_UPDATE_COMPLETE extras : null",
                                RovFotaHmiConstants.TAG
                                        + " SoftwareUpdateReceiver USB ACTION_OTA_UPDATE_COMPLETE extras : null");
                    }

                    break;

                case RovFotaHmiConstants.ACTION_ROV_UPDATE_ERROR_MSG:
                    extras = intent.getExtras();
                    if (extras != null) {
                        int errorCode = intent.getExtras().getInt(RovFotaHmiConstants.EXTRA_OTA_ERROR_INT);
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ERROR_CODE,
                                "errorCode " + errorCode,
                                RovFotaHmiConstants.TAG + " errorCode: " + errorCode);

                        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                        softwareUpdateData.setErrorCode(errorCode);

                        switch (errorCode) {
                            case RovFotaHmiConstants.ERROR_UPDATE_FAILED:
                                RovSoftwareUpdateErrorPopupPU0969 rovSoftwareUpdateErrorPopupPU0969 = new
                                        RovSoftwareUpdateErrorPopupPU0969(context.getApplicationContext());
                                rovSoftwareUpdateErrorPopupPU0969.show(softwareUpdateData);
                                break;
                            case RovFotaHmiConstants.ERROR_UPDATE_FAILED_REVERTED:
                                RovSoftwareUpdateErrorPopupPU0970 rovSoftwareUpdateErrorPopupPU0970 = new
                                        RovSoftwareUpdateErrorPopupPU0970(context.getApplicationContext());
                                rovSoftwareUpdateErrorPopupPU0970.show(softwareUpdateData);
                                break;

                            default:
                                break;
                        }
                    }
                    break;
                case RovFotaHmiConstants.ACTION_ROV_UPDATE_REBOOT_REQUEST:
                    if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS)) {
                        RovSoftwareUpdateProgressPopup rovSoftwareUpdateProgressPopup = new
                                RovSoftwareUpdateProgressPopup(context.getApplicationContext());
                        rovSoftwareUpdateProgressPopup.dismissPopup();
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_UPDATE_PROGRESS_POPUP_NOT_SHOWING);
                    }
                    if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_WAITING_PROGRESS)) {
                        RovSoftwareUpdateWaitingProgressPopup popup = new
                                RovSoftwareUpdateWaitingProgressPopup(context.getApplicationContext());
                        popup.dismissPopup();
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_UPDATE_WAITING_POPUP_NOT_SHOWING);
                    }
                    /*RovSoftwareUpdateCompletionPopup wifiSoftwareUpdateCompletionPopup = new
                            RovSoftwareUpdateCompletionPopup(context.getApplicationContext());
                    wifiSoftwareUpdateCompletionPopup.show(new SoftwareUpdateData());*/
                    break;
                case RovFotaHmiConstants.ACTION_ROV_UPDATE_CLOSE:
                    if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE)) {
                        RovSoftwareUpdateAvailablePopup rovSoftwareUpdateAvailablePopup = new
                                RovSoftwareUpdateAvailablePopup(context.getApplicationContext());
                        rovSoftwareUpdateAvailablePopup.dismissPopup();
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_UPDATE_AVAILABLE_POPUP_NOT_SHOWING);
                    }
                    if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND)) {
                        RovSoftwareUpdateAvailableSecondPopup rovSoftwareUpdateAvailableSecondPopup = new
                                RovSoftwareUpdateAvailableSecondPopup(context.getApplicationContext());
                        rovSoftwareUpdateAvailableSecondPopup.dismissPopup();
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_UPDATE_AVAILABLE_SEC_POPUP_NOT_SHOWING);
                    }
                    if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED)) {
                        RovSoftwareUpdateForcedFotaPopup rovSoftwareUpdateAvailableForcedPopup = new
                                RovSoftwareUpdateForcedFotaPopup(context.getApplicationContext());
                        rovSoftwareUpdateAvailableForcedPopup.dismissPopup();
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_UPDATE_AVAILABLE_FORCED_POPUP_NOT_SHOWING);
                    }
                    if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                            RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968)) {
                        RovSoftwareUpdateNoConnectivityPopup rovSoftwareUpdateNoConnectivityPopup = new
                                RovSoftwareUpdateNoConnectivityPopup(context.getApplicationContext());
                        rovSoftwareUpdateNoConnectivityPopup.dismissPopup();
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_ERROR_POPUP_PU0968_NOT_SHOWING);
                    }
                    if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION)) {
                        RovSoftwareUpdateScheduleConfirmationPopup popup = new
                                RovSoftwareUpdateScheduleConfirmationPopup(context.getApplicationContext());
                        popup.dismissPopup();
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_SCHEDULE_CONFIRMATION_POPUP_NOT_SHOWING);
                    }

                    if (RovSoftwareUpdatePopupModel.sActivityDisplayStatus) {
                        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                                "Current screen is timer picker, so closing");
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_TIME_PICKER_ACTIVITY_IS_SHOWING);
                        Intent actionFinishIntent = new Intent(ACTION_FINISH);
                        LocalBroadcastManager.getInstance(context).sendBroadcast(actionFinishIntent);
                    } else {
                        mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_TIME_PICKER_ACTIVITY_NOT_SHOWING);
                    }
                    break;
                case RovFotaHmiConstants.ACTION_ROV_UPDATE_CONNECTIVITY:
                    extras = intent.getExtras();
                    if (extras != null) {
                        boolean connectivity = intent.getExtras()
                                .getBoolean(RovFotaHmiConstants.EXTRA_CONNECTIVITY_STATUS);
                        SoftwareUpdateData.setConnectivity(connectivity);
                        mLogUtility.info(RovFotaHmiLogIds.ROV_UPDATE_CONNECTIVITY_STATUS,
                                "status " + connectivity);
                    }
                    break;
                case RovFotaHmiConstants.ACTION_ROV_ESTIMATED_TIME:
                    extras = intent.getExtras();
                    if (extras != null) {
                        int estimatedTime = intent.getExtras().getInt(RovFotaHmiConstants.EXTRA_ESTIMATED_TIME);
                        mLogUtility.info(RovFotaHmiLogIds.ROV_UPDATE_ESTIMATED_TIME_VALUE,
                                "estimatedTime " + estimatedTime);
                        SoftwareUpdateData updateData = new SoftwareUpdateData();
                        updateData.setEstimatedTimeValue(estimatedTime);

                        if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                                RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE)) {
                            RovSoftwareUpdateAvailablePopup rovSoftwareUpdateAvailablePopup = new
                                    RovSoftwareUpdateAvailablePopup(context.getApplicationContext());
                            rovSoftwareUpdateAvailablePopup.show(updateData);
                        }

                        if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                                RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED)) {
                            RovSoftwareUpdateForcedFotaPopup rovSoftwareUpdateAvailableForcedPopup = new
                                    RovSoftwareUpdateForcedFotaPopup(context.getApplicationContext());
                            rovSoftwareUpdateAvailableForcedPopup.show(updateData);
                        }
                    }
                    break;
                case RovFotaHmiConstants.ACTION_ROV_UPDATE_VEHICLE_LINE_MSG:
                    extras = intent.getExtras();
                    if (extras != null) {
                        int vehicleLine = intent.getExtras().getInt(RovFotaHmiConstants.ROV_UPDATE_VEHICLE_LINE_INT);
                        mLogUtility.info(RovFotaHmiLogIds.ROV_UPDATE_VEHICLE_LINE_VALUE,
                                "vehicleLine " + vehicleLine);
                        SoftwareUpdateData.setBrandValue(vehicleLine);
                    }
                    break;
                default:
                    break;
            }
        } else if (intent.hasCategory(RovFotaHmiConstants.CATEGORY_CONFIRMATION_POPUP)) {
            mLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_POPUP_INTENT,
                    "message: Intent Category is for showing Confirmation Pop-up");
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + "ROVTIME CATEGORY_CONFIRMATION_POPUP ",
                    intent.getAction());

            switch (intent.getAction()) {
                case RovFotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP:
                    String timeFromPicker = intent.getStringExtra(RovFotaHmiConstants.SELECTED_TIME_SCHEDULE);
                    int mPickerType = intent.getIntExtra("PickerType", 0);
                    mLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_SELECTED,
                            "message: time selected from picker " + timeFromPicker);
                    RovSoftwareUpdateScheduleConfirmationPopup rovSoftwareUpdateScheduleConfirmationPopup = new
                            RovSoftwareUpdateScheduleConfirmationPopup(context.getApplicationContext());
                    SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                    softwareUpdateData.setUpdateDetails(timeFromPicker);
                    softwareUpdateData.setmPickerType(mPickerType);
                    rovSoftwareUpdateScheduleConfirmationPopup.show(softwareUpdateData);
                    break;
                default:
                    break;
            }
        } else if (intent.getAction().equals(RovFotaHmiConstants.HU_ROV_DISABLED_ITEM_FOTA_ACTION)) {
            if (SoftwareUpdateData.getRovFotaLockStatus()) {
                SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                mLogUtility.info(RovFotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_HU_ROV_DISABLED_ITEM_FOTA_ACTION,
                        " vehicleLine: " + SoftwareUpdateData.getBrandValue());
                RovSoftwareUpdateForcedFotaPopup rovSoftwareUpdateForcedFotaPopup = new
                        RovSoftwareUpdateForcedFotaPopup(context.getApplicationContext());
                rovSoftwareUpdateForcedFotaPopup.show(softwareUpdateData);
            } else {
                mLogUtility.warn(RovFotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_HU_ROV_DISABLED_NOT_LOCKED);
            }
        } else if (intent.getAction().equals(RovFotaHmiConstants.ACTION_USER_INTERACTION_FROM_POPUP)) {
            String message = intent.getStringExtra("message");
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + " User Action Received from Common Control: ",
                    message);
            mLogUtility.warn(RovFotaHmiLogIds.ROVFOTA_HMI_USER_INTERACTION_INTENT_RECEIVED,
                    RovFotaHmiConstants.TAG + "intent for user interaction received");
            SoftwareUpdatePopupPresenter.getInstance().rescheduleUserInteractionThread();
        } else {
            mLogUtility.warn(RovFotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_NO_CATEGORY,
                    "intent doesn't have valid Categories or actions",
                    RovFotaHmiConstants.TAG + " intent doesn't have valid  Categories or actions");
        }
        TraceLog.exitLog();
    }
}
