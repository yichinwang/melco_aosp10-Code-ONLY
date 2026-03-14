/**
 * @file        LogUtilityConstants.java
 * @brief       This class is for saving Log IDs for PersonalAccountHmi
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.common.constant;

/**
 * @brief This class is for saving Log IDs for PersonalAccountHmi
 */
public final class LogUtilityConstants {

    /**
     * Log dog ids for Personal account hmi
     */
    private static final int PA_HMI_HEADER_ID_START = 1000;

    /**
     * Variables related to PersonalAccountActivity
     */
    public static final int PA_ACTIVITY_TAB_POSITION = PA_HMI_HEADER_ID_START + 2;
    public static final int PA_ACTIVITY_ON_WINDOW_FOCUS_CHANGED = PA_HMI_HEADER_ID_START + 5;
    public static final int PA_ACTIVITY_ADD_BASE_FRAGMENT = PA_HMI_HEADER_ID_START + 6;

    /**
     * Variable to represent PersonalAccountBroadCastReceiver
     */
    public static final int PA_BROADCAST_ON_RECEIVER = PA_HMI_HEADER_ID_START + 7;

    /**
     * Variables related to PersonalAccountWelcomePopup
     */
    public static final int PA_WELCOME_POPUP_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 8;
    public static final int PA_WELCOME_POPUP_REGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 9;
    public static final int PA_WELCOME_POPUP_UNREGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 10;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_ENTRY = PA_HMI_HEADER_ID_START + 11;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_EXIT = PA_HMI_HEADER_ID_START + 12;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 13;
    public static final int PA_WELCOME_POPUP_DISMISS_POPUP = PA_HMI_HEADER_ID_START + 14;
    public static final int PA_WELCOME_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 15;
    public static final int PA_WELCOME_POPUP_DISPLAY_POSITION = PA_HMI_HEADER_ID_START + 16;
    public static final int PA_WELCOME_POPUP_LOAD_AVATAR_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 17;
    public static final int PA_WELCOME_POPUP_LOAD_AVATAR_ACCOUNT_TYPE = PA_HMI_HEADER_ID_START + 18;
    public static final int PA_WELCOME_POPUP_LOAD_AVATAR_COLOR_TEXT = PA_HMI_HEADER_ID_START + 19;
    public static final int PA_WELCOME_POPUP_ON_RECEIVE = PA_HMI_HEADER_ID_START + 20;
    public static final int PA_WELCOME_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW = PA_HMI_HEADER_ID_START + 21;
    public static final int PA_WELCOME_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED = PA_HMI_HEADER_ID_START + 22;
    public static final int PA_WELCOME_POPUP_LISTENER_ON_STATE_CHANGED = PA_HMI_HEADER_ID_START + 23;

    /**
     * Variables related to PersonalAccountPreferencesFragment
     */
    public static final int PA_PREFERENCES_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 24;
    public static final int PA_PREFERENCES_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 25;
    public static final int PA_PREFERENCES_ON_CLICK_VIEW_ID = PA_HMI_HEADER_ID_START + 26;
    public static final int PA_PREFERENCES_ON_CLICK_ENTRY = PA_HMI_HEADER_ID_START + 27;
    public static final int PA_PREFERENCES_ON_CLICK_EXIT = PA_HMI_HEADER_ID_START + 28;
    public static final int PA_PREFERENCES_PROFILE_CREATION_SUCCESS = PA_HMI_HEADER_ID_START + 29;
    public static final int PA_PREFERENCES_PROFILE_CREATION_FAILED = PA_HMI_HEADER_ID_START + 30;
    public static final int PA_PREFERENCES_ON_DISMISS = PA_HMI_HEADER_ID_START + 31;
    public static final int PA_PREFERENCES_LOAD_COMPONENTS_ENTRY = PA_HMI_HEADER_ID_START + 32;
    public static final int PA_PREFERENCES_LOAD_COMPONENTS_EXIT = PA_HMI_HEADER_ID_START + 33;
    public static final int PA_PREFERENCES_SAVE_PROFILE_PREFERENCE_STATUS = PA_HMI_HEADER_ID_START + 34;
    public static final int PA_PREFERENCES_DISPLAY_CANCEL_SCREEN = PA_HMI_HEADER_ID_START + 35;

    /**
     * Variables related to PersonalAccountPopupOnStart
     */
    public static final int PA_START_POPUP_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 36;
    public static final int PA_START_POPUP_REGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 37;
    public static final int PA_START_POPUP_UNREGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 38;
    public static final int PA_START_POPUP_SHOW_POPUP_ENTRY = PA_HMI_HEADER_ID_START + 39;
    public static final int PA_START_POPUP_SHOW_POPUP_EXIT = PA_HMI_HEADER_ID_START + 40;
    public static final int PA_START_POPUP_DISMISS_POPUP = PA_HMI_HEADER_ID_START + 41;
    public static final int PA_START_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 42;
    public static final int PA_START_POPUP_DISPLAY_POSITION = PA_HMI_HEADER_ID_START + 43;
    public static final int PA_START_POPUP_LOAD_AVATAR_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 44;
    public static final int PA_START_POPUP_LOAD_AVATAR_ACCOUNT_TYPE = PA_HMI_HEADER_ID_START + 45;
    public static final int PA_START_POPUP_LOAD_AVATAR_COLOR_TEXT = PA_HMI_HEADER_ID_START + 46;
    public static final int PA_START_POPUP_ON_RECEIVE = PA_HMI_HEADER_ID_START + 47;
    public static final int PA_START_POPUP_ON_RECEIVE_INTENT_ACTION = PA_HMI_HEADER_ID_START + 48;
    public static final int PA_START_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW = PA_HMI_HEADER_ID_START + 49;
    public static final int PA_START_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED = PA_HMI_HEADER_ID_START + 50;
    public static final int PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS = PA_HMI_HEADER_ID_START + 51;
    public static final int PA_START_POPUP_ON_ACCOUNT_LOADED_FINISH = PA_HMI_HEADER_ID_START + 52;

    /**
     * Variables related to PersonalAccountLoadingPopup
     */
    public static final int PA_LOADING_POPUP_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 53;
    public static final int PA_LOADING_POPUP_REGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 54;
    public static final int PA_LOADING_POPUP_UNREGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 55;
    public static final int PA_LOADING_POPUP_SHOW_POPUP_ENTRY = PA_HMI_HEADER_ID_START + 56;
    public static final int PA_LOADING_POPUP_SHOW_POPUP_EXIT = PA_HMI_HEADER_ID_START + 57;
    public static final int PA_LOADING_POPUP_DISMISS_POPUP = PA_HMI_HEADER_ID_START + 58;
    public static final int PA_LOADING_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 59;
    public static final int PA_LOADING_POPUP_DISPLAY_POSITION = PA_HMI_HEADER_ID_START + 60;
    public static final int PA_LOADING_POPUP_SHOW_POPUP_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 61;
    public static final int PA_LOADING_POPUP_ON_RECEIVE_INTENT_ACTION = PA_HMI_HEADER_ID_START + 62;
    public static final int PA_LOADING_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW = PA_HMI_HEADER_ID_START + 63;
    public static final int PA_LOADING_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED = PA_HMI_HEADER_ID_START + 64;
    public static final int PA_LOADING_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS = PA_HMI_HEADER_ID_START + 65;

    /**
     * Variables related to PersonalAccountInfoDialogFragment
     */
    public static final int PA_INFO_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 66;
    public static final int PA_INFO_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 67;
    public static final int PA_INFO_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 68;
    public static final int PA_INFO_VEHICLE_MODEL = PA_HMI_HEADER_ID_START + 69;
    public static final int PA_INFO_LOAD_LIST_GENERAL = PA_HMI_HEADER_ID_START + 70;
    public static final int PA_INFO_LOAD_LIST_TORO = PA_HMI_HEADER_ID_START + 71;
    public static final int PA_INFO_ON_CLICK_ID = PA_HMI_HEADER_ID_START + 72;
    public static final int PA_INFO_UPDATE_VIEW = PA_HMI_HEADER_ID_START + 73;
    public static final int PA_INFO_LOAD_COMPONENTS = PA_HMI_HEADER_ID_START + 74;

    /**
     * Variables related to PersonalAccountEditTabFragment
     */
    public static final int PA_EDIT_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 76;
    public static final int PA_EDIT_FRAGMENT_DD_STATUS = PA_HMI_HEADER_ID_START + 77;
    public static final int PA_EDIT_FRAGMENT_PAGE_SELECTED = PA_HMI_HEADER_ID_START + 78;
    public static final int PA_EDIT_FRAGMENT_PAGE_UNSELECTED = PA_HMI_HEADER_ID_START + 79;
    public static final int PA_EDIT_FRAGMENT_SCROLL_DONE = PA_HMI_HEADER_ID_START + 80;
    public static final int PA_EDIT_FRAGMENT_UPDATE_ACTIVE_PROFILE = PA_HMI_HEADER_ID_START + 81;
    public static final int PA_EDIT_FRAGMENT_ENABLE_RESTRICTION = PA_HMI_HEADER_ID_START + 82;
    public static final int PA_EDIT_FRAGMENT_DISABLE_RESTRICTION = PA_HMI_HEADER_ID_START + 83;
    public static final int PA_EDIT_FRAGMENT_SCROLL_ENTER = PA_HMI_HEADER_ID_START + 84;
    public static final int PA_EDIT_FRAGMENT_UPDATE_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 85;
    public static final int PA_EDIT_FRAGMENT_UPDATE_AVATAR_TYPE = PA_HMI_HEADER_ID_START + 86;
    public static final int PA_EDIT_FRAGMENT_LOAD_RESOURCE_ID = PA_HMI_HEADER_ID_START + 87;
    public static final int PA_EDIT_FRAGMENT_LOAD_TEXT_COLOR = PA_HMI_HEADER_ID_START + 88;
    public static final int PA_EDIT_FRAGMENT_LOAD_TEXT_BG_COLOR = PA_HMI_HEADER_ID_START + 89;
    public static final int PA_EDIT_FRAGMENT_POPUP_WITH_BONK_TONE = PA_HMI_HEADER_ID_START + 90;
    public static final int PA_EDIT_FRAGMENT_CURRENT_ITEM_OTHER_VEHICLE_POSITION = PA_HMI_HEADER_ID_START + 91;
    public static final int PA_EDIT_FRAGMENT_CURRENT_ITEM_WL_VEHICLE_POSITION = PA_HMI_HEADER_ID_START + 591;
    public static final int PA_EDIT_FRAGMENT_CURRENT_ITEM_TORO_POSITION = PA_HMI_HEADER_ID_START + 92;
    public static final int PA_EDIT_FRAGMENT_ENABLE_DD_POSITION = PA_HMI_HEADER_ID_START + 93;
    public static final int PA_EDIT_FRAGMENT_ENABLE_DD_WL_POSITION = PA_HMI_HEADER_ID_START + 589;
    public static final int PA_EDIT_FRAGMENT_ENABLE_DD_TORO_POSITION = PA_HMI_HEADER_ID_START + 94;
    public static final int PA_EDIT_FRAGMENT_DISABLE_DD_POSITION = PA_HMI_HEADER_ID_START + 95;
    public static final int PA_EDIT_FRAGMENT_DISABLE_DD_WL_POSITION = PA_HMI_HEADER_ID_START + 590;
    public static final int PA_EDIT_FRAGMENT_DISABLE_DD_TORO_POSITION = PA_HMI_HEADER_ID_START + 96;
    public static final int PA_EDIT_FRAGMENT_SCROLL_LEFT_STEP_SIZE = PA_HMI_HEADER_ID_START + 97;
    public static final int PA_EDIT_FRAGMENT_SCROLL_RIGHT_STEP_SIZE = PA_HMI_HEADER_ID_START + 98;
    public static final int PA_EDIT_FRAGMENT_SCREEN_OFF_EVENT = PA_HMI_HEADER_ID_START + 99;
    public static final int PA_EDIT_FRAGMENT_LIST_ITEM_POS_DWN = PA_HMI_HEADER_ID_START + 100;
    public static final int PA_EDIT_FRAGMENT_LIST_ITEM_POS_UP = PA_HMI_HEADER_ID_START + 101;
    public static final int PA_EDIT_FRAGMENT_ITEM_CLICK_POSITION = PA_HMI_HEADER_ID_START + 102;
    public static final int PA_EDIT_FRAGMENT_OPEN_VEHICLE_SETTINGS = PA_HMI_HEADER_ID_START + 103;
    public static final int PA_EDIT_FRAGMENT_OPEN_DELETE_PROFILE = PA_HMI_HEADER_ID_START + 104;
    public static final int PA_EDIT_FRAGMENT_OPEN_PROFILE_INFO = PA_HMI_HEADER_ID_START + 105;
    public static final int PA_EDIT_FRAGMENT_INITIALISE_SCROLL_BAR = PA_HMI_HEADER_ID_START + 106;
    public static final int PA_EDIT_FRAGMENT_EDIT_LIST_SELECTION = PA_HMI_HEADER_ID_START + 107;
    public static final int PA_EDIT_FRAGMENT_UPDATE_EDIT_VIEW = PA_HMI_HEADER_ID_START + 108;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_AVATAR = PA_HMI_HEADER_ID_START + 109;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_NAME = PA_HMI_HEADER_ID_START + 200;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_POPUP = PA_HMI_HEADER_ID_START + 201;
    public static final int PA_EDIT_FRAGMENT_REGISTER_TUNE_KNOB = PA_HMI_HEADER_ID_START + 202;
    public static final int PA_EDIT_FRAGMENT_UNREGISTER_TUNE_KNOB = PA_HMI_HEADER_ID_START + 203;


    /**
     * Variables related to PersonalAccountDriverDistractionPopup
     */
    public static final int PA_DD_POPUP_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 204;
    public static final int PA_DD_POPUP_REGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 205;
    public static final int PA_DD_POPUP_UNREGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 206;
    public static final int PA_DD_POPUP_SHOW_POPUP_ENTRY = PA_HMI_HEADER_ID_START + 207;
    public static final int PA_DD_POPUP_SHOW_POPUP_EXIT = PA_HMI_HEADER_ID_START + 208;
    public static final int PA_DD_POPUP_DISMISS_POPUP = PA_HMI_HEADER_ID_START + 209;
    public static final int PA_DD_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 210;
    public static final int PA_DD_POPUP_ON_RECEIVE = PA_HMI_HEADER_ID_START + 212;
    public static final int PA_DD_POPUP_LISTENER_ON_LIST_VIEW_GET_VIEW = PA_HMI_HEADER_ID_START + 213;
    public static final int PA_DD_POPUP_LISTENER_ON_SEEK_BAR_PROGRESS_CHANGED = PA_HMI_HEADER_ID_START + 214;
    public static final int PA_DD_POPUP_LISTENER_ON_STATE_CHANGED = PA_HMI_HEADER_ID_START + 215;

    /**
     * Variables related to PersonalAccountDialogFragment
     */
    public static final int PA_DIALOG_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 216;
    public static final int PA_DIALOG_FRAGMENT_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 217;
    public static final int PA_DIALOG_FRAGMENT_ON_START = PA_HMI_HEADER_ID_START + 218;
    public static final int PA_DIALOG_FRAGMENT_FULL_SCREEN = PA_HMI_HEADER_ID_START + 219;
    public static final int PA_DIALOG_FRAGMENT_CREATE_DIALOG = PA_HMI_HEADER_ID_START + 220;
    public static final int PA_DIALOG_FRAGMENT_DISMISS = PA_HMI_HEADER_ID_START + 110;
    public static final int PA_DIALOG_FRAGMENT_ENABLE_DD_MODE = PA_HMI_HEADER_ID_START + 221;
    public static final int PA_DIALOG_FRAGMENT_DISABLE_DD_MODE = PA_HMI_HEADER_ID_START + 222;
    public static final int PA_DIALOG_FRAGMENT_CLEAR_DIALOGS = PA_HMI_HEADER_ID_START + 223;
    public static final int PA_DIALOG_FRAGMENT_UPDATE_SCREENS = PA_HMI_HEADER_ID_START + 224;
    public static final int PA_DIALOG_FRAGMENT_DISMISS_LISTENER = PA_HMI_HEADER_ID_START + 225;
    public static final int PA_DIALOG_FRAGMENT_HIDE_MENU_BAR = PA_HMI_HEADER_ID_START + 226;
    public static final int PA_DIALOG_FRAGMENT_DIALOG_WINDOW_DECORATION = PA_HMI_HEADER_ID_START + 227;

    /**
     * Variables related to PersonalAccountDeleteFragment
     */
    public static final int PA_DELETE_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 228;
    public static final int PA_DELETE_FRAGMENT_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 229;
    public static final int PA_DELETE_FRAGMENT_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 230;
    public static final int PA_DELETE_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 231;
    public static final int PA_DELETE_FRAGMENT_DELETE_SUCCESS = PA_HMI_HEADER_ID_START + 232;
    public static final int PA_DELETE_FRAGMENT_LOAD_COMPONENTS = PA_HMI_HEADER_ID_START + 233;

    /**
     * Variables related to PersonalAccountConfirmDialogFragment
     */
    public static final int PA_CONFIRM_DIALOG_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 234;
    public static final int PA_CONFIRM_DIALOG_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 235;
    public static final int PA_CONFIRM_DIALOG_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 236;
    public static final int PA_CONFIRM_DIALOG_CLICK_ID = PA_HMI_HEADER_ID_START + 237;
    public static final int PA_CONFIRM_DIALOG_ON_DISMISS = PA_HMI_HEADER_ID_START + 238;
    public static final int PA_CONFIRM_DIALOG_LOAD_COMPONENTS = PA_HMI_HEADER_ID_START + 244;

    /**
     * Variables related to PersonalAccountChooseAvatarFragment
     */
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 245;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 246;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_UPDATE_AVATAR_VIEW = PA_HMI_HEADER_ID_START + 247;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 248;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_ON_DISMISS = PA_HMI_HEADER_ID_START + 249;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_OPEN_PREFERENCES = PA_HMI_HEADER_ID_START + 250;

    /**
     * Variables related to PersonalAccountChangePopupSizeFragment
     */
    public static final int PA_CHANGE_POPUP_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 251;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 252;
    public static final int PA_CHANGE_POPUP_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 253;
    public static final int PA_CHANGE_POPUP_FRAGMENT_SAVE_BTN_CLICK = PA_HMI_HEADER_ID_START + 254;
    public static final int PA_CHANGE_POPUP_FRAGMENT_UPDATE_EDIT_VIEW = PA_HMI_HEADER_ID_START + 255;
    public static final int PA_CHANGE_POPUP_FRAGMENT_SET_BTN_POPUP_SIZE = PA_HMI_HEADER_ID_START + 256;
    public static final int PA_CHANGE_POPUP_FRAGMENT_LOAD_COMPONENTS = PA_HMI_HEADER_ID_START + 257;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 258;

    /**
     * Variables related to PersonalAccountChangeNameFragment
     */
    public static final int PA_CHANGE_NAME_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 259;
    public static final int PA_CHANGE_NAME_FRAGMENT_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 260;
    public static final int PA_CHANGE_NAME_FRAGMENT_BACKSPACE_PRESS = PA_HMI_HEADER_ID_START + 261;
    public static final int PA_CHANGE_NAME_FRAGMENT_INIT_KEYBOARD = PA_HMI_HEADER_ID_START + 262;
    public static final int PA_CHANGE_NAME_FRAGMENT_KEYBOARD_CLOSE_CLICK = PA_HMI_HEADER_ID_START + 263;
    public static final int PA_CHANGE_NAME_FRAGMENT_CHANGE_CLICK = PA_HMI_HEADER_ID_START + 264;
    public static final int PA_CHANGE_NAME_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 265;
    public static final int PA_CHANGE_NAME_FRAGMENT_UPDATE_EDIT_VIEW = PA_HMI_HEADER_ID_START + 266;
    public static final int PA_CHANGE_NAME_FRAGMENT_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 267;

    /**
     * Variables related to PersonalAccountChangeAvatarFragment
     */
    public static final int PA_CHANGE_AVATAR_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 268;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 269;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 270;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 271;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_UPDATE_EDIT_VIEW = PA_HMI_HEADER_ID_START + 272;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_UPDATE_AVATAR_VIEW = PA_HMI_HEADER_ID_START + 273;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_DISMISS = PA_HMI_HEADER_ID_START + 274;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_OPEN_CANCEL_CONFIRM = PA_HMI_HEADER_ID_START + 275;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_SETUP_BTN = PA_HMI_HEADER_ID_START + 276;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_ID = PA_HMI_HEADER_ID_START + 277;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_ENTRY = PA_HMI_HEADER_ID_START + 278;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_EXIT = PA_HMI_HEADER_ID_START + 279;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_UPDATE_PROFILE_VIEW = PA_HMI_HEADER_ID_START + 280;

