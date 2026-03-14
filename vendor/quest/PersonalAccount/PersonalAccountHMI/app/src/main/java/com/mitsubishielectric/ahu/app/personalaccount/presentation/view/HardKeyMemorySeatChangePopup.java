/**
 * @file        HardKeyMemorySeatChangePopup.java
 * @brief       HardKeyMemorySeatChangePopup is used to show memory seat change popup on hard key press.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.os.Handler;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountActivity;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * HardKeyMemorySeatChangePopup is used to show memory seat change popup on hard key press.
 */
public class HardKeyMemorySeatChangePopup extends PersonalAccountBasePopupHandler {

    /**
     * Variable to store manual close click
     */
    private static boolean sManualClose = false;

    /**
     * Integer variable to denote memory seat selected through hard key.
     */
    private static int sHardKeySelectedMemorySeat;

    /**
     * Instance of PersonalAccountData.
     */
    private static PersonalAccountData sPersonalAccountData;

    /**
     * Integer variable to denote welcome popup receipt number.
     */
    private int mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;


    /**
     * Instance of Handler.
     */
    private Handler mPopupHandler = new Handler();

    /**
     * Instance of Context.
     */
    private Context mContext;



    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of PersonalAccountHardKeyMemorySeatChangePopListener.
     */
    private PersonalAccountHardKeyMemorySeatChangePopListener mPersonalAccountHardKeyMemorySeatChangePopListener = new
            PersonalAccountHardKeyMemorySeatChangePopListener();

