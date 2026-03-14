/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner;

import android.util.Log;

public class MLogger {
    public static final int LOG_KIND_PDB_MAIN = 0;   //Player MDDBメインスレッドログ追加
    public static final int LOG_KIND_PDB_SC1 = 1;   //Player MDDBスキャンスレッドログ追加
    public static final int LOG_KIND_PDB_CMG = 2;   //Player MDDB ContentManagerログ追加
    public static final int LOG_KIND_PDB_SYNC = 3;   //Player MDDB 外部呼出しスレッド用ログ追加
    /**
     * 文字列をログ出力する際のデフォルト長.
     */
    private static final int STRING_LOG_LEN = 10;
    private static final int STRING_LOG_LEN_16 = 16;
    private static final int STRING_LOG_LEN_32 = 32;
    private static final int STRING_LOG_LEN_48 = 48;
    private static final int STRING_LOG_LEN_64 = 64;
    private static final String TAG = "MDDBPlayer";
    private static final int LOG_LEVEL_ERROR = 1;
    private static final int LOG_LEVEL_INFO = 2;
    private static final int LOG_LEVEL_DEBUG = 3;
    private static final int LOG_LEVEL_VERBOSE = 4;

    static void logWrite(String header, LogdogCyclicData data, int level) {

        switch (level) {
            case LOG_LEVEL_ERROR: {
                Log.e(TAG, header + data.toString());
                break;
            }
            case LOG_LEVEL_INFO: {
                Log.i(TAG, header + data.toString());
                break;
            }
            case LOG_LEVEL_DEBUG: {
                Log.d(TAG, header + data.toString());
                break;
            }
            case LOG_LEVEL_VERBOSE: {
                Log.v(TAG, header + data.toString());
                break;
            }
            default: {
                break;
            }
        }
    }

    /**
     * Errorレベルのログ出力.
     *
     * @param log ログ情報
     */
    public static void error(MLogData log) {
        log.write(LOG_LEVEL_ERROR);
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
     * @param kind    ログ種別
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

    }

    /**
     * ログシステムの終了処理.
     */
    static void terminate() {

    }

    /**
     * 実装イメージを付けるためのダミークラス.
     */
    private static class LogdogCyclicData {
        StringBuffer mBuffer;

        LogdogCyclicData(int id) {
            mBuffer = new StringBuffer();
        }

        LogdogCyclicData put(long content) {
            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData put(int content) {
            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData put(short content) {
            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData put(byte content) {
            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData put(int size, String content) {

            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData put(boolean content) {
            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData put(float content) {
            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData put(double content) {
            mBuffer.append(", " + content);
            return this;
        }

        LogdogCyclicData make() {
            return this;
        }

        public String toString() {
            return mBuffer.toString();
        }
    }

    /**
     * ログ情報クラス.
     */
    public static class MLogData {
        private String mHeader;
        private LogdogCyclicData mData;
        private boolean mHasArg = false;
        private int mLogKind;

        private MLogData(int id, String header, int kind) {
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
            logWrite(mHeader, mData, level);
        }
    }
}
