/**
 * @file        PhoneServiceConstants.java
 * @brief       This file contains all constants specific to phone service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.os.ParcelUuid;
import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants.DataColumn;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;
import java.util.List;

/**
 * @brief This class contains the constants specific to phone service.
 */
public final class PhoneServiceConstants {

    public static final String TAG = "PhoneService";

    /**
     * Constant for default value
     */
    public static final int DEFAULT_VALUE = 0;

    /**
     * Constant for Value zero
     */
    public static final int VALUE_ZERO = 0;

    /**
     * Constant for default value
     */
    public static final int DEFAULT_RANDOM_VALUE = 0;

    /**
     * Constant for determining the base of scroll value
     */
    public static final int DEFAULT_SCROLL = 0;

    /**
     * Constant to store devices tab id.
     */
    public static final int DEVICES_TAB = 3;

    /**
     * Constant for default mute value false
     */
    public static final int MUTE_FALSE = 0;

    /**
     * Constant for mute value true
     */
    public static final int MUTE_TRUE = 1;

    /**
     * Constant to store devices tab id.
     */
    public static final int CONST_THREE = 3;

    /**
     * Variable for holding endless pairing timeout value in millisecond.
     */
    public static final int ENDLESS_PAIRING_TIMEOUT = 50000;

    /**
     * Constant to represent id of discovery screen.
     */
    public static final int SCREEN_ID_DISCOVERY_PAGE = 0;

    /**
     * Constant to represent id of device list screen.
     */
    public static final int SCREEN_ID_DEVICE_LIST = 1;

    /**
     * Constant to represent id of discovery screen.
     */
    public static final int SCREEN_ID_DEVICE = 0;

    /**
     * Variable stores the default phone screen value
     */
    public static final int DEFAULT_PHONE_SCREEN = -1;

    /**
     * Variable stores the default phone call screen value
     */
    public static final int SCREEN_ID_CALL_SCREEN = 36;

    /**
     * boolean status to decide switch tab to call tab
     */
    public static final boolean SWITCH_TO_CALL_TAB = true;

    /**
     * Key of show call tab status
     */
    public static final String KEY_SHOW_CALL_TAB_STATUS = "KEY_SHOW_CALL_TAB";

    /**
     * Variable stores the default tab value
     */
    public static final int DEFAULT_TAB_POSITION = -1;

    /**
     * Constant to represent id of call screen.
     */
    public static final int SCREEN_ID_CALL_IN_PROGRESS = 31;

    /**
     * Constant to represent size of call list size two.
     */
    public static final int CALL_LIST_SIZE_TWO = 2;

    /**
     * Constant to represent id of device list screen.
     */
    public static final int SCREEN_STATUS_ON = 1;
    public static final int SCREEN_STATUS_OFF = 0;

    /**
     * Projection status
     */
    public static final int PROJECTION_CONNECTED = 2;
    public static final int PROJECTION_NOT_CONNECTED = 0;

    /**
     * Constant to store tab position.
     */
    public static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";

    /**
     * Constant to represent key for storing  screen id.
     */
    public static final String KEY_SCREEN_ID = "KEY_SCREEN_ID";

    /**
     * Constant to represent key for storing  siri status.
     */
    public static final String KEY_SIRI_STATUS = "KEY_SIRI_STATUS";

    /**
     * Constant to represent key for storing  device id
     */
    public static final String KEY_DEVICE_ID = "KEY_DEVICE_ID";

    /**
     * Constant to represent transliterator string.
     */
    public static final String TRANSLITERATOR_STRING = "Han-Latin/Names; Latin-Ascii; Any-Upper";

    /**
     * Constant to store the intent action sent to phone hmi.
     */
    public static final String SET_ACTION_INTENT = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Constant to store  protected broadcast action to HMI
     */
    public static final String PHONE_BROADCAST_ACTION
            = "com.mitsubishielectric.ahu.app.phone.ACTION_PHONE_SERVICE";

    /**
     * Constant to store action of Tom-Tom navigation for vr
     */
    public static final String PHONE_TOM_TOM_VR_CLOSE_ACTION
            = "com.tomtom.r1navapp.action.CLOSE_VR_SESSION";

    /**
     * Constant to store pickup action to DMM
     */
    public static final String PHONE_CLICK_HOOK_BUTTON_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.CLICK_HOOK_BUTTON_ACTION";

    /**
     * String constant holding DeviceMirrorManager package name
     */
    public static final String DEVICE_MIRROR_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.smartprojection";

    /**
     * String constant holding AlexaAdapter test package name
     */
    public static final String TEST_APP_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.alexaadaptertestapplication";

    /**
     * String constant holding AlexaAdapter package name
     */
    public static final String ALEXA_APP_PACKAGE_NAME
            = "com.fca.uconnect.AlexaInVehicleVoiceAssistantLow";

    /**
     * String constant holding app manager action
     */
    public static final String ACTION_APPMANAGER_RESTORE_STATUS
            = "com.fca.Uconnect.CommonApp.RESTORE_STATUS";

    /**
     * String constant holding uconnect package name
     */
    public static final String UCONNECT_PACKAGE_NAME
            = "com.fca.uconnectservice";

    /**
     * String constant holding App manager class name
     */
    public static final String APP_MANAGER_CLASS_NAME
            = "com.fca.uconnectservice.AppManagerService";

    /**
     * Package name of Alexa Adapter
     */
    public static final String ALEXA_ADAPTER_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice";

    /**
     * Constant to store pickup action to Alexa Adapter
     */
    public static final String CLOSE_ALEXA_SESSION
            = "com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CLOSE_ALEXA_SESSION";

    /**
     * Constant value for phone service.
     */
    public static final String EXTRA_PHONE_SERVICE = "EXTRA_PHONE_SERVICE";

    /**
     * Constant used to denote com.mitsubishielectric.ahu.appservice.
     */
    public static final String SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice.";

    /**
     * Service package name used for binding with service
     */
    public static final String DEVICE_SERVICE_PACKAGE = SERVICE_PACKAGE
            + "devicemanagerservice";

    /**
     * Service class name used for binding with PHONE
     * service
     */
    public static final String PHONE_SERVICE_CLASS = SERVICE_PACKAGE
            + "phoneservice.PhoneService";

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = SERVICE_PACKAGE + "infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME
            = SERVICE_PACKAGE + "infotainmentstatemanager.InfotainmentStateService";

    /**
     * Tag shortcut
     */
    public static final String TAG_SHORTCUT = "SHORTCUT";

    /**
     * Call active string
     */
    public static final String TEXT_CALL_ACTIVE = "cluster_call_active_text";

    /**
     * Calling string
     */
    public static final String TEXT_CALLING = "cluster_calling_text";

    /**
     * Incoming Call string
     */
    public static final String TEXT_INCOMING_CALL = "cluster_incoming_call_text";

    /**
     * Service class name used for binding with
     * service
     */
    public static final String DEVICE_SERVICE_CLASS = SERVICE_PACKAGE
            + "devicemanagerservice.DeviceManagerService";

    /**
     * Service class name used for binding with
     * Vehicle power service
     */
    public static final String VEHICLE_POWER_SERVICE_CLASS = "com.mitsubishielectric.ahu.efw.lib."
            + "vehiclepwrmgr.VehiclePowerService";

    /**
     * Package name used to start phone service on BootComplete
     */
    public static final String PACKAGE_NAME_PHONE = "com.mitsubishielectric.ahu.appservice"
            + ".phoneservice";

    /**
     * Intent tag to invoke phone.
     */
    public static final String TAG_PHONE_INTENT_ACTION = "com.mitsubishielectric.ahu.app.phone";

    /**
     * String constant to indicate the method names in reflection
     */
    public static final String METHOD_START_VOICE_RECOGNITION = "startVoiceRecognition";

    /**
     * String constant to indicate the method names in reflection
     */
    public static final String METHOD_STOP_VOICE_RECOGNITION = "stopVoiceRecognition";

    /**
     * String constant to indicate the send dtmf method name in reflection
     */
    public static final String METHOD_PLAY_DTMF_TONE = "sendDTMF";

    /**
     * Hexadecimal mask value
     */
    public static final int HEX_MASK = 0x00FF;
    /**
     * String constant to indicate the getAudioStatus method name in reflection.
     */
    public static final String METHOD_GET_AUDIO_STATE = "getAudioState";

    /**
     * PhoneConstants to indicate events for Voice recognition
     */
    public static final int INVALID_AG_EVENT_STATUS = -1;
    public static final String ACTION_AG_EVENT =
            "android.bluetooth.headsetclient.profile.action.AG_EVENT";
    public static final String EXTRA_VOICE_RECOGNITION =
            "android.bluetooth.headsetclient.extra.VOICE_RECOGNITION";


    /**
     * String constants to indicate field names in reflection
     */
    public static final String FIELD_HEADSET_CLIENT = "HEADSET_CLIENT";

    /**
     * IDs used for tab items in the pager view
     */
    public static final int TAB_ID_RECENTS = 1;

    /**
     * Action events for send message
     */
    public static final String ACTION_AUTO_REPLY_SEND_MESSAGE =
            SERVICE_PACKAGE + "devicemanagerservice.SEND_MESSAGE";
    public static final String EXTRA_TEL_NUMBER = "number";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_DEVICE_ADDRESS = "deviceAddress";

    /**
     * Integer constant to indicate call duration delay
     */
    public static final int CALL_DURATION_DELAY = 1000;

    /**
     * Constant to store time to disconnect audio.
     */
    public static final int DURATION_DELAY_TO_DISCONNECT_AUDIO = 3000;

    /**
     * Integer constant to indicate user connected device duration delay
     */
    public static final int USER_CONNECTED_DEVICE_DURATION = 15000;

    /**
     * Integer constant to indicate the buffer time for device auto connection
     */
    public static final int PHONE_AUTO_CONNECTION_BUFFER_TIME = 3000;

    /**
     * Variable for holding incoming call transfer timeout value in millisecond.
     */
    public static final int INCOMING_CALL_TRANSFER_TIMEOUT = 1000;

    /**
     * Constant to indicate empty String
     */
    public static final String STRING_EMPTY = "";

    /**
     * Variable to represent customAutoDndMsg.
     */
    public static final String CUSTOM_AUTO_DND_MSG = "customAutoDndMsg";

    /**
     * Constant to indicate space
     */
    public static final String SPACE = " ";

    /**
     * String constant to show the regex format for whitespace between strings.
     */
    public static final String REGEX_FORMAT_FOR_WHITESPACE = "\\s+";

    /**
     * String constant to show the replacement format for whitespace between strings.
     */
    public static final String REPLACEMENT_FORMAT_FOR_WHITESPACE = "";

    /**
     * Constant to indicate space
     */
    public static final String SPACE_STRING_FORMAT = "\' \' ";

    /**
     * Constant to indicate space
     */
    public static final String EMPTY_STRING_FORMAT = "\'\' ";

    /**
     * Constant Regex value for normalization
     */
    public static final String NORMALIZATION_REGEX_CHARACTERS = "\\p{M}";

    /**
     * Integer constant to indicate call duration zero
     */
    public static final int CALL_DURATION_ZERO = 0;
    /**
     * String constants to indicate the method names in reflection
     */
    public static final String METHOD_GET_TELECOM_CALL_ID = "getTelecomCallId";

