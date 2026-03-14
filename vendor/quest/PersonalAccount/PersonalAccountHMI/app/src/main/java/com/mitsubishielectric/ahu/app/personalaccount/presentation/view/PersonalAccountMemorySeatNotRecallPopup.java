/**
 * @file        PersonalAccountMemorySeatNotRecallPopup.java
 * @brief       PersonalAccountMemorySeatNotRecallPopup is used to
 *              The memory seat position linked to this Profile cannot be recalled
 *              while the vehicle is in motion.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief PersonalAccountMemorySeatNotRecallPopup is used to
 *        The memory seat position linked to this Profile cannot be recalled
 *        while the vehicle is in motion.
 */
public class PersonalAccountMemorySeatNotRecallPopup extends PersonalAccountBasePopupHandler {

    /**
     * Instance of Handler.
     */
    private Handler mPopupHandler = new Handler();

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote welcome popup receipt number.
     */
    private int mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of PersonalAccountMemorySeatNotRecallPopListener.
     */
    private PersonalAccountMemorySeatNotRecallPopListener mPersonalAccountMemorySeatNotRecallPopListener = new
            PersonalAccountMemorySeatNotRecallPopListener();

    /**
     * Instance of PersonalAccountMemorySeatNotRecallPopupHandlingReceiver.
     */
    private PersonalAccountMemorySeatNotRecallPopupHandlingReceiver
            mPersonalAccountMemorySeatNotRecallPopupHandlingReceiver;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;


    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     *
     */
    public PersonalAccountMemorySeatNotRecallPopup(Context context) {
        super(context);
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_CONSTRUCTOR);
        mContext = context;
        mScreenResolution = ScreenResolution.getInstance(context);
        mPersonalAccountMemorySeatNotRecallPopupHandlingReceiver
                = new PersonalAccountMemorySeatNotRecallPopupHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used to show popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        if (mContext != null && data instanceof PersonalAccountData) {
            PersonalAccountData personalAccountData = (PersonalAccountData) data;
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            dismissPopup();
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .pop_up_memory_seat_not_recall_on_switch_user);
            String accountName = personalAccountData.getName();

