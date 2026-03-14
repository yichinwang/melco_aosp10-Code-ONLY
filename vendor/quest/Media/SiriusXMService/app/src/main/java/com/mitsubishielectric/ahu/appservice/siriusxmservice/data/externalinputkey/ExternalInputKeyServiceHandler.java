/**
 * @file      ExternalInputKeyServiceHandler.java
 * @brief     Class for communicating with the Media HMI.
 *            Provides the external input key events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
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
        super(Looper.getMainLooper());
        mExternalInputKeyService = new WeakReference<>(externalInputKeyServiceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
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
            mLogUtility.info(SiriusServiceLogIds.SXM_EXTERNAL_BROADCAST_COUNT, broadcastCount);
            try {
                mLogUtility.info(SiriusServiceLogIds.EXTERNAL_INPUT_KEY_SRV_HANDLER_PRESET_HANDLE_MESSAGE,
                        "Message: " + msg.what);
                for (int index = 0; index < broadcastCount; index++) {
                    switch (msg.what) {

                        case SiriusxmConstants.ExtInputKeyAidlNotification.PRESET_ADVANCE_PRESS:
                            extInputKeyServiceManager.getExternalInputKeyCallbackList()
                                    .getBroadcastItem(index).onPresetHardKeyPress(msg.arg1);
                            break;

                        case SiriusxmConstants.ExtInputKeyAidlNotification.SCREEN_ON_OFF:
                            extInputKeyServiceManager.getExternalInputKeyCallbackList()
                                    .getBroadcastItem(index).onScreenOnOFF((boolean) msg.obj);
                            break;

                        default:
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                    "HandleMessage:message not recognised ");
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
            } finally {
                extInputKeyServiceManager.finishBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
