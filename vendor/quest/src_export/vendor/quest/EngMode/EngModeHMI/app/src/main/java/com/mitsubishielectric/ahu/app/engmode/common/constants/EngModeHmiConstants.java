/**
 * @file       EngModeHmiConstants.java
 * @brief      EngModeHmiConstants is the constant class for the EngMode
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.common.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Locale;


/**
 *@brief  EngModeHmiConstants is the constant class for the EngMode
 */
public class EngModeHmiConstants {

    public static final String TAG = "EngModeHMI";

    /**
     * Variable to hold mount folder
     */
    public static final String MOUNT_FOLDER = "/mnt/media_rw/";

    /**
     * Variable to hold Constant no file found
     */
    public static final String NO_FILE_FOUND = "no file found";

    /**
     * EngMode service Binder type.
     */
    public static final int VIEW_ZERO_MARGIN = 0;

    /**
     * Screen Test display timeout duration in ms.
     */
    public static final int SCREEN_TEST_TIMEOUT = 5000;

    /**
     * Constant for scroll displacement.
     */
    public static final int DISPLACEMENT = 0;

    /**
     * Constant to denote initial int value.
     */
    public static final String INITIAL_VALUE = "0";

    /**
     * Constant to denote default country code.
     */
    public static final int DEFAULT_COUNTRY_CODE = 0;


    /**
     * Constant for recycler view Index.
     */
    public static final int INITIAL_RECYCLERVIEW_INDEX = -1;

    /**
     * Constant for recycler view top position.
     */
    public static final int INITIAL_RECYCLERVIEW_TOP = -1;

    /**
     * Constant for recycler view index zero.
     */
    public static final int RECYCLERVIEW_ZERO_INDEX = 0;

    /**
     * Constant for EngMode detail recycler view vertical span - visible items without scroll.
     */
    public static final int CURRENT_ENG_MODE_LIST_VERTICAL_SPAN = 5;

    /**
     * Constant for EngMode detail recycler view vertical span for 10.1P - visible items without scroll.
     */
    public static final int CURRENT_ENG_MODE_LIST_VERTICAL_SPAN_FOR_POTRAIT = 8;

    /**
     * Constant for recycler view index zero.
     */
    public static final int ZERO_INDEX = 0;

    /**
     * Constant for ACCESS FINE LOCATION REQUEST CODE.
     */
    public static final int ACCESS_FINE_LOCATION_REQUEST_CODE = 155;

    /**
     * Radio service package name.
     */
    public static final String ENG_MODE_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.engmode";

    /**
     * Constant String value to store system property
     */
    public static final String CLASS_SYSTEM_PROPERTY = "android.os.SystemProperties";

    /**
     * Constant String value to store system property package name
     */
    public static final String PROPERTY_PACKAGE = "persist.bluetooth.btsnoopenable";

    /**
     * Constant String value to store name of the set method
     */
    public static final String SET = "set";

    /**
     * Constant String value to store name of the get method
     */
    public static final String GET = "get";

    /**
     * Constant String to store boolean default value
     */
    public static final boolean FALSE = false;

    /**
     * RadioService service class name.
     */
    public static final String ENG_MODE_SERVICE_CLASS_NAME = ".EngModeService";

    /**
     * Radio service package name.
     */
    public static final String ENG_MODE_RADIO_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.radioservice";

    /**
     * RadioService service class name.
     */
    public static final String ENG_MODE_RADIO_SERVICE_CLASS_NAME = ".RadioService";

    /**
     * Radio or DeviceManger service Binder type.
     */
    public static final String ENG_MODE_BINDER_TYPE = "binderType";

    /**
     * DeviceManager Service package name.
     */
    public static final String ENG_MODE_BT_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice";

    /**
     * DeviceManager Service class name.
     */
    public static final String ENG_MODE_BT_SERVICE_CLASS_NAME = ".DeviceManagerService";

    /**
     * default value for EngMode Property Value
     */
    public static final String ENGMODE_DEFAULT_VALUE = "--";

    /**
     * default value for EngMode Mic/Speaker status for others
     */
    public static final String MIC_SPEAKER_STATUS_OTHERS = "Others(Reserved)";

    /**
     * default value for EngMode Property Value
     */
    public static final String CE_DEVICE_ID = "NONE";

    /**
     * default value for EngMode Property Value
     */
    public static final String ENGMODE_UNIT_VALUE = "";

    /**
     * default value for EngMode Not available Value
     */
    public static final String ENGMODE_NOT_AVAILABLE = "Not Available";

    /**
     * default value for EngMode Property Value
     */
    public static final String ENGMODE_DEFAULT_STATUS = "Not Connected";

    /**
     * default value for EngMode Property Value
     */
    public static final String ENGMODE_STATUS_CONNECTED = "Connected";

    /**
     * default value for BT Device List if no paired or connected Devices
     */
    public static final String BT_NO_PAIRED_CONNECTED_DEVICE = "No Paired/Connected Devices";

    /**
     * default value for BT Device List if no paired Devices
     */
    public static final String BT_NO_PAIRED_DEVICE = "No Paired Devices";

    /**
     * default value for BT Device List if no connected Devices
     */
    public static final String BT_NO_CONNECTED_DEVICE = "No Connected Devices";

    /**
     * default value for USB Device List if no connected Devices
     */
    public static final String NO_CONNECTED_DEVICE = "No Connected Devices";

    /**
     * Header for BT paired Devices List
     */
    public static final String HEADER_BT_PAIRED_DEVICE = "Paired Devices:";

    /**
     * Header for BT connected Devices List
     */
    public static final String HEADER_BT_CONNECTED_DEVICE = "Connected Devices:";

    /**
     * Header for Fota status connected
     */
    public static final String FOTA_STATUS_CONNECTED = "Connect";

    /**
     * Header for Fota status disconnect
     */
    public static final String FOTA_STATUS_DISCONNECT = "Disconnect";

    /**
     * default value for EngMode Property Value
     */
    public static final String TOGGLE_STATUS_DEFAULT = "0";

    /**
     * default value for EngMode Property Value
     */
    public static final String TOGGLE_STATUS_CHECKED = "true";

    /**
     * default value for EngMode Property Value
     */
    public static final String TOGGLE_STATUS_ENABLE = "1";

    /**
     * default value for EngMode Property Value
     */
    public static final String TOGGLE_STATUS_DISABLE = "0";

    /**
     * Constant for default bundle value.
     */
    public static final boolean DEFAULT_BUNDLE_INT_VALUE = false;

    /**
     * String constant for package name of Device Mirror Manager
     */
    public static final String DEVICE_MIRROR_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";

    public static final String DEVICEMANAGER_SERVICE =  "DeviceManagerService : ";

