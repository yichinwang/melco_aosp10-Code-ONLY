/**
 * @file        IPersonalAccountChangeMemorySeatPresenter.java
 * @brief       This Class provides Interface details of PersonalAccountChangeMemorySeatPresenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;


/**
 * @brief IPersonalAccountChangeMemorySeatPresenter defines interfaces available
 *        in Profile Change Memory seat
 */
public interface IPersonalAccountChangeMemorySeatPresenter {

    /**
     * @brief Interface to set new account memory seat
     * @param accountId : Id of account.
     * @param memorySeat : new account memory seat
     */
    void setAccountMemorySeat(int accountId, int memorySeat);
}
