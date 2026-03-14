package com.mitsubishielectric.ahu.app.vehicle.domain.model.keysense;

import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense.IKeySenseModelNotify;

/**
 * @brief IKeySenseModel.java: Interface details of KeySense popup.
 */
public interface IKeySenseModel extends IKeySenseModelInterface<IKeySenseModelNotify> {
    /**
     * @param settingsId  : settingsId
     * @param keySensePin : keySensePin
     * @brief Method to set keysense pin number
     */
    void setKeySensePin(int settingsId, String keySensePin);
    /**
     * @param popupId : popupid
     * @brief Method to show error popup
     */

    void validateInCorrectKeySensePin(int popupId);

    /**
     * @param status : restriction state
     * @brief Method to get restriction state
     */

    void setRestrictionStatus(boolean status);

    /**
     * @param settingsId : settings id
     * @brief Method to show keysense confirm poup
     */

    void showKeySenseConfirmPopup(int settingsId);

    /**
     * @param settingsId : restriction state
     * @brief Method to get statusbar
     */

    void applyStyleForKeySenseKeyPad(int settingsId);

    /**
     * @brief Method to get keysense status
     * @return int : status of operation
     */
    int getKeySenseStatus();

    /**
     * @brief Method to show keysense incorrect pin
     */
    void showIncorrectPinPopUp(int settingsId);

    /**
     * @brief Method to show keysense set up is blocked due to 3 wrong attempts.
     */
    void showKeysensePinEntryBlocked(int settingsId);

    /**
     * @brief Method to start key sense timer
     */
    void startTimer();

    /**
     * @brief Methode for compare key sense pin
     * @param pin : pin
     * @return status
     */
    int comparePiN(int pin);

    /**
     * @brief Methode to load keysense settings list
     * @param settingsId : settings id
     */
    void startKeySenseSettingsList(int settingsId);

}
