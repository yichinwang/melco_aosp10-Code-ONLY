/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagsystem;

import android.location.GnssStatus;
import android.location.Location;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.diagservice.DiagService;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComAppStartFunction;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdReceiver;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdSender;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagJni;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMeConfig;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComPdItem;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComScreenFunction;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComSubCpu;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComSubPartitionFunction;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.MatrixCell;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.StateTransitionMatrix;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.TmpReceiveData;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcore.DiagCore;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;

//import java.io.*;
//import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class DiagSystem extends StateTransitionMatrix {
    // *****************************************************************************
    // クラス定義
    //ProxiData情報
    private static class ProxiDataInfo {
        public final List<Byte> mVcpuData = new ArrayList<>();        //V-CPUデータ
        public final List<Byte> mMcpuData = new ArrayList<>();        //M-CPUデータ
        public int mReqDataNo = ComSubCpu.SC_CMD_PROXIDATA_DATANO_NONE; //要求DataNo

        //コンストラクタ
        public ProxiDataInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public final void clear() {
            mVcpuData.clear();
            mMcpuData.clear();
            mReqDataNo = ComSubCpu.SC_CMD_PROXIDATA_DATANO_NONE;
        }

        //データ設定
        /**
         * variable set.
         *
         * @param info ProxiDataInfo
         */
        public void set(ProxiDataInfo info) {
            clear();                                    //格納用領域クリア
            mVcpuData.addAll(info.mVcpuData);        //V-CPUデータ
            mMcpuData.addAll(info.mMcpuData);        //M-CPUデータ
            mReqDataNo = info.mReqDataNo;            //要求DataNo
        }
    }

    //ECU情報
    private static class EcuNumberInfo {
        //・V-CPUデータ
        // ・ECU Part Number:String(デフォルト:空)
        public String mEcuPartNumber;
        // ・ECU spare part number:String(デフォルト:空)
        public String mEcuSparePartNumber;
        // ・ECU Serial Number:String(デフォルト:空)
        public String mEcuSerialNumber;
        // ・ECU Hardware Number:String(デフォルト:空)
        public String mEcuHardwareNumber;
        // ・ECU Hardware Version:String(デフォルト:空)
        public String mEcuHardwareVersion;
        // ・ModelCode:byte array(デフォルト:空)
        public byte[] mModelCode;
        // ・Supplier Manufacturer ECUHardware Part Number:String(デフォルト:空)
        public String mSuppManuEcuHwPn;

        //コンストラクタ
        public EcuNumberInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public final void clear() {
            mEcuPartNumber = "";
            mEcuSparePartNumber = "";
            mEcuSerialNumber = "";
            mEcuHardwareNumber = "";
            mEcuHardwareVersion = "";
            mModelCode = new byte[0];
            mSuppManuEcuHwPn = "";
        }

        //データ設定
        /**
         * variable set.
         *
         * @param info EcuNumberInfo
         */
        public void set(EcuNumberInfo info) {
            clear();                                    //格納用領域クリア
            mEcuPartNumber = info.mEcuPartNumber;
            mEcuSparePartNumber = info.mEcuSparePartNumber;
            mEcuSerialNumber = info.mEcuSerialNumber;
            mEcuHardwareNumber = info.mEcuHardwareNumber;
            mEcuHardwareVersion = info.mEcuHardwareVersion;
            mModelCode = info.mModelCode;
            mSuppManuEcuHwPn = info.mSuppManuEcuHwPn;
        }
    }

    // *****************************************************************************
    // 定義
    private static final DiagCore M_DIAG_CORE = DiagCore.getInstance();

    //ClassName
    @SuppressWarnings("CanBeFinal")
    String mClassName = DiagService.class.getCanonicalName();

    //◇共通クラス
    private final ComDiagCmdInfo mComInfo = ComDiagCmdInfo.getInstance(); //Diag共通情報
    private final ComDiagCmdReceiver mCmdReceiver = ComDiagCmdReceiver.getInstance(); //Diagコマンド受信
    private final ComDiagCmdSender mCmdSender = ComDiagCmdSender.getInstance(); //Diag送信コマンド
    private final ComDataInfo mComDataInfo = ComDataInfo.getInstance(); //System停止時初期化データ管理
    private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance(); //System停止時未初期化データ管理
    private final TmpReceiveData mTmpReceiveData = TmpReceiveData.getInstance();                    //テンポラリ情報
    private final ComMeConfig mComMeConfig = ComMeConfig.getInstance(); //ME_Config情報

    //◇タイマー関連
    //Session関連
    private Timer mAnsTimer = null;         //応答待ちタイマー
    private Timer mRestryTimer = null;     //リトライタイマー
    private int mRetryCnt = 0;              //リトライカウンター
    private static final int STARTDIAGENGINEERINGMODE_RETRY_MAX = (20);     //リトライ回数(startDiagEngineeringMode)
    private static final int ENDDIAGENGINEERINGMODE_RETRY_MAX = (20);       //リトライ回数(endDiagEngineeringMode)
    //ProxiData関連
    private Timer mProxiDataTimer = null;                       //ProxiData取得応答監視タイマー
    private int mProxiDataRetryCnt = 0;                         //リトライカウンター
    private static final int PROXIDATA_RETRY_MAX = (3);       //リトライ回数
    private static final int PROXIDATA_TIMEOUT = ComDefine.COM_DIAG_TIME_5S; //応答タイムアウト値
    //ECU情報関連
    private Timer mEcuNumberTimer = null;                       //ECU Number応答監視タイマー
    private int mEcuNumberRetryCnt = 0;                         //リトライカウンター
    private static final int ECUNUMBER_RETRY_MAX = (3);       //リトライ回数
    private static final int ECUNUMBER_TIMEOUT = ComDefine.COM_DIAG_TIME_5S; //応答タイムアウト値
    //Radio接続監視
    private Handler mRadioConnectTimerHandler = new Handler();  // Radio接続監視タイマー
    private Runnable mRadioConnectRunnable = null;              // 監視タイマーRunnable変数
    private boolean mRadioConnectWorkingFlg = false;            // true : 動作中, false : 停止中
    private int mRadioConnectRetryCount = 0;                 // RadioService接続監視リトライカウンター
    private static final int RADIO_CONNECT_RETRY_MAX = (5);  // リトライ回数
    private static final int RADIO_CONNECT_RETRY_TIMEOUT = ComDefine.COM_DIAG_TIME_1S;  // タイムアウト値

    //◇Ignition_Off関連
    //Ignition(LTM_OperationalModeSts.Info) : Atl
    private static final byte LTM_OPERATIONAL_MODE_STS_INITIALIZATION        = (0x00);   //Initialization
    private static final byte LTM_OPERATIONAL_MODE_STS_IGNITION_OFF          = (0x02);   //Ignition_Off
    private static final byte LTM_OPERATIONAL_MODE_STS_IGNITION_ON           = (0x04);   //Ignition_On
    private static final byte LTM_OPERATIONAL_MODE_STS_IGNITION_PRE_START    = (0x05);   //Ignition_Pre_Start
    private static final byte LTM_OPERATIONAL_MODE_STS_IGNITION_START        = (0x06);   //Ignition_Start
    private static final byte LTM_OPERATIONAL_MODE_STS_IGNITION_CRANKING     = (0x07);   //Ignition_Cranking
    private static final byte LTM_OPERATIONAL_MODE_STS_IGNITION_ON_ENGINE_ON = (0x08);   //Igntion_On_Engine_On
    private static final byte LTM_OPERATIONAL_MODE_STS_IGNITION_PRE_OFF      = (0x0A);   //Ignition_Pre_Off
    private static final byte LTM_OPERATIONAL_MODE_STS_SNA                   = (0x0F);   //SNA

    //Ignition(LTM_OperationalModeSts.Info) : Pnet
    private static final byte LTM_OPERATIONAL_MODE_STS_PNET_IGN_LK           = (0x00);   //IGN_LK
    private static final byte LTM_OPERATIONAL_MODE_STS_PNET_IGN_ACC          = (0x03);   //IGN_ACC(IGN_OFF_ACC)
    private static final byte LTM_OPERATIONAL_MODE_STS_PNET_IGN_RUN          = (0x04);   //IGN_RUN
    private static final byte LTM_OPERATIONAL_MODE_STS_PNET_IGN_START        = (0x05);   //IGN_START
    private static final byte LTM_OPERATIONAL_MODE_STS_PNET_SNA              = (0x07);   //SNA

    //◇ECU情報関連
    private final EcuNumberInfo mEcuNumberInfo = new EcuNumberInfo();              //ECU情報
    //◇ProxiData関連
    private final ProxiDataInfo mProxiDataInfo = new ProxiDataInfo();              //ProxiData情報

    //Screen機能関連
    private final Handler mScreenTimerHandler = new Handler(); //Screen機能用ハンドラータイマー
    private Runnable mScreenTimerRunnable = null;              // 監視タイマーRunnable変数
    
    //TBM監視機能関連
    private final Handler mTbmCheckTimerHandler = new Handler(); //TBM監視機能用ハンドラータイマー
    private Runnable mTbmCheckRunnable = null;      // 監視タイマーRunnable変数
    private boolean mTbmCheckWorkingFlg = false;    // true: 動作中, false:停止中
    private boolean mTbmMonitorEnableFlg = true;    // true:監視する, false:監視しない
    
    // USBMediaHUBPort監視機能関連
    private final Handler mUmhPortCheckTimerHandler = new Handler(); // USBMediaHub監視機能
    private Runnable mUmhPortCheckRunnable = null;                   // 監視タイマーRunnable変数
    private boolean mUmhPortCheckWorkingFlg = false;  // true: 動作中, false:停止中
    private boolean mUmhPortMonitorEnableFlg = true;  // true:監視する, false:監視しない
    public int     mUmhIgnoreOccurCnt = 0;            // OCCUR送信を無視続ける。(15秒未満(mUmhIgnoreOccurCnt=1～4)は無視する。)

    // DTC共通Flag関連
    private int     mDtcCheckSend858eFlg = 0;    // 0:未送信, 1:送信済み
    private int     mDtcCheckIgnFlg = 0;         // 0:IgnOff, 1:IgnOn
    private boolean mDtcNotifyEnableFlg = true;  // true:送信許可, false:送信禁止
    // DTC制御VehicleModel
    private static final String DTC_CTRL_VM_TOROMCA   = "Toro MCA";
    private static final String DTC_CTRL_VM_COMPASS   = "Compass";
    private static final String DTC_CTRL_VM_GCHEROKEE = "G.Cherokee";
    private static final String DTC_CTRL_VM_RENEGADE  = "Renegade";
    private static final String DTC_CTRL_VM_363       = "363";         // "376"を含む
    private static final String DTC_CTRL_VM_598       = "598";
    private static final String DTC_CTRL_VM_DT        = "DT";

    //◇PartNumber取得関連
    //MODEL_CODEデフォルト文字列
    private static final String MODEL_CODE_DEFAULT = "DEFAULT";
    //MODEL_CODE異常時設定文字列
    private static final String MODEL_CODE_UNKNOWN = "GetFromHU";
    ////DIAG_PN_TABLEデータ 読み込み先パス
    private static final String DIAG_PNL_TBL_PATH = "/vendor/etc/ProjectConfig/DIAG_PN_TABLE.CSV";
    //private static final String DIAG_PNL_TBL_PATH = "/sdcard/DIAG_PN_TABLE.CSV"; //PCデバッグ用
    //MODEL_CODEサイズ
    private static final int DIAG_MODEL_CODE_SIZE = 6;

    // CSV Position
    // <補足> CSVファイル内のCAN_ARCHIはDiagServiceでは使用しないため無視する。
    @SuppressWarnings("unused")        //将来拡張用
    private static final int DIAG_PN_TBL_POS_MODEL_CODE   = 0;
    private static final int DIAG_PN_TBL_POS_CODEP_ECU_PN = 1;
    private static final int DIAG_PN_TBL_POS_CODEP_SW_PN  = 2;
    private static final int DIAG_PN_TBL_POS_EBOM_ECU_PN  = 3;
    private static final int DIAG_PN_TBL_POS_EBOM_SW_PN   = 4;
    private static final int DIAG_PN_TBL_POS_CAN_ARCHI    = 5;   // DiagServiceでは使用しないが便宜上位置定義する。
    private static final int DIAG_PN_TBL_POS_SXM_PRESENCE = 6;
    private static final int DIAG_PN_TBL_POS_VEHICLE_NAME = 7;   
    private static final int DIAG_PN_TBL_POS_RAW_HWID     = 8;   
    private static final int DIAG_PN_TBL_FIELD_NUM        = 8;   // 必須となるデータ数。(VEHICLE_NAMEまでは必ずあるものとする。RawHWIDがなくても取得可能とする。)
    
	// RawHWIDの取り出しBit(ID0-ID9の内、チェックが必要なのは、ID6-ID9である。)
    private static final int DIAG_PN_TBL_RAW_HWID_BIT_SHIFT = 6;

    // PartnumberLengthMax
    private static final int DIAG_PN_LEN_CODEP_ECU_PN = 11;
    private static final int DIAG_PN_LEN_CODEP_SW_PN  = 11;
    private static final int DIAG_PN_LEN_EBOM_ECU_PN  = 10;
    private static final int DIAG_PN_LEN_EBOM_SW_PN   = 10;

    // Partnumber情報
    private final ComResidentDataInfo.DiagPartsNumberInfo mPnInfo = new ComResidentDataInfo.DiagPartsNumberInfo();

    // GeographicalRegion情報
    // featuresetservice/Constants.java と同一の並びとしている。
    enum GeographicalRegion {
        NA,
        C_AMERICA,
        N_AMERICA,
        S_AMERICA,
        CARIBBEAN,
        EUROPE,
        AFRICA,
        MIDDLE_EAST,
        INDIA,
        C_ASIA,
        SE_ASIA,
        CHINA,
        JAPAN,
        KOREA,
        OCEANIA,
        ANTARTICA,
    }

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final DiagSystem M_THISINSTANCE = new DiagSystem();

    // *****************************************************************************
    //
    //
    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public static DiagSystem getInstance() {
        return M_THISINSTANCE;
    }


    //ILL
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxIll extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    //NOP
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxNop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    //Process起動
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxProcessStart extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・StartUp要求→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_STARTUP_REQ, param1, param2);
        }
    }

    //StartUp応答
    class MtxStartUpAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能開始処理
            //・他Service開始手続き(バインド&コールバック登録など)(RadioService以外)　★QA
            //    ・VehiclePowerManager
            //        ・バインド:
            //        ・コールバック登録 (外)アプリ起動通知→VehiclePowerManager
            //            void subscribe( lisner IVehiclePowerServiceListener )
            //    ・CpuComService
            //        ・バインド
            //        ・コールバック登録 (外)CPU間コマンド登録→CPUComManager
            //            subscribeListCB(List<CpuCommond>,ICpuComServiceListener&)
            //    ・標準API(LocationManager)
            //        ・コールバック登録 (外)LocationUpdates通知開始→LocatorManager
            //            void requestLocationUpdates (
            //                provider = GPS_PROVIDER, minTime = 10000,
            //                minDistance = 10, listener = this　)
            //    ・AudioModeManager
            //        ・バインド:
            //        ・コールバック登録 ★QA
            //    ・VehicleConfigManager
            //        同期型のためバインド&コールバック登録不要(使用時にインスタンス生成) ★QA
            //    ・PhoneService
            //        同期型のためバインド&コールバック登録不要(使用時にインスタンス生成) ★QA
            //    ・MediaService
            //        ・バインド
            //        ・コールバック登録 ★QA
            //    ・CameraService
            //        ・バインド
            //        ・コールバック登録 ★QA
            //    ・DiagHmiApp
            //        ・バインド
            //        ・コールバック登録
            UserInterface.getInstance().registerProc();

            //・状態：→運用中
            setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);
        }
    }

    //ShutDown応答
    class MtxShutdownAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            VehiclePowerServiceManager vpm;

            //生成
            vpm = VehiclePowerServiceManager.getInstance();

            //・内部情報初期化
            initProxiDataTimer();       //・ProxiData取得応答監視タイマー停止
            mProxiDataInfo.clear();   //・CPU間データ補正情報初期化
            initEcuNumberTimer();       //・ECU情報応答監視タイマー停止
            mEcuNumberInfo.clear();   //・CPU間データ補正情報初期化

            //・共通情報初期化(Location以外)
            mComInfo.initialize(); //Diag共通情報
            mComDataInfo.initialize(); //System停止時初期化データ管理

            //．(外)アプリ状態通知(ストップ完了)→VehiclePowerManager
            //    void stopProcessingComplete()
            try {
                vpm.stopCompleteApp(mClassName);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            //★QA 停止・再開時の処理内容
            //停止・再開時の他Serviceの挙動や仕様を加味して検討が実施内容の検討が必要
            //(Session開始中での停止＆再開時のRadioServiceへの設定要否など)
        }
    }

    //ReStart応答
    class MtxRestartAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能再開処理
            //・V-CPU間起動時処理実施
            vcpuStartupProc();

            //・状態：→運用中
            setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);
        }
    }

    //Process終了
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxProcessEnd extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・他Service停止手続き(アンバインド＆コールバック停止など)(RadioService以外)　★QA
            //    ・VehiclePowerManager
            //       ・アンバインド
            //       ・コールバック停止
            //            void unsubscribe( void  )
            //    ・CpuComService
            //       ・アンバインド
            //       ・コールバック停止 (外)CPU間コマンド解除→CPUComManager ★QA
            //            unsubscribeCB(CpuCommond,ICpuComServiceListener&)
            //    ・標準API(LocationManager)
            //       ・コールバック停止 (外)LocationUpdates停止→LocatorManager
            //            void  removeUpdates(LocationListener listener)
            //    ・AudioModeManager
            //       ・アンバインド
            //       ・コールバック停止 ★QA
            //    ・VehicleConfigManager
            //        同期型のためアンバインド&コールバック停止不要 ★QA
            //    ・PhoneService
            //        同期型のためアンバインド&コールバック停止不要 ★QA
            //    ・MediaService
            //       ・アンバインド
            //       ・コールバック停止 ★QA
            //    ・CameraService
            //       ・アンバインド
            //       ・コールバック停止 ★QA
            //    ・DiagHmiApp
            //        ・アンバインド
            //        ・コールバック停止
        }
    }

    //(外)アプリ開始通知(運用中, 運用中(DIAG要求中))
    class MtxOnAppStart extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            //CpuComManager接続確立
            UserInterface.getInstance().connectToCpuComService();

            //アプリ開始時登録処理
            UserInterface.getInstance().appStartProc();

            //・V-CPU間起動時処理実施
            vcpuStartupProc();

        }
    }

    //(外)アプリ開始通知(System停止中)
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxOnAppStartStop extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            if(!UserInterface.getInstance().isCpuCommConnected()){
                ComUtil.outputDebug("Execute onAppStart() processing.");
                //CpuComManagerとの接続がまだのため、他モジュールとの接続処理を実施する。
                //CpuComManager接続確立
                UserInterface.getInstance().connectToCpuComService();

                //アプリ開始時登録処理
                UserInterface.getInstance().appStartProc();

            }

            //・ReStart要求→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_RESTART_REQ, param1, param2);
        }
    }

    //(外)アプリ停止通知(運用中, 運用中(DIAG要求中))
    class MtxOnAppStop extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            ComUtil.outputDebug("onAppStop(Working, Working(requesting diag))");
            
            // Runnable系タイマー停止
            stopRunnableTimers();
            
            // PNet向けShutdown時のデータ更新処理
            func_Shutdown_updateDataforPnet();
            
            //．機能停止処理
            //．ShutDown要求→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_SHUTDOWN_REQ, param1, param2);
            //・状態：→System停止中
            setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_STOP);
            // DTC監視を停止する。
            stopDtcTimer();
            // IgnitionOn通知で動作できない様に、Diag起動完了通知(858eh)をV-CPUへ送信したことを忘れる。
            mDtcCheckSend858eFlg = 0;

        }
    }

    //(外)アプリ停止通知(System停止中)
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxOnAppStopStop extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            VehiclePowerServiceManager vpm;

            //生成
            vpm = VehiclePowerServiceManager.getInstance();

            //・(外)アプリ状態通知(ストップ完了)→VehiclePowerManager
            //    void stopProcessingComplete()
            try {
                vpm.stopCompleteApp(mClassName);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    //(外)アプリ再開通知(Resume)(運用中, 運用中(DIAG要求中))
    class MtxOnAppResume extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            //・V-CPU間起動時処理実施
            vcpuStartupProc();
        }
    }

    //(外)アプリ再開通知(Resume)(System停止中)
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxOnAppResumeStop extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            //．ReStart要求→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_RESTART_REQ, param1, param2);
        }
    }

    //(外)アプリ再開通知(Restart)(運用中, 運用中(DIAG要求中))
    class MtxOnAppRestart extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            //・V-CPU間起動時処理実施
            vcpuStartupProc();
        }
    }

    //(外)アプリ再開通知(Restart)(System停止中)
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxOnAppRestartStop extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            //．ReStart要求→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_RESTART_REQ, param1, param2);
        }
    }

    //(外)INTERACTION status notification
    class MtxOnReceiveCmd8580 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            CpuCommand cpuCommand;      //受信コマンド情報

            //テンポラリから受信コマンド情報取得
            //cpuCommand = mTmpReceiveData.getOnReceiveCmd();
            cpuCommand = mTmpReceiveData.getOnReceiveCmd8580();

            //nullチェック
            if (cpuCommand.data == null) {
                ComUtil.outputDebug("Error cpuCommand.data is null");
                //・以降の処理実施せず終了
                return;
            }

            //受信データサイズチェック
            if (cpuCommand.data.length != ComSubCpu.SC_CMD_INTERACTION_STATUS_NOTIFICATION_DATA_SIZE) {
                ComUtil.outputDebug("Error cpuCommand.data.length:" + cpuCommand.data.length);
                //・以降の処理実施せず終了
                return;
            }

            //Ignition(LTM_OperationalModeSts.Info) 取得
            byte ltmOperationalModeSts = cpuCommand.data[1];
            // IGNITION_OFF系に限定してログ出力するため、この時点はコメントアウトする。
            //ComUtil.outputDebug("Ignition(LTM_OperationalModeSts.Info):0x"
            //        + String.format("%02x", ltmOperationalModeSts));

            // DisableUserInputsの判定
            switch (ltmOperationalModeSts) {
                case LTM_OPERATIONAL_MODE_STS_IGNITION_OFF:
                case LTM_OPERATIONAL_MODE_STS_IGNITION_PRE_OFF:
                case LTM_OPERATIONAL_MODE_STS_SNA:
                case LTM_OPERATIONAL_MODE_STS_PNET_IGN_LK:
                case LTM_OPERATIONAL_MODE_STS_PNET_IGN_ACC:
                case LTM_OPERATIONAL_MODE_STS_PNET_SNA:
                    //・[Data[1]:Ignition(LTM_OperationalModeSts.Info) = Ignition_Off(0x02)]
                    //・[Data[1]:Ignition(LTM_OperationalModeSts.Info) = Ignition_Pre_Off(0x0A)]
                    //・[Data[1]:Ignition(LTM_OperationalModeSts.Info) = SNA(0x0F)]
                    //・[Data[1]:Ignition(LTM_OperationalModeSts.Info) = IGN_LK(0x00)]
                    //・[Data[1]:Ignition(LTM_OperationalModeSts.Info) = IGN_ACC(IGN_OFF_ACC)(0x03)]
                    //・[Data[1]:Ignition(LTM_OperationalModeSts.Info) = SNA(Pnet)(0x07)]
                    //    ・IgnitionOff処理実施
                    ComUtil.outputDebug("Ignition(LTM_OperationalModeSts.Info):0x"
                                      + String.format("%02x", ltmOperationalModeSts));
                    runIgnitionOff();
                    break;
                default:
                    //・[上記以外]
                    //    以降の処理実施せず終了。
                    break;
            }
        
            // DTCの判定
            switch (ltmOperationalModeSts) {
                case LTM_OPERATIONAL_MODE_STS_IGNITION_OFF:
                case LTM_OPERATIONAL_MODE_STS_SNA:
                case LTM_OPERATIONAL_MODE_STS_PNET_IGN_LK:
                case LTM_OPERATIONAL_MODE_STS_PNET_IGN_ACC:
                case LTM_OPERATIONAL_MODE_STS_PNET_SNA:
                    //    ・IgnitionOff処理実施
                    //ComUtil.outputDebug("TBM Check: Ignition(LTM_OperationalModeSts.Info):0x"
                    //                  + String.format("%02x", ltmOperationalModeSts));
                    //     DTCの監視タイマーを止める
                    if(mDtcCheckIgnFlg == 1){
                        // IgnOn状態なのでDTC Timerを止める。
                        stopDtcTimer();
                        mDtcCheckIgnFlg = 0;    // Set IgnOff
                        // V-CPUに必ずUSBMediaHUBのNOT_TESTEDを送信する。
                        forceSendUmhAllPortDtcStatus();
                    }
                    break;
                
                case LTM_OPERATIONAL_MODE_STS_IGNITION_ON:
                case LTM_OPERATIONAL_MODE_STS_IGNITION_ON_ENGINE_ON:
                //case LTM_OPERATIONAL_MODE_STS_PNET_IGN_RUN:  // IGNITION_ONと同値であるためビルドエラーとなる。回避のためにこのCaseをコメントアウトで残す。
                    if(mDtcCheckSend858eFlg == 1){
                        // 858E送信後にIgnOnが来たら監視処理を開始する。
                        checkTbmStatus();          // ForTBM
                        checkUmhPortDtcStatus();   // ForUSB Media Hub
                    }
                    mDtcCheckIgnFlg = 1; // Set IgnOn
                    break;
                
                default:
                    //・[上記以外]
                    //    以降の処理実施せず終了。
                    break;
            }
        }
    }

    //(外)PNet Configuration Data通知
    class MtxOnReceiveCmdD28D extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            CpuCommand cpuCommand;      //受信コマンド情報
            int setResult;              //PROXIデータ設定Result

            //テンポラリから受信コマンド情報取得
            //cpuCommand = mTmpReceiveData.getOnReceiveCmd();
            cpuCommand = mTmpReceiveData.getOnReceiveCmdD28D();

            //nullチェック
            if (cpuCommand.data == null) {
                ComUtil.outputDebug("Error cpuCommand.data is null");
                //・以降の処理実施せず終了
                return;
            }

            //受信データサイズチェック
            if (cpuCommand.data.length != ComSubCpu.SC_CMD_PNET_CONFIGURATION_NOTIFICATION_DATA_SIZE) {
                ComUtil.outputDebug("Error cpuCommand.data.length:" + cpuCommand.data.length);
                //・以降の処理実施せず終了
                return;
            }
            
            //データ設定
            //byte[] proxiData = new byte[ComDefine.COM_PNET_PROXI_SIZE];
             //System.arraycopy(cpuCommand.data, 1,  // コピー元
            //                 proxiData, 0,        // コピー先
            //                 ComDefine.COM_PNET_PROXI_SIZE);    // サイズ

            setResult = ComPdItem.getInstance().setPnetProxiData(cpuCommand.data);
            if(setResult == 0xD28F){
                // PNet PROXI Update NotifitcationをV-CPUへ送信する。
                List<Byte> sendData = new ArrayList<>();                         //送信データ
                sendData.clear();
                // dataはないため、そのまま通知のみ送信する。
                ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_PNET_PROXI_UPDATE_NOTIFICATION, sendData);        //送信
                
            }
        }
    }

    //(外)V-CPU CAN Archi Type通知
    class MtxOnReceiveCmdD28E extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            CpuCommand cpuCommand;      //受信コマンド情報

            //テンポラリから受信コマンド情報取得
            //cpuCommand = mTmpReceiveData.getOnReceiveCmd();
            cpuCommand = mTmpReceiveData.getOnReceiveCmdD28E();

            //nullチェック
            if (cpuCommand.data == null) {
                ComUtil.outputDebug("Error cpuCommand.data is null");
                //・以降の処理実施せず終了
                return;
            }
        	
        	ComUtil.outputDebug("CAN Archi from V-CPU : " + cpuCommand.data[0]);
            //データ設定
            ComResidentDataInfo.getInstance().setVcpuCanArchi(cpuCommand.data[0]);
            
        }
    }

    //(外)ECU Number応答
    class MtxOnReceiveCmdD289Ans extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            //ECU Number応答受信処理実施
            runEcuNumberAns();
        }
    }

    //(外)ProxiData取得応答
    class MtxOnReceiveCmdD288Ans extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            //・ProxiData取得応答受信処理実施
            runProxiDataAns();
        }
    }

    //(外)DiagSession要求
    class MtxOnReceiveCmdD204Req extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            CpuCommand cpuCommand;      //受信コマンド情報
            int sessionInfo;            //セッション情報
            int result = 0; //結果

            //初期化
            sessionInfo = 0;
            initTimer();
            //タイマー生成
            mAnsTimer = new Timer();
            mRestryTimer = new Timer();

            //セッション要求処理
            runSessionReq();
        }
    }

    //(外)DiagMode開始応答(結果)
    class MtxOnModeStart extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            int result; //結果
            List<Byte> data = new ArrayList<>(); //DiagSession応答用付加データ
            int sessionInfo; //セッション情報

            //初期化
            result = 0;
            sessionInfo = ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT;
            data.clear();
            initTimer();

            //テンポラリからDiagMode開始応答(結果)を取得
            result = mTmpReceiveData.getOnModeStart();

            if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                //[mResult=成功]
                //・(外)Diversity設定(PHASEDIVERSITY_TYPE_OFF)→RadioService
                //  int setPhaseDiversity(phaseDiversityType=PHASEDIVERSITY_TYPE_OFF)
                try {
                    int ret;
                    ret = mComResidentDataInfo.getRadioServiceInterface().setPhaseDiversity(
                            RadioConstants.PhaseDiversityType.PHASEDIVERSITY_TYPE_OFF);
                    ComUtil.outputDebug("setPhaseDiversity(OFF) result = " + ret);
                    if (ret != RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                        //  ・[戻り値 != 成功]
                        //    ・(外)DiagSession応答→V-CPU
                        //      sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                        //要求セッション情報取得
                        sessionInfo = mComDataInfo.getReqSession();
                        //付加データ設定
                        data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                        data.add((byte) sessionInfo); //Session
                        data.add((byte)0x00); //Reserved
                        //送信(D284h)
                        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                    } else {
                        //  ・[戻り値 = 成功]
                        //    ・DIAGセッション要求→Core機能
                        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ,
                                param1, param2);
                    }
                } catch (RemoteException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("setPhaseDiversity(OFF) error");
                    //要求セッション情報取得
                    sessionInfo = mComDataInfo.getReqSession();
                    //付加データ設定
                    data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                    data.add((byte) sessionInfo); //Session
                    data.add((byte)0x00); //Reserved
                    //送信(D284h)
                    ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                }
            } else {
                //[mResult !=成功]
                // ・(外)DiagSession応答→V-CPU
                //      sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                //要求セッション情報取得
                sessionInfo = mComDataInfo.getReqSession();
                //付加データ設定
                data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                data.add((byte) sessionInfo); //Session
                data.add((byte)0x00); //Reserved
                //送信(D284h)
                ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
            }
        }
    }

    //(外)DiagMode終了応答(結果)
    class MtxOnModeEnd extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            int result;         //結果
            List<Byte> data = new ArrayList<>(); //DiagSession応答用付加データ
            int sessionInfo;            //セッション情報

            //初期化
            result = 0;
            sessionInfo = ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT;
            data.clear();
            initTimer();

            //テンポラリからDiagMode終了応答(結果)を取得
            result = mTmpReceiveData.getOnModeEnd();

            if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                //[mResult=成功]
                //・(外)Diversity設定(PHASEDIVERSITY_TYPE_AUTO)→RadioService
                //  int setPhaseDiversity(phaseDiversityType=PHASEDIVERSITY_TYPE_AUTO)
                try {
                    int ret;
                    ret = mComResidentDataInfo.getRadioServiceInterface().setPhaseDiversity(
                            RadioConstants.PhaseDiversityType.PHASEDIVERSITY_TYPE_AUTO);
                    ComUtil.outputDebug("setPhaseDiversity(AUTO) result = " + ret);

                    if (ret != RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                        //  ・[戻り値 != 成功]
                        //    ・(外)DiagSession応答→V-CPU
                        //      sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                        //要求セッション情報取得
                        sessionInfo = mComDataInfo.getReqSession();
                        //付加データ設定
                        data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                        data.add((byte) sessionInfo); //Session
                        data.add((byte)0x00); //Reserved
                        //送信(D284h)
                        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                    } else {
                        //  ・[戻り値 = 成功]
                        //    ・DIAGセッション要求→Core機能
                        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ,
                                param1, param2);
                    }
                } catch (RemoteException e) {
                    e.printStackTrace();
                    ComUtil.outputDebug("setPhaseDiversity(AUTO) error");
                    //要求セッション情報取得
                    sessionInfo = mComDataInfo.getReqSession();
                    //付加データ設定
                    data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                    data.add((byte) sessionInfo); //Session
                    data.add((byte)0x00); //Reserved
                    //送信(D284h)
                    ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                }
            } else {
                //[mResult !=成功]
                // ・(外)DiagSession応答→V-CPU
                //      sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                //要求セッション情報取得
                sessionInfo = mComDataInfo.getReqSession();
                //付加データ設定
                data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                data.add((byte) sessionInfo);
                data.add((byte)0x00); //Reserved
                //送信(D284h)
                ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
            }
        }
    }

    //DIAGセッション応答
    class MtxOnReceiveCmdD204Ans extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            Byte result;     //結果
            int session;        //セッション情報
            List<Byte> data = new ArrayList<>(); //DiagSession応答用付加データ

            //初期化
            result = ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES;
            session = ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT;
            data.clear();

            //応答セッション情報を取得
            result = mComDataInfo.getSessionResult();

            //・(外)DiagSession応答→V-CPU
            //    sendCmd(CmdID = D284h, Result=共通情報(応答Session情報-結果), Session = 共通情報(要求Session))
            //要求セッション情報取得
            session = mComDataInfo.getReqSession();
            //付加データ設定
            data.add(result); //Result=共通情報(応答Session情報-結果)
            data.add((byte) session); //Session = 共通情報(要求Session)
            data.add((byte)0x00); //Reserved
            //送信(D284h)
            ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);

            if (result.equals(ComDefine.COM_DIAG_SESSION_RESULT_NORMAL)) {
                //・[共通情報(応答Session情報-結果)　= 成功(OK(0x01))時]
                //    ・共通情報(確定Session情報-Session)更新
                //        共通情報(要求Session情報-Session)で更新する
                //要求セッション情報を取得
                session = mComDataInfo.getReqSession();
                //確定セッション情報更新
                mComDataInfo.setConfSession(session);
            }
        }
    }

    //(外)Diag要求
    class MtxOnReceiveCmdD201Req extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            ComDefine.EComDiagResult ret;
            CpuCommand cpuCommand;
            int i;

            ret = ComDefine.EComDiagResult.RESULT_CONTINUE;
            //cpuCommand = mTmpReceiveData.getOnReceiveCmd();
            cpuCommand = mTmpReceiveData.getOnReceiveCmdD201();
            i = 0;

            //内部SubCpuCmdEventへ変換
            ComSubCpu.SubCpuCmdEvent ev;
            ev = new ComSubCpu.SubCpuCmdEvent();
            ev.mId = (((cpuCommand.cmd & 0xFF) << 8) | (cpuCommand.subCmd & 0xFF));       //cmd+mSubCmd
            if (cpuCommand.data != null) {
                for (i = 0; i < cpuCommand.data.length; i++) {
                    ev.mData.add(cpuCommand.data[i]);
                }
            }

            //・共通情報(要求Diagコマンド情報(データ))更新
            //・(外)Diag要求受信通知→V-CPU
            //    sendCmd(CmdID = D282h)
            ret = mCmdReceiver.onSubCpuCmdEvent(ev);

            //[要求Diagコマンド受信完了時]
            //・共通情報(要求Diagコマンド情報(機能種別))設定
            //・共通情報(要求Diagコマンド情報(コマンド種別))設定
            //・Diagコマンド要求→Core機能
            //・状態：→運用中(DIAG要求中)

            //[要求Diagコマンド受信NG時]
            //・共通情報(要求Diagコマンド情報)初期化
            //・共通情報(応答Diagコマンド情報)初期化
            switch (ret) {
                case RESULT_OK:                //完了OK
                    M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ,
                                             param1, param2);        //Diagコマンド要求→Core機能
                    setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_DIAGRUN);        //状態：→運用中(DIAG要求中)
                    break;
                case RESULT_NG:                //完了NG
                    //初期化
                    mComInfo.initialize();                //共通情報
                    mCmdReceiver.initialize();                //Diagコマンド受信
                    mCmdSender.initialize();                //Diagコマンド送信
                    break;
                case RESULT_CONTINUE:        //継続
                default:
                    break;
            }
        }
    }

    //Diagコマンド応答(結果)
    class MtxOnReceiveCmdD201Ans extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

            //[未送信 応答Diagコマンドあり時]
            //・(外)Diag応答→V-CPU
            //    sendCmd(CmdID = D281h)
            //
            //[未送信 応答Diagコマンドなし(送信完了)時]
            //NOP
            mCmdSender.startSendCmd();
        }
    }

    //(外)Diag応答受信通知
    class MtxOnReceiveCmdD283Notify extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            ComDefine.EComDiagResult ret;
            CpuCommand cpuCommand;
            ComSubCpu.SubCpuCmdEvent ev;

            ret = ComDefine.EComDiagResult.RESULT_CONTINUE;
            //cpuCommand = mTmpReceiveData.getOnReceiveCmd();
            cpuCommand = mTmpReceiveData.getOnReceiveCmdD283();
            ev = new ComSubCpu.SubCpuCmdEvent();

            //内部SubCpuCmdEventへ変換
            ev.mId = (((cpuCommand.cmd & 0xFF) << 8) | (cpuCommand.subCmd & 0xFF));       //cmd+mSubCmd
            int i = 0;
            if (cpuCommand.data != null) {
                for (i = 0; i < cpuCommand.data.length; i++) {
                    ev.mData.add(cpuCommand.data[i]);
                }
            }

            //[未送信 応答Diagコマンドあり時]
            //・(外)Diag応答送信→V-CPU
            //        sendCmd(CmdID = D281h)
            //
            //[未送信 応答Diagコマンドなし(送信完了)時]
            //・共通情報(要求Diagコマンド情報)初期化
            //・共通情報(応答Diagコマンド情報)初期化
            //・状態：→運用中

            //Diagコマンド送信クラスへ展開
            ret = mCmdSender.onSubCpuCmdEvent(ev);

            switch (ret) {
                case RESULT_OK:                //完了OK
                case RESULT_NG:                //完了NG
                    //初期化
                    initializeCommon();        //共通クラス
                    setState(ComMtxDefine.MtxStateSystemMatrix.MTX_STATE_RUN);
                    break;
                case RESULT_CONTINUE:        //継続
                default:
                    break;
            }

        }
    }

    //(外)LocationChanged通知
    class MtxOnLocationChanged extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            Location locInfo;
            //テンポラリから情報取得
            locInfo = mTmpReceiveData.getOnLocationInfo();
            //・共通情報(Location)更新
            mComResidentDataInfo.setLocationInfo(locInfo);
        }
    }

    //(外)AudioSource取得応答
    class MtxOnResponse extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            TmpReceiveData.ResponseInfo rcvInfo;
            //テンポラリから情報取得
            rcvInfo = mTmpReceiveData.getOnResponse();
            //・共通情報(Response)更新
            mComDataInfo.setResponse(rcvInfo);
            //・(外)AudioSource取得応答→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRESPONSE,
                    param1, param2);
        }
    }

    //(外)FM受信品質取得応答
    class MtxOnSignalQualityFm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・共通情報(付加データ)設定
            List<DiagFmSignalQuality> qualitys;
            //テンポラリから情報取得
            qualitys = mTmpReceiveData.getOnSignalQualityFm();
            //・共通情報(qualitys)更新
            mComDataInfo.setSignalQualityFm(qualitys);
            //・(外)FM受信品質取得応答→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYFM,
                    param1, param2);
        }
    }

    //(外)AM受信品質取得応答
    class MtxOnSignalQualityAm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・共通情報(付加データ)設定
            List<DiagAmSignalQuality> qualitys;
            //テンポラリから情報取得
            qualitys = mTmpReceiveData.getOnSignalQualityAm();
            //・共通情報(qualitys)更新
            mComDataInfo.setSignalQualityAm(qualitys);
            //・(外)AM受信品質取得応答→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYAM,
                    param1, param2);
        }
    }

    //(外)CurrentStation情報取得応答
    class MtxOnCurrentStation extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            StationInfoForDiag station;
            //テンポラリから情報取得
            station = mTmpReceiveData.getOnCurrentStation();
            //・共通情報(station)更新
            mComDataInfo.setCurrentStation(station);
            //・(外)CurrentStation情報取得応答→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCURRENTSTATION,
                    param1, param2);
        }
    }

    //(外)ラジオ受信時間取得応答
    class MtxOnRadioHistoricalData extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            List<DiagHistoricalData> diagHistoricalData;
            //テンポラリから情報取得
            diagHistoricalData = mTmpReceiveData.getOnRadioHistoricalData();
            //・共通情報(diagHistoricalData)更新
            mComDataInfo.setRadioHistoricalData(diagHistoricalData);
            //・(外)ラジオ受信時間取得応答→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRADIOHISTORICALDATA,
                    param1, param2);
        }
    }

    //(外)Diag要求結果通知
    class MtxOnDiagRequestResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            TmpReceiveData.DiagRequestResultInfo diagRequestResultInfo;
            //テンポラリから情報取得
            diagRequestResultInfo = mTmpReceiveData.getOnDiagRequestResult();
            //・共通情報(diagRequestResult)更新
            mComDataInfo.setDiagRequestResult(diagRequestResultInfo);
            //・(外)Diag要求結果通知→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONDIAGREQUESTRESULT,
                    param1, param2);
        }
    }

    //(外)SatelliteStatusChanged
    class MtxOnSatelliteStatusChanged extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            GnssStatus status;
            //テンポラリから情報取得
            status = mTmpReceiveData.getOnSatelliteStatusChanged();
            //・共通情報(SatelliteStatusChanged)更新
            mComResidentDataInfo.setGnssStatus(status);

            //・(外)SatelliteStatus変化通知→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED,
                    param1, param2);
        }
    }

    //(外)NmeaMessage
    class MtxOnNmeaMessage extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            String message;
            //テンポラリから情報取得
            message = mTmpReceiveData.getOnNmeaMessage();
            //・共通情報(NmeaMessage)更新
            mComResidentDataInfo.setNmeaMessage(message);

            //・(外)NmeaMessage通知→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNMEAMESSAGE,
                    param1, param2);
        }
    }

    //タイムアウト用マトリクス
    class MtxOnTimeout extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            int sessionInfo;            //セッション情報
            List<Byte> data = new ArrayList<>();    //マイコン間コマンド付加データ

            //初期化
            //noinspection UnusedAssignment
            sessionInfo = 0;

            switch (param1) {
                case ComDefine.COM_DIAG_TIMER_SEQNO_1:    //応答タイムアウト
                    ComUtil.outputDebug("ERROR TIMEOUT Response SegNo:" + param1);

                    initTimer(); //タイマ停止

                    //         ・(外)DiagSession応答→V-CPU
                    //              sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                    //要求セッション情報取得
                    sessionInfo = mComDataInfo.getReqSession();

                    //付加データ設定
                    param2.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                    param2.add((byte) sessionInfo);
                    param2.add((byte)0x00); //Reserved
                    //送信(D284h)
                    ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, param2);

                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_2:    //リトライインターバル
                    //セッション要求処理
                    runSessionReq();
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_3:     //ProxiData取得応答tタイムアウト
                    if (mProxiDataRetryCnt < PROXIDATA_RETRY_MAX) {    //・[リトライ回数内]
                        //・(外)ProxiData取得要求→V-CPU
                        //sendCmd(CmdID = D208h, DataNo = ProxiData情報_要求DataNo)
                        data.clear();
                        data.add((byte)mProxiDataInfo.mReqDataNo);
                        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_PROXIDATA_REQ, data);        //送信

                        //・ProxiData取得応答監視タイマー開始
                        startProxiDataTimer();

                        mProxiDataRetryCnt++;
                    } else {        //・[リトライオーバー]
                        ComUtil.outputDebug("ERROR RetryOver DataNo="
                                + mProxiDataInfo.mReqDataNo + " RetryCnt=" + mProxiDataRetryCnt);

                        //NG終了処理
                        initProxiDataTimer();    //・ProxiData取得応答監視タイマー停止
                        mProxiDataInfo.clear();  //・CPU間データ補正情報初期化
                    }
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_4: //Screen更新用タイマータイムアウト
                    boolean updateResult;
            
                    //DiagDaemon接続手続き
                    ComUtil.outputDebug("@@@ConnectJNI 2nd time.");
                    ComDiagJni.getInstance().jni_started();

                    int displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize(); //画面情報->画面サイズ

                    //・[画面情報->画面サイズ != -1(未取得)]
                    if (displayResolution != ComDefine.COM_SCREENSIZE_DEFAULT) {
                        //　・Screen更新処理実施(CRC Check有, SplashScreen)
                        updateResult = ComScreenFunction.getInstance().requestScreenUpdate(
                                true, ComDefine.COM_DIAG_SCREEN_KIND_SS);
                        ComUtil.outputDebug("requestScreenUpdate(SplashScreen) result : " + updateResult);
                        //　・Screen更新処理実施(CRC Check有, StartupAnimation)
                        updateResult = ComScreenFunction.getInstance().requestScreenUpdate(
                                true, ComDefine.COM_DIAG_SCREEN_KIND_SA);
                        ComUtil.outputDebug("requestScreenUpdate(StartupAnimation) result : " + updateResult);
                    } else {
                        ComUtil.outputDebug("Skip requestScreenUpdate - displayResolution:" + displayResolution);
                    }
                    //・SubPartition更新処理実施(CRC Check有, SubPartition1)
                    updateResult = ComSubPartitionFunction.getInstance().requestSubPartitionUpdate(
                                        true, ComDefine.COM_DIAG_SUBPARTITION_KIND_SP2);
                    ComUtil.outputDebug("requestSubPartitionUpdate(SubPartition1) result : " + updateResult);
                    //・JAVA_APPS_START_CONFIG更新処理実施
                    updateResult = ComAppStartFunction.getInstance().requestAppStartUpdate();
                    ComUtil.outputDebug("requestAppStartUpdate result : " + updateResult);
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_6: //ECU Number応答監視タイマータイムアウト
                    //[ECU Number要求中]
                    //    ・[リトライ回数内(最大3回)]
                    //        ・(外)ECU Number要求→V-CPU
                    //                    sendCmd(CmdID=D209h)
                    if (mEcuNumberRetryCnt < ECUNUMBER_RETRY_MAX) {    //・[リトライ回数内]
                        //(外)ECU Number要求→V-CPU
                        //  ・ECU Number要求(D209h)(M-CPU(Diag)→V-CPU)
                        data.clear();
                        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_ECU_NUMBER_REQ, data);        //送信

                        //・ECU Number応答監視タイマー開始(5秒)
                        startEcuNumberTimer();

                        //リトライカウントアップ
                        mEcuNumberRetryCnt++;
                    } else {        //・[リトライオーバー(最大3回)]
                        ComUtil.outputDebug("ERROR RetryOver EcuNumber"
                                + " RetryCnt=" + mEcuNumberRetryCnt);

                        // ・CPU間データ補正_ECU情報_終了処理実施
                        ecuNumberEnd();
                    }
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_7: //Radio接続監視タイマータイムアウト
                    //[RadioServiceと接続処理中]
                    //    ・[リトライ回数内(最大5回)]
                    // リトライ回数カウントは、vcpuStartupProc()内で実施する。
                    // V-CPUへの858Eh処理送信処理
                    vcpuStartupProc();
                    break;
                default: //上記以外
                    break;
            }
        }
    }

    //DiagHMI表示(起動)完了
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxOnHmiCreate extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・DiagHMI表示(起動)完了→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        }
    }

    //DiagHMIボタン(Left)押下
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxOnClickChangeButton1 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・LeftBtnタッチイベント通知→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        }
    }

    //DiagHMIボタン(Right)押下
    @SuppressWarnings("InnerClassMayBeStatic")
    class MtxOnClickChangeButton2 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・RightBtnタッチイベント通知→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        }
    }

    //(外)DAB受信品質取得応答
    class MtxOnSignalQualityDab extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・共通情報(付加データ)設定
            List<DiagDabSignalQuality> qualitys;
            //テンポラリから情報取得
            qualitys = mTmpReceiveData.getOnSignalQualityDab();
            //・共通情報(qualitys)更新
            mComDataInfo.setSignalQualityDab(qualitys);
            //・(外)DAB受信品質取得応答→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYDAB,
                    param1, param2);
        }
    }

    //(外)Pellet通知
    class MtxOnNotifyPellet extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・共通情報(付加データ)設定
            List<Integer> pellet;
            //テンポラリから情報取得
            pellet = mTmpReceiveData.getOnNotifyPellet();
            //・共通情報(NotifyPellet)更新
            mComDataInfo.setNotifyPellet(pellet);
            //・(外)Pellet通知→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYPELLET,
                    param1, param2);
        }
    }

    //(外)IndicationCode通知
    class MtxOnNotifyIndicationCode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・共通情報(付加データ)設定
            int indicationCode;
            //テンポラリから情報取得
            indicationCode = mTmpReceiveData.getOnNotifyIndicationCode();
            //・共通情報(NotifyIndicationCode)更新
            mComDataInfo.setNotifyIndicationCode(indicationCode);
            //・(外)IndicationCode通知→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE,
                    param1, param2);
        }
    }

    //(外)DTC Clear notification(V->M Request)
    class MtxOnReceiveCmdD286 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            CpuCommand cpuCommand;      //受信コマンド情報

            //テンポラリから受信コマンド情報取得
            cpuCommand = mTmpReceiveData.getOnReceiveCmdD286();

            //nullチェック
            if (cpuCommand.data == null) {
                ComUtil.outputDebug("Error cpuCommand.data is null");
                //・以降の処理実施せず終了
                return;
            }

            // DTC Clear処理で現在の値を通知する。
            execDtcClear();
        }
    }

    //(外)DTC General enable condition notification (V->M Request)
    class MtxOnReceiveCmdD287 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            CpuCommand cpuCommand;      //受信コマンド情報

            //テンポラリから受信コマンド情報取得
            cpuCommand = mTmpReceiveData.getOnReceiveCmdD287();

            //nullチェック
            if (cpuCommand.data == null) {
                ComUtil.outputDebug("Error cpuCommand.data is null");
                //・以降の処理実施せず終了
                return;
            }

            //受信データサイズチェック
            if (cpuCommand.data.length != ComSubCpu.SC_CMD_DTC_ENA_COND_DATA_SIZE) {
                ComUtil.outputDebug("Error cpuCommand.data.length:" + cpuCommand.data.length);
                //・以降の処理実施せず終了
                return;
            }
            
            //General enable condition 取得
            byte flag = cpuCommand.data[0];
            
            // DTC General enable condition notification の処理
            if( flag == 0x00 ){
                // enable
                // DTC通知を許可する
                mDtcNotifyEnableFlg = true;
                // DTC Clear処理で現在の値を通知する。
                execDtcClear();
            } else {
                // disable
                // DTC通知を禁止する。
                mDtcNotifyEnableFlg = false;
                
            }
        }
    }

    //(外)VSMのnotifyStatus
    class MtxVsmNotifyStatus extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・共通情報(付加データ)設定
            int value;
            //テンポラリから情報取得
            value = mTmpReceiveData.getVsmNotifyStatus();
            //・共通情報(VSMのnotifyStatus value)更新
            mComDataInfo.setVsmNotifyStatus(value);
            //・(外)VSMのnotifyStatus→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_VSMNOTIFY_STATUS,
                    param1, param2);
        }
    }

    //(外)FOTAのonResultコールバック
    class MtxFotaOnResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・共通情報(付加データ)設定
            byte type;
            //テンポラリから情報取得
            type = mTmpReceiveData.getFotaOnResult();
            //・共通情報(FOTAのonResult)更新
            mComDataInfo.setFotaOnResult(type);
            //・(外)FOTAのonResultコールバック→Core機能
            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FOTAONRESULT,
                    param1, param2);
        }
    }


    private final MtxProcessStart mMtxProcessStart;
    private final MtxStartUpAns mMtxStartUpAns;
    private final MtxShutdownAns mMtxShutdownAns;
    private final MtxRestartAns mMtxRestartAns;
    private final MtxProcessEnd mMtxProcessEnd;
    private final MtxOnAppStart mMtxOnAppStart;
    private final MtxOnAppStartStop mMtxOnAppStartStop;
    private final MtxOnAppStop mMtxOnAppStop;
    private final MtxOnAppStopStop mMtxOnAppStopStop;
    private final MtxOnAppResume mMtxOnAppResume;
    private final MtxOnAppResumeStop mMtxOnAppResumeStop;
    private final MtxOnAppRestart mMtxOnAppRestart;
    private final MtxOnAppRestartStop mMtxOnAppRestartStop;
    private final MtxOnReceiveCmd8580 mMtxOnReceiveCmd8580;
    private final MtxOnReceiveCmdD28D mMtxOnReceiveCmdD28D;
    private final MtxOnReceiveCmdD28E mMtxOnReceiveCmdD28E;
    private final MtxOnReceiveCmdD289Ans mMtxOnReceiveCmdD289Ans;
    private final MtxOnReceiveCmdD288Ans mMtxOnReceiveCmdD288Ans;
    private final MtxOnReceiveCmdD204Req mMtxOnReceiveCmdD204Req;
    private final MtxOnModeStart mMtxOnModeStart;
    private final MtxOnModeEnd mMtxOnModeEnd;
    private final MtxOnReceiveCmdD204Ans mMtxOnReceiveCmdD204Ans;
    private final MtxOnReceiveCmdD201Req mMtxOnReceiveCmdD201Req;
    private final MtxOnReceiveCmdD201Ans mMtxOnReceiveCmdD201Ans;
    private final MtxOnReceiveCmdD283Notify mMtxOnReceiveCmdD283Notify;
    private final MtxOnLocationChanged mMtxOnLocationChanged;
    private final MtxOnResponse mMtxOnResponse;
    private final MtxOnSignalQualityFm mMtxOnSignalQualityFm;
    private final MtxOnSignalQualityAm mMtxOnSignalQualityAm;
    private final MtxOnSignalQualityDab mMtxOnSignalQualityDab;
    private final MtxOnCurrentStation mMtxOnCurrentStation;
    private final MtxOnRadioHistoricalData mMtxOnRadioHistoricalData;
    private final MtxOnDiagRequestResult mMtxOnDiagRequestResult;
    private final MtxOnSatelliteStatusChanged mMtxOnSatelliteStatusChanged;
    private final MtxOnNmeaMessage mMtxOnNmeaMessage;
    private final MtxOnTimeout mMtxOnTimeout;
    private final MtxOnHmiCreate mMtxOnHmiCreate;
    private final MtxOnClickChangeButton1 mMtxOnClickChangeButton1;
    private final MtxOnClickChangeButton2 mMtxOnClickChangeButton2;
    private final MtxOnNotifyPellet mMtxOnNotifyPellet;
    private final MtxOnNotifyIndicationCode mMtxOnNotifyIndicationCode;
    private final MtxOnReceiveCmdD286 mMtxOnReceiveCmdD286;
    private final MtxOnReceiveCmdD287 mMtxOnReceiveCmdD287;
    private final MtxVsmNotifyStatus mMtxVsmNotifyStatus;
    private final MtxFotaOnResult mMtxFotaOnResult;
    private final MtxIll mMtxIll;
    private final MtxNop mMtxNop;

    private MatrixCell[][] mJumpTable;

    DiagSystem() {
        //Matrix関連初期設定
        mMtxProcessStart = new MtxProcessStart();
        mMtxStartUpAns = new MtxStartUpAns();
        mMtxShutdownAns = new MtxShutdownAns();
        mMtxRestartAns = new MtxRestartAns();
        mMtxProcessEnd = new MtxProcessEnd();
        mMtxOnAppStart = new MtxOnAppStart();
        mMtxOnAppStartStop = new MtxOnAppStartStop();
        mMtxOnAppStop = new MtxOnAppStop();
        mMtxOnAppStopStop = new MtxOnAppStopStop();
        mMtxOnAppResume = new MtxOnAppResume();
        mMtxOnAppResumeStop = new MtxOnAppResumeStop();
        mMtxOnAppRestart = new MtxOnAppRestart();
        mMtxOnAppRestartStop = new MtxOnAppRestartStop();
        mMtxOnReceiveCmd8580 = new MtxOnReceiveCmd8580();
        mMtxOnReceiveCmdD28D = new MtxOnReceiveCmdD28D();
        mMtxOnReceiveCmdD28E = new MtxOnReceiveCmdD28E();
        mMtxOnReceiveCmdD289Ans = new MtxOnReceiveCmdD289Ans();
        mMtxOnReceiveCmdD288Ans = new MtxOnReceiveCmdD288Ans();
        mMtxOnReceiveCmdD204Req = new MtxOnReceiveCmdD204Req();
        mMtxOnModeStart = new MtxOnModeStart();
        mMtxOnModeEnd = new MtxOnModeEnd();
        mMtxOnReceiveCmdD204Ans = new MtxOnReceiveCmdD204Ans();
        mMtxOnReceiveCmdD201Req = new MtxOnReceiveCmdD201Req();
        mMtxOnReceiveCmdD201Ans = new MtxOnReceiveCmdD201Ans();
        mMtxOnReceiveCmdD283Notify = new MtxOnReceiveCmdD283Notify();
        mMtxOnLocationChanged = new MtxOnLocationChanged();
        mMtxOnResponse = new MtxOnResponse();
        mMtxOnSignalQualityFm = new MtxOnSignalQualityFm();
        mMtxOnSignalQualityAm = new MtxOnSignalQualityAm();
        mMtxOnSignalQualityDab = new MtxOnSignalQualityDab();
        mMtxOnCurrentStation = new MtxOnCurrentStation();
        mMtxOnRadioHistoricalData = new MtxOnRadioHistoricalData();
        mMtxOnDiagRequestResult = new MtxOnDiagRequestResult();
        mMtxOnSatelliteStatusChanged = new MtxOnSatelliteStatusChanged();
        mMtxOnNmeaMessage = new MtxOnNmeaMessage();
        mMtxOnTimeout = new MtxOnTimeout();
        mMtxOnHmiCreate = new MtxOnHmiCreate();
        mMtxOnClickChangeButton1 = new MtxOnClickChangeButton1();
        mMtxOnClickChangeButton2 = new MtxOnClickChangeButton2();
        mMtxOnNotifyPellet = new MtxOnNotifyPellet();
        mMtxOnNotifyIndicationCode = new MtxOnNotifyIndicationCode();
        mMtxOnReceiveCmdD286 = new MtxOnReceiveCmdD286();
        mMtxOnReceiveCmdD287 = new MtxOnReceiveCmdD287();
        mMtxVsmNotifyStatus = new MtxVsmNotifyStatus();
        mMtxFotaOnResult = new MtxFotaOnResult();
        mMtxIll = new MtxIll();
        mMtxNop = new MtxNop();

        // ジャンプテーブル
        MatrixCell[][] jumpTable = {
                //{アイドル, 運用中, 運用中(DIAG要求中), System停止中},
                //Process起動
                {mMtxProcessStart, mMtxIll, mMtxIll, mMtxIll},
                //StartUp応答
                {mMtxStartUpAns, mMtxIll, mMtxIll, mMtxIll},
                //ShutDown応答
                {mMtxIll, mMtxIll, mMtxIll, mMtxShutdownAns},
                //ReStart応答
                {mMtxIll, mMtxIll, mMtxIll, mMtxRestartAns},
                //Process終了
                {mMtxIll, mMtxProcessEnd, mMtxProcessEnd, mMtxProcessEnd},
                //(外)アプリ開始通知
                {mMtxIll, mMtxOnAppStart, mMtxOnAppStart, mMtxOnAppStartStop},
                //(外)アプリ停止通知
                {mMtxIll, mMtxOnAppStop, mMtxOnAppStop, mMtxOnAppStopStop},
                //(外)アプリ再開通知(Resume)
                {mMtxIll, mMtxOnAppResume, mMtxOnAppResume, mMtxOnAppResumeStop},
                //(外)アプリ再開通知(Restart)
                {mMtxIll, mMtxOnAppRestart, mMtxOnAppRestart, mMtxOnAppRestartStop},
                //(外)INTERACTION status notification
                {mMtxIll, mMtxOnReceiveCmd8580, mMtxOnReceiveCmd8580, mMtxIll},
                //(外)PNet Configuration Data通知
                {mMtxIll, mMtxOnReceiveCmdD28D, mMtxOnReceiveCmdD28D, mMtxIll},
                //(外)V-CPU CAN Archi Type通知
                {mMtxIll, mMtxOnReceiveCmdD28E, mMtxOnReceiveCmdD28E, mMtxIll},
                //(外)ECU Number応答
                {mMtxIll, mMtxOnReceiveCmdD289Ans, mMtxOnReceiveCmdD289Ans, mMtxIll},
                //(外)ProxiData取得応答
                {mMtxIll, mMtxOnReceiveCmdD288Ans, mMtxOnReceiveCmdD288Ans, mMtxIll},
                //(外)DiagSession要求
                {mMtxIll, mMtxOnReceiveCmdD204Req, mMtxOnReceiveCmdD204Req, mMtxIll},
                //(外)DiagMode開始応答(結果)
                {mMtxIll, mMtxOnModeStart, mMtxOnModeStart, mMtxIll},
                //(外)DiagMode終了応答(結果)
                {mMtxIll, mMtxOnModeEnd, mMtxOnModeEnd, mMtxIll},
                //DIAGセッション応答
                {mMtxIll, mMtxOnReceiveCmdD204Ans, mMtxOnReceiveCmdD204Ans, mMtxIll},
                //(外)Diag要求
                {mMtxIll, mMtxOnReceiveCmdD201Req, mMtxIll, mMtxIll},
                //Diagコマンド応答(結果)
                {mMtxIll, mMtxIll, mMtxOnReceiveCmdD201Ans, mMtxIll},
                //(外)Diag応答受信通知
                {mMtxIll, mMtxIll, mMtxOnReceiveCmdD283Notify, mMtxIll},
                //(外)LocationChanged通知
                {mMtxIll, mMtxOnLocationChanged, mMtxOnLocationChanged, mMtxOnLocationChanged},
                //(外)AudioSource取得応答
                {mMtxIll, mMtxIll, mMtxOnResponse, mMtxNop},
                //(外)FM受信品質取得応答
                {mMtxIll, mMtxIll, mMtxOnSignalQualityFm, mMtxNop},
                //(外)AM受信品質取得応答
                {mMtxIll, mMtxIll, mMtxOnSignalQualityAm, mMtxNop},
                //(外)CurrentStation情報取得応答
                {mMtxIll, mMtxIll, mMtxOnCurrentStation,  mMtxNop},
                //(外)ラジオ受信時間取得応答
                {mMtxIll, mMtxIll, mMtxOnRadioHistoricalData, mMtxNop},
                //(外)Diag要求結果通知
                {mMtxIll, mMtxIll, mMtxOnDiagRequestResult, mMtxNop},
                //(外)SatelliteStatusChanged
                {mMtxIll, mMtxOnSatelliteStatusChanged, mMtxOnSatelliteStatusChanged, mMtxOnSatelliteStatusChanged},
                //(外)NmeaMessage
                {mMtxIll, mMtxOnNmeaMessage, mMtxOnNmeaMessage, mMtxOnNmeaMessage},
                //タイムアウト用マトリクス
                {mMtxIll, mMtxOnTimeout, mMtxOnTimeout, mMtxNop},
                //DiagHMI表示(起動)完了
                {mMtxIll, mMtxIll, mMtxOnHmiCreate, mMtxNop},
                //DiagHMIボタン(Left)押下
                {mMtxIll, mMtxOnClickChangeButton1, mMtxOnClickChangeButton1, mMtxNop},
                //DiagHMIボタン(Right)押下
                {mMtxIll, mMtxOnClickChangeButton2, mMtxOnClickChangeButton2, mMtxNop},
                //(外)DAB受信品質取得応答
                {mMtxIll, mMtxIll, mMtxOnSignalQualityDab, mMtxNop},
                //(外)Pellet通知
                {mMtxIll, mMtxIll, mMtxOnNotifyPellet, mMtxNop},
                //(外)IndicationCode通知
                {mMtxIll, mMtxIll, mMtxOnNotifyIndicationCode, mMtxNop},
                //(外)DTC Clear通知(要求)
                {mMtxIll, mMtxOnReceiveCmdD286, mMtxOnReceiveCmdD286, mMtxNop},
                //(外)(外)DTC General enable condition通知(要求)
                {mMtxIll, mMtxOnReceiveCmdD287, mMtxOnReceiveCmdD287, mMtxNop},
                //(外)VSMのnotifyStatus
                {mMtxIll, mMtxIll, mMtxVsmNotifyStatus, mMtxNop},
                //(外)FOTAのonResultコールバック
                {mMtxIll, mMtxFotaOnResult, mMtxFotaOnResult, mMtxNop},
        };

        SetJumpTable(jumpTable);
        SetUseEventQue(true);       //イベントキュー使用

        //初期化
        initTimer();                    //タイマー(Session関連)
        initProxiDataTimer();           //タイマー(ProxiData)
        mProxiDataInfo.clear();     //ProxiData情報
        initEcuNumberTimer();       //・ECU情報応答監視タイマー停止
        mEcuNumberInfo.clear();   //・CPU間データ補正情報初期化
        ComUtil.logdogInitialize();     //Logdog(CyclicLog)

    }

    // この機能動作マトリックスにイベントを投げるための関数
    @SuppressWarnings("UnusedReturnValue")
    public boolean matrixFunc(ComMtxDefine.MtxEventSystemMatrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateSystemMatrix matrixStateId) {
        int newState = matrixStateId.ordinal();
        super.SetState(newState);
    }

    // ログ出力のための関数
    @SuppressWarnings({"SameReturnValue", "unused"})
    protected boolean outputLog(String logString) {
        // Logdog class libを使ってログ出力するコードを実装する
        return true;
    }

    // -------------------------------------------------------------------------
    /*!
        初期化(共通クラス)
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void initializeCommon() {
        mComInfo.initialize();                //共通情報
        mCmdReceiver.initialize();                //Diagコマンド受信
        mCmdSender.initialize();                //Diagコマンド送信
    }

    // -------------------------------------------------------------------------
    /*!
        タイマ初期化(Session関連)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void initTimer() {
        mRetryCnt =     0;                                                                    //リトライカウンター

        //応答待ちタイマー停止
        if (mAnsTimer != null) {
            mAnsTimer.cancel();
            mAnsTimer = null;
        }
        //リトライタイマー停止
        if (mRestryTimer != null) {
            mRestryTimer.cancel();
            mRestryTimer = null;
        }

    }

    // -------------------------------------------------------------------------
    /*!
        タイマ初期化(ECU Number応答監視)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx        T.Seto
    */
    private void initEcuNumberTimer() {
        mEcuNumberRetryCnt =     0;                  //リトライカウンター

        //ECU Number応答監視タイマー停止
        if (mEcuNumberTimer != null) {
            mEcuNumberTimer.cancel();
            mEcuNumberTimer = null;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        タイマ開始(ECU Number応答監視)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx        T.Seto
    */
    private void startEcuNumberTimer() {
        //ECU Number応答監視タイマー停止
        if (mEcuNumberTimer != null) {
            mEcuNumberTimer.cancel();
            mEcuNumberTimer = null;
        }

        //タイマー生成
        mEcuNumberTimer = new Timer();

        //・ECU Number応答監視タイマー開始
        TimerOutTask timeOutTask
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_6); //ECU Number応答監視タイマータイムアウトタスク
        mEcuNumberTimer.schedule(timeOutTask, ECUNUMBER_TIMEOUT);

    }

    // -------------------------------------------------------------------------
    /*!
        タイマ初期化(ProxiData関連)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx        M.Arimasa
    */
    private void initProxiDataTimer() {
        mProxiDataRetryCnt =     0;                  //リトライカウンター

        //ProxiData取得応答監視タイマー停止
        if (mProxiDataTimer != null) {
            mProxiDataTimer.cancel();
            mProxiDataTimer = null;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        タイマ開始(ProxiData関連)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx        M.Arimasa
    */
    private void startProxiDataTimer() {
        //ProxiData取得応答監視タイマー停止
        if (mProxiDataTimer != null) {
            mProxiDataTimer.cancel();
            mProxiDataTimer = null;
        }

        //タイマー生成
        mProxiDataTimer = new Timer();

        //・ProxiData取得応答監視タイマー開始
        TimerOutTask timeOutTask
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //ProxiData取得応答監視タイマータイムアウトタスク
        mProxiDataTimer.schedule(timeOutTask, PROXIDATA_TIMEOUT);

    }

    // -------------------------------------------------------------------------
    /*!
        RadioConnect監視開始処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2021/04/06      K.Matsuo
    */
    private void startRadioConnectTimer() {
        
        if( mRadioConnectWorkingFlg ){
            // 既にタイマーは動作中
            return;
        }
        
        mRadioConnectWorkingFlg = true;
        
        //RadioConnect状態を3秒周期で監視する。
        mRadioConnectRunnable = new Runnable(){
            @Override
            public void run() {
                
                if( !mRadioConnectWorkingFlg ){
                    // RadioConnect監視最大回数到達したため、タイマーを止めて終了する。
                    mRadioConnectTimerHandler.removeCallbacks(mRadioConnectRunnable);
                    mRadioConnectRunnable = null;
                    return;
                }
                
                // タイムアウト発生
                int param1 = 0;
                List<Byte> param2 = new ArrayList<>();

                matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONTIMEOUT,
                                           ComDefine.COM_DIAG_TIMER_SEQNO_7, param2);
                // リトライ実施
                mRadioConnectTimerHandler.postDelayed(this, RADIO_CONNECT_RETRY_TIMEOUT);
            }
        };
        
        mRadioConnectTimerHandler.postDelayed(mRadioConnectRunnable, RADIO_CONNECT_RETRY_TIMEOUT);

    }
    
    // -------------------------------------------------------------------------
    /*!
        RadioConnect監視停止処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2021/04/06      K.Matsuo
    */
    private void stopRadioConnectTimer() {

        mRadioConnectRetryCount = 0;
        mRadioConnectWorkingFlg = false;
    }


    // -------------------------------------------------------------------------
    /*!
        タイムアウト
        @param            -
        @return            -
                        -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx      H.Kawabata
    */
    class TimerOutTask extends TimerTask {
        @SuppressWarnings("UnusedAssignment")
        int mTimerSeqNo = 0;    //タイマーシーケンスNo(複数のタイマー使用する場合に設定)

        //コンストラクタ
        @SuppressWarnings("unused")     //将来拡張用
        TimerOutTask(int segno) {
            mTimerSeqNo =    segno;
        }

        //タイムアウト処理
        public void run() {
            ComUtil.outputDebug("TIMEOUT SegNo:" + mTimerSeqNo);
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param2 = new ArrayList<>();
            param2.clear();

            //タイムアウト用マトリクス
            matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONTIMEOUT, mTimerSeqNo, param2);
        }
    }

    // -------------------------------------------------------------------------
    /*!
        セッション要求処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx      H.Kawabata
    */
    private void runSessionReq() {
        CpuCommand cpuCommand;      //受信コマンド情報
        int sessionInfo;            //セッション情報
        List<Byte> data = new ArrayList<>(); //DiagSession応答用付加データ
        @SuppressWarnings("UnusedAssignment") int result = 0; //結果

        //初期化
        sessionInfo = 0;
        data.clear();

        //テンポラリから受信コマンド情報取得
        //cpuCommand = mTmpReceiveData.getOnReceiveCmd();
        cpuCommand = mTmpReceiveData.getOnReceiveCmdD204();

        //・共通情報(要求Session情報)更新
        if (cpuCommand.data != null) {
            mComDataInfo.setReqSession(cpuCommand.data[0]);            //セッション情報設定

            //要求セッション情報取得
            sessionInfo = mComDataInfo.getReqSession();
        }

        switch (sessionInfo) {
            case ComDiagCmdInfo.DIAG_SESSION_TYPE_EXTENDED:     //03h    : Extended Session
            case ComDiagCmdInfo.DIAG_SESSION_TYPE_VEHICLE:      //40h    : VehicleManufacturerEndOfLine Session
                //[Session = Extended($1003) or VehicleManufacturerEndOfLine($1040)]
                //・RadioService開始手続き(バインド&コールバック登録など)　★QA
                //        ・バインド
                //        ・コールバック登録 (外)DiagMode開始要求→RadioService
                //          int IRadioService.startDiagEngineeringMode  (
                //              int  diagMode = DIAG_MODE_DIAG,
                //              IRadioServiceDiagCallback  callback  = コールバックインスタンス
                //          )
                //            ・[送信失敗時]
                //                ・リトライタイマー開始(1秒)
                //           ・[送信成功時]
                //                ・応答タイマー開始(10秒)
                if (mRetryCnt < STARTDIAGENGINEERINGMODE_RETRY_MAX) {
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        try {
                            //・RadioServiceモードチェック
                            //            ・(外)DiagMode状態取得→RadioService
                            //              int getDiagEngineeringModeStatus(void)
                            result = mComResidentDataInfo.getRadioServiceInterface().getDiagEngineeringModeStatus();
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        ComUtil.outputDebug("getDiagEngineeringModeStatus Result : " + result
                                + " Count : " + mRetryCnt);
                        if (result != RadioConstants.DiagMode.DIAG_MODE_OFF) {
                            //            ・[戻り値 != DIAG_MODE_OFF]
                            //                ・DIAGセッション要求→Core機能
                            //                ・以降の処理を実施せず終了する
                            int param1 = 0;
                            List<Byte> param2 = new ArrayList<>();
                            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ,
                                    param1, param2);
                            return;
                        }
                        try {
                            result = mComResidentDataInfo.getRadioServiceInterface().startDiagEngineeringMode(
                                    RadioConstants.DiagMode.DIAG_MODE_DIAG,
                                    mComResidentDataInfo.getRadioServiceDiagCallback());
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        ComUtil.outputDebug("startDiagEngineeringMode Result : " + result + " Count : " + mRetryCnt);
                        if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                            //要求成功
                            TimerOutTask timeOutTaskAns
                                    = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
                            //応答待ちタイマー開始
                            mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                        } else {
                            //要求失敗
                            TimerOutTask timeOutTaskRetry
                                    = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
                            //リトライタイマー開始
                            mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                            mRetryCnt++;
                        }
                    } else {
                        //RadioServiceInterfaceなし
                        ComUtil.outputDebug("1 - RadioServiceInterface is null");

                        initTimer(); //タイマ停止

                        //         ・(外)DiagSession応答→V-CPU
                        //              sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                        //要求セッション情報取得
                        sessionInfo = mComDataInfo.getReqSession();

                        //付加データ設定
                        data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                        data.add((byte) sessionInfo);
                        data.add((byte)0x00); //Reserved
                        //送信(D284h)
                        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                    }
                } else {
                    ComUtil.outputDebug("ERROR RetryOver");
                    //       ・[リトライオーバー(最大20回)]
                    //             ・(外)DiagSession応答→V-CPU
                    //                  sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                    //付加データ設定
                    data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                    data.add((byte) sessionInfo);
                    data.add((byte)0x00); //Reserved
                    //送信(D284h)
                    ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                }
                break;
            case ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT:         //01h    : Default Session
                //[Session = Default($1001)]
                //・RadioService停止手続き(アンバインド＆コールバック停止など) ★QA
                //        ・アンバインド
                //        ・コールバック停止 (外)DiagMode終了要求→RadioService
                //          int IRadioService.endDiagEngineeringMode  (
                //                int  diagMode = DIAG_MODE_DIAG
                //          )
                //            ・[送信失敗時]
                //                ・リトライタイマー開始(1秒)
                //           ・[送信成功時]
                //                ・応答タイマー開始(10秒)
                if (mRetryCnt < STARTDIAGENGINEERINGMODE_RETRY_MAX) {
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        try {
                            //・RadioServiceモードチェック
                            //            ・(外)DiagMode状態取得→RadioService
                            //              int getDiagEngineeringModeStatus(void)
                            result = mComResidentDataInfo.getRadioServiceInterface().getDiagEngineeringModeStatus();
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        ComUtil.outputDebug("getDiagEngineeringModeStatus Result : " + result
                                + " Count : " + mRetryCnt);
                        if (result != RadioConstants.DiagMode.DIAG_MODE_DIAG) {
                            //            ・[戻り値 != DIAG_MODE_DIAG]
                            //                ・DIAGセッション要求→Core機能
                            //                ・以降の処理を実施せず終了する
                            int param1 = 0;
                            List<Byte> param2 = new ArrayList<>();
                            M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ,
                                    param1, param2);
                            return;
                        }
                        try {
                            result = mComResidentDataInfo.getRadioServiceInterface()
                                    .endDiagEngineeringMode(RadioConstants.DiagMode.DIAG_MODE_DIAG);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        ComUtil.outputDebug("endDiagEngineeringMode Result : " + result + " Count : " + mRetryCnt);
                        if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                            //要求成功
                            TimerOutTask timeOutTaskAns
                                    = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
                            //応答待ちタイマー開始
                            mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                        } else {
                            //要求失敗
                            TimerOutTask timeOutTaskRetry
                                    = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
                            //リトライタイマー開始
                            mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                            mRetryCnt++;
                        }
                    } else {
                        //RadioServiceInterfaceなし
                        ComUtil.outputDebug("2 - RadioServiceInterface is null");

                        initTimer(); //タイマ停止

                        //         ・(外)DiagSession応答→V-CPU
                        //              sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                        //要求セッション情報取得
                        sessionInfo = mComDataInfo.getReqSession();

                        //付加データ設定
                        data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                        data.add((byte) sessionInfo);
                        data.add((byte)0x00); //Reserved
                        //送信(D284h)
                        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                    }
                } else {
                    ComUtil.outputDebug("ERROR RetryOver");
                    //       ・[リトライオーバー(最大20回)]
                    //             ・(外)DiagSession応答→V-CPU
                    //                  sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                    //付加データ設定
                    data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                    data.add((byte) sessionInfo);
                    data.add((byte) 0x00); //Reserved
                    //送信(D284h)
                    ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                }
                break;
            //case ComDiagCmdInfo.DIAG_SESSION_TYPE_PROGRAMMING:      //02h    : Programming Session
            default:                                               //上記以外
                //[Session = その他]
                // ・(外)DiagSession応答→V-CPU
                //      sendCmd(CmdID = D284h, Result=NG(0x02)固定, Session = 共通情報(要求Session))
                //付加データ設定
                data.add(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);  //NG(0x02)固定
                data.add((byte) sessionInfo);
                data.add((byte)0x00); //Reserved
                //送信(D284h)
                ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_SESSION_RES, data);
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        V-CPU間起動時処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      M.Arimasa
    */
    private void vcpuStartupProc() {
        List<Byte> sendData = new ArrayList<>();    //送信データ

        // RadioServiceからConnection通知が来るまでWaitさせる。
        if(mRadioConnectRetryCount < RADIO_CONNECT_RETRY_MAX){
            if (mComResidentDataInfo.getRadioServiceInterface() == null) {
                // RadioServiceとまだ接続できていない
                //タイマ開始(Radio接続監視)
                startRadioConnectTimer();
                mRadioConnectRetryCount++;
                //ComUtil.outputDebug("Radio Connection Retry = " + mRadioConnectRetryCount );
                return;
            }
        }
        // RadioServiceとつながったのでRadioConnect監視を止める。。
        stopRadioConnectTimer();
        
        //・画面情報取得処理実施
        UserInterface.getInstance().getScreenInfo();

        //・(外)Diag起動完了通知→V-CPU
        //         sendCmd(CmdID = 858Eh)
        sendData.clear();
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_START_COMP_NOTIFY, sendData);        //送信

        // HWID設定
        int hwID = mComMeConfig.getHwID(mComMeConfig.HWID_PATH);
        mComMeConfig.updateHwid(hwID);
        
        //・CPU間データ補正情報初期化
        mProxiDataInfo.clear();
        mEcuNumberInfo.clear();
        //ProxiData取得応答監視タイマー初期化
        initProxiDataTimer();

        //(外)ECU Number要求→V-CPU
        //  ・ECU Number要求(D209h)(M-CPU(Diag)→V-CPU)
        sendData.clear();
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_ECU_NUMBER_REQ, sendData);        //送信

        //ECU Number応答監視タイマー初期化
        initEcuNumberTimer();

        //・ECU Number応答監視タイマー開始(5秒)
        startEcuNumberTimer();

        //・Screen更新開始タイマー(Handler)開始(60秒)
        startScreenUpdate();
    
        //・DTC監視タイマー制御のため、Diag起動完了通知(858Eh)をV-CPUへ送信したことを覚える。
        mDtcCheckSend858eFlg = 1;
    
        //・MAP Data互換性チェック処理(周期処理は行わない)
        checkMapDataCompatible();
    }

    /*!
        CPU間データ補正_ECU情報_終了処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    private void ecuNumberEnd() {

        //CPU間データ補正情報_ECU情報 初期化
        initEcuNumberTimer();       //・ECU情報応答監視タイマー停止
        mEcuNumberInfo.clear();   //・CPU間データ補正情報初期化

        //PartsNumber更新実施
        updatePartsNumber();

        //FOTA用PartsNumber更新実施
        updatePartsNumberFota();
        
        //PNetの場合、PROXIデータの取得不要のため、ここで終了する。
        if(ComResidentDataInfo.getInstance().getVcpuCanArchi() == 0x00){
            ComUtil.outputDebug("CAN Archi = PNet");
            return;
        }

        //タイマー初期化
        initProxiDataTimer();
        
        //・ProxiData情報_要求DataNo : DataNo_0
        mProxiDataInfo.mReqDataNo = ComSubCpu.SC_CMD_PROXIDATA_DATANO_0;

        //・(外)ProxiData取得要求→V-CPU
        //sendCmd(CmdID = D208h, DataNo = ProxiData情報_要求DataNo)
        List<Byte> sendData = new ArrayList<>();    //送信データ
        sendData.clear();
        sendData.add((byte)mProxiDataInfo.mReqDataNo);
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_PROXIDATA_REQ, sendData);        //送信

        //・ProxiData取得応答監視タイマー開始
        startProxiDataTimer();
    }

    // -------------------------------------------------------------------------
    /*!
        IgnitionOff処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    private void runIgnitionOff() {
        @SuppressWarnings("UnusedAssignment") //初期化の明示化
         int funcInfo = ComDefine.COM_DIAG_HMI_NONE;

        funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
        ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

        switch (funcInfo) {
            case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS: //DisableUserInputs
                //・[実施中HMI機能 = DisableUserInputs]
                boolean ret; //戻り値
                int receiptNumber; //ReceiptNumber
                receiptNumber = mComResidentDataInfo.getDiagPopupInfoReceiptNumber();
                ComUtil.outputDebug("Now PopupManager.show() ReceiptNumber:" + receiptNumber);
                if (receiptNumber != ComDefine.COM_DIAG_INVALID_RECEIPT_NUM) {
                    //  ・Popup消去→PopupService
                    //      ・Popup消去
                    //        boolean cancel(int receiptNumber, boolean needReply)
                    //          ※receiptNumberはPopup表示時に保持している表示中Popup情報->ReceiptNumberを指定
                    //          ※needReply=false
                    try {
                        ret = PopupManager.getInstance().cancel(receiptNumber, false);
                        ComUtil.outputDebug("PopupManager.cancel() ReceiptNumber:" + receiptNumber + " result:" + ret);
                        //表示中Popup情報->ReceiptNumber→初期値
                        mComResidentDataInfo.setDiagPopupInfoReceiptNumber(ComDefine.COM_DIAG_INVALID_RECEIPT_NUM);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("PopupManager.cancel() failed");
                    }
                } else {
                    //ReceiptNumberが初期値
                    //既にPopup消去済み状態
                    ComUtil.outputDebug("Popup Not displayed");
                }
                //  ・実施中HMI機能情報設定：NONE
                mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_NONE);
                break;

            case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN: //ScreenTestPattern
            case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST: //TouchScreenTest
            case ComDefine.COM_DIAG_HMI_NONE: //NONE(実施機能なし)
            default: //上記以外
                //・[実施中HMI機能 != DisableUserInputs]
                break;
        }
        
        // Runnable系タイマー停止
        stopRunnableTimers();
    }

    // -------------------------------------------------------------------------
    /*!
        ECU情報_V-CPU受信データ格納　文字列取得処理
        @param               revSize :ECU情報 項目サイズ
        @param               offset  :ECU情報 格納位置
        @param               src     :V-CPU ECU Number応答 付加データ配列
        @return              ECU情報文字列
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    private String ecuNumberInfoDataGet(int revSize, int offset,  byte[] src) {
        byte[] revEcuInfo = new byte[revSize];
        Arrays.fill(revEcuInfo,(byte)0x00);

        int i;
        for (i = 0; i < revSize; i++) {
            //V-CPUの取得データを加工なく受信データを格納位置からサイズ分ぬきだす
            revEcuInfo[i] = src[i + offset];
        }
        //・ECU情報_V-CPUデータ格納するためのECU情報文字列を返す
        return new String(revEcuInfo,0,revEcuInfo.length);
    }

    // -------------------------------------------------------------------------
    /*!
        ECU情報_V-CPU受信データ格納　バイナリ取得処理
        @param               revSize :ECU情報 項目サイズ
        @param               offset  :ECU情報 格納位置
        @param               src     :V-CPU ECU Number応答 付加データ配列
        @return              ECU情報バイナリ
        @note                -
        @history        Date            Name            Note
                        2021/xx/xx      J.Nakano
    */
    private byte[] ecuNumberInfoDataGetBin(int revSize, int offset,  byte[] src) {
        byte[] revEcuInfo = new byte[revSize];
        Arrays.fill(revEcuInfo,(byte)0x00);

        int i;
        for (i = 0; i < revSize; i++) {
            //V-CPUの取得データを加工なく受信データを格納位置からサイズ分ぬきだす
            revEcuInfo[i] = src[i + offset];
        }
        //・ECU情報_V-CPUデータのバイナリを返す
        return revEcuInfo;
    }

    // -------------------------------------------------------------------------
    /*!
        M-CPU ECU情報更新処理
        @param             key              :指定key
        @param             vcpuEcuNumberInfo:ECU情報
        @return              -
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    @SuppressWarnings("checkstyle:WhitespaceAround")
    private void ecuInfoUpdate(String key, String vcpuEcuInfo) {
        int  retCode;                             //設定結果
        VCString vcString = new VCString();       //取得情報
        String ecuInfo;
        
        // 書き込みデータ長がゼロの場合、更新しない
        if(vcpuEcuInfo.length() == 0){
            ComUtil.outputDebug("Error Size Zero. Key =:" + key);
            return;
        }

        //【処理内容】
        //・M-CPU データ取得←→VehicleConfigManager
        //    int getString(String ket, VCString value)
        //VehicleConfig取得(HeadUnitSoftwareVesion)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getString(key, vcString);

        if (Error.ERR_FAILED == retCode) {
            ComUtil.outputDebug("Error getString:" + key);
        } else {
            //・V-CPUとM-CPUのデータ比較
            //   ・[V-CPUとM-CPUのデータが異なる場合]
            //        ・M-CPUのデータをV-CPUのデータで更新←→VehicleConfigManager
            //    int setString(String key, String value)
            ecuInfo = vcString.value;
            ComUtil.outputDebug("getString key=[" + key + "] M-CPU=[" + ecuInfo + "] V-CPU=[" + vcpuEcuInfo + "]");

            if (!vcpuEcuInfo.equals(ecuInfo)) {
                retCode = VehicleConfigManager.getInstance().setString(key, vcpuEcuInfo);
                ComUtil.outputDebug("setString[key = " + key + "][str = " + vcpuEcuInfo + "]");
                if (Error.ERR_FAILED == retCode) {
                    ComUtil.outputDebug("Error setString:" + key);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        M-CPU ECU情報更新処理(ByteArray用)
        @param             key              :指定key
        @param             vcpuData         :V-CPU情報
        @return              -
        @note                -
        @history        Date            Name            Note
                        2021/xx/xx      J.Nakano
    */
    private void ecuInfoUpdateBin(String key, byte[] vcpuData) {
        int  retCode;                                 //設定結果
        byte[] mcpuData = new byte[vcpuData.length];  //取得情報
        
        // 書き込みデータ長がゼロの場合、更新しない
        if(vcpuData.length == 0){
            ComUtil.outputDebug("Error Size Zero. Key =:" + key);
            return;
        }

        //【処理内容】
        //・M-CPU データ取得←→VehicleConfigManager
        //    int getByteArray(String key, byte[] value)
        //VehicleConfig取得(HeadUnitSoftwareVesion)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByteArray(key, mcpuData);

        if (Error.ERR_FAILED == retCode) {
            ComUtil.outputDebug("Error getByteArray:" + key);
        } else {
            //・V-CPUとM-CPUのデータ比較
            //   ・[V-CPUとM-CPUのデータが異なる場合]
            //        ・M-CPUのデータをV-CPUのデータで更新←→VehicleConfigManager
            //    int setByteArray(String key, byte[] value)
            ComUtil.outputDebug("getByteArray key=[" + key + "] M-CPU=" + Arrays.toString(mcpuData)
                    + ", V-CPU=" + Arrays.toString(vcpuData));

            if (!Arrays.equals(mcpuData, vcpuData)) {
                retCode = VehicleConfigManager.getInstance().setByteArray(key, vcpuData);
                ComUtil.outputDebug("setByteArray[key = " + key + "], vcpuData = "
                        + Arrays.toString(vcpuData));
                if (Error.ERR_FAILED == retCode) {
                    ComUtil.outputDebug("Error setByteArray:" + key);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        M-CPU VC Byte情報更新処理(Byte用)
        @param             key          :指定key
        @param             data         :設定データ
        @return              -
        @note                -
        @history        Date            Name            Note
                        2021/xx/xx      K.Matsuo
    */
    private void vcByteUpdate(String key, byte data) {
        int  retCode;                     //VC実行結果
        VCByte vcByte = new VCByte();     //取得情報
        byte vcData;


        //【処理内容】
        //・M-CPU データ取得←→VehicleConfigManager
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
        ECU Number応答受信処理
        @param                -
        @return               -
        @note                 -
        @history        Date            Name            Note
                        2019/xx/xx      T.Seto
    */
    @SuppressWarnings("UnusedAssignment")   //初期化の明示化
    private void runEcuNumberAns() {
        CpuCommand cpuCommand;                                          //受信コマンド情報

        //・ECU Number応答監視タイマー停止
        //・ECU Number要求リトライ回数=0
        initEcuNumberTimer();

        //テンポラリから受信コマンド情報取得
        cpuCommand = mTmpReceiveData.getOnReceiveCmdD289();

        //受信データサイズチェック
        // Compatible確保のため、サイズチェックは行わない。
        //if (cpuCommand.data.length
        //        != ComSubCpu.SC_CMD_ECUNUMBER_DATA_SIZE) {  //サイズNG
        //    //NG終了処理
        //    ComUtil.outputDebug("Error RecieveDataLength(V-CPU) length=" + cpuCommand.data.length);
        //    ecuNumberEnd();                 //・CPU間データ補正_ECU情報_終了処理実施
        //    return;                        //・以降の処理実施せず終了
        //}
        
        ComUtil.outputDebug("RecieveDataLength(V-CPU) length=" + cpuCommand.data.length);
    
        //・受信データ格納
        //・ECU情報_V-CPUデータに受信データを格納
        //!< Data[0-9]:ECU Part Number(ASCII character)
        if( cpuCommand.data.length >= (ComSubCpu.SC_CMD_ECUPARTNUMBER_INDEX + ComSubCpu.SC_CMD_ECUPARTNUMBER_SIZE)){
            mEcuNumberInfo.mEcuPartNumber =
            ecuNumberInfoDataGet(ComSubCpu.SC_CMD_ECUPARTNUMBER_SIZE,
                    ComSubCpu.SC_CMD_ECUPARTNUMBER_INDEX,
                    cpuCommand.data);
        }
        //!< Data[10-20]:ECU spare part number(ASCII character)
        if( cpuCommand.data.length >= (ComSubCpu.SC_CMD_ECUSPAREPARTNUMBER_INDEX + ComSubCpu.SC_CMD_ECUSPAREPARTNUMBER_SIZE)){
            mEcuNumberInfo.mEcuSparePartNumber =
            ecuNumberInfoDataGet(ComSubCpu.SC_CMD_ECUSPAREPARTNUMBER_SIZE,
                    ComSubCpu.SC_CMD_ECUSPAREPARTNUMBER_INDEX,
                    cpuCommand.data);
        }
        //!< Data[21-35]:ECU Serial Number(ASCII character)
        if( cpuCommand.data.length >= (ComSubCpu.SC_CMD_ECUSERIALNUMBER_INDEX + ComSubCpu.SC_CMD_ECUSERIALNUMBER_SIZE)){
            mEcuNumberInfo.mEcuSerialNumber =
            ecuNumberInfoDataGet(ComSubCpu.SC_CMD_ECUSERIALNUMBER_SIZE,
                    ComSubCpu.SC_CMD_ECUSERIALNUMBER_INDEX,
                    cpuCommand.data);
        }
        //!< Data[36-46]:ECU Hardware Number(ASCII character)
        if( cpuCommand.data.length >= (ComSubCpu.SC_CMD_ECUHARDWARENUMBER_INDEX + ComSubCpu.SC_CMD_ECUHARDWARENUMBER_SIZE)){
            mEcuNumberInfo.mEcuHardwareNumber =
            ecuNumberInfoDataGet(ComSubCpu.SC_CMD_ECUHARDWARENUMBER_SIZE,
                    ComSubCpu.SC_CMD_ECUHARDWARENUMBER_INDEX,
                    cpuCommand.data);
        }
        //!< Data[47]:ECU Hardware Version(ASCII character)
        if( cpuCommand.data.length >= (ComSubCpu.SC_CMD_ECUHARDWAREVERSION_INDEX + ComSubCpu.SC_CMD_ECUHARDWAREVERSION_SIZE)){
            mEcuNumberInfo.mEcuHardwareVersion =
            ecuNumberInfoDataGet(ComSubCpu.SC_CMD_ECUHARDWAREVERSION_SIZE,
                    ComSubCpu.SC_CMD_ECUHARDWAREVERSION_INDEX,
                    cpuCommand.data);
        }
        //!< Data[48-53]:Model Code(ASCII character)
        if( cpuCommand.data.length >= (ComSubCpu.SC_CMD_MODELCODE_INDEX + ComSubCpu.SC_CMD_MODELCODE_SIZE)){
            mEcuNumberInfo.mModelCode = new byte[ComSubCpu.SC_CMD_MODELCODE_SIZE];
            Arrays.fill(mEcuNumberInfo.mModelCode, (byte)0x00);
            mEcuNumberInfo.mModelCode =
                    ecuNumberInfoDataGetBin(mEcuNumberInfo.mModelCode.length,
                            ComSubCpu.SC_CMD_MODELCODE_INDEX,
                            cpuCommand.data);
            ComUtil.outputDebug("mEcuNumberInfo.mModelCode");
            ComUtil.outputDebugHexDump(mEcuNumberInfo.mModelCode, mEcuNumberInfo.mModelCode.length);
        }
        //!< Data[54-64]:Supplier Manufacturer ECU Hardware Part Number(ASCII character)
        if( cpuCommand.data.length >= (ComSubCpu.SC_CMD_SUPPMANUECUHWPN_INDEX + ComSubCpu.SC_CMD_SUPPMANUECUHWPN_SIZE)){
            mEcuNumberInfo.mSuppManuEcuHwPn =
            ecuNumberInfoDataGet(ComSubCpu.SC_CMD_SUPPMANUECUHWPN_SIZE,
                    ComSubCpu.SC_CMD_SUPPMANUECUHWPN_INDEX,
                    cpuCommand.data);
        }

        //・M-CPU ECU情報更新
        //    対象項目について順に処理内容を実施する。
        //※NG検知時(戻り値がERR_FAILED)も機能終了せず次の項目を継続する。
        //※V-CPUとM-CPUの取得データはAPIからの取得値を加工なく比較およびM-CPUへの設定を行う。
        //※V-CPUからのデータが送られてきていない場合、初期値が書き込まれる。

        //【対象項目】
        // ・ECU Part Number       (使用API: getString/setString key = ECU_PART_NUMBER)
        ecuInfoUpdate("ECU_PART_NUMBER", mEcuNumberInfo.mEcuPartNumber);
        // ・ECU spare part number (使用API: getString/setString key = ECU_SPARE_PART_NUMBER)
        ecuInfoUpdate("ECU_SPARE_PART_NUMBER", mEcuNumberInfo.mEcuSparePartNumber);
        // ・ECU Serial Number     (使用API: getString/setString key = ECUSERIALNUMBER)
        ecuInfoUpdate("ECUSERIALNUMBER", mEcuNumberInfo.mEcuSerialNumber);
        // ・ECU Hardware Number   (使用API: getString/setString key = ECU_HARDWARE_NUMBER)
        ecuInfoUpdate("ECU_HARDWARE_NUMBER", mEcuNumberInfo.mEcuHardwareNumber);
        // ・ECU Hardware Version  (使用API: getString/setString key = ECU_HARDWARE_VERSION)
        ecuInfoUpdate("ECU_HARDWARE_VERSION", mEcuNumberInfo.mEcuHardwareVersion);
        // ・Model Code            (使用API: getByteArray/setByteArray key = MODEL_CODE)
        ecuInfoUpdateBin("MODEL_CODE", mEcuNumberInfo.mModelCode);
        // ・Supplier Manufacturer ECUHardware Part Number (使用API: getString/setString key = SUPP_MANU_ECU_HW_PN)
        ecuInfoUpdate("SUPP_MANU_ECU_HW_PN", mEcuNumberInfo.mSuppManuEcuHwPn);

        //・CPU間データ補正_ECU情報_終了処理実施
        ecuNumberEnd();
    }

    // -------------------------------------------------------------------------
    /*!
        PartsNumber更新
        @param                -
        @return               -
        @note                 -
        @history        Date            Name            Note
                        2021/xx/xx      J.Nakano
    */
    private void updatePartsNumber() {

        //・検索ModelCode取得→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByteArray(Key="MODEL_CODE")
        int retCode;
        byte[] byteModelCode = new byte[DIAG_MODEL_CODE_SIZE];
        retCode = VehicleConfigManager.getInstance().getByteArray("MODEL_CODE", byteModelCode);

        //  ・[APIエラー発生時]
        //  ・[取得値の先頭バイト = 0x00時]
        //  ・[取得値がASCIIに変換不可時]
        //    ・検索ModelCodeに"DEFAULT"設定
        String modeCodeStr = MODEL_CODE_DEFAULT; //検索ModelCode 初期値："DEFAULT"
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            ComUtil.outputDebug("getByteArray(MODEL_CODE) return error");
        } else if (byteModelCode[0] == 0x00) {
            ComUtil.outputDebug("getByteArray(MODEL_CODE) get param = 0x00");
        } else {
            //0x00を含むbyte配列から作成したStringには0x00分のlengthから含まれてしまう。
            //ModelCodeはバイナリデータなので0x00が含まれる可能性があるため、
            //ASCII変換でStringを作成する前に0x00を除外したbyte配列に再構築しておく
            int len = byteModelCode.length;
            for (int ii = 1; ii < byteModelCode.length; ii++) { //[0]=0x00の場合はelseに来ない
                if (byteModelCode[ii] == 0x00) {
                    len = ii;
                    break;
                }
            }
            byte[] byteModelCodeNonNull = Arrays.copyOf(byteModelCode, len);
            //byte配列 ⇒ ASCII変換
            String tmpAsciiStr = ComUtil.getAsciiStringFromByte(byteModelCodeNonNull);
            if (tmpAsciiStr == null) {
                //ASCII変換できない文字が含まれていた場合
                ComUtil.outputDebug("getByteArray(MODEL_CODE) is not Ascii");
                ComUtil.outputDebugHexDump(byteModelCode, byteModelCode.length);
            } else {
                //正常ケース:検索ModelCode設定
                modeCodeStr = tmpAsciiStr;
            }
        }

        //・CSVファイル検索(キー：検索ModelCode)
        String[] resultLineElement = readPartNumberCmodeCodeStr(modeCodeStr);

        //・M-CPU PartsNumber情報作成 → mPNInfoに格納
        createPartsNumberImpl(resultLineElement);

        //・M-CPU PartsNumber情報設定
        //    全項目について作成した情報をVehicleConfigManagerを使用して設定する。
        updatePartsNumberImpl("CODEP_ECU_PN", mPnInfo.mCodepEcuPN, DIAG_PN_LEN_CODEP_ECU_PN);
        updatePartsNumberImpl("CODEP_SW_PN",  mPnInfo.mCodepSwPN, DIAG_PN_LEN_CODEP_SW_PN);
        updatePartsNumberImpl("EBOM_ECU_PN",  mPnInfo.mEbomEcuPN, DIAG_PN_LEN_EBOM_ECU_PN);
        updatePartsNumberImpl("EBOM_SW_PN",   mPnInfo.mEbomSwPN, DIAG_PN_LEN_EBOM_SW_PN);
        //・M-CPU Me Sdars Presence情報設定
        vcByteUpdate("ME_SDARS_PRESENCE", mPnInfo.mSxmPresence);
        //・V-CPUへME_SDARS_PRESENCEの情報通知
        sendMeSdarsPresence(mPnInfo.mSxmPresence);
       
    }

    // -------------------------------------------------------------------------
    /*!
        FOTA用 PartsNumber更新
        @param                -
        @return               -
        @note                 -
        @history        Date            Name            Note
                        2021/04/13      K.Matsuo
    */
    private void updatePartsNumberFota() {
        
        //////// FOTA_HW_PART_NUMBER ////////////
        byte[] bufHwPn = new byte[46];
        Arrays.fill(bufHwPn,(byte)0x2A);
        
        // SUPP_MANU_ECU_HW_PN
        setVcDataToBuf(bufHwPn, 10, 11, "SUPP_MANU_ECU_HW_PN");
        // ECU_HARDWARE_NUMBER
        setVcDataToBuf(bufHwPn, 21, 11, "ECU_HARDWARE_NUMBER");
        // ECU_HARDWARE_VERSION (定義上は3byte分だが、HW Versionは1文字のため、Size=1で関数渡しする。
        setVcDataToBuf(bufHwPn, 32, 1, "ECU_HARDWARE_VERSION");
        // CODEP_SW_PN
        setVcDataToBuf(bufHwPn, 35, 11, "CODEP_SW_PN");
            
        // ログに出力
        ComUtil.outputDebug("FOTA_HW_PART_NUMBER = ");
        ComUtil.outputDebugHexDump(bufHwPn, bufHwPn.length );
        
        // VehicleConfigへ書込む
        ecuInfoUpdateBin("FOTA_HW_PART_NUMBER", bufHwPn);
        
            
        //////// FOTA_SW_PART_NUMBER ////////////
        byte[] bufSwPn = new byte[45];
        Arrays.fill(bufSwPn,(byte)0x2A);
    
        // EBOM_SW_PN
        setVcDataToBuf(bufSwPn, 0, 10, "EBOM_SW_PN");
        // CODEP_SW_PN
        setVcDataToBuf(bufSwPn, 10, 11, "CODEP_SW_PN");
        // UPDATE_PKG_VERSION
        int retCode; // VechileConfigの戻り値
        byte[] vcUpdateVersion = new byte[8];   //VehicleConfigから取得用
        retCode = VehicleConfigManager.getInstance().getByteArray("UPDATE_PKG_VERSION", vcUpdateVersion);
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("getByteArray() failed. UPDATE_PKG_VERSION");
            Arrays.fill(vcUpdateVersion,(byte)0x00);
        }
        
        bufSwPn[43] = vcUpdateVersion[1];
        bufSwPn[44] = vcUpdateVersion[2];
            
        // ログに出力
        ComUtil.outputDebug("FOTA_SW_PART_NUMBER = ");
        ComUtil.outputDebugHexDump(bufSwPn, bufSwPn.length);

        // VehicleConfigへ書込む
        ecuInfoUpdateBin("FOTA_SW_PART_NUMBER", bufSwPn);
        
        
        //////// FOTA_HW_PART_NUMBER ////////////
        byte[] bufScomoId = new byte[33];
        Arrays.fill(bufScomoId,(byte)0x2A);
        if(createScomoId(bufScomoId)){
            // SCOMO ID 生成成功
            // VehicleConfigへ書込む
            ecuInfoUpdateBin("SCOMO_ID", bufScomoId);
        }
       
        return;
    }
    
    // -------------------------------------------------------------------------
    /*!
    	FOTA用 PartsNumber更新(VehicleConfigStringデータをbufの所定の位置にStringデータをbyteArray形式で書き込む)
        @param                -
        @return               -
        @note                 -
        @history        Date            Name            Note
                        2021/04/13      K.Matsuo
    */
    private void setVcDataToBuf(byte[] buf, int startPos, int size, String key) {
    
        if(buf.length < (startPos + size)){
            // データをセットするサイズ分バッファサイズがない
            ComUtil.outputDebug("SizeError : startPos = " + startPos + ", size = " + size + ", key = " + key);
            return;
        }
        
        int retCode; // VechileConfigの戻り値
        int i = 0;
            
        VCString strVcData = new VCString();  //VehicleConfigから取得用
        String strData = "";
        retCode = VehicleConfigManager.getInstance().getString(key, strVcData);
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //          ※取得失敗時
            ComUtil.outputDebug("getString() failed. key = " + key);
            return;
        }
        
        // 空白を*に変換する。
        strData = strVcData.value.replace(" ", "*");
        // 文字列をByte配列に変更する。
        byte[] strByte = strData.getBytes();
        int setSize = size;
        if( size > strByte.length ){
            // 小さい方のサイズ分バッファにセットする。
            setSize = strByte.length;
        }

        for(i=0; i < setSize; i++){
             buf[startPos + i] = strByte[i];
        }
                
        return;
        
        
    }

    // -------------------------------------------------------------------------
    /*!
        SCOMO - ID生成
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2021/04/13      K.Matsuo        DiagCmdBase.javaの22F1B9をコピーして作成
    */
    private boolean createScomoId(byte[] bufScomoID) {
        String strRes      = "";                  // 戻り値生成文字列
        String strCanArchi = "";                  // CAN_ARCHI文字列
        String strCountry  = "";                  // 国文字列
    
        int  retCode     = 0;                     //設定結果
        int  i           = 0;                     //ループカウンタ
        VCByte vcByte = new VCByte();             //取得情報

        //VehicleConfig取得(CountryCode)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByte("CAN_ARCHI", vcByte);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("ERR_FAILD for CAN_ARCHI");
            return false;
        }

        ComUtil.outputDebug("CAN_ARCHI = " + vcByte.value);

        // CAN_ARCHIを文字列に変換
        switch(vcByte.value){
            case 0x00:    // AtlLo
                strCanArchi = "ATLLO";
                break;
            case 0x01:    // AtlMi
                strCanArchi = "ATLMI";
                break;
            case 0x02:    // AtlHi
                strCanArchi = "ATLHI";
                break;
            case 0x03:    // Pnet
                strCanArchi = "PNET";
                break;
            default:      // 上記以外
                ComUtil.outputDebug("CAN_ARCHI is the unexpected value.");
                return false;
        }
        
        //FeatureSet取得(GeograpicalRegion)←→FeatureSetService
        if( mComResidentDataInfo.getFeatureSetService() == null ){
            // まだFeatureSetServiceと接続されていない
            ComUtil.outputDebug("DiagService has not connected to FeatureSetService yet.");
            return false;
        }
        
        try{
            int featureGeographicalRegion;
            featureGeographicalRegion = mComResidentDataInfo.getFeatureSetService().getIntFeature(FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());
            ComUtil.outputDebug("featureGeographicalRegion = " + featureGeographicalRegion);

            // 国コードを文字列に変換
            if( GeographicalRegion.values()[featureGeographicalRegion] == GeographicalRegion.CHINA ){
                strCountry = "CHINA";
            } else {
                strCountry = "ROW";
            }
        } catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            ComUtil.outputDebug("getFeatureSetService() error");
            return false;
        }
        
        // SCOMO_ID文字列を作成
        strRes = String.format("R1L%s%s", strCanArchi, strCountry);
        
        // ASCII変換
        byte[] asciiRes = strRes.getBytes(StandardCharsets.US_ASCII);
        
        //設定データ生成
        for(i = 0; i < asciiRes.length && i < bufScomoID.length; i++) {
            bufScomoID[i] = asciiRes[i];
        }
        
       return true;
    }

    // -------------------------------------------------------------------------
    /*!
        Read - PartNumber CSVファイル検索処理
        @param          key キー：検索ModelCode
        @return         検索キーと一致した行、なければ最終行(キー:"DEFAULT")の項目
                        検索キーと一致せず、最終行(キー:"DEFAULT")がCSVファイルに未定義の場合はnullを返す。
        @note           戻り値がnullでない場合は、
                        ・戻り値の[0]要素のみnullでないことを保証する。
                        ・戻り値の要素数がDIAG_PN_TBL_FIELD_NUM件以上あることを保証する。
        @history        Date            Name            Note
                        2021/xx/xx      J.Nakano
    */
    private String[] readPartNumberCmodeCodeStr(String key) {
        String[] resultLineElement = null; //CSV検索結果：使用する行の分割要素
        
        //RawHWIDの設定
        int rawHwid = mComMeConfig.getHwID(mComMeConfig.RAW_HWID_PATH);
        String rawHwidStr = "-";
        
        if(rawHwid != mComMeConfig.HWID_INVALID){
            rawHwidStr = String.format("%d", (rawHwid >> DIAG_PN_TBL_RAW_HWID_BIT_SHIFT));
            ComUtil.outputDebug("rawHwidStr : " + rawHwidStr);
        }

        //・CSVファイル検索(キー：検索ModelCode)
        //  ※最終行(MODEL_CODE = "DEFAULT")までループ
        //    一致した場合はループ終了
        File file = new File(DIAG_PNL_TBL_PATH);
        try (FileReader fileReader = new FileReader(file);
            BufferedReader bufferReader = new BufferedReader(fileReader)) {
            String line;

            //1行ずつ読み込み
            while ((line = bufferReader.readLine()) != null) {
                //1行の各項目をString配列に分間して格納
                String[] elements = line.split(",");
                if(elements[DIAG_PN_TBL_POS_MODEL_CODE].equals(MODEL_CODE_DEFAULT)){
                    // 最終行("DEFAULT")に到達した場合、無条件に各項目を戻り値に格納
                    resultLineElement = elements;
                    break;
                } else if(elements[DIAG_PN_TBL_POS_MODEL_CODE].equals(key)){
                    // 検索キーと一致
                    if (elements.length < DIAG_PN_TBL_FIELD_NUM) {
                        //行のデータ項目数が不足しているので読み飛ばす。
                        ComUtil.outputDebug("csv invalid line:" + line);
                    } else if(elements.length == DIAG_PN_TBL_FIELD_NUM){
                        // RawHWIDの判別不要でHITした行の各項目を戻り値に格納
                        resultLineElement = elements;
                        break;
                    } else {
                        if((elements[DIAG_PN_TBL_POS_RAW_HWID].equals("-")) ||                    // CSVのRawHWID = "-"
                           (elements[DIAG_PN_TBL_POS_RAW_HWID].equals(rawHwidStr))){              // CSVのRawHWID = HUのRawHWID
                            // RawHWIDの判断が必要でHITした行の各項目を戻り値に格納
                            resultLineElement = elements;
                            break;
                        }
                    }
                } else {
                    // 検索キーと一致しなかったため、何もせずに次の行へ
                }
            }
            
            // VehicleName内に"GEN5"があるかのチェック
            if(resultLineElement[DIAG_PN_TBL_POS_VEHICLE_NAME].toUpperCase().contains("GEN5")){
                // 含まれているためGen5として処理する。
                mComResidentDataInfo.setIsGen5(true);
            } else {
                // 含まれていないためGen4として処理する。
                mComResidentDataInfo.setIsGen5(false);
            }

        } catch (IOException e) {
            //Exception発生(FileNotFoundExceptionはIOExceptionのサブクラスなのでcatch不要)
            e.printStackTrace();
            ComUtil.outputDebug("file I/O error");
        } catch (Exception e) {
            e.printStackTrace();
            ComUtil.outputDebug("other error");
        }
        
        return resultLineElement;
    }

    // -------------------------------------------------------------------------
    /*!
        M-CPU PartsNumber情報作成
        @param          csvLineElement CSV検索結果：使用する行の分割要素、該当行が無い or エラー時はnull
        @return               -
        @note           M-CPU PartsNumber情報を作成し、mPNInfoに格納する
        @history        Date            Name            Note
                        2021/xx/xx      J.Nakano
    */
    private void createPartsNumberImpl(String[] csvLineElement) {
        //・M-CPU PartsNumber情報作成
        //  検索結果により設定する各PartsNumber情報を作成する。
        if (csvLineElement == null) {
            //  ・[CSVファイルアクセスエラー発生時(ファイルなしやリードエラーなど)]
            //      各項目に以下の値を設定に使用する(設定パターン3(異常))
            int retCode;                       //VehicleConfig戻り値
            VCString vcData = new VCString();  //VehicleConfigから取得用

            mPnInfo.mModelCode = MODEL_CODE_UNKNOWN;  //HUから取得した情報であることを設定

            //      ・Codep_ECU_PartsNumber
            //          VehicleConfigManager.getString(key=""ECU_SPARE_PART_NUMBER"")の値
            retCode = VehicleConfigManager.getInstance().getString("ECU_SPARE_PART_NUMBER", vcData);
            //noinspection deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //          ※取得失敗時：固定All Space(0x20)埋め
                ComUtil.outputDebug("[ECU_SPARE_PART_NUMBER] Error getByteArray return ERR_FAILED");
                mPnInfo.mCodepEcuPN = String.format("%-" + DIAG_PN_LEN_CODEP_ECU_PN + "c", 0x20);
            } else {
                mPnInfo.mCodepEcuPN = vcData.value;
            }

            //      ・Codep_SW_PartsNumber
            //          固定All Space(0x20)埋め
            mPnInfo.mCodepSwPN = String.format("%-" + DIAG_PN_LEN_CODEP_SW_PN + "c", 0x20);

            //      ・EBOM_ECU_PartsNumber
            //          VehicleConfigManager.getString(key=""ECU_PART_NUMBER"")の値
            retCode = VehicleConfigManager.getInstance().getString("ECU_PART_NUMBER", vcData);
            //noinspection deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //          ※取得失敗時：固定All Space(0x20)埋め
                ComUtil.outputDebug("[ECU_PART_NUMBER] Error getByteArray return ERR_FAILED");
                mPnInfo.mEbomEcuPN = String.format("%-" + DIAG_PN_LEN_EBOM_ECU_PN + "c", 0x20);
            } else {
                mPnInfo.mEbomEcuPN = vcData.value;
            }

            //      ・EBOM_SW_PartsNumber
            //          固定All Space(0x20)埋め
            mPnInfo.mEbomSwPN = String.format("%-" + DIAG_PN_LEN_EBOM_SW_PN + "c", 0x20);

        } else if (csvLineElement[DIAG_PN_TBL_POS_MODEL_CODE].equals(MODEL_CODE_DEFAULT)) {
            //  ・[一致行のModelCode = "DEFAULT"]
            //  ・[一致行なし]
            //      各項目に以下の値を設定に使用する(設定パターン2(異常))
            int retCode;                       //VehicleConfig戻り値
            VCString vcData = new VCString();  //VehicleConfigから取得用

            mPnInfo.mModelCode = csvLineElement[DIAG_PN_TBL_POS_MODEL_CODE];

            //      ・Codep_ECU_PartsNumber
            //          VehicleConfigManager.getString(key=""ECU_SPARE_PART_NUMBER"")の値
            retCode = VehicleConfigManager.getInstance().getString("ECU_SPARE_PART_NUMBER", vcData);
            //noinspection deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //          ※取得失敗時：固定All Space(0x20)埋め
                ComUtil.outputDebug("[ECU_SPARE_PART_NUMBER] Error getByteArray return ERR_FAILED");
                mPnInfo.mCodepEcuPN = String.format("%-" + DIAG_PN_LEN_CODEP_ECU_PN + "c", 0x20);
            } else {
                mPnInfo.mCodepEcuPN = vcData.value;
            }

            //      ・Codep_SW_PartsNumber
            //          CSVのMODEL_CODE="DEFAULT"行の値
            mPnInfo.mCodepSwPN = csvLineElement[DIAG_PN_TBL_POS_CODEP_SW_PN];

            //      ・EBOM_ECU_PartsNumber
            //          VehicleConfigManager.getString(key=""ECU_PART_NUMBER"")の値
            retCode = VehicleConfigManager.getInstance().getString("ECU_PART_NUMBER", vcData);
            //noinspection deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //          ※取得失敗時：固定All Space(0x20)埋め
                ComUtil.outputDebug("[ECU_PART_NUMBER] Error getByteArray return ERR_FAILED");
                mPnInfo.mEbomEcuPN = String.format("%-" + DIAG_PN_LEN_EBOM_ECU_PN + "c", 0x20);
            } else {
                mPnInfo.mEbomEcuPN = vcData.value;
            }

            //      ・EBOM_SW_PartsNumber
            //          CSVのMODEL_CODE="DEFAULT"行の値
            mPnInfo.mEbomSwPN = csvLineElement[DIAG_PN_TBL_POS_EBOM_SW_PN];
        } else {
            //  ・[上記以外]
            //      各項目に以下の値を設定に使用する(設定パターン1(正常))
            //
            //      ・Codep_ECU_PartsNumber
            //      ・Codep_SW_PartsNumber
            //      ・EBOM_ECU_PartsNumber
            //      ・EBOM_SW_PartsNumber
            //          CSVの一致した行の値
            mPnInfo.mModelCode = csvLineElement[DIAG_PN_TBL_POS_MODEL_CODE];
            mPnInfo.mCodepEcuPN = csvLineElement[DIAG_PN_TBL_POS_CODEP_ECU_PN];
            mPnInfo.mCodepSwPN = csvLineElement[DIAG_PN_TBL_POS_CODEP_SW_PN];
            mPnInfo.mEbomEcuPN = csvLineElement[DIAG_PN_TBL_POS_EBOM_ECU_PN];
            mPnInfo.mEbomSwPN = csvLineElement[DIAG_PN_TBL_POS_EBOM_SW_PN];
        }
    
        /////// SXM Precenseの対応
        // CSVファイルの過渡期で含まれない可能性があるため、処理を外だしする。 
        mPnInfo.mSxmPresence = 0;
        String sxmPresence = "None";
    
        if (csvLineElement != null) {
            if( csvLineElement.length > DIAG_PN_TBL_POS_SXM_PRESENCE){
                // CSV内にSXM Presenceが含まれているのでそれを使う
                sxmPresence = csvLineElement[DIAG_PN_TBL_POS_SXM_PRESENCE];
            }
        
            //  ・[一致行のModelCode = "DEFAULT"]
            //  ・[一致行なし]
            //      各項目に以下の値を設定に使用する(設定パターン2(異常))
            //                or
            //      各項目に以下の値を設定に使用する(設定パターン1(正常))

            //      ・SXM Presence
            //          CSVのMODEL_CODE="DEFAULT"行の値
            if( sxmPresence.equalsIgnoreCase("X40")){
                mPnInfo.mSxmPresence = 1;
            } else if( sxmPresence.equalsIgnoreCase("X28")){
                mPnInfo.mSxmPresence = 2;
            } else {
                ComUtil.outputDebug("SXM Presence =[" + sxmPresence + "]");
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        M-CPU PartsNumber情報設定
        @param             key    :指定key
        @param             value  :設定値
        @param             size   :設定サイズ
        @return               -
        @note           引数keyの項目をVehicleConfigManagerに設定する
                        引数のvalueがsize未満の場合は、終端を空白(0x20)で埋めて設定する
        @history        Date            Name            Note
                        2021/xx/xx      J.Nakano
    */
    private void updatePartsNumberImpl(String key, String value, int size) {
        //・M-CPU PartsNumber情報設定
        String setValue;
        //   ・データ丸め
        if (value == null) {
            //        ・[データ = null]
            //              ・固定文字長となるようにSpace(0x20)埋め
            setValue = String.format("%-" + size + "c", 0x20);
        } else if (value.length() < size) {
            //        ・[データ長 < 固定文字長]
            //              ・固定文字長となるようにSpace(0x20)埋め
            setValue = String.format("%-" + size + "s", value);
        } else {
            //        ・[データ長 > 固定文字長]
            //              ・固定文字長となるように終端を切り捨て
            //        ・[上記以外]
            //            丸めなし
            setValue = value.substring(0, size);
        }

        //   ・M-CPU PartsNumber情報設定
        //      既存値とデータ比較を行い、変化がある場合は更新を行う。
        //      ※APIエラーはエラーとなった項目のみ設定せず、正常な項目は設定する。
        //
        //      ・既存値取得→VehicleConfigManager
        //        VehicleConfigManager.getInstance().getString(key = 該当項目のkey)
        //        ・[APIエラー発生時]
        //           ・設定処理を実施しない。
        //
        //      ・[丸め後データ != 既存値]
        //          ・M-CPU PartsNumber情報設定→VehicleConfigManager
        //            VehicleConfigManager.getInstance().setString(key = 該当項目のkey)
        //      ・[上記以外]
        //           設定処理を実施しない
        ecuInfoUpdate(key, setValue);
    }

    // -------------------------------------------------------------------------
    /*!
        ProxiData取得応答受信処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      M.Arimasa
    */
    @SuppressWarnings("UnusedAssignment")   //初期化の明示化
    private void runProxiDataAns() {
        CpuCommand cpuCommand;                                          //受信コマンド情報
        List<Byte> sendData = new ArrayList<>();                         //送信データ
        byte[] mcpuProxiData = new byte[ComDefine.COM_DIAG_PROXIDATA_SIZE];    //M-CPU ProxiData
        int  retCode = Error.ERR_FAILED;                                        //戻り値

        //・ProxiData取得応答監視タイマー停止
        //・ProxiData取得要求リトライ回数=0
        initProxiDataTimer();

        //テンポラリから受信コマンド情報取得
        //cpuCommand = mTmpReceiveData.getOnReceiveCmd();
        cpuCommand = mTmpReceiveData.getOnReceiveCmdD288();

        //受信データサイズチェック
        if ((cpuCommand.data.length
                < ComSubCpu.SC_CMD_PROXIDATA_DATANO_SIZE + ComSubCpu.SC_CMD_PROXIDATA_DATA_SIZE_MIN)
                ||
             (cpuCommand.data.length
                > ComSubCpu.SC_CMD_PROXIDATA_DATANO_SIZE + ComSubCpu.SC_CMD_PROXIDATA_DATA_SIZE_MAX)) {  //サイズNG
            //NG終了処理
            ComUtil.outputDebug("Error RecieveDataLength(V-CPU) length=" + cpuCommand.data.length);
            mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
            return;                        //・以降の処理実施せず終了
        }

        //・DataNoチェック
        //・[受信DataNo != ProxiData情報_要求DataNo]
        int recDataNo = ComSubCpu.SC_CMD_PROXIDATA_DATANO_NONE;     //受信DataNo
        recDataNo = cpuCommand.data[ComSubCpu.SC_CMD_PROXIDATA_DATANO_INDEX];
        if (recDataNo != mProxiDataInfo.mReqDataNo) {       //DataNo NG
            //NG終了処理
            ComUtil.outputDebug("Error DataNo(V-CPU) recDataNo=" + recDataNo
                    + " reqDataNo=" + mProxiDataInfo.mReqDataNo);
            mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
            return;                        //・以降の処理実施せず終了
        }

        //・V-CPU受信データ格納
        int i = 0;
        for (i = ComSubCpu.SC_CMD_PROXIDATA_DATA_INDEX; i < cpuCommand.data.length; i++) {
            mProxiDataInfo.mVcpuData.add(cpuCommand.data[i]);
        }

        switch (recDataNo) {
            case (ComSubCpu.SC_CMD_PROXIDATA_DATANO_0):        //・[受信DataNo = DataNo_0]
                //次のデータ要求

                //・ProxiData情報_要求DataNo : DataNo_1
                mProxiDataInfo.mReqDataNo = ComSubCpu.SC_CMD_PROXIDATA_DATANO_1;

                //・(外)ProxiData取得要求→V-CPU
                //sendCmd(CmdID = D208h, DataNo = ProxiData情報_要求DataNo)
                sendData.clear();
                sendData.add((byte)mProxiDataInfo.mReqDataNo);
                ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_PROXIDATA_REQ, sendData);        //送信

                //・ProxiData取得応答監視タイマー開始
                startProxiDataTimer();

                break;
            case (ComSubCpu.SC_CMD_PROXIDATA_DATANO_1):        //・[受信DataNo = DataNo_1]
                //V-CPU ProxiData取得完了後処理

                //・V-CPU ProxiDataサイズチェック
                //・[ProxiData情報_V-CPUデータのサイズ != ProxiDataサイズ(固定長)]
                if (mProxiDataInfo.mVcpuData.size() != ComDefine.COM_DIAG_PROXIDATA_SIZE) {   //ProxiDataサイズNG
                    //NG終了処理
                    ComUtil.outputDebug("Error ProxiDataSize(V-CPU) size=" + mProxiDataInfo.mVcpuData.size());
                    mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
                    return;                        //・以降の処理実施せず終了
                }

                //・M-CPU ProxiData取得←→VehicleConfigManager
                //    VehicleConfigManager.getInstance().getByteArray
                //                             (key="PROXI_ALL_DATA", ProxiData情報_M-CPUデータ)
                Arrays.fill(mcpuProxiData,(byte)0);
                retCode = VehicleConfigManager.getInstance().getByteArray("PROXI_ALL_DATA", mcpuProxiData);
                if (Error.ERR_FAILED == retCode) {   //・[戻り値=ERR_FAILED]
                    // NG終了処理
                    ComUtil.outputDebug("Error getByteArray return ERR_FAILED");
                    mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
                    return;                        //・以降の処理実施せず終了

                }
                ComUtil.outputDebug("VehicleConfigManager getByteArray(PROXI_ALL_DATA) =");
                ComUtil.outputDebugHexDump(mcpuProxiData, mcpuProxiData.length);

                //・M-CPU ProxiData格納
                mProxiDataInfo.mMcpuData.clear();
                for (i = 0; i < mcpuProxiData.length; i++) {
                    mProxiDataInfo.mMcpuData.add(mcpuProxiData[i]);
                }

                //・M-CPU　ProxiDataサイズチェック
                //・[ProxiData情報_M-CPUデータのサイズ != ProxiDataサイズ(固定長)]
                if (mProxiDataInfo.mMcpuData.size() != ComDefine.COM_DIAG_PROXIDATA_SIZE) {   //ProxiDataサイズNG
                    //NG終了処理
                    ComUtil.outputDebug("Error ProxiDataSize(M-CPU) size=" + mProxiDataInfo.mMcpuData.size());
                    mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
                    return;                        //・以降の処理実施せず終了
                }

                //・ProxiData比較(V-CPUとM-CPUのProxiData内容)
                if ((!Arrays.equals(mProxiDataInfo.mVcpuData.toArray(), mProxiDataInfo.mMcpuData.toArray())) ||
                    (!ComPdItem.getInstance().isProxiVersionCheck())                                         ||
                    (!ComPdItem.getInstance().isAtlProxiAllDataDiffCheck())) {
                    //・[ProxiData情報_V-CPUデータ != ProxiData=ProxiData情報_M-CPUデータ] or
                    //・[PROXIテーブルのVersionが異なる]
                    //・PROXI_ALL_DATAとPROXI_ALL_DATA_UPDATEで差異がある。(前回のPROXI個別更新などで失敗した）
                    //M-CPUのProxiDataをV-CPUのProxiDataで書き換える
                    ComUtil.outputDebug("ProxiDataSeq M-CPU Update");

                    //設定データ変換(V-CPU ProxiDataをM-CPU設定用に変換)
                    byte[] setData = ComUtil.listToPrimitiveArray(mProxiDataInfo.mVcpuData);

                    //nullチェック
                    if (setData == null) {
                        // NG終了処理
                        ComUtil.outputDebug("Error setData is null");
                        mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
                        return;                       //・以降の処理実施せず終了
                    }

                    //・M-CPU ProxiData設定←→VehicleConfigManager
                    //      VehicleConfigManager.getInstance().setByteArray
                    //                  (key="PROXI_ALL_DATA", ProxiData=ProxiData情報_V-CPUデータ)
                    retCode = VehicleConfigManager.getInstance().setByteArray("PROXI_ALL_DATA", setData);
                    if (Error.ERR_FAILED == retCode) {   //・[戻り値=ERR_FAILED]
                        // NG終了処理
                        ComUtil.outputDebug("Error setByteArray return ERR_FAILED");
                        mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
                        return;                       //・以降の処理実施せず終了
                    }

                    //ProxiData個別設定処理結果
                    int resultPdItemAll;
                    //ProxiData個別設定処理実施
                    resultPdItemAll = ComPdItem.getInstance().setPdItemAll();
                    //ProxiData個別設定処理結果出力
                    ComUtil.outputDebug("setPdItem result : " + resultPdItemAll);

                    //・ME_Config更新処理
                    //　Matrix(System) - 内部処理(ME_Config更新)実施
                    boolean resultMeConf = mComMeConfig.updateMeConfig(); //ME_Config設定( to VehicleConfigManager )
                    //noinspection PointlessBooleanExpression
                    if (resultMeConf == false) {
                        //ME_Config更新処理失敗
                        ComUtil.outputDebug("updateMeConfig failed");
                    } else {
                        //ME_Config更新処理成功
                        ComUtil.outputDebug("updateMeConfig success");
                    }
                    
                    //Renegadeの場合PROXI_MODEL_YEARを更新する。
                    boolean resultMY = ComPdItem.getInstance().updateModelYearForRenegade();
                    if( resultMY == false ){
                        //ModelYearの更新失敗
                        ComUtil.outputDebug("ModelYear update failed");
                    } else {
                        //ModelYearの更新成功 or 更新なし
                        ComUtil.outputDebug("ModelYear update success");
                    }
                    
                    if( (resultPdItemAll == Error.ERR_SUCCESS) &&
                        (resultMeConf)                         &&
                        (resultMY)                             ){
                        // PROXI個別更新、ME_Config、ModelYearの更新全て成功の場合PROXI_ALL_DATA_UPDATEを更新する。
                        ComPdItem.getInstance().atlProxiAllDataUpdate();
                    }
                }

                //CPU間データ補正 正常終了処理
                ComUtil.outputDebug("ProxiDataSeq FIN");
                //・CPU間データ補正情報初期化
                mProxiDataInfo.clear();

                break;
            default:
                //NG終了処理
                ComUtil.outputDebug("Error DataNo(V-CPU)_2 recDataNo=" + recDataNo
                                                + " reqDataNo=" + mProxiDataInfo.mReqDataNo);
                mProxiDataInfo.clear();     //・CPU間データ補正情報初期化
                //return;                       //・以降の処理実施せず終了
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Screen更新処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void startScreenUpdate() {
        //Screen機能用ハンドラータイマー開始(60秒)
        //noinspection Convert2Lambda

        if(mScreenTimerRunnable != null){
            // 既にタイマーが動いている場合、一度止めて、以降の処理で再度60秒タイマーを開始する。
            ComUtil.outputDebug("Screen Update Timer is restart.");
            mScreenTimerHandler.removeCallbacks(mScreenTimerRunnable);
            mScreenTimerRunnable = null;
        }

        mScreenTimerRunnable = new Runnable(){
            @Override
            public void run() {
                int param1 = 0;
                List<Byte> param2 = new ArrayList<>();

                //Screen機能用ハンドラータイマータイムアウト
                ComUtil.outputDebug("Screen Update Timer timeout.");
                matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONTIMEOUT,
                                            ComDefine.COM_DIAG_TIMER_SEQNO_4, param2);
                
                //タイマー変数を初期化
                mScreenTimerRunnable = null;
            }
        };
        
        mScreenTimerHandler.postDelayed(mScreenTimerRunnable, ComDefine.COM_DIAG_TIME_60S);

    }

    /*------------------------------------------------------------------------------------------------*/

    // -------------------------------------------------------------------------
    /*! 
        Shutdown時のデータ更新処理(forPNet)
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/09/23      K.Matsuo        
    */
    private void func_Shutdown_updateDataforPnet() {
        
        
        if(ComResidentDataInfo.getInstance().getVcpuCanArchi() != 0x00){
            // PNetではないので、ここで終了する。
            ComUtil.outputDebug("PNet data was not updated. VcpuCanArchi != 0x00.");
            return;
        }
            
        // PROXIデータの書込み処理を実行する。
        boolean updatePnetProxiAllDataFlag = true;
        int resultPdItemAll;
        resultPdItemAll = ComPdItem.getInstance().setPdItemAllforPnet();
        //ProxiData個別設定処理結果出力
        ComUtil.outputDebug("setPdItem result : " + resultPdItemAll);
        if(resultPdItemAll != Error.ERR_SUCCESS){
            // return;  // PROXI更新が失敗しても処理を継続させる。
            ComUtil.outputDebug("PROXI update failed");
            updatePnetProxiAllDataFlag = false;
        }
    
        //・ME_Config更新処理
        //　Matrix(System) - 内部処理(ME_Config更新)実施
        boolean resultMeConfig = mComMeConfig.updateMeConfig(); //ME_Config設定( to VehicleConfigManager )
        //noinspection PointlessBooleanExpression
        if (resultMeConfig == false) {
            //ME_Config更新処理失敗
            ComUtil.outputDebug("updateMeConfig failed");
            updatePnetProxiAllDataFlag = false;
        } else {
            //ME_Config更新処理成功
            ComUtil.outputDebug("updateMeConfig success");
        }
        
        //・SubPartition更新処理実施(CRC Check無, SubPartition1)
        boolean resultSubPartition;
        resultSubPartition = ComSubPartitionFunction.getInstance().requestSubPartitionUpdate(false,
                                                                ComDefine.COM_DIAG_SUBPARTITION_KIND_SP2);
        ComUtil.outputDebug("requestSubPartitionUpdate(SubPartition1) result : " + resultSubPartition);
        if( resultSubPartition == false ){
            updatePnetProxiAllDataFlag = false;
        }
    
        // PROXI個別設定、ME_Config、SubPartition1の更新が全てOKならPNET_PROXI_ALL_DATAを更新する。
        if( updatePnetProxiAllDataFlag ){
            ComPdItem.getInstance().updatePnetProxiAllData();
        }else{
            ComUtil.outputDebug("PNET_PROXI_ALL_DATA was not updated because error occurred.");
        }

        //・SplashScreen/StartupAnimation更新
        boolean resultScreen;
        int displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize(); //画面情報->画面サイズ

        if (displayResolution != ComDefine.COM_SCREENSIZE_DEFAULT) {
            //・[画面情報->画面サイズ != -1(未取得)]　
            //　・Screen更新処理実施(CRC Check無, SplashScreen)
            resultScreen = ComScreenFunction.getInstance().requestScreenUpdate(
                    false, ComDefine.COM_DIAG_SCREEN_KIND_SS);
            ComUtil.outputDebug("requestScreenUpdate(SplashScreen) result : " + resultScreen);
            //　・Screen更新処理実施(CRC Check無, StartupAnimation)
            resultScreen = ComScreenFunction.getInstance().requestScreenUpdate(
                    false, ComDefine.COM_DIAG_SCREEN_KIND_SA);
            ComUtil.outputDebug("requestScreenUpdate(StartupAnimation) result : " + resultScreen);
        } else {
            ComUtil.outputDebug("Skip requestScreenUpdate - displayResolution: " + displayResolution);
        }

        //・JAVA_APPS_START_CONFIG更新処理実施
        boolean resultJavaAppStartup;
        resultJavaAppStartup = ComAppStartFunction.getInstance().requestAppStartUpdate();
        ComUtil.outputDebug("requestAppStartUpdate result : " + resultJavaAppStartup);
        
        return;
        
    }
    
    // -------------------------------------------------------------------------
    /*!
        TBM監視処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2020/08/28      K.Matsuo
    */
    private void checkTbmStatus() {
        // PROXI情報取得
        int retCode; //設定結果
        VCByte byteData = new VCByte(); //取得情報
        
        if(mTbmCheckWorkingFlg){
            // 既にタイマー動作中のため、再度実行しない
            //ComUtil.outputDebug("TBM Check has been started.");
            return;
        }
    
        if(!mTbmMonitorEnableFlg){
            // TBM監視Flagがfalseなので以降の処理は行わない。
            // ComUtil.outputDebug("TBM Check is not executed because MonitorEnableFlg is false.");
            return;
        }

        if(ComResidentDataInfo.getInstance().getVcCanArchiPnet()){
            // PNetの場合監視処理を行わない。
            ComUtil.outputDebug("The HU is working in PNet.");
            mTbmMonitorEnableFlg = false;
            return;
        }

        byte usbPresent;                //「USB_Connection_PRESENT」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_USB_CONNECTION_PRESENT", byteData);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("USB_CONNECTION_PRESENT get failed");
            mTbmMonitorEnableFlg = false;
            return;
        }
        usbPresent = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(USB_CONNECTION_PRESENT) result=" + retCode + " value=" + usbPresent);
        
        if(usbPresent == 0){
            // Absentなのでタイマー開始しない
            ComUtil.outputDebug("USB_CONNECTION_PRESENT is Absent");
            mTbmMonitorEnableFlg = false;
            return;
        }
        
        byte tbmPresent;                //「TBM_Present」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_CAN_NODE_35", byteData);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PROXI_CAN_NODE_35 get failed");
            mTbmMonitorEnableFlg = false;
            return;
        }
        tbmPresent = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_CAN_NODE_35) result=" + retCode + " value=" + tbmPresent);
        
        if(tbmPresent == 0){
            // Absentなのでタイマー開始しない
            ComUtil.outputDebug("TBM_Present is Absent");
            mTbmMonitorEnableFlg = false;
            return;
        }

        //TbmCheckTimerを開始するため動作中とする。
        mTbmCheckWorkingFlg = true;

        //TBMを3秒周期で監視する。
        mTbmCheckRunnable = new Runnable(){
            @Override
            public void run() {
                boolean tbmResult;
                if( !mTbmCheckWorkingFlg ){
                    // WorkingFlgがfalseなので周期タイマーを止める。
                    mTbmCheckTimerHandler.removeCallbacks(mTbmCheckRunnable);
                    mTbmCheckRunnable = null;
                    return;
                }
            
                tbmResult = UserInterface.getInstance().checkTbmNetwork();
                if(tbmResult && mDtcNotifyEnableFlg){
                    // TBM状態に変化があり送信許可状態であるため、DTC通知を行う。
                    List<Byte> sendData = new ArrayList<>();                         //送信データ
                    int tbmConnectionStatus;
                    sendData.clear();
                    // data1-3(固定値)
                    sendData.add((byte)0x94);
                    sendData.add((byte)0xDB);
                    sendData.add((byte)0x13);
                    // data4
                    tbmConnectionStatus = mComResidentDataInfo.getTbmConnectionStatus();
                    sendData.add((byte)tbmConnectionStatus);
                    ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DTC_NOTIFICATION, sendData);        //送信
                    // ComUtil.outputDebug("SEND TBM connection status DTC with " + tbmConnectionStatus);       //LogはComSubCpuで出るのでここでは抑止する。
                }
                mTbmCheckTimerHandler.postDelayed(this, ComDefine.COM_DIAG_TIME_3S);
            }
        };
        
        mTbmCheckTimerHandler.postDelayed(mTbmCheckRunnable, ComDefine.COM_DIAG_TIME_60S);
    }

    // -------------------------------------------------------------------------
    /*!
        USB Media HUB Port監視処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2020/09/09      K.Matsuo
    */
    private void checkUmhPortDtcStatus() {
        // PROXI情報取得
        int retCode; //設定結果
        VCByte byteData = new VCByte();         // USB Presence取得情報
        VCString stringData = new VCString();   // VehicleModel取得情報
        byte usbPresence;                       // PROXI_USB_PRESENCE/PNET_PROXI_USB_PRESENCE 取得値
        
        if(mUmhPortCheckWorkingFlg){
            // 既にタイマー動作中のため、再度実行しない
            //ComUtil.outputDebug("USB Media Hub Port Check has been started.");
            return;
        }
        
        if(!mUmhPortMonitorEnableFlg){
            // USBMediaHUB Port監視Flagがfalseなので以降の処理は行わない。
            // ComUtil.outputDebug("USB Media Hub Port is not executed because MonitorEnableFlg is false.");
            return;
        }

        if(ComResidentDataInfo.getInstance().getVcCanArchiPnet()){
            // PNetの場合は、機種関係なく監視を実施する。
            retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_USB_PRESENCE", byteData);
            //noinspection deprecation,deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                ComUtil.outputDebug("PNET_PROXI_USB_PRESENCE get failed");
                mUmhPortMonitorEnableFlg = false;
                return;
            }
            usbPresence = byteData.value; //取得値確保
            ComUtil.outputDebug("getByte(PNET_PROXI_USB_PRESENCE) result=" + retCode + " value=" + usbPresence);
            
            if(usbPresence == 0){
                // Absentなのでタイマー開始しない
                ComUtil.outputDebug("USB_PRESENCE is Absent");
                mUmhPortMonitorEnableFlg = false;
                return;
            }
        } else {
            // Atlの場合
            String vehicleModel = "";             //「VehicleModel」取得値
            retCode = VehicleConfigManager.getInstance().getString("VEHICLE_MODEL", stringData);
            if (VehicleConfigManager.ERR_FAILED == retCode) {  //・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("VehicleModel get failed");
                mUmhPortMonitorEnableFlg = false;
                return;
            }
            
            vehicleModel = stringData.value;
            
         if(!isUsbMediaHubAvailableForAtl(vehicleModel)){
            // 対象車種じゃないのでタイマー開始しない
                // 上記比較文字列は、ME_CONFIG_VM.csvのVEHICLE_MODELに設定する値と同一とすること。
                ComUtil.outputDebug("VehicleModel is not matched. :" + vehicleModel );
                mUmhPortMonitorEnableFlg = false;
                return;
            }
            
            retCode = VehicleConfigManager.getInstance().getByte("PROXI_USB_PRESENCE", byteData);
            //noinspection deprecation,deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                ComUtil.outputDebug("USB_PRESENCE get failed");
                mUmhPortMonitorEnableFlg = false;
                return;
            }
            usbPresence = byteData.value; //取得値確保
            ComUtil.outputDebug("getByte(USB_PRESENCE) result=" + retCode + " value=" + usbPresence);
            
            if(usbPresence == 0){
                // Absentなのでタイマー開始しない
                ComUtil.outputDebug("USB_PRESENCE is Absent");
                mUmhPortMonitorEnableFlg = false;
                return;
            }
        }
        
        if(usbPresence > ComDefine.COM_DIAG_UMH_PORT_DTC_NUM){
            // 最大Port数を超えているため、最大Port数に丸め込む
            usbPresence = ComDefine.COM_DIAG_UMH_PORT_DTC_NUM;
            ComUtil.outputDebug("USBPresence is changed to " + usbPresence);
        }

        // USB_PRESENCEで取得した値を有効なUSBポート数として設定する。
        mComResidentDataInfo.setUmhPortAvailableNum(usbPresence);
        
        //USB MediaHub PortCheckTimerを開始するため動作中とする。
        mUmhPortCheckWorkingFlg = true;

        //USB MediaHUB PortをX秒周期で監視する。
        mUmhPortCheckRunnable = new Runnable(){
            @Override
            public void run() {
                if( !mUmhPortCheckWorkingFlg ){
                    // WorkingFlgがfalseなので周期タイマーを止める。
                    mUmhPortCheckTimerHandler.removeCallbacks(mUmhPortCheckRunnable);
                    mUmhPortCheckRunnable = null;
                     return;
                }
                
                if(mUmhIgnoreOccurCnt < ComDefine.COM_DIAG_UMH_IGNORE_OCCUR_CNT){
                    // 0-4の間はカウントアップさせる。
                    // 5回カウントアップしたら、カウントアップを止める。
                    // (3秒周期のため、5回カウントアップにより15秒経過したと判断する。)
                    mUmhIgnoreOccurCnt++;
                }
                
                // USBMediaHub情報を取得する。
                UserInterface.getInstance().getMediaHubInfo();
                if(mDtcNotifyEnableFlg){
                    // DTC送信許可
                    for(int i=0; i < ComDefine.COM_DIAG_UMH_PORT_DTC_NUM; i++){  // 送信処理の際、無効Portは常にNOT_TESTEDとなるため、毎度ループ数を最大行っても送信されない。
                        if(mComResidentDataInfo.getUmhPortDtcSendFlg(i)){
                            // USBMediaHubポート状態に変化があったためDTC通知を行う。
                            List<Byte> sendData = new ArrayList<>();                         //送信データ
                            int umhPortStatus = mComResidentDataInfo.getUmhPortDtcStatus(i);
                            sendData.clear();
                            // data1-3
                            sendData.add((byte)0x95);          // data1
                            sendData.add((byte)(0xA1+i));      // data2  本件のDTCの起点は0xA1であるため、0xA1にカウンタiを足す。即ちポート1=0xA1、ポート2=0xA2 ・・・となる。
                            sendData.add((byte)0x00);          // data3
                            // data4
                            sendData.add((byte)umhPortStatus);
                            ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DTC_NOTIFICATION, sendData);        //送信
                            // 送信フラグOff
                            mComResidentDataInfo.setUmhPortDtcSendFlg(i, false);
                        }
                    }
                }
                mUmhPortCheckTimerHandler.postDelayed(this, ComDefine.COM_DIAG_TIME_3S);        // 周期タイマ
            }
        };
        
        mUmhPortCheckTimerHandler.postDelayed(mUmhPortCheckRunnable, ComDefine.COM_DIAG_TIME_3S);   // 開始までの時間
    }

    // -------------------------------------------------------------------------
    /*!
        DTC監視タイマー停止
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2020/09/11      K.Matsuo
    */
    private void stopDtcTimer(){
        //TbmCheckTimerを止める。
        mTbmCheckWorkingFlg = false;
        //NotTestedに戻す。
        mComResidentDataInfo.setTbmConnectionStatus(ComDefine.COM_DIAG_DTC_NOT_TESTED);
        //TBM監視可能Flag初期化
        mTbmMonitorEnableFlg = true;
        
        //USB MediaHub CheckTimerを止める。
        mUmhPortCheckWorkingFlg = false;
        //NotTested／送信不要に戻す。
        for(int i= 0; i < ComDefine.COM_DIAG_UMH_PORT_DTC_NUM; i++){
            mComResidentDataInfo.setUmhPortDtcStatus(i, ComDefine.COM_DIAG_DTC_NOT_TESTED);
            mComResidentDataInfo.setUmhPortDtcSendFlg(i, false);
        }
        
        //USB MediaHUB監視可能Flag初期化
        mUmhPortMonitorEnableFlg = true;
        //USB MediaHUB OCCUR無視カウンタ初期化
        mUmhIgnoreOccurCnt = 0;
    }

    // -------------------------------------------------------------------------
    /*!
        USB Media HUB 全Port 強制送信
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2021/10/11      K.Matsuo
    */
    private void forceSendUmhAllPortDtcStatus() {
        if(!mDtcNotifyEnableFlg){
            // DTC送信不許可のため即リターン
            return;
        }
        
        ComUtil.outputDebug("Force send UMH:NotTested");
        
        // DTC送信許可
        for(int i=0; i < ComDefine.COM_DIAG_UMH_PORT_DTC_NUM; i++){
            // USBMediaHubポート状態に変化があったためDTC通知を行う。
            List<Byte> sendData = new ArrayList<>();                         //送信データ
            sendData.clear();
            // data1-3
            sendData.add((byte)0x95);          // data1
            sendData.add((byte)(0xA1+i));      // data2  本件のDTCの起点は0xA1であるため、0xA1にカウンタiを足す。即ちポート1=0xA1、ポート2=0xA2 ・・・となる。
            sendData.add((byte)0x00);          // data3
            // data4
            sendData.add((byte)ComDefine.COM_DIAG_DTC_NOT_TESTED);
            ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DTC_NOTIFICATION, sendData);        //送信
            
        }
    }

    // -------------------------------------------------------------------------
    /*!
        USB Media HUB 車種ごとの利用可否判断
        @param               -
        @return              USB Media HUBの利用可否(true:利用可能、false:利用不可) 
        @note                -
        @history        Date            Name            Note
                        2021/11/11      K.Matsuo
    */
    private boolean isUsbMediaHubAvailableForAtl(String vehicleModel) {
        boolean ret = false;
        
        switch(vehicleModel){
            case DTC_CTRL_VM_TOROMCA:   // Toro MCA
            case DTC_CTRL_VM_COMPASS:   // Compass
            case DTC_CTRL_VM_GCHEROKEE: // G.Cherokee
            case DTC_CTRL_VM_RENEGADE:  // Renegade
            case DTC_CTRL_VM_363:       // 363(376)
            case DTC_CTRL_VM_598:       // 598
            case DTC_CTRL_VM_DT:        // DT
                ret = true;
                break;
            default:
                // 利用不可車種
                break;
        }
        
        return ret;
        
    }

    // -------------------------------------------------------------------------
    /*!
        MAP Data互換性チェック処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2020/09/28      K.Matsuo
    */
    private void checkMapDataCompatible() {
        
        if(ComResidentDataInfo.getInstance().getVcCanArchiPnet()){
            // PNetの場合監視処理を行わない。
            ComUtil.outputDebug("The HU is working in PNet.");
            return;
        }

        // PROXI情報取得
        int retCode; //設定結果
        VCByte byteData = new VCByte(); //取得情報
        VCString stringData = new VCString();   // VehicleModel取得情報
        
        String vehicleModel = "";             //「VehicleModel」取得値
        retCode = VehicleConfigManager.getInstance().getString("VEHICLE_MODEL", stringData);
        if (VehicleConfigManager.ERR_FAILED == retCode) {  //・[戻り値=ERR_FAILED]
            ComUtil.outputDebug("VehicleModel get failed");
            return;
        }
        
        vehicleModel = stringData.value;
        if(vehicleModel.equals(DTC_CTRL_VM_GCHEROKEE)){
            // WLの場合本Map Data互換DTCを扱わない
            return;
        }
        
        byte navPresent;                //「PROXI_NAV_PRESENCE」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_NAV_PRESENCE", byteData);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PROXI_NAV_PRESENCE get failed");
            return;
        }
        navPresent = byteData.value; //取得値確保
        ComUtil.outputDebug("getByte(PROXI_NAV_PRESENCE) result=" + retCode + " value=" + navPresent);
        
        if(navPresent == 0){
            // Absentなので以降の処理は実施しない
            ComUtil.outputDebug("PROXI_NAV_PRESENCE is Absent");
            return;
        }
        
        byte countryCode;                //「PROXI_COUNTRY_CODE」取得値
        retCode = VehicleConfigManager.getInstance().getByte("PROXI_COUNTRY_CODE", byteData);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            ComUtil.outputDebug("PROXI_COUNTRY_CODE get failed");
            return;
        }
        countryCode = byteData.value; //取得値確保
        int judgeCountryCode = countryCode & 0xFF;

        ComUtil.outputDebug("getByte(PROXI_COUNTRY_CODE) result=" + retCode + " value=" + countryCode + ", int(" + judgeCountryCode + ")" );
        
        int mapCompatibleInfo;
        
        // DTCの判定
        switch (judgeCountryCode) {
            case 12:    //ARUBA (BARBADOS)
            case 13:    //VENEZUELA
            case 15:    //BRAZIL
            case 19:    //BARBADOS & ISLANDS
            case 22:    //BELIZE
            case 24:    //BERMUDA (BARBADOS)
            case 25:    //BOLIVIA
            case 30:    //BRITISH VIRGIN ISLANDS (BARBADOS)
            case 42:    //CAYMAN ISLANDS
            case 45:    //CHILE
            case 47:    //COLOMBIA
            case 50:    //COSTA RICA
            case 52:    //CUBA
            case 58:    //DOMINICA
            case 59:    //DOMINICAN REPUBLIC
            case 60:    //ECUADOR
            case 61:    //BAHAMAS (BARBADOS)
            case 62:    //EL SALVADOR
            case 68:    //FALKLAND ISLANDS (MALVINAS)
            case 72:    //FRENCH GUIANA
            case 77:    //ANGUILLA (BARBADOS)
            case 82:    //GRENADA
            case 83:    //GUADELOUPE
            case 85:    //GUATEMALA
            case 88:    //GUYANA
            case 89:    //HAITI
            case 90:    //HONDURAS
            case 102:   //JAMAICA
            case 120:   //ANTIGUA (BARBADOS)
            case 125:   //MARTINIQUE
            case 141:   //CURAÇAO
            case 144:   //NICARAGUA
            case 151:   //PANAMA
            case 153:   //PARAGUAY
            case 154:   //PERU
            case 179:   //SAINT KITTS AND NEVIS
            case 180:   //SAINT LUCIA
            case 183:   //SAINT VINCENT AND THE GRENADINES
            case 185:   //SURINAME
            case 188:   //ANTARTICA
            case 196:   //TRINIDAD AND TOBAGO
            case 200:   //TURKS AND CAICOS ISLANDS
            case 207:   //URUGUAY
            case 211:   //ARGENTINA
                // MAPデータが存在すると定義されているCountryCodeのため、RESTOREを設定する。
                mapCompatibleInfo = ComDefine.COM_DIAG_DTC_RESTORE;
                break;
            default:
                // 想定外のCountryCodeであるため、OCCURを設定する。
                mapCompatibleInfo = ComDefine.COM_DIAG_DTC_OCCUR;
                break;
        }
        
        // 下記の国々はTomTom地図上には存在するがPROXI_COUNTRY_CODEへの定義がないため、対象外とする。
        // BONAIRE, SINT EUSTATIUS AND SABA
        // CLIPPERTON ISLAND (FRANCE)
        // MONTSERRAT
        // SAINT BARTHÉLEMY
        // SAINT MARTIN (FRENCH PART)
        // SINT MAARTEN (DUTCH PART)
        // SOUTH GEORGIA AND THE SOUTH SANDWICH ISLANDS

        
        // DTC状態をDiagService内で記憶する。
        mComResidentDataInfo.setMapCompatibleDtcStatus(mapCompatibleInfo);

        if(!mDtcNotifyEnableFlg){
            // 送信禁止のためここで終了する。
            return;
        }

        // DTC通知を行う。
        List<Byte> sendData = new ArrayList<>();                         //送信データ
        sendData.clear();
        // data1-3(固定値)
        sendData.add((byte)0xA2);
        sendData.add((byte)0x3B);
        sendData.add((byte)0x00);
        // data4
        sendData.add((byte)mapCompatibleInfo);
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DTC_NOTIFICATION, sendData);        //送信
        
    }

    // -------------------------------------------------------------------------
    /*!
        DTC Clear処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2020/11/13      K.Matsuo        Clearという名前だが現在のDTC値をすべてV-CPUに通知するのみ
    */
    private void execDtcClear(){

        //////////////////////////////////////////
        // USB Media HUBPortのDTC値を通知する
        //////////////////////////////////////////
        for(int i=0; i < ComDefine.COM_DIAG_UMH_PORT_DTC_NUM; i++){
            List<Byte> sendDataUMH = new ArrayList<>();                         //送信データ
            int umhPortStatus = mComResidentDataInfo.getUmhPortDtcStatus(i);
            sendDataUMH.clear();
            // data1-3
            sendDataUMH.add((byte)0x95);          // data1
            sendDataUMH.add((byte)(0xA1+i));      // data2  本件のDTCの起点は0xA1であるため、0xA1にカウンタiを足す。即ちポート1=0xA1、ポート2=0xA2 ・・・となる。
            sendDataUMH.add((byte)0x00);          // data3
            // data4
            sendDataUMH.add((byte)umhPortStatus);
            ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DTC_NOTIFICATION, sendDataUMH);        //送信
            //ComUtil.outputDebug("SEND USBMediaHUB status DTC(" + (i+1) + ") with " + umhPortStatus);       //LogはComSubCpuで出るのでここでは抑止する。
        }

        
        if(ComResidentDataInfo.getInstance().getVcCanArchiPnet()){
            // PNetの場合、以降の通知処理を行わない。
            ComUtil.outputDebug("The HU is working in PNet.");
            return;
        }

        //////////////////////////////////////////
        // TBMのDTC値を通知する
        //////////////////////////////////////////
        List<Byte> sendDataTBM = new ArrayList<>();                         //送信データ
        int tbmConnectionStatus;
        sendDataTBM.clear();
        // data1-3(固定値)
        sendDataTBM.add((byte)0x94);
        sendDataTBM.add((byte)0xDB);
        sendDataTBM.add((byte)0x13);
        // data4
        tbmConnectionStatus = mComResidentDataInfo.getTbmConnectionStatus();
        sendDataTBM.add((byte)tbmConnectionStatus);
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DTC_NOTIFICATION, sendDataTBM);        //送信
        //ComUtil.outputDebug("SEND TBM connection status DTC with " + tbmConnectionStatus);       //LogはComSubCpuで出るのでここでは抑止する。

        //////////////////////////////////////////
        // 地図互換のDTC値を通知する
        //////////////////////////////////////////
        int retCode; //設定結果
        VCString stringData = new VCString();   // VehicleModel取得情報
        
        String vehicleModel = "";             //「VehicleModel」取得値
        retCode = VehicleConfigManager.getInstance().getString("VEHICLE_MODEL", stringData);
        if (VehicleConfigManager.ERR_FAILED == retCode) {  //・[戻り値=ERR_FAILED]
            ComUtil.outputDebug("VehicleModel get failed");
            return;
        }
        
        vehicleModel = stringData.value;
        if(vehicleModel.equals(DTC_CTRL_VM_GCHEROKEE)){
            // WLの場合本Map Data互換DTCを扱わない
            return;
        }

        List<Byte> sendDataMap = new ArrayList<>();                         //送信データ
        int mapCompatibleInfo = mComResidentDataInfo.getMapCompatibleDtcStatus();
        sendDataMap.clear();
        // data1-3(固定値)
        sendDataMap.add((byte)0xA2);
        sendDataMap.add((byte)0x3B);
        sendDataMap.add((byte)0x00);
        // data4
        sendDataMap.add((byte)mapCompatibleInfo);
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DTC_NOTIFICATION, sendDataMap);        //送信
        //ComUtil.outputDebug("SEND MAP Compatible status DTC with " + mapCompatibleInfo);       //LogはComSubCpuで出るのでここでは抑止する。

    }

    // -------------------------------------------------------------------------
    /*!
        MAP Data互換性チェック処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2021/03/02      K.Matsuo
    */
    private void sendMeSdarsPresence(byte sdarsPresence) {
        


        // DTC通知を行う。
        List<Byte> sendData = new ArrayList<>();                         //送信データ
        sendData.clear();
        // data1
        sendData.add((byte)sdarsPresence);
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_SDARS_PRESENCE_CONFIG_NOTIFICATION, sendData);        //送信
        
    }
    

    // -------------------------------------------------------------------------
    /*!
        Runnable Timer停止処理
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2021/12/09      K.Matsuo
    */
    private void stopRunnableTimers() {
        ComUtil.outputDebug("RunnableTimers are stopped");
        // TBM 監視タイマー
        if(mTbmCheckRunnable != null){
            mTbmCheckTimerHandler.removeCallbacks(mTbmCheckRunnable);
            mTbmCheckRunnable = null;
        }
            
        // USB Media HUB 監視タイマー
        if(mUmhPortCheckRunnable != null){
            mUmhPortCheckTimerHandler.removeCallbacks(mUmhPortCheckRunnable);
            mUmhPortCheckRunnable = null;
        }
    }


    // -------------------------------------------------------------------------
    /*!
    テストコード Matrix実行
    This function is used for debugging on PC of DiagService.
    Do not use this source code in other purposes.
    @param            -
    @return            -
    @note            -
    @history        Date            Name            Note
                    2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_MtxRun_Core() {
        int            param1    = 0;
        List<Byte>    param2    = new ArrayList<>();

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_STARTUP_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_STARTUP_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_STARTUP_REQ, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_SHUTDOWN_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_SHUTDOWN_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_SHUTDOWN_REQ, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_RESTART_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_RESTART_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_RESTART_REQ, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D201_REQ, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_START_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_START_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_START_ANS, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_OPE_RESULT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_OPE_RESULT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_OPE_RESULT, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_END_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_END_ANS, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_END_ANS, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRESPONSE, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);

        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CORE.setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CORE.matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);

    }

    // -------------------------------------------------------------------------
    /*!
        テスト用コード(Diag要求コマンド設定)
        This function is used for debugging on PC of DiagService.
        Do not use this source code in other purposes.
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("ALL")        //将来拡張用
    private void test_setDiagReqCmd() {
        List<Byte>        dataList    = new ArrayList<>();
        int                i            =    0;

        int                testcase        =    (0x00000000);  //試験項目(Diagコマンド:コマンドID,その他:0xEExxxxxx)
        int                testpattern    =    (0x00000000);  //試験パターン

        mComInfo.setRecieveCmd(dataList);

        switch (testcase) {
            //■DiagCmd:0x22F180
            case (0x22F180):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x80);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x80);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F181
            case (0x22F181):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x81);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x81);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F182
            case (0x22F182):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x82);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x82);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F194
            case (0x22F194):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x94);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x94);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F195
            case (0x22F195):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x95);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0x95);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22F1A0
            case (0x22F1A0):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0xA0);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xF1);
                        dataList.add((byte)0xA0);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

        //■DiagCmd:0x22280D
            case (0x22280D):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E280D
            case (0x2E280D):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ
                        dataList.add((byte)0x00);        //Market Selection Configuration

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0D);

                        //付加データ
                        dataList.add((byte)0x01);        //Market Selection Configuration

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22280E
            case (0x22280E):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E280E
            case (0x2E280E):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x00);        //Splash Screen

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();
                        
                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x01);        //Splash Screen

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x89);        //Splash Screen

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0xFF);        //Splash Screen

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x0E);

                        //付加データ
                        dataList.add((byte)0x00);        //Splash Screen
                        dataList.add((byte)0x01);        //Splash Screen

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222952
            case (0x222952):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x52);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x52);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E2023
            case (0x2E2023):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 255; i++) {        //PROXI Data(255Byte) ALL 0x00
                            dataList.add((byte)(0x00));
                        }

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 255; i++) {        //PROXI Data(255Byte) ALL 0xFF
                            dataList.add((byte)(0xFF));
                        }

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 255; i++) {        //PROXI Data(255Byte) 0x01～0xFF(255)
                            dataList.add((byte)(i + 1));
                        }

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x20);
                        dataList.add((byte)0x23);

                        //付加データ
                        for (i = 0; i < 256; i++) {        //PROXI Data(255Byte) ALL 0x00
                            dataList.add((byte)(0x00));
                        }

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222829
            case (0x222829):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E2829
            case (0x2E2829):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x00);                //All Not Allowed(0)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0xFF);                //All Allowed(1)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x01);        //[:0] Compass on the bus messaging Authorization:Allowed(1)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x02);        //[:1] GPS on the Bus messaging Authorization:Allowed(1)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x29);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;


                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222921
            case (0x222921):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x21);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x21);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222922
            case (0x222922):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x22);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x22);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222812
            case (0x222812):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x221803
            case (0x221803):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x221806
            case (0x221806):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x06);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x06);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x221808
            case (0x221808):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x08);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0x08);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22500A
            case (0x22500A):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222900
            case (0x222900):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x225009
            case (0x225009):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500803
            case (0x2F500803):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Not Set

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                    //[0x01] Set

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x02);                    //未使用([0x02])

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500800
            case (0x2F500800):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500903
            case (0x2F500903):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);            //0 step

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);            //1 step

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCD);            //205 step

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCE);            //未使用(206 step)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;


            //■DiagCmd:0x2F500900
            case (0x2F500900):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x09);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);
                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();
                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500A00
            case (0x2F500A00):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500E03
            case (0x2F500E03):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Not Set

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                    //[0x01] Set

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x02);                    //未使用([0x02])

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500E00
            case (0x2F500E00):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0E);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);
                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501003
            case (0x2F501003):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);            //0 step

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);            //1 step

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCD);            //205 step

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCE);            //未使用(206 step)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);            //0 step
                        dataList.add((byte)0x00);            //0 step

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501000
            case (0x2F501000):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x10);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222903
            case (0x222903):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222905
            case (0x222905):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x05);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x05);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222953
            case (0x222953):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x53);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x53);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222A00
            case (0x222A00):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x2A);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x2A);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222902
            case (0x222902):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x02);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x02);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222901
            case (0x222901):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x01);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x01);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500A03
            case (0x2F500A03):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Internet Radio (not available)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                    //[0x01] AM

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x0E);                    //[0x0E] USB 2 (USB Media HUB Connection 2)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x0F);                    //未使用(0x0F)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0A);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                    //[0x00] Internet Radio (not available)
                        dataList.add((byte)0x00);                    //[0x00] Internet Radio (not available)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22283F
            case (0x22283F):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2E283F
            case (0x2E283F):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x00);            //0%

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x01);            //1%

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x64);            //100%

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x65);            //未使用(101%)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x3F);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F510003
            case (0x2F510003):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                //未使用(0x00)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);                //[0x01] Rear Camera Video Input

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;


                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);                //未使用(0x00)
                        dataList.add((byte)0x00);                //未使用(0x00)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F510000
            case (0x2F510000):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x51);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();
                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010312
            case (0x31010312):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);        //未使用(0x00)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x01);        //[0x01] Aux In audio 1-Audio Test

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x04);        //[0x04] Rear Camera-Video Test

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x05);        //未使用(0x05)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;


                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);        //未使用(0x00)
                        dataList.add((byte)0x00);        //未使用(0x00)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31020312
            case (0x31020312):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030312
            case (0x31030312):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x12);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500D03
            case (0x2F500D03):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);        //[0x00] Buzzer Off

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01);        //[0x01] 200 Hz Radio Controlled Speaker Switching

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x2B);        //[0x2B] Pink noise Tool Controlled

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0x00000004):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x2C);        //未使用(0x2C)

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);        //[0x00] Buzzer Off
                        dataList.add((byte)0x00);        //[0x00] Buzzer Off

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500D00
            case (0x2F500D00):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0D);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010302
            case (0x31010302):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x02);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x02);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();
                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010321
            case (0x31010321):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030321
            case (0x31030321):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x21);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22FF01
            case (0x22FF01):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x01);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x01);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22FF02
            case (0x22FF02):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x02);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0x02);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x225008
            case (0x225008):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x08);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2218A5
            case (0x2218A5):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0xA5);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0xA5);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2218A7
            case (0x2218A7):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0xA7);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0xA7);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2218A8
            case (0x2218A8):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0xA8);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x18);
                        dataList.add((byte)0xA8);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222840
            case (0x222840):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x40);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x40);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222841
            case (0x222841):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x41);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x41);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222842
            case (0x222842):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x42);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x42);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222843
            case (0x222843):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x43);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x43);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222844
            case (0x222844):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x44);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x44);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500F03
            case (0x2F500F03):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0F);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00); //NotSet

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0F);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x01); //Set

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0F);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x02); //範囲外

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0F);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x01);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0F);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500F00
            case (0x2F500F00):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0F);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0F);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501203
            case (0x2F501203):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x12);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x30);
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x32);
                        dataList.add((byte)0x33);
                        dataList.add((byte)0x34);
                        dataList.add((byte)0x35);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x12);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x12);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501200
            case (0x2F501200):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x12);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x12);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501103
            case (0x2F501103):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x10); //範囲内

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)-1); //最小値未満

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0x00000003):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0xCE); //最大値以上

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010303
            case (0x31010303):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;
                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F501100
            case (0x2F501100):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x11);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);
                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();
                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222846
            case (0x222846):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x46);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x46);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222847
            case (0x222847):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x47);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x47);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222848
            case (0x222848):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x48);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x28);
                        dataList.add((byte)0x48);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010309
            case (0x31010309):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030309
            case (0x31030309):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010307
            case (0x31010307):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31030307
            case (0x31030307):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500C03
            case (0x2F500C03):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x03);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x03);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22500C
            case (0x22500C):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x222951
            case (0x222951):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x51);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0x29);
                        dataList.add((byte)0x51);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31020307
            case (0x31020307):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x07);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31020309
            case (0x31020309):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x02);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x09);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x22FFA0
            case (0x22FFA0):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x22);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2EFFA0
            case (0x2EFFA0):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        //CmdID
                        dataList.add((byte)0x2E);
                        dataList.add((byte)0xFF);
                        dataList.add((byte)0xA0);

                        //付加データ
                        dataList.add((byte)0x00);
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x31010301
            case (0x31010301):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x01);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x31);
                        dataList.add((byte)0x01);
                        dataList.add((byte)0x03);
                        dataList.add((byte)0x01);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            //■DiagCmd:0x2F500C00
            case (0x2F500C00):
                switch (testpattern) {
                    case (0x00000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x00);

                        //付加データ

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    //Diag要求コマンドレングスNG
                    case (0xEE000001):
                        //CmdID
                        dataList.add((byte)0x2F);
                        dataList.add((byte)0x50);
                        dataList.add((byte)0x0C);
                        dataList.add((byte)0x00);

                        //付加データ
                        dataList.add((byte)0x00);

                        //イベント配信
                        mComInfo.setRecieveCmd(dataList);
                        dataList.clear();

                        break;

                    case (0xEE000002):
                        break;

                    default:
                        break;
                }

                break;

            default:
                break;
        }
    }


}
