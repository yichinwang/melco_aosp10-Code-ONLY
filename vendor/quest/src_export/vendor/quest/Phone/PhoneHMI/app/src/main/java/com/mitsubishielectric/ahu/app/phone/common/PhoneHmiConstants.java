/**
 * @file       PhoneHmiConstants.java
 * @brief      Class for storing UI constants
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothProfile;
import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.HashMap;

/**
 * The class contains only Ui related constants.
 */
public final class PhoneHmiConstants {


    public static final String TAG = "PhoneHmi";
    public static final int LOAD_SETTINGS_SCREEN = 1;

    public static final String APP_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice";
    public static final String VEHICLE_PACKAGE = "com.mitsubishielectric.ahu.app.vehicle";
    public static final String MEDIA_PACKAGE = "com.mitsubishielectric.ahu.app.media";
    public static final String PHONE_PACKAGE = "com.mitsubishielectric.ahu.app.phone";
    public static final String CLIMATE_PACKAGE = "com.mitsubishielectric.ahu.app.climate";
    public static final String PERSONAL_ACCOUNT_PACKAGE = "com.mitsubishielectric.ahu.app.personalaccount";
    public static final String SOS_PACKAGE = "com.fca.uconnect.sos";
    public static final String ASSIST_PACKAGE = "com.fca.uconnect.assist";
    public static final String LAUNCHER_PACKAGE = "com.mitsubishielectric.ahu.launcher";
    public static final String APPS_PACKAGE = "com.mitsubishielectric.ahu.appdrawer";
    public static final String CAMERA_PACKAGE = "com.mitsubishielectric.ahu.app.normalrvc";
    public static final String BTN_YES = "btn_yes";
    public static final String BTN_NO = "btn_No";
    public static final String BTN_OK = "btn_ok";

    /**
     * IDs used for screen transitions
     */
    public static final int SCREEN_ID_DEFAULT_KEYPAD_TAB = -1;
    public static final int SCREEN_ID_DISCOVERY_PAGE = 0;
    public static final int SCREEN_ID_ADD_DEVICE_PAGE = 1;
    public static final int SCREEN_ID_PAIRING_PROGRESS_PAGE = 2;
    public static final int SCREEN_ID_PAIRING_COMPLETED_PAGE = 3;
    public static final int SCREEN_ID_PAIRING_FAILURE_PAGE = 5;
    public static final int SCREEN_ID_MAKE_PHONE_AS_FAVORITE_PAGE = 6;
    public static final int SCREEN_ID_NO_PHONE_CONNECTED_PAGE = 7;
    public static final int SCREEN_ID_SSP_PAIRING = 8;
    public static final int SCREEN_ID_DOWNLOADING_PROGRESS = 9;
    public static final int SCREEN_ID_CONTACTS_LIST = 10;
    public static final int SCREEN_ID_PBAP_NOT_SUPPORTED = 11;
    public static final int SCREEN_ID_RECENTS_LIST = 12;
    public static final int SCREEN_ID_NO_RECENTS_LIST = 13;
    public static final int SCREEN_ID_DEVICE_SETTINGS_LIST = 14;
    public static final int SCREEN_ID_DISCONNECT_DEVICE = 15;
    public static final int SCREEN_ID_DELETE_DEVICE = 16;
    public static final int SCREEN_ID_DND_PER_DEVICE_SETTINGS_LIST = 17;
    public static final int SCREEN_ID_DND_CUSTOM_MESSAGE_SCREEN_LIST = 18;
    public static final int SCREEN_ID_DOWNLOAD_DATA = 19;
    public static final int SCREEN_ID_DELETE_PHONE_DATA = 20;
    public static final int SCREEN_ID_REPLACE_ONE_FAVORITE = 21;
    public static final int SCREEN_ID_REPLACE_TWO_FAVORITES = 22;
    public static final int SCREEN_ID_REPLACE_ONE_DEVICE = 23;
    public static final int SCREEN_ID_REPLACE_TWO_DEVICES = 24;
    public static final int SCREEN_ID_DECIDE_CONNECTION_TYPE = 25;
    public static final int SCREEN_ID_CONTACT_INFO = 26;
    public static final int SCREEN_ID_PHONE_BOOK_FRAGMENT = 27;
    public static final int SCREEN_ID_RECENTS_BOOK_FRAGMENT = 28;
    public static final int SCREEN_ID_SEARCH_RESULT = 29;
    public static final int SCREEN_ID_SEARCH_IN_PROGRESS = 30;
    public static final int SCREEN_ID_CALL_IN_PROGRESS = 31;
    public static final int SCREEN_ID_CONNECTED_AS_SECOND_PHONE = 32;
    public static final int SCREEN_ID_REPLACE_ONE_DEVICE_WHILE_PAIRING = 33;
    public static final int SCREEN_ID_DEVICE_INQUIRY = 34;
    //CACDF-38326 - Adding new screen ID for Favorite screen
    public static final int SCREEN_ID_FAVORITE_CONTACT_INFO_PAGE = 35;
    public static final int SCREEN_ID_CALL_SCREEN = 36;

    /**
     * Constant values to be used in module
     */
    public static final int CONSTANT_ZERO = 0;
    public static final int CONSTANT_ONE = 1;
    public static final int CONSTANT_TWO = 2;
    public static final int CONSTANT_THREE = 3;
    public static final int CONSTANT_FOUR = 4;
    public static final int CONSTANT_FIVE = 5;
    public static final int CONSTANT_SIX = 6;
    public static final int CONSTANT_SEVEN = 7;
    public static final int CONSTANT_EIGHT = 8;
    public static final int CONSTANT_NINE = 9;
    public static final int CONSTANT_TEN = 10;
    public static final int CONSTANT_ELEVEN = 11;
    public static final int CONSTANT_TWELVE = 12;
    public static final int CONSTANT_THIRTEEN = 13;
    public static final int CONSTANT_FOURTEEN = 14;

    /**
     * Timeout to prevent double tap in device search discovery screen
     */
    public static final int DOUBLE_TAP_TIMEOUT_DEVICE_DISCOVERY_SCREEN = 1500;

    /**
     * IDs used for tab items in the pager view
     */
    public static final int TAB_ID_PHONE_BOOK = 0;
    public static final int TAB_ID_KEYPAD = 2;
    public static final int TAB_ID_RECENTS = 1;
    public static final int TAB_ID_DEVICE = 3;
    public static final int TAB_ID_CALL = 3;
    public static final int TAB_ID_INVALID = -1;

    /**
     * IDs used for tab items in the pager view 8.4
     */
    public static final int TAB_ID_KEYPAD_EPF = 1;
    public static final int TAB_ID_RECENTS_EPF = 2;
    public static final int TAB_ID_FAVORITES_EPF = 3;
    public static final int TAB_ID_CONTACTS_EPF = 4;
    public static final int TAB_ID_CALL_EPF = 0;

    /**
     * IDs used for tab items in the Phone Widget
     */
    public static final int WIDGET_TAB_ID_RECENTS = 0;
    public static final int WIDGET_TAB_ID_FAVORITES = 1;

    /**
     * IDs used for CP Call
     */
    public static final int CP_CALL_INDEX_ZERO = 0;
    public static final int CP_CALL_INDEX_ONE = 1;

    /**
     * IDs used for observers
     */
    public static final int TYPE_PAIRING_STATUS_OBSERVER = 500;
    public static final int TYPE_CALL_STATUS_OBSERVER = 501;
    public static final int TYPE_PROJECTION_STATUS_OBSERVER = 502;

    /**
     * IDs used for service side trigger identification
     */
    public static final int TYPE_PAIRING_STATUS = 1;
    public static final int TYPE_PAIRING_SSP_CODE = 2;
    public static final int TYPE_DEVICE_DATA_STATUS_CHANGE = 3;
    public static final int TYPE_CALL_STATUS = 4;
    public static final int TYPE_CALL_DURATION = 5;
    public static final int TYPE_CALL_MUTE_STATUS = 6;
    public static final int TYPE_CALL_TRANSFER_STATUS = 7;
    public static final int TYPE_PAIRED_DEVICE_LIST_CHANGED = 8;
    public static final int TYPE_GLOBAL_DND_STATUS = 9;
    public static final int TYPE_SERVICE_BIND_STATUS = 10;
    public static final int TYPE_FAVORITE_DEVICE_LIST_CHANGED = 11;
    public static final int TYPE_SORTED_DEVICE_LIST_CHANGED = 12;
    public static final int TYPE_VOICE_RECOGNITION_STATUS_CHANGE = 14;
    public static final int TYPE_MULTI_PHONE_SUPPORT_STATUS = 15;
    public static final int TYPE_CONTACTS_DATA_CHANGED = 16;
    public static final int TYPE_RECENTS_DATA_CHANGED = 17;
    public static final int TYPE_ACTIVE_PHONE_CHANGED = 18;
    public static final int TYPE_PROFILE_CONNECTION_STATUS_CHANGE = 19;
    public static final int TYPE_PROJECTION_USB_ATTACHED = 20;
    public static final int TYPE_PROJECTION_USB_DETACHED = 21;
    public static final int TYPE_SERVICE_FAVORITES_CHANGED = 22;
    public static final int TYPE_SUPPORTED_PROFILES_LIST_CHANGED = 23;
    public static final int TYPE_SEARCH_FINISHED = 24;
    public static final int TYPE_DEVICE_DETAILS_CHANGE = 25;
    public static final int TYPE_DD_STATUS_CHANGE = 26;
    public static final int TYPE_FINISHED_BLUETOOTH_DEVICE_SEARCH = 27;
    public static final int TYPE_KNOB_SCROLL_LEFT = 28;
    public static final int TYPE_KNOB_SCROLL_RIGHT = 29;
    public static final int TYPE_TUNE_KNOB_SCROLL = 30;
    public static final int TYPE_KNOB_BROWSE_ENTER = 31;
    public static final int TYPE_DOWNLOAD_STATE = 32;
    public static final int TYPE_PERSONAL_ACCOUNT_CHANGE = 33;
    public static final int TYPE_ZERO_RECENT_LIST = 34;
    public static final int TYPE_PHONE_EMERGENCY_NUMBER = 35;
    public static final int TYPE_DELETE_DEVICE = 36;
    public static final int TYPE_BT_DEVICE_CAPABILITY_CHANGED = 37;
    public static final int TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED = 38;
    public static final int TYPE_MISSED_CALL_COUNT_CHANGED = 39;
    public static final int TYPE_ON_APP_STOP_STATUS = 40;
    public static final int TYPE_FOUND_BLUETOOTH_DEVICE_SEARCH = 41;
    public static final int TYPE_PROJECTION_SCREEN_SHOWING = 42;
    public static final int TYPE_MISSED_CALL_MESSAGE_STATUS = 43;
    public static final int TYPE_SIRI_STATUS = 44;
    public static final int TYPE_DEVICE_MANAGER_TBM_CALL_STATUS = 45;
    public static final int TYPE_MARKET_STATUS_CHANGE = 46;
    public static final int TYPE_CP_RECENTS_CHANGED = 47;
    public static final int TYPE_CP_FAVORITE_CHANGED = 48;
    public static final int TYPE_SERVICE_REBIND_COMPLETE = 49;
    public static final int TYPE_CL_CONNECTING_SHOWING = 50;
    public static final int TYPE_TOP_ACTIVITY_PACKAGE_NAME = 51;
    public static final int TYPE_BOND_BONDED_STATUS = 52;
    public static final int TYPE_SCREEN_OFF_STATUS_CHANGE = 53;
    public static final int TYPE_CALL_STATUS_APP_RESTART = 54;
    public static final int TYPE_MARKET_TYPE_CHANGED = 55;
    public static final int TYPE_POWER_STATUS_CHANGED = 56;
    public static final int TYPE_HU_NAME = 57;
    public static final int TYPE_MENUBAR_HIGHLIGHT_PACKAGE = 58;
    public static final int TYPE_GLOBAL_DND_UPON_PER_DEVICE = 59;

    /**
     * Constants used for the Identifying the Service
     */
    public static final int SERVICE_BIND_DEVICE_MANAGER = 1;
    public static final int SERVICE_BIND_PHONE = 2;

    /**
     * Constants used for the Driver Distraction States
     */
    public static final int DRIVER_DISTRACTION_STATE_RESTRICTED = PhoneConstants.JudgmentState.RESTRICTED;
    public static final int DRIVER_DISTRACTION_STATE_NOT_RESTRICTED = PhoneConstants.JudgmentState.NOT_RESTRICTED;

    /**
     * Key for indicating index  incoming call for bank scroll .
     */
    public static final int INCOMING_INDEX = 1;

    /**
     * Key for indicating index  outgoing call for bank scroll.
     */
    public static final int OUTGOING_INDEX = 2;

    /**
     * Key for indicating index  missed call for bank scroll.
     */
    public static final int MISSED_INDEX = 3;

    /**
     * Constant string to store name not found exception.
     */
    public static final String NAME_NOT_FOUND_EXCEPTION = "Name not found exception";

    /**
     * Constant string to store hashmap value
     */
    public static final String KEY_IS_PROJECTION_SHOWING = "TYPE_PROJECTION_SCREEN_SHOWING";
    public static final String KEY_IS_CL_CONNECTING_SHOWING = "TYPE_CL_CONNECTING_SHOWING";
    public static final String KEY_TOP_ACTIVITY_PACKAGE_NAME = "TYPE_TOP_ACTIVITY_PACKAGE_NAME";

    public static final String KEYSIRI2 = "KEY_SIRI2";
    public static final String KEY_BOND_BONDED_DEV_ID = "KEY_BOND_BONDED_DEV_ID";
    public static final String KEY_HU_NAME = "KEY_HU_NAME";
    public static final String KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME = "KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME";

    /**
     * Constants contains default country code.
     */
    public static final int DEFAULT_COUNTRY_CODE = 100;

    /**
     * Constants contains default country code source i.e. contact has a + sign
     */
    public static final String FROM_NUMBER_WITH_PLUS_SIGN = "FROM_NUMBER_WITH_PLUS_SIGN";

    /**
     * Constants contains default signal strength
     */
    public static final String  DEFAULT_SIGNAL_STRENGTH = "Default_String";

    /**
     * Variable to store the shortcut edit mode bundle key.
     */
    public static final String EXTRA_EDIT_MODE = "edit_mode";

    /**
     * Variable to store the shortcut external update bundle key.
     */
    public static final String EXTRA_EXTERNAL_UPDATE = "external_update";

    /**
     * Launcher sets this flag to false before updating a shortcut. When the associated provider
     * updates the shortcut, it must set this flag to true. This means that the shortcut has
     * been updated and the launcher can handle it.
     */
    public static final String EXTRA_SHORTCUT_IS_UPDATED = "is_updated";

    /**
     * Delay timer to update Call UI in page swipe
     */
    public static final int DELAY_WIDGET_CALL_UI_UPDATE = 300;

    /**
     * This flag indicates whether a shortcut needs to be recovered. This flag is applicable when
     * user wants to restore deleted shortcut. Depending on this flag, for example, the appearance of a shortcut
     * can be updated.
     */
    public static final String EXTRA_SHORTCUT_RECOVERY_MODE = "recovery_mode";

    /**
     * Key used to represent POWER state
     */
    public static final String KEY_POWER_STATE = "power_state";
    /**
     * Delay timer to update widget UI on swipe
     */
    public static final int DELAY_WIDGET_CALL_UI_UPDATE_ON_SWIPE = 300;

    /**
     * Flag used for hiding the keyboard
     */
    public static final int KEYBOARD_HIDDEN_FLAG = 0;

    /**
     * Constants to denote whether a CP device is connected as temp or permanent device.
     */
    public static final int DEVICE_TEMP = 2;

    /**
     * Value used to differ keyboard view is shown or not
     */
    public static final double KEYBOARD_SHOWN_DIFF_VALUE = 0.25;

    /**
     * Intent bundle key for removing cleared notification.
     */
    public static final String KEY_DELETE_NOTIFICATION_ID = "com.mitsubishielectric.ahu.app.DELETE_NOTIFICATION_ID";

    /**
     * Default size of formatting number for search
     */
    public static final int DEFAULT_SIZE_EIGHT = 8;

    /**
     * Regex string for replacing special characters
     */
    public static final String REGEX_STRING = "[\\D]";

    /**
     * Key for passing status information to Phone from Home
     */
    public static final String KEY_STATUS = "KEY_STATUS";

    /**
     * Variable to store the menubar highlight package bundle key.
     */
    public static final String EXTRA_MENUBAR_HIGHLIGHT_PACKAGE = "EXTRA_MENUBAR_HIGHLIGHT_PACKAGE";

