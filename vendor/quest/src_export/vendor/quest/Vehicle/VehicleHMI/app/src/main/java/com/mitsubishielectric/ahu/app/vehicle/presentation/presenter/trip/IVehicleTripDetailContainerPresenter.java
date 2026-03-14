/**
 * @file       IVehicleTripDetailContainerPresenter.java
 * @brief      IVehicleTripDetailContainerPresenter class contains the interface of
 *             VehicleTripDetailContainerPresenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita Nayak
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

public interface IVehicleTripDetailContainerPresenter {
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
