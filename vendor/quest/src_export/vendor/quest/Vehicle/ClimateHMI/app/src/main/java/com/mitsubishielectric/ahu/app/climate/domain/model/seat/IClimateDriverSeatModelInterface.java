/**
 * @file        IClimateDriverSeatModelInterface.java
 * @brief       IClimateDriverSeatModelInterface interface class to provide the structure for
 *              the model class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

/**
 * @breif Interface class for the diver model class structure.
 */
public interface IClimateDriverSeatModelInterface
        extends IClimateModelInterface<IClimateDriverSeatModelNotify> {

    /**
     * @brief Method to get the driver zone.
     * @return int value for thr driver zone, Left or Right.
     */
    int getDriverSeatZone();

    /**
     * @breif Method to get the current status all driver properties.
     */
    void updateCurrentStatus();

    /**
     * @breif Method for heated seat update for the driver seat.
     * @param mode Heat level.
     * @param pressStatus Button press status.
     */
    void setNewHeatedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method for vented seat update for the driver seat.
     * @param mode Vent level.
     * @param pressStatus Button press status.
     */
    void setNewVentedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method for heated steering update for the driver seat.
     * @param mode Heat level for steering.
     * @param pressStatus Button press status.
     */
    void setNewHeatedStaringStatus(int mode, int pressStatus);

    /**
     * @breif Method to update the current heated status.
     */
    void requestCurrentHeatedStatus();

    /**
     * @breif Method to update the current vented status.
     */
    void requestCurrentVentedStatus();

    /**
     * @breif Method to update the current heated status.
     */
    void requestCurrentHeatedSteeringStatus();
}

