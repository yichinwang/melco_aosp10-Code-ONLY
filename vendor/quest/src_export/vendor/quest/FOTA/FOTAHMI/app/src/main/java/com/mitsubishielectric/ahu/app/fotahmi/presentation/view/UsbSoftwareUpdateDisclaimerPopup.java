/**
 * @file        UsbSoftwareUpdateDisclaimerPopup.java
 * @brief       UsbSoftwareUpdateDisclaimerPopup is used to show usb software update disclaimer popup,
 *              SID:Software_Update_PU0195.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.TAG;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * @brief UsbSoftwareUpdateDisclaimerPopup is used to show usb software update disclaimer poopup.
 */
public class UsbSoftwareUpdateDisclaimerPopup extends SoftwareUpdateBasePopupHandler {


    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_COUNTDOWN = 120000;

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_COUNTDOWN_INTERVAL = 500;

    /**
     * Constant to denote millisecond
     */
    private static final int POPUP_MILLISECOND = 1000;

    /**
     * Constant to denote popup yes button action
     */
    private static final String ACTION_CANCEL = "com.softwareupdate.action.CANCEL_BUTTON";

    /**
     * Constant to denote popup no button action
     */
    private static final String ACTION_CONTINUE = "com.softwareupdate.action.CONTINUE_BUTTON";
    /**
     * Instance of SoftwareUpdateData.
     */
    private static SoftwareUpdateData sSoftwareUpdateData;
    /**
     * Instance of SoftwareUpdateData.
     */
    private static DisclaimerCountDownTimer sDisclaimerCountDownTimer;

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sButtonActionStatus = false;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Instance of UsbSoftwareUpdateDisclaimerPopupListener.
     */
    private UsbSoftwareUpdateDisclaimerPopupListener mUsbSoftwareUpdateDisclaimerPopupListener = new
            UsbSoftwareUpdateDisclaimerPopupListener();

    /**
     * Instance of UsbSoftwareUpdateDisclaimerPopupReceiver.
     */
    private UsbSoftwareUpdateDisclaimerPopupReceiver mUsbSoftwareUpdateDisclaimerPopupReceiver;

    /**
     * @brief Constructor for SoftwareUpdateWifiConfigurationPopupReceiver.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateDisclaimerPopup(Context context) {
        super(context);
        mUsbSoftwareUpdateDisclaimerPopupReceiver = new UsbSoftwareUpdateDisclaimerPopupReceiver();
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_CANCEL);
        intentFilter.addAction(ACTION_CONTINUE);
        if (mContext != null) {
            mContext.registerReceiver(mUsbSoftwareUpdateDisclaimerPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mUsbSoftwareUpdateDisclaimerPopupReceiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbSoftwareUpdateDisclaimerPopUp unRegisterReceiver mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        mPopupServicePresenter.dismissAllPopup();
        showPopup(data);
        sDisclaimerCountDownTimer = new DisclaimerCountDownTimer(POPUP_COUNTDOWN, POPUP_COUNTDOWN_INTERVAL);
        sDisclaimerCountDownTimer.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            sSoftwareUpdateData = softwareUpdateData;
            String setTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);
            String setUpdatingText = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATING_TEXT);
            String donotRemoveText = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_DO_NOT_REMOVE_TEXT);

            String mPrerequisitesText;

            if (SoftwareUpdateData.getEcallValue() == FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO) {
                mPrerequisitesText = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES);
            } else {
                mPrerequisitesText = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES_EMEA);
            }

            String textCancelButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CANCEL_TEXT);
            String textContinueButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CONTINUE_TEXT);

            //Setting Click event for Cancel button.
            final Intent cancelButtonIntent = PopupManager.getInstance().createIntent();
            cancelButtonIntent.setClass(mContext, UsbSoftwareUpdateDisclaimerPopupReceiver.class);
            cancelButtonIntent.setAction(ACTION_CANCEL);
            final PendingIntent cancelButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, cancelButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            //Setting Click event for Continue button.
            final Intent continueButtonIntent = PopupManager.getInstance().createIntent();
            continueButtonIntent.setClass(mContext, UsbSoftwareUpdateDisclaimerPopupReceiver.class);
            continueButtonIntent.setAction(ACTION_CONTINUE);
            final PendingIntent continueButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, continueButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup_with_three_message);
                views.setTextViewText(R.id.text_view_title, setTitle);
                views.setTextViewText(R.id.text_view_message1, setUpdatingText);
                views.setTextViewText(R.id.text_view_message2, donotRemoveText);
                views.setTextViewText(R.id.text_view_message3, mPrerequisitesText);
                views.setTextViewText(R.id.button_one, textCancelButton);
                views.setTextViewText(R.id.button_two, textContinueButton);
                views.setOnClickPendingIntent(R.id.button_one, cancelButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, continueButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.button_two};
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_disclaimer_popup);
                views.setTextViewText(R.id.text_view_software_update, setTitle);
                views.setTextViewText(R.id.text_view_software_update_usb_updating, setUpdatingText);
                views.setTextViewText(R.id.text_view_software_update_usb_do_not_remove, donotRemoveText);
                views.setTextViewText(R.id.popup_software_update_usb_prerequisites, mPrerequisitesText);
                views.setTextViewText(R.id.button_software_update_usb_cancel, textCancelButton);
                views.setTextViewText(R.id.button_software_update_usb_continue, textContinueButton);
                views.setOnClickPendingIntent(R.id.button_software_update_usb_cancel, cancelButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_software_update_usb_continue, continueButtonPendingIntent);
                buttonIds = new int[]{R.id.button_software_update_usb_cancel, R.id.button_software_update_usb_continue};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_DISCLAIMER,
                            reqInfo, mUsbSoftwareUpdateDisclaimerPopupListener);
            sLogUtility.info(FotaHmiLogIds.USBSWDISCLAIMERPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(cancelButtonIntent);
            intentList.add(continueButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update the popup data
     */
    public void updatePopup(Object data) {
        TraceLog.entryLog();
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            Bundle strings = new Bundle();
            // converting countdown timer value to hh:mm:ss format
            String mTimer = String.format("%02d:%02d:%02d",
                    TimeUnit.SECONDS.toHours(softwareUpdateData.getDisclaimerTimeRemaining()),
                    TimeUnit.SECONDS.toMinutes(softwareUpdateData.getDisclaimerTimeRemaining())
                            % TimeUnit.HOURS.toMinutes(1),
                    TimeUnit.SECONDS.toSeconds(softwareUpdateData.getDisclaimerTimeRemaining())
                            % TimeUnit.MINUTES.toSeconds(1));
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                strings.putString(String.valueOf(R.id.text_view_message4), mTimer);
            } else {
                strings.putString(String.valueOf(R.id.popup_software_update_usb_countdown_timer), mTimer);
            }


