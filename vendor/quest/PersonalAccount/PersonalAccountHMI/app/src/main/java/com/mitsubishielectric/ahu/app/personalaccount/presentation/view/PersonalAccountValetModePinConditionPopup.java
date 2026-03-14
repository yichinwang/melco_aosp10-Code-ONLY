/**
 * @file        PersonalAccountValetModePinConditionPopup.java
 * @brief       This class to show valet mode pin conditions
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
 * @brief This class to show valet mode pin conditions
 */
public class PersonalAccountValetModePinConditionPopup extends PersonalAccountBasePopupHandler {

    /**
     * Instance to store valet mode pin condition receipt number
     */
    private int mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance to store context
     */
    private Context mContext;

    /**
     * Instance of PersonalAccountValetModePinConditionPopupListener
     */
    private PersonalAccountValetModePinConditionPopupListener mValetModePinConditionPopupListener
            = new PersonalAccountValetModePinConditionPopupListener();

    /**
     * Instance of ValetModePinConditionReceiver
     */
    private ValetModePinConditionReceiver mValetModePinConditionReceiver;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Variable to store layout content
     */
    private String mLayoutContent;

    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     */
    public PersonalAccountValetModePinConditionPopup(Context context) {
        super(context);
        mContext = context;
        mValetModePinConditionReceiver = new ValetModePinConditionReceiver();
        registerReceiver();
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
            views.setTextViewText(R.id.valet_mode_pin_condition_subtitle, mLayoutContent);

            final Intent okIntent = PopupManager.getInstance().createIntent();
            okIntent.setClass(mContext, ValetModePinConditionReceiver.class);
            okIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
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
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_PIN_CNDITN_SHOW_POPUP_ACTIVITY_NULL);
        }
    }

    /**
     * @param layoutContent : layout content
     * @brief Method to set layout params
     */
    public void setLayoutContent(String layoutContent) {
        mLayoutContent = layoutContent;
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
            mContext.getApplicationContext().registerReceiver(mValetModePinConditionReceiver, intentFilter);
        }
    }

    /**
     * @brief Class to handle valet mode pin number condition
     */
    public static class ValetModePinConditionReceiver extends BroadcastReceiver {

        /**
         * @brief Method to handle receiving events
         * @param context : Instance of context
         * @param intent : Instance of intent
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            /**
             * Instance of LogUtility
             */
            LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            String intentAction = intent.getAction();
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_PIN_CNDITN_POPUP_ONRECEIVE_RECEIPT_NMBR, receiptNumber);
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_PIN_CNDITN_POPUP_ONRECEIVE_INTENT_ACTN, intentAction);

            if (intentAction.equalsIgnoreCase(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_PIN_CNDITN_POPUP_ONRECEIVE_INVALID_INTENT);
            }
        }
    }

    /**
     * @brief PersonalAccountValetModePinConditionPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountValetModePinConditionPopupListener implements ExtPopupNotificationListener {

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
                mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_PIN_CNDTN_STATE_CHANGED_POPUP_NOT_DISPOSED);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            if (mContext != null) {
                mContext.getApplicationContext().unregisterReceiver(mValetModePinConditionReceiver);
            }
        }
    }
}