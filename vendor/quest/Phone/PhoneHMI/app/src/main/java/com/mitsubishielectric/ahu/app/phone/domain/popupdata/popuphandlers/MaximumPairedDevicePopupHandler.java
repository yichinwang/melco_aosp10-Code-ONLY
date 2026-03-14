/**
 * @file        MaximumPairedDevicePopupHandler.java
 * @brief       Class used to notify user when attempt to pair a new device when the device list is full.
 *              SID : PU0064.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Joel Joseph
 */


package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to notify user when max paired devices are available. SID : PU0064 .
 */
public class MaximumPairedDevicePopupHandler extends PopupBaseHandler
        implements PopupHandlerListener, ExtPopupNotificationListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static ConcurrentHashMap<Integer, MaximumPairedDevicePopupHandler> sReceiptInstanceMap =
            new ConcurrentHashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.MAXIMUM_PAIRED_DEVICE_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.MAXIMUM_PAIRED_DEVICE_DISPLAY_TIME;

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";

    /**
     * String constant to button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Names of action Yes
     */
    private static final String NAME_YES = "button_yes";

    /**
     * Names of action No
     */
    private static final String NAME_NO = "button_no";

    /**
     * Names of action CLOSE
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * Stores deviceId of newly paired device
     */
    private static String sNewDeviceId;

    /**
     * Variable to check whether connection is wired or wireless
     */
    private static boolean sIsWired;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event YES
     */
    private Intent mIntentYes;

    /**
     * Intent corresponding to popup click event NO
     */
    private Intent mIntentNo;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * Variable to denote user interacted event.
     */
    private boolean mPopupUserAction;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * String to denote the device name.
     */
    private String mLeastDeviceName = PhoneHmiConstants.STRING_EMPTY;

    /**
     * Instance of Bundle
     */
    private Bundle mBundle;

    /**
     * @brief Constructor of MaximumPairedDevicePopupHandler.
     * @param context : Instance of Context.
     */
    public MaximumPairedDevicePopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Display popup
     * @param bundle : Bundle to pass to the popup
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.MPDPH_SHOW_POPUP);
        mBundle = bundle;
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        if (receiptList.size() > PhoneHmiConstants.CONSTANT_ZERO) {
            for (Integer receipts : receiptList) {
                cancelPopup(receipts);
            }
        }
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            mLeastDeviceName = bundle.getString(DeviceConstants.BUNDLE_LEAST_CONNECTED_DEVICE_NAME);
            sNewDeviceId = bundle.getString(DeviceConstants.BUNDLE_NEWLY_CONNECTED_DEVICE_ID);
            sIsWired = bundle.getBoolean(DeviceConstants.BUNDLE_CHECK_IS_WIRED);
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup_with_two_message);
            mIntentYes = setRemoteViewButton(NAME_YES, R.id.button_one,
                    ACTION_YES, views);
            mIntentNo = setRemoteViewButton(NAME_NO, R.id.button_two,
                    ACTION_NO, views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close,
                    ACTION_CLOSE, views);
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);
            int[] buttonIds = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                    this, this,
                    PhoneHmiConstants.PhonePopupIds.MAX_PAIRED_DEVICE_POPUP, true));
            mLogUtility.info(PhoneHmiLogIds.MPDPH_SHOW_POPUP_RECEIPT, receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "max paired device popup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Returns bundle of this popup
     * @return Instance of {@link Bundle}
     */
    public Bundle getBundle() {
        return mBundle;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        mLeastDeviceName = PhoneUtilities.checkDeviceName(mContext, mLeastDeviceName);
        String maxPairedDeviceHeader = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .MaximumPairedPopup.MAX_PAIRED_DEVICE_HEADER_TEXT);
        String maxPairedDeviceTitle1 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .MaximumPairedPopup.MAX_PAIRED_DEVICE_TITLE1_TEXT);
        String maxPairedDeviceTitle2 = String.format(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .MaximumPairedPopup.MAX_PAIRED_DEVICE_TITLE2_TEXT), mLeastDeviceName);
        String yes = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_YES);
        String no = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_NO);
        remoteViews.setTextViewText(R.id.text_view_title, maxPairedDeviceHeader);
        remoteViews.setTextViewText(R.id.text_view_message1, maxPairedDeviceTitle1);
        remoteViews.setTextViewText(R.id.text_view_message2, maxPairedDeviceTitle2);
        remoteViews.setTextViewText(R.id.button_one, yes);
        remoteViews.setTextViewText(R.id.button_two, no);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull
            RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext,
                MaximiumPairedDevicePopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        ++mPendingIntentReqId;
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        mLogUtility.info(PhoneHmiLogIds.MPDPH_CANCEL_POPUP, receipt);
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
            setPopupUserAction(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the user interaction event.
     * @param status : Status of yes press.
     *
     */
    public void setPopupUserAction(boolean status) {
        TraceLog.entryLog();
        mPopupUserAction = status;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPopupUserAction;

    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link MaximumPairedDevicePopupHandler}
     */
    public void setReceiptNumber(int receipt, MaximumPairedDevicePopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
        PopupManager.getInstance().registerIntent(mIntentNo, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     * @return boolean : Return the cancel popup status.
     */
    public boolean cancelPopup(int receipt) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.MPDPH_CANCEL_POPUP_RECEIPT, receipt);
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        mLogUtility.info(PhoneHmiLogIds.MPDPH_CANCEL_POPUP_RECEIPT_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
        return cancelReturn;
    }

    /**
     * @brief Invoked when the popup state changes
     * @param displayStatus : Display status of popup
     * @param extInfo : extInfo sent to popup
     * @param receiptNumber : receipt number of popup
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber_ = [" + receiptNumber + "]");
        mLogUtility.info(PhoneHmiLogIds.MPDPH_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        if (sReceiptCancelMap.containsKey(receiptNumber)
                && (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                == PopupConstants.DISPLAY_STATUS_REMAIN)) {
            cancelPopup(receiptNumber);
        }
        // Setting the max. paired popup status to true if display status is show or remain.
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                == PopupConstants.DISPLAY_STATUS_REMAIN) {
            mDeviceDetailsPresenter.setMaxPairStatus(true);
            mDeviceDetailsPresenter.setNewDeviceDetails(sNewDeviceId, sIsWired);
        }
        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            mDeviceDetailsPresenter.setMaxPairStatus(false);
            if (!isUserInteracted()) {
                handleClickNo(sNewDeviceId, sIsWired);
            }
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(
                    PhoneHmiConstants.PhonePopupIds.MAX_PAIRED_DEVICE_POPUP, receiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Maximum Paired device Popup.
     */
    public static class MaximiumPairedDevicePopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + action);
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    MaximumPairedDevicePopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    switch (action) {
                        case ACTION_YES:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.cancelPopup(receipt);
                            popupHandler.handleClickYes(sNewDeviceId, sIsWired);
                            break;

                        case ACTION_CLOSE:
                        case ACTION_NO:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.handleClickNo(sNewDeviceId, sIsWired);
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to check if the popup is already shown or not
     * @param bundle : Instance of Bundle
     * @return boolean : true if popup is shown
     */
    public boolean isAlreadyShown(Bundle bundle) {
        TraceLog.entryLog();
        boolean status = mPopupPresenter.isSamePopupShown(bundle);
        mLogUtility.info(PhoneHmiLogIds.MAX_PAIRED_DEVICE_POPUP_ALREADY_SHOWN, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Max_Paired_device_Popup_already_shown_status" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Invoked when popup is clicked yes
     * @param deviceId : deviceId of the newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    private void handleClickYes(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.MPDPH_HANDLE_CLICK_YES);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Max_Paired_device_Popup_Yes_Clicked");
        mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_PAIRING_PROGRESS_PAGE);
        if (deviceId != null) {
            mLogUtility.info(PhoneHmiLogIds.MPDPH_HANDLE_CLICK_YES_NEW_DEVICE_ID, deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Newly_added_deviceId : " + deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleClickYes_isWired" + isWired);
            mLogUtility.info(PhoneHmiLogIds.MPDPH_HANDLE_CLICK_YES_IS_WIRED, isWired);
            mDeviceDetailsPresenter.performClickYesMaxPaired(deviceId, isWired);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                    "deviceData ", "deviceData is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup is clicked no
     * @param deviceId : deviceId of the newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    private void handleClickNo(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.MPDPH_HANDLE_CLICK_NO);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Max_Paired_device_Popup_No_Clicked");
        if (deviceId != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Newly_added_deviceId : " + deviceId);
            mLogUtility.info(PhoneHmiLogIds.MPDPH_HANDLE_CLICK_NO_NEW_DEVICE_ID, deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleClickNo_isWired" + isWired);
            mLogUtility.info(PhoneHmiLogIds.MPDPH_HANDLE_CLICK_NO_IS_WIRED, isWired);
            mDeviceDetailsPresenter.performClickNoMaxPaired(deviceId, isWired);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData  is null!");
            mLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                    "deviceData", "deviceData is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map
     * @return HashMap : returns a map of receipts and MaximumPairedDevicePopupHandler
     */
    public static HashMap<Integer, MaximumPairedDevicePopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }
}


