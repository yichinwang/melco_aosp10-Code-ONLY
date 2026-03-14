///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkListener.java
/// @brief   The interface of call HMI  .
/// @details The interface of call HMI  .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

/**
 * The interface of call HMI  .
 */

public interface DeviceMirrorListener {

    /**
     * The callback method will be called when status of device is changed.
     *
     * @param linkDevice LinkDevice object.
     * @param linkStatus the status of linkdevice.
     */
    void onStatusChanged(DeviceMirrorDevice linkDevice,
        int linkStatus, int errorCode);

    /**
     * The callback method of request video focus.
     *
     * @param requestType  0 mean show projection video; 1 mean show native screen.
     *
     */
    void onVideoFocusStatusChanged(int requestType);

    /**
     * Event<[Dev:A] Start role switching(Device) >
     * DeviceMirrorManager will call this callback before trying to do USB role switch
     *
     * @param device
     *         The current device. See [DeviceMirrorDevice] sheet for details.
     * @param mode
     *         USB mode 0 : to host mode, 1 : to device mode
     */
    void startingSwitchMode(DeviceMirrorDevice device, int mode);

    /**
     * Event<[Dev:A] Role switch finished (Device) >
     * Notifies the ConnectionManager that the RoleSwitch operation has been successful.
     *
     * @param device
     *         The current device. See [DeviceMirrorDevice] sheet for details.
     * @param result
     *         true: success, false: failure
     */
    void roleSwitchFinished(DeviceMirrorDevice device, boolean result);

    /**
     * Notify < Start reseting USB bus ( Dev:A) >
     * Notify the ConnectionManager that DeviceMirrorManager will reset the USB bus.
     *
     * @param device
     *         The current device. See [DeviceMirrorDevice] sheet for details.
     */
    void startingResetUsbBus(DeviceMirrorDevice device);

    /**
     * Notify < Finish reseting USB bus ( Dev:A) >
     * Notify the ConnectionManager that the resetting of USB bus is finished.
     *
     * @param device
     *         The current device. See [DeviceMirrorDevice] sheet for details.
     */
    void resetUsbFinished(DeviceMirrorDevice device);

    /**
     * Notify < The name of the device is changed >
     * Notify the ConnectionManager that the friendly name of the remote device is changed.
     *
     * @param device
     *         The current device. The updated device name is stored by mDeviceName variable of
     *         DeviceMirrorDevice class.
     *         See [DeviceMirrorDevice] sheet for details.
     */
    void onDeviceNameUpdated(DeviceMirrorDevice device);

    /**
     * Callback of sending CarLife connecting progress.
     *
     * @param progress
     *     The current connecting progress.
     */
    void notifyCarLifeProgressChange(int progress);
}
