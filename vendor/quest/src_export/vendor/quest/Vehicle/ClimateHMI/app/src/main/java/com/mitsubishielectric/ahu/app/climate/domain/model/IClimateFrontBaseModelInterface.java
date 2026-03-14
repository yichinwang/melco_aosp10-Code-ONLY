/**
 * @file IClimateFrontBaseModelInterface.java
 * @brief This Class provides Interface details of Climate Front Base Model Class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Anila
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

/**
 * @brief IClimateFrontBaseModelInterface class provides interface definitions
 *        of ClimateBaseFrontModel class.
 */
public interface IClimateFrontBaseModelInterface extends
        IClimateModelInterface<IClimateFrontBaseModelNotify> {
    /**
     * @brief Interface to get the Climate Power status.
     */
    void updateInitialClimateStatus();

    /**
     * @brief Method to get the Climate Power status.
     */
    int getFrontHvacPowerStatus();

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    void setClimateVisibility(boolean visibilityStatus);
}