            PersonalAvatarData personalAvatarData = personalAccountData.getAvatarData();
            loadAvatarIcon(views, personalAvatarData, accountName);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN).setDisplayTime(UiConstants
                    .POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true);

            int[] buttonIds = {R.id.image_button_close, R.id.button_ok};
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);

            //Setting Click event for close button.
            Intent popupCloseIntent = setIntentAction(views,
                    R.id.image_button_close);
            //Setting Click event for yes button.
            Intent okButtonIntent = setIntentAction(views,
                    R.id.button_ok);

            onAccountLoadedFinish(popupCloseIntent,
                    okButtonIntent, reqInfo);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_MEMORYSEAT_NOT_RECALL_SHOW_POPUP_ACTIVITY_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_SHOW_POPUP_EXIT);

    }

    /**
     * Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        mPopupHandler.removeCallbacksAndMessages(null);
        if (mPopUpReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
            getPopupPresenterInstance().dismissPopup(mPopUpReceiptNumber);
        }
        mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }


    /**
     * @brief Method to handle all intents from welcome popup method.
     * @param okIntent : Instance of ok text intent.
     * @param closeIntent : Instance of popup close intent.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     */
    private void onAccountLoadedFinish(Intent okIntent, Intent
            closeIntent, ExtPopupReqInfo reqInfo) {
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_ON_ACCOUNT_LOADED_FINISH);
        try {
            mPopUpReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                    .POPUP_TYPE_WELCOME_ON_START, reqInfo, mPersonalAccountMemorySeatNotRecallPopListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            intentList.add(okIntent);
            getPopupPresenterInstance().registerIntent(intentList, mPopUpReceiptNumber);
        } catch (IllegalArgumentException exception) {
            mLogUtility.warn(LogUtilityConstants
                            .PA_MEMORYSEAT_NOT_RECALL_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION,
                    exception.getMessage());
        }
    }

    /**
     * @brief Method to load avatar icon in popup
     * @param views : Instance of RemoteViews
     * @param personalAvatarData : Instance of personal avatar data
     * @param accountName : Current active name
     */
    private void loadAvatarIcon(RemoteViews views, PersonalAvatarData personalAvatarData, String accountName) {
        if (personalAvatarData != null) {
            int accountType = personalAvatarData.getAvatarType();
            int defSize = UiConstants.BITMAP_DEFAULT_SIZE;
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LOAD_AVATAR_ACCOUNT_TYPE, accountType);
            switch (accountType) {
                case UiConstants.AVATAR_TYPE_IMAGE:
                    String image = personalAvatarData.getFirstResourceId();
                    Drawable drawable = PersonalAccountUtilities.getDrawableResource(mContext, image);
                    Bitmap avatarBitmap = PersonalAccountUtilities.getAvatarBitmap(drawable);
                    views.setImageViewBitmap(R.id.image_current_active_avatar, avatarBitmap);

                    break;

                case UiConstants.AVATAR_TYPE_COLOR:
                    if (accountName != null && accountName.length() > UiConstants.ACCOUNT_NAME_BEGIN_INDEX) {
                        boolean isAvatarSquare = PersonalAccountServiceInterfaceManager
                                .getInstance().isAvatarShapeSquare();
                        String text = accountName.substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                                UiConstants.ACCOUNT_NAME_FIRST_INDEX);
                        String textColor = personalAvatarData.getFirstResourceId();
                        String textBackgroundColor = personalAvatarData.getSecondResourceId();
                        Bitmap bitmapAvatar = PersonalAccountUtilities
                                .getColorBasedBitmap(text, textColor, textBackgroundColor);
                        if (!isAvatarSquare) {
                            Drawable roundedImageDrawable = PersonalAccountUtilities.createRoundedBitmapDrawable(
                                    mContext.getResources(), bitmapAvatar);
                            bitmapAvatar.recycle();
                            bitmapAvatar = PersonalAccountUtilities.createBitmapFromDrawable(
                                    roundedImageDrawable, defSize, defSize);
                        }
                        views.setImageViewBitmap(R.id.image_current_active_avatar, bitmapAvatar);

                    } else {
                        mLogUtility.info(LogUtilityConstants
                                .PA_MEMSEAT_NOT_RECALL_POPUP_LOAD_AVATAR_ICON_ACC_NME_INVALID);
                    }
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants
                            .PA_MEMORYSEAT_NOT_RECALL_POPUP_LOAD_AVATAR_ICON_AVATAR_TYPE_INVALID);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_MEMORYSEAT_NOT_RECALL_POPUP_LOAD_AVATAR_ICON_AVATAR_DATA_NULL);
        }
    }

    /**
     * @brief Method for set display position of popup
     * @return Point : Points to set display positions will be returned.
     */
    public Point setDisplayPosition() {
        int x = UiConstants.X_POSITION;
        int y = UiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            x = mContext.getResources().getInteger(R.integer.popup_x_pos);
            y = mContext.getResources().getInteger(R.integer.popup_y_pos);

        } else {
            mLogUtility.info(LogUtilityConstants.PA_MEMORYSEAT_NOT_RECALL_POPUP_SCREEN_RESOLUTION_NULL);
        }
        return new Point(x, y);
    }

    /**
     * @brief Method to set intent action for
     * @param views : Instance of RemoteView
     * @param buttonId : id of clicked button
     * @return Intent : Intent of corresponding button click
     */
    private Intent setIntentAction(RemoteViews views, int buttonId) {
        final Intent intent = PopupManager.getInstance().createIntent();
        intent.setClass(mContext, PersonalAccountMemorySeatNotRecallPopup
                .PersonalAccountMemorySeatNotRecallPopupHandlingReceiver.class);
        intent.setAction(UiConstants.ACTION_POPUP_CLOSE);
        final PendingIntent popupPendingIntent = PendingIntent.getBroadcast(mContext,
                UiConstants.POPUP_REQUEST_CODE, intent, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(buttonId, popupPendingIntent);
        return intent;
    }


    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_DD_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mPersonalAccountMemorySeatNotRecallPopupHandlingReceiver, intentFilter);
        }
    }

    /**
     * @brief PersonalAccountMemorySeatNotRecallPopupHandlingReceiver is used to handle button events.
     */
    public static class PersonalAccountMemorySeatNotRecallPopupHandlingReceiver extends BroadcastReceiver {

        /**
         *  Instance of log utility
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
            if (intent.getAction().equals(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
                mLogUtility.info(LogUtilityConstants.PA_MEMORYSEAT_NOT_RECALL_POPUP_CLOSED);
            }
        }
    }



    /**
     * @brief PersonalAccountMemorySeatNotRecallPopListener is used to handle ExtPopupNotificationListener.
     */
    private class PersonalAccountMemorySeatNotRecallPopListener implements ExtPopupNotificationListener {

        /**
         *  Instance of log utility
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
            // need future implementation.
            return null;
        }

        /**
         * @brief Method used to notify when onSeekBarProgressChanged.
         * @param displayStatus : show statusF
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
            mLogUtility.info(LogUtilityConstants.PA_MEM_SEAT_ONSTATE_CHNGD_DISPLY_STATUS, displayStatus);
            mLogUtility.info(LogUtilityConstants.PA_MEM_SEAT_ONSTATE_CHNGD_EXINFO, extInfo);
            mLogUtility.info(LogUtilityConstants.PA_MEM_SEAT_ONSTATE_CHNGD_RECEIPT_NMBR, receiptNumber);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus == PopupConstants
                    .DISPLAY_STATUS_REMAIN) {
                PersonalAccountPopupPresenter.getInstance(mContext).updateReceiptNumber(UiConstants
                        .POPUP_TYPE_WELCOME_ON_START, receiptNumber);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_MEMORYSEAT_NOT_RECALL_POPUP_INVALID_DISPLY_STATUS);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                mContext.unregisterReceiver(mPersonalAccountMemorySeatNotRecallPopupHandlingReceiver);
            }
        }
    }
}
