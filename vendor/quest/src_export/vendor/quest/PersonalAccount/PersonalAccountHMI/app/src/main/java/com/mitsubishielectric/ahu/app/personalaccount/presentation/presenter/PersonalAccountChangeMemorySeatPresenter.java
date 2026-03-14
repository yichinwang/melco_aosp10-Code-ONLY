/**
 * @file       PersonalAccountChangeMemorySeatPresenter.java
 * @brief      PersonalAccountChangeMemorySeatPresenter class act as a interface between
 *             Profile Change memory seat Popup view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *             ALL RIGHTS RESERVED
 * @author     Senthilvadivu
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountMemorySeatSavePopupModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountChangePopupSizeView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountEditTabFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountChangeMemorySeatPresenter class act as a interface between change
 *        memory seat view and change memory seat model.
 */
public class PersonalAccountChangeMemorySeatPresenter implements IPersonalAccountMemorySeatSavePopupPresenter {

    /**
     * Instance of Profile Change memory seat Popup Model interface.
     */
    private PersonalAccountMemorySeatSavePopupModel mProfileMemorySeatPopupModel;

    /**
     * Instance of IPersonalAccountChangePopupSizeView.
     */
    private IPersonalAccountChangePopupSizeView mProfileChangePopupSizeView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountChangeMemorySeatPresenter.
     * @param profileChangeMemorySeatFragment : change memory seat fragment
     */
    public PersonalAccountChangeMemorySeatPresenter(IPersonalAccountChangePopupSizeView
                                                            profileChangeMemorySeatFragment) {
        mProfileMemorySeatPopupModel = new PersonalAccountMemorySeatSavePopupModel();
        mProfileChangePopupSizeView = profileChangeMemorySeatFragment;
    }

    /**
     * @brief Constructor of PersonalAccountChangeMemorySeatPresenter from edit tab fragment
     * @param personalAccountEditTabFragment : edit tab fragment
     */
    public PersonalAccountChangeMemorySeatPresenter(PersonalAccountEditTabFragment
                                                              personalAccountEditTabFragment) {
        mProfileMemorySeatPopupModel = new PersonalAccountMemorySeatSavePopupModel();
        mProfileChangePopupSizeView = personalAccountEditTabFragment;
    }

    /**
     * @brief Interface to set memory seat for new account
     * @param accountId : Id of currently selected account.
     * @param newMemorySeatPosition : position of currently selected memory seat.
     */
    @Override
    public void saveMemorySeatAccount(int accountId, int newMemorySeatPosition) {
        String saveMemSeatAcc = "accountId" + accountId + "newMemorySeatPosition" + newMemorySeatPosition;
        mLogUtility.info(LogUtilityConstants.PA_MS_SAVE_POPUP_PRESENTER_SAVE_MEMORYSEAT_ACC, saveMemSeatAcc);
        int memorySeatSaveStatus = mProfileMemorySeatPopupModel
                .memorySeatSaveAccount(accountId, newMemorySeatPosition);
        // Check whether memory seat save is successful
        if (memorySeatSaveStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mProfileChangePopupSizeView.updateEditTabView();
        } else {
            // Need to confirm the action for error cases.
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_MS_PRESENTER_SAVE_MS_ACCOUNT_PROFILE_MEMORY_SAVE_FAILED);
        }
    }

    /**
     * @brief Method used to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mProfileMemorySeatPopupModel.playBonkTone();
    }

    /**
     * @brief method used to clear instance.
     */
    @Override
    public void nullifyInstance() {
        mProfileChangePopupSizeView = null;
        mProfileMemorySeatPopupModel = null;
    }
}
