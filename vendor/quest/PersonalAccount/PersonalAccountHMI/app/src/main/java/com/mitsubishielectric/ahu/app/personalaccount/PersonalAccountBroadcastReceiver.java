/**
 * @file        PersonalAccountBroadcastReceiver.java
 * @brief       PersonalAccountBroadcastReceiver is used to handle action from service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount;

import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.HardKeyMemorySeatChangePopup.setHardKeySelectedMemorySeat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;

import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.HardKeyMemorySeatChangePopup;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountHardKeyPopupStarter;

import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountPassengerMemorySeatPopup;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountPopupOnStart;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountPopupTutorialOnStart;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief PersonalAccountBroadcastReceiver is used to handle action from service.
 */
public class PersonalAccountBroadcastReceiver extends BroadcastReceiver {

    /**
     * Instance of log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Method used to handle receiving events from service.
     * @param context : Instance of Context.
     * @param intent : Instance of Intent.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        mLogUtility.info(LogUtilityConstants.PA_BROADCAST_ON_RECEIVER);
        if (intent.getAction() != null) {
            String intentAction = intent.getAction();
            if (UiConstants.ACTION_CLEAR_POPUP.equals(intentAction)) {
                mLogUtility.info(LogUtilityConstants.PA_BROADCAST_ON_RECEIVE_CLEAR_POPUP);
                //Modified as part of CACAQ-10684. Instead of dismissing all popups,
                //only Welcome and Loading popups are cancelled on driver distraction.
                PersonalAccountPopupPresenter.getInstance(context.getApplicationContext())
                        .dismissWithType(UiConstants.POPUP_TYPE_WELCOME);
                PersonalAccountPopupPresenter.getInstance(context.getApplicationContext())
                        .dismissWithType(UiConstants.POPUP_TYPE_LOADING);
                PersonalAccountPopupPresenter.getInstance(context.getApplicationContext())
                        .dismissWithType(UiConstants.POPUP_TYPE_WELCOME_ON_START);
                PersonalAccountPopupPresenter.getInstance(context.getApplicationContext())
                        .dismissWithType(UiConstants.POPUP_TYPE_PREFERENCE_POPUP);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_BROADCAST_ON_RECEIVE_SERVICE_BIND_REQUEST_STARTED);
                PersonalAccountServiceInterfaceManager.getInstance()
                        .serviceBindRequest(context.getApplicationContext(), false);
                PersonalAccountData personalAccountData = intent.getParcelableExtra(
                        UiConstants.PERSONAL_ACCOUNT_DATA_KEY);
                if (personalAccountData != null) {
                    switch (intentAction) {
                        case UiConstants.ACTION_WELCOME_POPUP:
                            boolean isSquare = intent.getExtras()
                                    .getBoolean(UiConstants.AVATAR_SHAPE_KEY);
                            showWelcomePopup(context, personalAccountData, isSquare);
                            break;
                        case UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP:
                            showHardKeyMemorySeatChangePopup(context, personalAccountData, intent);
                            break;
                        case UiConstants.ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP:
                            showHardKeyMemorySeatRecallPopup(context, personalAccountData, intent);
                            break;
                        default:
                            mLogUtility.info(LogUtilityConstants.PA_BROADCAST_ON_RECEIVE_SERVICE_BIND_REQUEST_STARTED);
                            break;
                    }
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_BROADCAST_ON_RECEIVE_PA_DATA_NULL);
                }
                if (intentAction.equalsIgnoreCase(UiConstants.ACTION_PASSENGER_MEMORY_SEAT_POPUP)) {
                    showPassengerMemorySeatPopup(context, intent);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_BROADCAST_ON_RECEIVE_INTENT_ACTION);
                }
            }
        }
    }

    /**
     * Method to show welcome pop up
     *  @param context             The current context
     * @param personalAccountData Current user data
     * @param isSquare avatar shape
     */
    private void showWelcomePopup(final Context context, PersonalAccountData personalAccountData, boolean isSquare) {
        String logs = "PS:" + personalAccountData.getPopUpSize() + " AS:"
                + personalAccountData.getAccountStatus() + " TS:" + personalAccountData.getTutorialStatus();
        mLogUtility.info(LogUtilityConstants.PA_BROADCAST_SHOW_WELCOME_POPUP_STATUS, logs);
        if (personalAccountData.getPopUpSize() != UiConstants.POPUP_SIZE_OFF
                && !PersonalAccountUtilities.isPopupLoadingFlag()) {
            mLogUtility.info(LogUtilityConstants.PA_BROADCAST_TUTORIAL_STATUS,
                    personalAccountData.getTutorialStatus());
            int accountPopupSize = personalAccountData.getPopUpSize();
            int accountStatus = personalAccountData.getAccountStatus();

            if (personalAccountData.getTutorialStatus() == PersonalAccountConstants.TUTORIAL_NOT_COMPLETED) {
                mLogUtility.info(LogUtilityConstants.PA_BROADCAST_SHOW_WELCOME_POPUP_TUTORIAL_NOT_COMPLETED);
                PersonalAccountPopupTutorialOnStart personalAccountPopupTutorialOnStart = new
                        PersonalAccountPopupTutorialOnStart(context.getApplicationContext(), isSquare);
                personalAccountPopupTutorialOnStart.showPopup(personalAccountData);
            } else if (accountPopupSize == UiConstants.POPUP_SIZE_LARGE
                    && accountStatus != PersonalAccountConstants.DEFAULT_ACCOUNT
                    && accountStatus != PersonalAccountConstants.VALET_ACCOUNT) {
                new Handler().postDelayed(() -> customLargeWelcomePopup(context, personalAccountData),
                        UiConstants.CUSTOM_LARGE_WELCOME_POP_UP_DELAY_MILLIS);
            } else {
                PersonalAccountPopupOnStart personalAccountPopupOnStart = new
                        PersonalAccountPopupOnStart(context.getApplicationContext(), isSquare);
                personalAccountPopupOnStart.showPopup(personalAccountData);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_BROADCAST_SHOW_WELCOME_POPUP_TURNEDOFF);
        }
    }

