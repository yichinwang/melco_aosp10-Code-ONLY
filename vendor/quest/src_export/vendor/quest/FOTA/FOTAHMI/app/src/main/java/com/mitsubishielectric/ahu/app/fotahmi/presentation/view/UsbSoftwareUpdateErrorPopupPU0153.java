/**
 * @file        UsbSoftwareUpdateErrorPopupPU0153.java
 * @brief       UsbSoftwareUpdateErrorPopupPU0153 is used to show usb software update same
 *              and lower version error popup, SID:Software_Update_PU0153.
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
 * @brief UsbSoftwareUpdateErrorPopupPU0153 is used to show software update usb error message popup.
 */

public class UsbSoftwareUpdateErrorPopupPU0153 extends SoftwareUpdateBasePopupHandler {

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
     * Instance of ErrorMessage.
     */
    private String mErrorMessage;

    /**
     * Instance of UsbSoftwareUpdateErrorPopupPU0153Listener.
     */
    private UsbSoftwareUpdateErrorPopupPU0153Listener mUsbSoftwareUpdateErrorPopupPU0153Listener = new
            UsbSoftwareUpdateErrorPopupPU0153Listener();

    /**
     * Instance of UsbSoftwareUpdateErrorPopupPU0153Receiver.
     */
    private UsbSoftwareUpdateErrorPopupPU0153Receiver mUsbSoftwareUpdateErrorPopupPU0153Receiver;

    /**
     * @brief Constructor for UsbSoftwareUpdateErrorPopupPU0153.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateErrorPopupPU0153(Context context) {
        super(context);
        mUsbSoftwareUpdateErrorPopupPU0153Receiver = new UsbSoftwareUpdateErrorPopupPU0153Receiver();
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
            mContext.registerReceiver(mUsbSoftwareUpdateErrorPopupPU0153Receiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mUsbSoftwareUpdateErrorPopupPU0153Receiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbSoftwareUpdateErrorPopUpPU0153 unRegisterReceiver mContext is null");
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


            String version = softwareUpdateData.getErrorMessage();
            String mCurrentVersion = null;
            String mUpdateTo = null;
            if (softwareUpdateData.isSameVersion()) {
                mCurrentVersion = String.format(FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CURRENTTEXT), version);

                mUpdateTo = String.format(FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATETO_TEXT), version);

                mErrorMessage = FotaUtilities
                        .getResourceString(mContext, FotaStringConstants
                                .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATENOTAVAILABLE_SAME_TEXT);
            } else {
                String[] versionCodes = version.split(",");
                if (versionCodes != null) {
                    if (versionCodes.length == 2) {
                        mCurrentVersion = String.format(FotaUtilities.getResourceString(mContext,
                               FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CURRENTTEXT),
                               versionCodes[1]);
                        mUpdateTo = String.format(FotaUtilities.getResourceString(mContext,
                               FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATETO_TEXT),
                               versionCodes[0]);
                        mErrorMessage = FotaUtilities
                                .getResourceString(mContext, FotaStringConstants
                                        .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATENOTAVAILABLE_LOWER_TEXT);
                    } else if (versionCodes.length == 1) {
                        mCurrentVersion = String.format(FotaUtilities.getResourceString(mContext,
                                FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CURRENTTEXT),
                                versionCodes[0]);

                        mUpdateTo = String.format(FotaUtilities.getResourceString(mContext,
                                FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATETO_TEXT),
                                versionCodes[0]);
                        mErrorMessage = FotaUtilities
                                .getResourceString(mContext, FotaStringConstants
                                        .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATENOTAVAILABLE_LOWER_TEXT);
                    } else {
                        sLogUtility.info(FotaHmiLogIds.VERSIONCODE_LENGTH_ZERO,
                                "versionCodes length: zero",
                                FotaHmiConstants.TAG + "versionCodes length: zero");
                    }
                } else {
                    sLogUtility.info(FotaHmiLogIds.VERSIONCODE_NULL,
                            "versionCodes: null",
                            FotaHmiConstants.TAG + "versionCodes: null");
                }
            }

            String mTextOkButton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_OK);


            // Click event for ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, UsbSoftwareUpdateErrorPopupPU0153Receiver.class);
            okButtonIntent.setAction(ACTION_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, UsbSoftwareUpdateErrorPopupPU0153Receiver.class);
            closeButtonIntent.setAction(ACTION_OK);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message_software_update);
                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.text_view_message, mCurrentVersion);
                views.setTextViewText(R.id.text_view_message2, mUpdateTo);
                views.setTextViewText(R.id.button_one, mTextOkButton);
                views.setTextViewText(R.id.text_view_message3, mErrorMessage);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);

                buttonIds = new int[] { R.id.image_view_icon_close, R.id.button_one};

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_error_popup_pu0153);
                views.setTextViewText(R.id.text_software_update, mTextTitle);
                views.setTextViewText(R.id.text_current_version, mCurrentVersion);
                views.setTextViewText(R.id.text_updateto, mUpdateTo);
                views.setTextViewText(R.id.text_error_message, mErrorMessage);
                views.setTextViewText(R.id.button_error_ok, mTextOkButton);

                views.setOnClickPendingIntent(R.id.button_error_ok, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);

                buttonIds = new int[] { R.id.button_error_ok, R.id.linear_layout_image_close};

            }


            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0153,
                            reqInfo, mUsbSoftwareUpdateErrorPopupPU0153Listener);
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0153_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0153);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0153Receiver is used to handle button events.
     */
    public static class UsbSoftwareUpdateErrorPopupPU0153Receiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0153_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + "Received receipt number" + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0153_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0153);
                }
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0153Listener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateErrorPopupPU0153Listener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0153_STATE_CHANGE_PARAM,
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
