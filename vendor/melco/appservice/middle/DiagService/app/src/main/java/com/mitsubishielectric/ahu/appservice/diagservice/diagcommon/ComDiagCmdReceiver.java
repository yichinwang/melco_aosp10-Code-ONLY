/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComSubCpu.SubCpuCmdEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** DiagService_CmdReceiverクラス.
 *<p></p>
 *    note    マイコン間コマンドでのDiagコマンド受信シーケンスを実施しデータの格納を行う
 */
@SuppressWarnings({"UnusedAssignment", "ConstantConditions"})    //初期値の明示化
public class ComDiagCmdReceiver {

    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    private final ComDiagCmdInfo mComInfo =     ComDiagCmdInfo.getInstance();            //Diag共通情報
    //private final ComDiagCmdSender m_CmdSender    =     ComDiagCmdSender.getInstance();        //Diag送信コマンド

    private int mSeqNo =    ComSubCpu.SC_CMD_DIAG_SEQ_START_NO;    //シーケンス番号
    private final List<Byte> mDataList =    new ArrayList<>();                        //Diag受信コマンド格納データリスト
    private Timer mTimer =     null;                                    //タイマー

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComDiagCmdReceiver M_THISINSTANCE = new ComDiagCmdReceiver();

    // *****************************************************************************
    // メンバ関数
    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private ComDiagCmdReceiver() {
        initialize();
    }

    /**
     * 初期化.
     *
     * @see            "メンバ変数初期化"
     */
    public void initialize() {
        mSeqNo =    ComSubCpu.SC_CMD_DIAG_SEQ_START_NO;        //シーケンス番号
        mDataList.clear();                                            //Diag受信コマンド格納データリスト

        //タイマー動作している場合は終了
        if (mTimer != null) {
            mTimer.cancel();
            mTimer =     null;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public static ComDiagCmdReceiver getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * SubCpuイベント.
     *
     * @param  ev [in]  subCpuCmd    SubCpuイベント
     * @return          RESULT_CONTINUE;    継続
     *                   RESULT_OK:            完了(OK)
     *                   RESULT_NG:            完了(NG)
     * @see            "-"
     */
    public ComDefine.EComDiagResult onSubCpuCmdEvent(SubCpuCmdEvent ev) {
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_CONTINUE; //戻り値
        TimerOutTask timeOutTask = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //タイムアウトタスク
        int reqDataSize = ev.mData.size(); //要求データサイズ
        int reqFlgSeqNo = 0; //要求 Flg&SeqNo
        boolean reqFlg = false; //要求 Flg (false:初回電文, true:2回目以降電文)
        List<Byte> ansData = new ArrayList<>(); //応答データ
        //boolean bSupportFlg = true; //サポートコマンドフラグ
        //List<Byte> nRcmdData = new ArrayList<>(); //NRコマンドデータ(受信未完了のため自作が必要)

        //次の要求待ちタイマー停止
        if (mTimer != null) {
            mTimer.cancel();
            mTimer =     null;
        }

        //要求データサイズチェック
        int ansFlgSeqNo = 0; //応答 Flg&SeqNo
        if ((reqDataSize < (ComSubCpu.SC_CMD_DIAG_FLGSEQ_SIZE + ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MIN))
                || (ComSubCpu.SC_CMD_DATA_SIZE_MAX < reqDataSize)) {
            ComUtil.outputDebug("ERROR mSize NG mSize:" + reqDataSize);

            //Diag要求受信通知送信(NACK)
            ansFlgSeqNo =     0x00;                                                 //SeqNo設定(要求から取得不可のため0x00固定)
            ansFlgSeqNo |=    ComSubCpu.SC_CMD_DIAG_FLG_NAK;                     //Flg設定(NACK)
            ansData.add((byte)ansFlgSeqNo);                                        //応答データ設定
            ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_REQ_ANS,ansData);        //送信
            ansData.clear();

            //エラー終了
            initialize();
            ret = ComDefine.EComDiagResult.RESULT_NG;
            return ret;
        }

        //要求Flg & SeqNo設定
        reqFlgSeqNo    =    ev.mData.get(ComSubCpu.SC_CMD_DIAG_FLGSEQ_INDEX);            //要求 Flg&SeqNo

        int reqSeqNo = 0; //要求 SeqNo
        //noinspection RedundantIfStatement         //比較結果の明示化
        if ((reqFlgSeqNo & ComSubCpu.SC_CMD_DIAG_FLG_OTHERMSG) == ComSubCpu.SC_CMD_DIAG_FLG_OTHERMSG) {
            reqFlg = true;        //2回目以降電文
        } else {
            reqFlg = false;        //初回電文
        }
        reqSeqNo    =    reqFlgSeqNo & ComSubCpu.SC_CMD_DIAG_FLG_FIRSTMSG;                //要求 SeqNo

        //応答 Flg&SeqNo初期設定(Flg:ACK, SeqNo:要求SegNo)
        ansFlgSeqNo    =    ComSubCpu.SC_CMD_DIAG_FLG_ACK & reqFlgSeqNo;

        //初回電文の場合
        if (!reqFlg) {
            //内部管理データ初期化
            initialize();
        }

        //SegNoチェック
        if (reqSeqNo != ComSubCpu.SC_CMD_DIAG_SEQ_SEND_FINISH) {    //終了電文識別No以外の場合
            if ((mSeqNo != reqSeqNo) ||                                    //M-CPU管理のSeqNoと異なる
                    (reqSeqNo < ComSubCpu.SC_CMD_DIAG_SEQ_START_NO) ||        //最小値より小さい
                    (ComSubCpu.SC_CMD_DIAG_SEQ_MAX_NO < reqSeqNo)) {            //最大値より大きい
                ComUtil.outputDebug("ERROR seqNo NG" + " V:"
                        + String.format("0x%02x",reqSeqNo) + " M:" + String.format("0x%02x", mSeqNo));

                //Diag要求受信通知送信(NACK)
                ansFlgSeqNo |= ComSubCpu.SC_CMD_DIAG_FLG_NAK;                        //Flg設定(NACK)
                ansData.add((byte)ansFlgSeqNo);                                         //応答データ設定
                ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_REQ_ANS,ansData);        //送信
                ansData.clear();

                //エラー終了
                initialize();
                ret = ComDefine.EComDiagResult.RESULT_NG;
                return ret;
            }
        }

        //データ部格納
        int i = 0; //ループカウンタ
        for (i = ComSubCpu.SC_CMD_DIAG_FLGSEQ_SIZE; i < reqDataSize; i++) {    //データ部分ループ(Flg&SeqNo(1Byte)は除く)
            mDataList.add(ev.mData.get(i));
        }

        //Diag要求受信通知送信
        ansData.add((byte)ansFlgSeqNo);                                            //応答データ設定
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_REQ_ANS,ansData);        //送信
        ansData.clear();

