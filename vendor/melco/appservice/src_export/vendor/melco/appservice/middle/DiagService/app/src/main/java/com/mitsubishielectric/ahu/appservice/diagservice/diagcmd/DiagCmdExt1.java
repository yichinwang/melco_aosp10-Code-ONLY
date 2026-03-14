/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcmd;

import android.os.RemoteException;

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
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

@SuppressWarnings({"FieldCanBeLocal", "ConstantConditions"})
public class DiagCmdExt1 extends StateTransitionMatrix {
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

    //実行中Band
    private int mBand = RadioConstants.Band.BAND_AM;

    //応答待ちタイマー
    private Timer mAnsTimer = null;
    //リトライタイマー
    private Timer mRestryTimer = null;
    //リトライカウンター
    @SuppressWarnings("unused")     //将来拡張用
    private int mRetryCnt = 0;

    //他アプリ送信リトライ最大数
    private static final int            DIAG_221803_RETRY_MAX      =   (20);
    private static final int            DIAG_221806_RETRY_MAX      =   (20);
    private static final int            DIAG_221808_RETRY_MAX      =   (20);
    private static final int            DIAG_2F500803_RETRY_MAX    =   (20);
    private static final int            DIAG_2F500E03_RETRY_MAX    =   (20);
    private static final int            DIAG_2F500800_RETRY_MAX    =   (20);
    private static final int            DIAG_2F500E00_RETRY_MAX    =   (20);

    //Seek status control option定義
    private static final int            SEEK_STATUS_NOT_SET =   (0x00);
    private static final int            SEEK_STATUS_SET     =   (0x01);

    //Step最大値
    private static final int            DIAG_221803_SIGNAL_QUALITY_LIMIT    =   (0x78);
    private static final int            DIAG_221808_SIGNAL_QUALITY_LIMIT    =   (0x78);

    //Step最大値
    private static final int            DIAG_221806_FREQUENCY_LIMIT    =   (0x9999);

    //Authorization定義
    private static final int            DIAG_AUTHORIZATION_NOT_ALLOWED  = (0x00);       //[0x00] Not Allowed
    private static final int            DIAG_AUTHORIZATION_ALLOWED       = (0x01);      //[0x01] Allowed

    //外部音声ソース使用情報取得関連定義値
    //elapsed time取得値上限
    private static final int DIAG_ELAPSED_TIME_MIN_MAX = 983025;
    private static final int DIAG_ELAPSED_TIME_SEC_MAX = DIAG_ELAPSED_TIME_MIN_MAX * 60;
    //elapsed time取得値変換値１
    private static final int DIAG_ELAPSED_TIME_CALC_1 = 60;
    //elapsed time取得値変換値２
    private static final int DIAG_ELAPSED_TIME_CALC_2 = 15;

    //targetIndex初期値
    private static final int DIAG_TARGET_INDEX_DEFAULT = -1;

    //PROXI_FM2_PRESENCE Absent value
    private static final int DIAG_PROXI_FM2_PRESENCE_ABSENT = (0x00);

