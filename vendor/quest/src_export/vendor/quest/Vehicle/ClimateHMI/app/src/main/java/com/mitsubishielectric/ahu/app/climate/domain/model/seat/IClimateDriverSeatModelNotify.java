/**
 * @file        IClimateDriverSeatModelNotify.java
 * @brief       IClimateDriverSeatModelNotify interface class for the driver model notifier.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

/**
 * @breif Interface class for the driver seat model class notifier.
 */
public interface IClimateDriverSeatModelNotify {

    /**
     * @breif Method update HeatedSeat status for the driver view.
     */
    void updateHeatedSeat(int mode);

    /**
     * @breif Method update VentedSeat status for the driver view.
     */
    void updateVentedSeat(int mode);

    /**
     * @breif Method update heated steering status for the driver view.
     */
    void updateHeatedStaringWheal(int mode);

    /**
     * @brief Method to update the heated seat working status.
     * @param status Working status.
     */
    void heatedSeatWorkingStatus(int status);

    /**
     * @brief Method to update the vented seat working status.
     * @param status Working status.
     */
    void ventedSeatWorkingStatus(int status);

    /**
     * @brief Method to update the heated steering working status.
     * @param status Working status.
     */
    void heatedSteeringWheelWorkingStatus(int status);

    /**
     * @brief Method to update the fail heated seat working status.
     * @param status Fail status.
     */
    void heatedSeatFailStatus(int status);

    /**
     * @brief Method to update the fail vented seat working status.
     * @param status Fail status.
     */
    void ventedSeatFailStatus(int status);

    /**
     * @brief Method to update the fail heated wheel working status.
     * @param status Fail status.
     */
    void heatedSteeringWheelFailStatus(int status);

}
