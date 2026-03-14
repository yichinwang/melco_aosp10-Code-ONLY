/**
 * @file        PersonalAccountValetKeypadPresenter.java
 * @brief       PersonalAccountValetKeypadPresenter class act as an interface between model and view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountValetKeypadModel;

/**
 * @brief PersonalAccountValetKeypadPresenter class act as a interface between view and model.
 */
public class PersonalAccountValetKeypadPresenter implements IPersonalAccountValetKeypadPresenter {

    /**
     * Instance of PersonalAccountValetModeKeypadModel.
     */
    private final PersonalAccountValetKeypadModel mPersonalAccountValetKeypadModel
            = new PersonalAccountValetKeypadModel();

    /**
     * @brief Method to set valet mode pin number
     * @param pinNumber : valet mode pin number
     */
    @Override
    public void setValetModePinNumber(String pinNumber) {
        mPersonalAccountValetKeypadModel.setValetModePinNumber(pinNumber);
    }

    /**
     * @brief Method to activate valet mode
     * @return int : status of operation
     */
    @Override
    public int activateValeMode() {
        return mPersonalAccountValetKeypadModel.activateValetMode();
    }

    /**
     * @brief Method to play bonk tone
     */
    @Override
    public void playBonkTone() {
        mPersonalAccountValetKeypadModel.playBonkTone();
    }

    /**
     * @brief Method to get valet mode pin
     * @return String : valet mode pin number
     */
    @Override
    public String getValetModePin() {
        return mPersonalAccountValetKeypadModel.getValetModePin();
    }

    /**
     * @brief Method to deactivate valet mode
     * @return int : status of operation
     */
    @Override
    public int deactivateValetMode() {
        return mPersonalAccountValetKeypadModel.deactivateValetMode();
    }

    /**
     * @brief Method to start timer
     */
    @Override
    public void startTimer() {
        mPersonalAccountValetKeypadModel.startTimer();
    }

    /**
     * @brief Method to set full screen
     * @param status : Status of full screen
     */
    @Override
    public void setFullScreenVisible(boolean status) {
        mPersonalAccountValetKeypadModel.setFullScreenVisible(status);
    }

    /**
     * @brief Method to set restriction
     * @param status : restriction state
     */
    @Override
    public void setRestrictionStatus(boolean status) {
        mPersonalAccountValetKeypadModel.setRestrictionStatus(status);
    }
}