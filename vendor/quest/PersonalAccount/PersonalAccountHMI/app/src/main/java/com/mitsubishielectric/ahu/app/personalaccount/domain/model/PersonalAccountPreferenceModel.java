/**
 * @file        PersonalAccountPreferenceModel.java
 * @brief       PersonalAccountPreferenceModel contains the profile preference model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This Class provides implementation details of Profile Preference Model Class.
 */
public class PersonalAccountPreferenceModel implements IPersonalAccountPreferenceModel {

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
     * @brief Method to add a new profile.
     * @param profileName : Name of the new profile.
     * @param avatar : New avatar id.
     * @param restorePreference : Preference saving status.
     * @return int : Profile creation status.
     */
    @Override
    public int addProfile(String profileName, int avatar, int restorePreference) {
        String addProfileStatus = "avatar" + avatar + "restorePreference" + restorePreference;
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_MODEL_ADD_PROFILE, addProfileStatus);
        int status = mProfileServiceManager.addAccount(profileName, avatar, restorePreference);
        mLogUtility.info(LogUtilityConstants.PA_PREFERENCES_MODEL_ADD_PROFILE_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set restriction state
     * @param status : restriction state
     */
    @Override
    public void setRestrictionStatus(boolean status) {
        mProfileServiceManager.setRestrictionStatus(status);
    }
}
