/**
 * @file        IClimateDriverPresenter.java
 * @brief       IClimateDriverPresenter interface class for the structure for the presenter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

/**
 * @breif Interface class for the Climate seat presenter.
 */
public interface IClimateDriverPresenter {

    /**
     * @brief Method to start observer.
     */
    void startObserving();

    /**
     * @brief Method to stop observer.
     */
    void stopObserving();

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    void updateDriverZone();

    /**
     * @breif Method to get current status of all the properties.
     */
    void getCurrentStatus();

    /**
     * @breif Method set HeatedSeat status for the driver view.
     * @param status Heated seat level.
     * @param pressStatus Button press status.
     */
    void onUpdateHeatedSeat(int status, int pressStatus);

    /**
     * @breif Method set VentedSeat status for the driver view.
     * @param status Heated seat level.
     * @param pressStatus Button press status.
     */
    void onUpdateVentedSeat(int status, int pressStatus);

    /**
     * @breif Method set heated Steering status for the driver view.
     * @param status Heated seat level.
     * @param pressStatus Button press status.
     */
    void onUpdateHeatedStaringWheal(int status, int pressStatus);

}
