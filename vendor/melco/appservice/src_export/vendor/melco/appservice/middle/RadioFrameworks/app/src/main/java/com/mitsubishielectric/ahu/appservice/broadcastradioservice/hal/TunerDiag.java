/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.annotation.Nullable;
import android.annotation.NonNull;
import android.os.RemoteException;
import android.util.MutableInt;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Collections;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.*;

/**
 * ITunerDiagの実装部
 */
class TunerDiag extends ITunerDiag.Stub {

    /**
     * Exclusive object
     */
    private final Object mLock = new Object();

    /**
     * Instance By RadioTunerModule
     */
    private final RadioTunerModule mModule;

    /**
     * Instance By IMelcoTunerDiag
     */
    private final IMelcoTunerDiag mHwSession;

    /**
     * Instance By TunerDiagCallback
     */
    private final TunerDiagCallback mCallback;

    /**
     * Closed state of Session
     */
    private boolean mIsClosed = false;

    /**
     * Diag Mode
     */
    private @RadioManager.DiagMode int mMode = RadioManager.DIAG_MODE_OFF;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-TunerDiag-V01#
     * param module     [in] Instance By RadioTunerModule
     * param hwSession  [in] Instance By IMelcoTunerDiag
     * param callback   [in] Instance By TunerDiagCallback
     */
    TunerDiag(@NonNull RadioTunerModule module, @NonNull IMelcoTunerDiag hwSession,
            @NonNull TunerDiagCallback callback) {
        mModule = Objects.requireNonNull(module);
        mHwSession = Objects.requireNonNull(hwSession);
        mCallback = Objects.requireNonNull(callback);
    }

