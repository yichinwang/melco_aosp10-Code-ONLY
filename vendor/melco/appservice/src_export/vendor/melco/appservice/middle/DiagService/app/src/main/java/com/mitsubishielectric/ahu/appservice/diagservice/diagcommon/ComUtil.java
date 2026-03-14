/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import android.annotation.TargetApi;
import android.os.Build;
//import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//*****************************************************************************
//外部クラスインポート

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComUtilクラス.
 *<p></p>
 *    note    共通で使用する関数クラス
 *            本クラスのインスタンス化を禁止する。
 */
public class ComUtil {

    private ComUtil(){}        //インスタンス化禁止

    private static final int        COM_HEXDUMP_CHAR_MAX_NUM        =    (16);        //Dump(Hex) 1行出力最大文字数

    //Logdog関連定義
    private static final int    LOG_KIND_STR                 = (0);      //文字列出力
    private static final int    LOG_KIND_DUMP                = (1);      //Hexダンプ出力
    private static final int    LOGDOG_DIAG_SRV_ID          = (1125);   //LogdogのDiagService用バッファID
    private static final int    LOGDOG_STR_LOG_ID           = (0);      //文字列出力用ログID：1-99:String
    private static final int    LOGDOG_DUMP_LOG_ID          = (100);    //Hexダンプ出力用ログID：100-xxx:Dump
    private static final int    LOGDOG_CLASS_FUNC_LENGTH   = (56);     //Class_FuntionNameの出力長
    private static final int    LOGDOG_STR_LENGTH           = (72);     //文字列時の1行の出力長
    private static final int    LOGDOG_DUMP_LENGTH          = (52);     //Dump時の1行の出力長
    private static final int    LOGDOG_MAX_LINE             = (8);      //Logdog最大出力行数
    private static final String LOGDOG_TITLE_CONTINUE       = "continue"; //分割した2つ目以降のログタイトル付与文字列

    // *****************************************************************************
    // クラス定義
    //1出力分CyclocLog情報
    private static class DiagCyclicLogInfo {
        private int mLogSize = 0; //1行の最大長
        private String mLogStr = ""; //ログ文字列

        //コンストラクタ
        DiagCyclicLogInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        void clear() {
            mLogSize = 0; //1行の最大長
            mLogStr = ""; //ログ文字列
        }

        //データ設定
        /**
         * variable set.
         *
         * @param logInfo log info
         */
        @SuppressWarnings("unused") //将来拡張用
        public void set(DiagCyclicLogInfo logInfo) {
            clear(); //領域クリア
            mLogSize = logInfo.mLogSize;
            mLogStr = logInfo.mLogStr;
        }

        //データ取得
        /**
         * variable get.
         *
         */
        @SuppressWarnings("unused") //将来拡張用
        public DiagCyclicLogInfo get() {
            DiagCyclicLogInfo info = new DiagCyclicLogInfo();

            info.mLogSize = mLogSize;
            info.mLogStr = mLogStr;

            return info;
        }
    }

    // *****************************************************************************
    // メンバ関数

