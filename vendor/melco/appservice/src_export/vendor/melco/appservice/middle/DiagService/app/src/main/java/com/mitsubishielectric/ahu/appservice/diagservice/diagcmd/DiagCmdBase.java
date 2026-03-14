/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.diagservice.diagcmd;

import android.content.Intent;
import android.graphics.Point;
import android.location.GnssStatus;
import android.location.Location;
import android.os.RemoteException;
import android.widget.RemoteViews;
import android.os.SystemProperties;


import com.mitsubishielectric.ahu.appservice.diagservice.R;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComAppStartFunction;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagCmdSender;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComDiagJni;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMeConfig;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComMtxDefine;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComPdItem;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComResidentDataInfo;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComScreenFunction;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComSubPartitionFunction;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.ComUtil;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.MatrixCell;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcommon.StateTransitionMatrix;
import com.mitsubishielectric.ahu.appservice.diagservice.diagcore.DiagCore;
import com.mitsubishielectric.ahu.appservice.diagservice.diaghmi.DiagHmi;
import com.mitsubishielectric.ahu.appservice.diagservice.diagsystem.UserInterface;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CSRType;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr.ECUCertDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.keyinstalldiagservicemanager.KeyInstallDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;  // 不要？
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;


import com.tomtom.navinfo.INavInfoService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

@SuppressWarnings({"FieldCanBeLocal", "ImplicitArrayToString", "ConstantConditions"})
public class DiagCmdBase extends StateTransitionMatrix {
    // *****************************************************************************
    // 定数定義
    private static final int            DIAG_CMD_LOCALE_LANG_TAG        =    (0);
    private static final int            DIAG_CMD_LOCALE_LOC_TAG         =    (1);
	private static final int            DIAG_CMD_LOCALE_SYSTEM_TAG      =    (2);

    //currently active on ECU 
    // (the selected one by the customer)
    private static final byte       LANG_TYPE_CURRENTLY    = 'C';
    //available on the ECU
    // (the customer can select it because it is present also on Instrument Panel Cluster)
    private static final byte      LANG_TYPE_AVAILABLE    = 'A';
    //hidden on the ECU
    // (the customer cannot select this language due to the absence of the same language on the Instrument Panel
    private static final byte      LANG_TYPE_HIDDEN       = 'H';
    //Reserve Value
    private static final byte LOCALE_RESERVE_VAL = (0x00);

    //byteマスク
    private static final int DIAG_BYTE_MASK = (0xFF);
    //送信リトライ最大数
    private static final int DIAG_22500A_RETRY_MAX  = (20);
    private static final int DIAG_2F500A_RETRY_MAX  = (20);

    //Identificationデータサイズ
    private static final int DIAG_ID_DATA_SIZE  = (10);

    //Identificationデータ
    private static final byte DIAG_ID_NUMBER_OF_MODULES = (byte)(0x01);
    private static final byte DIAG_ID_MODULE_IDENTIFICATION = (byte)(0x01);
    private static final byte DIAG_ID_SUPPLIER_UPPER = (byte)(0x00);
    private static final byte DIAG_ID_SUPPLIER_LOWER = (byte)(0x85);

    //外部音声ソース使用情報取得関連定義値
    //elapsed time取得値上限
    private static final int DIAG_ELAPSED_TIME_MIN_MAX = 983025;
    private static final int DIAG_ELAPSED_TIME_SEC_MAX = DIAG_ELAPSED_TIME_MIN_MAX * 60;
    //elapsed time取得値変換値１
    private static final int DIAG_ELAPSED_TIME_CALC_1 = 60;
    //elapsed time取得値変換値２
    private static final int DIAG_ELAPSED_TIME_CALC_2 = 15;
    //Mem insertions取得値上限
    private static final int DIAG_MEM_INSERTIONS_MAX = 65535;
    //Mem Indexing取得値上限
    private static final int DIAG_MEM_INDEXING_MAX = 65535;

    //Language情報テーブル
    private final String[][] mLocaleDef = {
            //[Language TAG]    [Localeからの取得値]  [SystemSettingsからの取得値]
            {"ITI",            "it_IT",               "1500"},
            {"GED",            "de_DE",               "1501"},
            {"FRF",            "fr_FR",               "1504"},
            {"SPE",            "es_ES",               "1503"},
            {"PTP",            "pt_PT",               "1505"},
            {"ENG",            "en_GB",               "1502"},
            {"PLP",            "pl_PL",               "1506"},
            {"DUN",            "nl_NL",               "1507"},
            {"TRT",            "tr_TR",               "1509"},
            {"PTB",            "pt_BR",               "1508"},
            {"RUR",            "ru_RU",               "1513"},
            {"ENU",            "en_US",               "1511"},
            {"FRC",            "fr_CA",               "1512"},
            {"SPM",            "es_MX",               "1510"},
            {"MNC",            "zh_CN",               "1514"},
            {"JPJ",            "ja_JP",               "1515"},
            {"KOK",            "ko_KR",               "1516"},
            {"SAU",            "ar_SA",               "1517"},
    };
    	
    private ISystemSettingServiceInterface mSystemSettingServiceInterface = null;


    //AudioSource種別
    @SuppressWarnings("unused")
    private static final int AUDIOSOURCE_TYPE_NONE    = 0x00;
    private static final int AUDIOSOURCE_TYPE_AM      = 0x01;
    private static final int AUDIOSOURCE_TYPE_FM      = 0x02;
    private static final int AUDIOSOURCE_TYPE_SDARS   = 0x07;
    private static final int AUDIOSOURCE_TYPE_AUX     = 0x08;
    private static final int AUDIOSOURCE_TYPE_USB1    = 0x09;
    private static final int AUDIOSOURCE_TYPE_IPOD    = 0x0B;
    private static final int AUDIOSOURCE_TYPE_DAB     = 0x0C;
    private static final int AUDIOSOURCE_TYPE_BTAUDIO = 0x0D;
    private static final int AUDIOSOURCE_TYPE_USB2    = 0x0E;

    //ModeSelection種別
    private static final int MODE_SELECTION_IPRADIO   = 0x00; //Internet Radio (not available)
    private static final int MODE_SELECTION_AM        = 0x01; //AM
    private static final int MODE_SELECTION_FM        = 0x02; //FM
    private static final int MODE_SELECTION_VES       = 0x03; //VES (not available)
    private static final int MODE_SELECTION_CD_DVD    = 0x06; //CD or DVD
    private static final int MODE_SELECTION_SDARS     = 0x07; //SDARS
    private static final int MODE_SELECTION_AUX       = 0x08; //Aux Input
    private static final int MODE_SELECTION_USB1      = 0x09; //USB 1 (USB Media HUB Connection 1)
    private static final int MODE_SELECTION_SD        = 0x0A; //SD Card
    private static final int MODE_SELECTION_IPOD      = 0x0B; //IPOD
    private static final int MODE_SELECTION_DAB       = 0x0C; //DAB
    private static final int MODE_SELECTION_BTAUDIO   = 0x0D; //Bluetooth Audio A2DP
    private static final int MODE_SELECTION_USB2      = 0x0E; //USB 2 (USB Media HUB Connection 2)

    //NMEA
    private static final String DIAG_NMEA_GNGSA_KEY = "$GNGSA,";
    private static final String DIAG_NMEA_PERIOD_KEY = ",";

    //Video Input settings($2F 5100 03)
    private static final int DIAG_VIDEO_INPUT_SETTING_REAR = 0x01;  //Rear Camera Video Input

    //AV Signal Detection($31 01 0312)
    private static final int DIAG_AV_SIGNAL_DETECT_REAR = 0x04;  //Rear Camera-Video Test

    //Read - Supplier Manufacturer ECUSoftware Part Number($22 F194)
    private static final int UPDATE_PKG_VERSION_SIZE = 0x08; //UPDATE_PKG_VERSION Size
    private static final byte DIAG_ASCII_PERIODS_CODE = 0x2E; //.(ASCII)
    private static final byte DIAG_ASCII_SPACE_CODE = 0x20; //スペース(ASCII)

    //Read - IdentificationCode($22 F1A0)
    private static final int DIAG_22F1A0_RESPONCE_DATA_SIZE = 64; //応答データサイズ

    //Read - Bluetooth last pairing status($222905) BTラストペアリング状態変換
    private static final int DIAG_BT_LAST_PAIR_STATUS_OK = 0x00; //OK
    private static final int DIAG_BT_LAST_PAIR_STATUS_FAIL = 0x01; //Fail

    //Read - SSN(Security Serial Number)($22FF01)
    //Read - SSN(Security Serial Number)($222975)
    private static final String DIAG_SECFILE_PATH = "/sys/devices/soc0/serial_number"; //SSN 読み込み先パス
    //private static final String DIAG_SECFILE_PATH = "/sdcard/Download/serial_number";  //SSN 読み込み先パス(デバッグ用)
    private static final int DIAG_SSN_READ_MAX_SIZE = 255; //SSN読み込み最大サイズ

    //Read - SecurityKeyInstallStatus($22FF02)
    private static final long DIAG_KEY_INST_STATUS = 0x00; //SecurityKeyインストール状態
    private static final Byte DIAG_RES_KEY_INST_STS_NG = 0x00; //SecurityKeyインストール状態応答 - NG
    private static final Byte DIAG_RES_KEY_INST_STS_OK = 0x01; //SecurityKeyインストール状態応答 - OK

    //Read - ApplicationSoftwareIdentification (22F181)
    private static final String DIAG_BOOT_SLOT_A = "_a"; //起動面SW_PN_MCPU_A

    //Read - Build & Type(222952)
    //Build Flavor取得
    private static final String DIAG_JNI_GET_BUILDFLAVOR = "get_eFuseStatus";
    //FUSES_NOT_BLOWN
    private static final int DIAG_BUILDFLAVOR_FUSES_NOT_BLOWN_VAL = 0;
    private static final byte DIAG_BUILDFLAVOR_FUSES_NOT_BLOWN_ASCII = 'N';
    //PRODUCT Hash of Product Root Certificate is blown
    private static final int DIAG_BUILDFLAVOR_PRODUCT_VAL = 1;
    private static final byte DIAG_BUILDFLAVOR_PRODUCT_ASCII = 'P';
    //DEVELOPMENT Hash of Development Root Certificate is blown
    private static final int DIAG_BUILDFLAVOR_DEVELOPMENT_VAL = 2;
    private static final byte DIAG_BUILDFLAVOR_DEVELOPMENT_ASCII = 'D';
    //EFUSE_ERROR Error while communicating to qualcomm trust environment
    private static final int DIAG_BUILDFLAVOR_EFUSE_ERROR_VAL = -1;
    //Build Versionサイズ
    private static final int DIAG_BUILD_VERSION_SIZE = 8;

    //Write - PROXI Data(2E2023)
    //AutomaticUpdateFlag ON/OFF define
    private static final Byte DIAG_AUTO_UPDATE_FLAG_OFF = 0x00; //AutomaticUpdateFlag設定OFF
    private static final Byte DIAG_AUTO_UPDATE_FLAG_ON = 0x01; //AutomaticUpdateFlag設定OFF

    //Read - SoftwareInventory($222951)
    private static final int DIAG_SOFTWAREINVENTORY_SIZE = 100;

    //PROXI PRESENCE check
    private static final int DIAG_GETBYTE_OK = 0;
    private static final int DIAG_GETBYTE_ERR = 1;
    private static final int DIAG_GETBYTE_ABSENT = 2;

    //PROXI_FM2_PRESENCE Absent value
    private static final int DIAG_PROXI_FM2_PRESENCE_ABSENT = (0x00);

    //PROXI_SDARS_PRESENCE Absent value
    private static final int DIAG_PROXI_SDARS_PRESENCE_ABSENT = (0x00);
    	
    //PROXI_APPS_PRESENCE/PNET_PROXI_APPS_PRESENT Absent value
    private static final int DIAG_PROXI_APPS_PRESENCE_ABSENT = (0x00);

    //PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT Absent value
    private static final int DIAG_PROXI_DAB_PRESENCE_ABSENT = (0x00);

    //PROXI_AUX_PRESENCE/PNET_PROXI_EXTERNAL_PORT_TYPE Absent value
    private static final int DIAG_PROXI_AUX_PRESENCE_ABSENT = (0x00);

    //PROXI_USB_PRESENCE/PNET_PROXI_USB_PRESENCE Absent value
    private static final int DIAG_PROXI_USB_PRESENCE_ABSENT = (0x00);

    //PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE Absent value
    private static final int DIAG_PROXI_GPS_PRESENCE_ABSENT = (0x00);

    //PROXI_NAV_PRESENCE Absent value
    private static final int DIAG_PROXI_NAV_PRESENCE_ABSENT = (0x00);

    //EOL Reset($111F)
    //Executed EOL Reset value
    private static final byte EXEC_EOL_RESET_VAL = (0x01);

    //Read - CSR Read($222965)
    private static final int DIAG_CSR_MAX_SIZE = (2048);

    //Read - ECU Identity X.509 Certificate($22F1B6)
    private static final int DIAG_CERTIFICATE_MAX_SIZE = (4092);

    //IO-Control - Control In Motion Menu Control($2F500B03)
    private static final Byte DIAG_PARK_MENU_OPTION_DISABLE = 0x00; //Disable Park Menu Options
    private static final Byte DIAG_PARK_MENU_OPTION_ENABLE  = 0x01; //Enable Park Menu Options
    
    // GeographicalRegion情報
    // featuresetservice/Constants.java と同一の並びとしている。
    enum GeographicalRegion {
        NA,
        C_AMERICA,
        N_AMERICA,
        S_AMERICA,
        CARIBBEAN,
        EUROPE,
        AFRICA,
        MIDDLE_EAST,
        INDIA,
        C_ASIA,
        SE_ASIA,
        CHINA,
        JAPAN,
        KOREA,
        OCEANIA,
        ANTARTICA,
    }

    //Read - GNSS FW Version($22 FF23)
    private static final byte DIAG_GNSS_UPDATE_STATUS_POS = 0x00; //配列[0](GNSS FW UpdateStatus)のPropertyName
    private static final byte DIAG_GNSS_VERSION_POS       = 0x01; //配列[1](GNSS FW Version)のPropertyName
    private static final byte DIAG_GNSS_VERSION_LENGTH    = 92;   //GNSS Version最大文字数

    // *****************************************************************************
    // メンバ変数
    //Diag共通情報
    private final ComDiagCmdInfo mComInfo =     ComDiagCmdInfo.getInstance();
    //Diag送信コマンド
    private final ComDiagCmdSender mCmdSender =     ComDiagCmdSender.getInstance();

    private final ComResidentDataInfo mComResidentDataInfo = ComResidentDataInfo.getInstance(); //System停止時未初期化データ管理

    private final ComDataInfo mComDataInfo = ComDataInfo.getInstance(); //System停止時初期化データ管理

    private final ComMeConfig mComMeConfig = ComMeConfig.getInstance(); //ME_Config情報

    //実行中コマンド種別
    @SuppressWarnings("UnusedAssignment")
    private ComDiagCmdInfo.EDiagCmdType mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE;

    //応答待ちタイマー
    private Timer mAnsTimer = null;
    //リトライタイマー
    private Timer mRestryTimer = null;
    //リトライカウンター
    @SuppressWarnings("unused")     //将来拡張用
    private int mRetryCnt = 0;
    //TouchScreenTest監視タイマー
    private Timer mTouchTestTimer = null;
    //Locationデータ取得タイマ
    private Timer mLocationTimer = null;

    //Read - GPS Signal Data($22 2812)
    //GnssStatus受信有無情報
    private boolean mIsGnssStatusRcv;
    //NmeaMessage受信有無情報
    private boolean mIsNmeaMessageRcv;
    	
    // IO-Ctrl Parameter;
    private byte mParam2F500A = (byte)0xFF;	// mode
    	

    /*--------------------------------------------------------------------------------------------*/
    //Diagコマンド(222812)用情報管理クラス
    @SuppressWarnings("CanBeFinal")
    private static class DiagCmd222812Info {
        //[Data 0 ～ 1] GPS Date Year (Date Year (2 Byte))
        private byte[] mGpsDateYear;
        //[Data 2     ] GPS Date Month (Date Month (1 Byte))
        private byte mGpsDateMonth;
        //[Data 3     ] GPS Date Day (Date Day (1 Byte))
        private byte mGpsDateDay;
        //[Data 4     ] GPS UTC Hours (hr 0 to 23 (1Byte))
        private byte mGpsUtcHours;
        //[Data 5     ] GPS UTC Minutes (min 0 to 59 (1Byte))
        private byte mGpsUtcMinutes;
        //[Data 6 ～ 7] GPS UTC Seconds (Sec 0 to 59.99 seconds (.01,0))
        private byte[] mGpsUtcSeconds;
        //[Data 8 ～11] GPS Latitude (Means South) (-324M to 324M GPS Lattitude (4Byte))
        private byte[] mGpsLatitude;
        //[Data 12～15] GPS Longitude (Means West) (-648M to 648M GPS Longtitude (4Byte))
        private byte[] mGpsLongitude;
        //[Data 16    ] GPS Fix (GPS Fixed (1Byte))
        private byte mGpsFix;
        //[Data 17～18] GPS Velocity (0 to 65534 cm/Sec/bit Velocity (2Byte))
        private byte[] mGpsVelocity;
        //[Data 19～20] GPS Heading (Heading (2byte))
        private byte[] mGpsHeading;
        //[Data 21～22] GPS Ellipsoid Height (Height -1000 to 18000 m (2Byte))
        private byte[] mGpsEllipsoidHeight;
        //[Data 23～24] GPS Altitude (Height -1000 to 18000 m (2Byte))
        private byte[] mGpsAltitude;
        //[Data 25    ] GPS Signal Data 1 Bit Field (HexDump (1Byte))
        //              [bit0～3] GPS Visible Satellites (GPS (4Bit))
        //              [bit4～7] GPS Satellites Currently Tracked (GPS (4Bit))
        private byte mGpsSignalData;

