package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense;

/**
 * @brief IKeySensePresenter class contains the interface from KeySensePresenter to
   KeySenseModel.
 */
public interface IKeySensePresenter {
    /**
     * @brief Interface to set valet mode pin number
     */
    void setPinNumber(int settingsId, String pinNumber);

    /**
     * @brief Interface to set valet mode pin number
     */
    void errorPinNumber(int popupId);

    /**
     * @return String : valet mode pin
     * @brief Method to get valet mode pin number
     */
    String getPin();

    /**
     * @return int : status of operation
     * @brief Interface to activate valet mode
     */
    int activateKeySense();

    /**
     * @return int : status of operation
     * @brief Method to deactivate valet mode
     */
    int deactivateKeySense();

    /**
     * @brief Method to start timer
     */
    void startTimer();

    /**
     * @param status : restriction state
     * @brief Method to get restriction state
     */
    void setRestrictionStatus(boolean status);

    /**
     * @param settingsId : restriction state
     * @brief Method to get restriction state
     */
    void showConfirmPopup(int settingsId);

    /**
     * @param settingsId : restriction state
     * @brief Method to get restriction state
     */
    void applyStyleForKeySenseKeyPad(int settingsId);

    /**
     * @return int : status of operation
     * @brief Method to get keysense status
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
     * @param pin input pin
     * @brief Method to compare input pin and saved pin
     */
    int comparePiN(int pin);

    /**
     * @param settingsId settings id
     * @brief Method to load settingslist
     */
    void startKeySenseSettingsList(int settingsId);

}
