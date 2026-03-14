/**
 * @file      RadioDeviceInfoDiagEngModeHandler.java
 * @brief     This is the Handler class for RadioDeviceInfo of diag/engineering mode application
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * @brief This is the Handler class for aidl broadcast to engineering mode application.
 */
public class RadioDeviceInfoDiagEngModeHandler extends Handler {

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
    public RadioDeviceInfoDiagEngModeHandler(RadioServiceManager radioServiceManager) {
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
            int broadcastCount = radioServiceManager.beginDiagEngDeviceInfoBroadcast();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "broadcastCount: "
                    + broadcastCount);
            mLogUtility.info(RadioServiceLogIds.RADIO_DEVICE_INFO_DIAG_ENG_HANDLER_HANDLE_MSG,
                    new Integer[]{broadcastCount, msg.what});
            try {
                for (int index = 0; index < broadcastCount; index++) {
                    switch (msg.what) {
                        case RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_AM:
                            radioServiceManager.getRadioDeviceInfoList().getBroadcastItem(index)
                                    .onSignalQualityAm(msg.arg1, (List<DiagAmSignalQuality>) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_FM:
                            radioServiceManager.getRadioDeviceInfoList().getBroadcastItem(index)
                                    .onSignalQualityFm(msg.arg1, (List<DiagFmSignalQuality>) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_ANTENNA_STATUS:
                            radioServiceManager.getRadioDeviceInfoList().getBroadcastItem(index)
                                    .onAntennaStatus(msg.arg1, (List<DiagAntennaStatus>) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_CURRENT_STATION:
                            radioServiceManager.getRadioDeviceInfoList().getBroadcastItem(index)
                                    .onCurrentStation(msg.arg1, (StationInfoForDiag) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_HISTORICAL_DATA:
                            radioServiceManager.getRadioDeviceInfoList().getBroadcastItem(index)
                                    .onRadioHistoricalData(msg.arg1, (List<DiagHistoricalData>) msg.obj);
                            break;

                        case RadioConstants.EngModeAidlNotification.NOTIFY_SIGNAL_QUALITY_DAB:
                            radioServiceManager.getRadioDeviceInfoList().getBroadcastItem(index)
                                    .onSignalQualityDab(msg.arg1, (List<DiagDabSignalQuality>) msg.obj);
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
                radioServiceManager.finishDiagEngDeviceInfoBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
