/**
 * @file        IClimateRearBaseModel.java
 * @brief       IClimateRearBaseModel stricter class for the  fragment for Climate
 *              Rear base tab view model class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

/**
 * @breif Interface class to provide the structure of the base model class.
 */
public interface IClimateRearBaseModel extends IClimateModelInterface<IClimateRearBaseModelNotifier> {

    /**
     * @breif Method to load the initial data details.
     */
    void loadInitialDetails();

    /**
     * @breif Method to get rear hvac power.
     */
    int getRearHvacPowerStatus();

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    void setClimateVisibility(boolean visibilityStatus);

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    void setRearScreenVisibility(boolean visibilityStatus);
}
