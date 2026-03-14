/**
 * @file DeviceConnectionErrorHandler.java
 * @brief Class used to denote device connection error screen.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Vishnu Muraleedharan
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to denote device connection error screen.
 */
public class DeviceConnectionErrorHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, DeviceConnectionErrorHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.CONNECTION_ERROR_POPUP_PRIORITY;

    /**
     * String constant to hold button action ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Names of action ok
     */
    private static final String NAME_OK = "button_ok";

    /**
     * Names of action close
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility
            .PONE_HMI_FUNCTION_ID);

    /**
     * Variable to keep static instance of DeviceConnectionErrorHandler
     */
    private static DeviceConnectionErrorHandler sInstance;

    /**
     * Variable to store ReceiptNumber of popup
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event ok.
     */
    private Intent mIntentOk;

    /**
     * Intent corresponding to popup click event close.
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * String to denote the device name.
     */
    private String mDeviceName = PhoneHmiConstants.STRING_EMPTY;

    /**
     * String to denote the device id.
     */
    private String mDeviceId = PhoneHmiConstants.STRING_EMPTY;

    /**
     *  Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public DeviceConnectionErrorHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : Status of show popup.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            mDeviceName = bundle.getString(DeviceConstants.BUNDLE_CONNECTED_PHONE_NAME);
            mDeviceId = bundle.getString(DeviceConstants.BUNDLE_CONNECTED_PHONE_ID);
            RemoteViews views;
            int[] buttonIds;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P Pu005");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup);
                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one, ACTION_OK, views);
                mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close,
                        ACTION_CLOSE, views);

                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};


            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P Pu005");

                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .popup_one_button);

                mIntentOk = setRemoteViewButton(NAME_OK, R.id.btn_ok, ACTION_OK, views);
                mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.relative_layout_close,
                        ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.btn_ok, R.id.relative_layout_close};
            }

            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            //CACAQ-11000 : Device connection error popup timeout set to 3 seconds
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(PhoneHmiConstants.DEVICE_ERROR_TIMER)
                    .setContent(views).setUserOperation(true).setCanceledOnTouchOutside(true);


            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                    PhoneHmiConstants.PhonePopupIds.DEVICE_CONNECTION_ERROR_POPUP));
            sReceiptNumber = receipt;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL, "DeviceConnectionErrorHandler showPopup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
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
        onClickIntent.setClass(mContext.getApplicationContext(), DeviceConnectionErrorReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        mDeviceName = PhoneUtilities.checkDeviceName(mContext, mDeviceName);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_DEVICE_NAME, mDeviceName);
        String messagePart1 = String.format(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.DeviceErrorPopup.CONNECTION_ERROR_MESSAGE), mDeviceName);
        String messagePart2 = PhoneHmiConstants.STRING_EMPTY;
        String ok = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .DndPopup.OK);
        if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            remoteViews.setTextViewText(R.id.text_view_message, messagePart1);
            remoteViews.setTextViewText(R.id.button_one, ok);

        } else {
            remoteViews.setTextViewText(R.id.txt_message, messagePart1);
            remoteViews.setTextViewText(R.id.tv_message, messagePart2);
            remoteViews.setTextViewText(R.id.btn_ok, ok);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_SHOW_COMPLETE_RECEIPT, receipt);
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link DeviceConnectionErrorHandler}
     */
    public void setReceiptNumber(int receipt, DeviceConnectionErrorHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler "
                + "= [" + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_SET_RECEIPT_NUMBER_RECEIPT,
                receipt);
        if (popupHandler != null) {
            sLogUtility.info(PhoneHmiLogIds
                    .DEVICE_CONNECTION_ERROR_POPUP_SET_RECEIPT_NUMBER_POPUP_HANDLER, popupHandler
                    .toString());
        }
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        PopupManager.getInstance().registerIntent(mIntentOk, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked to collect data for list view in popups
     * @param position : List item position
     * @param receiptNumber : Receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_POPUP_LIST_ITEM_VIEW_INFO,
                new Integer[]{position, receiptNumber, resourceId},
                "position,receiptNumber,resourceId");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Invoked on interaction of  seek bar in popup
     * @param i i denotes initial state.
     * @param i1 i1 denotes first state.
     * @param i2 i2 denotes second state.
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_SEEKBAR_PROGRESS_CHANGED,
                new Integer[]{i, i1, i2}, "i,i1,i2");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup state changes
     * @param displayStatus : Display status of popup
     * @param extInfo : extInfo sent to popup
     * @param receiptNumber : receipt number of popup
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_ON_STATE_CHANGED,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");

        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            sReceiptInstanceMap.put(receiptNumber, this);
            mPopupPresenter.setShownDeviceDataMapList(mDeviceId, mDeviceName);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mPopupPresenter.removeShownDeviceDataMapList(mDeviceId);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.DEVICE_CONNECTION_ERROR_POPUP, receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid display status");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_INVALID_DISPLAY_STATUS,
                    "Invalid display status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for DeviceConnectionError Popup.
     */
    public static class DeviceConnectionErrorReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = "
                        + intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                sLogUtility.info(PhoneHmiLogIds.RECEIPT_NUMBER, receipt);
                sLogUtility.info(PhoneHmiLogIds.INTENT_ACTION, intent.getAction());
                if (sReceiptInstanceMap != null && sReceiptInstanceMap.containsKey(receipt)) {
                    DeviceConnectionErrorHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_CLOSE:
                        case ACTION_OK:
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : "
                                    + action);
                            sLogUtility.info(PhoneHmiLogIds.INVALID_SWITCH_CASE,
                                    "DeviceConnectionErrorReceiver invalid case");
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain "
                            + receipt);
                    sLogUtility.info(PhoneHmiLogIds.RECEIPT_MAP_DOESNOT_CONTAIN_RECEIPT,
                            "sReceiptInstanceMap doesn't contain ");
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to cancel the popup.
     * @param receipt : receipt number.
     * @return boolean : Return the cancel popup status.
     */
    private boolean cancelPopup(int receipt) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.RECEIPT_NUMBER, receipt,
                "connection error cancel popup receipt");
        boolean cancelPopupStatus = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_CANCEL_RETURN, cancelPopupStatus);
        if (!cancelPopupStatus) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
        TraceLog.exitLog();
        return cancelPopupStatus;
    }

    /**
     * @brief Method to check if the popup is already shown or not
     * @param bundle : Instance of Bundle
     * @return boolean : true if popup is shown
     */
    public boolean isAlreadyShown(Bundle bundle) {
        TraceLog.entryLog();
        boolean status = mPopupPresenter.isSamePopupShown(bundle);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTION_ERROR_POPUP_ALREADY_SHOWN, status);
        TraceLog.exitLog();
        return status;
    }
}


