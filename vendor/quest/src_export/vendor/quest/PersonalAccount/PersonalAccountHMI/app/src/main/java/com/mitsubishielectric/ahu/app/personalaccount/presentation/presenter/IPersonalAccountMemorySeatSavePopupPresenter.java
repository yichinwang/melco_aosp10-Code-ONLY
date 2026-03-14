/**
 * @file        IPersonalAccountMemorySeatSavePopupPresenter.java
 * @brief       This Class provides Interface details of PersonalAccountMemorySeatSavePopupPresenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;


/**
 * @brief This Class provides Interface details of PersonalAccountMemorySeatSavePopupPresenter Class
 */
public interface IPersonalAccountMemorySeatSavePopupPresenter {

    /**
     * @brief Interface to save selected profile memory seat.
     * @param accountId : Id of currently selected account.
     * @param newMemorySeatPosition : position of currently selected memory seat.
     */
    void saveMemorySeatAccount(int accountId, int newMemorySeatPosition);

    /**
     * @brief Interface to play bonk tone.
     */
    void playBonkTone();

    /**
     * @brief method used to clear instance.
     */
    void nullifyInstance();
}