    public static final String ID_BACK_STACK_MULTI_PAGER = "id_back_stack_multi_pager";

    /**
     * Key for storing code value
     */
    public static final String KEY_CODE = "KEY_CODE";

    /**
     * Key for storing voice recognition status
     */
    public static final String KEY_VOICE_RECOGNITION_STATUS = "KEY_VOICE_RECOGNITION_STATUS";

    /**
     * Key for storing tune knob browse enter.
     */
    public static final String KEY_KNOB_BROWSE_ENTER = "KEY_KNOB_BROWSE_ENTER";

    /**
     * Key for storing tune knob scroll left.
     */
    public static final String KEY_KNOB_SCROLL_LEFT = "KEY_KNOB_SCROLL_LEFT";

    /**
     * Key for storing tune knob scroll right.
     */
    public static final String KEY_KNOB_SCROLL_RIGHT = "KEY_KNOB_SCROLL_RIGHT";

    /**
     * Key for storing pairing data.
     */
    public static final String KEY_PAIRING_DATA = "KEY_PAIRING_DATA";
    /**
     * Key for storing show status of "No Phone connected" screen.
     */
    public static final String KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN
            = "KEY_SHOW_STATUS_OF_NO_PHONE_CONNECTED_SCREEN";

    /**
     * Key for storing show status of Go To Device Manager Fragment.
     */
    public static final String KEY_SHOW_STATUS_OF_GO_TO_DEVICE_MANAGER_FRAGMENT
            = "KEY_SHOW_STATUS_OF_GO_TO_DEVICE_MANAGER_FRAGMENT";


    /**
     * Service package name used for binding with PHONE service
     */
    public static final String PHONE_SERVICE_PACKAGE = APP_SERVICE_PACKAGE
            + ".phoneservice";

    /**
     * Service class name used for binding with PHONE
     * service
     */
    public static final String PHONE_SERVICE_CLASS = APP_SERVICE_PACKAGE
            + ".phoneservice.PhoneService";

    /**
     * Service package name used for binding with DEVICE service
     */
    public static final String DEVICE_SERVICE_PACKAGE = APP_SERVICE_PACKAGE
            + ".devicemanagerservice";

    /**
     * Service class name used for binding with DEVICE
     * service
     */
    public static final String DEVICE_SERVICE_CLASS = APP_SERVICE_PACKAGE
            + ".devicemanagerservice.DeviceManagerService";


    /**
     * Actions and constants related to popup
     */
    public static final String ACTION_BUTTON_CLICK_BLUETOOTH_SEARCH = "ACTION_BUTTON_CLICK_BLUETOOTH_SEARCH";
    public static final String ACTION_BUTTON_CLICK_CANCEL = "ACTION_BUTTON_CLICK_CANCEL";
    public static final String ACTION_BUTTON_CLICK_CLOSE_BUTTON_SEARCHING
            = "ACTION_BUTTON_CLICK_CLOSE_BUTTON_SEARCHING";
    public static final String ACTION_BUTTON_CLICK_CLOSE_BUTTON_DEVICE_LIST
            = "ACTION_BUTTON_CLICK_CLOSE_BUTTON_DEVICE_LIST";
    public static final String ACTION_LIST_ITEM_PRESS = "ACTION_LIST_ITEM_PRESS";
    public static final int POPUP_PRIORITY_SEARCH_FOR_BLUETOOTH_DEVICES = 3;
    public static final int POPUP_DISPLAY_TIME_DEFAULT = 0;
    public static final int POPUP_DISPLAY_TIME_DD = 3;
    public static final int POSITION_DISTANCE_FROM_X_AXIS = 70;
    public static final int POSITION_DISTANCE_FROM_Y_AXIS = 100;
    public static final String EXTRA_POSITION = "position";
    public static final String EXTRA_DEVICE_ID = "deviceId";
    public static final String EXTRA_RECEIPT_NO = "receiptId";
    public static final String CONST_METHOD_SETTEXT = "setText";
    public static final String CONST_METHOD_SET_TEXT = CONST_METHOD_SETTEXT;
    public static final String CONST_BLUETOOTH_DEFAULT_NAME = "Bluetooth";
    public static final int REQUEST_CODE_SEARCH_LIST_POPUP = 1;
    public static final int REQUEST_CODE_CANCEL_SHORTCUT_POPUP = 10;
    public static final int REQUEST_CODE_OK_SHORTCUT_POPUP = 11;
    public static final int REQUEST_CODE_CLOSE_SHORTCUT_POPUP = 12;
    public static final int REQUEST_CODE_CLOSE_DDL_POPUP = 13;
    public static final int REQUEST_CODE_OK_DDL_POPUP = 14;


    /**
     * Actions for Widget
     */
    public static final String ACTION_ADD_WIDGET_FAVORITE
            = "ACTION_ADD_WIDGET_FAVORITE";

    /**
     * Actions for Shortcut
     */
    public static final String ACTION_MAKE_A_CALL_SHORTCUT
            = "android.appwidget.action.APPWIDGET_CONFIGURE";
    public static final String ACTION_ON_CLICK_CALL_SHORTCUT
            = "com.mitsubishielectric.ahu.app.phone/runMakeACallShortCut";
    public static final String ACTION_ADD_FAVORITE
            = "ACTION_ADD_FAVORITE";
    public static final String ACTION_SHORTCUT_BUTTON_CLICK_OK
            = "ACTION_SHORTCUT_BUTTON_CLICK_OK";
    public static final String ACTION_SHORTCUT_BUTTON_CLICK_CANCEL
            = "ACTION_SHORTCUT_BUTTON_CLICK_CANCEL";
    public static final String ACTION_SHORTCUT_BUTTON_CLICK_CLOSE
            = "ACTION_SHORTCUT_BUTTON_CLICK_CLOSE";
    /**
     * Constant to measure nanotime
     */
    public static final long INIT_TIME = -1L;
    /**
     * Constant to indicate begin index of custom DND message
     */
    public static final int CUSTOM_DND_MESSAGE_BEGIN_INDEX = 0;

    /**
     * Constant to indicate first letter index of custom DND message
     */
    public static final int CUSTOM_DND_MESSAGE_FIRST_INDEX = 1;

    /**
     * Constant to indicate connected devices one
     */
    public static final int CONST_CONNECTED_DEVICES_ONE = 1;

    /**
     * Constant to indicate display x coordinate position
     */
    public static final int X_POSITION = 0;

    /**
     * Constant to indicate display y coordinate position
     */
    public static final int Y_POSITION = 0;

    /**
     * Actions for DDL popup
     */

    public static final String ACTION_DDL_BUTTON_CLICK_OK
            = "ACTION_DDL_BUTTON_CLICK_OK";

    public static final String ACTION_DDL_BUTTON_CLICK_CLOSE
            = "ACTION_DDL_BUTTON_CLICK_CLOSE";

    /**
     * DDL popup source is search fragment
     */
    public static final String DDL_POPUP_FROM_SEARCH_FRAGMENT
            = "DDL_POPUP_FROM_SEARCH_FRAGMENT";

    /**
     * Key for keeping first list item index
     */
    public static final int INDEX_DO_NOT_DISTURB = 0;

    /**
     * For driver_line background
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Variable to store the status of event triggered from SWC key(Pickup/Phone/VR)
     */
    public static final String BUNDLE_FROM_SWC_KEY_EVENT = "BUNDLE_FROM_SWC_KEY_EVENT";

    /**
     * Variable for holding bundle from media side.
     */
    public static final String EXTRA_MEDIA = "EXTRA_MEDIA";

    /**
     * Variable for holding bundle from widget.
     */
    public static final String EXTRA_WIDGET = "EXTRA_WIDGET";

    /**
     * Variable for handling intent from Secondary popup .
     */
    public static final String EXTRA_SECONDARY_POPUP = "EXTRA_SECONDARY_POPUP";

    /**
     * Variable for holding bundle from No Projection Popup.
     */
    public static final String EXTRA_NO_PROJECTION_DEVICE = "EXTRA_NO_PROJECTION_DEVICE";
    /**
     * Variable for holding bundle from widget.
     */
    public static final String CONST_NOTIFICATION_EXTRA = "CONST_NOTIFICATION_EXTRA";

    /**
     * Variable to represent sub string in missed call notification.
     */
    public static final String CONST_NOTIFICATION_SUB_STRING = "sub";
    /**
     * Variable to represent customAutoDndMsg.
     */
    public static final String CUSTOM_AUTO_DND_MSG = "customAutoDndMsg";

    /**
     * Variable for holding bundle from status bar.
     */
    public static final String EXTRA_STATUS = "EXTRA_STATUS";

    /**
     * Variable for holding bundle from menu bar click.
     */
    public static final String SECONDARY_POPUP_EXTRA = "SECONDARY_POPUP_EXTRA";
    public static final String SECONDARY_POPUP_ACTION
            = "com.mitsubishielectric.ahu.app.phone.ACTION_SECONDARY_POPUP";

    /**
     * Variable for holding bundle from shortcut
     */
    public static final String EXTRA_SHORTCUT = "EXTRA_SHORTCUT";

    /**
     * Variable for holding bundle from vehicle side.
     */
    public static final String EXTRA_VEHICLE = "EXTRA_VEHICLE";

    /**
     * Variable for holding bundle from APPS Device Manager side.
     */
    public static final String EXTRA_APPS_DEVICEMANAGER = "EXTRA_APPS_DEVICEMANAGER";

    /**
     * Variable for holding bundle from Statusbar Device Manager side.
     */
    public static final String EXTRA_STATUS_BAR_DEVICEMANAGER = "EXTRA_STATUS_BAR_DEVICEMANAGER";

    /**
     * Variable for holding back button package from Statusbar Device Manager side.
     */
    public static final String EXTRA_HIGHLIGHTED_APP_PACKAGE = "EXTRA_HIGHLIGHTED_APP_PACKAGE";

    /**
     * Variable for holding bundle from Device Manager from Shortcut widget side.
     */
    public static final String EXTRA_HOME_SHORTCUT_DEVICEMANAGER = "EXTRA_HOME_SHORTCUT_DEVICEMANAGER";

    /**
     * Variable for holding bundle from phone service.
     */
    public static final String EXTRA_PHONE_SERVICE = "EXTRA_PHONE_SERVICE";

    /**
     * Variable for holding bundle from projection no phone popup.
     */
    public static final String EXTRA_PHONE_SERVICE_PU0540_VR_POPUP = "EXTRA_PHONE_SERVICE_PU0540_VR_POPUP";

    /**
     * Variable for holding Tab position from media side.
     */
    public static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";

    public static final String BUNDLE_PROJECTION_PROFILE_TYPE = "BUNDLE_PROJECTION_PROFILE_TYPE";

    /**
     * Key for storing SSP_PAIRING_CANCEL_STATE value
     */
    public static final boolean SSP_PAIRING_CANCEL_STATE = true;

    /**
     * Key for storing call status information
     */
    public static final String KEY_CALL_STATUS_DATA = "KEY_CALL_STATUS_DATA";

    /**
     * Key for storing call duration information
     */
    public static final String KEY_CALL_DURATION_DATA = "KEY_CALL_DURATION_DATA";

    /**
     * Key for storing audio transfer information
     * IDs used for Profile types.
     */
    public static final String KEY_CALL_TRANSFER_DATA = "KEY_CALL_TRANSFER_DATA";

    /**
     * Key for storing global DND status information
     */
    public static final String KEY_GLOBAL_DND_STATUS = "KEY_GLOBAL_DND_STATUS";

    /**
     * Key for storing multi phone support status information
     */
    public static final String KEY_MULTI_PHONE_SUPPORT_STATUS = "KEY_MULTI_PHONE_SUPPORT_STATUS";

    /**
     * Key for storing service bind information
     */
    public static final String KEY_SERVICE_BIND_DATA = "KEY_SERVICE_BIND_DATA";

    /**
     * Key for storing service bind information
     */
    public static final String KEY_SERVICE_UNBIND_DATA = "KEY_SERVICE_UNBIND_DATA";

    /**
     * Key for storing favorite contacts information
     */
    public static final String KEY_FAVORITE_LIST_DATA = "KEY_FAVORITE_LIST_DATA";

    /**
     * Key for storing Driver Distraction status
     */
    public static final String KEY_DD_STATUS = "KEY_DD_STATUS";

    /**
     * Key for storing Driver Distraction type
     */
    public static final String KEY_DD_TYPE = "KEY_DD_TYPE";

    /**
     * Key for storing favorite contacts information
     */
    public static final String KEY_PHONE_WIDGET_DEFAULT_SCREEN = "KEY_PHONE_WIDGET_DEFAULT_SCREEN";

    /**
     * Key for passing shortcut id.
     */
    public static final String KEY_SHORTCUT_ID = "KEY_SHORTCUT_ID";

    /**
     * Key for storing CONNECTION POPUP TYPE
     */
    public static final String CONNECTION_POPUP_TYPE = "POPUP_TYPE";

    /**
     * Constants used to store the device details fragment creation details
     */
    public static final String  DDF_IN_7_POPUP = "DDF_in_7_Popup";
    public static final String  DDF_IN_7_TAB = "DDF_in_7_Tab";
    public static final String  DDF_IN_EPF = "DDF_in_8.4";

    /**
     * Constant to keep 1 sec time value for hidden-ABC-jump mode activation
     */
    public static final int KNOB_CHECK_TIMER = 1000;

    /**
     * Constant to keep the count of knob turns to enter in to hidden-ABC-jump mode
     */
    public static final int KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC = 10;

    /**
     * Constant to keep 1 sec delay for hidden-ABC-jump mode deactivating
     */
    public static final int ABC_MODE_DEACTIVE_TIMER = 1000;

    /**
     * Constant represent the minimum number of main contact items for avail the hiddenABCJump feature
     */
    public static final int DEFAULT_HIDDEN_ABC_JUMP_CONTATCT_ITEMS = 40;

    /**
     * Constant to denote default value 100
     */
    public static final int DEFAULT_VALUE_HUNDRED = 100;

    /**
     * Keys used for Profile types.
     */
    public static final int KEY_HFP_PROFILE = DeviceConstants.PROFILE_HFP;
    public static final int KEY_PBAP_PROFILE = DeviceConstants.PROFILE_PBAP;
    public static final int KEY_MAP_PROFILE = DeviceConstants.PROFILE_MAP;
    public static final int KEY_A2DP_PROFILE = DeviceConstants.PROFILE_A2DP;
    public static final int KEY_AVRCP_PROFILE = DeviceConstants.PROFILE_AVRCP;
    public static final int KEY_ANDROID_AUTO_PROFILE = DeviceConstants.PROFILE_ANDROID_AUTO;
    public static final int KEY_CAR_PLAY_PROFILE = DeviceConstants.PROFILE_CAR_PLAY;
    public static final int KEY_CAR_LIFE_PROFILE = DeviceConstants.PROFILE_CAR_LIFE;
    public static final int KEY_PROJECTION_INVALID = -1;
    public static final String KEY_PROFILE_TYPE = "KEY_PROFILE_TYPE";

    /**
     * Constant indicates maximum list count in a single screen.
     */
    public static final int CONTACT_INFO_LIST_COUNT_TWO = 2;

    /**
     * Constant indicates maximum list count in a single screen.
     */
    public static final int DEVICE_INQUIRY_LIST_COUNT_TWO = 2;

    /**
     * Constant indicates maximum list count in a single screen for 8.4" and 10.1".
     */
    public static final int DEVICE_INQUIRY_LIST_COUNT_THREE = 3;

    /**
     * Constant indicates maximum list count in a single screen for 10.1P".
     */
    public static final int DEVICE_INQUIRY_LIST_COUNT_SIX = 6;

    /**
     * Constant indicates entry points to contactInfo fragment.
     */
    public static final String BUNDLE_ENTRY_TYPE_CONTACTS_ENTRY = "CONTACTS_ENTRY";
    public static final String BUNDLE_ENTRY_TYPE_RECENTS_ENTRY = "RECENTS_ENTRY";
    public static final String BUNDLE_ENTRY_TYPE_WIDGET_ENTRY = "WIDGET_ENTRY";
    public static final String BUNDLE_ENTRY_TYPE_STATUS_ENTRY = "STATUS_ENTRY";
    public static final String BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY = "SHORTCUT_ENTRY";
    public static final String BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY = "FAVORITE_ENTRY";
    public static final String BUNDLE_ENTRY_TYPE_UN_FAVORITE_ENTRY = "UN_FAVORITE_ENTRY";

    /**
     * Bundle notification id constant
     */
    public static final String BUNDLE_NOTIFICATION_ID = "BUNDLE_NOTIFICATION_ID";

