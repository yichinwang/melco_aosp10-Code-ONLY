/**
 * @file       IVehicleTripDetailPresenter.java
 * @brief      IVehicleTripDetailPresenter class contains the interface from
 *             VehicleTripDetailPresenter to VehicleTripDetailPresenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

/**
 * @brief IVehicleTripDetailPresenter class contains the interface from
 *        VehicleTripDetailPresenter to VehicleTripDetailPresenter.
 */
public interface IVehicleTripDetailPresenter {

    /**
     * @brief Interface to load trip details.
     */
    void loadTripDetails();

    /**
     * @brief Interface to call when view is changed.
     */
    void loadTripListView();

    /**
     * @brief Interface to reset trip short click
     */
    void resetTripShortClick();

    /**
     * @brief Interface to reset trip.
     */
    void resetTrip();

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();
}
