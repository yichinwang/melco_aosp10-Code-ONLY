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
/** DiagService_CmdSenderクラス.
 *<p></p>
 *    note    マイコン間コマンドでのDiagコマンド送信シーケンスを実施しデータの送信を行う
 **            (共通インスタンスクラス)
 */
@SuppressWarnings({"UnusedAssignment", "ConstantConditions"})        //初期値の明示化
public class ComDiagCmdSender {

    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    private final ComDiagCmdInfo mComInfo =     ComDiagCmdInfo.getInstance();        //Diag共通情報

    private int mSeqNo =    ComSubCpu.SC_CMD_DIAG_SEQ_START_NO;    //シーケンス番号
    private final List<Byte> mDataList = new ArrayList<>();                        //Diag送信コマンド格納データリスト
    private int mCmpSize =    0;                                        //送信完了サイズ
    private Timer mTimer =     null;                                    //タイマー

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComDiagCmdSender M_THISINSTANCE = new ComDiagCmdSender();

    // *****************************************************************************
    // メンバ関数
    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param            -
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private ComDiagCmdSender() {
        initialize();
    }

    /**
     * 初期化.
     *
     * @see            "メンバ変数初期化"
     */
    public void initialize() {
        mSeqNo =    0;                                    //シーケンス番号(0:未送信,1～100:送信中)
        mDataList.clear();                                    //Diag受信コマンド格納データリスト
        mCmpSize =    0;                                    //送信完了サイズ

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
                        2018/xx/xx        M.Arimasa
    */
    public static ComDiagCmdSender getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * コマンド送信開始.
     *
     * @see             "-"
     */
    public void startSendCmd() {
        //内部管理情報初期化
        initialize();

        //Diag送信コマンド配列取得(Id+Data)
        mComInfo.getSendCmd(mDataList);

        //Diag応答送信(初回)
        sendCmd(true);

    }

    /**
     * SubCpuイベント.
     *
     * @param ev [in]    ev    SubCpuイベント
     * @return RESULT_CONTINUE;      継続
     *          RESULT_OK:            完了(OK)
     *          RESULT_NG:            完了(NG)
     * @see             "-"
     */
    public ComDefine.EComDiagResult onSubCpuCmdEvent(SubCpuCmdEvent ev) {
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_CONTINUE;    //戻り値
        int recDataSize = ev.mData.size(); //受信データサイズ

        //Diag応答受信通知待ちタイマー停止
        if (mTimer != null) {
            mTimer.cancel();
            mTimer =     null;
        }

        //シーケンス未実施中で受信した場合
        if (mDataList.size() <= 0) {
            ComUtil.outputDebug("ERROR No Sequence");

            //エラー終了
            initialize();
            ret                =    ComDefine.EComDiagResult.RESULT_NG;
            return ret;
        }

        //受信データサイズチェック
        if (recDataSize != (ComSubCpu.SC_CMD_DIAG_FLGSEQ_SIZE)) {
            ComUtil.outputDebug("ERROR mSize NG mSize:" + recDataSize);

            //エラー終了
            initialize();
            ret                =    ComDefine.EComDiagResult.RESULT_NG;
            return ret;
        }

        //受信Flg & SeqNo設定
        int recFlgSeqNo = 0; //受信 Flg&SeqNo
        recFlgSeqNo    =    ev.mData.get(ComSubCpu.SC_CMD_DIAG_FLGSEQ_INDEX);            //受信 Flg&SeqNo

        //NACKチェック
        if ((recFlgSeqNo & ComSubCpu.SC_CMD_DIAG_FLG_NAK) == ComSubCpu.SC_CMD_DIAG_FLG_NAK) {    //NACKの場合
            ComUtil.outputDebug("ERROR NACK");

            //エラー終了
            initialize();
            ret                =    ComDefine.EComDiagResult.RESULT_NG;
            return ret;

        }

        //SeqNoチェック
        if ((recFlgSeqNo & ComSubCpu.SC_CMD_DIAG_FLG_ACK) != mSeqNo) {    //M-CPU管理のSeqNoと異なる
            ComUtil.outputDebug("ERROR seqNo NG" + " V:"
                    + String.format("0x%02x",(recFlgSeqNo & ComSubCpu.SC_CMD_DIAG_FLG_ACK))
                    + " M:" + String.format("0x%02x", mSeqNo));

            //エラー終了
            initialize();
            ret                =    ComDefine.EComDiagResult.RESULT_NG;
            return ret;
        }


        if (mSeqNo == ComSubCpu.SC_CMD_DIAG_SEQ_SEND_FINISH) {        //最終電文
            //シーケンス完了(正常)
            initialize();
            ret                =    ComDefine.EComDiagResult.RESULT_OK;
        } else {                                                                //その他電文
            //シーケンス継続
            sendCmd(false);                    //Diag応答送信(2回目以降の電文)
            ret                =    ComDefine.EComDiagResult.RESULT_CONTINUE;

        }

        return    (ret);
    }

    // -------------------------------------------------------------------------
    /*!
        コマンド送信
        @param            [in]firstFlg        初回送信フラグ(true:初回電文,false:2回目以降の電文)
        @return            -
        @see             "-"
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private void  sendCmd(boolean firstFlg) {
        int                allDataSize        =    mDataList.size();            //全データサイズ
        int                sendDataSize    =    0;                            //送信データ部サイズ
        int                flgSeqNo        =    0;                            //Flg&SeqNo
        List<Byte>        sendData        = new ArrayList<>();        //送信データ

        //Flg設定
        if (firstFlg) {    //初回電文
            //0固定設定
            flgSeqNo    &=     ComSubCpu.SC_CMD_DIAG_FLG_FIRSTMSG;
        } else {                //2回目以降の電文
            //1固定設定
            flgSeqNo    |=    ComSubCpu.SC_CMD_DIAG_FLG_OTHERMSG;
        }

        //最終電文チェック
        if ((allDataSize - mCmpSize) <= ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX) {        //最終電文(残データサイズ <= データ部 最大サイズ)
            //Sequence No設定(bit6～bit0設定) 7F固定設定
            mSeqNo =    ComSubCpu.SC_CMD_DIAG_SEQ_SEND_FINISH;
            flgSeqNo    |= mSeqNo;

            //送信データサイズ設定
            sendDataSize    =    allDataSize - mCmpSize;
        } else {                                                                            //その他電文
            //Sequence No設定(bit6～bit0設定)
            mSeqNo++;
            if (mSeqNo > ComSubCpu.SC_CMD_DIAG_SEQ_MAX_NO) {        //最大100でサイクリック
                mSeqNo = ComSubCpu.SC_CMD_DIAG_SEQ_START_NO;
            }
            flgSeqNo    |= mSeqNo;

            //送信データサイズ設定(最大サイズ)
            sendDataSize = ComSubCpu.SC_CMD_DIAG_DATA_SIZE_MAX;
        }

        //Diag応答データ設定
        sendData.clear();
        sendData.add((byte)flgSeqNo);                                        //Flg&SeqNo設定
        int                i                =    0;                            //ループカウンタ
        for (i = 0; i < sendDataSize; i++) {
            sendData.add(mDataList.get(mCmpSize + i));
        }
        ComSubCpu.sendCmd(ComSubCpu.SC_CMD_ID_DIAG_RES, sendData);    //送信

        //送信完了サイズ更新
        mCmpSize += sendDataSize;

        //Diag応答受信通知待ちタイマー開始
        TimerOutTask    timeOutTask        =
                new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1);        //タイムアウトタスク
        if (mTimer == null) {
            mTimer = new Timer();
        }
        mTimer.schedule(timeOutTask, ComDefine.COM_DIAG_TIME_10S);

    }

    // -------------------------------------------------------------------------
    /*!
        タイムアウト
        @param            -
        @return            -
                        -
        @see             "-"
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
