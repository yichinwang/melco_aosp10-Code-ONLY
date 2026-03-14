/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagsession;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.MatrixCell;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.StateTransitionMatrix;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcore.DiagCore;

import java.util.List;

@SuppressWarnings("FieldCanBeLocal")
public class DiagSession extends StateTransitionMatrix {
    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    //インスタンス
    //private final int DIAG_MY_INSTANCE = ComDefine.COM_DIAG_INS_SESSION; //インスタンスID

    private final ComDataInfo mComDataInfo = ComDataInfo.getInstance(); //ComDataInfo情報
    private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance();    //System停止時未初期化データ管理

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final DiagSession M_THISINSTANCE = new DiagSession();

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
    public static DiagSession getInstance() {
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
            //機能開始完了情報設定
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_SESSION;
            //・機能開始応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS,
                                              param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_RUN);

        }
    }

    //機能停止要求(アイドル, 運用中)
    class MtxFuncEndReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_SESSION;
            //機能停止応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS,
                    param1, param2);
            //・状態：→System停止中
            setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_STOP);
        }
    }

    //機能停止要求(System停止中)
    class MtxFuncEndReqStop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止応答→Core機能
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_SESSION;
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS,
                    param1, param2);
        }
    }

    //機能再開要求
    class MtxFuncRestartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能再開処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_SESSION;
            //・機能再開応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS,
                    param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateSessionMatrix.MTX_STATE_RUN);
        }
    }

    //Diagセッション要求
    class MtxOnReceiveCmdD204Req extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mComDataInfo.getReqSession()) {
                case ComDiagCmdInfo.DIAG_SESSION_TYPE_EXTENDED: //Extended Session
                case ComDiagCmdInfo.DIAG_SESSION_TYPE_VEHICLE: //VehicleManufacturerEndOfLine Session (FCA R1 Low仕様)
                case ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT: //Default Session
                    //[Session = Extended($1003)]
                    //[Session = VehicleManufacturerEndOfLine($1040)]
                    //[Session = Default($1001)]
                    //    ・セッション毎の処理実施
                    //      ※現状処理なし
                    //
                    //    ・共通情報(応答Session情報-結果)設定
                    //       セッション毎の処理実施結果を設定する
                    //     　※現状OK(0x01)固定
                    mComDataInfo.setSessionResult(ComDefine.COM_DIAG_SESSION_RESULT_NORMAL);
                    break;
                //case ComDiagCmdInfo.DIAG_SESSION_TYPE_PROGRAMMING: //Programming Session
                default: //上記以外
                    //[Session = その他]
                    //    ・共通情報(応答Session情報-結果)設定
                    //     　※NG(0x02)固定
                    mComDataInfo.setSessionResult(ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES);
                    break;
            }

            //・Diagセッション応答→Core機能
            mComResidentDataInfo.setSessionReqOnInfo(ComResidentDataInfo.COM_SESSION_REQ_INFO_SESSION);
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS,
                    param1, param2);
        }
    }

    private final MtxFuncStartReq mMTxFuncStartReq;
    private final MtxFuncEndReq mMTxFuncEndReq;
    private final MtxFuncEndReqStop mMTxFuncEndReqstop;
    private final MtxFuncRestartReq mMTxFuncRestartReq;
    private final MtxOnReceiveCmdD204Req mMTxOnReceiveCmdD204Req;
    private final MtxIll mMTxIll;
    private final MtxNop mMTxNop;

    @SuppressWarnings("unused")
    private MatrixCell[][] mJumpTable;

    @SuppressWarnings("WeakerAccess")
    DiagSession() {
        mMTxFuncStartReq = new MtxFuncStartReq();
        mMTxFuncEndReq = new MtxFuncEndReq();
        mMTxFuncEndReqstop = new MtxFuncEndReqStop();
        mMTxFuncRestartReq = new MtxFuncRestartReq();
        mMTxOnReceiveCmdD204Req = new MtxOnReceiveCmdD204Req();
        mMTxIll = new MtxIll();
        mMTxNop = new MtxNop();

        // ジャンプテーブル
        MatrixCell[][] jumpTable = {
                //{アイドル, 運用中, System停止中
                //機能開始要求
                {mMTxFuncStartReq, mMTxIll, mMTxIll},
                //機能停止要求
                {mMTxFuncEndReq, mMTxFuncEndReq, mMTxFuncEndReqstop},
                //機能再開要求
                {mMTxIll, mMTxIll, mMTxFuncRestartReq},
                //Diagセッション要求
                {mMTxIll, mMTxOnReceiveCmdD204Req, mMTxNop},
        };

        SetJumpTable(jumpTable);
        SetUseEventQue(false);       //イベントキュー未使用

    }

    // この機能動作マトリックスにイベントを投げるための関数
    @SuppressWarnings("UnusedReturnValue")
    public boolean matrixFunc(ComMtxDefine.MtxEventSessionMatrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateSessionMatrix matrixStateId) {
        int newState = matrixStateId.ordinal();
        super.SetState(newState);
    }

    // ログ出力のための関数
    @SuppressWarnings({"SameReturnValue", "unused"})
    protected boolean outputLog(String logString) {
        // Logdog class libを使ってログ出力するコードを実装する
        return true;
    }
}
