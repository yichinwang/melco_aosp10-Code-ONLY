/**
 * @file      SiriusxmDiagnosticHandler.java
 * @brief     This is notifying aidl broadcast for diagnostics.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Implementation for SiriusxmDiagnosticHandler class.
 */

public class SiriusxmEngModeHandler extends Handler {

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private final WeakReference<SiriusxmServiceManager> mSiriusxmServiceInstance;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for SiriusxmDiagnosticHandler.
     */
    SiriusxmEngModeHandler(SiriusxmServiceManager siriusxmServiceManager) {
        super(Looper.getMainLooper());
        mSiriusxmServiceInstance = new WeakReference<>(siriusxmServiceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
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
        if (siriusxmServiceManager != null && siriusxmServiceManager.getEngModeCallbackList() != null) {
            int broadcastCount = siriusxmServiceManager.beginBroadcastEngMode();

            try {
                for (int index = SiriusxmConstants.ZERO_VALUE; index < broadcastCount; index++) {

                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "handleMessage : incoming - " + msg.what);
                    mLogUtility.info(SiriusServiceLogIds.ENGMODE_HANDLER_HANDLE_MESSAGE,
                            "handleMessage : incoming -" + msg.what);
                    switch (msg.what) {

                        case SiriusxmConstants.AIDL_NOTIFY_ENGINEERING_MODE:
                            siriusxmServiceManager.getEngModeCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyEngModeParamsUpdate((EngModeInfo) msg.obj);
                            break;

                        case SiriusxmConstants.AIDL_NOTIFY_BASELINE_RESET_COMPLETE:
                            siriusxmServiceManager.getEngModeCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyBaselineResetComplete((boolean) msg.obj);
                            break;

                        case SiriusxmConstants.AIDL_NOTIFY_RESET_IVSM_STATUS:
                            siriusxmServiceManager.getEngModeCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyResetIvsm((boolean) msg.obj);
                            break;

                        case SiriusxmConstants.AIDL_NOTIFY_UART_CONNECTION:
                            siriusxmServiceManager.getEngModeCallbackList()
                                    .getBroadcastItem(index)
                                    .onNotifyUartConnectionEnabled((boolean) msg.obj);
                            break;

                        default:
                            mLogUtility.info(SiriusServiceLogIds.ENGMODE_HANDLER_HANDLE_MESSAGE_DEFAULT,
                                    "message not recognised" + msg.what);
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
                mLogUtility.warn(SiriusServiceLogIds.ENGMODE_HANDLER_HANDLE_MESSAGE_REMOTE_EXCEPTION, e.getMessage());
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
                mLogUtility.warn(SiriusServiceLogIds.ENGMODE_HANDLER_HANDLE_MESSAGE_ILLEGAL_STATE_EXCEPTION,
                        e.getMessage());
            }  finally {
                siriusxmServiceManager.finishBroadcastEngMode();
            }
        }
        TraceLog.exitLog();
    }
}