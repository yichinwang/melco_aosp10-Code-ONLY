/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcmd;

import android.location.Location;

import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdSender;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComProcess;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** Diag_CMDクラス.
 *<p></p>
 *    note    Diagコマンドの処理を行う
 */
@SuppressWarnings("ALL")       //初期化の明示化
public class DiagCmdSample {
    // *****************************************************************************
    // 定数定義
    private static final int            DIAG_221234_RETRY_MAX            =    (20);            //他アプリ送信リトライ最大数
    private static final int            DIAG_2E1234_RETRY_MAX            =    (20);            //他アプリ送信リトライ最大数

    // *****************************************************************************
    // メンバ変数
    //インスタンス
    @SuppressWarnings("unused")         //将来拡張用
    //private final int        DIAG_MY_INSTANCE        =    ComDefine.COM_DIAG_INS_CMD_BASE;        //インスタンスID

    private final ComDiagCmdInfo mComInfo =     ComDiagCmdInfo.getInstance();        //Diag共通情報
    private final ComDiagCmdSender mCmdSender =     ComDiagCmdSender.getInstance();        //Diag送信コマンド
    private final ComResidentDataInfo mComLocationInfo =   ComResidentDataInfo.getInstance();  //Location情報

    private Timer mAnsTimer =     null;                                        //応答待ちタイマー
    private Timer mRestryTimer =     null;                                        //リトライタイマー
    private int mRetryCnt =     0;                                            //リトライカウンター

    /*--------------------------------------------------------------------------------------------*/
    @SuppressWarnings("CanBeFinal")
    public static class DiagCmd222812Info {
        //[Data 0 ～ 1] GPS Date Year (Date Year (2 Byte))
        public byte[] mGpsDateYear;
        //[Data 2     ] GPS Date Month (Date Month (1 Byte))
        public byte mGpsDateMonth;
        //[Data 3     ] GPS Date Day (Date Day (1 Byte))
        public byte mGpsDateDay;
        //[Data 4     ] GPS UTC Hours (hr 0 to 23 (1Byte))
        public byte mGpsUtcHours;
        //[Data 5     ] GPS UTC Minutes (min 0 to 59 (1Byte))
        public byte mGpsUtcMinutes;
        //[Data 6 ～ 7] GPS UTC Seconds (Sec 0 to 59.99 seconds (.01,0))
        public byte[] mGpsUtcSeconds;
        //[Data 8 ～11] GPS Latitude (Means South) (-324M to 324M GPS Lattitude (4Byte))
        public byte[] mGpsLatitude;
        //[Data 12～15] GPS Longitude (Means West) (-648M to 648M GPS Longtitude (4Byte))
        public byte[] mGpsLongitude;
        //[Data 16    ] GPS Fix (GPS Fixed (1Byte))
        public byte mGpsFix;
        //[Data 17～18] GPS Velocity (0 to 65534 cm/Sec/bit Velocity (2Byte))
        public byte[] mGpsVelocity;
        //[Data 19～20] GPS Heading (Heading (2byte))
        public byte[] mGpsHeading;
        //[Data 21～22] GPS Ellipsoid Height (Height -1000 to 18000 m (2Byte))
        public byte[] mGpsEllipsoidHeight;
        //[Data 23～24] GPS Altitude (Height -1000 to 18000 m (2Byte))
        public byte[] mGpsAltitude;
        //[Data 25    ] GPS Signal Data 1 Bit Field (HexDump (1Byte))
        //              [bit0～3] GPS Visible Satellites (GPS (4Bit))
        //              [bit4～7] GPS Satellites Currently Tracked (GPS (4Bit))
        public byte mGpsSignalData;

        /**
         * コンストラクタ.
         *
         * @note            -
         */
        public DiagCmd222812Info() {
            //配列生成
            mGpsDateYear = new byte[2];
            mGpsUtcSeconds = new byte[2];
            mGpsLatitude = new byte[4];
            mGpsLongitude = new byte[4];
            mGpsVelocity = new byte[2];
            mGpsHeading = new byte[2];
            mGpsEllipsoidHeight = new byte[2];
            mGpsAltitude = new byte[2];
            //各変数初期化(初期値設定)
            clear();
        }

