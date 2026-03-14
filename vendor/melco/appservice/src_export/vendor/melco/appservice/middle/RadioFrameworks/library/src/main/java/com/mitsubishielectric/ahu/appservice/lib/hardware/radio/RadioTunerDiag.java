/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.Nullable;

import java.util.List;

/**
 * Diag機能制御クラス<BR> Diag function Control Class
 * <p>
 * デバイス上のラジオチューナーのDiag機能を制御するインタフェースを提供する<BR>
 * Provide interface which controls Diag function of Radio Tuner on Device.<BR>
 * このクラスのインスタンスを受け取るためには{@link RadioManager.openDiagSession}を呼び出す必要があります<BR>
 * Need to call out {@link RadioManager#openDiagSession} in order to receive an instance at this class. <BR>
 * この機能はDiag/EngineeringMode/DealerModeで使用されます<BR>
 * This function is used in Diag/EngineeringMode/DealerMode<BR>
 * Diag機能を使用するために必ず{@link startDiagEngineeringMode}をコールください<BR>
 * Make sure to call {@link startDiagEngineeringMode} in order to use Diag function.<BR>
 * Diag機能のモードを終了する時に{@link endDiagEngineeringMode}をコールしてください。其のあと、他の機能がDiag機能を使用できます。<
 * Call {@link endDiagEngineeringMode} after Diag function usage has been ended so that other function can use this function.<BR>
 * RadioServiceはこのインターフェイスを使用すること<BR>
 * RadioService shall use thsi interface.
 */
public abstract class RadioTunerDiag {

    /**
     * Close Session
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-close-V01#
     * <p>
     * DiagのSessionを開放するために使用します。<BR>
     * Use this interface to open Diag Session
     * @throws none
     */
    public abstract void close();

    /**
     * Sessionがクローズされているか？<BR>
     * Is Session closed?
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-isClosed-V01#
     * @return {@code true} Session Close
     * {@code false} Session Open
     * @throws none
     */
    public abstract boolean isClosed();

    /**
     * Diag/EngineeringMode/DealerModeの開始<BR>
     * Start Diag/EngineeringMode/DealerMode
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-startDiagEngineeringMode-V01#
     * <p>
     * Diag機能を開始します<BR> Start Diag function<BR>
     * このinterfaceをコールしないとDiag機能を使用することができません。<BR>
     * Diag function cannot be used unless this interface is called.
     * @return {@link RadioCommon.Status}
     * @param diagMode [in] DiagMode設定({@link RadioManager.DiagMode})<BR> DiagMode Setting({@link RadioManager.DiagMode})
     * @throws none
     */
    public abstract @RadioCommon.Status int startDiagEngineeringMode(@RadioManager.DiagMode int diagMode);

    /**
     * Diag/EngineeringMode/DealerModeの終了<BR>
     * End Diag/EngineeringMode/DealerMode
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-endDiagEngineeringMode-V01#
     * <p>
     * Diag機能を終了します<BR> End Diag function<BR>
     * このクラスのAPIはDiag/EngineeringMode/DealerModeで共通です<BR>
     * API at this class is common in Diag/EngineeringMode/DealerMode<BR>
     * Diag機能が不要になった場合かならずこのAPIをコールください<BR>
     * Call this API whenever Diag function becomes not needed any more.
     * @return {@link RadioCommon.Status}
     * @throws none
     */
    public abstract @RadioCommon.Status int endDiagEngineeringMode(@RadioManager.DiagMode int diagMode);

    /**
     * FMの受信品質を取得<BR>
     * Get reception status of Fm
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getSignalQualityFm-V01#
     * @return FMの受信品質<BR>Reception status of FM or null
     * @throws none
     */
    public abstract @Nullable List<RadioManager.DiagFmSignalQuality> getSignalQualityFm();

    /**
     * AMの受信品質を取得<BR>
     * Get reception status of Am
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getSignalQualityAm-V01#
     * @return AMの受信品質<BR>Reception status of Am or null
     * @throws none
     */
    public abstract @Nullable List<RadioManager.DiagAmSignalQuality> getSignalQualityAm();

    /**
     * DABの受信品質を取得<BR>
     * Get reception status of Dab
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getSignalQualityDab-V01#
     * @return DABの受信品質<BR>Reception status of Dab or null
     * @throws none
     */
    public abstract @Nullable List<RadioManager.DiagDabSignalQuality> getSignalQualityDab();

    /**
     * antenna状態を取得<BR>
     * Get antenna status
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getAntennaStatus-V01#
     * @return antenna状態<BR>Antenna status or null
     * @throws none
     */
    public abstract @Nullable List<RadioManager.DiagAntennaStatus> getAntennaStatus();

