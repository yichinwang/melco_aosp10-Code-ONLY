/**
 * @file        DeviceServiceConstants.java
 * @brief       This file contains all constants specific to device service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsUsbDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief This class contains the constants specific to device service.
 */
public final class DeviceServiceConstants {

    public static final String TAG = "DeviceManagerService";
    public static final String REMOTE_EXCEPT = "Remote exception";
    public static final int RESET = -1;
    public static final int DEFAULT_VALUE = 0;
    public static final int DEFAULT_VALUE_ONE = 1;
    public static final int DEFAULT_VALUE_TWO = 2;
    public static final int DEFAULT_VALUE_SIX = 6;

    public static final int CONST_INSERT_ERROR = -1;
    public static final int CONST_NOT_AVAILABLE_ERROR = -1;
    public static final int CONST_ENABLED = 1;
    public static final int CONST_DISABLED = 0;

    public static final int CONST_LARGEST_ACTIVE_TIME_INVALID = -1;

    public static final int CONST_LARGEST_ACTIVE_TIME_ERROR = 0;

    /**
     * String constant to indicate hyphen symbol
     */
    public static final String HYPHEN_SYMBOL = "-";

    /**
     * Integer value for minimum number of active projections
     */
    public static final int CONST_MIN_ACTIVE_PROJECTION_COUNT = 1;

    /**
     * Constant to store devices tab id.
     */
    public static final int DEVICES_TAB = 3;

    /*
     * Queue Recovery timeout  - If a profile connection status
     * is not received after this timeout while processing an item from the queue
     * the item will be removed from the queue
     */
    public static final int CONST_QUEUE_TIMEOUT = 10 * 1000;
    public static final int CONST_QUEUE_TIMEOUT_PROJECTION = 90 * 1000;
    public static final int CONST_TIMEOUT_A2DP_CONNECTION = 5 * 1000;

    /**
     * Timeout for create bond request
     */
    public static final int CREATE_BOND_TIMEOUT = 30000;

    /**
     * Timeout for fetch action UUID after Bonded
     */
    public static final int BONDED_FETCH_UUID_TIMEOUT = 6000;

    /*
     * Auto connection timeout  - The timeout between each auto connection attempt
     */
    public static final int CONST_AUTO_CONNECTION_TIMEOUT = 7000;

    /**
     * Timeout for notifying pairing success to HMI
     */
    public static final int PAIRING_SUCCESS_TIMEOUT = 20000;

    /*
     * Time delay to retrieve the HU name for BT adapter
     */
    public static final int CONST_BT_HU_NAME_TIMEOUT = 100;

    /*
     * default bluetooth state value
     */
    public static final int CONST_BLUETOOTH_STATUS_DEFAULT = -1;

    /**
     * Default final status
     */
    public static final int DEFAULT_FINAL_STATUS = -1;

    /**
     * Default final status
     */
    public static final int DEVICE_PRESENT_STATUS_NONE = -1;

    /**
     * Default audio state
     */
    public static final int DEFAULT_AUDIO_STATE = -1;
    /**
     * Intent sent whenever audio state changes.
     */
    public static final String ACTION_AUDIO_STATE_CHANGED =
            "android.bluetooth.headsetclient.profile.action.AUDIO_STATE_CHANGED";
    /**
     * Projection Request Failed
     */
    public static final int FAILURE_STATUS_IS_11 = 11;
    /**
     * Contains DB version.
     */
    public static final int DB_VERSION = 1;
    /**
     * String constants to indicate data base values
     */
    public static final String DB_NAME = "USER_DB";
    public static final String PRIMARY_KEY = "id";
    public static final String CREATE_TABLE = "create table ";
    public static final String PRIMARY_KEY_AUTO_INCREMENT = " integer primary key autoincrement, ";
    public static final String TEXT_NOT_NULL = " text not null);";
    public static final String OPEN_BRACES = "(";
    public static final String QUERY_AND = " AND ";
    public static final String CONST_EMPTY = "";

    /**
     * Package name used to start device service on BootComplete
     */
    public static final String PACKAGE_NAME_DEVICE = "com.mitsubishielectric.ahu."
            + "devicemanagerservice";

    public static final String SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice.";

    /**
     * Permission name used to access the device manager services
     */
    public static final String ACCESS_MELCO_DEVICEMANAGER_SERVICE = "com.mitsubishielectric.ahu.appservice.phone"
            + ".permission.ACCESS_MELCO_DEVICEMANAGER_SERVICE";

    /**
     * Service package name used for binding with PHONE service
     */
    public static final String PHONE_SERVICE_PACKAGE = SERVICE_PACKAGE
            + "phoneservice";

    /**
     * Service class name used for binding with PHONE
     * service
     */
    public static final String PHONE_SERVICE_CLASS = SERVICE_PACKAGE
            + "phoneservice.PhoneService";

    /**
     * Service class name used for binding with DEVICE
     * service
     */
    public static final String DEVICE_MANAGER_SERVICE_CLASS = SERVICE_PACKAGE
            + "devicemanagerservice.DeviceManagerService";


    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME = SERVICE_PACKAGE + "infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME = SERVICE_PACKAGE + "infotainmentstatemanager.InfotainmentStateService";

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String TBM_SERVICE_PACKAGE_NAME
            = SERVICE_PACKAGE + "tbm";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String TBM_SERVICE_NAME
            = SERVICE_PACKAGE + "tbm.TbmService";

    /**
     * Connection change events of HFP and PBAP
     */
    public static final String PBAP_CONNECTION_STATE =
            "android.bluetooth.pbapclient.profile.action.CONNECTION_STATE_CHANGED";
    public static final String PBAP_DOWNLOAD_STATE =
            "com.mitsubishielectric.ahu.efw.pbapclient.action.PBAPDOWNLOAD_STATE_CHANGED";
    public static final String PBAP_PB_SIZE_NOTIFICATION =
            "android.bluetooth.pbapclient.profile.action.PHONEBOOK_SIZE_NOTIFICATION";
    public static final String HFP_CONNECTION_STATE_CHANGED =
            "android.bluetooth.headsetclient.profile.action.CONNECTION_STATE_CHANGED";
    public static final String PBAP_CONNECTION_STATE_CHANGED =
            "android.bluetooth.pbap.profile.action.CONNECTION_STATE_CHANGED";
    public static final String MAP_CONNECTION_STATE_CHANGED =
            "android.bluetooth.mapmce.profile.action.CONNECTION_STATE_CHANGED";
    public static final String A2DP_CONNECTION_STATE_CHANGED
            = "android.bluetooth.a2dp-sink.profile.action.CONNECTION_STATE_CHANGED";
    public static final String AVRCP_CONNECTION_STATE_CHANGED
            = "android.bluetooth.avrcp-controller.profile.action.CONNECTION_STATE_CHANGED";
    public static final String PBAP_DOWNLOAD_STATE_CHANGED
            = "android.bluetooth.pbapclient.action.PBAPDOWNLOAD_STATE_CHANGED";

    public static final String ACTION_SDP
            = "android.bluetooth.device.action.SDP_RECORD";
    public static final String ACTION_VENDOR_SPECIFIC_HEADSETCLIENT_EVENT
            = "android.bluetooth.headsetclient.profile.action.VENDOR_SPECIFIC_EVENT";
    public static final String EXTRA_SDP_RECORD
            = "android.bluetooth.device.extra.SDP_RECORD";

    public static final String EXTRA_VENDOR_EVENT_CODE =
            "android.bluetooth.headsetclient.extra.VENDOR_EVENT_CODE";

    public static final String EXTRA_VENDOR_EVENT_FULL_ARGS =
            "android.bluetooth.headsetclient.extra.VENDOR_EVENT_FULL_ARGS";
    /**
     * Key for storing call status information
     */
    public static final String KEY_CALL_STATUS_DATA = "KEY_CALL_STATUS_DATA";

    /**
     * IDs used for service side trigger identification
     */
    public static final int TYPE_CALL_STATUS = 4;

    /**
     * IDs used for observers
     */
    public static final int TYPE_CALL_STATUS_OBSERVER = 501;

    /**
     * Integer constants to identify profile connection changes
     */
    public static final int HFP_CONNECTION_CHANGED = 0;
    public static final int PBAP_CONNECTION_CHANGED = 1;
    public static final int MAP_CONNECTION_CHANGED = 2;
    public static final int SEND_AUTO_REPLY_MESSAGE = 3;
    public static final int A2DP_CONNECTION_CHANGED = 4;
    public static final int AVRCP_CONNECTION_CHANGED = 5;
    public static final int PBAP_DOWNLOAD_CHANGED = 6;
    public static final int PBAP_PHONEBOOK_SIZE_NOTIFICATION = 7;
    /**
     * String constant to store ";"
     */
    public static final String SEMI_COLON = "; ";

