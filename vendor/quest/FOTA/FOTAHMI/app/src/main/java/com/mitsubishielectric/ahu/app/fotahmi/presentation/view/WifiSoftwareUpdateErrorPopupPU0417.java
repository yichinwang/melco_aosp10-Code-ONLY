/**
 * @file        WifiSoftwareUpdateErrorPopupPU0417.java
 * @brief       WifiSoftwareUpdateErrorPopupPU0417 is used to show wifi update error
 *              and lower version error popup, SID:Software_Update_PU0417.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sreejith S
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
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


/**
 * @brief WifiSoftwareUpdateErrorPopupPU0417 is used to show software update error popup.
 */
public class WifiSoftwareUpdateErrorPopupPU0417 extends SoftwareUpdateBasePopupHandler {

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote update popup OK button action
     */
    private static final String ACTION_OK = "com.softwareupdate.action.ACTION_OK";

    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

    /**
     * Instance of SoftwareUpdateData.
     */
    private static SoftwareUpdateData sSoftwareUpdateData;

    /**
     * Flag for button touch.
     */
    private static boolean sIsPopupDismissed = true;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Instance of device screen size
     */
    private int mScreenSize;



    /**
     * Instance of WifiSoftwareUpdateErrorPopupPU0417Listener.
     */
    private WifiSoftwareUpdateErrorPopupPU0417Listener mWifiSoftwareUpdateErrorPopupPU0417Listener = new
            WifiSoftwareUpdateErrorPopupPU0417Listener();

    /**
     * Instance of WifiSoftwareUpdateErrorPopupPU0417Receiver.
     */
    private WifiSoftwareUpdateErrorPopupPU0417Receiver mWifiSoftwareUpdateErrorPopupPU0417Receiver;

