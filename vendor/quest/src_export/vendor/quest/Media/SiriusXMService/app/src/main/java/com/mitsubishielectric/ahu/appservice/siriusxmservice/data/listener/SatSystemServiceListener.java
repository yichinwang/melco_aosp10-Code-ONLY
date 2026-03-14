/**
 * @file      SatSystemServiceListener.java
 * @brief     This is the stub class for callbacks from Siriusxm Framework SatSystemService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anisha
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.EQUAL;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.AudioHapStatus;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.IvsmAudioPlayStatusEvent;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;


/**
 * @brief Callbacks from Siriusxm Framework SatSystemService.
 */
public class SatSystemServiceListener extends IServiceListener {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * Member variable for keeping the instance of IServiceListenerWeakPtr.
     */
    private IServiceListenerWeakPtr mWeakPtr;

    /**
     * @brief This is the default constructor for SatSystemServiceListener.
     */
    public SatSystemServiceListener(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method notified when on service state update is happened.
     * @param state :The state of the service.
     */
    @Override
    public void onServiceStateUpdate(ServiceState state) {
        TraceLog.entryLog();
        String serviceState = state.toString();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "SatSystemServiceListener onServiceStateUpdate " + serviceState);
        mLogUtility.info(SiriusServiceLogIds.SAT_SYSTEM_SERVICE_LISTENER_SERVICE_UPDATED,
                serviceState);
        TraceLog.exitLog();
    }

    /**
     * @brief This method triggered for service events from emma for SatSystemService.
     * @param event : Service event of the updated content.
     */
    @Override
    public void onUpdate(ServiceEvent event) {
        TraceLog.entryLog();
        if (event != null) {
            String eventName = event.getName();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "event name: " + eventName);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "verify event.isNull " + event.isNull());
            mLogUtility.info(SiriusServiceLogIds.SAT_SYSTEM_SERVICE_LISTENER_SERVICE_ON_UPDATE,
                    eventName);
            if (IvsmAudioPlayStatusEvent.compare(event) == EQUAL) {
                handleIvsmAudioPlayCompleteEvent(IvsmAudioPlayStatusEvent.typeCast(event));
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Event unhandled " + eventName);
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Event is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the ivsm audio play complete event.
     * @param event : Ivsm Audio Play Status Event.
     */
    private void handleIvsmAudioPlayCompleteEvent(IvsmAudioPlayStatusEvent event) {
        TraceLog.entryLog();
        AudioHapStatus audioStatus = event.getData();
        if (audioStatus != null && (audioStatus == AudioHapStatus.Complete)) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "handleIvsmAudioPlayCompleteEvent ");
            mLogUtility.info(SiriusServiceLogIds.SAT_SYSTEM_SERVICE_LISTENER_HANDLE_IVSM_AUDIO_PLAY_COMPLETE_EVENT);
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .onNotifyIvsmAudioPlayCompleteEvent();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Ivsm audio play status is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method registering SatSystemService listener.
     */
    public void registerListener() {
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!satSystemService.addServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in registerListener";
        } else {
            message = "Successful registerListener";
        }
        mLogUtility.info(SiriusServiceLogIds.SAT_SYSTEM_SERVICE_LISTENER_SERVICE_REGISTER_LISTENER, message);
    }

    /**
     * @brief This method removes SatSystemService listener.
     */
    public void removeListener() {
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!satSystemService.removeServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in removeListener";
        } else {
            message = "Successful removeListener";
        }
        mLogUtility.info(SiriusServiceLogIds.SAT_SYSTEM_SERVICE_LISTENER_SERVICE_REMOVE_LISTENER, message);
    }
}