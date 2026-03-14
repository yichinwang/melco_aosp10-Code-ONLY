/**
 * @file        IPersonalAccountChangeAvatarModel.java
 * @brief       This Class provides Interface details of Profile Change Avatar Model class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Change Avatar Model Class.
 *
 */
public interface IPersonalAccountChangeAvatarModel {

    /**
     * @brief Interface to get available avatar from service.
     * @return List&lt;PersonalAvatarData&gt; : List of Id of the available avatars.
     */
    List<PersonalAvatarData> getAvailableAvatar();

    /**
     * @brief Interface to set profile name to service.
     * @param accountId : Id of account.
     * @param avatar : New profile avatar Id.
     * @return int : Status.
     */
    int setAccountAvatar(int accountId, int avatar);

    /**
     * @brief Interface to get available categories.
     * @param editAvatarFlag : boolean flag
     * @return List&lt;Integer&gt; : List of category.
     */
    List<PersonalAvatarData> getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId);

    /**
     * @brief Interface to get available avatars.
     * @return List&lt;Integer&gt; : List of avatar by category.
     */
    List<PersonalAvatarData> getAvatarByCategory(String category);

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    void notifyAppEvent(int eventType);

}
