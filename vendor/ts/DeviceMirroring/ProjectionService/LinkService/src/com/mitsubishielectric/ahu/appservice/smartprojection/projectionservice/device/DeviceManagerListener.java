///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DeviceManagerListener.java
/// @brief   The interface of callback DeviceManager object
/// @details The interface of callback DeviceManager object.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-06
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-06                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

/**
 * The interface of callback DeviceManager object.
 */
public interface DeviceManagerListener {

    /**
     * The callback method .
     * @param linkDevice LinkDevice object.
     * @param linkStatus LinkConst.LinkStatus object.
     */
    public void onStatusChanged(DeviceMirrorDevice linkDevice,
        DeviceMirrorConst.DeviceMirrorStatus linkStatus, DeviceMirrorConst.LinkErrorCode errorCode);
}