    /**
     * Default volume for phone call
     */
    public static final int DEFAULT_VOLUME = 18;
    /**
     * Stream type for phone
     */
    public static final int TEL_STREAM_TYPE = 162;

    /**
     * Integer constant to set priority when BT not connected.
     */
    public static final int PRIORITY_WHEN_BT_NOT_CONNECTED = 90;

    /**
     * Integer constant to set priority when BT is connected.
     */
    public static final int PRIORITY_WHEN_BT_CONNECTED = 100;

    /**
     * Integer constant to set default priority for hybrid key for alexa case.
     */
    public static final int PRIORITY_FOR_HYBRID_KEY_DEFAULT = 0;

    /**
     * Integer constant to set priority when projection is connected.
     */

    public static final int PRIORITY_WHEN_PROJECTION_ACTIVE = 110;

    /**
     * Integer constant to set priority when projection is connected.
     */
    public static final int PRIORITY_WHEN_VR_KEY_PRESSED = 80;

    /**
     * Integer constant to set priority when call is active.
     */
    public static final int PRIORITY_WHEN_CALL_ACTIVE = 100;

    /**
     * Integer constant to set priority when there is an incoming call.
     */
    public static final int PRIORITY_WHEN_CALL_INCOMING = 120;

    /**
     * Integer constant to set priority for media keys while call is connected.
     */
    public static final int PRIORITY_FOR_MEDIA_KEYS = 50;

    /**
     * Integer constant to set priority when Phone module is in foreground.
     */
    public static final int TUNE_KNOB_PHONE_PRIORITY = 64;

    /**
     * Integer constant to set priority for ignoring tune knob operations during phone call.
     */
    public static final int TUNE_KNOB_CALL_PRIORITY = 50;

    /**
     * Integer constant to set tel key type.
     */
    public static final int KEY_TYPE_TEL = 1;

    /**
     * Integer constant to set VR key type.
     */
    public static final int KEY_TYPE_VR = 2;

    /**
     * Integer constant to set Media key type.
     */
    public static final int KEY_TYPE_MEDIA = 3;

    /**
     * Integer constant to set Media key type.
     */
    public static final int KEY_TYPE_MEDIA_SWC = 4;

    /**
     * Integer constant to set back hard key type.
     */
    public static final int KEY_TYPE_BACK_HK = 6;

    /**
     * Integer constant to set Phone key type(HDCC & DS).
     */
    public static final int KEY_TYPE_PHONE = 5;

    /**
     * Reset value for currently active call id storing variable
     */
    public static final int CURRENT_ACTIVE_CALL_ID_RESET = -1;

    /**
     * Reset value for currently call duration running call id storing variable
     */
    public static final int CALL_DURATION_RUNNING_CALL_ID_RESET = -1;
    /**
     * Constant indicates audio connected state.
     */
    public static final int STATE_AUDIO_CONNECTED = 2;
    /**
     * Constant indicates audio disconnected state.
     */
    public static final int STATE_AUDIO_DISCONNECTED = 0;

    /**
     * Constant indicates audio connected state.
     *
     */
    public static final int STATE_AUDIO_CONNECTING = 1;

    /**
     * Constant indicates list count in head unit.
     */
    public static final int DEVICE_AUDIO_STATE = 2;
    /**
     * Constant to indicates default audio state.
     */
    public static final int DEFAULT_AUDIO_STATE = -1;

    /**
     * Constant to indicate default market type.
     */
    public static final int DEFAULT_MARKET_TYPE = 2;

    /**
     * Constant to indicate default value for proxy phone information on cluster.
     */
    public static final int DEFAULT_PHONE_INFORMATION_ON_CLUSTER = 0;

    /**
     * Constant to indicate set value for proxy phone information on cluster.
     */
    public static final int PHONE_INFORMATION_PROXY_SET = 1;

    /**
     * Constant to indicate reset value for proxy phone information on cluster.
     */
    public static final int PHONE_INFORMATION_PROXY_RESET = 0;

    /**
     * Constant to indicate default proxy navigation presence.
     */
    public static final boolean DEFAULT_PROXY_NAV_PRESENCE = false;

    /**
     * Constant to indicate default proxy navigation presence.
     */
    public static final boolean ACTIVE = true;

    /**
     * Constant to indicate default proxy navigation presence.
     */
    public static final boolean NOT_ACTIVE = false;

    /**
     * Constant to indicate default country code.
     */
    public static final int DEFAULT_COUNTRY_CODE = 0;

    public static final int SIRI_STATUS_DEFAULT = -1;

    public static final int SIRI_STATUS_TRUE = 1;

    public static final int SIRI_STATUS_FALSE = 0;

    public static final int SIRI_STATUS_NOT_SUPPORTED = 2;

    public static final boolean VR_STATUS_NOT_SUPPORTED = false;
    /**
     * Constant to indicate default Emergency number;
     */
    public static final String DEFAULT_EMERGENCY_NUMBER = "112";

    /**
     * Constants to indicate indexes of Emergency numbers.
     */
    public static final int EMERGENCY_NUMBER_INDEX = 0;
    public static final int TOWING_NUMBER_INDEX = 1;

    /**
     * Integer constants for Market Type.
     */
    public static final int MARKET_TYPE_NAFTA = 0;
    public static final int MARKET_TYPE_EMEA = 1;
    public static final int MARKET_TYPE_LATAM = 2;
    public static final int MARKET_TYPE_APAC = 3;


    /**
     * Key for storing contact list count as zero.
     */
    public static final int CONTACTS_EMPTY = 0;

    /**
     * Default device index.
     */
    public static final int DEFAULT_DEVICE_INDEX = 0;

    /**
     * HFP profile value
     */
    public static final int HFP_PROFILE = 0;

    /**
     * PBAP profile value
     */
    public static final int PBAP_PROFILE = 1;
    /**
     * Key for checking type as contacts changed status when a change is observed in
     * ContactsObserver class.
     */
    public static final int CONTACTS_CHANGED = 0;
    /**
     * Key for storing Recent database name.
     */
    public static final String RECENT_DATABASE_NAME = "RECENTDB";

    /**
     * Key for storing default profile id.
     */
    public static final String DEFAULT_PROFILE_ID = "123456";
    /**
     * Key for storing Recent database version.
     */
    public static final int RECENT_DATABASE_VERSION = 1;
    /**
     * Integer constant for storing list size zero.
     */
    public static final int COUNT_ZERO = 0;

    /**
     * Integer constant for storing list size zero.
     */
    public static final int MAX_RETRY_COUNT = 10;

    /**
     * Integer constant for storing list size zero.
     */
    public static final int COUNT_TEN = 10;

    /**
     * Integer constant for storing invalid projection.
     */
    public static final int KEY_PROJECTION_INVALID = -1;
    /**
     * PhoneConstant to represent image compression quality
     */
    public static final int BITMAP_COMPRESSION_QUALITY = 70;
    /**
     * String constants to indicate data base values.
     */
    public static final String CREATE_TABLE = "CREATE TABLE ";
    public static final String OPEN_BRACES = " (";
    public static final String PRIMARY_KEY_AUTO_INCREMENT = " INTEGER PRIMARY KEY AUTOINCREMENT, ";
    public static final String TEXT_TYPE = " TEXT, ";
    public static final String DATE_TYPE = " DATE, ";
    public static final String DATE_TIME_TYPE = " DATETIME, ";
    public static final String INTEGER_TYPE = " INTEGER)";
    public static final String DROP_TABLE = "DROP TABLE IF EXISTS ";
    public static final String DELETE_TABLE = "DELETE FROM ";
    public static final String SELECT_TABLE = "SELECT * FROM ";
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String RECENT_LIMIT = "60";
    public static final String RECENT_LIMIT_FOR_WL = "60";
    public static final String RECENT_LATEST_TEN = "10";
    public static final int CONTACT_NUMBER_INDEX = 0;
    public static final int RECENT_TYPE_INDEX = 1;
    public static final int DATE_TIME_INDEX = 2;
    public static final int DATE_INDEX = 3;
    public static final int CALL_COUNT_INDEX = 4;
    public static final int CONTACT_NAME_INDEX = 5;
    public static final int CONTACT_ID_INDEX = 6;
    public static final String RECENT_COMMA = ",";
    public static final String CONTACTS_DELIMITER = ",";
    public static final String ORDER_DESC = " DESC";
    public static final String RECENT_MAX = "MAX(";
    public static final String RECENT_COUNT = "COUNT(";
    public static final String CLOSE_BRACES = ")";
    public static final String SINGLE_HYPHEN = "-";
    public static final int INDEX_ONE = 1;
    public static final int COUNT_ONE = 1;
    public static final int COUNT_TWO = 2;
    public static final int LATEST_RECENT_NUMBER = 0;
    public static final int LATEST_RECENT_TYPE = 1;
    public static final int INDEX_TWO = 2;
    public static final String RECENTS_DELIMITER = ",";
    public static final String INCOMING_TYPE = "1";
    public static final String OUTGOING_TYPE = "2";
    public static final String MISSED_TYPE = "3";

    /**
     * Key for storing recent local table name.
     */
    public static final String RECENT_TABLE_NAME = "RECENT_CALL_LOG";
    /**
     * Key for storing call log unique ID in recent table.
     */
    public static final String RECENT_CALL_ID = "ID";
    /**
     * Key for storing contact number column in recent table.
     * This is used for grouping the call log data.
     */
    public static final String RECENT_CONTACT_NUMBER_COL = "CONTACTNUMBER";
    /**
     * Key for storing contact name column in recent table.
     */
    public static final String RECENT_CONTACT_NAME_COL = "CONTACTNAME";
    /**
     * Key for storing call date with timestamp column in recent table.
     */
    public static final String RECENT_CALL_DATE_TIME_COL = "CALLDATETIME";
    /**
     * Key for storing call type column in recent table.
     * This is used for grouping the call log data.
     */
    public static final String RECENT_CALL_TYPE_COL = "CALLTYPE";
    /**
     * Key for storing call date without timestamp column in recent table.
     * This is used for grouping the call log data.
     */
    public static final String RECENT_CALL_DATE_COL = "CALLDATE";
    /**
     * Key for storing contact id column in recent table.
     */
    public static final String RECENT_CONTACT_ID_COL = "CONTACTID";
    /**
     * Key for storing device id column in recent table.
     */
    public static final String RECENT_DEVICE_ID_COL = "DEVICEID";
    /**
     * Default index zero.
     */
    public static final int DEFAULT_INDEX_ZERO = 0;

    /**
     * Phonetic name style value for japan market.
     */
    public static final int JAPANESE_PHONETIC_NAME_STYLE = 4;

    /**
     * Phonetic name style value for china market.
     */
    public static final int CHINESE_PHONETIC_NAME_STYLE = 3;

    /**
     * Default phonetic name style value.
     */
    public static final int DEFAULT_PHONETIC_NAME_STYLE = 0;

    /**
     * Default value zero.
     */
    public static final int DEFAULT_VALUE_ZERO = 0;

    /**
     * Default value zero.
     */
    public static final int SIZE_ZERO = 0;
    /**
     * Constants to denote vehicle model year.
     */
    public static final int VEHICLE_MODEL_YEAR_FOR_DT25 = 25;
    public static final int VEHICLE_MODEL_YEAR_FOR_5211 = 22;
    public static final int VEHICLE_MODEL_YEAR_DEFAULT = 20;
    public static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";

