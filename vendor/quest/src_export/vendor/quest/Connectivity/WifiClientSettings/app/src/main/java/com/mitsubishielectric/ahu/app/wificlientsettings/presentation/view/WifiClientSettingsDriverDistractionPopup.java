/**
 * @file WifiClientSettingsDriverDistractionPopup.java
 * @brief WifiClientSettingsDriverDistractionPopup is used to show driver distraction popup.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Roney Joseph
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsAudioModeManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientBasePopupHandler;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WifiClientPopupPresenter;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief WifiClientSettingsDriverDistractionPopup is used to show driver distraction popup.
 */
public class WifiClientSettingsDriverDistractionPopup extends WifiClientBasePopupHandler {

    /**
     * Constant to denote popup layout action
     */
    private static final String ACTION_LAYOUT = "com.wificlientsettings.action.ACTION_LAYOUT";
    /**
     * Constant to denote update popup done button action
     */
    private static final String ACTION_OK = "com.wificlientsettings.action.ACTION_OK";
    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE = "com.wificlientsettings.action.UPDATE_CLOSE";
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility
            .WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
    /**
     * Instance of IWiFiDetailsPresenter.
     */
    private static IWiFiDetailsPresenter sWiFiDetailsPresenter;

    /**
     * Current context
     */
    private final Context mContext;

    /**
     * Integer variable to denote popup receipt number.
     */
    private int mDriverDistractionPopupReceiptNumber = WifiClientSettingsHmiConstants.INVALID_RECEIPT_NUMBER;
    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;
    /**
     * Instance of WifiClientSettingsDriverDistractionPopupListener.
     */
    private WifiClientSettingsDriverDistractionPopupListener mWifiClientSettingsDriverDistractionPopupListener = new
            WifiClientSettingsDriverDistractionPopupListener();

    /**
     * Instance of mWifiClientSettingsDriverDistractionPopupReceiver.
     */
    private WifiClientSettingsDriverDistractionPopupReceiver mWifiClientSettingsDriverDistractionPopupReceiver;


