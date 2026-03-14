package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;

import java.util.List;

/**
 * @breif Interface class for the data changed.*/
public interface IComfortServiceInitialState {

    /**
     * @breif Method to collect the initial available status of the
     *       feature.
     */
    void updateAvailabilityState() throws RemoteException;

    /**
     * @breif Method to update the current state of the feature.
     * @param propertyList Property list.
     */
    void updateCurrentState(List<ClimateProperty> propertyList) throws RemoteException;

}
