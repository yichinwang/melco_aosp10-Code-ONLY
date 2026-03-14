/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.ArrayList;
import java.util.List;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** DiagService_ComInfoクラス
 * <p></p>
 *    note    DiagService共通の情報を管理する
 *            (共通インスタンスクラス)
 *            Diagコマンド情報やSession情報等を管理する.
 */

@SuppressWarnings({"UnusedAssignment", "unused", "ConstantConditions"})       //初期値の明示化, 将来拡張用
public class ComDiagCmdInfo {
    // *****************************************************************************
    // 定数定義
    //Diagコマンド種別
    public enum EDiagCmdType {
        //仮定義(サンプル＠正式対応時削除)
        CMD_221234,
        CMD_2E1234,

        //Session
        CMD_1001,              // Diagnostic Session Control:Default    ($10 01)
        CMD_1003,                // Diagnostic Session Control:ExtendedDiagnostic($10 03)
        CMD_1040,                // Diagnostic Session Control:VehicleManufacturerEndOfLine($10 40)
        //VehicleConfig
        CMD_22280D,            // Read - Market Selection Configuration($22 280D)
        CMD_2E280D,            // Write - Market Selection Configuration($2E 280D)
        CMD_22280E,            // Read - Splash Screen($22 280E)
        CMD_2E280E,            // Write - Splash Screen($2E 280E)
        CMD_222952,            // Read - Build & Type($22 2952)
        CMD_2E2023,            // Variant Coding:Write - PROXI Data($2E 2023)
        CMD_222829,            // Read - GPS/Compass Bus Status($22 2829)
        CMD_2E2829,            // Write - GPS/Compass Bus Status($2E 2829)
        CMD_22F180,            // Read - BootSoftwareIdentification ($22 F180)
        CMD_22F181,            // Read - ApplicationSoftwareIdentification ($22 F181)
        CMD_22F182,            // Read - ApplicationDataIdentification ($22 F182)
        CMD_22F194,            // Read - Supplier Manufacturer ECUSoftware Part Number($22 F194)
        CMD_22F195,            // Read - Supplier Manufacturer ECUSoftware Version Number($22 F195)
        CMD_22F1A0,            // Read - IdentificationCode($22 F1A0)
        CMD_111F,              // EOL Reset($111F)
        CMD_22F187,            // Read - PartsNumber(Codep_ECU_PN) ($22 F187)
        CMD_22F188,            // Read - PartsNumber(Codep_SW_PN) ($22 F188)
        CMD_22F132,            // Read - PartsNumber(EBOM_ECU_PN) ($22 F132)
        CMD_22F122,            // Read - PartsNumber(EBOM_SW_PN) ($22 F122)
        CMD_22280B,            // Read - Software Change Level SCL/Part Change Level PCL/Sales Code Configuration ($22 280B)
        CMD_22500B,            // Read - In Motion Menu Control($22 500B)
        CMD_227000,            // Read - Startup Animation Selection ($22 7000)
        CMD_2E7000,            // Write - Startup Animation Selection ($2E 7000)
        //Camera
        CMD_22283F,            // Engineering Parameters:Read - Camera Level Brightness($22 283F)
        CMD_2E283F,            // Engineering Parameters:Write - Camera Level Brightness($2E 283F)
        CMD_2F510003,            // IO-Control:Control - Video Input settings($2F 5100 03)
        CMD_2F510000,            // IO-Control:Return Control - Video Input settings($2F 5100 00)
        CMD_31010312,            // Routine Control:Start - AV Signal Detection($31 01 0312)
        CMD_31020312,            // Routine Control:Stop - AV Signal Detection($31 02 0312)
        CMD_31030312,            // Routine Control:Request Results - AV Signal Detection($31 03 0312)
        //Radio_$22
        CMD_221803,            // Read - Tuner Signal Strength($22 1803)
        CMD_221806,            // Read - Current Frequency Settings($22 1806)
        CMD_221808,            // Read - FM2 Signal Strength($22 1808)
        CMD_22500A,            // Read - Mode Selection($22 500A)
        CMD_222900,            // Read - Radio Historical Data($22 2900)
        CMD_225009,            // Read - Frequency Step Selection($22 5009)
        CMD_225008,            // Read - Seek Status($22 5008)
        CMD_2218A5,            // Read - Signal Strength Tuner DAB($22 18A5)
        CMD_2218A7,            // Read - Current Frequency Setting Tuner FM2($22 18A7)
        CMD_2218A8,            // Read - Current Frequency Settings Tuner DAB($22 18A8)
        CMD_222840,            // Read - X65 Antenna Status Diagnostics($22 2840)
        CMD_222841,            // Read - X65 Signal Quality Diagnostics($22 2841)
        CMD_222842,            // Read - X65 Overlay Signal Quality Diagnostics($22 2842)
        CMD_222843,            // Read - X65 Module Version($22 2843)
        CMD_222844,            // Read - X65 Subscription Status($22 2844)
        CMD_22500C,            // Read - SDAR Station Selection($22 500C)
        CMD_222846,            // Read - X65 Package Indication Validate($22 2846)
        CMD_222847,            // Read - X65 Package Indication Query($22 2847)
        CMD_222848,            // Read - X65 Package Indication Select($22 2848)
        CMD_222951,            // Read - SoftwareInventory($22 2951)
        CMD_22FFA0,            // Read - Automatic update status($22 FFA0)
        CMD_22FF23,            // Read - GNSS FW Version($22 FF23)
        //Radio_$2E
        CMD_2EFFA0,            // Write - Automatic update status($2E FFA0)
        CMD_2E2847,            // Write - X65 Package Indication Query($2E 2847)
        //Radio_$2F
        CMD_2F500803,            // IO-Control:Control - Seek Status($2F 5008 03)
        CMD_2F500800,            // IO-Control:Return Control - Seek Status($2F 5008 00)
        CMD_2F500903,            // IO-Control:Control - Frequency Step Selection($2F 5009 03)
        CMD_2F500900,            // IO-Control:Return Control - Frequency Step Selection($2F 5009 00)
        CMD_2F500A03,            // IO-Control:Control - Mode Selection($2F 500A 03)
        CMD_2F500A00,            // IO-Control:Return Control - Mode Selection($2F 500A 00)
        CMD_2F500E03,            // IO-Control:Control - Seek Status Tuner AM/FM($2F 500E 03)
        CMD_2F500E00,            // IO-Control:Return Control - Seek Status Tuner AM/FM($2F 500E 00)
        CMD_2F501003,            // IO-Control:Control - Frequency Step Selection Tuner AM/FM($2F 5010 03)
        CMD_2F501000,            // IO-Control:Return Control - Frequency Step Selection Tuner AM/FM($2F 5010 00)
        CMD_2F500F03,            // IO-Control:Control - Seek Status Tuner DAB($2F 500F 03)
        CMD_2F500F00,            // IO-Control:Return Control - Seek Status Tuner DAB($2F 500F 00)
        CMD_2F501203,            // IO-Control:Control - Frequency Step Selection Tuner DAB($2F 5012 03)
        CMD_2F501200,            // IO-Control:Return Control - Frequency Step Selection Tuner DAB($2F 5012 00)
        CMD_2F501103,            // IO-Control:Control - Frequency Step Selection Tuner FM2 ($2F 5011 03)
        CMD_2F501100,            // IO-Control:Return Control - Frequency Step Selection Tuner FM2($2F 5011 00)
        CMD_2F500C03,            // IO-Control:Cotrol - SDAR Station Selection($2F 500C 03)
        CMD_2F500C00,            // IO-Control:Return Cotrol - SDAR Station Selection($2F 500C 00)
        CMD_2F500B03,            // IO-Control:Control - In Motion Menu Control($2F 500B 03)
        CMD_2F500B00,            // IO-Control:Return Control - In Motion Menu Control($2F 500B 00)
        //Radio_$31
        CMD_31010309,            // Routine Control:Start - Disable User Inputs($31 01 0309)
        CMD_31030309,            // Routine Control:RequestResults - X65 MPFA Select Routine($31 03 0309)
        CMD_31010307,            // Routine Control:Start - X65 MPFA Validate Routine($31 01 0307)
        CMD_31030307,            // Routine Control:RequestResults - X65 MPFA Validate Routine($31 03 0307)
        CMD_31020307,            // Routine Control:Stop - X65 MPFA Validate Routine($31 02 0307)
        CMD_31020309,            // Routine Control:Stop - X65 MPFA Select Routine($31 02 0309)
        CMD_31010301,            // Routine Control:Reset Parameter to Default($31 01 0301)
        //Media_Phone
        CMD_222903,            // Read - Bluetooth Disconnections Counter($22 2903)
        CMD_222905,            // Read - Bluetooth last pairing status($22 2905)
        CMD_222953,            // Read - Phone book mSize($22 2953)
        CMD_222A00,            // Read - Bluetooth MAC Address ($22 2A00)
        CMD_222901,            // Read - External Source Historical Data($22 2901)
        CMD_222902,            // Read - Bluetooth Historical Data($22 2902)
        //標準API（Locale)
        CMD_222921,            // Read - Available Languages($22 2921)
        CMD_222922,            // Read - Current Language($22 2922)
        //標準API(LocationManager)
        CMD_222812,            // Read - GPS Signal Data($22 2812)
        //DiagHMIApp
        CMD_2F500D03,            // IO-Control:Control - Screen Test Pattern($2F 500D 03)
        CMD_2F500D00,            // IO-Control:Return Control - Screen Test Pattern($2F 500D 00)
        CMD_31010302,            // Routine Control:Start - Disable User Inputs($31 01 0302)
        CMD_31010321,            // Routine Control:Start - Touch Screen Test($31 01 0321)
        CMD_31030321,            // Routine Control:Request Results - Touch Screen Test($31 03 0321)
        CMD_31010303,            // Routine Control: Start - Power Down($31 01 0303)
        //Securiry
        CMD_22FF01,             // Read - SSN(Security Serial Number)($22 FF01)
        CMD_22FF02,             // Read - SecurityKeyInstallStatus($22 FF02)
        CMD_22F111,             // Read - Public Certificates - Regional Support
        CMD_222975,             // Read - SSN(Security Serial Number)($22 2975)
        CMD_222965,             // Read - CSR Read($22 2965)
        // 2019.10.17 Y.Maki 追加
        //Security
        CMD_31010324,            // Routine Control:Start - Write Security key($31 01 0324)
        CMD_31030324,            // Routine Control:Request Results -Write Security key($31 03 0324)
        CMD_3101FFF1,            // Routine Control:Start - MELCO SPECIAL($31 01 FFF1)
        CMD_3101030A,            // Routine Control:Start - Clear Key Sense Pin($31 01 030A)
        CMD_2E2969,              // Write - ImportCertificates($2E $2969)
        CMD_22F1B6,              // Read - ECU Identity X.509 Certificate  ($22 $F1B6)
        // ECUSetting(Read/Write)
        CMD_22280C,              // Read - ECU Current Internal Settings($22 280C)
        CMD_2E280C,              // Write - ECU Current Internal Settings($2E 280C)
        // Navigation
        CMD_222A02,              // Read - Navigation SW release($22 2A02)
        CMD_222A03,              // Read - Navigation MAP version($22 2A03)
        CMD_22FF21,              // Read - Navigation MAP version($22 FF21)
        // FOTA
        CMD_22F1B9,              // Read - SCOMO - ID1
        CMD_22FFA1,              // Read - A/B sync information($22 FFA1)
        // 終端定義
        CMD_NONE
    }

    //Diag機能種別
    public enum EDiagFuncType {
        FUNC_BASE,
        FUNC_EXT1,
        FUNC_EXT2,
        FUNC_EXT3,
        FUNC_SESSION,

        FUNC_NONE
    }

    //PR応答
    //PR応答 SID格納インデックス
    public static final int DIAG_PRANS_SID_INDEX = (0);
    //PR応答 SIDマスク
    public static final int DIAG_PRANS_SID_MASK = (0x40);

