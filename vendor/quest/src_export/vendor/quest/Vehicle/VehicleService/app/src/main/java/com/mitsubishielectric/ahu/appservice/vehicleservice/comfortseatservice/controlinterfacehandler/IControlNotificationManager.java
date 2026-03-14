/**
 * @file       IControlNotificationManager.java
 * @brief      IControlNotificationManager interface class to provide the data register structure to
 *             the class ControlCurrentStatus.java.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlListener;

/**
 * @brief Class to provide the register structure to the class.
 */
interface IControlNotificationManager {

    /**
     * @brief Method to register the listener.
     * @param listener Current listener reference.
     */
    void registerListener(IComfortControlListener listener);

    /**
     * @brief Method to remove the listener.
     * @param listener Current listener reference.
     */
    void unRegisterListener(IComfortControlListener listener);
}
