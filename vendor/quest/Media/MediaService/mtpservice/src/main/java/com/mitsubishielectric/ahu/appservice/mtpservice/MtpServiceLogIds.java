/**
 * @file        MtpServiceLogIds.java
 * @brief       This class is for saving Log IDs for MTP Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

/**
 * @brief This class is for saving Log IDs for MTP Service
 */
public class MtpServiceLogIds {
    /**
     * Log dog Id from 3001 to 4000 is reserved for MTP Service
     */
    private static final int MTP_SRV_HEADER_ID_START = 3000;

    /**
     * Log id for MtpService classes defined here
     */
    public static final int MTP_SRV_ON_CREATE
            = MTP_SRV_HEADER_ID_START + 1;
    public static final int MTP_SRV_ON_START_CMD
            = MTP_SRV_HEADER_ID_START + 2;
    public static final int MTP_SRV_ON_BIND
            = MTP_SRV_HEADER_ID_START + 3;
    public static final int MTP_SRV_CLBK_REG_ASYNC_CONNECTION
            = MTP_SRV_HEADER_ID_START + 4;
    public static final int MTP_SRV_CLBK_UNREG_ASYNC_CONNECTION
            = MTP_SRV_HEADER_ID_START + 5;
    public static final int MTP_SRV_DEV_MGR_ON_CONNECTED
            = MTP_SRV_HEADER_ID_START + 6;
    public static final int MTP_SRV_DEV_MGR_USB_SOURCE_CHANGED
            = MTP_SRV_HEADER_ID_START + 7;
    public static final int MTP_SRV_NOTIFY_SEEK_CHANGE
            = MTP_SRV_HEADER_ID_START + 8;
    public static final int MTP_SRV_NOTIFY_PLAY_STATUS
            = MTP_SRV_HEADER_ID_START + 9;
    public static final int MTP_SRV_NOTIFY_ERROR
            = MTP_SRV_HEADER_ID_START + 10;
    public static final int MTP_SRV_NOTIFY_SHUFFLE_STATUS
            = MTP_SRV_HEADER_ID_START + 11;
    public static final int MTP_SRV_NOTIFY_REPEAT_STATUS
            = MTP_SRV_HEADER_ID_START + 12;
    public static final int MTP_SRV_NOTIFY_INDEXING_STATUS
            = MTP_SRV_HEADER_ID_START + 13;
    public static final int MTP_SRV_NOTIFY_TRK_CHNG_TRK_INFO_METADATA
            = MTP_SRV_HEADER_ID_START + 14;
    public static final int MTP_SRV_NOTIFY_CTGRY_LIST_ITMS_BRW_ITMS
            = MTP_SRV_HEADER_ID_START + 15;
    public static final int MTP_SRV_NOTIFY_FLDR_LIST_ITMS_BRW_ITEMS
            = MTP_SRV_HEADER_ID_START + 16;
    public static final int MTP_SRV_NOTIFY_MTP_DEVICE_CONNECTION
            = MTP_SRV_HEADER_ID_START + 17;
    public static final int MTP_SRV_MGR_CONNECTED_ISINITPLAYER_AND_ISINITBROWSE
            = MTP_SRV_HEADER_ID_START + 18;
    public static final int MTP_SRV_MGR_USB_SRC_CHNGD
            = MTP_SRV_HEADER_ID_START + 19;
    public static final int MTP_SRV_CLNT_ON_CONNECTED_CLBK
            = MTP_SRV_HEADER_ID_START + 20;
    public static final int MTP_SRV_CLNT_ON_CONNECTION_SUSPND_CLBK
            = MTP_SRV_HEADER_ID_START + 21;
    public static final int MTP_SRV_CLNT_ON_CONNECTION_FAILED_CLBK
            = MTP_SRV_HEADER_ID_START + 22;
    public static final int MTP_SRV_CLNT_INIT_MTP_SRV_SUBSCRB_DEV_ID
            = MTP_SRV_HEADER_ID_START + 23;
    public static final int MTP_SRV_CLNT_SETUP_MEDIA_CNTRLR_REMOTE_EXCEP
            = MTP_SRV_HEADER_ID_START + 24;
    public static final int MTP_SRV_CLNT_PAUSE_CALLED
            = MTP_SRV_HEADER_ID_START + 25;
    public static final int MTP_SRV_CLNT_SKIP_TO_NEXT_CALLED
            = MTP_SRV_HEADER_ID_START + 26;
    public static final int MTP_SRV_CLNT_SKIP_TO_PREVIOUS_CALLED
            = MTP_SRV_HEADER_ID_START + 27;
    public static final int MTP_SRV_CLNT_INVLD_SKIP_DIRECTION
            = MTP_SRV_HEADER_ID_START + 28;
    public static final int MTP_SRV_CLNT_SEEK_FASTFORWARD
            = MTP_SRV_HEADER_ID_START + 29;
    public static final int MTP_SRV_CLNT_SEEK_REWIND
            = MTP_SRV_HEADER_ID_START + 30;
    public static final int MTP_SRV_CLNT_SEEK_STOP
            = MTP_SRV_HEADER_ID_START + 31;
    public static final int MTP_SRV_CLNT_BEFORE_SET_SHUFFLE_STATUS_AND_SHUFFLE_MOD
            = MTP_SRV_HEADER_ID_START + 32;
    public static final int MTP_SRV_CLNT_AFTER_SET_SHUFFLE_MOD
            = MTP_SRV_HEADER_ID_START + 33;
    public static final int MTP_SRV_CLNT_BEFORE_SET_REPEAT_STATUS_AND_REPEAT_MOD
            = MTP_SRV_HEADER_ID_START + 34;
    public static final int MTP_SRV_CLNT_AFTER_SET_REPEAT_MODE
            = MTP_SRV_HEADER_ID_START + 35;
    public static final int MTP_SRV_CLNT_GET_SHUFFLE_STATUS
            = MTP_SRV_HEADER_ID_START + 36;
    public static final int MTP_SRV_CLNT_GET_REPEAT_STATUS
            = MTP_SRV_HEADER_ID_START + 37;
    public static final int MTP_SRV_CLNT_GET_PLAY_STATUS
            = MTP_SRV_HEADER_ID_START + 38;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SUBSCRBD_PARENT_ID
            = MTP_SRV_HEADER_ID_START + 39;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SUBSCRBD_ROOT_ITEM
            = MTP_SRV_HEADER_ID_START + 40;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SUBSCRBD_ITEM_ID
            = MTP_SRV_HEADER_ID_START + 41;
    public static final int MTP_SRV_CLNT_GET_FLDR_ITMS_SUBSCRBD_PARENT_ID
            = MTP_SRV_HEADER_ID_START + 42;
    public static final int MTP_SRV_CLNT_GET_FLDR_ITMS_SUBSCRBD_ROOT_ITM
            = MTP_SRV_HEADER_ID_START + 43;
    public static final int MTP_SRV_CLNT_GET_FLDR_ITMS_SUBSCRBD_ITM_ID
            = MTP_SRV_HEADER_ID_START + 44;
    public static final int MTP_SRV_CLNT_START_PLAYBACK_SEQ_SUBSCRB_DEV_ID
            = MTP_SRV_HEADER_ID_START + 45;
    public static final int MTP_SRV_CLNT_START_PLAYBACK_SEQ
            = MTP_SRV_HEADER_ID_START + 46;
    public static final int MTP_SRV_CLNT_SUBSCRBD_SONGS
            = MTP_SRV_HEADER_ID_START + 47;
    public static final int MTP_SRV_CLNT_PLAY_FROM_MEDIA_ID
            = MTP_SRV_HEADER_ID_START + 48;
    public static final int MTP_SRV_CLNT_GET_ERR_STATUS_CODE
            = MTP_SRV_HEADER_ID_START + 49;
    public static final int MTP_SRV_CLNT_GET_ERR_STATUS
            = MTP_SRV_HEADER_ID_START + 50;
    public static final int MTP_SRV_CLNT_GET_ALBUM_ART_PATH
            = MTP_SRV_HEADER_ID_START + 51;
    public static final int MTP_SRV_CLNT_SAVE_IMG_CREATING_NEW_DIR
            = MTP_SRV_HEADER_ID_START + 52;
    public static final int MTP_SRV_CLNT_SAVE_IMAGE_ERROR_CREATING_LOW_BITMAP
            = MTP_SRV_HEADER_ID_START + 53;
    public static final int MTP_SRV_CLNT_SAVE_IMG_FILE_NOT_FOUND_EXCEP
            = MTP_SRV_HEADER_ID_START + 54;
    public static final int MTP_SRV_CLNT_SAVE_IMG_IO_EXCEP
            = MTP_SRV_HEADER_ID_START + 55;
    public static final int MTP_SRV_CLNT_SAVE_IMG_ALBUM_ART_PATH
            = MTP_SRV_HEADER_ID_START + 56;
    public static final int MTP_SRV_CLNT_SAVE_IMG_ERR_CREATING_BITMAP
            = MTP_SRV_HEADER_ID_START + 57;
    public static final int MTP_SRV_CLNT_GET_SEARCH_ITM_SIZE
            = MTP_SRV_HEADER_ID_START + 58;
    public static final int MTP_SRV_CLNT_SUBSCRB_FOR_ID_PARENT_ID
            = MTP_SRV_HEADER_ID_START + 59;
    public static final int MTP_SRV_CLNT_SUBSCRB_FOR_ID_BUNDLE
            = MTP_SRV_HEADER_ID_START + 60;
    public static final int MTP_SRV_CLNT_REMOVED_DEV_FROM_PORT
            = MTP_SRV_HEADER_ID_START + 61;
    public static final int MTP_SRV_CLNT_SCN_COMPLETE_STATUS
            = MTP_SRV_HEADER_ID_START + 62;
    public static final int MTP_SRV_CLNT_USB_SRC_CHANGED_NEW_SRC_AND_LAST_SRC
            = MTP_SRV_HEADER_ID_START + 63;
    public static final int MTP_SRV_CLNT_ALBUM_ART_LIMIT
            = MTP_SRV_HEADER_ID_START + 64;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_PARENT_ID
            = MTP_SRV_HEADER_ID_START + 65;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_LIST_SIZE
            = MTP_SRV_HEADER_ID_START + 66;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_ITMS
            = MTP_SRV_HEADER_ID_START + 67;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_DEV_ID
            = MTP_SRV_HEADER_ID_START + 68;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_PORT_DETAILS
            = MTP_SRV_HEADER_ID_START + 69;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_CURRENT_SRC
            = MTP_SRV_HEADER_ID_START + 70;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_SET_DEV_ID
            = MTP_SRV_HEADER_ID_START + 71;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_SUBSCRBD_PLBK_STARTUP
            = MTP_SRV_HEADER_ID_START + 72;
    public static final int MTP_SRV_BRW_CLBK_PARSE_BRW_LIST_ITMS_PARENT_ID
            = MTP_SRV_HEADER_ID_START + 73;
    public static final int MTP_SRV_BRW_CLBK_PARSE_BRW_LIST_ITMS_ITEM_TYPE
            = MTP_SRV_HEADER_ID_START + 74;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_PLBK_STATE_CHNGD_CLBK
            = MTP_SRV_HEADER_ID_START + 75;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_NULL
            = MTP_SRV_HEADER_ID_START + 76;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_METADATA_SAME
            = MTP_SRV_HEADER_ID_START + 77;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_SESSION_DSTRYD_CLBK
            = MTP_SRV_HEADER_ID_START + 78;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_SHUFFLE_MOD_CHNGD_CLBK
            = MTP_SRV_HEADER_ID_START + 79;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_REPT_MOD_CHNGD_CLBK
            = MTP_SRV_HEADER_ID_START + 80;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_CLBK
            = MTP_SRV_HEADER_ID_START + 81;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_ACTION_CNT
            = MTP_SRV_HEADER_ID_START + 82;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_ACTION
            = MTP_SRV_HEADER_ID_START + 83;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_TYPE_CNT
            = MTP_SRV_HEADER_ID_START + 84;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_TYPE
            = MTP_SRV_HEADER_ID_START + 85;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_NOTIFICATION_TYPE_CNT
            = MTP_SRV_HEADER_ID_START + 86;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_NOTIFICATION_TYPE
            = MTP_SRV_HEADER_ID_START + 87;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_NAME
            = MTP_SRV_HEADER_ID_START + 88;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_DATA
            = MTP_SRV_HEADER_ID_START + 89;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEV_PORT_NUM
            = MTP_SRV_HEADER_ID_START + 90;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEVICE_PORT_SRC
            = MTP_SRV_HEADER_ID_START + 91;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SHUFFLE_MOD_CHNGD
            = MTP_SRV_HEADER_ID_START + 92;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_REPT_MOD_CHNGD
            = MTP_SRV_HEADER_ID_START + 93;
    public static final int MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE
            = MTP_SRV_HEADER_ID_START + 94;
    public static final int MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE_CRNT_PL_STATUS
            = MTP_SRV_HEADER_ID_START + 95;
    public static final int MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE_CRNT_TIME
            = MTP_SRV_HEADER_ID_START + 96;
    public static final int MTP_SRV_MEDIA_CNTRLR_UPDATE_PLBK_STATE_INVLD
            = MTP_SRV_HEADER_ID_START + 97;
    public static final int MTP_SRV_MEDIA_CNTRLR_GET_CRNT_TRACK_INFO_CRNT_TRACK_INFO
            = MTP_SRV_HEADER_ID_START + 98;
    public static final int MTP_SRV_MEDIA_CNTRLR_SET_LAST_CONNECTION_STATUS
            = MTP_SRV_HEADER_ID_START + 99;
    public static final int MTP_SRV_SEARCH_CLBK_ON_SEARCH_RESULT_QUERY
            = MTP_SRV_HEADER_ID_START + 100;
    public static final int MTP_SRV_SEARCH_CLBK_ON_SEARCH_RESULT_LIST_SIZE
            = MTP_SRV_HEADER_ID_START + 101;
    public static final int MTP_SRV_SEARCH_CLBK_ON_SEARCH_RESULT_PARSE_LIST_ITMS_PARENT_ID
            = MTP_SRV_HEADER_ID_START + 102;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_SEND_PLAY_DEV_CMD
            = MTP_SRV_HEADER_ID_START + 103;
    public static final int MTP_SRV_CLNT_SEND_PLAY_DEVICE_CMD
            = MTP_SRV_HEADER_ID_START + 104;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_CURRENT_DEV_ID
            = MTP_SRV_HEADER_ID_START + 105;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_SUBSCRIBED_DEV_ID_FROM_CLIENT
            = MTP_SRV_HEADER_ID_START + 106;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_SUBSCRIBED_FOR_BROWSE
            = MTP_SRV_HEADER_ID_START + 107;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_SND_ABC_INDEX_TABLE
            = MTP_SRV_HEADER_ID_START + 108;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_PLBK_STATE_CHNGD_CLBK_ERROR
            = MTP_SRV_HEADER_ID_START + 109;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_STOPPED
            = MTP_SRV_HEADER_ID_START + 110;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_TRACK_INFO
            = MTP_SRV_HEADER_ID_START + 111;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEVICE_DISCONNECTION
            = MTP_SRV_HEADER_ID_START + 112;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SCAN_STARTED
            = MTP_SRV_HEADER_ID_START + 113;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_NO_FILES
            = MTP_SRV_HEADER_ID_START + 114;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SCAN_COMPLETED
            = MTP_SRV_HEADER_ID_START + 115;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_PLAYABLE_ITEM_FOUND
            = MTP_SRV_HEADER_ID_START + 116;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_RESUME_PLAY_FAILED
            = MTP_SRV_HEADER_ID_START + 117;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_LIST_SIZE
            = MTP_SRV_HEADER_ID_START + 118;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_ABC_INDEX
            = MTP_SRV_HEADER_ID_START + 119;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_SMART_SEARCH
            = MTP_SRV_HEADER_ID_START + 120;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_QUEUE_CHANGED
            = MTP_SRV_HEADER_ID_START + 121;
    public static final int MTP_SRV_CLNT_PAUSE_CALLED_FOR_STOP
            = MTP_SRV_HEADER_ID_START + 122;
    public static final int MTP_SRV_CLNT_JUMP_TO_TIME_POSITION
            = MTP_SRV_HEADER_ID_START + 123;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_BROWSE
            = MTP_SRV_HEADER_ID_START + 124;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_SEARCH
            = MTP_SRV_HEADER_ID_START + 125;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_FOLDER_BROWSE
            = MTP_SRV_HEADER_ID_START + 126;
    public static final int MTP_SRV_CLNT_USB_SRC_CHANGED_SUBSCRIBED_FOR_ROOT
            = MTP_SRV_HEADER_ID_START + 127;
    public static final int MTP_SRV_CLNT_GET_CURR_TRACK_LIST_SIZE
            = MTP_SRV_HEADER_ID_START + 128;
    public static final int MTP_SRV_CLNT_GET_CURR_TRACK_LIST_ITEMS
            = MTP_SRV_HEADER_ID_START + 129;
    public static final int MTP_SRV_CLNT_GET_CURR_TRACK_LIST_NOTIFY_ITEMS
            = MTP_SRV_HEADER_ID_START + 130;
    public static final int MTP_SRV_CLNT_SEND_PLAY_DEVICE_CUST_ACTION
            = MTP_SRV_HEADER_ID_START + 131;
    public static final int MTP_SRV_CLNT_SEND_PLAY_DEVICE_SET_DEV_ID
            = MTP_SRV_HEADER_ID_START + 132;
    public static final int MTP_SRV_MEDIA_CNTRLR_DEVICE_SCAN_COMPLETED
            = MTP_SRV_HEADER_ID_START + 133;
    public static final int MTP_SRV_MEDIA_CNTRLR_RESUME_PLAYBACK_FAILED
            = MTP_SRV_HEADER_ID_START + 134;
    public static final int MTP_SRV_CLNT_PLAY_FROM_MED_ID
            = MTP_SRV_HEADER_ID_START + 135;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_METADATA_CHNGD_CLBK_NOT_NULL
            = MTP_SRV_HEADER_ID_START + 136;
    public static final int MTP_SRV_CLNT_USB_SRC_CHANGED_PLAYBACK_STARTED
            = MTP_SRV_HEADER_ID_START + 137;
    public static final int MTP_SRV_CLNT_USB_SRC_CHANGED_CMD_SEND
            = MTP_SRV_HEADER_ID_START + 138;
    public static final int MTP_SRV_CLNT_USB_SRC_CHANGED_SCAN_CMPLTD
            = MTP_SRV_HEADER_ID_START + 139;
    public static final int MTP_SRV_CLNT_SEARCH_HANDLER_HNDL_MSG_CHAR_SEARCH
            = MTP_SRV_HEADER_ID_START + 140;
    public static final int MTP_SRV_CLNT_SEARCH_HANDLER_HNDL_MSG_CHAR_SEARCH_COMPAT_NULL
            = MTP_SRV_HEADER_ID_START + 141;
    public static final int MTP_SRV_CLNT_ITMS_QRY_HANDLER_BROWSE_LIST_SIZE
            = MTP_SRV_HEADER_ID_START + 142;
    public static final int MTP_SRV_CLNT_ITMS_QRY_HANDLER_SMART_SEARCH
            = MTP_SRV_HEADER_ID_START + 143;
    public static final int MTP_SRV_CLNT_ITMS_QRY_HANDLER_BROWSE_COMPAT_NULL
            = MTP_SRV_HEADER_ID_START + 144;
    public static final int MTP_SRV_CLNT_ITMS_QRY_HANDLER_SONG_SUBSCRPTN
            = MTP_SRV_HEADER_ID_START + 145;
    public static final int MTP_SRV_CLNT_ITMS_QRY_HANDLER_FOLDER_SEARCH
            = MTP_SRV_HEADER_ID_START + 146;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_FOR_FOLDER_SEARCH
            = MTP_SRV_HEADER_ID_START + 147;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_INITIATE_SUBSCRIPTION
            = MTP_SRV_HEADER_ID_START + 148;
    public static final int INITIATE_SUBSCRIPTION_ITEM_PRESENT
            = MTP_SRV_HEADER_ID_START + 149;
    public static final int MTP_SRV_SET_CRNT_BRWS_LIST
            = MTP_SRV_HEADER_ID_START + 150;
    public static final int MTP_SRV_SET_CRNT_BRWS_LIST_INITIAL_LIST
            = MTP_SRV_HEADER_ID_START + 151;
    public static final int MTP_SRV_SET_CRNT_BRWS_LIST_INCREMNT
            = MTP_SRV_HEADER_ID_START + 152;
    public static final int MTP_SRV_SET_CTGRY_SIZE_EQUALS_LIST_SIZE
            = MTP_SRV_HEADER_ID_START + 153;
    public static final int MTP_SRV_SET_CTGRY_SIZE_EXPECTD_RESP_CNT
            = MTP_SRV_HEADER_ID_START + 154;
    public static final int MTP_SRV_SET_CTGRY_SIZE_SKIP_NOTIF
            = MTP_SRV_HEADER_ID_START + 155;
    public static final int MTP_SRV_SET_CTGRY_SIZE_PRE_INIT_NOTIF
            = MTP_SRV_HEADER_ID_START + 156;
    public static final int MTP_SRV_SET_CTGRY_SIZE_UNEXPECTED_NOTIF
            = MTP_SRV_HEADER_ID_START + 157;
    public static final int MTP_SRV_CLNT_ITMS_QRY_HANDLER_CUSTOM_ACTION_FOR_PLAY_LIST
            = MTP_SRV_HEADER_ID_START + 158;
    public static final int MTP_SRV_CLNT_IS_NOT_CURRENT_PLAY_LIST
            = MTP_SRV_HEADER_ID_START + 159;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_RESOURCE_NOT_AVAILABLE
            = MTP_SRV_HEADER_ID_START + 160;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEVICE_DISCONNECTION_DEV_EXISTS
            = MTP_SRV_HEADER_ID_START + 161;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_SEARCH_LIST_EMPTY
            = MTP_SRV_HEADER_ID_START + 162;
    public static final int MTP_SRV_CLNT_GET_CTGRY_LIST_ITEMS_BROWSE_LIST_EMPTY
            = MTP_SRV_HEADER_ID_START + 163;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_PLBK_STATE_CHNGD_ERROR_STATUS
            = MTP_SRV_HEADER_ID_START + 164;
    public static final int MTP_SRV_CLNT_GET_ERROR_STATUS
            = MTP_SRV_HEADER_ID_START + 165;
    public static final int MEDIA_SRV_MTP_MGR_FILE_READING_ERROR_TIMER_STARTED
            = MTP_SRV_HEADER_ID_START + 166;
    public static final int MEDIA_SRV_MTP_MGR_FILE_READING_ERROR_TIMER_TIMEOUT
            = MTP_SRV_HEADER_ID_START + 167;
    public static final int MTP_SRV_CLNT_SAVE_IMG_CREATING_NEW_FILE
            = MTP_SRV_HEADER_ID_START + 168;
    public static final int MTP_SRV_CLNT_VCONFIG_VEHICLE_LINE_CONFIGURATION
            = MTP_SRV_HEADER_ID_START + 169;
    public static final int MTP_SRV_CLNT_MGR_UPDT_PORT_LIST
            = MTP_SRV_HEADER_ID_START + 170;
    public static final int MTP_SRV_CLNT_IS_PORT_NUM_EXIST
            = MTP_SRV_HEADER_ID_START + 171;
    public static final int MTP_SRV_CLNT_IS_PORT_LIST_EMPTY
            = MTP_SRV_HEADER_ID_START + 172;
    public static final int MTP_SRV_CLNT_IS_PORT_LIST_NOT_EMPTY
            = MTP_SRV_HEADER_ID_START + 173;
    public static final int MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_PORT
            = MTP_SRV_HEADER_ID_START + 174;
    public static final int MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEV_INFO
            = MTP_SRV_HEADER_ID_START + 175;
    public static final int MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_SRC_TYPE
            = MTP_SRV_HEADER_ID_START + 176;
    public static final int MTP_SRV_MED_CONN_MGR_INIT
            = MTP_SRV_HEADER_ID_START + 177;
    public static final int MTP_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEVICE_LIST
            = MTP_SRV_HEADER_ID_START + 178;
    public static final int MTP_SRV_REG_ESM_SRV_MNGR
            = MTP_SRV_HEADER_ID_START + 179;
    public static final int MTP_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA
            = MTP_SRV_HEADER_ID_START + 180;
    public static final int MTP_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL
            = MTP_SRV_HEADER_ID_START + 181;
    public static final int MTP_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL
            = MTP_SRV_HEADER_ID_START + 182;
    public static final int MTP_SRV_BIND_ESM_SRV_MNGR
            = MTP_SRV_HEADER_ID_START + 183;
    public static final int MTP_SRV_ON_REG_ESM_SRV_MNGR
            = MTP_SRV_HEADER_ID_START + 184;
    public static final int MTP_SRV_REG_OR_BIND_ESM
            = MTP_SRV_HEADER_ID_START + 185;
    public static final int MTP_SRV_REG_OR_BIND_ESM_REG_STATUS
            = MTP_SRV_HEADER_ID_START + 186;
    public static final int MTP_SRV_FW_SRV_CRASH_RCVD_FOR_CMS
            = MTP_SRV_HEADER_ID_START + 187;
    public static final int MTP_SRV_MED_CONN_MGR_GET_SRC_FROM_VEH_CNFG
            = MTP_SRV_HEADER_ID_START + 188;
    public static final int MTP_SRV_MGR_USB_SRC_CHNGD_PORT_ID
            = MTP_SRV_HEADER_ID_START + 189;
    public static final int MTP_SRV_CLNT_USB_SRC_CHANGED_NEW_PORT_ID
            = MTP_SRV_HEADER_ID_START + 190;
    public static final int MTP_SRV_MEDIA_CNTRLR_ON_EXTRAS_CHNGD_DEF_NOTIFICATION_TYPE
            = MTP_SRV_HEADER_ID_START + 191;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_MHD_LIST
            = MTP_SRV_HEADER_ID_START + 192;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_HUB_LIST
            = MTP_SRV_HEADER_ID_START + 193;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_DVC_LIST
            = MTP_SRV_HEADER_ID_START + 194;
    public static final int MEDIA_MTP_SRV_MED_CONN_MGR_EXPECTED_HUB_RECEIVED
            = MTP_SRV_HEADER_ID_START + 195;
    public static final int MEDIA_MTP_SRV_MED_CONN_MGR_HUB_INFO
            = MTP_SRV_HEADER_ID_START + 196;
    public static final int MEDIA_MTP_SRV_MED_CONN_MGR_HUB_TYPE
            = MTP_SRV_HEADER_ID_START + 197;
    public static final int MTP_SRV_MED_CONN_MGR_GET_SRC_USB1
            = MTP_SRV_HEADER_ID_START + 199;
    public static final int MTP_SRV_MED_CONN_MGR_GET_SRC_USB2
            = MTP_SRV_HEADER_ID_START + 200;
    public static final int MTP_SRV_MED_CONN_MGR_INIT_CMS_BIND
            = MTP_SRV_HEADER_ID_START + 201;
    public static final int MTP_SRV_MED_CONN_MGR_UPDT_USB_PORT_LIST
            = MTP_SRV_HEADER_ID_START + 202;
    public static final int MTP_SRV_BRW_CLBK_ON_CHLDRN_LOADED_FULL_LIST_SIZE
            = MTP_SRV_HEADER_ID_START + 203;
    public static final int MTP_SRV_SET_CRNT_BRWS_LIST_LIST_SIZE_NOT_RECEIVED
            = MTP_SRV_HEADER_ID_START + 204;

    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    private MtpServiceLogIds() {
    }
}
