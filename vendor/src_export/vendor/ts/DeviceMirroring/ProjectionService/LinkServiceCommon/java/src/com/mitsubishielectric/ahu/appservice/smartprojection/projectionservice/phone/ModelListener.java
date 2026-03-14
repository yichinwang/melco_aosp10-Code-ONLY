///////////////////////////////////////////////////////////////////////////////
/// @file    ModelListener.java
/// @brief   ModeController callback main service.
/// @details ModeController callback main service.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-22
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -------------------------------------------------------------------------
/// DATE                           NAME                   DESCRIPTION
/// 2018-06-02                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

/**
 * ModelListener: ModeController callback main service.
 */
public interface ModelListener {
    /**
     * Notifiy ncm name from ModeController.
     *
     * @param device
     *         The current device. See [DeviceMirrorDevice] sheet for details.
     */
    String getNcmIfname(int deviceId);
}