        /**
         * コンストラクタ.
         *
         * @see            "-"
         */
        DiagCmd222812Info() {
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
         * @see            "-"
         */
        void clear() {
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
         * @see            "-"
         */
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        void changePrResponce(List<Byte> data) {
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

    //※以下でコンストラクタが実施されるためメンバ変数はこれより上に記載すること
    private static final DiagCmdBase M_THISINSTANCE = new DiagCmdBase();

    // -------------------------------------------------------------------------
    /*!
        本クラスのインスタンス取得
        @param            -
        @return            -
        @note
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    public static DiagCmdBase getInstance() {
        return M_THISINSTANCE;
    }

    //ILL
    class MtxIll extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    //NOP
    class MtxNop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {

        }
    }

    //機能開始要求
    class MtxFuncStartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能開始処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_BASE;
            //・機能開始応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_START_ANS, param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);
        }
    }

    //機能停止要求(アイドル, 運用中)
    class MtxFuncEndReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・HMI機能停止処理実施
            stopHmi();
            //・機能停止処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_BASE;
            //・機能停止応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
            //・状態：→System停止中
            setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_STOP);
        }
    }

    //機能停止要求(System停止中)
    class MtxFuncEndReqStop extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能停止応答→Core機能
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_BASE;
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_END_ANS, param1, param2);
        }
    }

    //機能再開要求
    class MtxFuncRestartReq extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            //・機能再開処理
            param1 = ComResidentDataInfo.COM_FUNC_START_INFO_CMD_BASE;
            //・機能再開応答→Core機能
            DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_FUNC_RESTART_ANS,
                                                param1, param2);
            //・状態：→運用中
            setState(ComMtxDefine.MtxStateCmdBaseMatrix.MTX_STATE_RUN);
        }
    }

    //Diagセッション要求
    class MtxOnReceiveCmdD204Req extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mComDataInfo.getReqSession()) {
                case ComDiagCmdInfo.DIAG_SESSION_TYPE_DEFAULT: //Default Session
                    //[Session = Default($1001)]
                    //・HMI機能停止処理実施
                    stopHmi();
                    //・In Motion Menu Control(Disable)
                    func_session_500b();
                    break;
                case ComDiagCmdInfo.DIAG_SESSION_TYPE_EXTENDED: //Extended Session
                case ComDiagCmdInfo.DIAG_SESSION_TYPE_VEHICLE: //VehicleManufacturerEndOfLine Session (FCA R1 Low仕様)
                default: //上記以外
                    //処理無し
                    break;
            }
            //・Diagセッション応答→Core機能
            mComResidentDataInfo.setSessionReqOnInfo(ComResidentDataInfo.COM_SESSION_REQ_INFO_CMD_BASE);
            DiagCore.getInstance().matrixFunc(
                    ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_ONRECEIVECMD_D204_ANS, param1, param2);
        }
    }

    //Diagコマンド動作指示
    class MtxDiagCmdOpeInst extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;                                //Diag受信コマンド情報
            ComDefine.EComDiagResult ret;                                 //処理結果

            //初期化
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
            cmdInfo.clear();
            ret = ComDefine.EComDiagResult.RESULT_CONTINUE;
            initTimer();

            //タイマー生成
            mAnsTimer = new Timer();
            mRestryTimer = new Timer();

            //・コマンド開始処理実施
            func_DiagCmdStart();

            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            //処理振り分け
            switch (cmdInfo.mCmdType) {
                case CMD_22280D:
                    //"[実行中コマンド種別=$22280D]
                    //・VehicleConfig取得(CountryCode)←→VehicleConfigManager
                    //　 getByte(key=""PROXI_COUNTRY_CODE"" or key=""PNET_PROXI_COUNTRY_CODE"", VCByte value)
                    //・応答Diagコマンド設定
                    //　取得したvalueを加工やチェックなくPR応答に設定
                    //"
                    func_22280D();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2E280D:
                    //"[実行中コマンド種別=$2E280D]
                    //・VehicleConfig設定(CountryCode)←→VehicleConfigManager
                    //　setByte(key=""PROXI_COUNTRY_CODE"" or key=""PNET_PROXI_COUNTRY_CODE"", value=Diagコマンドにて通知された付加データ(加工なし))
                    //・応答Diagコマンド設定
                    //  PR固定設定
                    //"
                    func_2E280D(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22280E:
                    //"[実行中コマンド種別=$22280E]
                    //・VehicleConfig取得(SplashScreen)←→VehicleConfigManager
                    //  getByte(key=""SPLASH_SCREEN"", VCByte value)
                    //・応答Diagコマンド設定
                    //　取得したvalueを加工やチェックなくPR応答に設定
                    //"
                    func_22280E();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2E280E:
                    //"[実行中コマンド種別=$2E280E]
                    //・VehicleConfig設定(SplashScreen)←→VehicleConfigManager
                    //　setByte(Key=""SPLASH_SCREEN"", value=Diagコマンドにて通知された付加データ(加工なし))
                    //・応答Diagコマンド設定
                    //　PR固定設定
                    //"
                    func_2E280E(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222952:
                    //[実行中コマンド種別=$222952]
                    //・Build Flavor取得←→DiagDaemon
                    //  sendMessage("get_eFuseStatus")
                    //
                    //・Build Flavor ASCII変換
                    //  ・[取得値 = 0 (FUSES_NOT_BLOWN)]
                    //       ・Build Flavor(ASCII) = 'N'
                    //  ・[取得値 = 1 (PRODUCT  Hash of Product Root Certificate is blown)]
                    //       ・Build Flavor(ASCII) = 'P'
                    //  ・[取得値 = 2 (DEVELOPMENT Hash of Development Root Certificate is blown)]
                    //       ・Build Flavor(ASCII) = 'D'
                    //  ・[取得値 = -1 (EFUSE_ERROR Error while communicating to qualcomm trust environment)]
                    //       ・NR(0x22)設定で終了
                    //  ・[その他]
                    //       ・NR(0x22)設定で終了
                    //
                    //・VehicleConfig取得(Build Version)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
                    //  ・[戻り値=ERR_FAILED]
                    //     ・NR(0x22)設定で終了
                    //  ・[取得サイズ != 8]
                    //     ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //  以下をPR応答に設定する
                    //  ・Data[0] : Build Flavor(ASCII)を設定
                    //  ・Data[1] : Build Versionのvalue[1]を設定
                    //  ・Data[2] : Build Versionのvalue[2]を設定
                    //
                    //【 (例) 取得値とPR応答付加データ設定内容 】
                    //取得値が以下の場合
                    //・sendMessage("get_eFuseStatus")の取得値
                    //  0x01
                    //・getByteArray(key="UPDATE_PKG_VERSION", byte[] value)の取得値
                    //  value[1]=0x01
                    //  value[2]=0x02
                    //  value[0],value[3～7]=0xXX(未評価)
                    //
                    //PR応答設定内容
                    //  ・Data[0] = 0x50('P')
                    //  ・Data[1] = 0x01
                    //  ・Data[2] = 0x02
                    func_222952();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2E2023:
                    //[実行中コマンド種別=$2E2023]
                    //・VehicleConfig設定(AllData)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().setByteArray(
                    //          key=""PROXI_ALL_DATA"", value=Diagコマンドにて通知された付加データリスト(加工なし))
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //　PR固定設定
                    //
                    //・[PR固定設定時]
                    //  ・ProxiData個別設定処理
                    //    Matrix(System) - 内部処理(ProxiData個別設定)実施
                    //  ・ME_Config更新処理
                    //    Matrix(System) - 内部処理(ME_Config更新)実施
                    //
                    //　・[画面情報->画面サイズ != -1(未取得)]　
                    //　　  ・Screen更新処理実施(CRC Check無, SplashScreen)
                    //    　　Matrix(System) - 内部処理(Screen更新処理)実施
                    //　　  ・Screen更新処理実施(CRC Check無, StartupAnimation)
                    //    　　Matrix(System) - 内部処理(Screen更新処理)実施
                    //
                    //  ・SubPartition更新処理実施(CRC Check無, SubPartition1)
                    //    Matrix(System) - 内部処理(SubPartition更新処理)実施
                    //
                    //  ・AutomaticUSB Update Flag更新機能実施
                    //    ・VehicleConfig取得(AutomaticUSB Update Flag)←→VehicleConfigManager
                    //       VehicleConfigManager.getInstance().getByte(key=""AUTO_UPDATE_FLAG"", Byte& value)
                    //        ・[戻り値=ERR_FAILED]
                    //        ・[取得値=DIAG_AUTO_UPDATE_FLAG_ON(0x01)]
                    //          ・VehicleConfig設定(AutomaticUSB Update Flag)←→VehicleConfigManager
                    //            VehicleConfigManager.getInstance().setByte(
                    //                          Key=""AUTO_UPDATE_FLAG"", value=DIAG_AUTO_UPDATE_FLAG_OFF(0x00))
                    //            ※戻り値評価しない
                    func_2E2023(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22F180:
                    //"[実行中コマンド種別=$22F180]
                    //・VehicleConfig取得(BootSoftwareIdentification)←→VehicleConfigManager
                    //  getByteArray(key=""SW_PN_VCPU"", byte[] value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    取得したvalueより以下の変換を行い応答を設定する。
                    //    ・取得サイズが10Byteではない場合:NR(0x22)応答設定
                    //    ・取得サイズが10Byteの場合:PR応答設定
                    //        Data[0]⇒0x01固定
                    //        Data[1]⇒0x01固定
                    //        Data[2]～[11]⇒取得したvalueを設定
                    //        Data[12]⇒0x00固定
                    //        Data[13]⇒0x85固定"
                    func_22F180();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22F181:
                    //[実行中コマンド種別=$22F181]
                    //・起動面取得←→IBootControl
                    //  mBootService = IBootControl.getService()
                    //  slot = mBootService.getCurrentSlot()
                    //  ・[起動面取得失敗]
                    //    ・NR(0x22)設定で終了
                    //
                    //  ・[起動面取得戻り値=0]
                    //    ・VehicleConfig取得(ApplicationSoftwareIdentification)←→VehicleConfigManager
                    //      VehicleConfigManager.getInstance().getByteArray(key="SW_PN_MCPU_A", byte[] value)
                    //      ・[戻り値=ERR_FAILED]
                    //         ・NR(0x22)設定で終了
                    //
                    //  ・[起動面取得戻り値=0以外]
                    //    ・VehicleConfig取得(ApplicationSoftwareIdentification)←→VehicleConfigManager
                    //      VehicleConfigManager.getInstance().getByteArray(key="SW_PN_MCPU_B", byte[] value)
                    //      ・[戻り値=ERR_FAILED]
                    //         ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    取得したvalueより以下の変換を行い応答を設定する。
                    //    ・取得サイズが10Byteではない場合:NR(0x22)応答設定
                    //    ・取得サイズが10Byteの場合:PR応答設定
                    //        Data[0]⇒0x01固定
                    //        Data[1]⇒0x01固定
                    //        Data[2]～[11]⇒取得したvalueを設定
                    //        Data[12]⇒0x00固定
                    //        Data[13]⇒0x85固定
                    func_22F181();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22F182:
                    //"[実行中コマンド種別=$22F182]
                    //・VehicleConfig取得(ApplicationDataIdentification)←→VehicleConfigManager
                    //  getByteArray(key=""SW_PN_MCPU_A"", byte[] value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    取得したvalueより以下の変換を行い応答を設定する。
                    //    ・取得サイズが10Byteではない場合:NR(0x22)応答設定
                    //    ・取得サイズが10Byteの場合:PR応答設定
                    //        Data[0]⇒0x01固定
                    //        Data[1]⇒0x01固定
                    //        Data[2]～[11]⇒取得したvalueを設定
                    //        Data[12]⇒0x00固定
                    //        Data[13]⇒0x85固定"
                    func_22F182();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2F510003:
                    //[実行中コマンド種別=$2F510003]
                    //・[Request Prameter != 0x01(Rear Camera Video Input)]
                    //    ・NR(0x31)設定で終了
                    //・要求Diagコマンド転送←→CameraService
                    //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
                    //                 .getDiagnostic().sendDiagCommand(byte[] command)
                    //
                    //    command：V-CPUから通知された要求Diagコマンドを設定
                    //             (例)2F 51 00 03 zz
                    //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
                    //    ・NR(0x22)設定で終了
                    //・応答Diagコマンド設定
                    //    NormalRvcServiceInterfaceからの応答結果(res)を設定
                    //    ※内容評価せずそのまま設定
                    func_2F510003(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2F510000:
                    //[実行中コマンド種別=$2F510000]
                    //・要求Diagコマンド転送←→CameraService
                    //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
                    //                 .getDiagnostic().sendDiagCommand(byte[] command)
                    //
                    //    command：V-CPUから通知された要求Diagコマンドを設定
                    //             (例)2F 51 00 00
                    //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
                    //    ・NR(0x22)設定で終了
                    //・応答Diagコマンド設定
                    //    NormalRvcServiceInterfaceからの応答結果(res)を設定
                    //    ※内容評価せずそのまま設定
                    func_2F510000(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_31010312:
                    //[実行中コマンド種別=$31010312]
                    //・[Request Prameter != 0x04(Rear Camera-Video Test)]
                    //    ・NR(0x31)設定で終了
                    //・要求Diagコマンド転送←→CameraService
                    //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
                    //                 .getDiagnostic().sendDiagCommand(byte[] command)
                    //
                    //    command：V-CPUから通知された要求Diagコマンドを設定
                    //             (例)31 01 03 12 zz
                    //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
                    //    ・NR(0x22)設定で終了
                    //・応答Diagコマンド設定
                    //    NormalRvcServiceInterfaceからの応答結果(res)を設定
                    //    ※内容評価せずそのまま設定
                    func_31010312(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_31020312:
                    //[実行中コマンド種別=$31020312]
                    //・要求Diagコマンド転送←→CameraService
                    //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
                    //                 .getDiagnostic().sendDiagCommand(byte[] command)
                    //
                    //    command：V-CPUから通知された要求Diagコマンドを設定
                    //             (例)31 02 03 12
                    //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
                    //    ・NR(0x22)設定で終了
                    //・応答Diagコマンド設定
                    //    NormalRvcServiceInterfaceからの応答結果(res)を設定
                    //    ※内容評価せずそのまま設定
                    func_31020312(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_31030312:
                    //[実行中コマンド種別=$31030312]
                    //・要求Diagコマンド転送←→CameraService
                    //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
                    //                 .getDiagnostic().sendDiagCommand(byte[] command)
                    //
                    //    command：V-CPUから通知された要求Diagコマンドを設定
                    //             (例)31 03 03 12
                    //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
                    //    ・NR(0x22)設定で終了
                    //・応答Diagコマンド設定
                    //    NormalRvcServiceInterfaceからの応答結果(res)を設定
                    //    ※内容評価せずそのまま設定
                    func_31030312(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22283F:
                case CMD_2E283F:
                    //"[実行中コマンド種別=$22283F]
                    //[実行中コマンド種別=$2E283F]
                    //V-CPUで対応するコマンドになったためbreak
                    //・CameraService_Diagコマンド要求(受信Diagコマンド)→CameraService
                    //     request○○  ( List<byte> mData) ★QA
                    //       付加データにDiagコマンド(cmd id含む)をそのまま加工なく設定
                    //
                    //       ・[送信失敗時]
                    //           ・リトライタイマー開始(1秒)
                    //       ・[送信成功時]
                    //           ・応答タイマー開始(10秒)
                    //"
                    break;
                case CMD_222903:
                    //"[実行中コマンド種別=$222903]
                    //・BT Disconnect数取得(同期型)→PhoneService
                    //    byte[] IDeviceManagerService::getTotalNumberOfDisconnections( void )
                    //
                    //・[取得配列数 != 4]
                    //   ・NR(0x22)設定
                    //・[取得配列数 = 4]
                    //   ・応答Diagコマンド設定
                    //        以下項目について、PhoneServiceからの取得値を加工や範囲チェックなくPR応答に設定する
                    //        ・[Data0] during current IgnitionON
                    //        ・[Data1] during previous IgnitionON
                    //        ・[Data2] during the 2nd previous IgnitionON
                    //        ・[Data3] during the 3rd previous IgnitionON
                    //"
                    func_222903();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222905:
                    //"[実行中コマンド種別=$222905]
                    //・BTラストペアリング状態取得(同期型)→PhoneService
                    //   int IDeviceManagerService::getLastPairingStatus( void )
                    //
                    //・応答Diagコマンド設定
                    //    ・[Data0] Bluetooth last pairing status
                    //        ・[BTラストペアリング状態 = 0]
                    //            ・0x00(OK)設定
                    //        ・[その他]
                    //            ・0x01(Fail)設定
                    func_222905();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222953:
                    //"[実行中コマンド種別=$222953]
                    //・電話帳数取得(同期型)→PhoneService
                    //    int[] IPhoneService::getDownloadedPhoneBooksSize( void )
                    //
                    //・[取得配列数 != 4]
                    //   ・NR(0x22)設定
                    //・[取得配列数 = 4]
                    //    ・応答Diagコマンド設定
                    //        以下項目について、PhoneServiceからの取得値を加工や範囲チェックなくPR応答に設定する
                    //        2ByteデータはData0:High Data1:Lowで設定する。
                    //
                    //        ・Data0,1  : 取得した配列Index 0の値を設定
                    //        ・Data2,3  : 取得した配列Index 1の値を設定
                    //        ・Data4,5  : 取得した配列Index 2の値を設定
                    //        ・Data6,7  : 取得した配列Index 3の値を設定
                    func_222953();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222A00:
                    //"[実行中コマンド種別=$222A00]
                    //・BTアドレス取得要(同期型)→PhoneService
                    //    String IDeviceManagerService::getBtMacAddress( void )
                    //
                    //・PR応答付加データ設定
                    //    以下項目について取得した文字列(BTアドレス)をHEX変換しPR応答に設定する
                    //    Data0～5:Bluetooth MAC Address (HEX (6 Byte))
                    //      (変換例)取得文字列:001a2b3c4d5eの場合
                    //                  Data0～5:0x00 0x1a 0x2b 0x3c 0x4d 0x5e
                    //
                    //     ・[変換不可の場合]
                    //          ・NR(0x22)設定で終了
                    //    　　　　　(変換不可ケース)
                    //                 ・取得文字数12文字以外の場合
                    //                 ・HEX数値(0～9,a～f,A～F)以外の文字を含む場合
                    //"
                    func_222A00();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222901:
                    //[実行中コマンド種別=$222901]
                    //・外部音声ソース使用情報取得要求→MediaService
                    //  ・elapsed time取得(I/F 同期型)
                    //    int IMediaDiagInterface::getDeviceElapsedTime(SourceType)
                    //    ・取得値丸め：取得値が983025を超える場合、983025に丸める
                    //    ・データ変換：応答値(HEX) = 取得値 / 60 / 15
                    //  ・Mem insertions取得(I/F 同期型)
                    //    int IMediaDiagInterface::getDeviceMemoryInsertions(SourceType)
                    //    ・取得値丸め：取得値が65535を超える場合、65535に丸める
                    //    ・データ変換：不要
                    //  ・Mem Indexing取得(I/F 同期型)
                    //    int IMediaDiagInterface::getDeviceMemoryIndexing(SourceType)
                    //    ・取得値丸め：取得値が65535を超える場合、65535に丸める
                    //    ・データ変換：不要
                    //  (指定するSourceType)
                    //  ・「USB 1 & SD」の場合：  USB1
                    //  ・「AUX Input」の場合 :   AUX
                    //  ・「USB 2 & SD」の場合:   USB2
                    //
                    //・応答Diagコマンド設定
                    //    情報取得し以下のPR応答付加データを設定する。
                    //    2ByteデータはData0:High Data1:Lowで設定する。
                    //
                    //    External Source Historical Data(14Byte)
                    //      [Data0 ～ 1] USB 1 & SD - elapsed time
                    //      [Data2 ～ 3] USB 1 & SD - Mem insertions
                    //      [Data4 ～ 5] USB 1 & SD - Mem Indexing
                    //      [Data6 ～ 7] AUX Input  - elapsed time
                    //      [Data8 ～ 9] USB 2 & SD - elapsed time
                    //      [Data10～11] USB 2 & SD - Mem insertions
                    //      [Data12～13] USB 2 & SD - Mem Indexing
                    func_222901();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22500A:
                    //"[実行中コマンド種別=$22500A]
                    //・AudioSource取得要求→AudioModeManager
                    //    void AudioModeManager::requestLastAudio(AudioModeManager.Callback<java.lang.Integer> callback)
                    //    ・[送信失敗時]
                    //        ・リトライタイマー開始(1秒)
                    //    ・[送信成功時]
                    //        ・応答タイマー開始(10秒)
                    //"
                    func_22500A();
                    ret = ComDefine.EComDiagResult.RESULT_CONTINUE;        //非同期の応答を待つため、コマンド終了処理を実施しない
                    break;
                case CMD_2F500A03:
                    //[実行中コマンド種別=$2F500A03]
                    //    Mode Selection(要求Diagコマンドデータ)の値により以下の処理を行う
                    //    ・[AM(0x01)]
                    //    ・[FM(0x02)]
                    //    ・[DAB(0x0C)]
                    //
                    //        ・バンド変更要求→RadioService
                    //           IRadioService.requestChangeBand  ( int  band )
                    //           付加データbandにはRadioService定義値(BAND_AM or BAND_FM or BAND_DAB)を設定する
                    //           ・[送信失敗時]
                    //               ・リトライタイマー開始(1秒)
                    //           ・[送信成功時]
                    //              ・応答タイマー開始(10秒)
                    //
                    //    ・[Aux Input(0x08)]
                    //    ・[USB 1 (USB Media HUB Connection 1)(0x09)]
                    //    ・[IPOD(0x0B)]
                    //    ・[Bluetooth Audio A2DP(0x0D)]
                    //    ・[USB 2 (USB Media HUB Connection 2)(0x0E)]
                    //    ・[SDARS(0x07)]
                    //        ・音楽ソース変更 SourceTypeの設定
                    //            ・[Aux Input(0x08)]の場合
                    //                ・「AUX」設定
                    //            ・[USB 1 (USB Media HUB Connection 1)(0x09)]の場合
                    //                ・「USB1」設定
                    //            ・[Bluetooth Audio A2DP(0x0D)]の場合
                    //                ・「BTA」設定
                    //            ・[USB 2 (USB Media HUB Connection 2)(0x0E)]の場合
                    //                ・「USB2」設定
                    //            ・[SDARS(0x07)]
                    //                ・Constants.SourceType.SIRIUS_XM設定
                    //            ・[IPOD(0x0B)]の場合
                    //                ・USB Device種別取得←→MediaService
                    //                    int IMediaDiagInterface.getUsbDeviceType(SourceType)
                    //                    ★QA No177③
                    //                    ※パラメータSourceType=USB1,USB2を設定して順に実施する。
                    //                    ※戻り値DeviceType = IPODのものを音楽ソース変更のSourceTypeとする。
                    //                    ※どちらもDeviceType = IPODの場合、USB1を優先。
                    //                    ※どちらもDeviceType = IPODではなかった場合、NR(0x22)応答設定で終了。
                    //        ・音楽ソース変更←→MediaService
                    //            void IMediaServiceInterface.switchSource (int SourceType)
                    //        ・PR応答設定
                    //
                    //    ・[SD Card(0x0A)] ※Toro向け非対応項目
                    //        ・NR(0x22)応答設定
                    //
                    //    ・[Internet Radio (not available)(0x00)]
                    //    ・[CD or DVD(0x06)]
                    //    ・[VES (not available)(0x03)]
                    //    ・[上記以外]
                    //        ・NR(0x22)応答設定
                    ret = func_2F500A03(cmdInfo);
                    break;
                case CMD_2F500A00:
                    //"[実行中コマンド種別=$2F500A00]
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    //
                    //"
                    func_2F500A00();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2F500900:
                    //"[実行中コマンド種別=$2F500900]
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    //"
                    func_2F500900();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2F501000:
                    //"[実行中コマンド種別=$2F501000]
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    //
                    //"
                    func_2F501000();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222921:        //222921(Read - Available Languages    ($22 2921))
                    //"[実行中コマンド種別=$222921]
                    //・Language情報取得
                    //    ・利用可能Language取得一覧取得←→標準API(Locale)
                    //       getAvailableLocales
                    //       ※配列で一覧が取得される
                    //    ・現在設定Language取得←→標準API(Locale)
                    //       getDefault
                    //
                    //・応答Diagコマンド設定
                    //    ・PR応答付加データ初期化(0x00)
                    //    ・Languageテーブルの要素分(18項目)ループ
                    //        テーブルの上から順に各要素で以下を実施する
                    //        (Language19,20は未使用で0x00埋めになる)
                    //
                    //        ・付加データ「Language TAG (ASCII (3 Byte))」設定
                    //            Languageテーブルの[Language TAG]の値を固定設定
                    //
                    //        ・付加データ「Language Availability (ASCII (1Byte))」設定
                    //            Languageテーブルの[Locale取得値]と比較して各チェックを行い設定する
                    //
                    //            ・現状設定Languageチェック
                    //                getDefault取得値と比較
                    //                ・[一致]
                    //                    ・'C'(ASCII)を設定
                    //                    ・次の要素(次のループ)へ移行
                    //                ・[不一致]
                    //                    ・利用可能Languageチェックへ移行
                    //
                    //            ・利用可能Languageチェック
                    //                 getAvailableLocalesで取得したLocale配列(locale[i].toStringで取得))に存在するかチェック
                    //                ・[一致]
                    //                    ・'A'(ASCII)を設定
                    //                    ・次の要素(次のループ)へ移行
                    //                ・[不一致]
                    //                    ・どちらにも一致しなかった場合へ移行
                    //
                    //            ・どちらにも一致しなかった場合
                    //                ・'H'(ASCII)を設定
                    //                ・次の要素(次のループ)へ移行
                    //"
                    //
                    func_222921();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222922:        //222922(Read - Current Language        ($22 2922))
                    //"[実行中コマンド種別=$222922]
                    //・Language情報取得
                    //    ・現在設定Language取得←→標準API(Locale)
                    //       getDefault
                    //
                    //・応答Diagコマンド設定
                    //    LanguageテーブルからgetDefaultで取得したLocaleをサーチ
                    //
                    //    ・[一致]
                    //         PR応答付加データ(Current Language (ASCII (3 Byte)))にヒットした要素の[Language TAG]を設定
                    //    ・[不一致]
                    //         NR(0x22)応答設定
                    //"
                    func_222922();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_222812:
                    //"[実行中コマンド種別=$222812]
                    //・応答Diagコマンド設定
                    //   ・PR応答付加データ初期化
                    //      [Data 16    ] GPS Fix (GPS Fixed (1Byte))のみ0x01設定
                    //      その他は0x00埋め
                    //
                    //    ・[Data 0 ～ 1] GPS Date Year (Date Year (2 Byte)) :0x00..0xFFFF (例)2018年の場合：0x07E2
                    //    ・[Data 2     ] GPS Date Month (Date Month (1 Byte)) :0x00..0x0C   (例)12月の場合：0x0C
                    //    ・[Data 3     ] GPS Date Day (Date Day (1 Byte)) :0x00..0x1F   (例)31日の場合：0x1F
                    //    ・[Data 4     ] GPS UTC Hours (hr 0 to 23 (1Byte)) :0x00..0x17   (例)23時の場合：0x17
                    //    ・[Data 5     ] GPS UTC Minutes (min 0 to 59 (1Byte))  :0x00..0x3B   (例)59分の場合：0x3B
                    //    ・[Data 6 ～ 7] GPS UTC Seconds (Sec 0 to 59.99 seconds (.01,0)):0x00..0x176F
                    //                    (例)59.99秒の場合：0x176F
                    //        共通情報(Location)のgetTime()の取得値を使用して設定する。
                    //        (加工方法)
                    //          Year～Minutesはそのまま設定。
                    //          Secondsはminと合わせて100倍した整数部分(小数点切り捨て)を設定。
                    //
                    //    ・[Data 8 ～11] GPS Latitude (Means South) (-324M to 324M GPS Lattitude (4Byte))
                    //        共通情報(Location)のgetLatitude()の取得値を使用して設定する。
                    //
                    //        (加工方法)★QA
                    //          lat = (long)((getLatitude取得値+3.24e-008)/0.301749);
                    //          lat:Diagコマンドデータ設定値
                    //
                    //          (例)
                    //             -324000000の場合：
                    //             324000190の場合：
                    //
                    //    ・[Data 12～15] GPS Longitude (Means West) (-648M to 648M GPS Longtitude (4Byte))
                    //        内部保持しているdouble getLongitude()の取得値を使用して設定する。
                    //
                    //        (加工方法)    ★QA
                    //          lon = (long)((getLongitude取得値+6.48e-008)/0.301749);
                    //          lon:Diagコマンドデータ設定値
                    //
                    //          (例)
                    //              -648000000の場合：
                    //              648000000の場合：
                    //
                    //    ・[Data 16    ] GPS Fix (GPS Fixed (1Byte))
                    //        ★QA
                    //
                    //    ・[Data 17～18] GPS Velocity (0 to 65534 cm/Sec/bit Velocity (2Byte))
                    //    ・[Data 19～20] GPS Heading (Heading (2byte))
                    //    ・[Data 21～22] GPS Ellipsoid Height (Height -1000 to 18000 m (2Byte))
                    //    ・[Data 23～24] GPS Altitude (Height -1000 to 18000 m (2Byte))
                    //    ・[Data 25    ] GPS Signal Data 1 Bit Field (HexDump (1Byte))
                    //                         [bit0～3] GPS Visible Satellites (GPS (4Bit))
                    //                         [bit4～7] GPS Satellites Currently Tracked (GPS (4Bit))
                    //        ★QA
                    //
                    //"
                    //
                    ret = func_222812();
                    break;
                case CMD_2F500D03:
                    //[実行中コマンド種別=$2F500D03]
                    //・[実施中HMI機能 = DisableUserInputs]
                    //    ・NR(0x22)応答設定で終了
                    //
                    //・受信パラメータ(Screen Test Pattern)チェック
                    //    ・[Not Valid(0x00)]
                    //    ・[White Raster(0x01)]
                    //    ・[Black Raster(0x02)]
                    //    ・[Ten Steps(0x03)]
                    //    ・[Y-Ramp(0x04)]
                    //    ・[One dot Oblique Line Square Line(0x05)]
                    //        ・次の処理へ移行
                    //    ・[上記以外]
                    //        ・NR(0x31)応答設定で終了
                    //
                    //・[受信パラメータ(Screen Test Pattern) = Not Valid(0x00)]
                    //    ・[実施中HMI機能 = ScreenTestPattern]
                    //    ・[実施中HMI機能 = TouchScreenTest]
                    //        ・HMI機能停止処理実施
                    //        ・PR応答設定で終了
                    //    ・[実施中HMI機能 = NONE(実施機能なし)]
                    //        ・PR応答設定で終了
                    //
                    //・[受信パラメータ(Screen Test Pattern) != Not Valid(0x00)]
                    //    ・[TouchScreenTest監視タイマー作動中]
                    //        ・TouchScreenTest監視タイマー停止
                    //    ・DiagHMI非表示(終了)
                    //        Activityインスタンス.finish
                    //    ・DiagHMI表示(起動)
                    //        startActivity
                    //        ※受信パラメータ(Screen Test Pattern)によりDiagHMI一覧のHMIを表示
                    //    ・実施中HMI機能設定：ScreenTestPattern
                    ret = func_2F500D03();
                    break;
                case CMD_2F500D00:
                    //[実行中コマンド種別=$2F500D00]
                    //・[実施中HMI機能 = DisableUserInputs]
                    //・[実施中HMI機能 = TouchScreenTest]
                    //・[実施中HMI機能 = NONE(実施機能なし)]
                    //    ・NR(0x24)応答設定で終了
                    //・[実施中HMI機能 = ScreenTestPattern]
                    //    ・HMI機能停止処理実施
                    //    ・PR応答設定で終了
                    ret = func_2F500D00();
                    break;
                case CMD_31010302:
                    //[実行中コマンド種別=$31010302]
                    //・[実施中HMI機能 = DisableUserInputs]
                    //    ・PR応答設定で終了
                    //
                    //・[実施中HMI機能 = ScreenTestPattern]
                    //・[実施中HMI機能 = TouchScreenTest]
                    //    ・[TouchScreenTest監視タイマー作動中]
                    //        ・TouchScreenTest監視タイマー停止
                    //    ・DiagHMI非表示(終了)
                    //        Activityインスタンス.finish
                    //    ・実施中HMI機能設定：NONE
                    //
                    //・Popup表示→PopupService
                    //    ・Popup表示情報(PopupReqInfo)設定
                    //        ・RemoteViews views = new RemoteViews(
                    //              getPackageName(), R.layout.diaghmi_deterrence_operation.xml);
                    //        //[不要]・views.setTextViewText(R.id.Title, "");
                    //        //[不要]・views.setTextViewText(R.id.Message, "");
                    //        ・setShowPriority:10                  //Priority:最高
                    //        ・setRemovalType:REMOVAL_TYPE_REMAIN  //消去：なし
                    //        ・setDisplayTime:0                    //表示時間:無制限
                    //        ・setContent(views)
                    //        ・setUserOperation(false)             //ユーザ操作:不可
                    //        ・setDisplayPosition([Diag内部定義関数]getFullDisplayPosition(), true) //全画面表示
                    //    ・Popup表示
                    //        int PopupManager::show (ExtPopupReqInfo popupReqInfo,
                    //                                ExtPopupNotificationListener mPopupServiceListener)
                    //        ・戻り値を表示中Popup情報->ReceiptNumberに設定
                    //          ※ReceiptNumberはPopup消去時に使用
                    //
                    //・実施中HMI機能情報設定：DisableUserInputs
                    //・PR応答設定で終了
                    ret = func_31010302();
                    break;
                case CMD_31010321:
                    //[実行中コマンド種別=$31010321]
                    //・[実施中HMI機能 = DisableUserInputs]
                    //    ・NR(0x22)応答設定で終了
                    //・[実施中HMI機能情報 = ScreenTestPattern]
                    //・[実施中HMI機能 = TouchScreenTest]
                    //・[実施中HMI機能情報 = NONE(実施機能なし)]
                    //    ・HMI機能停止処理実施
                    //    ・TouchScreenTest結果情報更新：「NOT OK/Not pressed」
                    //    ・DiagHMI表示(起動)
                    //        startActivity
                    //        ※DiagHMI一覧(TouchScreenTest)の内容を表示
                    //        ※ボタンは数値(NOT OK / Not pressed)の状態で表示
                    //    ・実施中HMI機能設定：TouchScreenTest
                    //    ・TouchScreenTest監視タイマー開始(30秒)
                    ret = func_31010321();
                    break;
                case CMD_31030321:
                    //[実行中コマンド種別=$31030321]
                    //・[TouchScreenTest結果情報 = NONE(未実施)]
                    //    ・NR(0x24)応答設定で終了
                    //・[TouchScreenTest結果情報 != NONE(未実施)]
                    //     ・PR応答設定で終了
                    //         付加データ設定：TouchScreenTest結果情報
                    //                         (reserved領域は0固定設定)
                    ret = func_31030321();
                    break;
                case CMD_31010324:
                    //2019.4.15 Security対応により追加
                    //[実行中コマンド種別=$31010324]
                    func_31010324();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_31030324:
                    //2019.4.15 Security対応により追加
                    //[実行中コマンド種別=$31030324]
                    func_31030324();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_3101FFF1:
                    //2019.4.15 Security対応により追加
                    //[実行中コマンド種別=$3101FFF1]
                    ret = func_3101FFF1(cmdInfo);
                    break;
                //case CMD_2F500C00:
                //    //"[実行中コマンド種別=$2F500C00]
                //    //・応答Diagコマンド設定
                //    //"
                //    break;
                case CMD_2F501100:
                    //[実行中コマンド種別=$2F501100]
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    func_2F501100();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                //case CMD_2F501200:
                //    //"[実行中コマンド種別=$2F501200]
                //    //・応答Diagコマンド設定
                //    //"
                //    break;
                case CMD_22F194:
                    //[実行中コマンド種別=$22F194]
                    //・VehicleConfig取得(UPDATE_PKG_VERSION)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[取得サイズ != 8 byte]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    取得したvalueをPR応答に変換し応答を設定する。
                    //    ・変換不可の場合:NR(0x22)応答設定
                    //    ・その他:PR応答設定
                    //        Data[0]～[7]:valueを変換した値
                    //        Data[8]～[10]:0x20(ASCIIのスペース)埋め
                    //
                    //    (詳細：value→PR応答設定方法)
                    //      valueの配列インデックス1～3の値を10進数のASCIIに変換する。
                    //      また、各値の間に固定で"."を挟む。
                    //      終端3byteは0x20(ASCIIのスペース)で埋める。
                    //      例) 以下の取得値valueの場合のPR応答(Data[0]～[10])の設定内容(Hex表記)
                    //          取得値value:          xx 09 0A 10 xx xx xx xx
                    //          PR応答(Data[0]～[10])：30 39 2E 31 30 2E 31 36 20 20 20
                    //                                 (0  9  .  1  0  .  1  6 スペース)
                    //          ※取得値valueの値(1byte分)が10進数100以上(3桁以上)の場合は変換不可とする。
                    func_22f194();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22F195:
                    //[実行中コマンド種別=$22F195]
                    //・VehicleConfig取得(UPDATE_PKG_VERSION)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[取得サイズ != 8 byte]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    Data[0]～[1]:取得したvalueのインデックス1～2の値
                    //
                    //    (詳細：value→PR応答設定方法)
                    //      取得したvalueの内容は評価せずそのまま設定
                    //      例) 以下の取得値valueの場合のPR応答(Data[0]～[1])の設定内容(Hex表記)
                    //          取得値value:          xx 06 04 02 xx xx xx xx
                    //          PR応答(Data[0]～[1])：06 04
                    func_22f195();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22F1A0:
                    //[実行中コマンド種別=$22F1A0]
                    //・VehicleConfig取得(UPDATE_PKG_VERSION)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[取得サイズ != 8 byte]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    取得したvalueをPR応答に変換し応答を設定する。
                    //    ・変換不可の場合:NR(0x22)応答設定
                    //    ・その他:PR応答設定
                    //        ・ECU Sw Number<ASCII (11Byte)>
                    //            Data[40]～[47]:valueを変換した値
                    //            Data[48]～[50]:0x20(ASCIIのスペース)埋め
                    //        ・ECU Sw Version Number<HexDump (2Byte)>
                    //            Data[51]～[52]:取得したvalueのインデックス1～2の値
                    //            ※取得したvalueの内容は評価しない
                    //        ・その他項目
                    //            0x00埋め
                    //   (詳細：value→PR応答設定方法)
                    //      ・ECU Sw Number<ASCII (11Byte)>
                    //        valueの配列インデックス1～3の値を10進数のASCII変換する。
                    //        また、各値の間に固定で"."を挟む。
                    //        終端3byteは0x20(ASCIIのスペース)で埋める。
                    //        例) 以下の取得値valueの場合のPR応答(Data[40]～[50])の設定内容(Hex表記)
                    //            取得値value:          xx 09 0A 10 xx xx xx xx
                    //            PR応答(Data[40]～[50]): 30 39 2E 31 30 2E 31 36 20 20 20
                    //                                    (0  9  .  1  0  .  1  6 スペース)
                    //            ※取得値valueの値(1byte分)が10進数100以上(3桁以上)の場合は変換不可とする。
                    //      ・ECU Sw Version Number<HexDump (2Byte)>
                    //        取得したvalueの内容は評価せずそのまま設定
                    //        例) 以下の取得値valueの場合のPR応答(Data[51]～[52])の設定内容(Hex表記)
                    //            取得値value:          xx 09 0A 10 xx xx xx xx
                    //            PR応答(Data[51]～[52])：09 0A
                    func_22f1a0();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22FF01:
                    //[実行中コマンド種別=$22FF01]
                    //・ファイルオープン(InputStream new)
                    //    ・[ファイルオープン失敗]
                    //        ・NR(0x22)設定で終了
                    //
                    //・ファイルリード(read)
                    //    ・[ファイルリード失敗]
                    //        ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    ファイルリードで取得した文字列をPR応答に変換し応答を設定する。
                    //    ・変換不可の場合:NR(0x22)応答設定
                    //    ・その他:PR応答設定
                    //        Data[0]～Data[254]:取得した文字列をASCIIに変換した値を先頭から最大255Byte設定
                    //                                    ※255Byte未満の場合は0x20(ASCIIのスペース)埋め
                    //                                    ※256Byte以降のデータは破棄
                    func_22FF01();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22FF02:
                    //[実行中コマンド種別=$22FF02]
                    //・SecurityKeyインストール状態取得←→KeyInstallDiagService
                    //  KeyInstallDiagServiceManager.getInstance().getInstalledKeysStatus()
                    //    ・[getInstalledKeysStatus失敗]
                    //        ・NR(0x22)応答
                    //    ・[戻り値=0]
                    //        ・PR(Status:0x00(OK))設定
                    //    ・[戻り値=0以外]
                    //        ・PR(Status:0x01(NG))設定
                    func_22FF02();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_22F111:
                    //[実行中コマンド種別=$22F111]
                    func_22F111();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_31010303:
                    //[実行中コマンド種別=$31010303]
                    //・[実施中HMI機能 != DisableUserInputs]
                    //    ・PR応答設定で終了
                    //
                    //・[実施中HMI機能 = DisableUserInputs]
                    //  ・Popup消去→PopupService
                    //      ・Popup消去
                    //        boolean cancel(int receiptNumber, boolean needReply)
                    //          ※receiptNumberはPopup表示時に保持している表示中Popup情報->ReceiptNumberを指定
                    //          ※needReply=false
                    //      ・表示中Popup情報->ReceiptNumber→初期値設定
                    //
                    //  ・実施中HMI機能情報設定：NONE
                    //  ・PR応答設定で終了
                    func_31010303();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_222951:
                    //[実行中コマンド種別=$222951]
                    //・VehicleConfig取得(PROXI_APPS_PRESENCE/PNET_PROXI_APPS_PRESENT)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_APPS_PRESENCE" or key="PNET_PROXI_APPS_PRESENT", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x31)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    PR応答固定設定(付加データ(100byte) All 0x00埋め)
                    func_222951();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_31020307:
                    //[実行中コマンド種別=$31020307]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    func_31020307();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_31020309:
                    //[実行中コマンド種別=$31020309]
                    //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //    ・[value = 0(Absent)]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    func_31020309();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22FFA0:
                    //[実行中コマンド種別=$22FFA0]
                    //・VehicleConfig取得(AutoUpdateFlag)←→VehicleConfigManager
                    //   VehicleConfigManager.getInstance().getByte(key="AUTO_UPDATE_FLAG", Byte& value)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //  取得したvalueを加工やチェックなくPR応答に設定
                    func_22ffa0();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22FF23:
                    //[実行中コマンド種別=$22FF23]
                    func_22FF23();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22F187:
                    //2020.06.22 PartsNumber対応により追加
                    //[実行中コマンド種別=$22F187]
                    func_22F187();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_22F188:
                    //2020.03.16 PartsNumber対応により追加
                    //[実行中コマンド種別=$22F188]
                    func_22F188();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_22F132:
                    //2020.06.22 PartsNumber対応により追加
                    //[実行中コマンド種別=$22F132]
                    func_22F132();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_22F122:
                    //2020.06.22 PartsNumber対応により追加
                    //[実行中コマンド種別=$22F122]
                    func_22F122();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_22280B:
                    //2020.06.09 SalesCode対応のため追加
                    //[実行中コマンド種別=$22280B]
                    func_22280B();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_22500B:
                    //[実行中コマンド種別=$22500B]
                    func_22500b();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_2EFFA0:
                    //[実行中コマンド種別=$2EFFA0]
                    //・付加データ範囲チェック
                    //  ・[付加データが0x00(DIAG_AUTO_UPDATE_FLAG_OFF)か0x01(DIAG_AUTO_UPDATE_FLAG_ON)以外の場合]
                    //       ・NR(0x31)応答で終了
                    //
                    //・VehicleConfig設定(AutoUpdateFlag)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().setByte(Key="AUTO_UPDATE_FLAG",
                    //  value=Diagコマンドにて通知された付加データ(加工なし))
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //  PR固定設定
                    func_2effa0(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_31010301:
                    //[実行中コマンド種別=$31010301]
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    func_31010301();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_2F500C00:
                    //[実行中コマンド種別=$2F500C00]
                    //・応答Diagコマンド設定
                    //    PR応答固定設定
                    func_2f500c00();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_2F500B03:
                    //2020.06.24 In Motion Menu Control対応のため追加
                    //[実行中コマンド種別=$2F500B03]
                    func_2f500b03(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_111F:
                    //[実行中コマンド種別=$111F]
                    //・VehicleConfig設定(EOL_NON_RESET_FLAG)←→VehicleConfigManager
                    //  VehicleConfigManager.getInstance().setByte(Key="EOL_NON_RESET_FLAG",
                    //                                   value=0x01(Executed EOL Reset)固定)
                    //    ・[戻り値=ERR_FAILED]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //  PR応答設定
                    func_111f();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_222975:
                    //[実行中コマンド種別=$222975]
                    //・データ取得
                    //    ・ファイルオープン(InputStream new)
                    //        ファイルパス：/sys/devices/soc0
                    //        ファイル名：serial_number
                    //    ・[ファイルオープン失敗時]
                    //        ・NR(0x22)設定で終了
                    //
                    //    ・ファイルリード(read)
                    //    ・[ファイルリード失敗時]
                    //        ・NR(0x22)設定で終了
                    //
                    //    ・[取得データサイズ=0]
                    //        ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    取得したデータを先頭からASCIIに変換しPR応答に設定する。
                    //    ・変換不可の場合:NR(0x22)応答設定
                    //    ・その他:PR応答設定
                    //        Data[0]～Data[254]:ASCII変換したデータを先頭から最大255Byte設定
                    //                           ※255Byte未満の場合は0x20(ASCIIのスペース)埋め
                    //                           ※256Byte以降のデータは破棄
                    func_222975();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_2F500B00:
                    //2020.06.24 In Motion Menu Control対応のため追加
                    //[実行中コマンド種別=$2F500B00]
                    func_2f500b00();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_222965:
                    //[実行中コマンド種別=$222965]
                    //・CSR取得←→ECUCertDiagServiceManager
                    //    value = ECUCertDiagServiceManager.getInstance().exportCSR(CSRType.DER_BASE64)
                    //
                    //    ・[RemoteException発生]
                    //       ・NR(0x22)設定で終了
                    //
                    //    ・[取得値のサイズ = 0]
                    //       ・NR(0x22)設定で終了
                    //
                    //・応答Diagコマンド設定
                    //    取得したvalueを加工やチェックなく先頭から最大2048byteをPR応答に設定。
                    //    ※2048byteを超えるデータは捨ててよい。
                    func_222965();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22280C:
                    //[実行中コマンド種別=$22280C]
                    func_22280c();
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
                case CMD_2E280C:
                    //[実行中コマンド種別=$2E280C]
                    func_2e280c(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_222A02:
                    //[実行中コマンド種別=$222A02]
                    func_222A02();
                    ret = ComDefine.EComDiagResult.RESULT_OK;  //コマンド終了処理実施
                    break;
                case CMD_222A03:
                    //[実行中コマンド種別=$222A03]
                    func_222A03();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22FF21:
                    //[実行中コマンド種別=$22FF21]
                    func_22FF21();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22F1B9:
                    //[実行中コマンド種別=$22F1B9]
                    func_22F1B9();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_3101030A:
                    //[実行中コマンド種別=$3101030A]
                    ret = func_3101030A();
                    break;
                case CMD_2E2969:
                    //[実行中コマンド種別=$2E2969]
                    func_2E2969(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22F1B6:
                    //[実行中コマンド種別=$22F1B6]
                    func_22F1B6();
                    ret = ComDefine.EComDiagResult.RESULT_OK; //コマンド終了処理実施
                    break;
                case CMD_22FFA1:
                    //[実行中コマンド種別=$22FFA1]
                    ret = func_22FFA1();
                    break;
                case CMD_227000:
                    //"[実行中コマンド種別=$227000]
                    //・VehicleConfig取得(Startup Animation Selection)←→VehicleConfigManager
                    //  getByte(key=""STARTUP_ANIMATION_SELECTION"", VCByte value)
                    //・応答Diagコマンド設定
                    //　取得したvalueを加工やチェックなくPR応答に設定
                    //"
                    func_227000();
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                case CMD_2E7000:
                    //"[実行中コマンド種別=$2E7000]
                    //・VehicleConfig設定(Startup Animation Selection)←→VehicleConfigManager
                    //　setByte(Key=""STARTUP_ANIMATION_SELECTION"", value=Diagコマンドにて通知された付加データ(加工なし))
                    //・応答Diagコマンド設定
                    //　PR固定設定
                    //"
                    func_2E7000(cmdInfo);
                    ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施
                    break;
                default:
                    //NOP

                    break;
            }

            //"・コマンド終了処理実施
            func_DiagCmdFinish(ret);
        }
    }

    //(外)AudioSource取得応答
    class MtxOnResponse extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDefine.EComDiagResult ret;                                 //処理結果

            //初期化
            ret = ComDefine.EComDiagResult.RESULT_OK;        //コマンド終了処理実施

            switch (mRunningDiagCmdType) {
                case CMD_22500A:
                    //共通情報(Response)取得
                    int audioSourceId = mComDataInfo.getResponse().mValue;
                    ComUtil.outputDebug("audioSourceId = " + audioSourceId);

                    //・タイマー停止
                    initTimer();

                    //[実行中コマンド種別=$22500A]
                    //・応答Diagコマンド設定
                    //    付加データAudioSourceIdにより以下の処理を行う
                    byte audioSourceType;
                    switch (audioSourceId) {
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
                            //「0x01 AM」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_AM;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
                            //「0x02 FM」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_FM;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
                            //「0x07 SDARS」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_SDARS;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO:
                            //「0x08 Aux Input」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_AUX;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3:
                            //「0x09 USB 1 (USB Media HUB Connection 1)」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_USB1;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD:
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2:
                            //「0x0B IPOD」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_IPOD;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
                            //「0x0C DAB」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_DAB;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA:
                            //「0x0D Bluetooth Audio A2DP」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_BTAUDIO;
                            break;
                        case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2:
                            //「0x0E USB 2 (USB Media HUB Connection 2)」をPR応答に設定
                            audioSourceType = AUDIOSOURCE_TYPE_USB2;
                            break;
                        default:
                            //・[上記以外]
                            //・NR(0x22)応答
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            //・コマンド終了処理実施
                            func_DiagCmdFinish(ret);
                            return;
                    }
                    ComUtil.outputDebug("audioSourceType = " + audioSourceType);

                    //応答付加データ設定
                    List<Byte> resData = new ArrayList<>();   //PR応答付加データ
                    resData.clear();
                    resData.add(audioSourceType);

                    //PR応答データ設定
                    mComInfo.setSendCmdPr(resData);

                    //・コマンド終了処理実施
                    func_DiagCmdFinish(ret);
                    break;
                default:
                    break;
            }
        }
    }

    /*    //将来拡張用
    //(外)FM受信品質取得応答
    class MtxOnSignalQualityFm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }

    //(外)AM受信品質取得応答
    class MtxOnSignalQualityAm extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }

    //(外)DAB受信品質取得応答
    class MtxOnSignalQualityDab extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }

    //(外)CurrentStation情報取得応答
    class MtxOnCurrentStation extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }

    //(外)ラジオ受信時間取得応答
    class MtxOnRadioHistoricalData extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }

    //(外)Pellet通知
    class MtxOnNotifyPellet extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }

    //(外)IndicationCode通知
    class MtxOnNotifyIndicationCode extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
        }
    }
    */

    //(外)Diag要求結果通知
    class MtxOnDiagRequestResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            ComDefine.EComDiagResult ret; //処理結果
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
            //初期化
            ret = ComDefine.EComDiagResult.RESULT_CONTINUE;
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            int typeRequest = mComDataInfo.getDiagRequestResult().mTypeRequest;
            switch (typeRequest) {
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_SEEK:
                    //"[typeRequest = シーク開始応答]
                    //NOP"
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_STOPSEEK:
                    //"[typeRequest = シーク停止応答]
                    //NOP"
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CANCELSEEK:
                    //"[typeRequest = シークキャンセル応答]
                    //NOP"
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY:
                    //"[typeRequest = 周波数設定応答]
                    //NOP"
                    break;
                case RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND:
                    //"[typeRequest = バンド変更応答]
                    //・タイマー停止
                    initTimer();

                    //・[実行中コマンド種別=$2F500A03]
                    //  ・応答Diagコマンド設定
                    //    付加データresultにより処理実施
                    if (RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_SUCCESS
                            == mComDataInfo.getDiagRequestResult().mResult) {
                        //・[mResult = DIAG_REQUEST_RESULT_SUCCESS]
                        //・PR応答送信
                        //応答付加データ設定
                        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
                        resData.clear();
                        //要求付加データのMode Selectionを加工なくPR応答に設定
                        resData.add(cmdInfo.mData.get(0));
                        mComInfo.setSendCmdPr(resData);
                    } else {
                        //・[mResult != DIAG_REQUEST_RESULT_SUCCESS]
                        //・NR応答(0x22)設定
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        ComUtil.outputDebug("mResult not success");
                    }
                    //・コマンド終了処理実施
                    ret = ComDefine.EComDiagResult.RESULT_OK;

                    break;
                default:
                    //・[上記以外]
                    //・NR(0x22)応答
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ComUtil.outputDebug("typeRequest default case");
                    //・コマンド終了処理実施
                    ret = ComDefine.EComDiagResult.RESULT_OK;
                    break;
            }

            //・コマンド終了処理実施
            func_DiagCmdFinish(ret);
        }
    }

    //タイムアウト用マトリクス
    class MtxOnTimeout extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (param1) {
                case ComDefine.COM_DIAG_TIMER_SEQNO_1:    //応答タイムアウト
                    ComUtil.outputDebug("ERROR TIMEOUT Response SegNo:" + param1);

                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //送信開始
                    initTimer(); //タイマ停止

                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_2:    //リトライインターバル
                    switch (mRunningDiagCmdType) {
                        case CMD_22500A:
                            func_22500A();
                            break;
                        case CMD_2F500A03:
                            //Diag受信コマンド情報取得
                            ComDiagCmdInfo.DiagCmdInfo cmdInfo;
                            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
                            cmdInfo.clear();
                            mComInfo.getRecieveCmd(cmdInfo);

                            func_2F500A03(cmdInfo);
                            break;
                        default: //上記以外
                            break;
                    }
                    break;
                case ComDefine.COM_DIAG_TIMER_SEQNO_3:    //タッチスクリーンテスト表示タイマ
                    //    ・DiagHMI非表示(終了)
                    //        Activityインスタンス.finish
                    finishDiagHmi();
                    //    ・実施中HMI機能設定：NONE
                    mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_NONE);
                    break;

                case ComDefine.COM_DIAG_TIMER_SEQNO_4:    //Locationデータ取得タイマ
                    ComUtil.outputDebug("ERROR TIMEOUT Response SegNo:" + param1);
                    //[実行中コマンド種別=$222812]
                    //    ・[GnssStatusコールバック登録中]
                    //        ・GnssStatusコールバック解除
                    UserInterface.getInstance().finishGnssStatusCallback();
                    //    ・[NmeaMessageコールバック登録中]
                    //        ・NmeaMessageコールバック解除
                    UserInterface.getInstance().finishNmeaMessageCallback();
                    //    ・NR(0x22)設定
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //送信開始
                    initLocationTimer(); //Locationデータ取得タイマ停止
                    break;
                default: //上記以外
                    //処理なし
                    break;
            }
        }
    }

    //DiagHMI表示(起動)完了
    class MtxOnHmiCreate extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            List<Byte> resData = new ArrayList<>();   //PR応答付加データ
            ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
            //初期化
            resData.clear();
            cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
            //Diag受信コマンド情報取得
            mComInfo.getRecieveCmd(cmdInfo);

            switch (mRunningDiagCmdType) {
                case CMD_2F500D03:
                    //[実行中コマンド種別=$2F500D03]
                    //・要求付加データのScreen Test Patternを加工なくPR応答に設定
                    resData.add(cmdInfo.mData.get(0));
                    mComInfo.setSendCmdPr(resData);
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //送信開始
                    break;
                case CMD_31010321:
                    //[実行中コマンド種別=$31010321]
                    //・PR応答設定で終了
                    mComInfo.setSendCmdPr(resData);
                    func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //送信開始
                    break;
                default:
                    break;
            }
        }
    }

    //DiagHMIボタン(Left)押下
    class MtxOnClickChangeButton1 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            @SuppressWarnings("UnusedAssignment")   //初期化の明示化
            int funcInfo = ComDefine.COM_DIAG_HMI_NONE;

            funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
            ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

            switch (funcInfo) {
                case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST:    //TouchScreenTest
                    //・[実施中HMI機能情報 = TouchScreenTest]
                    //    ・TouchScreenTest監視タイマー停止
                    initTouchScreenTestTimer();

                    //    ・TouchScreenTest監視タイマー開始(30秒)
                    mTouchTestTimer = new Timer();
                    TimerOutTask timeOutTask
                            = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //タッチスクリーンテスト表示タイマタイムアウトタスク
                    mTouchTestTimer.schedule(timeOutTask, ComDefine.COM_DIAG_TIME_30S);

                    //    ・TouchScreenTest結果情報更新
                    //noinspection StatementWithEmptyBody
                    if (param1 == (int)ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK) {
                        //        ・[ボタン表示=数値遷移時]
                        //            ・処理なしで終了
                        //mComResidentDataInfo.setDiagTouchScreenTestLeftPointResult(
                        //        ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK);
                    } else {
                        //        ・[ボタン表示=チェックマーク遷移時]
                        //            ・「OK」設定
                        mComResidentDataInfo.setDiagTouchScreenTestLeftPointResult(
                                ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK);
                        //ボタン状態チェック
                        if ((mComResidentDataInfo.getDiagTouchScreenTestLeftPointResult().equals(
                                ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK))
                                && (mComResidentDataInfo.getDiagTouchScreenTestRightPointResult().equals(
                                        ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK))) {
                            //            ・[LeftとRightのボタン表示がともにチェックマークの場合]
                            //              ・HMI機能停止処理実施
                            stopHmi();
                        }
                    }
                    break;
                case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS:  //DisableUserInputs
                case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN:  //ScreenTestPattern
                case ComDefine.COM_DIAG_HMI_NONE:                //NONE(実施機能なし)
                default:                                            //上記以外
                    //・[実施中HMI機能情報 = DisableUserInputs]
                    //・[実施中HMI機能情報 = ScreenTestPattern]
                    //・[実施中HMI機能情報 = NONE(実施機能なし)]
                    //    ・処理なしで終了
                    break;
            }
        }
    }

    //DiagHMIボタン(Right)押下
    class MtxOnClickChangeButton2 extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            @SuppressWarnings("UnusedAssignment")   //初期化の明示化
            int funcInfo = ComDefine.COM_DIAG_HMI_NONE;

            funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
            ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

            switch (funcInfo) {
                case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST:    //TouchScreenTest
                    //・[実施中HMI機能情報 = TouchScreenTest]
                    //    ・TouchScreenTest監視タイマー停止
                    initTouchScreenTestTimer();

                    //    ・TouchScreenTest監視タイマー開始(30秒)
                    mTouchTestTimer = new Timer();
                    TimerOutTask timeOutTask
                            = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //タッチスクリーンテスト表示タイマタイムアウトタスク
                    mTouchTestTimer.schedule(timeOutTask, ComDefine.COM_DIAG_TIME_30S);

                    //    ・TouchScreenTest結果情報更新
                    //noinspection StatementWithEmptyBody
                    if (param1 == (int)ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK) {
                        //        ・[ボタン表示=数値遷移時]
                        //            ・処理なしで終了
                        //mComResidentDataInfo.setDiagTouchScreenTestRightPointResult(
                        //        ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK);
                    } else {
                        //        ・[ボタン表示=チェックマーク遷移時]
                        //            ・「OK」設定
                        mComResidentDataInfo.setDiagTouchScreenTestRightPointResult(
                                ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK);
                        //ボタン状態チェック
                        if ((mComResidentDataInfo.getDiagTouchScreenTestLeftPointResult().equals(
                                ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK))
                                && (mComResidentDataInfo.getDiagTouchScreenTestRightPointResult().equals(
                                ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_OK))) {
                            //            ・[LeftとRightのボタン表示がともにチェックマークの場合]
                            //              ・HMI機能停止処理実施
                            stopHmi();
                        }
                    }
                    break;
                case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS:  //DisableUserInputs
                case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN:  //ScreenTestPattern
                case ComDefine.COM_DIAG_HMI_NONE:                //NONE(実施機能なし)
                default:                                            //上記以外
                    //・[実施中HMI機能情報 = DisableUserInputs]
                    //・[実施中HMI機能情報 = ScreenTestPattern]
                    //・[実施中HMI機能情報 = NONE(実施機能なし)]
                    //    ・処理なしで終了
                    break;
            }

        }
    }

    //(外)SatelliteStatusChanged
    class MtxOnSatelliteStatusChanged extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mRunningDiagCmdType) {
                case CMD_222812:
                    //[実行中コマンド種別=$222812]
                    //    ・GnssStatusコールバック解除
                    UserInterface.getInstance().finishGnssStatusCallback();
                    //    ・GnssStatus受信有無：受信有
                    mIsGnssStatusRcv = true;

                    //noinspection PointlessBooleanExpression //比較内容の明示化
                    if ((mIsNmeaMessageRcv != false) && (mIsGnssStatusRcv != false)) {
                        //    ・[NmeaMessage受信有 かつ GnssStatus受信有]
                        //        ・応答タイマー停止
                        initLocationTimer();
                        //        ・222812応答Diagコマンド設定処理実施
                        func_222812_Res();
                    }
                    break;
                default:
                    //上記以外
                    //処理なし
                    break;
            }
        }
    }

    //(外)NmeaMessage
    class MtxOnNmeaMessage extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mRunningDiagCmdType) {
                case CMD_222812:
                    //[実行中コマンド種別=$222812]
                    String msg;
                    //初期化
                    //noinspection UnusedAssignment //初期値の明示化
                    msg = "";
                    //取得
                    msg = mComResidentDataInfo.getNmeaMessage();
                    if (msg != null) {
                        //NmeaMessage受信済み
                        //取得した文字列にDIAG_NMEA_GNGSA_KEYが含まれているか確認し、DIAG_NMEA_GNGSA_KEYの場所を特定する
                        int pos = msg.indexOf(DIAG_NMEA_GNGSA_KEY);
                        if (pos >= 0) {
                            //DIAG_NMEA_GNGSA_KEYが含まれている
                            //    ・[「String message」内に"$GNGSA"が含まれる場合]
                            //        ・NmeaMessageコールバック解除
                            UserInterface.getInstance().finishNmeaMessageCallback();
                            //        ・NmeaMessage受信有無：受信有
                            mIsNmeaMessageRcv = true;

                            //noinspection PointlessBooleanExpression //比較内容の明示化
                            if ((mIsNmeaMessageRcv != false) && (mIsGnssStatusRcv != false)) {
                                //    ・[NmeaMessage受信有 かつ GnssStatus受信有]
                                //        ・応答タイマー停止
                                initLocationTimer();
                                //        ・222812応答Diagコマンド設定処理実施
                                func_222812_Res();
                            }
                        } else {
                            //DIAG_NMEA_GNGSA_KEYが含まれていない
                            //処理なし
                            ComUtil.outputDebug("$GNGSA not included");
                        }
                    } else {
                        //NmeaMessage未受信(受信データなし(もしくは空))
                        //処理なし
                        ComUtil.outputDebug("Error No String message");

                    }
                    break;
                default:
                    //上記以外
                    //処理なし
                    break;
            }
        }
    }

    //(外)VSMのnotifyStatus
    class MtxVsmNotifyStatus extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mRunningDiagCmdType) {
                case CMD_3101030A:
                    //[実行中コマンド種別=$3101030A]
                    func_3101030A_Res();
                    break;
                default:
                    //上記以外
                    //処理なし
                    break;
            }
        }
    }

    //(外)FOTAのonResultコールバック
    class MtxFotaOnResult extends MatrixCell {
        public void func(int param1, List<Byte> param2) {
            switch (mRunningDiagCmdType) {
                case CMD_22FFA1:
                    //[実行中コマンド種別=$3101030A]
                    //・タイマー停止
                    initTimer();
                    //・応答処理
                    func_22FFA1_Res();
                    break;
                default:
                    //上記以外
                    //処理なし
                    break;
            }
        }
    }

    private final MtxFuncStartReq mMtxFuncStartReq;
    private final MtxFuncEndReq mMtxFuncEndReq;
    private final MtxFuncEndReqStop mMtxFuncEndReqStop;
    private final MtxFuncRestartReq mMtxFuncRestartReq;
    private final MtxOnReceiveCmdD204Req mMtxOnReceiveCmdD204Req;
    private final MtxDiagCmdOpeInst mMtxDiagCmdOpeInst;
    private final MtxOnResponse mMtxOnResponse;
    //private final MtxOnSignalQualityFm mMtxOnSignalQualityFm;            //将来拡張用
    //private final MtxOnSignalQualityAm mMtxOnSignalQualityAm;            //将来拡張用
    //private final MtxOnSignalQualityDab mMtxOnSignalQualityDab;            //将来拡張用
    //private final MtxOnCurrentStation mMtxOnCurrentStation;            //将来拡張用
    //private final MtxOnRadioHistoricalData mMtxOnRadioHistoricalData;    //将来拡張用
    private final MtxOnDiagRequestResult mMtxOnDiagRequestResult;
    private final MtxOnTimeout mMtxOnTimeout;
    private final MtxOnHmiCreate mMtxOnHmiCreate;                             //将来拡張用
    private final MtxOnClickChangeButton1 mMtxOnClickChangeButton1;           //将来拡張用
    private final MtxOnClickChangeButton2 mMtxOnClickChangeButton2;           //将来拡張用
    private final MtxOnSatelliteStatusChanged mMtxOnSatelliteStatusChanged;
    private final MtxOnNmeaMessage mMtxOnNmeaMessage;
    //private final MtxOnNotifyPellet mMtxOnNotifyPellet; //将来拡張用
    //private final MtxOnNotifyIndicationCode mMtxOnNotifyIndicationCode; //将来拡張用
    private final MtxVsmNotifyStatus mMtxVsmNotifyStatus;
    private final MtxFotaOnResult mMtxFotaOnResult;
    private final MtxIll mMtxIll;
    private final MtxNop mMtxNop;

    @SuppressWarnings("unused")
    private MatrixCell[][] mJumpTable;

    @SuppressWarnings("WeakerAccess")
    DiagCmdBase() {
        mMtxFuncStartReq = new MtxFuncStartReq();
        mMtxFuncEndReq = new MtxFuncEndReq();
        mMtxFuncEndReqStop = new MtxFuncEndReqStop();
        mMtxFuncRestartReq = new MtxFuncRestartReq();
        mMtxDiagCmdOpeInst = new MtxDiagCmdOpeInst();
        mMtxOnReceiveCmdD204Req = new MtxOnReceiveCmdD204Req();
        mMtxOnResponse = new MtxOnResponse();
        //mMtxOnSignalQualityFm = new MtxOnSignalQualityFm();                //将来拡張用
        //mMtxOnSignalQualityAm = new MtxOnSignalQualityAm();                //将来拡張用
        //mMtxOnSignalQualityDab = new MtxOnSignalQualityDab();                //将来拡張用
        //mMtxOnCurrentStation = new MtxOnCurrentStation();                    //将来拡張用
        //mMtxOnRadioHistoricalData = new MtxOnRadioHistoricalData();        //将来拡張用
        mMtxOnDiagRequestResult = new MtxOnDiagRequestResult();
        mMtxOnTimeout = new MtxOnTimeout();
        mMtxOnHmiCreate = new MtxOnHmiCreate();                           //将来拡張用
        mMtxOnClickChangeButton1 = new MtxOnClickChangeButton1();         //将来拡張用
        mMtxOnClickChangeButton2 = new MtxOnClickChangeButton2();         //将来拡張用
        mMtxOnSatelliteStatusChanged = new MtxOnSatelliteStatusChanged();
        mMtxOnNmeaMessage = new MtxOnNmeaMessage();
        //mMtxOnNotifyPellet = new MtxOnNotifyPellet(); //将来拡張用
        //mMtxOnNotifyIndicationCode = new MtxOnNotifyIndicationCode(); //将来拡張用
        mMtxVsmNotifyStatus = new MtxVsmNotifyStatus();
        mMtxFotaOnResult = new MtxFotaOnResult();
        mMtxIll = new MtxIll();
        mMtxNop = new MtxNop();

        // ジャンプテーブル
        MatrixCell[][] jumpTable = {
                //{アイドル, 運用中, System停止中
                //機能開始要求
                {mMtxFuncStartReq, mMtxIll, mMtxIll},
                //機能停止要求
                {mMtxFuncEndReq, mMtxFuncEndReq, mMtxFuncEndReqStop},
                //機能再開要求
                {mMtxIll, mMtxIll, mMtxFuncRestartReq},
                //Diagセッション要求
                {mMtxIll, mMtxOnReceiveCmdD204Req, mMtxNop},
                //Diagコマンド動作指示
                {mMtxIll, mMtxDiagCmdOpeInst, mMtxNop},
                //(外)AudioSource取得応答
                {mMtxIll, mMtxOnResponse, mMtxNop},
                //(外)FM受信品質取得応答
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)AM受信品質取得応答
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)CurrentStation情報取得応答
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)ラジオ受信時間取得応答
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)Diag要求結果通知
                {mMtxIll, mMtxOnDiagRequestResult, mMtxNop},
                //タイムアウト用マトリクス
                {mMtxIll, mMtxOnTimeout, mMtxNop},
                //DiagHMI表示(起動)完了
                {mMtxIll, mMtxOnHmiCreate, mMtxNop},
                //DiagHMIボタン(Left)押下
                {mMtxIll, mMtxOnClickChangeButton1, mMtxNop},
                //DiagHMIボタン(Right)押下
                {mMtxIll, mMtxOnClickChangeButton2, mMtxNop},
                //(外)SatelliteStatusChanged
                {mMtxIll, mMtxOnSatelliteStatusChanged, mMtxNop},
                //(外)NmeaMessage
                {mMtxIll, mMtxOnNmeaMessage, mMtxNop},
                //(外)DAB受信品質取得応答
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)Pellet通知
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)IndicationCode通知
                {mMtxIll, mMtxNop, mMtxNop},
                //(外)VSMのnotifyStatus
                {mMtxIll, mMtxVsmNotifyStatus, mMtxNop},
                //(外)FOTAのonResultコールバック
                {mMtxIll, mMtxFotaOnResult, mMtxNop},
        };

        SetJumpTable(jumpTable);
        SetUseEventQue(false);       //イベントキュー未使用

        mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE; //実行中コマンド種別
        initTimer(); //タイマ初期化
    }

    // この機能動作マトリックスにイベントを投げるための関数
    @SuppressWarnings("UnusedReturnValue")
    public boolean matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix matrixEventId, int param1, List<Byte> param2) {
        int eventIdNow = matrixEventId.ordinal();
        return super.MatrixFunc(eventIdNow, param1, param2);
    }

    // 機能動作マトリックスの状態変数を遷移させるための関数
    public void setState(ComMtxDefine.MtxStateCmdBaseMatrix matrixStateId) {
        int newState = matrixStateId.ordinal();
        super.SetState(newState);
    }

    // ログ出力のための関数
    @SuppressWarnings({"SameReturnValue", "unused"})
    protected boolean outputLog(String logString) {
        // Logdog class libを使ってログ出力するコードを実装する
        return true;
    }

    // -------------------------------------------------------------------------
    /*!
        コマンド開始処理
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void func_DiagCmdStart() {
        ComDiagCmdInfo.DiagCmdInfo cmdInfo;                                //Diag受信コマンド情報

        //初期化
        cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
        cmdInfo.clear();

        //・共通情報(応答Diagコマンド)クリア
        mComInfo.initSendCmd();

        //・内部情報クリア
        mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE;

        //・実行中コマンド種別設定(←共通情報(コマンド種別))
        //Diag受信コマンド情報取得
        mComInfo.getRecieveCmd(cmdInfo);
        //Diag受信コマンド情報に設定されているコマンド種別を確保
        mRunningDiagCmdType = cmdInfo.mCmdType;
    }

    // -------------------------------------------------------------------------
    /*!
        コマンド終了処理
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings({"UnusedAssignment", "StatementWithEmptyBody"})        //初期化の明示化
    private void func_DiagCmdFinish(ComDefine.EComDiagResult result) {
        int param1;             //マトリクス第一引数
        List<Byte> param2;      //マトリクス第二引数

        //初期化
        param1 = 0;
        param2 = new ArrayList<>();
        param2.clear();

        if (mRunningDiagCmdType != ComDiagCmdInfo.EDiagCmdType.CMD_NONE) {
            //「実行中コマンド種別=あり]
            if (result == ComDefine.EComDiagResult.RESULT_OK) {
                // ・「応答Diagコマンド設定=あり]
                //結果設定(OK)
                param1 = ComDiagCmdInfo.DIAG_CMD_OPE_RESULT_OK;

                //・内部情報クリア
                mCmdSender.initialize();
                mRunningDiagCmdType = ComDiagCmdInfo.EDiagCmdType.CMD_NONE;
                //・Diagコマンド動作通知(結果)→Core機能
                DiagCore.getInstance().matrixFunc(ComMtxDefine.MtxEventCoreMatrix.MTX_EVENT_DIAGCMD_OPE_RESULT,
                                                  param1, param2);
            } else {
                //・「応答Diagコマンド設定=なし]
                //        NOP
            }
        } else {
            //「実行中コマンド種別=なし]
            //    NOP
        }
    }

    // -------------------------------------------------------------------------
    /*!
        タイマ初期化
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void initTimer() {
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

    // -------------------------------------------------------------------------
    /*!
        TouchScreenTest監視タイマー初期化
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void initTouchScreenTestTimer() {
        //TouchScreenTest監視タイマー停止
        if (mTouchTestTimer != null) {
            mTouchTestTimer.cancel();
            mTouchTestTimer = null;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Locationタイマー初期化
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void initLocationTimer() {
        //Locationタイマー停止
        if (mLocationTimer != null) {
            mLocationTimer.cancel();
            mLocationTimer = null;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - GPS Signal Data($22 2812)
        @param          -
        @return         コマンド終了処理実施有無  RESULT_OK：実施 RESULT_CONTINUE:実施しない
        @note           -
        @history        Date            Name            Note
                        2018/xx/xx      H.Kawabata
    */
    private ComDefine.EComDiagResult func_222812() {
        //[実行中コマンド種別=$222812]
        //    ・VehicleConfig取得(PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE)←→VehicleConfigManager
        //      VehicleConfigManager.getInstance().getByte(key="PROXI_GPS_PRESENCE" or key="PNET_PROXI_GPS_PRESENCE", Byte& value)
        //        ・[戻り値=ERR_FAILED]
        //           ・NR(0x22)設定で終了
        //        ・[value = 0(Absent)]
        //           ・NR(0x22)設定で終了
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_CONTINUE;   //戻り値
        boolean result;
        result = checkGpsPresence();
        if (!result) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
        }
        //    ・GnssStatusコールバック登録
        //        LocationManager.registerGnssStatusCallback(mGnssStatusCallback)
        UserInterface.getInstance().startGnssStatusCallback();
        //    ・NmeaMessageコールバック登録
        //        LocationManager.addNmeaListener(mOnNmeaMessageListener)
        UserInterface.getInstance().startNmeaMessageCallback();
        //    ・GnssStatus受信有無：受信無
        mIsGnssStatusRcv = false;
        //NmeaMessage受信有無
        mIsNmeaMessageRcv = false;
        //    ・NmeaMessage受信有無：受信無
        //    ・応答タイマー開始(5秒)
        initLocationTimer();
        mLocationTimer = new Timer();
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_4); //Locationデータ取得タイマタイムアウトタスク
        mLocationTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_5S);

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        Read - GPS Signal Data($22 2812)応答データ設定
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings({"ConstantConditions", "UnusedAssignment", "StatementWithEmptyBody"})
    private void func_222812_Res() {
        DiagCmd222812Info setResInfo = null; //応答用データ
        double tempDoubleVal = 0;       //double型データテンポラリ領域
        long tempLongVal = 0;       //long型データテンポラリ領域
        float tempFloatVal = 0;     //float型データテンポラリ領域
        int tempIntVal = 0;         //int型データテンポラリ領域
        byte[] tempByteArray;       //byte[]型データテンポラリ領域

        //応答用データ生成＆初期化
        setResInfo = new DiagCmd222812Info();
        setResInfo.clear();

        Date        date = null;    //日付データ
        date = new Date();

        //Location情報取得
        Location loc;            //Location情報
        loc = mComResidentDataInfo.getLocationInfo();

        //GnssStatus情報取得
        GnssStatus sts; //GnssStatus情報
        sts = mComResidentDataInfo.getGnssStatus();

        //noinspection StatementWithEmptyBody
        List<Byte> resInfo = new ArrayList<>();    //PR応答用付加データ
        Calendar cal = new GregorianCalendar();

        //初期化
        resInfo.clear();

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

            //[Data 17～18] GPS Velocity (0 to 65534 cm/Sec/bit Velocity (2Byte))
            tempFloatVal = loc.getSpeed();
            tempByteArray = ComUtil.byteFromFloat(tempFloatVal);
            setResInfo.mGpsVelocity[0] = tempByteArray[2];
            setResInfo.mGpsVelocity[1] = tempByteArray[3];

            //[Data 19～20] GPS Heading (Heading (2byte))
            tempFloatVal = loc.getBearing();
            tempByteArray = ComUtil.byteFromFloat(tempFloatVal);
            setResInfo.mGpsHeading[0] = tempByteArray[2];
            setResInfo.mGpsHeading[1] = tempByteArray[3];

            //[Data 21～22] GPS Ellipsoid Height (Height -1000 to 18000 m (2Byte))
            tempDoubleVal = loc.getAltitude();
            tempByteArray = ComUtil.byteFromDouble(tempDoubleVal);
            setResInfo.mGpsEllipsoidHeight[0] = tempByteArray[6];
            setResInfo.mGpsEllipsoidHeight[1] = tempByteArray[7];

            //[Data 23～24] GPS Altitude (Height -1000 to 18000 m (2Byte))
            tempDoubleVal = loc.getAltitude();
            tempByteArray = ComUtil.byteFromDouble(tempDoubleVal);
            setResInfo.mGpsAltitude[0] = tempByteArray[6];
            setResInfo.mGpsAltitude[1] = tempByteArray[7];
        }

        //[Data 16    ] GPS Fix (GPS Fixed (1Byte))
        String msg;
        //初期化
        msg = "";
        //取得
        msg = mComResidentDataInfo.getNmeaMessage();
        if (msg != null) {
            //NmeaMessage受信済み
            //取得した文字列にDIAG_NMEA_GNGSA_KEYが含まれているか確認し、DIAG_NMEA_GNGSA_KEYの場所を特定する
            int pos = msg.indexOf(DIAG_NMEA_GNGSA_KEY);
            if (pos >= 0) {
                //DIAG_NMEA_GNGSA_KEYが含まれている
                //DIAG_NMEA_GNGSA_KEYの次の「,」の次の位置を検索する
                pos = msg.indexOf(DIAG_NMEA_PERIOD_KEY, (pos + DIAG_NMEA_GNGSA_KEY.length()))
                        + DIAG_NMEA_PERIOD_KEY.length();
                //DIAG_NMEA_GNGSA_KEYの次の「,」のさらに次の「,」の位置を取得する
                int posNext = msg.indexOf(DIAG_NMEA_PERIOD_KEY, pos);
                //DIAG_NMEA_GNGSA_KEYの次の「,」から、その次の「,」の位置までの文字列を取得する
                String subStr;
                subStr = "";
                subStr = msg.substring(pos, posNext);
                //取得した文字列が数値化を確認
                //noinspection PointlessBooleanExpression
                if (ComUtil.isNumberForHex(subStr) != false) {
                    //取得した文字列を数値に変換し、応答データへ設定する
                    tempIntVal = Integer.parseInt(subStr,16);
                    setResInfo.mGpsFix = (byte) tempIntVal;
                } else {
                    //数値ではない
                }
            } else {
                //DIAG_NMEA_GNGSA_KEYが含まれていない
            }
        } else {
            //NmeaMessage未受信
        }

        //[Data 25    ] GPS Signal Data 1 Bit Field (HexDump (1Byte))
        //              [bit0～3] GPS Visible Satellites (GPS (4Bit))
        //              [bit4～7] GPS Satellites Currently Tracked (GPS (4Bit))
        if (sts != null) {
            int cnt = sts.getSatelliteCount();
            int trueCnt = 0;
            for (int i = 0; i < cnt; i++) {
                //0からgetSatelliteCount()の数分インクリメントしていく
                //noinspection PointlessBooleanExpression
                if (sts.usedInFix(i) != false) {
                    //getSatelliteCount()の数分のusedInFix()を実施し、Trueの数を応答する。
                    trueCnt++;
                }
            }
            setResInfo.mGpsSignalData = (byte) (cnt & 0x0F);
            setResInfo.mGpsSignalData |= (byte) ((trueCnt & 0x0F) << 4);
        } else {
            //未受信
            //初期値埋めで応答
        }

        //・[GnssStatusコールバック登録中]
        //  ・GnssStatusコールバック解除
        UserInterface.getInstance().finishGnssStatusCallback();

        //・[NmeaMessageコールバック登録中]
        //    ・NmeaMessageコールバック解除
        UserInterface.getInstance().finishNmeaMessageCallback();

        //応答用データ設定
        setResInfo.changePrResponce(resInfo);
        mComInfo.setSendCmdPr(resInfo);
        //応答送信
        //mCmdSender.startSendCmd();
        //コマンド終了処理
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //送信開始

    }

    // -------------------------------------------------------------------------
    /*!
        Read - Available Languages(222921)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_222921() {
        int j = 0; //ループカウンタ
        int y = 0; //ループカウンタ
        Locale defaultLocale; //デフォルトLocale
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        List<SettingsListItem> availableLangList = new ArrayList<SettingsListItem>(); // SystemSettingsからの言語情報
        List<String> availableLangNum = new ArrayList<>();    // 有効な言語番号だけのリスト
        int num = 0; // 言語数
        byte[] resultByte; //byteデータ

        //初期化
        resData.clear();
        availableLangNum.clear();

        //デフォルトLocaleを取得
        defaultLocale = Locale.getDefault();
        ComUtil.outputDebug("Default Locale = " + defaultLocale.toString());

        //SystemSettingServiceから有効な言語情報を取得する。
        String lang = "";
        try{
            availableLangList = mComResidentDataInfo.getSystemSettingServiceInterface().getAvailableSettings(SysInterfaceConstant.Kind.LANGUAGE);
            //ComUtil.outputDebug(availableLangList.toString());
            // Languageコードだけ抜き出し
            num = availableLangList.size();
            for(j = 0; j < num; j++){
                availableLangNum.add(String.valueOf(availableLangList.get(j).getSettingId()));
                //lang += String.valueOf(availableLangList.get(j).getSettingId());
            }
            //ComUtil.outputDebug("num = " + num + ", Lang = [" + lang + "]" );

        } catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            ComUtil.outputDebug("getAvailableSettings() error");
        }

        //応答付加データ設定
        int                         i = 0;                          //ループカウンタ
        for (i = 0; i < mLocaleDef.length; i++) {
            //付加データ「Language TAG (ASCII (3 Byte))」設定
            resultByte = mLocaleDef[i][DIAG_CMD_LOCALE_LANG_TAG].getBytes();
            for (j = 0; j < resultByte.length; j++) {
                resData.add(resultByte[j]);
            }

            //付加データ「Language Availability (ASCII (1Byte))」設定
            //現状設定Languageチェック
            if (defaultLocale.toString().equals(mLocaleDef[i][DIAG_CMD_LOCALE_LOC_TAG])) {
                //デフォルトLocaleと一致
                //一致：'C'(ASCII)を設定し、次の要素へ移行
                resData.add(LANG_TYPE_CURRENTLY);
            } else {
                //デフォルトLocaleと不一致
                //利用可能Languageチェック
                for (y = 0; y < num; y++) {
                    //noinspection StatementWithEmptyBody       //将来拡張用
                    if (availableLangNum.get(y).equals(mLocaleDef[i][DIAG_CMD_LOCALE_SYSTEM_TAG])) {
                        //利用可能Language一致
                        //一致：'A'(ASCII)を設定し、次の要素へ移行
                        resData.add(LANG_TYPE_AVAILABLE);
                        break;
                    } else {
                        //利用可能Language不一致
                        //次の確認へ
                    }
                }
                //利用可能Language不一致確認
                if (y >= num) {
                    //不一致
                    //'H'(ASCII)を設定し、次の要素へ移行
                    resData.add(LANG_TYPE_HIDDEN);
                }
            }
        }
        //ReserveData設定
        //[Data 72～74]:0x00埋め
        resData.add(LOCALE_RESERVE_VAL); //[Data 72]
        resData.add(LOCALE_RESERVE_VAL); //[Data 73]
        resData.add(LOCALE_RESERVE_VAL); //[Data 74]
        //[Data 75]:0x00埋め
        resData.add(LOCALE_RESERVE_VAL); //[Data 75]

        //ReserveData設定
        //[Data 76～78]:0x00埋め
        resData.add(LOCALE_RESERVE_VAL); //[Data 76]
        resData.add(LOCALE_RESERVE_VAL); //[Data 77]
        resData.add(LOCALE_RESERVE_VAL); //[Data 78]
        //[Data 79]:0x00埋め)
        resData.add(LOCALE_RESERVE_VAL); //[Data 79]

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
        //送信開始
        //mCmdSender.startSendCmd();
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Current Language(222922)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        H.Kawabata
    */
    private void func_222922() {
        @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
        String                      result = "";                    //Language情報テーブル検索結果
        Locale                      defaultLocale;                  //デフォルトLocale
        List<Byte>                  resData = new ArrayList<>();   //PR応答付加データ
        byte[]                      resultByte;                    //byteデータ

        //初期化
        resData.clear();

        //デフォルトLocaleを取得
        defaultLocale = Locale.getDefault();
        ComUtil.outputDebug("Default Locale = " + defaultLocale.toString());

        //取得したデフォルトLocaleを使用して応答用文字列を検索
        @SuppressWarnings("UnusedAssignment") int i = 0; //ループカウンタ
        for (i = 0; i < mLocaleDef.length; i++) {
            //noinspection StatementWithEmptyBody       //将来拡張用
            if (defaultLocale.toString().equals(mLocaleDef[i][DIAG_CMD_LOCALE_LOC_TAG])) {
                //一致
                result = mLocaleDef[i][DIAG_CMD_LOCALE_LANG_TAG];
                break;
            } else {
                //不一致
                //次の確認へ
            }
        }

        if (i >= mLocaleDef.length) {
            //Language情報テーブルに一致する文字列なし
            //NR応答
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            //mCmdSender.startSendCmd();                                //送信開始
        } else {
            //Language情報テーブルに一致する文字列あり
            //PR応答
            //付加データ設定
            //文字列をbyteの配列へ
            resultByte = result.getBytes();
            //byteの配列をListへ設定
            //for(i = 0; i < mResult.length(); i++) {
            for (i = 0; i < resultByte.length; i++) {
                resData.add(resultByte[i]);
            }
            //PR応答データ設定
            mComInfo.setSendCmdPr(resData);
            //送信開始
            //mCmdSender.startSendCmd();
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Market Selection Configuration(22280D)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_22280D() {
        byte countryCode = 0;                     //CountryCode
        int  retCode     = 0;                     //設定結果
        VCByte vcByte = new VCByte();             //取得情報
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_COUNTRY_CODE";
        } else {
            // PNet以外の場合
            keyName = "PROXI_COUNTRY_CODE";
        }
        
        //VehicleConfig取得(CountryCode)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        countryCode = vcByte.value;
        ComUtil.outputDebug("countryCode = " + countryCode);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        resData.add(countryCode);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Write - Market Selection Configuration(2E280D)
        @param     cmdInfo    Diag Command Information
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_2E280D(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        byte countryCode = 0;                      //CountryCode
        int retCode         = 0;                   //設定結果
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_COUNTRY_CODE";
        } else {
            // PNet以外の場合
            keyName = "PROXI_COUNTRY_CODE";
        }
    
        //VehicleConfig設定値取得
        countryCode = cmdInfo.mData.get(0);

        //VehicleConfig設定(CountryCode)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().setByte(keyName, countryCode);
        ComUtil.outputDebug("countryCode = " + countryCode + " retCode = " + retCode);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();    //PR応答付加データ
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Splash Screen(22280E)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_22280E() {
        //[実行中コマンド種別=$22280E]
        //・SplashScreen BRAND取得処理実施
        //  Matrix(System) - 内部処理(SplashScreen BRAND取得処理)実施
        boolean result; //処理結果
        int[] brand = {0}; //BRAND情報
        result = ComScreenFunction.getInstance().getSplashScreenBrand(brand);
        if (!result) {
            //  ・[結果 == NG]
            //    ・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //  ・[結果 == OK]
            switch (brand[0]) {
                case ComDefine.COM_DIAG_BRAND_CONF_FIAT:
                case ComDefine.COM_DIAG_BRAND_CONF_RAM:
                case ComDefine.COM_DIAG_BRAND_CONF_JEEP:
                case ComDefine.COM_DIAG_BRAND_CONF_DODGE:
                case ComDefine.COM_DIAG_BRAND_CONF_CHRYSLER:
                case ComDefine.COM_DIAG_BRAND_CONF_FIAT_PRO:
                case ComDefine.COM_DIAG_BRAND_CONF_ABARTH:
                case ComDefine.COM_DIAG_BRAND_CONF_LANCIA:
                case ComDefine.COM_DIAG_BRAND_CONF_ALFA_ROMEO:
                case ComDefine.COM_DIAG_BRAND_CONF_MASERATI:
                case ComDefine.COM_DIAG_BRAND_CONF_FORD:
                    //    ・[取得BRAND == [0x80]Fiat]
                    //    ・[取得BRAND == [0x04]RAM]
                    //    ・[取得BRAND == [0x01]Jeep]
                    //    ・[取得BRAND == [0x02]Dodge]
                    //    ・[取得BRAND == [0x03]Chrysler]
                    //    ・[取得BRAND == [0x81]FiatProfessional]
                    //    ・[取得BRAND == [0x82]Abarth]
                    //    ・[取得BRAND == [0x83]Lancia]
                    //    ・[取得BRAND == [0x84]AlfaRomeo]
                    //    ・[取得BRAND == [0x85]Maserati]
                    //    ・[取得BRAND == [0x86]Ford]
                    //      ・PR(Splash Screen = 取得BRAND)設定で終了
                    //応答付加データ設定
                    List<Byte> resData = new ArrayList<>();   //PR応答付加データ
                    resData.clear();
                    resData.add((byte) brand[0]);

                    //PR応答データ設定
                    mComInfo.setSendCmdPr(resData);
                    break;
                default:
                    //    ・[その他]
                    //      ・NR(0x22)設定で終了
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    break;
            }
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Write - Splash Screen(2E280E)
        @param     cmdInfo    Diag Command Information
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings({"UnusedAssignment", "deprecation"})
    private void func_2E280E(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        int splashScreen = 0; //要求付加パラメータ(Splash Screen)

        //要求付加パラメータ(Splash Screen)取得
        splashScreen = cmdInfo.mData.get(0) & 0xFF;

        //・機能実施前チェック
        switch (splashScreen) {
            case ComDefine.COM_DIAG_BRAND_CONF_AUTOMATIC:
                //    ・[要求付加パラメータ(Splash Screen) == [0x00] Automatic]
                //      ・機能実施処理へ移行
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_JEEP:
            case ComDefine.COM_DIAG_BRAND_CONF_DODGE:
            case ComDefine.COM_DIAG_BRAND_CONF_CHRYSLER:
            case ComDefine.COM_DIAG_BRAND_CONF_RAM:
            case ComDefine.COM_DIAG_BRAND_CONF_FIAT:
            case ComDefine.COM_DIAG_BRAND_CONF_FIAT_PRO:
            case ComDefine.COM_DIAG_BRAND_CONF_ABARTH:
            case ComDefine.COM_DIAG_BRAND_CONF_LANCIA:
            case ComDefine.COM_DIAG_BRAND_CONF_ALFA_ROMEO:
            case ComDefine.COM_DIAG_BRAND_CONF_MASERATI:
            case ComDefine.COM_DIAG_BRAND_CONF_FORD:
                //    ・[要求付加パラメータ(Splash Screen) == [0x01] Jeep]
                //    ・[要求付加パラメータ(Splash Screen) == [0x02] Dodge]
                //    ・[要求付加パラメータ(Splash Screen) == [0x03] Chrysler]
                //    ・[要求付加パラメータ(Splash Screen) == [0x04] RAM]
                //    ・[要求付加パラメータ(Splash Screen) == [0x80] Fiat]
                //    ・[要求付加パラメータ(Splash Screen) == [0x81] Fiat Professional]
                //    ・[要求付加パラメータ(Splash Screen) == [0x82] Abarth]
                //    ・[要求付加パラメータ(Splash Screen) == [0x83] Lancia]
                //    ・[要求付加パラメータ(Splash Screen) == [0x84] Alfa Romeo]
                //    ・[要求付加パラメータ(Splash Screen) == [0x85] Maserati]
                //    ・[要求付加パラメータ(Splash Screen) == [0x86] Ford]
                //      ・BRANDチェック
                //        要求付加パラメータのBRANDとVehicleConfigのBRANDが一致するかチェックする
                //        不一致の場合はNR(0x22)応答。
                //        ※要求付加パラメータと値が異なるため注意。詳細は下記BRANDチェックMemo参照。
                //          (例)要求付加パラメータ = 0x80(Fiat)の場合
                //              VehicleConfig BRAND = 11(10進数):一致
                //              その他：不一致
                //        ・VehicleConfig取得(PROXI_BRAND_CONFIGURATION_2/PNET_PROXI_VEHICLE_BRAND)←→VehicleConfigManager
                //          VehicleConfigManager.getInstance().getByte(key="PROXI_BRAND_CONFIGURATION_2" or key="PNET_PROXI_VEHICLE_BRAND", Byte& value)
                boolean checkRes;
                checkRes = checkBrand(splashScreen);
                ComUtil.outputDebug("Check BRAND result : " + checkRes);
                //noinspection StatementWithEmptyBody
                if (checkRes) {
                    //        ・[チェック結果 = BRAND一致]
                    //              ・機能実施処理へ移行
                } else {
                    //        ・[チェック結果 = BRAND不一致]
                    //            ・NR(0x22)設定で終了
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
                    return;
                }
                break;
            default:
                //    ・[その他]
                //      ・NR(0x31)設定で終了
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31); //データ設定
                return;
        }

        //・機能実施処理
        //    ・Screen更新処理実施(CRC Check無, SplashScreen)
        boolean updateResult; //Screen更新処理結果
        updateResult = ComScreenFunction.getInstance().requestScreenUpdate(false, ComDefine.COM_DIAG_SCREEN_KIND_SS);
        ComUtil.outputDebug("requestScreenUpdate(SplashScreen) result : " + updateResult);
        if (!updateResult) {
            //        ・[結果 = NG]
            //            NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
        } else {
            //        ・[結果 = OK]
            //            PR設定で終了
            //応答付加データ設定
            List<Byte> resData = new ArrayList<>();    //PR応答付加データ
            resData.clear();

            //PR応答データ設定
            mComInfo.setSendCmdPr(resData);
        }

    }

    // -------------------------------------------------------------------------
    /*!
        BRANDチェック
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private boolean checkBrand(int splashScreen) {
        boolean result = false; //戻り値
        int retCode = VehicleConfigManager.ERR_FAILED; //設定結果
        VCByte vcByte = new VCByte();             //取得情報
        int byteVal; //取得値
        byte vehicleBrand; //PNET_PROXI_VEHICLE_BRAND取得値

        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            retCode = VehicleConfigManager.getInstance().getByte("PNET_PROXI_VEHICLE_BRAND", vcByte);
            byteVal = vcByte.value;
            //noinspection deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //取得失敗
                ComUtil.outputDebug("Error getByte(PNET_PROXI_VEHICLE_BRAND) failed : " + retCode);
                result = false;
                return result;
            }
            ComUtil.outputDebug("PNET_PROXI_VEHICLE_BRAND value : " + byteVal);
            
            // PNetのBrandを既存のBrandに変換。(変換方法は、SplashScreen/StartupAnimation更新のcreateUpdateFileNamePnet()序盤を流用)
            switch(byteVal){
                case 0:  // Unbranded(Automatic)
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_AUTOMATIC;
                    break;
                case 1:  // CHRYSLER
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_CHRYSLER;
                    break;
                case 2:  // DODGE
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_DODGE;
                    break;
                case 3:  // JEEP
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_JEEP;
                    break;
                case 8:  // ALPHA
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_ALFAROMEO;
                    break;
                case 9:  // FIAT
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_FIAT;
                    break;
                case 10: // LANCIA
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_LANCIA;
                    break;
                case 11:  // MASERATI
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_MASERATI;
                    break;
                case 12:  // RAM
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_RAM;
                    break;
                default:  // 想定外
                    ComUtil.outputDebug("Unexpected brand = " + byteVal);
                    byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_DEFAULT_UCONNECT;
                    break;
            }
            
        } else {
            // PNet以外の場合
            
            //      ・BRANDチェック
            //        要求付加パラメータのBRANDとVehicleConfigのBRANDが一致するかチェックする
            //        不一致の場合はNR(0x22)応答。
            //        ※要求付加パラメータと値が異なるため注意。詳細は下記BRANDチェックMemo参照。
            //          (例)要求付加パラメータ = 0x80(Fiat)の場合
            //              VehicleConfig BRAND = 11(10進数):一致
            //              その他：不一致
            //
            //        ・VehicleConfig取得(PROXI_BRAND_CONFIGURATION_2)←→VehicleConfigManager
            //          VehicleConfigManager.getInstance().getByte(key="PROXI_BRAND_CONFIGURATION_2", Byte& value)
            retCode = VehicleConfigManager.getInstance().getByte("PROXI_BRAND_CONFIGURATION_2", vcByte);
            byteVal = vcByte.value;
            //noinspection deprecation
            if (VehicleConfigManager.ERR_FAILED == retCode) {
                //取得失敗
                ComUtil.outputDebug("Error getByte(PROXI_BRAND_CONFIGURATION_2) failed : " + retCode);
                result = false;
                return result;
            }
            ComUtil.outputDebug("PROXI_BRAND_CONFIGURATION_2 value : " + byteVal);
    
            //取得値が0x00(Automatic)の場合、0x01(Fiat)に置き換える
            if (ComDefine.COM_VEHICLE_CONF_BRAND_AUTOMATIC == byteVal) {
                byteVal = ComDefine.COM_VEHICLE_CONF_BRAND_FIAT;
                ComUtil.outputDebug("PROXI_BRAND_CONFIGURATION_2 is Automatic(replace=>Fiat)");
            }
        }
    
        //【BRANDチェックMemo1:VehicleConfig BRAND取得値一覧】
        //    1(10進):Fiat
        //    2(10進):Lancia
        //    3(10進):Alfa Romeo
        //    4(10進):Fiat Professional
        //    5(10進):Abarth
        //    6(10進):Maserati
        //    8(10進):Chrysler
        //    9(10進):Dodge
        //   10(10進):Jeep
        //   11(10進):RAM
        //   15(10進):Ford
        //    7(10進):Ferrari ※未サポート
        //   12(10進):SRT ※未サポート
        //   13(10進):PSA(Citron) ※未サポート
        //   14(10進):PSA(Peugeot) ※未サポート
        //
        //【BRANDチェックMemo2:BRAND対応表】
        //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
        //   Jeep                0x01                10(10進)
        //   Dodge               0x02                9(10進)
        //   Chrysler            0x03                8(10進)
        //   RAM                 0x04                11(10進)
        //   Fiat                0x80                1(10進)
        //   Fiat Professional   0x81                4(10進)
        //   Abarth              0x82                5(10進)
        //   Lancia              0x83                2(10進)
        //   Alfa Romeo          0x84                3(10進)
        //   Maserati            0x85                6(10進)
        //   Ford                0x86                15(10進)
        switch (splashScreen) {
            case ComDefine.COM_DIAG_BRAND_CONF_JEEP:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Jeep                0x01                10(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_JEEP) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_DODGE:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Dodge               0x02                9(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_DODGE) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_CHRYSLER:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Chrysler            0x03                8(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_CHRYSLER) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_RAM:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   RAM                 0x04                11(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_RAM) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_FIAT:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Fiat                0x80                1(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_FIAT) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_FIAT_PRO:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Fiat Professional   0x81                4(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_FIATPRO) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_ABARTH:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Abarth              0x82                5(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_ABARTH) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_LANCIA:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Lancia              0x83                2(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_LANCIA) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_ALFA_ROMEO:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Alfa Romeo          0x84                3(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_ALFAROMEO) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_MASERATI:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Maserati            0x85                6(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_MASERATI) {
                    //一致
                    result = true;
                }
                break;
            case ComDefine.COM_DIAG_BRAND_CONF_FORD:
                //   <項目>            <要求付加パラメータ> <VehicleConfig BRAND>
                //   Ford                0x86                15(10進)
                if (byteVal == ComDefine.COM_VEHICLE_CONF_BRAND_FORD) {
                    //一致
                    result = true;
                }
                break;
            default:
                result = false;
                ComUtil.outputDebug("Error illegal splashScreen param : " + splashScreen);
                break;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Build & Type(222952)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222952() {
        int buildFlavor = 0; //Build Flavor取得値
        byte buildFlavorAscii = 0; //Build Flavor(ASCII)

        //[実行中コマンド種別=$222952]
        //・Build Flavor取得←→DiagDaemon
        //  sendMessage("get_eFuseStatus")
        buildFlavor = ComDiagJni.getInstance().jni_sendMessage(DIAG_JNI_GET_BUILDFLAVOR);
        ComUtil.outputDebug("Build Flavor value : " + buildFlavor);

        //・Build Flavor ASCII変換
        switch (buildFlavor) {
            case DIAG_BUILDFLAVOR_FUSES_NOT_BLOWN_VAL:
                //  ・[取得値 = 0 (FUSES_NOT_BLOWN)]
                //       ・Build Flavor(ASCII) = 'N'
                buildFlavorAscii = DIAG_BUILDFLAVOR_FUSES_NOT_BLOWN_ASCII;
                break;
            case DIAG_BUILDFLAVOR_PRODUCT_VAL:
                //  ・[取得値 = 1 (PRODUCT  Hash of Product Root Certificate is blown)]
                //       ・Build Flavor(ASCII) = 'P'
                buildFlavorAscii = DIAG_BUILDFLAVOR_PRODUCT_ASCII;
                break;
            case DIAG_BUILDFLAVOR_DEVELOPMENT_VAL:
                //  ・[取得値 = 2 (DEVELOPMENT Hash of Development Root Certificate is blown)]
                //       ・Build Flavor(ASCII) = 'D'
                buildFlavorAscii = DIAG_BUILDFLAVOR_DEVELOPMENT_ASCII;
                break;
            case DIAG_BUILDFLAVOR_EFUSE_ERROR_VAL:
                //  ・[取得値 = -1 (EFUSE_ERROR Error while communicating to qualcomm trust environment)]
                //       ・NR(0x22)設定で終了
                ComUtil.outputDebug("Error Build Flavor EFUSE_ERROR : " + buildFlavor);
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            default:
                //  ・[その他]
                //       ・NR(0x22)設定で終了
                ComUtil.outputDebug("Error Build Flavor illegal value : " + buildFlavor);
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
        }

        int retCode; //戻り値
        byte[] buildVer = new byte[DIAG_BUILD_VERSION_SIZE];    //取得情報
        //・VehicleConfig取得(Build Version)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
        retCode = VehicleConfigManager.getInstance().getByteArray("UPDATE_PKG_VERSION", buildVer);
        ComUtil.outputDebug("getByteArray(UPDATE_PKG_VERSION) result:" + retCode + " value:");
        ComUtil.outputDebugHexDump(buildVer, buildVer.length);
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //  ・[戻り値=ERR_FAILED]
            //     ・NR(0x22)設定で終了
            ComUtil.outputDebug("Error getByteArray(UPDATE_PKG_VERSION) result:" + retCode);
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        if (buildVer.length != DIAG_BUILD_VERSION_SIZE) {
            //  ・[取得サイズ != 8]
            //     ・NR(0x22)設定で終了
            ComUtil.outputDebug("Error Build Version illegal size:" + buildVer.length);
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        //・応答Diagコマンド設定
        //  以下をPR応答に設定する
        //  ・Data[0] : Build Flavor(ASCII)を設定
        //  ・Data[1] : Build Versionのvalue[1]を設定
        //  ・Data[2] : Build Versionのvalue[2]を設定
        //
        //【 (例) 取得値とPR応答付加データ設定内容 】
        //取得値が以下の場合
        //・sendMessage("get_eFuseStatus")の取得値
        //  0x01
        //・getByteArray(key="UPDATE_PKG_VERSION", byte[] value)の取得値
        //  value[1]=0x01
        //  value[2]=0x02
        //  value[0],value[3～7]=0xXX(未評価)
        //
        //PR応答設定内容
        //  ・Data[0] = 0x50('P')
        //  ・Data[1] = 0x01
        //  ・Data[2] = 0x02
        resData.add(buildFlavorAscii);
        resData.add(buildVer[1]);
        resData.add(buildVer[2]);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Write - PROXI Data(2E2023)
        @param     cmdInfo    Diag Command Information
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_2E2023(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        int retCode         = 0;                   //設定結果
        byte[] allData = new byte[cmdInfo.mData.size()];   //AllData

        //VehicleConfig設定値取得
        for (int i = 0; i < cmdInfo.mData.size(); i++) {
            allData[i] = cmdInfo.mData.get(i);
        }

        //VehicleConfig設定(AllData)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().setByteArray("PROXI_ALL_DATA", allData);
        ComUtil.outputDebug("allData = " + Arrays.toString(allData) + " retCode = " + retCode);
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();    //PR応答付加データ
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);

        //ProxiData個別設定処理結果
        int resultPdItemAll;
        //ProxiData個別設定処理実施
        resultPdItemAll = ComPdItem.getInstance().setPdItemAll();
        //ProxiData個別設定処理結果出力
        ComUtil.outputDebug("setPdItem result : " + resultPdItemAll);


        //・[PR固定設定時]
        //　・ME_Config更新処理
        //　　Matrix(System) - 内部処理(ME_Config更新)実施
        boolean resultMeConf = mComMeConfig.updateMeConfig();
        //noinspection PointlessBooleanExpression
        if (resultMeConf == false) {
            //ME_Config更新処理失敗
            ComUtil.outputDebug("updateMeConfig failed");
        } else {
            //ME_Config更新処理成功
            ComUtil.outputDebug("updateMeConfig success");
        }
        
        //Renegadeの場合PROXI_MODEL_YEARを更新する。
        boolean resultMY = ComPdItem.getInstance().updateModelYearForRenegade();
        if( resultMY == false ){
            //ModelYearの更新失敗
            ComUtil.outputDebug("ModelYear update failed");
        } else {
            //ModelYearの更新成功 or 更新なし
            ComUtil.outputDebug("ModelYear update success");
        }    

        if( (resultPdItemAll == Error.ERR_SUCCESS) &&
            (resultMeConf)                                        &&
            (resultMY)                                            ){
            // PROXI個別更新、ME_Config、ModelYearの更新全て成功の場合PROXI_ALL_DATA_UPDATEを更新する。
            ComPdItem.getInstance().atlProxiAllDataUpdate();
        }

        boolean updateResult;
        int displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize(); //画面情報->画面サイズ

        //・[画面情報->画面サイズ != -1(未取得)]　
        if (displayResolution != ComDefine.COM_SCREENSIZE_DEFAULT) {
            //　・Screen更新処理実施(CRC Check無, SplashScreen)
            updateResult = ComScreenFunction.getInstance().requestScreenUpdate(
                    false, ComDefine.COM_DIAG_SCREEN_KIND_SS);
            ComUtil.outputDebug("requestScreenUpdate(SplashScreen) result : " + updateResult);
            //　・Screen更新処理実施(CRC Check無, StartupAnimation)
            updateResult = ComScreenFunction.getInstance().requestScreenUpdate(
                    false, ComDefine.COM_DIAG_SCREEN_KIND_SA);
            ComUtil.outputDebug("requestScreenUpdate(StartupAnimation) result : " + updateResult);
        } else {
            ComUtil.outputDebug("Skip requestScreenUpdate - displayResolution:" + displayResolution);
        }
        //・SubPartition更新処理実施(CRC Check無, SubPartition1)
        updateResult = ComSubPartitionFunction.getInstance().requestSubPartitionUpdate(false,
                                                                ComDefine.COM_DIAG_SUBPARTITION_KIND_SP2);
        ComUtil.outputDebug("requestSubPartitionUpdate(SubPartition1) result : " + updateResult);

        //・JAVA_APPS_START_CONFIG更新処理実施
        updateResult = ComAppStartFunction.getInstance().requestAppStartUpdate();
        ComUtil.outputDebug("requestAppStartUpdate result : " + updateResult);

        //  ・AutomaticUSB Update Flag更新機能実施
        VCByte vcByte = new VCByte(); //取得情報
        //    ・VehicleConfig取得(AutomaticUSB Update Flag)←→VehicleConfigManager
        //       VehicleConfigManager.getInstance().getByte(key=""AUTO_UPDATE_FLAG"", Byte& value)
        retCode = VehicleConfigManager.getInstance().getByte("AUTO_UPDATE_FLAG", vcByte);
        ComUtil.outputDebug("getByte(AUTO_UPDATE_FLAG) result:" + retCode + " value:" + vcByte.value);
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //        ・[戻り値=ERR_FAILED]
            //          ・VehicleConfig設定(AutomaticUSB Update Flag)←→VehicleConfigManager
            //            VehicleConfigManager.getInstance().setByte(
            //                      Key=""AUTO_UPDATE_FLAG"", value=DIAG_AUTO_UPDATE_FLAG_OFF(0x00))
            //            ※戻り値評価しない
            retCode = VehicleConfigManager.getInstance().setByte("AUTO_UPDATE_FLAG", DIAG_AUTO_UPDATE_FLAG_OFF);
            ComUtil.outputDebug(
                    "setByte(AUTO_UPDATE_FLAG) result:" + retCode + " value:" + DIAG_AUTO_UPDATE_FLAG_OFF);
        } else {
            //取得成功
            if (vcByte.value == DIAG_AUTO_UPDATE_FLAG_ON) {
                //        ・[取得値=DIAG_AUTO_UPDATE_FLAG_ON(0x01)]
                //          ・VehicleConfig設定(AutomaticUSB Update Flag)←→VehicleConfigManager
                //            VehicleConfigManager.getInstance().setByte(
                //                      Key=""AUTO_UPDATE_FLAG"", value=DIAG_AUTO_UPDATE_FLAG_OFF(0x00))
                //            ※戻り値評価しない
                retCode = VehicleConfigManager.getInstance().setByte("AUTO_UPDATE_FLAG", DIAG_AUTO_UPDATE_FLAG_OFF);
                ComUtil.outputDebug(
                        "setByte(AUTO_UPDATE_FLAG) result:" + retCode + " value:" + DIAG_AUTO_UPDATE_FLAG_OFF);
            }
        }

    }

    // -------------------------------------------------------------------------
    /*!
        Read - BootSoftwareIdentification (22F180)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("ConstantConditions")
    private void func_22F180() {
        byte[] identification = new byte[DIAG_ID_DATA_SIZE];    //取得情報
        int  retCode;                     //設定結果

        Arrays.fill(identification,(byte)0x00);

        //VehicleConfig取得(BootSoftwareIdentification)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByteArray("SW_PN_VCPU", identification);

        //・戻り値がERRORの場合:NR(0x22)応答設定
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() return error");
            return;
        }
        ComUtil.outputDebug("identification = ");
        ComUtil.outputDebugHexDump(identification, identification.length);

        //・取得サイズが10Byteではない場合:NR(0x22)応答設定
        if (identification.length != DIAG_ID_DATA_SIZE) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() length not 10Byte");
            return;
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        //Data[0]⇒0x01固定
        resData.add(DIAG_ID_NUMBER_OF_MODULES);
        //Data[1]⇒0x01固定
        resData.add(DIAG_ID_MODULE_IDENTIFICATION);
        //Data[2]～[11]⇒取得したvalueを設定
        for (int i = 0; i < DIAG_ID_DATA_SIZE; i++) {
            resData.add(identification[i]);
        }
        //Data[12]⇒0x00固定
        resData.add(DIAG_ID_SUPPLIER_UPPER);
        //Data[13]⇒0x85固定"
        resData.add(DIAG_ID_SUPPLIER_LOWER);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - ApplicationSoftwareIdentification (22F181)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings({"ConstantConditions", "UnusedAssignment"})
    private void func_22F181() {
        byte[] identification = new byte[DIAG_ID_DATA_SIZE];    //取得情報
        int  retCode;                     //設定結果
        String slot = DIAG_BOOT_SLOT_A;

        Arrays.fill(identification,(byte)0);
    
        // 起動面取得
        Process process = null;
        try {
          process = new ProcessBuilder().command("/system/bin/getprop" , "ro.boot.slot_suffix").redirectErrorStream(true).start();
        } catch (IOException e) {
          //NR(0x22)送信
          mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
          ComUtil.outputDebug("ro.boot.slot_suffix was not found ");
          return;
        }
    
        InputStream in = process.getInputStream();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
    
        try {
          slot = bufferedReader.readLine();
          ComUtil.outputDebug("slot = " + slot);
        } catch (IOException e) {
          //NR(0x22)送信
          mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
          ComUtil.outputDebug("bufferedReader error");
          return;
        }

        if (slot.equals(DIAG_BOOT_SLOT_A)) {
            //  ・[起動面取得戻り値="_a"]
            //    ・VehicleConfig取得(ApplicationSoftwareIdentification)←→VehicleConfigManager
            //      VehicleConfigManager.getInstance().getByteArray(key="SW_PN_MCPU_A", byte[] value)
            //      ・[戻り値=ERR_FAILED]
            //         ・NR(0x22)設定で終了
            ComUtil.outputDebug("GetData from SW_PN_MCPU_A");
            retCode = VehicleConfigManager.getInstance().getByteArray("SW_PN_MCPU_A", identification);
        } else {
            //  ・[起動面取得戻り値="_a"以外]
            //    ・VehicleConfig取得(ApplicationSoftwareIdentification)←→VehicleConfigManager
            //      VehicleConfigManager.getInstance().getByteArray(key="SW_PN_MCPU_B", byte[] value)
            //      ・[戻り値=ERR_FAILED]
            //         ・NR(0x22)設定で終了
            ComUtil.outputDebug("GetData from SW_PN_MCPU_B");
            retCode = VehicleConfigManager.getInstance().getByteArray("SW_PN_MCPU_B", identification);
        }

        //・戻り値がERRORの場合:NR(0x22)応答設定
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() return error");
            return;
        }
        ComUtil.outputDebug("identification = ");
        ComUtil.outputDebugHexDump(identification, identification.length);

        //・取得サイズが10Byteではない場合:NR(0x22)応答設定
        if (identification.length != DIAG_ID_DATA_SIZE) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() length not 10Byte");
            return;
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        //Data[0]⇒0x01固定
        resData.add(DIAG_ID_NUMBER_OF_MODULES);
        //Data[1]⇒0x01固定
        resData.add(DIAG_ID_MODULE_IDENTIFICATION);
        //Data[2]～[11]⇒取得したvalueを設定
        for (int i = 0; i < DIAG_ID_DATA_SIZE; i++) {
            resData.add(identification[i]);
        }
        //Data[12]⇒0x00固定
        resData.add(DIAG_ID_SUPPLIER_UPPER);
        //Data[13]⇒0x85固定"
        resData.add(DIAG_ID_SUPPLIER_LOWER);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - ApplicationDataIdentification (22F182)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    private void func_22F182() {
        byte[] identification = new byte[DIAG_ID_DATA_SIZE];    //取得情報
        int  retCode;                     //設定結果

        Arrays.fill(identification,(byte)0);

        //VehicleConfig取得(ApplicationDataIdentification)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByteArray("SW_PN_MCPU_A", identification);

        //・戻り値がERRORの場合:NR(0x22)応答設定
        //noinspection deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() return error");
            return;
        }
        ComUtil.outputDebug("identification = ");
        ComUtil.outputDebugHexDump(identification, identification.length);

        //・取得サイズが10Byteではない場合:NR(0x22)応答設定
        //noinspection ConstantConditions
        if (identification.length != DIAG_ID_DATA_SIZE) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() length not 10Byte");
            return;
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        //Data[0]⇒0x01固定
        resData.add(DIAG_ID_NUMBER_OF_MODULES);
        //Data[1]⇒0x01固定
        resData.add(DIAG_ID_MODULE_IDENTIFICATION);
        //Data[2]～[11]⇒取得したvalueを設定
        for (int i = 0; i < DIAG_ID_DATA_SIZE; i++) {
            resData.add(identification[i]);
        }
        //Data[12]⇒0x00固定
        resData.add(DIAG_ID_SUPPLIER_UPPER);
        //Data[13]⇒0x85固定"
        resData.add(DIAG_ID_SUPPLIER_LOWER);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Bluetooth Disconnections Counter(222903)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222903() {
        byte[] disconnectNum = new byte[0];       //取得情報

        //BT Disconnect数取得(同期型)→PhoneService
        try {
            disconnectNum = mComResidentDataInfo.getDeviceManagerService().getTotalNumberOfDisconnections();
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        ComUtil.outputDebug("disconnectNum = " + Arrays.toString(disconnectNum));
        if (4 != disconnectNum.length) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //応答Diagコマンド設定
        //以下項目について、PhoneServiceからの取得値を加工や範囲チェックなくPR応答に設定する
        //・[Data0] during current IgnitionON
        //・[Data1] during previous IgnitionON
        //・[Data2] during the 2nd previous IgnitionON
        //・[Data3] during the 3rd previous IgnitionON
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        resData.add(disconnectNum[0]);
        resData.add(disconnectNum[1]);
        resData.add(disconnectNum[2]);
        resData.add(disconnectNum[3]);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Bluetooth last pairing status(222905)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222905() {
        int lastPairingStatus = 0;                //LastPairingStatus

        //BTラストペアリング状態取得(同期型)→PhoneService
        try {
            lastPairingStatus = mComResidentDataInfo.getDeviceManagerService().getLastPairingStatus();
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        ComUtil.outputDebug("lastPairingStatus = " + lastPairingStatus);

        //応答Diagコマンド設定
        //    ・[Data0] Bluetooth last pairing status
        //        ・[BTラストペアリング状態 = 0]
        //            ・0x00(OK)設定
        //        ・[その他]
        //            ・0x01(Fail)設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear(); //初期化
        if (lastPairingStatus == DIAG_BT_LAST_PAIR_STATUS_OK) {
            //        ・[BTラストペアリング状態 = 0]
            //            ・0x00(OK)設定
            resData.add((byte) DIAG_BT_LAST_PAIR_STATUS_OK);
        } else {
            //        ・[その他]
            //            ・0x01(Fail)設定
            resData.add((byte)DIAG_BT_LAST_PAIR_STATUS_FAIL);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Phone book size(222953)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222953() {
        int[] phonebookSize = new int[0];       //取得情報

        //電話帳数取得(同期型)→PhoneService
        try {
            phonebookSize = mComResidentDataInfo.getPhoneService().getDownloadedPhoneBooksSize();
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        ComUtil.outputDebug("phonebookSize = " + Arrays.toString(phonebookSize));
        if (4 != phonebookSize.length) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //応答Diagコマンド設定
        //以下項目について、PhoneServiceからの取得値を加工や範囲チェックなくPR応答に設定する
        //2ByteデータはData0:High Data1:Lowで設定する。
        //・Data0,1  : 取得した配列Index 0の値を設定
        //・Data2,3  : 取得した配列Index 1の値を設定
        //・Data4,5  : 取得した配列Index 2の値を設定
        //・Data6,7  : 取得した配列Index 3の値を設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        resData.add((byte)((phonebookSize[0] >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(phonebookSize[0] & DIAG_BYTE_MASK));
        resData.add((byte)((phonebookSize[1] >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(phonebookSize[1] & DIAG_BYTE_MASK));
        resData.add((byte)((phonebookSize[2] >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(phonebookSize[2] & DIAG_BYTE_MASK));
        resData.add((byte)((phonebookSize[3] >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(phonebookSize[3] & DIAG_BYTE_MASK));

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Bluetooth MAC Address(222A00)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222A00() {
        String macAddress = "";       //取得情報

        //BTアドレス取得要(同期型)→PhoneService
        try {
            macAddress = mComResidentDataInfo.getDeviceManagerService().getBtMacAddress();
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        ComUtil.outputDebug("macAddress = " + macAddress);

        if (null == macAddress) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得MACアドレスから":"を除外
        macAddress = macAddress.replace(":", "");
        ComUtil.outputDebug("macAddress(colon was removed.) = " + macAddress);

        //応答Diagコマンド設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        if ((12 != macAddress.length()) || (!macAddress.matches("[a-fA-F0-9]{12}"))) {
            //[変換不可の場合]
            //・NR(0x22)設定で終了
            //　(変換不可ケース)
            //　・取得文字数12文字以外の場合
            //　・HEX数値(0～9,a～f,A～F)以外の文字を含む場合
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        } else {
            //取得したBTアドレス(文字列)を変換し以下PR応答に設定する
            //・[Data0～5] Bluetooth MAC Address (HEX (6 Byte))
            //      (変換例)取得文字列:001a2b3c4d5eの場合
            //                  Data0～5:0x00 0x1a 0x2b 0x3c 0x4d 0x5e

            //上位3byteチェック
            //noinspection PointlessBooleanExpression //条件式の明示化
            if (ComUtil.isNumberForHex(macAddress.substring(0,6)) != false) {
                resData.add((byte)Integer.parseInt(macAddress.substring(0,2),16));
                resData.add((byte)Integer.parseInt(macAddress.substring(2,4),16));
                resData.add((byte)Integer.parseInt(macAddress.substring(4,6),16));
            } else {
                ComUtil.outputDebug("macAddress(Data0-2) Not Hex: 0x" + macAddress.substring(0,6));
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            }
            //下位3byteチェック
            //noinspection PointlessBooleanExpression //条件式の明示化
            if (ComUtil.isNumberForHex(macAddress.substring(6,12)) != false) {
                resData.add((byte)Integer.parseInt(macAddress.substring(6,8),16));
                resData.add((byte)Integer.parseInt(macAddress.substring(8,10),16));
                resData.add((byte)Integer.parseInt(macAddress.substring(10,12),16));
            } else {
                ComUtil.outputDebug("macAddress(Data3-5) Not Hex: 0x" + macAddress.substring(6,12));
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            }
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - External Source Historical Data(222901)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    private void func_222901() {
        int value;       //取得情報

        //応答Diagコマンド付加データ準備
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();

        if (null == mComResidentDataInfo.getMediaDiagInterface()) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("MediaDiagInterface null");
            return;
        }

        //・外部音声ソース使用情報取得要求→MediaService
        //  (指定するSourceType)
        //  ・「USB 1 & SD」の場合：  USB1
        //  ・「AUX Input」の場合 :   AUX
        //  ・「USB 2 & SD」の場合:   USB2
        //  2ByteデータはData0:High Data1:Lowで設定する。

        //応答Diagコマンド設定
        //[Data0 ～ 1] USB 1 & SD - elapsed time
        //  ・elapsed time取得(I/F 同期型)
        //    ・取得値丸め：取得値が983025を超える場合、983025に丸める
        //    ・データ変換：応答値(HEX) = 取得値 / 60 / 15
        try {
            value = mComResidentDataInfo.getMediaDiagInterface().getDeviceElapsedTime(Constants.SourceType.USB1);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("USB1 getDeviceElapsedTime value : " + value);
        if (value < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (DIAG_ELAPSED_TIME_SEC_MAX < value) {
            value = DIAG_ELAPSED_TIME_SEC_MAX;
        }
        value = value / DIAG_ELAPSED_TIME_CALC_1 / DIAG_ELAPSED_TIME_CALC_2;
        resData.add((byte)((value >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(value & DIAG_BYTE_MASK));

        //応答Diagコマンド設定
        //[Data2 ～ 3] USB 1 & SD - Mem insertions
        //  ・Mem insertions取得(I/F 同期型)
        //    ・取得値丸め：取得値が65535を超える場合、65535に丸める
        //    ・データ変換：不要
        try {
            value = mComResidentDataInfo.getMediaDiagInterface().getDeviceMemoryInsertions(Constants.SourceType.USB1);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("USB1 getDeviceMemoryInsertions value : " + value);
        if (value < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (DIAG_MEM_INSERTIONS_MAX < value) {
            value = DIAG_MEM_INSERTIONS_MAX;
        }
        resData.add((byte)((value >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(value & DIAG_BYTE_MASK));

        //応答Diagコマンド設定
        //[Data4 ～ 5] USB 1 & SD - Mem Indexing
        //  ・Mem Indexing取得(I/F 同期型)
        //    ・取得値丸め：取得値が65535を超える場合、65535に丸める
        //    ・データ変換：不要
        try {
            value = mComResidentDataInfo.getMediaDiagInterface().getDeviceMemoryIndexing(Constants.SourceType.USB1);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("USB1 getDeviceMemoryIndexing value : " + value);
        if (value < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (DIAG_MEM_INDEXING_MAX < value) {
            value = DIAG_MEM_INDEXING_MAX;
        }
        resData.add((byte)((value >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(value & DIAG_BYTE_MASK));

        //応答Diagコマンド設定
        //[Data6 ～ 7] AUX Input  - elapsed time
        //  ・elapsed time取得(I/F 同期型)
        //    ・取得値丸め：取得値が983025を超える場合、983025に丸める
        //    ・データ変換：応答値(HEX) = 取得値 / 60 / 15
        try {
            value = mComResidentDataInfo.getMediaDiagInterface().getDeviceElapsedTime(Constants.SourceType.AUX);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("AUX getDeviceElapsedTime value : " + value);
        if (value < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (DIAG_ELAPSED_TIME_SEC_MAX < value) {
            value = DIAG_ELAPSED_TIME_SEC_MAX;
        }
        value = value / DIAG_ELAPSED_TIME_CALC_1 / DIAG_ELAPSED_TIME_CALC_2;
        resData.add((byte)((value >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(value & DIAG_BYTE_MASK));

        //応答Diagコマンド設定
        //[Data8 ～ 9] USB 2 & SD - elapsed time
        //  ・elapsed time取得(I/F 同期型)
        //    ・取得値丸め：取得値が983025を超える場合、983025に丸める
        //    ・データ変換：応答値(HEX) = 取得値 / 60 / 15
        try {
            value = mComResidentDataInfo.getMediaDiagInterface().getDeviceElapsedTime(Constants.SourceType.USB2);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("USB2 getDeviceElapsedTime value : " + value);
        if (value < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (DIAG_ELAPSED_TIME_SEC_MAX < value) {
            value = DIAG_ELAPSED_TIME_SEC_MAX;
        }
        value = value / DIAG_ELAPSED_TIME_CALC_1 / DIAG_ELAPSED_TIME_CALC_2;
        resData.add((byte)((value >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(value & DIAG_BYTE_MASK));

        //応答Diagコマンド設定
        //[Data10～11] USB 2 & SD - Mem insertions
        //  ・Mem insertions取得(I/F 同期型)
        //    ・取得値丸め：取得値が65535を超える場合、65535に丸める
        //    ・データ変換：不要
        try {
            value = mComResidentDataInfo.getMediaDiagInterface().getDeviceMemoryInsertions(Constants.SourceType.USB2);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("USB2 getDeviceMemoryInsertions value : " + value);
        if (value < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (DIAG_MEM_INSERTIONS_MAX < value) {
            value = DIAG_MEM_INSERTIONS_MAX;
        }
        resData.add((byte)((value >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(value & DIAG_BYTE_MASK));

        //応答Diagコマンド設定
        //[Data12～13] USB 2 & SD - Mem Indexing
        //  ・Mem Indexing取得(I/F 同期型)
        //    ・取得値丸め：取得値が65535を超える場合、65535に丸める
        //    ・データ変換：不要
        try {
            value = mComResidentDataInfo.getMediaDiagInterface().getDeviceMemoryIndexing(Constants.SourceType.USB2);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //取得値0未満の場合：NR(0x22)設定で終了
        ComUtil.outputDebug("USB2 getDeviceMemoryIndexing value : " + value);
        if (value < 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (DIAG_MEM_INDEXING_MAX < value) {
            value = DIAG_MEM_INDEXING_MAX;
        }
        resData.add((byte)((value >> 8) & DIAG_BYTE_MASK));
        resData.add((byte)(value & DIAG_BYTE_MASK));

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Mode Selection(22500A)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings({"UnusedAssignment", "unchecked", "ConstantConditions"})
    private void func_22500A() {
        boolean requestResult = true;

        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_22500A_RETRY_MAX) {        //リトライ最大回数以内
            //AudioSource取得要求→AudioModeManager
            AudioModeManager.getInstance().requestLastAudio(mComResidentDataInfo.getAudioCallback());
            if (requestResult) {                  //送信成功
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_10S);
            } else {                    //送信失敗
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {                                            //リトライオーバー
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //送信開始
            initTimer();                                            //タイマ初期化
        }
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Mode Selection(2F500A03)
        @param     cmdInfo    Diag Command Information
        @return    コマンド終了処理実施有無  RESULT_OK：実施 RESULT_CONTINUE:実施しない
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings({"UnusedAssignment", "unchecked", "ConstantConditions"})
    private ComDefine.EComDiagResult func_2F500A03(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値
        byte mode = MODE_SELECTION_IPRADIO;
        int band = RadioConstants.Band.BAND_AM;
        int sourceType = Constants.SourceType.RADIO_AM;
        int deviceType = Constants.DeviceType.NONE;
        boolean result;

        //ModeSelection設定値取得
        mode = cmdInfo.mData.get(0);

        switch (mode) {
            case MODE_SELECTION_AM:
                band = RadioConstants.Band.BAND_AM;
                ret = internalChangeBand(band);
                break;
            case MODE_SELECTION_FM:
                band = RadioConstants.Band.BAND_FM;
                ret = internalChangeBand(band);
                break;
            case MODE_SELECTION_DAB:
                result = checkDabPresence();
                if (!result) {
                    //DAB_Presence=Absent
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ret = ComDefine.EComDiagResult.RESULT_OK;               //コマンド終了処理実施
                    return ret;
                }
                band = RadioConstants.Band.BAND_DAB;
                ret = internalChangeBand(band);
                break;

            case MODE_SELECTION_AUX:
                result = checkAuxPresence();
                if (!result) {
                    //AUX_Presence=Absent
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ret = ComDefine.EComDiagResult.RESULT_OK;               //コマンド終了処理実施
                    return ret;
                }
                sourceType = Constants.SourceType.AUX;
                ret = internalSwitchSource(sourceType, cmdInfo);
                break;
            case MODE_SELECTION_USB1:
                result = checkUsbPresence();
                if (!result) {
                    //USB_Presence=Absent
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ret = ComDefine.EComDiagResult.RESULT_OK;               //コマンド終了処理実施
                    return ret;
                }
                sourceType = Constants.SourceType.USB1;
                ret = internalSwitchSource(sourceType, cmdInfo);
                break;
            case MODE_SELECTION_IPOD:
                result = checkUsbPresence();
                if (!result) {
                    //USB_Presence=Absent
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ret = ComDefine.EComDiagResult.RESULT_OK;               //コマンド終了処理実施
                    return ret;
                }
                if (null == mComResidentDataInfo.getMediaDiagInterface()) {
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ComUtil.outputDebug("MediaDiagInterface null");
                    return ret;
                }

                try {
                    //USB1に接続されているデバイスタイプを取得
                    deviceType = mComResidentDataInfo.getMediaDiagInterface()
                            .getUsbDeviceType(Constants.SourceType.USB1);
                } catch (RemoteException e) {
                    e.printStackTrace();
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
                    return ret;
                }
                //USB1にIPODが接続されているか判定
                if (Constants.DeviceType.IPOD == deviceType) {
                    sourceType = Constants.SourceType.USB1;
                } else {
                    try {
                        //USB2に接続されているデバイスタイプを取得
                        deviceType = mComResidentDataInfo.getMediaDiagInterface()
                                .getUsbDeviceType(Constants.SourceType.USB2);
                        //USB2にIPODが接続されているか判定
                        if (Constants.DeviceType.IPOD == deviceType) {
                            sourceType = Constants.SourceType.USB2;
                        } else {
                            //・NR(0x22)応答
                            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                            ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
                            ComUtil.outputDebug("IPOD not connected");
                            return ret;
                        }
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        //NR(0x22)送信
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                        ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
                        return ret;
                    }
                }
                ret = internalSwitchSource(sourceType, cmdInfo);
                break;
            case MODE_SELECTION_BTAUDIO:
                sourceType = Constants.SourceType.BTA;
                ret = internalSwitchSource(sourceType, cmdInfo);
                break;
            case MODE_SELECTION_USB2:
                result = checkUsbPresence();
                if (!result) {
                    //USB_Presence=Absent
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ret = ComDefine.EComDiagResult.RESULT_OK;               //コマンド終了処理実施
                    return ret;
                }
                sourceType = Constants.SourceType.USB2;
                ret = internalSwitchSource(sourceType, cmdInfo);
                break;
            case MODE_SELECTION_SDARS:
                result = checkSdarsPresence();
                if (!result) {
                    //SDARS_Presence=Absent
                    //NR(0x22)送信
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                    ret = ComDefine.EComDiagResult.RESULT_OK;               //コマンド終了処理実施
                    return ret;
                }
                sourceType = Constants.SourceType.SIRIUS_XM;
                ret = internalSwitchSource(sourceType, cmdInfo);
                break;

            case MODE_SELECTION_SD:
                //※Toro向け非対応項目
                //・NR(0x22)応答
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
                ComUtil.outputDebug("Not Implement for Toro");

                break;

            case MODE_SELECTION_IPRADIO:
            case MODE_SELECTION_CD_DVD:
            case MODE_SELECTION_VES:
                //・NR(0x22)応答
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
                ComUtil.outputDebug("Not supported");
                break;
            default:
                //・[上記以外]
                //・NR(0x31)応答
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
                ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
                ComUtil.outputDebug("Not in specifications");
                break;
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        内部  ChangeBand
        @param     band     Change Band
        @return    コマンド終了処理実施有無  RESULT_OK：実施 RESULT_CONTINUE:実施しない
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings({"UnusedAssignment", "unchecked", "ConstantConditions"})
    private ComDefine.EComDiagResult internalChangeBand(int band) {
        int requestResult = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_CONTINUE;   //戻り値

        if (null == mComResidentDataInfo.getRadioServiceInterface()) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
            ComUtil.outputDebug("RadioServiceInterface null");
            return ret;
        }

        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク
        TimerOutTask timeOutTaskRetry
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_2); //リトライタイムアウトタスク

        if (mRetryCnt < DIAG_2F500A_RETRY_MAX) {        //リトライ最大回数以内
            //バンド変更要求→RadioService
            try {
                ComUtil.outputDebug("requestChangeBand band = " + band);
                requestResult = mComResidentDataInfo.getRadioServiceInterface().requestChangeBand(band);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            if (RadioConstants.TunerResult.TUNER_RESULT_SUCCESS == requestResult) {                  //送信成功
                //応答待ちタイマー開始
                mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_50S);
            } else {                    //送信失敗
                //リトライタイマー開始
                mRestryTimer.schedule(timeOutTaskRetry, ComDefine.COM_DIAG_TIME_1S);
                mRetryCnt++;
            }
        } else {                                            //リトライオーバー
            ComUtil.outputDebug("ERROR RetryOver");

            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ret = ComDefine.EComDiagResult.RESULT_OK;                 //コマンド終了処理実施
            func_DiagCmdFinish(ret);                                   //送信開始
            initTimer();                                               //タイマ初期化
        }
        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        内部  SwitchSource
        @param     sourceType     Switch Source Type
                   cmdInfo        Diag Command Information
        @return    コマンド終了処理実施有無  RESULT_OK：実施 RESULT_CONTINUE:実施しない
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Mitani
    */
    @SuppressWarnings({"UnusedAssignment", "unchecked", "ConstantConditions"})
    private ComDefine.EComDiagResult internalSwitchSource(int sourceType, ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値

        if (null == mComResidentDataInfo.getMediaDiagInterface()) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("MediaDiagInterface null");
            return ret;
        }

        //・音楽ソース変更←→MediaService
        try {
            mComResidentDataInfo.getMediaDiagInterface().switchSource(sourceType);
            ComUtil.outputDebug("switchSource sourceType = " + sourceType);
            //応答Diagコマンド設定
            List<Byte> resData = new ArrayList<>();   //PR応答付加データ
            resData.clear();
            //要求付加データのMode Selectionを加工なくPR応答に設定
            resData.add(cmdInfo.mData.get(0));
            mComInfo.setSendCmdPr(resData);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        Return Control - Mode Selection(2F500A00)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500A00() {
        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        Return Control - Frequency Step Selection(2F500900)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F500900() {
        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        Return Control - Frequency Step Selection Tuner FM2($2F501100)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx        Y.Ota
    */
    private void func_2F501100() {
        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        Return Control - Frequency Step Selection Tuner AM/FM(2F501000)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx        K.Geya
    */
    private void func_2F501000() {
        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Screen Test Pattern($2F 500D 03)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private ComDefine.EComDiagResult func_2F500D03() {
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        int funcInfo = ComDefine.COM_DIAG_HMI_NONE;
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_OK;

        funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
        ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

        switch (funcInfo) {
            case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS:  //DisableUserInputs
                //[実行中コマンド種別=$2F500D03]
                //・[実施中HMI機能 = DisableUserInputs]
                //    ・NR(0x22)応答設定で終了
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定

                ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値
                break;
            case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN:  //ScreenTestPattern
            case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST:    //TouchScreenTest
            case ComDefine.COM_DIAG_HMI_NONE:                //NONE(実施機能なし)
            default:                                            //上記以外
                ComDiagCmdInfo.DiagCmdInfo cmdInfo;   //Diag受信コマンド情報
                //初期化
                cmdInfo = new ComDiagCmdInfo.DiagCmdInfo();
                //Diag受信コマンド情報取得
                mComInfo.getRecieveCmd(cmdInfo);

                byte param;
                param = cmdInfo.mData.get(0);
                ComUtil.outputDebug("Diag Cmd Param:" + param);

                //・受信パラメータ(Screen Test Pattern)チェック
                //    ・[Not Valid(0x00)]
                //    ・[White Raster(0x01)]
                //    ・[Black Raster(0x02)]
                //    ・[Ten Steps(0x03)]
                //    ・[Y-Ramp(0x04)]
                //    ・[One dot Oblique Line Square Line(0x05)]
                //        ・次の処理へ移行
                //    ・[上記以外]
                //        ・NR(0x31)応答設定で終了
                List<Byte> resData = new ArrayList<>();   //PR応答付加データ
                resData.clear();
                switch (param) {
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_NOT_VALID:         //[Not Valid(0x00)]
                        //・[受信パラメータ(Screen Test Pattern) = Not Valid(0x00)]
                        //    ・[実施中HMI機能 = ScreenTestPattern]
                        //    ・[実施中HMI機能 = TouchScreenTest]
                        if ((funcInfo == ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN)
                                || (funcInfo == ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST)) {
                            //        ・HMI機能停止処理実施
                            stopHmi();
                            //        ・要求付加データのScreen Test Patternを加工なくPR応答に設定し終了
                            resData.add(param);
                            mComInfo.setSendCmdPr(resData);
                        } else {
                            //    ・[実施中HMI機能 = NONE(実施機能なし)]
                            //        ・要求付加データのScreen Test Patternを加工なくPR応答に設定し終了
                            resData.add(param);
                            mComInfo.setSendCmdPr(resData);
                        }

                        ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値
                        break;
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_WHITE_RASTER:      //[White Raster(0x01)]
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_BLACK_RASTER:      //[Black Raster(0x02)]
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_TEN_STEP:           //[Ten Steps(0x03)]
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_Y_RAMP:             //[Y-Ramp(0x04)]
                    case ComDefine.COM_DIAG_HMI_PICT_KIND_ONE_DOT_OBLIQUE:  //[One dot Oblique Line Square Line(0x05)]
                        //・[受信パラメータ(Screen Test Pattern) != Not Valid(0x00)]
                        //    ・[TouchScreenTest監視タイマー作動中]
                        //        ・TouchScreenTest監視タイマー停止
                        if (mTouchTestTimer != null) {
                            initTouchScreenTestTimer();
                        }

                        //    ・DiagHMI非表示(終了)
                        //        Activityインスタンス.finish
                        finishDiagHmi();

                        //    ・DiagHMI表示(起動)
                        //        startActivity
                        //        ※受信パラメータ(Screen Test Pattern)によりDiagHMI一覧のHMIを表示
                        startDiagHmi(ComDefine.COM_DIAG_HMI_LAYOUT_KIND_DISPLAY, (int)param);

                        //    ・実施中HMI機能設定：ScreenTestPattern
                        mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN);

                        ret = ComDefine.EComDiagResult.RESULT_CONTINUE;   //戻り値
                        break;
                    default:                                                        //上記以外
                        //    ・[上記以外]
                        //        ・NR(0x31)応答設定で終了
                        mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定

                        ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値
                        break;
                }
                break;
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Return Control - Screen Test Pattern($2F 500D 00)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("SameReturnValue")
    private ComDefine.EComDiagResult func_2F500D00() {
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        int funcInfo = ComDefine.COM_DIAG_HMI_NONE;

        funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
        ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

        //[実行中コマンド種別=$2F500D00]
        switch (funcInfo) {
            case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN:  //ScreenTestPattern
                //・[実施中HMI機能 = ScreenTestPattern]
                //    ・HMI機能停止処理実施
                stopHmi();
                //    ・PR応答設定で終了
                List<Byte> resData = new ArrayList<>();   //PR応答付加データ
                resData.clear();
                mComInfo.setSendCmdPr(resData);
                break;
            case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS:  //DisableUserInputs
            case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST:    //TouchScreenTest
            case ComDefine.COM_DIAG_HMI_NONE:                //NONE(実施機能なし)
            default:                                            //上記以外
                //・[実施中HMI機能 = DisableUserInputs]
                //・[実施中HMI機能 = TouchScreenTest]
                //・[実施中HMI機能 = NONE(実施機能なし)]
                //    ・NR(0x24)応答設定で終了
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_24);    //データ設定
                break;
        }

        return ComDefine.EComDiagResult.RESULT_OK;
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - Touch Screen Test($31 01 0321)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private ComDefine.EComDiagResult func_31010321() {
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        int funcInfo = ComDefine.COM_DIAG_HMI_NONE;
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_OK;

        funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
        ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

        //[実行中コマンド種別=$31010321]
        switch (funcInfo) {
            case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS:  //DisableUserInputs
                //・[実施中HMI機能 = DisableUserInputs]
                //    ・NR(0x22)応答設定で終了
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値
                break;
            case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN:  //ScreenTestPattern
            case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST:    //TouchScreenTest
            case ComDefine.COM_DIAG_HMI_NONE:                //NONE(実施機能なし)
            default:                                            //上記以外
                //・[実施中HMI機能情報 = ScreenTestPattern]
                //・[実施中HMI機能 = TouchScreenTest]
                //・[実施中HMI機能情報 = NONE(実施機能なし)]
                //    ・HMI機能停止処理実施
                stopHmi();

                //    ・TouchScreenTest結果情報更新：「NOT OK/Not pressed」
                ComResidentDataInfo.DiagTouchScreenTestResultInfo touchScreenTestResultInfo;    //TouchScreenTest結果情報
                touchScreenTestResultInfo = new ComResidentDataInfo.DiagTouchScreenTestResultInfo();
                touchScreenTestResultInfo.setLeftPointResult(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK);
                touchScreenTestResultInfo.setRightPointResult(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NOT_OK);
                mComResidentDataInfo.setDiagTouchScreenTestResultInfo(touchScreenTestResultInfo);

                //    ・DiagHMI表示(起動)
                //        startActivity
                //        ※DiagHMI一覧(TouchScreenTest)の内容を表示
                //        ※ボタンは数値(NOT OK / Not pressed)の状態で表示
                startDiagHmi(ComDefine.COM_DIAG_HMI_LAYOUT_KIND_TOUCH,
                        ComDefine.COM_DIAG_HMI_PICT_KIND_NONE);

                //    ・実施中HMI機能設定：TouchScreenTest
                mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST);

                //    ・TouchScreenTest監視タイマー開始(30秒)
                if (mTouchTestTimer != null) {
                    initTouchScreenTestTimer();
                }
                mTouchTestTimer = new Timer();
                TimerOutTask timeOutTask
                        = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_3); //タッチスクリーンテスト表示タイマタイムアウトタスク
                mTouchTestTimer.schedule(timeOutTask, ComDefine.COM_DIAG_TIME_30S);

                ret = ComDefine.EComDiagResult.RESULT_CONTINUE;   //戻り値(表示完了後に応答を返すため)
                break;
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Request Results - Touch Screen Test($31 03 0321)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private ComDefine.EComDiagResult func_31030321() {
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        int result = 0; //結果

        //LeftPoint結果取得
        Byte leftResult = mComResidentDataInfo.getDiagTouchScreenTestLeftPointResult();
        //RightPoint結果収録
        Byte rightResult = mComResidentDataInfo.getDiagTouchScreenTestRightPointResult();
        ComUtil.outputDebug("TouchScreenTest Result Left Point:" + leftResult + " Right Point:" + rightResult);

        //[実行中コマンド種別=$31030321]
        if ((leftResult.equals(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NONE))
                || (rightResult.equals(ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST_RESULT_NONE))) {
            //・[TouchScreenTest結果情報 = NONE(未実施)]
            //    ・NR(0x24)応答設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_24);    //データ設定
        } else {
            //・[TouchScreenTest結果情報 != NONE(未実施)]
            //     ・PR応答設定で終了
            //         付加データ設定：TouchScreenTest結果情報
            //                         (reserved領域は0固定設定)
            List<Byte> resData = new ArrayList<>();   //PR応答付加データ
            resData.clear();
            //PR応答データ設定
            //◇Diagコマンドフォーマット(付加データ)
            //要求：なし
            //応答：Result(1byte)
            //        bit0    Left point
            //        bit1    Right point
            //        bit2    (reserved)0固定
            //        bit3    (reserved)0固定
            //        bit4    (reserved)0固定
            //        bit5    (reserved)0固定
            //        bit6    (reserved)0固定
            //        bit7    (reserved)0固定
            //
            //        [範囲]
            //            0: NOT OK / Not pressed
            //            1: OK

            //bit0    Left point
            //bit1    Right point
            result = (leftResult | (rightResult << 1));

            resData.add((byte) result);

            mComInfo.setSendCmdPr(resData);
        }

        return ret;
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - Disable User Inputs($31 01 0302)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("SameReturnValue")
    private ComDefine.EComDiagResult func_31010302() {
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        int funcInfo = ComDefine.COM_DIAG_HMI_NONE;
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();

        funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
        ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

        //[実行中コマンド種別=$31010302]
        switch (funcInfo) {
            case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS:  //DisableUserInputs
                //・[実施中HMI機能 = DisableUserInputs]
                //    ・PR応答設定で終了
                mComInfo.setSendCmdPr(resData);
                break;

            case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN:  //ScreenTestPattern
            case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST:    //TouchScreenTest
            case ComDefine.COM_DIAG_HMI_NONE:                //NONE(実施機能なし)
            default:
                //・[実施中HMI機能 = ScreenTestPattern]
                //・[実施中HMI機能 = TouchScreenTest]
                //    ・[TouchScreenTest監視タイマー作動中]
                //        ・TouchScreenTest監視タイマー停止
                if (mTouchTestTimer != null) {
                    initTouchScreenTestTimer();
                }

                //    ・DiagHMI非表示(終了)
                //        Activityインスタンス.finish
                finishDiagHmi();

                //    ・実施中HMI機能設定：NONE
                mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_NONE);

                //・Popup表示→PopupService
                //    ・Popup表示情報(PopupReqInfo)設定
                //        ・RemoteViews views = new RemoteViews(
                //                  getPackageName(), R.layout.diaghmi_deterrence_operation.xml);
                //        //[不要]・views.setTextViewText(R.id.Title, "");
                //        //[不要]・views.setTextViewText(R.id.Message, "");
                //        ・setShowPriority:10                  //Priority:最高
                //        ・setRemovalType:REMOVAL_TYPE_REMAIN  //消去：なし
                //        ・setDisplayTime:0                    //表示時間:無制限
                //        ・setContent(views)
                //        ・setUserOperation(false)             //ユーザ操作:不可
                //        ・setDisplayPosition([Diag内部定義関数]getFullDisplayPosition(), true) //全画面表示
                RemoteViews views = new RemoteViews(UserInterface.getInstance().getPackageName(),
                        R.layout.diaghmi_deterrence_operation);
                ExtPopupReqInfo popupReqInfo = new ExtPopupReqInfo();
                popupReqInfo.setShowPriority(ComDefine.COM_DIAG_POPUP_SHOW_PRIORITY_10);
                popupReqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN);
                popupReqInfo.setDisplayTime(ComDefine.COM_DIAG_POPUP_DISPLAY_TIME_0S);
                popupReqInfo.setContent(views);
                popupReqInfo.setUserOperation(false);
                popupReqInfo.setDisplayPosition(getFullDisplayPosition(), true);

                //    ・Popup表示
                //        int PopupManager::show (ExtPopupReqInfo popupReqInfo,
                //                                ExtPopupNotificationListener mPopupServiceListener)
                try {
                    int ret = PopupManager.getInstance().show(popupReqInfo,
                            UserInterface.getInstance().mExtPopupNotificationListener);
                    ComUtil.outputDebug("PopupManager.show() Return ReceiptNumber:" + ret);
                    //        ・戻り値を表示中Popup情報->ReceiptNumberに設定
                    //          ※ReceiptNumberはPopup消去時に使用
                    mComResidentDataInfo.setDiagPopupInfoReceiptNumber(ret); //ReceiptNumber保持
                } catch (RemoteException e) {
                    e.printStackTrace();
                }

                //・実施中HMI機能情報設定：DisableUserInputs
                mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS);

                //・PR応答設定で終了
                mComInfo.setSendCmdPr(resData);

                break;
        }

        return ComDefine.EComDiagResult.RESULT_OK;
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Control - Video Input settings($2F 5100 03)
        @param           cmdInfo    Diag Command Information
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_2F510003(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //パラメータチェック
        //・[Request Prameter != 0x01(Rear Camera Video Input)]
        //    ・NR(0x31)設定で終了
        if (cmdInfo.mData.get(0) != DIAG_VIDEO_INPUT_SETTING_REAR) {
            //NR(0x31)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
            return;
        }

        //・要求Diagコマンド転送←→CameraService
        //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
        //                 .getDiagnostic().sendDiagCommand(byte[] command)
        //
        //    command：V-CPUから通知された要求Diagコマンドを設定
        //             (例)2F 51 00 03 zz
        //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
        //    ・NR(0x22)設定で終了
        //・応答Diagコマンド設定
        //    NormalRvcServiceInterfaceからの応答結果(res)を設定
        //    ※内容評価せずそのまま設定
        func_CameraDiagCmd(cmdInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Return Control - Video Input settings($2F 5100 00)
        @param           cmdInfo    Diag Command Information
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_2F510000(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$2F510000]
        //・要求Diagコマンド転送←→CameraService
        //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
        //                 .getDiagnostic().sendDiagCommand(byte[] command)
        //
        //    command：V-CPUから通知された要求Diagコマンドを設定
        //             (例)2F 51 00 00
        //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
        //    ・NR(0x22)設定で終了
        //・応答Diagコマンド設定
        //    NormalRvcServiceInterfaceからの応答結果(res)を設定
        //    ※内容評価せずそのまま設定
        func_CameraDiagCmd(cmdInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - AV Signal Detection($31 01 0312)
        @param           cmdInfo    Diag Command Information
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_31010312(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //パラメータチェック
        //・[Request Prameter != 0x04(Rear Camera-Video Test)]
        //    ・NR(0x31)設定で終了
        if (cmdInfo.mData.get(0) != DIAG_AV_SIGNAL_DETECT_REAR) {
            //NR(0x31)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
            return;
        }

        //・要求Diagコマンド転送←→CameraService
        //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
        //                 .getDiagnostic().sendDiagCommand(byte[] command)
        //
        //    command：V-CPUから通知された要求Diagコマンドを設定
        //             (例)31 01 03 12 zz
        //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
        //    ・NR(0x22)設定で終了
        //・応答Diagコマンド設定
        //    NormalRvcServiceInterfaceからの応答結果(res)を設定
        //    ※内容評価せずそのまま設定
        func_CameraDiagCmd(cmdInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Stop - AV Signal Detection($31 02 0312)
        @param           cmdInfo    Diag Command Information
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_31020312(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$31020312]
        //・要求Diagコマンド転送←→CameraService
        //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
        //                 .getDiagnostic().sendDiagCommand(byte[] command)
        //
        //    command：V-CPUから通知された要求Diagコマンドを設定
        //             (例)31 02 03 12
        //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
        //    ・NR(0x22)設定で終了
        //・応答Diagコマンド設定
        //    NormalRvcServiceInterfaceからの応答結果(res)を設定
        //    ※内容評価せずそのまま設定
        func_CameraDiagCmd(cmdInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Request Results - AV Signal Detection($31 03 0312)
        @param           cmdInfo    Diag Command Information
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_31030312(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$31030312]
        //・要求Diagコマンド転送←→CameraService
        //    byte[] res = NormalRvcServiceInterface.getCameraInterface()
        //                 .getDiagnostic().sendDiagCommand(byte[] command)
        //
        //    command：V-CPUから通知された要求Diagコマンドを設定
        //             (例)31 03 03 12
        //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
        //    ・NR(0x22)設定で終了
        //・応答Diagコマンド設定
        //    NormalRvcServiceInterfaceからの応答結果(res)を設定
        //    ※内容評価せずそのまま設定
        func_CameraDiagCmd(cmdInfo);
    }

    // -------------------------------------------------------------------------
    /*!
        Cameraコマンド共通送受信処理
        @param           cmdInfo    Diag Command Information
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_CameraDiagCmd(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //IF nullチェック
        if (mComResidentDataInfo.getNormalRvcServiceInterface() == null) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("CameraDiagInterface null");
            return;
        }

        //NormalRvcServiceInterfaceの引数byte型にパラメータを設定
        //コマンドID＋付加データ分の領域を生成
        byte[] reqData = new byte[cmdInfo.mId.size() + cmdInfo.mData.size()];
        @SuppressWarnings("UnusedAssignment") int i = 0;  //ループカウンタ
        //コマンドID設定
        for (i = 0; i < cmdInfo.mId.size(); i++) {
            reqData[i] = cmdInfo.mId.get(i);
        }
        //付加データ設定
        for (i = 0; i < cmdInfo.mData.size(); i++) {
            reqData[cmdInfo.mId.size() + i] = cmdInfo.mData.get(i);
        }

        //NormalRvcServiceInterface.getCameraInterface().getDiagnostic().sendDiagCommand(byte[] command)
        byte[] ansData;     //応答データ
        try {
            ComUtil.outputDebug("Request DiagCommand = ");
            ComUtil.outputDebugHexDump(reqData, reqData.length);
            //noinspection ConstantConditions
            ansData = mComResidentDataInfo.getNormalRvcServiceInterface()
                    .getCameraInterface().getDiagnostic().sendDiagCommand(reqData);
        } catch (RemoteException e) {
            e.printStackTrace();
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("Error sendDiagCommand() catch RemoteException");
            return;
        }

        //・[NormalRvcServiceInterfaceからの応答結果(res)のデータ長 == 0x00]
        //    ・NR(0x22)設定で終了
        if (ansData.length == 0) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("Error ansData length = " + ansData.length);
            return;
        } else {
            ComUtil.outputDebug("Answer DiagCommand = ");
            ComUtil.outputDebugHexDump(ansData, ansData.length);
        }

        //NormalRvcServiceInterfaceからの応答結果(res)に設定されている値をそのままV-CPUに返す
        List<Byte> resData;
        //byte[]からList<>へ変換
        resData = ComUtil.primitiveArrayToList(ansData);
        //nullチェック
        if (resData == null) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("Error resData primitiveArrayToList failed");
            return;
        }
        //Diag送信コマンド設定
        mComInfo.setSendCmdForce(resData);

    }

    // -------------------------------------------------------------------------
    /*!
        Read - Supplier Manufacturer ECUSoftware Part Number($22 F194)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_22f194() {
        int  retCode; //設定結果
        int  i;

        boolean result; //処理結果
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        //noinspection UnusedAssignment
        result = false;
        resData.clear();
        
        //・応答Diagコマンド設定
        PROCESSBLOCK: {
            String tempStr; //テンポラリ領域
            byte[] tempAscii;
            
            
            tempStr = getUpdatePkgVersionStr();
            if(tempStr.equals("")){
                // Error発生
                result = false;
                break PROCESSBLOCK;
            }

            tempAscii = tempStr.getBytes(StandardCharsets.US_ASCII);
            if (tempAscii.length >= 9) { 
                //NNN.NN.NN
                for( i=0; i < tempAscii.length; i++ ){
                    resData.add(tempAscii[i]);
                }
            } else {
                //設定データlength不足
                ComUtil.outputDebug("tempAscii error : ");
                ComUtil.outputDebugHexDump(tempAscii, tempAscii.length);
                result = false;
                break PROCESSBLOCK;
            }

            //Data[9]設定
            resData.add(DIAG_ASCII_SPACE_CODE); //0x20(ASCIIのスペース)埋め

            //Data[10]設定
            resData.add(DIAG_ASCII_SPACE_CODE); //0x20(ASCIIのスペース)埋め

            //結果設定
            result = true;
        }

        if (!result) {
            //変換不可等のエラー発生
            //NR(0x22)応答設定
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //PR応答データ設定
            mComInfo.setSendCmdPr(resData);
        }
    }

            
    // -------------------------------------------------------------------------
    /*!
        Read - Supplier Manufacturer ECUSoftware Version Number($22 F195)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_22f195() {
        byte[] value = new byte[UPDATE_PKG_VERSION_SIZE]; //取得情報
        int  retCode; //設定結果

        //初期化
        Arrays.fill(value, (byte) 0x00);

        //[実行中コマンド種別=$22F195]
        //・VehicleConfig取得(UPDATE_PKG_VERSION)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
        retCode = VehicleConfigManager.getInstance().getByteArray("UPDATE_PKG_VERSION", value);
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() return error");
            return;
        }
        ComUtil.outputDebug("value = ");
        ComUtil.outputDebugHexDump(value, value.length);

        if (value.length != UPDATE_PKG_VERSION_SIZE) {
            //    ・[取得サイズ != 8 byte]
            //       ・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() length not " + UPDATE_PKG_VERSION_SIZE + "Byte");
            return;
        }

        //・応答Diagコマンド設定
        //    Data[0]～[1]:取得したvalueのインデックス1～2の値
        //
        //    (詳細：value→PR応答設定方法)
        //      取得したvalueの内容は評価せずそのまま設定
        //      例) 以下の取得値valueの場合のPR応答(Data[0]～[1])の設定内容(Hex表記)
        //          取得値value:          xx 06 04 02 xx xx xx xx
        //          PR応答(Data[0]～[1])：06 04
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //Data[0]
        resData.add(value[1]);
        //Data[1]
        resData.add(value[2]);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - IdentificationCode($22 F1A0)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_22f1a0() {
        byte[] value = new byte[UPDATE_PKG_VERSION_SIZE]; //取得情報
        byte[] resByte = new byte[DIAG_22F1A0_RESPONCE_DATA_SIZE]; //応答データ格納領域
        int  retCode; //設定結果

        //初期化
        Arrays.fill(value, (byte) 0x00);
        Arrays.fill(resByte, (byte)0x00);

        //[実行中コマンド種別=$22F1A0]
        //・VehicleConfig取得(UPDATE_PKG_VERSION)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
        retCode = VehicleConfigManager.getInstance().getByteArray("UPDATE_PKG_VERSION", value);
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() return error");
            return;
        }
        ComUtil.outputDebug("value = ");
        ComUtil.outputDebugHexDump(value, value.length);

        if (value.length != UPDATE_PKG_VERSION_SIZE) {
            //    ・[取得サイズ != 8 byte]
            //       ・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getByteArray() length not " + UPDATE_PKG_VERSION_SIZE + "Byte");
            return;
        }

        boolean result; //処理結果
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        //noinspection UnusedAssignment
        result = false;
        resData.clear();

        //・応答Diagコマンド設定
        PROCESSBLOCK:
        {

            //    取得したvalueをPR応答に変換し応答を設定する。
            //    ・変換不可の場合:NR(0x22)応答設定
            //    ・その他:PR応答設定
            //        ・ECU Sw Number<ASCII (11Byte)>
            //            Data[40]～[47]:valueを変換した値
            //            Data[48]～[50]:0x20(ASCIIのスペース)埋め
            //        ・ECU Sw Version Number<HexDump (2Byte)>
            //            Data[51]～[52]:取得したvalueのインデックス1～2の値
            //            ※取得したvalueの内容は評価しない
            //        ・その他項目
            //            0x00埋め
            //   (詳細：value→PR応答設定方法)
            //      ・ECU Sw Number<ASCII (11Byte)>
            //        valueの配列インデックス1～3の値を10進数のASCII変換する。
            //        また、各値の間に固定で"."を挟む。
            //        終端3byteは0x20(ASCIIのスペース)で埋める。
            //        例) 以下の取得値valueの場合のPR応答(Data[40]～[50])の設定内容(Hex表記)
            //            取得値value:          xx 09 0A 10 xx xx xx xx
            //            PR応答(Data[40]～[50]): 30 39 2E 31 30 2E 31 36 20 20 20
            //                                    (0  9  .  1  0  .  1  6 スペース)
            //            ※取得値valueの値(1byte分)が10進数100以上(3桁以上)の場合は変換不可とする。
            //      ・ECU Sw Version Number<HexDump (2Byte)>
            //        取得したvalueの内容は評価せずそのまま設定
            //        例) 以下の取得値valueの場合のPR応答(Data[51]～[52])の設定内容(Hex表記)
            //            取得値value:          xx 06 04 02 xx xx xx xx
            //            PR応答(Data[51]～[52])：06 04

            //        ・ECU Sw Number<ASCII (11Byte)>
            //            Data[40]～[47]:valueを変換した値
            //            Data[48]～[50]:0x20(ASCIIのスペース)埋め
            String tempStr; //テンポラリ領域
            byte[] tempAscii;

            tempStr = getUpdatePkgVersionStr();
            if(tempStr.equals("")){
                // Error発生
                result = false;
                break PROCESSBLOCK;
            }
            
            tempAscii = tempStr.getBytes(StandardCharsets.US_ASCII);
            if (tempAscii.length >= 9) { 
                //NNN.NN.NN
                //Data[40]～[48]設定
                for(int i=0; i < tempAscii.length; i++ ){
                    resByte[40+i] = tempAscii[i];
                }
            } else {
                //設定データlength不足
                ComUtil.outputDebug("tempAscii error : ");
                ComUtil.outputDebugHexDump(tempAscii, tempAscii.length);
                result = false;
                break PROCESSBLOCK;
            }

            //Data[49]設定
            resByte[49] = DIAG_ASCII_SPACE_CODE; //0x20(ASCIIのスペース)埋め

            //Data[50]設定
            resByte[50] = DIAG_ASCII_SPACE_CODE; //0x20(ASCIIのスペース)埋め

            //        ・ECU Sw Version Number<HexDump (2Byte)>
            //            Data[51]～[52]:取得したvalueのインデックス1～2の値
            //            ※取得したvalueの内容は評価しない
            //Data[51]設定
            resByte[51] = value[1];

            //Data[52]設定
            resByte[52] = value[2];

            //結果設定
            result = true;
        }

        if (!result) {
            //変換不可等のエラー発生
            //NR(0x22)応答設定
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //PR応答データ設定
            int i; //ループカウンタ
            for (i = 0; i < resByte.length; i++) {
                resData.add(resByte[i]);
            }
            mComInfo.setSendCmdPr(resData);
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - SSN(Security Serial Number)($22FF01)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_22FF01() {
        //[実行中コマンド種別=$22FF01]
        boolean result = false; //処理結果
        InputStream input = null; //入力ストリーム
        byte[] setData = new byte[DIAG_SSN_READ_MAX_SIZE]; //応答設定データ
        int i = 0; //ループカウンタ

        PROCESSBLOCK:
        {
            //・ファイルオープン(InputStream new)
            //    ・[ファイルオープン失敗]
            //        ・NR(0x22)設定で終了
            File file = new File(DIAG_SECFILE_PATH);
            try {
                input = new FileInputStream(file);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                //オープン失敗
                ComUtil.outputDebug("Error new FileInputStream");
                result = false;
                break PROCESSBLOCK;
            }

            //・ファイルリード(read)
            //    ・[ファイルリード失敗]
            //        ・NR(0x22)設定で終了
            byte[] readBuff = new byte[DIAG_SSN_READ_MAX_SIZE];
            int ret = 0; //読み込みサイズ
            StringBuilder stringBuilder = new StringBuilder();

            try {
                while ((ret = input.read(readBuff, 0, DIAG_SSN_READ_MAX_SIZE)) != -1) {
                    //1Byte毎にStringBuilderへ設定
                    String string = new String(readBuff, 0, ret);
                    stringBuilder.append(string);
                }
            } catch (IOException e) {
                e.printStackTrace();
                //リードエラー
                ComUtil.outputDebug("file read error");
                result = false;
                break PROCESSBLOCK;
            }

            //・[取得データサイズ=0]
            //    ・NR(0x22)設定で終了
            if (stringBuilder.length() == 0) {
                ComUtil.outputDebug("error read size:" + stringBuilder.length());
                result = false;
                break PROCESSBLOCK;
            }

            //StringBuilderを文字列へ
            String ssnStr = stringBuilder.toString();
            ComUtil.outputDebug("serial_number(read) = " + ssnStr);

            //ASCII変換
            byte[] asciiSsn = ssnStr.getBytes(StandardCharsets.US_ASCII);
            ComUtil.outputDebug("serial_number(ASCII) = ");
            ComUtil.outputDebugHexDump(asciiSsn, asciiSsn.length);

            //設定データ生成
            Arrays.fill(setData, (byte)0x20);
            for (i = 0; i < asciiSsn.length && i < setData.length; i++) {
                setData[i] = asciiSsn[i];

            }

            //処理結果にtrueを設定
            result = true;
        }

        //終了処理
        if (input != null) {
            try {
                //クローズ処理
                input.close();
            } catch (IOException e) {
                //close失敗
                e.printStackTrace();
                ComUtil.outputDebug("file close error");
            }
        }

        //・応答Diagコマンド設定
        //    ファイルリードで取得した文字列をPR応答に変換し応答を設定する。
        //    ・変換不可の場合:NR(0x22)応答設定
        //    ・その他:PR応答設定
        //        Data[0]～Data[254]:取得した文字列をASCIIに変換した値を先頭から最大255Byte設定
        //                                    ※255Byte未満の場合は0x20(ASCIIのスペース)埋め
        //                                    ※256Byte以降のデータは破棄

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        //初期化
        resData.clear();

        if (!result) {
            //NR応答(0x22)
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //PR応答データ設定
            for (i = 0; i < setData.length; i++) {
                resData.add(setData[i]);
            }
            mComInfo.setSendCmdPr(resData);
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - SecurityKeyInstallStatus($22FF02)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_22FF02() {
        long keyInstSts = 0;   //SecurityKeyインストール状態

        //・SecurityKeyインストール状態取得←→KeyInstallDiagService
        //  KeyInstallDiagServiceManager.getInstance().getInstalledKeysStatus()
        try {
            keyInstSts = KeyInstallDiagServiceManager.getInstance().getInstalledKeysStatus();
            ComUtil.outputDebug("getInstalledKeysStatus : " + keyInstSts);
        } catch (RemoteException e) {
            e.printStackTrace();
            //Exception発生時はNR応答(0x22)
            ComUtil.outputDebug("getInstalledKeysStatus Error");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        Byte setData = 0x00; //設定データ

        if (keyInstSts == DIAG_KEY_INST_STATUS) {
            //    ・[戻り値=0]
            //        ・0x01(OK)設定
            setData = DIAG_RES_KEY_INST_STS_OK;
        } else {
            //    ・[戻り値=0以外]
            //        ・0x00(NG)設定
            setData = DIAG_RES_KEY_INST_STS_NG;
        }

        //・応答Diagコマンド設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //設定
        resData.add(setData);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Public Certificates - Regional Support($22 F111)
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2021/01/13      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_22F111() {
        byte byteRegion = 0;  // Region情報

        //FeatureSet取得(GeograpicalRegion)←→FeatureSetService
        try{
            int featureGeographicalRegion;
            featureGeographicalRegion = mComResidentDataInfo.getFeatureSetService().getIntFeature(FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());
            ComUtil.outputDebug("featureGeographicalRegion = " + featureGeographicalRegion);

            // 国コードを文字列に変換
            if( GeographicalRegion.values()[featureGeographicalRegion] == GeographicalRegion.CHINA ){
                byteRegion = 0x01;  // Chinaの場合
            } else {
                byteRegion = 0x04;  // ROWの場合
            }
        } catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            ComUtil.outputDebug("getFeatureSetService() error");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        
        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   // PR応答付加データ
        resData.clear();
        resData.add(byteRegion);
            
        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control: Start - Power Down($31 01 0303)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private void func_31010303() {
        //[実行中コマンド種別=$31010303]
        @SuppressWarnings("UnusedAssignment") //初期化の明示化
        int funcInfo = ComDefine.COM_DIAG_HMI_NONE;

        funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
        ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();

        switch (funcInfo) {
            case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS: //DisableUserInputs
                //・[実施中HMI機能 = DisableUserInputs]
                boolean ret; //戻り値
                int receiptNumber; //ReceiptNumber
                receiptNumber = mComResidentDataInfo.getDiagPopupInfoReceiptNumber();
                ComUtil.outputDebug("Now PopupManager.show() ReceiptNumber:" + receiptNumber);
                if (receiptNumber != ComDefine.COM_DIAG_INVALID_RECEIPT_NUM) {
                    //  ・Popup消去→PopupService
                    //      ・Popup消去
                    //        boolean cancel(int receiptNumber, boolean needReply)
                    //          ※receiptNumberはPopup表示時に保持している表示中Popup情報->ReceiptNumberを指定
                    //          ※needReply=false
                    try {
                        ret = PopupManager.getInstance().cancel(receiptNumber, false);
                        ComUtil.outputDebug("PopupManager.cancel() ReceiptNumber:" + receiptNumber + " result:" + ret);
                        //表示中Popup情報->ReceiptNumber→初期値
                        mComResidentDataInfo.setDiagPopupInfoReceiptNumber(ComDefine.COM_DIAG_INVALID_RECEIPT_NUM);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        ComUtil.outputDebug("PopupManager.cancel() failed");
                    }
                } else {
                    //ReceiptNumberが初期値
                    //既にPopup消去済み状態
                    ComUtil.outputDebug("Popup Not displayed");
                }
                //  ・実施中HMI機能情報設定：NONE
                mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_NONE);
                //  ・PR応答設定で終了
                mComInfo.setSendCmdPr(resData);
                break;

            case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN: //ScreenTestPattern
            case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST: //TouchScreenTest
            case ComDefine.COM_DIAG_HMI_NONE: //NONE(実施機能なし)
            default: //上記以外
                //・[実施中HMI機能 != DisableUserInputs]
                //    ・PR応答設定で終了
                mComInfo.setSendCmdPr(resData);
                break;
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - SoftwareInventory($22 2951)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_222951() {
        //[実行中コマンド種別=$222951]
        //・VehicleConfig取得(PROXI_APPS_PRESENCE/PNET_PROXI_APPS_PRESENT)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_APPS_PRESENCE" or key="PNET_PROXI_APPS_PRESENT", Byte& value)
        int result = checkAppsPresenceResultIsAbsent();
        if (result == DIAG_GETBYTE_ERR) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("APPS_PRESENCE getByte error");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            return;
        } else if (result == DIAG_GETBYTE_ABSENT) {
            //    ・[value = 0(Absent)]
            //       ・NR(0x31)設定で終了
            ComUtil.outputDebug("APPS_PRESENCE getByte value absent");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31); //データ設定
            return;
        }

        //・応答Diagコマンド設定
        //    PR応答固定設定(付加データ(100byte) All 0x00埋め)
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        byte[] value = new byte[DIAG_SOFTWAREINVENTORY_SIZE];

        //初期化
        resData.clear();
        Arrays.fill(value, (byte) 0x00);

        //設定
        //PR応答データ設定
        int i; //ループカウンタ
        for (i = 0; i < value.length; i++) {
            resData.add(value[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Stop - X65 MPFA Validate Routine($31 02 0307)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_31020307() {
        //[実行中コマンド種別=$31020307]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        boolean result = checkSdarsPresence();
        if (!result) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            return;
        }

        //・応答Diagコマンド設定
        //    PR応答固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Stop - X65 MPFA Select Routine($31 02 0309)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_31020309() {
        //[実行中コマンド種別=$31020309]
        //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
        boolean result = checkSdarsPresence();
        if (!result) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            //    ・[value = 0(Absent)]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("PROXI_SDARS_PRESENCE getByte failed");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            return;
        }

        //・応答Diagコマンド設定
        //    PR応答固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Automatic update status($22 FFA0)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private void func_22ffa0() {
        //[実行中コマンド種別=$22FFA0]
        //・VehicleConfig取得(AutoUpdateFlag)←→VehicleConfigManager
        //   VehicleConfigManager.getInstance().getByte(key="AUTO_UPDATE_FLAG", Byte& value)
        VCByte vcByte = new VCByte(); //取得情報
        int ret = VehicleConfigManager.getInstance().getByte("AUTO_UPDATE_FLAG", vcByte);
        ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                + " vcByte=" + vcByte.value);
        if (ret == VehicleConfigManager.ERR_FAILED) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("AutoUpdateFlag getByte failed");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            return;
        }

        //・応答Diagコマンド設定
        //  取得したvalueを加工やチェックなくPR応答に設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //設定
        resData.add(vcByte.value);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Write - Automatic update status($2E FFA0)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private void func_2effa0(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$2EFFA0]
        //・付加データ範囲チェック
        //  ・[付加データが0x00(DIAG_AUTO_UPDATE_FLAG_OFF)か0x01(DIAG_AUTO_UPDATE_FLAG_ON)以外の場合]
        //       ・NR(0x31)応答で終了
        if ((!cmdInfo.mData.get(0).equals(DIAG_AUTO_UPDATE_FLAG_OFF))
                && (!cmdInfo.mData.get(0).equals(DIAG_AUTO_UPDATE_FLAG_ON))) {
            //NR(0x31)送信
            ComUtil.outputDebug("AutomaticUpdateFlag Out of Range : " + cmdInfo.mData.get(0));
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
            return;
        }

        //・VehicleConfig設定(AutoUpdateFlag)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().setByte(Key="AUTO_UPDATE_FLAG", value=Diagコマンドにて通知された付加データ(加工なし))
        //    ・[戻り値=ERR_FAILED]
        //       ・NR(0x22)設定で終了
        int ret = VehicleConfigManager.getInstance().setByte("AUTO_UPDATE_FLAG", cmdInfo.mData.get(0));
        ComUtil.outputDebug("VehicleConfigManager::setByte() ret=" + ret
                + " vcByte=" + cmdInfo.mData.get(0));
        if (ret == VehicleConfigManager.ERR_FAILED) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("AutoUpdateFlag getByte failed");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            return;
        }

        //・応答Diagコマンド設定
        //  PR固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - Reset Parameter to Default($31 01 0301)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_31010301() {
        //[実行中コマンド種別=$31010301]
        //・応答Diagコマンド設定
        //    PR応答固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Return Cotrol - SDAR Station Selection($2F 500C 00)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    private void func_2f500c00() {
        //[実行中コマンド種別=$2F500C00]
        //・応答Diagコマンド設定
        //    PR応答固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        EOL Reset($111F)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    private void func_111f() {
        //[実行中コマンド種別=$111F]
        //・VehicleConfig設定(EOL_NON_RESET_FLAG)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().setByte(Key="EOL_NON_RESET_FLAG", value=0x01(Executed EOL Reset)固定)
        byte value = EXEC_EOL_RESET_VAL;
        int ret = VehicleConfigManager.getInstance().setByte("EOL_NON_RESET_FLAG", value);
        //noinspection deprecation
        if (ret == VehicleConfigManager.ERR_FAILED) {
            //    ・[戻り値=ERR_FAILED]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("setByte(EOL_NON_RESET_FLAG) failed");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22); //データ設定
            return;
        }
        ComUtil.outputDebug("setByte(EOL_NON_RESET_FLAG) value=" + value);

        //・応答Diagコマンド設定
        //  PR応答設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        resData.clear();
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - SSN(Security Serial Number)($222975)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_222975() {
        //[実行中コマンド種別=$222975]
        boolean result = false; //処理結果
        InputStream input = null; //入力ストリーム
        byte[] setData = new byte[DIAG_SSN_READ_MAX_SIZE]; //応答設定データ
        int i = 0; //ループカウンタ

        PROCESSBLOCK:
        {
            //・ファイルオープン(InputStream new)
            //    ・[ファイルオープン失敗]
            //        ・NR(0x22)設定で終了
            File file = new File(DIAG_SECFILE_PATH);
            try {
                input = new FileInputStream(file);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                //オープン失敗
                ComUtil.outputDebug("Error new FileInputStream");
                result = false;
                break PROCESSBLOCK;
            }

            //・ファイルリード(read)
            //    ・[ファイルリード失敗]
            //        ・NR(0x22)設定で終了
            byte[] readBuff = new byte[DIAG_SSN_READ_MAX_SIZE];
            int ret = 0; //読み込みサイズ
            StringBuilder stringBuilder = new StringBuilder();

            try {
                while ((ret = input.read(readBuff, 0, DIAG_SSN_READ_MAX_SIZE)) != -1) {
                    //1Byte毎にStringBuilderへ設定
                    String string = new String(readBuff, 0, ret);
                    stringBuilder.append(string);
                }
            } catch (IOException e) {
                e.printStackTrace();
                //リードエラー
                ComUtil.outputDebug("file read error");
                result = false;
                break PROCESSBLOCK;
            }

            //・[取得データサイズ=0]
            //    ・NR(0x22)設定で終了
            if (stringBuilder.length() == 0) {
                ComUtil.outputDebug("error read size:" + stringBuilder.length());
                result = false;
                break PROCESSBLOCK;
            }

            //StringBuilderを文字列へ
            String ssnStr = stringBuilder.toString();
            ComUtil.outputDebug("serial_number(read) = " + ssnStr);

            //ASCII変換
            byte[] asciiSsn = ssnStr.getBytes(StandardCharsets.US_ASCII);
            ComUtil.outputDebug("serial_number(ASCII) = ");
            ComUtil.outputDebugHexDump(asciiSsn, asciiSsn.length);

            //設定データ生成
            Arrays.fill(setData, (byte)0x20);
            for (i = 0; i < asciiSsn.length && i < setData.length; i++) {
                setData[i] = asciiSsn[i];

            }

            //処理結果にtrueを設定
            result = true;
        }

        //終了処理
        if (input != null) {
            try {
                //クローズ処理
                input.close();
            } catch (IOException e) {
                //close失敗
                e.printStackTrace();
                ComUtil.outputDebug("file close error");
            }
        }

        //・応答Diagコマンド設定
        //    ファイルリードで取得した文字列をPR応答に変換し応答を設定する。
        //    ・変換不可の場合:NR(0x22)応答設定
        //    ・その他:PR応答設定
        //        Data[0]～Data[254]:取得した文字列をASCIIに変換した値を先頭から最大255Byte設定
        //                                    ※255Byte未満の場合は0x20(ASCIIのスペース)埋め
        //                                    ※256Byte以降のデータは破棄

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        //初期化
        resData.clear();

        if (!result) {
            //NR応答(0x22)
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        } else {
            //PR応答データ設定
            for (i = 0; i < setData.length; i++) {
                resData.add(setData[i]);
            }
            mComInfo.setSendCmdPr(resData);
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - CSR Read($222965)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2020/xx/xx      J.Nakano
    */
    private void func_222965() {
        //[実行中コマンド種別=$222965]
        //・CSR取得←→ECUCertDiagServiceManager
        //    value = ECUCertDiagServiceManager.getInstance().exportCSR(CSRType.DER_BASE64)
        byte[] value = new byte[3];
        Arrays.fill(value, (byte) 0x00);
    
        try {
            value = ECUCertDiagServiceManager.getInstance().exportCSR(CSRType.DER_BASE64);
        } catch (RemoteException e) {
            //    ・[RemoteException発生]
            //       ・NR(0x22)設定で終了
            e.printStackTrace();
            ComUtil.outputDebug("exportCSR Error");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (value == null) {
            ComUtil.outputDebug("Error exportCSR() value = null");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        if (value.length == 0) {
            //    ・[取得値のサイズ = 0]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("Error exportCSR() value length = " + value.length);
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        ComUtil.outputDebug("CSR = ");
        ComUtil.outputDebugHexDump(value, value.length);

        //・応答Diagコマンド設定
        //    取得したvalueを加工やチェックなく先頭から最大2048byteをPR応答に設定。
        //    ※2048byteを超えるデータは捨ててよい。
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        resData.clear();

        int i; //ループカウンタ
        for (i = 0; ((i < value.length) && (i < DIAG_CSR_MAX_SIZE)); i++) {
            resData.add(value[i]);
        }

        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        タイムアウト
        @param            -
        @return            -
                        -
        @note            -
        @history        Date            Name            Note
                        2018/xx/xx      H.Kawabata
    */
    class TimerOutTask extends TimerTask {
        @SuppressWarnings("UnusedAssignment")
        int mTimerSeqNo = 0;    //タイマーシーケンスNo(複数のタイマー使用する場合に設定)

        //コンストラクタ
        @SuppressWarnings("unused")     //将来拡張用
        TimerOutTask(int segno) {
            mTimerSeqNo =    segno;
        }

        //タイムアウト処理
        public void run() {
            ComUtil.outputDebug("ERROR TIMEOUT SegNo:" + mTimerSeqNo);
            List<Byte> param2;      //マトリクス第二引数

            //初期化
            param2 = new ArrayList<>();
            param2.clear();

            //タイムアウト用マトリクス
            matrixFunc(ComMtxDefine.MtxEventCmdBaseMatrix.MTX_EVENT_ONTIMEOUT, mTimerSeqNo, param2);
        }
    }

    //HMI機能停止処理
    private void stopHmi() {
        @SuppressWarnings("UnusedAssignment")   //初期化の明示化
        int funcInfo = ComDefine.COM_DIAG_HMI_NONE;

        funcInfo = mComResidentDataInfo.getDiagHmiFuncInfo();
        ComUtil.outputDebug("DiagHmi Func Info:" + funcInfo);

        //【Diagコマンド受信時】
        switch (funcInfo) {
            case ComDefine.COM_DIAG_HMI_SCREENTESTPATTERN:  //ScreenTestPattern
            case ComDefine.COM_DIAG_HMI_TOUCHSCREENTEST:    //TouchScreenTest
                //・[実施中HMI機能 = ScreenTestPattern]
                //・[実施中HMI機能 = TouchScreenTest]
                //    ・[TouchScreenTest監視タイマー作動中]
                //        ・TouchScreenTest監視タイマー停止
                if (mTouchTestTimer != null) {
                    initTouchScreenTestTimer();
                }

                //    ・DiagHMI非表示(終了)
                //        Activityインスタンス.finish
                finishDiagHmi();

                //    ・実施中HMI機能設定：NONE
                mComResidentDataInfo.setDiagHmiFuncInfo(ComDefine.COM_DIAG_HMI_NONE);

                //※DisableUserInputs機能は終了しない(Popup非表示処理も行わない)
                //※TouchScreenTest結果情報は初期化しない
                break;

            case ComDefine.COM_DIAG_HMI_DISABLEUSERINPUTS:  //DisableUserInputs
            case ComDefine.COM_DIAG_HMI_NONE:                //NONE(実施機能なし)
            default:                                            //上記以外
                //NOP
                break;
        }
    }

    /**
     * DiagHmi開始.
     *
     * @param layout [in] layout
     * @param pict [in] pict
     * @see            "-"
     */
    private void startDiagHmi(int layout, int pict) {
        //画面消去
        if (DiagHmi.getInstance() != null) {
            ComUtil.outputDebug("[finish] DiagHMI");
            DiagHmi.getInstance().finish();
        }

        ComUtil.outputDebug("[start] DiagHMI layout:" + layout + " pict:" + pict);
        Intent intent = new Intent(UserInterface.getInstance(), DiagHmi.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("layout", layout);
        intent.putExtra("pict", pict);
        UserInterface.getInstance().startActivity(intent);
    }

    /**
     * DiagHmi終了.
     *
     * @see            "-"
     */
    private void finishDiagHmi() {
        //画面消去
        if (DiagHmi.getInstance() != null) {
            ComUtil.outputDebug("[finish] DiagHMI");
            DiagHmi.getInstance().finish();
        }
    }

    // -------------------------------------------------------------------------
    /*!
        全画面用Position取得
        @param            -
        @return            -
                        -
        @note            -
        @history        Date            Name            Note
                        2019/xx/xx      H.Kawabata
    */
    private Point getFullDisplayPosition() {
        Point p = new Point();
        int x = p.x;
        int y = p.y;
        return new Point(x, y);
    }

    // -------------------------------------------------------------------------
    /*! 
        Routine Control:Start - Write Security key($31 01 0324)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/04/15      Y.Maki          Security対応により追加
    */
    private void func_31010324() {
        
        //鍵書き込み開始
    	//本処理は行わず常にPR応答とする。 
    	//OemKeyManagerDiag.installKeys();
        //ComUtil.outputDebug("installKeys Start");
        
        //応答付加データ設定
        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);
    }

    // -------------------------------------------------------------------------
    /*! 
        Routine Control:Request Results -Write Security key($31 03 0324)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/04/15      Y.Maki          Security対応により追加
    */
    private void func_31030324() {
        long retKeyStatus = 1;    //C++でのint64_t型 鍵書き込みステータス
        
        //鍵書き込み状態取得
        try {
            retKeyStatus =KeyInstallDiagServiceManager.getInstance().getInstalledKeysStatus();
        } catch (RemoteException e) {
            e.printStackTrace();
            retKeyStatus = 0xFF; // 暫定エラー値
        }

        ComUtil.outputDebug("retKeyStatus = " + retKeyStatus);
        
        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        
        if (retKeyStatus == 0){
           // 取得結果が0の場合、OK(0x02)を設定
           resData.add((byte) 0x02);
        } else {
           // 取得結果が0以外の場合、NG(0x00)を設定
           resData.add((byte) 0x00);           
        }
        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }


    // -------------------------------------------------------------------------
    /*! 
        Routine Control:Start - MELCO SPECIAL($31 01 FFF1)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2019/04/15      Y.Maki          Security対応により追加
    */
    private ComDefine.EComDiagResult func_3101FFF1(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        byte reqParam = 0;                      //要求パラメータ
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_OK;   //戻り値
        
        //リクエスト種別取得
        reqParam = cmdInfo.mData.get(0);
        ComUtil.outputDebug("reqParam = " + reqParam);
        
        //このコマンドは何も実行せずPR応答を必ず返す。

        //Diagコマンド応答付加データ
        List<Byte> resInfo = new ArrayList<>();
        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);

        return ret;
    }
    

    // -------------------------------------------------------------------------
    /*! 
        Read - PartsNumber(Codep_SW_PN) ($22 F188)
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/03/16      K.Matsuo        PartsNumber対応により追加
    */
    public void func_22F188() {
        int i;
        int  retCode;                             //設定結果
        VCString vcString = new VCString();       //取得情報

        //Codep_SW_PNを取得する。
        //VehicleConfig取得(Codep_SW_PN)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getString("CODEP_SW_PN", vcString);
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        String tempPN = vcString.value;
        ComUtil.outputDebug("CODEP_SW_PN = " + tempPN);

        // 取得した文字列をASCII文字変換
        byte[] byteBufPN;
        byteBufPN = tempPN.getBytes(StandardCharsets.US_ASCII);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
            
        for ( i = 0; i < byteBufPN.length; i++) {
            resData.add((byte) byteBufPN[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    }

    // -------------------------------------------------------------------------
    /*! 
        Read - PartsNumber(Codep_ECU_PN) ($22 F187)
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/03/16      K.Matsuo        PartsNumber対応により追加
    */
    public void func_22F187() {
        int i;
        int  retCode;                             //設定結果
        VCString vcString = new VCString();       //取得情報

        //Codep_ECU_PNを取得する。
        //VehicleConfig取得(Codep_ECU_PN)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getString("CODEP_ECU_PN", vcString);
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        String tempPN = vcString.value;
        ComUtil.outputDebug("CODEP_ECU_PN = " + tempPN);

        // 取得した文字列をASCII文字変換
        byte[] byteBufPN;
        byteBufPN = tempPN.getBytes(StandardCharsets.US_ASCII);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
            
        for ( i = 0; i < byteBufPN.length; i++) {
            resData.add((byte) byteBufPN[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    }

    // -------------------------------------------------------------------------
    /*! 
        Read - PartsNumber(EBOM_ECU_PN) ($22 F132)
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/03/16      K.Matsuo        PartsNumber対応により追加
    */
    public void func_22F132() {
        int i;
        int  retCode;                             //設定結果
        VCString vcString = new VCString();       //取得情報

        //EBOM_ECU_PNを取得する。
        //VehicleConfig取得(EBOM_ECU_PN)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getString("EBOM_ECU_PN", vcString);
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        String tempPN = vcString.value;
        ComUtil.outputDebug("EBOM_ECU_PN = " + tempPN);
        
        // 取得した文字列をASCII文字変換
        byte[] byteBufPN;
        byteBufPN = tempPN.getBytes(StandardCharsets.US_ASCII);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
            
        for ( i = 0; i < byteBufPN.length; i++) {
            resData.add((byte) byteBufPN[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    }

    // -------------------------------------------------------------------------
    /*! 
        Read - PartsNumber(EBOM_SW_PN) ($22 F122)
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/03/16      K.Matsuo        PartsNumber対応により追加
    */
    public void func_22F122() {
        int i;
        int  retCode;                             //設定結果
        VCString vcString = new VCString();       //取得情報

        //EBOM_SW_PNを取得する。
        //VehicleConfig取得(EBOM_SW_PN)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getString("EBOM_SW_PN", vcString);
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        String tempPN = vcString.value;
        ComUtil.outputDebug("EBOM_SW_PN = " + tempPN);
        
        // 取得した文字列をASCII文字変換
        byte[] byteBufPN;
        byteBufPN = tempPN.getBytes(StandardCharsets.US_ASCII);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
            
        for ( i = 0; i < byteBufPN.length; i++) {
            resData.add((byte) byteBufPN[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    }


    // -------------------------------------------------------------------------
    /*! 
        Read - Software Change Level SCL/Part Change Level PCL/Sales Code Configuration ($22 280B)
        @param            -
        @return           -
        @note            -
        @history        Date            Name            Note
                        2020/06/09      K.Matsuo        M-CPUではSCL(SoftwareChangeLevel)のみ取得する。
    */
    public void func_22280B() {
        boolean result = false; //処理結果
        String tempStr = ""; //テンポラリ領域
        byte[] tempAscii;

        PROCESSBLOCK: {
            tempStr = getUpdatePkgVersionStr();
            if(tempStr.equals("")){
                // Error発生
                result = false;
                break PROCESSBLOCK;
            }

            if (tempStr.length() < 3) { 
                //設定データlength不足
                ComUtil.outputDebug("tempStr error : " + tempStr);
                result = false;
                break PROCESSBLOCK;
            }
            
            result = true;
        }
    
        if (result) {
            // 文字列をASCIIに変換
            tempAscii = tempStr.getBytes(StandardCharsets.US_ASCII);

            //応答付加データ設定
            List<Byte> resData = new ArrayList<>();   //PR応答付加データ
            resData.clear();
 
            resData.add(tempAscii[0]); //Data[0]
            resData.add(tempAscii[1]); //Data[1]
            resData.add(tempAscii[2]); //Data[2]
             
            //PR応答データ設定
            mComInfo.setSendCmdPr(resData);
        } else {
            //変換不可等のエラー発生
            //NR(0x22)応答設定
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
        }
    }

    // -------------------------------------------------------------------------
    /*!
        Read - In Motion Menu Control($22 500B)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2020/06/24      K.Matsuo
    */
    private void func_22500b() {
        //[実行中コマンド種別=$2F500B00]
        boolean isDisableEnable = false;
        byte    resDisableEnable = DIAG_PARK_MENU_OPTION_ENABLE;   // 初期値はMenu有効

        if(!checkNavPresence()){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("NAV_PRESENCE = Absent");
            return;
        }

        if (DDControlDiagnosticManager.getInstance() != null) {
            try {
                // DDControlから現在のEnable/Disable設定値を取得する
                isDisableEnable = DDControlDiagnosticManager.getInstance().isDdControlEnabled();
            } catch (RemoteException e) {
                e.printStackTrace();
                //NR(0x22)送信
                ComUtil.outputDebug("DDControlDiagnosticManager exception");
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            }
        } else {
            //NR(0x22)送信
            ComUtil.outputDebug("DDControlDiagnosticManager = NULL");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        
        // 取得値を戻り値に変換
        //   戻り値=Enable(走行操作制限あり)の場合 応答値=DIAG_PARK_MENU_OPTION_DISABLE (Menu無効)
        //   戻り値=Disable(走行操作制限なし)の場合 応答値=DIAG_PARK_MENU_OPTION_ENABLE (Menu有効)
        if(isDisableEnable){
            resDisableEnable = DIAG_PARK_MENU_OPTION_DISABLE;
        }

        //・応答Diagコマンド設定
        //    PR応答固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        resData.add(resDisableEnable);
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control: Cotrol - In Motion Menu Control($2F 500B 03)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2020/06/24      K.Matsuo
    */
    private void func_2f500b03(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$2F500B03]
        
        byte controlOption = 0x00;
        controlOption = cmdInfo.mData.get(0);

        if(!checkNavPresence()){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("NAV_PRESENCE = Absent");
            return;
        }

        if (DDControlDiagnosticManager.getInstance() != null) {
            try {
                if( controlOption == DIAG_PARK_MENU_OPTION_DISABLE ){
                    // Menu = disabled 設定の場合、走行操作制限 = enableとする。
                    DDControlDiagnosticManager.getInstance().enable();
                } else if( controlOption == DIAG_PARK_MENU_OPTION_ENABLE ){
                    // Menu = enabled 設定の場合、走行操作制限 = disableとする。
                    DDControlDiagnosticManager.getInstance().disable();
                } else {
                    // 想定外 NR(0x31)送信
                    ComUtil.outputDebug("In Motion Menu Control Out of Range : " + controlOption);
                    mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
                    return;
                }
            } catch (RemoteException e) {
                e.printStackTrace();
                //NR(0x22)送信
                ComUtil.outputDebug("DDControlDiagnosticManager exception");
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            }
        } else {
            //NR(0x22)送信
            ComUtil.outputDebug("DDControlDiagnosticManager = NULL");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        
        }
        
        //・応答Diagコマンド設定
        //    PR応答固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();
        // Parameter設定
        resData.add(controlOption);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        IO-Control:Return Cotrol - In Motion Menu Control($2F 500B 00)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2020/06/24      K.Matsuo
    */
    private void func_2f500b00() {
        //[実行中コマンド種別=$2F500B00]
        //・応答Diagコマンド設定
    
        if(!checkNavPresence()){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("NAV_PRESENCE = Absent");
            return;
        }

        // enable(走行操作制限有効)固定コール
        if (DDControlDiagnosticManager.getInstance() != null) {
            try {
                DDControlDiagnosticManager.getInstance().enable();
            } catch (RemoteException e) {
                e.printStackTrace();
                //NR(0x22)送信
                ComUtil.outputDebug("DDControlDiagnosticManager exception");
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            }
        } else {
            //NR(0x22)送信
            ComUtil.outputDebug("DDControlDiagnosticManager = NULL");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        
        }
  
        //    PR応答固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Session to Default - In Motion Menu Control($500B)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2020/11/10      K.Matsuo        DefaultSessionに戻る時にdisable()をコールする処理
    */
    private void func_session_500b() {
    
        if(!checkNavPresence()){
            // Navが無効のため実行不要。エラーではないのでログは出さない
            return;
        }

        // 現在の値を取得し、Enableの場合、Disableを設定する。
        if (DDControlDiagnosticManager.getInstance() != null) {
            try {
                boolean isDisableEnable = true;
                isDisableEnable = DDControlDiagnosticManager.getInstance().isDdControlEnabled();
                if(!isDisableEnable){
                    // Disable(走行操作制限無効)のため、Enable(走行操作制限有効)をコールする。
                    DDControlDiagnosticManager.getInstance().enable();
                }
            } catch (RemoteException e) {
                e.printStackTrace();
                ComUtil.outputDebug("DDControlDiagnosticManager exception");
                return;
            }
        } else {
            // ComUtil.outputDebug("DDControlDiagnosticManager = NULL");
            return;
        
        }
  
    }

    // -------------------------------------------------------------------------
    /*!
        Read - ECU Current Internal Settings(22280C)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2020/10/20      K.Matsuo        M-CPUとしては、"12/24 Time Selection"のみV-CPUへ返す。
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_22280c() {
        int j = 0; //ループカウンタ
        List<SettingsListItem> settingList = new ArrayList<SettingsListItem>(); // SystemSettingsからの言語情報
        byte[] resultByte = new byte[3]; //byteデータ
        int num = 0; // テーブル数
        int timeFormat = 0;

        //初期化
        Arrays.fill(resultByte,(byte)0x00);


        //SystemSettingServiceから時間設定情報を取得する。
        try{
            timeFormat = mComResidentDataInfo.getSystemSettingServiceInterface().getStatus(SysInterfaceConstant.Kind.FORMAT_12_24);
            ComUtil.outputDebug("hourSetting(get from Function) = " + timeFormat );

        } catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            //NR(0x22)送信
            ComUtil.outputDebug("getStatus(FORMAT_12_24) error");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        
        //応答付加データ設定
        if( timeFormat == 0x00 ){
            // 12時間表記
            resultByte[0] = 0x00;
        } else {
            // 24時間表記
            resultByte[0] = 0x40;
        }
    
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        resData.clear();
        
        for(j = 0; j < 3; j++){
            resData.add(resultByte[j]);
        }
       
        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
    }

    // -------------------------------------------------------------------------
    /*!
        Write - ECU Current Internal Settings(2E280C)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2020/10/20      K.Matsuo        M-CPUとしては、"12/24 Time Selection"のみ処理する
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_2e280c(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        int timeFormat = 0;

        //パラメータ設定(bit6 12/24 Time Selectionのみbitを残す)
        timeFormat = cmdInfo.mData.get(0) & 0x40;

        //SystemSettingServiceから時間設定情報を取得する。
        try{
            
            mComResidentDataInfo.getSystemSettingServiceInterface().setStatus(SysInterfaceConstant.Kind.FORMAT_12_24, timeFormat);
        } catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            //NR(0x22)送信
            ComUtil.outputDebug("setStatus(FORMAT_12_24) error");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        
        //・応答Diagコマンド設定
        //  PR固定設定
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ

        //初期化
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Navigation SW release($22 2A02)
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2020/10/28      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_222A02() {
        String naviSwVersion = "";
        String tmpSwVersion = "";
        
        if(!checkNavPresence()){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("NAV_PRESENCE = Absent");
            return;
        }

        INavInfoService naviInfoService = mComResidentDataInfo.getNaviInfoService();
        if(naviInfoService == null){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("naviInfoService = null");
            return;
        }
        
        // NaviSWVersionを取得する
        try {
            naviSwVersion =  naviInfoService.getNavAppVersion();
        } catch (RemoteException e) {
            //  ・[NaviAppVersion取得失敗]
            //    ・NR(0x22)設定で終了
            e.printStackTrace();
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getNavAppVersion() error");
            return;
        }
        
        tmpSwVersion = String.format("%-20s", naviSwVersion);
        ComUtil.outputDebug("naviSwVersion[" + naviSwVersion + "], tmpSwVersion[" + tmpSwVersion + "]" );
        
        // 取得した文字列をASCII文字変換
        byte[] byteBuf;
        byteBuf = tmpSwVersion.getBytes(StandardCharsets.US_ASCII);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
            
        for (int i = 0; i < byteBuf.length; i++) {
            resData.add((byte) byteBuf[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Navigation MAP version($22 2A03)
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2020/10/28      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_222A03() {
        String naviDbVersion = "";
        String tmpDbVersion = "";

        if(!checkNavPresence()){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("NAV_PRESENCE = Absent");
            return;
        }

        INavInfoService naviInfoService = mComResidentDataInfo.getNaviInfoService();
        if(naviInfoService == null){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("naviInfoService = null");
            return;
        }
        
        // NaviSWVersionを取得する
        try {
            naviDbVersion =  naviInfoService.getMapDBVersion();
        } catch (RemoteException e) {
            //  ・[NaviDBVersion取得失敗]
            //    ・NR(0x22)設定で終了
            e.printStackTrace();
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getNavAppVersion() error");
            return;
        }

        tmpDbVersion = String.format("%-40s", naviDbVersion);
        ComUtil.outputDebug("naviDbVersion[" + naviDbVersion + "], tmpDbVersion[" + tmpDbVersion + "]" );
        
        // 取得した文字列をASCII文字変換
        byte[] byteBuf;
        byteBuf = tmpDbVersion.getBytes(StandardCharsets.US_ASCII);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
            
        for (int i = 0; i < byteBuf.length; i++) {
            resData.add((byte) byteBuf[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    
    
    }

    // -------------------------------------------------------------------------
    /*!
        Read - Navigation MAP version($22 FF21)
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2021/12/14      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_22FF21() {
        String naviDbVersion = "";
        
        INavInfoService naviInfoService = mComResidentDataInfo.getNaviInfoService();
        if(naviInfoService == null){
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("naviInfoService = null");
            return;
        }
        
        // NaviMapVersionを取得する
        try {
            naviDbVersion =  naviInfoService.getMapDBVersion();
        } catch (RemoteException e) {
            //  ・[NaviDBVersion取得失敗]
            //    ・NR(0x22)設定で終了
            e.printStackTrace();
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getMapDBVersion() error");
            return;
        }
        
        if((naviDbVersion.equals("")) || (naviDbVersion == null)){
            //  ・[NaviDBVersion取得失敗]
            //    ・NR(0x22)設定で終了
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            ComUtil.outputDebug("getMapDBVersion() empty or null");
            return;
        }

        ComUtil.outputDebug("naviDbVersion[" + naviDbVersion + "]" );
        
        // 取得した文字列をASCII文字変換
        byte[] byteBuf;
        byteBuf = naviDbVersion.getBytes(StandardCharsets.US_ASCII);

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
            
        for (int i = 0; i < byteBuf.length; i++) {
            resData.add((byte) byteBuf[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    
    
    }

    // -------------------------------------------------------------------------
    /*!
        Read - SCOMO - ID1($22 F1B9)
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2020/12/18      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_22F1B9() {
        String strRes      = "";                  // 戻り値生成文字列
        String strCanArchi = "";                  // CAN_ARCHI文字列
        String strCountry  = "";                  // 国文字列
    
        int  retCode     = 0;                     //設定結果
        int  i           = 0;                     //ループカウンタ
        VCByte vcByte = new VCByte();             //取得情報

        //VehicleConfig取得(CountryCode)←→VehicleConfigManager
        retCode = VehicleConfigManager.getInstance().getByte("CAN_ARCHI", vcByte);
        //noinspection deprecation,deprecation
        if (VehicleConfigManager.ERR_FAILED == retCode) {
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        ComUtil.outputDebug("CAN_ARCHI = " + vcByte.value);

        // CAN_ARCHIを文字列に変換
        switch(vcByte.value){
            case 0x00:    // AtlLo
                strCanArchi = "ATLLO";
                break;
            case 0x01:    // AtlMi
                strCanArchi = "ATLMI";
                break;
            case 0x02:    // AtlHi
                strCanArchi = "ATLHI";
                break;
            case 0x03:    // Pnet
                strCanArchi = "PNET";
                break;
            default:      // 上記以外
                //NR(0x22)送信
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
        }
        
        //FeatureSet取得(GeograpicalRegion)←→FeatureSetService
        try{
            int featureGeographicalRegion;
            featureGeographicalRegion = mComResidentDataInfo.getFeatureSetService().getIntFeature(FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());
            ComUtil.outputDebug("featureGeographicalRegion = " + featureGeographicalRegion);

            // 国コードを文字列に変換
            if( GeographicalRegion.values()[featureGeographicalRegion] == GeographicalRegion.CHINA ){
                strCountry = "CHINA";
            } else {
                strCountry = "ROW";
            }
        } catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            ComUtil.outputDebug("getFeatureSetService() error");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        
        // PR応答用文字列を作成
        strRes = String.format("R1L%s%s", strCanArchi, strCountry);
        
        // ASCII変換
        byte[] asciiRes = strRes.getBytes(StandardCharsets.US_ASCII);
        
        //設定データ生成
        byte[] setData = new byte[33];     // 応答設定データ
        Arrays.fill(setData, (byte)0x2A);  // "*"で初期化
        for(i = 0; i < asciiRes.length && i < setData.length; i++) {
            setData[i] = asciiRes[i];
        }
        

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   // PR応答付加データ
        resData.clear();
            
        for (i = 0; i < setData.length; i++) {
            resData.add((byte) setData[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    
    
    }
    
    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - Clear Key Sense Pin($31 01 030A)
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2021/03/25      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private ComDefine.EComDiagResult func_3101030A() {
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_CONTINUE;   //戻り値
        
        // VSMのコールバック登録
        UserInterface.getInstance().startVsmNotifyStatusCallback();
        
        // VSMをコールする。
        try {
            mComResidentDataInfo.getVsmServiceInterface().setStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_RESET_PIN, 1);
        } catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            ComUtil.outputDebug("VSM setStatus() error");
            //NR応答
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            //コマンド終了処理
            ret = ComDefine.EComDiagResult.RESULT_OK;
        }
        
        return ret;
    
    }
    
    // -------------------------------------------------------------------------
    /*!
        Routine Control:Start - Clear Key Sense Pin($31 01 030A) 応答データ設定
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2021/03/25      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_3101030A_Res() {

        // VSMのコールバック解除
        UserInterface.getInstance().finishVsmNotifyStatusCallback();

        int value = mComDataInfo.getVsmNotifyStatus();
        if( value == 0 ){
            // falseのためNR応答する。
            ComUtil.outputDebug("notifyStatus() returns Zero.");
            //NR(0x22)送信
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            //コマンド終了処理
            func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //送信開始
            return;
        }
        
        //Diagコマンド応答付加データ
        List<Byte> resInfo = new ArrayList<>();
        //PR応答設定
        mComInfo.setSendCmdPr(resInfo);
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理

        return;
    }
    
    
    // -------------------------------------------------------------------------
    /*!
        Write - ImportCertificates($2E2969)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2021/06/03      K.Matsuo
    */
    private void func_2E2969(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$2E2969]
        //・Certificate設定←→ECUCertDiagServiceManager
        //    value = ECUCertDiagServiceManager.getInstance().importCertificate()
        byte[] cert = new byte[cmdInfo.mData.size()];   //CertificateData
        DetailErrorCode ecuCertResult;
        
        //CertificateData設定値取得
        for (int i = 0; i < cmdInfo.mData.size(); i++) {
            cert[i] = cmdInfo.mData.get(i);
        }
        
        //渡されたデータをログ出力（渡ってきたデータはCPU間通信ログで見れるためリリース時はコメントアウトすること）
        //ComUtil.outputDebugHexDump(cert, cert.length);

        try {
            ecuCertResult = ECUCertDiagServiceManager.getInstance().importCertificate(cert);
        } catch (RemoteException e) {
            //    ・[RemoteException発生]
            //       ・NR(0x22)設定で終了
            e.printStackTrace();
            ComUtil.outputDebug("importCertificate Error");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (ecuCertResult != DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS) {
            ComUtil.outputDebug("Error importCertificate() result = " + ecuCertResult );
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();    //PR応答付加データ
        resData.clear();

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }


    // -------------------------------------------------------------------------
    /*!
        Read - ECU Identity X.509 Certificate  ($22F1B6)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2021/06/03      K.Matsuo
    */
    private void func_22F1B6() {
        //[実行中コマンド種別=$22F1B6]
        //・Certificate取得←→ECUCertDiagServiceManager
        //    value = ECUCertDiagServiceManager.getInstance().exportCertificate()
        byte[] value;
    
        try {
            value = ECUCertDiagServiceManager.getInstance().exportCertificate();
        } catch (RemoteException e) {
            //    ・[RemoteException発生]
            //       ・NR(0x22)設定で終了
            e.printStackTrace();
            ComUtil.outputDebug("exportCertificate Error");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        if (value == null) {
            ComUtil.outputDebug("Error exportCertificate() value = null");
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        if (value.length == 0) {
            //    ・[取得値のサイズ = 0]
            //       ・NR(0x22)設定で終了
            ComUtil.outputDebug("Error exportCertificate() value length = " + value.length);
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        ComUtil.outputDebug("Certificate = ");
        ComUtil.outputDebugHexDump(value, value.length);

        //・応答Diagコマンド設定
        //    取得したvalueを加工やチェックなく先頭から最大4092byteをPR応答に設定。
        //    ※4092byteを超えるデータは捨ててよい。
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        resData.clear();

        int i; //ループカウンタ
        for (i = 0; ((i < value.length) && (i < DIAG_CERTIFICATE_MAX_SIZE)); i++) {
            resData.add(value[i]);
        }

        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Read - A/B Sync information($22 FFA1)
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2021/10/19      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private ComDefine.EComDiagResult func_22FFA1() {
        ComDefine.EComDiagResult ret = ComDefine.EComDiagResult.RESULT_CONTINUE;   //戻り値

        List<Byte> resInfo = new ArrayList<>();     //Diagコマンド応答付加データ

        if(mComResidentDataInfo.getUpdateStatusService() == null){
            //FOTAと未接続のためNR応答
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            //コマンド終了処理
            ret = ComDefine.EComDiagResult.RESULT_OK;
            return ret;
        }

        // FOTAをコールする。
        try {
            mComResidentDataInfo.getUpdateStatusService().requestResult();
        }  catch (RemoteException e) {
            // 取得失敗
            e.printStackTrace();
            ComUtil.outputDebug("FOTA requestResult() error");
            //NR応答
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            //コマンド終了処理
            ret = ComDefine.EComDiagResult.RESULT_OK;
            return ret;
        }
        
        //応答待ちタイマー開始(15秒)
        TimerOutTask timeOutTaskAns
                = new TimerOutTask(ComDefine.COM_DIAG_TIMER_SEQNO_1); //応答タイムアウトタスク

        mAnsTimer.schedule(timeOutTaskAns, ComDefine.COM_DIAG_TIME_15S);
        
        return ret;

    }
    
    // -------------------------------------------------------------------------
    /*!
        Read - A/B Sync information($22 FFA1) 応答データ設定
        @param            -
        @return           -
        @note             -
        @history        Date            Name            Note
                        2021/10/19      K.Matsuo        
    */
    @SuppressWarnings("UnusedAssignment")       //変数の初期化の明示化
    private void func_22FFA1_Res() {
        byte type = mComDataInfo.getFotaOnResult();
        
        //Diagコマンド応答付加データ
        List<Byte> resData = new ArrayList<>(); //PR応答付加データ
        resData.clear();

        //PR応答設定
        resData.add(type);
        mComInfo.setSendCmdPr(resData);
        func_DiagCmdFinish(ComDefine.EComDiagResult.RESULT_OK); //コマンド終了処理

        return;
    }
    

    // -------------------------------------------------------------------------
    /*!
        Read - Startup Animation Selection ($22 7000)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2022/01/11      K.Matsuo
    */
    @SuppressWarnings("UnusedAssignment")
    private void func_227000() {
        //[実行中コマンド種別=$227000]
        int retCode; //戻り値
        VCInt vcInt = new VCInt(); //取得情報
        int startupAnimeSelection = 0;
        //・VehicleConfig取得(Startup Animation Selection)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getInt(key="STARTUP_ANIMATION_SELECTION")
        retCode = VehicleConfigManager.getInstance().getInt("STARTUP_ANIMATION_SELECTION", vcInt);
        ComUtil.outputDebug("getInt(STARTUP_ANIMATION_SELECTION) result:" + retCode + " value:" + vcInt.value);
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //  ・[戻り値=ERR_FAILED]
            //     ・NR(0x22)設定で終了
            ComUtil.outputDebug("Error getInt(STARTUP_ANIMATION_SELECTION) result:" + retCode);
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }

        startupAnimeSelection = vcInt.value;

        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();
        //・応答Diagコマンド設定
        //  以下をPR応答に設定する(Intの下位2byteのみ使用する。)
        //  ・Data[0] : startupAnimeSelection(上位Byte)
        //  ・Data[1] : startupAnimeSelection(下位Byte)
        resData.add((byte) (startupAnimeSelection >> 8));
        resData.add((byte) startupAnimeSelection);

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    }

    // -------------------------------------------------------------------------
    /*!
        Write - Startup Animation Selection ($2E 7000)
        @param            -
        @return            -
        @note            -
        @history        Date            Name            Note
                        2022/01/11      K.Matsuo
    */
    @SuppressWarnings({"UnusedAssignment", "deprecation"})
    private void func_2E7000(ComDiagCmdInfo.DiagCmdInfo cmdInfo) {
        //[実行中コマンド種別=$2E7000]
        int retCode; //戻り値
        int startupAnimeSelection = 0; //要求付加パラメータ(Startup Animation Selectionn)
        
        //要求付加パラメータ(Startup Animation Selection)取得
        startupAnimeSelection = ((cmdInfo.mData.get(0) << 8) & 0xFF00) + (cmdInfo.mData.get(1) & 0xFF);
        ComUtil.outputDebug("data[0]:" + cmdInfo.mData.get(0) + ", data[1]:" + cmdInfo.mData.get(1));
        ComUtil.outputDebug("startupAnimeSelectione:" + startupAnimeSelection);
        
        // パラメータチェック：有効値(0x00-0x02)以外はNR(0x31)応答とする。
        if( startupAnimeSelection > ComScreenFunction.STARTUP_ANIM_SEL_ABARTH_ANIM ){
            //・NR(0x31)応答
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_31);    //データ設定
            return;
        }
            
        //・VehicleConfig設定(Startup Animation Selection)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().setInt(key="STARTUP_ANIMATION_SELECTION")
        retCode = VehicleConfigManager.getInstance().setInt("STARTUP_ANIMATION_SELECTION", startupAnimeSelection);
        ComUtil.outputDebug("setInt(STARTUP_ANIMATION_SELECTION) result:" + retCode);
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            //  ・[戻り値=ERR_FAILED]
            //     ・NR(0x22)設定で終了
            ComUtil.outputDebug("Error setInt(STARTUP_ANIMATION_SELECTION) result:" + retCode);
            mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
            return;
        }
        
        if(startupAnimeSelection == ComScreenFunction.STARTUP_ANIM_SEL_FIAT_LATAM){
            //FiatLatamの場合、SplashScreen/StartupAnimation更新
            boolean updateResult = false;
            int displayResolution = ComResidentDataInfo.getInstance().getDiagScreenInfoForSize(); //画面情報->画面サイズ
            //・[画面情報->画面サイズ != -1(未取得)]
            if (displayResolution != ComDefine.COM_SCREENSIZE_DEFAULT) {
                PROCESSBLOCK: {
                    //　・Screen更新処理実施(CRC Check無, SplashScreen)
                    updateResult = ComScreenFunction.getInstance().requestScreenUpdate(
                            false, ComDefine.COM_DIAG_SCREEN_KIND_SS);
                    ComUtil.outputDebug("requestScreenUpdate(SplashScreen) result : " + updateResult);
                    if(!updateResult){
                        break PROCESSBLOCK;
                    }
                    
                    //　・Screen更新処理実施(CRC Check無, StartupAnimation)
                    updateResult = ComScreenFunction.getInstance().requestScreenUpdate(
                            false, ComDefine.COM_DIAG_SCREEN_KIND_SA);
                    ComUtil.outputDebug("requestScreenUpdate(StartupAnimation) result : " + updateResult);
                }
            }
            
            if(!updateResult){
                //     ・NR(0x22)設定で終了
                ComUtil.outputDebug("Error requestScreenUpdate - displayResolution:" + displayResolution);
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            }
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();    //PR応答付加データ
        resData.clear();
        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);

    }

    // -------------------------------------------------------------------------
    /*!
        Read - GNSS FW Version($22 FF23)
        @param           -
        @return          -
        @note            -
        @history        Date            Name            Note
                        2022/06/01      K.Matsuo
    */
    @SuppressWarnings("deprecation")
    private void func_22FF23() {
        String strUpdateStatus = "";
        String strVersion = "";
        String[] arrPropertyName = new String[2];
        String strBuf = "";
        String propertyName = "";
        int i = 0;
        
        //Property設定
        arrPropertyName[DIAG_GNSS_UPDATE_STATUS_POS] = "vendor.gnss.firmware.state";      // GNSS FW UpdateStatus :Update status of GNSS FW
        arrPropertyName[DIAG_GNSS_VERSION_POS]       = "vendor.gnss.firmware.version";    // GNSS FW Version :Available versions number of GNSS FW

        // 指定Propertyデータ取得
        Process process = null;
        
        for(i=0; i<arrPropertyName.length; i++){
            propertyName = arrPropertyName[i];
            
            strBuf = SystemProperties.get(propertyName, "");
            ComUtil.outputDebug( propertyName +  " = " + strBuf);
            
            // 取得できない場合は、strBufに第2引数の""が設定される。
            if(strBuf.equals("")){
                // 取得に失敗した
                ComUtil.outputDebug("SystemPropertyGetError [" + propertyName + "]");
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
            }
            
            switch(i) {
                
                case DIAG_GNSS_UPDATE_STATUS_POS:  // GNSS FW UpdateStatus
                    strUpdateStatus = strBuf;
                    break;
                case DIAG_GNSS_VERSION_POS:  // GNSS FW Version
                    strVersion = strBuf;
                    break;
                default: // 想定外（無視）
                    ComUtil.outputDebug("unexpected number is detected. IGNORE");
                    break;
            }
        }

        //応答付加データ設定
        List<Byte> resData = new ArrayList<>();   //PR応答付加データ
        resData.clear();

        //---------------------------- GNSS FW UpdateStatus
        byte byteUpdateStatus = 0x00;
        
        switch(strUpdateStatus){
            case "GNSSFW_DRIVER_INIT":
                byteUpdateStatus = 0x01;
                break;
            case "GNSSFW_UPDATE_NOT_REQ":
                byteUpdateStatus = 0x02;
                break;
            case "GNSSFW_UPDATE_REQ":
                byteUpdateStatus = 0x03;
                break;
            case "GNSSFW_UPDATE_SUCCESSFUL":
                byteUpdateStatus = 0x04;
                break;
            case "GNSSFW_UPDATE_FAILURE":
                byteUpdateStatus = 0x05;
                break;
            default:
                // 想定外のため、NR(0x22)を送信して終了する。
                ComUtil.outputDebug("UpdateStatus is unexpected. [" + strUpdateStatus + "]");
                mComInfo.setSendCmdNr(ComDiagCmdInfo.DIAG_NRANS_22);    //データ設定
                return;
        }
        
        
        resData.add(byteUpdateStatus);
        
        //---------------------------- GNSS FW Version
        // 取得した文字列をASCII文字変換
        byte[] byteBuf;
        byteBuf = strVersion.getBytes(StandardCharsets.US_ASCII);
        
        byte[] gnssFWVersion = new byte[DIAG_GNSS_VERSION_LENGTH];    // GNSS FW Version (最大92byte、満たない場合は0x20で埋める)
        Arrays.fill(gnssFWVersion,(byte)0x20);

        for (i = 0; i < gnssFWVersion.length; i++) {
            if(i < byteBuf.length){
                // byteBufの範囲であれば、gnssFWVersionに値を設定する。
                gnssFWVersion[i] = byteBuf[i];
            }
            resData.add((byte) gnssFWVersion[i]);
        }

        //PR応答データ設定
        mComInfo.setSendCmdPr(resData);
    
        return;
    
    }


    // -------------------------------------------------------------------------
    /*!
        PROXI_FM2_PRESENCEチェック(absentチェック)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    @SuppressWarnings({"deprecation", "unused"})
    private int checkFm2PresenceResultIsAbsent() {
        int result; //チェック結果

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_FM2_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_FM2_PRESENCE", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte("PROXI_FM2_PRESENCE", vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = DIAG_GETBYTE_ERR;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_FM2_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = DIAG_GETBYTE_ABSENT;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = DIAG_GETBYTE_OK;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_SDARS_PRESENCE/ME_SDARS_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2019/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private boolean checkSdarsPresence() {
        boolean result; //チェック結果

        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            PROCESSBLOCK:
            {
                //・VehicleConfig取得(ME_SDARS_PRESENCE)←→VehicleConfigManager
                //  VehicleConfigManager.getInstance().getByte(key="ME_SDARS_PRESENCE", Byte& value)
                int ret; //戻り値
                VCByte vcByte = new VCByte(); //取得情報
                ret = VehicleConfigManager.getInstance().getByte("ME_SDARS_PRESENCE", vcByte);
                ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                        + " vcByte=" + vcByte.value);

                //戻り値チェック
                if (ret == VehicleConfigManager.ERR_FAILED) {
                    //  ・[戻り値=ERR_FAILED]
                    ComUtil.outputDebug("getByte error");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //取得値チェック
                if ((vcByte.value == 1) || (vcByte.value == 2)) {
                    //  ・[value = 1(X40) or 2(X28)]
                    ComUtil.outputDebug("getByte value Present");
                    //チェック結果にエラーを設定
                    result = true;
                    break PROCESSBLOCK;
                }

                //チェック結果にエラーを設定
                result = false;
            }
        } else {
            // Atl系
            PROCESSBLOCK:
            {
                //・VehicleConfig取得(PROXI_SDARS_PRESENCE)←→VehicleConfigManager
                //  VehicleConfigManager.getInstance().getByte(key="PROXI_SDARS_PRESENCE", Byte& value)
                int ret; //戻り値
                VCByte vcByte = new VCByte(); //取得情報
                ret = VehicleConfigManager.getInstance().getByte("PROXI_SDARS_PRESENCE", vcByte);
                ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                        + " vcByte=" + vcByte.value);

                //戻り値チェック
                if (ret == VehicleConfigManager.ERR_FAILED) {
                    //  ・[戻り値=ERR_FAILED]
                    ComUtil.outputDebug("getByte error");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //取得値チェック
                if (vcByte.value == DIAG_PROXI_SDARS_PRESENCE_ABSENT) {
                    //  ・[value = 0(Absent)]
                    ComUtil.outputDebug("getByte value absent");
                    //チェック結果にエラーを設定
                    result = false;
                    break PROCESSBLOCK;
                }

                //チェック結果に正常設定
                result = true;
            }
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_APPS_PRESENCE/PNET_PROXI_APPS_PRESENT(absentチェック)
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      H.Kawabata
    */
    @SuppressWarnings("deprecation")
    private int checkAppsPresenceResultIsAbsent() {
        int result; //チェック結果    
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_APPS_PRESENT";
        } else {
            // PNet以外の場合
            keyName = "PROXI_APPS_PRESENCE";
        }

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_APPS_PRESENCE/PNET_PROXI_APPS_PRESENT)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_APPS_PRESENCE" or key="PNET_PROXI_APPS_PRESENT", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = DIAG_GETBYTE_ERR;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_APPS_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = DIAG_GETBYTE_ABSENT;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = DIAG_GETBYTE_OK;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENTチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private boolean checkDabPresence() {
        boolean result; //チェック結果
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_DAB_DMB_PRESENT";
        } else {
            // PNet以外の場合
            keyName = "PROXI_DAB_PRESENCE";
        }
        

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_DAB_PRESENCE/PNET_PROXI_DAB_DMB_PRESENT)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_DAB_PRESENCE" or key="PNET_PROXI_DAB_DMB_PRESENT", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_DAB_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_AUX_PRESENCE/PNET_PROXI_EXTERNAL_PORT_TYPEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private boolean checkAuxPresence() {
        boolean result; //チェック結果
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_EXTERNAL_PORT_TYPE";
        } else {
            // PNet以外の場合
            keyName = "PROXI_AUX_PRESENCE";
        }

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_AUX_PRESENCE/PNET_PROXI_EXTERNAL_PORT_TYPE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_AUX_PRESENCE" or key="PNET_PROXI_EXTERNAL_PORT_TYPE", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_AUX_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_USB_PRESENCE/PNET_PROXI_USB_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private boolean checkUsbPresence() {
        boolean result; //チェック結果
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_USB_PRESENCE";
        } else {
            // PNet以外の場合
            keyName = "PROXI_USB_PRESENCE";
        }
        
        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_USB_PRESENCE/PNET_PROXI_USB_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_USB_PRESENCE" or key="PNET_PROXI_USB_PRESENCE", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_USB_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        PROXI_GPS_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/xx/xx      K.Geya
    */
    @SuppressWarnings("deprecation")
    private boolean checkGpsPresence() {
        boolean result; //チェック結果
        String keyName = "";
        
        if(mComResidentDataInfo.getVcCanArchiPnet()){
            // PNetの場合
            keyName = "PNET_PROXI_GPS_PRESENCE";
        } else {
            // PNet以外の場合
            keyName = "PROXI_GPS_PRESENCE";
        }
        
        PROCESSBLOCK:
        {
            //  ・VehicleConfig取得(PROXI_GPS_PRESENCE/PNET_PROXI_GPS_PRESENCE)←→VehicleConfigManager
            //    VehicleConfigManager.getInstance().getByte(key="PROXI_GPS_PRESENCE" or key="PNET_PROXI_GPS_PRESENCE", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte(keyName, vcByte);
            ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
                    + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_GPS_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }
    
    // -------------------------------------------------------------------------
    /*!
        PROXI_NAV_PRESENCEチェック
        @param          -
        @return         -
        @note           -
        @history        Date            Name            Note
                        2020/10/29      K.Matsuo
    */
    @SuppressWarnings("deprecation")
    private boolean checkNavPresence() {
        boolean result; //チェック結果

        PROCESSBLOCK:
        {
            //・VehicleConfig取得(PROXI_NAV_PRESENCE)←→VehicleConfigManager
            //  VehicleConfigManager.getInstance().getByte(key="PROXI_NAV_PRESENCE", Byte& value)
            int ret; //戻り値
            VCByte vcByte = new VCByte(); //取得情報
            ret = VehicleConfigManager.getInstance().getByte("PROXI_NAV_PRESENCE", vcByte);
            // NaviPresenceは何度もコールされるため、ログを出さない
            //ComUtil.outputDebug("VehicleConfigManager::getByte() ret=" + ret
            //        + " vcByte=" + vcByte.value);

            //戻り値チェック
            if (ret == VehicleConfigManager.ERR_FAILED) {
                //  ・[戻り値=ERR_FAILED]
                ComUtil.outputDebug("getByte error");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //取得値チェック
            if (vcByte.value == DIAG_PROXI_NAV_PRESENCE_ABSENT) {
                //  ・[value = 0(Absent)]
                // NaviPresenceは何度もコールされるため、ログを出さない
                //ComUtil.outputDebug("getByte value absent");
                //チェック結果にエラーを設定
                result = false;
                break PROCESSBLOCK;
            }

            //チェック結果に正常設定
            result = true;
        }

        return result;
    }

    // -------------------------------------------------------------------------
    /*!
        Get String of UpdatePkgVersion 
        @param           -
        @return          String : "NNN.NN.NN"のVersion文字列
        @note            -
        @history        Date            Name            Note
                        2022/09/27      K.Matsuo
    */
    private String getUpdatePkgVersionStr() {
        byte[] value = new byte[UPDATE_PKG_VERSION_SIZE]; //取得情報
        int  retCode; //設定結果
        int  firstVer = 0;      // メジャーバージョン
        int  secondVer = 0;     // マイナーバージョン
        int  secondLimit = 0;   // マイナーバージョンの最大値
        int  thirdVer = 0;      // リビジョンバージョン
        boolean isGen5 = mComResidentDataInfo.getIsGen5();  // Gen4/Gen5判定 (true:Gen5, false:Gen4)
        String tempStr = ""; //テンポラリ領域
        boolean result = true; //処理結果

        //初期化
        Arrays.fill(value, (byte) 0x00);

        //・VehicleConfig取得(UPDATE_PKG_VERSION)←→VehicleConfigManager
        //  VehicleConfigManager.getInstance().getByteArray(key="UPDATE_PKG_VERSION", byte[] value)
        retCode = VehicleConfigManager.getInstance().getByteArray("UPDATE_PKG_VERSION", value);
        //noinspection deprecation
        if (retCode == VehicleConfigManager.ERR_FAILED) {
            ComUtil.outputDebug("getByteArray() return error");
            return tempStr;
        }
        ComUtil.outputDebug("value = ");
        ComUtil.outputDebugHexDump(value, value.length);

        if (value.length != UPDATE_PKG_VERSION_SIZE) {
            ComUtil.outputDebug("getByteArray() length not " + UPDATE_PKG_VERSION_SIZE + "Byte");
            return tempStr;
        }

        //・応答Diagコマンド設定
        PROCESSBLOCK: {
            //    取得したvalueをPR応答に変換し応答を設定する。
            //    ・変換不可の場合:空文字を返す
            //    ・その他:取得した数値を文字列化して返す。
            //
            //    (詳細：value→PR応答設定方法)
            //      valueの配列インデックス1～3の値を10進数のASCIIに変換する。
            //      また、各値の間に固定で"."を挟む。
            //      終端3byteは0x20(ASCIIのスペース)で埋める。
            //      例) 以下の取得値valueの場合の返す文字列
            //          取得値value:          xx 09 0A 10 xx xx xx xx
            //          返す文字列               09.10.16

            // =========================
            // firstVersion
            // =========================
            ComUtil.outputDebug("isGen5 :" + isGen5 );
            if( isGen5 ){
                // Gen5以降の場合
                firstVer = ((((value[1] & 0xFF) << 8) | (value[2] & 0xFF)) >> 4);
            } else {
                // Gen4の場合
                firstVer = value[1] & 0xFF;
            }
            
            // =========================
            // secondVersion
            // =========================
             if( isGen5 ){
                 // Gen5以降の場合
                 secondVer = value[2] & 0x0F;
                 secondLimit = 16; // Gen5では事前に0x0Fで上位bitを全て落としているので、限界値に達することは無い
             } else {
                 // Gen4の場合
                 secondVer = value[2] & 0xFF;
                 secondLimit = 100;
             }
            
            //限界値チェック
            if (secondVer >= secondLimit) {
                //変換不可
                ComUtil.outputDebug("secondVer is over than limit : " + secondVer);
                result = false;
                break PROCESSBLOCK;
            } 
            
            // =========================
            // thirdVersion
            // =========================
            thirdVer = value[3];
            //限界値チェック
            if (thirdVer >= 100) {
                //変換不可
                ComUtil.outputDebug("thirdVer is over 100 : " + thirdVer);
                result = false;
                break PROCESSBLOCK;
            }
            
            
            // 文字列の結合
            tempStr = String.format(Locale.US, "%03d.%02d.%02d", firstVer, secondVer, thirdVer); //10進文字列を取得
            
        }
        
        if (!result) {
            // エラーの場合、空文字で返す
            tempStr = "";
        }
        
        return tempStr;
    }

}
