/**
 * @file        IProfileChangeAvatarPresenter.java
 * @brief       This Class provides Interface details of Profile Change Avatar Presenter Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief IProfileChangeAvatarPresenter defines interfaces available in Profile Change Avatar Presenter
 */
public interface IPersonalAccountChangeAvatarPresenter {

    /**
     * @brief Interface to get available avatar from service
     */
    void getAvailableAvatar();

    /**
     * @brief Interface to set new accounts avatar
     * @param accountId : Id of current account
     * @param avatar : new avatar
     */
    void setAccountAvatar(int accountId, int avatar);

    /**
     * @brief Interface to get available avatars by category.
     */
    void getAvatarByCategory(String category, int mode);

    /**
     * @brief Interface to get available category.
     * @param editAvatarFlag flag
     */
    void getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId);

    /**
     * @brief Interface to clear instance.
     */
    void nullifyInstance();
}
