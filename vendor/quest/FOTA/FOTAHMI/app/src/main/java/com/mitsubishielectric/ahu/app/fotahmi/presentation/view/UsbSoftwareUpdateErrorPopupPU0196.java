/**
 * @file        UsbSoftwareUpdateErrorPopupPU0196.java
 * @brief       UsbSoftwareUpdateErrorPopupPU0196 is used to show usb software update not enough
 *              space error popup, SID:Software_Update_PU0196.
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
 * @brief UsbSoftwareUpdateErrorPopupPU0196 is used to show software update not enough space error popup.
 */

public class UsbSoftwareUpdateErrorPopupPU0196 extends SoftwareUpdateBasePopupHandler {
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup Close button action
     */
    private static final String ACTION_OK = "com.softwareupdate.action.ACTION_OK";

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
     * Instance of UsbSoftwareUpdateErrorPopupPU0196Listener.
     */
    private UsbSoftwareUpdateErrorPopupPU0196Listener mUsbSoftwareUpdateErrorPopupPU0196Listener = new
            UsbSoftwareUpdateErrorPopupPU0196Listener();

    /**
     * Instance of UsbSoftwareUpdateErrorPopupPU0196Receiver.
     */
    private UsbSoftwareUpdateErrorPopupPU0196Receiver mUsbSoftwareUpdateErrorPopupPU0196Receiver;

    /**
     * @brief Constructor for UsbSoftwareUpdateErrorPopupPU0196.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateErrorPopupPU0196(Context context) {
        super(context);
        mUsbSoftwareUpdateErrorPopupPU0196Receiver = new UsbSoftwareUpdateErrorPopupPU0196Receiver();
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
        if (mContext != null) {
            mContext.registerReceiver(mUsbSoftwareUpdateErrorPopupPU0196Receiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mUsbSoftwareUpdateErrorPopupPU0196Receiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbSoftwareUpdateErrorPopUpPU0196 unRegisterReceiver mContext is null");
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
            sSoftwareUpdateData = softwareUpdateData;
            String mTextTitle = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_ERROR_TITLE_TEXT);
            String mTextUpdateFailed = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATEFAILED_TEXT);
            String mTextErrorMsg = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_NOT_ENOUGH_SPACE_TEXT);
            String mTextOkButton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_OK);
            // Click event for ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, UsbSoftwareUpdateErrorPopupPU0196Receiver.class);
            okButtonIntent.setAction(ACTION_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.text_view_message, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_message2, mTextErrorMsg);
                views.setTextViewText(R.id.button_one, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one};
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_error_popup_pu0196);
                views.setTextViewText(R.id.text_software_update, mTextTitle);
                views.setTextViewText(R.id.text_update_failed, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_software_update_error_msg, mTextErrorMsg);
                views.setTextViewText(R.id.button_ok, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_ok, okButtonPendingIntent);
                buttonIds = new int[]{R.id.button_ok};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0196,
                    reqInfo, mUsbSoftwareUpdateErrorPopupPU0196Listener);
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0196_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0196);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0196Receiver is used to handle button events.
     */
    public static class UsbSoftwareUpdateErrorPopupPU0196Receiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0196_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + "Received receipt number" + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0196_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0196);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0196Listener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateErrorPopupPU0196Listener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0196_STATE_CHANGE_PARAM,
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
