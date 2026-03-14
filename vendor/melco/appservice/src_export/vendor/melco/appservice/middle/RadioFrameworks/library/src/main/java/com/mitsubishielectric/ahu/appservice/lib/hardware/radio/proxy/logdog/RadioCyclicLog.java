/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.IntDef;
import android.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.*;

/**
 * LogFormatクラス
 * <p>
 * パフォーマンスに影響があるため原則VERBOSEはコードにいれないこと<BR>
 * ログレベルは以下の使用用途で使用する<BR>
 * FATAL      システムクラッシュ、システム再起動を引き起こしうるエラー発生時に出力する(使用しない)<BR>
 * ERROR      アプリケ－ションが正常に動作できないケースで出力する<BR>
 * WARN       APIのエラー等、アプリケ－ションが動作可能なエラーケースで出力する<BR>
 * INFO       APIコール、Process間通信箇所等多機能との切り分けを行うためのログを出力する<BR>
 * DEBUG      APIコール時の詳細Parameterのログを出力する<BR>
 * VERBOSE    Methodのルートログ(使用しない)<BR>
 * <p>
 * for framework use only
 */
public final class RadioCyclicLog {

    public static final int LOG_LEVEL_FATAL      = LogdogConstants.LOG_LEVEL_FATAL;
    public static final int LOG_LEVEL_ERROR      = LogdogConstants.LOG_LEVEL_ERROR;
    public static final int LOG_LEVEL_WARN       = LogdogConstants.LOG_LEVEL_WARN;
    public static final int LOG_LEVEL_INFO       = LogdogConstants.LOG_LEVEL_INFO;
    public static final int LOG_LEVEL_DEBUG      = LogdogConstants.LOG_LEVEL_DEBUG;
    public static final int LOG_LEVEL_VERBOSE    = LogdogConstants.LOG_LEVEL_VERBOSE;
    @IntDef(prefix = { "LOG_LEVEL_" }, value = {
        LOG_LEVEL_FATAL,
        LOG_LEVEL_ERROR,
        LOG_LEVEL_WARN,
        LOG_LEVEL_INFO,
        LOG_LEVEL_DEBUG,
        LOG_LEVEL_VERBOSE,
    })
    public @interface LogLevel {}

    /**
     * Cyclic Logの有効
     */
    public static final Boolean ENABLE_LOG_CYCLIC = true;

    /**
     * Constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioCyclicLog-V01#
     */
    private RadioCyclicLog() {
    }

    /**
     * サイクリックログデータクラス
     * <p>
     * ラジオのサイクリックログはこのクラス経由で取得する
     */
    public static final class RadioCyclicData extends LogdogCyclicData {

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioCyclicData-RadioCyclicData-V01#
         * <p>
         * LogdogCyclicDataのラッパークラス
         * @param logId [in] Log Id(2BYTE)
         */
        public RadioCyclicData(int logId) {
            super(logId);
        }
        /**
         * API IDの書き込み(2BYTE)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioCyclicData-putApiId-V01#
         * <p>
         * ApiIdデータをCyclicDataに書き込みます
         * @param data [in] 書き込むデータ
         */
        public void putApiId(int data) {
            byte[] byteData = new byte[2];
            byteData[0] = (byte)(data & 0xFF);
            byteData[1] = (byte)((data & 0xFF00) >> 8);

            this.put(byteData[0]);
            this.put(byteData[1]);
        }
        /**
         * Stringデータの書き込み(8Byte)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioCyclicData-putString8Byte-V01#
         * <p>
         * StringデータをCyclicDataに書き込みます
         * @param data [in] 書き込むデータ
         */
        public void putString8Byte(@NonNull String data) {
            if(data == null) {
                putStringXByte("", 8);
            } else {
                putStringXByte(data, 8);
            }
        }
        /**
         * Stringデータの書き込み(16Byte)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioCyclicData-putString16Byte-V01#
         * <p>
         * StringデータをCyclicDataに書き込みます
         * @param data [in] 書き込むデータ
         */
        public void putString16Byte(@NonNull String data) {
            if(data == null) {
                putStringXByte("", 16);
            } else {
                putStringXByte(data, 16);
            }
        }
        /**
         * Stringデータの書き込み(XByte)
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioCyclicData-putStringXByte-V01#
         * <p>
         * StringデータをCyclicDataに書き込みます
         * @param data      [in] 書き込むデータ
         * @param length    [in] データの長さ
         */
        private void putStringXByte(@NonNull String data, int length) {

            byte[] strData = data.getBytes();
            byte[] byteData = new byte[length];

            //配列にデータを格納
            for(int i = 0; i < byteData.length; i++){

                if(i >= strData.length){
                    break;
                }

                byteData[i] = strData[i];
            }

            // データ書き込み
            for(int i = 0; i < byteData.length; i++){
                this.put(byteData[i]);
            }
        }
    }

