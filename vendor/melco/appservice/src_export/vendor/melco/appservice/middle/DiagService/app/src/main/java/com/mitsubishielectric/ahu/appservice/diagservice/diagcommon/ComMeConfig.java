/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;

//import static com.mitsubishielectric.ahu.lib.ifdef.Ifdef.BUILD_SW_GEN1;
//import static com.mitsubishielectric.ahu.lib.ifdef.Ifdef.BUILD_SW_GEN2;
//import static com.mitsubishielectric.ahu.lib.ifdef.Ifdef.BUILD_SW_GEN3;  // T.B.D.
//import static com.mitsubishielectric.ahu.lib.ifdef.Ifdef.MODEL;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.io.*;

import java.util.ArrayList;
import java.util.List;

/** ComMeConfigクラス.
 *<p></p>
 *    note    ME_Config更新処理クラス
 */
public class ComMeConfig {
    // *****************************************************************************
    // 定数定義
    //VEHICLE_MODEL情報
    private static final String VEHICLE_MODEL_INVALID = "-"; //"-"
    //ACCESSORY_MODEL_NUMBER情報
    private static final String ACCESSORY_MODEL_NUMBER_INVALID = "-"; //"-"
    //HWID無効値
    public static final int HWID_INVALID = -1;
    //HWID設定Key
    private static final String HWID_KEY = "HWID"; //HWID
    

    //ME_Config Key name
    private static final String MECONFIG_KEY_CAN_ARCHI = "CAN_ARCHI"; //CAN_ARCHI
    private static final String MECONFIG_KEY_DEADRECKONING_ROLL = "DEADRECKONING.ROLL"; //DEADRECKONING.ROLL
    private static final String MECONFIG_KEY_DEADRECKONING_PITCH = "DEADRECKONING.PITCH"; //DEADRECKONING.PITCH
    private static final String MECONFIG_KEY_DEADRECKONING_YAW = "DEADRECKONING.YAW"; //DEADRECKONING.YAW
    private static final String MECONFIG_KEY_VEHICLE_MODEL = "VEHICLE_MODEL"; //VEHICLE_MODEL
    private static final String MECONFIG_KEY_ACCESSORY_MODEL_NUMBER = "ACCESSORY_MODEL_NUMBER"; //ACCESSORY_MODEL_NUMBER

    //VEHICLE_LINE取得Key
    private static final String VEHICLE_LINE_KEY = "PROXI_VEHICLE_LINE_CONFIGURATION";
    private static final String PNET_VEHICLE_LINE_KEY = "PNET_PROXI_VEHICLE_LINE";
	private static final String MODEL_CODE_KEY = "MODEL_CODE";

    //PROXI情報取得Key
    private static final String NAV_PRESENCE_KEY = "PROXI_NAV_PRESENCE";

    //Gen5判定文字列
	private static final int VEHICLE_LINE_DT = 0x7C;    // DT(124)
    private static final int MODEL_YEAR_GEN5 = 25;      // 2025年


    //MODEL定義文字列
    private static final String MODEL_SW_GEN1 = "BUILD_SW_GEN1"; //BUILD_SW_GEN1
    private static final String MODEL_SW_GEN2 = "BUILD_SW_GEN2"; //BUILD_SW_GEN2
    private static final String MODEL_SW_GEN3 = "BUILD_SW_GEN3"; //BUILD_SW_GEN3
    private static final String MODEL_SW_GEN4 = "BUILD_SW_GEN4"; //BUILD_SW_GEN4
    private static final String MODEL_SW_GEN5 = "BUILD_SW_GEN5"; //BUILD_SW_GEN5

    //MODEL定義(Refresh以降への暫定措置:com.mitsubishielectric.ahu.lib.ifdef.Ifdef.MODEL)
    //private static String MODEL = MODEL_SW_GEN4;    // 使用箇所は限られるためローカル変数とする。


    //VehicleConfigManager-CAN_ARCHI設定値
    private static final byte CAN_ARCHI_ATL_LO = 0x00;                              //AtlLo
    private static final byte CAN_ARCHI_ATL_MI = 0x01;                              //AtlMi
    private static final byte CAN_ARCHI_ATL_HI = 0x02;                              //AtlHi
    private static final byte CAN_ARCHI_PNET   = 0x03;                              //Pnet
    private static final byte CAN_ARCHI_CUSW   = 0x04;                              //CUSW
    private static final byte CAN_ARCHI_NA     = 0x05;                              //N/A

    //VehicleModel定義ファイル
    private static final String VEHICLE_MODEL_PATH = "/vendor/etc/Diag/ME_CONFIG_VM.csv";   //ファイルパス
    //private static final String VEHICLE_MODEL_PATH = "/sdcard/Download/ME_CONFIG_VM.csv"; //ファイルパス(デバッグ用)
    // ファイルフォーマット
    private static final byte VEHICLE_MODEL_CSV_VEHICLE_LINE       = 0;             //VEHICLE_LINE
    private static final byte VEHICLE_MODEL_CSV_PNET_VEHICLE_LINE  = 1;             //PNetVEHICLE_LINE
    private static final byte VEHICLE_MODEL_CSV_VEHICLE_COMMENT    = 2;             //車種文字列
    private static final byte VEHICLE_MODEL_CSV_CAN_ARCHI          = 3;             //CAN_ARCHI
    private static final byte VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN1 = 4;             //VEHICLE_MODEL(GEN1用)
    private static final byte VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN2 = 5;             //VEHICLE_MODEL(GEN2用)
    private static final byte VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN3 = 6;             //VEHICLE_MODEL(GEN3用)
    private static final byte VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN4 = 7;             //VEHICLE_MODEL(GEN4用)
    private static final byte VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN5 = 8;             //VEHICLE_MODEL(GEN5用)
    private static final byte VEHICLE_MODEL_CSV_DATA_NUM           = 9;             //データ数

    //hwidファイル
    public static final String HWID_PATH = "/sys/devices/platform/sysc/hwid";         //ファイルパス
    public static final String RAW_HWID_PATH = "/sys/devices/platform/sysc/raw_hwid"; //ファイルパス(Raw)
    //public static final String HWID_PATH = "/sdcard/Download/hwid";              //ファイルパス(デバッグ用)
    //public static final String RAW_HWID_PATH = "/vendor/etc/Diag/raw_hwid";         //ファイルパス(Rawデバッグ用)
    private static final int HWID_READ_MAX_SIZE = 256;                              //HWID読込最大サイズ