    /**
     * Constants to denote converted call status for IUserDataManager.
     */
    public static final String CALL_STATUS_IDLE = "IDLE";
    public static final String CALL_STATUS_WAITING = "WAITING";
    public static final String CALL_STATUS_DIALING = "DIALING";
    public static final String CALL_STATUS_ACTIVE = "ACTIVE";
    public static final String CALL_STATUS_RINGING = "RINGING";
    public static final String CALL_STATUS_HOLD = "ON_HOLD";

    /**
     * Default value one.
     */
    public static final int DEFAULT_VALUE_ONE = 1;

    /**
     * Default value two.
     */
    public static final int DEFAULT_VALUE_TWO = 2;

    /**
     * Default value twenty.
     */
    public static final int DEFAULT_VALUE_TWENTY = 20;

    /**
     * Invalid byte array length.
     */
    public static final int INVALID_BYTE_ARRAY_LENGTH = -1;
    /**
     * Default size of formatting number for search
     */
    public static final int DEFAULT_SIZE_EIGHT = 8;
    /**
     * Key for checking invalid position in list.
     */
    public static final int INVALID_POSITION_OF_RESULT_SET = -1;
    /**
     * Key for checking invalid position.
     */
    public static final int INVALID_PRIORITY = -1;
    /**
     * Key for checking invalid value.
     */
    public static final int INVALID_VALUE = -1;
    /**
     * Constant indicates empty contact name.
     */
    public static final String EMPTY_CONTACT_NAME = "";
    /**
     * Package name used for contact fetching.
     */
    public static final String PACKAGE_PBAPSINK = "com.android.bluetooth.pbapsink";

    /**
     * Key used for fetching corresponding market area.
     */
    public static final String PROXY_MARKET_AREA = "PROXI_MARKET_AREA";

    /**
     * Key used for fetching corresponding country code.
     */
    public static  final  String PROXY_COUNTRY_CODE = "PROXI_COUNTRY_CODE";

    /**
     * Key used for fetching corresponding PNET country code.
     */
    public static  final  String PROXY_PNET_COUNTRY_CODE = "PNET_PROXI_DESTINATION";

    /**
     * Key used for fetching corresponding can architecture.
     */
    public static final String PROXY_CAN_ARCHITECTURE = "CAN_ARCHI";

    /**
     * Key used for fetching TBM connection status.
     */
    public static  final  String PROXI_TBM_CONNECTION_STATUS = "PROXI_CAN_NODE_35";

    /**
     * Key used for fetching  Phone_Repetition Proxy parameter.
     */
    public static  final  String PROXY_PHONE_REPETITION = "PROXI_PHONE_REPETITION";

    /**
     * String constants to indicate Bluetooth UUID
     */
    public static final ParcelUuid UUID_IAP2 = ParcelUuid.fromString(
            "fecacade-afde-cade-defa-cade00000000");

    /**
     * Key used for fetching  Phone_Repetition Proxy parameter Absent.
     */
    public static  final  int PHONE_REPETITION_ABSENT = 0;

    /**
     * Key used for fetching  Phone_Repetition Proxy parameter Absent.
     */
    public static  final  int PHONE_REPETITION_PRESENT = 1;

    /**
     * boolean constant for Phone repetition status true
     */
    public static final boolean PHONE_REPETITION_STATUS_TRUE = true;
    /**
     * boolean constant for Phone repetition status false
     */
    public static final boolean PHONE_REPETITION_STATUS_FALSE = false;

    /**
     * Key used for fetching  Phone_Browsing Proxy parameter.
     */
    public static  final  String PROXY_PHONE_BROWSING_ENABLE = "PROXI_BROWSING_ENABLE";

    /**
     * Key used for fetching  Phone_Browsing Proxy parameter Absent.
     */
    public static  final  int PHONE_BROWSING_ABSENT = 0;

    /**
     * Key used for fetching  Phone_Browsing Proxy parameter Absent.
     */
    public static  final  int PHONE_BROWSING_PRESENT = 1;

    /**
     * Key used for fetching Ecall proxy parameter
     */
    public static final String PROXY_ECALL = "PROXI_ECALL_BUTTON_VARIANT";

    /**
     * Key used for fetching Ecall proxy parameter for PNet vehicles
     */
    public static final String PNET_PROXY_ECALL = "PNET_PROXI_ECALL_BUTTON_VARIANT";

    /**
     * Key used for fetching vehicle model proxy parameter
     */
    public static final String PROXY_VEHICLE_MODEL = "VEHICLE_MODEL";

    /**
     * boolean constant for Phone Browsing status true
     */
    public static final boolean PHONE_BROWSING_STATUS_TRUE = true;
    /**
     * boolean constant for Phone Browsing status false
     */
    public static final boolean PHONE_BROWSING_STATUS_FALSE = false;

    /**
     * Constant indicates favorite contacts  maximum count for 7, 10.25 & 10.1P Variants.
     */
    public static final int FAVORITE_CONTACTS_MAX_COUNT = 15;

    /**
     * Constant indicates favorite contacts  maximum count.
     */
    public static final int FAVORITE_CONTACTS_MAX_COUNT_WL = 18;

    /**
     * Constant indicates favorite contacts  maximum count.
     */
    public static final int FAVORITE_CONTACTS_MAX_COUNT_TEN_DOT_ONE = 18;

    /**
     * Key for checking contact count is invalid or not.
     */
    public static final int CONTACT_COUNT_INVALID = -1;

    /**
     * Voice Recognition Status
     */
    public static final int VOICE_RECOGNITION_CONNECTED = 1;

    /**
     * Voice Recognition Status
     */
    public static final int VOICE_RECOGNITION_DISCONNECTED = 0;

    /**
     * Fake Call Status
     */
    public static final int FAKE_CALL_INACTIVE = 0;

    /**
     * Ring timer durations.
     */
    public static final int TWO_SECONDS_TIME = 2000;
    public static final int ONE_SECOND_TIME = 1000;

    /**
     * Fake Call Status
     */
    public static final int FAKE_CALL_ACTIVE = 1;

    /**
     * PhoneConstants for Global settings table
     */
    public static final String PHONE_DB_NAME = "PhoneDatabase";
    public static final int PHONE_DB_VERSION = 1;


    /**
     * PhoneConstants for Call details table
     */
    public static final String CALL_DB_NAME = "CallDatabase";
    public static final int CALL_DB_VERSION = 1;

    /**
     * PhoneConstants for Call details.
     */
    public static final String CONTACT_NAME_EMERGENCY_NUMBER = "phone_textview_contacts_emergency_number";
    public static final String CONTACT_NAME_TOWING_NUMBER = "phone_call_textview_towing_number";
    public static final String CONTACT_NAME_CONFERENCE_CALL = "phone_textview_call_conference";
    public static final String CONTACT_NAME_PRIVATE_NUMBER = "phone_textview_incoming_private_number";

    /**
     * PhoneConstants for the table name to store the PhoneBook size count
     */
    public static final String TABLE_NAME_PHONEBOOK_SIZE = "table_phonebook_size";

    /**
     * PhoneConstants for phoneBook count table
     */
    public static final String TABLE_NAME_PHONEBOOK_COUNT = "table_phonebook_count";
    public static final String COLUMN_PHONE_ID = "phone_id";
    public static final String COLUMN_DEVICE_ID = "device_id";
    public static final String COLUMN_PHONEBOOK_COUNT = "phonebook_count";
    public static final int ROW_LIMIT_TABLE = 4;
    public static final int CONST_INSERT_ERROR = -1;
    public static final int CONST_UPDATE_FAILURE = 0;
    public static final String CONST_EQUALS_WHERE = " = ?";
    public static final String CONST_EQUALS = " = ";
    public static final String CONST_AND = " AND ";
    public static final String CONST_SINGLE_QOUTE = "'";


    /**
     * PhoneConstants for total call count table
     */
    public static final String TABLE_NAME_CALL_COUNT = "table_total_call_count";
    public static final String COLUMN_CALL_COUNT_ID = "call_count_id";
    public static final String COLUMN_CALL_COUNT = "call_count";
    public static final int CALL_COUNT_UNIQUE_ID = 1001;

    /**
     * Integer constants to identify array index
     */
    public static final int ARRAY_INDEX_ZERO = 0;

    /**
     * Bundle notification id constant
     */
    public static final String BUNDLE_NOTIFICATION_ID = "BUNDLE_NOTIFICATION_ID";

    /**
     * Variable to store the status of event triggered from SWC key(Pickup/Phone/VR)
     */
    public static final String BUNDLE_FROM_SWC_KEY_EVENT = "BUNDLE_FROM_SWC_KEY_EVENT";

    /**
     * represents the ipc browsing call list limit
     */
    public static final int IPC_LATEST_CALL_LIST_LIMIT = 10;

    /**
     * permission to  send protected broadcast
     */
    public static final String BROADCAST_PERMISSION_PHONE_SERVICE
            = "com.mitsubishielectric.ahu.appservice.phone.ACCESS_PHONE_BROADCAST";

    /**
     * permission to  send protected broadcast to Tom-Tom
     */
    public static final String BROADCAST_PERMISSION_PHONE_SERVICE_MELCO_APPS
            = "com.mitsubishielectric.ahu.permission.common.ACCESS_MELCO_APPS";

    /**
     * represents the invalid country code.
     */
    public static final int INVALID_COUNTRY_CODE = -1;

    /**
     * Represents the int literal to convert the byte to unsigned value.
     */
    public static final int UNSIGNED_CONVERTER_CONSTANT = 0xFF;

    /**
     * represents the character index count zero
     */
    public static final int ABC_CHARACTER_INDEX_COUNT_ZERO = 0;

    /**
     * represents the character index position zero
     */
    public static final int ABC_CHARACTER_INDEX_POSITION_ZERO = 0;

    /**
     * Constant to represent minimum cipher size for encryption/decryption
     */
    public static final int MIN_CIPHER_SIZE = 1024;

    /**
     * Constant to represent preferred cipher size for encryption/decryption
     */
    public static final int CIPHER_SIZE = MIN_CIPHER_SIZE * 32;

    /**
     * Constant to represent preferred buffer for encryption/decryption
     */
    public static final int BUFFER_SIZE = CIPHER_SIZE * 2;

    /**
     * Constant to represent IV filesize for encryption/decryption
     */
    public static final int IV_FILE_SIZE = 16;

    /**
     * Constant to represent invalid call Id
     */
    public static final int INVALID_CALL_ID = -1;

    /**
     * Constant indicates DMM call Id minimum count.
     */
    public static final int DMM_CALL_ID_MIN = 1;

    /**
     * Constant indicates DMM call Id maximum count.
     */
    public static final int DMM_CALL_ID_MAX = 99;

    /**
     * Constant indicates DMM call Id Add count.
     */
    public static final int DMM_CALL_ID_ADD_VALUE = 1;

    /**
     * Constant for default bundle value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * System service Binder type.
     */
    public static final String BINDER_TYPE = "binderType";

    /**
     * Constant to represent enabled status of system settings
     */
    public static final int ITEM_ENABLED = 1;


    /**
     * Constant to represent append value for DecryptContactTask
     */
    public static final String DECRYPT_CONTACT_TASK_APPEND_CHARR = ",";

    /**
     * Constant for mic mute status in a bundle.
     */
    public static final String BUNDLE_INT_MICMUTE_STATUS = "BUNDLE_INT_MICMUTE_STATUS";

    /**
      * Constant values CALL status
      */
    public static final  int CALL_NOT_ACTIVE = 0;
    public static final  int CALL_ACTIVE = 2;

