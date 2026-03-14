/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcmd;

import android.os.RemoteException;
import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdSender;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.MatrixCell;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.StateTransitionMatrix;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcore.DiagCore;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CapabilityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SignalQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SubscriptionInfo;

import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Pattern;

@SuppressWarnings("FieldCanBeLocal")
public class DiagCmdExt2 extends StateTransitionMatrix {
    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    //Diag共通情報
    private final ComDiagCmdInfo mComInfo =     ComDiagCmdInfo.getInstance();
    //Diag送信コマンド
    private final ComDiagCmdSender mCmdSender =     ComDiagCmdSender.getInstance();

    //実行中コマンド種別
    @SuppressWarnings("UnusedAssignment")
    private ComDiagCmdInfo.EDiagCmdType mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE;

    //System停止時に初期化されるデータ管理
    private final ComDataInfo mComDataInfo =   ComDataInfo.getInstance();
    //System停止時に初期化されないデータ管理
    private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance();

    //応答待ちタイマー
    private Timer mAnsTimer = null;
    //リトライタイマー
    private Timer mRestryTimer = null;
    //リトライカウンター
    @SuppressWarnings("unused")     //将来拡張用
    private int mRetryCnt = 0;

    //PR応答格納可最小値
    private static final int DIAG_PRANS_MIN_VALUE = (0x00);
    //PR応答格納可最大値
    private static final int DIAG_PRANS_MAX_VALUE = (0xFF);

    //他アプリ送信リトライ最大数
    private static final int            DIAG_222900_RETRY_MAX       =   (20);
    private static final int            DIAG_225009_RETRY_MAX       =   (20);
    private static final int            DIAG_2F500903_RETRY_MAX     =   (20);
    private static final int            DIAG_2F501003_RETRY_MAX     =   (20);
    private static final int            DIAG_2218A5_RETRY_MAX       =   (20);
    private static final int            DIAG_2218A7_RETRY_MAX       =   (20);
    private static final int            DIAG_2218A8_RETRY_MAX       =   (20);
    private static final int            DIAG_2F500F03_RETRY_MAX     =   (20);
    private static final int            DIAG_2F500F00_RETRY_MAX     =   (20);
    private static final int            DIAG_2F501203_RETRY_MAX     =   (20);
    private static final int            DIAG_2F501103_RETRY_MAX     =   (20);
    private static final int            DIAG_2F500C03_RETRY_MAX     =   (20);
    private static final int            DIAG_222840_RETRY_MAX       =   (20);
    private static final int            DIAG_222841_RETRY_MAX       =   (20);
    private static final int            DIAG_222842_RETRY_MAX       =   (20);
    private static final int            DIAG_222843_RETRY_MAX       =   (20);
    private static final int            DIAG_222844_RETRY_MAX       =   (20);

    //RadioHistoricalData最大値
    private static final int            DIAG_222900_HISTORICAL_DATA_LIMIT   =   (0xFFFF);

    //Step最大値
    private static final int            DIAG_225009_STEP_LIMIT      =   (0xCD);

    //Step異常値
    private static final int            DIAG_225009_STEP_INVALID = (-1);

    //Diagコマンド($225009) - AudioSourceId == SDARS時、PR応答設定値
    private static final int DIAG_225009_SDARS_PR_VALUE = (0x01);

    //Diagコマンド($225008) - PR応答設定値
    private static final int DIAG_225008_PR_VALUE = (0x00);

    //PROXI_SDARS_PRESENCE Absent value
    private static final int DIAG_PROXI_SDARS_PRESENCE_ABSENT = (0x00);

    //PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT Absent value
    private static final int DIAG_PROXI_DAB_PRESENCE_ABSENT = (0x00);

    //PROXI_FM2_PRESENCE Absent value
    private static final int DIAG_PROXI_FM2_PRESENCE_ABSENT = (0x00);

    //IO-Control:Control - Frequency Step Selection Tuner FM2 ($2F 5011 03)
    //Frequency step selection control option最小値(0(0x00))
    private static final int DIAG_FREQUENCT_STE_PARAM_MIN = (0x00);
    //Frequency step selection control option最大値(205(0xCD))
    private static final int DIAG_FREQUENCT_STE_PARAM_MAX = (0xCD);

    //Read - Signal Strength Tuner DAB($22 18A5)
    //Signal stregth of DAB最小値(0)
    private static final int DIAG_SIG_STR_OF_DAB_MIN = (0);
    //Signal stregth of DAB最大値(120)
    private static final int DIAG_SIG_STR_OF_DAB_MAX = (120);
    //BER of DAB Signalサイズ
    private static final int DIAG_BER_OF_DAB_SIG_SIZE = (9);
    //BER of DAB Signal整数部最小値(0)
    private static final int DIAG_SIG_INT_SEC_MIN = (0);
    //BER of DAB Signal整数部最大値(255)
    private static final int DIAG_SIG_INT_SEC_MAX = (255);
    //BER of DAB Signal指数部最小値(-6)
    private static final int DIAG_SIG_INDEX_SEC_MIN = (-6);
    //BER of DAB Signal指数部最大値(0)
    private static final int DIAG_SIG_INDEX_SEC_MAX = (0);
    //BER of DAB Signal整数部桁数最小値(1)
    private static final int DIAG_SIG_INDEX_DIGIT_MIN = (1);
    //BER of DAB Signal整数部桁数最小値(3)
    private static final int DIAG_SIG_INDEX_DIGIT_MAX = (3);

    //Read - Current Frequency Settings Tuner DAB($22 18A8)
    //Actual DAB Channelサイズ
    private static final int DIAG_CHANNELLABEL_SIZE = (3);
    //Actual DAB Channel デフォルト文字("0")
    private static final byte DIAG_CHANNELLABEL_DEFAULT = (0x30);

    // Read - X65 Antenna Status Diagnostics($22 2840)
    //信号状態
    private static final int DIAG_SIGNAL_STATUS_0BARS_NO_SIGNAL = (0x00);    //0 Bars - No Signal
    private static final int DIAG_SIGNAL_STATUS_1BARS_WEAK_SIGNAL = (0x01);    //1 Bar - Weak Signal
    private static final int DIAG_SIGNAL_STATUS_2BARS_MARGINAL_SIGNAL = (0x02);    //2 Bars - Marginal Signal
    private static final int DIAG_SIGNAL_STATUS_3BARS_GOOD_SIGNAL = (0x03);    //3 Bars - Good Signal
    //アンテナ状態
    private static final int DIAG_ANTENNA_STATUS_ANTENNA_OK = (0x00);    //Antenna OK
    private static final int DIAG_ANTENNA_STATUS_ANTENNA_DISCONNECTED = (0x01);    //Antenna Disconnected
    private static final int DIAG_ANTENNA_STATUS_ANTENNA_SHORTED = (0x02);    //Antenna Shorted

    // Read - X65 Signal Quality Diagnostics($22 2841)
    //Signal Strength
    private static final int DIAG_SIGNAL_STRENGTH_NO_SIGNAL = (0x00);    //No Signal
    private static final int DIAG_SIGNAL_STRENGTH_VERY_WEAK_SIGNAL = (0x01);    //Very Weak Signal
    private static final int DIAG_SIGNAL_STRENGTH_WEAK_SIGNAL = (0x02);    //Weak Signal
    private static final int DIAG_SIGNAL_STRENGTH_MARGINAL_SIGNAL = (0x03);    //Marginal Signal
    private static final int DIAG_SIGNAL_STRENGTH_GOOD_SIGNAL = (0x04);    //Good Signal
    //マイナス値(-32768)をゼロとして扱う定義
	private static final int DIAG_SIGNAL_BASE_ZERO = (0x8000);
	

    //Read - X65 Subscription Status($22 2844)
    //PR応答サイズ
    private static final int DIAG_PRANS_SIZE_SATELLITE_SUBSCRIPTION_ID = (14); //Satellite Subscription ID
    private static final int DIAG_PRANS_SIZE_REASON_TEXT = (64); //Reason Text
    private static final int DIAG_PRANS_SIZE_PHONE_NUM = (10); //Phone Number
    //Subscription Status
    private static final String DIAG_SUBSCRIPTION_STATUS_NOT_SUBSCRIBED = "NotSubscribed";  //"NotSubscribed"
    private static final String DIAG_SUBSCRIPTION_STATUS_SUBSCRIBED = "Subscribed";    //"Subscribed"
    private static final String DIAG_SUBSCRIPTION_STATUS_SUBSCRIBED_WNA = "SubscribedDataServicesWithNoAudio";    //"SubscribedDataServicesWithNoAudio"
    private static final String DIAG_SUBSCRIPTION_STATUS_SUSPEND_ALERT = "SuspendAlert";    //"SuspendAlert"
    private static final String DIAG_SUBSCRIPTION_STATUS_SUSPEND_ALERT_WNA = "SuspendAlertDataServicesWithNoAudio";    //"SuspendAlertDataServicesWithNoAudio"
    private static final String DIAG_SUBSCRIPTION_STATUS_SUSPENDED = "Suspended";    //"Suspended"
    private static final String DIAG_SUBSCRIPTION_STATUS_ERROR = "Error";                   //"Error"
    private static final byte DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_NOT_SUBSCRIBED = (byte)0x00;    //"NotSubscribed"
    private static final byte DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_SUBSCRIBED = (byte)0x01;    //"Subscribed"
    private static final byte DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_SUSPEND_ALERT = (byte)0x02;    //"SuspendAlert"
    private static final byte DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_SUSPENDED = (byte)0x03;    //"Suspended"

    //IO-Control:Control - Seek StatusTuner DAB($2F 500F 03)
    //要求付加パラメータ == [0x00] Not Set
    private static final int DIAG_2F500F03_PARAM_NOTSET = (0x00);
    //要求付加パラメータ == [0x01] Set
    private static final int DIAG_2F500F03_PARAM_SET = (0x01);

    //IO-Control:Control - Frequency Step Selection Tuner DAB($2F 5012 03)
    //Band lll(ASCII)サイズ
    private static final int DIAG_BAND_PARAM_SIZE = (3);
    //L Band(ASCII)サイズ
    private static final int DIAG_L_BAND_SIZE = (3);

    //targetIndex初期値
    private static final int DIAG_TARGET_INDEX_DEFAULT = -1;

    //SuspendDate ⇒ PR応答設定
    private static final int DIAG_SUSPEND_YEAR_OFFSET_VALUE = (10); //Suspend Year補正値

    //Sirius複数要素文字列分割
    private static final int DIAG_SIRIUS_STR_LEN_MIN = (5); //最小文字数
    private static final int DIAG_SIRIUS_STR_LEN_MAX = (14); //最大文字数
    private static final String DIAG_SIRIUS_STR_SEPARATOR = "."; //区切り文字
    private static final int DIAG_SIRIUS_STR_SEPARATOR_CNT_MAX = (2); //区切り文字最大数
    private static final int DIAG_SIRIUS_STR_ELEMENT_NUM = (3); //要素数
    private static final int DIAG_SIRIUS_STR_ELEMENT_MIN = (0); //最小要素文字数
    private static final int DIAG_SIRIUS_STR_ELEMENT_MAX = (4); //最大要素文字数

    //String ⇒ ASCII変換 ⇒ PR応答設定
    private static final byte DIAG_ASCII_SPACE_CODE = (0x20); //スペース(ASCII)

    //Control - Frequency Step Selection(2F500903)
    //tuneToNextChannel設定direction
    private static final int DIAG_TUNE_TO_NEXT_CHANNEL_DIRECTION = (0x01);

    //Read - X65 Package Indication Validate($22 2846)
    //Read - X65 Package Indication Query($22 2847)
    //Read - X65 Package Indication Select($222848)
    //Pellet要素数
    private static final int DIAG_PELLET_SIZE = (50);          // Pelletサイズ
    private static final int DIAG_PELLET_INDCODE_POS = (3);    // Pellet内のIndicationCode
    private static final int DIAG_PELLET_PACKAGEID_POS = (27); // Pellet内のPackageID
    private static final int DIAG_PELLET_INDCODE_FAIL = (3);   // PelletがErrorの場合に設定される"RESPONSE_CODE_DONT_SHIP_VEHICLE(IC_FAIL)の値

    //SXMCommandsRetry関連
    private final Handler mSXMComRetryTimerHandler = new Handler(); //SXMCommand Retry用ハンドラータイマー

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final DiagCmdExt2 M_THISINSTANCE = new DiagCmdExt2();

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public static DiagCmdExt2 getInstance() {
        return M_THISINSTANCE;
    }


