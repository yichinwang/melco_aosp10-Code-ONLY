/**
 * @file       VehicleSettingsListModelNotify.java
 * @brief      VehicleSettingsListModelNotify This class provides interface definitions of
 *             VehicleSettingsListModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

/**
 * @brief VehicleSettingsListModel class provides interface to VehicleSettingsListModel class.
 */
public interface IVehicleSettingsListModelNotify  {

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);

    /**
     * @brief Method to update Setting list.
     */
    void updateSettingsList(int kind);

    /**
     * @brief Method to infrom reset timer.
     */
    void updateTimeoutReset();

    /**
     * @brief Method to start popup from service.
     */
    void startKeysenseSettingsList(int kind, int value);

    /**
     * @brief Method to show keypad popup from hmi.
     */
    void showPinSetUpKeyPad(int kind);

    /**
     * @brief Method to get key sense timer status
     */
    int getKeySenseTimerStatus();

    /**
     * @brief Method to close keypad popup from hmi.
     */
    void closeKeypad();

    /**
     * @brief Method to close keypad popup from hmi.
     */
    void notifyCloseKeypad();
}
