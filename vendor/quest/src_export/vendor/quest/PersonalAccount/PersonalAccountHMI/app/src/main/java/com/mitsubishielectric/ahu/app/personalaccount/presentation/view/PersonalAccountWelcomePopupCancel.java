/**
 * @file        PersonalAccountWelcomePopupCancel.java
 * @brief       PersonalAccountWelcomePopupCancel is used to show popup for welcome popup cancel options.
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
import android.graphics.Point;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBasePopupHandler;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief PersonalAccountWelcomePopupCancel is used to show popup for welcome popup cancel options.
 */
public class PersonalAccountWelcomePopupCancel extends PersonalAccountBasePopupHandler {
    /**
     * Integer variable to denote welcome cancel popup receipt number.
     */
    private int mWelcomeCancelPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of PersonalAccountWelcomeCancelPopupListener.
     */
    private PersonalAccountWelcomeCancelPopupListener mPersonalAccountWelcomeCancelPopupListener = new
            PersonalAccountWelcomeCancelPopupListener();
    /**
     * Instance of WelcomePopupHandlingReceiver.
     */
    private WelcomePopupCancelHandlingReceiver mWelcomePopupCancelHandlingReceiver;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor for PersonalAccountWelcomePopupCancel.
     * @param context : Instance of Context.
     */
    public PersonalAccountWelcomePopupCancel(Context context) {
        super(context);
        mContext = context;
        mWelcomePopupCancelHandlingReceiver = new WelcomePopupCancelHandlingReceiver();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to show popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_SHOW_POPUP);
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.welcome_popup_close);

            final Intent remindMeLaterIntent = PopupManager.getInstance().createIntent();
            remindMeLaterIntent.setClass(mContext, WelcomePopupCancelHandlingReceiver.class);
            remindMeLaterIntent.setAction(UiConstants.ACTION_POPUP_REMIND_ME_LATER);
            final PendingIntent remindMeLaterPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, remindMeLaterIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.layout_image_remind_me_later, remindMeLaterPendingIntent);
            views.setOnClickPendingIntent(R.id.linear_layout_popup_close_container, remindMeLaterPendingIntent);
            views.setOnClickPendingIntent(R.id.layout_text_remind_me_later, remindMeLaterPendingIntent);

            final Intent doNotShowMeAgainIntent = PopupManager.getInstance().createIntent();
            doNotShowMeAgainIntent.setClass(mContext, WelcomePopupCancelHandlingReceiver.class);
            doNotShowMeAgainIntent.setAction(UiConstants.ACTION_POPUP_DONT_SHOW_ME_AGAIN);
            final PendingIntent doNotShowMeAgainPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, doNotShowMeAgainIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.layout_image_do_not_show_me_again, doNotShowMeAgainPendingIntent);
            views.setOnClickPendingIntent(R.id.layout_do_not_show_me_again, doNotShowMeAgainPendingIntent);
            views.setOnClickPendingIntent(R.id.layout_text_do_not_show_me_again, doNotShowMeAgainPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.image_remind_me_later, R.id.image_do_not_show_me_again};

            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(UiConstants.CANCEL_POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            reqInfo.setCanceledOnTouchOutside(true);

            mWelcomeCancelPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                    .POPUP_TYPE_CANCEL_WELCOME, reqInfo, mPersonalAccountWelcomeCancelPopupListener);
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_RECEIPT_NUMBER,
                    mWelcomeCancelPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(remindMeLaterIntent);
            intentList.add(doNotShowMeAgainIntent);
            PersonalAccountPopupPresenter.getInstance(mContext)
                    .registerIntent(intentList, mWelcomeCancelPopupReceiptNumber);
        }
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_DISMISS_POPUP);
        if (mWelcomeCancelPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
            getPopupPresenterInstance().dismissPopup(mWelcomeCancelPopupReceiptNumber);
        }
        mWelcomeCancelPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }

    /**
     * @brief Method for set display position of popup
     * @return Point : Points to set display positions will be returned.
     */
    public Point setDisplayPosition() {
        int x = UiConstants.X_POSITION;
        int y = UiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_SET_DISPLY_POS_SCREEN_SIZE, screenSize);
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                Point p = new Point();
                x = p.x;
                y = p.y;
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos);
            } else {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos_loading_popup);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos_loading_popup);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_SET_DISPLAY_POS_SCREEN_RESOLUTION_NULL);

        }
        return new Point(x, y);
    }


    /**
     * @brief Method used to register WelcomePopupCancelHandlingReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_REMIND_ME_LATER);
        intentFilter.addAction(UiConstants.ACTION_POPUP_DONT_SHOW_ME_AGAIN);
        if (mContext != null) {
            mContext.registerReceiver(mWelcomePopupCancelHandlingReceiver, intentFilter);
        }
    }

    /**
     * @brief WelcomePopupCancelHandlingReceiver is used to handle button events.
     */
    public static class WelcomePopupCancelHandlingReceiver extends BroadcastReceiver {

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
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_ON_RECEIVE);
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            PersonalAccountPopupPresenter popupPresenter = PersonalAccountPopupPresenter
                    .getInstance(context.getApplicationContext());
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_ON_RECEIVE_ACTION, intent.getAction());
            switch (intent.getAction()) {
                case UiConstants.ACTION_POPUP_REMIND_ME_LATER:
                    popupPresenter.dismissPopup(receiptNumber);
                    break;

                case UiConstants.ACTION_POPUP_DONT_SHOW_ME_AGAIN:
                    popupPresenter.dismissPopup(receiptNumber);
                    PersonalAccountData personalAccountData =
                            PersonalAccountServiceInterfaceManager.getInstance().getActiveAccount();
                    if (personalAccountData != null) {
                        int activeAccountData = personalAccountData.getId();
                        boolean serviceConnection = PersonalAccountServiceInterfaceManager.getInstance()
                                .isServiceConnected();
                        if (serviceConnection) {
                            PersonalAccountServiceInterfaceManager.getInstance().setAccountPopupSize(activeAccountData,
                                    UiConstants.POPUP_SIZE_OFF);
                        } else {
                            PersonalAccountServiceInterfaceManager.getInstance().serviceBindRequest(context
                                            .getApplicationContext(), true);
                        }
                    } else {
                        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_ON_RECEIVE_NULL_INSTANCE);
                    }
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_ON_RECEIVE_INVALID_INTENT);
                    break;
            }
        }
    }

    /**
     * @brief PersonalAccountWelcomeCancelPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountWelcomeCancelPopupListener implements ExtPopupNotificationListener {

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
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_ONSTATE_CHANGED_POPUP_NOT_DISPOSED);

            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CANCEL_UNREGISTER_RECEIVER);
            if (mContext != null) {
                mContext.unregisterReceiver(mWelcomePopupCancelHandlingReceiver);
            }
        }
    }
}
