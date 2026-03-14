/**
 * @file        PersonalAccountChangeWelcomePopupModel.java
 * @brief       PersonalAccountChangeWelcomePopupModel provides interface to connect with Profile service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This Class provides implementation details of Profile Change Welcome Popup Model Class.
 *        PersonalAccountChangeWelcomePopupModel provides interface to connect with Profile service.
 */
public class PersonalAccountChangeWelcomePopupModel implements IPersonalAccountChangeWelcomePopupModel {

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
     * @brief Method to set Welcome Popup size to service.
     * @param accountId : Id of current account.
     * @param newSize : Newly selected popup size.
     * @return int : Status.
     */
    @Override
    public int setAccountPopupSize(int accountId, int newSize) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_WELCOME_POPUP_MODEL_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_WELCOME_POPUP_MODEL_NEW_POPUP_SIZE, newSize);
        int status = mProfileServiceManager.setAccountPopupSize(accountId, newSize);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_WELCOME_POPUP_MODEL_SET_POPUP_SIZE_STATUS, status);
        return status;
    }

}
