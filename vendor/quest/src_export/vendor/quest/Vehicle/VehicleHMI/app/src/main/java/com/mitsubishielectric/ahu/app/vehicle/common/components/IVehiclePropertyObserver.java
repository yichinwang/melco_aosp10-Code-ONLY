/**
 * @file      IVehiclePropertyObserver.java
 * @brief     IVehiclePropertyObserver class provides interface for Vehicle property observers.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

/**
 * @brief IVehiclePropertyObserver class provides observers needed by Vehicle HMI.
 */
public interface IVehiclePropertyObserver {

    /**
     * @brief Interface for notify Vehicle property change.
     * @param propertyType : Vehicle property type.
     * @param data : Vehicle property value.
     */
    void notifyPropertyChange(int propertyType, int data);
}
