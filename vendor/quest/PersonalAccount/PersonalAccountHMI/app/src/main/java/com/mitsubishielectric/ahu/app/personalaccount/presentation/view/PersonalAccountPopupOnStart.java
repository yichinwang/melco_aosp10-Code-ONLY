/**
 * @file        PersonalAccountPopupOnStart.java
 * @brief       PersonalAccountPopupOnStart is used to show welcome popup on vehicle entry.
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
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.ValetDeactivationEntry;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBasePopupHandler;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief PersonalAccountPopupOnStart is used to show welcome popup on vehicle entry.
 */
public class PersonalAccountPopupOnStart extends PersonalAccountBasePopupHandler {

    /**
     * Variable to store manual close click
     */
    private static boolean sManualClose = false;

    /**
     * Variable to store status is default account or not
     */
    private boolean mDefaultAccount = false;

    /**
     * Variable to store status is avatar shape
     */
    private boolean mIsAvatarSquare;

    /**
     * Variable to store account name
     */
    private String mAccountName;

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
     * Instance of PersonalAccountWelcomePopupOnStartListener.
     */
    private PersonalAccountWelcomePopupOnStartListener mPersonalAccountPopupOnStartListener = new
            PersonalAccountWelcomePopupOnStartListener();

    /**
     * Instance of WelcomePopupOnStartHandlingReceiver.
     */
    private WelcomePopupOnStartHandlingReceiver mWelcomePopupOnStartHandlingReceiver;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor for PersonalAccountPopupOnStart.
     * @param context : Instance of Context.
     */
    public PersonalAccountPopupOnStart(Context context, boolean isSquare) {
        super(context);
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_CONSTRUCTOR);
        mContext = context;
        mIsAvatarSquare = isSquare;
        mScreenResolution = ScreenResolution.getInstance(context);
        mWelcomePopupOnStartHandlingReceiver = new WelcomePopupOnStartHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used to show popup
     * @param  accountData : Instance of Object.
     */
    @Override
    public void showPopup(Object accountData) {
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_SHOW_POPUP_ENTRY);
        if (mContext != null && accountData instanceof PersonalAccountData) {
            PersonalAccountData personalAccountData = (PersonalAccountData) accountData;
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            dismissPopup();
            PersonalAccountUtilities.setValetModePopup(true);
            int accountStatus = personalAccountData.getAccountStatus();
            if (accountStatus == PersonalAccountConstants.VALET_ACCOUNT) {
                setValetModePopup();
            } else {
                int accountPopupSize = personalAccountData.getPopUpSize();
                int popupLayoutId = setPopupOnStartLayout(accountPopupSize, accountStatus, reqInfo);
                RemoteViews views = new RemoteViews(mContext.getPackageName(), popupLayoutId);
                views.setViewPadding(UiConstants.WELCOME_POPUP_REMOTEVIEW_ID,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_LEFT,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_TOP,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_RIGHT,
                        UiConstants.WELCOME_POPUP_REMOTEVIEW_PADDING_BOTTOM);
                String accountName = personalAccountData.getName();
                loadAccountName(views, accountName);

                if (personalAccountData.getAccountStatus() == UiConstants.LAYOUT_WITH_DEFAULT_ACCOUNT) {
                    mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SHOW_POPUP_DEFAULT_PROFILE);
                    mDefaultAccount = true;
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SHOW_POPUP_CUSTOM_PROFILE);
                    mDefaultAccount = false;
                }
                PersonalAvatarData personalAvatarData = personalAccountData.getAvatarData();
                loadAvatarIcon(views, personalAvatarData, mAccountName, accountPopupSize);
                reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                        .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN).setDisplayTime(UiConstants
                        .POPUP_DISPLAY_TIMEOUT_ON_START).setContent(views).setUserOperation(true);

                int[] buttonIds = {R.id.image_button_close, R.id.button_switch_users, R.id
                        .button_customize_profile, R.id.image_current_active_avatar, R.id
                        .text_current_active_profile_name, R.id.welcome_popup_large_default_cancel_btn_layout};
                reqInfo.setOperationEnabledParts(buttonIds);
                reqInfo.setCanceledOnTouchOutside(true);
                //Setting Click event for avatar image.
                Intent avatarIntent = setIntentAction(views, UiConstants.ACTION_POPUP_IMAGE,
                        R.id.image_current_active_avatar);
                //Setting Click event for text.
                Intent textIntent = setIntentAction(views, UiConstants.ACTION_POPUP_NAME,
                        R.id.text_current_active_profile_name);
                //Setting Click event for close button.
                Intent popupCloseIntent = setIntentAction(views, UiConstants.ACTION_POPUP_ONSTART_CLOSE,
                        R.id.image_button_close);
                //Setting Click event for switch users.
                Intent switchAccountIntent = setIntentAction(views, UiConstants.ACTION_SWITCH_ACCOUNT_BUTTON,
                        R.id.button_switch_users);
                //Setting Click event for customize profiles.
                Intent editAccountIntent = setIntentAction(views, UiConstants.ACTION_CUSTOMIZE_ACCOUNT_BUTTON,
                        R.id.button_customize_profile);

                onAccountLoadedFinish(textIntent, avatarIntent, popupCloseIntent,
                        switchAccountIntent, editAccountIntent, reqInfo);
                mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SHOW_POPUP_RECIEPTNUMBER, mPopUpReceiptNumber);
            }

        } else {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SHOW_POPUP_ACTIVITY_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_SHOW_POPUP_EXIT);
    }

    /**
     * @brief Method to set valet mode popup
     */
    private void setValetModePopup() {
        ValetDeactivationEntry.getInstance().setDeactivationEntryStatus(UiConstants.DATA_VALUE_ONE);
        int popupLayoutId = R.layout.welcome_popup_valet_mode;
        RemoteViews valetModeView = new RemoteViews(mContext.getPackageName(), popupLayoutId);
        int[] buttonIds = {R.id.button_exit_valet_mode, R.id.image_button_valet_mode_close_container};
        final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN).setDisplayTime(UiConstants
                .POPUP_DISPLAY_TIMEOUT_ON_START).setContent(valetModeView).setUserOperation(true);
        reqInfo.setOperationEnabledParts(buttonIds);
        reqInfo.setCanceledOnTouchOutside(true);
        reqInfo.setDisplayPosition(setDisplayPosition(), true);
        //Setting Click event for close button.
        Intent popupCloseIntent = setIntentAction(valetModeView, UiConstants.ACTION_POPUP_ONSTART_CLOSE,
                R.id.image_button_valet_mode_close_container);
        //Setting Click event for exit valet mode button.
        Intent exitValetModeIntent = setIntentAction(valetModeView, UiConstants.ACTION_POPUP_VALET_MODE_EXIT_CLOSE,
                R.id.button_exit_valet_mode);
        mPopUpReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                .POPUP_TYPE_WELCOME_ON_START, reqInfo, mPersonalAccountPopupOnStartListener);
        List<Intent> intentList = new ArrayList<>();
        intentList.add(popupCloseIntent);
        intentList.add(exitValetModeIntent);
        getPopupPresenterInstance().registerIntent(intentList, mPopUpReceiptNumber);
    }

    /**
     * @brief Method to set popup on start layout
     * @param popupSize : Size of welcome popup
     * @param accountStatus : Status of accountF
     * @param reqInfo : Instance of ExtPopupReqInfo
     * @return int : Id of popup layout
     */
    private int setPopupOnStartLayout(int popupSize, int accountStatus, ExtPopupReqInfo reqInfo) {
        mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SET_POPUP_START_LAYOUT);
        int popupLayoutId;
        if (popupSize == UiConstants.POPUP_SIZE_SMALL) {
            if (accountStatus == PersonalAccountConstants.DEFAULT_ACCOUNT) {
                popupLayoutId = R.layout.welcome_popup_onstart_small;
            } else {
                popupLayoutId = R.layout.welcome_popup_onstart_small_custom;
            }
            reqInfo.setDisplayPosition(setDisplayPosition(), true);

        } else {
            if (accountStatus == PersonalAccountConstants.DEFAULT_ACCOUNT) {
                mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SET_POPUP_START_LAYOUT_LARGE_DEFAULT);
                popupLayoutId = R.layout.welcome_popup_onstart_large_default;
            } else {
                mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SET_POPUP_START_LAYOUT_LARGE_CUSTOM);
                popupLayoutId = R.layout.welcome_popup_onstart_large;
            }
            Point point = new Point();
            point.x = mContext.getResources().getInteger(R.integer.welcome_popup_position_large_x_value);
            point.y = mContext.getResources().getInteger(R.integer.welcome_popup_position_large_y_value);
        }
        return popupLayoutId;
    }

    /**
     * @brief Method to load account name
     * @param views : Instance of RemoteViews
     * @param accountName : Name of account
     */
    private void loadAccountName(RemoteViews views, String accountName) {
        if (accountName != null) {
            if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
            } else if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_LOAD_ACC_NAME_CUSTOM_ACC);

            }
            String content = mContext.getString(hmi.common.resources.R.string.pa_title_welcome_popup);
            String profileName = PersonalAccountUtilities.unicodeWrap(accountName);
            mAccountName = profileName;
            String welcomeText = String.format(content, profileName);
            views.setTextViewText(R.id.text_current_active_profile_name, welcomeText);
            String setTextBottom = mContext.getString(hmi.common.resources.R.string.pa_title_welcome_popup_bottom);
            views.setTextViewText(R.id.text_greetings, setTextBottom);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_LOAD_ACC_NAME_NULL);
        }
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
        intent.setClass(mContext, WelcomePopupOnStartHandlingReceiver.class);
        intent.setAction(intentAction);
        final PendingIntent popupPendingIntent = PendingIntent.getBroadcast(mContext,
                UiConstants.POPUP_REQUEST_CODE, intent, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(buttonId, popupPendingIntent);
        return intent;
    }

    /**
     * @brief Method for set display position of popup
     * @return Point : Points to set display positions will be returned.
     */
    public Point setDisplayPosition() {
        int x = UiConstants.X_POSITION;
        int y = UiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SET_DISPLAY_POSITION_OTHER_SCREENS);
            x = mContext.getResources().getInteger(R.integer.popup_x_pos);
            y = mContext.getResources().getInteger(R.integer.popup_y_pos);

        } else {
            mLogUtility.info(LogUtilityConstants.PA_POPUP_ONSTART_SET_DISPLAY_POSITION_SCREEN_RESOLUTION_NULL);
        }
        return new Point(x, y);
    }



    /**
     * @brief Method to handle all intents from welcome popup method.
     * @param textIntent : Instance of text switch intent.
     * @param avatarIntent : Instance of avatar switch intent.
     * @param closeIntent : Instance of popup close intent.
     * @param switchIntent : Instance of account switch intent.
     * @param editIntent : Instance of edit account intent.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     */
    private void onAccountLoadedFinish(Intent textIntent, Intent avatarIntent, final Intent
            closeIntent, final Intent switchIntent, final Intent editIntent, final
                                       ExtPopupReqInfo reqInfo) {
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_ON_ACCOUNT_LOADED_FINISH);
        try {
            sManualClose = false;
            mPopUpReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                    .POPUP_TYPE_WELCOME_ON_START, reqInfo, mPersonalAccountPopupOnStartListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            intentList.add(switchIntent);
            intentList.add(editIntent);
            intentList.add(textIntent);
            intentList.add(avatarIntent);
            getPopupPresenterInstance().registerIntent(intentList, mPopUpReceiptNumber);
        } catch (IllegalArgumentException exception) {
            mLogUtility.warn(LogUtilityConstants.PA_START_POPUP_ON_ACCOUNT_LOADED_FINISH_ILLEGALARGUMENTEXCEPTION);
        }
    }

    /**
     * @brief Method to load avatar icon in popup
     * @param views : Instance of RemoteViews
     * @param personalAvatarData : Instance of personal avatar data
     * @param accountName : Current active name
     */
    private void loadAvatarIcon(RemoteViews views, PersonalAvatarData personalAvatarData,
                                String accountName, int popupSize) {
        if (personalAvatarData != null) {
            int accountType = personalAvatarData.getAvatarType();
            int defSize = UiConstants.BITMAP_DEFAULT_SIZE;
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LOAD_AVATAR_ACCOUNT_TYPE, accountType);
            switch (accountType) {
                case UiConstants.AVATAR_TYPE_IMAGE:
                    String image = personalAvatarData.getFirstResourceId();
                    if (popupSize == UiConstants.POPUP_SIZE_LARGE) {
                        image = image + UiConstants.TAG_LARGE;
                    }
                    Drawable drawable = PersonalAccountUtilities.getDrawableResource(mContext, image);
                    Bitmap avatarBitmap = PersonalAccountUtilities.getAvatarBitmap(drawable);
                    views.setImageViewBitmap(R.id.image_current_active_avatar, avatarBitmap);

                    break;

                case UiConstants.AVATAR_TYPE_COLOR:
                    if (accountName != null && accountName.length() > UiConstants.ACCOUNT_NAME_BEGIN_INDEX) {
                        String text = PersonalAccountUtilities.unicodeWrap(accountName)
                                .substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                                        UiConstants.ACCOUNT_NAME_FIRST_INDEX);
                        String textColor = personalAvatarData.getFirstResourceId();
                        String textBackgroundColor = personalAvatarData.getSecondResourceId();
                        Bitmap bitmapAvatar = PersonalAccountUtilities
                                .getColorBasedBitmap(text, textColor, textBackgroundColor);
                        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LOAD_AVATAR_IS_AVATAR_SHAPE,
                                mIsAvatarSquare);
                        if (!mIsAvatarSquare) {
                            Drawable roundedImageDrawable = PersonalAccountUtilities.createRoundedBitmapDrawable(
                                    mContext.getResources(), bitmapAvatar);
                            bitmapAvatar.recycle();
                            bitmapAvatar = PersonalAccountUtilities.createBitmapFromDrawable(
                                    roundedImageDrawable, defSize, defSize);
                        }
                        views.setImageViewBitmap(R.id.image_current_active_avatar, bitmapAvatar);

                    } else {
                        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LOAD_AVATAR_ICON_INVALID_LENGTH_ACC_NME);
                    }
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LOAD_AVATAR_ICON_INVALID_AVATAR_TYPE);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LOAD_AVATAR_ICON_NULL_AVATAR_DATA);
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
     * @brief Method used to register mWelcomePopupOnStartHandlingReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_ONSTART_CLOSE);
        intentFilter.addAction(UiConstants.ACTION_POPUP_NAME);
        intentFilter.addAction(UiConstants.ACTION_POPUP_IMAGE);
        intentFilter.addAction(UiConstants.ACTION_CUSTOMIZE_ACCOUNT_BUTTON);
        intentFilter.addAction(UiConstants.ACTION_SWITCH_ACCOUNT_BUTTON);
        if (mContext != null) {
            mContext.registerReceiver(mWelcomePopupOnStartHandlingReceiver, intentFilter);
        }
    }

    /**
     * @brief WelcomePopupOnStartHandlingReceiver is used to handle button events.
     */
    public static class WelcomePopupOnStartHandlingReceiver extends BroadcastReceiver {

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
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_ON_RECEIVE);
            if (intent.getAction() != null) {
                mLogUtility.info(LogUtilityConstants.PA_START_POPUP_ON_RECEIVE_INTENT_ACTION, intent.getAction());
                switch (intent.getAction()) {
                    case UiConstants.ACTION_POPUP_ONSTART_CLOSE:
                        sManualClose = true;
                        PersonalAccountPopupPresenter.getInstance(context).dismissAllPopup();
                        break;

                    case UiConstants.ACTION_SWITCH_ACCOUNT_BUTTON:
                        sManualClose = false;
                        PersonalAccountUtilities.setNewProfileSetupValue(UiConstants.FINISH_PROFILE_SETUP);
                        Intent intent2 = new Intent();
                        intent2.setClass(context, PersonalAccountActivity.class);
                        intent2.putExtra(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, UiConstants
                                .ALL_PROFILE_TAB_INDEX);
                        intent2.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                        context.startActivity(intent2);
                        PersonalAccountPopupPresenter.getInstance(context).dismissAllPopup();
                        break;

                    case UiConstants.ACTION_POPUP_IMAGE:
                    case UiConstants.ACTION_POPUP_NAME:
                        sManualClose = false;
                        Intent intent4 = new Intent();
                        intent4.setClass(context, PersonalAccountActivity.class);
                        intent4.putExtra(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, UiConstants
                                .LAST_ACTIVE_PROFILE_SCREEN);
                        intent4.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent4);
                        PersonalAccountPopupPresenter.getInstance(context).dismissAllPopup();
                        break;

                    case UiConstants.ACTION_CUSTOMIZE_ACCOUNT_BUTTON:
                        sManualClose = false;
                        PersonalAccountUtilities.setNewProfileSetupValue(UiConstants.PROFILE_SETUP_START_EDIT_USERNAME);
                        Intent intent3 = new Intent();
                        intent3.setClass(context, PersonalAccountActivity.class);
                        intent3.putExtra(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, UiConstants
                                .LAST_ACTIVE_PROFILE_SCREEN_FROM_PREFERENCE);
                        intent3.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                        context.startActivity(intent3);
                        PersonalAccountPopupPresenter.getInstance(context).dismissAllPopup();

                        break;

                    case UiConstants.ACTION_POPUP_VALET_MODE_EXIT_CLOSE:
                        sManualClose = false;
                        Intent intent6 = new Intent();
                        intent6.setClass(context, PersonalAccountActivity.class);
                        intent6.putExtra(UiConstants.PERSONAL_ACCOUNT_HMI_TAB_POSITION, UiConstants
                                .VALET_MODE);
                        intent6.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                        context.startActivity(intent6);
                        PersonalAccountPopupPresenter.getInstance(context)
                                .dismissWithType(UiConstants.POPUP_TYPE_WELCOME_ON_START);
                        break;

                    default:
                        sManualClose = false;
                        mLogUtility.info(LogUtilityConstants.PA_START_POPUP_ONRECIEVE_INVALID);
                        break;
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_START_POPUP_ONRECIEVE_NULL_INTENT_ACTION);

            }
        }
    }

    /**
     * @brief PersonalAccountWelcomePopupOnStartListener is used to handle ExtPopupNotificationListener.
     */
    private class PersonalAccountWelcomePopupOnStartListener implements ExtPopupNotificationListener {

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
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW);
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
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED);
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
            mLogUtility.info(LogUtilityConstants
                    .PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS, displayStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus == PopupConstants
                    .DISPLAY_STATUS_REMAIN) {
                mLogUtility.info(LogUtilityConstants
                        .PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS_UPDATED, receiptNumber);
                PersonalAccountPopupPresenter.getInstance(mContext).updateReceiptNumber(UiConstants
                        .POPUP_TYPE_WELCOME_ON_START, receiptNumber);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS_INVALID);
            }
            if (sManualClose && extInfo == PopupConstants.DISPOSE_CANCELED) {
                mLogUtility.info(LogUtilityConstants
                        .PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DEFAULT_ACCOUNT, mDefaultAccount);
                if (mDefaultAccount) {
                    PersonalAccountWelcomePopupCancel welcomePopupCancel =
                            new PersonalAccountWelcomePopupCancel(mContext);
                    welcomePopupCancel.showPopup(null);
                } else {
                    mLogUtility.info(LogUtilityConstants
                            .PA_START_POPUP_LISTENER_ON_STATE_CHANGED_REMIND_ME_LATER);
                }
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_START_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                mContext.unregisterReceiver(mWelcomePopupOnStartHandlingReceiver);
            }
        }
    }
}