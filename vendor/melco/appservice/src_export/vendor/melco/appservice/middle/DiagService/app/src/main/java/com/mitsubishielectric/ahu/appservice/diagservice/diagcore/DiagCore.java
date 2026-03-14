/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcore;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcmd.DiagCmdBase;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcmd.DiagCmdExt1;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcmd.DiagCmdExt2;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdReceiver;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdSender;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComProcess.ProcessEvent;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.MatrixCell;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.StateTransitionMatrix;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcontrol.DiagControl;
import com.mitsubishielectric.ahu.appservice.diagservice.diagsession.DiagSession;
import com.mitsubishielectric.ahu.appservice.diagservice.diagsystem.DiagSystem;

import java.util.ArrayList;
import java.util.List;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** DiagServiceクラス.
 *<p></p>
 *    note    DiagServiceのコントロールを行う
 */
@SuppressWarnings({"UnusedAssignment", "unused", "FieldCanBeLocal"})           //初期値の明示化
public class DiagCore extends StateTransitionMatrix {

    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    //インスタンス
    @SuppressWarnings("unused")         //将来拡張用
    //private final int        DIAG_MY_INSTANCE        =    ComDefine.COM_DIAG_INS_CORE;        //インスタンスID

    //共通クラス
    private final ComDiagCmdInfo mComInfo =     ComDiagCmdInfo.getInstance();        //Diag共通情報
    private final ComDiagCmdReceiver mCmdReceiver =    ComDiagCmdReceiver.getInstance();    //Diagコマンド受信
    private final ComDiagCmdSender mCmdSender =     ComDiagCmdSender.getInstance();     //Diag送信コマンド
    private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance();    //System停止時未初期化データ管理

    //機能クラス
    private static final DiagControl M_DIAG_CONTROL = DiagControl.getInstance();
    private static final DiagSession M_DIAG_SESSION = DiagSession.getInstance();
    private static final DiagCmdBase M_DIAG_CMD_BASE = DiagCmdBase.getInstance();
    private static final DiagCmdExt1 M_DIAG_CMD_EXT1 = DiagCmdExt1.getInstance();
    private static final DiagCmdExt2 M_DIAG_CMD_EXT2 = DiagCmdExt2.getInstance();

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final DiagCore M_THISINSTANCE = new DiagCore();