        /**
         * クリア(初期値設定).
         *
         * @note            -
         */
        public void clear() {
            Arrays.fill(mGpsDateYear, (byte)0x00);
            mGpsDateMonth = 0x00;
            mGpsDateDay = 0x00;
            mGpsUtcHours = 0x00;
            mGpsUtcMinutes = 0x00;
            Arrays.fill(mGpsUtcSeconds, (byte)0x00);
            Arrays.fill(mGpsLatitude, (byte)0x00);
            Arrays.fill(mGpsLongitude, (byte)0x00);
            mGpsFix = 0x01;         //GPS Fixedについては0x00が設定値として存在しないため初期値は0x01とする
            Arrays.fill(mGpsVelocity, (byte)0x00);
            Arrays.fill(mGpsHeading, (byte)0x00);
            Arrays.fill(mGpsEllipsoidHeight, (byte)0x00);
            Arrays.fill(mGpsAltitude, (byte)0x00);
            mGpsSignalData = 0x00;
        }

        /**
         * PR応答形式への変換.
         *
         * @param data [in] データリスト
         * @note            -
         */
        public void changePrResponce(List<Byte> data) {
            int i = 0;      //ループカウンタ
    
            //順番にList型へ設定
            // [Data 0 ～ 1] GPS Date Year (Date Year (2 Byte))
            for (i = 0; i < mGpsDateYear.length; i++) {
                data.add(mGpsDateYear[i]);
            }
            // [Data 2     ] GPS Date Month (Date Month (1 Byte))
            data.add(mGpsDateMonth);
            // [Data 3     ] GPS Date Day (Date Day (1 Byte))
            data.add(mGpsDateDay);
            // [Data 4     ] GPS UTC Hours (hr 0 to 23 (1Byte))
            data.add(mGpsUtcHours);
            // [Data 5     ] GPS UTC Minutes (min 0 to 59 (1Byte))
            data.add(mGpsUtcMinutes);
            // [Data 6 ～ 7] GPS UTC Seconds (Sec 0 to 59.99 seconds (.01,0))
            for (i = 0; i < mGpsUtcSeconds.length; i++) {
                data.add(mGpsUtcSeconds[i]);
            }
            // [Data 8 ～11] GPS Latitude (Means South) (-324M to 324M GPS Lattitude (4Byte))
            for (i = 0; i < mGpsLatitude.length; i++) {
                data.add(mGpsLatitude[i]);
            }
            // [Data 12～15] GPS Longitude (Means West) (-648M to 648M GPS Longtitude (4Byte))
            for (i = 0; i < mGpsLongitude.length; i++) {
                data.add(mGpsLongitude[i]);
            }
            // [Data 16    ] GPS Fix (GPS Fixed (1Byte))
            data.add(mGpsFix);
            // [Data 17～18] GPS Velocity (0 to 65534 cm/Sec/bit Velocity (2Byte))
            for (i = 0; i < mGpsVelocity.length; i++) {
                data.add(mGpsVelocity[i]);
            }
            // [Data 19～20] GPS Heading (Heading (2byte))
            for (i = 0; i < mGpsHeading.length; i++) {
                data.add(mGpsHeading[i]);
            }
            // [Data 21～22] GPS Ellipsoid Height (Height -1000 to 18000 m (2Byte))
            for (i = 0; i < mGpsEllipsoidHeight.length; i++) {
                data.add(mGpsEllipsoidHeight[i]);
            }
            // [Data 23～24] GPS Altitude (Height -1000 to 18000 m (2Byte))
            for (i = 0; i < mGpsAltitude.length; i++) {
                data.add(mGpsAltitude[i]);
            }
            // [Data 25    ] GPS Signal Data 1 Bit Field (HexDump (1Byte))
            data.add(mGpsSignalData);
        }
        /*
        //データ設定
        public void set(DiagCmdInfo cmdInfo) {
            clear();                            //格納用領域クリア
            //mGpsDateYear = cmdInfo.mCmdType;        //cmd_type設定
        }
        */
    }
    /*--------------------------------------------------------------------------------------------*/








