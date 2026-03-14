/**
 * @file        DeviceConstants.java
 * @brief       Files contains constants shared by PhoneService and PhoneHMI
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface;

import android.bluetooth.BluetoothProfile;
import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief   This class contains constants shared by PhoneService and PhoneHMI
 */
public final class DeviceConstants {
    public static final int IN_PROGRESS = 1;
    public static final int SUCCESS = 2;
    public static final int FAILURE = 3;
    public static final int DEFAULT_DESCRIPTOR_VALUE = 0;
    public static final String TABLE_NAME = "DeviceDetails";
    public static final String COLUMN_DEVICE_NAME = "DeviceName";
    public static final String DB_AUTHORITY = "com.mitsubishielectric.ahu.appservice.phoneservice.data.UserDbProvider";
    public static final String DB_PATH = "devicedetails";
    public static final int DEFAULT_INITIALIZE_VALUE = 0;

    /**
     * Integer constants to identify the bluetooth profiles
     */
    public static final int PROFILE_HFP = 0;
    public static final int PROFILE_PBAP = 1;
    public static final int PROFILE_MAP = 2;
    /*public static final int PROFILE_BLUETOOTH_AUDIO= 3;*/
    public static final int PROFILE_ANDROID_AUTO = 4;
    public static final int PROFILE_CAR_PLAY = 5;
    public static final int PROFILE_CAR_LIFE = 6;
    public static final int PROFILE_A2DP = 7;
    public static final int PROFILE_AVRCP = 8;
    public static final int PROFILE_IPOD = 9;
    public static final int PROFILE_MTP = 10;

    /**
     * Constants to indicate device manager service package name.
     */
    public static final String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.devicemanagerservice";

    /**
     * Constants to indicate device manager class name.
     */
    public static final String CLASS_NAME = PACKAGE_NAME
            + ".DeviceManagerService";



    /**
     * Integer constant to hold default profile type value
     */
    public static final int DEFAULT_PROFILE_TYPE = -1;

    public static final int FUNCTION_INVALID = -1;
    public static final int FUNCTION_PHONE = 0;
    public static final int FUNCTION_CARPLAY = 1;
    public static final int FUNCTION_ANDROID_AUTO = 2;
    public static final int FUNCTION_CARLIFE = 3;

    /**
     * True expression to write boolean to parcel
     */
    public static final int TRUE_EXPRESSION = 1;

    /**
     * False expression for writing boolen to parcel
     */
    public static final int FALSE_EXPRESSION = 0;


    public static final boolean TRUE = true;

    public static final boolean FALSE = false;

    public static final int INVALID_CONNECTION_TYPE = -1;

    /**
     * Variable to hold favorite index one
     */
    public static final int DEVICE_FAVORITE_INDEX_ONE = 1;
    public static final String BUNDLE_DEVICE_ID = "BUNDLE_DEVICE_ID";
    public static final String BUNDLE_DISCONNECTED_NAME = "BUNDLE_DISCONNECTED_DEVICE ";
    public static final String TOP_ACTIVITY_NAME = "TOP_ACTIVITY_NAME";
    public static final String EXTRA_MENUBAR_HIGHLIGHT_PACKAGE = "EXTRA_MENUBAR_HIGHLIGHT_PACKAGE";

    /**
     * Integer constants for connecting Projection
     */
    @IntDef({ConnectionState.DISCONNECTED,
            ConnectionState.CONNECTING,
            ConnectionState.CONNECTED,
            ConnectionState.DISCONNECTING})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ConnectionState {
        int INVALID = -1;
        int CONNECTED = BluetoothProfile.STATE_CONNECTED;
        int CONNECTING = BluetoothProfile.STATE_CONNECTING;
        int DISCONNECTED = BluetoothProfile.STATE_DISCONNECTED;
        int DISCONNECTING = BluetoothProfile.STATE_DISCONNECTING;
    }


