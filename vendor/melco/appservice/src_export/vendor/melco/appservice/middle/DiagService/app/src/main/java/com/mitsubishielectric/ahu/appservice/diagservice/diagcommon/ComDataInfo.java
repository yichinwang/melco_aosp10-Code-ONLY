/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;

import java.util.ArrayList;
import java.util.List;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComDataInfoクラス
 * <p></p>
 *    note    System停止時に初期化されても良いデータを管理する.
 */
public class ComDataInfo {
    private int mReqSession = ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT; //要求セッション情報
    private int mConfSession = ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT; //確定セッション情報
    private Byte mSessionResult = ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES; //応答セッション情報・結果
    private final List<DiagHistoricalData> mRadioHistoricalData; //ラジオ受信時間取得応答
    private final TmpReceiveData.ResponseInfo mResponse;              //AudioSource取得応答
    private StationInfoForDiag mCurrentStation;         //CurrentStation情報取得応答
    private final TmpReceiveData.DiagRequestResultInfo mDiagRequestResult;      //AudioSource取得応答
    private final List<DiagFmSignalQuality> mSignalQualityFm; //FM受信品質取得応答
    private final List<DiagAmSignalQuality> mSignalQualityAm; //FM受信品質取得応答
    private final List<DiagDabSignalQuality> mSignalQualityDab; //DAB受信品質取得応答
    private final List<Integer> mNotifyPellet; //Pellet通知
    private int mNotifyIndicationCode; //IndicationCode通知
    private int mPackageIndex = ComDefine.COM_DIAG_PACKAGEINDEX_NONE; //packageIndex
    private int mVsmNotifyStatus = 0; // VSMからのnotifyStatus.
    private byte mFotaOnResult;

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
        mRadioHistoricalData = new ArrayList<DiagHistoricalData>();
        mResponse = new TmpReceiveData.ResponseInfo();
        mCurrentStation = new StationInfoForDiag();
        mDiagRequestResult = new TmpReceiveData.DiagRequestResultInfo();
        mSignalQualityFm = new ArrayList<DiagFmSignalQuality>();
        mSignalQualityAm = new ArrayList<DiagAmSignalQuality>();
        mSignalQualityDab = new ArrayList<DiagDabSignalQuality>();
        mNotifyPellet = new ArrayList<Integer>();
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
    public void initialize() {
        //初期化
        mReqSession = ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT;
        mConfSession = ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT;
        mSessionResult = ComDefine.COM_DIAG_SESSION_RESULT_ABNORMALITIES;
        mPackageIndex = ComDefine.COM_DIAG_PACKAGEINDEX_NONE;
    }

    // -------------------------------------------------------------------------
    /*!
        要求セッション情報取得
        @param            -
        @return            要求セッション情報
        @note            要求セッション情報を取得する
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public int getReqSession() {
        return (mReqSession);
    }

    // -------------------------------------------------------------------------
    /*!
        要求セッション情報設定
        @param            [in]    要求セッション情報
        @return            -
        @note            要求セッション情報を設定する
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setReqSession(int session) {
        mReqSession = session;
    }

    // -------------------------------------------------------------------------
    /*!
        確定セッション情報取得
        @param            -
        @return            確定セッション情報
        @note            確定セッション情報を取得する
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings("unused")
    public int getConfSession() {
        return (mConfSession);
    }

    // -------------------------------------------------------------------------
    /*!
        確定セッション情報設定
        @param            [in]    確定セッション情報
        @return            -
        @note            確定セッション情報を設定する
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setConfSession(int session) {
        mConfSession = session;
    }

    // -------------------------------------------------------------------------
    /*!
        応答セッション情報取得
        @param            -
        @return            応答セッション情報
        @note            応答セッション情報を取得する
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public Byte getSessionResult() {
        return (mSessionResult);
    }

    // -------------------------------------------------------------------------
    /*!
        応答セッション情報設定
        @param            [in]    応答セッション情報
        @return            -
        @note            応答セッション情報を設定する
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings("unused")
    public void setSessionResult(Byte result) {
        mSessionResult = result;
    }

    /**
     *  ラジオ受信時間取得応答の設定、取得.
     *
     * @see            "-"
     */
    public void setRadioHistoricalData(List<DiagHistoricalData> times) {
        //保持
        mRadioHistoricalData.clear();
        mRadioHistoricalData.addAll(times);
    }

