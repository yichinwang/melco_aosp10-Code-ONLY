/**
 * @file IVehicleSettingsView.java
 * @brief This Class provides Interface details of VehicleSettingsFragment Class.
 * The below interface methods will be available for other classes to update the
 * VehicleSettingsFragment Class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio.IAudioSettingsBaseView;

/**
 * @brief This Class provides Interface details of VehicleSettingsFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        VehicleSettingsFragment Class.
 */
public interface IVehicleSettingsView extends IAudioSettingsBaseView {
    /**
     * @brief Interface to update the Settings view.
     *        Interface provided by VehicleSettingsFragment Class to switch the settings view
     *        to VehicleSettingsDetailFragment.
     * @param extra : int extra value.
     */
    void updateSettingsDetailsView(int extra, boolean setPosition);

    /**
     * @brief Interface to update the Settings view.
     *        Interface provided by VehicleSettingsFragment Class to switch the settings view
     *        to VehicleSettingsListFragment.
     */
    void updateSettingsListView();

    /**
     * @brief Interface to update the Settings view.
     *        Interface provided by VehicleSettingsFragment Class to switch the settings view
     *        to VehicleSettingsDetailFragment.
     * @param extra : int extra value.
     * @param setPosition : boolean position status
     */
    void updateSettingsDetailsViewForIntent(int extra, boolean setPosition);

    /**
     * @brief Load Settings details view
     */
    default void updateAudioSettingsView() {
    }

    /**
     * @brief Interface to update the Third Party License view.
     */
    default void updateThirdPartyLicenseView(){}

    /**
     * @brief Interface to update the Trusted Credentials view.
     */
    default void updateTrustedCredentialsView(){}

    /**
     * @brief Interface to update the Encrypt Device view.
     */
    default void updateEncryptDeviceView(){}

    /**
     * @brief : Interface to Update Settings Container View
     */
    default void updateSettingsContainerView(int extra, boolean setPosition){}

    void updateSystemWebViewLicenseView();
}
