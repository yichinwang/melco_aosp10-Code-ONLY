/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** ComPdItemクラス.
 *<p></p>
 *    note    ProxiData項目クラス
 */


public class ComPdItem {

    // *****************************************************************************
    // 定数定義
    
    
    private static final String DIAG_PROXI_TBL_PATH = "/vendor/etc/Diag/"; //PROXI_POS_TABLEデータ 読み込み先パス
    //private static final String DIAG_PROXI_TBL_PATH = "/sdcard/"; //PROXI_POS_TABLEデータ 読み込み先パス for testing
    
    private static final String DIAG_PROXI_ATL_CSV_FILE = "PROXI_ATL_TABLE.csv";        // ATL系 PROXI_Table
    private static final String DIAG_PROXI_PNET_CSV_FILE = "PROXI_PNET_TABLE.csv";        // PNET系 PROXI_Table
    
    // CSV Position
    private static final int            DIAG_PROXI_START_BYTE  = 0;
    private static final int            DIAG_PROXI_STOP_BYTE   = 1;
    private static final int            DIAG_PROXI_START_BIT   = 2;
    private static final int            DIAG_PROXI_STOP_BIT    = 3;
    private static final int            DIAG_PROXI_KEY         = 4;
    private static final int            DIAG_PROXI_DATA_TYPE   = 5;
    private static final int            DIAG_PROXI_BYTE_SIZE   = 6;
    private static final int            DIAG_PROXI_BIT_SIZE    = 7;
    private static final int            DIAG_PROXI_NUM         = 8;

	// PROXI Table version
	private static final String DIAG_PROXI_TABLE_VERSION_KEY = "PROXI_TABLE_VERSION";

    // ME_VEHICLE_LINE_CONFIGURATIONのKey
    private static final String DIAG_ME_VLC_KEY = "ME_VEHICLE_LINE_CONFIGURATION";

    // PROXI_VEHICLE_LINE_CONFIGURATIONの位置情報
    private static final int            DIAG_PROXI_VEHICLE_LINE_CONF_POS = (105-1);  // PROXI定義は1始まりだが、構造体は0始まりのため、-1する。

    // *****************************************************************************
    // クラス定義
    //PdItemInfo
    private class PdItemInfo {
        // 定数定義
        //Data Type定義 文字列
        static final String PDITEM_APITYPE_BYTEARRAY = "ByteArray";
        static final String PDITEM_APITYPE_BYTE = "Byte";
        static final String PDITEM_APITYPE_INT =  "Int";

        //設定元データ格納情報
        int mDataByteStart; //Start Byte(1～) ※バッファIndexは-1で指定
        int mDataByteStop;  //Stop Byte(1～) ※バッファIndexは-1で指定
        int mDataBitStart;  //Start Bit(0～)
        int mDataBitStop;   //Stop Bit(0～)
        int mDataByteSize;  //ByteSize
        int mDataBitSize;   //BitSize
        //設定API情報
        String mSetApiKey;  //PROXI KEY
        String mSetApiType; //Data Type(ByteArray/Byte/Int)

        //コンストラクタ
        PdItemInfo(
                int dataByteStart,
                int dataByteStop,
                int dataBitStart,
                int dataBitStop,
                int dataByteSize,
                int dataBitSize,
                String setApiKey,
                String setApiType
        ) {
            clear();

            mDataByteStart = dataByteStart;
            mDataByteStop = dataByteStop;
            mDataBitStart = dataBitStart;
            mDataBitStop = dataBitStop;
            mDataByteSize = dataByteSize;
            mDataBitSize = dataBitSize;
            mSetApiKey = setApiKey;
            mSetApiType = setApiType;
        }

        /**
         * variable clear.
         *
         */
        private void clear() {
            mDataByteStart = 0;
            mDataByteStop = 0;
            mDataBitStart = 0;
            mDataBitStop = 0;
            mDataByteSize = 0;
            mDataBitSize = 0;
            mSetApiKey = "";
            mSetApiType = "";
        }

        //データ設定
        /**
         * variable set.
         *
         * @param info info
         */
        @SuppressWarnings("unused") //将来拡張用
        private void set(PdItemInfo info) {
            clear(); //領域クリア
            mDataByteStart = info.mDataByteStart;
            mDataByteStop = info.mDataByteStop;
            mDataBitStart = info.mDataBitStart;
            mDataBitStop = info.mDataBitStop;
            mDataByteSize = info.mDataByteSize;
            mDataBitSize = info.mDataBitSize;
            mSetApiKey = info.mSetApiKey;
            mSetApiType = info.mSetApiType;
        }


        // -------------------------------------------------------------------------
        /*!
            ByteArray整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteArrayIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            //Byteチェックのみ行う. Bitチェックは不要
            int checkResultOfByteSizeOfByteArray = checkByteSizeOfByteArrayIsInRange();
            int checkResultOfByteStart = checkByteStartIsInRange();
            int checkResultOfByteStop = checkByteStopIsInRange();
            //ByteSize, ByteStart, ByteStop間の整合性確認
            int checkResultOfByteSizeConsistency = checkByteSizeConsistency();

            if ((Error.ERR_FAILED == checkResultOfByteSizeOfByteArray)
                    || (Error.ERR_FAILED == checkResultOfByteStart)
                    || (Error.ERR_FAILED == checkResultOfByteStop)
                    || (Error.ERR_FAILED == checkResultOfByteSizeConsistency)) {
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            Byte整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            //Byteチェック
            int checkResultOfByteSizeOfByte = checkByteSizeOfByteIsInRange();
            int checkResultOfByteStart = checkByteStartIsInRange();
            int checkResultOfByteStop = checkByteStopIsInRange();
            //ByteSize, ByteStart, ByteStop間の整合性確認
            int checkResultOfByteSizeConsistency = checkByteSizeConsistency();

            //Bitチェック
            int checkResultOfBitSize = checkBitSizeIsInRange();
            int checkResultOfBitStart = checkBitStartIsInRange();
            int checkResultOfBitStop = checkBitStopIsInRange();
            //BitSize, BitStart, BitStop間の整合性確認
            int checkResultOfBitSizeConsistency = checkBitSizeConsistency();

            if ((Error.ERR_FAILED == checkResultOfByteSizeOfByte)
                    || (Error.ERR_FAILED == checkResultOfByteStart)
                    || (Error.ERR_FAILED == checkResultOfByteStop)
                    || (Error.ERR_FAILED == checkResultOfByteSizeConsistency)
                    || (Error.ERR_FAILED == checkResultOfBitSize)
                    || (Error.ERR_FAILED == checkResultOfBitStart)
                    || (Error.ERR_FAILED == checkResultOfBitStop)
                    || (Error.ERR_FAILED == checkResultOfBitSizeConsistency)) {
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            Int整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkIntIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            //Byteチェック
            int checkResultOfByteSizeOfInt = checkByteSizeOfIntIsInRange();
            int checkResultOfByteStart = checkByteStartIsInRange();
            int checkResultOfByteStop = checkByteStopIsInRange();
            //ByteSize, ByteStart, ByteStop間の整合性確認
            int checkResultOfByteSizeConsistency = checkByteSizeConsistency();

            //Bitチェック
            int checkResultOfBitSize = checkBitSizeIsInRange();
            int checkResultOfBitStart = checkBitStartIsInRange();
            int checkResultOfBitStop = checkBitStopIsInRange();
            //BitSize, BitStart, BitStop間の整合性確認
            int checkResultOfBitSizeConsistency = checkBitSizeConsistency();

            if ((Error.ERR_FAILED == checkResultOfByteSizeOfInt)
                    || (Error.ERR_FAILED == checkResultOfByteStart)
                    || (Error.ERR_FAILED == checkResultOfByteStop)
                    || (Error.ERR_FAILED == checkResultOfByteSizeConsistency)
                    || (Error.ERR_FAILED == checkResultOfBitSize)
                    || (Error.ERR_FAILED == checkResultOfBitStart)
                    || (Error.ERR_FAILED == checkResultOfBitStop)
                    || (Error.ERR_FAILED == checkResultOfBitSizeConsistency)) {
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            ByteSizeOfByteArray整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteSizeOfByteArrayIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataByteSize < 1) || (ComDefine.COM_DIAG_PROXIDATA_SIZE < mDataByteSize)) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataByteSizeIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            ByteSizeOfByte整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteSizeOfByteIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if (1 != mDataByteSize) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataByteSizeIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            ByteSizeOfInt整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteSizeOfIntIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataByteSize < 1) || (4 < mDataByteSize)) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataByteSizeIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            ByteStart整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteStartIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataByteStart < 1) || (ComDefine.COM_DIAG_PROXIDATA_SIZE < mDataByteStart)) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataByteStartIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            ByteStop整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteStopIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataByteStop < 1) || (ComDefine.COM_DIAG_PROXIDATA_SIZE < mDataByteStop)) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataByteStopIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            ByteSize, ByteStart, ByteStop間の整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkByteSizeConsistency() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataByteStop - mDataByteStart + 1) != mDataByteSize) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataByteSizeIsInconsistent");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            BitSize整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkBitSizeIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataBitSize < 1) || (mDataByteSize * 8 < mDataBitSize)) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataBitSizeIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            BitStart整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkBitStartIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataBitStart < 0) || ((mDataByteSize * 8 - 1) < mDataBitStart)) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataBitStartIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            BitStop整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkBitStopIsInRange() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataBitStop < 0) || ((mDataByteSize * 8 - 1) < mDataBitStop)) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataBitStopIsOutOfRange");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            BitSize, BitStart, BitStop間の整合性確認
            @param     -
            @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private int checkBitSizeConsistency() {

            //戻り値
            int retCode = Error.ERR_SUCCESS;

            if ((mDataBitStop - mDataBitStart + 1) != mDataBitSize) {
                //エラーログ出力
                ComUtil.outputDebug("Error mDataBitSizeIsInconsistent");
                retCode = Error.ERR_FAILED;
            }

            return retCode;
        }


        // -------------------------------------------------------------------------
        /*!
            ProxiData項目情報出力
            @param     -
            @return            -
            @see             "-"
            @history        Date            Name            Note
                            2019/xx/xx      Y.Ota
        */
        private void outputPdItemInfo() {

            String outputStr = "";

            outputStr += "[mDataByteStart = " + mDataByteStart + "]\n";
            outputStr += "[mDataByteStop = " + mDataByteStop + "]\n";
            outputStr += "[mDataBitStart = " + mDataBitStart + "]\n";
            outputStr += "[mDataBitStop = " + mDataBitStop + "]\n";
            outputStr += "[mDataByteSize = " + mDataByteSize + "]\n";
            outputStr += "[mDataBitSize = " + mDataBitSize + "]\n";
            outputStr += "[mSetApiType = \"" + mSetApiType + "\"]\n";
            outputStr += "[mSetApiKey = \"" + mSetApiKey + "\"]";

            ComUtil.outputDebug(outputStr);
        }


