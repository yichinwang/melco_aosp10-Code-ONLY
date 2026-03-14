/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

import java.util.ArrayList;
import java.util.List;

//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComInternalEvent.
 *<p></p>
 *    note    内部イベントに関する共通で使用する関数クラス
 *            本クラスのインスタンス化を禁止する。
 */
@SuppressWarnings({"unused", "WeakerAccess"})         //将来拡張用
public class ComInternalEvent {
    private ComInternalEvent(){}        //インスタンス化禁止

    // *****************************************************************************
    // 定数定義
    //メッセージID
    //起動
    public static final int IE_EVENT_STARTUP_REQ = (0x0000); //!< StartUp要求
    public static final int IE_EVENT_STARTUP_ANS = (0x0001); //!< StartUp応答
    //終了
    public static final int IE_EVENT_SHUTDOWN_REQ = (0x0002); //!< ShutDown要求
    public static final int IE_EVENT_SHUTDOWN_ANS = (0x0003); //!< ShutDown応答
    //再開
    public static final int IE_EVENT_RESTART_REQ = (0x0004); //!< ReStart要求
    public static final int IE_EVENT_RESTART_ANS = (0x0005); //!< ReStart応答
    //Session
    public static final int IE_EVENT_SESSION_REQ = (0x0006); //!< DIAGセッション要求
    public static final int IE_EVENT_SESSION_ANS = (0x0007); //!< DIAGセッション応答
    public static final int IE_EVENT_DIAGMODE_START_ANS = (0x0008); //!< DiagMode開始応答
    public static final int IE_EVENT_DIAGMODE_END_ANS = (0x0009); //!< DiagMode終了応答
    //DiagCmd共通
    public static final int IE_EVENT_DIAG_COM_REQ = (0x000A); //!< Diagコマンド要求
    public static final int IE_EVENT_DIAG_COM_ANS = (0x000B); //!< Diagコマンド応答
    public static final int IE_EVENT_DIAG_COM_START_REQ = (0x000C); //!< Diagコマンド開始要求
    public static final int IE_EVENT_DIAG_COM_START_ANS = (0x000D); //!< Diagコマンド開始応答
    public static final int IE_EVENT_DIAG_COM_OPE_INST = (0x000E); //!< Diagコマンド動作指示
    public static final int IE_EVENT_DIAG_COM_OPE_NOTIFY = (0x000F); //!< Diagコマンド動作通知
    public static final int IE_EVENT_DIAG_COM_END_REQ = (0x0010); //!< Diagコマンド終了要求
    public static final int IE_EVENT_DIAG_COM_END_ANS = (0x0011); //!< Diagコマンド終了応答
    //DiagCmd個別
    public static final int IE_EVENT_GET_AUDIOSOURCE = (0x0012); //!< AudioSource取得応答
    public static final int IE_EVENT_GET_FM_QUALITY = (0x0013); //!< FM受信品質取得応答
    public static final int IE_EVENT_GET_AM_QUALITY = (0x0014); //!< AM受信品質取得応答
    public static final int IE_EVENT_GET_CURRENTSTATION = (0x0015); //!< CurrentStation情報取得応答
    public static final int IE_EVENT_GET_DAB_QUALITY = (0x0016); //!< DAB受信品質取得応答
    public static final int IE_EVENT_GET_ANTENNA_CONNECT = (0x0017); //!< アンテナ接続状態取得応答
    public static final int IE_EVENT_GET_DAB_ANTENNA_CONNECT = (0x0018); //!< DABアンテナ接続状態取得応答
    public static final int IE_EVENT_GET_RADIO_RECEPTION_TIME = (0x0019); //!< ラジオ受信時間取得応答
    public static final int IE_EVENT_SEEK_START = (0x001A); //!< シーク開始応答
    public static final int IE_EVENT_SEEK_END = (0x001B); //!< シーク停止応答
    public static final int IE_EVENT_SEEK_CANCEL = (0x001C); //!< シークキャンセル応答
    public static final int IE_EVENT_SET_FREQUENCY = (0x001D); //!< 周波数設定応答
    public static final int IE_EVENT_CHANGE_BAND = (0x001E); //!< バンド変更応答
    public static final int IE_EVENT_GET_SXM_RADIO_TIME = (0x001F); //!< SXMラジオ受信時間取得応答
    public static final int IE_EVENT_GET_SXM_RADIO_STEP_COUNT = (0x0020); //!< SXMステップ数取得応答
    public static final int IE_EVENT_SXM_SEEK_START = (0x0021); //!< SXMシーク開始応答
    public static final int IE_EVENT_SXM_SEEK_CANCEL = (0x0022); //!< SXMシークキャンセル応答
    public static final int IE_EVENT_SXM_SET_FREQUENCY = (0x0023); //!< SXM周波数設定応答
    public static final int IE_EVENT_SXM_SWITCH = (0x0024); //!< SXM切替応答
    public static final int IE_EVENT_CHANGE_SXM_STATION = (0x0025); //!< SXMStation変更応答
    public static final int IE_EVENT_GET_TEL_INFO = (0x0026); //!< 電話情報取得応答
    public static final int IE_EVENT_GET_BT_DISCONNECT_COUNT = (0x0027); //!< BT Disconnect数取得応答
    public static final int IE_EVENT_GET_BT_LAST_PAIRING = (0x0028); //!< BTラストペアリング状態取得応答
    public static final int IE_EVENT_GET_PHONEBOOK_COUNT = (0x0029); //!< 電話帳数取得応答
    public static final int IE_EVENT_GET_BT_ADDRESS = (0x003A); //!< BTアドレス取得応答
    public static final int IE_EVENT_GET_EXT_AUDIO_SOURCE_INFO = (0x003B); //!< 外部音声ソース使用情報取得応答
    public static final int IE_EVENT_GET_BT_AUDIO_PLAYTIME = (0x003C); //!< BT Audio再生時間取得応答
    public static final int IE_EVENT_CHANGE_MUSIC_SOURCE = (0x003D); //!< 音楽ソース変更応答
    public static final int IE_EVENT_DIAG_CMD_CAMERA_22283F00 = (0x003E); //!< CameraService_Diagコマンド要求(22283F00)
    public static final int IE_EVENT_DIAG_CMD_CAMERA_2E283F00 = (0x003F); //!< CameraService_Diagコマンド要求(2E283F00)
    public static final int IE_EVENT_DIAG_CMD_CAMERA_2F510003 = (0x0040); //!< CameraService_Diagコマンド応答(2F510003)
    public static final int IE_EVENT_DIAG_CMD_CAMERA_2F510000 = (0x0041); //!< CameraService_Diagコマンド応答(2F510000)
    public static final int IE_EVENT_DIAG_CMD_CAMERA_31010312 = (0x0042); //!< CameraService_Diagコマンド応答(31010312)
    public static final int IE_EVENT_DIAG_CMD_CAMERA_31020312 = (0x0043); //!< CameraService_Diagコマンド応答(31020312)
    public static final int IE_EVENT_DIAG_CMD_CAMERA_31030312 = (0x0044); //!< CameraService_Diagコマンド応答(31030312)
    public static final int IE_EVENT_LOCATIONCHANGED_NOTIFY = (0x0045); //!< LocationChanged通知
    public static final int IE_EVENT_SXM_SEEK_STOP = (0x0046); //!< SXMシーク停止応答

