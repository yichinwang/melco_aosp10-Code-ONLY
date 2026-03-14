/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.logdog;

import android.annotation.NonNull;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;

/**
 * LogDogManager
 * <p>
 * LogDogのWrapperクラス
 * <p>
 * for framework use only
 */
public class LogDogManager {

    /**
     * Singleton
     */
    private static final LogDogManager mManager = new LogDogManager();

    /**
     * ServiceLog
     */
    private RadioCyclicLog.RadioServiceLog mServiceLog = null;

    /**
     * ConnectionLog
     */
    private RadioCyclicLog.RadioConnectionLog mRadioConnectionLog = null;

    /** 初期化済みか？ */
    private boolean mInitialized = false;

    /**
     * ApplicationName
     * <P>
     * Logの出力に32文字までの制限があるため省略したアプリケーション名を使用する
     */
    public static final String APPLICATION_NAME = "extendedradioframework";

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-LogDogManager-V01#
     */
    private void LogDogManager() {
        // NOP
    }

    /**
     * Instanceの取得
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-getInstance-V01#
     * @return Instance
     */
    public static @NonNull LogDogManager getInstance() {
        return mManager;
    }

    /**
     * Logの初期化
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-initialize-V01#
     * @return {@link RadioCommon.Status}
     */
    public @RadioCommon.Status int initialize() {

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return RadioCommon.STATUS_OK;
        }
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "LogDogManager.initialize:"
            + "id:" + LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO
            + ", name:" + APPLICATION_NAME
        );

        mServiceLog = new RadioCyclicLog.RadioServiceLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, APPLICATION_NAME);
        mRadioConnectionLog = new RadioCyclicLog.RadioConnectionLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, APPLICATION_NAME);

        mInitialized = true;
        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_LOGODOGMANAGER_INITIALIZE);
        return RadioCommon.STATUS_OK;
    }

    /**
     * onCreate
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-onCreate-V01#
     */
    public void onCreate() {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "onCreate");

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }
        if(mInitialized == false) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_LOGODOGMANAGER_ONCREATE, 0);
            return;
        }

        mServiceLog.logOnCreate();
    }

    /**
     * onBind
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-onBind-V01#
     * @param intent    [in] intent
     */
    public void onBind(@NonNull Intent intent) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "onBind(); Intent: " + intent);

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }
        if(mInitialized == false) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_LOGODOGMANAGER_ONBIND, 0);
            return;
        }

        RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_LOGODOGMANAGER_ONBIND);
    }

    /**
     * onStartCommand
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-onStartCommand-V01#
     * @param intent    [in] intent
     * @param flags     [in] flags
     * @param startId   [in] startId
     */
    public void onStartCommand(@NonNull Intent intent, int flags, int startId) {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "onStartCommand(); Intent: " + intent + ", flags: " + flags + ", startId: " + startId);

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }
        if(mInitialized == false) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_LOGODOGMANAGER_ONSTARTCOMMAND, 0);
            return;
        }

        mServiceLog.logOnStartCommand();
    }

    /**
     * onDestroy
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-onDestroy-V01#
     */
    public void onDestroy() {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "onDestroy");

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }
        if(mInitialized == false) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_LOGODOGMANAGER_ONDESTROY, 0);
            return;
        }

        mServiceLog.logOnDestroy();
    }

    /**
     * サービス接続通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-onServiceConnected-V01#
     */
    public void onServiceConnected() {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "onServiceConnected");

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }
        if(mInitialized == false) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_LOGODOGMANAGER_ONSERVICECONNECTED, 0);
            return;
        }

        mRadioConnectionLog.logOnServiceConnected();
    }

    /**
     * サービスの切断通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-LogDogManager-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-LogDogManager-onServiceDisconnected-V01#
     */
    public void onServiceDisconnected() {
        LogUtil.HwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, "onServiceDisconnected");

        if(RadioCyclicLog.ENABLE_LOG_CYCLIC == false) {
            return;
        }
        if(mInitialized == false) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_LOGODOGMANAGER_ONSERVICEDISCONNECTED, 0);
            return;
        }

        mRadioConnectionLog.logOnServiceDisconnected();
    }
}