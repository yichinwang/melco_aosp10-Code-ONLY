/**
 * @file       PersonalAccountDialogPresenter.java
 * @brief      PersonalAccountDialogPresenter class act as a interface between
 *             Profile Dialog view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *             ALL RIGHTS RESERVED
 * @author     Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.IPersonalAccountDialogModelNotify;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountDialogModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountDialogView;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountDialogPresenter class act as a interface between dialog and
 *        dialog model.
 */
public class PersonalAccountDialogPresenter implements IPersonalAccountDialogPresenter,
        IPersonalAccountDialogModelNotify {

    /**
     * Instance of Profile  Edit Tab Model interface.
     */
    private PersonalAccountDialogModel mProfileDialogModel;

    /**
     * Instance of IPersonalAccountEditTabView.
     */
    private IPersonalAccountDialogView mProfileDialogView;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountDialogPresenter.
     * @param profileDialogFragment : Instance of PersonalAccountDialogPresenter.
     */
    public PersonalAccountDialogPresenter(IPersonalAccountDialogView profileDialogFragment) {
        mProfileDialogModel = new PersonalAccountDialogModel();
        mProfileDialogModel.addPresenterListener(PersonalAccountDialogPresenter.this);
        mProfileDialogView = profileDialogFragment;
    }

    /**
     * @brief Method to get driver distraction status.
     */
    @Override
    public void getDriverDistractionStatus() {
        int status = mProfileDialogModel.getDriverDistractionStatus();
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_PRESENTER_GET_DD_STATUS, status);
    }

    /**
     * @brief Method to start observing profile property.
     */
    @Override
    public void startObserving() {
        mProfileDialogModel.startObserving();
    }

    /**
     * @brief Method to stop observing profile property.
     */
    @Override
    public void stopObserving() {
        mProfileDialogModel.stopObserving();
    }

    /**
     * @brief Method to notify Distraction status chnage.
     * @param distractionStatus : Status of Distraction.
     */
    @Override
    public void onDistractionStatusChanged(int distractionStatus) {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_PRESENTER_ON_DD_STATUS_CHANGED_STATUS, distractionStatus);
        if (distractionStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
            mProfileDialogView.disableRestrictionMode();
        } else {
            mProfileDialogView.enableRestrictionMode();
        }
    }

    /**
     * @brief Method to notify rvc state change
     */
    @Override
    public void onRvcStateChanged() {
        if (mProfileDialogView != null) {
            mProfileDialogView.onRvcStateChanged();
        }
    }

    /**
     * @brief Method to clear instance
     */
    @Override
    public void nullifyInstance() {
        mProfileDialogModel = null;
        mProfileDialogView = null;
    }
}
