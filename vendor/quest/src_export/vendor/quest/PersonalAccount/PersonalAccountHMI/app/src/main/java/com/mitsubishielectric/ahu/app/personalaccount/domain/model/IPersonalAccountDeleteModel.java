/**
 * @file        IPersonalAccountDeleteModel.java
 * @brief       This Class provides Interface details of IPersonalAccountDeleteModel Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of IPersonalAccountDeleteModel Class.
 */
public interface IPersonalAccountDeleteModel {

    /**
     * @brief Interface to delete selected profile.
     * @param accountId : Id of currently selected account.
     * @return int : Deletion status.
     */
    int deleteAccount(int accountId);

    /**
     * @brief Interface to switch to last active  profile.
     * @return int : Switching status.
     */
    int switchToLastActiveAccount();
}
