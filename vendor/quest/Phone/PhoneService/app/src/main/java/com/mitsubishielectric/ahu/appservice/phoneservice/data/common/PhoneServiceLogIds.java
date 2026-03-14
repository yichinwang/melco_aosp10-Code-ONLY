/**
 * @file       PhoneServiceLogIds.java
 * @brief      This class provide Log Ids for PhoneService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Kumar Abhigyan
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.common;

/**
 * @brief Class used declare logdog log IDS.
 */
public class PhoneServiceLogIds {

    /**
     * Log dog id start
     */
    private static final int HEADER_ID_START = 1100;

    /**
     * Log dog id start for Gen3
     */
    private static final int GEN3_HEADER_ID_START = 6000;

    /**
     * Log dog id start for Gen4
     */
    private static final int GEN4_HEADER_ID_START = 12000;

    /**
     * Log id for PHONE_SERVICE_DEVICE_ID_NULL
     */
    public static final int PS_BHM_START_VOICE_RECOGNITION_DEVICE_ID_NULL = HEADER_ID_START
            + 1;
    /**
     * Log id for PHONE_SERVICE_START_VOICE_RECOGNITION
     */
    public static final int PHONE_SERVICE_START_VOICE_RECOGNITION_BHMANANGER = HEADER_ID_START
            + 2;

    /**
     * Log id for PHONE_SERVICE_BLUETOOTH_OBJECT_NULL
     */
    public static final int PHONE_SERVICE_BLUETOOTH_OBJECT_NULL = HEADER_ID_START
            + 3;

    /**
     * Log id for PHONE_SERVICE_PROFILE_PROXY_FOR_HFP
     */
    public static final int PHONE_SERVICE_PROFILE_PROXY_FOR_HFP = HEADER_ID_START
            + 4;

    /**
     * Log id for PHONE_SERVICE_VOICE_RECOGNITION_STATUS
     */
    public static final int PHONE_SERVICE_VOICE_RECOGNITION_STATUS = HEADER_ID_START
            + 5;

    /**
     * Log id for PHONE_SERVICE_VR_CONNECTED
     */
    public static final int PHONE_SERVICE_VR_CONNECTED = HEADER_ID_START
            + 6;
    /**
     * Log id for PHONE_SERVICE_VR_DISCONNECTED
     */
    public static final int PHONE_SERVICE_VR_DISCONNECTED = HEADER_ID_START
            + 7;


    /**
     * Log id for PHONE_SERVICE_INVALID_VR_STATUS
     */
    public static final int PHONE_SERVICE_INVALID_VR_STATUS = HEADER_ID_START
            + 8;

    /**
     * Log id for PHONE_SERVICE_INVALID_AG_EVENT
     */
    public static final int PHONE_SERVICE_INVALID_AG_EVENT = HEADER_ID_START
            + 9;

    /**
     * Log id for PHONE_SERVICE_INTENT_NULL
     */
    public static final int PHONE_SERVICE_INTENT_NULL = HEADER_ID_START
            + 10;

    /**
     * Log id for PHONE_SERVICE_VR_PROXY_OBTAINED
     */
    public static final int PHONE_SERVICE_VR_PROXY_OBTAINED = HEADER_ID_START
            + 11;

    /**
     * Log id for PHONE_SERVICE_ACTION
     */
    public static final int PS_BHM_ON_RECIEVE_ACTION = HEADER_ID_START
            + 12;

    /**
     * Log id for PHONE_SERVICE_ACTION_NULL
     */
    public static final int PHONE_SERVICE_ACTION_NULL = HEADER_ID_START
            + 13;

    /**
     * Log id for PHONE_SERVICE_CONTEXT_NULL
     */
    public static final int PS_BHCM_ON_RECIEVE_CONTEXT_NULL = HEADER_ID_START
            + 14;

    /**
     * Log id for PHONE_SERVICE_HFP_PROFILE_PROXY_NULL
     */
    public static final int PHONE_SERVICE_HFP_PROFILE_PROXY_NULL = HEADER_ID_START
            + 15;

    /**
     * Log id for PHONE_SERVICE_CALL_STATE
     */
    public static final int PHONE_SERVICE_CALL_STATE = HEADER_ID_START
            + 16;

    /**
     * Log id for PHONE_SERVICE_CALL_ADDED_CREATION_TIME
     */
    public static final int PHONE_SERVICE_CALL_ADDED_CREATION_TIME = HEADER_ID_START
            + 17;
    /**
     * Log id for PHONE_SERVICE_CALL_ADDED_CONEECT_TIME
     */
    public static final int PHONE_SERVICE_CALL_ADDED_CONEECT_TIME = HEADER_ID_START
            + 18;

    /**
     * Log id for PHONE_SERVICE_DEVICE_CONNECTION_MAP
     */
    public static final int PHONE_SERVICE_DEVICE_CONNECTION_MAP = HEADER_ID_START
            + 19;

    /**
     * Log id for PHONE_SERVICE_ADDED_CALL_NULL
     */
    public static final int PHONE_SERVICE_ADDED_CALL_NULL = HEADER_ID_START
            + 20;

    /**
     * Log id for PHONE_SERVICE_TELECOM_CALL_ID
     */
    public static final int PHONE_SERVICE_TELECOM_CALL_ID = HEADER_ID_START
            + 21;
    /**
     * Log id for PHONE_SERVICE_CALL_DATA get call id
     */
    public static final int PHONE_SERVICE_CALL_DATA_GET_CALL_ID = HEADER_ID_START
            + 22;

    /**
     * Log id for PHONE_SERVICE_CALL_DATA_NULL
     */
    public static final int PHONE_SERVICE_CALL_DATA_NULL = HEADER_ID_START
            + 23;

    /**
     * Log id for PHONE_SERVICE_CALL_NULL
     */
    public static final int PHONE_SERVICE_CALL_NULL = HEADER_ID_START
            + 24;

    /**
     * Log id for PHONE_SERVICE_DEVICE_ADDRESS
     */
    public static final int PHONE_SERVICE_DEVICE_ADDRESS = HEADER_ID_START
            + 25;

    /**
     * Log id for PHONE_SERVICE_TERMINATE_CALL_NULL
     */
    public static final int PHONE_SERVICE_TERMINATE_CALL_NULL = HEADER_ID_START
            + 26;
    /**
     * Log id for PHONE_SERVICE_TERMINATE_CALL_DATA_NULL
     */
    public static final int PHONE_SERVICE_TERMINATE_CALL_DATA_NULL = HEADER_ID_START
            + 27;
    /**
     * Log id for PHONE_SERVICE_ACCEPT_CALL_NULL
     */
    public static final int PHONE_SERVICE_ACCEPT_CALL_NULL = HEADER_ID_START
            + 28;

    /**
     * Log id for PHONE_SERVICE_ACCEPT_CALL_DATA_NULL
     */
    public static final int PHONE_SERVICE_ACCEPT_CALL_DATA_NULL = HEADER_ID_START
            + 29;

    /**
     * Log id for PHONE_SERVICE_REJECT_CALL_DATA_NULL
     */
    public static final int PHONE_SERVICE_REJECT_CALL_DATA_NULL = HEADER_ID_START
            + 30;

    /**
     * Log id for PHONE_SERVICE_HOLD_CALL_NULL
     */
    public static final int PHONE_SERVICE_HOLD_CALL_NULL = HEADER_ID_START
            + 31;

    /**
     * Log id for PHONE_SERVICE_HOLD_CALL_DATA_NULL
     */
    public static final int PHONE_SERVICE_HOLD_CALL_DATA_NULL = HEADER_ID_START
            + 32;

    /**
     * Log id for PHONE_SERVICE_UNHOLD_CALL_DATA_NULL
     */
    public static final int PHONE_SERVICE_UNHOLD_CALL_DATA_NULL = HEADER_ID_START
            + 33;
    /**
     * Log id for PHONE_SERVICE_UNHOLD_CALL_NULL
     */
    public static final int PHONE_SERVICE_UNHOLD_CALL_NULL = HEADER_ID_START
            + 34;

    /**
     * Log id for PHONE_SERVICE_CONFERENCE_CALL_NULL
     */
    public static final int PHONE_SERVICE_CONFERENCE_CALL_NULL = HEADER_ID_START
            + 35;

    /**
     * Log id for PHONE_SERVICE_CONFERENCE_CALL_DATA_NULL
     */
    public static final int PHONE_SERVICE_CONFERENCE_CALL_DATA_NULL = HEADER_ID_START
            + 36;

    /**
     * Log id for PHONE_SERVICE_CONNECTION_STATE
     */
    public static final int PHONE_SERVICE_CONNECTION_STATE = HEADER_ID_START
            + 37;

    /**
     * Log id for PHONE_SERVICE_MANAGER_NULL
     */
    public static final int PHONE_SERVICE_MANAGER_NULL = HEADER_ID_START
            + 39;


    /**
     * Log id for PHONE_SERVICE_HFP_STATUS
     */
    public static final int PHONE_SERVICE_HFP_STATUS = HEADER_ID_START
            + 40;

    /**
     * Log id for PHONE_SERVICE_NO_RECEIVER_FOUND
     */
    public static final int PHONE_SERVICE_NO_RECEIVER_FOUND = HEADER_ID_START
            + 41;

    /**
     * Log id for PHONE_SERVICE_PM_NULL
     */
    public static final int PHONE_SERVICE_PM_NULL = HEADER_ID_START
            + 42;

    /**
     * Log id for PHONE_SERVICE_ACTION_FOR_PU007_POPUP
     */
    public static final int PHONE_SERVICE_ACTION_FOR_PU007_POPUP = HEADER_ID_START
            + 43;
    /**
     * Log id for PHONE_SERVICE_ACTION_INCOMING_CALL
     */
    public static final int PHONE_SERVICE_ACTION_INCOMING_CALL = HEADER_ID_START
            + 44;

    /**
     * Log id for PHONE_SERVICE_DEVICE_DND_STATUS
     */
    public static final int PHONE_SERVICE_DEVICE_DND_STATUS = HEADER_ID_START
            + 45;

    /**
     * Log id for PHONE_SERVICE_DEVICE_DATA_NULL
     */
    public static final int PHONE_SERVICE_DEVICE_DATA_NULL = HEADER_ID_START
            + 46;

    /**
     * Log id for PHONE_SERVICE_UNHANDLED_AUTO_REPLY_ACTION
     */
    public static final int PHONE_SERVICE_UNHANDLED_AUTO_REPLY_ACTION = HEADER_ID_START
            + 47;

    /**
     * Log id for PHONE_SERVICE_AUTO_REPLY_FALSE
     */
    public static final int PHONE_SERVICE_AUTO_REPLY_FALSE = HEADER_ID_START
            + 48;

    /**
     * Log id for PHONE_SERVICE_AUDIO_STATE
     */
    public static final int PHONE_SERVICE_AUDIO_STATE = HEADER_ID_START
            + 49;

    /**
     * Log id for PHONE_SERVICE_AUDIO_DATA_MAP
     */
    public static final int PHONE_SERVICE_AUDIO_DATA_MAP = HEADER_ID_START
            + 50;


    /**
     * Log id for PHONE_SERVICE_STOP_VOICE_RECOGNITION
     */
    public static final int PHONE_SERVICE_STOP_VOICE_RECOGNITION = HEADER_ID_START
            + 52;
    /**
     * Log id for PS_CSM_UPDATE_AUDIO_STATUS_MAP_DEVICE_ID
     */
    public static final int PS_CSM_UPDATE_AUDIO_STATUS_MAP_DEVICE_ID = HEADER_ID_START
            + 54;

    /**
     * Log id for PHONE_SERVICE_AUTO_REPLY_MESSAGE
     */
    public static final int PHONE_SERVICE_AUTO_REPLY_MESSAGE = HEADER_ID_START
            + 55;


    /**
     * Log id for PHONE_SERVICE_REJECT_CALL_NULL
     */
    public static final int PHONE_SERVICE_REJECT_CALL_NULL = HEADER_ID_START
            + 56;

    /**
     * Log id for PHONE_SERVICE_STATUS
     */
    public static final int PHONE_SERVICE_STATUS = HEADER_ID_START
            + 57;

    /**
     * Log id for PHONE_SERVICE_LAST_AUDIO_UPDATED_DEVICE
     */
    public static final int PHONE_SERVICE_LAST_AUDIO_UPDATED_DEVICE = HEADER_ID_START
            + 58;
    /**
     * Log id for PHONE_SERVICE_IS_AUDIO_IN_HU
     */
    public static final int PHONE_SERVICE_IS_AUDIO_IN_HU = HEADER_ID_START
            + 59;

    /**
     * Log id for PHONE_SERVICE_CALL_LIST_SIZE
     */
    public static final int PHONE_SERVICE_CALL_LIST_SIZE = HEADER_ID_START
            + 60;

    /**
     * Log id for PHONE_SERVICE_CALL_DATA_MAP
     */
    public static final int PHONE_SERVICE_CALL_DATA_MAP = HEADER_ID_START
            + 61;
    /**
     * Log id for PHONE_SERVICE_GUEST_USER_CONNECTED_DEVICE
     */
    public static final int PS_CSM_IS_CHECK_AUTO_CONNECTED_CALL_ADDED_CREATION_TIME = HEADER_ID_START
            + 62;
    /**
     * Log id for PHONE_SERVICE_CALL_LIST
     */
    public static final int PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_CONNECTION_MAP = HEADER_ID_START
            + 63;

    /**
     * Log id for IS_CHECK_AUTO_CONNECTED_STATUS
     */
    public static final int IS_CHECK_AUTO_CONNECTED_STATUS = HEADER_ID_START
            + 64;

    /**
     * Log id for IS_TIMING_BEFORE
     */
    public static final int IS_TIMING_BEFORE = HEADER_ID_START
            + 65;

    /**
     * Log id for IS_TIMING_AFTER
     */
    public static final int IS_TIMING_AFTER = HEADER_ID_START
            + 66;




    /**
     * Log id for PHONE_SERVICE_CALL_DATA_VALUE_DEVICE_ID
     */
    public static final int PHONE_SERVICE_CALL_DATA_VALUE_DEVICE_ID = HEADER_ID_START
            + 68;

    /**
     * Log id for PHONE_SERVICELAST_BROADCASTED_AUTO_CONNECT_DEVICE
     */
    public static final int PHONE_SERVICELAST_BROADCASTED_AUTO_CONNECT_DEVICE = HEADER_ID_START
            + 69;

    /**
     * Log id for PHONE_SERVICE_CALL_VALUE
     */
    public static final int PHONE_SERVICE_CALL_VALUE = HEADER_ID_START
            + 70;

    /**
     * Log id for PHONE_SERVICE_CLEAR_LAST_BROADCASTED_DEVICE
     */
    public static final int PHONE_SERVICE_CLEAR_LAST_BROADCASTED_DEVICE = HEADER_ID_START
            + 71;

    /**
     * Log id for PHONE_SERVICE_CALL_DATA_IN_PU007_POPUP
     */
    public static final int PS_CALL_DATA_IN_PU007_POPUP = HEADER_ID_START
            + 72;

    /**
     * Log id for PHONE_SERVICE_IS_AUDIO_IN_HEAD_UNIT
     */
    public static final int PHONE_SERVICE_IS_AUDIO_IN_HEAD_UNIT = HEADER_ID_START
            + 73;

    /**
     * Log id for PHONE_SERVICE_IS_CALL_AVAILABLE_ON_BOTH_PHONES
     */
    public static final int PHONE_SERVICE_IS_CALL_AVAILABLE_ON_BOTH_PHONES = HEADER_ID_START
            + 74;

    /**
     * Log id for PHONE_SERVICE_CALL_LIST_NULL
     */
    public static final int PHONE_SERVICE_CALL_LIST_NULL = HEADER_ID_START
            + 75;

    /**
     * Log id for PHONE_SERVICE_PREV_CALL_DATA_IS_NOT_NULL
     */
    public static final int PHONE_SERVICE_PREV_CALL_DATA_IS_NOT_NULL = HEADER_ID_START
            + 76;
    /**
     * Log id for PHONE_SERVICE_PREV_CALL_DATA_IS_FALSE
     */
    public static final int PHONE_SERVICE_PREV_CALL_DATA_IS_FALSE = HEADER_ID_START
            + 77;

    /**
     * Log id for PHONE_SERVICE_PUT
     */
    public static final int PHONE_SERVICE_PUT = HEADER_ID_START
            + 78;

    /**
     * Log id for PHONE_SERVICE_PREV_CALL_DATA_IS_TRUE
     */
    public static final int PHONE_SERVICE_PREV_CALL_DATA_IS_TRUE = HEADER_ID_START
            + 79;
    /**
     * Log id for PHONE_SERVICE_CREATE_CALL_DATA_FROM_CALL_WAS_NOT_SUCCESS
     */
    public static final int PHONE_SERVICE_CREATE_CALL_DATA_FROM_CALL_WAS_NOT_SUCCESS = HEADER_ID_START
            + 80;
    /**
     * Log id for PHONE_SERVICE_IS_UPDATED
     */
    public static final int PHONE_SERVICE_IS_UPDATED = HEADER_ID_START
            + 81;
    /**
     * Log id for PHONE_SERVICE_PREV_CALL_DATA_IS_NULL
     */
    public static final int PHONE_SERVICE_PREV_CALL_DATA_IS_NULL = HEADER_ID_START
            + 82;

    /**
     * Log id for PHONE_SERVICE_NEW_CALL_IS_NOT_ADDED
     */
    public static final int PHONE_SERVICE_NEW_CALL_IS_NOT_ADDED = HEADER_ID_START
            + 83;

    /**
     * Log id for PHONE_SERVICE_DETAILS_IS_NULL
     */
    public static final int PHONE_SERVICE_DETAILS_IS_NULL = HEADER_ID_START
            + 84;

    /**
     * Log id for PHONE_SERVICE_NUMBER
     */
    public static final int PHONE_SERVICE_NUMBER = HEADER_ID_START
            + 85;
    /**
     * Log id for PHONE_SERVICE_PAIR_IS_NULL
     */
    public static final int PHONE_SERVICE_PAIR_IS_NULL = HEADER_ID_START
            + 86;

    /**
     * Log id for PHONE_SERVICE_CALL
     */
    public static final int PHONE_SERVICE_CALL = HEADER_ID_START
            + 87;

    /**
     * Log id for PHONE_SERVICE_CALL_DETAILS
     */
    public static final int PHONE_SERVICE_CALL_DETAILS = HEADER_ID_START
            + 88;

    /**
     * Log id for PHONE_SERVICE_CALL_DETAILS_IS_NULL
     */
    public static final int PHONE_SERVICE_CALL_DETAILS_IS_NULL = HEADER_ID_START
            + 89;

    /**
     * Log id for PHONE_SERVICE_CALL_STATUS
     */
    public static final int PHONE_SERVICE_CALL_STATUS = HEADER_ID_START
            + 90;

    /**
     * Log id for PHONE_SERVICE_CALL_DATA_MAP_SIZE
     */
    public static final int PHONE_SERVICE_CALL_DATA_MAP_SIZE = HEADER_ID_START
            + 91;

    /**
     * Log id for PHONE_SERVICE_SINGLE_CALL_STATUS
     */
    public static final int PHONE_SERVICE_SINGLE_CALL_STATUS = HEADER_ID_START
            + 92;
    /**
     * Log id for PHONE_SERVICE_MULTI_CALL_STATUS
     */
    public static final int PHONE_SERVICE_MULTI_CALL_STATUS = HEADER_ID_START
            + 93;
    /**
     * Log id for PHONE_SERVICE_CALL_DURATION_RUNNING_CALL_ID
     */
    public static final int PHONE_SERVICE_CALL_DURATION_RUNNING_CALL_ID = HEADER_ID_START
            + 94;
    /**
     * Log id for PHONE_SERVICE_START_TIME
     */
    public static final int PHONE_SERVICE_START_TIME = HEADER_ID_START
            + 95;
    /**
     * Log id for PHONE_SERVICE_STOP_CALL_DURATION_TIMER
     */
    public static final int PHONE_SERVICE_STOP_CALL_DURATION_TIMER = HEADER_ID_START
            + 96;
    /**
     * Log id for PHONE_SERVICE_STOP_CALL_DURATION_TIMER_IS_NULL
     */
    public static final int PHONE_SERVICE_STOP_CALL_DURATION_TIMER_IS_NULL = HEADER_ID_START
            + 97;

    /**
     * Log id for PHONE_SERVICE_CALL_OBJECT_IS_NULL
     */
    public static final int PHONE_SERVICE_CALL_OBJECT_IS_NULL = HEADER_ID_START
            + 98;

    /**
     * Log id for PHONE_SERVICE_CALL_IS_NULL
     */
    public static final int PHONE_SERVICE_CALL_IS_NULL = HEADER_ID_START
            + 99;
    /**
     * Log id for PHONE_SERVICE_HANDLER_IS_NULL
     */
    public static final int PHONE_SERVICE_HANDLER_IS_NULL = HEADER_ID_START
            + 100;

    /**
     * Log id for PHONE_SERVICE_CHILDREN_SIZE
     */
    public static final int PHONE_SERVICE_CHILDREN_SIZE = HEADER_ID_START
            + 101;

    /**
     * Log id for PHONE_SERVICE_AUDIO_MANAGER_IS_NULL
     */
    public static final int PHONE_SERVICE_AUDIO_MANAGER_IS_NULL = HEADER_ID_START
            + 102;

    /**
     * Log id for PHONE_SERVICE_AMM_APP_SOURCE_ID
     */
    public static final int PHONE_SERVICE_AMM_APP_SOURCE_ID = HEADER_ID_START
            + 103;


    /**
     * Log id for PHONE_SERVICE_RINGTON_STATUS
     */
    public static final int PHONE_SERVICE_RINGTON_STATUS = HEADER_ID_START
            + 105;

    /**
     * Log id for PHONE_SERVICE_AUDIO_MODE_MANAGER_INSTANCE_IS_NULL
     */
    public static final int PHONE_SERVICE_AUDIO_MODE_MANAGER_INSTANCE_IS_NULL = HEADER_ID_START
            + 106;

    /**
     * Log id for PHONE_SERVICE_AMM_APP_AUDIO_SOURCE_ID
     */
    public static final int PHONE_SERVICE_AMM_APP_AUDIO_SOURCE_ID = HEADER_ID_START
            + 107;

    /**
     * Log id for PHONE_SERVICE_AMM_APP_ACTION_START
     */
    public static final int PHONE_SERVICE_AMM_APP_ACTION_START = HEADER_ID_START
            + 108;
    /**
     * Log id for PHONE_SERVICE_AMM_APP_UNHANDLED_ACTION
     */
    public static final int PHONE_SERVICE_AMM_APP_UNHANDLED_ACTION = HEADER_ID_START
            + 109;

    /**
     * Log id for PHONE_SERVICE_RINGTON_MUTE_STATUS
     */
    public static final int PHONE_SERVICE_RINGTON_MUTE_STATUS = HEADER_ID_START
            + 110;

    /**
     * Log id for PHONE_SERVICE_MIC_STATUS_SET
     */
    public static final int PHONE_SERVICE_MIC_STATUS_SET = HEADER_ID_START
            + 111;
    /**
     * Log id for PHONE_SERVICE_MIC_STATUS
     */
    public static final int PHONE_SERVICE_MIC_STATUS = HEADER_ID_START
            + 112;

    /**
     * Log id for PHONE_SERVICE_INTENT_ACTION
     */
    public static final int PHONE_SERVICE_INTENT_ACTION = HEADER_ID_START
            + 113;

    /**
     * Log id for PHONE_SERVICE_SHOW_DIAL_PAD
     */
    public static final int PHONE_SERVICE_SHOW_DIAL_PAD = HEADER_ID_START
            + 114;

    /**
     * Log id for PHONE_SERVICE_EMPTY_STRING
     */
    public static final int PHONE_SERVICE_EMPTY_STRING = HEADER_ID_START
            + 115;

    /**
     * Log id for PHONE_SERVICE_CALLBACK_IS_NULL
     */
    public static final int PHONE_SERVICE_CALLBACK_IS_NULL = HEADER_ID_START
            + 116;

    /**
     * Log id for PHONE_SERVICE_DATA
     */
    public static final int PHONE_SERVICE_DATA = HEADER_ID_START
            + 117;


    /**
     * Log id for PHONE_SERVICE_DEVICE_SERVICE_STATUS_NULL
     */
    public static final int PHONE_SERVICE_DEVICE_SERVICE_STATUS_NULL = HEADER_ID_START
            + 118;

    /**
     * Log id for PHONE_SERVICE_RECENTS_COUNT
     */
    public static final int PHONE_SERVICE_RECENTS_COUNT = HEADER_ID_START
            + 119;

    /**
     * Log id for PHONE_SERVICE_RECENTS_LIST_IS_NULL
     */
    public static final int PHONE_SERVICE_RECENTS_LIST_IS_NULL = HEADER_ID_START
            + 120;

    /**
     * Log id for PHONE_SERVICE_RECENT_LIST
     */
    public static final int PHONE_SERVICE_RECENT_LIST = HEADER_ID_START
            + 121;
    /**
     * Log id for PHONE_SERVICE_CALLSTATE_MGR_SEND_AUTO_REPLY_DEVICE_DATA
     */
    public static final int PHONE_SERVICE_CALL_STATE_MGR_SEND_AUTO_REPLY_DEVICE_DATA_NULL = HEADER_ID_START
            + 122;

    /**
     * Log id for PHONE_SERVICE_CONNECTION_STATUS
     */
    public static final int PHONE_SERVICE_CONNECTION_STATUS = HEADER_ID_START
            + 123;

    /**
     * Log id for PHONE_SERVICE_DEFAULT_CASE_HANDLED
     */
    public static final int PHONE_SERVICE_DEFAULT_CASE_HANDLED = HEADER_ID_START
            + 124;

    /**
     * Log id for PHONE_SERVICE_MAP_IS_EMPTY
     */
    public static final int PHONE_SERVICE_MAP_IS_EMPTY = HEADER_ID_START
            + 125;

    /**
     * Log id for PHONE_SERVICE_REMOVED_DEVICE_FROM_RECENT_HASHMAP
     */
    public static final int PHONE_SERVICE_REMOVED_DEVICE_FROM_RECENT_HASHMAP = HEADER_ID_START
            + 126;


    /**
     * Log id for PHONE_SERVICE_UPDATION_ONGOING
     */
    public static final int PHONE_SERVICE_UPDATION_ONGOING = HEADER_ID_START
            + 128;
    /**
     * Log id for PHONE_SERVICE_RECENT_LIST_SIZE
     */
    public static final int PHONE_SERVICE_RECENT_LIST_SIZE = HEADER_ID_START
            + 129;

    /**
     * Log id for PHONE_SERVICE_UPDATION_COMPLETED
     */
    public static final int PHONE_SERVICE_UPDATION_COMPLETED = HEADER_ID_START
            + 130;

    /**
     * Log id for PHONE_SERVICE_CREATE_TABLE_RECENT_CALL_LOG
     */
    public static final int PHONE_SERVICE_CREATE_TABLE_RECENT_CALL_LOG = HEADER_ID_START
            + 131;

    /**
     * Log id for PHONE_SERVICE_SQLITE_DATABASE_IS_NULL
     */
    public static final int PHONE_SERVICE_SQLITE_DATABASE_IS_NULL = HEADER_ID_START
            + 132;

    /**
     * Log id for PHONE_SERVICE_COUNT
     */
    public static final int PHONE_SERVICE_COUNT = HEADER_ID_START
            + 133;

    /**
     * Log id for PHONE_SERVICE_DATA_INSERTION_FAILED
     */
    public static final int PHONE_SERVICE_DATA_INSERTION_FAILED = HEADER_ID_START
            + 134;

    /**
     * Log id for PHONE_SERVICE_DATA_INSERTION_SUCCESSFUL
     */
    public static final int PHONE_SERVICE_DATA_INSERTION_SUCCESSFUL = HEADER_ID_START
            + 135;

    /**
     * Log id for PHONE_SERVICE_SELECT_COLUMNS
     */
    public static final int PHONE_SERVICE_SELECT_COLUMNS = HEADER_ID_START
            + 136;

    /**
     * Log id for PHONE_SERVICE_GROUP_BY_COLUMNS
     */
    public static final int PHONE_SERVICE_GROUP_BY_COLUMNS = HEADER_ID_START
            + 137;

    /**
     * Log id for PHONE_SERVICE_CALL_LOG_CURSOR_LOADER
     */
    public static final int PHONE_SERVICE_CALL_LOG_CURSOR_LOADER = HEADER_ID_START
            + 138;

    /**
     * Log id for PHONE_SERVICE_ACCOUNT
     */
    public static final int PHONE_SERVICE_ACCOUNT = HEADER_ID_START
            + 139;

    /**
     * Log id for PHONE_SERVICE_SELECTION_BUILDER
     */
    public static final int PHONE_SERVICE_SELECTION_BUILDER = HEADER_ID_START
            + 140;

    /**
     * Log id for PHONE_SERVICE_ACCOUNT_HASHCODE
     */
    public static final int PHONE_SERVICE_ACCOUNT_HASHCODE = HEADER_ID_START
            + 141;


    /**
     * Log id for PHONE_SERVICE_CONTENT_RESOLVER_NULL
     */
    public static final int PHONE_SERVICE_CONTENT_RESOLVER_NULL = HEADER_ID_START
            + 143;

    /**
     * Log id for PHONE_SERVICE_URI
     */
    public static final int PHONE_SERVICE_URI = HEADER_ID_START
            + 144;

    /**
     * Log id for PHONE_SERVICE_CALL_NUMBER
     */
    public static final int PS_CALL_NUMBER = HEADER_ID_START
            + 145;

    /**
     * Log id for PHONE_SERVICE_CONTACT_DETAILS_NAME
     */
    public static final int PHONE_SERVICE_CONTACT_DETAILS_NAME = HEADER_ID_START
            + 146;

    /**
     * Log id for PHONE_SERVICE_CONTACT_DETAILS_CACHE_IS_INVALID
     */
    public static final int PHONE_SERVICE_CONTACT_DETAILS_CACHE_IS_INVALID = HEADER_ID_START
            + 147;
    /**
     * Log id for PHONE_SERVICE_CONTACT_DETAILS
     */
    public static final int PHONE_SERVICE_CONTACT_DETAILS = HEADER_ID_START
            + 148;

    /**
     * Log id for PHONE_SERVICE_CONTACT_DETAILS_CACHE_IS_NULL
     */
    public static final int PHONE_SERVICE_CONTACT_DETAILS_CACHE_IS_NULL = HEADER_ID_START
            + 149;

    /**
     * Log id for PHONE_SERVICE_CONTACT_NUMBER_CACHE_IS_NULL
     */
    public static final int PHONE_SERVICE_CONTACT_NUMBER_CACHE_IS_NULL = HEADER_ID_START
            + 150;

    /**
     * Log id for PHONE_SERVICE_RECENT_DATE_TIMES
     */
    public static final int PHONE_SERVICE_RECENT_DATE_TIMES = HEADER_ID_START
            + 151;


    /**
     * Log id for PHONE_SERVICE_IS_EMPTY
     */
    public static final int PHONE_SERVICE_IS_EMPTY = HEADER_ID_START
            + 156;

    /**
     * Log id for PHONE_SERVICE_CONTACT_ID
     */
    public static final int PHONE_SERVICE_CONTACT_ID = HEADER_ID_START
            + 157;

    /**
     * Log id for PHONE_SERVICE_CONTACT_NUMBER_SIZE
     */
    public static final int PHONE_SERVICE_CONTACT_NUMBER_SIZE = HEADER_ID_START
            + 158;

    /**
     * Log id for PHONE_SERVICE_DRIVER_DISTRACTION_MANAGER_PARAMETERISED_CONSTRUCTOR_GET_INSTANCE
     */
    public static final int PHONE_SERVICE_DRIVER_DISTRACTION_MANAGER_PARAMETERISED_CONSTRUCTOR_GET_INSTANCE
            = HEADER_ID_START + 162;

    /**
     * Log id for PHONE_SERVICE_EMERGENCY_NUMBERS
     */
    public static final int PHONE_SERVICE_EMERGENCY_NUMBERS = HEADER_ID_START
            + 163;

    /**
     * Log id for PHONE_SERVICE_FAVORITE_CONTACT_IS_NULL
     */
    public static final int PHONE_SERVICE_FAVORITE_CONTACT_IS_NULL = HEADER_ID_START
            + 164;

    /**
     * Log id for PHONE_SERVICE_UNHANDLED_TASK_IN_FAVORITE_CONTACTS
     */
    public static final int PHONE_SERVICE_UNHANDLED_TASK_IN_FAVORITE_CONTACTS = HEADER_ID_START
            + 165;

    /**
     * Log id for PHONE_SERVICE_IPC_MANAGER_SERVICE_BINDING_SUCCESS
     */
    public static final int PHONE_SERVICE_IPC_MANAGER_SERVICE_BINDING_SUCCESS = HEADER_ID_START
            + 166;

    /**
     * Log id for PHONE_SERVICE_IPC_MANAGER_SERVICE_BINDING_FAILED
     */
    public static final int PHONE_SERVICE_IPC_MANAGER_SERVICE_BINDING_FAILED = HEADER_ID_START
            + 167;

    /**
     * Log id for PHONE_SERVICE_SINSTANCE_IS_NOT_NULL
     */
    public static final int PHONE_SERVICE_SINSTANCE_IS_NOT_NULL = HEADER_ID_START
            + 168;

    /**
     * Log id for PHONE_SERVICE_IPC_SERVICE_CONNECTED
     */
    public static final int PHONE_SERVICE_IPC_SERVICE_CONNECTED = HEADER_ID_START
            + 169;
    /**
     * Log id for PHONE_SERVICE_IPC_SERVICE_DISCONNECTED
     */
    public static final int PHONE_SERVICE_IPC_SERVICE_DISCONNECTED = HEADER_ID_START
            + 173;



    /**
     * Log id for PHONE_SERVICE_INVALID_CALL_STATUS
     */
    public static final int PHONE_SERVICE_INVALID_CALL_STATUS = HEADER_ID_START
            + 176;


    /**
     * Log id for PHONE_SERVICE_IPC_MANAGER_SERVICE_INTERFACE_IS_NULL
     */
    public static final int PHONE_SERVICE_IPC_MANAGER_SERVICE_INTERFACE_IS_NULL = HEADER_ID_START
            + 178;

    /**
     * Log id for PHONE_SERVICE_PHONE_CONNECTION_STATUS
     */
    public static final int PHONE_SERVICE_PHONE_CONNECTION_STATUS = HEADER_ID_START
            + 179;


    /**
     * Log id for PHONE_SERVICE_NOTIFICATION_FOR_PHONE_DISCONNECTED
     */
    public static final int PHONE_SERVICE_NOTIFICATION_FOR_PHONE_DISCONNECTED = HEADER_ID_START
            + 181;

    /**
     * Log id for PHONE_SERVICE_FAILURE_OCCURED
     */
    public static final int PHONE_SERVICE_FAILURE_OCCURED = HEADER_ID_START
            + 182;

    /**
     * Log id for PHONE_SERVICE_MISPHONEREPETITION
     */
    public static final int PHONE_SERVICE_MISPHONEREPETITION = HEADER_ID_START
            + 183;

    /**
     * Log id for PHONE_SERVICE_DEFAULT_PHONE_REPETITION_VALUE
     */
    public static final int PHONE_SERVICE_DEFAULT_PHONE_REPETITION_VALUE = HEADER_ID_START
            + 184;
    /**
     * Log id for PHONE_SERVICE_BIND_SUCCESSFUL
     */
    public static final int PHONE_SERVICE_BIND_SUCCESSFUL = HEADER_ID_START
            + 185;

    /**
     * Log id for PHONE_SERVICE_BIND_UNSUCCESSFUL
     */
    public static final int PHONE_SERVICE_BIND_UNSUCCESSFUL = HEADER_ID_START
            + 186;

    /**
     * Log id for PHONE_SERVICE_GET_PERSONAL_ACT_URL
     */
    public static final int PHONE_SERVICE_GET_PERSONAL_ACT_URL = HEADER_ID_START
            + 187;
    /**
     * Log id for PHONE_SERVICE_GET_EMERGENCY_DATA
     */
    public static final int PHONE_SERVICE_GET_EMERGENCY_DATA = HEADER_ID_START
            + 188;
    /**
     * Log id for PHONE_SERVICE_GET_EMERGENCY_DATA_NULL
     */
    public static final int PHONE_SERVICE_GET_EMERGENCY_DATA_NULL = HEADER_ID_START
            + 189;

    /**
     * Log id for PHONE_SERVICE_GET_PERSONAL_ACCOUNT_CURSOR_NULL
     */
    public static final int PHONE_SERVICE_GET_PERSONAL_ACCOUNT_CURSOR_NULL = HEADER_ID_START
            + 190;

    /**
     * Log id for PHONE_SERVICE_GET_CONTENT_RESOLVER_NULL
     */
    public static final int PHONE_SERVICE_GET_CONTENT_RESOLVER_NULL = HEADER_ID_START
            + 191;

    /**
     * Log id for PHONE_SERVICE_DATA_UPDATE_FAILED
     */
    public static final int PHONE_SERVICE_DATA_UPDATE_FAILED = HEADER_ID_START
            + 192;

    /**
     * Log id for PHONE_SERVICE_DATA_UPDATE_SUCCESSFUL
     */
    public static final int PHONE_SERVICE_DATA_UPDATE_SUCCESSFUL = HEADER_ID_START
            + 193;

    /**
     * Log id for PHONE_SERVICE_LENGTH
     */
    public static final int PHONE_SERVICE_LENGTH = HEADER_ID_START
            + 194;

    /**
     * Log id for PHONE_SERVICE_EMERGENCY_STRING
     */
    public static final int PHONE_SERVICE_EMERGENCY_STRING = HEADER_ID_START
            + 195;

    /**
     * Log id for PHONE_SERVICE_JSON_ARRAY_SIZE
     */
    public static final int PHONE_SERVICE_JSON_ARRAY_SIZE = HEADER_ID_START
            + 196;

    /**
     * Log id for PHONE_SERVICE_FAVORITE_LIST_SIZE
     */
    public static final int PHONE_SERVICE_FAVORITE_LIST_SIZE = HEADER_ID_START
            + 197;

    /**
     * Log id for PHONE_SERVICE_JSON_ARRAY_NULL
     */
    public static final int PHONE_SERVICE_JSON_ARRAY_NULL = HEADER_ID_START
            + 198;

    /**
     * Log id for PHONE_SERVICE_FAVORITE_DATA_NULL
     */
    public static final int PHONE_SERVICE_FAVORITE_DATA_NULL = HEADER_ID_START
            + 199;

    /**
     * Log id for PHONE_SERVICE_NOTIFY_PERSONAL_ACCOUNT_CHANGE
     */
    public static final int PHONE_SERVICE_NOTIFY_PERSONAL_ACCOUNT_CHANGE = HEADER_ID_START
            + 200;


    /**
     * Log id for PHONE_SERVICE_INSTANCE_NULL
     */
    public static final int PHONE_SERVICE_INSTANCE_NULL = HEADER_ID_START
            + 201;

    /**
     * Log id for PHONE_SERVICE_TUNE_SCROLL
     */
    public static final int PHONE_SERVICE_TUNE_SCROLL = HEADER_ID_START
            + 202;

    /**
     * Log id for PHONE_SERVICE_INVALID_KEY
     */
    public static final int PHONE_SERVICE_INVALID_KEY = HEADER_ID_START
            + 203;

    /**
     * Log id for PHONE_SERVICE_MLISTENER_IS_NULL
     */
    public static final int PHONE_SERVICE_MLISTENER_IS_NULL = HEADER_ID_START
            + 204;

    /**
     * Log id for PHONE_SERVICE_KEY
     */
    public static final int PHONE_SERVICE_KEY = HEADER_ID_START
            + 205;

    /**
     * Log id for PHONE_SERVICE_PHONE_ANSWER
     */
    public static final int PHONE_SERVICE_PHONE_ANSWER = HEADER_ID_START
            + 206;

    /**
     * Log id for PHONE_SERVICE_VOICE_RECOGNIZATION
     */
    public static final int PHONE_SERVICE_VOICE_RECOGNIZATION = HEADER_ID_START
            + 207;

    /**
     * Log id for PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_OBJECT_IS_NULL
     */
    public static final int PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_OBJECT_IS_NULL = HEADER_ID_START
            + 208;
    /**
     * Log id for PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_IS_INITIALIZED
     */
    public static final int PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_TELECOM_CALL_ID = HEADER_ID_START
            + 209;
    /**
     * Log id for PHONE_SERVICE_EXT_SRV_MANAGER_OBJECT_IS_NULL
     */
    public static final int PHONE_SERVICE_EXT_SRV_MANAGER_OBJECT_IS_NULL = HEADER_ID_START
            + 210;

    /**
     * Log id for PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_SUBSCRIBED
     */
    public static final int PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_SUBSCRIBED = HEADER_ID_START
            + 211;

    /**
     * Log id for PHONE_SERVICE_STOP_PROCESSING_COMPLETE_DONE
     */
    public static final int PHONE_SERVICE_STOP_PROCESSING_COMPLETE_DONE = HEADER_ID_START
            + 212;
    /**
     * Log id for PHONE_SERVICE_NOTIFY_START_COMPLETE_DONE
     */
    public static final int PHONE_SERVICE_NOTIFY_START_COMPLETE_DONE = HEADER_ID_START
            + 213;

    /**
     * Log id for PHONE_SERVICE_IGNITION_STATUS
     */
    public static final int PHONE_SERVICE_IGNITION_STATUS = HEADER_ID_START
            + 214;

    /**
     * Log id for PHONE_SERVICE_MIPC_PHONE_SERVICE_MANAGER_NULL
     */
    public static final int PHONE_SERVICE_MIPC_PHONE_SERVICE_MANAGER_NULL = HEADER_ID_START
            + 215;

    /**
     * Log id for PHONE_SERVICE_DIAL_CALLED_ON
     */
    public static final int PHONE_SERVICE_DIAL_CALLED_ON = HEADER_ID_START
            + 216;

    /**
     * Log id for PHONE_SERVICE_DIGIT
     */
    public static final int PHONE_SERVICE_DIGIT = HEADER_ID_START
            + 217;

    /**
     * Log id for PHONE_SERVICE_TOWING_NUMBER
     */
    public static final int PHONE_SERVICE_TOWING_NUMBER = HEADER_ID_START
            + 218;

    /**
     * Log id for PHONE_SERVICE_UPDATE_NOT_NEEDED
     */
    public static final int PHONE_SERVICE_UPDATE_NOT_NEEDED = HEADER_ID_START
            + 219;

    /**
     * Log id for PHONE_SERVICE_PROXY_MARKET_AREA
     */
    public static final int PHONE_SERVICE_PROXY_MARKET_AREA = HEADER_ID_START
            + 220;


    /**
     * Log id for PHONE_SERVICE_RESTRICTION_STATE
     */
    public static final int PHONE_SERVICE_RESTRICTION_STATE = HEADER_ID_START
            + 222;

    /**
     * Log id for PHONE_SERVICE_GET_JUDGEMENT_STATE_IS_INVALID
     */
    public static final int PHONE_SERVICE_GET_JUDGEMENT_STATE_IS_INVALID = HEADER_ID_START
            + 223;

    /**
     * Log id for PHONE_SERVICE_REGISTERING_EXTERNAL_INPUT_KEY
     */
    public static final int PHONE_SERVICE_REGISTERING_EXTERNAL_INPUT_KEY = HEADER_ID_START
            + 224;
    /**
     * Log id for PHONE_SERVICE_UNREGISTERING_EXTERNAL_INPUT_KEY
     */
    public static final int PHONE_SERVICE_UNREGISTERING_EXTERNAL_INPUT_KEY = HEADER_ID_START
            + 225;

    /**
     * Log id for PHONE_SERVICE_AUDIO_MANAGER_INSTANCE_IS_NULL
     */
    public static final int PHONE_SERVICE_AUDIO_MANAGER_INSTANCE_IS_NULL = HEADER_ID_START
            + 226;

    /**
     * Log id for PHONE_SERVICE_PERFORM_ON_USER_CONNECT_ACTION_DEVICE_ID
     */
    public static final int PHONE_SERVICE_PERFORM_ON_USER_CONNECT_ACTION_DEVICE_ID = HEADER_ID_START
            + 227;

    /**
     * Log id for PHONE_SERVICE_IS_CHECK_DEVICE_ID_FALSE
     */
    public static final int PHONE_SERVICE_IS_CHECK_DEVICE_ID_FALSE = HEADER_ID_START
            + 228;

    /**
     * Log id for PHONE_SERVICE_M_USER_SELECTED_DEVICES
     */
    public static final int PHONE_SERVICE_M_USER_SELECTED_DEVICES = HEADER_ID_START
            + 229;

    /**
     * Log id for PHONE_SERVICE_M_AUTOCONNECTED_DEVICE_ID
     */
    public static final int PHONE_SERVICE_M_AUTOCONNECTED_DEVICE_ID = HEADER_ID_START
            + 230;

    /**
     * Log id for PHONE_SERVICE_NOTIFY_CALL_STATUS
     */
    public static final int PHONE_SERVICE_NOTIFY_CALL_STATUS = HEADER_ID_START
            + 231;
    /**
     * Log id for PHONE_SERVICE_NOTIFY_MUTE_STATUS
     */
    public static final int PS_CSM_UPDATE_CALL_LIST_CALL_ID = HEADER_ID_START
            + 232;
    /**
     * Log id for PHONE_SERVICE_NOTIFY_VOICE_RECOGNIZATION_CHANGE
     */
    public static final int PS_CSM_CREATE_CALL_DATA_OBJECT_TELECOM_CALL_ID = HEADER_ID_START
            + 233;

    /**
     * Log id for PHONE_SERVICE_UNHANDLED_NOTIFICATION_TYPE
     */
    public static final int PHONE_SERVICE_UNHANDLED_NOTIFICATION_TYPE = HEADER_ID_START
            + 237;

    /**
     * Log id for PHONE_SERVICE_M_CALLBACK_NULL
     */
    public static final int PHONE_SERVICE_M_CALLBACK_NULL = HEADER_ID_START
            + 238;

    /**
     * Log id for PHONE_SERVICE_PROFILE
     */
    public static final int PHONE_SERVICE_PROFILE = HEADER_ID_START
            + 239;


    /**
     * Log id for PHONE_SERVICE_M_MEDIA_CALLBACK_NULL
     */
    public static final int PHONE_SERVICE_ONSCROLL_LEFT = HEADER_ID_START
            + 242;
    /**
     * Log id for PHONE_SERVICE_ONSCROLL_RIGHT
     */
    public static final int PHONE_SERVICE_ONSCROLL_RIGHT = HEADER_ID_START
            + 243;


    /**
     * Log id for PHONE_SERVICE_PROXY_COUNTRY_CODE
     */
    public static final int PHONE_SERVICE_PROXY_COUNTRY_CODE = HEADER_ID_START
            + 244;

    /**
     * Log id for PHONE_SERVICE_REJECTED_CALL_VIA_HARD_BUTTON_PRESS
     */
    public static final int PHONE_SERVICE_REJECTED_CALL_VIA_HARD_BUTTON_PRESS = HEADER_ID_START
            + 246;

    /**
     * Log id for PHONE_SERVICE_HAS_INCOMING_CALL
     */
    public static final int PHONE_SERVICE_HAS_INCOMING_CALL = HEADER_ID_START
            + 247;

    /**
     * Log id for PHONE_SERVICE_BLUETOOTH_DEVICE_NULL
     */
    public static final int PHONE_SERVICE_BLUETOOTH_DEVICE_NULL = HEADER_ID_START
            + 248;

    /**
     * Log id for PHONE_SERVICE_DOWNLOAD_STATE
     */
    public static final int PHONE_SERVICE_DOWNLOAD_STATE = HEADER_ID_START
            + 249;

    /**
     * Log id for PHONE_SERVICE_INVALID_DOWNLOAD_STATE
     */
    public static final int PHONE_SERVICE_INVALID_DOWNLOAD_STATE = HEADER_ID_START
            + 250;
    /**
     * Log id for PHONE_SERVICE_INVALID_PROFILE_TYPE
     */
    public static final int PHONE_SERVICE_INVALID_PROFILE_TYPE = HEADER_ID_START
            + 251;

    /**
     * Log id for PHONE_SERVICE_EXTRAS
     */
    public static final int PHONE_SERVICE_EXTRAS = HEADER_ID_START
            + 252;

    /**
     * Log id for PHONE_SERVICE_SYSTEM_CURRENT_TIME
     */
    public static final int PHONE_SERVICE_SYSTEM_CURRENT_TIME = HEADER_ID_START
            + 253;
    /**
     * Log id for PHONE_SERVICE_M_START_TIME
     */
    public static final int PHONE_SERVICE_M_START_TIME = HEADER_ID_START
            + 254;
    /**
     * Log id for PHONE_SERVICE_M_START_DURATION
     */
    public static final int PHONE_SERVICE_M_START_DURATION = HEADER_ID_START
            + 255;
    /**
     * Log id for PS_CSM_CREATE_CALL_DATA_OBJECT_FROM_CALL_CALL_ID
     */
    public static final int PS_CSM_CREATE_CALL_DATA_OBJECT_FROM_CALL_CALL_ID = HEADER_ID_START
            + 256;

    /**
     * Log id for PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_CALL_ID
     */
    public static final int PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_CALL_ID = HEADER_ID_START
            + 257;

    /**
     * Log id for PHONE_SERVICE_CALL_ID
     */
    public static final int PHONE_SERVICE_CALL_ID = HEADER_ID_START
            + 258;

    /**
     * Log id for PHONE_SERVICE_CALL_DATA_INCOMING_CHECK
     */
    public static final int PS_CALL_DATA_INCOMING_CHECK = HEADER_ID_START
            + 259;

    /**
     * Log id for PHONE_SERVICE_M_LAST_INCOMING_CALL_ID
     */
    public static final int PHONE_SERVICE_M_LAST_INCOMING_CALL_ID = HEADER_ID_START
            + 260;

    /**
     * Log id for PHONE_SERVICE_HAS_PARENT
     */
    public static final int PHONE_SERVICE_HAS_PARENT = HEADER_ID_START
            + 261;

    /**
     * Log id for PHONE_SERVICE_HAS_CHILDREN
     */
    public static final int PHONE_SERVICE_HAS_CHILDREN = HEADER_ID_START
            + 262;
    /**
     * Log id for PHONE_SERVICE_CONFERENCE
     */
    public static final int PHONE_SERVICE_CONFERENCE = HEADER_ID_START
            + 263;

    /**
     * Log id for PHONE_SERVICE_CAN_CONFERENCE
     */
    public static final int PHONE_SERVICE_CAN_CONFERENCE = HEADER_ID_START
            + 264;
    /**
     * Log id for PHONE_SERVICE_CALL_DATA_LIST_SIZE
     */
    public static final int PHONE_SERVICE_CALL_DATA_LIST_SIZE = HEADER_ID_START
            + 265;
    /**
     * Log id for PHONE_SERVICE_READ_PHONE_STATE_PERMISSION
     */
    public static final int PHONE_SERVICE_READ_PHONE_STATE_PERMISSION = HEADER_ID_START
            + 266;

    /**
     * Log id for PHONE_SERVICE_CALL_STATE_PERMISSION
     */
    public static final int PHONE_SERVICE_CALL_STATE_PERMISSION = HEADER_ID_START
            + 267;

    /**
     * Log id for PS_CSM_UPDATE_AUDIO_STATUS_MAP_AUDIO_CHANGED
     */
    public static final int PS_CSM_UPDATE_AUDIO_STATUS_MAP_AUDIO_CHANGED = HEADER_ID_START
            + 268;

    /**
     * Log id for PHONE_SERVICE_CURRENT_ACTIVE_CALL_ID
     */
    public static final int PHONE_SERVICE_CURRENT_ACTIVE_CALL_ID = HEADER_ID_START
            + 269;
    /**
     * Log id for PHONE_SERVICE_IS_CONNECTED
     */
    public static final int PHONE_SERVICE_IS_CONNECTED = HEADER_ID_START
            + 270;

    /**
     * Log id for PHONE_SERVICE_PRIORITY
     */
    public static final int PHONE_SERVICE_PRIORITY = HEADER_ID_START
            + 271;

    /**
     * Log id for PHONE_SERVICE_VEHICLE_POWER_SERVICE_LISTENER_OBJECT_IS_NULL
     */
    public static final int PHONE_SERVICE_VEHICLE_POWER_SERVICE_LISTENER_OBJECT_IS_NULL = HEADER_ID_START
            + 272;

    /**
     * Log id for PHONE_SERVICE_BROADCAST_COUNT
     */
    public static final int PHONE_SERVICE_BROADCAST_COUNT = HEADER_ID_START
            + 273;

    /**
     * Log id for PHONE_SERVICE_NOTIFY_RESTRICTION_STATE_CHANGED
     */
    public static final int PHONE_SERVICE_NOTIFY_RESTRICTION_STATE_CHANGED = HEADER_ID_START
            + 274;

    /**
     * Log id for PHONE_SERVICE_VEHICLE_BROADCAST_COUNT
     */
    public static final int PHONE_SERVICE_VEHICLE_BROADCAST_COUNT = HEADER_ID_START
            + 275;


    /**
     * Log id for PHONE_SERVICE_REASON_INFO_ACTIVE_INFORMATIONS
     */
    public static final int PHONE_SERVICE_REASON_INFO_ACTIVE_INFORMATIONS = HEADER_ID_START
            + 278;

    /**
     * Log id for PHONE_SERVICE_ONSTART_COMMAND
     */
    public static final int PHONE_SERVICE_ONSTART_COMMAND = HEADER_ID_START
            + 279;

    /**
     * Log id for PHONE_SERVICE_VERSION
     */
    public static final int PHONE_SERVICE_VERSION = HEADER_ID_START
            + 280;

    /**
     * Log id for PHONE_SERVICE_EXTENDED_SERVICE_MANAGER_BINDED_FAILED
     */
    public static final int PHONE_SERVICE_EXTENDED_SERVICE_MANAGER_BINDED_FAILED = HEADER_ID_START
            + 281;

    /**
     * Log id for PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_SIGNAL_BINDER
     */
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_SIGNAL_BINDER = HEADER_ID_START
            + 282;

    /**
     * Log id for PHONE_SERVICE_AUDIO_SIGNAL_BINDER_NULL
     */
    public static final int PHONE_SERVICE_AUDIO_SIGNAL_BINDER_NULL = HEADER_ID_START
            + 283;

    /**
     * Log id for PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_MODE_BINDER
     */
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_MODE_BINDER = HEADER_ID_START
            + 284;
    /**
     * Log id for PHONE_SERVICE_AUDIO_MODE_BINDER_NULL
     */
    public static final int PHONE_SERVICE_AUDIO_MODE_BINDER_NULL = HEADER_ID_START
            + 285;

    /**
     * Log id for PHONE_SERVICE_CONNECTING_TO_THE_VEHICLE_CONFIG_MANAGER
     */
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_VEHICLE_CONFIG_MANAGER = HEADER_ID_START
            + 286;

    /**
     * Log id for PHONE_SERVICE_COULD_NOT_CONNECT_TO_THE_VEHICLE_CONFIG_MANAGER
     */
    public static final int PHONE_SERVICE_COULD_NOT_CONNECT_TO_THE_VEHICLE_CONFIG_MANAGER = HEADER_ID_START
            + 287;

    /**
     * Log id for PHONE_SERVICE_CONNECTED_TO_THE_VEHICLE_CONFIG_MANAGER
     */
    public static final int PHONE_SERVICE_CONNECTED_TO_THE_VEHICLE_CONFIG_MANAGER = HEADER_ID_START
            + 288;

    /**
     * Log id for PHONE_SERVICE_CONNECTING_TO_THE_EXTERNAL_INPUT_KEY_MANAGER
     */
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_EXTERNAL_INPUT_KEY_MANAGER = HEADER_ID_START
            + 289;

    /**
     * Log id for PHONE_SERVICE_CONNECTED_TO_THE_EXTERNAL_INPUT_KEY_MANAGER
     */
    public static final int PHONE_SERVICE_CONNECTED_TO_THE_EXTERNAL_INPUT_KEY_MANAGER = HEADER_ID_START
            + 290;

    /**
     * Log id for PHONE_SERVICE_EXTERNAL_INPUT_KEY_MANAGER_NULL
     */
    public static final int PHONE_SERVICE_EXTERNAL_INPUT_KEY_MANAGER_NULL = HEADER_ID_START
            + 291;
    /**
     * Log id for PHONE_SERVICE_CONNECTING_TO_THE_DD_CONTROL_SERVICE_MANAGER
     */
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_DD_CONTROL_SERVICE_MANAGER = HEADER_ID_START
            + 292;

    /**
     * Log id for PHONE_SERVICE_DD_SERVICE_MANAGER_BINDER_NULL
     */
    public static final int PHONE_SERVICE_DD_SERVICE_MANAGER_BINDER_NULL = HEADER_ID_START
            + 293;

    /**
     * Log id for PHONE_SERVICE_CONNECTED_TO_THE_DD_CONTROL_SERVICE_MANAGER
     */
    public static final int PHONE_SERVICE_CONNECTED_TO_THE_DD_CONTROL_SERVICE_MANAGER = HEADER_ID_START
            + 294;

    /**
     * Log id for PHONE_SERVICE_ONAPPSTART_INVOKED
     */
    public static final int PHONE_SERVICE_ONAPPSTART_INVOKED = HEADER_ID_START
            + 295;

    /**
     * Log id for PHONE_SERVICE_ONAPPRESTART_INVOKED
     */
    public static final int PHONE_SERVICE_ONAPPRESTART_INVOKED = HEADER_ID_START
            + 296;
    /**
     * Log id for PHONE_SERVICE_ONAPPSTOP_INVOKED
     */
    public static final int PHONE_SERVICE_ONAPPSTOP_INVOKED = HEADER_ID_START
            + 297;
    /**
     * Log id for PHONE_SERVICE_ONAPPRESUME_INVOKED
     */
    public static final int PHONE_SERVICE_ONAPPRESUME_INVOKED = HEADER_ID_START
            + 298;


    /**
     * Log id for PHONE_SERVICE_PROFILE_PROXY_FOR_HFP
     */
    public static final int PHONE_SERVICE_BLURTOOTH_HEADSET_MANAGER_PROFILE_PROXY_EXCEPTION = HEADER_ID_START
            + 301;

    /**
     * Log id for PHONE_SERVICE_CALL_DATA get call number
     */
    public static final int PS_CALL_DATA_GET_CALL_NUMBER = HEADER_ID_START
            + 302;

    /**
     * Log id for Phone service Manager  onHangupHardKeyPress call data
     */
    public static final int PHONE_SERVICE_PSM_ON_HANGUP_HKP_CALL_DATA = HEADER_ID_START
            + 303;

    /**
     * Log id for CallStateMananger  getCallListForHmi callData
     */
    public static final int PHONE_SERVICE_CSM_GET_CALL_LIST_FOR_HMI_CALL_DATA = HEADER_ID_START
            + 304;

    /**
     * Log id for isCallAvailableOnBothPhones  getCallListForHmi callData
     */
    public static final int PHONE_SERVICE_CSM_IS_CALL_AVILABLE_IN_TWO_PHONE_CALL_DATA = HEADER_ID_START
            + 305;

    /**
     * Log id for RecentCallManager  notifyPbapProfileStatusChanged callData
     */
    public static final int PHONE_SERVICE_RCM_IS_CALL_AVILABLE_IN_TWO_PHONE_CALL_DATA = HEADER_ID_START
            + 306;

    /**
     * Log id for PhoneServiceManager performOnUserConnectAction param deviceId
     */
    public static final int PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_DEVICE_ID = HEADER_ID_START
            + 307;

    /**
     * Log id for PhoneServiceManager performOnUserConnectAction param status
     */
    public static final int PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_STATUS = HEADER_ID_START
            + 308;

    public static final int PS_PSM_GET_DEVICE_DATA_DEVICE_ID = HEADER_ID_START
            + 309;

    public static final int PS_PSM_GET_HFP_CONN_STATUS_DEVICE_ID = HEADER_ID_START
            + 310;

    public static final int PS_CSM_GET_DEVICE_DATA_FROM_CALL_DEVICE_ID = HEADER_ID_START
            + 311;

    public static final int PS_CSM_BROADCAST_MSG_INTNET_DEVICE_ID = HEADER_ID_START
            + 312;

    public static final int PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_DEVICE_ID = HEADER_ID_START
            + 313;

    public static final int PS_CSM_REMOVE_CALL_DATA_OF_DISCONNECTED_DEVICE_DEVICEDATA_DEVICE_ID = HEADER_ID_START
            + 314;

    public static final int PS_CSM_CREATE_CALL_DATA_OBJECT_FROM_CALL_DEVICE_ID = HEADER_ID_START
            + 315;

    public static final int PS_CSM_IS_DEVICE_CONNECTED_DEVICE_ID = HEADER_ID_START
            + 316;

    public static final int PS_RCM_UPDATE_RECENT_LIST_DEVICE_ID = HEADER_ID_START
            + 318;

    public static final int PS_RCM_NOTIFY_DOWNLOAD_STATE_CHANGE_DEVICE_ID = HEADER_ID_START
            + 319;

    public static final int PS_RCM_GET_RECENT_DATA_DEVICE_ID = HEADER_ID_START
            + 320;

    public static final int PS_RCM_DO_IN_BACKGROUND_DEVICE_ID = HEADER_ID_START
            + 321;

    public static final int PS_RCM_ON_POST_EXECUTE_DEVICE_ID = HEADER_ID_START
            + 322;

    public static final int PS_RCM_GET_RECENT_LIST_COUNT_DEVICE_ID = HEADER_ID_START
            + 323;

    public static final int PS_RCM_GET_RECENT_CALL_LOG_LIST_DEVICE_ID = HEADER_ID_START
            + 324;

    public static final int PS_RCM_DELETE_RECENT_DATA_DEVICE_ID = HEADER_ID_START
            + 325;

    public static final int PS_RLPM_INSERT_RECENT_DATA_DEVICE_ID = HEADER_ID_START
            + 326;

    public static final int PS_RLPM_INSERT_RECENT_DATA_FROM_DB_DEVICE_ID = HEADER_ID_START
            + 327;

    public static final int PS_RDBH_DELETE_RECENT_DATA_DEVICE_ID = HEADER_ID_START
            + 328;

    public static final int PS_RDBH_GET_RECENT_GROUP_BY_DATA_DEVICE_ID = HEADER_ID_START
            + 329;


    public static final int PS_PSM_SET_EMERGENCY_NUMBERS_JSON_EXCEPTION_OBJ = HEADER_ID_START
            + 330;

    public static final int PS_PSM_IS_ACTIVE_CALL_AVAILABLE_ILLEGAL_ARGU_EXCEPTION = HEADER_ID_START
            + 331;

    public static final int PS_CSM_GET_DEVICE_DATA_FROM_CALL_DEVICE_ID_NULL = HEADER_ID_START
            + 332;

    public static final int PS_START_VOICE_RECOGNITION_DEVICE_ID_NULL = HEADER_ID_START
            + 333;

    public static final int PS_RCM_GET_RECENTS_LIST_DEVICE_ID_NULL = HEADER_ID_START
            + 334;

    public static final int PS_RCM_GET_RECENT_HASH_MAP_COUNT_DEVICE_ID_NULL = HEADER_ID_START
            + 335;


    public static final int PS_RCM_ON_DEVICE_DATA_STATUS_CHANGED_DEVICE_ID_NULL = HEADER_ID_START
            + 338;

    public static final int PS_PSM_START_VOICE_RECOGNITION = HEADER_ID_START
            + 339;
    public static final int PS_PEIKM_ON_KEY_CB_ACTION = HEADER_ID_START
            + 341;
    public static final int PS_CSM_CREATE_EXPLICIT_FROM_IMPLICIT_INTENT_CONTEXT_NULL = HEADER_ID_START
            + 343;

    public static final int PS_PAM_CONSTRUCTOR_CONTEXT_NULL = HEADER_ID_START
            + 344;

    public static final int PS_RLPM_CONSTRUCTOR_CONTEXT_NULL = HEADER_ID_START
            + 345;

    public static final int PS_PSM_RESET_EMERGENCY_NUMBERS_JSON_EXCEPTION_OBJ = HEADER_ID_START
            + 346;

    public static final int PS_PSM_NOTIFY_PERSONAL_ACCOUNT_CHANGED_JSON_EXCEPTION_OBJ = HEADER_ID_START
            + 347;

    public static final int PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_CALL_DATA_NULL = HEADER_ID_START
            + 348;

    public static final int PS_CSM_IS_GET_CALL_OBJ_FROM_CALL_DATA_NULL = HEADER_ID_START
            + 349;

    public static final int PS_CSM_MANAGE_CALL_DURATION_CALL_DATA_NULL = HEADER_ID_START
            + 350;

    public static final int PS_CSM_MANAGE_CALL_AUDIO_CALL_DATA_NULL = HEADER_ID_START
            + 351;

    public static final int PS_CSM_CHECK_DEVICE_DND_STATUS_CALL_OBJ_NULL = HEADER_ID_START
            + 352;

    public static final int PS_CSM_GET_DEVICE_DATA_FROM_CALL_OBJ_NULL = HEADER_ID_START
            + 353;

    public static final int PS_CSM_UPDATE_CALL_LIST_CALL_OBJ_NULL = HEADER_ID_START
            + 354;

    public static final int PS_CSM_DIAL_DEVICE_ADDRESS = HEADER_ID_START
            + 355;

    public static final int PS_CSM_CREATE_EXPLICIT_FROM_IMPLICIT_NO_RECEIVER_FOUND = HEADER_ID_START
            + 356;


    public static final int PS_RCM_REMOVE_RECENT_DATA_FROM_MAP_DEVICE_DATA_NULL = HEADER_ID_START
            + 358;

    public static final int PS_TCS_ON_CALL_AUDIO_STATE_CHANGED_AUDIO_STATE = HEADER_ID_START
            + 360;

    public static final int PS_CSM_GET_CALL_LIST_FOR_HMI_AUDIO_DATA_MAP = HEADER_ID_START
            + 361;

    public static final int PS_PSM_STOP_VOICE_RECOGNITION = HEADER_ID_START
            + 362;

    public static final int PS_START_VOICE_RECOGNITION_STATUS = HEADER_ID_START
            + 363;

    public static final int PS_STOP_VOICE_RECOGNITION_STATUS = HEADER_ID_START
            + 364;

    public static final int PS_REMOVE_CALLDATA_OF_DISCONNECTED_DEVICE_STATUS = HEADER_ID_START
            + 365;

    public static final int PS_CSM_GET_CALL_STATUS_FOR_CALL_DATA_STATUS = HEADER_ID_START
            + 366;


    public static final int PS_PSM_IS_ACTIVE_CALL_AVAILABLE_CALL_LIST_SIZE = HEADER_ID_START
            + 369;

    public static final int PS_PSM_ON_ANSWER_KEY_PRESS_CALL_LIST_SIZE = HEADER_ID_START
            + 371;

    public static final int PS_PSM_ON_HANGUP_KEY_PRESS_CALL_LIST_SIZE = HEADER_ID_START
            + 372;

    public static final int PS_IPC_NOTIFY_IPC_CALL_STATUS_CALL_LIST_SIZE = HEADER_ID_START
            + 373;

    public static final int PS_CSM_GET_CALL_LIST_FOR_HMI_CALL_LIST_SIZE = HEADER_ID_START
            + 374;

    public static final int PS_CSM_UPDATE_CALL_LIST_SIZE = HEADER_ID_START
            + 375;

    public static final int PS_RCM_UPDATE_RECENT_LIST_CALL_LIST_SIZE = HEADER_ID_START
            + 376;


    public static final int PS_PSM_ON_HANGUP_HARD_KEY_CALL_LIST_NULL = HEADER_ID_START
            + 378;

    public static final int PS_CSM_UPDATE_CALL_LIST_NULL = HEADER_ID_START
            + 379;

    public static final int PS_RCM_UPDATE_RECENT_LIST_CALL_LIST_NULL = HEADER_ID_START
            + 380;

    public static final int PS_CSM_NEW_CALL_DATA_PUT = HEADER_ID_START
            + 381;

    public static final int PS_CSM_NEW_CALL_DATA_CREATE_CALL_DATA_FROM_CALL_WAS_NOT_SUCCESS = HEADER_ID_START
            + 382;

    public static final int PS_CSM_NEW_CALL_DATA_CREATE_CALL_DATA_IS_UPDATED = HEADER_ID_START
            + 383;

    public static final int PS_CSM_DIAL_NUMBER = HEADER_ID_START
            + 384;

    public static final int PS_CSM_GET_NUMBER_FROM_CALL_OBJ_NUMBER = HEADER_ID_START
            + 385;

    public static final int PS_RCL_GET_CONTACT_DETAILS_FROM_NUMBER = HEADER_ID_START
            + 386;

    public static final int PS_CSM_START_CALL_DURATION_TIMER_CALL_DETAILS_IS_NULL = HEADER_ID_START
            + 387;

    public static final int PS_CSM_GET_CALL_STATUS_FOR_CALL_DATA_CALL_STATUS = HEADER_ID_START
            + 388;

    public static final int PS_CSM_MANAGE_CALL_AUDIO_CALL_STATUS = HEADER_ID_START
            + 389;

    public static final int PS_CSM_BROADCAST_CALL_STATUS_CHANGED_CALL_DATA_MAP_SIZE = HEADER_ID_START
            + 390;

    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_LAST_INTERRUPTED_SOURCE_ID = HEADER_ID_START
            + 391;

    public static final int PS_TCS_ON_UNBIND_INTENT_ACTION = HEADER_ID_START
            + 392;

    public static final int PS_TCS_ON_CALL_ADDED_EMPTY_STRING = HEADER_ID_START
            + 393;

    public static final int PS_TCS_ON_CALL_REMOVED_EMPTY_STRING = HEADER_ID_START
            + 394;

    public static final int PS_TCS_ON_CALL_REMOVED_CALLBACK_IS_NULL = HEADER_ID_START
            + 395;

    public static final int PS_RCM_NOTIFY_DOWNLOAD_STSTUS_CHANGED_STATUS_NULL = HEADER_ID_START
            + 396;

    public static final int PS_RCM_REMOVE_RECENT_DATA_FROM_MAP_STATUS_NULL = HEADER_ID_START
            + 397;

    public static final int PS_RCM_GET_RECENT_DATA_STATUS_NULL = HEADER_ID_START
            + 398;

    public static final int PS_RCM_ON_POST_EXECUTE_STATUS_NULL = HEADER_ID_START
            + 399;

    public static final int PS_RCM_NOTIFY_DOWNLOAD_STATE_CHANGE_RECENTS_COUNT = HEADER_ID_START
            + 400;

    public static final int PS_RCM_GET_RECENT_DATA_RECENTS_COUNT = HEADER_ID_START
            + 401;

    public static final int PS_RCM_GET_RECENT_HASH_MAP_COUNT_RECENTS_COUNT = HEADER_ID_START
            + 402;

    public static final int PS_RLPM_GET_RECENTS_LIST_COUNT_RECENTS_COUNT = HEADER_ID_START
            + 403;

    public static final int PS_RCM_GET_RECENT_CALL_LOG_LIST_ACCOUNT = HEADER_ID_START
            + 404;

    public static final int PS_RLPM_GT_RECENTS_CALL_LOG_LIST_SELECTION_BUILDER = HEADER_ID_START
            + 405;

    public static final int PS_RLPM_GT_RECENTS_CALL_LOG_LIST_ACCOUNT_HASHCODE = HEADER_ID_START
            + 406;

    public static final int PS_RCM_GET_RECENT_CALL_LOG_LIST_CURSOR_NULL = HEADER_ID_START
            + 407;


    public static final int PS_RLPM_GET_RECENTS_CALL_LOG_LIST_CONTENT_RESOLVER_NULL = HEADER_ID_START
            + 409;

    public static final int PS_RLPM_GET_RECENT_CALL_LOG_LIST_CALL_NUMBER = HEADER_ID_START
            + 410;


    public static final int PS_RLPM_INSERT_RECENT_DATA_FROM_DB_CONTACT_DETAILS_CACHE_IS_INVALID = HEADER_ID_START
            + 412;

    public static final int PS_RLPM_INSERT_RECENT_DATA_FROM_DB_CONTACT_NUMBER_SIZE = HEADER_ID_START
            + 413;

    public static final int PS_RLPM_INSERT_RECENT_DATA_FROM_DB_SIZE_CONTACT_NUMBER_SIZE = HEADER_ID_START
            + 414;

    public static final int PS_PSM_GET_EMERGENCY_NUMBER = HEADER_ID_START
            + 415;

    public static final int PS_PDBH_SINSTANCE_IS_NOT_NULL = HEADER_ID_START
            + 416;

    public static final int PS_IPC_NOTIFY_PHONE_CONNECTION_STATUS_FOR_CLEAR_PHONE = HEADER_ID_START
            + 417;

    public static final int PS_IPC_MANAGER_SERVICE_IPCPHONE_CONNECTION_STATUS_INTERFACE_IS_NULL = HEADER_ID_START
            + 418;


    public static final int PS_PSM_GET_COUNTRY_CODE_FAILURE_OCCURED = HEADER_ID_START
            + 420;

    public static final int PS_PEIKM_UNREGISTER_HARDKEY_INSTANCE_NULL = HEADER_ID_START
            + 421;

    public static final int PS_PEIKM_UNREGISTER_TELKEY_INPUTS_INSTANCE_NULL = HEADER_ID_START
            + 422;

    public static final int PS_PEIKM_REGISTER_TUNE_KNOB_SCROLL_INSTANCE_NULL = HEADER_ID_START
            + 423;

    public static final int PS_PEIKM_UNREGISTER_TUNE_KNOB_SCROLL_INSTANCE_NULL = HEADER_ID_START
            + 424;

    public static final int PS_PSM_ON_HARDKEY_PRESS_INVALID_KEY = HEADER_ID_START
            + 425;

    public static final int PS_PSM_ON_TUNE_KNOB_SCROLL_INVALID_KEY = HEADER_ID_START
            + 426;

    public static final int PS_PEIKM_ON_KEY_LONG_PRESS_MLISTENER_IS_NULL = HEADER_ID_START
            + 427;

    public static final int PS_PEIKM_ON_KEY_LONG_PRESS_KEY = HEADER_ID_START
            + 428;

    public static final int PS_PSM_ON_HARDKEY_PRESS_KEY = HEADER_ID_START
            + 429;

    public static final int PS_PEIKM_UNSUBSCRIBE_VOICE_RECOGNIZATION = HEADER_ID_START
            + 430;

    public static final int PS_PSM_NOTIFY_IPC_CALL_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL = HEADER_ID_START
            + 431;

    public static final int PS_PSM_NOTIFY_IPC_PHONE_CONNECTION_STATUS_MIPC_PHONE_SERVICE_MANAGER_NULL = HEADER_ID_START
            + 432;

    public static final int PS_PSM_RESET_EMERGENCY_NUMBER_UPDATE_NOT_NEEDED = HEADER_ID_START
            + 433;

    public static final int PS_PSM_NOTIFY_ERESTRICTION_STATUS_RESTRICTION_STATE = HEADER_ID_START
            + 434;

    public static final int PS_PSM_SET_RINGTONE_MUTE_STATUS_AUDIO_MANAGER_INSTANCE_IS_NULL = HEADER_ID_START
            + 435;

    public static final int PS_PSM_GET_USER_CONNECTED_DEVICE_M_USER_SELECTED_DEVICES = HEADER_ID_START
            + 436;

    public static final int PS_PSM_BROADCAST_VEHICLE_CALLBACK_UNHANDLED_NOTIFICATION_TYPE = HEADER_ID_START
            + 437;

    public static final int PS_PSM_BROADCAST_MEDIA_CALLBACK_UNHANDLED_NOTIFICATION_TYPE = HEADER_ID_START
            + 438;

    public static final int PS_PSM_ON_HANGUP_HARDKEY_PRESS_REJECTED_CALL_VIA_HARD_BUTTON_PRESS = HEADER_ID_START
            + 439;

    public static final int PS_RCM_NOTIFY_DOWNLOAD_STATE_CHANGED_INVALID_DOWNLOAD_STATE = HEADER_ID_START
            + 440;

    public static final int PS_PSM_BROADCAST_CALLBACKS_NOTIFICATION_COUNT = HEADER_ID_START
            + 441;

    public static final int PS_PS_CONNECT_TO_AUDIO_SIGNAL_MANANGER_SIGNAL_BINDER = HEADER_ID_START
            + 442;

    public static final int PS_PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_MODE_BINDER = HEADER_ID_START
            + 443;

    public static final int PS_PSM_INITIALIZE_DD_MANANGER_REMOTE_EXCEPTION = HEADER_ID_START
            + 444;

    public static final int PS_CSM_GET_DEVICE_DATA_FROM_CALL_REMOTE_EXCEPTION = HEADER_ID_START
            + 445;

    public static final int PS_CSM_GET_GET_TELECOM_CALL_ID_REMOTE_EXCEPTION = HEADER_ID_START
            + 446;


    public static final int PS_DISPLAY_APK_VERSION_NAME_NOT_FOUND_EXCEPTION = HEADER_ID_START
            + 448;

    public static final int PS_DDM_GET_JUDGEMENT_STATE_REMOTE_EXCEPTION = HEADER_ID_START
            + 449;

    public static final int PS_PAM_BIND_PERSONAL_ACCOUNT_SERVICE_SECURITY_EXCEPTION = HEADER_ID_START
            + 450;

    public static final int PS_PDBH_ADD_PHONE_BOOK_COUNT_SQL_EXCEPTION = HEADER_ID_START
            + 451;

    public static final int PS_PDBH_GET_MAX_PHONE_ID_SQL_EXCEPTION = HEADER_ID_START
            + 452;

    public static final int PS_RDBH_CREATE_RECENT_TABLE_SQL_EXCEPTION = HEADER_ID_START
            + 453;

    public static final int PS_PDBH_GET_PHONE_BOOK_COUNT_FROM_DB_SQL_EXCEPTION = HEADER_ID_START
            + 454;

    public static final int PS_PPM_SUBSCRIBE_REMOTE_EXCEPTION = HEADER_ID_START
            + 455;

    public static final int PS_PPM_STOP_PROCESSING_COMPLETE_REMOTE_EXCEPTION = HEADER_ID_START
            + 456;

    public static final int PS_PPM_NOTIFY_START_COMPLETE_REMOTE_EXCEPTION = HEADER_ID_START
            + 457;

    public static final int PS_PSM_BROADCAST_CALL_BACKS_REMOTE_EXCEPTION = HEADER_ID_START
            + 458;

    public static final int PS_PSM_BROADCAST_VEHICLE_CALL_BACKS_REMOTE_EXCEPTION = HEADER_ID_START
            + 459;

    public static final int PS_PSM_BROADCAST_MEDIA_CALL_BACKS_REMOTE_EXCEPTION = HEADER_ID_START
            + 460;

    public static final int PS_PSM_GET_CONNECTED_DEVICE_REMOTE_EXCEPTION = HEADER_ID_START
            + 461;

    public static final int PS_PSM_GET_COUNTRY_CODE_JSON_EXCEPTION = HEADER_ID_START
            + 462;

    public static final int PS_PSM_ON_VOICE_RECOGNITION_STATUS_CHANGED_REMOTE_EXCEPTION = HEADER_ID_START
            + 463;

    public static final int PS_PSM_ON_VOICE_RECOGNITION_STATUS_CHANGED_ACTION_REMOTE_EXCEPTION = HEADER_ID_START
            + 464;

    public static final int PS_BHM_START_VOICE_RECOGNITION_STATUS_CHANGED_ILLEGAL_ACCESS_EXCEPTION = HEADER_ID_START
            + 465;

    public static final int PS_BHM_STOP_VOICE_RECOGNITION_STATUS_CHANGED_ILLEGAL_ACCESS_EXCEPTION = HEADER_ID_START
            + 466;

    public static final int PS_PAM_ON_SERVICE_CONNECTED_REMOTE_EXCEPTION = HEADER_ID_START
            + 467;

    public static final int PS_RDBH_ON_UPGRADE_SQL_EXCEPTION = HEADER_ID_START
            + 468;

    public static final int PS_RDBH_DELETE_RECENT_DATA_SQL_EXCEPTION = HEADER_ID_START
            + 469;

    public static final int PS_RDBH_INSERT_RECENT_DATA_SQL_EXCEPTION = HEADER_ID_START
            + 470;

    public static final int PS_RDBH_GET_RECENT_GROUP_BY_DATA_SQL_EXCEPTION = HEADER_ID_START
            + 471;

    public static final int PS_RCM_GET_RECENT_DATA_ILLEGAL_STATE_EXCEPTION = HEADER_ID_START
            + 472;

    public static final int PS_RLPM_GET_RECENT_LIST_COUNT_SECURITY_EXCEPTION = HEADER_ID_START
            + 473;


    public static final int PS_PSM_BROADCAST_VEHICLE_CALLBACKS_NOTIFICATION_COUNT = HEADER_ID_START
            + 475;


    public static final int PHONE_SERVICE_M_DEVICE_SERVICE_NULL = HEADER_ID_START
            + 477;


    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_ACC_TABLE_CREATED = HEADER_ID_START
            + 486;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_RAW_CONTACTS_TABLE_CREATED = HEADER_ID_START
            + 487;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_DATA_TABLE_CREATED = HEADER_ID_START
            + 488;


    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_INS_CONTACT_LIST_SIZE = HEADER_ID_START
            + 490;


    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_DEL_PHONE_DATA_ROW_COUNT = HEADER_ID_START
            + 492;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_DEVICE_ID = HEADER_ID_START
            + 493;


    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_SEARCH_TYPE = HEADER_ID_START
            + 495;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_QUERY = HEADER_ID_START
            + 496;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_NXT_AVLBLE_KEYS_DEVICE_ID = HEADER_ID_START
            + 497;

    public static final int PS_CNTCT_DB_HLPR_GET_NXT_AVLBL_KEYS_SRCH_TXT = HEADER_ID_START
            + 498;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GETNXTAVLBLEKEYS_INDEX_NUM_CHARS = HEADER_ID_START
            + 499;


    public static final int PS_CONTACT_DB_HELPER_GET_NXT_AVLBLE_KEYS_AVLBLE_CHARS = HEADER_ID_START
            + 501;

    public static final int PS_CONTACT_DB_HELPER_GET_SRCH_RSLT_FOR_NUMBER_PRM_DEV_ID = HEADER_ID_START
            + 502;

    public static final int PS_CONTACT_DB_HELPER_GET_SRCH_RESULT_FOR_NUMBER_PRM_NUMBER = HEADER_ID_START
            + 503;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SRCH_RESULT_FOR_NUMBER_SRCH_QUERY = HEADER_ID_START
            + 504;


    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_CONTACT_LIST_FROM_ID_LIST_SIZE = HEADER_ID_START
            + 506;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_REM_DEL_CONTACTS_DELETED_ROWS = HEADER_ID_START
            + 507;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_CHK_ACC_EXIST_ACCOUNT_NAME = HEADER_ID_START
            + 508;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_CHK_ACC_EXIST_ACC_AVAILABILITY = HEADER_ID_START
            + 509;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_ADD_ACCOUNT_ACCOUNT_NAME = HEADER_ID_START
            + 510;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_REMOVE_ACCOUNT_ROWS_DELETED = HEADER_ID_START
            + 511;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_CHECK_CACHED_CONTACT_AVAILABILITY = HEADER_ID_START
            + 512;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_CONTACT_FROM_TABLE_DEL_STATUS = HEADER_ID_START
            + 513;


    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_FAV_CONTACTS_FROM_TABLE_TOTAL_FAVS = HEADER_ID_START
            + 516;

    public static final int PS_CONTACT_DB_HELPER_GET_SHORTCUT_FROM_TABLE_FAV_CONTACT = HEADER_ID_START
            + 517;

    public static final int PS_CONTACT_DB_HELPER_GET_CONTACT_ID_LIST_FOR_DEVICE_LIST_SIZE = HEADER_ID_START
            + 518;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_DEL_CONTACT_DATA_ROWS_DELETED = HEADER_ID_START
            + 519;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_LIST_BY_NUM_CURSOR_COUNT = HEADER_ID_START
            + 520;

    public static final int PS_CONTACT_DB_HELPER_GET_SEARCH_LIST_BY_NUM_DISP_NAME = HEADER_ID_START
            + 521;

    public static final int PS_CONTACT_DB_HELPER_GET_SEARCH_LIST_BY_NUM_MIME_TYPE = HEADER_ID_START
            + 522;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_CONTACTDATA_FRM_NUM_CURSOR_COUNT = HEADER_ID_START
            + 523;

    public static final int PS_CONTACT_DB_HELPER_GET_CONTACTDATA_FRM_NUM_DISP_NAME = HEADER_ID_START
            + 524;

    public static final int PS_CONTACT_DB_HELPER_GET_CONTACTDATA_FRM_NUM_MIME_TYPE = HEADER_ID_START
            + 525;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_CHNGE_FAV_CONTCT_LIST_POS_PREV_NEW_POS = HEADER_ID_START
            + 526;


    public static final int PS_CONTACT_DB_HELPER_CHNGE_FAV_CONTCT_LIST_POS_DISP_NAME = HEADER_ID_START
            + 528;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_CHECK_DIRECTION_IS_UPWARDS = HEADER_ID_START
            + 529;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SRCH_LIST_NAME_CRSR_COUNT = HEADER_ID_START
            + 530;

    public static final int PS_CONTACT_DB_HELPER_GET_SRCH_LIST_BY_NAME_DISP_NAME = HEADER_ID_START
            + 531;

    public static final int PS_CONTACT_DB_HELPER_GET_SRCH_LIST_BY_NAME_MIME_TYPE = HEADER_ID_START
            + 532;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_CACHED_CONTACT_AVAILABILITY = HEADER_ID_START
            + 533;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_ACCOUNT_IS_ALREADY_AVAILABLE = HEADER_ID_START
            + 534;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_CONTACT_SAVED_TO_DB_DEV_ID = HEADER_ID_START
            + 535;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_CONTACT_SAVED_TO_DB_LIST_SIZE = HEADER_ID_START
            + 536;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_DEV_ID = HEADER_ID_START
            + 537;

    public static final int PS_CONTACT_DB_MANAGER_GET_SRCH_RESULT_SEARCH_TEXT = HEADER_ID_START
            + 538;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_SEARCH_TYPE = HEADER_ID_START
            + 539;

    public static final int PS_CONTACT_DB_MNGR_GET_SRCH_RSLT_FR_NUM_NUMBER = HEADER_ID_START
            + 540;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_FR_NUM_SRCH_NUM = HEADER_ID_START
            + 541;

    public static final int PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_CON_STATUS_CHANGED_DEV_ID = HEADER_ID_START
            + 542;

    public static final int PS_CONTACT_PROVIDER_MANAGER_ONDEVCONNSTSCHANGED_ARG_CONNECTION_STATUS = HEADER_ID_START
            + 543;

    public static final int PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_DEV_ID = HEADER_ID_START
            + 546;

    public static final int PS_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_CNCT_AVAIL_COUNT = HEADER_ID_START
            + 547;

    public static final int PS_CONTACT_PROVIDER_MGR_FETCH_FRM_PROV_FETCH_TASK_STARTED = HEADER_ID_START
            + 548;


    public static final int PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_GET_CON_COUNT_IN_PROVIDER = HEADER_ID_START
            + 550;

    public static final int PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_IS_LIST_UPDATING = HEADER_ID_START
            + 551;

    public static final int PS_CONTACT_PROVIDER_MGR_CNCT_FETCH_COMPLTD_PHNBOOK_SIZE_LASTCNCTID = HEADER_ID_START
            + 552;


    public static final int PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_NOTIF_DWNLD_END_CONTACT_COUNT
            = HEADER_ID_START + 565;

    //---------------------------------

    public static final int PHONE_SERVICE_FETCH_CONTACT_TASK_IN_BG_DEVICE_ID = HEADER_ID_START + 566;


    public static final int PS_FETCH_CONTACT_TASK_INBG_CONTACT_LIST_SIZE_AND_LAST_CNTCT_ID
            = HEADER_ID_START + 568;

    public static final int PHONE_SERVICE_FETCH_CONTACT_TASK_GET_PHN_BOOK_LIST_SIZE = HEADER_ID_START + 569;

    public static final int PHONE_SERVICE_FETCH_CONTACT_TASK_GET_PHN_BOOK_DATA_LIST_SIZE = HEADER_ID_START + 570;


    public static final int PS_FETCH_CONTACT_TASK_SET_CONTACT_IMAGE_SIZE_AFTR_COMPRESS
            = HEADER_ID_START + 573;
    //------------------------------------
    public static final int PHONE_SERVICE_CONTACTS_HANDLER_HANDLE_MESSAGE_CONTACTS_CHANGED
            = HEADER_ID_START + 574;
    //--------------------------------------
    public static final int PHONE_SERVICE_SAVE_PHONE_BOOK_TASK_IN_BG_SAVED_LIST_SIZE = HEADER_ID_START + 575;

    public static final int PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_LIST_SIZE
            = HEADER_ID_START + 576;

    public static final int PHONE_SERVICE_PH_SERVICE_UTILITIES_SENT_INTENT_TO_HMI = HEADER_ID_START + 577;
    //----------------------------------------
    public static final int PHONE_SERVICE_NOTIF_CENTER_MANAGER_SHOW_NOTIF_TITLE = HEADER_ID_START + 578;

    public static final int PHONE_SERVICE_NOTIF_CENTER_MANAGER_SHOW_NOTIF_OLD_ID = HEADER_ID_START + 579;

    public static final int PHONE_SERVICE_NOTIF_CENTER_MANAGER_SHOW_NOTIF_NOTIF_ID = HEADER_ID_START + 580;
    //------------------------------------------
    public static final int PHONE_SERVICE_CONTACT_OBSERVER_ONCHANGE_URI = HEADER_ID_START + 581;
    //------------------------------------------
    public static final int PHONE_SERVICE_CONTACT_MANAGER_INIT_CONNECTED_DEVICE_ID = HEADER_ID_START + 582;

    public static final int PS_CONTACT_MGR_ONCONTACTS_STS_CHANGED_PBAP_CONNECTED_LIST_SIZE
            = HEADER_ID_START + 583;

    public static final int PS_CONTACT_MGR_NOTIF_CONTACT_LIST_CHANGED_DEVICE_ID
            = HEADER_ID_START + 584;

    public static final int PS_CONTACT_MGR_NOTIF_CONTACT_LIST_CHANGED_ARG_COUNT
            = HEADER_ID_START + 585;

    public static final int PS_CONTACT_MGR_NOTIF_SEARCH_LIST_FINISHED_DEVICE_ID
            = HEADER_ID_START + 586;

    public static final int PS_CONTACT_MGR_NOTIF_SEARCH_LIST_FINISHED_SEARCH_TEXT
            = HEADER_ID_START + 587;

    public static final int PS_CONTACT_MGR_NOTIF_SEARCH_LIST_FINISHED_SEARCH_RESULT_COUNT_AND_TYPE
            = HEADER_ID_START + 588;


    public static final int PS_CONTACT_MGR_GET_CONTACT_LIST_COUNT_DEVICE_ID
            = HEADER_ID_START + 590;

    public static final int PS_CONTACT_MGR_GET_CONTACT_LIST_COUNT
            = HEADER_ID_START + 591;

    public static final int PS_CONTACT_MGR_DELETE_CONTACT_DATA_DEVICE_ID
            = HEADER_ID_START + 592;

    public static final int PS_CONTACT_MGR_GET_CONTACT_LIST_DEVICE_ID
            = HEADER_ID_START + 593;

    public static final int PS_CONTACT_MGR_GET_CONTACT_LIST_START_INDEX_AND_ARG_COUNT
            = HEADER_ID_START + 594;


    public static final int PS_CONTACT_MGR_GET_CONTACTS_LIST_RETURN_CONTACT_LIST_COUNT
            = HEADER_ID_START + 596;

    public static final int PS_CONTACT_MGR_CONTACTS_DWNLD_COMPLETE_DEVICE_ID
            = HEADER_ID_START + 597;

    public static final int PS_CONTACT_MGR_CONTACTS_SAVED_TO_DB_DEVICE_ID
            = HEADER_ID_START + 598;

    public static final int PS_CONTACT_MGR_CONTACTS_SAVED_TO_DB_LIST_SIZE
            = HEADER_ID_START + 599;

    public static final int PS_CONTACT_MGR_GET_CONTACTS_TO_DEL_LIST_SIZE
            = HEADER_ID_START + 600;

    public static final int PS_CONTACT_MGR_ON_DEVICE_DATA_STATUS_CHANGED_DEVICE_DATA
            = HEADER_ID_START + 601;

    public static final int PS_CONTACT_MGR_ON_DEV_DATA_STATUS_CHANGED_PBAP_CON_CHANGE_STATUS
            = HEADER_ID_START + 602;

    public static final int PS_CONTACT_MGR_ON_DEV_DATA_STATUS_CHANGED_PBAP_CON_STATUS
            = HEADER_ID_START + 603;


    public static final int PS_CONTACT_MGR_REQUEST_SEARCH_SEARCH_RESULT_COUNT
            = HEADER_ID_START + 605;

    public static final int PS_CONTACT_MGR_GET_CONTACT_DATA_FRM_NUMBER_SRCHLIST_SIZE
            = HEADER_ID_START + 606;

    public static final int PS_CONTACT_MGR_GET_CONTACT_DATA_FRM_NUMBER_SRCHLIST_CONTACT_ID
            = HEADER_ID_START + 607;

    public static final int PS_CONTACT_MGR_GET_CONTACT_DATA_FRM_NUM_SRCHLIST_DISP_NAME
            = HEADER_ID_START + 608;

    public static final int PS_CONTACT_MGR_GET_SEARCH_RESULT_ARG_SEARCH_TEXT
            = HEADER_ID_START + 609;

    public static final int PS_CONTACT_MGR_GET_SEARCH_RESULT_ARG_SRCHTYPE_STARTINDEX_COUNT
            = HEADER_ID_START + 610;


    public static final int PS_CONTACT_MGR_GET_SEARCH_RESULT_RETURN_SEARCH_LIST_COUNT
            = HEADER_ID_START + 613;


    public static final int PS_CONTACT_MGR_GET_SEARCH_RESULT_COUNT_ARG_SEARCH_TEXT
            = HEADER_ID_START + 615;

    public static final int PS_CONTACT_MGR_GET_SEARCH_RESULT_COUNT
            = HEADER_ID_START + 616;

    public static final int PS_CONTACT_MGR_NOTIF_DWNLD_STATE_CHANGED_ARG_DEVICE_ID
            = HEADER_ID_START + 617;

    public static final int PS_CONTACT_MGR_NOTIF_DWNLD_STATE_CHANGED_ARG_DWNLD_STATE
            = HEADER_ID_START + 618;

    public static final int PS_CONTACT_MGR_GET_PHONE_DATA_DWNLD_STATUS_ARG_DEVICE_ID
            = HEADER_ID_START + 619;

    public static final int PS_CONTACT_MGR_GET_PHONE_DATA_DWNLD_STATUS_DWNLD_STATE
            = HEADER_ID_START + 620;

    public static final int PS_CONTACT_MGR_SET_PHONE_DATA_DWNLD_STATUS_ARG_DEVICE_ID
            = HEADER_ID_START + 621;

    public static final int PS_CONTACT_MGR_SET_PHONE_DATA_DWNLD_STATUS_ARG_DWNLD_STATE
            = HEADER_ID_START + 622;

    public static final int PS_CONTACT_MGR_CHECK_CACHED_CONTACT_NOTIFY_CACHE_CONTACT_STATUS
            = HEADER_ID_START + 623;

    public static final int PS_CONTACT_MGR_CHECK_CACHED_CONTACT_NOTIFY_CACHE_LIST_SIZE
            = HEADER_ID_START + 624;


    public static final int PS_CONTACT_MGR_IS_PBAP_CONN_CHANGED_DEVICE_ID_ALREADY_IN_MAP
            = HEADER_ID_START + 627;

    public static final int PS_CONTACT_MGR_IS_PBAP_CONN_CHANGED_STATUS
            = HEADER_ID_START + 628;

    public static final int PS_CONTACT_MGR_CHECK_NOTIFY_CONTACT_STATUS_LIST_SIZE
            = HEADER_ID_START + 629;


    public static final int PS_CONTACT_MGR_NOTIF_PH_DATA_DWNLD_STATE_CHANGED_ARG_DEVICE_ID
            = HEADER_ID_START + 632;

    public static final int PS_CONTACT_MGR_NOTIF_PH_DATA_DWNLD_STATE_CHANGED_ARG_DWNLD_STATE
            = HEADER_ID_START + 633;

    public static final int PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_ARG_DEVICE_ID
            = HEADER_ID_START + 634;

    public static final int PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_ARG_DWNLD_STATE
            = HEADER_ID_START + 635;

    public static final int PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_CACHED_STATUS
            = HEADER_ID_START + 636;

    public static final int PHONE_SERVICE_PHONEREPETITION_VALUE = HEADER_ID_START + 637;

    public static final int PS_ISM_GET_INSTANCE = HEADER_ID_START
            + 638;

    public static final int PS_ISM_SYS_PWR_OFF_STATE_LISTENER_TYPE = HEADER_ID_START
            + 639;

    public static final int PS_ISM_BIND_SERVICE_SUCCESS = HEADER_ID_START
            + 640;

    public static final int PS_ISM_BIND_SERVICE_FAILED = HEADER_ID_START
            + 641;

    public static final int PS_PSMNGR_NOTIFY_PWR_OFF_STATE = HEADER_ID_START
            + 642;

    public static final int PS_PSMNGR_NOTIFY_PHONE_DISPLAY_STATE = HEADER_ID_START
            + 643;

    public static final int PS_PSMNGR_NOTIFY_CALL_STATUS_CALL_DATA_SIZE = HEADER_ID_START
            + 644;

    public static final int PS_PSMNGR_NOTIFY_PHN_CALL_STATE_TO_IMS = HEADER_ID_START
            + 645;

    public static final int PS_ISM_SERVICE_CONN_CONNECTED = HEADER_ID_START
            + 646;

    public static final int PS_ISM_SERVICE_CONN_DISCONNECTED = HEADER_ID_START
            + 647;

    public static final int PS_ISM_REMOTE_EXCEPTION = HEADER_ID_START
            + 648;

    public static final int PS_PAM_AUDIOMIC_EVENT = HEADER_ID_START
            + 649;

    public static final int PS_PAM_AUDIOMIC_GRANTED = HEADER_ID_START
            + 650;

    public static final int PS_PAM_AUDIOMIC_MIC_REQUEST = HEADER_ID_START
            + 651;

    public static final int PS_PAM_AUDIOMIC_MIC_RELEASE = HEADER_ID_START
            + 652;

    public static final int PHONE_SERVICE_TOWING_NUMBER_ENABLED_STATUS = HEADER_ID_START
            + 653;


    public static final int PS_PDBH_DELETE_PHONE_DATA_DEVICE_ID = HEADER_ID_START + 656;

    public static final int PS_PDBH_DELETE_PHONE_DATA_ROWS_DELETED = HEADER_ID_START + 657;

    public static final int PHONE_SERVICE_GET_DOWNLOADED_BOOKS_SIZE = HEADER_ID_START + 658;

    public static final int PHONE_SERVICE_AMM_APP_START_CALL_SOURCE_ID = HEADER_ID_START
            + 659;


    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_START_CALL_LAST_INTERRUPTED_SOURCE_ID = HEADER_ID_START
            + 661;

    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_END_CALL_LAST_INTERRUPTED_SOURCE_ID = HEADER_ID_START
            + 662;

    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_AMM_APP_ILLEGAL_STATE_EXCEPTION = HEADER_ID_START
            + 663;

    public static final int PHONE_SERVICE_AMM_APP_ILLEGAL_STATE_EXCEPTION = HEADER_ID_START
            + 664;

    public static final int PHONE_SERVICE_GET_CONTACT_DATA_BY_ID_PARAMS = HEADER_ID_START
            + 665;

    public static final int PS_GET_CONTACT_DATA_BY_ID_DETAILS = HEADER_ID_START
            + 666;

    public static final int PS_GET_CONTACT_DATA_BY_ID_NUMBER_DETAILS = HEADER_ID_START
            + 667;

    public static final int PS_CSM_SWITCH_AUDIO_BASED_CONNECTION_AUDIO_STATE = HEADER_ID_START
            + 668;

    public static final int PHONE_SERVICE_CANCEL_NOTIFICATION_ID = HEADER_ID_START
            + 669;

    public static final int PHONE_SERVICE_SEND_DTMF = HEADER_ID_START
            + 670;

    public static final int PS_BHM_SEND_DTMF_STATUS_CHANGED_ILLEGAL_ACCESS_EXCEPTION = HEADER_ID_START
            + 671;

    public static final int PS_PSM_ON_ANSWER_KEY_PRESS_DS_EXCEPTION = HEADER_ID_START
            + 672;

    public static final int PHONE_SERVICE_DISCONNECTAUDIO_DEVICESERVICE_NULL = HEADER_ID_START + 673;

    public static final int PHONE_SERVICE_DISCONNECTAUDIO_REMOTE_EXCEPTION = HEADER_ID_START + 674;

    public static final int PHONE_SERVICE_CONNECTION_STATE_REMOVE_ID = HEADER_ID_START + 675;

    public static final int PHONE_SERVICE_DISCONNECT_AUDIO_DURATION_OBJECT_REFERRENCE_NULL = HEADER_ID_START + 676;

    public static final int PHONE_SERVICE_SHORTCUT_LISTENER_BROADCAST_SUCCESSFUL = HEADER_ID_START
            + 677;

    public static final int MEDIAPLAYER_CREATED = HEADER_ID_START
            + 678;

    public static final int MEDIAPLAYER_ISPLAYING = HEADER_ID_START
            + 679;

    public static final int MEDIAPLAYER_IS_NOT_PLAYING = HEADER_ID_START
            + 680;

    public static final int PS_CSM_SCO_DISCONNECTED = HEADER_ID_START
            + 681;

    public static final int PS_CSM_SCO_CONNECTED = HEADER_ID_START
            + 682;

    public static final int INBAND_RINGTONE_PLAY_START = HEADER_ID_START
            + 683;

    public static final int INBAND_RINGTONE_PLAY_STOP = HEADER_ID_START
            + 684;

    public static final int PS_ISM_SERVICE_CURRENT_SYS_STATE = HEADER_ID_START
            + 685;

    public static final int PS_PHONE_SERVICE_UTL_HANDLE_MESSAGE_TYPE = HEADER_ID_START + 686;

    public static final int PS_PHONE_SERVICE_UTL_UNHANDLE_MESSAGE_TYPE = HEADER_ID_START + 687;

    public static final int PS_CSM_NOTIFY_CALL_STATE_HANDLER_NOTIFY_TYPE = HEADER_ID_START
            + 688;

    public static final int PS_CSM_NOTIFY_IPC_CALL_HANDLER_NOTIFY_TYPE = HEADER_ID_START
            + 689;

    public static final int PS_CSM_NOTIFY_IPC_CON_STATUS_HANDLER_NOTIFY_TYPE = HEADER_ID_START
            + 690;


    public static final int PS_PSM_NOTIFY_PHONE_SERVICE_HANDLER_NOTIFY_TYPE = HEADER_ID_START
            + 693;

    public static final int PHONE_SERVICE_ONSTART_COMMAND_EXCEPTION = HEADER_ID_START + 694;

    public static final int PHONE_SERVICE_DEFAULT_PHONE_BROWSING_VALUE = HEADER_ID_START
            + 695;

    public static final int PHONE_SERVICE_PHONE_BROWSING_ENABLED_STATUS = HEADER_ID_START
            + 696;

    public static final int PHONE_SERVICE_PHONE_BROWSING_UNHANDLED_TYPE = HEADER_ID_START
            + 697;

    public static final int PHONE_SERVICE_IPC_MANAGER_SERVICE_BROWSING_TYPE = HEADER_ID_START
            + 698;

    public static final int PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LATEST_CALLS_DEVICE_ID = HEADER_ID_START
            + 699;

    public static final int PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LATEST_CALLS_LIST_SIZE = HEADER_ID_START
            + 700;

    public static final int PHONE_SERVICE_IPC_MANAGER_CLEAR_BROWSING = HEADER_ID_START + 701;

    public static final int PHONE_SERVICE_IPC_MANAGER_EMPTY_CALL_LIST = HEADER_ID_START + 702;

    public static final int PHONE_SERVICE_IPC_MANAGER_FULL_LIST_LAST_CALL = HEADER_ID_START + 703;

    public static final int PHONE_SERVICE_IPC_MANAGER_UPDATE_ROW_LAST_CALL = HEADER_ID_START + 704;

    public static final int PHONE_SERVICE_ACTIVE_PHONE = HEADER_ID_START + 705;

    public static final int PHONE_SERVICE_MANAGER_ACTIVE_PHONE_CHANGED = HEADER_ID_START + 706;

    public static final int PHONE_SERVICE_PH_SERVICE_UTILITIES_IPC_CALL_TYPE_INVALID =
            HEADER_ID_START + 707;

    public static final int PHONE_SERVICE_RECENTS_CALLS_MNGR_GET_LAST_CALL_LIST_SIZE =
            HEADER_ID_START + 708;

    public static final int PS_PSMNGR_PHONE_CALL_STATUS_TO_ISM_AUDIO_STATE = HEADER_ID_START
            + 709;

    public static final int CSM_MULTIPLE_INCOMING = HEADER_ID_START
            + 710;

    public static final int AUTO_CONNECT_LOOP = HEADER_ID_START
            + 711;

    public static final int SEND_PU0047POPUP = HEADER_ID_START
            + 712;

    public static final int PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_MCALLDEVICELIST = HEADER_ID_START
            + 713;

    public static final int PS_CSM_IS_CHECK_AUTO_CONNECTED_DEVICE_CALLDATAVALUE_GETDEVICEID = HEADER_ID_START
            + 714;

    public static final int PS_CDBH_INSTANCE_IS_NOT_NULL = HEADER_ID_START + 715;

    public static final int PS_CDBH_ADD_CALL_COUNT_SQL_EXCEPTION = HEADER_ID_START + 716;

    public static final int PS_CDBH_GET_MAX_PHONE_ID_SQL_EXCEPTION = HEADER_ID_START + 717;

    public static final int PSM_GET_TOTAL_CALL_COUNT = HEADER_ID_START + 718;

    public static final int PS_CSM_ADD_CALL_COUNT_TO_DB_PREV_COUNT = HEADER_ID_START + 719;

    public static final int PS_CSM_ADD_CALL_COUNT_UPDATE_RESULT = HEADER_ID_START + 720;

    public static final int PHONE_SERVICE_CSM_PROJECTION_ACTIVE = HEADER_ID_START + 721;

    public static final int PHONE_SERVICE_CSM_DEVICE_CONNECTED_TIME = HEADER_ID_START + 722;

    public static final int PHONE_SERVICE_CSM_ANDROID_AUTO_DEVICE_LIST = HEADER_ID_START + 723;

    public static final int PHONE_SERVICE_CSM_ANDROID_AUTO_DEVICE_LIST_EMPTY = HEADER_ID_START + 724;

    public static final int PHONE_SERVICE_CSM_CAR_PLAY_DEVICE_LIST = HEADER_ID_START + 725;

    public static final int PHONE_SERVICE_CSM_CAR_PLAY_DEVICE_LIST_EMPTY = HEADER_ID_START + 726;

    public static final int PHONE_SERVICE_CSM_ANDROID_AUTO_ACTIVE = HEADER_ID_START + 729;

    public static final int PHONE_SERVICE_CSM_CAR_PLAY_ACTIVE = HEADER_ID_START + 730;

    public static final int PHONE_SERVICE_PH_SERVICE_UTILITIES_IPC_CALL_TYPE = HEADER_ID_START + 731;

    public static final int PS_PHONE_SERVICE_UTL_HANDLE_SEND_INTENT_TO_HMI_ELSE_CASE_TRIGGERED
            = HEADER_ID_START + 732;


    public static final int PHONE_SERVICE_NOTIFICATION_FOR_PHONE_CONNCETION_INVALID_STATUS = HEADER_ID_START
            + 750;

    public static final int PS_PSM_ON_VOICE_RECOGNITION_STATUS_CHANGED_ACTION_INVALID_ACTION = HEADER_ID_START
            + 751;

    public static final int PS_PSM_ON_TUNE_KNOB_SCROLL_INVALID_SCROLL = HEADER_ID_START
            + 752;

    public static final int PHONE_SERVICE_GET_EMERGENCY_FOR_COUNTRY_CODE_IS = HEADER_ID_START + 753;

    public static final int PHONE_SERVICE_GET_EMERGENCY_DATA_FROM_PROFILE_DB_IS_NULL = HEADER_ID_START
            + 754;

    public static final int PS_PH_SRV_UTILITIES_VC_BYTE_TO_INT = HEADER_ID_START
            + 755;


    public static final int PS_PSM_GET_AUDIO_STATE_PARAMS
            = HEADER_ID_START + 756;

    public static final int PS_PSM_GET_AUDIO_STATE
            = HEADER_ID_START + 757;

    public static final int PS_PSM_GET_AUDIO_STATE_REMOTE_EXCEPTION
            = HEADER_ID_START + 758;

    public static final int PS_CONTACT_MGR_DEL_CALL_LOG_DISCONNECTED_DEVICE
            = HEADER_ID_START + 759;

    public static final int PS_CONTACT_MGR_DEL_CALL_LOG_DISCONNECTED_DEVICE_DEL_COUNT
            = HEADER_ID_START + 760;

    public static final int PS_CONTACT_MGR_DEL_CALL_LOG_DISCONNECTED_DEVICE_EXCEPTION
            = HEADER_ID_START + 761;

    public static final int PS_CNTCT_DB_HLPR_FORMATTED_PH_NUM
            = HEADER_ID_START + 762;

    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_AMM_LAST_REQUESTED_ID = HEADER_ID_START
            + 763;

    public static final int PS_PAM_RECALL_ABANDON_AUDIO_REQUEST_AMM_STOP_REQUESTED_ID = HEADER_ID_START
            + 764;

    public static final int PS_PSM_DIAL_REMOTE_EXCEPTION = HEADER_ID_START
            + 765;

    public static final int PS_PHONE_INFOTAIN_SM_AVAILABILITY_CHANGE_ACTION
            = HEADER_ID_START + 766;

    public static final int PS_ISM_SUB_AVAILABILITY_REMOTE_EXCEPTION
            = HEADER_ID_START + 767;

    public static final int PS_ISM_UNSUB_AVAILABILITY_REMOTE_EXCEPTION
            = HEADER_ID_START + 768;

    public static final int PS_PSMNGR_NOTIFY_PHN_SCREEN_STATUS_TO_IMS
            = HEADER_ID_START + 769;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_CONTACT_FAVORITE_CONTACT_DATA_NULL
            = HEADER_ID_START + 770;


    public static final int PS_CSM_SKIP_CALL_DATA_CALLDATA_NULL
            = HEADER_ID_START + 773;

    public static final int PS_CSM_INCOMING_CALL_AVAILABLE
            = HEADER_ID_START + 774;

    public static final int PHONE_SERVICE_GET_CALL_DATA
            = HEADER_ID_START + 775;

    public static final int PHONE_SERVICE_CALL_IN_PHONE_ONE
            = HEADER_ID_START + 776;
    public static final int PS_CSM_SCO_STATE_DEVICE
            = HEADER_ID_START + 777;

    public static final int PS_CSM_SCO_STATE_AUDIO_STATE
            = HEADER_ID_START + 778;

    public static final int PA_CSM_DELETED_DEVICE
            = HEADER_ID_START + 779;

    public static final int PHONE_SERVICE_CALL_TWO_ACTIVE
            = HEADER_ID_START + 780;

    public static final int PHONE_SERVICE_CALL_TWO_HOLD
            = HEADER_ID_START + 781;

    public static final int PS_CSM_NO_CALL_POPUP_SHOWN
            = HEADER_ID_START + 782;

    public static final int PS_CSM_GET_CALL_LIST_FOR_HMI_CALL_DATA_SKIPPED
            = HEADER_ID_START + 783;

    public static final int PHONE_SERVICE_CALL_IN_PHONE_TWO
            = HEADER_ID_START + 784;
    public static final int PHONE_SERVICE_VR_CONNECTION_STATUS
            = HEADER_ID_START + 785;

    public static final int CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_FOR_DEVICE_ID =
            HEADER_ID_START + 786;

    public static final int CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_SIZE = HEADER_ID_START + 787;

    public static final int CONTACT_DB_HELPER_ABC_JUMP_GET_CHARACTERS_SIZE = HEADER_ID_START + 788;

    public static final int CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_SIZE_FROM_DB =
            HEADER_ID_START + 789;

    public static final int PHONE_SRV_UTILITIES_IS_ALPHA_NUMERIC = HEADER_ID_START + 790;

    public static final int CONTACT_DB_MANAGER_ABC_JUMP_CHARACTERS_REMOVED_FOR_DEVICE =
            HEADER_ID_START + 791;

    public static final int PHONE_CONTACT_DB_MANAGER_ABC_JUMP_FROM_DB_IS_EMPTY =
            HEADER_ID_START + 792;

    public static final int PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_MAP =
            HEADER_ID_START + 793;

    public static final int PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_MAP_NULL =
            HEADER_ID_START + 794;

    public static final int PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_DATA_NULL =
            HEADER_ID_START + 795;

    public static final int PS_PSM_NOTIFY_PAIRED_DEVICE_LIST_CHANGED =
            HEADER_ID_START + 796;

    public static final int PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_MAP =
            HEADER_ID_START + 797;

    public static final int PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_MAP_NULL =
            HEADER_ID_START + 798;

    public static final int PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_SERVICE_NULL =
            HEADER_ID_START + 799;

    public static final int PS_PSM_NOTIFY_PAIRED_DEVICE_CHANGED_DEVICE_SERVICE_REMOTE_EXCEPTION =
            HEADER_ID_START + 800;

    public static final int PS_PSM_NOTIFY_DEVICE_DATA_CHANGED_DEVICE_DATA =
            HEADER_ID_START + 801;

    public static final int PS_PSM_GET_PAIRED_DEVICE_LIST_DEVICE_MAP =
            HEADER_ID_START + 802;

    public static final int PS_PSM_GET_PAIRED_DEVICE_LIST_DEVICE_MAP_NULL =
            HEADER_ID_START + 803;


    public static final int PS_CSM_IS_DEVICE_ENABLED_CALL_DATA_IS_NULL =
            HEADER_ID_START + 809;


    public static final int PS_CSM_MANAGE_CALL_AUDIO_VR_CONNECTED
            = HEADER_ID_START + 811;

    public static final int PS_CSM_MANAGE_CALL_AUDIO_VR_ABANDONED
            = HEADER_ID_START + 812;


    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_GET_SRCH_RESULT_MARKET_AREA =
            HEADER_ID_START + 814;

    public static final int PHONE_SERVICE_CONTACT_DB_MANAGER_GET_CONTACT_ENTRY_MARKET_AREA =
            HEADER_ID_START + 815;


    public static final int PHONE_SERVICE_UTIL_GET_DISP_NAME_FROM_REGION_NULL =
            HEADER_ID_START + 818;

    public static final int PHONE_SERVICE_UTIL_GET_DISP_NAME_FROM_REGION_NAME =
            HEADER_ID_START + 819;

    public static final int PHONE_SERVICE_UTIL_FORMAT_CONTACT_NAME_FROM_REGION_NULL =
            HEADER_ID_START + 820;

    public static final int PS_CONTACT_DB_HELPER_GET_NXT_AVLBLE_KEYS_QUERY
            = HEADER_ID_START + 821;

    public static final int PS_CONTACT_DB_HELPER_GET_QUERY_BASED_ON_MARKET_AREA
            = HEADER_ID_START + 822;

    public static final int PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_LIST_EMPTY = HEADER_ID_START
            + 823;
    public static final int PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_FAVORITE_DATA_NULL = HEADER_ID_START
            + 824;
    public static final int PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_CONTACT_ENTRY_NULL = HEADER_ID_START
            + 825;

    public static final int PHONE_CALL_STATE_MANAGER_GET_CALL_LIST_FOR_HMI_CALL_DATA_NULL =
            HEADER_ID_START + 826;

    public static final int PHONE_CALL_STATE_MANAGER_GET_CALL_LIST_FOR_HMI_SINGLE_CALL =
            HEADER_ID_START + 827;

    public static final int CALL_STATE_MNGER_INCOMING_CALL_DEVICE_ID_NULL = HEADER_ID_START + 828;

    public static final int CALL_STATE_MNGER_INCOMING_CALL_DEVICE_DATA_NULL = HEADER_ID_START + 829;

    public static final int PHONE_SERVICE_LATEST_INTERRUPT_SOURCEID = HEADER_ID_START + 830;

    public static final int PHONE_SERVICE_SWITCH_AUDIO_FOCUS = HEADER_ID_START + 831;

    public static final int PHONE_SERVICE_SWITCH_AUDIO_FOCUS_LATEST_SOURCE = HEADER_ID_START + 832;

    public static final int PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE = HEADER_ID_START + 833;

    public static final int PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_ENABLED = HEADER_ID_START + 834;

    public static final int PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_NOTENABLED = HEADER_ID_START + 835;

    public static final int PS_PHONE_INFOTAIN_SM_AUDIO_CHANGE_IS_ENABLED = HEADER_ID_START + 836;

    public static final int PS_ENCRYPTION_CONSTRUCT_KEYSTORE_ENTRY_ALREADY_EXISTS
            = HEADER_ID_START + 837;

    public static final int PS_ENCRYPTION_DECRYPTED_FILE_BYTES
            = HEADER_ID_START + 838;

    public static final int PS_ENCRYPTION_ENCRYPTED_FILE_BYTES
            = HEADER_ID_START + 839;

    public static final int PS_ENCRYPTION_STARTED_ENCRYPTION
            = HEADER_ID_START + 840;

    public static final int PS_ENCRYPTION_ENCRYPTION_STATUS
            = HEADER_ID_START + 841;

    public static final int PS_ENCRYPTION_STARTED_DECRYPTION
            = HEADER_ID_START + 842;

    public static final int PS_ENCRYPTION_DECRYPTION_STATUS
            = HEADER_ID_START + 843;

    public static final int PS_ENCRYPTION_CONSTRUCT_KEYSTORE_ENTRY_CREATION_EXCEPTION
            = HEADER_ID_START + 844;

    public static final int PS_ENCRYPTION_DECRYPT_FILE_EXCEPTION
            = HEADER_ID_START + 845;

    public static final int PS_ENCRYPTION_ENCRYPT_FILE_EXCEPTION
            = HEADER_ID_START + 846;

    public static final int PS_ENCRYPTION_UTIL_FILE_EXISTING_STATUS
            = HEADER_ID_START + 848;

    public static final int PS_ENCRYPTION_UTIL_DECRYPTION_STATUS
            = HEADER_ID_START + 849;

    public static final int PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_INVALID_DEVICE_ID
            = HEADER_ID_START + 850;

    public static final int PS_PSM_PERFORM_ON_USER_CONNECT_ACTION_DEVICE_ID_NULL
            = HEADER_ID_START + 851;


    public static final int PS_FAVORITE_CONTACT_MANAGER_SHORTCUT_CONTACTS_SIZE
            = HEADER_ID_START + 852;
    public static final int PS_FAVORITE_CONTACT_MANAGER_ADD_SHORTCUT_DATA_NULL
            = HEADER_ID_START + 854;
    public static final int PS_CONTACT_DB_HELPER_REMOVE_SHORTCUT_ENC_FAILED
            = HEADER_ID_START + 855;
    public static final int PHONE_SERVICE_CSM_GET_DEVICE_ON_INCOMING
            = HEADER_ID_START + 856;

    public static final int PHONE_SERVICE_REMOVE_MAP_NO_CALL
            = HEADER_ID_START + 857;

    public static final int PS_ADD_TELECOM_ID_TO_MAP
            = HEADER_ID_START + 858;

    public static final int PHONE_SERVICE_ADD_DEVICE_TO_MAP
            = HEADER_ID_START + 859;

    public static final int PS_CSM_SKIP_CALL_DATA_DEVICE_DATA_NULL
            = HEADER_ID_START + 860;

    public static final int PS_CSM_SKIP_CALL_DATA_DEVICE_ID_AUDIO_IN_MAP
            = HEADER_ID_START + 861;

    public static final int PS_CSM_SKIP_CALL_DATA
            = HEADER_ID_START + 862;

    public static final int PS_CSM_SKIP_CALL
            = HEADER_ID_START + 863;

    public static final int PHONE_SERVICE_REMOVE_MAP_NO_INCOMING_CALL
            = HEADER_ID_START + 864;

    public static final int PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT = HEADER_ID_START + 865;

    public static final int PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_DEVICE_ID_NULL = HEADER_ID_START + 866;

    public static final int PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_DEVICE_LIST_NULL = HEADER_ID_START + 867;

    public static final int PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_DEVICE_DATA_NULL = HEADER_ID_START + 868;


    public static final int PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_SERVICE_NULL = HEADER_ID_START + 870;

    public static final int PS_CONTACT_PROVIDER_MGR_PROVDR_COUNT_LESS = HEADER_ID_START + 871;


    public static final int PS_PISM_AUDIO_MODE_EXCEPTION = HEADER_ID_START + 873;


    public static final int PHONE_SERVICE_ADD_FAVORITE_DBHELPER_IS_NULL
            = HEADER_ID_START + 882;


    public static final int PS_ENCRYPTION_UTIL_DEL_DATABASE_EXCEPTION
            = HEADER_ID_START + 891;

    public static final int PS_ENCRYPTION_UTIL_DEL_DATABASE_STATUS
            = HEADER_ID_START + 892;


    public static final int PS_CONNECT_ISM_MANAGER
            = HEADER_ID_START + 916;

    public static final int PHONE_SERVICE_FAVORITE_CONTACT_TASK_MAP_IS_NULL = HEADER_ID_START
            + 917;

    public static final int PS_FILE_CLOSE_EXCEPTION = HEADER_ID_START + 918;

    public static final int PS_PAM_AUDIO_MANAGER_INTERFACE_NULL
            = HEADER_ID_START + 919;

    public static final int PS_PSM_PHONE_AUDIO_MANAGER_NULL
            = HEADER_ID_START + 920;

    public static final int PHONE_SERVICE_NOTIFIED_CALLLIST
            = HEADER_ID_START + 921;

    public static final int PHONE_SERVICE_ENTERED_SHOW_POPUP
            = HEADER_ID_START + 922;

    public static final int PHONE_SERVICE_MNOTIFIEDCALLLIST
            = HEADER_ID_START + 923;


    public static final int PS_PSM_SYS_PWR_STS_CHANGED_PRVS_STATE
            = HEADER_ID_START + 925;

    public static final int PS_PSM_SYS_PWR_STS_CHANGED_APP_START
            = HEADER_ID_START + 927;

    public static final int PS_PSM_SYS_PWR_STS_CHANGED_APP_STOP
            = HEADER_ID_START + 928;

    public static final int PS_ISNOTIFIED_INCOMINGCALL_IN_PRIVATE
            = HEADER_ID_START + 929;

    public static final int PS_NOTIFIED_CALL_CONTAIN_ONLY_INCOMING
            = HEADER_ID_START + 930;

    public static final int PS_NOTIFIED_INCOMING_CALLDATA
            = HEADER_ID_START + 931;

    public static final int PS_NOTIFIED_INCOMING_CALLDATA_CONTAIN_ONLY_INCOMING
            = HEADER_ID_START + 932;

    public static final int PS_NOTIFIED_NON_INCOMING_CALL_IN_PRIVATE
            = HEADER_ID_START + 933;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_HASHCODE_CURSOR_MOVE_TO_NEXT
            = HEADER_ID_START + 934;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_HASHCODE_CURSOR_NULL
            = HEADER_ID_START + 935;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_HASHCODE_DB_NULL
            = HEADER_ID_START + 936;
    public static final int PS_CONTACT_DB_HELPER_GET_CONTACT_ID_LIST_FOR_HASH_CODE
            = HEADER_ID_START + 937;
    public static final int PS_CONTACTS_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_CURSOR_MOVE_TO_NEXT
            = HEADER_ID_START + 938;
    public static final int PS_CONTACTS_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_CURSOR_NULL
            = HEADER_ID_START + 939;
    public static final int PS_CONTACTS_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_DB_NULL
            = HEADER_ID_START + 940;
    public static final int PS_CONTACT_DB_HELPER_GET_SHORTCUT_FOR_GRAYOUT_LIST_SIZE
            = HEADER_ID_START + 941;
    public static final int PS_CONTACTS_DB_MANAGER_GET_SHORTCUT_FOR_GRAYOUT_DBHELPER_NULL
            = HEADER_ID_START + 942;
    public static final int PS_CONTACTS_DB_MANAGER_GET_CONTACT_IDS_DBHELPER_NULL
            = HEADER_ID_START + 943;
    public static final int PS_CONTACTS_DB_MANAGER_GET_SHORTCUT_FOR_GRAYOUT_PARAM_DEVICE_ID
            = HEADER_ID_START + 944;
    public static final int PS_CONTACTS_DB_MANAGER_GET_SHORTCUT_FOR_GRAYOUT_PARAM_CONTACT_LIST
            = HEADER_ID_START + 945;
    public static final int PS_CONTACTS_DB_MANAGER_GET_CONTACT_IDS_PARAM_DEVICE_ID
            = HEADER_ID_START + 946;
    public static final int PS_CONTACTS_DB_MANAGER_GET_CONTACT_IDS_PARAM_CONTACT_LIST
            = HEADER_ID_START + 947;
    public static final int PS_CONTACTS_MANAGER_BROADCAST_TO_GRAYOUT_SHORTCUT_LIST_NULL
            = HEADER_ID_START + 948;
    public static final int PS_CONTACTS_MANAGER_BROADCAST_TO_GRAYOUT_SHORTCUT_LIST
            = HEADER_ID_START + 949;
    public static final int PS_CONTACTS_MANAGER_BROADCAST_TO_GRAYOUT_CONTEXT_NULL
            = HEADER_ID_START + 950;
    public static final int PS_CONTACTS_DB_MANAGER_REMOVE_CONTACTS_FROM_DATA_DBHELPER_NULL
            = HEADER_ID_START + 951;
    public static final int PS_CONTACTS_DB_HELPER_REMOVE_CONTACTS_FROM_DATA_PARAM_SIZE
            = HEADER_ID_START + 952;
    public static final int PS_CONTACTS_DB_HELPER_REMOVE_CONTACTS_FROM_DATA_DB_NULL
            = HEADER_ID_START + 953;
    public static final int PS_CONTACTS_DB_HELPER_REMOVE_CONTACTS_FROM_DATA_LIST_NULL
            = HEADER_ID_START + 954;
    public static final int PS_CONTACTS_MANAGER_GET_PHONE_DATA_STATUS_DEVICE_NULL
            = HEADER_ID_START + 955;
    public static final int PS_CONTACTS_MANAGER_GET_PHONE_DATA_STATUS_HASHMAP_NULL
            = HEADER_ID_START + 956;
    public static final int PS_CONTACTS_MANAGER_CHECK_NOTIFY_STATUS_DELETE_LIST_SIZE
            = HEADER_ID_START + 957;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_NEW_INSTANCE_CREATED
            = HEADER_ID_START + 958;
    public static final int PS_CIP_SET_CONTACT_DB_HELPER_CONTEXT_NULL
            = HEADER_ID_START + 959;
    public static final int PS_CIP_QUERY_DBHELPER_NULL
            = HEADER_ID_START + 961;
    public static final int PS_CONTACT_FAV_CNT_MGR_SETDB_HELPER_NEW_INSTANCE
            = HEADER_ID_START + 962;
    public static final int PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_CURSOR_NULL_CLOSED
            = HEADER_ID_START + 964;
    public static final int PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_CURSOR_EMPTY
            = HEADER_ID_START + 965;
    public static final int PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_CONTACT_ID
            = HEADER_ID_START + 966;
    public static final int PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_MIME_TYPE
            = HEADER_ID_START + 967;
    public static final int PS_CONTACTS_FETCH_CONTACT_TASK_GET_PHONE_BOOK_CONTEXT_NULL
            = HEADER_ID_START + 968;
    public static final int PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_CURSOR_MOVE_TO_NEXT
            = HEADER_ID_START + 969;
    public static final int PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_CURSOR_NULL
            = HEADER_ID_START + 970;
    public static final int PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_DB_NULL
            = HEADER_ID_START + 971;
    public static final int PS_CONTACTS_DB_HELPER_GET_FAVORITE_CONTACT_ID_LIST_SIZE
            = HEADER_ID_START + 972;
    public static final int PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_DB_NULL
            = HEADER_ID_START + 973;
    public static final int PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_DATA_NULL
            = HEADER_ID_START + 974;
    public static final int PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_ID_LIST_NULL
            = HEADER_ID_START + 975;
    public static final int PS_CONTACTS_DB_HELPER_CHANGE_FAVORITE_LIST_POSITION_CONTACT_NAME_NULL
            = HEADER_ID_START + 976;
    public static final int PS_CONTACT_DB_HELPER_GET_CONTACT_COUNT_FOR_DEVICE
            = HEADER_ID_START + 977;
    public static final int PS_CONTACT_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT_DEVICE_ID
            = HEADER_ID_START + 978;
    public static final int PS_CONTACT_DB_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT_DEVICE_ID
            = HEADER_ID_START + 979;
    public static final int PS_CONTACT_DB_MGR_GET_TOTAL_DOWNLOADED_CONTACTS_COUNT_DEVICE_ID_NULL
            = HEADER_ID_START + 980;
    public static final int PS_PSM_ONAPP_STATUS
            = HEADER_ID_START + 981;
    public static final int PS_PSMNGR_SET_PHONE_CALL_STATUS_INVALID_CALLDATA
            = HEADER_ID_START + 984;

    public static final int PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_ENC_FILE_STATUS
            = HEADER_ID_START + 985;
    public static final int PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_RENAME_STATUS
            = HEADER_ID_START + 986;
    public static final int PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_TEMPFILE_DBFILE_NULL
            = HEADER_ID_START + 987;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_MOV_TO_FRST_FALSE
            = HEADER_ID_START + 988;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SEARCH_RESULT_CURSOR_NULL
            = HEADER_ID_START + 989;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_GET_SRCH_RES_FOR_NUM_CURSOR_COUNT
            = HEADER_ID_START + 990;
    public static final int PS_CONTACTS_DB_MANAGER_RESET_DBHELPER_NEW_INSTANCE
            = HEADER_ID_START + 991;
    public static final int PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_REFRESH_LISTENER_NULL
            = HEADER_ID_START + 992;
    public static final int PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_PH_DB_DEL_STATUS
            = HEADER_ID_START + 993;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_INSTANCE_RESET
            = HEADER_ID_START + 994;
    public static final int PHONE_SERVICE_CHECK_AUDIO_CONNECT_AUDIO_MAP_VALUE
            = HEADER_ID_START + 995;
    public static final int PHONE_SERVICE_CHECK_AUDIO_CONNECT_AUDIO_CONNECT_STATUS
            = HEADER_ID_START + 996;
    public static final int PS_ISM_CALL_STATUS_ALREADY_UPDATED
            = HEADER_ID_START + 997;
    public static final int PS_ISM_CALL_STATUS_UPDATED_TO_ISM
            = HEADER_ID_START + 998;
    public static final int PS_ISM_PHONE_DISPLAY_STATUS_UPDATED_TO_ISM
            = HEADER_ID_START + 999;
    public static final int PS_ISM_POWER_OFF_STATUS_UPDATED_TO_ISM
            = HEADER_ID_START + 1000;
    public static final int PS_ISM_SUBSCRIBED_TO_POWER_OFF_STATE_LISTENER
            = HEADER_ID_START + 1001;
    public static final int PS_ISM_UNSUBSCRIBED_FROM_POWER_OFF_STATE_LISTENER
            = HEADER_ID_START + 1002;
    public static final int PS_ISM_SUBSCRIBED_TO_SYSTEM_STATE_LISTENER
            = HEADER_ID_START + 1003;

    public static final int PS_PH_EXT_IP_KEY_MANAGER_SUBSCRIBE
            = HEADER_ID_START + 1004;
    public static final int PS_PH_EXT_IP_KM_SUB_UNSUB_CALLED_FOR
            = HEADER_ID_START + 1005;
    public static final int PS_PH_EXT_IP_KM_SUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_START
            = HEADER_ID_START + 1006;
    public static final int PS_PH_EXT_IP_KM_SUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_END
            = HEADER_ID_START + 1007;
    public static final int PS_PH_EXT_IP_KM_SUBSCRIBE_SUB_KEY_PRESS_CALLED_FOR_VR_START
            = HEADER_ID_START + 1008;
    public static final int PS_PH_EXT_IP_KM_SUBSCRIBE_SUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_END
            = HEADER_ID_START + 1009;
    public static final int PS_PH_EXT_IP_KEY_MANAGER_UNSUBSCRIBE
            = HEADER_ID_START + 1010;
    public static final int PS_PH_EXT_IP_KM_UNSUB_UNSUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_START
            = HEADER_ID_START + 1011;
    public static final int PS_PH_EXT_IP_KM_UNSUB_UNSUB_KEY_PRESS_CALLED_FOR_ANS_AND_HANG_END
            = HEADER_ID_START + 1012;
    public static final int PS_PH_EXT_IP_KM_UNSUB_KEY_PRESS_CALLED_FOR_VR_START
            = HEADER_ID_START + 1013;

    public static final int PS_PH_EXT_IP_KM_UNSUB_SUB_KEY_PRESS_CALLED_FOR_VR_START
            = HEADER_ID_START + 1015;
    public static final int PS_PH_EXT_IP_KM_UNSUB_SUB_KEY_PRESS_CALLED_FOR_VR_END
            = HEADER_ID_START + 1016;
    public static final int PS_ISM_UNSUBSCRIBED_FROM_SYSTEM_STATE_LISTENER
            = HEADER_ID_START + 1017;
    public static final int PHONE_SRV_ONSTART_COMMAND_HANDLER
            = HEADER_ID_START + 1018;
    public static final int PHONE_SERVICE_CALL_ID_NOT_IN_MAP
            = HEADER_ID_START + 1019;
    public static final int PHONE_SERVICE_PREV_CALL_NULL
            = HEADER_ID_START + 1020;
    public static final int PS_ISM_PHN_DISPLAY_STATUS_ALREADY_UPDATED
            = HEADER_ID_START + 1021;
    public static final int PS_ISM_CALL_STATUS_TURNING_SCREEN_ON
            = HEADER_ID_START + 1022;
    public static final int PS_ISM_CALL_STATUS_TURNING_SCREEN_OFF
            = HEADER_ID_START + 1023;
    public static final int DMSM_BIND_STATUS
            = HEADER_ID_START + 1024;
    public static final int DMSM_ON_PHONE_NUMBER
            = HEADER_ID_START + 1025;
    public static final int DMSM_ON_PHONE_NAME
            = HEADER_ID_START + 1026;
    public static final int DMSM_ON_PHONE_STATUS
            = HEADER_ID_START + 1027;

    public static final int DMSM_ON_SERVICE_DISCONNECTED
            = HEADER_ID_START + 1028;
    public static final int DMSM_ON_SERVICE_CONNECTED
            = HEADER_ID_START + 1029;
    public static final int DMSM_END_CALL_TRIGGERED = HEADER_ID_START + 1031;
    public static final int DMSM_DEVICE_MIRROR_MANAGER_NULL = HEADER_ID_START + 1032;
    public static final int DMSM_SET_PHONE_MUTE_STATUS = HEADER_ID_START + 1033;
    public static final int DMSM_SET_PHONE_HOLD_STATUS = HEADER_ID_START + 1034;
    public static final int DMSM_SET_PHONE_HOOK_STATUS = HEADER_ID_START + 1035;
    public static final int PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_CURRENT_CACHED_LIST
            = HEADER_ID_START + 1036;
    public static final int PHONE_SERVICE_DEFAULT_DURATION_RESET
            = HEADER_ID_START + 1037;

    public static final int DMSM_SEND_CALL_BACK_TO_HMI = HEADER_ID_START + 1038;
    public static final int PS_PSM_DIAL_CONNECTED_DEVICES_LIST_SIZE = HEADER_ID_START + 1039;

    public static final int DMSM_SET_DIAL_TO = HEADER_ID_START + 1040;

    public static final int DMSM_GET_CALL_LIST_TO_HMI = HEADER_ID_START + 1041;
    public static final int DMSM_GET_CURRENT_ACTIVE_CALL_ID = HEADER_ID_START + 1042;
    public static final int DMSM_GET_CALL_LIST_FOR_HMI = HEADER_ID_START + 1043;
    public static final int DMSM_CREATE_CALL_DATA_FOR_STATUS = HEADER_ID_START + 1044;
    public static final int DMSM_CREATE_CALL_DATA = HEADER_ID_START + 1045;
    public static final int DMSM_CONVERT_CALL_STATUS_FOR_HMI_DMM_STATUS = HEADER_ID_START + 1046;
    public static final int DMSM_CONVERT_CALL_STATUS_FOR_HMI_DM_STATUS = HEADER_ID_START + 1047;
    public static final int DMSM_RESET_CALL_DETAILS = HEADER_ID_START + 1048;
    public static final int PSM_NOTIFY_PROFILE_STATUS_CHANGED_DEVICE_ID = HEADER_ID_START + 1049;
    public static final int PSM_NOTIFY_PROFILE_STATUS_CHANGED_PROFIL_TYPE = HEADER_ID_START + 1050;
    public static final int PSM_TERMINATE_CALL_IS_CARPLAY_DATA = HEADER_ID_START + 1051;
    public static final int PSM_HOLD_CALL_IS_CARPLAY_DATA = HEADER_ID_START + 1052;
    public static final int PSM_UNHOLD_CALL_IS_CARPLAY_DATA = HEADER_ID_START + 1053;
    public static final int DMSM_GET_CALL_LIST_FOR_HMI_CALL_STATUS = HEADER_ID_START + 1054;

    public static final int DMSM_ON_MUTE_STATUS_CHANGE = HEADER_ID_START + 1055;
    public static final int DMSM_GET_MUTE_STATUS = HEADER_ID_START + 1056;

    public static final int PS_PHONE_SERVICE_MANAGER_SHORTCUT_CONTACTS_SIZE
            = HEADER_ID_START + 1057;
    public static final int PHONE_SERVICE_REMOVE_SHORTCUTS_EXCEPTION = HEADER_ID_START
            + 1058;
    public static final int PHONE_SERVICE_REMOVE_SHORTCUTS_DEVICE_ID_NULL = HEADER_ID_START
            + 1059;
    public static final int PS_PHONE_SERVICE_MANAGER_REMOVE_SHORTCUT_DEVICE_ID
            = HEADER_ID_START + 1060;
    public static final int PS_FAVORITE_CONTACT_MANAGER_GET_SHORTCUT_CONTACTS_DB_HELPER_NULL
            = HEADER_ID_START + 1061;

    public static final int PSM_MUTE_CALL_IS_CARPLAY_EVENT = HEADER_ID_START + 1062;
    public static final int PSM_MUTE_CALL_IS_CARPLAY_MUTE_STATUS = HEADER_ID_START + 1063;
    public static final int PSM_UNHOLD_CALL_IS_CARPLAY_DATA_TOUCH = HEADER_ID_START + 1064;
    public static final int PS_PAM_AUDIO_INTERRUPT_REQUEST
            = HEADER_ID_START + 1065;
    public static final int PS_PAM_AUDIO_INTERRUPT_REQUEST_NOT_VALID
            = HEADER_ID_START + 1066;
    public static final int PS_CSM_CHECK_NO_CALL
            = HEADER_ID_START + 1067;
    public static final int PS_SRV_BIND_ESM_SRV_MNGR
            = HEADER_ID_START + 1068;
    public static final int PS_SRV_BIND_ESM_SRV_MNGR_SRV_CONNECTED
            = HEADER_ID_START + 1069;
    public static final int PS_SRV_BIND_ESM_SRV_MNGR_SRV_DISCONNECTED
            = HEADER_ID_START + 1070;
    public static final int PHONE_SERVICE_CALL_LAST_BROADCAST_CALLDATA
            = HEADER_ID_START + 1071;
    public static final int PS_SYS_SRV_NOTIFY_STATUS_VALUES
            = HEADER_ID_START + 1072;
    public static final int PS_SYS_SRV_MISSED_CALL_NOTIFICATION_ENABLED_STATUS
            = HEADER_ID_START + 1073;
    public static final int PS_SYS_SRV_POPUP_CLUSTER_ENABLED_STATUS
            = HEADER_ID_START + 1074;
    public static final int PS_SYS_SRV_GET_SYSTEM_STATUS
            = HEADER_ID_START + 1075;
    public static final int PS_SYS_SRV_GET_STATUS_REMOTE_EXCEPTION
            = HEADER_ID_START + 1076;
    public static final int PS_SYS_SRV_GET_SYSTEM_STATUS_TYPE
            = HEADER_ID_START + 1077;
    public static final int PS_SSIM_HANDLE_REPETITION_ENABLE_STATUS
            = HEADER_ID_START + 1078;
    public static final int PS_IPC_PSM_PHONE_REPETITION_ENABLE_STATUS =
            HEADER_ID_START + 1079;
    public static final int PS_IPC_PSM_SET_SYSTEM_STATE =
            HEADER_ID_START + 1080;
    public static final int PS_PSM_GET_PHONE_BROWSING_STATUS_DEVICE_ID =
            HEADER_ID_START + 1081;
    public static final int PS_PSM_NOTIFY_SYSTEM_SETTINGS_STATE_CHANGED_REMOTE_EXCEPTION =
            HEADER_ID_START + 1082;
    public static final int PS_PSM_GET_PHONE_BROWSING_STATUS_DEVICE_DATA_NULL =
            HEADER_ID_START + 1083;
    public static final int PHONE_SERVICE_IPC_MANAGER_SORTED_LIST_SIZE = HEADER_ID_START + 1086;
    public static final int PHONE_SERVICE_IPC_MANAGER_SORTED_DEFAULT_CALL_TYPE = HEADER_ID_START
            + 1087;
    public static final int PHONE_SERVICE_CSM_PROJECTION_ACTIVE_CALL_END = HEADER_ID_START + 1088;

    public static final int PS_PSM_BTSA_ONLYCHECK
            = HEADER_ID_START + 1088;
    public static final int PS_PSM_BTSA_ONLYCHECK_STATUS
            = HEADER_ID_START + 1089;
    public static final int PS_PSM_GET_DEVICE_DATA_FOR_IPC_REMOTE_EXCEPTION
            = HEADER_ID_START + 1090;
    public static final int PS_IPC_PSM_NOTIFY_ON_CALL_STATE_CHANGE
            = HEADER_ID_START + 1091;
    public static final int PS_IPC_PSM_NOTIFY_ON_CONNECTION_STATUS_CHANGE_DEVICE_NAME
            = HEADER_ID_START + 1092;
    public static final int PS_IPC_PSM_NOTIFY_MULTI_CALL_LIST_CALL_STATUS
            = HEADER_ID_START + 1093;
    public static final int PS_IPC_PSM_PHONE_REPETITION_STATUS =
            HEADER_ID_START + 1094;
    public static final int PS_IPC_PSM_NOTIFY_IPC_CALL_HANDLER_TYPE =
            HEADER_ID_START + 1095;
    public static final int PS_IPC_PSM_NOTIFY_IPC_CONNECTION_STATUS_HANDLER_TYPE =
            HEADER_ID_START + 1096;
    public static final int PS_PSM_NOTIFY_DEVICE_DETAILS_CHANGE_AG_EVENT_TYPE =
            HEADER_ID_START + 1097;

    public static final int PHONE_SERVICE_IPC_MANAGER_GET_FAVORITE_LIST = HEADER_ID_START + 1098;
    public static final int PHONE_SERVICE_IPC_MANAGER_GET_RECENT_CALL_LIST = HEADER_ID_START + 1099;
    public static final int PHONE_SERVICE_IPC_MANAGER_NOTIFY_DISPLAY_INFO = HEADER_ID_START + 1100;


    public static final int DEVICE_VARIANT_TYPE_WL = HEADER_ID_START + 1101;
    public static final int DEVICE_VARIANT_TYPE_NON_WL = HEADER_ID_START + 1102;
    public static final int PHONE_SERVICE_REMOVED_DEVICE_FROM_INCOMING_MAP = HEADER_ID_START + 1103;
    public static final int PHONE_SERVICE_REMOVED_DEVICE_FROM_OUTGOING_MAP = HEADER_ID_START + 1104;
    public static final int PHONE_SERVICE_REMOVED_DEVICE_FROM_MISSED_MAP = HEADER_ID_START + 1105;
    public static final int PHONE_SERVICE_RECENT_LIST_BY_TYPE = HEADER_ID_START + 1106;
    public static final int PHONE_SERVICE_UTIL_FORMAT_SCREEN_SIZE_NULL =
            HEADER_ID_START + 1107;

    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_DB_NULL
            = HEADER_ID_START + 1108;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_CURSOR_NULL
            = HEADER_ID_START + 1109;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_CURSOR_MOVE_TO_NEXT
            = HEADER_ID_START + 1110;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_HASHCODE_WITH_IMAGE_LIST_SIZE
            = HEADER_ID_START + 1111;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_DB_NULL
            = HEADER_ID_START + 1112;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_CURSOR_NULL
            = HEADER_ID_START + 1113;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_CURSOR_MOVE_TO_NEXT
            = HEADER_ID_START + 1114;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_WITH_IMAGE_LIST_SIZE
            = HEADER_ID_START + 1115;
    public static final int PS_CONTACTS_DB_HELPER_REMOVE_CONTACT_IMAGE_DB_NULL
            = HEADER_ID_START + 1116;
    public static final int PS_CONTACTS_DB_HELPER_UPDATE_CONTACT_IMAGE_DB_NULL
            = HEADER_ID_START + 1117;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_IMAGE_DB_NULL
            = HEADER_ID_START + 1118;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_IMAGE_CURSOR_NULL
            = HEADER_ID_START + 1119;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_CURSOR_MOVE_TO_NEXT
            = HEADER_ID_START + 1120;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_IMAGE_ARRAY
            = HEADER_ID_START + 1121;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_DB_NULL
            = HEADER_ID_START + 1122;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_CURSOR_NULL
            = HEADER_ID_START + 1123;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID_MOVE_TO_NEXT
            = HEADER_ID_START + 1124;
    public static final int PS_CONTACTS_DB_HELPER_GET_CONTACT_ID
            = HEADER_ID_START + 1125;
    public static final int PS_UPDATE_CONTACT_IMAGE_DB_HELPER_NULL
            = HEADER_ID_START + 1126;
    public static final int PS_UPDATE_CONTACT_IMAGE_EXECUTE_PARAMS
            = HEADER_ID_START + 1127;
    public static final int PS_UPDATE_CONTACT_IMAGE_CONTACT_ID
            = HEADER_ID_START + 1128;
    public static final int PS_UPDATE_CONTACT_IMAGE_EQUAL
            = HEADER_ID_START + 1129;
    public static final int PS_CONTACTS_DB_HELPER_REMOVE_IMAGE_DEVICE_ID_NULL
            = HEADER_ID_START + 1130;
    public static final int PS_CONTACTS_DB_HELPER_UPDATE_CONTACT_IMAGE_NULL
            = HEADER_ID_START + 1131;

    public static final int PS_CSM_IS_CALL_FROM_OWN_NUMBER_CALLDATA_NULL
            = HEADER_ID_START + 1132;
    public static final int PHONE_SERVICE_IS_CALL_FROM_OWN_NUMBER
            = HEADER_ID_START + 1133;
    public static final int PSM_NOTIFY_DEVICE_PHONENUMBER_DEVICEID
            = HEADER_ID_START + 1134;
    public static final int PSM_NOTIFY_DEVICE_PHONENUMBER
            = HEADER_ID_START + 1135;
    public static final int PSM_NOTIFY_DEVICE_PHONENUMBER_FORMATTED
            = HEADER_ID_START + 1136;
    public static final int PSM_GET_OWN_PHONENUMBER_NOTIFIED_PHONENUMBER
            = HEADER_ID_START + 1137;
    public static final int PSM_GET_OWN_PHONENUMBER_CALLDATA_PHONENUMBER
            = HEADER_ID_START + 1138;
    public static final int PSM_GET_OWN_PHONE_NUMBER_IS_CALL_FROM_OWN_NUMBER
            = HEADER_ID_START + 1139;
    public static final int PSM_REMOVED_PHONENUMBER_ON_DISCONNECT
            = HEADER_ID_START + 1140;
    public static final int PS_PSM_FORMAT_PHN_NUMBER_DIGITS_ONLY_IS_NULL
            = HEADER_ID_START + 1141;
    public static final int PS_PSM_FORMAT_PHN_NUMBER_IS_NULL
            = HEADER_ID_START + 1142;
    public static final int PS_CSM_MANAGE_FAKE_CALL_STATUS = HEADER_ID_START + 1144;
    public static final int PHONE_SERVICE_CALL_ADDED_CALL_IN_SAME_NUMBER = HEADER_ID_START + 1145;
    public static final int PSM_GET_OWN_PHONENUMBER_CALL_DETAILS_NULL = HEADER_ID_START + 1146;
    public static final int PHONE_SERVICE_CALL_DETAILS_CHANGED_IN_SAME_NUMBER = HEADER_ID_START + 1147;

    public static final int PS_PSM_PROJECTION_REQUEST_ONGOING_EXCEPTION
            = HEADER_ID_START + 1148;
    public static final int PS_PSM_PROJECTION_REQUEST_ONGOING
            = HEADER_ID_START + 1149;
    public static final int PS_PSM_PROJECTION_ACTIVE
            = HEADER_ID_START + 1150;
    public static final int PS_PSM_PROJECTION_ACTIVE_EXCEPTION
            = HEADER_ID_START + 1151;
    public static final int PS_CSM_PROJECTION_ACTIVE_CALL
            = HEADER_ID_START + 1152;
    public static final int PS_CSM_PROJECTION_REQUEST_ONGOING_ACTIVE_CALL
            = HEADER_ID_START + 1153;
    public static final int PS_CSM_PROJECTION_ACTIVE_HOLD_CALL
            = HEADER_ID_START + 1154;
    public static final int PS_CSM_PROJECTION_REQUEST_ONGOING_HOLD_CALL
            = HEADER_ID_START + 1155;
    public static final int PS_CSM_PROJECTION_CONNECTION_STATUS_CHANGE
            = HEADER_ID_START + 1156;

    public static final int PS_CSM_PROJECTION_CONNECTION_STATUS_CHANGE_DEVICE
            = HEADER_ID_START + 1157;
    public static final int PS_PSM_NOTIFY_AUDIO_STATE_CHANGE =
            HEADER_ID_START + 1158;
    public static final int PS_IPC_PSM_GET_DEVICE_NAME =
            HEADER_ID_START + 1159;
    public static final int PS_VEHICLE_CONFIG_MANAGER_ERROR_STATUS
            = HEADER_ID_START + 1160;
    public static final int PS_PSM_BROWSING_VEHICLE_MODEL_ERROR_STATUS
            = HEADER_ID_START + 1162;
    public static final int PS_PSM_PHONE_STATUS_VEHICLE_MODEL_ERROR_STATUS
            = HEADER_ID_START + 1163;
    /**
     * Log id for PHONE_SERVICE_DEVICE_MIRRORING_SERVICE
     */
    public static final int PHONE_SERVICE_DEVICE_MIRRORING_NO_SUCH_ALGORITHM_EXCEPTION = HEADER_ID_START
            + 1164;
    public static final int PS_CALL_STATE_MANAGER_CALL_COUNT
            = HEADER_ID_START + 1165;

    public static final int PS_CALL_STATE_MANAGER_CALL_ACTIVE
            = HEADER_ID_START + 1166;

    public static final int PS_PSM_NOTIFY_IPC_CONNECTION_STATUS_ALREADY_DONE
            = HEADER_ID_START + 1168;

    public static final int PS_PSM_NOTIFY_IPC_PHONE_CONNECTION_STATUS_MIPC_PHONE_SERVICE_MANAGER_STATUS
            = HEADER_ID_START + 1169;

    public static final int HFP_CONNECTED_DEVICE_LIST_SIZE = HEADER_ID_START + 1172;
    public static final int IPSM_NOTIFY_IPC_CONNECTION_STATUS_SAME_TYPE_BLOCKED = HEADER_ID_START
            + 1174;
    public static final int IPSM_NOTIFY_IPC_CALL_STATUS_NOT_PHONE_REPETITION =
            HEADER_ID_START + 1175;
    public static final int PSM_NOTIFY_CONNECTION_STATUS_TO_IPC_BLOCKED_DURING_CALL
            = HEADER_ID_START + 1176;
    public static final int PSM_NOTIFY_CONNECTION_STATUS_TO_IPC
            = HEADER_ID_START + 1177;
    public static final int PS_CSM_PROJ_LISTNR_DEV_CHANGE_REMOVED_DATA
            = HEADER_ID_START + 1179;
    public static final int PS_CSM_POPULATE_CONN_MAP_AA_CONN_MAP
            = HEADER_ID_START + 1181;
    public static final int PS_CSM_ISANDROID_PROJ_ACTIVE_AA_CONN_MAP
            = HEADER_ID_START + 1182;
    public static final int PS_CSM_PROJ_CONN_STATUS_CHANGED_AA_CONN_MAP
            = HEADER_ID_START + 1183;

    public static final int PS_PSM_PROJ_LISTNR_DEV_STATUS
            = HEADER_ID_START + 1184;
    public static final int PS_PSM_PROJ_LISTNR_DEV_STATUS_DATA
            = HEADER_ID_START + 1185;
    public static final int PS_PSM_PROJ_LISTNR_DEV_CHANGE_ADDED_DATA
            = HEADER_ID_START + 1186;
    public static final int PS_PSM_PROJ_LISTNR_DEV_CHANGE_REMOVED_DATA
            = HEADER_ID_START + 1188;
    public static final int PS_CSM_PROJ_LISTNR_DEV_STATUS
            = HEADER_ID_START + 1189;
    public static final int PS_CSM_PROJ_LISTNR_DEV_STATUS_DATA
            = HEADER_ID_START + 1190;
    public static final int PS_CSM_PROJ_LISTNR_DEV_CHANGE_ADDED_DATA
            = HEADER_ID_START + 1191;
    public static final int PS_CSM_UPDATE_CONN_MAP_DEVICES_DEVICE_LIST_MAP
            = HEADER_ID_START + 1194;
    public static final int PS_CALL_STATE_MNGR_NOT_FAKE_ID = HEADER_ID_START + 1198;
    public static final int PS_CALL_STATE_MNGR_FAKE_ID_UPDATED = HEADER_ID_START + 1199;
    public static final int PS_CALL_STATE_MNGR_AA_CONNECTION_MAP_SIZE = HEADER_ID_START + 1200;
    public static final int PS_CALL_STATE_MNGR_CP_CONNECTION_MAP_SIZE = HEADER_ID_START + 1201;
    public static final int PS_CALL_STATE_MNGR_HFP_CONNECTION_SIZE = HEADER_ID_START + 1202;
    public static final int PS_CALL_STATE_MANAGER_ACTUAL_DEVICE_ID = HEADER_ID_START + 1203;
    public static final int PS_CSM_PROJ_CONN_STATUS_CHANGED_DEVICE_ID_NULL = HEADER_ID_START + 1204;
    public static final int PS_CSM_PROJ_CONN_STATUS_CHANGED_CP_CONN_MAP = HEADER_ID_START + 1205;
    public static final int PS_CALL_STATE_MANAGER_CHECK_DEVICE_ID = HEADER_ID_START + 1206;
    public static final int PS_CALL_STATE_MNGR_PAIRED_LIST_EMPTY = HEADER_ID_START + 1207;

    public static final int PS_ISM_CALL_STATUS_PROJECTION_ACTIVE = HEADER_ID_START + 1208;
    public static final int PS_ISM_IS_ANY_PROJECTION_ACTIVE_PSM_NULL = HEADER_ID_START + 1209;
    public static final int PS_ISM_IS_ANY_PROJECTION_ACTIVE = HEADER_ID_START + 1210;

    public static final int PS_CSM_NOTIFY_IPC_CALL_HANDLER_NOTIFY_CARPLAY_ACTIVE =
            HEADER_ID_START + 1211;

    public static final int PS_PAM_APPLE_DEVICE_DEVICEID = HEADER_ID_START + 1212;
    public static final int PS_PAM_APPLE_DEVICE_STATUS = HEADER_ID_START + 1213;

    public static final int PS_CSM_CHECK_SCO_FOR_RING = HEADER_ID_START + 1214;
    public static final int PS_CSM_CHECK_SCO_FOR_RING_TIMER_STARTED = HEADER_ID_START + 1215;
    public static final int PS_CSM_RING_TIMER_ONFINISH = HEADER_ID_START + 1216;

    public static final int PS_PAM_APPLE_DEVICE_NULL = HEADER_ID_START + 1217;
    public static final int PS_CSM_CHECK_SCO_FOR_RING_DEVICEID = HEADER_ID_START + 1218;
    public static final int PS_CSM_CHECK_SCO_FOR_RING_CALLDATA_NULL = HEADER_ID_START + 1219;
    public static final int CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_CHAR_COUNT = HEADER_ID_START
            + 1221;
    public static final int PHONE_SERVICE_LATEST_INTERRUPT_SOURCEID_SET = HEADER_ID_START + 1222;
    public static final int PHONE_SERVICE_SAVE_PHONE_BOOK_TASK_IN_BG_CURRENT_CONTACT_HASH_SIZE
            = HEADER_ID_START + 1223;
    public static final int PS_CSM_START_INTERRUPT_DELAY_TIMER_FINISH = HEADER_ID_START + 1224;

    public static final int PHONE_SERVICE_CALL_BROADCAST_TO_CLOSE_INCOMING = HEADER_ID_START + 1225;

    public static final int PHONE_SERVICE_ISINCOMING_CALL_OPEN_STATUS_FALSE = HEADER_ID_START + 1227;

    public static final int PS_PSM_SET_IS_INCOMING_CALL_OPEN_STATUS = HEADER_ID_START + 1228;

    public static final int PHONE_SERVICE_IS_CALL_IS_INCOMING_CALL_AVAILABLE = HEADER_ID_START + 1229;

    public static final int PS_CSM_NOT_SKIP_CALL_TERMINATED = HEADER_ID_START + 1230;
    public static final int PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_ENC_FILE_NOT_FOUND = HEADER_ID_START
            + 1231;
    public static final int PHONE_SERVICE_LAST_INCOMING_CALL_STATUS_CHANGED = HEADER_ID_START + 1232;
    public static final int PS_PAM_RECALL_SWITCH_AUDIO_FOCUS = HEADER_ID_START + 1233;
    public static final int PS_PAM_RECALL_SWITCH_AUDIO_FOCUS_RUN = HEADER_ID_START + 1234;
    public static final int PS_PAM_RECALL_SWITCH_AUDIO_FOCUS_RUN_INVALID = HEADER_ID_START + 1235;

    public static final int PS_CSM_GET_CALL_LIST_FOR_AUDIO = HEADER_ID_START
            + 1236;
    public static final int PS_CSM_GET_CALL_LIST_FOR_AUDIO_CALL_DATA = HEADER_ID_START
            + 1237;
    public static final int PS_PSM_ON_ANSWER_HARD_KEY_CALL_LIST_SAME_DEVICE = HEADER_ID_START
            + 1239;


    public static final int PS_GET_FAVORITE_CONTACT_REMOTE_EXCEPTION = HEADER_ID_START
            + 1240;
    public static final int PHONE_SERVICE_IPC_MANAGER_EMPTY_FAVORITE_LIST = HEADER_ID_START + 1242;
    public static final int PHONE_SERVICE_IPC_MANAGER_FULL_FAVORITE_LIST = HEADER_ID_START + 1243;
    public static final int PHONE_SERVICE_IPC_MANAGER_UPDATED_FAVORITE_LIST = HEADER_ID_START + 1244;
    public static final int PHONE_SERVICE_IPC_MANAGER_LAST_MULTIFRAME_FAVOURITE = HEADER_ID_START + 1245;
    public static final int PHONE_SERVICE_IPC_MANAGER_LAST_MULTIFRAME_CALL = HEADER_ID_START + 1246;
    public static final int PHONE_SERVICE_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT = HEADER_ID_START + 1247;


    public static final int PHONE_SERVICE_UN_REGISTER_TUNE_SCROLL = HEADER_ID_START
            + 1249;
    public static final int PHONE_SERVICE_REGISTER_THREAD_COMPLETE = HEADER_ID_START
            + 1250;


    public static final int PS_PSM_GET_SYSTEM_SETTINGS_VALUE = HEADER_ID_START + 1252;
    public static final int PS_PSM_GET_SYSTEM_SETTINGS_FOR_TYPE = HEADER_ID_START + 1253;
    public static final int PHONE_SERVICE_NOTIFY_MISSED_CALL_MESSAGE_STATUS =
            HEADER_ID_START + 1254;
    public static final int FETCH_CONTACT_TASK_PHONETIC_NAME_EMPTY =
            HEADER_ID_START + 1255;
    public static final int CONTACTS_DB_HELPER_QUERY_FOR_APAC_PARAMETERS =
            HEADER_ID_START + 1256;
    public static final int CONTACTS_DB_HELPER_ARGS_FOR_APAC_PARAMETERS =
            HEADER_ID_START + 1257;

    // CANSIGNAL Service IDS
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_CAN_SIGNAL_BINDER = HEADER_ID_START
            + 1258;

    public static final int CANSIGNAL_SERVICE_SET_CPUCOM_SERVICE_BINDER_INSTANCE =
            HEADER_ID_START + 1259;
    public static final int CPUCOM_NULL_BINDER_RECEIVED =
            HEADER_ID_START + 1260;
    public static final int CANSIGNALCPU_SENDCMND =
            HEADER_ID_START + 1261;

    public static final int CPUCOM_MGR_NULL_RECEIVED =
            HEADER_ID_START + 1263;
    public static final int CPUCOM_ONCANSIGNALSTATE_RECEIVED =
            HEADER_ID_START + 1264;
    public static final int CPUCOM_CAN_CALL_ACTION_UPDATE_NOTIFICATION =
            HEADER_ID_START + 1265;
    public static final int CPUCOM_CAN_VR_ACTION_UPDATE_NOTIFICATION =
            HEADER_ID_START + 1266;
    public static final int CANSIGNAL_CPU_MANAGER =
            HEADER_ID_START + 1267;
    public static final int CANSIGNAL_CPU_MANAGER_NULL =
            HEADER_ID_START + 1268;
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_CAN_SIGNAL_MGR_NOT_NULL =
            HEADER_ID_START + 1269;
    public static final int PHONE_SERVICE_CONNECTING_TO_THE_CAN_SIGNAL_MGR_NULL =
            HEADER_ID_START + 1270;
    public static final int PHONE_SERVICE_CALLSTATE_VCPU =
            HEADER_ID_START + 1271;
    public static final int PHONE_SERVICE_VR_STATE_VCPU =
            HEADER_ID_START + 1272;
    public static final int CPUCOM_ONCANSIGNALSTATE_CALL =
            HEADER_ID_START + 1273;
    public static final int CPUCOM_ONCANSIGNALSTATE_VR =
            HEADER_ID_START + 1274;
    public static final int APAC_MARKET_AREA_COUNTRY_CODE =
            HEADER_ID_START + 1275;
    public static final int PHONE_SERVICE_UTILITIES_GET_MARKET_AREA =
            HEADER_ID_START + 1276;
    public static final int PHONE_SERVICE_UTILITIES_GET_COUNTRY_CODE =
            HEADER_ID_START + 1277;
    public static final int CONTACTS_SORTING_MANAGER_MARKET_AREA =
            HEADER_ID_START + 1278;
    public static final int APAC_MARKET_AREA_SORT_CONTACT_ENTRIES_SIZE =
            HEADER_ID_START + 1279;
    public static final int PS_IPCPSM_NOTIFY_IPC_CLEAR_PHONE_STATUS =
            HEADER_ID_START + 1280;
    public static final int PS_IPC_MNGR_TRANSMISSION_ACKNOWLEDGEMENT_SUCCESS =
            HEADER_ID_START + 1281;
    public static final int PHONE_SERVICE_IPC_MANAGER_DEVICE_DETAILS_CHANGE =
            HEADER_ID_START + 1282;
    public static final int PHONE_SERVICE_NOTIFICATION_FOR_PHONE_CONNECTED = HEADER_ID_START
            + 1283;
    public static final int PHONE_SERVICE_VEHICLE_MODEL_SUPPORT_FOR_IPC = HEADER_ID_START
            + 1284;
    public static final int PS_IPCPSM_NOTIFY_DISPLAY_INFO_FROM_IPC = HEADER_ID_START
            + 1285;
    public static final int PS_IPC_PSM_NOTIFY_SINGLE_CALL_LIST_CALL_STATUS
            = HEADER_ID_START + 1286;

    public static final int PS_CALL_BROADCAST_TO_CLOSE_INCOMING_CALLDATA =
            HEADER_ID_START + 1287;

    public static final int PHONE_SERVICE_CLOSE_INCOMING_CALL_POPUP_SEND_BROADCAST_TO_CLOSE =
            HEADER_ID_START + 1288;

    public static final int PHONE_SERVICE_CALL_BROADCAST_TO_CLOSE_INCOMING_CALLDATA_IS_NULL =
            HEADER_ID_START + 1289;

    public static final int CONTACTS_DB_HELPER_UPDATE_CONTACT_LIST_POSITION =
            HEADER_ID_START + 1290;

    public static final int PS_SPM_GET_MAX_CONTACT_EXCEPTION =
            HEADER_ID_START + 1291;
    public static final int PS_SPM_GET_MAX_CONTACT_PREF_NULL =
            HEADER_ID_START + 1292;
    public static final int PS_CM_SHARED_PREF_MAX_LIMIT_MAP =
            HEADER_ID_START + 1293;
    public static final int PS_RLPM_CHECK_FAV =
            HEADER_ID_START + 1294;
    public static final int PS_CONTACT_DB_HELPER_INSERT_CONTACTS_LIST_PINYIN_NAME =
            HEADER_ID_START + 1296;
    public static final int PS_CHINESE_CONTACT_LIST_COMPARATOR =
            HEADER_ID_START + 1297;
    public static final int PS_PSM_CAR_PLAY_PROJECTION_ACTIVE =
            HEADER_ID_START + 1298;
    public static final int PS_PSM_ANDROID_AUTO_PROJECTION_ACTIVE =
            HEADER_ID_START + 1299;

    public static final int PS_CSM_CALL_DATA_LIST_DEVICEID = HEADER_ID_START + 1300;
    public static final int PS_CSM_CALL_STATUS_NOT_AS_EXPECTED = HEADER_ID_START + 1301;
    public static final int PHONE_SERVICE_CSM_CALL_STATE = HEADER_ID_START + 1302;
    public static final int PS_CSM_INCOMING_CALL_DATA_NULL = HEADER_ID_START + 1303;
    public static final int PS_CSM_CALL_STATE_IS_NOT_INCOMING = HEADER_ID_START + 1304;
    public static final int PS_CSM_CHECK_AUTO_CONNECTED_CALL_STATUS = HEADER_ID_START + 1305;
    public static final int PS_CSM_IS_CHECK_CALL_DATA_LIST_AUTO_CONNECTED_IS_EMPTY =
            HEADER_ID_START + 1306;
    public static final int PS_CSM_SEND_INCOMINGCALL_BROADCAST_IN_SAME_DEVICE =
            HEADER_ID_START + 1307;
    public static final int PS_CSM_GET_CALL_LIST_FROM_HMI_AUDIO_DATA_MAP_IS_NULL =
            HEADER_ID_START + 1308;
    public static final int PS_CSM_LASTINCOMIMG_CALL_STATUS_CHANGED_CALLDATA_NULL =
            HEADER_ID_START + 1309;
    public static final int PS_CSM_NOTIFIED_INCOMING_DATA_NOTIFIED_CALLLIST_NULL =
            HEADER_ID_START + 1310;
    public static final int PS_CSM_NOTIFIED_INCOMING_DATA_NULL = HEADER_ID_START + 1311;
    public static final int PS_CSM_NOTIFICATION_CONTAINS_ONLY_INCOMING_CALLDATA_IS_NULL =
            HEADER_ID_START + 1312;
    public static final int PS_CSM_NON_INCOMING_IN_PRIVATE_CALLDATA_IS_NULL =
            HEADER_ID_START + 1313;
    public static final int PS_CSM_VALID_AND_AUDIO_CONNECTED_CALLDATA_IS_NULL =
            HEADER_ID_START + 1314;
    public static final int PS_CSM_SHOW_POPUP_ON_NEW_CALL_CALLDATA_IS_NULL =
            HEADER_ID_START + 1315;
    public static final int PS_CSM_CHECK_AUTOCONNECTED_DEVICE_STATUS_FALSE =
            HEADER_ID_START + 1316;
    public static final int PS_CSM_CHECK_AND_NOTIFY_MISS_CALL_IS_NULL =
            HEADER_ID_START + 1317;
    public static final int PS_PSM_GET_CURRENT_CALL_LIST_IS_NULL =
            HEADER_ID_START + 1318;
    public static final int PS_PSM_UNHOLD_CP_CALL_DEVICE_MIRROR_SERVICE_MANAGER_NULL =
            HEADER_ID_START + 1319;
    public static final int PS_PSM_HOLD_CP_CALL_DEVICE_MIRROR_SERVICE_MANAGER_NULL =
            HEADER_ID_START + 1320;
    public static final int PS_PSM_SYS_SETTING_VAL_DEVICE_MIRROR_SERVICE_MANAGER_NULL =
            HEADER_ID_START + 1321;
    public static final int PS_PSM_NO_INCOMING_CALL_AVAILABLE_CALL_DATA_LIST_NULL =
            HEADER_ID_START + 1323;
    public static final int PS_PSM_CONNECTED_DEVICE_LIST_MAP_IS_NULL =
            HEADER_ID_START + 1324;
    public static final int PS_PSM_PHONE_BOOK_DB_REFRESH_FAVORITECONTACT_MANAGER_IS_NULL =
            HEADER_ID_START + 1325;
    public static final int PS_PSM_NOTIFY_CALL_STATE_TO_VCPU_CALL_DATA_IS_NULL =
            HEADER_ID_START + 1326;
    public static final int PS_PH_EXT_IP_KM_UNSUBSCRIBE_KEY_PRESS_CALLED_FOR_MEDIA_KEYS =
            HEADER_ID_START + 1328;
    public static final int PS_PH_EXT_IP_KM_SUBSCRIBE_KEY_PRESS_CALLED_FOR_MEDIA_KEYS =
            HEADER_ID_START + 1329;
    public static final int PSM_SET_CALL_STATUS_TO_EIKM_CALL_ACTIVE_STATUS =
            HEADER_ID_START + 1330;
    public static final int PS_DM_TBM_CALL_STATE_CHANGED = HEADER_ID_START + 1331;
    public static final int PS_GET_E_CALL_STATUS = HEADER_ID_START + 1332;
    public static final int PS_JAPANESE_CONTACT_LIST_COMPARATOR_PARSE_EXCEPTION
            = HEADER_ID_START + 1333;

    public static final int PHONE_SERVICE_PROXY_TBM_STATUS = HEADER_ID_START
            + 1334;

    public static final int PS_PSM_GET_TBM_STATUS_FAILURE_OCCURRED = HEADER_ID_START
            + 1335;

    public static final int PS_PSM_GET_TBM_STATUS_READER_SERVICE_NULL = HEADER_ID_START
            + 1336;

    public static final int PS_PSM_GET_TBM_STATUS_CONFIG_MANAGER_NULL = HEADER_ID_START
            + 1337;

    public static final int PHONE_SERVICE_ECALL_EMERGENCY_NUMBERS = HEADER_ID_START
            + 1338;

    public static final int PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL
            = HEADER_ID_START + 1339;

    public static final int PHONE_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL
            = HEADER_ID_START + 1340;

    public static final int PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA
            = HEADER_ID_START + 1341;

    public static final int PHONE_SERVICE_MANAGER_GET_SEARCH_LIST_SIZE = HEADER_ID_START + 1342;

    public static final int PHONE_SRV_GET_ACTIVE_PHONE_EXECEPTION = HEADER_ID_START + 1343;

    public static final int PHONE_SRV_PHONE_STATUS = HEADER_ID_START + 1344;

    public static final int PHONE_SRV_SIRI_STATUS = HEADER_ID_START + 1345;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_INS_CONTACT_LIST_MARKET_AREA
            = HEADER_ID_START + 1346;

    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_INS_CONTACT_LIST_COUNTRY_CODE
            = HEADER_ID_START + 1347;

    public static final int PHONE_SRV_UTILITIES_IS_APAC_CHARACTERS =
            HEADER_ID_START + 1348;
    public static final int CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_FROM_INDEX_EMPTY_ENTRY =
            HEADER_ID_START + 1349;
    public static final int CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_FROM_INDEX =
            HEADER_ID_START + 1350;
    public static final int PHONE_SERVICE_NOTIFY_CALL_LIST_IS_NOT_VALID =
            HEADER_ID_START + 1353;
    public static final int PHONE_SERVICE_NOTIFY_MULTI_CALL_LIST_IS_NOT_VALID =
            HEADER_ID_START + 1354;
    public static final int IPC_PHONE_SERVICE_NOTIFY_CALL_LIST_NOT_VALID =
            HEADER_ID_START + 1355;
    public static final int PHONE_SERVICE_VR_DISCONNECTED_HFP =
            HEADER_ID_START + 1356;

    public static final int PHONE_VEHICLE_MODEL =
            HEADER_ID_START + 1357;
    public static final int SUBSCRIBE_VR_LONG_PRESS =
            HEADER_ID_START + 1358;
    public static final int UNSUBSCRIBE_VR_LONG_PRESS =
            HEADER_ID_START + 1359;
    public static final int PHONE_STATUS =
            HEADER_ID_START + 1360;


    public static final int PS_IPC_PSM_PHONE_REPETITION_ABSENT =
            HEADER_ID_START + 1362;
    public static final int INBAND_SUPPORT_MANAGER_SETUP_RINGTONE_MEDIAPLAYER_IS_NULL =
            HEADER_ID_START + 1363;

    public static final int PHONE_SRV_VR_STATUS =
            HEADER_ID_START + 1365;
    public static final int PS_BHM_VR_ACTIVE_STATUS =
            HEADER_ID_START + 1366;
    public static final int PS_PSM_VR_ACTIVE_PHONE =
            HEADER_ID_START + 1367;
    public static final int PS_BHM_VR_ACTIVE_STATUS_BT_NULL =
            HEADER_ID_START + 1368;
    public static final int PHONE_SERVICE_MANAGE_VR =
            HEADER_ID_START + 1369;
    public static final int PHONE_SERVICE_AUDIO_MIXING_STOP =
            HEADER_ID_START + 1370;
    public static final int PHONE_SERVICE_AUDIO_MIXING_START =
            HEADER_ID_START + 1371;
    public static final int PHONE_ANY_PROJECTION_ACTIVE_STATUS
            =  HEADER_ID_START + 1372;

    public static final int PS_PAM_MANAGE_INBAND_AUDIOATTRIBUTE_NULL =
            HEADER_ID_START + 1373;
    public static final int PS_PAM_MANAGE_INBAND_INBANDMANAGER_NULL =
            HEADER_ID_START + 1374;

    public static final int PSM_JUDGEMENT_TYPE = HEADER_ID_START + 1375;

    public static final int DRIVER_DISTRACTION_MANAGER_LISTENER_NULL
            = HEADER_ID_START + 1376;

    public static final int DRIVER_DISTRACTION_MANAGER_WRONG_JUDGE_TYPE
            = HEADER_ID_START + 1377;

    public static final int DRIVER_DISTRACTION_MANAGER_INVALID_COUNTRY
            = HEADER_ID_START + 1378;

    public static final int PS_PSM_HNDL_SHW_BROW_NOT_ENABLED =
            HEADER_ID_START + 1380;

    public static final int PS_PSM_HNDL_SHW_BROW_ACTIVE_CALL =
            HEADER_ID_START + 1381;

    public static final int PS_PSM_HNDL_SHW_BROW_VEHICLE_MODEL_NOT_SUPPORTED =
            HEADER_ID_START + 1382;

    public static final int PS_PSM_HNDL_SHW_BROW_INVALID_ACTION =
            HEADER_ID_START + 1383;

    public static final int PHONE_SERVICE_IPC_MANAGER_IS_PHONE_BROWSING_ENABLED =
            HEADER_ID_START + 1384;

    public static final int PS_PSM_HNDL_SHW_BROW_ON_CALL_PICKUP_ACTION =
            HEADER_ID_START + 1385;

    public static final int PS_PSM_HNDL_SHW_BROW_ON_CALL_PICKUP_VR_STATUS =
            HEADER_ID_START + 1387;

    public static final int PS_PSM_HNDL_SHW_BROW_VR_AND_CALL_NOT_ACTIVE =
            HEADER_ID_START + 1388;

    public static final int PS_VEHICLE_CONFIG_MANAGER_VEH_MODEL_INFO =
            HEADER_ID_START + 1389;

    public static final int PS_DBHELPER_NORMALISED_DISPLAY_NAME = HEADER_ID_START
            + 1391;

    public static final int PS_DBHELPER_SEARCH_TEXT = HEADER_ID_START
            + 1392;

    public static final int PS_DBHELPER_FORMATTED_SEARCH_TEXT = HEADER_ID_START
            + 1393;

    public static final int PS_DBHELPER_NORMALISED_DISPLAY_NULL = HEADER_ID_START
            + 1394;

    public static final int PS_DBMANAGER_ABC_JUMP_CHAR_LIST = HEADER_ID_START
            + 1395;

    public static final int PS_DBHELPER_AVAILABLE_CHAR_LIST = HEADER_ID_START
            + 1396;

    public static final int PS_DBHELPER_ABC_SECTION_INDEX = HEADER_ID_START
            + 1397;

    public static final int PS_DBHELPER_ABC_CHARACTER_LIST = HEADER_ID_START
            + 1398;

    public static final int PS_DBHELPER_ABC_CHARACTER_COUNT = HEADER_ID_START
            + 1399;

    public static final int PS_CONTACTS_MANAGER_DEVICE_OR_DB_MANAGER_NULL = HEADER_ID_START
            + 1400;
    public static final int PS_CONTACTS_DB_MANAGER_RESET_INDEX_DEVICE_NULL = HEADER_ID_START
            + 1401;
    public static final int PS_CONTACTS_DB_MANAGER_RESET_INDEX_HASHMAP_EMPTY = HEADER_ID_START
            + 1402;
    public static final int PS_CONTACTS_DB_MANAGER_RESET_INDEX_STATUS = HEADER_ID_START
            + 1403;

    public static final int PS_PSM_VR_CALL_COUNT = HEADER_ID_START + 1401;

    public static final int PS_IPC_PSM_IPC_MANAGER_INTANCE_NULL =
            HEADER_ID_START + 1402;
    public static final int PS_IPC_PSM_IPC_MANAGER_DEVICE_DATA_NULL =
            HEADER_ID_START + 1403;
    public static final int PS_IPC_PSM_IPC_MANAGER_PHONE_STATUSORMATION_CONDITION_FAILED =
            HEADER_ID_START + 1404;

    public static final int PS_IPC_PSM_NOTIFY_ON_CALL_STATE_CHANGE_WL_OR_MX
            = HEADER_ID_START + 1405;

    public static final int PS_IPC_PSM_GET_SINGLE_CALL_STATUS_FOR_CAR_INPUT
            = HEADER_ID_START + 1406;

    public static final int PS_IPC_PSM_GET_SINGLE_CALL_STATUS_FOR_CAR_RESULT
            = HEADER_ID_START + 1407;

    public static final int PS_IPC_PSM_GET_MULTI_CALL_STATUS_FOR_CAR_RESULT
            = HEADER_ID_START + 1409;

    public static final int PS_FSM_GET_INSTANCE =
            HEADER_ID_START + 1414;

    public static final int PS_FSS_BIND_SERVICE_SUCCESS =
            HEADER_ID_START + 1415;

    public static final int PS_FSS_BIND_SERVICE_FAILED =
            HEADER_ID_START + 1416;

    public static final int PS_FSS_SERVICE_CONN_DISCONNECTED =
            HEADER_ID_START + 1417;

    public static final int PS_FSS_ALREADY_CONNECTED =
            HEADER_ID_START + 1418;

    public static final int PS_FSS_SERVICE_CONN_CONNECTED =
            HEADER_ID_START + 1419;

    public static final int PS_FSS_MARKET_AREA =
            HEADER_ID_START + 1421;

    public static final int PS_FSS_MANAGER_IS_NULL =
            HEADER_ID_START + 1422;

    public static final int PS_FSS_MARKET_AREA_RETURNED_VALUE
            = HEADER_ID_START + 1424;

    public static final int PS_FEATURE_SET_SERV_GET_MARKET_REMOTE_EXCEPTION
            = HEADER_ID_START + 1425;

    public static final int PS_FSS_ON_SERV_CONN_BINDER_OBJ_REF_IS_NULL
            = HEADER_ID_START + 1426;

    public static final int PS_FSS_ON_SERV_CONN_FEATURESET_SERV_OBJ_REF_IS_NULL
            = HEADER_ID_START + 1427;

    public static final int PS_FSS_UNBIND_FEATURESET_SERV_CONN_OR_CONTEXT_OBJ_REF_IS_NULL
            = HEADER_ID_START + 1428;

    public static final int PS_FSS_BIND_FEATURESET_SERV_CONTEXT_OBJ_REF_IS_NULL
            = HEADER_ID_START + 1429;

    public static final int PS_FEATURESET_SERV_CONSTRUCTOR_CONTEXT_OBJ_REF_IS_NULL
            = HEADER_ID_START + 1430;

    public static final int PS_CONNECT_FEATURE_SET_SERVICE
            = HEADER_ID_START + 1431;

    public static final int PS_PHONE_FEATURE_SET_MNGR_CONSTRUCTOR
            = HEADER_ID_START + 1432;

    public static final int PS_FSS_ON_SERV_GET_MARKET_AREA_SERVICE_IS_NULL
            = HEADER_ID_START + 1433;

    public static final int PS_CM_IS_HFP_CONNECTED = HEADER_ID_START + 1435;
    public static final int PHONE_SERVICE_CSM_CALL_LIST_VALID_SIZE = HEADER_ID_START + 1436;

    public static final int PS_IPC_PSM_MULTICALL_CALL_DETAILS = HEADER_ID_START + 1437;

    public static final int IPC_PSM_NOTIFY_IPC_SHW_BROWSING_IPC_MNGR_OBJECT_REFERENCE_IS_NULL =
            HEADER_ID_START + 1438;

    public static final int PS_PSM_BROWSING_FAV_LIST_VEHICLE_MODEL_ERROR_STATUS =
            HEADER_ID_START + 1439;

    public static final int PHONE_SERVICE_IPC_MANAGER_SHOW_BROWSING =
            HEADER_ID_START + 1440;

    public static final int PSM_NOTIFY_SHW_BROWSING_DEVICE_ID_IS_NULL =
            HEADER_ID_START + 1441;

    public static final int PSM_NOTIFY_SHW_BROWSING_VEHICLE_MODEL_ERROR_STATUS =
            HEADER_ID_START + 1442;

    public static final int PS_PSM_HNDL_SHW_BROW_NOTIFY_SHW_BROWSING_DEV_ID =
            HEADER_ID_START + 1443;

    public static final int PS_CONTACT_MGR_PBAP_PROF_STATUS_CHNGD_DECRYPT_ONGOING =
            HEADER_ID_START + 1444;

    public static final int PS_CONTACT_MGR_NOTIF_DWNLD_STATE_CHANGED_ARG_DECRYPT_ONGOING =
            HEADER_ID_START + 1445;

    public static final int PS_CONTACT_MGR_CHECK_CACHED_CONTACT_NOTIFY_DWNLD_STATE =
            HEADER_ID_START + 1446;

    public static final int PHONE_SERVICE_CONTACT_MANAGER_DECRYPT_STARTED =
            HEADER_ID_START + 1447;

    public static final int PHONE_SERVICE_CONTACT_MANAGER_DECRYPT_COMPLETED =
            HEADER_ID_START + 1448;

    public static final int PHONE_SERVICE_CONTACT_MANAGER_DECRYPT_CANCELLED =
            HEADER_ID_START + 1449;

    public static final int PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_DWNLD_ONGOING =
            HEADER_ID_START + 1450;

    public static final int PHONE_SERVICE_CONTACT_PROVIDER_MANAGER_FETCH_FRM_PROV_STATEMAP_ENTRY_NA =
            HEADER_ID_START + 1451;

    public static final int PS_CONTACT_MGR_CONTACTS_DWNLD_COMPLETE_PROV_LIST_SIZE =
            HEADER_ID_START + 1452;

    public static final int PS_CDH_INS_CONTACT_LIST_PHONETIC_DISPLAY_NAME
            = HEADER_ID_START + 1453;

    public static final int PHONE_SERVICE_GET_MARKET_AREA_FSS_BOND_STATUS = HEADER_ID_START
            + 1454;

    public static final int PHONE_SERVICE_ON_MARKET_TYPE_CHANGE_TYPE = HEADER_ID_START
            + 1455;

    public static final int PHONE_SERVICE_SET_FSS_BOND_STATUS = HEADER_ID_START
            + 1456;

    public static final int CALLSTATEMANAGER_SETMUTESTATUS =
            HEADER_ID_START + 1457;
    public static final int CPM_OCFC_ARG_PHONEBOOK_LIST_NULL_OR_EMPTY =  HEADER_ID_START + 1459;
    public static final int CDH_GCC_CURSOR_NULL =  HEADER_ID_START + 1460;
    public static final int CDH_GCC_DATABASE_NULL =  HEADER_ID_START + 1461;
    public static final int CDM_CCCA_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1462;
    public static final int CDM_NPPSC_INVALID_CONNECTION_STATUS =  HEADER_ID_START + 1463;
    public static final int CDM_NPPSC_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1464;
    public static final int CDM_IPBE_MSAVE_TASK_MAP_NULL =  HEADER_ID_START + 1465;
    public static final int CDM_GCCL_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1466;
    public static final int CDM_RDC_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1467;
    public static final int CDM_DPD_DEVICE_ID_NULL =  HEADER_ID_START + 1468;
    public static final int CDM_GFCFD_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1469;
    public static final int CDM_OCSTD_DEVICE_ID_NULL =  HEADER_ID_START + 1470;
    public static final int CDM_GSR_DEVICE_ID_OR_SEARCH_TEXT_NULL =  HEADER_ID_START + 1471;
    public static final int CDM_GCLP_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1472;
    public static final int CDM_GCEBI_CURSOR_MOVE_TO_NEXT =  HEADER_ID_START + 1473;
    public static final int CDM_GCEBI_CURSOR_NULL =  HEADER_ID_START + 1474;
    public static final int CDM_GCEBI_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1475;
    public static final int CDM_GNAKOCN_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1476;
    public static final int CDM_GSRFN_DEVICE_ID_OR_NUMBER_NULL =  HEADER_ID_START + 1477;
    public static final int CDM_GAC_DEVICE_ID_NULL =  HEADER_ID_START + 1478;
    public static final int CDM_GACFD_MCONTACTS_DB_HELPER_OR_DEVICE_ID_NULL =  HEADER_ID_START + 1479;
    public static final int CDM_USDI_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1480;
    public static final int CDM_CBFCIL_UNSORTED_INDEX_LIST_NULL =  HEADER_ID_START + 1481;
    public static final int CDM_CBFAIL_UNSORTED_INDEX_LIST_NULL =  HEADER_ID_START + 1482;
    public static final int IPSM_SBDI_DEVICE_ID_NULL =  HEADER_ID_START + 1483;
    public static final int IPSM_SBDI_PHONE_CALL_LIST_NULL =  HEADER_ID_START + 1484;
    public static final int IPSM_GSCL_PHONE_CALL_LIST_NULL =  HEADER_ID_START + 1485;
    public static final int IPSM_GPPRS_VEHICLE_CONFIG_MANAGER_NULL =  HEADER_ID_START + 1486;
    public static final int IPSM_GPBES_VEHICLE_CONFIG_MANAGER_NULL =  HEADER_ID_START + 1487;
    public static final int IPSM_NIOCSC_MIPC_MANAGER_NULL =  HEADER_ID_START + 1488;
    public static final int IPSM_NIOCSC_MIIPC_PHN_SRVC_NOTIFICATIONS_NULL =  HEADER_ID_START + 1489;
    public static final int IPSM_NIOCSCWOM_MIPC_MANAGER_NULL =  HEADER_ID_START + 1490;
    public static final int IPSM_NIOCNSC_MIPC_MANAGER_NULL =  HEADER_ID_START + 1491;
    public static final int IPSM_NIOCNSC_MIIPC_PHN_SRVC_NOTIFICATIONS_NULL =  HEADER_ID_START + 1492;
    public static final int IPSM_NICH_IPC_PHN_SRVC_NOTIFY =  HEADER_ID_START + 1493;
    public static final int IPSM_NIBH_NOTIFY_IPC_BROWSING_HANDLER =  HEADER_ID_START + 1494;
    public static final int IPSM_NIFCH_NOTIFY_IPC_BROWSING_HANDLER =  HEADER_ID_START + 1495;
    public static final int IPSM_NIBULE_MIPC_MANAGER_NULL =  HEADER_ID_START + 1496;
    public static final int IPSM_NIBULMFC_MIPC_MANAGER_NULL =  HEADER_ID_START + 1497;
    public static final int IPSM_NIECL_MIPC_MANAGER_NULL =  HEADER_ID_START + 1498;
    public static final int IPSM_NIEFL_MIPC_MANAGER_NULL =  HEADER_ID_START + 1499;
    public static final int IPSM_NIFCU_MIPC_MANAGER_NULL =  HEADER_ID_START + 1500;
    public static final int IPSM_NIFFL_MIPC_MANAGER_NULL =  HEADER_ID_START + 1501;
    public static final int IPSM_NILMFF_MIPC_MANAGER_NULL =  HEADER_ID_START + 1502;
    public static final int IPSM_NICB_MIPC_MANAGER_NULL =  HEADER_ID_START + 1503;
    public static final int IPSM_NIFLLC_MIPC_MANAGER_NULL =  HEADER_ID_START + 1504;
    public static final int DMSM_GCLFH_MCALL_DATA_NULL =  HEADER_ID_START + 1505;
    public static final int PSM_CIFPBL_NO_RECEIVER_FOUND =  HEADER_ID_START + 1506;
    public static final int PSM_CIFPBL_PACKAGE_MANAGER_NULL =  HEADER_ID_START + 1507;
    public static final int PSM_PDT_BLUETOOTH_DEVICE_NULL =  HEADER_ID_START + 1508;
    public static final int PSM_PDT_DEVICE_ID_NULL =  HEADER_ID_START + 1509;
    public static final int PSM_PDT_CALL_DATA_NULL =  HEADER_ID_START + 1510;
    public static final int PSM_TC_PHN_SRVC_MNGR_HOLDCALL_CALL_DATA_NULL =  HEADER_ID_START + 1511;
    public static final int PSM_HC_PHN_SRVC_MNGR_HOLDCALL_CALL_DATA_NULL =  HEADER_ID_START + 1512;
    public static final int PSM_UHC_HOLDCALL_CALL_DATA_NULL =  HEADER_ID_START + 1513;
    public static final int PSM_GAC_DEVICE_ID_NULL =  HEADER_ID_START + 1514;
    public static final int PSM_PRT_AUDIO_MANAGER_NULL =  HEADER_ID_START + 1515;
    public static final int PSM_NMCA_BUNDLE_NULL =  HEADER_ID_START + 1516;
    public static final int PSM_NDNFR_MRCNTS_MNGR_NULL_OR_DVCID_WRONG =  HEADER_ID_START + 1517;
    public static final int PSM_NDNFF_MFVRT_MNGR_NULL_OR_DVCID_WRONG =  HEADER_ID_START + 1518;
    public static final int PSM_NIFLLCD_DVC_OR_MIPC_PHN_SRVC_MNGR_NULL =  HEADER_ID_START + 1519;
    public static final int PSM_NILRE_DVC_OR_MIPC_PHN_SRVC_MNGR_NULL =  HEADER_ID_START + 1520;
    public static final int PSM_GCC_VHCL_CNFG_MNGR_GET_INSTNC_NULL =  HEADER_ID_START + 1521;
    public static final int PSM_GCC_VEHCL_CNFG_MNGR_GET_INSTNC_NULL =  HEADER_ID_START + 1522;
    public static final int PSM_OAHKP_MDVC_SRVC_NULL =  HEADER_ID_START + 1523;
    public static final int PSM_SMCNTH_MCONTEXT_OR_BUNDLE_NULL =  HEADER_ID_START + 1524;
    public static final int PSM_NDDC_DEVICE_DETAILS_NULL =  HEADER_ID_START + 1525;
    public static final int PSM_NFDLC_MIPC_PHN_SRVC_MNGR_NULL =  HEADER_ID_START + 1526;
    public static final int PSM_NBC_MIPC_PHN_SRVC_MNGR_NULL =  HEADER_ID_START + 1527;
    public static final int PSM_SRMSTH_MCONTEXT_OR_BUNDLE_NULL =  HEADER_ID_START + 1528;
    public static final int PSM_NSUCD_PS_PSM_NTFY_USR_CNCTD_DVCS_MUSR_SLCTD_DVCS_NULL =  HEADER_ID_START + 1529;
    public static final int PSM_CUCD_PS_PSM_NTFY_USR_CNCTD_DVCS_MUSR_SLCTD_DVCS_NULL =  HEADER_ID_START + 1530;
    public static final int PSM_NPSH_PS_PSM_NTFY_PHN_SRVC_HNDLR_HSHMP_VALUE_NULL =  HEADER_ID_START + 1531;
    public static final int PSM_UCMBPD_PAIRED_DVC_LIST_MAP_NULL =  HEADER_ID_START + 1532;
    public static final int ECA_GECEN_STRING_LIST_NULL =  HEADER_ID_START + 1533;
    public static final int CO_OC_URI_NULL =  HEADER_ID_START + 1534;
    public static final int CO_OC_HANDLER_NULL =  HEADER_ID_START + 1535;
    public static final int CO_RO_CONTEXT_NULL =  HEADER_ID_START + 1536;
    public static final int CO_URO_CONTEXT_NULL =  HEADER_ID_START + 1537;
    public static final int FCM_FCD_GS_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1538;
    public static final int FCM_RS_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1539;
    public static final int FCM_GFC_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1540;
    public static final int FCM_DIB_MCONTACTS_DB_HELPER_NULL =  HEADER_ID_START + 1541;
    public static final int RCM_GLRCE_RECENT_DATA_NULL =  HEADER_ID_START + 1542;
    public static final int RCM_GLRCE_DEVICE_ID_NULL =  HEADER_ID_START + 1543;
    public static final int RCM_GRDOLE_RECENT_DATA_NULL =  HEADER_ID_START + 1544;
    public static final int RCM_GRDOLE_DEVICE_ID_NULL =  HEADER_ID_START + 1545;
    public static final int RCM_GLCD_DEVICE_ID_NULL =  HEADER_ID_START + 1546;
    public static final int RCM_GLCDFLL_RCNT_DATA_OR_MRCNTS_HASHMAP_NULL =  HEADER_ID_START + 1547;
    public static final int RCM_CLI_CRDTCLI_RCNT_DATA_NULL =  HEADER_ID_START + 1548;
    public static final int CM_INITIALIZE_DEVICE_ID_NULL =  HEADER_ID_START + 1549;
    public static final int CM_INITIALIZE_DVC_DATA_IN_DVC_LST_NULL =  HEADER_ID_START + 1550;
    public static final int CM_INITIALIZE_CNCTD_DVC_LST_NULL_OR_EMPTY =  HEADER_ID_START + 1551;
    public static final int CM_OCSC_PBAP_CNCTD_DVC_LST_NULL_OR_EMPTY =  HEADER_ID_START + 1552;
    public static final int CM_NCLC_MDVC_SRVC_STATUS_NULL =  HEADER_ID_START + 1553;
    public static final int CM_NCLC_DEVICE_ID_NULL =  HEADER_ID_START + 1554;
    public static final int CM_NSLF_DVC_ID_SRCH_TXT_MDVC_SRVC_STATUS_NULL =  HEADER_ID_START + 1555;
    public static final int CM_GCLC_HASHMAP_CONTACT_LIST_NULL =  HEADER_ID_START + 1556;
    public static final int CM_GCLC_DEVICE_ID_NULL =  HEADER_ID_START + 1557;
    public static final int CM_DCD_DEVICE_ID_NULL =  HEADER_ID_START + 1558;
    public static final int CM_GCL_HASHMAP_CONTACT_LIST_NULL =  HEADER_ID_START + 1559;
    public static final int CM_OCDC_MPHONE_DB_HELPER_NULL =  HEADER_ID_START + 1560;
    public static final int CM_OCDC_DEVICE_ID_NULL =  HEADER_ID_START + 1561;
    public static final int CPM_GCC_CURSOR_NULL_OR_INVALID =  HEADER_ID_START + 1562;
    public static final int CM_OCSTD_DEVICE_ID_NULL =  HEADER_ID_START + 1563;
    public static final int CM_NPPSC_MMAX_LIMIT_POPUP_SHOWN_STATUS_EMPTY_OR_DVC_ID_NULL =  HEADER_ID_START + 1564;
    public static final int CM_NPPSC_DEFAULT_CASE =  HEADER_ID_START + 1565;
    public static final int CM_NPPSC_DEVICE_ID_NULL =  HEADER_ID_START + 1566;
    public static final int CM_DCLODD_MCONTEXT_OR_CNTNT_RSLVR_NULL =  HEADER_ID_START + 1567;
    public static final int CM_CE_GCDFN_MPHONE_NMBR_SRCH_LIST_NULL =  HEADER_ID_START + 1568;
    public static final int CM_CE_GCDFN_MPHONE_NMBR_DISP_NAME_NULL =  HEADER_ID_START + 1559;
    public static final int CM_CE_GCDFN_CONTACT_DATA_NULL =  HEADER_ID_START + 1560;
    public static final int CM_CE_GCDFN_SRCH_LIST_FROM_DB_NULL =  HEADER_ID_START + 1561;
    public static final int CM_GSR_HASHMAP_SRCH_RSLT_NULL_EMPTY =  HEADER_ID_START + 1562;
    public static final int CM_GSR_SRCH_TXT_NULL =  HEADER_ID_START + 1563;
    public static final int CM_GSR_INVALID_SRCH_TYPE =  HEADER_ID_START + 1564;
    public static final int CM_GSRC_SEARCH_TEXT_NULL =  HEADER_ID_START + 1565;
    public static final int CM_NDSC_ARG_DEVICE_ID_NULL =  HEADER_ID_START + 1566;
    public static final int CM_SPDDS_ARG_DEVICE_ID_NULL =  HEADER_ID_START + 1567;
    public static final int CM_CCCAN_CACHED_CNTCT_LST_NULL_OR_EMPTY =  HEADER_ID_START + 1568;
    public static final int CM_CCCAN_ARG_DEVICE_DATA_NULL =  HEADER_ID_START + 1569;
    public static final int CM_NPDDSC_ARG_DVC_ID_NULL_OR_MDVC_SRVC_STTS_NULL =  HEADER_ID_START + 1570;
    public static final int CM_SPDDB_ARG_DEVICE_ID_NULL =  HEADER_ID_START + 1571;
    public static final int PS_HOSCH_PHN_SRVC_DATA_NULL =  HEADER_ID_START + 1572;
    public static final int PSU_HM_PHN_SRVC_DATA_NULL =  HEADER_ID_START + 1573;
    public static final int PSU_HM_HASHMAP_VALUE_NULL =  HEADER_ID_START + 1574;
    public static final int CDH_ICL_CNTCT_ENTRY_LIST_NULL =  HEADER_ID_START + 1575;
    public static final int CDH_GSR_DVC_ID_OR_SRCH_TXT_NULL =  HEADER_ID_START + 1576;
    public static final int CDH_GNACOCN_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1577;
    public static final int CDH_GNACOCN_CRSR_NULL =  HEADER_ID_START + 1578;
    public static final int CDH_GNACOCN_DVC_ID_OR_SRCH_TXT_NULL =  HEADER_ID_START + 1579;
    public static final int CDH_GSRFN_SRCH_CRSR_NULL =  HEADER_ID_START + 1580;
    public static final int CDH_GSRFN_DVC_ID_OR_NMBR_NULL =  HEADER_ID_START + 1581;
    public static final int CDH_GCLFI_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1582;
    public static final int CDH_GCLFI_SRCH_CRSR_NULL =  HEADER_ID_START + 1583;
    public static final int CDH_CAE_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1584;
    public static final int CDH_CAE_SRCH_CRSR_NULL =  HEADER_ID_START + 1585;
    public static final int CDH_CAE_ACCOUNT_NAME_NULL =  HEADER_ID_START + 1586;
    public static final int CDH_AA_ACCOUNT_NAME_NULL =  HEADER_ID_START + 1587;
    public static final int CDH_CCCA_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1588;
    public static final int CDH_CCCA_SRCH_CRSR_NULL =  HEADER_ID_START + 1589;
    public static final int CDH_IFCTT_FAV_CNTCT_DATA_NULL =  HEADER_ID_START + 1590;
    public static final int CDH_RFCFT_DB_INSTANCE_NULL =  HEADER_ID_START + 1591;
    public static final int CDH_RSFCFT_DB_INSTANCE_NULL =  HEADER_ID_START + 1592;
    public static final int CDH_RSFCFT_SHORTCUT_ID_NULL =  HEADER_ID_START + 1593;
    public static final int CDH_ULPIT_DB_INSTANCE_NULL =  HEADER_ID_START + 1594;
    public static final int CDH_GFCFT_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1595;
    public static final int CDH_GFCFT_SRCH_CRSR_NULL =  HEADER_ID_START + 1596;
    public static final int CDH_GFCFT_DB_INSTANCE_NULL =  HEADER_ID_START + 1597;
    public static final int CDH_GSFT_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1598;
    public static final int CDH_GSFT_SRCH_CRSR_NULL =  HEADER_ID_START + 1599;
    public static final int CDH_GSFT_FAV_CONTACT_DATA_NULL =  HEADER_ID_START + 1600;
    public static final int CDH_GSFT_SHORTCUT_ID_NULL =  HEADER_ID_START + 1601;
    public static final int CDH_GCILFD_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1602;
    public static final int CDH_GCILFD_SRCH_CRSR_NULL =  HEADER_ID_START + 1603;
    public static final int CDH_GCILFD_DB_NULL =  HEADER_ID_START + 1604;
    public static final int CDH_GSLBN_DSPLY_NAME_NULL_OR_INVALID =  HEADER_ID_START + 1605;
    public static final int CDH_GSLBN_MIME_TYPE_NULL_OR_INVALID =  HEADER_ID_START + 1606;
    public static final int CDH_GCDFN_DSPLY_NAME_NULL_OR_INVALID =  HEADER_ID_START + 1607;
    public static final int CDH_GCDFN_MIME_TYPE_NULL_OR_INVALID =  HEADER_ID_START + 1608;
    public static final int CDH_GSLBNM_DSPLY_NAME_NULL_OR_INVALID =  HEADER_ID_START + 1609;
    public static final int CDH_GSLBNM_MIME_TYPE_NULL_OR_INVALID =  HEADER_ID_START + 1610;
    public static final int CDH_GSLBNM_CRSR_NULL =  HEADER_ID_START + 1611;
    public static final int CDH_GACFD_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1612;
    public static final int CDH_GACFD_SRCH_CRSR_NULL =  HEADER_ID_START + 1613;
    public static final int CDH_GACFD_DB_NULL =  HEADER_ID_START + 1614;
    public static final int CDH_GACFD_DVC_ID_NULL =  HEADER_ID_START + 1615;
    public static final int CDH_ITE_CRSR_MOVE_TO_NEXT =  HEADER_ID_START + 1616;
    public static final int CDH_ITE_SRCH_CRSR_NULL =  HEADER_ID_START + 1617;
    public static final int CDH_ITE_DATABASE_NULL =  HEADER_ID_START + 1618;
    public static final int PAM_GI_BINDER_AND_SPHN_AUDIO_MNGR_NULL =  HEADER_ID_START + 1619;
    public static final int PAM_RAAR_MAUDIO_MODE_MNGR_NULL =  HEADER_ID_START + 1620;
    public static final int NCM_CNC_MCONTEXT_NULL =  HEADER_ID_START + 1621;
    public static final int NCM_SN_TITLE_NULL =  HEADER_ID_START + 1622;
    public static final int BHM_GAS_MVR_PROXY_NULL =  HEADER_ID_START + 1623;
    public static final int CSM_IBS_DVC_DATA_NULL =  HEADER_ID_START + 1624;
    public static final int CSM_RP_PHN_AUDIO_MNGR_OR_CALL_NULL =  HEADER_ID_START + 1625;
    public static final int CSM_SAF_PHN_INFTNMNT_STATE_MNGR_NULL =  HEADER_ID_START + 1626;
    public static final int CSM_SBFPU0047P_CALLDATA_NULL =  HEADER_ID_START + 1627;
    public static final int CSM_SICB_MNOTFD_CALL_LIST_NULL =  HEADER_ID_START + 1628;
    public static final int CSM_BMC_CALL_NULL =  HEADER_ID_START + 1629;
    public static final int CSM_MCA_PHN_AUDIO_MNGR_NULL =  HEADER_ID_START + 1630;
    public static final int CSM_SABOAC_PHN_AUDIO_MNGR_NULL =  HEADER_ID_START + 1631;
    public static final int CSM_RUN_MHANDLER_NULL =  HEADER_ID_START + 1632;
    public static final int CSM_NTC_CALL_NULL =  HEADER_ID_START + 1633;
    public static final int CSM_NAIC_CALL_NULL =  HEADER_ID_START + 1634;
    public static final int CSM_NCH_CALL_OBJECT_NULL =  HEADER_ID_START + 1635;
    public static final int CSM_NCUH_CALL_OBJECT_NULL =  HEADER_ID_START + 1636;
    public static final int CSM_NCC_PARENT_OBJECT_CHILD_OBJECT_NULL =  HEADER_ID_START + 1637;
    public static final int CSM_NCSH_HASHMAP_VALUE_NULL =  HEADER_ID_START + 1638;
    public static final int CSM_NOCR_MDEFAULT_HANDLER_NULL =  HEADER_ID_START + 1639;
    public static final int CSMEH_HM_CALL_STATE_MNGR_INSTANCE_NULL =  HEADER_ID_START + 1640;
    public static final int PSMEH_HM_PHN_SRVC_MNGR_INSTANCE_NULL =  HEADER_ID_START + 1641;
    public static final int SPBT_DIB_PHNBOOK_ENTRIES_LIST_NULL =  HEADER_ID_START + 1642;
    public static final int RLPM_GRLC_CURSOR_NULL =  HEADER_ID_START + 1643;
    public static final int RLPM_GRLC_CONTENT_RESOLVER_NULL =  HEADER_ID_START + 1644;
    public static final int RLPM_GRLC_DEVICE_ID_NULL =  HEADER_ID_START + 1645;
    public static final int RLPM_GRCLL_DEVICE_ID_NULL =  HEADER_ID_START + 1646;
    public static final int RLPM_GCDFN_RCNT_DATA_NULL_OR_DVC_ID_MISMATCH =  HEADER_ID_START + 1647;
    public static final int RLPM_GCDFN_NMBR_OR_DVC_ID_NULL_OR_EMPTY =  HEADER_ID_START + 1648;
    public static final int RLPM_GRDFD_CONTACT_DATA_LIST_NULL =  HEADER_ID_START + 1649;
    public static final int RLPM_GRDFD_CONTACT_DATA_NULL =  HEADER_ID_START + 1650;
    public static final int RLPM_IRD_DATE_NULL =  HEADER_ID_START + 1651;
    public static final int RLPM_IRD_CONTACT_NAME_NULL =  HEADER_ID_START + 1652;
    public static final int RLPM_IRD_CONTACT_ID_NULL =  HEADER_ID_START + 1653;
    public static final int RLPM_IRD_RECENT_DATA_NULL =  HEADER_ID_START + 1654;
    public static final int RLPM_IRD_CONTACT_NMBR_NULL =  HEADER_ID_START + 1655;
    public static final int RLPM_GRDFDB_CONTACT_DATA_IS_NULL =  HEADER_ID_START + 1656;
    public static final int RLPM_GRDFDB_CONTACT_DATA_NULL =  HEADER_ID_START + 1657;
    public static final int RLPM_GRDFDB_CONTACT_ID_NULL_OR_EMPTY =  HEADER_ID_START + 1658;
    public static final int RLPM_GRDFDB_RCNT_GRP_CURSOR_NULL =  HEADER_ID_START + 1659;
    public static final int RLPM_GRTFD_CONTACT_DATA_IS_NULL =  HEADER_ID_START + 1660;
    public static final int RLPM_GRTFD_CONTACT_DATA_NULL =  HEADER_ID_START + 1661;
    public static final int RLPM_GRTFD_CONTACT_ID_NULL_OR_EMPTY =  HEADER_ID_START + 1662;
    public static final int RLPM_GRTFD_RCNT_GRP_CURSOR_NULL =  HEADER_ID_START + 1663;
    public static final int PISM_STAMCL_MINFTMNT_STATE_MNGR_SRVC_OR_AUDIO_MODE_CHNG_LSTNR_NULL
            =  HEADER_ID_START + 1664;
    public static final int PISM_STACL_MINFTMNT_STATE_MNGR_SRVC_OR_AVLBLTY_CHNG_LSTNR_NULL
            =  HEADER_ID_START + 1665;
    public static final int PISM_STPCSL_MINFTMNT_STATE_MNGR_SRVC_OR_PHN_CALL_STATE_LSTNR_NULL
            =  HEADER_ID_START + 1666;
    public static final int EATA_GEN_STRING_LIST_NULL =  HEADER_ID_START + 1667;
    public static final int PSM_SPOSTI_MINFTMNT_STATE_MNGR_NULL =  HEADER_ID_START + 1668;
    public static final int PSM_SPDSTI_MINFTMNT_STATE_MNGR_NULL =  HEADER_ID_START + 1669;
    public static final int PSM_GAS_MDVC_SRVC_NULL =  HEADER_ID_START + 1670;
    public static final int PSM_SPCSTI_CALL_DATA_NULL =  HEADER_ID_START + 1671;
    public static final int PSM_SPCSTI_MINFTMNT_STATE_MNGR_NULL =  HEADER_ID_START + 1672;
    public static final int PSM_GCNFN_CALL_DATA_NULL =  HEADER_ID_START + 1673;
    public static final int PSM_ASCL_AUDIO_STATE_CHNG_LSTNR_NULL =  HEADER_ID_START + 1674;
    public static final int PISM_CONSTRUCTOR_CONTEXT_NULL =  HEADER_ID_START + 1675;
    public static final int PISM_BIS_CONTEXT_NULL =  HEADER_ID_START + 1676;
    public static final int PISM_SPCSTI_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_PHN_CALL_STATE_NULL
            =  HEADER_ID_START + 1677;
    public static final int PISM_SPDSTI_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_PHN_DSPLY_STATE_NULL
            =  HEADER_ID_START + 1678;
    public static final int PISM_SSPOSC_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_PWR_OFF_STATE_NULL
            =  HEADER_ID_START + 1679;
    public static final int PISM_STSPOS_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_ISYSTM_PWR_OFF_STATE_LSTNR_NULL
            =  HEADER_ID_START + 1680;
    public static final int PISM_USTSPOS_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_SYSTM_PWR_OFF_STATE_LSTNR_NULL
            =  HEADER_ID_START + 1681;
    public static final int PISM_STSSL_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_SYSTM_STATE_LSTNR_NULL
            =  HEADER_ID_START + 1682;
    public static final int PISM_USTSSL_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_SYSTM_STATE_LSTNR_NULL
            =  HEADER_ID_START + 1683;
    public static final int PISM_USTAMCL_MINFTMNT_STATE_MNGR_SRVC_NULL_OR_AUDIO_MODE_CHNG_LSTNR_NULL
            =  HEADER_ID_START + 1684;
    public static final int PISM_OAMC_UNHNDLD_EAUDIO_MODE_NULL =  HEADER_ID_START + 1685;
    public static final int PISM_OAMC_MAUDIO_STATE_LSTNR_NULL =  HEADER_ID_START + 1686;
    public static final int PISM_SPOSL_BRDCST_PWR_OFF_EVNT_MPHN_SRVC_UTLTS_NULL =  HEADER_ID_START + 1687;
    public static final int PISM_SSL_MAUDIO_STATE_LSTNR_NULL =  HEADER_ID_START + 1688;
    public static final int PISM_USTACL_MINFTMNT_STATE_MNGR_SRVC_OR_AVLBLTY_CHNG_LSTNR_NULL
            =  HEADER_ID_START + 1689;

    public static final int PISM_OAC_UNHNDLD_EAVLBLTY_TYPE =  HEADER_ID_START + 1690;
    public static final int PISM_SAMS_UNHNDLD_EAUDIO_MODE =  HEADER_ID_START + 1691;
    public static final int PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_MSYSTM_STATE_LSTNR_NULL =  HEADER_ID_START + 1692;
    public static final int PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_MSYSTM_PWR_OFF_STATE_LSTNR_NULL =  HEADER_ID_START + 1693;
    public static final int PISM_OSC_MAVLBLTY_CHNG_LSTNR_NULL =  HEADER_ID_START + 1694;
    public static final int PISM_OSC_MAUDIO_MODE_CHNG_LSTNR_NULL =  HEADER_ID_START + 1695;
    public static final int PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_MINFTMNT_STATE_MNGR_SRVC_NULL =  HEADER_ID_START + 1696;
    public static final int PISM_OSC_PHN_INFTMNT_SRVC_CNCTN_SRVC_NULL =  HEADER_ID_START + 1697;
    public static final int PISM_OSD_MAVLBLTY_CHNG_LSTNR_NULL =  HEADER_ID_START + 1698;
    public static final int PISM_OSD_MAUDIO_MODE_CHNG_LSTNR_NULL =  HEADER_ID_START + 1699;
    public static final int PISM_UBS_MSRVC_CNCTN_NULL_OR_MCONTEXT_NULL =  HEADER_ID_START + 1700;
    public static final int PSU_HM_PHN_BRDCST_RCVR_HM_PHN_BRDCST_RCVR_INSTNCE_NULL =  HEADER_ID_START + 1701;
    public static final int CM_GCEL_GET_SRCH_RSLT_DVCID_OR_SRCH_TXT_NULL =  HEADER_ID_START + 1702;
    public static final int CM_GAC_DVCID_OR_MDB_MNGR_NULL =  HEADER_ID_START + 1703;
    public static final int DMSM_RCD_CALL_DATA_NULL =  HEADER_ID_START + 1704;
    public static final int FCT_DIB_DEVICE_ID_NULL =  HEADER_ID_START + 1705;
    public static final int FCT_OPE_BUNDLE_OR_MLISTENER_NULL =  HEADER_ID_START + 1706;
    public static final int FCT_GPB_CURSOR_NULL_OR_EMPTY =  HEADER_ID_START + 1707;
    public static final int FCT_GPB_MCONTEXT_OR_MCONTEXT_GET_CONTENT_RESOLVER_NULL =  HEADER_ID_START + 1708;
    public static final int FCT_GPB_DEVICE_ID_NULL =  HEADER_ID_START + 1709;
    public static final int FCT_GPB_PHONE_BOOK_ENTRIES_NULL =  HEADER_ID_START + 1710;
    public static final int FCT_SCI_BITMAP_NULL =  HEADER_ID_START + 1711;
    public static final int FCT_SCI_IMAGE_BYTE_ARRAY_NULL =  HEADER_ID_START + 1712;
    public static final int FCT_SCI_CONTACT_ENTRY_OR_CURSOR_NULL =  HEADER_ID_START + 1713;
    public static final int IPSMEH_IPC_PHONE_SERVICE_MANAGER_INSTANCE_NULL =  HEADER_ID_START + 1714;
    public static final int DMSM_GCACI_CALL_DATA_NULL =  HEADER_ID_START + 1715;
    public static final int CPM_NPPSC_MAP_NULL =  HEADER_ID_START + 1716;
    public static final int CPM_NPPSC_DEVICE_ID_NULL =  HEADER_ID_START + 1717;
    public static final int CPM_FCFP_MAP_NULL =  HEADER_ID_START + 1718;
    public static final int CPM_FCFP_DEVICE_ID_NULL =  HEADER_ID_START + 1719;
    public static final int CPM_GCC_MCONTEXT_OR_MCONTEXT_GET_CONTENT_RESOLVER_NULL =  HEADER_ID_START + 1720;
    public static final int CPM_GCC_DEVICE_ID_NULL_OR_INVALID =  HEADER_ID_START + 1721;
    public static final int PHONE_SERVICE_REGISTER_MEDIA_SWC_KEYS = HEADER_ID_START + 1722;
    public static final int PHONE_SERVICE_UNREGISTER_MEDIA_SWC_KEYS = HEADER_ID_START + 1723;
    public static final int PHONE_SERVICE_SUBSCRIBE_MEDIA_SWC_KEYS = HEADER_ID_START + 1724;
    public static final int PHONE_SERVICE_UNSUBSCRIBE_MEDIA_SWC_KEYS = HEADER_ID_START + 1725;

    public static final int REGISTER_HARD_KEYS_CONN_DEV_LIST = HEADER_ID_START + 1726;
    public static final int PS_PSM_ON_ANSWER_KEY_PRESS_CONNECTED_DEVICE_SIZE = HEADER_ID_START + 1727;
    public static final int PS_PSM_ON_ANSWER_KEY_PRESS_PAIRED_DEVICE_SIZE = HEADER_ID_START + 1728;
    public static final int PSM_SET_CALL_STATUS_TO_EIKM_CALL_INCOMING_STATUS = HEADER_ID_START + 1729;

    public static final int CONN_DEV_SIZE = HEADER_ID_START + 1730;
    public static final int SUBSCRIBE_KEY_PRIORITY = HEADER_ID_START + 1731;

    public static final int REGISTER_HARD_KEYS_VEHICLE_MODEL = HEADER_ID_START + 1732;

    public static final int PHONE_SERVICE_RESTRICTION_STATE_VALUE = HEADER_ID_START + 1733;
    public static final int DRIVER_DISTRACTION_MANAGER_JUDGMENT_TYPE = HEADER_ID_START + 1734;
    public static final int DRIVER_DISTRACTION_MANAGER_RESTRICTION_STATE = HEADER_ID_START + 1735;
    public static final int DRIVER_DISTRACTION_MANAGER_COUNTRY_CODE = HEADER_ID_START + 1736;

    public static final int CSM_CURRENT_ID = HEADER_ID_START + 1737;
    public static final int CSM_PREVIOUS_ID = HEADER_ID_START + 1738;
    public static final int CSM_CALL_STATES = HEADER_ID_START + 1739;
    public static final int CSM_CURRENT_ID_IS_NULL = HEADER_ID_START + 1740;

    public static final int PSM_NOTIFY_RECENT_LIST_CHANGED =  HEADER_ID_START + 1741;
    public static final int PSM_NOTIFY_FAVORITE_LIST_CHANGED =  HEADER_ID_START + 1742;
    public static final int DSMM_CP_RECENT_LIST =  HEADER_ID_START + 1743;
    public static final int DSMM_CP_FAVORITE_LIST =  HEADER_ID_START + 1744;
    public static final int DSMM_CP_CALL =  HEADER_ID_START + 1745;
    public static final int PSM_CP_FAVORITE_LIST =  HEADER_ID_START + 1746;
    public static final int PSM_CP_RECENT_LIST =  HEADER_ID_START + 1747;
    public static final int PSM_CP_CALL =  HEADER_ID_START + 1748;
    public static final int DSMM_CP_RECENT_LIST_ITEM_NULL =  HEADER_ID_START + 1749;
    public static final int DSMM_CP_RECENT_LIST_ITEMS_NULL =  HEADER_ID_START + 1750;
    public static final int DSMM_CP_RECENT_DATA_LIST =  HEADER_ID_START + 1751;
    public static final int DSMM_CP_RECENT_DATA_LIST_SIZE =  HEADER_ID_START + 1752;
    public static final int DSMM_CP_FAVORITE_LIST_ITEM_NULL =  HEADER_ID_START + 1753;
    public static final int DSMM_CP_FAVORITE_LIST_ITEMS_NULL =  HEADER_ID_START + 1754;
    public static final int DSMM_CP_FAVORITE_DATA_LIST =  HEADER_ID_START + 1755;
    public static final int DSMM_CP_FAVORITE_DATA_LIST_SIZE =  HEADER_ID_START + 1756;
    public static final int PS_PSM_ON_VR_PRESS_PAIRED_DEVICE_SIZE = HEADER_ID_START + 1757;
    public static final int PS_PSM_ON_VR_KEY_PRESS_DS_EXCEPTION = HEADER_ID_START + 1758;
    public static final int PHONE_EXTERNAL_MANAGER_VEHICLE_INFO = HEADER_ID_START + 1759;
    public static final int UNSUBSCRIBE_GET_VR_PRIORITY = HEADER_ID_START + 1760;
    public static final int PS_PSM_BTSA_CONN_DEV_SIZE = HEADER_ID_START + 1761;
    public static final int PS_CALL_DSCN_REASON = HEADER_ID_START + 1762;
    public static final int PS_CALL_DSCN_CALL_DATA = HEADER_ID_START + 1763;
    public static final int CLOSE_INCOMING_CALL_PH_SERV_PM_NULL = HEADER_ID_START
            + 1764;
    public static final int CDH_SAC_DEVICE_LIST_EMPTY = HEADER_ID_START + 1765;
    public static final int CDM_GANI_DEVICE_ID = HEADER_ID_START + 1766;
    public static final int PS_CSM_NOTIFY_IPC_FAVORITE_LIST_HANDLER_NOTIFY_TYPE =  HEADER_ID_START + 1767;
    public static final int PS_CSM_NOTIFY_IPC_CALL_LIST_HANDLER_NOTIFY_TYPE =  HEADER_ID_START + 1768;
    public static final int PS_CSM_NOTIFY_IPC_CALL_LIST_HANDLER_NOTIFY_TYPE_INVALID_CASE
            =  HEADER_ID_START + 1769;

    public static final int PS_CSM_NOTIFY_IPC_FAVORITE_LIST_HANDLER_NOTIFY_TYPE_INVALID_CASE
            =  HEADER_ID_START + 1770;
    public static final int PS_PSM_HFP_CONN_DEV_SIZE = HEADER_ID_START + 1771;
    public static final int PHONE_SERVICE_DM_SERVICE_CONN_CALLBACK_REGISTERED
            =  HEADER_ID_START + 1772;
    public static final int PHONE_SERVICE_DM_SERVICE_CONN_NULL
            =  HEADER_ID_START + 1773;
    public static final int PHONE_SERVICE_DM_SERVICE_DISCONNECTED
            =  HEADER_ID_START + 1774;
    public static final int REGISTER_HARD_KEYS_DEV_SERVICE_NULL
            =  HEADER_ID_START + 1775;
    public static final int PS_PSM_CONSTRUCTOR_CONTEXT_NULL
            =  HEADER_ID_START + 1776;
    public static final int CM_INITIALIZE_DEVICE_SERVICE_STATUS_NULL
            =  HEADER_ID_START + 1777;
    public static final int PS_EXT_SRV_MGR_RECEIVER
            =  HEADER_ID_START + 1778;
    public static final int PHONE_SERVICE_CON_EXT_SRV_MGR_HAS_ESM
            =  HEADER_ID_START + 1779;
    public static final int PHONE_SERVICE_BIND_DMSERVICE_INVOKED
            =  HEADER_ID_START + 1780;

    public static final int PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_FAV_LIST_SIZE
            =  HEADER_ID_START + 1781;
    public static final int PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_FAVORITED_LIST_SIZE
            =  HEADER_ID_START + 1782;
    public static final int PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_DEVICE_ID
            = HEADER_ID_START + 1783;

    public static final int PS_UN_REGISTER_DM_LISTENERS = HEADER_ID_START + 1784;
    public static final int PS_REGISTER_DM_LISTENERS = HEADER_ID_START + 1785;
    public static final int PS_SERVICE_DISCONNECTED_EXCEPTION = HEADER_ID_START + 1786;

    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_ENTRY_ITEM_EMPTY =
            HEADER_ID_START + 1787;
    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_NEXT_ENTRY_EMPTY =
            HEADER_ID_START + 1788;
    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_FALSE_BROWSING_LIST =
            HEADER_ID_START + 1790;
    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_SUCCESS_PENDING_LIST =
            HEADER_ID_START + 1791;
    public static final int PS_IPC_MANAGER_PHONE_SERVICE_MANAGER_CALLBACK_NULL =
            HEADER_ID_START + 1792;
    public static final int PS_IPC_MANAGER_REMAINING_CALL_LIST_NULL =
            HEADER_ID_START + 1793;
    public static final int PS_IPC_MANAGER_PHONE_CALL_LIST_NULL_OR_EMPTY =
            HEADER_ID_START + 1794;
    public static final int PS_IPC_MANAGER_LAST_MULTIFRAME_CALL_LIST_NULL_OR_EMPTY =
            HEADER_ID_START + 1795;
    public static final int PS_IPC_MANAGER_UPDATED_FAVORITE_LIST_NULL_OR_EMPTY =
            HEADER_ID_START + 1796;
    public static final int PS_IPC_MANAGER_FULL_FAVORITE_LIST_REMAINING_LIST_NULL =
            HEADER_ID_START + 1797;
    public static final int PS_IPC_MANAGER_FULL_FAVORITE_LIST_NULL_OR_EMPTY =
            HEADER_ID_START + 1798;
    public static final int PS_IPC_MANAGER_LAST_MULTIFRAME_FAVOURITE_NULL_OR_EMPTY =
            HEADER_ID_START + 1799;
    public static final int PS_IPC_MANAGER_UPDATE_ROW_LAST_CALL_NULL_OR_EMPTY =
            HEADER_ID_START + 1800;
    public static final int PS_IPC_MANAGER_GET_CALL_LIST_FROM_PARAM_SIZE =
            HEADER_ID_START + 1801;

    public static final int PHONE_SERVICE_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT_PHONE_INFORMATION =
            HEADER_ID_START + 1802;
    public static final int PHONE_SERVICE_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT_PHONE_STATUS_INFORMATION =
            HEADER_ID_START + 1803;
    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_FALSE_BROWSING_UPDATE =
            HEADER_ID_START + 1804;
    public static final int PS_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT_PHONE_BROWSING_UPDATE =
            HEADER_ID_START + 1805;
    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_FALSE_EMPTY_BROWSING =
            HEADER_ID_START + 1806;
    public static final int PS_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT_PHONE_EMPTY_BROWSING =
            HEADER_ID_START + 1807;
    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_FALSE_CLEAR_BROWSING =
            HEADER_ID_START + 1808;
    public static final int PS_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT_PHONE_CLEAR_BROWSING =
            HEADER_ID_START + 1809;
    public static final int PS_IPC_MANAGER_ACKNOWLEDGEMENT_FALSE_SHOW_BROWSING =
            HEADER_ID_START + 1810;
    public static final int PS_IPC_MANAGER_TRANSMISSION_ACKNOWLEDGEMENT_PHONE_SHOW_BROWSING =
            HEADER_ID_START + 1811;
    public static final int PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_DECRYPTION_ONGOING
            = HEADER_ID_START + 1812;
    public static final int PS_IPC_MANAGER_CALL_SIZE =
            HEADER_ID_START + 1813;

    public static final int PS_IPC_MANAGER_CONNECTION_STATE_INFO_CODE =
            HEADER_ID_START + 1814;
    public static final int PS_IPC_MANAGER_CONNECTION_STATE_PHONE_ID =
            HEADER_ID_START + 1815;
    public static final int PS_IPC_MANAGER_CONNECTION_STATE_ACTIVE_PHONE =
            HEADER_ID_START + 1816;
    public static final int PS_IPC_IS_CONNECTED_PHONE_ID_REQUIRED =
            HEADER_ID_START + 1817;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_SIZE
            = HEADER_ID_START + 1818;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_NO_CALL_AVAILABLE
            = HEADER_ID_START + 1819;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_TWO_CALL_IN_ONE_DEVICES
            = HEADER_ID_START + 1820;

    public static final int PS_PSM_NOTIFY_ACTIVE_CALL_IN_PROGRESS_CALLSTATE_MGR_NULL
            = HEADER_ID_START + 1821;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_SINGLE_CALL
            = HEADER_ID_START + 1822;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_TWO_PHONE_CALL
            = HEADER_ID_START + 1823;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_UNHANDLED
            = HEADER_ID_START + 1824;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_IN_FIRST_PHONE
            = HEADER_ID_START + 1825;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_IN_SECOND_PHONE
            = HEADER_ID_START + 1826;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_INCOMING_CALL
            = HEADER_ID_START + 1827;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_HOLD
            = HEADER_ID_START + 1828;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_DATALIST_EMPTY
            = HEADER_ID_START + 1829;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_NOTIFIEDLIST_EMPTY
            = HEADER_ID_START + 1830;

    public static final int PS_CALLSTATE_MGR_HOLD_ACTIVE_CALL_IF_AVAILABLE_DEVICEID
            = HEADER_ID_START + 1831;

    public static final int PS_FSS_ON_SERV_GET_PROXY_NAV_SERVICE_IS_NULL =
            HEADER_ID_START + 1832;
    public static final int PS_FSS_PROXY_NAV_STATUS =
            HEADER_ID_START + 1833;
    public static final int PS_FEATURE_SET_SERV_GET_PROXY_NAV_REMOTE_EXCEPTION =
            HEADER_ID_START + 1834;
    public static final int PS_FSS_MANAGER_FOR_PROXY_NAV_NULL =
            HEADER_ID_START + 1835;
    public static final int PS_FSS_MANAGER_BROADCAST_SENT =
            HEADER_ID_START + 1836;
    public static final int PS_PSM_DEV_SRV_REMOTE_EXCEPTON =
            HEADER_ID_START + 1837;
    public static final int PS_PSM_TOM_TOM_DEV_SRV_NULL =
            HEADER_ID_START + 1838;
    public static final int PS_PSM_TOM_TOM_SIRI_STATUS =
            HEADER_ID_START + 1839;
    public static final int PS_PSM_TOM_TOM_VR_STATUS =
            HEADER_ID_START + 1840;
    public static final int PS_PSM_TOM_TOM_DEV_DATA_NULL =
            HEADER_ID_START + 1841;
    public static final int PS_FSS_KEY_PROXY_NAV_STATUS =
            HEADER_ID_START + 1842;
    public static final int PS_PSM_PAIRED_DEV_LISTMAP_NULL =
            HEADER_ID_START + 1843;
    public static final int PS_FSS_MANAGER_SERVICE_BONDED_FALSE =
            HEADER_ID_START + 1844;
    public static final int PS_FSS_KEY_PROXY_NAV_STATUS_FALSE =
            HEADER_ID_START + 1845;
    public static final int PS_FSS_MANAGER_TOMTOM_NOT_SUPPORTED_VEHICLE_MODEL =
            HEADER_ID_START + 1846;
    public static final int PS_FSS_MANAGER_BROADCAST_NOT_SENT =
            HEADER_ID_START + 1847;
    public static final int PHONE_SERVICE_IPC_PSM_TELEMATIC_REQUEST_BINDER_REMOTE_EXCEPTION
            = HEADER_ID_START + 1848;
    public static final int PHONE_SERVICE_IPC_PSM_TELEMATIC_REQUEST_UNBIND_REMOTE_EXCEPTION
            = HEADER_ID_START + 1849;

    public static final int PS_IPC_PSM_IPC_LISTENER_VEHICLE_SETTINGS_CHANGE
            = HEADER_ID_START + 1850;
    public static final int PS_IPC_PSM_IPC_LISTENER_BIND
            = HEADER_ID_START + 1851;
    public static final int PS_IPC_PSM_IPC_ON_CLEAR_PHONE
            = HEADER_ID_START + 1852;
    public static final int PS_IPC_PSM_IPC_CLEAR_PHONE_IPC_MANAGER_NULL
            = HEADER_ID_START + 1853;
    public static final int PS_IPC_PSM_IPC_LISTENER_PHONE_REPETITION_ENABLED_STATUS
            = HEADER_ID_START + 1854;
    public static final int PS_IPC_PSM_IPCMS_INTERFACE_NULL
            = HEADER_ID_START + 1855;
    public static final int PS_IPC_PSM_IPCMS_TELEMATIC_INTERFACE_NULL
            = HEADER_ID_START + 1856;
    public static final int PS_FAVORITE_CONTACT_MANAGER_UPDATE_CACHE_LIST_SIZE
            = HEADER_ID_START + 1857;

    public static final int PS_FAVORITE_CONTACT_DB_HELPER_FAV_CONTACT_LIST_SIZE
            = HEADER_ID_START + 1859;

    public static final int PS_FAVORITE_CONTACT_MANAGER_IS_ADD_POSSIBLE
            = HEADER_ID_START + 1862;
    public static final int PS_FAVORITE_CONTACT_DB_HELPER_FAV_CONTACT_ENTIRE
            = HEADER_ID_START + 1863;

    public static final int PHONE_SERVICE_CSM_IS_AVAILABLE_CALLDATA
            = HEADER_ID_START + 1864;

    public static final int PHONE_SERVICE_CSM_IS_AVAILABLE
            = HEADER_ID_START + 1865;

    public static final int PHONE_SERVICE_CSM_REMOVE_FROM_CONF_MAP
            = HEADER_ID_START + 1866;

    public static final int PHONE_SERVICE_CSM_REMOVED_FROM_CONF_MAP
            = HEADER_ID_START + 1867;

    public static final int PHONE_SERVICE_CSM_NOT_PRESENT
            = HEADER_ID_START + 1868;

    public static final int PHONE_SERVICE_CALLDATA_REMOVED_CONF_MAP
            = HEADER_ID_START + 1869;

    public static final int PHONE_SERVICE_CSM_REMOVE_FROM_CONF_MAP_NULL
            = HEADER_ID_START + 1870;

    public static final int DEH_HANDLE_EVENT_DATA =
            HEADER_ID_START + 1871;
    public static final int DEH_HANDLE_EVENT_URI =
            HEADER_ID_START + 1872;
    public static final int PSM_SHOW_PHONE_HMI_SCREEN =
            HEADER_ID_START + 1873;
    public static final int DEH_HANDLE_EVENT_PARAMS =
            HEADER_ID_START + 1874;
    public static final int PSM_IS_DIAL_FEATURE_AVAILABLE =
            HEADER_ID_START + 1875;
    public static final int DEH_PSM_NULL_OR_DIAL_NOT_AVAILABLE =
            HEADER_ID_START + 1876;
    public static final int DEH_EVENT_NOT_TELEPHONE =
            HEADER_ID_START + 1877;
    public static final int DEH_URI_NULL =
            HEADER_ID_START + 1878;
    public static final int PS_CALL_STATE_MNGR_CL_CONNECTION_MAP_SIZE =
            HEADER_ID_START + 1879;
    public static final int PSM_IS_ECALL_IN_PROGRESS =
            HEADER_ID_START + 1880;
    public static final int PS_PSM_ON_OK_HARD_KEY_CALL_LIST_SAME_DEVICE = HEADER_ID_START + 1881;
    public static final int PS_PSM_ON_OK_HARD_KEY_NOT_WL_OR_MX = HEADER_ID_START + 1882;

    public static final int PS_SBFAT_CALL_DATA_INCOMING_CHECK = HEADER_ID_START + 1883;
    public static final int PHONE_SERVICE_SBFAT_BROADCAST_SENDING = HEADER_ID_START + 1884;
    public static final int PHONE_SERVICE_CSM_SBFAT_CALL_STATE = HEADER_ID_START + 1886;
    public static final int CSM_SBFAT_CALL_SATAE_ACTIVE = HEADER_ID_START + 1887;
    public static final int CSM_SBFAT_PHONE_SERVICE_MANAGER_IS_NULL = HEADER_ID_START + 1888;
    public static final int CSM_SBFAT_CALL_AUDIO_STATE = HEADER_ID_START + 1889;
    public static final int PHONE_SERVICE_CONNECTAUDIO_DEVICESERVICE_NULL = HEADER_ID_START + 1890;
    public static final int PHONE_SERVICE_CONNECTAUDIO_REMOTE_EXCEPTION = HEADER_ID_START + 1891;
    public static final int CSM_SBFAT_CALL_SATAE_INVALID_CASE = HEADER_ID_START + 1892;
    public static final int CSM_OK_TIGGER_CALL_COUNT = HEADER_ID_START + 1893;
    public static final int PS_CSM_SBFAT_CALL_DATA_LIST_DEVICEID = HEADER_ID_START + 1894;
    public static final int CSM_SBFAT_CALL_AUDIO_STATE_INVALID_CASE = HEADER_ID_START + 1895;
    public static final int CSM_PHONE_INCOMING_CALL_TRANSFER_STATUS = HEADER_ID_START + 1896;
    public static final int CSM_PHONE_INCOMING_CALL_TRANSFER_AUDIO_STATE = HEADER_ID_START + 1897;
    public static final int CSM_RUN_CALLDATA_NULL = HEADER_ID_START + 1898;
    public static final int CSM_ICTD_WAITING_CALLDATA_NULL = HEADER_ID_START + 1899;
    public static final int PHONE_SERVICE_SBFAT_FOR_AA = HEADER_ID_START + 1900;
    public static final int CSM_PHONE_SET_CALL_TRANSFER_STATUS = HEADER_ID_START + 1901;
    public static final int CSM_PHONE_GET_CALL_TRANSFER_STATUS = HEADER_ID_START + 1902;
    public static final int CSM_INCOMING_CALL_TRANSFER_ACTION_ENTRY = HEADER_ID_START + 1903;
    public static final int PS_PSM_VR_NPCP_BROADCAST
            = HEADER_ID_START + 1905;

    public static final int PS_PSM_VR_NPCP_BROADCAST_VEHICLE_MODEL_NOT_SUPPORTED
            = HEADER_ID_START + 1906;

    public static final int PS_PSM_VR_NPCP_BROADCAST_PROJECTION_ACTIVE
            = HEADER_ID_START + 1907;

    public static final int PS_PSM_VR_NPCP_BROADCAST_CONNECTED_DEVICE_LIST
            = HEADER_ID_START + 1908;

    public static final int PS_PSM_VR_NPCP_BROADCAST_CHECK_SHOW_POPUP
            = HEADER_ID_START + 1909;

    public static final int PSM_HVKPE_DEVICE_LIST_SIZE
            = HEADER_ID_START + 1910;

    public static final int PS_PSM_VR_NPCP_BROADCAST_CONNECTED_DEVICE_LIST_NULL
            = HEADER_ID_START + 1912;

    public static final int PS_PSM_VR_NPCP_BROADCAST_CONTEXT_NULL
            = HEADER_ID_START + 1913;

    public static final int PS_PSM_DB_DECRYPT_COMPLETED_HFP_CONNECTED_DEV_DATA
            = HEADER_ID_START + 1914;

    public static final int PS_PSM_DB_DECRYPT_COMPLETED_HFP_CONNECTED_LIST_SIZE_EMPTY
            = HEADER_ID_START + 1915;

    public static final int PS_PSM_DB_DECRYPT_COMPLETED_HFP_CONNECTED_LIST_REM_EXCEPTION
            = HEADER_ID_START + 1916;

    public static final int PS_PSM_DB_DECRYPT_COMPLETED_DEV_MGR_SERVICE_NULL
            = HEADER_ID_START + 1917;

    public static final int PS_PSM_DB_DECRYPT_COMPLETED_PBAP_CON_REQUESTED
            = HEADER_ID_START + 1918;

    public static final int PHONE_SERVICE_DEVICE_DETAILS_REPEAT_NOTIFICATION
            = HEADER_ID_START + 1919;
    public static final int PHONE_SERVICE_ISREPEAT_INVALID_DEVICE_DATA
            = HEADER_ID_START + 1920;
    public static final int PHONE_SERVICE_ISREPEAT_DEVICE_DATA_RETURN
            = HEADER_ID_START + 1921;

    public static final int PS_CONTACT_MGR_CONTACT_TASK_NOT_NULL
            = HEADER_ID_START + 1922;

    public static final int PS_ISM_GETCURRENTSYSTEMSTATE =
            HEADER_ID_START + 1923;

    public static final int PS_PISM_AUDIO_MODE_ISM_EXCEPTION =
            HEADER_ID_START + 1924;

    public static final int PISM_GETAUDIOMODE_MINFOTAINMENT_STATEMANAGER_SERVICE_NULL =
            HEADER_ID_START + 1925;

    public static final int PISM_GETAUDIOMODE_MISAUDIOMODEENABLED =
            HEADER_ID_START + 1926;

    public static final int PISM_GETAUDIOMODE_AUDIOMODE_FROM_ISM =
            HEADER_ID_START + 1927;

    public static final int PHONE_SERVICE_ANY_PROJECTION_ACTIVE_OR_COONECTING_STTUS
            = HEADER_ID_START + 1928;
    public static final int PHONE_SERVICE_IS_PROJECTION_REQUEST_ONGOING_REMOTE_EXCEPTION
            = HEADER_ID_START + 1929;
    public static final int PS_IPCMS_IIPC_PHONE_SERVICE_NOTIFICATION_IS_NULL
            = HEADER_ID_START + 1930;
    public static final int PS_NOTIFY_SCREEN_OFF_STATUS
            = HEADER_ID_START + 1931;
    public static final int PS_PSM_CONNECTED_DEVICE_LIST_SIZE
            = HEADER_ID_START + 1932;
    public static final int PHONE_SERVICE_IPCMS_DEVICE_DETAILS_ON_DISCONNECTION =
            HEADER_ID_START + 1933;
    public static final int PHONE_SERVICE_LAST_DISCONNECTED_DEVICE =
            HEADER_ID_START + 1934;
    public static final int PHONE_SERVICE_LAST_DISCONNECTED_DEVICE_IN_IPCMS =
            HEADER_ID_START + 1935;

    public static final int PSM_SPCSTI_MINFTMNT_STATE_MNGR_ELSE
            = HEADER_ID_START + 1936;
    public static final int PSM_GSS_VHCL_CNFG_MNGR_GET_INSTNC_NULL
            = HEADER_ID_START + 1937;
    public static final int PSM_GSS_VEHCL_CNFG_MNGR_GET_INSTNC_NULL
            = HEADER_ID_START + 1938;
    public static final int PS_PSM_GET_SOS_PROXI_FAILURE_OCCURED
            = HEADER_ID_START + 1939;
    public static final int PHONE_SERVICE_PROXY_SOS_PROXI
            = HEADER_ID_START + 1940;
    public static final int PSM_GSS_ERROR_STATUS
            = HEADER_ID_START + 1941;
    public static final int PHONE_SERVICE_IS_DEVICE_ID_PRESENT_IN_MAP =
            HEADER_ID_START + 1942;
    public static final int PS_PSM_CONNECTED_PROFILE = HEADER_ID_START
            + 1943;
    public static final int PS_PSM_CONNECTED_PROFILE_INVALID = HEADER_ID_START
            + 1944;
    public static final int PSM_SWITCHED_TO_HFP_FROM_AA
            = HEADER_ID_START + 1945;
    public static final int PEIKM_PHS_SUBSCRIBE_IGNORED_PRIORITY_ALREADY_USED
            = HEADER_ID_START + 1946;
    public static final int PEIKM_SET_TEL_SUBSCRIPTION_PRIORITY
            = HEADER_ID_START + 1947;
    public static final int PS_PEIKM_ON_KEY_CB
            = HEADER_ID_START + 1948;

    public static final int PS_PAM_AUDIOMIC_MIC_NOT_REQUESTED
            = HEADER_ID_START + 1949;
    public static final int PS_PAM_AUDIOMIC_MIC_NOT_RELEASED
            = HEADER_ID_START + 1950;

    public static final int PS_PSM_SEND_RENOTIFY_BROADCASTCALLBACK
            = HEADER_ID_START + 1951;

    public static final int PHONE_SERVICE_AMM_APP_INVALID_SOURCEID
            = HEADER_ID_START + 1952;

    public static final int PHONE_SERVICE_IPCMS_PHONE_STATUS_IS_NULL =
            HEADER_ID_START + 1953;
    public static final int PHONE_CSM_CALLLIST_NULL =
            HEADER_ID_START + 1954;
    public static final int PHONE_CSM_SET_CONTACTNAME_AND_ID =
            HEADER_ID_START + 1955;
    public static final int PHONE_CSM_SET_CONTACTNAME_AND_ID_ENTRY =
            HEADER_ID_START + 1956;
    public static final int PHONE_CSM_SCAID_CALL_NULL =
            HEADER_ID_START + 1957;
    public static final int PHONE_PSM_REFRESH_AND_NOTIFY_ENTRY =
            HEADER_ID_START + 1958;
    public static final int PHONE_PSM_REFRESH_AND_NOTIFY_BROADCAST_FAILED =
            HEADER_ID_START + 1959;
    public static final int PHONE_SERVICE_CDBH_GACFDB_EXCEPTION =
            HEADER_ID_START + 1960;
    public static final int PHONE_SERVICE_CDBM_GAJCL_DEVICE_DB_NULL =
            HEADER_ID_START + 1961;

    public static final int CSM_GET_DEVICE_DATA_NULL = HEADER_ID_START + 1962;
    public static final int CSM_GET_DEVICE_ID = HEADER_ID_START + 1963;
    public static final int CSM_GET_HFP_STATUS = HEADER_ID_START + 1964;
    public static final int PSM_GET_DEVICE_DATA_DEVICE_ID = HEADER_ID_START + 1965;
    public static final int CSM_GET_DEVICE_DATA_FROM_CALL_DEVICE_ID_NULL = HEADER_ID_START + 1966;
    public static final int PS_CDBM_RASI_CHAR_LIST_EMPTY = HEADER_ID_START + 1967;
    public static final int PS_CDBM_RASI_CHAR_LIST_RESET_STATUS = HEADER_ID_START + 1968;
    public static final int PS_CDBM_GACL_CHAR_LIST_FROM_DB_SIZE = HEADER_ID_START + 1969;
    public static final int PS_CDBM_GACL_CHAR_LIST_FROM_DB_EMPTY = HEADER_ID_START + 1970;
    public static final int PS_CDBM_DPD_CHAR_LIST_REMOVED_FOR_DEVICE = HEADER_ID_START + 1971;
    public static final int CDH_GET_CONTACT_ENTRY_BY_ID_DB_NULL = HEADER_ID_START + 1973;
    public static final int CDH_REMOVE_DELETED_CONTACT_DB_NULL = HEADER_ID_START + 1974;
    public static final int CDH_ADD_CONTACT_CONTACT_DB_NULL = HEADER_ID_START + 1975;
    public static final int CDH_REMOVE_CONTACT_CONTACT_DB_NULL = HEADER_ID_START + 1976;
    public static final int CDH_CHECK_CACHED_AVAIL_CONTACT_CONTACT_DB_NULL = HEADER_ID_START + 1977;
    public static final int CDH_GET_CONTACT_LIST_COUNT_DB_NULL = HEADER_ID_START + 1978;
    public static final int CDH_GET_HASH_CODE_DB_NULL = HEADER_ID_START + 1979;

    public static final int PHONE_SERVICE_CSM_GET_NOTIFIED_CALLLIST
            = HEADER_ID_START + 1980;

    public static final int PHONE_SERVICE_CSM_GET_NOTIFIED_CALLLIST_IS_NULL
            = HEADER_ID_START + 1981;
    public static final int PHONE_SERVICE_NOTIFY_DEVICE_DATA = HEADER_ID_START + 1982;
    public static final int PHONE_SERVICE_VR_STATUS = HEADER_ID_START + 1983;
    public static final int PHONE_SERVICE_NOTIFY_DEVICE = HEADER_ID_START + 1984;
    public static final int PHONE_SERVICE_ACTUAL_VR_STATUS = HEADER_ID_START + 1985;
    public static final int PHONE_SERVICE_ITS_ANDROID_DEVICE = HEADER_ID_START + 1986;
    public static final int PSM_NVRSTM_DEVICE_DATA_NULL = HEADER_ID_START + 1987;
    public static final int PSM_NVRSTM_DEVICE_NULL = HEADER_ID_START + 1988;
    public static final int PSM_NVRSTM_INTENT_NULL = HEADER_ID_START + 1989;
    public static final int PS_PSM_NOTIFY_SIRI_MEDIA = HEADER_ID_START + 1990;
    public static final int PS_PSM_GET_SIRI_DETAILS_FROM_MEDIA = HEADER_ID_START + 1991;
    public static final int PS_PSM_NOTIFY_SIRI_MEDIA_WITHOUT_BROADCAST = HEADER_ID_START + 1992;
    public static final int PHONE_SERVICE_GET_FAVORITE_LIST
            = HEADER_ID_START + 1993;
    public static final int PHONE_SERVICE_GET_FAVORITE_LIST_DEVMGR_NULL
            = HEADER_ID_START + 1994;
    public static final int PHONE_SERVICE_NOTIFY_FAVORITE_LIST_SIZE
            = HEADER_ID_START + 1995;
    public static final int PHONE_SERVICE_NOTIFY_FAVORITE_LIST_INVALID_SIZE
            = HEADER_ID_START + 1996;
    public static final int PHONE_SERVICE_NOTIFY_FAVORITE_LIST_ADDED_OR_REMOVED
            = HEADER_ID_START + 1997;
    public static final int PHONE_SERVICE_NOTIFY_FAVORITE_LIST_PREVIOUS_SIZE
            = HEADER_ID_START + 1998;
    public static final int PHONE_SERVICE_NOTIFY_FAVORITE_LIST_IS_NULL
            = HEADER_ID_START + 1999;

    public static final int PHONE_SERVICE_ISREPEAT_PHONE_STATUS_INFORMATION_RETURN
            = HEADER_ID_START + 2000;

    public static final int PS_RETRY_MIC_REQUEST
            = HEADER_ID_START + 2001;
    public static final int PHONE_SERVICE_MIS_CALLAUDIOMAPAVAILABLE
            = HEADER_ID_START + 2002;
    public static final int PS_PAM_START_TIMER_SCHEDULE
            = HEADER_ID_START + 2003;
    public static final int PS_PAM_START_TIMER_MTIMERSTARTED_TRUE
            = HEADER_ID_START + 2004;
    public static final int PAM_RETRY_TIMER_ENTRY
            = HEADER_ID_START + 2005;
    public static final int PAM_RETRY_TIMER_COUNT_TEN
            = HEADER_ID_START + 2006;
    public static final int PAM_RETRY_TIMER_TASK_CANCEL
            = HEADER_ID_START + 2007;
    public static final int PAM_RETRY_TIMER_TASK_CANCEL_METHOD
            = HEADER_ID_START + 2008;
    public static final int PAM_START_MIC_RETRY_TIMER
            = HEADER_ID_START + 2009;
    public static final int PAM_MIC_REQUEST_NOT_STARTED
            = HEADER_ID_START + 2010;
    public static final int PAM_MIC_EVENT_IS_NEITHER_GRANTED_NOR_NOT_GRANTED
            = HEADER_ID_START + 2011;
    public static final int PSM_DEVICE_SERVICE_INTERFACE_PROJ_PROFILE
            = HEADER_ID_START + 2012;
    public static final int PHONE_SERVICE_MANAGER_REMOTE_EXCEPTION
            = HEADER_ID_START + 2013;
    public static final int PS_PAM_CARLIFE_NOT_CONNECTED
            = HEADER_ID_START + 2014;
    public static final int CSM_CALLDATA_FOR_CALL_TRANSFER_CALLED =
            HEADER_ID_START + 2015;
    public static final int DB_DECRYPTION_CONTACTS_MANAGER_NULL = HEADER_ID_START + 2016;
    public static final int PHONE_SERVICE_CDBH_GSDBI_EXCEPTION =
            HEADER_ID_START + 2017;
    public static final int PHONE_SERVICE_CDBH_IFCT_EXCEPTION =
            HEADER_ID_START + 2018;
    public static final int PHONE_SERVICE_CDBH_UCI_EXCEPTION =
            HEADER_ID_START + 2019;
    public static final int PHONE_SERVICE_CDBH_AA_EXCEPTION =
            HEADER_ID_START + 2020;
    public static final int PHONE_SERVICE_CDBH_ICT_EXCEPTION =
            HEADER_ID_START + 2021;

    public static final int PS_RDBH_DELETE_RECENT_DATA_DELETED_COUNT
            = HEADER_ID_START + 2022;
    public static final int PS_RLPM_GET_RCNT_CALL_LOG_LIST_LAST_FETCH_TIME
            = HEADER_ID_START + 2023;
    public static final int PS_RLPM_GET_RCNT_CALL_LOG_LIST_RECENTS_COUNT
            = HEADER_ID_START + 2024;
    public static final int PS_RLPM_GET_RCNT_CALL_LOG_LIST_LATEST_FETCHED_TIME
            = HEADER_ID_START + 2025;
    public static final int PS_RLPM_GET_RCNT_CALL_LOG_LIST_CURSOR_EMPTY
            = HEADER_ID_START + 2026;

    public static final int PHONE_SERVICE_ON_MIC_MUTE_MIC_STATUS =
            HEADER_ID_START + 2027;
    public static final int PHONE_SERVICE_ON_MIC_MUTE_FROM_AMM =
            HEADER_ID_START + 2028;
    public static final int CSM_MANAGE_MUTE_IN_DIAL_MIC_STATUS =
            HEADER_ID_START + 2029;
    public static final int CSM_MANAGE_MUTE_IN_DIAL_MDEVICESERVICE_STATUS_IS_NULL =
            HEADER_ID_START + 2030;
    public static final int CSM_MANAGE_MUTE_IN_DIAL_MLASTDIALEDCALLID_NOT_EQUAL =
            HEADER_ID_START + 2031;
    public static final int CSM_MANAGE_MUTE_IN_DIAL_CALLDATALIST_NULL =
            HEADER_ID_START + 2032;
    public static final int CSM_MANAGE_MUTE_IN_DIAL_MPASPM_IS_NULL =
            HEADER_ID_START + 2033;
    public static final int PASPM_AUDIO_SIGNAL_PROCESSING_SERVICE_NULL =
            HEADER_ID_START + 2034;
    public static final int PS_NOTIFY_IPC_CALL_TRIGGERED
            = HEADER_ID_START + 2035;

    public static final int PS_HVROBD_VR_STATUS = HEADER_ID_START + 2036;
    public static final int PS_HVROBD_DEVICE_ID = HEADER_ID_START + 2037;
    public static final int PS_HVROBD_GET_ADDRESS_ID = HEADER_ID_START + 2038;
    public static final int PS_PHONE_AUDIO_MANAGER_NULL = HEADER_ID_START + 2039;
    public static final int PS_BLUETOOTH_DEVICE_NULL = HEADER_ID_START + 2040;
    public static final int PS_DEVICE_IDS_DIFFERENT = HEADER_ID_START + 2041;
    public static final int PS_VR_STATUS_DISCONNECTED = HEADER_ID_START + 2042;

    public static final int PS_PSM_NOTIFY_IPC_NOTIFY_INFORMATION_NOT_AVAILABLE = HEADER_ID_START + 2043;
    public static final int PS_PSM_NOTIFY_IPC_INFORMATION_NOT_AVAILABLE_MIPCPSM_NULL
            = HEADER_ID_START + 2044;
    public static final int PS_NOTIFICATION_FOR_INFORMATION_NOT_AVAILABLE
            = HEADER_ID_START + 2045;
    public static final int PS_IPC_MANAGER_INFORMATION_NOT_AVAILABLE
            = HEADER_ID_START + 2046;
    public static final int PS_PSM_GET_HFP_CONNECTION_STATUS_REMOTE_EXCEPTION
            = HEADER_ID_START + 2047;
    public static final int PS_PSM_GET_HFP_CONNECTION_STATUS
            = HEADER_ID_START + 2048;
    public static final int PS_PSM_IS_CACHED_CONTACT_AVAILABLE
            = HEADER_ID_START + 2049;

    public static final int PHN_EXT_KEY_MANAGER_SHORT_KEY_RETRY_SUBSCRIBE_STATUS
            = HEADER_ID_START + 2050;
    public static final int PHN_EXT_KEY_MANAGER_LONG_KEY_RETRY_SUBSCRIBE_STATUS
            = HEADER_ID_START + 2051;
    public static final int PHN_EXT_KEY_MANAGER_STATUS_AND_RETRY_COUNT
            = HEADER_ID_START + 2052;
    public static final int PHN_EXT_KEY_MANAGER_RUNNABLE_KEY
            = HEADER_ID_START + 2053;
    public static final int PHN_EXT_KEY_MANAGER_SET_RUNNABLE_EMPTY
            = HEADER_ID_START + 2054;
    public static final int PHN_EXT_KEY_MANAGER_REMOVE_RUNNABLE_EMPTY
            = HEADER_ID_START + 2055;
    public static final int PHN_EXT_KEY_MANAGER_RUNNABLE_REMOVE_KEY
            = HEADER_ID_START + 2056;
    public static final int PHN_EXT_KEY_MANAGER_LONG_PRESS_REMOVE_RUNNABLE_EMPTY
            = HEADER_ID_START + 2057;
    public static final int PHN_EXT_KEY_MANAGER_ADD_LONG_PRESS_RUNNABLE_EMPTY
            = HEADER_ID_START + 2058;
    public static final int PHN_EXT_KEY_MANAGER_RUNNABLE_REMOVE_LONGKEY_KEY
            = HEADER_ID_START + 2059;
    public static final int PHN_EXT_KEY_MANAGER_REMOVE_HARDKEY_DATA_NULL
            = HEADER_ID_START + 2061;
    public static final int PHN_EXT_KEY_MANAGER_LONGPRESS_DATA_NULL
            = HEADER_ID_START + 2062;
    public static final int PHN_EXT_KEY_MANAGER_REMOVE_SHORTKEY_DATA_NULL
            = HEADER_ID_START + 2063;
    public static final int PHN_EXT_KEY_MANAGER_SET_SHORTKEY_DATA_NULL
            = HEADER_ID_START + 2064;
    public static final int PHN_EXT_KEY_MANAGER_LONG_ACTION_KEY_DATA_NULL
            = HEADER_ID_START + 2065;
    public static final int PHN_EXT_KEY_MANAGER_SHORT_ACTION_DATA_NULL
            = HEADER_ID_START + 2066;

    public static final int RINGTONE_URI_NULL = HEADER_ID_START + 2067;
    public static final int CONTEXT_NULL = HEADER_ID_START + 2068;
    public static final int MEDIAPLAYER_NULL = HEADER_ID_START + 2069;
    public static final int IPCPSM_CALL_ACTIVE_TEXT
            = HEADER_ID_START + 2070;
    public static final int PS_IPC_MANAGER_EXIT_BROWSING
            = HEADER_ID_START + 2071;
    public static final int PS_IPC_MANAGER_EXIT_BROWSING_NULL
            = HEADER_ID_START + 2072;
    public static final int IPC_PSM_NOTIFY_IPC_EXIT_BROWSING_IPC_MNGR_OBJECT_REFERENCE_IS_NULL
            = HEADER_ID_START + 2073;
    public static final int PSM_NOTIFY_EXIT_BROWSING_DEVICE_ID_IS_NULL
            = HEADER_ID_START + 2074;
    public static final int PS_EXIT_BROWSING
            = HEADER_ID_START + 2075;
    public static final int PS_PHONE_CALL_LIST_EMPTY
            = HEADER_ID_START + 2076;
    public static final int PS_TELECOM_MAP_SIZE
            = HEADER_ID_START + 2077;
    public static final int PSM_VR_STATUS
            = HEADER_ID_START + 2078;
    public static final int PS_PHONE_ADDED_TO_TELCOM_MAP
            = HEADER_ID_START + 2079;
    public static final int PS_PHONE_NO_DATA_IN_MAP
            = HEADER_ID_START + 2080;
    public static final int PS_PHONE_REMOVED_FROM_TELCOM_MAP
            = HEADER_ID_START + 2081;
    public static final int PS_CALL_DATA_NULL
            = HEADER_ID_START + 2082;
    public static final int PS_CALL_STATUS
            = HEADER_ID_START + 2083;
    public static final int PS_GET_ACTIVE_PHONE_ID
            = HEADER_ID_START + 2084;
    public static final int PS_IPC_MANAGER_SHOW_BROWSING_DEVICE_ID
            = HEADER_ID_START + 2085;
    public static final int PS_IPC_NO_INFO_DEVICE_ID
            = HEADER_ID_START + 2086;
    public static final int PS_IPC_EXIT_BROWSING_DEVICE_ID
            = HEADER_ID_START + 2087;

    public static final int PS_PSM_NOTIFY_BOND_BONDED_TO_SERVICE_DEVICEID
            = HEADER_ID_START + 2088;

    public static final int PS_IS_HFP_CONNECTED
            = HEADER_ID_START + 2089;

    public static final int PS_PSM_UPDATE_CONNECTED_DEVICE_MAP_DEVICE_ID
            = HEADER_ID_START + 2090;
    public static final int PS_PSM_UPDATE_CONNECTED_DEVICE_MAP
            = HEADER_ID_START + 2091;
    public static final int PS_PSM_UPDATED_CONNECTED_DEVICE_MAP
            = HEADER_ID_START + 2092;
    public static final int PS_PSM_UPDATED_CONNECTED_PROFILE_MAP
            = HEADER_ID_START + 2093;
    public static final int PHONE_SERVICE_MANAGER_ACTIVE_PHONE_CHANGE_RECEIVED
            = HEADER_ID_START + 2094;
    public static final int PS_PSMNGR_GET_DEFAULT_EMERGENCY_NUMBER
            = HEADER_ID_START + 2095;
    public static final int PS_CONTACT_MGR_PBAPSTATUSMAP_CONNECTED
            = HEADER_ID_START + 2096;
    public static final int PS_CONTACT_MGR_PBAPSTATUSMAP_NOT_CONTAIN_DEVICEID
            = HEADER_ID_START + 2097;
    public static final int PS_CONTACT_MGR_GET_PBAPCONNECTION_STATUS
            = HEADER_ID_START + 2098;

    public static final int PS_ISM_RE_SUBSCRIBE_SERVICE_CONN_CONNECTED
            = HEADER_ID_START + 2099;
    public static final int PISM_PHN_INFTMNT_SRVC_RE_SUBSCRIBE_SYSTM_STATE_LSTNR_NULL
            = HEADER_ID_START + 2100;
    public static final int PISM_PHN_INFTMNT_SRVC_RE_SUBSCRIBE_SYSTM_PWR_OFF_STATE_LSTNR_NULL
            = HEADER_ID_START + 2101;
    public static final int PISM_RE_SUBSCRIBE_AVLBLTY_CHNG_LSTNR_NULL
            = HEADER_ID_START + 2102;
    public static final int PISM_RE_SUBSCRIBE_AUDIO_MODE_CHNG_LSTNR_NULL
            = HEADER_ID_START + 2103;
    public static final int PISM_PHN_INFTMNT_SRV_RE_SUBSCRIBE_CNCTN_MINFTMNT_STATE_MNGR_SRVC_NULL
            = HEADER_ID_START + 2104;
    public static final int PSM_INFOTAINMENT_MNGR_NULL
            = HEADER_ID_START + 2105;
    public static final int PS_RCM_NOTIFY_RECENT_DOWNLOAD_COMPLETE = HEADER_ID_START
            + 2106;
    public static final int PS_RCM_NOTIFY_DOWNLOAD_COMPLETE_RECENTS_COUNT = HEADER_ID_START
            + 2107;
    public static final int PS_RCM_NOTIFY_DOWNLOAD_COMPLETE_INCOMING_MAP = HEADER_ID_START
            + 2108;
    public static final int PS_RCM_NOTIFY_DOWNLOAD_COMPLETE_OUTGOING_MAP = HEADER_ID_START
            + 2109;
    public static final int CONTACT_DB_MANAGER_CHARACTERS_FROM_INDEXNAME_FOR_APAC
            = HEADER_ID_START + 2110;
    public static final int CONTACT_DB_MANAGER_CHARACTERS_FROM_INDEXNAME_FOR_APAC_EMPTY
            = HEADER_ID_START + 2111;
    public static final int PS_PSM_NOTIFY_FAVORITE_LIST_CHANGED = HEADER_ID_START
            + 2112;

    public static final int PS_PSM_IPCMS_IS_PRESENT_IN_PENDING_QUEUE = HEADER_ID_START
            + 2113;
    public static final int PS_PSM_IPCMS_ADDED_TO_PENDING_QUEUE = HEADER_ID_START
            + 2114;
    public static final int PS_PSM_IPCMS_REMOVED_FROM_PENDING_QUEUE = HEADER_ID_START
            + 2115;
    public static final int PHONE_SERVICE_IPCMS_PENDING_LIST = HEADER_ID_START
            + 2116;
    public static final int PHONE_SERVICE_IPCMS_PHONE_CALL_LIST = HEADER_ID_START
            + 2117;
    public static final int PHONE_SERVICE_IPCMS_DEVICE_ID = HEADER_ID_START
            + 2118;
    public static final int PHONE_SERVICE_IPCMS_NOTIFY_CONDITION_FAIL = HEADER_ID_START
            + 2119;
    public static final int CDM_GE_CONTACTS_NULL = HEADER_ID_START
            + 2120;
    public static final int PS_CDBM_DPD_CCL_LIST_REMOVED_FOR_DEVICE = HEADER_ID_START
            + 2121;
    public static final int PS_CDBM_RASI_ECL_RESET_STATUS = HEADER_ID_START
            + 2122;
    public static final int PS_CDBM_RASI_ECL_EMPTY = HEADER_ID_START
            + 2123;
    public static final int CDM_GCCL_ECE_NULL = HEADER_ID_START
            + 2124;
    public static final int CONTACT_DB_MANAGER_ABC_JUMP_GET_CHARACTERS_SIZE_FINAL =
            HEADER_ID_START + 2125;
    public static final int PHONE_SERVICE_CDH_GCLFI_EXCEPTION
            = HEADER_ID_START + 2126;
    public static final int PS_PAM_AUDIOMIC_LAST_MIC_EVENT
            = HEADER_ID_START + 2127;
    public static final int PS_PAM_MIS_STOPINTERRUPT_REQUESTED
            = HEADER_ID_START + 2128;
    public static final int PS_PAM_MIC_REQUESTED
            = HEADER_ID_START + 2129;
    public static final int PAM_MIS_MIC_VALUE
            = HEADER_ID_START + 2130;
    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_EVENT_RELEASE_NOTIFICATION
            = HEADER_ID_START + 2131;

    public static final int PHONE_SERVICE_UNREGISTER_PHONE_ANS_KEYS
            = HEADER_ID_START + 2132;
    public static final int PHONE_SERVICE_REGISTER_PHONE_ANS_KEYS
            = HEADER_ID_START + 2133;

    public static final int SUBSCRIBE_PHONE_ANSWER_LONG_PRESS_DUV
            = HEADER_ID_START + 2134;
    public static final int UNSUBSCRIBE_PHONE_ANSWER_LONG_PRESS_DUV
            = HEADER_ID_START + 2135;
    public static final int PSM_SET_CALL_STATUS_TO_EIKM_INCOMING_STATUS_DUV
            = HEADER_ID_START + 2136;
    public static final int PEIKM_REGISTER_VR_LONGPRESS_DUV
            = HEADER_ID_START + 2137;
    public static final int PS_PEIKM_UNREGISTER_VR_LONGPRESS_DUV
            = HEADER_ID_START + 2138;
    public static final int PROJECTION_ACTIVE_FOR_DUV
            = HEADER_ID_START + 2139;
    public static final int UNSUBSCRIBE_PHONE_ANSWER
            = HEADER_ID_START + 2140;
    public static final int REGISTER_HARD_KEYS_DUV
            = HEADER_ID_START + 2141;
    public static final int PS_HVROBD_UNSUBSCRIBE_ANS_KEY_DUV
            = HEADER_ID_START + 2142;
    public static final int PS_NOTIFY_VR_SUBSCRIBE_ANS_KEY_DUV
            = HEADER_ID_START + 2143;
    public static final int PS_NOTIFY_VR_UNSUBSCRIBE_ANS_KEY_DUV
            = HEADER_ID_START + 2144;
    public static final int PS_PSM_ON_OK_HARD_KEY_PRESS
            = HEADER_ID_START + 2145;
    public static final int PHONE_SERVICE_SB_OK_PRESS_RETURN
            = HEADER_ID_START + 2146;
    public static final int PHONE_SERVICE_CSM_DEFAULT_TIME
            = HEADER_ID_START + 2147;
    public static final int CSM_SEND_ACTIVE_TO_DMM
            = HEADER_ID_START + 2148;
    public static final int CSM_SEND_NOT_ACTIVE_TO_DMM
            = HEADER_ID_START + 2149;
    public static final int PS_SEND_PHONECALLSTATE_TO_DMM
            = HEADER_ID_START + 2150;
    public static final int PHONE_SERVICE_NOTIFYCALLSTATETODMM_EXCEPTION
            = HEADER_ID_START + 2151;

    public static final int PHONE_SERVICE_UNREGISTER_PHONE_VR_KEYS
            = HEADER_ID_START + 2152;

    public static final int PSM_SET_CALL_STATUS_TO_EIKM_INCOMING_STATUS_COMPASS
            = HEADER_ID_START + 2153;

    public static final int PEIKM_UNREGISTER_VR_LONG_PRESS
            = HEADER_ID_START + 2154;

    public static final int PEIKM_UNREGISTER_VR_LONG_PRESS_NOT_DUV_ARGOX_RENEGADE
            = HEADER_ID_START + 2155;

    public static final int PSM_SET_CALL_STATUS_TO_EIKM_CALL_COMPASS_VR_SUBSCRIPTION_INCOMING
            = HEADER_ID_START + 2156;

    public static final int PSM_SET_CALL_STATUS_TO_EIKM_CALL_COMPASS_BT_SUBSCRIPTION_BT
            = HEADER_ID_START + 2157;

    public static final int PS_REGISTER_HARD_KEY_DUV_VR_SUBSCRIBE
            = HEADER_ID_START + 2158;

    public static final int PS_REGISTER_VR_LONG_PRESS_DUV_SUBSCRIBE
            = HEADER_ID_START + 2159;

    public static final int PS_PHONE_VR_KEYS_SUBSCRIBE_DUV
            = HEADER_ID_START + 2160;

    public static final int PS_UNREGISTER_PHONE_VR_LONG_PRESS
            = HEADER_ID_START + 2161;

    public static final int PS_SUBSCRIBE_KEY_PRIORITY
            = HEADER_ID_START + 2162;

    public static final int PS_PEIKM_UNSUBSCRIBE_DUV
            = HEADER_ID_START + 2163;

    public static final int PS_PEIKM_SUBSCRIBE_VR_FOR_ALL
            = HEADER_ID_START + 2164;
    public static final int PHONE_SERVICE_TWQ_PHONE_SUPPORT_STATUS
            = HEADER_ID_START + 2165;
    public static final int PHONE_SERVICE_DEVICE_SERVICE_NULL
            = HEADER_ID_START + 2166;
    public static final int PHONE_SERVICE_TWQ_PHONE_SUPPORT_STATUS_EXCEPTION
            = HEADER_ID_START + 2167;
    public static final int PHONE_SERVICE_GET_MULTI_PHONE_SUPPORT
            = HEADER_ID_START + 2168;
    public static final int PHONE_SERVICE_MULTI_PHONE_SUPPORT_STATUS
            = HEADER_ID_START + 2169;

    public static final int PS_CSM_PICK_UP_ENTERED_IN_SINGLE_CALL_LOGIC
            = HEADER_ID_START + 2170;

    public static final int PS_CSM_PICKUP_CALL_ACTIVE_HELD_CALL_ELSE
            = HEADER_ID_START + 2171;

    public static final int PSM_CSM_GET_AUDIO_STATE
            = HEADER_ID_START + 2172;

    public static final int PSM_CSM_GET_AUDIO_STATE_DEVICE_ID
            = HEADER_ID_START + 2173;

    public static final int PSM_CSM_GET_AUDIO_STATE_DEVICE_ID_NULL
            = HEADER_ID_START + 2174;

    public static final int PS_PSM_ANSWER_KEY_PERFORM_ACTION_VALUE
            = HEADER_ID_START + 2175;

    public static final int PS_PSM_VEHICLE_IS_NOT_TORO_MCA_RENEGADE_ARGOX
            = HEADER_ID_START + 2176;

    public static final int PS_PSM_HANDLE_PICK_UP_INCOMING_PRESENT
            = HEADER_ID_START + 2177;

    public static final int PS_CSM_HANDLE_PICKUP_AUDIO_STATE
            = HEADER_ID_START + 2178;

    public static final int PS_CSM_HANDLE_PICKUP_AUDIO_STATE_DISCONNECTED
            = HEADER_ID_START + 2179;

    public static final int PSM_HANDLEPICKUP_ACTION_ON_CALL_PROJECTION_ACTIVE
            = HEADER_ID_START + 2180;

    public static final int PS_PSM_NOTIFY_PERSONAL_ACCOUNT_CHANGED_EMERGENCY_NUMBERS
            = HEADER_ID_START + 2181;

    public static final int PS_PSMNGR_GET_DEFAULT_TOWING_NUMBER
            = HEADER_ID_START + 2182;

    public static final int PS_CM_BROADCAST_TO_INFORM_DECRYPTION_COMPLETED
            = HEADER_ID_START + 2183;

    public static final int PHONE_SERVICE_CONTACT_MANAGER_DECRYPTION_COMPLETED
            = HEADER_ID_START + 2184;

    public static final int PEIKM_PROXY_NAVI_PRESENCE_ENABLED = HEADER_ID_START + 2185;

    public static final int SUBSCRIBE_FOR_DUV_PRIORITY_NOT_EQUAL = HEADER_ID_START + 2186;

    public static final int PS_PSM_PHONE_FEATURE_SET_SERVICE_MANAGER_NULL = HEADER_ID_START + 2187;

    public static final int PS_PSM_IS_PROXY_NAVI_PRESENCE_ENABLED = HEADER_ID_START + 2188;

    public static final int PS_BHM_NOTIFY_VR_VEHICLE_INFO = HEADER_ID_START + 2189;

    public static final int PS_PSM_GET_PROXY_NAVI_PRESENCE_STATUS = HEADER_ID_START + 2190;

    public static final int PS_HVROBD_VEHICLE_MODEL = HEADER_ID_START + 2191;

    public static final int PHONE_SRV_STOP_SHORT_PRESS = HEADER_ID_START + 2192;
    public static final int PHONE_SRV_INVALID_SP_VR_STATUS = HEADER_ID_START + 2193;
    public static final int PHONE_SRV_START_SHORT_PRESS_OTHER_CARLINES = HEADER_ID_START + 2194;
    public static final int PHONE_SRV_STRT_LONG_PRESS = HEADER_ID_START + 2195;
    public static final int PHONE_SRV_STOP_LONG_PRESS = HEADER_ID_START + 2196;
    public static final int PHONE_SRV_INVALID_LP_VR_STATUS = HEADER_ID_START + 2197;
    public static final int PEIKM_SUBSCRIBE_VR_SHORT_PRESS_NOT_DUV_ARGOX_RENEGADE = HEADER_ID_START + 2198;
    public static final int PS_NO_VR_SUBCRIBE_FOR_WL = HEADER_ID_START + 2199;

    public static final int PS_IPCPSM_IS_REPEATED_CALL_STATUS = HEADER_ID_START + 2200;
    public static final int PS_IPCPSM_REPEATED_CALL_STATUS_NOTIFICATION = HEADER_ID_START + 2201;

    public static final int PS_PAM_SET_MIC_MUTE_STATUS = HEADER_ID_START + 2202;

    public static final int PS_PAM_SETMICMUTESTATUS_MIC_STATUS = HEADER_ID_START + 2203;

    public static final int PS_PAM_SET_MIC_MUTE_PSM_NULL = HEADER_ID_START + 2204;


    public static final int PS_PSM_ON_HANGUP_HARD_KEY_SEND_BROADCAST_TO_TOMTOM
            = HEADER_ID_START + 2205;

    public static final int PSM_SET_CALL_STATUS_TO_EIKM_DIAL_VR_STATUS
            = HEADER_ID_START + 2206;

    public static final int PS_NOTIFY_VR_DIAL_CALL_AVAILABLE
            = HEADER_ID_START + 2207;

    public static final int PS_NOTIFY_VR_UNSUBSCRIBE_ANS_KEY_RENEGADE
            = HEADER_ID_START + 2208;
    public static final int CHK_UNSUB_VR_STATUS = HEADER_ID_START + 2209;
    public static final int PS_NV_UNSUBSCRIBE_ANS_KEY_DUV = HEADER_ID_START + 2210;

    public static final int PS_IPC_MANAGER_CONNECTION_STATE_LAST_NOTIFIED_DEVICE_ID = HEADER_ID_START + 2211;
    public static final int PS_CSM_CONNECTED_DEVICE_ID = HEADER_ID_START + 2212;
    public static final int PS_PSM_CONNECTED_DEVICE_ID = HEADER_ID_START + 2213;
    public static final int PS_VEHICLE_INITIAL_MODEL = HEADER_ID_START + 2214;
    public static final int PS_PROXY_ERR = HEADER_ID_START + 2215;
    public static final int PS_VEHICLE_MODEL_YEAR = HEADER_ID_START + 2216;
    public static final int PS_VEHICLE_VEHICLE_CONFIG_MNGR_NULL = HEADER_ID_START + 2217;
    public static final int PS_VEHICLE_FINAL_MODEL = HEADER_ID_START + 2218;

    public static final int PS_PSM_ON_VR_HARD_KEY_PRESS_EVENT_IGNORED = HEADER_ID_START + 2219;

    public static final int PS_PSM_ON_VR_HARD_KEY_PRESS_CALLCOUNT = HEADER_ID_START + 2220;

    public static final int PHONE_SERVICE_AMM_APP_AUDIO_SOURCE_ID_AUDIO_STATE = HEADER_ID_START + 2221;
    public static final int PS_PAM_AUDIO_MANAGER_STATE_PLAY = HEADER_ID_START + 2222;

    public static final int PS_PAM_AUDIO_MANAGER_STATE_STOP = HEADER_ID_START + 2223;
    public static final int PS_PAM_AUDIO_MANAGER_SOURCE_NOT_SET = HEADER_ID_START + 2224;

    public static final int PS_PAM_AUDIO_MANAGER_AUDIO_STATE_INFO_NULL = HEADER_ID_START + 2225;
    public static final int PSM_USER_CONNECTED_DEVICES_PARAM = HEADER_ID_START + 2226;
    public static final int PS_CONFIG_CHANGE_TRIGGERED = HEADER_ID_START + 2227;
    public static final int PS_CSM_NOTIFY_IPC_CON_STATUS_HANDLER_DISCONNECTED = HEADER_ID_START + 2228;
    public static final int PS_IPC_PSM_PHONE_STATUS_FOR_TIPO_CONDITION_FAILED = HEADER_ID_START + 2229;
    public static final int PS_IPC_PSM_NOTIFY_DEVICE_DETAILS_CHANGE = HEADER_ID_START + 2230;
    public static final int CSM_UPDATE_MIC_MUTE_ONCONNECT_AUDIO_STATE = HEADER_ID_START + 2231;
    public static final int CSM_PASPM_SET_MUTE_STATUS_FALSE = HEADER_ID_START + 2232;

    public static final int PS_NOT_REQUEST_REGISTER_HARD_KEY_DUV_VR_SUBSCRIBE = HEADER_ID_START + 2233;
    public static final int PS_VEHICLE_IS_DUV_RENEGADE_COMPASS_TORO_ARGOX = HEADER_ID_START + 2234;

    public static final int PS_RCM_ON_RECENT_LIST_CHANGED = HEADER_ID_START + 2235;
    public static final int PS_RCM_CONSTRUCTOR = HEADER_ID_START + 2236;
    public static final int PS_CALL_DATA_NAME_AND_NUM = HEADER_ID_START + 2237;
    public static final int TELECOM_CALL_ID = HEADER_ID_START + 2238;

    public static final int PS_PSM_SET_USER_CONNECTED_DEVICE_ID = HEADER_ID_START + 2239;
    public static final int PSM_SET_PAIRED_DEVICEID = HEADER_ID_START + 2240;
    public static final int PHONE_SERVICE_M_AUTOCONNECTED_DEVICE_REMOVED = HEADER_ID_START + 2241;
    public static final int CSM_PAIRING_TIMEOUT_PAIRED_DEVICEID = HEADER_ID_START + 2242;
    public static final int CSM_SETPAIRINGSTATUS_PAIRED_DEVICEID = HEADER_ID_START + 2243;
    public static final int CSM_SUCCESS_SETPAIRED_DEVICEID = HEADER_ID_START + 2244;
    public static final int PSM_PAIRING_STATUS = HEADER_ID_START + 2245;
    public static final int CSM_CLEARED_PAIRED_DEVICEID = HEADER_ID_START + 2246;
    public static final int CSM_ISCHECK_AUTOCONNECT_PAIRED_DEVICEID = HEADER_ID_START + 2247;
    public static final int CSM_SETPAIRINGSTATUS_STATUS = HEADER_ID_START + 2248;
    public static final int PSM_USERCONNECTED_DEVICE_NULL = HEADER_ID_START + 2249;

    //Gen3 Log Ids
    public static final int PHONE_SERVICE_GET_LAST_INTERRUPT_SOURCEID = GEN3_HEADER_ID_START + 1;
    public static final int PHONE_SERVICE_SET_LAST_INTERRUPT_SOURCEID = GEN3_HEADER_ID_START + 2;
    public static final int CSM_LATEST_AND_LAST_INTERRUPTED_SOURCE_ID = GEN3_HEADER_ID_START + 3;
    public static final int CSM_ASC_DISCONNECT_WITH_LATEST_SOURCE_ID = GEN3_HEADER_ID_START + 4;
    public static final int CSM_ASC_DISCONNECT_WITH_STOP_INTERRUPT_CALL = GEN3_HEADER_ID_START + 5;
    public static final int CSM_ASC_CONNECT_WHEN_LAST_AND_LATEST_ARE_INVALID =
            GEN3_HEADER_ID_START + 6;
    public static final int CSM_ASC_PHONE_AUDIO_MANAGER_NULL = GEN3_HEADER_ID_START + 7;
    public static final int CSM_ASC_AUDIOMANAGEMENT_INVALID_CASE = GEN3_HEADER_ID_START + 8;
    public static final int CSM_ASC_AUDIOCONNECTED_BUT_INVALID_CASE = GEN3_HEADER_ID_START + 9;
    public static final int CSM_ASC_AUDIO_DISCONNECTED_BUT_INVALID_CASE = GEN3_HEADER_ID_START + 10;
    public static final int CSM_SAF_AUDIO_STATE_RECEIVED = GEN3_HEADER_ID_START + 11;
    public static final int CSM_ASC_CALL_INCOMING_CALL_AVILABLE = GEN3_HEADER_ID_START + 12;
    public static final int PS_PAM_ABANDON_AUDIO_OCT_AMM_APP_LAST_SOURCE_ID_REQUEST_ID =
            GEN3_HEADER_ID_START + 13;
    public static final int PS_PAM_ABANDON_AROCT_AMM_APP_START_CALL_LAST_INTERRUPTED_SOURCE_ID =
            GEN3_HEADER_ID_START + 14;
    public static final int PS_PAM_ABANDON_AROCT_AMM_APP_END_CALL_LAST_INTERRUPTED_SOURCE_ID =
            GEN3_HEADER_ID_START + 15;
    public static final int PS_PAM_ABANDON_AROCT_AMM_APP_ILLEGAL_STATE_EXCEPTION =
            GEN3_HEADER_ID_START + 16;
    public static final int CSM_ASC_AUDIO_REQUEST_IS_INVALID = GEN3_HEADER_ID_START + 17;
    public static final int CSM_IS_AUDIO_REQUEST_FOR_VALID_DEVICE = GEN3_HEADER_ID_START + 18;
    public static final int CSM_IS_AUDIO_REQUEST_FOR_INVALID_DEVICE = GEN3_HEADER_ID_START + 19;
    public static final int CSM_AAR_PHONE_AUDIO_MANAGER_NULL = GEN3_HEADER_ID_START + 20;
    public static final int CSM_CICA_CALLLIST_NULL  = GEN3_HEADER_ID_START + 21;
    public static final int CSM_IACFVD_CALLLIST_NULL = GEN3_HEADER_ID_START + 22;

    public static final int PS_PSM_NOTIFY_PHONE_INFORMATION_CLUSTER_PROXY = GEN3_HEADER_ID_START + 23;
    public static final int PS_FSS_PROXY_PHONE_INFORMATION_ON_CLUSTER_RETURNED_VALUE = GEN3_HEADER_ID_START + 24;
    public static final int PS_FSS_GET_PROXY_PHONE_INFORMATION_ON_CLUSTER_REMOTE_EXCEPTION = GEN3_HEADER_ID_START + 25;
    public static final int PS_FSS_GET_PROXY_PHONE_INFORMATION_ON_CLUSTER_SERVICE_IS_NULL = GEN3_HEADER_ID_START + 26;
    public static final int PS_FSS_PROXY_PHONE_INFORMATION_ON_CLUSTER_SERVICE = GEN3_HEADER_ID_START + 27;
    public static final int PHONE_SERVICE_GET_PROXY_PHONE_INFORMATION_FSS_BOND_STATUS = GEN3_HEADER_ID_START + 28;
    public static final int PS_IPC_PSM_IS_PHONE_SUPPORT_IN_CLUSTER = GEN3_HEADER_ID_START + 29;


    public static final int PS_PAM_ON_VR_STATUS_CHANGED_ACTION_REMOTE_EXCEPTION = GEN3_HEADER_ID_START
            + 30;
    public static final int CSM_MANAGE_VR_CONNECTION_CALL_AVAILABLE_COUNT = GEN3_HEADER_ID_START
            + 31;
    public static final int PS_PAM_CHECK_VR_MVRSTATUS = GEN3_HEADER_ID_START
            + 32;
    public static final int PS_PAM_CHECK_VR_MLASTREQUESTID = GEN3_HEADER_ID_START
            + 33;
    public static final int PS_PAM_STOP_VOICERECOGNITION = GEN3_HEADER_ID_START
            + 34;
    public static final int PHONE_SERVICE_CSM_CAR_LIFE_ACTIVE = GEN3_HEADER_ID_START
            + 35;
    public static final int PS_PSM_CAR_LIFE_PROJECTION_ACTIVE = GEN3_HEADER_ID_START
            + 36;
    public static final int PHONE_SERVICE_MANAGER_IS_PROJECTION_SCREEN_SHOWING = GEN3_HEADER_ID_START
            + 37;
    public static final int PS_PSM_SSIM_INIT_PHONE_POPUP_IN_CLUSTER = GEN3_HEADER_ID_START + 38;
    public static final int PS_PSM_SSIM_NOTIFY_STATUS = GEN3_HEADER_ID_START + 39;
    public static final int PS_PSM_SSIM_GET_STATUS_PROPERTY_NAME = GEN3_HEADER_ID_START + 40;
    public static final int PS_PSM_SSIM_GET_STATUS_PROPERTY_VALUE = GEN3_HEADER_ID_START + 41;
    public static final int PS_PSM_SSIM_SUBSCRIBE_SYSTEM_SETTINGS_LISTENER = GEN3_HEADER_ID_START + 42;
    public static final int PS_PSM_SSIM_SUBSCRIBE_SYSTEM_SETTINGS_LISTENER_EXCEPTION = GEN3_HEADER_ID_START
            + 43;
    public static final int PS_PSM_SSIM_BIND_SYSTEM_SETTINGS_SERVICE_SUCCESS = GEN3_HEADER_ID_START + 44;
    public static final int PS_PSM_SSIM_BIND_SYSTEM_SETTINGS_SERVICE_FAILURE = GEN3_HEADER_ID_START + 45;

    public static final int PS_PSM_PHONE_POPUP_DISPLAY_IN_CLUSTER = GEN3_HEADER_ID_START + 46;
    public static final int PS_IPC_PSM_PHONE_POPUP_DISPLAY_IN_CLUSTER = GEN3_HEADER_ID_START + 47;
    public static final int PS_NOTIFY_IPC_PHONE_POPUP_IN_CLUSTER_HANDLER_NOTIFY_TYPE = GEN3_HEADER_ID_START + 48;
    public static final int PS_IPC_PHONE_POPUP_IN_CLUSTER_HANDLER_NOTIFY_TYPE_HASHMAP_NULL = GEN3_HEADER_ID_START
            + 49;

    public static final int PS_IPC_PSM_NOTIFY_IPC_PHONE_POPUP_DISPLAY_IN_CLUSTER = GEN3_HEADER_ID_START + 51;
    public static final int PS_IPC_PSM_NOTIFY_PHONE_POPUP_DISPLAY_IN_CLUSTER_IPC_MANAGER_NULL = GEN3_HEADER_ID_START
            + 52;
    public static final int PS_SYS_SRV_POPUP_CLUSTER_ENABLED_STATUS_PREVIOUS = GEN3_HEADER_ID_START
            + 53;
    public static final int PS_PSM_CLUSTER_SETTING_NO_VEHICLE_SUPPORT = GEN3_HEADER_ID_START
            + 54;
    public static final int PS_SYS_SRV_POPUP_CLUSTER_ENABLED_FIRST_TIME = GEN3_HEADER_ID_START
            + 55;

    public static final int PS_CSM_IS_ICA_IN_TWO_PHONE_CALL_DATA = GEN3_HEADER_ID_START + 56;
    public static final int PS_IS_INCOMING_CALL_AVAILABLE_ON_BOTH_PHONES = GEN3_HEADER_ID_START + 57;
    public static final int PS_IS_INCOMING_CALL_AVAILABLE_ENTRY = GEN3_HEADER_ID_START + 58;

    public static final int PS_CSM_GET_CALL_LIST_FROM_HMI_DEVICE_NOT_ENABLED
            = GEN3_HEADER_ID_START + 59;
    public static final int PS_CSM_IS_VALID_CALLCOUNT_GREATER_THAN_TWO
            = GEN3_HEADER_ID_START + 60;
    public static final int PS_CSM_CALL_LIST_IS_NULL
            = GEN3_HEADER_ID_START + 61;
    public static final int PS_CSM_CALL_LIST_IS_VALID
            = GEN3_HEADER_ID_START + 62;
    public static final int PS_CSM_INCOMING_CALL_COUNT
            = GEN3_HEADER_ID_START + 63;
    public static final int PS_CSM_CALL_STATE_TERMINATED
            = GEN3_HEADER_ID_START + 64;
    public static final int PS_CSM_IS_INCOMING_CALL_ON_BOTH_PHONES_CALL_DATA_NULL
            = GEN3_HEADER_ID_START + 65;

    public static final int PS_CSM_SWITCH_AUDIO_FOR_MULTICALL = GEN3_HEADER_ID_START + 66;
    public static final int PS_CSM_SWITCH_AUDIO_FOR_INCOMINGCALL = GEN3_HEADER_ID_START + 67;

    public static final int PS_CSM_MA_SWITCH_AUDIO_INCOMINGCALL_HU_TEL
            = GEN3_HEADER_ID_START + 68;
    public static final int PS_CSM_MA_SWITCH_AUDIO_NOT_INCOMINGCALL_HU_TEL
            = GEN3_HEADER_ID_START + 69;
    public static final int PS_CSM_SABAC_LATEST_AND_LAST_INTERRUPTED_SOURCE_ID
            = GEN3_HEADER_ID_START + 70;
    public static final int PS_CSM_SABAC_AUDIO_STATE_IS_NOT_EXPECTED
            = GEN3_HEADER_ID_START + 71;
    public static final int PS_CSM_SABAC_LATEST_AND_LAST_INTERRUPTED_SOURCE_ID_NOT_EXPECTED
            = GEN3_HEADER_ID_START + 72;
    public static final int MEDIAPLAYER_CREATE_STATUS = GEN3_HEADER_ID_START + 73;
    public static final int SETUP_RINGTONE_MEDIAPLAYERCREATESTATUS = GEN3_HEADER_ID_START + 74;
    public static final int START_RINGTONEPLAY_MEDIAPLAYERCREATESTATUS = GEN3_HEADER_ID_START + 75;
    public static final int PSM_NOTIFY_LAST_ACTIVE_PACKAGE_NAME =
            GEN3_HEADER_ID_START + 76;
    public static final int ALREADY_PHONE_ACTIVITY_LAUNCHED =
            GEN3_HEADER_ID_START + 77;

    public static final int PSM_PACKAGE_NAME_NULL =
            GEN3_HEADER_ID_START + 79;
    public static final int PS_PSM_SPHS_CONTEXT_NULL =
            GEN3_HEADER_ID_START + 80;
    public static final int PS_CSM_THREEWAY_CALL_STATUS = GEN3_HEADER_ID_START
            + 81;

    public static final int PS_IPC_PSM_NOTIFY_IPC_CALL_STATE_WL_MX_CARLINE_PHONEDATA1
            = GEN3_HEADER_ID_START + 82;
    public static final int PS_IPC_PSM_NOTIFY_IPC_CALL_STATE_WL_MX_CARLINE_PHONEDATA2
            = GEN3_HEADER_ID_START + 83;
    public static final int PS_IPC_PSM_NOTIFY_IPC_CALL_STATE_WL_MX_CARLINE_PHONEDATA3
            = GEN3_HEADER_ID_START + 84;

    public static final int PS_PHN_CNCTD_NO_CALLS_NO_VR_SWTCH_PHN_SCRN
            = GEN3_HEADER_ID_START + 85;
    public static final int PHONE_SERVICE_PHONE_POWER_MANAGER_IS_NULL
            = GEN3_HEADER_ID_START + 86;
    public static final int PHONE_SERVICE_VEHICLE_POWER_SERVICE_MANAGER_IS_NULL
            = GEN3_HEADER_ID_START + 87;
    public static final int PHONE_SERVICE_STOP_PROCESSING_COMPLETE_CALLED
            = GEN3_HEADER_ID_START + 88;
    public static final int PS_PSM_DIAL_FROM_RECENT_DEVICE_ID
            = GEN3_HEADER_ID_START + 89;
    public static final int PS_PSM_DIAL_FROM_FAVORITE_DEVICE_ID
            = GEN3_HEADER_ID_START + 90;
    public static final int PS_PSM_BROWSING_STATUS_REMOTE_EXCEPTION =
            GEN3_HEADER_ID_START + 91;

    public static final int PS_CSM_CHECK_SCO_FOR_RING_LASTINTERRUPTED_SOURCEID
            = GEN3_HEADER_ID_START + 92;

    public static final int PS_CSM_CHECK_SCO_FOR_RING_LASTINTERRUPT_ID_AVAILABLE
            = GEN3_HEADER_ID_START + 93;

    public static final int PS_PEIKM_SUBSCRIBE_BACK_HARD_KEY
            = GEN3_HEADER_ID_START + 94;
    public static final int PS_PEIKM_SUBSCRIBE_BACK_HARDKEY_INSTANCE_NULL
            = GEN3_HEADER_ID_START + 95;
    public static final int PS_PEIKM_UNSUBSCRIBE_BACK_HARD_KEY
            = GEN3_HEADER_ID_START + 96;
    public static final int PS_PEIKM_UNSUBSCRIBE_BACK_HARDKEY_INSTANCE_NULL
            = GEN3_HEADER_ID_START + 97;
    public static final int PS_PH_EXT_IP_KM_SUB_BACK_HARD_KEY
            = GEN3_HEADER_ID_START + 98;
    public static final int PS_PH_EXT_IP_KM_UNSUB_BACK_HARD_KEY
            = GEN3_HEADER_ID_START + 99;
    public static final int PS_PSM_SUBSCRIBE_BACK_BUTTON
            = GEN3_HEADER_ID_START + 100;
    public static final int PS_PSM_UNSUBSCRIBE_BACK_BUTTON
            = GEN3_HEADER_ID_START + 101;
    public static final int PS_PSM_SEND_BROADCAST_ON_BACK_HARD_KEY_PRESS
            = GEN3_HEADER_ID_START + 102;
    public static final int PS_PSM_ON_BACK_HARD_KEY_PRESS
            = GEN3_HEADER_ID_START + 103;

    public static final int UNSUBSCRIBE_GET_PHONE_PRIORITY
            = GEN3_HEADER_ID_START + 104;
    public static final int UNSUBSCRIBE_PHONE_NOT_HDCC_DS
            = GEN3_HEADER_ID_START + 105;
    public static final int PS_PH_EXT_PHONE_UNSUB_CALLED
            = GEN3_HEADER_ID_START + 106;
    public static final int PS_PH_EXT_PHONE_SUB_HDCC_DS_ELSE
            = GEN3_HEADER_ID_START + 107;
    public static final int PS_PSM_ON_HARDKEY_CALL_DATA
            = GEN3_HEADER_ID_START + 108;
    public static final int PS_PSM_ON_HARDKEY_INCOMING_CALL_DATA
            = GEN3_HEADER_ID_START + 109;
    public static final int PS_PSM_ON_HARDKEY_DIALING_CALL_DATA
            = GEN3_HEADER_ID_START + 110;
    public static final int PS_PSM_ON_HARDKEY_SWAP_CALL_DATA
            = GEN3_HEADER_ID_START + 111;
    public static final int PS_PSM_ON_ACTIVE_DEV_ID_NULL
            = GEN3_HEADER_ID_START + 112;
    public static final int PS_PSM_ON_PHONE_KEY_PRESS_DS_EXCEPTION
            = GEN3_HEADER_ID_START + 113;

    public static final int PS_CSM_ACCEPT_INCOMIN_CALL_BROADCAST
            = GEN3_HEADER_ID_START + 114;
    public static final int PS_PSM_ON_PHONE_HARD_KEY_CALL_STATE_MANAGER_NULL
            = GEN3_HEADER_ID_START + 115;
    public static final int PS_PSM_ON_SENDBROADCAST_CSM_NULL
            = GEN3_HEADER_ID_START + 116;
    public static final int CSM_SETAUDIOSTATE_FROMAUDIOMAP_CALLNOT_ACTIVE
            = GEN3_HEADER_ID_START + 117;
    public static final int CSM_SETAUDIOSTATE_FROMAUDIOMAP_AUDIOSTATE
            = GEN3_HEADER_ID_START + 118;

    public static final int PS_CSM_MANAGE_CALL_AUDIO_AUDIOSTATE_FROM_MAP
            = GEN3_HEADER_ID_START + 119;

    public static final int PS_CSM_MCA_AUDIOSTATE_FROM_SERVICE
            = GEN3_HEADER_ID_START + 120;

    public static final int CSM_SETAUDIOSTATE_FROMAUDIOMAP_DEVICEID
            = GEN3_HEADER_ID_START + 121;

    public static final int PHONE_SERVICE_SWITCH_AUDIO_FOCUS_SOURCEID_NOT_FOR_ACTIVE
            = GEN3_HEADER_ID_START + 122;

    public static final int PS_CSM_MANAGE_CALL_AUDIO_DEVICEID
            = GEN3_HEADER_ID_START + 123;

    public static final int PS_PSM_OVRSC_ACTION_INVALID_ACTION
            = GEN3_HEADER_ID_START + 124;

    public static final int PS_PSM_OVRSC_ACTION_INVALID
            = GEN3_HEADER_ID_START + 125;
    public static final int PS_PSM_NOTIFY_CONTACTS_SAVED_TO_DB_DEVICE_ID
            = GEN3_HEADER_ID_START + 126;
    public static final int PSM_ANSWER_KEY_DEVICE_SERV_NULL
            =  GEN3_HEADER_ID_START + 127;
    public static final int PS_CSM_ACTION_PERFORMED
            = GEN3_HEADER_ID_START + 128;
    public static final int PHONE_SERVICE_CONNECTED_LIST_NULL
            = GEN3_HEADER_ID_START + 129;
    public static final int PS_CSM_HANDLE_PICK_ACTION_ENTERED
            = GEN3_HEADER_ID_START + 130;
    public static final int PSM_CSM_INCOMING_CALL_ON_SECOND_PHN_STATUS
            = GEN3_HEADER_ID_START + 131;
    public static final int PSM_CSM_CALLDATA_STATUS
            = GEN3_HEADER_ID_START + 132;
    public static final int PSM_CSM_CALLDATA_DETAILS
            = GEN3_HEADER_ID_START + 133;
    public static final int PSM_CSM_SET_PICK_ACTION_CALL_DATA
            = GEN3_HEADER_ID_START + 134;
    public static final int PSM_CSM_GET_PICK_ACTION_CALL_DATA
            = GEN3_HEADER_ID_START + 135;
    public static final int PS_PSM_SHOW_CALL_TAB_STATUS_SET
            = GEN3_HEADER_ID_START + 136;
    public static final int PS_PSM_HFP_CONNECTED_DEVICE_LIST_DEV_SERVICE_NULL
            = GEN3_HEADER_ID_START + 137;
    public static final int PHONE_SERVICE_PICK_UP_NO_ACTION_NEEDED
            = GEN3_HEADER_ID_START + 138;
    public static final int PS_CSM_VR_STATUS_PICK_UP
            = GEN3_HEADER_ID_START + 139;
    public static final int PS_CSM_PICK_UP_ENTERED_IN_MULTI_CALL_LOGIC
            = GEN3_HEADER_ID_START + 140;
    public static final int PS_CSM_PICK_UP_DEVOCE_ID_NULL
            = GEN3_HEADER_ID_START + 141;
    public static final int PS_CSM_PICKUP_MULTI_CALL_ACTIVE_HELD_CALL_ELSE
            = GEN3_HEADER_ID_START + 142;
    public static final int PS_CSM_PICKUP_NO_ACTION_DIALING
            = GEN3_HEADER_ID_START + 143;
    public static final int PS_PSM_DEV_SRV_HFP_CONN_LIST_REMOTE_EXCEPTON
            = GEN3_HEADER_ID_START + 144;
    public static final int PS_ISM_PHN_DPLY_PRJTN_ACTIVE = GEN3_HEADER_ID_START + 145;
    public static final int PS_PAM_MIC_MANAGER_EVENT_STATUS
            = GEN3_HEADER_ID_START + 146;
    public static final int PS_IPC_PSM_IPC_LISTENER_NOTIFY_STATUS
            = GEN3_HEADER_ID_START + 147;
    public static final int PS_IPC_PSM_IPC_LISTENER_NOTIFY_STATUS_WITH_RESULT
            = GEN3_HEADER_ID_START + 148;
    public static final int PS_IPC_PSM_NOTIFY_STATUS_WITH_RESULT_UNSUPPORTED_VEHICLE
            = GEN3_HEADER_ID_START + 149;
    public static final int PS_PSM_VR_CONNECTION_STATUS
            = GEN3_HEADER_ID_START + 150;
    public static final int PS_PSM_ACTIVE_CALL_STATUS
            = GEN3_HEADER_ID_START + 151;
    public static final int PS_PSM_SUBSCRIBE_MEDIA_SWC_KEY
            = GEN3_HEADER_ID_START + 152;
    public static final int PS_PSM_UNSUBSCRIBE_MEDIA_SWC_KEY
            = GEN3_HEADER_ID_START + 153;
    public static final int PS_BHS_VR_CONNECTION_STATUS
            = GEN3_HEADER_ID_START + 154;
    public static final int PS_BHS_ACTIVE_CALL_STATUS
            = GEN3_HEADER_ID_START + 155;
    public static final int PS_BHS_SUBSCRIBE_MEDIA_SWC_KEY
            = GEN3_HEADER_ID_START + 156;
    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_MIC_RELEASE
            = GEN3_HEADER_ID_START + 157;
    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_MIC_NOT_RELEASED
            = GEN3_HEADER_ID_START + 158;
    public static final int PS_PAM_ABANDON_AUDIO_REQUEST_AUDIO_MICMANGER_NULL
            = GEN3_HEADER_ID_START + 159;
    public static final int PHONE_SERVICE_PICK_UP_NO_ACTION_NEEDED_AA_ACTIVE
            = GEN3_HEADER_ID_START + 160;
    public static final int PS_CSM_NO_ACTION_PERFORMED_AA_ACTIVE
            = GEN3_HEADER_ID_START + 161;
    public static final int PS_FSS_GET_TBM_PRESENCE_REMOTE_EXCEPTION
            = GEN3_HEADER_ID_START + 162;
    public static final int PS_FSS_PROXY_TBM_PRESENCE_RETURNED_VALUE
            = GEN3_HEADER_ID_START + 163;
    public static final int PS_FSS_GET_PROXY_TBM_PRESENCE_SERVICE_IS_NULL
            = GEN3_HEADER_ID_START + 164;
    public static final int PS_FSS_GET_PROXY_TBM_PRESENCE_SERVICE
            = GEN3_HEADER_ID_START + 165;
    public static final int PS_PSM_GET_TBM_STATUS_PHONE_FSS_MANAGER_NULL
            = GEN3_HEADER_ID_START + 166;
    public static final int PS_FSS_GET_PROXY_COUNTRY_CODE_SERVICE_IS_NULL
            = GEN3_HEADER_ID_START + 167;
    public static final int PS_FSS_PROXY_COUNTRY_CODE_RETURNED_VALUE
            = GEN3_HEADER_ID_START + 168;
    public static final int PS_FSS_GET_PROXY_COUNTRY_CODE_REMOTE_EXCEPTION
            = GEN3_HEADER_ID_START + 169;
    public static final int PS_FSS_GET_PROXY_COUNTRY_CODE_SERVICE
            = GEN3_HEADER_ID_START + 170;
    public static final int PSM_GCC_PHONE_FSS_MANAGER_INSTNC_NULL
            =  GEN3_HEADER_ID_START + 171;
    public static final int PSM_GCA_VHCL_CNFG_MNGR_GET_INSTNC_NULL
            =  GEN3_HEADER_ID_START + 172;
    public static final int PSM_GCA_CAN_ARCHITECTURE_VALUE
            =  GEN3_HEADER_ID_START + 173;
    public static final int PSM_GCA_CAN_ARCHITECTURE_STATUS
            =  GEN3_HEADER_ID_START + 174;
    public static final int PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_PROVIDER_CONTACT_COUNT
            = GEN3_HEADER_ID_START + 175;
    public static final int PHONE_SERVICE_CALL_LIST_SIZE_FROM_MAP
            = GEN3_HEADER_ID_START + 176;
    public static final int PS_PSM_GET_CURRENT_CALL_LIST_IS_NULL_FROM_MAP
            = GEN3_HEADER_ID_START + 177;
    public static final int PS_PSM_DIAL_CONNECTED_DEVICES_LIST_SIZE_FROM_MAP
            = GEN3_HEADER_ID_START + 178;
    public static final int PHONE_SERVICE_DEVICE_LIST_SIZE_FROM_MAP
            = GEN3_HEADER_ID_START + 179;
    public static final int PS_IPC_PSM_CALL_NOTIFIED_DEVICE_ID
            = GEN3_HEADER_ID_START + 180;

    public static final int PS_PSM_VR_HANDLE_NO_PHONE_CASE_ENTERED
            = GEN3_HEADER_ID_START + 181;
    public static final int PS_PSM_PICKUP_HANDLE_NO_PHONE_CASE_ENTERED
            = GEN3_HEADER_ID_START + 182;
    public static final int PS_PSM_DRIVER_DISTRACTION_NO_PHONE_CASE_ENTERED
            = GEN3_HEADER_ID_START + 183;
    public static final int PSM_HFP_SUPPORTED_DEVICE_AVAILABLE_FLAG
            = GEN3_HEADER_ID_START + 184;
    public static final int PS_PSM_AA_CARLIFE_ACTIVE_STATUS
            = GEN3_HEADER_ID_START + 185;
    public static final int PS_PSM_ENTERED_STEERING_WHEEL_CLICK
            = GEN3_HEADER_ID_START + 186;
    public static final int PS_CSM_HANDLE_PICKUP_NO_BTSA_CONNECTED
            = GEN3_HEADER_ID_START + 187;
    public static final int PS_CSM_HANDLE_PICKUP_BTSA_CONNECTED
            = GEN3_HEADER_ID_START + 188;
    public static final int PS_CSM_HANDLE_PICKUP_NO_CALLS_AVAILABLE_CASES
            = GEN3_HEADER_ID_START + 189;

    public static final int PS_PSM_ON_TUNE_KNOB_SCROLL_INCOMMING_CALL_ACTIVE
            = GEN3_HEADER_ID_START + 191;
    public static final int PS_PSM_ON_TUNE_KNOB_BROWSE_ENTER_INCOMMING_CALL_ACTIVE
            = GEN3_HEADER_ID_START + 192;
    public static final int PS_PSM_ON_TUNE_KNOB_SCROLL_CALL_STATE_MANAGER_NULL
            = GEN3_HEADER_ID_START + 193;
    public static final int PS_PSM_ON_TUNE_KNOB_BROWSE_ENTER_CALL_STATE_MANAGER_NULL
            = GEN3_HEADER_ID_START + 194;

    public static final int PS_CSM_MANAGE_CALL_AUDIO_INCOMING_CALL_AVAILABLE_ELSE
            = GEN3_HEADER_ID_START + 195;
    public static final int PS_CSM_MANAGE_CALL_AUDIO_SWITCH_AUDIO_ON_CONNECTION_ENTRY
            = GEN3_HEADER_ID_START + 196;
    public static final int PS_CSM_MANAGE_CALL_AUDIO_VALID_CALL_AUDIO_CONNECTED_ENTRY
            = GEN3_HEADER_ID_START + 197;
    public static final int PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_DATA
            = GEN3_HEADER_ID_START + 198;
    public static final int PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_DATA_NULL
            = GEN3_HEADER_ID_START + 199;
    public static final int PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_ENTRY_DATA
            = GEN3_HEADER_ID_START + 200;
    public static final int PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_ENTRY_LIST_NULL
            = GEN3_HEADER_ID_START + 201;
    public static final int PS_CONTACT_MGR_UPDATE_FAVORITE_CONTACT_ENTRY_NULL
            = GEN3_HEADER_ID_START + 202;
    public static final int PS_CSM_SKIP_CALL_DATA_ACCEPT_CALLDATA_PRESENT
            = GEN3_HEADER_ID_START + 203;
    public static final int DIALER_CHECK_INTENT
            = GEN3_HEADER_ID_START + 204;
    public static final int PS_CM_LIST_FRM_PRVDR_LIST_NULL
            = GEN3_HEADER_ID_START + 205;
    public static final int PS_CM_CONTACTS_ID_TO_DELETE_LIST_NULL
            = GEN3_HEADER_ID_START + 206;
    public static final int PHONE_SERVICE_CALL_DATA_NOT_IN_PU0047_POPUP
            = GEN3_HEADER_ID_START + 207;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_ITEM_POSITION
            = GEN3_HEADER_ID_START + 208;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_ITEM_COURSOR_NULL
            = GEN3_HEADER_ID_START + 209;
    public static final int PHONE_SERVICE_CONTACT_DB_HELPER_RM_FAV_ITEM_SQLITE_EXCEPTION
            = GEN3_HEADER_ID_START + 210;
    public static final int PS_RCM_GET_RECENT_DWNLD_STATUS
            = GEN3_HEADER_ID_START + 211;
    public static final int PS_PSM_VEHICLE_MODEL
            = GEN3_HEADER_ID_START + 212;
    public static final int PHONE_SERVICE_LAST_INCOMING_CALL_D_IS_RESET
            = GEN3_HEADER_ID_START + 213;
    public static final int PHONE_SERVICE_CSM_SEND_INCOMING_BROADCAST
            = GEN3_HEADER_ID_START + 214;
    public static final int PS_CSM_UPDATE_INCOMING_CALL
            = GEN3_HEADER_ID_START + 215;
    public static final int PS_CSM_UPDATE_INCOMING_CALL_NOT_IN_LIST
            = GEN3_HEADER_ID_START + 216;
    public static final int PS_CSM_UPDATE_INCOMING_CALL_SET_SIZE
            = GEN3_HEADER_ID_START + 217;
    public static final int PS_CSM_UPDATE_INCOMING_CALL_CALLDATALIST_NULL
            = GEN3_HEADER_ID_START + 218;
    public static final int PS_CSM_UPDATE_INCOMING_CALL_NOT_IN_ANY_LIST
            = GEN3_HEADER_ID_START + 219;
    public static final int BHM_DEVICE_ID_NULL
            = GEN3_HEADER_ID_START + 220;
    public static final int PHONE_SERVICE_DEVICE_NULL
            = GEN3_HEADER_ID_START + 221;
    public static final int PS_CSM_CCM_CONF_CALL_DATA_LIST_NULL
            = GEN3_HEADER_ID_START + 222;
    public static final int PS_IBSM_MEDIA_PLAYER_NULL
            = GEN3_HEADER_ID_START + 223;
    public static final int PSM_BROADCAST_VR_STATUS_CALL_IS_NULL
            = GEN3_HEADER_ID_START + 224;
    public static final int CDH_IS_TABLE_EXISTS
            = GEN3_HEADER_ID_START + 225;
    public static final int PS_CALL_VR_STATUS = GEN3_HEADER_ID_START + 226;
    public static final int PS_TUNE_SCROLL_NOT_UNSUBSCRIBED = GEN3_HEADER_ID_START + 227;
    public static final int PS_TUNE_SCROLL_SET_PRIORITY = GEN3_HEADER_ID_START + 228;
    public static final int PS_TUNE_SCROLL_GET_PRIORITY = GEN3_HEADER_ID_START + 229;
    public static final int PS_TUNE_SCROLL_CALL_OR_VR_ACTIVE = GEN3_HEADER_ID_START + 230;

    //Gen4 Log Ids
    public static final int PS_CSM_DT_HDCC_VARIANT
            = GEN4_HEADER_ID_START + 1;
    public static final int PS_CSM_DT_HDCC_TRUE
            = GEN4_HEADER_ID_START + 2;
    public static final int PS_CSM_PICK_UP_KEY_NO_ACTION
            = GEN4_HEADER_ID_START + 3;
    public static final int PS_CSM_IS_DT_HDCC
            = GEN4_HEADER_ID_START + 4;
    public static final int PS_CSM_DT_HDCC_VARIANT_NO_ACTION
            = GEN4_HEADER_ID_START + 5;
    public static final int PHONE_SERVICE_MANAGE_INBAND_SUPPORT
            = GEN4_HEADER_ID_START + 6;
    public static final int PHONE_SERVICE_UTILITIES_SET_UNIQUE_SWC
            = GEN4_HEADER_ID_START + 7;
    public static final int PS_FSS_UNIQUE_SWC_RETURNED_VALUE
            = GEN4_HEADER_ID_START + 8;
    public static final int PS_FEATURE_SET_SERV_GET_UNIQUE_SWC_REMOTE_EXCEPTION
            = GEN4_HEADER_ID_START + 9;
    public static final int PS_FSS_GET_UNIQUE_SWC_VALUE
            = GEN4_HEADER_ID_START + 10;
    public static final int PSU_UNIQUE_CORE_VALUE
            = GEN4_HEADER_ID_START + 11;
    public static final int PS_FSS_GET_UNIQUE_SWC_NULL
            = GEN4_HEADER_ID_START + 12;
    public static final int PAM_CFRSAF_CALL_LIST_NULL_OR_EMPTY
            = GEN4_HEADER_ID_START + 13;
    public static final int PAM_CFRSAF_PSM_NULL
            = GEN4_HEADER_ID_START + 14;
    public static final int CSM_MANAGE_SCO_VALIDCALL_AND_AUDIO_IN_HU
            = GEN4_HEADER_ID_START + 15;
    public static final int CSM_MANAGE_SCO_VALIDCALL_REQUEST_ABANDON
            = GEN4_HEADER_ID_START + 16;

    public static final int PS_PAM_STOP_REQUESTED_ID
            = GEN4_HEADER_ID_START + 17;
    public static final int PS_PAM_RAAR_INVALID_STOP_REQUESTED_ID
            = GEN4_HEADER_ID_START + 18;
    public static final int PHONE_SERVICE_PU0047_CLOSE_POPUP_BROADCAST_SENT
            = GEN4_HEADER_ID_START + 19;
    public static final int PS_IBSM_ONPREPARED_RINGTONE_PLAY_STATUS = GEN4_HEADER_ID_START + 20;
    public static final int SETUP_RINGTONE_EXCEPTION = GEN4_HEADER_ID_START + 21;
    public static final int START_RINGTONE_PLAY_EXCEPTION = GEN4_HEADER_ID_START + 22;
    public static final int STOP_RINGTONE_PLAY_EXCEPTION = GEN4_HEADER_ID_START + 23;
    public static final int PS_IBSM_ONERROR_EXTRA = GEN4_HEADER_ID_START + 24;
    public static final int PS_IBSM_ONERROR_ERROR_TYPE = GEN4_HEADER_ID_START + 25;
    public static final int CSM_MISSEDCALL_TELECOM_ID_CALL_STATE
            = GEN4_HEADER_ID_START + 26;
    public static final int CSM_MISSEDCALL_DATA_MAP
            = GEN4_HEADER_ID_START + 27;
    public static final int CSM_DIAL_ENTRY_DEVICE_ADDRESS  = GEN4_HEADER_ID_START + 28;
    public static final int CSM_DIAL_PHONEACCOUNT_NULL = GEN4_HEADER_ID_START + 29;
    public static final int CSM_DIAL_PHONEACCOUNT_NOT_NULL = GEN4_HEADER_ID_START + 30;
    public static final int PHONE_SERVICE_ACCEPTED_CALL_DATA_NULL
            = GEN4_HEADER_ID_START + 31;
    public static final int PS_PSM_NOTIFY_PHONE_CALL_STATUS
            = GEN4_HEADER_ID_START + 32;
    public static final int PS_PSM_CARPLAY_CONNECTED_STATUS
            = GEN4_HEADER_ID_START + 33;
    public static final int PS_PSM_CARPLAY_CONNECTED_DEVICE_ID
            = GEN4_HEADER_ID_START + 34;
    public static final int PHONE_SERVICE_CSM_CALL_STATUS_MAP
            = GEN4_HEADER_ID_START + 35;
    public static final int PHONE_SERVICE_CSM_CALL_STATUS_MAP_DEVICE_ID
            = GEN4_HEADER_ID_START + 36;
    public static final int PHONE_SERVICE_CSM_CONVERTED_CALL_STATUS_LIST
            = GEN4_HEADER_ID_START + 37;
    public static final int PHONE_SERVICE_CSM_CONVERTED_CALL_STATUS
            = GEN4_HEADER_ID_START + 38;
    public static final int PHONE_SERVICE_CSM_GET_CALL_STATUS
            = GEN4_HEADER_ID_START + 39;
    public static final int PS_PSM_REGISTER_CALL_STATUS_CALL_BACK
            = GEN4_HEADER_ID_START + 40;
    public static final int PS_PSM_UNREGISTER_CALL_STATUS_CALL_BACK
            = GEN4_HEADER_ID_START + 41;
    public static final int PS_PSM_REGISTER_ADAPTER_CALL_BACK_NULL
            = GEN4_HEADER_ID_START + 42;
    public static final int PS_PSM_UNREGISTER_ADAPTER_CALL_BACK_NULL
            = GEN4_HEADER_ID_START + 43;
    public static final int PS_PSM_NOTIFY_PHONE_CALL_STATUS_BROADCAST_COUNT
            = GEN4_HEADER_ID_START + 44;
    public static final int PS_PSM_NOTIFY_PHONE_CALL_STATUS_REMOTE_EXCEPTION
            = GEN4_HEADER_ID_START + 45;
    public static final int PS_PSM_GET_DEVICE_PHONE_CALL_STATUS
            = GEN4_HEADER_ID_START + 46;

    public static final int PS_CONTACT_MGR_NOTIFY_PB_TOTAL_COUNT = GEN4_HEADER_ID_START + 47;
    public static final int PS_CONTACT_MGR_NOTIFY_PB_DOWNLOADING_STATUS = GEN4_HEADER_ID_START + 48;
    public static final int PS_CONTACT_MGR_NOTIFY_PB_PH_DATA_CACHED_STATUS = GEN4_HEADER_ID_START + 49;
    public static final int PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_TOTAL_PB_COUNT
            = GEN4_HEADER_ID_START + 50;
    public static final int PS_CONTACT_MGR_SEND_PH_DATA_DWNLD_BROADCAST_DEVICE_NOT_IN_MAP
            = GEN4_HEADER_ID_START + 51;
    public static final int PS_CONTACT_MGR_NOTIFY_PB_PH_DEVICE_NOT_IN_MAP
            = GEN4_HEADER_ID_START + 52;
    public static final int PS_CONTACT_NOTIFY_DWNLD_STATUS_HMI_NOT_CONNECTED_HFP
            = GEN4_HEADER_ID_START + 53;
    public static final int PS_PB_CONTACT_DATA_SIZE_PATH_MAP_EMPTY
            = GEN4_HEADER_ID_START + 54;
    public static final int PS_PB_CONTACT_DATA_SIZE_PATH_MAP_TOTAL_CONTACT_COUNT
            = GEN4_HEADER_ID_START + 55;
    public static final int PS_PSC_NOTIFY_PB_SIZE_PATH
            = GEN4_HEADER_ID_START + 56;
    public static final int PS_CONTACT_MGR_NOTIFY_PB_PH_DATA_DB_NULL
            = GEN4_HEADER_ID_START + 57;

    public static final int PS_CONTACT_MGR_PBAP_PROF_STATUS_DEVICE_ID
            = GEN4_HEADER_ID_START + 58;
    public static final int PS_CONTACT_MGR_PBAP_PROF_STATUS_PB_MAP_SIZE
            = GEN4_HEADER_ID_START + 59;
    public static final int PS_CONTACT_MGR_NOTIF_DWNLD_STATE_MAP_DEVICE_EMPTY
            = GEN4_HEADER_ID_START + 60;
    public static final int PS_SAVE_PHONE_BOOK_TASK_PROCESS_PHONEBOOK_TO_INSERT_SHORTCUT_SIZE
            = GEN4_HEADER_ID_START + 61;
    public static final int PS_SHORTCUT_CONTACTS_TO_DELETE = GEN4_HEADER_ID_START + 62;
    public static final int PS_CONTACTS_MANAGER_BROADCAST_TO_UPDATE_SHORTCUT_LIST = GEN4_HEADER_ID_START + 63;
    public static final int PS_CONTACTS_MANAGER_BROADCAST_TO_UPDATE_SHORTCUT_LIST_NULL = GEN4_HEADER_ID_START + 64;
    public static final int PS_CM_CONTACT_NUMBERS_TO_RETAIN = GEN4_HEADER_ID_START + 65;
    public static final int PS_CM_CACHED_CONTACT_NUMBERS_TO_DELETE = GEN4_HEADER_ID_START + 66;
    public static final int PS_CM_FINAL_CONTACTS_TO_DELETE = GEN4_HEADER_ID_START + 67;
    public static final int PS_CM_SHORTCUTS_TO_RETAIN = GEN4_HEADER_ID_START + 68;
    public static final int PS_ON_START_COMMAND_HANDLER_HASHMAP_NULL = GEN4_HEADER_ID_START + 69;
    public static final int PS_CSM_AUDIO_DATA_MAP_NULL = GEN4_HEADER_ID_START + 70;
    public static final int PS_CSM_CALL_DATA_NULL = GEN4_HEADER_ID_START + 71;
    public static final int PS_PSM_PAIRED_DEVICE_LIST_MAP_NULL = GEN4_HEADER_ID_START + 72;

    public static final int PS_CSM_START_CALL_DURATION_TIMER_MIDTOCALLMAP_GETID_IS_NULL
            = GEN4_HEADER_ID_START + 73;
    public static final int PS_PSM_DIAL_AVAILABILITY = GEN4_HEADER_ID_START + 74;
    public static final int PS_RCM_DEVICE_ID_NOT_IN_STATUS_MAP = GEN4_HEADER_ID_START + 75;
    public static final int PS_IPC_PSM_HANDLER_UNHANDLED_MESSAGE = GEN4_HEADER_ID_START + 76;
    public static final int PS_CSM_HANDLER_UNHANDLED_MESSAGE = GEN4_HEADER_ID_START + 77;
    public static final int PS_PSM_HANDLER_UNHANDLED_MESSAGE = GEN4_HEADER_ID_START + 78;

    public static final int PS_CSM_SIDTF_INBAND_SUPPORT_MANAGER_NULL
            = GEN4_HEADER_ID_START + 79;
    public static final int PS_CSM_CHECK_CALL_TERMINATED_STATUS = GEN4_HEADER_ID_START + 80;
    public static final int PS_CSM_SIDTF_CALL_STILL_AVAILABLE = GEN4_HEADER_ID_START + 81;
    public static final int PS_CSM_SIDT_CALL_NOT_AVAILABLE = GEN4_HEADER_ID_START + 82;
    public static final int PS_CONTACT_MGR_NOTIFY_PB_DEVICE_NOT_IN_MAP_LIST
            = GEN4_HEADER_ID_START + 83;
    public static final int PS_CONTACT_MGR_NOTIFY_PB_DEVICE_MAP_LIST_SIZE
            = GEN4_HEADER_ID_START + 84;
    public static final int DMM_CALLDATALISTCP_IS_NULL = GEN4_HEADER_ID_START + 85;
    public static final int DMM_SEND_CALL_BACK_TO_HMI = GEN4_HEADER_ID_START + 86;
    public static final int DMM_NOTIFY_CP_CALL_ENTRY = GEN4_HEADER_ID_START + 87;
    public static final int PS_CSM_CALL_DATA_NOT_AVAILABLE_IN_MAP = GEN4_HEADER_ID_START + 88;
    public static final int PS_GET_PRODUCT_ENABLED_CALLED_FROM_HMI = GEN4_HEADER_ID_START + 79;
    public static final int PS_PSM_ON_RECEIVE_BROADCAST_RECEIVED = GEN4_HEADER_ID_START + 80;
    public static final int PS_CSM_GET_DEVICE_ON_INCOMING = GEN4_HEADER_ID_START + 81;
    public static final int PS_CSM_GET_DEVICE_ON_INCOMING_NAME_AND_NUM = GEN4_HEADER_ID_START + 82;
    public static final int PS_CSM_CALL_DATA_CALL_DATA_OBJECT = GEN4_HEADER_ID_START + 83;
    public static final int APAC_MARKET_SLCTN_ARG_COUNTRY_CODE = GEN4_HEADER_ID_START + 84;
    public static final int APAC_MARKET_QUERY_COUNTRY_CODE = GEN4_HEADER_ID_START + 85;
    public static final int PS_CONTACT_DB_HELPER_GET_SRCH_RSLT_FOR_NUMBER_PRM_NUM = GEN4_HEADER_ID_START + 86;
    public static final int PS_FAVORITE_CONTACT_DB_HELPER_FAV_PRSNL_DATA = GEN4_HEADER_ID_START + 87;
    public static final int PS_CDH_GET_SHORTCUT_FRM_TABLE_FAV_CONTACT_PRSNL_DATA = GEN4_HEADER_ID_START + 88;
    public static final int PS_CONTACT_DB_MNGR_GET_SRCH_RSLT_FR_NUM_DEV_ID = GEN4_HEADER_ID_START + 89;
    public static final int DMSM_DIAL_TO_CAR_PLAY = GEN4_HEADER_ID_START + 90;
    public static final int PHONE_SERVICE_IPCMS_PHONE_CALL_LIST_DATA = GEN4_HEADER_ID_START + 91;
    public static final int PS_NOTIFY_MISS_CALL_ALERT = GEN4_HEADER_ID_START + 92;
    public static final int PS_CSM_GET_DEVICE_ON_INCOMING_CALL_DATA = GEN4_HEADER_ID_START + 93;
    public static final int CSM_BMC_CALL_ENTRY = GEN4_HEADER_ID_START + 94;
    public static final int CSM_BMC_CALL_ID = GEN4_HEADER_ID_START + 95;
    public static final int CONTACTS_DB_HLPR_ARGS_FOR_APAC_PARAMS_COUNTRY_CODE = GEN4_HEADER_ID_START + 96;
    public static final int PS_CNTCT_MGR_UPDATE_FAV_CNTACT_DATA_FAV_PRSNL_DATA = GEN4_HEADER_ID_START + 97;
    public static final int DMSM_CREATE_CALL_DATA_NAME_AND_NUM = GEN4_HEADER_ID_START + 98;
    public static final int PHONE_SERVICE_IPCMS_PHONE_CALL_LIST_DATA_SIZE = GEN4_HEADER_ID_START + 99;
    public static final int PS_DETAILS_ON_DISCONNECTION_NOTIFIED_DEVICES = GEN4_HEADER_ID_START + 100;
    public static final int PS_DEVICE_DETAILS_CHANGE_NOTIFIED_DEVICES = GEN4_HEADER_ID_START + 101;
    public static final int PHONE_SERVICE_CALL_LAST_BROADCAST_PRSNL_DATA = GEN4_HEADER_ID_START + 102;
    public static final int IS_PRODUCT_ENABLED = GEN4_HEADER_ID_START + 103;
    public static final int PS_PH_SERVICE_UTILITIES_LOGIN_PVT_DATA_LOG_NOT_FOUND = GEN4_HEADER_ID_START + 104;
    public static final int PRODUCT_ENABLD_EXCEPTION = GEN4_HEADER_ID_START + 105;
    public static final int PHONE_SERVICE_CALL_TWO_ACTIVE_PRSNL_DATA = GEN4_HEADER_ID_START + 106;
    public static final int PHONE_SERVICE_CALL_LAST_BROADCAST_CALLDATA_HOLD = GEN4_HEADER_ID_START + 107;
    public static final int PHONE_SERVICE_CALL_TWO_HOLD_PRSNL_DATA = GEN4_HEADER_ID_START + 108;
    public static final int NOTIFY_PHONE_INFORMATION_INVOKED = GEN4_HEADER_ID_START + 109;
    public static final int PS_GET_PRODUCT_ENABLED_STATUS_PSM_PROF_STATUS_CHANGE = GEN4_HEADER_ID_START + 110;
    public static final int PHONE_SERVICE_CALL_LAST_BROADCAST_CALLDATA_HOLD_PRSNL_DATA = GEN4_HEADER_ID_START + 111;
    public static final int PS_CM_PHONE_DOWNLOAD_STATUS = GEN4_HEADER_ID_START + 112;
    public static final int PS_NOTIFY_PHONE_BOOK_SIZE_ZERO = GEN4_HEADER_ID_START + 113;
    public static final int PS_PSM_BROADCAST_PHONE_CALL_STATUS = GEN4_HEADER_ID_START + 114;
    public static final int PSM_BROADCAST_SEND_TO_DMM = GEN4_HEADER_ID_START + 115;
    public static final int PSM_OAHKP_SBTDMM_TRIGGERED = GEN4_HEADER_ID_START + 116;
    public static final int PS_PSU_IS_DT_HDCC_RU = GEN4_HEADER_ID_START + 117;
    public static final int PS_CARPLAY_NOT_ACTIVE_OR_DMS_NULL = GEN4_HEADER_ID_START + 118;
    public static final int PS_GET_DIAL_CALL_LIST_ENTRY = GEN4_HEADER_ID_START + 119;
    public static final int PS_GET_DIAL_CALL_LIST_CALL_DATA = GEN4_HEADER_ID_START + 120;
    public static final int PS_GET_DIAL_CALL_LIST_CALL_DATA_NULL = GEN4_HEADER_ID_START + 121;
    public static final int PS_GET_DIAL_CALL_LIST = GEN4_HEADER_ID_START + 122;
    public static final int PSM_NBC_NCS_PHN_SRVC_MNGR_NULL = GEN4_HEADER_ID_START + 123;
    public static final int IPC_PSM_CHECK_AND_UPDATE_DIAL_STATE = GEN4_HEADER_ID_START + 124;

    public static final int PS_PSM_REGISTER_APP_RESTORE_CALL_BACK = GEN4_HEADER_ID_START + 125;
    public static final int ASM_REGISTER_CALLBACK_REMOTE_EXCEPTION = GEN4_HEADER_ID_START + 126;
    public static final int ASM_UNREGISTER_CALLBACK_REMOTE_EXCEPTION = GEN4_HEADER_ID_START + 127;
    public static final int ASM_SERVICE_CONNECTED = GEN4_HEADER_ID_START + 128;
    public static final int ASM_SERVICE_DISCONNECTED = GEN4_HEADER_ID_START + 129;
    public static final int ASM_REGISTER_CALLBACK = GEN4_HEADER_ID_START + 130;
    public static final int ASM_UNREGISTER_CALLBACK = GEN4_HEADER_ID_START + 131;
    public static final int ASM_INIT_BIND_APP_MANAGER_SERVICE = GEN4_HEADER_ID_START + 132;
    public static final int ASM_BIND_APP_MANAGER = GEN4_HEADER_ID_START + 133;
    public static final int ASM_BIND_APP_MANAGER_SECURITY_EXCEPTION = GEN4_HEADER_ID_START + 134;

    public static final int PEIKM_NO_VR_SUBCRIBE = GEN4_HEADER_ID_START + 135;
    public static final int PEIKM_SET_TEL_HYBRID_SUBSCRIPTION_PRIORITY = GEN4_HEADER_ID_START + 136;
    public static final int PEIKM_SUBSCRIBE_HYBRID_KEY_PRIORITY = GEN4_HEADER_ID_START + 137;
    public static final int PS_PEIKM_UNSUBSCRIBE_HYBRID_KEY = GEN4_HEADER_ID_START + 138;
    public static final int PEIKM_HYBRID_SUBSCRIBE_VR_LONG_PRESS = GEN4_HEADER_ID_START + 139;
    public static final int SUBSCRIBE_FOR_DT_HDCC_RU_PRIORITY_NOT_EQUAL = GEN4_HEADER_ID_START + 140;
    public static final int UNSUBSCRIBE_OFF_HOOK_LONG_PRESS = GEN4_HEADER_ID_START + 141;
    public static final int PSM_SET_CALL_STATUS_TO_EIKM_INCOMING_STATUS_DT_HDCC_RU_HYBRID_ALEXA
            = GEN4_HEADER_ID_START + 142;
    public static final int PSM_SET_CALL_STATUS_TO_EIKM_INCOMING_STATUS_DUV_DT_HDCC_RU_ALEXA
            = GEN4_HEADER_ID_START + 143;
    public static final int PS_PSU_IS_DT_HDCC_RU_ALEXA_VARIANT = GEN4_HEADER_ID_START + 144;
    public static final int PS_PSU_IS_DT_HDCC_RU_HYBRID_ALEXA_VARIANT = GEN4_HEADER_ID_START + 145;
    public static final int PS_PSU_SET_ALEXA_INSTALLED_STATUS = GEN4_HEADER_ID_START + 146;
    public static final int PS_PSU_GET_ALEXA_INSTALLED_STATUS = GEN4_HEADER_ID_START + 147;
    public static final int PSM_BROADCAST_SEND_TO_CLOSE_ALEXA_SESSION = GEN4_HEADER_ID_START + 148;
    public static final int PS_PSU_IS_DT_HDCC_MODEL = GEN4_HEADER_ID_START + 149;
    public static final int PS_MAX_LIMIT_POPUP_STATUS = GEN4_HEADER_ID_START + 150;
    public static final int PS_MAX_LIMIT_CONDITION_FAIL = GEN4_HEADER_ID_START + 151;
    public static final int PS_PSM_NOTIFY_PHONE_CALL_STATUS_BAD_PARCELABLE_EXCEPTION = GEN4_HEADER_ID_START + 152;
    public static final int PS_PSM_SET_DEVICE_PHONE_CALL_STATUS_MAP = GEN4_HEADER_ID_START + 153;
    public static final int PS_IBSM_IS_RINGTONE_PLAYING_FROM_MEDIAPLAYER = GEN4_HEADER_ID_START + 154;
    public static final int PS_IBSM_IS_RINGTONE_PLAYING = GEN4_HEADER_ID_START + 155;
    public static final int CSM_NON_INCOMING_CALL_STATUS = GEN4_HEADER_ID_START + 156;
    public static final int CSM_CDRP_RINGTONE_NOT_PLAYING = GEN4_HEADER_ID_START + 157;
    public static final int CSM_CDRP_INCOMINGCALL_AVAILABLE = GEN4_HEADER_ID_START + 158;
    public static final int IPC_PSM_DEVICES_MAP_INFO_CODE = GEN4_HEADER_ID_START + 159;
    public static final int IPC_PSM_DEVICES_MAP_NULL = GEN4_HEADER_ID_START + 160;
    public static final int PS_PAM_AUDIO_MANAGER_STATE_PLAY_FOR_ALEXA = GEN4_HEADER_ID_START + 161;
    public static final int PS_PAM_AUDIO_MANAGER_STATE_STOP_FOR_ALEXA = GEN4_HEADER_ID_START + 162;
    public static final int PS_PAM_AUDIO_MANAGER_SOURCE_NOT_SET_FOR_ALEXA = GEN4_HEADER_ID_START + 163;
    public static final int IS_ALEXA_ACTIVE = GEN4_HEADER_ID_START + 164;
    public static final int PS_PROXY_ERR_DT = GEN4_HEADER_ID_START + 165;
    public static final int PS_VEHICLE_MODEL_YEAR_DT = GEN4_HEADER_ID_START + 166;
    public static final int PS_VEHICLE_VEHICLE_CONFIG_MNGR_NULL_DT = GEN4_HEADER_ID_START + 167;
    public static final int PSM_PRIVATE_NUMBER = GEN4_HEADER_ID_START + 168;
    public static final int PSM_CONTACT_NAME_TOWING_NUMBER = GEN4_HEADER_ID_START + 169;
    public static final int PSM_CONTACT_NAME_EMERGENCY_NUMBER = GEN4_HEADER_ID_START + 170;
    public static final int PSM_TOWING_NUMBER_INDEX = GEN4_HEADER_ID_START + 171;
    public static final int PSM_GET_CONTACT_NAME_FOR_NUMBER = GEN4_HEADER_ID_START + 172;
    public static final int IPC_MANAGER_SERVICE_GET_CONTACT_NAME = GEN4_HEADER_ID_START + 173;
    public static final int PS_CLEAR_CALL_STATUS_MAP = GEN4_HEADER_ID_START + 174;
    public static final int PS_IPCPSM_IS_REPEATED_CALL_STATUS_MAP_ENTRY = GEN4_HEADER_ID_START + 175;
    public static final int PS_IPCPSM_IS_REPEATED_CALL_STATUS_MAP_EXIT = GEN4_HEADER_ID_START + 176;
    public static final int PSU_ENFORCE_PERMISSION_EXCEPTION = GEN4_HEADER_ID_START + 177;
    public static final int PSU_CALL_INFO = GEN4_HEADER_ID_START + 178;
    public static final int PSU_ENFORCE_PERSONAL_INFO_CONTEXT_NULL = GEN4_HEADER_ID_START + 179;

    public static final int PS_CSM_DT25_TRUE = GEN4_HEADER_ID_START + 180;
    public static final int PS_CSM_IS_DT25 = GEN4_HEADER_ID_START + 181;
    public static final int PS_PSU_IS_DT25_ALEXA_VARIANT = GEN4_HEADER_ID_START + 182;
    public static final int PHONE_SERVICE_UNREGISTER_PHONE_PICKUP_KEYS = GEN4_HEADER_ID_START + 183;

    public static final int PSM_NOTIFY_PROFILE_STATUS_LAST_DEVICE_CONNECTION_STATUS = GEN4_HEADER_ID_START + 184;
    public static final int PSM_NOTIFY_PROFILE_STATUS_IS_ANY_DEVICE_CONNECTED = GEN4_HEADER_ID_START + 185;

    public static final int PS_CSM_MANAGE_FAKE_CALL_STATUS_WHEN_CALL_ACTIVE = GEN4_HEADER_ID_START + 186;
    public static final int PS_CSM_MANAGE_FAKE_CALL_STATUS_WHEN_CALL_DATA_LIST = GEN4_HEADER_ID_START + 187;
    public static final int PS_MANAGE_FAKE_CALL_STATUS_WHEN_CALL_ACTIVE = GEN4_HEADER_ID_START + 188;
    public static final int CSM_CALL_NOT_ACTIVE_OR_INCOMING = GEN4_HEADER_ID_START + 189;
    public static final int CSM_CALL_NOT_IN_DIFFERENT_PHONE = GEN4_HEADER_ID_START + 190;
    public static final int CSM_IS_INCOMING_CALL_IN_DIFFERENT_DEVICE = GEN4_HEADER_ID_START + 191;

    /**
     * @brief Constructor for PhoneServiceLogIds.
     */

    private PhoneServiceLogIds() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }
}
