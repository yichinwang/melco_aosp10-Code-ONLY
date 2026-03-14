/**
 * @file       IVehicleTripDetailContainerModelNotify.java
 * @brief      IVehicleTripDetailContainerModelNotify class provides notify interface definitions of
 *             VehicleTripDetailContainerModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita Nayak
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import java.util.ArrayList;

public interface IVehicleTripDetailContainerModelNotify {

    /**
     * @brief Interface to notify when view is changed'
     * @param tripDetailList : Array List.
     */
    void onTripPropertyChanged(ArrayList<TripItem> tripDetailList);

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     * @param externalInputKeyValue : external Input Key Value
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);
}
