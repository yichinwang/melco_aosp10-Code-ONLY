/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.IntDef;

import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.*;

/**
 * LogUtilクラス
 * <p>
 * for framework use only
 */
public final class LogUtil {
    /**
     * Tag for Logging
     */
    private static final String TAG = "BroadcastRadio.LogUtil";

    /**
     * LogCatの有効
     */
    private static final Boolean ENABLE_LOG_CAT = false;

    public static final int RADIO_LOG_ID_COMMON                                     = 0;
    public static final int RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER                    = 1;
    public static final int RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER                    = 2;
    public static final int RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER           = 3;
    public static final int RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER               = 4;
    public static final int RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER      = 5;
    public static final int RADIO_LOG_ID_FRAMEWORK_RADIO_ANNOUNCEMENT               = 6;
    public static final int RADIO_LOG_ID_FRAMEWORK_RADIO_METADATA                   = 7;
    public static final int RADIO_LOG_ID_BROADCAST_RADIO_SERVICE                    = 8;
    public static final int RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE                = 9;
    public static final int RADIO_LOG_ID_HAL_TUNER                                  = 10;
    public static final int RADIO_LOG_ID_HAL_TUNER_CALLBACK                         = 11;
    public static final int RADIO_LOG_ID_HAL_TUNER_DIAG                             = 12;
    public static final int RADIO_LOG_ID_HAL_TUNER_DIAG_CALLBACK                    = 13;
    public static final int RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE                     = 14;
    public static final int RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT                     = 15;
    public static final int RADIO_LOG_ID_HAL_CONVERT                                = 16;
    public static final int RADIO_LOG_ID_EXTENDEDFRAMEWORK                          = 17;
    @IntDef(prefix = { "RADIO_LOG_ID_" }, value = {
        RADIO_LOG_ID_COMMON,
        RADIO_LOG_ID_FRAMEWORK_RADIO_MANAGER,
        RADIO_LOG_ID_FRAMEWORK_TUNER_ADAPTER,
        RADIO_LOG_ID_FRAMEWORK_TUNER_CALLBACK_ADAPTER,
        RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_ADAPTER,
        RADIO_LOG_ID_FRAMEWORK_TUNER_DIAG_CALLBACK_ADAPTER,
        RADIO_LOG_ID_FRAMEWORK_RADIO_ANNOUNCEMENT,
        RADIO_LOG_ID_FRAMEWORK_RADIO_METADATA,
        RADIO_LOG_ID_BROADCAST_RADIO_SERVICE,
        RADIO_LOG_ID_HAL_BROADCAST_RADIO_SERVICE,
        RADIO_LOG_ID_HAL_TUNER,
        RADIO_LOG_ID_HAL_TUNER_CALLBACK,
        RADIO_LOG_ID_HAL_TUNER_DIAG,
        RADIO_LOG_ID_HAL_TUNER_DIAG_CALLBACK,
        RADIO_LOG_ID_HAL_RADIO_TUNER_MODULE,
        RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT,
        RADIO_LOG_ID_HAL_CONVERT,
        RADIO_LOG_ID_EXTENDEDFRAMEWORK
    })
    public @interface RadioLogId {}

    /** Constructor */
    private LogUtil() {
    }

    /**
     * Framework用Logクラス
     */
    public static final class FwLog {

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-FwLog-FwLog-V01#
         */
        private FwLog() {
            // NOP
        }

        /**
         * Log Level ERROR
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-FwLog-e-V01#
         * <p>
         * 1つ以上のアプリケ－ションが正常に動作しない場合に出力される
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void e(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.e(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level WARN
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-FwLog-w-V01#
         * <p>
         * 復帰可能なエラー検知時に出力される
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void w(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.w(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level INFO
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-FwLog-i-V01#
         * <p>
         * 機能トレースメッセージ出力用
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void i(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.i(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level DEBUG
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-FwLog-d-V01#
         * <p>
         * 詳細なトレースメッセージを出力する
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void d(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.d(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level VERBOSE
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-FwLog-v-V01#
         * <p>
         * 各コンポーネントの詳細な内部動作を出力する
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void v(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.v(TAG, "ID" + logId + ":" + message);
            }
        }
    }

    /**
     * BroadCastService用Logクラス
     */
    public static final class HwLog {

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-HwLog-HwLog-V01#
         */
        private HwLog() {
            // NOP
        }

        /**
         * Log Level ERROR
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-HwLog-e-V01#
         * <p>
         * 1つ以上のアプリケ－ションが正常に動作しない場合に出力される
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void e(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.e(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level WARN
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-HwLog-w-V01#
         * <p>
         * 復帰可能なエラー検知時に出力される
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void w(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.w(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level INFO
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-HwLog-i-V01#
         * <p>
         * 機能トレースメッセージ出力用
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void i(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.i(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level DEBUG
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-HwLog-d-V01#
         * <p>
         * 詳細なトレースメッセージを出力する
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void d(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.d(TAG, "ID" + logId + ":" + message);
            }
        }
        /**
         * Log Level VERBOSE
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-LogUtil-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-LogUtil-HwLog-v-V01#
         * <p>
         * 各コンポーネントの詳細な内部動作を出力する
         * @param logId     [in] {@link RadioLogId}
         * @param message   [in] message
         */
        public static void v(@RadioLogId int logId, String message) {
            if(ENABLE_LOG_CAT == true) {
                LogdogSerial.v(TAG, "ID" + logId + ":" + message);
            }
        }
    }
}
