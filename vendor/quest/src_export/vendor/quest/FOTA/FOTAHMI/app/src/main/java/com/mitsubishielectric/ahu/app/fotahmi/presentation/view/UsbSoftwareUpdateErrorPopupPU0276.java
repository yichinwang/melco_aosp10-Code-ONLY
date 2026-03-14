/**
 * @file        UsbSoftwareUpdateErrorPopupPU0276.java
 * @brief       UsbSoftwareUpdateErrorPopupPU0276 is used to show usb software update failed
 *              error popup, SID:Software_Update_PU0276.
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
 * @brief UsbSoftwareUpdateErrorPopupPU0276 is used to show software update failed error message popup.
 */
public class UsbSoftwareUpdateErrorPopupPU0276 extends SoftwareUpdateBasePopupHandler {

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
    private static final String ACTION_CLOSE = "com.softwareupdate.action.CLOSE_BUTTON";

    /**
     * Constant to denote update popup Ok button action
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
     * Instance of UsbSoftwareUpdateErrorPopupListener.
     */
    private UsbSoftwareUpdateErrorPopupListener mUsbSoftwareUpdateErrorPopupListener = new
            UsbSoftwareUpdateErrorPopupListener();

    /**
     * Instance of UsbSoftwareUpdateErrorPopupPU0276Receiver.
     */
    private UsbSoftwareUpdateErrorPopupPU0276Receiver mUsbSoftwareUpdateErrorPopupPU0276Receiver;


    /**
     * @brief Constructor for UsbSoftwareUpdateErrorPopupPU0276.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateErrorPopupPU0276(Context context) {
        super(context);
        mUsbSoftwareUpdateErrorPopupPU0276Receiver = new UsbSoftwareUpdateErrorPopupPU0276Receiver();
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_CLOSE);
        intentFilter.addAction(ACTION_OK);
        if (mContext != null) {
            mContext.registerReceiver(mUsbSoftwareUpdateErrorPopupPU0276Receiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mUsbSoftwareUpdateErrorPopupPU0276Receiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbSoftwareUpdateErrorPopUpPU0276 unRegisterReceiver mContext is null");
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
            String mTextErrorMsg = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_ERROR_MSG_TEXT);
            String mTextOkButton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_OK);

            String errorMessage = softwareUpdateData.getErrorMessage();
            String mTextErrorCode = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_POPUP_ERROR_CODE), errorMessage);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, UsbSoftwareUpdateErrorPopupPU0276Receiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, UsbSoftwareUpdateErrorPopupPU0276Receiver.class);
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
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setTextViewText(R.id.text_view_message3, mTextErrorCode);

                buttonIds = new int[] { R.id.image_view_icon_close, R.id.button_one};

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_error_popup_pu0276);
                views.setTextViewText(R.id.text_software_update, mTextTitle);
                views.setTextViewText(R.id.text_update_failed, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_software_update_error_msg, mTextErrorMsg);
                views.setTextViewText(R.id.button_update_ok, mTextOkButton);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_update_ok, okButtonPendingIntent);
                views.setTextViewText(R.id.text_view_software_update_error_code, mTextErrorCode);

                buttonIds = new int[] { R.id.linear_layout_image_close, R.id.button_update_ok};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0276,
                    reqInfo, mUsbSoftwareUpdateErrorPopupListener);
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0276_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0276);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0276Receiver is used to handle button events.
     */
    public static class UsbSoftwareUpdateErrorPopupPU0276Receiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0276_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + "Received receipt number" + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0276_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0276);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateErrorPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0276_STATE_CHANGE_PARAM,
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
