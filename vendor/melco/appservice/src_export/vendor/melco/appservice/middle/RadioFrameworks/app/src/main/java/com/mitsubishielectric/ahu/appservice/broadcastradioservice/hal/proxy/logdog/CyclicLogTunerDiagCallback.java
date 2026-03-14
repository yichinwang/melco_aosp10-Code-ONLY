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
 * TunerDiagCallback用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLogTunerDiagCallback {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallback-CyclicLogTunerDiagCallback-V01#
     */
    private CyclicLogTunerDiagCallback() {
    }

    /**
     * カレント放送局情報更新通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallback-onCurrentProgramInfoChangedForDiag-V01#
     * @param fwInfo  [in] カレント放送局情報
     */
    public static void onCurrentProgramInfoChangedForDiag(@NonNull RadioManager.ProgramInfo fwInfo) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG_CALLBACK, "onCurrentProgramInfoChanged:"
            + fwInfo.toString()
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = CyclicLogRadioManager.makePrgoramInfo(
            LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_CURRENTPROGRAMINFOCHANGEDFORDIAG, fwInfo);

        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // Receive Log
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * Tunerの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallback-onTunerStateChangedForDiag-V01#
     * @param state [in] Tunerの状態
     */
    public static void onTunerStateChangedForDiag(byte state) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG_CALLBACK, "onTunerStateChanged:"
            + "state:" + state
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONTUNERSTATECHANGEDFORDIAG, state);

        // Receive Log
        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONTUNERSTATECHANGEDFORDIAG);
        cyclicData.put(state);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * TunerUseStatusの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallback-onTunerUseStateChangedForDiag-V01#
     * @param useStatus [in] Tunerの状態
     */
    public static void onTunerUseStateChangedForDiag(List<RadioManager.TunerUseStatus> useStatus) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG_CALLBACK, "onTunerUseStateChangedForDiag:"
            + "useStatus:" + useStatus
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONTUNERUSESTATECHANGEDFORDIAG, useStatus.size());

        for (RadioManager.TunerUseStatus status : useStatus){
            RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONTUNERUSESTATECHANGEDFORDIAG);
            cyclicData.put(status.getBand());
            cyclicData.put((byte)status.getTuner());
            cyclicData.put((byte)status.getStatus());
            cyclicData.make();
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }

        RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
                LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONTUNERUSESTATECHANGEDFORDIAG);
    }

    /**
     * Vendorの状態変化通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-CyclicLogTunerDiagCallback-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-CyclicLogTunerDiagCallback-onVendorStatusChangedForDiag-V01#
     * @param type      [in] Vendor Status type
     * @param params    [in] Parameter
     */
    public static void onVendorStatusChangedForDiag(int type, @NonNull List<String> params) {

        LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_HAL_TUNER_DIAG_CALLBACK, "onVendorStatusChangedForDiag:"
            + "type:" + type
            + ", params:" + params
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO, LogConstId.LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONVENDORSTATUSCHANGEDFORDIAG);
    }
}