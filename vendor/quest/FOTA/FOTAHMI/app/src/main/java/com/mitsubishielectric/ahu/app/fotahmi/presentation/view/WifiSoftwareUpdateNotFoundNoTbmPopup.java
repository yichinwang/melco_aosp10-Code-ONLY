/**
 * @file        WifiSoftwareUpdateNotFoundNoTbmPopup.java
 * @brief       WifiSoftwareUpdateNotFoundNoTbmPopup is used to show
 *              wifi software update not found popup in No TBM case.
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
 * @brief WifiSoftwareUpdateNotFoundNoTbmPopup is used to show software update not avail with no TBM popup.
 */
public class WifiSoftwareUpdateNotFoundNoTbmPopup extends SoftwareUpdateBasePopupHandler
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
     * Constant to denote retry button action
     */
    private static final String ACTION_RETRY = "com.softwareupdate.action.RETRY";

    /**
     * Constant to denote exit wifi button action
     */
    private static final String ACTION_EXIT_WIFI = "com.softwareupdate.action.EXIT_WIFI";

    /**
     * Constant to denote popup update close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of WifiSoftwareUpdateNotFoundNoTbmPopupListener.
     */
    private WifiSoftwareUpdateNotFoundNoTbmPopup.WifiSoftwareUpdateNotFoundNoTbmPopupListener
            mWifiSoftwareUpdateNotFoundNoTbmPopupListener = new
            WifiSoftwareUpdateNotFoundNoTbmPopup.WifiSoftwareUpdateNotFoundNoTbmPopupListener();

    /**
     * Instance of WifiSoftwareUpdateNotFoundNoTbmPopupReceiver.
     */
    private WifiSoftwareUpdateNotFoundNoTbmPopupReceiver mWifiSoftwareUpdateNotFoundNoTbmPopupReceiver;


    /**
     * @brief Constructor for WifiSoftwareUpdateNotFoundNoTbmPopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateNotFoundNoTbmPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mWifiSoftwareUpdateNotFoundNoTbmPopupReceiver = new WifiSoftwareUpdateNotFoundNoTbmPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mWifiSoftwareUpdateNotFoundNoTbmPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_RETRY);
        intentFilter.addAction(ACTION_EXIT_WIFI);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateNotFoundNoTbmPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateNotFoundNoTbmPopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show HMI Pop-up
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        sLogUtility.warn(FotaHmiLogIds.SW_WIFI_NO_TBM_UPDATE_NOT_FOUND_POPUP);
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
                    FotaStringConstants.SoftwareUpdateWifi
                            .POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_TITLE);

            String mTextUpdateMessage1 = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_DES);

            String mTexRetryButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_RETRY_BTN);

            String mTextExitWifiButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_VIA_WIFI_NOT_FOUND_WO_TBM_EXIT_WIFI_BTN);

            // Click event for retry button.
            final Intent retryIntent = PopupManager.getInstance().createIntent();
            retryIntent.setClass(mContext, WifiSoftwareUpdateNotFoundNoTbmPopupReceiver.class);
            retryIntent.setAction(ACTION_RETRY);
            final PendingIntent retryPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, retryIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for exit wifi button.
            final Intent exitWifiIntent = PopupManager.getInstance().createIntent();
            exitWifiIntent.setClass(mContext, WifiSoftwareUpdateNotFoundNoTbmPopupReceiver.class);
            exitWifiIntent.setAction(ACTION_EXIT_WIFI);
            final PendingIntent exitWifiPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, exitWifiIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateNotFoundNoTbmPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            RemoteViews views;
            int[] buttonIds;

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup_with_one_message);
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.button_one, mTexRetryButton);
                views.setTextViewText(R.id.button_two, mTextExitWifiButton);
                views.setOnClickPendingIntent(R.id.button_one, retryPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, exitWifiPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_software_update_not_found_no_tbm_popup);
                views.setTextViewText(R.id.popup_software_update_not_found_no_tbm_title, mSetTitle);
                views.setTextViewText(R.id.popup_software_update_not_found_no_tbm_description, mTextUpdateMessage1);
                views.setTextViewText(R.id.popup_software_update_not_found_no_tbm_retry_btn, mTexRetryButton);
                views.setTextViewText(R.id.popup_software_update_not_found_no_tbm_exit_wifi_btn,
                        mTextExitWifiButton);
                views.setOnClickPendingIntent(R.id.popup_software_update_not_found_no_tbm_retry_btn,
                        retryPendingIntent);
                views.setOnClickPendingIntent(R.id.popup_software_update_not_found_no_tbm_exit_wifi_btn,
                        exitWifiPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.popup_software_update_not_found_no_tbm_retry_btn, R.id
                        .popup_software_update_not_found_no_tbm_exit_wifi_btn, R.id.image_view_close};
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
                    .showPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NOT_FOUND_NO_TBM_POPUP,
                            reqInfo, mWifiSoftwareUpdateNotFoundNoTbmPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(retryIntent);
            intentList.add(exitWifiIntent);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NOT_FOUND_NO_TBM_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateNotFoundNoTbmPopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateNotFoundNoTbmPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_REMINDER_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_REMINDER_POPUP_BTN_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_RETRY)) {
                    Intent retryIntent = new Intent();
                    retryIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    retryIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_RETRY);
                    context.sendBroadcast(retryIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_NOT_FOUND_SENDING_RETRY,
                            "Sw Not Found Retry sending",
                            FotaHmiConstants.TAG + " Sw Not Found Retry sending");
                } else if (intent.getAction().equals(ACTION_EXIT_WIFI)
                        || intent.getAction().equals(ACTION_CLOSE)) {
                    Intent newIntent = new Intent();
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_NOT_FOUND_SENDING_CANCELED,
                            "Sw Not Found Canceled sending",
                            FotaHmiConstants.TAG + " Sw Not Found Canceled sending");
                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NOT_FOUND_NO_TBM_POPUP);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateNotFoundNoTbmPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateNotFoundNoTbmPopupListener implements ExtPopupNotificationListener {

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
