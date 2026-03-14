/**
 * @file      RadioHardwareInspectionModeHandler.java
 * @brief     This is the Handler class for RadioHardwareInspection of diag/engineering mode application
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief This is the Handler class for aidl broadcast to engineering mode application.
 */
public class RadioHardwareInspectionModeHandler extends Handler {

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final WeakReference<RadioServiceManager> mRadioServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     *@brief This is the default constructor for RadioHardwareInspectionModeHandler.
     */
    public RadioHardwareInspectionModeHandler(RadioServiceManager radioServiceManager) {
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
            int broadcastCount = radioServiceManager.beginHardwareInspectionBroadcast();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "broadcastCount: "
                    + broadcastCount);
            mLogUtility.info(RadioServiceLogIds.RADIO_HARDWARE_INSPECTION_MODE_HANDLER_HANDLE_MSG,
                    new Integer[]{broadcastCount, msg.what});
            try {
                for (int index = 0; index < broadcastCount; index++) {
                    switch (msg.what) {
                        case RadioConstants.EngModeAidlNotification.TUNER_USE_STATE_CHANGED:
                            if (radioServiceManager.getRadioHardwareInspectionCallback() != null) {
                                TraceLog.log(Log.INFO, RadioConstants.TAG, "TUNER_USE_STATE_CHANGED");
                                mLogUtility.info(RadioServiceDabLogIds.DAB_TUNER_STATUS_CHANGED_TO_DIAG);
                                radioServiceManager.getRadioHardwareInspectionCallback().getBroadcastItem(index)
                                        .onTunerUseStateChanged((List<TunerUseStatus>) msg.obj);
                            }
                            break;
                        case RadioConstants.EngModeAidlNotification.VENDOR_STATUS_CHANGED:
                            if (radioServiceManager.getRadioHardwareInspectionCallback() != null) {
                                TraceLog.log(Log.INFO, RadioConstants.TAG, "VENDOR_STATUS_CHANGED");
                                mLogUtility.info(RadioServiceDabLogIds.DAB_VENDOR_STATUS_CHANGED_TO_DIAG);
                                radioServiceManager.getRadioHardwareInspectionCallback().getBroadcastItem(index)
                                        .onVendorStatusChanged(msg.arg1, (List<String>) msg.obj);
                            }
                            break;

                        default:
                            TraceLog.log(Log.INFO, RadioConstants.TAG,
                                    "Eng Mode Radio device info HandleMessage: message not recognised");
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
            } finally {
                radioServiceManager.finishHardwareInspectionBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
