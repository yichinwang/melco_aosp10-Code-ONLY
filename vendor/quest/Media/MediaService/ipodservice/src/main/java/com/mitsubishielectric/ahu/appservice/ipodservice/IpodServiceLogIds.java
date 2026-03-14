/**
 * @file        IpodServiceLogIds.java
 * @brief       This class is for saving Log IDs for IPOD Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

/**
 * @brief This class is for saving Log IDs for IPOD Service
 */
public class IpodServiceLogIds {
    /**
     * Log dog Id from 4001 to 5000 is reserved for MTP Service
     */
    private static final int IPOD_SRV_HEADER_ID_START = 4000;

    /**
     * Log dog Id from 16001 to 17000 is reserved for IPOD Service
     */
    private static final int IPOD_SRV_SR22_HEADER_ID_START = 16000;

    /**
     * Log Id for IpodService classes start here
     */
    public static final int IPOD_SRV_MGR_CONNECTED
            = IPOD_SRV_HEADER_ID_START + 1;
    public static final int IPOD_SRV_MGR_DISCONNECTED
            = IPOD_SRV_HEADER_ID_START + 2;
    public static final int IPOD_SRV_MGR_SELECT_IPOD_SUCCESS
            = IPOD_SRV_HEADER_ID_START + 3;
    public static final int IPOD_SRV_MGR_SELECT_IPOD_ERROR
            = IPOD_SRV_HEADER_ID_START + 4;
    public static final int IPOD_SRV_PLYR_MGR_PL_STATUS_DEFAULT
            = IPOD_SRV_HEADER_ID_START + 5;
    public static final int IPOD_SRV_PLYR_MGR_PL_COVER_ART_PATH
            = IPOD_SRV_HEADER_ID_START + 6;
    public static final int IPOD_SRV_PLYR_MGR_FINISHED_PROGRESS_FILTERING
            = IPOD_SRV_HEADER_ID_START + 7;
    public static final int IPOD_SRV_PLYR_MGR_SEEK_MEDIA_DEFAULT_CASE
            = IPOD_SRV_HEADER_ID_START + 8;
    public static final int IPOD_SRV_PLYR_MGR_CRNT_DURATION_AND_TRK_MS_OFFSET
            = IPOD_SRV_HEADER_ID_START + 9;
    public static final int IPOD_SRV_PLYR_MGR_MEDIA_PROGRESS_OTHER_THAN_ONE_OR_HUNDRED
            = IPOD_SRV_HEADER_ID_START + 10;
    public static final int IPOD_SRV_PLYR_MGR_CRNT_TRK_AND_TOTAL_TRKS
            = IPOD_SRV_HEADER_ID_START + 11;
    public static final int IPOD_SRV_PLYR_MGR_MAP_TO_MEDIA_PL_STATUS_DEFAULT_CASE
            = IPOD_SRV_HEADER_ID_START + 12;
    public static final int IPOD_SRV_PLYR_MGR_MAP_TO_MEDIA_PL_STATUS_MAPPED_PL_STATUS
            = IPOD_SRV_HEADER_ID_START + 13;
    public static final int IPOD_SRV_PLYR_MGR_MAP_TO_IPOD_ERR_DEFAULT_CASE
            = IPOD_SRV_HEADER_ID_START + 14;
    public static final int IPOD_SRV_PLYR_MGR_MAP_TO_IPOD_ERR_STATUS
            = IPOD_SRV_HEADER_ID_START + 15;
    public static final int IPOD_SRV_DEV_MGR_DEV_CONNECTION_STATUS_UPDATED
            = IPOD_SRV_HEADER_ID_START + 16;
    public static final int IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_DEV_ID
            = IPOD_SRV_HEADER_ID_START + 17;
    public static final int IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_DEV_NAME
            = IPOD_SRV_HEADER_ID_START + 18;
    public static final int IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_PORT
            = IPOD_SRV_HEADER_ID_START + 19;
    public static final int IPOD_SRV_DEV_MGR_ON_CONNECT_STATUS_CHNGD_SERIAL_NO
            = IPOD_SRV_HEADER_ID_START + 20;
    public static final int IPOD_SRV_DEV_MGR_SELECT_IPOD_SRC_DEV_ID
            = IPOD_SRV_HEADER_ID_START + 21;
    public static final int IPOD_SRV_DEV_MGR_DEV_LIST_NULL
            = IPOD_SRV_HEADER_ID_START + 22;
    public static final int IPOD_SRV_BRW_MGR_BREADCRUMB_JUMP_ALREADY_CARRIED_OUT
            = IPOD_SRV_HEADER_ID_START + 23;
    public static final int IPOD_SRV_BRW_MGR_FORWARD_BRW_INDEX_AND_SIZE
            = IPOD_SRV_HEADER_ID_START + 24;
    public static final int IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_BREADCRUMB_JUMP
            = IPOD_SRV_HEADER_ID_START + 25;
    public static final int IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_ITM_ID
            = IPOD_SRV_HEADER_ID_START + 26;
    public static final int IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_BREADCRUMB_JUMP_IDENTIFIED
            = IPOD_SRV_HEADER_ID_START + 27;
    public static final int IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_BREADCRUMB_JUMP_SIZE
            = IPOD_SRV_HEADER_ID_START + 28;
    public static final int IPOD_SRV_BRW_MGR_EXIT_BRW_RESET_MEDIA
            = IPOD_SRV_HEADER_ID_START + 29;
    public static final int IPOD_SRV_BRW_MGR_GET_ABC_INDEX_TABLE_CRNT_ABC_INDEX
            = IPOD_SRV_HEADER_ID_START + 30;
    public static final int IPOD_SRV_BRW_MGR_GET_ABC_INDEX_TABLE_NUM_INDEX
            = IPOD_SRV_HEADER_ID_START + 31;
    public static final int IPOD_SRV_BRW_MGR_GET_ABC_INDEX_TABLE_ABC_JUMP_LIST
            = IPOD_SRV_HEADER_ID_START + 32;
    public static final int IPOD_SRV_BRW_MGR_GET_CTGRY_LIST_BRW_FILTER_GET_ITM_COUNT
            = IPOD_SRV_HEADER_ID_START + 33;
    public static final int IPOD_SRV_BRW_MGR_GET_CTGRY_LIST_BRW_GET_LIST
            = IPOD_SRV_HEADER_ID_START + 34;
    public static final int IPOD_SRV_BRW_MGR_GET_CTGRY_LIST_MEDIA_LIST
            = IPOD_SRV_HEADER_ID_START + 35;
    public static final int IPOD_SRV_BRW_MGR_SEARCH_DB_RECORD_STATUS
            = IPOD_SRV_HEADER_ID_START + 36;
    public static final int IPOD_SRV_BRW_MGR_SEARCH_DB_RECORD_SEARCH_STRING
            = IPOD_SRV_HEADER_ID_START + 37;
    public static final int IPOD_SRV_BRW_MGR_EXTRACT_BRW_DATA_BRW_ITM_LIST
            = IPOD_SRV_HEADER_ID_START + 38;
    public static final int IPOD_SRV_BRW_MGR_MAP_IPOD_CTGRY_DEFAULT_CASE
            = IPOD_SRV_HEADER_ID_START + 39;
    public static final int IPOD_SRV_BRW_MGR_MAP_IPOD_CTGRY_MAPPED_MEDIA_BRW_CTGRY
            = IPOD_SRV_HEADER_ID_START + 40;
    public static final int IPOD_SRV_BRW_MGR_MAP_MEDIA_CTGRY_DEFAULT_CASE
            = IPOD_SRV_HEADER_ID_START + 41;
    public static final int IPOD_SRV_BRW_MGR_MAP_MEDIA_CTGRY_MAPPED_IPOD_BRW_CTGRY
            = IPOD_SRV_HEADER_ID_START + 42;
    public static final int IPOD_SRV_BRW_MGR_GET_SEARCH_CANDIDATES_SEARCH_CANDIDATES
            = IPOD_SRV_HEADER_ID_START + 43;
    public static final int IPOD_SRV_BRW_MGR_GET_SEARCH_CANDIDATES_AVAILBLE_CHARS
            = IPOD_SRV_HEADER_ID_START + 44;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_TRK_MS_DURATION
            = IPOD_SRV_HEADER_ID_START + 45;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_CONNECTION_STATUS
            = IPOD_SRV_HEADER_ID_START + 46;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_IPOD_DEV
            = IPOD_SRV_HEADER_ID_START + 47;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_PL_STATUS
            = IPOD_SRV_HEADER_ID_START + 48;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_ARTWORK_DATA_SUCCESS_PATH
            = IPOD_SRV_HEADER_ID_START + 49;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_IPOD_ERR_NOTIFICATION
            = IPOD_SRV_HEADER_ID_START + 50;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_TRK_INFO_SUCCESS
            = IPOD_SRV_HEADER_ID_START + 51;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_SEARCH_LIST_SUCCESS
            = IPOD_SRV_HEADER_ID_START + 52;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_MEDIA_PROGRESS_UPDATE
            = IPOD_SRV_HEADER_ID_START + 53;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ARTWORK_CHNGD_PATH
            = IPOD_SRV_HEADER_ID_START + 54;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_GETTING_IPOD_JUMP_SUCCESS_LIST
            = IPOD_SRV_HEADER_ID_START + 55;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_REPEAT_MOD_CHNGD
            = IPOD_SRV_HEADER_ID_START + 56;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_TRK_MS_OFFSET_CHNGD
            = IPOD_SRV_HEADER_ID_START + 57;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_SHUFFLE_MOD_CHNGD
            = IPOD_SRV_HEADER_ID_START + 58;
    public static final int IPOD_SRV_PLYR_MGR_A2_DP_STATUS
            = IPOD_SRV_HEADER_ID_START + 59;
    public static final int IPOD_SRV_PLYR_MGR_A2_DP_USB_PORT
            = IPOD_SRV_HEADER_ID_START + 60;
    public static final int IPOD_SRV_BRW_MGR_CUR_TRACKLIST_SIZE
            = IPOD_SRV_HEADER_ID_START + 61;
    public static final int IPOD_SRV_BRW_MGR_IPOD_EVNT_TYPE
            = IPOD_SRV_HEADER_ID_START + 62;
    public static final int IPOD_SRV_BRW_MGR_IPOD_EVNT_DATA1
            = IPOD_SRV_HEADER_ID_START + 63;
    public static final int IPOD_SRV_BRW_MGR_TRK_LIST_AVAIL
            = IPOD_SRV_HEADER_ID_START + 64;
    public static final int IPOD_SRV_BRW_MGR_CUR_TRACK_NUM_CHANGED
            = IPOD_SRV_HEADER_ID_START + 65;
    public static final int IPOD_SRV_BRW_MGR_GET_TRACK_LIST_ITEMS
            = IPOD_SRV_HEADER_ID_START + 66;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_ELAPSED_TIME_CHANGED
            = IPOD_SRV_HEADER_ID_START + 67;
    public static final int IPOD_SRV_PLYR_MGR_ON_ELAPSED_TIME_CHANGED_PROGRESS_VISIBLE
            = IPOD_SRV_HEADER_ID_START + 68;
    public static final int IPOD_SRV_PLYR_MGR_GET_PL_STATUS
            = IPOD_SRV_HEADER_ID_START + 69;
    public static final int IPOD_SRV_PLYR_MGR_ON_ELAPSED_TIME_CHANGED_LAST_PROGRESS_VISIBLE
            = IPOD_SRV_HEADER_ID_START + 70;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_IPODEVENT
            = IPOD_SRV_HEADER_ID_START + 71;
    public static final int IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_CALLBACK_TYPE
            = IPOD_SRV_HEADER_ID_START + 72;
    public static final int IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_DATA1
            = IPOD_SRV_HEADER_ID_START + 73;
    public static final int IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_DATA2
            = IPOD_SRV_HEADER_ID_START + 74;
    public static final int IPOD_SRV_PLYR_MGR_ON_PLAY
            = IPOD_SRV_HEADER_ID_START + 75;
    public static final int IPOD_SRV_PLYR_MGR_ON_IPOD_EVENT_PORT
            = IPOD_SRV_HEADER_ID_START + 76;
    public static final int IPOD_SRV_PLYR_MGR_SEEK_START_SEEK
            = IPOD_SRV_HEADER_ID_START + 77;
    public static final int IPOD_SRV_PLYR_MGR_SEEK_STOP_SEEK
            = IPOD_SRV_HEADER_ID_START + 78;
    public static final int IPOD_SRV_DEV_MGR_SELECT_IPOD_SWTH_IPOD_DEV
            = IPOD_SRV_HEADER_ID_START + 79;
    public static final int IPOD_SRV_DEV_MGR_SELECT_IPOD_SWTH_IPOD_DEV_STS
            = IPOD_SRV_HEADER_ID_START + 80;
    public static final int IPOD_SRV_DEV_MGR_NTFY_CUR_TRK_LIST_PRJ
            = IPOD_SRV_HEADER_ID_START + 81;
    public static final int IPOD_SRV_DEV_MGR_FNSH_BRCST
            = IPOD_SRV_HEADER_ID_START + 82;
    public static final int IPOD_SRV_DEV_MGR_BEG_BRCST
            = IPOD_SRV_HEADER_ID_START + 83;
    public static final int IPOD_SRV_DEV_MGR_UN_RGSTR_PRO_LISTR
            = IPOD_SRV_HEADER_ID_START + 84;
    public static final int IPOD_SRV_DEV_MGR_RGSTR_PRO_LISTR
            = IPOD_SRV_HEADER_ID_START + 85;
    public static final int IPOD_SRV_DEV_MGR_NTFY_PL_CHNG_LIST_PRJ
            = IPOD_SRV_HEADER_ID_START + 86;
    public static final int IPOD_SRV_DEV_MGR_PL_FROM_BROWSE
            = IPOD_SRV_HEADER_ID_START + 87;
    public static final int IPOD_SRV_DEV_MGR_PL_FROM_CRT_LIST
            = IPOD_SRV_HEADER_ID_START + 88;
    public static final int IPOD_SRV_DEV_MGR_TRK_RUNNABLE
            = IPOD_SRV_HEADER_ID_START + 89;
    public static final int IPOD_SRV_BRW_MGR_CUR_TRACKLIST_SIZE_STRT
            = IPOD_SRV_HEADER_ID_START + 90;


