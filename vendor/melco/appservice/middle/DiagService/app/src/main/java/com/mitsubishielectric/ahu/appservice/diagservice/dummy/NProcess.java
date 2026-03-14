/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.dummy;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;

import java.util.ArrayList;
import java.util.List;

public class NProcess {

    //NProcessEventクラス
    @SuppressWarnings("WeakerAccess")
    public static class NProcessEvent {
        @SuppressWarnings("unused")
        public final List<Byte> mDataList = new ArrayList<>();
    }

    // *****************************************************************************
    // 定数定義
    @SuppressWarnings("unused")        //将来拡張用
    public enum ENprocessSendRet {
        RET_OK,                            //!< OK
        RET_NG                            //!< NG
    }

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
    @SuppressWarnings("unused")        //将来拡張用
    public NProcess() {
    }

    /**
     * コマンド送信.
     *
     * @param dataList [in] データリスト
     * @see            "-"
     */
    public static ENprocessSendRet sendCmd(List<Byte> dataList) {
        ENprocessSendRet ret    =    ENprocessSendRet.RET_OK;
        //ENprocessSendRet ret    =    ENprocessSendRet.RET_NG;        //リトライ確認用

        //ログ出力
        ComUtil.outputDebug("NProcess SEND CMD");
        ComUtil.outputDebugHexDump(dataList);

        return ret;
    }
}
