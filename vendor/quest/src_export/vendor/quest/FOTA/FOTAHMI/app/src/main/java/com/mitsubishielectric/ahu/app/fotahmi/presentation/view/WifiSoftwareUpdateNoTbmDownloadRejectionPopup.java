/**
 * @file        WifiSoftwareUpdateNoTbmDownloadRejectionPopup.java
 * @brief       WifiSoftwareUpdateNoTbmDownloadRejectionPopup is used to show wifi software update
 *              download rejection popup in No TBM case.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Nidheesh
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief WifiSoftwareUpdateNoTbmDownloadRejectionPopup is used to wifi show software update available popup.
 */
public class WifiSoftwareUpdateNoTbmDownloadRejectionPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote download button action
     */
    private static final String ACTION_DOWNLOAD = "com.softwareupdate.action.DOWNLOAD";

    /**
     * Constant to denote postpone button action
     */
    private static final String ACTION_POSTPONE = "com.softwareupdate.action.POSTPONE";

    /**
     * Constant to denote popup update close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

    /**
     * Flag for outside touch.
     */
    private static boolean sIsButtonClicked = false;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of WifiSoftwareUpdateNoTbmDownloadRejectionListener.
     */
    private WifiSoftwareUpdateNoTbmDownloadRejectionPopupListener
            mWifiSoftwareUpdateNoTbmDownloadRejectionPopupListener =
            new WifiSoftwareUpdateNoTbmDownloadRejectionPopupListener();

    /**
     * Instance of WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver.
     */
    private WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver
            mWifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver;


    /**
     * @brief Constructor for WifiSoftwareUpdateNoTbmDownloadRejectionPopup.
     *
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateNoTbmDownloadRejectionPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mWifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver =
                new WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mWifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_DOWNLOAD);
        intentFilter.addAction(ACTION_POSTPONE);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show HMI Pop-up
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        sLogUtility.warn(FotaHmiLogIds.SW_WIFI_NO_TBM_DOWNLOAD_REJECTION_POPUP_SHOW);
        mPopupServicePresenter.dismissAllPopup();
        showPopup(data);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (mContext != null && data instanceof SoftwareUpdateData) {

            String mSetTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_TITLE);

            String mTextUpdateMessage1 = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_FIRST_DES);

            String mTextUpdateMessage2 = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_SECOND_DES);

            String mTextUpdateNowButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_DOWNLOAD_BTN);

            String mTextUpdateLaterButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_POSTPONE_BTN);

            // Click event for download button.
            final Intent downloadIntent = PopupManager.getInstance().createIntent();
            downloadIntent.setClass(mContext, WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver.class);
            downloadIntent.setAction(ACTION_DOWNLOAD);
            final PendingIntent downloadPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, downloadIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Postpone button.
            final Intent postponeIntent = PopupManager.getInstance().createIntent();
            postponeIntent.setClass(mContext, WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver.class);
            postponeIntent.setAction(ACTION_POSTPONE);
            final PendingIntent postponePendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, postponeIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            RemoteViews views;
            int[] buttonIds;

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup);
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.button_one, mTextUpdateNowButton);
                views.setTextViewText(R.id.button_two, mTextUpdateLaterButton);
                views.setOnClickPendingIntent(R.id.button_one, downloadPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, postponePendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closePendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_software_update_no_tbm_download_rejection_popup);
                views.setTextViewText(R.id.popup_software_update_rejection_no_tbm_title, mSetTitle);
                views.setTextViewText(R.id.popup_software_update_rejection_no_tbm_first_description,
                        mTextUpdateMessage1);
                views.setTextViewText(R.id.popup_software_update_rejection_no_tbm_second_description,
                        mTextUpdateMessage2);
                views.setTextViewText(R.id.popup_software_update_rejection_no_tbm_download_btn, mTextUpdateNowButton);
                views.setTextViewText(R.id.popup_software_update_rejection_no_tbm_postpone_btn, mTextUpdateLaterButton);
                views.setOnClickPendingIntent(R.id.popup_software_update_rejection_no_tbm_download_btn,
                        downloadPendingIntent);
                views.setOnClickPendingIntent(R.id.popup_software_update_rejection_no_tbm_postpone_btn,
                        postponePendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closePendingIntent);
                buttonIds = new int[]{R.id.popup_software_update_rejection_no_tbm_download_btn, R.id
                        .popup_software_update_rejection_no_tbm_postpone_btn, R.id.image_view_close};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_POPUP,
                    reqInfo, mWifiSoftwareUpdateNoTbmDownloadRejectionPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(downloadIntent);
            intentList.add(postponeIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants
                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateNoTbmDownloadRejectionPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sIsButtonClicked = true;
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_DOWNLOAD_REJECTION_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_DOWNLOAD_REJECTION_POPUP_BTN_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_DOWNLOAD)) {
                    Intent newIntent = new Intent();
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_DOWNLOAD_ACCEPTED);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_REJECTED_SENDING_ACCEPTED,
                            "Sw Dw Rejected accepted sending",
                            FotaHmiConstants.TAG + " Sw Dw Rejected accepted sending");
                } else if (intent.getAction().equals(ACTION_POSTPONE)
                        ||  (intent.getAction().equals(ACTION_CLOSE))) {
                    Intent newIntent = new Intent();
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_REJECTED_SENDING_CANCELED,
                            "Sw Dw Rejected canceled sending",
                            FotaHmiConstants.TAG + " Sw Dw Rejected canceled sending");
                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_DOWNLOAD_REJECTION_POPUP);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateNoTbmDownloadRejectionPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateNoTbmDownloadRejectionPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
                if (!sIsButtonClicked) {
                    Intent newIntent = new Intent();
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED);
                    mContext.sendBroadcast(newIntent);
                }
                sIsButtonClicked = false;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     *
     * @brief Method to notify HMI when vehicle starts moving.
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }
}


