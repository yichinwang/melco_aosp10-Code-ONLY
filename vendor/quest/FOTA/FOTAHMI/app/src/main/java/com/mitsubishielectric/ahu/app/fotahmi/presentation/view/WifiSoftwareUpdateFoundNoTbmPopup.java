/**
 * @file        WifiSoftwareUpdateFoundNoTbmPopup.java
 * @brief       WifiSoftwareUpdateFoundNoTbmPopup is used to show
 *              wifi software update found popup in No TBM case.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sreejith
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
 * @brief WifiSoftwareUpdateFoundNoTbmPopup is used to show wifi software update found popup with no TBM.
 */
public class WifiSoftwareUpdateFoundNoTbmPopup extends SoftwareUpdateBasePopupHandler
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
     * Constant to denote update popup update now button action
     */
    private static final String ACTION_YES = "com.softwareupdate.action.YES";

    /**
     * Constant to denote update popup update later button action
     */
    private static final String ACTION_NO = "com.softwareupdate.action.NO";

    /**
     * Constant to denote popup update close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

    /**
     * Flag for button click.
     */
    private static boolean sIsButtonClicked = false;


    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of WifiSoftwareUpdateFoundNoTbmPopupListener.
     */
    private WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupListener
            mWifiSoftwareUpdateFoundNoTbmPopupListener = new
            WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupListener();

    /**
     * Instance of WifiSoftwareUpdateFoundNoTbmPopupReceiver.
     */
    private WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupReceiver
            mWifiSoftwareUpdateFoundNoTbmPopupReceiver;


    /**
     * @brief Constructor for WifiSoftwareUpdateFoundNoTbmPopup.
     *
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateFoundNoTbmPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mWifiSoftwareUpdateFoundNoTbmPopupReceiver = new WifiSoftwareUpdateFoundNoTbmPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mWifiSoftwareUpdateFoundNoTbmPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_YES);
        intentFilter.addAction(ACTION_NO);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateFoundNoTbmPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateFoundNoTbmPopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show HMI Pop-up
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        sLogUtility.warn(FotaHmiLogIds.SW_WIFI_NO_TBM_UPDATE_FOUND_POPUP);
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
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_TITLE);

            String mTextUpdateMessage1 = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_DES);

            String mTextUpdateMessage2 = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_SIZE_TEXT);

            if (data != null && mTextUpdateMessage2 != null) {
                SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
                String size = softwareUpdateData.getUpdateDetails();
                if (size != null) {
                    mTextUpdateMessage2 = String.format(mTextUpdateMessage2, size);
                } else {
                    sLogUtility.warn(FotaHmiLogIds.SW_WIFI_NO_TBM_UPDATE_SIZE, "",
                            FotaHmiConstants.TAG + " Software update size is null ");
                }
            }

            String mTextYesButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_YES_BTN);

            String mTextNoButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_NO_BTN);

            // Click event for yes button.
            final Intent yesIntent = PopupManager.getInstance().createIntent();
            yesIntent.setClass(mContext, WifiSoftwareUpdateFoundNoTbmPopupReceiver.class);
            yesIntent.setAction(ACTION_YES);
            final PendingIntent yesPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, yesIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Update Later button.
            final Intent noIntent = PopupManager.getInstance().createIntent();
            noIntent.setClass(mContext, WifiSoftwareUpdateFoundNoTbmPopupReceiver.class);
            noIntent.setAction(ACTION_NO);
            final PendingIntent noPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, noIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateFoundNoTbmPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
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
                views.setTextViewText(R.id.button_one, mTextYesButton);
                views.setTextViewText(R.id.button_two, mTextNoButton);
                views.setOnClickPendingIntent(R.id.button_one, yesPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, noPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_software_update_found_no_tbm_popup);
                views.setTextViewText(R.id.popup_software_update_found_no_tbm_title, mSetTitle);
                views.setTextViewText(R.id.popup_software_update_found_no_tbm_description, mTextUpdateMessage1);
                views.setTextViewText(R.id.popup_software_update_found_no_tbm_size, mTextUpdateMessage2);
                views.setTextViewText(R.id.popup_software_update_found_no_tbm_yes_btn, mTextYesButton);
                views.setTextViewText(R.id.popup_software_update_found_no_tbm_no_btn, mTextNoButton);
                views.setOnClickPendingIntent(R.id.popup_software_update_found_no_tbm_yes_btn, yesPendingIntent);
                views.setOnClickPendingIntent(R.id.popup_software_update_found_no_tbm_no_btn, noPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.popup_software_update_found_no_tbm_yes_btn, R.id
                        .popup_software_update_found_no_tbm_no_btn, R.id.image_view_close};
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
                    .showPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_POPUP,
                            reqInfo, mWifiSoftwareUpdateFoundNoTbmPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(yesIntent);
            intentList.add(noIntent);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateFoundNoTbmPopupPopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateFoundNoTbmPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                sIsButtonClicked = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_REMINDER_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_REMINDER_POPUP_BTN_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_YES)) {
                    Intent newIntent = new Intent();
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_DOWNLOAD_ACCEPTED);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_NOT_FOUND_SENDING_ACCEPTED,
                            "Sw Not Found accepted sending",
                            FotaHmiConstants.TAG + " Sw Not Found accepted sending");
                } else if (intent.getAction().equals(ACTION_NO)
                        || (intent.getAction().equals(ACTION_CLOSE))) {
                    WifiSoftwareUpdateNoTbmDownloadRejectionPopup wifiSoftwareUpdateNoTbmDownloadRejectionPopup = new
                            WifiSoftwareUpdateNoTbmDownloadRejectionPopup(context.getApplicationContext());
                    wifiSoftwareUpdateNoTbmDownloadRejectionPopup.show(new SoftwareUpdateData());
                } else {
                    sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_ACTION_ELSE_CASE_CALLED,
                            CommonControlConstants.TAG + " ACTION else case called");
                }
                SoftwareUpdatePopupPresenter.getInstance()
                        .dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_FOUND_NO_TBM_POPUP);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateFoundNoTbmPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateFoundNoTbmPopupListener implements ExtPopupNotificationListener {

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
                    WifiSoftwareUpdateNoTbmDownloadRejectionPopup wifiSoftwareUpdateNoTbmDownloadRejectionPopup = new
                            WifiSoftwareUpdateNoTbmDownloadRejectionPopup(mContext.getApplicationContext());
                    wifiSoftwareUpdateNoTbmDownloadRejectionPopup.show(new SoftwareUpdateData());
                }
                sIsButtonClicked = false;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }
}
