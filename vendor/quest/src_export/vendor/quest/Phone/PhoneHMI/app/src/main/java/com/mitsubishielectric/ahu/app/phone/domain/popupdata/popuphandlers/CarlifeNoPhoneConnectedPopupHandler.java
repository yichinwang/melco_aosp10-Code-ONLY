/**
 * @file        CarlifeNoPhoneConnectedPopupHandler.java
 * @brief       Popup Handler class for showing No carlife phone connected popup
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jayesh J Nair
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.CarlifeActivity;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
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
import java.util.Timer;
import java.util.TimerTask;

public class CarlifeNoPhoneConnectedPopupHandler extends PopupBaseHandler
        implements ExtPopupNotificationListener, PopupHandlerListener {


    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, CarlifeNoPhoneConnectedPopupHandler> sReceiptInstanceMap = new HashMap<>();
    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action reconnect.
     */
    private static final String ACTION_RECONNECT = "com.mitsubishielectric.ahu.app.phone.reconnect";

    /**
     * String constant to hold button action exit.
     */
    private static final String ACTION_EXIT = "com.mitsubishielectric.ahu.app.phone.exit";

    /**
     * String constant to hold button action help.
     */
    private static final String ACTION_HELP = "com.mitsubishielectric.ahu.app.phone.help";

    /**
     * Names of action favorite 1.
     */
    private static final String NAME_RECONNECT = "button_reconnect";

    /**
     * Names of action favorite 2.
     */
    private static final String NAME_EXIT = "button_exit";

    /**
     * Names of action do not make favorite.
     */
    private static final String NAME_HELP = "button_help";

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event favorite 1.
     */
    private Intent mIntentReconnect;

    /**
     * Intent corresponding to popup click event favorite 2.
     */
    private Intent mIntentExit;

    /**
     * Intent corresponding to popup click event do not make favorite.
     */
    private Intent mIntentHelp;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Presenter of DeviceDetails.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of Timer.
     */
    private Timer mTimer;

    /**
     * @param context : Instance of Context.
     * @brief Constructor of PopupBaseHandler.
     */
    public CarlifeNoPhoneConnectedPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        //Cancel popup if any other exist with previous receipt number
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        for (Integer receipts : receiptList) {
            cancelPopup(receipts);
        }
        int popupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .fragment_carlife_no_phone_connected);

            mIntentReconnect = setRemoteViewButton(NAME_RECONNECT, R.id.button_reconnect,
                    ACTION_RECONNECT, views);
            mIntentExit = setRemoteViewButton(NAME_EXIT, R.id.button_exit,
                    ACTION_EXIT, views);
            mIntentHelp = setRemoteViewButton(NAME_HELP, R.id
                    .button_help, ACTION_HELP, views);

            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true);

            int[] buttonIds = {R.id.button_reconnect, R.id.button_exit, R.id
                    .button_help};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);

            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                    this, this, popupType));
        }
        TraceLog.exitLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_NO_DEVICE_RECEIPT_NUMBER, receipt);
        return receipt;
    }

    /**
     * @brief Method to set popup view text.
     * @param views : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews views) {
        TraceLog.entryLog();
        String heading = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_NO_PHONE_CONNECTED);
        String reconnect = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_RECONNECT);
        String exit = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_EXIT);
        String help = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_HELP);
        views.setTextViewText(R.id.text_view_heading, heading);
        views.setTextViewText(R.id.button_reconnect, reconnect);
        views.setTextViewText(R.id.button_exit, exit);
        views.setTextViewText(R.id.button_help, help);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map of CarlifeNoPhoneConnectedPopupHandler handler.
     * @return Map : returns a map of receipts and CarlifeNoPhoneConnectedPopupHandler
     */
    public static HashMap<Integer, CarlifeNoPhoneConnectedPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @param name        : Button name.
     * @param resId       : Button resource id.
     * @param action      : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     * @breif Method to set remote view button
     */
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull
            RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), CarlifeNoPhoneConnectedReceiver.class);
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
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }

    }


    /**
     * @param receipt      : receipt number
     * @param popupHandler : Instance of {@link StartProjectionPopupHandler}
     * @brief Sets receipt to popup instances
     */
    public void setReceiptNumber(int receipt, CarlifeNoPhoneConnectedPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_NO_DEVICES_RECEIPT_NUMBER, receipt);
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentExit, receipt);
        PopupManager.getInstance().registerIntent(mIntentHelp, receipt);
        PopupManager.getInstance().registerIntent(mIntentReconnect, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");
        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "remove");
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            stopTimer();
        }
        if (sReceiptCancelMap.containsKey(receiptNumber) && (displayStatus == PopupConstants
                .DISPLAY_STATUS_SHOW || displayStatus
                == PopupConstants.DISPLAY_STATUS_REMAIN)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelPopup");
            cancelPopup(receiptNumber);
        }

        //timerStatus - To identify whether the timer already started in an IGN cycle
        boolean timerStatus = PhoneUtilities.getTimerStatusOfCarLifeNoPhoneConnectedPopup();
        if (!timerStatus && displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_ONSTATE_CHANGED_TIMER_STARTED);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "CarLife_No_Phone_Onstate_change_Timer_Started");
            HistoricalData.setHistoricalDataMap(PhoneHmiConstants.KEY_CL_NO_PHONE_CONNECTED_TIMER_STATUS,
                    true);
            mTimer = new Timer();
            TimerTask mTimerTask = new TimerTask() {
                @Override
                public void run() {
                    sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_ONSTATE_CHANGED_TIMER_COMPLETED);
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "CarLife_No_Phone_Onstate_change_Timer_Completed");
                    //CACDF-66850 : CarLife Connection Help page not display automatically
                    // after 30s when there is no MD connected
                    help();
                    cancelPopup(receiptNumber);
                }
            };
            //Show CarLife help page after 30 seconds
            mTimer.schedule(mTimerTask, PhoneHmiConstants.TIME_DELAY_THIRTY_SECONDS);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief BroadcastReceiver class for CarlifeNoPhoneConnected Popup.
     */
    public static class CarlifeNoPhoneConnectedReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "CarlifeNoPhoneConnectedReceiver intent.action = " + intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_RESET_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "CarlifeNoPhoneConnectedReceiver receipt = " + receipt);
                CarlifeNoPhoneConnectedPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                String action = intent.getAction();
                //Fix for crash happened in carlife.
                if (popupHandler != null) {
                    switch (action) {
                        case ACTION_EXIT:
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_RECONNECT:
                            popupHandler.reconnect(receipt);
                            break;

                        case ACTION_HELP:
                            popupHandler.help();
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                    "CarlifeNoPhoneConnectedReceiver:Invalid action : " + action);
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "CarlifeNoPhoneConnectedPopupHandler null");
                }

            }
            TraceLog.exitLog();
        }

    }

    /**
     * @brief Method for cancel the popup
     * @param receipt Receipt Number
     */
    private void cancelPopup(int receipt) {
        if (mContext != null) {
            stopTimer();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelPopup receipt " + receipt);
            boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "cancelPopup cancelReturn " + cancelReturn);
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_CANCEL_RETURN,
                    "receipt " + receipt + "  cancelReturn" + cancelReturn);
            if (!cancelReturn) {
                sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
            }
        }
    }

    /**
     * @brief Method used to trigger help popup of carlife
     */
    private void help() {
        sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_SHOW_HELP);
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CarLife_No_Phone_Show_Help");
        stopTimer();
        CarlifeHelpPopupHandler carlifeHelpPopupHandler = new CarlifeHelpPopupHandler(mContext);
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE,
                PhoneHmiConstants.PhonePopupIds.CARLIFE_HELP);
        carlifeHelpPopupHandler.showPopup(bundle);
    }

    /**
     * @brief Method used to trigger the reconnect option
     * @param receipt Receipt Number
     */
    private void reconnect(int receipt) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter.getCarLifeSupportedDevices() != null && !mDeviceDetailsPresenter
                .getCarLifeSupportedDevices().isEmpty()) {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_RECONNECT_DEVICE);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CarLife_No_Phone_Reconnect_Device");
            Intent intent = new Intent(mContext, CarlifeActivity.class);
            mContext.startActivity(intent);
            //CACDF-53509 Adding 400 MS delay in canceling popup
            Handler reconnectHandler = new Handler();
            reconnectHandler.postDelayed(() -> cancelPopup(receipt),
                    PhoneHmiConstants.TIME_DELAY_FOUR_HUNDRED_MILLI_SECONDS);
        } else {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_RECONNECT_DEVICE_LIST_EMPTY, "List empty");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stop timer
     */
    private void stopTimer() {
        TraceLog.entryLog();
        if (mTimer != null) {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_CANCEL_TIMER);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CarLife_No_Phone_Cancel_Timer");
            mTimer.cancel();
        } else {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_CANCEL_TIMER_IS_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CarLife_No_Phone_Cancel_Timer_is_Null");
        }
        TraceLog.exitLog();
    }
}


