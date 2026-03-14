/**
 * @file       IVehicleTripListModel.java
 * @brief      IVehicleTripListModel class provides notify interface definitions of
 *             VehicleTripListModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import android.os.RemoteException;

import java.util.List;

/**
 * @brief IVehicleTripListModel class provides notify interface definitions of
 *        VehicleTripListModel class.
 */
public interface IVehicleTripListModel {

    /**
     * @brief Interface to get the trip list.
     * @return List - Integer : Trip Id list.
     */
    List<Integer> getTripList() throws RemoteException;

    /**
     * @brief Interface to update trip details.
     * @param index : Trip item mIndex.
     */
    void updateTripDetails(int index);

}
