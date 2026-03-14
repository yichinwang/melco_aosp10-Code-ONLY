/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon;

//*****************************************************************************
//外部クラスインポート


//OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
/** ComDefineクラス
 * <p></p>
 *    note    共通で使用する定義クラス
 *            本クラスのインスタンス化を禁止する.
 */
@SuppressWarnings("unused")        //将来拡張用
public class ComDefine {
    private ComDefine(){}        //インスタンス化禁止

    // *****************************************************************************
    // スイッチ定義
    public static final boolean     COM_LOG_DEBUG_PC            =   true;

    // *****************************************************************************
    // 定数定義
    public static final int         COM_LOG_INVLID_DATA         =   (-1);
    public static final int         COM_LOG_RESERVED_DATA       =   (0);

    //タイマ-シーケンスNo
    public static final int         COM_LOG_TIMER_SEQNO_1       =   (1);
    public static final int         COM_LOG_TIMER_SEQNO_2       =   (2);
    public static final int         COM_LOG_TIMER_SEQNO_3       =   (3);
    public static final int         COM_LOG_TIMER_SEQNO_4       =   (4);
    public static final int         COM_LOG_TIMER_SEQNO_5       =   (5);

    //時間
    public static final int         COM_LOG_TIME_10MS           =    (10);
    public static final int         COM_LOG_TIME_50MS           =    (50);
    public static final int         COM_LOG_TIME_100MS          =    (100);
    public static final int         COM_LOG_TIME_250MS          =    (250);
    public static final int         COM_LOG_TIME_500MS          =    (500);
    public static final int         COM_LOG_TIME_1500MS         =    (1500);
    public static final int         COM_LOG_TIME_0S             =    (0);
    public static final int         COM_LOG_TIME_1S             =    (1000);
    public static final int         COM_LOG_TIME_2S             =    (2 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_3S             =    (3 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_5S             =    (5 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_10S            =    (10 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_15S            =    (15 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_30S            =    (30 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_35S            =    (35 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_40S            =    (40 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_50S            =    (50 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_60S            =    (60 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_90S            =    (90 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_120S           =    (120 * COM_LOG_TIME_1S);
    public static final int         COM_LOG_TIME_3MIN           =    (3 * COM_LOG_TIME_60S);
    public static final int         COM_LOG_TIME_5MIN           =    (5 * COM_LOG_TIME_60S);
    public static final int         COM_LOG_TIME_10MIN          =    (10 * COM_LOG_TIME_60S);
    public static final int         COM_LOG_TIME_15MIN          =    (15 * COM_LOG_TIME_60S);
    public static final int         COM_LOG_TIME_45MIN          =    (45 * COM_LOG_TIME_60S);

    //インスタンスID
    public static final int         COM_LOG_INS_NONE            =    COM_LOG_INVLID_DATA;   //無効ID

    //実施結果
    public enum EComLogResult {
        RESULT_CONTINUE,    //継続
        RESULT_OK,          //完了(OK)
        RESULT_NG           //完了(NG)
    }

    //Diag Session Result
    public static final Byte        COM_LOG_SESSION_RESULT_NORMAL           =   0x01;       //Normal
    public static final Byte        COM_LOG_SESSION_RESULT_ABNORMALITIES    =   0x02;       //Abnormalities

    //ポップアップメッセージ定義
    public static final String      COM_LOG_POPUP_MSG_TITLE         =   "LoggerService";
    public static final String      COM_LOG_POPUP_MSG_SCREENCAPTURE =   "ScreenCapture  : ";
    public static final String      COM_LOG_POPUP_MSG_EMMC          =   "eMMC : ";
    public static final String      COM_LOG_POPUP_MSG_USB           =   "Write to USB memory : ";
    public static final String      COM_LOG_POPUP_MSG_SD            =   "Write to SD Card : ";
    public static final String      COM_LOG_POPUP_MSG_EX_LOGGER    =   "Write to external logger : ";
    public static final String      COM_LOG_POPUP_MSG_SUCCESS       =   "Successful";
    public static final String      COM_LOG_POPUP_MSG_FAILURE       =   "Failure";
    public static final String      COM_LOG_POPUP_MSG_WAIT_MSG      =   "Writing logs...\nPlease wait for completion";
    public static final String      COM_LOG_POPUP_MSG_FAILURE_MSG   =   "Writing logs failure.";
    public static final String      COM_LOG_POPUP_MSG_LESS_SIGN     =   "<";
    public static final String      COM_LOG_POPUP_MSG_GREATER_SIGN  =   ">";
    public static final String      COM_LOG_POPUP_MSG_LF            =   "\n";

    //Popup表示優先度定義
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_1   =   (1);    //優先度低
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_2   =   (2);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_3   =   (3);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_4   =   (4);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_5   =   (5);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_6   =   (6);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_7   =   (7);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_8   =   (8);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_9   =   (9);
    public static final int         COM_LOG_POPUP_SHOW_PRIORITY_10  =   (10);   //優先度高

    //Popup表示時間定義(秒)
    public static final int         COM_LOG_POPUP_DISPLAY_TIME_0S   =    (0);
    public static final int         COM_LOG_POPUP_DISPLAY_TIME_8S   =    (8);

    //Popup受付番号無効値
    public static final int         COM_LOG_INV_RECEIPT_NUM         =   (-1);

    //コマンドID
    public static final int         COM_LOG_HW_KEY_MAP_STATE_ANS    =   (0x1180);   //HWキーマップ状態通知(1180h)
	public static final int         COM_LOG_REQUEST_LOGGING_ANS     =   (0xD387);   //ログ取得要求(D387h)

    //HWキーマップ状態通知データ
    /* Data1 */
    //b0        Browse/Enter pressed
    //b1        Power ON/OFF pressed
    //b2        Mute pressed
    //b3        Screen OFF pressed
    //b4        Back pressed
    //b5 - b7   (Reserve)
    public static final int         COM_LOG_KEY_MAP_DATA_1          =   (0);

    /* Data2 */
    //b0 - b5   Tune/Scroll value
    //b6 - b7   Tune/Scroll direction
    public static final int         COM_LOG_KEY_MAP_DATA_2          =   (1);

    /* Data3 */
    //b0 - b5   Volume value
    //b6 - b7   Volume direction
    public static final int         COM_LOG_KEY_MAP_DATA_3          =   (2);

    /* Data4 */
    //b0 - b1   Steering Wheel volume up pressed
    //b2 - b3   Steering Wheel volume down pressed
    //b4 - b5   Steering Wheel mute  pressed
    //b6 - b7   Steering Wheel seek up pressed
    public static final int         COM_LOG_KEY_MAP_DATA_4          =   (3);

    /* Data5 */
    //b0 - b1   Steering Wheel seek down pressed
    //b2 - b3   Steering Wheel phone answer pressed
    //b4 - b5   Steering Wheel phone hangup pressed
    //b6 - b7   Steering Wheel mode advance pressed
    public static final int         COM_LOG_KEY_MAP_DATA_5          =   (4);

    /* Data6 */
    //b0 - b1   Steering Wheel voice recognition pressed
    //b2 - b3   Steering Wheel preset advance pressed
    //b4 - b7   (Reserve)
    public static final int         COM_LOG_KEY_MAP_DATA_6          =   (5);

    /* HWキーマップ状態通知データ長 */
    public static final int         COM_LOG_KEY_MAP_DATA_LENGTH     =   (7);

    //キー押下状態
    public static final int         COM_LOG_NOT_PRESSED             =   (0);    //Not Pressed
    public static final int         COM_LOG_PRESSED                 =   (1);    //Pressed 

    //実行出力先メディア定義
    public static final int         COM_LOG_OUTPUT_MEDIA_INVALID = (-1); //無効値
    //※値設定サンプル
    /*
    public enum SAMPLE____E_COM_LOG_RESULT {
        OK(0),                                //!< OK
        NG(1),                                //!< NG

        NONE(COM_LOG_INVLID_DATA);    //!< NONE

        private final int mId;
        SAMPLE____E_COM_LOG_RESULT(int mId) {this.mId = mId;}
        public int getValue() {return this.mId;}
    }
    */

    // ログ取得優先度
    public static final int         COM_LOG_LOGDOG_PRIORITY_LOW   =   (0);    //Logdogログ取得優先度(Low)

}
