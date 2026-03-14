/**
 * @file        IConnectionStatusListener.java
 * @brief       Interface class used to communicate  connection status changes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */


package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief This is an interface class used to communicate bt connection status changes.
 */
public interface IBtStatusListener {

    /**
     * @param deviceId : deviceId
     * @brief Function to notify btDevice capabilities change
     */
    void onBtDeviceCapabilitiesChanged(String deviceId);
}
