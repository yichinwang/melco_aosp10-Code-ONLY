/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager;

import android.annotation.NonNull;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * VehiclePowerManager用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLog {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-CyclicLog-V01#
     */
    private CyclicLog() {
        // NOP
    }

    /**
     * Managerの設定
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-setManager-V01#
     */
    public static void setManager() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "Service StartComplete");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_SETMANAGER);
    }

    /**
     * Instanceの取得
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-getInstance-V01#
     * @param iBinder   [in] 拡張ServiceManagerのBinder
     */
    public static void getInstance(@NonNull IBinder iBinder) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "CyclicLogVehiclePowerManager.getInstance:" + iBinder);
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_GETINSTANCE);

    }

    /**
     * Managerへのsubscribe
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-VehiclePowerManager-V01#
     * @param callback  [in] コールバック
     */
    public static void subscribe() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "subscribe");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_SUBSCRIBE);
    }

    /**
     * サービス開始完了通知
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-startComplete-V01#
     */
    public static void startComplete() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "startComplete");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STARTCOMPLETE);
    }

    /**
     * サービス終了完了通知
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-VehiclePowerManager-V01#
     */
    public static void stopComplete() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "stopComplete");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_STOPCOMPLETE);
    }

    /**
     * サービス再開始完了通知(Restart)
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-restartComplete-V01#
     */
    public static void restartComplete() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "restartComplete");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESTARTCOMPLETE);
    }

    /**
     * サービス再開始完了通知(Resume)
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-resumeComplete-V01#
     */
    public static void resumeComplete() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "resumeComplete");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_RESUMECOMPLETE);
    }

    /**
     * サービス開始通知
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-onAppStart-V01#
     */
    public static void onAppStart() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "onAppStart");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPSTART);
    }

    /**
     * サービス再開始通知
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-onAppRestart-V01#
     */
    public static void onAppRestart() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "onAppRestart");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPRESTART);
    }

    /**
     * アプリの停止通知
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-onAppStop-V01#
     */
    public static void onAppStop() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "onAppStop");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPSTOP);
    }

    /**
     * アプリの再開通知
     * Local Trace tag #SWUD-IF-RAD-FW-VehiclePowerManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-VehiclePowerManager-CyclicLog-onAppResume-V01#
     */
    public static void onAppResume() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "onAppResume");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPRESUME);
    }
}
