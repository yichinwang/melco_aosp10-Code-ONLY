/**
 * @file        IPersonalAccountAvatarCategoryView.java
 * @brief       This Class provides Interface details of Profile Change Avatar Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Fayaz Nziar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Change Avatar Fragment class
 */
public interface IPersonalAccountAvatarCategoryView {

    /**
     * @param availableAvatars : List of avatar.
     * @brief Interface to update the avatar view.
     */
    void updateAllAvatarCategoryView(List<PersonalAvatarData> availableAvatars);
}
