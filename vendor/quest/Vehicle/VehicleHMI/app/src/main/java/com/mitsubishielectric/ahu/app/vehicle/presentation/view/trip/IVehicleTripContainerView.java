/**
 * @file       IVehicleTripContainerView.java
 * @brief      This Class provides Interface details of VehicleTripContainerFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

/**
 * @brief This Class provides Interface details of VehicleTripContainerFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        VehicleTripContainerFragment Class.
 */
public interface IVehicleTripContainerView {

    /**
     * @brief Interface to update the trip view.
     *        Interface provided by VehicleTripContainerFragment Class to switch the trip view
     *        to VehicleTripDetailFragment.
     */
    void updateTripDetailsView();

    /**
     * @brief Interface to update the trip view.
     *        Interface provided by VehicleTripContainerFragment Class to switch the trip view
     *        to VehicleTripListFragment.
     */
    void updateTripListView();

}
