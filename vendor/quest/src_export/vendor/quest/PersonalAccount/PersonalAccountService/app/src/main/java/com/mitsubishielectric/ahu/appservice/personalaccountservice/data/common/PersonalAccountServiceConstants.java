/**
 * @file PersonalAccountServiceConstants.java
 * @brief This constant class is defines account service values.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common;

import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_CATEGORY_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_CATEGORY_TYPE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_FIRST_RESOURCE_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_SECOND_RESOURCE_ID;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.io.InputStream;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;
import java.util.List;


/**
 * @brief Constants class is defines account service values.
 */
public final class PersonalAccountServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "AccountService";
    public static final String TAG_PF = "AccountService_Pf";

    /**
     * Popup constants.
     */
    public static final String ACTION_WELCOME_POPUP = "com.personalaccount.action.WELCOME_POPUP";
    public static final String ACTION_FINISH_HMI = "com.personalaccount.action.FINISH_HMI";
    public static final String PERSONAL_ACCOUNT_DATA_KEY = "KEY_PERSONAL_ACCOUNT_DATA";
    public static final String AVATAR_SHAPE_KEY = "KEY_AVATAR_SHAPE_SQUARE";
    public static final String ACTION_CLEAR_POPUP = "com.personalaccount.action.CLEAR_WELCOME_POPUP";
    public static final String ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP =
            "com.personalaccount.action.MEMORY_SEAT_CHANGE_POPUP";
    public static final String ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP =
            "com.personalaccount.action.MEMORY_SEAT_RECALL_POPUP";
    public static final String DEFAULT_ACCOUNT_NAME = "";
    public static final String KEY_SELECTED_MEMORY_SEAT = "KEY_SELECTED_MEMORY_SEAT";
    public static final String IC_PROFILE_LOCKED_56 = "ic_profile_locked_56";
    public static final String IC_VALET_MODE = "graphics_avatar_valet";
    public static final String IC_PROFILE_56 = "ic_profile_56";
    public static final String GRAPHICS_PA_AVATAR_1 = "graphics_pa_avatar_1";
    public static final String RESOURSE_TYPE_STRING = "string";
    public static final String COMMON_RESOURCES = "hmi.common.resources";
    public static final String HMI_RTN_ACTION = "com.fca.Uconnect.CommonApp.ACTION_HMI_RTN";
    public static final String HMI_RTN_REQUEST_CODE_KEY = "com.fca.Uconnect.CommonApp.extra.REQUEST_CODE";
    public static final String HMI_RTN_CALLBACK_CODE_KEY = "com.fca.Uconnect.CommonApp.extra.CALLBACK";
    public static final String ACTION_PASSENGER_MEMORY_SEAT_POPUP =
            "com.personalaccount.action.PASSENGER_MEMORY_SEAT_POPUP";


    /**
     * Constant to denote a space.
     */
    public static final String KEY_WITH_SPACE = " ";

    /**
     * Constant to denote empty space.
     */
    public static final String KEY_WITHOUT_SPACE = "";

    /**
     * The projection activity name.
     */
    public static final String PROJECTION_ACTIVITY_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";

    /**
     * Personal Account activity name
     */
    public static final String PERSONAL_ACCOUNT_ACTIVITY_NAME = "com.mitsubishielectric.ahu.app.personalaccount";

    /**
     * Package name of account service.
     */
    public static final String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.personalaccountservice"
            + ".PersonalAccountService";

    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService";

    /**
     * Constant for keeping the avatar raw file name.
     */
    public static final String AVATAR_RAW_FILE = "avatar_custom";

    /**
     * Constant to indicate zero starting index of a loop.
     */
    public static final int INVALID_VALUE = 0;

    /**
     * Constant to indicate profile switch delay
     */
    public static final int PROFILE_SWITCH_DELAY = 1000;

    /**
     * Constant to indicate zero starting index of a loop.
     */
    public static final int STARTING_INDEX_ZERO = 0;

    /**
     * Constant to indicate one starting index of a loop.
     */
    public static final int STARTING_INDEX_ONE = 1;

    /**
     * Constant to indicate default pop up size.
     */
    public static final int DEFAULT_POP_UP_SIZE = 1;

    /**
     * Constant to indicate default avatar
     */
    public static final int DEFAULT_AVATAR = 1;

    /**
     * Constant to indicate default avatar
     */
    public static final int DEFAULT_AVATAR_TWO = 2;

    /**
     * Constant to indicate default memory seat.
     */
    public static final int DEFAULT_MEMORY_SEAT = 0;

    /**
     * Constant to indicate first memory seat.
     */
    public static final int FIRST_MEMORY_SEAT = 1;

    /**
     * Constant to indicate selected true.
     */
    public static final int SELECTED_TRUE = 1;

    /**
     * Constant to indicate selected false.
     */
    public static final int SELECTED_FALSE = 0;

    /**
     * Constant to indicate invalid count
     */
    public static final int INVALID_COUNT = 0;

    /**
     * Constant to indicate invalid account id
     */
    public static final int INVALID_ACCOUNT_ID = 0;

    /**
     * Constant to indicate invalid memory seat
     */
    public static final int INVALID_MEMORY_SEAT = 0;

    /**
     * Version of personal account Database version.
     */
    public static final int DATABASE_VERSION = 2;

    /**
     * Constant to indicate failure of database operation.
     */
    public static final int DB_FAILURE = 0;

    /**
     * Constant to denote invalid module id
     */
    public static final int INVALID_MODULE = -1;

    /**
     * Constant to denote media module
     */
    public static final int MODULE_MEDIA = 1;

    /**
     * Constant to denote phone module
     */
    public static final int MODULE_PHONE = 2;

    /**
     * Constant to denote account data
     */
    public static final int ACCOUNT_DATA = 3;

    /**
     * Constant to denote anti theft
     */
    public static final int MODULE_ANTI_THEFT = 4;

    /**
     * Constant to denote camera
     */
    public static final int MODULE_CAMERA = 5;

    /**
     * Constant to denote compass
     */
    public static final int MODULE_COMPASS = 6;

    /**
     * Constant to denote dealer mode
     */
    public static final int MODULE_DEAL_MODE = 7;

    /**
     * Constant to denote engineering mode
     */
    public static final int MODULE_ENG_MODE = 8;

    /**
     * Constant to denote radio
     */
    public static final int MODULE_RADIO = 9;

    /**
     * Constant to denote software update
     */
    public static final int MODULE_SW_UPDATE = 10;

    /**
     * Constant to denote vehicle
     */
    public static final int MODULE_VEHICLE = 11;

    /**
     * Constant to denote launcher
     */
    public static final int MODULE_LAUNCHER = 12;

    /**
     * Constant to denote menu bar
     */
    public static final int MODULE_MENU_BAR = 13;

    /**
     * Constant to denote app drawer
     */
    public static final int MODULE_APP_DRAWER = 14;

    /**
     * Constant to denote status bar
     */
    public static final int MODULE_STATUS_BAR = 15;

    /**
     * Constant to denote navigation bar module
     */
    public static final int MODULE_NAVIGATION = 16;

    /**
     * Constant to denote connected profile vehicle service module
     */
    public static final int CONNECTED_PROFILE_MODULE_VEHICLE_SERVICE = 30;

    /**
     * Constant to denote connected profile siriusxm module
     */
    public static final int CONNECTED_PROFILE_MODULE_SIRIUSXM = 31;

    /**
     * Constant to denote event notification manager bar module
     */
    public static final int MODULE_EVENT_NOTIFICATION_MANAGER = 17;

    /**
     * Constant to denote cloud module
     */
    public static final int MODULE_SECOND_PARTY_APP = 18;

    /**
     * Constant to indicate default profile count zero.
     */
    public static final int DEFAULT_PROFILE_COUNT_ZERO = 0;

    /**
     * Constant to indicate default profile count one.
     */
    public static final int DEFAULT_PROFILE_COUNT_ONE = 1;

    /**
     * Constant to indicate default profile count TWO.
     */
    public static final int DEFAULT_PROFILE_COUNT_TWO = 2;


    /**
     * Constant to indicate cloud account connected.
     */
    public static final int EVENT_CPA_CONNECTED = 2;

    /**
     * Constant to indicate invalid event status.
     */
    public static final int INVALID_EVENT_STATUS = -1;


    /**
     * Name of personal account database.
     */
    public static final String DATABASE_NAME = "account_database";

    /**
     * Constant to indicate name of account preference.
     */
    public static final String ACCOUNT_PREFERENCE = "account_pref";

    /**
     * Constant to indicate name of util preference.
     */
    public static final String UTIL_PREFERENCE = "util_pref";

    /**
     * Constant to indicate name of common preference.
     */
    public static final String COMMON_PREFERENCE = "common_pref";

    /**
     * Constant to indicate active history tag in shared preference.
     */
    public static final String ACTIVE_HISTORY = "active_history";

    /**
     * Constant to indicate valet pin number tag in shared preference.
     */
    public static final String VALET_PIN_NUMBER = "valet_pin_number";

    /**
     * Constant to indicate valet mode status tag in shared preference
     */
    public static final String VALET_MODE_STATUS = "valet_mode_status";

    /**
     * Constant to indicate valet mode timer time remaining tag in shared preference
     */
    public static final String TIME_REMAINING = "time_remaining";

    /**
     * Constant to indicate profile save recall in shared preference
     */
    public static final String PROFILE_SAVE_RECALL = "profile_save_recall";

    /**
     * Constant to indicate restore default setting req in shared preference
     */
    public static final String RESTORE_DEFAULT_SETTING_REQ = "restore_default_setting_req";

    /**
     * Constant to indicate clear personal data req in shared preference
     */
    public static final String CLEAR_PERSONAL_DATA_REQ = "clear_personal_data_req";

    /**
     * Constant to indicate account order tag in shared preference.
     */
    public static final String ACCOUNT_ORDER = "account_order";

    /**
     * Constant value returned if valet mode preference does not exist.
     */
    public static final int VALET_MODE_STATUS_DEF_VALUE = 0;

    /**
     * Constant to denote ACCOUNT_SWITCH_NOT_COMPLETED
     */
    public static final int ACCOUNT_SWITCH_NOT_COMPLETED = 0;

    /**
     * Constant to denote ACCOUNT_SWITCH_COMPLETED
     */
    public static final int ACCOUNT_SWITCH_COMPLETED = 1;

    /**
     * Constant value returned if timer remaining preferences does not exist
     */
    public static final int TIME_REMAINING_DEF_VALUE = 0;

    /**
     * Constant to indicate shared preference mode.
     */
    public static final int PRIVATE_MODE = 0;

    /**
     * Constant to indicate default active account name.
     */
    public static final int DEFAULT_ACTIVE_ACCOUNT = 1;

    /**
     * Constant to indicate default active account name.
     */
    public static final int DEFAULT_ACTIVE_SECOND_ACCOUNT = 2;

    /**
     * Constant to indicate last index of active account array.
     */
    public static final int ACTIVE_ACCOUNT_LAST_INDEX = 0;

    /**
     * Constant to indicate starting index of account list
     */
    public static final int STARTING_INDEX_ACCOUNT_LIST = 0;

    /**
     * Constant to indicate starting index of account order
     */
    public static final int STARTING_INDEX_ACCOUNT_ORDER = 0;

    /**
     * Constant to indicate name of account details table.
     */
    public static final String TABLE_NAME_ACCOUNT_DETAILS = "account_details";

    /**
     * Constant to indicate welcome popup size column in account details table.
     */
    public static final String COLUMN_POPUP_SIZE = "popup_size";

    /**
     * Constant to indicate memory seat column in account details table.
     */
    public static final String COLUMN_MEMORY_SEAT_POSITION = "memory_seat_position";

    /**
     * Constant to indicate column for account status
     */
    public static final String COLUMN_ACCOUNT_STATUS = "account_status";

    /**
     * Constant to indicate column for account status
     */
    public static final String COLUMN_TUTORIAL_STATUS = "tutorial_status";

    /**
     * Constant to indicate column for Cloud Connect status
     */
    public static final String COLUMN_CPA_STATUS = "cpa_status";

    /**
     * Constant to indicate avatar table.
     */
    public static final String TABLE_NAME_AVATAR = "avatar";

    /**
     * Constant to indicate avatar id column.
     */
    public static final String COLUMN_AVATAR_ID = "avatar_id";

    /**
     * Constant to indicate avatar id column.
     */
    public static final String TEXT_ICONS = "pa_avatar_text_icons";

    public static final String CATEGORY_TYPE = "category_type";
    public static final String TEXT_VALUE = "text";
    public static final String ICON_VALUE = "icon";


    /**
     * Constant to indicate no memory seat.
     */
    public static final int NO_MEMORY_SEAT = 0;

    /**
     * Constant to denote open square bracket
     */
    public static final String OPEN_SQUARE_BRACKET = "\\[";

    /**
     * Constant to denote closed square bracket
     */
    public static final String CLOSE_SQUARE_BRACKET = "\\]";

    /**
     * Constant to denote empty string
     */
    public static final String EMPTY_STRING = "";

    /**
     * Constant to indicate a comma with space
     */
    public static final String COMMA_WITH_SPACE = ", ";

    /**
     * Constant to indicate account table empty.
     */
    public static final int ACCOUNT_TABLE_EMPTY = 0;

    /**
     * Constant to indicate account table one.
     */
    public static final int ACCOUNT_TABLE_ONE = 1;

    /**
     * Constant to indicate account table two.
     */
    public static final int ACCOUNT_TABLE_TWO = 2;

    /**
     * Constant to indicate restriction state change notify
     */
    public static final int NOTIFY_RESTRICTION_STATE_CHANGE = 1;

    /**
     * Constant to indicate account property change notify
     */
    public static final int NOTIFY_ACCOUNT_PROPERTY_CHANGE = 2;

    /**
     * Constant to indicate judgment type key
     */
    public static final String KEY_JUDGEMENT_TYPE = "KEY_JUDGEMENT_TYPE";

    /**
     * Constant to indicate personal account property name key
     */
    public static final String KEY_ACCOUNT_PROPERTY_NAME = "KEY_ACCOUNT_PROPERTY_NAME";

    /**
     * Constant to indicate personal account property value key
     */
    public static final String KEY_PROPERTY_VALUE = "KEY_PROPERTY_VALUE";

    /**
     * Constant to indicate account id key
     */
    public static final String KEY_ACCOUNT_ID = "KEY_ACCOUNT_ID";

    /**
     * Constant to indicate last deleted account id key
     */
    public static final String KEY_DELETED_ACCOUNT_ID = "KEY_DELETED_ACCOUNT_ID";

    /**
     * Constant to indicate last deleted account id key
     */
    public static final String KEY_NEW_ACCOUNT_ID = "KEY_NEW_ACCOUNT_ID";

    /**
     * Constant to indicate restriction state key
     */
    public static final String KEY_RESTRICTION_STATE = "KEY_RESTRICTION_STATE";

    /**
     * Constant to indicate event notification key
     */
    public static final String KEY_EVENT_NOTIFICATION = "KEY_EVENT_NOTIFICATION";

    /**
     * Constant to indicate avatar type column in avatar table
     */
    public static final String COLUMN_AVATAR_TYPE = "avatar_type";

    /**
     * Constant to indicate driver1_id tag in shared preference.
     */
    public static final String DRIVER_ONE_ID = "driver_one_id";

    /**
     * Constant to indicate driver2_id tag in shared preference.
     */
    public static final String DRIVER_TWO_ID = "driver_two_id";

    /**
     * Constant to indicate default account id 2.
     */
    public static final int DEFAULT_ACCOUNT_ID_TWO = 2;

    /**
     * Constant to indicate default account id 1.
     */
    public static final int DEFAULT_ACCOUNT_ID_ONE = 1;

    /**
     * Constant to valet id
     */
    public static final int VALET_ACCOUT_ID = 6;

    /**
     * Constant to indicate that where from db reInitialize called.
     */
    public static final String RE_INITIALIZE_DB_FROM_UPDATE_FN = "update";

    /**
     * Constant to indicate that where from db reInitialize called.
     */
    public static final String RE_INITIALIZE_DB_FROM_UPDATE_SAVE_FN = "update_save";

    /**
     * Constant to indicate that where from db reInitialize called.
     */
    public static final String RE_INITIALIZE_DB_FROM_QUERY_FN = "query";

    /**
     * Constant to indicate that where from db reInitialize called.
     */
    public static final String RE_INITIALIZE_DB_FROM_GET_VALUE_FROM_DB_FN = "getValueFromDb";

    /**
     * Constant to indicate active request values
     */
    public static final int ACTIVE_REQUEST = 0x01;

    /**
     * Constant to indicate inactive request values
     */
    public static final int NOT_ACTIVE_REQUEST = 0x00;

    /**
     * Constant to indicate active flag for ClearPersonalData / RestoreDefaultSetting
     */
    public static final int ACTIVE = 1;

    /**
     * Constant to indicate inactive flag for ClearPersonalData / RestoreDefaultSetting
     */
    public static final int IN_ACTIVE = 0;

    /**
     * Constant to indicate max data length for clear restore signal.
     */
    public static final int MAX_DATA_CLEAR_RESTORE = 5;

    /**
     * Constant to indicate min data length for clear restore signal.
     */
    public static final int MIN_DATA_CLEAR_RESTORE = 4;

    /**
     * Constant to indicate no action flag for ProfileSaveRecall
     */
    public static final int NO_ACTION = 0;

    /**
     * Constant to indicate Acknowledgement status OK
     */
    public static final int ACK_OK = 2;

    /**
     * Constant to indicate Acknowledgement status KO
     */
    public static final int ACK_KO = 1;

    /**
     * Constant to indicate save profile flag for ProfileSaveRecall
     */
    public static final int SAVE_PROFILE = 1;

    /**
     * Constant to indicate recall profile flag for ProfileSaveRecall
     */
    public static final int RECALL_PROFILE = 2;

    /**
     * Constant to indicate delete profile flag for ProfileSaveRecall
     */
    public static final int DELETE_PROFILE = 3;

    /**
     * Constants to denote exporting/restoring of database value.
     */
    public static final String RESTORING_SETTINGS_DATA_SUCCESS = "RESTORING_SETTINGS_DATA_SUCCESS ";
    public static final String CLEAR_SETTINGS_DATA_FAILURE = "CLEAR_SETTINGS_DATA_FAILURE ";
    public static final String INSERTION_SETTINGS_DATA_FAILURE = "INSERTION_SETTINGS_DATA_FAILURE";
    public static final long INVALID_INSERTION_VALUE = -1;
    public static final String CLEAR_ACCOUNT_DATA_FAILURE = "CLEAR_ACCOUNT_DATA_FAILURE ";
    public static final String RESTORE_ACCOUNT_DATA_SUCCESS = "RESTORE_ACCOUNT_DATA_SUCCESS ";
    public static final String INSERTION_ACCOUNT_DATA_FAILURE = "INSERTION_ACCOUNT_DATA_FAILURE ";
    public static final String SAVE_SHARED_PREF_SUCCESS = "SAVE_SHARED_PREF_SUCCESS ";
    public static final String SAVE_SHARED_PREF_FAILURE = "SAVE_SHARED_PREF_FAILURE ";
    public static final String TAG_ACCOUNT_NAME = "account_name";
    public static final String TAG_ACCOUNT_ID = "account_id";
    public static final String TAG_AVATAR_ID = "avatar_id";
    public static final String TAG_POPUP_SIZE = "popup_size";
    public static final String TAG_MEMORY_SEAT_POSITION = "memory_seat_position";
    public static final String TAG_ACCOUNT_STATUS = "account_status";
    public static final String TAG_DATA_KEY = "data_key";
    public static final String TAG_MODULE_ID = "module_id";
    public static final String TAG_DATA_VALUE = "data_value";
    public static final String TAG_ACCOUNT_ORDER = "account_order";
    public static final String TAG_ACCOUNT_HISTORY = "account_history";
    public static final String RESTORE_ACCOUNT_DATA_NULL = "RESTORE_ACCOUNT_DATA_NULL";
    public static final String RESTORE_SETTINGS_DATA_NULL = "RESTORE_SETTINGS_DATA_NULL";
    /**
     * Variable to store the store vehicle language key.
     */
    public static final String LANGUAGE_KEY = "100";

    /**
     * Variable that denotes the SSS Hour Format key.
     */
    public static final String HOUR_FORMAT_KEY = "160";

    /**
     * Constant to indicate account data table
     */
    public static final String TABLE_NAME_ACCOUNT_DATA = "account_data";

    /**
     * Constant to indicate cloud account data table
     */
    public static final String TABLE_NAME_CLOUD_ACCOUNT_DATA = "second_party_app_account_data";

    /**
     * Constant to indicate module id column in account data table
     */
    public static final String COLUMN_MODULE_ID = "module_id";

    /**
     * Constant to denote default account id
     */
    public static final int DEFAULT_ACCOUNT_ID = 1;
    /**
     * Constant to denote default second account id
     */
    public static final int DEFAULT_SECOND_ACCOUNT_ID = 2;
    /**
     * Constant to denote default account id
     */
    public static final int INVALID_LANG_ID = -1;

    /**
     * Constant to denote default second account name
     */
    public static final String DEFAULT_SECOND_ACCOUNT_NAME = " ";

    /**
     * Constant for invalid popup receipt number.
     */
    public static final int INVALID_RECEIPT_NUMBER = -1;

    /**
     * Constant for determining the base of scroll value
     */
    public static final int DEFAULT_SCROLL = 0;

    /**
     * Constants to denote the clear database value status.
     */
    public static final int OPERATION_SUCCESS = 1;
    public static final int OPERATION_FAILURE = 0;

    /**
     * Constants to denote the clear arrayMap value status.
     */
    public static final int CLEAR_MAP_SUCCESS = 1;
    public static final int CLEAR_MAP_FAILURE = 0;

    /**
     * Constants to denote WL vehicle second account.
     */
    public static final int WL_SECOND_ACCOUNT = 2;

    /**
     * Constants to denote WL vehicle account count.
     */
    public static final int WL_ACCOUNT_COUNT = 2;

    /**
     * Constants to denote WL vehicle DEFAULT account ZERO.
     */
    public static final int WL_ACCOUNT_ZERO = 0;

    /**
     * Constants to denote WL vehicle DEFAULT account ONE.
     */
    public static final int WL_ACCOUNT_ONE = 1;

    /**
     * Constants to denote WL vehicle DEFAULT account TWO.
     */
    public static final int WL_ACCOUNT_TWO = 2;

    /**
     * Constants to denote NOTIFY_RECALL_RESPONSE.
     */
    public static final int NOTIFY_RECALL_RESPONSE = 0x81;

    /**
     * Constants to denote notifyPassengerActionResponse.
     */
    public static final int NOTIFY_PASSENGER_ACTION_RESPONSE = 0x02;

    /**
     * Constants to denote NOTIFY_DRIVER_ACTION_RESPONSE.
     */
    public static final int NOTIFY_DRIVER_ACTION_RESPONSE = 0x01;

    /**
     * Constants to denote NOTIFY_DEFAULT_ACTION_RESPONSE.
     */
    public static final int NOTIFY_DEFAULT_ACTION_RESPONSE = 0x00;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_TWENTY = 20;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_TWELVE = 12;
    /**
     * Constants to denote DATA_VALUE_THIRTEEN.
     */
    public static final int DATA_VALUE_THIRTEEN = 13;

    /**
     * Constants to denote DATA VALUE ELEVEN.
     */
    public static final int DATA_VALUE_ELEVEN = 11;

    /**
     * Constants to denote DATA_VALUE_HUNDREDTWELVE
     */
    public static final int DATA_VALUE_HUNDREDTWELVE = 112;

    /**
     * Constants to denote DATA_VALUE_HUNDREDONE
     */
    public static final int DATA_VALUE_HUNDREDONE = 101;

    /**
     * Constants to denote DATA_VALUE_HUNDREDTWO
     */
    public static final int DATA_VALUE_HUNDREDTWO = 102;

    /**
     * Constants to denote DATA_VALUE_FORTEEN.
     */
    public static final int DATA_VALUE_FORTEEN = 14;

    /**
     * Constants to denote DATA VALUE FIFTEEN.
     */
    public static final int DATA_VALUE_FIFTEEN = 15;

    /**
     * Constants to denote DATA VALUE FIFTEEN.
     */
    public static final int DATA_VALUE_FIFTYTHREE = 53;


    /**
     * Constants to denote DATA VALUE ONEHUNDEDSEVEN.
     */
    public static final int DATA_VALUE_ONESEVEN = 107;


    /**
     * Constants to denote DATA VALUE TWO.
     */
    public static final int DATA_VALUE_TWO = 2;

    /**
     * Constants to denote DATA VALUE TWOFIFTYFIVE.
     */
    public static final int DATA_VALUE_TWOFIFTYFIVE = 255;

    /**
     * Constants to denote DATA VALUE INVALID AVATAR.
     */
    public static final int DATA_VALUE_INVALIDACATAR = 1555;

    /**
     * Constants to denote KEEP CURRENT.
     */
    public static final int DATA_VALUE_KEEP_CURRENT = 1000000;

    /**
     * Constants to denote DATA VALUE AVR AVATAR.
     */
    public static final int AVR = 5000000;


    /**
     * Constants to denote DATA VALUE HUNDRED.
     */
    public static final int HUNDRED = 100;

    /**
     * Constants to denote DATA VALUE THREE.
     */
    public static final int DATA_VALUE_THREE = 3;

    /**
     * Constants to denote DATA VALUE FOUR.
     */
    public static final int DATA_VALUE_FOUR = 4;


    /**
     * Constants to denote DATA VALUE TEN.
     */
    public static final int DATA_VALUE_TEN = 10;


    /**
     * Constants to denote DATA VALUE FIVE.
     */
    public static final int DATA_VALUE_FIVE = 5;

    /**
     * Constants to denote DATA VALUE SIX.
     */
    public static final int DATA_VALUE_SIX = 6;

    /**
     * Constants to denote DATA VALUE SEVEN.
     */
    public static final int DATA_VALUE_SEVEN = 7;

    /**
     * Constants to denote DATA VALUE SEVEN.
     */
    public static final int DATA_VALUE_SEVENTEEN = 17;

    /**
     * Constants to denote DATA VALUE EIGHT.
     */
    public static final int DATA_VALUE_EIGHT = 8;
    /**
     * Constants to denote DATA VALUE NINE.
     */
    public static final int DATA_VALUE_NINE = 9;

    /**
     * Constants to denote DATA VALUE THREE.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote INVALID DATA VALUE.
     */
    public static final int INVALID_DATA_VALUE = -1;

    /**
     * Constants to denote LANGUAGE SET TWO.
     */
    public static final int LANGUAGE_SET_TWO = 2;

    /**
     * Constant to indicate account id column of accountData table.
     */
    public static final String COLUMN_ACCOUNT_DATA_ACCOUNT_ID = "account_id";

    /**
     * Constant to indicate module id column of accountData table.
     */
    public static final String COLUMN_ACCOUNT_DATA_MODULE_ID = "module_id";

    /**
     * Constant to indicate data key column of accountData table.
     */
    public static final String COLUMN_ACCOUNT_DATA_DATA_KEY = "data_key";

    /**
     * Constant to indicate data value column of accountData table.
     */
    public static final String COLUMN_ACCOUNT_DATA_DATA_VALUE = "data_value";


    /**
     * Constants to denote delay in milliseconds before task is to be executed.
     */
    public static final int DELAY_BEFORE_TASK_EXECUTION = 0;

    /**
     * Constants to denote time in milliseconds between successive task executions.
     */
    public static final int DELAY_BETWEEN_TASK_EXECUTION = 2000;
    /**
     * Constants to denote time in milliseconds before task executions.
     */
    public static final int DELAY_BEFORE_TASK_EXECUTION_FOR_NOT_PRESSED = 150;
    /**
     * Constants to denote time in milliseconds between successive task executions.
     */
    public static final int DELAY_BETWEEN_TASK_EXECUTION_FOR_NOT_PRESSED = 1;

    /**
     * Constants to denote timeout for cloud data processing.
     */
    public static final int TIME_OUT_FOR_CLOUD_DATA = 40000;

    /**
     * Delay for welcome popup showing
     */
    public static final int DELAY_BEFORE_WELCOME_POPUP = 4000;

    /**
     * Constants to denote the boolean status.
     */
    public static final boolean OPERATION_TRUE = true;
    public static final boolean OPERATION_FALSE = false;


    /**
     * Constants to denote time in milliseconds between successive task executions.
     */
    public static final int DELAY_FOR_CLEAR_PERSONALDATA = 50;

    /**
     * Constants to denote memory recall from all profile screen.
     */
    public static final int ALL_PROFILE_SCREEN = 1;

    /**
     * Constants to denote memory recall from edit profile screen.
     */
    public static final int EDIT_PROFILE_SCREEN = 2;

    /**
     * Constants to denote last active profile screen.
     */
    public static final String LAST_ACTIVE_PROFILE_SCREEN = "last_active_profile_screen";

    /**
     * Constants to denote last active profile screen.
     */
    public static final String LAST_KNOWN_COUNTRY_CODE = "last_known_country_code";

    /**
     * Constants to denote last created profile id.
     */
    public static final String LAST_ACCOUNT_ID = "last_account_id";

    /**
     * Constants to denote account_data_loaded_status.
     */
    public static final String ACCOUNT_DATA_LOADED_STATUS = "account_data_loaded_status";

    public static final String SETTINGS_KEY = "settings_values";

    /**
     * Constants to denote cloud valet mode profile id
     */
    public static final String VALUE_PROFILE_ID_VALET_MODE = "FCAValetModeProfile";

    /**
     * Constants to denote memory recall from OUT SIDE HU.
     */
    public static final int HARD_KEY_OUT_SIDE_HU = 3;

    /**
     * Constant to indicate account id column.
     */
    public static final String COLUMN_ACCOUNT_ID = "account_id";

    /**
     * Constants to denote sendMemorySeatActivationRequestToVcpu from
     * other functions not from changeAccountMemorySeat fn.
     */
    public static final int OTHER_FUNCTION = 1;

    /**
     * Constants to denote sendMemorySeatActivationRequestToVcpu from changeAccountMemorySeat fn.
     */
    public static final int CHANGE_ACCOUNT_MEMORY_SEAT = 2;

    /**
     * Constants to denote sendMemorySeatActivationRequestToVcpu from changeAccountMemorySeat fn.
     */
    public static final String NAVIGATION_BAR_APPLICATIONS_SETTING_KEY = "navigation_bar_applications_setting_key";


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
     * Constant defining package for AppManagerService.
     */
    public static final String APP_MANAGER_SERVICE_PACKAGE_NAME = "com.fca.uconnectservice";

    /**
     * Constant defining class name for AppManagerService.
     */
    public static final String APP_MANAGER_SERVICE_CLASS_NAME =
            "com.fca.uconnectservice.AppManagerService";

    /**
     * Constant defining package for IpcManagerService.
     */
    public static final String IPC_MANAGER_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice";

    /**
     * Constant defining class name for IpcManagerService.
     */
    public static final String IPC_MANAGER_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.ipcmanagerservice.IpcManagerService";

    /**
     * Constant to indicate connected profile package name.
     */
    public static final String CONNECTED_PROFILE_PACKAGE_NAME = "com.fca.uconnect.connectedprofile";

    /**
     * Constant to denote package name
     */
    public static final String EXTRA_PACKAGE_NAME = "com.fca.Uconnect.CommonApp.extra.PACKAGE";

    /**
     * Constant to denote action
     */
    public static final String CHECK_AVAILABILITY_ACTION = "com.fca.Uconnect.CommonApp.CHECK_APP_AVAILABILITY";

    /**
     * Constant to denote call back
     */
    public static final String EXTRA_CALLBACK = "com.fca.Uconnect.CommonApp.extra.CALLBACK";

    /**
     * Constant to denote app manager success status
     */
    public static final int RESULT_OK = android.content.pm.PackageInstaller.STATUS_SUCCESS;

    /**
     * Personal account activity name
     */
    public static final String PA_ACTIVITY_NAME = "com.mitsubishielectric.ahu.app.personalaccount";

    /**
     * keyboard setting activity name
     */
    public static final String KEYBOARD_SETTINGS_ACTIVITY_NAME = "jp.co.omronsoft.openwnncn";

    /**
     * keyboard setting activity name latin
     */
    public static final String KEYBOARD_SETTINGS_ACTIVITY_NAME_LATIN = "com.android.inputmethod.latin";

    /**
     * Constant to indicate query for all data.
     */
    public static final String QUERY_FOR_ALL_DATA = "SELECT  * FROM ";

    /**
     * Constant to indicate country set
     */
    public static final String TAG_COUNTRY_SET = "CountrySet";

    /**
     * Constant to indicate country code
     */
    public static final String TAG_COUNTRY_CODE = "CountryCode";

    /**
     * Constant to indicate language set
     */
    public static final String TAG_LANGUAGE_SET = "LanguageSet";

    /**
     * Constant to indicate vp text language id
     */
    public static final String TAG_VP_TEXT_LANG_ID = "VPTextLangId";

    /**
     * Constant to indicate vp text language id pnet
     */
    public static final String TAG_VP_TEXT_LANG_ID_PNET = "VPTextLangIdPnet";

    /**
     * Constant to indicate vp voice language id
     */
    public static final String TAG_VP_VOICE_LANG_ID = "VPVoiceLangId";

    /**
     * Constant to indicate cluster language id
     */
    public static final String TAG_CLUSTER_LANG_ID = "InstrumentClusterLangId";

    /**
     * Constant to indicate cluster language id
     */
    public static final String TAG_ADDITIONAL_LANG_ID = "AdditionalLanguageTextId";

    /**
     * Constant to denote additional languages proxi
     */
    public static final String PROXI_ADDITIONAL_LANGUAGES = "PROXI_ADDITIONAL_LANGUAGES";

    /**
     * Constant to indicate set tag
     */
    public static final String TAG_SET = "Set";

    /**
     * Constant to indicate set id tag
     */
    public static final String TAG_SET_ID = "SetId";

    /**
     * Constant to indicate language tag
     */
    public static final String TAG_LANG = "Language";

    /**
     * Constant to indicate additional tag
     */
    public static final String TAG_ADDITIONAL = "Additional";

    /**
     * Constant to indicate language id
     */
    public static final String TAG_LANG_ID = "LangId";

    public static final String SXM_KEY = "sxm_profile_key";

    /**
     * Constant to indicate category
     */
    public static final String TAG_CATEGORY = "category";

    /**
     * Constant to indicate categories
     */
    public static final String TAG_CATEGORIES = "categories";

    /**
     * Constant to indicate resource name
     */
    public static final String TAG_RESOURCE = "res";

    /**
     * Constant to indicate avatar type
     */
    public static final String TAG_TYPE = "type";

    /**
     * Constant to indicate avatar icon
     */
    public static final String TAG_ICON = "icon";

    /**
     * Constant to indicate avatar text
     */
    public static final String TAG_TEXT = "text";

    /**
     * Constant to indicate avatar valet mode text
     */
    public static final String TAG_VALET_ICON_TEXT = "ValetIcon";

    /**
     * Constant to indicate avatar name
     */
    public static final String TAG_NAME = "name";

    /**
     * Constant to indicate avatar backgrounf
     */
    public static final String TAG_BACKGROUND = "background";

    /**
     * Constant to indicate avatar foreground
     */
    public static final String TAG_FOREGROUND = "foreground";

    /**
     * Constant to indicate avatar small
     */
    public static final String TAG_SMALL = "_small";

    /**
     * Constant to indicate avatar xml name
     */
    public static final String TAG_AVATAR_CUSTOM = "avatar_custom";

    /**
     * Constant to indicate avatar xml name
     */
    public static final String TAG_PROPERTIES = "properties";

    /**
     * Constant to indicate avatar xml name
     */
    public static final String TAG_PROPERTY = "property";

    /**
     * Constant to indicate avatar shape
     */
    public static final String TAG_SHAPE = "shape";

    /**
     * Constant to indicate avatar value
     */
    public static final String TAG_VALUE = "value";

    /**
     * Constant to indicate avatar value
     */
    public static final String TAG_SQUARE = "square";


    /**
     * Constant to indicate image avatar type
     */
    public static final int AVATAR_TYPE_IMAGE = 1;

    /**
     * Constant to indicate color avatar type
     */
    public static final int AVATAR_TYPE_COLOR = 2;

    /**
     * Constant to indicate text color of avatar
     */
    public static final String AVATAR_TEXT_COLOR = "#FFFFFF";

    /**
     * Constant to indicate background color of avatar
     */
    public static final String AVATAR_BACKGROUND_COLOR = "#B5282D";

    /**
     * Constant to indicate begin index of account name
     */
    public static final int ACCOUNT_NAME_BEGIN_INDEX = 0;

    /**
     * Constant to indicate first letter index of account name
     */
    public static final int ACCOUNT_NAME_FIRST_INDEX = 1;

    /**
     * Constant to indicate clear personal data
     */
    public static final int CLEAR_PERSONAL_DATA = 1;

    /**
     * Constant to indicate radio profile request
     */
    public static final int RADIO_PROFILE_REQUEST = 0;

    /**
     * Constant to indicate radio delete request
     */
    public static final int RADIO_DELETE_REQUEST = 1;

    /**
     * Constant to indicate profile 1
     */
    public static final int PROFILE_1 = 0x01;

    /**
     * Constant to indicate profile 2
     */
    public static final int PROFILE_2 = 0x02;

    /**
     * Constant to indicate profile 3
     */
    public static final int PROFILE_3 = 0x03;

    /**
     * Constant to indicate profile 4
     */
    public static final int PROFILE_4 = 0x04;

    /**
     * Constant to indicate profile 5
     */
    public static final int PROFILE_5 = 0x05;

    /**
     * Constant to indicate profile 6
     */
    public static final int PROFILE_6 = 0x06;

    /**
     * Constant to indicate delete all
     */
    public static final int DELETE_ALL = 0x09;

    /**
     * Constant to DT25 model year
     */
    public static final int MODEL_YEAR_DT25 = 25;

    /**
     * Constant to indicate restore default settings
     */
    public static final int RESTORE_DEFAULT_SETTING = 0;

    /**
     * Constant to indicate reset clear and restore default settings
     */
    public static final int RESET_CLEAR_RESTORE = 3;

    /**
     * Constant to indicate create table.
     */
    private static final String CREATE_TABLE = "CREATE TABLE ";

    /**
     * Constant to indicate varchar with coma.
     */
    private static final String VARCHAR_WITH_COMA = " VARCHAR,";

    /**
     * Constant to indicate integer with coma.
     */
    private static final String INTEGER_WITH_COMA = " INTEGER,";


    /**
     * Constant to indicate query to create account details table.
     */
    public static final String CREATE_ACCOUNT_DETAILS_TABLE =
            CREATE_TABLE + TABLE_NAME_ACCOUNT_DETAILS + "("
                    + COLUMN_ACCOUNT_ID + " INTEGER PRIMARY KEY,"
                    + COLUMN_ACCOUNT_NAME + VARCHAR_WITH_COMA
                    + COLUMN_AVATAR_ID + INTEGER_WITH_COMA
                    + COLUMN_POPUP_SIZE + INTEGER_WITH_COMA
                    + COLUMN_MEMORY_SEAT_POSITION + INTEGER_WITH_COMA
                    + COLUMN_ACCOUNT_STATUS + INTEGER_WITH_COMA
                    + COLUMN_TUTORIAL_STATUS + INTEGER_WITH_COMA
                    + COLUMN_CPA_STATUS + INTEGER_WITH_COMA
                    + "FOREIGN KEY ( " + COLUMN_AVATAR_ID + " ) REFERENCES "
                    + TABLE_NAME_AVATAR + " ( " + COLUMN_AVATAR_ID + " )"
                    + ")";

    /**
     * Constant to indicate query to create avatar table.
     */
    public static final String CREATE_AVATAR_TABLE =
            CREATE_TABLE + TABLE_NAME_AVATAR + "("
                    + COLUMN_AVATAR_ID + " INTEGER PRIMARY KEY,"
                    + COLUMN_AVATAR_TYPE + INTEGER_WITH_COMA
                    + COLUMN_FIRST_RESOURCE_ID + VARCHAR_WITH_COMA
                    + COLUMN_CATEGORY_TYPE + VARCHAR_WITH_COMA
                    + COLUMN_CATEGORY_NAME + VARCHAR_WITH_COMA
                    + COLUMN_SECOND_RESOURCE_ID + " VARCHAR"
                    + ")";

    /**
     * Constant to indicate query to create account data table
     */
    public static final String CREATE_ACCOUNT_DATA_TABLE =
            CREATE_TABLE + TABLE_NAME_ACCOUNT_DATA + "("
                    + COLUMN_ACCOUNT_ID + INTEGER_WITH_COMA
                    + COLUMN_MODULE_ID + INTEGER_WITH_COMA
                    + COLUMN_DATA_KEY + VARCHAR_WITH_COMA
                    + COLUMN_DATA_VALUE + VARCHAR_WITH_COMA
                    + "FOREIGN KEY ( " + COLUMN_ACCOUNT_ID + " ) REFERENCES "
                    + TABLE_NAME_ACCOUNT_DETAILS + " ( " + COLUMN_ACCOUNT_ID + " ),"
                    + "PRIMARY KEY (" + COLUMN_ACCOUNT_ID + "," + COLUMN_MODULE_ID + ","
                    + COLUMN_DATA_KEY + "))";


    /**
     * Constant to indicate query to create cloud account data table
     */
    public static final String CREATE_CLOUD_ACCOUNT_DATA_TABLE =
            CREATE_TABLE + TABLE_NAME_CLOUD_ACCOUNT_DATA + "("
                    + COLUMN_ACCOUNT_ID + INTEGER_WITH_COMA
                    + COLUMN_MODULE_ID + INTEGER_WITH_COMA
                    + COLUMN_DATA_KEY + VARCHAR_WITH_COMA
                    + COLUMN_DATA_VALUE + VARCHAR_WITH_COMA
                    + "FOREIGN KEY ( " + COLUMN_ACCOUNT_ID + " ) REFERENCES "
                    + TABLE_NAME_ACCOUNT_DETAILS + " ( " + COLUMN_ACCOUNT_ID + " ),"
                    + "PRIMARY KEY (" + COLUMN_ACCOUNT_ID + "," + COLUMN_MODULE_ID + ","
                    + COLUMN_DATA_KEY + "))";

    /**
     * default language id
     */
    private static int sDefaultLanguageId = 2;

    /**
     * default profile lock status
     */
    private static boolean sProfileLockStatus = false;

    /**
     * @brief Private constructor.
     */
    private PersonalAccountServiceConstants() {
        //Default private constructor.
    }

    /**
     * ExternalInputKey service events
     */
    @IntDef({ExternalInputKeys.TUNE_KNOB_BROWSE_ENTER,
            ExternalInputKeys.TUNE_KNOB_SCROLL_LEFT,
            ExternalInputKeys.TUNE_KNOB_SCROLL_RIGHT,
            ExternalInputKeys.SCREEN_OFF,
            ExternalInputKeys.EIS_STATE_CHANGE,
            ExternalInputKeys.BACK_BUTTON,
            ExternalInputKeys.BLACK_SCREEN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ExternalInputKeys {
        int TUNE_KNOB_BROWSE_ENTER = 0;
        int TUNE_KNOB_SCROLL_LEFT = 1;
        int TUNE_KNOB_SCROLL_RIGHT = 2;
        int SCREEN_OFF = 3;
        int EIS_STATE_CHANGE = 4;
        int BACK_BUTTON = 5;
        int BLACK_SCREEN = 6;
    }


    /**
     * Method to get available languages.
     *
     * @return list of available languages.
     */
    public static List<Integer> getAvailableLanguages() {
        Integer[] languageArray = new Integer[]{
                VsmServiceInterfaceConstants.LanguageId.ITALIAN,
                VsmServiceInterfaceConstants.LanguageId.DEUTSCH,
                VsmServiceInterfaceConstants.LanguageId.ENGLISH,
                VsmServiceInterfaceConstants.LanguageId.ESPANOL,
                VsmServiceInterfaceConstants.LanguageId.FRANCAIS,
                VsmServiceInterfaceConstants.LanguageId.PORTUGUES,
                VsmServiceInterfaceConstants.LanguageId.POLISH,
                VsmServiceInterfaceConstants.LanguageId.DUTCH,
                VsmServiceInterfaceConstants.LanguageId.BRAZILIAN,
                VsmServiceInterfaceConstants.LanguageId.TURKISH,
                VsmServiceInterfaceConstants.LanguageId.MEXICAN,
                VsmServiceInterfaceConstants.LanguageId.ENGLISH_US,
                VsmServiceInterfaceConstants.LanguageId.CANADIAN,
                VsmServiceInterfaceConstants.LanguageId.RUSSIAN,
                VsmServiceInterfaceConstants.LanguageId.CHINESE,
                VsmServiceInterfaceConstants.LanguageId.JAPANESE,
                VsmServiceInterfaceConstants.LanguageId.KOREAN,
                VsmServiceInterfaceConstants.LanguageId.ARABIC,
                VsmServiceInterfaceConstants.LanguageId.CZECH,
                VsmServiceInterfaceConstants.LanguageId.SLOVAK,
                VsmServiceInterfaceConstants.LanguageId.HUNGARIAN,
        };
        return Arrays.asList(languageArray);
    }

    /**
     * Id for Language.
     */
    @IntDef({
            Language.ITALIAN,
            Language.DEUTSCH,
            Language.ENGLISH,
            Language.ESPANOL,
            Language.FRANCAIS,
            Language.PORTUGUES,
            Language.POLISH,
            Language.DUTCH,
            Language.BRAZILIAN,
            Language.TURKISH,
            Language.MEXICAN,
            Language.ENGLISH_US,
            Language.CANADIAN,
            Language.RUSSIAN,
            Language.CHINESE,
            Language.JAPANESE,
            Language.KOREAN,
            Language.ARABIC,
            Language.CZECH,
            Language.SLOVAK,
            Language.HUNGARIAN
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Language {
        byte ITALIAN = 0;
        byte DEUTSCH = 1;
        byte ENGLISH = 2;
        byte ESPANOL = 3;
        byte FRANCAIS = 4;
        byte PORTUGUES = 5;
        byte POLISH = 6;
        byte DUTCH = 7;
        byte BRAZILIAN = 8;
        byte TURKISH = 9;
        byte MEXICAN = 10;
        byte ENGLISH_US = 11;
        byte CANADIAN = 12;
        byte RUSSIAN = 13;
        byte CHINESE = 14;
        byte JAPANESE = 15;
        byte KOREAN = 16;
        byte ARABIC = 17;
        byte CZECH = 18;
        byte SLOVAK = 19;
        byte HUNGARIAN = 20;
    }

    /**
     * Method used to return language according to vehicle setting for the default language value.
     * @param languageId Default language id.
     * @return Vehicle language constant.
     */
    public static int getLanguageConstantValue(int languageId) {
        int value;
        switch (languageId) {
            case Language.ENGLISH:
                value = VsmServiceInterfaceConstants.LanguageId.ENGLISH;
                break;
            case Language.ITALIAN:
                value = VsmServiceInterfaceConstants.LanguageId.ITALIAN;
                break;
            case Language.DEUTSCH:
                value = VsmServiceInterfaceConstants.LanguageId.DEUTSCH;
                break;
            case Language.ESPANOL:
                value = VsmServiceInterfaceConstants.LanguageId.ESPANOL;
                break;
            case Language.FRANCAIS:
                value = VsmServiceInterfaceConstants.LanguageId.FRANCAIS;
                break;
            case Language.PORTUGUES:
                value = VsmServiceInterfaceConstants.LanguageId.PORTUGUES;
                break;
            case Language.POLISH:
                value = VsmServiceInterfaceConstants.LanguageId.POLISH;
                break;
            case Language.DUTCH:
                value = VsmServiceInterfaceConstants.LanguageId.DUTCH;
                break;
            case Language.BRAZILIAN:
                value = VsmServiceInterfaceConstants.LanguageId.BRAZILIAN;
                break;
            case Language.TURKISH:
                value = VsmServiceInterfaceConstants.LanguageId.TURKISH;
                break;
            case Language.MEXICAN:
                value = VsmServiceInterfaceConstants.LanguageId.MEXICAN;
                break;
            case Language.ENGLISH_US:
                value = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
                break;
            case Language.CANADIAN:
                value = VsmServiceInterfaceConstants.LanguageId.CANADIAN;
                break;
            case Language.RUSSIAN:
                value = VsmServiceInterfaceConstants.LanguageId.RUSSIAN;
                break;
            case Language.CHINESE:
                value = VsmServiceInterfaceConstants.LanguageId.CHINESE;
                break;
            case Language.JAPANESE:
                value = VsmServiceInterfaceConstants.LanguageId.JAPANESE;
                break;
            case Language.KOREAN:
                value = VsmServiceInterfaceConstants.LanguageId.KOREAN;
                break;
            case Language.ARABIC:
                value = VsmServiceInterfaceConstants.LanguageId.ARABIC;
                break;
            case Language.CZECH:
                value = VsmServiceInterfaceConstants.LanguageId.CZECH;
                break;
            case Language.SLOVAK:
                value = VsmServiceInterfaceConstants.LanguageId.SLOVAK;
                break;
            case Language.HUNGARIAN:
                value = VsmServiceInterfaceConstants.LanguageId.HUNGARIAN;
                break;
            default:
                value = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
                break;
        }
        return value;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param stringName : string resource name
     * @return : String -string value
     */
    public static String getResourceString(Context context, String stringName) {
        String resourceString = "";
        if (stringName != null) {
            int resourceId = context.getResources()
                    .getIdentifier(stringName, RESOURSE_TYPE_STRING, COMMON_RESOURCES);
            if (resourceId != 0) {
                resourceString = context.getString(resourceId);
            }
        }
        return resourceString;
    }

    /**
     * @brief Method which used to get the drawable values using ResourceHandler.
     * @param context : Instance of Context.
     * @param resourceName : Drawable value to be obtain through the ResourceHandler.
     * @return Drawable : Processed drawable if not null.
     */
    public static Drawable getDrawableResource(final Context context, final String resourceName) {
        int resId = context.getResources().getIdentifier(resourceName, "drawable", COMMON_RESOURCES);
        return context.getDrawable(resId);
    }

    /**
     * @brief Method to get raw file
     * @param context : instance of context
     * @param rawname : raw file name to get
     * @return InputStream :  stream of raw file
     */
    public static InputStream getRawResource(Context context, String rawname) {
        InputStream rawfile = null;
        int resourceId = context.getResources().getIdentifier(rawname, "raw", COMMON_RESOURCES);
        if (resourceId != 0) {
            rawfile = context.getResources().openRawResource(resourceId);
        }
        return rawfile;
    }

    /**
     * @brief : remove last character from a string
     * @param s : value
     * @return s : returen value
     */
    public static String removeLastChar(String s) {
        return s == null || s.length() == 0 ? s : s.substring(0, s.length() - 1);
    }

    /**
     * @brief : Method to get default language id
     * @return id
     */
    public static int getDefaultLanguageId() {
        return sDefaultLanguageId;
    }

    /**
     * @brief : default Language Name
     * @param defaultLanguageId lang id
     */
    public static void setDefaultLanguageId(int defaultLanguageId) {
        sDefaultLanguageId = defaultLanguageId;
    }

    /**
     * @brief : Method to get profile locked status
     * @return id
     */
    public static boolean getProfileLockedStatus() {
        return sProfileLockStatus;
    }

    /**
     * @brief : default Profile Lock Status
     * @param profileLockedStatus lock status
     */
    public static void setProfileLockedStatus(boolean profileLockedStatus) {
        sProfileLockStatus = profileLockedStatus;
    }


    /**
     * key for cloud data.
     */
    @StringDef({
            CloudData.CLOUD_DOWNLOAD_SYNC_TYPE_KEY,
            CloudData.CLOUD_UPLOAD_SYNC_TYPE_KEY
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CloudData {
        String CLOUD_DOWNLOAD_SYNC_TYPE_KEY = "download_sync_type";
        String CLOUD_UPLOAD_SYNC_TYPE_KEY = "upload_sync_type";
    }

    /**
     * key for cloud data ERROR TYPES.
     */
    @IntDef({
            CloudDataErrorTypes.SET_DOWNLOAD_SYNC_ERROR,
            CloudDataErrorTypes.SET_UPLOAD_SYNC_ERROR,
            CloudDataErrorTypes.SET_PROFILE_DATA_ERROR,
            CloudDataErrorTypes.SET_PROFILE_LOCKED,
            CloudDataErrorTypes.SET_PROFILE_UNLOCKED,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CloudDataErrorTypes {
        int SET_DOWNLOAD_SYNC_ERROR = 1;
        int SET_UPLOAD_SYNC_ERROR = 2;
        int SET_PROFILE_DATA_ERROR = 3;
        int SET_PROFILE_LOCKED = 4;
        int SET_PROFILE_UNLOCKED = 5;
    }
}