    /**
     * ServiceLog
     * <p>
     * ServiceLogはこのクラス経由で書き出す
     */
    public static final class RadioServiceLog extends ServiceLog {

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioServiceLog-RadioServiceLog-V01#
         * <p>
         * @param functionId    [in] functionId
         * @param className     [in] className
         */
        public RadioServiceLog(int functionId, @NonNull String className) {
            super(functionId, className);
        }
    }

    /**
     * ServiceConnectionLogクラス
     * <p>
     * ServiceConnectionLogはこのクラス経由で書き出す
     */
    public static final class RadioConnectionLog extends ServiceConnectionLog {

        /**
         * Constructor
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioCyclicLog-RadioConnectionLog-RadioConnectionLog-V01#
         * <p>
         * @param functionId    [in] functionId
         * @param className     [in] className
         */
        public RadioConnectionLog(int functionId, @NonNull String className) {
            super(functionId, className);
        }
    }

    /**
     * CyclicLogの初期化
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-initializeCyclicLog-V01#
     * <p>
     * @param cyclicId  [in] CyclicId
     */
    public static void initializeCyclicLog(@LogConstId.RadioCyclicId int cyclicId) {

        if(ENABLE_LOG_CYCLIC == true) {
            LogdogCyclic logDog = LogdogCyclic.getInstance(cyclicId);
            if(logDog != null) {
                logDog.initialize();

                RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_INITIALIZE);
                cyclicData.put(cyclicId);
                cyclicData.make();

                RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);
            } else {
                LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_COMMON, "initializeCyclicLog:"
                    + "cyclicId:" + cyclicId
                );
            }
        }
    }

    /**
     * CyclicLogの破棄
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-terminateCyclicLog-V01#
     * <p>
     * @param cyclicId  [in] CyclicId
     */
    public static void terminateCyclicLog(@LogConstId.RadioCyclicId int cyclicId) {

        if(ENABLE_LOG_CYCLIC == true) {
            LogdogCyclic logDog = LogdogCyclic.getInstance(cyclicId);
            if(logDog != null) {
                RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_TERMINATE);
                cyclicData.put(cyclicId);
                cyclicData.make();

                RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);

                logDog.terminate();
            } else {
                LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_COMMON, "terminateCyclicLog:"
                    + "cyclicId:" + cyclicId
                );
            }
        }
    }

    /**
     * CyclicLog書き込み
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-writeCyclicLog-V01#
     * <p>
     * @param cyclicId  [in] CyclicId
     * @param data      [in] Data
     * @param level     [in] Log Level
     */
    public static void writeCyclicLog(@LogConstId.RadioCyclicId int cyclicId, @NonNull RadioCyclicData data, int level) {

        if(ENABLE_LOG_CYCLIC == true) {
            LogdogCyclic logDog = LogdogCyclic.getInstance(cyclicId);
            if(logDog != null) {
                logDog.write(data, level);
            } else {
                LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_COMMON, "writeCyclicLog:"
                    + "cyclicId:" + cyclicId
                    + ", data:" + data.toString()
                    + ", level:" + level
                );
            }
        }
    }

    // --------------------------------------------------------------------------------
    // エラーログ(Log Level ERROR)
    // --------------------------------------------------------------------------------

    /**
     * エクセプションログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-exception-V01#
     * <p>
     * サイクリックログにエクセプションを出力します
     * @param cyclicId      [in] CyclicId
     * @param apiId         [in] API Id(2BYTE)
     * @param exceptionCode [in] ErrorCode(2BYTE)
     */
    public static void exception(@LogConstId.RadioCyclicId int cyclicId, int apiId, short exceptionCode) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_EXCEPTIONROUTE);
        cyclicData.putApiId(apiId);
        cyclicData.put(exceptionCode);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_ERROR);
    }

    /**
     * エラールートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-errorRoute-V01#
     * <p>
     * サイクリックログにエラールートログを出力します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     */
    public static void errorRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_ERRORROUTE);
        cyclicData.putApiId(apiId);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_ERROR);
    }

    /**
     * エラールートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-errorRoute-2-V01#
     * <p>
     * サイクリックログにエラールートログを出力します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(4BYTE)
     */
    public static void errorRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, int param1) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_ERRORROUTEP1);
        cyclicData.putApiId(apiId);
        cyclicData.put(param1);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_ERROR);
    }

    /**
     * エラールートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-errorRoute-3-V01#
     * <p>
     * サイクリックログにエラールートログを出力します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(4BYTE)
     * @param param2    [in] パラメータ2(4BYTE)
     */
    public static void errorRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, int param1, int param2) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_ERRORROUTEP2);
        cyclicData.putApiId(apiId);
        cyclicData.put(param1);
        cyclicData.put(param2);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_ERROR);
    }

    /**
     * エラールートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-errorRoute-4-V01#
     * <p>
     * サイクリックログにエラールートログを出力します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(4BYTE)
     * @param param2    [in] パラメータ2(4BYTE)
     * @param param3    [in] パラメータ3(4BYTE)
     */
    public static void errorRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, int param1, int param2, int param3) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_ERRORROUTEP3);
        cyclicData.putApiId(apiId);
        cyclicData.put(param1);
        cyclicData.put(param2);
        cyclicData.put(param3);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_ERROR);
    }

    /**
     * エラールートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-errorRoute-5-V01#
     * <p>
     * サイクリックログにエラールートログを出力します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(4BYTE)
     * @param param2    [in] パラメータ2(4BYTE)
     * @param param3    [in] パラメータ3(4BYTE)
     * @param param4    [in] パラメータ4(4BYTE)
     */
    public static void errorRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, int param1, int param2, int param3, int param4) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_ERRORROUTEP4);
        cyclicData.putApiId(apiId);
        cyclicData.put(param1);
        cyclicData.put(param2);
        cyclicData.put(param3);
        cyclicData.put(param4);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_ERROR);
    }
    // --------------------------------------------------------------------------------
    // ワーニングログ(Log Level WARN)
    // --------------------------------------------------------------------------------
    /**
     * ワーニングルートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-warningRoute-V01#
     * <p>
     * サイクリックログにワーニングルートログを出力します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(1BYTE)
     */
    public static void warningRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, Boolean param1) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_WARNINGROUTE);
        cyclicData.putApiId(apiId);
        cyclicData.put((param1 == true) ? (byte)1 : (byte)0);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_WARN);
    }
    // --------------------------------------------------------------------------------
    // インフォメーションログ(Log Level INFO)
    // --------------------------------------------------------------------------------
    /**
     * APIルートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-apiRoute-V01#
     * <p>
     * サイクリックログにAPIルートログを出力します<BR>
     * このAPIは引数のないAPIがFramework使用者にコールされたことを示します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     */
    public static void apiRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_APIROUTE);
        cyclicData.putApiId(apiId);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);
    }

    /**
     * APIルートログ(Int Parameter)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-apiRoute-2-V01#
     * <p>
     * サイクリックログにAPIルートログを出力します<BR>
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(4BYTE)
     */
    public static void apiRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, int param1) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_APIROUTEPINT);
        cyclicData.putApiId(apiId);
        cyclicData.put(param1);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);
    }

    /**
     * APIルートログ(Byte Parameter)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-apiRoute-3-V01#
     * <p>
     * サイクリックログにAPIルートログを出力します<BR>
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(1BYTE)
     */
    public static void apiRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, byte param1) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_APIROUTEPBYTE);
        cyclicData.putApiId(apiId);
        cyclicData.put(param1);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);
    }

    /**
     * APIルートログ(Boolean)
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-apiRoute-4-V01#
     * <p>
     * サイクリックログにAPIルートログを出力します<BR>
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(1BYTE)
     */
    public static void apiRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, Boolean param1) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_APIROUTEPBYTE);
        cyclicData.putApiId(apiId);
        cyclicData.put((param1 == true) ? (byte)1 : (byte)0);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);
    }

    /**
     * 配列データ書き込み開始
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-startArrayDataRoute-V01#
     * <p>
     * サイクリックログにAPIルートログを出力します<BR>
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param param1    [in] パラメータ1(4BYTE)
     */
    public static void startArrayDataRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, int param1) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_START_ARRAYDATA);
        cyclicData.putApiId(apiId);
        cyclicData.put(param1);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);
    }

    /**
     * 配列データ書き込み終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-endArrayDataRoute-V01#
     * <p>
     * サイクリックログにAPIルートログを出力します<BR>
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     */
    public static void endArrayDataRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_END_ARRAYDATA);
        cyclicData.putApiId(apiId);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_INFO);
    }

    // --------------------------------------------------------------------------------
    // デバッグログ(Log Level DEBUG)
    // --------------------------------------------------------------------------------

    // --------------------------------------------------------------------------------
    // デバッグログ(Log Level VERBOSE)
    // --------------------------------------------------------------------------------

    /**
     * Methodのルートログ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioCyclicLog-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioCyclicLog-methodRoute-V01#
     * <p>
     * サイクリックログにMethodルートログを出力します<BR>
     * このAPIはMethodのルート確認のために使用します
     * @param cyclicId  [in] CyclicId
     * @param apiId     [in] API Id(2BYTE)
     * @param count     [in] root count
     * @deprecated このAPIを使用したコードはコミットしないようにしてください。
     */
    @Deprecated
    public static void methodRoute(@LogConstId.RadioCyclicId int cyclicId, int apiId, short count) {

        if(ENABLE_LOG_CYCLIC == false) {
            return;
        }

        RadioCyclicData cyclicData = new RadioCyclicData(LogConstId.LOGID_COMMON_METHODROUTE);
        cyclicData.putApiId(apiId);
        cyclicData.put(count);
        cyclicData.make();

        RadioCyclicLog.writeCyclicLog(cyclicId, cyclicData, LOG_LEVEL_VERBOSE);
    }
}
