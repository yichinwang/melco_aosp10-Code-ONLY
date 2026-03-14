/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO

import android.location.GnssStatus;
import android.location.Location;
import android.location.LocationManager;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;

import java.util.ArrayList;
import java.util.List;

/** TmpRecieveDataクラス.
 *<p></p>
 *    note    テンポラリ情報管理
 *          イベントの付加データ等を一時的に管理する
 */
@SuppressWarnings("ALL")
public class TmpReceiveData {

    public static class ResponseInfo {
        public Throwable mException = null;           //exception
        public int mValue = 0;                        //AudioSourceId

        //コンストラクタ
        public ResponseInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mException = null;
            mValue = 0;
        }

        //データ設定
        /**
         * variable set.
         *
         * @param rcvInfo receive info
         */
        public void set(ResponseInfo rcvInfo) {
            clear();                                     //格納用領域クリア
            mException = rcvInfo.mException;             //結果
            mValue = rcvInfo.mValue;                     //AudioSourceId
        }
    }

    public static class DiagRequestResultInfo {
        public int mResult = 0;                              //結果
        public int mTypeRequest = 0;                        //リクエストタイプ

        //コンストラクタ
        public DiagRequestResultInfo() {
            clear();
        }

        /**
         * variable clear.
         *
         */
        public void clear() {
            mResult = 0;
            mTypeRequest = 0;
        }

        //データ設定
        /**
         * variable set.
         *
         * @param rcvInfo receive info
         */
        public void set(DiagRequestResultInfo rcvInfo) {
            clear();                                    //格納用領域クリア
            mResult = rcvInfo.mResult;                //結果
            mTypeRequest = rcvInfo.mTypeRequest;    //リクエストタイプ
        }
    }

    private Location mOnLocationInfo;            //Locationデータ
    private int mOnReceiveEvent;                //受信イベントデータ
    //private CpuCommand mOnReceiveCmd;            //受信コマンドデータ
    private CpuCommand mOnReceiveCmdD201;       //受信コマンドデータ@Diag要求(0xD201)
    private CpuCommand mOnReceiveCmdD283;       //受信コマンドデータ@Diag応答受信通知(0xD283)
    private CpuCommand mOnReceiveCmdD204;       //受信コマンドデータ@Diag session request(0xD204)
    private CpuCommand mOnReceiveCmdD288;       //受信コマンドデータ@ProxiData取得応答(0xD288)
    private CpuCommand mOnReceiveCmdD289;       //受信コマンドデータ@ECU Number応答(0xD289)
    private CpuCommand mOnReceiveCmd8580;       //受信コマンドデータ@INTERACTION status notification(0x8580)
    private CpuCommand mOnReceiveCmdD28D;       //受信コマンドデータ@PNet Configuration Data通知(0xD28D)
    private CpuCommand mOnReceiveCmdD28E;       //受信コマンドデータ@V-CPU CAN Archi Type通知(0xD28E)
    private CpuCommand mOnReceiveCmdD286;       //受信コマンドデータ@DTC Clear notification(V->M Request)(0xD286)
    private CpuCommand mOnReceiveCmdD287;       //受信コマンドデータ@DTC General enable condition notification (V->M Request)(0xD287)
	
    private int mOnModeStart;                    //DiagMode開始応答(結果)
    private int mOnModeEnd;                        //DiagMode終了応答(結果)
    private ResponseInfo mOnResponse;              //(外)AudioSource取得応答
    private DiagRequestResultInfo mOnDiagRequestResult; //Diag要求結果通知
    private List<DiagFmSignalQuality> mOnSignalQualityFm; //FM受信品質取得応答
    private List<DiagAmSignalQuality> mOnSignalQualityAm; //AM受信品質取得応答
    private List<DiagDabSignalQuality> mOnSignalQualityDab; //DAB受信品質取得応答
    private StationInfoForDiag mOnCurrentStation;         //CurrentStation情報取得応答
    private List<DiagHistoricalData> mOnRadioHistoricalData; //ラジオ受信時間取得応答
    private GnssStatus mGnssStatus; //GnssStatusデータ
    private String mNmeaMessage; //NMEA message
    private List<Integer> mOnNotifyPellet; //Pellet通知
    private int mOnNotifyIndicationCode; //IndicationCode通知
    private int mVsmNotifyStatus; // VSMのNotifyStatus通知
    private byte mFotaOnResult; // FOTA onResult通知
    private final Object mSyncOnLocationInfo;           //Locationデータ一時管理排他用オブジェクト
    //private final Object mSyncOnReceiveCmd;             //受信コマンドデータ一時管理排他用オブジェクト
    private final Object mSyncOnReceiveCmdD201; //受信コマンドデータ一時管理排他用オブジェクト@Diag要求(0xD201)
    private final Object mSyncOnReceiveCmdD283; //受信コマンドデータ一時管理排他用オブジェクト@Diag応答受信通知(0xD283)
    private final Object mSyncOnReceiveCmdD204; //受信コマンドデータ一時管理排他用オブジェクト@Diag session request(0xD204)
    private final Object mSyncOnReceiveCmdD288; //受信コマンドデータ一時管理排他用オブジェクト@ProxiData取得応答(0xD288)
    private final Object mSyncOnReceiveCmdD289; //受信コマンドデータ一時管理排他用オブジェクト@ECU Number応答(0xD289)
    private final Object mSyncOnReceiveCmd8580; //受信コマンドデータ一時管理排他用オブジェクト@INTERACTION status notification(0x8580)
    private final Object mSyncOnReceiveCmdD28D; //受信コマンドデータ一時管理排他用オブジェクト@PNet Configuration Data通知(0xD28D)
    private final Object mSyncOnReceiveCmdD28E; //受信コマンドデータ一時管理排他用オブジェクト@V-CPU CAN Archi Type通知(0xD28E)
    private final Object mSyncOnModeStart;              //DiagMode開始応答(結果)一時管理排他用オブジェクト
    private final Object mSyncOnModeEnd;                //DiagMode終了応答(結果)一時管理排他用オブジェクト
    private final Object mSyncOnResponse;               //AudioSource取得応答一時管理排他用オブジェクト
    private final Object mSyncOnDiagRequestResult;      //Diag要求結果通知一時管理排他用オブジェクト
    private final Object mSyncOnSignalQualityFm;        //FM受信品質取得応答一時管理排他用オブジェクト
    private final Object mSyncOnSignalQualityAm;        //AM受信品質取得応答一時管理排他用オブジェクト
    private final Object mSyncOnSignalQualityDab;        //DAB受信品質取得応答一時管理排他用オブジェクト
    private final Object mSyncOnCurrentStation;         //CurrentStation情報取得応答一時管理排他用オブジェクト
    private final Object mSyncOnRadioHistoricalData;    //ラジオ受信時間取得応答一時管理排他用オブジェクト
    private final Object mSyncOnSatelliteStatusChanged; //GnssStatusデータ一時管理排他用オブジェクト
    private final Object mSyncOnNmeaMessage;            //Nmeaデータ一時管理排他用オブジェクト
    private final Object mSyncOnNotifyPellet;           //Pellet通知一時管理排他用オブジェクト
    private final Object mSyncOnNotifyIndicationCode; //IndicationCode通知一時管理排他用オブジェクト
    private final Object mSyncOnReceiveCmdD286; //受信コマンドデータ一時管理排他用オブジェクト@DTC Clear notification(V->M Request)(0xD286)
    private final Object mSyncOnReceiveCmdD287; //受信コマンドデータ一時管理排他用オブジェクト@DTC General enable condition notification (V->M Request)(0xD287)
    private final Object mSyncVsmNotifyStatus; //VSMのnotifyStatus通知一時管理排他用オブジェクト
    private final Object mSyncFotaOnResult;     //FOTAのonResult排他用オブジェクト

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final TmpReceiveData M_THISINSTANCE = new TmpReceiveData();

    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private TmpReceiveData() {
        //生成
        //mOnReceiveCmd = new CpuCommand();
        mOnReceiveCmdD201 = new CpuCommand();
        mOnReceiveCmdD283 = new CpuCommand();
        mOnReceiveCmdD204 = new CpuCommand();
        mOnReceiveCmdD288 = new CpuCommand();
        mOnReceiveCmdD289 = new CpuCommand();
        mOnReceiveCmd8580 = new CpuCommand();
        mOnReceiveCmdD28D = new CpuCommand();
        mOnReceiveCmdD28E = new CpuCommand();
        mOnReceiveCmdD286 = new CpuCommand();
        mOnReceiveCmdD287 = new CpuCommand();
        mOnLocationInfo = new Location(LocationManager.GPS_PROVIDER);
        mOnDiagRequestResult = new DiagRequestResultInfo();
        mOnSignalQualityFm = new ArrayList<DiagFmSignalQuality>();
        mOnSignalQualityAm = new ArrayList<DiagAmSignalQuality>();
        mOnSignalQualityDab = new ArrayList<DiagDabSignalQuality>();
        mOnCurrentStation = new StationInfoForDiag();
        mOnRadioHistoricalData = new ArrayList<DiagHistoricalData>();
        mOnResponse = new ResponseInfo();
        mOnNotifyPellet = new ArrayList<Integer>();
        //mFotaOnResult = new byte;
        mSyncOnLocationInfo = new Object();
        //mSyncOnReceiveCmd = new Object();
        mSyncOnReceiveCmdD201 = new Object();
        mSyncOnReceiveCmdD283 = new Object();
        mSyncOnReceiveCmdD204 = new Object();
        mSyncOnReceiveCmdD288 = new Object();
        mSyncOnReceiveCmdD289 = new Object();
        mSyncOnReceiveCmd8580 = new Object();
        mSyncOnReceiveCmdD28D = new Object();
        mSyncOnReceiveCmdD28E = new Object();
        mSyncOnModeStart = new Object();
        mSyncOnModeEnd = new Object();
        mSyncOnResponse = new Object();
        mSyncOnDiagRequestResult = new Object();
        mSyncOnSignalQualityFm = new Object();
        mSyncOnSignalQualityAm = new Object();
        mSyncOnSignalQualityDab = new Object();
        mSyncOnCurrentStation = new Object();
        mSyncOnRadioHistoricalData = new Object();
        mSyncOnSatelliteStatusChanged = new Object();
        mSyncOnNmeaMessage = new Object();
        mSyncOnNotifyPellet = new Object();
        mSyncOnNotifyIndicationCode = new Object();
        mSyncOnReceiveCmdD286 = new Object();
        mSyncOnReceiveCmdD287 = new Object();
        mSyncVsmNotifyStatus = new Object();
        mSyncFotaOnResult = new Object();

        initialize();        //全初期化
    }

    /**
     * 全データ初期化.
     *
     * @note            -
     */
    public void initialize() {
        if (mOnLocationInfo != null) {
            mOnLocationInfo.reset();
        }
        mOnReceiveEvent = 0;
        mOnModeStart = 0;
        mOnModeEnd = 0;
        mOnDiagRequestResult.clear();
        mNmeaMessage = "";
        mOnNotifyIndicationCode = 0;
        mVsmNotifyStatus = 0;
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
    public static TmpReceiveData getInstance() {
        return M_THISINSTANCE;
    }

    /**
     * Locationデータの一時管理(保持).
     *
     * @param location [in] Locationデータ
     * @see            "-"
     */
    public void setOnLocationInfo(Location location) {
        //保持
        //mOnLocationInfo = location;
        synchronized (mSyncOnLocationInfo) {
            mOnLocationInfo.set(location);
        }
    }

    /**
     * Locationデータの一時管理(取得).
     *
     * @see            "-"
     */
    public Location getOnLocationInfo() {
        //取得
        synchronized (mSyncOnLocationInfo) {
            return mOnLocationInfo;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        受信イベントデータの一時管理
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    /*
    public void setOnReceiveEvent(int event) {
        //保持
        mOnReceiveEvent = event;
    }

    public int getOnReceiveEvent() {
        //取得
        return mOnReceiveEvent;
    }
    */

    /**
     * 受信コマンドデータの一時管理(保持).
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    /*
    public void setOnReceiveCmd(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmd) {
            mOnReceiveCmd = command;
        }
    }
    */

    /**
     * 受信コマンドデータの一時管理(取得).
     *
     * @see            "-"
     */
    /*
    public CpuCommand getOnReceiveCmd() {
        //取得
        synchronized (mSyncOnReceiveCmd) {
            return mOnReceiveCmd;
        }
    }
    */

    /**
     * 受信コマンドデータの一時管理(保持)@Diag要求(0xD201).
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD201(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD201) {
            mOnReceiveCmdD201 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@Diag要求(0xD201).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD201() {
        //取得
        synchronized (mSyncOnReceiveCmdD201) {
            return mOnReceiveCmdD201;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@Diag応答受信通知(0xD283).
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD283(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD283) {
            mOnReceiveCmdD283 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@Diag応答受信通知(0xD283).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD283() {
        //取得
        synchronized (mSyncOnReceiveCmdD283) {
            return mOnReceiveCmdD283;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@Diag session request(0xD204).
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD204(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD204) {
            mOnReceiveCmdD204 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@Diag session request(0xD204).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD204() {
        //取得
        synchronized (mSyncOnReceiveCmdD204) {
            return mOnReceiveCmdD204;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@ProxiData取得応答(0xD288).
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD288(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD288) {
            mOnReceiveCmdD288 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@ProxiData取得応答(0xD288).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD288() {
        //取得
        synchronized (mSyncOnReceiveCmdD288) {
            return mOnReceiveCmdD288;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@ECU Number応答(0xD289).
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD289(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD289) {
            mOnReceiveCmdD289 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@ECU Number応答(0xD289).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD289() {
        //取得
        synchronized (mSyncOnReceiveCmdD289) {
            return mOnReceiveCmdD289;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@INTERACTION status notification(0x8580).
     *
     * @m command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmd8580(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmd8580) {
            mOnReceiveCmd8580 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@INTERACTION status notification(0x8580).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmd8580() {
        //取得
        synchronized (mSyncOnReceiveCmd8580) {
            return mOnReceiveCmd8580;
        }
    }
	
    /**
     * 受信コマンドデータの一時管理(保持)@PNet Configuration Data通知(0xD28D).
     *
     * @m command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD28D(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD28D) {
            mOnReceiveCmdD28D = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@PNet Configuration Data通知(0xD28D).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD28D() {
        //取得
        synchronized (mSyncOnReceiveCmdD28D) {
            return mOnReceiveCmdD28D;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@V-CPU CAN Archi Type通知(0xD28E).
     *
     * @m command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD28E(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD28E) {
            mOnReceiveCmdD28E = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@V-CPU CAN Archi Type通知(0xD28E).
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD28E() {
        //取得
        synchronized (mSyncOnReceiveCmdD28E) {
            return mOnReceiveCmdD28E;
        }
    }
 
    /**
     *  DiagMode開始応答(結果)の一時管理(保持).
     *
     * @param result [in]  DiagMode開始応答(結果)
     * @see            "-"
     */
    public void setOnModeStart(int result) {
        //保持
        synchronized (mSyncOnModeStart) {
            mOnModeStart = result;
        }
    }

    /**
     * DiagMode開始応答(結果)の一時管理(取得).
     *
     * @see            "-"
     */
    public int getOnModeStart() {
        //取得
        synchronized (mSyncOnModeStart) {
            return mOnModeStart;
        }
    }

    /**
     *  DiagMode終了応答(結果)の一時管理(保持).
     *
     * @param result [in]  DiagMode終了応答(結果)
     * @see            "-"
     */
    public void setOnModeEnd(int result) {
        //保持
        synchronized (mSyncOnModeEnd) {
            mOnModeEnd = result;
        }
    }

    /**
     * DiagMode終了応答(結果)の一時管理(取得).
     *
     * @see            "-"
     */
    public int getOnModeEnd() {
        //取得
        synchronized (mSyncOnModeEnd) {
            return mOnModeEnd;
        }
    }

    /**
     *  AudioSource取得応答の一時管理(保持).
     *
     * @param rcvInfo [in]  AudioSource取得応答
     * @see            "-"
     */
    public void setOnResponse(ResponseInfo rcvInfo) {
        //保持
        synchronized (mSyncOnResponse) {
            mOnResponse.set(rcvInfo);
        }
    }

    /**
     * AudioSource取得応答の一時管理(取得).
     *
     * @see            "-"
     */
    public ResponseInfo getOnResponse() {
        //取得
        synchronized (mSyncOnResponse) {
            return mOnResponse;
        }
    }

    /**
     *  Diag要求結果通知の一時管理(保持).
     *
     * @param rcvInfo [in]  Diag要求結果通知
     * @see            "-"
     */
    public void setOnDiagRequestResult(DiagRequestResultInfo rcvInfo) {
        //保持
        synchronized (mSyncOnDiagRequestResult) {
            mOnDiagRequestResult.set(rcvInfo);
        }
    }

    /**
     * Diag要求結果通知の一時管理(取得).
     *
     * @see            "-"
     */
    public DiagRequestResultInfo getOnDiagRequestResult() {
        //取得
        synchronized (mSyncOnDiagRequestResult) {
            return mOnDiagRequestResult;
        }
    }

    /**
     *  FM受信品質取得応答の一時管理(保持).
     *
     * @param qualitys [in]  FM受信品質取得応答
     * @see            "-"
     */
    public void setOnSignalQualityFm(List<DiagFmSignalQuality> qualitys) {
        //保持
        synchronized (mSyncOnSignalQualityFm) {
            mOnSignalQualityFm.clear();
            mOnSignalQualityFm.addAll(qualitys);
        }
    }

    /**
     * FM受信品質取得応答の一時管理(取得).
     *
     * @see            "-"
     */
    public List<DiagFmSignalQuality> getOnSignalQualityFm() {
        //取得
        synchronized (mSyncOnSignalQualityFm) {
            return mOnSignalQualityFm;
        }
    }

    /**
     *  AM受信品質取得応答の一時管理(保持).
     *
     * @param qualitys [in]  AM受信品質取得応答
     * @see            "-"
     */
    public void setOnSignalQualityAm(List<DiagAmSignalQuality> qualitys) {
        //保持
        synchronized (mSyncOnSignalQualityAm) {
            mOnSignalQualityAm.clear();
            mOnSignalQualityAm.addAll(qualitys);
        }
    }

    /**
     * AM受信品質取得応答の一時管理(取得).
     *
     * @see            "-"
     */
    public List<DiagAmSignalQuality> getOnSignalQualityAm() {
        //取得
        synchronized (mSyncOnSignalQualityAm) {
            return mOnSignalQualityAm;
        }
    }

    /**
     *  DAB受信品質取得応答の一時管理(保持).
     *
     * @param qualitys [in]  DAB受信品質取得応答
     * @see            "-"
     */
    public void setOnSignalQualityDab(List<DiagDabSignalQuality> qualitys) {
        //保持
        synchronized (mSyncOnSignalQualityDab) {
            mOnSignalQualityDab.clear();
            mOnSignalQualityDab.addAll(qualitys);
        }
    }

    /**
     * DAB受信品質取得応答の一時管理(取得).
     *
     * @see            "-"
     */
    public List<DiagDabSignalQuality> getOnSignalQualityDab() {
        //取得
        synchronized (mSyncOnSignalQualityDab) {
            return mOnSignalQualityDab;
        }
    }

    /**
     *  CurrentStation情報取得応答の一時管理(保持).
     *
     * @param station [in]  CurrentStation情報取得応答
     * @see            "-"
     */
    public void setOnCurrentStation(StationInfoForDiag station) {
        //保持
        synchronized (mSyncOnCurrentStation) {
            mOnCurrentStation = station;
        }
    }

    /**
     * CurrentStation情報取得応答の一時管理(取得).
     *
     * @see            "-"
     */
    public StationInfoForDiag getOnCurrentStation() {
        //取得
        synchronized (mSyncOnCurrentStation) {
            return mOnCurrentStation;
        }
    }

    /**
     *  ラジオ受信時間取得応答の一時管理(保持).
     *
     * @param times [in]  ラジオ受信時間取得応答
     * @see            "-"
     */
    public void setOnRadioHistoricalData(List<DiagHistoricalData> times) {
        //保持
        synchronized (mSyncOnRadioHistoricalData) {
            mOnRadioHistoricalData.clear();
            mOnRadioHistoricalData.addAll(times);
        }
    }

    /**
     * ラジオ受信時間取得応答の一時管理(取得).
     *
     * @see            "-"
     */
    public List<DiagHistoricalData> getOnRadioHistoricalData() {
        //取得
        synchronized (mSyncOnRadioHistoricalData) {
            return mOnRadioHistoricalData;
        }
    }

    /**
     * GnssStatusデータの一時管理(保持).
     *
     * @param status [in] GnssStatusデータ
     * @see            "-"
     */
    public void setOnSatelliteStatusChanged(GnssStatus status) {
        //保持
        synchronized (mSyncOnSatelliteStatusChanged) {
            mGnssStatus = status;
        }
    }

    /**
     * GnssStatusデータの一時管理(取得).
     *
     * @see            "-"
     */
    public GnssStatus getOnSatelliteStatusChanged() {
        //取得
        synchronized (mSyncOnSatelliteStatusChanged) {
            return mGnssStatus;
        }
    }

    /**
     * Nmeaデータの一時管理(保持).
     *
     * @param message [in] Nmeaデータ
     * @see            "-"
     */
    public void setOnNmeaMessage(String message) {
        //保持
        //mOnLocationInfo = location;
        //mOnLocationInfo.set(location);
        synchronized (mSyncOnNmeaMessage) {
            mNmeaMessage = message;
        }
    }

    /**
     * Nmeaデータの一時管理(取得).
     *
     * @see            "-"
     */
    public String getOnNmeaMessage() {
        //取得
        synchronized (mSyncOnNmeaMessage) {
            return mNmeaMessage;
        }
    }

    /**
     *  Pellet通知の一時管理(保持).
     *
     * @param pellet [in]  Pellet通知
     * @see            "-"
     */
    public void setOnNotifyPellet(int[] pellet) {
        //保持
        synchronized (mSyncOnNotifyPellet) {
            int i; //ループカウンタ

            mOnNotifyPellet.clear();
            for (i = 0; i < pellet.length; i++) {
                mOnNotifyPellet.add(pellet[i]);
            }
        }
    }

    /**
     * Pellet通知の一時管理(取得).
     *
     * @see            "-"
     */
    public List<Integer> getOnNotifyPellet() {
        //取得
        synchronized (mSyncOnNotifyPellet) {
            return mOnNotifyPellet;
        }
    }

    /**
     *  IndicationCode通知の一時管理(保持).
     *
     * @param indicationCode [in]  IndicationCode通知
     * @see            "-"
     */
    public void setOnNotifyIndicationCode(int indicationCode) {
        //保持
        synchronized (mSyncOnNotifyIndicationCode) {
            mOnNotifyIndicationCode = indicationCode;
        }
    }

    /**
     * IndicationCode通知の一時管理(取得).
     *
     * @see            "-"
     */
    public int getOnNotifyIndicationCode() {
        //取得
        synchronized (mSyncOnNotifyIndicationCode) {
            return mOnNotifyIndicationCode;
        }
    }
	
    /**
     *  VSMのNotifyStatus通知の一時管理(保持).
     *
     * @param indicationCode [in]  IndicationCode通知
     * @see            "-"
     */
    public void setVsmNotifyStatus(int value) {
        //保持
        synchronized (mSyncVsmNotifyStatus) {
            mVsmNotifyStatus = value;
        }
    }

    /**
     *  VSMのNotifyStatus通知の一時管理(取得).
     *
     * @see            "-"
     */
    public int getVsmNotifyStatus() {
        //取得
        synchronized (mSyncVsmNotifyStatus) {
            return mVsmNotifyStatus;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@DTC Clear notification(V->M Request)(0xD286)
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD286(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD286) {
            mOnReceiveCmdD286 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@DTC Clear notification(V->M Request)(0xD286)
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD286() {
        //取得
        synchronized (mSyncOnReceiveCmdD286) {
            return mOnReceiveCmdD286;
        }
    }

    /**
     * 受信コマンドデータの一時管理(保持)@DTC General enable condition notification (V->M Request)(0xD287)
     *
     * @param command [in] 受信コマンドデータ
     * @see            "-"
     */
    public void setOnReceiveCmdD287(CpuCommand command) {
        //保持
        synchronized (mSyncOnReceiveCmdD287) {
            mOnReceiveCmdD287 = command;
        }
    }

    /**
     * 受信コマンドデータの一時管理(取得)@DTC General enable condition notification (V->M Request)(0xD287)
     *
     * @see            "-"
     */
    public CpuCommand getOnReceiveCmdD287() {
        //取得
        synchronized (mSyncOnReceiveCmdD287) {
            return mOnReceiveCmdD287;
        }
    }

    /**
     *  FOTAのonResult通知の一時管理(保持).
     *
     * @param type [in]  UpdateStatus
     * @see            "-"
     */
    public void setFotaOnResult(byte type) {
        //保持
        synchronized (mSyncFotaOnResult) {
            mFotaOnResult = type;
        }
    }

    /**
     *  FOTAのonResult通知の一時管理(取得).
     *
     * @see            "-"
     */
    public byte getFotaOnResult() {
        //取得
        synchronized (mSyncFotaOnResult) {
            return mFotaOnResult;
        }
    }

}