    /**
     * String constant holding DeviceMirrorManager package name
     */
    public static final String DEVICE_MIRROR_SERVICE_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkService";
    public static final String TOGGLE_BUTTON_STATES = "toggle_button_states";
    /**
     * Constant for max radio check.
     */
    public static final int MAX_RADIO_INDEX_CHECKED = 1;
    /**
     * Constant for USB controller.
     */
    public static final String BUILT_IN_UDC = "Built-in UDC";
    public static final String MEDIAHUB_UDC = "MediaHub UDC";

    /**
     * Constant for Camera Mode Number Picker Values.
     */
    public static final int UPDATE_NUMBERPICKER_VALUE_INT = 1;
    public static final long LONG_PRESS_DELAY = 200;
    public static final String CAMERA_DEFAULT_VALUE = "0";
    public static final float UPDATE_NUMBERPICKER_VALUE_FLOAT = 1.0F;

    /**
     * String constant holding Values for RadioList
     */
    public static final String AF_STATUS_ON = "On";
    public static final String AF_STATUS_OFF = "Off";
    public static final String AF_STATUS_LOCAL = "Local";

    /**
     * Constant for WRITE_EXTERNAL_STORAGE_REQUEST_CODE.
     */
    public static final int WRITE_EXTERNAL_STORAGE_REQUEST_CODE = 156;

    /**
     * String constant holding File names for download and restore.
     */
    public static final String FILE_USER_ACCOUNT_DATA = "user_profile_data.txt";
    public static final String FILE_USER_SETTINGS_DATA = "user_settings_data.txt";
    public static final String FILE_DOWNLOAD_PROXY = "vehicle_config.txt";
    public static final String FILE_DOWNLOAD_DEVLOG = "DEVLOG.txt";
    public static final String FILE_ENGMODE_SETTINGS = "engineering_mode_settings.txt";

    /**
     * String constant holding prefix message for download and restore
     */
    public static final String USER_DATA_MSG = "User Data";
    public static final String DEVLOG = "DEVLOG";
    public static final String ENGMODESETTINGS = "Engineering Mode Settings";
    public static final String PROXI = "PROXI data";
    public static final String ENGMODE_DOWNLOAD_COMPLETED = " Download Completed";
    public static final String ENGMODE_DOWNLOAD_FAILED = " Download Failed";
    public static final String ENGMODE_NO_COMPATIBLE_FILE_FOUND = "No compatible restore file found";
    public static final String ENGMODE_RESTORE_COMPLETED = " Restore Completed";
    public static final String ENGMODE_RESTORE_FAILED = " Restore Failed";

    /**
     * Constant to denote personal account package name.
     */
    public static final String PA_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu"
            + ".appservice.personalaccountservice";

    /**
     * Constant to denote personal account service class.
     */
    public static final String PA_SERVICE_CLASS_NAME = ".PersonalAccountService";
    public static final String ACCOUNT_BINDER_TYPE = "binderType";
    /**
     * Constant to denote popup size large.
     */
    public static final int HMI_BINDER_TYPE = 2;
    public static final String EXPORTING_ACCOUNT_DATA_FAILURE = "EXPORTING_ACCOUNT_DATA_FAILURE ";
    public static final String EXPORTING_ACCOUNT_DATA_SUCCESS = "EXPORTING_ACCOUNT_DATA_SUCCESS ";
    public static final String EXPORTING_SETTINGS_DATA_FAILURE = "EXPORTING_SETTINGS_DATA_FAILURE ";
    public static final String EXPORTING_SETTINGS_DATA_SUCCESS = "EXPORTING_SETTINGS_DATA_SUCCESS";
    public static final String HEAD_ACC_DATA = "AccountData : ";
    public static final String HEAD_SETTINGS_DATA = "SettingsData : ";
    public static final boolean CAMERA_DEFAULT_RESULT_VALUE = false;

    //Download and Restore EngMode Settings data
    public static final String VEHICLE_SPEED_LOCKOUT = "vehiclespeed";
    public static final String SERIAL_LOG = "serial_log";
    public static final String CYCLIC_LOG = "cyclic_log";
    public static final String LOGCAT = "logcat";
    public static final String KMSG = "kmsg";
    public static final String EXTERNAL_LOGGING = "external_logging";
    public static final String MEDIA_HUB_UDC_DOWNLOAD = "Mediahub_udc";
    public static final String BUILT_IN_UDC_DOWNLOAD = "Built_in_udc";
    public static final int REAR_VIEW_CAMERA = 1;

    /**
     * default value for EngMode Default Value
     */
    public static final String DEFAULT_ENABLE = "1";
    public static final String DEFAULT_DISABLE = "0";

    public static final long USB_WRITING_WAIT_TIME = 20000;

    public static final long USB_FILE_WRITE_TIME = 5000;

    /**
     * Default value for AM FM signal strength request Time
     */
    public static final long AM_FM_SIGNAL_STRENGTH_REQ_TIME = 1000;

    /**
     * Default value for DAB Tuner info request time
     */
    public static final long DAB_TUNER_INFO_REQ_TIME = 500;

    /**
     * default value for USB Interface subclass
     */
    public static final int USB_INTERFACE_SUBCLASS = 6;

    /**
     * Constant for flash loader version text size
     */
    public static final float FLASH_LOADER_VERSION_TEXT_SIZE = 17.0F;

    /**
     * default value for USB Interface protocol
     */
    public static final int USB_INTERFACE_PROTOCOL = 80;

    /**
     * Constant for Proxi presence .
     */
    public static final int PROXI_PRESENCE = 1;

    /**
     * Constant for Proxi presence for ME_SDARS_PRESENCE.
     */
    public static final int PROXI_PRESENCE_2 = 2;

    /**
     * Constant for Proxi absence.
     */
    public static final int PROXI_ABSENCE = 0;

    /**
     * Not present value for EngMode Property Value
     */
    public static final String ENG_MODE_NOT_PRESENT_VALUE = "Not Present";

    public static final String ENGMODE_REMOTEEXCEPTION = "RemoteException";

    public static final String UDC = "persist.sys.usb.udc";

    public static final String WRITE_TO_FILE_IO_EXCEPTION = "writeToFile: IO exception";

    public static final String READ_FROM_FILE_IO_EXCEPTION = "readFromFile: IO exception";

    public static final String REMOTE_EXCEPTION = "RemoteException";

    public static final String SEQUENCE_NUM = "Sequence number : ";
    public static final float DEFAULT_TEXT_SIZE = 24.0F;

    /**
     * default value for int invalid Value
     */
    public static final  int INT_INVALID_VALUE = -1;

    /**
     * Security Serial number file path
     */
    public static final String  SECURITY_SERIAL_FILE_PATH = "/sys/devices/soc0/serial_number";

