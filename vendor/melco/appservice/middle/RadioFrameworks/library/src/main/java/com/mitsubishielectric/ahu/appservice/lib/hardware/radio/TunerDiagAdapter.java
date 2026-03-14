/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.RemoteException;

import java.util.List;
import java.util.Objects;
import java.util.Collections;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * TunerDiagAdapterクラス
 * <p>
 * RadioTunerDiagの実装
 * Implements the RadioTunerDiag interface by forwarding calls to radio service.
 */
class TunerDiagAdapter extends RadioTunerDiag {

    /**
     * TunerIC Device Register Minimum size
	 * TunerICデバイスのレジスタデータ最小サイズ
     */
    private static final int TUNERIC_LENGTH_MIN = 0;

    /**
     * TunerIC Maximum length
     */
    private static final int TUNERIC_LENGTH_MAX = 65535;

    /**
     * Instance By TunerDiag
     */
    @NonNull private final ITunerDiag mTuner;

    /**
     * Instance By TunerDiagCallbackAdapter
     */
    @NonNull private final TunerDiagCallbackAdapter mCallback;

    /**
     * Closed state of Session
     */
    private boolean mIsClosed = false;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-TunerDiagAdapter-V01#
     * @param tuner         [in] Instance By TunerDiag
     * @param callback      [in] Instance By TunerDiagCallbackAdapter
     * @param descriptors   [in] 各放送規格のBandDescriptor
     */
    TunerDiagAdapter(@NonNull ITunerDiag tuner, @NonNull TunerDiagCallbackAdapter callback, RadioManager.BandDescriptor[] descriptors) {
        mTuner = Objects.requireNonNull(tuner);
        mCallback = Objects.requireNonNull(callback);
        RadioManager.AmBandDescriptor am = null;
        RadioManager.FmBandDescriptor fm = null;
        RadioManager.DabBandDescriptor dab = null;
        for(RadioManager.BandDescriptor descriptor : descriptors) {
            @RadioStandard.Band int band = descriptor.getType();
            switch (band) {
                case RadioStandard.BAND_FM:
                case RadioStandard.BAND_FM_HD:
                    fm = (RadioManager.FmBandDescriptor)descriptor;
                    break;
                case RadioStandard.BAND_AM:
                case RadioStandard.BAND_AM_HD:
                    am = (RadioManager.AmBandDescriptor)descriptor;
                    break;
                case RadioStandard.BAND_DAB:
                    dab = (RadioManager.DabBandDescriptor)descriptor;
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported band: " + band);
            }
        }
    }

