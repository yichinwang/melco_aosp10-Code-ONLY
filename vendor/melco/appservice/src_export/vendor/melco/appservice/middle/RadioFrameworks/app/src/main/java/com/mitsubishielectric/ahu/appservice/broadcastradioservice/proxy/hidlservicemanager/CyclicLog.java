/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.hidlservicemanager;

import android.annotation.NonNull;
import android.content.Context;
import android.content.ComponentName;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * HidlServiceManager用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLog {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-HidlServiceManager-CyclicLog-CyclicLog-V01#
     */
    private CyclicLog() {
        // NOP
    }

    /**
     * Instanceの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-HidlServiceManager-CyclicLog-getInstance-V01#
     */
    public static void getInstance() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "HidlServiceManager.getInstance");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_GETINSTANCE);

    }

    /**
     * Managerへのsubscribe
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-HidlServiceManager-CyclicLog-subscribe-V01#
     * @param hwServiceName [in] サービス名
     */
    public static void subscribe(@NonNull String hwServiceName) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "subscribe:" + hwServiceName);

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_SUBSCRIBE);
        cyclicData.putString16Byte(hwServiceName);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
    }

    /**
     * HALサービスの登録通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-HidlServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-HidlServiceManager-CyclicLog-onRegistration-V01#
     * @param fqName        [in] HALのモジュール名
     * @param serviceName   [in] サービス名
     * @param preexisting   [in] Serviceがすでに起動しているか？
     */
    public static void onRegistration(String fqName, String serviceName, boolean preexisting) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "onRegistration:"
            + "fqName:" + fqName
            + ", serviceName:" + fqName
            + ", preexisting:" + preexisting
        );

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HIDLSERVICEMANAGER_ONREGISTRATION);
        if(fqName != null) {
            cyclicData.putString16Byte(fqName);
        } else {
            cyclicData.putString16Byte("");
        }
        if(serviceName != null) {
            cyclicData.putString16Byte(serviceName);
        } else {
            cyclicData.putString16Byte("");
        }
        cyclicData.put((preexisting == true) ? (byte)1 : (byte)0);
        cyclicData.make();
        RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);

        // 起動の1度目以外はHALのクラッシュの可能性が高いのでErrorLogに残しておく
        if(preexisting == false) {
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR, cyclicData, RadioCyclicLog.LOG_LEVEL_INFO);
        }
    }
}
