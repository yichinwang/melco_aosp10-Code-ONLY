/**
 * @file        IPersonalAccountChangeAvatarView.java
 * @brief       This Class provides Interface details of Profile Change Avatar Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Change Avatar Fragment class
 */
public interface IPersonalAccountChangeAvatarView {

    /**
     * @brief Interface to update Edit Tab View
     */
    void updateEditTabView();

    /**
     * @brief Interface to update the avatar view.
     * @param availableAvatars : List of avatar.
     */
    void updateAvatarView(List<PersonalAvatarData> availableAvatars);

    /**
     * @brief Interface to update the avatar view.
     * @param availableAvatars : List of avatar.
     */
    void updateAllAvatarViewFiltering(List<PersonalAvatarData> availableAvatars, String mode);

    /**
     * @brief Interface to update the avatar view.
     * @param availableAvatars : List of avatar.
     */
    void updateAllAvatarView(List<PersonalAvatarData> availableAvatars, String mode);


    /**
     * @brief Interface to update the category view.
     * @param availableAvatars : List of category.
     */
    void updateAllAvatarCategoryView(List<PersonalAvatarData> availableAvatars);

}