    /**
     * @brief Constructor for WifiClientSettingsDriverDistractionPopup.
     * @param context : Instance of context.
     */
    public WifiClientSettingsDriverDistractionPopup(Context context) {
        super(context);
        mWifiClientSettingsDriverDistractionPopupReceiver = new WifiClientSettingsDriverDistractionPopupReceiver();
        mContext = context;
        sWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mScreenSize = WifiClientSettingsUtilities.getScreenSize(mContext);
        registerReceiver();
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
     * @brief Method used to register mWifiClientSettingsDriverDistractionPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_OK);
        intentFilter.addAction(ACTION_LAYOUT);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiClientSettingsDriverDistractionPopupReceiver, intentFilter);
            sLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_RECEIVER_REGISTERED);
        } else {
            sLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_REGISTER_RECEIVER_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiClientSettingsDriverDistractionPopupReceiver);
            sLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_UNRECEIVER_REGISTERED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        sLogUtility.info(WifiClientSettingsLogIds.WC_SHOWING_DDPOPUP);
        try {
            String setMessage = WifiClientSettingsUtilities.getResourceString(mContext,
                    WifiClientSettingsStringConstants.DRIVER_DISTRACTION_MESSAGE);
            String textOkButton = WifiClientSettingsUtilities.getResourceString(mContext,
                    WifiClientSettingsStringConstants.STRING_DRIVER_DISTRACTION_OK);

            //Setting Click event for Layout
            final Intent layoutIntent = PopupManager.getInstance().createIntent();
            layoutIntent.setClass(mContext, WifiClientSettingsDriverDistractionPopupReceiver.class);
            layoutIntent.setAction(ACTION_LAYOUT);
            final PendingIntent layoutPendingIntent = PendingIntent.getBroadcast(mContext,
                    WifiClientSettingsHmiConstants.POPUP_REQUEST_CODE, layoutIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, WifiClientSettingsDriverDistractionPopupReceiver.class);
            okButtonIntent.setAction(ACTION_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    WifiClientSettingsHmiConstants.POPUP_REQUEST_CODE, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiClientSettingsDriverDistractionPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    WifiClientSettingsHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
                views.setTextViewText(R.id.text_view_message, setMessage);
                views.setTextViewText(R.id.button_one, textOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_one_button_popup, layoutPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one,
                                      R.id.image_view_icon_close,
                                      R.id.linear_layout_one_button_popup};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wificlient_driver_distraction_popup);
                views.setTextViewText(R.id.driver_distraction_message, setMessage);
                views.setTextViewText(R.id.driver_distraction_notification_ok, textOkButton);
                views.setOnClickPendingIntent(R.id.driver_distraction_notification_ok, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_one_button_popup, layoutPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.driver_distraction_notification_ok,
                                      R.id.linear_layout_image_close,
                                      R.id.linear_layout_one_button_popup};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mDriverDistractionPopupReceiptNumber = mPopupServicePresenter.showPopup(
                    WifiClientSettingsHmiConstants.POPUP_WC_DRIVER_DISTRACTION, reqInfo,
                    mWifiClientSettingsDriverDistractionPopupListener);
            sLogUtility.info(WifiClientSettingsLogIds.WC_DRIVERDISTRACTIONPOPUP_RECEIPT_NUMBER_ON_SHOWPOPUP,
                    mDriverDistractionPopupReceiptNumber,
                    WifiClientSettingsHmiConstants.TAG
                            + " Received receipt number "
                            + mDriverDistractionPopupReceiptNumber);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            intentList.add(layoutIntent);
            mPopupServicePresenter.registerIntent(intentList, mDriverDistractionPopupReceiptNumber);

        } catch (IllegalArgumentException exception) {
            TraceLog.exceptionLog(WifiClientSettingsStringConstants.TAG, exception);
            sLogUtility.error(WifiClientSettingsLogIds.WC_DRIVERDISTRACTIONPOPUP_SHOWPOPUP_EXCEPTION,
                    exception.getMessage(),
                    WifiClientSettingsHmiConstants.TAG + " IllegalArgumentException : " + exception.getMessage());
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
            boolean status = mPopupServicePresenter.dismissPopup(WifiClientSettingsHmiConstants
                    .POPUP_WC_DRIVER_DISTRACTION);
            if (status) {
                sLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_DISMISS_SUCCESS);
            } else {
                sLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_DISMISS_FAILED);
            }
        } else {
            sLogUtility.info(WifiClientSettingsLogIds.WC_DDPOPUP_DISMISSPOPUP_PRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiClientSettingsDriverDistractionPopupReceiver is used to handle button events.
     */
    public static class WifiClientSettingsDriverDistractionPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            sLogUtility.info(WifiClientSettingsLogIds.WC_DRIVERDISTRACTIONPOPUP_RECEIPT_NUMBER,
                    receiptNumber,
                    WifiClientSettingsHmiConstants.TAG + " Received receipt number " + receiptNumber);
            sLogUtility.info(WifiClientSettingsLogIds.WC_DRIVERDISTRACTIONPOPUP_INTENT_RECEIVED,
                    intent.getAction(),
                    WifiClientSettingsHmiConstants.TAG + " Intent Received " + intent.getAction());
            if (intent.getAction().equals(ACTION_OK) || intent.getAction().equals(ACTION_CLOSE)) {
                WifiClientPopupPresenter.getInstance()
                        .dismissPopup(WifiClientSettingsHmiConstants.POPUP_WC_DRIVER_DISTRACTION);
            } else if (intent.getAction().equals(ACTION_LAYOUT)) {
                sWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
            } else {
                sLogUtility.info(WifiClientSettingsLogIds.WC_DRIVERDISTRACTIONPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        WifiClientSettingsHmiConstants.TAG + "onReceive else case called");
            }
            sLogUtility.info(WifiClientSettingsLogIds.WC_DRIVERDISTRACTIONPOPUP_INTENT_RECEIVED,
                    intent.getAction(), WifiClientSettingsHmiConstants.TAG
                            +  "UserInteraction_WifiClientSettingsDriverDistractionPopup buttonclick reschedule");
            TraceLog.exitLog();
        }
    }

    private void sendBroadcastToExit() {
        TraceLog.entryLog();
        if (mContext != null) {
            sLogUtility.info(WifiClientSettingsLogIds.WC_SENDING_EXIT_BROADCAST);
            Intent newIntent = new Intent();
            newIntent.setAction(WifiClientSettingsHmiConstants.WIFI_CLIENT_EXIT_INTENT);
            newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
            mContext.sendBroadcast(newIntent);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiClientSettingsDriverDistractionPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiClientSettingsDriverDistractionPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to get the list view details.
         * @param position : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId : resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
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
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(WifiClientSettingsLogIds.WCDRIVERDISTRACTIONPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                WifiClientSettingsAudioModeManager.getInstance().playErrorTone();
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                    || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                WiFiDetailsPresenter.getInstance()
                        .onNotifyViewChange(WifiClientSettingsHmiConstants.HkSubscribeStatus.UNSUBSCRIBE);
                sLogUtility.info(WifiClientSettingsLogIds.WC_DPP_POPUP_STATUS_SHOW_OR_REMAIN,
                        " WC DD onStateChanged show unSubscribe",
                        WifiClientSettingsHmiConstants.TAG + " WC DD onStateChanged show unSubscribe");
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                WiFiDetailsPresenter.getInstance().onNotifyViewChange(WifiClientSettingsHmiConstants.HkSubscribeStatus
                        .SUBSCRIBE);
                sLogUtility.info(WifiClientSettingsLogIds.WC_DPP_POPUP_STATUS_DISPOSE,
                        " WC DD onStateChanged dispose subscription ",
                        WifiClientSettingsHmiConstants.TAG + " WC DD onStateChanged dispose subscription");
                unRegisterReceiver();
                mPopupServicePresenter
                        .removePopupFromList(WifiClientSettingsHmiConstants.POPUP_WC_DRIVER_DISTRACTION);
                sendBroadcastToExit();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                sLogUtility.info(WifiClientSettingsLogIds.WC_DPP_POPUP_STATUS_SHOW,
                        " WC DD onStateChanged dispose subscription ",
                        WifiClientSettingsHmiConstants.TAG
                                +  "UserInteraction_WifiClientSettingsDriverDistractionPopup"
                                + " DISPLAY_STATUS_SHOW reschedule");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to notify when onSeekBarProgressChanged.
         * @param displayStatus : show status
         * @param extInfo : extInfo value.
         * @param receiptNumber : receipt number.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
        }
    }
}