    public List<DiagHistoricalData> getRadioHistoricalData() {
        //取得
        return mRadioHistoricalData;
    }

    // -------------------------------------------------------------------------
    /*!
        AudioSource取得応答の設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    public void setResponse(TmpReceiveData.ResponseInfo rcvInfo) {
        //保持
        mResponse.set(rcvInfo);
    }

    public TmpReceiveData.ResponseInfo getResponse() {
        //取得
        return mResponse;
    }

    // -------------------------------------------------------------------------
    /*!
        CurrentStation情報取得応答の設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    public void setCurrentStation(StationInfoForDiag rcvInfo) {
        //保持
        mCurrentStation = rcvInfo;
    }

    public StationInfoForDiag getCurrentStation() {
        //取得
        return mCurrentStation;
    }

    // -------------------------------------------------------------------------
    /*!
        Diag要求結果通知の設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    public void setDiagRequestResult(TmpReceiveData.DiagRequestResultInfo rcvInfo) {
        //保持
        mDiagRequestResult.set(rcvInfo);
    }

    public TmpReceiveData.DiagRequestResultInfo getDiagRequestResult() {
        //取得
        return mDiagRequestResult;
    }

    /**
     *  FM受信品質取得応答の設定、取得.
     *
     * @see            "-"
     */
    public void setSignalQualityFm(List<DiagFmSignalQuality> rcvInfo) {
        //保持
        mSignalQualityFm.clear();
        mSignalQualityFm.addAll(rcvInfo);
    }

    public List<DiagFmSignalQuality> getSignalQualityFm() {
        //取得
        return mSignalQualityFm;
    }

    /**
     *  AM受信品質取得応答の設定、取得.
     *
     * @see            "-"
     */
    public void setSignalQualityAm(List<DiagAmSignalQuality> rcvInfo) {
        //保持
        mSignalQualityAm.clear();
        mSignalQualityAm.addAll(rcvInfo);
    }

    public List<DiagAmSignalQuality> getSignalQualityAm() {
        //取得
        return mSignalQualityAm;
    }

    /**
     *  DAB受信品質取得応答の設定、取得.
     *
     * @see            "-"
     */
    public void setSignalQualityDab(List<DiagDabSignalQuality> rcvInfo) {
        //保持
        mSignalQualityDab.clear();
        mSignalQualityDab.addAll(rcvInfo);
    }

    public List<DiagDabSignalQuality> getSignalQualityDab() {
        //取得
        return mSignalQualityDab;
    }

    /**
     *  Pellet通知の設定、取得.
     *
     * @see            "-"
     */
    public void setNotifyPellet(List<Integer> pellet) {
        //保持
        mNotifyPellet.clear();
        mNotifyPellet.addAll(pellet);
    }

    public List<Integer> getNotifyPellet() {
        //取得
        return mNotifyPellet;
    }

    /**
     *  IndicationCode通知の設定、取得.
     *
     * @see            "-"
     */
    public void setNotifyIndicationCode(int indicationCode) {
        //保持
        mNotifyIndicationCode = indicationCode;
    }

    public int getNotifyIndicationCode() {
        //取得
        return mNotifyIndicationCode;
    }

    /**
     *  packageIndexの設定、取得.
     *
     * @see            "-"
     */
    public void setPackageIndex(int packageIndex) {
        //保持
        mPackageIndex = packageIndex;
    }

    public int getPackageIndex() {
        //取得
        return mPackageIndex;
    }

    /**
     *  VSMのnotifyStatus通知の設定、取得.
     *
     * @see            "-"
     */
    public void setVsmNotifyStatus(int value) {
        //保持
        mVsmNotifyStatus = value;
    }

    public int getVsmNotifyStatus() {
        //取得
        return mVsmNotifyStatus;
    }

    /**
     *  FOTA onResultコールバックの設定、取得.
     *
     * @see            "-"
     */
    public void setFotaOnResult(byte type) {
        //保持
        mFotaOnResult = type;
    }

    public byte getFotaOnResult() {
        //取得
        return mFotaOnResult;
    }

}
