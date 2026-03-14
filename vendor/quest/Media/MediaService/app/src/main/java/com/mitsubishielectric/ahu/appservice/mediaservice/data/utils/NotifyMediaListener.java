/**
 * @file        NotifyMediaListener.java
 * @brief       This class is used to communicate between INotifyMedia and MediaPhoneServiceManager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyMedia;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for NotifyMediaListener class.
 *          This class is used to communicate between INotifyMedia and MediaPhoneServiceManager.
 */
public class NotifyMediaListener extends INotifyMedia.Stub {

    /**
     * Variable to notify siri status listener.
     */
    private MediaPhoneServiceManager.NotifySiriStatusListener mSiriStatusListener;

    /**
     * @brief Consruncor for {@link NotifyMediaListener}
     * @param siriStatusListener : siri status change listener.
     */
    public NotifyMediaListener(MediaPhoneServiceManager.NotifySiriStatusListener siriStatusListener) {
        mSiriStatusListener = siriStatusListener;
    }

    @Override
    public void notifyPhoneDataDownloadStateChanged(String deviceId, int downloadState) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the siri status to media
     * @param siriStatus : Represents the siri status.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void notifySiriStatusToMedia(String siriStatus, String deviceId) throws RemoteException {
        TraceLog.entryLog();
        mSiriStatusListener.onNotifySiriStatus(siriStatus, deviceId);
        TraceLog.exitLog();
    }
}
