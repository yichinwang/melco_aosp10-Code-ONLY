/**
 * @file        PersonalAccountConfirmPopup.java
 * @brief       PersonalAccountConfirmPopup is used to show confirmation popup while profile creation cancel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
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
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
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
 * @brief PersonalAccountConfirmPopup is used to show confirmation popup while profile creation cancel
 */
public class PersonalAccountConfirmPopup extends PersonalAccountBasePopupHandler {

    private static ICloseAddNameFragment sCloseAddNameFragment;

    /**
     * Variable to store pa package name
     */
    private static final String PA_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.personalaccount";

    /**
     * Variable to store fragment retain value
     */
    private static boolean sRetain = false;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote confirm cancel popup receipt number.
     */
    private int mConfirmCancelPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of CancelPopupHandlingListener.
     */
    private CancelPopupHandlingListener mCancelPopupHandlingListener = new CancelPopupHandlingListener();

    /**
     * Instance of CancelPopupHandlingReceiver.
     */
    private CancelPopupHandlingReceiver mCancelPopupHandlingReceiver;


    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor for PersonalAccountConfirmPopup.
     * @param context : Instance of Context.
     */
    public PersonalAccountConfirmPopup(Context context) {
        super(context);
        mContext = context;
        mCancelPopupHandlingReceiver = new CancelPopupHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used for  setting  listener to close add fragment from screen.
     * @param closeAddNewFragment : Object of ICloseAddNameFragment.
     */
    public void setCloseAddNewFragment(ICloseAddNameFragment closeAddNewFragment) {
        sCloseAddNameFragment = closeAddNewFragment;
    }

    /**
     * @brief Method to show confirm popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        if (mContext != null) {
            mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_SHOW_POPUP);
            PersonalAccountPopupPresenter.getInstance(mContext
                    .getApplicationContext()).dismissWithType(UiConstants.POPUP_TYPE_CONFIRM_CANCEL);
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.confirm_cancel_popup);

            final Intent continueIntent = PopupManager.getInstance().createIntent();
            continueIntent.setClass(mContext, CancelPopupHandlingReceiver.class);
            continueIntent.setAction(UiConstants.ACTION_POPUP_CANCEL_CONFIRMATION);
            final PendingIntent continuePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, continueIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_left, continuePendingIntent);

            final Intent backIntent = PopupManager.getInstance().createIntent();
            backIntent.setClass(mContext, CancelPopupHandlingReceiver.class);
            backIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent backPendingIntent = PendingIntent.getBroadcast(mContext,
                   UiConstants.POPUP_REQUEST_CODE, backIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_back_btn_layout, backPendingIntent);

            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, CancelPopupHandlingReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_cancel_btn_layout, closePendingIntent);

            final Intent exitIntent = PopupManager.getInstance().createIntent();
            exitIntent.setClass(mContext, CancelPopupHandlingReceiver.class);
            exitIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent exitPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, exitIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_right, exitPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.button_left, R.id.button_right, R.id.image_back_btn, R.id.image_cancel_btn_layout};

            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN).setDisplayTime(0).setContent(views)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);

            mConfirmCancelPopupReceiptNumber = getPopupPresenterInstance().showPopup(
                    UiConstants.POPUP_TYPE_CONFIRM_CANCEL, reqInfo, mCancelPopupHandlingListener);

            mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_RECEIPT_NUMBER, mConfirmCancelPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(exitIntent);
            intentList.add(continueIntent);
            intentList.add(backIntent);
            PersonalAccountPopupPresenter.getInstance(mContext)
                    .registerIntent(intentList, mConfirmCancelPopupReceiptNumber);
        }
    }

    /**
     * @brief Method is called to dismiss popup
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_DISMISS_POPUP);
        if (mConfirmCancelPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
            getPopupPresenterInstance().dismissPopup(mConfirmCancelPopupReceiptNumber);
        }
        mConfirmCancelPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
        mCancelPopupHandlingReceiver = null;
        mCancelPopupHandlingListener = null;

    }

    /**
     * @brief Method used to register WelcomePopupCancelHandlingReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CANCEL_CONFIRMATION);
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.getApplicationContext().registerReceiver(mCancelPopupHandlingReceiver, intentFilter);
        }
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_REGISTER_RECEIVER);
    }

    /**
     * clear instance of callback
     */
    public void nullifyInstance() {
        sCloseAddNameFragment = null;
        unRegisterReceiver();
    }


    /**
     * @brief CancelPopupHandlingReceiver is used to handle button events.
     */
    public static class CancelPopupHandlingReceiver extends BroadcastReceiver {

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
            mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_ON_RECEIVE_ACTION, intent.getAction());
            switch (intent.getAction()) {
                case UiConstants.ACTION_POPUP_CANCEL_CONFIRMATION:
                    PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                    sRetain = true;
                    PersonalAccountUtilities.setAddNameKeyboardShowing(sRetain);
                    mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
                    Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(PA_PACKAGE_NAME);
                    context.startActivity(launchIntent);
                    PersonalAccountPopupPresenter.getInstance(context
                            .getApplicationContext()).dismissWithType(UiConstants.POPUP_TYPE_CONFIRM_CANCEL);
                    PersonalAccountUtilities.setNormalRvcDisplayingStatusOverAddNameFragment(false);
                    break;

                case UiConstants.ACTION_POPUP_CLOSE:
                    PersonalAccountUtilities.setAddNameKeyboardShowing(false);
                    PersonalAccountUtilities.setChangeNameKeyboardShowing(false);
                    sRetain = false;
                    mLogUtility.info(LogUtilityConstants.PA_KEYBOARD_SHOWING_FALSE);
                    PersonalAccountPopupPresenter.getInstance(context).dismissWithType(UiConstants
                            .POPUP_TYPE_CONFIRM_CANCEL);
                    if (sCloseAddNameFragment != null) {
                        sCloseAddNameFragment.closeAddNameFragment();
                    } else {
                        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_CLOSE_ADD_NAME_FRAGMENT_NULL);
                    }

                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_ON_RECEIVE_INVALID_INTENT);
                    break;
            }
        }
    }

    /**
     * @brief CancelPopupHandlingListener is used to handle ExtPopupNotificationListener.
     */
    public class CancelPopupHandlingListener implements ExtPopupNotificationListener {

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
            if (displayStatus != PopupConstants.DISPLAY_STATUS_SHOW
                    || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                    PersonalAccountPopupPresenter.getInstance(mContext)
                            .onForceRemovePopupShowStatus(UiConstants.POPUP_TYPE_CONFIRM_CANCEL);
                }
                unRegisterReceiver();
                if (sCloseAddNameFragment != null && !sRetain) {
                    sCloseAddNameFragment.closeAddNameFragment();
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_CLOSE_ADD_NAME_FRAGMENT_STATECHANGE_NULL);
                }
                sRetain = false;
            } else {
                mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_ONSTATE_CHANGED_POPUP_NOT_DISPOSED);
            }
        }

    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        if (mContext != null) {
            mContext.unregisterReceiver(mCancelPopupHandlingReceiver);
        }
        mLogUtility.info(LogUtilityConstants.PA_CONFIRM_POPUP_UNREGISTER_RECEIVER);
    }
}
