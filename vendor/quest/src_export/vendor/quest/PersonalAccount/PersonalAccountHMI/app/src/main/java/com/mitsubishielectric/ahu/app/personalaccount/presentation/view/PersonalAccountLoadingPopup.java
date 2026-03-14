
/**
 * @file        PersonalAccountLoadingPopup.java
 * @brief       PersonalAccountLoadingPopup used to display loading popup..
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



/**
 * @brief PersonalAccountLoadingPopup used to display loading popup..
 */
public class PersonalAccountLoadingPopup extends PersonalAccountBasePopupHandler {

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mLoadingPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of PersonalAccountWelcomePopupListener.
     */
    private PersonalAccountPopupListener mPersonalAccountPopupListener = new
            PersonalAccountPopupListener();

    /**
     * Instance of WelcomePopupHandlingReceiver.
     */
    private LoadingPopupHandlingReceiver mLoadingPopupHandlingReceiver;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the boolean
     */
    private boolean mHardKeyLoadingPopStatus;

    /**
     * @brief Constructor for PersonalAccountLoadingPopup.
     * @param context : Instance of Context.
     */
    public PersonalAccountLoadingPopup(Context context) {
        super(context);
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_CONSTRUCTOR);
        mScreenResolution = ScreenResolution.getInstance(context);
        mContext = context;
        mLoadingPopupHandlingReceiver = new LoadingPopupHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mLoadingPopupHandlingReceiver, intentFilter);
            BroadCastReceiverUtility.getInstance().addReceivers(mLoadingPopupHandlingReceiver);
        }
    }

    /**
     * @brief Method used to loading popup.
     * @param data : Instance of personalAccountData.
     */
    @Override
    public void showPopup(Object data) {
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_SHOW_POPUP_ENTRY);
        if (mContext != null && data instanceof PersonalAccountData) {
            PersonalAccountData personalAccountData = (PersonalAccountData) data;
            dismissPopup();
            mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_SHOW_POPUP_ENTRY, personalAccountData.getPopUpSize());
            String accountName = PersonalAccountUtilities.unicodeWrap(getAccountName(personalAccountData.getName()));
            RemoteViews loadingRemoteView = new RemoteViews(
                    mContext.getPackageName(), R.layout.popup_small_profile_loading);
            String content = mContext.getString(hmi.common.resources.R.string.pa_title_loading_popup);
            String loadingText = String.format(content, accountName);

            loadingRemoteView.setTextViewText(R.id.text_loading_profile_name, loadingText);

            //Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, LoadingPopupHandlingReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            loadingRemoteView.setOnClickPendingIntent(R.id.image_button_close_container, avatarPendingIntent);
            PersonalAvatarData personalAvatarData = personalAccountData.getAvatarData();
            loadAvatarIcon(loadingRemoteView, personalAvatarData, accountName);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.image_button_close_container};

            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(UiConstants.POPUP_DISPLAY_TIMEOUT)
                    .setContent(loadingRemoteView)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            reqInfo.setCanceledOnTouchOutside(true);

            try {
                if (personalAccountData.getPopUpSize() != UiConstants.POPUP_SIZE_OFF) {
                    mLoadingPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                            .POPUP_TYPE_LOADING, reqInfo, mPersonalAccountPopupListener);
                    mLogUtility.info(LogUtilityConstants
                            .PA_LOADING_POPUP_SHOW_POPUP_LOADING_POPUP_RECP_NMBR, mLoadingPopupReceiptNumber);
                    List<Intent> intentList = new ArrayList<>();
                    intentList.add(closeIntent);
                    PersonalAccountPopupPresenter.getInstance(mContext)
                            .registerIntent(intentList, mLoadingPopupReceiptNumber);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_SHOW_POPUP_WELCME_POPUP_TURNED_OFF);
                }
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(LogUtilityConstants.PA_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SHOW_POPUP_ACTIVITY_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_SHOW_POPUP_EXIT);
    }

    /**
     * Method to get account name.
     *
     * @param accountName Current account name
     * @return display name.
     */
    private String getAccountName(String accountName) {
        if (accountName != null) {
            if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
            } else if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_GET_ACC_NME_NOT_A_DEFAULT_PROFILE);
            }
        }
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_GET_ACC_NME, accountName);
        return accountName;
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
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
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
                Point p = new Point();
                x = p.x;
                y = p.y;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_SET_DISPLAY_POS_NULL_SCREEN_RESOLUTION);
        }
        return new Point(x, y);
    }

    /**
     * @param views              : Instance of RemoteViews
     * @param personalAvatarData : Instance of personal avatar data
     * @param accountName        : Current active name
     * @brief Method to load avatar icon in popup
     */
    private void loadAvatarIcon(RemoteViews views, PersonalAvatarData personalAvatarData,
                                String accountName) {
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
                        mLogUtility.info(LogUtilityConstants.PA_LOADNG_POPUP_LOAD_AVATAR_ISSQUARE, isAvatarSquare);
                        if (!isAvatarSquare) {
                            Drawable roundedImageDrawable = PersonalAccountUtilities.createRoundedBitmapDrawable(
                                    mContext.getResources(), bitmapAvatar);
                            bitmapAvatar.recycle();
                            bitmapAvatar = PersonalAccountUtilities.createBitmapFromDrawable(
                                    roundedImageDrawable, defSize, defSize);
                        }
                        views.setImageViewBitmap(R.id.image_current_active_avatar, bitmapAvatar);

                    } else {
                        mLogUtility.info(LogUtilityConstants.PA_LOAD_AVATAR_ICON_INVALID_LENGTH_ACC_NME);
                    }
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_LOAD_AVATAR_ICON_INVALID_ACC_TYPE);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_LOAD_AVATAR_ICON_NULL_AVATAR_DATA);
        }
    }


    /**
     * Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_DISMISS_POPUP);
        if (mLoadingPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER) {
            getPopupPresenterInstance().dismissPopup(mLoadingPopupReceiptNumber);
        }
        if (mContext != null) {
            BroadCastReceiverUtility.getInstance()
                    .unregisterReceiver(mLoadingPopupHandlingReceiver, mContext);
        }
        mLoadingPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_DISMISS_POPUP_RECEIPT_NUMBER, mLoadingPopupReceiptNumber);
    }

    /**
     * Method to Set ILoadingPopDismissListener
     */
    public void setDismissListener() {
        mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_SET_DISMISS_LISTNER_ADDED);
    }

    /**
     * @param hardKeyLoadingPopStatus  : hardKeyLoadingPopStatus
     *                                   for showing hardKey press related popups
     */
    void setHardKeyLoadingPopup(boolean hardKeyLoadingPopStatus) {
        mHardKeyLoadingPopStatus = hardKeyLoadingPopStatus;
    }

    /**
     * @brief LoadingPopupHandlingReceiver is used to handle button events.
     */
    public static class LoadingPopupHandlingReceiver extends BroadcastReceiver {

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
            mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_ON_RECEIVE_INTENT_ACTION, intent.getAction());
            if (intent.getAction().equals(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context.getApplicationContext())
                        .dismissPopup(receiptNumber);
            }
        }
    }

    /**
     * @brief PersonalAccountWelcomePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountPopupListener implements ExtPopupNotificationListener {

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
            mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW);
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
            mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED);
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
                    .PA_LOADING_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS, displayStatus);
            mLogUtility.info(LogUtilityConstants
                    .PA_LOADING_POPUP_LISTENER_ON_STATE_CHANGED_EXTINFO, extInfo);
            mLogUtility.info(LogUtilityConstants
                    .PA_LOADING_POPUP_LISTENER_ON_STATE_CHANGED_RECP_NMBR, receiptNumber);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                    || extInfo == PopupConstants.REMOVAL_TYPE_DISPOSE) {
                unRegisterReceiver();
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_STATE_CHANGED_POPUP_NOT_DISPOSED);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_LOADING_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                BroadCastReceiverUtility.getInstance()
                        .unregisterReceiver(mLoadingPopupHandlingReceiver, mContext);
            }
        }
    }
}


