/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager;

import android.annotation.NonNull;
import android.os.IBinder;
import android.content.Context;
import android.content.ComponentName;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * ExtendedServiceManager用サイクリックログ
 * <p>
 * ParameterのチェックはAPIのコール側で行うこと
 * <p>
 * for framework use only
 */
public class CyclicLog {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-CyclicLog-CyclicLog-V01#
     */
    private CyclicLog() {
        // NOP
    }

    /**
     * Instanceの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-CyclicLog-getInstance-V01#
     */
    public static void getInstance() {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "ExtendedServiceManager.getInstance");
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_GETINSTANCE);
    }

    /**
     * サービスのバインド
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-CyclicLog-bindService-V01#
     * @param context   [in] context
     * @param callback  [in] 通知先のCallback
     */
    public static void bindService(@NonNull Context context, @NonNull ExtendedServiceManager.IServiceConnectionCallBack callback) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "ExtendedServiceManager.bindService:"
            + context
            + ", " + callback
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_BINDSERVICE);
    }

    /**
     * サービスのアンバインド
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-CyclicLog-unbindService-V01#
     * @param context   [in] context
     */
    public static void unbindService(@NonNull Context context) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "ExtendedServiceManager.unbindService:"
            + context
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_UNBINDSERVICE);
    }

    /**
     * サービス接続
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-CyclicLog-onServiceConnected-V01#
     * @param name      [in] Service名
     * @param service   [in] ServiceのBinder
     */
    public static void onServiceConnected(@NonNull ComponentName name, @NonNull IBinder service) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "onServiceConnected:"
            + name
            + ", " + service
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_ONSERVICECONNECTED);
    }

    /**
     * サービス接続の切断
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-CyclicLog-onServiceDisconnected-V01#
     * @param name      [in] Service名
     */
    public static void onServiceDisconnected(@NonNull ComponentName name) {

        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "onServiceDisconnected:"
            + name
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_ONSERVICEDISCONNECTED);
    }

    /**
     * サービスのIBinder取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-ExtendedServiceManager-CyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-ExtendedServiceManager-CyclicLog-getService-V01#
     * @param serviceName   [in] サービス名
     */
    public static void getService(@NonNull String serviceName) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_EXTENDEDFRAMEWORK, "getService:"
            + serviceName
        );
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_EXTENDEDSERVICEMANAGER_GETSERVICE);
    }
}
