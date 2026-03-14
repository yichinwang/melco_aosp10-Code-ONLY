/**
 * @file       IComfortWidgetModel.java
 * @brief      IComfortWidgetModel class to provide structure for the model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

/**
 * @brief Interface class to provide the structure of the model class.
 */
public interface IComfortWidgetModel extends IClimateModelInterface<IComfortWidgetModelNotifier> {

    /**
     * @breif Method to update the service connection.
     */
    void bindService(Context context);

    /**
     * @breif Method to unbind service
     */
    void unBindService(Context context);

    /**
     * @brief Method to update power status changed.
     * @param isVisible true if this fragment's UI is currently visible to the user,
     *                  false if it is not.
     */
    void updateWidgetVisibilityChanged(boolean isVisible);
}