    //Control - Seek Status(2F500803)
    private static final int DIAG_TUNE_TO_NEXT_CHANNEL_DIRECTION = (0x01);

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final DiagCmdExt1 M_THISINSTANCE = new DiagCmdExt1();

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public static DiagCmdExt1 getInstance() {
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
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT1;
            //・機能開始応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS, param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);
        }
    }

    //機能停止要求(アイドル, 運用中)
    class MtxFuncEndReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT1;
            //・機能停止応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
            //・状態：→System停止中
            setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);
        }
    }

    //機能停止要求(System停止中)
    class MtxFuncEndReqStop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止応答→Core機能
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT1;
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
        }
    }

    //機能再開要求
    class MtxFuncRestartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能再開処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_EXT1;
            //・機能再開応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS,
                                                param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);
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

            //タイマー生成
            mAnsTimer = new Timer();
            mRestryTimer = new Timer();

            //・コマンド開始処理実施
            func_DiagCmdStart();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            switch (cmdInfo.mCmdType) {
                case CMD_222829:
                    //"[実行中コマンド種別=$222829]
                    //・VehicleConfig取得(CompassDisplay)←→VehicleConfigManager
                    //  getByte(key=""PROXI_COMPASS_DISPLAY" or key="PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT", VCByte value)
                    //・VehicleConfig取得(GPS)←→VehicleConfigManager
                    //  getByte(key=""PROXI_GPS_PRESENCE"" or key=""PNET_PROXI_GPS_PRESENCE"", VCByte value)
                    //
                    //・応答Diagコマンド設定
                    //   取得したvalueよりCompassとGPSの該当ビッドを設定してPR応答に設定。
                    //        (例)
                    //          ・Compass/GPS両方が「[0x00] Not Allowed」の場合:    付加データ = 0x00
                    //          ・Compassのみ「[0x01] Allowed」の場合:                      付加データ = 0x01
                    //          ・GPSのみ「[0x01] Allowedd」の場合:                             付加データ = 0x02
                    //          ・Compass/GPS両方が「[0x01] Allowed」の場合:           付加データ = 0x03
                    //
                    func_222829();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2E2829:
                    //"[実行中コマンド種別=$2E2829]
                    //・VehicleConfig設定(CompassDisplay)←→VehicleConfigManager
                    //  setByte(key=""PROXI_COMPASS_DISPLAY" or key="PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT", byte value)
                    //・VehicleConfig設定(GPS)←→VehicleConfigManager
                    //  setByte(key=""PROXI_GPS_PRESENCE"" or key=""PNET_PROXI_GPS_PRESENCE"", byte value)
                    //
                    //    Diagコマンドにて通知された付加データのCompassとGPSの
                    //    該当ビッドにより各APIのvalue([0x00] Not Allowed/[0x01] Allowed)を設定
                    //    (例)
                    //      ・付加データ=0x00の場合
                    //          PROXI_COMPASS_DISPLAY/PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT：[0x00] Not Allowed
                    //          PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE：[0x00] Not Allowed
                    //      ・付加データ=0x01の場合
                    //          PROXI_COMPASS_DISPLAY/PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT：[0x01] Allowed
                    //          PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE：[0x00] Not Allowed
                    //       ・付加データ=0x02の場合
                    //          PROXI_COMPASS_DISPLAY/PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT：[0x00] Not Allowed
                    //          PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE：[0x01] Allowed
                    //       ・付加データ=0x03の場合
                    //          PROXI_COMPASS_DISPLAY/PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT：[0x01] Allowed
                    //          PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE：[0x01] Allowed
                    //
                    //・応答Diagコマンド設定
                    //  PR固定設定
                    //
                    //
                    //"
                    func_2E2829(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222902:
                    //"[実行中コマンド種別=$222902]
                    //・電話情報(TotalNumberOfCalls)取得(同期型)→PhoneService
                    //    int IPhoneService::getTotalNumberOfCalls( void )
                    //
                    //・電話情報(TotalNumberOfContactsDownloaded)取得(同期型)→PhoneService
                    //    int IPhoneService::getTotalNumberOfContactsDownloaded( void )
                    //
                    //・BT Audio再生時間取得(同期型)→PhoneService
                    //    int IMediaDiagInterface::getDeviceElapsedTime(sourceType=BTA(固定設定))
                    //    ・取得値0未満の場合：NR(0x22)設定で終了
                    //    ・取得値丸め：取得値が983025を超える場合、983025に丸める
                    //    ・データ変換：応答値(HEX) = 取得値 / 60 / 15
                    //
                    //・応答Diagコマンド設定
                    //    以下項目について、PhoneServiceからの取得値を加工や範囲チェックなくPR応答に設定する
                    //    2ByteデータはData0:High Data1:Lowで設定する。 ★QA
                    //
                    //    ・[Data0～1] total number of calls : 電話情報(TotalNumberOfCalls)取得値
                    //    ・[Data2～3] total number of PhoneBook entries downloaded:
                    //                                         電話情報(TotalNumberOfContactsDownloaded)取得値
                    //    ・[Data4～5] total elapsed time of Audio Playing : BT Audio再生時間取得値
                    //"
                    func_222902();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_221803:
                    //"[実行中コマンド種別=$221803]
                    //・Band取得←→RadioService
                    //  IRadioServiceInterface.getCurrentBand
                    //
                    //・[Band = BAND_FM]
                    //    ・FM受信品質取得要求→RadioService
                    //      IRadioService.requestGetSignalQualityFm()
                    //      ・[送信失敗時]
                    //          ・リトライタイマー開始(1秒)
                    //      ・[送信成功時]
                    //          ・応答タイマー開始(10秒)
                    //
                    //・[Band = BAND_FM以外]
                    //    ・AM受信品質取得要求→RadioService
                    //      IRadioService.requestGetSignalQualityAm()
                    //      ・[送信失敗時]
                    //          ・リトライタイマー開始(1秒)
                    //      ・[送信成功時]
                    //          ・応答タイマー開始(10秒)
                    //
                    //・「応答Diagコマンドなし(シーケンス継続時)]
                    //    ・実行中Band設定←取得Band
                    //"
                    func_221803();
                    break;
                case CMD_221806:
                    //"[実行中コマンド種別=$221806]
                    //・Band取得←→RadioService
                    //  IRadioServiceInterface.getCurrentBand
                    //・CurrentStation情報取得要求→RadioService
                    //  IRadioService.requestGetCurrentStation()
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    //
                    //・「応答Diagコマンドなし(シーケンス継続時)]
                    //  ・実行中Band設定←取得Band
                    //"
                    func_221806();
                    break;
                case CMD_221808:
                    //[実行中コマンド種別=$221808]
                    //・VehicleConfig取得(PROXI_FM2_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_FM2_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・FM受信品質取得要求→RadioService
                    //    ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityFm(
                    //          RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    func_221808();
                    break;
                case CMD_2F500803:
                case CMD_2F500E03:
                    //"[実行中コマンド種別=$2F500803]
                    //[実行中コマンド種別=$2F500E03]
                    //    Seek status control option(要求Diagコマンド付加データ)により以下の処理実施
                    //    ・[Not Set(0x00)]
                    //    ・[Set(0x01)]
                    //        ・AudioSource取得要求→AudioModeManager
                    //            void AudioModeManager::requestLastAudio(
                    //                           AudioModeManager.Callback<java.lang.Integer> callback)
                    //            ・[送信失敗時]
                    //              ・リトライタイマー開始(1秒)
                    //            ・[送信成功時]
                    //              ・応答タイマー開始(10秒)
                    //    ・[上記以外]
                    //        NR(0x31)応答設定
                    //"
                    func_2F500803_2F500E03();
                    break;
                case CMD_2F500800:
                case CMD_2F500E00:
                    //"[実行中コマンド種別=$2F500800]
                    //[実行中コマンド種別=$2F500E00]
                    //・AudioSource取得要求→AudioModeManager
                    //    void AudioModeManager::requestLastAudio(AudioModeManager.Callback<java.lang.Integer> callback)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    //"
                    func_2F500800_2F500E00();
                    break;
                //case CMD_221808:
                    //"[実行中コマンド種別=$221808]
                    //・VehicleConfig取得(FM2)←→VehicleConfigManager
                    //・[FM2_Presence=Absent]
                    //・・応答Diagコマンド設定
                    //・[FM2_Presence≠Absent]
                    //・・FM受信品質取得要求→RadioService
                    //"
                    //break;
                //case CMD_2218A5:
                    //"[実行中コマンド種別=$2218A5]
                    //・VehicleConfig取得(DAB)←→VehicleConfigManager
                    //・[DAB_Presence=Absent]
                    //・・応答Diagコマンド設定
                    //・[DAB_Presence≠Absent]
                    //・・DAB受信品質取得要求→RadioService
                    //"
                    //break;
                //case CMD_2218A7:
                    //"[実行中コマンド種別=$2218A7]
                    //・VehicleConfig取得(FM2)←→VehicleConfigManager
                    //・[FM2_Presence=Absent]
                    //・・応答Diagコマンド設定
                    //・[FM2_Presence≠Absent]
                    //・・アンテナ接続状態取得要求→RadioService
                    //"
                    //break;
                //case CMD_2218A8:
                    //"[実行中コマンド種別=$2218A8]
                    //・VehicleConfig取得(DAB)←→VehicleConfigManager
                    //・[DAB_Presence=Absent]
                    //・・応答Diagコマンド設定
                    //・[DAB_Presence≠Absent]
                    //・・DABアンテナ接続状態取得要求→RadioService
                    //"
                    //break;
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
                case CMD_2F500803:
                    //[実行中コマンド種別=$2F500803]
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    func_2F500803_AudioSource();
                    break;
                case CMD_2F500E03:
                    //[実行中コマンド種別=$2F500E03]
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    func_2F500E03_AudioSource();
                    break;
                case CMD_2F500800:
                    //[実行中コマンド種別=$2F500800]
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    func_2F500800_AudioSource();
                    break;
                case CMD_2F500E00:
                    //[実行中コマンド種別=$2F500E00]
                    //タイマー停止
                    initTimer();
                    //タイマー生成
                    mAnsTimer = new Timer();
                    mRestryTimer = new Timer();

                    func_2F500E00_AudioSource();
                    break;
                default:
                    break;
            }
        }
    }

    //(外)FM受信品質取得応答
    class MtxOnSignalQualityFm extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ
            int level = 0;

            switch (mRunningDiagCmdType) {
                case CMD_221803:
                    //[実行中コマンド種別=$221803]
                    //タイマー停止
                    initTimer();

                    //[実行中Band=BAND_FM]
                    if (mBand == RadioConstants.Band.BAND_FM) {
                        //受信データ件数確認
                        if (mComDataInfo.getSignalQualityFm().size() > 0) {
                            //受信データあり

                            int targetIndex = DIAG_TARGET_INDEX_DEFAULT; //targetIndex定義
                            int i; //ループカウンタ
                            for (i = 0; i < mComDataInfo.getSignalQualityFm().size(); i++) {
                                //      ・該当リスト抽出(TUNER_TYPE_MAIN)
                                //        全リストの中からTUNER_TYPE_MAINのリストを抽出する。
                                //        最初に見つかったものを対象リストとする。
                                //        TunerTypeはgetTypetuner()で取得。
                                if (mComDataInfo.getSignalQualityFm().get(i).getTypeTuner()
                                                    == RadioConstants.TunerType.TUNER_TYPE_MAIN) {
                                    targetIndex = i;
                                    break;
                                }
                            }

                            if (targetIndex == DIAG_TARGET_INDEX_DEFAULT) {
                                //        ・[該当TunerTypeのリスト無し]
                                //          ・NR(0x22)設定で終了
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                                ComUtil.outputDebug("Error TunerType:TUNER_TYPE_MAIN not found");
                            } else {
                                //Level取得
                                level = mComDataInfo.getSignalQualityFm().get(targetIndex).getLevel();
                                ComUtil.outputDebug("get getSignalQualityFm level = " + level);

                                //範囲チェック(Level 範囲：0～120(0x00～0x78)dBuV)
                                if ((level < 0) || (DIAG_221803_SIGNAL_QUALITY_LIMIT < level)) {
                                    //NG(範囲外)
                                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                                } else {
                                    //OK(範囲内(0～120))
                                    resInfo.add((byte) level);
                                    mComInfo.setSendCmdPr(resInfo);
                                }
                            }
                        } else {
                            //NG(受信データなし)
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                        }
                        //コマンド終了処理実施
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    }
                    break;
                case CMD_221808:
                    //・タイマー停止
                    initTimer();

                    //[実行中コマンド種別=$221808]
                    //受信データ件数確認
                    if (mComDataInfo.getSignalQualityFm().size() > 0) {
                        //受信データあり
                        //  ・[受信した受信品質通知の件数 > 0]

                        int targetIndex = DIAG_TARGET_INDEX_DEFAULT; //targetIndex定義
                        int i; //ループカウンタ
                        for (i = 0; i < mComDataInfo.getSignalQualityFm().size(); i++) {
                            //    ・該当リスト抽出(TUNER_TYPE_SUB)
                            //      全リストの中からTUNER_TYPE_SUBのリストを抽出する。
                            //      最初に見つかったものを対象リストとする。
                            //      TunerTypeはgetTypetuner()で取得。
                            if (mComDataInfo.getSignalQualityFm().get(i).getTypeTuner()
                                    == RadioConstants.TunerType.TUNER_TYPE_SUB) {
                                targetIndex = i;
                                break;
                            }
                        }

                        if (targetIndex == DIAG_TARGET_INDEX_DEFAULT) {
                            //      ・[該当TunerTypeのリスト無し]
                            //        ・NR(0x22)設定で終了
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            ComUtil.outputDebug("Error TunerType:TUNER_TYPE_SUB not found");
                        } else {
                            //  ・応答Diagコマンド設定
                            //     ・Level取得
                            //       付加データqualitysの先頭リストのgetLevel取得
                            //Level取得
                            level = mComDataInfo.getSignalQualityFm().get(targetIndex).getLevel();
                            ComUtil.outputDebug("get getSignalQualityFm level = " + level);

                            //     ・範囲チェック(Level 範囲：0～120(0x00～0x78)dBuV)
                            if ((level < 0) || (DIAG_221808_SIGNAL_QUALITY_LIMIT < level)) {
                                //        [範囲外の場合]
                                //            ・NR(0x22)応答設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            } else {
                                //        [範囲内の場合]
                                //            ・PR(Level)応答設定
                                resInfo.add((byte) level);
                                mComInfo.setSendCmdPr(resInfo);
                            }
                        }
                    } else {
                        //  ・[受信した受信品質通知の件数 <= 0]
                        //    ・NR(0x22)設定で終了
                        ComUtil.outputDebug("getSignalQualityFm size = " + mComDataInfo.getSignalQualityFm().size());
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                    }
                    //  ・コマンド終了処理実施
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);

                    break;
                default:
                    break;
            }
        }
    }

    //(外)AM受信品質取得応答
    class MtxOnSignalQualityAm extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")
        public void func(int param1, List<Byte> param2) {
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ
            int level = 0;

            switch (mRunningDiagCmdType) {
                case CMD_221803:
                    //[実行中コマンド種別=$221803]
                    //タイマー停止
                    initTimer();

                    //[実行中Band=BAND_FM以外]
                    if (mBand != RadioConstants.Band.BAND_FM) {
                        //受信データ件数確認
                        if (mComDataInfo.getSignalQualityAm().size() > 0) {
                            //Level取得
                            level = mComDataInfo.getSignalQualityAm().get(0).getLevel();
                            ComUtil.outputDebug("get getSignalQualityAm level = " + level);

                            //範囲チェック(Level 範囲：0～120(0x00～0x78)dBuV)
                            if ((level < 0) || (DIAG_221803_SIGNAL_QUALITY_LIMIT < level)) {
                                //NG(範囲外)
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            } else {
                                //OK(範囲内(0～120))
                                resInfo.add((byte) level);
                                mComInfo.setSendCmdPr(resInfo);
                            }
                        } else {
                            //NG(受信データなし)
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                        }
                        //コマンド終了処理実施
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    //将来拡張用
    /*
    //(外)DAB受信品質取得応答
    class MtxOnSignalQualityDab extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)CurrentStation情報取得応答
    @SuppressWarnings("UnusedAssignment")
    class MtxOnCurrentStation extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ
            byte[] frequencyArray = new byte[12];      //Frequency格納用配列
            Arrays.fill(frequencyArray, (byte)0x00);   //Frequency格納用配列の初期化
            int i = 0;                                  //ループカウンタ
            int frequency = 0;

            switch (mRunningDiagCmdType) {
                case CMD_221806:
                    //[実行中コマンド種別=$221806]
                    //タイマー停止
                    initTimer();

                    //周波数取得(単位はkHz)
                    frequency = mComDataInfo.getCurrentStation().getFrequency();
                    ComUtil.outputDebug("get getFrequency frequency = " + frequency);

                    switch (mBand) {
                        case RadioConstants.Band.BAND_AM:
                            //[実行中Band = BAND_AM]
                            //周波数範囲チェック
                            if ((frequency < 0) || (DIAG_221806_FREQUENCY_LIMIT < frequency)) {
                                //[NG(0～0x9999(39321kHz)以外)]
                                //NR(0x22)応答設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            } else {
                                //[OK(上記以外)]
                                //PR応答に「data2～3(2byte) :Actual MW Frequency」にデータ設定
                                frequencyArray[2] = (byte)(frequency >> 8);
                                frequencyArray[3] = (byte)frequency;
                                for (i = 0; i < frequencyArray.length; i++) {
                                    resInfo.add(frequencyArray[i]);
                                }
                                mComInfo.setSendCmdPr(resInfo);
                            }
                            break;
                        case RadioConstants.Band.BAND_FM:
                            //[実行中Band = BAND_FM]
                            //周波数変換前に0未満チェックを行っておく
                            //[NG(0～0x9999(39321kHz)以外)]
                            if (frequency < 0) {
                                //0未満
                                //NR(0x22)応答設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            } else {
                                //0以上
                                //周波数変換
                                //0.1MHz単位に変換する
                                frequency = frequency / 100;

                                //周波数範囲チェック
                                if (DIAG_221806_FREQUENCY_LIMIT < frequency) {
                                    //[NG(0～0x9999(39321kHz)以外)]
                                    //NR(0x22)応答設定
                                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                                } else {
                                    //[OK(上記以外)]
                                    //PR応答に「data4～5(2byte) :Actual FM Frequency」にデータ設定
                                    frequencyArray[4] = (byte) (frequency >> 8);
                                    frequencyArray[5] = (byte) frequency;
                                    for (i = 0; i < frequencyArray.length; i++) {
                                        resInfo.add(frequencyArray[i]);
                                    }
                                    mComInfo.setSendCmdPr(resInfo);
                                }
                            }
                            break;
                        case RadioConstants.Band.BAND_DAB:
                            //[実行中Band = BAND_DAB]
                            //周波数をラベルに変換
                            try {
                                String strLabel = mComResidentDataInfo.getRadioServiceInterface()
                                        .getConvertedFrequencyToChannelLabel(RadioConstants.Band.BAND_DAB, frequency);

                                ComUtil.outputDebug("strLabel = [" + strLabel + "]");
                                // 3桁なければ先頭に"0"をつける。
                                strLabel = String.format("%" + 3 + "s", strLabel).replace(" ", "0");
                                if (strLabel.length() > 3) {
                                    // ラベルが4文字以上の場合、先頭3文字に縮める
                                    strLabel = strLabel.substring(0,3);
                                    ComUtil.outputDebug("strLable length is over than 4 bytes."
                                            + " Reduce to 3 bytes [" + strLabel + "]");
                                }
                                // ラベルをASCIIに変換
                                byte[] byteLabel = strLabel.getBytes(StandardCharsets.US_ASCII);
                                // 変換した値をPR応答値として設定
                                for (i = 0; i < byteLabel.length; i++) {
                                    frequencyArray[i + 9] = byteLabel[i];
                                }

                                for (i = 0; i < frequencyArray.length; i++) {
                                    resInfo.add(frequencyArray[i]);
                                }
                                mComInfo.setSendCmdPr(resInfo);
                            } catch (RemoteException | IllegalArgumentException e) {
                                // 変換失敗
                                e.printStackTrace();
                                ComUtil.outputDebug("ERROR getConvertedFrequencyToChannelLabel Failed");
                                //NR(0x22)送信
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            }
                            break;
                        default:
                            //[実行中Band = 上記以外]
                            //PR応答に全data0x00埋めでデータ設定
                            for (i = 0; i < frequencyArray.length; i++) {
                                resInfo.add(frequencyArray[i]);
                            }
                            mComInfo.setSendCmdPr(resInfo);
                            break;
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
    //(外)ラジオ受信時間取得応答
    class MtxOnRadioHistoricalData extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)Diag要求結果通知
    class MtxOnDiagRequestResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;         //Diag受信コマンド情報
            List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
            cmdInfo.clear();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            switch (mComDataInfo.getDiagRequestResult().mTypeRequest) {
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK:
                    //[typeRequest = シーク開始応答 ]
                    switch (mRunningDiagCmdType) {
                        case CMD_2F500803:
                        case CMD_2F500E03:
                            //[実行中コマンド種別=$2F500803]
                            //[実行中コマンド種別=$2F500E03]
                            //タイマー停止
                            initTimer();
                            if (SEEK_STATUS_SET == (cmdInfo.mData.get(0) & 0xFF)) {
                                if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                        == mComDataInfo.getDiagRequestResult().mResult) {
                                    //要求付加データのSeek status control optionを加工なくPR応答に設定
                                    resInfo.add(cmdInfo.mData.get(0));
                                    mComInfo.setSendCmdPr(resInfo);
                                } else {
                                    //NR応答(0x22)設定
                                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                                }
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK:
                    //[typeRequest = シーク停止応答]
                    switch (mRunningDiagCmdType) {
                        case CMD_2F500803:
                        case CMD_2F500E03:
                            //[実行中コマンド種別=$2F500803]
                            //[実行中コマンド種別=$2F500E03]
                            //タイマー停止
                            initTimer();
                            if (SEEK_STATUS_NOT_SET == (cmdInfo.mData.get(0) & 0xFF)) {
                                if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                        == mComDataInfo.getDiagRequestResult().mResult) {
                                    //要求付加データのSeek status control optionを加工なくPR応答に設定
                                    resInfo.add(cmdInfo.mData.get(0));
                                    mComInfo.setSendCmdPr(resInfo);
                                } else {
                                    //NR応答(0x22)設定
                                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                                }
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK:
                    //[typeRequest = シークキャンセル応答]
                    switch (mRunningDiagCmdType) {
                        case CMD_2F500800:
                        case CMD_2F500E00:
                            //[実行中コマンド種別=$2F500800]
                            //[実行中コマンド種別=$2F500E00]
                            //タイマー停止
                            initTimer();
                            if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                                    == mComDataInfo.getDiagRequestResult().mResult) {
                                //PR応答設定
                                mComInfo.setSendCmdPr(resInfo);
                            } else {
                                //NR応答(0x22)設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY:
                    //"[typeRequest = 周波数設定応答]
                    //NOP
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND:
                    //"[typeRequest = バンド変更応答]
                    //NOP
                    break;
                default:
                    //処理なし
                    break;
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
                        case CMD_221803:
                            func_221803();
                            break;
                        case CMD_221806:
                            func_221806();
                            break;
                        case CMD_221808:
                            func_221808();
                            break;
                        case CMD_2F500803:
                        case CMD_2F500E03:
                            func_2F500803_2F500E03();
                            break;
                        case CMD_2F500800:
                        case CMD_2F500E00:
                            func_2F500800_2F500E00();
                            break;
                        default:
                            break;
                    }
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_3:    //リトライインターバル
                    //処理振り分け
                    switch (mRunningDiagCmdType) {
                        case CMD_2F500803:
                            func_2F500803_AudioSource();
                            break;
                        case CMD_2F500E03:
                            func_2F500E03_AudioSource();
                            break;
                        case CMD_2F500800:
                            func_2F500800_AudioSource();
                            break;
                        case CMD_2F500E00:
                            func_2F500E00_AudioSource();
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
    /*  //将来拡張用
    class MtxOnNotifyPellet extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)IndicationCode通知
    /*  //将来拡張用
    class MtxOnNotifyIndicationCode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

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
    private final MtxOnSignalQualityAm mMtxOnSignalQualityAm;
    //private final MtxOnSignalQualityDab mMtxOnSignalQualityDab; //将来拡張用
    private final MtxOnCurrentStation mMtxOnCurrentStation;
    //private final MtxOnRadioHistoricalData mMtxOnRadioHistoricalData;        //将来拡張用
    private final MtxOnDiagRequestResult mMtxOnDiagRequestResult;
    private final MtxOnTimeout mMtxOnTimeout;
    //private final MtxOnHmiCreate mMtxOnHmiCreate;                             //将来拡張用
    //private final MtxOnClickChangeButton1 mMtxOnClickChangeButton1;           //将来拡張用
    //private final MtxOnClickChangeButton2 mMtxOnClickChangeButton2;           //将来拡張用
    //private final MtxOnSatelliteStatusChanged mMtxOnSatelliteStatusChanged; //将来拡張用
    //private final MtxOnNmeaMessage mMtxOnNmeaMessage; //将来拡張用
    //private final MtxOnNotifyPellet mMtxOnNotifyPellet; //将来拡張用
    //private final MtxOnNotifyIndicationCode mMtxOnNotifyIndicationCode; //将来拡張用
    //private final MtxVsmNotifyStatus mMtxVsmNotifyStatus; //将来拡張用
    //private final MtxFotaOnResult mMtxFotaOnResult; //将来拡張用
    private final MtxIll mMtxIll;
    private final MtxNop mMtxNop;

    @SuppressWarnings("unused")
    private MatrixCell[][] mJumpTable;

    @SuppressWarnings("WeakerAccess")
    DiagCmdExt1() {
        mMtxFuncStartReq = new MtxFuncStartReq();
        mMtxFuncEndReq = new MtxFuncEndReq();
        mMtxFuncEndReqStop = new MtxFuncEndReqStop();
        mMtxFuncRestartReq = new MtxFuncRestartReq();
        mMtxDiagCmdOpeInst = new MtxDiagCmdOpeInst();
        mMtxOnResponse = new MtxOnResponse();
        mMtxOnSignalQualityFm = new MtxOnSignalQualityFm();
        mMtxOnSignalQualityAm = new MtxOnSignalQualityAm();
        //mMtxOnSignalQualityDab = new MtxOnSignalQualityDab(); //将来拡張用
        mMtxOnCurrentStation = new MtxOnCurrentStation();
        //mMtxOnRadioHistoricalData = new MtxOnRadioHistoricalData();        //将来拡張用
        mMtxOnDiagRequestResult = new MtxOnDiagRequestResult();
        mMtxOnTimeout = new MtxOnTimeout();
        //mMtxOnHmiCreate = new MtxOnHmiCreate();                           //将来拡張用
        //mMtxOnClickChangeButton1 = new MtxOnClickChangeButton1();         //将来拡張用
        //mMtxOnClickChangeButton2 = new MtxOnClickChangeButton2();         //将来拡張用
        //mMtxOnSatelliteStatusChanged = new MtxOnSatelliteStatusChanged(); //将来拡張用
        //mMtxOnNmeaMessage = new MtxOnNmeaMessage(); //将来拡張用
        //mMtxOnNotifyPellet = new MtxOnNotifyPellet(); //将来拡張用
        //mMtxOnNotifyIndicationCode = new MtxOnNotifyIndicationCode(); //将来拡張用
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
                {mMtxIll, mMtxOnSignalQualityAm, mMtxNop},
                //(外)CurrentStation情報取得応答
                {mMtxIll, mMtxOnCurrentStation, mMtxNop},
                //(外)ラジオ受信時間取得応答
                {mMtxIll, mMtxNop, mMtxNop},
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
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)Pellet通知
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)IndicationCode通知
                {mMtxIll, mMtxNop, mMtxNop},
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
    public boolean matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateCmdExt1Matrix matrixStateId) {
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
        Read - GPS/Compass Bus Status(222829)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222829() {
        int retCode         = 0;                  //設定結果
        VCByte vcByte = new VCByte();             //取得情報

        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT";
        } else {
            // PNet以外の場合
            keyName = "PROXI_COMPASS_DISPLAY";
        }

        //VehicleConfig取得(CompassDisplay)←→VehicleConfigManager
        byte compassDisplay = 0;                  //CompassDisplay
        retCode = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        compassDisplay = vcByte.value;

        //・[value != 「[0x01] Allowed」]
        //  ・value:「[0x00] Not Allowed」に設定
        if (compassDisplay != DIAG_AUTHORIZATION_ALLOWED) {
            ComUtil.outputDebug("compassDisplay changed : " + compassDisplay + " -> [0x00] Not Allowed");
            compassDisplay = DIAG_AUTHORIZATION_NOT_ALLOWED;
        }
        ComUtil.outputDebug("compassDisplay = " + compassDisplay);

        //VehicleConfig取得(GPS)←→VehicleConfigManager
        byte gpsPresence    = 0;                  //GPS
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_GPS_PRESENCE";
        } else {
            // PNet以外の場合
            keyName = "PROXI_GPS_PRESENCE";
        }
        retCode = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        gpsPresence = vcByte.value;

        //・[value != 「[0x01] Allowed」]
        //  ・value:「[0x00] Not Allowed」に設定
        if (gpsPresence != DIAG_AUTHORIZATION_ALLOWED) {
            ComUtil.outputDebug("gpsPresence changed : " + gpsPresence + " -> [0x00] Not Allowed");
            gpsPresence = DIAG_AUTHORIZATION_NOT_ALLOWED;
        }
        ComUtil.outputDebug("gpsPresence = " + gpsPresence);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        //取得したvalueよりCompassとGPSの該当ビットを設定してPR応答に設定。
        resData.add((byte)(compassDisplay | (gpsPresence << 1)));

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Write - GPS/Compass Bus Status(2E2829)
        @param     cmdInfo    Diag Command Information
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_2E2829(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        byte compassDisplay = 0;                   //CompassDisplay
        byte gpsPresence    = 0;                   //GPS
        byte value          = 0;                   //VehicleConfig設定値

        //VehicleConfig設定値取得
        value = cmdInfo.mData.get(0);

        //・付加データ補正
        //  未使用のreserved領域(bit2~7)を0埋めする。
        value = ((byte) (value & 0x03));        //下位2bit(bit0~1)のみ有効にする

        //VehicleConfig設定値判定
        //switch (cmdInfo.mData.get(0)) {
        switch (value) {
            case 0x00:
                compassDisplay = 0;
                gpsPresence    = 0;
                break;
            case 0x01:
                compassDisplay = 1;
                gpsPresence    = 0;
                break;
            case 0x02:
                compassDisplay = 0;
                gpsPresence    = 1;
                break;
            case 0x03:
                compassDisplay = 1;
                gpsPresence    = 1;
                break;
            default:
                //上記以外(デフォルト) ※現状、動作ケースなし
                // PROXI_COMPASS_DISPLAY/PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT：[0x00] Not Allowed
                // PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE：[0x00] Not Allowed
                compassDisplay = 0;
                gpsPresence    = 0;
                break;
        }

        //VehicleConfig設定(CompassDisplay)←→VehicleConfigManager
        int retCode         = 0;                   //設定結果
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT";
        } else {
            // PNet以外の場合
            keyName = "PROXI_COMPASS_DISPLAY";
        }
        retCode = VehicleConfigManager.getInstance().setByte(keyName, compassDisplay);
        ComUtil.outputDebug("compassDisplay = " + compassDisplay + " retCode = " + retCode);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //VehicleConfig設定(GPS)←→VehicleConfigManager
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_GPS_PRESENCE";
        } else {
            // PNet以外の場合
            keyName = "PROXI_GPS_PRESENCE";
        }
        retCode = VehicleConfigManager.getInstance().setByte(keyName, gpsPresence);
        ComUtil.outputDebug("gpsPresence = " + gpsPresence + " retCode = " + retCode);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();    //PR応答付加データ
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Bluetooth Historical Data(222902)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222902() {
        int totalNumCalls = 0;                //電話情報(TotalNumberOfCalls)
        int totalNumContacts = 0;           //電話情報(TotalNumberOfContactsDownloaded)
        int btAudioTotalPlayTime = 0;         //BT Audio再生時間

        //電話情報(TotalNumberOfCalls)取得(同期型)→PhoneService
        try {
            totalNumCalls = mComResidentDataInfo.getPhoneService().getTotalNumberOfCalls();
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //電話情報(TotalNumberOfContactsDownloaded)取得(同期型)→PhoneService
        try {
            totalNumContacts = mComResidentDataInfo.getPhoneService().getTotalNumberOfContactsDownloaded();
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //BT Audio再生時間取得(同期型)→MediaDiagInterface
        //    ・取得値0未満の場合：NR(0x22)設定で終了
        //    ・取得値丸め：取得値が983025を超える場合、983025に丸める
        //    ・データ変換：応答値(HEX) = 取得値 / 60 / 15
        try {
            btAudioTotalPlayTime = mComResidentDataInfo.getMediaDiagInterface()
                    .getDeviceElapsedTime(Constants.SourceType.BTA);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //応答付加データ設定
        //PhoneServiceからの取得値を加工や範囲チェックなくPR応答に設定する
        //2ByteデータはData0:High Data1:Lowで設定する。 ★QA
        List<Byte> resData = new ArrayList<>();    //PR応答付加データ
        resData.clear();

        //・[Data0～1] total number of calls : 電話情報(TotalNumberOfCalls)取得値
        resData.add((byte)((totalNumCalls >> 8) & 0xFF));
        resData.add((byte)(totalNumCalls & 0xFF));

        //・[Data2～3] total number of PhoneBook entries downloaded:
        //                                         電話情報(TotalNumberOfContactsDownloaded)取得値
        resData.add((byte)((totalNumContacts >> 8) & 0xFF));
        resData.add((byte)(totalNumContacts & 0xFF));

        //・[Data4～5] total elapsed time of Audio Playing : BT Audio再生時間取得値
        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("BTA getDeviceElapsedTime value : " + btAudioTotalPlayTime);
        if (btAudioTotalPlayTime < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        //取得値丸め：取得値が983025を超える場合、983025に丸める
        if (DIAG_ELAPSED_TIME_SEC_MAX < btAudioTotalPlayTime) {
            btAudioTotalPlayTime = DIAG_ELAPSED_TIME_SEC_MAX;
        }
        //データ変換：応答値(HEX) = 取得値 / 60 / 15
        btAudioTotalPlayTime = btAudioTotalPlayTime / DIAG_ELAPSED_TIME_CALC_1 / DIAG_ELAPSED_TIME_CALC_2;
        resData.add((byte)((btAudioTotalPlayTime >> 8) & 0xFF));
        resData.add((byte)(btAudioTotalPlayTime & 0xFF));

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Tuner Signal Strength(221803)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_221803() {
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        int ret = RadioConstants.TunerResult.TUNER_RESULT_FAILED; //戻り値
        int band = RadioConstants.Band.BAND_AM;       //放送規格

        if (mComResidentDataInfo.getRadioServiceInterface() != null) {
            //RadioServiceInterfaceあり

            if (mRetryCnt < DIAG_221803_RETRY_MAX) {        //リトライ最大回数以内
                //Band取得←→RadioService
                try {
                    band = mComResidentDataInfo.getRadioServiceInterface().getCurrentBand();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
                ComUtil.outputDebug("get getCurrentBand band = " + band);

                switch (band) {
                    case RadioConstants.Band.BAND_FM:
                        //Band = BAND_FM
                        //FM受信品質取得要求→RadioService
                        try {
                            ret = mComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityFm(
                                    RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;
                    default:
                        //Band = BAND_FM以外
                        //AM受信品質取得要求→RadioService
                        try {
                            ret = mComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityAm(
                                    RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        break;
                }
                if (ret == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {  //送信成功
                    //応答待ちタイマー開始
                    mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                } else {                                                //送信失敗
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
            //・「応答Diagコマンドなし(シーケンス継続時)]
            //・実行中Band設定←取得Band
            mBand = band;
        } else {
            //RadioServiceInterfaceなし
            ComUtil.outputDebug("ERROR RadioServiceInterface is null");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer();                                            //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Current Frequency Settings(221806)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_221806() {
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        int ret = RadioConstants.TunerResult.TUNER_RESULT_FAILED; //戻り値
        int band = RadioConstants.Band.BAND_AM;       //放送規格

        if (mComResidentDataInfo.getRadioServiceInterface() != null) {
            //RadioServiceInterfaceあり
            if (mRetryCnt < DIAG_221806_RETRY_MAX) {        //リトライ最大回数以内
                //Band取得←→RadioService
                try {
                    band = mComResidentDataInfo.getRadioServiceInterface().getCurrentBand();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
                ComUtil.outputDebug("get getCurrentBand band = " + band);

                //CurrentStation情報取得要求→RadioService
                try {
                    ret = mComResidentDataInfo.getRadioServiceInterface().requestGetCurrentStation(
                            RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
                if (ret == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {  //送信成功
                    //応答待ちタイマー開始
                    mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                } else {                                                //送信失敗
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
            //・「応答Diagコマンドなし(シーケンス継続時)]
            //・実行中Band設定←取得Band
            mBand = band;
        } else {
            //RadioServiceInterfaceなし
            ComUtil.outputDebug("ERROR RadioServiceInterface is null");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
            initTimer();                                            //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - FM2 Signal Strength($221808)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_221808() {
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        int ret = RadioConstants.TunerResult.TUNER_RESULT_FAILED; //戻り値

        if (mRetryCnt < DIAG_221808_RETRY_MAX) {        //リトライ最大回数以内

            //[実行中コマンド種別=$221808]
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

            if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                //RadioServiceInterfaceあり

                //・FM受信品質取得要求→RadioService
                //    ComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityFm(
                //          RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO)
                try {
                    ret = mComResidentDataInfo.getRadioServiceInterface().requestGetSignalQualityFm(
                            RadioConstants.DiagMode.DIAG_MODE_DIAG, ComDefine.COM_DIAG_RADIO_SEQNO);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
                //    ・[送信失敗時]
                //        ・リトライタイマー開始(1秒)
                //    ・[送信成功時]
                //        ・応答タイマー開始(10秒)
                if (ret == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {  //送信成功
                    //応答待ちタイマー開始
                    mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
                } else {                                                //送信失敗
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
        Control - Seek Status(2F500803) / Control - Seek Status Tuner AM/FM(2F500E03)
        @param     cmdInfo    Diag Command Information
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500803_2F500E03() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        boolean requestResult = true;

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        if (mRetryCnt < DIAG_2F500803_RETRY_MAX) {        //リトライ最大回数以内
            switch (cmdInfo.mData.get(0)) {
                case 0x00:
                case 0x01:
                    //Seek status control option = Not Set(0x00) or Set(0x01)
                    //AudioSource取得要求→AudioModeManager
                    //noinspection unchecked
                    AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());
                    break;
                default:
                    //NR(0x31)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    return;
            }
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
        Return Control - Seek Status(2F500800) / Return Control - Seek Status Tuner AM/FM(2F500E00)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500800_2F500E00() {
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        boolean requestResult = true;

        if (mRetryCnt < DIAG_2F500800_RETRY_MAX) {        //リトライ最大回数以内
            //AudioSource取得要求→AudioModeManager
            //noinspection unchecked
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
        2F500803 - AudioSource取得応答
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500803_AudioSource() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;         //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値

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
                if (mRetryCnt < DIAG_2F500803_RETRY_MAX) {        //リトライ最大回数以内
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり

                        //Seek status control option(要求Diagコマンドデータ)により以下の処理を行う
                        if (SEEK_STATUS_SET == (cmdInfo.mData.get(0) & 0xFF)) {
                            //[Set(0x01)]
                            //シーク開始要求(CurrentBand)→RadioService
                            try {
                                ret = mComResidentDataInfo.getRadioServiceInterface().requestSeek(
                                        RadioConstants.Band.BAND_CURRENT,
                                        RadioConstants.TunerType.TUNER_TYPE_MAIN,
                                        RadioConstants.Direction.DIRECTION_UP);
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                        } else {
                            //[Not Set(0x00)]
                            //シーク停止要求→RadioService
                            try {
                                ret = mComResidentDataInfo.getRadioServiceInterface().requestStopSeek();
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
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
                List<Byte> resInfo = new ArrayList<>(); //Diagコマンド応答付加データ
                //初期化
                resInfo.clear();

                //・[SDARS]      ※「AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS」 の場合
                if (SEEK_STATUS_SET == (cmdInfo.mData.get(0) & 0xFF)) {
                    //    ・[Set(0x01)]
                    ISiriusxmDiagnosticInterface siriusxmDiagnosticInterface =
                            mComResidentDataInfo.getSiriusxmDiagnosticInterface();
                    if (siriusxmDiagnosticInterface == null) {
                        ComUtil.outputDebug("SiriusxmDiagnosticInterface null");
                        //NR(0x22)応答設定
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                    } else {
                        //       ・次チャンネル切替要求←→SiriusXMService
                        //          IsiriusxmDiagnosticInterface::tuneToNextChannel(int direction = 0x01固定設定)
                        try {
                            int result = siriusxmDiagnosticInterface.tuneToNextChannel(
                                                            DIAG_TUNE_TO_NEXT_CHANNEL_DIRECTION);
                            ComUtil.outputDebug("tuneToNextChannel result:" + result);
                            if (result == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                                //          ・[戻り値 = SiriusxmConstants.ApiResult.RESULT_SUCCESS(1)]
                                //            ・PR応答設定
                                mComInfo.setSendCmdPr(resInfo);
                            } else {
                                //          ・[戻り値 = その他]
                                //            ・NR(0x22)応答設定
                                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            }
                        } catch (RemoteException e) {
                            e.printStackTrace();
                            //NR(0x22)応答設定
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        }
                    }
                } else {
                    //    ・[Not Set(0x00)]
                    //        ・PR応答設定
                    mComInfo.setSendCmdPr(resInfo);
                }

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
        2F500803 - AudioSource取得応答
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500E03_AudioSource() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;         //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
        cmdInfo.clear();

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        switch (mComDataInfo.getResponse().mValue) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
                if (mRetryCnt < DIAG_2F500E03_RETRY_MAX) {        //リトライ最大回数以内
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        //Seek status control option(要求Diagコマンドデータ)により以下の処理を行う
                        if (SEEK_STATUS_SET == (cmdInfo.mData.get(0) & 0xFF)) {
                            //[Set(0x01)]
                            //シーク開始要求(CurrentBand)→RadioService
                            //band = sooceにより設定(AMの場合：BAND_AM, FMの場合：BAND_FM)
                            if (AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM
                                    == mComDataInfo.getResponse().mValue) {
                                try {
                                    ret = mComResidentDataInfo.getRadioServiceInterface().requestSeek(
                                            RadioConstants.Band.BAND_AM,
                                            RadioConstants.TunerType.TUNER_TYPE_MAIN,
                                            RadioConstants.Direction.DIRECTION_UP);
                                } catch (RemoteException e) {
                                    e.printStackTrace();
                                }
                            } else {
                                try {
                                    ret = mComResidentDataInfo.getRadioServiceInterface().requestSeek(
                                            RadioConstants.Band.BAND_FM,
                                            RadioConstants.TunerType.TUNER_TYPE_MAIN,
                                            RadioConstants.Direction.DIRECTION_UP);
                                } catch (RemoteException e) {
                                    e.printStackTrace();
                                }
                            }
                        } else {
                            //[Not Set(0x00)]
                            //シーク停止要求→RadioService
                            try {
                                ret = mComResidentDataInfo.getRadioServiceInterface().requestStopSeek();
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
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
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
        2F500800 - AudioSource取得応答
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500800_AudioSource() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;         //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
        cmdInfo.clear();

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        //Diagコマンド応答付加データ
        List<Byte> resInfo = new ArrayList<>();

        switch (mComDataInfo.getResponse().mValue) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                if (mRetryCnt < DIAG_2F500800_RETRY_MAX) {        //リトライ最大回数以内
                    //シークキャンセル要求→RadioService
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        try {
                            ret = mComResidentDataInfo.getRadioServiceInterface().requestCancelSeek();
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
                //PR応答設定(付加データなし)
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
        2F500E00 - AudioSource取得応答
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500E00_AudioSource() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;         //Diag受信コマンド情報
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        //noinspection UnusedAssignment
        int ret = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_FAILED; //戻り値

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
        cmdInfo.clear();

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        switch (mComDataInfo.getResponse().mValue) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
                if (mRetryCnt < DIAG_2F500E00_RETRY_MAX) {        //リトライ最大回数以内
                    //シークキャンセル要求→RadioService
                    if (mComResidentDataInfo.getRadioServiceInterface() != null) {
                        //RadioServiceInterfaceあり
                        try {
                            ret = mComResidentDataInfo.getRadioServiceInterface().requestCancelSeek();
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
            default:
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理
                break;
        }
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
            matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONTIMEOUT, mTimerSeqNo, param2);
        }
    }
}
