/**
 * @file        IClimatePassengerSeatModelInterface.java
 * @brief       IClimatePassengerSeatModelInterface interface class for the model class structure.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import com.mitsubishielectric.ahu.app.climate.domain.model.IClimateModelInterface;

/**
 * @breif Interface class for the passenger model class.
 */
public interface IClimatePassengerSeatModelInterface
        extends IClimateModelInterface<IClimatePassengerModelNotify> {

    /**
     * @breif Method to get the passenger seat zone.
     * @return Passenger seat zone.
     */
    int getPassengerSeatZone();

    /**
     * @breif Method get comfort features availability.
     */
    void updateInitialState();

    /**
     * @breif Method to add the passenger model notifier listener.
     * @param presenterListener Listener instance.
     */
    void addPresenterListener(IClimatePassengerModelNotify presenterListener);

    /**
     * @brief Method to update the new heated level.
     * @param mode New heat level.
     * @param pressStatus Button press status.
     */
    void setNewHeatedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method to update the new vented level.
     * @param mode new vented level.
     * @param pressStatus Button press status.
     */
    void setNewVentedSeatStatus(int mode, int pressStatus);

    /**
     * @breif Method to update the current heated status.
     */
    void requestCurrentHeatedStatus();

    /**
     * @breif Method to update the current vented status.
     */
    void requestCurrentVentedStatus();
}
