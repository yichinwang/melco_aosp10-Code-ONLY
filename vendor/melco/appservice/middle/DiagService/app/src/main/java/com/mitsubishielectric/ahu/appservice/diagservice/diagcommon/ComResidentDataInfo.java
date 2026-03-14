/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import android.location.GnssStatus;
import android.location.Location;
import android.location.LocationManager;

import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaDiagInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;

import com.tomtom.navinfo.INavInfoService;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComResidentDataInfoクラス.
 *<p></p>
 *    note    System停止時に初期化されないデータを管理する
 */
@SuppressWarnings({"unused", "CanBeFinal"})
public class ComResidentDataInfo {
    // *****************************************************************************
    // 定数定義
    public static final int COM_FUNC_START_INFO_OFF      = (0x00000000);                      //全機能停止
    public static final int COM_FUNC_START_INFO_CONTROL  = (0x00000001);                      //DiagControl
    public static final int COM_FUNC_START_INFO_SESSION  = (0x00000002);                      //DiagSession
    public static final int COM_FUNC_START_INFO_CMD_BASE = (0x00000004);                      //DiagCmdBase
    public static final int COM_FUNC_START_INFO_CMD_EXT1 = (0x00000008);                      //DiagCmdExt1
    public static final int COM_FUNC_START_INFO_CMD_EXT2 = (0x00000010);                      //DiagCmdExt2
    public static final int COM_FUNC_START_INFO_ALL_FIN  = (COM_FUNC_START_INFO_CONTROL
                                                                    | COM_FUNC_START_INFO_SESSION
                                                                    | COM_FUNC_START_INFO_CMD_BASE
                                                                    | COM_FUNC_START_INFO_CMD_EXT1
                                                                    | COM_FUNC_START_INFO_CMD_EXT2);      //全機能開始

    @SuppressWarnings("WeakerAccess")
    public static final int COM_SESSION_REQ_INFO_OFF       = (0x00000000);                      //Diagセッション要求未完了
    public static final int COM_SESSION_REQ_INFO_SESSION   = (0x00000001);                      //DiagSession
    public static final int COM_SESSION_REQ_INFO_CMD_BASE  = (0x00000002);                      //DiagSCmdBase
    public static final int COM_SESSION_REQ_INFO_ALL_FIN  = (COM_SESSION_REQ_INFO_SESSION
                                                                   | COM_SESSION_REQ_INFO_CMD_BASE);      //全機能完了


    // *****************************************************************************
    // クラス定義
    //TouchScreenTest結果情報
    public static class DiagTouchScreenTestResultInfo {
        Byte mLeftPointResult = ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NONE;     //Left point結果
        Byte mRightPointResult = ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NONE;    //Right point結果

        //コンストラクタ
        public DiagTouchScreenTestResultInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        @SuppressWarnings("WeakerAccess")
        public void clear() {
            mLeftPointResult = 0;
            mRightPointResult = 0;
        }

        //データ設定(一括)
        /**
         * variable set.
         *
         * @param resultInfo result info
         */
        @SuppressWarnings("WeakerAccess")
        public void set(DiagTouchScreenTestResultInfo resultInfo) {
            clear();                                    //格納用領域クリア
            mLeftPointResult = resultInfo.mLeftPointResult;      //Left point結果
            mRightPointResult = resultInfo.mRightPointResult;    //Right point結果
        }

        //データ設定(LeftPointのみ)
        /**
         * variable set.
         *
         * @param result result info
         */
        public void setLeftPointResult(Byte result) {
            mLeftPointResult = result;      //Left point結果
        }

        //データ設定(RightPointのみ)
        /**
         * variable set.
         *
         * @param result result info
         */
        public void setRightPointResult(Byte result) {
            mRightPointResult = result;      //Right point結果
        }
    }

    //表示中Popup情報
    public static class DiagPopupInfo {
        int mReceiptNumber = ComDefine.COM_DIAG_INVALID_RECEIPT_NUM; //ReceiptNumber

        //コンストラクタ
        public DiagPopupInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mReceiptNumber = ComDefine.COM_DIAG_INVALID_RECEIPT_NUM;
        }

        //データ設定(一括)
        /**
         * variable set.
         *
         * @param info 表示中Popup情報
         */
        public void set(DiagPopupInfo info) {
            clear(); //格納用領域クリア
            mReceiptNumber = info.mReceiptNumber; //ReceiptNumber
        }

