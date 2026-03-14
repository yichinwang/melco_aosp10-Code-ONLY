/**
 * @file WiFiMessageFragment.java
 * @brief Class to display WiFi messages screens
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Richu Alexander
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientBasePopupHandler;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WifiClientPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief ConnectionDelayPopUp is used to show delay popup when connection is made.
 */
public class ConnectionDelayPopUp extends WifiClientBasePopupHandler {

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE = "com.wificlientsettings.action.CLOSE_BUTTON";
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Instance of IWiFiDetailsPresenter.
     */
    private static IWiFiDetailsPresenter sWiFiDetailsPresenter;
    /**
     * Integer variable to denote popup receipt number.
     */
    private int mConnectionDelayPopupReceiptNumber = WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER;
    /**
     * Instance of ConnectionDelayPopListener.
     */
    private ConnectionDelayPopListener mConnectionDelayPopListener = new
            ConnectionDelayPopListener();

    /**
     * Instance of ConnectionDelayPopUp.
     */
    private ConnectionDelayPopUpReceiver mConnectionDelayPopUpReceiver;


    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @param context : Instance of Context.
     * @brief Constructor for PersonalAccountBasePopupHandler.
     */
    public ConnectionDelayPopUp(Context context) {
        super(context);
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        sLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTION_DELAY_POPUP_DDSTATUS,
                WifiClientSettingsHmiConstants.TAG + "ConnectionDelayPopUp entered");
        sWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mConnectionDelayPopUpReceiver = new ConnectionDelayPopUpReceiver();
        mScreenSize = WifiClientSettingsUtilities.getScreenSize(mContext);
        registerReceiver();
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
        sLogUtility.info(WifiClientSettingsLogIds.WC_SHOWING_CONNECTION_DELAY_POPUP,
                WifiClientSettingsHmiConstants.TAG
                        + "showPopup in Connection Delay Popup" + "data" + data + "context" + mContext);
        if (data != null && mContext != null && data instanceof WifiClientData) {
            sLogUtility.info(WifiClientSettingsLogIds.WC_SHWNG_CNTN_DLY_POPUP_CNTN_ENTRD_POPUP,
                    WifiClientSettingsHmiConstants.TAG
                            + "if condition entered in showPopup");
            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, ConnectionDelayPopUpReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    WifiClientSettingsHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            String setDescription = WifiClientSettingsUtilities.getResourceString(mContext,
                    WifiClientSettingsStringConstants.TEXT_CONNECTION_DELAY_DESCRIPTION);
            RemoteViews views;
            int[] buttonIds;
            buttonIds = new int[]{R.id.linear_layout_image_close};
            views = new RemoteViews(mContext.getPackageName(), R.layout
                    .connection_delay_pop_up);
            views.setTextViewText(R.id.wifi_client_connection_delay_description, setDescription);
            views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mConnectionDelayPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(WifiClientSettingsHmiConstants.POPUP_WC_DELAY_POPUP,
                            reqInfo, mConnectionDelayPopListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mConnectionDelayPopupReceiptNumber);

        } else {
            sLogUtility.info(WifiClientSettingsLogIds.WC_SHWNG_CNTN_DLY_POPUP_DATA_NULL,
                    WifiClientSettingsHmiConstants.TAG
                            + "data or mContext may be null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WC_SHWNG_CNTN_DLY_POPUP_DISMISS_POPUP,
                WifiClientSettingsHmiConstants.TAG
                        + "Connection delay popup dismissPopup");
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(WifiClientSettingsHmiConstants.POPUP_WC_DELAY_POPUP);
        }
        mConnectionDelayPopupReceiptNumber = WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mConnectionDelayPopUpReceiver, intentFilter);
            sLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTIONDELAY_POPUP_RECEIVER_REGISTERED);
        } else {
            sLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTIONDELAY_POPUP_RECEIVER_REGISTERED_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mConnectionDelayPopUpReceiver);
            sLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTIONDELAY_POPUP_UNREGISTER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief ConnectionDelayPopUpReceiver is used to handle button events.
     */
    public static class ConnectionDelayPopUpReceiver extends BroadcastReceiver {

        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Method used to handle receiving events.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            sLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTION_DELAY_POPUP_RECEIPT_NUMBER,
                    receiptNumber,
                    WifiClientSettingsHmiConstants.TAG + " Received receipt number " + receiptNumber);
            sLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTION_DELAY_POPUP_INTENT_RECEIVED,
                    intent.getAction(),
                    WifiClientSettingsHmiConstants.TAG + " Intent Received " + intent.getAction());

            if (intent.getAction().equals(ACTION_CLOSE)) {
                WifiClientPopupPresenter.getInstance()
                        .dismissPopup(WifiClientSettingsHmiConstants.POPUP_WC_DELAY_POPUP);
            } else {
                // Do Nothing
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief ConnectionDelayPopListener is used to handle ExtPopupNotificationListener.
     */
    public class ConnectionDelayPopListener implements ExtPopupNotificationListener {

        /**
         * @param position      : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId    : resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
         * @brief Method used to get the list view details.
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int
                resourceId) {
            TraceLog.entryLog();
            // Do Nothing
            TraceLog.exitLog();
            return null;
        }


        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(WifiClientSettingsLogIds.WC_CONNECTION_DELAY_POPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                    || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                WiFiDetailsPresenter.getInstance()
                        .onNotifyViewChange(WifiClientSettingsHmiConstants.HkSubscribeStatus.UNSUBSCRIBE);
                sLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                        "WC connectionDelay onStateChanged show unsubscribeHKBackBtn: ",
                        WifiClientSettingsHmiConstants.TAG
                                + "WC connectionDelay onStateChanged show unsubscribeHKBackBtn: ");
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                WiFiDetailsPresenter.getInstance()
                        .onNotifyViewChange(WifiClientSettingsHmiConstants.HkSubscribeStatus.SUBSCRIBE);
                sLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                        "WC connectionDelay onStateChanged dispose subscription ",
                        WifiClientSettingsHmiConstants.TAG
                                + "WC connectionDelay onStateChanged dispose subscription ");
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }

        /**
         * @param displayStatus : show status
         * @param extInfo       : extInfo value.
         * @param receiptNumber : receipt number.
         * @brief Method used to notify when onSeekBarProgressChanged.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
        }
    }
}
