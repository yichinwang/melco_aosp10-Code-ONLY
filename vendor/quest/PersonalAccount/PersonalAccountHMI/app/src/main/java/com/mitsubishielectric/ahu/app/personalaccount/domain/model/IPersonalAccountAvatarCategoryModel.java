/**
 * @file        IPersonalAccountAvatarCategoryModel.java
 * @brief       This Class provides Interface details of Profile Change Avatar Model class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Fayaz Nizar.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Avatar Category Model Class.
 */
public interface IPersonalAccountAvatarCategoryModel {

    /**
     * @brief Interface to get available avatar from service.
     * @param editAvatarFlag flag
     * @return List&lt;PersonalAvatarData&gt; : List of Id of the available avatars.
     */
    List<PersonalAvatarData> getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId);

}
