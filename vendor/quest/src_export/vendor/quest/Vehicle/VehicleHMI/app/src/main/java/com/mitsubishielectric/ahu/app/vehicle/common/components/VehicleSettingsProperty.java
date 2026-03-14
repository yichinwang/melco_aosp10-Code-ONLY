/**
 * @file      VehicleSettingsProperty.java
 * @brief     VehicleSettingsProperty class provides subject used by Vehicle Settings observers.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief VehicleSettingsProperty class provides subject used by Vehicle Settings observers.
 */
public class VehicleSettingsProperty {

    /**
     * List of observers.
     */
    private List<IVehicleSettingsPropertyObserver> mObservers = new ArrayList<>();

    /**
     * Variable denoting Vehicle Settings property data.
     */
    private int mPropertyData;

    /**
     * Variable denoting Vehicle Settings property type.
     */
    private int mPropertyType;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Constructor of class VehicleSettingsProperty.
     * @param propertyType : int
     */
    public VehicleSettingsProperty(int propertyType) {
        TraceLog.entryLog();
        mPropertyType = propertyType;
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to register observers.
     * @param observer : Vehicle Settings property observer.
     */
    public void registerObserver(IVehicleSettingsPropertyObserver observer) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSP_REGISTER_OBSERVER);
        mObservers.add(observer);
    }

    /**
     * @brief Method to unregister observers.
     * @param observer : Vehicle Settings property observer.
     */
    public void unRegisterObserver(IVehicleSettingsPropertyObserver observer) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VSP_UN_REGISTER_OBSERVER);
        TraceLog.entryLog();

        if (mObservers.contains(observer)) {
            mObservers.remove(observer);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Data of observer.
     * @return mPropertyData : Vehicle Settings property data.
     */
    public int getData() {
        return mPropertyData;
    }

    /**
     * @brief Method to set Data of observer.
     * @param data : Vehicle Settings property data.
     */
    public void setData(int data) {
        TraceLog.entryLog();
        mPropertyData = data;
        notifyObservers();

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Data of observer.
     * @param data : Vehicle Settings property data.
     */
    public void setData(int data, int value) {
        TraceLog.entryLog();
        mPropertyData = data;
        mPropertyType = value;
        notifyObservers();
        TraceLog.exitLog();
    }



    /**
     * @brief Method to set Data of observer.
     * @param data : Vehicle Settings property data.
     */
    public void setPropertyData(int data) {
        TraceLog.entryLog();
        mPropertyData = data;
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
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NOTIFY_OBSERVERS,
                new Integer[]{mObservers.size(), mPropertyData, mPropertyType});
        TraceLog.entryLog();
        for (IVehicleSettingsPropertyObserver observer : mObservers) {
            observer.notifySettingsPropertyChange(mPropertyType, mPropertyData);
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
