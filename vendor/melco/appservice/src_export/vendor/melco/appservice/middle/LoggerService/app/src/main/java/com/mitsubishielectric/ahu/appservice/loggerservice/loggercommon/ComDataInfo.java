/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComDataInfoクラス
 * <p></p>
 *    note    System停止時に初期化されても良いデータを管理する.
 */
public class ComDataInfo {

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComDataInfo M_THISINSTANCE = new ComDataInfo();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    @SuppressWarnings("Convert2Diamond")
    private ComDataInfo() {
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
    @SuppressWarnings("unused")
    public static ComDataInfo getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * initialize.
     *
     */
    @SuppressWarnings({"unused", "EmptyMethod"}) //将来拡張用
    public void initialize() {
        //初期化
    }
}
