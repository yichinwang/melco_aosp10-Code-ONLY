/**
 * @file       IVehicleSettingsListView.java
 * @brief      This Class provides Interface details of VehicleSettingsListFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             VehicleSettingsListFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of VehicleSettingsListFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        VehicleSettingsListFragment Class.
 */
public interface IVehicleSettingsListView {

    /**
     * @brief Interface to update the Settings list items.
     *        Interface provided by VehicleSettingsListFragment Class to update the Settings list
     *        items.
     * @param settingsItem : List of Settings items that need to added in VehicleSettingsList
     *                    Fragment.
     */
    void updateSettingsList(ArrayList<SettingsListItem> settingsItem);

    /**
     * Method to start Engineering mode.
     */
    default void startEngineeringMode() {}

    /**
     * @brief Method to handle tune knob enter pressed.
     */
    default void onTuneKnobEnterPressed() {}

    /**
     * @brief Method to handle tune knob right scroll.
     */
    default void onTuneKnobRightScroll() {}

    /**
     * @brief Method to handle tune knob left scroll.
     */
    default void onTuneKnobLeftScroll() {}

    /**
     * @brief Method to start Dealer mode.
     */
    default void startDealerMode() {}

    /**
     * @brief Method to start Anti Theft.
     */
    default void startAntiTheft() {}

    /**
     * @brief Method to start Compass.
     */
    default void startCompass() {}

    /**
     * @brief Interface to update implementation status.
     * @param status : Status to show whether functionality is implemented or not.
     */
    default void updateImplementationStatus(Boolean status) {}

    /**
     * @brief Method to update changed Settings main list.
     * @param settingsListItems : List of settings main list.
     */
    void updateChangedSettingsList(ArrayList<SettingsListItem> settingsListItems);

    /**
     * @brief Method to Load Settings Details.
     */
    default void loadSettingsDetails(int extra, boolean setPosition) {}

    /**
     * @brief Method to notify timer reset.
     */
    default void resetClockandDateTimer(){}

    void showKeySenseKeyPadValidationFragment();

    void closeKeypad();

    /**
     * @brief Method to notify close keypad.
     */
    void notifyCloseKeypad();
}