    /**
     * デバッグ出力(文字列).
     *
     * @param str [in]    str    出力文字列
     * @see             "-"
     */
    public static synchronized void outputDebug(String str) {
        List<DiagCyclicLogInfo> strList = new ArrayList<>(); //ログリスト
        DiagCyclicLogInfo logInfo; //ログ情報
        int count; //ログカウント
        boolean isFirst; //初回出力フラグ(false:初回, true:2回目以降)

        //初期化
        count = 0;
        isFirst = false;

        //サイズチェック
        if (str.length() <= 0) {
            //文字列なし
            //タイトル行
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_CLASS_FUNC_LENGTH;
            logInfo.mLogStr = createClassFuncNameStr();
            strList.add(logInfo);
            //エラーメッセージ
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_STR_LENGTH;
            logInfo.mLogStr = "ERROR size NG (size:" + str.length() + ")";
            strList.add(logInfo);
        } else {
            //文字列あり
            Matcher match = Pattern.compile("[\\s\\S]{1," + LOGDOG_STR_LENGTH + "}").matcher(str); //分割
            while (match.find()) {
                if (count == 0) {
                    //タイトル行設定
                    logInfo = new DiagCyclicLogInfo();
                    logInfo.mLogSize = LOGDOG_CLASS_FUNC_LENGTH;
                    //noinspection PointlessBooleanExpression //比較の明示化
                    if (isFirst == false) {
                        logInfo.mLogStr = createClassFuncNameStr(); //クラス名と関数名
                        isFirst = true; //初回出力済みに設定
                    } else {
                        logInfo.mLogStr = createClassFuncNameStr() + LOGDOG_TITLE_CONTINUE; //クラス名と関数名とcontinue
                    }
                    strList.add(logInfo); //リストに追加
                    count = count + 1; //行数をカウントアップ
                }
                //文字列設定
                logInfo = new DiagCyclicLogInfo();
                logInfo.mLogSize = LOGDOG_STR_LENGTH;
                logInfo.mLogStr = match.group();
                strList.add(logInfo); //リストに追加
                //行数設定
                if (count < LOGDOG_MAX_LINE - 1) {
                    //最大行数を超えていない
                    count = count + 1; //行数をカウントアップ
                } else {
                    //最大行数を超える
                    count = 0; //初期化
                }
            }
        }

        //ログ出力
        outputLogStr(strList, LOG_KIND_STR);
    }

    /**
     * デバッグ出力(Hexダンプ バッファ).
     *
     * @param data [in]    出力データ(配列)
     * @param size [in]    バッファサイズ
     * @see             "-"
     */
    @TargetApi(Build.VERSION_CODES.O)
    public static synchronized void outputDebugHexDump(byte[] data, int size) {
        List<String> tempStrList = new ArrayList<>(); //テンポラリ文字列リスト
        List<DiagCyclicLogInfo> strList = new ArrayList<>(); //ログリスト
        DiagCyclicLogInfo logInfo; //ログ情報

        //サイズチェック
        if ((size <= 0) || (data.length < size)) {
            //タイトル行
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_CLASS_FUNC_LENGTH;
            logInfo.mLogStr = createClassFuncNameStr();
            strList.add(logInfo);
            //エラーメッセージ
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_STR_LENGTH;
            logInfo.mLogStr = "ERROR size NG (size:" + size + " data.length:" + data.length + ")";
            strList.add(logInfo);
            //ログ出力
            outputLogStr(strList, LOG_KIND_STR);
            return;
        }

        //データ出力(1行 16Byte出力)
        String strData;        //出力データ
        StringBuilder strDataBuilder = new StringBuilder();
        for (int i = 0; i < size; i++) {
            //Hex変換しデータ追加
            strDataBuilder.append(String.format("%02x ", Byte.toUnsignedInt(data[i])));

            //noinspection ConditionCoveredByFurtherCondition
            if ((i != 0) && ((i % COM_HEXDUMP_CHAR_MAX_NUM) == (COM_HEXDUMP_CHAR_MAX_NUM - 1))) {    //16Byteたまった場合
                //テンポラリへ1行分設定
                tempStrList.add(strDataBuilder.toString());
                strDataBuilder = new StringBuilder();
            }
        }
        strData = strDataBuilder.toString();
        if (!strData.equals("")) {    //残出力データあり
            //テンポラリへ1行分設定
            tempStrList.add(strDataBuilder.toString());
            //noinspection UnusedAssignment         //明示的に初期化
            strData = "";
        }

        //タイトル行を付加しつつ、DiagCyclicLogInfo形式へ変換してリストへ追加
        int cnt; //ループカウンタ
        int setCount; //設定行数カウント
        boolean isFirst; //初回出力フラグ(false:初回, true:2回目以降)

        //初期化
        isFirst = false;
        setCount = 0;
        //リスト件数分繰り返す
        for (cnt = 0; cnt < tempStrList.size(); cnt++) {
            if (setCount == 0) {
                //タイトル行設定
                logInfo = new DiagCyclicLogInfo();
                logInfo.mLogSize = LOGDOG_CLASS_FUNC_LENGTH;
                //noinspection PointlessBooleanExpression //比較の明示化
                if (isFirst == false) {
                    //noinspection UnnecessaryCallToStringValueOf
                    logInfo.mLogStr = createClassFuncNameStr() + "n=" + String.valueOf(size); //クラス名と関数名とサイズ
                    isFirst = true; //初回出力済みに設定
                } else {
                    logInfo.mLogStr = createClassFuncNameStr() + LOGDOG_TITLE_CONTINUE; //クラス名と関数名とcontinue
                }
                strList.add(logInfo); //リストに追加
                setCount = setCount + 1; //行数をカウントアップ
            }
            //文字列設定
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_DUMP_LENGTH;
            logInfo.mLogStr = tempStrList.get(cnt);
            strList.add(logInfo); //リストに追加
            //行数設定
            if (setCount < LOGDOG_MAX_LINE - 1) {
                //最大行数を超えていない
                setCount = setCount + 1; //行数をカウントアップ
            } else {
                //最大行数を超える
                setCount = 0; //初期化
            }
        }

        //ログ出力
        outputLogStr(strList, LOG_KIND_DUMP);
    }

