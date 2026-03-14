/**
 * @file      IVehicleControlsModelNotify.java
 * @brief     IVehicleControlsModelNotify class provides notify interface definitions of
 *            VehicleControlsModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

/**
 * @brief IVehicleControlsModelNotify class provides notify interface definitions of
 *        VehicleControlsModel class.
 */
public interface IVehicleControlsModelNotify {

    /**
     * @brief Method to update Controls list.
     * @param controlId id of control item to be updated
     */
    void updateControlsList(int controlId);

    void onExternalInputKeyObserved(int notifyValue);
}
