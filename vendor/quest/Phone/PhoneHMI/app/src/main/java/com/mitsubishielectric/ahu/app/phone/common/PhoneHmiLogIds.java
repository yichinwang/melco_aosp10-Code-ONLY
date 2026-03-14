/**
 * @file PhoneHmiLogIds.java
 * @brief This class is for saving Log IDs for Phone HMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.common;

/**
 * @brief This class is used for saving Log ID's for Phone HMI.
 */
public class PhoneHmiLogIds {

    /**
     * Log dog id for Phone ranges from 1001 and 2500.
     */
    private static final int PHONE_HMI_HEADER_ID_START = 1000;
    /**
     * Log dog id start for Gen3
     */
    private static final int GEN3_HEADER_ID_START = 12000;

    /**
     * Log dog id start for Gen4
     */
    private static final int GEN4_HEADER_ID_START = 20000;


    /**
     * variable to represent device connection status.
     */
    public static final int PHONE_DEVICE_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 1;
    /**
     * variable to represent device profile type.
     */
    public static final int PHONE_DEVICE_PROFILE_TYPE = PHONE_HMI_HEADER_ID_START + 2;
    /**
     * variable to represent device connection progress status.
     */
    public static final int PHONE_DEVICE_CONNECTION_PROGRESS_STATUS = PHONE_HMI_HEADER_ID_START + 3;
    /**
     * variable to represent the connected device id.
     */
    public static final int PHONE_CONNECTED_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 4;
    /**
     * variable to represent the last viewed screen id.
     */
    public static final int PHONE_SET_LAST_VIEWED_SCREEN_ID = PHONE_HMI_HEADER_ID_START + 5;
    /**
     * variable to represent the last viewed screen id.
     */
    public static final int PHONE_GET_LAST_VIEWED_SCREEN_ID = PHONE_HMI_HEADER_ID_START + 6;
    /**
     * variable to represent device data list size.
     */
    public static final int PHONE_DEVICE_DATA_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 7;
    /**
     * variable to represent phone ssp complete status.
     */
    public static final int PHONE_SSP_COMPLETE_STATUS = PHONE_HMI_HEADER_ID_START + 8;
    /**
     * variable to represent phone ssp pair code.
     */
    public static final int PHONE_SSP_PAIR_CODE = PHONE_HMI_HEADER_ID_START + 9;
    /**
     * variable to represent sorted connected device list size.
     */
    public static final int PHONE_SORTED_CONNECTED_DEVICE_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 10;
    /**
     * variable to represent device unhandled profile.
     */
    public static final int PHONE_DEVICE_UNHANDLED_PROFILE = PHONE_HMI_HEADER_ID_START + 11;
    /**
     * variable to represent that unsorted connected device list is empty.
     */
    public static final int PHONE_UNSORTED_DEVICE_DATA_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 12;
    /**
     * variable to represent that sorted connected device list is empty.
     */
    public static final int PHONE_SORTED_DEVICE_DATA_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 13;
    /**
     * variable to represent that car life projection and android auto is not available.
     */
    public static final int PHONE_CAR_LIFE_AND_ANDROID_AUTO_PROJECTION_NOT_AVAILABLE = PHONE_HMI_HEADER_ID_START + 15;
    /**
     * variable to represent projection supporting device list size.
     */
    public static final int PHONE_SUPPORTING_PROJECTION_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 16;
    /**
     * variable to represent paired device list item name.
     */
    public static final int PHONE_PAIRED_DEVICE_LIST_ITEM_NAME = PHONE_HMI_HEADER_ID_START + 17;
    /**
     * variable to represent paired device list item id.
     */
    public static final int PHONE_PAIRED_DEVICE_LIST_ITEM_ID = PHONE_HMI_HEADER_ID_START + 18;
    /**
     * variable to represent favorite device list size.
     */
    public static final int PHONE_FAVORITE_DEVICE_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 19;
    /**
     * variable to represent favorite device id.
     */
    public static final int PHONE_FAVORITE_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 20;
    /**
     * variable to represent that favorite device and device id is not equal.
     */
    public static final int PHONE_FAVORITE_DEVICE_ID_NOT_EQUAL_TO_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 21;
    /**
     * variable to represent favorite device index.
     */
    public static final int PHONE_FAVORITE_DEVICE_INDEX = PHONE_HMI_HEADER_ID_START + 22;
    /**
     * variable to represent device unhandled connection state.
     */
    public static final int PHONE_DEVICE_UNHANDLED_CONNECTION_STATE = PHONE_HMI_HEADER_ID_START + 23;
    /**
     * variable to represent device connection icon state.
     */
    public static final int PHONE_DEVICE_FUNCTION_ICON_STATE = PHONE_HMI_HEADER_ID_START + 24;
    /**
     * variable to represent A2DP connection status.
     */
    public static final int PHONE_A2DP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 25;
    /**
     * variable to represent active device data.
     */
    public static final int PHONE_ACTIVE_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 26;
    /**
     * variable to represent previous connection requested device.
     */
    public static final int PHONE_PREVIOUS_CONNECTION_REQUESTED_DEVICE = PHONE_HMI_HEADER_ID_START + 27;
    /**
     * variable to represent current connection requested device.
     */
    public static final int PHONE_CURRENT_CONNECTION_REQUESTED_DEVICE = PHONE_HMI_HEADER_ID_START + 28;
    /**
     * variable to represent current connection requested device.
     */
    public static final int PHONE_GET_CURRENT_CONNECTION_REQUESTED_DEVICE = PHONE_HMI_HEADER_ID_START + 29;
    /**
     * variable to represent active device for hmi.
     */
    public static final int PHONE_ACTIVE_DEVICE_FOR_HMI = PHONE_HMI_HEADER_ID_START + 31;
    /**
     * variable to represent connected device details.
     */
    public static final int PHONE_CONNECTED_DEVICE_DETAILS = PHONE_HMI_HEADER_ID_START + 32;
    /**
     * variable to represent active device id.
     */
    public static final int PHONE_SET_ACTIVE_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 34;
    /**
     * variable to represent active device id from service.
     */
    public static final int PHONE_GET_ACTIVE_DEVICE_ID_FROM_SERVICE = PHONE_HMI_HEADER_ID_START + 36;
    /**
     * variable to represent profile supporting type.
     */
    public static final int PHONE_GET_PROFILE_SUPPORTING_TYPE = PHONE_HMI_HEADER_ID_START + 38;
    /**
     * variable to represent the market area.
     */
    public static final int PHONE_DEVICE_GET_MARKET_TYPE = PHONE_HMI_HEADER_ID_START + 39;
    /**
     * variable to represent the phone number to be dialled.
     */
    public static final int PHONE_NUMBER_TO_BE_DIALLED = PHONE_HMI_HEADER_ID_START + 40;
    /**
     * variable to represent the call device id.
     */
    public static final int PHONE_CALL_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 41;
    /**
     * variable to represent the call data list size.
     */
    public static final int PHONE_CALL_DATA_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 42;
    /**
     * variable to represent the current call list size.
     */
    public static final int PHONE_CURRENT_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 44;
    /**
     * variable to represent the terminate call id.
     */
    public static final int PHONE_TERMINATE_CALL_ID = PHONE_HMI_HEADER_ID_START + 45;
    /**
     * variable to represent the hold call id.
     */
    public static final int PHONE_HOLD_CALL_ID = PHONE_HMI_HEADER_ID_START + 46;
    /**
     * variable to represent the unhold call id.
     */
    public static final int PHONE_UNHOLD_CALL_ID = PHONE_HMI_HEADER_ID_START + 47;
    /**
     * variable to represent the call mute status.
     */
    public static final int PHONE_SET_CALL_MUTE_STATUS = PHONE_HMI_HEADER_ID_START + 48;
    /**
     * variable to represent the call mute status.
     */
    public static final int PHONE_GET_CALL_MUTE_STATUS = PHONE_HMI_HEADER_ID_START + 49;
    /**
     * variable to represent the call audio state.
     */
    public static final int PHONE_GET_CALL_AUDIO_STATE = PHONE_HMI_HEADER_ID_START + 50;
    /**
     * variable to represent the call audio state.
     */
    public static final int PHONE_UPDATE_CALL_AUDIO_STATE = PHONE_HMI_HEADER_ID_START + 51;
    /**
     * variable to represent the call audio state.
     */
    public static final int PHONE_CALL_DISCONNECT_AUDIO_STATUS = PHONE_HMI_HEADER_ID_START + 52;
    /**
     * variable to represent the call connect audio status.
     */
    public static final int PHONE_CALL_CONNECT_AUDIO_STATUS = PHONE_HMI_HEADER_ID_START + 53;
    /**
     * variable to represent the incoming call list size.
     */
    public static final int PHONE_INCOMING_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 54;
    /**
     * variable to represent to close incoming call popup when callsize empty.
     */
    public static final int PHONE_CLOSE_INCOMING_CALL_POPUP = PHONE_HMI_HEADER_ID_START + 55;
    /**
     * variable to represent to close incoming call when callsize empty.
     */
    public static final int PHONE_CLOSE_INCOMING_CALL = PHONE_HMI_HEADER_ID_START + 56;
    /**
     * variable to represent the call details.
     */
    public static final int PHONE_CALL_DETAILS = PHONE_HMI_HEADER_ID_START + 57;
    /**
     * variable to represent whether call is available on two phones.
     */
    public static final int PHONE_CALL_AVAILABLE_ON_TWO_PHONES = PHONE_HMI_HEADER_ID_START + 58;
    /**
     * variable to represent the dialling call details.
     */
    public static final int PHONE_DIALLING_CALL_DETAILS = PHONE_HMI_HEADER_ID_START + 59;
    /**
     * variable to represent that incoming call data is null.
     */
    public static final int PHONE_SET_INCOMING_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 60;
    /**
     * variable to represent the single call termination start.
     */
    public static final int PHONE_SINGLE_CALL_TERMINATION_START = PHONE_HMI_HEADER_ID_START + 61;
    /**
     * variable to represent the multi call termination start.
     */
    public static final int PHONE_MULTI_CALL_TERMINATION_START = PHONE_HMI_HEADER_ID_START + 62;
    /**
     * variable to represent after single call termination timeout.
     */
    public static final int PHONE_AFTER_SINGLE_CALL_TERMINATION_TIMEOUT = PHONE_HMI_HEADER_ID_START + 63;
    /**
     * variable to represent after multi call termination timeout.
     */
    public static final int PHONE_AFTER_MULTI_CALL_TERMINATION_TIMEOUT = PHONE_HMI_HEADER_ID_START + 64;
    /**
     * variable to represent the multi call tab count.
     */
    public static final int PHONE_REMOVE_MULTI_CALL_TAB_COUNT = PHONE_HMI_HEADER_ID_START + 65;
    /**
     * variable to represent the device settings list size.
     */
    public static final int PHONE_DEVICE_SETTINGS_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 66;
    /**
     * variable to represent the device dnd settings list size.
     */
    public static final int PHONE_DEVICE_DND_SETTINGS_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 67;
    /**
     * variable to represent the device settings connection status.
     */
    public static final int PHONE_DEVICE_SETTINGS_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 68;
    /**
     * variable to represent the current device id.
     */
    public static final int PHONE_DEVICE_SETTINGS_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 69;
    /**
     * variable to represent the device settings global dnd status.
     */
    public static final int PHONE_DEVICE_SETTINGS_SET_GLOBAL_DND_STATUS = PHONE_HMI_HEADER_ID_START + 70;
    /**
     * variable to represent the device id to unpair.
     */
    public static final int PHONE_DEVICE_SETTINGS_UNPAIR_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 71;
    /**
     * variable to represent the device settings profile status.
     */
    public static final int PHONE_DEVICE_SETTINGS_PROFILE_STATUS = PHONE_HMI_HEADER_ID_START + 72;
    /**
     * variable to represent the device settings profile type.
     */
    public static final int PHONE_DEVICE_SETTINGS_PROFILE_TYPE = PHONE_HMI_HEADER_ID_START + 73;
    /**
     * variable to represent the device settings details.
     */
    public static final int PHONE_DEVICE_SETTINGS_DETAILS = PHONE_HMI_HEADER_ID_START + 74;
    /**
     * variable to represent the device settings auto reply message option.
     */
    public static final int PHONE_DEVICE_SETTINGS_AUTO_REPLY_MSG_OPTION = PHONE_HMI_HEADER_ID_START + 75;
    /**
     * variable to represent the device settings charge only mode status.
     */
    public static final int PHONE_DEVICE_SETTINGS_CHARGE_ONLY_MODE_STATUS = PHONE_HMI_HEADER_ID_START + 76;
    /**
     * variable to represent the device settings global dnd status.
     */
    public static final int PHONE_DEVICE_SETTINGS_GLOBAL_DND_STATUS = PHONE_HMI_HEADER_ID_START + 77;
    /**
     * variable to represent the device id to delete current device data.
     */
    public static final int PHONE_DEVICE_SETTINGS_DELETE_DEVICE_DATA_ID = PHONE_HMI_HEADER_ID_START + 78;
    /**
     * variable to represent the device settings pbap connection status.
     */
    public static final int PHONE_DEVICE_SETTINGS_PBAP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 79;
    /**
     * variable to represent the device settings custom msg active status.
     */
    public static final int PHONE_DEVICE_SETTINGS_CUSTOM_MSG_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 80;
    /**
     * variable to represent the device settings profile connection status.
     */
    public static final int PHONE_DEVICE_PROFILE_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 81;
    /**
     * variable to represent that no profile is connected.
     */
    public static final int PHONE_DEVICE_SETTINGS_NO_PROFILE_CONNECTED = PHONE_HMI_HEADER_ID_START + 82;
    /**
     * variable to represent the device settings hfp enable status.
     */
    public static final int PHONE_DEVICE_HFP_ENABLE_STATUS = PHONE_HMI_HEADER_ID_START + 83;
    /**
     * variable to represent the device settings a2dp enable status.
     */
    public static final int PHONE_DEVICE_A2DP_ENABLE_STATUS = PHONE_HMI_HEADER_ID_START + 84;
    /**
     * variable to represent the device settings android auto enable status.
     */
    public static final int PHONE_DEVICE_ANDROID_AUTO_ENABLE_STATUS = PHONE_HMI_HEADER_ID_START + 85;
    /**
     * variable to represent the device settings car play enable status.
     */
    public static final int PHONE_DEVICE_CAR_PLAY_ENABLE_STATUS = PHONE_HMI_HEADER_ID_START + 86;
    /**
     * variable to represent that no device profile is enabled.
     */
    public static final int PHONE_DEVICE_SETTINGS_NO_DEVICE_PROFILE_ENABLED = PHONE_HMI_HEADER_ID_START + 88;
    /**
     * variable to represent the driver distraction state.
     */
    public static final int PHONE_DD_STATE_CHANGED = PHONE_HMI_HEADER_ID_START + 89;
    /**
     * variable to represent the step size for scroll left.
     */
    public static final int PHONE_SCROLL_LEFT_STEP_SIZE = PHONE_HMI_HEADER_ID_START + 91;
    /**
     * variable to represent the step size for scroll right.
     */
    public static final int PHONE_SCROLL_RIGHT_STEP_SIZE = PHONE_HMI_HEADER_ID_START + 92;
    /**
     * variable to represent the incoming call accept details.
     */
    public static final int PHONE_INCOMING_CALL_ACCEPT_DETAILS = PHONE_HMI_HEADER_ID_START + 93;
    /**
     * variable to represent the multiple incoming call list size.
     */
    public static final int PHONE_MULTI_INCOMING_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 94;
    /**
     * variable to represent the incoming call reject details.
     */
    public static final int PHONE_INCOMING_CALL_REJECT_DETAILS = PHONE_HMI_HEADER_ID_START + 95;
    /**
     * variable to represent the incoming call transfer details.
     */
    public static final int PHONE_INCOMING_CALL_TRANSFER_DETAILS = PHONE_HMI_HEADER_ID_START + 96;
    /**
     * variable to represent the call on two phones status.
     */
    public static final int PHONE_CALL_ON_TWO_DEVICE_STATUS = PHONE_HMI_HEADER_ID_START + 97;
    /**
     * variable to represent the incoming call status.
     */
    public static final int PHONE_NOTIFY_INCOMING_CALL_STATUS = PHONE_HMI_HEADER_ID_START + 98;
    /**
     * variable to represent the incoming call id.
     */
    public static final int PHONE_INCOMING_CALL_ID = PHONE_HMI_HEADER_ID_START + 99;
    /**
     * variable to represent the incoming call close popup receipt number.
     */
    public static final int PHONE_CLOSE_INCOMING_CALL_POPUP_RECEIPT_NUMBER = PHONE_HMI_HEADER_ID_START + 100;
    /**
     * variable to represent the incoming call transfer status.
     */
    public static final int PHONE_INCOMING_CALL_TRANSFER_STATUS = PHONE_HMI_HEADER_ID_START + 101;
    /**
     * variable to represent incoming call status.
     */
    public static final int PHONE_INCOMING_CALL_STATUS = PHONE_HMI_HEADER_ID_START + 102;
    /**
     * variable to represent the incoming call ringtone mute status.
     */
    public static final int PHONE_INCOMING_CALL_RINGTONE_MUTE_STATUS = PHONE_HMI_HEADER_ID_START + 103;
    /**
     * variable to represent the incoming call ringtone mute status.
     */
    public static final int PHONE_INCOMING_CALL_GET_RINGTONE_MUTE_STATUS = PHONE_HMI_HEADER_ID_START + 104;
    /**
     * variable to represent the incoming call on two phones status.
     */
    public static final int PHONE_INCOMING_CALL_ON_TWO_PHONE_STATUS = PHONE_HMI_HEADER_ID_START + 105;
    /**
     * variable to represent that incoming call ringtone mute status is false.
     */
    public static final int PHONE_INCOMING_CALL_RINGTONE_MUTE_STATUS_FALSE = PHONE_HMI_HEADER_ID_START + 106;
    /**
     * variable to represent the last viewed tab id.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_GET_LAST_VIEWED_TAB = PHONE_HMI_HEADER_ID_START + 107;
    /**
     * variable to represent the last viewed tab id.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_SET_LAST_VIEWED_TAB = PHONE_HMI_HEADER_ID_START + 108;
    /**
     * variable to represent the personal account phone data.
     */
    public static final int PHONE_GET_PERSONAL_ACCOUNT_PHONE_DATA = PHONE_HMI_HEADER_ID_START + 109;
    /**
     * variable to represent the personal account last mode phone data.
     */
    public static final int PHONE_GET_PERSONAL_ACCOUNT_LAST_MODE_PHONE_DATA = PHONE_HMI_HEADER_ID_START + 110;
    /**
     * variable to represent the personal account data.
     */
    public static final int PHONE_SET_PERSONAL_ACCOUNT_DATA = PHONE_HMI_HEADER_ID_START + 111;
    /**
     * variable to represent personal account url.
     */
    public static final int PHONE_GET_PERSONAL_ACCOUNT_URL = PHONE_HMI_HEADER_ID_START + 112;
    /**
     * variable to represent personal account url.
     */
    public static final int PHONE_SET_PERSONAL_ACCOUNT_URL = PHONE_HMI_HEADER_ID_START + 113;
    /**
     * variable to represent the personal account status.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_STATUS = PHONE_HMI_HEADER_ID_START + 114;
    /**
     * variable to represent the personal account last mode data.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_LAST_MODE_DATA = PHONE_HMI_HEADER_ID_START + 115;
    /**
     * variable to represent the personal account json array size.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_JSON_ARRAY_SIZE = PHONE_HMI_HEADER_ID_START + 116;
    /**
     * variable to represent the personal account json tab id.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_PARSE_JSON_TAB_ID = PHONE_HMI_HEADER_ID_START + 117;
    /**
     * variable to represent the personal account json last mode data.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_JSON_LAST_MODE_DATA = PHONE_HMI_HEADER_ID_START + 118;
    /**
     * variable to represent the phone service status.
     */
    public static final int PHONE_SERVICE_STATUS = PHONE_HMI_HEADER_ID_START + 119;
    /**
     * variable to represent the device manager service status.
     */
    public static final int PHONE_DEVICE_MANAGER_SERVICE_STATUS = PHONE_HMI_HEADER_ID_START + 120;
    /**
     * variable to represent the personal account service status.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_SERVICE_STATUS = PHONE_HMI_HEADER_ID_START + 121;
    /**
     * variable to represent the hfp connection status.
     */
    public static final int PHONE_BASE_HFP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 122;
    /**
     * variable to represent that connection status is invalid.
     */
    public static final int PHONE_BASE_INVALID_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 123;
    /**
     * variable to represent the A2DP connection status.
     */
    public static final int PHONE_BASE_A2DP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 124;
    /**
     * variable to represent the projection connection status.
     */
    public static final int PHONE_BASE_PROJECTION_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 125;
    /**
     * variable to represent the PBAP connection status.
     */
    public static final int PHONE_BOOK_PBAP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 126;
    /**
     * variable to represent the current contact position in phonebook.
     */
    public static final int PHONE_BOOK_CONTACT_POSITION = PHONE_HMI_HEADER_ID_START + 127;
    /**
     * variable to represent the current contact id in phonebook.
     */
    public static final int PHONE_BOOK_CONTACT_ID = PHONE_HMI_HEADER_ID_START + 128;
    /**
     * variable to represent the contact search text.
     */
    public static final int PHONE_BOOK_CONTACT_SEARCH_TEXT = PHONE_HMI_HEADER_ID_START + 129;
    /**
     * variable to represent the contact search type.
     */
    public static final int PHONE_BOOK_CONTACT_SEARCH_TYPE = PHONE_HMI_HEADER_ID_START + 130;
    /**
     * variable to represent the contact search text number.
     */
    public static final int PHONE_BOOK_SEARCH_TEXT_NUMBER = PHONE_HMI_HEADER_ID_START + 131;
    /**
     * variable to represent the contact item index.
     */
    public static final int PHONE_BOOK_CONTACT_ITEM_INDEX = PHONE_HMI_HEADER_ID_START + 132;
    /**
     * variable to represent the contact list size.
     */
    public static final int PHONE_BOOK_CONTACT_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 133;
    /**
     * variable to represent the last viewed screen id.
     */
    public static final int PHONE_BOOK_SET_LAST_VIEWED_SCREEN_ID = PHONE_HMI_HEADER_ID_START + 134;
    /**
     * variable to represent the last viewed screen id.
     */
    public static final int PHONE_BOOK_GET_LAST_VIEWED_SCREEN_ID = PHONE_HMI_HEADER_ID_START + 135;
    /**
     * variable to represent the current device id.
     */
    public static final int PHONE_BOOK_SET_CONTACT_DATA_ID = PHONE_HMI_HEADER_ID_START + 136;
    /**
     * variable to represent the add favorite status in phonebook.
     */
    public static final int PHONE_BOOK_ADD_FAVORITE_CONTACT_STATUS = PHONE_HMI_HEADER_ID_START + 137;
    /**
     * variable to represent the active phone.
     */
    public static final int PHONE_BOOK_ACTIVE_PHONE = PHONE_HMI_HEADER_ID_START + 138;
    /**
     * variable to represent the active device details.
     */
    public static final int PHONE_BOOK_ACTIVE_DEVICE_DETAILS = PHONE_HMI_HEADER_ID_START + 139;
    /**
     * variable to represent the pbap connection status.
     */
    public static final int PHONE_BOOK_GET_PBAP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 140;
    /**
     * variable to represent the contact list count.
     */
    public static final int PHONE_BOOK_CONTACT_LIST_COUNT = PHONE_HMI_HEADER_ID_START + 141;
    /**
     * variable to represent the pbap connection status.
     */
    public static final int PHONE_BOOK_PBAP_CONNECTION_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 142;
    /**
     * variable to represent the device id removed from contact map.
     */
    public static final int PHONE_BOOK_DEVICE_ID_REMOVED_FROM_CONTACTMAP = PHONE_HMI_HEADER_ID_START + 143;
    /**
     * variable to represent the HFP connection status.
     */
    public static final int PHONE_BOOK_HFP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 144;
    /**
     * variable to represent the contact list size.
     */
    public static final int PHONE_BOOK_CONTACT_LIST_SIZE_CHANGE = PHONE_HMI_HEADER_ID_START + 145;
    /**
     * variable to represent the search text after search is finished.
     */
    public static final int PHONE_BOOK_SEARCH_FINISHED_TEXT = PHONE_HMI_HEADER_ID_START + 146;
    /**
     * variable to represent the search result count.
     */
    public static final int PHONE_BOOK_SEARCH_RESULT_COUNT = PHONE_HMI_HEADER_ID_START + 147;
    /**
     * variable to represent the name of searched contact.
     */
    public static final int PHONE_BOOK_CONTACT_SEARCH_DISPLAY_NAME = PHONE_HMI_HEADER_ID_START + 148;
    /**
     * variable to represent the number of searched contact.
     */
    public static final int PHONE_BOOK_CONTACT_SEARCH_DISPLAY_NUMBER = PHONE_HMI_HEADER_ID_START + 149;
    /**
     * variable to represent the phonebook download state.
     */
    public static final int PHONE_BOOK_DOWNLOAD_STATE = PHONE_HMI_HEADER_ID_START + 150;
    /**
     * variable to represent that favorite list is empty.
     */
    public static final int PHONE_BOOK_FAVORITE_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 151;
    /**
     * variable to represent that contact list is empty.
     */
    public static final int PHONE_BOOK_CONTACT_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 152;
    /**
     * variable to represent that recent list is empty.
     */
    public static final int PHONE_BOOK_RECENT_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 153;
    /**
     * variable to represent the active device id.
     */
    public static final int PHONE_BOOK_ACTIVE_DEVICE_ON_CALL_ID = PHONE_HMI_HEADER_ID_START + 154;
    /**
     * variable to represent the search result list.
     */
    public static final int PHONE_BOOK_SEARCH_RESULT_LIST = PHONE_HMI_HEADER_ID_START + 158;
    /**
     * variable to represent the keypad title text.
     */
    public static final int PHONE_BOOK_SET_KEYPAD_TITLE_TEXT = PHONE_HMI_HEADER_ID_START + 159;
    /**
     * variable to represent the keypad title text.
     */
    public static final int PHONE_BOOK_GET_KEYPAD_TITLE_TEXT = PHONE_HMI_HEADER_ID_START + 160;
    /**
     * variable to represent the keypad number.
     */
    public static final int PHONE_BOOK_SET_KEYPAD_NUMBER = PHONE_HMI_HEADER_ID_START + 161;
    /**
     * variable to represent the keypad number.
     */
    public static final int PHONE_BOOK_GET_KEYPAD_NUMBER = PHONE_HMI_HEADER_ID_START + 162;
    /**
     * variable to represent the contacts count from provider.
     */
    public static final int PHONE_BOOK_CONTACTS_COUNT_FROM_PROVIDER = PHONE_HMI_HEADER_ID_START + 163;
    /**
     * variable to represent the edit emergency and towing assistance popup receipt number.
     */
    public static final int PHONE_BOOK_EDIT_EMERGENCY_POPUP_RECEIPT_NUMBER = PHONE_HMI_HEADER_ID_START + 164;
    /**
     * variable to represent the default popup receipt number.
     */
    public static final int PHONE_BOOK_DEFAULT_POPUP_RECEIPT_NUMBER = PHONE_HMI_HEADER_ID_START + 165;
    /**
     * variable to represent the call end popup receipt number.
     */
    public static final int PHONE_BOOK_CALL_END_POPUP = PHONE_HMI_HEADER_ID_START + 168;
    /**
     * variable to represent the market type.
     */
    public static final int PHONE_BOOK_MARKET_TYPE = PHONE_HMI_HEADER_ID_START + 170;
    /**
     * variable to represent the contact hashmap count.
     */
    public static final int PHONE_BOOK_CONTACT_HASHMAP_COUNT = PHONE_HMI_HEADER_ID_START + 171;
    /**
     * variable to represent the already available device id.
     */
    public static final int PHONE_BOOK_ALREADY_AVAILABLE_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 172;
    /**
     * variable to represent the contacts count after fetching.
     */
    public static final int PHONE_BOOK_COUNT_AFTER_FETCHING = PHONE_HMI_HEADER_ID_START + 173;
    /**
     * variable to represent that contact list is empty.
     */
    public static final int PHONE_BOOK_NO_CONTACTS = PHONE_HMI_HEADER_ID_START + 174;
    /**
     * variable to represent the search list count after fetching.
     */
    public static final int PHONE_BOOK_SEARCH_RESULT_COUNT_AFTER_FETCHING = PHONE_HMI_HEADER_ID_START + 175;
    /**
     * variable to represent the search list count when no contacts is present.
     */
    public static final int PHONE_BOOK_SEARCH_RESULT_COUNT_WHEN_NO_CONTACTS = PHONE_HMI_HEADER_ID_START + 176;
    /**
     * variable to represent the fetched contacts details.
     */
    public static final int PHONE_BOOK_FETCH_CONTACTS_DETAILS = PHONE_HMI_HEADER_ID_START + 177;
    /**
     * variable to represent the fetched contacts list size.
     */
    public static final int PHONE_BOOK_CONTACT_LIST_SIZE_FETCHED = PHONE_HMI_HEADER_ID_START + 178;
    /**
     * variable to represent the fetched contact details.
     */
    public static final int PHONE_BOOK_FETCHED_CONTACT_DETAILS = PHONE_HMI_HEADER_ID_START + 180;
    /**
     * variable to represent the fetched search details.
     */
    public static final int PHONE_BOOK_FETCH_SEARCH_DETAILS = PHONE_HMI_HEADER_ID_START + 181;
    /**
     * variable to represent the search list size.
     */
    public static final int PHONE_BOOK_SEARCH_LIST_SIZE_FETCHED = PHONE_HMI_HEADER_ID_START + 182;
    /**
     * variable to represent the register observer type.
     */
    public static final int PHONE_CALLBACK_MANAGER_REGISTER_OBSERVER_TYPE = PHONE_HMI_HEADER_ID_START + 183;
    /**
     * variable to represent the register observer is invalid.
     */
    public static final int PHONE_CALLBACK_MANAGER_REGISTER_OBSERVER_INVALID = PHONE_HMI_HEADER_ID_START + 184;
    /**
     * variable to represent the unregister observer type.
     */
    public static final int PHONE_CALLBACK_MANAGER_UNREGISTER_OBSERVER_TYPE = PHONE_HMI_HEADER_ID_START + 185;
    /**
     * variable to represent the unregister observer is invalid.
     */
    public static final int PHONE_CALLBACK_MANAGER_UNREGISTER_OBSERVER_INVALID = PHONE_HMI_HEADER_ID_START + 186;
    /**
     * variable to represent the notify status type.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_STATUS_TYPE = PHONE_HMI_HEADER_ID_START + 187;
    /**
     * variable to represent the notify pairing status.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_PAIRING_STATUS = PHONE_HMI_HEADER_ID_START + 189;
    /**
     * variable to represent the notify ssppairing request.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_SSPPAIRING_REQUEST = PHONE_HMI_HEADER_ID_START + 190;
    /**
     * variable to represent the notify call status.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_CALL_STATUS = PHONE_HMI_HEADER_ID_START + 191;
    /**
     * variable to represent the  call duration.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_CALL_DURATION = PHONE_HMI_HEADER_ID_START + 192;
    /**
     * variable to represent the  call mute status change.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_CALL_MUTE_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 193;
    /**
     * variable to represent the  device data status change.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_DEVICE_DATA_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 194;
    /**
     * variable to represent the  call transfer status change.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_CALL_TRANSFER_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 195;
    /**
     * variable to represent the  bind status.
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_BIND_STATUS = PHONE_HMI_HEADER_ID_START + 196;
    /**
     * variable to represent the paired device list changed status.
     */
    public static final int PHONE_CALLBACK_MANAGER_PAIRED_DEVICE_LIST_CHANGED = PHONE_HMI_HEADER_ID_START + 197;
    /**
     * variable to represent the bluetooth discovery finished status.
     */
    public static final int PHONE_CALLBACK_MANAGER_BLUETOOTH_DISCOVERY = PHONE_HMI_HEADER_ID_START + 198;
    /**
     * variable to represent the global Dnd status change.
     */
    public static final int PHONE_CALLBACK_MANAGER_GLOBAL_DND_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 199;
    /**
     * variable to represent the multiphone support change.
     */
    public static final int PHONE_CALLBACK_MANAGER_MULTIPHONE_SUPPORT_CHANGED = PHONE_HMI_HEADER_ID_START + 200;
    /**
     * variable to represent the audio gateway state change.
     */
    public static final int PHONE_CALLBACK_MANAGER_AUDIO_GATEWAY_STATE_CHANGED = PHONE_HMI_HEADER_ID_START + 201;
    /**
     * variable to represent the active phone changed.
     */
    public static final int PHONE_CALLBACK_MANAGER_ACTIVE_PHONE_CHANGED = PHONE_HMI_HEADER_ID_START + 202;
    /**
     * variable to represent the favorite device list change.
     */
    public static final int PHONE_CALLBACK_MANAGER_FAVORITE_DEVICELIST_CHANGE = PHONE_HMI_HEADER_ID_START + 203;
    /**
     * variable to represent the sorted device list change.
     */
    public static final int PHONE_CALLBACK_MANAGER_SORTED_DEVICELIST_CHANGE = PHONE_HMI_HEADER_ID_START + 204;
    /**
     * variable to represent the contacts list change.
     */
    public static final int PHONE_CALLBACK_MANAGER_CONTACTS_LIST_CHANGE = PHONE_HMI_HEADER_ID_START + 205;
    /**
     * variable to represent the recents list change.
     */
    public static final int PHONE_CALLBACK_MANAGER_RECENTS_LIST_CHANGE = PHONE_HMI_HEADER_ID_START + 206;
    /**
     * variable to represent the voice recognition status change.
     */
    public static final int PHONE_CALLBACK_MANAGER_VOICE_RECOGNITION_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 207;
    /**
     * variable to represent the profile connection status change.
     */
    public static final int PHONE_CALLBACK_MANAGER_PROFILE_CONNECTION_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 208;
    /**
     * variable to represent the phone data in profile connection status change.
     */
    public static final int PHONE_CALLBACK_MANAGER_PROFILE_CONNECTION_STATUS_CHANGE_PHONEDATA =
            PHONE_HMI_HEADER_ID_START + 209;
    /**
     * variable to represent the invalid profile type.
     */
    public static final int PHONE_CALLBACK_MANAGER_UNHANDLED_PROFILE_TYPE = PHONE_HMI_HEADER_ID_START + 210;
    /**
     * variable to represent the supported profile list change.
     */
    public static final int PHONE_CALLBACK_MANAGER_SUPPORTED_PROFILE_LIST_CHANGE = PHONE_HMI_HEADER_ID_START + 211;
    /**
     * variable to represent the usb device attached.
     */
    public static final int PHONE_CALLBACK_MANAGER_USB_DEVICE_ATTACHED = PHONE_HMI_HEADER_ID_START + 212;
    /**
     * variable to represent the usb device detached.
     */
    public static final int PHONE_CALLBACK_MANAGER_USB_DEVICE_DETACHED = PHONE_HMI_HEADER_ID_START + 213;
    /**
     * variable to represent the favorite contacts list change.
     */
    public static final int PHONE_CALLBACK_MANAGER_FAVORITE_CONTACTS_LIST_CHANGED = PHONE_HMI_HEADER_ID_START + 214;
    /**
     * variable to represent the search finished.
     */
    public static final int PHONE_CALLBACK_MANAGER_SEARCH_FINISHED = PHONE_HMI_HEADER_ID_START + 215;
    /**
     * variable to represent the ERestriction state change.
     */
    public static final int PHONE_CALLBACK_MANAGER_ERESTRICTION_STATE_CHANGED = PHONE_HMI_HEADER_ID_START + 216;
    /**
     * variable to represent the ERestriction state change params.
     */
    public static final int PHONE_CALLBACK_MANAGER_ERESTRICTION_STATE_CHANGED_PARAMS = PHONE_HMI_HEADER_ID_START + 217;
    /**
     * variable to represent the tune knob browse enter.
     */
    public static final int PHONE_CALLBACK_MANAGER_TUNE_KNOB_BROWSE_ENTER = PHONE_HMI_HEADER_ID_START + 218;
    /**
     * variable to represent the tune knob browse right.
     */
    public static final int PHONE_CALLBACK_MANAGER_TUNE_KNOB_BROWSE_RIGHT = PHONE_HMI_HEADER_ID_START + 219;
    /**
     * variable to represent the tune knob browse enter.
     */
    public static final int PHONE_CALLBACK_MANAGER_TUNE_KNOB_BROWSE_LEFT = PHONE_HMI_HEADER_ID_START + 220;
    /**
     * variable to represent the personal account change.
     */
    public static final int PHONE_CALLBACK_MANAGER_PERSONAL_ACCOUNT_CHANGE = PHONE_HMI_HEADER_ID_START + 221;
    /**
     * variable to represent the personal account change update status.
     */
    public static final int PHONE_CALLBACK_MANAGER_PERSONAL_ACCOUNT_CHANGE_STATUS = PHONE_HMI_HEADER_ID_START + 222;
    /**
     * variable to represent the popup service exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUPSERVICE_EXCEPTION = PHONE_HMI_HEADER_ID_START + 223;
    /**
     * variable to represent the popup receipt number.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_RECEIPT_NUMBER = PHONE_HMI_HEADER_ID_START + 224;
    /**
     * variable to represent the popup illegal argument exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_ILLEGAL_ARGUMENT_EXCEPTION = PHONE_HMI_HEADER_ID_START + 225;
    /**
     * variable to represent the popup remote exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_REMOTE_EXCEPTION = PHONE_HMI_HEADER_ID_START + 226;
    /**
     * variable to represent the popup cancel status.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS = PHONE_HMI_HEADER_ID_START + 227;
    /**
     * variable to represent the popup cancel status exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_CANCEL_STATUS_EXCEPTION = PHONE_HMI_HEADER_ID_START + 228;
    /**
     * variable to represent the popup update status.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS = PHONE_HMI_HEADER_ID_START + 229;
    /**
     * variable to represent the popup cancel status exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_UPDATE_STATUS_EXCEPTION = PHONE_HMI_HEADER_ID_START + 230;
    /**
     * variable to represent the popup service connection exception.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_SERVICE_CONNECTION_EXCEPTION = PHONE_HMI_HEADER_ID_START + 231;
    /**
     * variable to represent the pending popup requests.
     */
    public static final int POPUP_SERVICE_MODEL_PENDING_POPUPS = PHONE_HMI_HEADER_ID_START + 232;
    /**
     * variable to represent the pending popup requests cleared.
     */
    public static final int POPUP_SERVICE_MODEL_PENDING_POPUPS_CLEARED = PHONE_HMI_HEADER_ID_START + 233;
    /**
     * variable to represent the popup service disconnected.
     */
    public static final int POPUP_SERVICE_MODEL_POPUP_SERVICE_DISCONNECTED = PHONE_HMI_HEADER_ID_START + 234;
    /**
     * variable to represent the supporting projection.
     */
    public static final int PROJECTION_DETAILS_MODEL_SUPPORTING_PROJECTION = PHONE_HMI_HEADER_ID_START + 235;
    /**
     * variable to represent the recent model instance.
     */
    public static final int RECENTS_MODEL_INSTANCE = PHONE_HMI_HEADER_ID_START + 236;
    /**
     * variable to represent the recent model active device id.
     */
    public static final int RECENTS_MODEL_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 237;
    /**
     * variable to represent the recent model active device data.
     */
    public static final int RECENTS_MODEL_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 238;
    /**
     * variable to represent the recent model active device connection status.
     */
    public static final int RECENTS_MODEL_DEVICE_CONN_STATUS = PHONE_HMI_HEADER_ID_START + 239;
    /**
     * variable to represent the recent list count.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_COUNT = PHONE_HMI_HEADER_ID_START + 240;
    /**
     * variable to represent the recent list count from service.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_COUNT_FROM_SERVICE = PHONE_HMI_HEADER_ID_START + 241;
    /**
     * variable to represent the Pbap connection status.
     */
    public static final int RECENTS_MODEL_PBAP_CONN_STATUS = PHONE_HMI_HEADER_ID_START + 242;
    /**
     * variable to represent the Pbap connection status change.
     */
    public static final int RECENTS_MODEL_PBAP_CONN_STATUS_CHANGE = PHONE_HMI_HEADER_ID_START + 243;
    /**
     * variable to represent the Pbap connection status default.
     */
    public static final int RECENTS_MODEL_PBAP_CONN_STATUS_DEFAULT = PHONE_HMI_HEADER_ID_START + 244;
    /**
     * variable to represent the recent data index.
     */
    public static final int RECENTS_MODEL_RECENT_DATA_INDEX = PHONE_HMI_HEADER_ID_START + 245;
    /**
     * variable to represent the recent data device id.
     */
    public static final int RECENTS_MODEL_RECENT_DATA_DEVICEID = PHONE_HMI_HEADER_ID_START + 246;
    /**
     * variable to represent the recent list device id.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_DEVICEID = PHONE_HMI_HEADER_ID_START + 247;
    /**
     * variable to represent the recent list size.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 248;
    /**
     * variable to represent the get last viewed screen.
     */
    public static final int RECENTS_MODEL_GET_LAST_VIEWED_SCREEN = PHONE_HMI_HEADER_ID_START + 249;
    /**
     * variable to represent the get last viewed screen.
     */
    public static final int RECENTS_MODEL_SET_LAST_VIEWED_SCREEN = PHONE_HMI_HEADER_ID_START + 250;
    /**
     * variable to represent the recent list connection status.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_CONN_STATUS = PHONE_HMI_HEADER_ID_START + 251;
    /**
     * variable to represent the recent list device id.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 252;
    /**
     * variable to represent the recent list invalid connection.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_CONN_STATUS_INVALID = PHONE_HMI_HEADER_ID_START + 253;
    /**
     * variable to represent the recent list count.
     */
    public static final int RECENTS_MODEL_RECENT_LIST_RECENT_COUNT = PHONE_HMI_HEADER_ID_START + 254;
    /**
     * variable to represent the market type.
     */
    public static final int RECENTS_MODEL_MARKET_TYPE = PHONE_HMI_HEADER_ID_START + 256;
    /**
     * variable to represent the recent hash map count.
     */
    public static final int RECENTS_MODEL_HASH_MAP_COUNT = PHONE_HMI_HEADER_ID_START + 257;
    /**
     * variable to represent the fetch recent param.
     */
    public static final int RECENTS_MODEL_FETCH_RECENT_PARAMS = PHONE_HMI_HEADER_ID_START + 258;
    /**
     * variable to represent the fetch recent device id.
     */
    public static final int RECENTS_MODEL_FETCH_RECENT_ID = PHONE_HMI_HEADER_ID_START + 259;
    /**
     * variable to represent the fetch recent list size.
     */
    public static final int RECENTS_MODEL_FETCH_RECENT_LIST = PHONE_HMI_HEADER_ID_START + 260;
    /**
     * variable to represent the receipt number.
     */
    public static final int DELETE_DATA_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 261;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int DELETE_DATA_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 262;
    /**
     * variable to represent the invalid display status.
     */
    public static final int DELETE_DATA_POPUP_STATE_CHANGE_INVALID_STATUS = PHONE_HMI_HEADER_ID_START + 263;
    /**
     * variable to represent the popup show.
     */
    public static final int DELETE_DATA_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 264;
    /**
     * variable to represent the current device Id.
     */
    public static final int DELETE_DATA_DEVICE_DATA_CURRENT_ID = PHONE_HMI_HEADER_ID_START + 265;
    /**
     * variable to represent the received device Id.
     */
    public static final int DELETE_DATA_DEVICE_DATA_RECEIVED_ID = PHONE_HMI_HEADER_ID_START + 266;
    /**
     * variable to represent the connection status.
     */
    public static final int DELETE_DATA_DEVICE_DATA_CONN_STATUS = PHONE_HMI_HEADER_ID_START + 267;
    /**
     * variable to represent the cancel return.
     */
    public static final int DELETE_DATA_DEVICE_DATA_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 268;
    /**
     * variable to represent an exception.
     */
    public static final int DELETE_DATA_DEVICE_DATA_EXCEPTION = PHONE_HMI_HEADER_ID_START + 269;
    /**
     * variable to represent on recieve intent.
     */
    public static final int DELETE_DATA_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 270;
    /**
     * variable to represent an invalid intent.
     */
    public static final int DELETE_DATA_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 271;
    /**
     * variable to represent receipt in on popup cancel.
     */
    public static final int DELETE_DATA_POPUP_CANCEL = PHONE_HMI_HEADER_ID_START + 272;
    /**
     * variable to represent device id when popup is clicked yes.
     */
    public static final int DELETE_DATA_CLICK_YES = PHONE_HMI_HEADER_ID_START + 273;
    /**
     * variable to represent invalid receipt.
     */
    public static final int DELETE_DATA_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 274;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int DELETE_DATA_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 275;
    /**
     * variable to represent the cancel return.
     */
    public static final int DELETE_DATA_CANCEL_POPUP_RETURN = PHONE_HMI_HEADER_ID_START + 276;
    /**
     * variable to represent the exception.
     */
    public static final int DELETE_DATA_EXCEPTION = PHONE_HMI_HEADER_ID_START + 277;
    /**
     * variable to represent the receipt number.
     */
    public static final int CHARGEMODE_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 278;
    /**
     * variable to represent the parameter of listview getview.
     */
    public static final int CHARGEMODE_POPUP_LISTVIEW_GETVIEW = PHONE_HMI_HEADER_ID_START + 279;
    /**
     * variable to represent the parameter of on state changed.
     */
    public static final int CHARGEMODE_POPUP_STATE_CHANGED_PARAMS = PHONE_HMI_HEADER_ID_START + 280;
    /**
     * variable to represent the invalid status.
     */
    public static final int CHARGEMODE_POPUP_INVALID_STATE = PHONE_HMI_HEADER_ID_START + 281;
    /**
     * variable to represent the receipt number.
     */
    public static final int CHARGEMODE_POPUP_SHOW_COMPLETE = PHONE_HMI_HEADER_ID_START + 282;
    /**
     * variable to represent on recieve intent.
     */
    public static final int CHARGEMODE_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 283;
    /**
     * variable to represent an invalid intent.
     */
    public static final int CHARGEMODE_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 284;
    /**
     * variable to represent invalid receipt.
     */
    public static final int CHARGEMODE_POPUP_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 285;
    /**
     * variable to represent multi phone support.
     */
    public static final int CHARGEMODE_POPUP_MULTI_PHONE_SUPPORT = PHONE_HMI_HEADER_ID_START + 286;
    /**
     * variable to represent the cancel return.
     */
    public static final int CHARGEMODE_POPUP_CANCEL_POPUP_RETURN = PHONE_HMI_HEADER_ID_START + 287;
    /**
     * variable to represent the exception.
     */
    public static final int CHARGEMODE_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 288;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int CHARGEMODE_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 289;
    /**
     * variable to represent the receipt number.
     */
    public static final int DND_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 290;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int DND_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 291;
    /**
     * variable to represent the display status.
     */
    public static final int DND_POPUP_DISPLAY_STATUS = PHONE_HMI_HEADER_ID_START + 292;
    /**
     * variable to represent the hfp status.
     */
    public static final int DND_POPUP_HFP_STATUS = PHONE_HMI_HEADER_ID_START + 293;
    /**
     * variable to represent the hfp status device id.
     */
    public static final int DND_POPUP_HFP_STATUS_ID = PHONE_HMI_HEADER_ID_START + 294;
    /**
     * variable to represent the cancel return.
     */
    public static final int DND_POPUP_CANCEL_POPUP_RETURN = PHONE_HMI_HEADER_ID_START + 295;
    /**
     * variable to represent the exception.
     */
    public static final int DND_POPUP_CANCEL_EXCEPTION = PHONE_HMI_HEADER_ID_START + 296;
    /**
     * variable to represent invalid value.
     */
    public static final int DND_POPUP_INVALID_VALUE = PHONE_HMI_HEADER_ID_START + 297;
    /**
     * variable to represent on receive intent.
     */
    public static final int DND_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 298;
    /**
     * variable to represent an invalid intent.
     */
    public static final int DND_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 299;
    /**
     * variable to represent the cancel return.
     */
    public static final int DND_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 300;
    /**
     * variable to represent the exception.
     */
    public static final int DND_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 301;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int DND_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 302;
    /**
     * variable to represent the receipt number.
     */
    public static final int DOWNLOAD_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 303;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int DOWNLOAD_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 304;
    /**
     * variable to represent the display status.
     */
    public static final int DOWNLOAD_POPUP_DISPLAY_STATUS = PHONE_HMI_HEADER_ID_START + 305;
    /**
     * variable to represent the hfp status.
     */
    public static final int DOWNLOAD_POPUP_HFP_STATUS = PHONE_HMI_HEADER_ID_START + 306;
    /**
     * variable to represent the pbap status .
     */
    public static final int DOWNLOAD_POPUP_PBAP_STATUS = PHONE_HMI_HEADER_ID_START + 307;
    /**
     * variable to represent the cancel return.
     */
    public static final int DOWNLOAD_POPUP_CANCEL_POPUP_RETURN = PHONE_HMI_HEADER_ID_START + 308;
    /**
     * variable to represent the exception.
     */
    public static final int DOWNLOAD_POPUP_CANCEL_EXCEPTION = PHONE_HMI_HEADER_ID_START + 309;
    /**
     * variable to represent on receive intent.
     */
    public static final int DOWNLOAD_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 310;
    /**
     * variable to represent an invalid intent.
     */
    public static final int DOWNLOAD_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 311;
    /**
     * variable to represent the exception.
     */
    public static final int DOWNLOAD_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 312;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int DOWNLOAD_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 313;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int DOWNLOAD_POPUP_CANCEL = PHONE_HMI_HEADER_ID_START + 314;
    /**
     * variable to represent receipt .
     */
    public static final int DOWNLOAD_POPUP_COMPLETE = PHONE_HMI_HEADER_ID_START + 315;
    /**
     * variable to represent the current device Id.
     */
    public static final int DOWNLOAD_POPUP_DATA_CURRENT_ID = PHONE_HMI_HEADER_ID_START + 316;
    /**
     * variable to represent the received device Id.
     */
    public static final int DOWNLOAD_POPUP_DATA_RECEIVED_ID = PHONE_HMI_HEADER_ID_START + 317;
    /**
     * variable to represent the cancel return.
     */
    public static final int DOWNLOAD_POPUP_DEVICE_STATUS_RETURN = PHONE_HMI_HEADER_ID_START + 318;
    /**
     * variable to represent the cancel return.
     */
    public static final int DOWNLOAD_POPUP_CLICK_YES = PHONE_HMI_HEADER_ID_START + 319;
    /**
     * variable to represent the invalid receipt number.
     */
    public static final int DOWNLOAD_POPUP_CLICK_YES_INVALID = PHONE_HMI_HEADER_ID_START + 320;
    /**
     * variable to represent the receipt number.
     */
    public static final int EMERGENCY_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 321;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int EMERGENCY_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 322;
    /**
     * variable to represent the display status.
     */
    public static final int EMERGENCY_POPUP_DISPLAY_STATUS = PHONE_HMI_HEADER_ID_START + 323;
    /**
     * variable to represent on receive intent.
     */
    public static final int EMERGENCY_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 324;
    /**
     * variable to represent an invalid intent.
     */
    public static final int EMERGENCY_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 325;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int EMERGENCY_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 326;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int EMERGENCY_POPUP_CANCEL = PHONE_HMI_HEADER_ID_START + 327;
    /**
     * variable to represent receipt .
     */
    public static final int EMERGENCY_POPUP_RESET = PHONE_HMI_HEADER_ID_START + 328;
    /**
     * variable to represent the receipt number.
     */
    public static final int EMERGENCY_POPUP_EDIT = PHONE_HMI_HEADER_ID_START + 329;
    /**
     * variable to represent the cancel return.
     */
    public static final int EMERGENCY_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 330;
    /**
     * variable to represent the cancel return.
     */
    public static final int EMERGENCY_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 331;
    /**
     * variable to represent the receipt number.
     */
    public static final int CALL_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 332;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int CALL_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 333;
    /**
     * variable to represent the invalid receipt.
     */
    public static final int CALL_POPUP_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 334;
    /**
     * variable to represent on receive intent.
     */
    public static final int CALL_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 335;
    /**
     * variable to represent an invalid intent.
     */
    public static final int CALL_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 336;
    /**
     * variable to represent the exception.
     */
    public static final int CALL_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 337;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int CALL_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 338;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int CALL_POPUP_CANCEL = PHONE_HMI_HEADER_ID_START + 339;
    /**
     * variable to represent the cancel return.
     */
    public static final int CALL_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 340;
    /**
     * variable to represent the receipt number.
     */
    public static final int CALL_POPUP_CLICK_YES = PHONE_HMI_HEADER_ID_START + 341;
    /**
     * variable to represent the receipt number.
     */
    public static final int INCOMING_CALL_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 343;
    /**
     * variable to represent the parameter of listview getview.
     */
    public static final int INCOMING_CALL_LISTVIEW_GETVIEW = PHONE_HMI_HEADER_ID_START + 344;
    /**
     * variable to represent the parameter of seek bar changes.
     */
    public static final int INCOMING_CALL_SEEKBAR_CHANGES = PHONE_HMI_HEADER_ID_START + 345;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int INCOMING_CALL_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 346;
    /**
     * variable to represent the speaker status.
     */
    public static final int INCOMING_CALL_SPEAKER_STATUS = PHONE_HMI_HEADER_ID_START + 347;
    /**
     * variable to represent incoming call list size.
     */
    public static final int INCOMING_CALL_LIST = PHONE_HMI_HEADER_ID_START + 348;
    /**
     * variable to represent incoming call device id
     */
    public static final int INCOMING_CALL_ID = PHONE_HMI_HEADER_ID_START + 349;
    /**
     * variable to represent incoming call device info
     */
    public static final int INCOMING_CALL_DEVICE_INFO = PHONE_HMI_HEADER_ID_START + 350;
    /**
     * variable to represent incoming call contact number
     */
    public static final int INCOMING_CALL_NUMBER = PHONE_HMI_HEADER_ID_START + 351;
    /**
     * variable to represent incoming call private number
     */
    public static final int INCOMING_CALL_PRIVATE_NUMBER = PHONE_HMI_HEADER_ID_START + 352;
    /**
     * variable to represent incoming call contact name.
     */
    public static final int INCOMING_CALL_CONTACT_NAME = PHONE_HMI_HEADER_ID_START + 353;
    /**
     * variable to represent an invalid id.
     */
    public static final int INCOMING_CALL_INVALID_ID = PHONE_HMI_HEADER_ID_START + 354;
    /**
     * variable to represent the contact id.
     */
    public static final int INCOMING_CALL_CONTACT_ID = PHONE_HMI_HEADER_ID_START + 355;
    /**
     * variable to represent on receive intent.
     */
    public static final int INCOMING_CALL_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 356;
    /**
     * variable to represent an invalid intent.
     */
    public static final int INCOMING_CALL_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 357;
    /**
     * variable to represent the state is speaker mute.
     */
    public static final int INCOMING_CALL_MUTE = PHONE_HMI_HEADER_ID_START + 358;
    /**
     * variable to represent the receipt number.
     */
    public static final int FAVORITE_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 360;
    /**
     * variable to represent the parameter of listview getview.
     */
    public static final int FAVORITE_POPUP_LISTVIEW_GETVIEW = PHONE_HMI_HEADER_ID_START + 361;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int FAVORITE_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 362;
    /**
     * variable to represent an invalid id.
     */
    public static final int FAVORITE_POPUP_INVALID_ID = PHONE_HMI_HEADER_ID_START + 363;
    /**
     * variable to represent on receive intent.
     */
    public static final int FAVORITE_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 364;
    /**
     * variable to represent an invalid intent.
     */
    public static final int FAVORITE_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 365;
    /**
     * variable to represent the cancel return.
     */
    public static final int FAVORITE_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 366;
    /**
     * variable to represent the exception.
     */
    public static final int FAVORITE_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 367;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int FAVORITE_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 368;
    /**
     * variable to represent the receipt number.
     */
    public static final int PHONE_BOOK_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 369;
    /**
     * variable to represent the parameter of listview getview.
     */
    public static final int PHONE_BOOK_POPUP_LISTVIEW_GETVIEW = PHONE_HMI_HEADER_ID_START + 370;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int PHONE_BOOK_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 371;
    /**
     * variable to represent an invalid id.
     */
    public static final int PHONE_BOOK_POPUP_INVALID_ID = PHONE_HMI_HEADER_ID_START + 372;
    /**
     * variable to represent on receive intent.
     */
    public static final int PHONE_BOOK_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 373;
    /**
     * variable to represent an invalid intent.
     */
    public static final int PHONE_BOOK_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 374;
    /**
     * variable to represent the cancel return.
     */
    public static final int PHONE_BOOK_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 375;
    /**
     * variable to represent the exception.
     */
    public static final int PHONE_BOOK_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 376;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int PHONE_BOOK_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 377;
    /**
     * variable to represent the receipt number.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 378;
    /**
     * variable to represent the parameter of seek bar progress.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_SEEKBAR_PROGRESS = PHONE_HMI_HEADER_ID_START + 379;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 380;
    /**
     * variable to represent an invalid id.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_INVALID_ID = PHONE_HMI_HEADER_ID_START + 381;
    /**
     * variable to represent on receive intent.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 382;
    /**
     * variable to represent an invalid intent.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 383;
    /**
     * variable to represent the cancel return.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 384;
    /**
     * variable to represent the exception.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 385;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int PHONE_BOOK_LIMIT_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 386;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int PHONE_BOOK_LIMIT_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 387;
    /**
     * variable to represent the receipt number.
     */
    public static final int RESET_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 388;
    /**
     * variable to represent the parameter of listview getview.
     */
    public static final int RESET_POPUP_LISTVIEW_GETVIEW = PHONE_HMI_HEADER_ID_START + 389;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int RESET_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 390;
    /**
     * variable to represent an invalid id.
     */
    public static final int RESET_POPUP_INVALID_ID = PHONE_HMI_HEADER_ID_START + 391;
    /**
     * variable to represent on receive intent.
     */
    public static final int RESET_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 392;
    /**
     * variable to represent an invalid intent.
     */
    public static final int RESET_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 393;
    /**
     * variable to represent the cancel return.
     */
    public static final int RESET_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 394;
    /**
     * variable to represent the exception.
     */
    public static final int RESET_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 395;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int RESET_POPUP_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START + 396;
    /**
     * variable to represent the invalid receipt in cancel popup.
     */
    public static final int RESET_POPUP_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 397;
    /**
     * variable to represent the invalid receipt.
     */
    public static final int RESET_POPUP_RECEIPT_INVALID = PHONE_HMI_HEADER_ID_START + 398;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int SHORTCUT_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 400;
    /**
     * variable to represent an invalid id.
     */
    public static final int SHORTCUT_POPUP_INVALID_ID = PHONE_HMI_HEADER_ID_START + 401;
    /**
     * variable to represent on receive intent.
     */
    public static final int SHORTCUT_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 402;
    /**
     * variable to represent an invalid intent.
     */
    public static final int SHORTCUT_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 403;
    /**
     * variable to represent the cancel return.
     */
    public static final int SHORTCUT_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 404;
    /**
     * variable to represent the exception.
     */
    public static final int SHORTCUT_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 405;
    /**
     * variable to represent the invalid receipt in cancel popup.
     */
    public static final int SHORTCUT_POPUP_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 406;
    /**
     * variable to represent the receipt number.
     */
    public static final int SWITCH_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 407;
    /**
     * variable to represent the invalid profile.
     */
    public static final int SWITCH_POPUP_INVALID_PROFILE = PHONE_HMI_HEADER_ID_START + 408;
    /**
     * variable to represent the parameter of listview getview.
     */
    public static final int SWITCH_POPUP_LISTVIEW_GETVIEW = PHONE_HMI_HEADER_ID_START + 409;
    /**
     * variable to represent the parameter of seek bar progress.
     */
    public static final int SWITCH_POPUP_SEEKBAR_PROGRESS = PHONE_HMI_HEADER_ID_START + 410;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int SWITCH_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 411;
    /**
     * variable to represent the receipt number.
     */
    public static final int SWITCH_POPUP_RECEIPT = PHONE_HMI_HEADER_ID_START + 412;
    /**
     * variable to represent the receipt number.
     */
    public static final int SWITCH_POPUP_CLICK_NO_RECEIPT = PHONE_HMI_HEADER_ID_START + 415;
    /**
     * variable to represent the receipt number.
     */
    public static final int SWITCH_POPUP_CLICK_YES_RECEIPT = PHONE_HMI_HEADER_ID_START + 416;
    /**
     * variable to represent the receipt number.
     */
    public static final int SWITCH_POPUP_CANCEL_RECEIPT = PHONE_HMI_HEADER_ID_START + 419;
    /**
     * variable to represent the receipt number.
     */
    public static final int SWITCH_POPUP_SHOW_RECEIPT = PHONE_HMI_HEADER_ID_START + 420;
    /**
     * variable to represent on receive intent.
     */
    public static final int SWITCH_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 421;
    /**
     * variable to represent data in on receive intent.
     */
    public static final int SWITCH_POPUP_ON_RECEIVE_DATA = PHONE_HMI_HEADER_ID_START + 422;
    /**
     * variable to represent an invalid intent.
     */
    public static final int SWITCH_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 423;
    /**
     * variable to represent the receipt number.
     */
    public static final int SWITCH_POPUP_ON_RECEIVE_RECEIPT = PHONE_HMI_HEADER_ID_START + 424;
    /**
     * variable to represent the cancel return.
     */
    public static final int SWITCH_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 425;
    /**
     * variable to represent the exception.
     */
    public static final int SWITCH_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 426;
    /**
     * variable to represent the invalid receipt.
     */
    public static final int SWITCH_POPUP_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 427;
    /**
     * variable to represent the receipt number.
     */
    public static final int TRANSFER_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 428;
    /**
     * variable to represent the profile.
     */
    public static final int TRANSFER_POPUP_PROFILE = PHONE_HMI_HEADER_ID_START + 429;
    /**
     * variable to represent the parameter of listview getview.
     */
    public static final int TRANSFER_POPUP_LISTVIEW_GETVIEW = PHONE_HMI_HEADER_ID_START + 430;
    /**
     * variable to represent the parameter of seek bar progress.
     */
    public static final int TRANSFER_POPUP_SEEKBAR_PROGRESS = PHONE_HMI_HEADER_ID_START + 431;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int TRANSFER_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 432;
    /**
     * variable to represent the receipt number.
     */
    public static final int TRANSFER_POPUP_RECEIPT = PHONE_HMI_HEADER_ID_START + 433;
    /**
     * variable to represent the receipt number.
     */
    public static final int TRANSFER_POPUP_CANCEL_POPUP_RECEIPT = PHONE_HMI_HEADER_ID_START + 434;
    /**
     * variable to represent the receipt number.
     */
    public static final int TRANSFER_POPUP_WAIT_RECEIPT = PHONE_HMI_HEADER_ID_START + 436;
    /**
     * variable to represent on receive intent.
     */
    public static final int TRANSFER_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 437;
    /**
     * variable to represent calling number.
     */
    public static final int TRANSFER_POPUP_HANDLE_YES = PHONE_HMI_HEADER_ID_START + 438;
    /**
     * variable to represent device id.
     */
    public static final int TRANSFER_POPUP_HANDLE_YES_ID = PHONE_HMI_HEADER_ID_START + 439;
    /**
     * variable to represent an invalid intent.
     */
    public static final int TRANSFER_POPUP_ON_RECEIVE_INVALID = PHONE_HMI_HEADER_ID_START + 440;
    /**
     * variable to represent the receipt number.
     */
    public static final int TRANSFER_POPUP_ON_RECEIVE_RECEIPT = PHONE_HMI_HEADER_ID_START + 441;
    /**
     * variable to represent the cancel return.
     */
    public static final int TRANSFER_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 442;
    /**
     * variable to represent the exception.
     */
    public static final int TRANSFER_POPUP_EXCEPTION = PHONE_HMI_HEADER_ID_START + 443;
    /**
     * variable to represent the receipt number.
     */
    public static final int TRANSFER_POPUP_YES_RECEIPT = PHONE_HMI_HEADER_ID_START + 444;
    /**
     * variable to represent device id.
     */
    public static final int USB_HANDLER_ID = PHONE_HMI_HEADER_ID_START + 445;
    /**
     * variable to represent the cancel popup.
     */
    public static final int USB_HANDLER_CANCEL = PHONE_HMI_HEADER_ID_START + 446;
    /**
     * variable to represent the cancel popup.
     */
    public static final int USB_HANDLER_POPUP_CANCEL = PHONE_HMI_HEADER_ID_START + 447;
    /**
     * variable to represent the exception.
     */
    public static final int USB_HANDLER_EXCEPTION = PHONE_HMI_HEADER_ID_START + 448;
    /**
     * variable to represent device id.
     */
    public static final int USB_HANDLER_TRANSFER_ID = PHONE_HMI_HEADER_ID_START + 449;
    /**
     * variable to represent the cancel popup.
     */
    public static final int USB_HANDLER_TRANSFER_CANCEL = PHONE_HMI_HEADER_ID_START + 450;
    /**
     * variable to represent the cancel popup.
     */
    public static final int USB_HANDLER_TRANSFER_POPUP_CANCEL = PHONE_HMI_HEADER_ID_START + 451;
    /**
     * variable to represent the exception.
     */
    public static final int USB_HANDLER_TRANSFER_EXCEPTION = PHONE_HMI_HEADER_ID_START + 452;
    /**
     * variable to represent invalid view.
     */
    public static final int SINGLE_CALL_WIDGET_FRAGMENT_INVALID_VIEW = PHONE_HMI_HEADER_ID_START + 480;
    /**
     * variable to represent active status.
     */
    public static final int SINGLE_CALL_WIDGET_FRAGMENT_SET_STATUS = PHONE_HMI_HEADER_ID_START + 481;
    /**
     * variable to represent active status.
     */
    public static final int SINGLE_CALL_WIDGET_FRAGMENT_GET_STATUS = PHONE_HMI_HEADER_ID_START + 482;
    /**
     * variable to represent active status.
     */
    public static final int SINGLE_CALL_WIDGET_FRAGMENT_STATUS = PHONE_HMI_HEADER_ID_START + 483;
    /**
     * variable to represent call number.
     */
    public static final int SINGLE_CALL_WIDGET_FRAGMENT_NUMBER = PHONE_HMI_HEADER_ID_START + 484;
    /**
     * variable to represent invalid view.
     */
    public static final int SINGLE_CALL_FRAGMENT_INVALID_VIEW = PHONE_HMI_HEADER_ID_START + 485;
    /**
     * variable to represent view.
     */
    public static final int SINGLE_CALL_FRAGMENT_VIEW = PHONE_HMI_HEADER_ID_START + 486;
    /**
     * variable to represent active status.
     */
    public static final int SINGLE_CALL_FRAGMENT_SET_STATUS = PHONE_HMI_HEADER_ID_START + 487;
    /**
     * variable to represent active status.
     */
    public static final int SINGLE_CALL_FRAGMENT_GET_STATUS = PHONE_HMI_HEADER_ID_START + 488;
    /**
     * variable to represent call data.
     */
    public static final int SINGLE_CALL_FRAGMENT_CALL_DATALIST = PHONE_HMI_HEADER_ID_START + 489;
    /**
     * variable to represent active status.
     */
    public static final int SINGLE_CALL_FRAGMENT_STATUS = PHONE_HMI_HEADER_ID_START + 490;
    /**
     * variable to represent active status.
     */
    public static final int SINGLE_CALL_FRAGMENT_SCREEN_VISIBLE = PHONE_HMI_HEADER_ID_START + 491;
    /**
     * variable to represent call number.
     */
    public static final int SINGLE_CALL_FRAGMENT_NUMBER = PHONE_HMI_HEADER_ID_START + 492;
    /**
     * variable to represent device data.
     */
    public static final int SECONDARY_DEVICE_FRAGMENT_DATA = PHONE_HMI_HEADER_ID_START + 493;
    /**
     * variable to represent device id.
     */
    public static final int SECONDARY_DEVICE_FRAGMENT_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 494;
    /**
     * variable to represent device name.
     */
    public static final int SECONDARY_DEVICE_FRAGMENT_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 495;
    /**
     * variable to represent active status.
     */
    public static final int SECONDARY_DEVICE_FRAGMENT_STATUS = PHONE_HMI_HEADER_ID_START + 496;
    /**
     * variable to represent active status.
     */
    public static final int SECONDARY_DEVICE_FRAGMENT_GET_STATUS = PHONE_HMI_HEADER_ID_START + 501;
    /**
     * variable to represent active status.
     */
    public static final int SEARCH_PROGRESS_FRAGMENT_GET_STATUS = PHONE_HMI_HEADER_ID_START + 502;
    /**
     * variable to represent text on click.
     */
    public static final int SEARCH_FRAGMENT_CLICK = PHONE_HMI_HEADER_ID_START + 503;
    /**
     * variable to represent state.
     */
    public static final int SEARCH_FRAGMENT_STATE = PHONE_HMI_HEADER_ID_START + 504;
    /**
     * variable to represent text.
     */
    public static final int SEARCH_FRAGMENT_KEYBOARD = PHONE_HMI_HEADER_ID_START + 506;
    /**
     * variable to represent text.
     */
    public static final int SEARCH_FRAGMENT_TEXT = PHONE_HMI_HEADER_ID_START + 507;
    /**
     * variable to represent judgement state.
     */
    public static final int KEYPAD_BASE_FRAGMENT_STATE = PHONE_HMI_HEADER_ID_START + 529;
    /**
     * variable to represent judgement state.
     */
    public static final int KEYPAD_BASE_FRAGMENT_JUDGEMENT_STATE = PHONE_HMI_HEADER_ID_START + 530;
    /**
     * variable to represent active status.
     */
    public static final int KEYPAD_BASE_FRAGMENT_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 532;
    /**
     * variable to represent active status.
     */
    public static final int KEYPAD_BASE_FRAGMENT_GET_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 533;
    /**
     * variable to represent device id.
     */
    public static final int RECENT_LIST_FRAGMENT_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 534;
    /**
     * variable to represent adapter object.
     */
    public static final int RECENT_LIST_FRAGMENT_ADAPTER = PHONE_HMI_HEADER_ID_START + 535;
    /**
     * variable to represent list count.
     */
    public static final int RECENT_LIST_FRAGMENT_LIST_COUNT = PHONE_HMI_HEADER_ID_START + 536;
    /**
     * variable to represent scroll position.
     */
    public static final int RECENT_LIST_FRAGMENT_SCROLL_POSITION = PHONE_HMI_HEADER_ID_START + 537;
    /**
     * variable to represent device id.
     */
    public static final int RECENT_LIST_FRAGMENT_RECENT_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 538;
    /**
     * variable to represent active status.
     */
    public static final int RECENT_LIST_FRAGMENT_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 539;
    /**
     * variable to represent scroll left.
     */
    public static final int RECENT_LIST_FRAGMENT_SCROLL_LEFT = PHONE_HMI_HEADER_ID_START + 540;
    /**
     * variable to represent contact list fragment not active.
     */
    public static final int RECENT_LIST_FRAGMENT_CONTACT_LIST_FRAGMENT_INVALID = PHONE_HMI_HEADER_ID_START + 541;
    /**
     * variable to represent scroll right.
     */
    public static final int RECENT_LIST_FRAGMENT_SCROLL_RIGHT = PHONE_HMI_HEADER_ID_START + 542;
    /**
     * variable to represent contact list fragment not active.
     */
    public static final int RECENT_LIST_FRAGMENT_CONTACT_LIST_FRAGMENT_INACTIVE = PHONE_HMI_HEADER_ID_START + 543;
    /**
     * variable to represent call status params.
     */
    public static final int RECENT_LIST_FRAGMENT_CALL_STATUS_ENABLED = PHONE_HMI_HEADER_ID_START + 544;
    /**
     * variable to represent call status params.
     */
    public static final int RECENT_LIST_FRAGMENT_ADAPTER_STATUS = PHONE_HMI_HEADER_ID_START + 545;
    /**
     * variable to represent item position.
     */
    public static final int RECENT_LIST_FRAGMENT_LIST_ITEM_POSITION = PHONE_HMI_HEADER_ID_START + 546;
    /**
     * variable to represent item position.
     */
    public static final int RECENT_LIST_FRAGMENT_LIST_ITEM_POSITION_INVALID = PHONE_HMI_HEADER_ID_START + 547;
    /**
     * variable to represent item position.
     */
    public static final int RECENT_LIST_FRAGMENT_LIST_CURRENT_POSITION = PHONE_HMI_HEADER_ID_START + 548;
    /**
     * variable to represent item position.
     */
    public static final int RECENT_LIST_FRAGMENT_LIST_CURRENT_POSITION_INVALID = PHONE_HMI_HEADER_ID_START + 549;
    /**
     * variable to represent item position.
     */
    public static final int RECENT_LIST_FRAGMENT_LIST_POSITION = PHONE_HMI_HEADER_ID_START + 550;
    /**
     * variable to represent device id.
     */
    public static final int RECENT_FRAGMENT_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 551;
    /**
     * variable to represent device data.
     */
    public static final int RECENT_FRAGMENT_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 552;
    /**
     * variable to represent device id.
     */
    public static final int RECENT_FRAGMENT_PBAP_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 553;
    /**
     * variable to represent device data.
     */
    public static final int RECENT_FRAGMENT_PBAP_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 554;
    /**
     * variable to represent current device id.
     */
    public static final int RECENT_FRAGMENT_CURRENT_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 555;
    /**
     * variable to represent is active.
     */
    public static final int RECENT_FRAGMENT_IS_ACTIVE = PHONE_HMI_HEADER_ID_START + 556;
    /**
     * variable to represent is active.
     */
    public static final int RECENT_FRAGMENT_GATEWAY_STATUS_ACTIVE = PHONE_HMI_HEADER_ID_START + 557;
    /**
     * variable to represent is active.
     */
    public static final int RECENT_FRAGMENT_MULTI_PHONE_STATUS_ACTIVE = PHONE_HMI_HEADER_ID_START + 558;
    /**
     * variable to represent connection status.
     */
    public static final int RECENT_FRAGMENT_RECENT_LIST_STATUS = PHONE_HMI_HEADER_ID_START + 559;
    /**
     * variable to represent invalid connection status.
     */
    public static final int RECENT_FRAGMENT_RECENT_LIST_STATUS_INVALID = PHONE_HMI_HEADER_ID_START + 560;
    /**
     * variable to represent connection status.
     */
    public static final int RECENT_FRAGMENT_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 561;
    /**
     * variable to represent recents count.
     */
    public static final int RECENT_FRAGMENT_RECENTS_COUNT = PHONE_HMI_HEADER_ID_START + 562;
    /**
     * variable to represent screen id.
     */
    public static final int RECENT_FRAGMENT_SCREEN_ID = PHONE_HMI_HEADER_ID_START + 563;
    /**
     * variable to represent screen id.
     */
    public static final int RECENT_FRAGMENT_SCREEN_ID_INVALID = PHONE_HMI_HEADER_ID_START + 564;
    /**
     * variable to represent active status.
     */
    public static final int RECENT_FRAGMENT_GET_IS_ACTIVE = PHONE_HMI_HEADER_ID_START + 565;
    /**
     * variable to represent is active.
     */
    public static final int RECENT_BASE_FRAGMENT_IS_ACTIVE = PHONE_HMI_HEADER_ID_START + 566;
    /**
     * variable to represent screen id.
     */
    public static final int RECENT_BASE_FRAGMENT_SCREEN_ID = PHONE_HMI_HEADER_ID_START + 567;
    /**
     * variable to represent recent status.
     */
    public static final int RECENT_BASE_FRAGMENT_RECENT_STATUS = PHONE_HMI_HEADER_ID_START + 568;
    /**
     * variable to represent contact status.
     */
    public static final int RECENT_BASE_FRAGMENT_CONTACT_STATUS = PHONE_HMI_HEADER_ID_START + 569;
    /**
     * variable to represent device data.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 570;
    /**
     * variable to represent device id.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 571;
    /**
     * variable to represent active status.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 572;
    /**
     * variable to represent operator name.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_OPERATOR_NAME = PHONE_HMI_HEADER_ID_START + 573;
    /**
     * variable to represent device name.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 574;
    /**
     * variable to represent battery charge.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_BATTERY_CHARGE = PHONE_HMI_HEADER_ID_START + 575;
    /**
     * variable to represent battery charge invalid.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_BATTERY_CHARGE_INVALID = PHONE_HMI_HEADER_ID_START + 576;
    /**
     * variable to represent display strength.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_DISPLAY_STRENGTH = PHONE_HMI_HEADER_ID_START + 577;
    /**
     * variable to represent display strength.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_DISPLAY_STRENGTH_DEFAULT = PHONE_HMI_HEADER_ID_START + 578;
    /**
     * variable to represent device details status.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_DEVICE_DETAILS_STATUS = PHONE_HMI_HEADER_ID_START + 579;
    /**
     * variable to represent device active status.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_DEVICE_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 580;
    /**
     * variable to represent device multi phone enabled status.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_MULTI_PHONE_STATUS = PHONE_HMI_HEADER_ID_START + 581;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int M_IS_MULTI_PHONE_SUPPORT_ENABLED = PHONE_HMI_HEADER_ID_START + 582;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DEVICE_DATA_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 583;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int SORTED_DEVICE_IDS = PHONE_HMI_HEADER_ID_START + 584;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int PRIMARY_DEVICE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 585;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int BOTH_DEVICES_AVAILABLE = PHONE_HMI_HEADER_ID_START + 586;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int ACTIVE_PHONE = PHONE_HMI_HEADER_ID_START + 587;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int NO_ACTIVE_PHONE = PHONE_HMI_HEADER_ID_START + 588;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int ACTIVE_PHONE_NULL = PHONE_HMI_HEADER_ID_START + 589;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DEVICE_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 590;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int SECONDARY_DEVICE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 592;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int VIEW_GET_ID = PHONE_HMI_HEADER_ID_START + 593;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int ID_PRIMARY_FRAME = PHONE_HMI_HEADER_ID_START + 594;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int INVALID_VALUE = PHONE_HMI_HEADER_ID_START + 595;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DEVICE_ID = PHONE_HMI_HEADER_ID_START + 597;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int ENTRY_TYPE = PHONE_HMI_HEADER_ID_START + 598;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int LIST_POSITION = PHONE_HMI_HEADER_ID_START + 599;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_INFO_EXIT_TO_PHONEBOOK = PHONE_HMI_HEADER_ID_START + 600;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_INFO_EXIT_TO_RECENT = PHONE_HMI_HEADER_ID_START + 601;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int NOT_CLICKED_ON_BACK_BUTTON = PHONE_HMI_HEADER_ID_START + 602;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DEVICE_ID_NULL = PHONE_HMI_HEADER_ID_START + 603;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_OF_ACTIVE_PHONE_ITSELF = PHONE_HMI_HEADER_ID_START + 604;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CURRENT_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 605;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int NEW_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 606;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int FAVORITE_COUNT = PHONE_HMI_HEADER_ID_START + 607;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int IS_DIAL_ENABLE = PHONE_HMI_HEADER_ID_START + 608;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int ADAPTER_DIAL_STATUS = PHONE_HMI_HEADER_ID_START + 609;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_NUMBER_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 610;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CALL_PRESENTER_NULL = PHONE_HMI_HEADER_ID_START + 611;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int RECENT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 612;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 613;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int SELECTED_CONTACT_NULL = PHONE_HMI_HEADER_ID_START + 614;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int NOT_FOUND_FOR = PHONE_HMI_HEADER_ID_START + 615;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int TOWING_ASSISTANCE_ENABLED = PHONE_HMI_HEADER_ID_START + 616;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int PHONE_BOOK_PRESENTER_NULL = PHONE_HMI_HEADER_ID_START + 617;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int RECENT_PRESENTER_NULL = PHONE_HMI_HEADER_ID_START + 618;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int FAVORITE = PHONE_HMI_HEADER_ID_START + 619;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int PHONE_BOOK_DATA_NULL = PHONE_HMI_HEADER_ID_START + 620;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int LIST_COUNT = PHONE_HMI_HEADER_ID_START + 621;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int RECENT_CONTACT_ID = PHONE_HMI_HEADER_ID_START + 622;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int RECENT_CONTACT_NAME = PHONE_HMI_HEADER_ID_START + 623;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int RECENT_CALL_TYPE = PHONE_HMI_HEADER_ID_START + 624;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int RECENT_CONTACT_COUNT = PHONE_HMI_HEADER_ID_START + 626;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_ID = PHONE_HMI_HEADER_ID_START + 627;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_NAME = PHONE_HMI_HEADER_ID_START + 628;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CALL_DETAILS_PRESENTER_NULL = PHONE_HMI_HEADER_ID_START + 629;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DD_JUDGEMENT_STATE = PHONE_HMI_HEADER_ID_START + 630;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int EMERGANCY_NUMBER = PHONE_HMI_HEADER_ID_START + 631;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int EMERGANCY_NUMBER_IS_EMPTY = PHONE_HMI_HEADER_ID_START + 632;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int EMERGANCY_NUMBER_LIST_IS_EMPTY = PHONE_HMI_HEADER_ID_START + 633;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int TOW_NUMBER_IS_EMPTY = PHONE_HMI_HEADER_ID_START + 634;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int UNHANDLED_VIEW_CLICK = PHONE_HMI_HEADER_ID_START + 635;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int ONSCROLL_RIGHT = PHONE_HMI_HEADER_ID_START + 636;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_LIST_FRAGMENT_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 637;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int ONSCROLL_LEFT = PHONE_HMI_HEADER_ID_START + 638;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_ADAPTER_NOT_NULL = PHONE_HMI_HEADER_ID_START + 639;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CONTACT_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 640;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int M_LAST_SCROLLED_POSITION = PHONE_HMI_HEADER_ID_START + 641;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int FAV_C_POSITION = PHONE_HMI_HEADER_ID_START + 643;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CURRENT_POSITION = PHONE_HMI_HEADER_ID_START + 644;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int LIST_ITEM_SELECTION_NOT_UPDATED = PHONE_HMI_HEADER_ID_START + 645;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int POSITION = PHONE_HMI_HEADER_ID_START + 646;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int IS_SHOWING = PHONE_HMI_HEADER_ID_START + 647;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int SET_SHOWING = PHONE_HMI_HEADER_ID_START + 648;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DEVICE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 649;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DEFAULT_CASE_HANDLED = PHONE_HMI_HEADER_ID_START + 652;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int DEVICE_SETTINGS_PRESENTER_NULL = PHONE_HMI_HEADER_ID_START + 663;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int BOTH_SINGLE_AND_MULTI_CALL_SCREENS_ARE_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 668;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int IS_ACTIVE = PHONE_HMI_HEADER_ID_START + 669;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int SINGLE_CALL_FRAGMENT_IS_ALREADY_ADDED_IN_STAGE = PHONE_HMI_HEADER_ID_START + 670;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int MULTI_CALL_FRAGMENT_IS_ALREADY_ADDED_IN_STAGE = PHONE_HMI_HEADER_ID_START + 671;
    /**
     * variable to represent the state is call transfer.
     */
    public static final int CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 672;
    /**
     * Application version details
     */
    public static final int PHONE_MAIN_ACTIVITY_VERSION = PHONE_HMI_HEADER_ID_START + 1001;
    /**
     * Version display exception
     */
    public static final int PHONE_MAIN_ACTIVITY_VERSION_DISPLAY_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 1002;
    /**
     * Phone main activity version read failed
     */
    public static final int PHONE_MAIN_ACTIVITY_VERSION_READ_FAILED = PHONE_HMI_HEADER_ID_START
            + 1003;
    /**
     * phone main activity has focus or not
     */
    public static final int PHONE_MAIN_ACTIVITY_FOCUS_STATUS = PHONE_HMI_HEADER_ID_START + 1004;
    /**
     * Phone main activity has no focus.
     */
    public static final int PHONE_MAIN_ACTIVITY_NO_FOCUS = PHONE_HMI_HEADER_ID_START + 1005;
    /**
     * Phone Broadcast popup type
     */
    public static final int PHONE_BROADCAST_POPUP_TYPE = PHONE_HMI_HEADER_ID_START + 1006;
    /**
     * Phone Broadcast set intent
     */
    public static final int PHONE_BROADCAST_SET_INTENT = PHONE_HMI_HEADER_ID_START + 1007;
    /**
     * Phone Broadcast intent data is null
     */
    public static final int PHONE_BROADCAST_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 1008;
    /**
     * Phone Broadcast intent is null
     */
    public static final int PHONE_BROADCAST_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 1009;
    /**
     * Phone Widget unidentified tab selection
     */
    public static final int PHONE_HMI_PHONE_WIDGET_UNIDENTIFIED_TAB = PHONE_HMI_HEADER_ID_START
            + 1010;
    /**
     * Phone Widget on title clicked
     */
    public static final int PHONE_HMI_PHONE_WIDGET_ON_TITLE_CLICKED = PHONE_HMI_HEADER_ID_START
            + 1011;
    /**
     * Phone Widget unidentified title clicked
     */
    public static final int PHONE_HMI_PHONE_WIDGET_TITLE_CLICK_UNIDENTIFIED_FRAGMENT =
            PHONE_HMI_HEADER_ID_START + 1012;
    /**
     * Phone Widget switch fragment
     */
    public static final int PHONE_HMI_PHONE_WIDGET_SWITCH_FRAGMENT = PHONE_HMI_HEADER_ID_START
            + 1013;
    /**
     * Phone Widget unidentified fragment switch
     */
    public static final int PHONE_HMI_PHONE_WIDGET_UNIDENTIFIED_SWITCH_FRAGMENT =
            PHONE_HMI_HEADER_ID_START + 1014;
    /**
     * Phone Widget empty device list
     */
    public static final int PHONE_HMI_PHONE_WIDGET_EMPTY_DEVICE_LIST = PHONE_HMI_HEADER_ID_START
            + 1015;
    /**
     * Phone Widget no receivers
     */
    public static final int PHONE_HMI_PHONE_WIDGET_NO_RECEIVERS = PHONE_HMI_HEADER_ID_START + 1016;
    /**
     * Phone Widget call duration screen not active
     */
    public static final int PHONE_HMI_PHONE_WIDGET_CALL_DURATION_SCREEN_NOT_ACTIVE =
            PHONE_HMI_HEADER_ID_START + 1017;
    /**
     * Phone Widget Audio transfer screen not active
     */
    public static final int PHONE_HMI_PHONE_WIDGET_AUDIO_TRANSFER_SCREEN_NOT_ACTIVE =
            PHONE_HMI_HEADER_ID_START + 1018;
    /**
     * Phone Widget mute screen not active
     */
    public static final int PHONE_HMI_PHONE_WIDGET_CALL_MUTE_SCREEN_NOT_ACTIVE =
            PHONE_HMI_HEADER_ID_START + 1019;
    /**
     * Phone Widget load screen call count
     */
    public static final int PHONE_HMI_PHONE_WIDGET_LOAD_SCREEN_CALL_COUNT =
            PHONE_HMI_HEADER_ID_START + 1020;
    /**
     * Phone Widget  single call fragment added
     */
    public static final int PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_FRAGMENT_ADDED =
            PHONE_HMI_HEADER_ID_START + 1021;
    /**
     * Phone Widget multi call fragment added
     */
    public static final int PHONE_HMI_PHONE_WIDGET_MULTI_CALL_FRAGMENT_ADDED =
            PHONE_HMI_HEADER_ID_START + 1022;
    /**
     * Phone Widget adding Background for single call
     */
    public static final int PHONE_HMI_PHONE_WIDGET_ADDING_BG_FOR_SINGLE_CALL =
            PHONE_HMI_HEADER_ID_START + 1023;
    /**
     * Phone Widget adding background for multi call
     */
    public static final int PHONE_HMI_PHONE_WIDGET_ADDING_BG_FOR_MULTI_CALL =
            PHONE_HMI_HEADER_ID_START + 1024;
    /**
     * Phone Widget remove background
     */
    public static final int PHONE_HMI_PHONE_WIDGET_REMOVE_BG = PHONE_HMI_HEADER_ID_START + 1025;
    /**
     * Phone Contact list adapter
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_GET_ITEM = PHONE_HMI_HEADER_ID_START + 1028;
    /**
     * Phone Contact list adapter item count
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ITEM_COUNT = PHONE_HMI_HEADER_ID_START
            + 1029;
    /**
     * Phone Contact list adapter drag and drop in same position
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_DRAG_DROP_IN_SAME_POSITION =
            PHONE_HMI_HEADER_ID_START + 1030;
    /**
     * Phone Contact list adapter favourite list null
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_FAV_LIST_NULL = PHONE_HMI_HEADER_ID_START
            + 1031;
    /**
     * Phone Contact list adapter contact count
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_CONTACTS_COUNT = PHONE_HMI_HEADER_ID_START
            + 1032;
    /**
     * Phone Contact list adapter search list count
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_SEARCH_LIST_COUNT =
            PHONE_HMI_HEADER_ID_START + 1033;
    /**
     * Phone Contact list adapter dial status
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_DIAL_STATUS = PHONE_HMI_HEADER_ID_START
            + 1034;
    /**
     * Phone Contact list adapter update entry type
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_ENTRY_TYPE =
            PHONE_HMI_HEADER_ID_START + 1035;
    /**
     * Phone Contact list adapter normal view contact position
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_CONTACT_POSITION =
            PHONE_HMI_HEADER_ID_START + 1036;
    /**
     * Phone Contact list adapter normal view contact name
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_NAME =
            PHONE_HMI_HEADER_ID_START + 1037;
    /**
     * Phone Contact list adapter normal view contact data is null
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_CONTACT_DATA_NULL =
            PHONE_HMI_HEADER_ID_START + 1038;
    /**
     * Phone Contact list adapter favourite view position
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_POSITION =
            PHONE_HMI_HEADER_ID_START + 1039;
    /**
     * Phone Contact list adapter favourite view contact name not found
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_NAME_NOT_FOUND =
            PHONE_HMI_HEADER_ID_START + 1040;
    /**
     * Phone Contact list adapter favourite view contact name
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_NAME =
            PHONE_HMI_HEADER_ID_START + 1041;
    /**
     * Phone Contact list adapter favourite list size
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_LIST_SIZE =
            PHONE_HMI_HEADER_ID_START + 1042;
    /**
     * Phone Contact list adapter towing assist enabled
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_TOWING_ASSIST_ENABLED =
            PHONE_HMI_HEADER_ID_START + 1043;
    /**
     * Phone Contact list adapter call feature dial available
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_CALL_FEATURE_DIAL_AVAILABLE =
            PHONE_HMI_HEADER_ID_START + 1044;
    /**
     * Phone Contact list adapter select contact image
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_SELECT_CONTACT_IMAGE =
            PHONE_HMI_HEADER_ID_START + 1046;
    /**
     * Phone Contact list adapter update search result
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_SEARCH_RESULT =
            PHONE_HMI_HEADER_ID_START + 1047;
    /**
     * Phone Contact list adapter update search invalid position
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_SEARCH_INVALID_POSITION =
            PHONE_HMI_HEADER_ID_START + 1048;
    /**
     * Phone Contact list adapter header view type
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_VIEW_TYPE_ENTER_HEADER =
            PHONE_HMI_HEADER_ID_START + 1049;
    /**
     * Phone Contact list adapter favourite list count
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_FAV_LIST_COUNT =
            PHONE_HMI_HEADER_ID_START + 1050;
    /**
     * Phone Contact list adapter onclick item name
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM_NAME =
            PHONE_HMI_HEADER_ID_START + 1051;
    /**
     * Phone Contact list adapter on click item
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM = PHONE_HMI_HEADER_ID_START
            + 1052;
    /**
     * Phone Contact list adapter list position
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_LIST_POSITION = PHONE_HMI_HEADER_ID_START
            + 1053;
    /**
     * Phone Contact list adapter update selected list item
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM =
            PHONE_HMI_HEADER_ID_START + 1054;
    /**
     * Phone Contact number list adapter item count
     */
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_ITEM_COUNT =
            PHONE_HMI_HEADER_ID_START + 1055;
    /**
     * Phone Contact number list adapter dial status
     */
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_DIAL_STATUS =
            PHONE_HMI_HEADER_ID_START + 1056;
    /**
     * Phone Contact number list adapter call feature available
     */
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_DIAL_AVAILABLE =
            PHONE_HMI_HEADER_ID_START + 1057;
    /**
     * Phone Contact number list adapter invalid item click
     */
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_INVALID_CLICK =
            PHONE_HMI_HEADER_ID_START + 1058;
    /**
     * Phone Contact number list adapter view type
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_VIEW_TYPE =
            PHONE_HMI_HEADER_ID_START + 1059;
    /**
     * Phone Contact number list adapter default view type
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEFAULT_VIEW_TYPE =
            PHONE_HMI_HEADER_ID_START + 1060;
    /**
     * Phone Contact number list adapter item view
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_ITEM_VIEW =
            PHONE_HMI_HEADER_ID_START + 1061;
    /**
     * Phone Contact number list adapter view type minus one
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_VIEW_TYPE_MINUS_ONE =
            PHONE_HMI_HEADER_ID_START + 1062;
    /**
     * Phone Contact number list adapter unhandled index
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_UNHANDLED_INDEX =
            PHONE_HMI_HEADER_ID_START + 1063;
    /**
     * Phone Contact number list adapter global dnd property
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_GLOBAL_DND_PROPERTY =
            PHONE_HMI_HEADER_ID_START + 1064;
    /**
     * Phone Contact number list adapter multi phone status
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_MULTI_PHONE_STATUS =
            PHONE_HMI_HEADER_ID_START + 1065;
    /**
     * Phone Contact number list adapter device name
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEVICE_NAME =
            PHONE_HMI_HEADER_ID_START + 1066;
    /**
     * Phone Contact number list adapter update selected item
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SELECTED_ITEM =
            PHONE_HMI_HEADER_ID_START + 1067;
    /**
     * Phone Contact number list adapter update set projection
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SET_PROJECTION =
            PHONE_HMI_HEADER_ID_START + 1068;
    /**
     * Phone Contact number list adapter invalid profile type
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_UPDATE_SET_PROJECTION_INVALID_PROFILE_TYPE =
            PHONE_HMI_HEADER_ID_START + 1069;
    /**
     * Phone Contact number list adapter profile type for drawable
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_DRAWABLE_FOR_PROJECTION_PROFILE_TYPE =
            PHONE_HMI_HEADER_ID_START + 1070;
    /**
     * Phone Contact number list adapter default profile type for drawable
     */
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_DRAWABLE_FOR_DEFAULT_PROJECTION_PROFILE_TYPE =
            PHONE_HMI_HEADER_ID_START + 1071;
    /**
     * Device ID of Phone function Icon
     */
    public static final int DEVICE_LIST_ADAPTER_PHONE_ICON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 1072;
    /**
     * Device ID of Media function Icon
     */
    public static final int DEVICE_LIST_ADAPTER_MEDIA_ICON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 1073;
    /**
     * Device ID of Projection function Icon
     */
    public static final int DEVICE_LIST_ADAPTER_PROJECTION_ICON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 1074;
    /**
     * CallViewHandler child position no match.
     */
    public static final int CALL_VIEW_HANDLER_NO_CHILD_MATCH =
            PHONE_HMI_HEADER_ID_START + 1075;
    /**
     * CallViewHandler child position match.
     */
    public static final int CALL_VIEW_HANDLER_CHILD_MATCH =
            PHONE_HMI_HEADER_ID_START + 1076;
    /**
     * CallViewHandler favorite contact
     */
    public static final int CALL_VIEW_HANDLER_FAVORITE =
            PHONE_HMI_HEADER_ID_START + 1077;
    /**
     * CallViewHandler not favorite contact
     */
    public static final int CALL_VIEW_HANDLER_NOT_FAVORITE =
            PHONE_HMI_HEADER_ID_START + 1078;
    /**
     * SingleCallFragment not a saved contact.
     */
    public static final int SINGLE_CALL_FRAGMENT_NOT_SAVED_CONTACT =
            PHONE_HMI_HEADER_ID_START + 1081;
    /**
     * SingleCallFragment contact type.
     */
    public static final int SINGLE_CALL_FRAGMENT_CONTACT_TYPE =
            PHONE_HMI_HEADER_ID_START + 1082;
    /**
     * PhoneBookModel matched index position.
     */
    public static final int PHONE_BOOK_MATCH_CONTACT_INDEX =
            PHONE_HMI_HEADER_ID_START + 1083;
    /**
     * Contact list letter popup adapter list position.
     */
    public static final int
            PHONE_CONTACT_LIST_ADAPTER_LETTER_POPUP_LIST_POSITION =
            PHONE_HMI_HEADER_ID_START + 1084;
    /**
     * Contact list letter popup section name display value.
     */
    public static final int
            PHONE_CONTACT_LIST_LETTER_POPUP_SECTION_NAME_VALUE =
            PHONE_HMI_HEADER_ID_START + 1085;
    /**
     * Contact list letter popup section name display value.
     */
    public static final int
            PHONE_CONTACT_LIST_LETTER_POPUP_SECTION_NAME =
            PHONE_HMI_HEADER_ID_START + 1086;
    /**
     * device Id when deleting a device from HU.
     */
    public static final int PHONE_DEVICE_SETTINGS_DEVICE_ID_ON_DELETION
            = PHONE_HMI_HEADER_ID_START + 1087;
    /**
     * Audiostate when playing DTMF
     */
    public static final int KEYPAD_FRAGMENT_PLAY_DTMF =
            PHONE_HMI_HEADER_ID_START + 1088;
    /**
     * Contact list adapter position.
     */
    public static final int
            PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ADAPTER_POSITION =
            PHONE_HMI_HEADER_ID_START + 1089;
    /**
     * Contact list item click position.
     */
    public static final int
            PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_ITEM_CLICK_POSITION =
            PHONE_HMI_HEADER_ID_START + 1090;
    /**
     * Device settings actual position on scroll left.
     */
    public static final int
            PHONE_DEVICE_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_LEFT =
            PHONE_HMI_HEADER_ID_START + 1091;
    /**
     * Device settings actual position on scroll right.
     */
    public static final int
            PHONE_DEVICE_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_RIGHT =
            PHONE_HMI_HEADER_ID_START + 1092;
    /**
     * Dnd settings actual position on scroll left.
     */
    public static final int
            PHONE_DND_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_LEFT =
            PHONE_HMI_HEADER_ID_START + 1093;
    /**
     * Dnd settings actual position on scroll right.
     */
    public static final int
            PHONE_DND_SETTINGS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_RIGHT =
            PHONE_HMI_HEADER_ID_START + 1094;
    /**
     * variable to represent the mute status.
     */
    public static final int PHONE_CALL_DETAILS_MODEL_DIAL_MUTE_STATUS =
            PHONE_HMI_HEADER_ID_START + 1095;
    /**
     * variable to represent the mute status.
     */
    public static final int PHONE_INCOMING_STATUS_CHANGE_MUTE_STATUS =
            PHONE_HMI_HEADER_ID_START + 1096;
    /**
     * Call details model call duration value
     */
    public static final int PHONE_CALL_DETAILS_MODEL_CALL_DURATION = PHONE_HMI_HEADER_ID_START + 1097;
    /*
     * variable to represent call data is null.
     */
    public static final int SINGLE_CALL_FRAGMENT_CALL_DATALIST_NULL = PHONE_HMI_HEADER_ID_START + 1107;
    /**
     * variable to represent bind success value.
     */
    public static final int PHONE_FRAGMENT_CONSTRUCTOR_BIND_SUCCESS_VALUE = PHONE_HMI_HEADER_ID_START + 1108;
    /**
     * variable to represent phoneServiceStatus.
     */
    public static final int PHONE_FRAGMENT_ON_CREATE_VIEW_PHONE_SERVICE_STATUS = PHONE_HMI_HEADER_ID_START + 1109;
    /**
     * variable to represent DeviceManagerServiceStatus.
     */
    public static final int PHONE_FRAGMENT_ON_CREATE_VIEW_DEVM_SERVICE_STATUS = PHONE_HMI_HEADER_ID_START + 1110;
    /**
     * variable to represent getLastViewedTab.
     */
    public static final int PHONE_FRAGMENT_LOAD_SCREEN_LAST_VIEWED_SCREEN = PHONE_HMI_HEADER_ID_START + 1111;
    /**
     * variable to represent switchTabOnProfileChange mPreviousTab.
     */
    public static final int PHONE_FRAGMENT_SWITCH_TAB_ON_PROFILE_CHANGE_PREVIOUS_TAB = PHONE_HMI_HEADER_ID_START + 1112;
    /**
     * variable to represent switchToCallTab getCurrentPageIndex.
     */
    public static final int PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_GET_CURRENT_PAGE_INDEX = PHONE_HMI_HEADER_ID_START + 1113;
    /**
     * variable to represent switchToCallTab Call tab not available.
     */
    public static final int PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_CALL_TAB_NOT_AVAILABLE = PHONE_HMI_HEADER_ID_START + 1114;
    /**
     * variable to represent resetPhoneTab PreviousTab.
     */
    public static final int PHONE_FRAGMENT_RESET_PHONE_TAB_PREVIOUS_TAB = PHONE_HMI_HEADER_ID_START + 1115;
    /**
     * variable to represent onDisconnected hfpSupportedDevicesCount.
     */
    public static final int PHONE_FRAGMENT_ON_DISCONNECTED_HFP_SUPPORTED_DEVICES_COUNT
            = PHONE_HMI_HEADER_ID_START + 1116;
    /**
     * variable to represent onDisconnected hfpSupportedDevicesCount.
     */
    public static final int PHONE_FRAGMENT_ON_CONNECTED_HFP_SUPPORTED_DEVICES_COUNT = PHONE_HMI_HEADER_ID_START + 1117;
    /**
     * variable to represent loadLastTab call ActiveStatus.
     */
    public static final int PHONE_FRAGMENT_LOAD_LAST_TAB_CALL_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 1118;
    /**
     * variable to represent enableDisableTab tabId
     */
    public static final int PHONE_FRAGMENT_ENABLE_DISABLE_TAB_TAB_ID = PHONE_HMI_HEADER_ID_START + 1120;
    /**
     * variable to represent enableDisableTab tab status
     */
    public static final int PHONE_FRAGMENT_ENABLE_DISABLE_TAB_TAB_STATUS = PHONE_HMI_HEADER_ID_START + 1121;
    /**
     * variable to represent enableDisableTab current tab status
     */
    public static final int PHONE_FRAGMENT_ENABLE_DISABLE_TAB_CURRENT_TAB_STATUS = PHONE_HMI_HEADER_ID_START + 1122;
    /**
     * variable to represent onPageSelected currentTabIndex
     */
    public static final int PHONE_FRAGMENT_ON_PAGE_SELECTED_CURRENT_TAB_INDEX = PHONE_HMI_HEADER_ID_START + 1123;
    /**
     * variable to represent updatePreviousTab PreviousTab
     */
    public static final int PHONE_FRAGMENT_UPDATE_PREVIOUS_TAB_PREVIOUS_TAB
            = PHONE_HMI_HEADER_ID_START + 11128;
    /**
     * variable to represent updatePreviousTab CurrentTab
     */
    public static final int PHONE_FRAGMENT_UPDATE_PREVIOUS_TAB_CURRENT_TAB
            = PHONE_HMI_HEADER_ID_START + 1129;
    /**
     * variable to represent onPersonalAccountStatusChanged PhoneModuleActive status
     */
    public static final int PHONE_FRAGMENT_ON_PERSONAL_ACCOUNT_STATUS_CHANGED_PHONE_MODULE_ACIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1130;
    /**
     * variable to represent loadPhoneBook onPageSelected
     */
    public static final int PHONE_BOOK_FRAGMENT_LOAD_PHONE_BOOK_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 1131;
    /**
     * variable to represent loadPhoneBook device id
     */
    public static final int PHONE_BOOK_FRAGMENT_LOAD_PHONE_BOOK_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1132;
    /**
     * variable to represent loadPhoneBook mPbapProfileConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_LOAD_PHONE_BOOK_PBAP_PROFILE_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1133;
    /**
     * variable to represent onPbapStateChanged device id
     */
    public static final int PHONE_BOOK_FRAGMENT_ON_PBAP_STATE_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1134;
    /**
     * variable to represent onMultiPhoneStatusChanged mIsActive
     */
    public static final int PHONE_BOOK_FRAGMENT_MULTI_PHONE_STATUS_CHANGED_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1135;
    /**
     * variable to represent notifyContactsListChanged  PbapProfileConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_PBAP_PROFILE_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1136;
    /**
     * variable to represent notifyContactsListChanged  invalid ConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_INVALID_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1137;
    /**
     * variable to represent notifyContactsListDownloadComplete PbapProfileConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_CONTACT_LIST_DOWNLOAD_COMPLETE_PBAP_PROFILE_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1138;
    /**
     * variable to represent onActivePhoneChanged device id
     */
    public static final int PHONE_BOOK_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1139;
    /**
     * variable to represent onActivePhoneChanged deviceData
     */
    public static final int PHONE_BOOK_FRAGMENT_ON_ACTIVE_PHONE_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 1140;
    /**
     * variable to represent updateConnectionStatus ConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_UPDATE_CONNECTION_STATUS_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1141;
    /**
     * variable to represent updateConnectionStatus contactListCount
     */
    public static final int PHONE_BOOK_FRAGMENT_UPDATE_CONNECTION_STATUS_CONTACT_LIST_COUNT
            = PHONE_HMI_HEADER_ID_START + 1142;
    /**
     * variable to represent updateConnectionStatus  invalid ConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_UPDATE_CONNECTION_STATUS_INVALID_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1143;
    /**
     * variable to represent notifyDownloadStateChanged activeDeviceId
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_ACTIVE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1144;
    /**
     * variable to represent notifyDownloadStateChanged deviceId
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1145;
    /**
     * variable to represent notifyDownloadStateChanged downloadState
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_DOWNLOAD_STATE
            = PHONE_HMI_HEADER_ID_START + 1146;
    /**
     * variable to represent notifyDownloadStateChanged PbapProfileConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_PBAP_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1147;
    /**
     * variable to represent notifyDownloadStateChanged contactsCount
     */
    public static final int PHONE_BOOK_FRAGMENT_NOTIFY_DOWNLOAD_STATE_CHANGE_CONTACT_COUNT
            = PHONE_HMI_HEADER_ID_START + 1148;
    /**
     * variable to represent getPbapProfileConnectionStatus PbapProfileConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_GET_PBAP_PROFILE_CONN_STATUS_PBAP_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1149;
    /**
     * variable to represent updatePhoneBookScreen contactsListCount
     */
    public static final int PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_CONTACT_LIST_COUNT
            = PHONE_HMI_HEADER_ID_START + 1150;
    /**
     * variable to represent displayFragment ScreenId
     */
    public static final int PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1151;
    /**
     * variable to represent displayFragment Invalid ScreenId
     */
    public static final int PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_INVALID_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 11552;
    /**
     * variable to represent getActivePhoneConnectionStatus deviceId
     */
    public static final int PHONE_BOOK_FRAGMENT_GET_ACTIVE_PHONE_CONN_STATUS_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1153;
    /**
     * variable to represent getActivePhoneConnectionStatus PBAP connection Status
     */
    public static final int PHONE_BOOK_FRAGMENT_GET_ACTIVE_PHONE_CONN_PBAP_CONN_STATUS
            = PHONE_HMI_HEADER_ID_START + 1154;
    /**
     * variable to represent getIsActive IsActive
     */
    public static final int PHONE_BOOK_FRAGMENT_GET_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1155;
    /**
     * variable to represent onPageUnSelected
     */
    public static final int PHONE_BOOK_FRAGMENT_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 1156;
    /**
     * variable to represent Display fragment screen id
     */
    public static final int PHONE_BOOK_BASE_FRAGMENT_DISPLAY_FRAGMENT_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1157;
    /**
     * variable to represent onPageSelected PhoneBook isActive
     */
    public static final int PHONE_BOOK_BASE_FRAGMENT_ON_PAGE_SELECTED_PHONE_BOOK_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1158;
    /**
     * variable to represent onPageSelected ContactInfo isActive
     */
    public static final int PHONE_BOOK_BASE_FRAGMENT_ON_PAGE_SELECTED_CONTACT_INFO_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1159;
    /**
     * variable to represent onPageUnSelected
     */
    public static final int PHONE_BOOK_BASE_FRAGMENT_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 1160;
    /**
     * variable to represent onCreateView Entry Type
     */
    public static final int PBAP_NOT_SUPPORTED_FRAGMENT_ON_CREATE_VIEW_ENTRY_TYPE
            = PHONE_HMI_HEADER_ID_START + 1161;
    /**
     * variable to represent onCreateView device id
     */
    public static final int PBAP_NOT_SUPPORTED_FRAGMENT_ON_CREATE_VIEW_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1162;
    /**
     * variable to represent onEmergencyItemClicked phone number  empty
     */
    public static final int PBAP_NOT_SUPPORTED_FRAGMENT_ON_EMEERGENCY_ITEM_CLICKED_PHONE_NUMBER_EMPTY
            = PHONE_HMI_HEADER_ID_START + 1163;
    /**
     * variable to represent onEmergencyItemClicked emergency number  empty
     */
    public static final int PBAP_NOT_SUPPORTED_FRAGMENT_ON_EMERGENCY_ITEM_CLICKED_EMERGENCY_NUMBER_EMPTY
            = PHONE_HMI_HEADER_ID_START + 1164;
    /**
     * variable to represent onTowingItemClicked phone number  empty
     */
    public static final int PBAP_NOT_SUPPORTED_FRAGMENT_ON_TOWING_ITEM_CLICKED_PHONE_NUMBER_EMPTY
            = PHONE_HMI_HEADER_ID_START + 1165;
    /**
     * variable to represent onTowingItemClicked emergency number  empty
     */
    public static final int PBAP_NOT_SUPPORTED_FRAGMENT_ON_TOWING_ITEM_CLICKED_EMERGENCY_NUMBER_EMPTY
            = PHONE_HMI_HEADER_ID_START + 1166;
    /**
     * variable to represent getIsActive mIsActive
     */
    public static final int PBAP_NOT_SUPPORTED_FRAGMENT_GET_ACTIVE_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1167;
    /**
     * variable to represent onClick unhandled button
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_ON_CLICK_UNHANDLED_BUTTON
            = PHONE_HMI_HEADER_ID_START + 1183;
    /**
     * variable to represent getActiveStatus isActive
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1184;
    /**
     * variable to represent setActiveStatus isActive
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_SET_ACTIVE_STATUS_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1185;
    /**
     * variable to represent setActiveStatus isActive
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_REFRESH_SCREEN_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1186;
    /**
     * variable to represent updateCallScreen getCallStatus
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_CALLDATA
            = PHONE_HMI_HEADER_ID_START + 1187;
    /**
     * variable to represent updateCallScreen getCallNumber
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_GET_CALL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 1188;
    /**
     * variable to represent updateCallScreen getCallId
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_GET_CALL_ID
            = PHONE_HMI_HEADER_ID_START + 1189;
    /**
     * variable to represent updateCallScreen default case
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_DEFAULT_CASE
            = PHONE_HMI_HEADER_ID_START + 1190;
    /**
     * variable to represent updateCallScreen  Is hold call Available
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_IS_HOLD_CALL_AVILABLE
            = PHONE_HMI_HEADER_ID_START + 1191;
    /**
     * variable to represent updateCallDuration call id
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_DURATION_CALL_ID
            = PHONE_HMI_HEADER_ID_START + 1192;
    /**
     * variable to represent callAudioTransferStatusChanged device id
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1193;
    /**
     * variable to represent callAudioTransferStatusChanged Audio State
     */
    public static final int MULTI_CALL_WIDGET_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_AUDIO_STATE
            = PHONE_HMI_HEADER_ID_START + 1194;
    /**
     * variable to represent onClick unhandled button
     */
    public static final int MULTI_CALL_FRAGMENT_ON_CLICK_UNHANDLED_BUTTON
            = PHONE_HMI_HEADER_ID_START + 1195;
    /**
     * variable to represent getActiveStatus isActive
     */
    public static final int MULTI_CALL_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1196;
    /**
     * variable to represent setActiveStatus isActive
     */
    public static final int MULTI_CALL_FRAGMENT_SET_ACTIVE_STATUS_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1197;
    /**
     * variable to represent setActiveStatus isActive
     */
    public static final int MULTI_CALL_FRAGMENT_REFRESH_SCREEN_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1198;
    /**
     * variable to represent updateCallScreen getCallStatus
     */
    public static final int MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_CALLDATA
            = PHONE_HMI_HEADER_ID_START + 1199;
    /**
     * variable to represent updateCallScreen getCallNumber
     */
    public static final int MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_PERSNL_DATA
            = PHONE_HMI_HEADER_ID_START + 1200;
    /**
     * variable to represent updateCallScreen getCallId
     */
    public static final int MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_GET_CALL_ID
            = PHONE_HMI_HEADER_ID_START + 1201;
    /**
     * variable to represent updateCallScreen default case
     */
    public static final int MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_DEFAULT_CASE
            = PHONE_HMI_HEADER_ID_START + 1202;
    /**
     * variable to represent updateCallScreen  Is hold call Available
     */
    public static final int MULTI_CALL_FRAGMENT_UPDATE_CALL_SCREEN_IS_HOLD_CALL_AVILABLE
            = PHONE_HMI_HEADER_ID_START + 1203;
    /**
     * variable to represent updateCallDuration call id
     */
    public static final int MULTI_CALL_FRAGMENT_UPDATE_CALL_DURATION_CALL_ID
            = PHONE_HMI_HEADER_ID_START + 1204;
    /**
     * variable to represent callAudioTransferStatusChanged device id
     */
    public static final int MULTI_CALL_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1205;
    /**
     * variable to represent callAudioTransferStatusChanged Audio State
     */
    public static final int MULTI_CALL_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_AUDIO_STATE
            = PHONE_HMI_HEADER_ID_START + 1206;
    /**
     * variable to represent  setPhoneButtonText hfpStatus
     */
    public static final int MAKE_PHONE_FAVOURITE_FRAGMENT_SET_PHONE_BUTTON_TEXT_HFP_STATUS
            = PHONE_HMI_HEADER_ID_START + 1208;
    /**
     * variable to represent  setPhoneButtonText btsaStatus
     */
    public static final int MAKE_PHONE_FAVOURITE_FRAGMENT_SET_PHONE_BUTTON_TEXT_BTSA_STATUS
            = PHONE_HMI_HEADER_ID_START + 1209;
    /**
     * variable to represent onCreateView mActiveDeviceId
     */
    public static final int KEYPAD_FRAGMENT_ON_CREATE_VIEW_ACTIVE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1212;
    /**
     * variable to represent onClick UIComponent getId
     */
    public static final int KEYPAD_FRAGMENT_ON_CLICK_UICOMPONENT_GET_ID
            = PHONE_HMI_HEADER_ID_START + 1213;
    /**
     * variable to represent onClick UIComponent invalid getId
     */
    public static final int KEYPAD_FRAGMENT_ON_CLICK_UICOMPONENT_INVALID_GET_ID
            = PHONE_HMI_HEADER_ID_START + 1214;
    /**
     * variable to represent onLongClick UIComponent getId
     */
    public static final int KEYPAD_FRAGMENT_ON_LONG_CLICK_UICOMPONENT_GET_ID
            = PHONE_HMI_HEADER_ID_START + 1215;
    /**
     * variable to represent onLongClick UIComponent invalid getId
     */
    public static final int KEYPAD_FRAGMENT_ON_LONG_CLICK_UICOMPONENT_INVALID_GET_ID
            = PHONE_HMI_HEADER_ID_START + 1216;
    /**
     * variable to represent onTouch UIComponent getId
     */
    public static final int KEYPAD_FRAGMENT_ON_TOUCH_UICOMPONENT_GET_ID
            = PHONE_HMI_HEADER_ID_START + 1217;
    /**
     * variable to represent onTouch UIComponent invalid component
     */
    public static final int KEYPAD_FRAGMENT_ON_TOUCH_UICOMPONENT_INVALID_COMPONENT
            = PHONE_HMI_HEADER_ID_START + 1218;
    /**
     * variable to represent setKeypadCallOption DeviceList size
     */
    public static final int KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_DEVICE_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 1219;
    /**
     * variable to represent setCallButtonEnable DeviceList size
     */
    public static final int KEYPAD_FRAGMENT_SET_CALL_BUTTON_ENABLE_DEVICE_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 1220;
    /**
     * variable to represent setCallButtonEnable call size
     */
    public static final int KEYPAD_FRAGMENT_SET_CALL_BUTTON_ENABLE_CALL_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 1221;
    /**
     * variable to represent setCallButtonEnable call state not hold
     */
    public static final int KEYPAD_FRAGMENT_SET_CALL_BUTTON_ENABLE_CALL_STATE_NOT_HOLD
            = PHONE_HMI_HEADER_ID_START + 1222;
    /**
     * variable to represent getActiveStatus IsActive
     */
    public static final int KEYPAD_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1223;
    /**
     * variable to represent addNumber mIsAutoFilled
     */
    public static final int KEYPAD_FRAGMENT_ADD_NUMBER_IS_AUTO_FILLED
            = PHONE_HMI_HEADER_ID_START + 1224;
    /**
     * variable to represent addNumber fullNumber
     */
    public static final int KEYPAD_FRAGMENT_ADD_NUMBER_FULL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 1225;
    /**
     * variable to represent addNumber cursorPosition
     */
    public static final int KEYPAD_FRAGMENT_ADD_NUMBER_CURSOR_POSITION
            = PHONE_HMI_HEADER_ID_START + 1226;
    /**
     * variable to represent playDtmfTone digit
     */
    public static final int KEYPAD_FRAGMENT_PLAY_DTMF_TONE_DIGIT
            = PHONE_HMI_HEADER_ID_START + 1229;
    /**
     * variable to represent backspaceHandler Motion Event action
     */
    public static final int KEYPAD_FRAGMENT_BACK_SPACE_HANDLER_MOTION_EVENT_ACTION
            = PHONE_HMI_HEADER_ID_START + 1230;
    /**
     * variable to represent backspaceHandler Motion Event invalid action
     */
    public static final int KEYPAD_FRAGMENT_BACK_SPACE_HANDLER_MOTION_EVENT_INVALID_ACTION
            = PHONE_HMI_HEADER_ID_START + 1231;
    /**
     * variable to represent deleteNumber mIsAutoFilled
     */
    public static final int KEYPAD_FRAGMENT_DELETE_NUMBER_IS_AUTO_FILLED
            = PHONE_HMI_HEADER_ID_START + 1232;
    /**
     * variable to represent deleteNumber deviceId
     */
    public static final int KEYPAD_FRAGMENT_DELETE_NUMBER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1233;
    /**
     * variable to represent deleteNumber fullNumber
     */
    public static final int KEYPAD_FRAGMENT_DELETE_NUMBER_FULL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 1234;
    /**
     * variable to represent dialNumber buttonId
     */
    public static final int KEYPAD_FRAGMENT_DIAL_NUMBER_BUTTON_ID
            = PHONE_HMI_HEADER_ID_START + 1235;
    /**
     * variable to represent dialNumber DeviceList size more than 2
     */
    public static final int KEYPAD_FRAGMENT_DIAL_NUMBER_DEVICE_LIST_MORE_THAN_TWO
            = PHONE_HMI_HEADER_ID_START + 1236;
    /**
     * variable to represent onActivePhoneChanged deviceId
     */
    public static final int KEYPAD_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1237;
    /**
     * variable to represent notifyKeypadSearchResult searchResultNumber
     */
    public static final int KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_NUMBER
            = PHONE_HMI_HEADER_ID_START + 1239;
    /**
     * variable to represent notifyKeypadSearchResult searchResultCount
     */
    public static final int KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_COUNT
            = PHONE_HMI_HEADER_ID_START + 1240;
    /**
     * variable to represent notifyKeypadSearchResult searchTextLength
     */
    public static final int KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_TEXT_LENGTH
            = PHONE_HMI_HEADER_ID_START + 1241;
    /**
     * variable to represent notifyKeypadSearchResult searchResultNumberLength
     */
    public static final int KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_NUMBER_LENGTH
            = PHONE_HMI_HEADER_ID_START + 1242;
    /**
     * variable to represent onClick clicked
     */
    public static final int FAVOURITE_WIDGET_FRAGMENT_ON_CLICK
            = PHONE_HMI_HEADER_ID_START + 1243;
    /**
     * variable to represent  getMovementFlags movementFlag
     */
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_GET_MOVEMENT_FLAG_MOVEMENT_FLAG
            = PHONE_HMI_HEADER_ID_START + 1252;
    /**
     * variable to represent  clearView DragPosition
     */
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_CLEAR_VIEW_DRAG_POSITION
            = PHONE_HMI_HEADER_ID_START + 1253;
    /**
     * variable to represent  onMove DragFromPosition
     */
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_ON_MOVE_DRAG_FROM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1254;
    /**
     * variable to represent  onMove isMovePossible
     */
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_ON_MOVE_IS_MOVE_POSSIBLE
            = PHONE_HMI_HEADER_ID_START + 1255;
    /**
     * variable to represent  canDropOver isDropPossible
     */
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_CAN_DROP_OVER_IS_DROP_POSSIBLE
            = PHONE_HMI_HEADER_ID_START + 1256;
    /**
     * variable to represent  isViewHolderNotInFavouriteList isFavourite
     */
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_IS_VIEW_HOLDER_NOT_IN_FAVOURITE_LIST_IS_FAVOURITE
            = PHONE_HMI_HEADER_ID_START + 1257;
    /**
     * variable to represent  getIsActive isActive
     */
    public static final int DOWNLOADING_FRAGMENT_GET_IS_ACTIVE_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1258;
    /**
     * variable to represent  onClick unhandled button
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_ON_CLICK_UNHANDLED_BUTTON
            = PHONE_HMI_HEADER_ID_START + 1259;
    /**
     * variable to represent  onCustomMsgClick custom message screen instance is available
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_ON_CUSTOM_MSG_CLICK_INSTANCE_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 1260;
    /**
     * variable to represent isDeviceIdSame  previousDeviceData DeviceID
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_IS_DEVICE_ID_SAME_PREVIOUS_DEVICEDATA_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1261;
    /**
     * variable to represent isDeviceIdSame  DeviceData DeviceID
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_IS_DEVICE_ID_SAME_DEVICEDATA_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1262;
    /**
     * variable to represent isDeviceIdSame  STATUS
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_IS_DEVICE_ID_SAME_STATUS
            = PHONE_HMI_HEADER_ID_START + 1263;
    /**
     * variable to represent isShowing
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_IS_SHOWING
            = PHONE_HMI_HEADER_ID_START + 1264;
    /**
     * variable to represent setIsShowing
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_SET_IS_SHOWING
            = PHONE_HMI_HEADER_ID_START + 1265;
    /**
     * variable to represent onScrollLeft stepSize
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_LEFT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1266;
    /**
     * variable to represent onScrollLeft ContactListFragment not active
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_LEFT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1267;
    /**
     * variable to represent onScrollLeft stepSize
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_RIGHT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1268;
    /**
     * variable to represent onScrollLeft ContactListFragment not active
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_ON_SCROLL_RIGHT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1269;
    /**
     * variable to represent changeListItemPositionUp SelectedItemPosition
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1270;
    /**
     * variable to represent changeListItemPositionUp SelectedItem not updated
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_SELECTED_ITEM_NOT_UPDATED
            = PHONE_HMI_HEADER_ID_START + 1271;
    /**
     * variable to represent changeListItemPositionDown SelectedItemPosition
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1272;
    /**
     * variable to represent changeListItemPositionDown SelectedItem not updated
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_SELECTED_ITEM_NOT_UPDATED
            = PHONE_HMI_HEADER_ID_START + 1273;
    /**
     * variable to represent validateAndSetListPosition SelectedItemPosition
     */
    public static final int DND_SETTINGS_LIST_FRAGMENT_VALIDATE_AND_SET_LIST_POSITION_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1274;
    /**
     * variable to represent initKeyboard EditTxtCustomMessage
     */
    public static final int DND_CUSTOM_MESSAGE_FRAGMENT_INIT_KEYBOARD_EDIT_TXT_CUSTOM_MESSAGE
            = PHONE_HMI_HEADER_ID_START + 1275;
    /**
     * variable to represent onClick mTextLength
     */
    public static final int DND_CUSTOM_MESSAGE_FRAGMENT_ON_CLICK_TEXT_LENGTH
            = PHONE_HMI_HEADER_ID_START + 1276;
    /**
     * variable to represent onKeyBoardBackSpacePress mTextLength
     */
    public static final int DND_CUSTOM_MESSAGE_FRAGMENT_ON_KEYBOARD_BACK_SPACE_PRESS_TEXT_LENGTH
            = PHONE_HMI_HEADER_ID_START + 1277;
    /**
     * variable to represent onDdStateChanged JudgementState
     */
    public static final int DND_CUSTOM_MESSAGE_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_STATE
            = PHONE_HMI_HEADER_ID_START + 1278;
    /**
     * variable to represent onDeviceSettingsItemClick deviceSettingsListId
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_CLICK_DEVICE_SETTING_LIST_ID
            = PHONE_HMI_HEADER_ID_START + 1286;
    /**
     * variable to represent onDeviceSettingsItemClick invalid deviceSettingsListId
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_CLICK_INVALID_DEVICE_SETTING_LIST_ID
            = PHONE_HMI_HEADER_ID_START + 1287;
    /**
     * variable to represent onDeviceSettingsItemStatusChange status
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_STATUS_CHANGE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1288;
    /**
     * variable to represent onDeviceSettingsItemStatusChange index
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_STATUS_CHANGE_INDEX
            = PHONE_HMI_HEADER_ID_START + 1289;
    /**
     * variable to represent onDeviceSettingsItemStatusChange unhandled index
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_SETTINGS_ITEM_STATUS_CHANGE_UNHANDLED_INDEX
            = PHONE_HMI_HEADER_ID_START + 1290;
    /**
     * variable to represent onProfileItemStatusChange status
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_PROFILE_ITEM_STATUS_CHANGE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1291;
    /**
     * variable to represent onProfileItemStatusChange index
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_PROFILE_ITEM_STATUS_CHANGE_INDEX
            = PHONE_HMI_HEADER_ID_START + 1292;
    /**
     * variable to represent  onDeviceDataStatusChanged DeviceData currentDeviceId
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_DATA_STATUS_CHANGED_CURRENT_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1293;
    /**
     * variable to represent   onDeviceDataStatusChanged DeviceData receivedDeviceId
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_DEVICE_DATA_STATUS_CHANGED_RECEIVED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1294;
    /**
     * variable to represent   updateConnectDisconnectDeviceItem DeviceId
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_UPDATE_CONNECT_DISCONNECT_DEVICE_ITEM_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1295;
    /**
     * variable to represent   updateConnectDisconnectDeviceItem list item name
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_UPDATE_CONNECT_DISCONNECT_ITEM_LIST_ITEM_NAME
            = PHONE_HMI_HEADER_ID_START + 1296;
    /**
     * variable to represent   updateDownloadDataListItem DeviceId
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_UPDATE_DOWNLOAD_DATA_LIST_ITEM_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1297;
    /**
     * variable to represent   updateDownloadDataListItem list item name
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_UPDATE_DOWNLOAD_DATA_LIST_ITEM_LIST_ITEM_NAME
            = PHONE_HMI_HEADER_ID_START + 1298;
    /**
     * variable to represent   isShowing
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_IS_SHOWING
            = PHONE_HMI_HEADER_ID_START + 1299;
    /**
     * variable to represent  setIsShowing
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_SET_IS_SHOWING
            = PHONE_HMI_HEADER_ID_START + 1301;
    /**
     * variable to represent onScrollLeft stepSize
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_LEFT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1302;
    /**
     * variable to represent onScrollLeft ContactListFragment not active
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_LEFT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1303;
    /**
     * variable to represent onScrollRight stepSize
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_RIGHT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1304;
    /**
     * variable to represent onScrollLeft ContactListFragment not active
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_SCROLL_RIGHT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1305;
    /**
     * variable to represent changeListItemPositionUp mSelectedItemPosition
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_CURRENT_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1306;
    /**
     * variable to represent changeListItemPositionUp list item selection not updated
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_LIST_ITEM_SELECTION_NOT_UPDATED
            = PHONE_HMI_HEADER_ID_START + 1307;
    /**
     * variable to represent changeListItemPositionDown mSelectedItemPosition
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_CURRENT_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1308;
    /**
     * variable to represent changeListItemPositionDown list item selection not updated
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_LIST_ITEM_SELECTION_NOT_UPDATED
            = PHONE_HMI_HEADER_ID_START + 1309;
    /**
     * variable to represent validateAndSetListPosition mSelectedItemPosition
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_VALIDATE_AND_LIST_POSITION_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1310;
    /**
     * variable to represent onCreateView mDdJudgementState
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CREATE_DD_JUDGEMENT_STATE
            = PHONE_HMI_HEADER_ID_START + 1311;
    /**
     * variable to represent isShowing
     */
    public static final int DEVICE_LIST_FRAGMENT_IS_SHOWING
            = PHONE_HMI_HEADER_ID_START + 1312;
    /**
     * variable to represent isShowing
     */
    public static final int DEVICE_LIST_FRAGMENT_SET_IS_SHOWING
            = PHONE_HMI_HEADER_ID_START + 1313;
    /**
     * variable to represent onClick mDdJudgementState
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_DD_JUDGEMENT_STATE
            = PHONE_HMI_HEADER_ID_START + 1314;
    /**
     * variable to represent onClickDeviceList items
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_LIST_ITEMS
            = PHONE_HMI_HEADER_ID_START + 1315;
    /**
     * variable to represent onClickDeviceList device id
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_LIST_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1316;
    /**
     * variable to represent onClickAudioIcon items
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_AUDIO_ICON_ITEMS
            = PHONE_HMI_HEADER_ID_START + 1317;
    /**
     * variable to represent onClickAudioIcon device id
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_AUDIO_ICON_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1318;
    /**
     * variable to represent onClickDeviceName ListData
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_NAME_LIST_DATA
            = PHONE_HMI_HEADER_ID_START + 1321;
    /**
     * variable to represent updateConnectionStatusDeviceItem ListData is device connected
     */
    public static final int DEVICE_LIST_FRAGMENT_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_IS_DEVICE_CONNECTED
            = PHONE_HMI_HEADER_ID_START + 1322;
    /**
     * variable to represent updateConnectionStatusDeviceItem disconnect device
     */
    public static final int DEVICE_LIST_FRAGMENT_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_DISCONNECT_DEVICE
            = PHONE_HMI_HEADER_ID_START + 1323;
    /**
     * variable to represent handleDeviceConnection connect device
     */
    public static final int DEVICE_LIST_FRAGMENT_HANDLE_DEVICE_CONNECTION_CONNECT_DEVICE
            = PHONE_HMI_HEADER_ID_START + 1324;
    /**
     * variable to represent onClickDeviceSettings ListData
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_SETTINGS_LIST_DATA
            = PHONE_HMI_HEADER_ID_START + 1325;
    /**
     * variable to represent onMultiPhoneStatusChanged status
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_MULTI_PHONE_STATUS_CHANGED_STATUS
            = PHONE_HMI_HEADER_ID_START + 1326;
    /**
     * variable to represent buttonChangeOnDdState  state
     */
    public static final int DEVICE_LIST_FRAGMENT_BUTTON_CHANGE_ON_DD_STATE
            = PHONE_HMI_HEADER_ID_START + 1327;
    /**
     * variable to represent buttonChangeOnDdState  invalid state
     */
    public static final int DEVICE_LIST_FRAGMENT_BUTTON_CHANGE_ON_DD_INVALID_STATE
            = PHONE_HMI_HEADER_ID_START + 1328;
    /**
     * variable to represent onDdStateChanged  JudgementState
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_STATE
            = PHONE_HMI_HEADER_ID_START + 1329;
    /**
     * variable to represent checkAndResetRequestedDevice  deviceId
     */
    public static final int DEVICE_LIST_FRAGMENT_CHECK_AND_REQUESTED_DEVICE_DEVICEID
            = PHONE_HMI_HEADER_ID_START + 1331;
    /**
     * variable to represent checkAndResetRequestedDevice  status
     */
    public static final int DEVICE_LIST_FRAGMENT_CHECK_AND_REQUESTED_DEVICE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1332;
    /**
     * variable to represent onScrollLeft  stepSize
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_SCROLL_LEFT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1333;
    /**
     * variable to represent onScrollLeft ContactListFragment not active
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_SCROLL_LEFT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1334;
    /**
     * variable to represent onScrollRight  stepSize
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_SCROLL_RIGHT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1335;
    /**
     * variable to represent onScrollRight ContactListFragment not active
     */
    public static final int DEVICE_LIST_FRAGMENT_ON_SCROLL_RIGHT_CONTACT_LIST_FRAGMENT_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1336;
    /**
     * variable to represent changeListItemPositionUp SelectedItemPosition
     */
    public static final int DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1337;
    /**
     * variable to represent changeListItemPositionUp list item selection not updated
     */
    public static final int DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP_LIST_ITEM_SELECTION_NOT_UPDATED
            = PHONE_HMI_HEADER_ID_START + 1338;
    /**
     * variable to represent changeListItemPositionDown SelectedItemPosition
     */
    public static final int DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1339;
    /**
     * variable to represent changeListItemPositionDown list item selection not updated
     */
    public static final int DEVICE_LIST_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN_LIST_ITEM_SELECTION_NOT_UPDATED
            = PHONE_HMI_HEADER_ID_START + 1340;
    /**
     * variable to represent validateAndSetListPosition SelectedItemPosition
     */
    public static final int DEVICE_LIST_FRAGMENT_VALIDATE_AND_SET_LIST_POSITION_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 1341;
    /**
     * variable to represent  onChangeScreen No paired device
     */
    public static final int DEVICE_DETAILS_FRAGMENT_ON_CHANGE_SCREEN_NO_PAIRED_DEVICE
            = PHONE_HMI_HEADER_ID_START + 1351;
    /**
     * variable to represent  onPairedDeviceListChanged lastViewedScreenId
     */
    public static final int DEVICE_DETAILS_FRAGMENT_ON_PAIRED_DEVICE_LIST_CHANGED_LAST_VIEWED_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1352;
    /**
     * variable to represent  addFragment ScreenId
     */
    public static final int DEVICE_DETAILS_FRAGMENT_ADD_FRAGMENT_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1354;
    /**
     * variable to represent  getActiveStatus IsActive
     */
    public static final int DEVICE_DETAILS_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 1355;
    /**
     * variable to represent  isActiveCallAvailable  status
     */
    public static final int DEVICE_DETAILS_FRAGMENT_IS_ACTIVE_CALL_AVAILABLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1356;
    /**
     * variable to represent  getProjectionNeedToConnect projectionType
     */
    public static final int DEVICE_DETAILS_FRAGMENT_GET_PROJECTION_NEED_TO_CONNECT_PROJECTION_TYPE
            = PHONE_HMI_HEADER_ID_START + 1357;
    /**
     * variable to represent  getProjectionNeedToConnect functions not available
     */
    public static final int DEVICE_DETAILS_FRAGMENT_GET_PROJECTION_NEED_TO_CONNECT_FUNCTION_NOT_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 1358;
    /**
     * variable to represent  createExplicitFromImplicitIntent
     */
    public static final int DEFAULT_WIDGET_FRAGMENT_CREATE_EXPLICIT_FROM_IMPLICIT_INTENENT
            = PHONE_HMI_HEADER_ID_START + 1366;
    /**
     * variable to represent  setProjectionText default case
     */
    public static final int DECIDE_CONNECTION_TYPE_FRAGMENT_SET_PROJECTION_TEXT_DEFAULT_CASE
            = PHONE_HMI_HEADER_ID_START + 1372;
    /**
     * variable to represent  onClick projection invalid
     */
    public static final int DECIDE_CONNECTION_TYPE_FRAGMENT_ON_CLICK_PROJECTION_INVALID
            = PHONE_HMI_HEADER_ID_START + 1373;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int RECENT_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1374;
    /**
     * variable to represent getConnectionStatus connectionStatus
     */
    public static final int RECENT_PRESENTER_GET_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1375;
    /**
     * variable to represent getRecentsListCount
     */
    public static final int RECENT_PRESENTER_GET_RECENTS_LIST_COUNT
            = PHONE_HMI_HEADER_ID_START + 1376;
    /**
     * variable to represent setLastViewedScreen
     */
    public static final int RECENT_PRESENTER_SET_LAST_VIEWS_SCREEN
            = PHONE_HMI_HEADER_ID_START + 1377;
    /**
     * variable to represent GetLastViewedScreen
     */
    public static final int RECENT_PRESENTER_GET_LAST_VIEWS_SCREEN
            = PHONE_HMI_HEADER_ID_START + 1378;
    /**
     * variable to represent changeScreen screenId
     */
    public static final int RECENT_PRESENTER_CHANGE_SCREEN_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1379;
    /**
     * variable to represent getMarketArea marketType
     */
    public static final int RECENT_PRESENTER_GET_MARKET_AREA_MARKET_TYPE
            = PHONE_HMI_HEADER_ID_START + 1380;
    /**
     * variable to represent onUsbDeviceAttached device Id
     */
    public static final int PROJECTION_DETAILS_PRESENTER_ON_USB_DEVICE_ATTACHED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1381;
    /**
     * variable to represent onUsbDeviceDetached device Id
     */
    public static final int PROJECTION_DETAILS_PRESENTER_ON_USB_DEVICE_DETACHED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1382;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int PHONE_FRAGMNENT_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1383;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int PHONE_BOOK_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1384;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int PERSONAL_ACCOUNT_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1385;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int HARD_CONTROL_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1386;
    /**
     * variable to represent  onScrollLeft stepSize
     */
    public static final int HARD_CONTROL_PRESENTER_ON_SCROLL_LEFT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1387;
    /**
     * variable to represent  onScrollRight stepSize
     */
    public static final int HARD_CONTROL_PRESENTER_ON_SCROLL_RIGHT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 1388;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int DRIVER_DISTRACTION_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1389;
    /**
     * variable to represent  changeDeviceConnectionStatus  deviceId
     */
    public static final int DEVICE_SETTINGS_PRESENTER_CHANGE_DEVICE_CONNECTION_STATUS_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1390;
    /**
     * variable to represent  changeDeviceConnectionStatus  connectionStatus
     */
    public static final int DEVICE_SETTINGS_PRESENTER_CHANGE_DEVICE_CONNECTION_STATUS_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 1391;
    /**
     * variable to represent  unPairDevice  deviceId
     */
    public static final int DEVICE_SETTINGS_PRESENTER_UNPAIR_DEVICE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1392;
    /**
     * variable to represent  changeChargeOnlyMode  status
     */
    public static final int DEVICE_SETTINGS_PRESENTER_CHANGE_CHARGE_ONLY_MODE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1393;
    /**
     * variable to represent  showPopupForDndSetting receiptId
     */
    public static final int DEVICE_SETTINGS_PRESENTER_SHOW_POPUP_FOR_DND_SETTING_RECEIPT_ID
            = PHONE_HMI_HEADER_ID_START + 1394;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1395;
    /**
     * variable to represent  isNotIntermediateConnectionStatusForAnyDevice Profile status
     */
    public static final int DEVICE_DETAILS_PRESENTER_IS_NOT_INTER_CONN_STATUS_FOR_ANY_DEVICE
            = PHONE_HMI_HEADER_ID_START + 1396;
    /**
     * variable to represent  showPopupForDisableCom ReceiptId
     */
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_POPUP_DISABLE_COM_RECEIPT_ID
            = PHONE_HMI_HEADER_ID_START + 1398;
    /**
     * variable to represent  onPairingStatusChanged   invalid status
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_PAIRING_STATUS_CHANGED_INVALID_STATUS
            = PHONE_HMI_HEADER_ID_START + 1399;
    /**
     * variable to represent  handleMakeFavouriteScreen favoriteDeviceCount
     */
    public static final int DEVICE_DETAILS_PRESENTER_HANDLE_MAKE_FAVOURITE_SCREEN_DEVICE_COUNT
            = PHONE_HMI_HEADER_ID_START + 1400;
    /**
     * variable to represent  handleMakeFavouriteScreen deviceAddress
     */
    public static final int DEVICE_DETAILS_PRESENTER_HANDLE_MAKE_FAVOURITE_SCREEN_DEVICE_ADDRESS
            = PHONE_HMI_HEADER_ID_START + 1401;
    /**
     * variable to represent  onPairingSuccess mIsPairingSuccess
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_PAIRING_SUCCESS_IS_PAIRING_SUCCESS
            = PHONE_HMI_HEADER_ID_START + 1402;
    /**
     * variable to represent  onPairingSuccess mIsSupportedProfilesReceived
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_PAIRING_SUCCESS_IS_SUPPORTED_PROFILES_RECEIVED
            = PHONE_HMI_HEADER_ID_START + 1403;
    /**
     * variable to represent  onPairingSuccess mIsTimerStarted
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_PAIRING_SUCCESS_IS_TIMER_STARTED
            = PHONE_HMI_HEADER_ID_START + 1404;
    /**
     * variable to represent  onPairingSuccess mIsTimerComplete
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_PAIRING_SUCCESS_IS_TIMER_COMPLETED
            = PHONE_HMI_HEADER_ID_START + 1405;
    /**
     * variable to represent  showConfirmationPopup popupId
     */
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_POPUP_ID
            = PHONE_HMI_HEADER_ID_START + 1406;
    /**
     * variable to represent  showConfirmationPopup deviceId
     */
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1407;
    /**
     * variable to represent  showConfirmationPopup Download Data mReceiptId
     */
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DOWNLOAD_DATA_RECEIPT_ID
            = PHONE_HMI_HEADER_ID_START + 1408;
    /**
     * variable to represent  showConfirmationPopup Delete Data mReceiptId
     */
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DELETE_DATA_RECEIPT_ID
            = PHONE_HMI_HEADER_ID_START + 1409;
    /**
     * variable to represent  showConfirmationPopup invalid popup id
     */
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_INVALID_POPUP_ID
            = PHONE_HMI_HEADER_ID_START + 1410;
    /**
     * variable to represent  getPhoneName DeviceList size
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_PHONE_NAME_DEVICE_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 1411;
    /**
     * variable to represent  getPhoneName Device ID
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_PHONE_NAME_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1412;
    /**
     * variable to represent  onSspPairRequest pairCode
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_SSP_PAIRING_REQUEST_PAIR_CODE
            = PHONE_HMI_HEADER_ID_START + 1413;
    /**
     * variable to represent  getFavoriteDeviceCount favoriteDeviceCount
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_FAVOURITE_DEVICE_COUNT
            = PHONE_HMI_HEADER_ID_START + 1414;
    /**
     * variable to represent  decideConnectionProcess connectedDeviceCount
     */
    public static final int DEVICE_DETAILS_PRESENTER_DECIDE_CONNECTION_PROCESS_CONNECTED_DEVICE_COUNT
            = PHONE_HMI_HEADER_ID_START + 1415;
    /**
     * variable to represent  decideConnectionProcess connectedDeviceCount INVALID VALUE
     */
    public static final int DEVICE_DETAILS_PRESENTER_DECIDE_CONNECTION_PROCESS_CONNECTED_DEVICE_COUNT_INVALID
            = PHONE_HMI_HEADER_ID_START + 1416;
    /**
     * variable to represent  getDevicesCountExcludeDeviceData connectedDeviceData Name
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_DEVICE_COUNT_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_DATA_NAME
            = PHONE_HMI_HEADER_ID_START + 1417;
    /**
     * variable to represent  getDevicesCountExcludeDeviceData DeviceData Name
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_DEVICE_COUNT_EXCLUDE_DEVICE_DATA_DEVICE_DATA_NAME
            = PHONE_HMI_HEADER_ID_START + 1418;
    /**
     * variable to represent  decideConnectionProcess connectedDeviceCount after
     */
    public static final int
            DEVICE_DETAILS_PRESENTER_GET_DEVICE_COUNT_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_COUNT_AFTER
            = PHONE_HMI_HEADER_ID_START + 1419;
    /**
     * variable to represent connectFirstDevice  isPairing
     */
    public static final int DEVICE_DETAILS_PRESENTER_CONNECT_FIRST_DEVICE_IS_PAIRING
            = PHONE_HMI_HEADER_ID_START + 1420;
    /**
     * variable to represent connectSecondDevice  isPairing
     */
    public static final int DEVICE_DETAILS_PRESENTER_CONNECT_SECOND_DEVICE_IS_PAIRING
            = PHONE_HMI_HEADER_ID_START + 1421;
    /**
     * variable to represent decideFavorite Invalid value
     */
    public static final int DEVICE_DETAILS_PRESENTER_DECIDE_FAVOURITE_INVALID_VALUE
            = PHONE_HMI_HEADER_ID_START + 1422;
    /**
     * variable to represent getPairingStatus  isPairing
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_PAIRING_STATUS_IS_PAIRING
            = PHONE_HMI_HEADER_ID_START + 1423;
    /**
     * variable to represent getConnectionRequestedScreenId  screenId
     */
    public static final int DEVICE_DETAILS_PRESENTER_GGET_CONNECTION_REQUESTED_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1424;
    /**
     * variable to represent  getConnectedDeviceCount connectedDeviceCount
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_CONNECTED_DEVICE_COUNT
            = PHONE_HMI_HEADER_ID_START + 1425;
    /**
     * variable to represent  changeFunctionIconState deviceId
     */
    public static final int DEVICE_DETAILS_PRESENTER_CHANGE_FUNCTION_STATE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1426;
    /**
     * variable to represent  changeFunctionIconState functionType AND state
     */
    public static final int DEVICE_DETAILS_PRESENTER_CHANGE_FUNCTION_STATE_FUNCTION_TYPE_AND_STATE
            = PHONE_HMI_HEADER_ID_START + 1427;
    /**
     * variable to represent  onSupportedProfileListChanged  mIsTimerStarted
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_SUPPORTED_PROFILE_LIST_CHANGED_IS_TIMER_STARTED
            = PHONE_HMI_HEADER_ID_START + 1429;
    /**
     * variable to represent decideConnectionType supportingProjectionList.size
     */
    public static final int DEVICE_DETAILS_PRESENTER_DECIDE_CONNECTION_TYPE_SUPPORTING_PROJECTION_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 1431;
    /**
     * variable to represent  onStateChanged values
     */
    public static final int DEVICE_DETAILS_PRESENTER_ON_STATE_CHANGED_VALUES
            = PHONE_HMI_HEADER_ID_START + 1433;
    /**
     * variable to represent getMarketArea  marketType
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_MARKET_AREA_MARKET_TYPE
            = PHONE_HMI_HEADER_ID_START + 1434;
    /**
     * variable to represent makeFavourite favouriteIndex
     */
    public static final int DEVICE_DETAILS_PRESENTER_MAKE_FAVOURITE_FAVOURITE_INDEX
            = PHONE_HMI_HEADER_ID_START + 1435;
    /**
     * variable to represent makeFavourite deviceAddress
     */
    public static final int DEVICE_DETAILS_PRESENTER_MAKE_FAVOURITE_DEVICE_ADDRESS
            = PHONE_HMI_HEADER_ID_START + 1436;
    /**
     * variable to represent run Timeout
     */
    public static final int DEVICE_DETAILS_PRESENTER_RUN_PAIRING_PROGRESS_TIME_OUT
            = PHONE_HMI_HEADER_ID_START + 1437;
    /**
     * variable to represent  getInstance Instance already exist
     */
    public static final int CALL_DETAILS_PRESENTER_GET_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 1438;
    /**
     * variable to represent  callAudioTransferStatusChanged  Audio State
     */
    public static final int CALL_DETAILS_PRESENTER_CALL_AUDIO_TRANSFER_STATUS_CHANGED_AUDIO_STATE
            = PHONE_HMI_HEADER_ID_START + 1439;
    /**
     * variable to represent  getCallData not a matching device Id
     */
    public static final int CALL_DETAILS_PRESENTER_GET_CALL_DATA_NOT_A_MATCHING_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1440;
    /**
     * variable to represent   getCurrentCalls  callList.size()
     */
    public static final int CALL_DETAILS_PRESENTER_GET_CURRENT_CALLS_CALL_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 1441;
    /**
     * variable to represent   isDialFeatureEnable  callList.size()
     */
    public static final int CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_CALL_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 1442;
    /**
     * variable to represent   isDialFeatureEnable  active call count
     */
    public static final int CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_ACTIVE_CALL_COUNT
            = PHONE_HMI_HEADER_ID_START + 1443;
    /**
     * variable to represent   isDialFeatureEnable  isConferenceCallAvailable
     */
    public static final int CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_IS_CONFERENCE_CALL_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 1444;
    /**
     * variable to represent  addView phonebook list
     */
    public static final int PHONE_BOOK_PRESENTER_GADD_VIEW_PHONE_BOOL_LIST_ADDED
            = PHONE_HMI_HEADER_ID_START + 1445;
    /**
     * variable to represent onDownloadDataItemClick mReceiptId
     */
    public static final int PHONE_BOOK_PRESENTER_ON_DOWNLOAD_DATA_ITEM_CLICK_RECEIPT_ID
            = PHONE_HMI_HEADER_ID_START + 1446;
    /**
     * variable to represent showPopupForFavoriteLimit mReceiptId
     */
    public static final int PHONE_BOOK_PRESENTER_SHOW_POPUP_FOR_FAVOURITE_LIMIT_RECEIPT_ID
            = PHONE_HMI_HEADER_ID_START + 1447;
    /**
     * variable to represent setLastViewedScreen  sLastViewedScreenId
     */
    public static final int PHONE_BOOK_PRESENTER_SET_LAST_VIEWED_SCREEN_LAST_VIEWED_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1448;
    /**
     * variable to represent setActivePhoneOnCall  deviceId
     */
    public static final int PHONE_BOOK_PRESENTER_SET_ACTIVE_PHONE_ON_CALL_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1449;
    /**
     * variable to represent getLastViewedScreen  sLastViewedScreenId
     */
    public static final int PHONE_BOOK_PRESENTER_GET_LAST_VIEWED_SCREEN_LAST_VIEWED_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 1450;
    /**
     * variable to represent requestSearch  deviceId
     */
    public static final int PHONE_BOOK_PRESENTER_REQUEST_SEARCH_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1451;
    /**
     * variable to represent requestSearch  searchText
     */
    public static final int PHONE_BOOK_PRESENTER_REQUEST_SEARCH_SEARCH_TEXT
            = PHONE_HMI_HEADER_ID_START + 1452;
    /**
     * variable to represent getContactDataFromNumber  deviceId
     */
    public static final int PHONE_BOOK_PRESENTER_GET_CONTACT_DATA_FROM_NUMBER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1453;
    /**
     * variable to represent getContactDataFromNumber phone number
     */
    public static final int PHONE_BOOK_PRESENTER_GET_CONTACT_DATA_FROM_NUMBER_PHONE_NUMBER
            = PHONE_HMI_HEADER_ID_START + 1454;
    /**
     * variable to represent getMarketArea marketType
     */
    public static final int PHONE_BOOK_PRESENTER_GET_MARKET_AREA_MARKET_TYPE
            = PHONE_HMI_HEADER_ID_START + 1455;
    /**
     * variable to represent notifyKeypadSearchResult searchDisplayName
     */
    public static final int PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_DISPLAY_NAME
            = PHONE_HMI_HEADER_ID_START + 1456;
    /**
     * variable to represent notifyKeypadSearchResult searchDisplayNumber
     */
    public static final int PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_DISPLAY_NUMBER
            = PHONE_HMI_HEADER_ID_START + 1457;
    /**
     * variable to represent notifyKeypadSearchResult PhoneBookViewList size
     */
    public static final int PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_PHONE_BOOK_VIEW_SIZE
            = PHONE_HMI_HEADER_ID_START + 1458;
    /**
     * variable to represent notifyKeypadSearchResult notifyKeypadSearchResult
     */
    public static final int PHONE_BOOK_PRESENTER_NOTIFY_KEYPAD_SEARCH_RESULT_NOTIFY_KEYPAD_SEARCH_RESULT
            = PHONE_HMI_HEADER_ID_START + 1459;
    /**
     * variable to represent notifyActivePhoneChangedOnCall deviceId
     */
    public static final int PHONE_BOOK_PRESENTER_NOTIFY_ACTIVE_PHONE_CHANGED_ON_CALL_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 1460;
    /**
     * variable to represent onTouch Invalid conponent
     */
    public static final int EDIT_NUMBER_DIALPAD_DIALOG_FRAGMENT_ON_TOUCH_INVALID_UICOMPONENT
            = PHONE_HMI_HEADER_ID_START + 1461;
    /**
     * variable to represent backspaceHandler Invalid action
     */
    public static final int EDIT_NUMBER_DIALPAD_DIALOG_FRAGMENT_BACKSPACE_HANDLER_INVALID_ACTION
            = PHONE_HMI_HEADER_ID_START + 1462;
    /**
     * variable to represent clearNumbers Timer not null
     */
    public static final int EDIT_NUMBER_DIALPAD_DIALOG_FRAGMENT_CLEAR_NUMBERS_TIMER_NOT_NULL
            = PHONE_HMI_HEADER_ID_START + 1463;
    /**
     * variable to represent   isDialFeatureEnable  get call status
     */
    public static final int CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLE_GET_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 1464;
    /**
     * Phone Contact list adapter favourite view contact name not found
     */
    public static final int PHONE_FAVORITE_WIDGET_LIST_ADAPTER_UPDATE_FAV_VIEW_NAME_NOT_FOUND =
            PHONE_HMI_HEADER_ID_START + 1465;
    /**
     * Phone Widget favorite list unidentified view clicked
     */
    public static final int PHONE_HMI_FAVORITE_WIDGET_LIST_UNIDENTIFIED_VIEW_CLICKED = PHONE_HMI_HEADER_ID_START
            + 1466;
    /**
     * variable to represent phoneServiceStatus in Favorite Widget.
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_ON_CREATE_VIEW_PHONE_SERVICE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1467;
    /**
     * variable to represent DeviceManagerServiceStatus in Favorite widget.
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_ON_CREATE_VIEW_DEVM_SERVICE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1468;
    /**
     * variable to represent phoneServiceStatus in Recent widget.
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_VIEW_PHONE_SERVICE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1469;
    /**
     * variable to represent DeviceManagerServiceStatus in Recent Widget.
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_VIEW_DEVM_SERVICE_STATUS
            = PHONE_HMI_HEADER_ID_START + 1470;
    /**
     * variable to represent DeviceManagerServiceStatus in Recent Widget.
     */
    public static final int PHONE_CALL_VIEW_HANDLER_BUTTON_STATE_UPDATE
            = PHONE_HMI_HEADER_ID_START + 1471;
    /**
     * variable to redial click in call view handler
     */
    public static final int CALL_VIEW_HANDLER_ACTION_REDIAL
            = PHONE_HMI_HEADER_ID_START + 2488;
    /**
     * variable to redial button display
     */
    public static final int CALL_VIEW_HANDLER_REDIAL_BUTTON_DISPLAY
            = PHONE_HMI_HEADER_ID_START + 2489;
    /**
     * variable to display call terminate state in call view handler
     */
    public static final int CALL_VIEW_HANDLER_CALL_TERMINATE_STATE
            = PHONE_HMI_HEADER_ID_START + 2490;
    /**
     * variable to display button in transfer
     */
    public static final int CALL_VIEW_HANDLER_ENABLE_BUTTON_IN_TRANSFER_DEFAULT
            = PHONE_HMI_HEADER_ID_START + 2491;
    /**
     * variable to display  null object  in update dnd status
     */
    public static final int DEVICE_LIST_FRAGMENT_UPDATE_DND_STATUS_NULL_OBJECT
            = PHONE_HMI_HEADER_ID_START + 2493;
    /**
     * variable to display  null object in device name
     */
    public static final int SECONDARY_DEVICE_FRAGMENT_DEVICE_NAME_NULL
            = PHONE_HMI_HEADER_ID_START + 2494;
    /**
     * Variable to display the entry type.
     */
    public static final int CALL_VIEW_HANDLER_SCREEN_ENTRY_TYPE = PHONE_HMI_HEADER_ID_START + 2495;
    /**
     * Variable to display the single call status.
     */
    public static final int CALL_VIEW_HANDLER_SINGLE_CALL_STATUS = PHONE_HMI_HEADER_ID_START + 2496;
    /**
     * Variable to display the multi call status.
     */
    public static final int CALL_VIEW_HANDLER_MULTI_CALL_STATUS = PHONE_HMI_HEADER_ID_START + 2497;
    /**
     * Variable to display the multi call list.
     */
    public static final int MULTI_CALL_FRAGMENT_CALL_DATALIST = PHONE_HMI_HEADER_ID_START + 2498;
    /**
     * Variable to display calldata in calllist.
     */
    public static final int CALL_VIEW_HANDLER_UPDATE_SCREEN_CALLDATA = PHONE_HMI_HEADER_ID_START
            + 2499;
    /**
     * Variable to display calldata in calllist.
     */
    public static final int CALL_VIEW_HANDLER_ACTION_FAVORITE_CALLDATA = PHONE_HMI_HEADER_ID_START
            + 2500;
    /**
     * variable for receipt number of favorite confirmation popup.
     */
    public static final int FAVORITE_CONFIRMATION_POPUP_RECEIPT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 2501;
    /**
     * variable to represent the exception.
     */
    public static final int FAVORITE_CONFIRMATION_POPUP_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2502;
    /**
     * variable to represent on receive intent of favorite confirmation popup.
     */
    public static final int FAVORITE_CONFIRMATION_POPUP_ON_RECEIVE = PHONE_HMI_HEADER_ID_START
            + 2503;
    /**
     * ShortcutActionActivity received intent action
     */
    public static final int SHORTCUT_ACTION_ACTIVITY_ON_CREATE_INTENT_ACTION
            = PHONE_HMI_HEADER_ID_START + 2507;
    /**
     * ShortcutActionActivity received shortcut id
     */
    public static final int SHORTCUT_ACTION_ACTIVITY_ON_CREATE_SHORTCUT_ID
            = PHONE_HMI_HEADER_ID_START + 2508;
    /**
     * PhoneServiceInterface get shortcut exception
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_SHORTCUT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2509;
    /**
     * PhoneServiceInterface remove shortcut exception
     */
    public static final int PHONE_SERVICE_INTERFACE_REMOVE_SHORTCUT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2510;
    /**
     * PhoneServiceInterface remove shortcut id
     */
    public static final int PHONE_SERVICE_INTERFACE_REMOVE_SHORTCUT_SHORTCUT_ID
            = PHONE_HMI_HEADER_ID_START + 2511;
    /**
     * PhoneServiceInterface remove shortcut id
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_SHORTCUT_SHORTCUT_ID
            = PHONE_HMI_HEADER_ID_START + 2512;
    /**
     * PhoneServiceInterface get shortcuts exception
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_SHORTCUT_CONTACTS_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2513;
    /**
     * PhoneHMI call view handler misactive is false
     */
    public static final int CALL_VIEW_HANDLER_UPDATE_CALL_DURATION_MISACTIVE_FALSE
            = PHONE_HMI_HEADER_ID_START + 2514;
    /**
     * PhoneHMI call view handler call data is null
     */
    public static final int CALL_VIEW_HANDLER_UPDATE_MULTICALL_DURATION_CALL_NULL
            = PHONE_HMI_HEADER_ID_START + 2515;
    /**
     * PhoneHMI call view handler misactive is false
     */
    public static final int CALL_VIEW_HANDLER_UPDATE_MULTICALL_DURATION_MISACTIVE_FALSE
            = PHONE_HMI_HEADER_ID_START + 2516;
    /**
     * Call end notification contact name
     */
    public static final int FAVORITE_NOTIFICATION_CONTACT_NAME = PHONE_HMI_HEADER_ID_START + 2517;
    /**
     * variable to represent the popup id of pending popup.
     */
    public static final int POPUP_MODEL_CHECK_PENDING_LIST_POPUP_ID = PHONE_HMI_HEADER_ID_START + 2518;
    /**
     * variable to represent the popups list.
     */
    public static final int PHONE_BASE_MODEL_PRESENTER_SET_POPUP_LIST = PHONE_HMI_HEADER_ID_START + 2519;
    /**
     * variable to represent the popups list.
     */
    public static final int PHONE_BASE_MODEL_PRESENTER_GET_POPUP_LIST = PHONE_HMI_HEADER_ID_START + 2520;
    /**
     * variable to represent the popup Id.
     */
    public static final int PHONE_BASE_MODEL_CLEAR_POPUP_ID = PHONE_HMI_HEADER_ID_START + 2521;
    /**
     * Variable to denote show popup context null.
     */
    public static final int SHOW_POPUP_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 2522;
    /**
     * Variable to denote list data null.
     */
    public static final int LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 2523;
    /**
     * Device settings custom auto reply msg item enabled status.
     */
    public static final int PHONE_DEVICE_SETTINGS_MODEL_CUSTOM_AUTO_REPLY_MSG_ENABLED_STATUS =
            PHONE_HMI_HEADER_ID_START + 2524;
    /**
     * Dnd settings profile connection status.
     */
    public static final int PHONE_DND_SETTINGS_LIST_ADAPTER_PROFILE_CONNECTION_STATUS =
            PHONE_HMI_HEADER_ID_START + 2525;
    /**
     * Dnd settings profile supporting status.
     */
    public static final int PHONE_DND_SETTINGS_LIST_ADAPTER_PROFILE_SUPPORTING_STATUS =
            PHONE_HMI_HEADER_ID_START + 2526;
    /**
     * Dnd settings list dnd status.
     */
    public static final int PHONE_DND_SETTINGS_LIST_ADAPTER_DND_STATUS =
            PHONE_HMI_HEADER_ID_START + 2527;
    /**
     * Dnd settings actual position on scroll left.
     */
    public static final int
            PHONE_RECENTS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_LEFT =
            PHONE_HMI_HEADER_ID_START + 2528;
    /**
     * Dnd settings actual position on scroll left.
     */
    public static final int
            PHONE_RECENTS_FRAGMENT_ACTUAL_POSITION_ON_SCROLL_RIGHT =
            PHONE_HMI_HEADER_ID_START + 2529;
    /**
     * Dnd settings profile connection status.
     */
    public static final int PHONE_DND_SETTINGS_LIST_ADAPTER_DND_SETTINGS_INDEX =
            PHONE_HMI_HEADER_ID_START + 2530;
    /*
     * variable to represent the entry type.
     */
    public static final int CONTACT_LIST_FRAGMENT_ON_ITEM_CLICK_ENTRY_TYPE = PHONE_HMI_HEADER_ID_START + 2531;
    /**
     * variable to represent the entry type.
     */
    public static final int PHONEBOOK_BASE_FRAGMENT_DISPLAY_FRAGMENT_ENTRY_TYPE = PHONE_HMI_HEADER_ID_START + 2532;
    /**
     * variable to represent the entry type.
     */
    public static final int PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_CHANGESCREEN_ENTRY_TYPE
            = PHONE_HMI_HEADER_ID_START + 2533;
    /**
     * variable to represent the entry type.
     */
    public static final int PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_EXIT_CONTCAT_INFO
            = PHONE_HMI_HEADER_ID_START + 2534;
    /**
     * variable to represent the invalid entry type.
     */
    public static final int PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_EXIT_CONTCAT_INFO_INVALID_ENTRY
            = PHONE_HMI_HEADER_ID_START + 2535;
    /**
     * Constant to denote popup manager null
     */
    public static final int POPUP_MANAGER_IS_NULL = PHONE_HMI_HEADER_ID_START + 2536;
    /**
     * Constant used to denote onstate changed values.
     */
    public static final int ONSTATE_CHANGED_DETAILS = PHONE_HMI_HEADER_ID_START + 2537;
    /**
     * View id on clicking device settings list adapter.
     */
    public static final int DEVICE_SETTINGS_LIST_CLICK_VIEW_ID = PHONE_HMI_HEADER_ID_START + 2538;
    /**
     * DND list data is null.
     */
    public static final int DND_SETTINGS_LISTDATA_NULL = PHONE_HMI_HEADER_ID_START
            + 2539;
    /**
     * On clicking the device settings list adapter.
     */
    public static final int PHONE_HMI_DEVICE_SETTING_ADAPTER_UNHANDLED_CLICK =
            PHONE_HMI_HEADER_ID_START + 2540;
    /**
     * device settings unhandled click.
     */
    public static final int DEVICE_SETTINGS_UNHANDLED_CLICK = PHONE_HMI_HEADER_ID_START
            + 2541;
    /**
     * Phone notification manager cancel notification id.
     */
    public static final int PHONE_HMI_NOTIFICATION_CANCEL_ID
            = PHONE_HMI_HEADER_ID_START + 2542;
    /**
     * Phone missed call  notification details.
     */
    public static final int PHONE_HMI_MISSED_CALL_NOTIFICATION_DETAILS = PHONE_HMI_HEADER_ID_START
            + 2543;

    /**
     * Phone missed call  notification title.
     */
    public static final int PHONE_HMI_NOTIF_CENTER_MANAGER_SHOW_NOTIF_TITLE
            = PHONE_HMI_HEADER_ID_START + 2544;
    /**
     * Phone missed call  notification id.
     */
    public static final int PHONE_HMI_NOTIF_CENTER_MANAGER_SHOW_NOTIF_NOTIF_ID
            = PHONE_HMI_HEADER_ID_START + 2545;
    /**
     * Phone missed call  notification number.
     */
    public static final int PHONE_HMI_NOTIFICATION_FROM_NUMBER
            = PHONE_HMI_HEADER_ID_START + 2546;
    /**
     * Phone missed call  notification broadcast received .
     */
    public static final int PHONE_HMI_BROADCAST_MISSED_CALL_NOTIFICATION =
            PHONE_HMI_HEADER_ID_START + 2547;
    /**
     * Variable to show the pbap connection status.
     */
    public static final int KEYPAD_FRAGMENT_ON_PBAP_STATE_CHANGED_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 2548;
    public static final int DEVICE_LIST_ADAPTER_PROJECTION_ICON_CLICK =
            PHONE_HMI_HEADER_ID_START + 2549;
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_PROJECTION_ICON =
            PHONE_HMI_HEADER_ID_START + 2550;
    public static final int DEVICE_LIST_FRAGMENT_SHOW_POPUP_FOR_CHARGE_ONLY_MODE =
            PHONE_HMI_HEADER_ID_START + 2551;
    public static final int CHARGEMODE_POPUP_CONNECT_PROJECTION =
            PHONE_HMI_HEADER_ID_START + 2552;
    /**
     * Phone missed call notification details.
     */
    public static final int PHONE_MAIN_ACTIVITY_CANCEL_NOTIFICATION_ID =
            PHONE_HMI_HEADER_ID_START + 2553;
    public static final int PHONE_MAIN_ACTIVITY_CANCEL_NOTIFICATION_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2554;
    /**
     * Constant to denote receipt number.
     */
    public static final int RECEIPT_NUMBER = PHONE_HMI_HEADER_ID_START + 2555;
    /**
     * Constant to denote intent action.
     */
    public static final int INTENT_ACTION = PHONE_HMI_HEADER_ID_START + 2556;
    /**
     * Constant to denote receipt map status.
     */
    public static final int RECEIPT_MAP_DOESNOT_CONTAIN_RECEIPT = PHONE_HMI_HEADER_ID_START + 2557;
    /**
     * Constant to denote invalid switch case.
     */
    public static final int INVALID_SWITCH_CASE = PHONE_HMI_HEADER_ID_START + 2558;
    /**
     * Constant to denote connection error and connection lost popups.
     */
    public static final int DEVICE_CONNECTION_ERROR_POPUP_SHOW_COMPLETE_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 2559;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_SET_RECEIPT_NUMBER_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 2560;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_SET_RECEIPT_NUMBER_POPUP_HANDLER
            = PHONE_HMI_HEADER_ID_START + 2561;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_POPUP_LIST_ITEM_VIEW_INFO
            = PHONE_HMI_HEADER_ID_START + 2562;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_SEEKBAR_PROGRESS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 2563;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_ON_STATE_CHANGED
            = PHONE_HMI_HEADER_ID_START + 2564;
    public static final int CONNECTION_LOST_POPUP_SET_RECEIPT_NUMBER_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 2565;
    public static final int CONNECTION_LOST_POPUP_SET_RECEIPT_NUMBER_POPUP_HANDLER
            = PHONE_HMI_HEADER_ID_START + 2566;
    public static final int CONNECTION_LOST_POPUP_POPUP_LIST_ITEM_VIEW_INFO
            = PHONE_HMI_HEADER_ID_START + 2567;
    public static final int CONNECTION_LOST_POPUP_SEEKBAR_PROGRESS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 2568;
    public static final int PU0047_HANDLE_CLICK_NO_OBJECT_REFERENCE_IS_NULL = PHONE_HMI_HEADER_ID_START
            + 2570;
    public static final int PHONE_DEVICE_SETTINGS_CHECKDEVICE_PROFILE_CONNECTIONSTATUS_NULL = PHONE_HMI_HEADER_ID_START
            + 2571;
    /**
     * Variable to denote Shortcut intent received.
     */
    public static final int PHONE_BROADCAST_SHORTCUT_INTENT = PHONE_HMI_HEADER_ID_START + 2572;
    /**
     * Variable to denote Shortcut listener initiated.
     */
    public static final int PHONE_BACKGROUND_LISTENER_INITIATED
            = PHONE_HMI_HEADER_ID_START + 2573;
    /**
     * Variable to denote Shortcut id.
     */
    public static final int PHONE_BACKGROUND_LISTENER_SHORTCUT_ID
            = PHONE_HMI_HEADER_ID_START + 2574;
    /**
     * Variable to denote device id.
     */
    public static final int PHONE_BACKGROUND_LISTENER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 2575;
    /**
     * Dnd settings profile connection status.
     */
    public static final int PHONE_DND_SETTINGS_LIST_FRAGMENT_ON_SCROLLED_POSITION =
            PHONE_HMI_HEADER_ID_START + 2576;
    /**
     * Dnd settings profile connection status.
     */
    public static final int PHONE_DEVICE_SETTINGS_LIST_FRAGMENT_ON_SCROLLED_POSITION =
            PHONE_HMI_HEADER_ID_START + 2577;
    /**
     * Dnd settings profile connection status.
     */
    public static final int PHONE_DEVICE_LIST_FRAGMENT_ON_SCROLLED_POSITION =
            PHONE_HMI_HEADER_ID_START + 2578;
    /**
     * Dnd settings profile connection status.
     */
    public static final int PHONE_CONTACT_LIST_FRAGMENT_ON_SCROLLED_POSITION =
            PHONE_HMI_HEADER_ID_START + 2579;
    /**
     * Dnd settings profile connection status.
     */
    public static final int PHONE_RECENTS_LIST_FRAGMENT_ON_SCROLLED_POSITION =
            PHONE_HMI_HEADER_ID_START + 2580;
    /**
     * PhoneBookModel get hmi screen
     */
    public static final int PHONE_BOOK_MODEL_CURRENT_HMI_SCREEN
            = PHONE_HMI_HEADER_ID_START + 2582;
    /**
     * PhoneBookModel set hmi screen
     */
    public static final int PHONE_BOOK_MODEL_SET_CURRENT_HMI_SCREEN
            = PHONE_HMI_HEADER_ID_START + 2583;
    /**
     * PhoneBroadcastReceiver received screen id
     */
    public static final int PHONE_BROADCAST_RECEIVER_SCREEN_ID_RECEIVED
            = PHONE_HMI_HEADER_ID_START + 2584;
    /**
     * Status bar manager package name
     */
    public static final int STATUS_BAR_MANAGER_REMOTE_VIEW_PACKAGE_NAME
            = PHONE_HMI_HEADER_ID_START + 2585;
    /**
     * Status bar manager visibility status
     */
    public static final int STATUS_BAR_MANAGER_VISIBILITY_STATUS
            = PHONE_HMI_HEADER_ID_START + 2586;
    /**
     * RecentsModel get hmi screen
     */
    public static final int RECENTS_MODEL_CURRENT_HMI_SCREEN
            = PHONE_HMI_HEADER_ID_START + 2587;
    /**
     * RecentsModel set hmi screen exception
     */
    public static final int RECENTS_MODEL_SET_CURRENT_HMI_SCREEN
            = PHONE_HMI_HEADER_ID_START + 2588;
    /**
     * PhoneServiceInterface set hmi screen exception
     */
    public static final int PHONE_SERVICE_INTERFACE_SET_HMI_SCREEN_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2589;
    /**
     * PhoneServiceInterface get hmi screen exception
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_HMI_SCREEN_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2590;
    /**
     * Power mode popup receipt number
     */
    public static final int PWR_MODE_POPUP_HANDLER_POPUP_RECEIPT_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2591;
    /**
     * Power mode popup event type
     */
    public static final int PWR_MODE_POPUP_HANDLER_POPUP_EVENT_TYPE =
            PHONE_HMI_HEADER_ID_START + 2592;
    /**
     * Power mode popup invalid event type
     */
    public static final int PWR_MODE_POPUP_HANDLER_POPUP_INVALID_EVENT_TYPE =
            PHONE_HMI_HEADER_ID_START + 2593;
    /**
     * Power mode popup display status
     */
    public static final int PWR_MODE_POPUP_HANDLER_POPUP_DISPLAY_STATUS =
            PHONE_HMI_HEADER_ID_START + 2594;
    /**
     * Power mode popup ext info
     */
    public static final int PWR_MODE_POPUP_HANDLER_POPUP_EXT_INFO =
            PHONE_HMI_HEADER_ID_START + 2595;
    /**
     * Power mode popup invalid display status
     */
    public static final int PWR_MODE_POPUP_HANDLER_INVALID_DISPLAY_STATUS =
            PHONE_HMI_HEADER_ID_START + 2596;
    /**
     * Power mode popup invalid action
     */
    public static final int PWR_MODE_POPUP_HANDLER_RECEIVER_INVALID_ACTION =
            PHONE_HMI_HEADER_ID_START + 2597;
    /**
     * Power mode popup invalid action
     */
    public static final int PWR_MODE_POPUP_HANDLER_RECEIVER_ACTION =
            PHONE_HMI_HEADER_ID_START + 2598;
    /**
     * Power mode popup invalid action
     */
    public static final int POWER_MODE_POPUP_HANDLER_CANCEL_POPUP =
            PHONE_HMI_HEADER_ID_START + 2599;
    /**
     * Power mode popup invalid action
     */
    public static final int POWER_MODE_POPUP_HANDLER_CANCEL_RETURN_VALUE =
            PHONE_HMI_HEADER_ID_START + 2600;
    /**
     * Power mode popup invalid action
     */
    public static final int POWER_MODE_POPUP_HANDLER_CANCEL_POPUP_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 2601;
    /**
     * Power mode popup invalid receipt number
     */
    public static final int POWER_MODE_POPUP_HANDLER_POPUP_INVALID_RECEIPT_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2602;
    /**
     * PhoneBroadcastReceiver onReceive action for power mode popup
     */
    public static final int PHONE_BROADCAST_ON_RECEIVE_POWER_MODE_EVENT =
            PHONE_HMI_HEADER_ID_START + 2603;
    /**
     * Power mode popup invalid receipt number
     */
    public static final int PHONE_SERVICE_INTERFACE_NOTIFY_POWER_OFF_STATE =
            PHONE_HMI_HEADER_ID_START + 2604;
    /**
     * Power mode popup invalid receipt number
     */
    public static final int PHONE_SERVICE_INTERFACE_NOTIFY_PWR_MODE_DISPLAY_STATE =
            PHONE_HMI_HEADER_ID_START + 2605;
    /**
     * variable to represent the power off state remote exception.
     */
    public static final int PS_INTERFACE_PWR_OFF_STATE_REMOTE_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2606;
    /**
     * variable to represent the power off state remote exception.
     */
    public static final int PS_INTERFACE_DISPLAY_STATE_REMOTE_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 2607;
    /**
     * variable to represent the phone fragment visibility
     */
    public static final int PHONE_FRAG_PRESENTER_PHONE_SCREEN_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 2608;
    /**
     * variable to represent the phone fragment visibility
     */
    public static final int PHONE_FRAG_PRESENTER_PHONE_SCREEN_HIDDEN
            = PHONE_HMI_HEADER_ID_START + 2609;
    /**
     * variable to represent the power mode model yes button event
     */
    public static final int PWR_MODE_MODEL_POPUP_YES_PRESSED
            = PHONE_HMI_HEADER_ID_START + 2610;
    /**
     * variable to represent the power mode model no button event
     */
    public static final int PWR_MODE_MODEL_POPUP_NO_PRESSED
            = PHONE_HMI_HEADER_ID_START + 2611;
    /**
     * variable to represent the power mode model yes button event
     */
    public static final int PWR_MODE_PRESENTER_POPUP_YES_PRESSED
            = PHONE_HMI_HEADER_ID_START + 2612;
    /**
     * variable to represent the power mode model no button event
     */
    public static final int PWR_MODE_PRESENTER_POPUP_NO_PRESSED
            = PHONE_HMI_HEADER_ID_START + 2613;
    public static final int PHONE_HMI_PHONE_BC_REC_HANDLE_MESSAGE_TYPE = PHONE_HMI_HEADER_ID_START
            + 2614;
    public static final int PHONE_HMI_PHONE_BC_REC_UNHANDLE_MESSAGE_TYPE = PHONE_HMI_HEADER_ID_START
            + 2615;
    /**
     * variable to represent  getDevicesListExcludeDeviceData connectedDeviceData Name
     */
    public static final int DDP_GDL_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_DATA_NAME
            = PHONE_HMI_HEADER_ID_START + 2618;
    /**
     * variable to represent  getDevicesListExcludeDeviceData DeviceData Name
     */
    public static final int DEVICE_DETAILS_PRESENTER_GET_DEVICE_LIST_EXCLUDE_DEVICE_DATA_DEVICE_DATA_NAME
            = PHONE_HMI_HEADER_ID_START + 2619;
    /**
     * variable to represent  decideConnectionProcess connectedDeviceist after
     */
    public static final int
            DEVICE_DETAILS_PRESENTER_GET_DEVICE_LIST_EXCLUDE_DEVICE_DATA_CONNECTED_DEVICE_COUNT_AFTER
            = PHONE_HMI_HEADER_ID_START + 2620;
    /**
     * variable to represent connectSecondDevice already connected device
     */
    public static final int DEVICE_DETAILS_PRESENTER_CONNECT_SECOND_DEVICE_CONNECTED_DEVICE
            = PHONE_HMI_HEADER_ID_START + 2621;
    /**
     * variable to represent deviceConnectionStatusChange deviceId
     */
    public static final int DDP_DEVICE_CONNECTION_STATUS_CHANGE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 2622;
    /**
     * variable to represent deviceConnectionStatusChange functionType AND state
     */
    public static final int DDP_DEVICE_CONNECTION_STATUS_CHANGE_FUNCTION_TYPE_AND_STATE
            = PHONE_HMI_HEADER_ID_START + 2623;
    /**
     * variable to represent deviceConnectionStatusChange isManualChange
     */
    public static final int DDP_DEVICE_CONNECTION_STATUS_CHANGE_IS_MANUALCHANGE
            = PHONE_HMI_HEADER_ID_START + 2624;
    /**
     * Variable to represent single call termination start in recent widget fragment
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SINGLE_CALL_TERMINATION_START
            = PHONE_HMI_HEADER_ID_START + 2625;
    /**
     * Variable to represent multi call termination start in recent widget fragment
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_MULTI_CALL_TERMINATION_START
            = PHONE_HMI_HEADER_ID_START + 2626;
    /**
     * Variable to represent single call termination run in recent widget fragment
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_AFTER_SINGLE_CALL_TERMINATION_TIMEOUT
            = PHONE_HMI_HEADER_ID_START + 2627;
    /**
     * Variable to represent multi call termination start in recent widget fragment
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_AFTER_MULTI_CALL_TERMINATION_TIMEOUT
            = PHONE_HMI_HEADER_ID_START + 2628;
    /**
     * Variable to represent removing multi call tab termination start in recent widget fragment
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_REMOVE_MULTI_CALL_TAB_COUNT
            = PHONE_HMI_HEADER_ID_START + 2629;
    /**
     * Variable to represent single call termination start in fav widget fragment
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_SINGLE_CALL_TERMINATION_START
            = PHONE_HMI_HEADER_ID_START + 2630;
    /**
     * Variable to represent multi call termination start in fav widget fragment
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_MULTI_CALL_TERMINATION_START
            = PHONE_HMI_HEADER_ID_START + 2631;
    /**
     * Variable to represent single call termination run in fav widget fragment
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_AFTER_SINGLE_CALL_TERMINATION_TIMEOUT
            = PHONE_HMI_HEADER_ID_START + 2632;
    /**
     * Variable to represent multi call termination start in fav widget fragment
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_AFTER_MULTI_CALL_TERMINATION_TIMEOUT
            = PHONE_HMI_HEADER_ID_START + 2633;
    /**
     * Variable to represent removing multi call tab termination start in fav widget fragment
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_REMOVE_MULTI_CALL_TAB_COUNT
            = PHONE_HMI_HEADER_ID_START + 2634;
    /**
     * Variable to represent call terminate timer running status in recent widget fragment
     */
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_IS_CALL_TERMINATE_TIMER_RUNNING
            = PHONE_HMI_HEADER_ID_START + 2635;
    /**
     * Variable to represent call terminate timer running status in favorite widget fragment
     */
    public static final int PHONE_FAV_WIDGET_FRAGMENT_IS_CALL_TERMINATE_TIMER_RUNNING
            = PHONE_HMI_HEADER_ID_START + 2636;
    public static final int PHONE_HMI_PRIMARY_CONNECTED_TAB_MISSED_CALL_COUNT_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2637;
    public static final int PHONE_HMI_PRIMARY_CONNECTED_TAB_DND_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2638;
    public static final int PHONE_HMI_NOTIFY_MANGR_NOTIFY_MISSED_COUNT_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2639;
    public static final int PHONE_HMI_NOTIFY_MANGR_NOTIFY_MISSED_CALL_ON_DND_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2640;
    public static final int PHONE_HMI_NOTIFY_MANGR_GET_MISSED_CALL_ON_MODE =
            PHONE_HMI_HEADER_ID_START + 2641;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_DDSTATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 2642;
    public static final int PHONE_NOTICATIONCENTERMANAGER_ONGLOBALDNDSTATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 2643;
    public static final int PHONEBOOK_PRESENTER_DND_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 2644;
    public static final int PHONE_FRAGMENT_TAB_TITLE_VALUE = PHONE_HMI_HEADER_ID_START + 2645;
    public static final int PHONE_FRAGMENT_INDEX_VALUE_FOR_TAB_ID
            = PHONE_HMI_HEADER_ID_START + 2646;
    public static final int SEARCH_FRAGMENT_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2647;
    public static final int DEVICE_LIST_FRAGMENT_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2648;
    public static final int CONTACT_LIST_FRAGMENT_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2649;
    public static final int MAKE_PHONE_FAV_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2650;
    public static final int PAIRING_PROGRESS_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2651;
    public static final int SSP_PAIRING_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2652;
    public static final int CONNECTED_SECOND_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2653;
    public static final int PAIRING_COMPLETE_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2654;
    public static final int DEVICE_DISCOVERY_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2655;
    public static final int REPLACE_DEVICE_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2656;
    public static final int DECIDE_CONNECTION_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2657;
    public static final int PAIRING_FAILURE_HANDLER_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 2659;
    /**
     * Phone dnd status / projection status  change broadcast received .
     */
    public static final int PHONE_HMI_BROADCAST_DND_PROJECTION_STATUS =
            PHONE_HMI_HEADER_ID_START + 2660;
    /**
     * Phone menu bar icon changed dnd icon : phone.
     */
    public static final int PHONE_MENU_BAR_GLOBAL_DND_ICON_CHANGED =
            PHONE_HMI_HEADER_ID_START + 2661;
    public static final int PHONE_MENU_BAR_PHONE_ICON_CHANGED =
            PHONE_HMI_HEADER_ID_START + 2662;
    public static final int POPUP_SERVICE_MODEL_POPUP_SHOW_POPUP_ID =
            PHONE_HMI_HEADER_ID_START + 2663;
    public static final int POPUP_SERVICE_MODEL_POPUP_SHOW_POPUP_CURRENT_RECEIPT_NO =
            PHONE_HMI_HEADER_ID_START + 2664;
    public static final int POPUP_SERVICE_MODEL_CHECK_AND_ADD_PENDING_LIST =
            PHONE_HMI_HEADER_ID_START + 2665;
    public static final int POPUP_SERVICE_MODEL_BIND_POPUP_SERVICE =
            PHONE_HMI_HEADER_ID_START + 2666;
    public static final int POPUP_SERVICE_MODEL_POPUP_SHOW_POPUP_BIND_STATUS =
            PHONE_HMI_HEADER_ID_START + 2667;
    public static final int SET_PROJECTION_POPUP_SHOW_STATUS
            = PHONE_HMI_HEADER_ID_START + 2668;
    public static final int SET_PROJECTION_POPUP_SHOW_STATUS_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 2669;
    public static final int GET_PROJECTION_POPUP_SHOW_STATUS_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 2670;
    public static final int GET_PROJECTION_POPUP_SHOW_STATUS
            = PHONE_HMI_HEADER_ID_START + 2671;
    public static final int PHONE_SERVICE_MODEL_CLEAR_POPUP_ID = PHONE_HMI_HEADER_ID_START + 2672;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_PBAP_SUPPORTED = PHONE_HMI_HEADER_ID_START + 2673;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_DISABLE_BUTTON = PHONE_HMI_HEADER_ID_START + 2674;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_HFP_STATUS = PHONE_HMI_HEADER_ID_START + 2675;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_ACTIVE_DEVICE = PHONE_HMI_HEADER_ID_START + 2676;
    public static final int RECENT_FRAGMENT_PBAP_SUPPORT = PHONE_HMI_HEADER_ID_START + 2678;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INVALID_VIEW = PHONE_HMI_HEADER_ID_START + 2679;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_INVALID_VIEW = PHONE_HMI_HEADER_ID_START + 2680;
    public static final int PH_PWF_PAIRED_LIST = PHONE_HMI_HEADER_ID_START
            + 2672;
    public static final int PH_PWF_DEFAULT_TAB_VALUE = PHONE_HMI_HEADER_ID_START
            + 2673;
    public static final int PH_PWF_ADD_DEFAULT_WIDGET_FRAGMNENT = PHONE_HMI_HEADER_ID_START
            + 2674;
    public static final int PH_PWF_ADD_RECENT_WIDGET_FRAGMNENT = PHONE_HMI_HEADER_ID_START
            + 2675;
    public static final int PH_PWF_ADD_FAVORITE_WIDGET_FRAGMNENT = PHONE_HMI_HEADER_ID_START
            + 2676;
    public static final int PH_PWF_PAIRED_DEVICE_LIST = PHONE_HMI_HEADER_ID_START
            + 2677;
    public static final int CALL_VIEW_HANDLER_MULTI_CALL_OVERLAY_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START
            + 2678;
    public static final int PH_PWF_HFP_STATUS_CHANGED_STATUS = PHONE_HMI_HEADER_ID_START
            + 2679;
    public static final int PH_PWF_DIAL_NUMBER = PHONE_HMI_HEADER_ID_START
            + 2680;
    public static final int PHONE_BOOK_ACTIVE_DEVICE_ON_MISSED_CALL = PHONE_HMI_HEADER_ID_START
            + 2681;
    public static final int PHONE_RECENTS_MODEL_ACTIVE_DEVICE_ON_MISSED_CALL = PHONE_HMI_HEADER_ID_START
            + 2682;
    public static final int PHONE_FRAGMENT_SET_ACTIVE_DEVICE_ID_ON_MISSED_CALL_NOTIFICATION = PHONE_HMI_HEADER_ID_START
            + 2683;
    public static final int PHONE_HMI_NOTIFICATION_MANAGER_CANCEL_MISSED_NOTIFN_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2684;
    /**
     * Variable to get list size of current calls.
     */
    public static final int CALL_DETAILS_MODEL_GET_ALL_CURRENT_CALLS_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START
            + 2685;
    public static final int CALL_DETAILS_PRESENTER_GET_ALL_CURRENT_CALLS_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START
            + 2686;
    public static final int CALL_VIEW_HANDLER_SINGLE_OVERLAY_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START
            + 2687;
    public static final int PH_PWF_ORH_HANDLE_MESSAGE_TYPE = PHONE_HMI_HEADER_ID_START
            + 2688;
    public static final int PH_PBDCH_SHOW_POPUP = PHONE_HMI_HEADER_ID_START
            + 2689;
    public static final int PH_PBDCH_SET_REMOTE_IMAGE_BG = PHONE_HMI_HEADER_ID_START
            + 2690;
    public static final int PH_PBDCH_SET_REMOTE_VIEW_BUTTON = PHONE_HMI_HEADER_ID_START
            + 2691;
    public static final int PH_PBDCH_LIST_VIEW_GET_VIEW = PHONE_HMI_HEADER_ID_START
            + 2692;
    public static final int PH_PBDCH_ON_STATE_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2693;
    public static final int PH_PBDCH_RECEVIER_ACTION = PHONE_HMI_HEADER_ID_START
            + 2694;
    public static final int PH_PBDCH_DISMISS_POPUP = PHONE_HMI_HEADER_ID_START
            + 2695;
    public static final int PH_PSEL_CALL_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2696;
    public static final int PH_PSEL_CALL_DURATION_CHANGED_CALL_ID = PHONE_HMI_HEADER_ID_START
            + 2697;
    public static final int PH_PSEL_CALL_DURATION_CHANGED_DURATION = PHONE_HMI_HEADER_ID_START
            + 2698;
    public static final int PH_PSEL_MUTE_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2699;
    public static final int PH_PSEL_CONTACT_LIST_SIZE_CHANGED_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2700;
    public static final int PH_PSEL_CONTACT_LIST_SIZE_CHANGED_SIZE = PHONE_HMI_HEADER_ID_START
            + 2701;
    public static final int PH_PSEL_RECENTS_LIST_SIZE_CHANGED_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2702;
    public static final int PH_PSEL_RECENTS_LIST_SIZE_CHANGED_SIZE = PHONE_HMI_HEADER_ID_START
            + 2703;
    public static final int PH_PSEL_VR_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2704;
    public static final int PH_PSEL_NOTIFY_FAV_UPDATED_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2705;
    public static final int PH_PSEL_NOTIFY_FAV_UPDATED_LIST_SIZE = PHONE_HMI_HEADER_ID_START
            + 2706;
    public static final int PH_PSEL_NOTIFY_SEARCH_FINISHED_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2707;
    public static final int PH_PSEL_NOTIFY_SEARCH_FINISHED = PHONE_HMI_HEADER_ID_START
            + 2708;
    public static final int PH_PSEL_NOTIFY_DD_STATE_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2709;
    public static final int PH_PSEL_NOTIFY_TUNE_KNOB_SCROLL_RIGHT = PHONE_HMI_HEADER_ID_START
            + 2710;
    public static final int PH_PSEL_NOTIFY_TUNE_KNOB_SCROLL_LEFT = PHONE_HMI_HEADER_ID_START
            + 2711;
    public static final int PH_PSEL_NOTIFY_TUNE_KNOB_BROWSE_ENTER = PHONE_HMI_HEADER_ID_START
            + 2712;
    public static final int PH_PSEL_NOTIFY_ZERO_RECENT_LIST = PHONE_HMI_HEADER_ID_START
            + 2713;
    public static final int PH_PSEL_NOTIFY_EMERGENCY_NUMBER_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2714;
    public static final int PH_PASEH_MESSAGE_TYPE = PHONE_HMI_HEADER_ID_START
            + 2715;
    public static final int PH_DDP_ADD_VIEW = PHONE_HMI_HEADER_ID_START
            + 2717;
    public static final int PH_DDP_ADD_FAV_DEVICE_VIEW = PHONE_HMI_HEADER_ID_START
            + 2718;
    public static final int PH_DDP_ADD_PROFILE_DEVICE_VIEW = PHONE_HMI_HEADER_ID_START
            + 2719;
    public static final int PH_DDP_REMOVE_PROFILE_DEVICE_VIEW = PHONE_HMI_HEADER_ID_START
            + 2720;
    public static final int PH_DDP_REMOVE_VIEW = PHONE_HMI_HEADER_ID_START
            + 2721;
    public static final int PH_DDP_REMOVE_FAV_DEVICE_VIEW = PHONE_HMI_HEADER_ID_START
            + 2722;
    public static final int PH_DDP_GET_PAIRED_DEVICE_LIST = PHONE_HMI_HEADER_ID_START
            + 2723;
    public static final int PH_DDP_START_DISCOVERY_MODE = PHONE_HMI_HEADER_ID_START
            + 2724;
    public static final int PH_DDP_CANCEL_DISCOVERY = PHONE_HMI_HEADER_ID_START
            + 2725;
    public static final int PH_DDP_STOP_DISCOVERY = PHONE_HMI_HEADER_ID_START
            + 2726;
    public static final int PH_DDP_ENABLE_DISCOVERY_MODE = PHONE_HMI_HEADER_ID_START
            + 2727;
    public static final int PH_DDP_DISABLE_DISCOVERY_MODE = PHONE_HMI_HEADER_ID_START
            + 2728;
    public static final int PH_DDP_ADD_LISTENER = PHONE_HMI_HEADER_ID_START
            + 2729;
    public static final int PH_DDP_REMOVE_LISTENER = PHONE_HMI_HEADER_ID_START
            + 2730;
    public static final int PH_DDP_PAIRING_SSP_ACCEPT = PHONE_HMI_HEADER_ID_START
            + 2731;
    public static final int PH_DDP_PAIRING_SSP_REJECT = PHONE_HMI_HEADER_ID_START
            + 2732;
    public static final int PH_DDP_PAIRING_SUCCESS = PHONE_HMI_HEADER_ID_START
            + 2733;
    public static final int PH_DDP_CHANGE_SCREEN = PHONE_HMI_HEADER_ID_START
            + 2734;
    public static final int PH_DDP_SET_ACTIVE_PHONE = PHONE_HMI_HEADER_ID_START
            + 2735;
    public static final int PH_DDP_GET_ACTIVE_PHONE = PHONE_HMI_HEADER_ID_START
            + 2736;
    public static final int PH_DDP_GET_DEVICE_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START
            + 2737;
    public static final int PH_DDP_GET_SORTED_CONNECTED_PROFILE = PHONE_HMI_HEADER_ID_START
            + 2738;
    public static final int PH_DDP_GET_PAIRED_DEVICE_LIST_MAP = PHONE_HMI_HEADER_ID_START
            + 2739;
    public static final int PH_DDP_ON_CHANGE_SCREEN = PHONE_HMI_HEADER_ID_START
            + 2740;
    public static final int PH_DDP_ON_DISCOVERY_MODE_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2741;
    public static final int PH_DDP_ON_PAIRING_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2742;
    public static final int PH_DDP_GET_PHONE_NAME = PHONE_HMI_HEADER_ID_START
            + 2743;
    public static final int PH_DDP_GET_CONNECTED_DEVICES = PHONE_HMI_HEADER_ID_START
            + 2744;
    public static final int PH_DDP_SET_FAV_DEVICE_INDEX = PHONE_HMI_HEADER_ID_START
            + 2745;
    public static final int PH_DDP_SET_FAV_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2746;
    public static final int PH_DDP_REPLACE_CONNECTED_DEVICE_PROFILE = PHONE_HMI_HEADER_ID_START
            + 2747;
    public static final int PH_DDP_DECIDE_CONNECTION_PROGRESS_PAIRING = PHONE_HMI_HEADER_ID_START
            + 2748;
    public static final int PH_DDP_DECIDE_CONNECTION_PROGRESS_SCREEN = PHONE_HMI_HEADER_ID_START
            + 2749;
    public static final int PH_DDP_DECIDE_CONNECTION_PROGRESS_DEVICE_DATA = PHONE_HMI_HEADER_ID_START
            + 2750;
    public static final int PH_DDP_USER_CONNECTED_DEVICES_ID = PHONE_HMI_HEADER_ID_START
            + 2751;
    public static final int PH_DDP_USER_CONNECTED_DEVICES_STATUS = PHONE_HMI_HEADER_ID_START
            + 2752;
    public static final int PH_DDP_PROFILE_CONNECTION_ONCLICK_SCREEN = PHONE_HMI_HEADER_ID_START
            + 2753;
    public static final int PH_DDP_PROFILE_CONNECTION_ONCLICK_DEVICE_DATA = PHONE_HMI_HEADER_ID_START
            + 2754;
    public static final int PH_DDP_DECIDE_FAVORITE_DEVICE_COUNT = PHONE_HMI_HEADER_ID_START
            + 2755;
    public static final int PH_DDP_MULTI_PHONE_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2756;
    public static final int PH_DDP_SHOW_PROJECTION_ENABLE_POPUP = PHONE_HMI_HEADER_ID_START
            + 2757;
    public static final int PH_DDP_SHOW_PROJECTION_ENABLE_POPUP_PROFILE = PHONE_HMI_HEADER_ID_START
            + 2758;
    public static final int PH_DDP_SHOW_PROJECTION_ENABLE_POPUP_NOT_STARTED =
            PHONE_HMI_HEADER_ID_START + 2759;
    public static final int PH_DDP_SHOW_PROJECTION_ENABLE_POPUP_NO_BUNDLE_KEY = PHONE_HMI_HEADER_ID_START
            + 2760;
    public static final int PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP = PHONE_HMI_HEADER_ID_START
            + 2761;
    public static final int PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP_CANCEL = PHONE_HMI_HEADER_ID_START
            + 2762;
    public static final int PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP_SIZE_ZERO = PHONE_HMI_HEADER_ID_START
            + 2763;
    public static final int PH_DDP_CANCEL_SHOW_START_PROJECTION_POPUP_SHOWING_STATUS = PHONE_HMI_HEADER_ID_START
            + 2764;
    public static final int PH_DDP_PREPARE_PROJECTION_BUNDLE_PROFILE = PHONE_HMI_HEADER_ID_START
            + 2765;
    public static final int PH_DDP_ON_HFP_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2767;
    public static final int PH_DDP_ON_HFP_STATUS_CHANGED_STATUS = PHONE_HMI_HEADER_ID_START
            + 2768;
    public static final int PH_DDP_ON_A2DP_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2771;
    public static final int PH_DDP_ON_A2DP_STATUS_CHANGED_STATUS = PHONE_HMI_HEADER_ID_START
            + 2772;
    public static final int PH_DDP_ON_PROJECTION_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2773;
    public static final int PH_DDP_ON_PROJECTION_STATUS_CHANGED_DEVICE = PHONE_HMI_HEADER_ID_START
            + 2774;
    public static final int PH_DDP_IS_START_PROJECTION_POPUP_SHOWING = PHONE_HMI_HEADER_ID_START
            + 2775;
    public static final int PH_DDP_IS_START_PROJECTION_POPUP_SHOWING_RECEIPT_SIZE_ZERO = PHONE_HMI_HEADER_ID_START
            + 2776;
    public static final int PH_DDP_IS_START_PROJECTION_POPUP_SHOWING_SAME = PHONE_HMI_HEADER_ID_START
            + 2777;
    public static final int PH_DDP_REPLACE_CONNECTED_DEVICE_TO_CONNECT = PHONE_HMI_HEADER_ID_START
            + 2778;
    public static final int PH_DDP_REPLACE_CONNECTED_DEVICE_TO_DISCONNECT = PHONE_HMI_HEADER_ID_START
            + 2779;
    public static final int PH_DCTH_DEVICE_ID = PHONE_HMI_HEADER_ID_START
            + 2780;
    public static final int PH_DCTH_SHOW_POPUP = PHONE_HMI_HEADER_ID_START
            + 2781;
    public static final int PH_DCTH_STOP_PAIRING_STATUS = PHONE_HMI_HEADER_ID_START
            + 2782;
    public static final int PH_DCTH_POP_NOT_SHOWING = PHONE_HMI_HEADER_ID_START
            + 2783;
    public static final int PH_DCTH_PROJECTION_NOT_AVAILABLE = PHONE_HMI_HEADER_ID_START
            + 2784;
    public static final int PH_DCTH_PROJECTION_LIST_SIZE = PHONE_HMI_HEADER_ID_START
            + 2785;
    public static final int PH_DCTH_CONNECTION_TYPE = PHONE_HMI_HEADER_ID_START
            + 2786;
    public static final int PH_DCTH_ON_POPUP_SHOW_COMPLETE_RECEIPT = PHONE_HMI_HEADER_ID_START
            + 2787;
    public static final int PH_DCTH_SET_RECEIPT_NUMBER = PHONE_HMI_HEADER_ID_START
            + 2788;
    public static final int PH_DCTH_ON_LIST_VIEW_GET_VIEW = PHONE_HMI_HEADER_ID_START
            + 2789;
    public static final int PH_DCTH_SEEK_BAR_PROGRESS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2790;
    public static final int PH_DCTH_ON_DD_STATE_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2791;
    public static final int PH_DCTH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_ACTION = PHONE_HMI_HEADER_ID_START
            + 2792;
    public static final int PH_DCTH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_RECEIPT = PHONE_HMI_HEADER_ID_START
            + 2793;
    public static final int PH_DCTH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_NO_RECEIPT = PHONE_HMI_HEADER_ID_START
            + 2794;
    public static final int PH_DCTH_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START
            + 2795;
    public static final int PH_DCTH_SHOW_POPUP_RECEIPT = PHONE_HMI_HEADER_ID_START
            + 2796;
    public static final int PH_PFH_SHOW_POPUP = PHONE_HMI_HEADER_ID_START
            + 2798;
    public static final int PH_PFH_DD_STATE = PHONE_HMI_HEADER_ID_START
            + 2799;
    public static final int PH_PFH_SHOW_POPUP_RECEIPT = PHONE_HMI_HEADER_ID_START
            + 2800;
    public static final int PH_PFH_POPUP_NOT_SHOWING = PHONE_HMI_HEADER_ID_START
            + 2802;
    public static final int PH_PFH_ON_POPUP_SHOW_COMPLETE = PHONE_HMI_HEADER_ID_START
            + 2803;
    public static final int PH_PFH_SET_RECEIPT_NUMBER = PHONE_HMI_HEADER_ID_START
            + 2804;
    public static final int PH_PFH_ON_LIST_VIEW_GET_VIEW = PHONE_HMI_HEADER_ID_START
            + 2805;
    public static final int PH_PFH_SEEK_BAR_PROGRESS_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2806;
    public static final int PH_PFH_ON_DD_STATE_CHANGED = PHONE_HMI_HEADER_ID_START
            + 2807;
    public static final int PH_PFH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_ACTION = PHONE_HMI_HEADER_ID_START
            + 2808;
    public static final int PH_PFH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_RECEIPT = PHONE_HMI_HEADER_ID_START
            + 2809;
    public static final int PH_PFH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_NO_RECEIPT = PHONE_HMI_HEADER_ID_START
            + 2810;
    public static final int PH_PFH_CANCEL_POPUP = PHONE_HMI_HEADER_ID_START
            + 2811;
    public static final int PH_ENDA_SET_CLICK_POSITION = PHONE_HMI_HEADER_ID_START
            + 2825;
    public static final int PH_PSEL_PH_PSEL_NOTIFY_SEARCH_FINISHED_SEARCH_TEXT = PHONE_HMI_HEADER_ID_START
            + 2826;
    public static final int PH_PWF_DIAL_NUMBER_DEVICE_LIST = PHONE_HMI_HEADER_ID_START
            + 2827;
    public static final int PH_PWF_UPDATE_CALL_DURATION = PHONE_HMI_HEADER_ID_START
            + 2828;
    public static final int PH_PWF_UPDATE_CALL_DURATION_CALLID = PHONE_HMI_HEADER_ID_START
            + 2829;
    public static final int PH_PWF_UPDATE_CALL_AUDIO_TRANSFER_CHANGE = PHONE_HMI_HEADER_ID_START
            + 2830;
    public static final int PH_DCTH_POP_CHECK_POP_UP_SHOWING = PHONE_HMI_HEADER_ID_START
            + 2831;
    public static final int PH_DCTH_HANDLE_SUCCESS = PHONE_HMI_HEADER_ID_START
            + 2832;
    public static final int PH_PFH_PAIRING_FAILURE_HANDLER = PHONE_HMI_HEADER_ID_START
            + 2833;
    public static final int PH_PFH_STOP_DISCOVERY_MODE = PHONE_HMI_HEADER_ID_START
            + 2834;
    public static final int PH_PFH_CHECK_POPUP_CURRENTLY_SHOWING = PHONE_HMI_HEADER_ID_START
            + 2835;
    public static final int PH_PWF_HFP_STATUS_CHANGED_DEVICE = PHONE_HMI_HEADER_ID_START
            + 2836;
    public static final int PH_PWF_UPDATE_CALL_AUDIO_TRANSFER_CHANGE_DEVICE = PHONE_HMI_HEADER_ID_START
            + 2837;
    public static final int PH_PWF_INCOMING_CALL_STATUS_CHANGE_CALLDATA = PHONE_HMI_HEADER_ID_START
            + 2838;
    public static final int PH_PWF_INCOMING_CALL_STATUS_CHANGE_STATUS = PHONE_HMI_HEADER_ID_START
            + 2839;
    public static final int PHONE_BROADCAST_START_PROJECTION_POPUP_ALREADY_TRIGGERED = PHONE_HMI_HEADER_ID_START + 2840;
    public static final int DEVICE_DETAILS_DECIDE_CONNECTION_POPUP_ALREADY_TRIGGERED = PHONE_HMI_HEADER_ID_START + 2841;
    public static final int START_PROJECTION_POPUP_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 2842;
    public static final int PHONE_HMI_CREATE_SHORT_CUT_HANDLE_MENU_BAR_VISIBILITY =
            PHONE_HMI_HEADER_ID_START + 2844;
    public static final int PH_DSF_SHOW_DIALOG_EXCEPTION = PHONE_HMI_HEADER_ID_START + 2845;
    public static final int PH_DND_SETTING_SHOW_DIALOG_EXCEPTION = PHONE_HMI_HEADER_ID_START + 2846;
    public static final int PHONE_DEVICE_LIST_ADAPTER_SET_PHONE_ICON_ISCONNECTED =
            PHONE_HMI_HEADER_ID_START + 2847;
    public static final int PHONE_DEVICE_LIST_ADAPTER_FUNCTIONICONCLICK_STATE =
            PHONE_HMI_HEADER_ID_START + 2848;
    public static final int DEVICE_SERVICE_EVENT_LSNR_NOTIFY_MULTI_PHONE_STATUS
            = PHONE_HMI_HEADER_ID_START + 2849;
    public static final int DEVICE_SERVICE_EVENT_LSNR_NOTIFY_GLOBAL_DND_STATUS
            = PHONE_HMI_HEADER_ID_START + 2850;
    public static final int CALL_DETAILS_PRESENTER_CALL_DURATION_CHANGED_CALL_ID
            = PHONE_HMI_HEADER_ID_START + 2851;
    public static final int CALL_DETAILS_PRESENTER_CALL_DURATION_CHANGED_DURATION
            = PHONE_HMI_HEADER_ID_START + 2852;
    public static final int CALL_DETAILS_PRESENTER_PROCESS_DIAL
            = PHONE_HMI_HEADER_ID_START + 2853;
    public static final int CALL_DETAILS_PRESENTER_PROCESS_DIAL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 2854;
    public static final int CALL_DETAILS_PRESENTER_GET_CALL_DURATION = PHONE_HMI_HEADER_ID_START + 2855;
    public static final int CALL_DETAILS_PRESENTER_GET_CALL_DATA = PHONE_HMI_HEADER_ID_START + 2856;
    public static final int CALL_DETAILS_PRESENTER_IS_CALL_EXIST = PHONE_HMI_HEADER_ID_START + 2857;
    public static final int CALL_DETAILS_PRESENTER_CALL_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START + 2858;
    public static final int CALL_DETAILS_PRESENTER_GET_CURRENT_CALLS = PHONE_HMI_HEADER_ID_START + 2859;
    public static final int CALL_DETAILS_PRESENTER_IS_DIAL_FEATURE_ENABLED = PHONE_HMI_HEADER_ID_START + 2860;
    public static final int CALL_LIST_FRAGMENT_FAVORITE_ITEM_CLICKED = PHONE_HMI_HEADER_ID_START + 2861;
    public static final int CALL_LIST_FRAGMENT_ON_SEARCH_ITEM_CLICKED = PHONE_HMI_HEADER_ID_START + 2862;
    public static final int CALL_LIST_FRAGMENT_ON_TOUCH
            = PHONE_HMI_HEADER_ID_START + 2863;
    public static final int CALL_LIST_FRAGMENT_SEARCH_ITEM_VIEW
            = PHONE_HMI_HEADER_ID_START + 2864;
    public static final int CALL_LIST_FRAGMENT_ON_SCROLL_DONE
            = PHONE_HMI_HEADER_ID_START + 2865;
    public static final int CALL_LIST_FRAGMENT_ON_SCROLL_LEFT
            = PHONE_HMI_HEADER_ID_START + 2866;
    public static final int CALL_LIST_FRAGMENT_ON_SCROLL_RIGHT
            = PHONE_HMI_HEADER_ID_START + 2867;
    public static final int FAVOURITE_WIDGET_FRAGMENT_ON_FAVORITE_ITEM_CLICKED
            = PHONE_HMI_HEADER_ID_START + 2868;
    public static final int PAIRING_COMPLETE_HANDLER_BTSA_DEV_COUNT
            = PHONE_HMI_HEADER_ID_START + 2869;
    public static final int PAIRING_COMPLETE_HANDLER_HFP_STATUS
            = PHONE_HMI_HEADER_ID_START + 2870;
    public static final int PAIRING_COMPLETE_HANDLER_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 2871;
    public static final int REPLACE_CONNECTED_HANDLER_DEVICE_LIST
            = PHONE_HMI_HEADER_ID_START + 2874;
    public static final int HARD_CONTROL_PRESENTER_REMOVE_LISTENER
            = PHONE_HMI_HEADER_ID_START + 2875;
    public static final int PH_RLF_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 2876;
    public static final int PH_RLF_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 2877;
    public static final int PH_RECENT_FRAGEMENT_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 2878;
    public static final int PH_RECENT_FRAGEMENT_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 2879;
    public static final int PH_RF_ON_PAGE_SELECTED_RLF_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 2880;
    public static final int PH_RECENT_BASE_FRAGEMENT_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 2881;
    public static final int PH_RECENT_BASE_FRAGEMENT_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 2882;
    public static final int PH_RBF_ON_PAGE_SELECTED_RF_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 2883;
    public static final int PH_DEVICE_LIST_FRAGEMENT_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 2884;
    public static final int PH_DEVICE_LIST_FRAGEMENT_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 2885;
    public static final int PH_DEVICE_DETAILS_FRAGEMENT_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 2886;
    public static final int PH_DEVICE_DETAILS_FRAGEMENT_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 2887;
    public static final int PH_DDF_ON_PAGE_SELECTED_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 2888;
    public static final int PH_PHONE_BOOK_FRAGEMENT_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 2889;
    public static final int PH_PHONE_BOOK_FRAGEMENT_ON_PAGE_UNSELECTED
            = PHONE_HMI_HEADER_ID_START + 2890;
    public static final int PH_PBF_ON_PAGE_SELECTED_CLF_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 2891;
    public static final int PHONE_BOOK_BASE_FRAGMENT_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 2892;
    public static final int PH_PBBF_ON_PAGE_SELECTED_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 2893;
    public static final int PHONE_SORTED_CONNECTED_DEVICES_SORTED_DEVICEID_LIST =
            PHONE_HMI_HEADER_ID_START + 2894;
    public static final int PHONE_SORTED_CONNECTED_DEVICES_NOT_ADDED_DEVICE =
            PHONE_HMI_HEADER_ID_START + 2896;
    public static final int PHONE_DDM_SCD_SORTED_CONNECTED_DEVICE_LIST =
            PHONE_HMI_HEADER_ID_START + 2897;
    public static final int PHONE_DDM_GET_CONNECTED_DEVICES_INVALID_DEVICE_DATA =
            PHONE_HMI_HEADER_ID_START + 2898;
    public static final int PHONE_DDM_GET_CONNECTED_DEVICES =
            PHONE_HMI_HEADER_ID_START + 2899;
    public static final int PHONE_SERVICE_INTERFACE_ON_SERVICE_CONNECTED =
            PHONE_HMI_HEADER_ID_START + 2900;
    public static final int PHONE_SERVICE_INTERFACE_ON_SERVICE_DISCONNECTED =
            PHONE_HMI_HEADER_ID_START + 2901;
    public static final int PHONE_SERVICE_INTERFACE_CONNECTION_STATUS =
            PHONE_HMI_HEADER_ID_START + 2902;
    public static final int PHONE_SERVICE_INTERFACE_DIAL_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2903;
    public static final int PHONE_SERVICE_INTERFACE_DIAL_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2904;
    public static final int PHONE_SERVICE_INTERFACE_TERMINATE_CALL_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2905;
    public static final int PHONE_SERVICE_INTERFACE_HOLD_CALL_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2906;
    public static final int PHONE_SERVICE_INTERFACE_UNHOLD_CALL_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2907;
    public static final int PHONE_SERVICE_INTERFACE_SET_MUTE_STATUS =
            PHONE_HMI_HEADER_ID_START + 2908;
    public static final int PHONE_SERVICE_INTERFACE_MUTE_STATUS =
            PHONE_HMI_HEADER_ID_START + 2909;
    public static final int PHONE_SERVICE_INTERFACE_ACCEPT_INCOMING_CALL_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2910;
    public static final int PHONE_SERVICE_INTERFACE_REJECT_INCOMING_CALL_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2911;
    public static final int PHONE_SERVICE_INTERFACE_DELETE_CONTACTDATA_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2912;
    public static final int PHONE_SERVICE_INTERFACE_DELETE_RECENTS_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2913;
    public static final int PHONE_SERVICE_INTERFACE_RECENTS_LIST_SIZE =
            PHONE_HMI_HEADER_ID_START + 2915;
    public static final int PHONE_SERVICE_INTERFACE_CONTACT_LIST_SIZE =
            PHONE_HMI_HEADER_ID_START + 2916;
    public static final int PHONE_SERVICE_INTERFACE_CONTACT_COUNT_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2917;
    public static final int PHONE_SERVICE_INTERFACE_RECENTS_COUNT_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2918;
    public static final int PHONE_SERVICE_INTERFACE_MARKET_TYPE =
            PHONE_HMI_HEADER_ID_START + 2919;
    public static final int PHONE_SERVICE_INTERFACE_IS_ADD_POSSIBLE =
            PHONE_HMI_HEADER_ID_START + 2920;
    public static final int PHONE_SERVICE_INTERFACE_GET_FAVORITE_CONTACTS_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2922;
    public static final int PHONE_SERVICE_INTERFACE_REQUEST_SEARCH_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2923;
    public static final int PHONE_SERVICE_INTERFACE_GET_CONTACTDATA_ON_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2924;
    public static final int PHONE_SERVICE_INTERFACE_RESTRICTION_TYPE =
            PHONE_HMI_HEADER_ID_START + 2925;
    public static final int PHONE_SERVICE_INTERFACE_REGISTER_TUNE_KNOB =
            PHONE_HMI_HEADER_ID_START + 2927;
    public static final int PHONE_SERVICE_INTERFACE_USER_CONNECTED_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2928;
    public static final int PHONE_SERVICE_INTERFACE_UNREGISTER_TUNE_KNOB =
            PHONE_HMI_HEADER_ID_START + 2929;
    public static final int PHONE_SERVICE_INTERFACE_STOP_VOICE_RECOGNITION =
            PHONE_HMI_HEADER_ID_START + 2930;
    public static final int PHONE_SERVICE_INTERFACE_SEARCH_RESULT_COUNT =
            PHONE_HMI_HEADER_ID_START + 2931;
    public static final int PHONE_SERVICE_INTERFACE_PLAY_BONK_TONE =
            PHONE_HMI_HEADER_ID_START + 2932;
    public static final int PHONE_SERVICE_INTERFACE_PLAY_REJECTION_TONE =
            PHONE_HMI_HEADER_ID_START + 2934;
    public static final int PHONE_SERVICE_INTERFACE_GET_CONTACT_COUNT_FROM_PROVIDER =
            PHONE_HMI_HEADER_ID_START + 2935;
    public static final int PHONE_SERVICE_INTERFACE_SET_RINGTONE_MUTE =
            PHONE_HMI_HEADER_ID_START + 2937;
    public static final int PHONE_SERVICE_INTERFACE_GET_EMERGENCY_NUMBERS =
            PHONE_HMI_HEADER_ID_START + 2936;
    public static final int PHONE_SERVICE_INTERFACE_GET_RINGTONE_MUTE =
            PHONE_HMI_HEADER_ID_START + 2938;
    public static final int PHONE_SERVICE_INTERFACE_RESEET_EMERGENCY_INDEX =
            PHONE_HMI_HEADER_ID_START + 2939;
    public static final int PHONE_SERVICE_INTERFACE_UPDATE_EMERGENCY_INDEX =
            PHONE_HMI_HEADER_ID_START + 2940;
    public static final int PHONE_SERVICE_INTERFACE_NEW_EMERGENCY_NUMBER =
            PHONE_HMI_HEADER_ID_START + 2941;
    public static final int PHONE_SERVICE_INTERFACE_REQUEST_KEYS_FOR_DEVICE =
            PHONE_HMI_HEADER_ID_START + 2942;
    public static final int PHONE_SERVICE_INTERFACE_GET_SHORTCUT_FOR_DEVICE =
            PHONE_HMI_HEADER_ID_START + 2943;
    public static final int PHONE_SERVICE_INTERFACE_SET_CURRENT_HMI_SCREEN_ID =
            PHONE_HMI_HEADER_ID_START + 2944;
    public static final int PHONE_SERVICE_INTERFACE_GET_CURRENT_HMI_SCREEN_ID =
            PHONE_HMI_HEADER_ID_START + 2945;
    public static final int PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_ACTIVIE_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2946;
    public static final int PHONE_PERSONAL_ACCOUNT_LISTENER_NOTIFY_PERSONAL_TYPE =
            PHONE_HMI_HEADER_ID_START + 2947;
    public static final int PHONE_DEFAULT_WIDGET_FRAGMENT_PHONE_LAUNCHED =
            PHONE_HMI_HEADER_ID_START + 2948;
    public static final int PHONE_PAIRING_PROGRESS_SHOW_COMPLETE_RECEIPT_ID =
            PHONE_HMI_HEADER_ID_START + 2949;
    public static final int PHONE_PAIRING_PROGRESS_SET_RECEIPT_ID =
            PHONE_HMI_HEADER_ID_START + 2948;
    public static final int PHONE_PAIRING_PROGRESS_DD_STATE_CHANGED =
            PHONE_HMI_HEADER_ID_START + 2949;
    public static final int PHONE_PAIRING_PROGRESS_ON_RECEIVE_ACTION =
            PHONE_HMI_HEADER_ID_START + 2950;
    public static final int PHONE_SEARCH_FRGMT_SET_AVAIABLE_KEYS_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2951;
    public static final int PHONE_SERVICE_INTERFACE_REMOTE_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 2952;
    public static final int PHONE_PAIRING_PROGRESS_ON_RECEIVE =
            PHONE_HMI_HEADER_ID_START + 2953;
    public static final int PHONE_PAIRING_PROGRESS_HANDLER_CANCEL_POPUP =
            PHONE_HMI_HEADER_ID_START + 2954;
    public static final int PHONE_PAIRING_PROGRESS_HANDLER_STOP_PAIRING_CANCEL_BONDING =
            PHONE_HMI_HEADER_ID_START + 2955;
    public static final int PHONE_PAIRING_PROGRESS_HANDLER_STOP_DISCOVERY =
            PHONE_HMI_HEADER_ID_START + 2956;
    public static final int PHONE_DEFAULT_WIDGET_FRAGMENT_INVOKE_PHONE =
            PHONE_HMI_HEADER_ID_START + 2957;
    public static final int PHONE_DEFAULT_WIDGET_FRAGMENT_ON_CLICK_HANDLED =
            PHONE_HMI_HEADER_ID_START + 2958;
    public static final int PHONE_PAIRING_PROGRESS_JUDGEMENT_STATE =
            PHONE_HMI_HEADER_ID_START + 2959;
    public static final int DEFAULT_WIDGET_FRAGMENT_RECEIPT_RECEIVERS_FOUND =
            PHONE_HMI_HEADER_ID_START + 2960;
    public static final int PHONE_ACTIVE_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 2961;
    public static final int PHONE_ACTIVE_HFP_STATUS =
            PHONE_HMI_HEADER_ID_START + 2962;
    public static final int PHONE_SERVICE_INTERFACE_BIND_SERVICE_ISREQUESTED =
            PHONE_HMI_HEADER_ID_START + 2963;
    public static final int DEVICE_SERVICE_INTERFACE_BIND_SERVICE_ISREQUESTED =
            PHONE_HMI_HEADER_ID_START + 2964;
    public static final int PERSONAL_ACC_SERVICE_INTERFACE_BIND_SERVICE_ISREQUESTED =
            PHONE_HMI_HEADER_ID_START + 2965;
    public static final int START_PROJECTION_POPUP_HANDLE_SUCCESS
            = PHONE_HMI_HEADER_ID_START + 2966;
    public static final int DEVICE_DETAILS_PRESENTER_UPDATE_LIST_VIEW
            = PHONE_HMI_HEADER_ID_START + 2967;
    public static final int DEVICE_DETAILS_PRESENTER_UPDATE_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 2968;
    public static final int DEVICE_LIST_FRAGMENT_UPDATE_DEVICE_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 2969;
    public static final int DEVICE_LIST_FRAGMENT_UPDATE_LIST_ITEMS_NULL
            = PHONE_HMI_HEADER_ID_START + 2970;
    /**
     * Phone Contact list adapter update selected list item
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM_POSITION =
            PHONE_HMI_HEADER_ID_START + 2971;
    /**
     * Phone Recent list adapter update selected list item
     */
    public static final int PHONE_RECENT_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM_POSITION =
            PHONE_HMI_HEADER_ID_START + 2972;
    public static final int RECENTS_MODEL_UPDATE_RECENT_DATA_POSITION_LIST_SIZE =
            PHONE_HMI_HEADER_ID_START + 2975;
    /**
     * variable to represent PU0047 on receive action
     */
    public static final int PU0047_ON_RECEIVE_ACTION =
            PHONE_HMI_HEADER_ID_START + 2976;
    /**
     * variable to represent PU0047 on receive invalid action
     */
    public static final int PU0047_ON_RECEIVE_INVALID_ACTION =
            PHONE_HMI_HEADER_ID_START + 2977;
    public static final int DEVICE_DETAILS_PRESENTER_GET_CONNECTED_ENABLED_DEVICE_COUNT
            = PHONE_HMI_HEADER_ID_START + 2978;
    public static final int PH_DDP_GET_CONNECTED_ENABLED_DEVICES
            = PHONE_HMI_HEADER_ID_START + 2979;
    public static final int PH_DDM_GET_CONNECTED_ENABLED_DEVICES_NULL
            = PHONE_HMI_HEADER_ID_START + 2980;
    public static final int PH_DDM_GET_CONNECTED_ENABLED_DEVICES_SIZE
            = PHONE_HMI_HEADER_ID_START + 2981;
    public static final int PH_DDM_GET_CONNECTED_ENABLED_DEVICES_LIST
            = PHONE_HMI_HEADER_ID_START + 2982;
    public static final int PH_DDM_GET_CONNECTED_ENABLED_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 2983;
    public static final int PH_DDM_GET_CONNECTED_ENABLED_DEVICE_ENABLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 2984;
    public static final int PH_DDM_GET_CONNECTED_ENABLED_DEVICES_FINAL_SIZE
            = PHONE_HMI_HEADER_ID_START + 2985;
    public static final int PH_DDM_GET_CONNECTED_ENABLED_DEVICES_FINAL_LIST
            = PHONE_HMI_HEADER_ID_START + 2986;
    public static final int PHONE_BASE_PROJECTION_CONNECTION_STATUS_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 2987;
    public static final int PH_PF_CHANGE_TAB_ENABLE_HFP_SUPPORTED_DEVICES_COUNT
            = PHONE_HMI_HEADER_ID_START + 2988;
    public static final int DEVICE_LIST_FRAGMENT_DISPLAY_NO_PPHONE_CONNECTED_DEVCE_LIST_SIZE_ZERO
            = PHONE_HMI_HEADER_ID_START + 2989;
    public static final int DEVICE_LIST_FRAGMENT_DISPLAY_NO_PPHONE_CONNECTED_DEVCE_LIST_SIZE_NON_ZERO
            = PHONE_HMI_HEADER_ID_START + 2990;
    public static final int DEVICE_LIST_FRAGMENT_ON_CLICK_DEVICE_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 2991;
    public static final int DEVICE_LIST_FRAGMENT_DISPLAY_NO_PHONE_CONNECTED_DEVICE_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 2992;
    /**
     * variable to represent incoming call status
     */
    public static final int PHONE_FRAGMENT_INCOMING_CALL_STATUS =
            PHONE_HMI_HEADER_ID_START + 2993;
    /**
     * variable to represent vr status
     */
    public static final int PHONE_FRAGMENT_VR_STATUS =
            PHONE_HMI_HEADER_ID_START + 2994;
    /**
     * variable to represent siri status
     */
    public static final int STATUS_BAR_SIRI_STATUS =
            PHONE_HMI_HEADER_ID_START + 2995;
    /**
     * variable to represent add siri view
     */
    public static final int STATUS_BAR_ADD_SIRI_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 2996;
    /**
     * variable to represent hide siri view
     */
    public static final int STATUS_BAR_HIDE_SIRI_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 2997;
    /**
     * variable to represent call status context null
     */
    public static final int PHONE_FRAGMENT_CALL_STATUS_CONTEXT_NULL =
            PHONE_HMI_HEADER_ID_START + 2998;
    /**
     * variable to represent vr status context null
     */
    public static final int PHONE_FRAGMENT_VR_STATUS_CONTEXT_NULL =
            PHONE_HMI_HEADER_ID_START + 2999;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_DEFAULT =
            PHONE_HMI_HEADER_ID_START + 3000;
    public static final int MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_VIEW_ID =
            PHONE_HMI_HEADER_ID_START + 3001;
    public static final int KEYBOARD_DIALOG_FRAGMENT_AFTER_TEXT_CHNGD_KEY_PRESSED =
            PHONE_HMI_HEADER_ID_START + 3002;
    public static final int PHONE_CONTACT_LIST_FRAGMENT_TOWING_ASSIST_ENABLED =
            PHONE_HMI_HEADER_ID_START + 3003;
    public static final int PHONE_CONTACT_LIST_DEFAULT_ASSISTANCE_COUNT =
            PHONE_HMI_HEADER_ID_START + 3004;
    public static final int PHONE_SERVICE_INTERFACE_GET_AVAILABLE_CHARACTERS_FOR_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 3005;
    public static final int PHONE_SERVICE_INTERFACE_GET_AVAILABLE_CHARACTERS_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 3006;
    public static final int CONTACT_LIST_FRAGMENT_SET_CONTACT_LIST_POSITION_TO =
            PHONE_HMI_HEADER_ID_START + 3007;
    public static final int CONTACT_LIST_FRAGMENT_SET_RECENT_LIST_POSITION_TO =
            PHONE_HMI_HEADER_ID_START + 3008;
    public static final int CONTACT_LIST_FRAGMENT_ABC_JUMP_TO_STRING =
            PHONE_HMI_HEADER_ID_START + 3009;
    public static final int CONTACT_LIST_FRAGMENT_SET_CONTACT_TO_POSITION =
            PHONE_HMI_HEADER_ID_START + 3010;
    public static final int PHONE_SRV_INTERFACE_GET_AVAILABLE_CHARACTERS_SIZE =
            PHONE_HMI_HEADER_ID_START + 3011;
    public static final int ABC_JUMP_KEYBOARD_DIALOG_ON_DISMISS_CALLED =
            PHONE_HMI_HEADER_ID_START + 3012;
    public static final int ABC_JUMP_KEYBOARD_DIALOG_ON_PAUSE_CALLED =
            PHONE_HMI_HEADER_ID_START + 3013;
    public static final int PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_ON_RESUME_REGISTER_TUNE_KNOB_SCROLL =
            PHONE_HMI_HEADER_ID_START + 3015;
    public static final int PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_ON_PAUSE_REGISTER_TUNE_KNOB_SCROLL =
            PHONE_HMI_HEADER_ID_START + 3016;
    public static final int CONTACT_LIST_FRAGMENT_ON_INITIAL_SCROLL_IN_WIDGET_POSITION =
            PHONE_HMI_HEADER_ID_START + 3017;
    public static final int PHONE_FRAGMENT_CHECK_INTENT_SCREEN_ID =
            PHONE_HMI_HEADER_ID_START + 3021;
    public static final int CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_SINGLE_SUCESS_CONDITION =
            PHONE_HMI_HEADER_ID_START + 3023;
    public static final int CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_SINGLE_TEXT_VIEWS_NULL =
            PHONE_HMI_HEADER_ID_START + 3024;
    public static final int CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_CALL_SUCESS_CONDITION =
            PHONE_HMI_HEADER_ID_START + 3025;
    public static final int CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_CALL_TEXT_VIEWS_NULL =
            PHONE_HMI_HEADER_ID_START + 3026;
    public static final int CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_MULTI_CALL =
            PHONE_HMI_HEADER_ID_START + 3027;
    public static final int CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_SINGLE_CALL =
            PHONE_HMI_HEADER_ID_START + 3028;
    public static final int CALL_VIEW_HANDLER_UPDATE_TERMINATED_CALL_NOT_MULTICALL_SCREEN =
            PHONE_HMI_HEADER_ID_START + 3029;
    public static final int CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_SINGLE_CALL_CALL_DATA_NULL =
            PHONE_HMI_HEADER_ID_START + 3031;
    /**
     * variable to represent call status
     */
    public static final int CALL_VIEW_HANDLER_CALL_STATUS =
            PHONE_HMI_HEADER_ID_START + 3032;
    public static final int PHONE_HMI_PHN_UTIL_GET_DISP_NAME_FROM_REGION_PARAMS =
            PHONE_HMI_HEADER_ID_START + 3033;
    public static final int PHONE_HMI_PHN_UTIL_GET_DISP_NAME_FROM_REGION_NULL =
            PHONE_HMI_HEADER_ID_START + 3034;
    public static final int PH_CDM_DEVICE_DELETED =
            PHONE_HMI_HEADER_ID_START + 3036;
    /**
     * Variable to denote service un register exception while unbinding in phone service.
     */
    public static final int PHONE_HMI_SERVICE_UNBIND_EXCEPTION = PHONE_HMI_HEADER_ID_START + 3037;
    /**
     * Variable to denote service un register exception while unbinding in personal account service.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_SERVICE_UNBIND_EXCEPTION = PHONE_HMI_HEADER_ID_START + 3038;
    /**
     * Variable to denote service un register exception while unbinding in device service.
     */
    public static final int PHONE_DEVICE_SERVICE_UNBIND_EXCEPTION = PHONE_HMI_HEADER_ID_START + 3039;
    /**
     * Variable to denote service un register exception while unbinding in phone service.
     */
    public static final int PHONE_HMI_SERVICE_UNBIND_BIND_STATUS = PHONE_HMI_HEADER_ID_START + 3040;
    /**
     * Variable to denote service un register exception while unbinding in personal account service.
     */
    public static final int PHONE_PERSONAL_ACCOUNT_SERVICE_UNBIND_BIND_STATUS = PHONE_HMI_HEADER_ID_START + 3041;
    /**
     * Variable to denote service un register exception while unbinding in device service.
     */
    public static final int PHONE_DEVICE_SERVICE_UNBIND_BIND_STATUS = PHONE_HMI_HEADER_ID_START + 3042;
    public static final int DEVICE_DETAILS_IS_NOT_INTERMEDIATE_DEVICE_DATA_NULL =
            PHONE_HMI_HEADER_ID_START + 3044;
    public static final int PHONE_BOOK_UPDATE_PHONEBOOK_DATA_NULL =
            PHONE_HMI_HEADER_ID_START + 3045;
    public static final int PHONE_BOOK_UPDATE_PHONEBOOK_DEVICE_ID_NULL =
            PHONE_HMI_HEADER_ID_START + 3046;
    public static final int PHONE_BOOK_UPDATE_SHORTCUT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 3047;
    public static final int PHONE_CALL_END_POPUP_HANDLER_RECEIPT_NULL = PHONE_HMI_HEADER_ID_START
            + 3048;
    /**
     * Variable to denote call view handler keypad single call view null
     */
    public static final int CALL_VIEW_HANDLER_SET_KEYPAD_SINGLE_CALL_VIEW_DETAILS_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 3049;
    /**
     * Variable to denote call view handler update call duration misActive false or dialing
     */
    public static final int CALL_VIEW_HANDLER_UPDATE_CALL_DURATION_MISACTIVE_FALSE_OR_STATE_DIALING
            = PHONE_HMI_HEADER_ID_START + 3050;
    /**
     * Variable to denote call view handler hold button null
     */
    public static final int CALL_VIEW_HANDLER_CALL_STATE_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 3051;
    /**
     * Variable to denote call view handler dialing hold button null
     */
    public static final int CALL_VIEW_HANDLER_CALL_STATE_DIALING_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 3052;
    /**
     * Variable to denote call view handler end call button null
     */
    public static final int CALL_VIEW_HANDLER_ENABLE_ALL_KEYPADBUTTON_ENDCALLBUTTON_NULL
            = PHONE_HMI_HEADER_ID_START + 3053;
    /**
     * Variable to denote keypad base fragment null.
     */
    public static final int KEYPAD_BASE_FRAGMENT_UPDATE_CALL_DURATION_FRAGMENT_NULL_OR_GET_ACTIVE_STATUS_FALSE
            = PHONE_HMI_HEADER_ID_START + 3054;
    /**
     * Variable to denote keypad fragment is null.
     */
    public static final int KEYPAD_FRAGMENT_SET_KEYPAD_UI_COMPONENT_CURRENT_CALLS_NULL
            = PHONE_HMI_HEADER_ID_START + 3055;
    /**
     * Variable to denote current calls.
     */
    public static final int KEYPAD_FRAGMENT_SET_KEYPAD_UICOMPONENT_CURRENT_CALLS
            = PHONE_HMI_HEADER_ID_START + 3056;
    /**
     * Variable to denote keypad single call view
     */
    public static final int KEYPAD_FRAGMENT_DISPLAY_KEYPAD_SINGLE_CALL_VIEW
            = PHONE_HMI_HEADER_ID_START + 3057;
    /**
     * Variable to denote keypad multi call view
     */
    public static final int KEYPAD_FRAGMENT_DISPLAY_KEYPAD_MULTI_CALL_VIEW
            = PHONE_HMI_HEADER_ID_START + 3058;
    /**
     * Variable to denote keypad hold call view
     */
    public static final int KEYPAD_FRAGMENT_DISPLAY_KEYPAD_HOLD_CALL_VIEW
            = PHONE_HMI_HEADER_ID_START + 3059;
    /**
     * Variable to denote keypad default view
     */
    public static final int KEYPAD_FRAGMENT_DISPLAY_KEYPAD_DEFAULT_VIEW
            = PHONE_HMI_HEADER_ID_START + 3060;
    /**
     * Variable to denote keypad fragment update call screen
     */
    public static final int KEYPAD_FRAGMENT_UPDATE_CALL_SCREEN
            = PHONE_HMI_HEADER_ID_START + 3061;
    /**
     * Variable to denote keypad fragment update call screen call data list
     */
    public static final int KEYPAD_FRAGMENT_UPDATE_CALL_SCREEN_CALLDATALIST
            = PHONE_HMI_HEADER_ID_START + 3062;
    /**
     * Variable to denote keypad audio transfer device id.
     */
    public static final int CALL_VIEW_HANDLER_KEYPAD_SINGLE_CALL_AUDIO_TRANSFER_DEVICEID
            = PHONE_HMI_HEADER_ID_START + 3063;
    /**
     * Variable to denote keypad audio transfer state.
     */
    public static final int CALL_VIEW_HANDLER_KEYPAD_SINGLE_CALL_AUDIO_TRANSFER_STATE_KEYPADSTATE
            = PHONE_HMI_HEADER_ID_START + 3064;
    /**
     * Variable to denote keypad audio transfer connect state
     */
    public static final int CALL_VIEW_HANDLER_KEYPAD_TRANSFER_CONNECT_KEYPADSTATE
            = PHONE_HMI_HEADER_ID_START + 3065;
    /**
     * Variable to denote keypad audio transfer disconnect state
     */
    public static final int CALL_VIEW_HANDLER_KEYPAD_TRANSFER_DISCONNECT_KEYPADSTATE
            = PHONE_HMI_HEADER_ID_START + 3066;
    /**
     * Variable to denote keypad unhold call data null
     */
    public static final int CALL_VIEW_HANDLER_ACTION_UNHOLD_CALLDATA_NULL_OR_CALLDETAILPRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3067;
    /**
     * Variable to denote keypad call list values
     */
    public static final int KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_CALLLIST
            = PHONE_HMI_HEADER_ID_START + 3068;
    /**
     * Variable to denote update call screen call data
     */
    public static final int CALL_VIEW_HANDLER_UPDATECALL_SCREEN_CALLDATA
            = PHONE_HMI_HEADER_ID_START + 3069;
    public static final int CALL_VIEW_HANDLER_SET_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 3070;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_EMERGENCEY_NUMBERS_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3071;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_ADD_DEVICE_BUTTON_STATE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3072;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_ZERO_RECENT_LIST_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3073;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_ON_BT_DEVICE_CAPABILITIES_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3074;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_MISSED_CALL_COUNTER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3075;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_DND_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3076;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_DEVICE_DATA_DEVICEDATA_STATUS_OBSERVER_SIZE
            = PHONE_HMI_HEADER_ID_START + 3077;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3078;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_DESTROY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3079;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_RESUME_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3080;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_VIEW_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3081;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SET_SEFAULT_DETAILS_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3082;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SET_RECENT_FRAGMENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3083;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SEND_STATUS_TO_PHONE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3084;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ADD_DEFAULT_WIDGET_FRAGMENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3085;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ADD_RECENT_WIDGET_FRAGMENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3086;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_PAIRED_DEVICE_LIST_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3087;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_HFP_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3088;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_NEXT_ARROW_CLICKED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3089;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_LAUNCH_ACTIVITY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3090;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_DIAL_NUMBER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3091;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_CREATE_EXPLICIT_FROM_IMPLICIT_INTENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3092;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_CALL_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3093;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_UPDATE_CALL_DURATION_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3094;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3095;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_CALL_MUTE_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3096;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_REMOVE_MULTICALL_SCREEN_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3097;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SWITCH_TO_CALL_TAB_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3098;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_RESET_PHONE_TAB_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3099;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INCOMING_CALL_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3100;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_LOAD_SCREEN_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3101;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3102;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_DISPLAY_BACKGROUND_IMAGE_SINGLE_CALL_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3103;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_DISPLAY_BACKGROUND_IMAGE_MULTI_CALL_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3104;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_REMOVE_BACKGROUND_IMAGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3105;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_START_CALL_TIMER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3106;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SINGLE_CALL_TERMINATE_TIMER_CALL_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 3107;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SINGLE_CALL_TERMINATE_TIMER_GET_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 3108;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_START_MULTI_CALL_TERMINATE_TIMER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3109;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_MULTI_CALL_TERMINATE_DURATION_REMOVE_MULTI_CALL_TAB_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3110;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_GET_CALL_COUNT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3111;
    public static final int DEVICE_SERVICE_MEDIA_EVENT_LISTENER_NOTIFY_PROFILE_STATUS_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3112;
    public static final int DEVICE_SERVICE_MEDIA_EVENT_LISTENER_NOTIFY_PROFILE_STATUS_CHANGED_PROFIL_TYPE
            = PHONE_HMI_HEADER_ID_START + 3113;
    public static final int INCOMING_CALL_HANDLER_CONSTRUCTOR_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3114;
    public static final int INCOMING_CALL_HANDLER_CONSTRUCTOR_EXIT
            = PHONE_HMI_HEADER_ID_START + 3115;
    public static final int INCOMING_CALL_HANDLER_SHOW_POPUP_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3116;
    public static final int INCOMING_CALL_HANDLER_SET_REMOTE_VIEW_BUTTON_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3117;
    public static final int INCOMING_CALL_HANDLER_UPDATE_BTN_ACCEPT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3118;
    public static final int INCOMING_CALL_HANDLER_SET_INITIAL_ACCEPT_BTN_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3119;
    public static final int INCOMING_CALL_HANDLER_ON_SEEK_BAR_PROGRESS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3121;
    public static final int INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3122;
    public static final int INCOMING_CALL_HANDLER_GET_CONTACT_NAME_FROM_PHONE_DATA_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3123;
    public static final int INCOMING_CALL_HANDLER_GET_CALLER_IMAGE_FROM_PHONE_DATA_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3124;
    public static final int INCOMING_CALL_HANDLER_GET_CONTACT_ID_FROM_PHONE_DATA_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3125;
    public static final int INCOMING_CALL_HANDLER_NOTIFY_MORE_TAHN_ONE_CALL_AVAILABLE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3126;
    public static final int INCOMING_CALL_HANDLER_ACTION_CALL_ACCEPT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3127;
    public static final int INCOMING_CALL_HANDLER_ACTION_CALL_REJECT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3128;
    public static final int INCOMING_CALL_HANDLER_ACTION_CALL_TRANSFER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3129;
    public static final int CONTACT_INFO_FRAGMENT_CONSTRUCT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3130;
    public static final int CONTACT_INFO_FRAGMENT_ON_CREATE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3131;
    public static final int CONTACT_INFO_FRAGMENT_ON_CREATE_DIALOG_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3132;
    public static final int CONTACT_INFO_FRAGMENT_SET_WIDGET_ENTRY_ACTION_LISTENER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3133;
    public static final int CONTACT_INFO_FRAGMENT_NOTIFY_DATA_CHANGES_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3134;
    public static final int CONTACT_INFO_FRAGMENT_ON_CREATE_VIEW_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3135;
    public static final int CONTACT_INFO_FRAGMENT_ON_DESTROY_VIEW_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3136;
    public static final int CONTACT_INFO_FRAGMENT_SET_USER_VISIBLE_HINT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3137;
    public static final int CONTACT_INFO_FRAGMENT_ON_DESTROY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3138;
    public static final int CONTACT_INFO_FRAGMENT_ON_CLICK_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3139;
    public static final int CONTACT_INFO_FRAGMENT_ON_PBAP_STATE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3140;
    public static final int CONTACT_INFO_FRAGMENT_ON_RESUME_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3141;
    public static final int CONTACT_INFO_FRAGMENT_CALL_STATE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3142;
    public static final int CONTACT_INFO_FRAGMENT_CREATE_SHORTCUT_FOR_CONTACT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3143;
    public static final int CONTACT_INFO_FRAGMENT_CREATE_FAVOURITE_FOR_CONTACTS_PHONE_NUMBER
            = PHONE_HMI_HEADER_ID_START + 3144;
    public static final int CONTACT_INFO_FRAGMENT_ON_SCROLL_DONE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3145;
    public static final int CONTACT_INFO_FRAGMENT_ON_FAVOURITE_ITEM_CLICK_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3146;
    public static final int CONTACT_INFO_FRAGMENT_LOAD_CONTACT_INFO_SCREEN_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3147;
    public static final int CONTACT_INFO_FRAGMENT_INITIALIZE_SCROLL_BAR_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3148;
    public static final int CONTACT_INFO_FRAGMENT_CHECK_TOWING_ASSIST_ENABLED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3149;
    public static final int CONTACT_INFO_FRAGMENT_SET_ACTIVE_STATUS_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3150;
    public static final int CONTACT_INFO_FRAGMENT_GET_ITEM_POSITION_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3151;
    public static final int CONTACT_INFO_FRAGMENT_EXIT_PHONE_BOOK_INFO_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3152;
    public static final int CONTACT_INFO_FRAGMENT_EXIT_RECENT_INFO_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3153;
    public static final int CONTACT_INFO_FRAGMENT_UPDATE_FAVOURITE_RECENTS_DETAILS_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3154;
    public static final int CONTACT_INFO_FRAGMENT_UPDATE_FAVOURITE_CONTACT_DETAILS_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3155;
    public static final int CONTACT_INFO_FRAGMENT_SET_SCROLL_VISIBILITY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3156;
    public static final int CONTACT_INFO_FRAGMENT_CHECKLIST_SIZE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3157;
    public static final int CONTACT_INFO_FRAGMENT_LOAD_CONTACT_DATA_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3158;
    public static final int CONTACT_INFO_FRAGMENT_SET_CONTACT_IMAGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3159;
    public static final int CONTACT_INFO_FRAGMENT_PROCESS_DIAL_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3160;
    public static final int CONTACT_INFO_FRAGMENT_HANDLE_ON_RESUME_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3161;
    public static final int CONTACT_INFO_FRAGMENT_ON_RESUME_HANDLER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3163;
    public static final int CONTACT_INFO_FRAGMENT_HANDLE_MESSAGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3164;
    public static final int CONTACT_INFO_FRAGMENT_ON_ATTACH_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3165;
    public static final int CONTACT_INFO_FRAGMENT_ON_ATTACH_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3166;
    public static final int CONTACT_INFO_FRAGMENT_HANDLE_MESSAGE_UNHANDLED_TYPE
            = PHONE_HMI_HEADER_ID_START + 3167;
    public static final int CONTACT_INFO_FRAGMENT_TIMER_HANDLER_ON_RESUME_RUN_TRIGGERED_AFTER_RESUME_HANDLER_TIME_OUT
            = PHONE_HMI_HEADER_ID_START + 3168;
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_GET_MOVEMENT_FLAGS_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3169;
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_IS_LONG_PRESS_DRAG_ENABLED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3170;
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_CLEAR_VIEW_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3171;
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_ON_SELECTED_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3172;
    public static final int FAVOURITE_ITEM_MOVE_CALL_BACK_SET_FAVOURITE_CONTACTS_LIST_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3173;
    public static final int NO_PHONE_CONNECTED_FRAGMENT_ON_RESUME_SHOW_STATUS_SCREEN_IS_SET_TRUE
            = PHONE_HMI_HEADER_ID_START + 3174;
    public static final int RECENT_WIDGET_FRAGMENT_ON_CREATE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3179;
    public static final int RECENT_WIDGET_FRAGMENT_SET_RECENT_LIST_RECENT_COUNT
            = PHONE_HMI_HEADER_ID_START + 3180;
    public static final int RECENT_WIDGET_FRAGMENT_GET_RECENT_LIST_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3181;
    public static final int RECENT_WIDGET_FRAGMENT_GET_RECENT_LIST_COUNT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3182;
    public static final int RECENT_WIDGET_FRAGMENT_ON_PBAP_STATE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3183;
    public static final int RECENT_WIDGET_FRAGMENT_NOTIFY_RECENTS_LIST_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3184;
    public static final int RECENT_WIDGET_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3185;
    public static final int RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3186;
    public static final int RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_NUMBER
            = PHONE_HMI_HEADER_ID_START + 3187;
    public static final int RECENT_WIDGET_FRAGMENT_ON_ATTACH_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3188;
    public static final int RECENT_WIDGET_FRAGMENT_ON_ATTACH_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3190;
    public static final int RECENT_WIDGET_FRAGMENT_ON_ROOT_VIEW_UPDATE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3191;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_CREATE_VIEW_HOLDER_LIST_TYPE_AND_RECYCLER_VIEW_SIZE
            = PHONE_HMI_HEADER_ID_START + 3192;
    public static final int DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3193;
    public static final int DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_GET_POSITION
            = PHONE_HMI_HEADER_ID_START + 3194;
    public static final int DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_POSITION
            = PHONE_HMI_HEADER_ID_START + 3195;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_BIND_VIEW_HOLDER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3196;
    public static final int DND_SETTINGS_LIST_ADAPTER_GET_ITEM_COUNT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3197;
    public static final int DND_SETTINGS_LIST_ADAPTER_NOTIFY_DATA_CHANGES_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3198;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_PROFILE_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 3199;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_UNHANDLED_INDEX
            = PHONE_HMI_HEADER_ID_START + 3200;
    public static final int DND_SETTINGS_LIST_ADAPTER_CHECK_PROFILE_STATUS_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3201;
    public static final int DND_SETTINGS_LIST_ADAPTER_CHECK_PROFILE_STATUS_PROFILE_STAUS
            = PHONE_HMI_HEADER_ID_START + 3202;
    public static final int DND_SETTINGS_LIST_ADAPTER_SET_DND_MODE_PROPERTY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3203;
    public static final int DND_SETTINGS_LIST_ADAPTER_SET_AUTO_TEXT_REPLY_PROPERTY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3204;
    public static final int DND_SETTINGS_LIST_ADAPTER_SET_AUTO_REPLY_TYPE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3205;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_CONNECTION_CHANGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3206;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_DD_STATE_CHANGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3207;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_SELECTED_LIST_ITEM_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3208;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_DND_SETTING_LIST_CLICK_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3209;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_DND_SETTING_LIST_CLICK_UNHANDLED_INDEX
            = PHONE_HMI_HEADER_ID_START + 3210;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_CLICK_CUSTOM_AUTO_TEXT_REPLY_MESSAGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3211;
    public static final int DND_SETTINGS_LIST_ADAPTER_SET_JUDGEMENT_STATE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3212;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3213;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CHECKED_CHANGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3214;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3215;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_UNHANDLED_CLICK
            = PHONE_HMI_HEADER_ID_START + 3216;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_DND_LIST_ITEM_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3217;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_DND_LIST_ITEM_DEFAULT_CASE
            = PHONE_HMI_HEADER_ID_START + 3218;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_HANDLE_AR_MODE_WHEN_DD_STATE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3219;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_HANDLE_DND_MODE_WHEN_DD_STATE_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3220;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_DND_MODE_IS_CHECKED
            = PHONE_HMI_HEADER_ID_START + 3221;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_AUTO_TEXT_REPLY_IS_CHECKED
            = PHONE_HMI_HEADER_ID_START + 3222;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_AUTO_REPLY_TYPE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3223;
    public static final int DND_LIST_ADAPTER_ON_CLICK_AUTO_REPLY_MSG_TYPE_ENTRY_IS_PRESSED
            = PHONE_HMI_HEADER_ID_START + 3224;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_CUSTOM_AUTO_TEXT_REPLY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3225;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_CUSTOM_AUTO_REPLY_OPTN_CHANGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3226;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_UPDATE_AUTO_MESSAGE_TYPE_CHANGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3227;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_TOUCH_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3228;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_INVALIDATE_LIST_SCROLL_HIGHTLIGHT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3229;
    public static final int DND_SETTINGS_LIST_ADAPTER_GET_DND_SETTINGS_LIST_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3230;
    public static final int NOTIFICATION_CENTRE_MANAGER_GET_DISPLAY_TEXT_DISPLAY_DATA
            = PHONE_HMI_HEADER_ID_START + 3231;
    public static final int NOTIFICATION_CENTRE_MANAGER_GET_DISPLAY_TEXT_DISPLAY_NAME
            = PHONE_HMI_HEADER_ID_START + 3232;
    public static final int NOTIFICATION_CENTRE_MANAGER_CREATE_PENDING_INTENT
            = PHONE_HMI_HEADER_ID_START + 3233;
    public static final int NOTIFICATION_CENTRE_MANAGER_ON_DEVICE_DATA_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 3234;
    public static final int NOTIFICATION_CENTRE_MANAGER_ON_HFP_CONNECTION_STATUS_CHAGED
            = PHONE_HMI_HEADER_ID_START + 3235;
    public static final int DND_SETTINGS_LIST_ADAPTER_GET_ITEM_VIEW_TYPE_DND_SETTINGS_LIST_ISNULL
            = PHONE_HMI_HEADER_ID_START + 3236;
    public static final int PHONE_RECENT_WIDGET_ADDA_DEFAULT_WIDGET_FRAGMENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3238;
    public static final int PHONE_RECENT_WIDGET_ADD_RECENT_WIDGET_FRAGMENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3239;
    public static final int PHONE_RECENT_WIDGET_ON_CLICK_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3240;
    public static final int PHONE_RECENT_WIDGET_ON_PAIRED_DEVICE_LIST_DEVICE_DATA_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 3241;
    public static final int PHONE_RECENT_WIDGET_LAUNCH_ACCTIVITY_CONTEXT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3242;
    public static final int PHONE_RECENT_WIDGET_DIAL_NUMBER_DEVICE_OR_PROFILE_MAP_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3243;
    public static final int PHONE_RECENT_WIDGET_DIAL_NUMBER_DEVICE_DETAILS_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3244;
    public static final int PHONE_RECENT_WIDGET_LOAD_SCREEN_CALL_DATA_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3245;
    public static final int PHONE_RECENT_WIDGET_START_CALL_TERMINATE_TIMER_CALL_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3246;
    public static final int PHONE_RECENT_WIDGETSTART_CALL_TERMINATE_TIMER_CALL_DATA_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3247;
    public static final int PHONE_RECENT_WIDGET_START_MULTI_CALL_TERMINATE_TIMER_CALLDATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3248;
    public static final int PHONE_RECENT_WIDGET_START_MULTI_CALL_TERMINATE_TIMER_CALLDATA_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3249;
    public static final int PHONE_RECENT_WIDGET_REMOVE_CALL_TAB_CALL_DETAILS_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3250;
    public static final int PHONE_RECENT_WIDGET_REMOVE_MULTICALL_TAB_CALL_DETAILS_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3251;
    public static final int PHONE_RECENT_WIDGET_GET_CALL_COUNT_CALL_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3252;
    public static final int PHONE_RECENT_WIDGET_GET_CALL_COUNT_CALL_DATA_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3253;
    public static final int CONTACT_LIST_FRAGMENT_ON_CLICK_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3254;
    public static final int CONTACT_LIST_FRAGMENT_HANDLE_ABC_BUTTON_CLICK_SECTION_INDEX_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3255;
    public static final int CONTACT_LIST_FRAGMENT_HANDLE_ABC_BUTTON_CLICK_SECTION_INDEX_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3256;
    public static final int CONTACT_LIST_FRAGMENT_ON_PAGE_SELECTED_CONTACT_ADAPTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3258;
    public static final int CONTACT_LIST_FRAGMENT_ON_FAVOURITE_ITEM_CLICK_LIST_OR_FAVOURITE_OBJECT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3259;
    public static final int CONTACT_LIST_FRAGMENT_ON_FAVOURITE_CONTACTS_CHANGED_OR_MCONTACT_ADAPTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3260;
    public static final int CONTACT_LIST_FRAGMENT_ON_TEXT_CHANGE_TEXT_DATA_IS_NULL_OR_EMPTY
            = PHONE_HMI_HEADER_ID_START + 3261;
    public static final int CONTACT_LIST_FRAGMENT_SET_VIEW_SOUND_EFFECTS_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3262;
    public static final int CONTACT_LIST_FRAGMENT_SET_CONTACT_LIST_POSITION_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3264;
    public static final int CONTACT_LIST_FRAGMENT_GET_TOWING_ENABLED_STATUS_EMERGENCEY_NUMBER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3265;
    public static final int CONTACT_LIST_FRAGMENT_HANDLE_MESSAGE_INSTANCE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3266;
    public static final int CONTACT_INFO_FRAGMEMNT_SET_USER_VISIBILE_HINT_PHONEBOOK_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3267;
    public static final int CONTACT_INFO_FRAGMEMNT_ON_RESUME_WINDOW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3268;
    public static final int CONTACT_INFO_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3269;
    public static final int CONTACT_INFO_FRAGMEMNT_CALL_SATATUS_CHANGED_DEVICE_IS_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3270;
    public static final int CONTACT_INFO_FRAGMEMNT_CALL_STATUS_CHANGED_CALL_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3271;
    public static final int CONTACT_INFO_FRAGMEMNT_CREATE_SHORTCUT_FOR_CONTACT_CONTEXT_OR_ACTIVITY_OR_INTENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3272;
    public static final int CONTACT_INFO_FRAGMEMNT_HANDLE_MESSAGE_INSTANCE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3274;
    public static final int CONTACT_INFO_FRAGMEMNT_RUN_PHONE_BOOK_PRESENTER_OR_STATUS_BAR_MANAGER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3275;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_BIND_VIEW_HOLDER_DND_SETTING_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3276;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_SCREEN_FROM_DEVICE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3277;
    public static final int DND_SETTINGS_LIST_ADAPTER_CHECK_PROFILE_STATUS_M_DEVICE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3278;
    public static final int DND_SETTINGS_LIST_ADAPTER_SET_AUTO_REPLY_TYPE_DEVICE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3279;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_CONNECTION_CHANGE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3280;
    public static final int DND_SETTINGS_LIST_ADAPTER_DND_SETTING_LIST_CLICK_DND_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3281;
    public static final int DND_SETTINGS_LIST_ADAPTER_DND_SETTING_LIST_CLICK_DND_SETTING_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3282;
    public static final int DND_SETTINGS_LIST_ADAPTER_SETTING_LIST_HOLDER_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3283;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_CHECKED_CHANGE_INVALID_POSITION
            = PHONE_HMI_HEADER_ID_START + 3284;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_CLICK_DND_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3285;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_CLICK_DND_SETTINGS_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3286;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_TOUCH_SOUND_EFFECTS_NOT_ENABLEDL
            = PHONE_HMI_HEADER_ID_START + 3287;
    public static final int
            DND_SETTINGS_LIST_ADAPTER_INVALIDATE_LIST_SCROLL_HILIGHT_DND_LIST_ITEM_CLICK_LISTNER_NULL
            = PHONE_HMI_HEADER_ID_START + 3288;
    public static final int NOTIFI_CENTRE_MANAGER_CANCEL_NOTIFICATION_MANAGER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3289;
    public static final int NOTIFI_CENTRE_MANAGER_PROCESS_NOTIFICATION_INTENT_DISPLAY_NAME_NULL
            = PHONE_HMI_HEADER_ID_START + 3290;
    public static final int NOTIFI_CENTRE_MANAGER_PROCESS_NOTIFICATION_INTENT_BUNDLE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3291;
    public static final int NOTIFI_CENTRE_MANAGER_PROCESS_NOTIFICATION_INTENT_INTENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3292;
    public static final int NOTIFI_CENTRE_MANAGER_CHECK_MISSED_CALL_ON_DND_MODE_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3293;
    public static final int NOTIFI_CENTRE_MANAGER_NOTIFY_MISSED_CALL_COUNTER_CHANGED_CALLBACK_MODEL_NULL
            = PHONE_HMI_HEADER_ID_START + 3294;
    public static final int
            NOTIFI_CENTRE_MANAGER_REMOVE_DEVICE_FROM_NOTIFICATION_LIST_GET_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3295;
    public static final int NOTIFI_CENTRE_MANAGER_REMOVE_DEVICE_FROM_NOTIFICATION_LIST_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3296;
    public static final int NOTIFI_CENTRE_MANAGER_CREATE_NOTIFICATION_CHANNEL_MCONTEXT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3297;
    public static final int NOTIFI_CENTRE_MANAGER_SHOW_NOTIFICATION_TITLE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3298;
    public static final int NOTIFI_CENTRE_MANAGERN_NOTIFY_MISSED_CALL_NOTIFICATION_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3299;
    public static final int NOTIFI_CENTRE_MANAGER_CREATE_PENDING_INTENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3300;
    public static final int NOTIFI_CENTRE_MANAGER_ON_DEVICE_STATUS_CHANGED_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3301;
    public static final int NOTIFI_CENTRE_MANAGERON_DEVICE_DELETION_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3302;
    public static final int NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3303;
    public static final int INCOMING_CALL_HANDLER_SHOW_POPUP_BUDLE_NULL
            = PHONE_HMI_HEADER_ID_START + 3304;
    public static final int INCOMING_CALL_HANDLER_UPDATE_BTN_ACCEPT_MCONTEXT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3305;
    public static final int INCOMING_CALL_HANDLER_SET_INI_ACCEPT_BTN_CALL_HANGUP_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3306;
    public static final int INCOMING_CALL_HANDLER_SET_INI_ACCEPT_BTN_CALL_CALL_GREEN_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3307;
    public static final int INCOMING_CALL_HANDLER_UPDATE_BTN_SPEAKER_MCONTEXT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3308;
    public static final int INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_CALL_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3309;
    public static final int INCOMING_CALL_HANDLER_GET_CONTACT_NAME_FROM_PHONE_DATA_PN_NULL
            = PHONE_HMI_HEADER_ID_START + 3310;
    public static final int INCOMING_CALL_HANDLER_GET_CONTACT_NAME_FROM_PHONE_DATA_CONTACT_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3311;
    public static final int INCOMING_CALL_HANDLER_ON_RECIEVE_INTENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3312;
    public static final int INCOMING_CALL_HANDLER_ACTION_ACCEPT_INCOMINGCALL_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3313;
    public static final int INCOMING_CALL_HANDLER_ACTION_REJECT_INCOMINGCALL_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3314;
    public static final int INCOMING_CALL_HANDLER_ACTION_TRANSFER_INCOMINGCALL_CALL_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3315;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_STATUS_HASH_MAP_VALUE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3316;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_DEVICE_DELETE_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3317;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_EMERGENCY_NUMBERS_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3318;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_PAIRING_STATUS_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3319;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SS_PAIRING_STATUS_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3320;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_CALL_STATUS_CALL_DATA_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 3321;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_CALL_DURATION_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3322;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_DEVICE_DATA_STATUS_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3323;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_GOBAL_DND_STATUS_CHANGED_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3324;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_MULTIPHONE_SUPPORT_CHANGED_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3325;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_AUDIO_GATE_WAY_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3326;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_ACTIVE_PHONE_CHANGED_DEVICE_ID_NULL
            = PHONE_HMI_HEADER_ID_START + 3327;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_FAV_DEVICE_LIST_CHANGE_DEVICE_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3328;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SORTED_DEVICE_LIST_CHANGE_DEVICE_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3329;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_CONTACTS_LIST_CHANGED_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3330;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_RECENT_LIST_CHANGED_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3331;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_VOICE_REC_STATUS_CHANGED_VR_STATUS_NULL
            = PHONE_HMI_HEADER_ID_START + 3332;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_ADD_DEVICE_BTN_STATE_CHANGED_HASH_MAP_NULL
            = PHONE_HMI_HEADER_ID_START + 3333;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_PROFILE_CONNECTION_STATUS_CHANGED_OBSERVER_NULL
            = PHONE_HMI_HEADER_ID_START + 3334;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_PROFILE_CONNECTION_STATUS_CHANGED_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3335;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SUPPORTED_PROFILE_LIST_CHANGED_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3336;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_USB_DEVICE_ATTACHED_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3337;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_USB_DEVICE_DETTACHED_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3338;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_FAV_CONTACT_LIST_CHANGED_HASH_MAP_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3339;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_SEARCH_FINISHED_PHONE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3340;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_ON_BT_DEVICE_CAPABILITIES_DEVICE_ID_NULL
            = PHONE_HMI_HEADER_ID_START + 3341;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_ON_BT_DEVICE_CAPABILITIES_HASH_MAP_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3342;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_MISSED_CALL_COUNTER_CHANGED_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3343;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_DND_STATUS_CHANGED_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3344;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_MULTI_CALL_TERMINATION_TIMER_CALL_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 3345;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_FULL_SCREEN_MODE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3346;
    public static final int PHONE_HMI_NOTIFICATION_FROM_NUMBER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3348;
    public static final int NOTIFI_CENTRE_MANAGERON_DEVICE_DELETION_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3349;
    public static final int PHONE_HMI_NOTIFICATION_CANCEL_NOTIFICATION_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3350;
    public static final int PHONE_HMI_NOTIFY_MANGR_CREATE_NOTIFICATION_CHANNEL_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3351;
    public static final int CONTACT_LIST_FRAGMENT_M_LAST_SCROLLED_POSITION_MCONTACT_LIST_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 3352;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_DD_STATE_CHANGE_INDEX
            = PHONE_HMI_HEADER_ID_START + 3353;
    public static final int DND_SETTINGS_LIST_ADAPTER_UPDATE_DND_SETTINGS_ON_DD_STATE_CHANGE_DND_SETTINGS_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 3354;
    public static final int DND_SETTINGS_LIST_ADAPTER_DNDSLH_ON_CLICK_ITEM_INDEX
            = PHONE_HMI_HEADER_ID_START + 3355;
    public static final int CONTACT_INFO_FRAGMENT_RUN_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3356;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SET_WIDGET_HEADER_TEXT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 3357;
    public static final int NOTIFI_CENTRE_MANAGER_CHECK_MISSED_CALL_ON_DND_MODE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3358;
    public static final int NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_NOTIFICATION_ID
            = PHONE_HMI_HEADER_ID_START + 3359;
    public static final int NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3360;
    public static final int NOTIFI_CENTRE_MANAGER_DISPLAY_NOTIFICATION_MANANGER_DISPLAY_NAME
            = PHONE_HMI_HEADER_ID_START + 3361;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_CREATE_VIEW_HOLDER_DND_SETTING_LIST_NULL_AND_VIEW_TYPE
            = PHONE_HMI_HEADER_ID_START + 3362;
    public static final int CONTACT_LIST_FRAGMENT_RUN_AFTER_RESUME_HANDLER_TIME_OUT
            = PHONE_HMI_HEADER_ID_START + 3363;
    /**
     * Phone missed call  notification pending intent.
     */
    public static final int PHONE_HMI_NOTIF_CENTER_MANAGER_PENDING_INTENT_NULL
            = PHONE_HMI_HEADER_ID_START + 3364;
    public static final int DRIVER_DISTRACTION_POPUP_STATE_CHANGE_PARAM = PHONE_HMI_HEADER_ID_START + 3365;
    public static final int DRIVER_DISTRACTION_ON_RECEIVE = PHONE_HMI_HEADER_ID_START + 3366;
    public static final int PHONE_BASE_MODEL_PRESENTER_SET_POPUP_LIST_DETAILS = PHONE_HMI_HEADER_ID_START + 3367;
    public static final int PHONE_BASE_MODEL_PRESENTER_GET_POPUP_LIST_DETAILS = PHONE_HMI_HEADER_ID_START + 3368;
    /**
     * Phone Contact list adapter on contact emergency item click
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_EMERGENCY_ITEM_CLICK =
            PHONE_HMI_HEADER_ID_START + 3369;
    /**
     * Phone Contact list adapter on contact towing assistance item click
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_TOW_ITEM_CLICK =
            PHONE_HMI_HEADER_ID_START + 3370;
    /**
     * Phone Contact list adapter contact item click updated position.
     */
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_ITEM_CLICK_UPDATED_POSITION =
            PHONE_HMI_HEADER_ID_START + 3371;
    public static final int PHONE_MAIN_ACTIVITY_NEW_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 3372;
    public static final int PHONE_MAIN_ACTIVITY_NEW_INTENT_STATUS = PHONE_HMI_HEADER_ID_START + 3373;
    public static final int PHONE_BOOK_BASE_DISMISS_INFO_NULL = PHONE_HMI_HEADER_ID_START + 3374;
    public static final int PHONE_DDM_GET_CONNECTED_DEVICES_UPDATED_LIST_FINAL
            = PHONE_HMI_HEADER_ID_START + 3376;
    public static final int CONTACT_LIST_FRAGMENT_TIMER_HANDLE_ON_RESUME_CONTACTS_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 3377;
    public static final int RECENT_LIST_FRAGMENT_TIMER_HANDLE_ON_RESUME_RECENTS_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 3378;
    public static final int DEVICE_LIST_FRAGMENT_TIMER_HANDLE_ON_RESUME_DEVICES_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 3379;
    public static final int PH_DDM_ADD_SORTED_DEVICE_LIST = PHONE_HMI_HEADER_ID_START + 3380;
    public static final int PH_DDM_ADD_SORTED_UNSORTED_DEVICE_LIST = PHONE_HMI_HEADER_ID_START + 3381;
    public static final int DEVICE_SETTINGS_MODEL_IS_ANY_PROJECTION_ACTIVE = PHONE_HMI_HEADER_ID_START + 3382;
    public static final int DEVCE_SERVICE_INTERFACE_IS_PRJN_ACTIVE = PHONE_HMI_HEADER_ID_START + 3383;
    public static final int DLA_GET_PROFILE_VISIBILITY = PHONE_HMI_HEADER_ID_START + 3384;
    public static final int DLA_GET_PROFILE_TYPE = PHONE_HMI_HEADER_ID_START + 3385;
    public static final int DLA_GET_PROFILE_SUPPORTED_LIST = PHONE_HMI_HEADER_ID_START + 3386;
    public static final int DLA_GET_PROFILE_SUPPORTED_LIST_TO_STRING
            = PHONE_HMI_HEADER_ID_START + 3387;
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 3388;
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_LIST_DATA
            = PHONE_HMI_HEADER_ID_START + 3389;
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_DEVICE_DATA_PROFILE_STATUS
            = PHONE_HMI_HEADER_ID_START + 3390;
    public static final int DEVICE_DETAILS_MODEL_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 3391;
    public static final int PHONE_DEVICE_LIST_ADAPTER_SET_PAIRED_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 3392;
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_LIST_DATA_SET_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 3393;
    public static final int PHONE_DEVICE_LIST_ADAPTER_SET_VISIBILITY_PROFILE_LIST
            = PHONE_HMI_HEADER_ID_START + 3394;
    public static final int PH_ICM_TERMINATED_CALL_STATUS = PHONE_HMI_HEADER_ID_START + 3395;
    public static final int PH_ICM_VALID_CALL_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 3396;
    public static final int PHONE_BOOK_MODEL_UPDATE_SHORTCUT_SUCCESSFUL_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3397;
    public static final int PHONE_BOOK_MODEL_UPDATE_SHORTCUT_SUCCESSFUL_CONTACT
            = PHONE_HMI_HEADER_ID_START + 3398;
    public static final int PHONE_BROADCAST_RECEIVER_SHORTCUTS_DELETE_IDS
            = PHONE_HMI_HEADER_ID_START + 3399;
    public static final int KEYPAD_FRAGMENT_IS_SEARCH_NOT_POSSIBLE_CALL_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3400;
    public static final int SEARCH_POSSIBLE_STATUS = PHONE_HMI_HEADER_ID_START + 3401;
    /**
     * Phonebook fetch search result task status
     */
    public static final int PHONE_BOOK_FETCHED_SEARCH_RESULT_ON_POST_EXECUTE
            = PHONE_HMI_HEADER_ID_START + 3402;
    /**
     * Contact info pop up status.
     */
    public static final int PHONE_HMI_CONTACT_INFO_POP_UP_STATUS
            = PHONE_HMI_HEADER_ID_START + 3403;
    public static final int PHONE_BOOK_MODEL_SEARCH_CLOSE_BUTTON_CLICK_STATUS = PHONE_HMI_HEADER_ID_START + 3404;
    public static final int PBAP_HFP_CONNECTION_STATUS = PHONE_HMI_HEADER_ID_START + 3405;
    public static final int PB_FRAGMENT_PBAP_STATE_CHANGED_INVALID_CONNECTION_STATE = PHONE_HMI_HEADER_ID_START + 3406;
    /**
     * Variable to store notify download state in favorite widget
     */
    public static final int PHONE_FAVORITE_WIDGET_NOTIFY_DOWNLOAD_STATE = PHONE_HMI_HEADER_ID_START
            + 3407;
    /**
     * Variable to store notify download state in recent widget
     */
    public static final int PHONE_RECENT_WIDGET_NOTIFY_DOWNLOAD_STATE = PHONE_HMI_HEADER_ID_START
            + 3408;
    /**
     * Variable to store notify download state in phone service interface
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_PHONE_DOWNLOAD_STATUS = PHONE_HMI_HEADER_ID_START
            + 3409;
    /**
     * Variable to store download state in loading method of favorite widget
     */
    public static final int PHONE_FAVORITE_WIDGET_LOADING_DOWNLOAD_STATE = PHONE_HMI_HEADER_ID_START
            + 3410;
    /**
     * Variable to store download state in loading method of recent widget
     */
    public static final int PHONE_RECENT_WIDGET_LOADING_DOWNLOAD_STATE = PHONE_HMI_HEADER_ID_START
            + 3411;
    /**
     * Variable to store exception in PhoneServiceInterface getDownloadStatus
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_PHONE_DOWNLOAD_STATUS_EXCEPTION = PHONE_HMI_HEADER_ID_START
            + 3412;
    /**
     * Variable to store null reference in PhoneBookModel getDownloadStatus
     */
    public static final int PHONE_BOOK_MODEL_GET_PHONE_DOWNLOAD_STATUS_REFERENCE_NULL = PHONE_HMI_HEADER_ID_START
            + 3413;
    /**
     * Variable to store null reference in PhoneBookModel getDownloadStatus
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_PHONE_DOWNLOAD_STATUS_REFERENCE_NULL = PHONE_HMI_HEADER_ID_START
            + 3414;
    /**
     * Variable to store hide loading log in Favorite widget
     */
    public static final int PHONE_FAVORITE_WIDGET_HIDE_LOADING = PHONE_HMI_HEADER_ID_START
            + 3415;
    /**
     * Variable to store hide loading log in recent widget
     */
    public static final int PHONE_RECENT_WIDGET_HIDE_LOADING = PHONE_HMI_HEADER_ID_START
            + 3416;
    /**
     * Variable to store download state in loading method of favorite widget
     */
    public static final int PHONE_FAVORITE_WIDGET_LOADING_SHOWING_STATE = PHONE_HMI_HEADER_ID_START
            + 3417;
    /**
     * Variable to store download state in loading method of recent widget
     */
    public static final int PHONE_RECENT_WIDGET_LOADING_SHOWING_STATE = PHONE_HMI_HEADER_ID_START
            + 3418;
    public static final int PHONE_BOOK_MODEL_STATUS_LISTENER_NULL =
            PHONE_HMI_HEADER_ID_START + 3419;
    public static final int RESET_POPUP_CANCEL_ON_DISCONNECTION = PHONE_HMI_HEADER_ID_START + 3420;
    public static final int EDIT_EMGNCY_TOW_POPUP_CANCELLED_ON_DISCONNECTION =
            PHONE_HMI_HEADER_ID_START + 3421;
    public static final int PHONE_BOOK_PRESENTER_CONNECTION_LISTENER_ADDED =
            PHONE_HMI_HEADER_ID_START + 3422;
    public static final int PHONE_BOOK_PRESENTER_CONNECTION_LISTENER_REMOVED =
            PHONE_HMI_HEADER_ID_START + 3423;
    public static final int PHONE_BOOK_PRESENTER_CONNECTION_LISTENER_NULL =
            PHONE_HMI_HEADER_ID_START + 3424;
    public static final int ABC_JUMP_KEYBOARD_DIALOG_ON_DISMISS_CALLED_ON_DISCONNECTION =
            PHONE_HMI_HEADER_ID_START + 3425;
    public static final int EDIT_DIAL_PAD_DISMISSED_ON_DEVICE_DISCONNECTION =
            PHONE_HMI_HEADER_ID_START + 3426;
    public static final int SEARCH_KEYBOARD_DISMISSED_ON_DEVICE_DISCONNECTION =
            PHONE_HMI_HEADER_ID_START + 3427;
    public static final int ABC_JUMP_KEYBOARD_PHONE_BOOK_PRESENTER_NULL =
            PHONE_HMI_HEADER_ID_START + 3428;
    public static final int EDIT_EMGNCY_TOW_POPUP_DEVICE_ID_NULL = PHONE_HMI_HEADER_ID_START + 3429;
    public static final int RESET_TO_DEFAULT_POPUP_DEVICE_ID_NULL =
            PHONE_HMI_HEADER_ID_START + 3430;
    public static final int PB_MODEL_NOTIFY_CONTACTS_LIST_CHANGED_FETCH_TASK_NULL =
            PHONE_HMI_HEADER_ID_START + 3431;
    public static final int PB_MODEL_FETCH_CONTACTS_LIST_FETCH_TASK_NULL =
            PHONE_HMI_HEADER_ID_START + 3432;
    public static final int PH_CDCBF_GET_ACTIVE_STATUS =
            PHONE_HMI_HEADER_ID_START + 3433;
    public static final int PH_CDCBF_GET_CALL_ACTIVE_STATUS =
            PHONE_HMI_HEADER_ID_START + 3434;
    public static final int PH_CDCBF_GET_DEVICE_ACTIVE_STATUS =
            PHONE_HMI_HEADER_ID_START + 3435;
    public static final int PH_CDCBF_ON_PAGE_SELECTED =
            PHONE_HMI_HEADER_ID_START + 3436;
    public static final int PH_CDCBF_ON_PAGE_SELECTED_ACTIVE_STATUS_DEVICE =
            PHONE_HMI_HEADER_ID_START + 3437;
    public static final int PH_CDCBF_ON_PAGE_SELECTED_ACTIVE_STATUS_CALL =
            PHONE_HMI_HEADER_ID_START + 3438;
    public static final int PH_CDCBF_ON_PAGE_UNSELECTED =
            PHONE_HMI_HEADER_ID_START + 3439;
    public static final int PH_CDCBF_ON_PAGE_UNSELECTED_ACTIVE_STATUS_DEVICE =
            PHONE_HMI_HEADER_ID_START + 3440;
    public static final int PH_CDCBF_ON_PAGE_UNSELECTED_ACTIVE_STATUS_CALL =
            PHONE_HMI_HEADER_ID_START + 3441;
    public static final int PH_CDCBF_SET_ACTIVE_STATUS =
            PHONE_HMI_HEADER_ID_START + 3442;
    public static final int PH_CDCBF_ADD_DEVICE_DETAILS_FRAGMENT =
            PHONE_HMI_HEADER_ID_START + 3443;
    public static final int PH_CDCBF_ADD_CALL_DETAILS_FRAGMENT =
            PHONE_HMI_HEADER_ID_START + 3444;
    public static final int PH_CDCBF_GET_CURRENT_CALL_DETAILS =
            PHONE_HMI_HEADER_ID_START + 3445;
    public static final int PH_CDCBF_CALL_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 3446;
    public static final int PH_CDCBF_SET_ARGUMNTS =
            PHONE_HMI_HEADER_ID_START + 3447;
    public static final int PHONE_BROADCAST_DEVICE_SETTING_PRESENTER_NULL =
            PHONE_HMI_HEADER_ID_START + 3449;
    /**
     * Constant to represent history data clear status
     */
    public static final int HISTORICAL_DATA_CLEAR = PHONE_HMI_HEADER_ID_START
            + 3450;
    /**
     * Constant to represent onAppStop status
     */
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_ON_APP_STOP_STATUS = PHONE_HMI_HEADER_ID_START
            + 3451;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_ON_APP_STOP_STATUS_HASH_MAP_NULL
            = PHONE_HMI_HEADER_ID_START + 3452;
    public static final int HISTORICAL_DATA_ADDED = PHONE_HMI_HEADER_ID_START + 3453;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_ON_APP_STOP_STATUS = PHONE_HMI_HEADER_ID_START + 3454;
    /**
     * variable to represent buttonChangeOnDdState  invalid state
     */
    public static final int DEFAULT_WIDGET_FRAGMENT_BUTTON_CHANGE_ON_DD_INVALID_STATE
            = PHONE_HMI_HEADER_ID_START + 3455;
    /**
     * variable to represent buttonChangeOnDdState  state
     */
    public static final int DEFAULT_WIDGET_FRAGMENT_BUTTON_CHANGE_ON_DD_STATE
            = PHONE_HMI_HEADER_ID_START + 3457;
    /**
     * variable to represent ddStateChange  state
     */
    public static final int DEFAULT_WIDGET_FRAGMENT_DD_STATE
            = PHONE_HMI_HEADER_ID_START + 3458;
    public static final int DEFAULT_WIDGET_FRAGMENT_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 3459;
    public static final int DEVICE_DETAILS_PRESENTER_DEVICE_DETAILS_MODEL = PHONE_HMI_HEADER_ID_START + 3460;
    public static final int DND_SETTING_LIST_FRAGMENT_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3461;
    public static final int DND_SETTING_LIST_FRAGMENT_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3462;
    public static final int DEVICE_SETTING_LIST_FRAGMENT_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3463;
    public static final int DEVICE_SETTING_LIST_FRAGMENT_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3464;
    public static final int DND_SETTING_LIST_FRAGMENT_ON_VIEW_UPDATE
            = PHONE_HMI_HEADER_ID_START + 3466;
    public static final int DND_CUSTOM_MSG_FRAGMENT_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3467;
    public static final int DND_CUSTOM_MSG_FRAGMENT_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 3468;
    public static final int CONTACT_LIST_FRAGMENT_FRAGNENT_MANAGER_NULL
            = PHONE_HMI_HEADER_ID_START + 3469;
    public static final int PH_DLA_SET_FUNCTION_ICON_HFP_STATUS =
            PHONE_HMI_HEADER_ID_START + 3470;
    public static final int PH_DDM_GET_REPLACE_REQUESTED_ID =
            PHONE_HMI_HEADER_ID_START + 3471;
    public static final int PH_DDP_ON_PAIRING_SUCCESS_IS_SUPPORTING_PROFILE_RECEIVED
            = PHONE_HMI_HEADER_ID_START + 3472;
    public static final int DEVICE_DETAILS_PRESENTER_RUN_ENDLESS_PAIRING_TIME_OUT
            = PHONE_HMI_HEADER_ID_START + 3473;
    public static final int PH_DDP_DISPLAY_FORCE_DISCONNECT_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3483;
    public static final int PH_DDM_DISPLAY_FORCE_DISCONNECT_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3484;
    public static final int PH_CIF_EXIT_PHONEBOOK_INFO_ENTRY_WITHOUT_INTERACTION
            = PHONE_HMI_HEADER_ID_START + 3485;
    public static final int PH_CIF_EXIT_RECENT_INFO_ENTRY_WITHOUT_INTERACTION
            = PHONE_HMI_HEADER_ID_START + 3486;
    public static final int CALL_DETAILS_PRESENTER_STATUS_MANAGER_NULL_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 3487;
    public static final int CALL_DETAILS_PRESENTER_STATUS_MANAGER_NULL_ON_RESUME
            = PHONE_HMI_HEADER_ID_START + 3488;
    public static final int CALL_DETAILS_PRESENTER_STATUS_MANAGER_NULL_SET_VISIBLE_HINT
            = PHONE_HMI_HEADER_ID_START + 3489;
    public static final int RECENTS_BASE_PRESENTER_STATUS_MANAGER_NULL_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 3490;
    public static final int RECENTS_MODEL_PHONE_SERVICE_INTERFACE_NULL
            = PHONE_HMI_HEADER_ID_START + 3491;
    public static final int PHONE_INCOMING_CALL_INCOMING_CALL_ACCEPT_CHECK =
            PHONE_HMI_HEADER_ID_START + 3492;
    public static final int INCOMING_CALL_HANDLER_DISMISS_ALL_POPUPS_POPUPMANAGER_NULL =
            PHONE_HMI_HEADER_ID_START + 3494;
    public static final int INCOMING_CALL_HANDLER_DISMISS_ALL_POPUPS_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 3495;
    public static final int INCOMING_CALL_PRESENTER_NOTIFY_INCOMINGCALL_ACCEPT_INCOMINGCALLVIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 3496;
    public static final int PH_ICM_UPDATE_RINGTONE_MUTE
            = PHONE_HMI_HEADER_ID_START + 3497;
    public static final int PH_ICM_UPDATE_RINGTONE_MUTE_NULL
            = PHONE_HMI_HEADER_ID_START + 3498;
    public static final int PH_PBR_RINGTONE_MUTE_STATUS
            = PHONE_HMI_HEADER_ID_START + 3499;
    public static final int PH_PBR_RINGTONE_MUTE_STATUS_NULL
            = PHONE_HMI_HEADER_ID_START + 3500;
    public static final int PHONE_INCOMING_CALL_TRANSFER_AUDIO_STATE =
            PHONE_HMI_HEADER_ID_START + 3501;
    /**
     * variable to display audio state in action transfer phone
     */
    public static final int CALL_VIEW_HANDLER_ACTION_TRANSFER_PHONE_AUDIO_STATE =
            PHONE_HMI_HEADER_ID_START + 3502;
    /**
     * variable to display audio state in action multi call transfer phone
     */
    public static final int CALL_VIEW_HANDLER_ACTION_MULTICALL_TRANSFER_PHONE_AUDIO_STATE =
            PHONE_HMI_HEADER_ID_START + 3503;
    public static final int PHONE_BROADCAST_RECEIVER_SHORTCUTS_GRAYOUT_IDS
            = PHONE_HMI_HEADER_ID_START + 3504;
    public static final int PHONE_BROADCAST_RECEIVER_SHORTCUTS_GRAYOUT_IDS_NULL
            = PHONE_HMI_HEADER_ID_START + 3505;
    public static final int DECIDE_CONNECTIONTYPE_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3499;
    public static final int DELETE_DEVICE_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3500;
    public static final int DELETE_DEVICE_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3501;
    public static final int DEVICE_CONNECTION_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3502;
    public static final int DEVICE_DISCOVERY_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3503;
    public static final int DRIVER_DISTRACTION_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3504;
    public static final int FAVOURITE_CONFIRM_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3505;
    public static final int MAKE_PHONE_FAVOURITE_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3506;
    public static final int PAIRING_COMPLETE_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3507;
    public static final int PAIRING_FAILURE_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3508;
    public static final int PAIRING_PROGRESS_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3509;
    public static final int PH_PBDCH_DISMISS_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3510;
    public static final int PROJECTION_CONNECTION_ERROR_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3512;
    public static final int PU0047_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3513;
    public static final int REPLACE_CONNECTED_DEVICE_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3514;
    public static final int SSP_PAIRING_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3516;
    public static final int START_PROJECTION_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 3517;
    public static final int PHONE_BROADCAST_RECEIVER_PHONE_SCREEN_NOT_ACTIVE =
            PHONE_HMI_HEADER_ID_START + 3519;
    public static final int PHONE_MAIN_ACTIVITY_SCREEN_SHOW_STATUS
            = PHONE_HMI_HEADER_ID_START + 3520;
    public static final int POPUP_SERVICE_MODEL_CHK_FOR_OTHER_POPUP_STATUS
            = PHONE_HMI_HEADER_ID_START + 3521;
    public static final int PHONE_SERVICE_MODEL_CANCEL_PAIRING_POPUPS_CALLED
            = PHONE_HMI_HEADER_ID_START + 3522;
    public static final int PHONE_SERVICE_MODEL_CANCEL_ALL_POPUPS_CALLED
            = PHONE_HMI_HEADER_ID_START + 3523;
    public static final int PH_DDP_ON_PAIRING_STATUS_CHANGED_PAIRING_PROGRESS_STATUS
            = PHONE_HMI_HEADER_ID_START + 3524;
    public static final int POPUP_SERVICE_MODEL_POPUP_CHK_FOR_OTHER_POPUP_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 3525;
    public static final int POPUP_SERVICE_MODEL_POPUP_CHK_FOR_PAIRING_POPUP_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 3526;
    public static final int PSM_CHK_FOR_PAIRING_POPUP
            = PHONE_HMI_HEADER_ID_START + 3527;
    public static final int PSM_CHK_FOR_OTHER_POPUP
            = PHONE_HMI_HEADER_ID_START + 3528;
    public static final int PHONE_BOOK_PRESENTER_CONTACT_LIST_VIEW_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 3529;
    public static final int PHONE_BOOK_PRESENTER_CONTACT_NUMBER_LIST_ADAPTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3530;
    public static final int CONTACT_NUMBER_LIST_ADAPTER_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 3531;
    public static final int RECENT_LIST_FRAGMENT_DISPLAY_STATUS_NULL = PHONE_HMI_HEADER_ID_START
            + 3532;
    public static final int CONTACT_INFO_FRAGMENT_ON_PAUSE_ENTRY = PHONE_HMI_HEADER_ID_START + 3533;
    /**
     * variable to display Bitmap state for contact info
     */
    public static final int CONTACT_INFO_BITMAP_NULL = PHONE_HMI_HEADER_ID_START + 3534;
    /**
     * variable to display visibility of PhoneFavoriteWidget
     */
    public static final int PHONE_FAVORITE_WIDGET_USER_VISIBILITY = PHONE_HMI_HEADER_ID_START
            + 3535;
    /**
     * variable to display visibility of PhoneRecentWidget
     */
    public static final int PHONE_RECENT_WIDGET_USER_VISIBILITY = PHONE_HMI_HEADER_ID_START
            + 3536;
    public static final int PHONE_BOOK_FETCH_CONTACTS_DETAILS_TASK_CANCELLED
            = PHONE_HMI_HEADER_ID_START + 3537;
    public static final int PHONE_BOOK_FETCH_SEARCH_DETAILS_TASK_CANCELLED
            = PHONE_HMI_HEADER_ID_START + 3538;
    /**
     * variable to display visibility of PhoneFavoriteWidget
     */
    public static final int PHONE_FAVORITE_WIDGET_ON_RESUME_USER_VISIBILITY = PHONE_HMI_HEADER_ID_START
            + 3539;
    /**
     * variable to display visibility of PhoneRecentWidget
     */
    public static final int PHONE_RECENT_WIDGET_ON_RESUME_USER_VISIBILITY = PHONE_HMI_HEADER_ID_START
            + 3540;
    public static final int PH_DDP_ON_PROJECTION_STATUS_CHANGED_DEVICE_PAIRING_DEVICE
            = PHONE_HMI_HEADER_ID_START + 3541;
    public static final int PHONE_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_TYPE
            = PHONE_HMI_HEADER_ID_START + 3542;
    public static final int PHONE_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_STATE
            = PHONE_HMI_HEADER_ID_START + 3543;
    public static final int PHONE_FRAGMENT_STOP_PAIRING_STATUS_DRIVER_DISTRACTION_STATE
            = PHONE_HMI_HEADER_ID_START + 3544;
    public static final int PHONE_FRAGMENT_START_DISCOVERY_MODE_SCREEN_ID_AND_TAB_POSITION
            = PHONE_HMI_HEADER_ID_START + 3545;
    public static final int PHONE_FRAGMENT_START_DISCOVERY_MODE_DRIVER_DISTRACTION_CHANGED_STATE
            = PHONE_HMI_HEADER_ID_START + 3546;
    /**
     * Constants for device name in corresponding screens.
     */

    public static final int SECONDARY_CONNECTED_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3547;
    public static final int CALL_VIEW_HANDLER_DEVICE_INFO = PHONE_HMI_HEADER_ID_START + 3548;
    public static final int KEYPAD_FRAGMENT_CHECK_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3549;
    public static final int PHONE_HMI_UTILITIES_DISPLAY_DEVICE_NAME =
            PHONE_HMI_HEADER_ID_START + 3550;
    public static final int PAIRING_COMPLETE_POPUP_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3551;
    public static final int PREVIOUS_CONNECTION_LOST_POPUP_DEVICE_NAME =
            PHONE_HMI_HEADER_ID_START + 3552;
    public static final int REPLACE_CONNECTED_DEVICE_POPUP_DEVICE_NAME =
            PHONE_HMI_HEADER_ID_START + 3553;
    public static final int SHORTCUT_POPUP_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3554;
    public static final int DEVICE_SETTINGS_UPDATE_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3555;
    public static final int DND_SETTING_UPDATE_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3556;
    public static final int PRIMARY_CONNECTED_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3557;
    public static final int DELETE_DEVICE_POPUP_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3558;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_DEVICE_NAME = PHONE_HMI_HEADER_ID_START
            + 3559;
    public static final int INCOMING_CALL_HANDLER_POPUP_DEVICE_NAME = PHONE_HMI_HEADER_ID_START
            + 3560;
    public static final int MAKE_FAVORITE_POPUP_DEVICE_NAME = PHONE_HMI_HEADER_ID_START + 3561;
    /**
     * variable to represent null hashmap
     */
    public static final int DSEH_HASHMAP_NULL = PHONE_HMI_HEADER_ID_START
            + 3562;
    /**
     * variable to app stop status
     */
    public static final int DDM_APP_STOP_STATUS = PHONE_HMI_HEADER_ID_START
            + 3563;
    /**
     * variable to represent null ConnectionChangeListener
     */
    public static final int DDM_CONNECTION_LISTENER_NULL = PHONE_HMI_HEADER_ID_START
            + 3564;
    /**
     * variable to display Index out of bound in Recents List
     */
    public static final int PHONE_BOOK_MODEL_UPDATE_RECENT_DATA_INDEX_OUT = PHONE_HMI_HEADER_ID_START
            + 3565;
    /**
     * variable to display to Identify seven inch property
     */
    public static final int CONTACT_INFO_FRAGMEMNT_FOR_SEVEN_INCH
            = PHONE_HMI_HEADER_ID_START + 3567;
    /**
     * variable to display to Identify ten point two five inch property
     */
    public static final int CONTACT_INFO_FRAGMEMNT_FOR_TEN_POINT_TWO_FIVE
            = PHONE_HMI_HEADER_ID_START + 3568;
    /**
     * variable to represent null ScreenResolution
     */
    public static final int PHONE_BOOK_DOWNLOAD_COMPLETE_SCREEN_RESOLUTION_NULL = PHONE_HMI_HEADER_ID_START
            + 3569;
    /**
     * variable to display Null data in recent list
     */
    public static final int PHONE_BOOK_MODEL_UPDATE_RECENT_DATA_NULL = PHONE_HMI_HEADER_ID_START
            + 3570;
    /**
     * variable to represent cancel status.
     */
    public static final int PH_PPSM_CANCEL_STATUS
            = PHONE_HMI_HEADER_ID_START + 3571;
    /**
     * variable to represent get receipt cancel map.
     */
    public static final int PH_PPSM_GET_RECEIPT_CANCEL_MAP
            = PHONE_HMI_HEADER_ID_START + 3572;
    /**
     * variable to represent set receipt cancel map.
     */
    public static final int PH_PPSM_SET_RECEIPT_CANCEL_MAP
            = PHONE_HMI_HEADER_ID_START + 3573;
    /**
     * variable to represent pairing status.
     */
    public static final int REPLACE_CONNECTED_HANDLER_PAIRING_STATUS
            = PHONE_HMI_HEADER_ID_START + 3574;
    public static final int PHONE_FRAGMENT_ON_DISCONNECTED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3575;
    public static final int PHONE_FRAGMENT_ON_DISCONNECTED_NOT_IN_CALL_DEVICE
            = PHONE_HMI_HEADER_ID_START + 3576;
    public static final int PHONE_FRAGMENT_ON_DISCONNECTED_CALL_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3577;
    public static final int PHONE_FRAGMENT_ON_DISCONNECTED_CALL_LIST_EMPTY
            = PHONE_HMI_HEADER_ID_START + 3578;
    public static final int PHONE_FRAGMENT_ON_DISCONNECTED_KEYPAD_UPDATE
            = PHONE_HMI_HEADER_ID_START + 3579;
    /**
     * variable to represent device multi phone enabled status .
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_ON_CREATE_VIEW_MULTI_PHONE_STATUS
            = PHONE_HMI_HEADER_ID_START + 3580;
    /**
     * variable to represent no of connected devices.
     */
    public static final int PRIMARY_CONNECTED_FRAGMENT_ON_CREATE_VIEW_DEVICES_COUNT
            = PHONE_HMI_HEADER_ID_START + 3581;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_RESUME_START
            = PHONE_HMI_HEADER_ID_START + 3582;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_RESUME_END
            = PHONE_HMI_HEADER_ID_START + 3583;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_PAUSE_START
            = PHONE_HMI_HEADER_ID_START + 3584;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_PAUSE_END
            = PHONE_HMI_HEADER_ID_START + 3585;
    /**
     * variable to represent position.
     */
    public static final int PH_CLA_SEARCH_POSITION
            = PHONE_HMI_HEADER_ID_START + 3586;
    /**
     * variable to represent null object for ScreenResolution
     */
    public static final int PHONE_BOOK_DOWNLOAD_POPUP_SCREEN_RESOLUTION_NULL = PHONE_HMI_HEADER_ID_START
            + 3587;
    /**
     * variable to display represent null object for ScreenResolution
     */
    public static final int INCOMING_CALL_HANDLER_SCREEN_RESOLUTION_OBJECT_NULL
            = PHONE_HMI_HEADER_ID_START + 3588;
    public static final int PU0047_CALL_AUDIO_TRANSFER_AUDIO_CONNECT_STATUS
            = PHONE_HMI_HEADER_ID_START + 3590;
    public static final int PU0047_CALL_AUDIO_TRANSFER_STATE
            = PHONE_HMI_HEADER_ID_START + 3591;
    public static final int PU0047_CALL_AUDIO_TRANSFER_NULL_OBJECT_REFERENCE
            = PHONE_HMI_HEADER_ID_START + 3592;
    public static final int PHONE_BOOK_MODEL_PBAP_CHANGE_STATUS_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 3593;
    public static final int PHONE_BOOK_MODEL_PBAP_CHANGE_DEVICE_PROFILE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3594;
    public static final int PHONE_BOOK_MODEL_PBAP_CHANGE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3595;
    public static final int RECENTS_MODEL_PBAP_CHANGE_STATUS_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 3596;
    public static final int RECENTS_MODEL_PBAP_CHANGE_DEVICE_PROFILE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3597;
    public static final int RECENTS_MODEL_PBAP_CHANGE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3598;
    public static final int RECENTS_LIST_FRAGMENT_ON_CREATE_RECENTS_COUNT
            = PHONE_HMI_HEADER_ID_START + 3599;
    public static final int RECENTS_LIST_FRAGMENT_UPDATE_RECENTS_COUNT
            = PHONE_HMI_HEADER_ID_START + 3600;
    public static final int PHONE_CALL_DETAILS_MODEL_START_NEW_CALL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 3601;
    public static final int PHONE_CALL_DETAILS_MODEL_START_NEW_CALL_DEVICE
            = PHONE_HMI_HEADER_ID_START + 3602;
    public static final int PHONE_CALL_DETAILS_MODEL_START_NEW_CALL_NULL
            = PHONE_HMI_HEADER_ID_START + 3603;
    public static final int PHONE_TERMINATE_ALL_CALL
            = PHONE_HMI_HEADER_ID_START + 3604;
    public static final int PHONE_TERMINATE_ALL_CALL_SELECTED_NUMBER
            = PHONE_HMI_HEADER_ID_START + 3605;
    public static final int PHONE_TERMINATE_ALL_CALL_SELECTED_DEVICE
            = PHONE_HMI_HEADER_ID_START + 3606;
    public static final int PHONE_CALL_DETAILS_MODEL_TERMINATE_ALL_CALL_NULL
            = PHONE_HMI_HEADER_ID_START + 3607;
    public static final int PHONE_CALL_DETAILS_MODEL_TERMINATE_ALL_CALL_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3608;
    /**
     * variable to represent null fetchTask.
     */
    public static final int RECENTS_MODEL_FETCH_TASK_NULL
            = PHONE_HMI_HEADER_ID_START + 3609;
    public static final int PHONE_HMI_CREATE_SHORT_CUT_GET_WINDOW_NULL
            = PHONE_HMI_HEADER_ID_START + 3612;
    public static final int STATUS_BAR_MANAGER_GET_CALL_DATA_FOR_STATUS_FORMATTED_DURATION
            = PHONE_HMI_HEADER_ID_START + 3613;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLDATALIST
            = PHONE_HMI_HEADER_ID_START + 3614;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLID
            = PHONE_HMI_HEADER_ID_START + 3615;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLIDSTATUSMAP_CALLID
            = PHONE_HMI_HEADER_ID_START + 3616;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLIDLINKED_LIST_VALUES
            = PHONE_HMI_HEADER_ID_START + 3617;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLIDSTOTERMINATE
            = PHONE_HMI_HEADER_ID_START + 3618;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLIDLINKLISTNOTEMPTY
            = PHONE_HMI_HEADER_ID_START + 3619;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLDATA_TO_TERMINATE
            = PHONE_HMI_HEADER_ID_START + 3620;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLDAT_NULL
            = PHONE_HMI_HEADER_ID_START + 3621;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_START_NEW_CALL
            = PHONE_HMI_HEADER_ID_START + 3622;
    public static final int PHONE_CDM_END_CALL_AND_DIAL_CALLIDLINKEDLIST_NOT_NULL
            = PHONE_HMI_HEADER_ID_START + 3623;
    public static final int PHONE_TERMINATE_ALL_CALLS_DATA_FIRST_ADDED_TO_CALLID_LINKEDLIST
            = PHONE_HMI_HEADER_ID_START + 3624;
    public static final int PHONE_TERMINATE_ALL_CALLS_TERMINATE_CALL
            = PHONE_HMI_HEADER_ID_START + 3625;
    public static final int PHONE_CDM_END_CALL_CALLID_LINKEDLIST
            = PHONE_HMI_HEADER_ID_START + 3626;
    public static final int PH_DDM_GET_HFP_ENABLE_STATUS

            = PHONE_HMI_HEADER_ID_START + 3627;
    public static final int PH_PF_IS_DEVICE_ENABLED

            = PHONE_HMI_HEADER_ID_START + 3628;
    public static final int PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_IS_ANY_PROJECTION_ENABLED

            = PHONE_HMI_HEADER_ID_START + 3629;
    public static final int PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_IS_ANY_HFP_DEVICE_ENABLED

            = PHONE_HMI_HEADER_ID_START + 3630;
    public static final int PH_SBM_SWITCH_TO_CALL_TAB_IS_ANY_PROJECTION_ENABLED

            = PHONE_HMI_HEADER_ID_START + 3631;
    public static final int PH_SBM_SWITCH_TO_CALL_TAB_IS_ANY_HFP_DEVICE_ENABLED

            = PHONE_HMI_HEADER_ID_START + 3632;
    public static final int PH_SBM_IS_DEVICE_ENABLED
            = PHONE_HMI_HEADER_ID_START + 3633;
    public static final int PH_DSI_DISCOVERY_POPUP_STATUS_SERVICE_NULL
            = PHONE_HMI_HEADER_ID_START + 3634;
    public static final int PH_DSI_DISCOVERY_POPUP_STATUS
            = PHONE_HMI_HEADER_ID_START + 3635;
    public static final int PROFILE_CONNECTED_AVRCP_STATUS
            = PHONE_HMI_HEADER_ID_START + 3636;
    public static final int PHONE_AVRCP_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 3637;
    public static final int PH_DDP_ON_AVRCP_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 3638;
    public static final int PH_DDP_ON_AVRCP_STATUS_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 3639;
    public static final int DEVICE_LIST_FRAGMENT_ADAPTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3640;
    public static final int DEVICE_DETAILS_MODEL_PROFILE_DETAILS_OBJECT_NULL
            = PHONE_HMI_HEADER_ID_START + 3641;
    public static final int PHONE_BASE_AVRCP_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 3642;
    /**
     * variable to represent  A2DP status.
     */
    public static final int SET_MEDIA_ICON_STATUS
            = PHONE_HMI_HEADER_ID_START + 3643;
    /**
     * variable to display represent null object for ScreenResolution
     */
    public static final int DELETE_DEVICE_POPUP_SCREEN_RESOLUTION_OBJECT_NULL
            = PHONE_HMI_HEADER_ID_START + 3644;
    public static final int EDIT_NUMBER_DIALPAD_DIALOG_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3647;
    public static final int EDIT_NUMBER_DIALPAD_DIALOG_FRAGMEMNT_SCREEN_RESOLUTION_NULL
            = PHONE_HMI_HEADER_ID_START + 3648;
    /**
     * variable to display to identify ten point two five inch property
     */
    public static final int EDIT_NUMBER_DIALPAD_DIALOG_FRAGMEMNT_FOR_TEN_POINT_TWO_FIVE
            = PHONE_HMI_HEADER_ID_START + 3649;
    /**
     * variable to represent null object for getDialog
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_RESUME_GET_DIALOG_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3651;
    /**
     * variable to represent layout settings for 10.25"
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_FOR_TEN_POINT_TWO_FIVE
            = PHONE_HMI_HEADER_ID_START + 3652;
    public static final int INCOMING_CALL_HANDLER_ACTION_ACCEPT_CALLDATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3653;
    public static final int INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_INCOMINGCALLPRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3654;
    public static final int INCOMING_CALL_HANDLER_ACTION_MUTE_INCOMINGCALL_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3655;
    public static final int INCOMING_CALL_HANDLER_ACTION_REJECT_CALLDATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3656;
    public static final int INCOMING_CALL_HANDLER_ACTION_TRANSFER_INCOMINGCALL_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3657;
    public static final int INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_BTN_ACCEPT_INCOMINGCALLPRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3658;
    public static final int INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_INITIAL_ACCEPT_INCOMINGCALLPRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3659;
    /**
     * variable to represent contact id.
     */
    public static final int PH_CVH_CONTACT_ID
            = PHONE_HMI_HEADER_ID_START + 3660;
    /**
     * variable to represent Bitmap.
     */
    public static final int PH_SCF_BITMAP
            = PHONE_HMI_HEADER_ID_START + 3661;
    /**
     * variable to represent Bitmap.
     */
    public static final int PH_PU_BITMAP
            = PHONE_HMI_HEADER_ID_START + 3662;
    /**
     * variable to represent Active Bitmap.
     */
    public static final int PH_MCF_BITMAP_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 3663;
    /**
     * variable to represent Hold Bitmap.
     */
    public static final int PH_MCF_BITMAP_HOLD
            = PHONE_HMI_HEADER_ID_START + 3664;
    /**
     * variable to represent image.
     */
    public static final int PH_PMA_SINGLE_IMAGE
            = PHONE_HMI_HEADER_ID_START + 3665;
    /**
     * variable to represent image.
     */
    public static final int PH_PMA_MULTI_IMAGE
            = PHONE_HMI_HEADER_ID_START + 3666;
    /**
     * variable to represent no contact id.
     */
    public static final int PH_CVH_NO_CONTACT_ID
            = PHONE_HMI_HEADER_ID_START + 3667;
    /**
     * variable to represent cursor null.
     */
    public static final int PH_PU_CURSOR_NULL
            = PHONE_HMI_HEADER_ID_START + 3668;
    public static final int PH_CVH_DISABLE_TRANSFER_CALL_SCREEN_TYPE
            = PHONE_HMI_HEADER_ID_START + 3670;
    public static final int PH_CVH_DISABLE_TRANSFER_CALL_DATA
            = PHONE_HMI_HEADER_ID_START + 3671;
    public static final int PH_CVH_UPDATE_ACTIVE_CALL_INFO_TXT_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 3672;
    public static final int PH_CVH_UPDATE_ACTIVE_CALL_INFO_TXT_CONTACT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 3673;
    /**
     * variable to represent fragment manager null.
     */
    public static final int CONTACT_INFO_FRAGMEMNT_RUN_GET_FRAGMENT_MANAGER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3680;
    /**
     * Variables to get keyboard activities.
     */

    public static final int PH_SF_LOAD_KEYBOARD = PHONE_HMI_HEADER_ID_START
            + 3681;
    public static final int PH_SF_HIDE_KEYBOARD = PHONE_HMI_HEADER_ID_START
            + 3682;
    public static final int PH_SF_SUBMIT_CLICK = PHONE_HMI_HEADER_ID_START
            + 3683;
    public static final int PH_SF_DISMISS = PHONE_HMI_HEADER_ID_START
            + 3684;
    public static final int PH_SF_SEND_DATA = PHONE_HMI_HEADER_ID_START
            + 3685;
    public static final int PH_SF_CONNECT_SERVICE = PHONE_HMI_HEADER_ID_START
            + 3686;
    public static final int PH_DND_LOAD_KEYBOARD = PHONE_HMI_HEADER_ID_START
            + 3687;
    public static final int PH_DND_HIDE_KEYBOARD = PHONE_HMI_HEADER_ID_START
            + 3688;
    public static final int PH_DND_SUBMIT_CLICK = PHONE_HMI_HEADER_ID_START
            + 3689;
    public static final int PH_DND_DISMISS = PHONE_HMI_HEADER_ID_START
            + 3690;
    public static final int PH_ABC_LOAD_KEYBOARD = PHONE_HMI_HEADER_ID_START
            + 3691;
    public static final int PH_ABC_HIDE_KEYBOARD = PHONE_HMI_HEADER_ID_START
            + 3692;
    public static final int PH_ABC_DISMISS = PHONE_HMI_HEADER_ID_START
            + 3693;
    public static final int PH_ABC_SEND_DATA = PHONE_HMI_HEADER_ID_START
            + 3694;
    public static final int PH_ABC_CONNECT_SERVICE = PHONE_HMI_HEADER_ID_START
            + 3695;
    public static final int PH_DEVICE_DETAILS_FRAGEMENT_GET_FRAGMENT_MANAGER_NULL = PHONE_HMI_HEADER_ID_START
            + 3696;
    public static final int PH_DEVICE_DETAILS_FRAGEMENT_DDP = PHONE_HMI_HEADER_ID_START
            + 3698;
    public static final int PH_DEVICE_DETAILS_FRAGEMENT_DS_POP_UP_STATUS = PHONE_HMI_HEADER_ID_START
            + 3699;
    public static final int PH_DEVICE_DETAILS_PRESENTER_SETTINGS_POPUP_STATUS = PHONE_HMI_HEADER_ID_START
            + 3700;
    public static final int PH_PFP_ON_CREATE_VIEW = PHONE_HMI_HEADER_ID_START + 3701;
    public static final int PH_PFP_ON_DESTROY_VIEW = PHONE_HMI_HEADER_ID_START + 3702;
    public static final int PH_PFP_ON_DESTROY = PHONE_HMI_HEADER_ID_START + 3703;
    public static final int PH_PFP_LOAD_SECREEN = PHONE_HMI_HEADER_ID_START + 3704;
    public static final int PH_PFP_INIT_PAGER_FRAG_BIND_STATUS = PHONE_HMI_HEADER_ID_START + 3705;
    public static final int PH_PFP_ALREADY_LOADED = PHONE_HMI_HEADER_ID_START + 3706;
    public static final int PH_PFP_ON_RESUME = PHONE_HMI_HEADER_ID_START + 3707;
    public static final int PH_PFP_ON_PAUSE = PHONE_HMI_HEADER_ID_START + 3708;
    public static final int PH_PFP_SWITCH_TAB_PROFILE_CHANGE = PHONE_HMI_HEADER_ID_START + 3709;
    public static final int PH_PF_LOAD_DEVICE_TAB = PHONE_HMI_HEADER_ID_START + 3711;
    public static final int PH_PF_SET_ACTIVE_PHONE_MISSED_CALL_NOTIF = PHONE_HMI_HEADER_ID_START + 3712;
    public static final int PH_PF_UPDATE_LANG_CHANGES = PHONE_HMI_HEADER_ID_START + 3713;
    public static final int PH_PF_START_DISCOVERY_MODE = PHONE_HMI_HEADER_ID_START + 3714;
    public static final int PH_PF_CHANGE_SCREEN = PHONE_HMI_HEADER_ID_START + 3715;
    public static final int PH_PF_UPDATE_PREV_TAB = PHONE_HMI_HEADER_ID_START + 3716;
    public static final int PH_PF_LOAD_LAST_TAB = PHONE_HMI_HEADER_ID_START + 3717;
    public static final int PH_PF_CHECK_INTENT = PHONE_HMI_HEADER_ID_START + 3718;
    public static final int PH_PF_DEVICE_HFP_ENABLED = PHONE_HMI_HEADER_ID_START + 3719;
    public static final int PH_PF_DIALING_STATE = PHONE_HMI_HEADER_ID_START + 3720;
    public static final int PH_PF_DISCONNECTED = PHONE_HMI_HEADER_ID_START + 3722;
    public static final int PH_PFP_ON_BIND_SUCESS = PHONE_HMI_HEADER_ID_START + 3723;
    public static final int PH_PFP_ON_BIND_SUCESS_VIEW = PHONE_HMI_HEADER_ID_START + 3724;
    /**
     * variable to represent Phone1 button visiblity  status.
     */
    public static final int PHONE1_BUTTON_STATUS = PHONE_HMI_HEADER_ID_START + 3725;
    /**
     * variable to represent Phone2 button visiblity  status.
     */
    public static final int PHONE2_BUTTON_STATUS = PHONE_HMI_HEADER_ID_START + 3726;
    /**
     * Log id for screen resolution check
     */
    public static final int PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL
            = PHONE_HMI_HEADER_ID_START + 3728;
    public static final int PSCPH_CANCEL_POPUP
            = PHONE_HMI_HEADER_ID_START + 3941;
    public static final int PSCPH_SHOW_POPUP_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 3942;
    public static final int PSCPH_SHOW_POPUP
            = PHONE_HMI_HEADER_ID_START + 3943;
    public static final int DLA_CHECK_FOR_SWITCH_CONN_POPUP_HFP_CLICK
            = PHONE_HMI_HEADER_ID_START + 3944;
    public static final int DLA_SHOW_SWITCH_CONN_POPUP_INVALID_PROFILE
            = PHONE_HMI_HEADER_ID_START + 3945;
    public static final int DLA_SHOW_SWITCH_CONN_POPUP
            = PHONE_HMI_HEADER_ID_START + 3946;
    public static final int DLA_ON_PROJECTION_POPUP_OK_EVENT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 3947;
    public static final int DSP_CHANGE_PROFILE_ENABLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 3948;
    public static final int DSP_CHANGE_PROFILE_ENABLE_STATUS_DEVICE
            = PHONE_HMI_HEADER_ID_START + 3949;
    public static final int DLF_SHOW_POPUP_FOR_DISABLE_CHARGE_ONLY_MODE_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3950;
    public static final int DLF_ON_CLICK_PROJECTION_ICON_DEVICE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 3951;
    public static final int PDP_START_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 3952;
    public static final int PDP_STOP_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 3953;
    public static final int DEVICE_DETAILS_PRESENTER_PROJECTION_OK_EVENT_STATUS
            = PHONE_HMI_HEADER_ID_START + 3954;
    public static final int DLA_ON_CLICK_INVALID_POSITION
            = PHONE_HMI_HEADER_ID_START + 3955;
    public static final int DLA_ON_CLICK_LIST_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3956;
    public static final int DLA_ON_CLICK_UNHANDLED
            = PHONE_HMI_HEADER_ID_START + 3957;
    public static final int DLA_ON_CLICK_PAIRED_DEVICE_ITEM_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3958;
    public static final int DLA_ON_CLICK_PAIRED_DEVICE_ITEM_UNHANDLED
            = PHONE_HMI_HEADER_ID_START + 3959;
    public static final int DLA_ON_CLICK_PAIRED_DEVICE_ITEM_DEVICE
            = PHONE_HMI_HEADER_ID_START + 3960;
    public static final int DLA_ON_CLICK_PAIRED_DEVICE_ITEM
            = PHONE_HMI_HEADER_ID_START + 3961;
    public static final int DLF_CHECK_FOR_SWITCH_CONN_POPUP_LIST_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3962;
    public static final int DLF_CHECK_FOR_SWITCH_CONN_POPUP
            = PHONE_HMI_HEADER_ID_START + 3963;
    public static final int DLF_ON_CLICK_DEVICE_NAME
            = PHONE_HMI_HEADER_ID_START + 3964;
    public static final int DLF_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 3965;
    public static final int DLF_UPDATE_CONNECTION_STATUS_DEVICE_ITEM_DEVICE_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3966;
    public static final int DEVICE_LIST_PAIRED_PHONE_ITEM_COUNT
            = PHONE_HMI_HEADER_ID_START + 3967;
    public static final int PH_CDP_MIC_MUTE_CHECK_CALL_ID
            = PHONE_HMI_HEADER_ID_START + 3968;
    public static final int PH_CDP_MIC_MUTE_DISABLED
            = PHONE_HMI_HEADER_ID_START + 3969;
    public static final int DLA_ON_CLICK_INDEX
            = PHONE_HMI_HEADER_ID_START + 3970;
    public static final int DLA_ON_CLICK
            = PHONE_HMI_HEADER_ID_START + 3971;
    public static final int DEVICE_LIST_FRAGMENT_TIMER_HANDLE_ON_PAUSE_DEVICES_FRAGMENT_NULL =
            PHONE_HMI_HEADER_ID_START + 3972;
    public static final int RECENT_LIST_FRAGMENT_TIMER_HANDLE_ON_PAUSE_RECENTS_FRAGMENT_NULL =
            PHONE_HMI_HEADER_ID_START + 3973;
    public static final int CONTACT_LIST_FRAGMENT_TIMER_HANDLE_ON_PAUSE_CONTACTS_FRAGMENT_NULL =
            PHONE_HMI_HEADER_ID_START + 3974;
    public static final int INVALIDATE_CONTACT_LIST_INDEX = PHONE_HMI_HEADER_ID_START + 3975;
    public static final int INVALIDATE_DEVICE_LIST_INDEX = PHONE_HMI_HEADER_ID_START + 3976;
    public static final int INVALIDATE_DEVICE_SETTINGS_LIST_INDEX =
            PHONE_HMI_HEADER_ID_START + 3977;
    public static final int INVALIDATE_DND_SETTINGS_LIST_INDEX = PHONE_HMI_HEADER_ID_START + 3978;
    public static final int INVALIDATE_RECENTS_LIST_INDEX = PHONE_HMI_HEADER_ID_START + 3979;
    public static final int INVALIDATE_CONTACT_INFO_LIST_INDEX = PHONE_HMI_HEADER_ID_START + 3980;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_MISSED_CALL_NOTIFICATION_STATUS =
            PHONE_HMI_HEADER_ID_START + 3981;
    public static final int PH_PSEL_NOTIFY_MISSED_CALL_MESSAGE_STATUS = PHONE_HMI_HEADER_ID_START
            + 3982;
    public static final int PS_INTERFACE_GET_SYSTEMS_SETTINGS_TYPE = PHONE_HMI_HEADER_ID_START
            + 3983;
    public static final int PS_INTERFACE_GET_SYSTEMS_VALUE = PHONE_HMI_HEADER_ID_START
            + 3984;
    public static final int PHONE_HMI_NOTIFICATION_MANGER_MISSED_CALL_SETTINGS = PHONE_HMI_HEADER_ID_START
            + 3985;
    public static final int PH_SBM_NOTIFY_CONTACT_LIST_CHANGED_MCALLSTATUS
            = PHONE_HMI_HEADER_ID_START + 3986;
    public static final int PH_SBM_ISNOTIFIED_SAME_CALLDEVICEID
            = PHONE_HMI_HEADER_ID_START + 3987;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_ISNOTIFIEDID_SAMEASCALLID_CALLDETAILPRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 3988;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_ISNOTIFIEDID_SAMEASCALLID_ISCALLDEVICEID
            = PHONE_HMI_HEADER_ID_START + 3989;
    public static final int SINGLE_CALL_FRAGMENT_SWITCH_TO_UPDATE_ACTIVE_CALL_INFORMATION
            = PHONE_HMI_HEADER_ID_START + 3990;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_CALLCOUNT
            = PHONE_HMI_HEADER_ID_START + 3991;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_NOT_SINGLE_OR_MULTICALL
            = PHONE_HMI_HEADER_ID_START + 3992;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_DEVICEID_OR_CALLLIST_NULL
            = PHONE_HMI_HEADER_ID_START + 3993;
    public static final int PHONE_REC_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_CALLCOUNT
            = PHONE_HMI_HEADER_ID_START + 3994;
    public static final int PHONE_REC_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_CHANGED_NOT_SINGLE_OR_MULTICALL
            = PHONE_HMI_HEADER_ID_START + 3995;
    public static final int PHONE_REC_WIDGET_FRAGMENT_NOTIFY_CONTACT_LIST_DEVICEID_OR_CALLLIST_NULL
            = PHONE_HMI_HEADER_ID_START + 3996;
    public static final int PHONE_SSP_COMPLETE_STATUS_VALUE = PHONE_HMI_HEADER_ID_START
            + 3997;
    public static final int PHONE_DEVICE_PAIRING_FAILURE = PHONE_HMI_HEADER_ID_START
            + 3998;
    public static final int PHONE_DEVICE_PAIRED_DEVICE_DATA = PHONE_HMI_HEADER_ID_START
            + 3999;
    public static final int PHONE_SSP_CURRENT_STATE = PHONE_HMI_HEADER_ID_START
            + 4000;
    /**
     * variable to represent Screen resolution null.
     */
    public static final int CALL_VIEW_HANDLER_KEYPAD_MULTICAL_CONNECT_BUTTON_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4377;
    public static final int CALL_VIEW_HANDLER_ENABLE_MULTICAL_ALL_BUTTON_CALL_AREA_NULL
            = PHONE_HMI_HEADER_ID_START + 4379;
    public static final int CALL_VIEW_HANDLER_DISABLE_MULTICAL_ALL_BUTTON_CALL_AREA_NULL
            = PHONE_HMI_HEADER_ID_START + 4380;
    public static final int CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_CALL_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4382;
    public static final int CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_MULTI_CALL_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4383;
    public static final int KEYPAD_FRAGMENT_CREATE_VIEW_SCREEN_RESOLUTION_NULL
            = PHONE_HMI_HEADER_ID_START + 4385;
    public static final int KEYPAD_FRAGMENT_INIT_CALL_MUTE_TRANSFER_BUTTON_VIEW_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4386;
    public static final int KEYPAD_FRAGMENTS_CALL_MUTE_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4387;
    /**
     * variable to represent null object for getDialog
     */
    public static final int DEVICE_SETTINGS_FRAGMENT_ON_RESUME_GET_DIALOG_IS_NOT_NULL
            = PHONE_HMI_HEADER_ID_START + 4389;
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_DEV_DET_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 4390;
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_CALL_DET_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 4391;
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_IS_CALL_AVAILABLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 4392;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SET_DEFAULTS_CALL_AVAILABLE_STATUS = PHONE_HMI_HEADER_ID_START
            + 4393;
    public static final int FAVOURITE_WIDGET_FRAGMENT_FAV_CONTACTS_CHANGED_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 4394;
    public static final int FAVORITE_WIDGET_FRAGMENT_ACTIVE_PHONE_CHANGE_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 4395;
    public static final int FAVORITE_WIDGET_FRAGMENT_FAV_CONTACTS_CHANGE_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 4396;
    public static final int DDP_ON_SUPPORTED_PROFILE_LIST_CHANGED_TIMER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4397;
    public static final int PH_CVH_CARPLAY_CALL = PHONE_HMI_HEADER_ID_START
            + 4398;
    public static final int PH_CVH_INCOMING_CALL_COUNT = PHONE_HMI_HEADER_ID_START
            + 4399;
    public static final int PH_CVH_INCOMING_IN_SAME_DEVICE_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START
            + 4400;
    public static final int ICM_ON_PROJECTION_CONNECTION_STATUS_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 4401;
    public static final int ICM_ON_PROJECTION_CONNECTION_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 4402;
    public static final int DDH_SET_REMOTE_VIEW_TEXT_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 4403;
    public static final int DEVICE_DISCOVERY_HANDLER_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 4404;
    public static final int PS_PSM_BTSA_ONLYCHECK = PHONE_HMI_HEADER_ID_START
            + 4405;
    public static final int PS_PSM_BTSA_ONLYCHECK_STATUS = PHONE_HMI_HEADER_ID_START
            + 4406;
    public static final int PH_PBR_NOPHONE_CONNECTED_POPUP = PHONE_HMI_HEADER_ID_START
            + 4407;
    public static final int CONTACT_LIST_FRAGMENT_CONST_SEARCH_SET_ACTION_BAR_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4408;
    public static final int CONTACT_LIST_FRAGMENT_CONST_SEARCH_ON_ITEM_CLICK_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4409;
    public static final int CONTACT_LIST_FRAGMENT_ON_HEADER_CLICKED_CONTACT_ADAPTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4412;
    public static final int CONTACT_LIST_FRAGMENT_HANDLER_MESSAGE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4413;
    public static final int CONTACT_LIST_FRAGMENT_CONST_SEARCH_HANDLER_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4414;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_BUNDLE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4415;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_FRAGMENT_MANAGER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4416;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_ARGUMENTS_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4417;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_CONTACT_INFO_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4418;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_ON_FAV_ARGUMENTS_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4419;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_WIDGET_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4420;
    public static final int PHONE_BOOK_FRAGMENT_FOR_VARIENT_HANDLER_ARGUMENTS_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4421;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FOR_VARIENT_HANDLER_LIST_FRAG_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4422;
    public static final int PHONE_FRAGMENT_BASE_FRAG_VARIENT_ARGUMENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4423;
    public static final int PHONE_FRAGMENT_BASE_FRAG_ARGUMENT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4424;
    /**
     * variable to represent notifyContactsListDownloadComplete PbapProfileConnectionStatus
     */
    public static final int PHONE_BOOK_FRAGMENT_VARIENT_LIST_DOWNLOAD_COMPLETE_PROFILE_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 4426;
    /**
     * Log id for favorite contact list is null
     */
    public static final int PHONE_FAVORITE_CONTACT_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 4427;
    /**
     * Log id for favorite contact list view holder is null
     */
    public static final int PHONE_FAVORITE_CONTACT_LIST_VIEW_HOLDER_NULL
            = PHONE_HMI_HEADER_ID_START + 4428;
    /**
     * Log id for favorite contact item move callback is null
     */
    public static final int FAVORITE_CONTACT_ITEM_MOVE_CALLBACK_NULL
            = PHONE_HMI_HEADER_ID_START + 4429;
    /**
     * Log id for favorite contact IPhoneBookPresenter instance is null
     */
    public static final int PHONE_BOOK_PRESENTER_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 4430;
    /**
     * Log id for favorite contact IPhoneBookPresenter instance is null
     */
    public static final int PHONE_BOOK_PRESENTER_OR_FAVORITE_CONTACT_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4431;
    /**
     * Log id for favorite contact IPhoneBookPresenter instance is null
     */
    public static final int FAVORITE_CONTACTS_RECIEVED_MESSAGE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4432;
    /**
     * Log id for favorite contact adpter instance is null
     */
    public static final int FAVORITE_CONTACTS_ADAPTER_CONTEXT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4433;
    /**
     * Log id for favorite contact list is null
     */
    public static final int FAVORITE_CONTACT_ADPATER_SET_FAVORITE_CONTACT_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 4434;
    public static final int PHONE_BROADCAST_PROJECTION_ACTIVE = PHONE_HMI_HEADER_ID_START
            + 4435;
    public static final int CALL_VIEW_HANDLER_CALL_MSG_DISPLAY_PHONE_STATUS_NULL
            = PHONE_HMI_HEADER_ID_START + 4436;
    public static final int CALL_VIEW_HANDLER_VISIBILITY_SET_TRNS_STATUS_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4437;
    public static final int CALL_VIEW_HANDLER_UPDATE_TNS_BTN_TXT_SINGLE_TRNS_STATUS_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4438;
    public static final int CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_VIEWS_NULL
            = PHONE_HMI_HEADER_ID_START + 4439;
    public static final int PH_REPLACE_CONNECED_DEVICE_SET_USER_ACTION
            = PHONE_HMI_HEADER_ID_START + 4440;
    public static final int PH_RCDH_IS_USER_INTRACTED
            = PHONE_HMI_HEADER_ID_START + 4441;
    public static final int PH_DDP_DECIDE_CONNECTION_PROGRESS_IS_USER_INTERACTED
            = PHONE_HMI_HEADER_ID_START + 4442;
    public static final int PH_PAIRING_COMPLETE_HANDLER_SET_USER_ACTION
            = PHONE_HMI_HEADER_ID_START + 4443;
    public static final int PH_PAIRING_COMPLETE_HANDLER_IS_USER_INTRACTED
            = PHONE_HMI_HEADER_ID_START + 4444;
    public static final int PH_MAKE_FAV_HANDLER_SET_USER_ACTION
            = PHONE_HMI_HEADER_ID_START + 4445;
    public static final int PH_MAKE_FAV_HANDLER_IS_USER_INTRACTED
            = PHONE_HMI_HEADER_ID_START + 4446;
    public static final int PH_MPF_DECIDE_CONNECTION_PROGRESS_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 4447;
    public static final int PH_DCTH_DECIDE_CONNECTION_PROGRESS_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 4448;
    public static final int PH_DDP_SET_START_PROJECTION_POPUP_STATUS
            = PHONE_HMI_HEADER_ID_START + 4449;
    public static final int PH_DDP_GET_START_PROJECTION_POPUP_STATUS
            = PHONE_HMI_HEADER_ID_START + 4450;
    public static final int CALL_VIEW_HANDLER_UPDATE_ACTIVE_CALL_SCREEN_CALL_STATUS_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4451;
    /**
     * variable to display to Identify eight point four inch property
     */
    public static final int CONTACT_INFO_FRAGMEMNT_FOR_EIGHT_POINT_FOUR_INCH
            = PHONE_HMI_HEADER_ID_START + 4452;
    /**
     * log id for scroll fragment is null
     */
    public static final int CONTACT_INFO_FRAGMEMNT_SCROLL_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 4453;
    /**
     * log id for list pager fragment is null
     */
    public static final int CONTACT_INFO_FRAGMEMNT_LIST_PAGE_SCROLLER_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 4454;
    public static final int CREATE_SHORTCUT_ACTIVITY_ENTRY_TYPE_NULL
            = PHONE_HMI_HEADER_ID_START + 4455;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_HINT_TEXT_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4456;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_ABC_TEXT_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4457;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_ABC_PARENT_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 4458;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_SEARCH_RELATIVE_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 4459;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_UPDATE_CONTACT_LIST_ABC_PARENT_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 4460;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_HANDLE_ABC_BUTTON_VISIBILITY_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 4461;
    public static final int DEVICE_DETAILS_FRAGMENT_ADD_FRAGMENT_ISADDED_FALSE = PHONE_HMI_HEADER_ID_START
            + 4462;
    /**
     * variable to represent the recent list count.
     */

    public static final int DRIVER_DISTRACTION_ON_RECEIVE_RECEIPT_NUM
            = PHONE_HMI_HEADER_ID_START + 4463;
    public static final int DRIVER_DISTRACTION_ON_RECEIVE_UPDATED_RECEIPT_NUM
            = PHONE_HMI_HEADER_ID_START + 4464;
    public static final int PH_ABC_KEYCODE_ENTER

            = PHONE_HMI_HEADER_ID_START + 4465;
    public static final int PH_CONTACT_INFO_FRAGMENT_ON_CLOSE_BUTTON_CLICK
            = PHONE_HMI_HEADER_ID_START + 4466;
    public static final int PF_PROJECTION_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 4467;
    public static final int PH_DSM_SHOW_DEVICE_DELETION_POPUP_IS_LEAST_DEVICE
            = PHONE_HMI_HEADER_ID_START + 4468;
    public static final int PH_DSM_SHOW_DEVICE_DELETION_POPUP_DEVICEID
            = PHONE_HMI_HEADER_ID_START + 4469;
    public static final int PH_DSM_SHOW_DEVICE_DELETION_POPUP_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 4470;
    public static final int PH_DDPH_SET_LEAST_USED_DEVICE_IS_LEASE_DEVICE
            = PHONE_HMI_HEADER_ID_START + 4471;
    public static final int PH_DDPH_SET_LEAST_USED_DEVICE_DEVICE_NAME
            = PHONE_HMI_HEADER_ID_START + 4472;
    public static final int PH_DDPH_SET_REMOTE_VIEW_TEXT_IS_LEASET_DEVICE
            = PHONE_HMI_HEADER_ID_START + 4473;
    public static final int PH_DDPH_SET_REMOTE_VIEW_TEXT_DEVICE_NAME
            = PHONE_HMI_HEADER_ID_START + 4474;
    public static final int PH_DDPH_SET_REMOTE_VIEW_TEXT_MESSAGE
            = PHONE_HMI_HEADER_ID_START + 4475;
    public static final int POWER_MODE_POPUP_HANDLER_IS_ALREADY_SHOWN
            = PHONE_HMI_HEADER_ID_START + 4476;
    public static final int PHONE_BROADCAST_POWER_OFF_POPUP_ALREADY_SHOWN_OR_NULL
            = PHONE_HMI_HEADER_ID_START + 4477;
    public static final int POWER_MODE_POPUP_HANDLER_INSTANCE_ALREADY_INITIALIZED
            = PHONE_HMI_HEADER_ID_START + 4478;
    public static final int PH_PROJECTION_SWTCH_NOTIFICATION_SHOW_POPUP
            = PHONE_HMI_HEADER_ID_START + 4479;
    public static final int PROJECTION_SWITCH_NOTIFICATION_NULL
            = PHONE_HMI_HEADER_ID_START + 4480;
    public static final int PROJECTION_SWITCH_NOTIFICATION_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 4481;
    public static final int PROJECTION_SWITCH_NOTIFICATION_REMOTE_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 4482;
    public static final int PROJECTION_SWITCH_NOTIFICATION_ON_STATE_CHANGED
            = PHONE_HMI_HEADER_ID_START + 4483;
    public static final int PROJECTION_SWITCH_NOTIFICATION_ACTION
            = PHONE_HMI_HEADER_ID_START + 4484;
    public static final int PROJECTION_SWITCH_NOTIFICATION_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 4485;
    public static final int PROJECTION_SWITCH_NOTIFICATION_USER_INTERACTION
            = PHONE_HMI_HEADER_ID_START + 4487;
    public static final int PROJECTION_SWITCH_POPUP_SHOWN
            = PHONE_HMI_HEADER_ID_START + 4488;
    public static final int DEVICE_SERVICE_INTERFACE_SHOW_SWTCH_POPUP
            = PHONE_HMI_HEADER_ID_START + 4490;
    public static final int DEVICE_SERVICE_INTERFACE_SHOW_SWTCH_POPUP_NULL
            = PHONE_HMI_HEADER_ID_START + 4491;
    public static final int PROJECTION_SWITCH_NOTIFICATION_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 4492;
    public static final int PH_DSLA_UPDATE_PHONE_ENABLE_STATUS_IS_HFP_SUPPORT
            = PHONE_HMI_HEADER_ID_START + 4493;
    public static final int PH_DSLA_UPDATE_PHONE_ENABLE_STATUS_IS_HFP_ENABLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 4494;
    public static final int PH_DSLA_UPDATE_PHONE_ENABLE_STATUS_IS_CHECKED
            = PHONE_HMI_HEADER_ID_START + 4495;
    public static final int PH_DSLA_UPDATE_MEDIA_ENABLE_STATUS_IS_BTA_SUPPORT
            = PHONE_HMI_HEADER_ID_START + 4496;
    public static final int PH_DSLA_UPDATE_MEDIA_ENABLE_STATUS_IS_MEDIA_ENABLE
            = PHONE_HMI_HEADER_ID_START + 4497;
    public static final int PH_DSLA_UPDATE_MEDIA_ENABLE_STATUS_IS_CHECKED
            = PHONE_HMI_HEADER_ID_START + 4498;
    public static final int PH_DSLA_UPDATE_PROJECTION_ENABLE_STATUS_IS_PROJECTION_SUPPORT
            = PHONE_HMI_HEADER_ID_START + 4499;
    public static final int PH_DSLA_UPDATE_PROJECTION_ENABLE_STATUS_IS_PRJ_ENABLE
            = PHONE_HMI_HEADER_ID_START + 4500;
    public static final int PH_DSLA_UPDATE_PROJECTION_ENABLE_STATUS_IS_CHECKED
            = PHONE_HMI_HEADER_ID_START + 4501;
    public static final int PH_DSLA_UPDATE_COM_STATUS
            = PHONE_HMI_HEADER_ID_START + 4502;
    public static final int PH_DSLA_REFRESH_DEVICE_SETTING_SCREEN_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 4503;
    public static final int PH_DSLA_REFRESH_DEVICE_SETTING_SCREEN_DEVICE_ENABLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 4504;
    public static final int PH_PCMM_NOTIFY_DEVICE_DATA_STATUS_CHANGE
            = PHONE_HMI_HEADER_ID_START + 4505;
    public static final int PH_PU_CURSOR_CLOSED = PHONE_HMI_HEADER_ID_START + 4506;
    public static final int DEVICE_INQUIRY_FRAGMENT_CONSTRUCT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4508;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_CREATE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4509;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_CREATE_DIALOG_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4510;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_CREATE_VIEW_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4511;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_DESTROY_VIEW_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4512;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_DESTROY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4513;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_CLICK_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4514;
    public static final int DEVICE_INQUIRY_FRAGMEMNT_ON_RESUME_WINDOW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4515;
    public static final int DEVICE_INQUIRY_FRAGMEMNT_ON_RESUME_GET_DIALOG_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 4516;
    /**
     * variable to display to Identify seven inch property
     */
    public static final int DEVICE_INQUIRY_FRAGMEMNT_FOR_SEVEN_INCH
            = PHONE_HMI_HEADER_ID_START + 4517;
    /**
     * variable to display to Identify eight point four inch property
     */
    public static final int DEVICE_INQUIRY_FRAGMEMNT_FOR_EIGHT_POINT_FOUR_INCH
            = PHONE_HMI_HEADER_ID_START + 4518;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_PAUSE_ENTRY = PHONE_HMI_HEADER_ID_START + 4519;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_SCROLL_DONE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4520;
    public static final int DEVICE_INQUIRY_FRAGMENT_INITIALIZE_SCROLL_BAR_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4521;
    public static final int DEVICE_INQUIRY_FRAGMENT_SET_SCROLL_VISIBILITY_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4522;
    /**
     * log id for scroll fragment is null
     */
    public static final int DEVICE_INQUIRY_FRAGMEMNT_SCROLL_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 4523;
    /**
     * log id for list pager fragment is null
     */
    public static final int DEVICE_INQUIRY_FRAGMEMNT_LIST_PAGE_SCROLLER_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 4524;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_ATTACH_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 4525;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_ATTACH_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 4526;
    /**
     * Dnd settings profile connection status.
     */
    public static final int DEVICE_INQUIRY_LIST_FRAGMENT_ON_SCROLLED_POSITION =
            PHONE_HMI_HEADER_ID_START + 4527;
    /**
     * variable to display to Identify ten point two five inch property
     */
    public static final int DEVICE_INQUIRY_FRAGMEMNT_FOR_TEN_POINT_TWO_FIVE
            = PHONE_HMI_HEADER_ID_START + 4528;
    public static final int PHONE_CARPLAY_WIDGET_FRAGMENT_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 4529;
    public static final int PH_DSI_SHOW_PROJECTION_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4530;
    public static final int PHONE_FRAGMENT_ON_START_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 4531;
    public static final int PHONE_FRAGMENT_ON_STOP_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 4532;
    public static final int DEVICE_SERVICE_INTERFACE_IS_PRJN_SCREEN_SHOWN_NULL
            = PHONE_HMI_HEADER_ID_START + 4533;
    public static final int DEVICE_SERVICE_INTERFACE_IS_PRJN_SCREEN_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 4534;
    public static final int DEVICE_SERVICE_INTERFACE_SHOW_HIDE_PRJN_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4535;
    /**
     * variable to represent the phone fragment visibility
     */
    public static final int PHONE_FRAG_PRESENTER_SET_PHONE_MODULE_UP
            = PHONE_HMI_HEADER_ID_START + 4536;
    public static final int PSCVH_HOLDCALL_WIDGET_DOWN
            = PHONE_HMI_HEADER_ID_START + 4537;
    public static final int PSCVH_HOLDCALL_WIDGET_UP
            = PHONE_HMI_HEADER_ID_START + 4538;
    public static final int PSCVH_UNHOLDCALL_WIDGET_DOWN
            = PHONE_HMI_HEADER_ID_START + 4539;
    public static final int PSCVH_UNHOLDCALL_WIDGET_UP
            = PHONE_HMI_HEADER_ID_START + 4540;
    public static final int PSCVH_MUTECALL_WIDGET_DOWN
            = PHONE_HMI_HEADER_ID_START + 4541;
    public static final int PSCVH_MUTECALL_WIDGET_UP
            = PHONE_HMI_HEADER_ID_START + 4542;
    public static final int PSCVH_ENDCALL_WIDGET_DOWN
            = PHONE_HMI_HEADER_ID_START + 4543;
    public static final int PSCVH_ENDCALL_WIDGET_UP
            = PHONE_HMI_HEADER_ID_START + 4544;
    public static final int PHONE_SERVICE_INTERFACE_TERMINATE_CAR_PLAY_TOUCH_EVENT
            = PHONE_HMI_HEADER_ID_START + 4545;
    public static final int PHONE_SERVICE_INTERFACE_UNHOLD_CALL_NUMBER_CAR_PLAY
            = PHONE_HMI_HEADER_ID_START + 4546;
    public static final int PHONE_SERVICE_INTERFACE_UNHOLD_CALL_NUMBER_CAR_PLAY_TOUCH
            = PHONE_HMI_HEADER_ID_START + 4547;
    public static final int PHONE_SERVICE_INTERFACE_HOLD_CALL_NUMBER_CAR_PLAY
            = PHONE_HMI_HEADER_ID_START + 4548;
    public static final int PHONE_SERVICE_INTERFACE_HOLD_CALL_NUMBER_CAR_PLAY_TOUCH
            = PHONE_HMI_HEADER_ID_START + 4549;
    public static final int PHONE_SERVICE_INTERFACE_SET_MUTE_STATUS_CAR_PLAY_EVENT
            = PHONE_HMI_HEADER_ID_START + 4550;
    public static final int PH_PBM_GET_CONTACT_FROM_NUMBER_DEVICE
            = PHONE_HMI_HEADER_ID_START + 4551;
    public static final int PH_PBM_GET_CONTACT_FROM_NUMBER_DEVICEID_NUMBER_STRING
            = PHONE_HMI_HEADER_ID_START + 4552;
    public static final int PH_PBM_GET_CONTACT_FROM_NUMBER_DEVICE_LIST
            = PHONE_HMI_HEADER_ID_START + 4553;
    public static final int PH_PBM_GET_CONTACT_FROM_NUMBER_CONTAINS_IN_HASHMAP
            = PHONE_HMI_HEADER_ID_START + 4554;
    public static final int PH_PBM_GET_CONTACT_FROM_NUMBER_CONTAINS_IN_EMPTY_LIST
            = PHONE_HMI_HEADER_ID_START + 4555;
    public static final int PHONE_RECENT_WIDGET_LIST_ADAPTER_SET_RECENT_LIST_COUNT
            = PHONE_HMI_HEADER_ID_START + 4556;
    public static final int RECENT_WIDGET_FRAGMENT_ON_CREATE_RECENT_LIST
            = PHONE_HMI_HEADER_ID_START + 4557;
    public static final int PH_SBM_CHECK_VISIBILITY_STATUS_ISANY_PROJECTION_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 4558;
    public static final int PH_SBM_DISPLAY_STATUS_DETAILS_GET_IS_CAR_PLAY_CALL_FALSE
            = PHONE_HMI_HEADER_ID_START + 4559;
    public static final int PH_SBM_RESET_PHONE_TAB_HIDECALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 4560;
    public static final int PH_SBM_UPDATE_CALL_DURATION
            = PHONE_HMI_HEADER_ID_START + 4561;
    public static final int PH_SBM_UPDATE_CALL_DURATION_HIDECALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 4562;
    public static final int PH_SBM_DISPLAY_STATUS_DETAILS_MSTATUS_CALLDATA
            = PHONE_HMI_HEADER_ID_START + 4563;
    public static final int PH_SBM_DISPLAY_STATUS_DETAILS_MSIRISTATUS
            = PHONE_HMI_HEADER_ID_START + 4564;
    public static final int PH_SBM_DISPLAY_STATUS_DETAILS_HIDECALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 4565;
    public static final int PH_SBM_CHECK_VISIBILITY_STATUS_VISIBILITY
            = PHONE_HMI_HEADER_ID_START + 4566;
    public static final int PH_SBM_ON_PROJECTION_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 4567;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_PROJECTION_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4568;
    public static final int PHONE_FAVOURITE_WIDGET_FRAGMENT_ON_PROJECTION_STATUS_CHANGED_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4569;
    public static final int PHONE_CARPLAY_WIDGET_FRAGMENT_ON_CLICK_HANDLED
            = PHONE_HMI_HEADER_ID_START + 4570;
    public static final int PHONE_CARPLAY_WIDGET_FRAGMENT_SWITCH_TO_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 4571;
    public static final int PHONE_CARPLAY_WIDGET_FRAGMENT_PHONE_LAUNCHED
            = PHONE_HMI_HEADER_ID_START + 4572;
    public static final int PHONE_CARPLAY_WIDGET_FRAGMENT_INVOKE_PHONE
            = PHONE_HMI_HEADER_ID_START + 4573;
    public static final int CARPLAY_WIDGET_FRAGMENT_CREATE_EXPLICIT_FROM_IMPLICIT_INTENENT
            = PHONE_HMI_HEADER_ID_START + 4574;
    public static final int CARPLAY_WIDGET_FRAGMENT_RECEIPT_RECEIVERS_FOUND
            = PHONE_HMI_HEADER_ID_START + 4575;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ADD_CARPLAY_WIDGET_FRAGMENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4576;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_ADD_CARPLAY_WIDGET_FRAGMENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4577;
    public static final int PHONE_CARPLAY_WIDGET_FRAGMENT_SWITCH_PROJECTION_DEVICE_SETTINGS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 4580;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_ADD_CARPLAY_WIDGET_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 4581;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ADD_CARPLAY_WIDGET_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 4582;
    public static final int PHONE_HMI_PRIMARY_CONNECTED_TAB_MISSED_CALL_COUNT_TEXT
            = PHONE_HMI_HEADER_ID_START + 4585;
    public static final int PHONE_HMI_SECONADRY_CONNECTED_TAB_MISSED_CALL_COUNT_CHANGED
            = PHONE_HMI_HEADER_ID_START + 4586;
    public static final int PHONE_HMI_SECONDARY_CONNECTED_TAB_MISSED_CALL_COUNT_TEXT
            = PHONE_HMI_HEADER_ID_START + 4587;
    public static final int PH_ICP_GET_MUTE_BUTTON_HIDE_STATUS
            = PHONE_HMI_HEADER_ID_START + 4888;
    public static final int PH_ICP_SET_MUTE_BUTTON_HIDE_STATUS
            = PHONE_HMI_HEADER_ID_START + 4889;
    public static final int PH_NPCPH_DD_STATS = PHONE_HMI_HEADER_ID_START + 4890;
    public static final int CDM_IS_INCOMING_CALL_CALLDATA_LIST
            = PHONE_HMI_HEADER_ID_START + 4891;
    public static final int CDM_IS_INCOMING_CALL_CALLDATA_LIST_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 4892;
    public static final int CDM_IS_INCOMING_CALL_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 4893;
    public static final int PF_IS_INCOMING_CALL_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 4894;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_DEVICE_DELETION
            = PHONE_HMI_HEADER_ID_START + 4895;
    public static final int DEVICE_SERVICE_INTERFACE_PROJ_PROFILE = PHONE_HMI_HEADER_ID_START + 4896;
    public static final int ACTIVE_PROJ_PROFILE = PHONE_HMI_HEADER_ID_START + 4897;
    public static final int DEVICE_SERVICE_INTERFACE_ACTIVE_PROJ_PROFILE = PHONE_HMI_HEADER_ID_START + 4898;
    public static final int CALL_DETAILS_PRESENTER_SET_INCOMING_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 4899;
    public static final int CALL_DETAILS_PRESENTER_GET_INCOMING_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 4900;
    public static final int PH_SF_HIDE_KEYBOARD_CALLED = PHONE_HMI_HEADER_ID_START + 4901;
    public static final int PH_SF_HIDE_KEYBOARD_ELSE = PHONE_HMI_HEADER_ID_START
            + 4902;
    public static final int PH_SF_ON_KEYBOARD_PAUSE = PHONE_HMI_HEADER_ID_START
            + 4903;
    public static final int SET_INCOMING_CALL_OPEN_MPHONESERVICE_NULL = PHONE_HMI_HEADER_ID_START
            + 4904;
    public static final int PHONE_BROADCAST_USB_DETACHED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 4905;
    public static final int PHONE_BROADCAST_USB_DETACHED_PROFILE
            = PHONE_HMI_HEADER_ID_START + 4906;
    public static final int DEVICE_SETTINGS_MODEL_SET_PROJECTION_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 4907;
    public static final int DEVICE_SETTINGS_MODEL_SET_PROJECTION_PROFILE
            = PHONE_HMI_HEADER_ID_START + 4908;
    public static final int PHONE_CLOSE_INCMNG_CALL_POPUP_RECEIPT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 4909;
    public static final int POPUP_SERVICE_MODEL_POPUP_CHK_FOR_PAIRING_POPUP
            = PHONE_HMI_HEADER_ID_START + 4911;
    public static final int PSM_CHK_AND_CLOSE_ALL_PAIRING_POPUPS
            = PHONE_HMI_HEADER_ID_START + 4912;
    public static final int POPUP_SERVICE_MODEL_POPUP_CHK_AND_CLOSE_ALL_PAIRING_POPUPS_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 4913;
    public static final int PSM_CHK_AND_CLOSE_ALL_PAIRING_POPUPS_NO_POPUP
            = PHONE_HMI_HEADER_ID_START + 4914;
    public static final int SINGLE_CALL_WIDGET_FRAGMENT_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 4915;
    public static final int MULTI_CALL_WIDGET_FRAGMENT_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 4916;
    public static final int DEVICE_LIST_FRAGMENT_PROJECTION_OK_EVENT_STATUS
            = PHONE_HMI_HEADER_ID_START + 4917;
    public static final int DEVICE_LIST_FRAGMENT_PROJECTION_OK_EVENT_INVALID_CASE
            = PHONE_HMI_HEADER_ID_START + 4918;
    public static final int DDF_ACTIVE_PROFILE
            = PHONE_HMI_HEADER_ID_START + 4919;
    public static final int DLA_ACTIVE_PROFILE
            = PHONE_HMI_HEADER_ID_START + 4920;
    public static final int CALL_VIEW_HANDLER_UP_FAV_CONTACT_IS_FAV
            = PHONE_HMI_HEADER_ID_START + 4921;
    public static final int CALL_VIEW_HANDLER_UP_FAV_CONTACT_FAV_CNTCTS_SIZE
            = PHONE_HMI_HEADER_ID_START + 4922;
    public static final int CALL_VIEW_HANDLER_UP_FAV_CONTACT_FAV_CNTCTS_NULL
            = PHONE_HMI_HEADER_ID_START + 4923;
    public static final int CALL_VIEW_HANDLER_UP_FAV_CONTACT_IS_DUPLICATE
            = PHONE_HMI_HEADER_ID_START + 4924;
    public static final int CALL_VIEW_HANDLER_UP_FAV_CONTACT_ADD_FAV_STATUS
            = PHONE_HMI_HEADER_ID_START + 4925;
    public static final int PHONE_MENU_BAR_ALL_CONNECTED_DEVICE_DND_STATUS
            = PHONE_HMI_HEADER_ID_START + 4927;
    public static final int PHONE_MENU_BAR_ALL_CONNECTED_DEVICE_DND_STATUS_MAP_VALUES
            = PHONE_HMI_HEADER_ID_START + 4928;
    public static final int PHONE_MENU_BAR_ON_DEVICE_DATA_STATUS_CHANGED_GET_DND_STATUS
            = PHONE_HMI_HEADER_ID_START + 4929;
    public static final int PHONE_MENU_BAR_ON_HFP_CONNECTION_STATUS_CHANGED_HFP_STATUS
            = PHONE_HMI_HEADER_ID_START + 4930;
    public static final int PHONE_MENU_BAR_SUPPORT_HFP_CONNECTION_STATUS_CHANGED_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 4933;
    public static final int DEVICE_DETAILS_PRESENTER_ON_HFP_STATUS_CHANGE_CONNECTION_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 4934;
    public static final int DEVICE_DETAILS_PRESENTER_ON_DD_STATUS_CHANGE_CONNECTION_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 4935;
    public static final int DND_CUSTOM_MSG_FRAGMENT_CUSTOM_TEXT
            = PHONE_HMI_HEADER_ID_START + 4936;
    public static final int PHONE_DND_SETTINGS_LIST_FRAGMENT_CUSTOM_MESSAGE
            = PHONE_HMI_HEADER_ID_START + 4937;
    public static final int PH_DND_SUBMIT_CLICK_DEFAULT_MSG = PHONE_HMI_HEADER_ID_START
            + 4938;
    public static final int PH_DND_SUBMIT_CLICK_CUSTOM_MSG = PHONE_HMI_HEADER_ID_START
            + 4939;
    public static final int PH_DND_ON_VIEW_DND_CUSTOM_MSG = PHONE_HMI_HEADER_ID_START
            + 4940;
    public static final int PH_DND_ON_VIEW_DND_MSG_OPTION = PHONE_HMI_HEADER_ID_START
            + 4941;
    public static final int PHONE_CONTACT_DEVICE_LIST_ADAPTER_PROFILE_STATUS
            = PHONE_HMI_HEADER_ID_START + 4943;
    public static final int PH_DDM_PROJECTION_CONNECTION_STATUS_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 4944;
    public static final int PH_DDM_PROJECTION_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 4945;
    public static final int PH_DDM_PROJECTION_CONNECTION_STATUS_IS_HFP_ENABLE
            = PHONE_HMI_HEADER_ID_START + 4946;
    public static final int PH_DDM_PROJECTION_CONNECTION_STATUS_IS_HFP_CONNECTED
            = PHONE_HMI_HEADER_ID_START + 4947;
    public static final int PH_DDM_NOTIFY_CALL_STATUS_FORCE
            = PHONE_HMI_HEADER_ID_START + 4948;
    public static final int PH_DDM_CHECK_INCOMING_CALL_IS_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 4950;
    public static final int PH_DDM_CALL_STATE_MANAGER_CALL_COUNT
            = PHONE_HMI_HEADER_ID_START + 4951;
    public static final int PH_DDM_CALL_STATE_MANAGER_CALL_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 4952;
    public static final int CONTACT_INFO_FRAGMENT_MAKE_A_CALL_SHORTCUT_ICON_IS_NULL = PHONE_HMI_HEADER_ID_START
            + 4954;
    public static final int DEVICE_SETTINGS_MODEL_IS_PROJECTION_SCREEN_SHOWN
            = PHONE_HMI_HEADER_ID_START + 4956;
    public static final int DEVICE_SETTINGS_MODEL_SHOW_HIDE_PROJECTION_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4957;
    public static final int PHONE_POWER_MODE_POPUP_HANDLER_CALL_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 4958;
    public static final int PWR_MODE_POPUP_HANDLER_SHOW_POPUP_HIDE_PROJ_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4959;
    public static final int PWR_MODE_POPUP_HANDLER_SHOW_POPUP_NOT_PROJ_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4960;
    public static final int POWER_MODE_POPUP_HANDLER_NO_ACTIVE_CALL_CLOSE_POPUP
            = PHONE_HMI_HEADER_ID_START + 4961;
    public static final int POWER_MODE_POPUP_HANDLER_CALL_STATUS_CALLDATALIST_EMPTY
            = PHONE_HMI_HEADER_ID_START + 4962;
    public static final int POWER_MODE_POPUP_HANDLER_ON_CANCEL_SWITCH_TO_PROJ_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4963;
    public static final int POWER_MODE_POPUP_HANDLER_ON_CANCEL_NOT_PROJ_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4964;
    public static final int DEVICE_SETTINGS_MODEL_SHOW_OR_HIDE_PROJ_SCREEN
            = PHONE_HMI_HEADER_ID_START + 4965;
    public static final int CONNECTED_DEVICE_DETAILS_ISADDED_FALSE
            = PHONE_HMI_HEADER_ID_START + 4966;
    public static final int DSM_IS_ANY_PROJECTION_ACTIVE_FOR_MENU_BAR_STATUS = PHONE_HMI_HEADER_ID_START
            + 4967;
    public static final int DSM_IS_ANY_PROJECTION_ACTIVE_FOR_MENU_BAR = PHONE_HMI_HEADER_ID_START
            + 4968;
    public static final int CONTACT_LIST_FRAGMENT_HANDLE_ABC_BUTTON_ICLICKED = PHONE_HMI_HEADER_ID_START
            + 4969;
    public static final int RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 4970;
    public static final int RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_RECENT_LIST_COUNT
            = PHONE_HMI_HEADER_ID_START + 4971;
    public static final int RECENT_WIDGET_FRAGMENT_ON_RECENT_WIDGET_ITEM_CLICK_DIALNUMBER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 4972;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_INVALID_DISPLAY_STATUS
            = PHONE_HMI_HEADER_ID_START + 4973;
    public static final int DEVICE_CONNECTION_ERROR_POPUP_ALREADY_SHOWN
            = PHONE_HMI_HEADER_ID_START + 4974;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_PRJN_SCRN_SHOWING_OBSRVR_SIZE
            = PHONE_HMI_HEADER_ID_START + 4975;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_PROJ_SHOWING = PHONE_HMI_HEADER_ID_START
            + 4976;
    public static final int POWER_MODE_POPUP_HANDLER_ON_PROJ_SCREEN_SHOWING = PHONE_HMI_HEADER_ID_START
            + 4978;
    public static final int PHONE_BROADCAST_PU0047_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START
            + 4979;
    public static final int PHONE_MAIN_ACTIVITY_ON_STOP
            = PHONE_HMI_HEADER_ID_START + 4980;
    public static final int CPM_SWITCH_POPUP_NOTIFY_CLICK_ACTION_NULL_DATA
            = PHONE_HMI_HEADER_ID_START + 4981;
    public static final int CPM_SWITCH_POPUP_NOTIFY_CLICK_ACTION
            = PHONE_HMI_HEADER_ID_START + 4982;
    public static final int DSI_SWITCH_POPUP_CLICK_NULL
            = PHONE_HMI_HEADER_ID_START + 4983;
    public static final int DSI_SWITCH_POPUP_CLICK_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 4984;
    public static final int DLA_HANDLE_PROJECTION_ICON_CLICK_INVALID_STATE
            = PHONE_HMI_HEADER_ID_START + 4985;
    public static final int PSCPH_NOTIFY_OK_PRESS
            = PHONE_HMI_HEADER_ID_START + 4986;
    public static final int PSCPH_ONSTATE_CHANGED_DETAILS
            = PHONE_HMI_HEADER_ID_START + 4987;
    public static final int PHONE_UTILITIES_INVALID_VEHICLE_VARIANT = PHONE_HMI_HEADER_ID_START
            + 4989;
    public static final int PHONE_UTILITIES_PHONE_NUMBER_FOR_REGION = PHONE_HMI_HEADER_ID_START
            + 4990;
    public static final int PHONE_UTILITIES_PHONE_NUMBER_FOR_CHINA = PHONE_HMI_HEADER_ID_START
            + 4991;
    public static final int PHONE_UTILITIES_PHONE_NUMBER_FOR_KOREA = PHONE_HMI_HEADER_ID_START
            + 4992;
    public static final int PHONE_UTILITIES_PHONE_NUMBER_FOR_JAPAN = PHONE_HMI_HEADER_ID_START
            + 4993;
    public static final int PHONE_SERVICE_INTERFACE_VARIANT_COUNTRY_CODE =
            PHONE_HMI_HEADER_ID_START + 4994;
    public static final int PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_DWNLD_STATE_MAP
            = PHONE_HMI_HEADER_ID_START + 4995;
    public static final int PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_DWNLD_STATE_MAP_NULL
            = PHONE_HMI_HEADER_ID_START + 4996;
    public static final int WGSID_GETITEMOFFESTS_ENTRY = PHONE_HMI_HEADER_ID_START + 4997;
    public static final int WGSID_GETITEMOFFESTS_ENTRY_INCLUDEEDGE_TRUE
            = PHONE_HMI_HEADER_ID_START + 4998;
    public static final int WGSID_GETITEMOFFESTS_ENTRY_INCLUDEEDGE_FALSE
            = PHONE_HMI_HEADER_ID_START + 4999;
    public static final int PHONE_BROADCAST_DEVICE_UNAVAILABLE_ACTION_RECEIVED =
            PHONE_HMI_HEADER_ID_START + 5000;
    /**
     * variable to represent the parameter of state changed.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_STATE_CHANGE_PARAM
            = PHONE_HMI_HEADER_ID_START + 5001;
    /**
     * variable to represent an invalid id.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_INVALID_ID
            = PHONE_HMI_HEADER_ID_START + 5002;
    /**
     * variable to represent on receive intent.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_ON_RECEIVE
            = PHONE_HMI_HEADER_ID_START + 5003;
    /**
     * variable to represent an invalid intent.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_ON_RECEIVE_INVALID
            = PHONE_HMI_HEADER_ID_START + 5004;
    /**
     * variable to represent the cancel return.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 5005;
    /**
     * variable to represent the exception.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 5006;
    /**
     * variable to represent receipt in cancel popup.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_CANCEL_POPUP
            = PHONE_HMI_HEADER_ID_START + 5007;
    /**
     * variable to represent the receipt number.
     */
    public static final int DEVICE_MANAGER_INFO_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 5008;
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_ITEM_CLICK_POSITION_WIDGET
            = PHONE_HMI_HEADER_ID_START + 5009;
    /**
     * variable to represent projection switch pop up is showing or not.
     */
    public static final int PH_DDP_PROJECTION_SWITCH_POPUP_IS_SHOWING = PHONE_HMI_HEADER_ID_START + 5010;
    public static final int PH_PHONE_MAIN_ACTIVITY_CHECK_WIDGET_PAIRING =
            PHONE_HMI_HEADER_ID_START + 5011;
    public static final int PF_NO_PHONE_CONNECTED_NOT_EIGHT_POINT_FOUR =
            PHONE_HMI_HEADER_ID_START + 5012;
    /**
     * Variable to represent device service remote exception
     */
    public static final int DEVICE_SERVICE_INTERFACE_REMOTE_EXCEPTION = PHONE_HMI_HEADER_ID_START + 5013;
    public static final int PH_PF_CHANGE_TAB_ENABLE_MULTIPAGER_NOT_ADDED = PHONE_HMI_HEADER_ID_START + 5015;
    /**
     * variable to represent  onMove Drag from and to Position
     */
    public static final int FAVOURITE_ITEM_CLEAR_VIEW_CALL_BACK_DRAG_POSITION
            = PHONE_HMI_HEADER_ID_START + 5016;
    /**
     * variable to represent the hmi resource drawable null.
     */
    public static final int PHONE_HMI_PHN_UTIL_GET_DRAWABLE_HMI_RESOURCE_NULL
            = PHONE_HMI_HEADER_ID_START + 5017;
    /**
     * variable to represent the hmi resource dimen value.
     */
    public static final int PHONE_HMI_PHN_UTIL_GET_DIMEN_RESULT
            = PHONE_HMI_HEADER_ID_START + 5022;
    /**
     * variable to represent the text size 40.
     */
    public static final int CALL_VIEW_HANDLER_TEXT_SIZE_40 = PHONE_HMI_HEADER_ID_START + 5026;
    /**
     * variable to represent the text size 60.
     */
    public static final int CALL_VIEW_HANDLER_TEXT_SIZE_60 = PHONE_HMI_HEADER_ID_START + 5027;
    public static final int ACTIVE_PROJ_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 5028;
    public static final int PH_PF_IPF_FRAGMENT_NOT_ADDED = PHONE_HMI_HEADER_ID_START + 5029;
    public static final int PH_PF_IPF_EPF_FRAGMENT_NOT_ADDED = PHONE_HMI_HEADER_ID_START + 5030;
    public static final int BTSA_REQUESTED_PROFILE_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 5031;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_SET_WIDGET_HEADER_TEXT =
            PHONE_HMI_HEADER_ID_START + 5032;
    public static final int BOTTOM_BAR_FRAGMENT_ON_AUDIO_GATEWAY_STATE_CHANGED =
            PHONE_HMI_HEADER_ID_START + 5033;
    public static final int BOTTOM_BAR_FRAGMENT_ADD_CONNECTED_DEVICE_DETAILS_FRAGMENT =
            PHONE_HMI_HEADER_ID_START + 5034;
    public static final int LOAD_PRIMARY_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS =
            PHONE_HMI_HEADER_ID_START + 5035;
    public static final int PRIMARY_CONNECTED_FRAGMENT_NETWORK_STATUS =
            PHONE_HMI_HEADER_ID_START + 5036;
    public static final int PRIMARY_CONNECTED_FRAGMENT_NO_NETWORK_STATUS =
            PHONE_HMI_HEADER_ID_START + 5037;
    public static final int LOAD_SINGLE_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS =
            PHONE_HMI_HEADER_ID_START + 5038;
    public static final int LOAD_SECONDARY_DEVICE_DETAILS_CONNECTED_DEVICE_DETAILS =
            PHONE_HMI_HEADER_ID_START + 5039;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_DEVICE_DETAILS_CHANGE =
            PHONE_HMI_HEADER_ID_START + 5042;
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_AUDIO_GATEWAY_DEVICE_DATA_STATUS =
            PHONE_HMI_HEADER_ID_START + 5043;
    public static final int DEVICE_DETAILS_MODEL_AUDIO_GATEWAY_DEVICE_DATA =
            PHONE_HMI_HEADER_ID_START + 5044;
    public static final int DEVICE_DETAILS_PRESENTER_AUDIO_GATEWAY_DEVICE_DATA =
            PHONE_HMI_HEADER_ID_START + 5045;
    public static final int CALL_VIEW_HANDLER_CALL_ENABLEBUTTONINTRANSFER_MLINEARLYTCALLERINFO_NULL
            = PHONE_HMI_HEADER_ID_START + 5046;
    public static final int INCOMING_CALL_HANDLER_GET_CIRCULAR_IMAGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5047;
    public static final int INCOMING_CALL_HANDLER_GET_CIRCULAR_IMAGE_NULL
            = PHONE_HMI_HEADER_ID_START + 5048;
    public static final int CALL_VIEW_HANDLER_CALL_AUDIO_TRANSFER_STATUS_CHANGED_MRLSINGLECALLCONTACTNAME_NULL
            = PHONE_HMI_HEADER_ID_START + 5049;
    public static final int SINGLECALLFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5050;
    public static final int MULTICALLFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5051;
    public static final int SINGLECALLWIDGETFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5052;
    public static final int CVH_TRANSFER_BTN_NULL
            = PHONE_HMI_HEADER_ID_START + 5054;
    public static final int CVH_CALL_STATE_ACTIVE_SCREENTYPE_NOT_WIDGET
            = PHONE_HMI_HEADER_ID_START + 5055;
    public static final int CVH_CALL_STATE_DAILING_SCREENTYPE_NOT_WIDGET
            = PHONE_HMI_HEADER_ID_START + 5056;
    public static final int CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_ACTIVE_CALL_STATUS_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 5057;
    public static final int SINGLE_CALL_FRAGMENT_MCONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 5058;
    public static final int KEYPADFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5059;
    public static final int SEARCH_FRAGMENT_EDITOR_ACTION_LISTENER
            = PHONE_HMI_HEADER_ID_START + 5060;
    public static final int SEARCH_FRAGMENT_TEXT_CHANGE_LISTENER
            = PHONE_HMI_HEADER_ID_START + 5061;
    public static final int KEYBOARD_SERVICE_BINDED
            = PHONE_HMI_HEADER_ID_START + 5062;
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_NORMAL_VIEW_MARKET_TYPE =
            PHONE_HMI_HEADER_ID_START + 5064;
    public static final int PRIMARY_CONNECTED_DEVICE_DETAILS_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 5066;
    public static final int SECONDARY_CONNECTED_DEVICE_DEVICE_DETAILS_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 5067;
    public static final int PRIMARY_CONNECTED_SET_TABSIZE_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 5068;
    public static final int PRIMARY_CONNECTED_SET_DEVICENAME_TEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 5069;
    public static final int SECONDARY_CONNECTED_SET_DEVICENAME_TEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 5070;
    /**
     * variable to represent the screensize.
     */
    public static final int PHONE_SCREENSIZE_RECENT_WIDGET
            = PHONE_HMI_HEADER_ID_START + 5071;
    public static final int PHONE_SCREENSIZE_FAVORITE_WIDGET
            = PHONE_HMI_HEADER_ID_START + 5072;
    public static final int FAVOURITE_LIST_FRAGMENT_BROWSE_ENTER_TRIGGERED

            = PHONE_HMI_HEADER_ID_START + 5073;
    public static final int FAVOURITE_LIST_ADAPTER_NULL
            = PHONE_HMI_HEADER_ID_START + 5074;
    public static final int FAVOURITE_LIST_ADAPTER_LAST_KNOB_POSITION
            = PHONE_HMI_HEADER_ID_START + 5075;
    public static final int FAVOURITE_LIST_ADAPTER_ENABLE_KNOB
            = PHONE_HMI_HEADER_ID_START + 5076;
    public static final int FAVOURITE_LIST_ADAPTER_DISABLE_KNOB
            = PHONE_HMI_HEADER_ID_START + 5077;
    public static final int FAVOURITE_LIST_ADAPTER_UPDATE_KNOB_POSITION
            = PHONE_HMI_HEADER_ID_START + 5078;
    /**
     * PhoneServiceInterface get tbm status exception
     */
    public static final int PHONE_SERVICE_INTERFACE_GET_TBM_STATUS_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 5079;
    /**
     * PhoneServiceInterface service instance null
     */
    public static final int PHONE_SERVICE_INTERFACE_SERVICE_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 5080;
    /**
     * PhoneServiceInterface tbm status
     */
    public static final int PHONE_SERVICE_INTERFACE_TBM_STATUS
            = PHONE_HMI_HEADER_ID_START + 5081;
    public static final int PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_RELATIVELAYOUTBACK_NULL
            = PHONE_HMI_HEADER_ID_START + 5082;
    public static final int PH_PBR_SHOW_FUNCTION_NOT_AVAILABLE = PHONE_HMI_HEADER_ID_START + 5083;
    /**
     * variable to represent  emergency calltype
     */
    public static final int EMERGENCY_CALL_POPUP_TYPE = PHONE_HMI_HEADER_ID_START + 5084;
    /**
     * variable to represent  emergency calltype
     */
    public static final int EMERGENCY_CALL_POPUP_BUNDLE_IS_NULL = PHONE_HMI_HEADER_ID_START + 5085;
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DEVICE_ID_IS_NULL_OR_EMPTY
            = PHONE_HMI_HEADER_ID_START + 5086;
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DEVICE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5087;
    public static final int PHONE_HMI_FRAG_FW_SRV_CRASH_RCVD_INTENT_NULL
            = PHONE_HMI_HEADER_ID_START + 5088;
    public static final int PHONE_HMI_FRAG_FW_SRV_CRASH_RCVD_BUNDLE_NULL
            = PHONE_HMI_HEADER_ID_START + 5089;
    public static final int PHONE_HMI_PHONE_FRAG_FW_SRV_CRASH_RCVD_INTENT_EXTRA
            = PHONE_HMI_HEADER_ID_START + 5090;
    public static final int PHONE_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5091;
    public static final int PHONE_HMI_POPUP_MGR_SET_POPUP_SRV_BINDER_SET_BINDER
            = PHONE_HMI_HEADER_ID_START + 5092;
    /**
     * Carlife
     */
    public static final int PHONE_CARLIFE_DEVICE_ITEM_COUNT
            = PHONE_HMI_HEADER_ID_START + 5093;
    public static final int PHONE_CARLIFE_SCROLL_LEFT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 5094;
    public static final int PHONE_CARLIFE_DEVICE_LIST_FRAGMENT_IS_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 5095;
    public static final int PHONE_CARLIFE_SCROLL_SELECTED_POSITION
            = PHONE_HMI_HEADER_ID_START + 5096;
    public static final int PHONE_CARLIFE_SCROLL_RIGHT_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 5097;
    public static final int PHONE_CARLIFE_SCROLL_SELECTED_ITEM_POSITION
            = PHONE_HMI_HEADER_ID_START + 5098;
    public static final int CARLIFE_NO_PHONE_ONSTATE_CHANGED_DETAILS
            = PHONE_HMI_HEADER_ID_START + 5099;
    public static final int CARLIFE_NO_PHONE_RESET_POPUP_ON_RECEIVE
            = PHONE_HMI_HEADER_ID_START + 5100;
    public static final int PHONE_CARLIFE_DEVICE_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 5101;
    public static final int PHONE_CARLIFE_NO_DEVICE_RECEIPT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 5102;
    public static final int PHONE_CARLIFE_NO_DEVICES_RECEIPT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 5103;
    public static final int CARLIFE_NO_PHONE_RECONNECT_DEVICE_LIST_EMPTY
            = PHONE_HMI_HEADER_ID_START + 5104;
    public static final int PHONE_CAR_LIFE_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 5105;
    public static final int PHONE_CAR_LIFE_LIST_ITEM_CLICK_POSITION
            = PHONE_HMI_HEADER_ID_START + 5106;
    public static final int PHONE_CAR_LIFE_IS_PROJECTION_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 5107;
    public static final int PHONE_CAR_LIFE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5108;
    public static final int PHONE_CAR_LIFE_LIST_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 5109;
    public static final int PHONE_CARLIFE_DEVICELIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 5110;
    public static final int SINGLECALLWIDGETFRAGMENT_UPDATEATIVECALL_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5111;
    public static final int SINGLECALLWIDGETFRAGMENT_SETCALLDATA_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5112;
    public static final int SCWF_ONTOUCH_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5113;
    public static final int SCWF_ONCLICK_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5114;
    public static final int SCWF_UPDATECALLDURATION_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5115;
    public static final int SCWF_UPDATEAUDIOSTATE_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5116;
    public static final int PHONE_CONTACT_LIST_ADAPTER_VIEW_TYPE_NO_CASE =
            PHONE_HMI_HEADER_ID_START + 5117;
    public static final int PH_RBF_ZERO_RECENT_LIST_RECENT_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 5118;
    public static final int PHONE_BOOK_MODEL_CONTACT_LIST_COUNT_FROM_SERVICE =
            PHONE_HMI_HEADER_ID_START + 5119;
    public static final int PHONE_BOOK_MODEL_CONTACT_LIST_COUNT_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 5120;
    public static final int DISABLE_CHARGE_ONLY_MODE_SHOW_POPUP_TEN_POINT_ONE_P
            = PHONE_HMI_HEADER_ID_START + 5121;
    public static final int DISABLE_CHARGE_ONLY_MODE_SET_TEXT_TEN_POINT_ONE_P
            = PHONE_HMI_HEADER_ID_START + 5122;
    public static final int PREVIOUS_CONNECTION_LOST_HANDLER_SHOW_POPUP_TEN_POINT_ONE_P
            = PHONE_HMI_HEADER_ID_START + 5123;
    public static final int PREVIOUS_CONNECTION_LOST_HANDLER_SET_TEXT_TEN_POINT_ONE_P
            = PHONE_HMI_HEADER_ID_START + 5124;
    /**
     * variable to represent the phonehmi drawable null.
     */
    public static final int PHONE_HMI_PHN_UTIL_GET_DRAWABLE_NULL
            = PHONE_HMI_HEADER_ID_START + 5126;
    public static final int PH_KBF_ON_TAB_TOUCH
            = PHONE_HMI_HEADER_ID_START + 5129;
    public static final int PH_RBF_ON_TAB_TOUCH
            = PHONE_HMI_HEADER_ID_START + 5130;
    public static final int PH_PBBF_ON_TAB_TOUCH
            = PHONE_HMI_HEADER_ID_START + 5131;
    public static final int PHONE_HMI_NOTIFICATION_MANAGER_NOTIFY_MISSED_CALL
            = PHONE_HMI_HEADER_ID_START + 5133;
    public static final int PHONE_ACTIVITY_SHOW_DEVICE_MANAGER_SCREEN =
            PHONE_HMI_HEADER_ID_START + 5134;
    public static final int CALL_DETAILS_PRESENTER_TERMINATE_ALL_CALL_TRIGGERED =
            PHONE_HMI_HEADER_ID_START + 5135;
    public static final int CALL_DETAILS_PRESENTER_TERMINATE_ALL_CALL_TRIGGERED_DEVICE =
            PHONE_HMI_HEADER_ID_START + 5136;
    public static final int PHONE_DEVICE_LIST_ADAPTER_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 5137;
    public static final int PROFILE_CONNECTED_PROJECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 5138;
    public static final int PHONE_HMI_DEVICE_LIST_DEVICE_CONNCECTION_STATUS_TIME_DIFF
            = PHONE_HMI_HEADER_ID_START + 5139;
    public static final int END_CALL_AND_DIAL_POPUP_HANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 5140;
    public static final int ENDCALLDIAL_CURRENT_CALLID_NOT_EQUAL_TO_CALLID
            = PHONE_HMI_HEADER_ID_START + 5141;
    public static final int CLOSE_ENDCALLDIAL_CALLDATA_IS_NULL = PHONE_HMI_HEADER_ID_START + 5142;
    public static final int CLOSE_ENDCALLDIAL_CALLDATALIST_IS_NULL = PHONE_HMI_HEADER_ID_START + 5143;
    public static final int CLOSE_ENDCALLDIAL_ENDCALL_DIALCURRENTCALLDATA_CALLDATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5144;
    public static final int CLOSE_END_CALL_AND_DIAL_CALL_DETAILS_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5145;
    public static final int PH_DDP_WIRELESS_WIFI_STATUS = PHONE_HMI_HEADER_ID_START + 5147;
    public static final int PROJECTION_DETAILS_PRESENTER_GET_ACTIVE_PROJECTION_PROFILE
            = PHONE_HMI_HEADER_ID_START + 5149;
    public static final int DDP_SHOW_PROJECTION_DISCONNECTION_POPUP
            = PHONE_HMI_HEADER_ID_START + 5150;
    public static final int DDP_SHOW_PROJECTION_DISCONNECTION_POPUP_NOT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 5151;
    public static final int DDP_CHECK_PROJECTION_SUPPORT_FOR_PAIRING
            = PHONE_HMI_HEADER_ID_START + 5152;
    public static final int DDP_DECIDE_CONNECTION_TYPE
            = PHONE_HMI_HEADER_ID_START + 5153;
    public static final int PSCPH_NOTIFY_NO_PRESS
            = PHONE_HMI_HEADER_ID_START + 5154;
    public static final int DDM_ON_BT_DEVICE_CAPABILITIES_CHANGED_POPUP_NOT_SHOWN
            = PHONE_HMI_HEADER_ID_START + 5155;
    public static final int DDP_CHECK_PROJECTION_SUPPORT_FOR_PAIRING_DEVICE_NULL
            = PHONE_HMI_HEADER_ID_START + 5156;
    public static final int DDP_HANDLE_SUCCESS_SCREEN
            = PHONE_HMI_HEADER_ID_START + 5157;
    public static final int DDP_ON_PROJECTION_POPUP_NO_EVENT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 5158;
    public static final int DDP_ON_PROJECTION_POPUP_OK_EVENT_TRIGGERED_DEVICE_NULL
            = PHONE_HMI_HEADER_ID_START + 5159;
    public static final int DSI_STOP_ACTIVE_PROJECTION_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 5160;
    public static final int DELETE_DEVICE_CHECK_SHOW_POPUP_TEN_POINT_ONE_P
            = PHONE_HMI_HEADER_ID_START + 5161;
    public static final int DELETE_DEVICE_CHECK_SET_TEXT_TEN_POINT_ONE_P
            = PHONE_HMI_HEADER_ID_START + 5162;
    public static final int KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_CALLLIST_NULL
            = PHONE_HMI_HEADER_ID_START + 5163;
    public static final int PHMI_NO_PHONE_CONNECTED_COMPLETE_ID
            = PHONE_HMI_HEADER_ID_START + 5168;
    public static final int PHMI_PF_NO_PHONE_CHECK_SHOW_STATUS
            = PHONE_HMI_HEADER_ID_START + 5170;
    public static final int PHMI_DDP_HANDLE_NO_PHONE_POP_HFP_EMPTY
            = PHONE_HMI_HEADER_ID_START + 5171;
    public static final int CONTACT_INFO_FRAGMENT_INITIALIZE_SCROLL_BAR_CONTACT_NUMBER_RECYCLER_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 5172;
    public static final int PHONE_HMI_PHN_UTIL_GET_COLOR_NULL
            = PHONE_HMI_HEADER_ID_START + 5177;
    public static final int PHONE_BACKGROUND_LISTENER_GET_INSTANCE
            = PHONE_HMI_HEADER_ID_START + 5178;
    public static final int PHONE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5179;
    public static final int GET_ITEM_OFFSETS_VIEW_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5180;
    public static final int DECIDE_CONNECTIONTYPE_HANDLER_ACTIVE_PROJECTION_PROFILE
            = PHONE_HMI_HEADER_ID_START + 5181;
    public static final int DECIDE_CONNECTIONTYPE_HANDLER_PROJECTION_POPUP_OK_EVENT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 5182;
    public static final int START_PROJECTION_POPUP_ACTIVE_PROJECTION_PROFILE
            = PHONE_HMI_HEADER_ID_START + 5183;
    public static final int START_PROJECTION_POPUP_OK_EVENT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 5184;
    public static final int FAVORITE_CONTACTS_ON_PBAP_STATE_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5185;
    public static final int FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DEVICE_DATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5188;
    public static final int FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DEVICE_ID_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5189;
    public static final int FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 5190;
    public static final int PCLA_ON_ADD_CONTACT_CLICKED_DEVICE_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 5191;
    public static final int FAVORITE_CONTACTS_ON_PBAP_STATE_CHANGED_CONTACT_ADAPTER_OBJRECT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5192;
    public static final int FAVORITE_CONTACT_DOWNLOAD_STATE_CHANGED_CONTACT_ADAPTER_NULL
            = PHONE_HMI_HEADER_ID_START + 5194;
    public static final int ICM_ON_PROJECTION_SHOWING_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 5195;
    public static final int ICM_ON_PROJECTION_SCREEN_SHOWING
            = PHONE_HMI_HEADER_ID_START + 5196;
    public static final int ICM_GET_INCOMING_CALL_DATA_NULL_CALL_DATA_LIST
            = PHONE_HMI_HEADER_ID_START + 5197;
    public static final int PHONE_HMI_SIRI_STATUS
            = PHONE_HMI_HEADER_ID_START + 5198;
    public static final int PH_SIRI_READY_HANDLER_SET_USER_ACTION
            = PHONE_HMI_HEADER_ID_START + 5199;
    public static final int PH_SIRI_READY_HANDLER_IS_USER_INTERACTED
            = PHONE_HMI_HEADER_ID_START + 5200;
    public static final int PH_SIRI_RECOGNIZE_HANDLER_SET_USER_ACTION
            = PHONE_HMI_HEADER_ID_START + 5201;
    public static final int PH_SIRI_RECOGNIZE_HANDLER_IS_USER_INTERACTED
            = PHONE_HMI_HEADER_ID_START + 5202;
    public static final int PH_DDM_CACT_POPUP_CALL_DETAILSMODEL_ISNULL =
            PHONE_HMI_HEADER_ID_START + 5203;
    public static final int PH_DDM_CACT_POPUP_CALL_DATA_LIST_IS_NULL_OR_EMPTY =
            PHONE_HMI_HEADER_ID_START + 5204;
    public static final int PH_DDM_CANCEL_CALL_TRANSFER_POPUP_SIZE_IS_ZERO =
            PHONE_HMI_HEADER_ID_START + 5205;
    public static final int PH_DDM_CACT_POPUP_CALL_DISC_DEV_IS_NOT_INCAL =
            PHONE_HMI_HEADER_ID_START + 5206;
    public static final int PH_DDM_CACT_POPUP_DISCONNECT_HFP =
            PHONE_HMI_HEADER_ID_START + 5207;
    public static final int PHONE_DDM_CALL_STATUS_CHANGED_ACTIVE_CALL_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 5208;
    public static final int PHONE_HMI_STATUS_BAR_IPHONE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5209;
    public static final int FAVOURITE_CONTACTS_FRAGMENT_UPDATE_TUNE_KNOB_POSITION
            = PHONE_HMI_HEADER_ID_START + 5214;
    public static final int FAVOURITE_CONTACTS_FRAGMENT_ON_PAGE_SELECTED
            = PHONE_HMI_HEADER_ID_START + 5215;
    /**
     * variable to represent  emergency calltype
     */
    public static final int DEVICE_SERVICE_TBM_CALL_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 5216;
    public static final int PCM_NOTIFY_TBM_CALL_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START + 5217;
    public static final int DSI_GET_E_CALL_STATUS = PHONE_HMI_HEADER_ID_START + 5218;
    public static final int DSI_GET_E_CALL_SHOW_FUNCTION_NOT_AVAILABLE_POPUP =
            PHONE_HMI_HEADER_ID_START + 5219;
    public static final int DEFAULT_WIDGET_FRAGMENT_E_CALL_STATUS =
            PHONE_HMI_HEADER_ID_START + 5220;
    public static final int DEFAULT_WIDGET_FRAGMENT_DM_BUTTON = PHONE_HMI_HEADER_ID_START + 5221;
    public static final int DEVICE_SRV_INT_REMOTE_EXCEPTION = PHONE_HMI_HEADER_ID_START + 5222;
    public static final int PHONEHMI_BT_ON_STATUS = PHONE_HMI_HEADER_ID_START + 5223;
    public static final int PHONE_HMI_IS_PHONE_ALRAEDY_SHOWN = PHONE_HMI_HEADER_ID_START + 5224;
    public static final int DEV_SRV_INT_DM_STARTED_STATUS = PHONE_HMI_HEADER_ID_START + 5225;
    public static final int DEV_SRV_INT_DM_REMOTE_EXCEPTION = PHONE_HMI_HEADER_ID_START + 5226;
    public static final int CALL_VIEW_HANDLER_SINGLE_OVERLAY_IS_NOT_INCOMING_CALL_IN_SAME_DEVICE =
            PHONE_HMI_HEADER_ID_START + 5227;
    public static final int PHMI_DELETE_DEVICE_POPUP_HANDLER_ACTION_CLOSE =
            PHONE_HMI_HEADER_ID_START + 5228;
    public static final int PHMI_DELETE_DEVICE_POPUP_HANDLER_UNHANDLED_ACTION =
            PHONE_HMI_HEADER_ID_START + 5229;
    public static final int PHMI_DELETE_DEVICE_POPUP_HANDLER_INTENT_NULL =
            PHONE_HMI_HEADER_ID_START + 5230;
    public static final int CDM_LAYOUT_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5231;
    public static final int DEVICE_LIST_FRAGMENT_ON_HFP_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 5232;
    public static final int DEVICE_LIST_FRAGMENT_CHANGE_ENABLE_STATUS =
            PHONE_HMI_HEADER_ID_START + 5233;
    public static final int DLA_CHANGE_ENABLE_STATUS =
            PHONE_HMI_HEADER_ID_START + 5234;
    public static final int DLA_REQUESTED_DEVICE_NOT_NULL_OR_EMPTY =
            PHONE_HMI_HEADER_ID_START + 5235;
    public static final int DLA_LIST_ENABLE_STATUS =
            PHONE_HMI_HEADER_ID_START + 5236;
    public static final int DLA_NOTIFY_DATA_CHANGES_TRIGERRED =
            PHONE_HMI_HEADER_ID_START + 5237;
    public static final int DEVICE_LIST_FRAGMENT_A2DP_CHANGE_ENABLE_STATUS =
            PHONE_HMI_HEADER_ID_START + 5238;
    public static final int DEVICE_LIST_FRAGMENT_AVRCP_CHANGE_ENABLE_STATUS =
            PHONE_HMI_HEADER_ID_START + 5239;
    public static final int DEVICE_LIST_FRAGMENT_PROJECTION_CHANGE_ENABLE_STATUS =
            PHONE_HMI_HEADER_ID_START + 5240;
    public static final int DDP_PROFILE_DETAILS_VIEW =
            PHONE_HMI_HEADER_ID_START + 5241;
    public static final int DEVICE_LIST_ADAPTER_NULL =
            PHONE_HMI_HEADER_ID_START + 5243;
    public static final int DLF_DEVICE_ID_NULL =
            PHONE_HMI_HEADER_ID_START + 5244;
    public static final int DEVICE_LIST_FRAGMENT_ON_HFP_STATUS_CHANGED_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 5245;
    public static final int DEVICE_LIST_FRAGMENT_ON_A2DP_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 5246;
    public static final int DEVICE_LIST_FRAGMENT_ON_A2DP_STATUS_CHANGED_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 5247;
    public static final int DEVICE_LIST_FRAGMENT_ON_AVRCP_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 5248;
    public static final int DEVICE_LIST_FRAGMENT_ON_AVRCP_STATUS_CHANGED_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 5249;
    public static final int DEVICE_LIST_FRAGMENT_ON_PROJECTION_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 5250;
    public static final int DEVICE_LIST_FRAGMENT_ON_HPROJECTION_STATUS_CHANGED_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 5251;
    public static final int DEVICE_DETAILS_PRESENTER_NOTIFY_TBM_CALL_STATUS =
            PHONE_HMI_HEADER_ID_START + 5252;
    public static final int PHONE_A2DP_CONNECTED_FOR_SOURCE_SWITCH
            = PHONE_HMI_HEADER_ID_START + 5253;
    public static final int PHONE_AVRCP_CONNECTED_FOR_SOURCE_SWITCH
            = PHONE_HMI_HEADER_ID_START + 5254;
    public static final int CALL_DETAILS_PRESENTER_GET_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5255;
    public static final int PH_DDP_A2DP_STATUS_FOR_SOURCE_SWITCH
            = PHONE_HMI_HEADER_ID_START + 5256;
    public static final int PHONE_A2DP_DEVICE_LIST_DATA_BTSA
            = PHONE_HMI_HEADER_ID_START + 5257;
    public static final int PHONE_AVRCP_DEVICE_LIST_DATA_BTSA
            = PHONE_HMI_HEADER_ID_START + 5258;
    public static final int PHONE_SSP_COMPLETE_DEVICELISTFORBTSA
            = PHONE_HMI_HEADER_ID_START + 5259;
    public static final int PHONE_FUNCTION_ICON_DEVICELISTFORBTSA
            = PHONE_HMI_HEADER_ID_START + 5260;
    public static final int PHONE_FUNCTION_ICON_BTSA_NOT_CALLED
            = PHONE_HMI_HEADER_ID_START + 5261;
    public static final int PH_DDP_AVRCP_STATUS_FOR_SOURCE_SWITCH
            = PHONE_HMI_HEADER_ID_START + 5262;
    public static final int FAVORITE_CONTACT_ADAPETER_UPDATE_PBAP_STATUS =
            PHONE_HMI_HEADER_ID_START + 5263;
    public static final int FAVORITE_CONTACT_ADAPETER_UPDATE_DOWNLOAD_STATUS =
            PHONE_HMI_HEADER_ID_START + 5264;
    public static final int FAVORITE_CONTACT_ON_PBAP_STATE_CHANGED_DOWNLOAD_STATE
            = PHONE_HMI_HEADER_ID_START + 5265;
    public static final int NOTIFY_SOURCE_SWITCH_TO_MEDIA_CALLED
            = PHONE_HMI_HEADER_ID_START + 5268;
    public static final int DDM_OPSC_DEVICELISTFORBTSA_NULL
            = PHONE_HMI_HEADER_ID_START + 5269;
    public static final int DDM_CFIS_DEVICELISTFORBTSA_NULL
            = PHONE_HMI_HEADER_ID_START + 5270;
    public static final int DDM_A2DP_CONN_STATUS_DEVICELISTFORBTSA_NULL
            = PHONE_HMI_HEADER_ID_START + 5271;
    public static final int DDM_AVRCP_CONN_STATUS_DEVICELISTFORBTSA_NULL
            = PHONE_HMI_HEADER_ID_START + 5272;
    public static final int DEFAULT_WIDGET_FRAGMENT_ADD_DEVICE_BUTTON_NULL
            = PHONE_HMI_HEADER_ID_START + 5273;
    public static final int INCOMING_CALL_HANDLER_SET_MUTE_BUTTON_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5274;
    public static final int INCOMING_CALL_HANDLER_GET_AUDIO_STATE_ACTIVE_CALL_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5275;
    public static final int INCOMING_CALL_HANDLER_SET_TRANSFER_BUTTON_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5276;
    public static final int INCOMING_CALL_HANDLER_CHECK_OTHER_ACTIVE_CALL_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5277;
    public static final int INCOMING_CALL_HANDLER_SHOW_TRANSFER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5278;
    public static final int INCOMING_CALL_HANDLER_SHOW_MUTE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5279;
    public static final int INCOMING_CALL_HANDLER_GET_MUTE_ICON_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5280;
    public static final int INCOMING_CALL_HANDLER_SET_MUTE_ON_MULTIPHONE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5281;
    public static final int INCOMING_CALL_HANDLER_CHECK_CALL_ON_SAME_PHONE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5282;
    public static final int INCOMING_CALL_HANDLER_PREPARE_POPUP_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5283;
    public static final int INCOMING_CALL_HANDLER_SET_INCOMING_CALL_CONTACT_IMAGE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5284;
    public static final int INCOMING_CALL_HANDLER_SET_INCOMING_CALL_COUNT
            = PHONE_HMI_HEADER_ID_START + 5285;
    public static final int INCOMING_CALL_HANDLER_SHOW_MUTE_TRANSFER_LAYER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5286;
    public static final int PHONE_MENU_BAR_PHONE_ICON_CHANGED_WITH_SIGNAL_STRENGTH
            = PHONE_HMI_HEADER_ID_START + 5287;
    public static final int PHONE_SRV_INTERFACE_GET_AVAILABLE_CHARACTERS_NULL
            = PHONE_HMI_HEADER_ID_START + 5291;
    public static final int PHONE_HMI_UTILITIES_NORMALIZED_TEXT
            = PHONE_HMI_HEADER_ID_START + 5292;
    public static final int PHONE_HMI_UTILITIES_NULL_TEXT
            = PHONE_HMI_HEADER_ID_START + 5293;
    public static final int PHONE_BOOK_PRESENTER_DEVICE_OR_PRESENTER_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 5295;
    public static final int ABC_KEYBOARD_LISTENER_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 5296;
    public static final int CONTACT_LIST_FRAGMENT_HANDLE_ABC_BUTTON_CLICK_PB_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5297;
    public static final int CONTACT_LIST_FRAGMENT_SEARCH_HANDLE_ABC_BUTTON_CLICK_PB_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5298;
    public static final int CONN_DEV_DET_FRGMNT_ON_RES_MULTI_PH_SUPPORT
            = PHONE_HMI_HEADER_ID_START + 5299;
    public static final int CONN_DEV_DET_FRGMNT_ON_RES_NO_ACTIVE_PHONE
            = PHONE_HMI_HEADER_ID_START + 5300;
    public static final int CONN_DEV_DET_FRGMNT_ON_RES_ACTIVE_PHONE_NULL
            = PHONE_HMI_HEADER_ID_START + 5301;
    public static final int CONN_DEV_DET_FRGMNT_ON_RES_NO_CALLS
            = PHONE_HMI_HEADER_ID_START + 5302;
    public static final int FAV_CON_FRGMNT_UPDATE_CON_LIST
            = PHONE_HMI_HEADER_ID_START + 5303;
    public static final int PHONE_CLOSE_INCMNG_CALL_POPUP_INVALID_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 5307;
    public static final int PH_DDP_DOWNLOAD_DATA_HFP_NOT_CONNECTED =
            PHONE_HMI_HEADER_ID_START + 5308;
    public static final int PH_DDP_FUNCTION_ICON_STATE_REMOVED =
            PHONE_HMI_HEADER_ID_START + 5309;
    public static final int PH_DDP_HFP_PROFILE_STATUS_CONNECTED_POPUSHOW_STATUS =
            PHONE_HMI_HEADER_ID_START + 5310;
    public static final int PH_DDP_HFP_PROFILE_STATUS_CONNECTED =
            PHONE_HMI_HEADER_ID_START + 5311;
    public static final int PH_DDP_DEVICE_DELETED =
            PHONE_HMI_HEADER_ID_START + 5312;
    public static final int PH_DDP_PROFILE_CONNECTED_STATUS =
            PHONE_HMI_HEADER_ID_START + 5313;
    public static final int PH_DDP_PROFILE_CONNECTED_STATUS_PROFILE =
            PHONE_HMI_HEADER_ID_START + 5314;
    /**
     * variable to represent  null check of recyclerview in onScrollDone
     */
    public static final int PHONE_CAR_LIFE_DEVICE_LIST_FRAGMENT_DEVICE_LIST_RECYCLER_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 5315;
    public static final int PHONE_DEVICE_INQUIRY_FRAGMENT_FOUND_RECYCLER_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 5316;
    public static final int PHONE_DEVICE_LIST_FRAGMENT_DEVICE_LIST_RECYCLER_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 5317;
    public static final int PHONE_DEVICE_SETTINGS_LIST_FRAGMENT_DEVICE_SETINGS_LIST_RECYCLER_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 5318;
    public static final int PHONE_DND_SETTINGS_LIST_FRAGMENT_DND_LIST_RECYCLER_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 5319;
    public static final int PHONE_DEVICE_LIST_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL =
            PHONE_HMI_HEADER_ID_START + 5320;
    public static final int PHONE_DEVICE_INQUIRY_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL =
            PHONE_HMI_HEADER_ID_START + 5321;
    public static final int PHONE_DND_SETTINGS_LIST_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL =
            PHONE_HMI_HEADER_ID_START + 5322;
    public static final int PHONE_DEVICE_SETTINGS_FRAGMENT_LIST_PAGE_SCROLLER_FRAGMENT_NULL =
            PHONE_HMI_HEADER_ID_START + 5323;
    public static final int CARLIFE_HELP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 5324;
    public static final int CARLIFE_NO_PHONE_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 5325;
    public static final int CARLIFE_HELP_POPUP_ON_RECEIVE
            = PHONE_HMI_HEADER_ID_START + 5326;
    public static final int CARLIFE_HELP_ONSTATE_CHANGED_DETAILS
            = PHONE_HMI_HEADER_ID_START + 5327;
    public static final int DSI_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5328;
    public static final int CFSCPFSCC_CONN_STATUS_AA
            = PHONE_HMI_HEADER_ID_START + 5329;
    public static final int SWITCH_CON_POPUP_ACTIVE_PROJ
            = PHONE_HMI_HEADER_ID_START + 5330;
    public static final int RESETPHONETAB_ISCALLTABACTIVEEPF = PHONE_HMI_HEADER_ID_START + 5331;
    public static final int RESETPHONETAB_HIDETAB = PHONE_HMI_HEADER_ID_START + 5332;
    public static final int PH_REINSTATEEDEVICEMANAGERSCREEN_MDEVICEMANAGERSWITCHREQUIRED
            = PHONE_HMI_HEADER_ID_START + 5333;
    public static final int PF_SHOWDEVICEDETALS_FRAGMENT = PHONE_HMI_HEADER_ID_START + 5334;
    public static final int PF_SWITCH_TO_CALLTAB_HIDETAB = PHONE_HMI_HEADER_ID_START + 5335;
    public static final int PF_SWITCH_TO_CALLTAB_SWITCHTAB = PHONE_HMI_HEADER_ID_START + 5336;
    public static final int DDM_MAP_UPDATED = PHONE_HMI_HEADER_ID_START + 5337;
    public static final int DSEH_TYPE = PHONE_HMI_HEADER_ID_START + 5338;
    public static final int DDM_PAIRED_LIST_CHANGE_TRIGGERED = PHONE_HMI_HEADER_ID_START + 5339;
    public static final int ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 5340;
    public static final int REFRESH_LIST_TRIGGERED = PHONE_HMI_HEADER_ID_START + 5341;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_ACTIVE_PHONE
            = PHONE_HMI_HEADER_ID_START + 5342;
    public static final int DEVICE_SRV_INT_DIV_ID_REMOTE_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 5343;
    public static final int ICH_IS_SHOWING
            = PHONE_HMI_HEADER_ID_START + 5344;
    public static final int ICM_ON_PROJECTION_SCREEN_SHOWING_POPUP_ALREADY_SHOWN
            = PHONE_HMI_HEADER_ID_START + 5345;
    public static final int FAVORITE_CONTACT_ADAPTER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5346;
    public static final int FAVORITE_CONTACT_ADAPTER_DEVICE_DATA_CONN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5347;
    public static final int FAVORITE_CONTACT_CONN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5348;
    public static final int CLF_CONSTANT_SEARCH_ON_GLONAL_LAYOUT
            = PHONE_HMI_HEADER_ID_START + 5349;
    public static final int FAVORITE_WIDGET_SHOWING_STATUS = PHONE_HMI_HEADER_ID_START + 5350;
    public static final int WIDGET_LISTENER_FAVORITE_WIDGET_SHOWING_STATUS
            = PHONE_HMI_HEADER_ID_START + 5351;
    public static final int PHONE_CONTACT_LIST_ADAPTER_SET_DD_STATE
            = PHONE_HMI_HEADER_ID_START + 5352;
    public static final int INVALIDATE_CONTACT_LIST_WITH_CONSTANT_SEARCH_INDEX
            = PHONE_HMI_HEADER_ID_START + 5353;
    public static final int PHONE_UTILITIES_KEYPAD_ID_ACCORDING_TO_VARIANT
            = PHONE_HMI_HEADER_ID_START + 5354;
    public static final int SET_IS_SHOWING_DEVICE_LIST_ADAPTER_NULL
            = PHONE_HMI_HEADER_ID_START + 5355;
    public static final int SET_IS_SHOWING_CONTACT_LIST_ADAPTER_NULL
            = PHONE_HMI_HEADER_ID_START + 5356;
    public static final int SET_IS_SHOWING_RECENT_LIST_ADAPTER_NULL
            = PHONE_HMI_HEADER_ID_START + 5357;
    public static final int PHONE_FRAGMENT_SWITCH_TO_MULTIPAGER_FRAGMENT_TAB_ID
            = PHONE_HMI_HEADER_ID_START + 5358;
    public static final int CLF_PB_COUNT_TBM_STATUS
            = PHONE_HMI_HEADER_ID_START + 5359;
    /**
     * variable to represent projection state
     */
    public static final int PHONE_DEVICE_LIST_ADAPTER_UPDATE_SET_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 5360;
    /**
     * variable to represent projectionIconState
     */
    public static final int PHONE_DEVICE_LIST_ADAPTER_PROJECTION_ICON_STATE
            = PHONE_HMI_HEADER_ID_START + 5361;
    /**
     * variable to represent projectionIconState null
     */
    public static final int PHONE_DEVICE_LIST_ADAPTER_PROJECTION_ICON_STATE_NULL
            = PHONE_HMI_HEADER_ID_START + 5362;
    public static final int PF_PHONE_FRAGMENT_NOT_SHOWING = PHONE_HMI_HEADER_ID_START + 5363;
    public static final int PF_DEVICE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5364;
    public static final int PF_INVALID_PROFILE = PHONE_HMI_HEADER_ID_START + 5365;
    public static final int PF_CHK_SCDRY_POPUP_DEVICE_ID = PHONE_HMI_HEADER_ID_START + 5366;
    public static final int PF_SCDRY_POPUP_ALREADY_SHOWING = PHONE_HMI_HEADER_ID_START + 5367;
    public static final int PSPH_CANCEL_POPUP_TRIGGERED = PHONE_HMI_HEADER_ID_START + 5368;
    public static final int PHONE_MAIN_ACTIVITY_ON_RECEIVE_VALUE = PHONE_HMI_HEADER_ID_START + 5369;
    public static final int PHONE_MAIN_ACTIVITY_ON_RECEIVE_NULL = PHONE_HMI_HEADER_ID_START + 5370;
    public static final int PF_SCDRY_POPUP_IS_ALREADY_SHOWING_SIZE = PHONE_HMI_HEADER_ID_START + 5371;
    public static final int PSPH_TIMER_COMPLETED = PHONE_HMI_HEADER_ID_START + 5372;
    public static final int PSPH_POPUP_EXIT_REASON = PHONE_HMI_HEADER_ID_START + 5373;
    public static final int PSPH_POPUP_CANCEL_RETURN = PHONE_HMI_HEADER_ID_START + 5374;
    public static final int PSPH_ON_POPUP_SHW_CMPLTD = PHONE_HMI_HEADER_ID_START + 5375;
    public static final int PSPH_ON_STATE_CHANGED = PHONE_HMI_HEADER_ID_START + 5376;
    public static final int PSPH_DISMISS_RECEIPT = PHONE_HMI_HEADER_ID_START + 5377;
    public static final int PSPH_EXCEPTION = PHONE_HMI_HEADER_ID_START + 5378;
    public static final int PSPH_REMOTE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5379;
    public static final int PSPH_RECEIPT = PHONE_HMI_HEADER_ID_START + 5380;
    public static final int PSPH_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5381;
    public static final int PSPH_PROFILE = PHONE_HMI_HEADER_ID_START + 5382;
    public static final int PSPH_ACTION = PHONE_HMI_HEADER_ID_START + 5383;
    public static final int PSPH_HANDLE_DEV_MNGR_CLICK = PHONE_HMI_HEADER_ID_START + 5384;
    public static final int PSPH_HANDLE_PRJN_CLICK = PHONE_HMI_HEADER_ID_START + 5385;
    public static final int PMA_PHONE_SCREEN_SHOWING = PHONE_HMI_HEADER_ID_START + 5386;
    public static final int PMA_PHONE_SCREEN_NOT_SHOWING = PHONE_HMI_HEADER_ID_START + 5387;
    public static final int PMA_PHONE_FRAGMENT_NULL = PHONE_HMI_HEADER_ID_START + 5388;
    public static final int PMBS_ACTIVE_PHONE_CHANGE = PHONE_HMI_HEADER_ID_START + 5389;
    public static final int PMBS_ACTIVE_PHONE = PHONE_HMI_HEADER_ID_START + 5390;
    public static final int PMBS_NO_PROJECTION_SUPPORT
            = PHONE_HMI_HEADER_ID_START + 5391;
    public static final int PMBS_IS_PHONE_SHOWING = PHONE_HMI_HEADER_ID_START + 5392;
    public static final int PMBS_IS_POPUP_SHOWING = PHONE_HMI_HEADER_ID_START + 5393;
    public static final int PMBS_DEVICE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5394;
    public static final int PMBS_CARET_UP = PHONE_HMI_HEADER_ID_START + 5395;
    public static final int PMBS_CARET_DOWN = PHONE_HMI_HEADER_ID_START + 5396;
    public static final int PMA_NOT_EXPECTED_VARIANT = PHONE_HMI_HEADER_ID_START + 5397;
    public static final int PSPH_POPUP_DISPLAY_STATUS = PHONE_HMI_HEADER_ID_START + 5398;
    public static final int BBF_ACTIVE_PHONE_CHANGE_TRIGGERED = PHONE_HMI_HEADER_ID_START + 5399;
    public static final int PMBS_PHONE_SCREEN_NOT_SHOWING = PHONE_HMI_HEADER_ID_START + 5400;
    public static final int PMA_TIMER_CANCEL = PHONE_HMI_HEADER_ID_START + 5401;
    public static final int PMA_TIMER_EXECUTED = PHONE_HMI_HEADER_ID_START + 5402;
    public static final int PMA_TIMER_CANCEL_RESUME = PHONE_HMI_HEADER_ID_START + 5403;
    public static final int DDP_NO_ACTIVE_PHONE = PHONE_HMI_HEADER_ID_START + 5404;
    public static final int ACTIVE_PHONE_FRM_DDP_NULL = PHONE_HMI_HEADER_ID_START + 5405;
    public static final int DDP_NO_PHONE_CONNECTED = PHONE_HMI_HEADER_ID_START + 5406;
    public static final int DDP_ACTIVE_DEVICE = PHONE_HMI_HEADER_ID_START + 5407;
    public static final int DDP_ACTIVE_DEVICE_FRM_DDP = PHONE_HMI_HEADER_ID_START + 5408;
    public static final int DDP_IS_MULTI_PHONE_ENABLED = PHONE_HMI_HEADER_ID_START + 5409;
    public static final int DDP_PRIMARY_DEVICE = PHONE_HMI_HEADER_ID_START + 5410;
    public static final int PMBS_SECONDARY_DEVICE = PHONE_HMI_HEADER_ID_START + 5411;
    public static final int PHONE_FAVOURITE_WIDGET_HFP_DEVICE_LIST_SERVICE
            = PHONE_HMI_HEADER_ID_START + 5412;
    public static final int PHONE_RECENT_WIDGET_HFP_DEVICE_LIST_SERVICE
            = PHONE_HMI_HEADER_ID_START + 5413;
    public static final int PH_PHONE_WIDGET_HFP_DEVICE_LIST_SERVICE
            = PHONE_HMI_HEADER_ID_START + 5414;
    public static final int DLF_DD_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 5415;
    public static final int DLA_PROFILE_STATUS_HFP =
            PHONE_HMI_HEADER_ID_START + 5416;
    public static final int DLA_PROFILE_STATUS_MEDIA =
            PHONE_HMI_HEADER_ID_START + 5417;
    public static final int DLA_PROFILE_LIST_POSITION_SIZE =
            PHONE_HMI_HEADER_ID_START + 5418;
    public static final int DEVICE_DATA_STATUS_DEVICE_ID_NULL =
            PHONE_HMI_HEADER_ID_START + 5419;
    public static final int DEVIEC_DATA_STATUS_LISTENER_NULL =
            PHONE_HMI_HEADER_ID_START + 5420;
    public static final int DD_STATUS_CHANGED_DEVICE_DATA =
            PHONE_HMI_HEADER_ID_START + 5421;
    public static final int DD_STATUS_CHANGED_DEVICE_DATA_NULL =
            PHONE_HMI_HEADER_ID_START + 5422;
    public static final int DLA_PROFILE_STATUS_DD =
            PHONE_HMI_HEADER_ID_START + 5423;
    public static final int DLF_DD_STATUS_ADAPTER_NULL =
            PHONE_HMI_HEADER_ID_START + 5424;
    public static final int DDP_DEVICE_DETAILS_VIEW_SIZE =
            PHONE_HMI_HEADER_ID_START + 5425;
    public static final int DDP_DEVICE_DETAILS_VIEW =
            PHONE_HMI_HEADER_ID_START + 5426;
    public static final int UPDATE_DEVICE_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5427;
    public static final int LIST_DATA = PHONE_HMI_HEADER_ID_START + 5428;
    public static final int DLA_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 5429;
    public static final int DLA_LIST_UPDATED = PHONE_HMI_HEADER_ID_START + 5430;
    public static final int LIST_DATA_HFP_PROFILE_STATUS = PHONE_HMI_HEADER_ID_START + 5431;
    public static final int CALL_VIEW_HANDLER_SET_CALLING_VISIBILITY_TEXT_SINGLE_CALL_CALL_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 5432;
    public static final int CALL_VIEW_HANDLER_SET_CALLING_VISIBILITY_TEXT
            = PHONE_HMI_HEADER_ID_START + 5433;
    public static final int CALL_VIEW_HANDLER_UPDATE_CALL_ENDED_INFO_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5434;
    public static final int CALL_VIEW_HANDLER_UPDATE_CALL_ENDED_INFO_NOT_CALL_TERMINATE_STATE
            = PHONE_HMI_HEADER_ID_START + 5435;
    public static final int CVH_UPDATE_CALL_ENDED_INFO_NOT_EIGHT_POINT_FOUR_OR_TEN_POINT_ONE
            = PHONE_HMI_HEADER_ID_START + 5436;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_PAIRD_LIST_CHNGD
            = PHONE_HMI_HEADER_ID_START + 5437;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_SORTED_LIST_CHNGD
            = PHONE_HMI_HEADER_ID_START + 5438;
    public static final int HOME_SUPPORT_STATUS
            = PHONE_HMI_HEADER_ID_START + 5439;
    public static final int RECENT_PRESENTER_GET_ACTIVE_PHONE_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 5441;
    public static final int RECENTS_MODEL_ACTIVE_PHONE_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 5442;
    public static final int RECENTS_MODEL_ACTIVE_PHONE_DEVICE_CONN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5443;
    public static final int DEVICEDATA_OR_PROFILEMAP_OBJECT_REFERENCE_NULL
            = PHONE_HMI_HEADER_ID_START + 5444;
    public static final int DEVICE_MODEL_OBJECT_REFERENCE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5445;
    public static final int RECENTS_MODEL_FETCH_RECENT_INDIVIDUAL_COUNT
            = PHONE_HMI_HEADER_ID_START + 5446;
    public static final int SWITCH_CON_POPUP_CURR_PROFILE
            = PHONE_HMI_HEADER_ID_START + 5447;
    public static final int CHECK_CONN_POPUP_ACTIVE_PROJ
            = PHONE_HMI_HEADER_ID_START + 5448;
    public static final int CHECK_CONN_POPUP_ACTIVE_PROJ_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 5449;
    public static final int CHECK_CONN_POPUP_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 5450;
    public static final int FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_DOWNLOAD_COMPLETE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5451;
    public static final int FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_DOWNLOAD_COMPLETE_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 5452;
    public static final int PHONE_HMI_PHONE_FAV_WIDGET_WIDTH_HEIGHT
            = PHONE_HMI_HEADER_ID_START + 5453;
    /**
     * variable to represent valid context in BottomBarFragment
     */
    public static final int PHONE_BOTTOM_BAR_FRAGMENT_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 5454;
    /**
     * variable to represent invalid context in BottomBarFragment
     */
    public static final int PHONE_BOTTOM_BAR_FRAGMENT_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 5455;
    public static final int PHONE_BOOK_MODEL_GET_EMERGENCY_NUMBERS_NON_EMPTY
            = PHONE_HMI_HEADER_ID_START + 5456;
    public static final int PH_DSLA_UPDATE_ENABLE_PROJECTION_PROPERTY
            = PHONE_HMI_HEADER_ID_START + 5457;
    public static final int PH_DSLA_UPDATE_SETTINGS_LIST_VIEW_HOLDER
            = PHONE_HMI_HEADER_ID_START + 5458;
    public static final int PH_DSLA_BINDVIEWHOLDER_ITEMID
            = PHONE_HMI_HEADER_ID_START + 5459;
    public static final int PSM_PAIRING_POPUP_RECEIPT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 5460;
    public static final int MPDPH_SHOW_POPUP
            = PHONE_HMI_HEADER_ID_START + 5461;
    public static final int MPDPH_SHOW_POPUP_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 5462;
    public static final int MPDPH_CANCEL_POPUP
            = PHONE_HMI_HEADER_ID_START + 5463;
    public static final int MPDPH_ONSTATE_CHANGED_DETAILS
            = PHONE_HMI_HEADER_ID_START + 5464;
    public static final int MAX_PAIRED_DEVICE_POPUP_ALREADY_SHOWN
            = PHONE_HMI_HEADER_ID_START + 5465;
    public static final int MPDPH_HANDLE_CLICK_YES
            = PHONE_HMI_HEADER_ID_START + 5466;
    public static final int MPDPH_HANDLE_CLICK_NO
            = PHONE_HMI_HEADER_ID_START + 5467;
    public static final int MPDPH_HANDLE_CLICK_YES_NEW_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5468;
    public static final int MPDPH_HANDLE_CLICK_NO_NEW_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5469;
    public static final int PHONE_BROADCAST_MAX_PAIRED_ACTION_RECEIVED
            = PHONE_HMI_HEADER_ID_START + 5470;
    public static final int MPDPH_CANCEL_POPUP_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 5471;
    public static final int MPDPH_CANCEL_POPUP_RECEIPT_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 5472;
    public static final int PHONE_HMI_PHONE_RECENT_WIDGET_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 5473;
    public static final int PHONE_HMI_PHONE_RECENT_WIDGET_WIDTH
            = PHONE_HMI_HEADER_ID_START + 5474;
    public static final int PHONE_HMI_PHONE_RECENT_WIDGET_HEIGHT
            = PHONE_HMI_HEADER_ID_START + 5475;
    public static final int PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_ON_CREATE_WIDTH
            = PHONE_HMI_HEADER_ID_START + 5476;
    public static final int PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_25_25_WIGDET
            = PHONE_HMI_HEADER_ID_START + 5477;
    public static final int PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_50_50_WIGDET
            = PHONE_HMI_HEADER_ID_START + 5478;
    public static final int PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_SET_WIDTH_HEIGHT
            = PHONE_HMI_HEADER_ID_START + 5479;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_LOAD_SCREEN_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5480;
    public static final int PHONE_HMI_PHONE_FAV_WIDGET_LOAD_SCREEN_CALL_COUNT
            = PHONE_HMI_HEADER_ID_START + 5481;
    public static final int PHONE_FAV_WIDGET_LOAD_SCREEN_CALL_DATA_LIST_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5482;
    public static final int PHONE_WIDGET_SINGLE_CALL_HIDE_VIEW_BALANK_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5483;
    public static final int PHONE_WIDGET_SINGLE_CALL_HIDE_VIEW_BALANK_GONE
            = PHONE_HMI_HEADER_ID_START + 5484;
    public static final int PHONE_FRAGMEMNT_SCREEN_RESOLUTION_NULL_TENPOINT_ONE_VARIENT
            = PHONE_HMI_HEADER_ID_START + 5485;
    public static final int PHONE_HMI_PHONE_FAV_RELOAD_SCREEN_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5486;
    public static final int PHONE_HMI_PHONE_WIDGET_MULTI_CALL_SET_WIDTH_HEIGHT
            = PHONE_HMI_HEADER_ID_START + 5488;
    public static final int PHONE_HMI_PHONE_WIDGET_RECENT_FRAGMENT_SET_WIDTH_HEIGHT
            = PHONE_HMI_HEADER_ID_START + 5489;
    public static final int PHONE_HMI_PHONE_WIDGET_FAVORITE_FRAGMENT_SET_WIDTH_HEIGHT
            = PHONE_HMI_HEADER_ID_START + 5490;
    public static final int PHONE_HMI_PHONE_WIDGET_MULTI_CALL_25_25_WIGDET
            = PHONE_HMI_HEADER_ID_START + 5491;
    public static final int PHONE_HMI_PHONE_WIDGET_MULTI_CALL_50_50_WIGDET
            = PHONE_HMI_HEADER_ID_START + 5492;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_RELOAD_SCREE_CALLLIST_NULL
            = PHONE_HMI_HEADER_ID_START + 5493;
    public static final int RECENT_WIDGET_FRAGMENT_RELOAD_SCREE_CALL_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 5494;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_RELOAD_SINGLE_CALL_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 5495;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_RELOAD_MULTI_CALL_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 5496;
    public static final int PHONE_WIDGET_MULTI_CALL_HIDE_VIEW_BALANK_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5497;
    public static final int FAVOURITE_CONTACTS_FRAGMENT_ON_TOUCH_INVALIDATE_TUNE_KNOB_SELECTION
            = PHONE_HMI_HEADER_ID_START + 5498;
    public static final int PHONE_WIDGET_MULTI_CALL_HIDE_VIEW_BALANK_GONE
            = PHONE_HMI_HEADER_ID_START + 5499;
    public static final int REMOVED_SIRI_VIEW_FROM_STATUS_BAR
            = PHONE_HMI_HEADER_ID_START + 5500;
    public static final int REMOVED_CALL_VIEW_FROM_STATUS_BAR
            = PHONE_HMI_HEADER_ID_START + 5501;
    public static final int ADDED_SIRI_VIEW_IN_STATUS_BAR
            = PHONE_HMI_HEADER_ID_START + 5502;
    public static final int PHONE_FRAGMENT_UPTEPF_DM_SWITCH_STATUS
            = PHONE_HMI_HEADER_ID_START + 5504;
    public static final int PHONE_FRAGMENT_UPTEPF_DM_SWITCH_NOT_REQUIRED
            = PHONE_HMI_HEADER_ID_START + 5505;
    public static final int PHONE_FRAGMENT_LOAD_SCREEN_CONNECTED_DEVICE_COUNT
            = PHONE_HMI_HEADER_ID_START + 5507;
    /**
     * variable to represent ispressed and isbrowseenter
     */
    public static final int PHONE_DSLA_ADAPTER_ISPRESSED_ISBROWSEENTER
            = PHONE_HMI_HEADER_ID_START + 5508;
    /**
     * variable to represent favorite index
     */
    public static final int PHONE_DSLA_ADAPTER_FAVORITE_INDEX
            = PHONE_HMI_HEADER_ID_START + 5509;
    /**
     * variable to represent last item index
     */
    public static final int PHONE_DSLA_ADAPTER_LAST_ITEM_INDEX
            = PHONE_HMI_HEADER_ID_START + 5510;
    /**
     * variable to represent contact list null
     */

    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_ONPAUSE_PBP_NULL
            = PHONE_HMI_HEADER_ID_START + 5511;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ONPAUSE_PBP_NULL
            = PHONE_HMI_HEADER_ID_START + 5512;
    public static final int PHONE_BOOK_FRAGMENT_CONTACT_LIST_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 5513;
    public static final int RECENT_LIST_FRAGMENT_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 5514;
    public static final int PHONE_RECENTS_LIST_FRAGMENT_SCROLL_STATE_DEFAULT
            = PHONE_HMI_HEADER_ID_START + 5515;
    public static final int RECENT_LIST_FRAGMENT_FLAG_STATUS
            = PHONE_HMI_HEADER_ID_START + 5516;
    public static final int RECENT_LIST_FRAGMENT_CHANGE_CALL_LIST
            = PHONE_HMI_HEADER_ID_START + 5517;
    public static final int PHONE_BOOK_MODEL_GET_PBAP_PROFILE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5519;
    public static final int PHONE_SSP_COMPLETED_PAIRING_PROGRESS
            = PHONE_HMI_HEADER_ID_START + 5520;
    public static final int PHONE_BOOK_MODEL_PBAP_CONN_CHANGED
            = PHONE_HMI_HEADER_ID_START + 5521;
    public static final int FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_LIST_CHANGED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5522;
    public static final int FAVORITE_CONTACTS_FRAGMENT_NOTIFY_CONTACTS_LIST_CHANGED_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 5523;
    public static final int PH_PSEL_NOTIFY_MARKET_TYPE_CHANGED_MARKET_TYPE
            = PHONE_HMI_HEADER_ID_START + 5525;
    public static final int PHONE_BOOK_MODEL_NEW_MARKET_TYPE
            = PHONE_HMI_HEADER_ID_START + 5526;
    public static final int PHONE_CONTACT_LIST_ADAPTER_WCS_SET_NEW_MARKET_TYPE =
            PHONE_HMI_HEADER_ID_START + 5528;
    public static final int PHONE_CONTACT_NUMBER_LIST_ADAPTER_SET_NEW_MARKET_TYPE =
            PHONE_HMI_HEADER_ID_START + 5529;
    public static final int DEVIC_DETAILS_MODEL_TUNE_KNOB_SUBSCRIPTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 5530;
    public static final int DDLPOPUP_SHOW_POPUP_POPUP_MANAGER_NULL
            = PHONE_HMI_HEADER_ID_START + 5531;
    public static final int DDLPOPUP_SHOW_POPUP_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 5532;
    public static final int PHONE_MENU_BAR_DEFAULT_PHONE_ICON
            = PHONE_HMI_HEADER_ID_START + 5536;
    public static final int PHONE_MENUBAR_OAGSC_ACTIVE_PHONE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5537;
    public static final int PHONE_MENUBAR_OAPC_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5538;
    public static final int PHONE_MENU_BAR_PHONE_ICON_CHANGED_WITH_SIG_STR_AND_DND =
            PHONE_HMI_HEADER_ID_START + 5539;
    public static final int MENU_BAR_SUPPORT_STATUS
            = PHONE_HMI_HEADER_ID_START + 5540;
    public static final int MENUBARSUPPORT_ONINITIALIZED_LISTENER_CALLED
            = PHONE_HMI_HEADER_ID_START + 5541;
    public static final int PH_RP_ADD_VIEW
            = PHONE_HMI_HEADER_ID_START + 5542;
    public static final int MENUBAR_SUPPORT_NULL_VALUE
            = PHONE_HMI_HEADER_ID_START + 5543;
    public static final int PMS_OAGSC_DEVICEDATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5544;
    public static final int PHONE_HMI_PHONE_RECENT_WIDGET_WIDTH_HEIGHT_INSIDE_LISTENER
            = PHONE_HMI_HEADER_ID_START + 5545;
    public static final int PH_DSLA_ITEM_TEXT
            = PHONE_HMI_HEADER_ID_START + 5546;
    /**
     * variable to represent adapter position
     */
    public static final int PHONE_DSLA_ADAPTER_POSITION
            = PHONE_HMI_HEADER_ID_START + 5547;
    public static final int PHONE_HMI_IS_GO_TO_DEVICE_MANAGER_SCREEN_ALREADY_DISPLAYED =
            PHONE_HMI_HEADER_ID_START + 5548;
    public static final int MPDPH_HANDLE_CLICK_YES_IS_WIRED
            = PHONE_HMI_HEADER_ID_START + 5549;
    public static final int MPDPH_HANDLE_CLICK_NO_IS_WIRED
            = PHONE_HMI_HEADER_ID_START + 5550;
    public static final int RECENT_WIDGET_FRAGMENT_RECENT_SET_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5551;
    public static final int RECENT_WIDGET_FRAGMENT_RECENT_GET_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5552;
    public static final int RECENT_WIDGET_FRAGMENT_FAV_SET_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5553;
    public static final int RECENT_WIDGET_FRAGMENT_FAV_GET_ACTIVE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5554;
    public static final int CLA_IS_CL_ACTIVITY_SHOWING = PHONE_HMI_HEADER_ID_START + 5556;
    public static final int CLA_SET_CL_ACTIVITY_SHOWING = PHONE_HMI_HEADER_ID_START + 5557;
    public static final int PHONE_CAR_LIFE_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 5561;
    public static final int CLA_SET_CL_ACTIVITY_FINISHED = PHONE_HMI_HEADER_ID_START + 5562;
    public static final int SSP_ONSTATE_CHANGED_DETAILS = PHONE_HMI_HEADER_ID_START + 5563;
    public static final int SSP_PAIRING_ACTION = PHONE_HMI_HEADER_ID_START + 5564;
    public static final int SSP_PAIRING_IS_USER_ACTION = PHONE_HMI_HEADER_ID_START + 5565;
    public static final int DDP_MAX_PAIR_POPUP_STATUS = PHONE_HMI_HEADER_ID_START + 5566;
    public static final int RECENT_WIDGET_FRAGMENT_IS_CP_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 5567;
    public static final int FAVORITE_WIDGET_FRAGMENT_IS_CP_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 5568;
    public static final int PFWF_ADD_CARPLAY_FAVORITE_WIDGET_FRAGMENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5570;
    public static final int PRWF_ADD_CARPLAY_RECENT_WIDGET_FRAGMENT_ENTRY
            = PHONE_HMI_HEADER_ID_START + 5571;
    public static final int PHU_IS_CP_WIDGET_NEEDED
            = PHONE_HMI_HEADER_ID_START + 5573;
    public static final int PSEL_NOTIFY_CP_RECENT_CHANGE
            = PHONE_HMI_HEADER_ID_START + 5574;
    public static final int PSEL_NOTIFY_CP_FAVORITE_CHANGE
            = PHONE_HMI_HEADER_ID_START + 5575;
    public static final int PSI_CP_FAVORITE_LIST
            = PHONE_HMI_HEADER_ID_START + 5576;
    public static final int PSI_CP_RECENT_LIST
            = PHONE_HMI_HEADER_ID_START + 5577;
    public static final int PSI_CP_CALL
            = PHONE_HMI_HEADER_ID_START + 5578;
    public static final int PCM_NOTIFY_CP_RECENT_CHANGED
            = PHONE_HMI_HEADER_ID_START + 5579;
    public static final int PCM_NOTIFY_CP_FAVORITE_CHANGED
            = PHONE_HMI_HEADER_ID_START + 5580;
    public static final int CRWF_ITEM_CLICKED
            = PHONE_HMI_HEADER_ID_START + 5581;
    public static final int CRWF_NOTIFY_CP_RECENT
            = PHONE_HMI_HEADER_ID_START + 5582;
    public static final int CFWF_ITEM_CLICKED
            = PHONE_HMI_HEADER_ID_START + 5583;
    public static final int CFWF_NOTIFY_CP_FAVORITE
            = PHONE_HMI_HEADER_ID_START + 5584;
    public static final int CPWA_VIEW_HOLDER_FAV_LIST
            = PHONE_HMI_HEADER_ID_START + 5585;
    public static final int CRWA_VIEW_HOLDER_FAV_LIST
            = PHONE_HMI_HEADER_ID_START + 5586;
    public static final int CFWA_VIEW_HOLDER_FAV_NAME
            = PHONE_HMI_HEADER_ID_START + 5587;
    public static final int CRWA_VIEW_HOLDER_GROUP_NAME
            = PHONE_HMI_HEADER_ID_START + 5588;
    public static final int CRWA_VIEW_HOLDER_SECOND_LINE_DETAILS
            = PHONE_HMI_HEADER_ID_START + 5589;
    public static final int PSI_CP_FAVORITE_LIST_PS_NULL
            = PHONE_HMI_HEADER_ID_START + 5590;
    public static final int PSI_CP_RECENT_LIST_PS_NULL
            = PHONE_HMI_HEADER_ID_START + 5591;
    public static final int PSI_CP_CALL_PS_NULL
            = PHONE_HMI_HEADER_ID_START + 5592;
    public static final int RLF_ON_SCROLL_DONE_SEVEN
            = PHONE_HMI_HEADER_ID_START + 5593;
    public static final int RLF_ON_SCROLL_DONE_EIGHT_POINT_FOUR
            = PHONE_HMI_HEADER_ID_START + 5594;
    public static final int CONTACT_INFO_FRAGMENT_ON_SCROLL_DONE_ENTRY_SEVEN
            = PHONE_HMI_HEADER_ID_START + 5595;

    public static final int PH_SBM_IS_PROJECTION_ON_TOP
            = PHONE_HMI_HEADER_ID_START + 5596;
    public static final int PH_SBM_IS_PROJECTION_SCREEN_SHOWING
            = PHONE_HMI_HEADER_ID_START + 5597;
    public static final int PH_SBM_PROJECTION_VISIBILITY_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 5598;
    public static final int PREVIOUS_CONNECTION_LOST_POPUP_DEVICE_TYPE
            = PHONE_HMI_HEADER_ID_START + 5599;
    public static final int DDH_DEVICE_INQUIRY_VEHICLE_MODEL
            = PHONE_HMI_HEADER_ID_START + 5600;
    public static final int PHONE_MAIN_ACTIVITY_CONFIGURATION_CHANGED_ENTRY =
            PHONE_HMI_HEADER_ID_START + 5601;
    public static final int PHONE_MAIN_ACTIVITY_RUNNABLE_ENTRY =
            PHONE_HMI_HEADER_ID_START + 5602;
    public static final int PHONE_MAIN_ACTIVITY_START_ROOT_UPDATE_ENTRY =
            PHONE_HMI_HEADER_ID_START + 5603;
    public static final int PHONE_MAIN_ACTIVITY_ON_ROOT_VIEW_UPDATE_ENTRY =
            PHONE_HMI_HEADER_ID_START + 5604;
    public static final int DSI_ON_SC_UNBINDCOMPLETE_STATUS = PHONE_HMI_HEADER_ID_START + 5605;
    public static final int PSI_ON_SC_UNBINDCOMPLETE_STATUS = PHONE_HMI_HEADER_ID_START + 5606;
    public static final int CDM_REINITVLAUE_ENTRY = PHONE_HMI_HEADER_ID_START + 5607;
    public static final int PCBMM_REBIND_SUCCESS_VALUE = PHONE_HMI_HEADER_ID_START + 5608;
    public static final int DSI_DEVICE_SERVICE_CONNECTED_STATUS = PHONE_HMI_HEADER_ID_START + 5609;
    public static final int DSI_BIND_ACTION_STATUS = PHONE_HMI_HEADER_ID_START + 5610;
    public static final int DSI_SERVICE_CONNECTED_STATUS = PHONE_HMI_HEADER_ID_START + 5611;
    public static final int PSI_BIND_ACTION_STATUS = PHONE_HMI_HEADER_ID_START + 5612;
    public static final int PFP_PHONEVIEWLIST_IS_NULL = PHONE_HMI_HEADER_ID_START + 5613;
    public static final int DDM_REINITVALUES_ENTRY = PHONE_HMI_HEADER_ID_START + 5614;
    public static final int SHORTCUT_ID = PHONE_HMI_HEADER_ID_START + 5615;
    public static final int SERVICE_BINDING_REQUEST_RECIEVED = PHONE_HMI_HEADER_ID_START + 5616;
    public static final int SHORTCUT_PROVIDER_RECIEVED_ACTION = PHONE_HMI_HEADER_ID_START + 5617;
    public static final int WIDGET_IDS = PHONE_HMI_HEADER_ID_START + 5618;
    public static final int DELETED_WIDGET_IDS = PHONE_HMI_HEADER_ID_START + 5619;
    public static final int PHONE_SHORTCUT_MANAGER_INSTANCE_CREATED = PHONE_HMI_HEADER_ID_START + 5620;
    public static final int PHONE_SHORTCUT_DATA_RESTORED = PHONE_HMI_HEADER_ID_START + 5623;
    public static final int PHONE_SHORTCUT_NAME_NULL = PHONE_HMI_HEADER_ID_START + 5626;
    public static final int ENABLE_DISABLE_SHORTCUT_DATA = PHONE_HMI_HEADER_ID_START + 5627;
    public static final int SHORTCUT_CLICKED = PHONE_HMI_HEADER_ID_START + 5629;
    public static final int SHORTCUT_NAME = PHONE_HMI_HEADER_ID_START + 5630;
    public static final int CREATE_SHORCUT_DATA = PHONE_HMI_HEADER_ID_START + 5631;
    public static final int UPDATE_WIDGET_DATA = PHONE_HMI_HEADER_ID_START + 5632;
    public static final int IS_SHORTCUT_ENABLED_DATA = PHONE_HMI_HEADER_ID_START + 5633;
    public static final int SHORTCUT_RECREATE_DATA = PHONE_HMI_HEADER_ID_START + 5634;
    public static final int DIAL_FEATURE_STATUS = PHONE_HMI_HEADER_ID_START + 5635;
    public static final int PARENT_DEVICE_CONNECTED = PHONE_HMI_HEADER_ID_START + 5636;
    public static final int PARENT_CONTACT_AVAILABLE_STATUS = PHONE_HMI_HEADER_ID_START + 5637;
    public static final int RECREATION_PENDING_STATUS = PHONE_HMI_HEADER_ID_START + 5638;
    public static final int SHORTCUT_MANAGER_DEVICE_CONNECTED = PHONE_HMI_HEADER_ID_START + 5639;
    public static final int SHORTCUT_MANAGER_DEVICE_DISCONNECTED = PHONE_HMI_HEADER_ID_START + 5640;
    public static final int CONTACTS_DOWNLOADED_SHORTCUT_DATA = PHONE_HMI_HEADER_ID_START + 5641;
    public static final int SHORTCUT_MANAGER_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5642;
    public static final int ENABLE_OR_DISABLE_SHORTCUT = PHONE_HMI_HEADER_ID_START + 5643;
    public static final int SHORTCUT_MANAGER_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5644;
    public static final int SHORTCUT_MANAGER_DEVICE_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5645;
    public static final int CONTACT_INFO_SHORTCUT_ID = PHONE_HMI_HEADER_ID_START + 5646;
    public static final int CONTACT_LIST_FRAGMENT_SHORTCUT_ID = PHONE_HMI_HEADER_ID_START + 5647;
    public static final int CONTACT_LIST_FRAGMENT_PORTRAIT_SHORTCUT_ID = PHONE_HMI_HEADER_ID_START + 5648;
    public static final int CONTACT_LIST_CONSTATNT_SEARCH_SHORTCUT_ID = PHONE_HMI_HEADER_ID_START + 5649;
    public static final int SHORTCUT_RESTORATION_NAME = PHONE_HMI_HEADER_ID_START + 5650;
    public static final int SHORTCUT_RECREATION_STATUS = PHONE_HMI_HEADER_ID_START + 5651;
    public static final int SHORTCUT_DATA_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 5653;
    public static final int SHORTCUT_ID_NULL = PHONE_HMI_HEADER_ID_START + 5654;
    public static final int SHORTCUT_IDS_NULL = PHONE_HMI_HEADER_ID_START + 5655;
    public static final int SHORTCUT_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 5656;
    public static final int PHONE_HMI_PHN_UTIL_GET_FORMATTED_COUNTRY_CODE =
            PHONE_HMI_HEADER_ID_START + 5657;
    public static final int PHONE_UTILITY_NUM_PARSE_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 5658;
    public static final int PHONE_HMI_PHN_UTIL_CONTACT_NUMBER_FROM_REGION =
            PHONE_HMI_HEADER_ID_START + 5659;
    public static final int PHONE_HMI_PHN_UTIL_ISO_CODE
            = PHONE_HMI_HEADER_ID_START + 5660;
    public static final int PHONE_HMI_PHN_UTIL_CONTACT_NUMBER_ASYOUTYPE =
            PHONE_HMI_HEADER_ID_START + 5661;
    public static final int PHONE_HMI_PHN_UTIL_ISO_CODE_FROM_COUNTRY =
            PHONE_HMI_HEADER_ID_START + 5662;
    public static final int PHONE_UTILITY_AS_YOU_TYPE_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 5663;
    public static final int IMS_APPLICATION_RELOAD_NECESSARY =
            PHONE_HMI_HEADER_ID_START + 5664;
    public static final int IMS_MENUBAR_RELOAD_NECESSARY =
            PHONE_HMI_HEADER_ID_START + 5665;
    public static final int APPLICATIONSUPPORT_ONINITIALIZED_LISTENER_CALLED =
            PHONE_HMI_HEADER_ID_START + 5666;
    public static final int APPLICATION_BAR_SUPPORT_STATUS =
            PHONE_HMI_HEADER_ID_START + 5667;
    public static final int APPLICATION_SUPPORT_NULL_VALUE =
            PHONE_HMI_HEADER_ID_START + 5668;
    public static final int RESOURCE_NAME_IS_NULL =
            PHONE_HMI_HEADER_ID_START + 5670;
    public static final int CONNECTION_LOST_POPUP_STATE_CHANGE_PARAM
            = PHONE_HMI_HEADER_ID_START + 5671;
    public static final int CONNECTION_LOST_POPUP_CANCEL_POPUP
            = PHONE_HMI_HEADER_ID_START + 5672;
    public static final int CONNECTION_LOST_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 5673;
    public static final int CONNECTION_LOST_POPUP_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 5674;
    public static final int CONNECTION_LOST_POPUP_INVALID_ID
            = PHONE_HMI_HEADER_ID_START + 5675;
    public static final int CONNECTION_LOST_SHOW_POPUP_INTENT_NULL
            = PHONE_HMI_HEADER_ID_START + 5676;
    public static final int DLF_SET_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 5677;
    public static final int DLF_GET_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 5678;
    public static final int PFWF_ONPAUSE_CALL_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5679;
    public static final int PFWF_SET_USER_VISIBLE_WIDGET_IS_NOT_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5680;
    public static final int PFWF_SETUSERVISIBLE_CALL_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5681;
    public static final int PFWF_LOADSCREEN_CALL_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5682;
    public static final int PFWF_LOADSCREEN_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5683;
    public static final int PFWF_LOADSCREEN_WIDGET_IS_NOT_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5684;
    public static final int PRWF_ONPAUSE_CALL_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5685;
    public static final int PRWF_SET_USER_VISIBLE_WIDGET_IS_NOT_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5686;
    public static final int PRWF_SETUSERVISIBLE_CALL_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5687;
    public static final int PRWF_LOADSCREEN_CALL_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5688;
    public static final int PRWF_LOADSCREEN_WIDGET_SHOWN_STATUS
            = PHONE_HMI_HEADER_ID_START + 5689;
    public static final int PRWF_LOADSCREEN_WIDGET_IS_NOT_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5690;
    public static final int PRWF_LOADSCREEN_MULTI_CALL_WIDGET_IS_NOT_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5691;
    public static final int PFWF_LOADSCREEN_MULTI_CALL_WIDGET_IS_NOT_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 5692;
    public static final int PBM_ON_PROJECTION_SCREEN_SHOWING
            = PHONE_HMI_HEADER_ID_START + 5693;
    public static final int NO_PHONE_CONNECTED_POPUP_RECEIPT_NO
            = PHONE_HMI_HEADER_ID_START + 5694;
    public static final int NO_PHONE_CONNECTED_POPUP_LISTVIEW_GETVIEW
            = PHONE_HMI_HEADER_ID_START + 5695;
    public static final int NO_PHONE_CONNECTED_POPUP_CANCEL_POPUP
            = PHONE_HMI_HEADER_ID_START + 5696;
    public static final int NO_PHONE_CONNECTED_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 5697;
    public static final int NO_PHONE_CONNECTED_POPUP_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 5698;
    public static final int NO_PHONE_CONNECTED_POPUP_INVALID_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 5699;
    public static final int NO_PHONE_CONNECTED_POPUP_ON_RECEIVE
            = PHONE_HMI_HEADER_ID_START + 5700;
    public static final int NO_PHONE_CONNECTED_POPUP_ON_RECEIVE_INVALID
            = PHONE_HMI_HEADER_ID_START + 5701;
    public static final int PHONE_SHORTCUT_MNGR_SHOW_POPUP_FOR_NO_PHONE_CONNECTED_RECEIPT_ID
            = PHONE_HMI_HEADER_ID_START + 5702;
    public static final int NO_PHONE_IS_CONNECTED_POPUP_INVALID_ID
            = PHONE_HMI_HEADER_ID_START + 5703;
    public static final int SHORTCUT_MGR_FIRST_DEVICE_DISCONNECTED
            = PHONE_HMI_HEADER_ID_START + 5704;
    public static final int SHORTCUT_MGR_FIRST_DEVICE_CONNECTED
            = PHONE_HMI_HEADER_ID_START + 5705;
    public static final int SHORTCUT_MGR_DEVICE_DISCONNECTED_ACTIVE_DEVICE_SHORTCUT_LIST
            = PHONE_HMI_HEADER_ID_START + 5706;
    public static final int SHORTCUT_MGR_DEVICE_CONNECTED_ACTIVE_DEVICE_SHORTCUT_LIST
            = PHONE_HMI_HEADER_ID_START + 5707;
    public static final int SHORTCUT_CLICKED_NO_PHONE_CONNECTED
            = PHONE_HMI_HEADER_ID_START + 5708;
    public static final int SHORTCUT_NO_PHONE_CONNECTED_POPUP_MANAGER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5709;
    public static final int SHORTCUT_NO_PHONE_CONNECTED_COMPLETE_ID
            = PHONE_HMI_HEADER_ID_START + 5710;
    public static final int SHORTCUT_NO_PHONE_CONNECTED_POPUP_INVALID_ID
            = PHONE_HMI_HEADER_ID_START + 5711;
    public static final int SHORTCUT_NO_PHONE_CONNECTED_POPUP_STATE_CHANGE_PARAM
            = PHONE_HMI_HEADER_ID_START + 5712;
    public static final int SHORTCUT_NO_PHONE_CONNECTED_POPUP_REMOTE_VIEW_BUTTON
            = PHONE_HMI_HEADER_ID_START + 5713;
    public static final int SNPC_HANDLER_REMOTE_VIEW_TEXT_REMOTE_VIEWS_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5714;
    public static final int SNPC_POPUP_HANDLER_SHOW_POPUP_CONTEXT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5715;
    public static final int SNPC_POPUP_HANDLER_SHOW_POPUP_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 5716;
    public static final int SHORTCUT_MGR_DEVICE_CONNECTED_PAIRED_DEVICE_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 5717;
    public static final int NO_PHONE_CONNECTED_POPUP_REMOTE_VIEW_BUTTON_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 5718;
    public static final int PH_DDM_SET_PHONE_SCREEN_SHOWING_STATUS
            = PHONE_HMI_HEADER_ID_START + 5719;
    public static final int PH_DDM_IS_PHONE_SCREEN_SHOWING_STATUS
            = PHONE_HMI_HEADER_ID_START + 5720;
    public static final int PH_PF_SHOW_STATUS
            = PHONE_HMI_HEADER_ID_START + 5722;
    public static final int PH_PF_NOT_EIGHT_POINT_FOUR
            = PHONE_HMI_HEADER_ID_START + 5723;
    public static final int KEYPAD_FRAGMENT_ON_START_ACTIVEDEVICE
            = PHONE_HMI_HEADER_ID_START + 5724;
    public static final int KEYPAD_FRAGMENT_ON_START_AUDIO_STATE
            = PHONE_HMI_HEADER_ID_START + 5725;
    public static final int DEVICE_DETAILS_PRESENTER_SHOW_CONFIRMATION_POPUP_DEVICE_DATA =
            PHONE_HMI_HEADER_ID_START + 5726;
    public static final int PHONE_BOOK_BASE_FRAGMENT_CHNG_SCRN_INVALID_ENTRYTYPE
            = PHONE_HMI_HEADER_ID_START + 5727;
    public static final int PHONE_BOOK_BASE_FRAGMENT_CHNG_SCRN_BUNDLE_NULL
            = PHONE_HMI_HEADER_ID_START + 5728;
    public static final int PHONE_BOOK_BASE_FRAGMENT_CHNG_SCRN_ENTRYTYPE
            = PHONE_HMI_HEADER_ID_START + 5729;
    public static final int DSI_GET_PAIRED_MAP_BT_OFF = PHONE_HMI_HEADER_ID_START + 5730;
    public static final int DDP_PAIRED_LIST_CHANGED = PHONE_HMI_HEADER_ID_START + 5731;
    public static final int DLF_SORTED_LIST_CHANGED = PHONE_HMI_HEADER_ID_START + 5732;
    public static final int DDM_GET_DEVICE_LIST = PHONE_HMI_HEADER_ID_START + 5733;
    public static final int DDP_ON_APP_STOP_MAX_PAIR_STATUS
            = PHONE_HMI_HEADER_ID_START + 5734;
    public static final int DDP_ON_APP_STOP_NEW_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 5735;
    public static final int RECENT_WIDGET_FRAGMENT_NOTIFY_RECENTS_LIST_AVAIL_ACTIVE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 5737;
    public static final int DSEL_DEVICE_DATA_STATUS_CHANGED_DEV_DATA
            = PHONE_HMI_HEADER_ID_START + 5737;
    public static final int PH_SBM_ADD_SIRI_STATUS
            = PHONE_HMI_HEADER_ID_START + 5738;
    public static final int SHORTCUT_DISPLAY_NAME_UPDATED
            = PHONE_HMI_HEADER_ID_START + 5739;
    public static final int CONTACT_ENTRY_OBJECT_REFERENCE_NULL
            = PHONE_HMI_HEADER_ID_START + 5742;
    public static final int CONFERENCE_CALL_TERMINATTED_STATUS
            = PHONE_HMI_HEADER_ID_START + 5743;
    public static final int DDM_NO_PHONE_POPUP_GET_STATUS = PHONE_HMI_HEADER_ID_START + 5744;
    public static final int DDM_NO_PHONE_POPUP_SET_STATUS = PHONE_HMI_HEADER_ID_START + 5745;
    public static final int DIF_DISCOVERY_FINISHED_FOUND_DEVICE_LIST
            = PHONE_HMI_HEADER_ID_START + 5746;
    public static final int DIF_DEVICE_FOUND_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 5747;
    public static final int DDF_DISCOVERY_FINISHED_DEVICE_FOUND
            = PHONE_HMI_HEADER_ID_START + 5748;
    public static final int PH_ABC_KEYCODE_REGISTER_ACTION
            = PHONE_HMI_HEADER_ID_START + 5749;
    public static final int SEARCH_FRAGMENT_UNBIND_SERVICE
            = PHONE_HMI_HEADER_ID_START + 5750;
    public static final int KEYBOARD_SERVICE_UN_BINDED
            = PHONE_HMI_HEADER_ID_START + 5751;
    public static final int PH_ABC_UNBIND_SERVICE
            = PHONE_HMI_HEADER_ID_START + 5752;
    public static final int PH_ABC_ON_SERVICE_CONNECTED
            = PHONE_HMI_HEADER_ID_START + 5753;
    public static final int PH_ABC_ON_SERVICE_DISCONNECTED
            = PHONE_HMI_HEADER_ID_START + 5754;
    public static final int DDF_DISCOVERY_FINISHED_DEVICE_NOT_FOUND
            = PHONE_HMI_HEADER_ID_START + 5755;
    public static final int PH_DDM_UPDATE_CONNECTED_DEVICES_DEVICEID
            = PHONE_HMI_HEADER_ID_START + 5756;
    public static final int PH_DDM_UPDATE_CONNECTED_DEVICES_PROFILE_TYPE_STATUS
            = PHONE_HMI_HEADER_ID_START + 5757;
    public static final int PH_DDM_UPDATE_CONNECTED_DEVICES_DATA
            = PHONE_HMI_HEADER_ID_START + 5758;
    public static final int PH_DDM_UPDATE_CONNECTED_DEVICES_SIZE
            = PHONE_HMI_HEADER_ID_START + 5759;
    public static final int PH_DSI_GET_CONNECTED_DEVICE_SERVICE
            = PHONE_HMI_HEADER_ID_START + 5760;
    public static final int PH_DDM_GET_CONNECTED_DEVICES_PROFILE
            = PHONE_HMI_HEADER_ID_START + 5761;
    public static final int PH_DDM_GET_CONNECTED_DEVICES_SIZE
            = PHONE_HMI_HEADER_ID_START + 5762;
    public static final int PH_DDM_GET_CONNECTED_DEVICES_DATA_FINAL
            = PHONE_HMI_HEADER_ID_START + 5764;
    public static final int PH_DDM_ON_FAVORITE_LIST_CHANGED
            = PHONE_HMI_HEADER_ID_START + 5765;
    public static final int PH_DDM_ON_SORTED_LIST_CHANGED
            = PHONE_HMI_HEADER_ID_START + 5766;
    public static final int PH_DDM_UPDATE_PAIRED_LIST_ON_DEVICE_DATA_CHNGD
            = PHONE_HMI_HEADER_ID_START + 5767;
    public static final int PH_DEVICE_DETAILS_MODEL_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 5768;
    public static final int PH_DEVICE_DETAILS_MODEL_UPDATE_CONNECTED_DEVICE_LIST
            = PHONE_HMI_HEADER_ID_START + 5771;
    public static final int DEVICE_INQUIRY_FRAGMENT_DD_POPUP_CALLED
            = PHONE_HMI_HEADER_ID_START + 5772;
    public static final int DEVICE_INQUIRY_FRAGMENT_JUDGEMENT_TYPE_AND_STATE
            = PHONE_HMI_HEADER_ID_START + 5773;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_CREATE_DD_STATE
            = PHONE_HMI_HEADER_ID_START + 5774;
    public static final int DIF_STOP_PAIRING_STATUS_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 5775;
    public static final int DIF_DISCOVERY_FINISHED_DD_RESTRICTED
            = PHONE_HMI_HEADER_ID_START + 5776;
    public static final int DIF_DISCOVERY_FINISHED_DD_NOT_RESTRICTED
            = PHONE_HMI_HEADER_ID_START + 5777;
    public static final int RECENT_WIDGET_FRAGMENT_NOTIFY_ZERO_RECENT_RCVD_ID
            = PHONE_HMI_HEADER_ID_START + 5778;
    public static final int RECENT_WIDGET_FRAGMENT_NOTIFY_ZERO_RECENT_AVAIL_ACTIVE_ID
            = PHONE_HMI_HEADER_ID_START + 5779;
    public static final int MFLPH_OR_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 5780;
    public static final int BBF_ACDDF_FRGMNT_NOT_ATTACHED = PHONE_HMI_HEADER_ID_START + 5781;
    public static final int PSEL_NFV_FVRTS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5782;
    public static final int PCH_SRVT_IDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5783;
    public static final int PCH_SRVT_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5784;
    public static final int PCH_PCR_INVALID_ACTION = PHONE_HMI_HEADER_ID_START + 5785;
    public static final int PCH_PCR_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 5786;
    public static final int CLAP_GSDT_MCONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5787;
    public static final int CLAP_USRV_CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5788;
    public static final int CLAP_OC_CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5789;
    public static final int CLAP_OC_CNTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5790;
    public static final int CLAP_OC_CNTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5791;
    public static final int CLAP_OTIC_CONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5792;
    public static final int CLAP_OT_MLAYOUT_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 5793;
    public static final int CLAP_OT_MLAYOUT_PRNT_NULL = PHONE_HMI_HEADER_ID_START + 5794;
    public static final int CLAP_OT_MEMERGENCY_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 5795;
    public static final int CLAP_OT_MTOW_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 5796;
    public static final int CLAP_HTTE_MIS_DIAL_AVLBLE_FALSE = PHONE_HMI_HEADER_ID_START + 5797;
    public static final int CLAP_HFT_MIS_DIAL_AVLBLE_FALSE = PHONE_HMI_HEADER_ID_START + 5798;
    public static final int CLAP_HPLT_MIS_DIAL_AVLBLE_FALSE = PHONE_HMI_HEADER_ID_START + 5799;
    public static final int CLAP_ILSH_MCONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5800;
    public static final int CLAP_OCIC_CNTCT_DATA_OR_MCNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5801;
    public static final int CLAP_OCIC_CONTACT_DATA_OR_MCNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5802;
    public static final int CLAP_OCIC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5803;
    public static final int CLAP_OEIC_CONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5804;
    public static final int CLAP_OESC_CONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5805;
    public static final int PBR_OR_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5806;
    public static final int PBR_HBR_CONTEXT_OR_SHRTCT_LIST_EMPTY_OR_NULL
            = PHONE_HMI_HEADER_ID_START + 5807;
    public static final int PBR_HM_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 5808;
    public static final int PBR_HM_HASHMAP_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 5809;
    public static final int PWF_AHF_HEADER_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5810;
    public static final int PWF_SDD_PAIRED_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5811;
    public static final int PWF_SDD_MDVC_DETAILS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5812;
    public static final int PWF_ADWF_MWDGT_HEADER_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5813;
    public static final int PWF_ARWF_MWDGT_HEADER_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5814;
    public static final int PWF_AFWF_MWDGT_HEADER_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5815;
    public static final int PWF_OPDLC_DVC_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5816;
    public static final int PWF_ICSC_PHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5817;
    public static final int PWF_LS_CALL_DATA_LIST_VALUE_NULL_OR_EMPTY
            = PHONE_HMI_HEADER_ID_START + 5818;
    public static final int PWF_HM_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 5819;
    public static final int PWF_HM_UNHANDLED_TYPE = PHONE_HMI_HEADER_ID_START + 5820;
    public static final int ICH_OSC_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 5821;
    public static final int ICH_OSC_ACTIVITY_NULL = PHONE_HMI_HEADER_ID_START + 5822;
    public static final int RCDH_OR_INVALID_ACTION = PHONE_HMI_HEADER_ID_START + 5823;
    public static final int RCDH_OR_INVALID_RECEIPT = PHONE_HMI_HEADER_ID_START + 5824;
    public static final int NPCPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5825;
    public static final int NPCPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5826;
    public static final int DWF_OCV_DVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5827;
    public static final int DDPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5828;
    public static final int DDPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5829;
    public static final int DDPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5830;
    public static final int DDPH_ODDSC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5831;
    public static final int SBM_IDHE_CALLDATA_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 5832;
    public static final int SBM_IDHE_CALLDATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5833;
    public static final int ECADPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5836;
    public static final int ECADPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5837;
    public static final int ECADPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5838;
    public static final int ECADPH_SRVB_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5839;
    public static final int ECADPH_CP_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5840;
    public static final int ECADPH_OR_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 5841;
    public static final int ICM_AMPIC_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5842;
    public static final int ICM_AMPIC_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 5843;
    public static final int ICM_CSC_MCALL_IDS_TO_TERMINATE_NULL = PHONE_HMI_HEADER_ID_START + 5844;
    public static final int ICM_CSC_CALLDATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5845;
    public static final int ICM_RUN_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 5846;
    public static final int ICM_ICTD_WAITING_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 5847;
    public static final int PBDPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5848;
    public static final int PBDPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5849;
    public static final int PBDPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5850;
    public static final int PBDPH_SRIB_REMOTE_VIEW_OR_DRAWABLE_NULL = PHONE_HMI_HEADER_ID_START + 5851;
    public static final int PBDPH_SRVB_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5852;
    public static final int PBDPH_SRVB_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5853;
    public static final int PBDPH_OR_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 5854;
    public static final int PBDPH_DP_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5855;
    public static final int PAM_GPAPD_PHN_LAST_MODE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5856;
    public static final int PAM_GPAPD_PRSNL_ACCNT_CRSR_NULL = PHONE_HMI_HEADER_ID_START + 5857;
    public static final int PAM_GPAPD_SCONTENT_RESOLVER_NULL = PHONE_HMI_HEADER_ID_START + 5858;
    public static final int PAM_SPAD_SCONTENT_RESOLVER_NULL = PHONE_HMI_HEADER_ID_START + 5859;
    public static final int PAM_PJD_JSON_ARRAY_NULL = PHONE_HMI_HEADER_ID_START + 5860;
    public static final int DWDPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5861;
    public static final int DWDPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5862;
    public static final int DWDPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5863;
    public static final int DWDPH_ODDSC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5864;
    public static final int SCDDF_OCV_MDVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5865;
    public static final int SCDDF_DD_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5866;
    public static final int SCDDF_STLS_LAYOUT_NULL = PHONE_HMI_HEADER_ID_START + 5867;
    public static final int PMM_OPOPYP_MPHN_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 5868;
    public static final int PMM_OPOPNP_MPHN_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 5869;
    public static final int HCP_AHCSCL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5870;
    public static final int HCP_RHCSCL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5871;
    public static final int HCP_OSL_HARD_CONTROLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5872;
    public static final int HCP_OSR_HARD_CONTROLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5873;
    public static final int HCP_OBE_HARD_CONTROLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5874;
    public static final int KBF_SUVH_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5875;
    public static final int KBF_CSC_MKEYPAD_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5876;
    public static final int KBF_GCSCFTPOP_MKEYPAD_FRGMNT_PORTRAIT_NULL = PHONE_HMI_HEADER_ID_START + 5877;
    public static final int KBF_SKCO_MKEYPAD_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5878;
    public static final int KBF_SKCOFTPOP_MKEYPAD_FRGMNT_PORTRAIT_NULL = PHONE_HMI_HEADER_ID_START + 5879;
    public static final int DFNSPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5880;
    public static final int DFNSPH_OHSC_MDVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5881;
    public static final int PBBF_DF_GET_ARGMNTS_NULL = PHONE_HMI_HEADER_ID_START + 5882;
    public static final int PBBF_OPS_MPHNBOOK_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5883;
    public static final int PBBF_OPUS_MPHNBOOK_FRGMNT_NUL = PHONE_HMI_HEADER_ID_START + 5884;
    public static final int PBBF_HM_PHNBOOK_BASE_FRGMNT_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 5885;
    public static final int DCMF_OCV_DVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5886;
    public static final int DCMF_OVC_MDVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5887;
    public static final int DCMF_OSC_DVC_SETTINGS_PRSNTR_MDVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5888;
    public static final int SRPH_DCP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5889;
    public static final int SRPH_DCP_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5890;
    public static final int SPPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5891;
    public static final int SPPH_SRVT_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 5892;
    public static final int EETPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5893;
    public static final int EETPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5894;
    public static final int EETPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5895;
    public static final int DSI_GDS_MDVC_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 5896;
    public static final int CVH_CHS_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5897;
    public static final int CVH_AH_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5898;
    public static final int CVH_AH_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5899;
    public static final int CVH_AHCPC_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5900;
    public static final int CVH_AHCPC_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5901;
    public static final int CVH_UHOCIC_SCALL_DTLS_PRSNTR_OR_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5902;
    public static final int CVH_UHCPCOCIC_SCALL_DTLS_PRSNTR_OR_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5903;
    public static final int CVH_ATTP_SCALL_DTLS_PRSNTR_OR_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5904;
    public static final int CVH_ATTP_SCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5905;
    public static final int CVH_AM_SCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5906;
    public static final int CVH_AEC_SCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5907;
    public static final int CVH_SSCVD_ONE_OF_THE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 5908;
    public static final int CVH_CATSC_CALL_DATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 5911;
    public static final int CVH_IDS_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5913;
    public static final int CVH_CATS_CALL_DATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 5914;
    public static final int CVH_CATS_SCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5915;
    public static final int CVH_CMS_SCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5916;
    public static final int CVH_UCMS_MTG_BTTN_CALL_MUTE_NULL = PHONE_HMI_HEADER_ID_START + 5917;
    public static final int CVH_US_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5918;
    public static final int CVH_CDU_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5919;
    public static final int CVH_CDU_DVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 5920;
    public static final int CVH_CDU_CALL_DATA_OR_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5921;
    public static final int CVH_IFSV_OTHER_ENTRY_TYPE = PHONE_HMI_HEADER_ID_START + 5923;
    public static final int CVH_IFSV_NO_CONTACT_ID = PHONE_HMI_HEADER_ID_START + 5924;
    public static final int CVH_IFSV_PHNBOOK_IS_NOT_AVLBL_YET = PHONE_HMI_HEADER_ID_START + 5925;
    public static final int CVH_IFSV_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5926;
    public static final int CVH_IFSV_MCALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5927;
    public static final int CVH_IFSV_MIMG_VIEW_FVRT_STATUS_NULL = PHONE_HMI_HEADER_ID_START + 5928;
    public static final int CVH_US_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5929;
    public static final int CVH_UACI_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5930;
    public static final int CVH_UACI_MTXT_VIEW_CONTACT_NAME_NULL = PHONE_HMI_HEADER_ID_START + 5931;
    public static final int CVH_BSU_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5934;
    public static final int CVH_CSH_CALLER_INFO_NULL = PHONE_HMI_HEADER_ID_START + 5935;
    public static final int CVH_CSA_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5936;
    public static final int CVH_CKSD_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5937;
    public static final int CVH_RBD_STATE_TRMNTD_HOLD_BTTN_NULL = PHONE_HMI_HEADER_ID_START + 5938;
    public static final int CVH_RBD_CALL_DATA_NULL_HOLD_BTTN_NULL = PHONE_HMI_HEADER_ID_START + 5939;
    public static final int CVH_CTS_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5940;
    public static final int CVH_EAB_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5941;
    public static final int CVH_EAKB_HOLD_BUTTON_NULL = PHONE_HMI_HEADER_ID_START + 5942;
    public static final int CVH_SCD_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5943;
    public static final int CVH_SMCV_WDGT_TRANSFER_NULL = PHONE_HMI_HEADER_ID_START + 5944;
    public static final int CVH_SMCV_PHN_TRANSFER_NULL = PHONE_HMI_HEADER_ID_START + 5945;
    public static final int CVH_SMCV_PHONE_TRANSFER_NULL = PHONE_HMI_HEADER_ID_START + 5946;
    public static final int NPCPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5947;
    public static final int NPCPH_CP_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5948;
    public static final int PMPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5949;
    public static final int PMPH_SP_EXT_POPUP_REQINFO_NULL = PHONE_HMI_HEADER_ID_START + 5950;
    public static final int PMPH_PCPOPRI_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5951;
    public static final int PMPH_PPOPRI_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5952;
    public static final int PMPH_SRVB_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5953;
    public static final int PMPH_SRVB_MCONTEXT_OR_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5954;
    public static final int PMPH_HPNP_SPWR_MODE_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5955;
    public static final int PMPH_HPYP_SPWR_MODE_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5956;
    public static final int RTDETPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 5957;
    public static final int RTDETPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5958;
    public static final int RTDETPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 5959;
    public static final int RTDETPH_CP_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5960;
    public static final int PMS_SRU_INTERFACE_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 5963;
    public static final int CVH_UTCS_PHNBOOK_NOT_AVLBL_YET = PHONE_HMI_HEADER_ID_START + 5964;
    public static final int CVH_LHCTS_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5966;
    public static final int CVH_GCP_NUMB_DTLS_LIST_OR_NUMB_DTLS_PHN_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 5967;
    public static final int CVH_GCP_NUMB_DTLS_NULL = PHONE_HMI_HEADER_ID_START + 5968;
    public static final int CVH_UFCD_PHNBOOK_OR_FVRT_CNTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5969;
    public static final int CVH_AFC_CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 5970;
    public static final int CVH_AFC_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 5971;
    public static final int CVH_AFC_CALLDATA_NULL_OR_CALL_IS_CONFERENCE = PHONE_HMI_HEADER_ID_START + 5972;
    public static final int CVH_AFC_CALLDATA_LIST_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 5973;
    public static final int CVH_SFS_SELECTED_CHILD_POSITION_ITEM_NULL = PHONE_HMI_HEADER_ID_START + 5974;
    public static final int CVH_SFS_SELECTED_FVRT_NULL = PHONE_HMI_HEADER_ID_START + 5975;
    public static final int CVH_SFS_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 5976;
    public static final int CVH_SFS_CONTACT_ENTRY_NULL = PHONE_HMI_HEADER_ID_START + 5977;
    public static final int CLFP_SCMT_CNTCT_LIST_FRGMNT_PORTRAIT_NULL = PHONE_HMI_HEADER_ID_START + 5978;
    public static final int RBF_SUVH_MRCNTS_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE = PHONE_HMI_HEADER_ID_START + 5979;
    public static final int RBF_OPS_MRCNTS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5980;
    public static final int RBF_OPUS_MRCNTS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 5981;
    public static final int RBF_RCIS_MRCNTS_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE = PHONE_HMI_HEADER_ID_START + 5982;
    public static final int PBM_SPDS_MPHN_SRVC_INTRFCE_NULL = PHONE_HMI_HEADER_ID_START + 5983;
    public static final int PBM_VRSC_MVR_CHANGE_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 5984;
    public static final int PBM_SPL_MPOPUP_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5985;
    public static final int PBM_CHM_MPOPUP_LIST_NULL = PHONE_HMI_HEADER_ID_START + 5986;
    public static final int PSM_PSM_MPHN_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 5987;
    public static final int PSM_GI_SPOPUP_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 5988;
    public static final int PSM_BPS_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 5989;
    public static final int PSM_HDPPS_SHOW_POPUP_MPOPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5990;
    public static final int PSM_CP_MPOPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5991;
    public static final int PSM_UP_MPOPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5992;
    public static final int PSM_CAAPTPL_POPUP_OBJ_NULL = PHONE_HMI_HEADER_ID_START + 5993;
    public static final int PSM_CAAPTPL_RQST_POPUP_OBJ_NULL = PHONE_HMI_HEADER_ID_START + 5994;
    public static final int PSM_GRNASP_POPUP_OBJ_NULL = PHONE_HMI_HEADER_ID_START + 5995;
    public static final int PSM_OSC_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 5996;
    public static final int PSM_CPP_MPOPUP_MNGR_NULL_OR_MOBJ_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 5997;
    public static final int PSI_DIAL_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 5998;
    public static final int PSI_GCC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 5999;
    public static final int PSI_GCC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6000;
    public static final int PSI_GVM_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6001;
    public static final int PSI_GVCC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6002;
    public static final int PSI_TC_TERMINATE_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6003;
    public static final int PSI_TC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6004;
    public static final int PSI_TC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6005;
    public static final int PSI_TCPC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6006;
    public static final int PSI_HC_HOLD_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6007;
    public static final int PSI_HC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6008;
    public static final int PSI_HC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6009;
    public static final int PSI_UHC_UNHOLD_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6010;
    public static final int PSI_UHC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6011;
    public static final int PSI_UHC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6012;
    public static final int PSI_HCPC_HOLD_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6013;
    public static final int PSI_HCPC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6014;
    public static final int PSI_HCPC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6015;
    public static final int PSI_MC_CALLDATA1_OR_CALLDATA2_NULL = PHONE_HMI_HEADER_ID_START + 6016;
    public static final int PSI_MC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6017;
    public static final int PSI_SMS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6018;
    public static final int PSI_MCPC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6019;
    public static final int PSI_GMS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6020;
    public static final int PSI_AIC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6021;
    public static final int PSI_RIC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6022;
    public static final int PSI_PDT_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6023;
    public static final int PSI_DCD_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6024;
    public static final int PSI_DRD_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6025;
    public static final int PSI_UHCPC_HOLD_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6026;
    public static final int PSI_UHCPC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6027;
    public static final int PSI_UHCPC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6028;
    public static final int PSI_GRL_MRCNTS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6029;
    public static final int PSI_GRL_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6030;
    public static final int PSI_GCL_MCONTACTS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6031;
    public static final int PSI_GCL_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6032;
    public static final int PSI_GCLC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6033;
    public static final int PSI_GRLC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6034;
    public static final int PSI_GRLCBT_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6035;
    public static final int PSI_GMA_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6036;
    public static final int PSI_AFC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6037;
    public static final int PSI_RFC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6038;
    public static final int PSI_CFCLP_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6039;
    public static final int PSI_GFC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6040;
    public static final int PSI_RS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6041;
    public static final int PSI_GCDFN_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6042;
    public static final int PSI_GSL_SEARCH_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6043;
    public static final int PSI_GSL_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6044;
    public static final int PSI_GJS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6045;
    public static final int PSI_RTKSK_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6046;
    public static final int PSI_UCD_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6047;
    public static final int PSI_URTKSK_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6048;
    public static final int PSI_SVR_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6049;
    public static final int PSI_GSRC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6050;
    public static final int PSI_PBT_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6051;
    public static final int PSI_PRT_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6052;
    public static final int PSI_GCCFP_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6053;
    public static final int PSI_GEN_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6054;
    public static final int PSI_SRMS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6055;
    public static final int PSI_GRMS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6056;
    public static final int PSI_REN_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6057;
    public static final int PSI_UETN_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6058;
    public static final int PSI_GS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6059;
    public static final int PSI_RMVS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6060;
    public static final int PSI_RNAK_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6061;
    public static final int PSI_SPOS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6062;
    public static final int PSI_SPDS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6063;
    public static final int PSI_GSC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6064;
    public static final int PSI_SCHS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6065;
    public static final int PSI_GCHS_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6066;
    public static final int PSI_GCLP_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6067;
    public static final int PSI_GAC_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6068;
    public static final int PSI_GRLBT_MRCNTS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6069;
    public static final int PSI_GRLBT_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6070;
    public static final int PSI_GSSV_MPHN_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 6071;
    public static final int STPPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6072;
    public static final int CIF_NMTSC_MCNTCT_NMBR_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6073;
    public static final int CIF_OBE_MCNTCT_NMBR_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6074;
    public static final int DDPUH_SLUD_DVC_NAME_NULL = PHONE_HMI_HEADER_ID_START + 6075;
    public static final int DDPUH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6076;
    public static final int DDPUH_SRIB_REMOTE_VIEW_OR_DRWBLE_NULL = PHONE_HMI_HEADER_ID_START + 6077;
    public static final int DDPUH_DP_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6078;
    public static final int PDP_AV_PRJCTN_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6079;
    public static final int PDP_RV_PRJCTN_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6080;
    public static final int PDP_OUDA_PRJCTN_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6081;
    public static final int PDP_OUDD_PRJCTN_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6082;
    public static final int PDP_CCLA_PRJCTN_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6083;
    public static final int DLA_OBVH_VIEW_HOLDER_NULL = PHONE_HMI_HEADER_ID_START + 6084;
    public static final int DLA_GIVT_MDVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6085;
    public static final int DLA_USFDD_SET_PAIRED_DVC_PPTY_HLDR_MRLTV_LYT_DVC_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 6086;
    public static final int DLA_USFDD_MDVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6087;
    public static final int DLA_SGDP_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6088;
    public static final int DLA_SMPSP_DVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6089;
    public static final int DLA_SPDP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6090;
    public static final int DLA_SPI_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6091;
    public static final int DLA_SPI_STATUS_NULL = PHONE_HMI_HEADER_ID_START + 6092;
    public static final int DLA_SPI_ID_RQSTD_FOR_DSCNCT_NULL = PHONE_HMI_HEADER_ID_START + 6093;
    public static final int DLA_SPI_PRFL_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6094;
    public static final int DLA_ILSH_SITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6095;
    public static final int DLA_SPI_DVC_DATA = PHONE_HMI_HEADER_ID_START + 6096;
    public static final int DLA_SPI_DEVICE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6097;
    public static final int DLA_SMI_STATUS_NULL = PHONE_HMI_HEADER_ID_START + 6098;
    public static final int DLA_SMI_PRFL_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6099;
    public static final int DLA_ODLC_LIST_DATA_OR_SITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6100;
    public static final int DLA_ODLC_MDVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6101;
    public static final int DLA_ODLC_ON_DVC_LIST_CLICK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6102;
    public static final int DLA_UMPSS_DVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6103;
    public static final int DSM_UPD_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6104;
    public static final int DSM_SDDP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6105;
    public static final int DSM_SDDP_SHOW_DVC_DLTN_POPUP_DVC_NULL = PHONE_HMI_HEADER_ID_START + 6106;
    public static final int DSM_ODDSC_MLIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6107;
    public static final int PSNH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6108;
    public static final int SCF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6109;
    public static final int SCF_IV_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6110;
    public static final int SCF_SKCOCK_MKEYPAD_FRGMNT_PORTRAIT_NULL
            = PHONE_HMI_HEADER_ID_START + 6111;
    public static final int SCF_SCD_MKEYPAD_CALL_PORTRAIT_FRGMNT_NULL
            = PHONE_HMI_HEADER_ID_START + 6112;
    public static final int SCF_RS_MCALL_VIEW_HNDLR_NULL = PHONE_HMI_HEADER_ID_START + 6113;
    public static final int SCF_GCI_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6114;
    public static final int SCF_GCI_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6115;
    public static final int SCF_GCI_CALL_DATA_LIST_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6116;
    public static final int SCF_OPS_MCALL_VIEW_HNDLR_NULL = PHONE_HMI_HEADER_ID_START + 6117;
    public static final int PBML_CIFC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6118;
    public static final int PBML_RS_SEARCH_TEXT_NULL = PHONE_HMI_HEADER_ID_START + 6119;
    public static final int PBML_GCE_NMBR_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6125;
    public static final int PBML_GCP_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6126;
    public static final int PBML_GCP_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6127;
    public static final int PBML_GPPCS_PRFL_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6128;
    public static final int PBML_GPPCS_ACTV_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6129;
    public static final int PBML_GCLC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6130;
    public static final int PBML_NSF_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6131;
    public static final int PBML_NDSC_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6132;
    public static final int PBML_NENC_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6133;
    public static final int PBML_OFCC_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6134;
    public static final int PBML_USF_FVRT_CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6135;
    public static final int PBML_SAPOMC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6136;
    public static final int PBML_REN_MPHN_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6137;
    public static final int PBML_UETN_MPHN_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6138;
    public static final int PBML_SDPP_EMRGNCY_NMBR_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 6139;
    public static final int PBML_GCHMC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6140;
    public static final int PBML_UCL_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6141;
    public static final int PBML_FSR_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6142;
    public static final int PBML_OPASC_MPRSNL_ACT_STATUS_CHNG_LSTNR_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 6143;
    public static final int PBML_NDSC_MMISSED_CALL_AND_DND_ALERT_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6144;
    public static final int PBML_NMCCC_MMISSED_CALL_AND_DND_ALERT_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6145;
    public static final int PBML_OPE_LIST_SIZE_NOT_EQLS_PRVDR_OR_MIS_STATUS_CHNG_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6146;
    public static final int PBML_DIB_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6147;
    public static final int PBML_DIB_MSEARCH_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6148;
    public static final int PBML_OPE_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6149;
    public static final int PBML_SCHS_PHN_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6150;
    public static final int PBML_GCHS_PHN_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6151;
    public static final int PBML_GCEPFCI_CONTACT_ENTRY_NULL = PHONE_HMI_HEADER_ID_START + 6152;
    public static final int PBML_GCEPFCI_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6153;
    public static final int PBML_GCEPFCI_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6154;
    public static final int MPFH_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6155;
    public static final int MPFH_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6156;
    public static final int PSEH_HM_PHN_CALLBACK_MNGR_MDL_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 6157;
    public static final int SCWF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6158;
    public static final int SCWF_IV_GET_ALL_CURRENT_CALLS_NULL = PHONE_HMI_HEADER_ID_START + 6159;
    public static final int SCWF_IV_GET_ALL_CRRNT_CALLS_NULL = PHONE_HMI_HEADER_ID_START + 6160;
    public static final int SCWF_IV_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6161;
    public static final int SCWF_SCD_GET_ALL_CRRNT_CALLS_NULL = PHONE_HMI_HEADER_ID_START + 6162;
    public static final int SCWF_GCI_MCALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6163;
    public static final int SCWF_GCI_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6164;
    public static final int SCWF_GCI_CALL_DATA_LIST_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6165;
    public static final int FCPH_SFVRT_CNTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6166;
    public static final int FCPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6167;
    public static final int FCPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6168;
    public static final int FCPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6169;
    public static final int FCPH_SRIB_REMOTE_VIEW_OR_DRAWABLE_NULL = PHONE_HMI_HEADER_ID_START + 6170;
    public static final int FCPH_SRVB_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6171;
    public static final int FCPH_SRVB_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6172;
    public static final int FCPH_OSC_INVALID_STATUS = PHONE_HMI_HEADER_ID_START + 6173;
    public static final int FCPH_DP_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6174;
    public static final int FCPH_OR_UNHANDLED_ACTION = PHONE_HMI_HEADER_ID_START + 6175;
    public static final int FCPH_OR_INTENT_OR_ACTION = PHONE_HMI_HEADER_ID_START + 6176;
    public static final int ENDDF_HSMSV_GET_DIALOG_NULL = PHONE_HMI_HEADER_ID_START + 6177;
    public static final int ENDDF_HD_NMBR_EMPTY = PHONE_HMI_HEADER_ID_START + 6178;
    public static final int CDM_TC_CALLDATA = PHONE_HMI_HEADER_ID_START + 6179;
    public static final int CDM_GCTT_CALLDATA_GET_DVCID = PHONE_HMI_HEADER_ID_START + 6180;
    public static final int CDM_GCTT_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6181;
    public static final int CDM_GCTT_ALL_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6182;
    public static final int CDM_HC_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6183;
    public static final int CDM_UHC_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6184;
    public static final int CDM_MC_PARENT_OR_CHILD_CALL = PHONE_HMI_HEADER_ID_START + 6185;
    public static final int CDM_GMS_MMUTE_STATUS = PHONE_HMI_HEADER_ID_START + 6186;
    public static final int CDM_CSC_MINCOMING_CALL_MDL_INCOMING_CALL_FRGMNT_CALL_LIST
            = PHONE_HMI_HEADER_ID_START + 6187;
    public static final int CDM_CSC_FLTRD_CALL_LIST_OR_MCALL_STATUS_CHNG_LSTNR
            = PHONE_HMI_HEADER_ID_START + 6188;
    public static final int CDM_ECAD_MCALL_IDS_TO_TERMINATE_NULL = PHONE_HMI_HEADER_ID_START + 6189;
    public static final int CDM_ECAD_CALLDATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6190;
    public static final int CDM_STCT_CALLDATA_LIST = PHONE_HMI_HEADER_ID_START + 6191;
    public static final int CDM_GCTTFIF_CALLDATA_GET_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6192;
    public static final int CDM_GCTTFIF_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6193;
    public static final int CDM_GCTTFIF_ALL_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6194;
    public static final int CDM_IICA_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6195;
    public static final int CDM_IICA_CALLDATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6196;
    public static final int CLFWCS_SCMT_MCTADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6197;
    public static final int RF_LRF_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6198;
    public static final int RF_OPS_MRCNTS_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6199;
    public static final int RF_OPUS_MRCNTS_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6200;
    public static final int RF_OPSC_ACTIVE_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6201;
    public static final int RF_RCIS_MRCNTS_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6202;
    public static final int RF_NDSC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 6203;
    public static final int RF_NMCCC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 6204;
    public static final int RF_GCS_RCNTS_PRSNTR_OBJ_NULL = PHONE_HMI_HEADER_ID_START + 6205;
    public static final int RF_CRC_RCNTS_PRSNTR_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6206;
    public static final int RF_DF_VIEW_NOT_ATTACHED_OR_NULL = PHONE_HMI_HEADER_ID_START + 6207;
    public static final int RF_RCDD_MCNNCTD_DVC_DTLS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6208;
    public static final int RF_HM_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6209;
    public static final int ENDA_SB_HOLDER_NULL = PHONE_HMI_HEADER_ID_START + 6210;
    public static final int PMP_OPOPYP_MPWR_MODE_MDL_NULL = PHONE_HMI_HEADER_ID_START + 6211;
    public static final int PMP_OPOPNP_MPWR_MODE_MDL_NULL = PHONE_HMI_HEADER_ID_START + 6212;
    public static final int PPH_CP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6213;
    public static final int PPH_SPACB_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6214;
    public static final int PPH_SD_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6215;
    public static final int PBBFFV_DF_GET_ARGUMENTS_NULL = PHONE_HMI_HEADER_ID_START + 6216;
    public static final int PBBFFV_OPS_MPHN_BOOK_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6217;
    public static final int PBBFFV_OPUS_MPHN_BOOK_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6218;
    public static final int PBBFFV_HM_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6219;
    public static final int TASPPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6220;
    public static final int TASPPH_SRVT_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 6221;
    public static final int TASPPH_HCW_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6222;
    public static final int TASPPH_HCY_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6223;
    public static final int DDF_SUVH_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE
            = PHONE_HMI_HEADER_ID_START + 6224;
    public static final int DDF_OPS_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE
            = PHONE_HMI_HEADER_ID_START + 6225;
    public static final int DDF_OPS_MADD_DVC_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6226;
    public static final int DDF_AF_NULL = PHONE_HMI_HEADER_ID_START + 6227;
    public static final int DDF_DCP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6228;
    public static final int DDF_DCP_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6229;
    public static final int DDF_IACA_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6230;
    public static final int DDF_HM_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6231;
    public static final int FWF_SFC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6232;
    public static final int PKDF_DISMISS_MON_DSMSS_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6233;
    public static final int PKDF_DISMISS_GET_DIALOG_NULL = PHONE_HMI_HEADER_ID_START + 6234;
    public static final int PKDF_HSMSBV_GET_DIALOG_NULL = PHONE_HMI_HEADER_ID_START + 6235;
    public static final int CDCBF_OPS_MDVC_DTLS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6236;
    public static final int CDCBF_OPS_MCALL_DTLS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6237;
    public static final int CDCBF_OPUS_MDVC_DTLS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6238;
    public static final int CDCBF_OPUS_MCALL_DTLS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6239;
    public static final int CDCBF_GCCD_CALLDATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6240;
    public static final int CDCBF_CSC_CALLDATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6241;
    public static final int PCEPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6242;
    public static final int DLF_OCV_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6243;
    public static final int DLF_OCV_DVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6244;
    public static final int DLF_OCV_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6245;
    public static final int DLF_ADBC_OC_MDRVR_DSTRCTN_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6246;
    public static final int DLF_ADBC_OC_MDD_JDGMNT_STATE_NULL = PHONE_HMI_HEADER_ID_START + 6247;
    public static final int DLF_OCDL_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6248;
    public static final int DLF_OCAI_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6249;
    public static final int DLF_OCPI_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6250;
    public static final int DLF_SPFDCOM_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6251;
    public static final int DLF_OPDLC_MDVC_LIST_RECYCLER_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6252;
    public static final int DLF_OSDLC_DVC_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6253;
    public static final int DLF_OSDLC_MDVC_LIST_RECYCLER_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6254;
    public static final int DLF_OMPSC_DVC_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6255;
    public static final int DLF_OGDSC_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6256;
    public static final int DLF_OGDSC_DVC_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6257;
    public static final int DLF_OGDSC_MDVC_LIST_RECYCLER_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6258;
    public static final int DLF_OFDLC_DVC_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6259;
    public static final int DLF_OFDLC_MDVC_LIST_RECYCLER_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6260;
    public static final int DLF_CARRD_RQSTD_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6261;
    public static final int DLF_OA2SC_DVC_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6262;
    public static final int DLF_OA2SC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6263;
    public static final int DLF_OASC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6264;
    public static final int DLF_OPSC_DVC_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6265;
    public static final int DLF_OPSC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6266;
    public static final int DLF_ULI_MDVC_LIST_RECYCLER_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6267;
    public static final int DLF_OBE_DVC_LIST_ADAPTER_NULL = PHONE_HMI_HEADER_ID_START + 6268;
    public static final int RM_RUN_MNOTIFY_RNNBL_MIS_STATUS_CHNG_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6269;
    public static final int RM_GADCS_ACTIVE_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6270;
    public static final int RM_GADCS_MPAIRED_DVC_LIST_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6271;
    public static final int RM_OAPC_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6272;
    public static final int RM_URD_RCNT_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 6273;
    public static final int RM_URD_DVC_ID_OR_FVRT_CNTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6274;
    public static final int RM_NZRL_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6275;
    public static final int RM_SAPOMC_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6276;
    public static final int RM_URL_LIST_EMPTY_OR_NULL = PHONE_HMI_HEADER_ID_START + 6277;
    public static final int RM_FRL_PBAP_STATE_DISCONNECTED = PHONE_HMI_HEADER_ID_START + 6278;
    public static final int RM_GMA_MPHN_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6280;
    public static final int RM_GRHMC_MRCNTS_MAP_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6281;
    public static final int RM_GRHMMCC_MRCNTS_MAP_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6282;
    public static final int RM_GRHMICC_MRCNTS_MAP_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6283;
    public static final int RM_GRHMOCC_MRCNTS_MAP_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6284;
    public static final int RM_OPASC_MPRSNL_ACT_STATUS_CHNG_LSTNR_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 6285;
    public static final int RM_NDSC_MISSED_CALL_AND_DND_ALERT_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6286;
    public static final int RM_NMCCC_MMISSED_CALL_AND_DND_ALERT_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6287;
    public static final int RM_OPE_MIS_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6288;
    public static final int CDP_CDC_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6289;
    public static final int CDP_CATSC_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6290;
    public static final int CDP_GCD_DVCID_EMPTY = PHONE_HMI_HEADER_ID_START + 6291;
    public static final int CDP_GCD_CALL_DTLS_NULL = PHONE_HMI_HEADER_ID_START + 6292;
    public static final int CDP_GCD_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6293;
    public static final int CDP_ICE_CALL_DTLS_NULL = PHONE_HMI_HEADER_ID_START + 6294;
    public static final int CDP_AV_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6295;
    public static final int CDP_CMSC_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6296;
    public static final int CDP_RMCS_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6297;
    public static final int CDP_RMCS_CALL_DATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6298;
    public static final int CDP_CPU0047P_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6299;
    public static final int CDP_RV_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6300;
    public static final int CDP_CSC_CALL_DTLS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6301;
    public static final int CDP_CSC_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6302;
    public static final int CDP_GCC_CALL_LIST_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6303;
    public static final int CDP_GACC_CALL_LIST_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6304;
    public static final int CDP_IDFE_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6305;
    public static final int DDPR_ODSC_DRVR_DSTRCTN_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6307;
    public static final int DDPR_ADSCL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6308;
    public static final int DDPR_RDSCL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6309;
    public static final int DDPR_PRT_DRVR_DSTRCTN_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6310;
    public static final int FCF_OPS_SET_USR_VSBL_HINT_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE
            = PHONE_HMI_HEADER_ID_START + 6311;
    public static final int FCF_CALLDATA_LIST_OR_MCNTCT_ADPTR_VALUE_NULL
            = PHONE_HMI_HEADER_ID_START + 6312;
    public static final int FCF_SUVH_SET_USR_VSBL_HINT_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL_FALSE
            = PHONE_HMI_HEADER_ID_START + 6313;
    public static final int DSLF_OCV_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6314;
    public static final int DSLF_CDSD_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6315;
    public static final int DSLF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6316;
    public static final int DSLF_ODDSC_DND_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6317;
    public static final int DSLF_ODDSC_DVC_DATA_OR_MDND_LIST_RCLR_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 6318;
    public static final int DSLF_ODSC_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6319;
    public static final int DSLF_OARSC_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6320;
    public static final int DSLF_OAROC_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6321;
    public static final int DSLF_OARMOC_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6322;
    public static final int DSLF_OCMC_DVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6323;
    public static final int DSLF_OARTC_DVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6324;
    public static final int DSLF_ODSBP_MRFRSH_DVC_SETTINGS_DIALOG_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6325;
    public static final int DSLF_IDIS_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6326;
    public static final int DSLF_UDN_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6327;
    public static final int DSLF_UDN_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6328;
    public static final int DSLF_ODSCH_DND_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6329;
    public static final int DSLF_OSL_SETTINGS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6330;
    public static final int DSLF_OSR_SETTINGS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6331;
    public static final int DSLF_OBE_MDND_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6332;
    public static final int DSLF_SJSDA_DND_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6333;
    public static final int DSLF_GAPOSR_SETTINGS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6334;
    public static final int DSLF_GAPOSR_MDND_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6335;
    public static final int DSLF_GAPOSL_SETTINGS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6336;
    public static final int DSLF_GAPOSL_MDND_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6337;
    public static final int FWA_OBVH_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6338;
    public static final int SF_SNAK_SEARCH_TEXT_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6339;
    public static final int CLAWS_GSDT_MCNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6340;
    public static final int CLAWS_USRV_CNTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6341;
    public static final int CLAWS_OC_CNTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6342;
    public static final int CLAWS_OC_CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6343;
    public static final int CLAWS_OC_CONTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6344;
    public static final int CLAWS_OT_MLAYOUT_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 6345;
    public static final int CLAWS_OT_MLAYOUT_PRNT_NULL = PHONE_HMI_HEADER_ID_START + 6346;
    public static final int CLAWS_OT_MEMRGNCY_CONTAINER_NULL = PHONE_HMI_HEADER_ID_START + 6347;
    public static final int CLAWS_OT_MTOW_CONTAINER_NULL = PHONE_HMI_HEADER_ID_START + 6348;
    public static final int CLAWS_HTTE_RCNTS_LIST_ADPTR_MIS_DIAL_AVLBL_FALSE
            = PHONE_HMI_HEADER_ID_START + 6349;
    public static final int CLAWS_HFT_RCNTS_LIST_ADPTR_MIS_DIAL_AVLBL_FALSE
            = PHONE_HMI_HEADER_ID_START + 6350;
    public static final int CLAWS_HPLT_CNTCT_LIST_ADPTR_MIS_DIAL_AVLBL_FALSE
            = PHONE_HMI_HEADER_ID_START + 6351;
    public static final int CLAWS_ILSH_CNTCT_LIST_ADPTR_MCNTCT_LIST_ITEM_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6352;
    public static final int CLAWS_OCIC_CNTCT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6353;
    public static final int CLAWS_OCIC_CNTACT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6354;
    public static final int CLAWS_OCIC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6355;
    public static final int CLF_SCMT_CNTCT_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6356;
    public static final int RP_AV_IRCNTS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6357;
    public static final int RP_RV_IRCNTS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6358;
    public static final int RP_OPSC_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6359;
    public static final int RP_NRLC_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6360;
    public static final int RP_OAPC_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6361;
    public static final int RP_NAPCOC_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6362;
    public static final int RP_NZRL_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6363;
    public static final int RP_CS_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6364;
    public static final int RP_ECIS_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6365;
    public static final int RP_OPASC_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6366;
    public static final int RP_NDSC_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6367;
    public static final int RP_NMCCC_IRCNTS_VIEW_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6368;
    public static final int SRZPH_DCP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6369;
    public static final int SRZPH_DCP_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6370;
    public static final int DDP_PCYMP_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6371;
    public static final int DDP_PCNMP_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6372;
    public static final int SPH_SP_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6373;
    public static final int SPH_OR_INTENT_OR_ACTION_NULL = PHONE_HMI_HEADER_ID_START + 6374;
    public static final int SPH_AC_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6375;
    public static final int SPH_AD_SHORTCUT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6376;
    public static final int SPH_AD_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6377;
    public static final int CNLA_OBVH_CNTCT_NUM_DTLS_NULL = PHONE_HMI_HEADER_ID_START + 6378;
    public static final int CNLA_OC_CNTCT_NUM_DTLS_NULL = PHONE_HMI_HEADER_ID_START + 6379;
    public static final int CNLA_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6380;
    public static final int CNLA_OT_MLYT_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 6381;
    public static final int CNLA_HPLT_CLA_OT_MIS_DIAL_AVLBL_FALSE = PHONE_HMI_HEADER_ID_START + 6382;
    public static final int CNLA_OCIIC_CNTCT_NUM_DTLS_NULL = PHONE_HMI_HEADER_ID_START + 6383;
    public static final int CNLA_HCOWOSE_CNTCT_NUM_DTLS_NULL = PHONE_HMI_HEADER_ID_START + 6384;
    public static final int DSF_SJSFSA_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6385;
    public static final int DSF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6387;
    public static final int DSF_UDN_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6388;
    public static final int DSF_ODSIC_MDND_SETTINGS_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6389;
    public static final int DSF_ODSISC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6390;
    public static final int DSF_ODSISC_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6391;
    public static final int DSF_ODSISC_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6392;
    public static final int DSF_OPISC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6393;
    public static final int DSF_OPISC_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6394;
    public static final int DSF_OPISC_MDVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6395;
    public static final int DSF_ODDSC_DVC_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6396;
    public static final int DSF_SFI_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6397;
    public static final int DSF_SFI_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6398;
    public static final int DSF_SFI_DVC_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6399;
    public static final int DSF_UCDDI_DVC_SETTINGS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6400;
    public static final int DSF_UCDDI_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6401;
    public static final int DSF_UCDDI_SELECTED_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6402;
    public static final int DSF_UDDLI_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6403;
    public static final int DSF_OBE_MDVC_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6404;
    public static final int DSF_OBE_DVC_SETTINGS_FRGMNT_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 6405;
    public static final int DSF_GAPOSR_SETTINGS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6406;
    public static final int DSF_GAPOSR_MDVC_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6407;
    public static final int DSF_GAPOSL_SETTINGS_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6408;
    public static final int DSF_GAPOSL_MDVC_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6409;
    public static final int DSF_ORVU_OC_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6410;
    public static final int DSF_CSD_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6411;
    public static final int DSF_ODSC_SETTINGS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6413;
    public static final int DSF_HM_DSF_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6414;
    public static final int PBP_AV_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6415;
    public static final int PBP_RV_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6416;
    public static final int PBP_ECIS_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6417;
    public static final int PBP_CS_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6418;
    public static final int PBP_LSIP_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6419;
    public static final int PBP_OSRIC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6420;
    public static final int PBP_GASI_MPHNBOOK_MODEL_OR_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6421;
    public static final int PBP_OPSC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6422;
    public static final int PBP_NCLC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6423;
    public static final int PBP_NCLDC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6424;
    public static final int PBP_OAPC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6425;
    public static final int PBP_OFCC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6426;
    public static final int DSF_OFCC_FVRT_CNCT_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6427;
    public static final int PBP_NKSR_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6428;
    public static final int PBP_NAPCOC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6429;
    public static final int PBP_NKBSR_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6430;
    public static final int PBP_NENC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6431;
    public static final int PBP_NDSC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6432;
    public static final int PBP_OPASC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6433;
    public static final int PBP_NDNSC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6434;
    public static final int PBP_NMCCC_IPHNBOOK_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6435;
    public static final int PBF_SUVH_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_AVLBL
            = PHONE_HMI_HEADER_ID_START + 6436;
    public static final int PBF_LPB_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6437;
    public static final int PBF_OPSC_ACTIVE_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6438;
    public static final int PBF_OPSC_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6439;
    public static final int PBF_OR_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_AVLBL
            = PHONE_HMI_HEADER_ID_START + 6440;
    public static final int PBF_NCLDC_MDWNLD_STATE_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6441;
    public static final int PBF_NCLDC_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6442;
    public static final int PBF_ECIS_MCNTCT_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6443;
    public static final int PBF_NDSC_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6444;
    public static final int PBF_GPPCS_PHNBOOK_PRSNTR_OBJECT_NULL = PHONE_HMI_HEADER_ID_START + 6445;
    public static final int PBF_RCDD_MCNNCTD_DVC_DTLS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6446;
    public static final int PBF_GAPCS_ACTIVE_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6447;
    public static final int PBF_OPS_MCNTCT_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6448;
    public static final int PBF_OPUS_MCNTCT_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6449;
    public static final int PBF_NDSC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6450;
    public static final int PBF_NMCCC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6451;
    public static final int PBF_HM_PHNBOOK_FRGMNT_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6452;
    public static final int MCF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6453;
    public static final int MCF_IV_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6454;
    public static final int MCF_SKCOCK_MKEYPAD_CALL_PORTRAIT_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6455;
    public static final int MCF_SCD_MKEYPAD_CALL_PORTRAIT_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6456;
    public static final int MCF_SCD_MCALL_VIEW_HANDLER_NULL = PHONE_HMI_HEADER_ID_START + 6457;
    public static final int MCF_RS_MCALL_VIEW_HANDLER_NULL = PHONE_HMI_HEADER_ID_START + 6458;
    public static final int MCF_UCS_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6459;
    public static final int MCF_UCS_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6460;
    public static final int MCF_GCI_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6461;
    public static final int MCF_GCI_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6462;
    public static final int MCF_GCI_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6463;
    public static final int MCF_GCI_MCALLBACK_NULL = PHONE_HMI_HEADER_ID_START + 6464;
    public static final int MCF_OPS_MCALL_VIEW_HANDLER_NULL = PHONE_HMI_HEADER_ID_START + 6465;
    public static final int MCF_OPUS_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6466;
    public static final int ICP_AV_INCOMING_CALL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6467;
    public static final int ICP_RV_INCOMING_CALL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6468;
    public static final int ICP_NCOTPS_INCOMING_CALL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6469;
    public static final int ICP_NICA_INCOMING_CALL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6470;
    public static final int ICP_NMTOCA_INCOMING_CALL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6471;
    public static final int ICP_URMS_INCOMING_CALL_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6472;
    public static final int KF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6473;
    public static final int KF_SKCO_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6474;
    public static final int KF_SCBV_MDVC_LIST_GET_ZERO_NULL = PHONE_HMI_HEADER_ID_START + 6475;
    public static final int KF_SCBV_MDVC_LIST_GET_ONE_NULL = PHONE_HMI_HEADER_ID_START + 6476;
    public static final int KF_SCBE_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6477;
    public static final int KF_SCBE_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6478;
    public static final int KF_CCA_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6479;
    public static final int KF_AN_ACTIVE_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6480;
    public static final int KF_SCBE_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6481;
    public static final int KF_PDT_CALL_DATA_NULL_OR_CALL_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 6482;
    public static final int KF_PDT_CALL_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6483;
    public static final int KF_DN_ACTIVE_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6484;
    public static final int KF_DN_MDVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6485;
    public static final int KF_OPSC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6486;
    public static final int KF_OPASC_MEDIT_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6487;
    public static final int KF_OPASC_MTXT_CALLER_NAME_NULL = PHONE_HMI_HEADER_ID_START + 6488;
    public static final int KF_HM_KF_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6489;
    public static final int KF_PDT_CALLDATA_NULL_OR_CALL_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 6490;
    public static final int KF_OAPC_DVC_ID_NULL_OR_NOT_EQUAL = PHONE_HMI_HEADER_ID_START + 6491;
    public static final int CDM_GDIODC_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6492;
    public static final int CDM_GDIODC_CALL_LIST = PHONE_HMI_HEADER_ID_START + 6493;
    public static final int CDM_GFCL_CALLDATA_GET_DVCID_NULL = PHONE_HMI_HEADER_ID_START + 6494;
    public static final int CDM_GFCL_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6495;
    public static final int CDM_GFCL_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6496;
    public static final int CDM_GCCNT_CALLDATA_NULL = PHONE_HMI_HEADER_ID_START + 6497;
    public static final int CDM_GCCNT_CALLDATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6498;
    public static final int CDM_GCC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6499;
    public static final int CDM_GACC_CALLDATA_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6500;
    public static final int PMS_CACN_NTFCTN_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6501;
    public static final int PMS_CACN_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 6502;
    public static final int PMS_IPAD_PRSNL_ACCNT_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6503;
    public static final int PMS_OWFC_MPHNBOOK_PRSNTR_OR_MSTATUS_BAR_MNGR_NULL
            = PHONE_HMI_HEADER_ID_START + 6504;
    public static final int PMS_HM_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6505;
    public static final int DCTH_SRVT_MDVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6506;
    public static final int DCTH_DCP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6507;
    public static final int DCTH_DCP_MDVC_DETAILS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6508;
    public static final int DCTH_OCO_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6509;
    public static final int UDH_HUD_BUNDLE_NULL_OR_DONOT_CONTAIN_CNNCTN_MNGR_ID
            = PHONE_HMI_HEADER_ID_START + 6510;
    public static final int UDH_CSNP_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 6511;
    public static final int DDP_AV_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6513;
    public static final int DDP_AFDV_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6514;
    public static final int DDP_APDV_PROFILE_DETAILS_NULL = PHONE_HMI_HEADER_ID_START + 6515;
    public static final int DDP_DF_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6516;
    public static final int DDP_SPS_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6517;
    public static final int PFP_AV_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6518;
    public static final int PFP_RV_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6519;
    public static final int PFP_SDM_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6520;
    public static final int PFP_OBS_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6521;
    public static final int PFP_OD_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6522;
    public static final int PFP_OC_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6523;
    public static final int PFP_CTES_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6524;
    public static final int PFP_STCT_CALLDATA_LIST_VALUE_NULL_OR_EMPTY
            = PHONE_HMI_HEADER_ID_START + 6525;
    public static final int PFP_STCT_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6526;
    public static final int PFP_ISE_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6527;
    public static final int PFP_RPT_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6528;
    public static final int PFP_ICSC_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6529;
    public static final int PFP_VRSC_IPHONE_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6530;
    public static final int PBFFV_SUVH_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 6531;
    public static final int PBFFV_LPB_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6532;
    public static final int PBFFV_OPSC_ACTIVE_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6533;
    public static final int PBFFV_OPSC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6534;
    public static final int PBFFV_OR_MSTATUS_BAR_MNGR_OR_MPHNBOOK_PRSNTR_NULL_OR_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 6535;
    public static final int PBFFV_NCLDC_MDWNLD_STATE_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6536;
    public static final int PBFFV_NCLDC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6537;
    public static final int PBFFV_NCLDC_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6538;
    public static final int PBFFV_ECIS_MCNTCT_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6539;
    public static final int PBFFV_NDSC_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6540;
    public static final int PBFFV_GPPCS_PHNBOOK_PRSNTR_OBJ_NULL = PHONE_HMI_HEADER_ID_START + 6541;
    public static final int PBFFV_DF_FRGMNT_NOT_ATTACHED = PHONE_HMI_HEADER_ID_START + 6542;
    public static final int PBFFV_GAPCS_ACTIVE_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6543;
    public static final int PBFFV_OPS_MCNTCT_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6544;
    public static final int PBFFV_OPUS_MCNTCT_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6545;
    public static final int PBFFV_NDNSC_MCNNCTD_DVC_DTLS_FRGMNT_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 6546;
    public static final int PBFFV_NMTSC_MCNTCT_LIST_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6548;
    public static final int PBFFV_HM_PHNBOOK_FRGMNT_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6549;
    public static final int KCPF_OCV_MVIEW_NULL = PHONE_HMI_HEADER_ID_START + 6550;
    public static final int KCPF_ATW_MPHNBOOK_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6551;
    public static final int KCPF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6552;
    public static final int KCPF_SKCO_MEDIT_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6553;
    public static final int KCPF_SKCO_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6554;
    public static final int KCPF_SKCO_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6555;
    public static final int KCPF_SKCO_MDVC_DTLS_PRSNTR_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6556;
    public static final int KCPF_SCBV_CALLDATA_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6557;
    public static final int KCPF_SCBV_MCALL_DTLS_PRSNTR_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6558;
    public static final int KCPF_SCBV_MDVC_LIST_GET_ZERO_NULL = PHONE_HMI_HEADER_ID_START + 6559;
    public static final int KCPF_SCBV_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6560;
    public static final int KCPF_SCBVFOD_DVC_NAME_ONE_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6561;
    public static final int KCPF_SCBVFOD_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6562;
    public static final int KCPF_SCBVFTD_MDVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6563;
    public static final int KCPF_SCBVFTD_MDEVICE_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6564;
    public static final int KCPF_CDN_DVC_NAME_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6565;
    public static final int KCPF_DKSC_MCALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6566;
    public static final int KCPF_DKMC_MCALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6567;
    public static final int KCPF_CSCFB_CALL_DATA_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6568;
    public static final int KCPF_CSCFB_CALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6569;
    public static final int KCPF_CACDI_MCALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6570;
    public static final int KCPF_SCBE_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6571;
    public static final int KCPF_SCBE_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6572;
    public static final int KCPF_SCBE_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6573;
    public static final int KCPF_SCBE_MDVC_DTLS_PRSNTR_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6574;
    public static final int KCPF_CCA_MCALLDATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6575;
    public static final int KCPF_AN_ACTIVE_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6576;
    public static final int KCPF_PDT_CALLDATA_NULL_OR_CALL_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 6577;
    public static final int KCPF_HM_KCPF_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6578;
    public static final int KCPF_PDT_CALL_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6579;
    public static final int KCPF_DN_ACTIVE_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6580;
    public static final int KCPF_EDC_EDIT_FIELD_VALUE_EMPTY = PHONE_HMI_HEADER_ID_START + 6581;
    public static final int KCPF_EDC_MCALL_DTLS_AND_MDVC_DTLS_PRSNTRS_NULL = PHONE_HMI_HEADER_ID_START + 6582;
    public static final int KCPF_DLN_MDVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6583;
    public static final int KCPF_OPSC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6584;
    public static final int KCPF_OAPC_DVC_ID_NULL_OR_NOT_EQUAL = PHONE_HMI_HEADER_ID_START + 6585;
    public static final int KCPF_OAPC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6586;
    public static final int KCPF_OPASC_MEDIT_CALL_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6587;
    public static final int KCPF_OPASC_MTXT_CALLER_NAME_NULL = PHONE_HMI_HEADER_ID_START + 6588;
    public static final int KCPF_OPASC_MPHNBOOK_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6589;
    public static final int KCPF_ISNP_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6590;
    public static final int DDP_GPS_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6591;
    public static final int DDP_SCRSI_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6592;
    public static final int DDP_GCRSI_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6593;
    public static final int DDP_RDRI_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6594;
    public static final int DDP_SDDTC_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6595;
    public static final int DDP_GDDTC_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6596;
    public static final int DDP_GSDL_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6597;
    public static final int DDP_GDL_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6598;
    public static final int KFP_OCV_MVIEW_NULL = PHONE_HMI_HEADER_ID_START + 6599;
    public static final int KFP_ATW_MPHNBOOK_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6600;
    public static final int KFP_IT_MBTN_TXT_NULL = PHONE_HMI_HEADER_ID_START + 6601;
    public static final int KFP_IT_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6602;
    public static final int KFP_IBC_MBTN_CONTAINER_NULL = PHONE_HMI_HEADER_ID_START + 6603;
    public static final int KFP_IBC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6604;
    public static final int KFP_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6605;
    public static final int KFP_DKSC_MCALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6606;
    public static final int KFP_DKMC_MCALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6607;
    public static final int KFP_SKCO_MEDIT_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6608;
    public static final int KFP_SKCO_CALL_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6609;
    public static final int KFP_SKCO_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6610;
    public static final int KFP_SKCO_MDVC_DTLS_PRSNTR_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6611;
    public static final int KFP_CACDI_MCALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6612;
    public static final int KFP_SCBV_CALLDATA_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6613;
    public static final int KFP_SCBV_MCALL_DTLS_PRSNTR_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6614;
    public static final int KFP_SCBV_MDVC_LIST_GET_ZERO_NULL = PHONE_HMI_HEADER_ID_START + 6615;
    public static final int KFP_SCBV_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6616;
    public static final int KFP_SCBVFOD_DVC_NAME_ONE_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6617;
    public static final int KFP_SCBVFOD_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6618;
    public static final int KFP_SCBVFTD_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6619;
    public static final int KFP_SCBVFTD_MDEVICE_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6620;
    public static final int KFP_CDN_DVC_NAME_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6621;
    public static final int KFP_CSCFB_CALL_DATA_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6622;
    public static final int KFP_CSCFB_CALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6623;
    public static final int KFP_SCBE_CALL_LIST_EMPTY = PHONE_HMI_HEADER_ID_START + 6624;
    public static final int KFP_SCBE_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6625;
    public static final int KFP_SCBE_MDVC_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6626;
    public static final int KFP_SCBE_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6627;
    public static final int KFP_SCBE_MDVC_DTLS_PRSNTR_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6628;
    public static final int KFP_CCA_MCALLDATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6629;
    public static final int KFP_AN_ACTIVE_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6630;
    public static final int KFP_PDT_CALLDATA_NULL_OR_CALL_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 6631;
    public static final int KFP_PDT_CALL_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6632;
    public static final int KFP_DN_ACTIVE_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6633;
    public static final int KFP_EDC_EDIT_FIELD_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6634;
    public static final int KFP_EDC_MCALL_DTLS_AND_MDVC_DTLS_PRSNTRS_NULL = PHONE_HMI_HEADER_ID_START + 6835;
    public static final int KFP_DLN_MDVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6636;
    public static final int KFP_OPSC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6637;
    public static final int KFP_OAPC_DVC_ID_NULL_OR_NOT_EQUAL = PHONE_HMI_HEADER_ID_START + 6638;
    public static final int KFP_OAPC_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6639;
    public static final int KFP_OPASC_MEDIT_NMBR_NULL = PHONE_HMI_HEADER_ID_START + 6640;
    public static final int KFP_OPASC_MTXT_CALLER_NAME_NULL = PHONE_HMI_HEADER_ID_START + 6641;
    public static final int KFP_OPASC_MPHNBOOK_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6642;
    public static final int KFP_ISNP_CALL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6643;
    public static final int KFP_HM_KFP_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6644;
    public static final int CPFWF_SFC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6645;
    public static final int PF_OCV_ACTIVITY_NULL = PHONE_HMI_HEADER_ID_START + 6646;
    public static final int PF_OD_MPHN_FRGMNT_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6647;
    public static final int PF_SDDF_MBOTTOM_BAR_LAYOUT_NULL = PHONE_HMI_HEADER_ID_START + 6648;
    public static final int PF_SDDF_MDVC_DTLS_FRGMNT_NULL_OR_NOT_ACTIVE = PHONE_HMI_HEADER_ID_START + 6649;
    public static final int PF_RDDF_MBOTTOM_BAR_LAYOUT_NULL = PHONE_HMI_HEADER_ID_START + 6650;
    public static final int PF_LDT_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6651;
    public static final int PF_CMTS_MPERSONAL_ACCOUNT_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6652;
    public static final int PF_CMTS_LOAD_SCREEN_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6653;
    public static final int PF_OR_MPHN_FRGMNT_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6654;
    public static final int PF_OP_MPHN_FRGMNT_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6655;
    public static final int PF_STOPC_MPERSONAL_ACCOUNT_PRSNTR_OR_MDVC_DTLS_PRSNTR_NULL
            = PHONE_HMI_HEADER_ID_START + 6656;
    public static final int PF_STCT_CALL_DTLS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6657;
    public static final int PF_STCT_MMULTI_PAGER_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6658;
    public static final int PF_STCT_CALL_DETAILS_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6659;
    public static final int PF_STCT_MMULTI_PAGER_FRAGMENT_NULL = PHONE_HMI_HEADER_ID_START + 6660;
    public static final int PF_STCT_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6661;
    public static final int PF_RPT_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6662;
    public static final int PF_RPT_MCALLBACK_NULL = PHONE_HMI_HEADER_ID_START + 6663;
    public static final int PF_ULCE_MMULTI_PAGER_FRGMNT_NULL_OR_VIEW_NOT_ADDED = PHONE_HMI_HEADER_ID_START + 6664;
    public static final int DDM_ASDL_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6665;
    public static final int DDM_IFTE_FVRT_DVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6666;
    public static final int DDM_GDFI_FVRT_DVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6667;
    public static final int DDM_UCDL_MCNCTD_PRFL_MAP_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6668;
    public static final int PF_IDS_CALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6669;
    public static final int PF_IDHE_CALL_DATA_OR_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6670;
    public static final int PF_IDHE_CALL_DATA_LIST_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6671;
    public static final int PF_CI_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 6672;
    public static final int PF_CI_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 6673;
    public static final int PF_LLT_MCALL_DVC_COMMON_BASE_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6674;
    public static final int PF_UPT_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6675;
    public static final int PF_UPTE_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6676;
    public static final int PF_OCS_MMULTI_PAGER_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6677;
    public static final int PF_OAPC_MCALL_DVC_COMMON_BASE_FRGMNT_NULL = PHONE_HMI_HEADER_ID_START + 6678;
    public static final int PF_HM_PF_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6679;
    public static final int PF_OA_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6680;
    public static final int PF_SAPOMCN_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6681;
    public static final int PF_ULC_MMULTI_PAGER_FRGMNT_NULL_OR_VIEW_NOT_ADDED
            = PHONE_HMI_HEADER_ID_START + 6682;
    public static final int DDP_GCDC_DEVICES_NULL = PHONE_HMI_HEADER_ID_START + 6683;
    public static final int DDP_GCEDC_DEVICES_NULL = PHONE_HMI_HEADER_ID_START + 6684;
    public static final int DDP_DFD_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6685;
    public static final int DDP_OAGSC_IDVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6686;
    public static final int DDM_PCYMP_MDVC_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6687;
    public static final int DDM_PCYMP_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6688;
    public static final int DDM_PCNMP_MDVC_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6689;
    public static final int DDM_PCNMP_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6690;
    public static final int MCWF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6691;
    public static final int MCWF_IV_GET_ALL_CURRENT_CALLS_NULL = PHONE_HMI_HEADER_ID_START + 6692;
    public static final int MCWF_IV_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6693;
    public static final int MCWF_SCD_GET_ALL_CURRENT_CALLS_NULL = PHONE_HMI_HEADER_ID_START + 6694;
    public static final int MCWF_UCS_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6695;
    public static final int MCWF_UCS_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6696;
    public static final int MCWF_GCI_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6697;
    public static final int MCWF_GCI_MCALL_BACK_NULL = PHONE_HMI_HEADER_ID_START + 6698;
    public static final int MCWF_GCI_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6699;
    public static final int PNSF_ODDIC_MDVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6700;
    public static final int PNSF_OESC_MPHNBOOK_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6701;
    public static final int PNSF_OTSC_MPHNBOOK_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6702;
    public static final int PNSF_HM_PNSF_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6703;
    public static final int CLA_GSDT_MCNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6704;
    public static final int CLA_USRV_CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6705;
    public static final int CLA_OC_CONTACT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6706;
    public static final int CLA_OC_CNTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6707;
    public static final int CLA_OC_CONTCT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6708;
    public static final int CLA_OT_MLAYOUT_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 6709;
    public static final int CLA_OT_MLYT_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 6710;
    public static final int CLA_OT_MEMERGENCY_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 6711;
    public static final int CLA_OT_MTOW_PARENT_NULL = PHONE_HMI_HEADER_ID_START + 6712;
    public static final int CLA_HTTE_MIS_DIAL_AVLBL_FALSE = PHONE_HMI_HEADER_ID_START + 6713;
    public static final int CLA_HFT_MIS_DIAL_AVLBL_FALSE = PHONE_HMI_HEADER_ID_START + 6714;
    public static final int CLA_HPLT_MIS_DIAL_AVLBL_FALSE = PHONE_HMI_HEADER_ID_START + 6715;
    public static final int CLA_ILSH_MCNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6716;
    public static final int CLA_OCIC_CONTCT_DATA_OR_MCNTCT_LIST_ITEM_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6717;
    public static final int CLA_OCIC_CNTCT_DATA_OR_MCNTCT_LIST_ITEM_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 6718;
    public static final int CLA_OCIC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6719;
    public static final int CLA_OEIC_CNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6720;
    public static final int CLA_OESC_CNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6721;
    public static final int CLA_OTIC_CNTCT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6722;
    public static final int DSLA_RDSS_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6723;
    public static final int DSLA_FTBTL_OT_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6724;
    public static final int DSLA_ODSC_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6725;
    public static final int DSLA_HCOMWDSC_MSWITCH_LIST_CHECK_ONE_NULL = PHONE_HMI_HEADER_ID_START + 6726;
    public static final int DSLA_HEBWDSC_MSWITCH_LIST_CHECK_ONE_NULL = PHONE_HMI_HEADER_ID_START + 6727;
    public static final int DSLA_HEPWDSC_MSWITCH_LIST_CHECK_ONE_NULL = PHONE_HMI_HEADER_ID_START + 6728;
    public static final int DSLA_OCC_LIST_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6729;
    public static final int DSLA_HFOC_BUTTON_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6730;
    public static final int DSLA_OT_IS_SOUND_EFFECTS_ENBLD_NOT_ENABLED = PHONE_HMI_HEADER_ID_START + 6731;
    public static final int DSLA_ILSH_MDVC_SETTINGS_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6732;
    public static final int FCLA_OEIC_CONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6733;
    public static final int FCLA_OESC_CONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6734;
    public static final int FCLA_OTIC_CONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6735;
    public static final int FCLA_OTSC_CONTACT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6736;
    public static final int RLA_DCF_RCNT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6737;
    public static final int RLA_OT_MIS_DIAL_AVLBL_FALSE = PHONE_HMI_HEADER_ID_START + 6738;
    public static final int RLA_ILSH_MRCNT_LIST_ITEM_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6739;
    public static final int RLF_SCLP_MRCNT_LIST_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6740;
    public static final int RLF_ORIC_RCNTS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6741;
    public static final int RLF_OBE_MRCNTS_LIST_ADPTR_NULL = PHONE_HMI_HEADER_ID_START + 6742;
    public static final int RLF_CSC_CALLDATA_LIST_OR_MCNTCT_ADPTR_VALUE_NULL = PHONE_HMI_HEADER_ID_START + 6743;
    public static final int RLF_HM_RLF_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6744;
    public static final int DDP_OPDLC_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6746;
    public static final int DDP_OSDLC_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6747;
    public static final int DDP_OMPSC_IDVC_SETTINGS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6748;
    public static final int DDP_SPEP_ONBT_DVC_CAPBLTS_UPDTD_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6749;
    public static final int DDP_SPEP_ONBT_DVC_CAPBLTS_UPDTD_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6750;
    public static final int DDP_NOASS_MPRGRS_TIME_HNDLR_OR_MRNNBLE_NULL = PHONE_HMI_HEADER_ID_START + 6751;
    public static final int DDP_NOASS_MENDLESS_PRGRS_TIME_HNDLR_OR_MPAIRING_RNNBLE_NULL
            = PHONE_HMI_HEADER_ID_START + 6752;
    public static final int DDP_PPB_MESSAGE_NULL = PHONE_HMI_HEADER_ID_START + 6753;
    public static final int DDP_PPB_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6754;
    public static final int DDP_OFLC_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6755;
    public static final int DDP_OHSC_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6756;
    public static final int DDP_OA2SC_IPRFLE_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6757;
    public static final int DDP_OASC_IPRFLE_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6758;
    public static final int DDP_OPSC_IPRFLE_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6759;
    public static final int DDP_OPSC_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6760;
    public static final int DDP_ISPPS_STRT_PRJCTN_POPUP_HNDLR_NULL = PHONE_HMI_HEADER_ID_START + 6761;
    public static final int DDP_ISPPS_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 6762;
    public static final int DDP_OPASC_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6763;
    public static final int DDP_MF_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6764;
    public static final int DDP_EPT_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6765;
    public static final int DDP_STMPF_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6766;
    public static final int DDP_LA_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6767;
    public static final int DDP_CEFII_NO_RCVRS_FOUND = PHONE_HMI_HEADER_ID_START + 6768;
    public static final int DDP_SDLFDS_MDVC_LIST_VIEW_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6769;
    public static final int DDP_NSSTM_NO_RCVRS_FOUND = PHONE_HMI_HEADER_ID_START + 6770;
    public static final int DDP_NSSTM_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6771;
    public static final int PBMLPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6772;
    public static final int PBMLPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6773;
    public static final int PBMLPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6774;
    public static final int PBMLPH_SRVB_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6775;
    public static final int PU0047PH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6776;
    public static final int PU0047PH_OR_INTENT_OR_GET_ACTION_NULL = PHONE_HMI_HEADER_ID_START + 6777;
    public static final int DDP_RPDV_PROFILE_DETAILS_NULL = PHONE_HMI_HEADER_ID_START + 6778;
    public static final int DDP_RV_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6779;
    public static final int DDP_RFDV_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6780;
    public static final int DDP_OCS_DVC_DETAILS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6781;
    public static final int PCDDF_OC_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 6783;
    public static final int PCDDF_OCV_MDVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6784;
    public static final int PCDDF_DD_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6785;
    public static final int DDP_OPS_MENDLESS_PRGRSS_TIME_HNDLR_OR_MPAIRING_RNNBL_NULL
            = PHONE_HMI_HEADER_ID_START + 6786;
    public static final int DDP_GPN_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6787;
    public static final int DDP_STPFS_MENDLESS_PRGRSS_TIME_HNDLR_OR_MPAIRING_RNNBL_NULL
            = PHONE_HMI_HEADER_ID_START + 6788;
    public static final int DDP_GCD_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6789;
    public static final int DDP_GCED_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6790;
    public static final int DDP_GFDLI_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6791;
    public static final int DDP_SFD_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6792;
    public static final int DDM_GPDL_PAIRED_DVC_LIST_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6793;
    public static final int DDM_INICSFAD_DVC_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6794;
    public static final int DDM_UPDLODDC_DVC_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6795;
    public static final int DDM_SDM_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6796;
    public static final int DDM_SDS_MDVC_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6797;
    public static final int DDM_CD_MDVC_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6798;
    public static final int DDM_CB_MDVC_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6799;
    public static final int DDP_GFDC_FVRT_DVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6800;
    public static final int DDP_RCD_MDVC_DETAILS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6801;
    public static final int DDP_DCP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6802;
    public static final int DDP_GDCEDD_DVCS_NULL = PHONE_HMI_HEADER_ID_START + 6803;
    public static final int DDP_GDCEDD_CNCTD_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6804;
    public static final int DDP_GDLEDD_DVCS_NULL = PHONE_HMI_HEADER_ID_START + 6805;
    public static final int DDP_GDLEDD_CNCTD_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6806;
    public static final int DDP_CFD_CNCTD_DVC_NULL_EMPTY = PHONE_HMI_HEADER_ID_START + 6807;
    public static final int DDP_CSD_CNCTD_DVC_NULL_EMPTY = PHONE_HMI_HEADER_ID_START + 6808;
    public static final int DDP_CSD_CNCTD_DVCS_NULL_EMPTY = PHONE_HMI_HEADER_ID_START + 6809;
    public static final int DDM_STOP_DM_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6810;
    public static final int DDM_GIRFD_MID_RQSTD_FOR_DSCNCT_NULL = PHONE_HMI_HEADER_ID_START + 6811;
    public static final int DDM_OPSC_PAIRED_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6812;
    public static final int DDM_OPSC_INPRGRSS_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6813;
    public static final int DDM_OPSC_SUCCESS_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6814;
    public static final int DDM_SPD_PAIRED_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6815;
    public static final int DDM_SPDD_PAIRED_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6816;
    public static final int DDM_OSPR_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6817;
    public static final int DDM_OPDLC_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6818;
    public static final int DDM_OBDF_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6819;
    public static final int DDM_OBDVCF_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6820;
    public static final int DDM_CFS_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6821;
    public static final int DDM_GSCD_SRTD_DVC_ID_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6822;
    public static final int DDM_GSCD_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6823;
    public static final int DDM_GSCD_SRTD_CNCTD_DVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6824;
    public static final int DDM_GCD_CNCTD_DVC_LIST_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6825;
    public static final int DDM_GCD_CNCTD_DVC_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6826;
    public static final int DDM_GCD_MPAIRED_DVC_LIST_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6827;
    public static final int DDM_DFD_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6828;
    public static final int DDM_DFD_MCNCTN_CHNG_LSTNR_MID_RQSTD_FOR_DSCNCT_NULL = PHONE_HMI_HEADER_ID_START + 6829;
    public static final int DDM_RCD_MCNCTN_CHNG_LSTNR_MID_RQSTD_FOR_DSCNCT_NULL = PHONE_HMI_HEADER_ID_START + 6830;
    public static final int DDM_UCDD_CNCTD_DVC_LIST_MAP_NULL_OR_EMPTY = PHONE_HMI_HEADER_ID_START + 6831;
    public static final int DDM_OSPLC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6832;
    public static final int DDM_OSPLC_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6833;
    public static final int DDM_OHCSC_MIPRFL_DTLS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6834;
    public static final int DDM_OA2CSC_MIPRFL_DTLS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6835;
    public static final int DDM_OPCSC_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6836;
    public static final int DDM_OPCSC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6837;
    public static final int DDM_OPCSC_MIPRFL_DTLS_MODEL_NULL = PHONE_HMI_HEADER_ID_START + 6838;
    public static final int DDM_GDCS_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6839;
    public static final int DDM_OSDLC_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6840;
    public static final int DDM_GDS_MDVC_SRVC_INTRFCE_NULL = PHONE_HMI_HEADER_ID_START + 6841;
    public static final int DDM_GCDD_MDVC_SRVC_INTRFCE_NULL = PHONE_HMI_HEADER_ID_START + 6842;
    public static final int DDM_GDHES_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6843;
    public static final int DDM_GDHES_PAIRED_DVC_LIST_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6844;
    public static final int DDM_OAGSC_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6845;
    public static final int DDM_OMPSC_MCNNCTN_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6846;
    public static final int DDM_GMPS_MIS_MLTI_PHN_SPRT_ENBLD_NULL = PHONE_HMI_HEADER_ID_START + 6847;
    public static final int DDM_SAP_MDVC_SRVC_INTRFCE_NULL = PHONE_HMI_HEADER_ID_START + 6849;
    public static final int DDM_SAP_DVC_ID_NULL = PHONE_HMI_HEADER_ID_START + 6850;
    public static final int DDM_GAPFS_MACTV_PHN_NULL = PHONE_HMI_HEADER_ID_START + 6851;
    public static final int DDM_GPSS_SUPPORTING_PRFL_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6852;
    public static final int DDM_GPSS_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6853;
    public static final int DDM_PBT_MPHN_SRVC_INTRFCE_NULL_OR_DVC_DTLS_MDL_NULL = PHONE_HMI_HEADER_ID_START + 6854;
    public static final int DDM_PRT_MPHN_SRVC_INTRFCE_OR_DVC_DTLS_MDL_NULL = PHONE_HMI_HEADER_ID_START + 6855;
    public static final int DDM_OPASC_MPRSNL_ACT_STATUS_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 6856;
    public static final int DDM_SDPS_MDVC_SRVC_INTERFACE_NULL = PHONE_HMI_HEADER_ID_START + 6857;
    public static final int DDM_GMA_MPHN_SRVC_INTRFCE_NULL = PHONE_HMI_HEADER_ID_START + 6858;
    public static final int CSA_OR_MPHN_FRGMNT_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6859;
    public static final int CSA_OP_MPHN_FRGMNT_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6860;
    public static final int CSA_CS_SHORTCUT_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 6861;
    public static final int CSA_CS_UNKNOWN_SCREEN_ID_NULL = PHONE_HMI_HEADER_ID_START + 6862;
    public static final int PBDCH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6863;
    public static final int PBDCH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6864;
    public static final int PBDCH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6865;
    public static final int PBDCH_SRIB_REMOTE_VIEW_OR_DRAWABLE_NULL = PHONE_HMI_HEADER_ID_START + 6866;
    public static final int PBDCH_SRVB_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6867;
    public static final int PBDCH_SRVB_POPUP_MNGR_NULL = PHONE_HMI_HEADER_ID_START + 6868;
    public static final int PBL_SHORTCUT_ID_NULL = PHONE_HMI_HEADER_ID_START + 6869;
    public static final int PBL_PHONEBOOK_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6870;
    public static final int PASEH_HM_PHN_CALLBACK_MNGR_MDL_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6871;
    public static final int PRWF_RS_CALL_LIST_EMPTY_OR_NULL = PHONE_HMI_HEADER_ID_START + 6872;
    public static final int PRWF_SDD_CALL_LIST_EMPTY_OR_NULL = PHONE_HMI_HEADER_ID_START + 6873;
    public static final int PRWF_SDD_MCALL_DETAILS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6874;
    public static final int SAA_OC_SHORTCUT_INTENT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6875;
    public static final int SAA_OC_SHORTCUT_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 6876;
    public static final int PMBS_PBI_BUNDLE_NULL = PHONE_HMI_HEADER_ID_START + 6877;
    public static final int PMBS_DTB_DRAWABLE_NULL = PHONE_HMI_HEADER_ID_START + 6878;
    public static final int WID_OD_GET_ITEM_OFFSETS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6879;
    public static final int DSEH_HM_PHN_CALLBACK_MNGR_MDL_INSTANCE_NULL = PHONE_HMI_HEADER_ID_START + 6880;
    public static final int DSEH_NSS_HASHMAP_NULL = PHONE_HMI_HEADER_ID_START + 6881;
    public static final int DMIPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6882;
    public static final int DMIPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6883;
    public static final int DMIPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6884;
    public static final int DMIPH_OR_INTENT_NULL = PHONE_HMI_HEADER_ID_START + 6885;
    public static final int PFWF_SDD_CALL_LIST_EMPTY_OR_NULL = PHONE_HMI_HEADER_ID_START + 6886;
    public static final int PFWF_SDD_MCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6887;
    public static final int PFWF_SDD_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6888;
    public static final int PFWF_OC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6891;
    public static final int PFWF_OPDLC_DVC_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6892;
    public static final int PFWF_LA_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6893;
    public static final int PFWF_DN_DVC_OR_PRFL_MAP_NULL = PHONE_HMI_HEADER_ID_START + 6894;
    public static final int PFWF_DN_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6895;
    public static final int PFWF_CEFII_RECEIVERS_NULL = PHONE_HMI_HEADER_ID_START + 6896;
    public static final int PFWF_LS_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6897;
    public static final int PFWF_SCTT_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6898;
    public static final int PFWF_SCTT_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6899;
    public static final int PFWF_SMCTT_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6900;
    public static final int PFWF_SMCTT_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6901;
    public static final int PFWF_RCT_MCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6902;
    public static final int PFWF_RMCT_MCALL_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6903;
    public static final int PFWF_GCC_CALL_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6904;
    public static final int PFWF_GCC_CALL_DATA_LIST_NULL = PHONE_HMI_HEADER_ID_START + 6905;
    public static final int DSP_AV_DVC_SETTINGS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6906;
    public static final int DSP_RV_DVC_SETTINGS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6907;
    public static final int DSP_ODDSC_IDVC_SETTINGS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6908;
    public static final int PCH_DCP_DVC_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6909;
    public static final int PCH_DCP_MDVC_DTLS_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6910;
    public static final int DSP_OGDSC_IDVC_SETTINGS_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 6911;
    public static final int DCOMPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6912;
    public static final int DCOMPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6913;
    public static final int DCOMPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6914;
    public static final int DCOMPH_CA_SDVC_DATA_OR_SDVC_DTLS_PRSNTR_OR_SDVC_SETTINGS_PRSNTR_NULL
            = PHONE_HMI_HEADER_ID_START + 6915;
    public static final int MFLPH_SP_MPOPUP_PRSNTR_NULL = PHONE_HMI_HEADER_ID_START + 6916;
    public static final int MFLPH_SP_MCONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 6917;
    public static final int MFLPH_SRVT_REMOTE_VIEWS_NULL = PHONE_HMI_HEADER_ID_START + 6918;
    public static final int PH_CIF_EXIT_FAVORITE_INFO_ENTRY_WITHOUT_INTERACTION
            = PHONE_HMI_HEADER_ID_START + 6919;
    public static final int CONTACT_INFO_FRAGMENT_EXIT_FAVORITE_PHONE_BOOK_INFO_ENTRY
            = PHONE_HMI_HEADER_ID_START + 6920;
    public static final int CONTACT_INFO_FRAGMENT_ONPAUSE_INVALID_ENTRY_TYPE
            = PHONE_HMI_HEADER_ID_START + 6921;
    public static final int BBF_NMCCC_CDDF_NULL
            = PHONE_HMI_HEADER_ID_START + 6922;
    public static final int BBF_NMCCC_MISSED_COUNT
            = PHONE_HMI_HEADER_ID_START + 6923;
    public static final int BBF_NMCCC_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 6924;
    public static final int DDP_PAIR_SUCCESS_IS_CALL_ACTIVE =
            PHONE_HMI_HEADER_ID_START + 6925;
    public static final int DDP_PAIR_SUCCESS_IS_MULTIPHONE_SUPPORT =
            PHONE_HMI_HEADER_ID_START + 6926;
    public static final int DDP_PAIR_SUCCESS_NEW_DEVICE_ID =
            PHONE_HMI_HEADER_ID_START + 6927;
    public static final int DDP_PAIR_SUCCESS_CONNECTED_DEVICE_COUNT =
            PHONE_HMI_HEADER_ID_START + 6928;
    public static final int DDP_PAIR_SUCCESS_PAIRED_DEVICE_NULL =
            PHONE_HMI_HEADER_ID_START + 6929;
    public static final int CLA_CL_CONNECTING_SHOWING
            = PHONE_HMI_HEADER_ID_START + 6930;
    public static final int CLA_PROJECTION_SCREEN_SHOWING
            = PHONE_HMI_HEADER_ID_START + 6931;
    public static final int CDF_CAR_LIFE_STATUS = PHONE_HMI_HEADER_ID_START + 6933;
    public static final int CDF_SCRN_TRNSTN_STATUS = PHONE_HMI_HEADER_ID_START + 6934;
    public static final int DSI_SCREEN_TRSTN_STATUS = PHONE_HMI_HEADER_ID_START + 6935;
    public static final int NCM_GET_MISSED_CALL_PS_NULL = PHONE_HMI_HEADER_ID_START + 6936;
    public static final int CANCEL_MISSED_CALL_NOTIFICATION_ID = PHONE_HMI_HEADER_ID_START + 6937;
    public static final int NCM_ON_HFP_CONNECTION_STATUS_CHANGED_DEVICE =
            PHONE_HMI_HEADER_ID_START + 6938;
    public static final int NCM_DND_STATUS_CHANGED = PHONE_HMI_HEADER_ID_START + 6939;
    public static final int DND_CUSTOM_ON_HFP_STATUS_CHANGED_STATUS
            = PHONE_HMI_HEADER_ID_START + 6940;
    public static final int DND_CUSTOM_ON_HFP_STATUS_CHANGED_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 6941;
    public static final int DND_CUSTOM_ON_HFP_STATUS_CHANGED_SELECTED_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 6942;
    public static final int DND_CUSTOM_DND_SETTINGS_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 6943;
    public static final int DND_CUSTOM_ON_HFP_DEVICEDATA_NULL
            = PHONE_HMI_HEADER_ID_START + 6944;
    public static final int FAVORITE_CONTACT_NULL
            = PHONE_HMI_HEADER_ID_START + 6945;
    public static final int REPLACE_CONNECED_SHOW_FAV_DETAILS_LIST_SIZE_FCF
            = PHONE_HMI_HEADER_ID_START + 6946;
    public static final int CONTACT_INFO_FRAGMENT_ON_FAVOURITE_ITEM_CLICK_ENTRY_TYPE =
            PHONE_HMI_HEADER_ID_START + 6947;
    public static final int CONTACT_INFO_FRAGMENT_ADD_FAV_CONTACT =
            PHONE_HMI_HEADER_ID_START + 6948;
    public static final int CONTACT_INFO_FRAGMENT_UPDATE_FAVOURITE_CONTACT_IS_FAV =
            PHONE_HMI_HEADER_ID_START + 6949;
    public static final int REPLACE_CONNECED_SHOW_FAV_DETAILS_LIST_SIZE =
            PHONE_HMI_HEADER_ID_START + 6950;
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_ITEM_NUMBER =
            PHONE_HMI_HEADER_ID_START + 6951;
    public static final int PHONE_CARLIFE_ACTIVITY_DEVICE_LIST_IS_EMPTY
            = PHONE_HMI_HEADER_ID_START + 6945;
    public static final int PHONE_CARLIFE_ACTIVITY_ONCREATE
            = PHONE_HMI_HEADER_ID_START + 6946;
    public static final int PHONE_CARLIFE_ACTIVITY_ONRESUME
            = PHONE_HMI_HEADER_ID_START + 6947;
    public static final int PHONE_CARLIFE_ACTIVITY_ONPAUSE
            = PHONE_HMI_HEADER_ID_START + 6948;
    public static final int PHONE_CARLIFE_DEVICE_LIST_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 6949;
    public static final int PHONE_CARLIFE_DEVICE_LIST_UPDATING
            = PHONE_HMI_HEADER_ID_START + 6950;
    public static final int PHONE_HMI_BROADCAST_CONNECTING_UPDATED
            = PHONE_HMI_HEADER_ID_START + 6951;
    public static final int PHONE_HMI_BROADCAST_CONNECTING_IGNORED
            = PHONE_HMI_HEADER_ID_START + 6952;
    public static final int PHONE_MENU_BAR_PHONE_SIGNAL_STRENGTH
            = PHONE_HMI_HEADER_ID_START + 6953;
    public static final int PHONE_MENU_BAR_SIGNAL_STRENGTH
            = PHONE_HMI_HEADER_ID_START + 6954;
    public static final int PHONE_MENU_BAR_PHONE_SIGNAL_STRENGTH_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 6955;
    public static final int PHONE_MENU_BAR_SIGNAL_STRENGTH_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 6956;
    public static final int DDP_IS_CL_PRJN_ACTIVE = PHONE_HMI_HEADER_ID_START + 6957;
    public static final int DEV_DATA_HMI = PHONE_HMI_HEADER_ID_START + 6958;
    public static final int PHONE_HMI_BROADCAST_DDM_NULL = PHONE_HMI_HEADER_ID_START + 6960;
    public static final int PBR_DEVICE_DATA_NULL = PHONE_HMI_HEADER_ID_START + 6961;
    public static final int IS_CALL_TAB_ACTIVE_EPF
            = PHONE_HMI_HEADER_ID_START + 6963;
    public static final int HIDE_CALL_TAB_LANG_CHANGE
            = PHONE_HMI_HEADER_ID_START + 6964;
    public static final int CALL_SCREEN_SHOWING
            = PHONE_HMI_HEADER_ID_START + 6965;
    public static final int WIDGET_CALL_STATUS_CHECKER_CALL_ACTIVE_BROADCAST_TO_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 6984;
    public static final int WIDGET_CALL_STATUS_CHECKER_CALL_ACTIVE_BROADCAST_TO_PROJECTION_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 6985;
    public static final int PBF_OAGSC_PHONE_BOOK_FRAGMENT_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 6992;
    public static final int PBF_OAGSC_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 6993;
    public static final int PBF_OAGSC_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 6994;
    public static final int RF_OAGSC_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 6995;
    public static final int RF_OAGSC_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 6996;
    public static final int PMA_ON_RESUME_CUSTOM_INTENT
            = PHONE_HMI_HEADER_ID_START + 6997;
    public static final int PMA_ON_RESUME_IGNORE_A2DP
            = PHONE_HMI_HEADER_ID_START + 6998;
    public static final int PBR_HANDLE_BROADCAST_RECEIVER_IGNORE_A2DP
            = PHONE_HMI_HEADER_ID_START + 6999;
    public static final int PMA_ON_RESUME_NO_KEY_IN_INTENT
            = PHONE_HMI_HEADER_ID_START + 7000;
    public static final int PMA_ON_RESUME_NULL_CUSTOM_INTENT
            = PHONE_HMI_HEADER_ID_START + 7001;
    public static final int SHOW_LETTER_POPUP
            = PHONE_HMI_HEADER_ID_START + 7002;
    public static final int EXECUTE_STEPS_UP
            = PHONE_HMI_HEADER_ID_START + 7003;
    public static final int CONTACT_LIST_FAST_SCROLLING_STATUS
            = PHONE_HMI_HEADER_ID_START + 7004;
    public static final int IS_ABC_JUMP_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 7005;
    public static final int ENABLE_ABC_JUMP_MODE_PARAMS
            = PHONE_HMI_HEADER_ID_START + 7006;
    public static final int ABC_JUMP_MODE_ENABLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7007;
    public static final int HIDDEN_ABC_JUMP_MODE_INDEX_PARAMS
            = PHONE_HMI_HEADER_ID_START + 7008;
    public static final int CURRENT_POSITION_SECTION_NAME_MATCHED
            = PHONE_HMI_HEADER_ID_START + 7009;
    public static final int POSITION_IN_INDEX_LIST
            = PHONE_HMI_HEADER_ID_START + 7010;
    public static final int NEXT_ABC_JUMP_POSITION
            = PHONE_HMI_HEADER_ID_START + 7011;
    public static final int NEXT_ABC_JUMP_CHARACTER
            = PHONE_HMI_HEADER_ID_START + 7012;
    public static final int POSITION_BEFORE_MAIN_CONTACT
            = PHONE_HMI_HEADER_ID_START + 7013;
    public static final int SECTION_NAME_MATCHED
            = PHONE_HMI_HEADER_ID_START + 7014;
    public static final int HIDDEN_ABC_JUMP_APPLIED_STEP_SIZE_PARAMS
            = PHONE_HMI_HEADER_ID_START + 7015;
    public static final int HIDDEN_ABC_JUMP_APPLIED_STEP_SIZE
            = PHONE_HMI_HEADER_ID_START + 7016;
    public static final int EXECUTE_STEPS_DOWN
            = PHONE_HMI_HEADER_ID_START + 7017;
    public static final int INDEX_NOT_FOUND
            = PHONE_HMI_HEADER_ID_START + 7018;
    public static final int ENABLE_LETTER_POPUP
            = PHONE_HMI_HEADER_ID_START + 7019;
    public static final int CONTACT_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 7020;
    public static final int ENABLE_LETTER_POPUP_FOR_CONSTANT_SEARCH
            = PHONE_HMI_HEADER_ID_START + 7021;
    public static final int NORMALISED_TEXT
            = PHONE_HMI_HEADER_ID_START + 7022;
    public static final int ADAPTER_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 7023;
    public static final int PHONE_MENU_BAR_UPDATE_AS_NULL
            = PHONE_HMI_HEADER_ID_START + 7024;
    public static final int PHONE_MENU_BAR_UPDATE_SIGNAL_STRENGTH
            = PHONE_HMI_HEADER_ID_START + 7025;
    public static final int DDP_GET_RESET_AUTO_CONNECTION = PHONE_HMI_HEADER_ID_START + 7027;
    public static final int DDP_SET_RESET_AUTO_CONNECTION = PHONE_HMI_HEADER_ID_START + 7028;
    public static final int PHONE_HMI_BROADCAST_SWC_OK_INCOMING_CALL
            = PHONE_HMI_HEADER_ID_START + 7032;
    public static final int PBR_ACTION_ACCEPT_AND_TRANSFER_CALLDATA_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7033;
    public static final int PBR_NO_INCOMING_CALL_SHOWING
            = PHONE_HMI_HEADER_ID_START + 7034;
    public static final int VNPC_POPUP_HANDLER_SHOW_POPUP_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7035;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_RECEIPT_NO
            = PHONE_HMI_HEADER_ID_START + 7036;
    public static final int VNPC_POPUP_HANDLER_SHOW_POPUP_CONTEXT_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7037;
    public static final int VNPC_POPUP_HANDLER_REMOTE_VIEW_TEXT_REMOTE_VIEWS_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7038;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_REMOTE_VIEW_BUTTON
            = PHONE_HMI_HEADER_ID_START + 7039;
    public static final int VNPC_POPUP_REMOTE_VIEW_BUTTON_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 7040;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_LISTVIEW_GETVIEW
            = PHONE_HMI_HEADER_ID_START + 7041;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_STATE_CHANGE_PARAM
            = PHONE_HMI_HEADER_ID_START + 7042;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_INVALID_ID
            = PHONE_HMI_HEADER_ID_START + 7043;
    public static final int VR_NO_PHONE_CONNECTED_COMPLETE_ID
            = PHONE_HMI_HEADER_ID_START + 7044;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_CANCEL_POPUP
            = PHONE_HMI_HEADER_ID_START + 7045;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_CANCEL_RETURN
            = PHONE_HMI_HEADER_ID_START + 7046;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7047;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_MANAGER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7048;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_INVALID_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 7049;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_ON_RECEIVE
            = PHONE_HMI_HEADER_ID_START + 7050;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_ON_RECEIVE_INVALID
            = PHONE_HMI_HEADER_ID_START + 7051;
    public static final int VR_NO_PHONE_IS_CONNECTED_POPUP_INVALID_ID
            = PHONE_HMI_HEADER_ID_START + 7052;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_SHOW_DEVICE_MANAGER
            = PHONE_HMI_HEADER_ID_START + 7053;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_SET_TEXT_FOR_ALL_VARIANTS
            = PHONE_HMI_HEADER_ID_START + 7054;
    public static final int VR_NO_PHONE_CONNECTED_POPUP_SHOE_POPUP
            = PHONE_HMI_HEADER_ID_START + 7055;
    public static final int PHONE_HMI_BROADCAST_VR_NO_PHONE_CONNECTED_SHOW_POPUP
            = PHONE_HMI_HEADER_ID_START + 7056;

    public static final int DISABLE_BACKGROUND
            = PHONE_HMI_HEADER_ID_START + 7058;
    public static final int ENABLE_BACKGROUND
            = PHONE_HMI_HEADER_ID_START + 7059;
    public static final int CONTACT_INFO_DISPLAY_BG
            = PHONE_HMI_HEADER_ID_START + 7060;
    public static final int CONTACT_INFO_REMOVE_BG
            = PHONE_HMI_HEADER_ID_START + 7061;
    public static final int DEVICE_INQUIRY_DISPLAY_BG
            = PHONE_HMI_HEADER_ID_START + 7062;
    public static final int DEVICE_INQUIRY_REMOVE_BG
            = PHONE_HMI_HEADER_ID_START + 7063;
    public static final int DEVICE_SETTINGS_DISPLAY_BG
            = PHONE_HMI_HEADER_ID_START + 7064;
    public static final int DEVICE_SETTINGS_REMOVE_BG
            = PHONE_HMI_HEADER_ID_START + 7065;
    public static final int DND_SETTING_DISPLAY_BG
            = PHONE_HMI_HEADER_ID_START + 7066;
    public static final int DND_SETTING_REMOVE_BG
            = PHONE_HMI_HEADER_ID_START + 7067;
    public static final int EDIT_DIALPAD_DISPLAY_BG
            = PHONE_HMI_HEADER_ID_START + 7068;
    public static final int EDIT_DIALPAD_REMOVE_BG
            = PHONE_HMI_HEADER_ID_START + 7069;
    public static final int DISABLE_BGND_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 7070;
    public static final int ENABLE_BGND_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 7071;
    public static final int ICH_CALL_BACK_NULL
            = PHONE_HMI_HEADER_ID_START + 7072;
    public static final int CID_INCOMING_BGND_NULL
            = PHONE_HMI_HEADER_ID_START + 7073;
    public static final int DIF_INCOMING_BGND_NULL
            = PHONE_HMI_HEADER_ID_START + 7074;
    public static final int DSF_INCOMING_BGND_NULL
            = PHONE_HMI_HEADER_ID_START + 7075;
    public static final int DND_INCOMING_BGND_NULL
            = PHONE_HMI_HEADER_ID_START + 7076;
    public static final int END_INCOMING_BGND_NULL
            = PHONE_HMI_HEADER_ID_START + 7077;
    public static final int PHONE_UTILITIES_END_NUMBER_INDEX
            = PHONE_HMI_HEADER_ID_START + 7078;
    public static final int PHONE_UTILITIES_SEARCH_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7079;
    public static final int PHONE_UTILITIES_SEARCH_RESULT_FORMATTED
            = PHONE_HMI_HEADER_ID_START + 7080;
    public static final int PHONE_UTILITIES_IS_SPECIAL_CHARACTER_PRESENT
            = PHONE_HMI_HEADER_ID_START + 7082;
    public static final int PHONE_KEYPAD_FRAGMENT_ADD_CURSOR_POSITION
            = PHONE_HMI_HEADER_ID_START + 7083;
    public static final int PHONE_KEYPAD_FRAGMENT_POTRAIT_CALL_SEARCH_TEXT
            = PHONE_HMI_HEADER_ID_START + 7088;
    public static final int PHONE_KEYPAD_FRAGMENT_SEARCH_TEXT
            = PHONE_HMI_HEADER_ID_START + 7089;
    public static final int PHONE_KEYPAD_FRAGMENT_POTRAIT_SEARCH_TEXT
            = PHONE_HMI_HEADER_ID_START + 7091;
    public static final int ADDED_CALL_VIEW_AFTER_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7097;
    public static final int ADDED_SIRI_CALL_VIEW_AFTER_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7098;
    public static final int PHONE_FAVORITE_ON_DESTROY_CALL_COUNT
            = PHONE_HMI_HEADER_ID_START + 7099;
    public static final int PHONE_RECENT_ON_DESTROY_CALL_COUNT
            = PHONE_HMI_HEADER_ID_START + 7100;
    public static final int KEYPAD_FRAGMENT_LEFT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7101;
    public static final int KEYPAD_FRAGMENT_RIGHT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7102;
    public static final int KEYPAD_FRAGMENT_ADD_TEMP_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7103;
    public static final int KEYPAD_FRAGMENT_CURSOR_LEFT_NUMBER_ADD
            = PHONE_HMI_HEADER_ID_START + 7104;
    public static final int KEYPAD_FRAGMENT_SEARCH_NOT_POSSIBLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7105;
    public static final int KEYPAD_FRAGMENT_DELETE_CURSOR_POSITION
            = PHONE_HMI_HEADER_ID_START + 7106;
    public static final int KEYPAD_FRAGMENT_DELETE_LEFT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7107;
    public static final int KEYPAD_FRAGMENT_DELETE_RIGHT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7108;
    public static final int KEYPAD_FRAGMENT_DELETE_TEMP_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7109;
    public static final int KEYPAD_FRAGMENT_CURSOR_LEFT_NUMBER_DELETE
            = PHONE_HMI_HEADER_ID_START + 7110;
    public static final int KEYPAD_FRAGMENT_DELETE_LEFT_NUBER_EMPTY
            = PHONE_HMI_HEADER_ID_START + 7111;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_ADD_NUMBER_IS_AUTO_FILLED
            = PHONE_HMI_HEADER_ID_START + 7112;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_ADD_NUMBER_CURSOR_POSITION
            = PHONE_HMI_HEADER_ID_START + 7113;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_ADD_NUMBER_FULL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7114;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_LEFT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7115;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_RIGHT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7116;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_ADD_TEMP_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7117;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_CURSOR_LEFT_NUMBER_ADD
            = PHONE_HMI_HEADER_ID_START + 7118;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_SEARCH_NOT_POSSIBLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7119;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_DELETE_NUMBER_IS_AUTO_FILLED
            = PHONE_HMI_HEADER_ID_START + 7120;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_DELETE_CURSOR_POSITION
            = PHONE_HMI_HEADER_ID_START + 7121;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_DELETE_NUMBER_FULL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7122;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_DELETE_LEFT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7123;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_DELETE_RIGHT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7124;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_DELETE_TEMP_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7125;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_CURSOR_LEFT_NUMBER_DELETE
            = PHONE_HMI_HEADER_ID_START + 7126;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_IS_AUTO_FILLED
            = PHONE_HMI_HEADER_ID_START + 7127;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_CURSOR_POSITION
            = PHONE_HMI_HEADER_ID_START + 7128;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_FULL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7129;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_LEFT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7130;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_RIGHT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7131;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_TEMP_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7132;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_CURSOR_LEFT_NUMBER_ADD
            = PHONE_HMI_HEADER_ID_START + 7133;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_SEARCH_NOT_POSSIBLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7134;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_NUMBER_IS_AUTO_FILLED
            = PHONE_HMI_HEADER_ID_START + 7135;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_CURSOR_POSITION
            = PHONE_HMI_HEADER_ID_START + 7136;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_NUMBER_FULL_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7137;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_LEFT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7138;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_RIGHT_CURSOR_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7139;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_TEMP_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7140;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_CURSOR_LEFT_NUMBER_DELETE
            = PHONE_HMI_HEADER_ID_START + 7141;
    public static final int KEYPAD_FRAGMENT_ADD_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7142;
    public static final int KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7143;
    public static final int KEYPAD_FRAGMENT_PORTRAIT_ADD_NUMBER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7144;
    public static final int KEYPAD_CALL_PORTARIT_FRAGMENT_CLEAR_NUMBER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 7145;
    public static final int KEYPAD_FRAGMENT_CLEAR_NUMBER_ENTRY
            = PHONE_HMI_HEADER_ID_START + 7146;
    public static final int PF_SWITCH_TAB_ON_PROFILE_CHANGE_SET_LASTVIEWTAB
            = PHONE_HMI_HEADER_ID_START + 7147;
    public static final int PF_SWITCH_TAB_ON_PROFILE_CHANGE_SET_CALLTAB
            = PHONE_HMI_HEADER_ID_START + 7148;
    public static final int PHONE_BOOK_MODEL_ON_BIND_SUCCESS
            = PHONE_HMI_HEADER_ID_START + 7149;
    public static final int PBM_FETCH_CONTACT_LIST_FOR_FIRST_TIME_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7150;
    public static final int PBM_FETCH_CONTACT_LIST_FOR_FIRST_TIME_DOWNLOAD_STATUS
            = PHONE_HMI_HEADER_ID_START + 7152;
    public static final int CLFWCS_SEARCH_RELATIVE_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 7153;
    public static final int PBM_FETCH_CONTACT_TASK_ON_POST_EXECUTE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7154;
    public static final int PBM_NOTIFY_FETCH_COMPLETE_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7155;
    public static final int PBM_NOTIFY_FETCH_COMPLETE_DOWNLOAD_STATUS
            = PHONE_HMI_HEADER_ID_START + 7156;
    public static final int PBM_FCL_ON_BIND_SUCCESS_DEVICE_ID_NULL
            = PHONE_HMI_HEADER_ID_START + 7157;
    public static final int PBM_NOTIFY_FETCH_COMPLETE_DEVICE_ID_NULL
            = PHONE_HMI_HEADER_ID_START + 7158;
    public static final int REMOVED_LAST_CALL_VIEW_FROM_STATUS_BAR_DURING_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7159;
    public static final int REMOVED_LAST_SIRI_VIEW_FROM_STATUS_BAR_DURING_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7160;
    public static final int PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_IS_CALL_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7161;
    public static final int PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_CAR_PLAY_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 7162;
    public static final int PHONE_FRAGMENT_SWITCH_TO_CALL_TAB_CALL_DATA_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 7163;
    public static final int CARLIFE_NO_PHONE_ONSTATE_CHANGED_TIMER_STARTED
            = PHONE_HMI_HEADER_ID_START + 7164;
    public static final int CARLIFE_NO_PHONE_ONSTATE_CHANGED_TIMER_COMPLETED
            = PHONE_HMI_HEADER_ID_START + 7165;
    public static final int CARLIFE_NO_PHONE_SHOW_HELP
            = PHONE_HMI_HEADER_ID_START + 7166;
    public static final int CARLIFE_NO_PHONE_RECONNECT_DEVICE
            = PHONE_HMI_HEADER_ID_START + 7167;
    public static final int CARLIFE_NO_PHONE_CANCEL_TIMER
            = PHONE_HMI_HEADER_ID_START + 7168;
    public static final int CARLIFE_NO_PHONE_CANCEL_TIMER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7169;
    public static final int PHONE_HMI_IS_CL_NO_PHONE_CONNECTED_POPUP_TIMER_ALREADY_STARTED
            = PHONE_HMI_HEADER_ID_START + 7170;
    public static final int PHONE_HMI_BROADCAST_BUNDLE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7171;
    public static final int PF_RESET_AUTOCONNECTION_CALLED
            = PHONE_HMI_HEADER_ID_START + 7172;
    public static final int PH_PFP_ON_STOP
            = PHONE_HMI_HEADER_ID_START + 7173;
    public static final int PH_SF_DISMISS_POPUP_CALLED
            = PHONE_HMI_HEADER_ID_START + 7174;
    public static final int DRIVER_DISTRACTION_POPUP_STATE_CHANGE_NOT_CONTAIN_STATIC_MAP
            = PHONE_HMI_HEADER_ID_START + 7175;
    public static final int DRIVER_DISTRACTION_POPUP_STATE_CHANGE_NOT_CONTAIN_LOCAL_MAP
            = PHONE_HMI_HEADER_ID_START + 7176;
    public static final int DDLPOPUP_ACTION_CANCEL_SOURCE
            = PHONE_HMI_HEADER_ID_START + 7177;
    public static final int DDLPOPUP_INSTANCE_NOT_FROM_SRCH_FRGMNT_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 7178;
    public static final int DDLPOPUP_INSTANCE_NOT_FROM_SRCH_FRGMNT
            = PHONE_HMI_HEADER_ID_START + 7179;
    public static final int DDLPOPUP_STATE_CHANGED_SOURCE
            = PHONE_HMI_HEADER_ID_START + 7180;
    public static final int DDLPOPUP_STATE_CHANGED_NOT_FROM_SRCH_FRGMNT_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 7181;
    public static final int DDLPOPUP_STATE_CHANGED_NOT_FROM_SRCH_FRGMNT
            = PHONE_HMI_HEADER_ID_START + 7182;
    public static final int FCPH_SRVB_CONTEXT_GET_RESOURCES_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7183;
    public static final int PHN_FAV_WIDGET_CALL_SCRREN_SINGLE_CALL
            = PHONE_HMI_HEADER_ID_START + 7184;
    public static final int PHN_FAV_WIDGET_CALL_SCRREN_MULTI_CALL
            = PHONE_HMI_HEADER_ID_START + 7185;
    public static final int PHN_RECENT_WIDGET_CALL_SCRREN_SINGLE_CALL
            = PHONE_HMI_HEADER_ID_START + 7186;
    public static final int PHN_RECENT_WIDGET_CALL_SCRREN_MULTI_CALL
            = PHONE_HMI_HEADER_ID_START + 7187;
    public static final int PH_PFP_ON_GET_IS_MODULE_SWITCH
            = PHONE_HMI_HEADER_ID_START + 7188;
    public static final int PH_PFP_ON_GET_LAST_MODULE_PACKAGE_NAME
            = PHONE_HMI_HEADER_ID_START + 7189;
    public static final int PH_PFP_ON_SET_IS_MODULE_SWITCH
            = PHONE_HMI_HEADER_ID_START + 7190;
    public static final int PH_PFP_ON_SET_LAST_MODULE_PACKAGE_NAME
            = PHONE_HMI_HEADER_ID_START + 7191;
    public static final int DDM_PNOTAC_MCNNCTN_CHNG_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 7192;
    public static final int S_INSTANCE_IS_NOT_NULL
            = PHONE_HMI_HEADER_ID_START + 7193;
    public static final int CALL_LIST_VALUE_IS_NULL_OR_EMPTY
            = PHONE_HMI_HEADER_ID_START + 7194;
    public static final int PHN_CONTACT_LIST_PORTRAIT_ADAPTER_FAV_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 7195;
    public static final int PHONE_CONTACT_LIST_ADAPTER_CLICK_FAV_CONTACTLIST_NULL
            = PHONE_HMI_HEADER_ID_START + 7196;
    public static final int PHONE_CONTACT_LIST_ADAPTER_FAV_CLICKLISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 7197;
    public static final int PHONE_CONTACT_LIST_ADAPTER_UPDATE_FAV_VIEW_NAME_EMPTY
            = PHONE_HMI_HEADER_ID_START + 7198;
    public static final int CONTACT_LIST_FRAGMENT_PORTRAIT_ADAPATER_NULL
            = PHONE_HMI_HEADER_ID_START + 7199;
    public static final int CONTACT_LIST_FRAGMENT_PORTRAIT_SCROLL_LEFT_ADAPATER_NULL
            = PHONE_HMI_HEADER_ID_START + 7200;
    public static final int CONTACT_LIST_FRAGMENT_PORTRAIT_BROWSE_ENTER_ADAPATER_NULL
            = PHONE_HMI_HEADER_ID_START + 7201;
    public static final int GRID_SPACING_ITEM_CONTACTLIST_ADAPATER_NULL
            = PHONE_HMI_HEADER_ID_START + 7202;
    public static final int DSEH_BOND_STATUS_HASHMAP_NULL
            = PHONE_HMI_HEADER_ID_START + 7203;
    public static final int PHONE_SSP_BONDED_PAIRING_PROGRESS
            = PHONE_HMI_HEADER_ID_START + 7204;
    public static final int BOND_BONDED_DEVICELISTFORBTSA
            = PHONE_HMI_HEADER_ID_START + 7205;
    public static final int DDM_BB_DEVICELISTFORBTSA_NULL
            = PHONE_HMI_HEADER_ID_START + 7206;
    public static final int PH_DDM_BONDED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7207;
    public static final int DSEL_BONDED_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7208;
    public static final int PSEL_NOTIFY_SCREEN_OFF_STATUS
            = PHONE_HMI_HEADER_ID_START + 7209;
    public static final int PCMM_NOTIFY_SCREEN_OFF_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7210;
    public static final int DDM_NOTIFY_SCREEN_OFF_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7211;
    public static final int PHONE_FRAGMENT_NOTIFY_SCREEN_OFF_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7212;
    public static final int PF_NOTIFY_SCREEN_OFF_STATUS_CHANGED_DLS_GREATER_THAN_ZERO
            = PHONE_HMI_HEADER_ID_START + 7213;
    public static final int DDP_NOTIFY_SCREEN_OFF_STATUS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7214;
    public static final int PF_NOTIFY_SCREEN_OFF_STATUS_CHANGE_NO_DEVICE_PAIRED
            = PHONE_HMI_HEADER_ID_START + 7215;
    public static final int PMBS_CARET_PREV_STATE = PHONE_HMI_HEADER_ID_START + 7216;
    public static final int PMBS_CARET_CURRENT_STATE = PHONE_HMI_HEADER_ID_START + 7217;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_PAUSE_ABC_LISTENER_NULL
            = PHONE_HMI_HEADER_ID_START + 7218;
    public static final int SPPH_SUB_MESSAGE = PHONE_HMI_HEADER_ID_START + 7219;
    public static final int SPPH_ACTIVE_PROFILE = PHONE_HMI_HEADER_ID_START + 7220;
    public static final int DEVICE_SERVICE_EVENT_LISTENER_SEND_PACKAGE_NAME = PHONE_HMI_HEADER_ID_START
            + 7221;
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CLICK_CONTACTS_COUNT
            = PHONE_HMI_HEADER_ID_START + 7222;
    public static final int PHONE_CONTACT_LIST_ADAPTER_ADD_CONTACT_VIEW_CONTACTS_COUNT
            = PHONE_HMI_HEADER_ID_START + 7223;
    public static final int PHONE_CONNECTED_DEVICE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7224;
    public static final int PHONE_HMI_PRIMARY_CONNECTED_DEVICE_NAME_FORMATTED_TEXT
            = PHONE_HMI_HEADER_ID_START + 7225;
    public static final int PHONE_HMI_SECONDARY_CONNECTED_DEVICE_NAME_FORMATTED_TEXT
            = PHONE_HMI_HEADER_ID_START + 7226;
    public static final int PHONE_RLA_ON_CLICK_GROUP_POSITION
            = PHONE_HMI_HEADER_ID_START + 7227;
    public static final int PHONE_RLA_ON_CONTACT_CLICK_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7228;
    public static final int PHONE_RLA_ON_CONTACT_CLICK_NUMBER_TO_DIAL
            = PHONE_HMI_HEADER_ID_START + 7229;
    public static final int DEVICE_LIST_ADAPTER_DRAWABLE_FOR_PROJECTION_IS_CL_SUPPORT
            = PHONE_HMI_HEADER_ID_START + 7230;
    public static final int DL_ADAPTER_DRAWABLE_FOR_PROJECTION_SUPPORTING_PROFILES_NULL
            = PHONE_HMI_HEADER_ID_START + 7231;
    public static final int SRVT_ECALL_TITLE
            = PHONE_HMI_HEADER_ID_START + 7232;
    public static final int SRVT_ECALL_FIRST_TEXT
            = PHONE_HMI_HEADER_ID_START + 7233;
    public static final int SRVT_ECALL_SECOND_TEXT
            = PHONE_HMI_HEADER_ID_START + 7234;
    public static final int PHONE_MENUBAR_OPSC_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7235;
    public static final int PHONE_MENUBAR_OPSC_SIGNAL_STRENGTH
            = PHONE_HMI_HEADER_ID_START + 7236;
    public static final int KF_CC_ONE_NOT_CONFERENCE
            = PHONE_HMI_HEADER_ID_START + 7237;
    public static final int KF_CC_ONE_IS_CONFERENCE_INDEX_ONE
            = PHONE_HMI_HEADER_ID_START + 7238;
    public static final int KF_CC_ONE_IS_CONFERENCE_INDEX_ZERO
            = PHONE_HMI_HEADER_ID_START + 7239;
    public static final int KF_CC_TWO_IS_CONFERENCE_INDEX_ZERO
            = PHONE_HMI_HEADER_ID_START + 7240;
    public static final int KF_CC_TWO_IS_CONFERENCE_INDEX_ONE
            = PHONE_HMI_HEADER_ID_START + 7241;
    public static final int DDM_GET_PAIRED_DEVICES_MAP_SIZE = PHONE_HMI_HEADER_ID_START + 7242;
    public static final int DDM_IS_ANY_PROJECTION_ACTIVE_NULL_DEVICE
            = PHONE_HMI_HEADER_ID_START + 7243;
    public static final int PH_PF_ON_NFY_TP_ACT_CH_FAKEHIGHLIGHT_ALREADY_SETS
            = PHONE_HMI_HEADER_ID_START + 7244;
    public static final int PH_PF_ON_NFY_TP_ACT_CH_FAKEHIGHLIGHT_NOT_SETS_YET
            = PHONE_HMI_HEADER_ID_START + 7245;
    public static final int PH_PF_ON_NFY_TP_ACT_CH_PKG_NAME
            = PHONE_HMI_HEADER_ID_START + 7246;
    public static final int PH_PF_ON_NFY_TP_ACT_CH_PKG_NAME_OR_LAST_PACKAGE_NAME_NULL
            = PHONE_HMI_HEADER_ID_START + 7247;
    public static final int CLA_UPDATED_WITH_CL_NO_PHONE_CONNECTED_FRAGMENT
            = PHONE_HMI_HEADER_ID_START + 7249;
    public static final int CLA_UPDATED_WITH_CL_DEVICE_LIST_FRAGMENT
            = PHONE_HMI_HEADER_ID_START + 7250;
    public static final int CLA_NOT_UPDATED
            = PHONE_HMI_HEADER_ID_START + 7251;
    public static final int CLA_RECONNECT_DEVICE
            = PHONE_HMI_HEADER_ID_START + 7252;
    public static final int CLA_RECONNECT_DEVICE_LIST_EMPTY
            = PHONE_HMI_HEADER_ID_START + 7253;
    public static final int CLA_RECONNECT_DEVICE_LIST_FRAGMENT_NULL
            = PHONE_HMI_HEADER_ID_START + 7254;
    public static final int CLDLF_ADAPTER_OR_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 7255;
    public static final int PHONE_MIS_ENDCALL_TIMER_RUNNING_VALUE_FALSE
            = PHONE_HMI_HEADER_ID_START + 7256;
    public static final int PSEH_RESTENDCALL_TIMER_CALLDATALIST_NULL
            = PHONE_HMI_HEADER_ID_START + 7257;
    public static final int PSEH_RESTENDCALL_TIMER_CALLDATALIST_NOT_NULL
            = PHONE_HMI_HEADER_ID_START + 7258;
    public static final int PH_NOTIFY_CALL_STATUS_CHANGED_APP_RESTART_CALLLIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 7259;
    public static final int PH_NOTIFY_CALL_STATUS_CHANGED_APP_RESTART_CALLLIST_NULL
            = PHONE_HMI_HEADER_ID_START + 7260;
    public static final int PHONE_MENUBAR_FAKE_HIGHLIGHT_STATUS = PHONE_HMI_HEADER_ID_START + 7261;
    public static final int PHONE_MENUBAR_FAKE_HIGHLIGHT_MENUBAR_NULL
            = PHONE_HMI_HEADER_ID_START + 7262;
    public static final int PHONE_MENUBAR_APPS_HIGHLIGHTED = PHONE_HMI_HEADER_ID_START + 7263;
    public static final int PHONE_MENUBAR_APPS_HIGHLIGHT_REMOVED = PHONE_HMI_HEADER_ID_START + 7264;
    public static final int PHONE_MAIN_ACTIVITY_CL_SHW_STATUS
            = PHONE_HMI_HEADER_ID_START + 7265;
    public static final int PDP_CL_SCRN_SHW_STATUS = PHONE_HMI_HEADER_ID_START + 7266;
    public static final int PHONE_MENU_BAR_APP_COUNT
            = PHONE_HMI_HEADER_ID_START + 7267;
    public static final int MENUBAR_UPDATION_NOT_REQD_FOR_ECALL
            = PHONE_HMI_HEADER_ID_START + 7268;
    public static final int MENUBAR_UPDATION_NOT_REQD_FOR_ASSIST_CALL
            = PHONE_HMI_HEADER_ID_START + 7269;
    public static final int PMS_UPDATE_MENU_ICON_TBM_STATUS
            = PHONE_HMI_HEADER_ID_START + 7270;
    public static final int PMS_UPDATE_APP_ICON_TBM_STATUS
            = PHONE_HMI_HEADER_ID_START + 7272;
    public static final int NTCSC_TBM_CALL_TYPE
            = PHONE_HMI_HEADER_ID_START + 7274;
    public static final int NTCSC_TBM_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 7275;
    public static final int PHONE_ECALL_STATUS_RETURN_TYPE
            = PHONE_HMI_HEADER_ID_START + 7276;
    public static final int PHONE_ECALL_TYPE_RETURN_TYPE
            = PHONE_HMI_HEADER_ID_START + 7277;
    public static final int FAVOURITE_CONTACTS_FRAGMENT_BROWSE_ENTER_VIEW_HOLDER_NULL
            = PHONE_HMI_HEADER_ID_START + 7278;
    public static final int DLF_DISPLAY_NO_PHONE_CONNECTED_PHONE_MODULE_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7279;
    public static final int MUTLICALLWIDGETFRAGMENT_SETCALLDATA_MCALLVIEWHANDLER_NULL
            = PHONE_HMI_HEADER_ID_START + 7280;
    public static final int MUTLICALLWIDGETFRAGMENT_SETCALLDATA_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 7281;
    public static final int SINGLECALLWIDGETFRAGMENT_SETCALLDATA_CONTEXT_NULL
            = PHONE_HMI_HEADER_ID_START + 7282;
    public static final int DDP_TOP_ACTY_PKG = PHONE_HMI_HEADER_ID_START + 7283;
    public static final int PH_SBM_ADDCALL_SIRI_STATUS
            = PHONE_HMI_HEADER_ID_START + 7289;
    public static final int PH_SBM_HIDECALL_NO_CALL_OR_SIRI_ADDED
            = PHONE_HMI_HEADER_ID_START + 7290;
    public static final int PH_SBM_CSC_NEW_CALL_DATA_VALUE
            = PHONE_HMI_HEADER_ID_START + 7291;
    public static final int PH_SBM_CSC_PREVIOUS_CALL_DATA_VALUE
            = PHONE_HMI_HEADER_ID_START + 7292;
    public static final int PH_SBM_CSC_NEW_PREVIOUS_DATA_SAME
            = PHONE_HMI_HEADER_ID_START + 7293;
    public static final int PH_SBM_RESET_PHONE_TAB_NO_CALL_ADDED
            = PHONE_HMI_HEADER_ID_START + 7294;
    public static final int PH_SBM_HIDCALL_CALLDATA_STATUS
            = PHONE_HMI_HEADER_ID_START + 7295;
    public static final int PH_SBM_HIDECALL_SIRI_STATUS
            = PHONE_HMI_HEADER_ID_START + 7296;
    public static final int PH_SBM_CSC_PRVCALLDATA_NULL
            = PHONE_HMI_HEADER_ID_START + 7297;
    public static final int CVH_RESET_CALL_SCREEN_VIEW = PHONE_HMI_HEADER_ID_START + 7300;
    public static final int CVH_RESET_CALL_VIEW = PHONE_HMI_HEADER_ID_START + 7301;
    public static final int CVH_RESET_CALL_SCREEN_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 7302;
    public static final int CDF_RCV_SINGLE_CALL_FRAGMENT_NULL = PHONE_HMI_HEADER_ID_START + 7303;
    public static final int SCF_RESET_CALL_VIEW_ACTIVE_STATUS = PHONE_HMI_HEADER_ID_START + 7304;
    public static final int SF_ON_SEND_HANDLER_NULL = PHONE_HMI_HEADER_ID_START + 7305;
    public static final int DEVICE_SRV_INT_NULL = PHONE_HMI_HEADER_ID_START + 7308;
    public static final int DEVICE_SRV_INT_RESET_PAIRING_PRGRSS = PHONE_HMI_HEADER_ID_START + 7309;
    public static final int SEARCH_FRAGMENT_ON_TEXT_CHANGE_LISTENER
            = PHONE_HMI_HEADER_ID_START + 7310;
    public static final int DEFAULT_WIDGET_FRAGMENT_MBUTTONDEVICES_NULL
            = PHONE_HMI_HEADER_ID_START + 7311;
    public static final int PH_PFWF_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 7312;
    public static final int PH_PRWF_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 7313;
    public static final int PH_PFWF_NOT_CALL_OR_CONTACT_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 7314;
    public static final int PH_PRWF_NOT_CALL_OR_CONTACT_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 7315;
    public static final int PH_PFWF_NOT_CALL_OR_CONTACT_FOR_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 7316;
    public static final int PH_PRWF_NOT_CALL_OR_CONTACT_FOR_PROJECTION
            = PHONE_HMI_HEADER_ID_START + 7317;
    public static final int PH_PFWF_SEND_SCREENID_TO_PHONE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 7318;
    public static final int PH_PRWF_SEND_SCREENID_TO_PHONE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 7319;
    public static final int DEVICE_DETAILS_PRESENTER_AUDIO_GATEWAY_LIST_SIZE = PHONE_HMI_HEADER_ID_START + 7320;
    public static final int PMS_APPDRAWER_SIG_STRENGTH_RESOURCE_ID
            = PHONE_HMI_HEADER_ID_START + 7321;
    public static final int DDM_IS_CARLIFE_PROJECTION_ACTIVE_NULL_DEVICE
            = PHONE_HMI_HEADER_ID_START + 7322;
    public static final int DEVICE_SETTINGS_MODEL_IS_CARLIFE_PROJECTION_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7323;
    public static final int PHONE_HMI_EXCEPTION_WHILE_GETTING_NANOTIME
            = PHONE_HMI_HEADER_ID_START + 7324;
    public static final int PHONE_BOOK_FRAGMENT_FOR_VARIANT_CONNECTED_DEVICES_NULL
            = PHONE_HMI_HEADER_ID_START + 7325;
    public static final int PHONE_HMI_IS_CL_ACTIVITY_ALREADY_CLOSED
            = PHONE_HMI_HEADER_ID_START + 7326;
    public static final int PH_SBM_CVS_DM_IS_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7327;
    public static final int PH_SBM_IS_USER_IN_OTHER_MODULE
            = PHONE_HMI_HEADER_ID_START + 7328;
    public static final int PH_SBM_SET_TOP_ACTIVITY
            = PHONE_HMI_HEADER_ID_START + 7329;
    public static final int PH_PF_DM_SCREEN_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7330;
    public static final int PH_PF_RDDF_DM_SCREEN_IS_NOT_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7331;
    public static final int PH_PF_LDT_DM_SCREEN_IS_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7332;
    public static final int PH_SBM_DM_ACTIVE_AND_OTHER_MODULE
            = PHONE_HMI_HEADER_ID_START + 7333;
    public static final int PH_SBM_CALL_ACTIVE_AND_EPF_SCREEN
            = PHONE_HMI_HEADER_ID_START + 7334;
    public static final int PH_SBM_TOP_ACTIVITY_NULL
            = PHONE_HMI_HEADER_ID_START + 7335;
    public static final int PH_PF_TAC_PACKAGE_NAME_NULL
            = PHONE_HMI_HEADER_ID_START + 7336;
    public static final int FAVORITE_WIDGET_ADAPTER_DEVICE_DATA_CONN_STATUS
            = PHONE_HMI_HEADER_ID_START + 7337;
    public static final int FAVORITE_WIDGET_ADAPTER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7338;
    public static final int PH_FWA_ADD_FAV_CLICKED_DEVICE_DETAILS_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7339;
    public static final int FAVORITE_WIDGET_ADAPTER_PBAP_STATUS
            = PHONE_HMI_HEADER_ID_START + 7341;
    public static final int PH_FWA_PBAP_STATUS_CHANGED_DEVICE_DETAILS_PRESENTER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7342;
    public static final int DSF_ON_START_GET_DIALOG_IS_NOT_NULL
            = PHONE_HMI_HEADER_ID_START + 7343;
    public static final int ICM_TRANSFER_CALL_DATA = PHONE_HMI_HEADER_ID_START + 7344;
    public static final int DSF_ON_START_GET_DIALOG_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7345;
    public static final int DNDSF_ON_START_GET_DIALOG_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7346;
    public static final int DNDSF_ON_START_GET_DIALOG_IS_NOT_NULL
            = PHONE_HMI_HEADER_ID_START + 7347;
    public static final int DDM_GDS_MPHN_SRVC_INTRFCE_NULL
            = PHONE_HMI_HEADER_ID_START + 7348;
    public static final int DDM_GET_DD_STATE
            = PHONE_HMI_HEADER_ID_START + 7349;
    public static final int DDM_GDS_DD_STATE_NULL
            = PHONE_HMI_HEADER_ID_START + 7350;
    public static final int DDM_GET_DND_STATUS_DEV_DATA
            = PHONE_HMI_HEADER_ID_START + 7351;
    public static final int DDM_GET_DND_STATUS_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 7352;
    public static final int PH_PF_IS_BTSA_SUPPORTED
            = PHONE_HMI_HEADER_ID_START + 7353;
    public static final int PH_PF_PAIRED_DEVICE_SIZE
            = PHONE_HMI_HEADER_ID_START + 7354;
    public static final int PH_PF_POPUP_TYPE
            = PHONE_HMI_HEADER_ID_START + 7355;
    public static final int CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_TRANSFER_ID
            = PHONE_HMI_HEADER_ID_START + 7356;
    public static final int CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_TRANSFER_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7357;
    public static final int CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_TRANSFER_CANCEL
            = PHONE_HMI_HEADER_ID_START + 7358;
    public static final int PHONE_BROADCAST_ON_RECEIVE_MAX_PAIRED_POPUP_SHOWING
            = PHONE_HMI_HEADER_ID_START + 7359;
    public static final int PHONE_UTILITIES_DISPLAY_BATTERY_ICON_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7360;
    public static final int RECREATE_SHORTCUT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 7361;
    public static final int SHORTCUT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 7362;
    public static final int SHORTCUT_UPDATE_FAILED = PHONE_HMI_HEADER_ID_START + 7363;
    public static final int SHORTCUT_CREATION_FAILED = PHONE_HMI_HEADER_ID_START + 7364;
    public static final int SHOW_LOADING_VIEW = PHONE_HMI_HEADER_ID_START + 7365;
    public static final int SHOW_LOADING_VIEW_FOR_SHORTCUT = PHONE_HMI_HEADER_ID_START + 7366;
    public static final int SHORTCUT_DELETED_FROM_APPWIDGET_MANAGER
            = PHONE_HMI_HEADER_ID_START + 7367;
    public static final int DB_DECRYPTION_COMPLETED
            = PHONE_HMI_HEADER_ID_START + 7368;
    public static final int GET_DB_DECRYPTION_STATUS_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7370;
    public static final int PHONE_SHORTCUT_PROVIDER_IMPL_WIDGET_OPTIONS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7371;
    public static final int PHONE_SHORTCUT_MANAGER_IS_EDITMODE
            = PHONE_HMI_HEADER_ID_START + 7372;
    public static final int DEVICE_DISCONNECTED_PROCESS_ID_DIFFERENT
            = PHONE_HMI_HEADER_ID_START + 7373;
    public static final int CONTACT_DOWNLOADED_PROCESS_ID_DIFFERENT
            = PHONE_HMI_HEADER_ID_START + 7374;
    public static final int CALL_STATUS_PROCESS_ID_DIFFERENT
            = PHONE_HMI_HEADER_ID_START + 7375;
    public static final int DB_DECRYPTION_PROCESS_ID_DIFFERENT
            = PHONE_HMI_HEADER_ID_START + 7376;
    public static final int PAIRED_LIST_CHANGED_PROCESS_ID_DIFFERENT
            = PHONE_HMI_HEADER_ID_START + 7377;
    public static final int DELETE_SHORTCUTS_PROCESS_ID_DIFFERENT
            = PHONE_HMI_HEADER_ID_START + 7378;
    public static final int DEVICE_CONNECTED_PROCESS_ID_DIFFERENT
            = PHONE_HMI_HEADER_ID_START + 7379;
    public static final int PH_SBM_IS_PROJECTION_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7380;
    public static final int PH_SBM_CSC_CALL_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 7381;
    public static final int PMBS_CARET_NOT_SET = PHONE_HMI_HEADER_ID_START + 7382;
    public static final int FAVORITE_WIDGET_UI_UPDATION
            = PHONE_HMI_HEADER_ID_START + 7412;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_E_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 7432;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_E_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 7433;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_ON_FULL_SCREEN_MODE_ENTRY
            = PHONE_HMI_HEADER_ID_START + 7434;
    public static final int DDM_GET_DND_STATUS
            = PHONE_HMI_HEADER_ID_START + 7435;
    public static final int EXISTING_SHORTCUT_DATA_NULL = PHONE_HMI_HEADER_ID_START + 7436;
    public static final int PSI_CONTACT_ACCESS_DENIED
            = PHONE_HMI_HEADER_ID_START + 7437;
    public static final int DOWNLOAD_POPUP_IS_USER_INTERACTED
            = PHONE_HMI_HEADER_ID_START + 7438;
    public static final int PSI_NOTIFY_CONTACT_DENY_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7439;
    public static final int PH_PSM_UPDATEAPPWIDGET_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7440;
    public static final int PHONE_SHORTCUT_MNGR_SET_DISPLAY_NAME_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7441;
    public static final int PHONE_HMI_PH_SHORTCUT_MANAGER_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7442;
    public static final int PHONE_HMI_CONTACT_LIST_CONT_SEARCH_UPDATE_FAV_VIEW_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7443;
    public static final int RECENT_WIDGET_ADAPTER_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7444;
    public static final int PHONE_HMI_CONTACT_INFO_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7445;
    public static final int FAVOURITE_WIDGET_ADAPTER_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7447;
    public static final int PHONE_HMI_CONTACT_LIST_UPDATE_NORMAL_VIEW_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7448;
    public static final int PHONE_HMI_CONTACT_LIST_UPDATE_FAV_VIEW_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7449;
    public static final int PHONE_HMI_CONTACT_LIST_FAV_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7450;
    public static final int PHONE_HMI_CONTACT_LIST_PORTRAIT_UPDATE_FAV_VIEW_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7451;
    public static final int PH_PPSM_POPUP_ID
            = PHONE_HMI_HEADER_ID_START + 7452;
    public static final int PF_SET_MULTI_PAGER_TAB_VISIBILITY
            = PHONE_HMI_HEADER_ID_START + 7453;
    public static final int PF_SET_MULTI_PAGER_TAB_VISIBILITY_NULL_OBJECT
            = PHONE_HMI_HEADER_ID_START + 7454;
    public static final int DSLA_CONTEXT_NULL = PHONE_HMI_HEADER_ID_START + 7455;
    public static final int PBM_CLEAR_FAV_LIST_MAP
            = PHONE_HMI_HEADER_ID_START + 7456;
    public static final int PBM_CLEAR_FAV_LIST_PBAP_NOT_CONNECTED
            = PHONE_HMI_HEADER_ID_START + 7457;
    public static final int PBP_CLEAR_FAV_LIST_PB_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 7458;
    public static final int PBM_CLEAR_FAV_LIST_MAP_FAV_CONTACT_LIST
            = PHONE_HMI_HEADER_ID_START + 7459;
    public static final int PBM_CLEAR_FAV_LIST_PRESENTER_INSTANCE_NULL
            = PHONE_HMI_HEADER_ID_START + 7460;
    public static final int DLF_UPDATED_DND_STATUS = PHONE_HMI_HEADER_ID_START + 7461;
    public static final int LOAD_CONTACT_INFO_NEW_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7462;
    public static final int LOAD_CONTACT_INFO_CURRENT_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7463;
    public static final int FAV_CNT_CHNGED_CURRENT_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7464;
    public static final int FAV_CNT_CHNGED_NEW_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7465;
    public static final int PBBFFV_OPS_FRAGMENT_NOT_ADDED
            = PHONE_HMI_HEADER_ID_START + 7466;
    public static final int PHONE_CARLIFE_ON_RESUME_DEVICE_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 7467;
    public static final int PHONE_CARLIFE_ON_PAUSE_DEVICE_DETAILS_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 7468;
    public static final int KEYPAD_POTRAIT_ON_VIEW_CREATED
            = PHONE_HMI_HEADER_ID_START + 7469;
    public static final int EEPH_SHOW_POPUP_DEFAULT_AND_UPDATED_EMERGENCY_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7470;
    public static final int PBP_SET_UPDATED_EMERGENCY_NUMBER =
            PHONE_HMI_HEADER_ID_START + 7471;
    public static final int PBP_GET_UPDATED_EMERGENCY_NUMBER =
            PHONE_HMI_HEADER_ID_START + 7472;
    public static final int PBP_GET_DEFAULT_EMERGENCY_NUMBER =
            PHONE_HMI_HEADER_ID_START + 7473;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_IS_NOT_ADDED
            = PHONE_HMI_HEADER_ID_START + 7474;
    public static final int PHONE_WIDGET_FRAGMENT_IS_NOT_ADDED
            = PHONE_HMI_HEADER_ID_START + 7475;
    public static final int STATUS_BAR_MGR_GET_ACTIVE_CALL_INFO_PHONE_CONTACT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7476;
    public static final int STATUS_BAR_MGR_GET_ACTIVE_CALL_INFO_ELSE
            = PHONE_HMI_HEADER_ID_START + 7477;
    public static final int STATUS_BAR_MGR_GET_ACTIVE_CALL_INFO_CONTACT_NAME
            = PHONE_HMI_HEADER_ID_START + 7478;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_IS_NOT_ADDED
            = PHONE_HMI_HEADER_ID_START + 7479;
    public static final int PH_SBM_CALL_STATUS
            = PHONE_HMI_HEADER_ID_START + 7480;
    public static final int PH_SBM_CALL_CALLDATA_STATUS
            = PHONE_HMI_HEADER_ID_START + 7481;
    public static final int PH_SBM_CALL_STATUS_EMPTY
            = PHONE_HMI_HEADER_ID_START + 7482;
    public static final int PH_SBM_RESET_PHONE_TAB_CALLSTATUS_EMPTY
            = PHONE_HMI_HEADER_ID_START + 7483;
    public static final int FCLF_SCMT_CNTCT_LIST_ADPTR_NULL
            = PHONE_HMI_HEADER_ID_START + 7486;
    public static final int CLA_MARKET_UPDATED
            = PHONE_HMI_HEADER_ID_START + 7487;
    public static final int CLAP_MARKET_UPDATED
            = PHONE_HMI_HEADER_ID_START + 7488;
    public static final int FCLAP_MARKET_UPDATED
            = PHONE_HMI_HEADER_ID_START + 7489;
    public static final int PBP_MTC_LISTENER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7490;
    public static final int PBP_MTC_LISTENER_NOT_REMOVED
            = PHONE_HMI_HEADER_ID_START + 7491;
    public static final int MARKET_AREA_UPDATION_FAILED
            = PHONE_HMI_HEADER_ID_START + 7492;
    public static final int PHONE_SERVICE_INTERFACE_MARKET_TYPE_UPDATED
            = PHONE_HMI_HEADER_ID_START + 7493;
    public static final int ICM_IS_CARLIFE_ACTIVE
            = PHONE_HMI_HEADER_ID_START + 7495;
    public static final int DEVICE_DETAILS_MODEL_GET_CONNECTION_STATUS_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7496;
    public static final int DEVICE_DETAILS_MODEL_GET_CONNECTION_STATUS
            = PHONE_HMI_HEADER_ID_START + 7498;
    public static final int PHONE_MENU_BAR_SIGNAL_DEVICE_DATA =
            PHONE_HMI_HEADER_ID_START + 7500;
    public static final int KEYPADFRAGMENT_CALLDETAILSPRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 7501;
    public static final int RLF_SET_SCROLL_VISIBILITY_LIST_PAGE_FRAGMENT_NOT_ADDED
            = PHONE_HMI_HEADER_ID_START + 7502;
    public static final int RLF_SET_SCROLL_VISIBILITY_SCROLL_BAR_FRAGMENT_NOT_ADDED
            = PHONE_HMI_HEADER_ID_START + 7503;
    public static final int PMBS_SET_CARET_STATE
            = PHONE_HMI_HEADER_ID_START + 7504;
    public static final int PMBS_SET_CARET_STATE_NULL_API_OR_REDUNDANT_CALL
            = PHONE_HMI_HEADER_ID_START + 7505;
    public static final int PMBS_SET_CARET_STATE_API
            = PHONE_HMI_HEADER_ID_START + 7506;
    public static final int PMBS_PREVIOUS_CARET_STATE_CLEARED
            = PHONE_HMI_HEADER_ID_START + 7507;
    public static final int PH_SBM_DISPLAY_STATUS_DETAILS_MSTATUS
            = PHONE_HMI_HEADER_ID_START + 7508;
    public static final int PFP_OBR_IPHONE_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 7509;
    public static final int PHONE_CARLIFE_ACTIVITY_SERVICE_INSTANCE_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7510;
    public static final int PHONE_CARLIFE_ACTIVITY_NOTIFY_SERVICE_CONNECTED
            = PHONE_HMI_HEADER_ID_START + 7511;
    public static final int DEVICE_SRV_PROJN_DETAILS_VIEW_NULL
            = PHONE_HMI_HEADER_ID_START + 7512;
    public static final int PHONE_BROADCAST_ON_RECEIVE
            = PHONE_HMI_HEADER_ID_START + 7513;
    public static final int PHONE_BROADCAST_ON_RECEIVE_POPUP_SERVICE_PRESENTER_NULL
            = PHONE_HMI_HEADER_ID_START + 7514;
    public static final int START_SERVICE_BINDING_REQUEST_RECIEVED
            = PHONE_HMI_HEADER_ID_START + 7515;
    public static final int PHONE_CARLIFE_ACTIVITY_CANCEL_TIMER
            = PHONE_HMI_HEADER_ID_START + 7516;
    public static final int PHONE_CARLIFE_ACTIVITY_CANCEL_TIMER_NULL
            = PHONE_HMI_HEADER_ID_START + 7517;
    public static final int PHONE_CARLIFE_ACTIVITY_ONRESUME_TIMER_COMPLETED
            = PHONE_HMI_HEADER_ID_START + 7518;
    public static final int PH_SBM_RVU_SIRI_STATUS_PROJ_STATUS
            = PHONE_HMI_HEADER_ID_START + 7519;
    public static final int PH_SBM_RVU_STATUS_CALL_DATA
            = PHONE_HMI_HEADER_ID_START + 7520;
    public static final int CONTACT_INFO_FRAGMENT_GET_ITEM_POSITION_COUNT
            = PHONE_HMI_HEADER_ID_START + 7521;
    public static final int PBP_NOTIFY_MARKET_TYPE_CHANGED_LIST_NULL
            = PHONE_HMI_HEADER_ID_START + 7524;
    public static final int PMBS_ACTIVE_PHONE_DEVICE_DATA
            = PHONE_HMI_HEADER_ID_START + 7525;
    public static final int CALL_VIEW_HANDLER_SCREENTYPE_UPDATE_MULTICALL
            = PHONE_HMI_HEADER_ID_START + 7526;
    public static final int CALL_VIEW_HANDLER_SETAUDIOTRANSFERED_VIEWS_NULL
            = PHONE_HMI_HEADER_ID_START + 7527;
    public static final int CVH_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_SCREENSIZE
            = PHONE_HMI_HEADER_ID_START + 7528;
    public static final int CVH_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_SCREENTYPE
            = PHONE_HMI_HEADER_ID_START + 7529;
    public static final int CVH_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_SCREEN_NOT_WIDGET
            = PHONE_HMI_HEADER_ID_START + 7530;
    public static final int CVH_VARIANT_NOT_SEVEN_OR_TENPOINTONEP
            = PHONE_HMI_HEADER_ID_START + 7531;
    public static final int PFWF_SDD_THREAD_INTERRUPT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7532;
    public static final int PH_PFWF_SEND_SCREENID_TO_PHONE_THREAD_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7533;
    public static final int PH_PRWF_SEND_SCREENID_TO_PHONE_THREAD_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7534;
    public static final int CALLVIEW_HNDLR_UPDATE_ACTIVE_CALL_THREAD_INTERRUPT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7535;
    public static final int PF_WIDGET_NOTIFY_DOWNLOAD_STATE_THREAD_INTERRUPT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7536;
    public static final int PR_WIDGET_PBAP_STATE_CHNGED_THREAD_INTERRUPT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7537;
    public static final int PH_PFWF_LAUNCH_ACTIVITY_THREAD_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7538;
    public static final int PH_PRWF_LAUNCH_ACTIVITY_THREAD_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7539;
    public static final int PH_PRWF_SEND_CALL_TO_PROJECTION_THREAD_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7540;
    public static final int PH_PFWF_SEND_CALL_TO_PROJECTION_THREAD_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7541;
    public static final int PU_FORMATTED_NUM
            = PHONE_HMI_HEADER_ID_START + 7542;
    public static final int CALL_VIEW_HANDLER_NO_CHILD_MATCH_CONTACT_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7543;
    public static final int CALL_VIEW_HANDLER_NO_CHILD_MATCH_NUMBER_DETAILS
            = PHONE_HMI_HEADER_ID_START + 7544;
    public static final int PHONE_SRV_INTERFACE_GET_SECTION_INDEX_SIZE =
            PHONE_HMI_HEADER_ID_START + 7545;
    public static final int CLF_ON_TEXT_CHANGE_COMPARISON_FAILED
            = PHONE_HMI_HEADER_ID_START + 7546;
    public static final int PH_CARLIFE_DEVICE_LIST_SIZE =
            PHONE_HMI_HEADER_ID_START + 7547;
    public static final int PSM_CHK_FOR_OTHER_POPUP_POPUP_ID = PHONE_HMI_HEADER_ID_START + 7548;
    public static final int PHONE_HMI_PHONE_WIDGET_RECENT_FRAGMENT_STOP_TIMER =
            PHONE_HMI_HEADER_ID_START + 7549;
    public static final int DDM_IS_ANY_AA_CP_ACTIVE_OR_CONNECTING_NULL_DEVICE =
            PHONE_HMI_HEADER_ID_START + 7550;
    public static final int DDM_IS_ANY_AA_CP_ACTIVE_OR_CONNECTING =
            PHONE_HMI_HEADER_ID_START + 7551;
    public static final int CARPLAY_RECENT_WIDGET_ADAPTER_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 7552;
    public static final int CARPLAY_FAV_WIDGET_ADAPTER_EXCEPTION =
            PHONE_HMI_HEADER_ID_START + 7553;
    public static final int CONTACT_LIST_FRAGMENT_FINAL_ABC_JUMP_TO_STRING =
            PHONE_HMI_HEADER_ID_START + 7554;
    public static final int CLFWCS_FINAL_ABC_JUMP_TO_STRING =
            PHONE_HMI_HEADER_ID_START + 7555;
    public static final int CLFP_FINAL_ABC_JUMP_TO_STRING =
            PHONE_HMI_HEADER_ID_START + 7556;
    public static final int DDP_NPC_POPUP_ALREADY_DISPLAYED =
            PHONE_HMI_HEADER_ID_START + 7557;
    public static final int PHONE_HMI_PHONE_RECENT_WIDGET_FRAGMENT_NOT_REC_PORTRAIT =
            PHONE_HMI_HEADER_ID_START + 7558;
    public static final int PHONE_HMI_PHONE_FAV_WIDGET_FRAGMENT_NOT_FAV_PORTRAIT =
            PHONE_HMI_HEADER_ID_START + 7559;
    public static final int PHONE_RECENT_WIDGET_AVWCL_CALL_WIDGET_IS_VISIBLE =
            PHONE_HMI_HEADER_ID_START + 7568;
    public static final int SHORTCUT_CORRUPTED =
            PHONE_HMI_HEADER_ID_START + 7569;
    public static final int WIDGET_ITDS_FOR_DELETION =
            PHONE_HMI_HEADER_ID_START + 7570;
    public static final int SHORTCUT_DELETED =
            PHONE_HMI_HEADER_ID_START + 7571;
    public static final int WIDGET_IDS_FOR_RECREATION =
            PHONE_HMI_HEADER_ID_START + 7572;
    public static final int SHORTCUT_DATA_CORRUPTED =
            PHONE_HMI_HEADER_ID_START + 7573;
    public static final int ON_UPDATE_DATA_CORRUPTED =
            PHONE_HMI_HEADER_ID_START + 7574;
    public static final int DSFAW_DATA_CORRUPTED_STATUS =
            PHONE_HMI_HEADER_ID_START + 7575;
    public static final int DB_DECRYPTION_STATUS =
            PHONE_HMI_HEADER_ID_START + 7576;
    public static final int WGSID_IS_RIGHT_TO_LEFT
            = PHONE_HMI_HEADER_ID_START + 7577;
    public static final int PHONE_HMI_PHONE_WIDGET_RECENT_FRAGMENT_START_TIMER =
            PHONE_HMI_HEADER_ID_START + 7578;
    public static final int PHONE_UTILITY_DEVICENAME_TEXTVIEW_WIDTH =
            PHONE_HMI_HEADER_ID_START + 7579;
    public static final int PHONE_UTILITY_DEVICENAME_TRUNCATED_STATUS =
            PHONE_HMI_HEADER_ID_START + 7580;
    public static final int PHONE_UTILITY_DEVICENAME_WIDTH =
            PHONE_HMI_HEADER_ID_START + 7581;
    public static final int PRIMARY_CONNECTED_OPERATOR_NAME_VISIBILITY_ENTRY =
            PHONE_HMI_HEADER_ID_START + 7582;
    public static final int SECONDARY_MISSEDCALL_DEVICEDATA_NULL =
            PHONE_HMI_HEADER_ID_START + 7583;
    public static final int DEV_SETT_MODEL_GET_GLOBAL_DND_STATUS =
            PHONE_HMI_HEADER_ID_START + 7584;
    public static final int SECONDARY_CONNECTED_FRAGMENT_OPERATOR_NAME =
            PHONE_HMI_HEADER_ID_START + 7585;
    public static final int PHONE_HMI_SECONDARY_CONNECTED_DEV_DATA_NULL =
            PHONE_HMI_HEADER_ID_START + 7586;
    public static final int PHONE_HMI_PRIMARY_CONNECTED_DEV_DATA_NULL =
            PHONE_HMI_HEADER_ID_START + 7587;
    public static final int PF_SHOW_PROGRESS_IS_VISIBLE =
            PHONE_HMI_HEADER_ID_START + 7588;
    public static final int PRIMARY_CONNECTED_DEVICE_NAME_WITH_MISSED_CALL =
            PHONE_HMI_HEADER_ID_START + 7589;
    public static final int SECONDARY_CONNECTED_DEVICE_NAME_WITH_MISSED_CALL =
            PHONE_HMI_HEADER_ID_START + 7590;
    public static final int SECONDARY_CONNECTED_FRAGMENT_DISPLAY_DETAILS_DEVICE_NAME =
            PHONE_HMI_HEADER_ID_START + 7591;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_RELEOAD_FAV_WIDGET_FRAGMENT_ENTRY =
            PHONE_HMI_HEADER_ID_START + 7592;
    public static final int CSDSFD =
            PHONE_HMI_HEADER_ID_START + 7593;
    public static final int CSDS_SHORTCUT_LIST =
            PHONE_HMI_HEADER_ID_START + 7594;
    public static final int CSDS_DATA_CORRUPTED =
            PHONE_HMI_HEADER_ID_START + 7595;
    public static final int CSDS_SHORTCUT_ID =
            PHONE_HMI_HEADER_ID_START + 7596;
    public static final int CSDS_IS_DISABLED =
            PHONE_HMI_HEADER_ID_START + 7597;
    public static final int ON_UPDATE_APP_WIDGET =
            PHONE_HMI_HEADER_ID_START + 7598;
    public static final int ON_UPDATE_APP_WIDGET_SHORTCUT_CORRUPTED =
            PHONE_HMI_HEADER_ID_START + 7599;
    public static final int REMOVE_SHORTCUT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7600;
    public static final int VALID_SHORTCUT_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7601;
    public static final int SHORTCUT_SYNC_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7602;
    public static final int UPDATE_SHORTCUT_PROFILE
            = PHONE_HMI_HEADER_ID_START + 7603;
    public static final int GET_SHORTCUTS_FROM_PROFILE
            = PHONE_HMI_HEADER_ID_START + 7604;
    public static final int DATA_RETRIEVED_FROM_PROFILE
            = PHONE_HMI_HEADER_ID_START + 7605;
    public static final int RETRIEVED_SHORTCUT_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 7606;
    public static final int PERSONAL_ACCOUNT_CURSOR_NULL
            = PHONE_HMI_HEADER_ID_START + 7607;
    public static final int PROFILE_UPDATION_FAILED
            = PHONE_HMI_HEADER_ID_START + 7608;
    public static final int PROFILE_UPDATION_SUCCESS
            = PHONE_HMI_HEADER_ID_START + 7609;
    public static final int PROFILE_DELETION_UPDATING_DATA
            = PHONE_HMI_HEADER_ID_START + 7610;
    public static final int PROFILE_ADDITION_UPDATING_DATA
            = PHONE_HMI_HEADER_ID_START + 7611;
    public static final int UPDATE_SHORTCUTS_STATUS
            = PHONE_HMI_HEADER_ID_START + 7612;
    public static final int UPDATE_SHORTCUTS_IDS
            = PHONE_HMI_HEADER_ID_START + 7613;
    public static final int PROFILE_ACCOUNT_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7614;
    public static final int SYNC_PERSONAL_ACCOUNT_DATA
            = PHONE_HMI_HEADER_ID_START + 7615;
    public static final int DATA_SYNC
            = PHONE_HMI_HEADER_ID_START + 7616;
    public static final int VALID_CONTACT
            = PHONE_HMI_HEADER_ID_START + 7617;
    public static final int SC_FOR_DELETION
            = PHONE_HMI_HEADER_ID_START + 7618;
    public static final int SC_FOR_RECREATION
            = PHONE_HMI_HEADER_ID_START + 7619;
    public static final int CLEAR_TASK
            = PHONE_HMI_HEADER_ID_START + 7620;
    public static final int PROFILE_DATA_DOWNLOADED
            = PHONE_HMI_HEADER_ID_START + 7621;
    public static final int PERSONAL_ACC_JSON_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7622;
    public static final int PERSONAL_ACCOUNT_CONTECT_RESOLVER_IS_NULL
            = PHONE_HMI_HEADER_ID_START + 7623;
    public static final int PERSONAL_ACC_REMOVE_SHORTCUTS_JSON_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7624;
    public static final int PERSONAL_ACC_ADD_SHORTCUTS_JSON_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7625;
    public static final int PERSONAL_ACC_CLASS_CAST_EXCEPTION
            = PHONE_HMI_HEADER_ID_START + 7626;
    public static final int NEED_TO_RECOVER_STATUS =
            PHONE_HMI_HEADER_ID_START + 7627;
    public static final int PH_RBF_DISPLAY_FRAGMENT_NOT_ADDED =
            PHONE_HMI_HEADER_ID_START + 7628;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_CP_RECENT_WIDGET_NOT_ADDED =
            PHONE_HMI_HEADER_ID_START + 7629;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_RECENT_WIDGET_NOT_ADDED =
            PHONE_HMI_HEADER_ID_START + 7630;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_SINGLE_WIDGET_NOT_ADDED =
            PHONE_HMI_HEADER_ID_START + 7631;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_RELOAD_MULTI_WIDGET_NOT_ADDED =
            PHONE_HMI_HEADER_ID_START + 7632;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_RELOAD_FAV_WIDGET_NOT_ADDED =
            PHONE_HMI_HEADER_ID_START + 7633;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_RELOAD_CP_FAV_WIDGET_NOT_ADDED =
            PHONE_HMI_HEADER_ID_START + 7634;
    public static final int RECREATE_SHORTCUT_VIEW =
            PHONE_HMI_HEADER_ID_START + 7635;
    public static final int RESTORE_SHORTCUT_VIEW =
            PHONE_HMI_HEADER_ID_START + 7636;
    public static final int REFRESH_SHORTCUTS =
            PHONE_HMI_HEADER_ID_START + 7637;
    public static final int PROCESS_PENDING_RECREATION_FINAL =
            PHONE_HMI_HEADER_ID_START + 7638;
    public static final int SHORTCUT_MANAGER_UPDATE_ALL_SHORTCUTS =
            PHONE_HMI_HEADER_ID_START + 7639;
    public static final int DEVICE_SETTINGS_MODEL_IS_ANY_PROJECTION_ACTIVE_DEV_INTERFACE_NULL =
            PHONE_HMI_HEADER_ID_START + 7644;
    public static final int WGSID_INCLUDEEDGE = PHONE_HMI_HEADER_ID_START + 7645;
    public static final int CRWA_RECENT_LIST = PHONE_HMI_HEADER_ID_START + 7646;
    public static final int CRWA_UPDATE_RECENT_LIST = PHONE_HMI_HEADER_ID_START + 7647;
    public static final int PF_DDF_ALREADY_LOADED = PHONE_HMI_HEADER_ID_START + 7648;
    public static final int PF_DDF_NOT_LOADED = PHONE_HMI_HEADER_ID_START + 7649;
    public static final int PF_INTENT_RCVD = PHONE_HMI_HEADER_ID_START + 7650;
    public static final int DWF_IS_FRGMNT_ACTIVE = PHONE_HMI_HEADER_ID_START + 7651;
    public static final int NO_PH_CNCTD_POPUP_RECEIPT_NO = PHONE_HMI_HEADER_ID_START + 7664;
    public static final int PCDDF_DD_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 7665;
    public static final int SCDDF_DD_DEVICE_DATA = PHONE_HMI_HEADER_ID_START + 7666;
    public static final int GET_DEF_EMER_NUM_EXCEPTION = PHONE_HMI_HEADER_ID_START + 7667;
    public static final int GET_DEF_TOWING_NUM_EXCEPTION = PHONE_HMI_HEADER_ID_START + 7668;
    public static final int PBP_GET_DEFAULT_TOWING_NUMBER = PHONE_HMI_HEADER_ID_START + 7669;
    public static final int PBP_SET_UPDATED_TOWING_NUMBER = PHONE_HMI_HEADER_ID_START + 7670;
    public static final int PBP_GET_UPDATED_TOWING_NUMBER = PHONE_HMI_HEADER_ID_START + 7671;
    public static final int PH_HMI_PF_ENTERED_SWITCH_TO_CALL_TAB
            = PHONE_HMI_HEADER_ID_START + 7672;
    public static final int PH_HMI_PF_SWITCH_TO_CALL_TAB
            = PHONE_HMI_HEADER_ID_START + 7673;
    public static final int PH_HMI_PF_ELSE_SWITCH_TO_CALL_TAB
            = PHONE_HMI_HEADER_ID_START + 7674;
    public static final int GET_HASH_CODE_VALUE = PHONE_HMI_HEADER_ID_START + 7675;
    public static final int SET_HASH_CODE_VALUE = PHONE_HMI_HEADER_ID_START + 7676;
    public static final int HASH_CODE_VALUE = PHONE_HMI_HEADER_ID_START + 7677;
    public static final int HASH_CODE_CNTX_NULL = PHONE_HMI_HEADER_ID_START + 7678;
    public static final int CHK_AND_REMOVE_HASHCODE = PHONE_HMI_HEADER_ID_START + 7679;
    public static final int FVC_UPDATE_RECENT_FRAGMENT_VISIBILITY_HASHCODE
            = PHONE_HMI_HEADER_ID_START + 7680;
    public static final int FVC_UPDATE_FAVORITE_FRAGMENT_VISIBILITY_HASHCODE
            = PHONE_HMI_HEADER_ID_START + 7681;
    public static final int FVC_UPDATE_STATUSBAR_ATLEAST_ONE_FAVORTIE_VISIBLE
            = PHONE_HMI_HEADER_ID_START + 7682;
    public static final int FVC_UPDATE_STATUSBAR_RECENT_ON_RESUME_AVAILABLE
            = PHONE_HMI_HEADER_ID_START + 7683;
    public static final int FVC_SEND_SCREENID_TO_PHONE_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 7685;
    public static final int PHONE_FAVORITE_WIDGET_ON_RESUME_USER_VISIBILE_HINT
            = PHONE_HMI_HEADER_ID_START + 7686;
    public static final int PHONE_FAVORITE_WIDGET_ON_RESUME_HASHCODE
            = PHONE_HMI_HEADER_ID_START + 7687;
    public static final int PHONE_RECENT_WIDGET_ON_RESUME_USER_VISIBILE_HINT
            = PHONE_HMI_HEADER_ID_START + 7688;
    public static final int PHONE_RECENT_WIDGET_ON_RESUME_HASHCODE
            = PHONE_HMI_HEADER_ID_START + 7689;
    public static final int PHONE_RECENT_WIDGET_ON_PAUSE_USER_VISIBILE_HINT
            = PHONE_HMI_HEADER_ID_START + 7690;
    public static final int PHONE_RECENT_WIDGET_ON_PAUSE_HASHCODE
            = PHONE_HMI_HEADER_ID_START + 7691;
    public static final int PHONE_FAVORITE_WIDGET_ON_PAUSE_USER_VISIBILE_HINT
            = PHONE_HMI_HEADER_ID_START + 7692;
    public static final int PHONE_FAVORITE_WIDGET_ON_PAUSE_HASHCODE
            = PHONE_HMI_HEADER_ID_START + 7693;
    public static final int PHONE_RECENT_WIDGET_SET_VISIBILE_HINT
            = PHONE_HMI_HEADER_ID_START + 7696;
    public static final int PHONE_RECENT_WIDGET_SET_VISIBILE_HINT_HASHCODE
            = PHONE_HMI_HEADER_ID_START + 7697;
    public static final int FWA_ONBIND_VIEWHOLDER_FAV_CONTACT_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 7700;
    public static final int CONTACT_INFO_PROJECTION_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 7701;
    public static final int CREATE_SHORTCUT_ACTIVITY_PROJECTION_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 7702;
    public static final int CONTACT_INFO_PROJECTION_STATUS_CHANGED_ACTION_FOR =
            PHONE_HMI_HEADER_ID_START + 7703;
    public static final int CONTACT_INFO_PERFORM_BACK_BUTTON_ACTION =
            PHONE_HMI_HEADER_ID_START + 7704;
    public static final int CONTACT_INFO_ON_CLOSE_BUTTON_PRESSED =
            PHONE_HMI_HEADER_ID_START + 7705;
    public static final int CREATE_SHORTCUT_ACTIVITY_ON_HEADER_CLICKED =
            PHONE_HMI_HEADER_ID_START + 7706;
    public static final int SEARCH_SCREEN_PROJECTION_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 7707;
    public static final int ABC_JUMP_SCREEN_PROJECTION_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 7708;
    public static final int EDIT_EMERGENCY_PROJECTION_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 7709;
    public static final int EDIT_EMERGENCY_DIALPAD_PROJECTION_STATUS_CHANGED =
            PHONE_HMI_HEADER_ID_START + 7710;
    public static final int PH_ABC_HIDE_KEYBOARD_CALLED
            = PHONE_HMI_HEADER_ID_START + 7711;
    public static final int PH_ABC_HIDE_KEYBOARD_ELSE
            = PHONE_HMI_HEADER_ID_START + 7712;
    public static final int PH_SF_LOAD_KEYBOARD_ELSE
            = PHONE_HMI_HEADER_ID_START + 7713;
    public static final int PH_ABC_LOAD_KEYBOARD_ELSE
            = PHONE_HMI_HEADER_ID_START + 7714;
    public static final int PH_DND_LOAD_KEYBOARD_ELSE
            = PHONE_HMI_HEADER_ID_START + 7715;
    public static final int PH_DND_HIDE_KEYBOARD_ELSE
            = PHONE_HMI_HEADER_ID_START + 7716;
    public static final int CLA_LHP
            = PHONE_HMI_HEADER_ID_START + 7717;
    public static final int CLAWCS_LHP
            = PHONE_HMI_HEADER_ID_START + 7718;
    public static final int CLAP_LHP
            = PHONE_HMI_HEADER_ID_START + 7719;
    public static final int PHONE_DLA_REFRESH_DATA_DEVICE_LIST
            = PHONE_HMI_HEADER_ID_START + 7720;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_HFP_STATUS_CHANGED_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 7721;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_PBAP_STATUS_CHANGED_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 7722;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_ON_HFP_STATUS_CHANGED_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 7723;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_ON_PBAP_STATUS_CHANGED_DEV_ID
            = PHONE_HMI_HEADER_ID_START + 7724;
    public static final int PH_DDM_CHK_NTFY_DND_EXPCTD_DND_STATUS =
            PHONE_HMI_HEADER_ID_START + 7725;
    public static final int PH_DDM_SET_DND_FORCE_STATUS =
            PHONE_HMI_HEADER_ID_START + 7726;
    public static final int DDP_DEVICE_DETAILS_VIEW_NULL =
            PHONE_HMI_HEADER_ID_START + 7727;
    public static final int DDM_PSC_CHNG_LSTNR_NULL = PHONE_HMI_HEADER_ID_START + 7728;
    public static final int DSI_GGDS_SRVC_NULL = PHONE_HMI_HEADER_ID_START + 7729;
    public static final int DSI_SGFS_DSRVC_NULL = PHONE_HMI_HEADER_ID_START + 7730;
    public static final int PHONE_MAIN_ACTIVITY_STATUS_BAR_INIT = PHONE_HMI_HEADER_ID_START + 7731;
    public static final int CALL_ADDED_STATUS = PHONE_HMI_HEADER_ID_START + 7732;
    public static final int GET_CALL_ADDED_STATUS = PHONE_HMI_HEADER_ID_START + 7733;
    public static final int PHONE_HMI_BROADCAST_CONFIG_CHANGES = PHONE_HMI_HEADER_ID_START + 7734;
    public static final int DLA_ON_TOUCH_TRIGGERED = PHONE_HMI_HEADER_ID_START + 7735;
    public static final int CREATE_SHORTCUT_ACTIVITY_STATE = PHONE_HMI_HEADER_ID_START + 7736;
    public static final int CREATE_SHORTCUT_ACTIVITY_DD_POPUP_SHOW = PHONE_HMI_HEADER_ID_START + 7737;

    public static final int DD_JUDGEMENT_STATE_CIF
            = PHONE_HMI_HEADER_ID_START + 7738;

    public static final int CVH_CATS_TRANSFER_ELSE_CASE = PHONE_HMI_HEADER_ID_START + 7739;
    public static final int CVH_CATS_TRANSFER_CARPLAY_CALL = PHONE_HMI_HEADER_ID_START + 7740;
    public static final int CVH_TRANSFER_BTN_NULL_OR_CARPLAYCALL = PHONE_HMI_HEADER_ID_START + 7741;
    public static final int CVH_DISABLE_ALL_BTN_TRANSFER_BTN_NULL_OR_CARPLAYCALL
            = PHONE_HMI_HEADER_ID_START + 7742;
    public static final int CVH_ENABLE_ALLBTN_TRANSFER_BTN_NULL_OR_CARPLAYCALL
            = PHONE_HMI_HEADER_ID_START + 7743;
    public static final int CVH_ENABLE_MULTI_TRANSFER_BTN_NULL_OR_CARPLAYCALL
            = PHONE_HMI_HEADER_ID_START + 7744;
    public static final int CREATE_SHORTCUT_ACTIVITY_START_ENTRY
            = PHONE_HMI_HEADER_ID_START + 7745;
    public static final int CREATE_SHORTCUT_ACTIVITY_STOP_ENTRY
            = PHONE_HMI_HEADER_ID_START + 7746;
    public static final int CREATE_SHORTCUT_ACTIVITY_DD_STATE_CHNGE_TOP_ACTIVITY_PKG
            = PHONE_HMI_HEADER_ID_START + 7747;
    public static final int DND_SETTINGS_AUTO_REPLY_MSG_TYPE_NOT_PRESSED
            = PHONE_HMI_HEADER_ID_START + 7748;
    public static final int DND_SETTINGS_AUTO_REPLY_MSG_TYPE_PRESSED
            = PHONE_HMI_HEADER_ID_START + 7749;
    public static final int DSLF_AUTO_REPLY_MSG_OPTION = PHONE_HMI_HEADER_ID_START + 7750;
    public static final int SET_SHOWING_CLFWCS = PHONE_HMI_HEADER_ID_START + 7751;
    public static final int IS_SHOWING_CLFWCS = PHONE_HMI_HEADER_ID_START + 7752;
    public static final int PH_SBM_IS_CARLIFE_ACTIVE = PHONE_HMI_HEADER_ID_START + 7753;
    public static final int REPLACE_CONNECTED_HANDLER_SCREEN_ID
            = PHONE_HMI_HEADER_ID_START + 7754;
    public static final int REPLACE_CONNECTED_HANDLER_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 7755;
    public static final int REPLACE_CONNECTED_HANDLER_SET_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 7756;
    public static final int REPLACE_CONNECTED_HANDLER_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7757;
    public static final int REPLACE_CONNECTED_HANDLER_DEVICE_LIST_SIZE
            = PHONE_HMI_HEADER_ID_START + 7758;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_TYPE
            = PHONE_HMI_HEADER_ID_START + 7759;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_POSITION
            = PHONE_HMI_HEADER_ID_START + 7760;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_GET_ITEM_SIZE
            = PHONE_HMI_HEADER_ID_START + 7761;
    public static final int PAIRING_COMPLETE_HANDLER_CHECK_POPUP_SHOWING
            = PHONE_HMI_HEADER_ID_START + 7762;
    public static final int PAIRING_COMPLETE_HANDLER_SET_REMOTE_VIEW_BUTTON_ACTION
            = PHONE_HMI_HEADER_ID_START + 7763;
    public static final int PAIRING_COMPLETE_HANDLER_SET_REMOTE_VIEW_TEXT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7764;
    public static final int PAIRING_COMPLETE_HANDLER_SET_PHONE_BUTTON_TEXT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7765;
    public static final int PAIRING_COMPLETE_HANDLER_SET_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 7766;
    public static final int PAIRING_COMPLETE_HANDLER_ON_LIST_VIEW
            = PHONE_HMI_HEADER_ID_START + 7767;
    public static final int PAIRING_COMPLETE_HANDLER_ON_SEEK_PROGRESS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7768;
    public static final int PAIRING_COMPLETE_DD_STATE_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7769;
    public static final int PAIRING_COMPLETE_HANDLER_CANCEL_POP_UP_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7770;
    public static final int PAIRING_COMPLETE_HANDLER_DECIDE_CONNECTION_PROGRESS_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7771;
    public static final int REPLACE_CONNECTED_HANDLER_CHECK_POPUP_SHOWING
            = PHONE_HMI_HEADER_ID_START + 7772;
    public static final int REPLACE_CONNECTED_HANDLER_SET_REMOTE_VIEW_BUTTON_ACTION
            = PHONE_HMI_HEADER_ID_START + 7773;
    public static final int REPLACE_CONNECTED_HANDLER_ON_LIST_VIEW
            = PHONE_HMI_HEADER_ID_START + 7774;
    public static final int REPLACE_CONNECTED_HANDLER_ON_SEEK_PROGRESS_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7775;
    public static final int REPLACE_CONNECTED_DD_STATE_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7776;
    public static final int PAIRING_COMPLETE_HANDLER_ONRECEIVE_ACTION
            = PHONE_HMI_HEADER_ID_START + 7777;
    public static final int PAIRING_COMPLETE_HANDLER_ONRECEIVE_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 7778;
    public static final int REPLACE_CONNECTED_HANDLER_ONRECEIVE_ACTION
            = PHONE_HMI_HEADER_ID_START + 7779;
    public static final int REPLACE_CONNECTED_HANDLER_ONRECEIVE_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 7780;
    public static final int REPLACE_CONNECED_HANDLER_REPLACE_DEVICE
            = PHONE_HMI_HEADER_ID_START + 7781;
    public static final int REPLACE_CONNECED_HANDLER_CANCEL_POP_UP_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7782;
    public static final int CALL_DETAILS_PRESENTER_CALL_SCREEN_VISIBLE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7783;
    public static final int CALL_DETAILS_PRESENTER_CALL_END_NOTIFICATION_STATUS
            = PHONE_HMI_HEADER_ID_START + 7784;
    public static final int CALL_DETAILS_PRESENTER_PU0047_RECEIPT
            = PHONE_HMI_HEADER_ID_START + 7785;
    public static final int CALL_DETAILS_PRESENTER_PU0047_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7786;
    public static final int CALL_DETAILS_PRESENTER_CALL_END_POPUP
            = PHONE_HMI_HEADER_ID_START + 7787;
    public static final int CALL_DETAILS_PRESENTER_SET_CALL_DURATION
            = PHONE_HMI_HEADER_ID_START + 7788;
    public static final int CALL_DETAILS_PRESENTER_REMOVE_MULTI_SCREEN
            = PHONE_HMI_HEADER_ID_START + 7789;
    public static final int CALL_DETAILS_PRESENTER_DIAL_PHONE_NUMBER
            = PHONE_HMI_HEADER_ID_START + 7790;
    public static final int CALL_DETAILS_PRESENTER_DIAL_DEVICE_ID
            = PHONE_HMI_HEADER_ID_START + 7791;
    public static final int CALL_DETAILS_PRESENTER_TERMINATE_CALL_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7792;
    public static final int CALL_DETAILS_PRESENTER_ADD_LISTENER_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7793;
    public static final int CALL_DETAILS_PRESENTER_REMOVE_LISTENER_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7794;
    public static final int CALL_DETAILS_PRESENTER_HOLD_CALL_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7795;
    public static final int CALL_DETAILS_PRESENTER_UNHOLD_CALL_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7796;
    public static final int CALL_DETAILS_PRESENTER_MAKE_CONFERENCE_CALL_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7797;
    public static final int CALL_DETAILS_PRESENTER_SET_MUTE_STATUS_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7798;
    public static final int CALL_DETAILS_PRESENTER_GET_MUTE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7799;
    public static final int CALL_DETAILS_PRESENTER_GET_AUDIO_STATE
            = PHONE_HMI_HEADER_ID_START + 7800;
    public static final int CALL_DETAILS_PRESENTER_DISCONNECT_AUDIO
            = PHONE_HMI_HEADER_ID_START + 7801;
    public static final int CALL_DETAILS_PRESENTER_CONNECT_AUDIO
            = PHONE_HMI_HEADER_ID_START + 7802;
    public static final int CALL_DETAILS_PRESENTER_CALL_WAITING_ON_TWO_DEVICE
            = PHONE_HMI_HEADER_ID_START + 7803;
    public static final int CONTACT_LIST_FRAGMENT_ON_PAGE_SELECTED_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7804;
    public static final int CONTACT_LIST_FRAGMENT_ON_PAGE_UNSELECTED_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7805;
    public static final int CONTACT_LIST_FRAGMENT_GET_CONTACT_DATA_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7806;
    public static final int CONTACT_LIST_FRAGMENT_GET_CONTACT_LIST_COUNT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7807;
    public static final int CONTACT_LIST_FRAGMENT_GET_SEARCH_DATA_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7808;
    public static final int CONTACT_LIST_FRAGMENT_ON_CLEAR_RESULT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7809;
    public static final int CONTACT_LIST_FRAGMENT_ON_SEARCH_RESULT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7810;
    public static final int CONTACT_LIST_FRAGMENT_EMERGENCY_SETTINGS_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7811;
    public static final int CONTACT_LIST_FRAGMENT_ON_SETTINGS_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7812;
    public static final int CONTACT_LIST_FRAGMENT_BROWSE_ENTER_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7813;
    public static final int CONTACT_LIST_FRAGMENT_SET_SOUND_EFFECT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7814;
    public static final int CONTACT_LIST_FRAGMENT_HANDLE_MESSAGE_TYPE
            = PHONE_HMI_HEADER_ID_START + 7815;
    public static final int CONTACT_LIST_FRAGMENT_HANDLE_MESSAGE
            = PHONE_HMI_HEADER_ID_START + 7816;
    public static final int CONTACT_LIST_FRAGMENT_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 7817;
    public static final int CONTACT_LIST_FRAGMENT_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 7818;
    public static final int FAVORITE_WIDGET_FRAGMENT_SET_FAV_CONTACT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7819;
    public static final int FAVORITE_WIDGET_FRAGMENT_PBAP_STATE_CHANGE_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7820;
    public static final int FAVORITE_WIDGET_FRAGMENT_VALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 7821;
    public static final int FAVORITE_WIDGET_FRAGMENT_INVALID_CONTEXT
            = PHONE_HMI_HEADER_ID_START + 7822;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_LIST_SIZE_NOT_CORRECTED
            = PHONE_HMI_HEADER_ID_START + 7823;
    public static final int PAIRING_COMPLETE_HANDLER_DD_JUDGE_STATE
            = PHONE_HMI_HEADER_ID_START + 7824;
    public static final int REPLACE_CONNECTED_HANDLER_DD_JUDGE_STATE
            = PHONE_HMI_HEADER_ID_START + 7825;
    public static final int PAIRING_COMPLETE_HANDLER_CHECK_POP_NOT_SHOWING
            = PHONE_HMI_HEADER_ID_START + 7826;
    public static final int REPLACE_CONNECTED_HANDLER_INVALID_SCREEN
            = PHONE_HMI_HEADER_ID_START + 7827;
    public static final int REPLACE_CONNECTED_HANDLER_SCREEN_CHANGE_SIZE_STATUS
            = PHONE_HMI_HEADER_ID_START + 7828;
    public static final int PAIRING_COMPLETE_HANDLER_BTSA_STATUS
            = PHONE_HMI_HEADER_ID_START + 7829;
    public static final int REPLACE_CONNECTED_HANDLER_REPLACE_FIRST
            = PHONE_HMI_HEADER_ID_START + 7830;
    public static final int REPLACE_CONNECTED_HANDLER_REPLACE_SECOND
            = PHONE_HMI_HEADER_ID_START + 7831;
    public static final int REPLACE_CONNECED_HANDLER_ON_GLOBAL_LAYOUT_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7832;
    public static final int REPLACE_CONNECED_HANDLER_ON_HEADER_CLICKED
            = PHONE_HMI_HEADER_ID_START + 7833;
    public static final int REPLACE_CONNECED_HANDLER_FAVORITE_CONTACT_CHANGED
            = PHONE_HMI_HEADER_ID_START + 7834;
    public static final int REPLACE_CONNECED_HANDLER_FAVORITE_CONTACT_CHANGED_LIST
            = PHONE_HMI_HEADER_ID_START + 7835;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_VIEW_TYPE
            = PHONE_HMI_HEADER_ID_START + 7836;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_VIEW_HOLDER_POSITION
            = PHONE_HMI_HEADER_ID_START + 7837;
    public static final int FAVORITE_WIDGET_FRAGMENT_ON_ROOT_VIEW_TRIGGERED
            = PHONE_HMI_HEADER_ID_START + 7838;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_UPDATE_DOWNLOAD_DATA_ITEM_DEFAULT_CASE
            = PHONE_HMI_HEADER_ID_START + 7839;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_UPDATE_DOWNLOAD_DATA_ITEM_NOT_HAVE_PBAP_SUPPORT
            = PHONE_HMI_HEADER_ID_START + 7840;
    public static final int DOWNLOAD_DATA_LIST_ADAPTER_UPDATE_DOWNLOAD_DATA_ITEM_PARAMETER_NULL
            = PHONE_HMI_HEADER_ID_START + 7841;
    public static final int HARD_CONTROL_PRESENTER_ADD_LISTENER
            = PHONE_HMI_HEADER_ID_START + 7842;
    public static final int HARD_CONTROL_PRESENTER_ADD_LISTENER_INSTANCE_INSTANCE_EXIST
            = PHONE_HMI_HEADER_ID_START + 7843;
    public static final int PH_DDP_EITHER_FUNCTION_NOT_PHONE_OR_STATE_NOT_CONNECT
            = PHONE_HMI_HEADER_ID_START + 7844;
    public static final int PH_DDP_DCSC_EITHER_FUNCTION_NOT_PHONE_OR_STATE_NOT_CONNECT
            = PHONE_HMI_HEADER_ID_START + 7845;
    public static final int DEVICE_DETAILS_PRESENTER_CHANGE_FUNCTION_STATE_VALUE_STATE
            = PHONE_HMI_HEADER_ID_START + 7846;
    public static final int DDP_ON_DEVICEDATA_STATUSCHANGED_DEVICE_DATA_NULL
            = PHONE_HMI_HEADER_ID_START + 7847;

    public static final int SC_FOR_DELETION_ON_DECRYPT_FAIL = PHONE_HMI_HEADER_ID_START + 7849;
    public static final int SC_ID_FOR_DELETION = PHONE_HMI_HEADER_ID_START + 7850;
    public static final int WIDGET_ID_FOR_RECREATION_EMPTY = PHONE_HMI_HEADER_ID_START + 7851;
    public static final int PSM_DB_DECRYPTION_SUCCESS = PHONE_HMI_HEADER_ID_START + 7852;
    public static final int PSM_DELETE_SHORTCUT_IDS = PHONE_HMI_HEADER_ID_START + 7853;
    public static final int PSM_DELETE_DB_DECRYPTION_STATUS = PHONE_HMI_HEADER_ID_START + 7854;
    public static final int PSM_DB_DECRYPTION_STATUS = PHONE_HMI_HEADER_ID_START + 7855;
    public static final int PSM_DB_DECRYPTION_FAILURE = PHONE_HMI_HEADER_ID_START + 7856;

    public static final int RLF_IS_SHOWING = PHONE_HMI_HEADER_ID_START + 7857;
    public static final int RLF_SET_SHOWING = PHONE_HMI_HEADER_ID_START + 7858;
    public static final int CIF_IS_SHOWING = PHONE_HMI_HEADER_ID_START + 7859;
    public static final int CIF_SET_SHOWING = PHONE_HMI_HEADER_ID_START + 7860;
    public static final int CLF_IS_SHOWING = PHONE_HMI_HEADER_ID_START + 7861;
    public static final int CLF_SET_SHOWING = PHONE_HMI_HEADER_ID_START + 7862;
    public static final int CLFP_IS_SHOWING = PHONE_HMI_HEADER_ID_START + 7863;
    public static final int CLFP_SET_SHOWING = PHONE_HMI_HEADER_ID_START + 7864;
    public static final int CIF_ONSCROLL_RIGHT = PHONE_HMI_HEADER_ID_START + 7865;
    public static final int CLF_ONSCROLL_RIGHT = PHONE_HMI_HEADER_ID_START + 7866;
    public static final int CLFP_ONSCROLL_RIGHT = PHONE_HMI_HEADER_ID_START + 7867;
    public static final int CLFP_CALL_LIST_FRAGMENT_ON_SCROLL_LEFT = PHONE_HMI_HEADER_ID_START + 7868;
    public static final int CIF_CALL_LIST_FRAGMENT_ON_SCROLL_LEFT = PHONE_HMI_HEADER_ID_START + 7869;
    public static final int CLF_CALL_LIST_FRAGMENT_ON_SCROLL_LEFT = PHONE_HMI_HEADER_ID_START + 7870;
    public static final int CIF_CALL_LIST_FRAGMENT_ON_SCROLL_RIGHT = PHONE_HMI_HEADER_ID_START + 7871;
    public static final int DLF_SET_IS_SHOWING_NOT_DEVICE_TAB
            = PHONE_HMI_HEADER_ID_START + 7872;
    public static final int PFWF_HIDE_LOADING_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 7873;
    public static final int PFWF_HIDE_LOADING_CONTENT_LAYOUT_NULL
            = PHONE_HMI_HEADER_ID_START + 7874;

    public static final int
            PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_SEARCH_ITEM_CLICK_POSITION =
            PHONE_HMI_HEADER_ID_START + 7875;
    public static final int PHONE_CONTACT_LIST_ADAPTER_ON_CONTACT_SEARCH_ITEM_CLICK_UPDATED_POSITION =
            PHONE_HMI_HEADER_ID_START + 7876;
    public static final int CLAWS_OCSIC_CNTCT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 7877;
    public static final int CLAWS_OCSIC_CNTACT_DATA_MCNTCT_LIST_ITEM_LSTNR_NULL
            = PHONE_HMI_HEADER_ID_START + 7878;
    public static final int CLAWS_OCSIC_VIEW_NULL = PHONE_HMI_HEADER_ID_START + 7879;
    public static final int CVH_DBIT_BUTTONHOLD_SELECTED = PHONE_HMI_HEADER_ID_START + 7880;
    public static final int CVH_DBIT_BUTTONHOLD_UNSELECTED = PHONE_HMI_HEADER_ID_START + 7881;

    //Gen3 Log Ids
    public static final int KEYPAD_FRAGMENT_SET_CALL_BUTTON_DISABLE_CALLLIST =
            GEN3_HEADER_ID_START + 1;
    public static final int KEYPAD_FRAGMENT_SET_CALL_BUTTON_DISABLE_CALLLIST_NULL =
            GEN3_HEADER_ID_START + 2;
    public static final int PHONE_FRAGMENT_ACTIVE_CALL_IN_OTHER_DEVICE_VALUE
            = GEN3_HEADER_ID_START + 4;
    public static final int PHONE_FRAGMENT_ACTIVE_CALL_IN_OTHER_DEVICE_EMPTY
            = GEN3_HEADER_ID_START + 5;
    public static final int CALL_DETAILS_MODEL_CALL_COUNT_SINGLE
            = GEN3_HEADER_ID_START + 6;
    public static final int CALL_DETAILS_MODEL_CALL_COUNT_MULTI
            = GEN3_HEADER_ID_START + 7;
    public static final int CALL_DETAILS_MODEL_CALL_COUNT_EMPTY
            = GEN3_HEADER_ID_START + 8;
    public static final int CALL_DETAILS_MODEL_CALL_COUNT
            = GEN3_HEADER_ID_START + 9;
    public static final int PSCPH_ONRECEIVE_ACTION = GEN3_HEADER_ID_START + 10;
    public static final int PSCPH_DD_SWITCH_POPUP_CLOSED = GEN3_HEADER_ID_START + 11;
    public static final int PSCPH_DD_STATE = GEN3_HEADER_ID_START + 12;
    public static final int KEYPAD_BASE_FRAGMENT_ON_PAGE_SELECTED = GEN3_HEADER_ID_START + 13;
    public static final int PHONE_RECENT_WIDGET_ADAPTER_IS_CALL_AVAILABLE_DEV_DET_PRESENTER_NULL
            = GEN3_HEADER_ID_START + 14;
    public static final int PHONE_RECENT_WIDGET_ADAPTER_IS_CALL_AVAILABLE_STATUS
            = GEN3_HEADER_ID_START + 15;

    public static final int CDP_IS_INCOMING_CALL_CALLDATA_LIST
            = GEN3_HEADER_ID_START + 17;
    public static final int CDP_IS_INCOMING_CALL_CALLDATA_LIST_CALL_STATUS
            = GEN3_HEADER_ID_START + 18;
    public static final int CDP_IICA_CALLDATA_NULL
            = GEN3_HEADER_ID_START + 19;
    public static final int CDP_IICA_CALLDATA_LIST_NULL_OR_EMPTY
            = GEN3_HEADER_ID_START + 20;
    public static final int CDP_IS_INCOMING_CALL_AVAILABLE
            = GEN3_HEADER_ID_START + 21;
    public static final int DDM_SET_SIRI_NOT_AVALAIBLE_STATUS =
            GEN3_HEADER_ID_START + 22;
    public static final int DDM_GET_SIRI_NOT_AVALAIBLE_STATUS =
            GEN3_HEADER_ID_START + 23;
    public static final int DDP_LAST_PACKAGE_NAME_OF_TOP_ACTIVITY =
            GEN3_HEADER_ID_START + 24;
    public static final int DDP_TOP_PACKAGE_IS_PHONE =
            GEN3_HEADER_ID_START + 25;
    public static final int LAST_PACKAGE_NAME_IS_NULL =
            GEN3_HEADER_ID_START + 26;
    public static final int PHONE_RECENT_WIDGET_ADAPTER_DIAL_AVAILABLE
            = GEN3_HEADER_ID_START + 27;
    public static final int PHONE_UTILITIES_GET_CONTACT_IMAGE_CURSOR_EXCEPTION
            = GEN3_HEADER_ID_START + 28;
    public static final int END_CALL_AND_DIAL_POPUP_ACTION_YES_NOT_SELECTED
            = GEN3_HEADER_ID_START + 29;
    public static final int DND_SETTINGS_USER_PRESSED
            = GEN3_HEADER_ID_START + 30;
    public static final int REMOTE_EXCEPTION_ON_SEND_DATA
            = GEN3_HEADER_ID_START + 31;
    public static final int REMOTE_EXCEPTION_IN_SEARCH_FRAGMENT
            = GEN3_HEADER_ID_START + 32;
    public static final int DDP_STOP_ACTIVE_AA = GEN3_HEADER_ID_START + 33;
    public static final int PCEPH_PROFILE_TYPE =
            GEN3_HEADER_ID_START + 34;
    public static final int PCEPH_BUNDLE_IS_NULL =
            GEN3_HEADER_ID_START + 35;
    public static final int RECENTS_MODEL_NEW_MARKET_TYPE
            = GEN3_HEADER_ID_START + 36;
    public static final int DEV_DETAILS_MODEL_NEW_MARKET_TYPE
            = GEN3_HEADER_ID_START + 37;
    public static final int PSNH_GET_DEVICE_NAME_NULL_DEVICE =
            GEN3_HEADER_ID_START + 38;
    public static final int PSNH_GET_DEVICE_NAME_NULL_BUNDLE =
            GEN3_HEADER_ID_START + 39;
    public static final int DDM_BT_CAPABILITIES_PAIRING_PROGRESS_STATUS
            = GEN3_HEADER_ID_START + 40;
    public static final int PH_PFP_DELAY_HANDLER_CHECK_INTENT = GEN3_HEADER_ID_START + 41;
    public static final int PH_ONRESUME_HANDLER_OR_MULTIPGR_NULL = GEN3_HEADER_ID_START + 42;
    public static final int PH_OBR_HANDLER_OR_MULTIPGR_NULL = GEN3_HEADER_ID_START + 43;
    public static final int PH_OBR_DELAY_HANDLER_CHECK_INTENT = GEN3_HEADER_ID_START + 44;
    public static final int PH_PF_CHECK_WIDGET_INTENT_NULL = GEN3_HEADER_ID_START + 45;
    public static final int PU0047_ONSTATECHANGED_DISCONNECT_AUDIO_REQUESTED =
            GEN3_HEADER_ID_START + 46;
    public static final int IMG_LOADER_SECURITY_EXCEPTION
            = GEN3_HEADER_ID_START + 47;

    public static final int PREVIOUS_CONNECTION_LOST_POPUP_DEVICE_PR_NAME =
            GEN3_HEADER_ID_START + 51;
    public static final int PH_PF_IPF_EPF_FRAG_NOT_ADDED = GEN3_HEADER_ID_START + 52;
    public static final int PH_PF_SDDF_FRAG_NOT_ADDED = GEN3_HEADER_ID_START + 53;
    public static final int FIND_EXT_SERVICE_BINDING_STATUS
            = GEN3_HEADER_ID_START + 54;
    public static final int SERVICE_APP_STATUS_CHECK
            = GEN3_HEADER_ID_START + 55;
    public static final int DISMISS_LOADING_IN_ACTIVITY
            = GEN3_HEADER_ID_START + 56;
    public static final int EARLY_APP_STARTED_CHECK_DELAY
            = GEN3_HEADER_ID_START + 57;
    public static final int LOADING_FRAGMENT_GET_IS_ACTIVE_IS_ACTIVE
            = GEN3_HEADER_ID_START + 58;
    public static final int FIND_EARLY_APP_STARTED
            = GEN3_HEADER_ID_START + 59;
    public static final int LOADING_SCREEN_IS_ACTIVE
            = GEN3_HEADER_ID_START + 61;
    public static final int PHONE_MAIN_ACTIVITY_ON_PAUSE_IS_EARLY_APP_STARTED
            = GEN3_HEADER_ID_START + 62;
    public static final int HMI_MANAGER_INSTANCE_IS_NULL
            = GEN3_HEADER_ID_START + 63;
    public static final int EXT_SERVICE_BINDING_STATUS
            = GEN3_HEADER_ID_START + 64;
    public static final int CONTEXT_IS_NULL
            = GEN3_HEADER_ID_START + 65;
    public static final int EXCEPTION_IN_EXTENDED_SERVICE_BINDING
            = GEN3_HEADER_ID_START + 66;
    public static final int PHONE_HMI_MANAGER_SERVICE_CONNECTED
            = GEN3_HEADER_ID_START + 67;
    public static final int PHONE_HMI_MANAGER_SERVICE_DISCONNECTED
            = GEN3_HEADER_ID_START + 68;
    public static final int PHONE_HMI_MANAGER_ON_EXTENDED_SERVICE_CONNECTED
            = GEN3_HEADER_ID_START + 69;
    public static final int BINDER_INSTANCE_IS_NULL
            = GEN3_HEADER_ID_START + 70;
    public static final int CONNECT_TO_VPS
            = GEN3_HEADER_ID_START + 71;
    public static final int VEHICLE_POWER_SERVICE_NULL
            = GEN3_HEADER_ID_START + 72;
    public static final int EARLY_APP_SERVICE_STARTED_VPS
            = GEN3_HEADER_ID_START + 73;
    public static final int VPS_INSTANCE_IS_NULL
            = GEN3_HEADER_ID_START + 74;
    public static final int PHONE_HMI_MANAGER_VPS_REMOTE_EXCEPTION
            = GEN3_HEADER_ID_START + 75;
    public static final int EARLY_APP_STARTED_IN_MAIN_ACTIVITY_ONCREATE
            = GEN3_HEADER_ID_START + 76;
    public static final int MAIN_ACTIVITY_HMI_MANAGER_NULL_INSTANCE
            = GEN3_HEADER_ID_START + 77;
    public static final int ENABLE_LOADING_IN_ACTIVITY
            = GEN3_HEADER_ID_START + 78;
    public static final int ENTRY_ON_APP_STOP
            = GEN3_HEADER_ID_START + 82;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_APP_EARLY_STARTED_ON_START
            = GEN3_HEADER_ID_START + 84;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_ON_CREATE_ENTRY
            = GEN3_HEADER_ID_START + 85;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SHOW_LOADING_ENTRY
            = GEN3_HEADER_ID_START + 86;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_VIEW_ENTRY
            = GEN3_HEADER_ID_START + 87;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_DEFAULT_DETAILS
            = GEN3_HEADER_ID_START + 88;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE_ON_CREATE_VIEW_ENTRY
            = GEN3_HEADER_ID_START + 89;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_DISMISS_LOADING
            = GEN3_HEADER_ID_START + 90;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_APP_EARLY_STARTED_ON_CREATE
            = GEN3_HEADER_ID_START + 91;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_INITIALIZE_ON_CREATE_ENTRY
            = GEN3_HEADER_ID_START + 92;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_SHOW_LOADING_ENTRY
            = GEN3_HEADER_ID_START + 93;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_INITIALIZE_VIEW_ENTRY
            = GEN3_HEADER_ID_START + 94;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_INITIALIZE_DEFAULT_DETAILS
            = GEN3_HEADER_ID_START + 95;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_INITIALIZE_ON_CREATE_VIEW_ENTRY
            = GEN3_HEADER_ID_START + 96;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_DISMISS_LOADING
            = GEN3_HEADER_ID_START + 97;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_ON_CREATE_VIEW_ENTRY
            = GEN3_HEADER_ID_START + 98;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_PENDING_INITIALIZATION
            = GEN3_HEADER_ID_START + 99;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_EARLY_APP_STATUS
            = GEN3_HEADER_ID_START + 100;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_HMI_MANAGER_INSTANCE_NULL
            = GEN3_HEADER_ID_START + 101;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_INITIALIZATION_PENDING_ONRESUME
            = GEN3_HEADER_ID_START + 102;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_SHOW_LOADING_ONRESUME
            = GEN3_HEADER_ID_START + 103;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_APP_STATUS_ON_CREATE_VIEW
            = GEN3_HEADER_ID_START + 104;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_INITIALIZATION_PENDING_CREATE_VIEW
            = GEN3_HEADER_ID_START + 105;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_SHOW_LOADING_ON_CREATE_VIEW
            = GEN3_HEADER_ID_START + 106;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_APP_STATUS_ON_PAUSE
            = GEN3_HEADER_ID_START + 107;
    public static final int PHONE_FAV_WIDGET_APP_STATUS_IN_SET_USER_VISIBILITY
            = GEN3_HEADER_ID_START + 108;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_PENDING_INITIALIZATION
            = GEN3_HEADER_ID_START + 110;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_EARLY_APP_STATUS
            = GEN3_HEADER_ID_START + 111;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_HMI_MANAGER_INSTANCE_NULL
            = GEN3_HEADER_ID_START + 112;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZATION_PENDING_ONRESUME
            = GEN3_HEADER_ID_START + 113;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SHOW_LOADING_ONRESUME
            = GEN3_HEADER_ID_START + 114;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_APP_STATUS_ON_CREATE_VIEW
            = GEN3_HEADER_ID_START + 115;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZATION_PENDING_CREATE_VIEW
            = GEN3_HEADER_ID_START + 116;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_SHOW_LOADING_ON_CREATE_VIEW
            = GEN3_HEADER_ID_START + 117;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_APP_STATUS_ON_PAUSE
            = GEN3_HEADER_ID_START + 118;
    public static final int PHONE_RECENT_WIDGET_APP_STATUS_IN_SET_USER_VISIBILITY
            = GEN3_HEADER_ID_START + 119;
    public static final int PHONE_FAV_WIDGET_FRAGMENT_VIEW_INIT_PENDING
            = GEN3_HEADER_ID_START + 120;
    public static final int PHONE_DEVICE_SETTINGS_CHARGE_ONLY_MODE_ENTRY
            = GEN3_HEADER_ID_START + 121;
    public static final int BACK_BUTTON_INTERFACE_NULL =
            GEN3_HEADER_ID_START + 122;
    public static final int BACK_BUTTON_ADD_LISTENER_NULL =
            GEN3_HEADER_ID_START + 123;
    public static final int BACK_BUTTON_REMOVE_LISTENER_NULL =
            GEN3_HEADER_ID_START + 124;
    public static final int PHONE_SERVICE_INTERFACE_SUBSCRIBE_BACK_BUTTON =
            GEN3_HEADER_ID_START + 125;
    public static final int PHONE_SERVICE_INTERFACE_SUBSCRIBE_BACK_BUTTON_NULL =
            GEN3_HEADER_ID_START + 126;
    public static final int PHONE_SERVICE_INTERFACE_UNSUBSCRIBE_BACK_BUTTON
            = GEN3_HEADER_ID_START + 127;
    public static final int PHONE_SERVICE_INTERFACE_UNSUBSCRIBE_BACK_BUTTON_NULL
            = GEN3_HEADER_ID_START + 128;
    public static final int PH_PBR_BACK_BUTTON
            = GEN3_HEADER_ID_START + 129;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_CREATE_VIEW_RECNT_PRSNTR_NULL =
            GEN3_HEADER_ID_START + 130;
    public static final int RP_NRLC_IRWSL_VIEW_INSTANCE_NULL =
            GEN3_HEADER_ID_START + 131;
    public static final int RP_NZRL_IRWSL_VIEW_INSTANCE_NULL =
            GEN3_HEADER_ID_START + 132;
    public static final int RP_ADD_WG_RCNT_VIEW_LSTNR_NULL =
            GEN3_HEADER_ID_START + 133;
    public static final int RP_REMOVE_WG_RCNT_VIEW_LSTNR_NULL =
            GEN3_HEADER_ID_START + 134;
    public static final int DSF_PBBA_DTLS_PRSNTR_NULL = GEN3_HEADER_ID_START + 135;
    public static final int PHONE_SERVICE_INTERFACE_GET_RECENTS_DWNLD_STATUS =
            GEN3_HEADER_ID_START + 136;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INIT_ONCREATE_CONTEXT_NULL =
            GEN3_HEADER_ID_START + 137;
    public static final int CALLDETAILSPRESENTER_NULL_SETINCOMINGCALLPOPUPDATA =
            GEN3_HEADER_ID_START + 138;
    public static final int SCREENSIZE_NOT_EIGHTPOINTFOUR =
            GEN3_HEADER_ID_START + 139;
    public static final int NOT_INCOMINGCALL_SETINCOMINGCALLPOPUPDATA =
            GEN3_HEADER_ID_START + 140;
    public static final int MCONTEXT_NULL_SETINCOMINGCALLPOPUPDATA =
            GEN3_HEADER_ID_START + 141;
    public static final int ISCALLAVAILABLEONTWOPHONES =
            GEN3_HEADER_ID_START + 142;
    public static final int SETINCOMINGCALLPOPUPDATA_STATUS =
            GEN3_HEADER_ID_START + 143;
    public static final int PH_PSEL_NOTIFY_VEHICLE_POWER_STATUS
            = GEN3_HEADER_ID_START + 144;
    public static final int PHONE_CALLBACK_MANAGER_MODEL_NOTIFY_POWER_STATUS
            = GEN3_HEADER_ID_START + 145;
    public static final int PH_PF_PWR_STATE_CHANGED
            = GEN3_HEADER_ID_START + 148;
    public static final int PRWF_PWR_STATE_CHANGED
            = GEN3_HEADER_ID_START + 149;
    public static final int PFWF_PWR_STATE_CHANGED
            = GEN3_HEADER_ID_START + 150;
    public static final int PF_HIGHLT_PACKAGE = GEN3_HEADER_ID_START + 151;
    public static final int PF_RM_HIGHLT_PACKAGE = GEN3_HEADER_ID_START + 152;
    public static final int ICP_NAICONP_INCOMING_CALL_VIEW_NULL =
            GEN3_HEADER_ID_START + 153;
    public static final int ICP_NOTIFY_INCOMINGCALL_ACCEPT_INCOMINGCALLVIEW_NULL =
            GEN3_HEADER_ID_START + 154;
    public static final int INCOMING_CALL_HANDLER_ACTION_CALL_ACCEPT_ON_PHONE_BTN_ENTRY =
            GEN3_HEADER_ID_START + 155;
    public static final int ICH_ACTION_ACCEPT_CALL_PHONE_CALLDATA_IS_NULL =
            GEN3_HEADER_ID_START + 156;
    public static final int ICH_ACTION_ACCEPT_INCOMINGCALL_PRESENTER_IS_NULL =
            GEN3_HEADER_ID_START + 157;
    public static final int INCOMING_CALL_HANDLER_CALL_TWOPHONE_STATUS =
            GEN3_HEADER_ID_START + 158;
    public static final int DDP_MAKE_PHONE_AS_FAVORITE =
            GEN3_HEADER_ID_START + 159;
    public static final int DCTH_ON_CLICK_PROJECTION =
            GEN3_HEADER_ID_START + 160;
    public static final int NO_PROJECTION_DEVICES_POPUP_ON_STATE_CHANGED
            = GEN3_HEADER_ID_START + 161;
    public static final int NO_PROJECTION_DEVICES_POPUP_LOG
            = GEN3_HEADER_ID_START + 162;
    public static final int NPDPH_IS_SHOWING
            = GEN3_HEADER_ID_START + 163;
    public static final int PDP_PROCESS_APP_DRAWER_CLICK_EVENT = GEN3_HEADER_ID_START + 164;
    public static final int PMBS_UPDATE_APP_DRAWER_AA_ICON = GEN3_HEADER_ID_START + 165;
    public static final int PMBS_SET_APPLICATION_ENABLED_WRAPPER = GEN3_HEADER_ID_START + 166;
    public static final int PMBS_SET_APPLICATION_ENABLED_WRAPPER_API = GEN3_HEADER_ID_START + 167;
    public static final int PMBS_SET_APPLICATION_ENABLED_WRAPPER_INVALID = GEN3_HEADER_ID_START + 168;
    public static final int DDM_IS_ANY_DEVICE_ACTIVE_FOR_PROFILE_NULL_DEVICE =
            GEN3_HEADER_ID_START + 169;
    public static final int DDM_IS_ANY_DEVICE_ACTIVE_FOR_PROFILE =
            GEN3_HEADER_ID_START + 170;
    public static final int PCH_STOP_PROJECTION_ON_PAIRING_COMPLETE_NULL_DDP
            = GEN3_HEADER_ID_START + 171;
    public static final int SET_COM_STATUS = GEN3_HEADER_ID_START + 172;
    public static final int SET_TEMP_DEV_STATUS = GEN3_HEADER_ID_START + 173;
    public static final int CARPLAY_FAV_WIDGET_ADAPTER_FAV_CONTACT_DATA_NULL
            = GEN3_HEADER_ID_START + 174;
    public static final int DLA_ID_REQUESTED_FOR_DISCONNECT_IS_NULL
            = GEN3_HEADER_ID_START + 175;
    public static final int PROFILE_CONNECTED_DEVICE_DATA_NULL
            = GEN3_HEADER_ID_START + 176;
    public static final int DDM_GCEDC_DEVICES_NULL
            = GEN3_HEADER_ID_START + 177;
    public static final int DEVICE_DETAILS_MODEL_GET_CONNECTED_ENABLED_DEVICE_COUNT
            = GEN3_HEADER_ID_START + 178;
    public static final int IS_TEN_POINT_TWO_FIVE_OR_SEVEN_VARIANT
            = GEN3_HEADER_ID_START + 179;
    public static final int WIDGET_CALL_SHOWING_MANAGER_INSTANCE_CREATED
            = GEN3_HEADER_ID_START + 180;
    public static final int WIDGET_CALL_SHOWING_MANAGER_INSTANCE_NOT_NULL
            = GEN3_HEADER_ID_START + 181;
    public static final int WIDGET_CALL_SHOWING_DECISIONS
            = GEN3_HEADER_ID_START + 182;
    public static final int FAVORITE_WIDGET_PRESENT
            = GEN3_HEADER_ID_START + 183;
    public static final int RECENT_WIDGET_PRESENT
            = GEN3_HEADER_ID_START + 184;
    public static final int WIDGET_ID_ARRAYLIST
            = GEN3_HEADER_ID_START + 185;
    public static final int FIRST_WIDGET
            = GEN3_HEADER_ID_START + 186;
    public static final int FIRST_WIDGET_FAVORITE
            = GEN3_HEADER_ID_START + 187;
    public static final int SECOND_WIDGET
            = GEN3_HEADER_ID_START + 188;
    public static final int SECOND_WIDGET_FAVORITE
            = GEN3_HEADER_ID_START + 189;
    public static final int WIDGET_UNREGISTERED
            = GEN3_HEADER_ID_START + 190;
    public static final int WIDGET_REMOVED
            = GEN3_HEADER_ID_START + 191;
    public static final int WIDGET_SIZE_UPDATED
            = GEN3_HEADER_ID_START + 192;
    public static final int DECISIONS_MAP_EMPTY
            = GEN3_HEADER_ID_START + 193;
    public static final int REGISTERED_WIDGETS_ARE_EMPTY
            = GEN3_HEADER_ID_START + 194;
    public static final int IS_NEED_TO_REGISTER
            = GEN3_HEADER_ID_START + 195;
    public static final int WIDGETS_HAVE_UNIQUE_SIZE
            = GEN3_HEADER_ID_START + 196;
    public static final int FAVORITE_WIDGET_VIEW_NULL
            = GEN3_HEADER_ID_START + 197;
    public static final int FAVORITE_WIDGET_NOT_VISIBLE
            = GEN3_HEADER_ID_START + 198;
    public static final int FAVORITE_WIDGET_SUBSCRIPTION_VIA_ONRESUME
            = GEN3_HEADER_ID_START + 199;
    public static final int FAVORITE_WIDGET_UNSUBSCRIPTION_VIA_ONPAUSE
            = GEN3_HEADER_ID_START + 200;
    public static final int CALL_SHOW_IN_FAVORITE_WIDGET
            = GEN3_HEADER_ID_START + 201;
    public static final int FAVORITE_WIDGET_SUBSCRIPTION_VIA_USER_VISIBLE_HINT
            = GEN3_HEADER_ID_START + 202;
    public static final int FAVORITE_WIDGET_UNSUBSCRIPTION_VIA_USER_VISIBLE_HINT
            = GEN3_HEADER_ID_START + 203;
    public static final int FAVORITE_WIDGET_CALL_SHOW
            = GEN3_HEADER_ID_START + 204;
    public static final int FAVORITE_WIDGET_CALL_SHOWING_DECISION
            = GEN3_HEADER_ID_START + 205;
    public static final int FAVORITE_WIDGET_SIZE
            = GEN3_HEADER_ID_START + 206;
    public static final int RECENT_CALL_SHOW_MANAGER_IS_NULL_AT_UN_SUBSCRIPTION
            = GEN3_HEADER_ID_START + 207;
    public static final int RECENT_WIDGET_VIEW_NULL
            = GEN3_HEADER_ID_START + 208;
    public static final int RECENT_WIDGET_NOT_VISIBLE
            = GEN3_HEADER_ID_START + 209;
    public static final int RECENT_WIDGET_SUBSCRIPTION_VIA_ONRESUME
            = GEN3_HEADER_ID_START + 210;
    public static final int RECENT_WIDGET_UNSUBSCRIPTION_VIA_ONPAUSE
            = GEN3_HEADER_ID_START + 211;
    public static final int CALL_SHOW_IN_RECENT_WIDGET
            = GEN3_HEADER_ID_START + 212;
    public static final int RECENT_WIDGET_SUBSCRIPTION_VIA_USER_VISIBLE_HINT
            = GEN3_HEADER_ID_START + 213;
    public static final int RECENT_WIDGET_UNSUBSCRIPTION_VIA_USER_VISIBLE_HINT
            = GEN3_HEADER_ID_START + 214;
    public static final int RECENT_WIDGET_CALL_SHOW
            = GEN3_HEADER_ID_START + 215;
    public static final int RECENT_WIDGET_CALL_SHOWING_DECISION
            = GEN3_HEADER_ID_START + 216;
    public static final int RECENT_WIDGET_SIZE
            = GEN3_HEADER_ID_START + 217;
    public static final int FAVORITE_CALL_SHOW_MANAGER_IS_NULL_AT_SIZE_UPDATE
            = GEN3_HEADER_ID_START + 218;
    public static final int FAVORITE_CALL_SHOW_MANAGER_IS_NULL_AT_UN_SUBSCRIPTION
            = GEN3_HEADER_ID_START + 219;
    public static final int RECENT_CALL_SHOW_MANAGER_IS_NULL_AT_SIZE_UPDATE
            = GEN3_HEADER_ID_START + 220;
    public static final int FAVORITE_CALL_SHOW_STATUS
            = GEN3_HEADER_ID_START + 221;
    public static final int RECENT_CALL_SHOW_STATUS
            = GEN3_HEADER_ID_START + 222;
    public static final int WCSMF_FAILED
            = GEN3_HEADER_ID_START + 223;
    public static final int UCSDFWF_WIDGET_ID_NULL
            = GEN3_HEADER_ID_START + 224;
    public static final int WVU_FWF_VIEW_NULL
            = GEN3_HEADER_ID_START + 225;
    public static final int WVU_FWF_IS_RESUMED_FALSE
            = GEN3_HEADER_ID_START + 226;
    public static final int WNVU_FWF_IS_RESUMED_FALSE
            = GEN3_HEADER_ID_START + 227;
    public static final int WCSMRWF_FAILED
            = GEN3_HEADER_ID_START + 228;
    public static final int UCSDRWF_WIDGET_ID_NULL
            = GEN3_HEADER_ID_START + 229;
    public static final int WVU_RWF_VIEW_NULL
            = GEN3_HEADER_ID_START + 230;
    public static final int WVU_RWF_IS_RESUMED_FALSE
            = GEN3_HEADER_ID_START + 231;
    public static final int WIDGET_SIZES
            = GEN3_HEADER_ID_START + 232;
    public static final int STORE_WIDGET_INFO
            = GEN3_HEADER_ID_START + 233;
    public static final int WIDGET_CALL_SHOWING_MANAGER_INFORM_DECISION_RUNNABLE_PROCESSED
            = GEN3_HEADER_ID_START + 234;
    public static final int PMBS_SET_PROJ_SHORTCUT_ENABLED_WRAPPER = GEN3_HEADER_ID_START + 235;
    public static final int PMBS_SET_PROJ_SHORTCUT_ENABLED_WRAPPER_API = GEN3_HEADER_ID_START + 236;
    public static final int FVC_UPDATE_RECENT_FRAGMENT_VISIBILITY_STATUS
            = GEN3_HEADER_ID_START + 237;
    public static final int FVC_UPDATE_FAVORITE_FRAGMENT_VISIBILITY_STATUS
            = GEN3_HEADER_ID_START + 238;
    public static final int FVC_UPDATE_STATUSBAR_ATLEAST_ONE_RECENT_VISIBLE
            = GEN3_HEADER_ID_START + 239;
    public static final int FVC_UPDATE_STATUSBAR_FAVORITE_ON_RESUME_AVAILABLE
            = GEN3_HEADER_ID_START + 240;
    public static final int PH_RECENT_WIDGET_FRAGMENT_FAV_WIDGET_STATE
            = GEN3_HEADER_ID_START + 241;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_DIAL_UPDATE_TRIGGERED
            = GEN3_HEADER_ID_START + 242;
    public static final int RECENT_WIDGET_FRAGMENT_REFRESH_LIST_TRIGGERED
            = GEN3_HEADER_ID_START + 243;
    public static final int PHONE_RECENT_WIDGET_ADAPTER_DIAL_STATUS
            = GEN3_HEADER_ID_START + 244;
    public static final int PHONE_RECENT_WIDGET_ADAPTER_IS_DIAL_FEATURE_ENABLE_STATUS
            = GEN3_HEADER_ID_START + 245;
    public static final int PHONE_RECENT_WIDGET_DISPLAY_LOADING_PBAP_STATUS
            = GEN3_HEADER_ID_START + 246;
    public static final int PHONE_DEVICE_LIST_ADAPTER_UPDATE_PROJECTION_ICON
            = GEN3_HEADER_ID_START + 247;
    public static final int PHONE_BASE_DM_SCREEN_ACTV_STATUS
            = GEN3_HEADER_ID_START + 248;
    public static final int PHONE_BASE_GET_LAST_VIWD_TAB
            = GEN3_HEADER_ID_START + 249;
    public static final int PHN_SRV_INTERFACE_GET_SHORTCUT_CONTACTS =
            GEN3_HEADER_ID_START + 250;
    public static final int PHONE_BOOK_BASE_FRAGMENT_FRAGMENT_NOT_ADDED
            = GEN3_HEADER_ID_START + 251;
    public static final int RP_OPSC_SAME_CONN_STATUS
            = GEN3_HEADER_ID_START + 252;
    public static final int RP_OPSC_DIFF_CONN_STATUS
            = GEN3_HEADER_ID_START + 253;
    public static final int RP_OPSC_DEVICE_DATA_NULL
            = GEN3_HEADER_ID_START + 254;
    public static final int PF_SHOWDEVICEDETALS_FRAGMENT_LAST_VIEWED_TAB
            = GEN3_HEADER_ID_START + 255;
    public static final int PH_ABC_DISMISS_POPUP_CALLED
            = GEN3_HEADER_ID_START + 256;
    public static final int PH_SEARCH_DISMISS_POPUP_CALLED
            = GEN3_HEADER_ID_START + 257;
    public static final int PF_SHOWDEVICEDETALS_KEYBOARD_LISTENER_IS_NULL
            = GEN3_HEADER_ID_START + 258;
    public static final int PF_SHOWDEVICEDETALS_ABC_KEYBOARD_LISTENER_IS_NULL
            = GEN3_HEADER_ID_START + 259;
    public static final int DLA_PROFILE_CONNECTED_STATUS =
            GEN3_HEADER_ID_START + 260;
    public static final int DLA_IS_ANY_PROFILE_CONNECTED =
            GEN3_HEADER_ID_START + 261;
    public static final int DLA_AA_PROJECTION_STATUS =
            GEN3_HEADER_ID_START + 262;
    public static final int DLA_UPDATE_FUNCTION_ICON_PROFILE_STATUS =
            GEN3_HEADER_ID_START + 263;
    public static final int DLA_UPDATE_FUNCTION_ICON_STATUS =
            GEN3_HEADER_ID_START + 264;

    public static final int DDM_IS_PROJECTION_ACTIVE_FOR_DEVICE
            = GEN3_HEADER_ID_START + 266;
    public static final int DCTH_CANCEL_ALL_INSTANCES
            = GEN3_HEADER_ID_START + 267;
    public static final int CDP_AV_CALL_DTLS_VIEW_ADDED = GEN3_HEADER_ID_START + 272;
    public static final int PFP_AV_IPHONE_VIEW_ADDED = GEN3_HEADER_ID_START + 273;
    public static final int RP_ADD_WG_RCNT_VIEW_ADDED = GEN3_HEADER_ID_START + 274;
    public static final int DLF_POWER_STATE_CHANGE = GEN3_HEADER_ID_START + 275;

    public static final int TOP_ACTIVITY_CHANGED_PACKAGE_NAME =
            GEN3_HEADER_ID_START + 278;
    public static final int CONTACT_INFO_FRAGMENT_TAC_PACKAGE_NAME_NULL =
            GEN3_HEADER_ID_START + 280;
    public static final int TRANSFER_POPUP_CLOSE_RECEIPT
            = GEN3_HEADER_ID_START + 281;
    public static final int TRANSFER_AND_START_PROJECTION_NOTIFICATION_USER_INTERACTION
            = GEN3_HEADER_ID_START + 282;
    public static final int DDP_GTA_PKG_NAME
            = GEN3_HEADER_ID_START + 283;
    public static final int DSI_GET_CONNECTED_DEVICE_DATA_NULL =
            GEN3_HEADER_ID_START + 284;
    public static final int DSI_GET_CONNECTED_DEVICE_DATA_DETAILS =
            GEN3_HEADER_ID_START + 285;
    public static final int PROJECTION_CONNECTION_ERROR_CANCEL_INVALID_RECEIPT
            = GEN3_HEADER_ID_START + 286;
    public static final int PCEPH_IS_SHOWING
            = GEN3_HEADER_ID_START + 287;
    public static final int CLFWSC_TUNE_KNOB_POSITION_RESET_TO_INVALID
            = GEN3_HEADER_ID_START + 291;
    public static final int PHN_HMI_DISMISS_PU540_WHEN_DD_ACTIVE
            = GEN3_HEADER_ID_START + 292;
    public static final int PROJECTION_NO_PHONE_POPUP_DD_STATE_CHANGE
            = GEN3_HEADER_ID_START + 293;
    public static final int PHONE_BROADCAST_SWE_EVENT_STATUS
            = GEN3_HEADER_ID_START + 294;
    public static final int DDP_SET_SWC_EVENT_STATUS
            = GEN3_HEADER_ID_START + 295;
    public static final int DDP_GET_SWC_EVENT_STATUS
            = GEN3_HEADER_ID_START + 296;
    public static final int PHONE_HMI_PHONE_REC_WIDGET_PV_NULL =
            GEN3_HEADER_ID_START + 297;
    public static final int PHONE_HMI_PHONE_FAV_WIDGET_PV_NULL =
            GEN3_HEADER_ID_START + 298;
    public static final int PHONE_HMI_REC_GLL_NOT_ADDED =
            GEN3_HEADER_ID_START + 299;
    public static final int PHONE_HMI_FAV_GLL_NOT_ADDED =
            GEN3_HEADER_ID_START + 300;
    public static final int EDIT_DIALPAD_DISMISS = GEN3_HEADER_ID_START + 301;
    public static final int PF_SHOWDEVICEDETALS_DIALOG_LISTENER_IS_NULL = GEN3_HEADER_ID_START + 302;
    public static final int CONTACT_INFO_DIALOG_DISMISS = GEN3_HEADER_ID_START + 303;
    public static final int PF_SHOWDEVICEDETALS_DND_DIALOG_INSTANCE_NULL = GEN3_HEADER_ID_START + 304;
    public static final int PF_SHOWDEVICEDETALS_SETTINGS_DIALOG_INSTANCE_NULL = GEN3_HEADER_ID_START + 305;
    public static final int DND_SETTINGS_DIALOG_DISMISS = GEN3_HEADER_ID_START + 306;
    public static final int PFP_SET_DIALOG_DISMISS_LISTENER = GEN3_HEADER_ID_START + 307;
    public static final int PFP_SET_DIALOG_DISMISS_LISTENER_NULL = GEN3_HEADER_ID_START + 308;
    public static final int PF_SHOWDEVICEDETALS_ARRAY_LIST_NULL_OR_EMPTY = GEN3_HEADER_ID_START + 309;
    public static final int PFP_REMOVE_DIALOG_DISMISS_LISTENER = GEN3_HEADER_ID_START + 310;
    public static final int PFP_DIALOG_DISMISS_LISTENER_NOT_REMOVED = GEN3_HEADER_ID_START + 311;
    public static final int STATUS_BAR_SIRI_ADDED = GEN3_HEADER_ID_START + 312;
    public static final int CDP_GET_ACTIVE_CALL_STATUS = GEN3_HEADER_ID_START + 313;
    public static final int DSEL_HU_NAME = GEN3_HEADER_ID_START + 314;
    public static final int DSEH_HU_NAME_HASHMAP_NULL = GEN3_HEADER_ID_START + 315;
    public static final int PH_DDM_HU_NAME = GEN3_HEADER_ID_START + 316;
    public static final int DDH_SET_HU_NAME = GEN3_HEADER_ID_START + 317;
    public static final int SSP_SET_HU_NAME = GEN3_HEADER_ID_START + 318;
    public static final int DDM_HEADUNIT_NAME = GEN3_HEADER_ID_START + 319;
    public static final int DSEL_HU_NAME_NULL_OR_EMPTY = GEN3_HEADER_ID_START + 320;
    public static final int PCMM_HEADUNIT_NAME_OBSERVER_SIZE = GEN3_HEADER_ID_START + 321;
    public static final int FCF_PREVIOUS_ACTIVE_DEVICE
            = GEN3_HEADER_ID_START + 322;
    public static final int FCF_DEVICES_SCROLL_POSITION_LIST_BEFORE_UPDATE
            = GEN3_HEADER_ID_START + 323;
    public static final int FCF_DEVICES_SCROLL_POSITION_LIST_AFTER_UPDATE
            = GEN3_HEADER_ID_START + 324;
    public static final int FCF_SCROLL_POSITION_SET_DEVICEID
            = GEN3_HEADER_ID_START + 325;
    public static final int FCF_SCROLL_POSITION_SET_POSITION_AND_OFFSET
            = GEN3_HEADER_ID_START + 326;
    public static final int FCF_SCROLL_POSITION_UPDATED_DEVICEID
            = GEN3_HEADER_ID_START + 327;
    public static final int FCF_SCROLL_POSITION_UPDATED_POSITION_AND_OFFSET
            = GEN3_HEADER_ID_START + 328;
    public static final int FCF_SET_SCROLL_POSITION_AS_DEFAULT
            = GEN3_HEADER_ID_START + 329;


    public static final int NO_PHONE_POPUP_DD_STATE_CHANGE
            = GEN3_HEADER_ID_START + 330;
    public static final int CSLFWCS_RESETING_SLECTED_ITEM_TO_1_FOR_TUNE_KNOB
            = GEN3_HEADER_ID_START + 331;

    public static final int SET_PROJECTION_ICON_WIRELESS = GEN3_HEADER_ID_START + 332;
    public static final int SET_PROJECTION_ICON_CONNECTED_WIRED = GEN3_HEADER_ID_START + 333;
    public static final int DEVICE_LIST_ADAPTER_PROJECTION_ICON_STATE = GEN3_HEADER_ID_START + 334;
    public static final int REPLACE_CONNECTED_DD_STATE_CHANGED_PAIRING_STATUS
            = GEN3_HEADER_ID_START + 335;
    /**
     * DND list adapter Driver Distraction presenter is null.
     */
    public static final int DND_SETTINGS_DD_PRESENTER_NULL = GEN3_HEADER_ID_START + 336;

    /**
     * Driver Distraction presenter set display status.
     */
    public static final int DD_PRESENTER_SET_POPUP_DISPLAY_STATUS = GEN3_HEADER_ID_START + 337;

    /**
     * Driver Distraction presenter get display status.
     */
    public static final int DD_PRESENTER_GET_POPUP_DISPLAY_STATUS = GEN3_HEADER_ID_START + 338;

    public static final int FCF_TUNE_KNOB_LEFT_INVALID_STATE
            = GEN3_HEADER_ID_START + 343;
    public static final int FCF_TUNE_KNOB_RIGHT_INVALID_STATE
            = GEN3_HEADER_ID_START + 344;

    public static final int CREATE_SHORTCUT_ACTIVITY_TAC_PACKAGE_NAME =
            GEN3_HEADER_ID_START + 345;
    public static final int CREATE_SHORTCUT_ACTIVITY_TAC_PACKAGE_NAME_NULL =
            GEN3_HEADER_ID_START + 346;
    public static final int DDP_STMPF_TOP_ACTIVITY_CHANGE_VIEW_NULL = GEN3_HEADER_ID_START + 347;
    public static final int DDP_AV_TOP_ACTIVITY_CHANGE_VIEW_NULL = GEN3_HEADER_ID_START + 348;
    public static final int DDP_RV_TOP_ACTIVITY_CHANGE_VIEW_NULL = GEN3_HEADER_ID_START + 349;
    public static final int PH_DDP_ADD_TOP_ACTIVITY_CHANGE_VIEW = GEN3_HEADER_ID_START
            + 350;
    public static final int PH_DDP_REMOVE_TOP_ACTIVITY_CHANGE_VIEW = GEN3_HEADER_ID_START
            + 351;
    public static final int CREATE_SHORTCUT_ACTIVITY_ON_DESTROY_ENTRY
            = GEN3_HEADER_ID_START + 352;
    public static final int DSEL_NOTIFY_MENUBAR_PCKG_NAME = GEN3_HEADER_ID_START + 353;
    public static final int DDM_NOTIFY_MENUBAR_PCKG_NAME = GEN3_HEADER_ID_START + 354;
    public static final int PFP_MENUBAR_HGLT_REQUESTED = GEN3_HEADER_ID_START + 355;
    public static final int PFP_SMH_IPHONE_VIEW_NULL = GEN3_HEADER_ID_START + 356;
    public static final int DDM_NMBH_CONNECTION_LISTENER_NULL = GEN3_HEADER_ID_START + 357;
    public static final int DDP_SET_MENUBAR_PCKG_NAME = GEN3_HEADER_ID_START + 358;
    public static final int PF_CHECK_DMS_CONNECTED = GEN3_HEADER_ID_START + 359;
    public static final int PH_IPF_DMS_CONNECTED = GEN3_HEADER_ID_START + 360;
    public static final int PH_IPEPF_DMS_CONNECTED = GEN3_HEADER_ID_START + 361;
    public static final int DDP_DMS_CONNECTED = GEN3_HEADER_ID_START + 362;
    public static final int PBR_MENUBAR_PCKG_NAME = GEN3_HEADER_ID_START + 363;
    public static final int DSI_PHONE_BIND_STATUS = GEN3_HEADER_ID_START + 364;
    public static final int PHONE_BOOK_DEVICE_DELETION_DEV_ID = GEN3_HEADER_ID_START + 365;
    public static final int PHONE_BOOK_DEVICE_DELETION_NO_DEVICE_IN_MAP = GEN3_HEADER_ID_START + 366;
    public static final int CLF_UPDATE_CONTACT_LIST_BACKGROUND_THREAD_NAME
            = GEN3_HEADER_ID_START + 367;
    public static final int CLF_UPDATE_CONTACT_LIST_MAIN_THREAD_DEVICE_ID
            = GEN3_HEADER_ID_START + 368;
    public static final int HFP_SHORTCUT_PAIRED_DEVICE_ID = GEN3_HEADER_ID_START + 369;
    public static final int HFP_SHORTCUT_CHANGED_STATUS = GEN3_HEADER_ID_START + 370;
    public static final int SHORTCUT_ONACTIVE_CHANGED_DEVICE_ID = GEN3_HEADER_ID_START + 371;
    public static final int PHONE_CALLBACK_MANAGER_NOTIFY_STATUS_TYPE_HASHMAP
            = GEN3_HEADER_ID_START + 372;
    public static final int PHONE_CALLBACK_MANAGER_CONTACTS_LIST_CHANGE_STRING
            = GEN3_HEADER_ID_START + 373;
    public static final int PHONE_BOOK_MODEL_GET_PHONE_DOWNLOAD_STATUS
            = GEN3_HEADER_ID_START + 375;
    public static final int PHONE_BOOK_FETCH_DOING_BACKGROUND_DEV_ID
            = GEN3_HEADER_ID_START + 376;
    public static final int PHONE_BOOK_FETCH_POST_EXECUTE_NOTIFY_CONTACT_LIST
            = GEN3_HEADER_ID_START + 377;
    public static final int PHONE_BOOK_PRESENTER_NOTIFY_CONTACTS_CHANGED
            = GEN3_HEADER_ID_START + 378;
    public static final int PHONE_BOOK_FRAGMENT_VARIANT_DEV_IDS
            = GEN3_HEADER_ID_START + 379;
    public static final int PHONE_BOOK_FRAGMENT_VARIANT_DEV_NULL_DIFF_DEVICE_ID
            = GEN3_HEADER_ID_START + 381;
    public static final int PHONE_BOOK_FRAGMENT_UPDATE_PHONE_BOOK_SCREEN_DOWNLOAD_STATUS
            = GEN3_HEADER_ID_START + 383;
    public static final int PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_SCREEN
            = GEN3_HEADER_ID_START + 384;
    public static final int PHONE_BOOK_FRAGMENT_DISPLAY_FRAGMENT_SCREEN_ELSE
            = GEN3_HEADER_ID_START + 385;
    public static final int PHONE_BOOK_MODEL_FETCH_CONTACT_DEVID
            = GEN3_HEADER_ID_START + 386;
    public static final int PHONE_MAIN_ACTIVITY_BASE_FRAGMENT_ADDED = GEN3_HEADER_ID_START + 387;
    public static final int CONTACT_INFO_FRAGMENT_ON_BACK_HK_PRESSED = GEN3_HEADER_ID_START + 388;
    public static final int CONTACT_INFO_FRAGMENT_SUBSCRIBE_BACK_HK = GEN3_HEADER_ID_START + 389;
    public static final int CONTACT_LIST_FRAGMENT_SUBSCRIBE_BACK_HK = GEN3_HEADER_ID_START + 390;
    public static final int CONTACT_LIST_FRAGMENT_ON_BACK_HK_PRESSED = GEN3_HEADER_ID_START + 391;
    public static final int CONTACT_INFO_LAST_ACTIVE_TAB_ON_DISMISS = GEN3_HEADER_ID_START + 392;

    public static final int PH_MAIN_ACTIVITY_SET_PHONE_MODULE_ACTIVE_STATUS
            = GEN3_HEADER_ID_START + 397;
    public static final int CONTACT_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID
            = GEN3_HEADER_ID_START + 398;
    public static final int DEVICE_INQUIRY_DIALOG_DISMISS = GEN3_HEADER_ID_START + 399;

    public static final int PH_CALL_DETAILS_MODEL_IS_CALL_EXISTS_ON_PU0047 = GEN3_HEADER_ID_START + 400;

    public static final int UPDATE_WIDGET_SIZE_SUCCESS = GEN3_HEADER_ID_START + 401;
    public static final int PERSONAL_ACC_CWSJD_JSON_EXCEPTION = GEN3_HEADER_ID_START + 402;
    public static final int PROFILE_WIDGET_SIZE_UPDATING_DATA = GEN3_HEADER_ID_START + 403;
    public static final int RETRIEVED_SHORTCUT_DATA_NULL_SPSWSD = GEN3_HEADER_ID_START + 404;
    public static final int PERSONAL_ACCOUNT_CURSOR_NULL_SPSWSD = GEN3_HEADER_ID_START + 405;
    public static final int PERSONAL_ACC_JSON_EXCEPTION_SPSWSD = GEN3_HEADER_ID_START + 406;
    public static final int PERSONAL_ACCOUNT_CONTECT_RESOLVER_IS_NULL_SPSWSD = GEN3_HEADER_ID_START + 407;
    public static final int PERSONAL_ACC_RWSJD_JSON_EXCEPTION = GEN3_HEADER_ID_START + 408;
    public static final int PROFILE_WIDGET_SIZE_REMOVING_DATA = GEN3_HEADER_ID_START + 409;
    public static final int PROFILE_UPDATION_JAE = GEN3_HEADER_ID_START + 410;
    public static final int PROFILE_UPDATION_CCE = GEN3_HEADER_ID_START + 411;
    public static final int WSS_EXIT = GEN3_HEADER_ID_START + 412;
    public static final int UPDATE_WIDGET_SIZE_CRN = GEN3_HEADER_ID_START + 413;
    public static final int PHONE_GET_PERSONAL_ACCOUNT_URL_SPSWSD = GEN3_HEADER_ID_START + 414;
    public static final int DATA_RETRIEVED_FROM_PROFILE_SPSWSD = GEN3_HEADER_ID_START + 415;
    public static final int PH_PFP_ON_START = GEN3_HEADER_ID_START + 424;
    public static final int PH_PFP_ON_ATTACH = GEN3_HEADER_ID_START + 425;
    public static final int PH_MAIN_ACTIVITY_ON_CREATE = GEN3_HEADER_ID_START + 426;
    public static final int PH_MAIN_ACTIVITY_ON_DESTROY = GEN3_HEADER_ID_START + 427;
    public static final int PH_MAIN_ACTIVITY_ON_START = GEN3_HEADER_ID_START + 428;
    public static final int UPDATE_WIDGET_SIZE = GEN3_HEADER_ID_START + 429;
    public static final int UPDATE_WIDGET_SIZE_FAILED = GEN3_HEADER_ID_START + 430;
    public static final int RECENT_BASE_FRAGMENT_ON_CREATE_LAST_VIEWED_SCREEN
            = GEN3_HEADER_ID_START + 431;
    public static final int PB_BASE_FRAGMENT_ON_CREATE_LAST_VIEWED_SCREEN
            = GEN3_HEADER_ID_START + 432;
    public static final int DIF_DISMISS_INVOKED = GEN3_HEADER_ID_START + 433;

    public static final int PSEH_HM_TYPE = GEN3_HEADER_ID_START + 434;
    public static final int CDM_SECT_TIMER = GEN3_HEADER_ID_START + 435;
    public static final int CDM_SECT_ENDCALL_TIMER = GEN3_HEADER_ID_START + 436;
    public static final int CDM_SECT_SCT_NOT_INVOKED = GEN3_HEADER_ID_START + 437;
    public static final int CDM_SCT_INVOKED = GEN3_HEADER_ID_START + 438;
    public static final int PSEH_STOCLE_CALL_DATA_LIST_EMPTY = GEN3_HEADER_ID_START + 439;
    public static final int PSEH_STOCLE_CALL_DATA_LIST_NOT_EMPTY = GEN3_HEADER_ID_START + 440;
    public static final int PSEH_STOCLE_HASHMAP_NULL = GEN3_HEADER_ID_START + 441;
    public static final int PFP_SET_CONTACT_INFO_CLOSE_LISTENER_IS_NULL = GEN3_HEADER_ID_START + 442;
    public static final int PFP_CONTACT_INFO_CLOSE_LISTENER_NOT_REMOVED = GEN3_HEADER_ID_START + 443;
    public static final int PFP_CONTACT_INFO_CLOSE_DIALOG_LISTENER_IS_NULL = GEN3_HEADER_ID_START + 444;
    public static final int PFP_CONTACT_INFO_CLOSE_DIALOG_ARRAY_IS_NULL = GEN3_HEADER_ID_START + 445;
    public static final int SEARCH_FRAGMENT_KEYBOARD_CLOSE = GEN3_HEADER_ID_START + 446;
    public static final int ABC_JUMP_KEYBOARD_DF_CLOSE = GEN3_HEADER_ID_START + 447;
    public static final int DND_CUSTOM_MESSAGE_FRAGMENT_CLOSE = GEN3_HEADER_ID_START + 448;
    public static final int PHONE_HMI_BROADCAST_CONFIG_CHANGES_STATUS_BAR_MGR_NULL
            = GEN3_HEADER_ID_START + 449;
    public static final int PH_SBM_RVU_STATUS_ON_LANGUAGE_CHANGE
            = GEN3_HEADER_ID_START + 450;

    public static final int PHONE_RECENT_WIDGET_FRAGMENT_ON_EMERGENCY_NUMBER_CHANGED_ENTRY
            = GEN3_HEADER_ID_START + 451;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_EMERGENCY_NUMBER
            = GEN3_HEADER_ID_START + 452;
    public static final int RECENT_WIDGET_FRAGMENT_UPDATE_EMERGENCY_NUMBER_CHANGED_ENTRY
            = GEN3_HEADER_ID_START + 453;
    public static final int RECENT_WIDGET_ADAPTER_SET_EMERGENCY_NUMBER_CHANGED_ENTRY
            = GEN3_HEADER_ID_START + 454;
    public static final int PHONE_CALL_BACK_MNGER_MODEL_NOTIFY_EMERGENCY_NUMBERS_RECENT_DATA_NULL
            = GEN3_HEADER_ID_START + 455;
    public static final int RECENT_WIDGET_ADAPTER_EMERGENCY_NUMBER_IS_NULL
            = GEN3_HEADER_ID_START + 456;
    public static final int RECENT_LIST_FRAGMENT_EMERGENCY_NUMBER_IS_NULL
            = GEN3_HEADER_ID_START + 457;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_GET_CHILD_FRAGMENT_MANAGER_NULL
            = GEN3_HEADER_ID_START + 458;
    public static final int CALL_VIEW_HANDLER_SET_EMERGENCY_NUMBER_NULL
            = GEN3_HEADER_ID_START + 459;
    public static final int PHONE_RECENT_WIDGET_ON_FULLSCREEN_MODE_CALL_DETAILS_PRESENTER_IS_NULL
            = GEN3_HEADER_ID_START + 460;
    public static final int PHONE_FAVORITE_WIDGET_ON_FULLSCREEN_MODE_CALL_DETAILS_PRESENTER_IS_NULL
            = GEN3_HEADER_ID_START + 461;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_RESUME_INIT_PENDING = GEN3_HEADER_ID_START + 462;


    public static final int RECENT_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID
            = GEN3_HEADER_ID_START + 463;
    public static final int DEVICE_SETTING_TUNE_KNOB_POSITION_RESET_TO_INVALID
            = GEN3_HEADER_ID_START + 464;
    public static final int DEVICE_LIST_TUNE_KNOB_POSITION_RESET_TO_INVALID
            = GEN3_HEADER_ID_START + 465;
    public static final int CDM_CALL_NOT_AVAILABLE_ON_TWO_PHONES
            = GEN3_HEADER_ID_START + 466;
    public static final int DSP_DEVICE_SETTINGS_VIEW_NULL
            = GEN3_HEADER_ID_START + 467;
    public static final int PHONE_INCOMING_CALL_TRANSFER_CHECK_ENTRY = GEN3_HEADER_ID_START + 468;

    public static final int CONTACT_INFO_EXIT_RECENT_LIST = GEN3_HEADER_ID_START + 469;
    public static final int FVC_ATLEAST_ONE_RECENT_VISIBLE = GEN3_HEADER_ID_START + 470;
    public static final int PBR_CLOSE_PUOO47 = GEN3_HEADER_ID_START + 471;
    public static final int PBR_INVOKE_CLOSE_PU0047 = GEN3_HEADER_ID_START + 472;
    public static final int PBR_NOT_INVOKE_CLOSE_PU0047 = GEN3_HEADER_ID_START + 473;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INIT_GET_ACTIVITY_CONTEXT_NULL =
            GEN3_HEADER_ID_START + 474;

    public static final int CLFWCS_GENERIC_CLICK_DATA_NULL
            = GEN3_HEADER_ID_START + 475;
    public static final int GENERIC_CLICK_HANDLER_CLK_IGNORED_FOR
            = GEN3_HEADER_ID_START + 476;
    public static final int GENERIC_CLICK_HANDLER_NULL
            = GEN3_HEADER_ID_START + 477;

    public static final int DSF_ON_DESTROYVIEW_DDP_NULL = GEN3_HEADER_ID_START + 479;
    public static final int DSF_ON_STOP_DDP_NULL = GEN3_HEADER_ID_START + 480;

    public static final int GET_DEFAULT_EARLY_APP_SERVICE_STARTED_STS = GEN3_HEADER_ID_START + 481;
    public static final int GET_EARLY_APP_SERVICE_STARTED_VPS = GEN3_HEADER_ID_START + 482;
    public static final int GEASFV_VPS_INSTANCE_IS_NULL = GEN3_HEADER_ID_START + 483;
    public static final int PHONE_HMI_MANAGER_DIRECT_VPS_REMOTE_EXCEPTION = GEN3_HEADER_ID_START + 484;
    public static final int GET_DEFAULT_EXTEND_SERVICE_BIND_STS = GEN3_HEADER_ID_START + 485;
    public static final int GET_DEFAULT_VPS_BIND_STS = GEN3_HEADER_ID_START + 486;
    public static final int GEASFV_EXT_SRV_MGR_IS_NULL = GEN3_HEADER_ID_START + 487;

    public static final int CVH_NOTIFY_EMERGENCY_NMBR_CHNGD = GEN3_HEADER_ID_START + 488;
    public static final int CVH_EMERGENCY_NMBR_NULL = GEN3_HEADER_ID_START + 489;
    public static final int STATUS_BAR_MGR_GACI_EXCEPTION = GEN3_HEADER_ID_START + 490;
    public static final int STATUS_BAR_MGR_EMERGENCY_NMBR_EMPTY = GEN3_HEADER_ID_START + 491;
    public static final int SCF_EMERGENCY_NMBR_OR_MCVH_NULL = GEN3_HEADER_ID_START + 492;

    public static final int CDF_EMERGENCY_NMBR_OR_MSCF_NULL = GEN3_HEADER_ID_START + 493;
    public static final int CDF_NENC_MCALL_DATA_LIST_NULL = GEN3_HEADER_ID_START + 494;
    public static final int KF_UKAC_CALL_COUNT = GEN3_HEADER_ID_START + 495;
    public static final int KF_EMERGENCY_NMBR_OR_MCVH_NULL = GEN3_HEADER_ID_START + 496;
    public static final int KF_NENC_MCALL_DATA_LIST_NULL = GEN3_HEADER_ID_START + 497;
    public static final int PH_PMA_REMOVE_BG_IMAGE = GEN3_HEADER_ID_START + 498;
    public static final int PF_MCALL_BACK_NULL = GEN3_HEADER_ID_START + 499;
    public static final int PF_MCALLBACK_NULL = GEN3_HEADER_ID_START + 500;
    public static final int SCF_GCI_MCALLBACK_NULL = GEN3_HEADER_ID_START + 501;
    public static final int SCF_OPUS_MCALL_BACK_NULL = GEN3_HEADER_ID_START + 502;
    public static final int PF_ON_DESTROY_LAST_MODULE_PAC_OR_MENU_SUP_NULL = GEN3_HEADER_ID_START + 503;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_DISMISS_LOADING = GEN3_HEADER_ID_START + 504;
    public static final int PHONE_HMI_IS_TEMP_DEVICE = GEN3_HEADER_ID_START + 505;

    public static final int PHONE_RECENT_WIDGET_FRAGMENT_NOTIF_RECENT_LIST_CHNGED
            = GEN3_HEADER_ID_START + 506;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_NOTIF_ZERO_LIST_CHNGED
            = GEN3_HEADER_ID_START + 507;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INIT_ONCREATE_PBAP_STATUS
            = GEN3_HEADER_ID_START + 508;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_GET_PBAP_STS_DEVICE_DATA_NULL
            = GEN3_HEADER_ID_START + 509;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_GET_PBAP_STS_DEVICE_DET_PRSTR_NULL
            = GEN3_HEADER_ID_START + 510;
    public static final int PHONE_RECENT_WIDGET_ON_RESUME_PBAP_STATUS
            = GEN3_HEADER_ID_START + 511;
    public static final int CDF_UAC_CALL_COUNT = GEN3_HEADER_ID_START + 512;
    public static final int CREATE_SHORTCUT_NOTIFY_CON_LST_CHGD_DEV_ID_COUNT = GEN3_HEADER_ID_START
            + 516;
    public static final int PHONE_BOOK_CONTACT_LIST_NULL = GEN3_HEADER_ID_START
            + 517;
    public static final int INCOMING_CALL_MODEL_DISPLAY_STATUS
            = GEN3_HEADER_ID_START + 518;
    public static final int INCOMING_CALL_HANDLER_DISPLAY_STATUS_SET
            = GEN3_HEADER_ID_START + 519;
    public static final int INCOMING_CALL_PRESENTER_DISPLAY_STATUS
            = GEN3_HEADER_ID_START + 520;
    public static final int DLF_ON_PHONE_SCREEN_HIDDEN_TRIGER
            = GEN3_HEADER_ID_START + 521;
    public static final int PH_PFP_ON_DESTROY_ON_PHONE_SCREEN_HIDDEN
            = GEN3_HEADER_ID_START + 522;
    public static final int PH_PFP_ON_RESUME_ON_PHONE_SCREEN_VISIBLE
            = GEN3_HEADER_ID_START + 523;
    public static final int PH_PFP_ON_START_ON_PHONE_SCREEN_VISIBLE
            = GEN3_HEADER_ID_START + 524;
    public static final int PH_PFP_ON_STOP_ON_PHONE_SCREEN_HIDDEN
            = GEN3_HEADER_ID_START + 525;
    public static final int PH_PF_LDT_ON_PHONE_SCREEN_HIDDEN
            = GEN3_HEADER_ID_START + 526;
    public static final int PF_CHECK_MODULE_SWITCH_PFP_ON_PHONE_SCREEN_VISIBLE
            = GEN3_HEADER_ID_START + 527;
    public static final int PF_CHECK_MODULE_SWITCH_PFP_ON_PHONE_SCREEN_HIDDEN
            = GEN3_HEADER_ID_START + 528;
    public static final int PH_PF_ON_NFY_TP_ACT_CH_ON_PHONE_SCREEN_HIDDEN
            = GEN3_HEADER_ID_START + 529;
    public static final int PSM_GET_PAIRING_POPUP_SHOW_STATUS = GEN3_HEADER_ID_START + 530;
    public static final int PSM_GET_PAIRING_POPUP_OBJ_NULL = GEN3_HEADER_ID_START + 531;
    public static final int DDP_GPPSS_MCONTEXT_NULL = GEN3_HEADER_ID_START + 532;
    public static final int PHONE_DEVICE_LIST_FRAGMENT_BACK_PRESS_PAIRING_POPUP_SHOWN = GEN3_HEADER_ID_START + 533;
    public static final int PH_SBM_IS_USER_IN_PHONE_MODULE
            = GEN3_HEADER_ID_START + 534;
    public static final int PH_DDM_SET_INQUIRY_DIALOG_SHOWN_STATUS = GEN3_HEADER_ID_START + 535;
    public static final int PH_DDM_GET_INQUIRY_DIALOG_SHOWN_STATUS = GEN3_HEADER_ID_START + 536;
    public static final int DDP_GPPSS_DIALOG_SHOW_STATUS = GEN3_HEADER_ID_START + 537;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_STOP_ENTRY = GEN3_HEADER_ID_START + 538;
    public static final int CONTACT_INFO_SET_ACTIVITY_RESULT_CALLED
            = GEN3_HEADER_ID_START + 539;
    public static final int CONTACT_INFO_SET_ACTIVITY_RESULT_NULL
            = GEN3_HEADER_ID_START + 540;
    public static final int HOME_SUPPORT_CONTEXT_NULL = GEN3_HEADER_ID_START + 541;
    public static final int PMBS_HOME_SUPPORT_NULL = GEN3_HEADER_ID_START + 542;
    public static final int PHONE_FAV_GET_ACTIVITY_NULL = GEN3_HEADER_ID_START + 543;
    public static final int PHONE_RECENT_GET_ACTIVITY_NULL = GEN3_HEADER_ID_START + 544;
    public static final int PHONE_FAV_WIDGET_NOT_INITIALIZED = GEN3_HEADER_ID_START + 545;
    public static final int PHONE_RECENT_WIDGET_NOT_INITIALIZED = GEN3_HEADER_ID_START + 546;

    public static final int CONTACT_INFO_RECENT_FAVORITE_DATA_NUMBER = GEN3_HEADER_ID_START + 547;
    public static final int PFH_DEVICE_VEHICLE_MODEL = GEN3_HEADER_ID_START + 548;
    public static final int PSI_GVV_MPHN_SRVC_NULL = GEN3_HEADER_ID_START + 549;
    public static final int DDM_GVV_VEHICLE_MODEL = GEN3_HEADER_ID_START + 550;
    public static final int DDM_GVV_PHONESERVICEINTERFACE_NULL = GEN3_HEADER_ID_START + 551;

    public static final int CREATE_SHORTCUT_ACTIVITY_NOTIFY_CONTACTS_LIST_CHANGED_INITIATED
            = GEN3_HEADER_ID_START + 552;
    public static final int CREATE_SHORTCUT_ACTIVITY_DEVICE_ID_NULL
            = GEN3_HEADER_ID_START + 553;
    public static final int CONTACT_LIST_FRAG_ARGUMENTS_NULL
            = GEN3_HEADER_ID_START + 554;

    public static final int RLF_NOT_ACTIVE = GEN3_HEADER_ID_START + 555;
    public static final int SC_ACTION_CONTEXT_NULL = GEN3_HEADER_ID_START + 556;

    public static final int PHONE_CDM_UPDATE_INCOMING_CALL
            = GEN3_HEADER_ID_START + 557;
    public static final int PHONE_CDM_UPDATE_INCOMING_CALL_NOT_IN_LIST
            = GEN3_HEADER_ID_START + 558;
    public static final int PHONE_CDM_FILTERED_CALL_LIST
            = GEN3_HEADER_ID_START + 559;
    public static final int PHONE_CDM_UPDATE_INCOMING_CALL_SET_SIZE
            = GEN3_HEADER_ID_START + 560;
    public static final int PHONE_CDM_UPDATE_INCOMING_CALL_CALLDATALIST_NULL
            = GEN3_HEADER_ID_START + 561;
    public static final int PHONE_CDM_UPDATE_INCOMING_CALL_NOT_IN_ANY_LIST
            = GEN3_HEADER_ID_START + 562;
    public static final int STATUS_BAR_SIRI_DEVICE_ID = GEN3_HEADER_ID_START + 563;
    public static final int PHONE_HMI_STATUS_BAR_DEVICE_DATA = GEN3_HEADER_ID_START + 564;
    public static final int PU0047_SHOWPOPUP_REQUESTED = GEN3_HEADER_ID_START + 565;
    public static final int PU0047_MCONTEXT_NULL = GEN3_HEADER_ID_START + 566;
    public static final int PU0047_POPUP_ONSTATECHANGED = GEN3_HEADER_ID_START + 567;
    public static final int UPDATE_NORMAL_VIEW = GEN3_HEADER_ID_START + 568;
    public static final int UPDATE_NORMAL_VIEW_CONTACT = GEN3_HEADER_ID_START + 569;
    public static final int UPDATE_FAVORITE_STATUS = GEN3_HEADER_ID_START + 570;
    public static final int PF_DEVICE_DATA = GEN3_HEADER_ID_START + 571;
    public static final int CDM_IESC_ALL_CALL_LIST_NULL = GEN3_HEADER_ID_START + 572;
    public static final int MCWF_CALL_VIEW_HANDLER_NULL = GEN3_HEADER_ID_START + 573;
    public static final int PF_IHS_CONTEXT_NULL = GEN3_HEADER_ID_START + 574;
    public static final int ICM_CLOSE_INCOMING_CALL_DATA_INSTANCE_NULL = GEN3_HEADER_ID_START + 575;
    public static final int ICM_GET_TRANSFER_CALL_DATA_CALL_LIST_NULL = GEN3_HEADER_ID_START + 576;

    public static final int CVH_CDU_DEVICE_LIST_SIZE = GEN3_HEADER_ID_START + 577;
    public static final int FVC_GET_INSTANCE_NEW_INSTANCE_CREATED = GEN3_HEADER_ID_START + 578;
    public static final int PH_MAIN_ACTIVITY_ON_SAVE_INSTANCE_STATE = GEN3_HEADER_ID_START + 579;
    public static final int PF_CI_INTENT_FROM_UNKNOWN_MODULE = GEN3_HEADER_ID_START + 580;
    public static final int RF_HM_UNHANDLED_TYPE = GEN3_HEADER_ID_START + 581;
    public static final int DDPUH_SP_MPOPUP_PRESENTER_NULL = GEN3_HEADER_ID_START + 582;
    public static final int PH_SBM_CALL_DURATION_CHANGED_CALL_STATUS_NOT_FETCHED = GEN3_HEADER_ID_START + 583;
    public static final int PH_SBM_CALL_DURATION_CHANGED_STATUS_CALL_DATA_NULL = GEN3_HEADER_ID_START + 584;
    public static final int RECENT_UNAVAILABLE_FRAGMENT_CONTEXT_NULL = GEN3_HEADER_ID_START + 585;
    public static final int IS_LOADING_VIEW_SHOWN_NULL = GEN3_HEADER_ID_START + 586;
    public static final int IS_FRAMELAYOUT_LOADING_NULL = GEN3_HEADER_ID_START + 587;
    public static final int IS_FRAMELAYOUT_CONTENT_NULL = GEN3_HEADER_ID_START + 588;

    public static final int PHONE_BOOK_FRAGMENT_TAC_PACKAGE_NAME =
            GEN3_HEADER_ID_START + 589;
    public static final int PHONE_BOOK_FRAGMENT_FOR_VARIENT_TAC_PACKAGE_NAME =
            GEN3_HEADER_ID_START + 590;
    public static final int CONTACT_LIST_FRAGMENT_TAC_PACKAGE_NAME =
            GEN3_HEADER_ID_START + 591;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_TAC_PACKAGE_NAME =
            GEN3_HEADER_ID_START + 592;
    public static final int CONTACT_LIST_FRAGMENT_CAMERA_OPENED_STATUS =
            GEN3_HEADER_ID_START + 593;
    public static final int CONTACT_LIST_FRAGMENT_WITH_CONSTANT_SEARCH_CAMERA_OPENED_STATUS =
            GEN3_HEADER_ID_START + 594;
    public static final int PHONE_BOOK_FRAGMENT_CAMERA_OPENED_STATUS =
            GEN3_HEADER_ID_START + 595;
    public static final int PHONE_BOOK_FRAGMENT_FOR_VARIENT_CAMERA_OPENED_STATUS =
            GEN3_HEADER_ID_START + 596;
    public static final int CLFWCS_PACKAGE_NAME_NULL = GEN3_HEADER_ID_START + 597;
    public static final int CLF_PACKAGE_NAME_NULL = GEN3_HEADER_ID_START + 598;
    public static final int PBF_PACKAGE_NAME_NULL = GEN3_HEADER_ID_START + 599;
    public static final int PBFV_PACKAGE_NAME_NULL = GEN3_HEADER_ID_START + 600;
    public static final int PB_CAMERA_OPENED_STATUS = GEN3_HEADER_ID_START + 601;
    public static final int CLF_FM_NULL = GEN3_HEADER_ID_START + 602;
    public static final int CLWCS_TUNE_KNOB_SCROLL_ADAPTOR_NULL = GEN3_HEADER_ID_START + 603;
    public static final int CLICK_NOT_REGISTERED_NULL = GEN3_HEADER_ID_START + 604;
    public static final int NCM_ON_ROOT_VIEW_UPDATE_ENTRY = GEN3_HEADER_ID_START + 605;
    public static final int PHONE_NCM_VALID_CONTEXT = GEN3_HEADER_ID_START + 606;
    public static final int PHONE_NCM_INVALID_CONTEXT = GEN3_HEADER_ID_START + 607;
    public static final int NCM_UPDATE_NOTIFICATION_ON_CONFIG_CHANGE = GEN3_HEADER_ID_START + 608;
    public static final int PHONE_HMI_BROADCAST_CONFIG_CHANGES_NOTIFI_MGR_NULL = GEN3_HEADER_ID_START + 609;
    public static final int PHONE_HMI_NCM_UNOCC_NOTIFICATION_ARRAYLIST_SIZE = GEN3_HEADER_ID_START + 610;
    public static final int DSEL_NOTIFY_GLOBAL_DND_ON_PER_DEVICE = GEN3_HEADER_ID_START + 611;
    public static final int CONTACT_ITEM_ENABLED_STATUS = GEN3_HEADER_ID_START + 612;
    public static final int CONTACT_ITEM_ENTRY_TYPE = GEN3_HEADER_ID_START + 613;
    public static final int RECENT_LIST_FRAGMENT_SCROLL_RIGHT_POSITION = GEN3_HEADER_ID_START + 614;
    public static final int PH_MAIN_ACTIVITY_UNREGISTER_FW_CRASH_RECEIVER = GEN3_HEADER_ID_START + 615;
    public static final int PH_MAIN_ACTIVITY_REGISTER_FW_CRASH_RECEIVER = GEN3_HEADER_ID_START + 616;
    public static final int PSM_FW_CRASH_RECEIVER_INTENT = GEN3_HEADER_ID_START + 617;
    public static final int PSM_FW_CRASH_INTENT_NULL = GEN3_HEADER_ID_START + 618;
    public static final int PMA_FW_CRASH_POPUP_SERVICE_PRESENTER_NULL = GEN3_HEADER_ID_START + 619;
    public static final int PSM_REGISTER_FW_CRASH_RECEIVER = GEN3_HEADER_ID_START + 620;
    public static final int PSM_UNREGISTER_FW_CRASH_RECEIVER = GEN3_HEADER_ID_START + 621;
    public static final int DDF_BACKBUTTON_INTENT = GEN3_HEADER_ID_START + 622;
    public static final int DLF_BACKBUTTON_INTENT = GEN3_HEADER_ID_START + 623;
    public static final int CALL_VIEW_HANDLER_RUN_AUDIO_STATE = GEN3_HEADER_ID_START + 624;

    //Gen4 Log Ids
    public static final int PFP_PROJECTION_ACTIVE = GEN4_HEADER_ID_START + 1;
    public static final int PMS_MENUBAR_READY = GEN4_HEADER_ID_START + 2;
    public static final int PFP_PROJECTION_NOT_ACTIVE = GEN4_HEADER_ID_START + 3;
    public static final int PFP_SET_APP_HIGHLIGHT = GEN4_HEADER_ID_START + 4;
    public static final int PFP_IS_APP_MENU_HIGHLIGHTED = GEN4_HEADER_ID_START + 5;
    public static final int PDM_SET_LAST_ACTIVE_PROJECTION_SCREEN = GEN4_HEADER_ID_START + 6;
    public static final int PDM_GET_LAST_ACTIVE_PROJECTION_SCREEN = GEN4_HEADER_ID_START + 7;

    public static final int PFP_IS_FAKE_HIGHLIGHT_SET = GEN4_HEADER_ID_START + 8;
    public static final int PFP_SET_FAKE_HIGHLIGHT_FLAG = GEN4_HEADER_ID_START + 9;
    public static final int PFP_PACKAGE_NAME = GEN4_HEADER_ID_START + 10;
    public static final int PFP_STORE_LAST_MODULE = GEN4_HEADER_ID_START + 11;
    public static final int PFP_NOT_STORE_LAST_MODULE = GEN4_HEADER_ID_START + 12;
    public static final int PFP_SET_MENU_BAR_HIGHLIGHT_PACKAGE = GEN4_HEADER_ID_START + 13;
    public static final int PFP_GET_MENU_BAR_HIGHLIGHT_PACKAGE = GEN4_HEADER_ID_START + 14;


    public static final int PFP_REMOVE_HIGHLIGHT = GEN4_HEADER_ID_START + 15;
    public static final int PF_MODULE_SWITCH_NOT_TRUE = GEN4_HEADER_ID_START + 16;
    public static final int PHONE_HMI_BROADCAST_DDP_NULL = GEN4_HEADER_ID_START + 17;
    public static final int DDM_IS_ANY_AA_CP_ACTIVE = GEN4_HEADER_ID_START + 18;
    public static final int PHONE_MENUBAR_NULL = GEN4_HEADER_ID_START + 19;
    public static final int PHONE_MENUBAR_CONTEXT_NULL = GEN4_HEADER_ID_START + 20;
    public static final int PHONE_DEVICE_LIST_ADAPTER_SET_DEVICE_STATUS = GEN4_HEADER_ID_START + 21;
    public static final int PHONE_DLA_IS_CONNECTING_NEED_TO_SHOW = GEN4_HEADER_ID_START + 22;
    public static final int PHONE_DLA_SET_DEVICE_STATUS_CONDITION_FAILED = GEN4_HEADER_ID_START + 23;
    public static final int PHONE_DEVICE_LIST_ADAPTER_SET_DEVICE_STATUS_CONDITION_FAILED = GEN4_HEADER_ID_START + 24;
    public static final int PROJECTION_DETAILS_MODEL_IS_AA_AUTO_CONNECT = GEN4_HEADER_ID_START + 25;

    public static final int PHONE_FRAG_PRESENTER_SET_DM_ACTIVE_STATUS = GEN4_HEADER_ID_START + 26;
    public static final int PHONE_FRAGMENT_DM_SCREEN_ACTIVE = GEN4_HEADER_ID_START + 27;

    public static final int LOAD_CONTACT_NUMBER_LIST = GEN4_HEADER_ID_START + 28;
    public static final int PF_OAPC_GETL_END_TIMER_STATUS = GEN4_HEADER_ID_START + 29;
    public static final int PRWF_TEXTVIEW_INSTANCE_NULL = GEN4_HEADER_ID_START + 30;
    public static final int PFWF_TEXTVIEW_INSTANCE_NULL = GEN4_HEADER_ID_START + 31;
    public static final int PHONE_FRAGMENT_FAKE_HIGHLIGHT_SET = GEN4_HEADER_ID_START + 32;
    public static final int PBM_RPT_SWITCH_PHN_TAB_LSTNR_NULL = GEN4_HEADER_ID_START + 33;
    public static final int CDM_RCT_CALL_COUNT = GEN4_HEADER_ID_START + 34;
    public static final int CDM_RCT_RESET_PHONE_TAB_INVOKED = GEN4_HEADER_ID_START + 35;
    public static final int PBM_RESET_PHONE_TAB_ENTRY = GEN4_HEADER_ID_START + 36;
    public static final int PFP_RESET_PHONE_TAB_ENTRY = GEN4_HEADER_ID_START + 37;
    public static final int CALL_VIEW_HANDLER_UPDATE_CALL_ENDED_INFO_PREVIOUS_CALLSTATE
            = GEN4_HEADER_ID_START + 38;
    public static final int CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_MTXTACTIVECALLCONTACTNAME_NULL
            = GEN4_HEADER_ID_START + 39;
    public static final int CS_HEADER_CLICK_SHORCUT_CASE = GEN4_HEADER_ID_START + 40;
    public static final int PHONE_BOOK_BASE_FRAGMENT_CONTACT_INFO_FRAGMENT_NULL
            = GEN4_HEADER_ID_START + 41;
    public static final int RECENT_BASE_FRAGMENT_CONTACT_INFO_FRAGMENT_NULL
            = GEN4_HEADER_ID_START + 42;
    public static final int DLF_INVALIDATE_SCROLL_HIGHLIGHT = GEN4_HEADER_ID_START + 43;
    public static final int PHONE_FRAGMENT_TYPE_2_DEVICE = GEN4_HEADER_ID_START + 44;
    public static final int PHONE_FRAGMENT_MAX_PAIR_STATUS_FALSE = GEN4_HEADER_ID_START + 45;
    public static final int PHONE_FRAGMENT_NOT_TYPE_2_DEVICE = GEN4_HEADER_ID_START + 46;
    public static final int DLA_ON_CLICK_PAIRED_DEVICE_ITEM_DEVICE_IS_TEMP_DEVICE = GEN4_HEADER_ID_START + 47;
    public static final int DLA_IS_SETTINGS_CLICKABLE = GEN4_HEADER_ID_START + 48;
    public static final int CVH_UPDATE_CALL_ENDED_INFO_CALL_DATA_VALUE_NULL = GEN4_HEADER_ID_START + 49;
    public static final int PHONE_HMI_IS_DEVICE_SUPPORT_PROJECTION
            = GEN4_HEADER_ID_START + 50;
    public static final int NO_PROJECTION_DEVICES_YES_CLICK
            = GEN4_HEADER_ID_START + 51;
    public static final int PH_PHONE_MAIN_ACTIVITY_ON_CREATE
            = GEN4_HEADER_ID_START + 52;
    public static final int CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_NEW_CONNECT_DEVICE_ID = GEN4_HEADER_ID_START + 53;
    public static final int CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_NOT_IS_WIRED = GEN4_HEADER_ID_START + 54;
    public static final int CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_BUNDLE_NULL = GEN4_HEADER_ID_START + 55;
    public static final int CLOSE_MAX_PAIRED_POPUP_USB_HANDLER_ID_NOT_SAME = GEN4_HEADER_ID_START + 56;
    public static final int SM_IS_IN_EDIT_MODE = GEN4_HEADER_ID_START + 57;
    public static final int SM_DD_STATE = GEN4_HEADER_ID_START + 58;
    public static final int PHONE_BROADCAST_RECEIVER_SHORTCUTS_IDS_TO_UPDATE = GEN4_HEADER_ID_START + 59;
    public static final int PHONE_BROADCAST_RECEIVER_UPDATE_SHORTCUTS_NULL = GEN4_HEADER_ID_START + 60;
    public static final int PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_RESUME
            = GEN4_HEADER_ID_START + 61;
    public static final int PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_START
            = GEN4_HEADER_ID_START + 62;
    public static final int PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_STOP
            = GEN4_HEADER_ID_START + 63;
    public static final int PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_ATTACH
            = GEN4_HEADER_ID_START + 64;
    public static final int PHONE_RECENT_WIDGET_LIFE_CYCLE_WIDGET_ON_DE_ATTACH
            = GEN4_HEADER_ID_START + 65;
    public static final int PHONE_RECENT_WIDGET_UPDATE_UI_VISIBLE
            = GEN4_HEADER_ID_START + 66;
    public static final int PHONE_RECENT_WIDGET_UPDATE_UI_NOT_VISIBLE
            = GEN4_HEADER_ID_START + 67;
    public static final int PHONE_RECENT_WIDGET_SHOW_LOADING_FRAME_LAYOUT_CONTENT_NULL
            = GEN4_HEADER_ID_START + 68;
    public static final int PHONE_RECENT_WIDGET_SHOW_LOADING_FRAME_LAYOUT_LOADING_NULL
            = GEN4_HEADER_ID_START + 69;
    public static final int PHONE_RECENT_WIDGET_DISMISS_LOADING_VISIBLE
            = GEN4_HEADER_ID_START + 70;
    public static final int PHONE_FAVORITE_WIDGET_DISMISS_LOADING_VISIBLE
            = GEN4_HEADER_ID_START + 71;
    public static final int PHONE_RECENT_WIDGET_DISMISS_LOADING_NOT_VISIBLE
            = GEN4_HEADER_ID_START + 72;
    public static final int PHONE_FAVORITE_WIDGET_DISMISS_LOADING_NOT_VISIBLE
            = GEN4_HEADER_ID_START + 73;
    public static final int PHONE_RECENT_WIDGET_IS_LOADING_SHOWN
            = GEN4_HEADER_ID_START + 74;
    public static final int PHONE_FAVORITE_WIDGET_UPDATE_UI_NOT_VISIBLE
            = GEN4_HEADER_ID_START + 75;
    public static final int PHONE_FAVORITE_WIDGET_UPDATE_UI_VISIBLE
            = GEN4_HEADER_ID_START + 76;
    public static final int PHONE_FAVORITE_WIDGET_FRAME_LAYOUT_LOADING_NULL
            = GEN4_HEADER_ID_START + 77;
    public static final int PHONE_FAVORITE_WIDGET_FRAME_LAYOUT_CONTENT_NULL
            = GEN4_HEADER_ID_START + 78;
    public static final int PHONE_RECENT_WIDGET_FRAME_LAYOUT_CONTENT_NULL
            = GEN4_HEADER_ID_START + 79;
    public static final int PHONE_RECENT_WIDGET_FRAME_LAYOUT_LOADING_NULL
            = GEN4_HEADER_ID_START + 80;
    public static final int PROJECTION_DETAILS_MODEL_IS_CP_AUTO_CONNECT = GEN4_HEADER_ID_START + 81;

    public static final int CALL_LIST_FRAGMENT_ON_SCROLL_DONE_SCROLL_NOT_PERFORMED
            = GEN4_HEADER_ID_START + 82;
    public static final int CONTACT_LIST_FRAGMENT_VISIBLE_STATUS
            = GEN4_HEADER_ID_START + 83;
    public static final int RECENT_FRAGMENT_SCREEN_PBAP_ACTIVE
            = GEN4_HEADER_ID_START + 84;
    public static final int RECENT_FRAGMENT_SCREEN_PBAP_CREATING
            = GEN4_HEADER_ID_START + 85;
    public static final int PHONEBOOK_FRAGMENT_SCREEN_PBAP_CREATING
            = GEN4_HEADER_ID_START + 86;
    public static final int PHONEBOOK_FRAGMENT_SCREEN_PBAP_ACTIVE
            = GEN4_HEADER_ID_START + 87;
    public static final int PHONEBOOK_FRAGMENT_VARIANT_SCREEN_PBAP_CREATING
            = GEN4_HEADER_ID_START + 88;
    public static final int PHONEBOOK_FRAGMENT_VARIANT_SCREEN_PBAP_ACTIVE
            = GEN4_HEADER_ID_START + 89;
    public static final int CLF_UPDATE_SCREEN_HANDLER = GEN4_HEADER_ID_START + 90;
    public static final int CONTACTS_NOTIFIED_DATA_CHANGE = GEN4_HEADER_ID_START + 91;
    public static final int PHONEBOOK_UPDATE_SCREEN_IN_HANDLER = GEN4_HEADER_ID_START + 92;
    public static final int PHONEBOOK_CONTACTS_NOTIFIED_DATA_CHANGE = GEN4_HEADER_ID_START + 93;
    public static final int PB_UPDATE_SCREEN_IN_HANDLER = GEN4_HEADER_ID_START + 94;
    public static final int PB_CONTACTS_NOTIFIED_DATA_CHANGE = GEN4_HEADER_ID_START + 95;
    public static final int FAV_CONTACTS_NOTIFIED_DATA_CHANGE = GEN4_HEADER_ID_START + 96;
    public static final int DEVICE_DETAILS_MODEL_PROFILE_MAP_NULL = GEN4_HEADER_ID_START + 97;
    public static final int DEVICE_DETAILS_MODEL_PAIRED_DEVICES_LIST_MAP_NULL = GEN4_HEADER_ID_START + 98;
    public static final int DSEH_UDOPCSC_PAIRED_DEVICES_LISTMAP_NULL = GEN4_HEADER_ID_START + 99;
    public static final int DSEH_UDOPCSC_UPDT_DATA_ON_PRFL_STTS_CHNG_NULL = GEN4_HEADER_ID_START + 100;
    public static final int DSEH_UTSC_UPDT_TRNFR_STTS_CHNG_HASHMAP_NULL = GEN4_HEADER_ID_START + 101;
    public static final int DSEH_UDS_UPDT_DWNLD_STATE_HASHMAP_NULL = GEN4_HEADER_ID_START + 102;
    public static final int PSEH_UDOCSC_CALL_DATA_LIST_NULL = GEN4_HEADER_ID_START + 103;
    public static final int PSEH_UDOCSC_HASH_MAP_NULL = GEN4_HEADER_ID_START + 104;
    public static final int PSEH_RECTOCSC_HASH_MAP_NULL = GEN4_HEADER_ID_START + 105;
    public static final int STPPH_SPFUD_BUNDLE_OR_SRECEIPT_INSTANCE_MAP_NULL = GEN4_HEADER_ID_START + 106;
    public static final int STPPH_HCY_BUNDLE_OR_SRECEIPT_INSTANCE_MAP_NULL = GEN4_HEADER_ID_START + 107;
    public static final int CARPLAY_RECNT_WDGT_ADPTR_ON_BINDVIEWHLDR_INVALID_RCNT_CNTCT_NUM_DTLS
            = GEN4_HEADER_ID_START + 108;
    public static final int DEVICE_DETAILS_MODEL_CNCTED_DEVICE_LST_IS_NULL_OR_EMPTY = GEN4_HEADER_ID_START + 109;
    public static final int INCOMING_CALL_MDL_CALLSTATUS_CHNGD_CALL_DATA_FOR_TRNFRD_CLEARED
            = GEN4_HEADER_ID_START + 110;
    public static final int KF_DEVICEID_IS_NULL_OR_MCALL_DATALIST_IS_NULL = GEN4_HEADER_ID_START + 111;
    public static final int RECNT_LIST_ADPTR_INVALD_RCNT_CNTCT_NUM_DETAILS = GEN4_HEADER_ID_START + 112;
    public static final int INCOMING_CALL_MODEL_CALL_STATUS_CHANGED_CALL_DATA_FOR_TRNFRD_CLEARED
            = GEN4_HEADER_ID_START + 113;
    public static final int RECENT_WIDGET_ADAPTER_INVALID_RECENT_CONTACT_NUM_DETAILS = GEN4_HEADER_ID_START + 114;
    public static final int EXIT_PHONE_BOOK_INFO_PARAMS = GEN4_HEADER_ID_START + 115;
    public static final int EXIT_PHONE_BOOK_RECENTS_PARAMS = GEN4_HEADER_ID_START + 116;
    public static final int EXIT_PHONE_BOOK_FAVORITE_PARAMS = GEN4_HEADER_ID_START + 117;
    public static final int PA_REMOVE_WIDGET_SIZE_JSON = GEN4_HEADER_ID_START + 118;
    public static final int PA_CREATE_WIDGET_SIZE_JSON = GEN4_HEADER_ID_START + 119;
    public static final int DSI_IS_ANY_PRJCTN_DEVICE_ACTIVE = GEN4_HEADER_ID_START + 120;
    public static final int DSI_ON_SRVC_DSCNTCD_DEVICESI_TRY_TO_REBIND = GEN4_HEADER_ID_START + 121;
    public static final int PERSONAL_ACC_SERVICE_INTERFACE_BIND_RESULT = GEN4_HEADER_ID_START + 122;
    public static final int DDM_DISPLAY_FORCE_DISCONNECT_DEVICE_ID_CONFIRMED = GEN4_HEADER_ID_START + 123;
    public static final int DDM_DISPLAY_DEVICE_FORCE_DISCONNECT_NOT_CONFIRMED = GEN4_HEADER_ID_START + 124;
    public static final int DDM_UPDATE_CONNECTED_DEVICES_CNCTN_STATUS = GEN4_HEADER_ID_START + 125;
    public static final int DDM_BT_DEVICE_CAP_CHANGE_INVALID_DEVICE_CAPABILITY = GEN4_HEADER_ID_START + 126;
    public static final int DSM_DEVICE_DATA_IS_DIFRNT = GEN4_HEADER_ID_START + 127;
    public static final int INCOMING_CALL_MODEL_OTHER_CALL_AVAILABLE_STATUS = GEN4_HEADER_ID_START + 128;
    public static final int PU0047PH_HANDLE_CLICK_NO_AUDIO_STATE = GEN4_HEADER_ID_START + 129;
    public static final int PHONE_BROADCAST_RECEIVER_CL_PU0047_ELSE = GEN4_HEADER_ID_START + 130;
    public static final int PHONE_MENUBAR_SUPPORT_IMS_MENUBAR_SUPPORT_INIT = GEN4_HEADER_ID_START + 131;
    public static final int PHONE_MENUBAR_IMS_APPLICATION_SUPPORT_INIT = GEN4_HEADER_ID_START + 132;
    public static final int PDP_CAR_LIFE_ON_FINISH_STATUS = GEN4_HEADER_ID_START + 133;
    public static final int CDF_LOAD_SCRN_CALL_DETALS_FRAGMENT_NOT_ADDED = GEN4_HEADER_ID_START + 134;
    public static final int DLF_BACK_BTN_CLICK_PKGE_NAME = GEN4_HEADER_ID_START + 135;
    public static final int DLF_DEVICE_LIST_FRAGMENT_NOT_ACTIVE = GEN4_HEADER_ID_START + 136;
    public static final int DLF_ON_CHECKED_CHANGED_VALUE_OF_DND = GEN4_HEADER_ID_START + 137;
    public static final int DLF_ONBT_DEVICE_CAPABILITIES_CHANGED = GEN4_HEADER_ID_START + 138;
    public static final int DSF_TRIGERD_AFTR_RESUM_HANDLR_TIMEOUT = GEN4_HEADER_ID_START + 139;
    public static final int KCP_FRAGMNT_TWO_BTN_VISIBLE = GEN4_HEADER_ID_START + 140;
    public static final int DDM_REPLACE_CNTD_DEVICE_ID_CONFIRMED = GEN4_HEADER_ID_START + 141;
    public static final int DDM_REPLACE_CNTD_DEVICE_NOT_CONFIRMED = GEN4_HEADER_ID_START + 142;
    public static final int UPDATE_WIDGET_DATA_SHORTCT_NAME = GEN4_HEADER_ID_START + 143;
    public static final int ENABLE_DISABLE_SHORTCUT_DATA_NAME = GEN4_HEADER_ID_START + 144;
    public static final int PH_CNTCT_LIST_ADAPTER_UPDT_FAV_VIEW = GEN4_HEADER_ID_START + 145;

    public static final int PH_CVH_UPDATECALL_SCREEN_CALL_PERSNL_DATA = GEN4_HEADER_ID_START + 146;
    public static final int MULTI_CALL_WDGT_FRAGMNT_UPDT_CALL_SCREEN_PERSNL_DATA = GEN4_HEADER_ID_START + 147;
    public static final int PH_SBM_CSC_NEW_CALL_DATA_NAME_AND_NUM = GEN4_HEADER_ID_START + 148;
    public static final int PHONE_SERVICE_INTERFACE_TERMINATE_CALL_DATA = GEN4_HEADER_ID_START + 149;
    public static final int PHONE_SERVICE_INTERFACE_GET_CONTACTDATA_ON_NUMBER = GEN4_HEADER_ID_START + 150;
    public static final int PH_INCMING_CALL_ACCEPT_CHECK_NAME_AND_NUM = GEN4_HEADER_ID_START + 151;

    public static final int PS_INTERFACE_UNHOLD_CALL_NUMBER_CAR_PLAY_CALL_ID = GEN4_HEADER_ID_START + 152;

    public static final int PH_PU_LOG_PRVT_DATA_LOG_NOT_FOUND = GEN4_HEADER_ID_START + 153;
    public static final int PHONE_SERVICE_INTERFACE_TERMINATE_CALL_NUMBER_AND_ID = GEN4_HEADER_ID_START + 154;
    public static final int IS_PRODUCT_ENABLED = GEN4_HEADER_ID_START + 155;
    public static final int FAVORITE_CONTACT_LIST_SIZE = GEN4_HEADER_ID_START + 156;
    public static final int PHONE_BOOK_SEARCH_DEVICE_ID = GEN4_HEADER_ID_START + 157;
    public static final int SHORTCUT_RESTORATION_IS_ENABLE = GEN4_HEADER_ID_START + 158;
    public static final int CONTACT_INFO_FRAG_SET_FAV_STATUS_TRUE = GEN4_HEADER_ID_START + 159;
    public static final int EMERGENCY_ITEM_CLICKED = GEN4_HEADER_ID_START + 160;
    public static final int PH_VIEWS_NOT_INITIALIZED = GEN4_HEADER_ID_START + 161;
    public static final int PH_DBIMC_VIEWS_NOT_INITIALIZED = GEN4_HEADER_ID_START + 162;
    public static final int PH_DBISC_VIEWS_NOT_INITIALIZED = GEN4_HEADER_ID_START + 163;
    public static final int PH_DBGO_VIEWS_NOT_INITIALIZED = GEN4_HEADER_ID_START + 164;
    public static final int PH_RBGO_VIEWS_NOT_INITIALIZED = GEN4_HEADER_ID_START + 165;
    public static final int PHONE_HMI_NCM_DELETE_NOTIFICATION_NOTIFICATION_ID = GEN4_HEADER_ID_START + 166;
    public static final int PHONE_HMI_NCM_DELETE_NOTIFICATION_NOTIFICATION_LIST_NULL = GEN4_HEADER_ID_START + 167;
    public static final int PHONE_HMI_NCM_DELETE_NOTIFICATION_DELETED_NOTIFICATION = GEN4_HEADER_ID_START + 168;
    public static final int PHONE_HMI_NCM_NDR_ON_RECEIVE_NOTIFICATION_ID = GEN4_HEADER_ID_START + 169;
    public static final int PHONE_HMI_NCM_NDR_ON_RECEIVE_EXTRAS_NULL = GEN4_HEADER_ID_START + 170;
    public static final int PMBS_IS_ANY_PROJ_ONGOING_OR_ACTIVE = GEN4_HEADER_ID_START + 171;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_HEADER_TEXTVIEW = GEN4_HEADER_ID_START + 172;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_MTEXTVIEWWIDGETHEADER_NULL = GEN4_HEADER_ID_START + 173;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_HEADER_TEXTVIEW = GEN4_HEADER_ID_START + 174;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_MTEXTVIEWWIDGETHEADER_NULL = GEN4_HEADER_ID_START + 175;
    public static final int PHONE_RECENT_WIDGET_ACTIVITY_NULL = GEN4_HEADER_ID_START + 176;
    public static final int PHONE_FAV_WIDGET_ACTIVITY_NULL = GEN4_HEADER_ID_START + 177;
    public static final int SBM_STATUS_BAR_SUPPORT_NULL = GEN4_HEADER_ID_START + 178;
    public static final int SBM_STATUS_BAR_ECALL_STATUS = GEN4_HEADER_ID_START + 179;
    public static final int SBM_TBM_STATUS_CHANGED_ECALL_STATUS = GEN4_HEADER_ID_START + 180;
    public static final int DEVICE_DISCOVERY_POPUP_IS_SHOWING = GEN4_HEADER_ID_START + 181;
    public static final int DEVICE_DISCOVERY_POPUP_LOG = GEN4_HEADER_ID_START + 182;
    public static final int PH_PF_START_DISCOVERY_MODE_SHOW_DEVICE_DISCOVERY_POPUP = GEN4_HEADER_ID_START + 183;
    public static final int SHOW_DEVICE_DISCOVERY_POPUP = GEN4_HEADER_ID_START + 184;
    public static final int DEVICE_DISCOVERY_POPUP_NOT_SHOWING = GEN4_HEADER_ID_START + 185;
    public static final int DND_SETTINGS_LIST_CHECKBOX_NOT_PRESSED = GEN4_HEADER_ID_START + 186;
    public static final int DDM_SET_ADD_DEVICE_BUTTON_STATE = GEN4_HEADER_ID_START + 187;
    public static final int DLF_ADD_DEVICE_BUTTON_STATE = GEN4_HEADER_ID_START + 188;
    public static final int DLF_CREATE_ADD_DEVICE_BUTTON_STATE = GEN4_HEADER_ID_START + 189;
    public static final int PSM_DEFAULT_KEY_CLICK_AUDIO_MGR_NULL = GEN4_HEADER_ID_START + 190;
    public static final int PSM_SHORTCUT_DEVICE_NOT_PRESENT_IN_PAIRED_DEVICE_LIST = GEN4_HEADER_ID_START + 191;
    public static final int PHONE_DCTH_CHARGE_ONLY_MODE_STATUS = GEN4_HEADER_ID_START + 192;
    public static final int PHONE_DSLA_HFOC_FAVORITE_TWO_ENABLE_STATUS = GEN4_HEADER_ID_START + 193;
    public static final int PHONE_RECENT_WIDGET_IS_CALL_ON_ACTIVE_PHONE = GEN4_HEADER_ID_START + 194;
    public static final int CALL_DETAILS_PRESENTER_GET_IS_INCOMINGCALL_AVAILABLE = GEN4_HEADER_ID_START + 195;
    public static final int DLF_ADBC_ADD_BTN_ENABLE_STATUS = GEN4_HEADER_ID_START + 196;
    public static final int DLF_ADBC_ADD_BTN_DISABLE_DSTRCTN_PRSNTR_NULL = GEN4_HEADER_ID_START + 197;
    public static final int DWF_REJECTION_TONE_DSTRCTN_PRSNTR_NULL = GEN4_HEADER_ID_START + 198;
    public static final int SM_DECRYPION_NOT_COMPLETED = GEN4_HEADER_ID_START + 199;
    public static final int SM_SHORTCUT_EMPTY = GEN4_HEADER_ID_START + 200;
    public static final int SM_DRIVER_DISTRACTION_STATUS = GEN4_HEADER_ID_START + 201;
    public static final int SM_DD_STATE_STATUS = GEN4_HEADER_ID_START + 202;
    public static final int PH_DDM_ON_DEVICE_DELETION = GEN4_HEADER_ID_START + 203;
    public static final int GET_CONTACT_POSITION_ABC_123_LIST_NULL_OR_EMPTY = GEN4_HEADER_ID_START + 204;
    public static final int GET_CONTACT_POSITION_ABC_123_POSITION = GEN4_HEADER_ID_START + 205;
    public static final int PBM_GET_DISPLAY_NAME_DEFAULT = GEN4_HEADER_ID_START + 206;
    public static final int PBM_GET_DISPLAY_NAME_ONLY_NUMBER = GEN4_HEADER_ID_START + 207;
    public static final int PBM_GET_DISPLAY_NAME_AS_NUMBER = GEN4_HEADER_ID_START + 208;
    public static final int PHONEBOOK_INVALID_ABC_JUMP_DIGITS_POSITION = GEN4_HEADER_ID_START + 209;
    public static final int ABC_JUMP_KEYBOARD_DIGITS_AVAILABLE = GEN4_HEADER_ID_START + 210;
    public static final int PH_PMA_DISPLAY_BG_GREYOUT = GEN4_HEADER_ID_START + 211;
    public static final int PH_PMA_REMOVE_BG_GREYOUT = GEN4_HEADER_ID_START + 212;
    public static final int PDP_START_PROJECTION_DEVICEID = GEN4_HEADER_ID_START + 213;
    public static final int PDP_START_PROJECTION_DEVICEDATA_NULL = GEN4_HEADER_ID_START + 214;
    public static final int DSP_CHANGE_COM_STATUS = GEN4_HEADER_ID_START + 215;
    public static final int DSP_COM_ENABLED = GEN4_HEADER_ID_START + 216;
    public static final int SEARCH_FRAGMENT_ON_BACK_SPACE_PRESS_NO_BACKSPACE_ACTION = GEN4_HEADER_ID_START + 217;
    public static final int CONTACT_INFO_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION = GEN4_HEADER_ID_START + 218;
    public static final int DEVICE_INQUIRY_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION = GEN4_HEADER_ID_START + 219;
    public static final int DEVICE_SETTING_LIST_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION = GEN4_HEADER_ID_START + 220;
    public static final int DND_SETTING_LIST_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION = GEN4_HEADER_ID_START + 221;
    public static final int EDIT_NUM_DIAL_PAD_FRAGMENT_ON_ROOT_VIEW_UPDATE_EXCEPTION = GEN4_HEADER_ID_START + 222;
    public static final int PHONE_MENUBAR_HIGHLIGHT_PACKAGE_STATUS = GEN4_HEADER_ID_START + 223;
    public static final int PHONE_MENUBAR_HIGHLIGHT_MENUBAR_NULL = GEN4_HEADER_ID_START + 224;
    public static final int PH_PFP_SET_BACK_BUTTON_PACKAGE = GEN4_HEADER_ID_START + 225;
    public static final int PH_PFP_GET_BACK_BUTTON_PACKAGE = GEN4_HEADER_ID_START + 226;
    public static final int PF_STORE_MENUBAR_DETAILS = GEN4_HEADER_ID_START + 227;
    public static final int PF_CHECKINTENT_LAST_MODULE_PAC_OR_PMBS_NULL = GEN4_HEADER_ID_START + 228;
    public static final int DDF_BACKBUTTON_CLICKED = GEN4_HEADER_ID_START + 229;
    public static final int DSP_RESET_EMERGENCY_TOWING_NUMBER = GEN4_HEADER_ID_START + 230;
    public static final int PMA_TOP_ACTIVITY_IS_NOT_PHONE = GEN4_HEADER_ID_START + 231;
    public static final int PFP_AA_OR_CP_SHORTCUT_CLICK = GEN4_HEADER_ID_START + 232;
    public static final int PFP_AA_APPDRAWER_CLICK = GEN4_HEADER_ID_START + 233;
    public static final int PH_PF_LAUNCH_ACTION = GEN4_HEADER_ID_START + 234;
    public static final int PH_PF_MEDIA_IS_FROM_SHORTCUT = GEN4_HEADER_ID_START + 235;
    public static final int PH_SF_ON_VIEW_CREATED_BACKSPACE_NOT_EIGHT_POINT_FOUR = GEN4_HEADER_ID_START + 236;
    public static final int PH_SF_SET_UI_COMPNTS_BACKSPACE_NOT_EIGHT_POINT_FOUR = GEN4_HEADER_ID_START + 237;
    public static final int PFP_SET_DM_ACTIVE_STATUS = GEN4_HEADER_ID_START + 238;
    public static final int PFP_DM_STATUS_LIST = GEN4_HEADER_ID_START + 239;
    public static final int PF_DDF_IN_POPUP_NULL = GEN4_HEADER_ID_START + 240;
    public static final int PFP_NOTIFY_DM_IN_FG_STATUS = GEN4_HEADER_ID_START + 241;
    public static final int PFP_DM_IN_FG_STATUS = GEN4_HEADER_ID_START + 242;
    public static final int PHONE_FRAGMENT_GO_TO_DEVICE_MANAGER_SCREEN_VISIBLE_STATUS = GEN4_HEADER_ID_START + 243;
    public static final int PH_DDP_ADD_CONFIGURATION_CHANGE_LISTENER = GEN4_HEADER_ID_START + 244;
    public static final int PH_DDP_ADD_CONFIGURATION_CHANGE_LISTENER_NULL = GEN4_HEADER_ID_START + 245;
    public static final int PH_DDP_REMOVE_CONFIGURATION_CHANGE_LISTENER = GEN4_HEADER_ID_START + 246;
    public static final int PH_DDP_REMOVE_CONFIGURATION_CHANGE_LISTENER_NULL = GEN4_HEADER_ID_START + 247;
    public static final int PH_DDP_CONFIG_CHANGE_LISTNER_NULL = GEN4_HEADER_ID_START + 248;
    public static final int PHONE_HMI_BROADCAST_CONFIG_CHANGE_LISTNER_NULL = GEN4_HEADER_ID_START + 249;
    public static final int PSM_CONFIG_CHANGE = GEN4_HEADER_ID_START + 250;
    public static final int PSM_SHORTCUT_ENTRY_UI_MODE = GEN4_HEADER_ID_START + 251;
    public static final int PH_PMA_DM_IS_ACTIVE = GEN4_HEADER_ID_START + 252;
    public static final int PFP_NOTIFY_DM_FOREGROUND_STATUS = GEN4_HEADER_ID_START + 253;
    public static final int PH_PF_DM_FOREGROUND_STATUS = GEN4_HEADER_ID_START + 254;
    public static final int PH_REMOVE_BG_IMAGE_CALLER_IMG_NOT_DISPLAYED = GEN4_HEADER_ID_START + 255;

    public static final int CONTACT_LIST_FRAGMENT_ON_CLICK_IS_ABC_CLICKED = GEN4_HEADER_ID_START + 256;
    public static final int CONTCT_LIST_FRGMNT_NOT_SRCH_DILOG_DISMIS_HIT = GEN4_HEADER_ID_START + 257;
    public static final int CONTCT_LIST_FRGMNT_NOT_ABC_DILOG_DISMIS_HIT = GEN4_HEADER_ID_START + 258;
    public static final int FAVORITE_CONTACT_FRAGMENT_TAC_PACKAGE_NAME = GEN4_HEADER_ID_START + 259;
    public static final int FCL_PACKAGE_NAME_NULL = GEN4_HEADER_ID_START + 260;
    public static final int FAVORITE_CONTACT_FRAGMENT_CAMERA_OPENED_STATUS = GEN4_HEADER_ID_START + 261;
    public static final int RECENT_LIST_FRAGMENT_TAC_PACKAGE_NAME = GEN4_HEADER_ID_START + 262;
    public static final int RECENT_LIST_FRAGMENT_PACKAGE_NAME_NULL = GEN4_HEADER_ID_START + 263;
    public static final int RECENT_LIST_FRAGMENT_CAMERA_OPENED_STATUS = GEN4_HEADER_ID_START + 264;
    public static final int PHONE_MAIN_ACTIVITY_INSTANCE_NULL = GEN4_HEADER_ID_START + 265;
    public static final int PH_DDP_RESET_BIND_REQUEST_STATUS = GEN4_HEADER_ID_START + 266;
    public static final int PSI_RESET_BIND_REQUEST_STATUS = GEN4_HEADER_ID_START + 267;
    public static final int DSI_RESET_BIND_REQUEST_STATUS = GEN4_HEADER_ID_START + 268;

    public static final int DDP_TOP_ACTIVITY_IS_NOT_PHONE = GEN4_HEADER_ID_START + 269;
    public static final int RF_ON_ACTIVE_PHONE_CHANGED = GEN4_HEADER_ID_START + 270;
    public static final int RECENT_FRAGMENT_EIGHT_POINT_RECENT_LIST_COUNT = GEN4_HEADER_ID_START + 271;
    public static final int RECENTS_MODEL_RECENT_LIST_COUNT_FROM_SERVICE_AFTER_PHONE_CHANGED
            = GEN4_HEADER_ID_START + 272;
    public static final int RECENTS_MODEL_RECENT_LIST_COUNT_AFTER_PHONE_CHANGED = GEN4_HEADER_ID_START + 273;

    public static final int SHORT_CUT_PLAY_REJECTION_TONE_ACTION = GEN4_HEADER_ID_START + 274;
    public static final int PSM_UPDATE_APP_WIDGET_NO_PHONE_CONNECTED = GEN4_HEADER_ID_START + 275;
    public static final int PSM_UPDATE_APP_WIDGET_CURRENT_PHONE_NOT_CONNECTED = GEN4_HEADER_ID_START + 276;
    public static final int PSM_UPDATE_APP_WIDGET_CLICKABLE = GEN4_HEADER_ID_START + 277;

    public static final int DDP_SHOW_REPLACE_POPUP_DURING_CALL_DEVICE_DATA_NULL = GEN4_HEADER_ID_START + 278;
    public static final int DDP_CONNECTED_DEVICES_NULL_OR_EMPTY = GEN4_HEADER_ID_START + 279;
    public static final int DDP_SHOW_REPLACE_POPUP_DURING_CALL = GEN4_HEADER_ID_START + 280;
    public static final int CDP_CHECK_FOR_REPLACE_POPUP_DDP_NULL = GEN4_HEADER_ID_START + 281;
    public static final int DDP_SHOW_REPLACE_POPUP_DURING_CALL_DEVICE_DATA = GEN4_HEADER_ID_START + 282;
    public static final int REPLACE_CONNECED_HANDLER_SHOW_DOWNLOAD_POP_UP = GEN4_HEADER_ID_START + 283;

    public static final int CALL_DETAILS_PRESENTER_IS_CALL_AVAILABLE = GEN4_HEADER_ID_START + 284;
    public static final int PSM_SHORTCUT_CLICKED_DIAL_FEATURE = GEN4_HEADER_ID_START + 285;
    public static final int PSM_SHORTCUT_CLICKED_DIAL_FEATURE_NOT_AVAILABLE = GEN4_HEADER_ID_START + 286;
    public static final int CDP_COAP_DEVICE_PRESENTER_NULL = GEN4_HEADER_ID_START + 287;
    public static final int CDP_COAP_ACTIVE_PHONE_NULL = GEN4_HEADER_ID_START + 288;
    public static final int CDP_COAP_CALL_LIST_NULL = GEN4_HEADER_ID_START + 289;
    public static final int CALL_VIEW_HANDLER_ACTION_TRANSFER_TO_PHONE_AUDIO_STATE = GEN4_HEADER_ID_START + 290;
    public static final int SCF_ONCLICK_VIEW_ID = GEN4_HEADER_ID_START + 291;
    public static final int SCF_TRANSFER_BUTTON_CLICKED = GEN4_HEADER_ID_START + 292;
    public static final int MCF_ONCLICK_VIEW_ID = GEN4_HEADER_ID_START + 293;

    public static final int DD_ONRECIEVE_VALID_RECEIPT_NUMBER  = GEN4_HEADER_ID_START + 294;
    public static final int DD_ONRECIEVE_ZERO_INDEX_VALUE_ADDED = GEN4_HEADER_ID_START + 295;

    public static final int PHONE_CREATE_SHORT_CUT_ACTIVITY_APP_EARLY_STARTED_ON_START = GEN4_HEADER_ID_START + 296;
    public static final int  PHONE_CREATE_SHORT_CUT_PHONEHMIMANAGER_NULL = GEN4_HEADER_ID_START + 297;
    public static final int PHONE_CREATE_SHORT_CUT_INITIALIZE = GEN4_HEADER_ID_START + 298;
    public static final int PHONE_CREATE_SHORTCUT_ISAPPEARLY_STARTED_FALSE_OR_CONTEXT_NULL = GEN4_HEADER_ID_START + 299;
    public static final int PHONE_BASE_MODEL_INITIALIZE  = GEN4_HEADER_ID_START + 300;
    public static final int PHONE_BACKGROUND_LISTENER_INITIALIZE = GEN4_HEADER_ID_START + 301;
    public static final int PHONE_RECENT_WIDGET_FRAGMENT_INITIALIZE = GEN4_HEADER_ID_START + 302;
    public static final int PHONE_CREATE_SHORT_CUT_ACTIVITY_ONCREATE_ENTRY = GEN4_HEADER_ID_START + 303;
    public static final int PHONE_FAVORITE_WIDGET_FRAGMENT_ADD_DEFAULT_WIDGET_FRAGMENT_ENTRY
            = GEN4_HEADER_ID_START + 304;
    public static final int PHONE_FAVORITE_WIDGET_ON_RESUME_IS_FRAG_VISIBLE_TO_USER = GEN4_HEADER_ID_START + 305;
    public static final int PHONE_RECENT_WIDGET_ON_RESUME_IS_FRAG_VISIBLE_TO_USER = GEN4_HEADER_ID_START + 306;

    public static final int DDP_SHOW_REPLACE_POPUP_DURING_CALL_MULTI_PHONE_OFF = GEN4_HEADER_ID_START + 307;
    public static final int DDP_REPLACE_POPUP_DURING_CALL_MULTIPHONE_OFF_CONNECTED_DEVICES_NULL_OR_EMPTY
            = GEN4_HEADER_ID_START + 308;
    public static final int PHONE_CONTACT_LIST_ADAPTER_MISTBMENABLED_IS_FALSE = GEN4_HEADER_ID_START + 309;

    public static final int RECENT_LIST_FRAGMENT_SCROLL_RIGHT_ROTATION = GEN4_HEADER_ID_START + 310;
    public static final int RLF_CHANGE_ITEM_POSITION = GEN4_HEADER_ID_START + 311;
    public static final int DND_SETTINGS_LIST_ADAPTER_ON_DND_SETTING_LIST_CLICK_BROWSE_ENTER
            = GEN4_HEADER_ID_START + 312;
    public static final int CLFWCS_IS_DSS_DSF_INSTANCE_NULL = GEN4_HEADER_ID_START + 313;
    public static final int CLFWCS_IS_DNDSS_DNDSLF_INSTANCE_NULL = GEN4_HEADER_ID_START + 314;
    public static final int CLFWCS_IS_DSS_SHOWING = GEN4_HEADER_ID_START + 315;
    public static final int CLFWCS_IS_DNDS_SHOWING = GEN4_HEADER_ID_START + 316;
    public static final int RLF_IS_DSS_DSF_INSTANCE_NULL = GEN4_HEADER_ID_START + 317;
    public static final int RLF_IS_DNDSS_DNDSLF_INSTANCE_NULL = GEN4_HEADER_ID_START + 318;
    public static final int RLF_IS_DSS_SHOWING = GEN4_HEADER_ID_START + 319;
    public static final int RLF_IS_DNDS_SHOWING = GEN4_HEADER_ID_START + 320;
    public static final int DLF_SET_IS_SHOWING_DVC_DTLS_PRSNTR_NULL = GEN4_HEADER_ID_START + 321;
    public static final int FCF_IS_DSS_DSF_INSTANCE_NULL = GEN4_HEADER_ID_START + 322;
    public static final int FCF_IS_DNDSS_DNDSLF_INSTANCE_NULL = GEN4_HEADER_ID_START + 323;
    public static final int FCF_IS_DSS_SHOWING = GEN4_HEADER_ID_START + 324;
    public static final int FCF_IS_DNDS_SHOWING = GEN4_HEADER_ID_START + 325;
    public static final int FVC_CEFII_CONTEXT_IS_NULL = GEN4_HEADER_ID_START + 326;
    public static final int CSA_ENTRY_TYPE_IS_NOT_SHORTCUT = GEN4_HEADER_ID_START + 327;
    public static final int CSA_PBAP_STATE_CHANGE_ENTRY_TYPE = GEN4_HEADER_ID_START + 328;
    public static final int CREATE_SHORTCUT_NOTIFY_CON_LST_CHGD_CONTACTLIST_ID = GEN4_HEADER_ID_START + 329;
    public static final int CSA_ONPBAP_STATECHANGE_ONFINISH = GEN4_HEADER_ID_START + 330;

    public static final int DELETE_DEVICE_POPUP_IS_SHOWING = GEN4_HEADER_ID_START + 331;
    public static final int DSF_OBE_SETTING_ITEM_CLICK = GEN4_HEADER_ID_START + 332;
    public static final int DDH_ONSTATE_CHANGED_DETAILS = GEN4_HEADER_ID_START + 333;
    public static final int PU0047_HANDLE_YES_CONNECT_AUDIO = GEN4_HEADER_ID_START + 334;
    public static final int PU0047_CALL_DATA_OR_PRESENTER_NULL = GEN4_HEADER_ID_START + 335;
    public static final int PU0047_INVALID_RECEIPT_NUMBER = GEN4_HEADER_ID_START + 336;
    public static final int DRIVER_DISTRACTION_STATE_RESTRICTED = GEN4_HEADER_ID_START + 337;
    public static final int FVC_UPDATE_RECENT_ONRESUME_HASHCODE = GEN4_HEADER_ID_START + 338;
    public static final int FVC_UPDATE_RECENT_ONRESUME_ISONRESUME = GEN4_HEADER_ID_START + 339;
    public static final int PHONE_CONTACT_NUM_LIST_ADAPTER_ENTRY_TYPE = GEN4_HEADER_ID_START + 340;

    /**
     * @brief Constructor for PhoneHmiLogIds.
     */
    private PhoneHmiLogIds() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }
}