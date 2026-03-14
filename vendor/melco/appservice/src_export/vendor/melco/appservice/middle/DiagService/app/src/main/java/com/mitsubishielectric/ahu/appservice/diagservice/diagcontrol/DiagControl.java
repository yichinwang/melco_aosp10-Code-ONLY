/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcontrol;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdReceiver;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.MatrixCell;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.StateTransitionMatrix;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcore.DiagCore;

import java.util.List;

@SuppressWarnings("FieldCanBeLocal")
public class DiagControl extends StateTransitionMatrix {
    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    //インスタンス
    @SuppressWarnings("unused")         //将来拡張用
    //private final int        DIAG_MY_INSTANCE        =    ComDefine.COM_DIAG_INS_CONTROL;        //インスタンスID

    private final ComDiagCmdInfo mComInfo = ComDiagCmdInfo.getInstance();        //Diag共通情報
    //private final ComDiagCmdSender m_CmdSender = ComDiagCmdSender.getInstance();        //Diag送信コマンド
    private final ComDiagCmdReceiver mCmdReceiver = ComDiagCmdReceiver.getInstance();    //Diagコマンド受信

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final DiagControl M_THISINSTANCE = new DiagControl();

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
    public static DiagControl getInstance() {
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
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CONTROL;
            //・機能開始応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS, param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_RUN);

        }
    }

    //機能停止要求(アイドル, 運用中)
    class MtxFuncEndReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CONTROL;
            //・機能停止応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
            //・状態：→System停止中
            setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_STOP);

        }
    }

    //機能停止要求(System停止中)
    class MtxFuncEndReqStop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止応答→Core機能
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CONTROL;
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
        }
    }

    //機能再開要求
    class MtxFuncRestartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能再開処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CONTROL;
            //・機能再開応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS,
                                                param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateControlMatrix.MTX_STATE_RUN);

        }
    }

    //Diagコマンド開始要求
    class MtxDiagCmdStartReq extends MatrixCell {
        @SuppressWarnings("UnusedAssignment")        //初期化の明示化
        public void func(int param1, List<Byte> param2) {
            ComDefine.EComDiagResult ret        =   ComDefine.EComDiagResult.RESULT_CONTINUE;      //戻り値
            boolean                         result     =   false;                                           //処理結果

            //・要求Diagコマンド サポートチェック
            //    ・[未サポート時]
            //        ・応答Diagコマンド設定(NR(0x12))
            //        ・Diagコマンド開始応答(NG)→Core機能
            //        ・以降の処理実施せず終了
            //
            //・要求Diagコマンド レングスチェック
            //    ・[チェックNG時]
            //        ・応答Diagコマンド設定(NR(0x13))
            //        ・Diagコマンド開始応答(NG)→Core機能
            //        ・以降の処理実施せず終了
            //
            //・Diagコマンド開始応答(OK)→Core機能

            //SubCpuイベント格納＆サポートチェック
            ret = mCmdReceiver.setSubCpuCmdEvent();
            //SubCpuイベント格納＆サポートチェックが正常であれば、コマンド長サイズチェックへ移行
            if (ret == ComDefine.EComDiagResult.RESULT_OK) {
                //コマンド長サイズチェック
                result = mComInfo.checkRecieveCmdLength();
                if (result) {
                    //OK
                    //noinspection UnusedAssignment
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    //結果設定(OK)
                    param1 = ComDiagCmdInfo.DIAG_CMD_START_ANS_OK;
                    //Diagコマンド開始応答(OK)→Core機能
                    DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_START_ANS,
                                                      param1,param2);
                } else {
                    //NG
                    //NR送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_13);    //データ設定
                    //m_CmdSender.startSendCmd();                                    //送信開始
                    //noinspection UnusedAssignment
                    ret = ComDefine.EComDiagResult.RESULT_CONTINUE;

                    //結果設定(NG)
                    param1 = ComDiagCmdInfo.DIAG_CMD_START_ANS_NG;
                    //Diagコマンド開始応答(NG)→Core機能
                    DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_START_ANS,
                                                      param1,param2);
                }
            } else {
                //結果設定(NG)
                param1 = ComDiagCmdInfo.DIAG_CMD_START_ANS_NG;
                //サポートチェックNG(未サポート)
                DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_START_ANS,
                                                  param1,param2);
            }

        }
    }

    //Diagコマンド終了要求
    class MtxDiagCmdEndReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //Diagコマンド終了応答結果値設定(OK)
            param1 = ComDiagCmdInfo.DIAG_CMD_END_ANS_OK;
            //・Diagコマンド終了応答(OK)→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_END_ANS,
                                              param1, param2);
        }
    }

    private final MtxFuncStartReq mMtxFuncStartReq;
    private final MtxFuncEndReq mMtxFuncEndReq;
    private final MtxFuncEndReqStop mMtxFuncEndReqStop;
    private final MtxFuncRestartReq mMtxFuncRestartReq;
    private final MtxDiagCmdStartReq mMtxDiagCmdStartReq;
    private final MtxDiagCmdEndReq mMtxDiagCmdEndReq;
    private final MtxIll mMtxIll;
    private final MtxNop mMtxNop;

    @SuppressWarnings("unused")
    private MatrixCell[][] mJumpTable;

    @SuppressWarnings("WeakerAccess")
    DiagControl() {
        mMtxFuncStartReq = new MtxFuncStartReq();
        mMtxFuncEndReq = new MtxFuncEndReq();
        mMtxFuncEndReqStop = new MtxFuncEndReqStop();
        mMtxFuncRestartReq = new MtxFuncRestartReq();
        mMtxDiagCmdStartReq = new MtxDiagCmdStartReq();
        mMtxDiagCmdEndReq = new MtxDiagCmdEndReq();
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
                //Diagコマンド開始要求
                {mMtxIll, mMtxDiagCmdStartReq, mMtxNop},
                //Diagコマンド終了要求
                {mMtxIll, mMtxDiagCmdEndReq, mMtxNop},
        };

        SetJumpTable(jumpTable);
        SetUseEventQue(false);       //イベントキュー未使用

        //initialize();
    }

    // この機能動作マトリックスにイベントを投げるための関数
    @SuppressWarnings("UnusedReturnValue")
    public boolean matrixFunc(ComMtxDefine.MtxEventControlMatrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateControlMatrix matrixStateId) {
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
        初期化
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    /*
    @SuppressWarnings("EmptyMethod")        //将来拡張用
    private void initialize() {
    }
    */

    // -------------------------------------------------------------------------
    /*!
        機能個別処理実施
        @param                -
        @return                処理結果
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    /*
    @SuppressWarnings("UnusedAssignment")           //初期値の明示化
    public ComDefine.EComDiagResult runConrtol()
    {
        boolean                         mResult     =   false;                                       //処理結果
        ComDefine.EComDiagResult      ret        =   ComDefine.EComDiagResult.RESULT_CONTINUE;      //戻り値

        //SubCpuイベント格納＆サポートチェック
        ret = mCmdReceiver.setSubCpuCmdEvent();

        //SubCpuイベント格納＆サポートチェックが正常であれば、コマンド長サイズチェックへ移行
        if (ret == ComDefine.EComDiagResult.RESULT_OK){
            //コマンド長サイズチェック
            mResult = mComInfo.checkRecieveCmdLength();
            if (mResult){
                //OK
                ret = ComDefine.EComDiagResult.RESULT_OK;
            } else {
                //NG
                //NR送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_13);    //データ設定
                m_CmdSender.startSendCmd();                                    //送信開始
                ret = ComDefine.EComDiagResult.RESULT_CONTINUE;
            }
        }

        return (ret);
    }
*/
}
