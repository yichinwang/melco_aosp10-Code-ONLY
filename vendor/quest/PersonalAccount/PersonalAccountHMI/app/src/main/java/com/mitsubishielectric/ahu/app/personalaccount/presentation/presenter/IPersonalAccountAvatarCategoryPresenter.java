/**
 * @file        IPersonalAccountAvatarCategoryPresenter.java
 * @brief       This Class provides Interface details of Profile Change Avatar Presenter Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Fayaz Nizar.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief IProfileChangeAvatarPresenter defines interfaces available in Profile Change Avatar Category Presenter
 */
public interface IPersonalAccountAvatarCategoryPresenter {

    /**
     * @brief Interface to get available avatar category from service
     * @param editAvatarFlag flag
     */
    void getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId);

    /**
     * @brief Interface to clear instance
     */
    void nullifyInstance();
}