    // *****************************************************************************
    // メンバ関数
    // -------------------------------------------------------------------------
    /*!
        コンストラクタ
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public DiagCmdSample() {
        initialize();
    }

    // -------------------------------------------------------------------------
    /*!
        初期化
        @param                -
        @return                -
        @note                -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void initialize() {
        mRetryCnt =     0;                                                                    //リトライカウンター

        //応答待ちタイマー停止
        if (mAnsTimer != null) {
            mAnsTimer.cancel();
            mAnsTimer = null;
        }
        //リトライタイマー停止
        if (mRestryTimer != null) {
            mRestryTimer.cancel();
            mRestryTimer = null;
        }
    }

    /**
     * 機能処理実施.
     *
     * @note            -
     */
    public void runFunc() {
        DiagCmdLocale diagCmdLocale = new DiagCmdLocale();

        //初期化
        initialize();

        //タイマー生成
        mAnsTimer = new Timer();
        mRestryTimer = new Timer();


        //Diag受信コマンド情報取得
        ComDiagCmdInfo.DiagCmdInfo cmdInfo = new ComDiagCmdInfo.DiagCmdInfo(); //Diag受信コマンド情報
        mComInfo.getRecieveCmd(cmdInfo);

        //処理振り分け
        switch (cmdInfo.mCmdType) {
            //仮定義
            case CMD_221234:        //221234コマンド
                func_221234();
                break;
            case CMD_2E1234:        //2E1234コマンド
                func_2E1234();
                break;


            //本定義
            case CMD_222921:    //222921(Read - Available Languages    ($22 2921))
            case CMD_222922:    //222922(Read - Current Language        ($22 2922))
                diagCmdLocale.runFunc();
                break;
            case CMD_222812:    //222812(Read - GPS Signal Data        ($22 2812))
                func_222812();
                break;
            default:
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - GPS Signal Data($22 2812)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings("ConstantConditions")
    private void func_222812() {
        DiagCmd222812Info setResInfo = null; //応答用データ
        Calendar cal = new GregorianCalendar();
        int tempIntVal = 0;         //int型データテンポラリ領域
        double tempDoubleVal = 0;       //double型データテンポラリ領域
        long tempLongVal = 0;       //long型データテンポラリ領域

        //応答用データ生成＆初期化
        setResInfo = new DiagCmd222812Info();
        setResInfo.clear();

        Date        date = null;    //日付データ
        date = new Date();

        //Location情報取得
        Location    loc;            //Location情報
        loc = mComLocationInfo.getLocationInfo();

        //noinspection StatementWithEmptyBody
        if (loc == null) {
            //未受信
            //初期値埋めで応答
        } else {
            //受信済
            //取得したLocation情報から各情報を応答データに設定

            //[Data 0 ～ 7]
            date.setTime(loc.getTime());
            cal.setTime(date);
            //[Data 0 ～ 1] GPS Date Year (Date Year (2 Byte))
            setResInfo.mGpsDateYear[0] = ((byte)((cal.get(Calendar.YEAR)) >> 8));
            setResInfo.mGpsDateYear[1] = ((byte)(cal.get(Calendar.YEAR)));
            //[Data 2     ] GPS Date Month (Date Month (1 Byte))
            setResInfo.mGpsDateMonth = ((byte) (cal.get(Calendar.MONTH) + 1));
            //[Data 3     ] GPS Date Day (Date Day (1 Byte))
            setResInfo.mGpsDateDay = ((byte) cal.get(Calendar.DATE));
            //[Data 4     ] GPS UTC Hours (hr 0 to 23 (1Byte))
            setResInfo.mGpsUtcHours = ((byte) cal.get(Calendar.HOUR));
            //[Data 5     ] GPS UTC Minutes (min 0 to 59 (1Byte))
            setResInfo.mGpsUtcMinutes = ((byte) cal.get(Calendar.MINUTE));
            //[Data 6 ～ 7] GPS UTC Seconds (Sec 0 to 59.99 seconds (.01,0))
            setResInfo.mGpsUtcSeconds[0] =
                    ((byte) (((cal.get(Calendar.SECOND) * 100) + cal.get(Calendar.MILLISECOND)) >> 8));
            setResInfo.mGpsUtcSeconds[1] =
                    ((byte) ((cal.get(Calendar.SECOND) * 100) + cal.get(Calendar.MILLISECOND)));

            //[Data 8 ～11] GPS Latitude (Means South) (-324M to 324M GPS Lattitude (4Byte))
            tempDoubleVal = loc.getLatitude();
            tempLongVal = ((long)((tempDoubleVal + 3.24e-008) / 0.301749));
            setResInfo.mGpsLatitude[0] = ((byte) (tempLongVal >> 24));
            setResInfo.mGpsLatitude[1] = ((byte) (tempLongVal >> 16));
            setResInfo.mGpsLatitude[2] = ((byte) (tempLongVal >> 8));
            setResInfo.mGpsLatitude[3] = ((byte) tempLongVal);

            //[Data 12～15] GPS Longitude (Means West) (-648M to 648M GPS Longtitude (4Byte))
            tempDoubleVal = loc.getLongitude();
            tempLongVal = ((long)((tempDoubleVal + 6.48e-008) / 0.301749));
            setResInfo.mGpsLongitude[0] = ((byte) (tempLongVal >> 24));
            setResInfo.mGpsLongitude[1] = ((byte) (tempLongVal >> 16));
            setResInfo.mGpsLongitude[2] = ((byte) (tempLongVal >> 8));
            setResInfo.mGpsLongitude[3] = ((byte) tempLongVal);

            //[Data 16    ] GPS Fix (GPS Fixed (1Byte))


            //[Data 17～18] GPS Velocity (0 to 65534 cm/Sec/bit Velocity (2Byte))

            //[Data 19～20] GPS Heading (Heading (2byte))

            //[Data 21～22] GPS Ellipsoid Height (Height -1000 to 18000 m (2Byte))

            //[Data 23～24] GPS Altitude (Height -1000 to 18000 m (2Byte))

            //[Data 25    ] GPS Signal Data 1 Bit Field (HexDump (1Byte))
            //              [bit0～3] GPS Visible Satellites (GPS (4Bit))
            //              [bit4～7] GPS Satellites Currently Tracked (GPS (4Bit))


        }

        //応答用データ設定
        List<Byte> resInfo = new ArrayList<>();    //PR応答用付加データ
        setResInfo.changePrResponce(resInfo);
        mComInfo.setSendCmdPr(resInfo);
        //応答送信
        mCmdSender.startSendCmd();

    }

    // -------------------------------------------------------------------------
    /*!
        他アプリへコマンド送信(221234)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private void func_221234() {
        List<Byte> recDataList = new ArrayList<>(); //受信データリスト
        DiagCmdSample.TimerOutTask timeOutTaskAns
                = new DiagCmdSample.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdSample.TimerOutTask timeOutTaskRetry
                = new DiagCmdSample.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク
        boolean ret = false; //戻り値

        //受信データリスト取得(Id+Data)
        mComInfo.getRecieveCmd(recDataList);

        if (mRetryCnt < DIAG_221234_RETRY_MAX) {        //リトライ最大回数以内
            //他アプリへ送信(土管)
            ret = ComProcess.sendCmd(recDataList);
            if (ret) {                        //送信成功
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {                                        //送信失敗
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {                                            //リトライオーバー
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x21)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_21);    //データ設定
            mCmdSender.startSendCmd();                    //送信開始
            initialize();                                //内部管理データ初期化
        }

    }

    // -------------------------------------------------------------------------
    /*!
        他アプリへコマンド送信
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        M.Arimasa
    */
    private void func_2E1234() {
        List<Byte> recDataList = new ArrayList<>(); //受信データリスト
        DiagCmdSample.TimerOutTask timeOutTaskAns
                = new DiagCmdSample.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        DiagCmdSample.TimerOutTask timeOutTaskRetry
                = new DiagCmdSample.TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //リトライタイムアウトタスク
        boolean ret = false;

        //受信データリスト取得(Id+Data)
        mComInfo.getRecieveCmd(recDataList);

        if (mRetryCnt < DIAG_2E1234_RETRY_MAX) {        //リトライ最大回数以内
            //他アプリへ送信(土管)
            ret = ComProcess.sendCmd(recDataList);
            if (ret) {                        //送信成功
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {                                        //送信失敗
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {                                            //リトライオーバー
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x21)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_21);    //データ設定
            mCmdSender.startSendCmd();                                        //送信開始
            initialize();                                                    //内部管理データ初期化
        }

    }

    /**
     * 他アプリからのイベント.
     *
     * @param ev [in] 受信データ
     * @note            -
     */
    public void onProcessEvent(ComProcess.ProcessEvent ev) {
        //応答待ちタイマー停止
        if (mAnsTimer != null) {
            mAnsTimer.cancel();
            mAnsTimer = null;
        }

        //受信データ送信
        mComInfo.setSendCmdForce(ev.mData);        //データ設定(受信した全データを評価せずData部のみに設定)
        mCmdSender.startSendCmd();                    //送信開始
        initialize();                                //内部管理データ初期化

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
        int mTimerSeqNo = 0;    //タイマーシーケンスNo(複数のタイマー使用する場合に設定)

        //コンストラクタ
        TimerOutTask(int segno) {
            mTimerSeqNo =    segno;
        }

        //タイムアウト処理
        public void run() {
            ComUtil.outputDebug("ERROR TIMEOUT SegNo:" + mTimerSeqNo);

            switch (mTimerSeqNo) {
                case ComDefine.COM_DIAG_TIMER_SEQNO_1:    //応答タイムアウト
                    ComUtil.outputDebug("ERROR TIMEOUT Response SegNo:" + mTimerSeqNo);

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    mCmdSender.startSendCmd();                                            //送信開始
                    initialize();                                                        //内部管理データ初期化

                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_2:    //リトライインターバル
                    func_221234();
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_3:    //リトライインターバル
                    func_2E1234();
                    break;
                default: //上記以外
                    break;
            }
        }
    }



}
