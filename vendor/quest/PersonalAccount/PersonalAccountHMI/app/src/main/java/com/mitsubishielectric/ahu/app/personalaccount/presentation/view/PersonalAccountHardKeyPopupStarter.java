/**
 * @file        PersonalAccountHardKeyPopupStarter.java
 * @brief       PersonalAccountHardKeyPopupStarter is used to handle action from service
 *              for loading popup and welcome popup.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.OPERATION_SUCCESS;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;


public class PersonalAccountHardKeyPopupStarter {

    /**
     * @brief Method used to show loading popup
     * @param  context : Instance of Context.
     * @param  personalAccountData : Instance of PersonalAccountData.
     */
    public void showPersonalAccountLoadingPopup(Context context,
                                                PersonalAccountData personalAccountData) {
        PersonalAccountLoadingPopup personalAccountLoadingPopup
                = new PersonalAccountLoadingPopup(context);
        personalAccountLoadingPopup.setHardKeyLoadingPopup(OPERATION_SUCCESS);
        personalAccountLoadingPopup.showPopup(personalAccountData);
    }


    /**
     * @brief Method used to show welcome popup
     * @param  context : Instance of Context.
     * @param  personalAccountData : Instance of PersonalAccountData.
     */
    public void showPersonalAccountWelcomePopup(Context context,
                                                PersonalAccountData personalAccountData) {
        PersonalAccountWelcomePopup personalAccountWelcomePopup = new PersonalAccountWelcomePopup(context);
        personalAccountWelcomePopup.showPopup(personalAccountData);
    }
}
