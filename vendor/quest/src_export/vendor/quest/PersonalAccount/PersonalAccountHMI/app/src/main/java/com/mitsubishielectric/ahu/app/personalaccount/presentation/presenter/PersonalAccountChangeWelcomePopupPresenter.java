/**
 * @file       PersonalAccountChangeWelcomePopupPresenter.java
 * @brief      PersonalAccountChangeWelcomePopupPresenter class act as a interface between
 *             Profile Change Welcome Popup view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *             ALL RIGHTS RESERVED
 * @author     Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeWelcomePopupModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountChangePopupSizeView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountEditTabFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountChangeWelcomePopupPresenter class act as a interface between change
 *        welcome popup view and change welcome popup model.
 */
public class PersonalAccountChangeWelcomePopupPresenter implements IPersonalAccountChangeWelcomePopupPresenter {

    /**
     * Instance of Profile  Change Welcome Popup Model interface.
     */
    private PersonalAccountChangeWelcomePopupModel mProfileWelcomePopupModel;

    /**
     * Instance of IPersonalAccountChangePopupSizeView.
     */
    private IPersonalAccountChangePopupSizeView mProfileChangePopupSizeView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountChangeWelcomePopupPresenter.
     *
     */
    public PersonalAccountChangeWelcomePopupPresenter(IPersonalAccountChangePopupSizeView
                                                      profileChangePopupSizeFragment) {
        mProfileWelcomePopupModel = new PersonalAccountChangeWelcomePopupModel();
        mProfileChangePopupSizeView = profileChangePopupSizeFragment;
    }

    /**
     * @brief Constructor of PersonalAccountChangeWelcomePopupPresenter.
     *
     */
    public PersonalAccountChangeWelcomePopupPresenter(PersonalAccountEditTabFragment
                                                              personalAccountEditTabFragment) {
        mProfileWelcomePopupModel = new PersonalAccountChangeWelcomePopupModel();
        mProfileChangePopupSizeView = personalAccountEditTabFragment;
    }

    /**
     * @brief Interface to set new account welcome popup size
     * @param accountId : Id of account.
     * @param newSize : new account welcome popup size
     */
    @Override
    public void setAccountPopupSize(int accountId, int newSize) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_WELCOME_POPUP_PRESENTER_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_WELCOME_POPUP_PRESENTER_NEW_POPUP_SIZE, newSize);
        int status = mProfileWelcomePopupModel.setAccountPopupSize(accountId, newSize);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_WELCOME_POPUP_PRESENTER_SET_POPUP_SIZE_STATUS, status);
        if (status == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mProfileChangePopupSizeView.updateEditTabView();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_WELCOME_POPUP_PRESENTER_SET_POPUP_SIZE_STATUS_FAILED);
        }
    }

    /**
     * @brief method used to clear instance.
     */
    @Override
    public void nullifyInstance() {
        mProfileChangePopupSizeView = null;
        mProfileWelcomePopupModel = null;
    }


}
