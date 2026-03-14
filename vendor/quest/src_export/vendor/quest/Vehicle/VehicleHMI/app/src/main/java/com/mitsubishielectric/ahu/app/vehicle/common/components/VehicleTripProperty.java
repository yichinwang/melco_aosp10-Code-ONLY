/**
 * @file      VehicleTripProperty.java
 * @brief     VehicleTripProperty class provides subject used by Vehicle observers.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleTripProperty class provides subject used by Vehicle observers.
 */
public class VehicleTripProperty {

    /**
     * List of observers.
     */
    private List<IVehiclePropertyObserver> mObservers = new ArrayList<>();

    /**
     * Variable denoting Vehicle property data.
     */
    private int mPropertyData;

    /**
     * Variable denoting Vehicle property type.
     */
    private int mPropertyType;


    /**
     * @brief Constructor of class VehicleTripProperty
     * @param propertyType : int
     */
    public VehicleTripProperty(int propertyType) {
        mPropertyType = propertyType;
    }

    /**
     * @brief Method to register observers.
     * @param observer : Vehicle property observer.
     */
    public void registerObserver(IVehiclePropertyObserver observer) {
        mObservers.add(observer);
    }

    /**
     * @brief Method to unregister observers.
     * @param observer : Vehicle property observer.
     */
    public void unRegisterObserver(IVehiclePropertyObserver observer) {
        entryLog();

        if (mObservers.contains(observer)) {
            mObservers.remove(observer);
        }

        exitLog();
    }

    /**
     * @brief Method to get property type of observer.
     * @return mPropertyType : Vehicle property type.
     */
    public int getPropertyType() {
        return mPropertyType;
    }

    /**
     * @brief Method to get Data of observer.
     * @return mPropertyData : Vehicle property data.
     */
    public int getData() {
        return mPropertyData;
    }

    /**
     * @brief Method to set Data of observer.
     * @param data : Vehicle property data.
     */
    public void setData(int data) {
        mPropertyData = data;
        notifyObservers();
    }

    /**
     * @brief Method to set Notify observers.
     */
    private void notifyObservers() {
        entryLog();

        for (IVehiclePropertyObserver observer : mObservers) {
            observer.notifyPropertyChange(mPropertyType, mPropertyData);
        }

        exitLog();
    }
}
