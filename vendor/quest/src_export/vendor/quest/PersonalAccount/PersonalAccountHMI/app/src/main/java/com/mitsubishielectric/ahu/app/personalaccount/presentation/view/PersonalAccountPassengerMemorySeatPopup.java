/**
 * @file        PersonalAccountPassengerMemorySeatPopup.java
 * @brief       PersonalAccountPassengerMemorySeatPopup is used to show passenger memory seat popups.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Amal Ramesan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBasePopupHandler;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief PersonalAccountPassengerMemorySeatPopup is used to show passenger memory seat popups.
 */
public class PersonalAccountPassengerMemorySeatPopup extends PersonalAccountBasePopupHandler {

    /**
     * Integer variable to denote passenger memory seat popup receipt number.
     */
    private int mPassengerMemorySeatPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility =
            LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of PassengerMemorySeatPopupHandlingReceiver.
     */
    private PassengerMemorySeatPopupHandlingReceiver mPassengerMemorySeatPopupHandlingReceiver;

    /**
     * Instance of PersonalAccountPassengerMemorySeatPopupListener.
     */
    private PersonalAccountPassengerMemorySeatPopupListener
            mPersonalAccountPassengerMemorySeatPopupListener =
            new PersonalAccountPassengerMemorySeatPopupListener();

    /**
     * @param context : Instance of Context.
     * @brief Constructor for PersonalAccountBasePopupHandler.
     */
    public PersonalAccountPassengerMemorySeatPopup(Context context) {
        super(context);
        mLogUtility.info(LogUtilityConstants.PA_PASSENGER_MEMORY_SEAT_POPUP_CONSTRUCTOR);
        mContext = context;
        mPassengerMemorySeatPopupHandlingReceiver = new PassengerMemorySeatPopupHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_PASSENGER_MEMORY_SEAT_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.getApplicationContext()
                    .registerReceiver(mPassengerMemorySeatPopupHandlingReceiver, intentFilter);
        }
    }

    /**
     * @brief Method to show popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        mLogUtility.info(LogUtilityConstants.PA_PASSENGER_MEMORY_SEAT_POPUP_SHOW_POPUP_ENTRY);
        String passengerMemorySeatPopupText = (String) data;
        if ((mContext != null) && (passengerMemorySeatPopupText != null)) {
            RemoteViews passengerRemoteView = new RemoteViews(mContext.getPackageName(),
                    R.layout.no_button_popup);
            passengerRemoteView.setTextViewText(R.id.text_view_title, passengerMemorySeatPopupText);
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, PassengerMemorySeatPopupHandlingReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(UiConstants.POPUP_DISPLAY_TIMEOUT)
                    .setContent(passengerRemoteView)
                    .setUserOperation(true);
            try {
                mPassengerMemorySeatPopupReceiptNumber = getPopupPresenterInstance()
                        .showPopup(UiConstants.POPUP_TYPE_PASSENGER_MEMORY_SEAT_POPUP,
                                reqInfo, mPersonalAccountPassengerMemorySeatPopupListener);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList,
                        mPassengerMemorySeatPopupReceiptNumber);
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_PASSENGER_MEMORY_SEAT_POPUP_SHOW_POPUP_TEXT, passengerMemorySeatPopupText);
        }
        mLogUtility.info(LogUtilityConstants.PA_PASSENGER_MEMORY_SEAT_POPUP_SHOW_POPUP_EXIT);
    }

    /**
     * Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_PASSENGER_MEMORY_SEAT_POPUP_DISMISS_POPUP_ENTRY);
        if (mPassengerMemorySeatPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
            getPopupPresenterInstance().dismissPopup(mPassengerMemorySeatPopupReceiptNumber);
        }
        mPassengerMemorySeatPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
        mLogUtility.info(LogUtilityConstants
                        .PA_PASSENGER_MEMORY_SEAT_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                mPassengerMemorySeatPopupReceiptNumber);
    }

    /**
     * @brief PassengerMemorySeatPopupHandlingReceiver is used to handle events.
     */
    public static class PassengerMemorySeatPopupHandlingReceiver extends BroadcastReceiver {

        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility =
                LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_ON_RECEIVE_INTENT_ACTION,
                    intent.getAction());
            if (intent.getAction().equals(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context.getApplicationContext())
                        .dismissPopup(receiptNumber);
            }
        }
    }

    /**
     * @brief PersonalAccountPassengerMemorySeatPopupListener is used to handle
     *        ExtPopupNotificationListener.
     */
    public class PersonalAccountPassengerMemorySeatPopupListener
            implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            String onStateChangedStatus = "displayStatus" + displayStatus + "extInfo"
                    + extInfo + "receiptNumber" + receiptNumber;
            mLogUtility.info(LogUtilityConstants
                            .PA_PASSENGER_MEMORY_SEAT_POPUP_LISTENER_ONSTATE_CHANGED_STATUS,
                    onStateChangedStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    || extInfo == PopupConstants.REMOVAL_TYPE_DISPOSE) {
                unRegisterReceiver();
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_STATE_CHANGED_POPUP_NOT_DISPOSED);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                mContext.getApplicationContext()
                        .unregisterReceiver(mPassengerMemorySeatPopupHandlingReceiver);
            }
        }
    }
}
