/**
 * @file       EngModeProperty.java
 * @brief      EngModeProperty class provides subject used by EngineeringMode observers.
 *             and broadcast the changes to all observer classes.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief EngModeProperty class provides subject used by Engineering observers.
 */
public class EngModeProperty {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;
    /**
     * List of observers.
     */
    private List<IEngModePropertyObserver> mObservers = new ArrayList<>();

    /**
     * Variable denoting profile property data.
     */
    private int mPropertyData;

    /**
     * Variable denoting profile property type.
     */
    private int mPropertyType;

    /**
     * @brief Constructor of class EngModeProperty.
     * @param propertyType : Property type.
     */
    public EngModeProperty(int propertyType) {
        mPropertyType = propertyType;
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to register observers.
     * @param observer : Instance of IEngModePropertyObserver.
     * @return boolean : returns status of registerObserver.
     */
    public boolean registerObserver(IEngModePropertyObserver observer) {
        boolean status;
        if (!mObservers.contains(observer)) {
            mObservers.add(observer);
            status = true;
        } else {
            mLogerInstance.debug(EngModeLogIds
                            .ENG_MODE_ENGMODEPROPERTY_REGISTER_OBSERVER_ALREADY_PRESENT);
            status = false;
        }
        return status;
    }

    /**
     * @brief Method to unregister observers.
     * @param observer : Instance of IEngModePropertyObserver.
     * @return boolean : returns status of unRegisterObserver
     */
    public boolean unRegisterObserver(IEngModePropertyObserver observer) {
        TraceLog.entryLog();
        boolean status;
        if (mObservers.contains(observer)) {
            mObservers.remove(observer);
            status = true;
        } else {
            mLogerInstance.debug(EngModeLogIds
                            .ENG_MODE_ENGMODEPROPERTY_UNREGISTER_OBSERVER_NOT_PRESENT);
            status = false;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get Data of observer.
     * @return int : Data of corresponding property.
     */
    public int getPropertyData() {
        return mPropertyData;
    }

    /**
     * @brief Method to set Data of observer.
     * @param data : Engineering property data.
     */
    public void setPropertyData(int data) {
        mPropertyData = data;
        notifyObservers();
    }

    /**
     * @brief Method to get property type of observer.
     * @return int : Engineering Mode property type.
     */
    public int getPropertyType() {
        return mPropertyType;
    }

    /**
     * @brief Method to set Property Type.
     * @param propertyType : Engineering property type.
     */
    public void setPropertyType(int propertyType) {
        this.mPropertyType = propertyType;
    }

    /**
     * @brief Method to set notify observers.
     */
    private void notifyObservers() {
        TraceLog.entryLog();
        for (IEngModePropertyObserver observer : mObservers) {
            observer.notifyPropertyChange(mPropertyType, mPropertyData);
        }
        TraceLog.exitLog();
    }

}