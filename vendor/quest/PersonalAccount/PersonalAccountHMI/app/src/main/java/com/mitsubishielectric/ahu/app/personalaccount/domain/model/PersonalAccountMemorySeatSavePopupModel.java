/**
 * @file        PersonalAccountMemorySeatSavePopupModel.java
 * @brief       PersonalAccountMemorySeatSavePopupModel provides interface to connect with Profile service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This Class provides implementation details of Profile Memory seat save popup Model Class.
 */
public class PersonalAccountMemorySeatSavePopupModel implements IPersonalAccountMemorySeatSavePopupModel {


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
     * @brief method used to save the currently selected memory seat
     * @param accountId : Id of currently selected account.
     * @param newMemorySeatPosition : Id of currently selected memory seat.
     * @return int : Status.
     */
    @Override
    public int memorySeatSaveAccount(int accountId, int newMemorySeatPosition) {
        mLogUtility.info(LogUtilityConstants.PA_MS_SAVE_POPUP_MODEL_MS_SAVE_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_MS_SAVE_POPUP_MODEL_MS_SAVE_ACCOUNT_MS_POSITION,
                newMemorySeatPosition);
        int status = mProfileServiceManager.setAccountMemorySeat(accountId, newMemorySeatPosition);
        return status;
    }

    /**
     * @brief method used to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mProfileServiceManager.playBonkTone();
    }
}
