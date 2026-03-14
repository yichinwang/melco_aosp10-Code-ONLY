/**
 * @file        PersonalAccountDeleteModel.java
 * @brief       This class contains the Profile Delete Model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This Class provides implementation details of Profile Delete Model Class.
 */
public class PersonalAccountDeleteModel implements IPersonalAccountDeleteModel {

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
     * @brief method used to delete the currently selected profile
     * @param accountId : Id of currently selected account.
     * @return int : Status.
     */
    @Override
    public int deleteAccount(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_DELETE_MODEL_DELETE_ACCOUNT_ID, accountId);
        int status = mProfileServiceManager.deleteAccount(accountId);
        mLogUtility.info(LogUtilityConstants.PA_DELETE_MODEL_DELETE_ACCOUNT_STATUS, status);
        return status;
    }

    /**
     * @brief switch to last active account when current account deleted.
     * @return int : Switching status.
     */
    @Override
    public int switchToLastActiveAccount() {
        int status = mProfileServiceManager.switchToLastActiveAccount();
        mLogUtility.info(LogUtilityConstants.PA_DELETE_MODEL_SWITCH_TO_LAST_ACCOUNT_STATUS, status);
        return status;
    }
}
