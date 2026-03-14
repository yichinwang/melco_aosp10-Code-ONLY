package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

/**
 * @brief IExternalKeyEvent class contains the interface to Handle Tune knob Hard Control behaviour.
 */
public interface IVehicleSettingsContainerView {

    /**
     * @brief Method to update Third layer
     */
    void updateListDetailsForThirdLayer();

    /**
     * @brif Show Settings BankScroller
     */
    void showSettingsBankScroll();

    /**
     * @brief Update Trusted Credentials
     */
    void updateTrustedCredentialsView();

    /**
     * @brief Update ThirdPartyLicenseView
     */
    void updateThirdPartyLicenseView();

    /**
     * @brief Update TSystemWebViewLicenseView
     */
    void updateSystemWebViewLicenseView();

    /**
     * @brief Update BalanceFadeView
     */
    void updateAudioSettingsView(int viewId);

    /**
     * @brief Interface to update Bank Scroller
     */
    void updateBankScroller();

    /**
     * @brief Interface to clean Member Variable References
     */
    void cleanMemberVariableReferences();

    /**
     * @brief To get Bank Scroller index
     */
    int getBankScrollSelectedIndex();

    /**
     * @brief Load setup all tires settings List
     */
    void updateSetUpAllTiresView();

    /**
     * @brief Load replace single tire settings List
     */
    void loadReplaceSingleTire();

    /**
     * @brief Load set target tire pressure settings List
     */
    void loadSetTargetTirePressure();

    /**
     * @brief delete popup yes button click functionality
     */
    void deleteTirePressureYesButton();

    /**
     * @brief delete popup yes button click functionality
     */
    void notifyDeleteTyrePressureConfiguration();

    /**
     * @brief power mode change functionality
     */
    void notifyPowerModeChangeInTrailer();

    /**
     * @brief delete popup yes button click functionality
     */
    void setupAllTyreDeleteYesButton();

    /**
     * @brief delete popup yes button click functionality
     */
    void showKeysenseKeyPad();

    /**
     * @brief This method is used to close the open dialogs.
     */
    void dismissDialog();
}
