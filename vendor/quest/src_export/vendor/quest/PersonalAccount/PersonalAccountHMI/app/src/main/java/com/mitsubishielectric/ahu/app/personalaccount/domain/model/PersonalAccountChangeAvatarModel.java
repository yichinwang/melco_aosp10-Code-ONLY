/**
 * @file        PersonalAccountChangeAvatarModel.java
 * @brief       PersonalAccountChangeAvatarModel provides interface to connect with Profile service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief This Class provides implementation details of Profile Change Avatar Model Class.
 *        This Class provides interface to connect with Profile service.
 */
public class PersonalAccountChangeAvatarModel implements IPersonalAccountChangeAvatarModel {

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
     * @brief Method to get available avatar from service.
     * @return List&lt;PersonalAvatarData&gt; : Available avatarList.
     */
    @Override
    public List<PersonalAvatarData> getAvailableAvatar() {
        return mProfileServiceManager.getAvailableAvatar();
    }

    /**
     * @brief Method to set avatar to service.
     * @param accountId : Id of current account.
     * @param avatar : Newly selected avatar.
     * @return : int : Status.
     */
    @Override
    public int setAccountAvatar(int accountId, int avatar) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_MODEL_SET_AVATAR_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_MODEL_SET_AVATAR_ID, avatar);
        int status = mProfileServiceManager.setAccountAvatar(accountId, avatar);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_MODEL_SET_AVATAR_STATUS, status);
        return status;
    }

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    @Override
    public void notifyAppEvent(int eventType) {
        mProfileServiceManager.notifyAppEvent(eventType);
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