    /**
     * Mute String value
     */
    public static final String STR_MUTE = "Muted";

    /**
     * UnMute String value
     */
    public static final String STR_UN_MUTE = "Un-Muted";

    /**
     * Pixel cut minus value
     */
    public static final int CAMERA_PIXEL_CUT_MIN_VALUE = 1;

    /**
     * Constant for bck button press.
     */
    public static final int BACK_KEY_PRESS = 1000;

    private static boolean sAmSignalStrengthRequest = false;

    private static boolean sFmSignalStrengthRequest = false;

    private static boolean sDabTunerReq = false;

    /**
     * Default value for RegisterUsbReciever
     */
    private static boolean sRegisterUsbReciever = false;

    /**
     * @brief Default Constructor for EngModeHmiConstants class.
     */
    private EngModeHmiConstants() {
    }

    /**
     * Default value for AM signal strength request
     */
    public static boolean getAmSignalStrengthRequest() {
        return sAmSignalStrengthRequest;
    }

    public static void setAmSignalStrengthRequest(boolean sAmSignalStrengthRequest) {
        EngModeHmiConstants.sAmSignalStrengthRequest = sAmSignalStrengthRequest;
    }

    /**
     * Default value for FM signal strength request
     */
    public static boolean getFmSignalStrengthRequest() {
        return sFmSignalStrengthRequest;
    }

    public static void setFmSignalStrengthRequest(boolean sFmSignalStrengthRequest) {
        EngModeHmiConstants.sFmSignalStrengthRequest = sFmSignalStrengthRequest;
    }

    public static boolean getRegisterUsbReciever() {
        return sRegisterUsbReciever;
    }

    public static void setRegisterUsbReciever(boolean registerUsbReciever) {
        sRegisterUsbReciever = registerUsbReciever;
    }

    public static boolean getDabTunerReq() {
        return sDabTunerReq;
    }

    public static void setDabTunerReq(boolean dabTunerReq) {
        sDabTunerReq = dabTunerReq;
    }

    /**
     * Id for EngMode property.
     */
    public @interface EngModePropertyId {
        int ENG_MODE_VIEW = 0;
        int ENG_MODE_ID = 1;
        int ENG_MODE_CHANGED_ID = 2;
    }

    /**
     * Id for EngMode Main View.
     */
    public @interface EngModeViewId {
        int ENG_MODE_LIST_VIEW = 0;
        int ENG_MODE_DETAIL_LIST_VIEW = 1;
        int ENG_MODE_DETAIL_SELECTION_LIST_VIEW = 2;
    }
    @IntDef({
            EngModeMainList.SYSTEM_INFORMATION,
            EngModeMainList.SYSTEM_STATUS,
            EngModeMainList.SYSTEM_SETTINGS,
            EngModeMainList.RADIO_STATUS,
            EngModeMainList.NAVIGATION_GNSS_INFORMATION,
            EngModeMainList.USB_INFORMATION,
            EngModeMainList.BT_DEVICES,
            EngModeMainList.WIFI_ANTENNA_STATUS,
            EngModeMainList.WIFI_PARAMETERS,
            EngModeMainList.MICROPHONE_STATUS,
            EngModeMainList.SPEAKER_STATUS,
            EngModeMainList.PROJECTION_MODE_STATUS,
            EngModeMainList.SUPPLIER_SPECIFIC,
            EngModeMainList.CAMERA_MODE,
            EngModeMainList.FOTA_STATUS,
    })

