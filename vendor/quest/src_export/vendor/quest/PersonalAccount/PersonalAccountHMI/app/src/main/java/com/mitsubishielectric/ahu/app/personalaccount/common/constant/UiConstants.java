/**
 * @file        UiConstants.java
 * @brief       UiConstants class defines the constant variables used in Personal account application.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.constant;


/**
 * @brief UiConstants class provide UiConstants for Personal Account application.
 */
public final class UiConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "AccountHMI";

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG_LARGE = "_large";

    /**
     * Constant defining brand name.
     */
    public static final String BRAND_NAME = "Stellantis";

    /**
     * Constant defining brand name FCA.
     */
    public static final String BRAND_NAME_FCA = "FCA";


    /**
     * Constant defining welcome popup custom large.
     */
    public static final int WELCOME_CUSTOM_LARGE = 1;

    /**
     * Constant defining All-Profile Tab Index.
     */
    public static final int ALL_PROFILE_TAB_INDEX = 0;

    /**
     * Constant defining Edit-Profile Tab Index.
     */
    public static final int EDIT_PROFILE_TAB_INDEX = 1;

    /**
     * Constant defining request code for custom welcome.
     */
    public static final int REQUEST_CODE_CUSTOM_WELCOME = 1;

    /**
     * Constant defining result code for more options.
     */
    public static final int RESULT_CODE_MORE_OPTIONS = 1;


    /**
     * Constant defining Edit-Profile Tab Index.
     */
    public static final int ITEM_SELECTION = 1;

    /**
     * Constant defining Edit-Profile Tab Index.
     */
    public static final int DEFAULT_SELECTION = 0;

    /**
     * Constant defining Valet mode tab index
     */
    public static final int VALET_MODE = 2;

    /**
     * Constant defining hard key memory seat
     */
    public static final int HARD_KEY_MEMORY_SEAT = 3;

    /**
     * Constant defining tab position from preference value
     */
    public static final int LAST_ACTIVE_PROFILE_SCREEN_FROM_PREFERENCE = 4;

    /**
     * Constant defining last active screen from preference value
     */
    public static final int LAST_ACTIVE_PROFILE_SCREEN = 14;

    /**
     * Constant defining data_value_one
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * Constants to denote INVALID DATA VALUE.
     */
    public static final int INVALID_DATA_VALUE = -1;

    /**
     * Constant to set bottom bound
     */
    public static final int FINISH_PROFILE_SETUP = 0;

    /**
     * Constant to set bottom bound
     */
    public static final int PROFILE_SETUP_START_EDIT_USERNAME = 1;

    /**
     * Constant to set bottom bound
     */
    public static final int PROFILE_SETUP_EDIT_AVATAR = 2;


    /**
     * Constant defining OPERATION_SUCCESS
     */
    public static final boolean OPERATION_SUCCESS = true;

    /**
     * Constant defining OPERATION_FAILURE
     */
    public static final boolean OPERATION_FAILURE = false;

    /**
     * Constant defining DEFAULT_STATUS_TRUE
     */
    public static final boolean DEFAULT_STATUS_TRUE = true;

    /**
     * Constant defining DEFAULT_STATUS_FALSE
     */
    public static final boolean DEFAULT_STATUS_FALSE = false;

    /**
     * Instance to denote default account name
     */
    public static final String DEFAULT_NAME = "";

    /**
     * Constant to denote default second name
     */
    public static final String DEFAULT_SECOND_NAME = " ";

    /**
     * Delay time for service binding
     */
    public static final int CUSTOM_LARGE_WELCOME_POP_UP_DELAY_MILLIS = 3000;

    /**
     * Delay time for service connection
     */
    public static final int SERVICE_CONNECTION_DELAY_MILLIS = 5;

    /**
     * Delay time for valet mode popup
     */
    public static final int VALET_MODE_POPUP_DELAY_MILLIS = 2000;

    /**
     * Delay time for welcome popup show status reset
     */
    public static final int WELCOME_POPUP_SHOW_STATUS_DELAY_MILLIS = 6000;

    /**
     * Delay time for valet mode popup
     */
    public static final int VALET_MODE_DEACTIVATE_POPUP_DELAY_MILLIS = 500;

    /**
     * Constant to denote Common data value for zero
     */
    public static final int COMMON_DATA_VALUE_ZERO = 0;


    /**
     * Constant to denote personal account package name.
     */
    public static final String PA_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu"
            + ".appservice.personalaccountservice";

    /**
     * Constant to denote personal account service class.
     */
    public static final String PA_SERVICE_CLASS_NAME = ".PersonalAccountService";

    /**
     * Personal account activity name
     */
    public static final String PA_ACTIVITY_NAME = "com.mitsubishielectric.ahu.app.personalaccount";

    /**
     * Constant to denote personal account screens for toro models.
     */
    public static final int EDIT_NAME_TORO = 0;
    public static final int CHANGE_AVATAR_TORO = 1;
    public static final int WELCOME_POP_UP_SIZE_TORO = 2;
    public static final int DELETE_PROFILE_TORO = 3;
    public static final int WHAT_IS_LINKED_TO_MY_PROFILE_TORO = 4;
    public static final int VEHICLE_SETTINGS_TORO = 5;

    /**
     * Constant to denote personal account screens for WL models.
     */
    public static final int EDIT_NAME_WL = 0;
    public static final int CHANGE_AVATAR_WL = 1;
    public static final int MEMORY_SEAT_WL = 2;
    public static final int WELCOME_POP_UP_SIZE_WL = 3;
    public static final int CONNECTED_ACCOUNT_WL = 4;
    public static final int DELETE_PROFILE_WL = 5;
    public static final int WHAT_IS_LINKED_TO_MY_PROFILE_WL = 6;
    public static final int VEHICLE_SETTINGS_WL = 7;


    /**
     * Constant to denote personal account screens for other models.
     */
    public static final int EDIT_NAME = 0;
    public static final int CHANGE_AVATAR = 1;
    public static final int WELCOME_POP_UP_SIZE = 2;
    public static final int CONNECTED_ACCOUNT = 3;
    public static final int DELETE_PROFILE = 4;
    public static final int WHAT_IS_LINKED_TO_MY_PROFILE = 5;
    public static final int VEHICLE_SETTINGS = 6;


    /**
     * Key for checking invalid position in list.
     */
    public static final int INVALID_POSITION = -1;

    /**
     * Constant to denote personalAccountData key string.
     */
    public static final String PA_DATA_BUNDLE_KEY = "personalAccountData";

    /**
     * Constant to denote personalAccount default image resource.
     */
    public static final String PA_DEFAULT_PROFILE_1 = "graphics_pa_avatar_1";

    /**
     * Constant to denote all personal account dialog id .
     */
    public static final String PA_CHOOSE_AVATAR_FRAGMENT = "PersonalAccountChooseAvatarFragment";
    public static final String PA_ADD_NAME_FRAGMENT = "PersonalAccountAddNameFragment";
    public static final String PA_PREFERENCE_FRAGMENT = "PersonalAccountPreferencesFragment";
    public static final String PA_CHANGE_NAME_FRAGMENT = "PersonalAccountChangeNameFragment";
    public static final String PA_CHANGE_AVATAR_FRAGMENT = "ProfileEditAvatarFragment";
    public static final String PA_DELETE_FRAGMENT = "PersonalAccountDeleteFragment";
    public static final String PA_POPUP_SIZE_FRAGMENT = "PersonalAccountChangePopupSizeFragment";
    public static final String PA_INFO_FRAGMENT = "PersonalAccountInfoDialogFragment";
    public static final String PA_CANCEL_EDIT_FRAGMENT = "ProfileCancelEditFragment";
    public static final String PA_VALET_MODE_KEYPAD_FRAGMENT = "PersonalAccountValetModeKeypadFragment";
    public static final String PA_MEMORY_SEAT_SAVE_POPUP_FRAGMENT = "MemorySeatSavePopupFragment";
    public static final String PA_CUSTOM_WELCOME_FRAGMENT = "PersonalAccountCustomLargeWelcomeFragment";
    public static final String PA_AVATAR_CATEGORY_FRAGMENT = "PersonalAccountAvatarCategoryFragment";
    public static final String PA_MEMORY_SEAT_FRAGMENT = "PersonalAccountChangeMemorySeatFragment";
    public static final String PA_CLOUD_INFO_FRAGMENT = "PersonalAccountCloudInfoDialogFragment";
    public static final String PA_ALL_TAB_FRAGMENT = "PersonalAccountAllTabFragment";
    public static final String PA_EDIT_TAB_FRAGMENT = "PersonalAccountEditTabFragment";
    public static final String PA_AVATAR_DATA_FRAGMENT = "PersonalAccountAvatarDataFragment";
    public static final String PA_CHANGE_POPUP_SIZE_FRAGMENT = "PersonalAccountChangePopupSizeFragment";
    public static final String PA_BASE_FRAGMENT = "PersonalAccountBaseFragment";

    /**
     * Constant to denote AllTab and EditTab by index.
     */
    public static final int PA_ALL_TAB = 0;
    public static final int PA_EDIT_TAB = 1;

    /**
     * Constant to denote default selected image in account avatar.
     */
    public static final int ACCOUNT_DEFAULT_SELECTED_IMAGE = 0;

    /**
     * Constant to denote avatar count per page.
     */
    public static final int AVATAR_COUNT_PER_PAGE = 10;

    /**
     * Constant to denote account grid width.
     */
    public static final int ACCOUNT_GRID_WIDTH = 312;

    /**
     * Constant to denote profile info grid width.
     */
    public static final int PROFILE_INFO_GRID_WIDTH = 540;

    /**
     * Constant to denote profile info grid height.
     */
    public static final int PROFILE_INFO_GRID_HEIGHT = 250;

    /**
     * Constant to denote profile info grid height.
     */
    public static final int PROFILE_GRID_ITEM_PADDING = 4;

    /**
     * Constant to denote profile info grid height.
     */
    public static final int PROFILE_GRID_ITEM_PADDING_ONE = 1;

    /**
     * Constant to denote profile info grid height.
     */
    public static final int PROFILE_GRID_ITEM_PADDING_ZERO = 0;

    /**
     * Constant to denote active account.
     */
    public static final int ACTIVE_ACCOUNT = 1;

    /**
     * Constant to denote preference keep current
     */
    public static final int ACCOUNT_KEEP_CURRENT_PREFERENCE = 1;

    /**
     * Constant to denote preference restore default.
     */
    public static final int ACCOUNT_DEFAULT_PREFERENCE = 0;

    /**
     * Constant to denote account name length 0
     */
    public static final int ACCOUNT_NAME_LENGTH_ZERO = 0;

    /**
     *  Constant to denote account name length max (12)
     */
    public static final int ACCOUNT_NAME_LENGTH_MAX = 12;

    /**
     * Constant to denote min avatar to display.
     */
    public static final int MIN_AVATAR_COUNT = 0;

    /**
     * Constant to denote memory seat min count.
     */
    public static final int ACCOUNT_MEMORY_SEAT_MIN_COUNT = 0;

    /**
     * Constant to denote memory seat max count.
     */
    public static final int ACCOUNT_MEMORY_SEAT_MAX_COUNT = 3;


    /**
     * Constant to denote the memory seat first setting
     */
    public static final int MEMORY_SEAT_SETTING_1 = 1;

    /**
     * Constant to denote the memory seat two setting
     */
    public static final int MEMORY_SEAT_SETTING_2 = 2;

    /**
     * Constant to denote the memory seat none setting
     */
    public static final int MEMORY_SEAT_SETTING_NONE = 0;

    /**
     * Constant to denote popup size off.
     */
    public static final int POPUP_SIZE_OFF = 0;

    /**
     * Constant to denote popup size small.
     */
    public static final int POPUP_SIZE_SMALL = 1;

    /**
     * Constant to denote popup size large.
     */
    public static final int POPUP_SIZE_LARGE = 2;

    /**
     * Constant to denote max profile count
     */
    public static final int MAX_PROFILE = 5;

    /**
     * Constant to denote profile info column count.
     */
    public static final int PROFILE_INFO_COLUMN_COUNT = 3;

    /**
     * Constant to denote vertical spacing for profile info layout content
     */
    public static final int PROFILE_INFO_VERTICAL_SPACING = 8;

    /**
     * Constant to denote binder type.
     */
    public static final String ACCOUNT_BINDER_TYPE = "binderType";

    /**
     * Constant to denote key for profile id bundle.
     */
    public static final String ACCOUNT_ID_BUNDLE_KEY = "profileId";


    /**
     * Constant to denote key for hard key click status.
     */
    public static final String HARD_KEY_CLICK_BUNDLE_KEY = "hardKeyClickStatus";

    /**
     * Constant to denote key for account name bundle.
     */
    public static final String ACCOUNT_NAME_BUNDLE_KEY = "accountName";

    /**
     * Constant to denote key for account name bundle.
     */
    public static final String AVATAR_SELECTED_CATEGORY = "selectedAvatarCategory";

    /**
     * Constant to denote key for account avatar bundle.
     */
    public static final String ACCOUNT_AVATAR_BUNDLE_KEY = "accountAvatar";

    /**
     * Constant to denote key for account popup-size bundle.
     */
    public static final String ACCOUNT_POPUP_SIZE_BUNDLE_KEY = "popupSize";

    /**
     * Constant to denote key for account memory seat bundle.
     */
    public static final String ACCOUNT_MEMORY_SEAT_BUNDLE_KEY = "memorySeat";

    /**
     * Constant to denote key for account memory seat bundle to enable none option
     */
    public static final String ACCOUNT_MEMORY_SEAT_ENABLE_NONE_BUNDLE_KEY = "memorySeatEnableNone";

    /**
     * Constant to indicate Failure with Service Connectionavatar_image_layout_margin_bottom_highlighted
     */
    public static final int SERVICE_CONNECTION_FAILED = 0;

    /**
     * Constant to indicate Success with Service Connection
     */
    public static final int SERVICE_CONNECTION_SUCCESS = 1;

    /**
     * Constant to indicate notify property type key.
     */
    public static final String NOTIFY_PROPERTY_TYPE = "NotifyPropertyType";

    /**
     * Constant to indicate notify property data key.
     */
    public static final String NOTIFY_PROPERTY_DATA = "NotifyData";

    /**
     * Constant to indicate avatar type image
     */
    public static final int AVATAR_TYPE_IMAGE = 1;

    /**
     * Constant to indicate avatar type color
     */
    public static final int AVATAR_TYPE_COLOR = 2;

    /**
     * Constant to indicate begin index of account name
     */
    public static final int ACCOUNT_NAME_BEGIN_INDEX = 0;

    /**
     * Constant to indicate first letter index of account name
     */
    public static final int ACCOUNT_NAME_FIRST_INDEX = 1;

    /**
     * Constant to indicate Scroll event items.
     */
    public static final int TUNE_KNOB_BROWSE_ENTER = 4;
    public static final int SCREEN_OFF_EVENT = 7;

    /**
     * Constant to indicate camera event
     */
    public static final int CAMERA_EVENT = 13;

    /**
     * Constant to denote popup size large.
     */
    public static final int HMI_BINDER_TYPE = 2;
    public static final int SCROLL_INDEX_ZERO = 0;

    /**
     * Constant to text field value empty
     */
    public static final int TEXT_DATA_EMPTY = 0;

    /**
     * Constant to denote text field value not empty
     */
    public static final int TEXT_DATA = 1;

    /**
     * Constant to denote popup height
     */
    public static final int VALETMODE_INCORRECT_PIN_POPUP_HEIGHT = 1200;

    /**
     * Constant to denote popup width
     */
    public static final int VALETMODE_INCORRECT_PIN_CLOSE_POPUP_WIDTH = 600;

    /**
     * Constant to denote initial fragment count
     */
    public static final int INITIAL_FRAGMENT_COUNT = 3;

    /**
     * Constant to denote one second
     */
    public static final int ONE_SECOND = 1000;

    /**
     * Constant to indicate back button event.
     */
    public static final int BACK_PRESS = 9;

    /**
     * Constant to indicate black screen val.
     */
    public static final int BLACK_SCREEN_VAL = 0;

    /**
     * Popup constants.
     */
    public static final String ACTION_WELCOME_POPUP = "com.personalaccount.action.WELCOME_POPUP";
    public static final String ACTION_FINISH_HMI = "com.personalaccount.action.FINISH_HMI";
    public static final String ACTION_CLEAR_POPUP = "com.personalaccount.action.CLEAR_WELCOME_POPUP";
    public static final String ACTION_CUSTOMIZE_ACCOUNT_BUTTON = "com.personalaccount.action.CUSTOMIZE_ACCOUNT";
    public static final String ACTION_SWITCH_ACCOUNT_BUTTON = "com.personalaccount.action.SWITCH_ACCOUNT";
    public static final String ACTION_POPUP_CLOSE = "com.personalaccount.action.CLOSE_POPUP";
    public static final String ACTION_POPUP_ONSTART_CLOSE = "com.personalaccount.action.CLOSE_ONSTART_POPUP";
    public static final String ACTION_POPUP_IMAGE = "com.personalaccount.action.AVATAR_CLICK";
    public static final String ACTION_POPUP_NAME = "com.personalaccount.action.ACCOUNT_NAME_CLICK";
    public static final String ACTION_RESTORE_DEFAULT = "com.personalaccount.action.RESTORE_DEFAULT";
    public static final String ACTION_KEEP_CURRENT = "com.personalaccount.action.KEEP_CURRENT";
    public static final String ACTION_POPUP_INCORRECT_PIN_CLOSE
            = "com.personalaccount.action.POPUP_INCORRECT_PIN_CLOSE";
    public static final String ACTION_POPUP_VALET_MODE_EXIT_CLOSE
            = "com.personalaccount.action.VALET_MODE_EXIT_CLOSE";
    public static final String ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP
            = "com.personalaccount.action.MEMORY_SEAT_CHANGE_POPUP";

    public static final String ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_YES_BUTTON
            = "com.personalaccount.action.MEMORY_SEAT_CHANGE_POPUP_YES_BUTTON";
    public static final String ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_NO_BUTTON
            = "com.personalaccount.action.MEMORY_SEAT_CHANGE_POPUP_NO_BUTTON";
    public static final String ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP_CANCEL_BUTTON
            = "com.personalaccount.action.MEMORY_SEAT_CHANGE_POPUP_CANCEL_BUTTON";

    public static final String ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP =
            "com.personalaccount.action.MEMORY_SEAT_RECALL_POPUP";
    public static final String ACTION_PASSENGER_MEMORY_SEAT_POPUP =
            "com.personalaccount.action.PASSENGER_MEMORY_SEAT_POPUP";

    public static final int INVALID_RECEIPT_NUMBER = -1;
    public static final int LAYOUT_WITH_DEFAULT_ACCOUNT = 1;
    public static final String PERSONAL_ACCOUNT_DATA_KEY = "KEY_PERSONAL_ACCOUNT_DATA";
    public static final String AVATAR_SHAPE_KEY = "KEY_AVATAR_SHAPE_SQUARE";
    public static final String KEY_SELECTED_MEMORY_SEAT = "KEY_SELECTED_MEMORY_SEAT";
    public static final int INVALID_TAB_INDEX = -1;
    public static final int INVALID_SCREEN = -1;
    public static final int POPUP_DISPLAY_TIMEOUT = 5;
    public static final int CANCEL_POPUP_DISPLAY_TIMEOUT = 10;
    public static final int POPUP_LOADING_TIMEOUT = 2;
    public static final int POPUP_TYPE_WELCOME_ON_START = 1;
    public static final int POPUP_TYPE_WELCOME = 2;
    public static final int POPUP_TYPE_LOADING = 3;
    public static final int POPUP_REQUEST_CODE = 1;
    public static final int DEFAULT_SHOWING_STATUS = 0;
    public static final int POPUP_DRIVER_DISTRACTION = 4;
    public static final int POPUP_DISPLAY_TIMEOUT_DRIVER_DISTRACTION = 0;
    public static final int DEFAULT_VIEW_FLAG = 0;
    public static final int POPUP_DISPLAY_TIMEOUT_ON_START = 30;
    public static final String KEYBOARD_INPUT_KEYS = "0123456789qwertyuiopasdfghjklzxcvbnm ";
    public static final String PERSONAL_ACCOUNT_HMI_TAB_POSITION = "PERSONAL_ACCOUNT_TAB_POSITION";
    public static final String PERSONAL_ACCOUNT_HMI_WELCOME_SCREEN = "PERSONAL_ACCOUNT_HMI_WELCOME_SCREEN";
    public static final String ACTION_POPUP_REMIND_ME_LATER = "com.personalaccount.action.REMIND_ME_LATER";
    public static final String ACTION_POPUP_DONT_SHOW_ME_AGAIN = "com.personalaccount.action.DONT_SHOW_ME_AGAIN";
    public static final String ACTION_POPUP_CANCEL_CONFIRMATION = "com.personalaccount.action.CANCEL_CONFIRMATION";
    public static final String ACTION_POPUP_VALET_MODE_ENTRY_YES = "com.personalaccount.action.VALET_MODE_ENTRY_YES";
    public static final String ACTION_POPUP_VALET_MODE_ENTRY_CANCEL
            = "com.personalaccount.action.VALET_MODE_ENTRY_CANCEL";
    public static final String ACTION_DELETE_POPUP_YES = "com.personalaccount.action.DELETE_POPUP_YES";
    public static final String ACTION_DELETE_POPUP_CANCEL = "com.personalaccount.action.DELETE_POPUP_CANCEL";
    public static final int POPUP_TYPE_CANCEL_WELCOME = 6;
    public static final int POPUP_TYPE_CONFIRM_CANCEL = 7;
    public static final int POPUP_TYPE_VALET_MODE_ENTRY = 8;
    public static final int POPUP_TYPE_VALET_MODE_NOT_ACTIVATED = 9;
    public static final int POPUP_TYPE_VALET_MODE_PIN_CONDITION = 10;
    public static final int POPUP_TYPE_VALET_MODE_ACTIVATED = 11;
    public static final int POPUP_TYPE_VALET_MODE_DEACTIVATED = 12;
    public static final int POPUP_PRIORITY = 3;

    public static final String HARD_KEY_MEMORY_SEAT_SELECTED_NUMBER = "HARD_KEY_MEMORY_SEAT_SELECTED_NUMBER";
    public static final String HARD_KEY_PERSONAL_ACCOUNT_DATA = "HARD_KEY_PERSONAL_ACCOUNT_DATA";
    public static final String HARD_KEY_PERSONAL_ACCOUNT_DATA_ID = "HARD_KEY_PERSONAL_ACCOUNT_DATA_ID";





    /**
     * Variables related to store valet mode key pad number
     */
    public static final String VALET_MODE_NUMBER_ZERO = "0";
    public static final String VALET_MODE_NUMBER_ONE = "1";
    public static final String VALET_MODE_NUMBER_TWO = "2";
    public static final String VALET_MODE_NUMBER_THREE = "3";
    public static final String VALET_MODE_NUMBER_FOUR = "4";
    public static final String VALET_MODE_NUMBER_FIVE = "5";
    public static final String VALET_MODE_NUMBER_SIX = "6";
    public static final String VALET_MODE_NUMBER_SEVEN = "7";
    public static final String VALET_MODE_NUMBER_EIGHT = "8";
    public static final String VALET_MODE_NUMBER_NINE = "9";

    /**
     * Variable related to valet mode keypad backspace
     */
    public static final int KEYPAD_TEXT_LENGTH_ZERO = 0;
    public static final int KEYPAD_TEXT_BEGIN_INDEX = 0;
    public static final int KEYPAD_TEXT_END_INDEX = 1;

    /**
     * Variable related to info grid max height
     */
    public static final int INFO_INDEX_STARTING_INDEX = 0;
    public static final int MEASURE_WIDTH_SPEC = 0;
    public static final int MEASURE_HEIGHT_SPEC = 0;

    /**
     * Variable related to layout height adn width
     */
    public static final int SMALL_LAYOUT_WIDTH = 1200;
    public static final int SMALL_LAYOUT_HEIGHT = 700;

    /**
     * Constant to indicate display x coordinate position
     */
    public static final int X_POSITION = 0;

    /**
     * Constant to indicate display y coordinate position
     */
    public static final int Y_POSITION = 0;

    /**
     * Constant to indicate remoteview id
     */
    public static final int WELCOME_POPUP_REMOTEVIEW_ID = 0;

    /**
     * Constant to indicate remoteview padding left
     */
    public static final int WELCOME_POPUP_REMOTEVIEW_PADDING_LEFT = 0;

    /**
     * Constant to indicate remoteview padding right
     */
    public static final int WELCOME_POPUP_REMOTEVIEW_PADDING_RIGHT = 0;

    /**
     * Constant to indicate remoteview padding top
     */
    public static final int WELCOME_POPUP_REMOTEVIEW_PADDING_TOP = 0;

    /**
     * Constant to indicate remoteview padding bottom
     */
    public static final int WELCOME_POPUP_REMOTEVIEW_PADDING_BOTTOM = 120;

    /**
     * Constant to indicate bitmap default size
     */
    public static final int BITMAP_DEFAULT_SIZE = 64;

    /**
     * Constant to indicate swap memory seat preference position
     */
    public static final int EDIT_PROFILE_SWAP_MEMORY_SEAT_POSITION = 2;

    /**
     * Constant to indicate welcome popup preference position
     */
    public static final int EDIT_PROFILE_WELCOME_POPUP_PREFERENCE_SEAT_POSITION = 3;

    /**
     * Constant to indicate DATA_VALUE_ZERO
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote last active all profile screen.
     */
    public static final int LAST_ACTIVE_ALL_PROFILE_SCREEN = 0;

    /**
     * Constants to denote last active edit profile screen.
     */
    public static final int LAST_ACTIVE_EDIT_PROFILE_SCREEN = 1;

    /**
     * Constant to indicate welcome popup preference off
     */
    public static final int EDIT_PROFILE_WELCOME_POPUP_PREFERENCE_OFF = 1100;

    /**
     * Constant to indicate welcome popup preference small
     */
    public static final int EDIT_PROFILE_WELCOME_POPUP_PREFERENCE_SMALL = 1101;

    /**
     * Constant to indicate welcome popup preference large
     */
    public static final int EDIT_PROFILE_WELCOME_POPUP_PREFERENCE_LARGE = 1102;

    /**
     * Constant to indicate welcome popup preference text large
     */
    public static final String EDIT_PROFILE_WELCOME_POPUP_PREFERENCE_LARGE_TEXT = "Large";

    /**
     * Constant to indicate welcome popup preference text small
     */
    public static final String EDIT_PROFILE_WELCOME_POPUP_PREFERENCE_SMALL_TEXT = "Small";

    /**
     * Constant to indicate welcome popup preference text off
     */
    public static final String EDIT_PROFILE_WELCOME_POPUP_PREFERENCE_OFF_TEXT = "Off";

    /**
     * Constant to indicate memory seat one text
     */
    public static final String EDIT_PROFILE_MEMORY_SEAT_ONE_TEXT = "One";

    /**
     * Constant to indicate memory seat two text
     */
    public static final String EDIT_PROFILE_MEMORY_SEAT_TWO_TEXT = "Two";

    /**
     * Constant to indicate memory seat two text
     */
    public static final String CHANGE_AVATAR_MODE = "changeAvatar";

    /**
     * Constant to indicate memory seat two text
     */
    public static final String CHOOSE_AVATAR_MODE = "chooseAvatar";

    /**
     * Constant to indicate active user
     */
    public static final String PERSONAL_ACCOUNT_CURRENT_ACTIVE_USER = "current username";

    /**
     * Constant to indicate memory seat two text
     */
    public static final String MODE = "mode";

    /**
     * Constant to indicate scrollview height
     */
    public static final int SCROLLVIEW_HEIGHT = 67;

    /**
     * Constant to indicate deactivate valet mode
     */
    public static final String ACTION_POPUP_DEACTIVATE_VALET
            = "com.personalaccount.action.ACTION_POPUP_DEACTIVATE_VALET";

    /**
     * Constant to  deactivate valet mode popup type
     */
    public static final int POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY = 13;


    /**
     * Constant to  deactivate valet mode popup type
     */
    public static final int POPUP_TYPE_PREFERENCE_POPUP = 15;

    /**
     * Constant to  delete popup
     */
    public static final int POPUP_DELETE_PROFILE = 16;
    /**
     * Constant to  passenger memory seat popup type
     */
    public static final int POPUP_TYPE_PASSENGER_MEMORY_SEAT_POPUP = 17;

    /**
     * Constant to denote memory seat none.
     */
    public static final int MEMORY_SEAT_NONE = 0;

    /**
     * Constant to denote one memory seat.
     */
    public static final int MEMORY_SEAT_ONE = 1;

    /**
     * Constant to denote two memory seat.
     */
    public static final int MEMORY_SEAT_TWO = 2;

    /**
     * Default private constructor.
     */
    private UiConstants() {
        // Private constructor added for constant class.
    }
}