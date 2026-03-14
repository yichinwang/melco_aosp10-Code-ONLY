/**
 * @file        PersonalAccountChooseAvatarModel.java
 * @brief       PersonalAccountChooseAvatarModel contains the profile choose avatar model implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief This Class provides implementation details of Profile Choose Avatar Model Class.
 */
public class PersonalAccountChooseAvatarModel implements IPersonalAccountChooseAvatarModel {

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
     * @brief Method to get available avatars.
     * @return &lt;PersonalAvatarData&gt; : List of available avatar id.
     */
    @Override
    public List<PersonalAvatarData> getAvailableAvatars() {
        return mProfileServiceManager.getAvailableAvatar();
    }

    /**
     * @brief Method to add a new profile.
     * @param profileName : Name of the new profile.
     * @param avatar : New avatar id.
     * @param cloudAccountStatus status of cloud connection
     * @return int : Profile creation status.
     */
    @Override
    public int addProfile(String profileName, int avatar, int cloudAccountStatus) {
        int status = mProfileServiceManager.addAccount(profileName, avatar, cloudAccountStatus);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_MODEL_ADD_PROFILE_STATUS, status);
        return status;
    }

    @Override
    public List<PersonalAvatarData> getAvatarByCategory(String category) {
        return mProfileServiceManager.getAvatarByCategory(category);
    }

    @Override
    public List<PersonalAvatarData> getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId) {
        return mProfileServiceManager.getAvailableAvatarCategory(editAvatarFlag, selectedAvatarId);
    }

}
