/**
 * @file      RadioDiagEngModeNotifications.java
 * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback to the engineering mode
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class passes the notifications from other classes to Engineering Mode.
 */

public class RadioDiagEngModeNotifications implements IRadioDiagEngModeNotifications {

    /**
     * Constant to keep log message for object of DiagEngModeHandler.
     */
    private static final String LOG_OBJECT_DIAG_ENG_MODE = "mDiagEngModeHandler";

    /**
     * Constant to keep log message for object of device info handler.
     */
    private static final String LOG_OBJECT_DEVICE_INFO_HANDLER = "mRadioDeviceInfoHandler";

    /**
     * Constant to keep null log message for object of device info handler.
     */
    private static final String LOG_OBJECT_DEVICE_INFO_HANDLER_NULL = "mRadioDeviceInfoHandler is null";

    /**
     * Constant to keep null log message for object of DiagEngModeHandler.
     */
    private static final String LOG_OBJECT_DIAG_ENG_MODE_NULL = "mDiagEngModeHandler is null";

    /**
     * Constant to keep log message for object of connection info handler.
     */
    private static final String LOG_OBJECT_CONNECTION_INFO_HANDLER = "mRadioConnectionInfoHandler";

    /**
     * Member variable for keeping the instances of diag/engineering mode handler.
     */
    private Handler mDiagEngModeHandler;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instances of diag/engineering mode RadioDeviceInfo handler.
     */
    private Handler mRadioDeviceInfoHandler;

    /**
     * Member variable for keeping the instances of diag/engineering mode RadioDeviceInfo handler.
     */
    private Handler mRadioConnectionInfoHandler;

    /**
     * Member variable for keeping the instances of diag/engineering mode RadioDeviceInfo handler.
     */
    private Handler mRadioHardwareInspectionHandler;

