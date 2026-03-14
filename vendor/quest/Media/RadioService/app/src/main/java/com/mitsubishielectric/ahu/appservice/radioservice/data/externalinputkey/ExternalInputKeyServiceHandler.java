/**
 * @file      ExternalInputKeyServiceHandler.java
 * @brief     Class for communicating with the Media HMI.
 *            Provides the external input key events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for notifying aidl broadcast from to Media HMI.
 *        This will avoid concurrent notification.
 */
public class ExternalInputKeyServiceHandler extends Handler {

    /**
     * @brief Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private final WeakReference<ExternalInputKeyServiceManager> mExternalInputKeyService;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for ExternalInputKeyServiceHandler.
     */
    ExternalInputKeyServiceHandler(ExternalInputKeyServiceManager externalInputKeyServiceManager) {
        mExternalInputKeyService = new WeakReference<>(externalInputKeyServiceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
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

        ExternalInputKeyServiceManager extInputKeyServiceManager = mExternalInputKeyService.get();
        if (extInputKeyServiceManager != null) {
            int broadcastCount = extInputKeyServiceManager.beginBroadcast();

            for (int index = RadioConstants.ZERO_VALUE; index < broadcastCount; index++) {
                try {
                    switch (msg.what) {

                        case RadioConstants.ExtInputKeyAidlNotification.PRESET_ADVANCE_PRESS:
                            extInputKeyServiceManager.getExternalInputKeyCallbackList()
                                    .getBroadcastItem(index).onPresetHardKeyPress((int) msg.obj);
                            break;

                        case RadioConstants.ExtInputKeyAidlNotification.SCREEN_ON_OFF:
                            extInputKeyServiceManager.getExternalInputKeyCallbackList()
                                    .getBroadcastItem(index).onScreenOnOFF((boolean) msg.obj);
                            break;

                        default:
                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "HandleMessage:message not recognised ");
                            break;
                    }

                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                }
            }
            extInputKeyServiceManager.finishBroadcast();
        }
        TraceLog.exitLog();
    }
}
