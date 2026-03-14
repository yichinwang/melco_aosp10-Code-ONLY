/**
 * @file        PersonalAccountMemorySeatSavePopupPresenter.java
 * @brief       PersonalAccountMemorySeatSavePopupPresenter class act as a interface between
 *             PersonalAccountMemorySeatSavePopup view and model.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountMemorySeatSavePopupModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountMemorySeatSavePopupView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.MemorySeatSavePopupFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountMemorySeatSavePopupPresenter
 * @brief class act as a interface between Profile Memory seat save popup view and model.
 */
public class PersonalAccountMemorySeatSavePopupPresenter implements IPersonalAccountMemorySeatSavePopupPresenter {

    /**
     * Instance of PersonalAccountMemorySeatSavePopupModel.
     */
    private PersonalAccountMemorySeatSavePopupModel mProfileMemorySeatSavePopupModel;

    /**
     * Instance of IPersonalAccountDeleteView.
     */
    private IPersonalAccountMemorySeatSavePopupView mProfileMemorySeatSavePopupView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * @brief constructor for PersonalAccountMemorySeatSavePopupPresenter.
     */
    public PersonalAccountMemorySeatSavePopupPresenter(MemorySeatSavePopupFragment profileMemorySeatSaveFragment) {
        mProfileMemorySeatSavePopupView = profileMemorySeatSaveFragment;
        mProfileMemorySeatSavePopupModel = new PersonalAccountMemorySeatSavePopupModel();
    }

    /**
     * @brief method used to save the currently selected memory seat.
     * @param accountId : Id of currently selected account.
     * @param newMemorySeatPosition : Id of currently selected memory seat.
     */
    @Override
    public void saveMemorySeatAccount(int accountId, int newMemorySeatPosition) {

        mLogUtility.info(LogUtilityConstants.PA_MS_SAVE_POPUP_PRESENTER_SAVE_MS_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_MS_SAVE_POPUP_PRESENTER_SAVE_MS_ACCOUNT_POSITION,
                newMemorySeatPosition);
        int memorySeatSaveStatus = mProfileMemorySeatSavePopupModel
                .memorySeatSaveAccount(accountId, newMemorySeatPosition);

        // Check whether memory seat save is successful
        if (memorySeatSaveStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mProfileMemorySeatSavePopupView.onMemorySeatSaveSuccess(true);
        } else {
            // Need to confirm the action for error cases.
            mLogUtility.info(LogUtilityConstants.PA_MS_SAVE_POPUP_PRESENTER_SAVE_MS_ACCOUNT_FAILED);
        }

    }

    /**
     * @brief method used to play bonk tone.
     */
    @Override
    public void playBonkTone() {

    }

    /**
     * @brief method used to clear instance.
     */
    @Override
    public void nullifyInstance() {

    }
}
