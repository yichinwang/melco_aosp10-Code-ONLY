/**
 * @file       IVehicleTripDetailContainerModel.java
 * @brief      IVehicleTripDetailContainerModel class provides notify interface definitions of
 *             VehicleTripDetailContainerModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita Nayak
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import android.os.RemoteException;

import java.util.ArrayList;

/**
 * @brief IVehicleTripDetailContainerModel class provides notify interface definitions of
 *        VehicleTripDetailContainerModel class.
 */
public interface IVehicleTripDetailContainerModel {

    /**
     * Interface to get trip details list.
     * @return ArrayList - TripDetailItem : List of trip detail.
     */
    ArrayList<TripItem> getTripDetails() throws RemoteException;

    /**
     * @brief Interface to update trip view.
     * @param tripView : View ID.
     */
    void updateTripView(int tripView);

    /**
     * @brief Interface to get Trip ID.
     * @return int : Trip ID.
     */
    int getActiveTripId();

    /**
     * @brief Interface to reset Trip short click.
     */
    void resetTripShortClick();

    /**
     * Interface to get reset trip detail list.
     */
    void resetTripDetails();
}
