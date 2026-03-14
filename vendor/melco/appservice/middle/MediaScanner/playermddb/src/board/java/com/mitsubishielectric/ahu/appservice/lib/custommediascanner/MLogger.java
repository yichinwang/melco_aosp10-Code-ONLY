/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;

public class MLogger {
    /**
     * 文字列をログ出力する際のデフォルト長.
     */
    private static final int STRING_LOG_LEN = 10;
    private static final int STRING_LOG_LEN_16 = 16;
    private static final int STRING_LOG_LEN_32 = 32;
    private static final int STRING_LOG_LEN_48 = 48;
    private static final int STRING_LOG_LEN_64 = 64;
    private static final String TAG = "MDDBPlayer";

    private static int LOG_LEVEL_FATAL = LogdogConstants.LOG_LEVEL_FATAL;
    private static int LOG_LEVEL_ERROR = LogdogConstants.LOG_LEVEL_ERROR;
    private static int LOG_LEVEL_WARN = LogdogConstants.LOG_LEVEL_WARN;
    private static int LOG_LEVEL_INFO = LogdogConstants.LOG_LEVEL_INFO;
    private static int LOG_LEVEL_DEBUG = LogdogConstants.LOG_LEVEL_DEBUG;
    private static int LOG_LEVEL_VERBOSE = LogdogConstants.LOG_LEVEL_VERBOSE;

    //Fake value just for building package w/o Logdog
    // private static int LOG_LEVEL_FATAL = 0;
    // private static int LOG_LEVEL_ERROR = 1;
    // private static int LOG_LEVEL_WARN = 2;
    // private static int LOG_LEVEL_INFO = 3;
    // private static int LOG_LEVEL_DEBUG = 4;
    // private static int LOG_LEVEL_VERBOSE = 5;


    public static int LOG_KIND_PDB_MAIN =  1001;   //Player MDDBメインスレッドログ追加
    public static int LOG_KIND_PDB_SC1  =  1002;   //Player MDDBスキャンスレッドログ追加
    public static int LOG_KIND_PDB_CMG =  1003;   //Player MDDB ContentManagerログ追加
    public static int LOG_KIND_PDB_SYNC =  1004;  //Player MDDB 外部呼出しスレッド用ログ追加

    static void logWrite(LogdogCyclicData data, int functionId, int level) {
        LogdogCyclic.getInstance(functionId).write(data, level);
    }


    /**
     * Errorレベルのログ出力.
     *
     * @param log ログ情報
     */
    public static void error(MLogData log) {
    	// Errorレベルのログは出力禁止のため、Warnレベルのログを出力する(CACDF-24250)
        log.write(LOG_LEVEL_WARN);
    }

    /**
     * Infoレベルのログ出力.
     *
     * @param log ログ情報
     */
    public static void info(MLogData log) {
        log.write(LOG_LEVEL_INFO);
    }

    /**
     * Debugレベルのログ出力.
     *
     * @param log ログ情報
     */
    public static void debug(MLogData log) {
        log.write(LOG_LEVEL_DEBUG);
    }

    /**
     * Verboseレベルのログ出力.
     *
     * @param log ログ情報
     */
    public static void verbose(MLogData log) {
        log.write(LOG_LEVEL_VERBOSE);
    }

    /**
     * ログデータの作成.
     *
     * @param kind ログ種別
     * @param message ログビューアに表示させるメッセージ(Hashを取るため、異なるログはmessageを変えること)
     * @return ログ情報
     */
    public static MLogData log(int kind, String message) {
        int hashId = message.hashCode();
        return new MLogData(hashId, message, kind);
    }

    /**
     * ログシステムの初期化処理.
     */
    static void initialize() {
        LogdogCyclic.getInstance(LOG_KIND_PDB_MAIN).initialize();
        LogdogCyclic.getInstance(LOG_KIND_PDB_SC1).initialize();
        LogdogCyclic.getInstance(LOG_KIND_PDB_CMG).initialize();
        LogdogCyclic.getInstance(LOG_KIND_PDB_SYNC).initialize();
    }

    /**
     * ログシステムの終了処理.
     */
    static void terminate() {
        LogdogCyclic.getInstance(LOG_KIND_PDB_MAIN).terminate();
        LogdogCyclic.getInstance(LOG_KIND_PDB_SC1).terminate();
        LogdogCyclic.getInstance(LOG_KIND_PDB_CMG).terminate();
        LogdogCyclic.getInstance(LOG_KIND_PDB_SYNC).terminate();
    }

    /**
     * ログ情報クラス.
     */
    public static class MLogData {
        private String mHeader;
        private LogdogCyclicData mData;
        private boolean mHasArg = false;
        private int mLogKind;

        private MLogData(int id, String header,int kind) {
            mData = new LogdogCyclicData(id);
            mHeader = header;
            mLogKind = kind;
        }

        /**
         * long型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData i8(long data) {
            mHasArg = true;
            mData.put(data);
            return this;
        }

        /**
         * int型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData i4(int data) {
            mHasArg = true;
            mData.put(data);
            return this;
        }

        /**
         * short型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData i2(short data) {
            mHasArg = true;
            mData.put(data);
            return this;
        }

        /**
         * byte型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData i1(byte data) {
            mHasArg = true;
            mData.put(data);
            return this;
        }

        /**
         * boolean型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData b1(boolean data) {
            mHasArg = true;
            mData.put(data);
            return this;
        }

        /**
         * string型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData s10(String data) {
            mHasArg = true;
            mData.put(STRING_LOG_LEN, data);
            return this;
        }

        /**
         * string型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData s16(String data) {
            mHasArg = true;
            mData.put(STRING_LOG_LEN_16, data);
            return this;
        }

        /**
         * string型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData s32(String data) {
            mHasArg = true;
            mData.put(STRING_LOG_LEN_32, data);
            return this;
        }

        /**
         * string型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData s48(String data) {
            mHasArg = true;
            mData.put(STRING_LOG_LEN_48, data);
            return this;
        }

        /**
         * string型情報を追加.
         *
         * @param data データ
         * @return ログ情報
         */
        public MLogData s64(String data) {
            mHasArg = true;
            mData.put(STRING_LOG_LEN_64, data);
            return this;
        }

        /**
         * ログ情報書き込み.
         *
         * @param level ログレベル
         */
        private void write(int level) {
            if (mHasArg) {
                mData.make();
            }
            logWrite(mData, mLogKind, level);
        }
    }

}
