/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.dummy;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComSubCpu;
import com.mitsubishielectric.ahu.appservice.diagservice.diagsystem.UserInterface;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

@SuppressWarnings("ALL")        //将来拡張用
public class NSubCpuSystem {

    // *****************************************************************************
    // 定数定義
    public enum ENsubCpuSendRet {
        E_NSUBCPU_SEND_RET_OK(0),                                //!< OK
        E_NSUBCPU_SEND_RET_ERROR(1);                            //!< NG

        private int mId;
        ENsubCpuSendRet(int id) {
            this.mId = id;
        }

        public int getValue() {
            return this.mId;
        }
    }

    // *****************************************************************************
    // メンバ変数
    private static final UserInterface M_USER_INTERFACE = UserInterface.getInstance();
    private static boolean sThreadFlg =    true;                                            // スレッド動作フラグ
    private static VcpuThread sVcpuThread =    new VcpuThread();                                // V-CPUスレッド＠テスト用
    //private static DiagService sDiagService = new DiagService();                            // DiagService
    private static LinkedList<ArrayList<Byte>> sSendData = new LinkedList<>();    // 送信データ

    public static final int RES_CMD_DIAG_FLG_MASK = (0x7F); //!< Flag：ACK/NAKビットマスク
    public static final int RES_CMD_DIAG_FLG_ACK = (0x00);  //!< Flag：ACKビット(先頭ビット0)
    public static final int RES_CMD_DIAG_FLG_NAK = (0x80);  //!< Flag：NACKビット(先頭ビット1)

    // *****************************************************************************
    // メンバ関数
    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    public NSubCpuSystem() {
    }

    /**
     * コマンド送信.
     *
     * @param dwCmdId [in] コマンドID
     * @param pvBuff [in] バッファ
     * @param dwSize [in] データサイズ
     * @note            -
     */
    @SuppressWarnings("SameReturnValue")            //将来拡張用
    public static ENsubCpuSendRet sendCmd(int dwCmdId, byte [] pvBuff, int dwSize) {
        /*
        //ログ出力
        ComUtil.outputDebug("cmdId:"+ String.format("%04x ", dwCmdId));
        ComUtil.outputDebugHexDump(pvBuff, dwSize);
        */
        // Diag応答受信通知対応テスト用スレッド処理
        // スレッド動作確認
        if (!sVcpuThread.isAlive()) {
            // スレッドが動作していないので開始
            sVcpuThread.start();
        }
        // Diag応答かを確認
        if (dwCmdId == ComSubCpu.SC_CMD_ID_DIAG_RES) {
            // Diag応答であれば、送信するコマンドを追加
            ArrayList<Byte> data = new ArrayList<>();
            for (int i = 0; i < dwSize; i++) {
                data.add(pvBuff[i]);
            }
            sSendData.add(data);
        }

        return ENsubCpuSendRet.E_NSUBCPU_SEND_RET_OK;
    }

    @SuppressWarnings("UnusedAssignment")        //初期値の明示化
    static class VcpuThread extends Thread {
        public void run() {
            ArrayList<Byte>    data = null;
            // 処理ループ
            while (sThreadFlg) {
                // stopThread()がコールされるまで処理を繰り返す

                // データ有無確認
                //noinspection StatementWithEmptyBody
                if (!sSendData.isEmpty()) {
                    // あり
                    data = sSendData.poll();
                    // Diag応答受信通知送信処理
                    test_DiagCmdRes_DammyVcpu(data);
                    // データクリア
                    data.clear();
                } else {
                    // なし
                    // Sleep後、次のタイミングのデータ有無確認へ
                }

                // キューから取り出せたら処理実行し、処理ループ先頭へ

                try {
                    Thread.sleep(1000);        // 1秒＠暫定
                } catch (InterruptedException e) {
                    // TODO 自動生成された catch ブロック
                    e.printStackTrace();
                }
            }
        }

        // スレッド停止要求
        public void stopThread() {
            sThreadFlg = false;
        }
    }

    // Diag応答受信通知 テストコード(ダミーV-CPU)
    private static void test_DiagCmdRes_DammyVcpu(List<Byte> dataList) {
        NSubCpuCmdEvent ev = new NSubCpuCmdEvent();        //SubCpuイベント

        //--------------------------------
        // Diag 応答受信通知(0xD282    )
        //--------------------------------
        //イベント初期化
        ev.mCmdId =    ComSubCpu.SC_CMD_ID_DIAG_RES_ANS;
        ev.mSize =    0;
        Arrays.fill(ev.mBuff, (byte)0x00);

        // 応答データ設定
        ev.mBuff[0] = dataList.get(0);        // Diag応答のData1(Flag+Sequence No)を応答データとして設定
        // Diag応答のFlag (送信種別)を外す
        ev.mBuff[0] &= RES_CMD_DIAG_FLG_MASK;
        // ACK or NAK設定
        ev.mBuff[0] |= RES_CMD_DIAG_FLG_ACK;    // ACK
        //ev.mBuff[0] |= RES_CMD_DIAG_FLG_NAK;        // NAK
        // 応答サイズ更新
        ev.mSize++;

        //CpuCommand型へ変換
        CpuCommand cpuEv = new CpuCommand(); //CpuCommand
        cpuEv.cmd = (0x000000ff & (ev.mCmdId >> 8));
        cpuEv.subCmd = (0x000000ff & ev.mCmdId);

        cpuEv.data = new byte[ev.mSize];
        cpuEv.data = Arrays.copyOf(ev.mBuff, ev.mSize);

        //応答送信
        M_USER_INTERFACE.internalOnReceiveCmd(cpuEv);
    }
}
