/**
 * @file        PreviousConnectionLostHandler.java
 * @brief       Class used to handle previous connection lost screen.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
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
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to handle previous connection lost screen.
 */
public class PreviousConnectionLostHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, PreviousConnectionLostHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.CONNECTION_ERROR_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.CONNECTION_LOST_POPUP_TIME_OUT;

    /**
     * String constant to hold button action ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * variable to store ReceiptNumber.
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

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
     * Instance of Context.
     */
    private Context mContext;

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
     * String to denote the device name.
     */
    private String mPreviousDeviceName = PhoneHmiConstants.STRING_EMPTY;

    /**
     * String to denote the device type.
     */
    private String mDeviceType = PhoneHmiConstants.STRING_EMPTY;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public PreviousConnectionLostHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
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
            mPreviousDeviceName = bundle.getString(DeviceConstants.BUNDLE_DISCONNECTED_NAME);
            mDeviceType = bundle.getString(DeviceConstants.BUNDLE_CONNECTED_PHONE_TYPE);
            RemoteViews views;
            views = new RemoteViews(mContext.getPackageName(), R.layout
                    .one_button_popup);
            views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
            views.setViewVisibility(R.id.image_view_icon_layout_back, View.INVISIBLE);
            views.setViewVisibility(R.id.button_one, View.INVISIBLE);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close,
                    ACTION_CLOSE, views);
            setRemoteViewText(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);
            int[] buttonIds = new int[]{R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this,
                    this, PhoneHmiConstants.PhonePopupIds.PREVIOUS_CONNECTION_LOST_POPUP));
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
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), PreviousConnectionLostReceiver.class);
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
        String textBasedOnProfiles = DeviceConstants.STRING_EMPTY;
        mDeviceName = PhoneUtilities.checkDeviceName(mContext, mDeviceName);
        mPreviousDeviceName = PhoneUtilities.checkDeviceName(mContext, mPreviousDeviceName);
        //showing previous connection lost popup based on current connected profiles(HFP/A2DP?Both)
        if (mDeviceType != null) {
            String currentPhoneNameConcat = (mDeviceName.length() > PhoneHmiConstants.DEVICE_NAME_MAX_LENGTH)
                    ? PhoneHmiConstants.STRING_CONCAT_SYMBOL
                    : PhoneHmiConstants.EMPTY_SPACE;
            String selectedPhoneNameConcat = (mPreviousDeviceName.length() > PhoneHmiConstants.DEVICE_NAME_MAX_LENGTH)
                    ? PhoneHmiConstants.STRING_CONCAT_SYMBOL
                    : PhoneHmiConstants.EMPTY_SPACE;

            switch (mDeviceType) {
                case DeviceConstants.PHONE:
                    textBasedOnProfiles = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.DeviceErrorPopup.CONNECTION_LOST_PHONE), mDeviceName,
                            currentPhoneNameConcat, mPreviousDeviceName, selectedPhoneNameConcat);
                    break;
                case DeviceConstants.AUDIO:
                    textBasedOnProfiles = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.DeviceErrorPopup.CONNECTION_LOST_AUDIO), mDeviceName,
                            currentPhoneNameConcat, mPreviousDeviceName, selectedPhoneNameConcat);
                    break;
                case DeviceConstants.PHONEANDAUDIO:
                    textBasedOnProfiles = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.DeviceErrorPopup.CONNECTION_LOST_PHONE_AND_AUDIO), mDeviceName,
                            currentPhoneNameConcat, mPreviousDeviceName, selectedPhoneNameConcat);
                    break;
                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid case : ");
                    break;
            }
        }
        sLogUtility.info(PhoneHmiLogIds.PREVIOUS_CONNECTION_LOST_POPUP_DEVICE_NAME, mDeviceName);
        sLogUtility.info(PhoneHmiLogIds.PREVIOUS_CONNECTION_LOST_POPUP_DEVICE_TYPE, mDeviceType);
        sLogUtility.info(PhoneHmiLogIds.PREVIOUS_CONNECTION_LOST_POPUP_DEVICE_PR_NAME, mPreviousDeviceName);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceType" + mDeviceType);
        //String messagePart2 = PhoneHmiConstants.STRING_EMPTY;
        remoteViews.setTextViewText(R.id.text_view_message, textBasedOnProfiles);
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
    public void setReceiptNumber(int receipt, PreviousConnectionLostHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.CONNECTION_LOST_POPUP_SET_RECEIPT_NUMBER_RECEIPT,
                receipt);
        if (popupHandler != null) {
            sLogUtility.info(PhoneHmiLogIds
                    .CONNECTION_LOST_POPUP_SET_RECEIPT_NUMBER_POPUP_HANDLER, popupHandler
                    .toString());
        }
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(PhoneHmiLogIds.CONNECTION_LOST_POPUP_POPUP_LIST_ITEM_VIEW_INFO,
                new Integer[]{position, receiptNumber, resourceId},
                "position,receiptNumber,resourceId");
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
        sLogUtility.info(PhoneHmiLogIds.CONNECTION_LOST_POPUP_SEEKBAR_PROGRESS_CHANGED,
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
        sLogUtility.info(PhoneHmiLogIds.CONNECTION_LOST_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.PREVIOUS_CONNECTION_LOST_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.PREVIOUS_CONNECTION_LOST_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneConstants.TAG, "invalid status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                dismissPopup();
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sReceiptNumber = receiptNumber;
                dismissPopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     *@brief Method to dismiss popup
     */
    private static void dismissPopup() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
            sLogUtility.info(PhoneHmiLogIds.CONNECTION_LOST_POPUP_CANCEL_POPUP, sReceiptNumber,
                    "cancelling popup = [" + sReceiptNumber + "]");
            boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.CONNECTION_LOST_POPUP_CANCEL_RETURN, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("dismissPopup:RemoteException", exception);
            sLogUtility.warn(PhoneHmiLogIds.CONNECTION_LOST_POPUP_EXCEPTION, exception.getMessage(),
                    " " + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for PreviousConnectionLost Popup.
     */
    public static class PreviousConnectionLostReceiver extends BroadcastReceiver {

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
                String action = intent.getAction();
                switch (action) {
                    case ACTION_CLOSE:
                    case ACTION_OK:
                        handleClick();
                        break;

                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : "
                                + action);
                        sLogUtility.info(PhoneHmiLogIds.INVALID_SWITCH_CASE,
                                "PreviousConnectionLostReceiver invalid case");
                        break;
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.CONNECTION_LOST_SHOW_POPUP_INTENT_NULL,
                        "PreviousConnectionLostPopupHandler onRecieve intent null",
                        "PreviousConnectionLostPopupHandler onRecieve intent null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup buttons clicked
         */
        private void handleClick() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                dismissPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.CONNECTION_LOST_POPUP_INVALID_ID, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}


