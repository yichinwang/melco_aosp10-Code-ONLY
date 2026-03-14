/**
 * @file        PersonalAccountPreferencePopupHandlingReceiver.java
 * @brief       PersonalAccountBroadcastReceiver is used to handle button events from Preference Popup.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Ashil
 */

package com.mitsubishielectric.ahu.app.personalaccount;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPreferencePopupListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountPreferencePopupHandlingReceiver is used to handle button events.
 */
public class PersonalAccountPreferencePopupHandlingReceiver extends BroadcastReceiver {

    /**
     * Instance of IPreferencePopupListener.
     */
    private  static IPreferencePopupListener sPreferencePopupListener;

    /**
     * Instance of log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountPreferencePopupHandlingReceiver.
     */
    public PersonalAccountPreferencePopupHandlingReceiver() {
    }

    /**
     * @brief Method to set IPreferencePopupListener.
     */
    public void setListener(IPreferencePopupListener listener) {
        sPreferencePopupListener = listener;
    }

    /**
     * @param context : Instance of Context.
     * @param intent  : Instance of Intent.
     * @brief Method used to handle receiving events.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_BROADCAST_ON_RECEIVER);
        if (intent.getAction() != null) {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_BROADCAST_ON_RECEIVER_GET_ACTION, intent.getAction());
            switch (intent.getAction()) {
                case UiConstants.ACTION_POPUP_CLOSE:
                    if (sPreferencePopupListener != null) {
                        mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_POPUP_CLOSE);
                        sPreferencePopupListener.saveProfilePreference(UiConstants
                                .ACCOUNT_KEEP_CURRENT_PREFERENCE, UiConstants.OPERATION_SUCCESS);
                    }
                    break;

                case UiConstants.ACTION_RESTORE_DEFAULT:
                    if (sPreferencePopupListener != null) {
                        mLogUtility.info(LogUtilityConstants
                                .PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_RESTORE_DEFAULT);
                        sPreferencePopupListener.saveProfilePreference(UiConstants
                                .ACCOUNT_DEFAULT_PREFERENCE, UiConstants.OPERATION_SUCCESS);
                    }
                    break;

                case UiConstants.ACTION_KEEP_CURRENT:
                    if (sPreferencePopupListener != null) {
                        mLogUtility.info(LogUtilityConstants
                                .PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_ACTION_KEEP_CURRENT);
                        sPreferencePopupListener.saveProfilePreference(UiConstants
                                .ACCOUNT_KEEP_CURRENT_PREFERENCE, UiConstants.OPERATION_SUCCESS);
                    }
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_BROADCAST_ON_RECEIVER_DEFAULT);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_NULL);
        }
    }
}
