/**
 * @file        PersonalAccountValetKeypadModel.java
 * @brief       This class contains the PersonalAccount Valet Mode Keypad model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;


/**
 * @brief This class contains PersonalAccount Valet Mode Keypad Model Implementation
 */
public class PersonalAccountValetKeypadModel implements IPersonalAccountValetKeypadModel {

    /**
     * Instance of PersonalAccountServiceInterfaceManager.
     */
    private final PersonalAccountServiceInterfaceManager mPersonalAccountServiceManager =
            PersonalAccountServiceInterfaceManager.getInstance();

    /**
     * @brief Method to set valet mode pin number
     * @param pinNumber : valet mode pin number
     */
    @Override
    public void setValetModePinNumber(String pinNumber) {
        mPersonalAccountServiceManager.setValetModePinNumber(pinNumber);
    }

    /**
     * @brief Method to get valet mode pin
     * @return String : Valet mode pin number
     */
    @Override
    public String getValetModePin() {
        return mPersonalAccountServiceManager.getValetModePinNumber();
    }

    /**
     * @brief Method to deactivate valet mode
     * @return int : status of operation
     */
    @Override
    public int deactivateValetMode() {
        return mPersonalAccountServiceManager.deactivateValetMode();
    }

    /**
     * @brief Method to activate valet mode
     * @return int : status of operation
     */
    @Override
    public int activateValetMode() {
        return mPersonalAccountServiceManager.activateValetMode();
    }

    /**
     * @brief Method to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mPersonalAccountServiceManager.playBonkTone();
    }

    /**
     * @brief Method to start timer
     */
    @Override
    public void startTimer() {
        mPersonalAccountServiceManager.startTimer();
    }

    /**
     * @brief Method to set full screen
     * @param status : Status of full screen
     */
    @Override
    public void setFullScreenVisible(boolean status) {
        mPersonalAccountServiceManager.setFullScreenStatus(status);
    }

    /**
     * @brief Method to set restriction status
     * @param status : restriction state
     */
    @Override
    public void setRestrictionStatus(boolean status) {
        mPersonalAccountServiceManager.setRestrictionStatus(status);
    }
}
