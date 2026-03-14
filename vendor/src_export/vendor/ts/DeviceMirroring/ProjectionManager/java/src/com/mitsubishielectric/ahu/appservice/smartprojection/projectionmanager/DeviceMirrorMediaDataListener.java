///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DeviceMirrorMediaDataListener.java
/// @brief   this listerner for projection music media data changed
///                 to notify HMI.
/// @details  this listerner for projection music media data changed
///                    to notify HMI.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-12-01
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-12-01                  xiaoyu-wang                Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.MusicStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MediaMetadata;

/**
 * this listerner for projection music media data changed to notify HMI.
 *
 */
public interface DeviceMirrorMediaDataListener {

    /**
     * Notification callback when playing a music state changes.
     *
     * @param status
     *            music staic
     */
    void onMusicStatusChanged(MusicStatus status);

    /**
     * Notification callback when playing the media data of music changes.
     *
     * @param metadata
     *            Media data
     */
    void onMediaMetadataChange(MediaMetadata metadata);

    /**
     * Callback when the music progress of AA/CP playback changes.
     *
     * @param progress
     *            The current playback progress of the music (unit: ms).
     */
    void onMediaProgressChange(int progress);

}