/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    SubDisplayCallback.java
/// @brief   SubDisplayCallback.
/// @details Get media information from phone.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-19
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-19               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay;

/**
 * Get media information from phone.
 */
public interface SubDisplayCallback {

    /**
     * Called by platform for getting media metadata.
     *
     * @return ProjectionMediaMetadata media metadata.
     */
    public ProjectionMediaMetadata getMediaMetadata();

    /**
     * Called by platform for notifying Media Status change.
     */
    public void notifyMediaStatusChange(ProjectionMediaStatus mediaStatus);

    /**
     * Called by platform for notifying media metadata change.
     *
     */
    public void notifyMediaMetadataChange(ProjectionMediaMetadata mediaMetadata);

    /**
     * Callback when the music progress of AA/CP playback changes.
     *
     * @param progress
     *            The current playback progress of the music (unit: ms).
     */
    void notifyMediaProgressChange(int progress);
}