    /**
     * Log Id for SR22 IpodService classes start here
     */
    public static final int IPOD_SRV_PLYR_MGR_PL_GET_CUR_MEDIA_TYPE
            = IPOD_SRV_SR22_HEADER_ID_START + 1;
    public static final int IPOD_SRV_PLYR_MGR_PL_FWD_REW_SKIP
            = IPOD_SRV_SR22_HEADER_ID_START + 2;
    public static final int IPOD_SRV_PLYR_MGR_PL_EXT_TRK_IPOD_INFO
            = IPOD_SRV_SR22_HEADER_ID_START + 3;
    public static final int IPOD_SRV_DEV_MGR_NTFY_CUR_CAT_SER_LIST_PRJ
            = IPOD_SRV_SR22_HEADER_ID_START + 4;
    public static final int IPOD_SRV_BRW_MGR_PL_EXT_TRK_IPOD_INFO
            = IPOD_SRV_SR22_HEADER_ID_START + 5;
    public static final int IPOD_SRV_BRW_MGR_NTFY_CUR_META_PRJ
            = IPOD_SRV_SR22_HEADER_ID_START + 6;
    public static final int IPOD_SRV_IAP_SRV_LISTNR_ON_APP_INFO_CHNG
            = IPOD_SRV_SR22_HEADER_ID_START + 7;
    public static final int IPOD_SRV_PLYR_MGR_PL_ON_APP_INFO_CHNG
            = IPOD_SRV_SR22_HEADER_ID_START + 8;
    public static final int IPOD_SRV_PLYR_MGR_PL_NTFY_TRK_ON_APP_INFO_CHNG
            = IPOD_SRV_SR22_HEADER_ID_START + 9;
    public static final int IPOD_SRV_RW_MGR_NTFY_INDEX_STS
            = IPOD_SRV_SR22_HEADER_ID_START + 10;
    public static final int IPOD_SRV_RW_MGR_REQ_INDEX_STS
            = IPOD_SRV_SR22_HEADER_ID_START + 11;

    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    private IpodServiceLogIds() {
    }
}