    /**
     * Id for EngMode Detail View.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface EngModeMainList {

        int MAIN_SETTINGS = 128;
        //EngMode Menu 1 class
        int SYSTEM_INFORMATION = 1;
        int SYSTEM_STATUS = 2;
        int SYSTEM_SETTINGS = 3;
        int RADIO_STATUS = 4;
        int NAVIGATION_GNSS_INFORMATION = 5;
        int USB_INFORMATION = 6;
        int BT_DEVICES = 7;
        int WIFI_ANTENNA_STATUS = 8;
        int WIFI_PARAMETERS = 9;
        int MICROPHONE_STATUS = 10;
        int SPEAKER_STATUS = 11;
        int PROJECTION_MODE_STATUS = 12;
        int RESTORE_USER_DATA = 13;
        int DOWNLOAD_USER_DATA = 14;
        int SUPPLIER_SPECIFIC = 15;
        int CAMERA_MODE = 16;
        int FOTA_STATUS = 517;
        //EngMode Menu 2 class
        //SYSTEM INFO
        int SYSTEM_INFO_RADIO_PART_INFORMATION = 17;
        int SYSTEM_INFO_SDAR_INFORMATION = 18;
        int SYSTEM_INFO_APPINFO = 19;
        int SYSTEM_INFO_FLASH_LOADER_VERSION = 20;
        //SYSTEM STATUS
        int SYSTEM_STATUS_FLASH_MEMORY_STATUS = 21;
        //SYSTEM SETTINGS
        int SYSTEM_SETTINGS_DISPLAY_SCREENTEST = 23;
        int SYSTEM_SETTINGS_DEBUG_PORT = 24;
        //RADIO STATUS
        int RADIO_STATUS_AMTUNER = 25;
        int RADIO_STATUS_MWTUNER = 26;
        int RADIO_STATUS_FMTUNER = 27;
        int RADIO_STATUS_SDARTUNER = 28;
        int RADIO_STATUS_DABTUNER = 29;
        //NAVIGATION GNSS INFORMATION
        int NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA = 30;
        int NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION = 31;
        //USB INFORMATION
        int USB_INFORMATION_DEVICE_STATUS = 32;
        int USB_INFORMATION_CE_DEVICE_ID = 33;
        //BT_DEVICES
        int BT_DEVICES_BT_PHONES = 34;
        int BT_DEVICES_BT_STREAMING_AUDIO_DEVICES = 35;
        int BT_DEVICES_BT_FRIENDLY_NAME = 36;
        int BT_DEVICES_BT_MAC_ADDRESS = 37;
        int BT_DEVICES_BT_FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_CONNECTED_DEVICES = 38;
        int BT_DEVICES_RECEIVED_SIGNAL_STRENGTH_FOR_CONNECTED_DEVICES = 39;
        int BT_DEVICES_BT_PHONE_DEVICES_LIST = 143;
        int BT_AUDIO_STREAMING_DEVICES_LIST = 144;
        int FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_EACH_CONNECTED_DEVICE = 145;
        int SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE = 146;
        int BT_DEVICES_BT_SETTINGS = 147;
        int BT_DEVICES_BT_LINK_KEY_S = 148;
        //WIFI ANTENNA STATUS
        int WIFI_ANTENNA_STATUS_SIGNAL_STRENGTH = 41;
        //WIFI_PARAMETERS
        int WIFI_PARAMETERS_WIFI_SSID = 42;
        int WIFI_PARAMETERS_IP_CONFIG = 43;
        int WIFI_PARAMETERS_WIFI_MAC_ADDRESS = 44;
        int WIFI_PARAMETERS_NETWORK_PASSWORD = 45;
        int WIFI_PARAMETERS_NUMBER_OF_CONNECTED_DEVICES = 46;
        int WIFI_PARAMETERS_BYTE_COUNT = 47;
        int WIFI_PARAMETERS_RSSI_OF_EACH_CONNECTED_DEVICE = 48;
        int WIFI_PARAMETERS_WIFI_MODE = 49;
        //PROJECTION_MODE_STATUS
        int PROJECTION_MODE_STATUS_SW_VERSION = 56;
        int PROJECTION_MODE_STATUS_STATUS = 57;
        //SUPPLIER_SPECIFIC
        int SUPPLIER_SPECIFIC_DEBUGPORT = 58;
        int SUPPLIER_SPECIFIC_ANDROID_SETTINGS = 122;
        int SUPPLIER_SPECIFIC_USB_CONTROLLER = 131;
        int SUPPLIER_SPECIFIC_ENGMODE_THEMES = 140;
        int SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE = 141;
        int SUPPLIER_SPECIFIC_PROXI_DETAILS = 151;
        //CAMERA MODE
        int CAMERAMODE_BRIGHTNESS = 59;
        int CAMERAMODE_HUE = 60;
        int CAMERAMODE_SATURATION = 61;
        int CAMERAMODE_SCALE = 62;
        int CAMERAMODE_ASPECT = 63;
        int CAMERAMODE_POSITION_SATRT_X = 64;
        int CAMERAMODE_POSITION_SATRT_Y = 65;
        int CAMERAMODE_PIXEL_CUT_TOP = 66;
        int CAMERAMODE_PIXEL_CUT_BOTTOM = 149;
        int CAMERAMODE_PIXEL_CUT_LEFT = 68;
        int CAMERAMODE_PIXEL_CUT_RIGHT = 69;
        int CAMERAMODE_CAMERA_RESOLUTION = 70;
        int CAMERAMODE_DISPLAY_RESOLUTION = 71;
        int CAMERAMODE_ENABLE_ENGINEERINGMODE = 72;
        int CAMERAMODE_CONTRAST = 73;
        //EngMode Menu 3 class
        //RADIO PART INFO
        int RADIO_PART_INFO_HD_TUNER_FIRMWARE_VERSION = 81;
        int RADIO_PART_INFO_DAB_TUNER_FIRMWARE_VERSION = 82;
        //SDARINFO
        int SDARINFO_SDAR_HARDWARE_VERSION = 83;
        int SDARINFO_SDAR_FIRMWARE_VERSION = 84;
        int SDARINFO_SDAR_AUDIO = 85;
        int SDARINFO_SDAR_TRAFFIC = 86;
        int SDARINFO_SDAR_DATA = 87;
        //APPINFO
        int APPINFO_APP_XX = 88;
        //FLASH MEMORY STATUS
        int FLASH_MEMORY_STATUS_FLASH_USED_MEMORY = 89;
        int FLASH_MEMORY_STATUS_FLASH_REMAINING_MEMORY = 90;
        int FLASH_MEMORY_STATUS_FLASH_STATUS_OF_MEMORY = 91;
        int FLASH_STATUS_OF_MEMORY_MAJOR_PARTITION = 130;
        //DISPLAY SCREENTEST
        int DISPLAY_SCREENTEST_WHITE_RASTER = 92;
        int DISPLAY_SCREENTEST_BLACK_RASTER = 93;
        int DISPLAY_SCREENTEST_TEN_STEP = 94;
        int DISPLAY_SCREENTEST_Y_RAMP = 95;
        int DISPLAY_SCREENTEST_ONE_DOT_OBLIQUE_LINE_AND_SQUARE_LINE = 96;
        //AMTUNER
        int AMTUNER_CURRENT_CONFIGURED_REGION = 97;
        int AMTUNER_CURRENT_FREQUENCY = 98;
        int AMTUNER_SIGNAL_STRENGTH = 99;
        int AMTUNER_ANTENNA_CONNECTION_STATUS = 100;
        //MWTUNER
        int MWTUNER_CURRENT_FREQUENCY = 101;
        int MWTUNER_SIGNAL_STRENGTH = 102;
        //FMTUNER
        int FMTUNER_CURRENT_CONFIGURED_REGION = 103;
        int FMTUNER_CURRENT_FREQUENCY = 104;
        int FMTUNER_SIGNAL_STRENGTH_AM_FM = 105;
        int FMTUNER_SIGNAL_STRENGTH_FM2 = 106;
        int FMTUNER_PS_CODE = 107;
        int FMTUNER_TA_STATION = 108;
        int FMTUNER_AF_STATUS = 109;
        int FMTUNER_CURRENT_FREQ_AM_FM = 281;
        int FMTUNER_CURRENT_FREQ_FM2 = 282;


        //GPS ANTENNA
        int GPS_ANTENNA_SIGNAL_STRENGTH = 111;
        //GPS INFORMATION
        int GPS_INFORMATION_NUMBER_OF_LOCKED_SATELLITES = 112;
        int GPS_INFORMATION_CURRENT_POSITION = 113;
        int GPS_INFORMATION_CURRENT_ELEVATION = 114;
        int GPS_INFORMATION_CURRENT_SPEED = 115;

        //USB DEVICE CONTROLLER
        int USB_CONTROLLER_OPTIONS = 132;
        //THEMES
        int THEMES_OPTION_LIST = 142;
        //OTHERS
        int SETTINGS = 120;
        int SETTINGS_USERDATA  = 123;
        int HWINFO_DOWNLOAD_USER_DATA = 124;
        int SETTINGS_USERDATA_RESTORE_USER_DATA = 126;
        int SETTINGS_USERDATA_DOWNLOAD_DEVLOG = 127;
        int HWINFO_USBINFO_USB_DEVICES = 129;
        int SETTINGS_VEHICLE_DATA = 133;
        int SETTINGS_ENGMODE_SETTINGS = 134;

        int VEHICLE_DATA_DOWNLOAD_DEVLOG = 136;
        int DOWNLOAD_SETTINGS = 137;
        int RESTORE_SETTINGS = 138;
        int VEHICLE_DATA_RESTORE_PROXY = 139;
        int SUPPLIER_SPECIFIC_SYSTEM_RESET = 201;
        int SYSTEM_RESET_IVSM_RESET = 202;
        int SYSTEM_RESET_BASELINE_RESET = 203;

        // SDAR Tuner

        int SDAR_SHORT_NAME = 220;
        int SDAR_SIRIUS_XM_RADIO_ID = 221;
        int SDAR_ANTENNA_CONNECTED_STATUS = 222;
        int SDAR_SIGNAL_STRENGTH = 223;
        int SDAR_BIT_ERROR_RATE = 224;
        int SDAR_MUTE_STATUS = 225;
        int SDAR_SUBSCRIPTION_STATUS = 270;
        int SDAR_REASON_CODE = 271;
        int SDAR_SUSPEND_YEAR_MONTH_DAY = 280;
        int SDAR_EMMA_VERSION = 291;

        //SDAR_BIT_ERROR_RATE
        int SDAR_BERS1 = 226;
        int SDAR_BERS2 = 227;
        int SDAR_BERT = 228;
        int SDAR_OBERS1A = 229;
        int SDAR_OBERS1B = 230;
        int SDAR_OBERS2A = 231;
        int SDAR_OBERS2B = 232;
        int SDAR_OBERTA = 233;
        int SDAR_OBERTB = 234;

        //DAB
        int DAB_SERVICE_NUMBER = 235;
        int DAB_BAND_3_ANTENNAS_CONNECTED = 236;
        int DAB_BAND_3_SIGNAL_STRENGTH = 237;
        int DAB_BIT_ERROR_RATE = 238;
        int DAB_MUTE_STATUS = 239;

        //DAB_BIT_ERROR_RATE
        int DAB_BER_SIGNIFICANT = 240;
        int DAB_BER_EXPONENT = 241;
        int TBM_STATUS = 242;
        int TBM_CONNECTION_STATUS = 243;

        int SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS = 244;
        int SUPPLIER_SPECIFIC_FOTA_SETTINGS = 245;
        int SW_UPDATE_AUTO_LOG = 246;
        int SW_UPDATE_VCPU_UPDATE = 247;
        int SW_UPDATE_PACKAGE_FORMAT_VER_CHECK = 248;
        int FOTA_FIX_NWK_PATH = 249;
        int FOTA_USE_DEV_SERVER = 250;
        int FOTA_CONDITION_CHECK = 251;
        int FOTA_FIX_NWK_WIFI = 252;
        int FOTA_FIX_NWK_TBM = 253;
        int FOTA_FIX_NWK_NONE = 254;
        int HW_SECURITY_SERIAL_NUMBER = 255;

        int SDAR_CAPABILITY_ADV_IR = 283;
        int SDAR_CAPABILITY_EXP_SMART_FAVS = 284;
        int SDAR_CAPABILITY_EXTENDED = 285;
        int SDAR_CAPABILITY_IP_AUTH = 286;
        int SDAR_CAPABILITY_IR = 287;
        int SDAR_CAPABILITY_RECORDING = 288;
        int SDAR_CAPABILITY_SLAVE = 289;

        int SDAR_INFO_AU_TR_DATA = 292;

        int  CODEP_ECU_PN = 293;
        int  CODEP_SW_PN = 294;
        int  EBOM_ECU_PN = 295;
        int  EBOM_SW_PN = 296;

        int  MAP_DATA_BASE_VERSION = 297;

        int SDAR_X40_PARAMETERS = 298;
        int SDAR_X28_PARAMETERS = 299;

        int X40_BAR = 300;
        int X40_ANTENNA = 301;
        int X40_AIM_1 = 302;
        int X40_AIM_2 = 303;
        int X40_AUDIO_PRESENCE = 304;
        int X40_SIG_QLTY_SIGNAL_STRENGTH = 305;
        int X40_SIG_QLTY_TUNER_STATUS = 306;
        int X40_SIG_QLTY_ENS_A_LOCK_STATUS = 307;
        int X40_SIG_QLTY_ENS_B_LOCK_STATUS = 308;
        int X40_SIG_QLTY_BERS1 = 309;
        int X40_SIG_QLTY_BERS2 = 310;
        int X40_SIG_QLTY_BERT = 311;
        int X40_SIG_QLTY_C_N_S1A = 312;
        int X40_SIG_QLTY_C_N_S1B = 313;
        int X40_SIG_QLTY_C_N_S2A = 314;
        int X40_SIG_QLTY_C_N_S2B = 315;
        int X40_SIG_QLTY_RSW = 316;
        int X40_SIG_QLTY_RSS = 317;
        int X40_SIG_QLTY_RST = 318;
        int X40_SIG_QLTY_RSSI = 319;
        int X40_OVR_QLTY_RECEIVER_STATE = 320;
        int X40_OVR_QLTY_OBERS1A = 321;
        int X40_OVR_QLTY_OBERS1B = 322;
        int X40_OVR_QLTY_OBERS2A = 323;
        int X40_OVR_QLTY_OBERS2B = 324;
        int X40_OVR_QLTY_OBERTA = 325;
        int X40_OVR_QLTY_OBERTB = 326;
        int X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A = 327;
        int X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A = 328;
        int X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A = 329;
        int X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B = 330;
        int X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B = 331;
        int X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B = 332;
        int SDAR_MODULE_TYPE_ID_A_B_C = 333;
        int SDAR_MODULE_HW_REV_A_B_C = 334;
        int SDAR_MODE_SW_REV_MAJOR_MINOR_INC = 335;
        int SDAR_SXI_REV_MAJOR_MINOR_INC = 336;
        int SDAR_BB_REV_MAJOR_MINOR_INC = 337;
        int SDAR_H_DED_REV_MAJOR_MINOR_INC = 338;
        int SDAR_RF_REV_MAJOR_MINOR_INC = 339;
        int X40_RADIO_CAPABILITY = 340;

        int X28_HB_BARS = 341;
        int X28_HB_ANTENNA = 342;
        int X28_HB_AIM1 = 343;
        int X28_HB_AIM2 = 344;
        int X28_HB_AUDIO_PRESENCE = 345;
        int X28_HB_SIGNAL = 346;
        int X28_HB_SIGNAL_STRENTH = 347;
        int X28_HB_TUNER_STATUS = 348;
        int X28_HB_RFAGC_BACK_OFF = 349;
        int X28_HB_IFAGC_BACK_OFF = 350;
        int X28_HB_LOCK_STATUS_A = 351;
        int X28_HB_LOCK_STATUS_B = 352;
        int X28_HB_O_LOCK_STATUS = 353;
        int X28_HB_BER_SAT_1A = 354;
        int X28_HB_BER_SAT_2A = 355;
        int X28_HB_BER_TERR_A = 356;
        int X28_HB_BER_SAT_1B = 357;
        int X28_HB_BER_SAT_2B = 358;
        int X28_HB_BER_TERR_B = 359;
        int X28_HB_OBER_SAT_1A = 360;
        int X28_HB_OBER_SAT_2A = 361;
        int X28_HB_OBER_TERR_A = 362;
        int X28_HB_OBER_SAT_1B = 363;
        int X28_HB_OBER_SAT_2B = 364;
        int X28_HB_OBER_TERR_B = 365;
        int X28_HB_CN_SATL_1A = 366;
        int X28_HB_CN_SATL_2A = 367;
        int X28_HB_CN_TERR_A = 368;
        int X28_HB_CN_SATL_1B = 369;
        int X28_HB_CN_SATL_2B = 370;
        int X28_HB_CN_TERR_B = 371;
        int X28_HB_RS_WORD_ERROR_RATE = 372;
        int X28_HB_RS_WORD_ERROR_RATE_A = 373;
        int X28_HB_RS_WORD_ERROR_RATE_SAT_A = 374;
        int X28_HB_RS_WORD_ERROR_RATE_TERR_A = 375;
        int X28_HB_RS_CORR_WORD_RATE_SAT_A = 376;

        int X28_HB_RS_WORD_ERROR_RATE_B = 377;
        int X28_HB_RS_WORD_ERROR_RATE_SAT_B = 378;
        int X28_HB_RS_WORD_ERROR_RATE_TERR_B = 379;
        int X28_HB_RS_CORR_WORD_RATE_SAT_B = 380;
        int X28_HB_RS_CORR_WORD_RATE_TERR_B = 381;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A = 382;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A = 383;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A = 384;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A = 385;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B = 386;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B = 387;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B = 388;
        int X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B = 389;
        int X28_HB_REFERENCE_FREQ_OFFSET = 390;
        int X28_HB_RSSI = 391;
        int X28_HB_DEMOD_FREQ_SAT_1A = 392;
        int X28_HB_DEMOD_FREQ_SAT_2A = 393;
        int X28_HB_DEMOD_FREQ_TERR_A = 394;
        int X28_HB_DEMOD_FREQ_SAT_1B = 395;
        int X28_HB_DEMOD_FREQ_SAT_2B = 396;
        int X28_HB_DEMOD_FREQ_TERR_B = 397;

        int X28_LB_BARS = 398;
        int X28_LB_ANTENNA = 399;
        int X28_LB_AIM1 = 400;
        int X28_LB_AIM2 = 401;
        int X28_LB_AUDIO_PRESENCE = 402;
        int X28_LB_SIGNAL = 403;
        int X28_LB_SIGNAL_STRENTH = 404;
        int X28_LB_TUNER_STATUS = 405;
        int X28_LB_RFAGC_BACK_OFF = 406;
        int X28_LB_IFAGC_BACK_OFF = 407;
        int X28_LB_LOCK_STATUS = 409;
        int X28_LB_O_LOCK_STATUS = 410;
        int X28_LB_BER_SAT_1A = 411;
        int X28_LB_BER_SAT_2A = 412;
        int X28_LB_BER_TERR_A = 413;
        int X28_LB_OBER_PIPE_5 = 414;
        int X28_LB_CN_SATL_1A = 415;
        int X28_LB_CN_SATL_2A = 416;
        int X28_LB_CN_TERR_A = 417;
        int X28_LB_RS_WORD_ERROR_RATE = 418;
        int X28_LB_RS_CORR_ERROR_RATE = 419;
        int X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0 = 420;
        int X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1 = 421;
        int X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2 = 422;
        int X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3 = 423;
        int X28_LB_REFERENCE_FREQ_OFFSET = 424;
        int X28_LB_RSSI = 425;
        int X28_LB_DEMOD_FREQ_SAT_1A = 426;
        int X28_LB_DEMOD_FREQ_SAT_2A = 427;
        int X28_LB_DEMOD_FREQ_TERR_A = 428;
        int X28_RADIO_STRING = 429;
        int X28_IVSM_ID = 430;
        int X28_MODULE_ID = 431;
        int X28_TUNER_ID = 432;
        int X28_MODULE_VER = 433;
        int X28_TUNER_VER = 434;
        int X28_COPFW_VER_A = 435;
        int X28_COPFW_VER_B = 436;
        int X28_COPFW_VER_C = 437;
        int X28_COPFW_VER = 438;
        int X28_SXI_8_VER_A = 439;
        int X28_SXI_8_VER_B = 440;
        int X28_CAPABILITIES = 441;
        int X28_PRODUCTION_DATA = 442;
        int X28_TUNER_FW_VERSION_A = 443;
        int X28_TUNER_FW_VERSION_B = 444;


        int X28_HB_LK_STS_O_PIPE_A = 445;
        int X28_HB_LK_STS_O_PIPE_B = 456;
        int X28_HB_LK_STS_O_S1_A_TDM = 457;
        int X28_HB_LK_STS_O_S1_B_TDM = 458;
        int X28_HB_LK_STS_O_S2_A_TDM = 459;
        int X28_HB_LK_STS_O_S2_B_TDM = 460;
        int X28_HB_LK_STS_O_TA_TDM = 461;
        int X28_HB_LK_STS_O_TB_TDM = 462;
        int X28_HB_LK_STS_O_RAW_VALUE = 463;

        int X28_LB_LK_STS_O_PIPE = 464;
        int X28_LB_LK_STS_O_S1_A_TDM = 466;
        int X28_LB_LK_STS_O_S2_A_TDM = 468;
        int X28_LB_LK_STS_O_TA_TDM = 470;
        int X28_LB_LK_STS_O_RAW_VALUE = 472;


        int X28_HB_LK_STS_A_S1_QPSK = 473;
        int X28_HB_LK_STS_A_S2_QPSK = 474;
        int X28_HB_LK_STS_A_S1_TDM = 475;
        int X28_HB_LK_STS_A_S2_TDM = 476;
        int X28_HB_LK_STS_A_TERR_MCM = 477;
        int X28_HB_LK_STS_A_TERR_TDM = 478;
        int X28_HB_LK_STS_A_RAW_VALUE = 479;


        int X28_HB_LK_STS_B_S1_QPSK = 480;
        int X28_HB_LK_STS_B_S2_QPSK = 481;
        int X28_HB_LK_STS_B_S1_TDM = 482;
        int X28_HB_LK_STS_B_S2_TDM = 483;
        int X28_HB_LK_STS_B_TERR_MCM = 484;
        int X28_HB_LK_STS_B_TERR_TDM = 485;
        int X28_HB_LK_STS_B_RAW_VALUE = 486;

        int X28_LB_LK_STS_S1_QPSK = 487;
        int X28_LB_LK_STS_S2_QPSK = 488;
        int X28_LB_LK_STS_S1_TDM = 489;
        int X28_LB_LK_STS_S2_TDM = 490;
        int X28_LB_LK_STS_TERR_MCM = 491;
        int X28_LB_LK_STS_TERR_TDM = 492;
        int X28_LB_LK_STS_RAW_VALUE = 493;

        int X28_HB_TNR_ANT_DETECT = 494;
        int X28_HB_TNR_ANT_OVER = 495;
        int X28_HB_TNR_ANT_UNDER = 496;
        int X28_HB_TNR_IF_AGC = 497;
        int X28_HB_TNR_PL_LOCK = 498;
        int X28_HB_TNR_PLUSE_BLOCKER = 499;
        int X28_HB_TNR_RF_AGC = 500;
        int X28_HB_TNR_RAW_VALUES = 501;

        int X28_LB_TNR_ANT_DETECT = 502;
        int X28_LB_TNR_ANT_OVER = 503;
        int X28_LB_TNR_ANT_UNDER = 504;
        int X28_LB_TNR_IF_AGC = 505;
        int X28_LB_TNR_PL_LOCK = 506;
        int X28_LB_TNR_PLUSE_BLOCKER = 507;
        int X28_LB_TNR_RF_AGC = 508;
        int X28_LB_TNR_RAW_VALUES = 509;

        int X28_HB_RS_CORR_WORD_RATE_TERR_A = 510;
        int X28_TUNER_FW_VERSION_C = 511;

        int  SDAR_HARDWARE_VER_X40 = 512;
        int  SDAR_FIRMWARE_VER_X40 = 513;
        int  SDAR_COP_FIRMWARE_VER_X28 = 514;
        int  SDAR_CAP_FIRMWARE_VER_X28 = 515;
        int X40_SIG_QLTY_TF = 516;

        //FOTA_STATUS
        int FOTA_CLIENT_SW_VERSION = 518;
        int FOTA_SERVER_CONNECTION_STATUS = 519;
        int DOWNLOAD_HISTORY_INCLUDING_ERROR_HISTORY = 520;
    }

    /**
     * Id for EngMode View Margins.
     */
    public @interface EngModeDetailListParam {
        int MARGIN_TOP = 20;
        int MARGIN_LEFT = 48;
        int MARGIN_RIGHT = 10;
    }

