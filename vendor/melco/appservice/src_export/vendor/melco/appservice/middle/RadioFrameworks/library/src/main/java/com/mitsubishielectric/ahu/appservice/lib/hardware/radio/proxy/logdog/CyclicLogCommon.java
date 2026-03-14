/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

/**
 * 共通サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogCommon {

    /* Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-CyclicLogCommon-V01# */
    private CyclicLogCommon() {
    }

    /**
     * サイクリックログの初期化
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-initializeManager-V01#
     */
    public static void initializeManager() {
        RadioCyclicLog.initializeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO);
        RadioCyclicLog.initializeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_ERR);
    }

    /**
     * サイクリックログの破棄
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-terminateManager-V01#
     */
    public static void terminateManager() {
        RadioCyclicLog.terminateCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO);
        RadioCyclicLog.terminateCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_ERR);
    }

    /**
     * サイクリックログの初期化
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-initializeService-V01#
     */
    public static void initializeService() {
        RadioCyclicLog.initializeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO);
        RadioCyclicLog.initializeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO);
        RadioCyclicLog.initializeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR);
    }

    /**
     * サイクリックログの破棄
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-terminateService-V01#
     */
    public static void terminateService() {
        RadioCyclicLog.terminateCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO);
        RadioCyclicLog.terminateCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO);
        RadioCyclicLog.terminateCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR);
    }

    /**
     * ManagerAPIの引数エラーログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-managerApiBadValue-V01#
     * <p>
     * サイクリックログに引数エラーを出力します
     * @param apiId         [in] API Id(2BYTE)
     * @param argumentNo    [in] 引数番号(1BYTE) ※byteに丸めます
     * @param argumentValue [in] 引数値(4BYTE)
     */
    public static void managerApiBadValue(int apiId, int argumentNo, int argumentValue) {

        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER, "BadValue:"
            + "apiId:" + apiId
            + ", argumentNo:" + argumentNo
            + ", argumentValue:" + argumentValue
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_BADVALUE);
        cyclicData.putApiId(apiId);
        cyclicData.put((byte)argumentNo);
        cyclicData.put(argumentValue);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_ERR, cyclicData, RadioCyclicLog.LOG_LEVEL_WARN);
    }

    /**
     * Extended Framework APIのエラールートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-managerApiErrorRoute-V01#
     * <p>
     * サイクリックログにエラールートログを出力します
     * @param apiId     [in] API Id(2BYTE)
     * @param routeNo   [in] ルート番号(1BYTE) ※byteに丸めます
     */
    public static void managerApiErrorRoute(int apiId, int routeNo) {

        LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "ErrorRoute:"
            + "apiId:" + apiId
            + ", routeNo:" + routeNo
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_METHODERRORROUTE);
        cyclicData.putApiId(apiId);
        cyclicData.put((byte)routeNo);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_ERR, cyclicData, RadioCyclicLog.LOG_LEVEL_WARN);
    }

    /**
     * Extended Framework APIの結果ログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-managerApiResult-V01#
     * @param apiId     [in] API Id(2BYTE)
     * @param result    [in] APIの結果
     */
    public static void managerApiResult(int apiId, int result) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "AIDL Result:"
            + "apiId:" + apiId
            + ", result:" + result
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ENDCOMMUNICATIONWITHRESULT);
        cyclicData.putApiId(apiId);
        cyclicData.put(result);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Extended Framework APIのAPI終了ログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-managerApiEndCommunication-V01#
     * <p>
     * Extended FrameworkとのProcess間通信が完了したことを出力するためのLog
     * @param apiId     [in] API Id(2BYTE)
     */
    public static void managerApiEndCommunication(int apiId) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "AIDL Result:"
            + "apiId:" + apiId
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ENDCOMMUNICATION);
        cyclicData.putApiId(apiId);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Extended Framework APIの引数エラーログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-extendedFrameworkApiBadValue-V01#
     * <p>
     * サイクリックログに引数エラーを出力します
     * @param apiId         [in] API Id(2BYTE)
     * @param argumentNo    [in] 引数番号(1BYTE) ※byteに丸めます
     * @param argumentValue [in] 引数値(4BYTE)
     */
    public static void extendedFrameworkApiBadValue(int apiId, int argumentNo, int argumentValue) {

        LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "BadValue:"
            + "apiId:" + apiId
            + ", argumentNo:" + argumentNo
            + ", argumentValue:" + argumentValue
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_BADVALUE);
        cyclicData.putApiId(apiId);
        cyclicData.put((byte)argumentNo);
        cyclicData.put(argumentValue);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR, cyclicData, RadioCyclicLog.LOG_LEVEL_WARN);
    }

    /**
     * Extended Framework APIのエラールートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-extendedFrameworkApiErrorRoute-V01#
     * <p>
     * サイクリックログにエラールートログを出力します
     * @param apiId     [in] API Id(2BYTE)
     * @param routeNo   [in] ルート番号(1BYTE) ※byteに丸めます
     */
    public static void extendedFrameworkApiErrorRoute(int apiId, int routeNo) {

        LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "BadValue:"
            + "apiId:" + apiId
            + ", routeNo:" + routeNo
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_METHODERRORROUTE);
        cyclicData.putApiId(apiId);
        cyclicData.put((byte)routeNo);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR, cyclicData, RadioCyclicLog.LOG_LEVEL_WARN);
    }

    /**
     * HALのAPIの結果ログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-halApiResult-V01#
     * @param apiId     [in] API Id(2BYTE)
     * @param result    [in] APIの結果
     */
    public static void halApiResult(int apiId, int result) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "HIDL Result:"
            + "apiId:" + apiId
            + ", result:" + result
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ENDCOMMUNICATIONWITHHALRESULT);
        cyclicData.putApiId(apiId);
        cyclicData.put(result);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * HALのAPI終了ログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-halApiEndCommunication-V01#
     * <p>
     * HALとのProcess間通信が完了したことを出力するためのLog
     * @param apiId     [in] API Id(2BYTE)
     */
    public static void halApiEndCommunication(int apiId) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "HIDL Result:"
            + "apiId:" + apiId
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ENDCOMMUNICATION);
        cyclicData.putApiId(apiId);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * 外部モジュールのAPI終了ログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogCommon-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogCommon-otherMoudleApiEndCommunication-V01#
     * <p>
     * 外部モジュールとのProcess間通信が完了したことを出力するためのLog
     * @param apiId     [in] API Id(2BYTE)
     */
    public static void otherMoudleApiEndCommunication(int apiId) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "Other Module Result:"
            + "apiId:" + apiId
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_COMMON_ENDCOMMUNICATION);
        cyclicData.putApiId(apiId);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }
}
