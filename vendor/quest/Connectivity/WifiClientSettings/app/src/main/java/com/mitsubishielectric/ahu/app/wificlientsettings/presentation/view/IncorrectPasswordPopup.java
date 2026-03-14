/**
 * @file IncorrectPasswordPopup.java
 * @brief IncorrectPasswordPopup is used to show incorrect password popup.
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief IncorrectPasswordPopup is used to show incorrect password popup.
 */
public class IncorrectPasswordPopup extends WifiClientBasePopupHandler {

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;
    /**
     * Constant to denote popup layout action
     */
    private static final String ACTION_LAYOUT = "com.wificlientsettings.action.ACTION_LAYOUT";
    /**
     * Constant to denote popup ok button action
     */
    private static final String ACTION_OK = "com.wificlientsettings.action.ACTION_OK";
    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE = "com.wificlientsettings.action.UPDATE_CLOSE";
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Instance of IWiFiDetailsPresenter.
     */
    private static IWiFiDetailsPresenter sWiFiDetailsPresenter;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of IncorrectPasswordPopupListener.
     */
    private IncorrectPasswordPopupListener mIncorrectPasswordPopupListener = new
            IncorrectPasswordPopupListener();

    /**
     * Instance of IncorrectPasswordPopupReceiver.
     */
    private IncorrectPasswordPopupReceiver mIncorrectPasswordPopupReceiver;

