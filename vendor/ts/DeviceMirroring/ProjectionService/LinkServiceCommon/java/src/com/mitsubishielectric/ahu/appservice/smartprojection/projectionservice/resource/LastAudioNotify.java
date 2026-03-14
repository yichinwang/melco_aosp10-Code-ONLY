/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    LastAudioNotify.java
/// @brief   LastAudioNotify.
/// @details LastAudioNotify.
/// @version 1.0
/// @author  zhangshuo
/// @date    2023-01-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2023-01-13               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource;

/**
 * Notify Projection Application focus and state had been changed.
 */
public interface LastAudioNotify {
    /**
     * if last Audio id is AA/CP/CL, send "no device" to IPC.
     *
     */
    public void lastAudioMirrorId(ResourceConst.AudioId sourceId);
}