    /**
     * @brief Constructor for SoftwareUpdateBasePopupHandler.
     * @param context : Instance of Context.
     */
    public WifiSoftwareUpdateErrorPopupPU0417(Context context) {
        super(context);
        sLogUtility.info(FotaHmiLogIds.WIFI_SW_ERROR_POPUP_0417_CONSTR_CALLD,
                FotaHmiConstants.TAG + " WifiSoftwareUpdateErrorPopupPU0417 ",
                " Constructor Called ");
        mWifiSoftwareUpdateErrorPopupPU0417Receiver = new WifiSoftwareUpdateErrorPopupPU0417Receiver();
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_OK);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateErrorPopupPU0417Receiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateErrorPopupPU0417Receiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiSoftwareUpdateErrorPopupPU0417 unRegisterReceiver mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        sLogUtility.info(FotaHmiLogIds.WIFI_SW_ERROR_POPUP_0417_SHOW,
                FotaHmiConstants.TAG + " PopupPU0417 Show ",
                " Show method Called ");
        if (sIsPopupDismissed) {
            mPopupServicePresenter.dismissAllPopup();
            showPopup(data);
        } else {
            updatePopup(data);
        }
        TraceLog.exitLog();
    }

    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        sLogUtility.warn(FotaHmiLogIds.WIFI_SW_ERROR_POPUP_0417_SHOW_POPUP,
                FotaHmiConstants.TAG + " PopupPU0417 ShowPopup ",
                " ShowPopup method Called ");
        sIsPopupDismissed = false;
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_ERROR_POPUP_0417_SHOW_POPUP_NOT_NULL,
                    FotaHmiConstants.TAG + " PopupPU0417 ShowPopup data not null ",
                    " ShowPopup method data not null ");

            sSoftwareUpdateData = (SoftwareUpdateData) data;
            String mTextTitle = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);

            String mTextErrorMsgHeader = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ROLLBACK_ERROR_HEADER_TEXT);

            String mTextErrorMsg = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ROLLBACK_ERROR_MSG_TEXT);

            /*String errorMessage = sSoftwareUpdateData.getErrorMessage();*/
            String mTextErrorCode = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_POPUP_ERROR_CODE),
                    String.valueOf(sSoftwareUpdateData.getErrorCode()));

            String mTextOkButton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_REVERTED_ERROR_OK_BTN);


            // Click event for ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext,
                    WifiSoftwareUpdateErrorPopupPU0417.WifiSoftwareUpdateErrorPopupPU0417Receiver.class);
            okButtonIntent.setAction(ACTION_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext,
                    WifiSoftwareUpdateErrorPopupPU0417.WifiSoftwareUpdateErrorPopupPU0417Receiver.class);
            closeButtonIntent.setAction(ACTION_OK);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            RemoteViews views;
            int[] buttonIds;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .horizontal_progress_bar_popup);
                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.text_view_message, mTextErrorMsgHeader);
                views.setTextViewText(R.id.text_view_message2, mTextErrorMsg);
                views.setTextViewText(R.id.text_view_message4, mTextErrorCode);
                views.setProgressBar(R.id.swupdateprogress, FotaHmiConstants.UPDATEPROGRESS_MAXVALUE,
                        sSoftwareUpdateData.getProgress(), false);
                views.setTextViewText(R.id.button_one, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);

                buttonIds = new int[] { R.id.image_view_icon_close, R.id.button_one};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_error_popup_pu0417);
                views.setTextViewText(R.id.text_view_software_update_title, mTextTitle);
                views.setTextViewText(R.id.text_view_software_update_header, mTextErrorMsgHeader);
                views.setTextViewText(R.id.text_view_software_update_error_msg, mTextErrorMsg);
                views.setTextViewText(R.id.text_view_software_update_error_code, mTextErrorCode);
                views.setTextViewText(R.id.button_error_ok, mTextOkButton);
                views.setProgressBar(R.id.wifi_sw_update_error_progress, FotaHmiConstants.UPDATEPROGRESS_MAXVALUE,
                        sSoftwareUpdateData.getProgress(), false);
                views.setOnClickPendingIntent(R.id.button_error_ok, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);

                buttonIds = new int[] { R.id.button_error_ok, R.id.linear_layout_image_close};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true);

            reqInfo.setOperationEnabledParts(buttonIds);

            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU0417,
                            reqInfo, mWifiSoftwareUpdateErrorPopupPU0417Listener);

            sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_ERROR_POPUP_417_RECEIPT_NUMBER, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);

        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    FotaHmiConstants.TAG + " PopupPU0417 ShowPopup data null ",
                    " ShowPopup method data null ");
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU0417);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the popup data
     */
    public void updatePopup(Object data) {
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            sLogUtility.info(FotaHmiLogIds.WIFISWUPDATEPOPUP_PROGRESS,
                    softwareUpdateData.getProgress(),
                    FotaHmiConstants.TAG + " Update progress " + softwareUpdateData.getProgress());

            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            Bundle progress = new Bundle();
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                progress.putInt(String.valueOf(R.id.swupdateprogress),
                        softwareUpdateData.getProgress());
            } else {
                progress.putInt(String.valueOf(R.id.wifi_sw_update_error_progress),
                        softwareUpdateData.getProgress());
            }

            updateInfo.setProgress(progress);
            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU0417);
            boolean ret = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);
            if (ret == false) {
                // Do Nothing
            }
        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " WifiSoftwareUpdateProgressPopup0417 updatePopup data null",
                    FotaHmiConstants.TAG + " WifiSoftwareUpdateProgressPopup0417 updatePopup data null");
        }
    }

    /**
     * @brief WifiSoftwareUpdateErrorPopupPU0417Listener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateErrorPopupPU0417Listener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_PROGRESS_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");

            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                sIsPopupDismissed = true;
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateErrorPopupPU0417Receiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateErrorPopupPU0417Receiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_ERROR_POPUP_417_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + "Received receipt number" + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_ERROR_POPUP_417_INTENT_RECEIVED,
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU0417);
            }
            TraceLog.exitLog();
        }
    }
}
