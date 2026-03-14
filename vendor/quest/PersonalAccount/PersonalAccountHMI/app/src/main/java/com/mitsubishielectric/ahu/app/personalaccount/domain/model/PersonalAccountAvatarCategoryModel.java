/**
 * @file        PersonalAccountAvatarCategoryModel.java
 * @brief       PersonalAccountAvatarCategoryModel provides interface to connect with Profile service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Fayaz Nizar.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * @brief This Class provides implementation details of Profile Avatar Category Model Class.
 */
public class PersonalAccountAvatarCategoryModel implements IPersonalAccountAvatarCategoryModel {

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
     * @return List&lt;PersonalAvatarData&gt; : Available avatarCategoryList.
     * @brief Method to get available avatar from service.
     * @param editAvatarFlag flag
     */
    @Override
    public List<PersonalAvatarData> getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId) {
        return mProfileServiceManager.getAvailableAvatarCategory(editAvatarFlag, selectedAvatarId);
    }

}