    /**
     * Constant key for missed call clear pending intent.
     */
    public static final String ACTION_MISSED_CALLS_CLEAR_ACTION = "MISSED CALL CLEAR ACTION";

    /**
     * Constant indicates call screen types.
     */
    public static final String CALL_SCREEN_WIDGET = "CALL_SCREEN_WIDGET";
    public static final String CALL_SCREEN_PHONE_SINGLE_CALL = "CALL_SCREEN_PHONE_SINGLE_CALL";
    public static final String CALL_SCREEN_PHONE_MULTI_CALL = "CALL_SCREEN_PHONE_MULTI_CALL";
    public static final String CALL_SCREEN_KEYPAD = "CALL_SCREEN_KEYPAD";

    /**
     * Constant indicates bundle keys values to contact info.
     */
    public static final String KEY_BUNDLE_DEVICE_ID = "DEVICE_ID";
    public static final String KEY_BUNDLE_ENTRY_TYPE = "ENTRY_TYPE";
    public static final String KEY_BUNDLE_INDEX_POSITION = "INDEX_POSITION";
    public static final String KEY_SCREEN_ID = "KEY_SCREEN_ID";
    public static final String KEY_BUNDLE_CALL_TYPE = "CALL_TYPE";
    public static final String KEY_SHOW_CALL_TAB_STATUS = "KEY_SHOW_CALL_TAB";

    /**
     * Key for storing call dialling text
     */
    public static final String KEY_CALL_MUTE_DATA = "KEY_CALL_MUTE_DATA";

    /**
     * Key for storing contact list count as zero.
     */
    public static final int NO_CONTACTS_COUNT = 0;

    /**
     * Key for indicating contact id as invalid.
     */
    public static final int NO_CONTACT_ID = -1;

    /**
     * Key for storing connection status details when connection status change event is received
     * from Phoneservice.
     */
    public static final String KEY_DEVICE_DATA = "DEVICE_DATA";

    /**
     * Key for storing connection status details when connection status change event is received
     * from Phoneservice.
     */
    public static final String KEY_FOUND_DEVICE_LIST = "FOUND_DEVICE_LIST";

    /**
     * Key for storing devicedata on changing audio gateway status.
     */
    public static final String KEY_DEVICE_DETAILS = "DEVICE_DETAILS";

    /**
     * Key for storing device details when paired device list change event is received
     * from Phoneservice.
     */
    public static final String KEY_PAIRED_DEVICE_LIST_CHANGED = "PAIRED_DEVICE_LIST_CHANGED";

    /**
     * Key used to indicate Global dnd to be changed upon per device dnd change
     */
    public static final String KEY_GLOBAL_DND_ON_PER_DEVICE_CHANGE = "GLOBAL_DND_ON_PER_DEVICE_CHANGE";

    /**
     * Key is used for storing favorite device list received from service
     */
    public static final String KEY_FAVORITE_DEVICE_LIST = "KEY_FAVORITE_DEVICE_LIST";

    /**
     * Key is used for storing sorted device list received from service
     */
    public static final String KEY_SORTED_DEVICE_LIST = "KEY_SORTED_DEVICE_LIST";

    /**
     * Key is used for storing device id and contacts list size received from service .
     */
    public static final String KEY_CONTACTS_DATA = "KEY_CONTACTS_DATA";

    /**
     * Key is used for storing device id and recents list size received from service .
     */
    public static final String KEY_RECENTS_DATA = "KEY_RECENTS_DATA";

    /**
     * Key is used for notifying missed call notification change from system settings.
     */
    public static final String KEY_MISSED_CALL_STATUS = "KEY_MISSED_CALL_STATUS";

    /**
     * Key is used for notifying missed call notification change from system settings.
     */
    public static final String KEY_MARKET_TYPE = "KEY_MARKET_TYPE";

    /**
     * Key is used for notifying the screen off status.
     */
    public static final String KEY_SCREEN_OFF_STATUS = "KEY_SCREEN_OFF_STATUS";

    /**
     * Key is used for storing device id.
     */
    public static final String KEY_DEVICE_ID = "KEY_DEVICE_ID";

    /**
     * Key for storing least used device status.
     */
    public static final String KEY_DELETED_DEVICE_DETAILS = "KEY_DELETED_DEVICE_DETAILS";

    /**
     * Key used for storing "Add device" button state.
     */
    public static final String KEY_ADD_DEVICE_BUTTON_STATE = "KEY_ADD_DEVICE_BUTTON_STATE";

    /**
     * Key used for storing onAppStop status from DeviceManager.
     */
    public static final String KEY_ON_APP_STOP_STATUS = "KEY_ON_APP_STOP_STATUS";

    /**
     * Key is used for storing download state.
     */
    public static final String KEY_DOWNLOAD_STATE = "KEY_DOWNLOAD_STATE";

    /**
     * Intent indicating DM back button pressed
     */
    public static final String INTENT_DM_BACKBUTTON_PRESSED = "DM_BACKBUTTON_PRESSED";

    /**
     * Key for storing profiles(HFP, PBAP, BTSA and Projection) connection status
     * when profile connection status change event is received from DeviceManagerService.
     */
    public static final String KEY_PROFILE_CONNECTION_STATUS_CHANGED =
            "KEY_PROFILE_CONNECTION_STATUS_CHANGED";

    /**
     * Key is used for storing search related details received from service .
     */
    public static final String KEY_SEARCH_DATA = "KEY_SEARCH_DATA";

    /**
     * Key is used for storing Tbm call status .
     */
    public static final String KEY_E_CALL_DATA = "KEY_E_CALL_DATA";

    /**
     * Set of all characters in keyboard
     */
    public static final String KEYBOARD_CHARACTERS = "0123456789qwertyuiopasdfghjklzxcvbnm@#$%&*()+-!~':?,"
            + "./\"<>|^[]{}¿⊙¤°€¥£¢¡®©_ˊˋ˙﹔÷±=;+×\\•`´";

    /**
     * Key for storing user profile change status information
     */
    public static final String KEY_PERSONAL_ACT_UPDATE_STATUS = "KEY_PERSONAL_ACT_UPDATE_STATUS";

    /**
     * Key for checking profile is connected or not.
     */
    public static final int PROFILE_NOT_CONNECTED = 0;

    public static final int PROFILE_CONNECTED = 2;

    /**
     * Key for checking profile is connected or not.
     */
    public static final int START_POSITION = 0;

    /**
     * Variable for storing the minimum item count to display scrollbar.
     */
    public static final int SCROLL_MIN_ITEM_COUNT = 3;

    /**
     * Variable for storing the minimum item count of 8.4/10.1L to display scrollbar.
     */
    public static final int SCROLL_MIN_ITEM_COUNT_EIGHT_POINT_FOUR = 5;

    /**
     * Variable for storing the minimum item count to display scrollbar in 10.1P.
     */
    public static final int SCROLL_MIN_ITEM_COUNT_TEN_POINT_P = 7;

    /**
     * Key for checking invalid position in list.
     */
    public static final int INVALID_POSITION = -1;

    /**
     * Variable for holding call termination timeout value in millisecond.
     */
    public static final int CALL_TERMINATION_TIMEOUT = PhoneConstants.CALL_TERMINATION_TIMEOUT;

    /**
     * Variable for holding incoming call transfer timeout value in millisecond.
     */
    public static final int INCOMING_CALL_TRANSFER_TIMEOUT = 1000;

    /**
     * Variable for holding end call transfer timeout value in millisecond.
     */
    public static final int CALL_END_TRANSFER_TIMEOUT = 800;

    /**
     * Variable for holding call transfer timeout value in millisecond.
     */
    public static final int CALL_TRANSFER_TIMEOUT = 900;

    /**
     * Variable for holding call transfer timeout value in millisecond.
     */
    public static final int KEYPAD_CALL_TRANSFER_TIMEOUT = 300;

    /**
     * Variable for holding resume operations timeout value in millisecond.
     */
    public static final int RESUME_HANDLER_TIMEOUT = 300;

    /**
     * Variable for holding fragment delay timeout value in millisecond.
     */
    public static final int FRAGMENT_DELAY_HANDLER_TIMEOUT = 100;

    /**
     * Variable for holding fragment delay timeout value in millisecond.
     */
    public static final int LOAD_TAB_DELAY_HANDLER_TIMEOUT = 500;

    /**
     * Variable for holding resume operations timeout value in millisecond.
     */
    public static final int PF_RESUME_HANDLER_TIMEOUT = 1;

    /**
     * Variable for holding resume operations timeout value in millisecond.
     */
    public static final int RESUME_HANDLER_PBAP_TIMEOUT = 1000;

    /**
     * Variable for holding pairing progress timeout value in millisecond.
     */
    public static final int PAIRING_PROGRESS_TIMEOUT = 10000;

    /**
     * Variable for holding endless pairing timeout value in millisecond.
     */
    public static final int ENDLESS_PAIRING_TIMEOUT = 50000;

    /**
     * Variable for holding endless pairing timeout value in millisecond.
     */
    public static final int CONVERT_TO_MILLISECONDS = 1000000;

    /**
     * Variable for holding widget on resume timeout value in millisecond.
     */
    public static final int PFWF_ON_RESUME_TIMEOUT = 400;

    /**
     * Variable for holding on start timeout value in millisecond.
     */
    public static final int PHONE_ON_START_TIMEOUT = 500;

    /**
     * Variable for holding maximum character limit of DND custom message.
     */
    public static final int DND_CUSTOM_MESSAGE_TEXT_LIMIT = 160;

    /**
     * Variable for DND custom message empty.
     */
    public static final int DND_CUSTOM_MESSAGE_EMPTY = 0;

    /**
     * Variable for DND custom message hide flag empty.
     */
    public static final int DND_CUSTOM_MESSAGE_HIDE_FLAG_EMPTY = 0;

    /**
     * Variable for DND custom message delete character.
     */
    public static final int DND_CUSTOM_MESSAGE_DELETE_CHARACTER = 1;

    /**
     * Variable for holding multi call termination timeout value in millisecond.
     */
    public static final int MULTI_CALL_TERMINATION_TIMEOUT = 1000;

    /**
     * Variable for single call count.
     */
    public static final int CALL_COUNT_SINGLE = 1;

    /**
     * Variable for multi call count.
     */
    public static final int CALL_COUNT_MULTI = 2;

    /**
     * Variable for call count empty.
     */
    public static final int CALL_COUNT_EMPTY = 0;

    /**
     * Variable for storing connected device count zero.
     */
    public static final int CONNECTED_DEVICE_COUNT_ZERO = 0;

    /**
     * Variable for storing connected device count one.
     */
    public static final int CONNECTED_DEVICE_COUNT_ONE = 1;

    /**
     * Variable for storing connected device count two.
     */
    public static final int CONNECTED_DEVICE_COUNT_TWO = 2;

    /**
     * Variable for storing connected device count three.
     */
    public static final int CONNECTED_DEVICE_COUNT_THREE = 3;

    /**
     * Variable for storing connected device one.
     */
    public static final int CONNECTED_DEVICE_ONE = 1;

    /**
     * Variable for storing connected device two.
     */
    public static final int CONNECTED_DEVICE_TWO = 2;

    /**
     * Variable for storing keypad backspace press time max value.
     */
    public static final int KEYPAD_TIMER_MAX = 9999999;

    /**
     * Variable for storing keypad backspace press delete time interval.
     */
    public static final int KEYPAD_TIMER_INTERVAL = 200;

    /**
     * Variable for storing keypad backspace press delete time delay.
     */
    public static final int KEYPAD_TIMER_DELAY = 500;

    /**
     * Variable for storing click event time delay in menu bar.
     */
    public static final int MENU_BAR_CLICK_TIMER_DELAY = 150;

    /**
     * Default device index
     */
    public static final int DEFAULT_DEVICE_INDEX = 0;

    /**
     * Device index zero
     */
    public static final int DEVICE_INDEX_ZERO = 0;

    /**
     * Device index one
     */
    public static final int DEVICE_INDEX_ONE = 1;

    /**
     * Variable for storing call duration hour conversion value.
     */
    public static final int CALL_TIME_HOUR = 24;

    /**
     * Variable for storing call duration minute conversion value.
     */
    public static final int CALL_TIME_MINUTE = 60;

    /**
     * Variable for storing call duration second conversion value.
     */
    public static final int CALL_TIME_SECOND = 60;

    /**
     * Key for storing call duration formatting for the 1st minute
     */
    public static final String CALL_DURATION_FIRST_MINUTE_FORMATTER = "%02d:%02d";

    /**
     * Key for storing call duration formatting from 2nd minute
     */
    public static final String CALL_DURATION_NORMAL_MINUTE_FORMATTER = "%d:%02d";

    /**
     * Key for storing call duration formatting hours
     */
    public static final String CALL_DURATION_HOUR_FORMATTER = "%d:%02d:%02d";

    /**
     * Constant indicates list default position.
     */
    public static final int LIST_DEFAULT_POS = -1;

    /**
     * Variable to store span count
     */
    public static final int SPAN_COUNT = 2;


    /**
     * Variable to store span count
     */
    public static final int SPAN_COUNT_25_25 = 3;

    /**
     * Default index zero
     */
    public static final int DEFAULT_INDEX_ZERO = 0;

    /**
     * Default index one
     */
    public static final int DEFAULT_INDEX_ONE = 1;

    /**
     * Default index two
     */
    public static final int DEFAULT_INDEX_TWO = 2;

    /**
     * Default index three
     */
    public static final int DEFAULT_INDEX_THREE = 3;

    /**
     * Default index two
     */
    public static final double DEFAULT_FLOAT_TWO = 2;

    /**
     * Default index seven
     */
    public static final int DEFAULT_DAYS_SEVEN = 7;

    /**
     * Default custom keypad index zero
     */
    public static final int DND_CUSTOM_KEYPAD_INDEX_ZERO = 0;

    /**
     * Default custom switch index two
     */
    public static final double CUSTOM_SWITCH_INDEX_TWO = 2;

    /**
     * Constant indicates no devices.
     */
    public static final int NO_DEVICES = 0;

    /**
     * Constant indicates invalid type
     */
    public static final int INVALID_TYPE = -1;

    /**
     * Constant indicates invalid enable status.
     */
    public static final boolean INVALID_ENABLED_STATUS = false;

    /**
     * Constant indicates maximum number of contact numbers.
     *
     */
    public static final int MAX_CONTACT_NUM = 6;

    /**
     * SSP pairing pass code length
     */
    public static final int SSP_PASS_CODE_LENGTH = 6;

    /**
     * Variable for default profile id.
     */
    public static final String DEFAULT_PROFILE_ID = "123456";

    /**
     *  Variable to hold the priority in status bar.
     */
    public static final int PRIORITY = 1000;

    /**
     * Constant indicates maximum number of favorite contacts.
     */
    public static final int MAX_FAV_CONTACTS = 15;

    /**
     * Constant indicates default item count.
     *
     */
    public static final int DEFAULT_LIST_ITEM_COUNT = 5;

    /**
     * Key for storing maximum favorite/recent shown in phone widget .
     */
    public static final int MAX_WIDGET_ITEM_COUNT = 3;

    /**
     * Key for storing maximum favorite/recent shown in phone widget .
     */
    public static final int MAX_WIDGET_ITEM_COUNT_WL = 6;

    /**
     * Key for storing maximum favorite/recent shown in phone widget .
     */
    public static final int MAX_WIDGET_ITEM_COUNT_BEV = 4;

    /**
     * Invalid receipt
     */
    public static final int INVALID_RECEIPT = -1;

    /**
     * Variable to store default drag flag.
     */
    public static final int DEFAULT_DRAG_FLAG = 0;

    /**
     * Constant for request code one.
     */
    public static final int REQ_CODE_ONE = 1;

    /**
     * Integer constant for representing status bar theme default.
     */
    public static final int THEME_DEFAULT  = 100;
    /**
     * Integer constant for representing status bar theme opaque.
     */
    public static final int THEME_OPAQUE = 101;
    /**
     * Integer constant for representing status bar theme transparent.
     */
    public static final int THEME_TRANSPARENT = 102;

    /**
     * Intent request code
     */
    public static final int INTENT_REQ_CODE = 1;

    /**
     * String constant to refer strings related to accessing drawables.
     */
    public static final String HMI_COMMON_RESOURCES = "hmi.common.resources";
    public static final String DRAWABLE = "drawable";

    /**
     * key to store favorite count as one.
     */
    public static final int FAVORITE_LIST_COUNT_ONE = 1;
    public static final int FAVOURITE_DEVICE_ONE = 1;
    public static final int FAVOURITE_DEVICE_TWO = 2;