    // *****************************************************************************
    // メンバ関数

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public static DiagCore getInstance() {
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

    //StartUp要求
    class MtxStartupReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能開始要求→Control
            M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
            //・機能開始要求→Session
            M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
            //・機能開始要求→CMD_Base
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
            //・機能開始要求→CMD_Ext1
            M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
            //・機能開始要求→CMD_Ext2
            M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);

        }
    }

    //機能開始応答
    class MtxFuncStartAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            int funcStartInfo;        //全機能完了済み情報

            //初期化
            funcStartInfo = ComResidentDataInfo.COM_FUNC_START_INFO_OFF;

            // 完了情報設定
            mComResidentDataInfo.setFuncStartInfo(param1);

            //情報取得
            funcStartInfo = mComResidentDataInfo.getFuncStartEndInfo();

            //機能開始要求、全機能完了済み確認
            //noinspection StatementWithEmptyBody            //将来拡張用
            if (funcStartInfo == ComResidentDataInfo.COM_FUNC_START_INFO_ALL_FIN) {
                //全機能完了
                //[機能開始要求 全機能完了時]
                //・機能開始処理
                //・StartUp応答→System
                DiagSystem.getInstance().matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_STARTUP_ANS,
                                                    param1, param2);
                //・状態：→運用中
                setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);
            } else {
                //未完了機能あり
            }
        }
    }

    //ShutDown要求
    class MtxShutdownReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止要求→Control
            M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
            //・機能停止要求→Session
            M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
            //・機能停止要求→CMD_Base
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
            //・機能停止要求→CMD_Ext1
            M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
            //・機能停止要求→CMD_Ext2
            M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
            //・状態：→System停止中
            setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_STOP);
        }
    }

    //機能停止応答
    class MtxFuncEndAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            int funcEndInfo;        //全機能完了済み情報

            //初期化
            funcEndInfo = ComResidentDataInfo.COM_FUNC_START_INFO_OFF;

            // 機能停止完了情報設定
            mComResidentDataInfo.setFuncEndInfo(param1);

            //情報取得
            funcEndInfo = mComResidentDataInfo.getFuncStartEndInfo();

            //機能停止要求、全機能完了済み確認
            //noinspection StatementWithEmptyBody            //将来拡張用
            if (funcEndInfo == ComResidentDataInfo.COM_FUNC_START_INFO_OFF) {
                //全機能完了
                //[機能停止要求：全機能完了時]
                //・機能停止処理
                //・ShutDown応答→System機能
                DiagSystem.getInstance().matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_SHUTDOWN_ANS,
                        param1, param2);
            } else {
                //未完了機能あり
            }
        }
    }

    //ReStart要求
    class MtxRestartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能再開要求→Control
            M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
            //・機能再開要求→Session
            M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
            //・機能再開要求→CMD_Base
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
            //・機能再開要求→CMD_Ext1
            M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
            //・機能再開要求→CMD_Ext2
            M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        }
    }

    //機能再開応答
    class MtxFuncRestartAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            int funcStartInfo;        //全機能完了済み情報

            //初期化
            funcStartInfo = ComResidentDataInfo.COM_FUNC_START_INFO_OFF;

            // 完了情報設定
            mComResidentDataInfo.setFuncStartInfo(param1);

            //情報取得
            funcStartInfo = mComResidentDataInfo.getFuncStartEndInfo();

            //機能開始要求、全機能完了済み確認
            //noinspection StatementWithEmptyBody            //将来拡張用
            if (funcStartInfo == ComResidentDataInfo.COM_FUNC_START_INFO_ALL_FIN) {
                //全機能完了
                //[機能再開要求 全機能完了時]
                //・機能再開処理
                //・ReStart応答→System機能
                DiagSystem.getInstance().matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_RESTART_ANS,
                        param1, param2);
                //・状態：→運用中
                setState(ComMtxDefine.MtxStateCoreMatrix.MTX_STATE_RUN);
            } else {
                //未完了機能あり
            }
        }
    }

    //DIAGセッション要求
    class MtxOnReceiveCmdD204Req extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diagセッション要求完了情報クリア
            mComResidentDataInfo.clearSessionReqInfo();
            //Diagセッション要求→Session機能
            M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ,
                    param1, param2);
            //・Diagセッション要求→CMD_Base
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ,
                    param1, param2);
        }
    }

    //Diagセッション応答
    class MtxOnReceiveCmdD204Ans extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //[Diagセッション要求：全要求した機能完了時]
            if (mComResidentDataInfo.getSessionReqInfo() == ComResidentDataInfo.COM_SESSION_REQ_INFO_ALL_FIN) {
                //次のDiagセッション要求/応答に備え、機能完了情報をクリアしておく
                mComResidentDataInfo.clearSessionReqInfo();
                //DIAGセッション応答→System機能
                DiagSystem.getInstance().matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS,
                        param1, param2);
            }
        }
    }

    //Diagコマンド要求
    class MtxOnReceiveCmdD201Req extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diagコマンド開始要求→Control機能
            M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_START_REQ, param1, param2);
        }
    }

    //Diagコマンド開始応答(結果)
    class MtxDiagCmdStartAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;                                //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            if (param1 == ComDiagCmdInfo.DIAG_CMD_START_ANS_OK) {
                //Diag受信コマンド情報取得
                mComInfo.getRecieveCmd(cmdInfo);

                //[結果OK]
                //    [機能種別=Base/Ext1/Ext2]
                //    ・Diagコマンド動作指示→該当のCMD機能(Base or Ext1 or Ext2)
                //
                //    [機能種別=その他]
                //    ・NOP
                //
                switch (cmdInfo.mFuncType) {
                    case FUNC_BASE:            //Diag_CMDクラス
                        //Diagコマンド動作指示
                        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_DIAGCMD_OPE_INST,
                                                      param1, param2);
                        break;
                    case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                        //Diagコマンド動作指示
                        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_DIAGCMD_OPE_INST,
                                                      param1, param2);
                        break;
                    case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                        //Diagコマンド動作指示
                        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_DIAGCMD_OPE_INST,
                                                      param1, param2);
                        break;
                    case FUNC_EXT3:            //Diag_CMD_Ext3クラス
                        //Diagコマンド動作指示
                        //m_Diag_CMD_Ext3.matrixFunc(ComMtxDefine.MTX_EVENT_CMD_EXT3_MATRIX.MTX_EVENT_DIAGCMD_OPE_INST,
                        //                           param1, param2);
                        //break;
                    default:                    //上記以外
                        //NOP
                        break;
                }
            } else {
                //[結果NG]
                //・Diagコマンド応答(NG)→System機能
                //Diagコマンド応答値設定(NG)
                param1 = ComDiagCmdInfo.DIAG_ONRECEIVECMD_D201_ANS_NG;
                DiagSystem.getInstance().matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_ANS,
                                                    param1, param2);
            }
        }
    }

    //Diagコマンド動作通知(結果)
    class MtxDiagCmdOpeResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・Diagコマンド終了要求→Control機能
            M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_END_REQ,
                                         param1, param2);
        }
    }

    //Diagコマンド終了応答(結果)
    @SuppressWarnings("ConstantConditions")
    class MtxDiagCmdEndAns extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diagコマンド応答結果値設定
            if (param1 == ComDiagCmdInfo.DIAG_CMD_END_ANS_OK) {
                //OK
                param1 = ComDiagCmdInfo.DIAG_ONRECEIVECMD_D201_ANS_OK;
            } else {
                //NG
                param1 = ComDiagCmdInfo.DIAG_ONRECEIVECMD_D201_ANS_NG;
            }

            //・Diagコマンド応答(結果)→System機能
            DiagSystem.getInstance().matrixFunc(ComMtxDefine.MtxEventSystemMatrix.MTX_EVENT_ONRECEIVECMD_D201_ANS,
                                                 param1, param2);
        }
    }

    //(外)AudioSource取得応答
    class MtxOnResponse extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)AudioSource取得応答→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRESPONSE,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRESPONSE,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRESPONSE,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)FM受信品質取得応答
    class MtxOnSignalQualityFm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)FM受信品質取得応答→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYFM,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYFM,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYFM,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)AM受信品質取得応答
    class MtxOnSignalQualityAm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)AM受信品質取得応答→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYAM,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYAM,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYAM,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)CurrentStation情報取得応答
    class MtxOnCurrentStation extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)CurrentStation情報取得応答→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCURRENTSTATION,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCURRENTSTATION,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    //ラジオ受信時間取得応答
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCURRENTSTATION,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)ラジオ受信時間取得応答
    class MtxOnRadioHistoricalData extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)ラジオ受信時間取得応答→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRADIOHISTORICALDATA,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRADIOHISTORICALDATA,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    //ラジオ受信時間取得応答
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRADIOHISTORICALDATA,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)Diag要求結果通知
    class MtxOnDiagRequestResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)Diag要求結果通知→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONDIAGREQUESTRESULT,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONDIAGREQUESTRESULT,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    //ラジオ受信時間取得応答
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONDIAGREQUESTRESULT,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //DiagHMI表示(起動)完了
    class MtxOnHmiCreate extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・DiagHMI表示(起動)完了→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_HMI_ONCREATE,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_HMI_ONCREATE,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_HMI_ONCREATE,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //DiagHMIボタン(Left)押下
    class MtxOnClickChangeButton1 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diag_CMDクラス
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
                    param1, param2);
            //Diag_CMD_Ext1クラス
            M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
                    param1, param2);
            //Diag_CMD_Ext2クラス
            M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
                    param1, param2);
            /*
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・DiagHMIボタン(Left)押下→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        */
        }
    }

    //DiagHMIボタン(Right)押下
    class MtxOnClickChangeButton2 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diag_CMDクラス
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
                    param1, param2);
            //Diag_CMD_Ext1クラス
            M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
                    param1, param2);
            //Diag_CMD_Ext2クラス
            M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
                    param1, param2);
            /*
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・DiagHMIボタン(Right)押下→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
            */
        }
    }

    //(外)SatelliteStatusChanged
    class MtxOnSatelliteStatusChanged extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diag_CMDクラス
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED,
                    param1, param2);
            //Diag_CMD_Ext1クラス
            M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED,
                    param1, param2);
            //Diag_CMD_Ext2クラス
            M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED,
                    param1, param2);
        }
    }

    //(外)NmeaMessage
    class MtxOnNmeaMessage extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diag_CMDクラス
            M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNMEAMESSAGE,
                    param1, param2);
            //Diag_CMD_Ext1クラス
            M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNMEAMESSAGE,
                    param1, param2);
            //Diag_CMD_Ext2クラス
            M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNMEAMESSAGE,
                    param1, param2);
        }
    }

    //(外)DAB受信品質取得応答
    class MtxOnSignalQualityDab extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)DAB受信品質取得応答→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYDAB,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYDAB,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYDAB,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)Pellet通知
    class MtxOnNotifyPellet extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)Pellet通知→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYPELLET,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYPELLET,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYPELLET,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)IndicationCode通知
    class MtxOnNotifyIndicationCode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)IndicationCode通知→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)VSMのnotifyStatus
    class MtxVsmNotifyStatus extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)VSMのnotifyStatus→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_VSMNOTIFY_STATUS,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_VSMNOTIFY_STATUS,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_VSMNOTIFY_STATUS,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    //(外)FOTAのonResultコールバック
    class MtxFotaOnResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;    //Diag受信コマンド情報
            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //[機能種別=Base/Ext1/Ext2]
            //・(外)FOTAのonResultコールバック→Base/Ext1/Ext2
            //
            //[機能種別=その他]
            //・NOP
            switch (cmdInfo.mFuncType) {
                case FUNC_BASE:            //Diag_CMDクラス
                    M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FOTAONRESULT,
                            param1, param2);
                    break;
                case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                    M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FOTAONRESULT,
                            param1, param2);
                    break;
                case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                    M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FOTAONRESULT,
                            param1, param2);
                    break;
                default:                    //上記以外
                    //NOP
                    break;
            }
        }
    }

    private final MtxStartupReq mMtxStartupReq;
    private final MtxFuncStartAns mMtxFuncStartAns;
    private final MtxShutdownReq mMtxShutdownReq;
    private final MtxFuncEndAns mMtxFuncEndAns;
    private final MtxRestartReq mMtxRestartReq;
    private final MtxFuncRestartAns mMtxFuncRestartAns;
    private final MtxOnReceiveCmdD204Req mMtxOnReceiveCmdD204Req;
    private final MtxOnReceiveCmdD204Ans mMtxOnReceiveCmdD204Ans;
    private final MtxOnReceiveCmdD201Req mMtxOnReceiveCmdD201Req;
    private final MtxDiagCmdStartAns mMtxDiagCmdStartAns;
    private final MtxDiagCmdOpeResult mMtxDiagCmdOpeResult;
    private final MtxDiagCmdEndAns mMtxDiagCmdEndAns;
    private final MtxOnResponse mMtxOnResponse;
    private final MtxOnSignalQualityFm mMtxOnSignalQualityFm;
    private final MtxOnSignalQualityAm mMtxOnSignalQualityAm;
    private final MtxOnSignalQualityDab mMtxOnSignalQualityDab;
    private final MtxOnCurrentStation mMtxOnCurrentStation;
    private final MtxOnRadioHistoricalData mMtxOnRadioHistoricalData;
    private final MtxOnDiagRequestResult mMtxOnDiagRequestResult;
    private final MtxOnHmiCreate mMtxOnHmiCreate;
    private final MtxOnClickChangeButton1 mMtxOnClickChangeButton1;
    private final MtxOnClickChangeButton2 mMtxOnClickChangeButton2;
    private final MtxOnSatelliteStatusChanged mMtxOnSatelliteStatusChanged;
    private final MtxOnNmeaMessage mMtxOnNmeaMessage;
    private final MtxOnNotifyPellet mMtxOnNotifyPellet;
    private final MtxOnNotifyIndicationCode mMtxOnNotifyIndicationCode;
    private final MtxVsmNotifyStatus mMtxVsmNotifyStatus;
    private final MtxFotaOnResult mMtxFotaOnResult;
    private final MtxIll mMtxIll;
    private final MtxNop mMtxNop;

    private MatrixCell[][] mJumpTable;

    DiagCore() {
        mMtxStartupReq = new MtxStartupReq();
        mMtxFuncStartAns = new MtxFuncStartAns();
        mMtxShutdownReq = new MtxShutdownReq();
        mMtxFuncEndAns = new MtxFuncEndAns();
        mMtxRestartReq = new MtxRestartReq();
        mMtxFuncRestartAns = new MtxFuncRestartAns();
        mMtxOnReceiveCmdD204Req = new MtxOnReceiveCmdD204Req();
        mMtxOnReceiveCmdD204Ans = new MtxOnReceiveCmdD204Ans();
        mMtxOnReceiveCmdD201Req = new MtxOnReceiveCmdD201Req();
        mMtxDiagCmdStartAns = new MtxDiagCmdStartAns();
        mMtxDiagCmdOpeResult = new MtxDiagCmdOpeResult();
        mMtxDiagCmdEndAns = new MtxDiagCmdEndAns();
        mMtxOnResponse = new MtxOnResponse();
        mMtxOnSignalQualityFm = new MtxOnSignalQualityFm();
        mMtxOnSignalQualityAm = new MtxOnSignalQualityAm();
        mMtxOnSignalQualityDab = new MtxOnSignalQualityDab();
        mMtxOnCurrentStation = new MtxOnCurrentStation();
        mMtxOnRadioHistoricalData = new MtxOnRadioHistoricalData();
        mMtxOnDiagRequestResult = new MtxOnDiagRequestResult();
        mMtxOnHmiCreate = new MtxOnHmiCreate();
        mMtxOnClickChangeButton1 = new MtxOnClickChangeButton1();
        mMtxOnClickChangeButton2 = new MtxOnClickChangeButton2();
        mMtxOnSatelliteStatusChanged = new MtxOnSatelliteStatusChanged();
        mMtxOnNmeaMessage = new MtxOnNmeaMessage();
        mMtxOnNotifyPellet = new MtxOnNotifyPellet();
        mMtxOnNotifyIndicationCode = new MtxOnNotifyIndicationCode();
        mMtxVsmNotifyStatus = new MtxVsmNotifyStatus();
        mMtxFotaOnResult = new MtxFotaOnResult();
        mMtxIll = new MtxIll();
        mMtxNop = new MtxNop();

        // ジャンプテーブル
        MatrixCell[][] jumpTable = {
                //{アイドル, 運用中, System停止中
                //StartUp要求
                {mMtxStartupReq, mMtxIll, mMtxIll},
                //機能開始応答
                {mMtxFuncStartAns, mMtxIll, mMtxIll},
                //ShutDown要求
                {mMtxShutdownReq, mMtxShutdownReq, mMtxIll},
                //機能停止応答
                {mMtxIll, mMtxIll, mMtxFuncEndAns},
                //ReStart要求
                {mMtxIll, mMtxIll, mMtxRestartReq},
                //機能再開応答
                {mMtxIll, mMtxIll, mMtxFuncRestartAns},
                //DIAGセッション要求
                {mMtxIll, mMtxOnReceiveCmdD204Req, mMtxNop},
                //Diagセッション応答
                {mMtxIll, mMtxOnReceiveCmdD204Ans, mMtxNop},
                //Diagコマンド要求
                {mMtxIll, mMtxOnReceiveCmdD201Req, mMtxNop},
                //Diagコマンド開始応答(結果)
                {mMtxIll, mMtxDiagCmdStartAns, mMtxNop},
                //Diagコマンド動作通知(結果)
                {mMtxIll, mMtxDiagCmdOpeResult, mMtxNop},
                //Diagコマンド終了応答(結果)
                {mMtxIll, mMtxDiagCmdEndAns, mMtxNop},
                //(外)AudioSource取得応答
                {mMtxIll, mMtxOnResponse, mMtxNop},
                //(外)FM受信品質取得応答
                {mMtxIll, mMtxOnSignalQualityFm, mMtxNop},
                //(外)AM受信品質取得応答
                {mMtxIll, mMtxOnSignalQualityAm, mMtxNop},
                //(外)CurrentStation情報取得応答
                {mMtxIll, mMtxOnCurrentStation, mMtxNop},
                //(外)ラジオ受信時間取得応答
                {mMtxIll, mMtxOnRadioHistoricalData, mMtxNop},
                //(外)Diag要求結果通知
                {mMtxIll, mMtxOnDiagRequestResult, mMtxNop},
                //DiagHMI表示(起動)完了
                {mMtxIll, mMtxOnHmiCreate, mMtxNop},
                //DiagHMIボタン(Left)押下
                {mMtxIll, mMtxOnClickChangeButton1, mMtxNop},
                //DiagHMIボタン(Right)押下
                {mMtxIll, mMtxOnClickChangeButton2, mMtxNop},
                //(外)SatelliteStatusChanged
                {mMtxIll, mMtxOnSatelliteStatusChanged, mMtxNop},
                //(外)NmeaMessage
                {mMtxIll, mMtxOnNmeaMessage, mMtxNop},
                //(外)DAB受信品質取得応答
                {mMtxIll, mMtxOnSignalQualityDab, mMtxNop},
                //(外)Pellet通知
                {mMtxIll, mMtxOnNotifyPellet, mMtxNop},
                //(外)IndicationCode通知
                {mMtxIll, mMtxOnNotifyIndicationCode, mMtxNop},
                //(外)VSMのnotifyStatus
                {mMtxIll, mMtxVsmNotifyStatus, mMtxNop},
                //(外)FOTAのonResultコールバック
                {mMtxIll, mMtxFotaOnResult, mMtxNop},
        };

        SetJumpTable(jumpTable);
        SetUseEventQue(true);       //イベントキュー使用

        //初期化
        initializeAll();            //全初期化
    }

    // この機能動作マトリックスにイベントを投げるための関数
    @SuppressWarnings("UnusedReturnValue")
    public boolean matrixFunc(ComMtxDefine.MtxEventCoreMatrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateCoreMatrix matrixStateId) {
        int newState = matrixStateId.ordinal();
        super.SetState(newState);
    }

    // ログ出力のための関数
    @SuppressWarnings({"SameReturnValue", "unused"})
    protected boolean outputLog(String logString) {
        // Logdog class libを使ってログ出力するコードを実装する
        return true;
    }











    //以下の処理は今後マトリクス内へ移行する

    // -------------------------------------------------------------------------
    /*!
        Start
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("EmptyMethod")        //将来拡張用
    public void onCreate() {

    }

    // -------------------------------------------------------------------------
    /*!
        Stop
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings({"EmptyMethod", "unused"})        //将来拡張用
    public void onDestroy() {

    }

    // -------------------------------------------------------------------------
    /*!
        初期化(共通クラス)
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private void initializeCommon() {
        mComInfo.initialize();                //共通情報
        mCmdReceiver.initialize();                //Diagコマンド受信
        mCmdSender.initialize();                //Diagコマンド送信
    }

    // -------------------------------------------------------------------------
    /*!
        初期化(機能クラス)
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("EmptyMethod")
    private void initializeFunc() {

    }

    // -------------------------------------------------------------------------
    /*!
        初期化(コントロールクラス)
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    //private void initializeControl()
    //{
    //    if (m_Control != null) {m_Control    =    null;}                                        //Diag_Controlクラス
    //}

    // -------------------------------------------------------------------------
    /*!
        初期化(セッションクラス)
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    /*
    private void initializeSession()
    {
        if (m_Session != null) {m_Session    =    null;}                                        //Diag_Sessionクラス
    }
    */
    // -------------------------------------------------------------------------
    /*!
        全初期化
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void initializeAll() {
        //初期化
        initializeFunc();        //機能クラス
        initializeCommon();        //共通クラス
        //initializeControl();    //コントロールクラス
        //initializeSession();    //セッションクラス
    }

    // -------------------------------------------------------------------------
    /*!
        機能個別処理実施
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    @SuppressWarnings("EmptyMethod")
    private void runFunc() {
        /*
        ComDiagCmdInfo.DiagCmdInfo  cmdInfo    =    new ComDiagCmdInfo.DiagCmdInfo();   //Diag受信コマンド情報

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        switch (cmdInfo.mFuncType) {
            case FUNC_BASE:            //Diag_CMDクラス
                if (m_Func_Diag_CMD == null) { m_Func_Diag_CMD    = new DiagCmdSample();}                    //生成
                m_Func_Diag_CMD.runFunc();                                                        //実行
                break;
            case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                break;
            case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                break;
            case FUNC_EXT3:            //Diag_CMD_Ext3クラス
                break;
            default:
                break;
        }
        */
    }

    // -------------------------------------------------------------------------
    /*!
        機能実施前後処理実施
        @param                -
        @return                処理結果
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    /*
    private ComDefine.EComDiagResult runConrtol()
    {
        ComDefine.EComDiagResult      ret        =   ComDefine.EComDiagResult.RESULT_CONTINUE;      //戻り値

        if (m_Control == null) { m_Control    = new DiagControl();}    //生成
        ret = m_Control.runConrtol();                                        //実行

        return(ret);
    }
    */
    // -------------------------------------------------------------------------
    /*!
        セッション処理実施
        @param                -
        @return                処理結果
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    /*
    private void runSession()
    {
        if (m_Session == null) { m_Session    = new DiagSession();}    //生成
        m_Session.runSession();                                        //実行
    }
    */
    // -------------------------------------------------------------------------
    /*!
        SubCpuイベント
        @param            [in]    ev    SubCpuイベント
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    /*
    public void onSubCpuCmdEvent(SubCpuCmdEvent ev)
    {
        ComDefine.EComDiagResult    ret        =    ComDefine.EComDiagResult.RESULT_CONTINUE;

        switch (ev.mId) {
            case ComSubCpu.SC_CMD_ID_DIAG_REQ:        //Diag要求(0xD281)
                //Diagコマンド受信クラスへ展開
                ret = mCmdReceiver.onSubCpuCmdEvent(ev);
    */
    //テストコード
    /*
    if (ComDefine.COM_DIAG_DEBUG_PC == true) {
    DiagCmdInfo        recieveCmd        =    new DiagCmdInfo();    //受信Diagコマンド
    ComUtil.outputDebug("ret:"+ret);
    mComInfo.getRecieveCmd(recieveCmd);
    ComUtil.outputDebug("recieveCmd:type:"+recieveCmd.type);
    ComUtil.outputDebug("recieveCmd:ID");
    ComUtil.outputDebugHexDump(recieveCmd.mId);
    ComUtil.outputDebug("recieveCmd::Data");
    ComUtil.outputDebugHexDump(recieveCmd.mData);
    }
    */
    /*
                switch (ret) {
                    case RESULT_OK:                //完了OK
                        //機能実施前後処理実施
                        //ret = runConrtol();
                        if (ret == ComDefine.EComDiagResult.RESULT_OK){
                            //機能実施前処理OK
                            //機能個別処理実施
                            runFunc();
                        }

                        break;
                    case RESULT_NG:                //完了NG
                        //初期化
                        initializeFunc();        //機能クラス
                        initializeCommon();        //共通クラス
                        break;
                    case RESULT_CONTINUE:        //継続
                    default:
                        break;
                }

                break;

            case ComSubCpu.SC_CMD_ID_DIAG_RES_ANS:    //Diag応答受信通知(0xD282)
                //Diagコマンド送信クラスへ展開
                ret = mCmdSender.onSubCpuCmdEvent(ev);

                switch (ret) {
                    case RESULT_OK:                //完了OK
                    case RESULT_NG:                //完了NG
                        //初期化
                        initializeFunc();        //機能クラス
                        initializeCommon();        //共通クラス
                        break;
                    case RESULT_CONTINUE:        //継続
                    default:
                        break;
                }

                break;

            case ComSubCpu.SC_CMD_ID_DIAG_SESSION_REQ:        //Diag session request(0xD204)
                mComInfo.setReqSession(ev.mData.get(0));            //セッション情報設定
                //runSession();
                break;

            default:
                break;
        }
    */
    //試験用コード(Diagコマンド情報設定)
    /*
     if (ComDefine.COM_DIAG_DEBUG_PC == true) {
        List<Byte>        mDataList        =    new ArrayList<Byte>();
        DiagCmdInfo        recieveCmd        =    new DiagCmdInfo();    //受信Diagコマンド
        DiagCmdInfo        sendCmd        =    new DiagCmdInfo();    //送信Diagコマンド

        //■221234コマンド(Readコマンドサンプル)
        //要求コマンド設定
        mDataList.add((byte)0x22);
        mDataList.add((byte)0x12);
        mDataList.add((byte)0x34);
        m_CmdManager.setRecieveCmd(mDataList);
        mDataList.clear();

        m_CmdManager.getRecieveCmd(recieveCmd);
        ComUtil.outputDebug("recieveCmd:type:"+recieveCmd.type);
        ComUtil.outputDebug("recieveCmd:ID");
        ComUtil.outputDebugHexDump(recieveCmd.mId);
        ComUtil.outputDebug("recieveCmd::Data");
        ComUtil.outputDebugHexDump(recieveCmd.mData);

        //PR応答コマンド設定
        mDataList.add((byte)0x12);
        mDataList.add((byte)0x34);
        m_CmdManager.setSendCmdPr(mDataList);
        mDataList.clear();

        m_CmdManager.getSendCmd(sendCmd);
        ComUtil.outputDebug("sendCmd(PR):"+sendCmd.type);
        ComUtil.outputDebug("sendCmd(PR):ID");
        ComUtil.outputDebugHexDump(sendCmd.mId);
        ComUtil.outputDebug("sendCmd(PR)::Data");
        ComUtil.outputDebugHexDump(sendCmd.mData);

        //NR応答コマンド設定
        m_cmdManager.setSendCmdNr(m_cmdManager.DIAG_NRANS_92);

        m_CmdManager.getSendCmd(sendCmd);
        ComUtil.outputDebug("sendCmd(NR):"+sendCmd.type);
        ComUtil.outputDebug("sendCmd(NR):ID");
        ComUtil.outputDebugHexDump(sendCmd.mId);
        ComUtil.outputDebug("sendCmd(NR)::Data");
        ComUtil.outputDebugHexDump(sendCmd.mData);

        //■2E1234コマンド(Readコマンドサンプル)
        //要求コマンド設定
        mDataList.add((byte)0x2E);
        mDataList.add((byte)0x12);
        mDataList.add((byte)0x34);
        mDataList.add((byte)0xD1);
        mDataList.add((byte)0xD2);
        m_CmdManager.setRecieveCmd(mDataList);
        mDataList.clear();

        m_CmdManager.getRecieveCmd(recieveCmd);
        ComUtil.outputDebug("recieveCmd:type:"+recieveCmd.type);
        ComUtil.outputDebug("recieveCmd:ID");
        ComUtil.outputDebugHexDump(recieveCmd.mId);
        ComUtil.outputDebug("recieveCmd::Data");
        ComUtil.outputDebugHexDump(recieveCmd.mData);

        //PR応答コマンド設定    ※付加データなし
        mDataList.clear();
        m_CmdManager.setSendCmdPr(mDataList);

        m_CmdManager.getSendCmd(sendCmd);
        ComUtil.outputDebug("sendCmd(PR):"+sendCmd.type);
        ComUtil.outputDebug("sendCmd(PR):ID");
        ComUtil.outputDebugHexDump(sendCmd.mId);
        ComUtil.outputDebug("sendCmd(PR)::Data");
        ComUtil.outputDebugHexDump(sendCmd.mData);

        //NR応答コマンド設定
        m_CmdManager.setSendCmdNr(m_cmdManager.DIAG_NRANS_93);

        m_CmdManager.getSendCmd(sendCmd);
        ComUtil.outputDebug("sendCmd(NR):"+sendCmd.type);
        ComUtil.outputDebug("sendCmd(NR):ID");
        ComUtil.outputDebugHexDump(sendCmd.mId);
        ComUtil.outputDebug("sendCmd(NR)::Data");
        ComUtil.outputDebugHexDump(sendCmd.mData);
    }
    */
    /* 試験用コード
     if (ComDefine.COM_DIAG_DEBUG_PC == true) {
        CmdInfo        recieveCmd        =    new CmdInfo();    //受信Diagコマンド

        DiagService_CmdManager    m_CmdManager = DiagService_CmdManager.getInstance();

        cmdManager.getRecieveCmd(recieveCmd);
        recieveCmd.clear();
        cmdManager.getRecieveCmd(recieveCmd);

        //recieveCmd = DiagService_CmdManager.getInstance().getRecieveCmd();
        //sendCmd = DiagService_CmdManager.getInstance().getSendCmd();
    }
    */
    /*
        }
    */

    /**
     * 他アプリからのイベント.
     *
     * @param ev [in] 受信データ
     * @see            "-"
     */
    @SuppressWarnings("EmptyMethod")
    public void onProcessEvent(ProcessEvent ev) {
        /*
        ComDiagCmdInfo.DiagCmdInfo cmdInfo    =    new ComDiagCmdInfo.DiagCmdInfo(); //Diag受信コマンド情報

        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);

        switch (cmdInfo.mFuncType){
            case FUNC_BASE:            //Diag_CMDクラス
                if (m_Func_Diag_CMD == null) { m_Func_Diag_CMD    = new DiagCmdSample();}                      //生成
                m_Func_Diag_CMD.onProcessEvent(ev);                                                //実行
                break;
            case FUNC_EXT1:            //Diag_CMD_Ext1クラス
                break;
            case FUNC_EXT2:            //Diag_CMD_Ext2クラス
                break;
            case FUNC_EXT3:            //Diag_CMD_Ext3クラス
                break;
           default:
                break;
        }
        */
    }




    /*------------------------------------------------------------------------------------------------*/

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
    private void test_MtxRun_Control() {
        int            param1    = 0;
        List<Byte>    param2    = new ArrayList<>();

        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);

        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);

        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);

        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_START_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_START_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_START_REQ, param1, param2);

        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_END_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_END_REQ, param1, param2);
        M_DIAG_CONTROL.setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CONTROL.matrixFunc(ComMtxDefine.MtxEventControlMatrix.MTX_EVENT_DIAGCMD_END_REQ, param1, param2);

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
    private void test_MtxRun_Session() {
        int            param1    = 0;
        List<Byte>    param2    = new ArrayList<>();

        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);

        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);

        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);

        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);
        M_DIAG_SESSION.setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_SESSION.matrixFunc(ComMtxDefine.MtxEventSessionMatrix.MTX_EVENT_ONRECEIVECMD_D204_REQ, param1, param2);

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
    private void test_MtxRun_Cmd_Base() {
        int            param1    = 0;
        List<Byte>    param2    = new ArrayList<>();

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_START_REQ, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_END_REQ, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRESPONSE, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONTIMEOUT, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_HMI_ONCREATE, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(
                ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);


        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);

        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CMD_BASE.setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_BASE.matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);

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
    private void test_MtxRun_Cmd_Ext1() {
        int            param1    = 0;
        List<Byte>    param2    = new ArrayList<>();

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRESPONSE, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONTIMEOUT, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_HMI_ONCREATE, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(
                ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);

        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CMD_EXT1.setState(ComMtxDefine.MtxStateCmdExt1Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT1.matrixFunc(ComMtxDefine.MtxEventCmdExt1Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);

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
    private void test_MtxRun_Cmd_Ext2() {
        int            param1    = 0;
        List<Byte>    param2    = new ArrayList<>();

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_START_REQ, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_END_REQ, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_FUNC_RESTART_REQ, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_DIAGCMD_OPE_INST, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRESPONSE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRESPONSE, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYFM, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYAM, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCURRENTSTATION, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONRADIOHISTORICALDATA, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONDIAGREQUESTRESULT, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONTIMEOUT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONTIMEOUT, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_HMI_ONCREATE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_HMI_ONCREATE, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_LEFT, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONCLICKCHANGEBUTTON_RIGHT, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSATELLITESTATUSCHANGED, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(
                ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNMEAMESSAGE, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONSIGNALQUALITYDAB, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYPELLET, param1, param2);

        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_IDLE);        //アイドル
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_RUN);        //運用中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
        M_DIAG_CMD_EXT2.setState(ComMtxDefine.MtxStateCmdExt2Matrix.MTX_STATE_STOP);        //System停止中
        M_DIAG_CMD_EXT2.matrixFunc(ComMtxDefine.MtxEventCmdExt2Matrix.MTX_EVENT_ONNOTIFYINDICATIONCODE, param1, param2);
    }
}
