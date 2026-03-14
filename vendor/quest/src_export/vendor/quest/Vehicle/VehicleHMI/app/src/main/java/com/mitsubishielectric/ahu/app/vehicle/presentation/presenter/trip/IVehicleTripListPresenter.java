/**
 * @file       IVehicleTripListPresenter.java
 * @brief      IVehicleTripListPresenter class contains the interface from
 *             VehicleTripListPresenter to IVehicleTripListModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

/**
 * @brief IVehicleTripListPresenter class contains the interface from
 *        VehicleTripListPresenter to IVehicleTripListModel.
 */
public interface IVehicleTripListPresenter {

    /**
     * @brief Interface to load Trip list item.
     *        Interface provided by VehicleTripListPresenter Class to load the Trip list item.
     */
    void loadTripList();

    /**
     * @brief Interface to call when trip is selected.
     * @param index : mIndex of trip list.
     */
    void loadTripSelected(int index);

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();
}
