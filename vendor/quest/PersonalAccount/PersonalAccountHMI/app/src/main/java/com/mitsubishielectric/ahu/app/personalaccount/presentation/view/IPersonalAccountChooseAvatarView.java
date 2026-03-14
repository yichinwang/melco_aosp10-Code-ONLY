/**
 * @file        IProfileAllProfileTabView.java
 * @brief       This Class provides Interface details of Profile Choose Avatar fragment class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Choose Avatar fragment Class.
 *        The below interface methods will be available for other classes to update the
 *       Profile Choose Avatar fragment Class.
 */
public interface IPersonalAccountChooseAvatarView {

    /**
     * @brief Interface to update the avatar view.
     * @param availableAvatars : List of avatar.
     */
    void updateAvatarView(List<PersonalAvatarData> availableAvatars);

    /**
     * @brief Interface to notify profile is created successfully.
     * @param accountId : account id
     */
    void profileCreationSuccess(int accountId);

    /**
     * @brief Interface to notify profile creation is failed.
     */
    void profileCreationFailed();


    /**
     * @brief Interface to update the category view.
     * @param availableAvatars : List of category.
     */
    void updateAvatarCategoryView(List<PersonalAvatarData> availableAvatars);



}