        //データ設定(ReceiptNumberのみ)
        /**
         * variable set.
         *
         * @param receiptNumber result info
         */
        public void setReceiptNumber(int receiptNumber) {
            mReceiptNumber = receiptNumber; //ReceiptNumber
        }

        //データ取得(ReceiptNumberのみ)
        /**
         * variable get.
         *
         */
        public int getReceiptNumber() {
            return mReceiptNumber; //ReceiptNumber
        }
    }

    //画面情報
    public static class DiagScreenInfo {
        int mScreenWidth = 0; //画面幅
        int mScreenHeight = 0; //画面高さ
        int mScreenSize = ComDefine.COM_SCREENSIZE_DEFAULT; //画面サイズ

        //コンストラクタ
        public DiagScreenInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mScreenWidth = 0; //画面幅
            mScreenHeight = 0; //画面高さ
            mScreenSize = ComDefine.COM_SCREENSIZE_DEFAULT; //画面サイズ
        }

        //データ設定(一括)
        /**
         * variable set.
         *
         * @param info 画面情報
         */
        public void set(DiagScreenInfo info) {
            clear(); //格納用領域クリア
            mScreenWidth = info.mScreenWidth; //画面幅
            mScreenHeight = info.mScreenHeight; //画面高さ
            mScreenSize = info.mScreenSize; //画面サイズ
        }

        //データ設定(画面幅のみ)
        /**
         * variable set.
         *
         * @param screenWidth result info
         */
        public void setScreenWidth(int screenWidth) {
            mScreenWidth = screenWidth; //画面幅
        }

        //データ取得(画面幅のみ)
        /**
         * variable get.
         *
         */
        public int getScreenWidth() {
            return mScreenWidth; //画面幅
        }

        //データ設定(画面高さのみ)
        /**
         * variable set.
         *
         * @param screenHeight result info
         */
        public void setScreenHeight(int screenHeight) {
            mScreenHeight = screenHeight; //画面高さ
        }

        //データ取得(画面高さのみ)
        /**
         * variable get.
         *
         */
        public int getScreenHeight() {
            return mScreenHeight; //画面高さ
        }

        //データ設定(画面サイズのみ)
        /**
         * variable set.
         *
         * @param screenSize result info
         */
        public void setScreenSize(int screenSize) {
            mScreenSize = screenSize; //画面サイズ
        }

        //データ取得(画面サイズのみ)
        /**
         * variable get.
         *
         */
        public int getScreenSize() {
            return mScreenSize; //画面サイズ
        }
    }

    //PartsNumber用管理クラス
    public static class DiagPartsNumberInfo {
        public String mModelCode;
        public String mCodepEcuPN;
        public String mCodepSwPN;
        public String mEbomEcuPN;
        public String mEbomSwPN;
        public byte mSxmPresence;

        /**
         * コンストラクタ.
         **/
        public DiagPartsNumberInfo() {
            clear();
        }

        /**
         * クリア(初期値設定).
         **/
        public void clear() {
            mModelCode  = "";
            mCodepEcuPN = "";
            mCodepSwPN  = "";
            mEbomEcuPN  = "";
            mEbomSwPN   = "";
            mSxmPresence = 0;
        }

        /**
         * 設定.
         **/
        public void set(DiagPartsNumberInfo info) {
            clear(); //格納用領域クリア
            mModelCode   = info.mModelCode;
            mCodepEcuPN  = info.mCodepEcuPN;
            mCodepSwPN   = info.mCodepSwPN;
            mEbomEcuPN   = info.mEbomEcuPN;
            mEbomSwPN    = info.mEbomSwPN;
            mSxmPresence = info.mSxmPresence;
        }

        /**
         * 取得.
         **/
        public String getModelCode() {
            return mModelCode;
        }

        public String getCodeEcuPN() {
            return mCodepEcuPN;
        }

        public String getCodepSwPN() {
            return mCodepSwPN;
        }

        public String getEbomEcuPN() {
            return mEbomEcuPN;
        }

        public String getEbomSwPN() {
            return mEbomSwPN;
        }
        
        public byte getSxmPresence() {
            return mSxmPresence;
        }


        /**
         * ログ出力.
         **/
        public void outLog() {
            ComUtil.outputDebug("mModelCode <" + mModelCode + ">, "
                    + "mCodepEcuPN[" + mCodepEcuPN + "], "
                    + "mCodepSwPN[" + mCodepSwPN  + "], "
                    + "mEbomEcuPN[" + mEbomEcuPN  + "], "
                    + "mEbomSwPN[" + mEbomSwPN   + "],"
                    + "mSxmPresence[" + mSxmPresence + "]");
        }
    }

    // *****************************************************************************
    // メンバ変数
    @SuppressWarnings({"FieldCanBeLocal", "unused"})
    private Location mLocation;        //Location情報
    private int mFuncStartInfo;       //全機能開始停止情報
    private IRadioServiceInterface mRadioServiceInterface; //IRadioServiceInterface
    private IRadioServiceDiagCallback mRadioServiceDiagCallback; //IRadioServiceDiagCallback
    private IMediaDiagInterface mMediaDiagInterface; //IMediaDiagInterface
    private IPhoneService mPhoneService; //IPhoneService
    private IDeviceManagerService mDeviceManagerService; //IDeviceManagerService
    private ISiriusxmServiceInterface mSiriusxmServiceInterface;
    private ISiriusxmDiagnosticInterface mSiriusxmDiagnosticInterface;
    @SuppressWarnings("rawtypes")
    private AudioModeManager.Callback mAudioCallBack;
    private GnssStatus mGnssStatus;
    private String mNmeaMessage;
    private int mDiagHmiFuncInfo;   //実施中HMI機能情報
    private final DiagTouchScreenTestResultInfo mDiagTouchScreenTestResultInfo;   //TouchScreenTest結果情報
    private int mSessionReqInfo;       //Diagセッション要求完了情報
    private NormalRvcServiceInterface mNormalRvcServiceInterface; //NormalRvcServiceInterface(Camera)
    private LocationManager mLocationManager; //LocationManager
    @SuppressWarnings("FieldMayBeFinal")
    private DiagPopupInfo mDiagPopupInfo; //表示中Popup情報
    @SuppressWarnings("FieldMayBeFinal")
    private DiagScreenInfo mDiagScreenInfo; //画面情報
    private final DiagPartsNumberInfo mDiagPartsNumberInfo; // PartsNumber情報
    private ISystemSettingServiceInterface mSystemSettingServiceInterface; // SystemSettingsServiceIF
    private INavInfoService mNavInfoService; // NaviInfoService
	private int mVcpuCanArchi;                        // V-CPUから受信したCAN Archi情報
	private int mTbmConnectionStatus; // TBM接続状態 (1:Occur, 2:Restore, 3:NotTested)
	private int[] mDiagUmhPortDtcStatus;     // USBMediaPortDTC状態
	private boolean[] mDiagUmhPortSendFlg;   // USBMediaPortDTC送信Flag(true:送信する、false:送信しない)
	private byte mDiagUmhPortAvailableNum; // 有効USB MediaPort数
    private int mMapCompatibleDtcStatus; // 地図互換DTC状態(1:Occur, 2:Restore, 3:NotTested)
	private boolean mVcCanArchiPnet;     // VehicleConfigのPnet判断 (true: PNet, false: PNet以外)
    private IFeatureSetService mFeatureSetService; // FeatureSetService
	private IVsmServiceInterface mVsmServiceInterface; //VsmServiceInterface
    private IUpdateStatusService mUpdateStatusService; // UpdateStatusService
    private boolean mIsGen5;     // Gen5判定フラグ(true:Gen5, false:Gen4)


    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final ComResidentDataInfo M_THISINSTANCE = new ComResidentDataInfo();

    /**
     * コンストラクタ.
     *
     * @see            "-"
     */
    @SuppressWarnings("WeakerAccess")
    public ComResidentDataInfo() {
        //初期化
        mFuncStartInfo = COM_FUNC_START_INFO_OFF;
        mDiagHmiFuncInfo = ComDefine.COM_DIAG_HMI_NONE;
        mDiagTouchScreenTestResultInfo = new DiagTouchScreenTestResultInfo();
        mDiagTouchScreenTestResultInfo.setLeftPointResult(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NONE);
        mDiagTouchScreenTestResultInfo.setRightPointResult(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NONE);
        clearSessionReqInfo();
        mLocationManager = null;
        mDiagPopupInfo = new DiagPopupInfo();
        mDiagPopupInfo.clear();
        mDiagScreenInfo = new DiagScreenInfo();
        mDiagScreenInfo.clear();
        mDiagPartsNumberInfo = new DiagPartsNumberInfo();
        mSystemSettingServiceInterface = null;
        mNavInfoService = null;
    	mVcpuCanArchi = 0xFF;
        mTbmConnectionStatus = ComDefine.COM_DIAG_DTC_NOT_TESTED;
        mDiagUmhPortDtcStatus = new int[ComDefine.COM_DIAG_UMH_PORT_DTC_NUM];
        mDiagUmhPortDtcStatus[0] = ComDefine.COM_DIAG_DTC_NOT_TESTED;
        mDiagUmhPortDtcStatus[1] = ComDefine.COM_DIAG_DTC_NOT_TESTED;
        mDiagUmhPortDtcStatus[2] = ComDefine.COM_DIAG_DTC_NOT_TESTED;
        mDiagUmhPortDtcStatus[3] = ComDefine.COM_DIAG_DTC_NOT_TESTED;
        mDiagUmhPortSendFlg = new boolean[ComDefine.COM_DIAG_UMH_PORT_DTC_NUM];
        mDiagUmhPortSendFlg[0] = false;
        mDiagUmhPortSendFlg[1] = false;
        mDiagUmhPortSendFlg[2] = false;
        mDiagUmhPortSendFlg[3] = false;
        mDiagUmhPortAvailableNum = 0;
        mMapCompatibleDtcStatus = ComDefine.COM_DIAG_DTC_NOT_TESTED;
        mVcCanArchiPnet = false;
        mFeatureSetService = null;
        mVsmServiceInterface = null;
        mUpdateStatusService = null;
        mRadioServiceInterface = null;
        mMediaDiagInterface = null;
        mPhoneService = null;
        mDeviceManagerService = null;
        mSiriusxmServiceInterface = null;
        mSiriusxmDiagnosticInterface = null;
        mIsGen5 = false;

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
    public static ComResidentDataInfo getInstance() {
        return M_THISINSTANCE;
    }

    // -------------------------------------------------------------------------
    /*!
        Location情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setLocationInfo(Location location) {
        //保持
        mLocation = location;
    }

    public Location getLocationInfo() {
        //取得
        return mLocation;
    }

    // -------------------------------------------------------------------------
    /*!
        全機能開始停止情報初期化、設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings("unused")
    public void clearFuncStartEndInfo() {
        //初期化
        mFuncStartInfo = COM_FUNC_START_INFO_OFF;
    }

    public void setFuncStartInfo(int info) {
        //開始設定
        mFuncStartInfo |= info;
    }

    public void setFuncEndInfo(int info) {
        //終了設定
        mFuncStartInfo &= ~info;
    }

    public int getFuncStartEndInfo() {
        //取得
        return mFuncStartInfo;
    }

    // -------------------------------------------------------------------------
    /*!
        IRadioServiceInterface情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setRadioServiceInterface(IRadioServiceInterface callback) {
        //保持
        mRadioServiceInterface = callback;
    }

    public IRadioServiceInterface getRadioServiceInterface() {
        //取得
        return mRadioServiceInterface;
    }

    // -------------------------------------------------------------------------
    /*!
        IRadioServiceDiagCallback情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setRadioServiceDiagCallback(IRadioServiceDiagCallback callback) {
        //保持
        mRadioServiceDiagCallback = callback;
    }

    public IRadioServiceDiagCallback getRadioServiceDiagCallback() {
        //取得
        return mRadioServiceDiagCallback;
    }

    // -------------------------------------------------------------------------
    /*!
        AudioModeManager Callback情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setAudioCallback(@SuppressWarnings("rawtypes") AudioModeManager.Callback callback) {
        //保持
        mAudioCallBack = callback;
    }

    @SuppressWarnings("rawtypes")
    public AudioModeManager.Callback getAudioCallback() {
        //取得
        return mAudioCallBack;
    }

    // -------------------------------------------------------------------------
    /*!
        IMediaDiagInterface情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    public void setMediaDiagInterface(IMediaDiagInterface callback) {
        //保持
        mMediaDiagInterface = callback;
    }

    public IMediaDiagInterface getMediaDiagInterface() {
        //取得
        return mMediaDiagInterface;
    }

    // -------------------------------------------------------------------------
    /*!
        IPhoneService情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    public void setPhoneService(IPhoneService callback) {
        //保持
        mPhoneService = callback;
    }

    public IPhoneService getPhoneService() {
        //取得
        return mPhoneService;
    }

    // -------------------------------------------------------------------------
    /*!
        IDeviceManagerService情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    public void setDeviceManagerService(IDeviceManagerService callback) {
        //保持
        mDeviceManagerService = callback;
    }

    public IDeviceManagerService getDeviceManagerService() {
        //取得
        return mDeviceManagerService;
    }

    // -------------------------------------------------------------------------
    /*!
        ISiriusxmServiceInterface情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    public void setSiriusxmServiceInterface(ISiriusxmServiceInterface callback) {
        //保持
        mSiriusxmServiceInterface = callback;
    }

    public ISiriusxmServiceInterface getSiriusxmServiceInterface() {
        //取得
        return mSiriusxmServiceInterface;
    }

    // -------------------------------------------------------------------------
    /*!
        ISiriusxmServiceInterface情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    public void setSiriusxmDiagnosticInterface(ISiriusxmDiagnosticInterface callback) {
        //保持
        mSiriusxmDiagnosticInterface = callback;
    }

    public ISiriusxmDiagnosticInterface getSiriusxmDiagnosticInterface() {
        //取得
        return mSiriusxmDiagnosticInterface;
    }

    // -------------------------------------------------------------------------
    /*!
        GnssStatus情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setGnssStatus(GnssStatus status) {
        //保持
        mGnssStatus = status;
    }

    public GnssStatus getGnssStatus() {
        //取得
        return mGnssStatus;
    }

    // -------------------------------------------------------------------------
    /*!
        NMEAMessage情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public void setNmeaMessage(String message) {
        //保持
        mNmeaMessage = message;
    }

    public String getNmeaMessage() {
        //取得
        return mNmeaMessage;
    }

    // -------------------------------------------------------------------------
    /*!
        TouchScreenTest結果情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2019/xx/xx        H.Kawabata
    */
    public void setDiagTouchScreenTestResultInfo(DiagTouchScreenTestResultInfo resultInfo) {
        //保持
        mDiagTouchScreenTestResultInfo.set(resultInfo);
    }

    @SuppressWarnings("unused")
    public DiagTouchScreenTestResultInfo getDiagTouchScreenTestResultInfo() {
        //取得
        return mDiagTouchScreenTestResultInfo;
    }

    public void setDiagTouchScreenTestLeftPointResult(Byte result) {
        //保持
        mDiagTouchScreenTestResultInfo.setLeftPointResult(result);
    }

    public Byte getDiagTouchScreenTestLeftPointResult() {
        //取得
        return mDiagTouchScreenTestResultInfo.mLeftPointResult;
    }

    public void setDiagTouchScreenTestRightPointResult(Byte result) {
        //保持
        mDiagTouchScreenTestResultInfo.setRightPointResult(result);
    }

    public Byte getDiagTouchScreenTestRightPointResult() {
        //取得
        return mDiagTouchScreenTestResultInfo.mRightPointResult;
    }

    // -------------------------------------------------------------------------
    /*!
        実施中HMI機能情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2019/xx/xx        H.Kawabata
    */
    public void setDiagHmiFuncInfo(int info) {
        //保持
        mDiagHmiFuncInfo = info;
    }

    public int getDiagHmiFuncInfo() {
        //取得
        return mDiagHmiFuncInfo;
    }

    // -------------------------------------------------------------------------
    /*!
        Diagセッション完了情報初期化、設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    public void clearSessionReqInfo() {
        //初期化
        mSessionReqInfo = COM_SESSION_REQ_INFO_OFF;
    }

    public void setSessionReqOnInfo(int info) {
        //開始設定
        mSessionReqInfo |= info;
    }

    public void setSessionReqOffInfo(int info) {
        //終了設定
        mSessionReqInfo &= ~info;
    }

    public int getSessionReqInfo() {
        //取得
        return mSessionReqInfo;
    }

    // -------------------------------------------------------------------------
    /*!
        NormalRvcServiceInterface情報設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    public void setNormalRvcServiceInterface(NormalRvcServiceInterface callback) {
        //保持
        mNormalRvcServiceInterface = callback;
    }

    public NormalRvcServiceInterface getNormalRvcServiceInterface() {
        //取得
        return mNormalRvcServiceInterface;
    }

    // -------------------------------------------------------------------------
    /*!
        LocationManager設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    public void setLocationManager(LocationManager inst) {
        //保持
        mLocationManager = inst;
    }

    public LocationManager getLocationManager() {
        //取得
        return mLocationManager;
    }

    // -------------------------------------------------------------------------
    /*!
        表示中Popup情報設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2019/xx/xx        H.Kawabata
    */
    public void setDiagPopupInfo(DiagPopupInfo popupInfo) {
        //保持
        mDiagPopupInfo.set(popupInfo);
    }

    public DiagPopupInfo getDiagPopupInfo() {
        //取得
        return mDiagPopupInfo;
    }

    public void setDiagPopupInfoReceiptNumber(int receiptNumber) {
        //保持
        mDiagPopupInfo.setReceiptNumber(receiptNumber);
    }

    public int getDiagPopupInfoReceiptNumber() {
        //取得
        return mDiagPopupInfo.getReceiptNumber();
    }

    // -------------------------------------------------------------------------
    /*!
        画面情報設定、取得
        @param          -
        @return         -
        @note
        @history        Date            Name            Note
                        2019/xx/xx        H.Kawabata
    */
    public void setDiagScreenInfo(DiagScreenInfo screenInfo) {
        //保持
        mDiagScreenInfo.set(screenInfo);
    }

    public DiagScreenInfo getDiagScreenInfo() {
        //取得
        return mDiagScreenInfo;
    }

    public void setDiagScreenInfoForWidth(int width) {
        //保持
        mDiagScreenInfo.setScreenWidth(width);
    }

    public int getDiagScreenInfoForWidth() {
        //取得
        return mDiagScreenInfo.getScreenWidth();
    }

    public void setDiagScreenInfoForHeight(int height) {
        //保持
        mDiagScreenInfo.setScreenHeight(height);
    }

    public int getDiagScreenInfoForHeight() {
        //取得
        return mDiagScreenInfo.getScreenHeight();
    }

    public void setDiagScreenInfoForSize(int size) {
        //保持
        mDiagScreenInfo.setScreenSize(size);
    }

    public int getDiagScreenInfoForSize() {
        //取得
        return mDiagScreenInfo.getScreenSize();
    }

    //初期化
    public void initDiagScreenInfo() {
        //初期化
        mDiagScreenInfo.clear();
    }

    /**
     * PartsNumber情報設定、取得.
     *
     * @param pnInfo PartsNumber情報
     */
    public void setDiagPartsNumberInfo(DiagPartsNumberInfo pnInfo) {
        //保持
        mDiagPartsNumberInfo.set(pnInfo);
        //デバッグ用ログ
        //mDiagPartsNumberInfo.outLog();
    }

    public DiagPartsNumberInfo getDiagPartsNumberInfo() {
        //取得
        return mDiagPartsNumberInfo;
    }


    public String getDiagPartsNumberInfoForModelCode() {
        //取得
        return mDiagPartsNumberInfo.getModelCode();
    }

    public String getDiagPartsNumberInfoForCodeEcuPN() {
        //取得
        return mDiagPartsNumberInfo.getCodeEcuPN();
    }

    public String getDiagPartsNumberInfoForCodepSwPN() {
        //取得
        return mDiagPartsNumberInfo.getCodepSwPN();
    }

    public String getDiagPartsNumberInfoForEbomEcuPN() {
        //取得
        return mDiagPartsNumberInfo.getEbomEcuPN();
    }

    public String getDiagPartsNumberInfoForEbomSwPN() {
        //取得
        return mDiagPartsNumberInfo.getEbomSwPN();
    }

    public byte getDiagPartsNumberInfoForSxmPresence() {
        //取得
        return mDiagPartsNumberInfo.getSxmPresence();
    }

    // -------------------------------------------------------------------------
    /*!
        SystemSettingServiceInterface情報設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2020/xx/xx      K.Matsuo
    */
    public void setSystemSettingServiceInterface(ISystemSettingServiceInterface systemInterface ) {
        //保持
        mSystemSettingServiceInterface = systemInterface;
    }

    public ISystemSettingServiceInterface getSystemSettingServiceInterface() {
        //取得
        return mSystemSettingServiceInterface;
    }

    // -------------------------------------------------------------------------
    /*!
        NaviInfoService情報設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2020/10/29      K.Matsuo
    */
    public void setNaviInfoService(INavInfoService naviInfoService ) {
        //保持
        mNavInfoService = naviInfoService;
    }

    public INavInfoService getNaviInfoService() {
        //取得
        return mNavInfoService;
    }

    // -------------------------------------------------------------------------
    /*!
        V-CPU CAN Archi設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2020/09/15      K.Matsuo
    */
    public void setVcpuCanArchi(int canArchi) {
        //保持
        mVcpuCanArchi = canArchi;
    }

    public int getVcpuCanArchi() {
        //取得
        return mVcpuCanArchi;
    }

   // -------------------------------------------------------------------------
    /*!
        TBM接続状態設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/09/01      K.Matsuo
    */
    public void setTbmConnectionStatus(int status) {
        //保持
        mTbmConnectionStatus = status;
    }

    public int getTbmConnectionStatus() {
        //取得
        return mTbmConnectionStatus;
    }

    // -------------------------------------------------------------------------
    /*!
        USBMediaHubPortDtc態設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/09/09      K.Matsuo
    */
    public void setUmhPortDtcStatus(int port_num, int status) {
        //保持
        mDiagUmhPortDtcStatus[port_num] = status;
    }

    public int getUmhPortDtcStatus(int port_num) {
        //取得
        return mDiagUmhPortDtcStatus[port_num];
    }

    // -------------------------------------------------------------------------
    /*!
        USBMediaHubPortDtc送信フラグ設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/09/10      K.Matsuo
    */
    public void setUmhPortDtcSendFlg(int port_num, boolean flg) {
        //保持
        mDiagUmhPortSendFlg[port_num] = flg;
    }

    public boolean getUmhPortDtcSendFlg(int port_num) {
        //取得
        return mDiagUmhPortSendFlg[port_num];
    }

    // -------------------------------------------------------------------------
    /*!
        有効USBMediaHubPort数設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/09/09      K.Matsuo
    */
    public void setUmhPortAvailableNum(byte num) {
        //保持
        mDiagUmhPortAvailableNum = num;
    }

    public byte getUmhPortAvailableNum() {
        //取得
        return mDiagUmhPortAvailableNum;
    }

    // -------------------------------------------------------------------------
    /*!
        地図互換性DTC状態設定、取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2020/11/13      K.Matsuo
    */
    public void setMapCompatibleDtcStatus(int status) {
        //保持
        mMapCompatibleDtcStatus = status;
    }

    public int getMapCompatibleDtcStatus() {
        //取得
        return mMapCompatibleDtcStatus;
    }

    // -------------------------------------------------------------------------
    /*!
        VehicleCOnfig CAN Archi設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2020/11/19      K.Matsuo
    */
    public void setVcCanArchiPnet(boolean canArchi) {
        //保持
        mVcCanArchiPnet = canArchi;
    }

    public boolean getVcCanArchiPnet() {
        //取得
        return mVcCanArchiPnet;
    }

    // -------------------------------------------------------------------------
    /*!
        FeatureSetService情報設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2020/12/23      K.Matsuo
    */
    public void setFeatureSetService(IFeatureSetService featureSetService ) {
        //保持
        mFeatureSetService = featureSetService;
    }

    public IFeatureSetService getFeatureSetService() {
        //取得
        return mFeatureSetService;
    }

    // -------------------------------------------------------------------------
    /*!
        VsmServiceInterface情報設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2021/03./25     K.Matsuo
    */
    public void setVsmServiceInterface(IVsmServiceInterface vsmServiceInterface ) {
        //保持
        mVsmServiceInterface = vsmServiceInterface;
    }

    public IVsmServiceInterface getVsmServiceInterface() {
        //取得
        return mVsmServiceInterface;
    }

    // -------------------------------------------------------------------------
    /*!
        UpdateStatusService情報設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2021/10/21      K.Matsuo
    */
    public void setUpdateStatusService(IUpdateStatusService UpdateStatusService ) {
        //保持
        mUpdateStatusService = UpdateStatusService;
    }

    public IUpdateStatusService getUpdateStatusService() {
        //取得
        return mUpdateStatusService;
    }

    // -------------------------------------------------------------------------
    /*!
        Gen5判定フラグ設定、取得
        @param            -
        @return           -
        @note
        @history        Date            Name            Note
                        2022/10/03      K.Matsuo
    */
    public void setIsGen5(boolean isGen5) {
        //保持
        mIsGen5 = isGen5;
    }

    public boolean getIsGen5() {
        //取得
        return mIsGen5;
    }

}
