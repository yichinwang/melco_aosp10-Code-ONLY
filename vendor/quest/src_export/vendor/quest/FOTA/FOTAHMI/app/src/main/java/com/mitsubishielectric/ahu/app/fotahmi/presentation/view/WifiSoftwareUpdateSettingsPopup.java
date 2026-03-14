/**
 * @file        WifiSoftwareUpdateSettingsPopup.java
 * @brief       WifiSoftwareUpdateSettingsPopup is used to show wifi settings popup
 *              completion popup, SID:Software_Update_PU0481.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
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
 * @brief WifiSoftwareUpdateSettingsPopup is used to show update completion popup.
 */
public class WifiSoftwareUpdateSettingsPopup extends SoftwareUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup ok button action
     */
    private static final String ACTION_OK_BUTTON = "com.softwareupdate.action.OK_BUTTON";

    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE_BUTTON = "com.softwareupdate.action.CLOSE_BUTTON";

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Instance of WifiSoftwareUpdateSettingsPopupListener.
     */
    private WifiSoftwareUpdateSettingsPopupListener mWifiSoftwareUpdateSettingsPopupListener = new
            WifiSoftwareUpdateSettingsPopupListener();

    /**
     * Instance of WifiSoftwareUpdateSettingsPopupReceiver.
     */
    private WifiSoftwareUpdateSettingsPopupReceiver mWifiSoftwareUpdateSettingsPopupReceiver;

    /**
     * @brief Constructor for WifiSoftwareUpdateSettingsPopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateSettingsPopup(Context context) {
        super(context);
        mWifiSoftwareUpdateSettingsPopupReceiver = new WifiSoftwareUpdateSettingsPopupReceiver();
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mWifiSoftwareUpdateSettingsPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_OK_BUTTON);
        intentFilter.addAction(ACTION_CLOSE_BUTTON);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateSettingsPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateSettingsPopupReceiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiSoftwareUpdateSettingsPopup unRegisterReceiver mContext is null");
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


            String mSetTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_WIFI_SETTINGS_TITLE);

            String textDescription = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_WIFI_SETTINGS_DESCRIPTION);

            String textOkButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT);

            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, WifiSoftwareUpdateSettingsPopupReceiver.class);
            okButtonIntent.setAction(ACTION_OK_BUTTON);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);


            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateSettingsPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE_BUTTON);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup);
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message, textDescription);
                views.setTextViewText(R.id.button_one, textOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{ R.id.button_one, R.id.image_view_icon_close };
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_settings_popup);
                views.setTextViewText(R.id.text_software_update, mSetTitle);
                views.setTextViewText(R.id.text_wifi_settings_description, textDescription);
                views.setTextViewText(R.id.button_ok, textOkButton);
                views.setOnClickPendingIntent(R.id.button_ok, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
                buttonIds = new int[]{ R.id.button_ok, R.id.linear_layout_image_close};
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
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SETTINGS,
                    reqInfo, mWifiSoftwareUpdateSettingsPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);

            sLogUtility.info(FotaHmiLogIds.WIFISWSCHEDULE_CONFIRMATION_POPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateSettingsPopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateSettingsPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.WIFISETTINGSPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + "Received receipt number" + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFISETTINGSPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_CLOSE_BUTTON)) {
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_CONFIG_CANCELED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_SENDING_CANCELED_FROM_SETTINGS_CLOSE_POPUP,
                            "Cancel Intent Close button",
                            FotaHmiConstants.TAG + " Cancel Intent Close button");
                } else if (intent.getAction().equals(ACTION_OK_BUTTON)) {
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_CONFIG_CANCELED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_SENDING_CANCELED_FROM_SETTINGS_OK_POPUP,
                            "Cancel Intent OK button",
                            FotaHmiConstants.TAG + " Cancel Intent OK button");
                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SETTINGS);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateSettingsPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateSettingsPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.WIFISWAVSETTINGSPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");

            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }
}
