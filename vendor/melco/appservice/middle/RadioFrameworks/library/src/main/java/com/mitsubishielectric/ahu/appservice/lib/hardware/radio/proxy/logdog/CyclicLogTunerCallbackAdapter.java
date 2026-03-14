/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.NonNull;

import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;

/**
 * TunerCallback用サイクリックログ
 * <p>
 * for framework use only
 */
public class CyclicLogTunerCallbackAdapter {

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-CyclicLogTunerCallbackAdapter-V01#
     */
    private CyclicLogTunerCallbackAdapter() {
    }

    /**
     * Close Adapter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-close-V01#
     */
    public static void close() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_CLOSE);
    }

    /**
     * CurrentProgramInfoの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-getCurrentProgramInfo-V01#
     */
    public static void getCurrentProgramInfo() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "getCurrentProgramInfo");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_GETCURRENTPROGRAMINFO);
    }

    /**
     * アンテナの接続状態を取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-isAntennaConnected-V01#
     */
    public static void isAntennaConnected() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "isAntennaConnected");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ISANTENNACONNECTED);
    }

    /**
     * エラー通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onError-V01#
     * <p>
     * onError()は、ハードウェアまたはシステムサービスで問題が発生したときの非同期操作の実行中にエラーが発生したときに呼び出されます。<BR>
     * <p>
     * @param status    [in] ErrorStatus
     */
    public static void onError(int status) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onError:" + status);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONERROR, status);
    }

    /**
     * カレント放送局情報更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onCurrentProgramInfoChanged-V01#
     * @param info  [in] カレント放送局情報
     */
    public static void onCurrentProgramInfoChanged(@NonNull RadioManager.ProgramInfo info) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onCurrentProgramInfoChanged:"
            + info.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONCURRENTPROGRAMINFOCHANGED, info);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * アンテナ接続状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onAntennaStateChange-V01#
     * @param connected [in] {@code true}接続中
     */
    public static void onAntennaStateChange(boolean connected) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onAntennaStateChange:"
            + connected
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
            LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONANTENNASTATECHANGE, connected);
    }

    /**
     * 放送局リスト更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onStationListUpdated-V01#
     */
    public static void onStationListUpdated() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onStationListUpdated");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTUPDATED);
    }

    /**
     * 放送局リスト更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onStationListUpdatedItem-V01#
     * @param lists [in] 更新されたList情報
     */
    public static void onStationListUpdatedItem(@NonNull List<RadioManager.ProgramInfo> lists) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onStationListUpdatedItem:"
            + lists.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }


        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
                LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTUPDATEDITEM, lists.size());

        for (RadioManager.ProgramInfo info : lists) {
            RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
                LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTUPDATEDITEM, info);
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
                LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTUPDATEDITEM);
    }

    /**
     * 放送局リストの未受信通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onStationListNoReceived-V01#
     * <p>
     * Scan実施後、Stationが受信できなかった場合に通知されます。
     * @throws none
     */
    public static void onStationListNoReceived() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onStationListNoReceived");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTNORECEIVED);
    }

    /**
     * Serviceの切り替え通知
     * @param info  [in] カレント放送局情報
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onServiceChanged-V01#
     */
    public static void onServiceChanged(@NonNull RadioManager.ProgramInfo info) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onServiceChanged:"
            + info.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONSERVICECHANGED, info);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Scanの進捗状況通知
     * @param progress  [in] 進捗状況
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onScanProgress-V01#
     */
    public static void onScanProgress(int progress) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onScanProgress:"
            + progress
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONSCANPROGRESS, progress);
    }

    /**
     * TunerのStatus変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onTunerStateChanged-V01#
     * @param tunerStatus   [in] TunerのStatus({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TunerStatus})
     */
    public static void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onTunerStateChanged:"
            + tunerStatus
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONTUNERSTATECHANGED, tunerStatus);
    }

    /**
     * Serviceの切り替え失敗通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onFailedServiceChanged-V01#
     */
    public static void onFailedServiceChanged() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onFailedServiceChanged");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONFAILEDSERVICECHANGED);
    }

    /**
     * EPG更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerCallbackAdapter-onCurrentEpgChanged-V01#
     * @param fwEpgs  [in] EpgList
     */
    public static void onCurrentEpgChanged(List<RadioManager.EpgInfo> fwEpgs) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER, "onCurrentEpgChanged:"
        + fwEpgs.toString());

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERCALLBACKADAPTER_ONCURRENTEPGCHANGED);
    }
}
