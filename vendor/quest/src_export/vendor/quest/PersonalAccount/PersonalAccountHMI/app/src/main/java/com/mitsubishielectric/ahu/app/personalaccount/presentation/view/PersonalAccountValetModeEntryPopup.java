/**
 * @file PersonalAccountValetModeEntryPopup.java
 * @brief PersonalAccountValetModeEntryPopup is used to show popup for valet mode entry confirmation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author Anila Baby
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
 * @brief Class to show popup for valet mode entry confirmation
 */
public class PersonalAccountValetModeEntryPopup extends PersonalAccountBasePopupHandler {

    /**
     * Instance of IPersonalAccountValetModeEntryPopupListener
     */
    private static IPersonalAccountValetModeEntryPopupListener sValetModeConfirmListener;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Instance of Valet mode confirm entry popup receiver
     */
    private final ValetModeConfirmEntryReceiver mValetModeConfirmEntryReceiver;

    /**
     * Instance of Context
     */
    private final Context mContext;

    /**
     * Integer variable to denote valet mode confirm entry popup receipt number.
     */
    private int mValetModeConfirmEntryPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of IPopupDismissListener
     */
    private IPopupValetDismissListener mPopupValetDismissListener;

    /**
     * Instance of PersonalAccountValetModeEntryPopupListener.
     */
    private final PersonalAccountValetModeEntryPopupListener mPersonalAccountValetModeConfirmEntryPopupListener = new
            PersonalAccountValetModeEntryPopupListener();

    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     */
    public PersonalAccountValetModeEntryPopup(Context context) {
        super(context);
        mContext = context;
        mValetModeConfirmEntryReceiver = new ValetModeConfirmEntryReceiver();
        registerReceiver();
    }

    /**
     * @brief Method to show valet mode entry confirmation popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.valet_mode_entry_popup);

            final Intent yesIntent = PopupManager.getInstance().createIntent();
            yesIntent.setClass(mContext, ValetModeConfirmEntryReceiver.class);
            yesIntent.setAction(UiConstants.ACTION_POPUP_VALET_MODE_ENTRY_YES);
            final PendingIntent yesPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, yesIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_valet_mode_entry_left, yesPendingIntent);

            final Intent cancelIntent = PopupManager.getInstance().createIntent();
            cancelIntent.setClass(mContext, ValetModeConfirmEntryReceiver.class);
            cancelIntent.setAction(UiConstants.ACTION_POPUP_VALET_MODE_ENTRY_CANCEL);
            final PendingIntent cancelPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, cancelIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_valet_mode_entry_right, cancelPendingIntent);

            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, ValetModeConfirmEntryReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_VALET_MODE_ENTRY_CANCEL);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.layout_close_valet_mode, closePendingIntent);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN).setDisplayTime(UiConstants
                    .DEFAULT_SHOWING_STATUS).setContent(views).setUserOperation(true);
            int[] buttonIds = {R.id.button_valet_mode_entry_left, R.id
                    .button_valet_mode_entry_right, R.id.layout_close_valet_mode};
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);
            try {
                mValetModeConfirmEntryPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                        .POPUP_TYPE_VALET_MODE_ENTRY, reqInfo, mPersonalAccountValetModeConfirmEntryPopupListener);
                if (mPopupValetDismissListener != null) {
                    mPopupValetDismissListener.onValetModeEntryPopupShow(true);
                }
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                intentList.add(cancelIntent);
                intentList.add(yesIntent);
                PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList,
                        mValetModeConfirmEntryPopupReceiptNumber);
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(LogUtilityConstants.PA_VALET_MODE_ENTRY_POPUP_ILLEGALARGUMENT_EXCEPTION);

            }

        } else {
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ENTRY_POPUP_ACTIVITY_NULL);

        }
    }

    /**
     * @brief Method to dismiss popup
     */
    @Override
    public void dismissPopup() {
        if (mValetModeConfirmEntryPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER
                && getPopupPresenterInstance() != null && mPopupValetDismissListener != null) {
            mPopupValetDismissListener.onValetModeEntryPopupShow(false);
            getPopupPresenterInstance().dismissPopup(mValetModeConfirmEntryPopupReceiptNumber);
        }
        mValetModeConfirmEntryPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }

    /**
     * @brief Method to set valet mode confirm entry listener
     * @param popupListener : Instance of IPersonalAccountValetModeEntryPopupListener
     */
    public void setValetModeConfirmEntryReceiver(IPersonalAccountValetModeEntryPopupListener popupListener) {
        sValetModeConfirmListener = popupListener;
    }

    /**
     * @brief Method to set dismiss listener
     * @param popupValetDismissListener : Instance of IPopupValetDismissListener
     */
    public void setDismissListener(IPopupValetDismissListener popupValetDismissListener) {
        mPopupValetDismissListener = popupValetDismissListener;
    }

    /**
     * @brief Method used to register ValetModeConfirmEntryReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_VALET_MODE_ENTRY_YES);
        intentFilter.addAction(UiConstants.ACTION_POPUP_VALET_MODE_ENTRY_CANCEL);
        if (mContext != null) {
            mContext.getApplicationContext().registerReceiver(mValetModeConfirmEntryReceiver, intentFilter);
        }
    }

    /**
     * @brief Class to handle valet mode entry confirmation receiver
     */
    public static class ValetModeConfirmEntryReceiver extends BroadcastReceiver {

        /**
         * @brief Method to handle receiving events
         * @param context : Instance of context
         * @param intent : Instance of intent
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            switch (intent.getAction()) {
                case UiConstants.ACTION_POPUP_VALET_MODE_ENTRY_YES:
                    sValetModeConfirmListener.onValetModeConfirmEntry();
                    PersonalAccountPopupPresenter.getInstance(context
                            .getApplicationContext()).dismissPopup(receiptNumber);
                    sValetModeConfirmListener = null;

                    break;

                case UiConstants.ACTION_POPUP_VALET_MODE_ENTRY_CANCEL:
                    sValetModeConfirmListener.onRestrictionCancel();
                    PersonalAccountPopupPresenter.getInstance(context
                            .getApplicationContext()).dismissPopup(receiptNumber);
                    PersonalAccountValetModeNotActivatedPopup personalAccountValetModeNotActivatedPopup
                            = new PersonalAccountValetModeNotActivatedPopup(context.getApplicationContext());
                    personalAccountValetModeNotActivatedPopup.showPopup(null);
                    sValetModeConfirmListener = null;
                    break;

                default:
                    break;
            }
        }
    }

    /**
     * @brief PersonalAccountValetModeEntryPopupListener is used to handle ExtPopupNotificationListener.
     */
    private class PersonalAccountValetModeEntryPopupListener implements ExtPopupNotificationListener {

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
            if (mPopupValetDismissListener != null) {
                if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                        || extInfo == PopupConstants.REMOVAL_TYPE_DISPOSE) {
                    mPopupValetDismissListener.onValetModeEntryPopupShow(false);
                    unRegisterReceiver();
                } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                        || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                    mPopupValetDismissListener.onValetModeEntryPopupShow(true);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ENTRY_POPUP_DISPLAY_STATUS, displayStatus);
                }
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            if (mContext != null) {
                try {
                    mContext.getApplicationContext().unregisterReceiver(mValetModeConfirmEntryReceiver);
                } catch (IllegalArgumentException ex) {
                    mLogUtility.warn(LogUtilityConstants.PA_VALET_MODE_ENTRY_POPUP_RECEIVER_ALREADY_UNREGISTERED);

                }
            }
        }
    }
}