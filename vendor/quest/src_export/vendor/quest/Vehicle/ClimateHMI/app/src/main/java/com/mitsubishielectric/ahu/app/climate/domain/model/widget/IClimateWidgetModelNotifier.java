/**
 * @file       IClimateWidgetModelNotifier.java
 * @brief      IClimateWidgetModelNotifier interface structure for the model class for the Climate widget.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

/**
 * @brief Interface structure class for the climate widget model class.
 */
public interface IClimateWidgetModelNotifier {

    /**
     * @breif Method to load the details page.
     * @param status Hvac power status.
     */
    void onClimatePowerStatusUpdate(int status);

    /**
     * @breif Method to update the feature availability
     *        data update is completed.
     */
    void updateFeatureAvailabilityCompleted();
}
