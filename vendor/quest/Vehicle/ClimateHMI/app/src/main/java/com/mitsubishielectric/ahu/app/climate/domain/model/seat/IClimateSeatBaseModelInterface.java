/**
 * @file        IClimateSeatBaseModelInterface.java
 * @brief       IClimateSeatBaseModelInterface class interface structure class for the
 *              seat base model class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

/**
 * @brief Interface class for the Seat base model.
 */
public interface IClimateSeatBaseModelInterface extends IClimateModelInterface<IClimateSeatBaseModelNotify> {

    /**
     * @breif Method bind the service.
     * @param context Current activity reference.
     */
    void bindService(Context context);

    /**
     * @breif Method unbind the service.
     * @param context Current activity reference.
     */
    void unBindService(Context context);

    /**
     * @breif Method get the driver position.
     */
    int getDriverPosition();

    /**
     * @brief Interface to notify start of climate property observation.
     */
    void startObserving();

    /**
     * @brief Interface to notify stop of climate property observation.
     */
    void stopObserving();

    /**
     * @breif Method get comfort features availability.
     */
    void updateInitialState();

    boolean isSeatAvailable();

    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    void setClimateVisibility(boolean visibilityStatus);
}