    //ME_Config定義ファイル
    private static final String MECONFIG_PATH = "/vendor/etc/Diag/ME_CONFIG.csv";   //ファイルパス
    //private static final String MECONFIG_PATH = "/sdcard/Download/ME_CONFIG.csv"; //ファイルパス(デバッグ用)
    // ファイルフォーマット
    private static final byte MECONFIG_CSV_MODEL_CODE              = 0;             //MODEL CODE
    private static final byte MECONFIG_CSV_ACCESSORY_MODEL_NUMBER  = 1;             //ACCESSORY_MODEL_NUMBER
    private static final byte MECONFIG_CSV_DEADRECKONING_ROLL      = 2;             //DEADRECKONING.ROLL配列先頭
    private static final byte MECONFIG_CSV_DEADRECKONING_PITCH     = 5;             //DEADRECKONING.PITCH配列先頭
    private static final byte MECONFIG_CSV_DEADRECKONING_YAW       = 8;             //DEADRECKONING.YAW配列先頭
    private static final byte MECONFIG_CSV_DEADRECKONING_ROLL_NUM  = 3;             //DEADRECKONING.ROLL配列数
    private static final byte MECONFIG_CSV_DEADRECKONING_PITCH_NUM = 3;             //DEADRECKONING.PITCH配列数
    private static final byte MECONFIG_CSV_DEADRECKONING_YAW_NUM   = 3;             //DEADRECKONING.YAW配列数
    private static final byte MECONFIG_CSV_DATA_NUM                = 11;            //データ数
	
	// MODEL_CODEのサイズ
	private static final int MODEL_CODE_SIZE = 6;
	// DEFAULT定義文字列
	private static final String ME_CONFIG_DEFAULT = "DEFAULT";

    // *****************************************************************************
    // クラス定義
    //ME_Config情報
    private static class MeConfigInfo {
        //◇Byte型項目
        private byte mCanArchi = 0; //CAN_ARCHI

        //◇ByteArray型項目
        private final List<Byte> mDeadreckoningRoll = new ArrayList<>(); //DEADRECKONING.ROLL
        private final List<Byte> mDeadreckoningPitch = new ArrayList<>(); //DEADRECKONING.PITCH
        private final List<Byte> mDeadreckoningYaw = new ArrayList<>(); //DEADRECKONING.YAW

        //◇String型項目
        private String mVehicleModel; //VEHICLE_MODEL
        private String mAccessoryModelNumber; //ACCESSORY_MODEL_NUMBER

        //コンストラクタ
        @SuppressWarnings("unused") //将来拡張用
        MeConfigInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        void clear() {
            mCanArchi = 0; //CAN_ARCHI

            mDeadreckoningRoll.clear(); //DEADRECKONING.ROLL
            mDeadreckoningPitch.clear(); //DEADRECKONING.PITCH
            mDeadreckoningYaw.clear(); //DEADRECKONING.YAW

            mVehicleModel = VEHICLE_MODEL_INVALID; //VEHICLE_MODEL
            mAccessoryModelNumber = ACCESSORY_MODEL_NUMBER_INVALID; //ACCESSORY_MODEL_NUMBER
        }

        //データ設定
        /**
         * variable set.
         *
         * @param configInfo ME_Config info
         */
        @SuppressWarnings("unused") //将来拡張用
        public void set(MeConfigInfo configInfo) {
            clear(); //領域クリア
            mCanArchi = configInfo.mCanArchi; //CAN_ARCHI

            mDeadreckoningRoll.addAll(configInfo.mDeadreckoningRoll); //DEADRECKONING.ROLL
            mDeadreckoningPitch.addAll(configInfo.mDeadreckoningPitch); //DEADRECKONING.PITCH
            mDeadreckoningYaw.addAll(configInfo.mDeadreckoningYaw); //DEADRECKONING.YAW

            mVehicleModel = configInfo.mVehicleModel; //VEHICLE_MODEL
            mAccessoryModelNumber = configInfo.mAccessoryModelNumber; //ACCESSORY_MODEL_NUMBER
        }

        //データ設定内容文字列取得
        /**
         * variable string get.
         *
         */
        @SuppressWarnings("unused") //将来拡張用
        public String getDumpString() {
            @SuppressWarnings("UnusedAssignment") String retStr = "";

            retStr = "MeConfig Data Detail::\n";
            retStr += "DataType - Byte\n";
            retStr += " CAN_ARCHI::0x" + String.format("%02x", Byte.toUnsignedInt(mCanArchi)) + "\n";

            @SuppressWarnings("UnusedAssignment") int i = 0; //ループカウンタ
            retStr += "DataType - ByteArray\n";
            retStr += " DEADRECKONING.ROLL::";
            for (i = 0; i < mDeadreckoningRoll.size(); i++) {
                //noinspection StringConcatenationInLoop
                retStr += "[0x" + String.format("%02x", Byte.toUnsignedInt(mDeadreckoningRoll.get(i))) + "]";
            }
            retStr += "\n";
            retStr += " DEADRECKONING.PITCH::";
            for (i = 0; i < mDeadreckoningPitch.size(); i++) {
                //noinspection StringConcatenationInLoop
                retStr += "[0x" + String.format("%02x", Byte.toUnsignedInt(mDeadreckoningPitch.get(i))) + "]";
            }
            retStr += "\n";
            retStr += " DEADRECKONING.YAW::";
            for (i = 0; i < mDeadreckoningYaw.size(); i++) {
                //noinspection StringConcatenationInLoop
                retStr += "[0x" + String.format("%02x", Byte.toUnsignedInt(mDeadreckoningYaw.get(i))) + "]";
            }
            retStr += "\n";

            retStr += "DataType - String\n";
            retStr += " VEHICLE_MODEL::\"" + mVehicleModel + "\"\n";
            retStr += " ACCESSORY_MODEL_NUMBER::\"" + mAccessoryModelNumber + "\"\n";

            return retStr;
        }
    }

