/**
 * @file ClimateProperty.java
 * @brief ClimateProperty class provides subject used by Climate observers.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import static com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants.INVALID_VALUE;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief ClimateProperty class provides subject used by Climate observers.
 */
public class ClimateProperty {

    /**
     * sLockObj is an instance of Object.
     */
    private static Object sLockObj = new Object();

    /**
     * List of observers.
     */
    private List<IClimatePropertyObserver> mObservers = new CopyOnWriteArrayList<>();

    /**
     * Variable denoting climate property data.
     */
    private int mPropertyStatus;

    /**
     * Variable denoting climate property type.
     */
    private int mPropertyType;

    /**
     * Feature availability,
     */
    private boolean mAvailability;

    /**
     * Variable denoting climate type/zone.
     */
    private int mType;

    /**
     * @brief Constructor of class ClimateProperty.
     * @param propertyType  Property type.
     * @param type Type/Zone of Climate property.
     */
    public ClimateProperty(int propertyType, int type) {
        mPropertyType = propertyType;
        mType = type;
    }

    /**
     * @brief Constructor of class ClimateProperty
     * @param propertyType observer type.
     */
    public ClimateProperty(int propertyType) {
        mPropertyType = propertyType;
        mType = INVALID_VALUE;
    }

    /**
     * @brief Method to register observers.
     * @param observer Current observer to register.
     */
    public void registerObserver(IClimatePropertyObserver observer) {
        mObservers.add(observer);
    }

    /**
     * @brief Method to unregister observers.
     * @param observer given observer to unregister.
     */
    public void unRegisterObserver(IClimatePropertyObserver observer) {
        TraceLog.entryLog();
        mObservers.remove(observer);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set the availability of the feature.
     * @param isAvailable Feature is available or not.
     */
    public void setAvailability(boolean isAvailable) {
        mAvailability = isAvailable;
    }

    /**
     * @breif Method to get the feature availability.
     * @return boolean flag as available or not.
     */
    public boolean getAvailability() {
        return mAvailability;
    }

    /**
     * @brief Method to get the property type*/
    public int getPropertyType() {
        return mPropertyType;
    }

    /**
     * @brief Method to get Data of observer.
     * @return mPropertyStatus
     */
    public int getData() {
        return mPropertyStatus;
    }

    /**
     * @brief Method to set Data of observer.
     * @param status Climate property status.
     */
    public void setData(int status) {
        mPropertyStatus = status;
        notifyObservers();
    }

    /**
     * @brief Method to set Data of observer.
     * @param status Climate property status.
     */
    public void setData(int status, boolean isAvailable) {
        mPropertyStatus = status;
        mAvailability = isAvailable;
        notifyObservers();
    }

    /**
     * @brief Method to set Notify observers.
     */
    private void notifyObservers() {
        TraceLog.entryLog();
        Iterator<IClimatePropertyObserver> iter = mObservers.iterator();
        while (iter.hasNext()) {
            IClimatePropertyObserver observer = iter.next();
            observer.notifyPropertyChange(mPropertyType, mPropertyStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handel the equals method.
     * @param obj Current input ClimateProperty object.
     * @return Equals or not (Boolean)
     */
    @Override
    public boolean equals(Object obj) {
        boolean isEqual = false;
        if (obj != null) {
            if (this.getClass() == obj.getClass()) {
                ClimateProperty input = (ClimateProperty) obj;
                isEqual = input.getPropertyType() == this.getPropertyType();
            }
        }
        return isEqual;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }


}
