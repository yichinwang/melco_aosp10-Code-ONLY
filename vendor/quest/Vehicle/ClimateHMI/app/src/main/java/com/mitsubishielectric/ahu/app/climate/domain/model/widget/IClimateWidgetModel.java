/**
 * @file       IClimateWidgetModel.java
 * @brief      IClimateWidgetModel interface structure class for the model class for the Climate widget.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

/**
 * @brief Interface structure class for the climate model.
 */
public interface IClimateWidgetModel extends IClimateModelInterface<IClimateWidgetModelNotifier> {

    /**
     * @brief Method to request the climate hvac status update.
     * @param context Current Activity context.
     */
    void bindClimateService(Context context);

    /**
     * @breif Method to get the HVAC power status.
     * @return Current Power status.
     */
    int getHvacPowerStatus();

    /**
     * @brief Method to disconnect service connection.
     */
    void unBindService(Context context);

    /**
     * @brief Method to update Climate screen visibility.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    void updateWidgetVisibilityChanged(boolean isVisible);
}