    // *****************************************************************************
    // メンバ変数

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComMeConfig M_THISINSTANCE = new ComMeConfig();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param          -
        @return         -
        @note           インスタンス化禁止
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private ComMeConfig() {
    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param          -
        @return         インスタンス
        @note
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    public static ComMeConfig getInstance() {
        return M_THISINSTANCE;
    }

    // -------------------------------------------------------------------------

    /**
     * ME_Config更新.
     *
     * @see             "-"
     */
    @SuppressWarnings({"UnusedAssignment", "ConstantConditions"}) //初期化の明示化, 戻り値の明示化
    public boolean updateMeConfig() {
        boolean ret = true;           //戻り値
        int  retCode = 0;             //設定結果
        VCByte vcByte = new VCByte(); //取得情報
        String MODEL = MODEL_SW_GEN4;    // 初期値はGen4としておく。Atl系の場合、VehicleLineConfigurationとModelYearでGen5かどうかが判定される。

        //・VEHICLE_LINE取得←→VehicleConfigManager
        //　VehicleConfigManager.getInstance().getByte(key="PROXI_VEHICLE_LINE_CONFIGURATION")
        retCode = VehicleConfigManager.getInstance().getByte(VEHICLE_LINE_KEY, vcByte);
        byte vehicleLine = vcByte.value;
        ComUtil.outputDebug("get VEHICLE_LINE result [result = "
                + retCode + "][value = 0x" + String.format("%02x", Byte.toUnsignedInt(vehicleLine)) + "]");
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //　・[戻り値=ERR_FAILED]
            //　　取得できなかった場合、0x00とする。
            ComUtil.outputDebug("get VEHICLE_LINE failed so set 0x00 to vehicleLine.");
            vehicleLine = 0x00;
        }
        
        // V-CPUからPNetと通知されている場合、Atl系のPROXI_VEHICLE_LINE_CONFIGURATIONは0x00として扱う。
        if( ComResidentDataInfo.getInstance().getVcpuCanArchi() == 0x00 ){
            // V-CPUからPNetと通知されているので、0x00を設定する。
            ComUtil.outputDebug("vehicleLine = " + vehicleLine + ". But PNet is received so 0x00 to vehicleLine.");
            vehicleLine = 0x00;
        } else {
            // Atl系の場合、Gen5か否かをCheckする。
            byte modelYear = vcGetByte("PROXI_MODEL_YEAR");
            if((vehicleLine == VEHICLE_LINE_DT) && (modelYear >= MODEL_YEAR_GEN5)){
                // PROXI_VEHICLE_LINE_CONFIGURATION="DT"かつ、PROXI_MODEL_YEAR=25以上の場合MODELをGen5とする。
                MODEL = MODEL_SW_GEN5;
                ComUtil.outputDebug("Gen5 is available.");
            }
        }

        //・PNET_VEHICLE_LINE取得←→VehicleConfigManager
        //　VehicleConfigManager.getInstance().getByte(key="PNET_PROXI_VEHICLE_LINE")
        retCode = VehicleConfigManager.getInstance().getByte(PNET_VEHICLE_LINE_KEY, vcByte);
        byte pnet_vehicleLine = vcByte.value;
        ComUtil.outputDebug("get PNET_VEHICLE_LINE result [result = "
                + retCode + "][value = 0x" + String.format("%02x", Byte.toUnsignedInt(pnet_vehicleLine)) + "]");
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //　・[戻り値=ERR_FAILED]
            //　　取得できなかった場合、0x00とする。
            ComUtil.outputDebug("get PNET_VEHICLE_LINE failed so set 0x00 to pnet_vehicleLine.");
            pnet_vehicleLine = 0x00;
        }
    
        // V-CPUからPNetと通知されていない場合、Pnet系のPROXI_VEHICLE_LINE_CONFIGURATIONは0x00として扱う。
        if( ComResidentDataInfo.getInstance().getVcpuCanArchi() != 0x00 ){
            // V-CPUからPNetと通知されていないので、0x00を設定する。
            ComUtil.outputDebug("pnet_vehicleLine = " + pnet_vehicleLine + ". But PNet is not received so 0x00 to pnet_vehicleLine.");
            pnet_vehicleLine = 0x00;
        }
    
    
        //　(取得値例)
        //　　・0x35：Toro
        //　　・0x66：Strada
        //　　・0x69：500BEV
        //　　・0x65：WL
        //　　・0x56,0x5D,0x6A：MP
        //　　・0x58：521
        //　　・0x5A：356

        //・MODEL取得
        //  対象外の場合は、以降の処理実施せず終了する。
        //　import static com.mitsubishielectric.ahu.lib.ifdef.Ifdef.MODEL;
        //　(設定値範囲)
        //　　・BUILD_SW_GEN1  ：GEN1
        //　　・BUILD_SW_GEN2  ：GEN2
        //　　・その他   ：対象外
        switch (MODEL) {
            case MODEL_SW_GEN1:
            case MODEL_SW_GEN2:
            case MODEL_SW_GEN3:
            case MODEL_SW_GEN4:
            case MODEL_SW_GEN5:
                ComUtil.outputDebug("get MODEL [str = " + MODEL + "]");
                break;
            default:
                //上記以外(null含む)
                //NG終了処理
                //以降の処理を実施せず終了
                ret = false;
                ComUtil.outputDebug("get MODEL [str = " + MODEL + "] : Not applicable");
                return ret;
        }

        //◇VehicleModel定義ファイル情報のVehicleConfig設定
        //  上記「◇VEHICLE_LINE取得」で取得したVEHICLE_LINEを元に
        //  VehicleModel定義ファイルから下記対象項目の情報を抽出しVehicleConfigに設定する。
        //  また、VEHICLE_MODELのGEN1用,GEN2用については上記「◇MODEL取得」で取得したMODELにより選択する。
        //
        //  ◇対象項目
        //    ・「CAN_ARCHI」
        //    ・「VEHICLE_MODEL」
        //
        //  ◇VehicleModel定義ファイル仕様
        //    ◇格納パス
        //      /vendor/etc/Diag/ME_CONFIG_VM.csv
        //
        //    ◇要素内容
        //      列左から以下の内容
        //      ・VEHICLE_LINE     ※検索キー
        //      ・車種文字列       ※どの車種かを示すコメント。処理では使用しない
        //      ・CAN_ARCHI
        //      ・VEHICLE_MODEL(GEN1用)
        //      ・VEHICLE_MODEL(GEN2用)
        //
        //      【特記事項】
        //       ・数値文字列は全て10進文字列で格納される
        //
        //  ◇詳細処理内容
        //    ・VehicleModel定義ファイル有無チェック
        //      ・[ファイル無しの場合]
        //        ・以降の処理を実施せず終了する
        //
        //    ・VehicleModel定義ファイルからの情報取得
        //      VEHICLE_LINEをキーに行単位で検索し、最初に一致した行を該当情報とする。
        //
        //      ・[ファイル操作などシステムエラー]
        //        ・以降の処理を実施せず終了する
        //
        //      ・[一致する行なし]
        //        ・「VEHICLE_MODEL」にデフォルト値"-"を設定する
        //           使用API:VehicleConfigManager.getInstance().setString(key="VEHICLE_MODEL")
        //        ・以降の処理を実施せず終了する
        //
        //    ・VehicleConfigへの設定
        //      ・「VEHICLE_MODEL」設定
        //        MODELの値によりVehicleModel定義ファイルの該当要素の情報を設定する
        //          使用API:VehicleConfigManager.getInstance().setString(key="VEHICLE_MODEL")
        //
        //        ・[MODEL = GEN1]
        //          ・VEHICLE_MODEL(GEN1用)を文字列設定
        //        ・[MODEL = GEN2]
        //          ・VEHICLE_MODEL(GEN2用)を文字列設定
        //        ・[その他]
        //          ・デフォルト値"-"を設定
        //・以降の処理を実施せず終了する
        //
        //        ・[設定失敗時]
        //          ・以降の処理を実施せず終了する
        //
        //      ・「CAN_ARCHI」設定
        //        VehicleModel定義ファイルの取得文字列を数値変換して設定する。
        //        使用API:VehicleConfigManager.getInstance().setByte(key="CAN_ARCHI")
        //
        //        ・[取得文字列 = "AtlLo"]
        //          ・0x00を設定
        //        ・[取得文字列 = "AtlMi"]
        //          ・0x01を設定
        //        ・[取得文字列 = "AtlHi"]
        //           ・0x02を設定
        //        ・[その他]
        //          ・以降の処理を実施せず終了する
        //
        //        ・[設定失敗時]
        //          ・以降の処理を実施せず終了する
        boolean bret = false;         //処理結果
        bret = updateMeConfigVM(vehicleLine, pnet_vehicleLine, MODEL);
        if (!bret) {
            ret = false;
            ComUtil.outputDebug("updateMeConfigVM() failed");
            return ret;
        }
    	
