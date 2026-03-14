/**
 * @file        IPersonalAccountDeletePresenter.java
 * @brief       This Class provides Interface details of PersonalAccountDeletePresenter Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief This Class provides Interface details of PersonalAccountDeletePresenter Class
 */
public interface IPersonalAccountDeletePresenter {

    /**
     * @brief Interface to delete selected profile.
     * @param accountId : Id of currently selected account.
     */
    void deleteAccount(int accountId);
}
