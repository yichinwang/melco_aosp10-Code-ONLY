/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;

/**
 * TunerDiagAdapter用サイクリックログ
 * <p>
 * for framework use only
 */
public class CyclicLogTunerDiagAdapter {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-CyclicLogTunerDiagAdapter-V01#
     */
    private CyclicLogTunerDiagAdapter() {
    }

    /**
     * Close Session
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-close-V01#
     */
    public static void close() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CLOSE);
    }

    /**
     * Is Session closed state?
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-isClosed-V01#
     */
    public static void isClosed(boolean flg) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "isClosed:" + flg);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_ISCLOSED, flg);
    }

    /**
     * Diag/EngineeringMode開始
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-startDiagEngineeringMode-V01#
     * @param diagMode [in] DiagMode設定({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagMode})
     */
    public static void startDiagEngineeringMode(@RadioManager.DiagMode int diagMode) {
        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "startDiagEngineeringMode:"
            + "diagMode:" + diagMode
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
            LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STARTDIAGENGINEERINGMODE, diagMode);

        // Config Log
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG,
            LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STARTDIAGENGINEERINGMODE, diagMode);
    }

    /**
     * Diag/EngineeringMode終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-endDiagEngineeringMode-V01#
     * @param diagMode [in] 終了を要求した機能({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.DiagMode})
     */
    public static void endDiagEngineeringMode(@RadioManager.DiagMode int diagMode) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "endDiagEngineeringMode:"
            + "diagMode:" + diagMode
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
            LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_ENDDIAGENGINEERINGMODE, diagMode);

        // Config Log
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG,
            LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_ENDDIAGENGINEERINGMODE, diagMode);
    }

    /**
     * FMの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-getSignalQualityFm-V01#
     */
    public static void getSignalQualityFm() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getSignalQualityFm");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYFM);
    }

    /**
     * AMの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-getSignalQualityAm-V01#
     */
    public static void getSignalQualityAm() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getSignalQualityAm");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYAM);
    }

    /**
     * DABの受信品質を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-getSignalQualityDab-V01#
     */
    public static void getSignalQualityDab() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getSignalQualityDab");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYDAB);
    }

    /**
     * antenna状態を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-getAntennaStatus-V01#
     */
    public static void getAntennaStatus() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getAntennaStatus");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETANTENNASTATUS);
    }

    /**
     * Radioの受信時間を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-getRadioHistoricalData-V01#
     */
    public static void getRadioHistoricalData() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getRadioHistoricalData");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETRADIOHISTORICALDATA);
    }

    /**
     * 周波数選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-tune-V01#
     * @param band      [in] 選局先のWaveBand({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     * @param tunerType [in] 選局先のTuner({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.TunerType})
     * @param frequency [in] 選局する周波数/単位KHz
     * @param muteType  [in] ミュート種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.MuteType})
     */
    public static void tune(int band, int tunerType, int frequency, int muteType) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "tune:"
            + "band:" + band
            + ", tunerType:" + tunerType
            + ", frequency:" + frequency
            + ", muteType:" + muteType
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_TUNE);
        cyclicData.put(band);
        cyclicData.put((byte)tunerType);
        cyclicData.put(frequency);
        cyclicData.put((byte)muteType);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-seek-V01#
     * @param band      [in] 選局先のWaveBand({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})<BR>[in] WaveBand for tuning
     * @param tunerType [in] 選局先のTuner({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.TunerType})
     * @param direction [in] Seek direction({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.Direction})
     */
    public static void seek(int band, int tunerType, int direction) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "seek:"
            + "band:" + band
            + ", tunerType:" + tunerType
            + ", direction:" + direction
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SEEK);
        cyclicData.put(band);
        cyclicData.put((byte)tunerType);
        cyclicData.put((byte)direction);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Step
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-step-V01#
     * @param band      [in] 選局先のWaveBand({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})<BR>[in] WaveBand for tuning
     * @param tunerType [in] 選局先のTuner({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.TunerType})
     * @param direction [in] Step direction({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.Direction})
     */
    public static void step(int band, int tunerType, int direction) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "step:"
            + "band:" + band
            + ", band:" + tunerType
            + ", direction:" + direction
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STEP);
        cyclicData.put(band);
        cyclicData.put((byte)tunerType);
        cyclicData.put((byte)direction);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Seekのキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-cancelSeek-V01#
     */
    public static void cancelSeek() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "cancelSeek");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSEEK);
    }

    /**
     * Seekのストップ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-stopSeek-V01#
     */
    public static void stopSeek() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "stopSeek");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSEEK);
    }

    /**
     * Stepのキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-cancelStep-V01#
     */
    public static void cancelStep() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "cancelStep");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_CANCELSTEP);
    }

    /**
     * Stepのストップ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-stopStep-V01#
     */
    public static void stopStep() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "stopStep");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_STOPSTEP);
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-setBand-V01#
     * @param band  [in] WaveBand種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     */
    public static void setBand(@RadioStandard.Band int band) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "setBand:"
            + "band:" + band
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_SETBAND);
        cyclicData.put(band);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * カレント放送局情報取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-getProgramInformation-V01#
     */
    public static void getProgramInformation() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getProgramInformation");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETPROGRAMINFORMATION);
    }

    /**
     * TunerICデバイスのレジスタ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-writeDevice-V01#
     * @param length    [in] 書き込むデータの長さ(最大サイズ65535)
     * @param writeData [in] 書き込むデータ
     */
    public static void writeDevice(int length, @NonNull String writeData){

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "writeDevice:"
            + ", length" + length
            + ", writeData" + writeData
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_WRITEDEVICE);
        cyclicData.put(length);
        cyclicData.putString16Byte(writeData);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * TunerICデバイスのレジスタ読み込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-CyclicLogTunerDiagAdapter-V01#
     * @param length        [in] 読み込むデータの長さ(最大サイズ65535)
     * @param readData      [in] 読み込むデータ
     */
    public static void readDevice(int length, @NonNull String readData) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "readDevice:"
            + ", length" + length
            + ", readData" + readData
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_READDEVICE);
        cyclicData.put(length);
        cyclicData.putString16Byte(readData);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Tunerのステータス変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-CyclicLogTunerDiagAdapter-V01#
     */
    public static void getTunerUseState() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getTunerUseState");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETTUNERUSESTATE);
    }

    /**
     * Vendorのステータス変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagAdapter-CyclicLogTunerDiagAdapter-V01#
     */
    public static void getVendorStatus(){
        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER, "getVendorStatus");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGADAPTER_GETVENDORSTATUS);
    }
}