    /**
     * Variables related to PersonalAccountBaseFragment
     */
    public static final int PA_BASE_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 281;
    public static final int PA_BASE_FRAGMENT_UPDATE_TABS = PA_HMI_HEADER_ID_START + 283;
    public static final int PA_BASE_FRAGMENT_ACCOUNT_SWITCH_COMPLETED = PA_HMI_HEADER_ID_START + 284;
    public static final int PA_BASE_FRAGMENT_ACCOUNT_DETAILS_UPDATE = PA_HMI_HEADER_ID_START + 285;
    public static final int PA_BASE_FRAGMENT_ACCOUNT_LOADING = PA_HMI_HEADER_ID_START + 286;
    public static final int PA_BASE_FRAGMENT_ACCOUNT_SWITCHING_ID = PA_HMI_HEADER_ID_START + 287;
    public static final int PA_BASE_FRAGMENT_SWITCH_TO_LAST_ACCOUNT = PA_HMI_HEADER_ID_START + 289;
    public static final int PA_BASE_FRAGMENT_ACCOUNT_DELETING_ID = PA_HMI_HEADER_ID_START + 290;
    public static final int PA_BASE_FRAGMENT_SHOW_LOADING_POPUP = PA_HMI_HEADER_ID_START + 291;
    public static final int PA_BASE_FRAGMENT_SWITCH_TAB_ID = PA_HMI_HEADER_ID_START + 292;
    public static final int PA_BASE_FRAGMENT_UPDATE_ALL_TAB_VIEW = PA_HMI_HEADER_ID_START + 293;
    public static final int PA_BASE_FRAGMENT_UPDATE_EDIT_TAB_VIEW = PA_HMI_HEADER_ID_START + 294;
    public static final int PA_BASE_FRAGMENT_INITIALIZE = PA_HMI_HEADER_ID_START + 295;
    public static final int PA_BASE_FRAGMENT_REGISTER_TUNE_KNOB = PA_HMI_HEADER_ID_START + 296;
    public static final int PA_BASE_FRAGMENT_UNREGISTER_TUNE_KNOB = PA_HMI_HEADER_ID_START + 297;
    public static final int PA_BASE_FRAGMENT_OPEN_CUSTOM_LARGE_WELCOME = PA_HMI_HEADER_ID_START + 702;


    /**
     * Variables related to PersonalAccountAllTabFragment
     */
    public static final int PA_ALL_FRAGMENT_ON_TOUCH = PA_HMI_HEADER_ID_START + 299;
    public static final int PA_ALL_FRAGMENT_PAGE_SELECTED = PA_HMI_HEADER_ID_START + 300;
    public static final int PA_ALL_FRAGMENT_PAGE_UNSELECTED = PA_HMI_HEADER_ID_START + 301;
    public static final int PA_ALL_FRAGMENT_UPDATE_VIEW = PA_HMI_HEADER_ID_START + 302;
    public static final int PA_ALL_FRAGMENT_PROFILE_SWITCH_COMPLETED = PA_HMI_HEADER_ID_START + 303;
    public static final int PA_ALL_FRAGMENT_DISABLE_ADD_NEW_BTN = PA_HMI_HEADER_ID_START + 304;
    public static final int PA_ALL_FRAGMENT_ENABLE_ADD_NEW_BTN = PA_HMI_HEADER_ID_START + 305;
    public static final int PA_ALL_FRAGMENT_ENABLE_RESTRICTION = PA_HMI_HEADER_ID_START + 306;
    public static final int PA_ALL_FRAGMENT_DISABLE_RESTRICTION = PA_HMI_HEADER_ID_START + 307;
    public static final int PA_ALL_FRAGMENT_PROFILE_ORDER_SUCCESS_STATUS = PA_HMI_HEADER_ID_START + 308;
    public static final int PA_ALL_FRAGMENT_PROFILE_ORDER_FAILURE_STATUS = PA_HMI_HEADER_ID_START + 309;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_POSITION = PA_HMI_HEADER_ID_START + 310;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_ID = PA_HMI_HEADER_ID_START + 311;
    public static final int PA_ALL_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 312;
    public static final int PA_ALL_FRAGMENT_OPEN_ADD_NEW = PA_HMI_HEADER_ID_START + 313;
    public static final int PA_ALL_FRAGMENT_POPUP_WITH_BONK_TONE = PA_HMI_HEADER_ID_START + 314;
    public static final int PA_ALL_FRAGMENT_SHOW_INFO_PAGE = PA_HMI_HEADER_ID_START + 315;
    public static final int PA_ALL_FRAGMENT_LOAD_VIEW = PA_HMI_HEADER_ID_START + 317;
    public static final int PA_ALL_FRAGMENT_SWITCH_TO_EDIT_TAB = PA_HMI_HEADER_ID_START + 318;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_ENTRY = PA_HMI_HEADER_ID_START + 319;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_EXIT = PA_HMI_HEADER_ID_START + 320;
    public static final int PA_ALL_FRAGMENT_REORDER_ITEMS_ENTRY = PA_HMI_HEADER_ID_START + 321;
    public static final int PA_ALL_FRAGMENT_REORDER_ITEMS_EXIT = PA_HMI_HEADER_ID_START + 322;
    public static final int PA_ALL_FRAGMENT_DISABLE_ACCOUNT_SWITCH = PA_HMI_HEADER_ID_START + 325;
    public static final int PA_ALL_FRAGMENT_ENABLE_ACCOUNT_SWITCH = PA_HMI_HEADER_ID_START + 326;
    public static final int PA_ALL_FRAGMENT_ON_DRAG_ACTION = PA_HMI_HEADER_ID_START + 327;


    /**
     * Variables related to PersonalAccountAddNameFragment
     */
    public static final int PA_ADD_NAME_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 328;
    public static final int PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 329;
    public static final int PA_ADD_NAME_FRAGMENT_INIT_KEYBOARD = PA_HMI_HEADER_ID_START + 330;
    public static final int PA_ADD_NAME_FRAGMENT_CLICK_ID = PA_HMI_HEADER_ID_START + 331;
    public static final int PA_ADD_NAME_FRAGMENT_ON_DISMISS = PA_HMI_HEADER_ID_START + 332;
    public static final int PA_ADD_NAME_FRAGMENT_OPEN_CANCEL_SCREEN = PA_HMI_HEADER_ID_START + 333;
    public static final int PA_ADD_NAME_FRAGMENT_SHOW_CHOOSE_AVATAR_VIEW = PA_HMI_HEADER_ID_START + 334;
    public static final int PA_ADD_NAME_FRAGMENT_SHOW_CHOOSE_AVATAR_VIEW_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 335;

    /**
     * Variables related to ChangeAvatarAdapter
     */
    public static final int CHANGE_AVATAR_ADAPTER_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 336;
    public static final int CHANGE_AVATAR_ADAPTER_ON_CREATE_VIEW_HOLDER_VIEW_TYPE = PA_HMI_HEADER_ID_START + 337;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_POSITION = PA_HMI_HEADER_ID_START + 338;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 339;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_AVATAR_TYPE = PA_HMI_HEADER_ID_START + 340;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_TEXT = PA_HMI_HEADER_ID_START + 341;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_TEXT_COLOR = PA_HMI_HEADER_ID_START + 342;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_TEXT_BG_COLOR = PA_HMI_HEADER_ID_START + 343;
    public static final int CHANGE_AVATAR_ADAPTER_ITEM_COUNT = PA_HMI_HEADER_ID_START + 344;
    public static final int CHANGE_AVATAR_ADAPTER_SELECTED_AVATAR = PA_HMI_HEADER_ID_START + 345;
    public static final int CHANGE_AVATAR_ADAPTER_SELECT_POSITION = PA_HMI_HEADER_ID_START + 346;
    public static final int CHANGE_AVATAR_ADAPTER_VIEW_HOLDER = PA_HMI_HEADER_ID_START + 347;
    public static final int CHANGE_AVATAR_ADAPTER_VIEW_HOLDER_ON_CLICK = PA_HMI_HEADER_ID_START + 348;

    /**
     * Variables related to EditPersonalAccountListAdapter
     */
    public static final int EDIT_PA_ADAPTER_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 349;
    public static final int EDIT_PA_ADAPTER_ON_CREATE_VIEW_HOLDER_VIEW_TYPE = PA_HMI_HEADER_ID_START + 350;
    public static final int EDIT_PA_ADAPTER_ON_BIND_VIEW_HOLDER_POSITION = PA_HMI_HEADER_ID_START + 351;
    public static final int EDIT_PA_ADAPTER_OTHER_MODEL_LIST_SETUP_POSITION = PA_HMI_HEADER_ID_START + 352;
    public static final int EDIT_PA_ADAPTER_WL_MODEL_LIST_SETUP_POSITION = PA_HMI_HEADER_ID_START + 588;
    public static final int EDIT_PA_ADAPTER_TORO_MODEL_LIST_SETUP_POSITION = PA_HMI_HEADER_ID_START + 353;
    public static final int EDIT_PA_ADAPTER_GET_ITEM_COUNT = PA_HMI_HEADER_ID_START + 354;
    public static final int EDIT_PA_ADAPTER_SET_DD_STATUS = PA_HMI_HEADER_ID_START + 355;
    public static final int EDIT_PA_ADAPTER_SET_VEHICLE_MODEL = PA_HMI_HEADER_ID_START + 356;
    public static final int EDIT_PA_ADAPTER_SET_LIST_ITEM_POSITION = PA_HMI_HEADER_ID_START + 357;
    public static final int EDIT_PA_ADAPTER_ENABLE_LIST_ITEM_POSITION = PA_HMI_HEADER_ID_START + 358;
    public static final int EDIT_PA_ADAPTER_DISABLE_LIST_ITEM_POSITION = PA_HMI_HEADER_ID_START + 359;
    public static final int EDIT_PA_ADAPTER_LIST_VIEW_HOLDER = PA_HMI_HEADER_ID_START + 360;
    public static final int EDIT_PA_ADAPTER_UPDATE_SELECTED_LIST_POSITION = PA_HMI_HEADER_ID_START + 361;
    public static final int EDIT_PA_ADAPTER_UPDATE_SELECTED_LIST_STATUS = PA_HMI_HEADER_ID_START + 362;

    /**
     * Variables related to PersonalAccountInfoAdapter
     */
    public static final int PA_INFO_ADAPTER_GET_VIEW_POSITION = PA_HMI_HEADER_ID_START + 363;
    public static final int PA_INFO_ADAPTER_BUILD_INFO_TEXT = PA_HMI_HEADER_ID_START + 364;
    public static final int PA_INFO_ADAPTER_BUILD_SUB_CONTENT_ONE = PA_HMI_HEADER_ID_START + 365;
    public static final int PA_INFO_ADAPTER_BUILD_SUB_CONTENT_TWO = PA_HMI_HEADER_ID_START + 366;
    public static final int PA_INFO_ADAPTER_BUILD_SUB_CONTENT_THREE = PA_HMI_HEADER_ID_START + 367;

    /**
     * Variables related to PersonalAccountListAdapter
     */
    public static final int PA_LIST_ADAPTER_GET_COUNT = PA_HMI_HEADER_ID_START + 368;
    public static final int PA_LIST_ADAPTER_GET_ITEM_POSITION = PA_HMI_HEADER_ID_START + 369;
    public static final int PA_LIST_ADAPTER_GET_ITEM_ID = PA_HMI_HEADER_ID_START + 370;
    public static final int PA_LIST_ADAPTER_GET_VIEW_POSITION = PA_HMI_HEADER_ID_START + 371;
    public static final int PA_LIST_ADAPTER_BUILD_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 372;
    public static final int PA_LIST_ADAPTER_BUILD_ACTIVE_ACCOUNT = PA_HMI_HEADER_ID_START + 373;
    public static final int PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_COUNT = PA_HMI_HEADER_ID_START + 374;
    public static final int PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_SLELECTED = PA_HMI_HEADER_ID_START + 592;
    public static final int PA_LIST_ADAPTER_BUILD_AVATAR_TYPE = PA_HMI_HEADER_ID_START + 375;
    public static final int PA_LIST_ADAPTER_LOAD_AVATAR_ID = PA_HMI_HEADER_ID_START + 376;
    public static final int PA_LIST_ADAPTER_LOAD_COLOR_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 377;
    public static final int PA_LIST_ADAPTER_LOAD_COLOR_TEXT = PA_HMI_HEADER_ID_START + 378;
    public static final int PA_LIST_ADAPTER_LOAD_COLOR_TEXT_COLOR = PA_HMI_HEADER_ID_START + 379;
    public static final int PA_LIST_ADAPTER_LOAD_COLOR_TEXT_BG_COLOR = PA_HMI_HEADER_ID_START + 380;

    /**
     * Variable related to RecyclerListItemClickListener
     */
    public static final int RECYCLER_LIST_CLICK_LISTENER_IS_CLICKABLE = PA_HMI_HEADER_ID_START + 381;

    /**
     * Variables related to PersonalAccountPreferencePresenter
     */
    public static final int PA_PREFERENCES_PRESENTER_ADD_PROFILE_NAME = PA_HMI_HEADER_ID_START + 382;
    public static final int PA_PREFERENCES_PRESENTER_ADD_AVATAR = PA_HMI_HEADER_ID_START + 383;
    public static final int PA_PREFERENCES_PRESENTER_ADD_RESTORE_PREFERENCES = PA_HMI_HEADER_ID_START + 384;
    public static final int PA_PREFERENCES_PRESENTER_ADD_PROFILE_CREATION_STATUS = PA_HMI_HEADER_ID_START + 385;

    /**
     * Variables related to PersonalAccountPopupPresenter
     */
    public static final int PA_POPUP_PRESENTER_SHOW_POPUP_TYPE = PA_HMI_HEADER_ID_START + 386;
    public static final int PA_POPUP_PRESENTER_SHOW_POPUP_STATUS = PA_HMI_HEADER_ID_START + 387;
    public static final int PA_POPUP_PRESENTER_DISMISS_POPUP_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 388;
    public static final int PA_POPUP_PRESENTER_DISMISS_POPUP_STATUS = PA_HMI_HEADER_ID_START + 389;
    public static final int PA_POPUP_PRESENTER_REGISTER_INTENT_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 390;

    /**
     * Variables related to PersonalAccountEditTabPresenter
     */
    public static final int PA_EDIT_PRESENTER_GET_DD_STATUS = PA_HMI_HEADER_ID_START + 391;
    public static final int PA_EDIT_PRESENTER_ON_DD_STATUS_CHANGED_STATUS = PA_HMI_HEADER_ID_START + 392;
    public static final int PA_EDIT_PRESENTER_NOTIFY_DD_STATUS = PA_HMI_HEADER_ID_START + 393;

    /**
     * Variables related to PersonalAccountDialogPresenter
     */
    public static final int PA_DIALOG_PRESENTER_GET_DD_STATUS = PA_HMI_HEADER_ID_START + 111;
    public static final int PA_DIALOG_PRESENTER_ON_DD_STATUS_CHANGED_STATUS = PA_HMI_HEADER_ID_START + 112;

    /**
     * Variables related to PersonalAccountDeletePresenter
     */
    public static final int PA_DELETE_PRESENTER_DELETE_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 113;
    public static final int PA_DELETE_PRESENTER_DELETE_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 394;

    /**
     * Variable related to PersonalAccountChooseAvatarPresenter
     */
    public static final int PA_CHOOSE_AVATAR_PRESENTER_AVAILABLE_AVATAR_COUNT = PA_HMI_HEADER_ID_START + 395;

    /**
     * Variables related to PersonalAccountChangeWelcomePopupPresenter
     */
    public static final int PA_CHANGE_WELCOME_POPUP_PRESENTER_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 396;
    public static final int PA_CHANGE_WELCOME_POPUP_PRESENTER_NEW_POPUP_SIZE = PA_HMI_HEADER_ID_START + 397;
    public static final int PA_CHANGE_WELCOME_POPUP_PRESENTER_SET_POPUP_SIZE_STATUS = PA_HMI_HEADER_ID_START + 398;

    /**
     * Variables related to PersonalAccountChangeNamePresenter
     */
    public static final int PA_CHANGE_NAME_PRESENTER_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 399;
    public static final int PA_CHANGE_NAME_PRESENTER_NEW_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 400;
    public static final int PA_CHANGE_NAME_PRESENTER_SET_ACCOUNT_NAME_STATUS = PA_HMI_HEADER_ID_START + 401;

    /**
     * Variables related to PersonalAccountChangeAvatarPresenter
     */
    public static final int PA_CHANGE_AVATAR_PRESENTER_SET_AVATAR_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 402;
    public static final int PA_CHANGE_AVATAR_PRESENTER_SET_AVATAR_ID = PA_HMI_HEADER_ID_START + 403;
    public static final int PA_CHANGE_AVATAR_PRESENTER_SET_AVATAR_STATUS = PA_HMI_HEADER_ID_START + 404;

    /**
     * Variables related to PersonalAccountBasePresenter
     */
    public static final int PA_BASE_PRESENTER_SERVICE_CONNECTION_STATUS = PA_HMI_HEADER_ID_START + 405;
    public static final int PA_BASE_PRESENTER_ACCOUNT_SWITCH_ID = PA_HMI_HEADER_ID_START + 406;
    public static final int PA_BASE_PRESENTER_ACCOUNT_DELETING_ID = PA_HMI_HEADER_ID_START + 407;

    /**
     * Variables related to PersonalAccountAllTabPresenter
     */
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_COUNT = PA_HMI_HEADER_ID_START + 408;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_DD_STATUS = PA_HMI_HEADER_ID_START + 409;
    public static final int PA_ALL_PRESENTER_SWITCH_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 410;
    public static final int PA_ALL_PRESENTER_SWITCH_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 411;
    public static final int PA_ALL_PRESENTER_SET_PROFILE_ORDER_STATUS = PA_HMI_HEADER_ID_START + 412;
    public static final int PA_ALL_PRESENTER_GET_DD_STATUS = PA_HMI_HEADER_ID_START + 413;

    /**
     * Variables related to PersonalAccountAllTabModel
     */
    public static final int PA_ALL_MODEL_SWITCH_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 414;
    public static final int PA_ALL_MODEL_SWITCH_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 415;
    public static final int PA_ALL_MODEL_GET_DD_STATUS = PA_HMI_HEADER_ID_START + 416;
    public static final int PA_ALL_MODEL_NOTIFY_PROPERTY_CHANGE_PROPERTY_TYPE = PA_HMI_HEADER_ID_START + 417;
    public static final int PA_ALL_MODEL_NOTIFY_PROPERTY_CHANGE_DATA = PA_HMI_HEADER_ID_START + 418;

    /**
     * Variables related to PersonalAccountBaseModel
     */
    public static final int PA_BASE_MODEL_ACTIVE_ACCOUNT_SWITCHING_ID = PA_HMI_HEADER_ID_START + 419;
    public static final int PA_BASE_MODEL_NOTIFY_PROPERTY_CHANGE_PROPERTY_TYPE = PA_HMI_HEADER_ID_START + 420;
    public static final int PA_BASE_MODEL_NOTIFY_PROPERTY_CHANGE_DATA = PA_HMI_HEADER_ID_START + 421;

    /**
     * Variables related to PersonalAccountChangeAvatarModel
     */
    public static final int PA_CHANGE_AVATAR_MODEL_SET_AVATAR_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 422;
    public static final int PA_CHANGE_AVATAR_MODEL_SET_AVATAR_ID = PA_HMI_HEADER_ID_START + 423;
    public static final int PA_CHANGE_AVATAR_MODEL_SET_AVATAR_STATUS = PA_HMI_HEADER_ID_START + 424;

    /**
     * Variables related to PersonalAccountChangeNameModel
     */
    public static final int PA_CHANGE_NAME_MODEL_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 425;
    public static final int PA_CHANGE_NAME_MODEL_NEW_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 426;
    public static final int PA_CHANGE_NAME_MODEL_SET_ACCOUNT_NAME_STATUS = PA_HMI_HEADER_ID_START + 427;

    /**
     * Variables related to PersonalAccountChangeWelcomePopupModel
     */
    public static final int PA_CHANGE_WELCOME_POPUP_MODEL_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 428;
    public static final int PA_CHANGE_WELCOME_POPUP_MODEL_NEW_POPUP_SIZE = PA_HMI_HEADER_ID_START + 429;
    public static final int PA_CHANGE_WELCOME_POPUP_MODEL_SET_POPUP_SIZE_STATUS = PA_HMI_HEADER_ID_START + 430;

    /**
     * Variables related to PersonalAccountDeleteModel
     */
    public static final int PA_DELETE_MODEL_DELETE_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 431;
    public static final int PA_DELETE_MODEL_DELETE_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 432;
    public static final int PA_DELETE_MODEL_SWITCH_TO_LAST_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 433;

    /**
     * Variables related to PersonalAccountPopupModel
     */
    public static final int PA_POPUP_MODEL_HANDLE_POPUP_DISPLAY_POPUP_TYPE = PA_HMI_HEADER_ID_START + 434;
    public static final int PA_POPUP_DISMISS_POPUP_STATUS = PA_HMI_HEADER_ID_START + 435;
    public static final int PA_POPUP_SHOW_POPUP_TYPE = PA_HMI_HEADER_ID_START + 436;
    public static final int PA_POPUP_SHOW_POPUP_POPUP_TYPE = PA_HMI_HEADER_ID_START + 437;

    /**
     * Variables related to PersonalAccountPreferenceModel
     */
    public static final int PA_PREFERENCES_MODEL_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 438;
    public static final int PA_PREFERENCES_MODEL_AVATAR = PA_HMI_HEADER_ID_START + 439;
    public static final int PA_PREFERENCES_MODEL_RESTORE_PREFERENCES = PA_HMI_HEADER_ID_START + 440;
    public static final int PA_PREFERENCES_MODEL_ADD_PROFILE_STATUS = PA_HMI_HEADER_ID_START + 441;

    /**
     * Variables related to PersonalAccountPropertyPool
     */
    public static final int PA_PROPERTY_POOL_PROPERTY_TYPE = PA_HMI_HEADER_ID_START + 442;
    public static final int PA_PROPERTY_POOL_GET_OBSERVABLE_PROPERTY_TYPE = PA_HMI_HEADER_ID_START + 443;

