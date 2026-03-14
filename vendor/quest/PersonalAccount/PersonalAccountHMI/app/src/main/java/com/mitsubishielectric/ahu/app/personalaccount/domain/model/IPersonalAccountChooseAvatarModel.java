/**
 * @file        IPersonalAccountChooseAvatarModel.java
 * @brief       This Class provides Interface details of Profile Choose Avatar Model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Choose Avatar Model Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Choose Avatar Model Class.
 */
public interface IPersonalAccountChooseAvatarModel {

    /**
     * @brief Interface to get available avatars.
     * @return List&lt;Integer&gt; : List of avatar id.
     */
    List<PersonalAvatarData> getAvailableAvatars();

    /**
     * @brief Interface to add new profile to service.
     * @param profileName : Name of the new profile.
     * @param avatar : New avatar id.
     * @return int  : Profile creation status.
     */
    int addProfile(String profileName, int avatar, int cloudAccountStatus);

    /**
     * @brief Interface to get available categories.
     * @param editAvatarFlag flag
     * @return List&lt;Integer&gt; : List of category.
     */
    List<PersonalAvatarData> getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId);

    /**
     * @brief Interface to get available avatars.
     * @return List&lt;Integer&gt; : List of avatar by category.
     */
    List<PersonalAvatarData> getAvatarByCategory(String category);
}