    /**
     * Action events for send message
     */
    public static final String ACTION_AUTO_REPLY_SEND_MESSAGE =
            "com.mitsubishielectric.ahu.appservice.devicemanagerservice.SEND_MESSAGE";
    public static final String EXTRA_TEL_NUMBER = "number";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_DEVICE_ADDRESS = "deviceAddress";
    public static final String MESSAGE_SCHEME = "tel";
    public static final String METHOD_SEND_MESSAGE = "sendMessage";
    public static final String METHOD_REMOVE_BOND = "removeBond";
    public static final String METHOD_CREATE_BOND = "createBond";
    public static final String METHOD_SET_SCAN_MODE = "setScanMode";
    public static final String METHOD_SET_CANCEL_BOND_PROCESS = "cancelBondProcess";
    /**
     * Integer constant to identify default device list index
     */
    public static final int DEFAULT_ARRAY_INDEX = 0;
    /**
     * Integer constants to identify array index
     */
    public static final int ARRAY_INDEX_ZERO = 0;
    public static final int ARRAY_INDEX_ONE = 1;
    public static final int ARRAY_INDEX_TWO = 2;
    /**
     * Integer constants to identify device list size.
     */
    public static final int DEVICE_LIST_SIZE_ONE = 1;
    public static final int DEVICE_LIST_SIZE_ZERO = 0;
    /**
     * Empty string constant
     */
    public static final String STRING_EMPTY = "";
    /**
     * Integer constant to identify array index one
     */
    public static final int DEVICE_COUNT_ONE = 1;
    /**
     * Integer constant to identify maximum value of disconnection count
     */
    public static final int DEVICE_MAX_DISCONNECT_COUNT = 255;

    /**
     * Constant to denote maximum number of inquiry devices needs to be listed.
     */
    public static final int DEVICE_INQUIRY_MAXIMUM_DEVICE_SIZE = 15;

    /**
     * Constant to denote low energy device.
     */
    public static final int LOW_ENERGY_DEVICE = 2;

    /**
     * Timeout for SSP pairing screen
     */
    public static final int AUTHENTICATION_WAIT_TIMEOUT = 60 * 1000;

    /**
     * Timeout for Re-authentication
     */
    public static final int REAUTHENTICATION_WAIT_TIMEOUT = 10000;

    /**
     * Variable for holding discovery mode timeout value in millisecond.
     */
    public static final int DISCOVERY_MODE_TIMEOUT = 12000;

    /**
     * Integer constant which is used to allow phonebook access to the device
     */
    public static final int ACCESS_ALLOWED = 1;
    /**
     * String constants to indicate the method names in reflection
     */
    public static final String METHOD_CONNECT = "connect";
    public static final String METHOD_DISCONNECT = "disconnect";
    public static final String METHOD_SET_PHONEBOOK_ACCESS_PERMISSION =
            "setPhonebookAccessPermission";
    public static final String METHOD_GET_CONNECTION_STATE = "getConnectionState";
    public static final String METHOD_GET_CONNECTED_DEVICES = "getConnectedDevices";
    public static final String METHOD_CONNECT_AUDIO = "connectAudio";
    public static final String METHOD_SEND_VENDOR_ATCOMMAND = "sendVendorAtCommand";
    public static final String METHOD_DISCONNECT_AUDIO = "disconnectAudio";
    public static final String METHOD_GET_AUDIO_STATE = "getAudioState";
    public static final String METHOD_GET_CURRENT_AG_EVENTS = "getCurrentAgEvents";
    /**
     * String constants to indicate field names in reflection
     */
    public static final String FIELD_HEADSET_CLIENT = "HEADSET_CLIENT";
    public static final String FIELD_PBAP_CLIENT = "PBAP_CLIENT";
    public static final String FIELD_MAP_CLIENT = "MAP_CLIENT";
    public static final String FILED_A2DP_CLIENT = "A2DP_SINK";
    public static final String FILED_AVRCP_CLIENT = "AVRCP_CONTROLLER";

    /**
     * Integer constants to indicate bluetooth profiles from platform
     */
    public static final int PROFILE_A2DP_CLIENT = 11;
    public static final int PROFILE_HFP_CLIENT = 16;
    public static final int PROFILE_MAP_CLIENT = 18;
    public static final int PROFILE_AVRCP_CLIENT = 12;
    public static final int PROFILE_PBAP_CLIENT = 17;

    /**
     * default bluetooth device name
     */
    public static final String DEFAULT_BLUETOOTH_DEVICE_NAME = "Bluetooth";

    /**
     * DeviceConstants to indicate events for connected device status
     */
    public static final int DEFAULT_AG_EVENT_STATUS = -1;
    public static final String ACTION_AG_EVENT =
            "android.bluetooth.headsetclient.profile.action.AG_EVENT";
    public static final String EXTRA_NETWORK_STATUS =
            "android.bluetooth.headsetclient.extra.NETWORK_STATUS";
    public static final String EXTRA_NETWORK_SIGNAL_STRENGTH =
            "android.bluetooth.headsetclient.extra.NETWORK_SIGNAL_STRENGTH";
    public static final String EXTRA_NETWORK_ROAMING =
            "android.bluetooth.headsetclient.extra.NETWORK_ROAMING";
    public static final String EXTRA_BATTERY_LEVEL =
            "android.bluetooth.headsetclient.extra.BATTERY_LEVEL";
    public static final String EXTRA_OPERATOR_NAME =
            "android.bluetooth.headsetclient.extra.OPERATOR_NAME";
    public static final String PBAP_EXTRA_STATE =
            "android.bluetooth.pbapclient.extra.STATE";
    public static final String EXTRA_SUBSCRIBER_INFO =
            "android.bluetooth.headsetclient.extra.SUBSCRIBER_INFO";

    /**
     * String constants to indicate profile types
     */
    public static final String PROFILE_TYPE_HFP = "HFP";
    public static final String PROFILE_TYPE_PBAP = "PBAP";
    public static final String PROFILE_TYPE_MAP = "MAP";
    public static final String PROFILE_TYPE_ANDROID_AUTO = "ANDROID_AUTO";
    public static final String PROFILE_TYPE_CAR_PLAY = "CAR_PLAY";
    public static final String PROFILE_TYPE_CAR_LIFE = "CAR_LIFE";
    public static final String PROFILE_TYPE_A2DP = "A2DP";
    public static final String PROFILE_TYPE_AVRCP = "AVRCP";
    public static final String PROFILE_TYPE_IPOD = "IPOD";
    public static final String PROFILE_TYPE_MTP = "MTP";

    /**
     * String constant to indicate concat symbol
     */
    public static final String CONCAT_DEVICE_ID_PROFILE_NAME = "-";


    /**
     * Constant to identify projection auto connection and normal auto connection
     */
    public static final String CONST_PROJECTION_AUTO = "projection_auto";
    public static final String CONST_NORMAL = "normal";

    /**
     * Constant to identify is user requested connection or auto connection
     */
    public static final String CONST_USER_REQUESTED = "user_requested";
    public static final String CONST_AUTO = "auto_requested";

    /**
     * Constant to identify is last mode request or not
     */
    public static final String CONST_LAST_MODE_REQUEST = "last_mode_request";
    public static final String CONST_NOT_LAST_MODE_REQUEST = "not_last_mode_request";

    /**
     * Integer constant to identify array index of deice id and profile name
     */
    public static final int CONCAT_DEVICE_ID_POSITION = 0;
    public static final int CONCAT_PROFILE_NAME_POSITION = 1;
    public static final int CONCAT_PROJECTION_AUTO_CONNECTION_POSITION = 2;
    public static final int CONCAT_CONNECTION_REQUEST_TYPE_POSITION = 3;
    public static final int CONCAT_USER_REQUEST_POSITION = 4;
    public static final int CONCAT_LAST_MODE_REQUEST_POSITION = 5;
    public static final int CONCAT_LAST_ACTIVE_CAPABILITY_POSITION = 6;

    /**
     * Integer constant to identify array first index and default array size
     */
    public static final int ARRAY_FIRST_INDEX = 0;
    public static final int ARRAY_DEFAULT_SIZE = 0;

    /**
     * Regular expression constant to remove characters other than number in a string
     */
    public static final String FILTER_NUMBER = "\\D";

