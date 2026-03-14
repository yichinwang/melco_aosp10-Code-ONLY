/*
 * @file      FirmwareUpdateHandler.java
 * @brief     This is notifying aidl broadcast for firmware update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ILogBase;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief This is notifying aidl broadcast for firmware update.
 */
public class FirmwareUpdateHandler extends Handler implements ILogBase {

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private final WeakReference<SiriusxmServiceManager> mSiriusxmServiceInstance;

    /**
     * @brief This is the default constructor for SiriusxmDiagnosticHandler.
     */
    FirmwareUpdateHandler(SiriusxmServiceManager siriusxmServiceManager) {
        super(Looper.getMainLooper());
        mSiriusxmServiceInstance = new WeakReference<>(siriusxmServiceManager);
    }

    /**
     * @brief     This method is called when the sendMessage() method of handler is called.
     * @param     msg : Instance of Message, which contains the information passed through
     *            the callback.
     * @exception RemoteException : Thrown in case of Binder remote-invocation fails.
     * @exception IllegalStateException : Thrown when method has been invoked at an
     *            inappropriate time.
     * @exception NullPointerException : Thrown in case of null values where an object is required.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);
        TraceLog.entryLog();
        SiriusxmServiceManager siriusxmServiceManager = mSiriusxmServiceInstance.get();
        if (siriusxmServiceManager != null
                && siriusxmServiceManager.getFwUpdateCallbackList() != null) {
            int broadcastCount = siriusxmServiceManager.beginBroadcastFwUpdate();

            try {
                for (int index = SiriusxmConstants.ZERO_VALUE; index < broadcastCount; index++) {
                    log("FirmwareUpdateHandler handleMessage incoming: " + msg.what,
                            SiriusServiceLogIds.FW_UP_HANDLER);
                    switch (msg.what) {

                        case SiriusxmConstants.AIDL_NOTIFY_FW_UP_PROGRESS:
                            siriusxmServiceManager.getFwUpdateCallbackList()
                                    .getBroadcastItem(index)
                                    .onProgressUpdate((int) msg.obj);
                            break;

                        case SiriusxmConstants.AIDL_NOTIFY_FW_UP_STATUS:
                            siriusxmServiceManager.getFwUpdateCallbackList()
                                    .getBroadcastItem(index)
                                    .onStatusUpdate((int) msg.obj);
                            break;

                        default:
                            String message = "Not recognised " + msg.what;
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                            log(message, SiriusServiceLogIds.FW_UP_HANDLER);
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
                log("RemoteException: " + e.getMessage(), SiriusServiceLogIds.FW_UP_HANDLER);
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
                log("IllegalStateException: " + e.getMessage(), SiriusServiceLogIds.FW_UP_HANDLER);
            } finally {
                siriusxmServiceManager.finishBroadcastFwUpdate();
            }
        }
        TraceLog.exitLog();
    }
}
