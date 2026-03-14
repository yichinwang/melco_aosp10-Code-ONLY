/**
 * @file       IControlInterfaceUpdateHandler.java
 * @brief      IControlInterfaceUpdateHandler class to provide the api structure detail to the item update
 *             class ControlInterfaceUpdateHandler.java.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

/**
 * @breif Interface to provide the structure.
 */
public interface IControlInterfaceUpdateHandler {

    /**
     * @breif Method to update the control state changed details to Comfort manager class.
     * @param controlItemId Current control item id.
     * @param pressStatus Current button press status.
     */
    void updateControlItemStatus(int controlItemId, int pressStatus);
}
