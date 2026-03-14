/**
 * @file        PersonalAccountChangeNameModel.java
 * @brief       PersonalAccountChangeNameModel provides interface to connect with Profile service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This Class provides implementation details of Profile Change Name Model Class.
 *        This Class provides interface to connect with Profile service
 */
public class PersonalAccountChangeNameModel implements IPersonalAccountChangeNameModel {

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
     * @brief Method to set user name to service.
     * @param accountId : Id of account.
     * @param profileNewName : New user name.
     * @return int : Status.
     */
    @Override
    public int setAccountName(int accountId, String profileNewName) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_MODEL_ACCOUNT_ID, accountId);
        int status = mProfileServiceManager.setAccountName(accountId, profileNewName);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_MODEL_SET_ACCOUNT_NAME_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set full screen visible
     * @param status : Status of full screen
     */
    @Override
    public void setFullScreenVisible(boolean status) {
        mProfileServiceManager.setFullScreenStatus(status);
    }

    /**
     * @brief This method request to play confirm tone after a key press.
     */
    @Override
    public void onKeyPressed() {
        mProfileServiceManager.playKeyPressTone();
    }
}
