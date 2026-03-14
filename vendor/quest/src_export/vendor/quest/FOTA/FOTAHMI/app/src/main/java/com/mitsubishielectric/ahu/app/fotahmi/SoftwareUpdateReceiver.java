/**
 * @file      SoftwareUpdateReceiver.java
 * @brief     Receiver class for software update intents.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.fotahmi;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP;
import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.SELECTED_TIME_SCHEDULE;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.TimePickerActivity;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateAvailablePopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateErrorPopupPU0152;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateErrorPopupPU0153;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateErrorPopupPU0157;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateErrorPopupPU0196;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateErrorPopupPU0276;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateErrorPopupPU0301;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateErrorPopupPU03010;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateInstallCompletedPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateInstallDonePopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateProgressPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.UsbSoftwareUpdateWaitingProgressPopUp;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateAvailablePopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateCompletionPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateConfigurationPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateErrorPopupPU03010;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateErrorPopupPU0417;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateForcedFotaPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateFoundNoTbmPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateInstallDonePopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateNoTbmReminderPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateNotFoundNoTbmPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateProgressPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateScheduleConfirmationPopup;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateWaitingProgressPopup;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class SoftwareUpdateReceiver extends BroadcastReceiver {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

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
        TraceLog.log(Log.INFO, FotaHmiConstants.TAG + " SoftwareUpdateReceiver ", intent.getAction());
        mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ACTION,
                "SoftwareUpdateReceiver " + intent.getAction(),
                FotaHmiConstants.TAG + " SoftwareUpdateReceiver " + intent.getAction());
        Bundle extras;
        if (intent.hasCategory(Const.CATEGORY_USB_UPDATE)
                || intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)) {
            if (intent.getCategories().contains(Const.CATEGORY_USB_UPDATE)) {
                switch (intent.getAction()) {
                    case Const.ACTION_OTA_UPDATE_CONFIG:
                        //Do nothing
                        break;
                    case Const.ACTION_OTA_UPDATE_REQUEST:
                        UsbSoftwareUpdateAvailablePopup usbSoftwareUpdateAvailablePopup = new
                                UsbSoftwareUpdateAvailablePopup(context.getApplicationContext());
                        usbSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
                        break;

                    case Const.ACTION_OTA_PROGRESS_MSG:
                        extras = intent.getExtras();
                        if (extras != null) {
                            int phase = extras.getInt(Const.EXTRA_OTA_PHASE_INT);
                            int progress = intent.getExtras().getInt(Const.EXTRA_OTA_PROGRESS_INT);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_PROGRESS_DETAILS,
                                    new Integer[]{phase, progress},
                                    FotaHmiConstants.TAG + " Phase " + phase + " Progress " + progress);
                            long progressTimeRemaining = intent.getExtras().getInt(Const.EXTRA_OTA_PROGRESS_MIN_INT);
                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setPhase(phase);
                            softwareUpdateData.setProgressTimeRemaining(progressTimeRemaining);
                            softwareUpdateData.setProgress(progress);
                            if (progress != FotaHmiConstants.SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER) {
                                UsbSoftwareUpdateProgressPopup usbSoftwareUpdateProgressPopup = new
                                        UsbSoftwareUpdateProgressPopup(context.getApplicationContext());
                                usbSoftwareUpdateProgressPopup.show(softwareUpdateData);
                            } else {
                                if (!SoftwareUpdatePopupPresenter.getInstance()
                                        .isShowing(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_WAITING_PROGRESS)) {
                                    mLogUtility.warn(FotaHmiLogIds.SW_UPDATE_POPUP_USB_WAITING_PROGRESS_IS_NOT_SHOWING);
                                    UsbSoftwareUpdateWaitingProgressPopUp usbSoftwareUpdateWaitingProgressPopUp = new
                                            UsbSoftwareUpdateWaitingProgressPopUp(context.getApplicationContext());
                                    usbSoftwareUpdateWaitingProgressPopUp.show(softwareUpdateData);
                                } else {
                                    mLogUtility.warn(FotaHmiLogIds.SW_UPDATE_POPUP_USB_WAITING_PROGRESS_IS_SHOWING);
                                }
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver USB ACTION_OTA_PROGRESS_MSG extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver USB ACTION_OTA_PROGRESS_MSG extras : null");
                        }
                        break;

                    case Const.ACTION_OTA_REBOOT_REQUEST:
                        extras = intent.getExtras();
                        if (extras != null) {
                            int seconds = intent.getExtras().getInt(Const.EXTRA_OTA_TIMEOUT_INT);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_REBOOT_TIMEOUT,
                                    "Timeout " + seconds,
                                    FotaHmiConstants.TAG + " Timeout " + seconds);

                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setTimeout(seconds);

                            UsbSoftwareUpdateInstallCompletedPopup usbSoftwareUpdateInstallCompletedPopup = new
                                    UsbSoftwareUpdateInstallCompletedPopup(context.getApplicationContext());
                            usbSoftwareUpdateInstallCompletedPopup.show(softwareUpdateData);
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver USB ACTION_OTA_REBOOT_REQUEST extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver USB ACTION_OTA_REBOOT_REQUEST extras : null");
                        }
                        break;

                    case Const.ACTION_OTA_UPDATE_COMPLETE:
                        extras = intent.getExtras();
                        if (extras != null) {
                            String updateDetails = intent.getExtras().getString(Const.EXTRA_OTA_UPDATE_DESCRIPTION);

                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setUpdateDetails(updateDetails);
                            softwareUpdateData.setCategory(Const.CATEGORY_USB_UPDATE);

                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_USB_CATEGORY,
                                    "SoftwareUpdateReceiver WIFI ACTION_OTA_UPDATE_COMPLETE : CATEGORY_USB_UPDATE ");

                            UsbSoftwareUpdateInstallDonePopup usbSoftwareUpdateInstallDonePopup = new
                                    UsbSoftwareUpdateInstallDonePopup(context.getApplicationContext());
                            usbSoftwareUpdateInstallDonePopup.show(softwareUpdateData);
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver USB ACTION_OTA_UPDATE_COMPLETE extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver USB ACTION_OTA_UPDATE_COMPLETE extras : null");
                        }
                        break;

                    case Const.ACTION_OTA_ERROR_MSG:
                        extras = intent.getExtras();
                        if (extras != null) {
                            String errorMessage = intent.getExtras().getString(Const.EXTRA_OTA_ERROR_STRING);
                            int errorCode = intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_USB_ERROR_MESSAGE,
                                    "errorMessage: " + errorMessage,
                                    FotaHmiConstants.TAG + " errorMessage: " + errorMessage);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ERROR_CODE,
                                    "errorCode " + errorCode,
                                    FotaHmiConstants.TAG + " errorCode: " + errorCode);

                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setErrorCode(errorCode);
                            softwareUpdateData.setErrorMessage(errorMessage);

                            switch (errorCode) {
                                case Const.ERROR_OTA_INVALID_PACKAGE:
                                    UsbSoftwareUpdateErrorPopupPU0152 usbSoftwareUpdateErrorPopupPU0152 = new
                                            UsbSoftwareUpdateErrorPopupPU0152(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU0152.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_SAME_PACKAGE_VERSION:
                                    UsbSoftwareUpdateErrorPopupPU0153 usbSoftwareUpdateErrorPopupPU0153 = new
                                            UsbSoftwareUpdateErrorPopupPU0153(context.getApplicationContext());
                                    softwareUpdateData.setSameVersion(true);
                                    usbSoftwareUpdateErrorPopupPU0153.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_LOWER_PACKAGE_VERSION:
                                    UsbSoftwareUpdateErrorPopupPU0153 usbSoftwareUpdateErrorPopupPU01530 = new
                                            UsbSoftwareUpdateErrorPopupPU0153(context.getApplicationContext());
                                    softwareUpdateData.setSameVersion(false);
                                    usbSoftwareUpdateErrorPopupPU01530.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_USB_REMOVED:
                                    UsbSoftwareUpdateErrorPopupPU0157 usbSoftwareUpdateErrorPopupPU0157 = new
                                            UsbSoftwareUpdateErrorPopupPU0157(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU0157.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_NOT_ENOUGH_FREE_SPACE:
                                    UsbSoftwareUpdateErrorPopupPU0196 usbSoftwareUpdateErrorPopupPU0196 = new
                                            UsbSoftwareUpdateErrorPopupPU0196(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU0196.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_UPDATE_FAILED:
                                    UsbSoftwareUpdateErrorPopupPU0276 usbSoftwareUpdateErrorPopupPU0276 = new
                                            UsbSoftwareUpdateErrorPopupPU0276(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU0276.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_BRICKED_DEVICE :
                                    UsbSoftwareUpdateErrorPopupPU0301 usbSoftwareUpdateErrorPopupPU0301 = new
                                            UsbSoftwareUpdateErrorPopupPU0301(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU0301.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_VCPU_UPDATE_ERROR :
                                    UsbSoftwareUpdateErrorPopupPU03010 usbSoftwareUpdateErrorPopupPU03010 = new
                                            UsbSoftwareUpdateErrorPopupPU03010(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU03010.show(softwareUpdateData);
                                    break;
                                default:
                                    break;
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver USB ACTION_OTA_ERROR_MSG extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver USB ACTION_OTA_ERROR_MSG extras : null");
                        }
                        break;
                    case Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED:
                        UsbSoftwareUpdateAvailablePopup usbSoftwareUpdateAvailable = new
                                UsbSoftwareUpdateAvailablePopup(context.getApplicationContext());
                        usbSoftwareUpdateAvailable.dismissPopup();
                        break;

                    default:
                        break;
                }
            } else if (intent.getCategories().contains(Const.CATEGORY_WIFI_UPDATE)) {
                switch (intent.getAction()) {
                    case Const.ACTION_OTA_UPDATE_CONFIG:
                        WifiSoftwareUpdateConfigurationPopup wifiSoftwareUpdateConfigurationPopup = new
                                WifiSoftwareUpdateConfigurationPopup(context.getApplicationContext());
                        wifiSoftwareUpdateConfigurationPopup.show(new SoftwareUpdateData());
                        break;
                    case Const.ACTION_OTA_UPDATE_REQUEST:
                        sendBroadcastToDismissScheduler(context);
                        WifiSoftwareUpdateAvailablePopup wifiSoftwareUpdateAvailablePopup = new
                                WifiSoftwareUpdateAvailablePopup(context.getApplicationContext());
                        wifiSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
                        break;
                    case Const.ACTION_OTA_FORCED_UPDATE_REQUEST:
                        sendBroadcastToDismissScheduler(context);
                        WifiSoftwareUpdateForcedFotaPopup wifiSoftwareUpdateForcedFotaPopup = new
                                WifiSoftwareUpdateForcedFotaPopup(context.getApplicationContext());
                        wifiSoftwareUpdateForcedFotaPopup.show(new SoftwareUpdateData());
                        break;

                    case Const.ACTION_OTA_PROGRESS_MSG:
                        extras = intent.getExtras();
                        if (extras != null) {
                            int phase = extras.getInt(Const.EXTRA_OTA_ATTEMPT_INT);
                            int progress = intent.getExtras().getInt(Const.EXTRA_OTA_PROGRESS_INT);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_PROGRESS_DETAILS,
                                    new Integer[]{phase, progress},
                                    FotaHmiConstants.TAG + " Phase " + phase + " Progress " + progress);

                            long progressTimeRemaining = intent.getExtras().getInt(Const.EXTRA_OTA_PROGRESS_MIN_INT);
                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setPhase(phase);
                            softwareUpdateData.setProgressTimeRemaining(progressTimeRemaining);
                            softwareUpdateData.setProgress(progress);

                            if (progress != FotaHmiConstants.SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER) {
                                WifiSoftwareUpdateProgressPopup wifiSoftwareUpdateProgressPopup = new
                                        WifiSoftwareUpdateProgressPopup(context.getApplicationContext());
                                wifiSoftwareUpdateProgressPopup.show(softwareUpdateData);
                            } else {
                                if (!SoftwareUpdatePopupPresenter.getInstance()
                                        .isShowing(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_WAITING_PROGRESS)) {
                                    mLogUtility.warn(FotaHmiLogIds.SW_UPDATE_POPUP_WAITING_PROGRESS_IS_NOT_SHOWING);
                                    WifiSoftwareUpdateWaitingProgressPopup wifiSoftwareUpdateWaitingProgressPopup
                                            = new WifiSoftwareUpdateWaitingProgressPopup(context
                                            .getApplicationContext());
                                    wifiSoftwareUpdateWaitingProgressPopup.show(softwareUpdateData);
                                } else {
                                    mLogUtility.warn(FotaHmiLogIds.SW_UPDATE_POPUP_WAITING_PROGRESS_IS_SHOWING);
                                }
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver WIFI ACTION_OTA_PROGRESS_MSG extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver WIFI ACTION_OTA_PROGRESS_MSG extras : null");
                        }
                        break;

                    case Const.ACTION_OTA_REBOOT_REQUEST:
                        WifiSoftwareUpdateCompletionPopup wifiSoftwareUpdateCompletionPopup = new
                                WifiSoftwareUpdateCompletionPopup(context.getApplicationContext());
                        wifiSoftwareUpdateCompletionPopup.show(new SoftwareUpdateData());
                        break;

                    case Const.ACTION_OTA_UPDATE_COMPLETE:
                        extras = intent.getExtras();
                        if (extras != null) {
                            String updateDetails = intent.getExtras().getString(Const.EXTRA_OTA_UPDATE_DESCRIPTION);

                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setUpdateDetails(updateDetails);
                            softwareUpdateData.setCategory(Const.CATEGORY_WIFI_UPDATE);

                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_WIFI_CATEGORY,
                                    "SoftwareUpdateReceiver WIFI ACTION_OTA_UPDATE_COMPLETE : CATEGORY_WIFI_UPDATE ");

                            WifiSoftwareUpdateInstallDonePopup wifiSoftwareUpdateInstallDonePopup = new
                                    WifiSoftwareUpdateInstallDonePopup(context.getApplicationContext());
                            wifiSoftwareUpdateInstallDonePopup.show(softwareUpdateData);

                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver WIFI ACTION_OTA_UPDATE_COMPLETE extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver WIFI ACTION_OTA_UPDATE_COMPLETE extras : null");
                        }
                        break;

                    case Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED:
                        WifiSoftwareUpdateConfigurationPopup wifiSoftwareUpdateConfigurationPopups = new
                                WifiSoftwareUpdateConfigurationPopup(context.getApplicationContext());
                        wifiSoftwareUpdateConfigurationPopups.dismissPopup();

                        WifiSoftwareUpdateAvailablePopup wifiSoftwareUpdateAvailablePopuptodismiss = new
                                WifiSoftwareUpdateAvailablePopup(context.getApplicationContext());
                        wifiSoftwareUpdateAvailablePopuptodismiss.dismissPopup();

                        WifiSoftwareUpdateScheduleConfirmationPopup wifischeduleConfirmationPopupdismiss = new
                                WifiSoftwareUpdateScheduleConfirmationPopup(context.getApplicationContext());
                        wifischeduleConfirmationPopupdismiss.dismissPopup();

                        if (SoftwareUpdateData.getTimePickerContext() != null
                                && SoftwareUpdateData.getTimePickerContext() instanceof TimePickerActivity) {
                            ((TimePickerActivity) SoftwareUpdateData.getTimePickerContext()).finish();
                        }
                        break;

                    case Const.ACTION_OTA_UPDATE_REMINDER:
                        mLogUtility.warn(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_OTA_UPDATEREMINDER,
                                FotaHmiConstants.TAG,  " ACTION_OTA_UPDATE_REMINDER Received ");
                        WifiSoftwareUpdateNoTbmReminderPopup wifiSoftwareUpdateNoTbmReminderPopup = new
                                WifiSoftwareUpdateNoTbmReminderPopup(context.getApplicationContext());
                        wifiSoftwareUpdateNoTbmReminderPopup.show(new SoftwareUpdateData());
                        break;

                    case Const.ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL:
                        extras = intent.getExtras();
                        if (extras != null) {
                            String updateDetails = intent.getExtras().getString(Const.EXTRA_OTA_UPDATE_SIZE_DOUBLE);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_NOTBM_UPDATEFOUND,
                                    "updateDetails " + updateDetails,
                                    FotaHmiConstants.TAG + " updateDetails " + updateDetails);

                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setUpdateDetails(updateDetails);

                            WifiSoftwareUpdateFoundNoTbmPopup wifiSoftwareUpdateFoundNoTbmPopup = new
                                    WifiSoftwareUpdateFoundNoTbmPopup(context.getApplicationContext());
                            wifiSoftwareUpdateFoundNoTbmPopup.show(softwareUpdateData);
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver WIFI ACTION_OTA_"
                                            + "UPDATE_REMINDER_UPDATE_AVAIL extras : null",

                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver WIFI ACTION_OTA_"
                                            + "UPDATE_REMINDER_UPDATE_AVAIL extras : null");
                        }
                        break;
                    case Const.ACTION_OTA_UPDATE_REMINDER_UPDATE_NOT_AVAIL:
                        mLogUtility.warn(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_OTA_UPDATE_REMINDER_UPDATE_NOT_AVAIL,
                                FotaHmiConstants.TAG,  " REMINDER_UPDATE_NOT_AVAIL Received ");
                        WifiSoftwareUpdateNotFoundNoTbmPopup wifiSoftwareUpdateNotFoundNoTbmPopup = new
                                WifiSoftwareUpdateNotFoundNoTbmPopup(context.getApplicationContext());
                        wifiSoftwareUpdateNotFoundNoTbmPopup.show(new SoftwareUpdateData());
                        break;
                    case FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_ENABLE:
                        Intent enableIntent = new Intent();
                        enableIntent.setAction(Const.ACTION_OTA_UPDATE_CONFIG_ENABLE);
                        enableIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                        context.sendBroadcast(enableIntent);
                        mLogUtility.info(FotaHmiLogIds.SW_WIFI_WIFI_ENABLE_BROADCAST_SENT,
                                "message: Sending Wifi Enable broadcast");
                        break;

                    case FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_DISABLE:
                        Intent disableIntent = new Intent();
                        disableIntent.setAction(Const.ACTION_OTA_UPDATE_CONFIG_DISABLE);
                        disableIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                        context.sendBroadcast(disableIntent);
                        mLogUtility.info(FotaHmiLogIds.SW_WIFI_WIFI_DISABLE_BROADCAST_SENT,
                                "message: Sending Wifi Disable broadcast");
                        break;

                    case FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_CANCELED:
                        Intent cancelIntent = new Intent();
                        cancelIntent.setAction(Const.ACTION_OTA_UPDATE_CONFIG_CANCELED);
                        cancelIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                        context.sendBroadcast(cancelIntent);
                        mLogUtility.info(FotaHmiLogIds.SW_WIFI_WIFI_CANCELED_BROADCAST_SENT,
                                "message: Sending Wifi Canceled broadcast");
                        break;

                    case FotaHmiConstants.WIFI_CLIENT_TIMER_INTENT:
                        mLogUtility.warn(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_WIFI_CLIENT_TIMER_INTENT,
                                FotaHmiConstants.TAG,  " WIFI_CLIENT_TIMER_INTENT broadcast received ");
                        Intent noUserIntent = new Intent();
                        noUserIntent.setAction(Const.ACTION_OTA_UPDATE_USER_INACTIVITY_TIMER_EXPIRED);
                        noUserIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                        context.sendBroadcast(noUserIntent);
                        mLogUtility.info(FotaHmiLogIds
                                .WIFI_SW_UPDATE_SENDING_USER_INACTIVITY_INTENT);
                        break;
                    case Const.ACTION_OTA_ERROR_MSG:
                        extras = intent.getExtras();
                        if (extras != null) {
                            String errorMessage = intent.getExtras().getString(Const.EXTRA_OTA_ERROR_STRING);
                            int errorCode = intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_USB_ERROR_MESSAGE,
                                    "errorMessage: " + errorMessage,
                                    FotaHmiConstants.TAG + " errorMessage: " + errorMessage);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ERROR_CODE,
                                    "errorCode " + errorCode,
                                    FotaHmiConstants.TAG + " errorCode: " + errorCode);

                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setErrorCode(errorCode);
                            softwareUpdateData.setErrorMessage(errorMessage);

                            switch (errorCode) {
                                case Const.ERROR_OTA_LOWER_PACKAGE_VERSION:
                                    UsbSoftwareUpdateErrorPopupPU0153 usbSoftwareUpdateErrorPopupPU01530 = new
                                            UsbSoftwareUpdateErrorPopupPU0153(context.getApplicationContext());
                                    softwareUpdateData.setSameVersion(false);
                                    usbSoftwareUpdateErrorPopupPU01530.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_SAME_PACKAGE_VERSION:
                                    UsbSoftwareUpdateErrorPopupPU0153 usbSoftwareUpdateErrorPopupPU0153 = new
                                            UsbSoftwareUpdateErrorPopupPU0153(context.getApplicationContext());
                                    softwareUpdateData.setSameVersion(true);
                                    usbSoftwareUpdateErrorPopupPU0153.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_UPDATE_FAILED :
                                case Const.ERROR_OTA_BRICKED_DEVICE :
                                    UsbSoftwareUpdateErrorPopupPU0301 usbSoftwareUpdateErrorPopupPU0301 = new
                                            UsbSoftwareUpdateErrorPopupPU0301(context.getApplicationContext());
                                    softwareUpdateData.setCategory(Const.CATEGORY_WIFI_UPDATE);
                                    usbSoftwareUpdateErrorPopupPU0301.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_NOT_ENOUGH_FREE_SPACE :
                                    UsbSoftwareUpdateErrorPopupPU0196 usbSoftwareUpdateErrorPopupPU0196 = new
                                            UsbSoftwareUpdateErrorPopupPU0196(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU0196.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_INVALID_PACKAGE :
                                    UsbSoftwareUpdateErrorPopupPU0152 usbSoftwareUpdateErrorPopupPU0152 = new
                                            UsbSoftwareUpdateErrorPopupPU0152(context.getApplicationContext());
                                    usbSoftwareUpdateErrorPopupPU0152.show(softwareUpdateData);
                                    break;
                                case Const.ERROR_OTA_VCPU_UPDATE_ERROR :
                                    WifiSoftwareUpdateErrorPopupPU03010 wifiSoftwareUpdateErrorPopupPU03010 = new
                                            WifiSoftwareUpdateErrorPopupPU03010(context.getApplicationContext());
                                    wifiSoftwareUpdateErrorPopupPU03010.show(softwareUpdateData);
                                    break;
                                default:
                                    // Do Nothing
                                    break;
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver Wifi ACTION_OTA_ERROR_MSG extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver Wifi ACTION_OTA_ERROR_MSG extras : null");
                        }
                        break;
                    case Const.ACTION_OTA_ROLLBACK_ATTEMPT:
                        mLogUtility.warn(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ACTION_OTA_ROLLBACK_ATTEMPT,
                                FotaHmiConstants.TAG + "ACTION_OTA_ROLLBACK_ATTEMPT",
                                " Rollback Received ");
                        extras = intent.getExtras();
                        if (extras != null) {
                            mLogUtility.warn(FotaHmiLogIds
                                            .SWUPDATERECEIVER_ONRECEIVE_OTA_ROLLBACK_ATTEMPT_EXTRAS_NOT_NULL,
                                    FotaHmiConstants.TAG + "ACTION_OTA_ROLLBACK_ATTEMPT",
                                    " Extras not null ");
                            int errorCode = intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT);
                            int progress = intent.getExtras().getInt(Const.EXTRA_OTA_PROGRESS_INT);
                            mLogUtility.info(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ERROR_CODE,
                                    "errorCode and progress" + errorCode + " & " + progress,
                                    FotaHmiConstants.TAG + " errorCode: " + errorCode
                                            + " progress: " + progress);
                            SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                            softwareUpdateData.setErrorCode(errorCode);
                            softwareUpdateData.setProgress(progress);
                            WifiSoftwareUpdateErrorPopupPU0417 wifiSoftwareUpdateErrorPopupPU0417 = new
                                    WifiSoftwareUpdateErrorPopupPU0417(context.getApplicationContext());
                            wifiSoftwareUpdateErrorPopupPU0417.show(softwareUpdateData);
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "SoftwareUpdateReceiver Wifi ACTION_OTA_ROLLBACK_ATTEMPT extras : null",
                                    FotaHmiConstants.TAG
                                            + " SoftwareUpdateReceiver Wifi ACTION_OTA_ROLLBACK_ATTEMPT extras : null");
                        }
                        break;

                    default:
                        // Do Nothing
                        break;
                }
            } else {
                mLogUtility.warn(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_NO_CATEGORY,
                        "getCategories : null",
                        FotaHmiConstants.TAG + " getCategories : null");
            }
        } else if (intent.hasCategory(FotaHmiConstants.CATEGORY_CONFIRMATION_POPUP)) {
            mLogUtility.info(FotaHmiLogIds.WIFI_SW_CONFIRMATION_POPUP_INTENT,
                    "message: Intent Category is for showing Confirmation Pop-up");
            switch (intent.getAction()) {
                case ACTION_TYPE_CONFIRMATION_POPUP:
                    String timeFromPicker = intent.getStringExtra(SELECTED_TIME_SCHEDULE);
                    int mPickerType = intent.getIntExtra("PickerType", 0);
                    mLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_SELECTED,
                            "message: time selected from picker " + timeFromPicker);
                    WifiSoftwareUpdateScheduleConfirmationPopup wifiSoftwareUpdateScheduleConfirmationPopup = new
                            WifiSoftwareUpdateScheduleConfirmationPopup(context.getApplicationContext());
                    SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
                    softwareUpdateData.setUpdateDetails(timeFromPicker);
                    softwareUpdateData.setmPickerType(mPickerType);
                    wifiSoftwareUpdateScheduleConfirmationPopup.show(softwareUpdateData);
                    break;
                default:
                    break;
            }
        }  else if (intent.getAction().equals(FotaHmiConstants.ACTION_USER_INTERACTION_FROM_POPUP)) {
            String message = intent.getStringExtra("message");
            mLogUtility.warn(FotaHmiLogIds.SW_UPDATE_USER_INTERACTION_INTENT_RECEIVED,
                    FotaHmiConstants.TAG + "intent for user interaction received", " ");
            SoftwareUpdatePopupPresenter.getInstance().rescheduleUserInteractionThread();
        } else {
            mLogUtility.warn(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_NO_CATEGORY,
                    "intent doesn't have Categories",
                    FotaHmiConstants.TAG + " intent doesn't have Categories");
        }

        if (intent.getAction().equals(FotaHmiConstants.HU_FOTA_ACTION)) {
            if (SoftwareUpdateData.isFotaLockedState()) {
                sendBroadcastToDismissScheduler(context);
                WifiSoftwareUpdateForcedFotaPopup wifiSoftwareUpdateForcedFotaPopup = new
                        WifiSoftwareUpdateForcedFotaPopup(context.getApplicationContext());
                wifiSoftwareUpdateForcedFotaPopup.show(new SoftwareUpdateData());
            } else {
                mLogUtility.warn(FotaHmiLogIds.SWUPDATERECEIVER_ONRECEIVE_ACTION_LOCKED_STATE,
                        FotaHmiConstants.TAG,
                        " locked state is false for FOTA Hmi ");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Method used to close Scheduler Activity
     * @param context : context
     */
    private void sendBroadcastToDismissScheduler(Context context) {
        TraceLog.entryLog();
        mLogUtility.warn(FotaHmiLogIds.SW_UPDATE_SEND_BROADCAST_TO_SCHEDULER_ACTIVITY);
        Intent intent = new Intent();
        intent.setAction(FotaHmiConstants.ACTION_CLOSE_SCHEDULER_ACTIVITY);
        context.sendBroadcast(intent);
        TraceLog.exitLog();
    }
}