    /**
     * Variables related to PersonalAccountServiceInterfaceManager
     */
    public static final int PA_SERVICE_INTERFACE_MANAGER_BINDING_SUCCESS = PA_HMI_HEADER_ID_START + 444;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BINDING_FAILURE = PA_HMI_HEADER_ID_START + 445;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 446;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 447;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ON_ACCOUNT_SWITCHING_ID = PA_HMI_HEADER_ID_START + 448;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 449;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_AVATAR = PA_HMI_HEADER_ID_START + 450;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_PREFERENCES = PA_HMI_HEADER_ID_START + 451;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 452;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_ACTIVE_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 453;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_NAME_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 454;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_NAME_NEW_NAME = PA_HMI_HEADER_ID_START + 455;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_NAME_STATUS = PA_HMI_HEADER_ID_START + 456;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_POPUP_STATUS = PA_HMI_HEADER_ID_START + 457;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_POPUP_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 458;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_POPUP_NEW_SIZE = PA_HMI_HEADER_ID_START + 459;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_STATUS = PA_HMI_HEADER_ID_START + 460;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 461;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_NUMBER = PA_HMI_HEADER_ID_START + 462;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_AVATAR_STATUS = PA_HMI_HEADER_ID_START + 463;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_AVATAR_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 464;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_AVATAR_ID = PA_HMI_HEADER_ID_START + 465;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_PROFILE_ORDER_STATUS = PA_HMI_HEADER_ID_START + 466;
    public static final int PA_SERVICE_INTERFACE_MANAGER_DELETE_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 467;
    public static final int PA_SERVICE_INTERFACE_MANAGER_DELETE_ACCOUNT_STATUS = PA_HMI_HEADER_ID_START + 468;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_DD_JUDGMENT_STATUS = PA_HMI_HEADER_ID_START + 470;
    public static final int PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_ENTRY = PA_HMI_HEADER_ID_START + 471;
    public static final int PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_EXIT = PA_HMI_HEADER_ID_START + 472;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_VEHICLE_MODEL = PA_HMI_HEADER_ID_START + 473;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_REGISTER_ENTRY = PA_HMI_HEADER_ID_START + 474;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_REGISTER_EXIT = PA_HMI_HEADER_ID_START + 475;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_UNREGISTER_ENTRY = PA_HMI_HEADER_ID_START + 476;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_UNREGISTER_EXIT = PA_HMI_HEADER_ID_START + 477;
    public static final int PA_SERVICE_INTERFACE_MANAGER_UPDATE_POOL_PROPERTY = PA_HMI_HEADER_ID_START + 478;
    public static final int PA_SERVICE_INTERFACE_MANAGER_UPDATE_POOL_VALUE = PA_HMI_HEADER_ID_START + 479;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED = PA_HMI_HEADER_ID_START + 480;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_DISCONNECTED = PA_HMI_HEADER_ID_START + 481;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_BROWSE_ENTER = PA_HMI_HEADER_ID_START + 482;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_SCROLL_RIGHT_STEP_SIZE
            = PA_HMI_HEADER_ID_START + 483;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_SCROLL_LEFT_STEP_SIZE = PA_HMI_HEADER_ID_START + 484;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_SCREEN_OFF_EVENT = PA_HMI_HEADER_ID_START + 485;
    public static final int PA_SERVICE_INTERFACE_MANAGER_RESTRICTION_STATE_CHANGE_JUDGMENT_TYPE
            = PA_HMI_HEADER_ID_START + 486;
    public static final int PA_SERVICE_INTERFACE_MANAGER_RESTRICTION_STATE_CHANGE_RESTRICTION_STATE
            = PA_HMI_HEADER_ID_START + 487;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_STATUS
            = PA_HMI_HEADER_ID_START + 488;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_LAST_ACTIVE_PROFILE_SCREEN_ID
            = PA_HMI_HEADER_ID_START + 599;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_LAST_ACTIVE_PROFILE_SCREEN_ID
            = PA_HMI_HEADER_ID_START + 600;

    /**
     * Variables related to PersonalAccountWelcomePopupCancel
     */
    public static final int PA_WELCOME_POPUP_CANCEL_SHOW_POPUP = PA_HMI_HEADER_ID_START + 489;
    public static final int PA_WELCOME_POPUP_CANCEL_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 490;
    public static final int PA_WELCOME_POPUP_CANCEL_DISMISS_POPUP = PA_HMI_HEADER_ID_START + 491;
    public static final int PA_WELCOME_POPUP_CANCEL_DISPLAY_POSITION = PA_HMI_HEADER_ID_START + 492;
    public static final int PA_WELCOME_POPUP_CANCEL_REGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 493;
    public static final int PA_WELCOME_POPUP_CANCEL_UNREGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 494;
    public static final int PA_WELCOME_POPUP_CANCEL_ON_RECEIVE = PA_HMI_HEADER_ID_START + 495;

    /**
     * Variable related to PersonalAccountConfirmPopup
     */
    public static final int PA_CONFIRM_POPUP_SHOW_POPUP = PA_HMI_HEADER_ID_START + 496;
    public static final int PA_CONFIRM_POPUP_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 497;
    public static final int PA_CONFIRM_POPUP_DISMISS_POPUP = PA_HMI_HEADER_ID_START + 498;
    public static final int PA_CONFIRM_POPUP_REGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 500;
    public static final int PA_CONFIRM_POPUP_UNREGISTER_RECEIVER = PA_HMI_HEADER_ID_START + 501;
    public static final int PA_CONFIRM_POPUP_ON_RECEIVE_ACTION = PA_HMI_HEADER_ID_START + 502;

    public static final int PA_ALL_FRAGMENT_UPDATE_VIEW_PROFILE_LIST_NOT_NULL = PA_HMI_HEADER_ID_START + 503;
    public static final int PA_ALL_FRAGMENT_UPDATE_VIEW_PROFILE_LIST_NULL = PA_HMI_HEADER_ID_START + 504;
    public static final int PA_ALL_FRAGMENT_UPDATE_VIEW_PROFILE_SIZE = PA_HMI_HEADER_ID_START + 505;
    public static final int PA_ALL_FRAGMENT_ON_RESUME = PA_HMI_HEADER_ID_START + 506;
    public static final int PA_ALL_FRAGMENT_SHOW_DD_POPUP = PA_HMI_HEADER_ID_START + 507;
    public static final int PA_ALL_FRAGMENT_DISABLE_RESTRICTION_VALET_ACTIVE = PA_HMI_HEADER_ID_START + 508;
    public static final int PA_ALL_FRAGMENT_DISABLE_RESTRICTION_VALET_NOT_ACTIVE = PA_HMI_HEADER_ID_START + 509;
    public static final int PA_ALL_FRAGMENT_ACTIVATE_VALET_MODE = PA_HMI_HEADER_ID_START + 510;
    public static final int PA_ALL_FRAGMENT_DEACTIVATE_VALET_MODE = PA_HMI_HEADER_ID_START + 511;
    public static final int PA_ALL_FRAGMENT_DEACTIVATE_VALET_MODE_DD_ON = PA_HMI_HEADER_ID_START + 512;
    public static final int PA_ALL_FRAGMENT_DEACTIVATE_VALET_MODE_DD_OFF = PA_HMI_HEADER_ID_START + 513;
    public static final int PA_ALL_FRAGMENT_MAX_REACHED_TEXT_VISIBLE = PA_HMI_HEADER_ID_START + 514;
    public static final int PA_ALL_FRAGMENT_MAX_REACHED_TEXT_INVISIBLE = PA_HMI_HEADER_ID_START + 515;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_VALET_ACTIVE = PA_HMI_HEADER_ID_START + 516;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_VALET_NOT_ACTIVE = PA_HMI_HEADER_ID_START + 517;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_SWITCH_TO_EDIT = PA_HMI_HEADER_ID_START + 518;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_SWITCH_ACCOUNT = PA_HMI_HEADER_ID_START + 519;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_ALL_PROFILE_NULL = PA_HMI_HEADER_ID_START + 520;
    public static final int PA_ALL_FRAGMENT_ITEM_CLICK_ALL_PROFILE_NOT_NULL = PA_HMI_HEADER_ID_START + 521;
    public static final int PA_ALL_FRAGMENT_ON_CLICK_MULTIPLE_ONCLICK = PA_HMI_HEADER_ID_START + 522;
    public static final int PA_ALL_FRAGMENT_ON_CLICK_NO_RESTRICTION_FOR_CLICK = PA_HMI_HEADER_ID_START + 523;
    public static final int PA_ALL_FRAGMENT_ON_CLICK_RESTRICTION_FOR_CLICK = PA_HMI_HEADER_ID_START + 524;
    public static final int PA_ALL_FRAGMENT_ON_CLICK_DD_ON = PA_HMI_HEADER_ID_START + 525;
    public static final int PA_ALL_FRAGMENT_ON_CLICK_DD_OFF = PA_HMI_HEADER_ID_START + 526;
    public static final int PA_ALL_FRAGMENT_ON_CLICK_VIEW_NULL = PA_HMI_HEADER_ID_START + 527;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_EVENT_NULL = PA_HMI_HEADER_ID_START + 528;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_EVENT_NOT_NULL = PA_HMI_HEADER_ID_START + 529;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_LOCAL_STATE_EQUAL_VIEW = PA_HMI_HEADER_ID_START + 530;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_LOCAL_STATE_NOT_EQUAL_VIEW = PA_HMI_HEADER_ID_START + 531;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_DROP_VIEW_NULL = PA_HMI_HEADER_ID_START + 532;
    public static final int PA_ALL_FRAGMENT_DROP_PROFILE_ITEM_DROP_VIEW_NOT_NULL = PA_HMI_HEADER_ID_START + 533;
    public static final int PA_ALL_FRAGMENT_REORDER_TARGET_ITEM_NOT_NULL = PA_HMI_HEADER_ID_START + 534;
    public static final int PA_ALL_FRAGMENT_REORDER_TARGET_ITEM_NULL = PA_HMI_HEADER_ID_START + 535;
    public static final int PA_ALL_FRAGMENT_REORDER_TARGET_ITEM = PA_HMI_HEADER_ID_START + 536;
    public static final int PA_ALL_FRAGMENT_GET_DD_STATUS = PA_HMI_HEADER_ID_START + 537;
    public static final int PA_ALL_FRAGMENT_GET_VALET_STATUS = PA_HMI_HEADER_ID_START + 538;
    public static final int PA_ALL_FRAGMENT_VALET_CONFIRM_POPUP_ENTRY = PA_HMI_HEADER_ID_START + 539;
    public static final int PA_ALL_FRAGMENT_VALET_CONFIRM_POPUP_EXIT = PA_HMI_HEADER_ID_START + 540;
    public static final int PA_ALL_FRAGMENT_SET_RESTRICTION_CANCEL = PA_HMI_HEADER_ID_START + 541;
    public static final int PA_ALL_FRAGMENT_ON_DRAG_ACTION_NULL = PA_HMI_HEADER_ID_START + 542;
    public static final int PA_ALL_FRAGMENT_ON_ATTACH_ENTRY = PA_HMI_HEADER_ID_START + 543;
    public static final int PA_ALL_FRAGMENT_ON_ATTACH_EXIT = PA_HMI_HEADER_ID_START + 544;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ONROOT_VIEW_UPDATE_NULL_POINTER_EXCEPTION
            = PA_HMI_HEADER_ID_START + 545;
    public static final int PA_ALL_FRAGMENT_SET_ACCOUNT_DRAG_LISTENER = PA_HMI_HEADER_ID_START + 546;
    public static final int PA_ALL_FRAGMENT_SHOW_DRAG_BG_STATUS = PA_HMI_HEADER_ID_START + 547;
    public static final int PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_LISTENER_NULL = PA_HMI_HEADER_ID_START + 548;
    public static final int PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_LISTENER_NOT_NULL = PA_HMI_HEADER_ID_START + 549;
    public static final int PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_STARTED = PA_HMI_HEADER_ID_START + 550;
    public static final int PA_ALL_FRAGMENT_SHOW_DRAG_BG_DRAG_ENDED = PA_HMI_HEADER_ID_START + 551;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_LIST_NULL = PA_HMI_HEADER_ID_START + 552;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_LIST_NOT_NULL = PA_HMI_HEADER_ID_START + 553;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_DD_ON = PA_HMI_HEADER_ID_START + 554;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_DD_OFF = PA_HMI_HEADER_ID_START + 555;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_MAX_REACHED = PA_HMI_HEADER_ID_START + 556;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_MAX_NOT_REACHED = PA_HMI_HEADER_ID_START + 557;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_VALET_STATUS = PA_HMI_HEADER_ID_START + 558;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_VALET_ACTIVE = PA_HMI_HEADER_ID_START + 559;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_VALET_NOT_ACTIVE = PA_HMI_HEADER_ID_START + 560;
    public static final int PA_ALL_PRESENTER_ON_DD_STATE_CHANGED = PA_HMI_HEADER_ID_START + 561;
    public static final int PA_ALL_PRESENTER_NOTIFY_DD_DISABLE_RESTRICTION_MODE = PA_HMI_HEADER_ID_START + 562;
    public static final int PA_ALL_PRESENTER_NOTIFY_DD_ENABLE_RESTRICTION_MODE = PA_HMI_HEADER_ID_START + 563;
    public static final int PA_ACTIVITY_INIT_POPUP_CONNECTION_STATUS = PA_HMI_HEADER_ID_START + 564;
    public static final int PA_ACTIVITY_ON_NEW_INTENT = PA_HMI_HEADER_ID_START + 565;
    public static final int PA_ACTIVITY_ON_RESUME_MODULE_SWITCH_STATUS = PA_HMI_HEADER_ID_START + 566;
    public static final int PA_ACTIVITY_ON_RESUME_TAB_POSITION = PA_HMI_HEADER_ID_START + 567;
    public static final int PA_ACTIVITY_ON_RESUME_BASE_FRAGMENT_NULL = PA_HMI_HEADER_ID_START + 568;
    public static final int PA_ACTIVITY_ON_RESUME_BASE_FRAGMENT_NOT_NULL = PA_HMI_HEADER_ID_START + 569;
    public static final int PA_ACTIVITY_ON_RESUME = PA_HMI_HEADER_ID_START + 570;
    public static final int PA_ACTIVITY_UPDATE_CONFIG = PA_HMI_HEADER_ID_START + 571;
    public static final int PA_ACTIVITY_SET_ROOT_UPDATER = PA_HMI_HEADER_ID_START + 572;
    public static final int PA_ACTIVITY_THEME_ON_RECEIVE = PA_HMI_HEADER_ID_START + 573;
    public static final int PA_ACTIVITY_UNREGISTER_THEME = PA_HMI_HEADER_ID_START + 574;
    public static final int PA_ACTIVITY_RESOURCE_CHANGED_ENTRY = PA_HMI_HEADER_ID_START + 575;
    public static final int PA_ACTIVITY_RESOURCE_CHANGED_EXIT = PA_HMI_HEADER_ID_START + 576;
    public static final int PA_ACTIVITY_RESOURCE_CHANGED_CALLBACK_LIST_UPDATE = PA_HMI_HEADER_ID_START + 577;
    public static final int PA_ACTIVITY_RESOURCE_CHANGED_CALLBACK_LIST_EMPTY = PA_HMI_HEADER_ID_START + 578;
    public static final int PA_BASE_FRAGMENT_DRAG_ENDED = PA_HMI_HEADER_ID_START + 579;
    public static final int PA_BASE_FRAGMENT_DRAG_STARTED = PA_HMI_HEADER_ID_START + 580;
    public static final int PA_BASE_FRAGMENT_ON_LOADING_POPUP_DISMISSED = PA_HMI_HEADER_ID_START + 581;
    public static final int PA_BASE_FRAGMENT_CHECK_VALET_STATUS = PA_HMI_HEADER_ID_START + 582;
    public static final int PA_BASE_FRAGMENT_CHECK_VALET_DD_STATUS = PA_HMI_HEADER_ID_START + 583;
    public static final int PA_BASE_FRAGMENT_SHOW_VALET_DEACTIVATE_POPUP = PA_HMI_HEADER_ID_START + 584;
    public static final int PA_BASE_FRAGMENT_UPDATE_CONFIG_ENTRY = PA_HMI_HEADER_ID_START + 585;
    public static final int PA_BASE_FRAGMENT_UPDATE_CONFIG_EXIT = PA_HMI_HEADER_ID_START + 586;
    public static final int PA_BASE_FRAGMENT_UPDATE_CONFIG_TAB_TITLE = PA_HMI_HEADER_ID_START + 587;

    /**
     * Variable related to PersonalAccountMemorySeatSavePopupModel
     */
    public static final int PA_MS_SAVE_POPUP_MODEL_MS_SAVE_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 593;
    public static final int PA_MS_SAVE_POPUP_MODEL_MS_SAVE_ACCOUNT_MS_POSITION = PA_HMI_HEADER_ID_START + 594;

    /**
     * Variable related to PersonalAccountMemorySeatSavePopupPresenter
     */
    public static final int PA_MS_SAVE_POPUP_PRESENTER_SAVE_MS_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 595;
    public static final int PA_MS_SAVE_POPUP_PRESENTER_SAVE_MS_ACCOUNT_POSITION = PA_HMI_HEADER_ID_START + 596;
    public static final int PA_POP_UP_BINDER_NOT_NULL = PA_HMI_HEADER_ID_START + 597;
    public static final int PA_POPUP_SERVICE_MNGR_REMOTE_EXCEPTION = PA_HMI_HEADER_ID_START + 598;
    public static final int PA_POPUP_SERVICE_BINDER_INTENT_IS_NULL = PA_HMI_HEADER_ID_START + 601;
    public static final int PA_REBIND_RESTART_FW_SERVICE_ENTRY = PA_HMI_HEADER_ID_START + 602;
    public static final int PA_REBIND_RESTART_FW_SERVICE_EXIT = PA_HMI_HEADER_ID_START + 603;
    public static final int PA_REBIND_REGISTER_FW_RESTART_ENTRY = PA_HMI_HEADER_ID_START + 604;
    public static final int PA_REBIND_REGISTER_FW_RESTART_EXIT = PA_HMI_HEADER_ID_START + 605;
    public static final int PA_REBIND_REGISTER_FW_RESTART_CONTEXT_NULL = PA_HMI_HEADER_ID_START + 606;
    public static final int PA_REBIND_UNREGISTER_FW_RESTART_CONTEXT_NULL = PA_HMI_HEADER_ID_START + 607;
    public static final int PA_REBIND_UNREGISTER_FW_RESTART_ENTRY = PA_HMI_HEADER_ID_START + 608;
    public static final int PA_KEYBOARD_SHOWING_TRUE = PA_HMI_HEADER_ID_START + 609;
    public static final int PA_EXTENDED_SERVICE_DISCONNECTED = PA_HMI_HEADER_ID_START + 610;
    public static final int PA_EXTENDED_SERVICE_CONNECTED = PA_HMI_HEADER_ID_START + 611;
    public static final int PA_EXTENDED_SERVICE_BINDER_IS_NOT_NULL = PA_HMI_HEADER_ID_START + 612;
    public static final int PA_EXTENDED_SERVICE_BINDER_IS_ENTRY_POPUP = PA_HMI_HEADER_ID_START + 613;
    public static final int PA_UPDATE_RECEIPT_NUMBER_TYPE = PA_HMI_HEADER_ID_START + 614;
    public static final int PA_UPDATE_RECEIPT_NUMBER_R_NUMBER = PA_HMI_HEADER_ID_START + 615;
    public static final int PA_BIND_POPUP_SERVICE_ENTRY = PA_HMI_HEADER_ID_START + 616;
    public static final int PA_BIND_POPUP_SERVICE_SUCCESS = PA_HMI_HEADER_ID_START + 617;
    public static final int PA_BIND_POPUP_SERVICE_FAILED = PA_HMI_HEADER_ID_START + 618;
    public static final int PA_BIND_POPUP_SERVICE_EXCEPTION = PA_HMI_HEADER_ID_START + 619;
    public static final int PA_BIND_POPUP_SERVICE_EXIT = PA_HMI_HEADER_ID_START + 620;
    public static final int PA_POPUP_SERVICE_IS_CONNECTED = PA_HMI_HEADER_ID_START + 621;
    public static final int PA_DISMISS_WITH_TYPE_ENTRY = PA_HMI_HEADER_ID_START + 622;
    public static final int PA_DISMISS_WITH_TYPE_LIST_EMPTY = PA_HMI_HEADER_ID_START + 623;
    public static final int PA_DISMISS_WITH_TYPE_EXIT = PA_HMI_HEADER_ID_START + 624;
    public static final int PA_POPUP_LIST_CONTAINS_KEY = PA_HMI_HEADER_ID_START + 625;
    public static final int PA_POPUP_LIST_CONTAINS_KEY_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 626;
    public static final int PA_POPUP_CANCEL_WITH_TYPE_STATUS = PA_HMI_HEADER_ID_START + 627;
    public static final int PA_POPUP_CANCEL_WITH_TYPE_EXCEPTION = PA_HMI_HEADER_ID_START + 628;
    public static final int PA_POPUP_LIST_NOT_CONTAINS_KEY = PA_HMI_HEADER_ID_START + 629;
    public static final int PA_POPUP_CANCEL_WITH_TYPE_LIST_NULL = PA_HMI_HEADER_ID_START + 630;
    public static final int PA_POPUP_REGISTER_INTENT = PA_HMI_HEADER_ID_START + 631;
    public static final int PA_POPUP_DISMISS_ALL = PA_HMI_HEADER_ID_START + 632;
    public static final int PA_POPUP_DISMISS_ALL_EXCEPTION = PA_HMI_HEADER_ID_START + 633;
    public static final int PA_POPUP_DISMISS_ALL_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 634;
    public static final int PA_POPUP_DISMISS_ALL_STATUS = PA_HMI_HEADER_ID_START + 635;
    public static final int PA_POPUP_SHOW_POPUP_TYPE_STATUS = PA_HMI_HEADER_ID_START + 636;
    public static final int PA_POPUP_SHOW_POPUP_TYPE_EXCEPTION = PA_HMI_HEADER_ID_START + 637;
    public static final int PA_POPUP_DISMISS_POPUP_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 638;
    public static final int PA_POPUP_DISMISS_POPUP_EXCEPTION = PA_HMI_HEADER_ID_START + 639;
    public static final int PA_RECEIVER_ON_FW_RESTART_INTENT = PA_HMI_HEADER_ID_START + 640;
    public static final int PA_POPUP_SERVICE_BINDER_INTENT_IS_NOT_NULL = PA_HMI_HEADER_ID_START + 641;
    public static final int PA_POPUP_SERVICE_BINDER_IS_NULL = PA_HMI_HEADER_ID_START + 642;
    public static final int PA_REBIND_UNREGISTER_FW_RESTART_EXIT = PA_HMI_HEADER_ID_START + 643;
    public static final int PA_LIST_ADAPTER_BUILD_MEMORY_SEAT_UNSLELECTED = PA_HMI_HEADER_ID_START + 644;
    public static final int PA_EDIT_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_EXIT
            = PA_HMI_HEADER_ID_START + 645;
    public static final int PA_EDIT_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_ENTRY
            = PA_HMI_HEADER_ID_START + 646;
    public static final int PA_ALL_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_ENTRY
            = PA_HMI_HEADER_ID_START + 647;
    public static final int PA_ALL_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_EXIT
            = PA_HMI_HEADER_ID_START + 648;
    public static final int PA_INFO_SCROLL_DOWN_COMPONENTS = PA_HMI_HEADER_ID_START + 649;
    public static final int PA_INFO_INITIALISE_SCROLL_BAR = PA_HMI_HEADER_ID_START + 650;
    public static final int PA_ALL_FRAGMENT_GET_ACCOUNT_SWITCH_STATUS = PA_HMI_HEADER_ID_START + 651;
    public static final int PA_ACTIVITY_ON_NEWINTENT_SMODULESWITCHSTATUS = PA_HMI_HEADER_ID_START + 652;
    public static final int PA_BASE_PRESENTER_NOTIFY_DD_DISABLE_RESTRICTION_MODE = PA_HMI_HEADER_ID_START + 653;
    public static final int PA_BASE_FRAGMENT_ENABLE_RESTICTION_MODE_ENTRY = PA_HMI_HEADER_ID_START + 654;
    public static final int PA_BASE_FRAGMENT_ENABLE_RESTICTION_MODE_EXIT = PA_HMI_HEADER_ID_START + 655;
    public static final int PA_KEYBOARD_SHOWING_FALSE = PA_HMI_HEADER_ID_START + 656;
    public static final int PA_ADD_NAME_FRAGMENT_CLOSE_ADDNAMEFRAGMENT_ENTRY = PA_HMI_HEADER_ID_START + 657;
    public static final int PA_EXTENDED_SERVICE_BINDER_IS_NULL = PA_HMI_HEADER_ID_START + 658;
    public static final int PA_BROADCAST_ON_RECEIVE_CLEAR_POPUP = PA_HMI_HEADER_ID_START + 659;
    public static final int PA_ALL_FRAGMENT_PREVIOUS_POPUP_VALET_ENTRY = PA_HMI_HEADER_ID_START + 660;
    public static final int PA_ALL_FRAGMENT_PREVIOUS_POPUP_VALET_DEACTIVATE_ENTRY = PA_HMI_HEADER_ID_START + 661;
    public static final int PA_ALL_FRAGMENT_VALET_ENTRY_POPUP_SHOW = PA_HMI_HEADER_ID_START + 662;
    public static final int PA_ALL_FRAGMENT_DD_POPUP_SHOW = PA_HMI_HEADER_ID_START + 663;
    public static final int PA_ALL_FRAGMENT_DD_POPUP_SHOW_VALET_ENTRY = PA_HMI_HEADER_ID_START + 664;
    public static final int PA_ALL_FRAGMENT_DD_POPUP_SHOW_VALET_DEACTIVATE_ENTRY = PA_HMI_HEADER_ID_START + 665;
    public static final int PA_ALL_FRAGMENT_SHOW_DD_POPUP_VALET_ENTRY = PA_HMI_HEADER_ID_START + 666;
    public static final int PA_ALL_FRAGMENT_SHOW_DD_POPUP_VALET_DEACTIVATE_ENTRY = PA_HMI_HEADER_ID_START + 667;
    public static final int PA_ALL_FRAGMENT_SHOW_PREVIOUS_POPUP = PA_HMI_HEADER_ID_START + 668;
    public static final int PA_BASE_FRAGMENT_DISABLE_RESTRICTION_MODE = PA_HMI_HEADER_ID_START + 669;
    public static final int PA_BASE_FRAGMENT_DEACTIVATE_ENTRY_POPUP_STATUS = PA_HMI_HEADER_ID_START + 670;
    public static final int PA_BASE_FRAGMENT_VALET_DEACTIVATE_ENTRY_POPUP_STATUS = PA_HMI_HEADER_ID_START + 671;
    public static final int PA_BASE_FRAGMENT_VALET_DEACTIVATE_POPUP_SHOWN = PA_HMI_HEADER_ID_START + 672;