    /**
     * Radioの受信時間を取得<BR>
     * Get Radio reception time
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getRadioHistoricalData-V01#
     * @return Radioの受信時間<BR>Radio reception time or null
     * @throws none
     */
    public abstract @Nullable List<RadioManager.DiagHistoricalData> getRadioHistoricalData();

    /**
     * 周波数選局<BR>
     * Frequency tuning
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-tune-V01#
     * <p>
     * 特定のTunerDeviceに周波数による選局を行います<BR> Tuning by frequency on a specific Tuner Device.
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @param band      [in] 選局先のWaveBand({@link RadioStandard.Band})<BR>
     * [in] WaveBand for Tuning({@link RadioStandard.Band})
     * @param tunerType [in] 選局先のTuner({@link RadioCommon.TunerType})<BR>
     * [in]Tuner for Tuning({@link RadioCommon.TunerType})
     * @param frequency [in] 選局する周波数/単位KHz<BR>
     * [in] Frequency/unit KHz for Tuning
     * 87.5MHzを選局する場合は87500をfrequencyに設定する<BR>
     * When tuning to 87.5MHz, set the frequency to 87500 <BR>
     * @param muteType  [in] ミュート種別({@link RadioCommon.MuteType})<BR> [in] Mute Type({@link RadioCommon.MuteType})
     * @throws none
     */
    public abstract @RadioCommon.Status int tune(
        @RadioStandard.Band int band,
        @RadioCommon.TunerType int tunerType,
        int frequency,
        @RadioCommon.MuteType int muteType);

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-seek-V01#
     * <p>
     * 次の受信可能局へSeekを行います<BR> Seek to the next available station<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @param band      [in] 選局先のWaveBand({@link RadioStandard.Band})<BR>
     * [in] WaveBand for Tuning({@link RadioStandard.Band})
     * @param tunerType [in] 選局先のTuner({@link RadioCommon.TunerType})<BR>
     * [in] Tuner for Tuning({@link RadioCommon.TunerType})
     * @param direction [in] Seek direction({@link RadioCommon.Direction})
     * @throws none
     */
    public abstract @RadioCommon.Status int seek(
        @RadioStandard.Band int band,
        @RadioCommon.TunerType int tunerType,
        @RadioCommon.Direction int direction);

    /**
     * Step
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-step-V01#
     * <p>
     * 1チャンネル分UP/DOWN方向に移動する。<BR>
     * Tune UP/DOWN for 1 Channel<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @param band      [in] 選局先のWaveBand({@link RadioStandard.Band})<BR> WaveBand for Tuning({@link RadioStandard.Band})
     * @param tunerType [in] 選局先のTuner({@link RadioCommon.TunerType})<BR> Tuner for Tuning({@link RadioCommon.TunerType})
     * @param direction [in] Step direction({@link RadioCommon.Direction})
     * @throws none
     */
    public abstract @RadioCommon.Status int step(
        @RadioStandard.Band int band,
        @RadioCommon.TunerType int tunerType,
        @RadioCommon.Direction int direction);

    /**
     * Seekのキャンセル<BR>
     * Cancel Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-cancelSeek-V01#
     * <p>
     * Seekを停止し、Seek開始前のStationへ復帰します<BR>
     * Cancel Seek and the current station is changed to the last station tuned before Seek started.<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @throws none
     */
    public abstract @RadioCommon.Status int cancelSeek();

    /**
     * Seekのストップ<BR>
     * Stop Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-stopSeek-V01#
     * <p>
     * Seekを停止します<BR> Stop Seek<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @throws none
     */
    public abstract @RadioCommon.Status int stopSeek();

    /**
     * Stepのキャンセル<BR>
     * Cancel Step
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-cancelStep-V01#
     * <p>
     * Stepを停止し、Step開始前のStationへ復帰します<BR>
     * Cancel Step and the current station is changed to the last station tuned before Step started.<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @throws none
     */
    public abstract @RadioCommon.Status int cancelStep();

    /**
     * Stepのストップ<BR>
     * Stop Step
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-stopStep-V01#
     * <p>
     * Stepを停止します<BR> Stop Step<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @throws none
     */
    public abstract @RadioCommon.Status int stopStep();

    /**
     * Bandの設定 <BR>
     * Band setting
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-setBand-V01#
     * <p>
     * WaveBandを切り替えます<BR> Switching WaveBand<BR>
     * {@link RadioStandard#BAND_OFF}を指定した場合はMuteされます<BR>
     * Mute is set when {@link RadioStandard#BAND_OFF}is specified.<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @param band  [in] WaveBand種別({@link RadioStandard.Band})<BR>WakeBand Type({@link RadioStandard.Band})
     * @throws none
     */
    public abstract @RadioCommon.Status int setBand(@RadioStandard.Band int band);

