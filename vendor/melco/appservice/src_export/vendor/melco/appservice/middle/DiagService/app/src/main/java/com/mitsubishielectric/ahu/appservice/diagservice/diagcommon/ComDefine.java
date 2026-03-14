/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcommon;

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
    public static final boolean        COM_DIAG_DEBUG_PC                =    false;

    // *****************************************************************************
    // 定数定義
    public static final int            COM_DIAG_INVLID_DATA            =    (-1);
    public static final int            COM_DIAG_RESERVED_DATA        =    (0);

    //タイマ-シーケンスNo
    public static final int            COM_DIAG_TIMER_SEQNO_1        =    (1);
    public static final int            COM_DIAG_TIMER_SEQNO_2        =    (2);
    public static final int            COM_DIAG_TIMER_SEQNO_3        =    (3);
    public static final int            COM_DIAG_TIMER_SEQNO_4        =    (4);
    public static final int            COM_DIAG_TIMER_SEQNO_5        =    (5);
    public static final int            COM_DIAG_TIMER_SEQNO_6        =    (6);
    public static final int            COM_DIAG_TIMER_SEQNO_7        =    (7);

    //時間
    public static final int            COM_DIAG_TIME_10MS            =    (10);
    public static final int            COM_DIAG_TIME_50MS            =    (50);
    public static final int            COM_DIAG_TIME_100MS            =    (100);
    public static final int            COM_DIAG_TIME_250MS            =    (250);
    public static final int            COM_DIAG_TIME_500MS            =    (500);
    public static final int            COM_DIAG_TIME_1500MS            =    (1500);
    public static final int            COM_DIAG_TIME_1S                =    (1000);
    public static final int            COM_DIAG_TIME_2S                =    (2 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_3S                =    (3 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_5S                =    (5 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_10S                =    (10 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_15S                =    (15 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_30S                =    (30 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_35S                =    (35 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_40S                =    (40 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_50S                =    (50 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_60S                =    (60 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_90S                =    (90 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_120S            =    (120 * COM_DIAG_TIME_1S);
    public static final int            COM_DIAG_TIME_3MIN            =    (3 * COM_DIAG_TIME_60S);
    public static final int            COM_DIAG_TIME_5MIN            =    (5 * COM_DIAG_TIME_60S);
    public static final int            COM_DIAG_TIME_10MIN            =    (10 * COM_DIAG_TIME_60S);
    public static final int            COM_DIAG_TIME_15MIN            =    (15 * COM_DIAG_TIME_60S);
    public static final int            COM_DIAG_TIME_45MIN            =    (45 * COM_DIAG_TIME_60S);

    //インスタンスID
    public static final int            COM_DIAG_INS_NONE                =    COM_DIAG_INVLID_DATA;    //無効ID
    public static final int            COM_DIAG_INS_CORE                =    (0x0001);            //DiagCore
    public static final int            COM_DIAG_INS_CONTROL            =    (0x0002);            //DiagControl
    public static final int            COM_DIAG_INS_SESSION            =    (0x0003);            //DiagSession
    public static final int            COM_DIAG_INS_DISPLAY            =    (0x0004);            //DiagDisplay
    public static final int            COM_DIAG_INS_CMD_BASE        =    (0x0005);            //DiagCmdBase
    public static final int            COM_DIAG_INS_CMD_EXT1        =    (0x0006);            //DiagCmdExt1
    public static final int            COM_DIAG_INS_CMD_EXT2        =    (0x0007);            //DiagCmdExt2
    public static final int            COM_DIAG_INS_CMD_EXT3        =    (0x0008);            //Diag_CMD_Ext3

    //RadioService API用sequenceNo
    public static final int            COM_DIAG_RADIO_SEQNO        =    (1);

    //実施結果
    public enum EComDiagResult {
        RESULT_CONTINUE,            //継続
        RESULT_OK,                    //完了(OK)
        RESULT_NG                    //完了(NG)
    }

    //Diag Session Result
    public static final Byte            COM_DIAG_SESSION_RESULT_NORMAL                =    0x01;        //Normal
    public static final Byte            COM_DIAG_SESSION_RESULT_ABNORMALITIES        =    0x02;        //Abnormalities

    //DiagHmi 機能
    public static final int    COM_DIAG_HMI_NONE                           = (0xFF);         //実施機能無し
    public static final int    COM_DIAG_HMI_SCREENTESTPATTERN            = (0x00);         //ScreenTestPattern
    public static final int    COM_DIAG_HMI_DISABLEUSERINPUTS            = (0x01);         //DisableUserInputs
    public static final int    COM_DIAG_HMI_TOUCHSCREENTEST              = (0x02);         //TouchScreenTest

    //TouchScreenTest結果情報
    public static final Byte    COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NONE     = (0x0F);     //未実施
    public static final Byte    COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK   = (0x00);    //NOT OK / Not pressed
    public static final Byte    COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK        = (0x01);    //OK

    //DiagHmi表示レイアウト種別
    public static final int    COM_DIAG_HMI_LAYOUT_KIND_NONE     = (0xFF);               //無効値
    public static final int    COM_DIAG_HMI_LAYOUT_KIND_DISPLAY = (0x00);               //diaghmi_display_screen.xml
    public static final int    COM_DIAG_HMI_LAYOUT_KIND_TOUCH    = (0x01);              //diaghmi_touch_screen.xml

    //DiagHmi表示画像種別
    public static final int    COM_DIAG_HMI_PICT_KIND_NONE             = (0xFF);       //無効値
    public static final int    COM_DIAG_HMI_PICT_KIND_NOT_VALID       = (0x00);       //Not Valid
    public static final int    COM_DIAG_HMI_PICT_KIND_WHITE_RASTER    = (0x01);       //White Raster
    public static final int    COM_DIAG_HMI_PICT_KIND_BLACK_RASTER    = (0x02);       //Black Raster
    public static final int    COM_DIAG_HMI_PICT_KIND_TEN_STEP         = (0x03);      //Ten Steps
    public static final int    COM_DIAG_HMI_PICT_KIND_Y_RAMP           = (0x04);      //Y-Ramp
    public static final int    COM_DIAG_HMI_PICT_KIND_ONE_DOT_OBLIQUE = (0x05);      //One dot Oblique Line Square Line

    //Popup表示優先度定義
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_1   =   (1);    //優先度低
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_2   =   (2);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_3   =   (3);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_4   =   (4);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_5   =   (5);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_6   =   (6);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_7   =   (7);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_8   =   (8);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_9   =   (9);
    public static final int    COM_DIAG_POPUP_SHOW_PRIORITY_10  =   (10);   //優先度高

    //Popup表示時間定義(秒)
    public static final int    COM_DIAG_POPUP_DISPLAY_TIME_0S   =    (0);   //無制限

    //Popup受付番号無効値
    public static final int COM_DIAG_INVALID_RECEIPT_NUM = (-1);


    //ProxiData
    public static final int    COM_DIAG_PROXIDATA_SIZE   =    (255);   //ProxiDataサイズ

    //Screen更新
    // Screen種別
    public static final String COM_DIAG_SCREEN_KIND_SS = "SS"; //SplashScreen
    public static final String COM_DIAG_SCREEN_KIND_SA = "SA"; //StartupAnimation
    // SP種別
    public static final String COM_DIAG_SUBPARTITION_KIND_SP1 = "SP1"; //SubPartition1
    public static final String COM_DIAG_SUBPARTITION_KIND_SP2 = "SP2"; //SubPartition2

    // BRAND種別(要求付加パラメータ)
    public static final int COM_DIAG_BRAND_CONF_AUTOMATIC = 0x00; //Automatic
    public static final int COM_DIAG_BRAND_CONF_JEEP = 0x01; //Jeep
    public static final int COM_DIAG_BRAND_CONF_DODGE = 0x02; //Dodge
    public static final int COM_DIAG_BRAND_CONF_CHRYSLER = 0x03; //Chrysler
    public static final int COM_DIAG_BRAND_CONF_RAM = 0x04; //RAM
    public static final int COM_DIAG_BRAND_CONF_FIAT = 0x80; //Fiat
    public static final int COM_DIAG_BRAND_CONF_FIAT_PRO = 0x81; //Fiat Professional
    public static final int COM_DIAG_BRAND_CONF_ABARTH = 0x82; //Abarth
    public static final int COM_DIAG_BRAND_CONF_LANCIA = 0x83; //Lancia
    public static final int COM_DIAG_BRAND_CONF_ALFA_ROMEO = 0x84; //Alfa Romeo
    public static final int COM_DIAG_BRAND_CONF_MASERATI = 0x85; //Maserati
    public static final int COM_DIAG_BRAND_CONF_FORD = 0x86; //Ford

    //VehicleConfig BRAND
    public static final int COM_VEHICLE_CONF_BRAND_AUTOMATIC = 0; //Automatic
    public static final int COM_VEHICLE_CONF_BRAND_JEEP = 10; //Jeep
    public static final int COM_VEHICLE_CONF_BRAND_DODGE = 9; //Dodge
    public static final int COM_VEHICLE_CONF_BRAND_CHRYSLER = 8; //Chrysler
    public static final int COM_VEHICLE_CONF_BRAND_RAM = 11; //RAM
    public static final int COM_VEHICLE_CONF_BRAND_FIAT = 1; //Fiat
    public static final int COM_VEHICLE_CONF_BRAND_FIATPRO = 4; //Fiat Professional
    public static final int COM_VEHICLE_CONF_BRAND_ABARTH = 5; //Abarth
    public static final int COM_VEHICLE_CONF_BRAND_LANCIA = 2; //Lancia
    public static final int COM_VEHICLE_CONF_BRAND_ALFAROMEO = 3; //Alfa Romeo
    public static final int COM_VEHICLE_CONF_BRAND_MASERATI = 6; //Maserati
    public static final int COM_VEHICLE_CONF_BRAND_FORD = 15; //Ford
    public static final int COM_VEHICLE_CONF_BRAND_DEFAULT_UCONNECT = 99; // Default UCONNECT

    //画面サイズ
    public static final int COM_SCREENSIZE_DEFAULT = -1; //-1(未取得(デフォルト))
    public static final int COM_SCREENSIZE_7INCH = 0; //0 (7inch)
    public static final int COM_SCREENSIZE_8_4INCH = 1; //1 (8.4inch)
    public static final int COM_SCREENSIZE_10_25INCH = 2; //2 (10.25inch)
    public static final int COM_SCREENSIZE_10_1INCH = 3; //3 (10.1inch)
    public static final int COM_SCREENSIZE_10_1INCH_PORTRAIT = 4; //4 (10.1inch(portrait))

    //幅、高さ配列要素定義
    public static final int COM_SCREEN_ELEMENT_WIDTH = 0; //幅
    public static final int COM_SCREEN_ELEMENT_HEIGHT = 1; //高さ
    public static final int COM_SCREEN_ELEMENT_NUM = 2; //合計

    //画面サイズ情報 {幅, 高さ}
    //7inch{画面幅=1280, 画面高さ=768}
    public static final int[] COM_SCREEN_WH_7INCH = {1280, 768};
    //8.4inch{画面幅=1024, 画面高さ=768}
    public static final int[] COM_SCREEN_WH_8_4INCH = {1024, 768};
    //10.25inch{画面幅=1920, 画面高さ=720}
    public static final int[] COM_SCREEN_WH_10_25INCH = {1920, 720};
    //10.1inch{画面幅=1920, 画面高さ=1200}
    public static final int[] COM_SCREEN_WH_10_1INCH = {1920, 1200};
    //10.1inch(portrait){画面幅=1200, 画面高さ=1920}
    public static final int[] COM_SCREEN_WH_10_1INCH_PORTRAIT = {1200, 1920};

    //packageIndex
    public static final int COM_DIAG_PACKAGEINDEX_NONE = -1; //未設定
	
	//PNET Proxiサイズ
	public static final int COM_PNET_PROXI_SIZE = 128;
    //DTC
    public static final int COM_DIAG_DTC_OCCUR   = 0x01;    // 発生
    public static final int COM_DIAG_DTC_RESTORE = 0x02;    // 復帰
    public static final int COM_DIAG_DTC_NOT_TESTED = 0x03; // 未発生
   
    // USB Media HUB Port DTC
    public static final int COM_DIAG_UMH_PORT_DTC_NUM = 4;     // USB Media HUB 最大ポート数
    public static final int COM_DIAG_UMH_IGNORE_OCCUR_CNT = 5; // USB Media HUB のDTCでOCCURを無視し続ける回数。(3秒に一回カウントアップされるため、定義値X3秒間はOCCURの送信を抑止する。)

    //※値設定サンプル
    /*
    public enum SAMPLE____E_COM_DIAG_RESULT {
        OK(0),                                //!< OK
        NG(1),                                //!< NG

        NONE(COM_DIAG_INVLID_DATA);    //!< NONE

        private final int mId;
        SAMPLE____E_COM_DIAG_RESULT(int mId) {this.mId = mId;}
        public int getValue() {return this.mId;}
    }
    */
}
