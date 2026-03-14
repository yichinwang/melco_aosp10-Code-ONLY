/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * Tuner用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogTuner {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-CyclicLogTuner-V01#
     */
    private CyclicLogTuner(){
    }

    /**
     * Sessionの初期化処理
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-initialize-V01#
     */
    public static void initialize() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "initialize");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_INITIALIZE);
    }

    /**
     * チューナー終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-close-V01#
     * <p>
     * ハードウェアリソースを他に割り当てるため、必要がなくなった場合に呼び出す必要がある
     */
    public static void close() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_CLOSE);
    }

    /**
     * エラーステータスの送信
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-sendErrorStatus-V01#
     * @param status    [in] エラーステータス
     */
    public static void sendErrorStatus(int status) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "sendErrorStatus:" + status);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_SENDERRORSTATUS);
    }

    /**
     * Serviceの死亡通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-serviceDied-V01#
     * @param cookie    [in] Serviceを特定するためのID(RadioModlueId)
     */
    public static void serviceDied(long cookie) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "serviceDied:"
            + "cookie:" + cookie
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SERVICEDIED);
        cyclicData.put(cookie);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // HALのクラッシュの可能性が高いのでErrorLogに残しておく
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * AM/FMのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-setAmFmRegionConfig-V01#
     * @param hwConfig    [in] AM/FM用地域Config
     */
    public static void setAmFmRegionConfig(@NonNull t_MeAmFmRegionConfig hwConfig) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setAmFmRegionConfig:"
            + "am<"
            + "l:" + hwConfig.amRanges.lowerBound
            + ", u:" + hwConfig.amRanges.upperBound
            + ", sp:" + hwConfig.amRanges.spacing
            + ", scan:" + hwConfig.amRanges.scanSpacing
            + ">, fm<"
            + "l:" + hwConfig.fmRanges.lowerBound
            + ", u:" + hwConfig.fmRanges.upperBound
            + ", sp:" + hwConfig.fmRanges.spacing
            + ", scan:" + hwConfig.fmRanges.scanSpacing
            + ">, fmDeemphasis:"+ hwConfig.fmDeemphasis
            + ", fmRds:"+ hwConfig.fmRds
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SETAMFMREGIONCONFIG);
        cyclicData.put(hwConfig.amRanges.lowerBound);
        cyclicData.put(hwConfig.amRanges.upperBound);
        cyclicData.put(hwConfig.amRanges.spacing);
        cyclicData.put(hwConfig.amRanges.scanSpacing);
        cyclicData.put(hwConfig.fmRanges.lowerBound);
        cyclicData.put(hwConfig.fmRanges.upperBound);
        cyclicData.put(hwConfig.fmRanges.spacing);
        cyclicData.put(hwConfig.fmRanges.scanSpacing);
        cyclicData.put((byte)hwConfig.fmDeemphasis);
        cyclicData.put((byte)hwConfig.fmRds);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

    }

    /**
     * DABのBandDescriptor設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-setDabRegionConfig-V01#
     * @param hwDab    [in] DAB周波数ラベル
     */
    public static void setDabRegionConfig(@NonNull ArrayList<t_MeDabTableEntry> hwDab) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setDabRegionConfig:"
            + "dab:" + hwDab.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_SETDABREGIONCONFIG, hwDab.size());

        for(t_MeDabTableEntry dabInfo : hwDab) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SETDABREGIONCONFIG);
            cyclicDataFilter.put(dabInfo.frequency);
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_SETDABREGIONCONFIG);
    }

    /**
     * closeされているか？
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-isClosed-V01#
     * @param flg   [in] true/false
     */
    public static void isClosed(boolean flg) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "isClosed:" + flg);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_ISCLOSED, flg);
    }

    /**
     * Step選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-step-V01#
     * @param hwDirection       [in] Step方向
     * @param skipSubChannel    [in] サブチャンネル無視(trueの場合はサブチャンネルを無視する ※HDの場合のみ有効)
     * @param hwId              [in] 放送局識別子情報
     * @param stepSize          [in] ステップサイズ
     */
    public static void step(boolean hwDirection, boolean skipSubChannel, @NonNull t_MeProgramIdentifier hwId, int stepSize) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "step:"
            + "direction:" + hwDirection
            + ", skipSubChannel:" + skipSubChannel
            + ", hwId.type:" + hwId.type
            + ", hwId.value:" + hwId.value
            + ", stepSize:" + stepSize
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_STEP);
        cyclicData.put(hwDirection);
        cyclicData.put(skipSubChannel);
        cyclicData.put(hwId.type);
        cyclicData.put(hwId.value);
        cyclicData.put(stepSize);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Scan選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-scan-V01#
     * @param hwBand        [in] Waveband種別
     * @param hwScanType    [in] tuner種別
     */
    public static void scan(int hwBand, byte hwScanType) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "scan:"
            + "band:" + hwBand
            + ", hwScanType:" + hwScanType
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SCAN);
        cyclicData.put(hwBand);
        cyclicData.put(hwScanType);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Seek
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-seek-V01#
     * @param hwDirection       [in] Seek方向
     * @param skipSubChannel    [in] サブチャンネルをSkipするか？(HD-Radioのみ有効)
     * @param hwId              [in] 放送局識別子情報
     */
    public static void seek(boolean hwDirection, boolean skipSubChannel, @NonNull t_MeProgramIdentifier hwId) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "seek:"
            + "direction:" + hwDirection
            + ", skipSubChannel:" + skipSubChannel
            + ", hwId.type:" + hwId.type
            + ", hwId.value:" + hwId.value
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SEEK);
        cyclicData.put(hwDirection);
        cyclicData.put(skipSubChannel);
        cyclicData.put(hwId.type);
        cyclicData.put(hwId.value);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-tune-V01#
     * @param hwSelector        [in] 放送局識別情報
     * @param hwMute            [in] ミュート種別
     */
    public static void tune(@NonNull t_MeProgramSelector hwSelector, byte hwMute) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "tune:"
            + "band:" + hwSelector.band
            + ", PId.type:" + hwSelector.primaryId.type
            + ", PId.value:" + hwSelector.primaryId.value
            + ", SId:" + hwSelector.secondaryIds.toString()
            + ", hwMute:" + hwMute
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE);
        cyclicData.put(hwSelector.band);
        cyclicData.put(hwSelector.primaryId.type);
        cyclicData.put(hwSelector.primaryId.value);
        cyclicData.put(hwMute);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 割り込み選局
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-tuneInterruptAnnouncement-V01#
     * @param hwAnnouncement    [in] Announcement情報
     */
    public static void tuneInterruptAnnouncement(@NonNull t_MeAnnouncement hwAnnouncement) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "tuneInterruptAnnouncement:"
            + "band:" + hwAnnouncement.selector.band
            + ", PId.type:" + hwAnnouncement.selector.primaryId.type
            + ", PId.value:" + hwAnnouncement.selector.primaryId.value
            + ", SId:" + hwAnnouncement.selector.secondaryIds.toString()
            + ", type:" + hwAnnouncement.type
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_TUNEINTERRUPTANNOUNCEMENT);
        cyclicData.put(hwAnnouncement.selector.band);
        cyclicData.put(hwAnnouncement.selector.primaryId.type);
        cyclicData.put(hwAnnouncement.selector.primaryId.value);
        cyclicData.put(hwAnnouncement.type);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 選局キャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-cancel-V01#
     * @param hwCancelType    [in] キャンセル種別
     */
    public static void cancel(byte hwCancelType) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "cancel:"
            + "hwCancelType:" + hwCancelType
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_CANCEL, hwCancelType);
    }

    /**
     * announcementキャンセル
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-cancelAnnouncement-V01#
     * @param hwAnnouncement    [in] Announcement情報
     */
    public static void cancelAnnouncement(@NonNull t_MeAnnouncement hwAnnouncement) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "cancelAnnouncement:"
            + "band:" + hwAnnouncement.selector.band
            + ", PId.type:" + hwAnnouncement.selector.primaryId.type
            + ", PId.value:" + hwAnnouncement.selector.primaryId.value
            + ", SId:" + hwAnnouncement.selector.secondaryIds.toString()
            + ", type:" + hwAnnouncement.type
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_CANCELANNOUNCEMENT);
        cyclicData.put(hwAnnouncement.selector.band);
        cyclicData.put(hwAnnouncement.selector.primaryId.type);
        cyclicData.put(hwAnnouncement.selector.primaryId.value);
        cyclicData.put(hwAnnouncement.type);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

    }

    /**
     * カレント放送局情報取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getProgramInformation-V01#
     */
    public static void getProgramInformation() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getProgramInformation");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION);
    }

    /**
     * カレント放送局情報取得のAPI結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getProgramInformationForResult-V01#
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

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, result);

        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, info);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * カレント放送局のServiceLink元の取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getLinkProgramInformation-V01#
     */
    public static void getLinkProgramInformation() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getLinkProgramInformation");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETLINKPROGRAMINFORMATION);
    }

    /**
     * カレント放送局のServiceLink元の取得のAPI結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getLinkProgramInformationForResult-V01#
     * @param result    [in] APIの結果
     * @param info      [in] {@link RadioManager.ProgramInfo}
     */
    public static void getLinkProgramInformationForResult(int result, @NonNull RadioManager.ProgramInfo info) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getLinkProgramInformationForResult:"
            + "result:" + result
            + "info:" + info.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETLINKPROGRAMINFORMATION, result);

        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETLINKPROGRAMINFORMATION, info);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

    }

    /**
     * カレント放送局の代替局一覧取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getLinkProgramList-V01#
     */
    public static void getLinkProgramList() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getLinkProgramList");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETLINKPROGRAMLIST);

    }

    /**
     * カレント放送局の代替局一覧取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getLinkProgramListForResult-V01#
     * @param list          [in] 取得したリスト
     */
    public static void getLinkProgramListForResult(@NonNull List<RadioManager.ProgramInfo> list) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getLinkProgramListForResult:"
            + "listSize:" + list.size()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETLINKPROGRAMLIST, list.size());

        for(RadioManager.ProgramInfo info : list) {

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETLINKPROGRAMLIST);
            int hashCode = info.getServiceId().hashCode();
            cyclicData.put(hashCode);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETLINKPROGRAMLIST);

    }

    /**
     * StationLogo取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getStationLogoImage-V01#
     * @param id            [in] 画像ID
     */
    public static void getStationLogoImage(int id) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getStationLogoImage:"
            + "id:" + id
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLOGOIMAGE, id);
    }

    /**
     * AlbumArt取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getAlbumArtImage-V01#
     * @param id            [in] 画像ID
     */
    public static void getAlbumArtImage(int id) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getAlbumArtImage:"
            + "id:" + id
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETALBUMARTIMAGE, id);
    }

    /**
     * StationListの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getStationList-V01#
     * @param hwBand        [in] Waveband種別
     * @param hwSort        [in] ソート種別
     * @param hwOrder       [in] オーダー種別
     * @param hwFilters     [in] フィルタ条件
     */
    public static void getStationList(int hwBand, byte hwSort, byte hwOrder, @NonNull ArrayList<t_MeStationListFilter> hwFilters) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getProgramList:"
            + "hwBand:" + hwBand
            + ", hwSort:" + hwSort
            + ", hwOrder:" + hwOrder
            + ", filters:" + hwFilters.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLIST);
        cyclicData.put(hwBand);
        cyclicData.put(hwSort);
        cyclicData.put(hwOrder);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLIST, hwFilters.size());

        for(t_MeStationListFilter stationListFiter : hwFilters) {
            RadioCyclicLog.RadioCyclicData cyclicDataFilter = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ARRAY_STATIONLISTFILTER);
            cyclicDataFilter.put(stationListFiter.filterType);
            cyclicDataFilter.put(stationListFiter.intValue);
            cyclicDataFilter.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicDataFilter, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_GETSTATIONLIST);
    }

    /**
     * StationListの取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getStationListForResult-V01#
     * @param list          [in] 取得したリスト
     */
    public static void getStationListForResult(@NonNull List<RadioManager.ProgramInfo> list) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getStationListForResult:"
            + "listSize:" + list.size()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETSTATIONLIST, list.size());

        int cnt = 0;
        for(RadioManager.ProgramInfo info : list) {

            // 一定量以上の書き込みを抑止
            if(cnt >= CyclicLogHalCommon.STATIONLIST_WRITE_RECORD_SIZE) {
                break;
            } else {
                ++cnt;
            }

            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETSTATIONLIST);
            int hashCode = info.getServiceId().hashCode();
            cyclicData.put(hashCode);
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETSTATIONLIST);

    }

    /**
     * ConfigFlag取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getConfigFlg-V01#
     * @param programBit    [in] プログラム情報ビット
     */
    public static void getConfigFlg(int programBit) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "isConfigFlagSet:"
            + "type:" + programBit
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETCONFIGFLG, programBit);
    }

    /**
     * ConfigFlag取得の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getConfigFlgForResult-V01#
     * @param result        [in] APIの結果
     * @param flg           [in] フラグ
     * @param programBit    [in] プログラム情報ビット
     */
    public static void getConfigFlgForResult(int result, boolean flg, int programBit) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getConfigFlgForResult:"
            + "result:" + result
            + ", flg:" + flg
            + ", programBit:" + programBit
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETCONFIGFLG);
        cyclicData.put(result);
        cyclicData.put(flg);
        cyclicData.put(programBit);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * ConfigFlag設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-setConfigFlag-V01#
     * @param programBit    [in] プログラム情報ビット
     * @param flg           [in] フラグ
     */
    public static void setConfigFlag(int programBit, boolean flg) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setConfigFlag:"
            + "type:" + programBit
            + ", flg:" + flg
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SETCONFIGFLG);
        cyclicData.put(programBit);
        cyclicData.put(flg);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }
    /**
     * ConfigFlag設定の結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-setConfigFlagForResult-V01#
     * @param result        [in] APIの結果
     * @param programBit    [in] プログラム情報ビット
     */
    public static void setConfigFlagForResult(int result, int programBit) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setConfigFlag:"
            + "result:" + result
            + ", programBit:" + programBit
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_SETCONFIGFLG);
        cyclicData.put(result);
        cyclicData.put(programBit);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Bandの設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-setBand-V01#
     * @param hwBand     [in] WaveBand種別
     */
    public static void setBand(int hwBand) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setBand:"
            + "hwBand:" + hwBand
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_SETBAND, hwBand);

    }

    /**
     * MetaData Filter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-setMetaDataFilter-V01#
     * @param hwKeys     [in] フィルタリングを有効にするメタデータキー
     */
    public static void setMetaDataFilter(@NonNull ArrayList<Integer> hwKeys) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setFilterMetadata:"
            + "hwKeys:" + hwKeys.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        int metaKey_1 = 0;
        int metaKey_2 = 0;
        int metaKey_3 = 0;
        for(Integer key : hwKeys) {

            switch(key) {
                case e_MeMetadataKey.E_ME_RDS_PS:                       metaKey_1 |= 0x00000001; break;
                case e_MeMetadataKey.E_ME_RDS_PTY:                      metaKey_1 |= 0x00000002; break;
                case e_MeMetadataKey.E_ME_RBDS_PTY:                     metaKey_1 |= 0x00000004; break;
                case e_MeMetadataKey.E_ME_DAB_PTY:                      metaKey_1 |= 0x00000008; break;
                case e_MeMetadataKey.E_ME_RDS_RT:                       metaKey_1 |= 0x00000010; break;
                case e_MeMetadataKey.E_ME_SONG_TITLE:                   metaKey_1 |= 0x00000020; break;
                case e_MeMetadataKey.E_ME_SONG_ARTIST:                  metaKey_1 |= 0x00000040; break;
                case e_MeMetadataKey.E_ME_SONG_ALBUM:                   metaKey_1 |= 0x00000080; break;
                case e_MeMetadataKey.E_ME_STATION_ICON:                 metaKey_1 |= 0x00000100; break;
                case e_MeMetadataKey.E_ME_ALBUM_ART:                    metaKey_1 |= 0x00000200; break;
                case e_MeMetadataKey.E_ME_PROGRAM_NAME:                 metaKey_1 |= 0x00000400; break;
                case e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME:            metaKey_1 |= 0x00000800; break;
                case e_MeMetadataKey.E_ME_DAB_ENSEMBLE_NAME_SHORT:      metaKey_1 |= 0x00001000; break;
                case e_MeMetadataKey.E_ME_DAB_SERVICE_NAME:             metaKey_1 |= 0x00002000; break;
                case e_MeMetadataKey.E_ME_DAB_SERVICE_NAME_SHORT:       metaKey_1 |= 0x00004000; break;
                case e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME:           metaKey_1 |= 0x00008000; break;
                case e_MeMetadataKey.E_ME_DAB_COMPONENT_NAME_SHORT:     metaKey_1 |= 0x00010000; break;
                case e_MeMetadataKey.E_ME_ITEM_TRACKNUMBER:             metaKey_1 |= 0x00020000; break;
                case e_MeMetadataKey.E_ME_ITEM_COMPOSITION:             metaKey_1 |= 0x00040000; break;
                case e_MeMetadataKey.E_ME_ITEM_MOVEMENT:                metaKey_1 |= 0x00080000; break;
                case e_MeMetadataKey.E_ME_ITEM_CONDUCTOR:               metaKey_1 |= 0x00100000; break;
                case e_MeMetadataKey.E_ME_ITEM_COMPOSER:                metaKey_1 |= 0x00200000; break;
                case e_MeMetadataKey.E_ME_ITEM_BAND:                    metaKey_1 |= 0x00400000; break;
                case e_MeMetadataKey.E_ME_ITEM_COMMENT:                 metaKey_1 |= 0x00800000; break;
                case e_MeMetadataKey.E_ME_ITEM_GENRE:                   metaKey_1 |= 0x01000000; break;
                case e_MeMetadataKey.E_ME_ITEM_NEWS:                    metaKey_1 |= 0x02000000; break;
                case e_MeMetadataKey.E_ME_ITEM_NEWS_LOCAL:              metaKey_1 |= 0x04000000; break;
                case e_MeMetadataKey.E_ME_ITEM_STOCKMARKET:             metaKey_1 |= 0x08000000; break;
                case e_MeMetadataKey.E_ME_ITEM_SPORT:                   metaKey_1 |= 0x10000000; break;
                case e_MeMetadataKey.E_ME_ITEM_LOTTERY:                 metaKey_1 |= 0x20000000; break;
                case e_MeMetadataKey.E_ME_ITEM_HOROSCOPE:               metaKey_1 |= 0x40000000; break;
                case e_MeMetadataKey.E_ME_ITEM_DAILY_DIVERSION:         metaKey_2 |= 0x00000001; break;
                case e_MeMetadataKey.E_ME_ITEM_HEALTH:                  metaKey_2 |= 0x00000002; break;
                case e_MeMetadataKey.E_ME_ITEM_EVENT:                   metaKey_2 |= 0x00000004; break;
                case e_MeMetadataKey.E_ME_ITEM_SCENE:                   metaKey_2 |= 0x00000008; break;
                case e_MeMetadataKey.E_ME_ITEM_CINEMA:                  metaKey_2 |= 0x00000010; break;
                case e_MeMetadataKey.E_ME_ITEM_TV:                      metaKey_2 |= 0x00000020; break;
                case e_MeMetadataKey.E_ME_ITEM_DATE_TIME:               metaKey_2 |= 0x00000040; break;
                case e_MeMetadataKey.E_ME_ITEM_WEATHER:                 metaKey_2 |= 0x00000080; break;
                case e_MeMetadataKey.E_ME_ITEM_TRAFFIC:                 metaKey_2 |= 0x00000100; break;
                case e_MeMetadataKey.E_ME_ITEM_ALARM:                   metaKey_2 |= 0x00000200; break;
                case e_MeMetadataKey.E_ME_ITEM_ADVERTISEMENT:           metaKey_2 |= 0x00000400; break;
                case e_MeMetadataKey.E_ME_ITEM_URL:                     metaKey_2 |= 0x00000800; break;
                case e_MeMetadataKey.E_ME_ITEM_OTHER:                   metaKey_2 |= 0x00001000; break;
                case e_MeMetadataKey.E_ME_ITEM_SHORT:                   metaKey_2 |= 0x00002000; break;
                case e_MeMetadataKey.E_ME_ITEM_LONG:                    metaKey_2 |= 0x00004000; break;
                case e_MeMetadataKey.E_ME_ITEM_NOW:                     metaKey_2 |= 0x00008000; break;
                case e_MeMetadataKey.E_ME_ITEM_NEXT:                    metaKey_2 |= 0x00010000; break;
                case e_MeMetadataKey.E_ME_ITEM_PART:                    metaKey_2 |= 0x00020000; break;
                case e_MeMetadataKey.E_ME_ITEM_HOST:                    metaKey_2 |= 0x00040000; break;
                case e_MeMetadataKey.E_ME_ITEM_EDITIORIAL_STAFF:        metaKey_2 |= 0x00080000; break;
                case e_MeMetadataKey.E_ME_ITEM_FREUENCY:                metaKey_2 |= 0x00100000; break;
                case e_MeMetadataKey.E_ME_ITEM_HOMEPAGE:                metaKey_2 |= 0x00200000; break;
                case e_MeMetadataKey.E_ME_ITEM_SUBCHANNEL:              metaKey_2 |= 0x00400000; break;
                case e_MeMetadataKey.E_ME_ITEM_PHONE_HOTLINE:           metaKey_2 |= 0x00800000; break;
                case e_MeMetadataKey.E_ME_ITEM_PHONE_STUDIO:            metaKey_2 |= 0x01000000; break;
                case e_MeMetadataKey.E_ME_ITEM_PHONE_OTHER:             metaKey_2 |= 0x02000000; break;
                case e_MeMetadataKey.E_ME_ITEM_SMS_STUDIO:              metaKey_2 |= 0x04000000; break;
                case e_MeMetadataKey.E_ME_ITEM_SMS_OTHER:               metaKey_2 |= 0x08000000; break;
                case e_MeMetadataKey.E_ME_ITEM_EMAIL_HOTLINE:           metaKey_2 |= 0x10000000; break;
                case e_MeMetadataKey.E_ME_ITEM_EMAIL_STUDIO:            metaKey_2 |= 0x20000000; break;
                case e_MeMetadataKey.E_ME_ITEM_EMAIL_OTHER:             metaKey_2 |= 0x40000000; break;
                case e_MeMetadataKey.E_ME_ITEM_MMS_OTHER:               metaKey_3 |= 0x00000001; break;
                case e_MeMetadataKey.E_ME_ITEM_CHAT:                    metaKey_3 |= 0x00000002; break;
                case e_MeMetadataKey.E_ME_ITEM_CHRT_CENTRE:             metaKey_3 |= 0x00000004; break;
                case e_MeMetadataKey.E_ME_ITEM_VOTE_QUESTION:           metaKey_3 |= 0x00000008; break;
                case e_MeMetadataKey.E_ME_ITEM_VOTE_CENTRE:             metaKey_3 |= 0x00000010; break;
                case e_MeMetadataKey.E_ME_ITEM_PLACE:                   metaKey_3 |= 0x00000020; break;
                case e_MeMetadataKey.E_ME_ITEM_APPOINTMENT:             metaKey_3 |= 0x00000040; break;
                case e_MeMetadataKey.E_ME_ITEM_IDENTIFIER:              metaKey_3 |= 0x00000080; break;
                case e_MeMetadataKey.E_ME_ITEM_PURCHASE:                metaKey_3 |= 0x00000100; break;
                case e_MeMetadataKey.E_ME_ITEM_GET_DATA:                metaKey_3 |= 0x00000200; break;
                default:
                    // NOP
                    break;
            }
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SETMETADATAFILTER);
        cyclicData.put(metaKey_1);
        cyclicData.put(metaKey_2);
        cyclicData.put(metaKey_3);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * PhaseDiversity設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-setPhaseDiversity-V01#
     * @param hwPhaseDiversity     [in] PhaseDiversity種別
     */
    public static void setPhaseDiversity(int hwPhaseDiversity) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "setPhaseDiversity:"
            + "hwPhaseDiversity:" + hwPhaseDiversity
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_SETPHASEDIVERSITY, hwPhaseDiversity);
    }

    /**
     * 現在局EPGリストの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getCurrentEpgList-V01#
     */
    public static void getCurrentEpgList() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getCurrentEpgList:"
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETCURRENTEPGLIST);

    }

    /**
     * 現在局EPGリスト取得のAPI結果
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTuner-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTuner-getCurrentEpgListForResult-V01#
     * @param selector  [in] selector
     * @param list      [in] 取得したEPGリスト
     */
    public static void getCurrentEpgListForResult(@NonNull ProgramSelector selector, @NonNull List<RadioManager.EpgInfo> list){

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER, "getCurrentEpgListForResult:"
            + "selector: " + selector.toString()
            + ", list.size: " + list.size()
        );

        CyclicLogHalCommon.wirteEpgList(
            LogConstId.LOGID_FUNC_HAL_TUNER_RESULT_GETCURRENTEPGLIST,
            selector,
            list
        );
    }
}
