
/**
 * @file       PhoneStringConstants.java
 * @brief      Class for storing Ui String Constants.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.common;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * The class contains only Ui related constants.
 */
public final class PhoneStringConstants {

    /**
     * Constants for PhoneTabview.
     */
    public static final String PHONE_TABVIEW_PHONEBOOK = "phone_tabview_phonebook";

    /**
     * Constants for Active projection text.
     */
    public static final String CP_TEXT  = "Apple CarPlay";
    public static final String AA_TEXT = "Android Auto";
    public static final String CL_TEXT = "Baidu CarLife";

    /**
     * Constant String to replace normalized text
     */
    public static final String NORMALIZED_TEXT_REPLACE = "\\p{M}";

    /**
     * Constant string for regex pattern for checking Numbers
     */
    public static final String NUMBER_AVAILABLE = ".*\\d.*";

    /**
     * Constant string for store default digits.
     */
    public static final String ABCJUMP_KEY_123 = "123";

    /**
     * Constants to denote device error popup.
     */
    @StringDef({
            DeviceErrorPopup.CONNECTION_ERROR_MESSAGE,
            DeviceErrorPopup.CONNECTION_LOST_MESSAGE,
            DeviceErrorPopup.CONNECTION_LOST_PHONE,
            DeviceErrorPopup.CONNECTION_LOST_AUDIO,
            DeviceErrorPopup.CONNECTION_LOST_PHONE_AND_AUDIO
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceErrorPopup {
        String CONNECTION_ERROR_MESSAGE = "phone_device_error";
        String CONNECTION_LOST_MESSAGE = "phone_text_popup_device_connection_lost";
        String CONNECTION_LOST_PHONE = "phone_previous_connection_lost_phone";
        String CONNECTION_LOST_AUDIO = "phone_previous_connection_lost_audio";
        String CONNECTION_LOST_PHONE_AND_AUDIO = "phone_previous_connection_lost_phone_audio";
    }

    /**
     * Constant to denote all string resource for Add device
     */
    @StringDef({AddDeviceScreen.ADD_DEVICE_BTN_TEXT,
            AddDeviceScreen.DND_DEVICE_BTN_TEXT,
            AddDeviceScreen.CANCEL,
            AddDeviceScreen.SEARCH_FOR_DEVICES,
            AddDeviceScreen.DEVICE_DISCOVERY_ADD_NEW_DEVICE_TEXT,
            AddDeviceScreen.DEVICE_DISCOVERY_PIN_TEXT,
            AddDeviceScreen.DEVICE_DISCOVERY_START_PAIRING_TEXT,
            AddDeviceScreen.DEVICE_DISCOVERY_VEHICLE_DEVICE_NAME_LABEL_TEXT,
            AddDeviceScreen.DEVICE_DISCOVERY_VEHICLE_DEVICE_NAME_TEXT,
            AddDeviceScreen.PAIRING_FAILURE_VISIT_VEHICLE_WEBSITE,
            AddDeviceScreen.PAIRING_FAILURE_VISIT_UCONNECT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface AddDeviceScreen {
        String ADD_DEVICE_BTN_TEXT = "phone_button_add_device_btn_text";
        String DND_DEVICE_BTN_TEXT = "phone_Do_not_disturb_all";
        String CANCEL = "phone_button_cancel";
        String DEVICE_DISCOVERY_ADD_NEW_DEVICE_TEXT = "phone_textview_ssp_pairing_header_text";
        String DEVICE_DISCOVERY_PIN_TEXT = "phone_textview_device_discovery_pin_text";
        String DEVICE_DISCOVERY_START_PAIRING_TEXT = "phone_textview_device_discovery_start_pairing_text";
        String DEVICE_DISCOVERY_NO_DEVICES_FOUND = "phone_textview_device_discovery_no_devices_found";
        String DEVICE_DISCOVERY_VEHICLE_DEVICE_NAME_LABEL_TEXT =
                "phone_textview_device_discovery_vehicle_device_name_label_text";
        String DEVICE_DISCOVERY_VEHICLE_DEVICE_NAME_TEXT = "phone_textview_device_discovery_vehicle_device_name_text";
        String SEARCH_FOR_DEVICES = "phone_button_search";
        String PAIRING_FAILURE_VISIT_VEHICLE_WEBSITE = "phone_textview_visit_website_text";
        String PAIRING_FAILURE_VISIT_UCONNECT = "phone_textview_visit_uconnect_text";
    }

    /**
     * Constant to denote all string resource for Add device
     */
    @StringDef({RecentsScreen.ALL_CALLS,
            RecentsScreen.MISSED,
            RecentsScreen.OUTGOING,
            RecentsScreen.OUTGOING,
            RecentsScreen.INCOMING
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RecentsScreen {
        String ALL_CALLS = "phone_recents_all_calls";
        String MISSED = "phone_recents_missed_calls";
        String INCOMING = "phone_recents_incoming_calls";
        String OUTGOING = "phone_recents_outgoing_calls";
    }

    /**
     * Constant to denote all string resource for replace device and favorite screen.
     */
    @StringDef({ReplaceDeviceAndFavoriteScreen.ADD_NEW_DEVICE,
            ReplaceDeviceAndFavoriteScreen.REPLACE_ADD_AS_SECOND,
            ReplaceDeviceAndFavoriteScreen.REPLACE_CANCEL,
            ReplaceDeviceAndFavoriteScreen.REPLACE_DEVICE,
            ReplaceDeviceAndFavoriteScreen.REPLACE_DEVICE_CONTEXT_BOTH_TEXT,
            ReplaceDeviceAndFavoriteScreen.REPLACE_DEVICE_CONTEXT_TEXT,
            ReplaceDeviceAndFavoriteScreen.REPLACE_DEVICE_REQUEST_TEXT,
            ReplaceDeviceAndFavoriteScreen.REPLACE_FIRST,
            ReplaceDeviceAndFavoriteScreen.REPLACE_MULTI_CONNECTED_CONTEXT_TEXT,
            ReplaceDeviceAndFavoriteScreen.REPLACE_NEWLY_CONNECTED_REQUEST_TEXT,
            ReplaceDeviceAndFavoriteScreen.REPLACE_SECOND,
            ReplaceDeviceAndFavoriteScreen.REPLACE_TEXT,
            ReplaceDeviceAndFavoriteScreen.REPLACE_SINGLE_CONNECTED_CONTEXT_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ReplaceDeviceAndFavoriteScreen {
        String ADD_NEW_DEVICE = "phone_textview_add_new_device";
        String REPLACE_ADD_AS_SECOND = "phone_button_replace_add_as_second";
        String REPLACE_CANCEL = "phone_button_replace_cancel";
        String REPLACE_DEVICE = "phone_textview_replace_device";
        String REPLACE_DEVICE_CONTEXT_BOTH_TEXT = "phone_textview_replace_device_context_both_text";
        String REPLACE_DEVICE_CONTEXT_TEXT = "phone_textview_replace_device_context_text";
        String REPLACE_DEVICE_REQUEST_TEXT = "phone_textview_replace_device_request_text";
        String REPLACE_FIRST = "phone_button_replace_first";
        String REPLACE_MULTI_CONNECTED_CONTEXT_TEXT = "phone_textview_replace_multi_connected_context_text";
        String REPLACE_NEWLY_CONNECTED_REQUEST_TEXT = "phone_textview_replace_newly_connected_request_text";
        String REPLACE_SECOND = "phone_button_replace_second";
        String REPLACE_TEXT = "phone_button_replace_text";
        String REPLACE_SINGLE_CONNECTED_CONTEXT_TEXT = "phone_textview_replace_single_connected_context_text";
    }

    /**
     * Constant to denote all string resource for No phone paired screen.
     */
    @StringDef({NoPhoneConnectedScreen.NO_PAIRED_PHONE_REQUEST_TEXT,
            NoPhoneConnectedScreen.NO_PHONE_CONNECTED_TEXT,
            NoPhoneConnectedScreen.PAIRING_PROGRESS_TEXT,
            NoPhoneConnectedScreen.WAIT_TEXT,
            NoPhoneConnectedScreen.NO_BTN_TEXT,
            NoPhoneConnectedScreen.YES_BTN_TEXT

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface NoPhoneConnectedScreen {
        String NO_PAIRED_PHONE_REQUEST_TEXT = "phone_textview_no_paired_phone_request_text";
        String NO_PHONE_CONNECTED_TEXT = "phone_textview_no_paired_phone_text";
        String PAIRING_PROGRESS_TEXT = "phone_textview_pairing_progress_text";
        String WAIT_TEXT = "phone_textview_wait_text";
        String NO_BTN_TEXT = "phone_button_no_btn_text";
        String YES_BTN_TEXT = "phone_button_yes_btn_text";
    }

    /**
     * Constant to denote all string resource for tab heading.
     */
    @StringDef({TabHeading.CALL,
            TabHeading.CURRENT_CALL,
            TabHeading.DEVICE,
            TabHeading.KEYPAD,
            TabHeading.PHONEBOOK,
            TabHeading.RECENTS,
            TabHeading.FAVORITES,
            TabHeading.CONTACTS,
            TabHeading.RECENTS_EPF,
            TabHeading.KEYPAD_EPF,
            TabHeading.FAVORITES_EPF,
            TabHeading.CALL_EPF,
            TabHeading.CONTACTS_EPF
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TabHeading {
        String CALL = "phone_tabview_call";
        String CURRENT_CALL = "phone_tabview_current_call";
        String DEVICE = "phone_tabview_device";
        String KEYPAD = "phone_tabview_keypad";
        String PHONEBOOK = PHONE_TABVIEW_PHONEBOOK;
        String RECENTS = "phone_tabview_recents";
        String FAVORITES = "phone_favorites";
        String CONTACTS = "phone_tabview_contacts";
        String RECENTS_EPF = "phone_tabview_recents_epf";
        String KEYPAD_EPF = "phone_tabview_keypad_epf";
        String FAVORITES_EPF = "phone_tabview_favorites_epf";
        String CALL_EPF = "phone_tabview_call_epf";
        String CONTACTS_EPF = "phone_tabview_contacts_epf";

    }
    /**
     * Constant to denote all string resource for pairing screen.
     */
    @StringDef({PairingScreen.BLUETOOTH_PAIRING_SUCCESSFUL,
            PairingScreen.SUCCESSFUL_CONTINUE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PairingScreen {
        String BLUETOOTH_PAIRING_SUCCESSFUL = "phone_textview_bluetooth_pairing_successfull";
        String SUCCESSFUL_CONTINUE = "phone_button_successfull_continue";
        String SUPPORT_PHONE_AND_AUDIO = "phone_support_phone_and_audio";
        String SUPPORT_PHONE = "phone_support_phone";
        String SUPPORT_AUDIO = "phone_support_audio";
        String PAIRING_TITLE = "phone_bluetooth_pairing_title";
        String PAIRING_STATUS_SUCCESS = "phone_bluetooth_pairing_status_success";
        String PAIRING_BUTTON_OK = "phone_bluetooth_button_ok";
    }

    /**
     * Constant to denote all string resource for favorite screen.
     */
    @StringDef({FavoriteScreen.BLUETOOTH_MAKE_FAVORITE,
            FavoriteScreen.BLUETOOTH_MAKE_FAVORITE_NO,
            FavoriteScreen.BLUETOOTH_MAKE_FAVORITE_YES
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteScreen {
        String BLUETOOTH_MAKE_FAVORITE = "phone_textview_bluetooth_make_favorite";
        String BLUETOOTH_MAKE_FAVORITE_NO = "phone_button_bluetooth_make_favorite_no";
        String BLUETOOTH_MAKE_FAVORITE_YES = "phone_button_bluetooth_make_favorite_yes";
        String BLUETOOTH_MAKE_FAVORITE_ONE = "phone_button_bluetooth_make_favorite_one";
        String BLUETOOTH_MAKE_FAVORITE_TWO = "phone_button_bluetooth_make_favorite_two";
        String BLUETOOTH_DO_NOT_MAKE_FAVORITE = "phone_button_bluetooth_do_not_make_favorite";
        String BLUETOOTH_SUPPORT_PHONE_AND_AUDIO = "phone_support_phone_and_audio";
        String BLUETOOTH_SUPPORT_FAVORITE = "phone_support_favorite";
        String BLUETOOTH_SUPPORT_PHONE = "phone_support_phone";
        String BLUETOOTH_SUPPORT_AUDIO = "phone_support_audio";
        String BLUETOOTH_CONNECT_PRIORITY = "phone_connection_priority";
        String BLUETOOTH_PAIRING_SUCCESS = "phone_bluetooth_pairing_status_success";
        String BLUETOOTH_PAIRING_TITLE = "phone_bluetooth_pairing_title";
    }

    @StringDef({SecondPhoneScreen.PHONE_BUTTON_OK,
            SecondPhoneScreen.PHONE_TEXT_SETTINGS,
            SecondPhoneScreen.PHONE_TEXT_SETTINGS_TEXT,
            SecondPhoneScreen.PHONE_TEXT_TITLE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SecondPhoneScreen {
        String PHONE_TEXT_SETTINGS = "phone_connected_second_phone_settings";
        String PHONE_BUTTON_OK = "phone_second_phone_button_ok";
        String PHONE_TEXT_TITLE = "phone_second_phone_text_title";
        String PHONE_TEXT_SETTINGS_TEXT = "phone_connected_second_phone_settings_text";
    }

    /**
     * Constant to denote all string resource for VR popup screen.
     */
    @StringDef({VrScreen.VR_LISTENING_TEXT,
            VrScreen.VR_NAME_TEXT,
            VrScreen.VR_CANCEL,
            VrScreen.SIRI_LISTENING_TEXT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VrScreen {

        String SIRI_LISTENING_TEXT = "phone_siri_listening";
        String VR_LISTENING_TEXT = "phone_vr_listening_text";
        String VR_NAME_TEXT = "phone_vr_name_text";
        String VR_CANCEL = "phone_vr_cancel";
    }

    /**
     * Constant to denote all string resource for Decide connection type scree.
     */
    @StringDef({DecideConnectionType.DECIDE_CONNECTION_ADD_NEW_DEVICE,
            DecideConnectionType.DECIDE_CONNECTION_TYPE_TEXT,
            DecideConnectionType.SETTING_CHANGE_DETAILS,
            DecideConnectionType.CONNECT_AS_PHONE_AND_AUDIO,
            DecideConnectionType.CONNECT_AS_PHONE,
            DecideConnectionType.CONNECT_AS_AUDIO,
            DecideConnectionType.ENABLE_CONNECT_AS_ANDROID_AUTO,
            DecideConnectionType.ENABLE_CONNECT_AS_APPLE_CARPLAY,
            DecideConnectionType.ENABLE_CONNECT_AS_CARLIFE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DecideConnectionType {
        String DECIDE_CONNECTION_ADD_NEW_DEVICE = "phone_textview_decide_connection_type_add_new_device";
        String DECIDE_CONNECTION_TYPE_TEXT = "phone_textview_decide_connection_type_text";
        String SETTING_CHANGE_DETAILS = "phone_textview_setting_change_details";
        String CONNECT_AS_PHONE_AND_AUDIO = "phone_button_connect_as_phone_and_audio";
        String CONNECT_AS_PHONE = "phone_button_connect_as_phone";
        String CONNECT_AS_AUDIO = "phone_button_connect_as_audio";
        String ENABLE_CONNECT_AS_ANDROID_AUTO = "phone_button_enable_connect_as_android_auto";
        String ENABLE_CONNECT_AS_APPLE_CARPLAY = "phone_button_enable_connect_as_apple_carplay";
        String ENABLE_CONNECT_AS_CARLIFE = "phone_button_enable_connect_as_carlife";

        String ENABLE_ANDROID_AUTO = "phone_text_connect_aa";
        String ENABLE_CARPLAY = "phone_text_connect_cp";
        String ENABLE_CARLIFE = "phone_text_enable_cl";
        String PAIRING_TITLE = "phone_text_pairing_title";
        String SETTINGS_TEXT = "phone_text_settings_text";
        String BUTTON_NOT_NOW = "phone_button_not_now";
        String BUTTON_OK = "phone_button_ok";
        String DM_SETTINGS_TEXT = "phone_text_settings_device_manager_text";
    }

    /**
     * Constant to denote all string resource for pairing not success screen.
     */
    @StringDef({PairingNotSuccessScreen.BLUETOOTH_PAIRING_NOT_SUCCESSFUL,
            PairingNotSuccessScreen.PAIRING_CANCEL,
            PairingNotSuccessScreen.PLEASE_START_OVER,
            PairingNotSuccessScreen.RETRY,
            PairingNotSuccessScreen.PAIRING_NOT_SUCCESSFUL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PairingNotSuccessScreen {
        String BLUETOOTH_PAIRING_NOT_SUCCESSFUL =
                    "phone_textview_bluetooth_pairing_not_successful";
        String PAIRING_CANCEL = "phone_button_pairing_cancel";
        String PLEASE_START_OVER = "phone_textview_please_start_over";
        String RETRY = "phone_button_retry";
        String PAIRING_NOT_SUCCESSFUL = "phone_textview_pairing_not_successful";
    }

    /**
     * Constant to denote all string resource for carlife help screen.
     */
    @StringDef({CarLifeHelpScreen.PHONE_CARLIFE_HELP_TITLE,
            CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_1,
            CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_2,
            CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_3,
            CarLifeHelpScreen.PHONE_CARLIFE_HELP_SUB_TEXT_4
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CarLifeHelpScreen {
        String PHONE_CARLIFE_HELP_TITLE = "phone_carlife_help_title";
        String PHONE_CARLIFE_HELP_SUB_TEXT_1 = "phone_carlife_help_sub_text_1";
        String PHONE_CARLIFE_HELP_SUB_TEXT_2 = "phone_carlife_help_sub_text_2";
        String PHONE_CARLIFE_HELP_SUB_TEXT_3 = "phone_carlife_help_sub_text_3";
        String PHONE_CARLIFE_HELP_SUB_TEXT_4 = "phone_carlife_help_sub_text_4";
    }

    /**
     * Constant to denote all string resource per device status
     */
    @StringDef({PerDeviceStatus.STATE_CONNECTED,
            PerDeviceStatus.STATE_CHARGE_ONLY_MODE,
            PerDeviceStatus.STATE_CONNECTING
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PerDeviceStatus {
        String STATE_CONNECTED =
                "phone_status_connected";
        String STATE_CHARGE_ONLY_MODE = "phone_status_charge_only_mode";
        String STATE_CONNECTING =
                "phone_status_connecting";
    }

    /**
     * Constant to denote all string resource for SSP pairing screen.
     */
    @StringDef({
            SspPairingScreen.SSP_PAIRING_HEADER_TEXT,
            SspPairingScreen.SSP_PAIRING_MSG_TEXT,
            SspPairingScreen.SSP_PAIRING_NO,
            SspPairingScreen.SSP_PAIRING_PIN_TEXT,
            SspPairingScreen.SSP_PAIRING_VEHICLE_DEVICE_NAME_LABEL_TEXT,
            SspPairingScreen.SSP_PAIRING_YES
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SspPairingScreen {
        String SSP_PAIRING_HEADER_TEXT = "phone_textview_ssp_pairing_header_text";
        String SSP_PAIRING_MSG_TEXT = "phone_confirm_display_pin_match";
        String SSP_PAIRING_NO = "phone_button_ssp_pairing_no";
        String SSP_PAIRING_PIN_TEXT = "phone_textview_ssp_pairing_pin_text";
        String SSP_PAIRING_VEHICLE_DEVICE_NAME_LABEL_TEXT =
                    "phone_textview_ssp_pairing_vehicle_device_name_label_text";
        String SSP_PAIRING_YES = "phone_button_ssp_pairing_yes";
    }

    /**
     * Constant to denote all string resource for Active call screen.
     */
    @StringDef({ActiveCallScreen.CALL_CONFERENCE,
            ActiveCallScreen.CALL_FEATURE_HOLD,
            ActiveCallScreen.CALL_FEATURE_MUTE,
            ActiveCallScreen.CALL_FEATURE_RESUME,
            ActiveCallScreen.CALL_FEATURE_REDIAL,
            ActiveCallScreen.CALL_FEATURE_UNMUTE,
            ActiveCallScreen.TRANSFER_TO_PHONE,
            ActiveCallScreen.TRANSFER_TO_SPEAKER,
            ActiveCallScreen.TRANSFER,
            ActiveCallScreen.AUDIO_TRANSFERRED,
            ActiveCallScreen.CALL_ON_HOLD_WIDGET
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ActiveCallScreen {
        String CALL_CONFERENCE = "phone_textview_call_conference";
        String CALL_FEATURE_HOLD = "phone_togglebutton_call_feature_hold";
        String CALL_FEATURE_MUTE = "phone_togglebutton_call_feature_mute";
        String CALL_FEATURE_RESUME = "phone_togglebutton_call_feature_resume";
        String CALL_FEATURE_REDIAL = "phone_button_call_feature_redial";
        String CALL_FEATURE_UNMUTE = "phone_togglebutton_call_feature_unmute";
        String CALL_ON_HOLD = "phone_call_on_hold";
        String TRANSFER_TO_PHONE = "phone_togglebutton_transfer_to_phone";
        String CALL_TRANSFER_TO_PHONE = "phone_togglebutton_transferrred_to_phone";
        String TRANSFER_TO_SPEAKER = "phone_togglebutton_transfer_to_speaker";
        String PRIVATE_NUMBER = "phone_call_textview_private_number";
        String EMERGENCY_NUMBER = "phone_call_textview_emergency_number";
        String TOWING_NUMBER = "phone_call_textview_towing_number";
        String TRANSFER = "phone_togglebutton_transfer_to_phone_widget";
        String AUDIO_TRANSFERRED = "phone_audio_transferred";
        String CALL_ON_HOLD_WIDGET = "phone_call_on_hold_widget";
    }

    /**
     * Constants to denote all string resource for recents list screen.
     */
    @StringDef({RecentListScreen.PRIVATE_NUMBER,
            RecentListScreen.EMERGENCY_NUMBER,
            RecentListScreen.TOWING_NUMBER
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RecentListScreen {
        String PRIVATE_NUMBER = "phone_textview_private_number";
        String EMERGENCY_NUMBER = "phone_textview_emergency_number";
        String TOWING_NUMBER = "phone_textview_towing_number";
    }

    /**
     * Constant to denote all string resource for incoming call screen.
     */
    @StringDef({IncomingCallScreen.PRIVATE_NUMBER,
            IncomingCallScreen.ACCEPT,
            IncomingCallScreen.REJECT,
            IncomingCallScreen.TRANSFER,
            IncomingCallScreen.RINGTONE_MUTE,
            IncomingCallScreen.END_CURRENT_CALL_AND_ANSWER,
            IncomingCallScreen.END_CURRENT_CALL_AND_ANSWER_EPF,
            IncomingCallScreen.END_CURRENT_CALL_AND_DECLINE,
            IncomingCallScreen.END_INCOMING_CALL,
            IncomingCallScreen.EMPTY_STRING,
            IncomingCallScreen.MUTE,
            IncomingCallScreen.INCOMING_CALL_ON_TEXT,
            IncomingCallScreen.INCOMING_CALL_ON_TEXT_ELSE,
            IncomingCallScreen.DEVICEINFO,
            IncomingCallScreen.CALLERINFO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface IncomingCallScreen {
        String PRIVATE_NUMBER = "phone_textview_incoming_private_number";
        String ACCEPT = "phone_incoming_accept";
        String REJECT = "phone_incoming_reject";
        String TRANSFER = "phone_incoming_transfer";
        String RINGTONE_MUTE = "phone_incoming_ringtone_mute";
        String DEVICEINFO = "phone_device_info";
        String CALLERINFO = "phone_caller_info";
        String END_CURRENT_CALL_AND_ANSWER = "phone_incoming_end_current_call_and_answer";
        String END_CURRENT_CALL_AND_ANSWER_EPF = "phone_end_current_call_and_answer_epf";
        String END_CURRENT_CALL_AND_DECLINE = "phone_incoming_decline";
        String END_INCOMING_CALL = "phone_incoming_call_decline";
        String EMPTY_STRING = "phone_incoming_empty_string";
        String MUTE = "phone_incoming_mute";
        String INCOMING_CALL_ON_TEXT = "phone_incoming_call_on";
        String INCOMING_CALL_ON_TEXT_ELSE = "phone_incoming_call_on_else";
    }

    /**
     * Constant to denote all string resource for Multi call screen.
     */
    @StringDef({MultiCallScreen.CALL_ENDED,
            MultiCallScreen.CALL_ENDED_SPACE,
            MultiCallScreen.CALL_ENDED_STATUS,
            MultiCallScreen.CALL_FEATURE_JOIN,
            MultiCallScreen.CALL_FEATURE_SWAP,
            MultiCallScreen.CALL_ON_HOLD,
            MultiCallScreen.CALLING,
            MultiCallScreen.CALLING_SPACE,
            MultiCallScreen.CONNECTED_CALL,
            MultiCallScreen.CONNECTED_CALL_STATUS,
            MultiCallScreen.ON_HOLD
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MultiCallScreen {
        String CALL_ENDED = "phone_textview_call_ended";
        String CALL_ENDED_SPACE = "phone_textview_call_ended_space";
        String CALL_ENDED_STATUS = "phone_textview_call_ended_status";
        String CALL_FEATURE_JOIN = "phone_togglebutton_call_feature_join";
        String CALL_FEATURE_SWAP = "phone_togglebutton_call_feature_swap";
        String CALL_ON_HOLD = "phone_textview_call_on_hold";
        String CALLING = "phone_textview_calling";
        String CALLING_SPACE = "phone_textview_calling_space";
        String CONNECTED_CALL = "phone_textview_connected_call";
        String CONNECTED_CALL_STATUS = "phone_textview_connected_call_status";
        String ON_HOLD = "phone_textview_on_hold";
    }

    /**
     * Constant to denote all string resource for 8.4 call screen.
     */
    @StringDef({CallScreen.CALL_ENDED_SCREEN,
            CallScreen.CALLING_SCREEN,
            CallScreen.CALLING_SCREEN_STATUS_MESSAGE,
            CallScreen.CALL_ENDED_WIDGET_SCREEN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallScreen {
        String CALL_ENDED_SCREEN = "phone_ended_status";
        String CALLING_SCREEN = "phone_calling_status";
        String CALLING_SCREEN_STATUS_MESSAGE = "phone_calling_status_message";
        String CALL_ENDED_WIDGET_SCREEN = "phone_ended_widget_status";
    }

    /**
     * Constant to denote all string resource for keypad screen.
     */
    @StringDef({KeyPadScreen.CALL_BUTTON_NAME_PREFIX,
            KeyPadScreen.LABEL_NUMBER,
            KeyPadScreen.TEXT_KEYPAD_ONE,
            KeyPadScreen.TEXT_KEYPAD_TWO,
            KeyPadScreen.TEXT_KEYPAD_THREE,
            KeyPadScreen.TEXT_KEYPAD_FOUR,
            KeyPadScreen.TEXT_KEYPAD_FIVE,
            KeyPadScreen.TEXT_KEYPAD_SIX,
            KeyPadScreen.TEXT_KEYPAD_SEVEN,
            KeyPadScreen.TEXT_KEYPAD_EIGHT,
            KeyPadScreen.TEXT_KEYPAD_NINE,
            KeyPadScreen.TEXT_KEYPAD_ZERO,
            KeyPadScreen.TEXT_KEYPAD_STAR,
            KeyPadScreen.TEXT_KEYPAD_HASH,
            KeyPadScreen.TEXT_KEYPAD_ABC,
            KeyPadScreen.TEXT_KEYPAD_DEF,
            KeyPadScreen.TEXT_KEYPAD_GHI,
            KeyPadScreen.TEXT_KEYPAD_JKL,
            KeyPadScreen.TEXT_KEYPAD_MNO,
            KeyPadScreen.TEXT_KEYPAD_PQR,
            KeyPadScreen.TEXT_KEYPAD_TUV,
            KeyPadScreen.TEXT_KEYPAD_WXY,
            KeyPadScreen.TEXT_KEYPAD_PLUS

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface KeyPadScreen {
        String CALL_BUTTON_NAME_PREFIX = "phone_textview_call_button_name_prefix";
        String LABEL_NUMBER = "phone_textview_label_number";
        String TEXT_KEYPAD_ONE = "1";
        String TEXT_KEYPAD_TWO = "2";
        String TEXT_KEYPAD_THREE = "3";
        String TEXT_KEYPAD_FOUR = "4";
        String TEXT_KEYPAD_FIVE = "5";
        String TEXT_KEYPAD_SIX = "6";
        String TEXT_KEYPAD_SEVEN = "7";
        String TEXT_KEYPAD_EIGHT = "8";
        String TEXT_KEYPAD_NINE = "9";
        String TEXT_KEYPAD_ZERO = "0";
        String TEXT_KEYPAD_STAR = "*";
        String TEXT_KEYPAD_HASH = "#";
        String TEXT_KEYPAD_ABC = "A B C";
        String TEXT_KEYPAD_DEF = "D E F";
        String TEXT_KEYPAD_GHI = "G H I";
        String TEXT_KEYPAD_JKL = "J K L";
        String TEXT_KEYPAD_MNO = "M N O";
        String TEXT_KEYPAD_PQR = "P Q R S";
        String TEXT_KEYPAD_TUV = "T U V";
        String TEXT_KEYPAD_WXY = "W X Y Z";
        String TEXT_KEYPAD_PLUS = "+";
        String TEXT_DIAL = "phone_textview_dial";
    }

    /**
     * Constant to denote all string resource for recent screen.
     */
    @StringDef({
            RecentScreen.RECENT_CALL_TYPE_MISSED,
            RecentScreen.RECENT_NO_CALLS_AVAILABLE,
            RecentScreen.RECENT_CALL_TIME_JUST_NOW,
            RecentScreen.RECENT_CALL_TIME_AM,
            RecentScreen.RECENT_CALL_TIME_MIN_AGO,
            RecentScreen.RECENT_CALL_TIME_PM,
            RecentScreen.RECENT_CALL_TYPE_MISSED_CONNECTED_PHONE,
            RecentScreen.RECENT_CALL_TYPE_MISSED_ELSE,
            RecentScreen.RECENT_GROUP_CONTACT_NAME

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RecentScreen {
        String RECENT_CALL_TYPE_MISSED = "phone_recent_call_type_missed";
        String RECENT_CALL_TIME_JUST_NOW = "phone_recent_call_time_just_now";
        String RECENT_CALL_TIME_MIN_AGO = "phone_recent_call_time_min_ago";
        String RECENT_CALL_TIME_AM = "phone_recent_call_time_am";
        String RECENT_CALL_TIME_PM = "phone_recent_call_time_pm";
        String RECENT_NO_CALLS_AVAILABLE = "phone_recent_call_not_available";
        String RECENT_CALL_TYPE_MISSED_CONNECTED_PHONE = "phone_recent_call_type_missed_con_phone";
        String RECENT_CALL_TYPE_MISSED_ELSE = "phone_recent_call_type_missed_else";
        String RECENT_CALL_SECOND_LINE_DETAILS = "phone_recent_second_line_details";
        String RECENT_GROUP_CONTACT_NAME = "phone_recent_group_contact_name";
    }

    /**
     * Constant to denote all string resource for device settings screen.
     */
    @StringDef({DeviceSettingsScreen.DEVICE_AUTO_CONNECT,
            DeviceSettingsScreen.DEVICE_CHARGE_ONLY,
            DeviceSettingsScreen.DEVICE_CONNECT_DEVICE,
            DeviceSettingsScreen.DEVICE_DELETE_DEVICE,
            DeviceSettingsScreen.DEVICE_DELETE_PHONE_DATA,
            DeviceSettingsScreen.DEVICE_DISCONNECT_DEVICE,
            DeviceSettingsScreen.DEVICE_DO_NOT_DISTURB,
            DeviceSettingsScreen.DEVICE_DOWNLOAD_DATA,
            DeviceSettingsScreen.DEVICE_ENABLE_ANDROID_AUTO,
            DeviceSettingsScreen.DEVICE_ENABLE_APPLE_CARPLAY,
            DeviceSettingsScreen.DEVICE_ENABLE_BAIDU_CARLIFE,
            DeviceSettingsScreen.DEVICE_ENABLE_BLUETOOTH,
            DeviceSettingsScreen.DEVICE_ENABLE_PHONE,
            DeviceSettingsScreen.DEVICE_MAKE_FAVORITE,
            DeviceSettingsScreen.SETTING_MAKE_FAVORITE_ONE,
            DeviceSettingsScreen.SETTING_MAKE_FAVORITE_TWO,
            DeviceSettingsScreen.SETTINGS,
            DeviceSettingsScreen.DEVICE_MAKE_FAVORITE_ONE,
            DeviceSettingsScreen.DEVICE_MAKE_FAVORITE_TWO,
            DeviceSettingsScreen.DEVICE_EDIT_SETTINGS,
            DeviceSettingsScreen.DEVICE_NAME_OPTIONS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceSettingsScreen {
        String DEVICE_AUTO_CONNECT = "phone_textview_device_auto_connect";
        String DEVICE_CHARGE_ONLY = "phone_textview_device_charge_only";
        String DEVICE_CONNECT_DEVICE = "phone_textview_device_connect_device";
        String DEVICE_DELETE_DEVICE = "phone_textview_device_delete_device";
        String DEVICE_DELETE_PHONE_DATA = "phone_textview_device_delete_phone_data";
        String DEVICE_DISCONNECT_DEVICE = "phone_textview_device_disconnect_device";
        String DEVICE_DO_NOT_DISTURB = "phone_textview_device_do_not_disturb";
        String DEVICE_DOWNLOAD_DATA = "phone_textview_device_download_data";
        String DEVICE_ENABLE_ANDROID_AUTO = "phone_textview_device_enable_android_auto";
        String DEVICE_ENABLE_APPLE_CARPLAY = "phone_textview_device_enable_apple_carplay";
        String DEVICE_ENABLE_BAIDU_CARLIFE = "phone_textview_device_enable_baidu_carlife";
        String DEVICE_ENABLE_BLUETOOTH = "phone_textview_device_enable_bluetooth";
        String DEVICE_ENABLE_PHONE = "phone_textview_device_enable_phone";
        String DEVICE_MAKE_FAVORITE = "phone_textview_device_make_favorite";
        String SETTING_MAKE_FAVORITE_ONE = "phone_textview_setting_make_favorite_one";
        String SETTING_MAKE_FAVORITE_TWO = "phone_textview_setting_make_favorite_two";
        String SETTINGS = "phone_textview_settings";
        String DEVICE_MAKE_FAVORITE_ONE = "phone_textview_device_make_favorite_one";
        String DEVICE_MAKE_FAVORITE_TWO = "phone_textview_device_make_favorite_two";
        String DEVICE_EDIT_SETTINGS = "phone_textview_device_edit_settings";
        String DEVICE_NAME_OPTIONS = "phone_textview_device_name_options";
    }

    /**
     * Constant to denote all string resource for contact list.
     */
    @StringDef({PhoneBookScreen.CONTACTS,
            PhoneBookScreen.CONTACTS_SELECT,
            PhoneBookScreen.CONTACTS_FAVORITE_ADD_BUTTON,
            PhoneBookScreen.CONTACTS_EMERGENCY_NUMBER,
            PhoneBookScreen.CONTACTS_TOWING_ASSISTANCE,
            PhoneBookScreen.CONTACTS_FAVORITE_ADD_BUTTON_MAX_VALUE,
            PhoneBookScreen.CONTACTS_FAVORITES_HEADER,
            PhoneBookScreen.ADD_CONTACT,
            PhoneBookScreen.CONTACTS_NO_SEARCH_RESULT,
            PhoneBookScreen.CONTACTS_CLEAR_SEARCH_RESULT,
            PhoneBookScreen.CONTACTS_SEARCH_IN_PROGRESS,
            PhoneBookScreen.CONTACTS_KEYBOARD_START,
            PhoneBookScreen.NO_CONTACTS_AVAILABLE,
            PhoneBookScreen.SEARCH,
            PhoneBookScreen.SEARCH_COLON
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBookScreen {
        String CONTACTS = "phone_textview_contacts";
        String CONTACTS_SELECT = "phone_add_contact_widget_title";
        String CONTACTS_FAVORITE_ADD_BUTTON = "phone_textview_contacts_favorite_add_button";
        String CONTACTS_NO_FAV = "phone_contacts_no_favorites";
        String CONTACTS_EMERGENCY_NUMBER = "phone_textview_contacts_emergency_number";
        String CONTACTS_TOWING_ASSISTANCE = "phone_textview_contacts_towing_assistance";
        String CONTACTS_FAVORITES_HEADER = "favorites";
        String CONTACTS_FAVORITE_ADD_BUTTON_MAX_VALUE = "phone_textview_contacts_favorite_add_button_max_value";
        String ADD_CONTACT = "phone_textview_add_contacts";
        String CONTACTS_NO_SEARCH_RESULT = "phone_contacts_no_search_result";
        String CONTACTS_CLEAR_SEARCH_RESULT = "phone_contacts_clear_search_result_button";
        String CONTACTS_SEARCH_IN_PROGRESS = "phone_contacts_search_in_progress";
        String CONTACTS_KEYBOARD_START = "phone_contacts_keyboard_start_button";
        String NO_CONTACTS_AVAILABLE = "phone_no_contacts_available";
        String SEARCH = "phone_search_text";
        String SEARCH_COLON = "phone_search_text_with_colon";
    }

    /**
     * Constant to denote all string resource for contact list.
     */
    @StringDef({WidgetHeader.RECENTS,
            WidgetHeader.DEVICES,
            WidgetHeader.FAVORITES,
            WidgetHeader.PHONE_WIDGET_HEADING
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface WidgetHeader {
        String RECENTS = "phone_widget_header_recents";
        String RECENTS_HEADER = "phone_widget_recents_header";
        String DEVICES = "phone_widget_header_device";
        String FAVORITES = "phone_widget_header_favorites";
        String FAVORITES_HEADER = "phone_widget_favorites_header";
        String PHONE_WIDGET_HEADING = "phone_audio_volume_level";
        String PHONE_NO_PHONE_WIDGET_HEADING = "phone_not_connected_widget_title";
    }

    /**
     * Constant to denote all in Favorite Widget Adapter.
     */
    @StringDef({FavoriteWidgetScreen.CONTACT_TYPE_HOME,
            FavoriteWidgetScreen.CONTACT_TYPE_MOBILE,
            FavoriteWidgetScreen.CONTACT_TYPE_WORK,
            FavoriteWidgetScreen.CONTACT_TYPE_OTHER,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteWidgetScreen {
        String CONTACT_TYPE_HOME = "phone_widget_textview_contact_type_home";
        String CONTACT_TYPE_MOBILE = "phone_widget_textview_contact_type_mobile";
        String CONTACT_TYPE_WORK = "phone_widget_textview_contact_type_work";
        String CONTACT_TYPE_OTHER = "phone_widget_textview_contact_type_other";

    }

    /**
     * Constant to denote all string resource for dnd settings screen.
     */
    @StringDef({DndSettingsScreen.DND_AUTO_REPLY_BOTH,
            DndSettingsScreen.DND_AUTO_REPLY_CALL,
            DndSettingsScreen.DND_AUTO_REPLY_MESSAGE_CUSTOM,
            DndSettingsScreen.DND_AUTO_REPLY_MESSAGE_DEFAULT,
            DndSettingsScreen.DND_AUTO_REPLY_TEXT,
            DndSettingsScreen.DND_SETTINGS,
            DndSettingsScreen.DND_SETTINGS_AUTO_REPLY_MESSAGE_TYPE,
            DndSettingsScreen.DND_SETTINGS_AUTO_REPLY_TYPE,
            DndSettingsScreen.DND_SETTINGS_AUTO_TEXT_REPLY,
            DndSettingsScreen.DND_SETTINGS_DO_NOT_DISTURB_MODE,
            DndSettingsScreen.SWITCH_ON,
            DndSettingsScreen.SWITCH_OFF
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DndSettingsScreen {
        String DND_AUTO_REPLY_BOTH = "phone_radiobutton_dnd_auto_reply_both";
        String DND_AUTO_REPLY_CALL = "phone_radiobutton_dnd_auto_reply_call";
        String DND_AUTO_REPLY_MESSAGE_CUSTOM = "phone_radiobutton_dnd_auto_reply_message_custom";
        String DND_AUTO_REPLY_MESSAGE_DEFAULT = "phone_radiobutton_dnd_auto_reply_message_default";
        String DND_AUTO_REPLY_TEXT = "phone_radiobutton_dnd_auto_reply_text";
        String DND_SETTINGS = "phone_textview_dnd_settings";
        String DND_SETTINGS_TITLE = "phone_textview_device_do_not_disturb";
        String DND_SETTINGS_AUTO_REPLY_MESSAGE_TYPE = "phone_textview_dnd_setting_auto_reply_message_type";
        String DND_SETTINGS_AUTO_REPLY_TYPE = "phone_textview_dnd_setting_auto_reply_type";
        String DND_SETTINGS_AUTO_TEXT_REPLY = "phone_textview_dnd_setting_auto_text_reply";
        String DND_SETTINGS_DO_NOT_DISTURB_MODE = "phone_textview_dnd_setting_do_not_disturb_mode";
        String SWITCH_ON = "phone_customswitch_switch_on";
        String SWITCH_OFF = "phone_customswitch_switch_off";
    }

    /**
     * Constant to denote all string resource for dnd custom message.
     */
    @StringDef({DndCustomMessage.DND_SETTINGS_CUSTOM_MESSAGE,
            DndCustomMessage.TAG_DND_CUSTOM_MESSAGE_FRAGMENT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DndCustomMessage {
        String DND_SETTINGS_CUSTOM_MESSAGE = "phone_textview_dnd_setting_custom_message";
        String TAG_DND_CUSTOM_MESSAGE_FRAGMENT = "phone_textview_tag_dnd_custom_message_fragment";
    }

    /**
     * Constant to denote all string resource for dnd default message.
     */
    @StringDef({DndDefaultMessage.DND_AUTO_REPLY_DEFAULT_MESSAGE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DndDefaultMessage {
        String DND_AUTO_REPLY_DEFAULT_MESSAGE = "phone_dnd_default_message";
    }

    /**
     * Constant to denote all string resource for missed call messages on dnd mode.
     */
    @StringDef({MissedCallCountOnDndMode.MISSED_CALL_COUNT_ONE,
            MissedCallCountOnDndMode.MISSED_CALL_COUNT_MORE_THAN_ONE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MissedCallCountOnDndMode {
        String MISSED_CALL_COUNT_ONE = "phone_textview_missed_call_count_one_on_dnd_mode";
        String MISSED_CALL_COUNT_MORE_THAN_ONE =
                "phone_textview_missed_call_count_more_than_one_on_dnd_mode";
    }

    /**
     * Constant to denote all string resource for delete device.
     */
    @StringDef({DeleteDevice.DELETE_DEVICE_HEADER_TEXT,
            DeleteDevice.DELETE_DEVICE_MSG_TEXT,
            DeleteDevice.DELETE_DEVICE_SUB_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeleteDevice {
        String DELETE_DEVICE_HEADER_TEXT = "phone_textview_delete_device_header_text";
        String DELETE_DEVICE_MSG_TEXT = "phone_textview_delete_device_msg_text";
        String DELETE_DEVICE_SUB_TEXT = "phone_textview_delete_device_sub_text";
    }

    /**
     * Constant to denote all string resource for disconnect device.
     */
    @StringDef({DisconnectDevice.DISCONNECT_DEVICE_HEADER_TEXT,
            DisconnectDevice.DISCONNECT_DEVICE_MSG_TEXT,
            DisconnectDevice.DISCONNECT_DEVICE_SUB_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DisconnectDevice {
        String DISCONNECT_DEVICE_HEADER_TEXT = "phone_textview_disconnect_device_header_text";
        String DISCONNECT_DEVICE_MSG_TEXT = "phone_textview_disconnect_device_msg_text";
        String DISCONNECT_DEVICE_SUB_TEXT = "phone_textview_disconnect_device_sub_text";
    }

    /**
     * Constant to denote all string resource for download data.
     */
    @StringDef({DownloadData.DOWNLOAD_DATA_HEADER_TEXT,
            DownloadData.DOWNLOAD_DATA_MSG_TEXT, DownloadData.PHONEBOOK_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DownloadData {

        String DOWNLOAD_DATA_HEADER_TEXT = "phone_textview_download_data_header_text";
        String DOWNLOAD_DATA_MSG_TEXT = "phone_textview_download_data_msg_text";
        String PHONEBOOK_TEXT = PHONE_TABVIEW_PHONEBOOK;
    }

    /**
     * Constant to denote all string resource for delete phone data.
     */
    @StringDef({DeletePhoneData.DELETE_PHONE_DATA_HEADER_TEXT,
            DeletePhoneData.DELETE_PHONE_DATA_MSG_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeletePhoneData {
        String DELETE_PHONE_DATA_HEADER_TEXT = "phone_textview_delete_phone_data_header_text";
        String DELETE_PHONE_DATA_MSG_TEXT = "phone_textview_delete_phone_data_msg_text";
    }

    /**
     * Constant to denote all string resource for warning dialog.
     */
    @StringDef({WarningDialog.OK_TXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface WarningDialog {
        String OK_TXT = "phone_textview_ok_txt";
    }

    /**
     * Constant to denote all string resource for device manager screen.
     */
    @StringDef({DeviceList.DO_NOT_DISTURB,
            DeviceList.ENABLE_TWO_ACTIVE_PHONES,
            DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceList {
        String DO_NOT_DISTURB = "phone_Do_not_disturb_all";
        String ENABLE_TWO_ACTIVE_PHONES = "phone_Enable_Two_Active_Phones";
        String DEFAULT_BLUETOOTH_DEVICE_NAME = "phone_Bluetooth";
        String ENABLE_TWO_ACTIVE_PHONES_EPF = "vf_text_enable_two_active_phones";
    }

    /**
     * String constant for PhoneBook Screen
     */
    public static final String CONTACTS = "phone_contacts";

    //Voice Recognition start
    public static final String VOICE_RECOGNITION_STARTED_TEXT = "phone_textview_voice_recognition_started_text";
    //Voice Recognition end


    //Voice Recognition PopupDialog start
    public static final String OK = "OK";
    //Voice Recognition PopupDialog end

    /**
     * Constant to denote phone number category type.
     */
    @StringDef({CategoryType.TYPE_HOME,
            CategoryType.TYPE_MOBILE,
            CategoryType.TYPE_WORK,
            CategoryType.TYPE_OTHER,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CategoryType {
        String TYPE_HOME = "phone_type_home";
        String TYPE_MOBILE = "phone_type_mobile";
        String TYPE_WORK = "phone_type_work";
        String TYPE_OTHER = "phone_type_other";
    }

    /**
     * Constant to denote search for devices constants
     */
    @StringDef({SearchForDevices.TYPE_SEARCH_FOR_DEVICE,
            SearchForDevices.TYPE_PLEASE_WAIT,
            SearchForDevices.TYPE_MAKE_SURE_VISIBLE,
            SearchForDevices.TYPE_DEVICE_FOUND,
            SearchForDevices.TYPE_SELECT_DEVICE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SearchForDevices {
        String TYPE_SEARCH_FOR_DEVICE = "phone_title_search_for_devices";
        String TYPE_PLEASE_WAIT = "phone_title_please_wait";
        String TYPE_MAKE_SURE_VISIBLE = "phone_title_make_sure_visible";
        String TYPE_DEVICE_FOUND = "phone_title_device_found";
        String TYPE_SELECT_DEVICE = "phone_title_select_device";

    }


    /**
     * Constant to denote DD keypad .
     */
    @StringDef({DdWarningMessage.KEYPAD_TEXT,
            DdWarningMessage.KEYPAD_WARNING,
            DdWarningMessage.COMMON_WARNING,
            DdWarningMessage.DD_BUTTON_OK
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DdWarningMessage {
        String KEYPAD_TEXT = "phone_textview_dd_keypad";
        String KEYPAD_WARNING = "phone_textview_dd_keypad_warning";
        String COMMON_WARNING = "phone_textview_dd_common_warning";
        String DD_BUTTON_OK = "phone_second_phone_button_ok";
    }

    /**
     * Constants to denote phone widget Strings.
     */
    @StringDef({PhoneWidget.NO_RECENTS,
            PhoneWidget.WIDGET_DUMMY_VALUE,
            PhoneWidget.NO_DEVICES_MESSAGE,
            PhoneWidget.ADD_DEVICE,
            PhoneWidget.HEADER_RECENTS,
            PhoneWidget.HEADER_FAVORITES,
            PhoneWidget.HEADER_CALL,
            PhoneWidget.DEVICES,
            PhoneWidget.NO_PHONE_CONNECTED_MESSAGE,
            PhoneWidget.LOADING_MESSAGE,
            PhoneWidget.WIDGET_NO_PHONE_CONNECTED_MESSAGE,
            PhoneWidget.WIDGET_CAR_PLAY_CONNECTED_MESSAGE,
            PhoneWidget.CAR_PLAY,
            PhoneWidget.WIDGET_END_CALL,
            PhoneWidget.WIDGET_NO_PHONE_CONNECTED_DEVICE,
            PhoneWidget.WIDGET_SINGLE_CALL_JOIN,
            PhoneWidget.WIDGET_SINGLE_CALL_SWAP,
            PhoneWidget.NO_FAVORITES

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneWidget {
        String NO_RECENTS = "phone_widget_textview_no_recents_message_text";
        String WIDGET_DUMMY_VALUE = "phone_widget_textview_widget_dummy_value";
        String NO_DEVICES_MESSAGE = "phone_widget_textview_default_message";
        String ADD_DEVICE = "phone_widget_button_add_device_plus_text";
        String DEVICES = "phone_widget_button_devices_text";
        String HEADER_RECENTS = "phone_widget_textview_header_recent";
        String HEADER_FAVORITES = "phone_widget_textview_header_favorites";
        String HEADER_CALL = "phone_widget_textview_header_call";
        String NO_PHONE_CONNECTED_MESSAGE = "phone_widget_textview_no_phone_message";
        String LOADING_MESSAGE = "phone_widget_textview_loading_message";
        String WIDGET_NO_PHONE_CONNECTED_MESSAGE = "phone_widget_textview_no_phones_connected_message";
        String WIDGET_CAR_PLAY_CONNECTED_MESSAGE = "phone_widget_textview_carplay_connected_message_text";
        String CAR_PLAY = "phone_widget_button_carplay";
        String WIDGET_END_CALL = "phone_widget_end_call";
        String WIDGET_NO_PHONE_CONNECTED_DEVICE = "phone_widget_button_device_manager";
        String WIDGET_SINGLE_CALL_JOIN = "Join";
        String WIDGET_SINGLE_CALL_SWAP = "Swap";
        String NO_FAVORITES = "phone_no_favorite_contacts";
    }

    /**
     * Constants to denote phone widget Strings.
     */
    @IntDef({PhoneWidgetStringRefs.NO_RECENTS,
            PhoneWidgetStringRefs.NO_DEVICES_MESSAGE,
            PhoneWidgetStringRefs.ADD_DEVICE,
            PhoneWidgetStringRefs.HEADER_RECENTS,
            PhoneWidgetStringRefs.HEADER_FAVORITES,
            PhoneWidgetStringRefs.DEVICES,
            PhoneWidgetStringRefs.LOADING_MESSAGE,
            PhoneWidgetStringRefs.WIDGET_NO_PHONE_CONNECTED_MESSAGE,
            PhoneWidgetStringRefs.WIDGET_CAR_PLAY_CONNECTED_MESSAGE,
            PhoneWidgetStringRefs.CAR_PLAY,
            PhoneWidgetStringRefs.WIDGET_NO_PHONE_CONNECTED_DEVICE,
            PhoneWidgetStringRefs.NO_FAVORITES

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneWidgetStringRefs {
        int NO_RECENTS = hmi.common.resources.R.string.phone_widget_textview_no_recents_message_text;
        int NO_DEVICES_MESSAGE = hmi.common.resources.R.string.phone_widget_textview_default_message;
        int ADD_DEVICE = hmi.common.resources.R.string.phone_widget_button_add_device_plus_text;
        int DEVICES = hmi.common.resources.R.string.phone_widget_button_devices_text;
        int HEADER_RECENTS = hmi.common.resources.R.string.phone_widget_textview_header_recent;
        int HEADER_FAVORITES = hmi.common.resources.R.string.phone_widget_textview_header_favorites;
        int LOADING_MESSAGE = hmi.common.resources.R.string.phone_widget_textview_loading_message;
        int WIDGET_NO_PHONE_CONNECTED_MESSAGE
                = hmi.common.resources.R.string.phone_widget_textview_no_phones_connected_message;
        int WIDGET_CAR_PLAY_CONNECTED_MESSAGE
                = hmi.common.resources.R.string.phone_widget_textview_carplay_connected_message_text;
        int CAR_PLAY = hmi.common.resources.R.string.phone_widget_button_carplay;
        int WIDGET_NO_PHONE_CONNECTED_DEVICE = hmi.common.resources.R.string.vf_text_device_manager;
        int NO_FAVORITES = hmi.common.resources.R.string.phone_no_favorite_contacts;
    }

    /**
     * Constant to denote all string resource for two button popup.
     */
    @StringDef({TwoButtonPopup.COM_MESSAGE,
            TwoButtonPopup.COM_AUDIO_MESSAGE,
            TwoButtonPopup.YES,
            TwoButtonPopup.NO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TwoButtonPopup {
        String COM_MESSAGE = "phone_textview_message";
        String COM_AUDIO_MESSAGE = "phone_audio_textview_message";
        String COM_AA_MESSAGE = "phone_aa_textview_message";
        String COM_CP_MESSAGE = "phone_cp_textview_message";
        String YES = "phone_button_yes";
        String NO = "phone_button_no";
    }


    /**
     * Constant to denote all string resource for favorite limit popups.
     */
    @StringDef({FavoriteLimit.MESSAGE,
            FavoriteLimit.OK
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteLimit {
        String MESSAGE = PhoneBookScreen.CONTACTS_FAVORITE_ADD_BUTTON_MAX_VALUE;
        String OK = "phone_favorite_limit_button_ok";
    }

    /**
     * Constant to denote all string resource for feature not support popup for DND
     */
    @StringDef({DndPopup.MESSAGE,
            DndPopup.SUB_MESSAGE,
            DndPopup.OK,
            DndPopup.MESSAGE_MULTIDEVICE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DndPopup {
        String MESSAGE = "phone_textview_dnd_message";
        String SUB_MESSAGE = "phone_subtextview_dnd_message";
        String OK = "phone_button_dnd_ok";
        String MESSAGE_MULTIDEVICE = "phone_textview_dnd_message_multidevice";
    }

    /**
     * Constant to denote all string resource for Phonebook limit popups.
     */
    @StringDef({Phonebook.MESSAGE,
            Phonebook.OK,
            Phonebook.TITLE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Phonebook {
        String MESSAGE = "phone_phonebook_textview_message";
        String OK = "phone_phonebook_button_ok";
        String TITLE = PHONE_TABVIEW_PHONEBOOK;
    }

    /**
     * Constant to denote all string resource for edit favorite number.
     */
    @StringDef({EditEmergencyTow.MESSAGE_EDIT,
            EditEmergencyTow.MESSAGE_RESET,
            EditEmergencyTow.DONE_TEXT,
            EditEmergencyTow.EDIT_NUMBER_TEXT,
            EditEmergencyTow.EMERGENCY_OPTIONS,
            EditEmergencyTow.EMERGENCY_OPTIONS_TITLE,
            EditEmergencyTow.TOWING_OPTIONS_TITLE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EditEmergencyTow {
        String MESSAGE_EDIT = "phone_emergency_tow_edit_number";
        String EMERGENCY_OPTIONS = "phone_emergency_options";
        String EMERGENCY_OPTIONS_TITLE = "phone_emergency_options_title";
        String TOWING_OPTIONS_TITLE = "phone_towing_options_title";
        String MESSAGE_RESET = "phone_emergency_tow_reset_to_default";
        String DONE_TEXT = "phone_emergency_tow_dialer_done";
        String EDIT_NUMBER_TEXT = "phone_emergency_tow_dialpad_edit_number";
    }


    /**
     * Constant to denote all string resource for reset to default favorite number.
     */
    @StringDef({ResetToDefFavorite.MESSAGE,
            ResetToDefFavorite.TITLE,
            ResetToDefFavorite.YES,
            ResetToDefFavorite.CANCEL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ResetToDefFavorite {
        String TITLE = "phone_reset_to_default_textview_title";
        String MESSAGE = "phone_reset_to_default_textview_message";
        String YES = "phone_reset_button_yes";
        String CANCEL = "phone_reset_button_cancel";
    }

    /**
     * Constant to denote all string resource for device un available popup.
     */
    @StringDef({DeviceUnAvailable.MESSAGE,
            DeviceUnAvailable.TITLE,
            DeviceUnAvailable.OK,
            DeviceUnAvailable.NO_PHONE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceUnAvailable {
        String TITLE = "phone_device_un_available_textview_title";
        String MESSAGE = "phone_device_un_available_textview_message";
        String OK = "phone_device_un_available_button_ok";
        String NO_PHONE_TEXT = "no_phone_is_connected";
    }

    /**
     * Constant to denote all string resource for PU0540.
     */
    @StringDef({VrDeviceUnAvailable.VR_NO_PHONE_CONNECTED_TXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VrDeviceUnAvailable {
        String VR_NO_PHONE_CONNECTED_TXT = "projection_no_phone_connect_txt";
    }

    /**
     * Constants to make a call shortcut strings.
     */
    @StringDef({MakeACallShortcut.POPUP_TEXT,
            MakeACallShortcut.HEADER_TEXT,
            MakeACallShortcut.NO_DEVICES_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MakeACallShortcut {
        String POPUP_TEXT = "phone_call_shortcut_popup_text";
        String HEADER_TEXT = "phone_call_shortcut_header_text";
        String NO_DEVICES_TEXT = "phone_call_shortcut_no_devices_text";

    }

    /*
     * Constant to denote all string resource for end call and dial popups.
     */
    @StringDef({EndCallAndDial.MESSAGE,
            EndCallAndDial.YES,
            EndCallAndDial.NO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EndCallAndDial {
        String MESSAGE = "phone_end_call_and_dial_textview_message";
        String YES = "phone_end_call_and_dial_button_yes";
        String NO = "phone_end_call_and_dial_button_no";
    }

    /**
     * Constant to denote contact info screen title.
     */
    public static final String CONTACT_INFO = "phone_contact_info";

    /**
     * Text strings for popups
     */
    @StringDef({TransferPopup.BUTTON_WAIT,
            TransferPopup.BUTTON_YES,
            TransferPopup.LAUNCH_AA,
            TransferPopup.LAUNCH_CP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TransferPopup {
        String LAUNCH_AA = "phone_transfer_popup_launch_aa";
        String LAUNCH_CP = "phone_transfer_popup_launch_cp";
        String BUTTON_YES = "phone_transfer_popup_button_yes";
        String BUTTON_WAIT = "phone_transfer_popup_button_wait";
    }

    /**
     * Text strings for popups
     */
    @StringDef({
            TransferPopupnotification.LAUNCH_AA,
            TransferPopupnotification.LAUNCH_CP})
    @Retention(RetentionPolicy.SOURCE)
    public @interface TransferPopupnotification {
        String LAUNCH_AA = "phone_transfer_popup_launch_aa_notification";
        String LAUNCH_CP = "phone_transfer_popup_launch_cp_notification";

    }



    /**
     * Text strings for popups
     */
    @StringDef({SwitchPopup.BUTTON_NO,
            SwitchPopup.BUTTON_YES,
            SwitchPopup.LAUNCH_AA,
            SwitchPopup.MESSAGE_SUB,
            SwitchPopup.LAUNCH_CP,
            SwitchPopup.MESSAGE_AA,
            SwitchPopup.MESSAGE_CP,
            SwitchPopup.LAUNCH_AA_NEW,
            SwitchPopup.LAUNCH_CP_NEW,
            SwitchPopup.MESSAGE,
            SwitchPopup.MESSAGE_SUB_NEW})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SwitchPopup {
        String LAUNCH_AA = "phone_switch_popup_text_start_aa";
        String LAUNCH_CP = "phone_switch_popup_text_start_cp";
        String MESSAGE_SUB = "phone_switch_popup_text_start_aa_subtext";
        String BUTTON_YES = "phone_switch_popup_text_start_button_yes";
        String BUTTON_NO = "phone_switch_popup_text_start_button_no";
        String MESSAGE_AA = "phone_switch_popup_text_android_auto";
        String MESSAGE_CP = "phone_switch_popup_text_carplay";
        String LAUNCH_AA_NEW = "phone_switch_popup_text_start_android_auto";
        String LAUNCH_CP_NEW = "phone_switch_popup_text_start_carplay";
        String MESSAGE_SUB_NEW = "phone_switch_popup_text_start_sub_message";
        String MESSAGE = "phone_projection_switch_popup_message";
    }

    /**
     * Text strings for Projection error popups
     */
    @StringDef({ProjectionConnectionErrorPopup.MESSAGE_ANDROID_AUTO,
            ProjectionConnectionErrorPopup.MESSAGE_CARPLAY,
            ProjectionConnectionErrorPopup.MESSAGE_TITLE,
            ProjectionConnectionErrorPopup.POPUP_CARPLAY,
            ProjectionConnectionErrorPopup.POPUP_ANDROID_AUTO,
            ProjectionConnectionErrorPopup.OK})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionConnectionErrorPopup {
        String MESSAGE_CARPLAY = "phone_connection_error_message_carplay";
        String POPUP_CARPLAY = "phone_connection_error_popup_carplay";
        String POPUP_ANDROID_AUTO = "phone_connection_error_popup_android_auto";
        String MESSAGE_ANDROID_AUTO = "phone_connection_error_message_android_auto";
        String MESSAGE_TITLE = "phone_device_un_available_textview_title";
        String OK = "phone_connection_error_button_ok";
    }

    /**
     * Constant to denote all string resource for phonebook download popups.
     */
    @StringDef({PhonebookDownload.MESSAGE,
            PhonebookDownload.DOWNLOAD_TEXT,
            PhonebookDownload.UPDATE_TEXT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhonebookDownload {
        String MESSAGE = "phone_phonebook_download_textview_message";
        String DOWNLOAD_TEXT = "phone_phonebook_download_text";
        String UPDATE_TEXT = "phone_phonebook_update_text";
        String SEARCH_TEXT = "phone_search_text";
    }

    /**
     * Constant to denote all string resource for delete phone popups.
     */
    @StringDef({DeletePhonePopUp.MESSAGE,
            DeletePhonePopUp.TITLE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeletePhonePopUp {
        String TITLE = "phone_textview_delete_device_popup_header_text";
        String MESSAGE = "phone_textview_delete_device_popup_msg_text";
        String MESSAGE_MAX_REACHED = "phone_textview_delete_max_reached_device_popup_msg_text";
    }

    /**
     * Constant to denote all string resource for PU0047Popup.
     */
    @StringDef({PU0047Popup.MESSAGE,
            PU0047Popup.YES,
            PU0047Popup.NO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PU0047Popup {
        String MESSAGE = "phone_textview_PU0047_message";
        String YES = "phone_button_PU0047_yes";
        String NO = "phone_button_PU0047_no";
    }

    /**
     * Constant to denote call end notification
     */
    @StringDef({ProjectionSecondaryMessage.TEXT_ANDROID,
            ProjectionSecondaryMessage.TEXT_CARPLAY
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionSecondaryMessage {
        String TEXT_ANDROID = "phone_text_android_auto";
        String TEXT_CARPLAY = "phone_text_apple_carplay";
    }

    /**
     * Constant to denote call end notification
     */
    @StringDef({CallEndNotification.MESSAGE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CallEndNotification {
        String MESSAGE = "phone_textview_call_end";
    }

    /**
     * Constant to denote all string resource for phonebook download complete popup.
     */
    @StringDef({PhoneBookDownloadComplete.MESSAGE,
            PhoneBookDownloadComplete.TITLE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PhoneBookDownloadComplete {
        String MESSAGE = "phone_phonebook_download_complete_textview_message";
        String TITLE = "phone_phonebook_download_complete_textview_title";
    }

    /*
     * Constant to denote all string resource for favorite limit popups.
     */
    @StringDef({FavoriteConfirmation.FAVORITE,
            FavoriteConfirmation.OK,
            FavoriteConfirmation.UN_FAVORITE,
            FavoriteConfirmation.UNDO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FavoriteConfirmation {
        String FAVORITE = "phone_favorite_confirmation_textview_message";
        String UN_FAVORITE = "phone_unfavorite_confirmation_success_textview_message";
        String OK = "phone_favorite_confirmation_button_ok";
        String UNDO = "phone_favorite_confirmation_button_undo";
    }

    /**
     * Constant to denote all string resource for PowerModePopup.
     */
    @StringDef({PowerModePopup.POWER_OFF_TITLE,
            PowerModePopup.POWER_OFF_MESSAGE,
            PowerModePopup.CANT_POWER_OFF_MESSAGE,
            PowerModePopup.OK,
            PowerModePopup.YES,
            PowerModePopup.NO
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerModePopup {
        String POWER_OFF_TITLE = "phone_power_mode_popup_poweroff_title";
        String POWER_OFF_MESSAGE = "phone_power_mode_popup_poweroff_message";
        String CANT_POWER_OFF_MESSAGE = "phone_power_mode_popup_cant_poweroff_message";
        String OK = "phone_power_mode_popup_button_ok";
        String YES = "phone_power_mode_popup_button_yes";
        String NO = "phone_power_mode_popup_button_no";
    }

    /**
     * Constant to denote all string resource for no paired screen
     */
    @StringDef({AddText.NO_CONNECTED_TEXT,
            AddText.NO_PAIRED_TEXT
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface AddText {
        String NO_CONNECTED_TEXT = "phone_no_connected_text";
        String NO_PAIRED_TEXT = "phone_no_paired_text";
    }

    /**
     * Text strings for Projection error popups
     */
    @StringDef({DeviceManagerInfoPopup.OK,
            DeviceManagerInfoPopup.DEVICE_MANAGER_INFO})
    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceManagerInfoPopup {
        String OK = "phone_device_manager_info_button_ok";
        String DEVICE_MANAGER_INFO = "device_manager_info";
    }


    /**
     * Text strings for Emergency call popups
     */
    @StringDef({EmergencyCallPopup.EMERGENCY_CALL,
            EmergencyCallPopup.EMERGENCY_CALL_SOS,
            EmergencyCallPopup.EMERGENCY_CALL_SOS_SEC_TXT,
            EmergencyCallPopup.EMERGENCY_ASSIST_CALL,
            EmergencyCallPopup.EMERGENCY_CALL_ASSIST,
            EmergencyCallPopup.EMERGENCY_CALL_ASSIST_SEC_TXT,
            EmergencyCallPopup.EMERGENCY_CALL_HELP,
            EmergencyCallPopup.EMERGENCY_CALL_HELP_SEC_TXT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface EmergencyCallPopup {
        String EMERGENCY_CALL = "phone_emergency_call";
        String EMERGENCY_CALL_SOS = "phone_sos_emergency_call";
        String EMERGENCY_CALL_SOS_SEC_TXT = "phone_sos_emergency_call_second_text";
        String EMERGENCY_ASSIST_CALL = "phone_assist_call";
        String EMERGENCY_CALL_ASSIST = "phone_assist_emergency_call";
        String EMERGENCY_CALL_ASSIST_SEC_TXT = "phone_assist_emergency_call_second_text";
        String EMERGENCY_CALL_HELP = "phone_help_emergency_call";
        String EMERGENCY_CALL_HELP_SEC_TXT = "phone_help_emergency_call_second_text";
    }

    /**
     ** Text strings for Siri Popups
     */
    @StringDef({SiriPopup.SIRI_RECOGNIZE_TITLE,
            SiriPopup.SIRI_RECOGNIZE_TEXT,
            SiriPopup.SIRI_READY_TITLE,
            SiriPopup.SIRI_READY_TEXT,
            SiriPopup.SIRI_NOT_AVAILABLE_TITLE,
            SiriPopup.SIRI_NOT_AVAILABLE_TEXT,
            SiriPopup.SIRI_RECOGNIZE_SEC_TEXT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SiriPopup {
        String SIRI_RECOGNIZE_TITLE = "phone_siri_recognize_title";
        String SIRI_RECOGNIZE_TEXT = "phone_siri_recognize_text";
        String SIRI_READY_TITLE = "phone_siri_ready_title";
        String SIRI_READY_TEXT = "phone_siri_ready_text";
        String SIRI_NOT_AVAILABLE_TITLE = "phone_siri";
        String SIRI_NOT_AVAILABLE_TEXT = "phone_siri_not_available";
        String SIRI_RECOGNIZE_SEC_TEXT = "phone_siri_recognize_sec_text";
    }

    /**
     ** Text strings for Maximum Paired Device Popups
     */
    @StringDef({MaximumPairedPopup.MAX_PAIRED_DEVICE_HEADER_TEXT,
            MaximumPairedPopup.MAX_PAIRED_DEVICE_TITLE1_TEXT,
            MaximumPairedPopup.MAX_PAIRED_DEVICE_TITLE2_TEXT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface MaximumPairedPopup {
        String MAX_PAIRED_DEVICE_HEADER_TEXT = "phone_max_paired_device_header_text";
        String MAX_PAIRED_DEVICE_TITLE1_TEXT = "phone_max_paired_device_title1";
        String MAX_PAIRED_DEVICE_TITLE2_TEXT = "phone_max_paired_device_title2";
    }

    /**
     * Constant to denote contact info screen title.
     */
    public static final String DRAWABLE = "drawable";

    /**
     * Constant to denote missed call notification.
     */
    public static final String NOTIFICATION_CONST_MISSED_CALLS = "phone_notification_missed_calls";

    /**
     * Constant of device name and missed call text for 8.4 when multi phone connected.
     */
    public static final String MULTI_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_8_4
            = "phone_device_name_missed_call_text_1";

    /**
     * Constant of device name and missed call text for 10.1 when multi phone connected.
     */
    public static final String MULTI_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_10_1
            = "phone_device_name_missed_call_text_2";

    /**
     * Constant of device name and missed call text for 8.4 when single phone connected.
     */
    public static final String SINGLE_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_8_4
            = "phone_device_name_missed_call_text_3";

    /**
     * Constant of device name and missed call text for 10.1 when single phone connected.
     */
    public static final String SINGLE_CONNECTED_DEVICE_NAME_AND_MISSED_CALL_TEXT_10_1
            = "phone_device_name_missed_call_text_4";

    /**
     * Constant to denote missed call notification with missed call count.
     */
    public static final String NOTIFICATION_CONST_MISSED_CALLS_COUNT = "phone_notification_missed_calls_count";

    /**
     * Constant to denote abc jump.
     */
    public static final String PHONE_BOOK_ABC_JUMP = "phone_text_view_abc_jump";
    public static final String SWITCH_PROJECTION_CONN_CARPLAY = "phone_popup_switch_connection_end_carplay";
    public static final String SWITCH_PROJECTION_CONN_ANDROID_AUTO = "phone_popup_switch_connection_end_androidauto";
    public static final String SWITCH_PROJECTION_CONN_CARLIFE = "phone_popup_switch_connection_end_carlife";
    public static final String DISCONN_PROJECTION_ANDROID_AUTO = "phone_text_disconnect_aa";
    public static final String DISCONN_PROJECTION_CARPLAY = "phone_text_disconnect_cp";

    /**
     * Constant to denote two active phone text
     */
    public static final String TWO_ACTIVE_PHONE = "phone_text_two_active_phones";

    /**
     * Constant to denote go to device manager text
     */
    public static final String GO_TO_DEVICE_MANAGER = "phone_go_to_device_manager";

    /**
     * Constant to denote device manager title
     */
    public static final String DEVICE_MANAGER_TITLE = "app_drawer_content_device_manager_name";

    /**
     * Constant indicates empty device status.
     *
     */
    public static final String EMPTY_DEVICE_STATUS = "";

    /**
     * Constant to denote resource package
     */
    public static final String RESOURCE_PACKAGE = "hmi.common.resources";

    /**
     * Constant to denote resource type
     */
    public static final String RESOURCE_TYPE = "drawable";

    /**
     * @brief Constant for the device manager setting text
     */
    public static final String DEVICE_MANAGER_SETTING_TEXT = "device_manager_setting_text";
    public static final String PHONE_PHONEBOOK_DOWNLOAD_TEXT = "phone_phonebook_download_text";
    public static final String PHONE_PHONEBOOK_UPDATE_TEXT = "phone_phonebook_update_text";
    public static final String PHONE_TYPE_OTHER = "phone_type_other";
    public static final String PHONE_TYPE_HOME = "phone_type_home";
    public static final String PHONE_TYPE_MOBILE = "phone_type_mobile";
    public static final String  PHONE_TYPE_WORK = "phone_type_work";
    public static final String PHONE_PHONEBOOK_DOWNLOAD_COMPLETE_TEXTVIEW_TITLE
            = "phone_phonebook_download_complete_textview_title";
    public static final String PHONE_PHONEBOOK_DOWNLOAD_COMPLETE_TEXTVIEW_MESSAGE
            = "phone_phonebook_download_complete_textview_message";
    public static final String  PHONE_FAVORITE_CONFIRMATION_BUTTON_UNDO
            = "phone_favorite_confirmation_button_undo";
    public static final String PHONE_FAVORITE_CONFIRMATION_TEXTVIEW_MESSAGE
            = "phone_favorite_confirmation_textview_message";
    public static final String PHONE_CARLIFE_NO_PHONE_CONNECTED = "phone_carlife_no_phone_connected";
    public static final String PHONE_CARLIFE_RECONNECT = "phone_carlife_reconnect";
    public static final String PHONE_CARLIFE_EXIT = "phone_carlife_exit";
    public static final String PHONE_CARLIFE_HELP = "phone_carlife_help";
    public static final String CONNECTING_ANIMATION_COLOR = "color_list_item_fg_text_color_2";
    public static final String PHONE_NO_PROJECTION_DEVICES = "phone_no_projection_devices";
    public static final String PHONE_NO_PROJECTION_DEVICES_SUB = "phone_no_projection_devices_sub";

    /**
     * @brief Constructor for PhoneStringConstants.
     */
    public PhoneStringConstants() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }
}