    /**
     * String constant to indicate Handler Thread param
     */
    public static final String REQUEST_PROJECTION_HANDLER_THREAD = "RequestProjectionHandlerThread";

    /**
     * Notification type to HMI
     */
    public static final int NOTIFY_DEVICE_DETAILS_CHANGE = 1;
    public static final int NOTIFY_PAIRING_STATUS_CHANGE = 2;
    public static final int NOTIFY_PAIRED_DEVICE_LIST_CHANGED = 3;
    public static final int NOTIFY_DEVICE_DATA_STATUS_CHANGE = 4;
    public static final int NOTIFY_PAIR_REQUEST = 5;
    public static final int NOTIFY_GLOBAL_DND_STATUS_CHANGED = 6;
    public static final int NOTIFY_HFP_CONNECTION_STATE_CHANGED = 7;
    public static final int NOTIFY_AUDIO_STATE_CHANGED = 8;
    public static final int NOTIFY_ACTIVE_PHONE_CHANGED = 9;
    public static final int NOTIFY_SORTED_DEVICE_LIST_CHANGED = 10;
    public static final int NOTIFY_MULTI_PHONE_SUPPORT_CHANGED = 11;
    public static final int NOTIFY_DEVICE_FAVORITE_DETAILS_CHANGE = 12;
    public static final int NOTIFY_PBAP_CONNECTION_STATE_CHANGED = 13;
    public static final int NOTIFY_A2DP_CONNECTION_STATE_CHANGED = 14;
    public static final int NOTIFY_AVRCP_CONNECTION_STATE_CHANGED = 15;
    public static final int NOTIFY_SUPPORTED_PROFILES_DATA_CHANGE = 16;
    public static final int NOTIFY_DEVICE_DELETION = 17;
    public static final int NOTIFY_USB_ATTACHED = 18;
    public static final int NOTIFY_USB_DETACHED = 19;
    public static final int NOTIFY_PROFILE_STATUS_CHANGED = 20;
    public static final int NOTIFY_BLUETOOTH_DEVICE_FOUND = 21;
    public static final int NOTIFY_BLUETOOTH_DEVICE_DISCOVERY_FINISHED = 22;
    public static final int NOTIFY_DOWNLOAD_STATUS_CHANGED = 23;
    public static final int NOTIFY_PROJECTION_STATUS_CHANGE = 24;
    public static final int NOTIFY_BLUETOOTH_DEVICE_CAPABILITY_CHANGED = 25;
    public static final int NOTIFY_ADD_DEVICE_BUTTON_STATE_CHANGED = 26;
    public static final int NOTIFY_PROJECTION_DEVICE_CHANGE = 27;
    public static final int NOTIFY_ON_APP_STOP = 28;
    public static final int NOTIFY_DEVICE_PHONE_NUMBER = 29;
    public static final int NOTIFY_PROJECTION_SCREEN_SHOWING = 30;
    public static final int NOTIFY_TBM_DEVICE_MANAGER_CALL_STATUS_CHANGED = 31;
    public static final int NOTIFY_SIRI_STATUS_CHANGE = 32;
    public static final int NOTIFY_CL_CONNECTING_SCREEN_SHOWING = 33;
    public static final int NOTIFY_ACTIVE_CALL_AVAILABLE = 34;
    public static final int NOTIFY_PACKAGE_NAME_SHOWING = 35;
    public static final int NOTIFY_BOND_BONDED_STATUS = 36;
    public static final int NOTIFY_HU_NAME = 37;
    public static final int NOTIFY_MENUBAR_HIGHLIGHT_PACKAGE = 38;
    public static final int NOTIFY_PHONE_BOOK_SIZE = 39;
    public static final int NOTIFY_GLOBAL_DND_UPON_PER_DEVICE = 40;

    /**
     * String constants to indicate notification key to HMI
     */
    public static final String KEY_DEVICE_DETAILS_CHANGE = "KEY_DEVICE_DETAILS_CHANGE";
    public static final String KEY_PAIRING_STATUS = "KEY_PAIRING_STATUS";
    public static final String KEY_PAIRING_DEVICE_DATA = "KEY_PAIRING_DEVICE_DATA";
    public static final String KEY_DEVICE_DATA_STATUS_CHANGE = "KEY_DEVICE_DATA_STATUS_CHANGE";
    public static final String KEY_PAIR_REQUEST_CODE = "KEY_PAIR_REQUEST_CODE";
    public static final String KEY_PAIR_CODE_DEVICE_DATA = "KEY_PAIR_CODE_DEVICE_DATA";
    public static final String KEY_GLOBAL_DND_STATUS = "KEY_GLOBAL_DND_STATUS";
    public static final String KEY_HFP_CONNECTION_STATE_STATUS = "KEY_HFP_CONNECTION_STATE_STATUS";
    public static final String KEY_PBAP_CONNECTION_STATE_STATUS
            = "KEY_PBAP_CONNECTION_STATE_STATUS";
    public static final String KEY_DEVICE_ID = "KEY_DEVICE_ID";
    public static final String KEY_PROFILE_TYPE = "KEY_PROFILE_TYPE";
    public static final String KEY_PROFILE_STATUS = "KEY_PROFILE_STATUS";
    public static final String KEY_DEVICE_ID_DEVICE_DELETION = "KEY_DEVICE_ID_DEVICE_DELETION";
    public static final String KEY_HFP_CONNECTION_STATE_DEVICE_ADDRESS
            = "KEY_HFP_CONNECTION_STATE_DEVICE_ADDRESS";
    public static final String KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS
            = "KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS";
    public static final String KEY_NOTIFY_AUDIO_STATE_CHANGED_STATE
            = "KEY_NOTIFY_AUDIO_STATE_CHANGED_STATE";
    public static final String KEY_NOTIFY_AUDIO_STATE_CHANGED_DEVICE_ADDRESS
            = "KEY_NOTIFY_AUDIO_STATE_CHANGED_DEVICE_ADDRESS";
    public static final String KEY_DEVICE_FAVORITE_DATA_CHANGES
            = "KEY_DEVICE_FAVORITE_DATA_CHANGES";

    public static final String KEY_NOTIFY_NOTIFY_SORTED_DEVICE_LIST_CHANGED
            = "KEY_NOTIFY_NOTIFY_SORTED_DEVICE_LIST_CHANGED";
    public static final String KEY_MULTI_PHONE_SUPPORT_STATUS = "KEY_MULTI_PHONE_SUPPORT_STATUS";

    public static final String KEY_A2DP_CONNECTION_STATE_STATUS
            = "KEY_BTSA_CONNECTION_STATE_STATUS";
    public static final String KEY_A2DP_CONNECTION_STATE_DEVICE_ADDRESS
            = "KEY_HFP_CONNECTION_STATE_DEVICE_ADDRESS";
    public static final String KEY_AVRCP_CONNECTION_STATE_STATUS
            = "KEY_BTSA_CONNECTION_STATE_STATUS";
    public static final String KEY_AVRCP_CONNECTION_STATE_DEVICE_ADDRESS
            = "KEY_HFP_CONNECTION_STATE_DEVICE_ADDRESS";