    //NR応答
    //NR応答
    public static final int DIAG_NRANS = (0x7F);
    //General Reject
    //public static final int DIAG_NRANS_10 = (0x10);
    //Service not supported
    //public static final int DIAG_NRANS_11 = (0x11);
    //Subfunction not supported
    public static final int DIAG_NRANS_12 = (0x12);
    //Incorrect message length or invalid format
    public static final int DIAG_NRANS_13 = (0x13);
    //Response Too Long
    //public static final int DIAG_NRANS_14 = (0x14);
    //Busy Repeat Request
    public static final int DIAG_NRANS_21 = (0x21);
    //Conditions not correct
    public static final int DIAG_NRANS_22 = (0x22);
    //Reserved By Document
    //public static final int DIAG_NRANS_23 = (0x23);
    //Request sequence error
    public static final int DIAG_NRANS_24 = (0x24);
    //No Response From Subnet Component
    //public static final int DIAG_NRANS_25 = (0x25);
    //Failure Prevents Execution Of Requested Action
    //public static final int DIAG_NRANS_26 = (0x26);
    //Request out of range
    public static final int DIAG_NRANS_31 = (0x31);
    //Security access denied
    public static final int DIAG_NRANS_33 = (0x33);
    //Invalid key
    //public static final int DIAG_NRANS_35 = (0x35);
    //Exceed number of attempts
    //public static final int DIAG_NRANS_36 = (0x36);
    //Required time delay not expired
    //public static final int DIAG_NRANS_37 = (0x37);
    //Upload/download not accepted
    public static final int DIAG_NRANS_70 = (0x70);
    //Transfer mData suspended
    public static final int DIAG_NRANS_71 = (0x71);
    //General programming failure
    public static final int DIAG_NRANS_72 = (0x72);
    //Wrong block sequence counter
    public static final int DIAG_NRANS_73 = (0x73);
    //Request Correctly Received-Response Pending
    public static final int DIAG_NRANS_78 = (0x78);
    //Subfunction not supported in active session
    public static final int DIAG_NRANS_7E = (0x7E);
    //Service not supported in active session
    //public static final int DIAG_NRANS_7F = (0x7F);
    //Service not supported in active diagnostic mode
    public static final int DIAG_NRANS_80 = (0x80);
    //RPM too high
    //public static final int DIAG_NRANS_81 = (0x81);
    //RPM too low
    //public static final int DIAG_NRANS_82 = (0x82);
    //Engine is running
    //public static final int DIAG_NRANS_83 = (0x83);
    //Engine is not running
    //public static final int DIAG_NRANS_84 = (0x84);
    //Engine Run Time too low
    //public static final int DIAG_NRANS_85 = (0x85);
    //Temperature too high
    //public static final int DIAG_NRANS_86 = (0x86);
    //Temperature too low
    //public static final int DIAG_NRANS_87 = (0x87);
    //Vehicle speed too high
    //public static final int DIAG_NRANS_88 = (0x88);
    //Vehicle speed too low
    //public static final int DIAG_NRANS_89 = (0x89);
    //Throttle/pedal too high
    //public static final int DIAG_NRANS_8A = (0x8A);
    //Throttle/pedal too low
    //public static final int DIAG_NRANS_8B = (0x8B);
    //Transmission range not in neutral
    //public static final int DIAG_NRANS_8C = (0x8C);
    //Transmission range not in gear
    //public static final int DIAG_NRANS_8D = (0x8D);
    //Brake switch(es) not closed (brake pedal not pressed or not applied)
    //public static final int DIAG_NRANS_8F = (0x8F);
    //Shifter lever not in park
    //public static final int DIAG_NRANS_90 = (0x90);
    //Torque converter clutch locked
    //public static final int DIAG_NRANS_91 = (0x91);
    //Voltage too high
    public static final int DIAG_NRANS_92 = (0x92);
    //Voltage too low
    public static final int DIAG_NRANS_93 = (0x93);

    //セッション定義
    //Default Session
    public static final int DIAG_SESSION_TYPE_DEFAULT = (0x01);
    //Programming Session
    public static final int DIAG_SESSION_TYPE_PROGRAMMING = (0x02);
    //Extended Session
    public static final int DIAG_SESSION_TYPE_EXTENDED = (0x03);
    //VehicleManufacturerEndOfLine Session (FCA R1 Low仕様)
    public static final int DIAG_SESSION_TYPE_VEHICLE = (0x40);

    //Diagコマンド開始応答結果値
    public static final int DIAG_CMD_START_ANS_NG = (0x00);
    public static final int DIAG_CMD_START_ANS_OK = (0x01);

    //Diagコマンド開始応答結果値
    public static final int DIAG_ONRECEIVECMD_D201_ANS_NG = (0x00);
    public static final int DIAG_ONRECEIVECMD_D201_ANS_OK = (0x01);

    //Diagコマンド動作通知結果値
    public static final int DIAG_CMD_OPE_RESULT_NG = (0x00);
    public static final int DIAG_CMD_OPE_RESULT_OK = (0x01);

    //Diagコマンド終了応答結果値
    public static final int DIAG_CMD_END_ANS_NG = (0x00);
    public static final int DIAG_CMD_END_ANS_OK = (0x01);

    // *****************************************************************************
    // クラス定義
    //Diagコマンド情報
    public static class DiagCmdInfo {
        public EDiagCmdType mCmdType = EDiagCmdType.CMD_NONE;        //コマンド種別
        public EDiagFuncType mFuncType = EDiagFuncType.FUNC_NONE;        //機能種別
        public final List<Byte> mId = new ArrayList<>();                //コマンドID
        public final List<Byte> mData = new ArrayList<>();                //付加データ
        public int mRecDataMin = 0;                                //受信コマンド付加データ最小値
        public int mRecDataMax = 0;                                //受信コマンド付加データ最大値

        //コンストラクタ
        public DiagCmdInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mCmdType = EDiagCmdType.CMD_NONE;
            mFuncType = EDiagFuncType.FUNC_NONE;
            mId.clear();
            mData.clear();
            mRecDataMin = 0;
            mRecDataMax = 0;
        }

