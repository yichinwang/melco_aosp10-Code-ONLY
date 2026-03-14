/**
 * @file        PersonalAccountWelcomePopup.java
 * @brief       PersonalAccountWelcomePopup is used to show welcome popup.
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
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.BroadCastReceiverUtility;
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
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @brief PersonalAccountWelcomePopup is used to show welcome popup.
 */
public class PersonalAccountWelcomePopup extends PersonalAccountBasePopupHandler {

    /**
     * Integer variable to denote welcome popup receipt number.
     */
    private int mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of PersonalAccountWelcomePopupListener.
     */
    private PersonalAccountWelcomePopupListener mPopupListener = new PersonalAccountWelcomePopupListener();

    /**
     * Instance of WelcomePopupHandlingReceiver.
     */
    private WelcomePopupHandlingReceiver mWelcomePopupHandlingReceiver;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * @brief Constructor for PersonalAccountWelcomePopup.
     * @param context : Instance of context.
     */
    public PersonalAccountWelcomePopup(Context context) {
        super(context);
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_CONSTRUCTOR);
        mScreenResolution = ScreenResolution.getInstance(context);
        mContext = context;
        mWelcomePopupHandlingReceiver = new WelcomePopupHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWelcomePopupHandlingReceiver, intentFilter);
            BroadCastReceiverUtility.getInstance().addReceivers(mWelcomePopupHandlingReceiver);
        }
    }

    /**
     * @brief Method used to show popup
     * @param  accountData : Instance of Object.
     */
    @Override
    public void showPopup(Object accountData) {
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_SHOW_POPUP_ENTRY);
        if (mContext != null && accountData instanceof PersonalAccountData) {
            PersonalAccountData personalAccountData = (PersonalAccountData) accountData;
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.welcome_popup_switch_account);
            String accountName = personalAccountData.getName();
            if (accountName != null) {
                Locale locale = PersonalAccountUtilities.changeLocale(personalAccountData.getProfileLanguage());
                Configuration config = new Configuration(mContext.getResources().getConfiguration());
                config.setLocale(locale);
                if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                    accountName = mContext.createConfigurationContext(config)
                            .getString(hmi.common.resources.R.string.pa_default_account_name);
                } else if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                    accountName = mContext.createConfigurationContext(config)
                            .getString(hmi.common.resources.R.string.pa_default_second_account_name);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_SHOW_POPUP_DEFAULT_NAME_NOT_SET);
                }
                PersonalAvatarData personalAvatarData = personalAccountData.getAvatarData();
                int accountStatus = personalAccountData.getAccountStatus();
                if (accountStatus == UiConstants.LAYOUT_WITH_DEFAULT_ACCOUNT) {
                    boolean isDefaultAccount = true;
                }
                loadAvatarIcon(views, personalAvatarData,
                        PersonalAccountUtilities.unicodeWrap(accountName));
                String content = mContext.createConfigurationContext(config)
                        .getString(hmi.common.resources.R.string.pa_title_welcome_popup);
                String profileName = PersonalAccountUtilities.unicodeWrap(accountName);
                String welcomeText = String.format(content, profileName);
                views.setTextViewText(R.id.text_current_active_profile_name, welcomeText);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_SHOW_POPUP_ACC_NAME_NULL);

            }
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN).setDisplayTime(UiConstants
                    .POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true);

            //Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, WelcomePopupHandlingReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_button_close, avatarPendingIntent);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            int[] buttonIds = {R.id.image_button_close};
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);
            try {
                if (personalAccountData.getPopUpSize() != UiConstants.POPUP_SIZE_OFF) {
                    mPopUpReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                            .POPUP_TYPE_WELCOME, reqInfo, mPopupListener);
                    List<Intent> intentList = new ArrayList<>();
                    intentList.add(closeIntent);
                    getPopupPresenterInstance().registerIntent(intentList, mPopUpReceiptNumber);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_SHOW_POPUP_TURNED_OFF);
                }
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_WELCOME_POPUP_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION, exception.getMessage());
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_SHOW_POPUP_ACTIVITY_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_SHOW_POPUP_EXIT);
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_DISMISS_POPUP);
        if (mPopUpReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER && getPopupPresenterInstance()
                != null) {
            getPopupPresenterInstance().dismissPopup(mPopUpReceiptNumber);
        }
        if (mContext != null) {
            BroadCastReceiverUtility.getInstance()
                    .unregisterReceiver(mWelcomePopupHandlingReceiver, mContext);
        }
        mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
        mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_DISMISS_POPUP_RECEIPT_NUMBER, mPopUpReceiptNumber);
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
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                Point p = new Point();
                x = p.x;
                y = p.y;
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos);
            } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos_loading_popup_zero);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos_loading_popup);
            } else {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos_loading_popup);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos_loading_popup);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_SET_DISPLAY_POS_SCREEN_RESOLUTN_NULL);
        }
        return new Point(x, y);
    }


    /**
     * @brief Method to load avatar icon in popup
     * @param views : Instance of RemoteViews
     * @param personalAvatarData : Instance of personal avatar data
     * @param accountName : Current active name
     */
    private void loadAvatarIcon(RemoteViews views, PersonalAvatarData personalAvatarData, String accountName) {
        if (personalAvatarData != null) {
            boolean isAvatarSquare = PersonalAccountServiceInterfaceManager
                    .getInstance().isAvatarShapeSquare();
            int accountType = personalAvatarData.getAvatarType();
            int defSize = UiConstants.BITMAP_DEFAULT_SIZE;
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_LOAD_AVATAR_ACCOUNT_TYPE, accountType);
            switch (accountType) {
                case UiConstants.AVATAR_TYPE_IMAGE:
                    String image = personalAvatarData.getFirstResourceId();
                    Drawable drawable = PersonalAccountUtilities.getDrawableResource(mContext, image);
                    Bitmap avatarBitmap = PersonalAccountUtilities.getAvatarBitmap(drawable);
                    if (!isAvatarSquare) {
                        Drawable roundedImageDrawable = PersonalAccountUtilities.createRoundedBitmapDrawable(
                                mContext.getResources(), avatarBitmap);
                        avatarBitmap.recycle();
                        avatarBitmap = PersonalAccountUtilities.createBitmapFromDrawable(
                                roundedImageDrawable, defSize, defSize);
                    }
                    views.setImageViewBitmap(R.id.image_current_active_avatar, avatarBitmap);
                    break;

                case UiConstants.AVATAR_TYPE_COLOR:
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
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_LOAD_AVATAR_ICON_INVALID_TYPE);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_LOAD_AVATAR_ICON_NULL_DATA);
        }
    }

    /**
     * @brief WelcomePopupHandlingReceiver is used to handle button events.
     */
    public static class WelcomePopupHandlingReceiver extends BroadcastReceiver {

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
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_ON_RECEIVE);
            if (intent.getAction().equals(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountUtilities.setImmediatePopupLoadingFlag(false);
                PersonalAccountPopupPresenter popupPresenter = PersonalAccountPopupPresenter
                        .getInstance(context.getApplicationContext());
                popupPresenter.dismissWithType(UiConstants.POPUP_TYPE_WELCOME);
            }
        }
    }

    /**
     * @brief PersonalAccountWelcomePopupListener is used to handle ExtPopupNotificationListener.
     */
    private class PersonalAccountWelcomePopupListener implements ExtPopupNotificationListener {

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
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW);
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
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED);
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
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_LISTENER_ON_STATE_CHANGED);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_WELCOME_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                BroadCastReceiverUtility.getInstance()
                        .unregisterReceiver(mWelcomePopupHandlingReceiver, mContext);
            }
        }
    }
}


