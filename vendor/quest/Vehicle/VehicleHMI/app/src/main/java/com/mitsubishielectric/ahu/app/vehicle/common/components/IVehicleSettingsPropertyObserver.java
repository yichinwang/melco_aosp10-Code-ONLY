/**
 * @file      IVehicleSettingsPropertyObserver.java
 * @brief     IVehicleSettingsPropertyObserver This class provides observers needed by Vehicle HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

/**
 * @brief IVehicleSettingsPropertyObserver This class provides observers needed by Vehicle HMI.
 */
public interface IVehicleSettingsPropertyObserver {

    /**
     * @brief Interface for notify Vehicle Settings property change.
     * @param propertyType : Vehicle property type.
     * @param data : Vehicle property value.
     */
    void notifySettingsPropertyChange(int propertyType, int data);
}
