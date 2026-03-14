/**
 * @file IRearOffModel.java
 * @brief IRearOffModel class provides interface definitions
 *        of RearOffModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

import java.util.ArrayList;

/**
 * @brief IRearOffModel class provides interface definitions
 *        of RearOffModel class.
 */
public interface IRearOffModel extends IClimateModelInterface<IRearOffModelNotifier> {

    /**
     * @brief Interface to notify toggle change in Max Defrost.
     * @param pressStatus : max defrost press status.
     */
    void toggleMaxDefrost(int pressStatus);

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
     * @brief Method to update the new lock status.
     * @param pressStatus Button press status.
     */
    void setNewLockStatus(int pressStatus);

    /**
     * @brief Method to update initial state.
     */
    boolean getLeftTempState();

    /**
     * @brief Method to update initial state.
     */
    boolean getRightTempState();
}