        if (reqSeqNo != ComSubCpu.SC_CMD_DIAG_SEQ_SEND_FINISH) {    //終了電文以外(次電文あり)の場合
            //SeqNo更新
            mSeqNo++;
            if (mSeqNo > ComSubCpu.SC_CMD_DIAG_SEQ_MAX_NO) {        //最大100でサイクリック
                mSeqNo = ComSubCpu.SC_CMD_DIAG_SEQ_START_NO;
            }

            //次の要求待ちタイマー開始
            if (mTimer == null) {
                mTimer = new Timer();
            }
            mTimer.schedule(timeOutTask, ComDefine.COM_DIAG_TIME_10S);

            //結果設定(継続)
            ret    =    ComDefine.EComDiagResult.RESULT_CONTINUE;
        } else {                                                            //終了電文の場合
            ret    =    ComDefine.EComDiagResult.RESULT_OK;
            /*
            //Diag_Controlから実行するように変更
            //共通情報クラスにDiag受信コマンド設定
            //※setRecieveCmd内でサポートチェックを行っている
            bSupportFlg = mComInfo.setRecieveCmd(mDataList);

            //結果設定(完了(OK)
            if (bSupportFlg) {    //成功(サポートコマンド)
                //内部管理データ初期化
                initialize();

                ret    =    ComDefine.EComDiagResult.RESULT_OK;
            } else {
                ComUtil.outputDebug("ERROR Not Support");
            }
            */
        }

