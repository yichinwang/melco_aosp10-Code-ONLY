/**
 * @file        IPersonalAccountMemorySeatSavePopupModel.java
 * @brief       IPersonalAccountMemorySeatSavePopupModel class save the accounts memory seat.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;


/**
 * @brief This Class provides Interface details of IPersonalAccountMemorySeatSavePopupModel Class.
 */
public interface IPersonalAccountMemorySeatSavePopupModel {

    /**
     * @brief Interface to save selected memory seat.
     * @param accountId : Id of currently selected account.
     * @param newMemorySeatPosition : position of selected memory seat
     * @return int : save status.
     */
    int memorySeatSaveAccount(int accountId, int newMemorySeatPosition);

    /**
     * @brief Interface to play bonk tone.
     */
    void playBonkTone();
}
