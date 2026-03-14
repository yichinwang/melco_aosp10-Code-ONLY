/**
 * @file        Constants.java
 * @brief       This class is for saving constants common to Service and HMI apps accessing this
 *              service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.constants;

import android.os.Environment;
import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;

/**
 * @brief This class is for saving constants common to Service and HMI apps accessing this service.
 */
public final class Constants {
    public static final String TAG = "MediaService";
    public static final int AIDL_NOTIFY_TRACK_CHANGE = 1;
    public static final int AIDL_NOTIFY_SOURCE_CHANGE = 2;
    public static final int AIDL_NOTIFY_PROGRESS_UPDATE = 3;
    public static final int AIDL_NOTIFY_PLAY_STATUS = 4;
    public static final int AIDL_NOTIFY_CONNECTION_STATUS = 5;
    public static final int AIDL_NOTIFY_SOURCE_STATE_INFO = 6;
    public static final int AIDL_NOTIFY_ERROR_STATUS = 7;
    public static final int AIDL_NOTIFY_FAVORITE_CHANGE = 8;
    public static final int AIDL_NOTIFY_DB_ERROR = 9;
    public static final int AIDL_NOTIFY_REPEAT_STATUS = 10;
    public static final int AIDL_NOTIFY_SHUFFLE_STATUS = 11;
    public static final int AIDL_NOTIFY_INDEXING_STATUS = 12;
    public static final int AIDL_NOTIFY_CATEGORY_LIST_ITEMS = 13;
    public static final int AIDL_NOTIFY_FOLDER_LIST_ITEMS = 14;
    public static final int AIDL_NOTIFY_COVER_ART_PATH = 15;
    public static final int AIDL_NOTIFY_SERVICE_READY = 16;
    public static final int AIDL_NOTIFY_DD_JUDGEMENT_STATE = 17;
    public static final int AIDL_NOTIFY_PERSONAL_ACCOUNT_CHANGE = 18;
    public static final int AIDL_NOTIFY_BROWSE_LIST_SIZE = 19;
    public static final int AIDL_NOTIFY_CURRENT_TRACK_LIST_ITEMS = 20;
    public static final int AIDL_NOTIFY_MUTE_STATE = 21;
    public static final int AIDL_NOTIFY_CAMERA_STATE = 22;
    public static final int AIDL_NOTIFY_VOLUME_CHANGE = 23;
    public static final int AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE = 24;
    public static final int NOTIFY_CHARACTER_CANDIDATES = 25;
    public static final int SET_SONG_TO_PLAYER = 26;
    public static final int AIDL_NOTIFY_ALL_VOLUME_LEVEL = 27;
    public static final int AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE = 28;
    public static final int SKIP_ON_COMPLETION = 29;
    public static final int AIDL_NOTIFY_TOP_ACTIVITY = 30;
    public static final int AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED = 31;
    public static final int AIDL_NOTIFY_SOURCE_CHANGE_REQUESTED = 32;
    public static final int AIDL_NOTIFY_EMERGENCY_CALL_STATUS = 33;
    public static final int AIDL_NOTIFY_A2DP_STATUS = 34;
    public static final int AIDL_NOTIFY_VOLUME_POPUP_DATA = 35;
    public static final int AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN = 36;
    public static final int AIDL_NOTIFY_DAB_PRESENCE_CHANGED = 37;
    public static final int AIDL_NOTIFY_MEDIA_HMI_IS_LIVE = 38;
    public static final int AIDL_NOTIFY_KEY_SENSE_VOLUME_LIMIT = 39;
    public static final int AIDL_NOTIFY_KEY_SENSE_ENTERTAINMENT_MUTE = 40;
    public static final int AIDL_NOTIFY_KEY_SENSE_POPUP_STATUS = 41;
    public static final int AIDL_NOTIFY_LOCALE_CHANGE = 42;
    public static final int AIDL_NOTIFY_AUTH_STATE_CHANGE = 43;
    public static final int AIDL_NOTIFY_ALEXA_PRESENCE_CHANGE = 44;
    public static final int AIDL_NOTIFY_MSP_LOGO_PATH = 45;
    public static final int AIDL_NOTIFY_CONTROLLER_CHANGED = 46;
    public static final int AIDL_NOTIFY_THUMB_DOWN_STATE = 47;
    public static final int AIDL_NOTIFY_THUMB_UP_STATE = 48;
    public static final int AIDL_NOTIFY_CONFIGURATION_CHANGE = 49;
    public static final int SKIP_ON_COMPLETION_DELAY = 2000;
    public static final int USB_DEVICE_INDEX_ZERO = 0;
    public static final int USB_DEVICE_INDEX_ONE = 1;
    public static final int USB_DEVICE_INDEX_TWO = 2;
    public static final int USB_DEVICE_COUNT_THREE = 3;
    public static final int CONVERT_TO_SECOND = 1000;
    public static final int DEFAULT_SONG_ID = 0;
    public static final String DEFAULT_VALUE_ZERO = "0";
    public static final String DEFAULT_SOURCE_NUMBER = "DEFAULT_SOURCE_NUMBER";
    public static final int FILE_NOT_SUPPORT_ERROR = 1;
    public static final int UNKNOWN_ERROR = 2;
    public static final int USB_INDEX_DEFAULT_VALUE = 0;
    public static final String MEDIA_FILE_ERROR_DURATION = "0";
    public static final String MEDIA_COVER_ART = "CoverArt.jpg";
    public static final String MEDIA_COVER_ART_TEMP = "CoverArtTemp.jpg";
    public static final int ALBUM_ART_ACTUAL_WIDTH = 250;
    public static final int ALBUM_ART_ACTUAL_HEIGHT = 250;
    public static final int ALBUM_ART_QUALITY = 40;
    public static final String MEDIA_COVER_ART_DIRECTORY = "/sdcard/CoverArts";
    public static final String MEDIA_COVER_ART_DIR = "CoverArt";
    public static final String MEDIA_MSP_LOGO_DAY = "MspLogoDay.jpg";
    public static final String MEDIA_MSP_LOGO_NIGHT = "MspLogoNight.jpg";
    public static final String PATH_DELIMITER = "/";
    public static final int MINIMUM_SECONDS_TO_SKIP_CURRENT_SONG = 3000;
    public static final int DEFAULT_MEDIA_VOLUME = 25;
    public static final int AVRCP_CONTROLLER = 12;
    public static final int DATABASE_UPDATE_FAILED = -1;
    public static final int SEEK_SKIP_TIME = 8000;
    public static final float MAX_VOLUME = 1.0F;
    public static final float MIN_VOLUME = 0.25F;
    public static final int INVALID_VALUE = -1;
    public static final String DEFAULT_INVALID_VALUE = "-1";
    public static final int KEY_EVENT_UP = 1;
    public static final int METADATA_KEY_DURATION = 9;
    public static final int NAFTA_CONFIGURATION = 1;
    public static final int GLOBAL_CONFIGURATION = 0;
    public static final String TAG_CONFIGURATION = "Configuration";
    public static final String CONFIG_TEXT = "-1";
    public static final String DEFAULT_METADATA_VALUE = "unknown";
    public static final String DEFAULT_DEVICE_NAME = "unknown";
    public static final String DEFAULT_FILE_NAME = "";
    public static final String DEFAULT_SONG_DURATION = "0";
    public static final String USB_GROUP1 = "1";
    public static final String USB_GROUP2 = "2";
    public static final int DEFAULT_CATEGORY_MAP_SIZE = 1;
    public static final int DEFAULT_INT_VALUE_ZERO = 0;
    public static final int DEFAULT_INT_VALUE_ONE = 1;
    public static final int DEFAULT_INT_VALUE_TWO = 2;
    public static final int DEFAULT_INT_VALUE_THREE = 3;
    public static final int INDEX_ZERO = 0;
    public static final int INDEX_ONE = 1;
    public static final int INDEX_FIVE = 5;
    public static final int INDEX_SIX = 6;
    public static final float DEFAULT_ELAPSED_TIME_VALUE_ZERO = 0;
    public static final int MEDIA_SRV_INIT_RECOVER_TIMEOUT = 25000;
    public static final float INVALID_VALUE_FLOAT = -1;
    public static final float MAX_ELAPSED_TIME = 36000000.000F;
    public static final double CONVERT_EPOC_TO_SECONDS = 1000;
    public static final int DISABLE_CONFIRMATION_TONE_TIMEOUT = 300;
    public static final int TOP_ACTIVITY_UPDATE_DELAY = 300;
    public static final int DELAY_GET_CMS_BINDER_RETRY = 1000;
    public static final int REQUEST_AMM_TIMEOUT = 250;
    public static final int FX_KEY_CLICK = 0;
    public static final int FX_KEYPRESS_INVALID = 9;
    public static final int MEDIA_ERROR_FILE_FORMAT_ERROR = -38;
    public static final int HUB_VID_2996 = 0x2996;
    public static final int HUB_PID_0117 = 0x0117;
    public static final int HUB_VID_424 = 0x0424;
    public static final int HUB_PID_4912 = 0x04912;
    public static final int HUB_PID_4916 = 0x04916;
    public static final int HUB_PID_14E = 0x014e;
    public static final float BALANCE_CENTER_POINT = 258;
    public static final float FADE_CENTER_POINT = 240;
    public static final int DEFAULT_BALANCE_FADE_VALUE = 0;
    public static final int KEY_PRESS_DOWN = 1;
    public static final int KEY_PRESS_RELEASE = 0;
    public static final int DEFAULT_OFFSET = 0;
    public static final int DEFAULT_IN_SAMPLE_SIZE = 1;
    public static final int FWD_REW_SEEK_TIME = 15000;
    public static final int SIRI_MUTE_STATE_DELAY = 1000;
    public static final String DEFAULT_SERIAL_NUMBER = "";
    public static final String CHARACTERS = "0123456789qwertyuiopasdfghjklzxcvbnm@#$%&*()+-!~':?, "
            + "./\"<>|^[]{}¿⊙¤°€¥£¢¡®©_ˊˋ˙﹔÷±=;+×\\•`´";
    public static final String DEFAULT_SEARCH_CHARACTER_CANDIDATES = "";
    public static final String EMPTY_STRING = "";
    public static final String FILE_PATH = Environment.getExternalStorageDirectory()
            + "/config_file.txt";