    //ILL
    class MtxIll extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    //NOP
    class MtxNop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    //機能開始要求
    class MtxFuncStartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能開始処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT2;
            //・機能開始応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS, param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);
        }
    }

    //機能停止要求(アイドル, 運用中)
    class MtxFuncEndReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT2;
            //・機能停止応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
            //・状態：→System停止中
            setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);
        }
    }

    //機能停止要求(System停止中)
    class MtxFuncEndReqStop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止応答→Core機能
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT2;
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
        }
    }

    //機能再開要求
    class MtxFuncRestartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能再開処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT2;
            //・機能再開応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS,
                                                param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);
        }
    }

    //Diagコマンド動作指示
    class MtxDiagCmdOpeInst extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;                                //Diag受信コマンド情報
            ComDefine.EComDiagResult ret;                                 //処理結果

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
            cmdInfo.clear();
            ret = ComDefine.EComDiagResult.RESULT_CONTINUE;
            initTimer();

            //タイマー生成
            mAnsTimer = new Timer();
            mRestryTimer = new Timer();

            //・コマンド開始処理実施
            func_DiagCmdStart();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //処理振り分け
            switch (cmdInfo.mCmdType) {
                case CMD_222900:
                    //"[実行中コマンド種別=$222900]
                    //・ラジオ受信時間取得要求→RadioService
                    //  IRadioService.requestGetRadioHistoricalData
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    //
                    //"
                    func_222900();
                    break;
                case CMD_225009:
                    //"[実行中コマンド種別=$225009]
                    //・AudioSource取得要求→AudioModeManager
                    //  void AudioModeManager::requestLastAudio(AudioModeManager.Callback<java.lang.Integer> callback)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    //"
                    func_225009();
                    break;
                case CMD_2F500903:
                case CMD_2F501003:
                    //"[実行中コマンド種別=$2F500903]
                    //[実行中コマンド種別=$2F501003]
                    //・範囲チェック(Frequency step selection control option 範囲:0～205(0x00～0xcd))
                    //    ・[範囲内]
                    //        ・AudioSource取得要求→AudioModeManager
                    //          void AudioModeManager::requestLastAudio(
                    //                            AudioModeManager.Callback<java.lang.Integer> callback)
                    //            ・[送信失敗時]
                    //                ・リトライタイマー開始(1秒)
                    //            ・[送信成功時]
                    //                ・応答タイマー開始(10秒)
                    //    ・[範囲外]
                    //        ・NR(0x31)応答設定
                    //"
                    func_2F500903_2F501003();
                    break;
                case CMD_225008:
                    //[実行中コマンド種別=$225008]
                    //・PR応答設定(付加データ = 0x00固定設定)
                    func_225008();
                    break;
                case CMD_2218A5:
                    //[実行中コマンド種別=$2218A5]
                    //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //・DAB受信品質の取得要求→RadioService
                    //  ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityDab(
                    //      RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_2218a5();
                    break;
                case CMD_2218A7:
                    //[実行中コマンド種別=$2218A7]
                    //・VehicleConfig取得(PROXI_FM2_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_FM2_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //・FM受信品質の取得要求→RadioService
                    //  ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityFm(
                    //      RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_2218a7();
                    break;
                case CMD_2218A8:
                    //[実行中コマンド種別=$2218A8]
                    //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //・DAB受信品質の取得要求→RadioService
                    //  ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityDab(
                    //      RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_2218a8();
                    break;
                case CMD_222840:
                    //[実行中コマンド種別=$222840]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・オブジェクト取得(アンテナ状態)←→SiriusXMService
                    //  AntennaStatusInfo = ISiriusxmDiagnosticInterface.getAntennaStatusInfo()
                    //
                    //・PR応答設定
                    //  ・信号状態
                    //    ・データ取得←→SiriusXMService
                    //      int AntennaStatusInfo.getSignalStatus()
                    //
                    //    ・[取得値 = 0 Bars - No Signal(0x00)]
                    //    ・[取得値 = 1 Bar - Weak Signal(0x01)]
                    //    ・[取得値 = 2 Bars - Marginal Signal(0x02)]
                    //    ・[取得値 = 3 Bars - Good Signal(0x03)]
                    //       ・PR応答(Data[0])設定
                    //         ※取得値を変換なく設定
                    //    ・[その他]
                    //       ・NR(0x22)設定で終了
                    //
                    //  ・アンテナ状態
                    //    ・データ取得←→SiriusXMService
                    //      int AntennaStatusInfo.getAntennaStatus()
                    //
                    //    ・[取得値 = Antenna OK(0x00)]
                    //    ・[取得値 = Antenna Disconnected(0x01)]
                    //    ・[取得値 = Antenna Shorted(0x02)]
                    //       ・PR応答(Data[1])設定
                    //         ※取得値を変換なく設定
                    //    ・[その他]
                    //       ・NR(0x22)設定で終了
                    //
                    //  ・Satellite Signal
                    //    ・データ取得←→SiriusXMService
                    //      int AntennaStatusInfo.getSatelliteSignal()
                    //    ・PR応答(Data[2])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・Terrestrial Signal
                    //    ・データ取得←→SiriusXMService
                    //      int AntennaStatusInfo.getTerrestrialSignal()
                    //    ・PR応答(Data[3])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・Audio Decoder Bitrate
                    //    ・データ取得←→SiriusXMService
                    //      int AntennaStatusInfo.getAudioDecoderBitrate()
                    //    ・PR応答(Data[4])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //【特記事項】
                    //※下位Byteフィルタについて
                    //  その他の上位データは評価しない
                    //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
                    func_222840();
                    break;
                case CMD_222841:
                    //[実行中コマンド種別=$222841]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・オブジェクト取得(信号品質パラメータ)←→SiriusXMService
                    //  SignalQualityInfo = ISiriusxmDiagnosticInterface.getSignalQualityParams()
                    //
                    //・PR応答設定
                    //  ・Signal Strength
                    //    ・データ取得←→SiriusXMService
                    //      int SignalQualityInfo.getSignalStrength()
                    //
                    //    ・[取得値 = No Signal(0x00)]
                    //    ・[取得値 = Very Weak Signal(0x01)]
                    //    ・[取得値 = Weak Signal(0x02)]
                    //    ・[取得値 = Marginal Signal(0x03)]
                    //    ・[取得値 = Good Signal(0x04)]
                    //       ・PR応答(Data[0])設定
                    //         ※取得値を変換なく設定
                    //    ・[その他]
                    //       ・NR(0x22)設定で終了
                    //
                    //  ・Tuner Status
                    //    ・データ取得←→SiriusXMService
                    //      int SignalQualityInfo.getTunerStatus()
                    //    ・PR応答(Data[1])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・ENSA Lock Status
                    //    ・データ取得←→SiriusXMService
                    //      int SignalQualityInfo.getEnsaLockStatus()
                    //    ・PR応答(Data[2])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・ENSB Lock Status
                    //    ・データ取得←→SiriusXMService
                    //      int SignalQualityInfo.getEnsbLockStatus()
                    //    ・PR応答(Data[3])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・BER S1
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getBerS1()
                    //    ・PR応答(Data[4][5])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・BER S2
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getBerS2()
                    //    ・PR応答(Data[6][7])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・BER T
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getBerT()
                    //    ・PR応答(Data[8][9])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・C/N S1A
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getCn1a()
                    //    ・PR応答(Data[10])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・C/N S1B
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getCn1b()
                    //    ・PR応答(Data[11])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・C/N S2A
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getCn2a()
                    //    ・PR応答(Data[12])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・C/N S2B
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getCn2b()
                    //    ・PR応答(Data[13])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・RSErrs Words
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getRsw()
                    //    ・PR応答(Data[14][15])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・RSErrs Sat Symbol
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getRss()
                    //    ・PR応答(Data[16][17])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・RSErrs Terr Symbol
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getRst()
                    //    ・PR応答(Data[18][19])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・Tuner Carrier Freq Offset
                    //    ・データ取得←→SiriusXMService
                    //      int SignalQualityInfo.getTf()
                    //    ・PR応答(Data[20][21])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・RSSI
                    //    ・データ取得←→SiriusXMService
                    //      int SignalQualityInfo.getRssi()
                    //    ・PR応答(Data[22][23])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //【特記事項】
                    //※下位Byteフィルタについて
                    //  その他の上位データは評価しない
                    //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
                    //※下位2Byteフィルタ設定のエンディアンについて
                    // (例)Byte位置：0-1, 取得値:0x12345678の場合
                    //      Data[0]:0x56, Data[1]:0x78
                    func_222841();
                    break;
                case CMD_222842:
                    //[実行中コマンド種別=$222842]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・オブジェクト取得(Overlay信号品質パラメータ)←→SiriusXMService
                    //  SignalQualityInfo = ISiriusxmDiagnosticInterface.getOverlaySignalQualityParams()
                    //
                    //・PR応答設定
                    //  ・Receiver State
                    //    ・データ取得←→SiriusXMService
                    //      int SignalQualityInfo.getReceiverState()
                    //    ・PR応答(Data[0])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・OBER S1A
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getOberS1A()
                    //    ・PR応答(Data[1][2])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・OBER S2A
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getOberS2A()
                    //    ・PR応答(Data[3][4])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・OBER TA
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getOberTA()
                    //    ・PR応答(Data[5][6])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・OBER S1B
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getOberS1B()
                    //    ・PR応答(Data[7][8])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・OBER S2B
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getOberS2B()
                    //    ・PR応答(Data[9][10])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・OBER TB
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getOberTB()
                    //    ・PR応答(Data[11][12])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・TWER Pipe 0A
                    //    ・データ取得←→SiriusXMService
                    //     double SignalQualityInfo.getTurboWordErrorRate0A()
                    //    ・PR応答(Data[13][14])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・TWER Pipe 1A
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getTurboWordErrorRate1A()
                    //    ・PR応答(Data[15][16])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・TWER Pipe 2A
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getTurboWordErrorRate2A()
                    //    ・PR応答(Data[17][18])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・TWER Pipe 0B
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getTurboWordErrorRate0B()
                    //    ・PR応答(Data[19][20])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・TWER Pipe 1B
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getTurboWordErrorRate1B()
                    //    ・PR応答(Data[21][22])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //  ・TWER Pipe 2B
                    //    ・データ取得←→SiriusXMService
                    //      double SignalQualityInfo.getTurboWordErrorRate2B()
                    //    ・PR応答(Data[23][24])設定
                    //       ※取得値の下位2Byteをフィルタし設定
                    //
                    //【特記事項】
                    //※下位Byteフィルタについて
                    //  その他の上位データは評価しない
                    //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
                    //※下位2Byteフィルタ設定のエンディアンについて
                    // (例)Byte位置：0-1, 取得値:0x12345678の場合
                    //      Data[0]:0x56, Data[1]:0x78
                    func_222842();
                    break;
                case CMD_222843:
                    //[実行中コマンド種別=$222843]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・オブジェクト取得(モジュールバージョン情報)←→SiriusXMService
                    //  ModuleVersionInfo = ISiriusxmDiagnosticInterface.getModuleVersionInfo()
                    //
                    //・複数要素文字列取得
                    //  ・TypeID取得←→SiriusXMService
                    //    String ModuleVersionInfo.getModTypeId()
                    //  ・HwRev取得←→SiriusXMService
                    //    String ModuleVersionInfo.getModHwRev()
                    //  ・SwRev取得←→SiriusXMService
                    //    String ModuleVersionInfo.getModSwRev()
                    //  ・SxiRev取得←→SiriusXMService
                    //    String ModuleVersionInfo.getSxiRev()
                    //  ・BbRev取得←→SiriusXMService
                    //    String ModuleVersionInfo.getBbRev()
                    //  ・HdecRev取得←→SiriusXMService
                    //    String ModuleVersionInfo.getHdecRev()
                    //  ・RfRev取得←→SiriusXMService
                    //    String ModuleVersionInfo.getRfRev()
                    //
                    //・複数要素文字列分割
                    //  ※取得した全複数要素文字列について実施する。
                    //  ・TypeID
                    //  ・HwRev
                    //  ・SwRev
                    //  ・SxiRev
                    //  ・BbRev
                    //  ・HdecRev
                    //  ・RfRev
                    //      ・フォーマットチェック
                    //        ・[全体文字数 < 5 or 14 < 全体文字数] ※5について: "."2文字 + 各要素最低1文字(計3文字)
                    //        ・["0"(0x30)～"9"(0x39)), "."(0x2E) 以外を含む場合]
                    //        ・["."(0x2E)の数 != 2]
                    //            ・NR(0x22)設定で終了
                    //
                    //      ・要素設定
                    //        ・3要素に文字列分割
                    //        ・要素サイズチェック
                    //          ※全要素実施する。
                    //          ・[要素文字数 <= 0 or 4 < 要素文字数]
                    //            ・NR(0x22)設定で終了
                    //        ・数値(Hex)変換
                    //          文字列を数値(Hex)変換
                    //          ※全要素実施する。
                    //
                    //・PR応答設定
                    //  ・Module Type ID A
                    //  ・Module Type ID B
                    //  ・Module Type ID C
                    //      TypeIDの各要素を設定する。
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[0] = TypeID -> 要素1
                    //        Data[1] = TypeID -> 要素2
                    //        Data[2] = TypeID -> 要素3
                    //
                    //  ・Module HW Rev A
                    //  ・Module HW Rev B
                    //  ・Module HW Rev C
                    //      HwRevの各要素を設定する。
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[3] = HwRev -> 要素1
                    //        Data[4] = HwRev -> 要素2
                    //        Data[5] = HwRev -> 要素3
                    //
                    //  ・Mod SW Rev Major
                    //  ・Mod SW Rev Minor
                    //  ・Mod SW Rev Inc
                    //      SwRevの各要素を設定する。
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[6] = SwRev -> 要素1
                    //        Data[7] = SwRev -> 要素2
                    //        Data[8] = SwRev -> 要素3
                    //
                    //  ・SXI Rev Major
                    //  ・SXI Rev Minor
                    //  ・SXI Rev Inc
                    //      SxiRevの各要素を設定する。
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[9] = SxiRev -> 要素1
                    //        Data[10] = SxiRev -> 要素2
                    //        Data[11] = SxiRev -> 要素3
                    //
                    //  ・BB Rev Major
                    //  ・BB Rev Minor
                    //  ・BB Rev Inc
                    //      BbRevの各要素を設定する。
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[12] = BbRev -> 要素1
                    //        Data[13] = BbRev -> 要素2
                    //        Data[14] = BbRev -> 要素3
                    //
                    //  ・HDEC Rev Major
                    //  ・HDEC Rev Minor
                    //  ・HDEC Rev Inc
                    //      HdecRevの各要素を設定する。
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[15] = HdecRev -> 要素1
                    //        Data[16] = HdecRev -> 要素2
                    //        Data[17] = HdecRev -> 要素3
                    //
                    //  ・RF Rev Major
                    //  ・RF Rev Minor
                    //  ・RF Rev Inc
                    //      RfRevの各要素を設定する。
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[18] = RfRev -> 要素1
                    //        Data[19] = RfRev -> 要素2
                    //        Data[20] = RfRev -> 要素3
                    //
                    //  ・Capability
                    //      ・PR応答設定
                    //        Data[21]～[24]:All 0x00埋め
                    //
                    //【特記事項】
                    //※複数要素文字列の取得値とPR応答設定内容の例
                    //  (例）Module Type ID
                    //      取得値TypeID = "0.10.255"の場合
                    //      ・Data[0]："0"を抽出し、0x00を設定
                    //      ・Data[1]："10"を抽出し、0x0Aを設定
                    //      ・Data[2]："255"を抽出し、0xFFを設定
                    func_222843();
                    break;
                case CMD_222844:
                    //[実行中コマンド種別=$222844]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・オブジェクト取得(配信情報)←→SiriusXMService
                    //  SubscriptionInfo = ISiriusxmDiagnosticInterface.getSubscriptionInfo()
                    //
                    //・複数要素文字列取得
                    //  ・SuspendDate取得←→SiriusXMService
                    //    String SubscriptionInfo.getSuspendDate()
                    //
                    //・複数要素文字列分割
                    //  ・SuspendDate
                    //      ・フォーマットチェック
                    //        ・[全体文字数 < 5 or 14 < 全体文字数] ※5について: "."2文字 + 各要素最低1文字(計3文字)
                    //        ・["0"(0x30)～"9"(0x39)), "."(0x2E) 以外を含む場合]
                    //        ・["."(0x2E)の数 != 2]
                    //            ・NR(0x22)設定で終了
                    //
                    //      ・要素設定
                    //        ・3要素に文字列分割
                    //        ・要素サイズチェック
                    //          ※全要素実施する。
                    //          ・[要素文字数 <= 0 or 4 < 要素文字数]
                    //            ・NR(0x22)設定で終了
                    //        ・数値(Hex)変換
                    //          文字列を数値(Hex)変換
                    //          ※全要素実施する。
                    //
                    //・PR応答設定
                    //  ・Satellite Subscription ID
                    //    ・データ取得←→SiriusXMService
                    //      String SubscriptionInfo.getSatelliteSubscriptionId()
                    //
                    //    ・取得値データ変換(String→ASCII配列)
                    //      ・[変換不可]
                    //        ・NR(0x22)設定で終了
                    //    ・変換後データサイズチェック
                    //      ・[PR応答サイズ(8byte) < 変換後データ(ASCII配列)サイズ]
                    //        ・NR(0x22)設定で終了
                    //      ・[PR応答サイズ(8byte) > 変換後データ(ASCII配列)サイズ]
                    //        ・不足分を0x20で埋める。
                    //    ・PR応答設定
                    //        Data[0]～[7]:変換後データ(ASCII配列)
                    //
                    //  ・Subscription Status
                    //    ・データ取得←→SiriusXMService
                    //      String SubscriptionInfo.getSubscriptionStatus()
                    //
                    //    ・PR応答設定
                    //      ※固定文字列で比較し各設定を行う。
                    //
                    //      ・[取得値 = "NotSubscribed"]
                    //         ・PR応答(Data[8]):0x00設定
                    //      ・[取得値 = "Subscribed"]
                    //         ・PR応答(Data[8]):0x01設定
                    //      ・[取得値 = "SuspendAlert"]
                    //         ・PR応答(Data[8]):0x02設定
                    //      ・[取得値 = "Suspended"]
                    //         ・PR応答(Data[8]):0x03設定
                    //      ・[その他]
                    //         ・NR(0x22)設定で終了
                    //
                    //  ・Reason Code
                    //    ・データ取得←→SiriusXMService
                    //      int SubscriptionInfo.getReasonCode()
                    //    ・PR応答(Data[9])設定
                    //       ※取得値の下位1Byteをフィルタし設定
                    //
                    //  ・Suspend Day
                    //  ・Suspend Month
                    //  ・Suspend Year
                    //      SuspendDateの各要素を設定する。
                    //      ・Suspend Year変換
                    //        ・要素3から10を引く
                    //          SuspendDate -> 要素3 = SuspendDate -> 要素3 - 10
                    //
                    //      ・格納可否チェック
                    //        ※全要素実施する。
                    //        ・[要素の値 < 0 or 255 < 要素の値]
                    //            ・NR(0x22)設定で終了
                    //      ・PR応答設定
                    //        Data[10] = SuspendDate -> 要素1
                    //        Data[11] = SuspendDate -> 要素2
                    //        Data[12] = SuspendDate -> 要素3
                    //
                    //  ・Reason Text
                    //    ・データ取得←→SiriusXMService
                    //      String SubscriptionInfo.getReasonText()
                    //
                    //    ・取得値データ変換(String→ASCII配列)
                    //      ・[変換不可]
                    //        ・NR(0x22)設定で終了
                    //    ・変換後データサイズチェック
                    //      ・[PR応答サイズ(64byte) < 変換後データ(ASCII配列)サイズ]
                    //        ・NR(0x22)設定で終了
                    //      ・[PR応答サイズ(64byte) > 変換後データ(ASCII配列)サイズ]
                    //        ・不足分を0x20で埋める。
                    //    ・PR応答設定
                    //        Data[13]～[76]:変換後データ(ASCII配列)
                    //
                    //  ・Phone Number
                    //    ・データ取得←→SiriusXMService
                    //      String SubscriptionInfo.getPhoneNum()
                    //
                    //    ・取得値データ変換(String→ASCII配列)
                    //      ・[変換不可]
                    //        ・NR(0x22)設定で終了
                    //    ・変換後データサイズチェック
                    //      ・[PR応答サイズ(10byte) < 変換後データ(ASCII配列)サイズ]
                    //        ・NR(0x22)設定で終了
                    //      ・[PR応答サイズ(10byte) > 変換後データ(ASCII配列)サイズ]
                    //        ・不足分を0x20で埋める。
                    //    ・PR応答設定
                    //        Data[77]～[86]:変換後データ(ASCII配列)
                    //
                    //【特記事項】
                    //※複数要素文字列の取得値とPR応答設定内容の例
                    //  (例）SuspendDate ※Suspend Year特殊
                    //      取得値SuspendDate = "0.10.29"の場合
                    //      ・Suspend Day(Data[10])  ："0"を抽出し、0x00を設定
                    //      ・Suspend Month(Data[11])："10"を抽出し、0x0Aを設定
                    //      ・Suspend Year(Data[12]) ："29"を抽出し、10を引いた値の0x13(10進19)を設定
                    //
                    //※下位Byteフィルタについて
                    //  その他の上位データは評価しない
                    //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
                    func_222844();
                    break;
                case CMD_2F500F03:
                    //[実行中コマンド種別=$2F500F03]
                    //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
                    //  ・[戻り値=ERR_FAILED]
                    //    ・NR(0x22)設定で終了
                    //  ・[value = 0(Absent)]
                    //    ・NR(0x22)設定で終了
                    //・AudioSource取得要求→AudioModeManager
                    //  void AudioModeManager.getInstance().requestLastAudio(
                    //          AudioModeManager.Callback<java.lang.Integer> callback)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_2f500f03();
                    break;
                case CMD_2F500F00:
                    //[実行中コマンド種別=$2F500F00]
                    //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
                    //  ・[戻り値=ERR_FAILED]
                    //    ・NR(0x22)設定で終了
                    //  ・[value = 0(Absent)]
                    //    ・NR(0x22)設定で終了
                    //・AudioSource取得要求→AudioModeManager
                    //  void AudioModeManager.getInstance().requestLastAudio(
                    //          AudioModeManager.Callback<java.lang.Integer> callback)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_2f500f00();
                    break;
                case CMD_2F501203:
                    //[実行中コマンド種別=$2F501203]
                    //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
                    //  ・[戻り値=ERR_FAILED]
                    //    ・NR(0x22)設定で終了
                    //  ・[value = 0(Absent)]
                    //    ・NR(0x22)設定で終了
                    //・AudioSource取得要求→AudioModeManager
                    //  void AudioModeManager.getInstance().requestLastAudio(
                    //          AudioModeManager.Callback<java.lang.Integer> callback)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_2f501203();
                    break;
                case CMD_2F501200:
                    //[実行中コマンド種別=$2F501200]
                    //  ・PR応答設定
                    func_2f501200();
                    break;
                case CMD_2F501103:
                    //[実行中コマンド種別=$2F501103]
                    //・範囲チェック(Frequency step selection control option 範囲:0～205(0x00～0xCD))
                    //    ・[範囲内]
                    //        ・VehicleConfig取得(PROXI_FM2_PRESENCE)←→VehicleConfigManager
                    //          VehicleConfigManager.getInstance().getByte(key="PROXI_FM2_PRESENCE", Byte& value)
                    //          ・[戻り値=ERR_FAILED]
                    //            ・NR(0x22)設定で終了
                    //          ・[value = 0(Absent)]
                    //            ・NR(0x22)設定で終了
                    //
                    //        ・AudioSource取得要求→AudioModeManager
                    //          void AudioModeManager.getInstance().requestLastAudio(
                    //                  AudioModeManager.Callback<java.lang.Integer> callback)
                    //            ・[送信失敗時]
                    //                ・リトライタイマー開始(1秒)
                    //            ・[送信成功時]
                    //                ・応答タイマー開始(10秒)
                    //    ・[範囲外]
                    //        ・NR(0x31)応答設定
                    func_2f501103();
                    break;
                case CMD_222846:
                    //[実行中コマンド種別=$222846]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・Pellet取得要求→SiriusXMService
                    //  IsiriusxmDiagnosticInterface::getPackageIndicationValidate()
                    //  ※送信失敗検知不可のI/F(リトライ不要)
                    //
                    //  ・応答タイマー開始(10秒)
                    func_222846();
                    break;
                case CMD_222847:
                    //[実行中コマンド種別=$222847]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・Pellet取得要求→SiriusXMService
                    //  IsiriusxmDiagnosticInterface::getPackageIndicationValidate()
                    //  ※送信失敗検知不可のI/F(リトライ不要)
                    //
                    //  ・応答タイマー開始(10秒)
                    func_222847();
                    break;
                case CMD_2E2847:
                    //[実行中コマンド種別=$2E2847]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    func_2E2847(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222848:
                    //[実行中コマンド種別=$222848]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・Pellet取得要求→SiriusXMService
                    //  IsiriusxmDiagnosticInterface::getPackageIndicationValidate()
                    //  ※送信失敗検知不可のI/F(リトライ不要)
                    //
                    //  ・応答タイマー開始(10秒)
                    func_222848();
                    break;
                case CMD_31010309:
                    //[実行中コマンド種別=$31010309]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・SelectRoutine開始要求←→SiriusXMService
                    //  void IsiriusxmDiagnosticInterface::selectRoutine(int packageIndex = 要求付加データ)
                    //
                    //・共有情報->packageIndexに要求付加データを設定
                    //
                    //・応答Diagコマンド設定
                    //    PR応答設定
                    func_31010309();
                    break;
                case CMD_31030309:
                    //[実行中コマンド種別=$31030309]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・packageIndexチェック
                    //  ・[共有情報->packageIndex == -1(未設定)]
                    //     ・NR(0x22)設定で終了
                    //
                    //・SelectRoutine結果取得要求→SiriusXMService
                    //  void IsiriusxmDiagnosticInterface::getSelectRoutineWithResult
                    //     (int packageIndex = 共有情報->packageIndex)
                    //  ※送信失敗検知不可のI/F(リトライ不要)
                    //
                    //  ・応答タイマー開始(10秒)
                    func_31030309();
                    break;
                case CMD_31010307:
                    //[実行中コマンド種別=$31010307]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・packageIndexチェック
                    //  ・[要求付加データ != 共有情報->packageIndex]
                    //     ・NR(0x31)設定で終了
                    //
                    //・Validate Routine開始要求←→SiriusXMService
                    //  void IsiriusxmDiagnosticInterface::validatePackage()
                    //
                    //・応答Diagコマンド設定
                    //    PR応答設定
                    func_31010307();
                    break;
                case CMD_31030307:
                    //[実行中コマンド種別=$31030307]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・ValidatePackage結果取得要求→SiriusXMService
                    //  void IsiriusxmDiagnosticInterface::getValidatePackageWithResult()
                    //  ※送信失敗検知不可のI/F(リトライ不要)
                    //
                    //  ・応答タイマー開始(10秒)
                    func_31030307();
                    break;
                case CMD_2F500C03:
                    //[実行中コマンド種別=$2F500C03]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・AudioSource取得要求→AudioModeManager
                    //  void AudioModeManager.getInstance().requestLastAudio
                    //     (AudioModeManager.Callback<java.lang.Integer> callback)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_2f500c03();
                    break;
                case CMD_22500C:
                    //[実行中コマンド種別=$22500C]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・Station取得要求←→SiriusXMService
                    //  long IsiriusxmDiagnosticInterface::getSdarChannelNumber()
                    //
                    //・応答Diagコマンド設定
                    //  取得値SdarChannelNumberを評価なく、下位1ByteフィルタしてPR応答に設定
                    func_22500c();
                    break;
                //上記以外
                default:
                    break;
            }
            //"・コマンド終了処理実施
            func_DiagCmdFinish(ret);
        }
    }

    //(外)AudioSource取得応答
    class MtxOnResponse extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mRunningDiagCmdType) {
                case CMD_225009:
                    //[実行中コマンド種別=$225009]
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    func_225009_AudioSource();
                    break;
                case CMD_2F500903:
                    //[実行中コマンド種別=$2F500903]
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    func_2F500903_AudioSource();
                    break;
                case CMD_2F501003:
                    //[実行中コマンド種別=$2F501003]
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    func_2F501003_AudioSource();
                    break;
                case CMD_2F500C03:
                    //タイマー停止
                    initTimer();

                    //[実行中コマンド種別=$2F500C03]
                    //    ・[AudioSourceId != SDARS]
                    //        ・NR(0x22)設定で終了
                    //
                    //    ・Station切替要求←→SiriusXMService
                    //        int IsiriusxmDiagnosticInterface::tuneToChannel(long channelNumber = 要求付加データ)
                    //        ※要求付加データを未評価 & 変換なくそのままパラメータに設定
                    //
                    //    ・[戻り値 != SiriusxmConstants.ApiResult.RESULT_SUCCESS(1)]
                    //      ・NR(0x22)設定で終了
                    //
                    //    ・応答Diagコマンド設定
                    //      要求付加データのchannelNumberを加工なくPR応答に設定
                    func_2f500c03_AudioSource();
                    break;
                case CMD_2F500F03:
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    //[実行中コマンド種別=$2F500F03]
                    //    付加データAudioSourceIdにより以下の処理を行う
                    //    ・[DAB]
                    //        ・[要求付加パラメータ == [0x00] Not Set]
                    //          ・Seekのストップ
                    //            IRadioServiceInterface.requestStopSeek()
                    //            ・[送信失敗時]
                    //                ・リトライタイマー開始(1秒)
                    //            ・[送信成功時]
                    //                ・応答タイマー開始(10秒)
                    //        ・[要求付加パラメータ == [0x01] Set]
                    //          ・Seek要求
                    //            IRadioServiceInterface.requestSeek
                    //                  (band=BAND_DAB, tunerType=TUNER_TYPE_MAIN, direction=DIRECTION_UP)
                    //            ・[送信失敗時]
                    //                ・リトライタイマー開始(1秒)
                    //            ・[送信成功時]
                    //                ・応答タイマー開始(10秒)
                    //        ・[要求付加パラメータ == 上記以外]
                    //          ・NR(0x31)設定で終了
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    func_2f500f03_AudioSource();

                    break;
                case CMD_2F500F00:
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    //[実行中コマンド種別=$2F500F00]
                    //    付加データAudioSourceIdにより以下の処理を行う
                    //    ・[DAB]
                    //        ・Seekのキャンセル
                    //          IRadioServiceInterface.requestCancelSeek()
                    //          ・[送信失敗時]
                    //              ・リトライタイマー開始(1秒)
                    //          ・[送信成功時]
                    //              ・応答タイマー開始(10秒)
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    func_2f500f00_AudioSource();
                    break;
                case CMD_2F501203:
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    //[実行中コマンド種別=$2F501203]
                    //    付加データAudioSourceIdにより以下の処理を行う
                    //    ・[DAB]
                    //        ・周波数取得←→RadioService
                    //          IRadioServiceInterface.getConvertedChannelLabelToFrequency(ChannelLabel
                    //                                                  = コマンド付加データ(Band lll(ChannelLabel)))
                    //          ※APIの引数に設定するラベル文字列は先頭が"0"の文字列に関しては
                    //                                                  "0"を削除して二桁の文字列を設定する
                    //        ・周波数選局要求→RadioService
                    //          IRadioServiceInterface.requestTuneFrequency(
                    //                      band=BAND_DAB, tunerType=TUNER_TYPE_MAIN, frequency=変換した値)
                    //          ・[送信失敗時]
                    //              ・リトライタイマー開始(1秒)
                    //          ・[送信成功時]
                    //              ・応答タイマー開始(10秒)
                    func_2f501203_AudioSource();
                    break;
                case CMD_2F501103:
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    //[実行中コマンド種別=$2F501103]
                    //    付加データAudioSourceIdにより以下の処理を行う
                    //    ・[FM]
                    //        ・ステップto周波数変換(CurrentBand)←→RadioService
                    //            ComResidentDataInfo.getRadioServiceInterface().getConvertedStepToFrequency(
                    //                band = BAND_FM,
                    //                Step = 要求Diagコマンドデータ(Frequency step selection control option)
                    //            )
                    //            ※同期型で戻り値でfrequencyが返ってくる
                    //
                    //        ・周波数設定要求→RadioService
                    //            ComResidentDataInfo.getRadioServiceInterface().requestTuneFrequency(
                    //                band  = BAND_FM,
                    //                tunerType = TUNER_TYPE_SUB,
                    //                frequency = 上記ステップto周波数変換で取得した値)
                    //            )
                    //            ・[送信失敗時]
                    //                ・リトライタイマー開始(1秒)
                    //            ・[送信成功時]
                    //                ・応答タイマー開始(10秒)
                    //
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    func_2f501103_AudioSource();
                    break;
                default:
                    break;
            }
        }
    }

    //(外)FM受信品質取得応答
    class MtxOnSignalQualityFm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

            switch (mRunningDiagCmdType) {
                case CMD_2218A7:
                    //タイマー停止
                    initTimer();

                    //[実行中コマンド種別=$2218A7]
                    //・応答Diagコマンド設定
                    //    ・Diagコマンド応答付加データ初期化(デフォルト：All 0x00埋め)
                    if (mComDataInfo.getSignalQualityFm().size() > 0) {
                        //    ・[受信したFM受信品質通知の件数 > 0]

                        int targetIndex = DIAG_TARGET_INDEX_DEFAULT; //targetIndex定義
                        int i; //ループカウンタ
                        for (i = 0; i < mComDataInfo.getSignalQualityFm().size(); i++) {
                            //      ・該当リスト抽出(TUNER_TYPE_SUB)
                            //        全リストの中からTUNER_TYPE_SUBのリストを抽出する。
                            //        最初に見つかったものを対象リストとする。
                            //        TunerTypeはgetTypetuner()で取得。
                            if (mComDataInfo.getSignalQualityFm().get(i).getTypeTuner()
                                    == RadioConstants.TunerType.TUNER_TYPE_SUB) {
                                targetIndex = i;
                                break;
                            }
                        }

                        if (targetIndex == DIAG_TARGET_INDEX_DEFAULT) {
                            //        ・[該当TunerTypeのリスト無し]
                            //          ・NR(0x22)設定で終了
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            ComUtil.outputDebug("Error TunerType:TUNER_TYPE_SUB not found");
                        } else {

                            //      ・応答データ設定
                            //        ・周波数取得(単位kHZ)
                            //          DiagFmSignalQuality.getFrequency()
                            int frequency = mComDataInfo.getSignalQualityFm().get(targetIndex).getFrequency();
                            ComUtil.outputDebug("SignalQualityFm Frequency:" + frequency);
                            //0以下チェック
                            if (frequency < 0) {
                                //0以下の場合
                                //NR(0x22)設定で終了
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            } else {
                                //        ・データ変換
                                //          取得した周波数(kHZ)と応答データ(0.1MHZ)で単位が異なるため変換を行う。
                                //
                                //          ・応答データ = 取得した周波数 / 100
                                //            ※小数点以下は四捨五入
                                double tempCalc;
                                tempCalc = (double) frequency / 100;
                                String tempStr;
                                tempStr = String.format(Locale.US, "%.0f", tempCalc);

                                //          ・応答データの最大値丸め
                                //            最大値(0x9999)より大の場合は最大値(0x9999)とする
                                int val;
                                if (Integer.parseInt(tempStr) > 0x9999) {
                                    //最大値(0x9999)より大の場合
                                    val = 0x9999; //最大値(0x9999)を設定
                                } else {
                                    //最大値(0x9999)より大ではない場合
                                    val = Integer.parseInt(tempStr); //そのまま設定
                                }

                                byte tempByte;
                                tempByte = (byte) (val >> 8);
                                resInfo.add(tempByte);
                                tempByte = (byte) val;
                                resInfo.add(tempByte);

                                //PR応答設定
                                mComInfo.setSendCmdPr(resInfo);

                            }
                        }
                    } else {
                        //    ・[受信したFM受信品質通知の件数 <= 0]
                        //      ・NR(0x22)設定で終了
                        ComUtil.outputDebug("Error SignalQualityFm size:"
                                + mComDataInfo.getSignalQualityFm().size());
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    }

                    //コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);

                    break;
                default:
                    break;
            }
        }
    }

    /*
    //(外)AM受信品質取得応答
    class MtxOnSignalQualityAm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)DAB受信品質取得応答
    class MtxOnSignalQualityDab extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

            switch (mRunningDiagCmdType) {
                case CMD_2218A5:
                    //タイマー停止
                    initTimer();

                    PROCESSBLOCK:
                    {
                        //[実行中コマンド種別=$2218A5]
                        //・応答Diagコマンド設定
                        //    ・Diagコマンド応答付加データ初期化(デフォルト：All 0x00埋め)
                        int targetIndex = DIAG_TARGET_INDEX_DEFAULT; //targetIndex定義

                        if (mComDataInfo.getSignalQualityDab().size() > 0) {
                            //    ・[受信したDAB受信品質通知の件数 > 0]

                            int i; //ループカウンタ
                            for (i = 0; i < mComDataInfo.getSignalQualityDab().size(); i++) {
                                //      ・該当リスト抽出(TUNER_TYPE_MAIN)
                                //        全リストの中からTUNER_TYPE_MAINのリストを抽出する。
                                //        最初に見つかったものを対象リストとする。
                                //        TunerTypeはgetTypetuner()で取得。
                                if (mComDataInfo.getSignalQualityDab().get(i).getTypeTuner()
                                        == RadioConstants.TunerType.TUNER_TYPE_MAIN) {
                                    targetIndex = i;
                                    break;
                                }

                            }

                            if (targetIndex == DIAG_TARGET_INDEX_DEFAULT) {
                                //        ・[該当TunerTypeのリスト無し]
                                //          ・NR(0x22)設定で終了
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                                ComUtil.outputDebug("Error TunerType:TUNER_TYPE_MAIN not found");
                                break PROCESSBLOCK;

                            }

                            int level;
                            level = mComDataInfo.getSignalQualityDab().get(targetIndex).getLevel();
                            ComUtil.outputDebug("SignalQualityDab getLevel:" + level);
                            if ((DIAG_SIG_STR_OF_DAB_MIN <= level) && (level <= DIAG_SIG_STR_OF_DAB_MAX)) {
                                //      ・[Signal stregth of DAB取得値(getLevel):範囲内(0 - 120)]
                                //        ・応答データ設定
                                resInfo.add((byte) level);
                            } else {
                                //      ・[Signal stregth of DAB取得値(getLevel):範囲外(0 - 120以外)]
                                //        ・NR(0x22)設定で終了
                                ComUtil.outputDebug("ERROR SignalQualityDab Level:" + level);
                                //NR(0x22)送信
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                                break PROCESSBLOCK;
                            }
                        } else {
                            //    ・[受信したDAB受信品質通知の件数 <= 0]
                            //      ・NR(0x22)設定で終了
                            ComUtil.outputDebug("ERROR SignalQualityDab size:"
                                    + mComDataInfo.getSignalQualityDab().size());
                            //NR(0x22)送信
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            break PROCESSBLOCK;
                        }

                        //    ・BER of DAB Signal取得
                        //      ・BER of DAB Signal整数部取得←→RadioService
                        //        DiagDabSignalQuality.getBerSignificant()
                        int intSec;
                        intSec = mComDataInfo.getSignalQualityDab().get(targetIndex).getBerSignificant();
                        ComUtil.outputDebug("SignalQualityDab BerSignificant:" + intSec);
                        if ((intSec < DIAG_SIG_INT_SEC_MIN) || (DIAG_SIG_INT_SEC_MAX < intSec)) {
                            //        ・[整数部:範囲外[0～255]以外]
                            //          ・NR(0x22)設定で終了
                            ComUtil.outputDebug("Error SignalQualityDab BerSignificant:" + intSec);
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            break PROCESSBLOCK;
                        }

                        //      ・BER of DAB Signal指数部取得←→RadioService
                        //        DiagDabSignalQuality.getBerExponent()
                        int indexSec;
                        indexSec = mComDataInfo.getSignalQualityDab().get(targetIndex).getBerExponent();
                        ComUtil.outputDebug("SignalQualityDab BerExponent:" + indexSec);
                        if ((indexSec < DIAG_SIG_INDEX_SEC_MIN) || (DIAG_SIG_INDEX_SEC_MAX < indexSec)) {
                            //        ・[指数部:範囲外[-6～0]以外]
                            //          ・NR(0x22)設定で終了
                            ComUtil.outputDebug("Error SignalQualityDab BerExponent:" + indexSec);
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            break PROCESSBLOCK;
                        }

                        //      ・応答データ設定
                        //          応答データ文字列フォーマット:N.n*10^X
                        //          1. 整数部：整数部取得値 / A = N.n(小数点第2位を四捨五入)
                        //            A:整数部取得値が3桁の場合、100
                        //              整数部取得値が2桁の場合、10
                        //              整数部取得値が1桁の場合、1

                        String tempStr; //文字列仮領域
                        tempStr = Integer.toString(intSec); //BER of DAB Signal整数部を10進文字列に変換
                        int digitNum; //桁数
                        digitNum = tempStr.length(); //桁数(文字数)を取得
                        //桁数チェック
                        if ((digitNum < DIAG_SIG_INDEX_DIGIT_MIN) || (DIAG_SIG_INDEX_DIGIT_MAX < digitNum)) {
                            //桁数異常
                            //NR(0x22)設定で終了
                            ComUtil.outputDebug("Error SignalQualityDab BerSignificant digit:" + digitNum);
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            break PROCESSBLOCK;
                        }
                        int[] intRadixDef = {1, 10, 100}; //整数部計算値定義
                        String strInt; //整数部文字列
                        double intSum;
                        intSum = (double)intSec / intRadixDef[digitNum - 1]; //整数部取得値 / A
                        strInt = String.format(Locale.US,"%.1f", intSum); //N.n(小数点第2位を四捨五入)

                        //          2. 指数部：指数部取得値 + B   = X(+or-と整数2桁(0パディング))
                        //            B:整数部取得値が3桁の場合、2
                        //              整数部取得値が2桁の場合、1
                        //              整数部取得値が1桁の場合、0
                        //
                        //         ※整数部取得値0の場合は1桁とする
                        int[] indexRadixDef = {0, 1, 2};
                        String strIndex;
                        DecimalFormat decFormat = new DecimalFormat();
                        decFormat.applyPattern("+00;-00");
                        int indexSum;
                        indexSum = indexSec + indexRadixDef[digitNum - 1];
                        strIndex = decFormat.format(indexSum);

                        //         ※応答データに設定する際は、「＾」を除いてASCII変換して設定する
                        //
                        //         例)
                        //           <Tunerからの取得値>
                        //           整数部: 255
                        //           指数部: 0
                        //
                        //           1. 255 / 100 = 2.6(小数点第2位を四捨五入)
                        //           2. 0 + 2 = +2
                        //
                        //           応答データ文字列:2.6*10^+02
                        //           応答データ(ASCII):32 2E 36 2A 31 30 2B 30 32
                        String strBerOfDab; //BER of DAB Signal文字列
                        strBerOfDab = strInt + "*10" + strIndex; //BER of DAB Signal文字列設定(「＾」は抜いておく)
                        ComUtil.outputDebug("BER of DAB Signal:" + strBerOfDab);

                        //ASCII変換→配列設定
                        byte[] tempAscii;
                        tempAscii = strBerOfDab.getBytes(StandardCharsets.US_ASCII);
                        ComUtil.outputDebug("BER of DAB Signal ASCII:");
                        ComUtil.outputDebugHexDump(tempAscii, tempAscii.length);

                        //生成後文字列文字数チェック
                        if (tempAscii.length != DIAG_BER_OF_DAB_SIG_SIZE) {
                            //文字数異常
                            //NR(0x22)設定で終了
                            ComUtil.outputDebug("Error BER of DAB Signal String length:" + tempAscii.length);
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            break PROCESSBLOCK;
                        }

                        //応答データ設定
                        int i; //ループカウンタ
                        for (i = 0; i < tempAscii.length; i++) {
                            resInfo.add(tempAscii[i]);
                        }

                        //PR応答設定
                        mComInfo.setSendCmdPr(resInfo);
                    }

                    //コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    break;

                case CMD_2218A8:
                    //タイマー停止
                    initTimer();

                    PROCESSBLOCK:
                    {

                        //[実行中コマンド種別=$2218A8]
                        //・応答Diagコマンド設定
                        //    ・Diagコマンド応答付加データ初期化(デフォルト：All 0x00埋め)
                        if (mComDataInfo.getSignalQualityDab().size() > 0) {
                            //    ・[受信したDAB受信品質通知の件数 > 0]

                            int targetIndex = DIAG_TARGET_INDEX_DEFAULT; //targetIndex定義
                            int j; //ループカウンタ
                            for (j = 0; j < mComDataInfo.getSignalQualityDab().size(); j++) {
                                //      ・該当リスト抽出(TUNER_TYPE_MAIN)
                                //        全リストの中からTUNER_TYPE_MAINのリストを抽出する。
                                //        最初に見つかったものを対象リストとする。
                                //        TunerTypeはgetTypetuner()で取得。
                                if (mComDataInfo.getSignalQualityDab().get(j).getTypeTuner()
                                        == RadioConstants.TunerType.TUNER_TYPE_MAIN) {
                                    targetIndex = j;
                                    break;
                                }
                            }
                            if (targetIndex == DIAG_TARGET_INDEX_DEFAULT) {
                                //        ・[該当TunerTypeのリスト無し]
                                //          ・NR(0x22)設定で終了
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                                ComUtil.outputDebug("Error TunerType:TUNER_TYPE_MAIN not found");
                                break PROCESSBLOCK;
                            }

                            //      ・ラベル取得
                            //        getConvertedFrequencyToChannelLabel(band = BAND_DAB, frequency = 取得周波数)
                            //        ※取得周波数はListの先頭データを使用
                            String strLabel;
                            int frequency;
                            try {
                                frequency = mComDataInfo.getSignalQualityDab().get(targetIndex).getFrequency(); //周波数取得
                                strLabel = mComResidentDataInfo.getRadioServiceInterface()
                                        .getConvertedFrequencyToChannelLabel(RadioConstants.Band.BAND_DAB, frequency);
                            } catch (RemoteException | IllegalArgumentException e) {
                                e.printStackTrace();
                                ComUtil.outputDebug("ERROR getConvertedFrequencyToChannelLabel Failed");
                                //NR(0x22)送信
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                                break PROCESSBLOCK;
                            }
                            //      ・応答データ設定
                            //        取得したラベル文字列の先頭から3文字をASCIIで設定する
                            //        ※取得したラベル文字列が二桁の場合、先頭に"0"を設定する
                            byte[] tempAscii;
                            tempAscii = strLabel.getBytes(StandardCharsets.US_ASCII);
                            ComUtil.outputDebug("ChannelLabel ASCII:");
                            ComUtil.outputDebugHexDump(tempAscii, tempAscii.length);

                            int i; //ループカウンタ
                            //サイズチェック
                            if (tempAscii.length < DIAG_CHANNELLABEL_SIZE) {
                                //ラベル文字列が二桁以下(二文字以下)
                                //3文字に満たない部分を"0"で応答データとして設定する

                                //3文字に満たない部分設定
                                for (i = 0; i < DIAG_CHANNELLABEL_SIZE - tempAscii.length; i++) {
                                    //"0"設定
                                    resInfo.add(DIAG_CHANNELLABEL_DEFAULT);
                                }
                                //ラベル文字列設定
                                for (i = 0; i < tempAscii.length; i++) {
                                    resInfo.add(tempAscii[i]);
                                }
                            } else {
                                //ラベル文字列が三桁以下(三文字以下)
                                //先頭から3文字分設定する
                                for (i = 0; i < DIAG_CHANNELLABEL_SIZE; i++) {
                                    resInfo.add(tempAscii[i]);
                                }
                            }
                            //PR応答設定
                            mComInfo.setSendCmdPr(resInfo);
                        } else {
                            //    ・[受信したDAB受信品質通知の件数 <= 0]
                            //      ・NR(0x22)設定で終了
                            ComUtil.outputDebug("ERROR SignalQualityDab size:"
                                    + mComDataInfo.getSignalQualityDab().size());
                            //NR(0x22)送信
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        }
                    }

                    //コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    break;
                default:
                    break;
            }
        }
    }

    //(外)CurrentStation情報取得応答
    class MtxOnCurrentStation extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ
            int frequency = 0;
            int step = 0;

            switch (mRunningDiagCmdType) {
                case CMD_225009:
                    //[実行中コマンド種別=$225009]
                    //タイマー停止
                    initTimer();

                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり

                        //付加データstaionからFrequency取得
                        frequency = mComDataInfo.getCurrentStation().getFrequency();
                        ComUtil.outputDebug("get frequency value:" + frequency);

                        //周波数toステップ変換(CurrentBand)←→RadioService
                        try {
                            step = mComResidentDataInfo.getRadioServiceInterface()
                                    .getConvertedFrequencyToStep(RadioConstants.Band.BAND_CURRENT, frequency);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                            //Exception発生時はInvalid(-1)を設定し、NR応答をするようにする
                            step = DIAG_225009_STEP_INVALID;
                        }
                        ComUtil.outputDebug("get step value:" + step);

                        //範囲チェック(Step)
                        if ((step < 0) || (DIAG_225009_STEP_LIMIT < step)) {
                            ComUtil.outputDebug("ERROR step over:" + step);
                            //NG(範囲外)
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                        } else {
                            //OK(範囲内(0～205))
                            resInfo.add((byte) step);
                            mComInfo.setSendCmdPr(resInfo);
                        }
                    } else {
                        //RadioServiceInterfaceなし
                        ComUtil.outputDebug("ERROR RadioServiceInterface is null");
                        //NR(0x22)送信
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    }
                    //コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    break;
                default:
                    break;
            }
        }
    }

    //(外)ラジオ受信時間取得応答
    @SuppressWarnings("UnusedAssignment")
    class MtxOnRadioHistoricalData extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            int tempTotalusagetime = 0;
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ
            byte[] histData = new byte[8];              //Historical Data格納用配列
            Arrays.fill(histData, (byte)0x00);          //Historical Data格納用配列の初期化
            List<DiagHistoricalData> times;

            switch (mRunningDiagCmdType) {
                case CMD_222900:
                    //[実行中コマンド種別=$222900]
                    //タイマー停止
                    initTimer();

                    times = mComDataInfo.getRadioHistoricalData();

                    int i = 0;
                    for (i = 0; i < times.size(); i++) {
                        //timesのgetTotalUsageTimeによりHistorical Data取得
                        tempTotalusagetime = times.get(i).getTotalUsageTime();
                        ComUtil.outputDebug("get getTotalUsageTime[" + i + "] tempTotalusagetime = "
                                                + tempTotalusagetime + " band = " + times.get(i).getBand());
                        //0x0000未満の場合はNR(0x22)応答設定
                        if (tempTotalusagetime < 0) {
                            //NR応答設定
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            //コマンド終了処理実施
                            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                            return; //以降の処理を行わず終了
                        }

                        if (DIAG_222900_HISTORICAL_DATA_LIMIT < tempTotalusagetime) {
                            //0xFFFF以上の場合は0xFFFFに丸める
                            tempTotalusagetime = DIAG_222900_HISTORICAL_DATA_LIMIT;
                        }
                        //Bandにより応答データ設定
                        switch (times.get(i).getBand()) {
                            case RadioConstants.Band.BAND_AM:
                                histData[0] = (byte)(tempTotalusagetime >> 8);
                                histData[1] = (byte)tempTotalusagetime;
                                break;
                            case RadioConstants.Band.BAND_FM:
                                histData[2] = (byte)(tempTotalusagetime >> 8);
                                histData[3] = (byte)tempTotalusagetime;
                                break;
                            case RadioConstants.Band.BAND_DAB:
                                //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
                                //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
                                int ret; //戻り値
                                String keyName = "";
                                
                                if(mComResidentDataInfo.getVcCanArchiPnet()){
                                    // PNetの場合
                                    keyName = "PNET_PROXI_DAB_DMB_PRESENT";
                                } else {
                                    // PNet以外の場合
                                    keyName = "PROXI_DAB_PRESENCE";
                                }
        
                                VCByte vcByte = new VCByte(); //取得情報
                                ret = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
                                ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                                        + " vcByte=" + vcByte.value);

                                //・Diagコマンド付加データ設定(Data[4][5])
                                //noinspection deprecation
                                if (ret == VehicleConfigManager.ERR_FAILED) {
                                    //  ・[DAB状態取得 戻り値 = ERR_FAILED]
                                    //    All 0x00設定
                                    histData[4] = 0x00;
                                    histData[5] = 0x00;
                                } else {
                                    if (vcByte.value == DIAG_PROXI_DAB_PRESENCE_ABSENT) {
                                        //  ・[DAB状態取得 value = 0(Absent)]
                                        //    All 0x00設定
                                        histData[4] = 0x00;
                                        histData[5] = 0x00;
                                    } else {
                                        //  ・[その他]
                                        //    Historical Data設定
                                        histData[4] = (byte)(tempTotalusagetime >> 8);
                                        histData[5] = (byte)tempTotalusagetime;
                                    }
                                }
                                break;
                            default: //その他の場合
                                //処理なし
                                break;
                        }
                    }

                    //・SDARS(Data[6][7]))の設定
                    //    ・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //      VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    boolean checkRet = checkSdarsPresence();
                    if (!checkRet) {
                        //      ・[戻り値=ERR_FAILED]
                        //      ・[value = 0(Absent)]
                        //         ・Data[6][7]:0x00埋め
                        histData[6] = 0x00;
                        histData[7] = 0x00;
                    } else {
                        //      ・[上記以外の場合]
                        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
                        if (siriusxmDiagnosticInterface == null) {
                            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
                            //NR(0x22)応答設定
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            //コマンド終了処理実施
                            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                            return; //以降の処理を行わず終了
                        }
                        try {
                            //         ・HistoricalData取得←→SiriusXMService
                            //           int IsiriusxmDiagnosticInterface::getSiriusXmHistoricalData()
                            int siriusHistData = siriusxmDiagnosticInterface.getSiriusXmHistoricalData();
                            ComUtil.outputDebug("getSiriusXmHistoricalData() value=" + siriusHistData);

                            //         ・Diagコマンド付加データ(SDARS(Data[6][7]))の設定
                            //           取得値を評価なく下位2Byteをフィルタして設定する。
                            //           ・Data[6]: (byte)(取得値 >> 8)
                            //           ・Data[7]: (byte)取得値
                            histData[6] = (byte)(siriusHistData >> 8);
                            histData[7] = (byte)siriusHistData;
                        } catch (RemoteException e) {
                            e.printStackTrace();
                            //NR(0x22)応答設定
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            //コマンド終了処理実施
                            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                            return; //以降の処理を行わず終了
                        }
                    }

                    //応答Diagコマンド設定
                    for (i = 0; i < histData.length; i++) {
                        resInfo.add(histData[i]);
                    }
                    mComInfo.setSendCmdPr(resInfo);
                    //コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    break;
                default:
                    break;
            }
        }
    }

    //(外)Diag要求結果通知
    class MtxOnDiagRequestResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

            switch (mComDataInfo.getDiagRequestResult().mTypeRequest) {
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK:
                    //[typeRequest = シーク開始応答]
                    switch (mRunningDiagCmdType) {
                        case CMD_2F500F03:
                            //    [実行中コマンド種別=$2F500F03]
                            ComDiagCmdInfo.DiagCmdInfo cmdInfo; //Diag受信コマンド情報
                            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //初期化
                            mComInfo.getRecieveCmd(cmdInfo); //Diag受信コマンド情報取得

                            if ((cmdInfo.mData.get(0) & 0xFF) == DIAG_2F500F03_PARAM_SET) {
                                //タイマー停止
                                initTimer();
                                //        ・応答Diagコマンド設定
                                //            付加データtypeRequest,resultにより処理実施
                                if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                        == mComDataInfo.getDiagRequestResult().mResult) {
                                    //            ・[result = DIAG_REQUEST_RESULT_SUCCESS]
                                    //                ・要求付加データのSeek Status Tuner DABを加工なくPR応答に設定
                                    resInfo.add(cmdInfo.mData.get(0));
                                    mComInfo.setSendCmdPr(resInfo);
                                } else {
                                    //            ・[result != DIAG_REQUEST_RESULT_SUCCESS]
                                    //                ・NR応答(0x22)設定
                                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                                }
                            } else {
                                //要求タイプと異なるので処理無し
                                return;
                            }
                            break;
                        default:
                            return;
                    }
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK:
                    //[typeRequest = シーク停止応答]
                    switch (mRunningDiagCmdType) {
                        case CMD_2F500F03:
                            //    [実行中コマンド種別=$2F500F03]
                            ComDiagCmdInfo.DiagCmdInfo cmdInfo; //Diag受信コマンド情報
                            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //初期化
                            mComInfo.getRecieveCmd(cmdInfo); //Diag受信コマンド情報取得

                            if ((cmdInfo.mData.get(0) & 0xFF) == DIAG_2F500F03_PARAM_NOTSET) {
                                //タイマー停止
                                initTimer();
                                //        ・応答Diagコマンド設定
                                //            付加データtypeRequest,resultにより処理実施
                                if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                        == mComDataInfo.getDiagRequestResult().mResult) {
                                    //            ・[result = DIAG_REQUEST_RESULT_SUCCESS]
                                    //                ・要求付加データのSeek Status Tuner DABを加工なくPR応答に設定
                                    resInfo.add(cmdInfo.mData.get(0));
                                    mComInfo.setSendCmdPr(resInfo);
                                } else {
                                    //            ・[result != DIAG_REQUEST_RESULT_SUCCESS]
                                    //                ・NR応答(0x22)設定
                                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                                }
                            } else {
                                //要求タイプと異なるので処理無し
                                return;
                            }
                            break;
                        default:
                            return;
                    }
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK:
                    //[typeRequest = シークキャンセル応答]
                    switch (mRunningDiagCmdType) {
                        case CMD_2F500F00:
                            //    [実行中コマンド種別=$2F500F00]
                            //タイマー停止
                            initTimer();
                            //        ・応答Diagコマンド設定
                            //            付加データtypeRequest,resultにより処理実施
                            if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                    == mComDataInfo.getDiagRequestResult().mResult) {
                                //            ・[result = DIAG_REQUEST_RESULT_SUCCESS]
                                //                ・PR応答設定
                                mComInfo.setSendCmdPr(resInfo);
                            } else {
                                //            ・[result != DIAG_REQUEST_RESULT_SUCCESS]
                                //                ・NR応答(0x22)設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            }
                            break;
                        default:
                            return;
                    }
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY:
                    //[typeRequest = 周波数設定応答]
                    ComDiagCmdInfo.DiagCmdInfo cmdInfo; //Diag受信コマンド情報
                    cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //初期化
                    mComInfo.getRecieveCmd(cmdInfo); //Diag受信コマンド情報取得

                    switch (mRunningDiagCmdType) {
                        case CMD_2F500903:
                        case CMD_2F501003:
                        case CMD_2F501103:
                            //[実行中コマンド種別=$2F500903]
                            //[実行中コマンド種別=$2F501003]
                            //[実行中コマンド種別=$2F501103]
                            //タイマー停止
                            initTimer();
                            if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                    == mComDataInfo.getDiagRequestResult().mResult) {
                                //[実行中コマンド種別=$2F500903]
                                //[実行中コマンド種別=$2F501003]
                                //・要求付加データのFrequency step selection control optionを加工なくPR応答に設定
                                //[実行中コマンド種別=$2F501103]
                                //・要求付加データのFrequency Step Selection Tuner FM2 control optionを加工なくPR応答に設定
                                resInfo.add(cmdInfo.mData.get(0));
                                mComInfo.setSendCmdPr(resInfo);
                            } else {
                                //NR応答設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            }
                            break;
                        case CMD_2F501203:
                            //[実行中コマンド種別=$2F501203]
                            int i; //ループカウンタ
                            //タイマー停止
                            initTimer();
                            if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                    == mComDataInfo.getDiagRequestResult().mResult) {
                                for (i = 0; i < DIAG_BAND_PARAM_SIZE + DIAG_L_BAND_SIZE; i++) {
                                    //・要求付加データの6Byte(HEX)を加工なくPR応答に設定
                                    resInfo.add(cmdInfo.mData.get(i));
                                }
                                //PR応答設定
                                mComInfo.setSendCmdPr(resInfo);
                            } else {
                                //NR応答設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            }
                            break;
                        default:
                            return;
                    }
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND:
                    //"[typeRequest = バンド変更応答]
                    //NOP
                    return;
                default:
                    //処理なし
                    return;
            }
            //コマンド終了処理実施
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
        }
    }

    //タイムアウト用マトリクス
    class MtxOnTimeout extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (param1) {
                case ComDefine.COM_DIAG_TIMER_SEQNO_1:    //応答タイムアウト
                    ComUtil.outputDebug("ERROR TIMEOUT Response SegNo:" + param1);

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer(); //タイマ停止

                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_2:    //リトライインターバル
                    //処理振り分け
                    switch (mRunningDiagCmdType) {
                        case CMD_222900:
                            func_222900();
                            break;
                        case CMD_225009:
                            func_225009();
                            break;
                        case CMD_2F500903:
                        case CMD_2F501003:
                            func_2F500903_2F501003();
                            break;
                        case CMD_2218A5:
                            func_2218a5();
                            break;
                        case CMD_2218A7:
                            func_2218a7();
                            break;
                        case CMD_2218A8:
                            func_2218a8();
                            break;
                        case CMD_2F500F03:
                            func_2f500f03();
                            break;
                        case CMD_2F500F00:
                            func_2f500f00();
                            break;
                        case CMD_2F501203:
                            func_2f501203();
                            break;
                        case CMD_2F501103:
                            func_2f501103();
                            break;
                        case CMD_2F500C03:
                            func_2f500c03();
                            break;
                        default:
                            break;
                    }
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_3:    //リトライインターバル
                    //処理振り分け
                    switch (mRunningDiagCmdType) {
                        case CMD_225009:
                            func_225009_AudioSource();
                            break;
                        case CMD_2F500903:
                            func_2F500903_AudioSource();
                            break;
                        case CMD_2F501003:
                            func_2F501003_AudioSource();
                            break;
                        case CMD_2F500F03:
                            func_2f500f03_AudioSource();
                            break;
                        case CMD_2F500F00:
                            func_2f500f00_AudioSource();
                            break;
                        case CMD_2F501203:
                            func_2f501203_AudioSource();
                            break;
                        case CMD_2F501103:
                            func_2f501103_AudioSource();
                            break;
                        default:
                            break;
                    }
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_4:    //リトライインターバル(SXMService起動時リトライ)
                    //処理振り分け
                    switch (mRunningDiagCmdType) {
                        case CMD_222840:
                            func_222840();
                            break;
                        case CMD_222841:
                            func_222841();
                            break;
                        case CMD_222842:
                            func_222842();
                            break;
                        case CMD_222843:
                            func_222843();
                            break;
                        case CMD_222844:
                            func_222844();
                            break;
                       default:
                            break;
                    }
                    break;
                default: //上記以外
                    break;
            }
        }
    }

    //DiagHMI表示(起動)完了
    /*  //将来拡張用
    class MtxOnHmiCreate extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //DiagHMIボタン(Left)押下
    /*  //将来拡張用
    class MtxOnClickChangeButton1 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //DiagHMIボタン(Right)押下
    /*  //将来拡張用
    class MtxOnClickChangeButton2 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)SatelliteStatusChanged
    /*  //将来拡張用
    class MtxOnSatelliteStatusChanged extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)NmeaMessage
    /*  //将来拡張用
    class MtxOnNmeaMessage extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)Pellet通知
    class MtxOnNotifyPellet extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mRunningDiagCmdType) {
                case CMD_222846:
                case CMD_222847:
                case CMD_222848:
                    //[実行中コマンド種別=$222846]
                    //[実行中コマンド種別=$222847]
                    //[実行中コマンド種別=$222848]

                    List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
                    byte[] byteArray; //byte配列
                    byte[] pelletArray = new byte[DIAG_PELLET_SIZE]; //Pellet格納用配列
                    Arrays.fill(pelletArray, (byte)0x00); //Pellet格納用配列の初期化
                    List<Integer> pellet; //Pellet値

                    //初期化
                    resInfo.clear();

                    //タイマー停止
                    initTimer();

                    //・応答Diagコマンド設定
                    //  コールバックにて受け取ったデータをHEXとして50byte 応答データに設定する。
                    //  pelletが50個未満の場合は、不足分は0x00埋めする。
                    //  pelletが50個を超えている場合は、先頭から50個分設定する。
                    //  ※取得値は評価なく、下位1Byteをフィルタし設定
                    pellet = mComDataInfo.getNotifyPellet();
                
                    // PelletデータのError情報を確認
                    if(pellet.size() < DIAG_PELLET_INDCODE_POS){
                        // IndicationCodeまで通知されたPelletに含まれていないため、NR(0x22)応答とする。
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                        ComUtil.outputDebug("Pellet Size error : " + pellet.size());
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                        return;
                    }
                    
                    if(pellet.get(DIAG_PELLET_INDCODE_POS) == DIAG_PELLET_INDCODE_FAIL){
                        // 通知されたPelletのIndicationCodeがFAILだった場合、NR(0x22)応答とする。
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                        ComUtil.outputDebug("Pellet IndicationCode = IC_FAIL");
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                        return;
                    }

                    int i; //ループカウンタ
                    for (i = 0; ((i < pellet.size()) && (i < pelletArray.length)); i++) {
                        byteArray = ComUtil.byteFromInt(pellet.get(i));
                        pelletArray[i] = byteArray[byteArray.length - 1];
                    }

                    if( ( mRunningDiagCmdType == ComDiagCmdInfo.EDiagCmdType.CMD_222846 ) || ( mRunningDiagCmdType == ComDiagCmdInfo.EDiagCmdType.CMD_222848 ) ){
                        ///// CMD_222846 or CMD_222848 の場合SXMServiceから通知されたすべてのPelletDataをPR応答値として返す。
                        for (i = 0; i < pelletArray.length; i++) {
                            resInfo.add(pelletArray[i]);
                        }
                    } else {
                        ///// CMD_222847 の場合SXMServiceから通知されたpelletArray[DIAG_PELLET_PACKAGEID_POS]のみをPR応答値として返す。
                        resInfo.add(pelletArray[DIAG_PELLET_PACKAGEID_POS]);
                    }
                    mComInfo.setSendCmdPr(resInfo);

                    //コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    break;
                default:
                    //処理なし
                    break;
            }
        }
    }

    //(外)IndicationCode通知
    class MtxOnNotifyIndicationCode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mRunningDiagCmdType) {
                case CMD_31030309:
                case CMD_31030307:
                    //[実行中コマンド種別=$31030309]
                    //[実行中コマンド種別=$31030307]

                    List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
                    byte[] byteArray; //byte配列

                    //初期化
                    resInfo.clear();

                    //タイマー停止
                    initTimer();

                    //・応答Diagコマンド設定
                    //  通知されたindicationCodeを評価なく、下位1ByteフィルタしてPR応答に設定
                    byteArray = ComUtil.byteFromInt(mComDataInfo.getNotifyIndicationCode());
                    resInfo.add(byteArray[byteArray.length - 1]);
                    mComInfo.setSendCmdPr(resInfo);

                    //コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    break;
                default:
                    //処理なし
                    break;
            }
        }
    }

    //(外)VSMのnotifyStatus
    /*  //将来拡張用
    class MtxVsmNotifyStatus extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)FOTAのonResultコールバック
    /*  // 将来拡張用
    class MtxFotaOnResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    private final MtxFuncStartReq mMtxFuncStartReq;
    private final MtxFuncEndReq mMtxFuncEndReq;
    private final MtxFuncEndReqStop mMtxFuncEndReqStop;
    private final MtxFuncRestartReq mMtxFuncRestartReq;
    private final MtxDiagCmdOpeInst mMtxDiagCmdOpeInst;
    private final MtxOnResponse mMtxOnResponse;
    private final MtxOnSignalQualityFm mMtxOnSignalQualityFm;
    //private final MtxOnSignalQualityAm mMtxOnSignalQualityAm;        //将来拡張用
    private final MtxOnSignalQualityDab mMtxOnSignalQualityDab;
    private final MtxOnCurrentStation mMtxOnCurrentStation;
    private final MtxOnRadioHistoricalData mMtxOnRadioHistoricalData;
    private final MtxOnDiagRequestResult mMtxOnDiagRequestResult;
    private final MtxOnTimeout mMtxOnTimeout;
    //private final MtxOnHmiCreate mMtxOnHmiCreate;                             //将来拡張用
    //private final MtxOnClickChangeButton1 mMtxOnClickChangeButton1;           //将来拡張用
    //private final MtxOnClickChangeButton2 mMtxOnClickChangeButton2;           //将来拡張用
    //private final MtxOnSatelliteStatusChanged mMtxOnSatelliteStatusChanged; //将来拡張用
    //private final MtxOnNmeaMessage mMtxOnNmeaMessage; //将来拡張用
    private final MtxOnNotifyPellet mMtxOnNotifyPellet;
    private final MtxOnNotifyIndicationCode mMtxOnNotifyIndicationCode;
    //private final MtxVsmNotifyStatus mMtxVsmNotifyStatus; //将来拡張用
    //private final MtxFotaOnResult mMtxFotaOnResult; //将来拡張用
    private final MtxIll mMtxIll;
    private final MtxNop mMtxNop;

    @SuppressWarnings("unused")
    private MatrixCell[][] mJumpTable;

    @SuppressWarnings("WeakerAccess")
    DiagCmdExt2() {
        mMtxFuncStartReq = new MtxFuncStartReq();
        mMtxFuncEndReq = new MtxFuncEndReq();
        mMtxFuncEndReqStop = new MtxFuncEndReqStop();
        mMtxFuncRestartReq = new MtxFuncRestartReq();
        mMtxDiagCmdOpeInst = new MtxDiagCmdOpeInst();
        mMtxOnResponse = new MtxOnResponse();
        mMtxOnSignalQualityFm = new MtxOnSignalQualityFm();
        //mMtxOnSignalQualityAm = new MtxOnSignalQualityAm();        //将来拡張用
        mMtxOnSignalQualityDab = new MtxOnSignalQualityDab();
        mMtxOnCurrentStation = new MtxOnCurrentStation();
        mMtxOnRadioHistoricalData = new MtxOnRadioHistoricalData();
        mMtxOnDiagRequestResult = new MtxOnDiagRequestResult();
        mMtxOnTimeout = new MtxOnTimeout();
        //mMtxOnHmiCreate = new MtxOnHmiCreate();                           //将来拡張用
        //mMtxOnClickChangeButton1 = new MtxOnClickChangeButton1();         //将来拡張用
        //mMtxOnClickChangeButton2 = new MtxOnClickChangeButton2();         //将来拡張用
        //mMtxOnSatelliteStatusChanged = new MtxOnSatelliteStatusChanged(); //将来拡張用
        //mMtxOnNmeaMessage = new MtxOnNmeaMessage(); //将来拡張用
        mMtxOnNotifyPellet = new MtxOnNotifyPellet();
        mMtxOnNotifyIndicationCode = new MtxOnNotifyIndicationCode();
        //mMtxVsmNotifyStatus = new MtxVsmNotifyStatus(); //将来拡張用
        //mMtxFotaOnResult = new MtxFotaOnResult(); //将来拡張用
        mMtxIll = new MtxIll();
        mMtxNop = new MtxNop();

        // ジャンプテーブル
        MatrixCell[][] jumpTable = {
                //{アイドル, 運用中, System停止中
                //機能開始要求
                {mMtxFuncStartReq, mMtxIll, mMtxIll},
                //機能停止要求
                {mMtxFuncEndReq, mMtxFuncEndReq, mMtxFuncEndReqStop},
                //機能再開要求
                {mMtxIll, mMtxIll, mMtxFuncRestartReq},
                //Diagコマンド動作指示
                {mMtxIll, mMtxDiagCmdOpeInst, mMtxNop},
                //(外)AudioSource取得応答
                {mMtxIll, mMtxOnResponse, mMtxNop},
                //(外)FM受信品質取得応答
                {mMtxIll, mMtxOnSignalQualityFm, mMtxNop},
                //(外)AM受信品質取得応答
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)CurrentStation情報取得応答
                {mMtxIll, mMtxOnCurrentStation, mMtxNop},
                //(外)ラジオ受信時間取得応答
                {mMtxIll, mMtxOnRadioHistoricalData, mMtxNop},
                //(外)Diag要求結果通知
                {mMtxIll, mMtxOnDiagRequestResult, mMtxNop},
                //タイムアウト用マトリクス
                {mMtxIll, mMtxOnTimeout, mMtxNop},
                //DiagHMI表示(起動)完了
                {mMtxIll, mMtxNop, mMtxNop},
                //DiagHMIボタン(Left)押下
                {mMtxIll, mMtxNop, mMtxNop},
                //DiagHMIボタン(Right)押下
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)SatelliteStatusChanged
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)NmeaMessage
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)DAB受信品質取得応答
                {mMtxIll, mMtxOnSignalQualityDab, mMtxNop},
                //(外)Pellet通知
                {mMtxIll, mMtxOnNotifyPellet, mMtxNop},
                //(外)IndicationCode通知
                {mMtxIll, mMtxOnNotifyIndicationCode, mMtxNop},
                //(外)VSMのnotifyStatus
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)FOTAのonResultコールバック
                {mMtxIll, mMtxNop, mMtxNop},
        };

        SetJumpTable(jumpTable);
        SetUseEventQue(false);       //イベントキュー未使用

        mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE; //実行中コマンド種別
        initTimer(); //タイマ初期化
    }

    // この機能動作マトリックスにイベントを投げるための関数
    @SuppressWarnings("UnusedReturnValue")
    public boolean matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateCmdExt2Matrix matrixStateId) {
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
        コマンド開始処理
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void func_DiagCmdStart() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;                                //Diag受信コマンド情報

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
        cmdInfo.clear();

        //・共通情報(応答Diagコマンド)クリア
        mComInfo.initSendCmd();

        //・内部情報クリア
        mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE;

        //・実行中コマンド種別設定(←共通情報(コマンド種別))
        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);
        //Diag受信コマンド情報に設定されているコマンド種別を確保
        mRunningDiagCmdType = cmdInfo.mCmdType;
    }

    // -------------------------------------------------------------------------
    /*!
        コマンド終了処理
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings({"UnusedAssignment", "StatementWithEmptyBody"})        //初期化の明示化
    private void func_DiagCmdFinish(ComDefine.EComDiagResult result) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();
        param2.clear();

        if (mRunningDiagCmdType != ComDiagCmdInfo.EDiagCmdType.CMD_NONE) {
            //「実行中コマンド種別=あり]
            if (result == ComDefine.EComDiagResult.RESULT_OK) {
                // ・「応答Diagコマンド設定=あり]
                //結果設定(OK)
                param1 = ComDiagCmdInfo.DIAG_CMD_OPE_RESULT_OK;

                //・内部情報クリア
                mCmdSender.initialize();
                mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE;
                //・Diagコマンド動作通知(結果)→Core機能
                DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_OPE_RESULT,
                                                   param1, param2);
            } else {
                //・「応答Diagコマンド設定=なし]
                //        NOP
            }
        } else {
            //「実行中コマンド種別=なし]
            //    NOP
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Radio Historical Data(222900)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_222900() {
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値

        if (mRetryCnt < DIAG_222900_RETRY_MAX) {        //リトライ最大回数以内
            //ラジオ受信時間取得要求→RadioService
            if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                //RadioServiceInterfaceあり
                try {
                    ret = mComResidentDataInfo.getRadioServiceInterface().requestGetRadioHistoricalData(
                            RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
                if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {                  //送信成功
                    //応答待ちタイマー開始
                    mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                } else {                    //送信失敗
                    //リトライタイマー開始
                    mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                    mRetryCnt++;
                }
            } else {
                //RadioServiceInterfaceなし
                ComUtil.outputDebug("ERROR RadioServiceInterface is null");

                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                initTimer();                                            //タイマ初期化
            }
        } else {                                            //リトライオーバー
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer();                                            //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Frequency Step Selection(225009)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    @SuppressWarnings("unchecked")
    private void func_225009() {
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        boolean requestResult = true;

        if (mRetryCnt < DIAG_225009_RETRY_MAX) {        //リトライ最大回数以内
            //AudioSource取得要求→AudioModeManager
            AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());
            //noinspection ConstantConditions
            if (requestResult) {                  //送信成功
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {                    //送信失敗
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {                                            //リトライオーバー
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer();                                            //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Control - Frequency Step Selection(2F500903) / Control - Frequency Step Selection Tuner AM/FM(2F501003)
        @param     cmdInfo    Diag Command Information
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    @SuppressWarnings("unchecked")
    private void func_2F500903_2F501003() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        boolean requestResult = true;

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        //Frequency step selection control option範囲チェック(0～205)
        if (0xcd < (cmdInfo.mData.get(0) & 0xFF)) {
            //NR(0x31)応答設定
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        if (mRetryCnt < DIAG_2F500903_RETRY_MAX) {        //リトライ最大回数以内
            //AudioSource取得要求→AudioModeManager
            AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());
            //noinspection ConstantConditions
            if (requestResult) {                  //送信成功
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {                    //送信失敗
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {                                            //リトライオーバー
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer();                                            //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        225009 - AudioSource取得応答
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_225009_AudioSource() {
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値
        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        switch (mComDataInfo.getResponse().mValue) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                if (mRetryCnt < DIAG_225009_RETRY_MAX) {        //リトライ最大回数以内
                    //CurrentStation情報取得要求→RadioService
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        try {
                            ret = mComResidentDataInfo.getRadioServiceInterface().requestGetCurrentStation(
                                    RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                            //応答待ちタイマー開始
                            mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                        } else {                    //送信失敗
                            //リトライタイマー開始
                            mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                            mRetryCnt++;
                        }
                    } else {
                        //RadioServiceInterfaceなし
                        ComUtil.outputDebug("ERROR RadioServiceInterface is null");

                        //NR(0x22)送信
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                        initTimer();                                            //タイマ初期化
                    }
                } else {                                            //リトライオーバー
                    ComUtil.outputDebug("ERROR RetryOver");

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer();                                            //タイマ初期化
                }
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
                //[SDARS]
                //付加データ = 0x01固定設定
                resInfo.add((byte)DIAG_225009_SDARS_PR_VALUE);
                //PR応答設定
                mComInfo.setSendCmdPr(resInfo);
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                break;
            default:
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        2F500903 - AudioSource取得応答
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500903_AudioSource() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;         //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値
        //noinspection UnusedAssignment
        int freq = 0;

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
        cmdInfo.clear();

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        ComUtil.outputDebug("AudioSourceId:" + mComDataInfo.getResponse().mValue);

        switch (mComDataInfo.getResponse().mValue) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                //[AM][FM][DAB]
                if (mRetryCnt < DIAG_2F500903_RETRY_MAX) {        //リトライ最大回数以内
                    //ステップto周波数変換(CurrentBand)←→RadioService
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        try {
                            freq = mComResidentDataInfo.getRadioServiceInterface().getConvertedStepToFrequency(
                                    RadioConstants.Band.BAND_CURRENT,
                                    (cmdInfo.mData.get(0) & 0xFF));
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        //周波数設定要求(CurrentBand)→RadioService
                        try {
                            ret = mComResidentDataInfo.getRadioServiceInterface().requestTuneFrequency(
                                    RadioConstants.Band.BAND_CURRENT,
                                    RadioConstants.TunerType.TUNER_TYPE_MAIN, freq);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                            //応答待ちタイマー開始
                            mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                        } else {                    //送信失敗
                            //リトライタイマー開始
                            mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                            mRetryCnt++;
                        }
                    } else {
                        //RadioServiceInterfaceなし
                        ComUtil.outputDebug("ERROR RadioServiceInterface is null");

                        //NR(0x22)送信
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                        initTimer();                                            //タイマ初期化
                    }
                } else {                                            //リトライオーバー
                    ComUtil.outputDebug("ERROR RetryOver");

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer();                                            //タイマ初期化
                }
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
                List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
                //初期化
                resInfo.clear();

                ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                        mComResidentDataInfo.getSiriusxmDiagnosticInterface();
                if (siriusxmDiagnosticInterface == null) {
                    ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
                    //NR(0x22)応答設定
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                } else {
                    //・次チャンネル切替要求←→SiriusXMService
                    //  IsiriusxmDiagnosticInterface::tuneToNextChannel(int direction = 0x01固定設定)
                    try {
                        int result = siriusxmDiagnosticInterface.tuneToNextChannel(DIAG_TUNE_TO_NEXT_CHANNEL_DIRECTION);
                        ComUtil.outputDebug("tuneToNextChannel result:" + result);
                        if (result == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                            //  ・[戻り値 = SiriusxmConstants.ApiResult.RESULT_SUCCESS(1)]
                            //    ・PR応答設定
                            mComInfo.setSendCmdPr(resInfo);
                        } else {
                            //  ・[戻り値 = その他]
                            //    ・NR(0x22)応答設定
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        //NR(0x22)応答設定
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    }
                }
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                break;
            default:
                //[上記以外]
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        2F501003 - AudioSource取得応答
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F501003_AudioSource() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;         //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値
        //noinspection UnusedAssignment
        int freq = 0;

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
        cmdInfo.clear();

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        switch (mComDataInfo.getResponse().mValue) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
                //[AM][FM]
                if (mRetryCnt < DIAG_2F501003_RETRY_MAX) {        //リトライ最大回数以内
                    //ステップto周波数変換(CurrentBand)←→RadioService
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        try {
                            freq = mComResidentDataInfo.getRadioServiceInterface().getConvertedStepToFrequency(
                                    RadioConstants.Band.BAND_CURRENT,
                                    (cmdInfo.mData.get(0) & 0xFF));
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        //周波数設定要求(CurrentBand)→RadioService
                        //band = sooceにより設定(AMの場合：BAND_AM, FMの場合：BAND_FM)
                        if (AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM
                                == mComDataInfo.getResponse().mValue) {
                            try {
                                ret = mComResidentDataInfo.getRadioServiceInterface().requestTuneFrequency(
                                        RadioConstants.Band.BAND_AM,
                                        RadioConstants.TunerType.TUNER_TYPE_MAIN, freq);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                        } else {
                            try {
                                ret = mComResidentDataInfo.getRadioServiceInterface().requestTuneFrequency(
                                        RadioConstants.Band.BAND_FM,
                                        RadioConstants.TunerType.TUNER_TYPE_MAIN, freq);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                        }

                        if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                            //応答待ちタイマー開始
                            mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                        } else {                    //送信失敗
                            //リトライタイマー開始
                            mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                            mRetryCnt++;
                        }
                    } else {
                        //RadioServiceInterfaceなし
                        ComUtil.outputDebug("ERROR RadioServiceInterface is null");

                        //NR(0x22)送信
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                        initTimer();                                            //タイマ初期化
                    }
                } else {                                            //リトライオーバー
                    ComUtil.outputDebug("ERROR RetryOver");

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer();                                            //タイマ初期化
                }
                break;
            default:
                //[上記以外]
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Seek Status($22 5008)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_225008() {

        //int ret = RadioConstants.TunerResult.TUNER_RESULT_FAILED; //RadioService戻り値
        boolean retSeek = false;
        boolean retFastSeek = false;
        byte resStatus = 0;
        
        try {
            retSeek = mComResidentDataInfo.getRadioServiceInterface().getSeekProgressStatus();
        } catch (RemoteException e) {
            e.printStackTrace();
            ComUtil.outputDebug("getSeekProgressStatus error");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }
        
        try {
            retFastSeek = mComResidentDataInfo.getRadioServiceInterface().getFastSeekProgressStatus();
        } catch (RemoteException e) {
            e.printStackTrace();
            ComUtil.outputDebug("getFastSeekProgressStatus error");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }
        
        ComUtil.outputDebug("SeekStatus = " + retSeek + ", FastSeekStatus = " + retFastSeek);
        
        // RadioServiceのSeekStatusの判断によりPR応答値を作成する。
        if( retSeek || retFastSeek ){
            // RadioServiceからSeek中(true)と返された
            resStatus = 0x01;
        }
        
        //[実行中コマンド種別=$225008]
        //・PR応答設定(付加データ = 0x00固定設定)

        //Diagコマンド応答付加データ
        List<Byte> resInfo = new ArrayList<>();
        //付加データ = 0x00固定設定
        resInfo.add((byte) resStatus);
        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Signal Strength Tuner DAB($22 18A5)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2218a5() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        int ret = RadioConstants.TunerResult.TUNER_RESULT_FAILED; //戻り値

        if (mRetryCnt < DIAG_2218A5_RETRY_MAX) { //リトライ最大回数以内

            //[実行中コマンド種別=$2218A5]
            //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            boolean result;
            result = checkDabPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_DAB_PRESENCE getByte failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            //・DAB受信品質の取得要求→RadioService
            //  ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityDab(
            //      RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
            try {
                ret = mComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityDab(
                        RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("requestGetSignalQualityDab error");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            if (ret != RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                //    ・[送信失敗時]
                //        ・リトライタイマー開始(1秒)
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            } else {
                //    ・[送信成功時]
                //        ・応答タイマー開始(10秒)
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Current Frequency Setting Tuner FM2($22 18A7)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2218a7() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        int ret = RadioConstants.TunerResult.TUNER_RESULT_FAILED; //戻り値

        if (mRetryCnt < DIAG_2218A7_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2218A7]
            //・VehicleConfig取得(PROXI_FM2_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_FM2_PRESENCE", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            boolean result;
            result = checkFm2Presence();
            if (!result) {
                ComUtil.outputDebug("PROXI_FM2_PRESENCE getByte failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            //・FM受信品質の取得要求→RadioService
            //  ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityFm(
            //      RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
            try {
                ret = mComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityFm(
                        RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("requestGetSignalQualityFm error");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            if (ret != RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                //    ・[送信失敗時]
                //        ・リトライタイマー開始(1秒)
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            } else {
                //    ・[送信成功時]
                //        ・応答タイマー開始(10秒)
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Current Frequency Settings Tuner DAB($22 18A8)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2218a8() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        int ret = RadioConstants.TunerResult.TUNER_RESULT_FAILED; //戻り値

        if (mRetryCnt < DIAG_2218A8_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2218A8]
            //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            boolean result;
            result = checkDabPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_DAB_PRESENCE getByte failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            //・DAB受信品質の取得要求→RadioService
            //  ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityDab(
            //      RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
            try {
                ret = mComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityDab(
                        RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("requestGetSignalQualityDab error");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            if (ret != RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                //    ・[送信失敗時]
                //        ・リトライタイマー開始(1秒)
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            } else {
                //    ・[送信成功時]
                //        ・応答タイマー開始(10秒)
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Antenna Status Diagnostics($22 2840)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_222840() {
        boolean result;
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        byte[] byteArray; //byte配列

        PROCESSBLOCK:
        {
            if (mRetryCnt >= DIAG_222840_RETRY_MAX) {        //リトライ最大回数越え
                ComUtil.outputDebug("ERROR RetryOver");
                initTimer();                                            //タイマ初期化
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            result = checkSdarsPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・オブジェクト取得(アンテナ状態)←→SiriusXMService
            //  AntennaStatusInfo = ISiriusxmDiagnosticInterface.getAntennaStatusInfo()
            ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                    mComResidentDataInfo.getSiriusxmDiagnosticInterface();
            if (siriusxmDiagnosticInterface == null) {
                ComUtil.outputDebug("SiriusxmDiagnosticInterface null : Retry cnt=" + mRetryCnt);
                //リトライタイマー開始
                retrySXMCommands();
                return;
            }

            AntennaStatusInfo antennaStatusInfo;
            try {
                antennaStatusInfo = siriusxmDiagnosticInterface.getAntennaStatusInfo();
                if(antennaStatusInfo == null) {
                     ComUtil.outputDebug("antennaStatusInfo null : Retry cnt=" + mRetryCnt);
                    //リトライタイマー開始
                    retrySXMCommands();
                    return;
                }
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getAntennaStatusInfo() failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・信号状態
            //    ・データ取得←→SiriusXMService
            //      int AntennaStatusInfo.getSignalStatus()
            int signalStatus = antennaStatusInfo.getSignalStatus();
            ComUtil.outputDebug("SignalStatus:0x" + Integer.toHexString(signalStatus));
            //    ・[取得値 = 0 Bars - No Signal(0x00)]
            //    ・[取得値 = 1 Bar - Weak Signal(0x01)]
            //    ・[取得値 = 2 Bars - Marginal Signal(0x02)]
            //    ・[取得値 = 3 Bars - Good Signal(0x03)]
            //       ・PR応答(Data[0])設定
            //         ※取得値を変換なく設定
            //    ・[その他]
            //       ・NR(0x22)設定で終了
            switch (signalStatus) {
                case DIAG_SIGNAL_STATUS_0BARS_NO_SIGNAL:
                case DIAG_SIGNAL_STATUS_1BARS_WEAK_SIGNAL:
                case DIAG_SIGNAL_STATUS_2BARS_MARGINAL_SIGNAL:
                case DIAG_SIGNAL_STATUS_3BARS_GOOD_SIGNAL:
                    resData.add((byte)signalStatus);
                    break;
                default:
                    ComUtil.outputDebug("SignalStatus Invalid");
                    //NR(0x22)応答設定 → 0x00(No Signal)を設定して処理を継続する。
                    //result = false;
                    //break PROCESSBLOCK;
                    signalStatus  = DIAG_SIGNAL_STATUS_0BARS_NO_SIGNAL;
                    resData.add((byte)signalStatus);
                    break;
            }

            //  ・アンテナ状態
            //    ・データ取得←→SiriusXMService
            //      int AntennaStatusInfo.getAntennaStatus()
            int antennaStatus = antennaStatusInfo.getAntennaStatus();
            ComUtil.outputDebug("AntennaStatus:0x" + Integer.toHexString(antennaStatus));
            //    ・[取得値 = Antenna OK(0x00)]
            //    ・[取得値 = Antenna Disconnected(0x01)]
            //    ・[取得値 = Antenna Shorted(0x02)]
            //       ・PR応答(Data[1])設定
            //         ※取得値を変換なく設定
            //    ・[その他]
            //       ・NR(0x22)設定で終了
            switch (antennaStatus) {
                case DIAG_ANTENNA_STATUS_ANTENNA_OK:
                case DIAG_ANTENNA_STATUS_ANTENNA_DISCONNECTED:
                case DIAG_ANTENNA_STATUS_ANTENNA_SHORTED:
                    resData.add((byte)antennaStatus);
                    break;
                default:
                    ComUtil.outputDebug("AntennaStatus Invalid");
                    //NR(0x22)応答設定 → 0x01(Disconnected)を設定して処理を継続する。
                    //result = false;
                    //break PROCESSBLOCK;
                    antennaStatus = DIAG_ANTENNA_STATUS_ANTENNA_DISCONNECTED;
                    resData.add((byte)antennaStatus);
                    break;
            }

            //  ・Satellite Signal
            //    ・データ取得←→SiriusXMService
            //      int AntennaStatusInfo.getSatelliteSignal()
            int satelliteSignal = antennaStatusInfo.getSatelliteSignal();
            ComUtil.outputDebug("SatelliteSignal:0x" + Integer.toHexString(satelliteSignal));
            //    ・PR応答(Data[2])設定
            //       ※取得値の下位1Byteをフィルタし設定
            //※下位Byteフィルタについて
            //  その他の上位データは評価しない
            //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
            byteArray = ComUtil.byteFromInt(satelliteSignal);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・Terrestrial Signal
            //    ・データ取得←→SiriusXMService
            //      int AntennaStatusInfo.getTerrestrialSignal()
            int terrestrialSignal = antennaStatusInfo.getTerrestrialSignal();
            ComUtil.outputDebug("TerrestrialSignal:0x" + Integer.toHexString(terrestrialSignal));
            //    ・PR応答(Data[3])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(terrestrialSignal);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・Audio Decoder Bitrate
            //    ・データ取得←→SiriusXMService
            //      int AntennaStatusInfo.getAudioDecoderBitrate()
            int audioDecoderBitrate = antennaStatusInfo.getAudioDecoderBitrate();
            ComUtil.outputDebug("AudioDecoderBitrate:0x" + Integer.toHexString(audioDecoderBitrate));
            //    ・PR応答(Data[4])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(audioDecoderBitrate);
            resData.add(byteArray[byteArray.length - 1]);
        }

        if (!result) {
            //・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //・PR応答設定
            mComInfo.setSendCmdPr(resData);
        }
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);    //コマンド終了処理
    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Signal Quality Diagnostics($22 2841)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_222841() {
        boolean result;
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        int tempInt; //int型データテンポラリ領域
        byte[] byteArray; //byte配列

        PROCESSBLOCK:
        {
            if (mRetryCnt >= DIAG_222841_RETRY_MAX) {        //リトライ最大回数越え
                ComUtil.outputDebug("ERROR RetryOver");
                initTimer();                                            //タイマ初期化
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            result = checkSdarsPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・オブジェクト取得(信号品質パラメータ)←→SiriusXMService
            //  SignalQualityInfo = ISiriusxmDiagnosticInterface.getSignalQualityParams()
            ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                    mComResidentDataInfo.getSiriusxmDiagnosticInterface();
            if (siriusxmDiagnosticInterface == null) {
                ComUtil.outputDebug("SiriusxmDiagnosticInterface null : Retry cnt=" + mRetryCnt);
                //リトライタイマー開始
                retrySXMCommands();
                return;
            }

            SignalQualityInfo signalQualityInfo;
            try {
                signalQualityInfo = siriusxmDiagnosticInterface.getSignalQualityParams();
                if(signalQualityInfo == null) {
                     ComUtil.outputDebug("signalQualityInfo null : Retry cnt=" + mRetryCnt);
                    //リトライタイマー開始
                    retrySXMCommands();
                    return;
                }
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getSignalQualityParams() failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Signal Strength
            //    ・データ取得←→SiriusXMService
            //      int SignalQualityInfo.getSignalStrength()
            int signalStrength = signalQualityInfo.getSignalStrength();
            ComUtil.outputDebug("SignalStrength:0x" + Integer.toHexString(signalStrength));
            //    ・[取得値 = No Signal(0x00)]
            //    ・[取得値 = Very Weak Signal(0x01)]
            //    ・[取得値 = Weak Signal(0x02)]
            //    ・[取得値 = Marginal Signal(0x03)]
            //    ・[取得値 = Good Signal(0x04)]
            //       ・PR応答(Data[0])設定
            //         ※取得値を変換なく設定
            //    ・[その他]
            //       ・NR(0x22)設定で終了
            switch (signalStrength) {
                case DIAG_SIGNAL_STRENGTH_NO_SIGNAL:
                case DIAG_SIGNAL_STRENGTH_VERY_WEAK_SIGNAL:
                case DIAG_SIGNAL_STRENGTH_WEAK_SIGNAL:
                case DIAG_SIGNAL_STRENGTH_MARGINAL_SIGNAL:
                case DIAG_SIGNAL_STRENGTH_GOOD_SIGNAL:
                    resData.add((byte)signalStrength);
                    break;
                default:
                    ComUtil.outputDebug("SignalStrength Invalid");
                    //NR(0x22)応答設定 → 0x00（No Signal)を設定して処理を継続する。
                    //result = false;
                    //break PROCESSBLOCK;
                    signalStrength = DIAG_SIGNAL_STRENGTH_NO_SIGNAL;
                    resData.add((byte)signalStrength);
                    break;
            }

            //  ・Tuner Status
            //    ・データ取得←→SiriusXMService
            //      int SignalQualityInfo.getTunerStatus()
            int tunerStatus = signalQualityInfo.getTunerStatus();
            ComUtil.outputDebug("TunerStatus:0x" + Integer.toHexString(tunerStatus));
            //    ・PR応答(Data[1])設定
            //       ※取得値の下位1Byteをフィルタし設定
            //【特記事項】
            //※下位Byteフィルタについて
            //  その他の上位データは評価しない
            byteArray = ComUtil.byteFromInt(tunerStatus);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・ENSA Lock Status
            //    ・データ取得←→SiriusXMService
            //      int SignalQualityInfo.getEnsaLockStatus()
            int ensaLockStatus = signalQualityInfo.getEnsaLockStatus();
            ComUtil.outputDebug("EnsaLockStatus:0x" + Integer.toHexString(ensaLockStatus));
            //    ・PR応答(Data[2])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(ensaLockStatus);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・ENSB Lock Status
            //    ・データ取得←→SiriusXMService
            //      int SignalQualityInfo.getEnsbLockStatus()
            int ensbLockStatus = signalQualityInfo.getEnsbLockStatus();
            ComUtil.outputDebug("EnsbLockStatus:0x" + Integer.toHexString(ensbLockStatus));
            //    ・PR応答(Data[3])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(ensbLockStatus);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・BER S1
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getBerS1()
            double berS1 = signalQualityInfo.getBerS1();
            ComUtil.outputDebug(String.format(Locale.US,"BerS1:%.2f", berS1));
            tempInt = (int)berS1;
            ComUtil.outputDebug("(int)BerS1:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[4][5])設定
            //       ※取得値の下位2Byteをフィルタし設定
            //【特記事項】
            //※下位Byteフィルタについて
            //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
            //※下位2Byteフィルタ設定のエンディアンについて
            // (例)Byte位置：0-1, 取得値:0x12345678の場合
            //      Data[0]:0x56, Data[1]:0x78
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・BER S2
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getBerS2()
            double berS2 = signalQualityInfo.getBerS2();
            ComUtil.outputDebug(String.format(Locale.US,"BerS2:%.2f", berS2));
            tempInt = (int)berS2;
            ComUtil.outputDebug("(int)BerS2:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[6][7])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・BER T
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getBerT()
            double berT = signalQualityInfo.getBerT();
            ComUtil.outputDebug(String.format(Locale.US,"BerT:%.2f", berT));
            tempInt = (int)berT;
            ComUtil.outputDebug("(int)BerT:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[8][9])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・C/N S1A
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getCn1a()
            double cn1A = signalQualityInfo.getCn1A();
            ComUtil.outputDebug(String.format(Locale.US,"Cn1A:%.2f", cn1A));
            tempInt = (int)cn1A;
            ComUtil.outputDebug("(int)Cn1A:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[10])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・C/N S1B
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getCn1b()
            double cn1B = signalQualityInfo.getCn1B();
            ComUtil.outputDebug(String.format(Locale.US,"Cn1B:%.2f", cn1B));
            tempInt = (int)cn1B;
            ComUtil.outputDebug("(int)Cn1B:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[11])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・C/N S2A
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getCn2a()
            double cn2A = signalQualityInfo.getCn2A();
            ComUtil.outputDebug(String.format(Locale.US,"Cn2A:%.2f", cn2A));
            tempInt = (int)cn2A;
            ComUtil.outputDebug("(int)Cn2A:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[12])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・C/N S2B
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getCn2b()
            double cn2B = signalQualityInfo.getCn2B();
            ComUtil.outputDebug(String.format(Locale.US,"Cn2B:%.2f", cn2B));
            tempInt = (int)cn2B;
            ComUtil.outputDebug("(int)Cn2B:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[13])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・RSErrs Words
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getRsw()
            double rsw = signalQualityInfo.getRsw();
            ComUtil.outputDebug(String.format(Locale.US,"Rsw:%.2f", rsw));
            tempInt = (int)rsw;
            ComUtil.outputDebug("(int)Rsw:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[14][15])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・RSErrs Sat Symbol
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getRss()
            double rss = signalQualityInfo.getRss();
            ComUtil.outputDebug(String.format(Locale.US,"Rss:%.2f", rss));
            tempInt = (int)rss;
            ComUtil.outputDebug("(int)Rss:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[16][17])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・RSErrs Terr Symbol
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getRst()
            double rst = signalQualityInfo.getRst();
            ComUtil.outputDebug(String.format(Locale.US,"Rst:%.2f", rst));
            tempInt = (int)rst;
            ComUtil.outputDebug("(int)Rst:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[18][19])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・Tuner Carrier Freq Offset
            //    ・データ取得←→SiriusXMService
            //      int SignalQualityInfo.getTf()
            int tf = signalQualityInfo.getTf();
            // 戻り値の範囲が[-32768 ～ 32767]であるため、最低値(-32768)を0としてPR応答する。（PR応答値範囲 : 0 - 65535)
            tf = tf + DIAG_SIGNAL_BASE_ZERO;
            ComUtil.outputDebug("Tf:0x" + Integer.toHexString(tf));
            //    ・PR応答(Data[20][21])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tf);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・RSSI
            //    ・データ取得←→SiriusXMService
            //      int SignalQualityInfo.getRssi()
            int rssi = signalQualityInfo.getRssi();
            // 戻り値の範囲が[-32768 ～ 32767]であるため、最低値(-32768)を0としてPR応答する。（PR応答値範囲 : 0 - 65535)
            rssi = rssi + DIAG_SIGNAL_BASE_ZERO;
            ComUtil.outputDebug("Rssi:0x" + Integer.toHexString(rssi));
            //    ・PR応答(Data[22][23])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(rssi);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);
        }

        if (!result) {
            //・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //・PR応答設定
            mComInfo.setSendCmdPr(resData);
        }
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);    //コマンド終了処理
    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Overlay Signal Quality Diagnostics($22 2842)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_222842() {
        boolean result;
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        int tempInt; //int型データテンポラリ領域
        byte[] byteArray; //byte配列

        PROCESSBLOCK:
        {
            if (mRetryCnt >= DIAG_222842_RETRY_MAX) {        //リトライ最大回数越え
                ComUtil.outputDebug("ERROR RetryOver");
                initTimer();                                            //タイマ初期化
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            result = checkSdarsPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・オブジェクト取得(Overlay信号品質パラメータ)←→SiriusXMService
            //  SignalQualityInfo = ISiriusxmDiagnosticInterface.getOverlaySignalQualityParams()
            ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                    mComResidentDataInfo.getSiriusxmDiagnosticInterface();
            if (siriusxmDiagnosticInterface == null) {
                ComUtil.outputDebug("SiriusxmDiagnosticInterface null : Retry cnt=" + mRetryCnt);
                //リトライタイマー開始
                retrySXMCommands();
                return;
            }

            SignalQualityInfo signalQualityInfo;
            try {
                signalQualityInfo = siriusxmDiagnosticInterface.getOverlaySignalQualityParams();
                if(signalQualityInfo == null) {
                     ComUtil.outputDebug("signalQualityInfo null : Retry cnt=" + mRetryCnt);
                    //リトライタイマー開始
                    retrySXMCommands();
                    return;
                }
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getOverlaySignalQualityParams() failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Receiver State
            //    ・データ取得←→SiriusXMService
            //      int SignalQualityInfo.getReceiverState()
            //【特記事項】
            //※下位Byteフィルタについて
            //  その他の上位データは評価しない
            int receiverState = signalQualityInfo.getReceiverState();
            ComUtil.outputDebug("ReceiverState:0x" + Integer.toHexString(receiverState));
            //    ・PR応答(Data[0])設定
            //       ※取得値の下位1Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(receiverState);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・OBER S1A
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getOberS1A()
            //【特記事項】
            //※下位Byteフィルタについて
            //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
            //※下位2Byteフィルタ設定のエンディアンについて
            // (例)Byte位置：0-1, 取得値:0x12345678の場合
            //      Data[0]:0x56, Data[1]:0x78
            double oberS1A = signalQualityInfo.getOberS1A();
            ComUtil.outputDebug(String.format(Locale.US,"OberS1A:%.2f", oberS1A));
            tempInt = (int)oberS1A;
            ComUtil.outputDebug("(int)OberS1A:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[1][2])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・OBER S2A
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getOberS2A()
            double oberS2A = signalQualityInfo.getOberS2A();
            ComUtil.outputDebug(String.format(Locale.US,"OberS2A:%.2f", oberS2A));
            tempInt = (int)oberS2A;
            ComUtil.outputDebug("(int)OberS2A:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[3][4])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・OBER TA
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getOberTA()
            double oberTa = signalQualityInfo.getOberTA();
            ComUtil.outputDebug(String.format(Locale.US,"OberTA:%.2f", oberTa));
            tempInt = (int)oberTa;
            ComUtil.outputDebug("(int)OberTA:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[5][6])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・OBER S1B
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getOberS1B()
            double oberS1B = signalQualityInfo.getOberS1B();
            ComUtil.outputDebug(String.format(Locale.US,"OberS1B:%.2f", oberS1B));
            tempInt = (int)oberS1B;
            ComUtil.outputDebug("(int)OberS1B:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[7][8])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・OBER S2B
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getOberS2B()
            double oberS2B = signalQualityInfo.getOberS2B();
            ComUtil.outputDebug(String.format(Locale.US,"OberS2B:%.2f", oberS2B));
            tempInt = (int)oberS2B;
            ComUtil.outputDebug("(int)OberS2B:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[9][10])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・OBER TB
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getOberTB()
            double oberTb = signalQualityInfo.getOberTB();
            ComUtil.outputDebug(String.format(Locale.US,"OberTB:%.2f", oberTb));
            tempInt = (int)oberTb;
            ComUtil.outputDebug("(int)OberTB:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[11][12])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・TWER Pipe 0A
            //    ・データ取得←→SiriusXMService
            //     double SignalQualityInfo.getTurboWordErrorRate0A()
            double turboWordErrorRate0A = signalQualityInfo.getTurboWordErrorRate0A();
            ComUtil.outputDebug(String.format(Locale.US,"TurboWordErrorRate0A:%.2f", turboWordErrorRate0A));
            tempInt = (int)turboWordErrorRate0A;
            ComUtil.outputDebug("(int)TurboWordErrorRate0A:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[13][14])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・TWER Pipe 1A
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getTurboWordErrorRate1A()
            double turboWordErrorRate1A = signalQualityInfo.getTurboWordErrorRate1A();
            ComUtil.outputDebug(String.format(Locale.US,"TurboWordErrorRate1A:%.2f", turboWordErrorRate1A));
            tempInt = (int)turboWordErrorRate1A;
            ComUtil.outputDebug("(int)TurboWordErrorRate1A:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[15][16])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・TWER Pipe 2A
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getTurboWordErrorRate2A()
            double turboWordErrorRate2A = signalQualityInfo.getTurboWordErrorRate2A();
            ComUtil.outputDebug(String.format(Locale.US,"TurboWordErrorRate2A:%.2f", turboWordErrorRate2A));
            tempInt = (int)turboWordErrorRate2A;
            ComUtil.outputDebug("(int)TurboWordErrorRate2A:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[17][18])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・TWER Pipe 0B
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getTurboWordErrorRate0B()
            double turboWordErrorRate0B = signalQualityInfo.getTurboWordErrorRate0B();
            ComUtil.outputDebug(String.format(Locale.US,"TurboWordErrorRate0B:%.2f", turboWordErrorRate0B));
            tempInt = (int)turboWordErrorRate0B;
            ComUtil.outputDebug("(int)TurboWordErrorRate0B:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[19][20])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・TWER Pipe 1B
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getTurboWordErrorRate1B()
            double turboWordErrorRate1B = signalQualityInfo.getTurboWordErrorRate1B();
            ComUtil.outputDebug(String.format(Locale.US,"TurboWordErrorRate1B:%.2f", turboWordErrorRate1B));
            tempInt = (int)turboWordErrorRate1B;
            ComUtil.outputDebug("(int)TurboWordErrorRate1B:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[21][22])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);

            //  ・TWER Pipe 2B
            //    ・データ取得←→SiriusXMService
            //      double SignalQualityInfo.getTurboWordErrorRate2B()
            double turboWordErrorRate2B = signalQualityInfo.getTurboWordErrorRate2B();
            ComUtil.outputDebug(String.format(Locale.US,"TurboWordErrorRate2B:%.2f", turboWordErrorRate2B));
            tempInt = (int)turboWordErrorRate2B;
            ComUtil.outputDebug("(int)TurboWordErrorRate2B:0x" + Integer.toHexString(tempInt)
                    + "(" + tempInt + ")");
            //    ・PR応答(Data[23][24])設定
            //       ※取得値の下位2Byteをフィルタし設定
            byteArray = ComUtil.byteFromInt(tempInt);
            resData.add(byteArray[byteArray.length - 2]);
            resData.add(byteArray[byteArray.length - 1]);
        }

        if (!result) {
            //・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //・PR応答設定
            mComInfo.setSendCmdPr(resData);
        }
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);    //コマンド終了処理
    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Module Version($22 2843)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_222843() {
        boolean result;
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        PROCESSBLOCK:
        {
            if (mRetryCnt >= DIAG_222843_RETRY_MAX) {        //リトライ最大回数越え
                ComUtil.outputDebug("ERROR RetryOver");
                initTimer();                                            //タイマ初期化
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            result = checkSdarsPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・オブジェクト取得(モジュールバージョン情報)←→SiriusXMService
            //  ModuleVersionInfo = ISiriusxmDiagnosticInterface.getModuleVersionInfo()
            ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                    mComResidentDataInfo.getSiriusxmDiagnosticInterface();
            if (siriusxmDiagnosticInterface == null) {
                ComUtil.outputDebug("SiriusxmDiagnosticInterface null : Retry cnt=" + mRetryCnt);
                //リトライタイマー開始
                retrySXMCommands();
                return;
            }

            ModuleVersionInfo moduleVersionInfo;
            try {
                moduleVersionInfo = siriusxmDiagnosticInterface.getModuleVersionInfo();
                if(moduleVersionInfo == null) {
                     ComUtil.outputDebug("moduleVersionInfo null : Retry cnt=" + mRetryCnt);
                    //リトライタイマー開始
                    retrySXMCommands();
                    return;
                }
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getModuleVersionInfo() failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・複数要素文字列取得
            //  ・TypeID取得←→SiriusXMService
            //    String ModuleVersionInfo.getModTypeId()
            //  ・HwRev取得←→SiriusXMService
            //    String ModuleVersionInfo.getModHwRev()
            //  ・SwRev取得←→SiriusXMService
            //    String ModuleVersionInfo.getModSwRev()
            //  ・SxiRev取得←→SiriusXMService
            //    String ModuleVersionInfo.getSxiRev()
            //  ・BbRev取得←→SiriusXMService
            //    String ModuleVersionInfo.getBbRev()
            //  ・HdecRev取得←→SiriusXMService
            //    String ModuleVersionInfo.getHdecRev()
            //  ・RfRev取得←→SiriusXMService
            //    String ModuleVersionInfo.getRfRev()

            //・複数要素文字列分割
            //  ※取得した全複数要素文字列について実施する。
            //  ・TypeID
            //  ・HwRev
            //  ・SwRev
            //  ・SxiRev
            //  ・BbRev
            //  ・HdecRev
            //  ・RfRev
            //      ・フォーマットチェック
            //        ・[全体文字数 < 5 or 14 < 全体文字数] ※5について: "."2文字 + 各要素最低1文字(計3文字)
            //        ・["0"(0x30)～"9"(0x39)), "."(0x2E) 以外を含む場合]
            //        ・["."(0x2E)の数 != 2]
            //            ・NR(0x22)設定で終了
            //
            //      ・要素設定
            //        ・3要素に文字列分割
            //        ・要素サイズチェック
            //          ※全要素実施する。
            //          ・[要素文字数 <= 0 or 4 < 要素文字数]
            //            ・NR(0x22)設定で終了
            //        ・数値(Hex)変換
            //          文字列を数値(Hex)変換
            //          ※全要素実施する。
            //
            //【特記事項】
            //※複数要素文字列の取得値とPR応答設定内容の例
            //  (例）Module Type ID
            //      取得値TypeID = "0.10.255"の場合
            //      ・Data[0]："0"を抽出し、0x00を設定
            //      ・Data[1]："10"を抽出し、0x0Aを設定
            //      ・Data[2]："255"を抽出し、0xFFを設定

            //  ・Module Type ID A
            //  ・Module Type ID B
            //  ・Module Type ID C
            //      TypeIDの各要素を設定する。
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[0] = TypeID -> 要素1
            //        Data[1] = TypeID -> 要素2
            //        Data[2] = TypeID -> 要素3
            String modTypeId = moduleVersionInfo.getModTypeId();
            ComUtil.outputDebug("ModTypeId:" + modTypeId);
            result = setSiriusStrToPrAns(modTypeId, resData);
            if (!result) {
                ComUtil.outputDebug("setSiriusStrToPrAns()[TypeID] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Module HW Rev A
            //  ・Module HW Rev B
            //  ・Module HW Rev C
            //      HwRevの各要素を設定する。
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[3] = HwRev -> 要素1
            //        Data[4] = HwRev -> 要素2
            //        Data[5] = HwRev -> 要素3
            String modHwRev = moduleVersionInfo.getModHwRev();
            ComUtil.outputDebug("ModHwRev:" + modHwRev);
            result = setSiriusStrToPrAns(modHwRev, resData);
            if (!result) {
                ComUtil.outputDebug("setSiriusStrToPrAns()[HwRev] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Mod SW Rev Major
            //  ・Mod SW Rev Minor
            //  ・Mod SW Rev Inc
            //      SwRevの各要素を設定する。
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[6] = SwRev -> 要素1
            //        Data[7] = SwRev -> 要素2
            //        Data[8] = SwRev -> 要素3
            String modSwRev = moduleVersionInfo.getModSwRev();
            ComUtil.outputDebug("ModSwRev:" + modSwRev);
            result = setSiriusStrToPrAns(modSwRev, resData);
            if (!result) {
                ComUtil.outputDebug("setSiriusStrToPrAns()[SwRev] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・SXI Rev Major
            //  ・SXI Rev Minor
            //  ・SXI Rev Inc
            //      SxiRevの各要素を設定する。
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[9] = SxiRev -> 要素1
            //        Data[10] = SxiRev -> 要素2
            //        Data[11] = SxiRev -> 要素3
            String sxiRev = moduleVersionInfo.getSxiRev();
            ComUtil.outputDebug("SxiRev:" + sxiRev);
            result = setSiriusStrToPrAns(sxiRev, resData);
            if (!result) {
                ComUtil.outputDebug("setSiriusStrToPrAns()[SxiRev] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・BB Rev Major
            //  ・BB Rev Minor
            //  ・BB Rev Inc
            //      BbRevの各要素を設定する。
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[12] = BbRev -> 要素1
            //        Data[13] = BbRev -> 要素2
            //        Data[14] = BbRev -> 要素3
            String bbRev = moduleVersionInfo.getBbRev();
            ComUtil.outputDebug("BbRev:" + bbRev);
            result = setSiriusStrToPrAns(bbRev, resData);
            if (!result) {
                ComUtil.outputDebug("setSiriusStrToPrAns()[BbRev] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・HDEC Rev Major
            //  ・HDEC Rev Minor
            //  ・HDEC Rev Inc
            //      HdecRevの各要素を設定する。
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[15] = HdecRev -> 要素1
            //        Data[16] = HdecRev -> 要素2
            //        Data[17] = HdecRev -> 要素3
            String hdecRev = moduleVersionInfo.getHdecRev();
            ComUtil.outputDebug("HdecRev:" + hdecRev);
            result = setSiriusStrToPrAns(hdecRev, resData);
            if (!result) {
                ComUtil.outputDebug("setSiriusStrToPrAns()[HdecRev] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・RF Rev Major
            //  ・RF Rev Minor
            //  ・RF Rev Inc
            //      RfRevの各要素を設定する。
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[18] = RfRev -> 要素1
            //        Data[19] = RfRev -> 要素2
            //        Data[20] = RfRev -> 要素3
            String rfRev = moduleVersionInfo.getRfRev();
            ComUtil.outputDebug("RfRev:" + rfRev);
            result = setSiriusStrToPrAns(rfRev, resData);
            if (!result) {
                ComUtil.outputDebug("setSiriusStrToPrAns()[RfRev] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Capability
            //      ・PR応答設定
            //        Data[21]～[24]:All 0x00埋め
                
            int Capability     = 0;
            CapabilityInfo capaInfo = moduleVersionInfo.getCapability();
            if(capaInfo == null){
                ComUtil.outputDebug("CapabilityInfo is NULL.");
            }else{
                if( moduleVersionInfo.getCapability().getIr() ){    // bit0: InstantReplay
                    Capability += 1;
                }
                    
                if( moduleVersionInfo.getCapability().getRecording() ){    // bit1: Audio Recoeding
                    Capability += 2;
                }
                
                if( moduleVersionInfo.getCapability().getExtended() ){    // bit2: ExtendedChannels
                    Capability += 4;
                }

                if( moduleVersionInfo.getCapability().getSlave() ){    // bit3: Slave
                    Capability += 8;
                }

                if( moduleVersionInfo.getCapability().getAdvIr() ){    // bit4: Advanced IR Available
                    Capability += 16;
                }
                    
                if( moduleVersionInfo.getCapability().getExpSmartFavs() ){    // bit5: ExpandedSmartFavs
                    Capability += 32;
                }

                if( moduleVersionInfo.getCapability().getIpAuth() ){    // bit6: IP Authentication
                    Capability += 64;
                }

                if( moduleVersionInfo.getCapability().getMref() ){    // bit7: Mref Mode
                    Capability += 128;
                }
            }
                
            // 応答値に設定
            resData.add((byte) (Capability >> 24));
            resData.add((byte) (Capability >> 16));
            resData.add((byte) (Capability >> 8));
            resData.add((byte) Capability);

        }

        if (!result) {
            //・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //・PR応答設定
            mComInfo.setSendCmdPr(resData);
        }
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);    //コマンド終了処理
    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Subscription Status($22 2844)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings({"UnusedAssignment", "UnnecessaryBreak"}) //初期化の明示化
    private void func_222844() {
        boolean result;
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        byte[] byteArray; //byte配列

        PROCESSBLOCK:
        {
            if (mRetryCnt >= DIAG_222844_RETRY_MAX) {        //リトライ最大回数越え
                ComUtil.outputDebug("ERROR RetryOver");
                initTimer();                                            //タイマ初期化
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            result = checkSdarsPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //・オブジェクト取得(配信情報)←→SiriusXMService
            //  SubscriptionInfo = ISiriusxmDiagnosticInterface.getSubscriptionInfo()
            ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                    mComResidentDataInfo.getSiriusxmDiagnosticInterface();
            if (siriusxmDiagnosticInterface == null) {
                ComUtil.outputDebug("SiriusxmDiagnosticInterface null : Retry cnt=" + mRetryCnt);
                //リトライタイマー開始
                retrySXMCommands();
                return;
            }

            SubscriptionInfo subscriptionInfo;
            try {
                subscriptionInfo = siriusxmDiagnosticInterface.getSubscriptionInfo();
                if(subscriptionInfo == null) {
                     ComUtil.outputDebug("subscriptionInfo null : Retry cnt=" + mRetryCnt);
                    //リトライタイマー開始
                    retrySXMCommands();
                    return;
                }
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getSubscriptionInfo() failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Satellite Subscription ID
            //    ・データ取得←→SiriusXMService
            //      String SubscriptionInfo.getSatelliteSubscriptionId()
            String satelliteSubscriptionId = subscriptionInfo.getSatelliteSubscriptionId();
            ComUtil.outputDebug("SatelliteSubscriptionId:" + satelliteSubscriptionId);
            //    ・取得値データ変換(String→ASCII配列)
            //      ・[変換不可]
            //        ・NR(0x22)設定で終了
            //    ・変換後データサイズチェック
            //      ・[PR応答サイズ(8byte) < 変換後データ(ASCII配列)サイズ]
            //        ・NR(0x22)設定で終了
            //      ・[PR応答サイズ(8byte) > 変換後データ(ASCII配列)サイズ]
            //        ・不足分を0x20で埋める。
            //    ・PR応答設定
            //        Data[0]～[7]:変換後データ(ASCII配列)
            result = setStringToPrAnsAsAscii(
                    satelliteSubscriptionId,
                    DIAG_PRANS_SIZE_SATELLITE_SUBSCRIPTION_ID,
                    resData);
            if (!result) {
                ComUtil.outputDebug("setStringToPrAnsAsAscii()[Satellite Subscription ID] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Subscription Status
            //    ・データ取得←→SiriusXMService
            //      String SubscriptionInfo.getSubscriptionStatus()
            String subscriptionStatus = subscriptionInfo.getSubscriptionStatus();
            if(subscriptionStatus == null){
                ComUtil.outputDebug("SubscriptionStatus:null. Set Error");
                subscriptionStatus = DIAG_SUBSCRIPTION_STATUS_ERROR;
            } else {
                ComUtil.outputDebug("SubscriptionStatus:" + subscriptionStatus);
            }
            //    ・PR応答設定
            //      ※固定文字列で比較し各設定を行う。
            //
            //      ・[取得値 = "NotSubscribed"]
            //      ・[取得値 = "Error"]
            //         ・PR応答(Data[8]):0x00設定
            //      ・[取得値 = "Subscribed"]
            //      ・[取得値 = "SubscribedDataServicesWithNoAudio"]
            //         ・PR応答(Data[8]):0x01設定
            //      ・[取得値 = "SuspendAlert"]
            //      ・[取得値 = "SuspendAlertDataServicesWithNoAudio"]
            //         ・PR応答(Data[8]):0x02設定
            //      ・[取得値 = "Suspended"]
            //         ・PR応答(Data[8]):0x03設定
            //      ・[その他]
            //         ・PR応答(Data[8]):0x00設定
            switch (subscriptionStatus) {
                case DIAG_SUBSCRIPTION_STATUS_NOT_SUBSCRIBED:
                case DIAG_SUBSCRIPTION_STATUS_ERROR:
                    resData.add(DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_NOT_SUBSCRIBED);
                    break;
                case DIAG_SUBSCRIPTION_STATUS_SUBSCRIBED:
                case DIAG_SUBSCRIPTION_STATUS_SUBSCRIBED_WNA:
                    resData.add(DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_SUBSCRIBED);
                    break;
                case DIAG_SUBSCRIPTION_STATUS_SUSPEND_ALERT:
                case DIAG_SUBSCRIPTION_STATUS_SUSPEND_ALERT_WNA:
                    resData.add(DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_SUSPEND_ALERT);
                    break;
                case DIAG_SUBSCRIPTION_STATUS_SUSPENDED:
                    resData.add(DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_SUSPENDED);
                    break;
                default:
                    ComUtil.outputDebug("SubscriptionStatus Invalid");
                    //NR(0x22)応答設定 → 0x00(NotSubScribed)を設定して処理を継続する。
                    //result = false;
                    //break PROCESSBLOCK;
                    resData.add(DIAG_PRANS_VALUE_SUBSCRIPTION_STATUS_NOT_SUBSCRIBED);
                    break;
            }

            //  ・Reason Code
            //    ・データ取得←→SiriusXMService
            //      int SubscriptionInfo.getReasonCode()
            int reasonCode = subscriptionInfo.getReasonCode();
            ComUtil.outputDebug("ReasonCode:0x" + Integer.toHexString(reasonCode));
            //    ・PR応答(Data[9])設定
            //       ※取得値の下位1Byteをフィルタし設定
            //※下位Byteフィルタについて
            //  その他の上位データは評価しない
            //  double型のものは小数点切り捨て(intキャスト)後にフィルタする。
            byteArray = ComUtil.byteFromInt(reasonCode);
            resData.add(byteArray[byteArray.length - 1]);

            //・複数要素文字列取得
            //  ・SuspendDate取得←→SiriusXMService
            //    String SubscriptionInfo.getSuspendDate()
            String suspendDate = subscriptionInfo.getSuspendDate();
            ComUtil.outputDebug("SuspendDate:" + suspendDate);
            // ・複数要素文字列分割
            //  ・SuspendDate
            //      ・フォーマットチェック
            //        ・[全体文字数 < 5 or 14 < 全体文字数] ※5について: "."2文字 + 各要素最低1文字(計3文字)
            //        ・["0"(0x30)～"9"(0x39)), "."(0x2E) 以外を含む場合]
            //        ・["."(0x2E)の数 != 2]
            //            ・NR(0x22)設定で終了
            //
            //      ・要素設定
            //        ・3要素に文字列分割
            //        ・要素サイズチェック
            //          ※全要素実施する。
            //          ・[要素文字数 <= 0 or 4 < 要素文字数]
            //            ・NR(0x22)設定で終了
            //        ・数値(Hex)変換
            //          文字列を数値(Hex)変換
            //          ※全要素実施する。
            //
            //  ・Suspend Day
            //  ・Suspend Month
            //  ・Suspend Year
            //      SuspendDateの各要素を設定する。
            //      ・Suspend Year変換
            //        ・要素3から10を引く
            //          SuspendDate -> 要素3 = SuspendDate -> 要素3 - 10
            //
            //      ・格納可否チェック
            //        ※全要素実施する。
            //        ・[要素の値 < 0 or 255 < 要素の値]
            //            ・NR(0x22)設定で終了
            //      ・PR応答設定
            //        Data[10] = SuspendDate -> 要素1
            //        Data[11] = SuspendDate -> 要素2
            //        Data[12] = SuspendDate -> 要素3
            //
            //【特記事項】
            //※複数要素文字列の取得値とPR応答設定内容の例
            //  (例）SuspendDate ※Suspend Year特殊
            //      取得値SuspendDate = "0.10.29"の場合
            //      ・Suspend Day(Data[10])  ："0"を抽出し、0x00を設定
            //      ・Suspend Month(Data[11])："10"を抽出し、0x0Aを設定
            //      ・Suspend Year(Data[12]) ："29"を抽出し、10を引いた値の0x13(10進19)を設定。但し、10以下の場合は引かない。
            result = setSuspendDateToPrAns(suspendDate, resData);
            if (!result) {
                ComUtil.outputDebug("setSuspendDateToPrAns() failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Reason Text
            //    ・データ取得←→SiriusXMService
            //      String SubscriptionInfo.getReasonText()
            String reasonText = subscriptionInfo.getReasonText();
            ComUtil.outputDebug("ReasonText:" + reasonText);
            //    ・取得値データ変換(String→ASCII配列)
            //      ・[変換不可]
            //        ・NR(0x22)設定で終了
            //    ・変換後データサイズチェック
            //      ・[PR応答サイズ(64byte) < 変換後データ(ASCII配列)サイズ]
            //        ・NR(0x22)設定で終了
            //      ・[PR応答サイズ(64byte) > 変換後データ(ASCII配列)サイズ]
            //        ・不足分を0x20で埋める。
            //    ・PR応答設定
            //        Data[13]～[76]:変換後データ(ASCII配列)
            result = setStringToPrAnsAsAscii(
                    reasonText,
                    DIAG_PRANS_SIZE_REASON_TEXT,
                    resData);
            if (!result) {
                ComUtil.outputDebug("setStringToPrAnsAsAscii()[Reason Text] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }

            //  ・Phone Number
            //    ・データ取得←→SiriusXMService
            //      String SubscriptionInfo.getPhoneNum()
            String phoneNum = subscriptionInfo.getPhoneNum();
            ComUtil.outputDebug("PhoneNum:" + phoneNum);
            //    ・取得値データ変換(String→ASCII配列)
            //      ・[変換不可]
            //        ・NR(0x22)設定で終了
            //    ・変換後データサイズチェック
            //      ・[PR応答サイズ(10byte) < 変換後データ(ASCII配列)サイズ]
            //        ・NR(0x22)設定で終了
            //      ・[PR応答サイズ(10byte) > 変換後データ(ASCII配列)サイズ]
            //        ・不足分を0x20で埋める。
            //    ・PR応答設定
            //        Data[77]～[86]:変換後データ(ASCII配列)
            result = setStringToPrAnsAsAscii(
                    phoneNum,
                    DIAG_PRANS_SIZE_PHONE_NUM,
                    resData);
            if (!result) {
                ComUtil.outputDebug("setStringToPrAnsAsAscii()[Phone Number] failed");
                //NR(0x22)応答設定
                result = false;
                break PROCESSBLOCK;
            }
        }

        if (!result) {
            //・NR(0x22)設定
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //・PR応答設定
            mComInfo.setSendCmdPr(resData);
        }
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Seek Status Tuner DAB($2F 500F 03)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2f500f03() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F500F03_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F500F03]
            //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
            //  ・[戻り値=ERR_FAILED]
            //    ・NR(0x22)設定で終了
            //  ・[value = 0(Absent)]
            //    ・NR(0x22)設定で終了
            boolean result;
            result = checkDabPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_DAB_PRESENCE getByte failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            //・AudioSource取得要求→AudioModeManager
            //  void AudioModeManager.getInstance().requestLastAudio(
            //                      AudioModeManager.Callback<java.lang.Integer> callback)
            boolean requestResult = true;
            //noinspection unchecked
            AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());

            //noinspection ConstantConditions
            if (requestResult) {
                //    ・[送信成功時]
                //        ・応答タイマー開始(10秒)
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {
                //    ・[送信失敗時]
                //        ・リトライタイマー開始(1秒)
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Seek Status Tuner DAB($2F 500F 03) - AudioSource
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2f500f03_AudioSource() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F500F03_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F500F03]
            //    付加データAudioSourceIdにより以下の処理を行う
            ComUtil.outputDebug("AudioSource value:" + mComDataInfo.getResponse().mValue);
            switch (mComDataInfo.getResponse().mValue) {
                case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                    ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
                    int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値

                    //初期化
                    cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

                    //Diag受信コマンド情報取得
                    mComInfo.getRecieveCmd(cmdInfo);

                    ComUtil.outputDebug("CmdParam value:" + (cmdInfo.mData.get(0) & 0xFF));
                    switch (cmdInfo.mData.get(0) & 0xFF) {
                        case DIAG_2F500F03_PARAM_NOTSET:
                            //    ・[DAB]
                            //        ・[要求付加パラメータ == [0x00] Not Set]
                            //          ・Seekのストップ
                            //            IRadioServiceInterface.requestStopSeek()
                            try {
                                ret = mComResidentDataInfo.getRadioServiceInterface().requestStopSeek();
                            } catch (RemoteException e) {
                                e.printStackTrace();
                                ComUtil.outputDebug("ERROR requestStopSeek");
                                ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //失敗を設定
                            }
                            ComUtil.outputDebug("requestStopSeek result:" + ret);
                            if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                                //            ・[送信成功時]
                                //                ・応答タイマー開始(10秒)
                                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                            } else {                    //送信失敗
                                //            ・[送信失敗時]
                                //                ・リトライタイマー開始(1秒)
                                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                                mRetryCnt++;
                            }
                            break;
                        case DIAG_2F500F03_PARAM_SET:
                            //        ・[要求付加パラメータ == [0x01] Set]
                            //          ・Seek要求
                            //            IRadioServiceInterface.requestSeek
                            //              (band=BAND_DAB, tunerType=TUNER_TYPE_MAIN, direction=DIRECTION_UP)
                            try {
                                ret = mComResidentDataInfo.getRadioServiceInterface().requestSeek(
                                        RadioConstants.Band.BAND_DAB,
                                        RadioConstants.TunerType.TUNER_TYPE_MAIN,
                                        RadioConstants.Direction.DIRECTION_UP);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                                ComUtil.outputDebug("ERROR requestSeek");
                                ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //失敗を設定
                            }
                            ComUtil.outputDebug("requestSeek result:" + ret);
                            if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                                //            ・[送信成功時]
                                //                ・応答タイマー開始(10秒)
                                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                            } else {                    //送信失敗
                                //            ・[送信失敗時]
                                //                ・リトライタイマー開始(1秒)
                                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                                mRetryCnt++;
                            }
                            break;
                        default:
                            //        ・[要求付加パラメータ == 上記以外]
                            //          ・NR(0x31)設定で終了
                            ComUtil.outputDebug("ERROR invalid CmdParam");

                            //NR(0x31)送信
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31); //データ設定
                            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                            initTimer(); //タイマ初期化
                            break;
                    }
                    break;
                default:
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    ComUtil.outputDebug("ERROR invalid AudioSource");

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer(); //タイマ初期化
                    break;
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化

        }
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Return Control - Seek Status Tuner DAB($2F 500F 00)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2f500f00() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F500F00_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F500F00]
            //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
            //  ・[戻り値=ERR_FAILED]
            //    ・NR(0x22)設定で終了
            //  ・[value = 0(Absent)]
            //    ・NR(0x22)設定で終了
            boolean result;
            result = checkDabPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_DAB_PRESENCE getByte failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            //・AudioSource取得要求→AudioModeManager
            //  void AudioModeManager.getInstance().requestLastAudio(AudioModeManager.
            //                                              Callback<java.lang.Integer> callback)
            boolean requestResult = true;
            //noinspection unchecked
            AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());

            //noinspection ConstantConditions
            if (requestResult) {
                //    ・[送信成功時]
                //        ・応答タイマー開始(10秒)
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {
                //    ・[送信失敗時]
                //        ・リトライタイマー開始(1秒)
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Return Control - Seek Status Tuner DAB($2F 500F 00) - AudioSource
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2f500f00_AudioSource() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F500F00_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F500F00]
            //    付加データAudioSourceIdにより以下の処理を行う
            ComUtil.outputDebug("AudioSource value:" + mComDataInfo.getResponse().mValue);
            switch (mComDataInfo.getResponse().mValue) {
                case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                    //    ・[DAB]
                    int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値
                    //        ・Seekのキャンセル
                    //          IRadioServiceInterface.requestCancelSeek()
                    try {
                        ret = mComResidentDataInfo.getRadioServiceInterface().requestCancelSeek();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("ERROR requestCancelSeek");
                        ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //失敗を設定
                    }
                    ComUtil.outputDebug("requestCancelSeek result:" + ret);
                    if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                        //          ・[送信成功時]
                        //              ・応答タイマー開始(10秒)
                        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                    } else {                    //送信失敗
                        //          ・[送信失敗時]
                        //              ・リトライタイマー開始(1秒)
                        mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                        mRetryCnt++;
                    }
                    break;
                default:
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    ComUtil.outputDebug("ERROR invalid AudioSource");

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer(); //タイマ初期化
                    break;
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化

        }
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Frequency Step Selection Tuner DAB($2F 5012 03)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_2f501203() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F501203_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F501203]
            //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
            //  ・[戻り値=ERR_FAILED]
            //    ・NR(0x22)設定で終了
            //  ・[value = 0(Absent)]
            //    ・NR(0x22)設定で終了
            boolean result;
            result = checkDabPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_DAB_PRESENCE getByte failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            //・AudioSource取得要求→AudioModeManager
            //  void AudioModeManager.getInstance().requestLastAudio(AudioModeManager.
            //                                          Callback<java.lang.Integer> callback)
            boolean requestResult = true;
            //noinspection unchecked
            AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());

            //noinspection ConstantConditions
            if (requestResult) {
                //    ・[送信成功時]
                //        ・応答タイマー開始(10秒)
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {
                //    ・[送信失敗時]
                //        ・リトライタイマー開始(1秒)
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }

    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Frequency Step Selection Tuner DAB($2F 5012 03) - AudioSource
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2f501203_AudioSource() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F501203_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F501203]
            //    付加データAudioSourceIdにより以下の処理を行う
            ComUtil.outputDebug("AudioSource value:" + mComDataInfo.getResponse().mValue);
            switch (mComDataInfo.getResponse().mValue) {
                case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                    //    ・[DAB]

                    ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
                    //初期化
                    cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
                    //Diag受信コマンド情報取得
                    mComInfo.getRecieveCmd(cmdInfo);

                    byte[] bandParam = new byte[DIAG_BAND_PARAM_SIZE]; //Band lll
                    int i; //ループカウンタ
                    int cnt; //文字カウント
                    boolean chk = false;
                    cnt = 0; //初期化
                    for (i = 0; i < DIAG_BAND_PARAM_SIZE; i++) {
                        if (!chk) {
                            //noinspection StatementWithEmptyBody //無処理の明示化
                            if (cmdInfo.mData.get(i) == DIAG_CHANNELLABEL_DEFAULT) {
                                //"0"であれば取得しない(ただし先頭から"0"でない文字が出てくるまで)
                            } else {
                                bandParam[cnt] = cmdInfo.mData.get(i);
                                cnt++;
                                chk = true; //"0"チェックをしないようにする
                            }
                        } else {
                            bandParam[cnt] = cmdInfo.mData.get(i);
                            cnt++;
                        }
                    }
                    ComUtil.outputDebug("Band lll Param:");
                    ComUtil.outputDebugHexDump(bandParam, bandParam.length);

                    //文字列に設定
                    String strBand = new String(bandParam, 0, cnt);
                    ComUtil.outputDebug("Band lll:" + strBand);

                    //        ・周波数取得←→RadioService
                    //          IRadioServiceInterface.getConvertedChannelLabelToFrequency(
                    //                                  ChannelLabel = コマンド付加データ(Band lll(ChannelLabel)))
                    //          ※APIの引数に設定するラベル文字列は先頭が"0"の文字列に関しては
                    //                                              "0"を削除して二桁の文字列を設定する
                    int frequency;
                    try {
                        frequency = mComResidentDataInfo.getRadioServiceInterface()
                                .getConvertedChannelLabelToFrequency(RadioConstants.Band.BAND_DAB, strBand);
                    } catch (RemoteException | IllegalArgumentException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("ERROR getConvertedChannelLabelToFrequency:" + strBand);

                        //NR(0x22)送信
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                        initTimer(); //タイマ初期化
                        break;
                    }

                    //        ・周波数選局要求→RadioService
                    //          IRadioServiceInterface.requestTuneFrequency
                    //                  (band=BAND_DAB, tunerType=TUNER_TYPE_MAIN, frequency=変換した値)
                    int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値
                    try {
                        ret = mComResidentDataInfo.getRadioServiceInterface().requestTuneFrequency(
                                RadioConstants.Band.BAND_DAB,
                                RadioConstants.TunerType.TUNER_TYPE_MAIN,
                                frequency);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("Error requestTuneFrequency");
                        ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値
                    }

                    ComUtil.outputDebug("requestTuneFrequency result:" + ret);
                    if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                        //          ・[送信成功時]
                        //              ・応答タイマー開始(10秒)
                        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                    } else {                    //送信失敗
                        //          ・[送信失敗時]
                        //              ・リトライタイマー開始(1秒)
                        mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                        mRetryCnt++;
                    }
                    break;
                default:
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    ComUtil.outputDebug("ERROR invalid AudioSource");

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer(); //タイマ初期化
                    break;
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化

        }
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Return Control - Frequency Step Selection Tuner DAB($2F 5012 00)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_2f501200() {

        boolean result;
        result = checkDabPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_DAB_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        //[実行中コマンド種別=$2F501200]
        //  ・PR応答設定
        mComInfo.setSendCmdPr(resInfo);
        //コマンド終了処理実施
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Frequency Step Selection Tuner FM2 ($2F 5011 03)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_2f501103() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F501103_RETRY_MAX) { //リトライ最大回数以内
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[実行中コマンド種別=$2F501103]
            //・範囲チェック(Frequency step selection control option 範囲:0～205(0x00～0xCD))
            int param;
            param = cmdInfo.mData.get(0) & 0xFF;
            ComUtil.outputDebug("Diag Cmd Param:" + param);

            if ((DIAG_FREQUENCT_STE_PARAM_MIN <= param) && (param <= DIAG_FREQUENCT_STE_PARAM_MAX)) {

                //    ・[範囲内]
                //        ・VehicleConfig取得(PROXI_FM2_PRESENCE)←→VehicleConfigManager
                //          VehicleConfigManager.getInstance().getByte(key="PROXI_FM2_PRESENCE", Byte& value)
                //          ・[戻り値=ERR_FAILED]
                //            ・NR(0x22)設定で終了
                //          ・[value = 0(Absent)]
                //            ・NR(0x22)設定で終了
                boolean result;
                result = checkFm2Presence();
                if (!result) {
                    ComUtil.outputDebug("PROXI_FM2_PRESENCE getByte failed");
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    return;
                }

                //        ・AudioSource取得要求→AudioModeManager
                //          void AudioModeManager.getInstance().requestLastAudio(
                //                  AudioModeManager.Callback<java.lang.Integer> callback)
                boolean requestResult = true;
                //noinspection unchecked
                AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());

                //noinspection ConstantConditions
                if (requestResult) {
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    //応答待ちタイマー開始
                    mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                } else {
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //リトライタイマー開始
                    mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                    mRetryCnt++;
                }
            } else {
                //    ・[範囲外]
                //        ・NR(0x31)応答設定
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }

    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Frequency Step Selection Tuner FM2 ($2F 5011 03) - AudioSource
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private void func_2f501103_AudioSource() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F501103_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F501103]
            //    付加データAudioSourceIdにより以下の処理を行う
            ComUtil.outputDebug("AudioSource value:" + mComDataInfo.getResponse().mValue);
            switch (mComDataInfo.getResponse().mValue) {
                case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
                    //    ・[FM]
                    ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
                    //初期化
                    cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
                    //Diag受信コマンド情報取得
                    mComInfo.getRecieveCmd(cmdInfo);

                    int param;
                    param = cmdInfo.mData.get(0) & 0xFF;

                    //        ・ステップto周波数変換(CurrentBand)←→RadioService
                    //            ComResidentDataInfo.getRadioServiceInterface().getConvertedStepToFrequency(
                    //                band = BAND_FM,
                    //                Step = 要求Diagコマンドデータ(Frequency step selection control option)
                    //            )
                    //            ※同期型で戻り値でfrequencyが返ってくる
                    int frequency;
                    try {
                        frequency = mComResidentDataInfo.getRadioServiceInterface().getConvertedStepToFrequency(
                                RadioConstants.Band.BAND_FM, param);
                    } catch (RemoteException | IllegalArgumentException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("Error getConvertedStepToFrequency:" + param);
                        //NR(0x22)送信
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                        initTimer(); //タイマ初期化
                        break;
                    }
                    ComUtil.outputDebug("getConvertedStepToFrequency Result:" + frequency);
                    //        ・周波数設定要求→RadioService
                    //            ComResidentDataInfo.getRadioServiceInterface().requestTuneFrequency(
                    //                band  = BAND_FM,
                    //                tunerType = TUNER_TYPE_SUB,
                    //                frequency = 上記ステップto周波数変換で取得した値)
                    //            )
                    int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値
                    try {
                        ret = mComResidentDataInfo.getRadioServiceInterface().requestTuneFrequency(
                                RadioConstants.Band.BAND_FM, RadioConstants.TunerType.TUNER_TYPE_SUB, frequency);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("Error requestTuneFrequency");
                        ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED;
                    }

                    ComUtil.outputDebug("requestTuneFrequency result:" + ret);
                    if (ret == RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS) {  //送信成功
                        //            ・[送信成功時]
                        //                ・応答タイマー開始(10秒)
                        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                    } else {                    //送信失敗
                        //            ・[送信失敗時]
                        //                ・リトライタイマー開始(1秒)
                        mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                        mRetryCnt++;
                    }
                    break;
                default:
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    ComUtil.outputDebug("ERROR invalid AudioSource");

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    initTimer(); //タイマ初期化
                    break;
            }

        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化

        }
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Cotrol - SDAR Station Selection ($2F 500C 03) - AudioSource
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_2f500c03_AudioSource() {
        List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
        ComDiagCmdInfo.DiagCmdInfo cmdInfo; //Diag受信コマンド情報
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //初期化
        mComInfo.getRecieveCmd(cmdInfo); //Diag受信コマンド情報取得
        int tuneToChannelResult; //tuneToChannel戻り値
        long channelNumber = 0;

        //初期化
        resInfo.clear();

        ComUtil.outputDebug("AudioSource value:" + mComDataInfo.getResponse().mValue);

        //[実行中コマンド種別=$2F500C03]
        //    ・[AudioSourceId != SDARS]
        //        ・NR(0x22)設定で終了
        if (mComDataInfo.getResponse().mValue != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS) {
            ComUtil.outputDebug("AudioSourceId != SDARS");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //    ・Station切替要求←→SiriusXMService
        //        int IsiriusxmDiagnosticInterface::tuneToChannel(long channelNumber = 要求付加データ)
        //        ※要求付加データを未評価 & 変換なくそのままパラメータに設定
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                channelNumber = cmdInfo.mData.get(0) & 0xFF;
                tuneToChannelResult = siriusxmDiagnosticInterface.tuneToChannel(channelNumber);
                ComUtil.outputDebug("tuneToChannel(" + channelNumber + ")"
                        + " result:" + tuneToChannelResult);
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("tuneToChannel() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        //    ・[戻り値 != SiriusxmConstants.ApiResult.RESULT_SUCCESS(1)]
        //      ・NR(0x22)設定で終了
        if (tuneToChannelResult != SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
            ComUtil.outputDebug("tuneToChannelResult failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //    ・応答Diagコマンド設定
        //      要求付加データのchannelNumberを加工なくPR応答に設定
        resInfo.add(cmdInfo.mData.get(0));
        mComInfo.setSendCmdPr(resInfo);

        //コマンド終了処理実施
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Package Indication Validate ($22 2846)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_222846() {
        //[実行中コマンド種別=$222846]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・Pellet取得要求→SiriusXMService
        //  IsiriusxmDiagnosticInterface::getPackageIndicationValidate()
        //  ※送信失敗検知不可のI/F(リトライ不要)
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                siriusxmDiagnosticInterface.getPackageIndicationValidate();
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getPackageIndicationValidate() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        //  ・応答タイマー開始(10秒)
        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Package Indication Query ($22 2847)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_222847() {
        //[実行中コマンド種別=$222847]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・Pellet取得要求→SiriusXMService
        //  IsiriusxmDiagnosticInterface::getPackageIndicationValidate()
        //  ※送信失敗検知不可のI/F(リトライ不要)
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                siriusxmDiagnosticInterface.getPackageIndicationValidate();
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getPackageIndicationValidate() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        //  ・応答タイマー開始(10秒)
        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
    }

    // -------------------------------------------------------------------------
    /*!
        Write - X65 Package Indication Query ($2E 2847)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/10/19      K.Matsuo
    */
    private void func_2E2847(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$2E2847]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        int     sxmResult = 0;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //SXMService設定値取得
        byte pkgIndication;
        pkgIndication = cmdInfo.mData.get(0);
        
        ComUtil.outputDebug("Specified pkgIndication = " + pkgIndication);

        //・PackageIndicationQuery設定要求→SiriusXMService
        //  IsiriusxmDiagnosticInterface::setPackageIndicationQuery()
        //  ※送信失敗検知不可のI/F(リトライ不要)
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                sxmResult = siriusxmDiagnosticInterface.setPackageIndicationQuery(pkgIndication);
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("setPackageIndicationQuery() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        ComUtil.outputDebug("sxmResult = " + sxmResult);

        if(sxmResult != 1){
            // SXMServiceで失敗となったのでNR応答
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }
        
        //PR応答付加データ設定
        List<Byte> resData = new ArrayList<>();    //PR応答付加データ
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
        
        return;

    }

    // -------------------------------------------------------------------------
    /*!
        Read - X65 Package Indication Select ($22 2848)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_222848() {
        //[実行中コマンド種別=$222848]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・Pellet取得要求→SiriusXMService
        //  IsiriusxmDiagnosticInterface::getPackageIndicationValidate()
        //  ※送信失敗検知不可のI/F(リトライ不要)
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                siriusxmDiagnosticInterface.getPackageIndicationValidate();
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getPackageIndicationValidate() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        //  ・応答タイマー開始(10秒)
        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - X65 MPFA Select Routine ($31 01 0309)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_31010309() {
        List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
        ComDiagCmdInfo.DiagCmdInfo cmdInfo; //Diag受信コマンド情報
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //初期化
        mComInfo.getRecieveCmd(cmdInfo); //Diag受信コマンド情報取得

        //初期化
        resInfo.clear();

        //[実行中コマンド種別=$31010309]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・SelectRoutine開始要求←→SiriusXMService
        //  void IsiriusxmDiagnosticInterface::selectRoutine(int packageIndex = 要求付加データ)
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                siriusxmDiagnosticInterface.selectRoutine(cmdInfo.mData.get(0));
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("selectRoutine() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }
        //・共有情報->packageIndexに要求付加データを設定
        mComDataInfo.setPackageIndex(cmdInfo.mData.get(0));

        //・応答Diagコマンド設定
        //    PR応答設定
        mComInfo.setSendCmdPr(resInfo);

        //コマンド終了処理実施
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:RequestResults - X65 MPFA Select Routine ($31 03 0309)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_31030309() {
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・packageIndexチェック
        //  ・[共有情報->packageIndex == -1(未設定)]
        //     ・NR(0x22)設定で終了
        if (mComDataInfo.getPackageIndex() == ComDefine.COM_DIAG_PACKAGEINDEX_NONE) {
            ComUtil.outputDebug("packageIndex check err. packageIndex none");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・SelectRoutine結果取得要求→SiriusXMService
        //  void IsiriusxmDiagnosticInterface::getSelectRoutineWithResult(int packageIndex = 共有情報->packageIndex)
        //  ※送信失敗検知不可のI/F(リトライ不要)
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                siriusxmDiagnosticInterface.getSelectRoutineWithResult(mComDataInfo.getPackageIndex());
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getSelectRoutineWithResult() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        //  ・応答タイマー開始(10秒)
        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - X65 MPFA Validate Routine ($31 01 0307)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_31010307() {
        List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
        ComDiagCmdInfo.DiagCmdInfo cmdInfo; //Diag受信コマンド情報
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //初期化
        mComInfo.getRecieveCmd(cmdInfo); //Diag受信コマンド情報取得

        //初期化
        resInfo.clear();

        //[実行中コマンド種別=$31010307]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・packageIndexチェック
        //  ・[要求付加データ != 共有情報->packageIndex]
        //     ・NR(0x31)設定で終了
        if (cmdInfo.mData.get(0) != mComDataInfo.getPackageIndex()) {
            ComUtil.outputDebug("packageIndex check err."
                    + " DiagCmd AddData:" + cmdInfo.mData.get(0)
                    + " Internal packageIndex:" + mComDataInfo.getPackageIndex());
            //NR(0x31)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・Validate Routine開始要求←→SiriusXMService
        //  void IsiriusxmDiagnosticInterface::validatePackage()
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                siriusxmDiagnosticInterface.validatePackage();
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("validatePackage() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        //・応答Diagコマンド設定
        //    PR応答設定
        mComInfo.setSendCmdPr(resInfo);

        //コマンド終了処理実施
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:RequestResults - X65 MPFA Validate Routine ($31 03 0307)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_31030307() {
        //[実行中コマンド種別=$31030307]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・ValidatePackage結果取得要求→SiriusXMService
        //  void IsiriusxmDiagnosticInterface::getValidatePackageWithResult()
        //  ※送信失敗検知不可のI/F(リトライ不要)
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                siriusxmDiagnosticInterface.getValidatePackageWithResult();
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getValidatePackageWithResult() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        //  ・応答タイマー開始(10秒)
        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Cotrol - SDAR Station Selection ($2F 500C 03)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_2f500c03() {
        DiagCmdExt2.TimerOutTask timeOutTaskAns
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdExt2.TimerOutTask timeOutTaskRetry
                = new DiagCmdExt2.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F500C03_RETRY_MAX) { //リトライ最大回数以内
            //[実行中コマンド種別=$2F500C03]
            //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            boolean result;
            result = checkSdarsPresence();
            if (!result) {
                ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }

            //・AudioSource取得要求→AudioModeManager
            //  void AudioModeManager.getInstance().requestLastAudio
            //     (AudioModeManager.Callback<java.lang.Integer> callback)
            //    ・[送信失敗時]
            //        ・リトライタイマー開始(1秒)
            //    ・[送信成功時]
            //        ・応答タイマー開始(10秒)
            boolean requestResult = true;
            //noinspection unchecked
            AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());
            //noinspection ConstantConditions
            if (!requestResult) {
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            } else {
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            }
        } else {
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer(); //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - SDAR Station Selection ($22 500C)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_22500c() {
        List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
        long sdarChannelNumber; //Current playing channel number

        //初期化
        resInfo.clear();

        //[実行中コマンド種別=$22500C]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        //    ・[value = 0(Absent)]
        //       ・NR(0x22)設定で終了
        boolean result;
        result = checkSdarsPresence();
        if (!result) {
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        }

        //・Station取得要求←→SiriusXMService
        //  long IsiriusxmDiagnosticInterface::getSdarChannelNumber()
        byte[] byteArray; //byte配列
        ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                mComResidentDataInfo.getSiriusxmDiagnosticInterface();
        if (siriusxmDiagnosticInterface == null) {
            ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            return;
        } else {
            try {
                sdarChannelNumber = siriusxmDiagnosticInterface.getSdarChannelNumber();
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("getSdarChannelNumber() failed");
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                return;
            }
        }

        //・応答Diagコマンド設定
        //  取得値SdarChannelNumberを評価なく、下位1ByteフィルタしてPR応答に設定
        byteArray = ComUtil.byteFromLong(sdarChannelNumber);
        resInfo.add(byteArray[byteArray.length - 1]);
        mComInfo.setSendCmdPr(resInfo);

        //コマンド終了処理実施
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_SDARS_PRESENCE/ME_SDARS_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("deprecation")
    private boolean checkSdarsPresence() {
        boolean result; //チェック結果

        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            PROCESSBLOCK:
            {
                //・VehicleConfig取得(ME_SDARS_PRESENCE)←→VehicleConfigManager
                //  VehicleConfigManager.getInstance().getByte(key="ME_SDARS_PRESENCE", Byte& value)
                int ret; //戻り値
                VCByte vcByte = new VCByte(); //取得情報
                ret = VehicleConfigManager.getInstance().getByte("ME_SDARS_PRESENCE", vcByte);
                ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                        + " vcByte=" + vcByte.value);

                //戻り値チェック
                if (ret == VehicleConfigManager.ERR_FAILED) {
                    //  ・[戻り値=ERR_FAILED]
                    ComUtil.outputDebug("getByte error");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //取得値チェック
                if ((vcByte.value == 1) || (vcByte.value == 2)) {
                    //  ・[value = 1(X40) or 2(X28)]
                    ComUtil.outputDebug("getByte value Present");
                    //チェック結果にエラーを設定
                    result = true;
                    break PROCESSBLOCK;
                }

                //チェック結果にエラーを設定
                result = false;
            }
        } else {
            // Atl系
            PROCESSBLOCK:
            {
                //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                int ret; //戻り値
                VCByte vcByte = new VCByte(); //取得情報
                ret = VehicleConfigManager.getInstance().getByte("PROXI_SDARS_PRESENCE", vcByte);
                ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                        + " vcByte=" + vcByte.value);

                //戻り値チェック
                if (ret == VehicleConfigManager.ERR_FAILED) {
                    //  ・[戻り値=ERR_FAILED]
                    ComUtil.outputDebug("getByte error");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //取得値チェック
                if (vcByte.value == DIAG_PROXI_SDARS_PRESENCE_ABSENT) {
                    //  ・[value = 0(Absent)]
                    ComUtil.outputDebug("getByte value absent");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //チェック結果に正常設定
                result = true;
            }
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENTチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("deprecation")
    private boolean checkDabPresence() {
        boolean result; //チェック結果

        PROCESSBLOCK:
        {
             //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
             //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
            int ret; //戻り値
            String keyName = "";
            
            if(mComResidentDataInfo.getVcCanArchiPnet()){
                // PNetの場合
                keyName = "PNET_PROXI_DAB_DMB_PRESENT";
            } else {
                // PNet以外の場合
                keyName = "PROXI_DAB_PRESENCE";
            }
            
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_DAB_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_FM2_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("deprecation")
    private boolean checkFm2Presence() {
        boolean result; //チェック結果

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_FM2_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_FM2_PRESENCE", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte("PROXI_FM2_PRESENCE", vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_FM2_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        Sirius複数要素文字列 ⇒ PR応答設定
        @param          baseData     [in] 複数要素文字列
        @param          dataList     [out] PR応答付加データ
        @return         結果
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private boolean setSiriusStrToPrAns(String baseData, List<Byte> dataList) {
        boolean result; //戻り値
        List<Integer> tempDataList = new ArrayList<>(); //テンポラリリスト

        //初期化
        result = false;

        PROCESSBLOCK:
        {
            //nullチェック
            if (baseData == null) {
                ComUtil.outputDebug("Error baseData is null. continue with 0.0.0");
                //result = false;
                //break PROCESSBLOCK;
                //入力データがNULLの場合、"0.0.0"に置換して処理を継続する。
                baseData = "0.0.0";
            }
            if (dataList == null) {
                ComUtil.outputDebug("Error dataList is null");
                result = false;
                break PROCESSBLOCK;
            }
        
            //空文字チェック
            if(baseData.isEmpty()){
                //入力データが空文字の場合、"0.0.0"に置換して処理を継続する。
                ComUtil.outputDebug("Error baseData is empty. continue with 0.0.0");
                baseData = "0.0.0";
            }

            //Sirius複数要素文字列分割
            result = splitSiriusStr(baseData, tempDataList);
            if (!result) {
                //分割に失敗した場合、以降の処理を実施せず終了
                ComUtil.outputDebug("splitSiriusStr() failed");
                result = false;
                break PROCESSBLOCK;
            }
            //要素数チェック
            if (tempDataList.size() != DIAG_SIRIUS_STR_ELEMENT_NUM) {
                //以降の処理を実施せず終了
                ComUtil.outputDebug("Error baseData element num:" + tempDataList.size());
                result = false;
                break PROCESSBLOCK;
            }

            for (int element : tempDataList) {
                //      ・格納可否チェック
                //        ※全要素実施する。
                //        ・[要素の値 < 0 or 255 < 要素の値]
                //            ・以降の処理を実施せず終了
                if ((element < DIAG_PRANS_MIN_VALUE) || (DIAG_PRANS_MAX_VALUE < element)) {
                    ComUtil.outputDebug("Error element(" + element + ") cannnot be set");
                    result = false;
                    break PROCESSBLOCK;
                }
                //      ・PR応答設定
                dataList.add((byte)element);
            }

            //正常終了
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        SuspendDate ⇒ PR応答設定
        @param          suspendDate     [in] SuspendDate
        @param          dataList     [out] PR応答付加データ
        @return         結果
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private boolean setSuspendDateToPrAns(String suspendDate, List<Byte> dataList) {
        boolean result; //戻り値
        List<Integer> tempDataList = new ArrayList<>(); //テンポラリリスト

        //初期化
        result = false;

        PROCESSBLOCK:
        {
            //nullチェック
            if (suspendDate == null) {
                ComUtil.outputDebug("Error SuspendDate is null. continue with 0.0.0");
                //result = false;
                //break PROCESSBLOCK;
                //入力データがNULLの場合、"0.0.0"に置換して処理を継続する。
                suspendDate = "0.0.0";
            }
            if (dataList == null) {
                ComUtil.outputDebug("Error dataList is null");
                result = false;
                break PROCESSBLOCK;
            }

            //Sirius複数要素文字列分割
            result = splitSiriusStr(suspendDate, tempDataList);
            if (!result) {
                //分割に失敗した場合、以降の処理を実施せず終了
                ComUtil.outputDebug("splitSiriusStr() failed");
                result = false;
                break PROCESSBLOCK;
            }
            //要素数チェック
            if (tempDataList.size() != DIAG_SIRIUS_STR_ELEMENT_NUM) {
                //以降の処理を実施せず終了
                ComUtil.outputDebug("Error SuspendDate element num:" + tempDataList.size());
                result = false;
                break PROCESSBLOCK;
            }

            //Suspend Yearの変換後の値が10より小
            int suspendYear = tempDataList.get(DIAG_SIRIUS_STR_ELEMENT_NUM - 1);
            if (suspendYear < DIAG_SUSPEND_YEAR_OFFSET_VALUE) {
                //・ログを残して処理を継続する。
                ComUtil.outputDebug("Error Suspend Year is under " + DIAG_SUSPEND_YEAR_OFFSET_VALUE + ", suspendYear = " + suspendYear);
            } else {
                //      ・Suspend Year変換
                //        ・要素3から10を引く
                //          SuspendDate -> 要素3 = SuspendDate -> 要素3 - 10
                suspendYear = suspendYear - DIAG_SUSPEND_YEAR_OFFSET_VALUE;
                tempDataList.set((DIAG_SIRIUS_STR_ELEMENT_NUM - 1), suspendYear);
            }

            for (int element : tempDataList) {
                //      ・格納可否チェック
                //        ※全要素実施する。
                //        ・[要素の値 < 0 or 255 < 要素の値]
                //            ・以降の処理を実施せず終了
                if ((element < DIAG_PRANS_MIN_VALUE) || (DIAG_PRANS_MAX_VALUE < element)) {
                    ComUtil.outputDebug("Error element(" + element + ") cannnot be set");
                    result = false;
                    break PROCESSBLOCK;
                }
                //      ・PR応答設定
                dataList.add((byte)element);
            }

            //正常終了
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        Sirius複数要素文字列分割
        @param          str     [in] 複数要素文字列
        @param          dataList     [out] 分割した要素のリスト（3要素固定）
        @return         結果
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private static boolean splitSiriusStr(String str, List<Integer> dataList) {
        boolean result; //戻り値

        //初期化
        //noinspection UnusedAssignment //初期化の明示化
        result = false; //戻り値

        PROCESSBLOCK:
        {
            //nullチェック
            if (str == null) {
                //コール元でNullの場合"0.0.0"を設定しているため、ここは通らない
                ComUtil.outputDebug("Error str is null");
                result = false;
                break PROCESSBLOCK;
            }
            if (dataList == null) {
                ComUtil.outputDebug("Error dataList is null");
                result = false;
                break PROCESSBLOCK;
            }

            ComUtil.outputDebug("----- Split String :" + str);

            //◇処理内容
            //  ・フォーマットチェック
            //    ・[全体文字数 < 5 or 14 < 全体文字数]
            if ((str.length() < DIAG_SIRIUS_STR_LEN_MIN) || (DIAG_SIRIUS_STR_LEN_MAX < str.length())) {
                ComUtil.outputDebug("Error str length:" + str.length());
                result = false;
                break PROCESSBLOCK;
            }

            int i; //ループカウンタ
            int separatorNum; //"."(0x2E)の数

            // 初期化
            separatorNum = 0;

            for (i = 0; i < str.length(); i++) {
                //1文字取り出し
                String subStr = String.valueOf(str.charAt(i));

                //    ・["0"(0x30)～"9"(0x39), "."(0x2E) 以外を含む場合]
                //"0"(0x30)～"9"(0x39)チェック
                if (!ComUtil.isNumber(subStr)) {
                    //"0"(0x30)～"9"(0x39)ではない
                    //"."(0x2E)チェック
                    if (!subStr.matches(Pattern.quote(DIAG_SIRIUS_STR_SEPARATOR))) {
                        //"."(0x2E)ではない
                        //        ・falseリターンで終了
                        ComUtil.outputDebug("Error Illegal string[" + i + "]:" + subStr);
                        result = false;
                        break PROCESSBLOCK;
                    } else {
                        //"."(0x2E)である
                        //"."(0x2E)の数をカウント
                        separatorNum++;
                    }
                }
            }

            //"."(0x2E)の数チェック
            if (separatorNum != DIAG_SIRIUS_STR_SEPARATOR_CNT_MAX) {
                //    ・["."(0x2E)の数 != 2]
                //        ・falseリターンで終了
                ComUtil.outputDebug("Error separator num:" + separatorNum);
                result = false;
                break PROCESSBLOCK;
            }

            //  ・要素設定
            //    ・3要素に文字列分割
            //("."区切り)
            String[] splitStr = str.split(Pattern.quote(DIAG_SIRIUS_STR_SEPARATOR));

            //要素数チェック
            if (splitStr.length != DIAG_SIRIUS_STR_ELEMENT_NUM) {
                ComUtil.outputDebug("Error element num:" + splitStr.length);
                result = false;
                break PROCESSBLOCK;
            }

            //初期化
            dataList.clear(); //要素リスト

            for (i = 0; i < splitStr.length; i++) {
                //    ・要素サイズチェック
                //      ※全要素実施する。
                //      ・[要素文字数 <= 0 or 4 < 要素文字数]
                //        ・falseリターンで終了
                if ((splitStr[i].length() <= DIAG_SIRIUS_STR_ELEMENT_MIN)
                        || (DIAG_SIRIUS_STR_ELEMENT_MAX < splitStr[i].length())) {
                    ComUtil.outputDebug("Error str element size:" + splitStr[i].length());
                    result = false;
                    break PROCESSBLOCK;
                }

                //要素数値変換・設定
                //    ・数値(Hex)変換
                //      文字列を数値(Hex)変換
                //      ※全要素実施する。
                dataList.add(Integer.parseInt(splitStr[i]));
            }

            //正常終了
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        String ⇒ ASCII変換 ⇒ PR応答設定
        @param     baseString    [in]  変換元データ
        @param     prAnsSize    [in]  PR応答サイズ
        @param     dataList    [out]  PR応答付加データ
        @return    設定結果  true:成功 false:失敗
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      Y.Ota
    */
    @SuppressWarnings("UnusedAssignment") //初期化の明示化
    private boolean setStringToPrAnsAsAscii(String baseString, int prAnsSize, List<Byte> dataList) {
        boolean result;
        List<Byte> tempDataList = new ArrayList<>(); //テンポラリリスト

        //初期化
        result = false;

        PROCESSBLOCK:
        {
            //nullチェック
            if (baseString == null) {
                ComUtil.outputDebug("Error baseString is null. continue with space.");
                //result = false;
                //break PROCESSBLOCK;
                // 入力データがNULLの場合、" "に置換して処理を継続する。
                baseString = " ";
            }
            if (dataList == null) {
                ComUtil.outputDebug("Error dataList is null");
                result = false;
                break PROCESSBLOCK;
            }

            //空文字チェック
            if(baseString.isEmpty()){
                //入力データが空文字の場合、" "に置換して処理を継続する。
                ComUtil.outputDebug("Error baseString is empty. continue with space");
                baseString = " ";
            }

            //String ⇒ ASCII変換
            result = ComUtil.getAsciiByteFromString(baseString, tempDataList);
            if (!result) {
                //　・[変換不可]
                //      戻り値にfalseを設定する
                //　　　以降の処理を行わず、処理を終了する
                ComUtil.outputDebug("getAsciiByteFromString() failed. continue with space");
                //NR(0x22)応答設定 → 1つの空白を設定して処理を継続する。
                //result = false;
                //break PROCESSBLOCK;
                tempDataList.add(DIAG_ASCII_SPACE_CODE);
            }

            //・範囲チェック
            //    ・[PR応答サイズ < 変換後データサイズ]
            if (prAnsSize < tempDataList.size()) {
                //      戻り値にfalseを設定する
                //      以降の処理を行わず、処理を終了する → オーバーした部分を削除して処理を継続する。
                ComUtil.outputDebug("Error prAnsSize:" + prAnsSize  + " < tempDataList.size():" + tempDataList.size() + ". continue after removing over array.");
                //result = false;
                //break PROCESSBLOCK;
                int lastNume = tempDataList.size();
                for(int i = prAnsSize; i < lastNume; i++){
                    // リストは一回ずつ減るため、常にPR応答位置のListを指定して余分な部分を削り取る。
                    tempDataList.remove(prAnsSize);
                }
            }

            //    ・[PR応答サイズ > 変換後データサイズ]
            //      不足分を0x20で埋める。
            while (tempDataList.size() < prAnsSize) {
                tempDataList.add(DIAG_ASCII_SPACE_CODE);
            }

            ComUtil.outputDebugHexDump(tempDataList);

            //PR応答付加データにテンポラリリストを追加する
            dataList.addAll(tempDataList);

            //正常終了
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        タイマ初期化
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
            ComUtil.outputDebug("ERROR TIMEOUT SegNo:" + mTimerSeqNo);
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param2 = new ArrayList<>();
            param2.clear();

            //タイムアウト用マトリクス
            matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONTIMEOUT, mTimerSeqNo, param2);
        }
    }
    
    // -------------------------------------------------------------------------
    /*!
        SiriusXMService RetryTimer
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void retrySXMCommands() {
        //SXMCommand Retry用ハンドラータイマー開始(1秒)
        //noinspection Convert2Lambda
        mSXMComRetryTimerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                int param1 = 0;
                List<Byte> param2 = new ArrayList<>();
                
                // リトライ回数カウントアップ
                mRetryCnt++;

                //SXMCommand Retry用ハンドラータイマータイムアウト
                //ComUtil.outputDebug("SXMCommand Retry Timer timeout.");
                matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONTIMEOUT,
                                            ComDefine.COM_DIAG_TIMER_SEQNO_4, param2);
            }
        }, ComDefine.COM_DIAG_TIME_1S);
    }
}
