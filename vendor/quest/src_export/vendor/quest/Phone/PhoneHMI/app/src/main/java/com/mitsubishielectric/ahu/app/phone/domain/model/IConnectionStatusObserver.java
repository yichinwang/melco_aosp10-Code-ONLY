/**
 * @file      IConnectionStatusObserver.java
 * @brief     Connection status observer interface
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

/**
 * @brief This Interface class is used to handle connection status change.
 */
public interface IConnectionStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief This method will be invoked when a connected device details received
     *        from Phone service.
     */
    void onAudioGatewayStateChanged(DeviceData deviceData);
}
