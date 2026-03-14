/**
 * @file        PersonalAccountValetIncorrectPinTimerPopup.java
 * @brief       This class to show valet mode incorrect pin timer popup
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.PendingIntent;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class to show valet mode incorrect pin timer popup
 */
public class PersonalAccountValetIncorrectPinTimerPopup extends PersonalAccountBasePopupHandler {

    /**
     * Instance of IPopupDismissListener
     */
    private static IPopupDismissListener sIPopupDismissListener;

    /**
     * Instance to store valet mode pin condition receipt number
     */
    private int mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance to store context
     */
    private Context mContext;

    /**
     * Instance of PersonalAccountValetIncorrectPinTimerPopupListener
     */
    private PersonalAccountValetIncorrectPinTimerPopupListener mValetModePinConditionPopupListener
            = new PersonalAccountValetIncorrectPinTimerPopupListener();

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Instance of ValetModePinConditionReceiver
     */
    private ValetModeIncorrectPinTimerReceiver mValetModeIncorrectPinTimerReceiver;

    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     */
    public PersonalAccountValetIncorrectPinTimerPopup(Context context) {
        super(context);
        mContext = context;
        mValetModeIncorrectPinTimerReceiver = new ValetModeIncorrectPinTimerReceiver();
        registerReceiver();
    }

    /**
     * @param iPopupDismissListener : Instance of IPopupDismissListener
     * @brief Method to set IPopupDismissListener
     */
    public static void setListener(IPopupDismissListener iPopupDismissListener) {
        sIPopupDismissListener = iPopupDismissListener;
    }

    /**
     * @brief Method to show personal account valet mode pin condition popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.popup_valet_mode_pin_condition);
            String content = mContext.getString(
                    hmi.common.resources.R.string.pa_incorrect_pin_wait_30_minutes);
            views.setTextViewText(R.id.valet_mode_pin_condition_subtitle, content);
            final Intent okIntent = PopupManager.getInstance().createIntent();
            okIntent.setClass(mContext, ValetModeIncorrectPinTimerReceiver.class);
            okIntent.setAction(UiConstants.ACTION_POPUP_INCORRECT_PIN_CLOSE);
            final PendingIntent okPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, okIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.valet_mode_pin_condition_ok, okPendingIntent);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonId = {R.id.valet_mode_pin_condition_ok};
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setContent(views)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonId)
                    .setDisplayTime(UiConstants.DEFAULT_SHOWING_STATUS)
                    .setCanceledOnTouchOutside(true);
            mPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                    .POPUP_TYPE_VALET_MODE_PIN_CONDITION, reqInfo, mValetModePinConditionPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okIntent);
            PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList, mPopupReceiptNumber);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_VALET_INCORRECT_PIN_TIMER_POPUP_SHWPOPUP_ACTIVITY_NULL);
        }
    }

    /**
     * @breif Method to dismiss popup
     */
    @Override
    public void dismissPopup() {
        if (mPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER
                && getPopupPresenterInstance() != null) {
            getPopupPresenterInstance().dismissPopup(mPopupReceiptNumber);
        }
        mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }

    /**
     * @brief Method used to register ValetModePinConditionReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.getApplicationContext().registerReceiver(mValetModeIncorrectPinTimerReceiver, intentFilter);
        }
    }

    /**
     * @brief Class to handle valet mode pin incorrect timer
     */
    public static class ValetModeIncorrectPinTimerReceiver extends BroadcastReceiver {
        /**
         * Instance of Log utility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method to handle receiving events
         * @param context : Instance of context
         * @param intent : Instance of intent
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            mLogUtility.info(LogUtilityConstants
                    .PA_VALET_INCORRECT_PIN_TIMER_POPUP_ONRECEIVE_RECEIPT_NMBR, receiptNumber);
            mLogUtility.info(LogUtilityConstants
                    .PA_VALET_INCORRECT_PIN_TIMER_POPUP_ONRECEIVE_INTENT_ACTN, intent.getAction());
            String intentAction = intent.getAction();
            if (intentAction.equalsIgnoreCase(UiConstants.ACTION_POPUP_INCORRECT_PIN_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
                if (sIPopupDismissListener != null) {
                    sIPopupDismissListener.onPopupDismissed();
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_VALET_INCORRECT_PIN_TIMER_POPUP_ONRECEIVE_INVALID_INTENT);
            }
        }
    }

    /**
     * @brief PersonalAccountValetIncorrectPinTimerPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountValetIncorrectPinTimerPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to get the list view details.
         * @param position : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId : resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int
                resourceId) {
            // need future implementation.
            return null;
        }

        /**
         * @brief Method used to notify when onSeekBarProgressChanged.
         * @param displayStatus : show status
         * @param extInfo : extInfo value.
         * @param receiptNumber : receipt number.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
            // need future implementation.
        }

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            if (extInfo == PopupConstants.REMOVAL_TYPE_DISPOSE) {
                unRegisterReceiver();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_VALET_INCRCT_PINTIMR_STATE_CHNGD_POPUP_NOT_DISPOSED);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            if (mContext != null && mValetModeIncorrectPinTimerReceiver != null) {
                mContext.getApplicationContext().unregisterReceiver(mValetModeIncorrectPinTimerReceiver);
            }
        }
    }
}