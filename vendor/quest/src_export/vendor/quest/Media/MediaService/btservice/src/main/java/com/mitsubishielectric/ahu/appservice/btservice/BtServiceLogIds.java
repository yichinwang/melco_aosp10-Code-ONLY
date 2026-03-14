/**
 * @file        BtServiceLogIds.java
 * @brief       This class is for saving Log IDs for BT Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.btservice;

/**
 * @brief This class is for saving Log IDs for BT Service
 */
public class BtServiceLogIds {

    /**
     * Log dog Id from 5001 to 6000 is reserved for MTP Service
     */
    private static final int BT_SRV_HEADER_ID_START = 5000;

    /**
     * Log Id for BtService classes start here
     */
    public static final int BT_SRV_MGR_BT_PROF_ON_SRV_CONNECTED_PROF
            = BT_SRV_HEADER_ID_START + 1;
    public static final int BT_SRV_MGR_BT_PROF_ON_SRV_CONNECTED_PROXY
            = BT_SRV_HEADER_ID_START + 2;
    public static final int BT_SRV_MGR_BT_PROF_ON_SRV_CONNECTED_DEV_MGR_NOT_READY
            = BT_SRV_HEADER_ID_START + 3;
    public static final int BT_SRV_MGR_BT_PROF_ON_SRV_DISCONNECTED_PROF
            = BT_SRV_HEADER_ID_START + 4;
    public static final int BT_SRV_MGR_MEDIA_BROWSER_ON_CONNECTED_MEDIA_BROWSER_NOT_READY
            = BT_SRV_HEADER_ID_START + 5;
    public static final int BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_CONNECTED
            = BT_SRV_HEADER_ID_START + 6;
    public static final int BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_CONNECTED_PROF_CONNECTION_NOT_READY
            = BT_SRV_HEADER_ID_START + 7;
    public static final int BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_CONNECTED_REMOTE_EXCEPN
            = BT_SRV_HEADER_ID_START + 8;
    public static final int BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_DISCONNECTED
            = BT_SRV_HEADER_ID_START + 9;
    public static final int BT_SRV_MGR_AVRCP_BROADCAST_EXTRA_FLDR_LIST_PARENT_ID
            = BT_SRV_HEADER_ID_START + 10;
    public static final int BT_SRV_MGR_MEDIA_BROWSER_SUBSCRB_CHILDRN_SIZE
            = BT_SRV_HEADER_ID_START + 11;
    public static final int BT_SRV_MGR_FIND_CONNECTION_FROM_DEV_MGR_BTA_DEVS
            = BT_SRV_HEADER_ID_START + 12;
    public static final int BT_SRV_MGR_FIND_CONNECTION_FROM_DEV_MGR_DEV_ID
            = BT_SRV_HEADER_ID_START + 13;
    public static final int BT_SRV_MGR_FIND_CONNECTION_FROM_DEV_MGR_DEV_OBJ
            = BT_SRV_HEADER_ID_START + 14;
    public static final int BT_SRV_MGR_INIT
            = BT_SRV_HEADER_ID_START + 15;
    public static final int BT_SRV_MGR_CONNECT_MEDIA_BROWSER_ILLEGAL_STATE_EXCEPN
            = BT_SRV_HEADER_ID_START + 16;
    public static final int BT_SRV_MGR_CONNECT_MEDIA_BROWSER_ALREADY_CONNECTED
            = BT_SRV_HEADER_ID_START + 17;
    public static final int BT_SRV_MGR_GET_CAT_LIST_ITMS_INITIAL_BRW_LEVL
            = BT_SRV_HEADER_ID_START + 18;
    public static final int BT_SRV_MGR_GET_CAT_LIST_ITMS_NEXT_BRW_LEVL
            = BT_SRV_HEADER_ID_START + 19;
    public static final int BT_SRV_MGR_GET_CAT_LIST_ITMS_ITM_ID
            = BT_SRV_HEADER_ID_START + 20;
    public static final int BT_SRV_MGR_PL_DISCONNECTED
            = BT_SRV_HEADER_ID_START + 21;
    public static final int BT_SRV_MGR_PAUSE_DISCONNECTED
            = BT_SRV_HEADER_ID_START + 22;
    public static final int BT_SRV_MGR_SEEK_STATUS_AND_SEEK_DIRECTION
            = BT_SRV_HEADER_ID_START + 23;
    public static final int BT_SRV_MGR_RESET_TRK_SPEED
            = BT_SRV_HEADER_ID_START + 24;
    public static final int BT_SRV_MGR_SET_SHUFFLE_STATUS
            = BT_SRV_HEADER_ID_START + 25;
    public static final int BT_SRV_MGR_SET_SHUFFLE_STATUS_UNKNOWN
            = BT_SRV_HEADER_ID_START + 26;
    public static final int BT_SRV_MGR_GET_REPEAT_STATUS_ILLEGAL_STATE_EXCEPN
            = BT_SRV_HEADER_ID_START + 27;
    public static final int BT_SRV_MGR_GET_REPEAT_STATUS
            = BT_SRV_HEADER_ID_START + 28;
    public static final int BT_SRV_MGR_SET_REPEAT_STATUS
            = BT_SRV_HEADER_ID_START + 29;
    public static final int BT_SRV_MGR_GET_SHUFFLE_STATUS_ILLEGAL_STATE_EXCEPN
            = BT_SRV_HEADER_ID_START + 30;
    public static final int BT_SRV_MGR_GET_SHUFFLE_STATUS
            = BT_SRV_HEADER_ID_START + 31;
    public static final int BT_SRV_MGR_SET_CONNECTN_STATUS_CONNECTN
            = BT_SRV_HEADER_ID_START + 32;
    public static final int BT_SRV_MGR_SET_CONNECTN_STATUS_DEV_NAME
            = BT_SRV_HEADER_ID_START + 33;
    public static final int BT_SRV_MGR_GET_CONNECTN_STATUS
            = BT_SRV_HEADER_ID_START + 34;
    public static final int BT_SRV_MGR_PROCESS_BRW_LIST_EXTRA_FLDR_LIST_PARENT_ID
            = BT_SRV_HEADER_ID_START + 35;
    public static final int BT_SRV_MGR_PROCESS_BRW_LIST_EXTRA_FLDR_LIST_SIZE
            = BT_SRV_HEADER_ID_START + 36;
    public static final int BT_SRV_MGR_PROCESS_BRW_LIST_SUBSCRBD_PARENT_ID
            = BT_SRV_HEADER_ID_START + 37;
    public static final int BT_SRV_MGR_PROCESS_BRW_LIST_RECEIVED_PARENT_ID
            = BT_SRV_HEADER_ID_START + 38;
    public static final int BT_SRV_MGR_FETCH_AVAIL_BASE_CAT_BRW_CTGRY_STARTED
            = BT_SRV_HEADER_ID_START + 39;
    public static final int BT_SRV_MGR_FETCH_AVAIL_BASE_CAT_NAME
            = BT_SRV_HEADER_ID_START + 40;
    public static final int BT_SRV_MGR_FETCH_AVAIL_BASE_CAT_SELECTD_CAT_NAME
            = BT_SRV_HEADER_ID_START + 41;
    public static final int BT_SRV_MGR_FETCH_AVAIL_BASE_CAT_NO_BRW_LIST_FOUND
            = BT_SRV_HEADER_ID_START + 42;
    public static final int BT_SRV_MGR_FETCH_CAT_ITMS_USER_BRW_REQ_CHNGD
            = BT_SRV_HEADER_ID_START + 43;
    public static final int BT_SRV_MGR_CHK_N_REQ_CAT_FOUND_CAT
            = BT_SRV_HEADER_ID_START + 44;
    public static final int BT_SRV_MGR_CHK_N_REQ_CAT_MEDIA_BROWSR
            = BT_SRV_HEADER_ID_START + 45;
    public static final int BT_SRV_MGR_CHK_N_REQ_CAT_IS_BROWSABLE
            = BT_SRV_HEADER_ID_START + 46;
    public static final int BT_SRV_MGR_CHK_N_REQ_CAT_FOUND_CAT_MEDIA_ID
            = BT_SRV_HEADER_ID_START + 47;
    public static final int BT_SRV_MGR_GET_MAPPED_BASE_CAT_NAME_DEFAULT_CASE
            = BT_SRV_HEADER_ID_START + 48;
    public static final int BT_SRV_MGR_GET_MAPPED_BASE_CAT_NAME_MAPPED_CAT_NAME
            = BT_SRV_HEADER_ID_START + 49;
    public static final int BT_SRV_MGR_SUBSCRB_BASE_CAT_ID
            = BT_SRV_HEADER_ID_START + 50;
    public static final int BT_SRV_MGR_SUBSCRB_BASE_MEDIA_BROWSR
            = BT_SRV_HEADER_ID_START + 51;
    public static final int BT_SRV_MGR_SUBSCRB_BASE_MEDIA_ID
            = BT_SRV_HEADER_ID_START + 52;
    public static final int BT_SRV_MGR_CHK_NOTIFY_BRW_ITM_CAT_ID
            = BT_SRV_HEADER_ID_START + 53;
    public static final int BT_SRV_MGR_CHK_NOTIFY_BRW_ITM_SUBSCRBD_PARENT_ID
            = BT_SRV_HEADER_ID_START + 54;
    public static final int BT_SRV_MGR_CHK_NOTIFY_BRW_ITM_RECEIVED_PARENT_ID
            = BT_SRV_HEADER_ID_START + 55;
    public static final int BT_SRV_MGR_PL_FROM_MEDIA_ID
            = BT_SRV_HEADER_ID_START + 56;
    public static final int BT_SRV_MGR_PL_FROM_MEDIA_ID_MEDIA_CNTRLR
            = BT_SRV_HEADER_ID_START + 57;
    public static final int BT_SRV_MGR_INITIATE_BKWARD_BRW_ID
            = BT_SRV_HEADER_ID_START + 58;
    public static final int BT_SRV_MGR_INITIATE_BASE_CAT_BRW_SUBSCRB_ID
            = BT_SRV_HEADER_ID_START + 59;
    public static final int BT_SRV_MGR_INITIATE_BASE_CAT_BRW_MEDIA_BROWSER
            = BT_SRV_HEADER_ID_START + 60;
    public static final int BT_SRV_MGR_INITIATE_CAT_ITM_BRW_UNSUBSCRB_ID
            = BT_SRV_HEADER_ID_START + 61;
    public static final int BT_SRV_MGR_INITIATE_CAT_ITM_BRW_SUBSCRB_ID
            = BT_SRV_HEADER_ID_START + 62;
    public static final int BT_SRV_MGR_INITIATE_CAT_ITM_BRW_MEDIA_BROWSER
            = BT_SRV_HEADER_ID_START + 63;
    public static final int BT_SRV_MGR_BRW_UP_MEDIA_ID
            = BT_SRV_HEADER_ID_START + 64;
    public static final int BT_SRV_MGR_GET_BRW_SUP_STATUS_NOT
            = BT_SRV_HEADER_ID_START + 65;
    public static final int BT_SRV_MGR_GET_BRW_SUP_STATUS_SUPP
            = BT_SRV_HEADER_ID_START + 66;
    public static final int BT_SRV_MGR_GET_SHUFFLE_STATUS_SETTINGS_VALUE
            = BT_SRV_HEADER_ID_START + 67;
    public static final int BT_SRV_MGR_GET_SHUFFLE_STATUS_NOT_SUPPORTED
            = BT_SRV_HEADER_ID_START + 68;
    public static final int BT_SRV_MGR_GET_REPEAT_STATUS_SETTINGS_VALUE
            = BT_SRV_HEADER_ID_START + 69;
    public static final int BT_SRV_MGR_GET_REPEAT_STATUS_NOT_SUPPORTED
            = BT_SRV_HEADER_ID_START + 70;
    public static final int BT_SRV_MGR_PRC_BRW_LIST_CHILDREN_SIZE
            = BT_SRV_HEADER_ID_START + 71;
    public static final int BT_SRV_MGR_PRC_BRW_LIST_CATEGORY_FOUND
            = BT_SRV_HEADER_ID_START + 72;
    public static final int BT_SRV_MGR_FETCH_CAT_ITMS_ITEM_DETAILS
            = BT_SRV_HEADER_ID_START + 73;
    public static final int BT_SRV_MGR_EXT_LIST_BACK_STACK_IDS
            = BT_SRV_HEADER_ID_START + 74;
    public static final int BT_SRV_MGR_EXT_LIST_UN_SUBSCRIBE_ID
            = BT_SRV_HEADER_ID_START + 75;
    public static final int BT_SRV_MGR_INITIATE_BKWARD_BRW_BK_STACK_IDS
            = BT_SRV_HEADER_ID_START + 76;
    public static final int BT_SRV_MGR_SUBSCRB_BASE_PARENT_ID
            = BT_SRV_HEADER_ID_START + 77;
    public static final int BT_SRV_NOTIFY_SEEK_CHNG_ELAPSED_AND_TOTAL_DURATN
            = BT_SRV_HEADER_ID_START + 78;
    public static final int BT_SRV_NOTIFY_PL_STATUS
            = BT_SRV_HEADER_ID_START + 79;
    public static final int BT_SRV_NOTIFY_ERR_TYPE
            = BT_SRV_HEADER_ID_START + 80;
    public static final int BT_SRV_NOTIFY_SHUFFLE_STATUS
            = BT_SRV_HEADER_ID_START + 81;
    public static final int BT_SRV_NOTIFY_REPEAT_STATUS
            = BT_SRV_HEADER_ID_START + 82;
    public static final int BT_SRV_NOTIFY_INDEXING_STATUS
            = BT_SRV_HEADER_ID_START + 83;
    public static final int BT_SRV_NOTIFY_TRK_CHNG_METADATA
            = BT_SRV_HEADER_ID_START + 84;
    public static final int BT_SRV_NOTIFY_CAT_LIST_ITMS
            = BT_SRV_HEADER_ID_START + 85;
    public static final int BT_SRV_NOTIFY_FLDR_LIST_ITMS
            = BT_SRV_HEADER_ID_START + 86;
    public static final int BT_SRV_NOTIFY_BT_DEV_CONNECTN_INFO_DEV_TYPE
            = BT_SRV_HEADER_ID_START + 87;
    public static final int BT_SRV_NOTIFY_PROF_TYPE_AND_PROF_STATUS
            = BT_SRV_HEADER_ID_START + 88;
    public static final int BT_SRV_NOTIFY_SRV_READY
            = BT_SRV_HEADER_ID_START + 89;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_AND_PROF_TYPE
            = BT_SRV_HEADER_ID_START + 90;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DEV_ID
            = BT_SRV_HEADER_ID_START + 91;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_AVRCP_CONNECTED
            = BT_SRV_HEADER_ID_START + 92;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_A2DP_CONNECTED
            = BT_SRV_HEADER_ID_START + 93;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DEV_NAME_EXECPTN
            = BT_SRV_HEADER_ID_START + 94;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_AVRCP_DISCONNECTED
            = BT_SRV_HEADER_ID_START + 95;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_A2DP_DISCONNECTED
            = BT_SRV_HEADER_ID_START + 96;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DEV_ID_NOT_CONNECTED
            = BT_SRV_HEADER_ID_START + 97;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_INVALID_CONNECTN_STATUS
            = BT_SRV_HEADER_ID_START + 98;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_INVALID_PROF_TYPE
            = BT_SRV_HEADER_ID_START + 99;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTION
            = BT_SRV_HEADER_ID_START + 100;
    public static final int BT_SRV_LISTNR_RECEIVER_STATE
            = BT_SRV_HEADER_ID_START + 101;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTN_BRW_CONNECTN_STATE_CHNGD
            = BT_SRV_HEADER_ID_START + 102;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTN_NOW_PLYNG_CHNGD
            = BT_SRV_HEADER_ID_START + 103;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTN_ADDR_PLYR_CHNGD
            = BT_SRV_HEADER_ID_START + 104;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTN_AVAIL_PLYR_CHNGD
            = BT_SRV_HEADER_ID_START + 105;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTN_CRNT_TRK_CHNGD
            = BT_SRV_HEADER_ID_START + 106;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTN_UID_COUNTER_CHNGD
            = BT_SRV_HEADER_ID_START + 107;
    public static final int BT_SRV_LISTNR_PL_BK_CHNGD_ON_TRK_EVNT_STATE
            = BT_SRV_HEADER_ID_START + 108;
    public static final int BT_SRV_LISTNR_PL_BK_CHNGD_CURNT_TIME
            = BT_SRV_HEADER_ID_START + 109;
    public static final int BT_SRV_LISTNR_PL_BK_CHNGD_DURATION
            = BT_SRV_HEADER_ID_START + 110;
    public static final int BT_SRV_LISTNR_INIT
            = BT_SRV_HEADER_ID_START + 111;
    public static final int BT_SRV_LISTNR_CREAT_METADATA_TRK_EVNT_STATE
            = BT_SRV_HEADER_ID_START + 112;
    public static final int BT_SRV_LISTNR_SHUFFLE_STATUS
            = BT_SRV_HEADER_ID_START + 113;
    public static final int BT_SRV_LISTNR_REPEAT_STATUS
            = BT_SRV_HEADER_ID_START + 114;
    public static final int BT_SRV_LISTNR_CUSTM_ACTN_RESULT_CMD
            = BT_SRV_HEADER_ID_START + 115;
    public static final int BT_SRV_LISTNR_CUSTM_ACTN_RESULT
            = BT_SRV_HEADER_ID_START + 116;
    public static final int BT_SRV_LISTNR_CUSTM_ACTN_RESULT_BRW_UP
            = BT_SRV_HEADER_ID_START + 117;
    public static final int BT_SRV_NOTIFY_CUR_TRA_LIST_ITMS
            = BT_SRV_HEADER_ID_START + 118;
    public static final int BT_SRV_MGR_MEDIA_CTRL_HANDLER_UNKNOWN_MSG
            = BT_SRV_HEADER_ID_START + 119;
    public static final int BT_SRV_MGR_BROWSE_RUNNABLE_MESSAGING_TO_HMI
            = BT_SRV_HEADER_ID_START + 120;
    public static final int BT_SRV_MGR_RESET_TRACK_SPEED_ALREADY_IN_SEEK_STOP
            = BT_SRV_HEADER_ID_START + 121;
    public static final int BT_SRV_MGR_BROWSE_RUNNABLE_BT_PARCELABLE_LIST_SIZE
            = BT_SRV_HEADER_ID_START + 122;
    public static final int BT_SRV_MGR_BROWSE_RUNNABLE_MEDIA_ID_ASYNC
            = BT_SRV_HEADER_ID_START + 123;
    public static final int BT_SRV_MGR_BROWSE_RUNNABLE_BROWSE_BASE_CAT_ID_ASYNC
            = BT_SRV_HEADER_ID_START + 124;
    public static final int BT_SRV_MGR_BROWSE_RUNNABLE_RECEIVED_PARENT_ID_ASYNC
            = BT_SRV_HEADER_ID_START + 125;
    public static final int BT_SRV_MGR_GET_SEARCH_ITM_SIZE_SEARCH_STRING
            = BT_SRV_HEADER_ID_START + 126;
    public static final int BT_SRV_MGR_HANDLE_CUSTM_ACT_RESULT_CMD
            = BT_SRV_HEADER_ID_START + 127;
    public static final int BT_SRV_MGR_HANDLE_CUSTM_ACT_RESULT
            = BT_SRV_HEADER_ID_START + 128;
    public static final int BT_SRV_MGR_HANDLE_CUSTM_ACT_RESULT_FAILED_CMD
            = BT_SRV_HEADER_ID_START + 129;
    public static final int BT_SRV_MGR_HANDLE_SEARCH_RESP_SEARCH_ITMS_SIZE
            = BT_SRV_HEADER_ID_START + 130;
    public static final int BT_SRV_MGR_CHECK_ITM_FOUND_DEFAULT_STATUS
            = BT_SRV_HEADER_ID_START + 131;
    public static final int BT_SRV_MGR_FETCH_AVAIL_SRC_SUBSCRIBE_BROWSE_ITM
            = BT_SRV_HEADER_ID_START + 132;
    public static final int BT_SRV_MGR_FETCH_CAT_ITMS_BROSWE_LIST_SIZE
            = BT_SRV_HEADER_ID_START + 133;
    public static final int BT_SRV_LISTNR_CREAT_METADATA_TOTAL_TRK
            = BT_SRV_HEADER_ID_START + 134;
    public static final int BT_SRV_LISTNR_CREAT_METADATA_CURRENT_TRK
            = BT_SRV_HEADER_ID_START + 135;
    public static final int BT_SRV_MGR_GET_BRW_SUP_STATUS_INDEXING_STATUS
            = BT_SRV_HEADER_ID_START + 136;
    public static final int BT_SRV_LISTNR_GET_CURR_TRK_DATA_TRK_INFO_NOT_NULL
            = BT_SRV_HEADER_ID_START + 137;
    public static final int BT_SRV_LISTNR_CREAT_METADATA_SAME_TRK_DETAILS
            = BT_SRV_HEADER_ID_START + 138;
    public static final int BT_SRV_LISTNR_CREAT_METADATA_NEW_TRK_DETAILS
            = BT_SRV_HEADER_ID_START + 139;
    public static final int BT_SRV_MGR_EXIT_BROWSE_UN_SUBSCRIBE_ID
            = BT_SRV_HEADER_ID_START + 140;
    public static final int BT_SRV_MGR_GET_BRW_SUP_STATUS_VALUE
            = BT_SRV_HEADER_ID_START + 141;
    public static final int BT_SRV_MGR_MEDIA_BROWSER_CONNECTED
            = BT_SRV_HEADER_ID_START + 142;
    public static final int BT_SRV_MGR_MEDIA_BROWSER_SUSPENDED
            = BT_SRV_HEADER_ID_START + 143;
    public static final int BT_SRV_MGR_MEDIA_BROWSER_CONNECTION_FAILED
            = BT_SRV_HEADER_ID_START + 144;
    public static final int BT_SRV_LISTNR_UN_REGISTER_BROADCAST_LISTENERS
            = BT_SRV_HEADER_ID_START + 145;
    public static final int BT_SRV_LISTNR_REGISTER_BROADCAST_LISTENERS
            = BT_SRV_HEADER_ID_START + 146;
    public static final int BT_SRV_MGR_BLUETOOTH_STATE_CHANGED
            = BT_SRV_HEADER_ID_START + 147;
    public static final int BT_SRV_MGR_MEDIA_BROWSER_ALREADY_CONNECTED
            = BT_SRV_HEADER_ID_START + 148;
    public static final int BT_SRV_MGR_FORCE_STOP
            = BT_SRV_HEADER_ID_START + 149;
    public static final int BT_SRV_MGR_INIT_BTSERVICE
            = BT_SRV_HEADER_ID_START + 150;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_BOTH_PROFILES_CONNECTED
            = BT_SRV_HEADER_ID_START + 151;
    public static final int BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DISCONNECTED
            = BT_SRV_HEADER_ID_START + 152;
    public static final int BT_SRV_MGR_EXIT_BROWSE
            = BT_SRV_HEADER_ID_START + 153;
    public static final int BT_BROWSE_LANG_ST_SEARCH_SELECTED_CATEGORY_FOUND
            = BT_SRV_HEADER_ID_START + 154;
    public static final int BT_BROWSE_LANG_ST_FILTER_BROWSE_LIST
            = BT_SRV_HEADER_ID_START + 155;
    public static final int BT_BROWSE_LANG_ST_SEARCH_DEFAULT_BT_APP_FOUND
            = BT_SRV_HEADER_ID_START + 156;
    public static final int BT_BROWSE_LANG_ST_CLEAR_FILTER_STATUS
            = BT_SRV_HEADER_ID_START + 157;
    public static final int BT_BROWSE_LANG_ST_SET_PULL_PARSER
            = BT_SRV_HEADER_ID_START + 158;
    public static final int BT_BROWSE_LANG_ST_READ_LANGUAGE
            = BT_SRV_HEADER_ID_START + 159;
    public static final int BT_BROWSE_LANG_ST_READ_CATEGORY
            = BT_SRV_HEADER_ID_START + 160;
    public static final int BT_BROWSE_LANG_ST_ADD_TO_CATEGORY_SET_XML_TAG
            = BT_SRV_HEADER_ID_START + 161;
    public static final int BT_SRV_LISTNR_ERROR_UPDATES_OPERCODE
            = BT_SRV_HEADER_ID_START + 162;
    public static final int BT_SRV_LISTNR_ERROR_UPDATES_EXTRAID
            = BT_SRV_HEADER_ID_START + 163;
    public static final int BT_SRV_LISTNR_ERROR_UPDATES_ERROR_STATUS
            = BT_SRV_HEADER_ID_START + 164;
    public static final int BT_SRV_MGR_EXIT_LIST
            = BT_SRV_HEADER_ID_START + 165;
    public static final int BT_SRV_MGR_SET_REPEAT_STATUS_CALLED
            = BT_SRV_HEADER_ID_START + 166;
    public static final int BT_SRV_MGR_SET_SHUFFLE_STATUS_CALLED
            = BT_SRV_HEADER_ID_START + 167;
    public static final int BT_SRV_MGR_SKIP_DIRECTION
            = BT_SRV_HEADER_ID_START + 168;
    public static final int BT_SRV_MGR_PAUSE
            = BT_SRV_HEADER_ID_START + 169;
    public static final int BT_SRV_MGR_PLAY
            = BT_SRV_HEADER_ID_START + 170;
    public static final int BT_SRV_MGR_FORCE_STOP_MEDIA_BROWSE_DISCONNECTED
            = BT_SRV_HEADER_ID_START + 171;
    public static final int BT_SRV_LISTNR_PL_BK_CHNGD_PLAY_STATUS
            = BT_SRV_HEADER_ID_START + 172;
    public static final int BT_SRV_LISTNR_ON_PLAYER_SETTINGS
            = BT_SRV_HEADER_ID_START + 173;
    public static final int BT_SRV_LISTNR_GET_PLAY_STATUS
            = BT_SRV_HEADER_ID_START + 174;
    public static final int BT_SRV_LISTNR_GET_ERROR_STATUS
            = BT_SRV_HEADER_ID_START + 175;
    public static final int BT_SRV_LISTNR_GET_CURR_TRK_DATA_TRACK_INFO
            = BT_SRV_HEADER_ID_START + 176;
    public static final int BT_SRV_MGR_SEARCH
            = BT_SRV_HEADER_ID_START + 177;
    public static final int BT_SRV_MGR_GET_CAT_LIST_ITMS
            = BT_SRV_HEADER_ID_START + 178;
    public static final int BT_SRV_MGR_INITIATE_BKWARD_BROWSE
            = BT_SRV_HEADER_ID_START + 179;
    public static final int BT_SRV_MGR_CALCULATE_BRW_DPTH_RECHD
            = BT_SRV_HEADER_ID_START + 180;
    public static final int BT_SRV_MGR_CALCULATE_BRW_DPTH_RECHD_CRT_DPTH
            = BT_SRV_HEADER_ID_START + 181;
    public static final int BT_SRV_MGR_GET_CAT_LIST_SIZE
            = BT_SRV_HEADER_ID_START + 182;
    public static final int BT_SRV_MGR_MEDIA_BROWSER_CONNECT
            = BT_SRV_HEADER_ID_START + 183;
    public static final int BT_SRV_MGR_BIND_SERVICE
            = BT_SRV_HEADER_ID_START + 184;
    public static final int BT_SRV_MGR_REGISTER_ASYNC_CONNECTION
            = BT_SRV_HEADER_ID_START + 185;
    public static final int BT_SRV_MGR_UN_REGISTER_ASYNC_CONNECTION
            = BT_SRV_HEADER_ID_START + 186;
    public static final int BT_SRV_MGR_BEGIN_BROADCAST
            = BT_SRV_HEADER_ID_START + 187;
    public static final int BT_SRV_MGR_FINISH_BROADCAST
            = BT_SRV_HEADER_ID_START + 188;
    public static final int BT_SRV_MGR_NTFY_NO_BRW_ITM_FOUND_TYPE
            = BT_SRV_HEADER_ID_START + 189;
    public static final int BT_SRV_MGR_SET_BASE_FOLDER
            = BT_SRV_HEADER_ID_START + 190;
    public static final int BT_SRV_MGR_FETCH_AVL_BASE_CATEGORY
            = BT_SRV_HEADER_ID_START + 191;
    public static final int BT_SRV_MGR_STR_BWD_BRW_ID
            = BT_SRV_HEADER_ID_START + 192;
    public static final int BT_SRV_MGR_FETCH_CAT_ITMS
            = BT_SRV_HEADER_ID_START + 193;
    public static final int BT_SRV_MGR_FETCH_AVAIL_BASE_FOLDER
            = BT_SRV_HEADER_ID_START + 194;
    public static final int BT_SRV_MGR_FETCH_AVAIL_BASE_FOLDER_DEFAULT_BROWSE
            = BT_SRV_HEADER_ID_START + 195;
    public static final int BT_SRV_MGR_PLAY_STATUS_RUNNABLE
            = BT_SRV_HEADER_ID_START + 196;
    public static final int BT_SRV_MGR_ON_CHILDREN_LOADED
            = BT_SRV_HEADER_ID_START + 197;
    public static final int BT_SRV_MGR_BT_PROF_ON_SRV_CONNECTED
            = BT_SRV_HEADER_ID_START + 198;
    public static final int BT_SRV_MGR_CHK_ITM_FOUND
            = BT_SRV_HEADER_ID_START + 199;
    public static final int BT_SRV_MGR_CHK_ITM_FOUND_BROWSABLE
            = BT_SRV_HEADER_ID_START + 200;
    public static final int BT_SRV_MGR_PLAY_USING_CONTEXT
            = BT_SRV_HEADER_ID_START + 201;
    public static final int BT_SRV_MGR_BT_SRV_STATUS
            = BT_SRV_HEADER_ID_START + 202;
    public static final int BT_SRV_MGR_STR_BWD_BRW_ID_MEDIA_ID
            = BT_SRV_HEADER_ID_START + 203;
    public static final int BT_SRV_MGR_NTFY_NO_BRW_ITM_FOUND_BROWSE_EXITED
            = BT_SRV_HEADER_ID_START + 204;
    public static final int BT_SRV_MGR_GET_CURRENT_CONNECTN_STATUS
            = BT_SRV_HEADER_ID_START + 205;
    public static final int BT_SRV_MGR_DEV_MGR_SRV_DISCONNECTION_ON_DISCONNECTED_REMOTE_EXCEPN
            = BT_SRV_HEADER_ID_START + 206;
    public static final int BT_SRV_MGR_GET_ECALL_DEVICE_MANAGER_SERVICE_NULL
            = BT_SRV_HEADER_ID_START + 207;
    public static final int BT_SRV_MGR_GET_ECALL_EXCEPTION
            = BT_SRV_HEADER_ID_START + 208;
    public static final int BT_SRV_MGR_GET_ECALL_STATUS
            = BT_SRV_HEADER_ID_START + 209;
    public static final int BT_SRV_MGR_GET_POPUP_DEVICE_MANAGER_SERVICE_NULL
            = BT_SRV_HEADER_ID_START + 210;
    public static final int BT_SRV_MGR_SHOW_NA_POPUP_EXCEPTION
            = BT_SRV_HEADER_ID_START + 211;
    public static final int BT_SRV_MGR_TBM_CALL_STATE_CHANGED_NOTIFY_ECALL_STATUS
            = BT_SRV_HEADER_ID_START + 212;
    public static final int BT_SRV_HLR_HANDLE_MSG_NOTIFY_ECALL_STATUS
            = BT_SRV_HEADER_ID_START + 213;
    public static final int BT_SRV_MGR_HLR_SHW_EMERGENCY_CALL_STATUS
            = BT_SRV_HEADER_ID_START + 214;
    public static final int BT_SRV_NOTIFY_EMERGENCY_CALL_STATUS
            = BT_SRV_HEADER_ID_START + 215;
    public static final int BT_SRV_MGR_SEEK_STOP_ON_IGN_OFF
            = BT_SRV_HEADER_ID_START + 216;
    public static final int BT_SRV_LISTNR_RECEIVER_ACTN_UID_EVENT
            = BT_SRV_HEADER_ID_START + 217;
    public static final int BT_SRV_MGR_RE_SUBSCRB_ITM_BRW
            = BT_SRV_HEADER_ID_START + 218;
    public static final int BT_SRV_MGR_BROWSE_TIMEOUT
            = BT_SRV_HEADER_ID_START + 219;
    public static final int BT_SRV_MGR_BROWSE_RESUBSCRIBE_RUNNABLE
            = BT_SRV_HEADER_ID_START + 220;
    public static final int BT_SRV_MGR_GET_CAT_LIST_ITMS_BK_ID
            = BT_SRV_HEADER_ID_START + 221;
    public static final int BT_SRV_MGR_HNL_RESUB_LST
            = BT_SRV_HEADER_ID_START + 222;
    public static final int BT_SRV_MGR_HNL_RESUB_LST_FND
            = BT_SRV_HEADER_ID_START + 223;
    public static final int  BT_SRV_MGR_NTFY_NO_BRW_ITM_FOUND_RESUB
            = BT_SRV_HEADER_ID_START + 224;
    public static final int BT_SRV_MGR_PLY_USNG_CNXT_UNSUB
            = BT_SRV_HEADER_ID_START + 225;
    public static final int  BT_SRV_MGR_GT_BT_BRW_LT_COMP_STS
            = BT_SRV_HEADER_ID_START + 226;
    public static final int  BT_SRV_MGR_UN_SUB_UN_SUB_BACK_STACK_IDS
            = BT_SRV_HEADER_ID_START + 227;
    public static final int  BT_SRV_MGR_UN_SUB_RESUB_LST
            = BT_SRV_HEADER_ID_START + 228;
    public static final int BT_SRV_MGR_GT_CRT_SLT_ITM_PSN
            = BT_SRV_HEADER_ID_START + 229;
    public static final int BT_SRV_MGR_STR_SLT_ITM_PSN
            = BT_SRV_HEADER_ID_START + 230;
    public static final int BT_SRV_MGR_STR_SLT_BSE_ITM_PSN
            = BT_SRV_HEADER_ID_START + 231;
    public static final int BT_SRV_MGR_FETCH_CAT_ITMS_RESUB_LST
            = BT_SRV_HEADER_ID_START + 232;
    public static final int BT_SRV_MGR_INITIATE_BKWARD_BRW_BK_SUB_IDS
            = BT_SRV_HEADER_ID_START + 233;
    public static final int BT_SRV_MGR_GET_CAT_LIST_ITMS_BRW_FLR_NULL
            = BT_SRV_HEADER_ID_START + 234;
    public static final int BT_SRV_MGR_UN_SUBSCRB_BASE_PARENT_ID
            = BT_SRV_HEADER_ID_START + 235;
    public static final int BT_SRV_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE
            = BT_SRV_HEADER_ID_START + 236;
    public static final int BT_SRV_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE_EXCP
            = BT_SRV_HEADER_ID_START + 237;
    public static final int BT_SRV_MGR_BROWSE_NOITEM
            = BT_SRV_HEADER_ID_START + 238;
    public static final int BT_SRV_MGR_SET_SHUFFLE_STATUS_SETTINGS_EXCEPTION
            = BT_SRV_HEADER_ID_START + 239;
    public static final int BT_SRV_MGR_SET_REPEAT_STATUS_SETTINGS_EXCEPTION
            = BT_SRV_HEADER_ID_START + 240;
    public static final int BT_SRV_LISTNR_SHUFFLE_STATUS_SETTINGS_EXCEPTION
            = BT_SRV_HEADER_ID_START + 241;
    public static final int BT_SRV_LISTNR_REPEAT_STATUS_SETTINGS_EXCEPTION
            = BT_SRV_HEADER_ID_START + 242;
    public static final int BT_SRV_MGR_RUNNABLE_SEEK_STATE
            = BT_SRV_HEADER_ID_START + 243;
    public static final int BT_SRV_MGR_HANDLE_MSG_SEEK_STATE
            = BT_SRV_HEADER_ID_START + 244;
    public static final int BT_SRV_LISTNR_PL_BK_CHNGD_CURNT_TIME_INVALID
            = BT_SRV_HEADER_ID_START + 245;
    public static final int BT_SRV_DEV_MGR_RECONNECTION_RECEIVED
            = BT_SRV_HEADER_ID_START + 246;
    public static final int BT_SRV_LISTNR_RECEIVER_ACT_DVC_CHNGD
            = BT_SRV_HEADER_ID_START + 247;
    public static final int BT_SRV_LISTNR_RECEIVER_ACT_DVC_CHNGD_ID
            = BT_SRV_HEADER_ID_START + 248;
    public static final int BT_SRV_DEV_MGR_GET_ACTV_DEV_ID
            = BT_SRV_HEADER_ID_START + 249;
    public static final int BT_SRV_LISTNR_RECEIVER_ACT_DVC_CHNGD_SAME
            = BT_SRV_HEADER_ID_START + 250;
    public static final int BT_SRV_NOTIFY_ACTIVE_DEVICE_CHANGE
            = BT_SRV_HEADER_ID_START + 251;
    public static final int BT_SRV_MGR_INITIATE_BASE_CAT_BRW_SUBSCRB_ID_NULL
            = BT_SRV_HEADER_ID_START + 252;

    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    private BtServiceLogIds() {
    }
}
