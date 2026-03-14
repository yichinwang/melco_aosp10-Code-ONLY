/**
 * @file        IClimatePassengerPresenter.java
 * @brief       IClimatePassengerPresenter interface class to provide the structure for the
 *              climate passenger view seat presenter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

/**
 * @breif Interface class to provide the structure.
 */
public interface IClimatePassengerPresenter {

    /**
     * @brief Method to start observer.
     */
    void startObserving();

    /**
     * @brief Method to stop observer.
     */
    void stopObserving();

    /**
     * @brief Method load the passenger seat view according to the seat zone.
     */
    void updatePassengerZone();

    /**
     * @brief Method to get all the passenger initial property.
     */
    void getAllInitialProperty();

    /**
     * @brief Method to set the new level of heated seat.
     * @param status new heated level.
     * @param pressStatus Button press status.
     */
    void setHeatedSeat(int status, int pressStatus);

    /**
     * @brief Method to set the new level of vented seat.
     * @param status new vented level.
     * @param pressStatus Button press status.
     */
    void setVentedSeat(int status, int pressStatus);

}