    /**
     * Constants to represents Emergency and towing assistance.
     */
    public static final String KEY_EMERGENCY_AND_TOW = "emergency and towing";
    public static final int TOWING_ITEM_DEVIATION = 1;
    public static final int DEFAULT_LIST_COUNT_ONE = 1;
    public static final int TOWING_POPUP_XVALUE = 350;
    public static final int TOWING_POPUP_YVALUE = 295;

    /**
     * Key to store time delay 5 seconds
     */
    public static final long TIME_DELAY_FIVE_SECONDS = 5000;

    /**
     * Key to store time delay 3 seconds
     */
    public static final long TIME_DELAY_THREE_SECONDS = 3000;

    /**
     * Key to store time delay 2 seconds
     */
    public static final long TIME_DELAY_TWO_SECONDS = 2000;

    /**
     * Key to store time delay 30 seconds
     */
    public static final long TIME_DELAY_THIRTY_SECONDS = 30000;


    /**
     * Key to store time delay 400 milli seconds
     */
    public static final long TIME_DELAY_FOUR_HUNDRED_MILLI_SECONDS = 400;

    /**
     * Variable to store content description of favorite icon in multi call.
     */
    public static final CharSequence PHONE_MULTI_CALL_FAVORITE_ICON_DESCRIPTION =
            "Favorite icon in multi call screen";
    public static final int ONSTATE_CHANGED_ARRAY_SIZE = 3;
    public static final int FIRST_INDEX = 1;
    public static final String SSP_PAIRING_COLUMN = ": ";
    public static final String NEW_LINE = " \n";
    public static final int STRING_MAX_LENGTH = 26;
    public static final String STRING_CONCAT_SYMBOL = "...";
    public static final int STRING_DELETE_DEVICE_MAX_LENGTH = 26;
    public static final int DEVICE_NAME_MAX_LENGTH = 15;
    public static final int MULTI_CONNECTED_DEVICE_NAME_MAX_LENGTH_EIGHT_POINT_FOUR = 6;
    public static final int MULTI_CONNECTED_DEVICE_NAME_MAX_LENGTH_TEN_POINT_ONE = 10;
    public static final int SINGLE_CONNECTED_DEVICE_NAME_MAX_LENGTH_EIGHT_POINT_FOUR = 10;
    public static final int SINGLE_CONNECTED_DEVICE_NAME_MAX_LENGTH_TEN_POINT_ONE = 20;
    public static final int CONTACT_NAME_MAX_LENGTH = 10;
    public static final int DEVICE_NAME_CALL_SCREEN_MAX_LENGTH = 10;

    /**
     * Constant to denotes number digits.
     */
    public static final int CONST_NUMBER_ZERO = 0;
    public static final int CONST_NUMBER_ONE = 1;
    public static final int CONST_NUMBER_TWO = 2;

    /**
     * Variable to store time delay of 100 secs.
     */
    public static final long CONTACT_INFO_DIALOG_DISMISS_HANDLER_TIMEOUT = 100;

    /**
     * Constant indicates default item count in phonebook.
     */
    public static final int DEFAULT_PHONE_BOOK_LIST_ITEM_COUNT = 4;


    /**
     * Constant to hold mic mute active value
     */
    public static final int MIC_MUTE_ACTIVE = 1;

    /**
     * String constant to indicate concat symbol
     */
    public static final String CONCAT_DEVICE_ID_CONTACT_NUMBER = "$";

    /**
     * String constant to indicate concat symbol
     */
    public static final String CONCAT_DEVICE_ID_PROFILEID = "$";
    public static final String NO_PHONE_CONNECTED_POPUP = "NO_PHONE_CONNECTED_POPUP";
    public static final String KEY_BUNDLE_PROJECTION_TYPE = "KEY_BUNDLE_PROJECTION_TYPE";
    public static final String KEY_BUNDLE_ECALL_TYPE = "KEY_BUNDLE_ECALL_TYPE";
    public static final int PROJECTION_SWITCH_NOTIFICATION_PRIORITY = 4;
    public static final String INVALID_PROFILE = "INVALID_PROFILE";
    public static final String CARPLAY = "carplay";
    public static final String ANDROID_AUTO = "android_auto";
    public static final String CARLIFE = "carlife";
    public static final int SIRI_AVAILABLE = 1;
    public static final int SIRI_DEFAULT = -1;

    /**
     * Constant tag for displaying device manager fragment
     */
    public static final String CONST_DEVICE_MANAGER_FRAGMENT_TAG = "tag_device_manager_fragent";

    /**
     * Carlife profile
     */
    public static final String PROFILE_CARLIFE = "CAR_LIFE";

    /**
     * Constants to denote supported Wifi modes.
     */
    public static final int WIRELESS_CP_SUPPORTED_WIFI_MODES_1 = 8;

    /*Integer constant represents static contacts count**/
    public static final int MAX_CONTACT_COUNT_IN_INFO_SCREEN = 2;

    /**
     * Constants to denote phone widgets.
     */
    public static final String PHONE_WIDGET_FAVORITES = "phone_favorites";
    public static final String PHONE_WIDGET_RECENTS = "phone_recents";


    public static final long ON_RESUME_DELAY = 500;

    public static final int TRUE = 1;
    public static final int FALSE = 0;

    /**
     * Duration zero value
     */
    public static final long DURATION_ZERO = 0;

    /**
     * Constant indicates start service.
     */
    public static final String INTENT_START_SERVICE = "SERVICE_BINDING_START_REQUEST";

    /**
     * String for default profile name
     */
    public static final String DEFAULT_PROFILE_NAME = "<ProfileName>";
    /**
     * Default device name
     */
    public static final String DEFAULT_DEVICE_NAME = "<DeviceName>";

    /**
     * Integer constants to store popup type
     */
    public static final int POPUP_PU0065 = 200;
    public static final int POPUP_PU0540 = 201;

    /**
     * Constant to check whether clicked from shortcut extra in Bundle.
     */
    public static final String FROM_SHORTCUT = "from_shortcut";

    /**
     * Constant to denote full screen popup height
     * Pairing popup types.
     */
    @IntDef({PairingPopupType.TYPE_DEVICE_DISCOVERY,
            PairingPopupType.TYPE_SSP_PAIRING,
            PairingPopupType.TYPE_PAIRING_PROGRESS,
            PairingPopupType.TYPE_DECIDE_CONNECTION,
            PairingPopupType.TYPE_MAKE_PHONE_FAVORITE,
            PairingPopupType.TYPE_PAIRING_FAILURE,
            PairingPopupType.TYPE_REPLACE_FAVORITE,
            PairingPopupType.TYPE_PAIRING_COMPLETE,
            PairingPopupType.TYPE_REPLACE_CONNECTED_DEVICE,
            PairingPopupType.TYPE_CONNECTED_AS_SECOND_PHONE,
            PairingPopupType.TYPE_DELETE_DEVICE,
            PairingPopupType.TYPE_DISCONNECT_DEVICE})

    @Retention(RetentionPolicy.SOURCE)
    public @interface PairingPopupType {
        int TYPE_DEVICE_DISCOVERY = 1;
        int TYPE_SSP_PAIRING = 2;
        int TYPE_PAIRING_PROGRESS = 3;
        int TYPE_DECIDE_CONNECTION = 4;
        int TYPE_MAKE_PHONE_FAVORITE = 5;
        int TYPE_PAIRING_FAILURE = 6;
        int TYPE_REPLACE_FAVORITE = 7;
        int TYPE_PAIRING_COMPLETE = 8;
        int TYPE_REPLACE_CONNECTED_DEVICE = 9;
        int TYPE_CONNECTED_AS_SECOND_PHONE = 10;
        int TYPE_DELETE_DEVICE = 11;
        int TYPE_DISCONNECT_DEVICE = 12;
        int TYPE_DEVICE_MANAGER_INFO = 13;
    }

    /**
     * @brief Float constants to denote alpha value for graying out views
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AlphaValue {
        float ACTIVE = 1F;
        float GRAYED_OUT = 0.4F;
    }

    /**
     * Constants related to connection error popup.
     */
    public static final int CONNECTION_ERROR_POPUP_PRIORITY = 3;
    public static final int CONNECTION_ERROR_POPUP_TIME_OUT = 0;

    /**
     * Constants related to connection lost popup.
     */
    public static final int CONNECTION_LOST_POPUP_TIME_OUT = 3;
    public static final int ARRAY_SIZE_THREE = 3;
    public static final int DEFAULT_FIRST_INDEX = 1;

    /**
     * Index of call list.
     */
    public static final int POPUP_HEIGHT = 500;

    /**
     * Constant to denote full screen popup width
     */
    public static final int POPUP_WIDTH = 1500;

    /**
     * Constants to denote full size popup width covering full display
     */
    public static final int POPUP_WIDTH_FULL = 0;

    /**
     * Constants to denote full size popup height covering full display
     */
    public static final int POPUP_HEIGHT_FULL = 250;

    /**
     * Constants to denote full size popup height covering full display
     */
    public static final int FOR_LOOP_INITIAL_VALUE = 0;

    /**
     * Constants to denote ascii count
     */
    public static final int ASCII_CODE_COUNT = 256;

    /**
     * Constants to pending intent id
     */
    public static final int PENDING_INTENT_ID = 0;

    /**
     * Contant of default value zero
     */
    public static final int DEFAULT_ZERO = 0;

    /**
     * Constant of default value one
     */
    public static final int DEFAULT_ONE = 1;

    /**
     * Constant representing invalid value
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Value used to add call status to status bar
     */
    public static final int CALL_STATUS_VALUE = 8001;

    /**
     * Value used to add Siri status to status bar
     */
    public static final int SIRI_STATUS_VALUE = 8002;

    /**
     * Intent tag to invoke voice recognition.
     */
    public static final String ACTION_VOICE_RECOGNITION_LOCAL = "com.mitsubishielectric.ahu.app.phone.voice";

