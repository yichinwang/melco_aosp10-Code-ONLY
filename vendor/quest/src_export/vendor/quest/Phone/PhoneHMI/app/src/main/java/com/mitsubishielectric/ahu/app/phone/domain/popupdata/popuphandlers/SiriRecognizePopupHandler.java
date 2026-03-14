/**
 * @file      SiriRecognizePopupHandler.java
 * @brief     Class used to notify user when a successful pairing takes place and the head unit
 *            recognizes the Siri device. SID : PU0255 .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Rijo K Jose
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to notify user when a successful pairing takes place and the head unit
 *        recognizes the Siri device. SID : PU0255 .
 */
public class SiriRecognizePopupHandler extends PopupBaseHandler
        implements PopupHandlerListener, ExtPopupNotificationListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static ConcurrentHashMap<Integer, SiriRecognizePopupHandler> sReceiptInstanceMap =
            new ConcurrentHashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.SIRI_RECOGNIZE_POPUP_DISPLAY_TIME;

    /**
     * String constant to button action ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Names of action OK
     */
    private static final String NAME_OK = "button_ok";

    /**
     * Names of action CLOSE
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Stores user interaction details.
     */
    private boolean mIsUserInteraction;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Intent corresponding to popup click event OK
     */
    private Intent mIntentOk;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * @brief Constructor of SiriRecognizePopupHandler.
     * @param context : Instance of Context.
     */
    public SiriRecognizePopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        setPopupAction();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup action.
     */
    private void setPopupAction() {
        TraceLog.entryLog();
        setPopupUserAction(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Display popup
     * @param bundle : Bundle to pass to the popup
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PSCPH_SHOW_POPUP);
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        if (receiptList.size() > PhoneHmiConstants.CONSTANT_ZERO) {
            for (Integer receipts : receiptList) {
                cancelPopup(receipts);
            }
        }
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .one_button_popup_with_two_message_phone);
            views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
            mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one,
                    ACTION_OK, views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close,
                    ACTION_CLOSE, views);
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);
            int[] buttonIds = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            int popupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                    this, this, popupType));
            mLogUtility.info(PhoneHmiLogIds.PSCPH_SHOW_POPUP_RECEIPT, receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "siri recognize popup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        String siriRecognizeTitle = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SiriPopup.SIRI_RECOGNIZE_TITLE);
        String siriRecognizeText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SiriPopup.SIRI_RECOGNIZE_TEXT);
        String siriRecognizeSecondText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SiriPopup.SIRI_RECOGNIZE_SEC_TEXT);
        String ok = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SecondPhoneScreen.PHONE_BUTTON_OK);
        remoteViews.setTextViewText(R.id.text_view_title, siriRecognizeTitle);
        remoteViews.setTextViewText(R.id.text_view_message1, siriRecognizeText);
        remoteViews.setTextViewText(R.id.text_view_message2, siriRecognizeSecondText);
        remoteViews.setTextViewText(R.id.button_one, ok);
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
                SiriRecognizePopupHandlerPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Method used to set the user interaction event.
     * @param status : Status of yes press.
     *
     */
    public void setPopupUserAction(boolean status) {
        TraceLog.entryLog();
        mIsUserInteraction = status;
        mLogUtility.info(PhoneHmiLogIds.PH_SIRI_RECOGNIZE_HANDLER_SET_USER_ACTION, mIsUserInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsUserInteraction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_SIRI_RECOGNIZE_HANDLER_IS_USER_INTERACTED,
                mIsUserInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsUserInteraction = " + mIsUserInteraction);
        TraceLog.exitLog();
        return mIsUserInteraction;
    }

    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        mLogUtility.info(PhoneHmiLogIds.PSCPH_CANCEL_POPUP, receipt);
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link SiriRecognizePopupHandler}
     */
    public void setReceiptNumber(int receipt, SiriRecognizePopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentOk, receipt);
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
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        mLogUtility.info(PhoneHmiLogIds.PSCPH_CANCEL_POPUP, new Integer[]{receipt, cancelReturn
                ? PhoneHmiConstants.CONSTANT_ONE : PhoneHmiConstants.CONSTANT_ZERO});
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
        return cancelReturn;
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
        mLogUtility.info(PhoneHmiLogIds.PSCPH_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            if (!isUserInteracted()) {
                decideConnectionProgress(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for SiriRecognizePopupHandler popup.
     */
    public static class SiriRecognizePopupHandlerPopupReceiver extends BroadcastReceiver {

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
                    SiriRecognizePopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    //PU0256 (SiriReadyPopup) popup removed as part of CACAQ-15518 implementation
                    switch (action) {
                        case ACTION_CLOSE:
                        case ACTION_OK:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.cancelPopup(receipt);
                            popupHandler.decideConnectionProgress(true);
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
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and SiriRecognizePopupHandler
     */
    public static HashMap<Integer, SiriRecognizePopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Method used to decide connection progress.
     * @param isUserInteracted : Contains the user interacted details.
     */
    private void decideConnectionProgress(boolean isUserInteracted) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_DECIDE_CONNECTION_PROGRESS_TRIGGERED);
        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            if (deviceData != null) {
                mDeviceDetailsPresenter.decideConnectionProcess(deviceData, true,
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, isUserInteracted);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                mLogUtility.warn(PhoneHmiLogIds.SRZPH_DCP_DVC_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.SRZPH_DCP_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }
}