    /**
     * @brief Method start activity for custom large welcome popup
     * @param context instance of Context
     * @param personalAccountData instance PersonalAccountData
     */
    private void customLargeWelcomePopup(final Context context, PersonalAccountData personalAccountData) {
        boolean serviceConnection = PersonalAccountServiceInterfaceManager.getInstance()
                .isServiceConnected();
        PersonalAccountData personalData = PersonalAccountServiceInterfaceManager.getInstance().getActiveAccount();
        int accountId = personalData.getId();
        mLogUtility.info(LogUtilityConstants.PA_BROADCAST_CUSTOM_LARGE_WELCOME_POP_UP, serviceConnection);
        if (serviceConnection && (accountId > UiConstants.DATA_VALUE_ZERO)) {
            Intent intentPersonalAccountActivity = new Intent();
            intentPersonalAccountActivity.setClass(context, PersonalAccountActivity.class);
            intentPersonalAccountActivity.putExtra(UiConstants.PERSONAL_ACCOUNT_HMI_WELCOME_SCREEN, UiConstants
                    .WELCOME_CUSTOM_LARGE);
            intentPersonalAccountActivity.putExtra(UiConstants.PERSONAL_ACCOUNT_CURRENT_ACTIVE_USER,
                    personalAccountData);
            intentPersonalAccountActivity.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intentPersonalAccountActivity.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
            context.startActivity(intentPersonalAccountActivity);
        } else {
            new Handler().postDelayed(() -> customLargeWelcomePopup(context,
                    personalAccountData), UiConstants.SERVICE_CONNECTION_DELAY_MILLIS);
        }
    }

    /**
     * Method to show hard key memory seat change pop up
     *
     * @param context             The current context
     * @param personalAccountData Current user data
     * @param intent              The Intent
     */
    private void showHardKeyMemorySeatChangePopup(
            Context context, PersonalAccountData personalAccountData, Intent intent) {
        int selectedMemorySeatThroughHardKey = intent.getIntExtra(
                UiConstants.KEY_SELECTED_MEMORY_SEAT, UiConstants.DATA_VALUE_ONE);
        HardKeyMemorySeatChangePopup hardKeyMemorySeatChangePopup = new
                HardKeyMemorySeatChangePopup(context.getApplicationContext());
        setHardKeySelectedMemorySeat(selectedMemorySeatThroughHardKey);
        hardKeyMemorySeatChangePopup.showPopup(personalAccountData);
    }

    /**
     * Method to show hard key memory seat recall pop up
     *
     * @param context             The current context
     * @param personalAccountData Current user data
     * @param intent              The Intent
     */
    private void showHardKeyMemorySeatRecallPopup(
            Context context, PersonalAccountData personalAccountData, Intent intent) {
        int selectedMemorySeatThroughHardKey = intent.getIntExtra(
                UiConstants.KEY_SELECTED_MEMORY_SEAT, UiConstants.DATA_VALUE_ONE);
        PersonalAccountHardKeyPopupStarter popupStarter
                = new PersonalAccountHardKeyPopupStarter();
        if (selectedMemorySeatThroughHardKey == UiConstants.INVALID_DATA_VALUE) {
            popupStarter.showPersonalAccountWelcomePopup(
                    context.getApplicationContext(), personalAccountData);
        } else {
            popupStarter.showPersonalAccountLoadingPopup(
                    context.getApplicationContext(), personalAccountData);
        }
    }

    /**
     * @brief Method to show passenger memory seat popup
     * @param context : Instance of Context.
     * @param intent : Instance of Intent.
     */
    private void showPassengerMemorySeatPopup(Context context, Intent intent) {
        String passengerMemorySeatPopupText = intent.getStringExtra(UiConstants
                .PERSONAL_ACCOUNT_DATA_KEY);
        PersonalAccountPassengerMemorySeatPopup personalAccountPassengerMemorySeatPopup =
                new PersonalAccountPassengerMemorySeatPopup(context);
        personalAccountPassengerMemorySeatPopup.showPopup(passengerMemorySeatPopupText);
    }
}