    /**
     * All Usb device controller constants will be added here.
     */
    public @interface UsbDeviceController {
        int MEDIAHUB_UDC = 0;
        int BUILT_IN_UDC = 1;
    }

    /**
     * All FmTunerAfStatus constants will be added here.
     */
    public @interface FmTunerAfStatus {
        int AF_STATUS_ONE = 1;
        int AF_STATUS_TWO = 2;
        int AF_STATUS_THREE = 3;
    }
    /**
     * All property button type constants will be added here.
     */
    public @interface ButtonType {
        int TOGGLE = 0;
        int ARROW = 1;
        int DEFAULT = 2;
        int SELECTOR = 3;
        int DISPLAY = 4;
        int RADIO = 5;
        int CAMERAMODE_SELECTOR = 6;
        int CAMERAMODE_BUTTONLAYOUT = 7;
        int SELECT = 8;
    }

    /**
     * All Common Unit type constants will be added here.
     */
    @IntDef ({

            CommonUnit.ON,
            CommonUnit.OFF,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CommonUnit {
        int ON = 0;
        int OFF = 1;
    }

    /**
     * All  unit constants will be added here.
     */

    @IntDef({
            Units.INVALID,
            Units.KHZ,
            Units.DBUV,
            Units.MHZ,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Units {
        int INVALID = -1;
        int KHZ = 1;
        int DBUV = 3;
        int MHZ = 4;
    }

    /**
     * Id for EngMode List Item.
     */
    public @interface ToggleSelection {
        int CHECKED = 1;
        int NOT_CHECKED = 0;
    }

    /**
     * Id for EngMode List Item.
     */
    public @interface DiagMode {
        int ENGMODE = 1;
    }

    /**
     * Id for EngMode List Item.
     */
    public @interface SequenceNum {
        int ENGMODE = 1;
        int DABTUNER = 2;
        int MWTUNER = 3;
    }

    /**
     * Id for Language.
     */
    @IntDef({
            LanguageId.ITALIAN,
            LanguageId.DEUTSCH,
            LanguageId.ENGLISH,
            LanguageId.ESPANOL,
            LanguageId.FRANCAIS,
            LanguageId.PORTUGUES,
            LanguageId.POLISH,
            LanguageId.DUTCH,
            LanguageId.BRAZILIAN,
            LanguageId.TURKISH,
            LanguageId.MEXICAN,
            LanguageId.ENGLISH_US,
            LanguageId.CANADIAN,
            LanguageId.RUSSIAN,
            LanguageId.CHINESE,
            LanguageId.JAPANESE,
            LanguageId.KOREAN,
            LanguageId.ARABIC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LanguageId {
        int ITALIAN = 1500;
        int DEUTSCH = 1501;
        int ENGLISH = 1502;
        int ESPANOL = 1503;
        int FRANCAIS = 1504;
        int PORTUGUES = 1505;
        int POLISH = 1506;
        int DUTCH = 1507;
        int BRAZILIAN = 1508;
        int TURKISH = 1509;
        int MEXICAN = 1510;
        int ENGLISH_US = 1511;
        int CANADIAN = 1512;
        int RUSSIAN = 1513;
        int CHINESE = 1514;
        int JAPANESE = 1515;
        int KOREAN = 1516;
        int ARABIC = 1517;
    }

    /**
     * Id for Locale.
     */
    @StringDef({
            LocaleId.ITALIAN,
            LocaleId.DEUTSCH,
            LocaleId.ENGLISH,
            LocaleId.ESPANOL,
            LocaleId.FRANCAIS,
            LocaleId.PORTUGUES,
            LocaleId.POLISH,
            LocaleId.DUTCH,
            LocaleId.BRAZILIAN,
            LocaleId.TURKISH,
            LocaleId.MEXICAN,
            LocaleId.ENGLISH_US,
            LocaleId.CANADIAN,
            LocaleId.RUSSIAN,
            LocaleId.CHINESE,
            LocaleId.JAPANESE,
            LocaleId.KOREAN,
            LocaleId.ARABIC
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface LocaleId {
        String ITALIAN = "it";
        String DEUTSCH = "el";
        String ENGLISH = "en_";
        String ESPANOL = "es";
        String FRANCAIS = "fr";
        String PORTUGUES = "pt";
        String POLISH = "pl";
        String DUTCH = "nl";
        String BRAZILIAN = "pt_";
        String TURKISH = "tr";
        String MEXICAN = "es_";
        String ENGLISH_US = "en";
        String CANADIAN = "fr_";
        String RUSSIAN = "ru";
        String CHINESE = "zh";
        String JAPANESE = "ja";
        String KOREAN = "ko";
        String ARABIC = "ar";
    }

    /**
     * Constant defined for language locale.
     */
    public enum LanguageLocale {
        ITALIAN("it", ""),
        DEUTSCH("el", ""),
        ENGLISH("en_", ""),
        ESPANOL("es", "ES"),
        FRANCAIS("fr", ""),
        PORTUGUES("pt", ""),
        POLISH("pl", ""),
        DUTCH("nl", ""),
        BRAZILIAN("pt", "BR"),
        TURKISH("tr", ""),
        MEXICAN("es", "MX"),
        ENGLISH_US("en", "US"),
        CANADIAN("fr", "CA"),
        RUSSIAN("ru", ""),
        CHINESE("zh", ""),
        JAPANESE("ja", ""),
        KOREAN("ko", ""),
        ARABIC("ar", "");
        private String mLanguageCode;
        private String mCountryCode;
        LanguageLocale(String languageCode, String countryCode) {
            this.mLanguageCode = languageCode;
            this.mCountryCode = countryCode;
        }

        public Locale getLocale() {
            return new Locale(mLanguageCode, mCountryCode);
        }
    }

    /**
     * Constants for Antenna Connection Status
     */
    @StringDef({
            AntennaStatus.ANTENNA_STATUS_NORMAL,
            AntennaStatus.ANTENNA_STATUS_OPEN,
            AntennaStatus.ANTENNA_STATUS_SHORT_GROUND,
            AntennaStatus.ANTENNA_STATUS_SHORT_BATTERY,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AntennaStatus {
        String ANTENNA_STATUS_NORMAL = "Normal";
        String ANTENNA_STATUS_OPEN = "Open";
        String ANTENNA_STATUS_SHORT_GROUND = "Short to Ground";
        String ANTENNA_STATUS_SHORT_BATTERY = "Short to Batt";
        String INVALID = "--";
    }

    /**
     * Constants for Antenna Connection Status
     */
    @IntDef({
            RadioAntennaStatus.ANTENNA_STATUS_NORMAL,
            RadioAntennaStatus.ANTENNA_STATUS_OPEN,
            RadioAntennaStatus.ANTENNA_STATUS_SHORT_GROUND,
            RadioAntennaStatus.ANTENNA_STATUS_SHORT_BATTERY,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioAntennaStatus {
        int ANTENNA_STATUS_NORMAL = 0;
        int ANTENNA_STATUS_OPEN = 1;
        int ANTENNA_STATUS_SHORT_GROUND = 2;
        int ANTENNA_STATUS_SHORT_BATTERY = 3;
        int INVALID = -1;
    }

    /**
     * Id for Band type.
     */
    public @interface Band {
        int BAND_AM = 0;
        int BAND_FM = 1;
    }

    /**
     * Id for Write Status
     */
    public @interface WriteStatus {
        int WRITE_USER_SETTING = 1;
        int WRITE_USER_PROFILE = 2;
        int WRITE_USER_PROXY = 3;
        int WRITE_ENGMODESETTINGS = 4;
        int WRITE_DEVLOG = 5;
        int RESTORE_USER_SETTING_DATA = 6;
    }


    /**
     * Constants for region.
     */
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Region {
        int REGION_VENDOR_START = 1000;
        int REGION_VENDOR_AUSTRALIA = REGION_VENDOR_START + 4;
        int REGION_VENDOR_BRAZIL = REGION_VENDOR_START + 9;
        int REGION_VENDOR_CHINA =  REGION_VENDOR_START + 7;
        int REGION_VENDOR_END = 1999;
        int REGION_VENDOR_EUROPE =  REGION_VENDOR_START + 1;
        int REGION_VENDOR_JAPAN = REGION_VENDOR_START + 6;
        int REGION_VENDOR_NORTH_AMERICA = REGION_VENDOR_START + 2;
        int REGION_VENDOR_ROW = REGION_VENDOR_START + 5;
        int REGION_VENDOR_SOUTH_AMERICA = REGION_VENDOR_START + 3;
        int REGION_VENDOR_SOUTH_KOREA = REGION_VENDOR_START + 8;
    }

    /**
     * Constants for Antenna Connection Status
     */
    @StringDef({
            RegionName.AUSTRALIA,
            RegionName.BRAZIL,
            RegionName.CHINA,
            RegionName.EUROPE,
            RegionName.VENDOR_JAPAN,
            RegionName.NORTH_AMERICA,
            RegionName.ROW,
            RegionName.SOUTH_AMERICA,
            RegionName.SOUTH_KOREA,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RegionName {
        String AUSTRALIA = "Australia";
        String BRAZIL = "Brazil";
        String CHINA = "China";
        String EUROPE = "Europe";
        String VENDOR_JAPAN = "Japan";
        String NORTH_AMERICA = "North America";
        String ROW = "Row";
        String SOUTH_AMERICA = "South America";
        String SOUTH_KOREA = "South Korea";
    }

    public @interface ColorConst {

        String COLOR_BASE = "color_base";
        String COLOR_DIVIDER = "color_divider";
        String COLOR_SELECTED = "color_selected";

    }


    /**
     * Constants for Vehicle proxy.
     */
    @StringDef({
            VehicleProxy.VEHICLE_MODEL,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String VEHICLE_MODEL = "VEHICLE_MODEL";
    }

    /**
     * Constants for vehicle model.
     */
    @StringDef({
            VehicleModel.TORO,
            VehicleModel.STRADA,
            VehicleModel.BEV,
            VehicleModel.TORO_MCA,
            VehicleModel.CHEROKEE,
            VehicleModel.RENEGADE,
            VehicleModel.MX,
            VehicleModel.DUCATO,
            VehicleModel.TIPO,
            VehicleModel.VEHICLE_363,
            VehicleModel.VEHICLE_376,
            VehicleModel.DUV598,
            VehicleModel.VEHICLE_DS,
            VehicleModel.VEHICLE_RU,
            VehicleModel.PROMASTER,
            VehicleModel.INVALID
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String TORO = "Toro";
        String STRADA = "Strada";
        String BEV = "500BEV";
        String TORO_MCA = "Toro MCA";
        String CHEROKEE = "G.Cherokee";
        String RENEGADE = "Renegade";
        String MX = "Compass";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String VEHICLE_363 = "363";
        String VEHICLE_376 = "376";
        String DUV598 = "598";
        String VEHICLE_DT = "DT";
        String VEHICLE_DJD2 = "DJ/D2";
        String VEHICLE_DS = "DS";
        String VEHICLE_RU = "RU";
        String PROMASTER = "637MCA";
        String INVALID = "Invalid";
    }
}