    /**
     * デバッグ出力(Hexダンプ リスト).
     *
     * @param data [in]    出力データ(リスト)
     * @see             "-"
     */
    @TargetApi(Build.VERSION_CODES.O)
    public static synchronized void outputDebugHexDump(List<Byte> data) {
        List<String> tempStrList = new ArrayList<>(); //テンポラリ文字列リスト
        List<DiagCyclicLogInfo> strList = new ArrayList<>(); //ログリスト
        DiagCyclicLogInfo logInfo; //ログ情報
        String strData;        //出力データ

        //サイズチェック
        if (data.size() <= 0) {
            //タイトル行
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_CLASS_FUNC_LENGTH;
            logInfo.mLogStr = createClassFuncNameStr();
            strList.add(logInfo);
            //エラーメッセージ
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_STR_LENGTH;
            logInfo.mLogStr = "ERROR size NG (size:" + data.size() + ")";
            strList.add(logInfo);
            //ログ出力
            outputLogStr(strList, LOG_KIND_STR);
            return;
        }

        //データ出力(1行 16Byte出力)
        StringBuilder strDataBuilder = new StringBuilder();
        for (int i = 0; i < data.size(); i++) {
            //Hex変換しデータ追加
            strDataBuilder.append(String.format("%02x ", Byte.toUnsignedInt(data.get(i))));

            //noinspection ConditionCoveredByFurtherCondition
            if ((i != 0) && ((i % COM_HEXDUMP_CHAR_MAX_NUM) == (COM_HEXDUMP_CHAR_MAX_NUM - 1))) {    //16Byteたまった場合
                //テンポラリへ1行分設定
                tempStrList.add(strDataBuilder.toString());
                strDataBuilder = new StringBuilder();
            }
        }
        strData = strDataBuilder.toString();
        if (!strData.equals("")) {    //残出力データあり
            //テンポラリへ1行分設定
            tempStrList.add(strDataBuilder.toString());
            //noinspection UnusedAssignment         //明示的に初期化
            strData = "";
        }

        //タイトル行を付加しつつ、DiagCyclicLogInfo形式へ変換してリストへ追加
        int cnt; //ループカウンタ
        int setCount; //設定行数カウント
        boolean isFirst; //初回出力フラグ(false:初回, true:2回目以降)

        //初期化
        isFirst = false;
        setCount = 0;
        //リスト件数分繰り返す
        for (cnt = 0; cnt < tempStrList.size(); cnt++) {
            if (setCount == 0) {
                //タイトル行設定
                logInfo = new DiagCyclicLogInfo();
                logInfo.mLogSize = LOGDOG_CLASS_FUNC_LENGTH;
                //noinspection PointlessBooleanExpression //比較の明示化
                if (isFirst == false) {
                    //noinspection UnnecessaryCallToStringValueOf
                    logInfo.mLogStr = createClassFuncNameStr() + "n=" + String.valueOf(data.size()); //クラス名と関数名とサイズ
                    isFirst = true; //初回出力済みに設定
                } else {
                    logInfo.mLogStr = createClassFuncNameStr() + LOGDOG_TITLE_CONTINUE; //クラス名と関数名とcontinue
                }
                strList.add(logInfo); //リストに追加
                setCount = setCount + 1; //行数をカウントアップ
            }
            //文字列設定
            logInfo = new DiagCyclicLogInfo();
            logInfo.mLogSize = LOGDOG_DUMP_LENGTH;
            logInfo.mLogStr = tempStrList.get(cnt);
            strList.add(logInfo); //リストに追加
            //行数設定
            if (setCount < LOGDOG_MAX_LINE - 1) {
                //最大行数を超えていない
                setCount = setCount + 1; //行数をカウントアップ
            } else {
                //最大行数を超える
                setCount = 0; //初期化
            }
        }

        //ログ出力
        outputLogStr(strList, LOG_KIND_DUMP);
    }

