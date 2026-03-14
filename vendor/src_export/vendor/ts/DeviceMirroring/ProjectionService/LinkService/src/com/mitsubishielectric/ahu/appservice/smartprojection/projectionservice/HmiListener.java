///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    HmiListener.java
/// @brief   The interface of call LinkCallback.
/// @details The interface of call LinkCallback.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.LinkDeviceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;

/**
 * The interface of call HMI  .
 */

public interface HmiListener {

    /**
     * The callback method will be called when status of device is changed.
     *
     * @param linkDevice LinkDevice object.
     * @param linkStatus the status of linkdevice.
     * @param errorCode  errorCode of link status.
     */
    public void onStatusChanged(DeviceMirrorDevice linkDevice,
        DeviceMirrorConst.DeviceMirrorStatus linkStatus, DeviceMirrorConst.LinkErrorCode errorCode);

    /**
     * The callback method of request video focus.
     *
     * @param requestType  0 mean show projection video; 1 mean show native screen.
     *
     */
    public void onVideoFocusStatusChanged(int requestType);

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
     * Called by platform for notifying Media Status change.
     */
    public void notifyMediaStatusChange(ProjectionMediaStatus mediaStatus);

    /**
     * Called by platform for notifying media metadata change.
     */
    public void notifyMediaMetadataChange(ProjectionMediaMetadata mediaMetadata);

    /**
     * Callback when the music progress of AA/CP playback changes.
     *
     * @param progress
     *            The current playback progress of the music (unit: ms).
     */
    void notifyMediaProgressChange(int progress);

    /**
     * Callback of sending CarLife connecting progress.
     *
     * @param progress
     *     The current connecting progress.
     */
    void notifyCarLifeProgressChange(int progress);

    /**
     * Notification callback when phone state changes.
     *
     * @param callId
     *            call id
     * @param status
     *            phone status
     */
    void notifyPhoneStatusChanged(int callId, DeviceMirrorConst.PhoneStatus status);

    /**
     * Notification callback phone's name.
     *
     * @param callId
     *            call id
     * @param name
     *            phone's name
     */
    void notifyPhoneName(int callId, String name);

    /**
     * Notify phone's number.
     *
     * @param callId
     *            call id
     * @param num
     *            Notify phone's number.
     */
    void notifyPhoneNumber(int callId, String num);

    /**
     * Notify call time.
     *
     * @param callId
     *            call id
     * @param seconds
     *            call time.
     */
    void notifyPhoneCallTime(int callId, long seconds);

    /**
     * Notify mute status.
     *
     * @param status
     *            mute status.
     */
    void notifyPhoneMuteStatus(int status);

    /**
     * Notify show connect status toast.
     *
     * @param device
     *         The current device. See [DeviceMirrorDevice] sheet for details.
     * @param text
     *         ttoast content.
     */
    void notifyShowToast(DeviceMirrorDevice device, String text);
}