        //データ設定
        /**
         * variable set.
         *
         * @param cmdInfo command info
         */
        public void set(DiagCmdInfo cmdInfo) {
            clear();                            //格納用領域クリア
            mCmdType = cmdInfo.mCmdType;        //cmd_type設定
            mFuncType = cmdInfo.mFuncType;    //func_type設定
            mId.addAll(cmdInfo.mId);                //id設定
            mData.addAll(cmdInfo.mData);            //data設定
            mRecDataMin = cmdInfo.mRecDataMin;    //受信コマンド付加データ最小値
            mRecDataMax = cmdInfo.mRecDataMax;    //受信コマンド付加データ最小値
        }
    }

    // *****************************************************************************
    // メンバ変数
    private final List<DiagCmdInfo> mCmdInfoList = new ArrayList<>(); //Diagコマンド情報リスト(固定管理データ)
    private final DiagCmdInfo mRecieveCmd = new DiagCmdInfo(); //Diag受信コマンド
    private final DiagCmdInfo mSendCmd = new DiagCmdInfo(); //Diag送信コマンド
    private boolean mSupportFlg = false; //サポートコマンドチェック結果
    private final List<Integer> mCpuComCmdId = new ArrayList<>();

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComDiagCmdInfo M_THISINSTANCE = new ComDiagCmdInfo();

    // *****************************************************************************
    // メンバ関数
    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param            -
        @return            -
        @note            インスタンス化禁止
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private ComDiagCmdInfo() {
        //Diagコマンド情報リスト生成
        mCmdInfoList.clear();
        createCmdInfoList();

        //CpuComManager Callback登録用コマンドリスト生成
        createCpuComCmdIdList();

        //データ初期化
        initialize();
    }

    /**
     * initialize.
     *
     */
    public void initialize() {
        //初期化
        mRecieveCmd.clear();
        mSendCmd.clear();
        mSupportFlg = false;
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private void createCmdInfoList() {

        mCmdInfoList.clear();

        //Diagコマンド情報リスト生成(Session)
        createSessionCmdInfoList();

        //Diagコマンド情報リスト生成(VehicleConfig)
        createVehicleConfigCmdInfoList();

        //Diagコマンド情報リスト生成(Camera)
        createCameraCmdInfoList();

        //Diagコマンド情報リスト生成(Radio_$22)
        createRadio22CmdInfoList();

        //Diagコマンド情報リスト生成(Radio_$2E)
        createRadio2ECmdInfoList();

        //Diagコマンド情報リスト生成(Radio_$2F)
        createRadio2FCmdInfoList();

        //Diagコマンド情報リスト生成(Radio_$31)
        createRadio31CmdInfoList();

        //Diagコマンド情報リスト生成(Media_Phone)
        createMediaPhoneCmdInfoList();

        //Diagコマンド情報リスト生成(標準API(Locale))
        createLocaleCmdInfoList();

        //Diagコマンド情報リスト生成(標準API(LocationManager))
        createLocationManagerCmdInfoList();

        //Diagコマンド情報リスト生成(DiagHMIApp)
        createDiagHmiAppCmdInfoList();

        //Diagコマンド情報リスト生成(Security)
        createSecurityCmdInfoList();
        
        //Diagコマンド情報リスト生成(ECUSetting)
        createEcuSettingCmdInfoList();

        //Diagコマンド情報リスト生成(Navigation)
        createNavigationCmdInfoList();
    
        //Diagコマンド情報リスト生成(FOTA)
        createFotaCmdInfoList();

    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Session)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createSessionCmdInfoList() {
        //Diagnostic Session Control:Default($10 01)
        DiagCmdInfo    cmd1001    =    new DiagCmdInfo();
        cmd1001.mCmdType =    EDiagCmdType.CMD_1001;
        cmd1001.mFuncType =    EDiagFuncType.FUNC_SESSION;
        cmd1001.mId.add((byte)0x10);
        cmd1001.mId.add((byte)0x01);
        cmd1001.mRecDataMin = 0;            //パラメータなし
        cmd1001.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd1001);

        //Diagnostic Session Control:ExtendedDiagnostic($10 03)
        DiagCmdInfo    cmd1003    =    new DiagCmdInfo();
        cmd1003.mCmdType =    EDiagCmdType.CMD_1003;
        cmd1003.mFuncType =    EDiagFuncType.FUNC_SESSION;
        cmd1003.mId.add((byte)0x10);
        cmd1003.mId.add((byte)0x03);
        cmd1003.mRecDataMin = 0;            //パラメータなし
        cmd1003.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd1003);

        //Diagnostic Session Control:VehicleManufacturerEndOfLine($10 40)
        DiagCmdInfo    cmd1040    =    new DiagCmdInfo();
        cmd1040.mCmdType =    EDiagCmdType.CMD_1040;
        cmd1040.mFuncType =    EDiagFuncType.FUNC_SESSION;
        cmd1040.mId.add((byte)0x10);
        cmd1040.mId.add((byte)0x40);
        cmd1040.mRecDataMin = 0;            //パラメータなし
        cmd1040.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd1040);
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(VehicleConfig)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createVehicleConfigCmdInfoList() {
        // Read - Market Selection Configuration($22 280D)
        DiagCmdInfo    cmd22280d    =    new DiagCmdInfo();
        cmd22280d.mCmdType =    EDiagCmdType.CMD_22280D;
        cmd22280d.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22280d.mId.add((byte)0x22);
        cmd22280d.mId.add((byte)0x28);
        cmd22280d.mId.add((byte)0x0d);
        cmd22280d.mRecDataMin = 0;            //パラメータなし
        cmd22280d.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22280d);

        // Write - Market Selection Configuration($2E 280D)
        DiagCmdInfo    cmd2e280d    =    new DiagCmdInfo();
        cmd2e280d.mCmdType =    EDiagCmdType.CMD_2E280D;
        cmd2e280d.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2e280d.mId.add((byte)0x2e);
        cmd2e280d.mId.add((byte)0x28);
        cmd2e280d.mId.add((byte)0x0d);
        cmd2e280d.mRecDataMin = 1;            //パラメータ最小値
        cmd2e280d.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2e280d);

        // Read - Splash Screen($22 280E)
        DiagCmdInfo    cmd22280e    =    new DiagCmdInfo();
        cmd22280e.mCmdType =    EDiagCmdType.CMD_22280E;
        cmd22280e.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22280e.mId.add((byte)0x22);
        cmd22280e.mId.add((byte)0x28);
        cmd22280e.mId.add((byte)0x0e);
        cmd22280e.mRecDataMin = 0;            //パラメータなし
        cmd22280e.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22280e);

        // Write - Splash Screen($2E 280E)
        DiagCmdInfo    cmd2e280e    =    new DiagCmdInfo();
        cmd2e280e.mCmdType =    EDiagCmdType.CMD_2E280E;
        cmd2e280e.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2e280e.mId.add((byte)0x2e);
        cmd2e280e.mId.add((byte)0x28);
        cmd2e280e.mId.add((byte)0x0e);
        cmd2e280e.mRecDataMin = 1;            //パラメータ最小値
        cmd2e280e.mRecDataMax = 1;            //パラメータ最小値

        mCmdInfoList.add(cmd2e280e);

        // Read - Build & Type($22 2952)
        DiagCmdInfo    cmd222952    =    new DiagCmdInfo();
        cmd222952.mCmdType =    EDiagCmdType.CMD_222952;
        cmd222952.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222952.mId.add((byte)0x22);
        cmd222952.mId.add((byte)0x29);
        cmd222952.mId.add((byte)0x52);
        cmd222952.mRecDataMin = 0;            //パラメータなし
        cmd222952.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222952);

        // Variant Coding:Write - PROXI Data($2E 2023)
        DiagCmdInfo    cmd2e2023    =    new DiagCmdInfo();
        cmd2e2023.mCmdType =    EDiagCmdType.CMD_2E2023;
        cmd2e2023.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2e2023.mId.add((byte)0x2e);
        cmd2e2023.mId.add((byte)0x20);
        cmd2e2023.mId.add((byte)0x23);
        cmd2e2023.mRecDataMin = 11;             //パラメータ最小値
        cmd2e2023.mRecDataMax = 255;            //パラメータ最大値

        mCmdInfoList.add(cmd2e2023);

        // Read - GPS/Compass Bus Status($22 2829)
        DiagCmdInfo    cmd222829    =    new DiagCmdInfo();
        cmd222829.mCmdType =    EDiagCmdType.CMD_222829;
        cmd222829.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd222829.mId.add((byte)0x22);
        cmd222829.mId.add((byte)0x28);
        cmd222829.mId.add((byte)0x29);
        cmd222829.mRecDataMin = 0;            //パラメータなし
        cmd222829.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222829);

        // Write - GPS/Compass Bus Status($2E 2829)
        DiagCmdInfo    cmd2e2829    =    new DiagCmdInfo();
        cmd2e2829.mCmdType =    EDiagCmdType.CMD_2E2829;
        cmd2e2829.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd2e2829.mId.add((byte)0x2e);
        cmd2e2829.mId.add((byte)0x28);
        cmd2e2829.mId.add((byte)0x29);
        cmd2e2829.mRecDataMin = 1;            //パラメータ最小値
        cmd2e2829.mRecDataMax = 1;            //パラメータ大大地

        mCmdInfoList.add(cmd2e2829);

        // Read - BootSoftwareIdentification ($22 F180)
        DiagCmdInfo    cmd22f180    =    new DiagCmdInfo();
        cmd22f180.mCmdType =    EDiagCmdType.CMD_22F180;
        cmd22f180.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22f180.mId.add((byte)0x22);
        cmd22f180.mId.add((byte)0xf1);
        cmd22f180.mId.add((byte)0x80);
        cmd22f180.mRecDataMin = 0;            //パラメータなし
        cmd22f180.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22f180);

        // Read - ApplicationSoftwareIdentification ($22 F181)
        DiagCmdInfo    cmd22f181    =    new DiagCmdInfo();
        cmd22f181.mCmdType =    EDiagCmdType.CMD_22F181;
        cmd22f181.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22f181.mId.add((byte)0x22);
        cmd22f181.mId.add((byte)0xf1);
        cmd22f181.mId.add((byte)0x81);
        cmd22f181.mRecDataMin = 0;            //パラメータなし
        cmd22f181.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22f181);

        // Read - ApplicationDataIdentification ($22 F182)
        DiagCmdInfo    cmd22f182    =    new DiagCmdInfo();
        cmd22f182.mCmdType =    EDiagCmdType.CMD_22F182;
        cmd22f182.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22f182.mId.add((byte)0x22);
        cmd22f182.mId.add((byte)0xf1);
        cmd22f182.mId.add((byte)0x82);
        cmd22f182.mRecDataMin = 0;            //パラメータなし
        cmd22f182.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22f182);

        // Read - Supplier Manufacturer ECUSoftware Part Number($22 F194)
        DiagCmdInfo    cmd22f194    =    new DiagCmdInfo();
        cmd22f194.mCmdType =    EDiagCmdType.CMD_22F194;
        cmd22f194.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22f194.mId.add((byte)0x22);
        cmd22f194.mId.add((byte)0xf1);
        cmd22f194.mId.add((byte)0x94);
        cmd22f194.mRecDataMin = 0;            //パラメータなし
        cmd22f194.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22f194);

        // Read - Supplier Manufacturer ECUSoftware Version Number($22 F195)
        DiagCmdInfo    cmd22f195    =    new DiagCmdInfo();
        cmd22f195.mCmdType =    EDiagCmdType.CMD_22F195;
        cmd22f195.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22f195.mId.add((byte)0x22);
        cmd22f195.mId.add((byte)0xf1);
        cmd22f195.mId.add((byte)0x95);
        cmd22f195.mRecDataMin = 0;            //パラメータなし
        cmd22f195.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22f195);

        // Read - IdentificationCode($22 F1A0)
        DiagCmdInfo    cmd22f1a0    =    new DiagCmdInfo();
        cmd22f1a0.mCmdType =    EDiagCmdType.CMD_22F1A0;
        cmd22f1a0.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22f1a0.mId.add((byte)0x22);
        cmd22f1a0.mId.add((byte)0xf1);
        cmd22f1a0.mId.add((byte)0xa0);
        cmd22f1a0.mRecDataMin = 0;            //パラメータなし
        cmd22f1a0.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22f1a0);
        // EOL Reset($111F)
        DiagCmdInfo    cmd111f    =    new DiagCmdInfo();
        cmd111f.mCmdType =    EDiagCmdType.CMD_111F;
        cmd111f.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd111f.mId.add((byte)0x11);
        cmd111f.mId.add((byte)0x1f);
        cmd111f.mRecDataMin = 0;            //パラメータなし
        cmd111f.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd111f);
        
        // Read - PartsNumber(Codep_ECU_PN) ($22 F187)
        DiagCmdInfo    cmd22F187     =    new DiagCmdInfo();
        cmd22F187.mCmdType    =    EDiagCmdType.CMD_22F187;
        cmd22F187.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22F187.mId.add((byte)0x22);
        cmd22F187.mId.add((byte)0xF1);
        cmd22F187.mId.add((byte)0x87);
        cmd22F187.mRecDataMin = 0;            //パラメータなし
        cmd22F187.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22F187);

        // Read - PartsNumber(Codep_SW_PN) ($22 F188)
        DiagCmdInfo    cmd22F188     =    new DiagCmdInfo();
        cmd22F188.mCmdType    =    EDiagCmdType.CMD_22F188;
        cmd22F188.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22F188.mId.add((byte)0x22);
        cmd22F188.mId.add((byte)0xF1);
        cmd22F188.mId.add((byte)0x88);
        cmd22F188.mRecDataMin = 0;            //パラメータなし
        cmd22F188.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22F188);

        // Read - PartsNumber(EBOM_ECU_PN) ($22 F132)
        DiagCmdInfo    cmd22F132     =    new DiagCmdInfo();
        cmd22F132.mCmdType    =    EDiagCmdType.CMD_22F132;
        cmd22F132.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22F132.mId.add((byte)0x22);
        cmd22F132.mId.add((byte)0xF1);
        cmd22F132.mId.add((byte)0x32);
        cmd22F132.mRecDataMin = 0;            //パラメータなし
        cmd22F132.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22F132);

        // Read - PartsNumber(EBOM_SW_PN) ($22 F122)
        DiagCmdInfo    cmd22F122     =    new DiagCmdInfo();
        cmd22F122.mCmdType    =    EDiagCmdType.CMD_22F122;
        cmd22F122.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22F122.mId.add((byte)0x22);
        cmd22F122.mId.add((byte)0xF1);
        cmd22F122.mId.add((byte)0x22);
        cmd22F122.mRecDataMin = 0;            //パラメータなし
        cmd22F122.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22F122);

        // Read - Software Change Level SCL/Part Change Level PCL/Sales Code Configuration ($22 280B)
        DiagCmdInfo    cmd22280B     =    new DiagCmdInfo();
        cmd22280B.mCmdType    =    EDiagCmdType.CMD_22280B;
        cmd22280B.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22280B.mId.add((byte)0x22);
        cmd22280B.mId.add((byte)0x28);
        cmd22280B.mId.add((byte)0x0B);
        cmd22280B.mRecDataMin = 0;            //パラメータなし
        cmd22280B.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22280B);

        // Read - In Motion Menu Control($22 500B)
        DiagCmdInfo    cmd22500b    =    new DiagCmdInfo();
        cmd22500b.mCmdType =    EDiagCmdType.CMD_22500B;
        cmd22500b.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22500b.mId.add((byte)0x22);
        cmd22500b.mId.add((byte)0x50);
        cmd22500b.mId.add((byte)0x0b);
        cmd22500b.mRecDataMin = 0;            //パラメータなし
        cmd22500b.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22500b);
    	
        // Read - Startup Animation Selection ($22 7000)
        DiagCmdInfo    cmd227000    =    new DiagCmdInfo();
        cmd227000.mCmdType =    EDiagCmdType.CMD_227000;
        cmd227000.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd227000.mId.add((byte)0x22);
        cmd227000.mId.add((byte)0x70);
        cmd227000.mId.add((byte)0x00);
        cmd227000.mRecDataMin = 0;            //パラメータなし
        cmd227000.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd227000);

        // Write - Startup Animation Selection ($2E 7000)
        DiagCmdInfo    cmd2e7000    =    new DiagCmdInfo();
        cmd2e7000.mCmdType =    EDiagCmdType.CMD_2E7000;
        cmd2e7000.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2e7000.mId.add((byte)0x2e);
        cmd2e7000.mId.add((byte)0x70);
        cmd2e7000.mId.add((byte)0x00);
        cmd2e7000.mRecDataMin = 2;            //パラメータ最小値
        cmd2e7000.mRecDataMax = 2;            //パラメータ最大値

        mCmdInfoList.add(cmd2e7000);

    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Camera)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createCameraCmdInfoList() {
        /*  //Diag_0003対応　新規1
        // Engineering Parameters:Read - Camera Level Brightness($22 283F)
        DiagCmdInfo    cmd22283f    =    new DiagCmdInfo();
        cmd22283f.mCmdType    =    EDiagCmdType.CMD_22283F;
        cmd22283f.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22283f.mId.add((byte)0x22);
        cmd22283f.mId.add((byte)0x28);
        cmd22283f.mId.add((byte)0x3f);
        cmd22283f.mRecDataMin = 0;            //パラメータなし
        cmd22283f.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22283f);
        */
        /*  //Diag_0003対応　新規1
        // Engineering Parameters:Write - Camera Level Brightness($2E 283F)
        DiagCmdInfo    cmd2e283f    =    new DiagCmdInfo();
        cmd2e283f.mCmdType    =    EDiagCmdType.CMD_2E283F;
        cmd2e283f.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2e283f.mId.add((byte)0x2e);
        cmd2e283f.mId.add((byte)0x28);
        cmd2e283f.mId.add((byte)0x3f);
        cmd2e283f.mRecDataMin = 1;            //パラメータ最小値
        cmd2e283f.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2e283f);
        */
        // IO-Control:Control - Video Input settings($2F 5100 03)
        DiagCmdInfo    cmd2f510003    =    new DiagCmdInfo();
        cmd2f510003.mCmdType    =    EDiagCmdType.CMD_2F510003;
        cmd2f510003.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f510003.mId.add((byte)0x2f);
        cmd2f510003.mId.add((byte)0x51);
        cmd2f510003.mId.add((byte)0x00);
        cmd2f510003.mId.add((byte)0x03);
        cmd2f510003.mRecDataMin = 1;            //パラメータ最小値
        cmd2f510003.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f510003);

        // IO-Control:Return Control - Video Input settings($2F 5100 00)
        DiagCmdInfo    cmd2f510000    =    new DiagCmdInfo();
        cmd2f510000.mCmdType    =    EDiagCmdType.CMD_2F510000;
        cmd2f510000.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f510000.mId.add((byte)0x2f);
        cmd2f510000.mId.add((byte)0x51);
        cmd2f510000.mId.add((byte)0x00);
        cmd2f510000.mId.add((byte)0x00);
        cmd2f510000.mRecDataMin = 0;            //パラメータなし
        cmd2f510000.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f510000);

        // Routine Control:Start - AV Signal Detection($31 01 0312)
        DiagCmdInfo    cmd31010312    =    new DiagCmdInfo();
        cmd31010312.mCmdType    =    EDiagCmdType.CMD_31010312;
        cmd31010312.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31010312.mId.add((byte)0x31);
        cmd31010312.mId.add((byte)0x01);
        cmd31010312.mId.add((byte)0x03);
        cmd31010312.mId.add((byte)0x12);
        cmd31010312.mRecDataMin = 1;            //パラメータ最小値
        cmd31010312.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd31010312);

        // Routine Control:Stop - AV Signal Detection($31 02 0312)
        DiagCmdInfo    cmd31020312    =    new DiagCmdInfo();
        cmd31020312.mCmdType    =    EDiagCmdType.CMD_31020312;
        cmd31020312.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31020312.mId.add((byte)0x31);
        cmd31020312.mId.add((byte)0x02);
        cmd31020312.mId.add((byte)0x03);
        cmd31020312.mId.add((byte)0x12);
        cmd31020312.mRecDataMin = 0;            //パラメータなし
        cmd31020312.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31020312);

        // Routine Control:Request Results - AV Signal Detection($31 03 0312)
        DiagCmdInfo    cmd31030312    =    new DiagCmdInfo();
        cmd31030312.mCmdType    =    EDiagCmdType.CMD_31030312;
        cmd31030312.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31030312.mId.add((byte)0x31);
        cmd31030312.mId.add((byte)0x03);
        cmd31030312.mId.add((byte)0x03);
        cmd31030312.mId.add((byte)0x12);
        cmd31030312.mRecDataMin = 0;            //パラメータなし
        cmd31030312.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31030312);
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Radio_$22)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createRadio22CmdInfoList() {
        // Read - Tuner Signal Strength($22 1803)
        DiagCmdInfo    cmd221803    =    new DiagCmdInfo();
        cmd221803.mCmdType =    EDiagCmdType.CMD_221803;
        cmd221803.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd221803.mId.add((byte)0x22);
        cmd221803.mId.add((byte)0x18);
        cmd221803.mId.add((byte)0x03);
        cmd221803.mRecDataMin = 0;            //パラメータなし
        cmd221803.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd221803);

        // Read - Current Frequency Settings($22 1806)
        DiagCmdInfo    cmd221806    =    new DiagCmdInfo();
        cmd221806.mCmdType =    EDiagCmdType.CMD_221806;
        cmd221806.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd221806.mId.add((byte)0x22);
        cmd221806.mId.add((byte)0x18);
        cmd221806.mId.add((byte)0x06);
        cmd221806.mRecDataMin = 0;            //パラメータなし
        cmd221806.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd221806);

        // Read - FM2 Signal Strength($22 1808)
        DiagCmdInfo    cmd221808    =    new DiagCmdInfo();
        cmd221808.mCmdType =    EDiagCmdType.CMD_221808;
        cmd221808.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd221808.mId.add((byte)0x22);
        cmd221808.mId.add((byte)0x18);
        cmd221808.mId.add((byte)0x08);
        cmd221808.mRecDataMin = 0;            //パラメータなし
        cmd221808.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd221808);

        // Read - Mode Selection($22 500A)
        DiagCmdInfo    cmd22500a    =    new DiagCmdInfo();
        cmd22500a.mCmdType =    EDiagCmdType.CMD_22500A;
        cmd22500a.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22500a.mId.add((byte)0x22);
        cmd22500a.mId.add((byte)0x50);
        cmd22500a.mId.add((byte)0x0a);
        cmd22500a.mRecDataMin = 0;            //パラメータなし
        cmd22500a.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22500a);

        // Read - Radio Historical Data($22 2900)
        DiagCmdInfo    cmd222900    =    new DiagCmdInfo();
        cmd222900.mCmdType =    EDiagCmdType.CMD_222900;
        cmd222900.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222900.mId.add((byte)0x22);
        cmd222900.mId.add((byte)0x29);
        cmd222900.mId.add((byte)0x00);
        cmd222900.mRecDataMin = 0;            //パラメータなし
        cmd222900.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222900);

        // Read - Frequency Step Selection($22 5009)
        DiagCmdInfo    cmd225009    =    new DiagCmdInfo();
        cmd225009.mCmdType =    EDiagCmdType.CMD_225009;
        cmd225009.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd225009.mId.add((byte)0x22);
        cmd225009.mId.add((byte)0x50);
        cmd225009.mId.add((byte)0x09);
        cmd225009.mRecDataMin = 0;            //パラメータなし
        cmd225009.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd225009);

        // Read - Seek Status($22 5008)
        DiagCmdInfo    cmd225008    =    new DiagCmdInfo();
        cmd225008.mCmdType =    EDiagCmdType.CMD_225008;
        cmd225008.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd225008.mId.add((byte)0x22);
        cmd225008.mId.add((byte)0x50);
        cmd225008.mId.add((byte)0x08);
        cmd225008.mRecDataMin = 0;            //パラメータなし
        cmd225008.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd225008);

        // Read - Signal Strength Tuner DAB($22 18A5)
        DiagCmdInfo    cmd2218a5    =    new DiagCmdInfo();
        cmd2218a5.mCmdType =    EDiagCmdType.CMD_2218A5;
        cmd2218a5.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2218a5.mId.add((byte)0x22);
        cmd2218a5.mId.add((byte)0x18);
        cmd2218a5.mId.add((byte)0xA5);
        cmd2218a5.mRecDataMin = 0;            //パラメータなし
        cmd2218a5.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2218a5);

        // Read - Current Frequency Setting Tuner FM2($22 18A7)
        DiagCmdInfo    cmd2218a7    =    new DiagCmdInfo();
        cmd2218a7.mCmdType =    EDiagCmdType.CMD_2218A7;
        cmd2218a7.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2218a7.mId.add((byte)0x22);
        cmd2218a7.mId.add((byte)0x18);
        cmd2218a7.mId.add((byte)0xA7);
        cmd2218a7.mRecDataMin = 0;            //パラメータなし
        cmd2218a7.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2218a7);

        // Read - Current Frequency Settings Tuner DAB($22 18A8)
        DiagCmdInfo    cmd2218a8    =    new DiagCmdInfo();
        cmd2218a8.mCmdType =    EDiagCmdType.CMD_2218A8;
        cmd2218a8.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2218a8.mId.add((byte)0x22);
        cmd2218a8.mId.add((byte)0x18);
        cmd2218a8.mId.add((byte)0xA8);
        cmd2218a8.mRecDataMin = 0;            //パラメータなし
        cmd2218a8.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2218a8);

        // Read - X65 Antenna Status Diagnostics($22 2840)
        DiagCmdInfo    cmd222840    =    new DiagCmdInfo();
        cmd222840.mCmdType =    EDiagCmdType.CMD_222840;
        cmd222840.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222840.mId.add((byte)0x22);
        cmd222840.mId.add((byte)0x28);
        cmd222840.mId.add((byte)0x40);
        cmd222840.mRecDataMin = 0;            //パラメータなし
        cmd222840.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222840);

        // Read - X65 Signal Quality Diagnostics($22 2841)
        DiagCmdInfo    cmd222841    =    new DiagCmdInfo();
        cmd222841.mCmdType =    EDiagCmdType.CMD_222841;
        cmd222841.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222841.mId.add((byte)0x22);
        cmd222841.mId.add((byte)0x28);
        cmd222841.mId.add((byte)0x41);
        cmd222841.mRecDataMin = 0;            //パラメータなし
        cmd222841.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222841);

        // Read - X65 Overlay Signal Quality Diagnostics($22 2842)
        DiagCmdInfo    cmd222842    =    new DiagCmdInfo();
        cmd222842.mCmdType =    EDiagCmdType.CMD_222842;
        cmd222842.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222842.mId.add((byte)0x22);
        cmd222842.mId.add((byte)0x28);
        cmd222842.mId.add((byte)0x42);
        cmd222842.mRecDataMin = 0;            //パラメータなし
        cmd222842.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222842);

        // Read - X65 Module Version($22 2843)
        DiagCmdInfo    cmd222843    =    new DiagCmdInfo();
        cmd222843.mCmdType =    EDiagCmdType.CMD_222843;
        cmd222843.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222843.mId.add((byte)0x22);
        cmd222843.mId.add((byte)0x28);
        cmd222843.mId.add((byte)0x43);
        cmd222843.mRecDataMin = 0;            //パラメータなし
        cmd222843.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222843);

        // Read - X65 Subscription Status($22 2844)
        DiagCmdInfo    cmd222844    =    new DiagCmdInfo();
        cmd222844.mCmdType =    EDiagCmdType.CMD_222844;
        cmd222844.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222844.mId.add((byte)0x22);
        cmd222844.mId.add((byte)0x28);
        cmd222844.mId.add((byte)0x44);
        cmd222844.mRecDataMin = 0;            //パラメータなし
        cmd222844.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222844);

        // Read - X65 Package Indication Validate($22 2846)
        DiagCmdInfo    cmd222846    =    new DiagCmdInfo();
        cmd222846.mCmdType =    EDiagCmdType.CMD_222846;
        cmd222846.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222846.mId.add((byte)0x22);
        cmd222846.mId.add((byte)0x28);
        cmd222846.mId.add((byte)0x46);
        cmd222846.mRecDataMin = 0;            //パラメータなし
        cmd222846.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222846);

        // Read - X65 Package Indication Query($22 2847)
        DiagCmdInfo    cmd222847    =    new DiagCmdInfo();
        cmd222847.mCmdType =    EDiagCmdType.CMD_222847;
        cmd222847.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222847.mId.add((byte)0x22);
        cmd222847.mId.add((byte)0x28);
        cmd222847.mId.add((byte)0x47);
        cmd222847.mRecDataMin = 0;            //パラメータなし
        cmd222847.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222847);

        // Read - X65 Package Indication Select($22 2848)
        DiagCmdInfo    cmd222848    =    new DiagCmdInfo();
        cmd222848.mCmdType =    EDiagCmdType.CMD_222848;
        cmd222848.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd222848.mId.add((byte)0x22);
        cmd222848.mId.add((byte)0x28);
        cmd222848.mId.add((byte)0x48);
        cmd222848.mRecDataMin = 0;            //パラメータなし
        cmd222848.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222848);

        // Read - SDAR Station Selection($22 500C)
        DiagCmdInfo    cmd22500c    =    new DiagCmdInfo();
        cmd22500c.mCmdType =    EDiagCmdType.CMD_22500C;
        cmd22500c.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd22500c.mId.add((byte)0x22);
        cmd22500c.mId.add((byte)0x50);
        cmd22500c.mId.add((byte)0x0c);
        cmd22500c.mRecDataMin = 0;            //パラメータなし
        cmd22500c.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22500c);

        // Read - SoftwareInventory($22 2951)
        DiagCmdInfo    cmd222951    =    new DiagCmdInfo();
        cmd222951.mCmdType =    EDiagCmdType.CMD_222951;
        cmd222951.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222951.mId.add((byte)0x22);
        cmd222951.mId.add((byte)0x29);
        cmd222951.mId.add((byte)0x51);
        cmd222951.mRecDataMin = 0;            //パラメータなし
        cmd222951.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222951);

        // Read - Automatic update status($22 FFA0)
        DiagCmdInfo    cmd22ffa0    =    new DiagCmdInfo();
        cmd22ffa0.mCmdType =    EDiagCmdType.CMD_22FFA0;
        cmd22ffa0.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22ffa0.mId.add((byte)0x22);
        cmd22ffa0.mId.add((byte)0xff);
        cmd22ffa0.mId.add((byte)0xa0);
        cmd22ffa0.mRecDataMin = 0;            //パラメータなし
        cmd22ffa0.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22ffa0);

        // Read - GNSS FW Version($22 FF23)
        DiagCmdInfo    cmd22ff23    =    new DiagCmdInfo();
        cmd22ff23.mCmdType =    EDiagCmdType.CMD_22FF23;
        cmd22ff23.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22ff23.mId.add((byte)0x22);
        cmd22ff23.mId.add((byte)0xff);
        cmd22ff23.mId.add((byte)0x23);
        cmd22ff23.mRecDataMin = 0;            //パラメータなし
        cmd22ff23.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22ff23);

    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Radio_$2E)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2019/xx/xx        K.Geya
    */
    private void createRadio2ECmdInfoList() {
        // Write - Automatic update status($2E FFA0)
        DiagCmdInfo cmd2effa0 = new DiagCmdInfo();
        cmd2effa0.mCmdType = EDiagCmdType.CMD_2EFFA0;
        cmd2effa0.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd2effa0.mId.add((byte) 0x2e);
        cmd2effa0.mId.add((byte) 0xff);
        cmd2effa0.mId.add((byte) 0xa0);
        cmd2effa0.mRecDataMin = 1;            //パラメータ最小値
        cmd2effa0.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2effa0);

        // Write - X65 Package Indication Query($2E 2847)
        DiagCmdInfo    cmd2E2847    =    new DiagCmdInfo();
        cmd2E2847.mCmdType =    EDiagCmdType.CMD_2E2847;
        cmd2E2847.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2E2847.mId.add((byte)0x2E);
        cmd2E2847.mId.add((byte)0x28);
        cmd2E2847.mId.add((byte)0x47);
        cmd2E2847.mRecDataMin = 1;            //パラメータなし
        cmd2E2847.mRecDataMax = 1;            //パラメータなし
        cmd2E2847.mRecDataMax = 50;           //パラメータなし for test

        mCmdInfoList.add(cmd2E2847);


    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Radio_$2F)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createRadio2FCmdInfoList() {
        // IO-Control:Control - Seek Status($2F 5008 03)
        DiagCmdInfo    cmd2f500803    =    new DiagCmdInfo();
        cmd2f500803.mCmdType =    EDiagCmdType.CMD_2F500803;
        cmd2f500803.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd2f500803.mId.add((byte)0x2f);
        cmd2f500803.mId.add((byte)0x50);
        cmd2f500803.mId.add((byte)0x08);
        cmd2f500803.mId.add((byte)0x03);
        cmd2f500803.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500803.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500803);

        // IO-Control:Return Control - Seek Status($2F 5008 00)
        DiagCmdInfo    cmd2f500800    =    new DiagCmdInfo();
        cmd2f500800.mCmdType =    EDiagCmdType.CMD_2F500800;
        cmd2f500800.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd2f500800.mId.add((byte)0x2f);
        cmd2f500800.mId.add((byte)0x50);
        cmd2f500800.mId.add((byte)0x08);
        cmd2f500800.mId.add((byte)0x00);
        cmd2f500800.mRecDataMin = 0;            //パラメータなし
        cmd2f500800.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500800);

        // IO-Control:Control - Frequency Step Selection($2F 5009 03)
        DiagCmdInfo    cmd2f500903    =    new DiagCmdInfo();
        cmd2f500903.mCmdType =    EDiagCmdType.CMD_2F500903;
        cmd2f500903.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f500903.mId.add((byte)0x2f);
        cmd2f500903.mId.add((byte)0x50);
        cmd2f500903.mId.add((byte)0x09);
        cmd2f500903.mId.add((byte)0x03);
        cmd2f500903.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500903.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500903);

        // IO-Control:Return Control - Frequency Step Selection($2F 5009 00)
        DiagCmdInfo    cmd2f500900    =    new DiagCmdInfo();
        cmd2f500900.mCmdType =    EDiagCmdType.CMD_2F500900;
        cmd2f500900.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500900.mId.add((byte)0x2f);
        cmd2f500900.mId.add((byte)0x50);
        cmd2f500900.mId.add((byte)0x09);
        cmd2f500900.mId.add((byte)0x00);
        cmd2f500900.mRecDataMin = 0;            //パラメータなし
        cmd2f500900.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500900);

        //Diag_0003対応　新規1
        // IO-Control:Control - Mode Selection($2F 500A 03)
        DiagCmdInfo    cmd2f500a03    =    new DiagCmdInfo();
        cmd2f500a03.mCmdType    =    EDiagCmdType.CMD_2F500A03;
        cmd2f500a03.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500a03.mId.add((byte)0x2f);
        cmd2f500a03.mId.add((byte)0x50);
        cmd2f500a03.mId.add((byte)0x0a);
        cmd2f500a03.mId.add((byte)0x03);
        cmd2f500a03.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500a03.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500a03);

        // IO-Control:Return Control - Mode Selection($2F 500A 00)
        DiagCmdInfo    cmd2f500a00    =    new DiagCmdInfo();
        cmd2f500a00.mCmdType =    EDiagCmdType.CMD_2F500A00;
        cmd2f500a00.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500a00.mId.add((byte)0x2f);
        cmd2f500a00.mId.add((byte)0x50);
        cmd2f500a00.mId.add((byte)0x0a);
        cmd2f500a00.mId.add((byte)0x00);
        cmd2f500a00.mRecDataMin = 0;            //パラメータなし
        cmd2f500a00.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500a00);

        // IO-Control:Control - Seek Status Tuner AM/FM($2F 500E 03)
        DiagCmdInfo    cmd2f500e03    =    new DiagCmdInfo();
        cmd2f500e03.mCmdType =    EDiagCmdType.CMD_2F500E03;
        cmd2f500e03.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd2f500e03.mId.add((byte)0x2f);
        cmd2f500e03.mId.add((byte)0x50);
        cmd2f500e03.mId.add((byte)0x0e);
        cmd2f500e03.mId.add((byte)0x03);
        cmd2f500e03.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500e03.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500e03);

        // IO-Control:Return Control - Seek Status Tuner AM/FM($2F 500E 00)
        DiagCmdInfo    cmd2f500e00    =    new DiagCmdInfo();
        cmd2f500e00.mCmdType =    EDiagCmdType.CMD_2F500E00;
        cmd2f500e00.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd2f500e00.mId.add((byte)0x2f);
        cmd2f500e00.mId.add((byte)0x50);
        cmd2f500e00.mId.add((byte)0x0e);
        cmd2f500e00.mId.add((byte)0x00);
        cmd2f500e00.mRecDataMin = 0;            //パラメータなし
        cmd2f500e00.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500e00);

        // IO-Control:Control - Frequency Step Selection Tuner AM/FM($2F 5010 03)
        DiagCmdInfo    cmd2f501003    =    new DiagCmdInfo();
        cmd2f501003.mCmdType =    EDiagCmdType.CMD_2F501003;
        cmd2f501003.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f501003.mId.add((byte)0x2f);
        cmd2f501003.mId.add((byte)0x50);
        cmd2f501003.mId.add((byte)0x10);
        cmd2f501003.mId.add((byte)0x03);
        cmd2f501003.mRecDataMin = 1;            //パラメータ最小値
        cmd2f501003.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f501003);

        // IO-Control:Return Control - Frequency Step Selection Tuner AM/FM($2F 5010 00)
        DiagCmdInfo    cmd2f501000    =    new DiagCmdInfo();
        cmd2f501000.mCmdType =    EDiagCmdType.CMD_2F501000;
        cmd2f501000.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f501000.mId.add((byte)0x2f);
        cmd2f501000.mId.add((byte)0x50);
        cmd2f501000.mId.add((byte)0x10);
        cmd2f501000.mId.add((byte)0x00);
        cmd2f501000.mRecDataMin = 0;            //パラメータなし
        cmd2f501000.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f501000);

        // IO-Control:Control - Seek Status Tuner DAB($2F 500F 03)
        DiagCmdInfo    cmd2f500f03    =    new DiagCmdInfo();
        cmd2f500f03.mCmdType =    EDiagCmdType.CMD_2F500F03;
        cmd2f500f03.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f500f03.mId.add((byte)0x2f);
        cmd2f500f03.mId.add((byte)0x50);
        cmd2f500f03.mId.add((byte)0x0f);
        cmd2f500f03.mId.add((byte)0x03);
        cmd2f500f03.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500f03.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500f03);

        // IO-Control:Return Control - Seek Status Tuner DAB($2F 500F 00)
        DiagCmdInfo    cmd2f500f00    =    new DiagCmdInfo();
        cmd2f500f00.mCmdType =    EDiagCmdType.CMD_2F500F00;
        cmd2f500f00.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f500f00.mId.add((byte)0x2f);
        cmd2f500f00.mId.add((byte)0x50);
        cmd2f500f00.mId.add((byte)0x0f);
        cmd2f500f00.mId.add((byte)0x00);
        cmd2f500f00.mRecDataMin = 0;            //パラメータなし
        cmd2f500f00.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500f00);

        // IO-Control:Control - Frequency Step Selection Tuner DAB($2F 5012 03)
        DiagCmdInfo    cmd2f501203    =    new DiagCmdInfo();
        cmd2f501203.mCmdType =    EDiagCmdType.CMD_2F501203;
        cmd2f501203.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f501203.mId.add((byte)0x2f);
        cmd2f501203.mId.add((byte)0x50);
        cmd2f501203.mId.add((byte)0x12);
        cmd2f501203.mId.add((byte)0x03);
        cmd2f501203.mRecDataMin = 6;            //パラメータ最小値
        cmd2f501203.mRecDataMax = 6;            //パラメータ最大値

        mCmdInfoList.add(cmd2f501203);

        // IO-Control:Return Control - Frequency Step Selection Tuner DAB($2F 5012 00)
        DiagCmdInfo    cmd2f501200    =    new DiagCmdInfo();
        cmd2f501200.mCmdType =    EDiagCmdType.CMD_2F501200;
        cmd2f501200.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f501200.mId.add((byte)0x2f);
        cmd2f501200.mId.add((byte)0x50);
        cmd2f501200.mId.add((byte)0x12);
        cmd2f501200.mId.add((byte)0x00);
        cmd2f501200.mRecDataMin = 0;            //パラメータなし
        cmd2f501200.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f501200);

        // IO-Control:Control - Frequency Step Selection Tuner FM2 ($2F 5011 03)
        DiagCmdInfo    cmd2f501103    =    new DiagCmdInfo();
        cmd2f501103.mCmdType =    EDiagCmdType.CMD_2F501103;
        cmd2f501103.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f501103.mId.add((byte)0x2f);
        cmd2f501103.mId.add((byte)0x50);
        cmd2f501103.mId.add((byte)0x11);
        cmd2f501103.mId.add((byte)0x03);
        cmd2f501103.mRecDataMin = 1;            //パラメータ最小値
        cmd2f501103.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f501103);

        // IO-Control:Return Control - Frequency Step Selection Tuner FM2($2F 5011 00)
        DiagCmdInfo    cmd2f501100    =    new DiagCmdInfo();
        cmd2f501100.mCmdType =    EDiagCmdType.CMD_2F501100;
        cmd2f501100.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f501100.mId.add((byte)0x2f);
        cmd2f501100.mId.add((byte)0x50);
        cmd2f501100.mId.add((byte)0x11);
        cmd2f501100.mId.add((byte)0x00);
        cmd2f501100.mRecDataMin = 0;            //パラメータ最小値
        cmd2f501100.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd2f501100);

        // IO-Control:Control - SDAR Station Selection($2F 500C 03)
        DiagCmdInfo    cmd2f500c03    =    new DiagCmdInfo();
        cmd2f500c03.mCmdType =    EDiagCmdType.CMD_2F500C03;
        cmd2f500c03.mFuncType =    EDiagFuncType.FUNC_EXT2;
        cmd2f500c03.mId.add((byte)0x2f);
        cmd2f500c03.mId.add((byte)0x50);
        cmd2f500c03.mId.add((byte)0x0c);
        cmd2f500c03.mId.add((byte)0x03);
        cmd2f500c03.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500c03.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500c03);

        // IO-Control:Return Cotrol - SDAR Station Selection($2F 500C 00)
        DiagCmdInfo    cmd2f500c00    =    new DiagCmdInfo();
        cmd2f500c00.mCmdType =    EDiagCmdType.CMD_2F500C00;
        cmd2f500c00.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500c00.mId.add((byte)0x2f);
        cmd2f500c00.mId.add((byte)0x50);
        cmd2f500c00.mId.add((byte)0x0c);
        cmd2f500c00.mId.add((byte)0x00);
        cmd2f500c00.mRecDataMin = 0;            //パラメータなし
        cmd2f500c00.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500c00);

        // IO-Control:Control - In Motion Menu Control($2F 500B 03)
        DiagCmdInfo    cmd2f500b03    =    new DiagCmdInfo();
        cmd2f500b03.mCmdType =    EDiagCmdType.CMD_2F500B03;
        cmd2f500b03.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500b03.mId.add((byte)0x2f);
        cmd2f500b03.mId.add((byte)0x50);
        cmd2f500b03.mId.add((byte)0x0b);
        cmd2f500b03.mId.add((byte)0x03);
        cmd2f500b03.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500b03.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500b03);

        // IO-Control:Return Cotrol - In Motion Menu Control($2F 500B 00)
        DiagCmdInfo    cmd2f500b00    =    new DiagCmdInfo();
        cmd2f500b00.mCmdType =    EDiagCmdType.CMD_2F500B00;
        cmd2f500b00.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500b00.mId.add((byte)0x2f);
        cmd2f500b00.mId.add((byte)0x50);
        cmd2f500b00.mId.add((byte)0x0b);
        cmd2f500b00.mId.add((byte)0x00);
        cmd2f500b00.mRecDataMin = 0;            //パラメータなし
        cmd2f500b00.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500b00);

    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Radio_$31)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2019/xx/xx        K.Geya
    */
    private void createRadio31CmdInfoList() {
        // Routine Control:Start - X65 MPFA Select Routine($31 01 0309)
        DiagCmdInfo cmd31010309 = new DiagCmdInfo();
        cmd31010309.mCmdType = EDiagCmdType.CMD_31010309;
        cmd31010309.mFuncType = EDiagFuncType.FUNC_EXT2;
        cmd31010309.mId.add((byte) 0x31);
        cmd31010309.mId.add((byte) 0x01);
        cmd31010309.mId.add((byte) 0x03);
        cmd31010309.mId.add((byte) 0x09);
        cmd31010309.mRecDataMin = 1;            //パラメータ最小値
        cmd31010309.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd31010309);

        // Routine Control:RequestResults - X65 MPFA Select Routine($31 03 0309)
        DiagCmdInfo cmd31030309 = new DiagCmdInfo();
        cmd31030309.mCmdType = EDiagCmdType.CMD_31030309;
        cmd31030309.mFuncType = EDiagFuncType.FUNC_EXT2;
        cmd31030309.mId.add((byte) 0x31);
        cmd31030309.mId.add((byte) 0x03);
        cmd31030309.mId.add((byte) 0x03);
        cmd31030309.mId.add((byte) 0x09);
        cmd31030309.mRecDataMin = 0;            //パラメータなし
        cmd31030309.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31030309);

        // Routine Control:Start - X65 MPFA Validate Routine($31 01 0307)
        DiagCmdInfo cmd31010307 = new DiagCmdInfo();
        cmd31010307.mCmdType = EDiagCmdType.CMD_31010307;
        cmd31010307.mFuncType = EDiagFuncType.FUNC_EXT2;
        cmd31010307.mId.add((byte) 0x31);
        cmd31010307.mId.add((byte) 0x01);
        cmd31010307.mId.add((byte) 0x03);
        cmd31010307.mId.add((byte) 0x07);
        cmd31010307.mRecDataMin = 1;            //パラメータ最小値
        cmd31010307.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd31010307);

        // Routine Control:RequestResults - X65 MPFA Validate Routine($31 03 0307)
        DiagCmdInfo cmd31030307 = new DiagCmdInfo();
        cmd31030307.mCmdType = EDiagCmdType.CMD_31030307;
        cmd31030307.mFuncType = EDiagFuncType.FUNC_EXT2;
        cmd31030307.mId.add((byte) 0x31);
        cmd31030307.mId.add((byte) 0x03);
        cmd31030307.mId.add((byte) 0x03);
        cmd31030307.mId.add((byte) 0x07);
        cmd31030307.mRecDataMin = 0;            //パラメータなし
        cmd31030307.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31030307);

        // Routine Control:Stop - X65 MPFA Validate Routine($31 02 0307)
        DiagCmdInfo cmd31020307 = new DiagCmdInfo();
        cmd31020307.mCmdType = EDiagCmdType.CMD_31020307;
        cmd31020307.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd31020307.mId.add((byte) 0x31);
        cmd31020307.mId.add((byte) 0x02);
        cmd31020307.mId.add((byte) 0x03);
        cmd31020307.mId.add((byte) 0x07);
        cmd31020307.mRecDataMin = 0;            //パラメータなし
        cmd31020307.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31020307);

        // Routine Control:Stop - X65 MPFA Select Routine($31 02 0309)
        DiagCmdInfo cmd31020309 = new DiagCmdInfo();
        cmd31020309.mCmdType = EDiagCmdType.CMD_31020309;
        cmd31020309.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd31020309.mId.add((byte) 0x31);
        cmd31020309.mId.add((byte) 0x02);
        cmd31020309.mId.add((byte) 0x03);
        cmd31020309.mId.add((byte) 0x09);
        cmd31020309.mRecDataMin = 0;            //パラメータなし
        cmd31020309.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31020309);

        // Routine Control:Stop - X65 MPFA Select Routine($31 01 0301)
        DiagCmdInfo cmd31010301 = new DiagCmdInfo();
        cmd31010301.mCmdType = EDiagCmdType.CMD_31010301;
        cmd31010301.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd31010301.mId.add((byte) 0x31);
        cmd31010301.mId.add((byte) 0x01);
        cmd31010301.mId.add((byte) 0x03);
        cmd31010301.mId.add((byte) 0x01);
        cmd31010301.mRecDataMin = 0;            //パラメータなし
        cmd31010301.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31010301);
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Media_Phone)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createMediaPhoneCmdInfoList() {
        // Read - Bluetooth Disconnections Counter($22 2903)
        DiagCmdInfo    cmd222903    =    new DiagCmdInfo();
        cmd222903.mCmdType =    EDiagCmdType.CMD_222903;
        cmd222903.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222903.mId.add((byte)0x22);
        cmd222903.mId.add((byte)0x29);
        cmd222903.mId.add((byte)0x03);
        cmd222903.mRecDataMin = 0;            //パラメータなし
        cmd222903.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222903);

        // Read - Bluetooth last pairing status($22 2905)
        DiagCmdInfo    cmd222905    =    new DiagCmdInfo();
        cmd222905.mCmdType =    EDiagCmdType.CMD_222905;
        cmd222905.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222905.mId.add((byte)0x22);
        cmd222905.mId.add((byte)0x29);
        cmd222905.mId.add((byte)0x05);
        cmd222905.mRecDataMin = 0;            //パラメータなし
        cmd222905.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222905);

        // Read - Phone book mSize($22 2953)
        DiagCmdInfo    cmd222953    =    new DiagCmdInfo();
        cmd222953.mCmdType =    EDiagCmdType.CMD_222953;
        cmd222953.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222953.mId.add((byte)0x22);
        cmd222953.mId.add((byte)0x29);
        cmd222953.mId.add((byte)0x53);
        cmd222953.mRecDataMin = 0;            //パラメータなし
        cmd222953.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222953);

        // Read - Bluetooth MAC Address ($22 2A00)
        DiagCmdInfo    cmd222a00    =    new DiagCmdInfo();
        cmd222a00.mCmdType =    EDiagCmdType.CMD_222A00;
        cmd222a00.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222a00.mId.add((byte)0x22);
        cmd222a00.mId.add((byte)0x2A);
        cmd222a00.mId.add((byte)0x00);
        cmd222a00.mRecDataMin = 0;            //パラメータなし
        cmd222a00.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222a00);

        //Diag_0003対応　新規1
        // Read - External Source Historical Data($22 2901)
        DiagCmdInfo    cmd222901    =    new DiagCmdInfo();
        cmd222901.mCmdType    =    EDiagCmdType.CMD_222901;
        cmd222901.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222901.mId.add((byte)0x22);
        cmd222901.mId.add((byte)0x29);
        cmd222901.mId.add((byte)0x01);
        cmd222901.mRecDataMin = 0;            //パラメータなし
        cmd222901.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222901);

        // Read - Bluetooth Historical Data($22 2902)
        DiagCmdInfo    cmd222902    =    new DiagCmdInfo();
        cmd222902.mCmdType =    EDiagCmdType.CMD_222902;
        cmd222902.mFuncType =    EDiagFuncType.FUNC_EXT1;
        cmd222902.mId.add((byte)0x22);
        cmd222902.mId.add((byte)0x29);
        cmd222902.mId.add((byte)0x02);
        cmd222902.mRecDataMin = 0;            //パラメータなし
        cmd222902.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222902);

    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(標準API(Locale))
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createLocaleCmdInfoList() {
        // Read - Available Languages($22 2921))
        DiagCmdInfo    cmd222921    =    new DiagCmdInfo();
        cmd222921.mCmdType =    EDiagCmdType.CMD_222921;
        cmd222921.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222921.mId.add((byte)0x22);
        cmd222921.mId.add((byte)0x29);
        cmd222921.mId.add((byte)0x21);
        cmd222921.mRecDataMin = 0;            //パラメータなし
        cmd222921.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222921);

        // Read - Current Language($22 2922))
        DiagCmdInfo    cmd222922    =    new DiagCmdInfo();
        cmd222922.mCmdType =    EDiagCmdType.CMD_222922;
        cmd222922.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222922.mId.add((byte)0x22);
        cmd222922.mId.add((byte)0x29);
        cmd222922.mId.add((byte)0x22);
        cmd222922.mRecDataMin = 0;            //パラメータなし
        cmd222922.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222922);
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(標準API(LocationManager))
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createLocationManagerCmdInfoList() {
        // Read - GPS Signal Data($22 2812)
        DiagCmdInfo    cmd222812    =    new DiagCmdInfo();
        cmd222812.mCmdType =    EDiagCmdType.CMD_222812;
        cmd222812.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd222812.mId.add((byte)0x22);
        cmd222812.mId.add((byte)0x28);
        cmd222812.mId.add((byte)0x12);
        cmd222812.mRecDataMin = 0;            //パラメータなし
        cmd222812.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd222812);

    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(DiagHMIApp)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings("EmptyMethod")
    private void createDiagHmiAppCmdInfoList() {
        // IO-Control:Control - Screen Test Pattern($2F 500D 03)
        DiagCmdInfo    cmd2f500d03    =    new DiagCmdInfo();
        cmd2f500d03.mCmdType    =    EDiagCmdType.CMD_2F500D03;
        cmd2f500d03.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500d03.mId.add((byte)0x2f);
        cmd2f500d03.mId.add((byte)0x50);
        cmd2f500d03.mId.add((byte)0x0d);
        cmd2f500d03.mId.add((byte)0x03);
        cmd2f500d03.mRecDataMin = 1;            //パラメータ最小値
        cmd2f500d03.mRecDataMax = 1;            //パラメータ最大値

        mCmdInfoList.add(cmd2f500d03);

        // IO-Control:Return Control - Screen Test Pattern($2F 500D 00)
        DiagCmdInfo    cmd2f500d00    =    new DiagCmdInfo();
        cmd2f500d00.mCmdType    =    EDiagCmdType.CMD_2F500D00;
        cmd2f500d00.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2f500d00.mId.add((byte)0x2f);
        cmd2f500d00.mId.add((byte)0x50);
        cmd2f500d00.mId.add((byte)0x0d);
        cmd2f500d00.mId.add((byte)0x00);
        cmd2f500d00.mRecDataMin = 0;            //パラメータなし
        cmd2f500d00.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd2f500d00);

        // Routine Control:Start - Disable User Inputs($31 01 0302)
        DiagCmdInfo    cmd31010302    =    new DiagCmdInfo();
        cmd31010302.mCmdType    =    EDiagCmdType.CMD_31010302;
        cmd31010302.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31010302.mId.add((byte)0x31);
        cmd31010302.mId.add((byte)0x01);
        cmd31010302.mId.add((byte)0x03);
        cmd31010302.mId.add((byte)0x02);
        cmd31010302.mRecDataMin = 0;            //パラメータなし
        cmd31010302.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31010302);

        // Routine Control:Start - Touch Screen Test($31 01 0321)
        DiagCmdInfo    cmd31010321    =    new DiagCmdInfo();
        cmd31010321.mCmdType    =    EDiagCmdType.CMD_31010321;
        cmd31010321.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31010321.mId.add((byte)0x31);
        cmd31010321.mId.add((byte)0x01);
        cmd31010321.mId.add((byte)0x03);
        cmd31010321.mId.add((byte)0x21);
        cmd31010321.mRecDataMin = 0;            //パラメータなし
        cmd31010321.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31010321);

        // Routine Control:Request Results - Touch Screen Test($31 03 0321)
        DiagCmdInfo    cmd31030321    =    new DiagCmdInfo();
        cmd31030321.mCmdType    =    EDiagCmdType.CMD_31030321;
        cmd31030321.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31030321.mId.add((byte)0x31);
        cmd31030321.mId.add((byte)0x03);
        cmd31030321.mId.add((byte)0x03);
        cmd31030321.mId.add((byte)0x21);
        cmd31030321.mRecDataMin = 0;            //パラメータなし
        cmd31030321.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31030321);

        // Routine Control: Start - Power Down($31 01 0303)
        DiagCmdInfo cmd31010303 = new DiagCmdInfo();
        cmd31010303.mCmdType = EDiagCmdType.CMD_31010303;
        cmd31010303.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd31010303.mId.add((byte)0x31);
        cmd31010303.mId.add((byte)0x01);
        cmd31010303.mId.add((byte)0x03);
        cmd31010303.mId.add((byte)0x03);
        cmd31010303.mRecDataMin = 0;            //パラメータなし
        cmd31010303.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31010303);
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Security)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createSecurityCmdInfoList() {
        // Read - SSN(Security Serial Number)($22FF01)
        DiagCmdInfo cmd22FF01 = new DiagCmdInfo();
        cmd22FF01.mCmdType = EDiagCmdType.CMD_22FF01;
        cmd22FF01.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd22FF01.mId.add((byte)0x22);
        cmd22FF01.mId.add((byte)0xFF);
        cmd22FF01.mId.add((byte)0x01);
        cmd22FF01.mRecDataMin = 0;            //パラメータ最小値
        cmd22FF01.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd22FF01);

        // Read - SecurityKeyInstallStatus($22FF02)
        DiagCmdInfo cmd22FF02 = new DiagCmdInfo();
        cmd22FF02.mCmdType = EDiagCmdType.CMD_22FF02;
        cmd22FF02.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd22FF02.mId.add((byte)0x22);
        cmd22FF02.mId.add((byte)0xFF);
        cmd22FF02.mId.add((byte)0x02);
        cmd22FF02.mRecDataMin = 0;            //パラメータ最小値
        cmd22FF02.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd22FF02);

        // Read - Public Certificates - Regional Support($22 F111)
        DiagCmdInfo cmd22f111 = new DiagCmdInfo();
        cmd22f111.mCmdType = EDiagCmdType.CMD_22F111;
        cmd22f111.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd22f111.mId.add((byte)0x22);
        cmd22f111.mId.add((byte)0xf1);
        cmd22f111.mId.add((byte)0x11);
        cmd22f111.mRecDataMin = 0;            //パラメータ最小値
        cmd22f111.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd22f111);

        // Routine Control:Start - Write Security key($31 01 0324)
        DiagCmdInfo    cmd31010324    =    new DiagCmdInfo();
        cmd31010324.mCmdType    =    EDiagCmdType.CMD_31010324;
        cmd31010324.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31010324.mId.add((byte)0x31);
        cmd31010324.mId.add((byte)0x01);
        cmd31010324.mId.add((byte)0x03);
        cmd31010324.mId.add((byte)0x24);
        cmd31010324.mRecDataMin = 0;            //パラメータなし
        cmd31010324.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31010324);

        // Routine Control:Request Results -Write Security key($31 03 0324)
        DiagCmdInfo    cmd31030324    =    new DiagCmdInfo();
        cmd31030324.mCmdType    =    EDiagCmdType.CMD_31030324;
        cmd31030324.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd31030324.mId.add((byte)0x31);
        cmd31030324.mId.add((byte)0x03);
        cmd31030324.mId.add((byte)0x03);
        cmd31030324.mId.add((byte)0x24);
        cmd31030324.mRecDataMin = 0;            //パラメータなし
        cmd31030324.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd31030324);

        // Routine Control:Start - MELCO SPECIAL($31 01 FFF1)
        DiagCmdInfo    cmd3101FFF1    =    new DiagCmdInfo();
        cmd3101FFF1.mCmdType    =    EDiagCmdType.CMD_3101FFF1;
        cmd3101FFF1.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd3101FFF1.mId.add((byte)0x31);
        cmd3101FFF1.mId.add((byte)0x01);
        cmd3101FFF1.mId.add((byte)0xFF);
        cmd3101FFF1.mId.add((byte)0xF1);
        cmd3101FFF1.mRecDataMin = 1;            //パラメータなし
        cmd3101FFF1.mRecDataMax = 1;            //パラメータなし

        mCmdInfoList.add(cmd3101FFF1);
        
        // Read - SSN(Security Serial Number)($222975)
        DiagCmdInfo cmd222975 = new DiagCmdInfo();
        cmd222975.mCmdType = EDiagCmdType.CMD_222975;
        cmd222975.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd222975.mId.add((byte)0x22);
        cmd222975.mId.add((byte)0x29);
        cmd222975.mId.add((byte)0x75);
        cmd222975.mRecDataMin = 0;            //パラメータ最小値
        cmd222975.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd222975);

        // Read - CSR Read($222965)
        DiagCmdInfo cmd222965 = new DiagCmdInfo();
        cmd222965.mCmdType = EDiagCmdType.CMD_222965;
        cmd222965.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd222965.mId.add((byte)0x22);
        cmd222965.mId.add((byte)0x29);
        cmd222965.mId.add((byte)0x65);
        cmd222965.mRecDataMin = 0;            //パラメータ最小値
        cmd222965.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd222965);
        
        // Routine Control:Start - Clear Key Sense Pin($31 01 030A)
        DiagCmdInfo    cmd3101030a    =    new DiagCmdInfo();
        cmd3101030a.mCmdType =    EDiagCmdType.CMD_3101030A;
        cmd3101030a.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd3101030a.mId.add((byte)0x31);
        cmd3101030a.mId.add((byte)0x01);
        cmd3101030a.mId.add((byte)0x03);
        cmd3101030a.mId.add((byte)0x0A);
        cmd3101030a.mRecDataMin = 0;            //パラメータなし
        cmd3101030a.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd3101030a);
        
        // Write - ImportCertificates($2E $2969)
        DiagCmdInfo    cmd2e2969    =    new DiagCmdInfo();
        cmd2e2969.mCmdType =    EDiagCmdType.CMD_2E2969;
        cmd2e2969.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd2e2969.mId.add((byte)0x2E);
        cmd2e2969.mId.add((byte)0x29);
        cmd2e2969.mId.add((byte)0x69);
        cmd2e2969.mRecDataMin = 0;            //パラメータ最小値
        cmd2e2969.mRecDataMax = 4092;         //パラメータ最大値

        mCmdInfoList.add(cmd2e2969);
        
        // Read - ECU Identity X.509 Certificate  ($22 $F1B6)
        DiagCmdInfo    cmd22f1b6    =    new DiagCmdInfo();
        cmd22f1b6.mCmdType =    EDiagCmdType.CMD_22F1B6;
        cmd22f1b6.mFuncType =    EDiagFuncType.FUNC_BASE;
        cmd22f1b6.mId.add((byte)0x22);
        cmd22f1b6.mId.add((byte)0xF1);
        cmd22f1b6.mId.add((byte)0xB6);
        cmd22f1b6.mRecDataMin = 0;            //パラメータなし
        cmd22f1b6.mRecDataMax = 0;            //パラメータなし

        mCmdInfoList.add(cmd22f1b6);

    }


    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(ECU設定)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createEcuSettingCmdInfoList() {
        // Read - ECU Current Internal Settings($22 280C)
        DiagCmdInfo cmd22280c = new DiagCmdInfo();
        cmd22280c.mCmdType = EDiagCmdType.CMD_22280C;
        cmd22280c.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd22280c.mId.add((byte)0x22);
        cmd22280c.mId.add((byte)0x28);
        cmd22280c.mId.add((byte)0x0c);
        cmd22280c.mRecDataMin = 0;            //パラメータ最小値
        cmd22280c.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd22280c);
        
        // Write - ECU Current Internal Settings($2E 280C)
        DiagCmdInfo cmd2e280c = new DiagCmdInfo();
        cmd2e280c.mCmdType = EDiagCmdType.CMD_2E280C;
        cmd2e280c.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd2e280c.mId.add((byte)0x2e);
        cmd2e280c.mId.add((byte)0x28);
        cmd2e280c.mId.add((byte)0x0c);
        cmd2e280c.mRecDataMin = 3;            //パラメータ最小値
        cmd2e280c.mRecDataMax = 3;            //パラメータ最大値

        mCmdInfoList.add(cmd2e280c);
        
    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(Navigation)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void createNavigationCmdInfoList() {
        // Read - Navigation SW release($22 2A02)
        DiagCmdInfo cmd222a02 = new DiagCmdInfo();
        cmd222a02.mCmdType = EDiagCmdType.CMD_222A02;
        cmd222a02.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd222a02.mId.add((byte)0x22);
        cmd222a02.mId.add((byte)0x2a);
        cmd222a02.mId.add((byte)0x02);
        cmd222a02.mRecDataMin = 0;            //パラメータ最小値
        cmd222a02.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd222a02);
        
        // Read - Navigation MAP version($22 2A03)
        DiagCmdInfo cmd222a03 = new DiagCmdInfo();
        cmd222a03.mCmdType = EDiagCmdType.CMD_222A03;
        cmd222a03.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd222a03.mId.add((byte)0x22);
        cmd222a03.mId.add((byte)0x2a);
        cmd222a03.mId.add((byte)0x03);
        cmd222a03.mRecDataMin = 0;            //パラメータ最小値
        cmd222a03.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd222a03);
    
        // Read - Navigation MAP version($22 FF21)
        DiagCmdInfo cmd22ff21 = new DiagCmdInfo();
        cmd22ff21.mCmdType = EDiagCmdType.CMD_22FF21;
        cmd22ff21.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd22ff21.mId.add((byte)0x22);
        cmd22ff21.mId.add((byte)0xff);
        cmd22ff21.mId.add((byte)0x21);
        cmd22ff21.mRecDataMin = 0;            //パラメータ最小値
        cmd22ff21.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd22ff21);

    }

    // -------------------------------------------------------------------------
    /*!
        Diagコマンド情報リスト生成(FOTA)
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2020/12/18      K.Matsuo
    */
    private void createFotaCmdInfoList() {
        // Read - SCOMO - ID1($22 F1B9)
        DiagCmdInfo cmd22f1b9 = new DiagCmdInfo();
        cmd22f1b9.mCmdType = EDiagCmdType.CMD_22F1B9;
        cmd22f1b9.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd22f1b9.mId.add((byte)0x22);
        cmd22f1b9.mId.add((byte)0xf1);
        cmd22f1b9.mId.add((byte)0xb9);
        cmd22f1b9.mRecDataMin = 0;            //パラメータ最小値
        cmd22f1b9.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd22f1b9);

        // Read - A/B Sync information($22 FFA1)
        DiagCmdInfo cmd22ffa1 = new DiagCmdInfo();
        cmd22ffa1.mCmdType = EDiagCmdType.CMD_22FFA1;
        cmd22ffa1.mFuncType = EDiagFuncType.FUNC_BASE;
        cmd22ffa1.mId.add((byte)0x22);
        cmd22ffa1.mId.add((byte)0xff);
        cmd22ffa1.mId.add((byte)0xa1);
        cmd22ffa1.mRecDataMin = 0;            //パラメータ最小値
        cmd22ffa1.mRecDataMax = 0;            //パラメータ最大値

        mCmdInfoList.add(cmd22ffa1);

    }
    // -------------------------------------------------------------------------
    /*!
        CpuComManager Callback登録用コマンドリスト生成
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx      H.Kawabata
    */
    private void createCpuComCmdIdList() {
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_DIAG_REQ); //Diag要求(0xD201)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_DIAG_RES_ANS); //Diag応答受信通知(0xD283)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ); //Diag session request(0xD204)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_PROXIDATA_ANS); //ProxiData取得応答(D288h)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_INTERACTION_STATUS_NOTIFICATION); //INTERACTION status notification(8580h)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_ECU_NUMBER_ANS); //ECU Number応答(D289h)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_PNET_CONFIG_DATA_NOTIFY); //PNet Configuration Data通知(D28Dh)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_VCPU_CAN_ARCHI_TYPE_NOTIFY); //V-CPU CAN Archi Type通知(D28Eh)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_DTC_CLEAR_REQ); //DTC Clear notification(Request)(D286h)
        mCpuComCmdId.add(ComSubCpu.SC_CMD_ID_DTC_GEN_ENA_COND_REQ); //DTC General enable condition notification(Request)(D287h)
    
    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    public static ComDiagCmdInfo getInstance() {
        return M_THISINSTANCE;
    }

    // -------------------------------------------------------------------------
    /*!
        Diag受信コマンド取得
        @param            [out] Diag受信コマンド情報
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    public void getRecieveCmd(DiagCmdInfo cmdInfo) {
        cmdInfo.set(mRecieveCmd);
    }

    /**
     * Diag受信コマンドデータリスト取得.
     *
     * @param dataList [out] mDataList    Diag受信コマンドデータリスト(Id+Data)
     */
    public void getRecieveCmd(List<Byte> dataList) {
        dataList.clear();                    //格納領域初期化
        dataList.addAll(mRecieveCmd.mId);    //Id設定
        dataList.addAll(mRecieveCmd.mData);    //Data設定
    }

    /**
     * Diag受信コマンド設定.
     *
     * @param dataList [in] mDataList    Diag受信コマンドデータ
     * @return            true:成功 false:失敗
     * @see            "Diagコマンド情報リストから該当コマンドを検索しDiag受信コマンド情報を設定する"
     */
    public boolean setRecieveCmd(List<Byte> dataList) {
        boolean        ret                    =    false;
        int                i                    =    0;                            //ループカウンタ
        int                j                    =    0;                            //ループカウンタ
        int                k                    =    0;                            //ループカウンタ
        int                cmdNum            =    mCmdInfoList.size();        //管理コマンド数
        DiagCmdInfo        cmdInfo            =    new DiagCmdInfo();            //管理コマンド情報
        int                cmdIdSize        =    0;                            //管理コマンドIDサイズ
        int                reqDataSize        =    dataList.size();            //依頼データサイズ

        //Diagコマンド情報リストから該当コマンドを検索
        for (i = 0; i < cmdNum; i++) {    //管理コマンド数ループ
            //管理コマンド情報取得
            cmdInfo.clear();
            cmdInfo.set(mCmdInfoList.get(i));

            //管理コマンドIDサイズ設定
            cmdIdSize    =    cmdInfo.mId.size();

            //依頼データサイズチェック
            if (cmdIdSize > reqDataSize) {        //管理コマンドIDサイズより小さい
                //次の管理コマンドへ移行
                continue;
            }

            //コマンドID比較
            for (j = 0; j < cmdIdSize; j++) {    //管理コマンドID数ループ
                if (!cmdInfo.mId.get(j).equals(dataList.get(j))) {    //異なる
                    //ComUtil.outputDebug("ERROR Not Support");

                    //比較終了
                    break;
                }
            }

            //コマンドID一致チェック
            //noinspection StatementWithEmptyBody        //将来拡張用
            if (j == cmdIdSize) {        //コマンドID全一致の場合
                //Diag受信コマンド設定

                //管理コマンドの内容で初期化(種別,IDは管理コマンドのものを設定)
                mRecieveCmd.clear();
                mRecieveCmd.set(cmdInfo);

                //データに依頼データのものを設定
                mRecieveCmd.mData.clear();

                for (k = cmdIdSize; k < reqDataSize; k++) {
                    mRecieveCmd.mData.add(dataList.get(k));
                }

                ret = true;
                break;
            } else {
                //break;
            }
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        Diag送信コマンド情報取得
        @param            [out] Diag送信コマンド情報
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("unused")        //将来拡張用
    public void getSendCmd(DiagCmdInfo cmdInfo) {
        cmdInfo.set(mSendCmd);
    }

    /**
     * Diag送信コマンドデータリスト取得.
     *
     * @param dataList [out] mDataList    Diag送信コマンドデータリスト(Id+Data)
     */
    public void getSendCmd(List<Byte> dataList) {
        dataList.clear();                            //格納領域初期化
        dataList.addAll(mSendCmd.mId);                //Id設定
        dataList.addAll(mSendCmd.mData);            //Data設定
    }

    /**
     * Diag送信コマンド初期化.
     *
     * @see            "応答用ののDiag送信コマンド格納領域を初期化する。"
     */
    public void initSendCmd() {
        mSendCmd.clear();
    }

    /**
     * Diag送信コマンド設定(Diag内部PR設定用).
     *
     * @param dataList [in] mDataList    付加データ(ID部は不要) ※付加データなしの場合は空Listを設定
     * @see            "PR用のDiag送信コマンドを設定する。
     *                   IDはDiag受信コマンドの情報から設定するためdataListには付加データのみ設定すること
     *                   付加データなしの場合は、空Listを設定すること"
     */
    public void setSendCmdPr(List<Byte> dataList) {

        //Diag受信コマンド(要求コマンド)格納チェック
        if (mRecieveCmd.mCmdType == EDiagCmdType.CMD_NONE) {    //type未格納
            //終了
            ComUtil.outputDebug("ERROR Type Noting");
            return;
        }

        if (mRecieveCmd.mId.size() <= 0) {                    //id未格納
            //終了
            ComUtil.outputDebug("ERROR ID Noting");
            return;
        }

        //Diag受信コマンド(要求コマンド)で初期化
        mSendCmd.set(mRecieveCmd);

        //ID設定 PR応答用にSID変換
        int sid = 0; //sid
        sid = mSendCmd.mId.get(DIAG_PRANS_SID_INDEX);
        sid |= DIAG_PRANS_SID_MASK;
        mSendCmd.mId.set(DIAG_PRANS_SID_INDEX, (byte)sid);

        //付加データ設定
        mSendCmd.mData.clear();
        mSendCmd.mData.addAll(dataList);

    }

    /**
     * Diag送信コマンド設定(Diag内部NR設定用).
     *
     * @param code [in] code    NRコード
     * @see            "NR用のDiag送信コマンドを設定する。"
     */
    public void setSendCmdNr(int code) {
        //Diag受信コマンド(要求コマンド)格納チェック
        if (mRecieveCmd.mCmdType == EDiagCmdType.CMD_NONE) {    //type未格納
            //終了
            ComUtil.outputDebug("ERROR Type Noting");
            return;
        }

        if (mRecieveCmd.mId.size() <= 0) {                    //id未格納
            //終了
            ComUtil.outputDebug("ERROR ID Noting");
            return;
        }

        //初期化
        mSendCmd.clear();

        //type設定
        mSendCmd.mCmdType = mRecieveCmd.mCmdType;

        //id設定
        mSendCmd.mId.add((byte)DIAG_NRANS);                                    //0x7F設定
        mSendCmd.mId.add(mRecieveCmd.mId.get(DIAG_PRANS_SID_INDEX));    //sid設定

        //data設定
        mSendCmd.mData.add((byte)code);

    }

    /**
     * Diag送信コマンド設定(Diag内部NR設定用).
     *
     * @param dataList [in] mDataList    設定全データ(ID+Data)
     * @see            "コマンドフォーマットを意識せず全データをData部に設定する
     *                   ※ID部は空設定となる
     *                   ※受信データの状況やDiagでデータ内容を評価しない場合に本関数を使用する"
     */
    public void setSendCmdForce(List<Byte> dataList) {
        //初期化
        mSendCmd.clear();

        //付加データ設定
        mSendCmd.mData.addAll(dataList);

    }

    // -------------------------------------------------------------------------
    /*!
        サポートチェック結果確認
        @param            -
        @return            サポートチェック結果
        @note            サポートチェック結果を返す
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public boolean checkRecieveCmdSupport() {
        return (mSupportFlg);
    }

    /**
     * コマンド長サイズチェック.
     *
     * @return          コマンド長サイズチェック結果
     * @see            "コマンド長サイズチェック結果を返す"
     */
    public boolean checkRecieveCmdLength() {
        boolean        result = false;

        //m_RecieveCmdのdataサイズとm_CmdInfoListのmin,maxからチェックを行い結果を返す
        //noinspection RedundantIfStatement            //条件の明示化
        if ((mRecieveCmd.mRecDataMin <= mRecieveCmd.mData.size())
                && (mRecieveCmd.mData.size() <= mRecieveCmd.mRecDataMax)) {
            //範囲内
            result = true;
        } else {
            //範囲外
            result = false;
        }

        return (result);
    }

    /**
     * CpuComManager CB List登録用リスト設定.
     *
     * @param list [out] CpuComManager CB List登録用リスト
     * @see         "CpuComManager CB List登録用リストにCB登録に必要なCpuCommandを設定して返す"
     */
    public void setCpuComCbList(List<CpuCommand> list) {
        CpuCommand command; //CpuCommandクラス
        int cmdId = 0; //コマンドID

        //cmdとsubCmdを設定
        for (int i = 0; i < mCpuComCmdId.size(); i++) {
            //コマンドID取得
            cmdId = mCpuComCmdId.get(i);
            //CpuCommand生成
            command = new CpuCommand();
            //コマンドIDからcmdとsubCmdを設定
            command.cmd = (cmdId >> 8);
            command.subCmd = cmdId & 0xFF;
            //リストへ追加
            list.add(command);
        }
    }
}
