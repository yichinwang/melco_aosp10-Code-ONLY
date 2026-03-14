/**
 * @file       ITirePressureSettingsView.java
 * @brief      This Class provides Interface details of setup all tire pressure
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rajan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of Tire Pressure Settings.
 */
public interface ITirePressureSettingsView {

    /**
     * @brief Interface updates the value in view.
     * @param lstNumberOfTiresAxles : Tire pressure setting list.
     */
    default void loadNumberOfAxlesTires(ArrayList<SettingsListItem> lstNumberOfTiresAxles){}

    /**
     * @brief Interface updates the tire pressure values in view.
     * @param id : Property Id.
     * @param value : updated value.
     */
    default void notifyTirePressurePairingUpdate(int id, int value){}

    void onBackKeyPress();
}
