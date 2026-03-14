/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import java.util.List;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * TunerDiag用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogTunerDiag {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-CyclicLogTunerDiag-V01#
     */
    private CyclicLogTunerDiag() {
    }

    /**
     * Sessionのクローズ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-close-V01#
     */
    public static void close() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CLOSE);
    }

    /**
     * Sessionがcloseされているか？
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-isClosed-V01#
     * @param flg   [in] closeフラグ
     */
    public static void isClosed(boolean flg) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "isClosed");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_ISCLOSED, flg);
    }

    /**
     * Diag/EngineeringMode開始
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-startDiagEngineeringMode-V01#
     * @param hwDiagMode              [in] DiagMode設定
     */
    public static void startDiagEngineeringMode(byte hwDiagMode) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "startDiagEngMode:"
            + "hwDiagMode:" + hwDiagMode
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_STARTDIAGENGINEERINGMODE, hwDiagMode);
    }

    /**
     * Diag/EngineeringMode終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-endDiagEngineeringMode-V01#
     * @param diagMode              [in] 終了を要求した機能
     */
    public static void endDiagEngineeringMode(@RadioManager.DiagMode int diagMode) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "stopDiagEngMode:" + diagMode);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_ENDDIAGENGINEERINGMODE, diagMode);
    }

    /**
     * FMの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getSignalQualityFm-V01#
     */
    public static void getSignalQualityFm() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getSignalQualityFM");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYFM);
    }

    /**
     * FMの受信品質を取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getSignalQualityFmForResult-V01#
     * @param result        [in] APIの結果
     * @param qualitys      [in] FMの受信品質
     */
    public static void getSignalQualityFmForResult(int result, @NonNull List<RadioManager.DiagFmSignalQuality> qualitys) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getSignalQualityFmForResult:"
            + "result:" + result
            + ", quality:" + qualitys.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYFM, result);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYFM, qualitys.size());

        for(RadioManager.DiagFmSignalQuality quality : qualitys) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYFM);

            cyclicDataFilter.put((byte)quality.getTypeTuner());
            cyclicDataFilter.put(quality.getFrequency());
            cyclicDataFilter.put(quality.getLevel());
            cyclicDataFilter.put(quality.getMutipath());
            cyclicDataFilter.put(quality.getUsn());
            cyclicDataFilter.put(quality.getIfKHz());
            cyclicDataFilter.put(quality.getBw());
            cyclicDataFilter.put(quality.getMod());
            cyclicDataFilter.put(quality.getInputAgc());
            cyclicDataFilter.put(quality.getFeadbackAgc());
            cyclicDataFilter.put(quality.getLevelMain());
            cyclicDataFilter.put(quality.getLevelSub());
            cyclicDataFilter.put(quality.getQLevel());
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYFM);
    }

    /**
     * AMの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getSignalQualityAm-V01#
     */
    public static void getSignalQualityAm() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getSignalQualityAM");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYAM);
    }

    /**
     * AMの受信品質を取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getSignalQualityAmForResult-V01#
     * @param result        [in] APIの結果
     * @param qualitys      [in] AMの受信品質
     */
    public static void getSignalQualityAmForResult(int result, @NonNull List<RadioManager.DiagAmSignalQuality> qualitys) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getSignalQualityAmForResult:"
            + "result:" + result
            + ", quality:" + qualitys.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYAM, result);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYAM, qualitys.size());

        for(RadioManager.DiagAmSignalQuality quality : qualitys) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYAM);

            cyclicDataFilter.put(quality.getFrequency());
            cyclicDataFilter.put(quality.getLevel());
            cyclicDataFilter.put(quality.getAdjacent());
            cyclicDataFilter.put(quality.getIfKHz());
            cyclicDataFilter.put(quality.getCoChannel());
            cyclicDataFilter.put(quality.getMod());
            cyclicDataFilter.put(quality.getInputAgc());
            cyclicDataFilter.put(quality.getFeadbackAgc());
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYAM);
    }

    /**
     * DABの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getSignalQualityDab-V01#
     */
    public static void getSignalQualityDab() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getSignalQualityDAB");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYDAB);
    }

    /**
     * DABの受信品質を取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getSignalQualityDabForResult-V01#
     * @param result        [in] APIの結果
     * @param qualitys      [in] DABの受信品質
     */
    public static void getSignalQualityDabForResult(int result, @NonNull List<RadioManager.DiagDabSignalQuality> qualitys) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getSignalQualityDabForResult:"
            + "result:" + result
            + ", quality:" + qualitys.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYDAB, result);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYDAB, qualitys.size());

        for(RadioManager.DiagDabSignalQuality quality : qualitys) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYDAB);

            cyclicDataFilter.put((byte)quality.getTypeTuner());
            cyclicDataFilter.put(quality.getFrequency());
            cyclicDataFilter.put(quality.getLevel());
            cyclicDataFilter.put(quality.getLeveldbm());
            cyclicDataFilter.put(quality.getSn());
            cyclicDataFilter.put(quality.getBerSignificant());
            cyclicDataFilter.put(quality.getBerExponent());
            cyclicDataFilter.put(quality.getEnsembleId());
            cyclicDataFilter.put(quality.getEcc());
            cyclicDataFilter.put(quality.getSid());
            cyclicDataFilter.put(quality.getDecodingStatus());
            cyclicDataFilter.put(quality.getAudioTuner());
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYDAB);
    }

    /**
     * antenna状態を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getAntennaStatus-V01#
     */
    public static void getAntennaStatus() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getAntennaStatus");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETANTENNASTATUS);
    }

    /**
     * antenna状態を取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getAntennaStatusForResult-V01#
     * @param result    [in] APIの結果
     * @param statuses  [in] antenna状態
     */
    public static void getAntennaStatusForResult(int result, @NonNull List<RadioManager.DiagAntennaStatus> statuses) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getAntennaStatusForResult:"
            + "result:" + result
            + ", statuses:" + statuses.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETANTENNASTATUS, result);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETANTENNASTATUS, statuses.size());

        for(RadioManager.DiagAntennaStatus status : statuses) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETANTENNASTATUS);

            cyclicDataFilter.put(status.getFrequency());
            cyclicDataFilter.put((byte)status.getAntenna());
            cyclicDataFilter.put(status.getPhantomSupplyVoltage());
            cyclicDataFilter.put(status.getPhantomSupplyCurrent());
            cyclicDataFilter.put((byte)status.getAntennaStatus());
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETANTENNASTATUS);
    }

    /**
     * Radioの受信時間を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getRadioHistoricalData-V01#
     */
    public static void getRadioHistoricalData() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getRadioHistoricalData");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETRADIOHISTORICALDATA);
    }

    /**
     * Radioの受信時間を取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getRadioHistoricalDataForResult-V01#
     * @param result    [in] APIの結果
     * @param data      [in] 受信時間
     */
    public static void getRadioHistoricalDataForResult(int result, @NonNull List<RadioManager.DiagHistoricalData> data) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getRadioHistoricalDataForResult:"
            + "result:" + result
            + ", data:" + data.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETRADIOHISTORICALDATA, result);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETRADIOHISTORICALDATA, data.size());

        for(RadioManager.DiagHistoricalData time : data) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETRADIOHISTORICALDATA);

            cyclicDataFilter.put(time.getBand());
            cyclicDataFilter.put(time.getTotalusagetime());
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETRADIOHISTORICALDATA);
    }

    /**
     * 周波数選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-tune-V01#
     * @param hwSelector    [in] 放送局識別情報
     * @param hwTunerType   [in] 選局先のTuner
     * @param hwMute        [in] ミュート種別
     */
    public static void tune(t_MeProgramSelector hwSelector, byte hwTunerType, byte hwMute) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "tune:"
            + "band:" + hwSelector.band
            + ", PId.type:" + hwSelector.primaryId.type
            + ", PId.value:" + hwSelector.primaryId.value
            + ", SId:" + hwSelector.secondaryIds.toString()
            + ", hwTunerType:" + hwTunerType
            + ", hwMute:" + hwMute
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_TUNE);
        cyclicData.put(hwSelector.band);
        cyclicData.put(hwSelector.primaryId.type);
        cyclicData.put(hwSelector.primaryId.value);
        cyclicData.put(hwTunerType);
        cyclicData.put(hwMute);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-seek-V01#
     * @param hwDirection           [in] Seek direction
     * @param skipSubChannel        [in] SubChannelをスキップするか？
     * @param hwBand                [in] WaveBand種別
     * @param hwTunerType           [in] Tuner種別
     */
    public static void seek(boolean hwDirection, boolean skipSubChannel, int hwBand, byte hwTunerType) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "seek:"
            + "direction:" + hwDirection
            + ", skipSubChannel:" + skipSubChannel
            + ", hwBand:" + hwBand
            + ", hwTunerType:" + hwTunerType
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SEEK);
        cyclicData.put(hwDirection);
        cyclicData.put(skipSubChannel);
        cyclicData.put(hwBand);
        cyclicData.put(hwTunerType);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Step
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-step-V01#
     * @param hwDirection           [in] Seek direction
     * @param skipSubChannel        [in] SubChannelをスキップするか？
     * @param hwBand                [in] WaveBand種別
     * @param hwTunerType           [in] Tuner種別
     */
    public static void step(boolean hwDirection, boolean skipSubChannel, int hwBand, byte hwTunerType) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "step:"
            + "direction:" + hwDirection
            + ", skipSubChannel:" + skipSubChannel
            + ", hwBand:" + hwBand
            + ", hwTunerType:" + hwTunerType
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_STEP);
        cyclicData.put(hwDirection);
        cyclicData.put(skipSubChannel);
        cyclicData.put(hwBand);
        cyclicData.put(hwTunerType);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 選局キャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-cancel-V01#
     * @param hwCancelType           [in] cancel種別
     */
    public static void cancel(byte hwCancelType) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "cancel:"
            + "hwCancelType:" + hwCancelType
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_CANCEL, hwCancelType);
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-setBand-V01#
     * @param hwBand           [in] WaveBand種別
     */
    public static void setBand(int hwBand) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "setBand:"
            + "hwBand:" + hwBand
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_SETBAND, hwBand);
    }

    /**
     * カレント放送局情報取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getProgramInformation-V01#
     */
    public static void getProgramInformation() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getProgramInformation");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETPROGRAMINFORMATION);

    }

    /**
     * カレント放送局情報取得のAPI結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getProgramInformationForResult-V01#
     * @param result    [in] APIの結果
     * @param info      [in] {@link RadioManager.ProgramInfo}
     */
    public static void getProgramInformationForResult(int result, @NonNull RadioManager.ProgramInfo info) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getProgramInformationForResult:"
            + "result:" + result
            + "info:" + info.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETPROGRAMINFORMATION, result);

        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETPROGRAMINFORMATION, info);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * TunerICデバイスのレジスタ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-writeDevice-V01#
     * @param length           [in] 書き込むデータの長さ
     * @param writeData        [in] 書き込むデータ
     */
    public static void writeDevice(int length, @NonNull String writeData) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "writeDevice:"
            + "length:" + length
            + ", writeData:" + writeData
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_WRITEDEVICE);
        cyclicData.put(length);
        cyclicData.putString8Byte(writeData);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * TunerICデバイスのレジスタ読み込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-readDevice-V01#
     * @param length           [in] 書き込むデータの長さ
     * @param readData         [in] 書き込むデータ
     */
    public static void readDevice(int length, @NonNull String readData) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "readDevice:"
            + "length:" + length
            + ", readData:" + readData
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_READDEVICE);
        cyclicData.put(length);
        cyclicData.putString8Byte(readData);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * TunerICデバイスのレジスタ読み込みの結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-readDeviceForResult-V01#
     * @param length           [in] 書き込むデータの長さ
     * @param readData         [in] 書き込むデータ
     */
    public static void readDeviceForResult(int result, int length, @NonNull String readData) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "readDeviceForResult:"
            + "result:" + result
            + ", length:" + length
            + ", readData:" + readData
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_READDEVICE);
        cyclicData.put(result);
        cyclicData.put(length);
        cyclicData.putString8Byte(readData);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Tunerのステータス変更通知を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getTunerUseState-V01#
     */
    public static void getTunerUseState() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getTunerUseState");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETTUNERUSESTATE);
    }

    /**
     * Tunerのステータス変更通知を取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getTunerUseStateResult-V01#
     * @param result        [in] APIの結果
     * @param Status      [in] Tunerの使用状態
     */
    public static void getTunerUseStateResult(int result, @NonNull List<RadioManager.TunerUseStatus> useStatus) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getTunerUseState:"
            + "result:" + result
            + ", useStatus:" + useStatus.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETTUNERUSESTATE, result);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETTUNERUSESTATE, useStatus.size());

        for(RadioManager.TunerUseStatus status : useStatus) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETTUNERUSESTATE);

            cyclicDataFilter.put(status.getBand());
            cyclicDataFilter.put((byte)status.getTuner());
            cyclicDataFilter.put((byte)status.getStatus());
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETTUNERUSESTATE);
    }

    /**
     * Vendorのステータス変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiag-getVendorStatus-V01#
     * @param type      [in] Vendor Status type
     */
    public static void getVendorStatus(int type){
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG, "getVendorStatus:" + type);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAG_GETVENDORSTATUS, type);
    }
}
