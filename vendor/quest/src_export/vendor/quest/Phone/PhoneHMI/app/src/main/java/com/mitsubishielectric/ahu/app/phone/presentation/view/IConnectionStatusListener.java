/**
 * @file        IConnectionStatusListener.java
 * @brief       Interface class used to communicate  connection status changes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */


package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief This is an interface class used to communicate  connection status changes.
 */
public interface IConnectionStatusListener {

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    default void onHfpConnectionStatusChanged(String deviceId, int hfpStatus) {
        //Default
    }

    /**
     * @brief This method will be invoked when a device data status change is received
     *        from Phone service.
     * @param deviceData : Instance of DeviceData.
     */
    default void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Default
    }

    /**
     * @brief Method to notify screen off status changed.
     * @param screenOffStatus : screen off status.
     */
    default void notifyScreenOffStatusChanged(int screenOffStatus) {
        //Default
    }
}
