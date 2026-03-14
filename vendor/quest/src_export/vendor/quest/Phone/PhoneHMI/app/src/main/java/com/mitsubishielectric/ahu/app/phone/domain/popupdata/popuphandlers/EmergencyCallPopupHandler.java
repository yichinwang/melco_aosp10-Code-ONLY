
/**
 * @file      EmergencyCallPopupHandler.java
 * @brief     Class used to notify user while in emergency call : ecall or assist call.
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
 * @brief Class used to notify user while in emergency call : ecall or assist call. SID : PU0746,PU0784.
 */
public class EmergencyCallPopupHandler extends PopupBaseHandler
        implements PopupHandlerListener, ExtPopupNotificationListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
            new ConcurrentHashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.EMERGENCY_CALL_POPUP_DISPLAY_TIME;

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
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * @brief Constructor of EmergencyCallPopupHandler.
     * @param context : Instance of Context.
     */
    public EmergencyCallPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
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
        mLogUtility.info(PhoneHmiLogIds.PSCPH_SHOW_POPUP);
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        if (receiptList.size() > PhoneHmiConstants.CONST_NUMBER_ZERO) {
            for (Integer receipts : receiptList) {
                cancelPopup(receipts);
            }
        }
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {

            RemoteViews views;
            //CACDF-151223: Emergency call popup is different in different screen
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "For all Screensize");
            views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_centered_two_message);
            views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
            mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one,
                    ACTION_OK, views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close,
                    ACTION_CLOSE, views);
            setRemoteViewText(views, bundle);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.EMERGENCY_CALL_POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);
            reqInfo.setOperationEnabled(true);
            int[] buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabledParts(buttonIds);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                    this, this,
                    PhoneHmiConstants.PhonePopupIds.ECALL_POPUP));
            mLogUtility.info(PhoneHmiLogIds.PSCPH_SHOW_POPUP_RECEIPT, receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "context null");
            mLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "emergency call popup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     * @param bundle : Bundle which contains the data.
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews, Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null && bundle.containsKey(DeviceConstants.BUNDLE_POPUP_MESSAGE)) {
            int emergencyCallType = bundle.getInt(DeviceConstants.BUNDLE_POPUP_MESSAGE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency call type = "
                    + emergencyCallType);
            mLogUtility.info(PhoneHmiLogIds.EMERGENCY_CALL_POPUP_TYPE, emergencyCallType);
            String emergencyCallTitle = PhoneHmiConstants.STRING_EMPTY;
            String emergencyCallText = PhoneHmiConstants.STRING_EMPTY;
            String emergencyCallSecondText = PhoneHmiConstants.STRING_EMPTY;
            if (emergencyCallType == DeviceConstants.EPhoneCallType.E_CALL) {
                if (bundle.containsKey((DeviceConstants.BUNDLE_POPUP_MESSAGE_PROXY))) {
                    int emergencyEcallProxi = bundle.getInt(DeviceConstants.BUNDLE_POPUP_MESSAGE_PROXY);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "emergency call PROXI = "
                            + emergencyEcallProxi);
                    emergencyCallTitle = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                            .EmergencyCallPopup.EMERGENCY_CALL);
                    //CACAQ-12047 : Help call popup displayed when ecall_button_variant proxi is HELP
                    // By default SOS popup is displayed
                    if (emergencyEcallProxi == DeviceConstants.EcallProxyValue.HELP) {
                        emergencyCallText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .EmergencyCallPopup.EMERGENCY_CALL_HELP);
                        emergencyCallSecondText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .EmergencyCallPopup.EMERGENCY_CALL_HELP_SEC_TXT);
                    } else {
                        emergencyCallText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .EmergencyCallPopup.EMERGENCY_CALL_SOS);
                        emergencyCallSecondText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .EmergencyCallPopup.EMERGENCY_CALL_SOS_SEC_TXT);
                    }

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle null..");
                }
            } else if (emergencyCallType == DeviceConstants.EPhoneCallType.ASSIST_CALL) {
                emergencyCallTitle = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .EmergencyCallPopup.EMERGENCY_ASSIST_CALL);
                emergencyCallText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .EmergencyCallPopup.EMERGENCY_CALL_ASSIST);
                emergencyCallSecondText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .EmergencyCallPopup.EMERGENCY_CALL_ASSIST_SEC_TXT);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Type :" + emergencyCallType);
            }

            if (emergencyCallTitle != null) {
                mLogUtility.info(PhoneHmiLogIds.SRVT_ECALL_TITLE, emergencyCallTitle);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Title :" + emergencyCallTitle);
            if (emergencyCallText != null) {
                mLogUtility.info(PhoneHmiLogIds.SRVT_ECALL_FIRST_TEXT, emergencyCallText);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "First Text :" + emergencyCallText);
            if (emergencyCallSecondText != null) {
                mLogUtility.info(PhoneHmiLogIds.SRVT_ECALL_SECOND_TEXT, emergencyCallSecondText);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Second Text :" + emergencyCallSecondText);

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of all variants");
            remoteViews.setTextViewText(R.id.text_view_title, emergencyCallTitle);
            remoteViews.setTextViewText(R.id.text_view_message, emergencyCallText);
            remoteViews.setTextViewText(R.id.text_view_message2, emergencyCallSecondText);
            String ok = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .SecondPhoneScreen.PHONE_BUTTON_OK);
            remoteViews.setTextViewText(R.id.button_one, ok);

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
            mLogUtility.warn(PhoneHmiLogIds.EMERGENCY_CALL_POPUP_BUNDLE_IS_NULL,
                    "emergency call popup",
                    "bundle null");
        }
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
                EmergencyCallPopupHandlerPopupReceiver.class);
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
     * @param popupHandler : Instance of {@link EmergencyCallPopupHandler}
     */
    public void setReceiptNumber(int receipt, EmergencyCallPopupHandler popupHandler) {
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
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Ecall or Assist call Popup.
     */
    public static class EmergencyCallPopupHandlerPopupReceiver extends BroadcastReceiver {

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
                    EmergencyCallPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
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
     * @return Map : returns a map of receipts and EmergencyCallPopupHandler
     */
    public static HashMap<Integer, EmergencyCallPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }
}


