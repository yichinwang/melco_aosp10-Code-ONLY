/**
 * @file      IVehicleControlsPropertyObserver.java
 * @brief     IVehicleControlsPropertyObserver This class provides observers needed by Vehicle HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

/**
 * @brief IVehicleControlsPropertyObserver This class provides observers needed by Vehicle HMI.
 */
public interface IVehicleControlsPropertyObserver {

    /**
     * @brief Interface for notify Vehicle Controls property change.
     * @param propertyType : Vehicle property type.
     * @param data : Vehicle property value.
     */
    void notifyControlsPropertyChange(int propertyType, int data);
}
