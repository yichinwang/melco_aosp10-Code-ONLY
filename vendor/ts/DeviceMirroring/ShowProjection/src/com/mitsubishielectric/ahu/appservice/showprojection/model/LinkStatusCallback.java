/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    LinkStatusCallback.java
/// @brief   LinkStatusCallback.
/// @details LinkStatusCallback.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection.model;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

/**
 * Callback of link status.
 */
public interface LinkStatusCallback {

    /**
     * Init LinkManager.
     *
     * @param linkDevice current device.
     * @param linkStatus current link status.
     * @param errorCode error code of link result.
     */
    void onStatusChanged(DeviceMirrorDevice linkDevice, int linkStatus,int errorCode);

    /**
     * Init LinkManager.
     *
     * @param linkDevice current device.
     * @param linkDeviceEvent current event.
     * @param data link data.
     */
    void onLinkDeviceEvent(DeviceMirrorDevice linkDevice,
            DeviceMirrorConst.LinkDeviceEvent linkDeviceEvent, Object data);

    /**
     * The callback method of request video focus.
     *
     * @param requestType  0 mean show projection video; 1 mean show native screen.
     *
     */
    void onVideoFocusStatusChanged(int requestType);

}