    /**
     * Variable related to PersonalAccountMeaaKeyBoard
     */
    public static final int PA_MEAA_KEYBOARD_SEND_DATA_ENTRY = PA_HMI_HEADER_ID_START + 673;
    public static final int PA_MEAA_KEYBOARD_SEND_DATA_EXIT = PA_HMI_HEADER_ID_START + 674;
    public static final int PA_MEAA_KEYBOARD_CONNECT_SERVICE_ENTRY = PA_HMI_HEADER_ID_START + 675;
    public static final int PA_MEAA_KEYBOARD_CONNECT_SERVICE_EXIT = PA_HMI_HEADER_ID_START + 676;
    public static final int PA_MEAA_KEYBOARD_BIND_SERVICE_CONNECTION_ENTRY = PA_HMI_HEADER_ID_START + 677;
    public static final int PA_MEAA_KEYBOARD_BIND_SERVICE_CONNECTION_EXIT = PA_HMI_HEADER_ID_START + 678;
    public static final int PA_MEAA_KEYBOARD_UNBIND_SERVICE_CONNECTION_ENTRY = PA_HMI_HEADER_ID_START + 679;
    public static final int PA_MEAA_KEYBOARD_UNBIND_SERVICE_CONNECTION_EXIT = PA_HMI_HEADER_ID_START + 680;
    public static final int PA_MEAA_KEYBOARD_SERVICE_DISCONNECTED_ENTRY = PA_HMI_HEADER_ID_START + 681;
    public static final int PA_MEAA_KEYBOARD_SERVICE_DISCONNECTED_EXIT = PA_HMI_HEADER_ID_START + 682;
    public static final int PA_MEAA_KEYBOARD_SERVICE_CONNECTED_ENTRY = PA_HMI_HEADER_ID_START + 683;
    public static final int PA_MEAA_KEYBOARD_SERVICE_CONNECTED_EXIT = PA_HMI_HEADER_ID_START + 684;
    public static final int PA_MEAA_KEYBOARD_RESPONSE_HANDLER_ENTRY = PA_HMI_HEADER_ID_START + 685;
    public static final int PA_MEAA_KEYBOARD_RESPONSE_HANDLER_EXIT = PA_HMI_HEADER_ID_START + 686;
    public static final int PA_MEAA_KEYBOARD_PARAMETER_INITIALIZE = PA_HMI_HEADER_ID_START + 687;


    public static final int PA_CHANGE_AVATAR_MODEL_ADD_PROFILE_STATUS  = PA_HMI_HEADER_ID_START + 688;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNTS_STATUS  = PA_HMI_HEADER_ID_START + 689;
    public static final int PA_CHOOSE_AVATAR_PRESENTER_PROFILE_CREATION_SUCCESS = PA_HMI_HEADER_ID_START + 690;
    public static final int PA_CHOOSE_AVATAR_PRESENTER_PROFILE_CREATION_FAIL = PA_HMI_HEADER_ID_START + 691;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_PROFILE_CREATION_SUCCESS = PA_HMI_HEADER_ID_START + 692;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_PROFILE_CREATION_FAIL = PA_HMI_HEADER_ID_START + 693;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_OPEN_PREFERENCE_ACCOUNT_ID = PA_HMI_HEADER_ID_START + 694;
    public static final int PA_PREFERENCE_BROADCAST_ON_RECEIVER = PA_HMI_HEADER_ID_START + 695;
    public static final int PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_POPUP_CLOSE = PA_HMI_HEADER_ID_START + 696;
    public static final int PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_RESTORE_DEFAULT = PA_HMI_HEADER_ID_START + 697;
    public static final int PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_ACTION_KEEP_CURRENT
            = PA_HMI_HEADER_ID_START + 698;
    public static final int PA_PREFERENCE_POP_UP_PROFILE_CREATION_STATUS = PA_HMI_HEADER_ID_START + 699;
    public static final int PA_PREFERENCE_POP_UP_PROFILE_CREATION_SUCCESS = PA_HMI_HEADER_ID_START + 700;
    public static final int PA_PREFERENCE_POPUP_SHOW_POPUP = PA_HMI_HEADER_ID_START + 701;

    /**
     * Variables related to PersonalAccountCustomLargeWelcomeFragment
     */
    public static final int PA_CUSTOM_WELCOME_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 703;
    public static final int PA_CUSTOM_WELCOME_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 704;
    public static final int PA_CUSTOM_WELCOME_ACTIVE_ACCOUNT_TITLE = PA_HMI_HEADER_ID_START + 705;
    public static final int PA_CUSTOM_WELCOME_DISMISS = PA_HMI_HEADER_ID_START + 706;
    public static final int PA_CUSTOM_WELCOME_DISMISS_MODULE_SWITCH = PA_HMI_HEADER_ID_START + 707;
    public static final int PA_CUSTOM_WELCOME_DISMISS_BACK = PA_HMI_HEADER_ID_START + 708;
    public static final int PA_CUSTOM_WELCOME_MORE_OPTIONS = PA_HMI_HEADER_ID_START + 709;
    public static final int PA_CUSTOM_WELCOME_TIME_START = PA_HMI_HEADER_ID_START + 710;
    public static final int PA_CUSTOM_WELCOME_TIME_STOP = PA_HMI_HEADER_ID_START + 711;
    public static final int PA_CUSTOM_WELCOME_LIST_ALL_PROFILES = PA_HMI_HEADER_ID_START + 712;
    public static final int PA_CUSTOM_WELCOME_LIST_ALL_PROFILES_LIST_NOT_NULL = PA_HMI_HEADER_ID_START + 713;
    public static final int PA_CUSTOM_WELCOME_LIST_ALL_PROFILES_LIST_NULL = PA_HMI_HEADER_ID_START + 714;
    public static final int PA_CUSTOM_WELCOME_SHOW_DIALOG = PA_HMI_HEADER_ID_START + 715;
    public static final int PA_CUSTOM_WELCOME_PAGE_SELECTED = PA_HMI_HEADER_ID_START + 716;
    public static final int PA_CUSTOM_WELCOME_PAGE_UNSELECTED = PA_HMI_HEADER_ID_START + 717;
    public static final int PA_CUSTOM_WELCOME_ON_RESUME = PA_HMI_HEADER_ID_START + 718;
    public static final int PA_CUSTOM_WELCOME_ITEM_CLICK_POSITION = PA_HMI_HEADER_ID_START + 719;
    public static final int PA_CUSTOM_WELCOME_ITEM_CLICK_ID = PA_HMI_HEADER_ID_START + 720;
    public static final int PA_CUSTOM_WELCOME_ITEM_CLICK_LIST_NOT_NULL = PA_HMI_HEADER_ID_START + 721;
    public static final int PA_CUSTOM_WELCOME_ITEM_CLICK_ACTIVE_ACCOUNT = PA_HMI_HEADER_ID_START + 722;
    public static final int PA_CUSTOM_WELCOME_ITEM_CLICK_SWITCH_ACCOUNT = PA_HMI_HEADER_ID_START + 723;
    public static final int PA_CUSTOM_WELCOME_ITEM_CLICK_ALL_LIST_NULL = PA_HMI_HEADER_ID_START + 724;
    public static final int PA_CUSTOM_WELCOME_LOAD_VIEW = PA_HMI_HEADER_ID_START + 725;
    public static final int PA_CUSTOM_WELCOME_DISTRACTION = PA_HMI_HEADER_ID_START + 726;
    public static final int PA_CUSTOM_WELCOME_ON_ATTACH_ENTRY = PA_HMI_HEADER_ID_START + 727;
    public static final int PA_CUSTOM_WELCOME_ON_ATTACH_EXIT = PA_HMI_HEADER_ID_START + 728;
    public static final int PA_CUSTOM_WELCOME_ON_ROOT_VIEW_UPDATE = PA_HMI_HEADER_ID_START + 729;


    public static final int PA_AVATAR_CATEGORY_UPDATE_ALL_CATEGORY = PA_HMI_HEADER_ID_START + 730;
    public static final int PA_CHANGE_AVATAR_ALL_CATEGORY = PA_HMI_HEADER_ID_START + 731;
    public static final int PA_CHANGE_AVATAR_UPDATE_SELECTED = PA_HMI_HEADER_ID_START + 732;
    public static final int PA_CONFIRM_POPUP_CLOSE_ADD_NAME_FRAGMENT_NULL = PA_HMI_HEADER_ID_START + 733;

    public static final int PA_SERVICE_INTERFACE_MANAGER_UNBIND_SUCCESS = PA_HMI_HEADER_ID_START + 734;
    public static final int PA_SERVICE_INTERFACE_MANAGER_UNBIND_FAILED = PA_HMI_HEADER_ID_START + 735;

    public static final int PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_REGISTER_ENTRY = PA_HMI_HEADER_ID_START + 736;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_REGISTER_EXIT = PA_HMI_HEADER_ID_START + 737;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_UNREGISTER_ENTRY = PA_HMI_HEADER_ID_START + 738;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_UNREGISTER_EXIT = PA_HMI_HEADER_ID_START + 739;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_PRESS = PA_HMI_HEADER_ID_START + 740;

    public static final int PA_INFO_ON_RESUME = PA_HMI_HEADER_ID_START + 741;
    public static final int PA_INFO_ON_PAUSE = PA_HMI_HEADER_ID_START + 742;
    public static final int PA_INFO_MODEL_NOTIFY_PROPERTY_CHANGE_PROPERTY_TYPE = PA_HMI_HEADER_ID_START + 743;
    public static final int PA_INFO_MODEL_NOTIFY_PROPERTY_CHANGE_DATA = PA_HMI_HEADER_ID_START + 744;

    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 745;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 746;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_ON_VIEW_CREATED = PA_HMI_HEADER_ID_START + 747;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_LOAD_COMPONENTS = PA_HMI_HEADER_ID_START + 748;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_SET_BTN_POPUP_SIZE = PA_HMI_HEADER_ID_START + 749;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_UPDATE_EDIT_VIEW = PA_HMI_HEADER_ID_START + 750;
    public static final int PA_EDIT_FRAGMENT_OPEN_MEMORY_SEAT_POPUP = PA_HMI_HEADER_ID_START + 751;
    public static final int PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_VEHICLE_MODEL = PA_HMI_HEADER_ID_START + 752;
    public static final int PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_STATUS = PA_HMI_HEADER_ID_START + 753;

    /**
     * Variable related to cloud info dialog
     */
    public static final int PA_CLOUD_INFO_ON_CREATE_VIEW = PA_HMI_HEADER_ID_START + 755;
    public static final int PA_CLOUD_INFO_INITIALISE_SCROLL_BAR = PA_HMI_HEADER_ID_START + 756;
    public static final int PA_CLOUD_INFO_ADAPTER_INIT = PA_HMI_HEADER_ID_START + 757;
    public static final int PA_CLOUD_INFO_ADAPTER_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 758;
    public static final int PA_EDIT_FRAGMENT_OPEN_CLOUD_INFO = PA_HMI_HEADER_ID_START + 759;

    public static final int PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_INFO = PA_HMI_HEADER_ID_START + 760;
    public static final int PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_DISPLAY_STATUS = PA_HMI_HEADER_ID_START + 761;
    public static final int PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_RECE = PA_HMI_HEADER_ID_START + 762;
    public static final int PA_PREFERENCE_POP_UP_DISMISS_POP_UP_RECE = PA_HMI_HEADER_ID_START + 763;
    public static final int PA_PREFERENCE_BROADCAST_ON_RECEIVER_GET_ACTION = PA_HMI_HEADER_ID_START + 764;
    public static final int PA_PREFERENCE_BROADCAST_ON_RECEIVER_DEFAULT = PA_HMI_HEADER_ID_START + 765;
    public static final int PA_PREFERENCE_BROADCAST_ON_RECEIVER_ACTION_NULL = PA_HMI_HEADER_ID_START + 766;
    public static final int PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_CLOSE_BUTTON = PA_HMI_HEADER_ID_START + 767;
    public static final int PA_PREFERENCE_POP_UP_SAVE_PROFILE_CLOSE_BUTTON_STATUS = PA_HMI_HEADER_ID_START + 768;
    public static final int PA_PREFERENCE_POP_UP_PROFILE_CREATION_SUCCESS_ENTRY = PA_HMI_HEADER_ID_START + 769;
    public static final int PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_TOUCH_OUTSIDE = PA_HMI_HEADER_ID_START + 770;
    public static final int PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_BUTTON_FALSE = PA_HMI_HEADER_ID_START + 771;
    public static final int PA_LIST_ADAPTER_EIGHT_POINT_FOUR_TEN_POINT_ONE = PA_HMI_HEADER_ID_START + 772;
    public static final int PA_LIST_ADAPTER_EIGHT_POINT_FOUR_TEN_POINT_ONE_SELECTED = PA_HMI_HEADER_ID_START + 773;
    public static final int PA_LIST_ADAPTER_NOT_EIGHT_POINT_FOUR_TEN_POINT_ONE = PA_HMI_HEADER_ID_START + 774;
    public static final int PA_LIST_ADAPTER_NOT_EIGHT_POINT_FOUR_TEN_POINT_ONE_SELECTED = PA_HMI_HEADER_ID_START + 775;
    public static final int PA_CUSTOM_WELCOME_ACTIVE_ACCOUNT_TITLE_TEXT = PA_HMI_HEADER_ID_START + 776;
    public static final int PA_WELCOME_LIST_ADAPTER_GET_VIEW_POSITION = PA_HMI_HEADER_ID_START + 777;
    public static final int PA_WELCOME_LIST_ADAPTER_GET_COUNT = PA_HMI_HEADER_ID_START + 778;
    public static final int PA_WELCOME_LIST_ADAPTER_GET_ITEM_POSITION = PA_HMI_HEADER_ID_START + 779;
    public static final int PA_WELCOME_LIST_ADAPTER_GET_ITEM_ID = PA_HMI_HEADER_ID_START + 780;
    public static final int PA_WEL_ADAPT_EIGHT_TEN_POINT_ONE_MEM_SEAT_SELECTED = PA_HMI_HEADER_ID_START + 781;
    public static final int PA_WEL_ADAPT_EIGHT_TEN_POINT_ONE_MEM_SEAT_UNSELECTED = PA_HMI_HEADER_ID_START + 782;
    public static final int PA_WEL_ADAPT_NOT_EIGHT_TEN_POINT_ONE_MEM_SEAT_SELECTED = PA_HMI_HEADER_ID_START + 783;
    public static final int PA_WEL_ADAPT_NOT_EIGHT_TEN_POINT_ONE_MEM_SEAT_UNSELECTED = PA_HMI_HEADER_ID_START + 784;
    public static final int PA_WEL_LIST_ADAPTER_BUILD_ACCOUNT_NAME = PA_HMI_HEADER_ID_START + 785;
    public static final int PA_WEL_LIST_ADAPTER_BUILD_ACTIVE_ACCOUNT = PA_HMI_HEADER_ID_START + 786;
    public static final int PA_WEL_LIST_ADAPTER_BUILD_MEMORY_SEAT_COUNT = PA_HMI_HEADER_ID_START + 787;
    public static final int PA_WEL_ADAPT_RELOAD_SIZE = PA_HMI_HEADER_ID_START + 788;
    public static final int PA_START_POPUP_LOAD_AVATAR_IS_AVATAR_SHAPE = PA_HMI_HEADER_ID_START + 789;
    public static final int PA_SERV_INTERFACE_MNGR_IS_AVATAR_SHAPE = PA_HMI_HEADER_ID_START + 790;

    public static final int PA_CUSTOM_WELCOME_LIST_ALL_PROFILES_LIST_SIZE = PA_HMI_HEADER_ID_START + 791;
    public static final int PA_CUSTOM_WELCOME_LIST_ADAPTER_NULL = PA_HMI_HEADER_ID_START + 792;
    public static final int PA_CUSTOM_WELCOME_LIST_ADAPTER_NOT_NULL = PA_HMI_HEADER_ID_START + 793;
    public static final int PA_WELCOME_LIST_ADAPTER_CONSTRUCTOR = PA_HMI_HEADER_ID_START + 794;
    public static final int PA_ALL_PRESENTER_PROFILE_LIST_BF_HANDLER = PA_HMI_HEADER_ID_START + 795;
    public static final int PA_ALL_PRESENTER_PROFILE_LIST_AF_HANDLER = PA_HMI_HEADER_ID_START + 796;
    public static final int PA_CUSTOM_WELCOME_LIST_ALL_PROFILES_SIZE = PA_HMI_HEADER_ID_START + 797;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ACCOUNTS_SIZE = PA_HMI_HEADER_ID_START + 798;
    public static final int PA_ALL_PRESENTER_LOAD_PROFILE_EXIT = PA_HMI_HEADER_ID_START + 799;
    public static final int PA_CUSTOM_WELCOME_LIST_MALL_PROFILES_SIZE = PA_HMI_HEADER_ID_START + 800;