    public static final String KEY_SUPPORTED_PROFILES_DATA_CHANGE
            = "KEY_SUPPORTED_PROFILES_DATA_CHANGE";
    public static final String KEY_USB_ATTACHED = "KEY_USB_ATTACHED";
    public static final String KEY_USB_DETACHED = "KEY_USB_DETACHED";
    public static final String KEY_BLUETOOTH_DEVICE_FOUND = "KEY_BLUETOOTH_DEVICE_FOUND";
    public static final String KEY_BLUETOOTH_DISCOVERY_FINISHED = "KEY_BLUETOOTH_DISCOVERY_FINISHED";
    public static final String KEY_DOWNLOAD_STATUS = "KEY_DOWNLOAD_STATUS";
    public static final String KEY_PROJECTION_DEVICE = "KEY_PROJECTION_DEVICE";
    public static final String KEY_ADDED_PROJECTION_DEVICE = "KEY_ADDED_PROJECTION_DEVICE";
    public static final String KEY_REMOVED_PROJECTION_DEVICE = "KEY_REMOVED_PROJECTION_DEVICE";
    public static final String KEY_BLUETOOTH_DEVICE_CAPABILITY_CHANGED = "KEY_BLUETOOTH_DEVICE_CAPABILITY_CHANGED";
    public static final String KEY_ADD_DEVICE_BUTTON_STATE = "KEY_ADD_DEVICE_BUTTON_STATE";
    public static final String KEY_IS_LEAST_USED_DEVICE = "KEY_IS_LEAST_USED_DEVICE";
    public static final String KEY_ON_APP_STOP_STATUS = "KEY_ON_APP_STOP_STATUS";
    public static final String KEY_DEVICE_PHONE_NUMBER = "KEY_DEVICE_PHONE_NUMBER";
    public static final String KEY_DEVICE_DATA_DEVICE_DELETION = "KEY_DEVICE_DATA_DEVICE_DELETION";
    public static final String KEY_E_CALL_DATA = "KEY_E_CALL_DATA";
    public static final String KEY_SIRI_STATUS = "KEY_SIRI_STATUS";
    public static final String KEY_SIRI_DEVICE_DATA = "KEY_SIRI_DEVICE_DATA";
    public static final String KEY_IS_PROJECTION_SHOWING = "KEY_IS_PROJECTION_SHOWING";
    public static final String KEY_IS_CL_CONNECTING_SHOWING = "KEY_IS_CL_CONNECTING_SHOWING";
    public static final String KEY_IS_ACTIVE_CALL_AVAILABLE = "KEY_IS_ACTIVE_CALL_AVAILABLE";
    public static final String KEY_PACKAGE_NAME = "KEY_PACKAGE_NAME";
    public static final String KEY_BOND_BONDED_DEVICE_ID = "KEY_BOND_BONDED_DEVICE_ID";
    public static final String KEY_HU_NAME = "KEY_HU_NAME";
    public static final String KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME = "KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME";
    public static final String KEY_PHONE_BOOK_PATH = "KEY_PHONE_BOOK_PATH";
    public static final String KEY_PHONE_BOOK_SIZE = "KEY_PHONE_BOOK_SIZE";

    /**
     * Key used for fetching ECU serial number
     */
    public static final String ECU_SERIAL_NUMBER = "ECUSERIALNUMBER";

    /**
     * DeviceConstants for DeviceDB
     */
    public static final String DEVICE_DB_NAME = "DeviceDatabase";

    /**
     * Constants for DB versions
     */
    public static final int DEVICE_DB_VERSION = 5;

    public static final String TABLE_NAME = "name";
    public static final String TABLE_SQLITE_SEQUENCE = "sqlite_sequence";
    public static final String TABLE_ANDROID_METADATA = "android_metadata";
    public static final String CONST_SQLITE_MASTER = "sqlite_master";
    public static final String CONST_TABLE = "table";

    public static final String TABLE_NAME_DEVICE = "table_devices";
    public static final String TABLE_NAME_DEVICE_SETTINGS = "table_settings";
    public static final String TABLE_NAME_DEVICE_SETTINGS_SHORT = " s";
    public static final String TABLE_NAME_FAVORITES = "table_favorites";
    public static final String TABLE_NAME_FAVORITES_SHORT = " f";
    public static final String TABLE_NAME_SUPPORTED_PROFILES = "table_supported_profiles";
    public static final String TABLE_NAME_CONNECTED_PROFILES = "table_connected_profiles";
    public static final String TABLE_NAME_GLOBAL_SETTINGS = "table_global_settings";

    public static final String COLUMN_DEVICE_ID = "device_id";
    public static final String COLUMN_BLUETOOTH_DEVICE_ADDRESS = "bluetooth_address";

    /**
     * DeviceConstants for Settings Table
     */
    public static final String COLUMN_SETTINGS_ID = "settings_id";
    public static final String COLUMN_DEVICE_NAME = "device_name";
    public static final String COLUMN_ENABLE_PROFILE_STATUS = "enable_profile_status";
    public static final String COLUMN_CHARGE_ONLY_MODE = "charge_only_mode";
    public static final String COLUMN_DND_AUTO_REPLY_STATUS = "dnd_auto_reply_status";
    public static final String COLUMN_DND_AUTO_REPLY_MSG_OPTION_STATUS
            = "dnd_auto_reply_msg_option";
    public static final String COLUMN_CUSTOM_AUTO_REPLY_MESSAGE = "custom_auto_reply_msg";
    public static final String COLUMN_DND_AUTO_REPLY_OPTION = "dnd_auto_reply_option";
    public static final String COLUMN_LAST_ACTIVE_TIME = "last_active_time";
    public static final String COLUMN_LAST_ACTIVE_STATE = "last_active_state";
    public static final String COLUMN_LAST_ACTIVE_CAPABILITY = "last_active_capability";
    public static final String COLUMN_CONNECTION_MANAGER_DEV_ID = "connection_manager_dev_id";
    public static final String COLUMN_DEVICE_CONNECTION_TYPE = "device_connection_type";
    public static final String COLUMN_USB_SERIAL_NO = "device_usb_serial_no";
    public static final String COLUMN_PROJECTION_CAPABILITIES = "projection_capabilities";
    public static final String COLUMN_DEVICE_IPHONE_STATUS = "ipone_or_android";
    public static final String COLUMN_DEVICE_TYPE = "device_type";
    /**
     * DeviceConstants for Favorite Table
     */
    public static final String COLUMN_USER_PROFILE = "user_profile";
    public static final String COLUMN_UNIQUE_ID = "id";

    /**
     * DeviceConstants for Supported Profiles
     */
    public static final String COLUMN_PROFILE = "connection_profile";
    public static final String CONST_SELECT_ALL_FROM = "SELECT * FROM ";
    public static final String CONST_EQUALS_WHERE = " = ?";
    public static final String CONST_EQUALS = " = ";

    /**
     * DeviceConstants for Global settings table
     */
    public static final String COLUMN_SETTING_TYPE = "setting_type";
    public static final String COLUMN_ENABLED = "setting_enabled";
    public static final int COLUMN_SETTINGS_TYPE_MULTIPHONE = 1;

    /**
     * DeviceConstants for last disconnection count table
     */
    public static final String TABLE_NAME_DISCONNECTION_COUNTER = "table_disconnection_counter";
    public static final String COLUMN_IGNITION_ID = "ignition_id";
    public static final String COLUMN_PHONE_COUNTER = "phone_counter";
    public static final int ROW_LIMIT_TABLE = 4;
    public static final String EXTRA_REASON = "android.bluetooth.device.extra.REASON";
    public static final int UNBOND_REASON_AUTH_TIMEOUT = 6;

    /**
     * DeviceConstants for last pairing details table
     */
    public static final String TABLE_NAME_LAST_PAIRING_STATUS = "table_last_pairing_status";
    public static final String COLUMN_PAIRING_STATUS = "pairing_status";
    public static final int ROW_LAST_PAIRING_LIMIT_TABLE = 1;

    /**
     * DeviceConstants for HeadUnit Name table
     */
    public static final String TABLE_NAME_HU_NAME = "table_hu_name";
    public static final String COLUMN_HU_NAME = "hu_name";

    /**
     * DeviceConstants For Representing Numbers
     */
    public static final int DEFAULT_INDEX_ZERO = 0;
    public static final int INDEX_ONE = 1;
    public static final int INDEX_MINUS_ONE = -1;
    public static final int INDEX_MINUS_TWO = -2;
    public static final int INVALID_PROFILE_TYPE = -1;

    /**
     * User Profile ID default value.
     */
    public static final String USER_PROFILE_DEFAULT_ID = "Default";
    public static final int INVALID_OPERATION = -1;
    public static final String INVALID_PROFILE = "INVALID_PROFILE";
    public static final int INVALID_LAST_OPERATION = -2;

    public static final String DEVICE_BROADCAST_ACTION = "com.mitsubishielectric.ahu.app.phone.ACTION_DEVICE_MANAGER";
    public static final String FINISH_SHOW_ACTIVITY_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.displayactivity.RECEIVER_FINISH_ACTION";

    /**
     * Device Constant for Personal Account values
     */
    public static final String PERSONAL_ACT_URL_CONTENT = "content://";
    public static final String PERSONAL_ACT_URL_SLASH = "/";
    public static final String PERSONAL_ACT_KEY_FOR_FAV_DATA = "PHONE_DEVICE_FAVORITE_DATA";
    public static final String PERSONAL_ACT_KEY_FOR_LAST_ACTIVE_STATE = "PHONE_DEVICE_LAST_ACTIVE_STATE";
    public static final int PERSONAL_ACT_INVALID_RESULT_INDEX = -1;
    public static final String PERSONAL_ACT_FAVORITE_DELETE_TOKEN = "1";