            updateInfo.setDisplayStrings(strings);
            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_DISCLAIMER);
            boolean ret = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);
            if (ret == false) {
                // Do Nothing
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_DISCLAIMER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateDisclaimerPopupReceiver is used to handle button events.
     */
    public static class UsbSoftwareUpdateDisclaimerPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                sButtonActionStatus = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);

                sLogUtility.info(FotaHmiLogIds.USBSWDISCLAIMERPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.USBSWDISCLAIMERPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_CANCEL)) {
                        Intent newIntent = new Intent();
                        newIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
                        newIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER);
                        newIntent.addCategory(Const.CATEGORY_USB_UPDATE);
                        sDisclaimerCountDownTimer.cancel();
                        sLogUtility.info(FotaHmiLogIds.USBSWDISCLAIMERPOPUP_ACTION_USER_CANCELLED_SENDING);
                        context.sendBroadcast(newIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                    } else if (intent.getAction().equals(ACTION_CONTINUE)) {
                        Intent newIntent1 = new Intent();
                        newIntent1.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
                        newIntent1.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.ACCEPTED_BY_USER);
                        newIntent1.addCategory(Const.CATEGORY_USB_UPDATE);
                        sDisclaimerCountDownTimer.cancel();
                        sLogUtility.info(FotaHmiLogIds.USBSWDISCLAIMERPOPUP_ACTION_USER_ACCEPTED_SENDING);
                        context.sendBroadcast(newIntent1, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                    } else {
                        //Do something
                        TraceLog.log(Log.INFO, TAG, "ACTION else case called");
                    }

                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_DISCLAIMER);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief UsbSoftwareUpdateDisclaimerPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateDisclaimerPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            int val = (sButtonActionStatus) ? 1 : 0;
            sLogUtility.info(FotaHmiLogIds.USBSWDISCLAIMERPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            mDisplayStatus = displayStatus;
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                sDisclaimerCountDownTimer.cancel();

                if (!sButtonActionStatus) {
                    sLogUtility.info(
                            FotaHmiLogIds.USBSWDISCLAIMERPOPUP_STATE_CHANGE_PARAM_BUTTON_NOT_PRESSED_SENDING_CANCEL,
                            new Integer[]{ val }, "val = [" + val + "]");
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
                    newIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER);
                    newIntent.addCategory(Const.CATEGORY_USB_UPDATE);
                    mContext.sendBroadcast(newIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                } else {
                    sLogUtility.info(
                            FotaHmiLogIds.USBSWDISCLAIMERPOPUP_STATE_CHANGE_PARAM_BUTTON_IS_PRESSED_NOT_SENDING_CANCEL,
                            new Integer[]{val}, "val = [" + val + "]");
                }
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief DisclaimerCountDownTimer is used to show disclaimer popup count down.
     */
    public class DisclaimerCountDownTimer extends CountDownTimer {

        /**
         * @brief Constructor for DisclaimerCountDownTimer.
         * @param countdowntime : Instance of countdown time.
         * @param countDownInterval : Instance of countdown interval.
         */
        public DisclaimerCountDownTimer(long countdowntime, long countDownInterval) {
            super(countdowntime, countDownInterval);
        }

        /**
         * @brief Method to notify count down change
         * @param countdowntime : countdown time
         */
        @Override
        public void onTick(long countdowntime) {
            if (sSoftwareUpdateData != null) {
                // To handle the issue of Countdown timer starts from a second after it is supposed to
                long mTimeCounter = 0;
                if (countdowntime > POPUP_COUNTDOWN_INTERVAL) {
                    mTimeCounter = (long) Math.ceil((double) countdowntime / POPUP_MILLISECOND);
                }
                sSoftwareUpdateData.setDisclaimerTimeRemaining(mTimeCounter);
                updatePopup(sSoftwareUpdateData);
            } else {
                // Do Nothing
            }
        }

        /**
         * @brief Method to notify on count down finish
         */
        @Override
        public void onFinish() {
            Intent newIntent = new Intent();
            newIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
            newIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.ACCEPTED_BY_USER);
            newIntent.addCategory(Const.CATEGORY_USB_UPDATE);
            mContext.sendBroadcast(newIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
            sButtonActionStatus = true;
            dismissPopup();
        }
    }
}