    @IntDef({PopupType.PROJECTION_START_AND_TRANSFER,
            PopupType.USB_DETACH,
            PopupType.INCOMING_CALL,
            PopupType.PU0047,
            PopupType.VR_CONNECTED,
            PopupType.VR_DISCONNECTED,
            PopupType.PROJECTION_NOT_AVAILABLE,
            PopupType.CALL_ENDED,
            PopupType.DOWNLOADING_PHONEBOOK,
            PopupType.UPDATING_PHONEBOOK,
            PopupType.MAX_CONTACT_LIMIT,
            PopupType.DOWNLOAD_SUCCESS,
            PopupType.CALL_END_NOTIFICATION,
            PopupType.DD_POPUP,
            PopupType.POWER_MODE,
            PopupType.USB_DETACHED_NOTIFICATION,
            PopupType.PROJECTION_SWITCH_NOTIFICATION,
            PopupType.DEVICE_UNAVAILABLE,
            PopupType.FUNCTION_NOT_AVAILABLE,
            PopupType.SHOW_CALL_SCREEN,
            PopupType.CLOSE_CARLIFE_ACTIVITY,
            PopupType.SIRI_NOT_AVAILABLE,
            PopupType.MAX_PAIRED_DEVICE,
            PopupType.ACCEPT_AND_TRANSFER_CALL,
            PopupType.VR_NO_PHONE_CONNECTED,
            PopupType.ACCEPT_MULTLIPHONE_INCOMING_CALL,
            PopupType.TOP_ACTIVITY,
            PopupType.CONFIG_CHANGES,
            PopupType.PU0047_CLOSE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupType {
        int PROJECTION_START_AND_TRANSFER = 0;
        int USB_DETACH = 1;
        int INCOMING_CALL = 2;
        int PU0047 = 4;
        int VR_CONNECTED = 5;
        int PROJECTION_NOT_AVAILABLE = 6;
        int CALL_ENDED = 7;
        int DOWNLOADING_PHONEBOOK = 8;
        int UPDATING_PHONEBOOK = 9;
        int MAX_CONTACT_LIMIT = 10;
        int DOWNLOAD_SUCCESS = 11;
        int CALL_END_NOTIFICATION = 12;
        int TECHNICAL_ERROR = 13;
        int PREVIOUS_CONNECTION_LOST = 14;
        int POWER_MODE = 15;
        int START_PROJECTION_POPUP = 16;
        int VR_DISCONNECTED = 17;
        int DD_POPUP = 18;
        int CLOSE_INCOMING_CALL = 20;
        int USB_DETACHED_NOTIFICATION = 21;
        int PROJECTION_SWITCH_NOTIFICATION = 22;
        int DEVICE_UNAVAILABLE = 23;
        int FUNCTION_NOT_AVAILABLE = 24;
        int SHOW_CALL_SCREEN = 25;
        int CLOSE_CARLIFE_ACTIVITY = 26;
        int SIRI_NOT_AVAILABLE = 27;
        int PROFILE_CONNECTING_STATUS = 28;
        int MAX_PAIRED_DEVICE = 29;
        int ACCEPT_AND_TRANSFER_CALL = 30;
        int VR_NO_PHONE_CONNECTED = 31;
        int ACCEPT_MULTLIPHONE_INCOMING_CALL = 32;
        int TOP_ACTIVITY = 33;
        int CONFIG_CHANGES = 34;
        int PU0047_CLOSE = 35;
    }

    /**
     * Show Hmi request mode.
     */
    @IntDef({ProjectionLastMode.MIRROR_DEFAULT,
            ProjectionLastMode.MIRROR_HOME,
            ProjectionLastMode.MIRROR_NAVI,
            ProjectionLastMode.MIRROR_MEDIA,
            ProjectionLastMode.MIRROR_PHONE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionLastMode {
        int MIRROR_DEFAULT = 0;
        int MIRROR_HOME = 1;
        int MIRROR_NAVI = 2;
        int MIRROR_MEDIA = 3;
        int MIRROR_PHONE = 4;
    }

    @IntDef({AgEventType.BATTERY_LEVEL_CHANGE,
            AgEventType.SIGNAL_STRENGTH_CHANGE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AgEventType {
        int BATTERY_LEVEL_CHANGE = 0;
        int SIGNAL_STRENGTH_CHANGE = 1;
    }

    /**
     * constants for Menu bar support.
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({MenuBarSupport.EXTRA_DND_PROJECTION_STATUS,
            MenuBarSupport.KEY_GLOBAL_DND_STATUS,
            MenuBarSupport.KEY_IS_PROJECTION_ENABLED})
    public @interface MenuBarSupport {
        String EXTRA_DND_PROJECTION_STATUS = "EXTRA DND PROJECTION STATUS";
        String KEY_GLOBAL_DND_STATUS = "global_dnd_status";
        String KEY_IS_PROJECTION_ENABLED = "is_projection_enabled";
    }

    /**
     * Projection Mode Capabilities.
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({Capability.CARPLAY, Capability.ANDROID_AUTO, Capability.IPOD})
    public @interface Capability {
        String CARPLAY = "carplay";
        String IPOD = "usb_ipod";
        String ANDROID_AUTO = "android_auto";
        String CARLIFE = "carlife";
        String WIFI_CARPLAY = "wifi_CP";
        String WIFI_ANDROIDAUTO = "wifi_AA";
        String WIFI_CARLIFE = "wifi_CL";
    }

    public static final String BUNDLE_DEVICE_DATA = "BUNDLE_DEVICE_DATA";
    public static final String BUNDLE_PROFILE_TYPE = "BUNDLE_PROFILE_TYPE";
    public static final String BUNDLE_POPUP_TYPE = "BUNDLE_POPUP_TYPE";
    public static final String BUNDLE_POPUP_IGNORE_A2DP = "BUNDLE_POPUP_IGNORE_A2DP";
    public static final String BUNDLE_CALL_DATA = "BUNDLE_CALL_DATA";
    public static final String BUNDLE_CONNECTION_MANAGER_ID = "BUNDLE_CONNECTION_MANAGER_ID";
    public static final String BUNDLE_DEVICE_NAME = "BUNDLE_DEVICE_NAME";
    public static final String BUNDLE_POPUP_MESSAGE = "BUNDLE_POPUP_MESSAGE";
    public static final String BUNDLE_POPUP_MESSAGE_PROXY = "BUNDLE_POPUP_MESSAGE_PROXY";
    public static final String BUNDLE_CONNECTED_PHONE_NAME = "BUNDLE_CONNECTED_PHONE_NAME";
    public static final String BUNDLE_CONNECTED_PHONE_TYPE = "BUNDLE_CONNECTED_PHONE_TYPE";
    public static final String BUNDLE_CONNECTED_PHONE_ID = "BUNDLE_CONNECTED_PHONE_ID";
    public static final String BUNDLE_LEAST_CONNECTED_DEVICE_NAME = "BUNDLE_LEAST_CONNECTED_DEVICE_NAME";
    public static final String BUNDLE_LEAST_CONNECTED_DEVICE_ID = "BUNDLE_LEAST_CONNECTED_DEVICE_ID";
    public static final String BUNDLE_NEWLY_CONNECTED_DEVICE_ID = "BUNDLE_NEWLY_CONNECTED_DEVICE_ID";
    public static final String BUNDLE_CHECK_IS_WIRED = "BUNDLE_CHECK_IS_WIRED";
    public static final String BUNDLE_POPUP_YES_BUTTON = "BUNDLE_POPUP_YES_BUTTON";
    public static final String BUNDLE_POPUP_NO_BUTTON = "BUNDLE_POPUP_NO_BUTTON";
    public static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";
    public static final String EXTRA_PHONE = "EXTRA_PHONE_SERVICE";
    public static final String EXTRA_POPUP_BUNDLE = "EXTRA_POPUP_BUNDLE";
    public static final String SIRI_XAMPL_COMMAND = "+XAPL=06D3-0002-0000,24";
    public static final String SIRI_APLSIRI_COMMAND = "+APLSIRI?";
    public static final String SIRI_APLSIRI = "+APLSIRI:";
    public static final String SIRI_APLEFM_COMMAND = "+APLEFM=1";
    public static final String SIRI_XAMPL = "+XAPL=";
    public static final String SIRI_AVAILABLE = "+XAPL=iPhone,15";
    public static final String SIRI_AVAILABLE_STATUS = "iPhone";
    public static final String SIRI_ENABLED = "+APLSIRI:1";
    public static final String SIRI_DISABLED = "+APLSIRI:2";
    public static final String SIRI_OK = "OK";
    public static final int IPHONE_SDP = 76;
    public static final String SDP_SEARCH = "sdpSearch";
    public static final String SDP_SEARCH_UUID = "00001200-0000-1000-8000-00805f9b34fb";
    public static final int SIRI_STATUS_TRUE = 1;
    public static final int SIRI_STATUS_FALSE = 0;
    public static final int SIRI_STATUS_NOT_SUPPORTED = 2;
    public static final int SIRI_STATUS_DEFAULT = -1;
    public static final String SIRI_NOT_SUPPORTED = "+APLSIRI:0";
    public static final String PHONE = "PHONE";
    public static final String AUDIO = "AUDIO";
    public static final String PHONEANDAUDIO = "PHONEANDAUDIO";
    public static final String BACK_KEY_ACTION = "BACK_KEY_ACTION";


    /**
     * Variable to hold invalid favorite index
     */
    public static final int DEVICE_FAVORITE_INDEX_INVALID = -1;

    /**
     * Variable to hold favorite index two
     */
    public static final int DEVICE_FAVORITE_INDEX_TWO = 2;

    /**
     * Integer constant to store the pairing status
     */
    public static final int LAST_PAIRING_STATUS_SUCESS = 0;
    public static final int LAST_PAIRING_STATUS_TIMEOUT = 1;
    public static final int LAST_PAIRING_STATUS_FAILED = 2;

    /**
     * Integer constants for PBAP download states.
     */
    @IntDef({PbapDownloadState.PH_BOOK_DOWNLOAD_INVALID,
            PbapDownloadState.PH_BOOK_DOWNLOAD_START,
            PbapDownloadState.PH_BOOK_DOWNLOAD_END,
            PbapDownloadState.MISSED_CALL_DOWNLOAD_START,
            PbapDownloadState.MISSED_CALL_DOWNLOAD_END,
            PbapDownloadState.INCOMING_CALL_DOWNLOAD_START,
            PbapDownloadState.INCOMING_CALL_DOWNLOAD_END,
            PbapDownloadState.OUTGOING_CALL_DOWNLOAD_START,
            PbapDownloadState.OUTGOING_CALL_DOWNLOAD_END})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PbapDownloadState {
        int PH_BOOK_DOWNLOAD_INVALID = -1;
        int PH_BOOK_DOWNLOAD_START = 0xF1;
        int PH_BOOK_DOWNLOAD_END = 0xF2;
        int MISSED_CALL_DOWNLOAD_START = 0xF5;
        int MISSED_CALL_DOWNLOAD_END = 0xF6;
        int INCOMING_CALL_DOWNLOAD_START = 0xF7;
        int INCOMING_CALL_DOWNLOAD_END = 0xF8;
        int OUTGOING_CALL_DOWNLOAD_START = 0xF9;
        int OUTGOING_CALL_DOWNLOAD_END = 0xFA;
    }

    /**
     * Projection switch popup click types
     */
    @IntDef({
            SwitchPopupClickType.CLOSE,
            SwitchPopupClickType.NO,
            SwitchPopupClickType.YES,
            SwitchPopupClickType.OTHER
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SwitchPopupClickType {
        int CLOSE = 1;
        int NO = 2;
        int YES = 3;
        int OTHER = 4;
    }

    /**
     * Constants to represent the E call type
     */
    @IntDef({
            EPhoneCallStatus.STARTED,
            EPhoneCallStatus.TERMINATED,
            EPhoneCallStatus.FAILED,
            EPhoneCallStatus.BLUETOOTH_SUPPRESSION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EPhoneCallStatus {
        int STARTED = 0;
        int TERMINATED = 1;
        int FAILED = 2;
        int BLUETOOTH_SUPPRESSION = 3;
    }

    /**
     * Constants to represent the E call proxi
     */
    @IntDef({
            EcallProxyValue.SOSBUTTON,
            EcallProxyValue.HELP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EcallProxyValue {
        int SOSBUTTON = 0;
        int HELP = 1;
    }

    /**
     * Constants to represent the  E call status.
     */
    @IntDef({
            EPhoneCallType.NO_CALL,
            EPhoneCallType.E_CALL,
            EPhoneCallType.ASSIST_CALL,
            EPhoneCallType.LEGISLATIVE_ON,
            EPhoneCallType.IVA_CALL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EPhoneCallType {
        int NO_CALL = 0;
        int E_CALL = 1;
        int ASSIST_CALL = 2;
        int LEGISLATIVE_ON = 3;
        int IVA_CALL = 4;
    }

    /**
     * Constants to represent the Module Type
     */
    @IntDef({
            ModuleType.VEHICLE,
            ModuleType.SHORTCUT,
            ModuleType.MEDIA,
            ModuleType.APPS,
            ModuleType.MENU_BAR,
            ModuleType.STATUS_BAR,
            ModuleType.PHONE_WIDGET
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ModuleType {
        int VEHICLE = 0;
        int SHORTCUT = 1;
        int MEDIA = 2;
        int APPS = 3;
        int MENU_BAR = 4;
        int STATUS_BAR = 5;
        int PHONE_WIDGET = 6;
    }

    public static final int CONST_MAX_DEVICE_LIST_COUNT_FIFTEEN = 15;
    public static final int CONST_MAX_DEVICE_LIST_COUNT_TWENTY = 20;

    /**
     * Integer constant to indicate maximum running task
     */
    public static final int CONST_MAX_RUNNING_TASK = 1;

    /**
     * Constant contains default string
     */
    public static final String  DEFAULT_STRING= "Default_String";

    /**
     * Constant contains default string
     */
    public static final String  DEFAULT_ECALL_STRING= "Default_Ecall_String";

    /**
     * Empty string constant
     */
    public static final String STRING_EMPTY = "";

    /**
     * Constants to denote whether a CP device is connected as temp or permanent device.
     */
    public static final int DEVICE_TEMP = 2;
    public static final int DEVICE_PERM = 1;

    /**
     * @brief Constructor.
     */
    private DeviceConstants() {
        //Do Nothing
    }
}