    public static final int PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_LIST_SIZE_NOT_ZERO = PA_HMI_HEADER_ID_START + 801;
    public static final int PA_ALL_PRESENTER_LOAD_VIEW_PROFILE_LIST_SIZE_ZERO = PA_HMI_HEADER_ID_START + 802;

    public static final int PA_ALL_PRESENTER_LOAD_PROFILE_ENTRY = PA_HMI_HEADER_ID_START + 803;
    public static final int PA_ALL_PRESENTER_PROFILE_LIST_DOING_BACKGROUND_STARTED = PA_HMI_HEADER_ID_START + 804;
    public static final int PA_ALL_PRESENTER_PROFILE_LIST_DOING_BACKGROUND_SIZE = PA_HMI_HEADER_ID_START + 805;
    public static final int PA_ALL_PRESENTER_PROFILE_LIST_POST_EXECUTE = PA_HMI_HEADER_ID_START + 806;
    public static final int PA_BROADCAST_ON_RECEIVE_SERVICE_BIND_REQUEST_STARTED = PA_HMI_HEADER_ID_START + 807;
    public static final int PA_BROADCAST_SHOW_WELCOME_POP_UP_ENTRY = PA_HMI_HEADER_ID_START + 808;
    public static final int PA_BROADCAST_SHOW_WELCOME_POP_UP_CUSTOM_LARGE_FN_CALL = PA_HMI_HEADER_ID_START + 809;
    public static final int PA_BROADCAST_CUSTOM_LARGE_WELCOME_POP_UP = PA_HMI_HEADER_ID_START + 810;

    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_EXCEPTION = PA_HMI_HEADER_ID_START + 811;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_NULL = PA_HMI_HEADER_ID_START + 812;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_ALL_ACCO_ENTRY = PA_HMI_HEADER_ID_START + 813;


    public static final int PA_EDIT_FRAGMENT_DISTRACTION_POPUP_WITH_TONE_MULTIPLE_ONCLICK =
            PA_HMI_HEADER_ID_START + 814;
    public static final int PA_POPUP_DISPLAY_STATUS = PA_HMI_HEADER_ID_START + 815;
    public static final int PA_POPUP_REMOVE_POPUP_STATUS = PA_HMI_HEADER_ID_START + 816;
    public static final int PA_BROADCAST_SHOW_WELCOME_POPUP_STATUS = PA_HMI_HEADER_ID_START + 820;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_CONSTRUCTOR =
            PA_HMI_HEADER_ID_START + 821;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_REGISTER_RECEIVER =
            PA_HMI_HEADER_ID_START + 822;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_SHOW_POPUP_ENTRY =
            PA_HMI_HEADER_ID_START + 823;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_SHOW_POPUP_EXIT =
            PA_HMI_HEADER_ID_START + 824;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_DISMISS_POPUP_ENTRY =
            PA_HMI_HEADER_ID_START + 825;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_DISMISS_POPUP_RECEIPT_NUMBER =
            PA_HMI_HEADER_ID_START + 826;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_LISTENER_ONSTATE_CHANGED_DISPLAY_STATUS =
            PA_HMI_HEADER_ID_START + 827;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_ON_STATE_CHANGED_EXT_INFO =
            PA_HMI_HEADER_ID_START + 828;
    public static final int PA_PREFERENCE_POP_UP_ON_STATE_CHANGED_RECEIPT_NUMBER =
            PA_HMI_HEADER_ID_START + 829;
    public static final int PA_BROADCAST_TUTORIAL_STATUS = PA_HMI_HEADER_ID_START + 830;
    public static final int PA_EDIT_FRAGMENT_CHECK_NEW_PROFILE_SETUP = PA_HMI_HEADER_ID_START + 831;
    public static final int PA_ACTIVITY_ON_RESUME_NEW_PROFILE_SETUP_VALUE =
            PA_HMI_HEADER_ID_START + 832;
    public static final int PA_ALL_FRAGMENT_ENABLE_RESTRICTION_GET_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 833;
    public static final int PA_ALL_FRAGMENT_NOT_SHOW_PREVIOUS_POPUP = PA_HMI_HEADER_ID_START + 834;
    public static final int PA_ALL_FRAGMENT_DISABLE_RESTRICTION_CONTEXT_NULL = PA_HMI_HEADER_ID_START + 835;
    public static final int PA_ALL_FRAGMENT_SHOW_VALETMODE_ENTRY_POPUP = PA_HMI_HEADER_ID_START + 836;
    public static final int PA_ALL_FRAGMENT_OPEN_ADD_NEW_FRAGMENT = PA_HMI_HEADER_ID_START + 837;
    public static final int PA_ALL_FRAGMENT_OPEN_ADD_NEW_FRAGMENT_ADDNAME_TRANSACTION_NULL =
            PA_HMI_HEADER_ID_START + 838;
    public static final int PA_ALL_FRAGMENT_SHOW_INFO_PAGE_FRAGMENT_MANAGER_NULL = PA_HMI_HEADER_ID_START + 839;
    public static final int PA_ALL_FRAGMENT_SWITCH_TO_EDIT_TAB_FAILED = PA_HMI_HEADER_ID_START + 840;
    public static final int PA_ALL_FRAGMENT_VALET_CONFIRM_KEYPAD_FRAGMENT_AVAILABLE = PA_HMI_HEADER_ID_START + 841;
    public static final int PA_ALL_FRAGMENT_VALET_CONFIRM_KEYPAD_ACTIVATION_TRANSACTION_NULL
            = PA_HMI_HEADER_ID_START + 842;
    public static final int PA_ALL_FRAGMENT_VALET_DEACTIVATE_ENTRY_POPUP_SHOW = PA_HMI_HEADER_ID_START + 843;
    public static final int PA_ALL_FRAGMENT_DD_POPUP_NOT_VISIBLE = PA_HMI_HEADER_ID_START + 844;