        //・ModelCode取得←→VehicleConfigManager
    	byte[] arrModelCode = new byte[MODEL_CODE_SIZE];
    	retCode = VehicleConfigManager.getInstance().getByteArray(MODEL_CODE_KEY, arrModelCode);
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //　・[戻り値=ERR_FAILED]
            //　　取得できなかった場合、ここで終了とする。
            ComUtil.outputDebug("get MODEL_CODE error.");
            ret = false;
        	return ret;
        }
    	
    	// byte配列をString型に変換する。
    	String strModelCode = new String(arrModelCode);
    
        //◇ME_Config定義ファイル情報のVehicleConfig設定
        //  上記「◇VEHICLE_LINE取得」で取得したVEHICLE_LINEと「◇HWID取得」で取得したHWIDを元に
        //  ME_Config定義ファイルから下記対象項目の情報を抽出しVehicleConfigに設定する。
        //
        //  ◇設定対象項目
        //    ・「ACCESSORY_MODEL_NUMBER」
        //    ・「DEADRECKONING.ROLL」 ※配列データ(3要素)
        //    ・「DEADRECKONING.PITCH」※配列データ(3要素)
        //    ・「DEADRECKONING.YAW」  ※配列データ(3要素)
        //
        //  ◇ME_Config定義ファイル仕様
        //    ◇格納パス
        //      /vendor/etc/Diag/ME_CONFIG.csv
        //
        //    ◇要素内容
        //      列左から以下の内容
        //      ・HWID             ※検索キー
        //      ・VEHICLE_LINE     ※検索キー
        //      ・ACCESSORY_MODEL_NUMBER
        //      ・DEADRECKONING.ROLLの配列[0]に設定する文字列
        //      ・DEADRECKONING.ROLLの配列[1]に設定する文字列
        //      ・DEADRECKONING.ROLLの配列[2]に設定する文字列
        //      ・DEADRECKONING.PITCHの配列[0]に設定する文字列
        //      ・DEADRECKONING.PITCHの配列[1]に設定する文字列
        //      ・DEADRECKONING.PITCHの配列[2]に設定する文字列
        //      ・DEADRECKONING.YAWの配列[0]に設定する文字列
        //      ・DEADRECKONING.YAWの配列[1]に設定する文字列
        //      ・DEADRECKONING.YAWの配列[2]に設定する文字列
        //
        //      【特記事項】
        //        ・数値文字列は全て10進文字列で格納される。
        //        ・VEHICLE_LINEについて
        //          ・"-"はワイルドカードとし全て一致とみなす。
        //          ・"/"区切りでの複数格納を可能としている。
        //            一つでも一致するものは一致とみなす。
        //            (例)格納文字列"106/93/99"の場合
        //              VEHICLE_LINEが"106"の場合一致
        //
        //  ◇詳細処理内容
        //    ・ME_Config定義ファイル有無チェック
        //      ・[ファイル無しの場合]
        //        ・以降の処理を実施せず終了する
        //
        //    ・ME_Config定義ファイルからの情報取得
        //      HWIDとVEHICLE_LINEをキーに行単位で検索し、最初に両方が一致した行を該当情報とする。
        //      ※VEHICLE_LINEに"-"が格納されている場合は比較なくVEHICLE_LINEが一致したものとする
        //      ※VEHICLE_LINEは"/"区切りで複数格納されてる場合は全て比較し一つでも一致すれば一致とみなす。
        //
        //      ・[ファイル操作などシステムエラー]
        //        ・以降の処理を実施せず終了する
        //      ・[一致する行なし]
        //        ・以降の処理を実施せず終了する
        //
        //    ・VehicleConfigへの設定
        //      取得した値をVehicleConfigへ設定する。
        //
        //        ・「ACCESSORY_MODEL_NUMBER」設定
        //          使用API:VehicleConfigManager.getInstance().setString(key="ACCESSORY_MODEL_NUMBER")
        //
        //        ・「DEADRECKONING.ROLL」設定
        //          使用API:VehicleConfigManager.getInstance().setByteArray(key="DEADRECKONING.ROLL")
        //
        //        ・「DEADRECKONING.PITCH」設定
        //          使用API:VehicleConfigManager.getInstance().setByteArray(key="DEADRECKONING.PITCH")
        //
        //        ・「DEADRECKONING.YAW」設定
        //          使用API:VehicleConfigManager.getInstance().setByteArray(key="DEADRECKONING.YAW")
        //
        //      ・[設定失敗時]
        //        ・以降の処理を実施せず終了する
        bret = updateMeConfigMain(strModelCode);
        if (!bret) {
            ret = false;
            ComUtil.outputDebug("updateMeConfigMain() failed");
            return ret;
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        VehicleModel定義ファイル情報のVehicleConfig設定
        @param      vehicleLine     VehicleLine
        @param      model           MODEL
        @return     処理結果(true:正常終了 false:エラー終了)
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    @SuppressWarnings("RedundantSuppression")
    private boolean updateMeConfigVM(byte vehicleLine, byte pnet_vehicleLine, @SuppressWarnings("SameParameterValue") String model) {
        boolean ret = false;   //戻り値
        int     retCode;       //設定結果

        //◇VehicleModel定義ファイル情報のVehicleConfig設定
        //  上記「◇VEHICLE_LINE取得」で取得したVEHICLE_LINEを元に
        //  VehicleModel定義ファイルから下記対象項目の情報を抽出しVehicleConfigに設定する。
        //  また、VEHICLE_MODELのGEN1用,GEN2用については上記「◇MODEL取得」で取得したMODELにより選択する。
        //
        //  ◇対象項目
        //    ・「CAN_ARCHI」
        //    ・「VEHICLE_MODEL」
        //
        //  ◇VehicleModel定義ファイル仕様
        //    ◇格納パス
        //      /vendor/etc/Diag/ME_CONFIG_VM.csv
        //
        //    ◇要素内容
        //      列左から以下の内容
        //      ・VEHICLE_LINE     ※検索キー
        //      ・車種文字列       ※どの車種かを示すコメント。処理では使用しない
        //      ・CAN_ARCHI
        //      ・VEHICLE_MODEL(GEN1用)
        //      ・VEHICLE_MODEL(GEN2用)
        //
        //      【特記事項】
        //       ・数値文字列は全て10進文字列で格納される
        //
        //  ◇詳細処理内容
        //    ・VehicleModel定義ファイル有無チェック
        File file = new File(VEHICLE_MODEL_PATH);
        boolean fileRet = file.exists();
        if (!fileRet) {
            //      ・[ファイル無しの場合]
            //        ・以降の処理を実施せず終了する
            ComUtil.outputDebug(VEHICLE_MODEL_PATH + " is none");
            //noinspection ConstantConditions
            return ret;
        }

        FileReader fileReader;
        BufferedReader bufferReader = null;
        boolean errCsvValflg = false; //CSVデータの数値変換でのException時のエラーログ削減用
        boolean hitflg = false;       //一致レコード有無
        try {
            //    ・VehicleModel定義ファイルからの情報取得
            //      VEHICLE_LINEをキーに行単位で検索し、最初に一致した行を該当情報とする。
            fileReader = new FileReader(file);
            bufferReader = new BufferedReader(fileReader);

            String line;
            String   procVehicleLineStr = "";
            byte     procVehicleLine    = 0x00;
            while ((line = bufferReader.readLine()) != null) {
                String[] csvdataStr = line.split(",", 0);
                if (csvdataStr.length < VEHICLE_MODEL_CSV_DATA_NUM) {
                    //レコード内のデータ数が不足(フォーマット不正)している場合は読み飛ばす
                    continue;
                }
                
                if( !csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_LINE].equals(ME_CONFIG_DEFAULT) ){
                    //     ※VEHICLE_MODELが"DEFAULT"の場合は、このカッコ内の処理を実行せず「一致した」と判断する。
                    //     ※VEHICLE_LINEが"0"の場合、PNetにて判断する。
                    if( csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_LINE].equals("0") ){
                        procVehicleLineStr = csvdataStr[VEHICLE_MODEL_CSV_PNET_VEHICLE_LINE];
                        procVehicleLine    = pnet_vehicleLine;
                    } else {
                        procVehicleLineStr = csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_LINE];
                        procVehicleLine    = vehicleLine;
                    }

                    //読み込みデータチェック
                    try {
                        if (Byte.parseByte(procVehicleLineStr) != procVehicleLine) {
                            //VEHICLE_LINEが不一致
                            continue;
                        }
                    } catch (NumberFormatException e) {
                        //VEHICLE_LINEの読み込み値がByte変換できなかった場合は
                        //Byte値であるVEHICLE_LINEとは一致しないので読み飛ばす
                        //複数データでHITする可能性があるのでここではエラーログ出力せず、ファイル読み込み後に一度だけエラーログ出力
                        errCsvValflg = true;
                        continue;
                    }
                }
                
                //    ・VehicleConfigへの設定
                PROCESSSET:
                //noinspection RedundantSuppression,RedundantSuppression
                {
                    hitflg = true;

                    //      ・「VEHICLE_MODEL」設定
                    //        MODELの値によりVehicleModel定義ファイルの該当要素の情報を設定する
                    //          使用API:VehicleConfigManager.getInstance().setString(key="VEHICLE_MODEL")
                    //
                    //        ・[MODEL = GEN1]
                    //          ・VEHICLE_MODEL(GEN1用)を文字列設定
                    //        ・[MODEL = GEN2]
                    //          ・VEHICLE_MODEL(GEN2用)を文字列設定
                    //        ・[その他]
                    //          ・デフォルト値"-"を設定
                    //          ・以降の処理を実施せず終了する
                    String vehicleModel;
                    boolean modelErrFlg = false;
                    switch (model) {
                        case MODEL_SW_GEN1:
                            vehicleModel = csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN1];
                            break;
                        case MODEL_SW_GEN2:
                            vehicleModel = csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN2];
                            break;
                        case MODEL_SW_GEN3:
                            vehicleModel = csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN3];
                            break;
                        case MODEL_SW_GEN4:
                            vehicleModel = csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN4];
                            break;
                        case MODEL_SW_GEN5:
                            vehicleModel = csvdataStr[VEHICLE_MODEL_CSV_VEHICLE_MODEL_GEN5];
                            break;
                        default:
                            //呼び出し元でパラメーターチェック済みの為、通ることはない。
                            ComUtil.outputDebug("model error:" + model);
                            vehicleModel = VEHICLE_MODEL_INVALID;
                            modelErrFlg = true;
                            break;
                    }
                    retCode = VehicleConfigManager.getInstance().setString(MECONFIG_KEY_VEHICLE_MODEL, vehicleModel);
                    ComUtil.outputDebug("setString[key = " + MECONFIG_KEY_VEHICLE_MODEL
                            + "][str = " + vehicleModel + "][retCode = " + retCode + "]");
                    //noinspection deprecation
                    if (retCode == VehicleConfigManager.ERR_FAILED) {
                        //        ・[設定失敗時]
                        //          ・以降の処理を実施せず終了する
                        ComUtil.outputDebug("setString error");
                        break PROCESSSET; //File.close()後に処理終了
                    }
                    if (modelErrFlg) {
                        //MODELが、[その他]の場合は、以降の処理を実施せず終了する
                        break PROCESSSET; //File.close()後に処理終了
                    }

                    //      ・「CAN_ARCHI」設定
                    //        VehicleModel定義ファイルの取得文字列を数値変換して設定する。
                    //        使用API:VehicleConfigManager.getInstance().setByte(key="CAN_ARCHI")
                    //
                    //        ・[取得文字列 = "AtlLo"]
                    //          ・0x00を設定
                    //        ・[取得文字列 = "AtlMi"]
                    //          ・0x01を設定
                    //        ・[取得文字列 = "AtlHi"]
                    //           ・0x02を設定
                    //        ・[その他]
                    //          ・以降の処理を実施せず終了する
                    byte canArchi;
                    //noinspection RedundantSuppression
                    switch (csvdataStr[VEHICLE_MODEL_CSV_CAN_ARCHI]) {
                        case "AtlLo":
                            //noinspection ConstantConditions
                            canArchi = CAN_ARCHI_ATL_LO;
                            break;
                        case "AtlMi":
                            canArchi = CAN_ARCHI_ATL_MI;
                            break;
                        case "AtlHi":
                            canArchi = CAN_ARCHI_ATL_HI;
                            break;
                        case "Pnet":
                            canArchi = CAN_ARCHI_PNET;
                            break;
                        case "CUSW":
                            canArchi = CAN_ARCHI_CUSW;
                            break;
                        case "N/A":
                            canArchi = CAN_ARCHI_NA;
                            break;
                        default:
                            ComUtil.outputDebug("CAN_ARCHI error.str:" + csvdataStr[VEHICLE_MODEL_CSV_CAN_ARCHI]);
                            break PROCESSSET; //File.close()後に処理終了
                    }

                    retCode = VehicleConfigManager.getInstance().setByte(
                            MECONFIG_KEY_CAN_ARCHI, canArchi);
                    ComUtil.outputDebug("setByte[key = " + MECONFIG_KEY_CAN_ARCHI
                            + "][value = 0x" + String.format("%02x", Byte.toUnsignedInt(canArchi))
                            + "][retCode = " + retCode + "]");
                    //noinspection deprecation
                    if (retCode == VehicleConfigManager.ERR_FAILED) {
                        //        ・[設定失敗時]
                        //          ・以降の処理を実施せず終了する
                        ComUtil.outputDebug("setByte error");
                        //noinspection UnnecessaryBreak
                        break PROCESSSET; //File.close()後に処理終了
                    }
                    
                    // CAN_ARCHIがPnetかどうかをDiagService内で覚える。
                    if(canArchi == CAN_ARCHI_PNET){
                        ComResidentDataInfo.getInstance().setVcCanArchiPnet(true);
                    } else {
                        ComResidentDataInfo.getInstance().setVcCanArchiPnet(false);
                    }
                    
                    //一致するレコードが見つかって、VehicleConfigManagerへの設定が正常に完了した場合のみ戻り値にtrueを設定
                    ret = true;
                } //PROCESSSET
                break;
            }
            if (errCsvValflg) {
                ComUtil.outputDebug("csv val error");
            }
            if (!hitflg) {
                //      ・[一致する行なし]
                //        ・「VEHICLE_MODEL」にデフォルト値"-"を設定する
                //           使用API:VehicleConfigManager.getInstance().setString(key="VEHICLE_MODEL")
                //        ・以降の処理を実施せず終了する
                ComUtil.outputDebug("no mutch date error");
                retCode = VehicleConfigManager.getInstance().setString(
                        MECONFIG_KEY_VEHICLE_MODEL, VEHICLE_MODEL_INVALID);
                ComUtil.outputDebug("setString[key = " + MECONFIG_KEY_VEHICLE_MODEL
                        + "][str = " + VEHICLE_MODEL_INVALID + "][retCode = " + retCode + "]");

                //以降の処理はFile.close()なので処理継続して終了する。
            }

        //      ・[ファイル操作などシステムエラー]
        //        ・以降の処理を実施せず終了する
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            ComUtil.outputDebug("FileNotFoundException");
        } catch (IOException e) {
            e.printStackTrace();
            ComUtil.outputDebug("IOException");
        } finally {
            if (bufferReader != null) {
                try {
                    bufferReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("IOException(bufferReader.close())");
                    ret = false;
                }
            }
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        分解検索
        @param      int comp         : 比較先Intパラメータ
        @param      String separator : 分離指定文字列
        @param      String data      : 分離前文字列
        @return     boolean (true : 見つかった, false ： 見つからなかった)
        @note
        @history        Date            Name            Note
                        2021/01/20      K.Matsuo
    */
    public boolean compSeparationData(int comp, String separator, String data) {
        boolean result = false;
        
        String[] sepList = data.split(separator);
        int i;
        for (i = 0; i < sepList.length; i++) {
            try {
                if ((sepList[i].equals("-"))
                        || (Integer.parseInt(sepList[i]) == comp)) {
                    //"-"の場合は無条件で一致すると判断する
                    //"-"以外で一致する情報が見つかった
                    result = true;
                    break;
                }
            } catch (NumberFormatException e) {
                //エラー発生時に、エラーとなった文字列を出力する。
                ComUtil.outputDebug("Error [" + sepList[i] + "]");
            }
        }
        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        HWID取得
        @param      -
        @return     HWID(エラー時は、HWID_INVALID)
        @note
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    public int getHwID(String path) {
        //◇HWID取得
        //  HWIDをHU内のhwidファイルから取得する。
        //
        //  ◇hwidファイル仕様
        //    ◇格納パス
        //      ファイルパス：/sys/devices/sysc
        //      ファイル名：hwid
        //    ◇フォーマット
        //      16進数の文字列で記載されている。
        //      16進数に関係のない文字列が含まれることもあるが、除去して変換することとする。
        //
        //      （例）
        //        ・ファイル内の内容：文字列"0x01"
        //          HWID=0x01とする
        //        ・ファイル内の内容：文字列"0x0F"
        //          HWID=0x0Fとする
        //        ・ファイル内の内容：文字列"0x0f"
        //          HWID=0x0Fとする
        //
        //  ◇詳細処理内容
        int hwID = HWID_INVALID;
        InputStream input = null; //入力ストリーム
        byte[] readBuff = new byte[HWID_READ_MAX_SIZE];

        //    ・データ取得
        PROCESSBLOCK:
        {
            //      ・ファイルオープン(InputStream new)
            //        ファイルパス：/sys/devices/sysc
            //        ファイル名：hwid
            File file = new File(path);
            try {
                input = new FileInputStream(file);
            } catch (FileNotFoundException e) {
                //      ・[ファイルオープン失敗時]
                //        ・以降の処理を実施せず終了する
                e.printStackTrace();
                ComUtil.outputDebug("Error new FileInputStream");
                break PROCESSBLOCK;
            }

            int ret; //読み込みサイズ
            StringBuilder stringBuilder = new StringBuilder();

            //      ・ファイルリード(read)
            try {
                while ((ret = input.read(readBuff, 0, HWID_READ_MAX_SIZE)) != -1) {
                    String string = new String(readBuff, 0, ret);
                    stringBuilder.append(string);
                }
            } catch (IOException e) {
                e.printStackTrace();
                //      ・[ファイルリード失敗時]
                //        ・以降の処理を実施せず終了する
                ComUtil.outputDebug("file read error");
                break PROCESSBLOCK;
            }

            if (stringBuilder.length() == 0) {
                //      ・[取得データサイズ=0]
                //        ・以降の処理を実施せず終了する
                ComUtil.outputDebug("error read size:" + stringBuilder.length());
                break PROCESSBLOCK;
            }
            //    ・データ変換
            String hwIdStr = stringBuilder.toString();
            ComUtil.outputDebug(path + "(read) = " + hwIdStr);

            //      ・16進数に関係のない文字列の除去
            hwIdStr = hwIdStr.replaceAll("[^0-9A-Fa-f]", "");

            //      ・文字列→数値変換(16進数)
            try {
                hwID = Integer.parseInt(hwIdStr,16);
            } catch (NumberFormatException e) {
                e.printStackTrace();
                ComUtil.outputDebug("NumberFormatException(parseInt)");
                //noinspection UnnecessaryBreak
                break PROCESSBLOCK;
            }
        } //PROCESSBLOCK

        if (input != null) {
            try {
                input.close();
            } catch (IOException e) {
                e.printStackTrace();
                ComUtil.outputDebug("IOException(close)");
                hwID = HWID_INVALID;
            }
        }

        return hwID;
    }

    // -------------------------------------------------------------------------
    /*!
        ME_Config定義ファイル情報のVehicleConfig設定
        @param      modelCode       MODEL_CODE
        @return     処理結果(true:正常終了 false:エラー終了)
        @note
        @history        Date            Name            Note
                        2021/xx/xx      K.Matsuo
    */
    @SuppressWarnings("RedundantSuppression")
    private boolean updateMeConfigMain(String modelCode) {
        boolean ret     = false; //戻り値
        int     retCode;         //設定結果
        
        
        //◇ME_Config定義ファイル情報のVehicleConfig設定
        //  MODEL_CODEを元に
        //  ME_Config定義ファイルから下記対象項目の情報を抽出しVehicleConfigに設定する。
        //
        //  ◇設定対象項目
        //    ・「ACCESSORY_MODEL_NUMBER」
        //    ・「DEADRECKONING.ROLL」 ※配列データ(3要素)
        //    ・「DEADRECKONING.PITCH」※配列データ(3要素)
        //    ・「DEADRECKONING.YAW」  ※配列データ(3要素)
        //
        //  ◇ME_Config定義ファイル仕様
        //    ◇格納パス
        //      /vendor/etc/Diag/ME_CONFIG.csv
        //
        //    ◇要素内容
        //      列左から以下の内容
        //      ・HWID             ※検索キー
        //      ・VEHICLE_LINE     ※検索キー
        //      ・ACCESSORY_MODEL_NUMBER
        //      ・DEADRECKONING.ROLLの配列[0]に設定する文字列
        //      ・DEADRECKONING.ROLLの配列[1]に設定する文字列
        //      ・DEADRECKONING.ROLLの配列[2]に設定する文字列
        //      ・DEADRECKONING.PITCHの配列[0]に設定する文字列
        //      ・DEADRECKONING.PITCHの配列[1]に設定する文字列
        //      ・DEADRECKONING.PITCHの配列[2]に設定する文字列
        //      ・DEADRECKONING.YAWの配列[0]に設定する文字列
        //      ・DEADRECKONING.YAWの配列[1]に設定する文字列
        //      ・DEADRECKONING.YAWの配列[2]に設定する文字列
        //
        //      【特記事項】
        //        ・数値文字列は全て10進文字列で格納される。
        //        ・VEHICLE_LINEについて
        //          ・"-"はワイルドカードとし全て一致とみなす。
        //          ・"/"区切りでの複数格納を可能としている。
        //            一つでも一致するものは一致とみなす。
        //            (例)格納文字列"106/93/99"の場合
        //              VEHICLE_LINEが"106"の場合一致
        //
        //  ◇詳細処理内容
        //    ・ME_Config定義ファイル有無チェック
        File file = new File(MECONFIG_PATH);
        boolean fileRet = file.exists();
        if (!fileRet) {
            //      ・[ファイル無しの場合]
            //        ・以降の処理を実施せず終了する
            ComUtil.outputDebug(MECONFIG_PATH + " is none");
            //noinspection ConstantConditions
            return ret;
        }

        FileReader fileReader;
        BufferedReader bufferReader = null;
        boolean errCsvValflg = false; //CSVデータの数値変換でのException時のエラーログ削減用
        try {
            //    ・ME_Config定義ファイルからの情報取得
            //      MODEL_CODEをキーに行単位で検索し、最初に両方が一致した行を該当情報とする。

            //      ・[一致する行なし]
            //        ・以降の処理を実施せず終了する
            //      ->File.close()のみ行ってから処理終了する。
            fileReader = new FileReader(file);
            bufferReader = new BufferedReader(fileReader);

            String line;
            String csvModelCode = "";
            while ((line = bufferReader.readLine()) != null) {
                String[] csvdataStr = line.split(",", 0);
                if (csvdataStr.length < MECONFIG_CSV_DATA_NUM) {
                    //レコード内のデータ数が不足(フォーマット不正)している場合は読み飛ばす
                    continue;
                }
                //読み込みデータチェック
                //      ※MODEL_CODEが"/"区切りで複数格納されてる場合は全て比較し一つでも一致すれば一致とみなす。
                csvModelCode = csvdataStr[MECONFIG_CSV_MODEL_CODE];
                String[] modelCodeList = csvModelCode.split("/");
                int i;
                for (i = 0; i < modelCodeList.length; i++) {
                    if((modelCodeList[i].equals(modelCode)) || (modelCodeList[i].equals(ME_CONFIG_DEFAULT))) {
                        //一致するModelCode もしくはDEFAULT行が見つかった
                        break;
                    }
                }
                if (i >= modelCodeList.length) {
                    //一致するMODEL_CODEが見つからなかった場合
                    continue;
                }

                PROCESSSET:
                {
                    //    ・VehicleConfigへの設定
                    final byte[] setDeadreckoningRoll = new byte[MECONFIG_CSV_DEADRECKONING_ROLL_NUM];
                    final byte[] setDeadreckoningPitch = new byte[MECONFIG_CSV_DEADRECKONING_PITCH_NUM];
                    final byte[] setDeadreckoningYaw = new byte[MECONFIG_CSV_DEADRECKONING_YAW_NUM];
                    try {
                        for (i = 0; i < MECONFIG_CSV_DEADRECKONING_ROLL_NUM; i++) {
                            setDeadreckoningRoll[i] = (byte)Integer.parseInt(csvdataStr[MECONFIG_CSV_DEADRECKONING_ROLL + i]);
                        }
                        for (i = 0; i < MECONFIG_CSV_DEADRECKONING_PITCH_NUM; i++) {
                            setDeadreckoningPitch[i] = (byte)Integer.parseInt(csvdataStr[MECONFIG_CSV_DEADRECKONING_PITCH + i]);
                        }
                        for (i = 0; i < MECONFIG_CSV_DEADRECKONING_YAW_NUM; i++) {
                            setDeadreckoningYaw[i] = (byte)Integer.parseInt(csvdataStr[MECONFIG_CSV_DEADRECKONING_YAW + i]);
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("NumberFormatException(parseInt)");
                        break PROCESSSET; //File.close()後に処理終了
                    }
                    
                    //      取得した値をVehicleConfigへ設定する。
                    //
                    //        ・「ACCESSORY_MODEL_NUMBER」設定
                    //          使用API:VehicleConfigManager.getInstance().setString(key="ACCESSORY_MODEL_NUMBER")
                    retCode = VehicleConfigManager.getInstance().setString(
                            MECONFIG_KEY_ACCESSORY_MODEL_NUMBER, csvdataStr[MECONFIG_CSV_ACCESSORY_MODEL_NUMBER]);
                    ComUtil.outputDebug("setString[key = " + MECONFIG_KEY_ACCESSORY_MODEL_NUMBER
                            + "][str = " + csvdataStr[MECONFIG_CSV_ACCESSORY_MODEL_NUMBER] + "][retCode = "
                            + retCode + "]");
                    //noinspection deprecation
                    if (retCode == VehicleConfigManager.ERR_FAILED) {
                        //      ・[設定失敗時]
                        //        ・以降の処理を実施せず終了する
                        ComUtil.outputDebug("setString error");
                        break PROCESSSET; //File.close()後に処理終了
                    }

                    //        ・「DEADRECKONING.ROLL」設定
                    //          使用API:VehicleConfigManager.getInstance().setByteArray(key="DEADRECKONING.ROLL")
                    retCode = VehicleConfigManager.getInstance().setByteArray(
                            MECONFIG_KEY_DEADRECKONING_ROLL, setDeadreckoningRoll);
                    ComUtil.outputDebug("setByteArray[key = " + MECONFIG_KEY_DEADRECKONING_ROLL
                            + "][retCode = " + retCode + "][value = ");
                    ComUtil.outputDebugHexDump(setDeadreckoningRoll, setDeadreckoningRoll.length);
                    //noinspection deprecation
                    if (retCode == VehicleConfigManager.ERR_FAILED) {
                        //      ・[設定失敗時]
                        //        ・以降の処理を実施せず終了する
                        ComUtil.outputDebug("setByteArray error");
                        break PROCESSSET; //File.close()後に処理終了
                    }

                    //        ・「DEADRECKONING.PITCH」設定
                    //          使用API:VehicleConfigManager.getInstance().setByteArray(key="DEADRECKONING.PITCH")
                    retCode = VehicleConfigManager.getInstance().setByteArray(
                            MECONFIG_KEY_DEADRECKONING_PITCH, setDeadreckoningPitch);
                    ComUtil.outputDebug("setByteArray[key = " + MECONFIG_KEY_DEADRECKONING_PITCH
                            + "][retCode = " + retCode + "][value = ");
                    ComUtil.outputDebugHexDump(setDeadreckoningPitch, setDeadreckoningPitch.length);
                    //noinspection deprecation
                    if (retCode == VehicleConfigManager.ERR_FAILED) {
                        //      ・[設定失敗時]
                        //        ・以降の処理を実施せず終了する
                        ComUtil.outputDebug("setByteArray error");
                        break PROCESSSET; //File.close()後に処理終了
                    }

                    //        ・「DEADRECKONING.YAW」設定
                    //          使用API:VehicleConfigManager.getInstance().setByteArray(key="DEADRECKONING.YAW")
                    retCode = VehicleConfigManager.getInstance().setByteArray(
                            MECONFIG_KEY_DEADRECKONING_YAW, setDeadreckoningYaw);
                    ComUtil.outputDebug("setByteArray[key = " + MECONFIG_KEY_DEADRECKONING_YAW
                            + "][retCode = " + retCode + "][value = ");
                    ComUtil.outputDebugHexDump(setDeadreckoningYaw, setDeadreckoningYaw.length);
                    //noinspection deprecation
                    if (retCode == VehicleConfigManager.ERR_FAILED) {
                        //      ・[設定失敗時]
                        //        ・以降の処理を実施せず終了する
                        ComUtil.outputDebug("setByteArray error");
                        //noinspection UnnecessaryBreak
                        break PROCESSSET; //File.close()後に処理終了
                    }
                    //一致するレコードが見つかって、VehicleConfigManagerへの設定が正常に完了した場合のみ戻り値にtrueを設定
                    ret = true;
                } //PROCESSSET
                break;
            }
            if (errCsvValflg) {
                ComUtil.outputDebug("csv val error");
            }

        //      ・[ファイル操作などシステムエラー]
        //        ・以降の処理を実施せず終了する
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            ComUtil.outputDebug("FileNotFoundException");
        } catch (IOException e) {
            e.printStackTrace();
            ComUtil.outputDebug("IOException");
        } finally {
            if (bufferReader != null) {
                try {
                    bufferReader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("IOException(bufferReader.close())");
                    ret = false;
                }
            }
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        HWID 更新処理
        @param             key          :指定key
        @param             hwID         :書込みデータ
        @return              -
        @note                -
        @history        Date            Name            Note
                        2020/08/04      K.Matsuo
    */
    @SuppressWarnings("checkstyle:WhitespaceAround")
    public void updateHwid(int newHWID) {
        int  retCode = 0;                //設定結果
        VCInt vcInt = new VCInt();    //取得情報
        String key = HWID_KEY;
        
        // HWID取得        
        retCode = VehicleConfigManager.getInstance().getInt(key, vcInt);

        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("Error getInt():" + key);
        } else {
            // 現在データと更新予定データを比較
            int currentHWID = vcInt.value;
            ComUtil.outputDebug("getInt [key=" + key + "] currentHWID = " + currentHWID + ", newHWID = " + newHWID);

            if (currentHWID != newHWID) {
                // 値が異なるので更新する。
                retCode = VehicleConfigManager.getInstance().setInt(key, newHWID);
                ComUtil.outputDebug("setInt[key = " + key + "], newHWID = " + newHWID);
                if (VehicleConfigManager.ERR_FAILED == retCode) {
                    ComUtil.outputDebug("Error setInt:" + key);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        VehicleConfig Byte取得処理(Byte用)
        @param             key          :指定key
        @return            byte         :正常(取得値), 異常(-1)
        @note                -
        @history        Date            Name            Note
                        2022/09/08      K.Matsuo
    */
    private byte vcGetByte(String key) {
        byte retByte = -1;                //戻り値
        int  retCode;                     //VC実行結果
        VCByte vcByte = new VCByte();     //取得情報

        //【処理内容】
        //・VehicleConfig データ取得←→VehicleConfigManager
        //    int getByte(String key, byte value)
        //VehicleConfig取得(Key)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByte(key, vcByte);

        if (retCode == VehicleConfigManager.ERR_FAILED) {
            ComUtil.outputDebug("Error getByte:" + key);
        } else {
            //・取得値を戻り値変数に設定
            retByte = vcByte.value;
        }
        ComUtil.outputDebug("Key ["+ key + "], data [" + retByte + "]");
        return retByte;
    }


}
