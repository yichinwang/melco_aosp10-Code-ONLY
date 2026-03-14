/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.NonNull;

import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;

/**
 * TunerDiagCallbackAdapter用サイクリックログ
 * <p>
 * for framework use only
 */
public class CyclicLogTunerDiagCallbackAdapter {

    /**
     * コンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallbackAdapter-CyclicLogTunerDiagCallbackAdapter-V01#
     */
    private CyclicLogTunerDiagCallbackAdapter() {
    }

    /**
     * Close Adapter
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallbackAdapter-close-V01#
     */
    public static void close() {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "close");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_CLOSE);
    }

    /**
     * カレント放送局情報更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallbackAdapter-onCurrentProgramInfoChanged-V01#
     * @param info  [in] カレント放送局情報
     */
    public static void onCurrentProgramInfoChanged(@NonNull RadioManager.ProgramInfo info) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "onCurrentProgramInfoChanged:"
            + info.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONCURRENTPROGRAMINFOCHANGED, info);
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * TunerのStatus変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallbackAdapter-onTunerStateChanged-V01#
     * @param tunerStatus   [in] TunerのStatus({@link com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TunerStatus})
     */
    public static void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "onTunerStateChanged:"
            + tunerStatus
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONTUNERSTATECHANGED, tunerStatus);
    }

    /**
     * TunerUseStatus変更通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallbackAdapter-onTunerUseStateChanged-V01#
     */
    public static void onTunerUseStateChanged(List<RadioManager.TunerUseStatus> tuners) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "onTunerUseStateChanged:"
            + tuners
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONTUNERUSESTATECHANGED);
    }

    /**
     * Vendorの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallbackAdapter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallbackAdapter-onVendorStatusChanged-V01#
     * @param type      [in] Vendor Status type
     * @param params    [in] Parameter
     */
    public static void onVendorStatusChanged(int type, @NonNull List<String> params) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER, "onVendorStatusChanged:"
            + "type:" + type
            + ", params:" + params
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONVENDORSTATUSCHANGED);
    }
}