    /**
     * Constant values VR status
     */
    public static final  int VR_NOT_ACTIVE = 0;
    public static final  int VR_ACTIVE = 1;

    public static final int TRUE = 1;
    public static final int FALSE = 0;

    /**
     * AudioSourceID list
     */
    public static final List<Integer> AUDIOSOURCEID_LIST = Arrays
            .asList(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL,
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_SIRI_EFM_VR,
            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR);

    /**
     * Variable for storing audio source id
     */
    public static final int TOMTOM_VR_AUDIOSOURCE_ID = 105;

    /**
     * Variable for storing alexa audio source id
     */
    public static final int ALEXA_VR_AUDIOSOURCE_ID = 113;

    /**
     * Sting Constants for Vehicle Model.
     */
    @StringDef({
            VehicleModel.BEV,
            VehicleModel.WL,
            VehicleModel.TORO,
            VehicleModel.STRADA,
            VehicleModel.TORO_MCA,
            VehicleModel.COMPASS,
            VehicleModel.ARGOX,
            VehicleModel.DUV,
            VehicleModel.RENEGADE,
            VehicleModel.RENEGADE_MCA,
            VehicleModel.HDCC,
            VehicleModel.DT,
            VehicleModel.RU,
            VehicleModel.DS,
            VehicleModel.PROMASTER,
            VehicleModel.UNKNOWN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String BEV = "500BEV";
        String WL = "G.Cherokee";
        String TORO = "Toro";
        String STRADA = "Strada";
        String TORO_MCA = "Toro MCA";
        String COMPASS = "Compass";
        String ARGOX = "363";
        String DUV = "598";
        String RENEGADE = "Renegade";
        String RENEGADE_MCA = "Renegade_MCA";
        String DUCATO_MCA = "250";
        String TIPO = "Tipo";
        String HDCC = "DJ/D2";
        String DT = "DT";
        String DT25 = "DT25";
        String RU = "RU";
        String DS = "DS";
        String PROMASTER = "637MCA";
        String UNKNOWN = "Unknown";
    }

    /**
     * Constant to denote invalid vehicle model
     */
    public static final int INVALID_VEHICLE_CONFIGURATION = 0;

    /**
     * Constant to denote vehicle line configuration proxi
     */
    public static final String PROXI_VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
    public static final long HUNDRED_MS = 100;
    public static final long THREE_HUNDRED_MS = 300;
    public static final long FIVE_HUNDRED_MS = 500;

    /**
     * PhoneConstants indicate key value.
     */
    @IntDef({Key.PHONE_ANSWER,
            Key.PHONE_HANGUP,
            Key.VOICE_RECOGNITION})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Key {
        int PHONE_ANSWER = 5;
        int PHONE_HANGUP = 6;
        int VOICE_RECOGNITION = 8;
    }

    /**
     * Constant for Key action.
     */
    @IntDef({KeyAction.PRESS,
            KeyAction.LONG_PRESS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyAction {
        int PRESS = 1;
        int LONG_PRESS = 3;
    }

    /**
     * Extended service manager package name
     */
    public static final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager";

    /**
     * Extended service manager class name
     */
    public static final String ESM_SERVICE = "ExtSrvMngService";

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = ".FeatureSetService";

    /**
     * PhoneConstants for Notification type.
     */
    @IntDef({NotificationType.NOTIFY_CALL_STATUS,
            NotificationType.NOTIFY_CALL_DURATION,
            NotificationType.NOTIFY_MUTE_STATUS,
            NotificationType.NOTIFY_CONTACTS_LIST_CHANGED,
            NotificationType.NOTIFY_RECENTS_LIST_CHANGED,
            NotificationType.NOTIFY_VOICE_RECOGNITION_CHANGE,
            NotificationType.NOTIFY_FAVORITE_CONTACTS_CHANGED,
            NotificationType.NOTIFY_DD_ERESTRICTION,
            NotificationType.NOTIFY_VEHICLE_POWER_STATUS,
            NotificationType.NOTIFY_EMERGENCY_NUMBER_CHANGED,
            NotificationType.NOTIFY_CALL_AVAILABILITY_CHANGED,
            NotificationType.NOTIFY_PHONE_DATA_DOWNLOAD_STATE_CHANGED,
            NotificationType.NOTIFY_THREE_CALL_AVAILABILITY_CHANGED,
            NotificationType.NOTIFY_SEARCH_FINISHED,
            NotificationType.NOTIFY_TUNE_KNOB_SCROLL_RIGHT,
            NotificationType.NOTIFY_TUNE_KNOB_SCROLL_LEFT,
            NotificationType.NOTIFY_TUNE_KNOB_BROWSE_ENTER,
            NotificationType.NOTIFY_MISS_CALL,
            NotificationType.NOTIFY_ZERO_RECENT_LIST_COUNT,
            NotificationType.NOTIFY_RECENT_LIST_DOWNLOAD_COMPLETE,
            NotificationType.NOTIFY_RINGTONE_MUTE_CHANGE,
            NotificationType.NOTIFY_CALL_STATUS_CP,
            NotificationType.NOTIFY_CALL_DURATION_CP,
            NotificationType.NOTIFY_MISSED_CALL_MESSAGE_STATUS,
            NotificationType.NOTIFY_MIC_MUTE_STATUS,
            NotificationType.NOTIFY_MARKET_TYPE_CHANGE,
            NotificationType.NOTIFY_CP_FAV_CHANGED,
            NotificationType.NOTIFY_CP_RECENTS_CHANGED,
            NotificationType.NOTIFY_SCREEN_OFF_STATUS,
            NotificationType.NOTIFY_CALL_STATUS_APP_RESTART,
            NotificationType.NOTIFY_SIRI_STATUS_TO_MEDIA,
            NotificationType.NOTIFY_PHONE_CALL_STATUS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface NotificationType {
        int NOTIFY_CALL_STATUS = 1;
        int NOTIFY_CALL_DURATION = 2;
        int NOTIFY_MUTE_STATUS = 3;
        int NOTIFY_CONTACTS_LIST_CHANGED = 4;
        int NOTIFY_RECENTS_LIST_CHANGED = 5;
        int NOTIFY_VOICE_RECOGNITION_CHANGE = 6;
        int NOTIFY_FAVORITE_CONTACTS_CHANGED = 7;
        int NOTIFY_SEARCH_FINISHED = 8;
        int NOTIFY_DD_ERESTRICTION = 9;
        int NOTIFY_TUNE_KNOB_SCROLL_RIGHT = 10;
        int NOTIFY_TUNE_KNOB_SCROLL_LEFT = 11;
        int NOTIFY_TUNE_KNOB_BROWSE_ENTER = 12;
        int NOTIFY_VEHICLE_POWER_STATUS = 13;
        int NOTIFY_ZERO_RECENT_LIST_COUNT = 14;
        int NOTIFY_EMERGENCY_NUMBER_CHANGED = 15;
        int NOTIFY_CALL_AVAILABILITY_CHANGED = 16;
        int NOTIFY_PHONE_DATA_DOWNLOAD_STATE_CHANGED = 17;
        int NOTIFY_MISS_CALL = 18;
        int NOTIFY_THREE_CALL_AVAILABILITY_CHANGED = 19;
        int NOTIFY_RECENT_LIST_DOWNLOAD_COMPLETE = 20;
        int NOTIFY_RECENT_LIST_NEW_ENTRY = 21;
        int NOTIFY_RINGTONE_MUTE_CHANGE = 22;
        int NOTIFY_CALL_STATUS_CP = 23;
        int NOTIFY_CALL_DURATION_CP = 24;
        int NOTIFY_MISSED_CALL_MESSAGE_STATUS = 25;
        int NOTIFY_MIC_MUTE_STATUS = 26;
        int NOTIFY_MARKET_TYPE_CHANGE = 27;
        int NOTIFY_CP_FAV_CHANGED = 28;
        int NOTIFY_CP_RECENTS_CHANGED = 29;
        int NOTIFY_SCREEN_OFF_STATUS = 30;
        int NOTIFY_CALL_STATUS_APP_RESTART = 31;
        int NOTIFY_SIRI_STATUS_TO_MEDIA = 32;
        int NOTIFY_PHONE_CALL_STATUS = 33;
    }

    /**
     * Constant indicates broadcast type.
     */
    @StringDef({KeyType.KEY_DEVICE_ID,
            KeyType.KEY_SEARCH_TEXT,
            KeyType.KEY_SEARCH_TYPE,
            KeyType.KEY_SEARCH_RESULT_COUNT,
            KeyType.KEY_RECENTS_COUNT,
            KeyType.KEY_CONTACTS_COUNT,
            KeyType.KEY_VOICE_RECOGNITION,
            KeyType.KEY_FAVORITES_CONTACTS_LIST,
            KeyType.KEY_DD_ERESTRICTION,
            KeyType.KEY_VEHICLE_POWER_STATUS,
            KeyType.KEY_RINGTONE_MUTE_STATUS
    })

    /**
     * Constants indicates favorite contacts Info type.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteContactsInfoCode {
        int FULL_FAVORITE_LIST = 9;
        int EMPTY_FAVORITE_LIST = 10;
        int UPDATED_FAVORITE_LIST = 11;
        int LAST_MULTIFRAME_FAVORITE = 12;
        int SHOW_BROWSING = 13;
        int EXIT_BROWSING = 14;
        int OTHER = 15;
        int INTERMEDIATE_MULTIFRAME_FAVORITE = 16;
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyType {
        String KEY_DEVICE_ID = COLUMN_DEVICE_ID;
        String KEY_SEARCH_TEXT = "search_text";
        String KEY_SEARCH_TYPE = "search_type";
        String KEY_SEARCH_RESULT_COUNT = "search_result_count";
        String KEY_RECENTS_COUNT = "recents_count";
        String KEY_CONTACTS_COUNT = "contact_count";
        String KEY_VOICE_RECOGNITION = "KEY_VOICE_RECOGNITION";
        String KEY_FAVORITES_CONTACTS_LIST = "key_favorite_contacts_list";
        String KEY_DD_ERESTRICTION = "key_dd_restriction";
        String KEY_VEHICLE_POWER_STATUS = "key_vehicle_power_status";
        String KEY_DOWNLOAD_STATE = "key_download_state";
        String KEY_RINGTONE_MUTE_STATUS = "key_ringtone_mute_status";
        String KEY_MISSED_CALL_MESSAGE = "key_missed_call_message";
    }

    /**
     * Constant indicates CP call status.
     */
    @IntDef({DmmCallStatus.PHONE_READY,
            DmmCallStatus.PHONE_DISCONNECTED,
            DmmCallStatus.INCOMING_CALL,
            DmmCallStatus.OUTGOING_CALL,
            DmmCallStatus.CALL_ACTIVED,
            DmmCallStatus.CALL_HELD,
            DmmCallStatus.CALL_ENDED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DmmCallStatus {
        int INVALID_CALL = -1;
        int PHONE_READY = 18;
        int PHONE_DISCONNECTED = 19;
        int INCOMING_CALL = 20;
        int OUTGOING_CALL = 21;
        int CALL_ACTIVED = 22;
        int CALL_HELD = 23;
        int CALL_ENDED = 24;
    }

    /**
     * Constant indicates CP call hold status.
     */
    @IntDef({DmmCallHoldStatus.HOLD,
            DmmCallHoldStatus.UNHOLD
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DmmCallHoldStatus {
        int HOLD = 1;
        int UNHOLD = 0;
    }

    /**
     * Constant indicates CP call mute status.
     */
    @IntDef({DmmCallMuteStatus.MUTE,
            DmmCallMuteStatus.UNMUTE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DmmCallMuteStatus {
        int MUTE = 1;
        int UNMUTE = 0;
    }

    /**
     * Constant indicates connected device profiles.
     */
    @IntDef({
            ProfileType.KEY_PBAP_PROFILE,
            ProfileType.KEY_HFP_PROFILE,
            ProfileType.KEY_A2DP_PROFILE,
            ProfileType.KEY_AVRCP_PROFILE,
            ProfileType.KEY_ANDROID_AUTO_PROFILE,
            ProfileType.KEY_CAR_PLAY_PROFILE,
            ProfileType.KEY_CAR_LIFE_PROFILE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProfileType {
        int KEY_PBAP_PROFILE = DeviceConstants.PROFILE_PBAP;
        int KEY_HFP_PROFILE = DeviceConstants.PROFILE_HFP;
        int KEY_A2DP_PROFILE = DeviceConstants.PROFILE_A2DP;
        int KEY_AVRCP_PROFILE = DeviceConstants.PROFILE_AVRCP;
        int KEY_ANDROID_AUTO_PROFILE = DeviceConstants.PROFILE_ANDROID_AUTO;
        int KEY_CAR_PLAY_PROFILE = DeviceConstants.PROFILE_CAR_PLAY;
        int KEY_CAR_LIFE_PROFILE = DeviceConstants.PROFILE_CAR_LIFE;
    }


    /**
     * Constants indicates Phone Browsing Info type.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBrowsingInfoCode {
        int CLEAR_BROWSING = 0;
        int FULL_LIST_LAST_CALL = 1;
        int UPDATE_ROW_LAST_CALL = 2;
        int LAST_MULTI_FRAME_LAST_CALL = 3;
        int INFORMATION_NOT_AVAILABLE = 4;
        int EMPTY_CALL_LIST = 5;
        int SHOW_BROWSING = 6;
        int EXIT_BROWSING = 7;
        int OTHER = 8;
    }

    /**
     * Constant indicates database table names
     */
    @StringDef({TableName.ACCOUNTS,
            TableName.RAW_CONTACTS,
            TableName.DATA })


    @Retention(RetentionPolicy.SOURCE)
    public @interface TableName {
        String ACCOUNTS = "accounts";
        String RAW_CONTACTS = "raw_contacts";
        String DATA = "data";

    }


    /**
     * Constant indicates columns for Join tables
     */
    @StringDef({DataColumnJoin.DATA_RAW_CONTACT_ID,
            DataColumnJoin.RAW_CONTACTS_CONTACT_ID
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DataColumnJoin {
        String DATA_RAW_CONTACT_ID = "data.raw_contact_id";
        String RAW_CONTACTS_CONTACT_ID = "raw_contacts.contact_id";
    }

    /**
     * Constant indicates Account table column name
     */
    @StringDef({AccountsColumn.ID,
            AccountsColumn.ACCOUNT_NAME,
            AccountsColumn.ACCOUNT_TYPE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AccountsColumn {
        String ID = "_id";
        String ACCOUNT_NAME = "account_name";
        String ACCOUNT_TYPE = "account_type";
    }

    /**
     * PhoneConstants indicates Raw Contacts table column name
     */
    @StringDef({RawContactsColumn.ID,
            RawContactsColumn.ACCOUNT_NAME,
            RawContactsColumn.CONTACT_ID,
            RawContactsColumn.CONTACT_HASHCODE,
            RawContactsColumn.DISPLAY_NAME,
            RawContactsColumn.GIVEN_NAME,
            RawContactsColumn.FAMILY_NAME,
            RawContactsColumn.MIDDLE_NAME,
            RawContactsColumn.PHONETIC_GIVEN_NAME,
            RawContactsColumn.PHONETIC_MIDDLE_NAME,
            RawContactsColumn.PHONETIC_FAMILY_NAME,
            RawContactsColumn.NORMALISED_DISPLAY_NAME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface RawContactsColumn {
        String ID = "_id";
        String ACCOUNT_NAME = "account_name";
        String CONTACT_ID = "contact_id";
        String CONTACT_HASHCODE = "contact_hashcode";
        String DISPLAY_NAME = "display_name";
        String GIVEN_NAME = "given_name";
        String FAMILY_NAME = "family_name";
        String MIDDLE_NAME = "middle_name";
        String PHONETIC_GIVEN_NAME = "phonetic_given_name";
        String PHONETIC_MIDDLE_NAME = "phonetic_middle_name";
        String PHONETIC_FAMILY_NAME = "phonetic_family_name";
        String NORMALISED_DISPLAY_NAME = "normalised_display_name";

    }

    /**
     * PhoneConstants indicates favorite contacts table column names
     */
    @StringDef({FavoriteContactsColumn.ID,
            FavoriteContactsColumn.POSITION,
            FavoriteContactsColumn.CONTACT_NAME,
            FavoriteContactsColumn.CONTACT_TYPE,
            FavoriteContactsColumn.CONTACT_NUMBER,
            FavoriteContactsColumn.DEVICE_ID,
            FavoriteContactsColumn.PROFILE_ID,
            FavoriteContactsColumn.CONTACT_ID,
            FavoriteContactsColumn.HASHCODE,
            FavoriteContactsColumn.CONTACT_POSITION,
            FavoriteContactsColumn.IS_SHORTCUT,
            FavoriteContactsColumn.SHORTCUT_ID
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteContactsColumn {
        String ID = "_id";
        String POSITION = "position";
        String CONTACT_NAME = "contact_name";
        String CONTACT_TYPE = "contact_type";
        String CONTACT_NUMBER = "contact_number";
        String DEVICE_ID = COLUMN_DEVICE_ID;
        String PROFILE_ID = "profile_id";
        String CONTACT_ID = "contact_id";
        String HASHCODE = "hashcode";
        String CONTACT_POSITION = "contact_position";
        String IS_SHORTCUT = "is_shortcut";
        String SHORTCUT_ID = "shortcut_id";
    }

    /**
     * PhoneConstants indicates mime type of row in data table
     */
    @StringDef({MimeType.NAME,
            MimeType.NUMBER,
            MimeType.PHOTO})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MimeType {
        String NAME = "vnd.android.cursor.item/name";
        String NUMBER = "vnd.android.cursor.item/phone_v2";
        String PHOTO = "vnd.android.cursor.item/photo";
    }

    /**
     * PhoneConstants indicates Contact name structure
     */
    @StringDef({StructuredName.DISPLAY_NAME,
            StructuredName.GIVEN_NAME,
            StructuredName.FAMILY_NAME,
            StructuredName.MIDDLE_NAME,
            StructuredName.PHONETIC_GIVEN_NAME,
            StructuredName.PHONETIC_MIDDLE_NAME,
            StructuredName.PHONETIC_FAMILY_NAME,
            StructuredName.PHONETIC_NAME_STYLE,
            StructuredName.PHONETIC_DISPLAY_NAME,
            StructuredName.PINYIN_NAME,
            StructuredName.SECONDARY_DISPLAY_NAME,
            StructuredName.LANGUAGE_TYPE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface StructuredName {
        String DISPLAY_NAME = DataColumn.DATA1;
        String GIVEN_NAME = DataColumn.DATA2;
        String FAMILY_NAME = DataColumn.DATA3;
        String MIDDLE_NAME = DataColumn.DATA5;
        String PHONETIC_GIVEN_NAME = DataColumn.PHONETIC_FIRST_NAME;
        String PHONETIC_MIDDLE_NAME = DataColumn.PHONETIC_SECOND_NAME;
        String PHONETIC_FAMILY_NAME = DataColumn.PHONETIC_LAST_NAME;
        String PHONETIC_NAME_STYLE = DataColumn.PHONETIC_NAME_STYLE;
        String PHONETIC_DISPLAY_NAME = DataColumn.PHONETIC_DISPLAY_NAME;
        String PINYIN_NAME = DataColumn.PINYIN;
        String SECONDARY_DISPLAY_NAME = DataColumn.SECONDARY_DISPLAY_NAME;
        String LANGUAGE_TYPE = DataColumn.LANGUAGE_TYPE;
    }

    /**
     * PhoneConstants to indicates Phone structure
     */
    @StringDef({Phone.TYPE,
            Phone.NUMBER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Phone {
        String TYPE = DataColumn.DATA2;
        String NUMBER = DataColumn.DATA1;
    }

    /**
     * PhoneConstants to indicates Photo structure
     */
    @StringDef(Photo.CONTACT_PHOTO)
    @Retention(RetentionPolicy.SOURCE)
    public @interface Photo {
        String CONTACT_PHOTO = DataColumn.DATA15;
    }

    /**
     * PhoneConstants to indicates Bundle structure
     */
    @StringDef({ContactBundle.DEVICE_ID,
            ContactBundle.LAST_FETCH_CONTACT_ID,
            ContactBundle.PHONEBOOK_LIST,
            ContactBundle.IMAGE_LIST,
            ContactBundle.IMAGE_ARRAY,
            ContactBundle.HASH_CODE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ContactBundle {
        String DEVICE_ID = COLUMN_DEVICE_ID;
        String LAST_FETCH_CONTACT_ID = "last_fetch_contact_id";
        String PHONEBOOK_LIST = "phonebook_list";
        String IMAGE_LIST = "image_list";
        String IMAGE_ARRAY = "image_array";
        String HASH_CODE = "hash_code";


    }

    /**
     * Search type constants.
     */
    @IntDef({SearchType.SEARCH_BY_NUMBER,
            SearchType.SEARCH_BY_NAME
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SearchType {
        int SEARCH_BY_NUMBER = 1;
        int SEARCH_BY_NAME = 2;
    }

    /**
     * PhoneConstants used to indicate the phone data download status
     */
    @IntDef({DownloadStatus.DOWNLOAD_NOT_STARTED,
            DownloadStatus.DOWNLOAD_ONGOING,
            DownloadStatus.DOWNLOAD_COMPETED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DownloadStatus {
        int DOWNLOAD_NOT_STARTED = 1;
        int DOWNLOAD_ONGOING = 2;
        int DOWNLOAD_COMPETED = 3;
    }

    /**
     * PhoneConstants for define start and stop interrupt.
     */
    @IntDef({AudioInterruptRequest.START,
            AudioInterruptRequest.STOP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioInterruptRequest {
        int START = 1;
        int STOP = 0;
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
     * Constant indicates tune knob scroll type.
     */
    @StringDef({ScrollType.KEY_TUNE_KNOB_SCROLL_LEFT,
            ScrollType.KEY_TUNE_KNOB_SCROLL_RIGHT,
            ScrollType.KEY_TUNE_KNOB_BROWSE_ENTER
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScrollType {
        String KEY_TUNE_KNOB_SCROLL_LEFT = "property_type_left";
        String KEY_TUNE_KNOB_SCROLL_RIGHT = "property_type_right";
        String KEY_TUNE_KNOB_BROWSE_ENTER = "property_browse_enter";
        String KEY_SCREEN_OFF_STATUS = "property_screen_off";
    }

    /**
     * Constant indicates market type.
     */
    @StringDef({MarketType.KEY_MARKET_TYPE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketType {
        String KEY_MARKET_TYPE = "property_market_type";
    }

    /**
     * Constant indicates Vehicle power status
     */
    @IntDef({VehiclePowerStatus.ON_APP_START,
            VehiclePowerStatus.ON_APP_RESTART,
            VehiclePowerStatus.ON_APP_RESUME,
            VehiclePowerStatus.ON_APP_STOP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehiclePowerStatus {
        int ON_APP_START = 1;
        int ON_APP_RESTART = 2;
        int ON_APP_RESUME = 3;
        int ON_APP_STOP = 4;
    }


    /**
     * Phone Constant for Personal Account values
     */
    public static final String PERSONAL_ACT_URL_CONTENT = "content://";
    public static final String PERSONAL_ACT_URL_SLASH = "/";
    public static final String PERSONAL_ACT_KEY_FOR_EMGNCY_DATA = "PHONE_EMERGENCY_NUMBER_DATA";
    public static final int PERSONAL_ACT_INVALID_RESULT_INDEX = -1;

    /**
     * Phone constant to key to store Emergency data
     */
    public static final String  KEY_FOR_EMGNCY_DATA = "PHONE_EMERGENCY_NUMBER";

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    public static final int DD_DEFAULT_VALUE = 0;

    /**
     * Constant for keeping the IPC Service package name
     */
    public static final String IPC_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice";

    /**
     * Constant for keeping the IPC Service class name
     */
    public static final String IPC_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice.IpcManagerService";

    /**
     * Constant to keep zero index of call list
     */
    public static final int CALL_LIST_INDEX_ZERO = 0;

    /**
     * Constant to keep zero index of call list
     */
    public static final int CALL_LIST_INDEX_ONE = 1;

    /**
     * constant to keep Call list count zero value
     */
    public static final int CALL_LIST_COUNT_ZERO = 0;

    /**
     * constant to keep Call list count one value
     */
    public static final int CALL_LIST_COUNT_ONE = 1;

    /**
     * constant to keep return value one.
     */
    public static final int RETURN_VALUE_ONE = 1;

    /**
     * constant to keep return value one.
     */
    public static final int RETURN_VALUE_NEGATIVE_ONE = -1;

    /**
     * Constant to increment start index of contact name
     */
    public static final int CONST_CONTACT_NAME_NEXT_CHAR_START_INDEX = 1;

    /**
     * Constant to keep number of next available characters to fetch
     */
    public static final int CONST_NUMBER_OF_NEXT_AVAILABLE_CHARS_TO_FETCH = 1;

    /**
     * Integer constant for phone book maximum limit.
     */
    public static final int PHONE_BOOK_MAX_LIMIT = 5000;


    /**
     * Constant key for caller name
     */
    public static final String CONST_CALLER_NUMBER = "CallerNumber";

    /**
     * Constant key for missed calls count.
     */
    public static final String CONST_MISSED_CALLS_COUNT = "missedCallCount";

    /**
     * Constant key for missed calls clear intent action.
     */
    public static final String ACTION_MISSED_CALLS_CLEAR_ACTION = "MISSED CALL CLEAR ACTION";

    /**
     * Constant key for missed calls count equals one.
     */
    public static final int  CONST_MISSED_CALLS_COUNT_ONE = 1;

    /**
     * Constant key for missed calls count equals zero.
     */
    public static final int  CONST_MISSED_CALLS_COUNT_ZERO = 0;

    /**
     * Constant to keep the  value of TelecomManager.EXTRA_CLEAR_MISSED_CALLS_INTENT.
     */
    public static final String EXTRA_CLEAR_MISSED_CALLS_INTENT =
            "android.telecom.extra.CLEAR_MISSED_CALLS_INTENT";

    /**
     * Constant key for device id
     */
    public static final String CONST_DEVICE_ID = "DeviceId";

    /**
     * Constant key for proxy navigation present status
     */
    public static final boolean CONST_PROXY_NAVIGATION_PRESENT = true;

    /**
     * Constant key for empty string
     */
    public static final String EMPTY_STRING = "";

    /**
     * Constant key for Alpha numeric characters.
     */
    public static final String ALPHA_NUMERIC_CONSTANT = "[a-zA-Z0-9]+";

    /**
     * Key for storing HMI broadcast data.
     */
    public static final String KEY_SEND_INTENT_TO_HMI_DATA = "KEY_SEND_INTENT_TO_HMI_DATA";

    /**
     * Represents the percentage symbol.
     */
    public static final String PERCENTAGE_SYMBOL = "%";

    /**
     * Path of the database,
     */
    public static final String DATABASES_PATH
            = "/data/data/com.mitsubishielectric.ahu.appservice.phoneservice/databases/";

    /**
     * Path of the file which is created during encryption.
     */
    public static final String PATH_TO_IV_FILE
            = DATABASES_PATH + "iv_file";

    /**
     * File name of the phonebook_db database.
     */
    public static final String PHONE_DB_FILE_NAME = "phonebook_db";

    /**
     * Permission name used to access the PhoneService services.
     */
    public static final String ACCESS_MELCO_PHONE_SERVICE = "com.mitsubishielectric.ahu.appservice.phone"
            + ".permission.ACCESS_MELCO_PHONE_SERVICE";

    /**
     * File name of the phonebook_db database.
     */
    public static final String PHONE_DB_ENCRYPTED_FILE_NAME = "phonebook_encrypted";

    /**
     * File name of the temp phonebook_db database.
     */
    public static final String PHONE_DB_TEMP_FILE_NAME = "temp";

    /**
     * Variable to store name of device id
     */
    public static final String USER_DEVICE_ID = "Device id ";

    /**
     * Variable to store name of device status
     */
    public static final String USER_DEVICE_STATUS = "Status ";

    /**
     * Path of the phonebook_db database.
     */
    public static final String PATH_TO_PHONE_DB
            = DATABASES_PATH + PHONE_DB_FILE_NAME;

    /**
     * Constant to represent MediaPlayer error type.
     */
    public static final int MEDIA_ERROR_FILE_FORMAT_ERROR = -38;
    public static final int FILE_NOT_SUPPORT_ERROR = 1;
    public static final int UNKNOWN_ERROR = 2;

    /**
     * Path of the phonebook_db encrypted.
     */
    public static final String PATH_TO_ENC_PHONE_DB
            = DATABASES_PATH + PHONE_DB_ENCRYPTED_FILE_NAME;

    /**
     * Path of the temp database.
     */
    public static final String PATH_TO_TEMP_PHONE_DB
            = DATABASES_PATH + PHONE_DB_TEMP_FILE_NAME;

    /**
     * Constant to store saved contacts size.
     */
    public static final String BUNDLE_SAVED_CONTACTS_SIZE = "BUNDLE_SAVED_CONTACTS_SIZE";

    /**
     * @brief Int constants for storing the handler class of Popup broadcast data
     */
    @IntDef({PhoneHmiNotificationHandlerIndices.POPUP_SEND_INTENT_TO_HMI
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneHmiNotificationHandlerIndices {
        int POPUP_SEND_INTENT_TO_HMI = 0;
    }

    /**
     * Integer constants to indicates audio manager callback states.
     */
    @IntDef({AudioManagerHandlerCallback.START_INTERRUPT,
            AudioManagerHandlerCallback.STOP_INTERRUPT,
            AudioManagerHandlerCallback.SET_MUTE_STATUS,
            AudioManagerHandlerCallback.PLAY_BONK_TONE,
            AudioManagerHandlerCallback.PLAY_REJECTION_TONE,
            AudioManagerHandlerCallback.START_AUDIO_SIGNAL_PROCESSING,
            AudioManagerHandlerCallback.STOP_AUDIO_SIGNAL_PROCESSING
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioManagerHandlerCallback {
        int START_INTERRUPT = 1;
        int STOP_INTERRUPT = 2;
        int SET_MUTE_STATUS = 3;
        int PLAY_BONK_TONE = 4;
        int PLAY_REJECTION_TONE = 5;
        int START_AUDIO_SIGNAL_PROCESSING = 6;
        int STOP_AUDIO_SIGNAL_PROCESSING = 7;
    }

    /**
     * Integer constants to indicates call state manager callback.
     */
    @IntDef({CallStateManagerHandlerCallback.ON_CALL_DIAL,
            CallStateManagerHandlerCallback.ON_CALL_TERMINATE,
            CallStateManagerHandlerCallback.ON_ACCEPT_INCOMING_CALL,
            CallStateManagerHandlerCallback.ON_REJECT_INCOMING_CALL,
            CallStateManagerHandlerCallback.ON_HOLD_CALL,
            CallStateManagerHandlerCallback.ON_UNHOLD_CALL,
            CallStateManagerHandlerCallback.ON_CONFERENCE_CALL,
            CallStateManagerHandlerCallback.ON_CALL_ADDED,
            CallStateManagerHandlerCallback.ON_CALL_REMOVED,
            CallStateManagerHandlerCallback.ON_CALL_COUNTER_UPDATED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallStateManagerHandlerCallback {
        int ON_CALL_DIAL = 2;
        int ON_CALL_TERMINATE = 3;
        int ON_ACCEPT_INCOMING_CALL = 4;
        int ON_REJECT_INCOMING_CALL = 5;
        int ON_HOLD_CALL = 6;
        int ON_UNHOLD_CALL = 7;
        int ON_CONFERENCE_CALL = 8;
        int ON_CALL_ADDED = 9;
        int ON_CALL_REMOVED = 10;
        int ON_CALL_COUNTER_UPDATED = 11;
    }

    /**
     * String constants to indicates key data of broadcast callback states.
     */
    @StringDef({PhoneServiceHandlerKeyData.AUDIO_START_STOP_INTERRUPT_KEY_DATA,
            PhoneServiceHandlerKeyData.AUDIO_SET_MUTE_STATUS_KEY_DATA,
            PhoneServiceHandlerKeyData.CALL_STATE_DIAL,
            PhoneServiceHandlerKeyData.CALL_STATE_TERMINATED,
            PhoneServiceHandlerKeyData.CALL_STATE_ACCEPT_INCOMING,
            PhoneServiceHandlerKeyData.CALL_STATE_REJECT_INCOMING,
            PhoneServiceHandlerKeyData.CALL_STATE_HOLD_CALL,
            PhoneServiceHandlerKeyData.CALL_STATE_UNHOLD_CALL,
            PhoneServiceHandlerKeyData.CALL_STATE_CONFERENCE_CALL,
            PhoneServiceHandlerKeyData.CALL_STATE_ON_CALL_ADDED,
            PhoneServiceHandlerKeyData.CALL_STATE_ON_CALL_REMOVED,
            PhoneServiceHandlerKeyData.IPC_INCOMING_CALL,
            PhoneServiceHandlerKeyData.IPC_OUTGOING_CALL,
            PhoneServiceHandlerKeyData.IPC_ACTIVE_CALL,
            PhoneServiceHandlerKeyData.IPC_HOLD_CALL,
            PhoneServiceHandlerKeyData.IPC_END_CALL,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_CALLBACKS,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_VEHICLE_CALLBACKS,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_MEDIA_CALLBACKS,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_EMERGENCY_NUM,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_RESET_EMERGENCY_NUM,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_REQUEST_SEARCH,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_DELETE_CONTACT_DATA,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_DELETE_RECENT_DATA,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_PERFORM_USER_CONNECTION,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_SET_USER_CONNECTED_DEVICES,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_DISCONNECT_AUDIO,
            PhoneServiceHandlerKeyData.IPC_BROWSING_FULL_LIST_LAST_CALL,
            PhoneServiceHandlerKeyData.IPC_BROWSING_UPDATE_ROW_LAST_CALL,
            PhoneServiceHandlerKeyData.IPC_PHONE_STATUS_OR_CONNECTION_STATUS_CHANGE,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_CONNECT_AUDIO,
            PhoneServiceHandlerKeyData.IPC_BROWSING_INFORMATION_NOT_AVAILABLE,
            PhoneServiceHandlerKeyData.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER,
            PhoneServiceHandlerKeyData.PHONE_SERVICE_BROADCAST_CALL_STATUS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneServiceHandlerKeyData {
        String AUDIO_START_STOP_INTERRUPT_KEY_DATA = "AUDIO_START_STOP_INTERRUPT_KEY_DATA";
        String AUDIO_SET_MUTE_STATUS_KEY_DATA = "AUDIO_SET_MUTE_STATUS_KEY_DATA";
        String CALL_STATE_DIAL = "CALL_STATE_DIAL";
        String CALL_STATE_TERMINATED = "CALL_STATE_TERMINATED";
        String CALL_STATE_ACCEPT_INCOMING = "CALL_STATE_ACCEPT_INCOMING";
        String CALL_STATE_REJECT_INCOMING = "CALL_STATE_REJECT_INCOMING";
        String CALL_STATE_HOLD_CALL = "CALL_STATE_HOLD_CALL";
        String CALL_STATE_UNHOLD_CALL = "CALL_STATE_UNHOLD_CALL";
        String CALL_STATE_CONFERENCE_CALL = "CALL_STATE_CONFERENCE_CALL";
        String CALL_STATE_ON_CALL_ADDED = "CALL_STATE_ON_CALL_ADDED";
        String CALL_STATE_ON_CALL_REMOVED = "CALL_STATE_ON_CALL_REMOVED";
        String IPC_INCOMING_CALL = "IPC_INCOMING_CALL";
        String IPC_OUTGOING_CALL = "IPC_OUTGOING_CALL";
        String IPC_ACTIVE_CALL = "IPC_ACTIVE_CALL";
        String IPC_HOLD_CALL = "IPC_HOLD_CALL";
        String IPC_END_CALL = "IPC_END_CALL";
        String IPC_CLEAR_PHONE = "IPC_CLEAR_PHONE";
        String IPC_FIRST_ACTIVE_SECOND_INCOMING_CALL = "IPC_FIRST_ACTIVE_SECOND_INCOMING_CALL";
        String IPC_FIRST_OUTGOING_SECOND_HELD_CALL = "IPC_FIRST_OUTGOING_SECOND_HELD_CALL";
        String IPC_FIRST_ACTIVE_SECOND_HELD_CALL = "IPC_FIRST_ACTIVE_SECOND_HELD_CALL";
        String IPC_FIRST_INCOMING_SECOND_HELD_CALL = "IPC_FIRST_INCOMING_SECOND_HELD_CALL";
        String IPC_FIRST_ACTIVE_SECOND_ENDED_CALL = "IPC_FIRST_ACTIVE_SECOND_ENDED_CALL";
        String IPC_FIRST_INCOMING_SECOND_OUTGOING_CALL = "IPC_FIRST_INCOMING_SECOND_OUTGOING_CALL";
        String PHONE_SERVICE_BROADCAST_CALLBACKS = "PHONE_SERVICE_BROADCAST_CALLBACKS";
        String PHONE_SERVICE_BROADCAST_VEHICLE_CALLBACKS = "PHONE_SERVICE_BROADCAST_VEHICLE_CALLBACKS";
        String PHONE_SERVICE_BROADCAST_MEDIA_CALLBACKS = "PHONE_SERVICE_BROADCAST_MEDIA_CALLBACKS";
        String PHONE_SERVICE_SET_EMERGENCY_NUM = "PHONE_SERVICE_SET_EMERGENCY_NUM";
        String PHONE_SERVICE_RESET_EMERGENCY_NUM = "PHONE_SERVICE_RESET_EMERGENCY_NUM";
        String PHONE_SERVICE_REQUEST_SEARCH = "PHONE_SERVICE_REQUEST_SEARCH";
        String PHONE_SERVICE_DELETE_CONTACT_DATA = "PHONE_SERVICE_DELETE_CONTACT_DATA";
        String PHONE_SERVICE_DELETE_RECENT_DATA = "PHONE_SERVICE_DELETE_RECENT_DATA";
        String PHONE_SERVICE_PERFORM_USER_CONNECTION = "PHONE_SERVICE_PERFORM_USER_CONNECTION";
        String PHONE_SERVICE_SET_USER_CONNECTED_DEVICES = "PHONE_SERVICE_SET_USER_CONNECTED_DEVICES";
        String PHONE_SERVICE_DISCONNECT_AUDIO = "PHONE_SERVICE_DISCONNECT_AUDIO";
        String IPC_BROWSING_FULL_LIST_LAST_CALL = "IPC BROWSING FULL LIST LAST CALL";
        String IPC_BROWSING_LAST_MULTIFRAME_CALL = "IPC BROWSING LAST MULTIFRAME CALL";
        String IPC_BROWSING_UPDATE_ROW_LAST_CALL = "IPC BROWSING UPDATE ROW LAST CALL";
        String IPC_BROWSING_UPDATE_ROW_FAVORITE = "IPC BROWSING UPDATE ROW FAVORITE";
        String IPC_BROWSING_FULL_LIST_FAVORITE = "IPC BROWSING FULL LIST FAVORITE";
        String IPC_BROWSING_EMPTY_FAVORITE_LIST = "IPC BROWSING EMPTY FAVORITE LIST";
        String IPC_BROWSING_LAST_MULTIFRAME_FAVORITE = "IPC BROWSING LAST MULTIFRAME FAVORITE";
        String IPC_PHONE_STATUS_OR_CONNECTION_STATUS_CHANGE = "IPC PHONE STATUS OR CONNECTION STATUS CHANGE";
        String PHONE_SERVICE_CONNECT_AUDIO = "PHONE_SERVICE_CONNECT_AUDIO";
        String IPC_BROWSING_INFORMATION_NOT_AVAILABLE = "IPC_BROWSING_INFORMATION_NOT_AVAILABLE";
        String IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER = "IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER";
        String PHONE_SERVICE_BROADCAST_CALL_STATUS = "PHONE_SERVICE_BROADCAST_CALL_STATUS";
    }

    /**
     * Integer constants to indicates IPC manager callback.
     */
    @IntDef({IpcManagerHandlerCallback.IPC_ON_INCOMING_CALL,
            IpcManagerHandlerCallback.IPC_ON_OUTGOING_CALL,
            IpcManagerHandlerCallback.IPC_ON_ACTIVE_CALL,
            IpcManagerHandlerCallback.IPC_ON_HOLD_CALL,
            IpcManagerHandlerCallback.IPC_ON_END_CALL,
            IpcManagerHandlerCallback.IPC_ON_PHONE_CONNECTED,
            IpcManagerHandlerCallback.IPC_ON_PHONE_DISCONNECTED,
            IpcManagerHandlerCallback.IPC_ON_CALL_STS_CLEAR_NOTIFICATION,
            IpcManagerHandlerCallback.IPC_CLEAR_BROWSING,
            IpcManagerHandlerCallback.IPC_BROWSING_EMPTY_CALL_LIST,
            IpcManagerHandlerCallback.IPC_BROWSING_FULL_LIST_LAST_CALL,
            IpcManagerHandlerCallback.IPC_BROWSING_UPDATE_ROW_LAST_CALL,
            IpcManagerHandlerCallback.IPC_BROWSING_UPDATE_ROW_FAVORITE,
            IpcManagerHandlerCallback.IPC_BROWSING_FULL_LIST_FAVORITE,
            IpcManagerHandlerCallback.IPC_BROWSING_EMPTY_FAVORITE_LIST,
            IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_INCOMING_CALL,
            IpcManagerHandlerCallback.IPC_FIRST_OUTGOING_SECOND_HELD_CALL,
            IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_HELD_CALL,
            IpcManagerHandlerCallback.IPC_FIRST_INCOMING_SECOND_HELD_CALL,
            IpcManagerHandlerCallback.IPC_FIRST_ACTIVE_SECOND_ENDED_CALL,
            IpcManagerHandlerCallback.IPC_FIRST_INCOMING_SECOND_OUTGOING_CALL,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_PHONE_NAME,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_CONTACT_NAME_OR_PHONE_NUMBER,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING,
            IpcManagerHandlerCallback.IPC_SHOW_BROWSING,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_IGNORE,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE,
            IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING,
            IpcManagerHandlerCallback.IPC_BROWSING_INFORMATION_NOT_AVAILABLE,
            IpcManagerHandlerCallback.IPC_EXIT_BROWSING,
            IpcManagerHandlerCallback.IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcManagerHandlerCallback {
        int IPC_ON_CLEAR_PHONE = 0;
        int IPC_ON_INCOMING_CALL = 1;
        int IPC_ON_OUTGOING_CALL = 2;
        int IPC_ON_ACTIVE_CALL = 3;
        int IPC_ON_HOLD_CALL = 4;
        int IPC_ON_END_CALL = 5;
        int IPC_ON_PHONE_CONNECTED = 6;
        int IPC_ON_PHONE_DISCONNECTED = 7;
        int IPC_ON_CALL_STS_CLEAR_NOTIFICATION = 8;
        int IPC_ON_CONN_STS_CLEAR_NOTIFICATION = 9;
        int IPC_CLEAR_BROWSING = 10;
        int IPC_BROWSING_EMPTY_CALL_LIST = 11;
        int IPC_BROWSING_FULL_LIST_LAST_CALL = 12;
        int IPC_BROWSING_UPDATE_ROW_LAST_CALL = 13;
        int IPC_BROWSING_UPDATE_ROW_FAVORITE = 14;
        int IPC_BROWSING_FULL_LIST_FAVORITE = 15;
        int IPC_BROWSING_EMPTY_FAVORITE_LIST = 16;
        int IPC_BROWSING_LAST_MULTIFRAME_FAVORITE = 17;
        int IPC_BROWSING_LAST_MULTIFRAME_CALL = 18;
        int IPC_FIRST_ACTIVE_SECOND_INCOMING_CALL = 19;
        int IPC_FIRST_OUTGOING_SECOND_HELD_CALL = 20;
        int IPC_FIRST_ACTIVE_SECOND_HELD_CALL = 21;
        int IPC_FIRST_INCOMING_SECOND_HELD_CALL = 22;
        int IPC_FIRST_ACTIVE_SECOND_ENDED_CALL = 23;
        int IPC_FIRST_INCOMING_SECOND_OUTGOING_CALL = 24;
        int IPC_ON_DEVICE_DETAILS_CHANGED = 25;
        int IPC_WL_OR_MX_NO_TEXT = 26;
        int IPC_WL_OR_MX_INCOMING_CALL = 27;
        int IPC_WL_OR_MX_CALL_ACTIVE = 28;
        int IPC_WL_OR_MX_PHONE_NAME = 29;
        int IPC_WL_OR_MX_CONTACT_NAME_OR_PHONE_NUMBER = 30;
        int IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL = 31;
        int IPC_WL_OR_MX_CALL_OUTGOING = 32;
        int IPC_SHOW_BROWSING = 33;
        int IPC_WL_OR_MX_MULTICALL_IGNORE = 34;
        int IPC_WL_OR_MX_MULTIPHONE_IGNORE = 35;
        int IPC_WL_OR_MX_MULTICALL_OUTGOING = 36;
        int IPC_BROWSING_INFORMATION_NOT_AVAILABLE = 37;
        int IPC_EXIT_BROWSING = 38;
        int IPC_DISPLAY_PHONE_POPUP_IN_CLUSTER = 39;
    }

    /**
     * @brief Info code for Phone for vehicle line G.Cherokee.
     */
    @IntDef({
            PhoneInfoCodeForCherokee.NO_TEXT,
            PhoneInfoCodeForCherokee.INCOMING_CALL,
            PhoneInfoCodeForCherokee.CALL_ACTIVE_OR_CALLING,
            PhoneInfoCodeForCherokee.PHONE_NAME,
            PhoneInfoCodeForCherokee.CONTACT_NAME_OR_PHONE_NUMBER,
            PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneInfoCodeForCherokee {
        int NO_TEXT = 15;
        int INCOMING_CALL = 3;
        int CALL_ACTIVE_OR_CALLING = 16;
        int PHONE_NAME = 17;
        int CONTACT_NAME_OR_PHONE_NUMBER = 18;
        int SECOND_PHONE_INCOMING_CALL = 19;
    }

    /**
     * Integer constants to indicates power manager callback.
     */
    @IntDef({PhonePowerManagerHandlerCallback.POWER_ON_START_COMPLETE,
            PhonePowerManagerHandlerCallback.POWER_ON_STOP_COMPLETE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhonePowerManagerHandlerCallback {
        int POWER_ON_START_COMPLETE = 1;
        int POWER_ON_STOP_COMPLETE = 2;
    }

    /**
     * Integer constants to indicates phone service manager callback.
     */
    @IntDef({PhoneServiceManagerHandlerCallback.BROADCAST_SET_EMERGENCY_NUMS,
            PhoneServiceManagerHandlerCallback.BROADCAST_RESET_EMERGENCY_NUMS,
            PhoneServiceManagerHandlerCallback.BROADCAST_REQUEST_SEARCH,
            PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_CONTACT_DATA,
            PhoneServiceManagerHandlerCallback.BROADCAST_DELETE_RECENT_DATA,
            PhoneServiceManagerHandlerCallback.BROADCAST_PERFORM_USER_CONNECTION,
            PhoneServiceManagerHandlerCallback.BROADCAST_SET_USER_CONNECTED_DEVICES,
            PhoneServiceManagerHandlerCallback.BROADCAST_DISCONNECT_AUDIO,
            PhoneServiceManagerHandlerCallback.BROADCAST_CALLBACKS,
            PhoneServiceManagerHandlerCallback.BROADCAST_MEDIA_CALLBACKS,
            PhoneServiceManagerHandlerCallback.BROADCAST_VEHICLE_CALLBACKS,
            PhoneServiceManagerHandlerCallback.BROADCAST_CONNECT_AUDIO,
            PhoneServiceManagerHandlerCallback.BROADCAST_CALL_STATUS
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneServiceManagerHandlerCallback {
        int BROADCAST_SET_EMERGENCY_NUMS = 1;
        int BROADCAST_RESET_EMERGENCY_NUMS = 2;
        int BROADCAST_REQUEST_SEARCH = 3;
        int BROADCAST_DELETE_CONTACT_DATA = 4;
        int BROADCAST_DELETE_RECENT_DATA = 5;
        int BROADCAST_PERFORM_USER_CONNECTION = 6;
        int BROADCAST_SET_USER_CONNECTED_DEVICES = 7;
        int BROADCAST_DISCONNECT_AUDIO = 8;
        int BROADCAST_CALLBACKS = 9;
        int BROADCAST_MEDIA_CALLBACKS = 10;
        int BROADCAST_VEHICLE_CALLBACKS = 11;
        int BROADCAST_CONNECT_AUDIO = 12;
        int BROADCAST_CALL_STATUS = 13;
    }

    /**
     * Constants indicate the indexes of data table.
     */
    @IntDef({DataTableIndices.COLUMN_DATA1, DataTableIndices.COLUMN_DATA2, DataTableIndices.COLUMN_DATA3,
            DataTableIndices.COLUMN_DATA5})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DataTableIndices {
        int COLUMN_DATA1 = 3;
        int COLUMN_DATA2 = 4;
        int COLUMN_DATA3 = 5;
        int COLUMN_DATA5 = 6;
    }

    /**
     * Constants for vehicle configuration
     */
    @IntDef({
            VehicleLineConfiguration.TORO,
            VehicleLineConfiguration.STRADA,
            VehicleLineConfiguration.WL,
            VehicleLineConfiguration.BEV,
            VehicleLineConfiguration.TORO_MCA,
            VehicleLineConfiguration.COMPASS,
            VehicleLineConfiguration.RENEGADE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO  = 53;
        int STRADA = 102;
        int WL = 101;
        int BEV = 110;
        int TORO_MCA = 112;
        int COMPASS = 113;
        int RENEGADE = 114;
    }

    /**
     * Constants for type of IPC data
     */
    @IntDef({
            IpcDataType.MULTICALL,
            IpcDataType.BROWSING_LIST,
            IpcDataType.MAKE_CALL,
            IpcDataType.DEVICE_DATA,
            IpcDataType.BT_VR,
            IpcDataType.PRIVATE_CALL,
            IpcDataType.PHONE_REPETITION_MANDATORY,
            IpcDataType.PHONE_CONNECTED_DISCONNECTED,
            IpcDataType.SINGLE_CALL_WL_OR_MX,
            IpcDataType.DOUBLE_CALL_WL_OR_MX,
            IpcDataType.MULTI_PHONE_WL_OR_MX,
            IpcDataType.MULTI_PHONE_BEV,
            IpcDataType.CALL_LIST,
            IpcDataType.FAV_LIST,
            IpcDataType.NO_CLEAR_PHONE_SUPPORT,
            IpcDataType.IPC_ACK_PHONE_AND_PHONE_STATUS_SUPPORT,
            IpcDataType.IPC_ACK_PHONE_BROWSING_SUPPORT,
            IpcDataType.IGNITION_ON_ACTIVE_CALL_INFO,
            IpcDataType.IPC_INFORMATION_NOT_AVAILABLE,
            IpcDataType.IPC_EXIT_BROWSING,
            IpcDataType.IPC_PHONE_INFORMATION_PROXY,
            IpcDataType.IPC_PHONE_POPUP_CLUSTER_SETTING,
            IpcDataType.IPC_NOTIFY_TELEMATIC_SETTING_CHANGE_WITH_RESULT,
            IpcDataType.IPC_MULTI_PHONE_ENABLE_SPECIFIC,
            IpcDataType.IPC_MAKE_CALL_TIPO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcDataType {
        int MULTICALL  = 100;
        int BROWSING_LIST = 101;
        int MAKE_CALL = 102;
        int DEVICE_DATA = 103;
        int BT_VR = 104;
        int PRIVATE_CALL = 105;
        int PHONE_REPETITION_MANDATORY = 106;
        int PHONE_CONNECTED_DISCONNECTED = 107;
        int SINGLE_CALL_WL_OR_MX = 108;
        int DOUBLE_CALL_WL_OR_MX = 109;
        int MULTI_PHONE_WL_OR_MX = 110;
        int MULTI_PHONE_BEV = 111;
        int CALL_LIST = 112;
        int FAV_LIST = 113;
        int PHONE_CONNECTED_DISCONNECTED_WL_OR_MX = 114;
        int DEVICE_DATA_TIPO = 115;
        int NO_CLEAR_PHONE_SUPPORT = 116;
        int IPC_ACK_PHONE_AND_PHONE_STATUS_SUPPORT = 117;
        int IPC_ACK_PHONE_BROWSING_SUPPORT = 118;
        int IGNITION_ON_ACTIVE_CALL_INFO = 119;
        int IPC_INFORMATION_NOT_AVAILABLE = 120;
        int IPC_EXIT_BROWSING = 121;
        int IPC_PHONE_INFORMATION_PROXY = 122;
        int IPC_PHONE_POPUP_CLUSTER_SETTING = 123;
        int IPC_NOTIFY_TELEMATIC_SETTING_CHANGE_WITH_RESULT = 124;
        int IPC_MULTI_PHONE_ENABLE_SPECIFIC = 125;
        int IPC_MAKE_CALL_TIPO = 126;
    }

    /**
     * Constants for type of IPC data
     */
    @IntDef({
            Kind.DISPLAY_PHONE_REPETITION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Kind {
        int DISPLAY_PHONE_REPETITION = 171;
    }

    /**
     * @brief Info code for PhoneStatus information device details change.
     */
    @IntDef({
            PhoneStatusInfocode.DEVICE_DETAILS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneStatusInfocode {
        int DEVICE_DETAILS = 20;
    }

    /**

     *  Integer Constants for Can Architecture.
     */
    @IntDef({

            CanArchitecture.ATL_LO,
            CanArchitecture.ATL_MID,
            CanArchitecture.ATL_HI,
            CanArchitecture.P_NET,
            CanArchitecture.NA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CanArchitecture {

        int ATL_LO = 0;
        int ATL_MID = 1;
        int ATL_HI = 2;
        int P_NET = 3;
        int NA = 5;
    }

    /**
     * Integer constant to set count down timer interval in milliseconds.
     */
    public static final int RETRY_DELAY = 100;

    /**
     * Integer value to compare inavlid key id for long press
     */
    public static final int INVALID_LONGPRESS_KEY = -1;

    /**
     * Integer value of subscribe success
     */
    public static final int SUBSCRIBE_SUCCESS = 0;

    /**
     * Integer to identify subscribe task
     */
    public static final int TASK_SUBSCRIBE = 1;

    /**
     * Inetger to identify un subscribe task
     */
    public static final int TASK_UNSUBSCRIBE = 0;

    /**
     * Variable to keep Handler Thread name
     */
    public static final String HANDLER_TAG = "RetryHandlerThread";

    /*Integer variables to handle actions when pick-up key is pressed*/
    public static final int NO_ACTION_DEFAULT = 200;
    public static final int ACTION_ACCEPT_INCOMING_CALL = 201;
    public static final int ACTION_MOVE_TO_DEFUALT_PHN_SCREEN = 202;
    public static final int ACTION_SEND_BROADCAST_TO_ACCEPT_INCOMING_CALL = 203;
    public static final int ACTION_ON_VOICE_RECOGNITION_STATUS_CHANGED = 204;
    public static final int ACTION_MOVE_TO_DEFUALT_PHN_SCREEN_AND_TRANSFER_CALL = 205;
    public static final int ACTION_ACCEPT_INCOMING_CALL_AND_MOVE_TO_PHONE_SCREEN = 206;
    public static final int ACTION_SHOW_NO_PHONE_CONNECTED_POPUP = 207;

    /**
     * Integer to identify invalid key action
     */
    public static final int INVALID_KEY_ACTION = -100;

    /**
     * Constant String value to store system property
     */
    public static final String CLASS_SYSTEM_PROPERTY = "android.os.SystemProperties";
    /**
     * Constant String value to store name of the get method
     */
    public static final String GET = "get";

    /**
     * @brief Constructor
     */
    private PhoneServiceConstants() {
        //Do Nothing.
    }



}
