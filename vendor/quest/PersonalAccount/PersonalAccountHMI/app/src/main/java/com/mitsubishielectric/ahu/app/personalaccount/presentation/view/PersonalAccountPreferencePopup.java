
/**
 * @file        PersonalAccountPreferencePopup.java
 * @brief       PersonalAccountPreferencePopup used to display preference popup.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Ashil MK
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountPreferencePopupHandlingReceiver;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBasePopupHandler;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief PersonalAccountPreferencePopup used to display preference popup.
 */
public class PersonalAccountPreferencePopup extends PersonalAccountBasePopupHandler implements
        IPreferencePopupListener {

    /**
     * Integer variable to denote welcome popup receipt number.
     */
    private int mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * boolean variable to store the close button click status
     */
    private boolean mCloseButtonClickStatus;

    /**
     * Instance of Context.
     */
    private Context mContext;


    /**
     * Instance of PersonalAccountPreferencePopupHandlingReceiver.
     */
    private PersonalAccountPreferencePopupHandlingReceiver mPersonalAccountPreferencePopupHandlingReceiver;

    /**
     * Instance of PersonalAccountPreferencePopupHandlingReceiver.
     */
    private PersonalAccountData mNewPersonalAccountData;

    /**
     * Instance of PersonalAccountPreferencePopupHandlingReceiver.
     */
    private ProfileCreationCompleteListener mProfileCreationCompleteListener;

    /**
     * Instance of PersonalAccountWelcomePopupListener.
     */
    private PersonalAccountPreferenceListener mPopupListener = new PersonalAccountPreferenceListener();

    /**
     * Instance of PersonalAccountServiceInterfaceManager.
     */
    private final PersonalAccountServiceInterfaceManager mProfileServiceManager =
            PersonalAccountServiceInterfaceManager.getInstance();

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @param context : Instance of Context.
     * @brief Constructor for PersonalAccountPreferencePopup.
     */
    public PersonalAccountPreferencePopup(Context context) {
        super(context);
        mContext = context;
        mPersonalAccountPreferencePopupHandlingReceiver = new PersonalAccountPreferencePopupHandlingReceiver();
        mPersonalAccountPreferencePopupHandlingReceiver.setListener(PersonalAccountPreferencePopup.this);
        registerReceiver();
        LocalProperties.getInstance().setSetupCancelled(false);
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        intentFilter.addAction(UiConstants.ACTION_RESTORE_DEFAULT);
        intentFilter.addAction(UiConstants.ACTION_KEEP_CURRENT);
        if (mContext != null) {
            mContext.registerReceiver(mPersonalAccountPreferencePopupHandlingReceiver, intentFilter);
        }
    }

    /**
     * @brief Method to show popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        mCloseButtonClickStatus = false;
        if (mContext != null && data instanceof PersonalAccountData) {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POPUP_SHOW_POPUP);
            mNewPersonalAccountData = (PersonalAccountData) data;
            RemoteViews preferenceRemoteView = new RemoteViews(
                    mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
            preferenceRemoteView.setTextViewText(R.id.text_view_message1,
                    mContext.getString(hmi.common.resources.R.string.pa_title_save_preference_confirmation_subtitle));
            preferenceRemoteView.setTextViewText(R.id.button_one,
                    mContext.getString(hmi.common.resources.R.string.pa_action_yes_keep_changes));
            preferenceRemoteView.setTextViewText(R.id.button_two,
                    mContext.getString(hmi.common.resources.R.string.pa_action_no_restore_defaults));
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

            final Intent closeIntent = setIntentAction(preferenceRemoteView,
                    UiConstants.ACTION_POPUP_CLOSE, R.id.image_view_icon_close);

            final Intent restoreDefaultIntent = setIntentAction(preferenceRemoteView,
                    UiConstants.ACTION_RESTORE_DEFAULT, R.id.button_two);

            final Intent keepCurrentIntent = setIntentAction(preferenceRemoteView,
                    UiConstants.ACTION_KEEP_CURRENT, R.id.button_one);

            int[] buttonId = {R.id.image_view_icon_close, R.id.button_one, R.id.button_two};

            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setContent(preferenceRemoteView)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonId)
                    .setDisplayTime(UiConstants.DEFAULT_SHOWING_STATUS)
                    .setCanceledOnTouchOutside(true);
            try {
                mPopUpReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                        .POPUP_TYPE_PREFERENCE_POPUP, reqInfo, mPopupListener);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                intentList.add(restoreDefaultIntent);
                intentList.add(keepCurrentIntent);
                PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList,
                        mPopUpReceiptNumber);
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(LogUtilityConstants.PA_PREFERENCE_POPUP_SHOW_POPUP_ACTIVITY_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POPUP_SHOW_POPUP_ACTIVITY_NULL);

        }
    }

    /**
     * @param views        : Instance of RemoteView
     * @param intentAction : Intent action
     * @param buttonId     : id of clicked button
     * @return Intent : Intent of corresponding button click
     * @brief Method to set intent action for
     */
    private Intent setIntentAction(RemoteViews views, String intentAction, int buttonId) {
        final Intent intent = PopupManager.getInstance().createIntent();
        intent.setClass(mContext, PersonalAccountPreferencePopupHandlingReceiver.class);
        intent.setAction(intentAction);
        final PendingIntent popupPendingIntent = PendingIntent.getBroadcast(mContext,
                UiConstants.POPUP_REQUEST_CODE, intent, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(buttonId, popupPendingIntent);
        return intent;
    }

    /**
     * @brief Method to dismiss Popup
     */
    @Override
    public void dismissPopup() {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_DISMISS_POP_UP_RECE,
                mPopUpReceiptNumber);
        if (mPopUpReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER
                && getPopupPresenterInstance() != null) {
            getPopupPresenterInstance().dismissPopup(mPopUpReceiptNumber);
        }
        mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }

    /**
     * @brief Method to set ProfileCreationCompleteListener.
     */
    public void setOnProfileCreationCompleteListener(ProfileCreationCompleteListener profileCreationCompleteListener) {
        this.mProfileCreationCompleteListener = profileCreationCompleteListener;
    }

    /**
     * @brief Method used to unregister mPopupHandlingReceiver.
     */
    private void unRegisterReceiver() {
        if (mContext != null) {
            mContext.unregisterReceiver(mPersonalAccountPreferencePopupHandlingReceiver);
        }
    }

    /**
     * @brief Method to save or create profile with preference status.
     * @param preference : Status of preference
     * @param isPopUpClosedByButtonClick closeButton status
     */
    @Override
    public void saveProfilePreference(int preference, boolean isPopUpClosedByButtonClick) {
        mCloseButtonClickStatus = isPopUpClosedByButtonClick;
        mProfileServiceManager.setRestrictionStatus(true);
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_SAVE_PROFILE_CLOSE_BUTTON_STATUS,
                mCloseButtonClickStatus);
        int profileCreationStatus = mProfileServiceManager
                .addKeepCurrentRestoreDefaultDetails(mNewPersonalAccountData.getId(), preference);
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_PROFILE_CREATION_STATUS,
                profileCreationStatus);
        if (profileCreationStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
            if (mProfileCreationCompleteListener != null) {
                mProfileCreationCompleteListener.onProfileCreationCompleted();
                mProfileCreationCompleteListener = null;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_PROFILE_SAVE_PROFILE_PREFERENCE_CREATION_FAILED);
        }
    }

    /**
     * @brief PersonalAccountPreferenceListener is used to handle ExtPopupNotificationListener.
     */
    private class PersonalAccountPreferenceListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            String onStatechangedinfo = "DisplayStatus" + displayStatus + "extInfo"
                    + extInfo + "ReceiptNumber" + receiptNumber;
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_INFO,
                    onStatechangedinfo);
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_CLOSE_BUTTON,
                    mCloseButtonClickStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                if (extInfo == PopupConstants.DISPOSE_TOUCH_OUTSIDE) {
                    mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_TOUCH_OUTSIDE);
                    saveProfilePreference(UiConstants.ACCOUNT_KEEP_CURRENT_PREFERENCE, false);
                } else {
                    if (extInfo == PopupConstants.DISPOSE_CANCELED) {
                        if (!mCloseButtonClickStatus) {

                            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_BUTTON_FALSE);
                            saveProfilePreference(UiConstants.ACCOUNT_KEEP_CURRENT_PREFERENCE, false);
                        }
                    }
                }
                unRegisterReceiver();
            }
        }
    }

    /**
     * interface for ProfileCreationCompleteListener
     */
    interface ProfileCreationCompleteListener {
        void onProfileCreationCompleted();
    }
}


