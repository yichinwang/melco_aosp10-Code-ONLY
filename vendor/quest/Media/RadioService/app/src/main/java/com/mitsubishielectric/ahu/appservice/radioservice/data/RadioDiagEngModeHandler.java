/**
 * @file      RadioDiagEngModeHandler.java
 * @brief     This is the Handler class for diag/engineering mode application
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief This is the Handler class for aidl broadcast to engineering mode application.
 */
public class RadioDiagEngModeHandler extends Handler {
    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final WeakReference<RadioServiceManager> mRadioServiceInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     *@brief This is the default constructor for RadioDiagEngModeHandler.
     */
    public RadioDiagEngModeHandler(RadioServiceManager radioServiceManager) {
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
            int broadcastCount = radioServiceManager.beginDiagEngBroadcast();
            mLogUtility.info(RadioServiceLogIds.RADIO_DIAG_ENG_HANDLER_HANDLE_MSG,
                    new Integer[]{broadcastCount, msg.what});
            try {
                for (int index = 0; index < broadcastCount; index++) {
                    switch (msg.what) {
                        case RadioConstants.EngModeAidlNotification.NOTIFY_START:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onModeStart((int) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_END:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onModeEnd((int) msg.obj);
                            RadioServiceManager.getRadioServiceManagerInstance().removeRadioServiceDiagCallback();
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_REQUEST_RESULT:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onDiagRequestResult(msg.arg1, msg.arg2);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_TUNE_COMPLETE:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onTuneComplete((StationInfoForDiag) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_STEP_COMPLETE:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onStepComplete((StationInfoForDiag) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_SEEK_COMPLETE:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onSeekComplete(msg.arg1, (StationInfoForDiag) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_CHANGE_BAND:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onChangeBandComplete((StationInfoForDiag) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_READ_DEVICE:
                            radioServiceManager.getDiagCallbackList().getBroadcastItem(index)
                                    .onReadDevice(msg.arg1, msg.arg2, (String) msg.obj);
                            break;

                        default:

                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                                    "Eng Mode Radio device info HandleMessage: message not recognised");
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
            } finally {
                radioServiceManager.finishDiagEngBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