    @IntDef({DeviceListCountIndices.DEVICELIST_COUNT_ZERO,
            DeviceListCountIndices.DEVICELIST_COUNT_ONE,
            DeviceListCountIndices.DEVICELIST_PADDING_TOP_VISIBLE,
            DeviceListCountIndices.DEVICELIST_PADDING_TOP_INVISIBLE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceListCountIndices {
        int DEVICELIST_COUNT_ZERO = 0;
        int DEVICELIST_COUNT_ONE = 1;
        int DEVICELIST_PADDING_TOP_VISIBLE = 18;
        int DEVICELIST_PADDING_TOP_INVISIBLE = 37;
    }

    /**
     * Index of call list.
     */
    @IntDef({CallListIndices.CALLLIST_INDEX_ZERO,
            CallListIndices.CALLLIST_INDEX_ONE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallListIndices {
        int CALLLIST_INDEX_ZERO = 0;
        int CALLLIST_INDEX_ONE = 1;
    }
    /**
     * Regex format to replace whitespace,brackets and hyphen in phonenumber.
     */
    public static final String REGX_SPECIAL_CHARACTERS = "[-() ]";

    /**
     * Regex to match  whitespace,brackets,plus,hyphen and numbers in phonenumber.
     */
    public static final String REGX_VALID_PHONE_NUMBER = "[- +()0-9]+";

    /**
     * Index of ECall Type.
     */
    @IntDef({EmergencyCallType.E_CALL,
            EmergencyCallType.ASSIST_CALL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EmergencyCallType {
        int E_CALL = 0;
        int ASSIST_CALL = 1;
    }

    /**
     * Key to store symbol colon that displayed in call status duration
     */
    public static final String STRING_SPECIAL_SYMBOL_COLON = ":";
    /**
     * Constant indicates empty contact name.
     */
    public static final String EMPTY_CONTACT_NAME = "";

    /**
     * String constant to show the regex format for whitespace between strings.
     */
    public static final String REGEX_FORMAT_FOR_WHITESPACE = "\\s+";

    /**
     * String constant to show the replacement format for whitespace between strings.
     */
    public static final String REPLACEMENT_FORMAT_FOR_WHITESPACE = "";

    /**
     * SRegex to remove replace special characters
     */
    public static final String REGX_TO_REPLACE_SPECIAL_CHARACTERS = "[-+()# ]";


    /**
     * Constant indicates empty name of list item.
     */
    public static final String EMPTY_LIST_ITEM_NAME = "";
    /**
     * Key for storing zero value
     */
    public static final String SSP_ZERO_VALUE = "0";
    /**
     * String constants to indicate characters and pattern values
     */
    public static final String OPEN_BRACES = " (";
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String CHINESE_DATE_PATTERN = "M月d日";
    public static final String CHINESE_DATE_WITH_YEAR_PATTERN = "M月d日, yyyy";
    public static final String KOREAN_DATE_PATTERN = "M월d일";
    public static final String KOREAN_DATE_WITH_YEAR_PATTERN = "yyyy, M월d일";
    public static final String MONTH_PATTERN = "MMMM";
    public static final String TIME_PATTERN = "HH:mm";
    public static final String CLOSE_BRACES = ")";
    public static final String SINGLE_SPACE = " ";
    public static final String SINGLE_HYPHEN = "-";
    public static final String COMMA = ",";
    public static final String COLON = ":";
    public static final String PRECEDING_ZERO = "0";
    public static final String SLASH_SYMBOL = "/";
    public static final String PLUS_SYMBOL = "+";
    public static final String LANGUAGE_CHINESE = "zh";
    public static final String LANGUAGE_KOREAN = "ko";

    /**
     * Constant indicates reset tab.
     *
     */
    public static final int RESET_TAB_INDEX = 0;

    /**
     * Constant indicates audio disconnected state.
     *
     */
    public static final int STATE_AUDIO_DISCONNECTED = 0;

    /**
     * Constant indicates audio connected state.
     *
     */
    public static final int STATE_AUDIO_CONNECTED = 2;

    /**
     * Constant indicates audio connected state.
     *
     */
    public static final int STATE_AUDIO_CONNECTING = 1;



    /**
     * Constant indicates audio invalid state.
     */
    public static final int STATE_AUDIO_INVALID = -1;

    /**
     * IDs used for function icon types.
     */
    public static final int FUNCTION_PHONE = DeviceConstants.PROFILE_HFP;
    public static final int FUNCTION_MEDIA = DeviceConstants.PROFILE_A2DP;
    public static final int FUNCTION_PROJECTION = 2;

    /**
     * IDs used for function icon states.
     */
    public static final int FUNCTION_DISABLED = -1;
    public static final int FUNCTION_AVAILABLE = 0;
    public static final int FUNCTION_ACTIVE = 2;
    public static final int FUNCTION_CHARGING = 4;
    public static final int FUNCTION_DND_MODE = 5;

    /**
     * Constant indicates function state connect
     */
    public static final int FUNCTION_STATE_CONNECT = BluetoothProfile.STATE_CONNECTED;

    /**
     * Constant indicates function state disconnect
     */
    public static final int FUNCTION_STATE_DISCONNECT = BluetoothProfile.STATE_DISCONNECTED;

    /**
     * Constant indicates function state connecting
     */
    public static final int FUNCTION_STATE_CONNECTING = BluetoothProfile.STATE_CONNECTING;

    /**
     * Constant indicates function state disconnecting
     */
    public static final int FUNCTION_STATE_DISCONNECTING = BluetoothProfile.STATE_DISCONNECTING;

    /**
     * Integer constants for device settings.
     */
    public static final int DEVICE_TYPE_ONE_TOGGLE = 1;
    public static final int DEVICE_TYPE_TWO_TOGGLE = 2;
    public static final int DEVICE_TYPE_ARROW = 3;
    public static final int DEVICE_TYPE_EMPTY = 0;
    public static final int DEVICE_CONST_MINUS_ONE = -1;
    public static final int DEVICE_CONST_ZERO = 0;
    public static final int DEVICE_LIST_PADDING = 0;

    /**
     * Integer constants for device list.
     */
    public static final int DEVICE_LIST_TYPE_PAIRED_DEVICE = 0;
    public static final int DEVICE_LIST_TYPE_ONE_SWITCH = 1;
    public static final int DEVICE_LIST_TYPE_FAVORITE_DEVICE = 2;

    /**
     * Boolean constants for device connection status.
     */
    public static final boolean DEVICE_DISCONNECT = false;
    public static final boolean DEVICE_CONNECT = true;

    /**
     * Integer constants for Market Type.
     */
    public static final int DEFAULT_MARKET_TYPE = 2;
    public static final int MARKET_TYPE_NAFTA = 0;
    public static final int MARKET_TYPE_EMEA = 1;
    public static final int MARKET_TYPE_LATAM = 2;
    public static final int MARKET_TYPE_APAC = 3;

    /**
     * Integer constant to check the range of digits in contact number.
     */
    public static final int MIN_DIGIT = 10;
    /**
     * Integer constant to check the range of digits in contact number.
     */
    public static final int DIGIT_SEVEN = 7;
    /**
     * Integer constants for list item types.
     */
    public static final int ITEM_WITH_ONE_CHECKBOX = 0;
    public static final int ITEM_WITH_TWO_CHECKBOX = 1;
    public static final int ITEM_WITH_THREE_CHECKBOX = 2;
    public static final int ITEM_WITH_ARROW = 3;
    /**
     * Integer constants represents static list count.
     */
    public static final int DEVICE_LIST_COUNT_TWO = 2;
    public static final int DEVICE_LIST_COUNT_THREE = 3;
    public static final int DEVICE_LIST_COUNT_FOUR = 4;
    /**
     * Constant for Personal Account values
     */
    public static final String PERSONAL_ACT_URL_CONTENT = "content://";
    public static final String PERSONAL_ACT_URL_SLASH = "/";
    public static final String PERSONAL_ACT_KEY_FOR_LAST_MODE_DATA = "PHONE_LAST_MODE_DATA";
    public static final int PERSONAL_ACT_INVALID_RESULT_INDEX = -1;
    /**
     * Integer constant for signal status.
     */
    public static final int SIGNAL_STATUS = 1;
    /**
     * Key for storing deviceData.
     */
    public static final String KEY_BUNDLE_DEVICE_DATA = "deviceData";
    public static final String KEY_BUNDLE_ACTIVE_DATA = "activeData";
    public static final String KEY_MISSED_COUNT = "missedCallCount";
    /**
     * Integer constant for storing count as 100.
     */
    public static final int MAX_FETCH_COUNT = 100;
    /**
     * Double constant to calculate the 3/4 of the cached contacts
     */
    public static final double CACHEING_FRACTION = .75;
    /**
     * Key for storing pairing data.
     */
    public static final String KEY_DDSERVICE_DATA = "KEY_DDSERVICE_DATA";
    /**
     * String constant for empty string.
     */
    public static final String STRING_EMPTY = "";
    /**
     * Integer constant for list size zero.
     */
    public static final int LIST_SIZE_ZERO = 0;
    /**
     * Integer constant for list size six.
     */
    public static final int LIST_SIZE_SIX = 6;
    /**
     * Integer constant for representing one minute.
     */
    public static final int ONE_MINUTE = 1;
    /**
     * Integer constant for representing sixty minute.
     */
    public static final int SIXTY_MINUTE = 60;
    /**
     * Integer constant for representing twelve hours.
     */
    public static final int TWELVE_HOURS = 12;
    /**
     * Integer constant for representing time difference as ten.
     */
    public static final int TIME_DIFF_TEN = 10;
    /**
     * Integer constant for representing zero milliseconds.
     */
    public static final int ZERO_MILLI_SECONDS = 0;
    /**
     * Integer constant for representing sixty thousand milliseconds.
     */
    public static final int SIXTY_THOUSAND_MILLI_SECONDS = 60000;
    /**
     * String constant for storing contact image url path.
     */
    public static final String CONTACT_IMAGE_URL_PATH = "content://";
    /**
     * Key for storing state of devices button in Phone widget.
     */
    public static final String KEY_WIDGET_DEVICE_ACTIVE = "KEY_WIDGET_DEVICE_ACTIVE";
    /**
     * Intent tag to invoke phone.
     */
    public static final String TAG_PHONE_INTENT_ACTION = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Action to start service.
     */
    public static final String TAG_SERVICE_START_REQUEST = "SERVICE_BINDING_REQUEST";

    /**
     * Intent tag to invoke BTSA source switch in media.
     */
    public static final String TAG_MEDIA_SOURCE_SWITCH_INTENT_ACTION
            = "com.mitsubishielectric.ahu.appservice.mediaservice.shortcutSourceSwitch";

    /**
     * Constant key for close button in popup.
     */
    public static final String KEY_POPUP_BUTTON_CLOSE = "btn_close";

    /**
     * Constant key for YES button in popup.
     */
    public static final String KEY_POPUP_BUTTON_YES = "btn_yes";

    /**
     * Constant key for NO button in popup.
     */
    public static final String KEY_POPUP_BUTTON_NO = "btn_no";

    /**
     * Variable to represent an empty space.
     */
    public static final String CALL_INFO_EMPTY_SPACE = "";

    /**
     * Variable to represent an empty space.
     */
    public static final String EMPTY_SPACE = "";

    /**
     * Variable to represent a space.
     */
    public static final String SPACE = " ";

    /**
     * variable to denote Greater than symbol.
     */
    public static final String GREATER_THAN = ">";
    /**
     * Variable to represent the SSP back button content description.
     */
    public static final String SSP_PAIRING_BACK_BTN_CONTENT = "SSP Pairing back button";

    /**
     * Integer constant for representing favorite item separator width.
     */
    public static final int FAV_SEPARATOR_WIDTH = 6;

    /**
     * Integer constant for representing recent item separator width.
     */
    public static final int RECENT_SEPARATOR_WIDTH = 6;

    /**
     * Integer constant for representing fav & recent item separator height 10.1P.
     */
    public static final int FAV_LIST_ITEM_DECORATOR_HEIGHT = 8;

    /**
     * Integer constant for representing recent item separator width.
     */
    public static final int RECENT_SEPARATOR_WIDTH_FOR_EIGHT_AND_TEN_ONE = 19;

    /**
     * Integer constant for representing recent item horizontal separator width.
     */
    public static final int RECENT_HORIZONTAL_WIDTH_FOR_EIGHT_AND_TEN_ONE = 11;

    /**
     * Integer constant for representing favorite item separator width.
     */
    public static final int FAVORITE_SEPARATOR_WIDTH_FOR_EIGHT_AND_TEN_ONE = 19;

    /**
     * Integer constant for representing favorite item horizontal separator width.
     */
    public static final int FAVORITE_HORIZONTAL_WIDTH_FOR_EIGHT_AND_TEN_ONE = 11;

    /**
     * Constant used to denote popup constants.
     */
    public static final String KEY_POPUP_TYPE = "POPUP_TYPE";
    public static final int PAIRING_POPUP_PRIORITY = 4;
    //CACDF-67268 -  "Function not available" popup priority is set as 9 to display
    // the popup while e-Call/ Assist-Call is active
    public static final int EMERGENCY_CALL_POPUP_PRIORITY = 9;
    public static final int SIRI_RECOGNIZE_POPUP_DISPLAY_TIME = 0;
    public static final int SIRI_NOT_AVAILABLE_POPUP_PRIORITY = 3;
    public static final int SIRI_NOT_AVAILABLE_POPUP_DISPLAY_TIME = 0;
    public static final int SIRI_READY_POPUP_PRIORITY = 3;
    public static final int SIRI_READY_POPUP_DISPLAY_TIME = 0;
    public static final int MAXIMUM_PAIRED_DEVICE_POPUP_PRIORITY = 4;
    public static final int MAXIMUM_PAIRED_DEVICE_DISPLAY_TIME = 0;
    public static final int PAIRING_POPUP_DISPLAY_TIME = 0;
    public static final int EMERGENCY_CALL_POPUP_DISPLAY_TIME = 5;
    public static final int PROJECTION_CONN_ERROR_DISPLAY_TIME = 5;
    public static final int POPUP_CATEGORY_TWO_PRIORITY = 3;

    /**
     * Broadcast Action: An overlay package has changed. The
     * most common change is a state change that will change whether the
     * overlay is enabled or not.
     */
    public static final String ACTION_OVERLAY_CHANGED = "com.mitsubishielectric.ahu.intent.action.OVERLAY_CHANGED";


    /**
     * Constant used to denote the title type
     */
    public static final String KEY_TITLE_TYPE_NO_DEVICES = "KEY_TITLE_TYPE_NO_DEVICES";

    /**
     * Constant used to denote popup constants.
     */
    public static final int SEARCH_POPUP_PRIORITY = 4;
    public static final int SEARCH_POPUP_DISPLAY_TIME = 0;
    public static final int FOUND_POPUP_PRIORITY = 4;
    public static final int FOUND_POPUP_DISPLAY_TIME = 0;

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Constant to denote infoFragment height 8.4
     */
    public static final int INFO_FRAGMENT_HEIGHT_EIGHT_POINT_FOUR = 495;

    /**
     * Constant to denote infoFragment height 10.1
     */
    public static final int INFO_FRAGMENT_HEIGHT_TEN_POINT_ONE = 820;

    /**
     * Constant to denote infoFragment height
     */

    public static final int INFO_FRAGMENT_HEIGHT = 680;

    /**
     * Constant to denote infoFragment height
     */

    public static final int DEVICE_INQUIRY_FRAGMENT_HEIGHT = 680;

    /**
     * Constant to denote infoFragment width
     */
    public static final int INFO_FRAGMENT_WIDTH = 1200;

    /**
     * Constant to denote infoFragment width
     */
    public static final int DEVICE_INQUIRY_FRAGMENT_WIDTH = 1200;

    /**
     * TAG constant to hold the contactInfoFragment.
     */
    public static final String CONTACT_INFO_FRAGMENT = "CONTACT_INFO_FRAGMENT";

    /**
     * TAG constant to hold the Device Inquiry Fragment.
     */
    public static final String DEVICE_INQUIRY_FRAGMENT = "DEVICE_INQUIRY_FRAGMENT";

    /**
     * Constant to denote DeviceSettings height
     */
    public static final int DEVICE_SETTING_FRAGMENT_HEIGHT = 650;

    /**
     * Constant to denote DeviceSettings width
     */
    public static final int DEVICE_SETTING_FRAGMENT_WIDTH = 1200;

    /**
     * TAG constant to hold the deviceSettingListFragment.
     */
    public static final String DEVICE_SETTING_FRAGMENT = "DEVICE_SETTING_FRAGMENT";

    /**
     * TAG constant to hold the dndSettingListFragment.
     */
    public static final String DND_SETTING_FRAGMENT = "DND_SETTING_FRAGMENT";

    /**
     * Constant key for missed calls count equals one.
     */
    public static final int CONST_MISSED_CALLS_COUNT_ONE = 1;

    /**
     * Constant key for missed calls count equals zero.
     */
    public static final int CONST_MISSED_CALLS_COUNT_ZERO = 0;

    /**
     * Constant to keep the  value of TelecomManager.EXTRA_CLEAR_MISSED_CALLS_INTENT.
     */
    public static final String EXTRA_CLEAR_MISSED_CALLS_INTENT =
            "android.telecom.extra.CLEAR_MISSED_CALLS_INTENT";

    /**
     * Constant key for missed call notification id.
     */
    public static final int CONST_MISSED_CALLS_NOTIFICATION_ID = 107834678;

    /**
     * Key for storing phone broadcast receiver data.
     */
    public static final String KEY_PHONE_BROADCAST_RECEIVER_DATA = "KEY_PHONE_BROADCAST_RECEIVER_DATA";

    /*
     * Constants to denote all abc character list.
     */
    public static final String PHONE_TEXTVIEW_ABC_CHAR_LIST_NAME = "abccharsetlist";

    /*
     * Constants to denote cancel popup.
     */
    public static final String CANCEL_POPUP = "Cancel";

    /*
     * Constants to denote show popup.
     */
    public static final String SHOW_POPUP = "Show";

    /**
     * Key for storing hashmap size as zero.
     */
    public static final int MAP_SIZE_ZERO = 0;

    /**
     *
     */
    public static final int SEARCH_TEXT_INVALID_OCCURRENCE = -1;

    /*
     * Constants to denote pairing progress timeout.
     */
    public static final int PAIRING_PROGRESS_DISPLAY_TIME = 40;

    /**
     * Constants to padding top for keypad
     */
    public static final int KEYPAD_CALL_BUTTON_PADDING = 0;

    /**
     * Constant to padding top on call button view when default View
     */
    public static final int KEYPAD_PADDING_DEFAULT_VIEW_BUTTON_PADDING = 45;

    /**
     * Constant to padding top on call button view when hold call View
     */
    public static final int KEYPAD_PADDING_HOLD_CALL_VIEW_BUTTON_PADDING = 10;

    /**
     * Custom variable for region
     */
    public static final int CUSTOM_REGION_CODE = -1;

    /**
     * Custom variable for vehicle variant
     */
    public static final int CUSTOM_VEHICLE_VARIANT = -1;

    /**
     * Custom variable for variant country code
     */
    public static final String DEFAULT_COUNTRY_ISO_CODE = "IT";

    /**
    /**
     * Custom variable for variant country code
     */
    public static final int CUSTOM_VARIANT_COUNTRY_CODE = -1;

    /**
     * Custom key for search result number length
     */
    public static final String SEARCH_RESULT_NUMBER_LENGTH = "searchResultNumberLength";

    /**
     * Constant for keeping the width of 50*50 widget for 10.25.
     */
    public static final int WIDGET_ONE_HALF_WIDTH = 808;

    /**
     * Constant for keeping the width high range  of 25*25 widget for 10.25.
     */
    public static final int WIDGET_ONE_THIRD_WIDTH_HIGH = 540;


    /**
     * Constant for keeping the width low range of 25*25 widget for 10.25.
     */
    public static final int WIDGET_ONE_THIRD_WIDTH_LOW = 530;

    /**
     * Constant for keeping the height high range  of 25*25 widget for 10.25.
     */
    public static final int WIDGET_ONE_THIRD_HEIGHT_HIGH = 400;


    /**
     * Constant for keeping the height low range of 33*33 widget for 10.25.
     */
    public static final int WIDGET_ONE_THIRD_HEIGHT_LOW = 300;

    /**
     * Constant for keeping the width low range of 25*25 widget for 10.25.
     */
    public static final int WIDGET_ONE_FOURTH_DIFFERENCE_VALUE = 100;

    /**
     * Constant for keeping the width of 25*50 widget for 10.1P.
     */
    public static final int WIDGET_MIN_WIDTH_PORTRAIT = 548;

    /**
     * Constant for keeping the max width of 25*50 widget for 10.1P.
     */
    public static final int WIDGET_MAX_WIDTH_PORTRAIT = 1104;

    /**
     * Custom key for multi call text for Widget
     */
    public static final String WIDGET_MULTICALL = "Multi Call";

    /**
     * Constant value for ESM binder time delay.
     */
    public static final long EXTENDED_SERVICE_BINDER_HANDLER_DELAY = 1000;

    /**
     * Custom key for BTSA source
     */
    public static final String KEY_BTSA_SOURCE = "source";

    /**
     * Constant value for device discovery timer.
     */
    public static final int DEVICE_DISCOVERY_TIMER = 120;

    /**
     * Constant value for device connection error timer.
     */
    public static final int DEVICE_ERROR_TIMER = 3;

    /**
     * Package name for projection.
     */
    public static final String PACKAGE_NAME_PROJECTION = "com.mitsubishielectric.ahu.appservice.smartprojection";

    /**
     * Intent action for call active status in widget.
     */
    public static final String INTENT_ACTION_PROJECTION_WIDGET_CALL_ACTIVE
            = "com.mitsubishielectric.ahu.appservice.smartprojection.INTENT_NOTIFICATION_DISPLAY_PHONE";

    /**
     * Intent bundle key for call active status in widget.
     */
    public static final String INTENT_BUNDLE_KEY_WIDGET_CALL_ACTIVE = "show_phone_notification";

    /**
     * Key for storing Timer status of CarLife No Phone Connected Popup.
     */
    public static final String KEY_CL_NO_PHONE_CONNECTED_TIMER_STATUS
            = "KEY_CL_NO_PHONE_CONNECTED_TIMER_STATUS";

    /**
     * Key for storing already closed status of CarLife Activity.
     */
    public static final String KEY_CL_ACTIVITY_CLOSED_STATUS
            = "KEY_CL_ACTIVITY_CLOSED_STATUS";

    /**
     * Constant key for method "setBackgroundResource".
     */
    public static final String KEY_SET_BACKGROUND_RESOURCE = "setBackgroundResource";

    /**
     * Constant key for storing the launch action for AA/CP Appdrawer or shortcut clicks
     */
    public static final String KEY_LAUNCH_ACTION = "KEY_LAUNCH_ACTION";

    /**
     * Constants contains settings dialog fragment width 7 and 10.25 screens
     */
    public static final float CONST_SEVEN_INCH_WIDTH = 0.938F;

    /**
     * Constants contains settings dialog fragment height 7 and 10.25 screens
     */
    public static final float CONST_SEVEN_INCH_HEIGHT = 0.833F;

    /**
     * Constants contains settings dialog fragment height 8.4 screen
     */
    public static final float CONST_EIGHT_POINT_FOUR_HEIGHT = 0.74F;

    /**
     * Constants contains settings dialog fragment height 10.1"L screen
     */
    public static final float CONST_TEN_POINT_ONE_L_HEIGHT = 0.745F;

    /**
     * Constants contains settings dialog fragment height 10.1"P screen
     */
    public static final float CONST_TEN_PONT_ONE_P_HEIGHT = 0.85625F;

    /**
     * Constants contains settings dialog fragment height 10.25 screen
     */
    public static final float CONST_TEN_PONT_ONE_TWO_FIVE_HEIGHT = 0.88F;

    /**
     * Constants contains dim amount value for dialog fragment
     */
    public static final float CONST_DIM_AMOUNT_VALUE = 1.0F;

    /**
     * HashMap stores the country codes and corresponding regioncodes.
     */
    protected static final HashMap<Integer, String> HASHMAP_COUNTRY_ISO_CODES = getCountryCodes();

    /**
     * @brief Constructor for PhoneHmiConstants.
     */
    private PhoneHmiConstants() {
        // Empty constructor to hide the implicit public one(SonarQube)
    }

    /*
     * Constant to denote all string resource for favorite limit popups.
     */
    @StringDef({
            FavoriteConfirmation.CLOSE_TEXT,
            FavoriteConfirmation.UNDO_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteConfirmation {
        String CLOSE_TEXT = "favorite_confirmation_button_close_text";
        String UNDO_TEXT = "favorite_confirmation_button_undo_text";
    }

    /**
     * Count of device list.
     */
    @IntDef({CallListCountIndices.CALLLIST_COUNT_ZERO,
            CallListCountIndices.CALLLIST_COUNT_ONE,
            CallListCountIndices.CALLLIST_COUNT_TWO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallListCountIndices {

        int CALLLIST_COUNT_ZERO = 0;
        int CALLLIST_COUNT_ONE = 1;
        int CALLLIST_COUNT_TWO = 2;
    }

    /**
     * Count for contacts default items.
     */
    @IntDef({ContactsDefaultItemCount.ITEM_COUNT_ZERO,
            ContactsDefaultItemCount.ITEM_COUNT_ONE,
            ContactsDefaultItemCount.ITEM_COUNT_MINUS_ONE,
            ContactsDefaultItemCount.ITEM_COUNT_TWO,
            ContactsDefaultItemCount.ITEM_COUNT_FOUR
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ContactsDefaultItemCount {
        int ITEM_COUNT_ZERO = 0;
        int ITEM_COUNT_ONE = 1;
        int ITEM_COUNT_MINUS_ONE = -1;
        int ITEM_COUNT_TWO = 2;
        int ITEM_COUNT_FOUR = 4;
        int ITEM_COUNT_FIVE = 5;
    }

    /**
     * Integer constants for contacts list.
     */
    @IntDef({ContactsList.CONTACT_CONST_ZERO,
            ContactsList.CONTACT_TYPE_FAVOURITES,
            ContactsList.CONTACT_TYPE_EMERGENCY,
            ContactsList.CONTACT_TYPE_TOWING,
            ContactsList.CONTACT_TYPE_HEADER,
            ContactsList.CONTACT_TYPE_NO_FAV
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface ContactsList {
        int CONTACT_CONST_ZERO = 0;
        int CONTACT_TYPE_FAVOURITES = 1;
        int CONTACT_TYPE_EMERGENCY = 2;
        int CONTACT_TYPE_TOWING = 3;
        int CONTACT_TYPE_HEADER = 4;
        int CONTACT_TYPE_NO_FAV = 5;
        int CONTACT_TYPE_SEARCH = 6;
        int CONTACT_TYPE_CLEAR_SEARCH_RESULT = 7;
        int CONTACT_TYPE_ADD = 8;
        int CONTACT_TYPE_NO_CONTACTS = 9;
    }

    /**
     * Device settings list item id constants.
     */
    @IntDef({DeviceSettingsIndices.DEVICE_INDEX_MAKE_FAVORITE,
            DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PHONE,
            DeviceSettingsIndices.DEVICE_INDEX_AUTO_CONNECT,
            DeviceSettingsIndices.DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO,
            DeviceSettingsIndices.DEVICE_INDEX_ENABLE_PROJECTION,
            DeviceSettingsIndices.DEVICE_INDEX_CHARGE_ONLY_MODE,
            DeviceSettingsIndices.DEVICE_INDEX_DO_NOT_DISTURB,
            DeviceSettingsIndices.DEVICE_INDEX_CONNECT_DEVICE,
            DeviceSettingsIndices.DEVICE_INDEX_DELETE_DEVICE,
            DeviceSettingsIndices.DEVICE_INDEX_DOWNLOAD_DATA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceSettingsIndices {
        int DEVICE_INDEX_MAKE_FAVORITE = 0;
        int DEVICE_INDEX_ENABLE_PHONE = 1;
        int DEVICE_INDEX_AUTO_CONNECT = 2;
        int DEVICE_INDEX_ENABLE_BLUETOOTH_AUDIO = 3;
        int DEVICE_INDEX_ENABLE_PROJECTION = 4;
        int DEVICE_INDEX_CHARGE_ONLY_MODE = 6;
        int DEVICE_INDEX_DO_NOT_DISTURB = 7;
        int DEVICE_INDEX_CONNECT_DEVICE = 8;
        int DEVICE_INDEX_DELETE_DEVICE = 9;
        int DEVICE_INDEX_DOWNLOAD_DATA = 10;
    }

    /**
     * DND settings list item id constants.
     */
    @IntDef({DndSettingsIndices.DND_INDEX_DND_MODE,
            DndSettingsIndices.DND_INDEX_AUTO_TEXT_REPLY,
            DndSettingsIndices.DND_INDEX_AUTO_REPLY_MESSAGE,
            DndSettingsIndices.DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DndSettingsIndices {
        int DND_INDEX_DND_MODE = 0;
        int DND_INDEX_AUTO_TEXT_REPLY = 1;
        int DND_INDEX_AUTO_REPLY_MESSAGE = 2;
        int DND_INDEX_CUSTOM_AUTO_REPLY_MESSAGE = 3;
    }

    /**
     * Device list item id constants.
     */
    @IntDef({DeviceListIndices.DEVICE_LIST_INDEX_DO_NOT_DISTURB,
            DeviceListIndices.DEVICE_LIST_INDEX_PAIRED_DEVICE,
            DeviceListIndices.DEVICE_LIST_INDEX_MULTI_PHONE_SUPPORT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceListIndices {
        int DEVICE_LIST_INDEX_DO_NOT_DISTURB = 0;
        int DEVICE_LIST_INDEX_PAIRED_DEVICE = 1;
        int DEVICE_LIST_INDEX_MULTI_PHONE_SUPPORT = 2;
    }

    /**
     * connected device battery level constants
     */
    @IntDef({BatteryLevel.BATTERY_LEVEL_ZERO,
            BatteryLevel.BATTERY_LEVEL_ONE,
            BatteryLevel.BATTERY_LEVEL_TWO,
            BatteryLevel.BATTERY_LEVEL_THREE,
            BatteryLevel.BATTERY_LEVEL_FOUR,
            BatteryLevel.BATTERY_LEVEL_FIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BatteryLevel {
        int BATTERY_LEVEL_ZERO = 0;
        int BATTERY_LEVEL_ONE = 1;
        int BATTERY_LEVEL_TWO = 2;
        int BATTERY_LEVEL_THREE = 3;
        int BATTERY_LEVEL_FOUR = 4;
        int BATTERY_LEVEL_FIVE = 5;
    }

    /**
     * connected device signal level constants
     */
    @IntDef({SignalLevel.SIGNAL_LEVEL_ONE,
            SignalLevel.SIGNAL_LEVEL_TWO,
            SignalLevel.SIGNAL_LEVEL_THREE,
            SignalLevel.SIGNAL_LEVEL_FOUR,
            SignalLevel.SIGNAL_LEVEL_FIVE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface SignalLevel {
        int SIGNAL_LEVEL_ONE = 1;
        int SIGNAL_LEVEL_TWO = 2;
        int SIGNAL_LEVEL_THREE = 3;
        int SIGNAL_LEVEL_FOUR = 4;
        int SIGNAL_LEVEL_FIVE = 5;
    }

    /**
     * Represents the list item ids for phonebook.
     */
    @IntDef({PhoneBookList.CONTACT_SEARCH,
            PhoneBookList.FAVORITE_HEADER_POSITION,
            PhoneBookList.NO_FAVORITE_CONTACT_HEADER,
            PhoneBookList.EGY_CONTACT_BTN_POSITION,
            PhoneBookList.TOW_CONTACT_BTN_POSITION,
            PhoneBookList.CONTACT_HEADER_POSITION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBookList {
        int CONTACT_SEARCH = 0;
        int FAVORITE_HEADER_POSITION  = 1;
        int NO_FAVORITE_CONTACT_HEADER = 2;
        int EGY_CONTACT_BTN_POSITION = 3;
        int TOW_CONTACT_BTN_POSITION = 4;
        int CONTACT_HEADER_POSITION = 5;
    }

    /**
     * connected device roaming status constants
     */
    @IntDef({RoamingStatus.ROAMING_AVAILABLE,
            RoamingStatus.ROAMING_NOT_AVAILABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface RoamingStatus {
        int ROAMING_AVAILABLE = 1;
        int ROAMING_NOT_AVAILABLE = 0;
    }

    /**
     * Voice Recognition Status constants
     */
    @IntDef({VoiceRecognition.VOICE_RECOGNITION_CONNECTED,
            VoiceRecognition.VOICE_RECOGNITION_DISCONNECTED
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VoiceRecognition {
        int VOICE_RECOGNITION_CONNECTED = 1;
        int VOICE_RECOGNITION_DISCONNECTED = 0;
    }

    /**
     * Integer constant for SearchType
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
     * Device favorite count constants.
     */
    @IntDef({FavoriteDeviceCountIndices.FAVORITE_COUNT_ZERO,
            FavoriteDeviceCountIndices.FAVORITE_COUNT_ONE,
            FavoriteDeviceCountIndices.FAVORITE_COUNT_TWO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteDeviceCountIndices {
        int FAVORITE_COUNT_ZERO = 0;
        int FAVORITE_COUNT_ONE = 1;
        int FAVORITE_COUNT_TWO = 2;
    }

    /**
     * Device favorite index constants.
     */
    @IntDef({FavoriteDeviceIndexIndices.FAVORITE_INDEX_INVALID,
            FavoriteDeviceIndexIndices.FAVORITE_INDEX_ZERO,
            FavoriteDeviceIndexIndices.FAVORITE_INDEX_ONE,
            FavoriteDeviceIndexIndices.FAVORITE_INDEX_TWO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteDeviceIndexIndices {
        int FAVORITE_INDEX_INVALID = DeviceConstants.DEVICE_FAVORITE_INDEX_INVALID;
        int FAVORITE_INDEX_ZERO = 0;
        int FAVORITE_INDEX_ONE = DeviceConstants.DEVICE_FAVORITE_INDEX_ONE;
        int FAVORITE_INDEX_TWO = DeviceConstants.DEVICE_FAVORITE_INDEX_TWO;
    }

    /**
     * Projection profile status constants.
     */
    @IntDef({ProjectionProfile.STATE_CONNECTING,
            ProjectionProfile.STATE_CONNECT,
            ProjectionProfile.STATE_DISCONNECTING,
            ProjectionProfile.STATE_DISCONNECT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionProfile {
        int STATE_CONNECTING = DeviceConstants.ConnectionState.CONNECTING;
        int STATE_CONNECT = DeviceConstants.ConnectionState.CONNECTED;
        int STATE_DISCONNECTING = DeviceConstants.ConnectionState.DISCONNECTING;
        int STATE_DISCONNECT = DeviceConstants.ConnectionState.DISCONNECTED;

    }

    /**
     * Projection device status constants.
     */
    @IntDef({ProjectionStatus.STATE_AVAILABLE,
            ProjectionStatus.STATE_ACTIVE,
            ProjectionStatus.STATE_DISABLED,
            ProjectionStatus.STATE_CHARGING
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionStatus {
        int STATE_AVAILABLE = DeviceConstants.ConnectionState.DISCONNECTED;
        int STATE_ACTIVE = DeviceConstants.ConnectionState.CONNECTED;
        int STATE_DISABLED = -1;
        int STATE_CHARGING = 4;
    }

    /**
     * Integer constants for storing tune knob property type.
     */
    @IntDef({ScrollType.TUNE_KNOB_SCROLL_LEFT,
            ScrollType.TUNE_KNOB_SCROLL_RIGHT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScrollType {
        //invalid scroll type
        int INVALID_SCROLL_TYPE = -1;
        //  ScrollType Constant defining knob scroll left.
        int TUNE_KNOB_SCROLL_LEFT = 1;
        //  ScrollType Constant defining knob scroll right.
        int TUNE_KNOB_SCROLL_RIGHT = 2;
    }

    /**
     * Incoming call popup constants.
     */
    @IntDef({IncomingCallPopup.PRIORITY,
            IncomingCallPopup.DISPLAY_TIME,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IncomingCallPopup {
        int PRIORITY = 5;
        int DISPLAY_TIME = 0;
    }

    /**
     * VR popup constants.
     */
    @IntDef({VrPopup.PRIORITY,
            VrPopup.DISPLAY_TIME,
            VrPopup.POPUP_START_POINT,
            VrPopup.POPUP_DISPLAY_TIME
    })

    public @interface VrPopup {
        int PRIORITY = 5;
        int DISPLAY_TIME = 0;
        int POPUP_START_POINT = 200;
        int POPUP_DISPLAY_TIME = 10000;
    }

    /**
     * Disable Com popup constants.
     */
    @IntDef({DisableComPopup.PRIORITY,
            DisableComPopup.LIST_SIZE_ZERO,
            DisableComPopup.LIST_SIZE_ONE

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DisableComPopup {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;

    }

    /**
     * PU0540 popup constants.
     */
    @IntDef({VrNoPhonePopup.PRIORITY,
            VrNoPhonePopup.POPUP_DISPLAY_TIME,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VrNoPhonePopup {
        int PRIORITY = 3;
        int POPUP_DISPLAY_TIME = 10;
    }

    /**
     * Dnd popup constants.
     */
    @IntDef({DndPopup.PRIORITY,
            DndPopup.DISPLAY_TIME

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DndPopup {
        int PRIORITY = 3;
        int DISPLAY_TIME = 0;
    }

    /**
     * Favorite popup constants.
     */
    @SuppressLint("UniqueConstants")
    @IntDef({FavoritePopup.PRIORITY,
            FavoritePopup.LIST_SIZE_ZERO,
            FavoritePopup.LIST_SIZE_ONE,
            FavoritePopup.DISPLAY_TIMEOUT

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoritePopup {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;
        int DISPLAY_TIMEOUT = 3;
    }

    /**
     * DeviceManager info popup constants.
     */
    @SuppressLint("UniqueConstants")
    @IntDef({DeviceManagerInfoPopup.PRIORITY,
            DeviceManagerInfoPopup.LIST_SIZE_ZERO,
            DeviceManagerInfoPopup.LIST_SIZE_ONE,
            DeviceManagerInfoPopup.DISPLAY_TIMEOUT

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceManagerInfoPopup {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;
        int DISPLAY_TIMEOUT = 3;
    }

    /**
     * Favorite confirmation popup constants.
     */
    @IntDef({FavoriteConfirmationPopup.PRIORITY,
            FavoriteConfirmationPopup.LIST_SIZE_ZERO,
            FavoriteConfirmationPopup.LIST_SIZE_ONE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteConfirmationPopup {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;
    }

    /**
     * @brief Phonebook limit popup constants.
     */
    @IntDef({PhonebookLimitPopup.PRIORITY,
            PhonebookLimitPopup.LIST_SIZE_ZERO,
            PhonebookLimitPopup.LIST_SIZE_ONE

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhonebookLimitPopup {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;

    }

    /**
     * Popup display status and priority constants.
     */
    @IntDef({PU0047Popup.PRIORITY,
            PU0047Popup.DISPLAY_TIME
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PU0047Popup {
        int PRIORITY = 5;
        int DISPLAY_TIME = 0;
    }

    /**
     * phonebook download popup constants.
     */
    @IntDef({PhonebookDownload.PRIORITY,
            PhonebookDownload.LIST_SIZE_ZERO,
            PhonebookDownload.LIST_SIZE_ONE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhonebookDownload {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;
    }

    /*
     * call end notification popup constants.
     */
    @IntDef({CallEndNotification.PRIORITY,
            CallEndNotification.LIST_SIZE_ZERO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallEndNotification {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
    }

    /*
     * delete phone popup constants.
     */
    @IntDef({DeletePhoneConstants.PRIORITY,
            DeletePhoneConstants.LIST_SIZE_ZERO,
            DeletePhoneConstants.LIST_SIZE_ONE,
            DeletePhoneConstants.DISPLAY_TIME
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeletePhoneConstants {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;
        int DISPLAY_TIME = 5;
    }

    @IntDef({PopupTimeout.SWITCH_NOTIFICATION_POPUP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupTimeout {
        int SWITCH_NOTIFICATION_POPUP = 5;

    }

    /*
     *  call_tranfer_start_projection_notification PopupTimeoutnotification.
     */

    @IntDef({PopupTimeoutnotification.TRANFER_AND_START_PROJECTION_NOTIFICATION_POPUP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupTimeoutnotification {
        int TRANFER_AND_START_PROJECTION_NOTIFICATION_POPUP = 5;

    }

    /**
     * @brief String constants for storing incoming call popup buttons
     */
    @StringDef({IncomingCallPopupButtons.ACCEPT,
            IncomingCallPopupButtons.REJECT,
            IncomingCallPopupButtons.TRANSFER,
            IncomingCallPopupButtons.MUTE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IncomingCallPopupButtons {
        String ACCEPT = "Accept";
        String REJECT = "Reject";
        String TRANSFER = "Transfer";
        String MUTE = "Mute";
    }

    /**
     * phonebook download completes popup constants.
     */
    @IntDef({PhonebookDownloadComplete.PRIORITY,
            PhonebookDownloadComplete.LIST_SIZE_ZERO,
            PhonebookDownloadComplete.LIST_SIZE_ONE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhonebookDownloadComplete {
        int PRIORITY = 3;
        int LIST_SIZE_ZERO = 0;
        int LIST_SIZE_ONE = 1;

    }

    /**
     * Constant to denote all string  keys for two button popup.
     */
    @StringDef({
            TwoButtonPopup.YES_TEXT,
            TwoButtonPopup.NO_TEXT,
            TwoButtonPopup.CLOSE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TwoButtonPopup {
        String YES_TEXT = BTN_YES;
        String NO_TEXT = BTN_NO;
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;

    }

    /**
     * Text strings for Projection error popups
     */
    @StringDef({ProjectionConnectionErrorPopup.OK_TEXT,
            ProjectionConnectionErrorPopup.CLOSE_TEXT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionConnectionErrorPopup {
        String OK_TEXT = BTN_OK;
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;
    }

    /**
     * Constant to denote all string keys for feature not support popup for DND
     */
    @StringDef({
            DndPopupKey.OK_TEXT,
            DndPopupKey.CLOSE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DndPopupKey {
        String OK_TEXT = BTN_OK;
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;

    }

    /**
     * Constant to denote all string keys for showing popup for 911/help.
     */
    @StringDef({
            EditEmergencyTow.EDIT_TEXT,
            EditEmergencyTow.RESET_TEXT,
            EditEmergencyTow.EDIT_NEXT_TEXT,
            EditEmergencyTow.RESET_NEXT_TEXT,
            EditEmergencyTow.CLOSE_TEXT,
            EditEmergencyTow.EMERGENCY_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EditEmergencyTow {
        String EDIT_TEXT = "tv_edit_number";
        String RESET_TEXT = "tv_reset";
        String EDIT_NEXT_TEXT = "btn_next_edit";
        String RESET_NEXT_TEXT = "btn_reset_next";
        String CLOSE_TEXT = "relative_layout_back";
        String EMERGENCY_TEXT = "Emergency Options";

    }

    /**
     * Constant to denote all string keys for reset to default emergency number.
     */
    @StringDef({
            ResetToDefFavorite.YES_TEXT,
            ResetToDefFavorite.CANCEL_TEXT,
            ResetToDefFavorite.CLOSE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetToDefFavorite {
        String YES_TEXT = BTN_YES;
        String CANCEL_TEXT = "btn_cancel";
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;

    }

    /**
     * Constant to denote all string keys for Phonebook limit popups.
     */
    @StringDef({
            Phonebook.OK_TEXT,
            Phonebook.CLOSE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Phonebook {
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;
        String OK_TEXT = "btn_ok_text";

    }


    /**
     * Constant to denote all string keys for PU0047Popup.
     */
    @StringDef({
            PU0047PopupKey.YES_TEXT,
            PU0047PopupKey.NO_TEXT,
            PU0047PopupKey.CLOSE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PU0047PopupKey {
        String YES_TEXT = BTN_YES;
        String NO_TEXT = BTN_NO;
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;
    }

    /**
     * Constant to denote all string keys for end call and dial popups.
     */
    @StringDef({
            EndCallAndDial.YES_TEXT,
            EndCallAndDial.NO_TEXT,
            EndCallAndDial.CLOSE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EndCallAndDial {
        String YES_TEXT = BTN_YES;
        String NO_TEXT = BTN_NO;
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;

    }

    /**
     * Constant to denote all string keys for end call and dial popups.
     */
    @IntDef({
            KeypadCall.ZERO,
            KeypadCall.ONE,
            KeypadCall.TWO,
            KeypadCall.THREE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeypadCall {
        int ZERO = 0;
        int ONE  = 1;
        int TWO = 2;
        int THREE = 3;

    }

    /**
     * Constant to denote all string keys for incoming call screen.
     */
    @StringDef({
            IncomingCallScreen.NAME_BUTTON_ACCEPT,
            IncomingCallScreen.NAME_BUTTON_REJECT,
            IncomingCallScreen.NAME_BUTTON_TRANSFER,
            IncomingCallScreen.NAME_BUTTON_SPEAKER,
            IncomingCallScreen.NAME_TEXT_DEVICE_INFO,
            IncomingCallScreen.NAME_TEXT_CALLER_INFO,
            IncomingCallScreen.NAME_TEXT_MUTE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IncomingCallScreen {
        String NAME_BUTTON_ACCEPT = "button_accept";
        String NAME_BUTTON_REJECT = "button_reject";
        String NAME_BUTTON_TRANSFER = "button_transfer";
        String NAME_BUTTON_SPEAKER = "button_ringtone_mute";
        String NAME_TEXT_DEVICE_INFO = "txt_deviceInfo";
        String NAME_TEXT_CALLER_INFO = "txt_callerInfo";
        String NAME_TEXT_MUTE = "txt_ringtone_mute";

    }

    /**
     * Constant to denote all string key for recent screen.
     */
    @StringDef({RecentScreen.ARROW_MARK_DESCRIPTION,
            RecentScreen.CALL_TYPE_DESCRIPTION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RecentScreen {
        String ARROW_MARK_DESCRIPTION = "Image view for displaying the arrow symbol";
        String CALL_TYPE_DESCRIPTION = "Image view for displaying the calltype as missed/outgoing/incoming";

    }

    /**
     * @brief Int constants for storing the popup Id's
     */
    @IntDef({PhonePopupIds.SEARCH_POPUP,
            PhonePopupIds.DISABLE_CHARGE_ONLY_MODE_POPUP,
            PhonePopupIds.DELETE_DATA_POPUP,
            PhonePopupIds.INCOMING_CALL_POPUP,
            PhonePopupIds.CALL_END_NOTIFICATION,
            PhonePopupIds.MAX_FAVORITE_LIMIT_POPUP,
            PhonePopupIds.DND_FEATURE_NOT_SUPPORT_POPUP,
            PhonePopupIds.DRIVER_DISTRACTION_LOCK_POPUP,
            PhonePopupIds.PHONE_BOOK_DOWNLOAD_COMPLETE_POPUP,
            PhonePopupIds.PHONE_BOOK_MAX_LIMIT_POPUP,
            PhonePopupIds.VR_POPUP,
            PhonePopupIds.DOWNLOAD_DATA_POPUP,
            PhonePopupIds.SWITCH_PROJECTION_POPUP,
            PhonePopupIds.SHORTCUT_POPUP,
            PhonePopupIds.TRANSFER_AND_START_PROJECTION_POPUP,
            PhonePopupIds.RESET_TO_DEFAULT_EMERGENCY_TOW_POPUP,
            PhonePopupIds.PHONE_BOOK_DOWNLOAD_POPUP,
            PhonePopupIds.END_CALL_AND_DIAL_POPUP,
            PhonePopupIds.EDIT_EMERGENCY_TOWING_POPUP,
            PhonePopupIds.PU0047_POPUP,
            PhonePopupIds.DELETE_DEVICE_POPUP,
            PhonePopupIds.FAVORITE_CONFIRMATION_POPUP,
            PhonePopupIds.START_PROJECTION_POPUP,
            PhonePopupIds.PROJECTION_CONNECTION_ERROR_POPUP,
            PhonePopupIds.PREVIOUS_CONNECTION_LOST_POPUP,
            PhonePopupIds.DEVICE_CONNECTION_ERROR_POPUP,
            PhonePopupIds.POWER_MODE_POPUP,
            PhonePopupIds.PROJECTION_SWITCH_CONNECTION_POPUP,
            PhonePopupIds.PROJECTION_SWITCH_NOTIFICATION_POPUP,
            PhonePopupIds.DEVICE_MANAGER_INFO_POPUP,
            PhonePopupIds.ECALL_POPUP,
            PhonePopupIds.CARLIFE_NO_PHONE_CONNECTED,
            PhonePopupIds.CARLIFE_HELP,
            PhonePopupIds.SIRI_RECOGNIZE_POPUP,
            PhonePopupIds.SIRI_READY_POPUP,
            PhonePopupIds.SIRI_NOT_AVAILABLE_POPUP,
            PhonePopupIds.PROJECTION_SECONDARY_POPUP,
            PhonePopupIds.NO_PHONE_IS_CONNECTED_POPUP,
            PhonePopupIds.MAX_PAIRED_DEVICE_POPUP,
            PhonePopupIds.VR_NO_PHONE_CONNECTED_POPUP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhonePopupIds {
        int SEARCH_POPUP = 13;
        int DISABLE_CHARGE_ONLY_MODE_POPUP = 14;
        int DELETE_DATA_POPUP = 15;
        int INCOMING_CALL_POPUP = 16;
        int CALL_END_NOTIFICATION = 17;
        int MAX_FAVORITE_LIMIT_POPUP = 18;
        int DND_FEATURE_NOT_SUPPORT_POPUP = 19;
        int DRIVER_DISTRACTION_LOCK_POPUP = 20;
        int PHONE_BOOK_DOWNLOAD_COMPLETE_POPUP = 21;
        int PHONE_BOOK_MAX_LIMIT_POPUP = 22;
        int VR_POPUP = 23;
        int DOWNLOAD_DATA_POPUP = 24;
        int SWITCH_PROJECTION_POPUP = 25;
        int SHORTCUT_POPUP = 26;
        int TRANSFER_AND_START_PROJECTION_POPUP = 27;
        int RESET_TO_DEFAULT_EMERGENCY_TOW_POPUP = 28;
        int PHONE_BOOK_DOWNLOAD_POPUP = 29;
        int END_CALL_AND_DIAL_POPUP = 30;
        int EDIT_EMERGENCY_TOWING_POPUP = 31;
        int PU0047_POPUP = 32;
        int DELETE_DEVICE_POPUP = 33;
        int FAVORITE_CONFIRMATION_POPUP = 34;
        int START_PROJECTION_POPUP = 35;
        int PROJECTION_CONNECTION_ERROR_POPUP = 36;
        int DELETE_SELECTED_DEVICE_POPUP = 37;
        int DISCONNECT_SELECTED_DEVICE_POPUP = 38;
        int PREVIOUS_CONNECTION_LOST_POPUP = 39;
        int DEVICE_CONNECTION_ERROR_POPUP = 40;
        int POWER_MODE_POPUP = 41;
        int NO_PHONE_CONNECTED_POPUP = 42;
        int PROJECTION_SWITCH_CONNECTION_POPUP = 43;
        int PROJECTION_SWITCH_NOTIFICATION_POPUP = 44;
        int DEVICE_MANAGER_INFO_POPUP = 45;
        int ECALL_POPUP = 46;
        int CARLIFE_NO_PHONE_CONNECTED = 47;
        int CARLIFE_HELP = 48;
        int SIRI_RECOGNIZE_POPUP = 49;
        int SIRI_READY_POPUP = 50;
        int SIRI_NOT_AVAILABLE_POPUP = 51;
        int PROJECTION_SECONDARY_POPUP = 52;
        int NO_PHONE_IS_CONNECTED_POPUP = 53;
        int MAX_PAIRED_DEVICE_POPUP = 54;
        int VR_NO_PHONE_CONNECTED_POPUP = 55;
        int NO_PROJECTION_DEVICES_POPUP = 56;
    }

    /**
     * @brief Projection switch connection popup constants
     *
     */
    @IntDef({ProjectionSwitchStatus.DEVICE_DISCOVERY,
    ProjectionSwitchStatus.DEFAULT_STATUS,
    ProjectionSwitchStatus.HFP_ICON_CLICK,
    ProjectionSwitchStatus.MEDIA_ICON_CLICK,
    ProjectionSwitchStatus.PROJECTION_ICON_CLICK,
    ProjectionSwitchStatus.DEVICE_NAME_CLICK,
    ProjectionSwitchStatus.HFP_CLICK,
    ProjectionSwitchStatus.A2DP_CLICK,
    ProjectionSwitchStatus.CAR_LIFE_ACTIVITY})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionSwitchStatus {
        int DEVICE_DISCOVERY = 1;
        int DEFAULT_STATUS = 0;
        int HFP_ICON_CLICK = 2;
        int MEDIA_ICON_CLICK = 3;
        int PROJECTION_ICON_CLICK = 4;
        int DEVICE_NAME_CLICK = 5;
        int SETTINGS_CONNECT_ANDROID_CLICK = 6;
        int SETTINGS_CONNECT_CARPLAY_CLICK = 7;
        int HFP_CLICK = 8;
        int A2DP_CLICK = 9;
        int CAR_LIFE_ACTIVITY = 10;
        int CONTINUE_PAIRING = 11;
        int ENABLE_CAR_PLAY_CLICK = 12;
    }

    /**
     * @brief PowerMode popup constants.
     */
    @IntDef({PowerModePopup.PRIORITY,
            PowerModePopup.DISPLAY_TIME

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerModePopup {
        int PRIORITY = 6;
        int DISPLAY_TIME = 5;
        String YES_TEXT = BTN_YES;
        String NO_TEXT = BTN_NO;
        String CLOSE_TEXT = KEY_POPUP_BUTTON_CLOSE;
        String OK_TEXT = BTN_OK;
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
     * Id for country code.
     */
    @IntDef({
            CountryCode.JAPAN,
            CountryCode.KOREA,
            CountryCode.CHINA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CountryCode {
        int CHINA = 16;
        int KOREA = 176;
        int JAPAN = 6;
    }

    /**
     * Constant to denote all string resource for no paired screen
     */
    @StringDef({PhoneStringConstants.AddText.NO_CONNECTED_TEXT,
            PhoneStringConstants.AddText.NO_PAIRED_TEXT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AddText {
        String NO_CONNECTED_TEXT = "No Phone Connected";
        String NO_PAIRED_TEXT = "No Paired Devices";
    }

    /**
     * @brief Int constants for storing the handler class of PhoneBroadcast receiver
     */
    @IntDef({PhoneBroadcastReceiverHandlerIndices.ON_RECEIVE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBroadcastReceiverHandlerIndices {
        int ON_RECEIVE = 0;
    }

    /**
     * Constants denotes button touch events.
     */
    @IntDef({ButtonAction.ACTION_PRESS,
            ButtonAction.ACTION_RELEASE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ButtonAction {
        int ACTION_PRESS = 1;
        int ACTION_RELEASE = 0;
    }

    /**
     * Constants denotes attribute ids.
     */
    @StringDef({AttributeConst.AVAILABLE,
            AttributeConst.ACTIVE,
            AttributeConst.DISABLED,
            AttributeConst.CHARGING,
            AttributeConst.DO_NOT_DISTURB})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AttributeConst {
        String AVAILABLE = "available";
        String ACTIVE = "active";
        String DISABLED = "disabled";
        String CHARGING = "charging";
        String DO_NOT_DISTURB = "do_not_disturb";
    }

    /**
     * Constants denotes diemsion values.
     */
    @StringDef({DimenConst.TEXT_SIZE_40_PX,
            DimenConst.TEXT_SIZE_50_PX,
            DimenConst.TEXT_SIZE_60_PX,
            DimenConst.TEXT_SIZE_75_PX})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DimenConst {
        String TEXT_SIZE_40_PX = "text_size_40_px";
        String TEXT_SIZE_50_PX = "text_size_50_px";
        String TEXT_SIZE_60_PX = "text_size_60_px";
        String TEXT_SIZE_75_PX = "text_size_75_px";
    }

    /**
     * Constants denotes color values.
     */
    @StringDef({ColorConst.COLOR_TRANSPARENT,
            ColorConst.COLOR_BACKGROUND_SECONDARY,
            ColorConst.RECENT_DETAILS_HIGHLIGHT_COLOR,
            ColorConst.RECENT_DETAILS_NORMAL_COLOR})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ColorConst {
        String COLOR_TRANSPARENT = "color_transparent";
        String COLOR_BACKGROUND_SECONDARY = "color_background_secondary";
        String RECENT_DETAILS_HIGHLIGHT_COLOR = "color_master_foreground_highlight_2";
        String RECENT_DETAILS_NORMAL_COLOR = "color_list_item_fg_text_color_1";
    }

    /**
     * PhoneConstants indicates shortcut data information tags
     */
    @StringDef({ShortcutData.CONTACT_NAME,
            ShortcutData.CONTACT_TYPE,
            ShortcutData.CONTACT_NUMBER,
            ShortcutData.DEVICE_ID,
            ShortcutData.PROFILE_ID,
            ShortcutData.CONTACT_ID,
            ShortcutData.CONTACT_POSITION,
            ShortcutData.SHORTCUT_ID
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ShortcutData {
        String CONTACT_NAME = "contact_name";
        String CONTACT_TYPE = "contact_type";
        String CONTACT_NUMBER = "contact_number";
        String DEVICE_ID = "device_id";
        String PROFILE_ID = "profile_id";
        String CONTACT_ID = "contact_id";
        String CONTACT_POSITION = "contact_position";
        String SHORTCUT_ID = "shortcut_id";
    }

    /**
     * PhoneConstants indicates shortcut actions
     */
    @StringDef({ShortcutActions.DELETE_SHORTCUT,
            ShortcutActions.ACTION_WIDGET_CLICKED,
            ShortcutActions.ACTION_WIDGET_CLICKED_NO_PHONE_CONNECTED,
            ShortcutActions.ACTION_WIDGET_CURRENT_PHONE_NOT_CONNECTED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ShortcutActions {
        String DELETE_SHORTCUT = "delete_shortcut";
        String ACTION_WIDGET_CLICKED = "ACTION_WIDGET_CLICKED";
        String ACTION_WIDGET_CLICKED_NO_PHONE_CONNECTED = "ACTION_WIDGET_CLICKED_NO_PHONE_CONNECTED";
        String ACTION_WIDGET_CURRENT_PHONE_NOT_CONNECTED = "ACTION_WIDGET_CURRENT_PHONE_NOT_CONNECTED";
    }

    /**
     * PhoneConstants indicates RemoteView properties
     */
    @StringDef({RemoteView.SET_BACKGROUND_RESOURCS,
            RemoteView.SET_ENABLED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RemoteView {
        String SET_BACKGROUND_RESOURCS = "setBackgroundResource";
        String SET_ENABLED = "setEnabled";
    }

    /**
     * Constants for popup value.
     */
    @IntDef({PhoneHmiConstants.PopupType.BTA_CONNECTION_REQUEST,
            PhoneHmiConstants.PopupType.CAR_PLAY_CONNECTION_REQUEST,
            PhoneHmiConstants.PopupType.ANDROID_AUTO_CONNECTION_REQUEST})
    public @interface PopupType {
        int BTA_CONNECTION_REQUEST = 1;
        int CAR_PLAY_CONNECTION_REQUEST = 2;
        int ANDROID_AUTO_CONNECTION_REQUEST = 3;
    }
    /**
     * Projection Profile types
     */
    @Retention(RetentionPolicy.SOURCE)
    @StringDef({ProjectionLaunchAction.CP_SHORTCUT,
            ProjectionLaunchAction.AA_SHORTCUT,
            ProjectionLaunchAction.AA_APPDRAWER})
    public @interface ProjectionLaunchAction {
        String CP_SHORTCUT = "CP_SHORTCUT_ICON";
        String AA_SHORTCUT = "AA_SHORTCUT_ICON";
        String AA_APPDRAWER = "AA_APPDRAWER_ICON";
    }

    /**
     * Constants for AA shortcut state.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({AaShortcutState.STATE_DEFAULT,
            AaShortcutState.STATE_DISCONNECTED,
            AaShortcutState.STATE_CONNECTED})
    public @interface AaShortcutState {
        int STATE_DEFAULT = -1;
        int STATE_DISCONNECTED = 0;
        int STATE_CONNECTED = 1;
    }

    /**
     * @brief Method to set and return hashmap of country and iso code.
     * @return HashMap : returns hashmap of country and iso codes.
     */

    private static HashMap<Integer, String> getCountryCodes() {
        HashMap<Integer, String> hashMapCountryCodes = new HashMap<>();
        hashMapCountryCodes.put(211, "AR");
        hashMapCountryCodes.put(10, "AU");
        hashMapCountryCodes.put(129, "AT");
        hashMapCountryCodes.put(18, "BH");
        hashMapCountryCodes.put(21, "BE");
        hashMapCountryCodes.put(25, "BO");
        hashMapCountryCodes.put(15, "BR");
        hashMapCountryCodes.put(32, "BG");
        hashMapCountryCodes.put(4, "CA");
        hashMapCountryCodes.put(45, "CL");
        hashMapCountryCodes.put(16, "CN");
        hashMapCountryCodes.put(47, "CO");
        hashMapCountryCodes.put(50, "CR");
        hashMapCountryCodes.put(51, "HR");
        hashMapCountryCodes.put(54, "CY");
        hashMapCountryCodes.put(55, "CZ");
        hashMapCountryCodes.put(56, "DK");
        hashMapCountryCodes.put(59, "DR");
        hashMapCountryCodes.put(60, "EC");
        hashMapCountryCodes.put(62, "SV");
        hashMapCountryCodes.put(65, "EE");
        hashMapCountryCodes.put(70, "FI");
        hashMapCountryCodes.put(71, "FR");
        hashMapCountryCodes.put(7, "DE");
        hashMapCountryCodes.put(80, "GR");
        hashMapCountryCodes.put(85, "GT");
        hashMapCountryCodes.put(90, "HN");
        hashMapCountryCodes.put(91, "HK");
        hashMapCountryCodes.put(92, "HU");
        hashMapCountryCodes.put(94, "IN");
        hashMapCountryCodes.put(98, "IE");
        hashMapCountryCodes.put(99, "IL");
        hashMapCountryCodes.put(100, "IT");
        hashMapCountryCodes.put(6, "JP");
        hashMapCountryCodes.put(108, "KW");
        hashMapCountryCodes.put(111, "LV");
        hashMapCountryCodes.put(112, "LB");
        hashMapCountryCodes.put(116, "LT");
        hashMapCountryCodes.put(220, "LU");
        hashMapCountryCodes.put(9, "MY");
        hashMapCountryCodes.put(123, "MT");
        hashMapCountryCodes.put(14, "MX");
        hashMapCountryCodes.put(140, "NL");
        hashMapCountryCodes.put(143, "NZ");
        hashMapCountryCodes.put(144, "NI");
        hashMapCountryCodes.put(148, "NO");
        hashMapCountryCodes.put(149, "OM");
        hashMapCountryCodes.put(151, "PA");
        hashMapCountryCodes.put(153, "PY");
        hashMapCountryCodes.put(154, "PE");
        hashMapCountryCodes.put(157, "PL");
        hashMapCountryCodes.put(158, "PT");
        hashMapCountryCodes.put(159, "PR");
        hashMapCountryCodes.put(176, "KR");
        hashMapCountryCodes.put(161, "RO");
        hashMapCountryCodes.put(162, "RU");
        hashMapCountryCodes.put(165, "SA");
        hashMapCountryCodes.put(170, "SG");
        hashMapCountryCodes.put(171, "SK");
        hashMapCountryCodes.put(172, "SI");
        hashMapCountryCodes.put(175, "ZA");
        hashMapCountryCodes.put(177, "ES");
        hashMapCountryCodes.put(187, "SE");
        hashMapCountryCodes.put(8, "CH");
        hashMapCountryCodes.put(190, "TW");
        hashMapCountryCodes.put(193, "TH");
        hashMapCountryCodes.put(198, "TR");
        hashMapCountryCodes.put(204, "AE");
        hashMapCountryCodes.put(5, "GB");
        hashMapCountryCodes.put(2, "US");
        hashMapCountryCodes.put(207, "UY");
        hashMapCountryCodes.put(13, "VE");
        hashMapCountryCodes.put(0, "00");
        hashMapCountryCodes.put(206, "AL");
        hashMapCountryCodes.put(3, "DZ");
        hashMapCountryCodes.put(39, "AS");
        hashMapCountryCodes.put(205, "AD");
        hashMapCountryCodes.put(103, "AO");
        hashMapCountryCodes.put(77, "AI");
        hashMapCountryCodes.put(188, "AQ");
        hashMapCountryCodes.put(120, "AG");
        hashMapCountryCodes.put(95, "AM");
        hashMapCountryCodes.put(12, "AW");
        hashMapCountryCodes.put(28, "AZ");
        hashMapCountryCodes.put(46, " PT");
        hashMapCountryCodes.put(61, "BS");
        hashMapCountryCodes.put(19, "BB");
        hashMapCountryCodes.put(20, "BY");
        hashMapCountryCodes.put(22, "BZ");
        hashMapCountryCodes.put(23, "BJ");
        hashMapCountryCodes.put(24, "BM");
        hashMapCountryCodes.put(36, "BT");
        hashMapCountryCodes.put(26, "BA");
        hashMapCountryCodes.put(27, "BW");
        hashMapCountryCodes.put(29, "IO");
        hashMapCountryCodes.put(30, "VG");
        hashMapCountryCodes.put(31, "BN");
        hashMapCountryCodes.put(33, "BF");
        hashMapCountryCodes.put(34, "MM");
        hashMapCountryCodes.put(35, "BI");
        hashMapCountryCodes.put(37, "KH");
        hashMapCountryCodes.put(38, "CM");
        hashMapCountryCodes.put(40, "ES");
        hashMapCountryCodes.put(41, "CV");
        hashMapCountryCodes.put(42, "KY");
        hashMapCountryCodes.put(43, "CF");
        hashMapCountryCodes.put(53, "EA");
        hashMapCountryCodes.put(44, "TD");
        hashMapCountryCodes.put(48, "KM");
        hashMapCountryCodes.put(49, "CD");
        hashMapCountryCodes.put(52, "CU");
        hashMapCountryCodes.put(58, "DM");
        hashMapCountryCodes.put(17, "EG");
        hashMapCountryCodes.put(63, "GQ");
        hashMapCountryCodes.put(64, "ER");
        hashMapCountryCodes.put(66, "ET");
        hashMapCountryCodes.put(67, "FO");
        hashMapCountryCodes.put(68, "FK");
        hashMapCountryCodes.put(69, "FJ");
        hashMapCountryCodes.put(72, "GF");
        hashMapCountryCodes.put(73, "PF");
        hashMapCountryCodes.put(74, "GA");
        hashMapCountryCodes.put(75, "GM");
        hashMapCountryCodes.put(76, "GE");
        hashMapCountryCodes.put(78, "GH");
        hashMapCountryCodes.put(79, "GI");
        hashMapCountryCodes.put(81, "GL");
        hashMapCountryCodes.put(82, "GD");
        hashMapCountryCodes.put(83, "GP");
        hashMapCountryCodes.put(84, "GU");
        hashMapCountryCodes.put(86, "GN");
        hashMapCountryCodes.put(87, "GW");
        hashMapCountryCodes.put(88, "GY");
        hashMapCountryCodes.put(89, "HT");
        hashMapCountryCodes.put(93, "IS");
        hashMapCountryCodes.put(11, "ID");
        hashMapCountryCodes.put(96, "IR");
        hashMapCountryCodes.put(97, "IQ");
        hashMapCountryCodes.put(101, "CI");
        hashMapCountryCodes.put(102, "JM");
        hashMapCountryCodes.put(104, "JO");
        hashMapCountryCodes.put(105, "KZ");
        hashMapCountryCodes.put(106, "KE");
        hashMapCountryCodes.put(107, "KI");
        hashMapCountryCodes.put(109, "KG");
        hashMapCountryCodes.put(110, "LA");
        hashMapCountryCodes.put(113, "LS");
        hashMapCountryCodes.put(114, "LR");
        hashMapCountryCodes.put(115, "LY");
        hashMapCountryCodes.put(222, "LI");
        hashMapCountryCodes.put(117, "MO");
        hashMapCountryCodes.put(223, "MK");
        hashMapCountryCodes.put(118, "MG");
        hashMapCountryCodes.put(119, "MW");
        hashMapCountryCodes.put(121, "MV");
        hashMapCountryCodes.put(122, "ML");
        hashMapCountryCodes.put(124, "MH");
        hashMapCountryCodes.put(125, "MQ");
        hashMapCountryCodes.put(126, "MR");
        hashMapCountryCodes.put(127, "MU");
        hashMapCountryCodes.put(128, "YT");
        hashMapCountryCodes.put(130, "FM");
        hashMapCountryCodes.put(132, "MD");
        hashMapCountryCodes.put(133, "MC");
        hashMapCountryCodes.put(134, "MN");
        hashMapCountryCodes.put(224, "ME");
        hashMapCountryCodes.put(135, "MA");
        hashMapCountryCodes.put(136, "MZ");
        hashMapCountryCodes.put(137, "NA");
        hashMapCountryCodes.put(138, "NR");
        hashMapCountryCodes.put(139, "NP");
        hashMapCountryCodes.put(141, "CW");
        hashMapCountryCodes.put(142, "NC");
        hashMapCountryCodes.put(145, "NE");
        hashMapCountryCodes.put(146, "NG");
        hashMapCountryCodes.put(147, "KP");
        hashMapCountryCodes.put(150, "PK");
        hashMapCountryCodes.put(152, "PG");
        hashMapCountryCodes.put(155, "PH");
        hashMapCountryCodes.put(156, "PN");
        hashMapCountryCodes.put(160, "QA");
        hashMapCountryCodes.put(226, "SS");
        hashMapCountryCodes.put(221, "RE");
        hashMapCountryCodes.put(163, "RW");
        hashMapCountryCodes.put(164, "ST");
        hashMapCountryCodes.put(166, "SN");
        hashMapCountryCodes.put(167, "RS");
        hashMapCountryCodes.put(168, "SC");
        hashMapCountryCodes.put(169, "SL");
        hashMapCountryCodes.put(173, "SB");
        hashMapCountryCodes.put(174, "SO");
        hashMapCountryCodes.put(178, "LK");
        hashMapCountryCodes.put(179, "KN");
        hashMapCountryCodes.put(180, "LC");
        hashMapCountryCodes.put(181, "PM");
        hashMapCountryCodes.put(182, "VI");
        hashMapCountryCodes.put(183, "VC");
        hashMapCountryCodes.put(184, "SD");
        hashMapCountryCodes.put(185, "SR");
        hashMapCountryCodes.put(186, "SZ");
        hashMapCountryCodes.put(189, "SY");
        hashMapCountryCodes.put(191, "TJ");
        hashMapCountryCodes.put(192, "TZ");
        hashMapCountryCodes.put(194, "TG");
        hashMapCountryCodes.put(195, "TO");
        hashMapCountryCodes.put(196, "TT");
        hashMapCountryCodes.put(197, "TN");
        hashMapCountryCodes.put(199, "TM");
        hashMapCountryCodes.put(200, "TC");
        hashMapCountryCodes.put(201, "TV");
        hashMapCountryCodes.put(202, "UG");
        hashMapCountryCodes.put(203, "UA");
        hashMapCountryCodes.put(208, "UZ");
        hashMapCountryCodes.put(209, "VU");
        hashMapCountryCodes.put(210, "VA");
        hashMapCountryCodes.put(212, "VN");
        hashMapCountryCodes.put(213, "WF");
        hashMapCountryCodes.put(214, "WS");
        hashMapCountryCodes.put(215, "YE");
        hashMapCountryCodes.put(217, "ZR");
        hashMapCountryCodes.put(218, "ZM");
        hashMapCountryCodes.put(219, "ZW");
        return hashMapCountryCodes;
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

}
