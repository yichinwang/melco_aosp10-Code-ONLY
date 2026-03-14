package com.mitsubishielectric.ahu.app.climate.domain.model;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;

import java.util.List;

/**
 * @breif Interface class for the data changed.*/
public interface IHvacServiceInitialState {
    /**
     * @breif Method to update the initial state.
     */
    void updateAvailabilityState() throws RemoteException;

    /**
     * @brief Method to collect the current state of all the property and
     *        update in the hmi.
     */
    void updateCurrentStatus(List<ClimateProperty> propertyList) throws RemoteException;
}
