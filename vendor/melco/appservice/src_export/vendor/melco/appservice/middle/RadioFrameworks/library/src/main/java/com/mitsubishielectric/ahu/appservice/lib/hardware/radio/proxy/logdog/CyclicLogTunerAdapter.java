/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.NonNull;
import android.annotation.Nullable;

import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;


/**
 * TunerAdapter用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogTunerAdapter {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-CyclicLogTunerAdapter-V01#
     */
    private CyclicLogTunerAdapter() {
    }

    /**
     * チューナー終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-close-V01#
     */
    public static void close() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_CLOSE);
    }

    /**
     * FM/AMのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setAmFmRegionConfig-V01#
     * @param am    [in] AmBandDescriptor情報
     * @param fm    [in] FmBandDescriptor情報
     */
    public static void setAmFmRegionConfig(@NonNull RadioManager.AmBandDescriptor am, @NonNull RadioManager.FmBandDescriptor fm) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setAmFmRegionConfig:"
            + "am:" + am.toString()
            + "fm:" + fm.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_SETAMFMREGIONCONFIG);
        CyclicLogRadioManager.putAmFmRegionConfig(cyclicData, am, fm);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // Config Log
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * DABのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setDabRegionConfig-V01#
     * @param dab   [in] BandDescriptor情報
     */
    public static void setDabRegionConfig(@NonNull RadioManager.DabBandDescriptor dab) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setDabRegionConfig:"
            + "dab:" + dab.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_SETDABREGIONCONFIG);
        CyclicLogRadioManager.putDabRegionConfig(cyclicData, dab);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // Config Log
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Step選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-step-V01#
     * @param direction         [in] Step方向({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.Direction})
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)
     * @param startFrequencyKhz [in] 開始周波数(KHz)
     * @param stepSize          [in] ステップサイズ<BR>Step size
     */
    public static void step(
        @com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.Direction int direction,
        boolean skipSubChannel, int startFrequencyKhz, int stepSize) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "step:"
                + "direction:" + direction
                + ", skipSubChannel:" + skipSubChannel
                + ", startFrequencyKhz:" + startFrequencyKhz
                + ", stepSize:" + stepSize
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_STEP);
            cyclicData.put((byte)direction);
            cyclicData.put(skipSubChannel);
            cyclicData.put((byte)stepSize);
            cyclicData.put(startFrequencyKhz);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Scan選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-scan-V01#
     * @param band          [in] Waveband種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     * @param tunerScanType [in] tuner種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.TunerScanType})
     */
    public static void scan(
        @RadioStandard.Band int band,
        @RadioCommon.TunerScanType int tunerScanType) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "scan:"
                + "band:" + band
                + ", tunerScanType:" + tunerScanType
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_SCAN);
            cyclicData.put(band);
            cyclicData.put((byte)tunerScanType);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-seek-V01#
     * @param direction         [in] Seek方向({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.Direction})
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)
     * @param startFrequencyKhz [in] 開始周波数(KHz)
     */
    public static void seek(
        @RadioCommon.Direction int direction,
        boolean skipSubChannel,
        int startFrequencyKhz) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "seek:"
                + "direction:" + direction
                + ", skipSubChannel:" + skipSubChannel
                + ", startFrequencyKhz:" + startFrequencyKhz
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_SEEK);
            cyclicData.put((byte)direction);
            cyclicData.put(skipSubChannel);
            cyclicData.put(startFrequencyKhz);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 選局(周波数指定)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-tune-V01#
     * @param band          [in] Waveband種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     * @param frequency     [in] 周波数(kHz)
     * @param muteType      [in] ミュート種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.MuteType})
     */
    public static void tune(
        @RadioStandard.Band int band,
        int frequency,
        @RadioCommon.MuteType int muteType) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "tune:"
                + "band:" + band
                + ", frequency:" + frequency
                + ", muteType:" + muteType
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_FREQ);
            cyclicData.put(band);
            cyclicData.put(frequency);
            cyclicData.put((byte)muteType);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 選局(周波数指定、サブチャンネルあり)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-tune-V01#
     * @param band          [in] Waveband種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     * @param frequency     [in] 周波数(kHz)
     * @param subChannel    [in] サブチャンネル(HD-Radioのみ, {@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.HdRadioSubChannel})<BR>
     * HD-Radioでない場合はHDRADIO_SUBCHANNEL_OFFを指定すること
     * @param muteType      [in] ミュート種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.MuteType})
     */
    public static void tune(
        @RadioStandard.Band int band, int frequency,
        @RadioStandard.HdRadioSubChannel int subChannel,
        @RadioCommon.MuteType int muteType) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "tune:"
                + "band:" + band
                + ", frequency:" + frequency
                + ", subChannel:" + subChannel
                + ", muteType:" + muteType
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_FREQ_HDRADIO);
            cyclicData.put(band);
            cyclicData.put(frequency);
            cyclicData.put((byte)subChannel);
            cyclicData.put((byte)muteType);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

    /**
     * 選局(Service識別子指定)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-tune-V01#
     * @param serviceId [in] Service識別子
     * @param muteType  [in] ミュート種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.MuteType})
     */
    public static void tune(
        @NonNull RadioManager.ServiceId serviceId,
        @RadioCommon.MuteType int muteType) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "tune:"
                + ", serviceId:" + serviceId.toString()
                + ", muteType:" + muteType
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNE_SERVICE);
            CyclicLogRadioManager.putServiceId(cyclicData, serviceId);
            cyclicData.put((byte)muteType);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 割り込み選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-tuneInterruptAnnouncement-V01#
     * @param serviceId     [in] Service識別子
     * @param type          [in] {@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement.Type}
     */
    public static void tuneInterruptAnnouncement(@NonNull RadioManager.ServiceId serviceId, @RadioAnnouncement.Type int type) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "tuneInterruptAnnouncement:"
            + "serviceId:" + serviceId.toString()
            + ", type:" + type
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT);
        CyclicLogRadioManager.putServiceId(cyclicData, serviceId);
        cyclicData.put(type);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * キャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-cancel-V01#
     * @param cancelType [in] cancel種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.CancelType})
     */
    public static void cancel(@RadioManager.CancelType int cancelType) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "cancelStep:"
            + "cancelType:" + cancelType
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_CANCEL, (byte)cancelType);
    }

    /**
     * announcementキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-cancelAnnouncement-V01#
     * @param serviceId     [in] Service識別子
     * @param type          [in] {@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement.Type}
     */
    public static void cancelAnnouncement(@NonNull RadioManager.ServiceId serviceId, @RadioAnnouncement.Type int type) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "cancelAnnouncement:"
            + "serviceId:" + serviceId.toString()
            + ", type:" + type
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_CANCELANNOUNCEMENT);
        CyclicLogRadioManager.putServiceId(cyclicData, serviceId);
        cyclicData.put(type);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * カレント放送局のServiceLink元の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getLinkProgramInformation-V01#
     */
    public static void getLinkProgramInformation() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getLinkProgramInformation");

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMINFORMATION);
    }

    /**
     * カレント放送局の代替局一覧取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getLinkProgramList-V01#
     */
    public static void getLinkProgramList() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getLinkProgramList");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMLIST);
    }

    /**
     * StationLogo取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getStationLogoImage-V01#
     * @param id   [in] 画像ID
     */
    public static void getStationLogoImage(int id) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getStationLogoImage:"
            + "id:" + id
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLOGOIMAGE, id);
    }

    /**
     * AlbumArt取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getAlbumArtImage-V01#
     * @param id   [in] 画像ID
     */
    public static void getAlbumArtImage(int id) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getAlbumArtImage:"
            + "id:" + id
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETALBUMARTIMAGE, id);
    }

    /**
     * StationListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getStationList-V01#
     * @param band          [in] Waveband種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     * @param sortMode      [in] ソート種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？
     */
    public static void getStationList(
        @RadioStandard.Band int band,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getStationList:"
                + "band:" + band
                + ", sortMode:" + sortMode
                + ", orderMode:" + orderMode
                + ", combine:" + combine
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST);
            cyclicData.put(band);
            cyclicData.put((byte)sortMode);
            cyclicData.put((byte)orderMode);
            cyclicData.put(combine);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * StationListの取得(PTYCodeフィルタ)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getStationListOnFilterByPty-V01#
     * @param band          [in] Waveband種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     * @param ptyCode       [in] PtyCode({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.RdsPty} or {@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.RbdsPty})
     * @param sortMode      [in] ソート種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？
     */
    public static void getStationListOnFilterByPty(
        @RadioStandard.Band int band,
        int ptyCode,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getStationListOnFilterByPty:"
                + "band:" + band
                + ", ptyCode:" + ptyCode
                + ", sortMode:" + sortMode
                + ", orderMode:" + orderMode
                + ", combine:" + combine
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLISTONFILTERBYPTY);
            cyclicData.put(band);
            cyclicData.put((byte)ptyCode);
            cyclicData.put((byte)sortMode);
            cyclicData.put((byte)orderMode);
            cyclicData.put(combine);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * StationListの取得(Ensembleフィルタ)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getStationListOnFilterByEnsemble-V01#
     * @param band          [in] Waveband種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     * @param ensembleId    [in] EnsembleId
     * @param sortMode      [in] ソート種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.SortMode})
     * @param orderMode     [in] オーダー種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.SortOrder})
     * @param combine       [in] 代替局を結合するか？
     */
    public static void getStationListOnFilterByEnsemble(
        @RadioStandard.Band int band,
        int ensembleId,
        @RadioCommon.SortMode int sortMode,
        @RadioCommon.SortOrder int orderMode,
        boolean combine) {

            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getStationListOnFilterByEnsemble:"
                + "band:" + band
                + ", ensembleId:" + ensembleId
                + ", sortMode:" + sortMode
                + ", orderMode:" + orderMode
                + ", combine:" + combine
            );

            if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
                return;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_TUNERADAPTER_GETSTATIONLISTONFILTERBYENSEMBLE);
            cyclicData.put(band);
            cyclicData.put(ensembleId);
            cyclicData.put((byte)sortMode);
            cyclicData.put((byte)orderMode);
            cyclicData.put(combine);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Af設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getAf-V01#
     */
    public static void getAf() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getAf");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETAF);
    }

    /**
     * HD-Radio設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getHdRadio-V01#
     */
    public static void getHdRadio() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getHdRadio");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETHDRADIO);
    }

    /**
     * ServiceLink設定の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getServiceLink-V01#
     */
    public static void getServiceLink() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getServiceLink");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETSERVICELINK);
    }

    /**
     * Af設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setAf-V01#
     * @param afMode [in] Af設定{@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.AfType}
     */
    public static void setAf(@RadioStandard.AfType int afMode) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setAf:"
            + "afMode:" + afMode
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_SETAF, afMode);

        // Config Log
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG, LogConstId.LOGID_FUNC_TUNERADAPTER_SETAF, afMode);
    }

    /**
     * HD-Radio設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setHdRadio-V01#
     * @param hdRadioMode [in] ({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.HdRadioType})
     */
    public static void setHdRadio(@RadioStandard.HdRadioType int hdRadioMode) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setHdRadio:"
            + "hdRadioMode:" + hdRadioMode
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_SETHDRADIO, hdRadioMode);

        // Config Log
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG, LogConstId.LOGID_FUNC_TUNERADAPTER_SETHDRADIO, hdRadioMode);
    }

    /**
     * ServiceLink設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setServiceLink-V01#
     * @param serviceLinkMode [in] ServiceLink設定({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.ServiceLinkType})
     */
    public static void setServiceLink(@RadioStandard.ServiceLinkType int serviceLinkMode) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setServiceLink:"
            + "serviceLinkMode:" + serviceLinkMode
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_SETSERVICELINK, serviceLinkMode);

        // Config Log
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG, LogConstId.LOGID_FUNC_TUNERADAPTER_SETSERVICELINK, serviceLinkMode);
    }

    /**
     * PhaseDiversity設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setPhaseDiversity-V01#
     * @param phaseDiversityMode [in] PhaseDiversity設定({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon.PhaseDiversityType})
     */
    public static void setPhaseDiversity(@RadioCommon.PhaseDiversityType int phaseDiversityMode) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setPhaseDiversity:"
            + "phaseDiversityMode:" + phaseDiversityMode
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_SETPHASEDIVERSITY, phaseDiversityMode);

        // Config Log
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG, LogConstId.LOGID_FUNC_TUNERADAPTER_SETPHASEDIVERSITY, phaseDiversityMode);
    }

    /**
     * Variantcodingの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getVariantCoding-V01#
     */
    public static void getVariantCoding() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getVariantCoding");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETVARIANTCODING);
    }

    /**
     * Bandの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getBand-V01#
     */
    public static void getBand() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getBand");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETBAND);
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setBand-V01#
     * @param band  [in] WaveBand種別({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard.Band})
     */
    public static void setBand(@RadioStandard.Band int band) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setBand:"
            + "band:" + band
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_SETBAND, band);
    }

    /**
     * MetaData Filter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-setMetaDataFilter-V01#
     * <p>
     *  メタ情報のKeyは文字列で通知されるためここでは出力しない
     * @param keys  [in] フィルタリングを有効にするメタデータキー
     */
    public static void setMetaDataFilter(@Nullable List<String> keys) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "setMetaDataFilter:"
            + "keys:" + keys
        );
        if(keys != null) {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_SETMETADATAFILTER, keys.size());
        } else {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_SETMETADATAFILTER, 0);
        }
    }

    /**
     * アンテナ接続状態取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-isAntennaConnected-V01#
     */
    public static void isAntennaConnected() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "isAntennaConnected");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_ISANTENNACONNECTED);
    }

    /**
     * チューナー終了状態取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-hasControl-V01#
     */
    public static void hasControl() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "hasControl");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_HASCONTROL);
    }

    /**
     * Epgリストの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerAdapter-getCurrentEpgList-V01#
     */
    public static void getCurrentEpgList(){

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER, "getCurrentEpgList");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERADAPTER_GETCURRENTEPGLIST);
    }
}
