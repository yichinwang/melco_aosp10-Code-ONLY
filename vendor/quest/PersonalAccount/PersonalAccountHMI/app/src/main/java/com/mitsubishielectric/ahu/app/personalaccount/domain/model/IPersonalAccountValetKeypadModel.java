/**
 * @file        IPersonalAccountValetKeypadModel.java
 * @brief       This Class provides Interface details of IPersonalAccountValetKeypadModel Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of IPersonalAccountValetKeypadModel Class.
 */
public interface IPersonalAccountValetKeypadModel {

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
     * @brief Method to deactivate valet mode
     * @return int : status of operation
     */
    int deactivateValetMode();

    /**
     * @brief Interface to activate valet mode
     * @return int : status of operation
     */
    int activateValetMode();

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