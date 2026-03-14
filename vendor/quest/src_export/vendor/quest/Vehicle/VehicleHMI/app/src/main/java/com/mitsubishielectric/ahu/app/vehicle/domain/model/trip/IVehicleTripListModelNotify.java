/**
 * @file       IVehicleTripDetailModelNotify.java
 * @brief      IVehicleTripDetailModelNotify class provides notify interface definitions of
 *             VehicleTripDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

/**
 * @brief IVehicleTripDetailModelNotify class provides notify interface definitions of
 *        VehicleTripDetailModel class.
 */
public interface IVehicleTripListModelNotify {
    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     * @param externalInputKeyValue : external Input Key Value
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);
}
