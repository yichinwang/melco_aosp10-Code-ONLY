/**
 * @file      DiagEngModeManager.java
 * @brief     This is the class which contains all the interfaces which is available
 *            in Radio Framework for different engineering mode or diag features
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class interact with radio framework to get engineering/diag mode data.
 */
public class DiagEngModeManager {

    /**
     * Member variable for keeping the instance of DiagEngModeManager.
     */
    private static DiagEngModeManager sDiagEngModeManager;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterfaceStub.
     */
    private RadioFrameworkInterface mRadioFrameWorkInterface;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    private RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * @brief This method used to initialise DiagEngModeManager.
     * @param notifications : source notification object
     */
    public void init(RadioDiagEngModeNotifications notifications) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioEngModeNotifications = notifications;
        mRadioFrameWorkInterface = RadioFrameworkInterface.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the DiagEngModeManager instance.
     * @return DiagEngModeManager : return the DiagEngModeManager instance.
     */
    public static synchronized DiagEngModeManager getInstance() {
        TraceLog.entryLog();
        if (sDiagEngModeManager == null) {
            synchronized (DiagEngModeManager.class) {
                if (sDiagEngModeManager == null) {
                    sDiagEngModeManager = new DiagEngModeManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "DiagEngModeManager instance is not null");
        }
        TraceLog.exitLog();
        return sDiagEngModeManager;
    }

    /**
     * @brief  Diag/EngineeringMode/DealerMode Start notification.
     * @param  diagMode : Mode type.
     * @return int : Returns tuner result.
     */
    public int startDiagEngineeringMode(int diagMode) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_START_DIAG, diagMode);
        int status = mRadioFrameWorkInterface.startDiagEngineeringMode(diagMode);
        if (status != RadioCommon.STATUS_ERROR) {
            mRadioEngModeNotifications.onModeStart(status);
        } else {
            mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_START_DIAG_STATUS, status);
        }

        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  When endDiagEngineeringMode is called, a registered Callback is disabled.
     * @param  diagMode : Mode type.
     * @return int : Returns tuner result.
     */
    public int endDiagEngineeringMode(int diagMode) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_END_DIAG, diagMode);
        int status = mRadioFrameWorkInterface.endDiagEngineeringMode(diagMode);
        mRadioEngModeNotifications.onModeEnd(status);
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_END_DIAG_STATUS, status);
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Request to acquire Current Station.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns tuner result.
     */
    public int requestGetCurrentStation(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        int result;
        StationInfoForDiag stationInfo = mRadioFrameWorkInterface.requestGetCurrentStation();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "stationInfo: " + stationInfo);
        if (stationInfo != null) {
            mRadioEngModeNotifications.onCurrentStation(stationInfo, sequenceNo);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to acquire AM signal Qualtiy.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns tuner result.
     */
    public int requestGetSignalQualityAm(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        int result;
        List<DiagAmSignalQuality> diagAmSignalQualities = mRadioFrameWorkInterface
                .requestGetSignalQualityAm();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "diagAmSignalQualities: " + diagAmSignalQualities);
        if (diagAmSignalQualities != null) {
            mRadioEngModeNotifications.onSignalQualityAm(diagAmSignalQualities, sequenceNo);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "diagAmSignalQualities");
            result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to acquire Antenna Status.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns tuner result.
     */
    public int requestGetAntennaStatus(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        int result;
        List<DiagAntennaStatus> antennaStatuses = mRadioFrameWorkInterface
                .requestGetAntennaStatus();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "antennaStatuses: " + antennaStatuses);
        if (antennaStatuses != null) {
            mRadioEngModeNotifications.onAntennaStatus(antennaStatuses, sequenceNo);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "antennaStatuses");
            result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to acquire FM signal Quality.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns tuner result.
     */
    public int requestGetSignalQualityFm(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        int result;
        List<DiagFmSignalQuality> fmSignalQualities = mRadioFrameWorkInterface
                .requestGetSignalQualityFm();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "fmSignalQualities: " + fmSignalQualities);
        if (fmSignalQualities != null) {
            mRadioEngModeNotifications.onSignalQualityFm(fmSignalQualities, sequenceNo);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "fmSignalQualities");
            result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to acquire DAB signal Quality.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns tuner result.
     */
    public int requestGetSignalQualityDab(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        int result;
        List<DiagDabSignalQuality> dabSignalQualities = mRadioFrameWorkInterface
                .requestGetSignalQualityDab();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "dabSignalQualities: " + dabSignalQualities);
        if (dabSignalQualities != null) {
            mRadioEngModeNotifications.onSignalQualityDab(dabSignalQualities, sequenceNo);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "dabSignalQualities");
            result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    public int getAf() {
        return mRadioFrameWorkInterface.getAf();
    }

    /**
     * @brief  Get Radio reception time.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int: Returns result.
     */
    public int requestGetRadioHistoricalData(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        int result;
        List<DiagHistoricalData> historicalData = mRadioFrameWorkInterface
                .requestGetRadioHistoricalData();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "historicalData: " + historicalData);
        if (!historicalData.isEmpty()) {
            mRadioEngModeNotifications.onRadioHistoricalData(historicalData, sequenceNo);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "historicalData");
            result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Frequency tuning request for Diag/Engineering mode.
     * @param  band : Wave band for tuning.
     * @param  tunerType : Tuner for tuning.
     * @param  frequency : frequency for tuning.
     * @return int : Returns status.
     */
    public int requestTuneFrequency(int band, int tunerType, int frequency) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_TUNE_FREQ,
                new Integer[]{band, tunerType, frequency});
        TraceLog.exitLog();
        return mRadioFrameWorkInterface.requestTuneFrequency(band, tunerType, frequency);
    }

    /**
     * @brief  Step request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Frequency for tuning.
     * @return int : Returns status.
     */
    public int requestStep(int band, int tunerType, int direction) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_REQ_STEP,
                new Integer[]{band, tunerType, direction});
        int status;
        status = mRadioFrameWorkInterface.requestStep(band, tunerType, direction);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
        mRadioEngModeNotifications.onDiagRequestResult(status,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STEP);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Seek Request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Seek direction.
     * @return int : Return status.
     */
    public int requestSeek(int band, int tunerType, int direction) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_REQ_SEEK,
                new Integer[]{band, tunerType, direction});
        int status;
        status = mRadioFrameWorkInterface.requestSeek(band, tunerType, direction);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
        mRadioEngModeNotifications.onDiagRequestResult(status,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Seek cancel for Diag/Engineering mode.
     * @return int : Returns result.
     */
    public int requestCancelSeek() {
        TraceLog.entryLog();
        int result;
        result = mRadioFrameWorkInterface.requestCancelSeek();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        mRadioEngModeNotifications.onDiagRequestResult(result,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Seek stop for Diag/Engineering mode.
     * @return int : Returns result.
     */
    public int requestStopSeek() {
        TraceLog.entryLog();
        int result;
        result = mRadioFrameWorkInterface.requestStopSeek();
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        mRadioEngModeNotifications.onDiagRequestResult(result,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Band Switching request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @return int : Returns result.
     */
    public int requestChangeBand(int band) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_REQ_CHANGE_BAND, band);
        int result;
        result = mRadioFrameWorkInterface.requestChangeBand(band);
        mRadioEngModeNotifications.onDiagRequestResult(result,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request register Write of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  writeData : Data to be written.
     * @return int :Returns result.
     */
    public int requestWriteDevice(int length, String writeData) {
        TraceLog.entryLog();
        int result = mRadioFrameWorkInterface.requestWriteDevice(length, writeData);
        mRadioEngModeNotifications.onDiagRequestResult(result,
                RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_WRITE_DEVICE);
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Register Read request of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  readAddress : Read Address.
     * @return int : Returns result.
     */
    public int requestReadDevice(int length, String readAddress) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_REQ_READ_DEVICE, length, readAddress);
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        DeviceReadData deviceReadData = mRadioFrameWorkInterface
                .requestReadDevice(length, readAddress);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "deviceReadData: " + deviceReadData);
        if (deviceReadData != null) {
            mRadioEngModeNotifications.onReadDevice(deviceReadData.getResult(),
                    deviceReadData.getLength(), deviceReadData.getReadData());
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "deviceReadData");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "deviceReadData Null");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to get configured region.
     * @return String : Returns configured region.
     */
    public String getConfiguredRegion() {
        return System.getProperty("ro.product.locale.region");
    }
}