    /**
     * Instance of HardKeyMemorySeatChangePopupHandlingReceiver.
     */
    private HardKeyMemorySeatChangePopupHandlingReceiver mHardKeyMemorySeatChangePopupHandlingReceiver;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @param context : Instance of Context.
     * @brief Constructor for HardKeyMemorySeatChangePopup.
     */
    public HardKeyMemorySeatChangePopup(Context context) {
        super(context);
        mContext = context;
        mScreenResolution = ScreenResolution.getInstance(context);
        mHardKeyMemorySeatChangePopupHandlingReceiver = new HardKeyMemorySeatChangePopupHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used to show popup
     * @param  accountData : Instance of Object.
     */
    @Override
    public void showPopup(Object accountData) {
        if (mContext != null && accountData instanceof PersonalAccountData) {
            PersonalAccountData personalAccountData = (PersonalAccountData) accountData;
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            dismissPopup();

            int accountStatus = personalAccountData.getAccountStatus();
            if (accountStatus == PersonalAccountConstants.VALET_ACCOUNT) {
                mLogUtility.info(LogUtilityConstants.HARD_KEY_MEMORYSEAT_CHANGE_POPUP_SHOW_POPUP_VALET_ACCOUNT);
            } else {
                sPersonalAccountData = personalAccountData;
                int popupLayoutId = setPopupOnStartLayout();
                RemoteViews views = new RemoteViews(mContext.getPackageName(), popupLayoutId);
                views.setViewPadding(UiConstants.WELCOME_POPUP_REMOTEVIEW_ID,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_LEFT,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_TOP,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_RIGHT,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_BOTTOM);
                String accountName = personalAccountData.getName();
                if (accountName != null) {
                    if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                        accountName =  mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
                    } else if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                        accountName =  mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
                    } else {
                        mLogUtility.info(LogUtilityConstants
                                .HARD_KEY_MEMORYSEAT_CHANGE_POPUP_SHOW_POPUP_NO_DEFAULT_PROFILE);
                    }
                }

                String content = mContext.getString(
                        hmi.common.resources.R.string.pa_memory_seat_new_postion_saved);
                String loadingText = String.format(content, accountName);

                views.setTextViewText(R.id.text_memory_seat_save_popup_subtitle_part1, loadingText);



                reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                        .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN).setDisplayTime(UiConstants
                        .POPUP_DISPLAY_TIMEOUT_ON_START).setContent(views).setUserOperation(true);

                int[] buttonIds = {R.id.button_memory_seat_save,
                                   R.id.button_memory_seat_save_cancel, R.id.image_cancel_btn_layout};
                reqInfo.setOperationEnabledParts(buttonIds);
                reqInfo.setCanceledOnTouchOutside(false);

                //Setting Click event for close button.
                Intent popupCloseIntent = setIntentAction(views,
                        UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_CANCEL_BUTTON,
                        R.id.image_cancel_btn_layout);
                //Setting Click event for yes button.
                Intent yesButtonIntent = setIntentAction(views,
                        UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_YES_BUTTON,
                        R.id.button_memory_seat_save);
                //Setting Click event for no button.
                Intent noButtonIntent = setIntentAction(views,
                        UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_CANCEL_BUTTON,
                        R.id.button_memory_seat_save_cancel);

                onAccountLoadedFinish(popupCloseIntent,
                        yesButtonIntent, noButtonIntent, reqInfo);
            }

        } else {
            mLogUtility.info(LogUtilityConstants.HARD_KEY_MEMORYSEAT_CHANGE_POPUP_SHOW_POPUP_ACTIVITY_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_SHOW_POPUP_EXIT);
    }

    /**
     * @brief Method to set popup on start layout
     * @return int : Id of popup layout
     */
    private int setPopupOnStartLayout() {
        int popupLayoutId;
        popupLayoutId = R.layout.fragment_memory_seat_save_popups;
        Point point = new Point();
        if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            point.x = mContext.getResources().getInteger(R.integer.welcome_popup_position_large_x_value);
            point.y = mContext.getResources().getInteger(R.integer.welcome_popup_position_large_y_value);
        } else {
            point.x = R.dimen.welcome_popup_position_large_x_value;
            point.y = R.dimen.welcome_popup_position_large_y_value;
        }
        return popupLayoutId;
    }


    /**
     * @brief Method to set intent action for
     * @param views : Instance of RemoteView
     * @param intentAction : Intent action
     * @param buttonId : id of clicked button
     * @return Intent : Intent of corresponding button click
     */
    private Intent setIntentAction(RemoteViews views, String intentAction, int buttonId) {
        final Intent intent = PopupManager.getInstance().createIntent();
        intent.setClass(mContext, HardKeyMemorySeatChangePopup.HardKeyMemorySeatChangePopupHandlingReceiver.class);
        intent.setAction(intentAction);
        final PendingIntent popupPendingIntent = PendingIntent.getBroadcast(mContext,
                UiConstants.POPUP_REQUEST_CODE, intent, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(buttonId, popupPendingIntent);
        return intent;
    }

    /**
     * @brief Method to handle all intents from welcome popup method.
     * @param closeIntent : Instance of popup close intent.
     * @param yesButtonIntent : Instance of account switch intent.
     * @param noButtonIntent : Instance of edit account intent.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     */
    private void onAccountLoadedFinish(final Intent closeIntent,
                                       final Intent yesButtonIntent,
                                       final Intent noButtonIntent,
                                       final ExtPopupReqInfo reqInfo) {
        try {
            mPopUpReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                    .POPUP_TYPE_WELCOME_ON_START, reqInfo, mPersonalAccountHardKeyMemorySeatChangePopListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            intentList.add(yesButtonIntent);
            intentList.add(noButtonIntent);
            getPopupPresenterInstance().registerIntent(intentList, mPopUpReceiptNumber);
        } catch (IllegalArgumentException exception) {
            mLogUtility.warn(LogUtilityConstants.PA_HARDKEY_MEM_CHNG_POPUP_ONACC_LOADED_FINISH_ILLEGAL_ARGU_EXCEPTN);
        }
    }


    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_DISMISS_POPUP);
        mPopupHandler.removeCallbacksAndMessages(null);
        if (mPopUpReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
            getPopupPresenterInstance().dismissPopup(mPopUpReceiptNumber);
        }
        mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_DISMISS_POPUP_RECEIPT_NUMBER, mPopUpReceiptNumber);
    }

    /**
     * @brief Method used to register mHardKeyMemorySeatChangePopupHandlingReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_CANCEL_BUTTON);
        intentFilter.addAction(UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_YES_BUTTON);
        intentFilter.addAction(UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_NO_BUTTON);
        if (mContext != null) {
            mContext.registerReceiver(mHardKeyMemorySeatChangePopupHandlingReceiver, intentFilter);
        }
    }

    /**
     * @brief Method to set popup on start layout
     * @param hardKeySelectedMemorySeat : memory seat selected through hard key
     */
    public static void setHardKeySelectedMemorySeat(int hardKeySelectedMemorySeat) {
        sHardKeySelectedMemorySeat = hardKeySelectedMemorySeat;
    }

    /**
     * @brief HardKeyMemorySeatChangePopupHandlingReceiver is used to handle button events.
     */
    public static class HardKeyMemorySeatChangePopupHandlingReceiver extends BroadcastReceiver {

        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {

            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            switch (intent.getAction()) {
                case UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_CANCEL_BUTTON:
                    sManualClose = true;
                    PersonalAccountPopupPresenter.getInstance(context).dismissAllPopup();
                    break;

                case UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_YES_BUTTON:
                    sManualClose = false;
                    Intent intentYesButton = new Intent();
                    intentYesButton.setClass(context, PersonalAccountActivity.class);
                    intentYesButton.putExtra(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, UiConstants
                            .HARD_KEY_MEMORY_SEAT);
                    PersonalAccountData personalAccountData = sPersonalAccountData;
                    int hardKeySelectedMemorySeat = sHardKeySelectedMemorySeat;
                    intentYesButton.putExtra(UiConstants.HARD_KEY_PERSONAL_ACCOUNT_DATA_ID,
                            personalAccountData.getId());
                    intentYesButton.putExtra(UiConstants.HARD_KEY_MEMORY_SEAT_SELECTED_NUMBER,
                            hardKeySelectedMemorySeat);
                    intentYesButton.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                    context.startActivity(intentYesButton);
                    PersonalAccountPopupPresenter.getInstance(context).dismissPopup(receiptNumber);
                    break;


                case UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_NO_BUTTON:
                    sManualClose = false;
                    PersonalAccountPopupPresenter.getInstance(context).dismissPopup(receiptNumber);
                    break;

                default:
                    sManualClose = false;
                    mLogUtility.warn(LogUtilityConstants.PA_HARDKEY_MEMORYSEAT_CHANGE_POPUP_ONRECIEVE_ERROR);
                    break;
            }
        }
    }

    /**
     * @brief PersonalAccountWelcomePopupOnStartListener is used to handle ExtPopupNotificationListener.
     */
    private class PersonalAccountHardKeyMemorySeatChangePopListener implements ExtPopupNotificationListener {

        /**
         * Instance of log utility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method used to get the list view details.
         * @param position      : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId    : resource id denoting the list item.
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
         * @param displayStatus : show statusF
         * @param extInfo       : extInfo value.
         * @param receiptNumber : receipt number.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
            // need future implementation.
        }

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus == PopupConstants
                    .DISPLAY_STATUS_REMAIN) {
                PersonalAccountPopupPresenter.getInstance(mContext).updateReceiptNumber(UiConstants
                        .POPUP_TYPE_WELCOME_ON_START, receiptNumber);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .HARD_KEY_MEMORYSEAT_CHANGE_POPUP_ON_STATE_CHANGED_INVALID_DISPLAY_STATUS);
            }
            if (sManualClose && extInfo == PopupConstants.DISPOSE_CANCELED) {
                mLogUtility.info(LogUtilityConstants.HARD_KEY_MEMORYSEAT_CHANGE_POPUP_CANCEL_BUTTON_CLICKED);

            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                mContext.unregisterReceiver(mHardKeyMemorySeatChangePopupHandlingReceiver);
            }
        }
    }


}
