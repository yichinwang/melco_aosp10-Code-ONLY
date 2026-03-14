///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IPhoneMangerCallback.java
/// @brief   calls back interface.
/// @details PhoneManager calls back to the main service interface.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-14
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-06-14                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;


/**
 * PhoneManager calls back to the main service interface.
 *
 * @author wangxy
 */
public interface IPhoneMangerCallback {

    /**
     * Request result: success.
     */
    public static final int REQUEST_SUCCESS = 0;

    /**
     * Request result: fail.
     */
    public static final int REQUEST_FAIL = -1;

    /**
     * PhoneManager requests screen usage rights.
     *
     * @param screenLevel
     *         screen level
     * @param screenId
     *         screen id
     *
     * @return requests result
     */
    int requestVideoFocus(int screenLevel, int screenId);

    /**
     * PhoneManager requests audio usage rights.
     *
     * @param audioLevel
     *         audio level
     * @param audioId
     *         audio Id
     *
     * @return requests result
     */
    int requestAudioFocus(int audioLevel, int audioId);

    /**
     * PhoneManager requests iap2 Authenticate
     *
     * @param device
     *         the connected device.
     */
    void requestIap2Authenticate(DeviceMirrorDevice device);

    /**
     * Notify the main service connection fail.
     */
    void notifyConnectedFail();

    /**
     * Notify the main service connection successful.
     */
    void notifyConnectedSuccess();

    /**
     * Notify the main service disconnection fail.
     * The main service must disconnect the hardware to ensure that the device is disconnected.
     */
    void notifyDisconnectedFail();
}
