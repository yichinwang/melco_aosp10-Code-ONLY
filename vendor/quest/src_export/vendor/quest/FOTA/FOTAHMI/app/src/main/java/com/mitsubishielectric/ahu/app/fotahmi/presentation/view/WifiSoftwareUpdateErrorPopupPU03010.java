/**
 * @file        WifiSoftwareUpdateErrorPopupPU03010.java
 * @brief       WifiSoftwareUpdateErrorPopupPU03010 is used to show wifi update error
 *              and lower version error popup, SID:Software_Update_PU03010.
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
import android.graphics.Point;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief WifiSoftwareUpdateErrorPopupPU03010 is used to show software update wifi error message popup.
 */
public class WifiSoftwareUpdateErrorPopupPU03010 extends SoftwareUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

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
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;


    /**
     * Instance of WifiSoftwareUpdateErrorPopupPU03010Listener.
     */
    private WifiSoftwareUpdateErrorPopupPU03010Listener mWifiSoftwareUpdateErrorPopupPU03010Listener = new
            WifiSoftwareUpdateErrorPopupPU03010Listener();

    /**
     * Instance of WifiSoftwareUpdateErrorPopupPU03010Receiver.
     */
    private WifiSoftwareUpdateErrorPopupPU03010Receiver mWifiSoftwareUpdateErrorPopupPU03010Receiver;

    /**
     * @brief Constructor for SoftwareUpdateBasePopupHandler.
     * @param context : Instance of Context.
     */
    public WifiSoftwareUpdateErrorPopupPU03010(Context context) {
        super(context);
        mWifiSoftwareUpdateErrorPopupPU03010Receiver = new WifiSoftwareUpdateErrorPopupPU03010Receiver();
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
            mContext.registerReceiver(mWifiSoftwareUpdateErrorPopupPU03010Receiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateErrorPopupPU03010Receiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "WifiSoftwareUpdateErrorPopupPU03010 unRegisterReceiver mContext is null");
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
            sSoftwareUpdateData = (SoftwareUpdateData) data;
            String mTextTitle = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);

            String mTextUpdateFailed = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATEFAILED_TEXT);

            String mTextErrorMsg = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_REVERTED_ERROR_MSG_TEXT);
            String errorMessage = sSoftwareUpdateData.getErrorMessage();

            String mTextErrorCode = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_POPUP_ERROR_CODE), errorMessage);

            String mTextOkButton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_REVERTED_ERROR_OK_BTN);


            // Click event for ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext,
                    WifiSoftwareUpdateErrorPopupPU03010.WifiSoftwareUpdateErrorPopupPU03010Receiver.class);
            okButtonIntent.setAction(ACTION_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext,
                    WifiSoftwareUpdateErrorPopupPU03010.WifiSoftwareUpdateErrorPopupPU03010Receiver.class);
            closeButtonIntent.setAction(ACTION_OK);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            RemoteViews views;
            int[] buttonIds;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.text_view_message, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_message2, mTextErrorMsg);
                views.setTextViewText(R.id.text_view_message3, mTextErrorCode);
                views.setTextViewText(R.id.button_one, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);

                buttonIds = new int[] { R.id.image_view_icon_close, R.id.button_one};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_error_popup_pu03010);
                views.setTextViewText(R.id.text_view_software_update_title, mTextTitle);
                views.setTextViewText(R.id.text_view_software_update_header, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_software_update_error_msg, mTextErrorMsg);
                views.setTextViewText(R.id.text_view_software_update_error_code, mTextErrorCode);
                views.setTextViewText(R.id.button_error_ok, mTextOkButton);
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


            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                reqInfo.setDisplayPosition(setDisplayPosition(), true);
            }
            reqInfo.setOperationEnabledParts(buttonIds);

            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU03010,
                            reqInfo, mWifiSoftwareUpdateErrorPopupPU03010Listener);
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_ERROR_POPUP_3010_RECEIPT_NUMBER, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : Position of popup display.
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x;
        int y;
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            x = mContext.getResources().getInteger(R.integer.popup_xpos);
            y = mContext.getResources().getInteger(R.integer.popup_ypos);
        } else {
            x = FotaHmiConstants.POPUP_WIDTH;
            y = FotaHmiConstants.POPUP_HEIGHT;
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU03010);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateErrorPopupPU03010Listener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateErrorPopupPU03010Listener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_ERROR_POPUP_3010,
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateErrorPopupPU03010Receiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateErrorPopupPU03010Receiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_ERROR_POPUP_3010_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + "Received receipt number" + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_ERROR_POPUP_3010_INTENT_RECEIVED,
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_ERROR_PU03010);
                }
            }
            TraceLog.exitLog();
        }
    }
}
