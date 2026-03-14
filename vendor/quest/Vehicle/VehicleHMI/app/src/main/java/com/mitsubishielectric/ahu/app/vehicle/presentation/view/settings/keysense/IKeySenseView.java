package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense;

public interface IKeySenseView {
    /**
     * @brief Method to initialize the AntiTheftPresenter.
     */
    void initialize();

    /**
     * @brief Method on click of done button
     * @param enteredCode : Entered anti Theft Code
     */
    void onClickOfDone(String enteredCode);

    /**
     * @brief Method on click of close button
     */
    void onClickOfClose();

    /**
     * @breif Method for close key sense key pad
     */
    void closeKeyPad();
}