    /**
     * @brief Constructor for SoftwareUpdateWifiConfigurationPopupReceiver.
     * @param context : Instance of context.
     */
    public IncorrectPasswordPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECTPOPUP_DDSTATUS,
                WifiClientSettingsHmiConstants.TAG + "ConnectionDelayPopUp entered");
        this.mContext = context;
        sWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mIncorrectPasswordPopupReceiver = new IncorrectPasswordPopupReceiver();
        mScreenSize = WifiClientSettingsUtilities.getScreenSize(context);
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_OK);
        intentFilter.addAction(ACTION_CLOSE);
        intentFilter.addAction(ACTION_LAYOUT);
        if (mContext != null) {
            mContext.registerReceiver(mIncorrectPasswordPopupReceiver, intentFilter);
            sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECTPOPUP_RECEIVER_REGISTERED);
        } else {
            sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECTPOPUP_RECEIVER_REGISTERED_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mIncorrectPasswordPopupReceiver);
            sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECTPOPUP_RECEIVER_UNREGISTERED);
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
        sLogUtility.info(WifiClientSettingsLogIds.WC_SHOWING_INCORRECTPWD_POPUP);
        if (data != null && mContext != null && data instanceof WifiClientData) {
            String setTitle = WifiClientSettingsUtilities.getResourceString(mContext,
                    WifiClientSettingsStringConstants.STRING_TITLE_WIFI_CLIENT_SETTINGS);
            String connectionNotSuccess = WifiClientSettingsUtilities.getResourceString(mContext,
                    WifiClientSettingsStringConstants.TEXT_INCORRECT_PASS_WORD_ERROR);
            String warningText = WifiClientSettingsUtilities.getResourceString(mContext,
                    WifiClientSettingsStringConstants.TEXT_PASS_WORD_WARNING);
            String textOkButton = WifiClientSettingsUtilities.getResourceString(mContext,
                    WifiClientSettingsStringConstants.STRING_DRIVER_DISTRACTION_OK);

            //Setting Click event for Layout
            final Intent layoutIntent = PopupManager.getInstance().createIntent();
            layoutIntent.setClass(mContext, IncorrectPasswordPopupReceiver.class);
            layoutIntent.setAction(ACTION_LAYOUT);
            final PendingIntent layoutPendingIntent = PendingIntent.getBroadcast(mContext,
                    WifiClientSettingsHmiConstants.POPUP_REQUEST_CODE, layoutIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            //Setting Click event for Cancel button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, IncorrectPasswordPopupReceiver.class);
            okButtonIntent.setAction(ACTION_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    WifiClientSettingsHmiConstants.POPUP_REQUEST_CODE, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, IncorrectPasswordPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    WifiClientSettingsHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            RemoteViews views;
            int[] buttonIds;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_with_three_message);
                views.setTextViewText(R.id.text_view_title, setTitle);
                views.setTextViewText(R.id.text_view_message, connectionNotSuccess);
                views.setTextViewText(R.id.text_view_message2, warningText);
                views.setTextViewText(R.id.button_one, textOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_one_button_popup, layoutPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one,
                                      R.id.image_view_icon_close,
                                      R.id.linear_layout_one_button_popup};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .incorrectpassword_popup);
                views.setTextViewText(R.id.text_view_incorrect_password_title, setTitle);
                views.setTextViewText(R.id.text_view_connection_status, connectionNotSuccess);
                views.setTextViewText(R.id.text_view_incorrect_password, warningText);
                views.setTextViewText(R.id.button_incorrect_password_dialog_close, textOkButton);
                views.setOnClickPendingIntent(R.id.button_incorrect_password_dialog_close, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_one_button_popup, layoutPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_incorrect_password_dialog_close,
                                      R.id.linear_layout_one_button_popup,
                                      R.id.linear_layout_image_close};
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
                    .showPopup(WifiClientSettingsHmiConstants.POPUP_WC_INCORRECT_PASSWORD,
                            reqInfo, mIncorrectPasswordPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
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
            sLogUtility.info(WifiClientSettingsLogIds.WC_DISMISS_INCORRECTPWD_POPUP,
                    "Incorrect popup dismissPopup");
            mPopupServicePresenter.dismissAllPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief IncorrectPasswordPopupReceiver is used to handle button events.
     */
    public static class IncorrectPasswordPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECTPOPUP_RECEIPT_NUMBER,
                    receiptNumber,
                    WifiClientSettingsHmiConstants.TAG + " Received receipt number " + receiptNumber);
            sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECTPOPUP_INTENT_RECEIVED,
                    intent.getAction(),
                    WifiClientSettingsHmiConstants.TAG + " Intent Received " + intent.getAction());

            if (intent.getAction().equals(ACTION_OK)) {
                sLogUtility.info(WifiClientSettingsLogIds.WC_SCANNING_AFTER_INCORRECTPOPUP_OK_BUTTON_CLICK);
                WifiClientPopupPresenter.getInstance().removeAllPopup();
                sWiFiDetailsPresenter.resetConnectionFailureStatus();
                sWiFiDetailsPresenter.startWiFiScan();
            } else if (intent.getAction().equals(ACTION_CLOSE)) {
                sLogUtility.info(WifiClientSettingsLogIds.WC_SCANNING_AFTER_INCORRECTPOPUP_CLOSE_BUTTON_CLICK);
                WifiClientPopupPresenter.getInstance().removeAllPopup();
                sWiFiDetailsPresenter.resetConnectionFailureStatus();
                sWiFiDetailsPresenter.startWiFiScan();
            } else {
                WifiClientPopupPresenter.getInstance().dismissAllPopup();
            }
            sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECT_POPUP_RESCHEDULE_USER_INTERACTION,
                    "IncorrectPasswordPopup UserInteraction reschedule from onReceive");
            sWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief IncorrectPasswordPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class IncorrectPasswordPopupListener implements ExtPopupNotificationListener {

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
            sLogUtility.info(WifiClientSettingsLogIds.WC_INCORRECT_POPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                    || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {

                WiFiDetailsPresenter.getInstance()
                        .onNotifyViewChange(WifiClientSettingsHmiConstants.HkSubscribeStatus.UNSUBSCRIBE);
                sLogUtility.info(WifiClientSettingsLogIds.WC_IPP_POPUP_STATUS_SHOW_OR_REMAIN,
                        "WC incorrectpswd onStateChanged show unsubscribeHKBackBtn: ",
                        WifiClientSettingsHmiConstants.TAG
                                + "WC incorrectpswd onStateChanged show unsubscribeHKBackBtn: ");
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                WiFiDetailsPresenter.getInstance()
                        .onNotifyViewChange(WifiClientSettingsHmiConstants.HkSubscribeStatus.SUBSCRIBE);
                sLogUtility.info(WifiClientSettingsLogIds.WC_IPP_POPUP_STATUS_DISPOSE,
                        "WC incorrectpswd onStateChanged Dispose subscribeHkBackBtn: ",
                        WifiClientSettingsHmiConstants.TAG
                                + "WC incorrectpswd onStateChanged Dispose subscribeHkBackBtn: ");
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                sLogUtility.info(WifiClientSettingsLogIds.WC_IPP_POPUP_STATUS_SHOW,
                        WifiClientSettingsHmiConstants.TAG
                                + "UserInteraction_IncorrectPasswordPopup DISPLAY_STATUS_SHOW reschedule");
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

