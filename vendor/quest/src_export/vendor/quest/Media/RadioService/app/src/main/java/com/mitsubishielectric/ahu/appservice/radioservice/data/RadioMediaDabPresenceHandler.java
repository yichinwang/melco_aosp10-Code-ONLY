/**
 * @file      RadioMediaDabPresenceHandle.java
 * @brief     This is the Handler class for Radio service and Media service communication
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

public class RadioMediaDabPresenceHandler extends Handler {
    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final WeakReference<RadioServiceManager> mRadioServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     *@brief This is the default constructor for RadioDiagEngModeHandler.
     */
    public RadioMediaDabPresenceHandler(RadioServiceManager radioServiceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioServiceManager = new WeakReference<>(radioServiceManager);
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
        RadioServiceManager radioServiceManager = mRadioServiceManager.get();
        if (radioServiceManager != null) {
            int broadcastCount = radioServiceManager.beginRadioMediaDabPresenceBroadcast();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "broadcastCount: "
                    + broadcastCount);
            mLogUtility.info(RadioServiceLogIds.RADIO_MEDIA_DAB_PRESENCE_BROADCAST_COUNT, broadcastCount);
            try {
                for (int index = 0; index < broadcastCount; index++) {
                    if (msg.what == RadioConstants.RadioMediaDiagAidlNotification.NOTIFY_DAB_PRESENCE) {
                        mLogUtility.info(RadioServiceLogIds.RADIO_MEDIA_DAB_PRESENCE);
                        radioServiceManager.getRadioMediaDiagCallbackList().getBroadcastItem(index)
                                .onDabPresenceChange((boolean) msg.obj);
                    } else {
                        mLogUtility.warn(RadioServiceLogIds.RADIO_MEDIA_DIAG_BROADCAST_MESSAGE_NOT_RECOGNISED,
                                "message not recognised");
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
            } finally {
                radioServiceManager.finishRadioMediaDabPresenceBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
