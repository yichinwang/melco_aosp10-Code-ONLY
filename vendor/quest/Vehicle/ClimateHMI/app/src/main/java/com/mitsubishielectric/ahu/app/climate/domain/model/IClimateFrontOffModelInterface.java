/**
 * @file IClimateFrontOffModelInterface.java
 * @brief IClimateFrontOffModelInterface class provides interface definitions
 *        of ClimateFrontOffModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;

import java.util.ArrayList;

/**
 * @brief IClimateFrontOffModelInterface class provides interface definitions
 *        of ClimateFrontOffModel class.
 */
public interface IClimateFrontOffModelInterface extends
        IClimateModelInterface<IClimateFrontOffModelNotify> {

    /**
     * @brief Interface to notify toggle change in Max Defrost.
     * @param pressStatus : max defrost press status.
     */
    void toggleMaxDefrost(int pressStatus);

    /**
     * @brief Interface to notify toggle change in front Defrost.
     * @param pressStatus : front defrost press status.
     */
    void toggleFrontDefrost(int pressStatus);

    /**
     * @brief Interface to notify toggle change in Rear Defrost.
     * @param pressStatus : rear defrost press status.
     */
    void toggleRearDefrost(int pressStatus);

    /**
     * @brief Interface to notify toggle change in Climate Power Sttaus.
     * @param pressStatus : power press status.
     */
    void toggleClimatePowerStatus(int pressStatus);

    /**
     * @breif Method to collect the wl details.
     * @return Property details.
     */
    ArrayList<ClimateProperty> getWlPropertyDetails();

    /**
     * @brief Method to update initial state.
     */
    void updateInitialState();

    /**
     * @brief Method to update initial state.
     */
    boolean getLeftTempAvailability();

    /**
     * @brief Method to update initial state.
     */
    boolean getRightTempAvailability();
}