        /*!
            設定データ作成(データ種別 = ByteArray)
            @param          byte[] baseData
            @return         byte[]
            @note
            @history        Date            Name            Note
                            2019/xx/xx      T.Seto
        */
        private byte[] getByteArray(byte[] baseData) {
            byte[] valueByteArray;

            //ProxiData項目情報から設定データ数分領域確保
            valueByteArray = new byte[(mDataByteStop - mDataByteStart + 1)];

            //設定元データから設定データ抜き出し
            System.arraycopy(baseData, (mDataByteStart - 1), valueByteArray, 0, valueByteArray.length);

            return valueByteArray;
        }

        /*!
            設定データ作成(データ種別 = Byte)
            @param          byte[] baseData
            @return         byte
            @note
            @history        Date            Name            Note
                            2019/xx/xx      T.Seto
        */
        private byte getByte(byte[] baseData) {
            short valueByte;
            short valueByteMask = 0x00FF;

            //設定元データから設定データ抜き出し
            valueByte = baseData[mDataByteStart - 1];
            //StopBit以降を0bit設定するためのMask値を作成
            valueByteMask = (short)(valueByteMask >>> (7 - mDataBitStop));
            //StopBit以降を0bit設定
            valueByte &= valueByteMask;
            //StartBit分右シフト
            valueByte = (short)(valueByte >>> mDataBitStart);

            return (byte)valueByte;
        }

        /*!
            設定データ作成(データ種別 = Int)
            @param          byte[] baseData
            @return         int
            @note
            @history        Date            Name            Note
                            2019/xx/xx      T.Seto
        */
        private int getInt(byte[] baseData) {
            Long valueInt = 0L;
            Long valueIntMask = 0xFFFFFFFFL;

            //ワークデータ(int)に設定元データ展開
            for (byte index = 0;
                  (index < 4) && ((mDataByteStart + index) <= this.mDataByteStop);
                  index++) {
                //8bit 左シフトする
                valueInt = (valueInt << 8);
                //ワークデータ(int)に設定元データ展開
                valueInt |= ((0x000000FFL) & baseData[mDataByteStart - 1 + index]);
            }
            //StopBit以降を0bit設定するためのMask値を作成
            valueIntMask = valueIntMask >>> (31 - mDataBitStop);
            //StopBit以降を0bit設定
            valueInt &= valueIntMask;
            //StartBit分右シフト
            valueInt = valueInt >>> mDataBitStart;

            return valueInt.intValue();
        }

        //デバッグ出力
        /**
         * variable output debug.
         *
         */
        @SuppressWarnings("unused") //将来拡張用
        public void outputDebug() {
            @SuppressWarnings("UnusedAssignment") String outputStr = "";

            outputStr += "[PdItemInfo]" + "\n";
            outputStr += " ByteStart:" + mDataByteStart + "\n";
            outputStr += " ByteStop:" + mDataByteStop + "\n";
            outputStr += " BitStart:" + mDataBitStart + "\n";
            outputStr += " BitStop:" + mDataBitStop + "\n";
            ComUtil.outputDebug(outputStr);//一度50文字まで出力すると改行されるため分割
            outputStr = " ByteSize:" + mDataByteSize + "\n";
            outputStr += " BitSize:" + mDataBitSize + "\n";
            outputStr += " Key:" + mSetApiKey + "\n";
            outputStr += " Type:" + mSetApiType + "\n";

            ComUtil.outputDebug(outputStr);
        }

        //デバッグ出力(タイトルなし)
        /**
         * variable output debug(no title).
         *
         */
        @SuppressWarnings("unused") //将来拡張用
        public void outputDebug_noTitle() {
            @SuppressWarnings("UnusedAssignment") String outputStr = "";

            outputStr +=        mDataByteStart;
            outputStr += ":" + mDataByteStop;
            outputStr += ":" + mDataBitStart;
            outputStr += ":" + mDataBitStop;
            outputStr += ":" + mDataByteSize;
            outputStr += ":" + mDataBitSize;
            outputStr += ":" + mSetApiKey;
            outputStr += ":" + mSetApiType;

            ComUtil.outputDebug(outputStr);
        }
    }

    // *****************************************************************************
    // メンバ変数
    private  static final List<PdItemInfo> M_PDITEMINFOLIST = new ArrayList<>(); //ProxiData項目情報リスト
    private  static final List<PdItemInfo> M_PDITEMINFOLIST_PNET = new ArrayList<>(); // PNet用ProxiData項目情報リスト
    private byte[] mPnetProxi = new byte[ComDefine.COM_PNET_PROXI_SIZE];         // PNet用PROXIデータ
    private boolean mPnetProxiWriteFlg = false;                                  // PROXIデータをVehicleConfigに書込む(false: 書込まない, true：書込む)
    private List<String> csvFileList = new ArrayList<String>();
    
	private boolean mMeVehicleLineWriteFlg = false;                              // ME_VEHICLE_LINE_CONFIGURATIONをVehicleConfigに書込む(false: 書込まない, true：書込む)
    private int mMeVehicleLine = 0xFF;                                           // ME_VEHICLE_LINE_CONFIGURATIONに設定する値を保持する。
    

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComPdItem M_THISINSTANCE = new ComPdItem();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    private ComPdItem() {
        //ProxiData項目情報リストを生成しない
        //createPdItemInfoList();
        //createPdItemInfoListPnet();
    }
    
    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    public static ComPdItem getInstance() {
        return M_THISINSTANCE;
    }


    // -------------------------------------------------------------------------
    /*!
        ProxiData項目情報リスト生成
        @param            -
        @return           -
        @see             "-"
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    private void createPdItemInfoList() {
        // 2020.10.15 K.Matsuo
        // CSVファイル化に伴いハードコードテーブルを削除する。
        return;

    }
    
    // -------------------------------------------------------------------------
    /*!
        ProxiData項目情報リスト生成(PNet用)
        @param            -
        @return           -
        @see             "-"
        @history        Date            Name            Note
                        2020/09/16      K.Matsuo
    */
    private void createPdItemInfoListPnet() {
        // 2020.10.15 K.Matsuo
        // CSVファイル化に伴いハードコードテーブルを削除する。
        return;
    }


