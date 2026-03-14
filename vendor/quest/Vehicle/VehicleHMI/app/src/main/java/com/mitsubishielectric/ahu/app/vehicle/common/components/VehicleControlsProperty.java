/**
 * @file      VehicleControlsProperty.java
 * @brief     VehicleControlsProperty class provides subject used by Vehicle Controls observers.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief VehicleControlsProperty class provides subject used by Vehicle Controls observers.
 */
public class VehicleControlsProperty {

    /**
     * List of observers.
     */
    private List<IVehicleControlsPropertyObserver> mObservers = new ArrayList<>();

    /**
     * Variable denoting Vehicle Controls property data.
     */
    private int mPropertyData;

    /**
     * Variable denoting Vehicle Controls property type.
     */
    private int mPropertyType;

    /**
     * @brief Constructor of class VehicleControlsProperty.
     * @param propertyType : int
     */
    public VehicleControlsProperty(int propertyType) {
        mPropertyType = propertyType;
    }

    /**
     * @brief Method to register observers.
     * @param observer : Vehicle Controls property observer.
     */
    public void registerObserver(IVehicleControlsPropertyObserver observer) {
        mObservers.add(observer);
    }

    /**
     * @brief Method to unregister observers.
     * @param observer : Vehicle Controls property observer.
     */
    public void unRegisterObserver(IVehicleControlsPropertyObserver observer) {
        TraceLog.entryLog();

        if (mObservers.contains(observer)) {
            mObservers.remove(observer);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Data of observer.
     * @return mPropertyData : Vehicle Controls property data.
     */
    public int getData() {
        return mPropertyData;
    }

    /**
     * @brief Method to set Data of observer.
     * @param data : Vehicle Controls property data.
     */
    public void setData(int data) {
        TraceLog.entryLog();
        mPropertyData = data;
        notifyObservers();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Property Type.
     * @return int : returns property type.
     */
    public int getPropertyType() {
        return mPropertyType;
    }

    /**
     * @brief Method to set Notify observers.
     */
    private void notifyObservers() {
        TraceLog.entryLog();

        for (IVehicleControlsPropertyObserver observer : mObservers) {
            TraceLog.log("type: " + mPropertyType + " value: " + mPropertyData);
            observer.notifyControlsPropertyChange(mPropertyType, mPropertyData);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Property Type.
     */
    public void setPropertyType(int propertyType) {
        this.mPropertyType = propertyType;
    }
}