    /**
     * Integer constant for market types
     */
    public static final int DEFAULT_MARKET_TYPE = 2;
    public static final int MARKET_TYPE_NAFTA = 0;
    public static final int MARKET_TYPE_EMEA = 1;
    public static final int MARKET_TYPE_LATAM = 2;
    public static final int MARKET_TYPE_APAC = 3;
    public static final String BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE
            = "com.mitsubishielectric.ahu.appservice.phone.ACCESS_PHONE_BROADCAST";

    public static final String BROADCAST_PERMISSION_ALEXA_ADAPTER
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice.ACCESS_DEVICEMANAGER_BROADCAST";
    public static final int HANDLE_PROJECTION_REQUEST_STATUS_ONE = 1;

    /**
     * Delay value after which HFP should be disconnected
     */
    public static final long HFP_DISCONNECT_DELAY = 10000;

    /**
     * delay for check usb connection in ign cycle.
     */
    public static final long CHECK_LAST_MODE_TIMER = 5000;
    public static final long SEVEN_HALF_SECOND_DELAY = 7500;

    //Popup constants.
    public static final int DISPLAY_STATUS_SHOW = 0;
    public static final int DISPLAY_STATUS_REMAIN = 1;
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    public static final long THREE_SECOND_DELAY = 3000;
    public static final long SWITCH_DELAY = 1300;
    public static final long SWITCH_DELAY_HMI = 500;
    public static final long FIVE_SECOND_DELAY = 5000;
    public static final long FOUR_SECOND_DELAY = 4000;
    public static final long DELAY_100_SECOND = 100000;
    public static final long ONE_SECOND_DELAY = 1000;
    public static final long TWO_SECOND_DELAY = 2000;
    public static final long TEN_SECOND_DELAY = 10000;
    public static final Integer INTEGER_TRUE = 1;
    public static final Integer INTEGER_FALSE = 0;
    public static final long DMM_CONNECTION_DELAY = 300;

    /**
     * Constants to denote whether a CP device is connected as favorite or not.
     */
    public static final int DEVICE_FAV_NOT_REGISTERED = 0;
    public static final int DEVICE_FAV_REGISTERED = 1;

    /**
     * Constants to denote the wireless CP wifi modes.
     */
    public static final int WIRELESS_CP_SUPPORTED_WIFI_MODES_1 = 8;
    public static final int WIRELESS_CP_SUPPORTED_WIFI_MODES_2 = 10;

    /**
     * Constants to denote usb port type.
     */
    public static final String USB_TYPE_UNKNOWN = String.valueOf(MediaHubDescriptor.Location.UNKNOWN);
    public static final String USB_TYPE_FRONT = String.valueOf(MediaHubDescriptor.Location.FRONT);
    public static final String USB_TYPE_REAR = String.valueOf(MediaHubDescriptor.Location.REAR);
    public static final String USB_TYPE_INVALID = "INVALID";

    /**
     * Variable for cms rebind count.
     */
    public static final int CMS_REBIND_COUNT = 5;

    /**
     * Intent action for CL Switch start.
     */
    public static final String INTENT_ACTION_START_SWITCH_TO_CL
            = "com.mitsubishielectric.ahu.appservice.showprojection.START_SWITCH_TO_CL";

    /**
     * Intent action for CL Switch stop.
     */
    public static final String INTENT_ACTION_STOP_SWITCH_TO_CL
            = "com.mitsubishielectric.ahu.appservice.showprojection.STOP_SWITCH_TO_CL";
    /**
     * String Constant for denoting space
     */
    public static final String STRING_SPACE = " ";

    /**
     * Constant denoting start request reason key
     */
    public static final String START_REQUEST_REASON_TO_MD_KEY = "start_request_reason_To_MD";

    /**
     * Constant denoting aapConnect key
     */
    public static final String KEY_AAP_CONNECT = "AapConnect";
    public static final String VALUE_AAP_CONNECT = "true";
    public static final String AAP_CONNECT_DEFAULT_VALUE = "mAapConnectValueBackup";