    // -------------------------------------------------------------------------
    /*!
        ProxiData項目情報リスト整合性確認
        @param            -
        @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
        @see             "-"
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    private int checkPdItemInfoList() {
        //戻り値
        int retCode = Error.ERR_SUCCESS;

        //ProxiData項目情報の個別確認結果
        int result;

        //ProxiData項目情報の個別確認処理
        //不整合データ発見時break
        for (int i = 0; i < M_PDITEMINFOLIST.size(); i++) {
            //ProxiData個別設定を取得
            PdItemInfo item = M_PDITEMINFOLIST.get(i);

            switch (item.mSetApiType) {
                case PdItemInfo.PDITEM_APITYPE_BYTEARRAY:
                    result = item.checkByteArrayIsInRange();
                    break;
                case PdItemInfo.PDITEM_APITYPE_BYTE:
                    result = item.checkByteIsInRange();
                    break;
                case PdItemInfo.PDITEM_APITYPE_INT:
                    result = item.checkIntIsInRange();
                    break;
                default:
                    //仕様にないデータタイプだった場合はエラー
                    // (ProxiData項目情報リストにはないので、発生しない)
                    ComUtil.outputDebug("irregular Data Type");
                    result = Error.ERR_FAILED;
                    break;
            }

            //確認結果更新
            if (Error.ERR_FAILED == result) {
                //ProxiData項目情報出力
                item.outputPdItemInfo();
                //インデックスを出力
                ComUtil.outputDebug("[i = " + i + "]");

                retCode = Error.ERR_FAILED;
                break;
            }
        }

        return retCode;
    }

    // -------------------------------------------------------------------------
    /*!
        ProxiData項目情報リスト整合性確認(PNet用)
        @param            -
        @return    整合性確認結果  ERR_SUCCESS：整合性あり ERR_FAILED:整合性なし
        @see             "-"
        @history        Date            Name            Note
                        2020/09/16      K.Matsuo
    */
    private int checkPdItemInfoListPnet() {
        //戻り値
        int retCode = Error.ERR_SUCCESS;

        //ProxiData項目情報の個別確認結果
        int result;

        //ProxiData項目情報の個別確認処理
        //不整合データ発見時break
        for (int i = 0; i < M_PDITEMINFOLIST_PNET.size(); i++) {
            //ProxiData個別設定を取得
            PdItemInfo item = M_PDITEMINFOLIST_PNET.get(i);

            switch (item.mSetApiType) {
                case PdItemInfo.PDITEM_APITYPE_BYTEARRAY:
                    result = item.checkByteArrayIsInRange();
                    break;
                case PdItemInfo.PDITEM_APITYPE_BYTE:
                    result = item.checkByteIsInRange();
                    break;
                case PdItemInfo.PDITEM_APITYPE_INT:
                    result = item.checkIntIsInRange();
                    break;
                default:
                    //仕様にないデータタイプだった場合はエラー
                    // (ProxiData項目情報リストにはないので、発生しない)
                    ComUtil.outputDebug("irregular Data Type");
                    result = Error.ERR_FAILED;
                    break;
            }

            //確認結果更新
            if (Error.ERR_FAILED == result) {
                //ProxiData項目情報出力
                item.outputPdItemInfo();
                //インデックスを出力
                ComUtil.outputDebug("[i = " + i + "]");

                retCode = Error.ERR_FAILED;
                break;
            }
        }

        return retCode;
    }

    // -------------------------------------------------------------------------
    /*!
        ProxiData全項目設定.
        @param          "-"
        @return         int
        @see            "-"
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    /** 設定元データ"baseData.length"は必ず確保されるため、設定元データ長チェックの警告がでるのを抑止する. */
    @SuppressWarnings("ConstantConditions")
    public int setPdItemAll() {

        int retCode;

        //設定元データ領域確保
        byte[] baseData = new byte[ComDefine.COM_DIAG_PROXIDATA_SIZE];
        //SW統合試験用テストコード
        //設定元データサイズ:254Byte
        //byte[] baseData = new byte[ComDefine.COM_DIAG_PROXIDATA_SIZE - 1];
        //設定元データサイズ:256Byte
        //byte[] baseData = new byte[ComDefine.COM_DIAG_PROXIDATA_SIZE + 1];
        Arrays.fill(baseData,(byte)0x00);

        //設定元データ取得
        retCode = VehicleConfigManager.getInstance().getByteArray("PROXI_ALL_DATA", baseData);

        //SW統合試験用テストコード
        //ComUtil.outputDebug("retCode of getByteArray() = " + retCode);
        //試験用設定元データ・ProxiData項目情報リスト作成
        //test_PdData(baseData);

        //設定元データ取得判定
        if (Error.ERR_FAILED == retCode) {
            //設定元データ取得失敗
            ComUtil.outputDebug("setPdItemAll getByteArray failed");
            return Error.ERR_FAILED;//以降の処理実施せず終了
        }
        //設定元データ長チェック
        if (ComDefine.COM_DIAG_PROXIDATA_SIZE != baseData.length) {
            //設定元データ長チェック NG終了処理
            ComUtil.outputDebug("ERR:PROXIDATA_SIZE size=" + baseData.length);
            return Error.ERR_FAILED; //以降の処理実施せず終了
        }
        
        //ComUtil.outputDebug("--> PROXI_ALL_DATA");
        //ComUtil.outputDebugHexDump(baseData, baseData.length);
    
        int intVlc = baseData[DIAG_PROXI_VEHICLE_LINE_CONF_POS] & 0xFF;
        mMeVehicleLine = 0xFF;
        
        if(intVlc == 0x82){
            // PROXI_VEHICLE_LINE_CONFIGURATIONへの設定値が"HDCC"の場合、
            // HDCCをME_VEHICLELINE_CONFIGURATIONに設定する。
            mMeVehicleLine = baseData[DIAG_PROXI_VEHICLE_LINE_CONF_POS];
            
            // RAM上のPROXIデータを"DT"(0x7C)に変更し、PROXI個別設定時に
            // PROXI_VEHICLE_LINE_CONFIGURATION="DT"として設定する。
            baseData[DIAG_PROXI_VEHICLE_LINE_CONF_POS] = 0x7C;
        }

        //ComUtil.outputDebug("--> PROXI_ALL_DATA2" );
        //ComUtil.outputDebugHexDump(baseData, baseData.length);
   
        // ME_VEHICLE_LINE_CONFIGURATIONを必要に応じて更新
        vcByteUpdate(DIAG_ME_VLC_KEY, (byte)mMeVehicleLine);

        // CSV file Path作成
        String csvFileName = DIAG_PROXI_TBL_PATH + DIAG_PROXI_ATL_CSV_FILE;

        // CSVファイルによるPROXIデータ書き込み
        retCode = setPdItemAllByCsv(baseData, csvFileName);
        
        return retCode;
    }

    // -------------------------------------------------------------------------
    /*!
    ProxiData全項目設定(PNet用).
        @param          "-"
        @return         int
        @see            "-"
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    /** 設定元データ"baseData.length"は必ず確保されるため、設定元データ長チェックの警告がでるのを抑止する. */
    @SuppressWarnings("ConstantConditions")
    public int setPdItemAllforPnet() {

        int retCode;
        int retCodeUpdate;
        
        if(mMeVehicleLineWriteFlg){
            //ME_VEHICLE_LINE_CONFIGURATIONの値が、現在のものと異なる場合は書込む
            //1回もPROXIデータがV-CPUから通知がされない場合、無条件で初期値(0xFF)を書込むことを回避するため、WriteFlgを設ける。
            vcByteUpdate(DIAG_ME_VLC_KEY, (byte)mMeVehicleLine);
            mMeVehicleLineWriteFlg = false;
        }
        
        if(mPnetProxiWriteFlg == false){
            // 書込みフラグが立っていないから書込みを行わない。
            ComUtil.outputDebug("PNet PROXI is not updated.");
            return Error.ERR_FAILED;
        }

        //現在データ取得
        byte[] currentData = new byte[ComDefine.COM_PNET_PROXI_SIZE];

        retCode = VehicleConfigManager.getInstance().getByteArray("PNET_PROXI_ALL_DATA", currentData);

        //現在データ取得判定
        if (Error.ERR_FAILED == retCode) {
            //設定元データ取得失敗
            ComUtil.outputDebug("Get currentData(PNET) failed");
            //見つからない場合もエラーとなるので、このまま継続
        }
        

        // 現在データと新データの比較
        if(Arrays.equals(currentData, mPnetProxi)) {
            // データが同一なのでPROXI TableのVersionCheckを行う。
            ComUtil.outputDebug("currentData and newData are the same.");
            if(isProxiVersionCheck()){
                // PROXI Table Versionも同一のため、PROXI更新不要
                ComUtil.outputDebug("PROXI Table version is the same.");
                mPnetProxiWriteFlg = false;
                return Error.ERR_FAILED;
            }
        }

        //設定元データ領域確保
        byte[] baseData = new byte[ComDefine.COM_PNET_PROXI_SIZE];
        Arrays.fill(baseData,(byte)0x00);
        
        //ProxiData項目情報リストチェック結果
        int resultListCheck;
        //ProxiData項目情報リストチェック
        resultListCheck = checkPdItemInfoListPnet();
        if (Error.ERR_FAILED == resultListCheck) {
           ComUtil.outputDebug("PNet PROXI item table error.");
           return Error.ERR_FAILED;//以降の処理実施せず終了
        }

        //保存しているPROXIデータをローカル変数にコピーする。
        System.arraycopy(mPnetProxi, 0,  // コピー元
                         baseData,   0,  // コピー先
                         ComDefine.COM_PNET_PROXI_SIZE);    // サイズ
        
        // CSV file Path作成
        String csvFileName = DIAG_PROXI_TBL_PATH + DIAG_PROXI_PNET_CSV_FILE;

        // CSVファイルによるPROXIデータ書き込み
        retCodeUpdate = setPdItemAllByCsv(baseData, csvFileName);
        
        // WriteフラグをOFFにする。
        mPnetProxiWriteFlg = false;
        
        if (VehicleConfigManager.ERR_FAILED == retCodeUpdate){
            // 書き込み失敗しているので、今回のデータをPNET_PROXI_ALL_DATAに残さない
            ComUtil.outputDebug("PNet PROXI could not be updated.");
            return Error.ERR_FAILED;//以降の処理実施せず終了
        } 

        // 書き込んだデータのDump : Log出力でPNET_PROXI_ALL_DATAを見ればよいのでDIAG_SRV.LOGには出力しない
        //ComUtil.outputDebugHexDump(baseData, baseData.length);
        
        // VCに最新情報として書き込む → SubPartition1の更新が成功するまでPNET_PROXI_ALL_DATAの更新は保留にする。
        
        return retCodeUpdate;
    }


