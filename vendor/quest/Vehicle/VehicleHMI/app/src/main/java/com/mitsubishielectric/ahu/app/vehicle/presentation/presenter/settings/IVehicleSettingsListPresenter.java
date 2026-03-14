/**
 * @file       IVehicleSettingsListPresenter.java
 * @brief      IVehicleSettingsListPresenter This class contains the interface from
 *             VehicleSettingsListPresenter to VehicleSettingsListModelodel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

/**
 * @brief IVehicleSettingsListPresenter class contains the interface from
 *        VehicleSettingsListPresenter to VehicleSettingsListModel.
 */

public interface IVehicleSettingsListPresenter {

    /**
     * @brief Interface to load Settings list item.
     *        Interface provided by VehicleSettingsListPresenter Class to load the Settings list
     *        item.
     */
    void loadSettingsList();

    /**
     * @brief Interface to call when Settings is selected.
     * @param settingId : setting id of Settings list.
     */
    void loadSettingsDetails(int settingId, int settingValue);

    /**
     * @brief Method to register observers.
     */
    void startObserver();

    /**
     * @brief Method to unregister observers.
     */
    void stopObserver();

    /** @brief Interface to call when functionality is implemented or not
     * @param status : Status of the function
     */
    void updateImplementationStatus(Boolean status);

    /**
     * @brief : Method to handle Banks scroll item click
     */
    default void onBankScrollItemChanged(){}

    /**
     * @brief Interface to update show the popoup related to DDC
     * @param  kind : kind
     * @param value : value
     */
    void showDdcPopup(int kind, int value);

    /**
     * method to show keysense pin entry is blocked popup
     *
     */
    void showKeysensePinEntryBlocked(int settingsId);

    /**
     * @brief Method for keysense lockout timer
     */
    void startTimer();

    void stopExternalKeyListener();

    void startExternalKeyListener();

}
