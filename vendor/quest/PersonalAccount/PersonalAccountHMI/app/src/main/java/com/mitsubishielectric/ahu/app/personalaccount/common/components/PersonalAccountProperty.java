/**
 * @file        PersonalAccountProperty.java
 * @brief       PersonalAccountProperty class provides subject used by Profile observers.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.components;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief PersonalAccountProperty class provides subject used by Profile observers.
 */
public class PersonalAccountProperty {

    /**
     * List of observers.
     */
    private List<IPersonalAccountPropertyObserver> mObservers = null;

    /**
     * Variable denoting profile property data.
     */
    private int mPropertyData;

    /**
     * Variable denoting profile property type.
     */
    private int mPropertyType;

    /**
     * @brief default constructor for PersonalAccountProperty
     */
    public PersonalAccountProperty() {
        //Do nothing
    }

    /**
     * @brief Constructor of class PersonalAccountProperty.
     * @param propertyType : Property type.
     */
    public PersonalAccountProperty(int propertyType) {
        mPropertyType = propertyType;
        mObservers = new ArrayList<>();
        mObservers.clear();
    }

    /**
     * @brief Method to register observers.
     * @param observer : Instance of IPersonalAccountPropertyObserver.
     * @return boolean : Status.
     */
    public boolean registerObserver(IPersonalAccountPropertyObserver observer) {
        boolean status;
        if (!mObservers.contains(observer)) {
            mObservers.add(observer);
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief Method to unregister observers.
     * @param observer : Instance of IPersonalAccountPropertyObserver.
     * @return boolean : Status.
     */
    public boolean unRegisterObserver(IPersonalAccountPropertyObserver observer) {
        boolean status;
        if (mObservers.contains(observer)) {
            mObservers.remove(observer);
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief Method to get Data of observer.
     * @return int : Data of corresponding property.
     */
    public int getData() {
        return mPropertyData;
    }

    /**
     * @brief Method to set Data of observer.
     * @param data : Profile property data.
     */
    public void setData(int data) {
        mPropertyData = data;
        notifyObservers();
    }

    /**
     * @brief Method to set Notify observers.
     */
    private void notifyObservers() {
        //Fix for CACDF-32291. ConcurrentModificationException handled for observers list iteration happens
        for (Iterator<IPersonalAccountPropertyObserver> iterator = mObservers.iterator(); iterator.hasNext(); ) {
            IPersonalAccountPropertyObserver value = iterator.next();
            if (value != null) {
                value.notifyPropertyChange(mPropertyType, mPropertyData);
            }
        }
    }
}
