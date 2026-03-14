/**
 * @file IClimatePropertyObserver.java
 * @brief IClimatePropertyObserver class provides interface for Climate property observers.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

/**
 * @brief IClimatePropertyObserver class provides observers needed by Climate HMI.
 */
public interface IClimatePropertyObserver {

    /**
     * @breif Interface for notify climate property chnage.
     * @param propertyType : Climate property type.
     * @param status : Climate property status.
     */
    void notifyPropertyChange(int propertyType, int status);

}