        /*
        //Diag_Controlから実行するように変更
        //未サポート時
        //※Diag要求受信通知送信後に実施
        if (!bSupportFlg) {
            if ( mDataList.mSize() > 0 ) {    //格納データありの場合
                //NRデータ作成
                //※受信未完了のためこのタイミングでは自作が必要
                //  1Byte目をsidに設定して送信
                nRcmdData.add((byte) ComDiagCmdInfo.DIAG_NRANS);                                    //0x7F設定
                nRcmdData.add(mDataList.get(ComDiagCmdInfo.DIAG_PRANS_SID_INDEX));        //sid設定
                nRcmdData.add((byte) ComDiagCmdInfo.DIAG_NRANS_31);  // Change from NR(0x12) to NR(0x31)
                mComInfo.setSendCmdForce(nRcmdData);        //データ設定(受信した全データを評価せずData部のみに設定)

                //送信開始
                m_CmdSender.startSendCmd();                                        //送信開始

                ret    =    ComDefine.EComDiagResult.RESULT_CONTINUE;
            }
            else {                            //格納データなしの場合
                ComUtil.outputDebug("ERROR Not Support No Data ");

                ret    =    ComDefine.EComDiagResult.RESULT_NG;
            }

            initialize();                                                    //内部管理データ初期化
        }
        */
        return    (ret);
    }

    /**
     * SubCpuイベント格納.
     *
     * @return          RESULT_CONTINUE;      継続
     *                   RESULT_OK:            完了(OK)
     *                   RESULT_NG:            完了(NG)
     * @see            "受信したDiag受信コマンドを共通クラスに格納する
     *                   サポートチェックも行う"
     */
    public ComDefine.EComDiagResult setSubCpuCmdEvent() {
        boolean bsupportFlg = true; //サポートコマンドフラグ
        List<Byte> nrcmdData = new ArrayList<>(); //NRコマンドデータ(受信未完了のため自作が必要)
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_CONTINUE; //戻り値

        //共通情報クラスにDiag受信コマンド設定
        //※setRecieveCmd内でサポートチェックを行っている
        bsupportFlg = mComInfo.setRecieveCmd(mDataList);

        //結果設定(完了(OK)
        if (bsupportFlg) {    //成功(サポートコマンド)
            //内部管理データ初期化
            initialize();

            ret    =    ComDefine.EComDiagResult.RESULT_OK;
        } else {
            ComUtil.outputDebug("ERROR Not Support");
        }

        //未サポート時
        //※Diag要求受信通知送信後に実施
        if (!bsupportFlg) {
            if (mDataList.size() > 0) {    //格納データありの場合
                //NRデータ作成
                //※受信未完了のためこのタイミングでは自作が必要
                //  1Byte目をsidに設定して送信
                nrcmdData.add((byte) ComDiagCmdInfo.DIAG_NRANS);                                    //0x7F設定
                nrcmdData.add(mDataList.get(ComDiagCmdInfo.DIAG_PRANS_SID_INDEX));        //sid設定
                nrcmdData.add((byte) ComDiagCmdInfo.DIAG_NRANS_31);  // Change from NR(0x12) to NR(0x31)
                mComInfo.setSendCmdForce(nrcmdData);        //データ設定(受信した全データを評価せずData部のみに設定)

                //送信開始
                //m_CmdSender.startSendCmd();                                        //送信開始

                ret    =    ComDefine.EComDiagResult.RESULT_CONTINUE;
            } else {                            //格納データなしの場合
                ComUtil.outputDebug("ERROR Not Support No Data ");

                ret    =    ComDefine.EComDiagResult.RESULT_NG;
            }

            initialize();                                                    //内部管理データ初期化
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        タイムアウト
        @param            -
        @return            -
                        -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    class TimerOutTask extends TimerTask {
        int mTimerSeqNo =    0;    //タイマーシーケンスNo(複数のタイマー使用する場合に設定)

        //コンストラクタ
        @SuppressWarnings("SameParameterValue")         //将来拡張用
        TimerOutTask(int segno) {
            mTimerSeqNo =    segno;
        }

        //タイムアウト処理
        public void run() {
            ComUtil.outputDebug("ERROR TIMEOUT SegNo:" + mTimerSeqNo);

            //内部管理データ初期化
            initialize();
        }
    }
}
