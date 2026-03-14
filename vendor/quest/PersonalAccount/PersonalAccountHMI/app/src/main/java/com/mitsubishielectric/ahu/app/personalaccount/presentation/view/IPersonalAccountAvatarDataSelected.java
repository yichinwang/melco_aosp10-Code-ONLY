/**
 * @file        IPersonalAccountChangeAvatarView.java
 * @brief       This Class provides Interface details of Profile Change Avatar Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Fayaz Nizar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import java.util.List;


/**
 * @brief This Class provides Interface details of Profile Change Avatar Fragment class
 */
public interface IPersonalAccountAvatarDataSelected {

    /**
     * @brief Interface to update Edit Tab View
     */
    void updateSelectedAvatarData(PersonalAvatarData mPersonalAvatarData);

    /**
     * @brief Interface to update ImageView
     */
    void updateSelectedAvatarDataOnImageView(PersonalAvatarData mPersonalAvatarData, String mAccountName);

    /**
     * @brief Interface to get avatarList
     */
    List<PersonalAvatarData> getAvatarList(int mPage);
}