    // *****************************************************************************
    // クラス定義
    //内部イベント情報
    public static class InternalEvent {
        public int mId =    0;
        public final List<Byte> mData = new ArrayList<>();
        public int mFromInstance =   ComDefine.COM_DIAG_INS_NONE;
        public ComDefine.EComDiagResult mResult =   ComDefine.EComDiagResult.RESULT_OK;

        //コンストラクタ
        public InternalEvent() {
            clear();
        }

        //クリア
        public void clear() {
            mId = 0;
            mData.clear();
        }

        /**
         * データ設定.
         *
         * @param ev [in]    ev    イベント
         * @see             "-"
         */
        @SuppressWarnings("unused")        //将来拡張用
        public void set(InternalEvent ev) {
            clear();                            //格納用領域クリア
            mId = ev.mId;                    //id設定
            mData.addAll(ev.mData);            //data設定
        }
    }

    // *****************************************************************************
    // メンバ関数
    // -------------------------------------------------------------------------
    /*!
        コマンド送信(配列)
        @param            [in]    mFromInstance    要求元
        @param            [in]    eventId         イベントID
        @param            [in]    mResult          結果
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    /*
    @SuppressWarnings({"ConstantConditions", "UnusedAssignment"})        //将来拡張用, 初期化の明示化
    synchronized public static boolean sendEvent(int fromInstance, int eventId, ComDefine.EComDiagResult result) {
        boolean ret = false;

        ret = true;

        return ret;
    }
    */



}
