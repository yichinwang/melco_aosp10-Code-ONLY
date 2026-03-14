/**
 * @file        IProfileChooseAvatarPresenter.java
 * @brief       This Class provides Interface details of Profile Choose Avatar Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief This Class provides Interface details of Profile Choose Avatar Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Choose Avatar Fragment Class.
 */
public interface IPersonalAccountChooseAvatarPresenter {

    /**
     * @brief Interface to get available avatars.
     */
    void getAvailableAvatar();

    /**
     * @brief Interface to create new profile.
     * @param profileName : Name of the profile.
     * @param avatar : Avatar image detail.
     */
    void addProfile(String profileName, int avatar, int cloudAccountStatus);

    /**
     * @brief Interface to get available avatars by category.
     */
    void getAvatarByCategory(String category);

    /**
     * @brief Interface to get available category.
     * @param editAvatarFlag flag
     */
    void getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId);

}
