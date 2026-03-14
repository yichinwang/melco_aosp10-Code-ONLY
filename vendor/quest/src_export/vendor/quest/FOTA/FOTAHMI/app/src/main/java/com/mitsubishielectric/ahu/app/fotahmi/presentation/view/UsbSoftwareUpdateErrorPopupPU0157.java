/**
 * @file        UsbSoftwareUpdateErrorPopupPU0157.java
 * @brief       UsbSoftwareUpdateErrorPopupPU0157 is used to show usb software
 *              update re-insert USB error popup, SID:Software_Update_PU0157.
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
import android.graphics.Point;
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
 * @brief UsbSoftwareUpdateErrorPopupPU0157 is used to show software update usb error message popup.
 */
public class UsbSoftwareUpdateErrorPopupPU0157 extends SoftwareUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup cancel button action
     */
    private static final String ACTION_CANCEL = "com.softwareupdate.action.ACTION_CANCEL";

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
     * Instance of UsbSoftwareUpdateErrorPopupPU0157Listener.
     */
    private UsbSoftwareUpdateErrorPopupPU0157Listener mUsbSoftwareUpdateErrorPopupPU0157Listener = new
            UsbSoftwareUpdateErrorPopupPU0157Listener();

    /**
     * Instance of UsbSoftwareUpdateErrorPopupPU0157Receiver.
     */
    private UsbSoftwareUpdateErrorPopupPU0157Receiver mUsbSoftwareUpdateErrorPopupPU0157Receiver;

    /**
     * @brief Constructor for UsbSoftwareUpdateErrorPopupPU0157.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateErrorPopupPU0157(Context context) {
        super(context);
        mUsbSoftwareUpdateErrorPopupPU0157Receiver = new UsbSoftwareUpdateErrorPopupPU0157Receiver();
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_CANCEL);
        if (mContext != null) {
            mContext.registerReceiver(mUsbSoftwareUpdateErrorPopupPU0157Receiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mUsbSoftwareUpdateErrorPopupPU0157Receiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbSoftwareUpdateErrorPopUpPU0157 unRegisterReceiver mContext is null");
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
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);
            String mTextUpdateFailed = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATEFAILED_TEXT);
            String errorMessage = softwareUpdateData.getErrorMessage();
            String mTextErrorMsg = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_REINSERTUSB_TEXT), errorMessage);
            String mTextCancelButton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CANCEL_TEXT);

            // Click event for Cancel button.
            final Intent cancelButtonIntent = PopupManager.getInstance().createIntent();
            cancelButtonIntent.setClass(mContext, UsbSoftwareUpdateErrorPopupPU0157Receiver.class);
            cancelButtonIntent.setAction(ACTION_CANCEL);
            final PendingIntent cancelButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, cancelButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.text_view_message, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_message2, mTextErrorMsg);
                views.setTextViewText(R.id.button_one, mTextCancelButton);
                views.setOnClickPendingIntent(R.id.button_one, cancelButtonPendingIntent);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                buttonIds = new int[]{R.id.button_one};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_error_popup_pu0157);
                views.setTextViewText(R.id.text_software_update, mTextTitle);
                views.setTextViewText(R.id.text_update_failed, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_software_update_error_msg, mTextErrorMsg);
                views.setTextViewText(R.id.button_update_cancel, mTextCancelButton);
                views.setOnClickPendingIntent(R.id.button_update_cancel, cancelButtonPendingIntent);
                buttonIds = new int[]{R.id.button_update_cancel};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MAX)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0157,
                    reqInfo, mUsbSoftwareUpdateErrorPopupPU0157Listener);
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0157_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(cancelButtonIntent);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0157);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0157Receiver is used to handle button events.
     */
    public static class UsbSoftwareUpdateErrorPopupPU0157Receiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0157_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + "Received receipt number" + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0157_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_CANCEL)) {
                        Intent newIntent = new Intent();
                        newIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
                        newIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER);
                        newIntent.addCategory(Const.CATEGORY_USB_UPDATE);
                        context.sendBroadcast(newIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                    }
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0157);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0157Listener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateErrorPopupPU0157Listener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0157_STATE_CHANGE_PARAM,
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
