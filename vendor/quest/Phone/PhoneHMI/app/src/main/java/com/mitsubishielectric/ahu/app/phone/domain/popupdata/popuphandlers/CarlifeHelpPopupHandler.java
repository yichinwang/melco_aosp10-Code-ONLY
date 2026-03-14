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

public class CarlifeHelpPopupHandler extends PopupBaseHandler
        implements ExtPopupNotificationListener, PopupHandlerListener {


    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, CarlifeHelpPopupHandler> sReceiptInstanceMap = new HashMap<>();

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
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * String constant to hold button action exit.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";


    /**
     * Names of action back.
     */
    private static final String NAME_BACK = "button_back";

    /**
     * Names of action close.
     */
    private static final String NAME_CLOSE = "button_exit";

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event favorite 1.
     */
    private Intent mIntentBack;

    /**
     * Intent corresponding to popup click event favorite 2.
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Presenter of DeviceDetails.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * @param context : Instance of Context.
     * @brief Constructor of PopupBaseHandler.
     */
    public CarlifeHelpPopupHandler(Context context) {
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
                    .fragment_carlife_help);

            mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back,
                    ACTION_BACK, views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.relative_layout_close,
                    ACTION_CLOSE, views);
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true);

            int[] buttonIds = {R.id.relative_layout_back, R.id.relative_layout_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                    this, this, popupType));
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Method to set popup view text.
     * @param views : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews views) {
        TraceLog.entryLog();
        String heading = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CarLifeHelpScreen.PHONE_CARLIFE_HELP_TITLE);
        String subHeading1 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_1);
        String subHeading2 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_2);
        String subHeading3 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_3);
        String subHeading4 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_4);
        views.setTextViewText(R.id.text_view_title_text, heading);
        views.setTextViewText(R.id.text_view_sub1, subHeading1);
        views.setTextViewText(R.id.text_view_sub2, subHeading2);
        views.setTextViewText(R.id.text_view_sub3, subHeading3);
        views.setTextViewText(R.id.text_view_sub4, subHeading4);
        TraceLog.exitLog();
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
        onClickIntent.setClass(mContext.getApplicationContext(), CarlifeHelpReceiver.class);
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
    public void setReceiptNumber(int receipt, CarlifeHelpPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");

        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.CARLIFE_HELP_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");
        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "remove");
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
        }
        if (sReceiptCancelMap.containsKey(receiptNumber) && (displayStatus == PopupConstants
                .DISPLAY_STATUS_SHOW || displayStatus
                == PopupConstants.DISPLAY_STATUS_REMAIN)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelPopup");
            cancelPopup(receiptNumber);
        }
    }


    /**
     * @brief BroadcastReceiver class for CarlifeNoPhoneConnected Popup.
     */
    public static class CarlifeHelpReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(PhoneHmiLogIds.CARLIFE_HELP_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onReceive receipt" + receipt);
                CarlifeHelpPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                String action = intent.getAction();
                switch (action) {

                    case ACTION_BACK:
                    case ACTION_CLOSE:
                        popupHandler.cancelPopup(receipt);
                        break;
                    default:
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CHPH cancelPopup receipt " + receipt);
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CHPH cancelPopup cancelReturn " + cancelReturn);
        sLogUtility.info(PhoneHmiLogIds.CARLIFE_HELP_CANCEL_RETURN,
                "receipt " + receipt + "  cancelReturn" + cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
    }


}


