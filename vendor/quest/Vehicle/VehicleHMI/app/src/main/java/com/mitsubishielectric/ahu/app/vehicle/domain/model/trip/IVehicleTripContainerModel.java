/**
 * @file       IVehicleTripContainerModel.java
 * @brief      IVehicleTripContainerModel class provides notify interface definitions of
 *             VehicleTripContainerModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

/**
 * @brief IVehicleTripContainerModel class provides interface definitions of
 *        VehicleTripContainerModel class.
 */
public interface IVehicleTripContainerModel {

    /**
     * @brief Interface to get the active Trip view.
     */
    int getActiveTripView();

    /**
     * @brief Interface to reset property to main.
     */
    void resetToMain();

    /**
     * @brief Method to update trip details.
     * @param tripId : Trip item id.
     */
    void updateTripShortcutDetails(int tripId);
}
