/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    subDisplayManager.java
/// @brief   subDisplayManager.
/// @details Send media and navigation information to dashboard.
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

import java.util.ArrayList;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.MediaNotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.PhoneNotificationController;

/**
 * Send media and navigation information to dashboard.
 */
public class SubDisplayManager {
    private static final String TAG = SubDisplayManager.class.getSimpleName();

    private SubDisplayCallback mSubDisplayCallback;

    private SubDisplayManager() {

    }

    private static class SubDisplayManagerHolder {
        private static final SubDisplayManager INSTANCE = new SubDisplayManager();
    }

    public static final SubDisplayManager getInstance() {
        return SubDisplayManagerHolder.INSTANCE;
    }

    /**
     * Called by projection application for sending status of navigation.
     *
     * @param naviStatus  status of navigation.
     */
    public void updateNaviStatus(int naviStatus) {
    }

    /**
     * Called by projection application for sending status of media.
     *
     * @param mediaStatus  status of media.
     */
    public void updateMediaStatus(ProjectionMediaStatus mediaStatus) {
        MediaNotificationController.getInstance().updateMediaStatus(mediaStatus);
        if (mSubDisplayCallback != null) {
            mSubDisplayCallback.notifyMediaStatusChange(mediaStatus);
        }
    }

    /**
     * Called by projection application for sending status of phone.
     *
     * @param phoneStatusList  status of phone.
     */
    public void updatePhoneStatus(ArrayList<ProjectionPhoneStatus> phoneStatusList) {
        PhoneNotificationController.getInstance().updatePhoneStatus(phoneStatusList);
    }

    /**
     * Called by projection application for notifying media metadata change.
     *
     */
    public void notifyMediaMetadataChange(ProjectionMediaMetadata mediaMetadata) {
        MediaNotificationController.getInstance().updateMediaMetadata(mediaMetadata);
        if (mSubDisplayCallback != null) {
            mSubDisplayCallback.notifyMediaMetadataChange(mediaMetadata);
        }
    }

    /**
     * The method of regist SubDisplayCallback.
     *
     * @param subDisplayCallback Callback for platform.
     */
    public void registSubDisplayCallback(SubDisplayCallback subDisplayCallback) {
        mSubDisplayCallback = subDisplayCallback;
    }

    /**
     * Get media metadata through SubDisplayCallback.
     * Called by platform.
     *
     * @return mediaMetadata media metadata.
     */
    public ProjectionMediaMetadata getMediaMetadata() {
        ProjectionMediaMetadata mediaMetadata = null;
        if (mSubDisplayCallback != null) {
            mediaMetadata = mSubDisplayCallback.getMediaMetadata();
        }
        return mediaMetadata;
    }

    /**
     * Callback when the music progress of AA/CP playback changes.
     *
     * @param progress
     *            The current playback progress of the music (unit: ms).
     */
    public void notifyMediaProgressChange(int progress) {
        if (mSubDisplayCallback != null) {
            mSubDisplayCallback.notifyMediaProgressChange(progress);
        }
    }
}
