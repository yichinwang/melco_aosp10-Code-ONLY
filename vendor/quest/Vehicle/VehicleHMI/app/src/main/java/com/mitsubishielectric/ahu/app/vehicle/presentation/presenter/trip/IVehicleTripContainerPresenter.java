/**
 * @file       IVehicleTripContainerPresenter.java
 * @brief      IVehicleTripContainerPresenter class contains the interface from
 *             VehicleTripContainerPresenter to VehicleTripContainerModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

/**
 * @brief IVehicleTripContainerPresenter class contains the interface from
 *        VehicleTripContainerPresenter to VehicleTripContainerModel.
 */
public interface IVehicleTripContainerPresenter {

    /**
     * @brief Interface to load trip view.
     */
    void loadTripView();

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Interface to reset to main.
     */
    void resetToMain();

    /**
     * @brief Method to update trip details.
     * @param tripId : Trip item id.
     */
    void updateTripShortcutDetails(int tripId);

    /**
     * @brief Method to get active trip screen.
     */
    int getActiveScreen();
}
