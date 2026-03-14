/**
 * @file      RadioAnnouncementListener.java
 * @brief     This class contains radio service announcement listener implementation.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioAnnouncementCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for RadioAnnouncementListener class.
 *        RadioAnnouncementListener contains implementations for listening the announcement events from RadioService
 */
public class RadioAnnouncementListener extends IRadioAnnouncementCallback.Stub {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of ServiceEventHandler.
     */
    private ServiceEventHandler mServiceEventHandler;

    /**
     * @brief RadioAnnouncementListener constructor.
     * @param serviceEventHandler : object of ServiceEventHandler.
     */
    public RadioAnnouncementListener(ServiceEventHandler serviceEventHandler) {
        mServiceEventHandler = serviceEventHandler;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Function to get the listener object
     * @return current instance of RadioAnnouncementListener
     */
    public IRadioAnnouncementCallback getRadioAnnouncementListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this;
    }

    /**
     * @brief     This callback is notified when receive a radio announcement.
     * @param     announcementInfo : announcement information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onAnnouncement(AnnouncementInfo announcementInfo) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onAnnouncement");
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_ON_ANNOUNCEMENT, " onAnnouncement");
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_START_ANNOUNCEMENT, announcementInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     This callback is notified when receive a radio announcement in status bar.
     * @param     announcementInfo : announcement information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void showAnnouncementStatusBar(AnnouncementInfo announcementInfo) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "showAnnouncementStatusBar");
        mLogUtility.info(MediaHmiLogIds.RADIO_ON_ANNOUNCEMENT_STATUS_BAR, " showAnnouncementStatusBar");
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_STATUS_BAR, announcementInfo);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     This callback is notified when receive a radio multi announcement.
     * @param     announcements : list of announcement information.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onMultiAnnouncement(List<AnnouncementInfo> announcements) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onMultiAnnouncement");
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_ON_MULTI_ANNOUNCEMENT, " onMultiAnnouncement");
        if (announcements != null && !announcements.isEmpty()) {
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_ADD_PENDING_ANNOUNCEMENT, announcements);
            mServiceEventHandler.sendMessage(msg);
        } else {
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_END_PENDING_ANNOUNCEMENT);
            mServiceEventHandler.sendMessage(msg);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     This callback is notified when receive a announcement complete.
     * @exception RemoteException : remote exception.
     */
    @Override
    public void onAnnouncementComplete() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onAnnouncementComplete");
        mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_ON_ANNOUNCEMENT_COMPLETE, " onAnnouncementComplete");
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_END_ANNOUNCEMENT);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @throws RemoteException : remote exception.
     * @brief This callback is notified when announcement disabled from popup.
     */
    @Override
    public void onAnnouncementSettingChanged(List<AnnouncementSettingInfo> announcementSettingInfoList)
            throws RemoteException {
        TraceLog.entryLog();
        if (announcementSettingInfoList != null) {
            TraceLog.log(MediaConstants.TAG, "type Size = [" + announcementSettingInfoList.size() + "], "
                    + "result = [" + announcementSettingInfoList.toString() + "]");
            mLogUtility.info(DabHmiLogIds.RADIO_EVENT_LISTENER_ON_ANNOUNCEMENT_DISABLED,
                    announcementSettingInfoList.toString());
            Message msg = mServiceEventHandler.obtainMessage(
                    MediaConstants.ServiceEvent.AIDL_NOTIFY_ANNOUNCEMENT_DISABLED, announcementSettingInfoList);
            mServiceEventHandler.sendMessage(msg);
        }
        TraceLog.exitLog();
    }
}
