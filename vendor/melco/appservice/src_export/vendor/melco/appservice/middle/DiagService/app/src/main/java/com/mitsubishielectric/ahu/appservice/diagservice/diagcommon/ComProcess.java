/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.appservice.diagservice.dummy.NProcess;
import com.mitsubishielectric.ahu.appservice.diagservice.dummy.NProcess.ENprocessSendRet;

import java.util.ArrayList;
import java.util.List;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComProcessクラス.
 *<p></p>
 *    note    Processに関する共通で使用する関数クラス
 *            本クラスのインスタンス化を禁止する。
 */
public class ComProcess {

    private ComProcess(){}        //インスタンス化禁止

    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // クラス定義
    //Processコマンド情報
    public static class ProcessEvent {
        public final List<Byte> mData = new ArrayList<>();

        //コンストラクタ
        @SuppressWarnings("unused")
        public ProcessEvent() {
            clear();
        }

        //クリア
        void clear() {
            mData.clear();
        }

        //データ設定
        @SuppressWarnings("unused")        //将来拡張用
        public void set(ProcessEvent ev) {
            clear();                            //格納用領域クリア
            mData.addAll(ev.mData);                //data設定
        }
    }

    // *****************************************************************************
    // メンバ関数

    /**
     * コマンド送信(リスト).
     *
     * @param data [in]    mData        データリスト
     * @return 結果(true:成功, false:失敗)
     * @see            "-"
     */
    @SuppressWarnings("ConstantConditions")            //将来拡張用
    public static synchronized boolean sendCmd(List<Byte> data) {
        boolean    ret         =    false;

        //ログ出力
        ComUtil.outputDebugHexDump(data);

        //コマンド送信
        if (NProcess.sendCmd(data) != ENprocessSendRet.RET_OK) {
            ComUtil.outputDebug("ERROR SendCmd NG");
            return ret;
        }

        ret = true;

        return ret;
    }

}
