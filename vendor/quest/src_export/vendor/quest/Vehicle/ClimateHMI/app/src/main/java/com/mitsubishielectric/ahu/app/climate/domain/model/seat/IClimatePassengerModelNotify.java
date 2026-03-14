/**
 * @file        IClimatePassengerModelNotify.java
 * @brief       IClimatePassengerModelNotify class to provide the interface between the model class
 *              and presenter for the passenger controller view.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

/**
 * @breif Interface class for the model notifier data.
 */
public interface IClimatePassengerModelNotify {

    /**
     * @breif Method to update the new level of vented seat.
     * @param mode new vented level.
     */
    void updateHeatedSeat(int mode);

    /**
     * @breif Method to update the new level of vented seat.
     * @param mode new vented level.
     */
    void updateVentedSeat(int mode);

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
     * @brief Method to update the fail heated seat working status.
     * @param status Fail status.
     */
    void heatedSeatFailStatus(int status);

    /**
     * @brief Method to update the fail vented seat working status.
     * @param status Fail status.
     */
    void ventedSeatFailStatus(int status);
}
