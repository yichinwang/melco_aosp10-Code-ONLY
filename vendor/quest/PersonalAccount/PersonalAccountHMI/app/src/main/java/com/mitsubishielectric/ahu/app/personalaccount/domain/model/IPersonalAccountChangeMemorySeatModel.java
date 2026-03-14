/**
 * @file        IPersonalAccountChangeMemorySeatModel.java
 * @brief       IPersonalAccountChangeMemorySeatModel class set the accounts memory seat.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;


/**
 * @brief This Class provides Interface details of Profile Change Memory seat Class.
 */
public interface IPersonalAccountChangeMemorySeatModel {

    /**
     * @brief Interface to set memory seat to service.
     * @param accountId : Id of current account.
     * @param memorySeat : New profile memory seat
     */
    void setAccountMemorySeat(int accountId, int memorySeat);
}