    /**
     * Constant to keep language xml file name
     */
    public static final String LANGUAGE_XML_FILE = "categories_lang.xml";

    /**
     * Constant to indicate service package name
     */
    public static final String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.mediaservice";

    /**
     * Constant to indicate service class name
     */
    public static final String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.mediaservice.MediaService";

    /**
     * Constant to indicate hmi intent action
     */
    public static final String MEDIA_SERVICE_BROADCAST_ACTION
            = "com.mitsubishielectric.ahu.appservice.media.ACTION_MEDIA_SERVICE_BROADCAST";

    /**
     * Constants for Personal Account
     */
    public static final int PERSONAL_ACCOUNT_UPDATE_FAILED = 0;
    public static final int PERSONAL_ACCOUNT_NO_CHNAGE = 1;
    public static final int PERSONAL_ACCOUNT_UPDATE_SUCCEED = 2;
    public static final int PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED = 21;

    /**
     * Constants related to URI's exposed to other modules
     */
    public static final String PA_PROVIDER_NAME = "com.mitsubishielectric.ahu"
            + ".appservice.personalaccountservice.data.database.PersonalAccountProvider";
    public static final String PATH_MEDIA = "media";
    public static final String PATH_RADIO = "radio";
    public static final String PATH_ACCOUNT = "account";
    /**
     * Constant to indicate data key column in account data table
     */
    public static final String COLUMN_DATA_KEY = "data_key";

    /**
     * Constant to indicate data value in account data table
     */
    public static final String COLUMN_DATA_VALUE = "data_value";

    /**
     * Constant to indicate account name in account data table
     */
    public static final String COLUMN_ACCOUNT_NAME = "account_name";

    /**
     * Constant to indicate character /
     */
    public static final String SLASH = "/";

    /**
     * Constant to indicate CONTENT content://
     */
    public static final String CONTENT = "content://";

    /**
     * Constant to indicate url for personal account
     */
    public static final String URL_PATH_MEDIA = CONTENT + PA_PROVIDER_NAME + SLASH + PATH_MEDIA;
    public static final String URL_PATH_RADIO = CONTENT + PA_PROVIDER_NAME + SLASH + PATH_RADIO;
    public static final String URL_PATH_ACCOUNT = CONTENT + PA_PROVIDER_NAME + SLASH + PATH_ACCOUNT;

    /**
     * Constants to indicate the keys for saving personal account details
     */
    public static final String SOURCE_ORDER_KEY = "source_order";
    public static final String FAVORITE_ORDER_KEY = "favorite_order";
    public static final String LAST_SOURCE_KEY = "last_source_order";
    public static final String SETTINGS_KEY = "settings_values";
    public static final String SETTINGS_SPEED_ADJ_VOL_KEY = "settings_speed_adj_vol";
    public static final String SETTINGS_SURR_SOUND_KEY = "settings_surr_sound";
    public static final String SETTINGS_AUX_VOL_KEY = "settings_aux_vol";
    public static final String SETTINGS_AUTO_PLAY_KEY = "settings_auto_play";
    public static final String SETTINGS_AUTO_ON_RADIO_KEY = "settings_auto_on_radio";
    public static final String SETTINGS_RADIO_OFF_DOOR_KEY = "settings_radio_off_door";
    public static final String SETTINGS_BALANCE = "settings_balance";
    public static final String SETTINGS_VALUES = "settings_values";
    public static final String SETTINGS_FADE = "settings_fade";
    public static final String SETTINGS_BASS = "settings_bass";
    public static final String SETTINGS_MIDDLE = "settings_middle";
    public static final String SETTINGS_TREBLE = "settings_treble";
    public static final String LAST_CL_SOURCE = "last_cl_source";
    public static final String SETTINGS_BAL_PIXEL_POS = "settings_bal_pixel_position";
    public static final String SETTINGS_FADE_PIXEL_POS = "settings_fade_pixel_position";
    public static final String SETTINGS_LOUDNESS = "settings_loudness";
    public static final String SETTINGS_VOL_ADJUST_MEDIA = "settings_volume_adjustment_media";
    public static final String SETTINGS_VOL_ADJUST_PHONE = "settings_volume_adjustment_phone";
    public static final String SETTINGS_VOL_ADJUST_NAVI = "settings_volume_adjustment_navi";
    public static final String SETTINGS_VOL_ADJUST_VR = "settings_volume_adjustment_vr";
    public static final String SETTINGS_VOL_ADJUST_RING = "settings_volume_adjustment_ring";
    public static final String SHORTCUTS_KEY = "custom_shortcuts";
    public static final String PERSONAL_ACNT_KEY_FOR_PRESET = "preset_data";
    public static final String CLOUD_BALANCE_FADE_KEY = "Balance_Fade";
    public static final int PA_MODULE_ID = 1;
    /**
     * Constant value to store the max seek bar value for equalizer.
     */
    public static final int EQUALIZER_MAXVAL = 9;
    /**
     * Constant value to store the min seek bar value for equalizer.
     */
    public static final int EQUALIZER_MINVAL = -9;

    /**
     * Constant value to store the max seek bar value for equalizer.
     */
    public static final int BALANCE_FADE_MAXVAL = 9;
    /**
     * Constant value to store the min seek bar value for equalizer.
     */
    public static final int BALANCE_FADE_MINVAL = -9;

