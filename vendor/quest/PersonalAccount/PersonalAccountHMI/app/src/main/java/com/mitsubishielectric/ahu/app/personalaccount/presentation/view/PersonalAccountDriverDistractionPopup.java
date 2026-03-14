/**
 * @file        PersonalAccountDDPopup.java
 * @brief       PersonalAccountDDPopup is used to show when in restriction mode..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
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
 * @brief PersonalAccountDDPopup is used to show when in restriction mode..
 */
public class PersonalAccountDriverDistractionPopup extends PersonalAccountBasePopupHandler {

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mDdPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of PersonalAccountDdPopupListener.
     */
    private PersonalAccountDdPopupListener mPersonalAccountDdPopupListener = new
            PersonalAccountDdPopupListener();

    /**
     * Instance of DriverDistractionPopupHandlingReceiver.
     */
    private DriverDistractionPopupHandlingReceiver mDriverDistractionPopupHandlingReceiver;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Variable to store popup text
     */
    private String mPopupText =  null;

    /**
     * Instance of IPopupDismissListener
     */
    private IPopupDdDismissListener mPopupDdDismissListener;

    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     */
    public PersonalAccountDriverDistractionPopup(Context context) {
        super(context);
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_CONSTRUCTOR);
        mContext = context;
        mDriverDistractionPopupHandlingReceiver = new DriverDistractionPopupHandlingReceiver();
        registerReceiver();
    }

    @Override
    public void showPopup(Object data) {
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_SHOW_POPUP_ENTRY);
        if (mContext != null) {
            dismissPopup();
            RemoteViews ddRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                    .popup_driver_distraction);
            if (mPopupText != null) {
                ddRemoteView.setTextViewText(R.id.text_dd, mPopupText);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_SHOW_POPUP_TEXT_IS_EMPTY);
            }
            String okText = mContext.getString(hmi.common.resources.R.string.pa_title_feature_not_available_ok);
            ddRemoteView.setTextViewText(R.id.button_dd_ok, okText);

            //Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, DriverDistractionPopupHandlingReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            ddRemoteView.setOnClickPendingIntent(R.id.image_dd_close_btn, closePendingIntent);

            //Setting Click event for ok button.
            final Intent okIntent = PopupManager.getInstance().createIntent();
            okIntent.setClass(mContext, DriverDistractionPopupHandlingReceiver.class);
            okIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent ddPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, okIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            ddRemoteView.setOnClickPendingIntent(R.id.button_dd_ok, ddPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.image_dd_close_btn, R.id.button_dd_ok};
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE).setDisplayTime(UiConstants
                    .POPUP_DISPLAY_TIMEOUT_DRIVER_DISTRACTION).setContent(ddRemoteView)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonIds)
                    .setCanceledOnTouchOutside(true);

            try {
                mDdPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                        .POPUP_DRIVER_DISTRACTION, reqInfo, mPersonalAccountDdPopupListener);
                if (mPopupDdDismissListener != null) {
                    mPopupDdDismissListener.onDdPopupShowStatus(true);
                }
                mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_SHOW_POPUP_RECEIPT_NUMBER, mDdPopupReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                intentList.add(okIntent);
                PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList,
                        mDdPopupReceiptNumber);
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(LogUtilityConstants.PA_DD_POPUP_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_SHOW_POPUP_ACTIVITY_IS_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_SHOW_POPUP_EXIT);
    }

    /**
     * Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_DISMISS_POPUP);
        if (mDdPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
            boolean status = getPopupPresenterInstance().dismissPopup(mDdPopupReceiptNumber);
            mPopupDdDismissListener.onDdPopupShowStatus(false);
            if (status) {
                mDdPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
            }
        }
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_DISMISS_POPUP_RECEIPT_NUMBER, mDdPopupReceiptNumber);
    }

    /**
     * @brief Method to set popup text
     */
    public void setPopupText(String popupText) {
        mPopupText = popupText;
    }

    /**
     * @brief Method to set dismiss listener
     * @param popupDdDismissListener : Instance of IPopupValetDismissListener
     */
    public void setDismissListener(IPopupDdDismissListener popupDdDismissListener) {
        mPopupDdDismissListener = popupDdDismissListener;
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.getApplicationContext().registerReceiver(mDriverDistractionPopupHandlingReceiver, intentFilter);
        }
    }

    /**
     * @brief DriverDistractionPopupHandlingReceiver is used to handle button events.
     */
    public static class DriverDistractionPopupHandlingReceiver extends BroadcastReceiver {

        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_ON_RECEIVE);
            if (intent.getAction().equals(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
                mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_ON_RECEIVE_ACTION_POPUP_CLOSE);
                PersonalAccountUtilities.setAddUserTempName(null);
                LocalProperties.getInstance().setSetupCancelled(false);
                PersonalAccountUtilities.setAddNameKeyboardShowing(false);
                PersonalAccountUtilities.setChangeUserTempName(null);
                PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
            }
        }
    }

    /**
     * @brief PersonalAccountDdPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountDdPopupListener implements ExtPopupNotificationListener {

        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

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
            mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW);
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
            mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED);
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
            mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_LISTENER_ON_STATE_CHANGED);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                if (mPopupDdDismissListener != null) {
                    mPopupDdDismissListener.onDdPopupShowStatus(false);
                }
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                    || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                getPopupPresenterInstance()
                        .updateReceiptNumber(UiConstants.POPUP_DRIVER_DISTRACTION, receiptNumber);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_STATE_CHANGED_DISPLAY_STATUS, displayStatus);
                mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_STATE_CHANGED_EXINFO, extInfo);
                mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_STATE_CHANGED_RECEIPT_NUMBER, receiptNumber);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                mContext.getApplicationContext().unregisterReceiver(mDriverDistractionPopupHandlingReceiver);
            }
        }

    }
}

