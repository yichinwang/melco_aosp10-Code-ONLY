/**
 * @file       IClimateWidgetDetailsOffModel.java
 * @brief      IClimateWidgetDetailsOffModel provide the structure for the model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

/**
 * @brief Class to provide the structure details of the model class.
 */
public interface IClimateWidgetDetailsOffModel {

    /**
     * @brief Method to add button press status.
     * @param pressStatus Button press status.
     */
    void setPowerButtonStatus(int pressStatus);
}