    /**
     * Sessionのクローズ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-close-V01#
     * <p>
     * DiagのSessionを開放するために使用します。
     * @throws none
     */
    @Override
    public void close() throws RemoteException {
        synchronized (mLock) {
            if (mIsClosed) {
                return;
            }

            try {

                CyclicLogTunerDiag.close();

                mHwSession.close();

                CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CLOSE);

                mIsClosed = true;
            } catch (RemoteException e) {
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CLOSE, 0);
                throw new RemoteException("failed to close");
            }
        }
    }

    /**
     * Sessionがcloseされているか？
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-isClosed-V01#
     * @return {@code true} Sessionはcloseされている
     * {@code false} SessionはOpenされている
     */
    @Override
    public boolean isClosed() {
        CyclicLogTunerDiag.isClosed(mIsClosed);
        return mIsClosed;
    }

    /**
     * Diag/EngineeringMode開始
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-startDiagEngineeringMode-V01#
     * @return {@link RadioCommon.Status}
     * @param diagMode [in] DiagMode設定({@link RadioManager.DiagMode})
     */
    @Override
    public @RadioCommon.Status int startDiagEngineeringMode(@RadioManager.DiagMode int diagMode) throws RemoteException {
        synchronized (mLock) {
            // 同一モードから呼ばれた場合は即時応答
            if(diagMode == mMode){
                return RadioCommon.STATUS_OK;
            }

            checkClosed();
            checkNotUsedDiagMode();

            try {
                byte hwDiagMode = Convert.diagModeToHal(diagMode);

                CyclicLogTunerDiag.startDiagEngineeringMode(hwDiagMode);

                int halResult = mHwSession.startDiagEngMode(hwDiagMode);
                mMode = diagMode;

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_STARTDIAGENGINEERINGMODE, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported startDiagEngineeringMode:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_STARTDIAGENGINEERINGMODE, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * Diag/EngineeringMode終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-endDiagEngineeringMode-V01#
     * @return {@link RadioCommon.Status}
     * @param diagMode [in] 終了を要求した機能({@link RadioManager.DiagMode})<BR>Function that requested termination.({@link RadioManager.DiagMode})
     */
    @Override
    public int endDiagEngineeringMode(@RadioManager.DiagMode int diagMode) throws RemoteException {
        synchronized (mLock) {
            // 現在使用されていない場合に呼ばれた場合は即時応答
            if(diagMode == RadioManager.DIAG_MODE_OFF){
                return RadioCommon.STATUS_OK;
            }

            // 現在の使用中の機能と別の機能から呼ばれた場合はErrorでは即時応答
            if(diagMode != mMode){
                return RadioCommon.STATUS_INVALID_OPERATION;
            }

            checkClosed();

            CyclicLogTunerDiag.endDiagEngineeringMode(diagMode);

            int halResult = mHwSession.stopDiagEngMode();
            mMode = RadioManager.DIAG_MODE_OFF;

            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_ENDDIAGENGINEERINGMODE, halResult);

            return Convert.resultFromHal(halResult);
        }
    }

    /**
     * FMの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getSignalQualityFm-V01#
     * @return FMの受信品質
     */
    @Override
    public @Nullable List<RadioManager.DiagFmSignalQuality> getSignalQualityFm() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            CyclicLogTunerDiag.getSignalQualityFm();

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableObject<List<RadioManager.DiagFmSignalQuality>> halQualitys = new MutableObject<>();
            mHwSession.getSignalQualityFM((int result, ArrayList<t_MeFMSignalQuality> qualitys) -> {
                halResult.value = result;
                halQualitys.value = Convert.aryDiagFmSignalQualityFromHal(qualitys);
            });

            CyclicLogTunerDiag.getSignalQualityFmForResult(halResult.value, halQualitys.value);

            try {
                Convert.throwErrorResult("getSignalQualityFm", halResult.value);
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYFM, 0);
                return Collections.emptyList();
            }

            return halQualitys.value;
        }
    }

    /**
     * AMの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getSignalQualityAm-V01#
     * @return AMの受信品質
     */
    @Override
    public @Nullable List<RadioManager.DiagAmSignalQuality> getSignalQualityAm() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            CyclicLogTunerDiag.getSignalQualityAm();

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableObject<List<RadioManager.DiagAmSignalQuality>> halQualitys = new MutableObject<>();
            mHwSession.getSignalQualityAM((int result, ArrayList<t_MeAMSignalQuality> qualitys) -> {
                halResult.value = result;
                halQualitys.value = Convert.aryDiagAmSignalQualityFromHal(qualitys);
            });

            CyclicLogTunerDiag.getSignalQualityAmForResult(halResult.value, halQualitys.value);

            try {
                Convert.throwErrorResult("getSignalQualityAm", halResult.value);
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYAM, 0);
                return Collections.emptyList();
            }

            return halQualitys.value;
        }
    }

    /**
     * DABの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getSignalQualityDab-V01#
     * @return DABの受信品質
     */
    @Override
    public @Nullable List<RadioManager.DiagDabSignalQuality> getSignalQualityDab() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            CyclicLogTunerDiag.getSignalQualityDab();

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableObject<List<RadioManager.DiagDabSignalQuality>> halQualitys = new MutableObject<>();
            mHwSession.getSignalQualityDAB((int result, ArrayList<t_MeDABSignalQuality> qualitys) -> {
                halResult.value = result;
                halQualitys.value = Convert.aryDiagDabSignalQualityFromHal(qualitys);
            });

            CyclicLogTunerDiag.getSignalQualityDabForResult(halResult.value, halQualitys.value);

            try {
                Convert.throwErrorResult("getSignalQualityDab", halResult.value);
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYDAB, 0);
                return Collections.emptyList();
            }

            return halQualitys.value;
        }
    }

    /**
     * antenna状態を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getAntennaStatus-V01#
     * @return antenna状態
     */
    @Override
    public @Nullable List<RadioManager.DiagAntennaStatus> getAntennaStatus() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            CyclicLogTunerDiag.getAntennaStatus();

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableObject<List<RadioManager.DiagAntennaStatus>> halAntennaStatus = new MutableObject<>();
            mHwSession.getAntennaStatus((int result, ArrayList<t_MeAntennaStatus> qualitys) -> {
                halResult.value = result;
                halAntennaStatus.value = Convert.aryDiagAntennaStatusFromHal(qualitys);
            });

            CyclicLogTunerDiag.getAntennaStatusForResult(halResult.value, halAntennaStatus.value);

            try {
                Convert.throwErrorResult("getAntennaStatus", halResult.value);
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETANTENNASTATUS, 0);
                return Collections.emptyList();
            }

            return halAntennaStatus.value;
        }
    }

    /**
     * Radioの受信時間を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getRadioHistoricalData-V01#
     * @return Radioの受信時間
     */
    @Override
    public @Nullable List<RadioManager.DiagHistoricalData> getRadioHistoricalData() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            CyclicLogTunerDiag.getRadioHistoricalData();

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableObject<List<RadioManager.DiagHistoricalData>> data = new MutableObject<>();
            mHwSession.getRadioHistoricalData((int result, ArrayList<t_MeRadioHistoricalData> historicalData) -> {
                halResult.value = result;
                data.value = Convert.aryHistoricalDataFromHal(historicalData);
            });

            CyclicLogTunerDiag.getRadioHistoricalDataForResult(halResult.value, data.value);

            try {
                Convert.throwErrorResult("getRadioHistoricalData", halResult.value);
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETRADIOHISTORICALDATA, 0);
                return Collections.emptyList();
            }

            return data.value;
        }
    }

    /**
     * 周波数選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-tune-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * @return {@link RadioCommon.Status}
     * @param selector  [in] 放送局のIDセット
     * @param tunerType [in] 選局先のTuner({@link RadioCommon.TunerType})
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})
     * 87.5MHzを選局する場合は87500をfrequencyに設定する
     */
    @Override
    public @RadioCommon.Status int tune(
        @NonNull ProgramSelector selector,
        @RadioCommon.TunerType int tunerType,
        @RadioCommon.MuteType int muteType) throws RemoteException {
        synchronized (mLock) {
            checkClosed();
            checkUsedDiagMode();

            try {

                t_MeProgramSelector hwSelector = Convert.programSelectorToHal(selector);
                byte hwTunerType = Convert.tunerTypeToHal(tunerType);
                byte hwMute = Convert.muteTypeToHal(muteType);

                CyclicLogTunerDiag.tune(hwSelector, hwTunerType, hwMute);

                int halResult = mHwSession.tune(hwSelector, hwTunerType, hwMute);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_TUNE, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported to tune:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_TUNE, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-seek-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * @return {@link RadioCommon.Status}
     * @param band              [in] 選局先のWaveBand({@link RadioStandard.Band})
     * @param tunerType         [in] 選局先のTuner({@link RadioCommon.TunerType})
     * @param direction         [in] Seek direction({@link RadioCommon.Direction})
     * @param skipSubChannel    [in] SubChannelをスキップするか？
     */
    @Override
    public @RadioCommon.Status int seek(
        @RadioStandard.Band int band,
        @RadioCommon.TunerType int tunerType,
        @RadioCommon.Direction int direction,
        boolean skipSubChannel) throws RemoteException {
        synchronized (mLock) {
            checkClosed();
            checkUsedDiagMode();

            try {
                boolean hwDirection = Convert.directionToHal(direction);
                int hwBand = Convert.bandTypeToHal(band);
                byte hwTunerType = Convert.tunerTypeToHal(tunerType);

                CyclicLogTunerDiag.seek(hwDirection, skipSubChannel, hwBand, hwTunerType);

                int halResult = mHwSession.seek(
                    hwDirection,
                    skipSubChannel,
                    hwBand,
                    hwTunerType);

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SEEK, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported to seek:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SEEK, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * Step
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-step-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * @return {@link RadioCommon.Status}
     * @param band              [in] 選局先のWaveBand({@link RadioStandard.Band})
     * @param tunerType         [in] 選局先のTuner({@link RadioCommon.TunerType})
     * @param direction         [in] Step direction({@link RadioCommon.Direction})
     * @param skipSubChannel    [in] SubChannelをスキップするか？
     */
    @Override
    public @RadioCommon.Status int step(
        @RadioStandard.Band int band,
        @RadioCommon.TunerType int tunerType,
        @RadioCommon.Direction int direction,
        boolean skipSubChannel) throws RemoteException {
        synchronized (mLock) {
            checkClosed();
            checkUsedDiagMode();

            try {
                boolean hwDirection = Convert.directionToHal(direction);
                int hwBand = Convert.bandTypeToHal(band);
                byte hwTunerType = Convert.tunerTypeToHal(tunerType);

                CyclicLogTunerDiag.step(hwDirection, skipSubChannel, hwBand, hwTunerType);

                int halResult = mHwSession.step(
                    Convert.directionToHal(direction),
                    skipSubChannel,
                    Convert.bandTypeToHal(band),
                    Convert.tunerTypeToHal(tunerType));

                CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SEEK, halResult);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported to step:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_STEP, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * 選局キャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-cancel-V01#
     * <p>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * scan()・step()・seek()による動作をキャンセルする<BR>
     * {@code CANCEL_TYPE_CANCEL} 処理開始前のStationにキャンセル
     * {@code CANCEL_TYPE_STOP} 現在のStationでキャンセル
     * @return {@link RadioCommon.Status}
     * @param cancelType [in] cancel種別({@link RadioManager.CancelType})
     */
    @Override
    public @RadioCommon.Status int cancel(@RadioManager.CancelType int cancelType) throws RemoteException {
        synchronized (mLock) {
            checkClosed();
            checkUsedDiagMode();

            try {
                byte hwCancelType = Convert.cancelTypeToHal(cancelType);

                CyclicLogTunerDiag.cancel(hwCancelType);

                mHwSession.cancel(hwCancelType);

                CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CANCEL);
            } catch (RemoteException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Failed to cancel" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CANCEL, 0);
                return RadioCommon.STATUS_INVALID_OPERATION;
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported to cancel:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CANCEL, 1);
                return RadioCommon.STATUS_UNSUPPORTED;
            }

            return RadioCommon.STATUS_OK;
        }
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-setBand-V01#
     * <p>
     * {@link RadioStandard.BAND_OFF}を指定した場合はMuteされます<BR>
     * Radio以外のアプリケーションに切り替える場合に{@link RadioStandard.BAND_OFF}を指定下さい。
     * @return {@link RadioCommon.Status}
     * @param band  [in] WaveBand種別({@link RadioStandard.Band})
     */
    @Override
    public @RadioCommon.Status int setBand(@RadioStandard.Band int band) throws RemoteException {
        synchronized (mLock) {
            checkClosed();
            checkUsedDiagMode();

            try {
                int hwBand = Convert.bandTypeToHal(band);

                CyclicLogTunerDiag.setBand(hwBand);

                int halResult = mHwSession.setBand(hwBand);

                CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SETBAND);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported to setBand:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SETBAND, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * カレント放送局情報取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getProgramInformation-V01#
     * <p>
     * カレント放送局情報の取得を行う
     * @return {@link RadioManager.ProgramInfo}
     */
    @Override
    public RadioManager.ProgramInfo getProgramInformation() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            try {

                CyclicLogTunerDiag.getProgramInformation();

                MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
                MutableObject<RadioManager.ProgramInfo> info = new MutableObject<>();
                mHwSession.getProgramInformation((result, hwInfo) -> {
                    halResult.value = result;
                    info.value = Convert.programInfoFromHal(hwInfo);
                });

                CyclicLogTunerDiag.getProgramInformationForResult(halResult.value, info.value);

                Convert.throwErrorResult("getProgramInformation", halResult.value);

                return info.value;
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETPROGRAMINFORMATION, 0);
                return null;
            }
        }
    }

    /**
     * TunerICデバイスのレジスタ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-writeDevice-V01#
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * TunerICデバイスのレジスタの書き込みを行います
     * @return {@link RadioCommon.Status}
     * @param length    [in] 書き込むデータの長さ(最大サイズ65535)
     * @param writeData [in] 書き込むデータ<BR>
     */
    @Override
    public @RadioCommon.Status int writeDevice(int length, String writeData) throws RemoteException {
        synchronized (mLock) {
            checkClosed();
            checkUsedDiagMode();

            CyclicLogTunerDiag.writeDevice(length, writeData);

            try {
                int halResult = mHwSession.deviceWrite(length, writeData);

                CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SETBAND);

                return Convert.resultFromHal(halResult);
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported to writeDevice:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_WRITEDEVICE, 0);
                return RadioCommon.STATUS_UNSUPPORTED;
            }
        }
    }

    /**
     * TunerICデバイスのレジスタ読み込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-readDevice-V01#
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること
     * TunerICデバイスのレジスタの読み込みを行います
     * @return {@link RadioManager.DeviceReadData}
     * @param length        [in] 読み込むデータの長さ(最大サイズ65535)
     * @param readData      [in] 読み込むデータ
     */
    @Override
    @SuppressWarnings("unchecked")
    public RadioManager.DeviceReadData readDevice(int length, String readData) throws RemoteException {
        synchronized (mLock) {
            checkClosed();
            checkUsedDiagMode();

            CyclicLogTunerDiag.readDevice(length, readData);

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableInt halLength = new MutableInt(0);
            MutableObject halReadData = new MutableObject();
            try {
                mHwSession.deviceRead(length, readData, (result, hwlength, hwreadData) -> {
                    halResult.value = result;
                    halLength.value = hwlength;
                    halReadData.value = hwreadData;
                });

                if(halReadData.value == null) {
                    CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_READDEVICE, 0);
                    return null;
                }

                CyclicLogTunerDiag.readDeviceForResult(halResult.value, halLength.value, halReadData.value.toString());

                return Convert.deviceReadDataFromHal(halResult.value, halLength.value, halReadData.value.toString());
            } catch (UnsupportedOperationException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Not Supported to readDevice:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_READDEVICE, 1);
                return null;
            }
        }
    }

    /**
     * Check if DiagMode is Off
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-checkNotUsedDiagMode-V01#
     * <p>
     * Diag機能が使用中の場合、IllegalStateExceptionを発生させる
     * @throws IllegalStateException
     */
    private void checkNotUsedDiagMode() {
        if (mMode != RadioManager.DIAG_MODE_OFF) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CHECKNOTUSEDDIAGMODE, 0);
            throw new IllegalStateException("Another module is in use");
        }
    }

    /**
     * Check if DiagMode is On
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-checkUsedDiagMode-V01#
     * <p>
     * Diag機能が未使用の場合、IllegalStateExceptionを発生させる
     * @throws IllegalStateException
     */
    private void checkUsedDiagMode() {
        if (mMode == RadioManager.DIAG_MODE_OFF) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CHECKUSEDDIAGMODE, 0);
            throw new IllegalStateException("Another module is in use");
        }
    }

    /**
     * Check if Session is closed
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-checkClosed-V01#
     * <p>
     * SessionがCloseされている場合、IllegalStateExceptionを発生させる
     * @throws IllegalStateException
     */
    private void checkClosed() {
        if (mIsClosed == true) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CHECKCLOSED, 0);
            throw new IllegalStateException("Tuner is closed, no further operations are allowed");
        }
    }

    /**
     * Tunerのステータスを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getTunerUseState-V01#
     * <p>
     * Tunerのステータスを取得します。<BR>
     * Get the status of Tuner.<BR>
     * このI/Fはハードウェア調整のツールで使用されます。<BR>
     * This interface is used by hardware adjustment tools.
     * @return Tuner Status
     */
    public List<RadioManager.TunerUseStatus> getTunerUseState() throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            CyclicLogTunerDiag.getTunerUseState();

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableObject<List<RadioManager.TunerUseStatus>> halStatus = new MutableObject<>();
            mHwSession.getTunerUseState((int result, ArrayList<t_MeTunerUseStatus> useTunerStatus) -> {
                halResult.value = result;
                halStatus.value = Convert.aryTunerUseStatusFromHal(useTunerStatus);
            });

            CyclicLogTunerDiag.getTunerUseStateResult(halResult.value, halStatus.value);

            try {
                Convert.throwErrorResult("getTunerUseState", halResult.value);
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETTUNERUSESTATE, 0);
                return Collections.emptyList();
            }

            return halStatus.value;

        }
    }

    /**
     * Vendorのステータスを取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-TunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-TunerDiag-getVendorStatus-V01#
     * <p>
     * Vendorのステータスを取得します。<BR>
     * このI/Fはハードウェア調整のツールで使用されます。
     * @return Vendor Status
     */
    public List<String> getVendorStatus(int type) throws RemoteException {
        synchronized (mLock) {
            checkClosed();

            CyclicLogTunerDiag.getVendorStatus(type);

            MutableInt halResult = new MutableInt(e_MeResult.E_ME_UNKNOWN_ERROR);
            MutableObject<List<String>> halParams = new MutableObject<>();
            mHwSession.getVendorStatus(type, (int result, ArrayList<String> vendorStatus) -> {
                halResult.value = result;
                halParams.value = Convert.aryVendorStatusFromHal(vendorStatus);
            });

            try {
                Convert.throwErrorResult("getVendorStatus", halResult.value);
            } catch (RuntimeException ex){
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "Hal Result is Bad value:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETVENDORSTATUS, 0);
                return Collections.emptyList();
            }

            return halParams.value;
        }
    }

}