    // -------------------------------------------------------------------------
    /*!
        PNET_PROXI_ALL_DATAの更新
        @param          -
        @return         int
        @see            "-"
        @history        Date            Name            Note
                        2021/01/12      K.Matsuo
    */
    @SuppressWarnings("ConstantConditions")
    public int updatePnetProxiAllData(){

        int retCode;
        // 記憶しているPROXIデータをVCへ書込む
        retCode = VehicleConfigManager.getInstance().setByteArray("PNET_PROXI_ALL_DATA", mPnetProxi);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("set PNET_PROXI_ALL_DATA failed." );
        } else {
            ComUtil.outputDebug("PNET_PROXI_ALL_DATA has been updated.");
        }
    
        return retCode;
    
    }


    // -------------------------------------------------------------------------
    /*!
        PROXIデータをCSVファイルに従ってVechicleConfigに書き込む.
        @param          byte[]
        @return         int
        @see            "-"
        @history        Date            Name            Note
                        2020/10/05      K.Matsuo
    */
    @SuppressWarnings("ConstantConditions")
    public int setPdItemAllByCsv(byte[] baseData, String csvFile){
        
        String csvTableVersion = "none"; // 未設定の初期値として"none"とする。
        boolean errProxiUpdate = false;  // true : エラーあり、 false : エラーなし

        ////// CSVからPROXI情報を取得し、VehicleConfigへ設定する。//////////
        File file = new File(csvFile);
        boolean fileRet = file.exists();
        if (!fileRet) {
            //      ・[ファイル無しの場合]
            //        ・以降の処理を実施せず終了する
            ComUtil.outputDebug(csvFile + " is none");
            //noinspection ConstantConditions
            return Error.ERR_FAILED; //以降の処理実施せず終了
        }

        FileReader fileReader;
        BufferedReader bufferReader = null;
        int result;
        PdItemInfo item = new PdItemInfo(0,0,0,0,0,0,"","");;
        int valueInt;
        byte[] valueByteArray;
        byte valueByte;

        boolean errCsvValflg = false; //CSVデータの数値変換でのException時のエラーログ削減用
        try {
            fileReader = new FileReader(file);
            bufferReader = new BufferedReader(fileReader);

            int procCnt = 0;
            String line;
            while ((line = bufferReader.readLine()) != null) {
                procCnt = procCnt + 1;
                String[] csvdataStr = line.split(",", 0);
                if (csvdataStr.length < DIAG_PROXI_NUM) {
                    //レコード内のデータ数が不足(フォーマット不正)している場合は読み飛ばす
                    ComUtil.outputDebug("Recode format error Line = " + procCnt );
                    continue;
                }
                
                /////読込データをClassDataに設定
                // 数値データ
                try {
                    item.mDataByteStart = Integer.parseInt(csvdataStr[DIAG_PROXI_START_BYTE]);
                    item.mDataByteStop  = Integer.parseInt(csvdataStr[DIAG_PROXI_STOP_BYTE ]);
                    item.mDataBitStart  = Integer.parseInt(csvdataStr[DIAG_PROXI_START_BIT ]);
                    item.mDataBitStop   = Integer.parseInt(csvdataStr[DIAG_PROXI_STOP_BIT  ]);
                    item.mDataByteSize  = Integer.parseInt(csvdataStr[DIAG_PROXI_BYTE_SIZE ]);
                    item.mDataBitSize   = Integer.parseInt(csvdataStr[DIAG_PROXI_BIT_SIZE  ]);
                } catch (NumberFormatException e) {
                    // 数値変換エラー
                    ComUtil.outputDebug("parseInt error key = " + csvdataStr[DIAG_PROXI_KEY] );
                    continue;
                }
                
                // 文字列データをClassDataに設定
                item.mSetApiKey     = csvdataStr[DIAG_PROXI_KEY];
                item.mSetApiType    = csvdataStr[DIAG_PROXI_DATA_TYPE];
                
                // 新たな行を読むので結果変数初期化
                result = Error.ERR_SUCCESS;
                
                // 読込データのCheck
                switch( item.mSetApiType ) {
                    case PdItemInfo.PDITEM_APITYPE_BYTEARRAY:
                        result = item.checkByteArrayIsInRange();
                        break;
                    case PdItemInfo.PDITEM_APITYPE_BYTE:
                        result = item.checkByteIsInRange();
                        break;
                    case PdItemInfo.PDITEM_APITYPE_INT:
                        result = item.checkIntIsInRange();
                        break;
                    default:
                        if(item.mSetApiKey.equals(DIAG_PROXI_TABLE_VERSION_KEY)){
                            // Versionが見つかったのでローカル変数に覚えて読み飛ばす
                            csvTableVersion = item.mSetApiType;
                            continue;
                        }
                        //仕様にないデータタイプだった場合はエラー
                        // (ProxiData項目情報リストにはないので、発生しない)
                        ComUtil.outputDebug("Read Data error key = " + item.mSetApiKey );
                        continue;
                }
                
                if (Error.ERR_SUCCESS != result) {
                    // Readデータの範囲外エラー
                    ComUtil.outputDebug("Read Data Range error key = " + item.mSetApiKey );
                    errProxiUpdate = true;
                    continue;
                }
                
                switch (item.mSetApiType) {
                    case PdItemInfo.PDITEM_APITYPE_BYTEARRAY:
                        //設定元データから設定データ作成
                        valueByteArray = item.getByteArray(baseData);
                        //ByteArray型 個別設定処理
                        result = VehicleConfigManager.getInstance().setByteArray(item.mSetApiKey, valueByteArray);
                        break;
                    case PdItemInfo.PDITEM_APITYPE_BYTE:
                        //設定元データから設定データ作成
                        valueByte = item.getByte(baseData);
                        //Byte型 個別設定処理
                        result = VehicleConfigManager.getInstance().setByte(item.mSetApiKey, valueByte);
                        break;
                    case PdItemInfo.PDITEM_APITYPE_INT:
                        //設定元データから設定データ作成
                        valueInt = item.getInt(baseData);
                        //Int型 個別設定処理
                        result = VehicleConfigManager.getInstance().setInt(item.mSetApiKey, valueInt);
                        break;
                    default:
                        //仕様にないデータタイプだった場合はエラー(ProxiData項目情報リストにはないため発生しない)
                        result = Error.ERR_FAILED;
                        break;
                }

                //個別設定結果エラー出力
                if (Error.ERR_SUCCESS != result) {
                    ComUtil.outputDebug("set" + item.mSetApiType + " ret=" + result + " key =" + item.mSetApiKey);
                    errProxiUpdate = true;
                    //個別設定の処理は継続
                }
            }

        //      ・[ファイル操作などシステムエラー]
        //        ・以降の処理を実施せず終了する
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            ComUtil.outputDebug("FileNotFoundException");
            return Error.ERR_FAILED;
        } catch (IOException e) {
            e.printStackTrace();
            ComUtil.outputDebug("IOException");
            return Error.ERR_FAILED;
        } finally {
            if (bufferReader != null) {
                try {
                    bufferReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("IOException(bufferReader.close())");
                    return Error.ERR_FAILED;
                }
            }
        }
        
        if((!errProxiUpdate) && (!csvTableVersion.equals("none"))) {
            // PROXI更新でエラーが発生していない かつ Version文字が設定されている場合VechileConfigに設定する。
            result = VehicleConfigManager.getInstance().setString(DIAG_PROXI_TABLE_VERSION_KEY, csvTableVersion);
        }
        
        if(errProxiUpdate){
            // PROXI更新でエラーが発生している場合
            return Error.ERR_FAILED;
        }
        
        return Error.ERR_SUCCESS;
    }

    // -------------------------------------------------------------------------
    /*!
        PNetPROXIデータ保存対応.
        @param          byte[]
        @return         int
        @see            "-"
        @history        Date            Name            Note
                        2020/09/15      K.Matsuo
    */
    @SuppressWarnings("ConstantConditions")
    public int setPnetProxiData(byte[] proxidata) {
        int dataSize = ComDefine.COM_PNET_PROXI_SIZE + 1;
        int ret = Error.ERR_SUCCESS;
        

        if(proxidata.length != dataSize){
            // 渡されたデータサイズが不正
            ComUtil.outputDebug("data size is not correct. length = " + proxidata.length);
            ret = Error.ERR_FAILED;
            return ret;
        }
        
        int i = 0; // データ内チェック
        for(i=1; i < dataSize; i++){
            // 1byte目はデータ長なので飛ばして、proxidata[1]からチェックを始める
            if(proxidata[i] != 0x00){
                // 0x00以外のデータが見つかったのでループを抜ける。
                break;
            }
        }
        
        if(i == dataSize){
            // 全てのデータが0x00だったため、何もしない。
            ComUtil.outputDebug("All 0x00.");
            ret = Error.ERR_FAILED;
            return ret; // 以降の処理を行わない。
        }

        // All 0x00以外のデータが来たので、メンバ変数に記憶する。
        System.arraycopy(proxidata,  1,  // コピー元
                         mPnetProxi, 0,  // コピー先
                         ComDefine.COM_PNET_PROXI_SIZE);    // サイズ
        
        // WriteフラグをONにする。
        mPnetProxiWriteFlg = true;
    
        // V-CPUからのPROXI情報のVehicleLineがDD/DP/DFの何れかの場合、D2に丸め込む
        byte vehicleLine = mPnetProxi[1];
        mMeVehicleLine = 0xFF;
        if( vehicleLine == 0x20 || // DD
            vehicleLine == 0x21 || // DP
            vehicleLine == 0x30 ){ // DF
            // ME_VEHICLE_LINE_CONFIGURATIONに書込む値を保持する。
            mMeVehicleLine = vehicleLine;
            // vehicleLineをD2に丸め込む
            mPnetProxi[1] = 0x1F;  // D2
            
            ComUtil.outputDebug("Change VehicleLine from " + vehicleLine + " to 0x1F");
        }
        
        ComUtil.outputDebug("PNet Proxi data could be set.");
        
        // 現在のPROXIデータと受信したPROXIデータが同一かを確認する。
        int retCode;
        byte[] currentData = new byte[ComDefine.COM_PNET_PROXI_SIZE];

        retCode = VehicleConfigManager.getInstance().getByteArray("PNET_PROXI_ALL_DATA", currentData);

        //現在データ取得判定
        if (Error.ERR_FAILED == retCode) {
            //設定元データ取得失敗
            ComUtil.outputDebug("Get currentData(PNET) failed");
            //見つからない場合もエラーとなるので、このまま継続
        }
        

        // 現在データと新データの比較
        if(!Arrays.equals(currentData, mPnetProxi)) {
            // データが異なるため、V-CPUへPROXI update notification(D28Fh)を送信する。
            ComUtil.outputDebug("currentData and newData are the different.");
            // 緊急対応ではPROXI update notificationのCPU間通信のCmd/SubCmdの値で返すことで、DiagSystemで通知をV-CPUへ送信する造りとする。
            ret = 0xD28F;
        }
        
        //ME_VEHICLE_LINE_CONFIGURATIONの差異チェック
        boolean retCompare = vcByteCompare(DIAG_ME_VLC_KEY, (byte)mMeVehicleLine);
        if(!retCompare){
            // 現在のME_VEHICLE_LINE_CONFIGURATIONと今回判定されたものが異なるので、V-CPUへPROXI update notification(D28Fh)を送信する。
            ComUtil.outputDebug("ME_VEHICLE_LINE_CONFIGURATION is the different.");
            mMeVehicleLineWriteFlg = true;
            // 緊急対応ではPROXI update notificationのCPU間通信のCmd/SubCmdの値で返すことで、DiagSystemで通知をV-CPUへ送信する造りとする。
            ret = 0xD28F;
        }
        
        //PROXI Table VersionをCheckする。
        if(!isProxiVersionCheck()){
            // PROXI Table Versionが現在のHUと異なる。
            ComUtil.outputDebug("PROXI_TABLE_VERSION is the different.");
            // 緊急対応ではPROXI update notificationのCPU間通信のCmd/SubCmdの値で返すことで、DiagSystemで通知をV-CPUへ送信する造りとする。
            ret = 0xD28F;
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI Table VersionCheck
        @param          -
        @return         boolean (true:Versionが同じ、false:Versionが異なる)
        @see            "-"
        @history        Date            Name            Note
                        2021/02/24      K.Matsuo
    */
    @SuppressWarnings("ConstantConditions")
    public boolean isProxiVersionCheck(){
    
        String csvFile = "";
        String csvProxiVersion = "";
        boolean compResult = false;
        
        // CSVファイル名の生成
        if(ComResidentDataInfo.getInstance().getVcpuCanArchi() != 0x00){
            // Atl系のPROXIテーブルを使用する。
            csvFile = DIAG_PROXI_TBL_PATH + DIAG_PROXI_ATL_CSV_FILE;
        } else {
            // Pnet系のPROXIテーブルを使用する。
            csvFile = DIAG_PROXI_TBL_PATH + DIAG_PROXI_PNET_CSV_FILE;
        }
            
        ////// CSVからPROXI情報を取得し、VehicleConfigへ設定する。//////////
        File file = new File(csvFile);
        boolean fileRet = file.exists();
        if (!fileRet) {
            //      ・[ファイル無しの場合]
            //        ・以降の処理を実施せず終了する
            ComUtil.outputDebug(csvFile + " is none");
            //noinspection ConstantConditions
            return compResult; //以降の処理実施せず終了
        }

        FileReader fileReader;
        BufferedReader bufferReader = null;

        try {
            fileReader = new FileReader(file);
            bufferReader = new BufferedReader(fileReader);

            int procCnt = 0;
            String line;
            while ((line = bufferReader.readLine()) != null) {
                String[] csvdataStr = line.split(",", 0);
                if (csvdataStr.length < DIAG_PROXI_NUM) {
                    //レコード内のデータ数が不足(フォーマット不正)している場合は読み飛ばす
                    ComUtil.outputDebug("Recode format error Line = " + procCnt );
                    continue;
                }
                
                if(csvdataStr[DIAG_PROXI_KEY].equals(DIAG_PROXI_TABLE_VERSION_KEY)){
                    // Versionが見つかった。
                    csvProxiVersion = csvdataStr[DIAG_PROXI_DATA_TYPE];
                    // 以降のCSV処理は不要のためBreakする。
                    break;
                }
                
            }

        //      ・[ファイル操作などシステムエラー]
        //        ・以降の処理を実施せず終了する
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            ComUtil.outputDebug("FileNotFoundException");
            return compResult;
        } catch (IOException e) {
            e.printStackTrace();
            ComUtil.outputDebug("IOException");
            return compResult;
        } finally {
            if (bufferReader != null) {
                try {
                    bufferReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("IOException(bufferReader.close())");
                    return compResult;
                }
            }
        }
        
        
        // VechielConfigから現在のPROXI Versionを取得する。
        int retCode;
        String huProxiVersion = "";
        VCString stringData = new VCString();   // VehicleModel取得情報

        retCode = VehicleConfigManager.getInstance().getString(DIAG_PROXI_TABLE_VERSION_KEY, stringData);
        if (VehicleConfigManager.ERR_FAILED == retCode) {  //・[戻り値=ERR_FAILED]
            ComUtil.outputDebug(DIAG_PROXI_TABLE_VERSION_KEY + " get failed");
            return compResult;
        }
        
        huProxiVersion = stringData.value;
        ComUtil.outputDebug("PROXI_VERSION: CSV[" + csvProxiVersion + "], HU[" + huProxiVersion + "]" );

        if(huProxiVersion.equals(csvProxiVersion)){
            // Versionが一緒だった
            compResult = true;
        }

        return compResult;
    }

    // -------------------------------------------------------------------------
    /*!
        Atl用PROXI_ALL_DATA差異チェック
        @param          -
        @return         boolean (true:差異なし, false:差異あり )
        @see            "-"
        @history        Date            Name            Note
                        2023/05/25      K.Matsuo
    */
    @SuppressWarnings("ConstantConditions")
    public boolean isAtlProxiAllDataDiffCheck(){
        int retCode;
        boolean ret = false;

        //////// Read PROXI_ALL_DATA
        byte[] allData = new byte[ComDefine.COM_DIAG_PROXIDATA_SIZE];
        Arrays.fill(allData,(byte)0x00);

        //データ取得
        retCode = VehicleConfigManager.getInstance().getByteArray("PROXI_ALL_DATA", allData);

        //データ取得判定
        if (Error.ERR_FAILED == retCode) {
            //データ取得失敗
            ComUtil.outputDebug("PROXI_ALL_DATA getByteArray failed");
            return ret;
        }
        //データ長チェック
        if (ComDefine.COM_DIAG_PROXIDATA_SIZE != allData.length) {
            //データ長チェック NG終了処理
            ComUtil.outputDebug("ERR:PROXI_ALL_DATA size=" + allData.length);
            return ret;
        }
        
        
        //////// Read PROXI_ALL_DATA_UPDATE
        byte[] allDataUpdate = new byte[ComDefine.COM_DIAG_PROXIDATA_SIZE];
        Arrays.fill(allDataUpdate,(byte)0x00);

        //データ取得
        retCode = VehicleConfigManager.getInstance().getByteArray("PROXI_ALL_DATA_UPDATE", allDataUpdate);

        //データ取得判定
        if (Error.ERR_FAILED == retCode) {
            //データ取得失敗
            ComUtil.outputDebug("PROXI_ALL_DATA_UPDATE getByteArray failed");
            return ret;
        }
        //データ長チェック
        if (ComDefine.COM_DIAG_PROXIDATA_SIZE != allDataUpdate.length) {
            //データ長チェック NG終了処理
            ComUtil.outputDebug("ERR:PROXI_ALL_DATA_UPDATE size=" + allDataUpdate.length);
            return ret;
        }
        
        if(Arrays.equals(allData, allDataUpdate)){
            ret = true;
            ComUtil.outputDebug("PROXI_ALL_DATA and PROXI_ALL_DATA_UPDATE are the same.");
        } else {
            ComUtil.outputDebug("ERR:PROXI_ALL_DATA and PROXI_ALL_DATA_UPDATE are the different.");
        }
            
        return ret;
        
    }

    // -------------------------------------------------------------------------
    /*!
        Atl用PROXI_ALL_DATA_UPDATE更新
        @param          -
        @return         boolean (true:差異なし, false:差異あり )
        @see            "-"
        @history        Date            Name            Note
                        2023/05/25      K.Matsuo
    */
    @SuppressWarnings("ConstantConditions")
    public int atlProxiAllDataUpdate(){
        int retCode;
    
        //////// Read PROXI_ALL_DATA
        byte[] allData = new byte[ComDefine.COM_DIAG_PROXIDATA_SIZE];
        Arrays.fill(allData,(byte)0x00);

        //データ取得
        retCode = VehicleConfigManager.getInstance().getByteArray("PROXI_ALL_DATA", allData);

        //データ取得判定
        if (Error.ERR_FAILED == retCode) {
            //データ取得失敗
            ComUtil.outputDebug("PROXI_ALL_DATA getByteArray failed");
            return Error.ERR_FAILED;
        }
        //データ長チェック
        if (ComDefine.COM_DIAG_PROXIDATA_SIZE != allData.length) {
            //データ長チェック NG終了処理
            ComUtil.outputDebug("ERR:PROXI_ALL_DATA size=" + allData.length);
            return Error.ERR_FAILED;
        }
        
        
        //////// Wrjte PROXI_ALL_DATA_UPDATE
        retCode = VehicleConfigManager.getInstance().setByteArray("PROXI_ALL_DATA_UPDATE", allData);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("ERR:PROXI_ALL_DATA_UPDATE failure.");
            return Error.ERR_FAILED;
        }
        
        return Error.ERR_SUCCESS;
        
    }


    // -------------------------------------------------------------------------
    /*!
        VehicleConfig Byte情報更新処理(Byte用)
        @param             key          :指定key
        @param             data         :設定データ
        @return              -
        @note                -
        @history        Date            Name            Note
                        2021/03/30      K.Matsuo
    */
    private void vcByteUpdate(String key, byte data) {
        int  retCode;                     //VC実行結果
        VCByte vcByte = new VCByte();     //取得情報
        byte vcData;


        //【処理内容】
        //・VehicleConfig データ取得←→VehicleConfigManager
        //    int getByte(String key, byte value)
        //VehicleConfig取得(Key)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByte(key, vcByte);

        if (Error.ERR_FAILED == retCode) {
            ComUtil.outputDebug("Error getByte:" + key);
        } else {
            //・dataとvcByteのデータ比較
            //   ・[データが異なる場合]
            //        ・VC上の値ををdataで更新←→VehicleConfigManager
            //    int setByte(String key, byte value)
            vcData = vcByte.value;
            ComUtil.outputDebug("getByte key=[" + key + "] vcData=" + vcData + ", data=" + data);

            if (vcData != data) {
                retCode = VehicleConfigManager.getInstance().setByte(key, data);
                ComUtil.outputDebug("setByte[key = " + key + "], data = " + data);
                if (Error.ERR_FAILED == retCode) {
                    ComUtil.outputDebug("Error setByte:" + key);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        VehicleConfig Byte情報比較処理(Byte用)
        @param             key          :指定key
        @param             data         :設定データ
        @return            boolean      :一致(true), 不一致(false)
        @note                -
        @history        Date            Name            Note
                        2021/05/17      K.Matsuo
    */
    private boolean vcByteCompare(String key, byte data) {
        boolean retCompare = true;        //初期値は「一致」とする。
        int  retCode;                     //VC実行結果
        VCByte vcByte = new VCByte();     //取得情報
        byte vcData;


        //【処理内容】
        //・VehicleConfig データ取得←→VehicleConfigManager
        //    int getByte(String key, byte value)
        //VehicleConfig取得(Key)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByte(key, vcByte);

        if (Error.ERR_FAILED == retCode) {
            ComUtil.outputDebug("Error getByte:" + key);
            retCompare = false;   //エラーで比較できないので「不一致」とする。
        } else {
            //・dataとvcByteのデータ比較
            vcData = vcByte.value;
            ComUtil.outputDebug("getByte key=[" + key + "] vcData=" + vcData + ", data=" + data);

            if (vcData != data) {
                retCompare = false;
            }
        }
    
        return retCompare;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI ModelYear Update for Renegade
        @param          -
        @return         boolean (true:更新した/更新の必要なし、false:更新に失敗した)
        @see            "-"
        @history        Date            Name            Note
                        2021/05/26      K.Matsuo
    */
    @SuppressWarnings("ConstantConditions")
    public boolean updateModelYearForRenegade(){
        int retCode; //設定結果
        VCString stringData = new VCString();   // VehicleModel取得情報
        VCByte byteData = new VCByte();         // ModelYear取得情報

        String vehicleModel = "";             //「VehicleModel」取得値
        retCode = VehicleConfigManager.getInstance().getString("VEHICLE_MODEL", stringData);
        if (VehicleConfigManager.ERR_FAILED == retCode) {  //・[戻り値=ERR_FAILED]
            ComUtil.outputDebug("VehicleModel get failed");
            return false;
        }
        
        vehicleModel = stringData.value;
        
        if(!vehicleModel.equals("Renegade")){
            // Renegadeではないので変更の必要なし
            return true;
        }
        
        // 現在のPROXI_MODEL_YEARを取得
        byte modelYear;                //「MODEL_YEAR」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_MODEL_YEAR", byteData);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PROXI_MODEL_YEAR get failed");
            return false;
        }
        modelYear = byteData.value; //取得値確保

        if ( modelYear <= 22 ){
            // ModelYearが22より小さい場合21で丸め込む
            ComUtil.outputDebug("OriginalMY:"+ modelYear + ", ModelYear has been changed to 21.");
            modelYear = 21;
        } else if( modelYear >= 23 ){
            // ModelYearが23より大きい場合22で丸め込む
            ComUtil.outputDebug("OriginalMY:"+ modelYear + ", ModelYear has been changed to 22.");
            modelYear = 22;
        } else {
            // 上記以外の場合は何もしない
        }
        
        // 現在のローカルModelYearとVehicleConfig上のModelYearを比較して異なったら書き込む
        if( modelYear != byteData.value ){
            retCode = VehicleConfigManager.getInstance().setByte("PROXI_MODEL_YEAR", modelYear);
            if (Error.ERR_FAILED == retCode) {
                ComUtil.outputDebug("PROXI_MODEL_YEAR set failed");
                return false;
            }
        }
        
        return true;

    }

    // -------------------------------------------------------------------------
    /*!
    テスト用コード(試験用設定元データ・ProxiData項目情報リスト作成)
    This function is used for debugging on PC of ComPdItem.
    Do not use this source code in other purposes.
    @param　　　　byte[] data　設定元データ
    @return            -
    @note            -
    @history        Date            Name            Note
                    2019/xx/xx        Y.Ota
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_PdData(byte[] data) {
        //設定元データ作成
        test_PdData_createBaseData(data);
        //ProxiData項目情報作成
        test_PdData_createPdItemInfoList();
    }


    // -------------------------------------------------------------------------
    /*!
    テスト用コード(試験用設定元データ作成)
    This function is used for debugging on PC of ComPdItem.
    Do not use this source code in other purposes.
    @param　　　　byte[] data　設定元データ
    @return            -
    @note            -
    @history        Date            Name            Note
                    2019/xx/xx        Y.Ota
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_PdData_createBaseData(byte[] data) {

        //初期値は0だが念のため
        Arrays.fill(data, (byte)0x00);

        //テストで使用する設定元データに応じて書き換え
        int testpattern = 0x00000000;

        switch (data.length) {

            //データサイズ:254Byte
            case 254:

                switch (testpattern) {

                    //data[0]:0x01 ～ data[253]:0xFE
                    case 0x00FE01FE:
                        for (int i = 0; i < data.length; i++) {
                            data[i] = (byte)(i + 1);
                        }
                        break;

                    default:
                        break;
                }

                break;

            //データサイズ:256Byte
            case 256:

                switch (testpattern) {

                    //data[0]:0x01 ～ data[254]:0xFF, data[255]:0x01
                    case 0x0100FF01:
                        for (int i = 0; i < data.length - 1; i++) {
                            data[i] = (byte)(i + 1);
                        }
                        data[data.length - 1] = (byte)0x01;
                        break;

                    default:
                        break;
                }

                break;

            //データサイズ:255Byte
            case 255:

                switch (testpattern) {

                    //All 0xFF
                    case 0xFFFFFFFF:
                        Arrays.fill(data, (byte)0xFF);
                        break;

                    //All 0x00
                    case 0x00000000:
                        Arrays.fill(data, (byte)0x00);
                        break;

                    //data[0]:0x01 ～ data[254]:0xFF
                    case 0x00FF01FF:
                        for (int i = 0; i < data.length; i++) {
                            data[i] = (byte)(i + 1);
                        }
                        break;

                    case 0xFF000001:
                        data[0] = (byte)0x01;
                        break;

                    case 0xFF000002:
                        data[0] = (byte)0x02;
                        break;

                    case 0xFF000004:
                        data[0] = (byte)0x04;
                        break;

                    case 0xFF000021:
                        data[0] = (byte)0x21;
                        break;

                    case 0xFF000040:
                        data[0] = (byte)0x40;
                        break;

                    case 0xFF000041:
                        data[0] = (byte)0x41;
                        break;

                    case 0xFF000042:
                        data[0] = (byte)0x42;
                        break;

                    case 0xFF000080:
                        data[0] = (byte)0x80;
                        break;

                    case 0xFF000081:
                        data[0] = (byte)0x81;
                        break;

                    case 0xFF000082:
                        data[0] = (byte)0x82;
                        break;

                    case 0xFF000084:
                        data[0] = (byte)0x84;
                        break;

                    case 0x00000001:
                        data[0] = (byte)0x00;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x01;
                        break;

                    case 0x00000002:
                        data[0] = (byte)0x00;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x02;
                        break;

                    case 0x00000004:
                        data[0] = (byte)0x00;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x04;
                        break;

                    case 0x20000001:
                        data[0] = (byte)0x20;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x01;
                        break;

                    case 0x40000000:
                        data[0] = (byte)0x40;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x00;
                        break;

                    case 0x40000001:
                        data[0] = (byte)0x40;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x01;
                        break;

                    case 0x40000002:
                        data[0] = (byte)0x40;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x02;
                        break;

                    case 0x80000000:
                        data[0] = (byte)0x80;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x00;
                        break;

                    case 0x80000001:
                        data[0] = (byte)0x80;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x01;
                        break;

                    case 0x80000002:
                        data[0] = (byte)0x80;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x02;
                        break;

                    case 0x80000004:
                        data[0] = (byte)0x80;
                        data[1] = (byte)0x00;
                        data[2] = (byte)0x00;
                        data[3] = (byte)0x04;
                        break;

                    default:
                        break;
                }

                break;

            default:
                break;
        }

        for (int i = 0; i < data.length; i++) {
            ComUtil.outputDebug("data[" + i + "] = 0x" + String.format("%02X", data[i]));
        }
        ComUtil.outputDebug("data.length = " + data.length);
    }


    // -------------------------------------------------------------------------
    /*!
    テスト用コード(試験用ProxiData項目情報リスト作成)
    This function is used for debugging on PC of ComPdItem.
    Do not use this source code in other purposes.
    @param            -
    @return            -
    @note            -
    @history        Date            Name            Note
                    2019/xx/xx        Y.Ota
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_PdData_createPdItemInfoList() {
        final PdItemInfo[] itemInfoArray = {
            //[要素内容]
            //  ・Start Byte(1～)
            //  ・Stop Byte(1～)
            //  ・Start Bit(0～)
            //  ・Stop Bit(0～)
            //  ・ByteSize
            //  ・BitSize
            //  ・PROXI KEY
            //  ・Data Type(ByteArray/Byte/Int)
            //PROXI_CONFIGURATION_CODE

            //TestCase_0001
            new PdItemInfo(
                    1,
                    1,
                    0,
                    0,
                    1,
                    0,
                    "TestCase_0001",
                    "ByteArray"
            ),

            //TestCase_0002
            new PdItemInfo(
                    2,
                    2,
                    0,
                    0,
                    1,
                    0,
                    "TestCase_0002",
                    "ByteArray"
            ),

            //TestCase_0003
            new PdItemInfo(
                    254,
                    254,
                    0,
                    0,
                    1,
                    0,
                    "TestCase_0003",
                    "ByteArray"
            ),

            //TestCase_0004
            new PdItemInfo(
                    255,
                    255,
                    0,
                    0,
                    1,
                    0,
                    "TestCase_0004",
                    "ByteArray"
            ),

            //TestCase_0005
            new PdItemInfo(
                    1,
                    2,
                    0,
                    0,
                    2,
                    0,
                    "TestCase_0005",
                    "ByteArray"
            ),

            //TestCase_0006
            new PdItemInfo(
                    2,
                    3,
                    0,
                    0,
                    2,
                    0,
                    "TestCase_0006",
                    "ByteArray"
            ),

            //TestCase_0007
            new PdItemInfo(
                    253,
                    254,
                    0,
                    0,
                    2,
                    0,
                    "TestCase_0007",
                    "ByteArray"
            ),

            //TestCase_0008
            new PdItemInfo(
                    254,
                    255,
                    0,
                    0,
                    2,
                    0,
                    "TestCase_0008",
                    "ByteArray"
            ),

            //TestCase_0009
            new PdItemInfo(
                    1,
                    255,
                    0,
                    0,
                    255,
                    0,
                    "TestCase_0009",
                    "ByteArray"
            ),

            //TestCase_0010
            new PdItemInfo(
                    1,
                    255,
                    0,
                    0,
                    255,
                    0,
                    "TestCase_0010",
                    "ByteArray"
            ),

            //TestCase_0011
            new PdItemInfo(
                    1,
                    1,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0011",
                    "Byte"
            ),

            //TestCase_0012
            new PdItemInfo(
                    2,
                    2,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0012",
                    "Byte"
            ),

            //TestCase_0013
            new PdItemInfo(
                    254,
                    254,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0013",
                    "Byte"
            ),

            //TestCase_0014
            new PdItemInfo(
                    255,
                    255,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0014",
                    "Byte"
            ),

            //TestCase_0015
            new PdItemInfo(
                    1,
                    1,
                    0,
                    0,
                    1,
                    1,
                    "TestCase_0015",
                    "Byte"
            ),

            //TestCase_0016
            new PdItemInfo(
                    1,
                    1,
                    1,
                    1,
                    1,
                    1,
                    "TestCase_0016",
                    "Byte"
            ),

            //TestCase_0017
            new PdItemInfo(
                    1,
                    1,
                    6,
                    6,
                    1,
                    1,
                    "TestCase_0017",
                    "Byte"
            ),

            //TestCase_0018
            new PdItemInfo(
                    1,
                    1,
                    7,
                    7,
                    1,
                    1,
                    "TestCase_0018",
                    "Byte"
            ),

            //TestCase_0019
            new PdItemInfo(
                    1,
                    1,
                    0,
                    1,
                    1,
                    2,
                    "TestCase_0019",
                    "Byte"
            ),

            //TestCase_0020
            new PdItemInfo(
                    1,
                    1,
                    1,
                    2,
                    1,
                    2,
                    "TestCase_0020",
                    "Byte"
            ),

            //TestCase_0021
            new PdItemInfo(
                    1,
                    1,
                    5,
                    6,
                    1,
                    2,
                    "TestCase_0021",
                    "Byte"
            ),

            //TestCase_0022
            new PdItemInfo(
                    1,
                    1,
                    6,
                    7,
                    1,
                    2,
                    "TestCase_0022",
                    "Byte"
            ),

            //TestCase_0023
            new PdItemInfo(
                    1,
                    1,
                    0,
                    5,
                    1,
                    6,
                    "TestCase_0023",
                    "Byte"
            ),

            //TestCase_0024
            new PdItemInfo(
                    1,
                    1,
                    1,
                    6,
                    1,
                    6,
                    "TestCase_0024",
                    "Byte"
            ),

            //TestCase_0025
            new PdItemInfo(
                    1,
                    1,
                    2,
                    7,
                    1,
                    6,
                    "TestCase_0025",
                    "Byte"
            ),

            //TestCase_0026
            new PdItemInfo(
                    1,
                    1,
                    0,
                    6,
                    1,
                    7,
                    "TestCase_0026",
                    "Byte"
            ),

            //TestCase_0027
            new PdItemInfo(
                    1,
                    1,
                    1,
                    7,
                    1,
                    7,
                    "TestCase_0027",
                    "Byte"
            ),

            //TestCase_0028
            new PdItemInfo(
                    1,
                    1,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0028",
                    "Byte"
            ),

            //TestCase_0029
            new PdItemInfo(
                    1,
                    1,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0029",
                    "Byte"
            ),

            //TestCase_0030
            new PdItemInfo(
                    1,
                    1,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0030",
                    "Int"
            ),

            //TestCase_0031
            new PdItemInfo(
                    2,
                    2,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0031",
                    "Int"
            ),

            //TestCase_0032
            new PdItemInfo(
                    254,
                    254,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0032",
                    "Int"
            ),

            //TestCase_0033
            new PdItemInfo(
                    255,
                    255,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0033",
                    "Int"
            ),

            //TestCase_0034
            new PdItemInfo(
                    1,
                    2,
                    0,
                    15,
                    2,
                    16,
                    "TestCase_0034",
                    "Int"
            ),

            //TestCase_0035
            new PdItemInfo(
                    2,
                    3,
                    0,
                    15,
                    2,
                    16,
                    "TestCase_0035",
                    "Int"
            ),

            //TestCase_0036
            new PdItemInfo(
                    253,
                    254,
                    0,
                    15,
                    2,
                    16,
                    "TestCase_0036",
                    "Int"
            ),

            //TestCase_0037
            new PdItemInfo(
                    254,
                    255,
                    0,
                    15,
                    2,
                    16,
                    "TestCase_0037",
                    "Int"
            ),

            //TestCase_0038
            new PdItemInfo(
                    1,
                    3,
                    0,
                    23,
                    3,
                    24,
                    "TestCase_0038",
                    "Int"
            ),

            //TestCase_0039
            new PdItemInfo(
                    2,
                    4,
                    0,
                    23,
                    3,
                    24,
                    "TestCase_0039",
                    "Int"
            ),

            //TestCase_0040
            new PdItemInfo(
                    252,
                    254,
                    0,
                    23,
                    3,
                    24,
                    "TestCase_0040",
                    "Int"
            ),

            //TestCase_0041
            new PdItemInfo(
                    253,
                    255,
                    0,
                    23,
                    3,
                    24,
                    "TestCase_0041",
                    "Int"
            ),

            //TestCase_0042
            new PdItemInfo(
                    1,
                    4,
                    0,
                    31,
                    4,
                    32,
                    "TestCase_0042",
                    "Int"
            ),

            //TestCase_0043
            new PdItemInfo(
                    2,
                    5,
                    0,
                    31,
                    4,
                    32,
                    "TestCase_0043",
                    "Int"
            ),

            //TestCase_0044
            new PdItemInfo(
                    251,
                    254,
                    0,
                    31,
                    4,
                    32,
                    "TestCase_0044",
                    "Int"
            ),

            //TestCase_0045
            new PdItemInfo(
                    252,
                    255,
                    0,
                    31,
                    4,
                    32,
                    "TestCase_0045",
                    "Int"
            ),

            //TestCase_0046
            new PdItemInfo(
                    1,
                    1,
                    0,
                    0,
                    1,
                    1,
                    "TestCase_0046",
                    "Int"
            ),

            //TestCase_0047
            new PdItemInfo(
                    1,
                    1,
                    1,
                    1,
                    1,
                    1,
                    "TestCase_0047",
                    "Int"
            ),

            //TestCase_0048
            new PdItemInfo(
                    1,
                    1,
                    6,
                    6,
                    1,
                    1,
                    "TestCase_0048",
                    "Int"
            ),

            //TestCase_0049
            new PdItemInfo(
                    1,
                    1,
                    7,
                    7,
                    1,
                    1,
                    "TestCase_0049",
                    "Int"
            ),

            //TestCase_0050
            new PdItemInfo(
                    1,
                    1,
                    0,
                    1,
                    1,
                    2,
                    "TestCase_0050",
                    "Int"
            ),

            //TestCase_0051
            new PdItemInfo(
                    1,
                    1,
                    1,
                    2,
                    1,
                    2,
                    "TestCase_0051",
                    "Int"
            ),

            //TestCase_0052
            new PdItemInfo(
                    1,
                    1,
                    5,
                    6,
                    1,
                    2,
                    "TestCase_0052",
                    "Int"
            ),

            //TestCase_0053
            new PdItemInfo(
                    1,
                    1,
                    6,
                    7,
                    1,
                    2,
                    "TestCase_0053",
                    "Int"
            ),

            //TestCase_0054
            new PdItemInfo(
                    1,
                    1,
                    0,
                    5,
                    1,
                    6,
                    "TestCase_0054",
                    "Int"
            ),

            //TestCase_0055
            new PdItemInfo(
                    1,
                    1,
                    1,
                    6,
                    1,
                    6,
                    "TestCase_0055",
                    "Int"
            ),

            //TestCase_0056
            new PdItemInfo(
                    1,
                    1,
                    2,
                    7,
                    1,
                    6,
                    "TestCase_0056",
                    "Int"
            ),

            //TestCase_0057
            new PdItemInfo(
                    1,
                    1,
                    0,
                    6,
                    1,
                    7,
                    "TestCase_0057",
                    "Int"
            ),

            //TestCase_0058
            new PdItemInfo(
                    1,
                    1,
                    1,
                    7,
                    1,
                    7,
                    "TestCase_0058",
                    "Int"
            ),

            //TestCase_0059
            new PdItemInfo(
                    1,
                    1,
                    0,
                    7,
                    1,
                    8,
                    "TestCase_0059",
                    "Int"
            ),

            //TestCase_0060
            new PdItemInfo(
                    1,
                    4,
                    0,
                    0,
                    4,
                    1,
                    "TestCase_0060",
                    "Int"
            ),

            //TestCase_0061
            new PdItemInfo(
                    1,
                    4,
                    1,
                    1,
                    4,
                    1,
                    "TestCase_0061",
                    "Int"
            ),

            //TestCase_0062
            new PdItemInfo(
                    1,
                    4,
                    30,
                    30,
                    4,
                    1,
                    "TestCase_0062",
                    "Int"
            ),

            //TestCase_0063
            new PdItemInfo(
                    1,
                    4,
                    31,
                    31,
                    4,
                    1,
                    "TestCase_0063",
                    "Int"
            ),

            //TestCase_0064
            new PdItemInfo(
                    1,
                    4,
                    0,
                    1,
                    4,
                    2,
                    "TestCase_0064",
                    "Int"
            ),

            //TestCase_0065
            new PdItemInfo(
                    1,
                    4,
                    1,
                    2,
                    4,
                    2,
                    "TestCase_0065",
                    "Int"
            ),

            //TestCase_0066
            new PdItemInfo(
                    1,
                    4,
                    29,
                    30,
                    4,
                    2,
                    "TestCase_0066",
                    "Int"
            ),

            //TestCase_0067
            new PdItemInfo(
                    1,
                    4,
                    30,
                    31,
                    4,
                    2,
                    "TestCase_0067",
                    "Int"
            ),

            //TestCase_0068
            new PdItemInfo(
                    1,
                    4,
                    0,
                    29,
                    4,
                    30,
                    "TestCase_0068",
                    "Int"
            ),

            //TestCase_0069
            new PdItemInfo(
                    1,
                    4,
                    1,
                    30,
                    4,
                    30,
                    "TestCase_0069",
                    "Int"
            ),

            //TestCase_0070
            new PdItemInfo(
                    1,
                    4,
                    2,
                    31,
                    4,
                    30,
                    "TestCase_0070",
                    "Int"
            ),

            //TestCase_0071
            new PdItemInfo(
                    1,
                    4,
                    0,
                    30,
                    4,
                    31,
                    "TestCase_0071",
                    "Int"
            ),

            //TestCase_0072
            new PdItemInfo(
                    1,
                    4,
                    1,
                    31,
                    4,
                    31,
                    "TestCase_0072",
                    "Int"
            ),

            //TestCase_0073
            new PdItemInfo(
                    1,
                    4,
                    0,
                    31,
                    4,
                    32,
                    "TestCase_0073",
                    "Int"
            ),

            //TestCase_0074
            new PdItemInfo(
                    1,
                    4,
                    0,
                    31,
                    4,
                    32,
                    "TestCase_0074",
                    "Int"
            ),
        };

        //Listへ設定
        M_PDITEMINFOLIST.addAll(Arrays.asList(itemInfoArray));

        //テスト用リスト出力
        for (PdItemInfo item : M_PDITEMINFOLIST) {
            item.outputDebug_noTitle();
        }
    }
}