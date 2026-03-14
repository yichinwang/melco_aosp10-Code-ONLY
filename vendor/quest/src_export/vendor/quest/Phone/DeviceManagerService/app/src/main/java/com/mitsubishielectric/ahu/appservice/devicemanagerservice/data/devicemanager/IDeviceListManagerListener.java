/**
 * @file        IDeviceListManagerListener.java
 * @brief       Interface used to communicate DeviceInfoHandler to DeviceListManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A v
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

/**
 * @brief Interface used to communicate DeviceInfoHandler to DeviceListManager
 */
public interface IDeviceListManagerListener {

    /**
     * @brief Method to get device list from HU.
     */
    void getBondedDeviceListFromHu();
}