    public static final int PA_BROADCAST_SHOW_WELCOME_POPUP_TURNEDOFF = PA_HMI_HEADER_ID_START + 845;
    public static final int PA_BROADCAST_ON_RECEIVE_PA_DATA_NULL = PA_HMI_HEADER_ID_START + 846;
    public static final int PA_BROADCAST_ON_RECEIVE_INTENT_ACTION = PA_HMI_HEADER_ID_START + 847;
    public static final int PA_ACTIVITY_PRINT_TAB_POSITION = PA_HMI_HEADER_ID_START + 848;
    public static final int PA_ACTIVITY_ON_PAUSE_BASE_FRAGMENT_NULL = PA_HMI_HEADER_ID_START + 849;
    public static final int PA_ACTIVITY_ON_RESOURCE_CHANGED_HANDLER_NULL = PA_HMI_HEADER_ID_START + 850;
    public static final int PA_CONFIRM_DIALOG_FRAGMENT_ONCLICK_UNKNOWN_VIEW = PA_HMI_HEADER_ID_START + 851;
    public static final int PA_MEAA_KEYBOARD_ON_SEND_DATA_NO_VALUE_MATCH = PA_HMI_HEADER_ID_START + 852;
    public static final int PA_MEAA_KEYBOARD_ON_SEND_REMOTE_EXCEPTION = PA_HMI_HEADER_ID_START + 853;
    public static final int PA_POPUP_MODEL_HANDLE_POPUP_DISPLAY_INVALID = PA_HMI_HEADER_ID_START + 854;
    public static final int PA_POPUP_MODEL_UPDATE_RECEIPT_NUMBER_STATUS_LIST_NULL = PA_HMI_HEADER_ID_START + 855;
    public static final int PA_PROPERTY_POOL_GET_PROFILE_PROPERTY_NOT_SUPPORTED = PA_HMI_HEADER_ID_START + 856;
    public static final int PA_BASE_MODEL_NOTIFY_PROPERTY_CHANGE_INVALID = PA_HMI_HEADER_ID_START + 857;
    public static final int PA_SERVICE_INTERFACE_MANAGER_IS_MEMORY_SEAT_APPLICABLE_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 858;
    public static final int PA_EDIT_TAB_MODEL_TUNEKNOB_REGISTER_SERVICE_NULL = PA_HMI_HEADER_ID_START + 859;
    public static final int EDIT_PA_LIST_ADAPTER_SETUP_LIST_ITEM_NOT_DEFAULT = PA_HMI_HEADER_ID_START + 860;
    public static final int EDIT_PA_LIST_ADAPTER_SETUP_RADIO_ITEM_ITEM_NOT_SET = PA_HMI_HEADER_ID_START + 861;
    public static final int EDIT_PA_LIST_ADAPTER_APPLY_RADIO_BUTTON_PROPERTIES_NOT_APPLIED
            = PA_HMI_HEADER_ID_START + 862;
    public static final int PA_ALL_TAB_MODEL_HANDLE_MESSAGE_PROPERTY_NOT_FOUND = PA_HMI_HEADER_ID_START + 863;
    public static final int PA_ALL_TAB_MODEL_HANDLE_MESSAGE_ISNULL = PA_HMI_HEADER_ID_START + 864;
    public static final int PA_PREFERENCE_POP_UP_PROFILE_SAVE_PROFILE_PREFERENCE_CREATION_FAILED
            = PA_HMI_HEADER_ID_START + 865;
    public static final int PA_PREFERENCE_POP_UP_PROFILE_CREATION_SUCCESS_UNKNOWN_PPARENT_FRAGMENT
            = PA_HMI_HEADER_ID_START + 866;
    public static final int PA_PREFERENCE_POPUP_SHOW_POPUP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 867;
    public static final int HARD_KEY_MEMORYSEAT_CHANGE_POPUP_SHOW_POPUP_VALET_ACCOUNT
            = PA_HMI_HEADER_ID_START + 868;
    public static final int HARD_KEY_MEMORYSEAT_CHANGE_POPUP_SHOW_POPUP_NO_DEFAULT_PROFILE
            = PA_HMI_HEADER_ID_START + 869;
    public static final int HARD_KEY_MEMORYSEAT_CHANGE_POPUP_SHOW_POPUP_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 870;
    public static final int HARD_KEY_MEMORYSEAT_CHANGE_POPUP_ON_STATE_CHANGED_INVALID_DISPLAY_STATUS
            = PA_HMI_HEADER_ID_START + 871;
    public static final int HARD_KEY_MEMORYSEAT_CHANGE_POPUP_CANCEL_BUTTON_CLICKED
            = PA_HMI_HEADER_ID_START + 872;
    public static final int PA_CONFIRM_POPUP_ONSTATE_CHANGED_POPUP_NOT_DISPOSED = PA_HMI_HEADER_ID_START + 873;
    public static final int PA_CONFIRM_POPUP_ON_RECEIVE_INVALID_INTENT = PA_HMI_HEADER_ID_START + 874;
    public static final int PA_EDIT_FRAGMENT_UPDATE_ACTIVE_PROFILE_NULL_DATA = PA_HMI_HEADER_ID_START + 875;
    public static final int PA_EDIT_TAB_FRAGMENT_ONCLICK_UNKNOWN_VIEW = PA_HMI_HEADER_ID_START + 876;
    public static final int PA_EDIT_TAB_FRAGMENT_ONCLICK_INVALID_VIEW = PA_HMI_HEADER_ID_START + 877;
    public static final int PA_EDIT_TAB_FRAGMENT_ONCLICK_NULL_EVENT = PA_HMI_HEADER_ID_START + 878;
    public static final int PA_EDIT_FRAGMENT_SHOW_DD_POPUP_INVALID = PA_HMI_HEADER_ID_START + 879;
    public static final int PA_EDIT_FRAGMENT_SCROLL_ENTER_NOT_IN_PROFILE_EDITTAB = PA_HMI_HEADER_ID_START + 880;
    public static final int PA_EDIT_FRAGMENT_UPDATE_ACCOUNT_NAME_CUSTOM = PA_HMI_HEADER_ID_START + 881;
    public static final int PA_EDIT_FRAGMENT_UPDATE_ACCOUNT_NAME_NULL = PA_HMI_HEADER_ID_START + 882;
    public static final int PA_EDIT_FRAGMENT_UPDATE_AVATAR_INVALID = PA_HMI_HEADER_ID_START + 883;
    public static final int PA_EDIT_FRAGMENT_UPDATE_AVATAR_NULL_DATA = PA_HMI_HEADER_ID_START + 884;
    public static final int PA_EDIT_FRAGMENT_LOAD_RESOURCE_DRAWABLE_ISNULL = PA_HMI_HEADER_ID_START + 885;
    public static final int PA_EDIT_FRAGMENT_LOAD_RESOURCE_ID_NULL = PA_HMI_HEADER_ID_START + 886;
    public static final int PA_EDIT_FRAGMENT_LOAD_AVATAR_COLOR_NO_DEFAULT_PROFILE = PA_HMI_HEADER_ID_START + 887;
    public static final int PA_EDIT_FRAGMENT_LOAD_AVATAR_COLOR_ACCNT_NAME_TEXTCOLOR_TEXTBG_NULL =
            PA_HMI_HEADER_ID_START + 888;
    public static final int PA_EDIT_FRAGMENT_SCROLL_LEFT_NOT_SCROLLED = PA_HMI_HEADER_ID_START + 889;
    public static final int PA_EDIT_FRAGMENT_SCROLL_RIGHT_NOT_SCROLLED = PA_HMI_HEADER_ID_START + 890;
    public static final int PA_EDIT_FRAGMENT_LIST_ITEM_POS_DWN_ITEM_SELECTION_NOT_UPDATED =
            PA_HMI_HEADER_ID_START + 891;
    public static final int PA_EDIT_FRAGMENT_LIST_ITEM_POS_DWN_ITEM_NULL_ADAPTER = PA_HMI_HEADER_ID_START + 892;
    public static final int PA_EDIT_FRAGMENT_LIST_ITEM_POS_UP_SELCTD_ITEM_NOT_UPDATED = PA_HMI_HEADER_ID_START + 893;
    public static final int PA_EDIT_FRAGMENT_ONRADIO_ITEM_CLICK_NO_ACTON_FOR_MENU = PA_HMI_HEADER_ID_START + 894;
    public static final int PA_EDIT_FRAGMENT_OPEN_CLOUD_INFO_NULL_FRAGMENT_MANAGER = PA_HMI_HEADER_ID_START + 895;
    public static final int PA_EDIT_FRAGMENT_OPEN_CLOUD_INFO_NULL_FRAGMENT = PA_HMI_HEADER_ID_START + 896;
    public static final int PA_EDIT_FRAGMENT_SELECTED_ITEM_INVALID = PA_HMI_HEADER_ID_START + 897;
    public static final int PA_EDIT_FRAGMENT_SELECTED_ITEM_NO_ACTION_FOR_MENU = PA_HMI_HEADER_ID_START + 898;
    public static final int PA_EDIT_FRAGMENT_OPEN_VEHICLE_SETTINGS_NULL_CONTEXT = PA_HMI_HEADER_ID_START + 899;
    public static final int PA_EDIT_FRAGMENT_OPEN_DELETE_PROFILE_NULL_FRAGMENT_MANAGER = PA_HMI_HEADER_ID_START + 900;
    public static final int PA_EDIT_FRAGMENT_OPEN_DELETE_PROFILE_NULL_FRAGMENT = PA_HMI_HEADER_ID_START + 901;
    public static final int PA_EDIT_FRAGMENT_OPEN_MEMORYSEAT_SAVE_POPUP_NULL_FRAGMENT_MANAGER =
            PA_HMI_HEADER_ID_START + 902;
    public static final int PA_EDIT_FRAGMENT_OPEN_MEMORYSEAT_SAVE_POPUP_NULL_FRAGMENT = PA_HMI_HEADER_ID_START + 903;
    public static final int PA_EDIT_FRAGMENT_OPEN_PROFILE_INFO_NULL_FRAGMENT_MANAGER = PA_HMI_HEADER_ID_START + 904;
    public static final int PA_EDIT_FRAGMENT_OPEN_PROFILE_INFO_NULL_FRAGMENT = PA_HMI_HEADER_ID_START + 905;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_AVATAR_NULL_FRAGMENT_MANAGER = PA_HMI_HEADER_ID_START + 906;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_AVATAR_NULL_FRAGMENT = PA_HMI_HEADER_ID_START + 907;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_PROFILE_NAME_NULL_FRAGMENT_MANAGER =
            PA_HMI_HEADER_ID_START + 908;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_PROFILE_NAME_NULL_FRAGMENT = PA_HMI_HEADER_ID_START + 909;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_WELCOME_POPUP_NULL_FRAGMENT_MANAGER =
            PA_HMI_HEADER_ID_START + 910;
    public static final int PA_EDIT_FRAGMENT_OPEN_EDIT_WELCOME_POPUP_NULL_FRAGMENT = PA_HMI_HEADER_ID_START + 911;
    public static final int PA_EDIT_FRAGMENT_OPEN_MEMORY_SEAT_SELECTION_POPUP_NULL_FRAGMENT_MANAGER
            = PA_HMI_HEADER_ID_START + 912;
    public static final int PA_EDIT_FRAGMENT_OPEN_MEMORY_SEAT_SELECTION_POPUP_NULL_FRAGMENT
            = PA_HMI_HEADER_ID_START + 913;
    public static final int PA_EDIT_FRAGMENT_ON_ATTACH_NOT_PA_THEMEBASE_ACTIVITY = PA_HMI_HEADER_ID_START + 914;
    public static final int PA_EDIT_TAB_FRAGMENT_UPDATE_ACCOUNT_SCREENS_NULL_FRAGMENT
            = PA_HMI_HEADER_ID_START + 915;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_INVALID_AVATAR_TYPE
            = PA_HMI_HEADER_ID_START + 916;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_NULL_ACCOUNT_NAME
            = PA_HMI_HEADER_ID_START + 917;
    public static final int CHANGE_AVATAR_ADAPTER_ON_BIND_VIEW_HOLDER_NULL_DEFAULTNAME = PA_HMI_HEADER_ID_START + 918;
    public static final int PA_ACC_INFO_ADAPTER_ONCREATE_VIEW_HOLDER_SCREEN_RESOLUTION_NULL
            = PA_HMI_HEADER_ID_START + 919;
    public static final int PA_ACC_INFO_ADAPTER_ONBIND_VIEW_HOLDER_OUTOF_LOOP = PA_HMI_HEADER_ID_START + 920;
    public static final int MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONVIEW_CREATED_NOT_A_DEFAULT_PROFILE
            = PA_HMI_HEADER_ID_START + 921;
    public static final int MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONVIEW_CREATED_GETARGUMENT_NULL =
            PA_HMI_HEADER_ID_START + 922;
    public static final int MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONMEMORYSEAT_SAVE_SUCCESS_ERROR_PARENT_FRAGMENT
            = PA_HMI_HEADER_ID_START + 923;
    public static final int MEMORYSEAT_SAVE_POPUP_FRAGMRNT_ONCLICK_INVALID
            = PA_HMI_HEADER_ID_START + 924;
    public static final int PA_MEAA_KEYBOARD_GETINSTANCE_ALREADY_EXIST
            = PA_HMI_HEADER_ID_START + 925;
    public static final int PA_PROPERTY_POOL_GET_INSTANCE_INSTANCE_ALREADY_EXIST
            = PA_HMI_HEADER_ID_START + 926;
    public static final int PA_EDIT_TAB_MODEL_TUNEKNOB_REGISTER_SERVICE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 927;
    public static final int PA_EDIT_TAB_MODEL_TUNEKNOB_UNREGISTER_SERVICE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 928;
    public static final int PA_EDIT_TAB_MODEL_HANDLE_MESSAGE_INVALID = PA_HMI_HEADER_ID_START + 929;
    public static final int PA_PREFERENCE_POPUP_SHOW_POPUP_ACTIVITY_EXCEPTION = PA_HMI_HEADER_ID_START + 930;
    public static final int PA_HARDKEY_MEMORYSEAT_CHANGE_POPUP_ONACC_LOADED_FINISH = PA_HMI_HEADER_ID_START + 931;
    public static final int PA_CHANGE_NAME_PRESENTER_SET_ACCOUNT_NAME_STATUS_FAILED = PA_HMI_HEADER_ID_START + 932;
    public static final int PA_MS_SAVE_POPUP_PRESENTER_SAVE_MS_ACCOUNT_FAILED = PA_HMI_HEADER_ID_START + 933;
    public static final int PA_CHOOSE_AVATAR_PRESENTER_GET_AVATAR_BYCATEGORY_VIEW_NULL
            = PA_HMI_HEADER_ID_START + 934;
    public static final int PA_CHOOSE_AVATAR_PRESENTER_AVAILABLE_AVATAR_VIEW_NULL = PA_HMI_HEADER_ID_START + 935;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_ONVIEW_CREATED_NULL_ACC_DATA = PA_HMI_HEADER_ID_START + 936;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_ONCLICK_NULL_IMAGE_SELECTED = PA_HMI_HEADER_ID_START + 937;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_ONCLICK_VIEW_ID_INVALID = PA_HMI_HEADER_ID_START + 938;
    public static final int PA_CHOOSE_AVATAR_FRAGMENT_OPEN_PREFERENCE_POPUP_CHOOSE_PREFERENCETC_NULL
            = PA_HMI_HEADER_ID_START + 939;
    public static final int PA_BASE_PRESENTER_SERVICE_CONNECTED_FAILED = PA_HMI_HEADER_ID_START + 940;
    public static final int PA_CHANGE_NAME_FRAGMENT_ON_VIEW_CREATED_CUSTOM_ACCOUNT
            = PA_HMI_HEADER_ID_START + 941;
    public static final int PA_CHANGE_NAME_FRAGMENT_ON_VIEW_CREATED_NO_ACC_DATA
            = PA_HMI_HEADER_ID_START + 942;
    public static final int PA_CHANGE_NAME_FRAGMENT_ONCLICK_INVALID_KEY_EVENT
            = PA_HMI_HEADER_ID_START + 943;
    public static final int PA_CHANGE_NAME_FRAGMENT_ONCLICK_NULL_VIEW = PA_HMI_HEADER_ID_START + 944;
    public static final int PA_WEL_LIST_ADAPTER_BUILD_NOT_A_DEFAULT_PROFILE = PA_HMI_HEADER_ID_START + 945;
    public static final int PA_WEL_LIST_ADAPTER_BUILD_ACCNAME_NULL = PA_HMI_HEADER_ID_START + 946;
    public static final int PA_WEL_LIST_ADAPTER_BUILD_AVATAR_TYPE_INVALID = PA_HMI_HEADER_ID_START + 947;
    public static final int PA_LIST_ADAPTER_BUILD_AVATAR_NULL_AVATARDATA_INSTANCE
            = PA_HMI_HEADER_ID_START + 948;
    public static final int PA_WEL_LIST_ADAPTER_LOAD_AVATAR_IMAGE_ACCDATA_DRAWABLE_NULL
            = PA_HMI_HEADER_ID_START + 949;
    public static final int PA_WEL_LIST_ADAPTER_LOAD_AVATAR_IMAGE_ACCDATA_RESOURCE_ID_NULL =
            PA_HMI_HEADER_ID_START + 950;
    public static final int PA_WEL_LIST_ADAPTER_LOAD_AVATAR_COLOR_NOT_A_DEFAULT_ACC
            = PA_HMI_HEADER_ID_START + 951;
    public static final int PA_WEL_LIST_ADAPTER_LOAD_AVATAR_COLOR_NULL = PA_HMI_HEADER_ID_START + 952;
    public static final int PA_WEL_LIST_ADAPTER_BUILD_NULL_ACC_DATA = PA_HMI_HEADER_ID_START + 953;
    public static final int PA_CHANGE_MS_PRESENTER_SAVE_MS_ACCOUNT_PROFILE_MEMORY_SAVE_FAILED
            = PA_HMI_HEADER_ID_START + 954;
    public static final int PA_LIST_ADAPTER_BUILD_NOT_A_DEFAULT_PROFILE = PA_HMI_HEADER_ID_START + 955;
    public static final int PA_LIST_ADAPTER_BUILD_ACC_NAME_NULL = PA_HMI_HEADER_ID_START + 956;
    public static final int PA_LIST_ADAPTER_BUILD_ACC_DATA_NULL = PA_HMI_HEADER_ID_START + 957;
    public static final int PA_LIST_ADAPTER_BUILD_AVATAR_INVALID_TYPE = PA_HMI_HEADER_ID_START + 958;
    public static final int PA_LIST_ADAPTER_BUILD_AVATAR_NULL_AVATAR_DATA_INSTANCE = PA_HMI_HEADER_ID_START + 959;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_STATUS_NULL = PA_HMI_HEADER_ID_START + 960;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_STATUS_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 961;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_CLOUD_CNCTN_STATUS_NULL
            = PA_HMI_HEADER_ID_START + 962;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_CLOUD_CNTN_STATUS_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 963;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_ACC_SWITCH_STATUS_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 964;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_ACC_SWITCH_STATUS_NULL = PA_HMI_HEADER_ID_START + 965;
    public static final int PA_SERVICE_INTERFACE_MANAGER_START_TIMER_REMOTE_EXCEPTION = PA_HMI_HEADER_ID_START + 966;
    public static final int PA_SERVICE_INTERFACE_MANAGER_START_TIMER_NULL = PA_HMI_HEADER_ID_START + 967;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_TIMER_RUNNING_STATUS_NULL
            = PA_HMI_HEADER_ID_START + 968;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_TIMER_RUNNING_STATUS_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 969;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_TOP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 970;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_TOP_ACTIVITY_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 971;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_REGISTER_NULL = PA_HMI_HEADER_ID_START + 972;
    public static final int PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_UNREGISTER_NULL = PA_HMI_HEADER_ID_START + 973;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_REGISTER_NULL = PA_HMI_HEADER_ID_START + 974;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_UNREGISTER_NULL = PA_HMI_HEADER_ID_START + 975;
    public static final int PA_SERV_INTERFACE_MNGR_IS_AVATAR_SHAPE_SQUARE_NULL = PA_HMI_HEADER_ID_START + 976;
    public static final int PA_SERV_INTERFACE_MNGR_IS_AVATAR_SHAPE_SQUARE_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 977;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_ACC_DATA_NULL = PA_HMI_HEADER_ID_START + 978;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_NULL = PA_HMI_HEADER_ID_START + 979;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_NOT_CONNECTED
            = PA_HMI_HEADER_ID_START + 980;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_IBINDER_NULL = PA_HMI_HEADER_ID_START + 981;
    public static final int PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_APPLICABLE_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 982;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_DEATH_RECIPIENT_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 983;
    public static final int PA_SERVICE_INTERFACE_MANAGER_DELETE_ACC_FAILED = PA_HMI_HEADER_ID_START + 984;
    public static final int PA_SERVICE_INTERFACE_MANAGER_DELETE_ACC_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 985;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_CURRENT_ACC_NME_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 986;
    public static final int PA_SERVICE_INTERFACE_MANAGER_NOTIFY_APP_EVENT_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 987;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_VALET_MODE_PIN_NMBR_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 988;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_VALET_MODE_PIN_NMBR_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 989;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_LAST_ACTIVE_PROFILE_SCREEN_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 990;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_LAST_ACTIVE_PROFILE_SCREEN_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 991;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_LAST_ACTIVE_PROFILE_SCREEN_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 992;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_LAST_ACTIVE_PROFILE_SCREEN_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 993;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ACTIVATE_VALET_MODE_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 994;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ACTIVATE_VALET_MODE_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 995;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_PIN_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 996;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_PIN_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 997;
    public static final int PA_SERVICE_INTERFACE_MANAGER_DEACTIVATE_VALET_MODE_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 998;
    public static final int PA_SERVICE_INTERFACE_MANAGER_DEACTIVATE_VALET_MODE_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 999;
    public static final int PA_LIST_ADAPTER_LOAD_AVATAR_IMAGE_ACCDATA_DRAWABLE_NULL = PA_HMI_HEADER_ID_START + 1000;
    public static final int PA_LIST_ADAPTER_LOAD_AVATAR_IMAGE_ACCDATA_RESOURCE_ID_NULL
            = PA_HMI_HEADER_ID_START + 1001;
    public static final int PA_LIST_ADAPTER_LOAD_AVATAR_COLOR_NOT_A_DEFAULT_COLOR
            = PA_HMI_HEADER_ID_START + 1002;
    public static final int PA_LIST_ADAPTER_LOAD_AVATAR_COLOR_NULL = PA_HMI_HEADER_ID_START + 1003;
    public static final int RECYCLER_LIST_ITEM_ON_INTERCEPT_TCH_EVENT_VIEW_NOT_CLICKABLE
            = PA_HMI_HEADER_ID_START + 1004;
    public static final int RECYCLER_LIST_ITEM_ON_INTERCEPT_TCH_EVENT_NULL = PA_HMI_HEADER_ID_START + 1005;
    public static final int PA_CHANGE_NAME_FRAGMENT_ONATTACH_CONTEXTIS_NOT_AN_INSTANCE
            = PA_HMI_HEADER_ID_START + 1006;
    public static final int PA_POPUP_MODEL_REMOVE_POPUP_STATUS_NULL = PA_HMI_HEADER_ID_START + 1007;
    public static final int PA_EDIT_FRAGMENT_SCROLL_LEFT_IN_BROWSE_SCAN = PA_HMI_HEADER_ID_START + 1008;
    public static final int PA_EDIT_FRAGMENT_DISABLE_RESTRICTION_MODE = PA_HMI_HEADER_ID_START + 1009;
    public static final int PA_EDIT_FRAGMENT_SCROLL_RIGHT_IN_BROWSE_SCAN = PA_HMI_HEADER_ID_START + 1010;
    public static final int PA_EDIT_FRAGMENT_ON_CLOUD_INFO_CLICK_POSITION = PA_HMI_HEADER_ID_START + 1011;
    public static final int PA_BROADCAST_SHOW_WELCOME_POPUP_TUTORIAL_NOT_COMPLETED
            = PA_HMI_HEADER_ID_START + 1012;
    public static final int PA_HARDKEY_MEMORYSEAT_CHANGE_POPUP_ONRECIEVE_ERROR = PA_HMI_HEADER_ID_START + 1013;
    public static final int PA_CUSTM_LARG_WEL_PRESENTER_SET_PROFILE_REORDER_STATUS = PA_HMI_HEADER_ID_START + 1014;
    public static final int PA_CUSTOM_LARG_WEL_FRAGMNT_ON_ATTACH_INVALID_CONTEXT = PA_HMI_HEADER_ID_START + 1015;
    public static final int PA_CUSTOM_LARG_WEL_FRAGMNTWELPOPUP_TIME_STOP_HANDLER_NULL
            = PA_HMI_HEADER_ID_START + 1016;
    public static final int PA_CUSTOM_LARG_WEL_FRAGMNT_DISMISS_WEL_BACK_HANDLER_NULL
            = PA_HMI_HEADER_ID_START + 1017;
    public static final int PA_CUSTOM_WELCOME_DISMISS_INVALID = PA_HMI_HEADER_ID_START + 1018;
    public static final int PA_CUSTOM_LARG_WEL_FRAG_SET_ACTV_ACC_CUSTOM = PA_HMI_HEADER_ID_START + 1019;
    public static final int PA_DIALOG_MODEL_NOTIFY_PROPERTY_CHNG_FULL_SCREEN_STATUS
            = PA_HMI_HEADER_ID_START + 1020;
    public static final int PA_DIALOG_MODEL_NOTIFY_PROPERTY_CHNG_NOT_FULL_SCREEN = PA_HMI_HEADER_ID_START + 1021;
    public static final int PA_DIALOG_MODEL_NOTIFY_PROPERTY_CHNG_UNKNOWN_PROPERTY_CHNG
            = PA_HMI_HEADER_ID_START + 1022;
    public static final int PA_CHANGE_WELCOME_POPUP_PRESENTER_SET_POPUP_SIZE_STATUS_FAILED
            = PA_HMI_HEADER_ID_START + 1023;
    public static final int PA_CHNG_AVATAR_VIEWPAGER_ADAPTER_GET_ITEM_POS_INVALID = PA_HMI_HEADER_ID_START + 1024;
    public static final int PA_CHNG_AVATAR_VIEWPAGER_ADAPTER_ADD_FRAGMNT_FAILED = PA_HMI_HEADER_ID_START + 1025;
    public static final int PA_PREFERENCES_FRAGMENT_ON_CREATE_VIEW_NULL = PA_HMI_HEADER_ID_START + 1026;
    public static final int PA_PREFERENCES_FRAGMNT_DISPLAY_CANCEL_SCREEN_TRANSCATN_NULL
            = PA_HMI_HEADER_ID_START + 1027;
    public static final int PA_PREFERENCES_FRAGMNT_LOAD_COMPONENTS_LOAD_SCREEN_VIEW_NULL
            = PA_HMI_HEADER_ID_START + 1028;
    public static final int PA_PREFERENCES_FRAGMNT_ONCLICK_UNKNOWN_VIEW = PA_HMI_HEADER_ID_START + 1029;
    public static final int PA_PREFERENCES_FRAGMNT_ONCLICK_NULL = PA_HMI_HEADER_ID_START + 1030;
    public static final int PA_PREFERENCES_FRAGMNT_PROFILE_CREATION_SUCCESS_UNKNOWN_PARENT
            = PA_HMI_HEADER_ID_START + 1031;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SHOW_POPUP_STATUS = PA_HMI_HEADER_ID_START + 1032;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SHOW_POPUP_DEFAULT_PROFILE = PA_HMI_HEADER_ID_START + 1033;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SHOW_POPUP_CUSTOM_PROFILE = PA_HMI_HEADER_ID_START + 1034;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SHOW_POPUP_RECEIPTNUMBER = PA_HMI_HEADER_ID_START + 1035;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SHOW_POPUP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 1036;
    public static final int PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS_UPDATED
            = PA_HMI_HEADER_ID_START + 1037;
    public static final int PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS_INVALID
            = PA_HMI_HEADER_ID_START + 1038;
    public static final int PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DISPLAY_STATUS_DEFAULT_ACCOUNT
            = PA_HMI_HEADER_ID_START + 1039;
    public static final int PA_POPUP_TUTORIAL_ONSTART_ON_RECEIVE_INTENT_NULL = PA_HMI_HEADER_ID_START + 1040;
    public static final int PA_POPUP_TUTORIAL_ONSTART_ON_RECEIVE_INVALID = PA_HMI_HEADER_ID_START + 1041;
    public static final int PA_POPUP_TUTORIAL_ONSTART_ON_RECEIVE_CUSTOMIZE_BTN_CLICKED
            = PA_HMI_HEADER_ID_START + 1042;
    public static final int PA_POPUP_TUTORIAL_ONSTART_INVALID_LENGTH_ACC_NME
            = PA_HMI_HEADER_ID_START + 1043;
    public static final int PA_POPUP_TUTORIAL_ONSTART_INVALID_AVATAR_TYPE
            = PA_HMI_HEADER_ID_START + 1044;
    public static final int PA_POPUP_TUTORIAL_ONSTART_AVATAR_DATA_NULL = PA_HMI_HEADER_ID_START + 1045;
    public static final int PA_POPUP_TUTORIAL_ONSTART_ONACC_LOADED_FINISH_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1046;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SET_DISPLAY_POSITION_NULL_SCREEN_RESOLUTION
            = PA_HMI_HEADER_ID_START + 1047;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SET_DISPLAY_POSITION_OTHER_SCREEN_SIZE
            = PA_HMI_HEADER_ID_START + 1048;
    public static final int PA_POPUP_TUTORIAL_ONSTART_LOAD_ACC_NME_ACC_CUSTOM = PA_HMI_HEADER_ID_START + 1049;
    public static final int PA_POPUP_TUTORIAL_ONSTART_LOAD_ACC_NME_NULL_FOR_POPUPSTART
            = PA_HMI_HEADER_ID_START + 1050;
    public static final int PA_POPUP_TUTORIAL_ONSTART_SET_POPUP_ONSTRT_LAYOUT_POPUP_SIZE
            = PA_HMI_HEADER_ID_START + 1051;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_ACC_ID = PA_HMI_HEADER_ID_START + 1052;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_ACTIVE_AVATAR
            = PA_HMI_HEADER_ID_START + 1053;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_SELECTED_AVATAR_CATEGORY
            = PA_HMI_HEADER_ID_START + 1054;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_GET_ARGUMENTS_NULL
            = PA_HMI_HEADER_ID_START + 1055;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_SELECTED_AVATAR_CATEGORY_NULL
            = PA_HMI_HEADER_ID_START + 1056;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_AVATAR_ID = PA_HMI_HEADER_ID_START + 1057;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_CLICK_INVALID = PA_HMI_HEADER_ID_START + 1058;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_CLICK_CANCEL_AVATAR_BTN_CLICKED
            = PA_HMI_HEADER_ID_START + 1059;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_CLICK_IMAGE_CANCEL_BTN_CLICKED
            = PA_HMI_HEADER_ID_START + 1060;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_CLICK_NULL_AVATAR_DATA = PA_HMI_HEADER_ID_START + 1061;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_CLICK_AVATAR_ID = PA_HMI_HEADER_ID_START + 1310;
    public static final int PA_CHNG_AVATAR_FRAGMENT_UPDTE_SELCTD_AVATAR_ONIMAG_VIEW_DEFAULT_NAME_NULL
            = PA_HMI_HEADER_ID_START + 1062;
    public static final int PA_CHNG_AVATAR_FRAGMENT_UPDTE_SELCTD_AVATAR_ONIMAG_VIEW_TEXT_COLOR
            = PA_HMI_HEADER_ID_START + 1063;
    public static final int PA_CHNG_AVATAR_FRAGMENT_UPDTE_SELCTD_AVATAR_ONIMAG_VIEW_TEXT_BGCOLOR
            = PA_HMI_HEADER_ID_START + 1064;
    public static final int PA_CHANGE_AVATAR_FRAGMNT_ONATTACH_INVALID_INSTANCE = PA_HMI_HEADER_ID_START + 1065;
    public static final int PA_CHANGE_AVATAR_FRAGMNT_ONROOT_VIEW_UPDATE_NULL = PA_HMI_HEADER_ID_START + 1066;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_AVATARDATA_NULL
            = PA_HMI_HEADER_ID_START + 1067;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_SETUP_BTN_CLICKED_VIEW_NULL = PA_HMI_HEADER_ID_START + 1068;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_OPEN_CANCEL_CONFIRM_CNCL_TRANSCTN_NULL =
            PA_HMI_HEADER_ID_START + 1069;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_BANKSCROLLER_ITEM_CLICK = PA_HMI_HEADER_ID_START + 1070;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_UPDATE_ALL_AVATAR_CATGRY_VIEW_LISTED =
            PA_HMI_HEADER_ID_START + 1071;
    public static final int PA_CHANGE_AVATAR_FRAGMNT_UPDATE_ALL_AVATAR_VIEW_SAME_RESOURCE_COLOR
            = PA_HMI_HEADER_ID_START + 1072;
    public static final int PA_CHANGE_AVATAR_FRAGMENT_UPDATE_AVATAR_VIEW_SAME_RESOURCE_COLOR
            = PA_HMI_HEADER_ID_START + 1073;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_PIN_NUMBER = PA_HMI_HEADER_ID_START + 1074;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_INVALID_PIN_COUNT =
            PA_HMI_HEADER_ID_START + 1075;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_STATUS_NOT_DEACTIVATED
            = PA_HMI_HEADER_ID_START + 1076;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_STATUS_DEACTIVATED
            = PA_HMI_HEADER_ID_START + 1077;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_STATUS = PA_HMI_HEADER_ID_START + 1078;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_DEACTIVATE_PIN = PA_HMI_HEADER_ID_START + 1079;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_ACTIVATE_PIN_NMBR = PA_HMI_HEADER_ID_START + 1080;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_ACTIVATE_PIN_NOT_ENABLED
            = PA_HMI_HEADER_ID_START + 1081;
    public static final int PA_VALET_KEYPAD_FRAGMNT_VALIDATE_ACTIVATE_PIN_ERROR = PA_HMI_HEADER_ID_START + 1082;
    public static final int PA_VALET_KEYPAD_FRAGMNT_DISABLE_KEYPAD_INVALID = PA_HMI_HEADER_ID_START + 1083;
    public static final int PA_VALET_KEYPAD_FRAGMNT_ONCLICK_VALETMODE_PINNMBR = PA_HMI_HEADER_ID_START + 1084;
    public static final int PA_VALET_KEYPAD_FRAGMNT_ONCLICK = PA_HMI_HEADER_ID_START + 1085;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ONVIEW_CREATED_ARGUMENTS_NULL
            = PA_HMI_HEADER_ID_START + 1086;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ONCLICK_INVALID = PA_HMI_HEADER_ID_START + 1087;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ONCLICK_VIEW_NULL = PA_HMI_HEADER_ID_START + 1088;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ONATTACH_CONTEXT_ISNOT_INSTANCE
            = PA_HMI_HEADER_ID_START + 1089;
    public static final int PA_CHANGE_POPUP_FRAGMENT_ONROOT_VIEW_UPDATE = PA_HMI_HEADER_ID_START + 1090;
    public static final int PA_POPUP_PRESENTER_GET_POPUP_DISPLY_STATUS = PA_HMI_HEADER_ID_START + 1091;
    public static final int PA_POPUP_PRESENTER_DISMISS_WITH_TYPE_STATUS = PA_HMI_HEADER_ID_START + 1092;
    public static final int PA_CHANGE_AVATAR_PRESENTER_GET_AVATAR_BY_CATEGORY_VIEW_NULL
            = PA_HMI_HEADER_ID_START + 1093;
    public static final int PA_CHANGE_AVATAR_PRESENTER_GET_AVATAR_BY_CATEGORY_UPDATE_CALLED
            = PA_HMI_HEADER_ID_START + 1094;
    public static final int PA_CHANGE_AVATAR_PRESENTER_GET_AVAILABLE_AVATAR_DATA
            = PA_HMI_HEADER_ID_START + 1095;
    public static final int PA_CHANGE_AVATAR_PRESENTER_GET_AVAILABLE_AVATAR_CATEGORY
            = PA_HMI_HEADER_ID_START + 1096;
    public static final int PA_CHANGE_AVATAR_PRESENTER_SET_ACCOUNT_AVATAR_FAILED
            = PA_HMI_HEADER_ID_START + 1097;
    public static final int PA_CHANGE_AVATAR_PRESENTER_GET_AVAILABLE_AVATAR = PA_HMI_HEADER_ID_START + 1098;
    public static final int PA_POPUP_ONSTART_SHOW_POPUP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 1099;
    public static final int PA_POPUP_ONSTART_SHOW_POPUP_RECIEPTNUMBER = PA_HMI_HEADER_ID_START + 1100;
    public static final int PA_POPUP_ONSTART_SHOW_POPUP_CUSTOM_PROFILE = PA_HMI_HEADER_ID_START + 1101;
    public static final int PA_POPUP_ONSTART_SHOW_POPUP_DEFAULT_PROFILE = PA_HMI_HEADER_ID_START + 1102;
    public static final int PA_POPUP_ONSTART_LOAD_ACC_NAME_NULL = PA_HMI_HEADER_ID_START + 1103;
    public static final int PA_POPUP_ONSTART_LOAD_ACC_NAME_CUSTOM_ACC = PA_HMI_HEADER_ID_START + 1104;
    public static final int PA_POPUP_ONSTART_SET_POPUP_START_LAYOUT_LARGE_CUSTOM = PA_HMI_HEADER_ID_START + 1105;
    public static final int PA_POPUP_ONSTART_SET_POPUP_START_LAYOUT_LARGE_DEFAULT = PA_HMI_HEADER_ID_START + 1106;
    public static final int PA_POPUP_ONSTART_SET_POPUP_START_LAYOUT = PA_HMI_HEADER_ID_START + 1107;
    public static final int PA_POPUP_ONSTART_SET_DISPLAY_POSITION_OTHER_SCREENS = PA_HMI_HEADER_ID_START + 1108;
    public static final int PA_POPUP_ONSTART_SET_DISPLAY_POSITION_SCREEN_RESOLUTION_NULL
            = PA_HMI_HEADER_ID_START + 1109;
    public static final int PA_START_POPUP_LISTENER_ON_STATE_CHANGED_REMIND_ME_LATER
            = PA_HMI_HEADER_ID_START + 1110;
    public static final int PA_START_POPUP_LISTENER_ON_STATE_CHANGED_DEFAULT_ACCOUNT
            = PA_HMI_HEADER_ID_START + 1111;
    public static final int PA_START_POPUP_LOAD_AVATAR_ICON_NULL_AVATAR_DATA
            = PA_HMI_HEADER_ID_START + 1112;
    public static final int PA_START_POPUP_LOAD_AVATAR_ICON_INVALID_AVATAR_TYPE
            = PA_HMI_HEADER_ID_START + 1113;
    public static final int PA_START_POPUP_LOAD_AVATAR_ICON_INVALID_LENGTH_ACC_NME