    /**
     * @brief  This is the default constructor for RadioDiagEngModeNotifications.
     * @param  engModeHandler : Instance of RadioServiceHandler.
     */
    public RadioDiagEngModeNotifications(Handler engModeHandler) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mDiagEngModeHandler = engModeHandler;
    }

    /**
     * @brief Method to set mRadioDeviceInfoHandler.
     * @param radioDeviceInfoHandler : Instance of mRadioDeviceInfoHandler.
     */
    public void setRadioDeviceInfoHandler(Handler radioDeviceInfoHandler) {
        mRadioDeviceInfoHandler = radioDeviceInfoHandler;
    }

    /**
     * @brief Method to set mRadioConnectionInfoHandler.
     * @param radioConnectionInfoHandler : Instance of mRadioConnectionInfoHandler.
     */
    public void setRadioConnectionInfoHandler(Handler radioConnectionInfoHandler) {
        mRadioConnectionInfoHandler = radioConnectionInfoHandler;
    }

    /**
     * @brief Method to set mRadioHardwareInspectionHandler.
     * @param radioHardwareInspectionHandler : Instance of mRadioHardwareInspectionHandler.
     */
    public void setRadioHardwareInspectionHandler(Handler radioHardwareInspectionHandler) {
        mRadioHardwareInspectionHandler = radioHardwareInspectionHandler;
    }

    /**
     * @brief This function is notified as a response of
     *        IRadioServiceInterface.startDiagEngineeringMode. After this notification, I/F for
     *        each Diag system become activated.
     * @param result : mode start result.
     */
    @Override
    public void onModeStart(int result) {
        TraceLog.entryLog();
        if (mDiagEngModeHandler != null) {
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification.NOTIFY_START, result));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is notified as a reseponse of
     *        IRadioServiceInterface.endDiagEngineeringMode. After this notification,
     *        I/F for each Diag system become disabled.
     * @param result : mode end result.
     */
    @Override
    public void onModeEnd(int result) {
        TraceLog.entryLog();
        if (mDiagEngModeHandler != null) {
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification.NOTIFY_END, result));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief FM reception quality notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetSignalQualityFm.
     * @param signalQualityList : FM Reception Quality list.
     */
    @Override
    public void onSignalQualityFm(List<DiagFmSignalQuality> signalQualityList, int sequenceNo) {
        TraceLog.entryLog();
        if (mRadioDeviceInfoHandler != null) {
            mRadioDeviceInfoHandler.sendMessage(
                    mRadioDeviceInfoHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_SIGNAL_QUALITY_FM, sequenceNo,
                            RadioConstants.INVALID_VALUE, signalQualityList));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DEVICE_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief DAB reception quality notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetSignalQualityDab.
     * @param signalQualityList : DAB Reception Quality list.
     */
    @Override
    public void onSignalQualityDab(List<DiagDabSignalQuality> signalQualityList, int sequenceNo) {
        TraceLog.entryLog();
        if (mRadioDeviceInfoHandler != null) {
            mRadioDeviceInfoHandler.sendMessage(
                    mRadioDeviceInfoHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_SIGNAL_QUALITY_DAB, sequenceNo,
                            RadioConstants.INVALID_VALUE, signalQualityList));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DEVICE_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief AM Reception Quality notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetSignalQualityAm.
     * @param signalQualityList : AM Reception Quality list.
     */
    @Override
    public void onSignalQualityAm(List<DiagAmSignalQuality> signalQualityList, int sequenceNo) {
        TraceLog.entryLog();
        if (mRadioDeviceInfoHandler != null) {
            mRadioDeviceInfoHandler.sendMessage(
                    mRadioDeviceInfoHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_SIGNAL_QUALITY_AM, sequenceNo,
                            RadioConstants.INVALID_VALUE, signalQualityList));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DEVICE_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Antena status notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetAntennaStatus().
     * @param status : Antenna status list.
     */
    @Override
    public void onAntennaStatus(List<DiagAntennaStatus> status, int sequenceNo) {
        TraceLog.entryLog();
        if (mRadioDeviceInfoHandler != null) {
            mRadioDeviceInfoHandler.sendMessage(
                    mRadioDeviceInfoHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification.NOTIFY_ANTENNA_STATUS, sequenceNo,
                            RadioConstants.INVALID_VALUE, status));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DEVICE_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function notifies the value responding for
     *        IRadioServiceInterface.requestGetCurrentStation.
     * @param station : Current station info object.
     */
    @Override
    public void onCurrentStation(StationInfoForDiag station, int sequenceNo) {
        TraceLog.entryLog();
        if (mRadioDeviceInfoHandler != null) {
            mRadioDeviceInfoHandler.sendMessage(
                    mRadioDeviceInfoHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_CURRENT_STATION, sequenceNo,
                            RadioConstants.INVALID_VALUE, station));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DEVICE_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function notifies the value radio reception time.
     * @param data : DiagHistoricalData object.
     */
    @Override
    public void onRadioHistoricalData(List<DiagHistoricalData> data, int sequenceNo) {
        TraceLog.entryLog();
        if (mRadioDeviceInfoHandler != null) {
            mRadioDeviceInfoHandler.sendMessage(
                    mRadioDeviceInfoHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_HISTORICAL_DATA, sequenceNo,
                            RadioConstants.INVALID_VALUE, data));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DEVICE_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Request result notification for Diag/Engineering mode.
     * @param result : Result.
     * @param typeRequest : Request type.
     */
    @Override
    public void onDiagRequestResult(int result, int typeRequest) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_RESULT);
        if (mDiagEngModeHandler != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_RESULT, result);
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_REQUEST_RESULT, result, typeRequest));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is notified after Tuning processing is completed.
     * @param station : Current station info object.
     */
    @Override
    public void onTuneComplete(StationInfoForDiag station) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_COMPLETE);
        if (mDiagEngModeHandler != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_COMPLETE,
                    station.toString());
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_TUNE_COMPLETE, station));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is notified after step processing is completed.
     * @param station : Current station info object.
     */
    @Override
    public void onStepComplete(StationInfoForDiag station) {
        TraceLog.entryLog();
        if (mDiagEngModeHandler != null) {
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_STEP_COMPLETE, station));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Request result notification for Diag.
     * @param result : Seek result.
     * @param station : Current station info object.
     */
    @Override
    public void onSeekComplete(int result, StationInfoForDiag station) {
        TraceLog.entryLog();
        if (mDiagEngModeHandler != null) {
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_SEEK_COMPLETE, result, 0, station));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Device read notification.
     * @param result : Result.
     * @param length : Size of read data.
     * @param readData : Read data.
     */
    @Override
    public void onReadDevice(int result, int length, String readData) {
        TraceLog.entryLog();
        if (mDiagEngModeHandler != null) {
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_READ_DEVICE, result, length, readData));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is notified after change band processing is completed.
     * @param station : Current station info object.
     */
    @Override
    public void onChangeBandComplete(StationInfoForDiag station) {
        TraceLog.entryLog();
        if (mDiagEngModeHandler != null) {
            mDiagEngModeHandler.sendMessage(
                    mDiagEngModeHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .NOTIFY_CHANGE_BAND, station));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_DIAG_ENG_MODE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is notified when the RadioService Tuner
     *        initialization sequence is complete.
     */
    @Override
    public void onRadioConnected() {
        TraceLog.entryLog();
        if (mRadioConnectionInfoHandler != null) {
            mRadioConnectionInfoHandler.sendMessage(
                    mRadioConnectionInfoHandler.obtainMessage(
                            RadioConstants.AIDL_NOTIFY_RADIO_CONNECTED));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_CONNECTION_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is notified when the connection with
     *        RadioFramework is disconnected by LowMemoryKiller etc.
     */
    @Override
    public void onRadioDisconnected() {
        TraceLog.entryLog();
        if (mRadioConnectionInfoHandler != null) {
            mRadioConnectionInfoHandler.sendMessage(
                    mRadioConnectionInfoHandler.obtainMessage(
                            RadioConstants.AIDL_NOTIFY_RADIO_DISCONNECTED));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_CONNECTION_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method notified whenever Tuner's use status is updated
     * @param  list : tuner use status.
     */
    @Override
    public void onTunerUseStateChanged(List<TunerUseStatus> list) {
        TraceLog.entryLog();
        if (mRadioHardwareInspectionHandler != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "mRadioHardwareInspectionHandler not null");
            mLogUtility.info(RadioServiceDabLogIds.DAB_TUNER_STATUS_CHANGED);
            mRadioHardwareInspectionHandler.sendMessage(
                    mRadioHardwareInspectionHandler.obtainMessage(
                            RadioConstants.EngModeAidlNotification
                                    .TUNER_USE_STATE_CHANGED, list));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_CONNECTION_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when vendor status changed.
     * @param type : vendor status type
     * @param params : vendor status params
     */
    @Override
    public void onVendorStatusChanged(int type, List<String> params) {
        TraceLog.entryLog();
        if (mRadioHardwareInspectionHandler != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "mRadioHardwareInspectionHandler not null");
            mLogUtility.info(RadioServiceDabLogIds.DAB_VENDOR_STATUS_CHANGED);
            Message message = new Message();
            message.what = RadioConstants.EngModeAidlNotification.VENDOR_STATUS_CHANGED;
            message.arg1 = type;
            message.obj = (Object) params;
            mRadioHardwareInspectionHandler.sendMessage(message);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_OBJECT_CONNECTION_INFO_HANDLER);
        }
        TraceLog.exitLog();
    }
}
