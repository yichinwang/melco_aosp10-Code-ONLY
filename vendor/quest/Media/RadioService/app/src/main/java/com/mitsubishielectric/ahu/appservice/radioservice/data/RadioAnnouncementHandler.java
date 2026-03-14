/**
 * @file      RadioAnnouncementHandler.java
 * @brief     Class for communicating with the Media HMI.
 *            Provides the announcement events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief Handler class for notifying announcement aidl broadcast from to Media HMI.
 *        This will avoid concurrent notification.
 */
public class RadioAnnouncementHandler extends Handler {

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for RadioAnnouncementHandler.
     */
    RadioAnnouncementHandler(RadioServiceManager radioServiceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioServiceInstance = new WeakReference<>(radioServiceManager);
    }

    /**
     * @brief     This method is called when the sendMessage() method of handler is called.
     * @param     msg : Instance of Message, which contains the information passed
     *            through the callback.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     * @exception IllegalStateException : Throws when this method is not in an appropriate
     *            state for the requested operation.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();
        RadioServiceManager radioServiceManager = mRadioServiceInstance.get();
        if (radioServiceManager != null) {
            int broadcastCount = radioServiceManager.beginAnnouncementBroadcast();
            // HMI needs only one register for announcement. Hence added single loop.
            for (int index = RadioConstants.ZERO_VALUE; index < broadcastCount; index++) {
                try {
                    switch (msg.what) {
                        case RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_RADIO_ANNOUNCEMENT, "onAnnouncement");
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onAnnouncement");
                            radioServiceManager.getAnnouncementCallbackList().getBroadcastItem(index)
                                    .onAnnouncement((AnnouncementInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT_STATUS_BAR:
                            mLogUtility.info(RadioServiceLogIds.RADIO_SRV_HANDLER_NOTIFY_RADIO_ANNOUNCEMENT_STATUS_BAR,
                                    "showAnnouncementStatusBar");
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "showAnnouncementStatusBar");
                            radioServiceManager.getAnnouncementCallbackList().getBroadcastItem(index)
                                    .showAnnouncementStatusBar((AnnouncementInfo) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_MULTI_ANNOUNCEMENT:
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onMultiAnnouncement");
                            radioServiceManager.getAnnouncementCallbackList().getBroadcastItem(index)
                                    .onMultiAnnouncement((List<AnnouncementInfo>) msg.obj);
                            break;

                        case RadioConstants.AIDL_NOTIFY_RADIO_ANNOUNCEMENT_COMPLETE:
                            mLogUtility.info(RadioServiceLogIds
                                    .RADIO_SRV_HANDLER_NOTIFY_RADIO_ANNOUNCEMENT_COMPLETE, "onAnnouncementComplete");
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onAnnouncementComplete");
                            radioServiceManager.getAnnouncementCallbackList().getBroadcastItem(index)
                                    .onAnnouncementComplete();
                            break;
                        case RadioConstants.AIDL_NOTIFY_ANNOUNCEMENT_CHANGE:
                            radioServiceManager.getAnnouncementCallbackList().getBroadcastItem(index)
                                    .onAnnouncementSettingChanged((List<AnnouncementSettingInfo>) msg.obj);
                            break;
                        default:

                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "HandleMessage:message not recognised");

                            break;
                    }

                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                }
            }
            radioServiceManager.finishAnnouncementBroadcast();
        }
        TraceLog.exitLog();
    }
}
