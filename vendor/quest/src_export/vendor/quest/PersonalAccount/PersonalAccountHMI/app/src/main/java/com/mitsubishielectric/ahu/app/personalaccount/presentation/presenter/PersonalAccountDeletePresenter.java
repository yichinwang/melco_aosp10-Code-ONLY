/**
 * @file        PersonalAccountDeletePresenter.java
 * @brief       PersonalAccountDeletePresenter class act as a interface between
 *              Profile Delete view and model.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountDeleteModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountDeleteView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountDeletePopup;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountDeletePresenter class act as a interface between Profile Delete view and model.
 */
public class PersonalAccountDeletePresenter implements IPersonalAccountDeletePresenter {

    /**
     * Instance of PersonalAccountDeleteModel.
     */
    private PersonalAccountDeleteModel mProfileDeleteModel;

    /**
     * Instance of IPersonalAccountDeleteView.
     */
    private IPersonalAccountDeleteView mProfileDeleteView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief constructor for PersonalAccountDeletePresenter.
     */
    public PersonalAccountDeletePresenter(PersonalAccountDeletePopup profileDeletePopup) {
        mProfileDeleteView = profileDeletePopup;
        mProfileDeleteModel = new PersonalAccountDeleteModel();
    }

    /**
     * @brief method used to delete the currently selected profile.
     * @param accountId : Id of currently selected account.
     */
    @Override
    public void deleteAccount(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_DELETE_PRESENTER_DELETE_ACCOUNT_ID, accountId);
        int deleteStatus = mProfileDeleteModel.deleteAccount(accountId);
        mLogUtility.info(LogUtilityConstants.PA_DELETE_PRESENTER_DELETE_ACCOUNT_STATUS, deleteStatus);
        // Check whether deletion is successful and switch active profile to last active profile.
        if (deleteStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
            int switchStatus = mProfileDeleteModel.switchToLastActiveAccount();
            if (switchStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
                mProfileDeleteView.onDeleteSuccess();
            } else {
                // Need to confirm the action for error cases.
                mLogUtility.info(LogUtilityConstants.PA_DELETE_PRESENTER_DELETE_ACCOUNT_PROFILE_SWITCHING_FAILED);
            }
        } else {
            // Need to confirm the action for error cases.
            mLogUtility.info(LogUtilityConstants.PA_DELETE_PRESENTER_DELETE_ACCOUNT_FAILED);
        }
    }
}