    /**
     * Integer constants to indicates Projection request type - wired / wireless.
     */
    @StringDef({ProjectionType.WIRED,
            ProjectionType.WIRELESS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionType {
        String WIRED = "wired";
        String WIRELESS = "wireless";
    }

    /**
     * Projection Mode Capabilities.
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({Capability.CARPLAY, Capability.ANDROID_AUTO, Capability.IPOD, Capability.MTP, Capability.CARLIFE})
    public @interface Capability {
        String CARPLAY = DeviceInformation.DeviceCapability.CAP_CARPLAY;
        String IPOD = DeviceInformation.DeviceCapability.CAP_USB_IPOD;
        String ANDROID_AUTO = DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
        String CARLIFE = DeviceInformation.DeviceCapability.CAP_CARLIFE;
        String WIFI_CARPLAY = DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
        String WIFI_ANDROIDAUTO = DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
        String WIFI_CARLIFE = DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE;
        String BT_PHONE = DeviceInformation.DeviceCapability.CAP_BT_PHONE;
        String MTP = DeviceInformation.DeviceCapability.CAP_MTP;
    }

    @Retention(RetentionPolicy.SOURCE)
    @StringDef({DeviceInfo.BT_ADDRESS, DeviceInfo.WIFI_ADDRESS, DeviceInfo.USB_ID,
            DeviceInfo.USB_HUB_PORT_NUMBER, DeviceInfo.USB_HUB_PORT_TYPE})
    public @interface DeviceInfo {
        String BT_ADDRESS = Constants.DeviceInfoKey.BT_ADDRESS;
        String WIFI_ADDRESS = Constants.DeviceInfoKey.WIFI_ADDRESS;
        String USB_ID = Constants.DeviceInfoKey.USB_ID;
        String USB_HUB_PORT_NUMBER = Constants.DeviceInfoKey.USB_HUBPORTNUM;
        String OSC_ERROR_CODE = Constants.DeviceInfoKey.ON_STATUS_CHANGED_ERROR_CODE;
        String OSC_LINK_STATUS = Constants.DeviceInfoKey.ON_STATUS_CHANGED_LINK_STATUS;
        String USB_HUB_PORT_TYPE = Constants.DeviceInfoKey.USB_LOC;

        int ERROR_PING_TIMEOUT = DeviceMirrorConst.LinkErrorCode.ERROR_PING_TIMEOUT.ordinal();
        int ERROR_USER_SELECT_DISCONNECT = DeviceMirrorConst.LinkErrorCode.ERROR_USER_SELECT_DISCONNECT.ordinal();
        int NO_ERROR_CODE = DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE.ordinal();
        int LINK_STATUS_DEACTIVATING = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal();
        int LINK_STATUS_CONNECT_FAILED = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal();
    }

    @Retention(RetentionPolicy.SOURCE)
    @StringDef({DeviceType.ANDROID_PHONE, DeviceType.IPHONE, DeviceType.UNKNOWN})
    public @interface DeviceType {
        String ANDROID_PHONE = Constants.DeviceType.DEVICETYPE_ANDROID_PHONE;
        String IPHONE = Constants.DeviceType.DEVICETYPE_IPHONE;
        String UNKNOWN = Constants.DeviceType.DEVICETYPE_UNKNOWN;
    }

    /**
     * Projection port number constants.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({UsbPortNumber.REAR_PORT,
            UsbPortNumber.FRONT_PORT,
            UsbPortNumber.INVALID_PORT})
    public @interface UsbPortNumber {
        int REAR_PORT = CmsUsbDevice.REAR_PORT;
        int FRONT_PORT = CmsUsbDevice.FRONT_PORT;
        int INVALID_PORT = CmsUsbDevice.INVALID_VAL;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ChangedReason.NOTIFY_CHANGED_CAPABILITY,
            ChangedReason.NOTIFY_CHANGED_ACTIVE_CAPABILITY,
            ChangedReason.NOTIFY_CHANGED_NAME})
    public @interface ChangedReason {
        int NOTIFY_CHANGED_CAPABILITY = Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY;
        int NOTIFY_CHANGED_ACTIVE_CAPABILITY = Constants.ChangedStatusReason
                .NOTIFY_CHANGED_ACTIVE_CAPABILITY;
        int NOTIFY_CHANGED_NAME = Constants.ChangedStatusReason.NOTIFY_CHANGED_NAME;
    }

    /**
     * Interger constants to indicates device capability states.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({DeviceCapabilityState.INVALID,
            DeviceCapabilityState.DISACTIVE,
            DeviceCapabilityState.STANDBY,
            DeviceCapabilityState.ACTIVE,
            DeviceCapabilityState.DISPOSING})
    public @interface DeviceCapabilityState {
        int INVALID = -1;
        int DISACTIVE = DeviceInformation.DeviceCapabilityState.DISACTIVE;
        int STANDBY = DeviceInformation.DeviceCapabilityState.STANDBY;
        int ACTIVE = DeviceInformation.DeviceCapabilityState.ACTIVE;
        int DISPOSING = DeviceInformation.DeviceCapabilityState.DISPOSING;
    }

    /**
     * Integer constant to indicates Projection Connection Mode.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ConnectionType.INVALID, ConnectionType.BLUETOOTH, ConnectionType.USB})
    public @interface ConnectionType {
        int INVALID = -1;
        int BLUETOOTH = 0;
        int USB = 1;
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ProjectionStatus.PROJECTION_AVAILABLE,
            ProjectionStatus.PROJECTION_NOT_AVAILABLE,
            ProjectionStatus.PROJECTION_ACTIVE})
    public @interface ProjectionStatus {
        int PROJECTION_AVAILABLE = 0;
        int PROJECTION_NOT_AVAILABLE = -1;
        int PROJECTION_ACTIVE = 2;
    }

    /**
     * Supported connection methods in CMS
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({
            CmsConnectionMethodKey.CONN_USB,
            CmsConnectionMethodKey.CONN_BT,
            CmsConnectionMethodKey.CONN_WIFI
    })
    public @interface CmsConnectionMethodKey {
        String CONN_USB = Constants.ConnectionMethodKey.CONN_USB;
        String CONN_BT = Constants.ConnectionMethodKey.CONN_BT;
        String CONN_WIFI = Constants.ConnectionMethodKey.CONN_WIFI;
    }

    /**
     * Integer constant to indicate Projection request Actions.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({RequestAction.EV_START_CARPLAY_FORCE,
            RequestAction.EV_START_ANDROID_AUTO_FORCE,
            RequestAction.EV_STOP_CARPLAY_FORCE,
            RequestAction.EV_STOP_ANDROID_AUTO_FORCE,
            RequestAction.EV_STOP_CARLIFE_FORCE,
            RequestAction.EV_START_WIFI_CARPLAY_FORCE,
            RequestAction.EV_START_WIFI_CARLIFE_FORCE,
            RequestAction.EV_START_WIFI_ANDROID_AUTO_FORCE,
            RequestAction.EV_STOP_WIFI_CARPLAY_FORCE,
            RequestAction.EV_STOP_WIFI_CARLIFE_FORCE,
            RequestAction.EV_STOP_WIFI_ANDROID_AUTO_FORCE,
            RequestAction.EV_START_WIFI_ANDROID_AUTO_MD})

    public @interface RequestAction {
        // CAR PLAY
        int EV_START_CARPLAY_FORCE = Constants.Events.EV_START_CARPLAY_FORCE;
        int EV_STOP_CARPLAY_FORCE = Constants.Events.EV_STOP_CARPLAY_FORCE;

        // CAR PLAY - Last mode
        int EV_START_CARPLAY_AUTO = Constants.Events.EV_START_CARPLAY_AUTO;

        // WIFI CAR PLAY
        int EV_START_WIFI_CARPLAY_FORCE = Constants.Events.EV_START_WIFI_CARPLAY_FORCE;
        int EV_STOP_WIFI_CARPLAY_FORCE = Constants.Events.EV_STOP_WIFI_CARPLAY_FORCE;

        // WIFI CAR PLAY - Last Mode
        int EV_START_WIFI_CARPLAY_AUTO = Constants.Events.EV_START_WIFI_CARPLAY_AUTO;

        // ANDROID AUTO
        int EV_START_ANDROID_AUTO_FORCE = Constants.Events.EV_START_ANDROID_AUTO_FORCE;
        int EV_STOP_ANDROID_AUTO_FORCE = Constants.Events.EV_STOP_ANDROID_AUTO_FORCE;

        // ANDROID AUTO - Last mode
        int EV_START_ANDROID_AUTO_AUTO = Constants.Events.EV_START_ANDROID_AUTO_AUTO;

        // WIFI ANDROID AUTO
        int EV_START_WIFI_ANDROID_AUTO_FORCE = Constants.Events.EV_START_WIFI_ANDROID_AUTO_FORCE;
        int EV_STOP_WIFI_ANDROID_AUTO_FORCE = Constants.Events.EV_STOP_WIFI_ANDROID_AUTO_FORCE;

        // WIFI ANDROID AUTO  - Last mode
        int EV_START_WIFI_ANDROID_AUTO_AUTO = Constants.Events.EV_START_WIFI_ANDROID_AUTO_AUTO;

        // WIFI CAR LIFE
        int EV_START_WIFI_CARLIFE_FORCE = Constants.Events.EV_START_WIFI_CARLIFE_FORCE;
        int EV_STOP_WIFI_CARLIFE_FORCE = Constants.Events.EV_STOP_WIFI_CARLIFE_FORCE;

        // WIFI CAR LIFE - Last Mode
        int EV_START_WIFI_CARLIFE_AUTO = Constants.Events.EV_START_WIFI_CARLIFE_AUTO;

        // CAR LIFE
        int EV_START_CARLIFE_FORCE = Constants.Events.EV_START_CARLIFE_FORCE;
        int EV_STOP_CARLIFE_FORCE = Constants.Events.EV_STOP_CARLIFE_FORCE;
        // IPOD
        int EV_START_IPOD_FORCE = Constants.Events.EV_START_IPOD_FORCE;
        int EV_STOP_IPOD_FORCE = Constants.Events.EV_STOP_IPOD_FORCE;

        // MTP
        int EV_START_MTP_FORCE = Constants.Events.EV_START_MTP_FORCE;
        int EV_STOP_MTP_FORCE = Constants.Events.EV_STOP_MTP_FORCE;

        // WIFI ANDROID AUTO  - From MD
        int EV_START_WIFI_ANDROID_AUTO_MD = Constants.Events.EV_START_WIFI_ANDROID_AUTO_MD;

    }

    /**
     * Connection Manager Service Package Name
     */
    public static final String CONNECTION_MANAGER_SERVICE_PACKAGE = "com.mitsubishielectric.ahu"
            + ".connectionmanagementservice";
    /**
     * Connection Manager Service Class Name
     */
    public static final String CONNECTION_MANAGER_SERVICE_CLASS =
            CONNECTION_MANAGER_SERVICE_PACKAGE + ".ConnectionManagerService";

    /**
     * Constant String value to store system property
     */
    public static final String CLASS_SYSTEM_PROPERTY = "android.os.SystemProperties";

    /**
     * Constant String value to store system property package name
     */
    public static final String PROPERTY_PACKAGE = "persist.bluetooth.btsnoopenable";

    /**
     * Constant string to denote PhoneHMI package name
     */
    public static final String PACKAGE_PHONE_HMI = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Constant String value to store name of the set method
     */
    public static final String SET = "set";

    /**
     * Constant String value to store name of the get method
     */
    public static final String GET = "get";

    /**
     * Constant String value to store name device id
     */
    public static final String DEVICE_ID = "Device id ";

    /**
     * Constant String value to store name of device status
     */
    public static final String DEVICE_STATUS = "Status ";

    /**
     * Constant String to store boolean default value
     */
    public static final boolean FALSE = false;

    /**
     * Reason zero
     */
    public static final int REASON_ZERO = 0;
    public static  final int REASON_ONE = 1;

    /**
     * String constant to represent comma
     */
    public static final String COMMA = ",";

    /**
     * Constant to store the invalid connection manager Id
     */
    public static final int INVALID_CONNECTION_MANAGER_ID = -1;

    /**
     * Default value for extra pairing variant
     */
    public static final int CONST_EXTRA_PIN_DEFAULT_VALUE = -1;

    /**
     * Intent to indicate the time was set
     */
    public static final String ACTION_TIME_SET = "android.intent.action.TIME_SET";

    /**
     * String array holding profile names
     */
    protected static final String[] PROFILE_STRING_ARRAY
            = { PROFILE_TYPE_HFP,
                PROFILE_TYPE_PBAP,
                PROFILE_TYPE_MAP,
                "BLUETOOTH_AUDIO",
                PROFILE_TYPE_ANDROID_AUTO,
                PROFILE_TYPE_CAR_PLAY,
                PROFILE_TYPE_CAR_LIFE,
                PROFILE_TYPE_A2DP,
                PROFILE_TYPE_AVRCP,
                PROFILE_TYPE_IPOD,
                PROFILE_TYPE_MTP,   };

    /**
     * HashMap holding profile names and integer value.
     */
    protected static Map<String, Integer> sProfileHashMap;

    /**
     * adding profile name and corresponding integer value.
     */
    static {
        Map<String, Integer> profileHashMap = new HashMap<>();
        profileHashMap.put("HFP", 0);
        profileHashMap.put("PBAP", 1);
        profileHashMap.put("MAP", 2);
        profileHashMap.put("BLUETOOTH_AUDIO", 3);
        profileHashMap.put("ANDROID_AUTO", 4);
        profileHashMap.put("CAR_PLAY", 5);
        profileHashMap.put("CAR_LIFE", 6);
        profileHashMap.put("A2DP", 7);
        profileHashMap.put("AVRCP", 8);
        profileHashMap.put("IPOD", 9);
        profileHashMap.put("MTP", 10);
        sProfileHashMap = Collections.unmodifiableMap(profileHashMap);
    }

    /**
     * List to store profiles that need to be disconnected during E call or Assist call.
     */
    protected static final List<Integer> PROFILE_DISCONNECTED = Arrays.asList(
            DeviceConstants.PROFILE_HFP,
            DeviceConstants.PROFILE_A2DP,
            DeviceConstants.PROFILE_ANDROID_AUTO,
            DeviceConstants.PROFILE_CAR_PLAY,
            DeviceConstants.PROFILE_CAR_LIFE);

    /**
     * Integer constants to indicates broadcast callback states.
     */
    @IntDef({CallbackState.PHONE_BROADCAST_CALLBACK,
            CallbackState.MEDIA_BROADCAST_CALLBACK,
            CallbackState.VEHICLE_BROADCAST_CALLBACK,
            CallbackState.DEVICE_ACTION_CHANGED_CALLBACK,
            CallbackState.DEVICE_CONNECTION_CALLBACK,
            CallbackState.START_PROJECTION_WITH_ID_CALLBACK,
            CallbackState.CHANGE_PROFILE_ENABLE_STATUS_CALLBACK,
            CallbackState.START_PROJECTION_CALLBACK,
            CallbackState.RESET_AUTO_CONNECTION_CALLBACK,
            CallbackState.CHANGE_PROFILE_CONNECTION_STATUS_CALLBACK,
            CallbackState.SET_CUSTOM_AUTOREPLY_MESSAGE_CALLBACK,
            CallbackState.SET_DEVICE_FAVORITE_CALLBACK,
            CallbackState.REPLACE_DEVICE_CALLBACK,
            CallbackState.SET_ACTIVE_PHONE_CALLBACK,
            CallbackState.DISCONNECT_DEVICE_CALLBACK,
            CallbackState.SET_MULTIPHONE_SUPPORT_CALLBACK,
            CallbackState.SET_AUTOCONNECTION_FROM_QUE_CALLBACK,
            CallbackState.CHANGE_COM_CALLBACK,
            CallbackState.CHANGE_DEV_CONN_STATUS_CALLBACK,
            CallbackState.REQUEST_PBAP_CONN_CHANGE_CALLBACK,
            CallbackState.SET_DND_STATUS_CALLBACK,
            CallbackState.SET_AUTOREPLY_STATUS_CALLBACK,
            CallbackState.SET_AUTOREPLY_TYPE_CALLBACK,
            CallbackState.SET_AUTOREPLY_MSG_OPTION_CALLBACK,
            CallbackState.SET_GLOBAL_DND_CALLBACK,
            CallbackState.TBM_DEVICE_MANAGER_CALLBACK
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallbackState {
        int PHONE_BROADCAST_CALLBACK = 1;
        int MEDIA_BROADCAST_CALLBACK = 2;
        int VEHICLE_BROADCAST_CALLBACK = 3;
        int DEVICE_ACTION_CHANGED_CALLBACK = 4;
        int DEVICE_CONNECTION_CALLBACK = 5;
        int START_PROJECTION_WITH_ID_CALLBACK = 6;
        int CHANGE_PROFILE_ENABLE_STATUS_CALLBACK = 7;
        int START_PROJECTION_CALLBACK = 8;
        int RESET_AUTO_CONNECTION_CALLBACK = 9;
        int CHANGE_PROFILE_CONNECTION_STATUS_CALLBACK = 10;
        int DEVICE_CONNECTION_STATUS_CHANGE_CALLBACK = 11;
        int SET_CUSTOM_AUTOREPLY_MESSAGE_CALLBACK = 12;
        int SET_DEVICE_FAVORITE_CALLBACK = 13;
        int REPLACE_DEVICE_CALLBACK = 14;
        int SET_ACTIVE_PHONE_CALLBACK = 15;
        int DISCONNECT_DEVICE_CALLBACK = 16;
        int SET_MULTIPHONE_SUPPORT_CALLBACK = 17;
        int SET_AUTOCONNECTION_FROM_QUE_CALLBACK = 18;
        int CHANGE_COM_CALLBACK = 19;
        int CHANGE_DEV_CONN_STATUS_CALLBACK = 20;
        int REQUEST_PBAP_CONN_CHANGE_CALLBACK = 21;
        int SET_DND_STATUS_CALLBACK = 22;
        int SET_AUTOREPLY_STATUS_CALLBACK = 23;
        int SET_AUTOREPLY_TYPE_CALLBACK = 24;
        int SET_AUTOREPLY_MSG_OPTION_CALLBACK = 25;
        int SET_GLOBAL_DND_CALLBACK = 26;
        int TBM_DEVICE_MANAGER_CALLBACK = 27;
    }

    /**
     * String constants to indicates key data of broadcast callback states.
     */
    @StringDef({DeviceManagerHandlerKeyData.PHONE_BROADCAST_KEY_DATA,
            DeviceManagerHandlerKeyData.MEDIA_BROADCAST_KEY_DATA,
            DeviceManagerHandlerKeyData.DEVICE_CONNECTION_BROADCAST_KEY_DATA,
            DeviceManagerHandlerKeyData.VEHICLE_BROADCAST_KEY_DATA,
            DeviceManagerHandlerKeyData.DEVICE_ACTION_CHANGED_KEY_DATA,
            DeviceManagerHandlerKeyData.BT_ADAPTER_ACTION_CHANGED_KEY_DATA,
            DeviceManagerHandlerKeyData.DB_HANDLER_SET_SUPPORTED_PROFILES,
            DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_AUTO_REPLY_STATUS,
            DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_AUTO_REPLY_MESSAGE_OPTION,
            DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_CUSTOM_AUTO_REPLY_MESSAGE,
            DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_AUTO_REPLY_OPTION,
            DeviceManagerHandlerKeyData.DB_HANDLER_SET_PROFILE_ENABLE_STATUS,
            DeviceManagerHandlerKeyData.DB_HANDLER_SET_CONNECTION_MANAGER_DEVICE_ID,
            DeviceManagerHandlerKeyData.CONNECTION_MANAGER_ADD_DEVICE_INFO_TO_DB,
            DeviceManagerHandlerKeyData.CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_IPOD,
            DeviceManagerHandlerKeyData.CONNECTION_MANAGER_REQUEST_PROJECTION_WRAPPER,
            DeviceManagerHandlerKeyData.CMS_ON_USB_ATTACH_KEY_DATA,
            DeviceManagerHandlerKeyData.CMS_ON_USB_DEATTACH_KEY_DATA,
            DeviceManagerHandlerKeyData.CMS_ON_REQUEST_CAPABILITIES_UPDATE_KEY_DATA,
            DeviceManagerHandlerKeyData.CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE_KEY_DATA,
            DeviceManagerHandlerKeyData.CMS_CHANGED_DEVICE_LIST_KEY_DATA,
            DeviceManagerHandlerKeyData.CMS_CHANGED_DEVICE_STATUS_KEY_DATA,
            DeviceManagerHandlerKeyData.TBM_DEVICE_MANAGER_KEY_DATA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceManagerHandlerKeyData {
        String PHONE_BROADCAST_KEY_DATA = "PHONE_BROADCAST_KEY_DATA";
        String MEDIA_BROADCAST_KEY_DATA = "MEDIA_BROADCAST_KEY_DATA";
        String DEVICE_CONNECTION_BROADCAST_KEY_DATA = "DEVICE_CONNECTION_BROADCAST_KEY_DATA";
        String VEHICLE_BROADCAST_KEY_DATA = "VEHICLE_BROADCAST_KEY_DATA";
        String DEVICE_ACTION_CHANGED_KEY_DATA = "DEVICE_ACTION_CHANGED_KEY_DATA";
        String BT_ADAPTER_ACTION_CHANGED_KEY_DATA = "BT_ADAPTER_ACTION_CHANGED_KEY_DATA";
        String DB_HANDLER_SET_SUPPORTED_PROFILES = "DB_HANDLER_SET_SUPPORTED_PROFILES";
        String DB_HANDLER_SET_DND_AUTO_REPLY_STATUS = "DB_HANDLER_SET_DND_AUTO_REPLY_STATUS";
        String DB_HANDLER_SET_DND_AUTO_REPLY_MESSAGE_OPTION = "DB_HANDLER_SET_DND_AUTO_REPLY_MESSAGE_OPTION";
        String DB_HANDLER_SET_DND_CUSTOM_AUTO_REPLY_MESSAGE = "DB_HANDLER_SET_DND_CUSTOM_AUTO_REPLY_MESSAGE";
        String DB_HANDLER_SET_DND_AUTO_REPLY_OPTION = "DB_HANDLER_SET_DND_AUTO_REPLY_OPTION";
        String DB_HANDLER_SET_PROFILE_ENABLE_STATUS = "DB_HANDLER_SET_PROFILE_ENABLE_STATUS";
        String DB_HANDLER_SET_CONNECTION_MANAGER_DEVICE_ID = "DB_HANDLER_SET_CONNECTION_MANAGER_DEVICE_ID";
        String CONNECTION_MANAGER_ADD_DEVICE_INFO_TO_DB = "CONNECTION_MANAGER_ADD_DEVICE_INFO_TO_DB";
        String CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_IPOD = "CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_IPOD";
        String CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_MTP = "CONNECTION_MANAGER_REQUEST_PROJECTION_FOR_MTP";
        String CONNECTION_MANAGER_REQUEST_PROJECTION_WRAPPER = "CONNECTION_MANAGER_REQUEST_PROJECTION_WRAPPER";
        String CMS_ON_USB_ATTACH_KEY_DATA = "CMS_ON_USB_ATTACH_KEY_DATA";
        String CMS_ON_USB_DEATTACH_KEY_DATA = "CMS_ON_USB_DEATTACH_KEY_DATA";
        String CMS_ON_REQUEST_CAPABILITIES_UPDATE_KEY_DATA = "CMS_ON_REQUEST_CAPABILITIES_UPDATE_KEY_DATA";
        String CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE_KEY_DATA = "CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE_KEY_DATA";
        String CMS_CHANGED_DEVICE_LIST_KEY_DATA = "CMS_CHANGED_DEVICE_LIST_KEY_DATA";
        String CMS_CHANGED_DEVICE_STATUS_KEY_DATA = "CMS_CHANGED_DEVICE_STATUS_KEY_DATA";
        String CPM_START_PROJECTION_CONN_ID = "CPM_START_PROJECTION_CONN_ID";
        String CPM_START_PROJECTION_PROFILE = "CPM_START_PROJECTION_PROFILE";
        String CHANGE_PROFILE_ENABLE_STATUS = "CHANGE_PROFILE_ENABLE_STATUS";
        String START_PROJECTION = "START_PROJECTION";
        String CHANGE_PROFILE_CONNECTION_STATUS = "CHANGE_PROFILE_CONNECTION_STATUS";
        String SET_CUSTOM_AUTO_REPLY_MSG = "SET_CUSTOM_AUTO_REPLY_MSG";
        String SET_DEVICE_FAVORITE = "SET_DEVICE_FAVORITE";
        String REPLACE_DEVICE = "REPLACE_DEVICE";
        String SET_ACTIVE_PHONE = "SET_ACTIVE_PHONE";
        String DISCONNECT_DEVICE = "DISCONNECT_DEVICE";
        String SET_MULTIPHONE_SUPPORT = "SET_MULTIPHONE_SUPPORT";
        String CHANGE_COM = "CHANGE_COM";
        String CHANGE_DEV_CONNECTION_STATUS = "CHANGE_DEV_CONNECTION_STATUS";
        String REQ_PBAP_CONN_STATE_CHANGE = "REQ_PBAP_CONN_STATE_CHANGE";
        String SET_DEVICE_DND_STATUS = "SET_DEVICE_DND_STATUS";
        String SET_AUTO_REPLY_STATUS = "SET_AUTO_REPLY_STATUS";
        String SET_AUTO_REPLY_TYPE = "SET_AUTO_REPLY_TYPE";
        String SET_AUTO_REPLY_MSG_OPTIONS = "SET_AUTO_REPLY_MSG_OPTIONS";
        String SET_GLOBAL_DND_STATUS = "SET_GLOBAL_DND_STATUS";
        String TBM_DEVICE_MANAGER_KEY_DATA = "TBM_DEVICE_MANAGER_KEY_DATA";
    }

    /**
     * Integer constants to indicates database callback states.
     */
    @IntDef({DbHandlerCallbackState.SET_SUPPORTED_PROFILES,
            DbHandlerCallbackState.SET_DND_AUTO_REPLY_STATUS,
            DbHandlerCallbackState.SET_DND_AUTO_REPLY_MESSAGE_OPTION,
            DbHandlerCallbackState.SET_DND_CUSTOM_AUTO_REPLY_MESSAGE,
            DbHandlerCallbackState.SET_DND_AUTO_REPLY_OPTION,
            DbHandlerCallbackState.SET_PROFILE_ENABLE_STATUS,
            DbHandlerCallbackState.SET_CONNECTION_MANAGER_DEVICE_ID
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DbHandlerCallbackState {
        int SET_SUPPORTED_PROFILES = 1;
        int SET_DND_AUTO_REPLY_STATUS = 2;
        int SET_DND_AUTO_REPLY_MESSAGE_OPTION = 3;
        int SET_DND_CUSTOM_AUTO_REPLY_MESSAGE = 4;
        int SET_DND_AUTO_REPLY_OPTION = 5;
        int SET_PROFILE_ENABLE_STATUS = 6;
        int SET_CONNECTION_MANAGER_DEVICE_ID = 7;
    }

    /**
     * Integer constants to indicates connection manager callback states.
     */
    @IntDef({ConnectionManagerHandlerCallback.ADD_DEVICE_INFO_TO_DB,
            ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_IPOD,
            ConnectionManagerHandlerCallback.REQUEST_PROJECTION_WRAPPER,
            ConnectionManagerHandlerCallback.CMS_ON_USB_ATTACH,
            ConnectionManagerHandlerCallback.CMS_ON_USB_DEATTACH,
            ConnectionManagerHandlerCallback.CMS_ON_REQUEST_CAPABILITIES_UPDATE,
            ConnectionManagerHandlerCallback.CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE,
            ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_LIST,
            ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_STATUS,
            ConnectionManagerHandlerCallback.REQUEST_PROJECTION_FOR_MTP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ConnectionManagerHandlerCallback {
        int ADD_DEVICE_INFO_TO_DB = 1;
        int REQUEST_PROJECTION_FOR_IPOD = 2;
        int REQUEST_PROJECTION_WRAPPER = 3;
        int CMS_ON_USB_ATTACH = 4;
        int CMS_ON_USB_DEATTACH = 5;
        int CMS_ON_REQUEST_CAPABILITIES_UPDATE = 6;
        int CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE = 7;
        int CMS_CHANGED_DEVICE_LIST = 8;
        int CMS_CHANGED_DEVICE_STATUS = 9;
        int REQUEST_PROJECTION_FOR_MTP = 10;
    }

    /**
     * Integer constants to indicates connection request type.
     */
    @StringDef({ConnectionRequestType.REQUEST_TYPE_NORMAL,
            ConnectionRequestType.REQUEST_TYPE_USER_SELECTION_WIRED,
            ConnectionRequestType.REQUEST_TYPE_USB_ATTACH
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ConnectionRequestType {
        String REQUEST_TYPE_NORMAL = CONST_NORMAL;
        String REQUEST_TYPE_USER_SELECTION_WIRED = "user_request_wired";
        String REQUEST_TYPE_USER_SELECTION_WIRELESS = "user_request_wireless";
        String REQUEST_TYPE_USB_ATTACH = "usb_attach";
    }

    /**
     * String constants to indicates start request reason.
     */
    @StringDef({RequestReason.USER_REQUEST,
            RequestReason.AUTO_LAUNCH,
            RequestReason.AUTOMATIC_RESTART,
            RequestReason.DEFAULT_REASON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RequestReason {
        String USER_REQUEST = "user_request";
        String AUTO_LAUNCH = "auto_launch";
        String AUTOMATIC_RESTART = "automatic_restart";
        String DEFAULT_REASON = "default_reason";
    }

    /**
     * @brief Constructor
     */
    private DeviceServiceConstants() {
        //Do Nothing.
    }

}
