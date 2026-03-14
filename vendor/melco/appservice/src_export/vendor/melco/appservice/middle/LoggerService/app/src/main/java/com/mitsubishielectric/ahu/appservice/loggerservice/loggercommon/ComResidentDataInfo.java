/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;


//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComResidentDataInfoクラス.
 *<p></p>
 *    note    System停止時に初期化されないデータを管理する
 */
public class ComResidentDataInfo {
    // *****************************************************************************
    // 定数定義

    // *****************************************************************************
    // メンバ変数
    private byte mSAMStatus;        // SAMの有効／無効状態 (0x00:無効、0x01:有効)
    private byte mEOLStatus;        // EOLReset実施情報(0x00:未実施、0x01:実施済み、0x02:未取得)
    private byte mPNetInfo;         // PNet情報(0x00:PNetではない、0x01:PNetである)
    private byte mLoggingType;      // LoggingType(0x00:LogBackup, 0x01:ScreenShot)
    private byte mLoggingAvaStatus; // Logging可否タイプ(0x00:Logging不可、0x01:Logging可)
	private IInfotainmentStateManagerService mIsmService; // ISMのInterface

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComResidentDataInfo M_THISINSTANCE = new ComResidentDataInfo();

    @SuppressWarnings({"WeakerAccess", "unused"})   //将来拡張用
    public ComResidentDataInfo() {
        //初期化
        mSAMStatus = 0x00;
        mEOLStatus = 0x02;
        mPNetInfo  = 0x00;
        mLoggingType = 0x00;
        mLoggingAvaStatus = 0x00;
        mIsmService = null;
    }

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2018/xx/xx      H.Kawabata
    */
    @SuppressWarnings("unused") //将来拡張用
    public static ComResidentDataInfo getInstance() {
        return M_THISINSTANCE;
    }
    
    // -------------------------------------------------------------------------
    /*!
        SAM状態の設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    public void setSAMStatus(byte status) {
        //保持
        mSAMStatus = status;
    }

    public byte getSAMStatus() {
        //取得
        return mSAMStatus;
    }
    
    // -------------------------------------------------------------------------
    /*!
        EOLReset状態の設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    public void setEOLStatus(byte status) {
        //保持
        mEOLStatus = status;
    }

    public byte getEOLStatus() {
        //取得
        return mEOLStatus;
    }

    // -------------------------------------------------------------------------
    /*!
        Pnet情報の設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    public void setPNetInfo(byte info) {
        //保持
        mPNetInfo = info;
    }

    public byte getPNetInfo() {
        //取得
        return mPNetInfo;
    }

    // -------------------------------------------------------------------------
    /*!
        LoggingTypeの設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    public void setLoggingType(byte type) {
        //保持
        mLoggingType = type;
    }

    public byte getLoggingType() {
        //取得
        return mLoggingType;
    }

    // -------------------------------------------------------------------------
    /*!
        LoggingAvailablityStatusの設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    public void setLoggingAvaStatus(byte status) {
        //保持
        mLoggingAvaStatus = status;
    }

    public byte getLoggingAvaStatus() {
        //取得
        return mLoggingAvaStatus;
    }

    // -------------------------------------------------------------------------
    /*!
        ISMServiceの設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/07/21      K.Matsuo
    */
    public void setIsmInterface(IInfotainmentStateManagerService ismInterface) {
        //保持
        mIsmService = ismInterface;
    }

    public IInfotainmentStateManagerService getIsmInterface() {
        //取得
        return mIsmService;
    }


}
