/**
 * @file      IVehicleControlsPropertyObserver.java
 * @brief     IVehicleControlsPropertyObserver This class provides observers needed by Vehicle HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

/**
 * @brief ITirePressurePropertyObserver This class provides observers needed by Tire Pressure Alert.
 */
public interface ITirePressurePropertyObserver {

    /**
     * @brief Interface for notify Tire Pressure property change.
     * @param propertyType : Tire Pressure property type.
     * @param data : Vehicle property value.
     */
    void notifyControlsPropertyChange(int propertyType, int data);
}