    //ログ出力
    private static void outputLogStr(List<DiagCyclicLogInfo> strList, int kind) {
        LogdogCyclicData logData;   //Logdogの情報
        int logId; //ログID

        PROCESSEND: {
            //ログデータ有無確認
            if (strList.size() <= 0) {
                //1出力分CyclocLog情報リストに1件もデータが登録されていない
                //エラーログ設定(ログIDは文字列出力)
                LogdogCyclicData errorLogData = new LogdogCyclicData(LOGDOG_STR_LOG_ID + 1);
                errorLogData.put(LOGDOG_CLASS_FUNC_LENGTH, createClassFuncNameStr());
                errorLogData.put(LOGDOG_STR_LENGTH, "Error No Log");
                errorLogData.make();
                LogdogCyclic.getInstance(LOGDOG_DIAG_SRV_ID).write(errorLogData, LogdogConstants.LOG_LEVEL_INFO);
                break PROCESSEND; //以降の処理を行わず終了
            }

            //ログID設定
            switch (kind) {
                case LOG_KIND_STR:
                    //文字列出力
                    logId = LOGDOG_STR_LOG_ID;
                    break;
                case LOG_KIND_DUMP:
                    //Hexダンプ出力
                    logId = LOGDOG_DUMP_LOG_ID;
                    break;
                default:
                    //上記以外(異常)
                    LogdogCyclicData errorLogData = new LogdogCyclicData(LOGDOG_STR_LOG_ID + 1);
                    errorLogData.put(LOGDOG_CLASS_FUNC_LENGTH, createClassFuncNameStr());
                    errorLogData.put(LOGDOG_STR_LENGTH, "Error Illegal Log Kind:" + kind);
                    errorLogData.make();
                    LogdogCyclic.getInstance(LOGDOG_DIAG_SRV_ID).write(errorLogData, LogdogConstants.LOG_LEVEL_INFO);
                    break PROCESSEND; //以降の処理を行わず終了
            }

            int i;  //ループカウンタ
            int outputCount; //出力行数
            int completeCount; //出力済み行数

            //初期化
            completeCount = 0;

            while (strList.size() > completeCount) {
                //出力行数最大チェック
                //残りの行数が最大行数を超える場合は最大行数で丸める
                if ((strList.size() - completeCount) > LOGDOG_MAX_LINE) {
                    outputCount = LOGDOG_MAX_LINE;
                } else {
                    outputCount = strList.size() - completeCount;
                }

                logData = new LogdogCyclicData(logId + (outputCount - 1)); //ログデータインスタンス初期化
                for (i = 0; i < outputCount; i++) {
                    //ログデータ設定
                    logData.put(strList.get(i + completeCount).mLogSize, strList.get(i + completeCount).mLogStr);
                }
                //ログデータ生成
                logData.make();
                //ログデータ出力
                LogdogCyclic.getInstance(LOGDOG_DIAG_SRV_ID).write(logData, LogdogConstants.LOG_LEVEL_INFO);

                //出力済み行数を更新
                completeCount = completeCount + outputCount;
            }
        }
    }

