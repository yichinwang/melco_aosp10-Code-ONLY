/**
 * @file        PersonalAccountChangeNamePresenter.java
 * @brief       PersonalAccountChangeNamePresenter class act as a interface between
 *              Profile Change Name view and model.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountChangeNameModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountChangeNameView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountAddNameFragment;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountChangeNameFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountChangeNamePresenter class act as a interface between
 *        change name view and change name model.
 */
public class PersonalAccountChangeNamePresenter implements IPersonalAccountChangeNamePresenter {

    /**
     * Instance of Personal account Change Name Model interface.
     */
    private final PersonalAccountChangeNameModel mPersonalAccountChangeNameModel;

    /**
     * Instance of IPersonalAccountChangeNameView interface.
     */
    private final IPersonalAccountChangeNameView mPersonalAccountChangeNameView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountChangeNamePresenter.
     *
     */
    public PersonalAccountChangeNamePresenter(PersonalAccountChangeNameFragment profileChangeNameFragment) {
        mPersonalAccountChangeNameModel = new PersonalAccountChangeNameModel();
        mPersonalAccountChangeNameView = profileChangeNameFragment;
    }

    /**
     * @brief Constructor of PersonalAccountChangeNamePresenter.
     *
     */
    public PersonalAccountChangeNamePresenter(PersonalAccountAddNameFragment personalAccountAddNameFragment) {
        mPersonalAccountChangeNameModel = new PersonalAccountChangeNameModel();
        mPersonalAccountChangeNameView = personalAccountAddNameFragment;
    }

    /**
     * @brief Interface to set new account name
     * @param accountId : Id of account
     * @param newAccountName : new account name
     */
    @Override
    public void setAccountName(int accountId, String newAccountName) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_PRESENTER_ACCOUNT_ID, accountId);
        int setAccountNameStatus = mPersonalAccountChangeNameModel.setAccountName(accountId, newAccountName);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_PRESENTER_SET_ACCOUNT_NAME_STATUS, setAccountNameStatus);
        if (setAccountNameStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mPersonalAccountChangeNameView.updateEditTabView();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_PRESENTER_SET_ACCOUNT_NAME_STATUS_FAILED);
        }
    }

    /**
     * @brief Method to set full screen visibility
     * @param status : Status of full screen
     */
    @Override
    public void setFullScreenVisible(boolean status) {
        mPersonalAccountChangeNameModel.setFullScreenVisible(status);
    }

    /**
     * Method to notify a key press event to play confirm tone
     */
    @Override
    public void onKeyPressed() {
        mPersonalAccountChangeNameModel.onKeyPressed();
    }
}
