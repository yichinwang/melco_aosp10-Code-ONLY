/**
 * @file        IPersonalAccountValetKeypadPresenter.java
 * @brief       This Class provides Interface details of Valet Mode Keypad Presenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

/**
 * @brief This Class provides Interface details of Valet Mode Keypad Presenter
 */
public interface IPersonalAccountValetKeypadPresenter {

    /**
     * @brief Interface to set valet mode pin number
     */
    void setValetModePinNumber(String pinNumber);

    /**
     * @brief Method to get valet mode pin number
     * @return String : valet mode pin
     */
    String getValetModePin();

    /**
     * @brief Interface to activate valet mode
     * @return int : status of operation
     */
    int activateValeMode();

    /**
     * @brief Method to deactivate valet mode
     * @return int : status of operation
     */
    int deactivateValetMode();

    /**
     * @brief Method to play bonk tone.
     */
    void playBonkTone();

    /**
     * @brief Method to start timer
     */
    void startTimer();

    /**
     * @brief Interface to set full screen visibility
     * @param status : Status of full screen
     */
    void setFullScreenVisible(boolean status);

    /**
     * @brief Method to get restriction state
     * @param status : restriction state
     */
    void setRestrictionStatus(boolean status);
}