            = PA_HMI_HEADER_ID_START + 1114;
    public static final int PA_START_POPUP_LOAD_AVATAR_ICON = PA_HMI_HEADER_ID_START + 1115;
    public static final int PA_START_POPUP_ON_ACCOUNT_LOADED_FINISH_ILLEGALARGUMENTEXCEPTION
            = PA_HMI_HEADER_ID_START + 1116;
    public static final int PA_START_POPUP_ONRECIEVE_INVALID = PA_HMI_HEADER_ID_START + 1117;
    public static final int PA_START_POPUP_ONRECIEVE_NULL_INTENT_ACTION
            = PA_HMI_HEADER_ID_START + 1118;
    public static final int PA_EDIT_PRESENTER_INITIATED_MEMORY_RECALL_UI_CHANGE
            = PA_HMI_HEADER_ID_START + 1119;
    public static final int PA_VALET_MODE_ENTRY_POPUP_ILLEGALARGUMENT_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1120;
    public static final int PA_VALET_MODE_ENTRY_POPUP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 1121;
    public static final int PA_VALET_MODE_ENTRY_POPUP_DISPLAY_STATUS = PA_HMI_HEADER_ID_START + 1122;
    public static final int PA_VALET_MODE_ENTRY_POPUP_RECEIVER_ALREADY_UNREGISTERED
            = PA_HMI_HEADER_ID_START + 1123;
    public static final int PA_DELETE_PRESENTER_DELETE_ACCOUNT_FAILED = PA_HMI_HEADER_ID_START + 1124;
    public static final int PA_DELETE_PRESENTER_DELETE_ACCOUNT_PROFILE_SWITCHING_FAILED
            = PA_HMI_HEADER_ID_START + 1125;
    public static final int PA_WELCOME_POPUP_CANCEL_ONSTATE_CHANGED_POPUP_NOT_DISPOSED
            = PA_HMI_HEADER_ID_START + 1126;
    public static final int PA_WELCOME_POPUP_CANCEL_ON_RECEIVE_INVALID_INTENT
            = PA_HMI_HEADER_ID_START + 1127;
    public static final int PA_WELCOME_POPUP_CANCEL_ON_RECEIVE_NULL_INSTANCE
            = PA_HMI_HEADER_ID_START + 1128;
    public static final int PA_SERVICE_INTERFACE_MANAGER_PLAY_KEY_PRESS_TONE_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1129;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_VEHICLE_MODEL_NULL_INSTANCE
            = PA_HMI_HEADER_ID_START + 1130;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_VEHICLE_MODEL_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1131;
    public static final int PA_WELCOME_POPUP_CANCEL_SET_DISPLAY_POS_SCREEN_RESOLUTION_NULL
            = PA_HMI_HEADER_ID_START + 1132;
    public static final int PA_WELCOME_POPUP_CANCEL_SET_DISPLY_POS_SCREEN_SIZE
            = PA_HMI_HEADER_ID_START + 1133;
    public static final int PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_APPLICABLE_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1134;
    public static final int PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED_ADD_NAME_HASFOCUS
            = PA_HMI_HEADER_ID_START + 1135;
    public static final int PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED_NULL_CONTEXT
            = PA_HMI_HEADER_ID_START + 1136;
    public static final int PA_ADD_NAME_FRAGMENT_ON_VIEW_CREATED_NULL_SAVED_INSTANCE
            = PA_HMI_HEADER_ID_START + 1137;
    public static final int PA_ADD_NAME_FRAGMENT_ON_SEND_DATA_ADDNAME_TEXT_DATA
            = PA_HMI_HEADER_ID_START + 1138;
    public static final int PA_ADD_NAME_FRAGMENT_ON_SEND_DATA_ADDNAME_TEXT_DATA_EMPTY
            = PA_HMI_HEADER_ID_START + 1139;
    public static final int PA_ADD_NAME_FRAGMENT_ONCLICK_NULL = PA_HMI_HEADER_ID_START + 1141;
    public static final int PA_ADD_NAME_FRAGMENT_OPEN_CANCEL_SCREEN_TRANSACTN_NULL
            = PA_HMI_HEADER_ID_START + 1142;
    public static final int PA_ADD_NAME_FRAGMENT_ONBACK_ADDNAME_ONBACK
            = PA_HMI_HEADER_ID_START + 1143;
    public static final int PA_ADD_NAME_FRAGMENT_SHOW_CHOOSE_AVATAR_VIEW_NULL
            = PA_HMI_HEADER_ID_START + 1144;
    public static final int PA_UTILITIES_GET_STRING_RESOURCE_NO_SUCH_FIELD_ERROR
            = PA_HMI_HEADER_ID_START + 1145;
    public static final int PA_UTILITIES_GET_DRAWABLE_RESOURCE_NAME = PA_HMI_HEADER_ID_START + 1146;
    public static final int PA_UTILITIES_FLAG_CHNGD_AFTR_6_SEC = PA_HMI_HEADER_ID_START + 1147;
    public static final int PA_UTILITIES_GET_FLOAT_FORM_ID_NULL_CONTEXT = PA_HMI_HEADER_ID_START + 1148;
    public static final int PA_UTILITIES_GET_COLOR_BASE_BITMAP_AVATAR_BG = PA_HMI_HEADER_ID_START + 1149;
    public static final int PA_UTILITIES_GET_COLOR_BASE_BITMAP_AVATAR_BG_NULL
            = PA_HMI_HEADER_ID_START + 1150;
    public static final int PA_UTILITIES_GET_DISMISS_ALL_DIALOG_WITHOUT_AFFECT_DISTRACTION
            = PA_HMI_HEADER_ID_START + 1151;
    public static final int PA_UTILITIES_GET_DISMISS_ALL_DIALOG_EMPTY_FRGMNT_LIST
            = PA_HMI_HEADER_ID_START + 1152;
    public static final int PA_UTILITIES_GET_DISMISS_ALL_DIALOG_NULL_FRAGMNT_MANAGR
            = PA_HMI_HEADER_ID_START + 1153;
    public static final int PA_UTILITIES_SND_BROADCAST_MSG_NULL_ALL_TAB_HNDLR
            = PA_HMI_HEADER_ID_START + 1154;
    public static final int PA_UTILITIES_SET_ADDNME_KEYBOARD_SHOWNG_ADDNME
            = PA_HMI_HEADER_ID_START + 1155;
    public static final int PA_DIALOG_FRAGMENT_ON_VIEW_CREATED_NOT_IN_FULL_SCREEN
            = PA_HMI_HEADER_ID_START + 1156;
    public static final int PA_DIALOG_FRAGMENT_ON_START_PA_NULL_PRESENTER
            = PA_HMI_HEADER_ID_START + 1157;
    public static final int PA_DIALOG_FRAGMENT_ON_START_NOT_IN_FULLSCREEN
            = PA_HMI_HEADER_ID_START + 1158;
    public static final int PA_DIALOG_FRAGMENT_DISMISS_LISTNER_NULL
            = PA_HMI_HEADER_ID_START + 1159;
    public static final int PA_DIALOG_FRAGMENT_DISMISS_DIALOG_NULL
            = PA_HMI_HEADER_ID_START + 1160;
    public static final int PA_DIALOG_FRAGMENT_DISMISS_PRESENTER_NULL
            = PA_HMI_HEADER_ID_START + 1161;
    public static final int PA_DIALOG_FRAGMENT_ENABLE_DD_MODE_CLEAR_DIALOGS
            = PA_HMI_HEADER_ID_START + 1162;
    public static final int PA_DIALOG_FRAGMENT_ENABLE_DD_MODE_DIALOG_WITHOUT_AFFECT_DISTRACTION
            = PA_HMI_HEADER_ID_START + 1163;
    public static final int PA_DIALOG_FRAGMENT_ENABLE_DD_MODE_FRAGMNT_MNGR_NULL
            = PA_HMI_HEADER_ID_START + 1164;
    public static final int PA_DIALOG_FRAGMENT_CLEAR_DIALOGS_ACC_FRGMNT_MNGR_NULL
            = PA_HMI_HEADER_ID_START + 1165;
    public static final int PA_DIALOG_FRAGMENT_CLEAR_DIALOGS_TRANSACTN_NULL
            = PA_HMI_HEADER_ID_START + 1166;
    public static final int PA_DIALOG_FRAGMENT_CLEAR_DIALOGS_ACC_DIALOG_PRESENTER_NULL
            = PA_HMI_HEADER_ID_START + 1167;
    public static final int PA_DIALOG_FRAGMENT_UPDATE_SCREENS_GET_PARENT_FRAGMENT_NULL
            = PA_HMI_HEADER_ID_START + 1168;
    public static final int PA_DIALOG_FRAGMENT_DIALOG_WINDOW_DECORATION_VIEW_NULL
            = PA_HMI_HEADER_ID_START + 1169;
    public static final int PA_DIALOG_FRAGMENT_CLEAR_POPUP_DISMISS_LISTNER_NULL
            = PA_HMI_HEADER_ID_START + 1170;
    public static final int PA_DIALOG_FRAGMENT_CLEAR_POPUP_ACC_DIALOG_FRGMNT_NULL
            = PA_HMI_HEADER_ID_START + 1171;
    public static final int PA_VALET_INCORRECT_PIN_TIMER_POPUP_SHWPOPUP_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1172;
    public static final int PA_AVATAR_CATEGRY_FRAGMNT_ON_VIEW_CREATED_PA_DATA_NULL
            = PA_HMI_HEADER_ID_START + 1173;
    public static final int PA_AVATAR_DATA_FRAGMNT_UPDATE_SELECTD_DATA_ID
            = PA_HMI_HEADER_ID_START + 1174;
    public static final int PA_AVATAR_DATA_FRAGMNT_ON_ONATTACH_INVALID_CONTEXT
            = PA_HMI_HEADER_ID_START + 1175;
    public static final int PA_BASE_FRAGMENT_CUSTOM_LARGE_WELCOME_POPUP_NULL_FRGMNT_MANAGR
            = PA_HMI_HEADER_ID_START + 1176;
    public static final int PA_BASE_FRAGMENT_ON_ACTIVITY_RESULT_INVALID
            = PA_HMI_HEADER_ID_START + 1177;
    public static final int PA_BASE_FRAGMENT_HIDE_KEYBOARD_NULLPOINTER_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1178;
    public static final int PA_BASE_FRAGMENT_HIDE_KEYBOARD_GETACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1179;
    public static final int PA_BASE_FRAGMENT_HIDE_KEYBOARD_GRAGMNT_NOT_ATTACHED_TO_ACTIVITY
            = PA_HMI_HEADER_ID_START + 1180;
    public static final int PA_BASE_FRAGMENT_UPDATE_CONFIG_INVALID_INDEX
            = PA_HMI_HEADER_ID_START + 1181;
    public static final int PA_BASE_FRAGMENT_ONCLEAR_PA_FRGMNT_MNGR_NULL
            = PA_HMI_HEADER_ID_START + 1182;
    public static final int PA_BASE_FRAGMENT_ONFINISH_PHMI_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1183;
    public static final int PA_BASE_FRAGMENT_ONCANCEL_PROFILE_CREATN_RUNTIME_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1184;
    public static final int PA_BASE_FRAGMENT_ENABLE_RESTICTION_MODE_INVALID
            = PA_HMI_HEADER_ID_START + 1185;
    public static final int PA_BASE_FRAGMENT_SHOW_LOADING_POPUP_NULL = PA_HMI_HEADER_ID_START + 1186;
    public static final int PA_BASE_FRAGMENT_SWITCH_VIEW_FRAGMENT_NULL
            = PA_HMI_HEADER_ID_START + 1187;
    public static final int PA_BASE_FRAGMENT_ON_VALETMODE_ENTRY_POPUP_SHOW
            = PA_HMI_HEADER_ID_START + 1188;
    public static final int PA_BASE_FRAGMENT_ON_CPA_EVENT = PA_HMI_HEADER_ID_START + 1189;
    public static final int PA_BASE_FRAGMENT_ON_POPUP_DISMISSED_DATA_VALUE_ZERO
            = PA_HMI_HEADER_ID_START + 1190;
    public static final int PA_BASE_FRAGMENT_ON_POPUP_DISMISSED_VALET_MODE_ACTIVE
            = PA_HMI_HEADER_ID_START + 1191;
    public static final int PA_BASE_FRAGMENT_ON_ATTACH_CONTEXT_IS_NOT_AN_INSTANCE_PA_BASED
            = PA_HMI_HEADER_ID_START + 1192;
    public static final int PA_BASE_FRAGMENT_SHOW_VALET_MODE_DEACTIVATE_ENTRY_POPUP_DISPLAY_STATUS
            = PA_HMI_HEADER_ID_START + 1193;
    public static final int PA_BASE_FRAGMENT_SHOW_DD_POPUP = PA_HMI_HEADER_ID_START + 1194;
    public static final int PA_BASE_FRAGMENT_CHECK_VALET_MODE_ACTIVE
            = PA_HMI_HEADER_ID_START + 1195;
    public static final int PA_BASE_FRAGMENT_CHECK_VALET_MODE_FRAGMENT_NULL
            = PA_HMI_HEADER_ID_START + 1196;
    public static final int PA_BASE_FRAGMENT_LOAD_VALETMODE_DEACTIVTION_SHOW
            = PA_HMI_HEADER_ID_START + 1197;
    public static final int PA_BASE_FRGMNT_LOAD_VALETMOD_DEACTVTE_FRGMNT_PAVALET_KEYPADFRGMNT_INSTNC_AVBLE
            = PA_HMI_HEADER_ID_START + 1198;
    public static final int PA_BASE_FRMNT_LOAD_VALETMODE_DEACTIVTE_FRGMNT_TRNSCTN_NULL
            = PA_HMI_HEADER_ID_START + 1199;
    public static final int PA_CHANGE_MEM_SEAT_FRGMNT_ON_VIEW_CREATED_GET_ARGUMNTS_NULL
            = PA_HMI_HEADER_ID_START + 1200;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_INSIDE_ONCLICK_OF_MEMORYSEAT
            = PA_HMI_HEADER_ID_START + 1201;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_INVALID = PA_HMI_HEADER_ID_START + 1202;
    public static final int PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_VIEW_NULL = PA_HMI_HEADER_ID_START + 1203;
    public static final int PA_CHNG_MEM_SEAT_FRGMNT_ONATTACH_CNTXT_IS_NOT_AN_INSTNC_OF_PATHEME
            = PA_HMI_HEADER_ID_START + 1204;
    public static final int PA_CHNG_MEM_SEAT_FRGMNT_ONROOT_VIEW_UPDATE_NULL_POINTR_EXCPTN
            = PA_HMI_HEADER_ID_START + 1205;
    public static final int PA_CLOUD_INFO_DIALOG_FRGMNT_ONATTACH_CONTEXT_IS_NOT_AN_INSTANCE_OF_PATHEME
            = PA_HMI_HEADER_ID_START + 1206;
    public static final int PA_CLOUD_INFO_DIALOG_FRGMNT_INVALID = PA_HMI_HEADER_ID_START + 1207;
    public static final int PA_CLOUD_INFO_DIALOG_FRGMNT_VIEWID = PA_HMI_HEADER_ID_START + 1208;
    public static final int PA_CLOUD_INFO_DIALOG_FRGMNT_ONROOT_UPDATE_NULL_ADAPTER
            = PA_HMI_HEADER_ID_START + 1209;
    public static final int PA_CLOUD_INFO_DIALOG_FRGMNT_SPACES_ITEM_DECORATION_POSITION
            = PA_HMI_HEADER_ID_START + 1210;
    public static final int PA_DELETE_POPUP_ONRECIEVE_INTENT_ACTION_NULL
            = PA_HMI_HEADER_ID_START + 1211;
    public static final int PA_DELETE_POPUP_ONRECIEVE_DEFAULT = PA_HMI_HEADER_ID_START + 1212;
    public static final int PA_DELETE_POPUP_ONRECIEVE_PROFILE_SWITCHING_FAILED
            = PA_HMI_HEADER_ID_START + 1213;
    public static final int PA_DELETE_POPUP_ONRECIEVE_ACTION_DELETE_POPUP_YES
            = PA_HMI_HEADER_ID_START + 1214;
    public static final int PA_DELETE_POPUP_ONRECIEVE_ACTION_POPUP_CLOSE
            = PA_HMI_HEADER_ID_START + 1215;
    public static final int PA_DELETE_POPUP_UNREGISTER_RECEIVER_ILLEGAL_ARGUMENT_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1216;
    public static final int PA_DELETE_POPUP_ON_DELETE_SUCCESS_ERROR
            = PA_HMI_HEADER_ID_START + 1217;
    public static final int PA_DELETE_POPUP_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1218;
    public static final int PA_DELETE_POPUP_SHOW_POPUP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 1219;
    public static final int PA_DD_POPUP_STATE_CHANGED_DISPLAY_STATUS = PA_HMI_HEADER_ID_START + 1220;
    public static final int PA_DD_POPUP_STATE_CHANGED_EXINFO = PA_HMI_HEADER_ID_START + 1221;
    public static final int PA_DD_POPUP_STATE_CHANGED_RECEIPT_NUMBER = PA_HMI_HEADER_ID_START + 1222;
    public static final int PA_DD_POPUP_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1223;
    public static final int PA_DD_POPUP_SHOW_POPUP_ACTIVITY_IS_NULL = PA_HMI_HEADER_ID_START + 1224;
    public static final int PA_DD_POPUP_SHOW_POPUP_TEXT_IS_EMPTY = PA_HMI_HEADER_ID_START + 1225;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_CREATE_VIEW_SCREEN_RESOLUTION_NULL
            = PA_HMI_HEADER_ID_START + 1226;
    public static final int PA_INFO_DIALOG_FRAGMNT_ONCLICK_INVALID = PA_HMI_HEADER_ID_START + 1227;
    public static final int PA_INFO_DIALOG_FRAGMNT_ONATTACH_INFO_FRAGMNT_ENTRY
            = PA_HMI_HEADER_ID_START + 1228;
    public static final int PA_INFO_DIA_FRGMT_ONATTACH_CNTXT_IS_NOT_AN_INSTNC_OF_PATHEME
            = PA_HMI_HEADER_ID_START + 1229;
    public static final int PA_INFO_DIA_FRGMT_ONROOT_VIEW_UPDT_PA_INFO_ADPTR_NULL
            = PA_HMI_HEADER_ID_START + 1230;
    public static final int PA_INFO_DIA_FRGMT_NOTFY_PROPRTY_CHNG_PROPTY_TYPE_INVALID
            = PA_HMI_HEADER_ID_START + 1231;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_RESUME_REMOTE_EXCEPTION = PA_HMI_HEADER_ID_START + 1232;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_RESUME_SERVICE_MANAGER_NULL
            = PA_HMI_HEADER_ID_START + 1233;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_RESUME_VEHICLE_MODEL = PA_HMI_HEADER_ID_START + 1234;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_RESUME_SCREEN_RESOLUTION
            = PA_HMI_HEADER_ID_START + 1235;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_REMOTE_EXCEPTION = PA_HMI_HEADER_ID_START + 1236;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_PROFILE_SERVICE_MNGR_NULL
            = PA_HMI_HEADER_ID_START + 1237;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_VEHICLE_MODEL = PA_HMI_HEADER_ID_START + 1238;
    public static final int PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_SCREEN_RESOLUTN = PA_HMI_HEADER_ID_START + 1239;
    public static final int PA_VALET_MODE_ACTIVATED_POPUP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 1240;
    public static final int PA_VALET_MODE_ACTIVATED_POPUP_SCREEN_RESOLUTION_NULL
            = PA_HMI_HEADER_ID_START + 1241;
    public static final int PA_VALET_MODE_ACTIVATED_POPUP_ONRECEIVE_NOT_CLICKED_CLOSE_BTN
            = PA_HMI_HEADER_ID_START + 1242;
    public static final int PA_VALET_MODE_ACTIVATED_POPUP_ONSTATE_CHNGD_POPUP_NOT_DISPOSED
            = PA_HMI_HEADER_ID_START + 1243;
    public static final int PA_VALET_MODE_ACTIVTD_POPUP_UNREGISTRD_RCEVR_ILLEGAL_ARGU_EXCPTN
            = PA_HMI_HEADER_ID_START + 1244;
    public static final int PA_MEMORYSEAT_NOT_RECALL_POPUP_INVALID_DISPLY_STATUS
            = PA_HMI_HEADER_ID_START + 1245;
    public static final int PA_MEMORYSEAT_NOT_RECALL_POPUP_CLOSED = PA_HMI_HEADER_ID_START + 1246;
    public static final int PA_MEMORYSEAT_NOT_RECALL_POPUP_SCREEN_RESOLUTION_NULL
            = PA_HMI_HEADER_ID_START + 1247;
    public static final int PA_MEMSEAT_NOT_RECALL_POPUP_LOAD_AVATAR_ICON_ACC_NME_INVALID
            = PA_HMI_HEADER_ID_START + 1248;
    public static final int PA_MEMORYSEAT_NOT_RECALL_POPUP_LOAD_AVATAR_ICON_AVATAR_TYPE_INVALID
            = PA_HMI_HEADER_ID_START + 1249;
    public static final int PA_MEMORYSEAT_NOT_RECALL_POPUP_LOAD_AVATAR_ICON_AVATAR_DATA_NULL
            = PA_HMI_HEADER_ID_START + 1250;
    public static final int PA_MEMORYSEAT_NOT_RECALL_SHOW_POPUP_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1251;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_DEFAULT_NAME_NOT_SET
            = PA_HMI_HEADER_ID_START + 1252;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_ACC_NAME_NULL
            = PA_HMI_HEADER_ID_START + 1253;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_TURNED_OFF
            = PA_HMI_HEADER_ID_START + 1254;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1255;
    public static final int PA_WELCOME_POPUP_SHOW_POPUP_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1256;
    public static final int PA_WELCOME_POPUP_SET_DISPLAY_POS_SCREEN_RESOLUTN_NULL
            = PA_HMI_HEADER_ID_START + 1257;
    public static final int PA_WELCOME_POPUP_LOAD_AVATAR_ICON_INVALID_TYPE
            = PA_HMI_HEADER_ID_START + 1258;
    public static final int PA_WELCOME_POPUP_LOAD_AVATAR_ICON_NULL_DATA
            = PA_HMI_HEADER_ID_START + 1259;
    public static final int PA_VALET_MODE_PIN_CNDITN_POPUP_ONRECEIVE_INVALID_INTENT
            = PA_HMI_HEADER_ID_START + 1260;
    public static final int PA_VALET_INCORRECT_PIN_TIMER_POPUP_ONRECEIVE_INVALID_INTENT
            = PA_HMI_HEADER_ID_START + 1261;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_SHOW_POPUP_TEXT
            = PA_HMI_HEADER_ID_START + 1262;
    public static final int PA_LOADING_POPUP_SHOW_POPUP_WELCME_POPUP_TURNED_OFF
            = PA_HMI_HEADER_ID_START + 1263;
    public static final int PA_LOADING_POPUP_SET_DISMISS_LISTNER_ADDED = PA_HMI_HEADER_ID_START + 1264;
    public static final int PA_LOAD_AVATAR_ICON_INVALID_LENGTH_ACC_NME = PA_HMI_HEADER_ID_START + 1265;
    public static final int PA_LOAD_AVATAR_ICON_INVALID_ACC_TYPE = PA_HMI_HEADER_ID_START + 1266;
    public static final int PA_LOAD_AVATAR_ICON_NULL_AVATAR_DATA = PA_HMI_HEADER_ID_START + 1267;
    public static final int PA_LOADING_POPUP_GET_ACC_NME_NOT_A_DEFAULT_PROFILE
            = PA_HMI_HEADER_ID_START + 1268;
    public static final int PA_LOADING_POPUP_SET_DISPLAY_POS_NULL_SCREEN_RESOLUTION
            = PA_HMI_HEADER_ID_START + 1269;
    public static final int PA_VALET_DEACTV_ENTRY_POPUP_INVALID_SCREEN_SIZE
            = PA_HMI_HEADER_ID_START + 1270;
    public static final int PA_VALET_DEACTV_ENTRY_POPUP_NULL_SCREEN_RESOLUTION
            = PA_HMI_HEADER_ID_START + 1271;
    public static final int PA_VALET_INCRCT_PINTIMR_STATE_CHNGD_POPUP_NOT_DISPOSED
            = PA_HMI_HEADER_ID_START + 1272;
    public static final int PA_VALET_MODE_PIN_CNDITN_SHOW_POPUP_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1273;
    public static final int PA_VALET_MODE_NOT_ACTVTD_ON_RECEIVE_NOT_CLICKED_CLOSE_BTN
            = PA_HMI_HEADER_ID_START + 1274;
    public static final int PA_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1275;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1276;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1277;
    public static final int PA_SERVICE_INTERFACE_MANAGER_PA_DATA_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1278;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_AVAILABLE_AVATAR_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1279;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_AVATAR_BYCATEGORY_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1280;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_AVAILABLE_AVATAR_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1281;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_ACC_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1282;
    public static final int PA_SERVICE_INTERFACE_MANAGER_ADD_ACC_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1283;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_ACTIVE_ACC_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1284;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_ACTIVE_ACC_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1285;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_NME_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1286;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_NME_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1287;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_POPUO_SIZE_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1288;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_POPUO_SIZE_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1289;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_MEMORY_SEAT_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1290;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_MEMORY_SEAT_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1291;
    public static final int PA_SERVICE_INTERFACE_MANAGER_CHNG_ACTV_MEMORY_SEAT_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1292;
    public static final int PA_SERVICE_INTERFACE_MANAGER_CHNG_ACTC_MEMORY_SEAT_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1293;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_HARDKEY_MEMORY_SEAT_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1294;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_HARDKEY_MEMORY_SEAT_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1295;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_AVATAR_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1296;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_ACC_AVATAR_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1297;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_PROFILE_RECODER_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1298;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SET_PROFILE_RECODER_NULL_OBJECT
            = PA_HMI_HEADER_ID_START + 1299;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_DELETION_FAILED
            = PA_HMI_HEADER_ID_START + 1300;
    public static final int PA_SERVICE_INTERFACE_MANAGER_SWITCH_TO_LAST_ACTIVE_ACC_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1301;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_DD_JUDGMENT_STATE_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 1302;
    public static final int PA_SERVICE_INTERFACE_MANAGER_GET_DD_JUDGMENT_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1303;
    public static final int PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_INSTANCE_NULL
            = PA_HMI_HEADER_ID_START + 1304;
    public static final int PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_REMOTE_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1305;
    public static final int PA_SERVICE_INTERFACE_MANAGER_PLAY_KEY_PRESS_TONE_NULL_INSTANCE
            = PA_HMI_HEADER_ID_START + 1306;
    public static final int PA_MEMORYSEAT_NOT_RECALL_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION
            = PA_HMI_HEADER_ID_START + 1307;