    /**
     * Constants to audio setting values
     */
    @StringDef({SettingValues.OFF, SettingValues.ON, SettingValues.ONE, SettingValues.TWO, SettingValues.THREE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SettingValues {
        String OFF = "0";
        String ON = "1";
        String ONE = "1";
        String TWO = "2";
        String THREE = "3";
    }

    /**
     * Constants to keep action to switch source from devicemanager
     */
    public static final String SHORTCUT_ACTION_SWITCH_SOURCE
            = "com.mitsubishielectric.ahu.appservice.mediaservice.shortcutSourceSwitch";

    /**
     * Constants to keep action to switch source from widget
     */
    public static final String SHORTCUT_SWITCH_SOURCE_ACTION
            = "com.mitsubishielectric.ahu.appservice.mediaservice.shortcutSourceSwitchAction";
    /**
     * Constants to keep action to switch source from widget
     */
    public static final String APP_DRAWER_ACTION_SWITCH_SOURCE
            = "com.mitsubishielectric.ahu.appservice.mediaservice.appDrawerSourceSwitch";

    /**
     * Constant represents bundle key of source switch
     */
    public static final String SOURCE_SWITCH_BUNDLE_KEY = "MEDIA_SOURCE_DATA";

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu"
            + ".appservice.featuresetservice";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String MEDIA_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.app.media";

    /**
     * Constant to store ExplicitIntent key.
     */
    public static final String VEHICLE_EXTRA = "VEHICLE_EXTRA";

    /**
     * Maximum size for album art
     */
    public static final int MAX_ALBUM_ART_SIZE = 524288;

    /**
     * Maximum Pixel Value for album art
     */
    public static final int MAX_ALBUM_ART_PIXEL_VAL = 2250000;

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    public static final int DD_DEFAULT_VALUE = 0;

    /**
     * Constant for keeping nowplaying prefix
     */
    public static final String NOW_PLAYING_PREFIX = "NOW_PLAYING";

    /**
     * Constant for keeping search prefix
     */
    public static final String SEARCH_PREFIX = "SEARCH";

    /**
     * Constant for keeping boolean true
     */
    public static final boolean CONST_TRUE = true;

    /**
     * Constant for keeping boolean false
     */
    public static final boolean CONST_FALSE = false;

    /**
     * Constant for bundle tab position.
     */
    public static final String BUNDLE_TAB_STRING = "BUNDLE_TAB_POSITION";

    /**
     * Constant for keeping max browse depth
     */
    public static final int MAX_BT_BROWSE_DEPTH = 5;

    /**
     * Constant for keeping max browse search item size
     */
    public static final int MAX_BT_BROWSE_SEARCH_ITEM_SIZE = 5;

    /**
     * Variable for holding A2DP error tag value.
     */
    public static final String A2DP_ERROR_TAG = "A2DP_ERROR";

    /**
     * Member variable to store default USB PORT Id
     */
    public static final String MEDIA_HUB_ID = "3-1";

    /**
     * Constant to identify Siriusxm settings available status.
     */
    public static final int SIRIUSXM_SETTINGS_AVAILABLE = 1;

    /**
     * Constant to identify Siriusxm settings not available status.
     */
    public static final int SIRIUSXM_SETTINGS_NOT_AVAILABLE = 0;

    /**
     * Constant to identify DAB settings available status.
     */
    public static final int DAB_SETTINGS_AVAILABLE = 1;

    /**
     * Constant to identify DAB settings not available status.
     */
    public static final int DAB_SETTINGS_NOT_AVAILABLE = 0;

    /**
     * Constant to identify Siriusxm settings tab position.
     */
    public static final int SIRIUSXM_SETTINGS_TAB_POSITION = 3;

    /**
     * Constant value for External Service binder time delay.
     */
    public static final long EXTERNAL_SERVICE_BINDER_HANDLER_DELAY = 1000;

    /**
     * Constant value for siri session time out delay.
     */
    public static final long SIRI_TIMEOUT_DELAY = 3000;

    /**
     * Constant value for siri session time out delay.
     */
    public static final long USB_ONERROR_DELAY = 1000;

    /**
     * Constant value for bt play delay.
     */
    public static final int BT_DELAY_ON_PLAY = 2500;

    /**
     * Variable for holding extra tag name for sending broadcast to hmi application.
     */
    public static final String BROADCAST_HMI_EXTRA = "data";

    /**
     * Variable for holding extra tag name for sending broadcast to hmi application.
     */
    public static final String SCREEN_INFO_BUNDLE_KEY = "isProjection";

    /**
     * Variable for holding extra tag name for sending broadcast to hmi application.
     */
    public static final String PHONE_CALL_BUNDLE_KEY = "isCallActive";

    /**
     * Constant to store bundle extra for shortcut alert id.
     */
    public static final String BUNDLE_WIDGET_SOURCE = "WIDGET_SOURCE";

    /**
     * The projection activity name.
     */
    public static final String PROJECTION_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection";
    /**
     * The media activity name.
     */
    public static final String MEDIA_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.media";

    /**
     * The media activity name.
     */
    public static final String PHONE_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.phone";
    /**
     * The media activity name.
     */
    public static final String LAUNCHER_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.launcher";
    /**
     * The normal rvc activity name.
     */
    public static final String NORMAL_RVC_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.normalrvc";
    /**
     * Variable to denote media broadcast permission.
     */
    public static final String BROADCAST_PERMISSION_MEDIA_SERVICE
            = "com.mitsubishielectric.ahu.appservice.media.ACCESS_MEDIA_SERVICE_BROADCAST";

    /**
     * Constant for keeping authority of file provider.
     */
    public static final String MEDIA_AUTHORITY_FILE_PROVIDER
            = "com.mitsubishielectric.ahu.appservice.mediaservice.fileprovider";

    /**
     * Constant for keeping authority of file provider.
     */
    public static final String MTP_AUTHORITY_FILE_PROVIDER
            = "com.mitsubishielectric.ahu.appservice.mtpservice.fileprovider";

    /**
     * Constant for keeping package name of media application widget.
     */
    public static final String MEDIA_WIDGET_PACKAGE_NAME = "com.mitsubishielectric.ahu.launcher";

    /**
     * Constant for keeping package name of phone service interface.
     */
    public static final String PHONE_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice.phoneservice";

    /**
     * Constant for keeping service class name of phone service.
     */
    public static final String PHONE_SERVICE_CLASS = "com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService";

    /**
     * Variable to store the constant value for alexa app restore action.
     */
    public static final String RESTORE_APP_MANAGER_ACTION = "com.fca.Uconnect.CommonApp.RESTORE_STATUS";

    /**
     * Variable to store the constant value of restore app manager package.
     */
    public static final String RESTORE_APP_MANAGER_PACKAGE = "com.fca.uconnectservice";

    /**
     * Variable to store the constant value of restore app manager class name.
     */
    public static final String RESTORE_APP_MANAGER_CLASS_NAME = "com.fca.uconnectservice.AppManagerService";

    /**
     * Variable to store the alexa app package name.
     */
    public static final String ALEXA_APP_PACKAGE_NAME = "com.fca.uconnect.AlexaInVehicleVoiceAssistantLow";

    /**
     * Constant to hold list data kind
     */
    public static final int MY25_MODEL_YEAR = 25;

    /**
     * Constant for keeping WL_MX_DT_HDCC_RU_DS_MODELS strings.
     */
    private static final String[] WL_BASE_MODELS = new String[]{VehicleModelString.G_CHEROKEE,
        VehicleModelString.COMPASS, VehicleModelString.DUV, VehicleModelString.FASTBACK,
        VehicleModelString.DT, VehicleModelString.HDCC, VehicleModelString.RU, VehicleModelString.DS };
    /**
     * Constant for keeping BEV_DUCATO_MODELS strings.
     */
    private static final String[] BEV_BASE_MODELS = new String[]{VehicleModelString.BEV,
        VehicleModelString.DUCATO, VehicleModelString.MOBI, VehicleModelString.TIPO,
        VehicleModelString.PROMASTER };

    /**
     * Constant for keeping TORO_MCA_DUCATO_MODELS strings.
     */
    private static final String[] MCA_BASE_MODELS = new String[]{VehicleModelString.TORO_MCA,
        VehicleModelString.RENEGADE, VehicleModelString.BUV};

    /**
     * Constant for keeping GEN2_MODELS strings.
     */
    private static final String[] GEN2_BASE_MODELS = new String[]{VehicleModelString.TORO_MCA,
        VehicleModelString.RENEGADE, VehicleModelString.BEV, VehicleModelString.DUCATO,
        VehicleModelString.G_CHEROKEE, VehicleModelString.COMPASS, VehicleModelString.DUV,
        VehicleModelString.FASTBACK, VehicleModelString.TIPO, VehicleModelString.PROMASTER };

    /**
     * Constant for keeping GEN3_MODELS strings.
     */
    private static final String[] GEN3_BASE_MODELS = new String[]{VehicleModelString.DT,
        VehicleModelString.HDCC, VehicleModelString.RU, VehicleModelString.DS };

    /**
     * Constant for keeping GEN5_MODELS strings.
     */
    private static final String[] GEN5_BASE_MODELS = new String[]{VehicleModelString.DT};

    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    private Constants() {
    }

    /**
     * All bluetooth Avrcp constants will be added here
     */
    @StringDef({AvrcpBroadcast.ACTION_BROWSE_CONNECTION_STATE_CHANGED,
            AvrcpBroadcast.ACTION_TRACK_EVENT, AvrcpBroadcast.ACTION_FOLDER_LIST,
            AvrcpBroadcast.EXTRA_FOLDER_LIST, AvrcpBroadcast.EXTRA_FOLDER_ID,
            AvrcpBroadcast.EXTRA_FOLDER_BT_ID, AvrcpBroadcast.EXTRA_METADATA,
            AvrcpBroadcast.EXTRA_PLAYBACK, AvrcpBroadcast.MEDIA_ITEM_UID_KEY,
            AvrcpBroadcast.ACTION_PLAYER_SETTING, AvrcpBroadcast.EXTRA_PLAYER_SETTING,
            AvrcpBroadcast.MEDIA_ITEM_PLAYER_SUPP_KEY, AvrcpBroadcast.EXTRA_BOOL_RESULT_ID,
            AvrcpBroadcast.EXTRA_ITEM_COUNT_ID, AvrcpBroadcast.EXTRA_UIDCOUNTER_ID,
            AvrcpBroadcast.EXTRA_CUR_UID_ID, AvrcpBroadcast.ACTION_CHANGE_PATH,
            AvrcpBroadcast.ACTION_NOW_PLAYING_CHANGED, AvrcpBroadcast.ACTION_AVAIL_PLAYER_CHANGED,
            AvrcpBroadcast.ACTION_ADDRESS_PLAYER_CHANGED, AvrcpBroadcast.ACTION_UID_COUNTER_CHANGED,
            AvrcpBroadcast.ACTION_CUR_TRACK_CHANGED, AvrcpBroadcast.ACTIVE_DEVICE_CHANGED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AvrcpBroadcast {
        String ACTION_BROWSE_CONNECTION_STATE_CHANGED =
                "android.bluetooth.avrcp-controller.profile.action.BROWSE_CONNECTION_STATE_CHANGED";
        String ACTION_TRACK_EVENT =
                "android.bluetooth.avrcp-controller.profile.action.TRACK_EVENT";
        String ACTION_FOLDER_LIST =
                "android.bluetooth.avrcp-controller.profile.action.FOLDER_LIST";
        String EXTRA_FOLDER_LIST =
                "android.bluetooth.avrcp-controller.profile.extra.FOLDER_LIST";
        String EXTRA_FOLDER_ID = "com.android.bluetooth.avrcp.EXTRA_FOLDER_ID";
        String EXTRA_FOLDER_BT_ID =
                "com.android.bluetooth.avrcp-controller.EXTRA_FOLDER_BT_ID";
        String EXTRA_METADATA =
                "android.bluetooth.avrcp-controller.profile.extra.METADATA";
        String EXTRA_PLAYBACK =
                "android.bluetooth.avrcp-controller.profile.extra.PLAYBACK";
        String MEDIA_ITEM_UID_KEY = "media-item-uid-key";
        String ACTION_PLAYER_SETTING =
                "android.bluetooth.avrcp-controller.profile.action.PLAYER_SETTING";
        String EXTRA_PLAYER_SETTING =
                "android.bluetooth.avrcp-controller.profile.extra.PLAYER_SETTING";
        String MEDIA_ITEM_PLAYER_SUPP_KEY = "media-item-player_supp-key";
        String EXTRA_BOOL_RESULT_ID =
                "android.bluetooth.avrcp-controller.profile.extra.BOOL_RESULT";
        String EXTRA_ITEM_COUNT_ID =
                "android.bluetooth.avrcp-controller.profile.extra.ITEM_COUNT";
        String EXTRA_UIDCOUNTER_ID =
                "android.bluetooth.avrcp-controller.profile.extra.EXTRA_UIDCOUNTER_ID";
        String EXTRA_CUR_UID_ID =
                "android.bluetooth.avrcp-controller.profile.extra.EXTRA_CUR_UID_ID";
        String ACTION_CHANGE_PATH =
                "android.bluetooth.avrcp-controller.profile.action.ACTION_CHANGE_PATH";
        String ACTION_NOW_PLAYING_CHANGED =
                "android.bluetooth.avrcp-controller.profile.action.ACTION_NOW_PlAYING_CHANGED";
        String ACTION_AVAIL_PLAYER_CHANGED =
                "android.bluetooth.avrcp-controller.profile.action.ACTION_AVAIL_PLAYER_CHANGED";
        String ACTION_ADDRESS_PLAYER_CHANGED =
                "android.bluetooth.avrcp-controller.profile.action.ACTION_ADDRESS_PLAYER_CHANGED";
        String ACTION_UID_COUNTER_CHANGED =
                "android.bluetooth.avrcp-controller.profile.action.ACTION_UID_COUNTER_CHANGED";
        String ACTION_CUR_TRACK_CHANGED =
                "android.bluetooth.avrcp-controller.profile.action.ACTION_CUR_TRACK_CHANGED";
        String ACTIVE_DEVICE_CHANGED =
                "android.bluetooth.avrcp-controller.profile.action.ACTIVE_DEVICE_CHANGED";
        String ACTION_ERROR_STATUS_CODE =
                "com.android.bluetooth.a2dpsink.mbs.action.ERROR_STATUS_CODE";
        String EXTRA_OPERATION_CODE =
                "com.android.bluetooth.a2dpsink.mbs.extra.OPERATION_CODE";
        String EXTRA_ID =
                "com.android.bluetooth.a2dpsink.mbs.extra.ID";
        String EXTRA_STATUS =
                "com.android.bluetooth.a2dpsink.mbs.extra.STATUS";
    }

    /**
     * All bluetooth A2dp constants will be added here
     */
    @StringDef({A2dpActionCommands.ACTION_CUSTOM_ACTION_RESULT, A2dpActionCommands.EXTRA_CUSTOM_ACTION,
            A2dpActionCommands.CUSTOM_ACTION_BROWSE_UP, A2dpActionCommands.CUSTOM_ACTION_SEARCH,
            A2dpActionCommands.CUSTOM_ACTION_GET_PLAY_STATUS_NATIVE })
    @Retention(RetentionPolicy.SOURCE)
    public @interface A2dpActionCommands {
        String ACTION_CUSTOM_ACTION_RESULT =
                "com.android.bluetooth.a2dpsink.mbs.action.CUSTOM_ACTION_RESULT";
        String EXTRA_CUSTOM_ACTION =
                "com.android.bluetooth.a2dpsink.mbs.extra.CUSTOM_ACTION";
        String CUSTOM_ACTION_BROWSE_UP =
                "com.android.bluetooth.a2dpsink.mbs.CUSTOM_ACTION_BROWSE_UP";
        String EXTRA_CUSTOM_ACTION_RESULT =
                "com.android.bluetooth.a2dpsink.mbs.extra.CUSTOM_ACTION_RESULT";
        String CUSTOM_ACTION_SEARCH =
                "com.android.bluetooth.a2dpsink.mbs.CUSTOM_ACTION_SEARCH";
        String EXTRA_NUM_OF_ITEMS =
                "com.android.bluetooth.a2dpsink.mbs.extra.NUM_OF_ITEMS";
        String CUSTOM_ACTION_GET_PLAY_STATUS_NATIVE =
                "com.android.bluetooth.a2dpsink.mbs.CUSTOM_ACTION_GET_PLAY_STATUS_NATIVE";
    }

    /**
     * All source type constants will be added here
     */
    @IntDef({SourceType.NONE, SourceType.RADIO_AM, SourceType.RADIO_FM, SourceType.USB1,
            SourceType.USB2, SourceType.BTA, SourceType.AUX, SourceType.SIRIUS_XM,
            SourceType.CP_PROJECTION, SourceType.AA_PROJECTION,
            SourceType.CL_PROJECTION, SourceType.ALEXA, SourceType.DAB})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SourceType {
        int NONE = -1;
        int RADIO_AM = 0;
        int RADIO_FM = 1;
        int USB1 = 2;
        int USB2 = 3;
        int BTA = 4;
        int AUX = 5;
        int SIRIUS_XM = 6;
        int CP_PROJECTION = 7;
        int AA_PROJECTION = 8;
        int CL_PROJECTION = 9;
        int ALEXA = 10;
        int DAB = 1003;
    }

    /**
     * All service type constants will be added here
     */
    @StringDef({ServiceType.INVALID, ServiceType.USB_MSC1, ServiceType.USB_MSC2, ServiceType.BTA,
            ServiceType.USB_MTP1, ServiceType.IPOD1, ServiceType.AUX, ServiceType.AM,
            ServiceType.FM, ServiceType.SIRIUSXM, ServiceType.USB_MTP2, ServiceType.USB_PROJECTION1,
            ServiceType.USB_PROJECTION2, ServiceType.CP_PROJ_SRV, ServiceType.AA_PROJ_SRV,
            ServiceType.CL_PROJ_SRV, ServiceType.ALEXA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ServiceType {
        String INVALID = "INVALID";
        String USB_MSC1 = "USB_MSC1-P";
        String USB_MSC2 = "USB_MSC2-P";
        String USB_MTP1 = "USB_MTP1-P";
        String USB_MTP2 = "USB_MTP2-P";
        String IPOD1 = "IPOD1-P";
        String IPOD2 = "IPOD2-P";
        String AUX = "AUX";
        String BTA = "BTA";
        String AM = "AM";
        String FM = "FM";
        String SIRIUSXM = "SIRIUSXM";
        String DAB = "DAB";
        String USB_PROJECTION1 = "USB_PROJECTION1";
        String USB_PROJECTION2 = "USB_PROJECTION2";
        String CP_PROJ_SRV = "CP_PROJ_SRV";
        String AA_PROJ_SRV = "AA_PROJ_SRV";
        String CL_PROJ_SRV = "CL_PROJ_SRV";
        String ALEXA = "ALEXA";
    }

    /**
     * All Avrcp controllings constants will be added here.
     */
    @IntDef({AvrcpControls.PASS_THRU_CMD_ID_PLAY, AvrcpControls.PASS_THRU_CMD_ID_PAUSE,
            AvrcpControls.PASS_THRU_CMD_ID_VOL_UP, AvrcpControls.PASS_THRU_CMD_ID_VOL_DOWN,
            AvrcpControls.PASS_THRU_CMD_ID_STOP, AvrcpControls.PASS_THRU_CMD_ID_FF,
            AvrcpControls.PASS_THRU_CMD_ID_REWIND, AvrcpControls.PASS_THRU_CMD_ID_FORWARD,
            AvrcpControls.PASS_THRU_CMD_ID_BACKWARD, AvrcpControls.KEY_STATE_PRESSED,
            AvrcpControls.KEY_STATE_RELEASED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AvrcpControls {
        int PASS_THRU_CMD_ID_PLAY = 0x44;
        int PASS_THRU_CMD_ID_PAUSE = 0x46;
        int PASS_THRU_CMD_ID_VOL_UP = 0x41;
        int PASS_THRU_CMD_ID_VOL_DOWN = 0x42;
        int PASS_THRU_CMD_ID_STOP = 0x45;
        int PASS_THRU_CMD_ID_FF = 0x49;
        int PASS_THRU_CMD_ID_REWIND = 0x48;
        int PASS_THRU_CMD_ID_FORWARD = 0x4B;
        int PASS_THRU_CMD_ID_BACKWARD = 0x4C;
        int KEY_STATE_PRESSED = 0;
        int KEY_STATE_RELEASED = 1;
    }

    /**
     * All play status type constants will be added here
     */
    @IntDef({PlayStatus.PLAY, PlayStatus.PAUSE, PlayStatus.FFWD, PlayStatus.FRWD, PlayStatus.STOP,
            PlayStatus.INVALID, PlayStatus.INTERRUPTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PlayStatus {
        int PLAY = 1;
        int PAUSE = 0;
        int FFWD = 3;
        int FRWD = 4;
        int INTERRUPTED = 5;
        int STOP = -1;
        int INVALID = -2;
    }

    /**
     * All connection status constants will be added here
     */
    @IntDef({ConnectionStatus.CONNECTED, ConnectionStatus.DISCONNECTED,
            ConnectionStatus.NOT_SUPPORTED, ConnectionStatus.NOT_AVAILABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ConnectionStatus {
        int CONNECTED = 1;
        int DISCONNECTED = 0;
        int NOT_SUPPORTED = -1;
        int NOT_AVAILABLE = -2;
    }

    /**
     * All device type constants will be added here
     */
    @IntDef({DeviceType.NONE, DeviceType.MTP,
            DeviceType.MSC, DeviceType.IPOD,
            DeviceType.PROJECTION_WIRED_AA, DeviceType.PROJECTION_WIRED_CP,
            DeviceType.PROJECTION_WIRELESS_AA, DeviceType.PROJECTION_WIRELESS_CP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceType {
        int NONE = 0;
        int MTP  = 1;
        int MSC  = 2;
        int IPOD = 3;
        int PROJECTION_WIRED_AA = 4;
        int PROJECTION_WIRED_CP = 5;
        int PROJECTION_WIRELESS_AA = 6;
        int PROJECTION_WIRELESS_CP = 7;
        int PROJECTION_WIRED_CL = 8;
    }

    /**
     * Constants for Can Architecture.
     */
    @IntDef({ICanArchitecture.ATL_LO,
            ICanArchitecture.ATL_MID,
            ICanArchitecture.ATL_HI,
            ICanArchitecture.P_NET})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICanArchitecture {
        int ATL_LO = 0;
        int ATL_MID = 1;
        int ATL_HI = 2;
        int P_NET = 3;
    }

    /**
     * Constants for key sense volume limit status.
     */
    @IntDef({Constants.KeySenseVolumeLimit.NO_LIMIT,
            Constants.KeySenseVolumeLimit.LIMIT})
    public @interface KeySenseVolumeLimit {
        int NO_LIMIT = 0;
        int LIMIT = 1;
    }

    /**
     * All shuffle status constants will be added here
     */
    @IntDef({ShuffleStatus.SHUFFLE_OFF, ShuffleStatus.SHUFFLE_ON, ShuffleStatus.NOT_SUPPORTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ShuffleStatus {
        int SHUFFLE_OFF = 0;
        int SHUFFLE_ON = 1;
        int NOT_SUPPORTED = -1;
    }

    /**
     * All repeat status constants will be added here
     */
    @IntDef({RepeatStatus.REPEAT_OFF, RepeatStatus.REPEAT_ONE, RepeatStatus.REPEAT_ALL,
            RepeatStatus.NOT_SUPPORTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RepeatStatus {
        int REPEAT_OFF = 0;
        int REPEAT_ONE = 1;
        int REPEAT_ALL = 2;
        int NOT_SUPPORTED = -1;
    }

    /**
     * All indexing constants status will be added here
     */
    @IntDef({IndexingStatus.IN_PROGRESS, IndexingStatus.COMPLETED, IndexingStatus.NOT_AVAILABLE,
            IndexingStatus.STARTED, IndexingStatus.FAILED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IndexingStatus {
        int IN_PROGRESS = 2;
        int COMPLETED = 1;
        int NOT_AVAILABLE = 0;
        int STARTED = 3;
        int FAILED = 4;
    }

    /**
     * All skip direction constants will be added here
     */
    @IntDef({SkipDirection.NEXT, SkipDirection.PREV, SkipDirection.REWIND, SkipDirection.FORWARD})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SkipDirection {
        int NEXT = 1;
        int PREV = 2;
        int REWIND = 3;
        int FORWARD = 4;
    }

    /**
     * All error type constants will be added here
     */
    @IntDef({ErrorStatus.NO_ERROR, ErrorStatus.UNKNOWN, ErrorStatus.FILE_ERROR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ErrorStatus {
        int NO_ERROR = -1;
        int UNKNOWN = 0;
        int FILE_ERROR = 1;
        int STOP_STATE_ERROR = 2;
        int PRESS_PLAY_MESSAGE = 3;
        int FILE_READING_ERROR = 4;
    }

    /**
     * All availability status constants will be added here
     */
    @IntDef({AvailabilityStatus.AVAILABLE, AvailabilityStatus.NOT_AVAILABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AvailabilityStatus {
        int AVAILABLE = 1;
        int NOT_AVAILABLE = 0;
    }

    /**
     * All shared pref fields will be added here
     */
    @StringDef({SharedPrefKeys.PREF_KEY_LAST_AUX_CONNECT_STATUS,
            SharedPrefKeys.PREF_KEY_LAST_USB1_CONNECT_STATUS,
            SharedPrefKeys.PREF_KEY_LAST_USB2_CONNECT_STATUS,
            SharedPrefKeys.PREF_KEY_LAST_PROJ_PLAY_STATUS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SharedPrefKeys {
        String PREF_KEY_LAST_AUX_CONNECT_STATUS     = "PREF_KEY_LAST_AUX_CONNECT_STATUS";
        String PREF_KEY_LAST_USB1_CONNECT_STATUS    = "PREF_KEY_LAST_USB1_CONNECT_STATUS";
        String PREF_KEY_LAST_USB2_CONNECT_STATUS    = "PREF_KEY_LAST_USB2_CONNECT_STATUS";
        String PREF_KEY_LAST_PROJ_PLAY_STATUS       = "PREF_KEY_LAST_PROJ_PLAY_STATUS";
        String PREF_KEY_LAST_SRV_TYPE               = "PREF_KEY_LAST_SRV_TYPE_STR";
        String PREF_KEY_LAST_USB1_DEV_TYPE          = "PREF_KEY_LAST_USB1_DEV_TYPE";
        String PREF_KEY_LAST_USB2_DEV_TYPE          = "PREF_KEY_LAST_USB2_DEV_TYPE";
        String PREF_KEY_LAST_PROJECTION_DEV_TYPE    = "PREF_KEY_LAST_PROJECTION_DEV_TYPE";
        String PREF_KEY_LAST_USB1_SER_NUM           = "PREF_KEY_LAST_USB1_SER_NUM";
        String PREF_KEY_LAST_USB2_SER_NUM           = "PREF_KEY_LAST_USB2_SER_NUM";
    }

    @IntDef({SourceState.DEVICE_DISCONNECTED, SourceState.READY, SourceState
            .READING, SourceState.NO_MEDIA_FILES,
            SourceState.DEVICE_ERROR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SourceState {
        int DEVICE_DISCONNECTED = 0;
        int READY = 1;
        int READING = 2;
        int NO_MEDIA_FILES = 3;
        int DEVICE_ERROR = 4;
        int EIS_STATE_ABNORMAL = 5;
        int A2DP_CONNECTION_ERROR = 6;
    }

    @IntDef({EisState.EIS_STATE_INVALID, EisState.EIS_STATE_DEFAULT, EisState.EIS_STATE_CAMERA_REAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface EisState {
        int EIS_STATE_INVALID = -1;
        int EIS_STATE_DEFAULT = 0;
        int EIS_STATE_CAMERA_REAR = 1;
    }

    /**
     * All seek status constants
     */
    @IntDef({SeekStatus.SEEK_START, SeekStatus.SEEK_STOP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeekStatus {
        int SEEK_START = 1;
        int SEEK_STOP = 0;
    }

    /**
     * All settings status notification constant
     */
    @IntDef({SettingsAidlTags.AUTO_PLAY_STATUS, SettingsAidlTags.RADIO_OFF_DOOR_STATUS,
            SettingsAidlTags.AUTO_ON_RADIO_STATUS, SettingsAidlTags.SURROUND_SOUND_STATUS,
            SettingsAidlTags.SPEED_ADJUSTED_VOL_STATUS, SettingsAidlTags.EQUALIZER_STATUS,
            SettingsAidlTags.AUX_VOLUME_OFFSET_STATUS, SettingsAidlTags.LOUDNESS_SETTINGS,
            SettingsAidlTags.VOLUME_ADJUSTMENT_SETTINGS, SettingsAidlTags.ALL_VOLUME_LEVEL,
            SettingsAidlTags.SURROUND_SOUND_AVAILABILITY_CHANGE, SettingsAidlTags.SOURCE_CHANGE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SettingsAidlTags {
        int AUTO_PLAY_STATUS = 1;
        int RADIO_OFF_DOOR_STATUS = 2;
        int AUTO_ON_RADIO_STATUS = 3;
        int SURROUND_SOUND_STATUS = 4;
        int SPEED_ADJUSTED_VOL_STATUS = 5;
        int EQUALIZER_STATUS = 6;
        int AUX_VOLUME_OFFSET_STATUS = 7;
        int BALANCE_FADE_DATA = 8;
        int LOUDNESS_SETTINGS = 9;
        int VOLUME_ADJUSTMENT_SETTINGS = 10;
        int ALL_VOLUME_LEVEL = 11;
        int SURROUND_SOUND_AVAILABILITY_CHANGE = 12;
        int SOURCE_CHANGE = 13;
    }

    /**
     * All Auto play status constants
     */
    @IntDef({AutoPlayStatus.AUTO_PLAY_OFF, AutoPlayStatus.AUTO_PLAY_ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoPlayStatus {
        int AUTO_PLAY_OFF = 0;
        int AUTO_PLAY_ON = 1;
    }

    /**
     * All Auto Radio status constants
     */
    @IntDef({AutoRadioStatus.AUTO_RADIO_RECALL_LAST,
            AutoRadioStatus.AUTO_RADIO_OFF, AutoRadioStatus.AUTO_RADIO_ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AutoRadioStatus {
        int AUTO_RADIO_RECALL_LAST = 0;
        int AUTO_RADIO_OFF = 1;
        int AUTO_RADIO_ON = 2;

    }

    /**
     * All Loudness status constants
     */
    @IntDef({LoudnessStatus.LOUDNESS_SETTING_OFF, LoudnessStatus.LOUDNESS_SETTING_ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface LoudnessStatus {
        int LOUDNESS_SETTING_OFF = 0;
        int LOUDNESS_SETTING_ON = 1;
    }

    /**
     * All Auto Radio status constants
     */
    @IntDef({RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON,
            RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioOffWithDoorStatus {
        int RADIO_OFF_WITH_DOOR_OFF = 0;
        int RADIO_OFF_WITH_DOOR_ON = 1;
    }

    /**
     * All Aux off Set status constants
     */
    @IntDef({AuxOffSetStatus.AUX_OFF_SET_OFF,
            AuxOffSetStatus.AUX_OFF_SET_ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxOffSetStatus {
        int AUX_OFF_SET_OFF = 0;
        int AUX_OFF_SET_ON = 1;
    }

    /**
     * All seek direction constants
     */
    @IntDef({SeekDirection.FAST_FORWARD, SeekDirection.FAST_REWIND})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeekDirection {
        int FAST_FORWARD = 3;
        int FAST_REWIND = 4;
    }

    /**
     * All Surround constants will be added here
     */
    @IntDef({SurroundStatus.AVAILABLE, SurroundStatus.NOT_AVAILABLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SurroundStatus {
        int AVAILABLE = 1;
        int NOT_AVAILABLE = 0;
    }

    /**
     * Top Screen constants will be added here
     */
    @IntDef({ScreenName.HOME, ScreenName.MEDIA, ScreenName.PROJECTION, ScreenName.OTHERS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenName {
        int HOME = 0;
        int MEDIA = 1;
        int PROJECTION = 2;
        int OTHERS = 3;
        int PHONE = 4;
    }

    /**
     * All Settings constants will be added here
     */
    @IntDef({SettingsStatus.SETTINGS_STATUS_OFF, SettingsStatus.SETTINGS_STATUS_ON})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SettingsStatus {
        int SETTINGS_STATUS_OFF = 0;
        int SETTINGS_STATUS_ON = 1;
    }

    /**
     * All Speed adjusted constants will be added here
     */
    @IntDef({SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF, SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE,
            SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO, SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SpeedAdjustedVol {
        int SPEED_ADJUSTED_VOL_OFF = 0;
        int SPEED_ADJUSTED_VOL_ONE = 1;
        int SPEED_ADJUSTED_VOL_TWO = 2;
        int SPEED_ADJUSTED_VOL_THREE = 3;
    }

    /**
     * All Volume Adjustment constants will be added here
     */
    @IntDef({VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_MEDIA,
            VolumeAdjustment.VOLUME_ADJUSTEMENT_DEFAULT_OTHER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VolumeAdjustment {
        int VOLUME_ADJUSTEMENT_DEFAULT_MEDIA = 0;
        int VOLUME_ADJUSTEMENT_DEFAULT_OTHER = 15;
        int VOLUME_ADJUSTMENT_ON_BOOTUP = 20;
    }

    /**
     * All control type constants will be added here
     */
    @IntDef({ControllerItemType.PLAY_PAUSE, ControllerItemType.NEXT,
            ControllerItemType.PREVIOUS, ControllerItemType.SHUFFLE,
            ControllerItemType.LOOP, ControllerItemType.THUMBS_UP,
            ControllerItemType.THUMBS_DOWN, ControllerItemType.PROGRESS_BAR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ControllerItemType {
        int PLAY_PAUSE = 1;
        int NEXT = 2;
        int PREVIOUS = 3;
        int SHUFFLE = 4;
        int LOOP = 5;
        int THUMBS_UP = 6;
        int THUMBS_DOWN = 7;
        int PROGRESS_BAR = 8;
    }


    /**
     * All Category type constants will be added here
     */
    @IntDef({BrowseCategory.BROWSE_TRACKS, BrowseCategory.BROWSE_SONGS,
            BrowseCategory.BROWSE_ARTIST, BrowseCategory.BROWSE_ALBUM, BrowseCategory.BROWSE_GENRE,
            BrowseCategory.BROWSE_FOLDER, BrowseCategory.BROWSE_PLAYLIST,
            BrowseCategory.BROWSE_PODCAST, BrowseCategory.BROWSE_AUDIOBOOK, BrowseCategory.BROWSE_COMPOSER,
            BrowseCategory.BROWSE_MUSICRADIO, BrowseCategory.BROWSE_MTP_CHAR_SEARCH})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrowseCategory {
        int BROWSE_DEFAULT = -1;
        int BROWSE_TRACKS = 0;
        int BROWSE_ARTIST = 1;
        int BROWSE_ALBUM = 2;
        int BROWSE_BTA_FOLDER = 3;
        int BROWSE_GENRE = 4;
        int BROWSE_PLAYLIST = 5;
        int BROWSE_SONGS = 6;
        int BROWSE_PODCAST = 7;
        int BROWSE_AUDIOBOOK = 8;
        int BROWSE_FOLDER = 9;
        int BROWSE_FOLDER_SONG = 10;
        int BROWSE_COMPOSER = 11;
        int BROWSE_MUSICRADIO = 12;
        int BROWSE_BTA_LEVEL = 13;
        int BROWSE_MTP_CHAR_SEARCH = 14;
    }

    /**
     * All Folder kind constants will be added here
     */
    @IntDef({FolderKind.FOLDERKIND_FOLDER, FolderKind.FOLDERKIND_FILE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface FolderKind {
        int FOLDERKIND_FOLDER = 0;
        int FOLDERKIND_FILE = 1;
    }

    /**
     * All playlist type constants will be added here
     */
    @IntDef({PlaylistType.FOLDER, PlaylistType.CATEGORY})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PlaylistType {
        int FOLDER = 0;
        int CATEGORY = 1;
    }

    /**
     * All playlist type constants will be added here
     */
    @IntDef({MediaType.MUSIC, MediaType.PODCAST, MediaType.AUDIOBOOK, MediaType.ITUNESRADIO})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MediaType {
        int MUSIC = 0;
        int PODCAST = 1;
        int AUDIOBOOK = 2;
        int ITUNESRADIO = 3;
    }

    /**
     * All BrowseListType constants will be added here
     */
    @IntDef({BrowseListType.BROWSE_ORDER_SORTED, BrowseListType.BROWSE_ORDER_NOT_SORTED,
            BrowseListType.BROWSE_SEARCH})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrowseListType {
        int BROWSE_ORDER_SORTED = 0;
        int BROWSE_ORDER_NOT_SORTED = 1;
        int BROWSE_SEARCH = 2;
    }

    /**
     * All BT notification constants will be added here
     */
    @IntDef({BtAidlTags.NOTIFY_TRACK_CHANGE, BtAidlTags.NOTIFY_PROGRESS_UPDATE,
            BtAidlTags.NOTIFY_PLAY_STATUS, BtAidlTags.NOTIFY_CONNECTION_STATUS,
            BtAidlTags.NOTIFY_ERROR_STATUS, BtAidlTags.NOTIFY_DB_ERROR,
            BtAidlTags.NOTIFY_REPEAT_STATUS, BtAidlTags.NOTIFY_SHUFFLE_STATUS,
            BtAidlTags.NOTIFY_INDEXING_STATUS, BtAidlTags.NOTIFY_CATEGORY_LIST_ITEMS,
            BtAidlTags.NOTIFY_FOLDER_LIST_ITEMS, BtAidlTags.NOTIFY_TRACK_LIST_ITEMS,
            BtAidlTags.NOTIFY_FOLDER_LIST_ITEMS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BtAidlTags {
        int NOTIFY_TRACK_CHANGE = 1;
        int NOTIFY_PROGRESS_UPDATE = 2;
        int NOTIFY_PLAY_STATUS = 3;
        int NOTIFY_CONNECTION_STATUS = 4;
        int NOTIFY_ERROR_STATUS = 5;
        int NOTIFY_DB_ERROR = 6;
        int NOTIFY_REPEAT_STATUS = 7;
        int NOTIFY_SHUFFLE_STATUS = 8;
        int NOTIFY_INDEXING_STATUS = 9;
        int NOTIFY_CATEGORY_LIST_ITEMS = 10;
        int NOTIFY_FOLDER_LIST_ITEMS = 11;
        int NOTIFY_BT_SERVICE_READY = 13;
        int NOTIFY_TRACK_LIST_ITEMS = 14;
        int NOTIFY_BT_NOW_PLAYING_CHANGED = 15;
        int NOTIFY_EMERGENCY_CALL_STATUS = 16;
        int NOTIFY_LOAD_INITIAL_BROWSE_SCREEN = 17;
        int NOTIFY_ACTIVE_DEVICE_CHANGE = 18;
    }

    /**
     * All BT Category Names added here
     */
    @StringDef({BrowseCategoryName.BROWSE_DEFAULT, BrowseCategoryName.BROWSE_SONGS,
            BrowseCategoryName.BROWSE_ARTIST, BrowseCategoryName.BROWSE_ALBUM,
            BrowseCategoryName.BROWSE_GENRE, BrowseCategoryName.BROWSE_PLAYLIST})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrowseCategoryName {
        String BROWSE_DEFAULT = "__ROOT__";
        String BROWSE_ARTIST = "Artists";
        String BROWSE_ALBUM = "Albums";
        String BROWSE_GENRE = "Genres";
        String BROWSE_PLAYLIST = "Playlists";
        String BROWSE_SONGS = "Songs";
        String BROWSE_ALL_SONGS = "All Songs";
    }

    @IntDef({BtBrowseLevel.BROWSE_BT_CATEGORY, BtBrowseLevel.BROWSE_APP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BtBrowseLevel {
        int BROWSE_BT_CATEGORY = 1;
        int BROWSE_APP = 2;
    }

    /**
     * Media confirmation tone types.
     */
    public @interface ConfirmationToneTypes {
        int CONFIRMATION_TONE_1 = 0;
        int CONFIRMATION_TONE_2 = 1;
        int CONFIRMATION_TONE_3 = 2;
    }

    /**
     * Constant indicates Driver distraction type.
     */
    @StringDef({DdType.KEY_JUDGEMENT_TYPE,
            DdType.KEY_RESTRICTION_STATE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DdType {
        String KEY_JUDGEMENT_TYPE = "judgement_type";
        String KEY_RESTRICTION_STATE = "erestriction_state";
    }

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    @IntDef({JudgmentState.RESTRICTED,
            JudgmentState.NOT_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentState {
        int NOT_RESTRICTED = 0;
        int RESTRICTED = 1;
    }

    /**
     * All Driver Distraction JudgmentType constants will be added here.
     */
    @IntDef({JudgmentType.TYPE_1,
            JudgmentType.TYPE_2,
            JudgmentType.TYPE_3,
            JudgmentType.TYPE_4,
            JudgmentType.TYPE_5,
            JudgmentType.TYPE_6})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentType {
        int TYPE_1 = 1;
        int TYPE_2 = 2;
        int TYPE_3 = 3;
        int TYPE_4 = 4;
        int TYPE_5 = 5;
        int TYPE_6 = 6;
    }

    /**
     * All service connection states.
     */
    @IntDef({Constants.ConnectionState.EXT_SRV_READY,
            Constants.ConnectionState.VEHICLE_POWER_SRV_READY,
            Constants.ConnectionState.PERSONAL_ACCOUNT_SRV_READY})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ConnectionState {
        int EXT_SRV_READY = 1;
        int VEHICLE_POWER_SRV_READY = 2;
        int PERSONAL_ACCOUNT_SRV_READY = 3;
    }



    /**
     * All Vehicle Configs for media.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String DEFAULT_VALUE = "Not_Applicable";
        String EXTERNAL_PORT_TYPE  = "PROXI_EXTERNAL_PORT_TYPE";
        String AUX_PRESENCE = "PROXI_AUX_PRESENCE";
        String USB_PRESENCE = "PROXI_USB_PRESENCE";
        String MARKET_AREA = "PROXI_MARKET_AREA";
        String AUDIO_REPETITION = "PROXI_AUDIO_REPETITION";
        String PROJECTION_MODE = "PROXI_PROJECTION_MODE";
        String COUNTRY_CODE = "PROXI_COUNTRY_CODE";
        String PNET_COUNTRY_CODE = "PNET_PROXI_COUNTRY_CODE";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String MODEL_YEAR = "PROXI_MODEL_YEAR";
        String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";
        String PROXI_CAN_ARCHITECTURE = "CAN_ARCHI";
    }

    /**
     *  Sting Constants for Vehicle MOdel.
     */
    @StringDef({

            VehicleModelString.BEV,
            VehicleModelString.G_CHEROKEE,
            VehicleModelString.TORO,
            VehicleModelString.STRADA,
            VehicleModelString.TORO_MCA,
            VehicleModelString.COMPASS,
            VehicleModelString.RENEGADE,
            VehicleModelString.DUCATO,
            VehicleModelString.TIPO,
            VehicleModelString.MOBI,
            VehicleModelString.FASTBACK,
            VehicleModelString.PROMASTER,
            VehicleModelString.DT,
            VehicleModelString.HDCC,
            VehicleModelString.RU,
            VehicleModelString.DS,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModelString {
        String BEV = "500BEV";
        String G_CHEROKEE = "G.Cherokee";
        String TORO = "Toro";
        String STRADA = "Strada";
        String TORO_MCA = "Toro MCA";
        String COMPASS = "Compass";
        String RENEGADE = "Renegade";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String UNKNOWN = "Unknown";
        String DUV = "598";
        String BUV = "363";
        String MOBI = "341";
        String FASTBACK = "376";
        String PROMASTER = "637MCA";
        String JUNIOR_JEEP = "516";
        String DT = "DT";
        String HDCC = "DJ/D2";
        String RU = "RU";
        String DS = "DS";
    }

    /**
     *  Sting Constants for Ipod application name.
     */
    @StringDef({

            IpodAppName.MUSIC,
            IpodAppName.AUDIOBOOK,
            IpodAppName.PODCAST,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodAppName {
        String MUSIC = "Music";
        String AUDIOBOOK = "Books";
        String PODCAST = "Podcasts";
    }

    /**
     *  Sting Constants for Ipod application name.
     */
    @StringDef({

            IpodAppBundleId.MUSIC,
            IpodAppBundleId.AUDIOBOOK,
            IpodAppBundleId.PODCAST,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodAppBundleId {
        String MUSIC = "com.apple.Music";
        String AUDIOBOOK = "com.apple.iBooks";
        String PODCAST = "com.apple.podcasts";
    }

    /**
     * Configs for media.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleConfig {
        String DEFAULT_VALUE = "Not_Applicable";
        String EXTERNAL_PORT_TYPE  = "EXTERNAL_PORT_TYPE";
        String AUX_PRESENCE = "AUX_PRESENCE";
        String USB_PRESENCE = "USB_PRESENCE";
        String MARKET_AREA = "MARKET_AREA";
    }

    /**
     * Market Areas from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketArea {
        int NAFTA = 0;
        int EMEA  = 1;
        int LATAM = 2;
        int APAC = 3;
    }

    /**
     * ProjectionMode from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionMode {
        int ABSENT = 0;
        int PRESENT  = 1;
    }

    /**
     * Aux Presence from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AuxPresence {
        int ABSENT = 0;
        int PRESENT  = 1;
    }

    /**
     * Alexa Presence from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AlexaPresence {
        int ABSENT = 0;
        int PRESENT  = 1;
    }

    /**
     * Audio Repetition from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioRepetition {
        int ABSENT = 0;
        int PRESENT  = 1;
    }

    /**
     * Audio Repetition from IPC.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcAudioRepetition {
        int ON = 0;
        int OFF  = 1;
    }

    /**
     * Usb Presence from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface UsbPresence {
        int ABSENT = 0;
        int USB_1  = 1;
        int USB_2  = 2;
        int USB_3  = 3;
        int USB_4  = 4;
        int USB_5  = 5;
        int USB_6  = 6;
        int USB_7  = 7;
    }

    /**
     * External Ports from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ExternalPorts {
        int ABSENT = 0;
        int AUX_ONLY  = 1;
        int AUX_USB  = 2;
        int AUX_USB_SD  = 3;
        int AUX_USB2  = 4;
        int AUX_USB2_SD  = 5;
    }

    /**
     * Country code from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CountryCode {
        int CHINA = 16;
        int HONG_KONG = 91;
    }
    /**
     * Vehilcle line configuration from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int FIAT_TORRO = 53;
        int FIAT_STRADA  = 102;
        int FIAT_BEV = 105;
        int JEEP_GRAND_CHEROKEE = 101;
        int JEEP_COMPASS_M1 = 86;
        int JEEP_COMPASS_MP = 93;
        int JEEP_COMPASS_M4 = 98;
        int JEEP_COMPASS_MV = 106;
        int JEEP_RENEGADE = 88;
        int TORROMCA = 53;
        int FIAT_TIPO = 90;
    }

    /**
     * Projection connection type
     */
    public @interface ProjectionConnectionType {
        int WIRED = 1;
        int WIRELESS = 0;
    }

    /**
     * Projection type
     */
    public @interface ProjectionType {
        int NONE = 0;
        int APPLE_CARPLAY = 1;
        int ANDROID_AUTO = 2;
        int BAIDU_CARLIFE = 3;
    }

    /**
     * User pause state
     */
    @IntDef({UserPauseState.OFF,
            UserPauseState.ON})
    public @interface UserPauseState {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * All search status constants
     */
    @IntDef({SearchStatus.SEARCH_START, SearchStatus.SEARCH_CHAR_SET,
            SearchStatus.SEARCH_STOP_CANCEL, SearchStatus.SEARCH_STOP_DONE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SearchStatus {
        int SEARCH_START = 0;
        int SEARCH_CHAR_SET = 1;
        int SEARCH_STOP_CANCEL = 2;
        int SEARCH_STOP_DONE = 3;
    }


    /**
     * User mute state
     */
    @IntDef({MuteState.OFF,
            MuteState.ON})
    public @interface MuteState {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * All song change trigger constants defined here.
     */
    @IntDef({SongChangeTrigger.AUTO_PLAY_START,
            SongChangeTrigger.FILE_SKIP_NEXT,
            SongChangeTrigger.FILE_SKIP_PREV,
            SongChangeTrigger.JUMP_TO_POSITION,
            SongChangeTrigger.NORMAL_PLAY_START,
            SongChangeTrigger.FILE_SELECTION})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SongChangeTrigger {
        int AUTO_PLAY_START = 0;
        int FILE_SKIP_NEXT = 1;
        int FILE_SKIP_PREV = 2;
        int JUMP_TO_POSITION = 3;
        int NORMAL_PLAY_START = 4;
        int FILE_SELECTION  = 5;
        int FILE_END  = 6;
    }

    /**
     * All A2Dp connection constants will be added here
     */
    @IntDef({IpodA2DpConnectionStatus.CONNECTED,
            IpodA2DpConnectionStatus.DISCONNECTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodA2DpConnectionStatus {
        int CONNECTED = 1;
        int DISCONNECTED = 0;
    }

    /**
     * All HFP connection constants will be added here
     */
    @IntDef({IpodHfpConnectionStatus.CONNECTED,
            IpodHfpConnectionStatus.DISCONNECTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpodHfpConnectionStatus {
        int CONNECTED = 1;
        int DISCONNECTED = 0;
    }

    /**
     * Bt browse xml tags are added here
     */
    @StringDef({BtBrowseXmlTags.ENTRY, BtBrowseXmlTags.LANGUAGE, BtBrowseXmlTags.LANGUAGE_NAME, BtBrowseXmlTags.ARTISTS,
            BtBrowseXmlTags.ALBUMS, BtBrowseXmlTags.SONGS, BtBrowseXmlTags.ALLSONGS, BtBrowseXmlTags.GENRES,
            BtBrowseXmlTags.AUDIO_BOOKS, BtBrowseXmlTags.PLAYLISTS, BtBrowseXmlTags.RADIO, BtBrowseXmlTags.PODCASTS,
            BtBrowseXmlTags.GOOGLE_PLAY_MUSIC})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BtBrowseXmlTags {
        String ENTRY = "entry";
        String LANGUAGE = "language";
        String LANGUAGE_NAME = "lang_name";
        String ARTISTS = "artists";
        String ALBUMS = "albums";
        String SONGS = "songs";
        String ALLSONGS = "allsongs";
        String TRACKS = "tracks";
        String GENRES = "genres";
        String PLAYLISTS = "playlists";
        String RADIO = "radio";
        String PODCASTS = "podcasts";
        String AUDIO_BOOKS = "audiobooks";
        String GOOGLE_PLAY_MUSIC = "googleplaymusic";
    }

    /**
     * All progressbar visibility status
     */
    @IntDef({ProgressBarVisibilityStatus.VISIBLE,
            ProgressBarVisibilityStatus.NOT_VISIBLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProgressBarVisibilityStatus {
        int VISIBLE = 1;
        int NOT_VISIBLE = 0;
    }

    /**
     * indexing request
     */
    @IntDef({IndexingRequest.REQ_INDEX_SET,
            IndexingRequest.REQ_INDEX_GET})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IndexingRequest {
        int REQ_INDEX_SET = 0;
        int REQ_INDEX_GET = 1;
    }

    /**
     * All setting items defined here
     */
    @IntDef({SettingsId.BALANCE_AND_FADE, SettingsId.SURROUND_SOUND,
            SettingsId.SPEED_ADJUSTED_VOL, SettingsId.EQUALIZER,
            SettingsId.AUX_VOLUME_OFFSET, SettingsId.LOUDNESS,
            SettingsId.BALANCE, SettingsId.FADE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SettingsId {
        int BALANCE_AND_FADE = 0;
        int SURROUND_SOUND = 1;
        int SPEED_ADJUSTED_VOL = 2;
        int EQUALIZER = 3;
        int AUX_VOLUME_OFFSET = 4;
        int LOUDNESS = 5;
        int BALANCE = 6;
        int FADE = 7;
        int AUTO_ON_RADIO = 8;
        int RADIO_OFF_WITH_DOOR = 9;
    }

    /**
     * All Volume request defined here
     */
    @IntDef({VolumeRequest.REQ_UNKNOWN, VolumeRequest.REQ_VOL_POPUP_GET, VolumeRequest.REQ_VOL_POPUP_SET,
            VolumeRequest.VEHICLE_SETTING_GET, VolumeRequest.REQ_MED_VOL_ADJ_GET, VolumeRequest.REQ_MED_VOL_ADJ_SET,
            VolumeRequest.REQ_VEH_VOL_ADJ_GET, VolumeRequest.REQ_VEH_VOL_ADJ_SET, VolumeRequest.REQ_KNOB_VOL_CHANGE,
            VolumeRequest.REQ_PROJECTION_START, VolumeRequest.REQ_PROJECTION_END, VolumeRequest.REQ_PROFILE_CHANGE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VolumeRequest {
        int REQ_UNKNOWN = 0;
        int REQ_VOL_POPUP_GET = 1;
        int REQ_VOL_POPUP_SET = 2;
        int VEHICLE_SETTING_GET = 3;
        int REQ_MED_VOL_ADJ_GET = 4;
        int REQ_MED_VOL_ADJ_SET = 5;
        int REQ_VEH_VOL_ADJ_GET = 6;
        int REQ_VEH_VOL_ADJ_SET = 7;
        int REQ_KNOB_VOL_CHANGE = 8;
        int REQ_PROJECTION_START = 9;
        int REQ_PROJECTION_END = 10;
        int REQ_PROFILE_CHANGE = 11;
    }

    /**
     * All screen size is  defined here
     */
    @IntDef({ScreenSize.SEVEN_INCH, ScreenSize.EIGHT_INCH, ScreenSize.NINE_INCH,
            ScreenSize.TEN_INCH, ScreenSize.TEN_POINT_TWO_FIVE_INCH, ScreenSize.EIGHT_POINT_FOUR,
            ScreenSize.TEN_POINT_ONE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenSize {
        int SEVEN_INCH = 1;
        int EIGHT_INCH = 2;
        int NINE_INCH = 3;
        int TEN_INCH = 4;
        int TEN_POINT_TWO_FIVE_INCH = 5;
        int EIGHT_POINT_FOUR = 6;
        int TEN_POINT_ONE = 7;
    }

    /**
     * Bt browse xml tags are added here
     */
    @StringDef({IpcNotification.NO_DEVICE, IpcNotification.NO_FILE, IpcNotification.USB, IpcNotification.BLUETOOTH,
            IpcNotification.IPOD, IpcNotification.MTP, IpcNotification.AUX})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcNotification {
        String NO_DEVICE = "NO DEVICE";
        String NO_FILE = "NO FILE";
        String USB = "USB";
        String BLUETOOTH = "BLUETOOTH";
        String IPOD = "iPod";
        String MTP = "MTP";
        String AUX = "AUX";
    }

    /**
     * All Ipc notification type here
     */
    @IntDef({IpcNotificationType.IPC_DEFAULT, IpcNotificationType.IPC_TRACK})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcNotificationType {
        int IPC_DEFAULT = 0;
        int IPC_TRACK = 1;
    }

    /**
     * Constants to represent the E call type
     */
    @IntDef({EPhoneCallStatus.STARTED, EPhoneCallStatus.TERMINATED, EPhoneCallStatus.FAILED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface EPhoneCallStatus {
        int STARTED = 0;
        int TERMINATED = 1;
        int FAILED = 2;
    }

    /**
     * Constants to represent the E call module type
     */
    @IntDef({ECallModuleType.MEDIA, ECallModuleType.SHORTCUT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ECallModuleType {
        int VEHICLE = 0;
        int SHORTCUT = 1;
        int MEDIA = 2;
        int APPS = 3;
        int MENU_BAR = 4;
        int STATUS_BAR = 5;
        int PHONE_WIDGET = 6;
    }

    /**
     * Constants to represent indexing event triggered
     */
    @IntDef({IndexingEventTrigger.INDEXING, IndexingEventTrigger.BT_APPLICATION_CHANGE,
            IndexingEventTrigger.BT_UID_CHANGE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface IndexingEventTrigger {
        int INDEXING = 0;
        int BT_APPLICATION_CHANGE = 1;
        int BT_UID_CHANGE = 2;
    }

    /**
     * Browsing type.
     */
    @IntDef({BrowsingType.FORWARD_BROWSING, BrowsingType.BACKWARD_BROWSING, BrowsingType.RESUBSCRIBE_BROWSE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrowsingType {
        int FORWARD_BROWSING = 1;
        int BACKWARD_BROWSING = 2;
        int RESUBSCRIBE_BROWSE = 3;
    }

    /**
     * Constants to represent hub type.
     */
    @IntDef({HubType.VID_2996_PID_0117, HubType.VID_0424_PID_4912,
            HubType.VID_0424_PID_4916, HubType.VID_2996_PID_014E})
    @Retention(RetentionPolicy.SOURCE)
    public @interface HubType {
        int VID_2996_PID_0117 = 1;
        int VID_0424_PID_4912 = 2;
        int VID_0424_PID_4916 = 3;
        int VID_2996_PID_014E = 4;
    }

    /**
     * Constants to represent dab presence.
     */
    @IntDef({DabPresenceValue.DEFAULT, DabPresenceValue.PRESENT,
            DabPresenceValue.ABSENT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DabPresenceValue {
        int DEFAULT = 1;
        int PRESENT = 2;
        int ABSENT = 3;
    }

    /**
     * Constants to represent vehicle power status.
     */
    @IntDef({VehiclePowerStatus.START, VehiclePowerStatus.RESTART,
    VehiclePowerStatus.RESUME, VehiclePowerStatus.STOP})
    public @interface VehiclePowerStatus {
        int START = 0;
        int RESTART = 1;
        int RESUME = 2;
        int STOP = 3;
    }

    /**
     * Constants to represent CAN mute state change notification tye.
     */
    @IntDef({CanMuteStateChangeType.FLEET_VEHICLE_MUTE,
            CanMuteStateChangeType.KEY_SENSE_ENTERTAINMENT_MUTE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface CanMuteStateChangeType {
        int FLEET_VEHICLE_MUTE = 0;
        int KEY_SENSE_ENTERTAINMENT_MUTE = 1;
    }

    /**
     * Constants to represent sbr type received.
     */
    @IntDef({PopupStatus.SHOW,
            PopupStatus.HIDE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupStatus {
        int SHOW = 1;
        int HIDE = 0;
    }

    /**
     * @brief Method to get wl base models.
     * @return String list of wl models strings.
     */
    public static String[] getWlBaseModels() {
        return Arrays.copyOf(WL_BASE_MODELS, WL_BASE_MODELS.length);
    }

    /**
     * @brief Method to get bev base models.
     * @return String list of bev base models.
     */
    public static String[] getBevBaseModels() {
        return Arrays.copyOf(BEV_BASE_MODELS, BEV_BASE_MODELS.length);
    }

    /**
     * @brief Method to get mca base models.
     * @return String list of mca base models.
     */
    public static String[] getMcaBaseModels() {
        return Arrays.copyOf(MCA_BASE_MODELS, MCA_BASE_MODELS.length);
    }

    /**
     * @brief Method to get gen2 base models.
     * @return String list of gen2 base models.
     */
    public static String[] getGen2BaseModels() {
        return Arrays.copyOf(GEN2_BASE_MODELS, GEN2_BASE_MODELS.length);
    }

    /**
     * Method to get gen3 base models.
     * @return String list of wl models strings.
     */
    public static String[] getGen3BaseModels() {
        return Arrays.copyOf(GEN3_BASE_MODELS, GEN3_BASE_MODELS.length);
    }

    /**
     * Method to get gen5 base models.
     * @return String list of wl models strings.
     */
    public static String[] getGen5BaseModels() {
        return Arrays.copyOf(GEN5_BASE_MODELS, GEN5_BASE_MODELS.length);
    }
}