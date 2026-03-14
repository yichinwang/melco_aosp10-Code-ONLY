/**
 * @file       PersonalAccountPreferencePresenter.java
 * @brief      PersonalAccountPreferencePresenter class act as a interface between
 *             Profile Preference Popup view and model.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *             ALL RIGHTS RESERVED
 * @author     Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPreferenceModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountPreferenceView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountPreferencesFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountPreferencePresenter class act as a interface between Preference view and
 *        Preference  model.
 */
public class PersonalAccountPreferencePresenter implements IPersonalAccountPreferencePresenter {

    /**
     * Instance of IPersonalAccountPreferenceView.
     */
    private final IPersonalAccountPreferenceView mProfilePreferenceView;

    /**
     * Instance of PersonalAccountPreferenceModel.
     */
    private final PersonalAccountPreferenceModel mProfilePreferenceModel = new PersonalAccountPreferenceModel();

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountPreferencePresenter.
     * @param profilePreferencesFragment : Instance of PersonalAccountPreferencesFragment.
     */
    public PersonalAccountPreferencePresenter(PersonalAccountPreferencesFragment profilePreferencesFragment) {
        mProfilePreferenceView = profilePreferencesFragment;
    }

    /**
     * @brief Method to add new profile.
     * @param profileName : Name of the profile.
     * @param avatar : Avatar image detail.
     * @param restorePreference : Preference status.
     */
    @Override
    public void addProfile(String profileName, int avatar, int restorePreference) {
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_PRESENTER_ADD_AVATAR, avatar);
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_PRESENTER_ADD_RESTORE_PREFERENCES, restorePreference);
        int profileCreationStatus = mProfilePreferenceModel.addProfile(profileName, avatar, restorePreference);
        mLogUtility.info(LogUtilityConstants
                .PA_PREFERENCES_PRESENTER_ADD_PROFILE_CREATION_STATUS, profileCreationStatus);
        if (profileCreationStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
            mProfilePreferenceView.profileCreationSuccess();
        } else {
            mProfilePreferenceView.profileCreationFailed();
        }
    }

    /**
     * @brief Method to set restriction state
     * @param status : restriction state
     */
    @Override
    public void setRestrictionStatus(boolean status) {
        mProfilePreferenceModel.setRestrictionStatus(status);
    }
}
