/**
 * @file       IVehicleTripContainerModelNotify.java
 * @brief      IVehicleTripContainerModelNotify class provides notify interface definitions of
 *             VehicleTripContainerModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

/**
 * @brief IVehicleTripContainerModelNotify class provides notify interface definitions of
 *        VehicleTripContainerModel class.
 */
public interface IVehicleTripContainerModelNotify {

    /**
     * @brief Interface to notify when view is changed'
     * @param id : View ID.
     */
    void onViewChanged(int id);

    /**
     * @brief Interface to update view when id is changed'
     * @param id : View ID.
     */
    void updateView(int id);
}
