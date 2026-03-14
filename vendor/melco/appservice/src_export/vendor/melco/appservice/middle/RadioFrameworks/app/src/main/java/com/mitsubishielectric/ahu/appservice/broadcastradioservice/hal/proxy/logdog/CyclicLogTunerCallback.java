/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Objects;

import android.text.TextUtils;
import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * TunerCallback用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogTunerCallback {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-CyclicLogTunerCallback-V01#
     */
    private CyclicLogTunerCallback(){
    }

    /**
     * Ensemble Infomation
     * <p>
     * This class is defined for log output
     */
    private static final class EnsembleInfo {
        /** Ensemble Id */
        private int mEnsembleId;
        /** Ensemble Name */
        private String mEnsembleName;

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-EnsembleInfo-EnsembleInfo-V01#
         * @param ensembleId    [in] Ensemble Id
         * @param ensembleName  [in] Ensemble Name
         */
        public EnsembleInfo(int ensembleId, String ensembleName) {
            mEnsembleId = ensembleId;
            mEnsembleName = ensembleName;
        }

        /**
         * getter Ensemble Id
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-EnsembleInfo-getEnsembleId-V01#
         * @return Ensemble Id
         */
        public int getEnsembleId()
        {
            return this.mEnsembleId;
        }

        /**
         * setter Ensemble Id
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-EnsembleInfo-setEnsembleId-V01#
         * @param EnsembleId    [in] Ensemble Id
         */
        public void setEnsembleId(int EnsembleId)
        {
            this.mEnsembleId = EnsembleId;
        }

        /**
         * getter Ensemble Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-EnsembleInfo-getEnsembleName-V01#
         * @return Ensemble Name
         */
        public String getEnsembleName()
        {
            return this.mEnsembleName;
        }

        /**
         * setter Ensemble Name
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-EnsembleInfo-setEnsembleName-V01#
         * @param EnsembleName  [in] Ensemble Name
         */
        public void setEnsembleName(String EnsembleName)
        {
            this.mEnsembleName = EnsembleName;
        }

        /**
         * ハッシュコード生成
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-EnsembleInfo-hashCode-V01#
         * <p>
         * メンバ変数よりハッシュコードを生成する
         * @return 生成したハッシュコード
         * @throws none
         */
        @Override
        public int hashCode() {
            return Objects.hash(mEnsembleId, mEnsembleName);
        }

        /**
         * オブジェクト等価チェック
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-EnsembleInfo-equals-V01#
         * @return オブジェクト等価チェック結果
         * @param obj   [in] オブジェクト
         * @throws none
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof EnsembleInfo)) {
                return false;
            }
            EnsembleInfo other = (EnsembleInfo) obj;
            if(mEnsembleId != other.getEnsembleId()){
                return false;
            }
            if (!TextUtils.equals(mEnsembleName, other.getEnsembleName())) {
                return false;
            }
            return true;
        }

    }

    /**
     * エラー通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onError-V01#
     * <p>
     * この通知はFWが自発的に通知するCallbackです
     * onError()は、ハードウェアまたはシステムサービスで問題が発生したときの非同期操作の実行中にエラーが発生したときに呼び出されます。<BR>
     * <p>
     * @param status    [in] ErrorStatus
     */
    public static void onError(int status) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onError:"
            + "status:" + status
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONERROR);
        cyclicData.put(status);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * step(), scan(), tune()のコマンド失敗通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onTuneFailed-V01#
     * @param result    [in] 結果
     * @param selector  [in] 選局先のSelector
     */
    public static void onTuneFailed(int result, @NonNull t_MeProgramSelector selector) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onTuneFailed:"
            + "result:" + result
            + ", band:" + selector.band
            + ", PId.type:" + selector.primaryId.type
            + ", PId.value:" + selector.primaryId.value
            + ", SId:" + selector.secondaryIds.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONTUNEFAILED);
        cyclicData.put(result);
        cyclicData.put(selector.band);
        cyclicData.put(selector.primaryId.type);
        cyclicData.put(selector.primaryId.value);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR, cyclicData, RadioCyclicLog.LOG_LEVEL_WARN);
    }

    /**
     * カレント放送局情報更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onCurrentProgramInfoChanged-V01#
     * @param fwInfo    [in] カレント放送局情報
     */
    public static void onCurrentProgramInfoChanged(@NonNull RadioManager.ProgramInfo fwInfo) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onCurrentProgramInfoChanged:"
            + fwInfo.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONCURRENTPROGRAMINFOCHANGED);

        // Receive Log
        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONCURRENTPROGRAMINFOCHANGED, fwInfo);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * StationList変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onProgramListUpdated-V01#
     * @param cnvChunk [in] StationListChunk
     */
    public static void onProgramListUpdated(@NonNull StationList.Chunk cnvChunk) {

        int added = 0;
        int updated = 0;
        int deleted = 0;
        Set<RadioManager.ProgramInfo> addedInfos = cnvChunk.getAdded();
        Set<RadioManager.ProgramInfo> updatedInfos = cnvChunk.getUpdated();
        Set<ProgramSelector.Identifier> deletedIds = cnvChunk.getDeleted();
        if(addedInfos != null) {
            added = addedInfos.size();
        }
        if(updatedInfos != null) {
            updated = updatedInfos.size();
        }
        if(deletedIds != null) {
            deleted = deletedIds.size();
        }

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onProgramListUpdated:"
            +   "cleared:" + cnvChunk.isCleared()
            +   ", completed:" + cnvChunk.isCompleted()
            +   ", added:" + added
            +   ", updated:" + updated
            +   ", deleted:" + deleted
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONPROGRAMLISTUPDATED);
        cyclicData.put(cnvChunk.isCleared());
        cyclicData.put(cnvChunk.isCompleted());
        cyclicData.put((short)added);
        cyclicData.put((short)updated);
        cyclicData.put((short)deleted);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        Set<EnsembleInfo> ensembles = new HashSet<>();
        if(ensembles == null){
            return;
        }

        // Receive Log
        if(added != 0){
            RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                    LogConstId.LOGID_COMMON_STATIONLIST_ADDED, added);

            int cntAdded = 0;
            for(RadioManager.ProgramInfo info : addedInfos) {

                // DABの場合はEnsemble情報をログに保存するためEnsemble一覧を作成する
                if(info.getBand() == RadioStandard.BAND_DAB) {
                    EnsembleInfo ensembleInfo = new EnsembleInfo(info.getEnsembleId(), info.getEnsembleName());

                    // EnsembleIdが無効値の0以外の場合は登録する
                    if(ensembleInfo.getEnsembleId() != 0) {
                        ensembles.add(ensembleInfo);
                    }
                }

                // 一定量以上の書き込みを抑止
                if(cntAdded >= CyclicLogHalCommon.STATIONLIST_WRITE_RECORD_SIZE) {
                    continue;
                } else {
                    ++cntAdded;
                }

                RadioCyclicLog.RadioCyclicData cyclicDataAdded = CyclicLogRadioManager.makePrgoramInfo(
                    LogConstId.LOGID_COMMON_STATIONLIST_ADDED, info);

                RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicDataAdded, RadioCyclicLog.LOG_LEVEL_INFO);
            }

            RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                    LogConstId.LOGID_COMMON_STATIONLIST_ADDED);

            // Ensembleが存在する場合はListで書き出し
            if(ensembles.size() != 0) {

                RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                LogConstId.LOGID_COMMON_ENSEMBLELIST, ensembles.size());

                for(EnsembleInfo info : ensembles) {

                    RadioCyclicLog.RadioCyclicData cyclicDataEnsemble = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ENSEMBLELIST);
                    cyclicDataEnsemble.put(info.getEnsembleId());
                    cyclicDataEnsemble.putString16Byte(info.getEnsembleName());
                    cyclicDataEnsemble.make();
                    RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicDataEnsemble, RadioCyclicLog.LOG_LEVEL_INFO);
                }

                RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                        LogConstId.LOGID_COMMON_ENSEMBLELIST);
            }
        }
        if(updated != 0){
            RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                    LogConstId.LOGID_COMMON_STATIONLIST_UPDATED, updated);

            for(RadioManager.ProgramInfo info : updatedInfos) {

                RadioCyclicLog.RadioCyclicData cyclicDatUpdated = CyclicLogRadioManager.makePrgoramInfo(
                    LogConstId.LOGID_COMMON_STATIONLIST_UPDATED, info);

                RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicDatUpdated, RadioCyclicLog.LOG_LEVEL_INFO);
            }

            RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                    LogConstId.LOGID_COMMON_STATIONLIST_UPDATED);
        }
        if(deleted != 0){
            RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                    LogConstId.LOGID_COMMON_STATIONLIST_DELETED, deleted);

            int cntdeleted = 0;
            for(ProgramSelector.Identifier identifier : deletedIds) {

                // 一定量以上の書き込みを抑止
                if(cntdeleted >= CyclicLogHalCommon.STATIONLIST_WRITE_RECORD_SIZE) {
                    break;
                } else {
                    ++cntdeleted;
                }

                RadioCyclicLog.RadioCyclicData cyclicDataDeleted = new RadioCyclicLog.RadioCyclicData(
                    LogConstId.LOGID_COMMON_STATIONLIST_DELETED);
                cyclicDataDeleted.put(identifier.getType());
                cyclicDataDeleted.put(identifier.getValue());
                cyclicDataDeleted.make();
                RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicDataDeleted, RadioCyclicLog.LOG_LEVEL_INFO);
            }

            RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
                    LogConstId.LOGID_COMMON_STATIONLIST_DELETED);
        }
    }

    /**
     * アンテナ接続変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onAntennaStateChange-V01#
     * @param connected [in] アンテナ接続
     */
    public static void onAntennaStateChange(boolean connected) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onAntennaStateChange:"
            + "connected:" + connected
        );
        RadioCyclicLog.warningRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONANTENNASTATECHANGE, connected);
    }

    /**
     * スキャンの進捗通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onScanProgress-V01#
     * @param progress  [in] 進捗率
     */
    public static void onScanProgress(int progress) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onScanProgress:"
            + "progress:" + progress
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONSCANPROGRESS, progress);
    }

    /**
     * Tunerの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onTunerStateChanged-V01#
     * @param state [in] Tunerの状態
     */
    public static void onTunerStateChanged(byte state) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onTunerStateChanged:"
            + "state:" + state
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONTUNERSTATECHANGED, state);

        // Receive Log
        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONTUNERSTATECHANGED);
        cyclicData.put(state);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Af変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onAfSwitch-V01#
     * @param fwInfo  [in] カレント放送局情報
     */
    public static void onAfSwitch(@NonNull RadioManager.ProgramInfo fwInfo) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onAfSwitch:"
            + fwInfo.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONAFSWITCH);

        // Receive Log
        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONAFSWITCH, fwInfo);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * EPGの更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallback-onCurrentEpgChanged-V01#
     * @param fwSelector    [in] selector
     * @param fwEpgs        [in] Epg情報
     */
   public static void onCurrentEpgChanged(@NonNull ProgramSelector fwSelector, @NonNull List<RadioManager.EpgInfo> fwEpgs) {

       LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_CALLBACK, "onCurrentEpgChanged:"
            + "fwSelector : " + fwSelector.toString()
            + ", fwEpgs.size : " + fwEpgs.size()
       );

       CyclicLogHalCommon.wirteEpgList(
           LogConstId.LOGID_FUNC_HAL_TUNERCALLBACK_ONCURRETEPGCHANGED,
           fwSelector,
           fwEpgs
       );
   }
}