    //ログ出力
    //private static void outputLogStr(String logString) {
    //    Log.d("DiagService", logString);
    //}

    //パッケージ名からクラス名のみを取得
    private static String getSimpleClassName(String str) {
        @SuppressWarnings("UnusedAssignment") int pos = 0; //文字位置

        pos = str.lastIndexOf(".");
        return str.substring(pos == -1 ? 0 : pos + 1);
    }

    /**
     * String型の値が数値であるかをチェック.
     *
     * @param str [in]    文字列
     * @return 結果(true:数値, false:数値以外)
     * @see             "-"
     */
    @SuppressWarnings({"BooleanMethodIsAlwaysInverted", "unused"})
    public static boolean isNumber(String str) {
        try {
            //noinspection ResultOfMethodCallIgnored
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * String型の値が16進数の数値であるかをチェック.
     *
     * @param str [in]    文字列
     * @return 結果(true:数値, false:数値以外)
     * @see             "-"
     */
    public static boolean isNumberForHex(String str) {
        try {
            //noinspection ResultOfMethodCallIgnored
            Integer.parseInt(str, 16);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * String ⇒ ASCII変換.
     *
     * @param baseString [in]    変換元データ
     * @param dataList [out]    変換後のバイトのリスト
     * @return 結果  true:成功 false:失敗
     * @see             "-"
     */
    public static boolean getAsciiByteFromString(String baseString, List<Byte> dataList) {
        byte[] asciiByte;

        //nullチェック
        if (baseString == null) {
            return false;
        }
        if (dataList == null) {
            return false;
        }

        try {
            //String ⇒ ASCII変換
            CharsetEncoder encoder = StandardCharsets.US_ASCII.newEncoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            CharBuffer cb = CharBuffer.wrap(baseString);
            ByteBuffer buf = encoder.encode(cb);
            asciiByte = buf.array();

            for (byte data : asciiByte) {
                dataList.add(data);
            }
        } catch (CharacterCodingException e) {
            //[変換不可]
            return false;
        }

        return true;
    }

    /**
     * byte配列 ⇒ ASCII変換.
     *
     * @param  src [in]    変換元文字列(byte配列)
     * @return ASCII変換後文字列(String)、変換に失敗した場合はnull
     * @note    "引数srcのNULL終端はASCII変換後文字列にも引き継ぐ"
     */
    public static String getAsciiStringFromByte(byte[] src) {
        String dst;
        try {
            //byte配列 ⇒ ASCII文字列変換
            dst = new String(src, StandardCharsets.US_ASCII);
            //ASCII文字列 ⇒ byte配列変換して、元データと差分があれば失敗(null)を返す
            byte[] rebuild = dst.getBytes(StandardCharsets.US_ASCII);
            if (!Arrays.equals(rebuild, src)) {
                dst = null;
            }
        } catch (Exception e) {
            dst = null;
        }
        return dst;
    }

    /**
     * int型のbyte配列変換.
     *
     * @param val [in]    int型データ
     * @return byte配列
     * @see             "-"
     */
    public static byte[] byteFromInt(int val) {
        int size = Integer.SIZE / Byte.SIZE;
        ByteBuffer buf = ByteBuffer.allocate(size);
        return buf.putInt(val).array();
    }

    /**
     * long型のbyte配列変換.
     *
     * @param val [in]    long型データ
     * @return byte配列
     * @see             "-"
     */
    @SuppressWarnings("unused")
    public static byte[] byteFromLong(long val) {
        int size = Long.SIZE / Byte.SIZE;
        ByteBuffer buf = ByteBuffer.allocate(size);
        return buf.putLong(val).array();
    }

    /**
     * float型のbyte配列変換.
     *
     * @param val [in]    float型データ
     * @return byte配列
     * @see             "-"
     */
    public static byte[] byteFromFloat(float val) {
        int size = Float.SIZE / Byte.SIZE;
        ByteBuffer buf = ByteBuffer.allocate(size);
        return buf.putFloat(val).array();
    }

    /**
     * double型のbyte配列変換.
     *
     * @param val [in]    double型データ
     * @return byte配列
     * @see             "-"
     */
    public static byte[] byteFromDouble(double val) {
        int size = Double.SIZE / Byte.SIZE;
        ByteBuffer buf = ByteBuffer.allocate(size);
        return buf.putDouble(val).array();
    }

    /**
     * Utility method to convert byte array to ArrayList of Bytes.
     *
     * @param arr [in]    byte型配列データ
     * @return ArrayList(Byte型)
     * @see             "-"
     */
    @SuppressWarnings("unused")
    public static ArrayList<Byte> primitiveArrayToArrayList(byte[] arr) {
        if (arr == null) {
            return null;
        }

        ArrayList<Byte> arrayList = new ArrayList<>(arr.length);

        for (byte b : arr) {
            arrayList.add(b);
        }
        return arrayList;
    }

    /**
     * Utility method to convert ArrayList of Bytes to byte array.
     *
     * @param bytes [in]    ArrayList(Byte型)
     * @return byte型配列データ
     * @see             "-"
     */
    @SuppressWarnings("unused")
    public static byte[] arrayListToPrimitiveArray(ArrayList<Byte> bytes) {
        if (bytes == null) {
            return null;
        }

        byte[] ret = new byte[bytes.size()];

        for (int i = 0; i < ret.length; i++) {
            ret[i] = bytes.get(i);
        }
        return ret;
    }

    /**
     * Utility method to convert byte array to List of Bytes.
     *
     * @param arr [in]    byte型配列データ
     * @return List(Byte型)
     * @see             "-"
     */
    @SuppressWarnings("unused")
    public static List<Byte> primitiveArrayToList(byte[] arr) {
        if (arr == null) {
            return null;
        }

        List<Byte> arrayList = new ArrayList<>(arr.length);

        for (byte b : arr) {
            arrayList.add(b);
        }
        return arrayList;
    }

    /**
     * Utility method to convert List of Bytes to byte array.
     *
     * @param bytes [in]    List(Byte型)
     * @return byte型配列データ
     * @see             "-"
     */
    public static byte[] listToPrimitiveArray(List<Byte> bytes) {
        if (bytes == null) {
            return null;
        }

        byte[] ret = new byte[bytes.size()];

        for (int i = 0; i < ret.length; i++) {
            ret[i] = bytes.get(i);
        }
        return ret;
    }

    /**
     * Logdog Initialize.
     *
     * @see             "-"
     */
    public static void logdogInitialize() {
        LogdogCyclic.getInstance(LOGDOG_DIAG_SRV_ID).initialize();
    }

    /**
     * Logdog Terminated (Finalize).
     *
     * @see             "-"
     */
    @SuppressWarnings("unused") //将来拡張用
    public static void logdogTerminate() {
        LogdogCyclic.getInstance(LOGDOG_DIAG_SRV_ID).terminate();
    }

    /**
     * ClassName, FuncName output Create.
     *
     * @see             "-"
     */
    private static String createClassFuncNameStr() {
        String rtnStr;
        String className = "["
                + getSimpleClassName(Thread.currentThread().getStackTrace()[4].getClassName())
                + "]";        //クラス名
        String funcName =  "[" + Thread.currentThread().getStackTrace()[4].getMethodName() + "]";        //関数名

        rtnStr = className + funcName;

        return rtnStr;
    }

}