    public static final int PA_HARDKEY_MEM_CHNG_POPUP_ONACC_LOADED_FINISH_ILLEGAL_ARGU_EXCEPTN
            = PA_HMI_HEADER_ID_START + 1500;
    public static final int PA_WEL_LIST_ADAPTER_ACC_NAME_NULL = PA_HMI_HEADER_ID_START + 1501;
    public static final int PA_CHANGE_POPUP_FRAGMENT_SAVE_BTN_CLICK_ACC_ID
            = PA_HMI_HEADER_ID_START + 1502;
    public static final int PA_CHANGE_POPUP_FRAGMENT_SAVE_BTN_CLICK_PROFILE_MEMORY_SEAT
            = PA_HMI_HEADER_ID_START + 1503;
    public static final int PA_WELCOME_POPUP_CANCEL_ON_RECEIVE_ACTION
            = PA_HMI_HEADER_ID_START + 1504;
    public static final int PA_BASE_FRAGMENT_SWITCH_TAB_LAST_ACTV_SCREEN
            = PA_HMI_HEADER_ID_START + 1505;
    public static final int PA_BASE_FRAGMENT_LOAD_VALETMODE_DEACTIVATE_FRAGMNT_ENTRY
            = PA_HMI_HEADER_ID_START + 1506;
    public static final int PA_DELETE_POPUP_SHOW_POPUP_RECEIPTNMBR
            = PA_HMI_HEADER_ID_START + 1507;
    public static final int PA_DELETE_POPUP_ONSTATE_CHANGED_DISPLAY_STATUS
            = PA_HMI_HEADER_ID_START + 1508;
    public static final int PA_DELETE_POPUP_ONSTATE_CHANGED_EXTINFO
            = PA_HMI_HEADER_ID_START + 1509;
    public static final int PA_DELETE_POPUP_ONSTATE_CHANGED_RECEIPT_NUMBER
            = PA_HMI_HEADER_ID_START + 1510;
    public static final int PA_VALET_MODE_PIN_CNDTN_STATE_CHANGED_POPUP_NOT_DISPOSED
            = PA_HMI_HEADER_ID_START + 1511;
    public static final int PA_VALET_MODE_NOT_ACTVTD_STAT_CHNGD_POPUP_NOT_DISPOSED
            = PA_HMI_HEADER_ID_START + 1512;
    public static final int PA_VALET_DEACTVTD_STATE_CHNGD_POPUP_NOT_DISPOSED
            = PA_HMI_HEADER_ID_START + 1513;
    public static final int PA_VALET_DEACTVTD_SHOW_POPUP_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1514;
    public static final int PA_VALET_MODE_NOT_ACTIVTD_SHOW_POPUP_ACTIVITY_NULL
            = PA_HMI_HEADER_ID_START + 1515;
    public static final int PA_VALET_DEACTVTD_ON_RECEIVE_NOT_CLICKED_CLOSE_BTN
            = PA_HMI_HEADER_ID_START + 1516;
    public static final int PA_DD_POPUP_SHOW_POPUP_RECEIPT_NUMBER
            = PA_HMI_HEADER_ID_START + 1517;
    public static final int PA_DD_POPUP_ON_RECEIVE_ACTION_POPUP_CLOSE
            = PA_HMI_HEADER_ID_START + 1518;
    public static final int PA_MEM_SEAT_ONSTATE_CHNGD_DISPLY_STATUS
            = PA_HMI_HEADER_ID_START + 1519;
    public static final int PA_MEM_SEAT_ONSTATE_CHNGD_EXINFO
            = PA_HMI_HEADER_ID_START + 1520;
    public static final int PA_MEM_SEAT_ONSTATE_CHNGD_RECEIPT_NMBR
            = PA_HMI_HEADER_ID_START + 1521;
    public static final int PA_VALET_DEACTVTD_ON_RECEIVE_RECEIPT_NMBR
            = PA_HMI_HEADER_ID_START + 1522;
    public static final int PA_VALET_DEACTVTD_ON_RECEIVE_INTENT_ACTN
            = PA_HMI_HEADER_ID_START + 1523;
    public static final int PA_VALET_INCORRECT_PIN_TIMER_POPUP_ONRECEIVE_RECEIPT_NMBR
            = PA_HMI_HEADER_ID_START + 1524;
    public static final int PA_VALET_INCORRECT_PIN_TIMER_POPUP_ONRECEIVE_INTENT_ACTN
            = PA_HMI_HEADER_ID_START + 1525;
    public static final int PA_VALET_MODE_ACTIVTD_POPUP_ONRECEIVE_RECEIPT_NMBR
            = PA_HMI_HEADER_ID_START + 1526;
    public static final int PA_VALET_MODE_ACTIVATED_POPUP_ONRECEIVE_INTENT_ACTN
            = PA_HMI_HEADER_ID_START + 1527;
    public static final int PA_VALET_MODE_ACTIVTD_POPUP_ONSTAT_CHNGD_DIS_STATUS
            = PA_HMI_HEADER_ID_START + 1528;
    public static final int PA_VALET_MODE_ACTIVTD_POPUP_ONSTAT_CHNGD_EXTINFO
            = PA_HMI_HEADER_ID_START + 1529;
    public static final int PA_VALET_MODE_ACTIVTD_POPUP_ONSTAT_CHNGD_RECEIPT_NMBR
            = PA_HMI_HEADER_ID_START + 1530;
    public static final int PA_VALET_MODE_NOT_ACTVTD_ON_RECEIVE_RECEIPT_NMBR
            = PA_HMI_HEADER_ID_START + 1531;
    public static final int PA_VALET_MODE_NOT_ACTVTD_ON_RECEIVE_INTENT_ACTN
            = PA_HMI_HEADER_ID_START + 1532;
    public static final int PA_VALET_MODE_PIN_CNDITN_POPUP_ONRECEIVE_RECEIPT_NMBR
            = PA_HMI_HEADER_ID_START + 1533;
    public static final int PA_VALET_MODE_PIN_CNDITN_POPUP_ONRECEIVE_INTENT_ACTN
            = PA_HMI_HEADER_ID_START + 1534;
    public static final int PA_VALET_DACTIVT_ENTRY_POPUP_STAT_CHNGD_DISPLY_STATUS
            = PA_HMI_HEADER_ID_START + 1535;
    public static final int PA_VALET_DACTIVT_ENTRY_POPUP_STAT_CHNGD_EXTINFO
            = PA_HMI_HEADER_ID_START + 1536;
    public static final int PA_VALET_DACTIVT_ENTRY_POPUP_STAT_CHNGD_RECPT_NMBR
            = PA_HMI_HEADER_ID_START + 1537;
    public static final int PA_VALET_DACTIVT_ENTRY_POPUP_ON_RECEIVE_RECEIPT_NUMBER
            = PA_HMI_HEADER_ID_START + 1538;
    public static final int PA_VALET_DACTIVT_ENTRY_POPUP_ON_RECEIVE_INTENT_ACTN
            = PA_HMI_HEADER_ID_START + 1539;
    public static final int PA_LOADING_POPUP_SHOW_POPUP_LOADING_POPUP_RECP_NMBR
            = PA_HMI_HEADER_ID_START + 1540;
    public static final int PA_LOADING_POPUP_GET_ACC_NME
            = PA_HMI_HEADER_ID_START + 1541;
    public static final int PA_LOADNG_POPUP_LOAD_AVATAR_ISSQUARE
            = PA_HMI_HEADER_ID_START + 1542;
    public static final int PA_LOADING_POPUP_LISTENER_ON_STATE_CHANGED_EXTINFO
            = PA_HMI_HEADER_ID_START + 1543;
    public static final int PA_LOADING_POPUP_LISTENER_ON_STATE_CHANGED_RECP_NMBR
            = PA_HMI_HEADER_ID_START + 1544;
    public static final int PA_SERVC_INTRFC_MNGR_TUNEKNB_RGSTR_SRV_INTRFC_NOT_NULL
            = PA_HMI_HEADER_ID_START + 1545;
    public static final int PA_SERV_INTRFC_MNGR_BIND_REQ_SERV_CNCTD
            = PA_HMI_HEADER_ID_START + 1546;
    public static final int PA_SERV_INTRFC_MNGR_BIND_REQ_SERV_NOT_CNCTD
            = PA_HMI_HEADER_ID_START + 1547;
    public static final int PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_CNCTD
            = PA_HMI_HEADER_ID_START + 1548;
    public static final int PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_CALL_BACK
            = PA_HMI_HEADER_ID_START + 1549;
    public static final int PA_SERV_INTRFC_MNGR_SERV_CNCTD_ILLEGAL_STATE_EXCPTN
            = PA_HMI_HEADER_ID_START + 1550;
    public static final int PA_SERV_INTRFC_MNGR_SERV_CNCTD_REMOTE_EXCPTN
            = PA_HMI_HEADER_ID_START + 1551;
    public static final int PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPTY_NME
            = PA_HMI_HEADER_ID_START + 1552;
    public static final int PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPTY_CHNG_VALUE
            = PA_HMI_HEADER_ID_START + 1553;
    public static final int PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPRTY_CHNG_ACCID
            = PA_HMI_HEADER_ID_START + 1554;
    public static final int PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_CALL_BACK_NOTNULL
            = PA_HMI_HEADER_ID_START + 1555;
    public static final int PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_INTERFACE_NOTNULL
            = PA_HMI_HEADER_ID_START + 1556;
    public static final int PA_PASSENGER_MEMORY_SEAT_POPUP_LISTENER_ONSTATE_CHANGED_STATUS
            = PA_HMI_HEADER_ID_START + 1557;

    public static final int PA_PREFERENCES_MODEL_ADD_PROFILE = PA_HMI_HEADER_ID_START + 1580;
    public static final int PA_ACTIVITY_TAB_POSITION_WELCOME_CUSTOM_LARGE_POPUP
            = PA_HMI_HEADER_ID_START + 1581;
    public static final int PA_ALL_FRAGMENT_PA_ADAPTER_NULL
            = PA_HMI_HEADER_ID_START + 1582;
    public static final int PA_EDIT_TAB_MODEL_HANDLE_MESSAGE = PA_HMI_HEADER_ID_START + 1583;
    public static final int PA_MS_SAVE_POPUP_PRESENTER_SAVE_MEMORYSEAT_ACC
            = PA_HMI_HEADER_ID_START + 1584;
    public static final int PA_ALL_FRAGMENT_ON_ROOT_VIEW_UPDATE = PA_HMI_HEADER_ID_START + 1585;
    public static final int PA_SHOW_POPUP_ACTIVITY_NULL = PA_HMI_HEADER_ID_START + 1586;
    public static final int PA_STATE_CHANGED_POPUP_NOT_DISPOSED = PA_HMI_HEADER_ID_START + 1587;
    public static final int PA_ON_RECEIVE_NOT_CLICKED_CLOSE_BTN = PA_HMI_HEADER_ID_START + 1588;
    public static final int PA_ALL_FRGMNT_RESTRCTN_SHOW_DRIVER_DISTRACTN_POP_INVALID
            = PA_HMI_HEADER_ID_START + 1589;
    public static final int PA_ALL_FRAGMENT_OPEN_ADD_NEW_INSTANCE_SAVED
            = PA_HMI_HEADER_ID_START + 1560;
    public static final int PA_EDIT_FRAGMENT_PA_ADAPTER_NULL
            = PA_HMI_HEADER_ID_START + 1590;
    public static final int PA_ALL_FRAGMENT_ON_CREATE = PA_HMI_HEADER_ID_START + 1591;
    public static final int PA_ALL_FRAGMENT_ON_PAUSE = PA_HMI_HEADER_ID_START + 1592;
    public static final int PA_BASE_FRAGMENT_ON_CREATE = PA_HMI_HEADER_ID_START + 1593;
    public static final int PA_EDIT_FRAGMENT_ON_CREATE = PA_HMI_HEADER_ID_START + 1594;
    public static final int PA_EDIT_FRAGMENT_ON_RESUME = PA_HMI_HEADER_ID_START + 1595;
    public static final int PA_EDIT_FRAGMENT_ON_ATTACH = PA_HMI_HEADER_ID_START + 1596;
    public static final int PA_BASE_FRAGMENT_ACCOUNT_SWITCH_COMPLETED_CONTEXT_NULL =
            PA_HMI_HEADER_ID_START + 1597;
    public static final int PA_ALL_FRAGMENT_ON_STOP = PA_HMI_HEADER_ID_START + 1598;
    public static final int PA_EDIT_FRAGMENT_ON_STOP = PA_HMI_HEADER_ID_START + 1599;
    public static final int PA_ALL_FRAGMENT_ON_DESTROY_VIEW = PA_HMI_HEADER_ID_START + 1600;
    public static final int PA_EDIT_FRAGMENT_ON_DESTROY_VIEW = PA_HMI_HEADER_ID_START + 1601;
    public static final int PA_ALL_FRAGMENT_SHOW_DD_POPUP_PROFILE_BASE_FRAGMENT_NULL
            = PA_HMI_HEADER_ID_START + 1602;
    public static final int PA_VALET_DEACTVTD_POPUP_UNREGISTER_RECEIVER
            = PA_HMI_HEADER_ID_START + 1603;
    public static final int PA_VALET_DEACTVTD_POPUP_REGISTER_RECEIVER
            = PA_HMI_HEADER_ID_START + 1604;
    public static final int PA_LIST_ADAPTER_RELOAD_SIZE
            = PA_HMI_HEADER_ID_START + 1605;
    public static final int PA_BROADCAST_UTILITY
            = PA_HMI_HEADER_ID_START + 1606;
    public static final int PA_ALL_TAB_FRAGMENT_IGN_OFF_EVENT
            = PA_HMI_HEADER_ID_START + 1607;
    public static final int PA_SERVICE_INTERFACE_MANAGER_BLACK_SCREEN
            = PA_HMI_HEADER_ID_START + 1608;
    public static final int EDIT_PA_ADAPTER_ISENABLE
            = PA_HMI_HEADER_ID_START + 1609;
    public static final int EDIT_PA_ADAPTER_MEMORYSEATNONENABLE
            = PA_HMI_HEADER_ID_START + 1610;
    public static final int PA_CONFIRM_POPUP_CLOSE_ADD_NAME_FRAGMENT_STATECHANGE_NULL
            = PA_HMI_HEADER_ID_START + 1611;

    public static final int PA_CHANGE_AVATAR_FRAGMENT_AVAILABLE_AVATAR_CATEGORY_EMPTY
            = PA_HMI_HEADER_ID_START + 1612;


    /**
     * @brief Default constructor of LogUtilityConstants
     */
    private LogUtilityConstants() {
        //Default constructor for LogUtilityConstants.
    }
}
