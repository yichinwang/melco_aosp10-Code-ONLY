/**
 * @file        IPersonalAccountChangeWelcomePopupPresenter.java
 * @brief       This Class provides Interface details of Profile Change Welcome Popup Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief IPersonalAccountChangeWelcomePopupPresenter defines interfaces available
 *        in Profile Change Welcome Popup Presenter
 */
public interface IPersonalAccountChangeWelcomePopupPresenter {

    /**
     * @brief Interface to set new account welcome popup size
     * @param accountId : Id of account.
     * @param newSize : new account welcome popup size
     */
    void setAccountPopupSize(int accountId, int newSize);


    /**
     * @brief method used to clear instance.
     */
    void nullifyInstance();
}