    /**
     * Close Session
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-close-V01#
     * <p>
     * DiagのSessionを開放するために使用します。
     * @throws none
     */
    public void close() {

        CyclicLogTunerDiagAdapter.close();

        synchronized (mTuner) {
            if (mIsClosed == true) {
                LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Tuner is already closed");
                return;
            }

            mIsClosed = true;
            mCallback.close();
            try {
                mTuner.close();
                CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_CLOSE);
            } catch (RemoteException e) {
                LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Exception trying to close tuner:" + e);
                CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_CLOSE, 0);
            }
        }
    }

    /**
     * Is Session closed state?
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-isClosed-V01#
     * @return {@code true} Session Close
     * {@code false} Session Open
     */
    public boolean isClosed() {

        synchronized(mTuner) {

            CyclicLogTunerDiagAdapter.isClosed(mIsClosed);

            if (mIsClosed == true) {
                return true;
            } else {
                return false;
            }
        }
    }

    /**
     * Diag/EngineeringMode開始<BR>
     * Start the Diag or the EngineeringMode
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-startDiagEngineeringMode-V01#
     * @return {@link RadioCommon.Status}
     * @param diagMode [in] DiagMode設定({@link RadioManager.DiagMode})
     */
    public @RadioCommon.Status int startDiagEngineeringMode(@RadioManager.DiagMode int diagMode) {

        if(RadioManager.checkDiagMode(diagMode) == false){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STARTDIAGENGINEERINGMODE, 0, diagMode);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerDiagAdapter.startDiagEngineeringMode(diagMode);

        try {
            @RadioCommon.Status int result = mTuner.startDiagEngineeringMode(diagMode);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STARTDIAGENGINEERINGMODE, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STARTDIAGENGINEERINGMODE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STARTDIAGENGINEERINGMODE, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Diag/EngineeringMode終了<BR>
     * End the Diag or the EngineeringMode
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-endDiagEngineeringMode-V01#
     * @return {@link RadioCommon.Status}
     * @param diagMode [in] 終了を要求した機能({@link RadioManager.DiagMode})<BR>Function that requested termination.({@link RadioManager.DiagMode})
     */
    public @RadioCommon.Status int endDiagEngineeringMode(@RadioManager.DiagMode int diagMode) {

        if(RadioManager.checkDiagMode(diagMode) == false){
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_ENDDIAGENGINEERINGMODE, 0, diagMode);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerDiagAdapter.endDiagEngineeringMode(diagMode);

        try {
            @RadioCommon.Status int result = mTuner.endDiagEngineeringMode(diagMode);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_ENDDIAGENGINEERINGMODE, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_ENDDIAGENGINEERINGMODE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_ENDDIAGENGINEERINGMODE, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * FMの受信品質を取得<BR>
     * Get reception status of Fm
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getSignalQualityFm-V01#
     * <p>
     * @return FMの受信品質<BR>Reception status of FM or null
     */
    public @Nullable List<RadioManager.DiagFmSignalQuality> getSignalQualityFm() {

        CyclicLogTunerDiagAdapter.getSignalQualityFm();

        try {
            List<RadioManager.DiagFmSignalQuality> list = mTuner.getSignalQualityFm();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYFM);
            return list;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYFM, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYFM, 1);
            return Collections.emptyList();
        }
    }

    /**
     * AMの受信品質を取得<BR>
     * Get reception status of Am
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getSignalQualityAm-V01#
     * <p>
     * @return AMの受信品質<BR>Reception status of Am or null
     */
    public @Nullable List<RadioManager.DiagAmSignalQuality> getSignalQualityAm() {

        CyclicLogTunerDiagAdapter.getSignalQualityAm();

        try {
            List<RadioManager.DiagAmSignalQuality> list = mTuner.getSignalQualityAm();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYAM);
            return list;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYAM, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYAM, 1);
            return Collections.emptyList();
        }
    }

    /**
     * DABの受信品質を取得<BR>
     * Get reception status of DAB
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getSignalQualityDab-V01#
     * <p>
     * @return DABの受信品質<BR>Reception status of DAB or null
     */
    public @Nullable List<RadioManager.DiagDabSignalQuality> getSignalQualityDab() {

        CyclicLogTunerDiagAdapter.getSignalQualityDab();

        try {
            List<RadioManager.DiagDabSignalQuality> list = mTuner.getSignalQualityDab();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYDAB);
            return list;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYDAB, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYDAB, 1);
            return Collections.emptyList();
        }
    }

    /**
     * antenna状態を取得<BR>
     * Get antenna status
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getAntennaStatus-V01#
     * <p>
     * @return antenna状態<BR>Antenna status or null
     */
    public @Nullable List<RadioManager.DiagAntennaStatus> getAntennaStatus() {

        CyclicLogTunerDiagAdapter.getAntennaStatus();

        try {
            List<RadioManager.DiagAntennaStatus> list = mTuner.getAntennaStatus();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETANTENNASTATUS);
            return list;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETANTENNASTATUS, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETANTENNASTATUS, 1);
            return Collections.emptyList();
        }
    }

    /**
     * Radioの受信時間を取得<BR>
     * Get Radio reception time
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getRadioHistoricalData-V01#
     * <p>
     * @return Radioの受信時間<BR>Radio reception time or null
     */
    public @Nullable List<RadioManager.DiagHistoricalData> getRadioHistoricalData() {

        CyclicLogTunerDiagAdapter.getRadioHistoricalData();

        try {
            List<RadioManager.DiagHistoricalData> list = mTuner.getRadioHistoricalData();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETRADIOHISTORICALDATA);
            return list;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETRADIOHISTORICALDATA, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETRADIOHISTORICALDATA, 1);
            return Collections.emptyList();
        }
    }

    /**
     * 周波数選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-tune-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * Be sure to call {@link startDiagEngineeringMode} to use this API.
     * @return {@link RadioCommon.Status}
     * @param band      [in] 選局先のWaveBand({@link RadioStandard.Band})<BR>[in] WaveBand for tuning
     * @param tunerType [in] 選局先のTuner({@link RadioCommon.TunerType})
     * @param frequency [in] 選局する周波数/単位KHz<BR>[in] frequency for tuning / KHz
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})
     * 87.5MHzを選局する場合は87500をfrequencyに設定する<BR>
     * 87500 shall be set in frequency in order to tune to 87.5MHzf
     */
    public @RadioCommon.Status int tune(int band, int tunerType, int frequency, int muteType) {

        if(RadioCommon.checkTunerType(tunerType) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_TUNE, 1, tunerType);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(RadioCommon.checkMuteType(muteType) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_TUNE, 3, muteType);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerDiagAdapter.tune(band, tunerType, frequency, muteType);

        ProgramSelector selector = ProgramSelector.createFrequencySelector(band, frequency, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        try {
            @RadioCommon.Status int result = mTuner.tune(selector, tunerType, muteType);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_TUNE, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_TUNE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_TUNE, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-seek-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * Be sure to call {@link startDiagEngineeringMode} to use this API.
     * @return {@link RadioCommon.Status}
     * @param band      [in] 選局先のWaveBand({@link RadioStandard.Band})<BR>[in] WaveBand for tuning
     * @param tunerType [in] 選局先のTuner({@link RadioCommon.TunerType})
     * @param direction [in] Seek direction({@link RadioCommon.Direction})
     */
    public @RadioCommon.Status int seek(int band, int tunerType, int direction) {

        if(RadioCommon.checkTunerType(tunerType) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SEEK, 1, tunerType);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(RadioCommon.checkDirection(direction) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SEEK, 2, direction);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerDiagAdapter.seek(band, tunerType, direction);

        try {
            @RadioCommon.Status int result = mTuner.seek(band, tunerType, direction, false);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SEEK, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SEEK, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SEEK, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Step
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-step-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * Be sure to call {@link startDiagEngineeringMode} to use this API.
     * @return {@link RadioCommon.Status}
     * @param band      [in] 選局先のWaveBand({@link RadioStandard.Band})<BR>[in] WaveBand for tuning
     * @param tunerType [in] 選局先のTuner({@link RadioCommon.TunerType})
     * @param direction [in] Step direction({@link RadioCommon.Direction})
     */
    public @RadioCommon.Status int step(int band, int tunerType, int direction) {

        if(RadioCommon.checkTunerType(tunerType) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STEP, 1, tunerType);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(RadioCommon.checkDirection(direction) == false) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STEP, 2, direction);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerDiagAdapter.step(band, tunerType, direction);

        try {
            @RadioCommon.Status int result = mTuner.step(band, tunerType, direction, false);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STEP, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STEP, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STEP, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Seekのキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-cancelSeek-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * Be sure to call {@link startDiagEngineeringMode} to use this API.
     * 要求をキャンセルし、要求前のStationに復帰します。
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int cancelSeek() {

        CyclicLogTunerDiagAdapter.cancelSeek();

        try {
            @RadioCommon.Status int result = mTuner.cancel(RadioManager.CANCEL_TYPE_CANCEL);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSEEK, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSEEK, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSEEK, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Seekのストップ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-stopSeek-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * Be sure to call {@link startDiagEngineeringMode} to use this API.
     * 要求をキャンセルし、現在のStationに復帰します。
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int stopSeek() {

        CyclicLogTunerDiagAdapter.stopSeek();

        try {
            @RadioCommon.Status int result = mTuner.cancel(RadioManager.CANCEL_TYPE_STOP);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSEEK, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSEEK, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSEEK, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Stepのキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-cancelStep-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * Be sure to call {@link startDiagEngineeringMode} to use this API.
     * 要求をキャンセルし、要求前のStationに復帰します。
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int cancelStep() {

        CyclicLogTunerDiagAdapter.cancelStep();

        try {
            @RadioCommon.Status int result = mTuner.cancel(RadioManager.CANCEL_TYPE_CANCEL);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSTEP, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSTEP, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSTEP, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Stepのストップ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-stopStep-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * Be sure to call {@link startDiagEngineeringMode} to use this API.
     * 要求をキャンセルし、現在のStationに復帰します。
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int stopStep() {

        CyclicLogTunerDiagAdapter.stopStep();

        try {
            @RadioCommon.Status int result = mTuner.cancel(RadioManager.CANCEL_TYPE_STOP);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSTEP, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSTEP, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSTEP, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-setBand-V01#
     * <p>
     * {@link RadioStandard.BAND_OFF}を指定した場合はMuteされます<BR>
     * Radio以外のアプリケーションに切り替える場合に{@link RadioStandard.BAND_OFF}を指定下さい。
     * @return {@link RadioCommon.Status}
     * @param band  [in] WaveBand種別({@link RadioStandard.Band})
     */
    public @RadioCommon.Status int setBand(@RadioStandard.Band int band) {

        CyclicLogTunerDiagAdapter.setBand(band);

        try {
            @RadioCommon.Status int result = mTuner.setBand(band);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SETBAND, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SETBAND, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SETBAND, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * カレント放送局情報取得<BR>
     * Get current station information.
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getProgramInformation-V01#
     * <p>
     * カレント放送局情報の取得を行う
     * @return {@link RadioManager.ProgramInfo}
     */
    public RadioManager.ProgramInfo getProgramInformation() {

        CyclicLogTunerDiagAdapter.getProgramInformation();

        try {
            RadioManager.ProgramInfo info = mTuner.getProgramInformation();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETPROGRAMINFORMATION);
            return info;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETPROGRAMINFORMATION, 0);
            return null;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETPROGRAMINFORMATION, 1);
            return null;
        }
    }

    /**
     * TunerICデバイスのレジスタ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-writeDevice-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} to use this API.<BR>
     * TunerICデバイスのレジスタの書き込みを行います
     * @return {@link RadioCommon.Status}
     * @param length    [in] 書き込むデータの長さ(最大サイズ65535)
     * @param writeData [in] 書き込むデータ<BR>
     */
    public @RadioCommon.Status int writeDevice(int length, String writeData){

        if((length < TUNERIC_LENGTH_MIN) || (TUNERIC_LENGTH_MAX < length)) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_WRITEDEVICE, 0, length);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        if(writeData == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_WRITEDEVICE, 1, 0);
            return RadioCommon.STATUS_BAD_VALUE;
        }

        CyclicLogTunerDiagAdapter.writeDevice(length, writeData);

        try {
            @RadioCommon.Status int result = mTuner.writeDevice(length, writeData);
            CyclicLogCommon.managerApiResult(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_WRITEDEVICE, result);
            return result;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_WRITEDEVICE, 0);
            return RadioCommon.STATUS_INVALID_OPERATION;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_WRITEDEVICE, 1);
            return RadioCommon.STATUS_DEAD_OBJECT;
        }
    }

    /**
     * TunerICデバイスのレジスタ読み込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-readDevice-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} to use this API.<BR>
     * TunerICデバイスのレジスタの読み込みを行います<BR>
     * @return {@link RadioManager.DeviceReadData}
     * @param length        [in] 読み込むデータの長さ(最大サイズ65535)
     * @param readData      [in] 読み込むデータ
     */
    public RadioManager.DeviceReadData readDevice(int length, String readData) {

        if((length < TUNERIC_LENGTH_MIN) || (TUNERIC_LENGTH_MAX < length)) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_READDEVICE, 0, length);
            throw new IllegalArgumentException("readDevice");
        }

        if(readData == null) {
            CyclicLogCommon.managerApiBadValue(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_READDEVICE, 1, 0);
            throw new IllegalArgumentException("readDevice");
        }

        CyclicLogTunerDiagAdapter.readDevice(length, readData);

        try {
            RadioManager.DeviceReadData deviceReadData = mTuner.readDevice(length, readData);
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_READDEVICE);
            return deviceReadData;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_READDEVICE, 0);
            return null;
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_READDEVICE, 1);
            return null;
        }
    }

    /**
     * Tunerのステータスを取得<BR>
     * Get Tuner Status
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getTunerUseState-V01#
     * <p>
     * Tunerのステータスを取得します。<BR>
     * Get the status of Tuner.<BR>
     * このI/Fはハードウェア調整のツールで使用されます。<BR>
     * This interface is used by hardware adjustment tools.
     * @return Tuner Status
     */
    public List<RadioManager.TunerUseStatus> getTunerUseState() {

        CyclicLogTunerDiagAdapter.getTunerUseState();

        try {
            List<RadioManager.TunerUseStatus> list = mTuner.getTunerUseState();
            CyclicLogCommon.managerApiEndCommunication(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETTUNERUSESTATE);
            return list;
        } catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETTUNERUSESTATE, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETTUNERUSESTATE, 1);
            return Collections.emptyList();
        }
    }

    /**
     * Vendorのステータスを取得<BR>
     * Get Vendor Status
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiagAdapter-getVendorStatus-V01#
     * <p>
     * Vendorのステータスを取得します。<BR>
     * Get the status of Vendor.<BR>
     * このI/Fはハードウェア調整のツールで使用されます。<BR>
     * This interface is used by hardware adjustment tools.
     * @return Vendor Status
     * @param type  [in] Vendor Status type
     */
    @Override
    public List<String> getVendorStatus(int type) {

        CyclicLogTunerDiagAdapter.getVendorStatus();
        try{
            List<String> list = mTuner.getVendorStatus(type);
            return list;
        }catch (IllegalStateException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "Can't function:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETVENDORSTATUS, 0);
            return Collections.emptyList();
        } catch (RemoteException e) {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "service died:" + e);
            CyclicLogCommon.managerApiErrorRoute(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETVENDORSTATUS, 1);
            return Collections.emptyList();
        }
    }
}