    /**
     * カレント放送局情報取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getProgramInformation-V01#
     * <p>
     * カレント放送局情報の取得を行う
     * @return {@link RadioManager.ProgramInfo}
     */
    public abstract  RadioManager.ProgramInfo getProgramInformation();

    /**
     * TunerICデバイスのレジスタ書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-writeDevice-V01#
     * <p>
     * TunerICデバイスのレジスタの書き込みを行います。<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioCommon.Status}
     * @param length    [in] 書き込むデータの長さ(最大サイズ65535)
     * @param writeData [in] 書き込むデータ
     * @throws none
     */
    public abstract @RadioCommon.Status int writeDevice(int length, String writeData);

    /**
     * TunerICデバイスのレジスタ読み込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-readDevice-V01#
     * <p>
     * TunerICデバイスのレジスタの読み込みを行います。<BR>
     * このAPIをコールする前に{@link startDiagEngineeringMode}をコールすること<BR>
     * Be sure to call {@link startDiagEngineeringMode} in advance before using this API.
     * @return {@link RadioManager.DeviceReadData}
     * @param length        [in] 読み込むデータの長さ(最大サイズ65535)
     * @param readData      [in] 読み込むデータ
     * @throws none
     */
    public abstract RadioManager.DeviceReadData readDevice(int length, String readData);

    /**
     * Tunerのステータスを取得<BR>
     * Get Tuner Status
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getTunerUseState-V01#
     * <p>
     * Tunerのステータスを取得します。<BR>
     * Get the status of Tuner.<BR>
     * このI/Fはハードウェア調整のツールで使用されます。<BR>
     * This interface is used by hardware adjustment tools.
     * @return Tuner Status
     */
    public abstract List<RadioManager.TunerUseStatus> getTunerUseState();

    /**
     * Vendorのステータスを取得<BR>
     * Get Vendor Status
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioTunerDiag-getVendorStatus-V01#
     * <p>
     * Vendorのステータスを取得します。<BR>
     * Get the status of Vendor.<BR>
     * このI/Fはハードウェア調整のツールで使用されます。<BR>
     * This interface is used by hardware adjustment tools.
     * @return Vendor Status
     * @param type  [in] Vendor Status type
     */
    public abstract List<String> getVendorStatus(int type);

    /**
     * Callbackクラス<BR>
     * Callback class
     * <p>
     * このクラスは各インターフェースの応答や通知を受信するためのコールバッククラスです。<BR>
     * This class is a callback class for receiving response and notification of each interface.
     */
    public static abstract class Callback {
        /**
         * カレント放送局情報更新通知<BR>
         * Called when program info for the current program has changed.
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTunerDiag-Callback-onCurrentProgramInfoChanged-V01#
         * <p>
         * 選局や代替周波数への切り替えなどによってCurrentStationが切り替わるときに通知されます。<BR>
         * called when the CurrentStation is changed by tuning or switching to an alternative frequency.
         * @param info  [in] カレント放送局情報 <BR> current broadcast station information
         * @throws none
         */
        public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo info) {}

        /**
         * TunerのStatus変更通知<BR>
         * Called when the state of the tuner changes.
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTunerDiag-Callback-onTunerStateChanged-V01#
         * <p>
         * SeekやScan等をHALに要求した際や完了した際などTunerの状態が更新されるたびに通知されます
         * @param tunerStatus   [in] TunerのStatus({@link RadioManager.TunerStatus})
         */
        public void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {}

        /**
         * Tunerの使用状況に変化変更通知<BR>
         * Called when the use state of the tuner changes.
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTunerDiag-Callback-onTunerUseStateChanged-V01#
         * <p>
         * Tunerの使用状況に変化があった場合に通知されます。<BR>
         * You will be notified when there is a change in the usage of Tuner.<BR>
         * このI/Fはハードウェア調整のツールで使用されます。<BR>
         * This interface is used by hardware adjustment tools.
         * @param tuners    [in] Tuner Status
         */
        public void onTunerUseStateChanged(List<RadioManager.TunerUseStatus> tuners) {}

        /**
         * Vendorの状態変化通知<BR>
         * Called when the state of the vendor info changes.
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioTunerDiag-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioTunerDiag-Callback-onVendorStatusChanged-V01#
         * <p>
         * Vendor情報に変化があった場合に通知されます。<BR>
         * You will be notified when there is a change in the usage of Vendor Info.<BR>
         * このI/Fはハードウェア調整のツールで使用されます。<BR>
         * This interface is used by hardware adjustment tools.
         * @param type      [in] Vendor Status type
         * @param params    [in] Parameter
         */
        public void onVendorStatusChanged(int type, List<String> params) {}
    }
}

