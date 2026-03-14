/**
 * @file      SiriNotAvailablePopupHandler.java
 * @brief     Class used to notify user when siri is not available. SID : PU0274 .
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
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to notify user when siri is not available. SID : PU0274 .
 */
public class SiriNotAvailablePopupHandler extends PopupBaseHandler
        implements PopupHandlerListener, ExtPopupNotificationListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static ConcurrentHashMap<Integer, SiriNotAvailablePopupHandler> sReceiptInstanceMap =
            new ConcurrentHashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.SIRI_NOT_AVAILABLE_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.SIRI_NOT_AVAILABLE_POPUP_DISPLAY_TIME;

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
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event OK
     */
    private Intent mIntentOk;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;
    /**
     * Driver distraction presenter instance,
     */
    private final IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * @brief Constructor of SiriNotAvailablePopupHandler.
     * @param context : Instance of Context.
     */
    public SiriNotAvailablePopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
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
                    .one_button_popup);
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
                    "siri not available popup",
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
        String siriNotAvailableTitle = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SiriPopup.SIRI_NOT_AVAILABLE_TITLE);
        String siriNotAvailableText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SiriPopup.SIRI_NOT_AVAILABLE_TEXT);
        String ok = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SecondPhoneScreen.PHONE_BUTTON_OK);
        remoteViews.setTextViewText(R.id.text_view_title, siriNotAvailableTitle);
        remoteViews.setTextViewText(R.id.text_view_message, siriNotAvailableText);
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
                SiriNotAvailablePopupHandlerPopupReceiver.class);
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
     * @param popupHandler : Instance of {@link SiriNotAvailablePopupHandler}
     */
    public void setReceiptNumber(int receipt, SiriNotAvailablePopupHandler popupHandler) {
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DisplayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        mLogUtility.info(PhoneHmiLogIds.PSCPH_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        //If Siri popup is displayed, set the display status to true
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                == PopupConstants.DISPLAY_STATUS_REMAIN) {
            mDeviceDetailsPresenter.setSiriNotAvailableStatus(true);
        }
        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            mDeviceDetailsPresenter.setSiriNotAvailableStatus(false);
            sReceiptCancelMap.remove(receiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Ecall or Assist call Popup.
     */
    public static class SiriNotAvailablePopupHandlerPopupReceiver extends BroadcastReceiver {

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
                    SiriNotAvailablePopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    switch (action) {
                        case ACTION_CLOSE:
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_OK:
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
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and SiriNotAvailablePopupHandler
     */
    public static HashMap<Integer, SiriNotAvailablePopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }
}


