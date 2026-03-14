/**
 * @file      IProjectionStatusObserver.java
 * @brief     Observer Interface class for handling projection connection status.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief This Interface class is used to handle projection status change.
 */
public interface IProjectionStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to notify the USB device inserted information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    void onUsbDeviceAttached(@NonNull DeviceData deviceData);

    /**
     * @brief Function used to notify the USB device removed information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    void onUsbDeviceDetached(@NonNull DeviceData deviceData);
}
