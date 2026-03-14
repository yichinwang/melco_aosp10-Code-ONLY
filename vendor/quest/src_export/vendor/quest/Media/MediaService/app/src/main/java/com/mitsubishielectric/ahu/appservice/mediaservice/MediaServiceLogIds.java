/**
 * @file        MediaServiceLogIds.java
 * @brief       This class is for saving Log IDs for Media Service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.mediaservice;

/**
 * @brief This class is for saving Log IDs for Media Service
 */
public class MediaServiceLogIds {

    public static final int MEDIA_SRV_DAB_MGR_START = 2500;
    public static final int MEDIA_SRV_DAB_MGR_END = 2800;
    /**
     * Log dog Id from 1001 to 3000 is reserved for Media Service
     */
    private static final int MEDIA_SRV_HEADER_ID_START = 1000;

    /**
     * Log dog Id from 10001 to 15000 is reserved for SR22 Media Service
     */
    private static final int MEDIA_SRV_SR22_HEADER_ID_START = 10000;

    /**
     * Log Id for MediaService classes start here
     */
    public static final int MEDIA_SRV_MGR_AUDIO_FOCUS_SRV_TYPE_AND_ACTN
            = MEDIA_SRV_HEADER_ID_START + 1;
    public static final int MEDIA_SRV_MGR_AUDIO_FOCUS_SRC_MNGR
            = MEDIA_SRV_HEADER_ID_START + 2;
    public static final int MEDIA_SRV_MGR_AUDIO_FOCUS_NOT_HANDLED
            = MEDIA_SRV_HEADER_ID_START + 3;
    public static final int MEDIA_SRV_MGR_AUDIO_FOCUS_SRC_NOT_HANDLED
            = MEDIA_SRV_HEADER_ID_START + 4;
    public static final int MEDIA_SRV_MGR_INITIALIZE_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 5;
    public static final int MEDIA_SRV_MGR_INITIALIZE_SUCCESS_NOT_LAST_PLYD_SRC
            = MEDIA_SRV_HEADER_ID_START + 6;
    public static final int MEDIA_SRV_MGR_INITIALIZE_SUCCESS_NOT_LAST_PLYD_SRC_NOT_MATCHNG
            = MEDIA_SRV_HEADER_ID_START + 7;
    public static final int MEDIA_SRV_MGR_INITIALIZE_SUCCESS_SRV_INIT_COUNT
            = MEDIA_SRV_HEADER_ID_START + 8;
    public static final int MEDIA_SRV_MGR_DE_INITIALIZED
            = MEDIA_SRV_HEADER_ID_START + 9;
    public static final int MEDIA_SRV_MGR_DD_HANDLER
            = MEDIA_SRV_HEADER_ID_START + 10;
    public static final int MEDIA_SRV_MGR_ON_KEY_CB_KEY_VALUE_PRIORITY
            = MEDIA_SRV_HEADER_ID_START + 11;
    public static final int MEDIA_SRV_MGR_ON_KEY_CB_EXT_INPUT_KEY_NOT_HANDLED
            = MEDIA_SRV_HEADER_ID_START + 12;
    public static final int MEDIA_SRV_MGR_ON_AUDIO_MODE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 13;
    public static final int MEDIA_SRV_MGR_ON_SYSTM_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 14;
    public static final int MEDIA_SRV_MGR_ON_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 15;
    public static final int MEDIA_SRV_MGR_NOTIFY_PA_CHNG_MEDIA_SRV_NOT_READY
            = MEDIA_SRV_HEADER_ID_START + 16;
    public static final int MEDIA_SRV_MGR_INIT_PROJ_MGR_CREATD
            = MEDIA_SRV_HEADER_ID_START + 17;
    public static final int MEDIA_SRV_MGR_UNREG_CLBK_AIDL_PARAM_NOT_NULL
            = MEDIA_SRV_HEADER_ID_START + 18;
    public static final int MEDIA_SRV_MGR_SWITCH_SRC
            = MEDIA_SRV_HEADER_ID_START + 19;
    public static final int MEDIA_SRV_MGR_SAME_SRC
            = MEDIA_SRV_HEADER_ID_START + 20;
    public static final int MEDIA_SRV_MGR_GET_CRNT_SRC
            = MEDIA_SRV_HEADER_ID_START + 21;
    public static final int MEDIA_SRV_MGR_JUMP_TO_POSITN
            = MEDIA_SRV_HEADER_ID_START + 22;
    public static final int MEDIA_SRV_MGR_USB1_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 23;
    public static final int MEDIA_SRV_MGR_USB2_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 24;
    public static final int MEDIA_SRV_MGR_USB1_SERIAL_NUM_REMOVED
            = MEDIA_SRV_HEADER_ID_START + 25;
    public static final int MEDIA_SRV_MGR_USB2_SERIAL_NUM_REMOVED
            = MEDIA_SRV_HEADER_ID_START + 26;
    public static final int MEDIA_SRV_MGR_ATTACHED_DEV_INFO
            = MEDIA_SRV_HEADER_ID_START + 27;
    public static final int MEDIA_SRV_MGR_NEW_DEV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 28;
    public static final int MEDIA_SRV_MGR_DEV_ATTACHED_MEDIA_SRV_NOT_READY
            = MEDIA_SRV_HEADER_ID_START + 29;
    public static final int MEDIA_SRV_MGR_USB1_DEV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 30;
    public static final int MEDIA_SRV_MGR_USB2_DEV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 31;
    public static final int MEDIA_SRV_MGR_DETACHED_OTHR_USB_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 32;
    public static final int MEDIA_SRV_MGR_DETACHED_OTHR_USB_CONNECTN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 33;
    public static final int MEDIA_SRV_MGR_DETACHED_USB_AUTO_PLAY_STATUS
            = MEDIA_SRV_HEADER_ID_START + 34;
    public static final int MEDIA_SRV_MGR_DETACHED_OTHR_USB_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 35;
    public static final int MEDIA_SRV_MGR_DEV_DETACHED_MEDIA_SRV_NOT_READY
            = MEDIA_SRV_HEADER_ID_START + 36;
    public static final int MEDIA_SRV_MGR_CONNECTN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 37;
    public static final int MEDIA_SRV_MGR_DEV_TYPE_NOT_RECOGNISED
            = MEDIA_SRV_HEADER_ID_START + 38;
    public static final int MEDIA_SRV_MGR_SEARCH_CHARS
            = MEDIA_SRV_HEADER_ID_START + 39;
    public static final int MEDIA_SRV_MGR_TONE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 40;
    public static final int MEDIA_SRV_MGR_INVALD_CONFIRMATN_TONE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 41;
    public static final int MEDIA_SRV_MGR_INVALD_JUDGEMENT_TYPE
            = MEDIA_SRV_HEADER_ID_START + 42;
    public static final int MEDIA_SRV_MGR_GET_USB_DEV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 43;
    public static final int MEDIA_SRV_MGR_HANDLE_MUTE_MEDIA_SRV_NOT_READY
            = MEDIA_SRV_HEADER_ID_START + 44;
    public static final int MEDIA_SRV_MGR_HANDLE_MUTE_STATE
            = MEDIA_SRV_HEADER_ID_START + 45;
    public static final int MEDIA_SRV_MGR_HANDLE_MUTE_PL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 46;
    public static final int MEDIA_SRV_MGR_HANDLE_MUTE_DEV_TYPE_AND_LAST_PAUSE_STATE
            = MEDIA_SRV_HEADER_ID_START + 47;
    public static final int MEDIA_SRV_MGR_HANDLE_MUTE_NOT_MEDIA_CRNT_SRC
            = MEDIA_SRV_HEADER_ID_START + 48;
    public static final int MEDIA_SRV_MGR_NOT_MEDIA_SRC
            = MEDIA_SRV_HEADER_ID_START + 49;
    public static final int MEDIA_SRV_MGR_IS_MEDIA_SRC
            = MEDIA_SRV_HEADER_ID_START + 50;
    public static final int MEDIA_SRV_MGR_INVALD_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 51;
    public static final int MEDIA_SRV_MGR_INVALD_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 52;
    public static final int MEDIA_SRV_MGR_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 53;
    public static final int MEDIA_SRV_MGR_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 54;
    public static final int MEDIA_SRV_MGR_LAST_VALID_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 55;
    public static final int MEDIA_SRV_MGR_MODIFIED_LAST_VALID_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 56;
    public static final int MEDIA_SRV_MGR_NEW_SRC
            = MEDIA_SRV_HEADER_ID_START + 57;
    public static final int MEDIA_SRV_MGR_MODIFIED_SRC
            = MEDIA_SRV_HEADER_ID_START + 58;
    public static final int MEDIA_SRV_MGR_LAST_SRC_UPDATED_IN_DB
            = MEDIA_SRV_HEADER_ID_START + 59;
    public static final int MEDIA_SRV_MGR_MEMORY_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 60;
    public static final int MEDIA_SRV_MGR_MEMORY_COUNT
            = MEDIA_SRV_HEADER_ID_START + 61;
    public static final int MEDIA_SRV_MGR_JUDGEMENT_TYPE
            = MEDIA_SRV_HEADER_ID_START + 62;
    public static final int MEDIA_SRV_MGR_ATTACHED_DEV_INFO_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 63;
    public static final int MEDIA_SRV_MGR_DETACHED_DEV_INFO
            = MEDIA_SRV_HEADER_ID_START + 64;
    public static final int MEDIA_SRV_MGR_DETACHED_DEV_INFO_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 65;
    public static final int MEDIA_SRV_MGR_SRC_ADVANCE_KEY_VALUES
            = MEDIA_SRV_HEADER_ID_START + 66;
    public static final int MEDIA_SRV_MGR_SRC_ADVANCE_LIST_DETAILS
            = MEDIA_SRV_HEADER_ID_START + 67;
    public static final int MEDIA_SRV_MGR_SEEK_UP_KEY_VALUES
            = MEDIA_SRV_HEADER_ID_START + 68;
    public static final int MEDIA_SRV_MGR_SEEK_DOWN_KEY_VALUES
            = MEDIA_SRV_HEADER_ID_START + 69;
    public static final int MEDIA_SRV_MGR_TUNE_SCROLL_VALUES
            = MEDIA_SRV_HEADER_ID_START + 70;
    public static final int MEDIA_SRV_MGR_SET_LAST_PAUSE_STATE_SRC
            = MEDIA_SRV_HEADER_ID_START + 71;
    public static final int MEDIA_SRV_MGR_SET_LAST_PAUSE_STATE_NOT_MEDIA_SRC
            = MEDIA_SRV_HEADER_ID_START + 72;
    public static final int MEDIA_SRV_MGR_GET_LAST_USER_PAUSE_STATE
            = MEDIA_SRV_HEADER_ID_START + 73;
    public static final int MEDIA_SRV_MGR_LAST_SOURCE_PROJECTION
            = MEDIA_SRV_HEADER_ID_START + 74;
    public static final int MEDIA_SRV_MGR_USB1_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 75;
    public static final int MEDIA_SRV_MGR_USB2_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 76;
    public static final int MEDIA_SRV_VF_SRV_MGR_PROJ_INVALID
            = MEDIA_SRV_HEADER_ID_START + 77;
    public static final int MEDIA_SRV_VF_SRV_MGR_ON_SRV_CONNECTD_RMTE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 78;
    public static final int MEDIA_SRV_VF_SRV_MGR_ON_SRV_DISCONNECTD_RMTE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 79;
    public static final int MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_TO_VF
            = MEDIA_SRV_HEADER_ID_START + 80;
    public static final int MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_TO_VF_RMTE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 81;
    public static final int MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_FROM_VF
            = MEDIA_SRV_HEADER_ID_START + 82;
    public static final int MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_FROM_VF_RMTE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 83;
    public static final int MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_TO_VF
            = MEDIA_SRV_HEADER_ID_START + 84;
    public static final int MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_TO_VF_RMTE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 85;
    public static final int MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF
            = MEDIA_SRV_HEADER_ID_START + 86;
    public static final int MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF_RMTE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 87;
    public static final int MEDIA_SRV_VF_SRV_MGR_BIND_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 88;
    public static final int MEDIA_SRV_VF_SRV_MGR_BIND_FAIL
            = MEDIA_SRV_HEADER_ID_START + 89;
    public static final int MEDIA_SRV_AUD_MGR_AUD_SRC_INFO
            = MEDIA_SRV_HEADER_ID_START + 90;
    public static final int MEDIA_SRV_AUD_MGR_INIT_AMM_INITIALIZED
            = MEDIA_SRV_HEADER_ID_START + 91;
    public static final int MEDIA_SRV_AUD_MGR_INIT_AMM_ALREADY_INITIALIZED
            = MEDIA_SRV_HEADER_ID_START + 92;
    public static final int MEDIA_SRV_AUD_MGR_SWITCH_AUDIO_FOCUS_AMM_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 93;
    public static final int MEDIA_SRV_AUD_MGR_SWITCH_AUDIO_FOCUS_REQ_AUD_SRC_ID
            = MEDIA_SRV_HEADER_ID_START + 94;
    public static final int MEDIA_SRV_AUD_MGR_AMM_NO_AUD_SWITCH
            = MEDIA_SRV_HEADER_ID_START + 95;
    public static final int MEDIA_SRV_AUD_MGR_REQ_AUD_SETTINGS
            = MEDIA_SRV_HEADER_ID_START + 96;
    public static final int MEDIA_SRV_AUD_MGR_RECEIVE_AUD_SETTINGS
            = MEDIA_SRV_HEADER_ID_START + 97;
    public static final int MEDIA_SRV_AUD_MGR_SET_AUD_SETTINGS
            = MEDIA_SRV_HEADER_ID_START + 98;
    public static final int MEDIA_SRV_AUD_MGR_AUD_SRC_ID
            = MEDIA_SRV_HEADER_ID_START + 99;
    public static final int MEDIA_SRV_AUD_MGR_INVALD_MEDIA_SRC
            = MEDIA_SRV_HEADER_ID_START + 100;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_MARKET_AREA
            = MEDIA_SRV_HEADER_ID_START + 101;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_AUX_PRESENCE_VALUE
            = MEDIA_SRV_HEADER_ID_START + 102;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_USB_PRESENCE_VALUE
            = MEDIA_SRV_HEADER_ID_START + 103;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_EXTERNAL_PORT_TYPE
            = MEDIA_SRV_HEADER_ID_START + 104;
    public static final int MEDIA_SRV_CPU_COM_MGR_SRV_BIND
            = MEDIA_SRV_HEADER_ID_START + 105;
    public static final int MEDIA_SRV_EXT_KEY_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 106;
    public static final int MEDIA_SRV_EXT_KEY_MGR_TUNE_SCROLL_REG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 107;
    public static final int MEDIA_SRV_EXT_KEY_MGR_TUNE_SCROLL_UNREG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 108;
    public static final int MEDIA_SRV_EXT_KEY_MGR_MODE_ADV_REG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 109;
    public static final int MEDIA_SRV_EXT_KEY_MGR_MODE_ADV_UNREG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 110;
    public static final int MEDIA_SRV_EXT_KEY_MGR_SEEK_UP_DWN_REG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 111;
    public static final int MEDIA_SRV_EXT_KEY_MGR_SEEK_UP_DWN_UNREG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 112;
    public static final int MEDIA_SRV_INFOTNMNT_STATE_MGR_IS_STATE_CHNG_LISTNR
            = MEDIA_SRV_HEADER_ID_START + 113;
    public static final int MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_CONNECTD
            = MEDIA_SRV_HEADER_ID_START + 114;
    public static final int MEDIA_SRV_INFOTNMNT_STATE_MGR_ON_SRV_CONNECTD_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 115;
    public static final int MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 116;
    public static final int MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_FAILED
            = MEDIA_SRV_HEADER_ID_START + 117;
    public static final int MEDIA_SRV_IPC_SRV_MGR_CONNECTD
            = MEDIA_SRV_HEADER_ID_START + 118;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_INFO_CODE
            = MEDIA_SRV_HEADER_ID_START + 119;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT1
            = MEDIA_SRV_HEADER_ID_START + 120;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 121;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS1_INFO_CODE
            = MEDIA_SRV_HEADER_ID_START + 122;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS1_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 123;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_CLEAR_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 124;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_CLEAR_AUDIO_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 125;
    public static final int MEDIA_SRV_IPC_SRV_BIND_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 126;
    public static final int MEDIA_SRV_IPC_SRV_BIND_FAILED
            = MEDIA_SRV_HEADER_ID_START + 127;
    public static final int MEDIA_SRV_PWR_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 128;
    public static final int MEDIA_SRV_PWR_MGR_SUBSCRIBE_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 129;
    public static final int MEDIA_SRV_PWR_MGR_STP_PROCESS_CMPLTE
            = MEDIA_SRV_HEADER_ID_START + 130;
    public static final int MEDIA_SRV_PWR_MGR_NOTIFY_START_CMPLTE
            = MEDIA_SRV_HEADER_ID_START + 131;
    public static final int MEDIA_SRV_SHARED_PREFS_KEY
            = MEDIA_SRV_HEADER_ID_START + 132;
    public static final int MEDIA_SRV_SHARED_PREFS_VALUE
            = MEDIA_SRV_HEADER_ID_START + 133;
    public static final int MEDIA_SRV_SHARED_PREFS_KEY_NULL
            = MEDIA_SRV_HEADER_ID_START + 134;
    public static final int MEDIA_SRV_USB_MGR_INVALD_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 135;
    public static final int MEDIA_SRV_USB_MGR_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 136;
    public static final int MEDIA_SRV_USB_MGR_SET_SCAN_PRIORITY
            = MEDIA_SRV_HEADER_ID_START + 137;
    public static final int MEDIA_SRV_USB_MGR_STATUS_DET
            = MEDIA_SRV_HEADER_ID_START + 138;
    public static final int MEDIA_SRV_USB_MGR_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 139;
    public static final int MEDIA_SRV_USB_MGR_GET_CRNT_TRK_EMPTY_MEDIA_LIST
            = MEDIA_SRV_HEADER_ID_START + 140;
    public static final int MEDIA_SRV_USB_MGR_PL_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 141;
    public static final int MEDIA_SRV_USB_MGR_PL_MED_LIST_EMPTY_VALUE
            = MEDIA_SRV_HEADER_ID_START + 142;
    public static final int MEDIA_SRV_USB_MGR_PL_MUSIC_PLYR_PAUSE_VALUE
            = MEDIA_SRV_HEADER_ID_START + 143;
    public static final int MEDIA_SRV_USB_MGR_PL_PAUSED
            = MEDIA_SRV_HEADER_ID_START + 144;
    public static final int MEDIA_SRV_USB_MGR_PL_MEDIA_LIST_SIZE
            = MEDIA_SRV_HEADER_ID_START + 145;
    public static final int MEDIA_SRV_USB_MGR_PL_CNTXT_PARENT_ID
            = MEDIA_SRV_HEADER_ID_START + 146;
    public static final int MEDIA_SRV_USB_MGR_PL_CNTXT_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 147;
    public static final int MEDIA_SRV_USB_MGR_PL_CNTET_INVALD_INDEX
            = MEDIA_SRV_HEADER_ID_START + 148;
    public static final int MEDIA_SRV_USB_MGR_SKIP_DETAILS
            = MEDIA_SRV_HEADER_ID_START + 149;
    public static final int MEDIA_SRV_USB_MGR_JUMP_TO_POS_SEEK_TIME
            = MEDIA_SRV_HEADER_ID_START + 150;
    public static final int MEDIA_SRV_USB_MGR_DEV_ATTACH_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 151;
    public static final int MEDIA_SRV_USB_MGR_DEV_ATTACH_SRC_STATUS
            = MEDIA_SRV_HEADER_ID_START + 152;
    public static final int MEDIA_SRV_USB_MGR_DEV_DETACH_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 153;
    public static final int MEDIA_SRV_USB_MGR_SHUFFLE_STATUS_TO_HMI
            = MEDIA_SRV_HEADER_ID_START + 154;
    public static final int MEDIA_SRV_USB_MGR_SHUFFLE_STATUS_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 155;
    public static final int MEDIA_SRV_USB_MGR_REPEAT_STATUS_TO_HMI
            = MEDIA_SRV_HEADER_ID_START + 156;
    public static final int MEDIA_SRV_USB_MGR_REPEAT_STATUS_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 157;
    public static final int MEDIA_SRV_USB_MGR_STATUS_ON_COMPLETED
            = MEDIA_SRV_HEADER_ID_START + 158;
    public static final int MEDIA_SRV_USB_MGR_STATUS_ON_COMPLETED_LAST_SONG_STATUS
            = MEDIA_SRV_HEADER_ID_START + 159;
    public static final int MEDIA_SRV_USB_MGR_SCAN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 160;
    public static final int MEDIA_SRV_USB_MGR_FLDR_SCAN
            = MEDIA_SRV_HEADER_ID_START + 161;
    public static final int MEDIA_SRV_USB_MGR_METADATA_SCAN
            = MEDIA_SRV_HEADER_ID_START + 162;
    public static final int MEDIA_SRV_USB_MGR_COVERART_SCAN
            = MEDIA_SRV_HEADER_ID_START + 163;
    public static final int MEDIA_SRV_USB_MGR_COMPLETE_SCAN
            = MEDIA_SRV_HEADER_ID_START + 164;
    public static final int MEDIA_SRV_USB_MGR_DEFAULT_SCAN
            = MEDIA_SRV_HEADER_ID_START + 165;
    public static final int MEDIA_SRV_USB_MGR_INDEX_COMPLETED_STATUS
            = MEDIA_SRV_HEADER_ID_START + 166;
    public static final int MEDIA_SRV_USB_MGR_ON_CNT_UPDATE
            = MEDIA_SRV_HEADER_ID_START + 167;
    public static final int MEDIA_SRV_USB_MGR_SET_DEV_MEMORY_INDEX_COUNT
            = MEDIA_SRV_HEADER_ID_START + 168;
    public static final int MEDIA_SRV_USB_MGR_FIND_ERR_STATUS_SONG_DUR
            = MEDIA_SRV_HEADER_ID_START + 169;
    public static final int MEDIA_SRV_USB_MGR_FIND_ERR_STATUS_FILE_ERR_ZERO_DUR
            = MEDIA_SRV_HEADER_ID_START + 170;
    public static final int MEDIA_SRV_USB_MGR_FIND_ERR_STATUS_SONG_NOT_SET
            = MEDIA_SRV_HEADER_ID_START + 171;
    public static final int MEDIA_SRV_USB_MGR_EXTRACT_METADATA_RUNTIME_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 172;
    public static final int MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_DET
            = MEDIA_SRV_HEADER_ID_START + 173;
    public static final int MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_NOT_PLAYBACK_STARTED
            = MEDIA_SRV_HEADER_ID_START + 174;
    public static final int MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_NO_MEDIA_FILE
            = MEDIA_SRV_HEADER_ID_START + 175;
    public static final int MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_NO_READY
            = MEDIA_SRV_HEADER_ID_START + 176;
    public static final int MEDIA_SRV_USB_MGR_SONG_INDEX
            = MEDIA_SRV_HEADER_ID_START + 177;
    public static final int MEDIA_SRV_USB_MGR_EMBEDDED_PIC_PATH
            = MEDIA_SRV_HEADER_ID_START + 178;
    public static final int MEDIA_SRV_USB_MGR_GET_ALBUM_ART_PATH_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 179;
    public static final int MEDIA_SRV_USB_MGR_GET_ALBUM_ART_PATH_SAVE_IMAGE
            = MEDIA_SRV_HEADER_ID_START + 180;
    public static final int MEDIA_SRV_USB_MGR_ALBUM_ART_LIMIT
            = MEDIA_SRV_HEADER_ID_START + 181;
    public static final int MEDIA_SRV_USB_MGR_SAVE_IMG_NEW_DIR
            = MEDIA_SRV_HEADER_ID_START + 182;
    public static final int MEDIA_SRV_SAVE_IMG_FILE_NOT_FOUND_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 183;
    public static final int MEDIA_SRV_SAVE_IMG_IO_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 184;
    public static final int MEDIA_SRV_USB_MGR_SAVE_IMG_ALBUM_ART_PATH
            = MEDIA_SRV_HEADER_ID_START + 185;
    public static final int MEDIA_SRV_USB_MGR_LAST_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 186;
    public static final int MEDIA_SRV_USB_MGR_IS_PLAYLIST_READY_EMPTY_MEDIA_LIST
            = MEDIA_SRV_HEADER_ID_START + 187;
    public static final int MEDIA_SRV_USB_MGR_IS_PLAYLIST_READY_LAST_SONG_ID_NOT_IN_LIST
            = MEDIA_SRV_HEADER_ID_START + 188;
    public static final int MEDIA_SRV_USB_MGR_PLAYLIST_READY_DET
            = MEDIA_SRV_HEADER_ID_START + 189;
    public static final int MEDIA_SRV_USB_MGR_SAVE_RESUME_PLAYBK_INFO_LAST_FILE_NAME
            = MEDIA_SRV_HEADER_ID_START + 190;
    public static final int MEDIA_SRV_USB_SCR_CONTENT_UPDATE_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 191;
    public static final int MEDIA_SRV_USB_SCR_CONTENT_INFO
            = MEDIA_SRV_HEADER_ID_START + 192;
    public static final int MEDIA_SRV_USB_SCR_CONTENT_UPDATE_READY
            = MEDIA_SRV_HEADER_ID_START + 193;
    public static final int MEDIA_SRV_USB_SCR_ON_MOUNTD_STORAGE_VOL_INFO
            = MEDIA_SRV_HEADER_ID_START + 194;
    public static final int MEDIA_SRV_USB_SCR_ON_UNMOUNTD_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 195;
    public static final int MEDIA_SRV_USB_SCR_SCAN_INFO_UPDATD_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 196;
    public static final int MEDIA_SRV_USB_SCR_SCAN_INFO
            = MEDIA_SRV_HEADER_ID_START + 197;
    public static final int MEDIA_SRV_USB_SCR_SET_SCAN_PRIORITY
            = MEDIA_SRV_HEADER_ID_START + 198;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST1_ITEM_NUM
            = MEDIA_SRV_HEADER_ID_START + 199;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST2_ITEM_NUM
            = MEDIA_SRV_HEADER_ID_START + 200;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST_ITEM_STORAGE_VOL_INFO
            = MEDIA_SRV_HEADER_ID_START + 201;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST_ITEM_ID
            = MEDIA_SRV_HEADER_ID_START + 202;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST_ITEMS_IS_NULL
            = MEDIA_SRV_HEADER_ID_START + 203;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_PLIST_ITEM_COUNT
            = MEDIA_SRV_HEADER_ID_START + 204;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_PLIST_STORAGE_VOL_INFO
            = MEDIA_SRV_HEADER_ID_START + 205;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_PLIST_ITEM_ID
            = MEDIA_SRV_HEADER_ID_START + 206;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE
            = MEDIA_SRV_HEADER_ID_START + 207;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE_ALL_SONGS
            = MEDIA_SRV_HEADER_ID_START + 208;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE_WRONG_BROWSE_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 209;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE_LIST_ITEM_NO
            = MEDIA_SRV_HEADER_ID_START + 210;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2
            = MEDIA_SRV_HEADER_ID_START + 211;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2_ALL_SONGS
            = MEDIA_SRV_HEADER_ID_START + 212;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2_WRONG_BRW_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 213;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2_LIST_ITEM_NO
            = MEDIA_SRV_HEADER_ID_START + 214;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS
            = MEDIA_SRV_HEADER_ID_START + 215;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_ALL_SONGS
            = MEDIA_SRV_HEADER_ID_START + 216;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_SIZE
            = MEDIA_SRV_HEADER_ID_START + 217;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_WRONG_BRW_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 218;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_PLIST
            = MEDIA_SRV_HEADER_ID_START + 219;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_ALL_SONGS
            = MEDIA_SRV_HEADER_ID_START + 220;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_ITEM_SIZE
            = MEDIA_SRV_HEADER_ID_START + 221;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_WRONG_BRW_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 222;
    public static final int MEDIA_SRV_USB_SCR_PLAYLIST_SIZE
            = MEDIA_SRV_HEADER_ID_START + 223;
    public static final int MEDIA_SRV_USB_SCR_FIND_FILE_PATH
            = MEDIA_SRV_HEADER_ID_START + 224;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_FILE_PATH
            = MEDIA_SRV_HEADER_ID_START + 225;
    public static final int MEDIA_SRV_USB_SCR_GET_SEARCH_ITEM_SIZE_ACTIVE_CONTEXT_CAT
            = MEDIA_SRV_HEADER_ID_START + 226;
    public static final int MEDIA_SRV_USB_SCR_GET_SEARCH_ITEM_SIZE_ACTIVE_CONTEXT_ID
            = MEDIA_SRV_HEADER_ID_START + 227;
    public static final int MEDIA_SRV_USB_SCR_GET_SEARCH_CHARA_CANDIDATES
            = MEDIA_SRV_HEADER_ID_START + 228;
    public static final int MEDIA_SRV_USB_SCR_ABC_CAT_TYPE
            = MEDIA_SRV_HEADER_ID_START + 229;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_LIST_ITM_ID
            = MEDIA_SRV_HEADER_ID_START + 230;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_FILE_LIST_ITM_ID
            = MEDIA_SRV_HEADER_ID_START + 231;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_LIST_ITM_ROOT_ID
            = MEDIA_SRV_HEADER_ID_START + 232;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_FILE_LIST_ITM_ROOT_ID
            = MEDIA_SRV_HEADER_ID_START + 233;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_FLDR_FILE_LIST_ID_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 234;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_FLDR_FILE_LIST_ID_HASHCODE
            = MEDIA_SRV_HEADER_ID_START + 235;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_CAT_FILE_LIST_ID_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 236;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_CAT_FILE_LIST_ITEM_ID_HASHCODE
            = MEDIA_SRV_HEADER_ID_START + 237;
    public static final int MEDIA_SRV_USB_SCR_PLAYLIST_TYPE
            = MEDIA_SRV_HEADER_ID_START + 238;
    public static final int MEDIA_SRV_USB_SCR_LAST_FILE_INDEX
            = MEDIA_SRV_HEADER_ID_START + 239;
    public static final int MEDIA_SRV_USB_SCR_LAST_FILE_NAME
            = MEDIA_SRV_HEADER_ID_START + 240;
    public static final int MEDIA_SRV_USB_SCR_LAST_TIME_POS
            = MEDIA_SRV_HEADER_ID_START + 241;
    public static final int MEDIA_SRV_USB_SCR_BR_CONTEXT
            = MEDIA_SRV_HEADER_ID_START + 242;
    public static final int MEDIA_SRV_USB_SCR_FIND_MOUNT_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 243;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_FILE_PATH
            = MEDIA_SRV_HEADER_ID_START + 244;
    public static final int MEDIA_SRV_USB_SCR_LAST_DEV_ID_TO_HMI
            = MEDIA_SRV_HEADER_ID_START + 245;
    public static final int MEDIA_SRV_USB_SCR_LAST_DEV_ID_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 246;
    public static final int MEDIA_SRV_USB_SCR_LAST_DEV_ID_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 247;
    public static final int MEDIA_SRV_USB_SCR_LAST_FILE_INDEX_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 248;
    public static final int MEDIA_SRV_USB_SCR_LAST_FILE_INDEX_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 249;
    public static final int MEDIA_SRV_USB_SCR_LAST_BR_CONTEXT_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 250;
    public static final int MEDIA_SRV_USB_SCR_LAST_TIME_POS_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 251;
    public static final int MEDIA_SRV_USB_SCR_LAST_TIME_POS_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 252;
    public static final int MEDIA_SRV_USB_SCR_LAST_FILE_NAME_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 253;
    public static final int MEDIA_SRV_USB_SCR_LAST_FILE_NAME_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 254;
    public static final int MEDIA_SRV_USB_SCR_LAST_FOLDER_FILE_LIST_ID_FROM_HMI_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 255;
    public static final int MEDIA_SRV_USB_SCR_LAST_FOLDER_FILE_LIST_ID_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 256;
    public static final int MEDIA_SRV_USB_SCR_LAST_FOLDER_FILE_LIST_ID_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 257;
    public static final int MEDIA_SRV_USB_SCR_LAST_CAT_FILE_LIST_ID_FROM_HMI_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 258;
    public static final int MEDIA_SRV_USB_SCR_LAST_CAT_FILE_LIST_ID_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 259;
    public static final int MEDIA_SRV_USB_SCR_LAST_CAT_FILE_LIST_ID_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 260;
    public static final int MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS
            = MEDIA_SRV_HEADER_ID_START + 261;
    public static final int MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS_ALL_SONGS
            = MEDIA_SRV_HEADER_ID_START + 262;
    public static final int MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS_SIZE
            = MEDIA_SRV_HEADER_ID_START + 263;
    public static final int MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS_WRONG_BRW_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 264;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_MOUNT_PORT_NO
            = MEDIA_SRV_HEADER_ID_START + 265;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_VOL_ID
            = MEDIA_SRV_HEADER_ID_START + 266;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_VOL_ID
            = MEDIA_SRV_HEADER_ID_START + 267;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_CONTENT_INFO
            = MEDIA_SRV_HEADER_ID_START + 268;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_SCAN_INFO_UPDATE_VOL_ID
            = MEDIA_SRV_HEADER_ID_START + 269;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_SCAN_INFO_UPDATE_SCAN_INFO
            = MEDIA_SRV_HEADER_ID_START + 270;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_PORT_NO
            = MEDIA_SRV_HEADER_ID_START + 271;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_SCAN_INFO_PORT_NO
            = MEDIA_SRV_HEADER_ID_START + 272;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_PORT_NO
            = MEDIA_SRV_HEADER_ID_START + 273;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_INIT_PORT_NO
            = MEDIA_SRV_HEADER_ID_START + 274;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_INIT_MDDB_STARTED
            = MEDIA_SRV_HEADER_ID_START + 275;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_INIT_ALREADY_MDDB_STARTED
            = MEDIA_SRV_HEADER_ID_START + 276;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_MEDIA_KIND
            = MEDIA_SRV_HEADER_ID_START + 277;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_INIT_NO_USB_MOUNT
            = MEDIA_SRV_HEADER_ID_START + 278;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_DESTROY_MDDB_STOPPED
            = MEDIA_SRV_HEADER_ID_START + 279;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_DESTROY_ALREADY_MDDB_STOPPED
            = MEDIA_SRV_HEADER_ID_START + 280;
    public static final int MEDIA_SRV_INTERFACE_READY
            = MEDIA_SRV_HEADER_ID_START + 281;
    public static final int MEDIA_SRV_INTERFACE_SWITCH_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 282;
    public static final int MEDIA_SRV_INTERFACE_CUR_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 283;
    public static final int MEDIA_SRV_INTERFACE_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 284;
    public static final int MEDIA_SRV_INTERFACE_AVAIL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 285;
    public static final int MEDIA_SRV_INTERFACE_JUMP_TO_POS
            = MEDIA_SRV_HEADER_ID_START + 286;
    public static final int MEDIA_SRV_SETTINGS_INTERFACE_SUR_SOUND
            = MEDIA_SRV_HEADER_ID_START + 287;
    public static final int MEDIA_SRV_SETTINGS_INTERFACE_AUTO_ON_RAD
            = MEDIA_SRV_HEADER_ID_START + 288;
    public static final int MEDIA_SRV_SETTINGS_INTERFACE_SPEED_ADJ_VOL
            = MEDIA_SRV_HEADER_ID_START + 289;
    public static final int MEDIA_SRV_SETTINGS_INTERFACE_AUTO_PLAY
            = MEDIA_SRV_HEADER_ID_START + 290;
    public static final int MEDIA_SRV_SETTINGS_INTERFACE_RAD_OFF
            = MEDIA_SRV_HEADER_ID_START + 291;
    public static final int MEDIA_SRV_SETTINGS_INTERFACE_LOUDNESS
            = MEDIA_SRV_HEADER_ID_START + 292;
    public static final int MEDIA_SRV_SETTINGS_INTERFACE_SET_VOL_ADJUST_FEATURES
            = MEDIA_SRV_HEADER_ID_START + 293;
    public static final int MEDIA_SRV_SIRIUSXM_MGR_START_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 294;
    public static final int MEDIA_SRV_SIRIUSXM_MGR_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 295;
    public static final int MEDIA_SRV_SETTINGS_MGR_VOL_DET
            = MEDIA_SRV_HEADER_ID_START + 296;
    public static final int MEDIA_SRV_SETTINGS_MGR_CHANGE_BY_USR
            = MEDIA_SRV_HEADER_ID_START + 297;
    public static final int MEDIA_SRV_SETTINGS_MGR_ENTRTMNT_MUTE_STATE_CHNGD
            = MEDIA_SRV_HEADER_ID_START + 298;
    public static final int MEDIA_SRV_SETTINGS_MGR_INIT_VOL_ADJUSTMNT_CRNT_VOL_GRP_AND_LEN
            = MEDIA_SRV_HEADER_ID_START + 299;
    public static final int MEDIA_SRV_SETTINGS_MGR_SET_BAL_FADE_IS_BAL_CHNGD
            = MEDIA_SRV_HEADER_ID_START + 300;
    public static final int MEDIA_SRV_SETTINGS_MGR_SET_BAL_FADE_IS_FADE_CHNGD
            = MEDIA_SRV_HEADER_ID_START + 301;
    public static final int MEDIA_SRV_SETTINGS_MGR_BAL_FADE_RESULT
            = MEDIA_SRV_HEADER_ID_START + 302;
    public static final int MEDIA_SRV_SETTINGS_MGR_BAL_FADE_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 303;
    public static final int MEDIA_SRV_SETTINGS_MGR_BAL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 304;
    public static final int MEDIA_SRV_SETTINGS_MGR_BAL_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 305;
    public static final int MEDIA_SRV_SETTINGS_MGR_FADE_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 306;
    public static final int MEDIA_SRV_SETTINGS_MGR_BAL_PIXEL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 307;
    public static final int MEDIA_SRV_SETTINGS_MGR_FADE_PIXEL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 308;
    public static final int MEDIA_SRV_SETTINGS_MGR_AUTO_PLAY_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 309;
    public static final int MEDIA_SRV_SETTINGS_MGR_LOUD_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 310;
    public static final int MEDIA_SRV_SETTINGS_MGR_GET_VOL_ADJ_FEATURES_INVALD_VOL_GRP
            = MEDIA_SRV_HEADER_ID_START + 311;
    public static final int MEDIA_SRV_SETTINGS_MGR_GET_VOL_ADJ_FEATURES_VOL_GRP_AND_VALUE
            = MEDIA_SRV_HEADER_ID_START + 312;
    public static final int MEDIA_SRV_SETTINGS_MGR_SET_VOL_ADJ_FEATURES_INVALD_VOL_GRP
            = MEDIA_SRV_HEADER_ID_START + 313;
    public static final int MEDIA_SRV_SETTINGS_MGR_SUR_SOUND_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 314;
    public static final int MEDIA_SRV_SETTINGS_MGR_SPEED_ADJ_VOL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 315;
    public static final int MEDIA_SRV_SETTINGS_MGR_EQ_BASS_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 316;
    public static final int MEDIA_SRV_SETTINGS_MGR_EQ_MID_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 317;
    public static final int MEDIA_SRV_SETTINGS_MGR_EQ_TREB_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 318;
    public static final int MEDIA_SRV_SETTINGS_MGR_AUX_VOL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 319;
    public static final int MEDIA_SRV_SETTINGS_MGR_EQ_VAL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 320;
    public static final int MEDIA_SRV_SETTINGS_MGR_AUD_SETTINGS
            = MEDIA_SRV_HEADER_ID_START + 321;
    public static final int MEDIA_SRV_SETTINGS_MGR_AUD_SETTINGS_INVALID_CAT
            = MEDIA_SRV_HEADER_ID_START + 322;
    public static final int MEDIA_SRV_SETTINGS_MGR_REQ_CHNG_VOL_SETTING_VOL_GRP_AND_LVL
            = MEDIA_SRV_HEADER_ID_START + 323;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_BAL
            = MEDIA_SRV_HEADER_ID_START + 324;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_FADE
            = MEDIA_SRV_HEADER_ID_START + 325;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_SUR_SOUND
            = MEDIA_SRV_HEADER_ID_START + 326;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_SPEED_ADJ_VOL
            = MEDIA_SRV_HEADER_ID_START + 327;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_BASS
            = MEDIA_SRV_HEADER_ID_START + 328;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_MID
            = MEDIA_SRV_HEADER_ID_START + 329;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_TREB
            = MEDIA_SRV_HEADER_ID_START + 330;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_AUX
            = MEDIA_SRV_HEADER_ID_START + 331;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_LOUD
            = MEDIA_SRV_HEADER_ID_START + 332;
    public static final int MEDIA_SRV_SETTINGS_NOTI_INVALD_VOL_GRP
            = MEDIA_SRV_HEADER_ID_START + 333;
    public static final int MEDIA_SRV_CONN_MGR_ACTION
            = MEDIA_SRV_HEADER_ID_START + 334;
    public static final int MEDIA_SRV_CONN_MGR_ACTION_USB_DEV_ATTACHED
            = MEDIA_SRV_HEADER_ID_START + 335;
    public static final int MEDIA_SRV_CONN_MGR_DEFAULT_ACTION
            = MEDIA_SRV_HEADER_ID_START + 336;
    public static final int MEDIA_SRV_CONN_MGR_BT_DEV
            = MEDIA_SRV_HEADER_ID_START + 337;
    public static final int MEDIA_SRV_CONN_MGR_UPDATE_USB
            = MEDIA_SRV_HEADER_ID_START + 338;
    public static final int MEDIA_SRV_CONN_MGR_USB_TYPE
            = MEDIA_SRV_HEADER_ID_START + 339;
    public static final int MEDIA_SRV_CONN_MGR_USB_SER_NUM
            = MEDIA_SRV_HEADER_ID_START + 340;
    public static final int MEDIA_SRV_AM_MGR_SRV_CONNECTD
            = MEDIA_SRV_HEADER_ID_START + 341;
    public static final int MEDIA_SRV_AM_MGR_START_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 342;
    public static final int MEDIA_SRV_AM_MGR_START_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 343;
    public static final int MEDIA_SRV_AM_MGR_STOP_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 344;
    public static final int MEDIA_SRV_AM_MGR_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 345;
    public static final int MEDIA_SRV_AM_MGR_PLAY_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 346;
    public static final int MEDIA_SRV_AM_MGR_PLAY_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 347;
    public static final int MEDIA_SRV_AM_MGR_PAUSE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 348;
    public static final int MEDIA_SRV_FM_MGR_RAD_SRV_CONN_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 349;
    public static final int MEDIA_SRV_FM_MGR_RAD_SRV_DISCONN
            = MEDIA_SRV_HEADER_ID_START + 350;
    public static final int MEDIA_SRV_FM_MGR_GET_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 351;
    public static final int MEDIA_SRV_FM_MGR_START_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 352;
    public static final int MEDIA_SRV_FM_MGR_START_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 353;
    public static final int MEDIA_SRV_FM_MGR_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 354;
    public static final int MEDIA_SRV_FM_MGR_STOP_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 355;
    public static final int MEDIA_SRV_FM_MGR_PLAY_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 356;
    public static final int MEDIA_SRV_FM_MGR_PLAY_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 357;
    public static final int MEDIA_SRV_FM_MGR_PAUSE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 358;
    public static final int MEDIA_SRV_PROJ_LISTNR_DEV_STATUS
            = MEDIA_SRV_HEADER_ID_START + 359;
    public static final int MEDIA_SRV_PROJ_MGR_SRV_DISCONN
            = MEDIA_SRV_HEADER_ID_START + 360;
    public static final int MEDIA_SRV_PROJ_MGR_SRV_BIND
            = MEDIA_SRV_HEADER_ID_START + 361;
    public static final int MEDIA_SRV_PROJ_MGR_SRV_DISCONN_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 362;
    public static final int MEDIA_SRV_PROJ_MGR_WIRELESS_SIZE
            = MEDIA_SRV_HEADER_ID_START + 363;
    public static final int MEDIA_SRV_PROJ_MGR_WIRELESS_EMPTY
            = MEDIA_SRV_HEADER_ID_START + 364;
    public static final int MEDIA_SRV_PROJ_MGR_GET_AVAIL_WIRED_PROJ_DEV_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 365;
    public static final int MEDIA_SRV_PROJ_MGR_GET_AVAIL_WIRELESS_PROJ_DEV_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 366;
    public static final int MEDIA_SRV_PROJ_MGR_WIRED_EMPTY
            = MEDIA_SRV_HEADER_ID_START + 367;
    public static final int MEDIA_SRV_PROJ_MGR_WIRED_DEVICES
            = MEDIA_SRV_HEADER_ID_START + 368;
    public static final int MEDIA_SRV_PROJ_MGR_WIRELESS_DEVICES
            = MEDIA_SRV_HEADER_ID_START + 369;
    public static final int MEDIA_SRV_PROJ_MGR_SHOW_PROJECTION
            = MEDIA_SRV_HEADER_ID_START + 370;
    public static final int MEDIA_SRV_PROJ_MGR_PROJ_DEV_UPDATE_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 371;
    public static final int MEDIA_SRV_PROJ_MGR_SET_PROJ_SRC_ACTIVE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 372;
    public static final int MEDIA_SRV_PROJ_MGR_PROJ_ACTIVE
            = MEDIA_SRV_HEADER_ID_START + 373;
    public static final int MEDIA_SRV_PROJ_MGR_PROJ_ACTIVE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 374;
    public static final int MEDIA_SRV_PROJ_MGR_PROJ_SOURCE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 375;
    public static final int MEDIA_SRV_PROJ_MGR_USB_SER_NUM
            = MEDIA_SRV_HEADER_ID_START + 376;
    public static final int MEDIA_SRV_PROJ_MGR_USB_SER_NUM_INVALID
            = MEDIA_SRV_HEADER_ID_START + 377;
    public static final int MEDIA_SRV_PROJ_MGR_USB_SOURCE_INDEX
            = MEDIA_SRV_HEADER_ID_START + 378;
    public static final int MEDIA_SRV_PROJ_MGR_USB_SOURCE_INVALID
            = MEDIA_SRV_HEADER_ID_START + 379;
    public static final int MEDIA_SRV_PROJ_MGR_WIRED_LIST
            = MEDIA_SRV_HEADER_ID_START + 380;
    public static final int MEDIA_SRV_PROJ_MGR_PROJ_TYPE
            = MEDIA_SRV_HEADER_ID_START + 381;
    public static final int MEDIA_SRV_PROJ_MGR_USB_SOURCE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 382;
    public static final int MEDIA_SRV_POPUP_MGR_POPUP_DTLS
            = MEDIA_SRV_HEADER_ID_START + 383;
    public static final int MEDIA_SRV_POPUP_MGR_POPUP_NOT_FOUND
            = MEDIA_SRV_HEADER_ID_START + 384;
    public static final int MEDIA_SRV_POPUP_MGR_POPUP_DATA_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 385;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_BTN_LESS_POPUP_INFO
            = MEDIA_SRV_HEADER_ID_START + 386;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_TYPE_NOT_FOUND
            = MEDIA_SRV_HEADER_ID_START + 387;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_REG_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 388;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_VOL_INVALD_INPUT
            = MEDIA_SRV_HEADER_ID_START + 389;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_UPDATE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 390;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_BTN_LESS_UPDATE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 391;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_BTN_LESS_INVALD_INPUT
            = MEDIA_SRV_HEADER_ID_START + 392;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_BTN_LESS_REG_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 393;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_INVALD_INPUT
            = MEDIA_SRV_HEADER_ID_START + 394;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_TWO_BTN_POPUP_INFO
            = MEDIA_SRV_HEADER_ID_START + 395;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_TWO_BUTTON_UPDATE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 396;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_TWO_BUTTON_REG_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 397;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_TWO_BUTTON_INVALD_INPUT
            = MEDIA_SRV_HEADER_ID_START + 398;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_ONE_BTN_POPUP_INFO
            = MEDIA_SRV_HEADER_ID_START + 399;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_ONE_BTN_RESULT
            = MEDIA_SRV_HEADER_ID_START + 400;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_ONE_BTN_UPDATE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 401;
    public static final int MEDIA_SRV_POPUP_MGR_RECEIPT_NUM
            = MEDIA_SRV_HEADER_ID_START + 402;
    public static final int MEDIA_SRV_POPUP_MGR_SHOW_ONE_BTN_REG_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 403;
    public static final int MEDIA_SRV_POPUP_MGR_HIDE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 404;
    public static final int MEDIA_SRV_POPUP_MGR_HIDE_INVALID_ID
            = MEDIA_SRV_HEADER_ID_START + 405;
    public static final int MEDIA_SRV_POPUP_MGR_ACTION
            = MEDIA_SRV_HEADER_ID_START + 406;
    public static final int MEDIA_SRV_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN
            = MEDIA_SRV_HEADER_ID_START + 407;
    public static final int MEDIA_SRV_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN1
            = MEDIA_SRV_HEADER_ID_START + 408;
    public static final int MEDIA_SRV_POPUP_MGR_HANDLE_BROADCAST_CLICK_SINGLE_BTN2
            = MEDIA_SRV_HEADER_ID_START + 409;
    public static final int MEDIA_SRV_POPUP_MGR_DEFAULT
            = MEDIA_SRV_HEADER_ID_START + 410;
    public static final int MEDIA_SRV_POPUP_MGR_POPUP_ID_INVALD
            = MEDIA_SRV_HEADER_ID_START + 411;
    public static final int MEDIA_SRV_POPUP_MGR_HANDLE_BROADCAST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 412;
    public static final int MEDIA_SRV_POPUP_MGR_REG_POPUP_RECEIPT_NO
            = MEDIA_SRV_HEADER_ID_START + 413;
    public static final int MEDIA_SRV_POPUP_MGR_REG_POPUP_DTLS_POPUP_INFO
            = MEDIA_SRV_HEADER_ID_START + 414;
    public static final int MEDIA_SRV_POPUP_MGR_REG_POPUP_INVALD_INPUT
            = MEDIA_SRV_HEADER_ID_START + 415;
    public static final int MEDIA_SRV_POPUP_MGR_UNREG_POPUP_DTLS
            = MEDIA_SRV_HEADER_ID_START + 416;
    public static final int MEDIA_SRV_POPUP_MGR_UNREG_POPUP_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 417;
    public static final int MEDIA_SRV_POPUP_MGR_UNREG_POPUP_FAIL
            = MEDIA_SRV_HEADER_ID_START + 418;
    public static final int MEDIA_SRV_POPUP_MGR_POPUP_VISIBLE_CHECK
            = MEDIA_SRV_HEADER_ID_START + 419;
    public static final int MEDIA_SRV_PA_MGR_FAV_TO_HMI
            = MEDIA_SRV_HEADER_ID_START + 420;
    public static final int MEDIA_SRV_PA_MGR_FAV_TO_HMI_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 421;
    public static final int MEDIA_SRV_PA_MGR_FAV_FROM_HMI_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 422;
    public static final int MEDIA_SRV_PA_MGR_SRV_CONN_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 423;
    public static final int MEDIA_SRV_PA_MGR_SRV_DISCONN_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 424;
    public static final int MEDIA_SRV_PA_MGR_SET_SRC_ITEMS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 425;
    public static final int MEDIA_SRV_PA_MGR_GET_SRC_ITEMS
            = MEDIA_SRV_HEADER_ID_START + 426;
    public static final int MEDIA_SRV_PA_MGR_GET_SRC_ITEMS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 427;
    public static final int MEDIA_SRV_PA_MGR_LAST_SOURCE_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 428;
    public static final int MEDIA_SRV_PA_MGR_LAST_SRC_TO_HMI_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 429;
    public static final int MEDIA_SRV_PA_MGR_RAD_LAST_SRC_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 430;
    public static final int MEDIA_SRV_PA_MGR_GET_LAST_RAD_SRC_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 431;
    public static final int MEDIA_SRV_PA_MGR_INIT_SETTINGS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 432;
    public static final int MEDIA_SRV_PA_MGR_BAL_FADE_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 433;
    public static final int MEDIA_SRV_PA_MGR_BAL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 434;
    public static final int MEDIA_SRV_PA_MGR_FADE_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 435;
    public static final int MEDIA_SRV_PA_MGR_BAL_PIXEL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 436;
    public static final int MEDIA_SRV_PA_MGR_FADE_PIXEL_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 437;
    public static final int MEDIA_SRV_PA_MGR_AUTO_PLAY
            = MEDIA_SRV_HEADER_ID_START + 438;
    public static final int MEDIA_SRV_PA_MGR_SUR_SOUND
            = MEDIA_SRV_HEADER_ID_START + 439;
    public static final int MEDIA_SRV_PA_MGR_SPEED_ADJ_VOL
            = MEDIA_SRV_HEADER_ID_START + 440;
    public static final int MEDIA_SRV_PA_MGR_BASS
            = MEDIA_SRV_HEADER_ID_START + 441;
    public static final int MEDIA_SRV_PA_MGR_MID
            = MEDIA_SRV_HEADER_ID_START + 442;
    public static final int MEDIA_SRV_PA_MGR_TREB
            = MEDIA_SRV_HEADER_ID_START + 443;
    public static final int MEDIA_SRV_PA_MGR_LOUD
            = MEDIA_SRV_HEADER_ID_START + 444;
    public static final int MEDIA_SRV_PA_MGR_AUX_VOL
            = MEDIA_SRV_HEADER_ID_START + 445;
    public static final int MEDIA_SRV_PA_MGR_PA_INFO_CUR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 446;
    public static final int MEDIA_SRV_PA_MGR_PA_INFO_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 447;
    public static final int MEDIA_SRV_PA_MGR_ACCOUNT_VAL
            = MEDIA_SRV_HEADER_ID_START + 448;
    public static final int MEDIA_SRV_PA_MGR_BIND_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 449;
    public static final int MEDIA_SRV_PA_MGR_BIND_FAIL
            = MEDIA_SRV_HEADER_ID_START + 450;
    public static final int MEDIA_SRV_MTP_MGR_CONN
            = MEDIA_SRV_HEADER_ID_START + 451;
    public static final int MEDIA_SRV_MTP_MGR_CONN_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 452;
    public static final int MEDIA_SRV_MTP_MGR_DISCONN
            = MEDIA_SRV_HEADER_ID_START + 453;
    public static final int MEDIA_SRV_MTP_MGR_DISCONN_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 454;
    public static final int MEDIA_SRV_MTP_MGR_START_INDEX_STATUS
            = MEDIA_SRV_HEADER_ID_START + 455;
    public static final int MEDIA_SRV_MTP_MGR_DEV_ATTACHED_SRC_STATUS
            = MEDIA_SRV_HEADER_ID_START + 456;
    public static final int MEDIA_SRV_MTP_MGR_PLAY_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 457;
    public static final int MEDIA_SRV_MTP_MGR_START_SRC_TYPE_CHANGD
            = MEDIA_SRV_HEADER_ID_START + 458;
    public static final int MEDIA_SRV_MTP_MGR_START_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 459;
    public static final int MEDIA_SRV_MTP_LSNR_DEV_CONN
            = MEDIA_SRV_HEADER_ID_START + 460;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_CAT_LIST_SIZE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 461;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_CAT_LIST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 462;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_FOLDER_LIST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 463;
    public static final int MEDIA_SRV_MTP_INTERFACE_PLAY_USING_CNTXT_LIST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 464;
    public static final int MEDIA_SRV_MTP_INTERFACE_PLAY_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 465;
    public static final int MEDIA_SRV_MTP_INTERFACE_PAUSE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 466;
    public static final int MEDIA_SRV_MTP_INTERFACE_SKIP_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 467;
    public static final int MEDIA_SRV_MTP_INTERFACE_SEEK_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 468;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_REPEAT_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 469;
    public static final int MEDIA_SRV_MTP_INTERFACE_SET_REPEAT_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 470;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_CRNT_TRK_INFO_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 471;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_MTP_DEV_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 472;
    public static final int MEDIA_SRV_MTP_INTERFACE_SEARCH_MEDIA_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 473;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_CONN_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 474;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_CRNT_ALBUM_ART_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 475;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_INDXING_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 476;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_PL_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 477;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_ERR_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 478;
    public static final int MEDIA_SRV_MTP_INTERFACE_DEV_CONN_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 479;
    public static final int MEDIA_SRV_MTP_INTERFACE_GET_SEARCH_ITEM_SIZE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 480;
    public static final int MEDIA_SRV_USB_PLYR_INVALID_SEEK_DIR
            = MEDIA_SRV_HEADER_ID_START + 481;
    public static final int MEDIA_SRV_USB_PLYR_ERR_TYPE
            = MEDIA_SRV_HEADER_ID_START + 482;
    public static final int MEDIA_SRV_USB_PLYR_ON_PREPARE_EVENT_LSNR
            = MEDIA_SRV_HEADER_ID_START + 483;
    public static final int MEDIA_SRV_USB_PLYR_ON_PREPARE_IS_PAUSE_ACTN_PENDNG
            = MEDIA_SRV_HEADER_ID_START + 484;
    public static final int MEDIA_SRV_USB_PLYR_START_PLYR_CUR_PROGRESS
            = MEDIA_SRV_HEADER_ID_START + 485;
    public static final int MEDIA_SRV_USB_PLYR_SEEK_TO_VALUE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 486;
    public static final int MEDIA_SRV_USB_PLYR_PAUSE_PLYR_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 487;
    public static final int MEDIA_SRV_USB_PLYR_RESUME_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 488;
    public static final int MEDIA_SRV_USB_PLYR_STOP_PLYR_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 489;
    public static final int MEDIA_SRV_USB_PLYR_RESET_PLYR_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 490;
    public static final int MEDIA_SRV_USB_PLYR_RELEASE_PLYR_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 491;
    public static final int MEDIA_SRV_USB_PLYR_SONG_PATH
            = MEDIA_SRV_HEADER_ID_START + 492;
    public static final int MEDIA_SRV_USB_PLYR_SET_SRC_TO_PLYR_SET_DATA_SRC_IO_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 493;
    public static final int MEDIA_SRV_USB_PLYR_SET_SRC_TO_PLYR_SET_DATA_SRC_ILLEGAL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 494;
    public static final int MEDIA_SRV_USB_PLYR_GET_PL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 495;
    public static final int MEDIA_SRV_USB_PLYR_GET_PL_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 496;
    public static final int MEDIA_SRV_USB_PLYR_PREPARE_FOR_PL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 497;
    public static final int MEDIA_SRV_USB_PLYR_PREPARE_FOR_PL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 498;
    public static final int MEDIA_SRV_USB_PLYR_GET_ELASPSED_TIME_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 499;
    public static final int MEDIA_SRV_USB_PLYR_START_PLYR_PLAYING
            = MEDIA_SRV_HEADER_ID_START + 500;
    public static final int MEDIA_SRV_USB_PLYR_START_PLYR_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 501;
    public static final int MEDIA_SRV_IPOD_MGR_SRV_CONN
            = MEDIA_SRV_HEADER_ID_START + 502;
    public static final int MEDIA_SRV_IPOD_MGR_SRV_CONN_EXCEPN
            = MEDIA_SRV_HEADER_ID_START + 503;
    public static final int MEDIA_SRV_IPOD_MGR_SRV_DISCONN_EXCEPN
            = MEDIA_SRV_HEADER_ID_START + 504;
    public static final int MEDIA_SRV_IPOD_MGR_SRV_DISCONN
            = MEDIA_SRV_HEADER_ID_START + 505;
    public static final int MEDIA_SRV_IPOD_MGR_INVALD_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 506;
    public static final int MEDIA_SRV_IPOD_MGR_START_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 507;
    public static final int MEDIA_SRV_IPOD_MGR_START_IPOD_SRC_READY
            = MEDIA_SRV_HEADER_ID_START + 508;
    public static final int MEDIA_SRV_IPOD_MGR_START_NO_MEDIA_FILES
            = MEDIA_SRV_HEADER_ID_START + 509;
    public static final int MEDIA_SRV_IPOD_MGR_DEV_ATTACHED_SRC_STATUS
            = MEDIA_SRV_HEADER_ID_START + 510;
    public static final int MEDIA_SRV_IPOD_MGR_DEV_DETACHED_SRL_NUM
            = MEDIA_SRV_HEADER_ID_START + 511;
    public static final int MEDIA_SRV_IPOD_MGR_PLAY_EIS_ABNORMAL_STATE
            = MEDIA_SRV_HEADER_ID_START + 512;
    public static final int MEDIA_SRV_IPOD_MGR_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 513;
    public static final int MEDIA_SRV_IPOD_MGR_DEV_ATTACHED_SRL_NUM
            = MEDIA_SRV_HEADER_ID_START + 514;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 515;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_PORT_MATCH
            = MEDIA_SRV_HEADER_ID_START + 516;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_PORT_NOT_MATCH
            = MEDIA_SRV_HEADER_ID_START + 517;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_CUR_PORT_ID
            = MEDIA_SRV_HEADER_ID_START + 518;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_SEEK_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 519;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_ERR
            = MEDIA_SRV_HEADER_ID_START + 520;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_NO_ERR
            = MEDIA_SRV_HEADER_ID_START + 521;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_ERR_DEFAULT
            = MEDIA_SRV_HEADER_ID_START + 522;
    public static final int MEDIA_SRV_IPOD_MGR_CHK_IPOD_LIST
            = MEDIA_SRV_HEADER_ID_START + 523;
    public static final int MEDIA_SRV_IPOD_MGR_CHK_IPOD_STATUS_SRC_STATUS
            = MEDIA_SRV_HEADER_ID_START + 524;
    public static final int MEDIA_SRV_IPOD_MGR_GET_PORT_DEFAULT
            = MEDIA_SRV_HEADER_ID_START + 525;
    public static final int MEDIA_SRV_IPOD_MGR_MAP_IPOD_CONN_STATUS_DEFAULT
            = MEDIA_SRV_HEADER_ID_START + 526;
    public static final int MEDIA_SRV_IPOD_INTERFACE_PL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 527;
    public static final int MEDIA_SRV_IPOD_INTERFACE_PAUSE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 528;
    public static final int MEDIA_SRV_IPOD_INTERFACE_SKIP_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 529;
    public static final int MEDIA_SRV_IPOD_INTERFACE_JUMP_TO_POS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 530;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_SHUFFLE_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 531;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_PL_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 532;
    public static final int MEDIA_SRV_IPOD_INTERFACE_SET_SHUFFLE_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 533;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_REPEAT_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 534;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_CRNT_TRK_INFO_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 535;
    public static final int MEDIA_SRV_IPOD_INTERFACE_SET_REPEAT_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 536;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_ERR_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 537;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_CAT_LIST_SIZE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 538;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_INDEXING_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 539;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_MEDIA_COUNT_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 540;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_CRNT_ALBUM_ART_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 541;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_CAT_LIST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 542;
    public static final int MEDIA_SRV_IPOD_INTERFACE_SEEK_MEDIA_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 543;
    public static final int MEDIA_SRV_IPOD_INTERFACE_PL_CRNT_SELECTION_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 544;
    public static final int MEDIA_SRV_IPOD_INTERFACE_SEARCH_DB_RECORD_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 545;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_ABC_INDEX_TABLE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 546;
    public static final int MEDIA_SRV_IPOD_INTERFACE_EXIT_BROWSE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 547;
    public static final int MEDIA_SRV_IPOD_INTERFACE_EXCE_START_PL_SEQ_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 548;
    public static final int MEDIA_SRV_IPOD_INTERFACE_EXCE_STOP_PL_SEQ_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 549;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_SEARCH_CHAR_CANDIDATES_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 550;
    public static final int MEDIA_SRV_IPOD_INTERFACE_GET_SEARCH_CHAR_CANDIDATES_VALUE
            = MEDIA_SRV_HEADER_ID_START + 551;
    public static final int MEDIA_SRV_SRC_FAC_REG_PDT_NOT_RECOG_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 552;
    public static final int MEDIA_SRV_SRC_FAC_INIT_SRC_SUP_SRV_COUNT
            = MEDIA_SRV_HEADER_ID_START + 553;
    public static final int MEDIA_SRV_SRC_FAC_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 554;
    public static final int MEDIA_SRV_SRC_FAC_GET_SRC_MGR_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 555;
    public static final int MEDIA_SRV_SRC_FAC_GET_SUP_SRV_COUNT
            = MEDIA_SRV_HEADER_ID_START + 556;
    public static final int MEDIA_SRV_DD_MGR_GET_JUDGEMENT_STATE_RESTRICTION_STATE
            = MEDIA_SRV_HEADER_ID_START + 557;
    public static final int MEDIA_SRV_DD_MGR_GET_JUDGEMENT_STATE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 558;
    public static final int MEDIA_SRV_DD_MGR_ON_STATE_CHNGD_JUDGE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 559;
    public static final int MEDIA_SRV_DD_MGR_ON_STATE_CHNGD_RESTRICTION_STATE
            = MEDIA_SRV_HEADER_ID_START + 560;
    public static final int MEDIA_SRV_DD_MGR_ON_STATE_CHNGD_INSIDE_RESTRICTION_STATE
            = MEDIA_SRV_HEADER_ID_START + 561;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_DEV_ID_SRC
            = MEDIA_SRV_HEADER_ID_START + 562;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_DEV_ID
            = MEDIA_SRV_HEADER_ID_START + 563;
    public static final int MEDIA_SRV_DB_MGR_LAST_FILE_INDEX
            = MEDIA_SRV_HEADER_ID_START + 564;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_TIME_POS
            = MEDIA_SRV_HEADER_ID_START + 565;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_FILE_NAME_SRC
            = MEDIA_SRV_HEADER_ID_START + 566;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_FILE_NAME
            = MEDIA_SRV_HEADER_ID_START + 567;
    public static final int MEDIA_SRV_DB_MGR_GET_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 568;
    public static final int MEDIA_SRV_DB_MGR_SET_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 569;
    public static final int MEDIA_SRV_DB_MGR_GET_REPEAT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 570;
    public static final int MEDIA_SRV_DB_MGR_SET_REPEAT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 571;
    public static final int MEDIA_SRV_DB_MGR_GET_LAST_BRW_CNTXT_ITM_ID
            = MEDIA_SRV_HEADER_ID_START + 572;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_CAT_LIST_ID
            = MEDIA_SRV_HEADER_ID_START + 573;
    public static final int MEDIA_SRV_DB_MGR_GET_LAST_BRW_CNTXT_DTLS
            = MEDIA_SRV_HEADER_ID_START + 574;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_BRW_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 575;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_CAT_LIST_ID_LEN
            = MEDIA_SRV_HEADER_ID_START + 576;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_FLDR_LIST_ID_LEN
            = MEDIA_SRV_HEADER_ID_START + 577;
    public static final int MEDIA_SRV_DB_MGR_GET_DEV_ELAPSED_TIME_AND_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 578;
    public static final int MEDIA_SRV_DB_MGR_SET_DEV_ELAPSED_TIME
            = MEDIA_SRV_HEADER_ID_START + 579;
    public static final int MEDIA_SRV_DB_MGR_GET_DEV_MEM_INSERTION_AND_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 580;
    public static final int MEDIA_SRV_DB_MGR_GET_DIAG_DATA_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 581;
    public static final int MEDIA_SRV_DB_MGR_SET_DEV_MEM_INSERTION
            = MEDIA_SRV_HEADER_ID_START + 582;
    public static final int MEDIA_SRV_DB_MGR_GET_DEV_MEM_INDEXING_AND_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 583;
    public static final int MEDIA_SRV_DB_MGR_SET_DEV_MEM_INDEXING
            = MEDIA_SRV_HEADER_ID_START + 584;
    public static final int MEDIA_SRV_DB_MGR_CREATE_SRC_UPDATE
            = MEDIA_SRV_HEADER_ID_START + 585;
    public static final int MEDIA_SRV_DB_MGR_CREATE_SRC_ENTRY_EXIST
            = MEDIA_SRV_HEADER_ID_START + 586;
    public static final int MEDIA_SRV_DB_MGR_GET_PROPERTY_VALUE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 587;
    public static final int MEDIA_SRV_DB_MGR_LAST_USER_PAUSE_STATE
            = MEDIA_SRV_HEADER_ID_START + 588;
    public static final int MEDIA_SRV_DIAG_DT_INSERT_ENTRY_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 589;
    public static final int MEDIA_SRV_DIAG_DT_INSERT_ENTRY_INSERT_ID
            = MEDIA_SRV_HEADER_ID_START + 590;
    public static final int MEDIA_SRV_DIAG_DT_INSERT_ENTRY_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 591;
    public static final int MEDIA_SRV_DIAG_DT_GET_DIAG_DATA_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 592;
    public static final int MEDIA_SRV_DIAG_DT_GET_DIAG_DATA_CURSOR_INVALD_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 593;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_ELAPSED_TIME_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 594;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_ELAPSED_TIME
            = MEDIA_SRV_HEADER_ID_START + 595;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_ELAPSED_TIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 596;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INSERTIONS_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 597;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INSERTIONS
            = MEDIA_SRV_HEADER_ID_START + 598;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INSERTIONS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 599;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INDEXING_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 600;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INDEXING
            = MEDIA_SRV_HEADER_ID_START + 601;
    public static final int MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INDEXING_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 602;
    public static final int MEDIA_SRV_SRC_ST_INSERT_ID
            = MEDIA_SRV_HEADER_ID_START + 603;
    public static final int MEDIA_SRV_SRC_ST_INSERT_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 604;
    public static final int MEDIA_SRV_SRC_ST_GET_ST_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 605;
    public static final int MEDIA_SRV_SRC_ST_GET_ST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 606;
    public static final int MEDIA_SRV_SRC_ST_GET_ALL_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 607;
    public static final int MEDIA_SRV_SRC_ST_GET_ALL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 608;
    public static final int MEDIA_SRV_SRC_ST_GET_REP_STATUS_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 609;
    public static final int MEDIA_SRV_SRC_ST_GET_REP_STATUS
            = MEDIA_SRV_HEADER_ID_START + 610;
    public static final int MEDIA_SRV_SRC_ST_GET_REP_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 611;
    public static final int MEDIA_SRV_SRC_ST_GET_SHUF_STATUS_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 612;
    public static final int MEDIA_SRV_SRC_ST_SHUF_STATUS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 613;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_DEV_ID_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 614;
    public static final int MEDIA_SRV_SRC_ST_SHUF_STATUS
            = MEDIA_SRV_HEADER_ID_START + 615;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_DEV_ID
            = MEDIA_SRV_HEADER_ID_START + 616;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_DEV_ID_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 617;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_FILE_INDEX_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 618;
    public static final int MEDIA_SRV_SRC_GET_LAST_FILE_INDEX_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 619;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_TIME_POS_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 620;
    public static final int MEDIA_SRV_SRC_GET_LAST_FILE_INDEX
            = MEDIA_SRV_HEADER_ID_START + 621;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_TIME_POS
            = MEDIA_SRV_HEADER_ID_START + 622;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_TIME_POS_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 623;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_FILE_NAME_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 624;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_FILE_NAME
            = MEDIA_SRV_HEADER_ID_START + 625;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_FILE_NAME_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 626;
    public static final int MEDIA_SRV_SRC_ST_GET_CAT_TYPE_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 627;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_CAT_TYPE
            = MEDIA_SRV_HEADER_ID_START + 628;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_CAT_TYPE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 629;
    public static final int MEDIA_SRV_SRC_ST_GET_ITM_ID_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 630;
    public static final int MEDIA_SRV_SRC_ST_GET_ITEM_ID
            = MEDIA_SRV_HEADER_ID_START + 631;
    public static final int MEDIA_SRV_SRC_ST_GET_ITEM_ID_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 632;
    public static final int MEDIA_SRV_SRC_ST_GET_LIST_TYPE_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 633;
    public static final int MEDIA_SRV_SRC_ST_GET_LIST_TYPE
            = MEDIA_SRV_HEADER_ID_START + 634;
    public static final int MEDIA_SRV_SRC_ST_GET_LIST_TYPE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 635;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_CAT_LIST_ITM_ID_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 636;
    public static final int MEDIA_SRV_SRC_ST_CAT_LIST_ITEM_ID
            = MEDIA_SRV_HEADER_ID_START + 637;
    public static final int MEDIA_SRV_SRC_ST_CAT_LIST_ITEM_ID_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 638;
    public static final int MEDIA_SRV_SRC_ST_GET_FLDR_FILE_LIST_ITM_ID_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 639;
    public static final int MEDIA_SRV_SRC_ST_FOLDER_GET_FLDER_FILE_LIST_ITEM_ID
            = MEDIA_SRV_HEADER_ID_START + 640;
    public static final int MEDIA_SRV_SRC_ST_FOLDER_GET_FLDER_FILE_LIST_ITEM_ID_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 641;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_USER_PAUSED_STATE_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 642;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_USER_PAUSED_STATE
            = MEDIA_SRV_HEADER_ID_START + 643;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_USER_PAUSED_STATE_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 644;
    public static final int MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_CPU_COM
            = MEDIA_SRV_HEADER_ID_START + 645;
    public static final int MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 646;
    public static final int MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_STS_CNCT_NOT_AUX
            = MEDIA_SRV_HEADER_ID_START + 647;
    public static final int MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_STS_DCNCT_NOT_AUX
            = MEDIA_SRV_HEADER_ID_START + 648;
    public static final int MEDIA_SRV_AUX_MGR_EPOC_TIME
            = MEDIA_SRV_HEADER_ID_START + 649;
    public static final int MEDIA_SRV_AUX_MGR_INVALID_EPOC_TIME
            = MEDIA_SRV_HEADER_ID_START + 650;
    public static final int MEDIA_SRV_AUX_MGR_START_EIS_STATE_ABNORMAL
            = MEDIA_SRV_HEADER_ID_START + 651;
    public static final int MEDIA_SRV_AUX_MGR_START_CONN_STS_DISCONNECTED
            = MEDIA_SRV_HEADER_ID_START + 652;
    public static final int MEDIA_SRV_AUX_MGR_ON_EIS_STATE_CHANGE_EIS_STATE
            = MEDIA_SRV_HEADER_ID_START + 653;
    public static final int MEDIA_SRV_BT_MGR_ON_SRV_CNCT_SRV_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 654;
    public static final int MEDIA_SRV_BT_MGR_ON_SRV_CNCT_SRV_NOT_READY
            = MEDIA_SRV_HEADER_ID_START + 655;
    public static final int MEDIA_SRV_BT_MGR_ON_SRV_CNCT_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 656;
    public static final int MEDIA_SRV_BT_MGR_SRV_ON_SRV_DCNCT_DISCONN_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 657;
    public static final int MEDIA_SRV_BT_MGR_ON_SRV_DCNCT_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 658;
    public static final int MEDIA_SRV_BT_MGR_TASK_EXE_NOT_ON_SRC_SWITCH
            = MEDIA_SRV_HEADER_ID_START + 659;
    public static final int MEDIA_SRV_BT_MGR_TASK_EXE_CONN_STS_DISCONN
            = MEDIA_SRV_HEADER_ID_START + 660;
    public static final int MEDIA_SRV_BT_MGR_PLAY_EIS_STATE_ABNORMAL
            = MEDIA_SRV_HEADER_ID_START + 661;
    public static final int MEDIA_SRV_BT_MGR_SRV_BIND
            = MEDIA_SRV_HEADER_ID_START + 662;
    public static final int MEDIA_SRV_BT_MGR_START_EIS_STATE_ABNORMAL
            = MEDIA_SRV_HEADER_ID_START + 663;
    public static final int MEDIA_SRV_BT_MGR_ON_EIS_STATE_CHANGE_EIS_STATE_ABNORMAL
            = MEDIA_SRV_HEADER_ID_START + 664;
    public static final int MEDIA_SRV_BT_MGR_GET_DEVICE_NAME_DEVICE_NAME
            = MEDIA_SRV_HEADER_ID_START + 665;
    public static final int MEDIA_SRV_BT_MGR_NTFY_PLAY_STS_CUR_SRC_BTA
            = MEDIA_SRV_HEADER_ID_START + 666;
    public static final int MEDIA_SRV_BT_MGR_NTFY_TRACK_CHANGE_CUR_SRC_BTA
            = MEDIA_SRV_HEADER_ID_START + 667;
    public static final int MEDIA_SRV_BT_MGR_NTFY_CONN_STS_DEV_NAME
            = MEDIA_SRV_HEADER_ID_START + 668;
    public static final int MEDIA_SRV_BT_MGR_NTFY_CONN_STS_CUR_SRC_NOT_BTA
            = MEDIA_SRV_HEADER_ID_START + 669;
    public static final int MEDIA_SRV_BT_MGR_NTFY_SEEK_CHANGE_CUR_SRC_BTA
            = MEDIA_SRV_HEADER_ID_START + 670;
    public static final int MEDIA_SRV_BT_MGR_NTFY_PROFILE_TYPE_CONN_PROFILE_DTLS
            = MEDIA_SRV_HEADER_ID_START + 671;
    public static final int MEDIA_SRV_BT_MGR_CALCULATE_ELAP_TIME_STOP_EPOC_TIMER
            = MEDIA_SRV_HEADER_ID_START + 672;
    public static final int MEDIA_SRV_BT_MGR_STOP_EPOC_TIMER_ELAPSED_TIME
            = MEDIA_SRV_HEADER_ID_START + 673;
    public static final int MEDIA_SRV_BT_MGR_TOP_EPOC_TIMER_INVALD_EPOC_TIME
            = MEDIA_SRV_HEADER_ID_START + 674;
    public static final int MEDIA_SRV_BT_MGR_A2DP_CONNECTION_STATUS
            = MEDIA_SRV_HEADER_ID_START + 675;
    public static final int MEDIA_SRV_BT_MGR_GETCONNECTION_ISDELAYEDCHECK_TRUE
            = MEDIA_SRV_HEADER_ID_START + 676;
    public static final int MEDIA_SRV_BT_MGR_GETCONNECTION_ISDELAYEDCHECK_FALSE
            = MEDIA_SRV_HEADER_ID_START + 677;
    public static final int MEDIA_SRV_BT_MGR_START_BTA_SOURCE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 678;
    public static final int MEDIA_SRV_BT_MGR_STOP_BTA_ISDELAYEDCHECK_TRUE
            = MEDIA_SRV_HEADER_ID_START + 679;
    public static final int MEDIA_SRV_BT_MGR_DELAYEDCHECK_ENTRY
            = MEDIA_SRV_HEADER_ID_START + 680;
    public static final int MEDIA_SRV_BT_MGR_DELAYEDCHECK_RUN_ENTRY
            = MEDIA_SRV_HEADER_ID_START + 681;
    public static final int MEDIA_SRV_BT_MGR_DELAYEDCHECK_RUN_EXIT_BTA_DISCON
            = MEDIA_SRV_HEADER_ID_START + 682;
    public static final int MEDIA_SRV_BT_LSNR_NTFY_BT_DEVICE_CONN_NOTIFY_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 683;
    public static final int MEDIA_SRV_BT_LSNR_NTFY_PROFILE_TEPE_CONN_PROFILE_DTLS
            = MEDIA_SRV_HEADER_ID_START + 684;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_CAT_LIST_SIZE_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 685;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_CAT_LIST_ITEMS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 686;
    public static final int MEDIA_SRV_BT_INTERFACE_PLAY_USE_CONTEXT_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 687;
    public static final int MEDIA_SRV_BT_INTERFACE_PLAY_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 688;
    public static final int MEDIA_SRV_BT_INTERFACE_PAUSE_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 689;
    public static final int MEDIA_SRV_BT_INTERFACE_SKIP_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 690;
    public static final int MEDIA_SRV_BT_INTERFACE_SEEK_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 691;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_REPEAT_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 692;
    public static final int MEDIA_SRV_BT_INTERFACE_SET_REPEAT_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 693;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_SHUFFLE_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 694;
    public static final int MEDIA_SRV_BT_INTERFACE_SET_SHUFFLE_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 695;
    public static final int MEDIA_SRV_BT_INTERFACE_JUMP_TO_POS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 696;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_CURR_TRACK_INFO_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 697;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_BT_DEVICE_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 698;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_CONN_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 699;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_CURR_ALBUM_ART_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 700;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_INDEX_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 701;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_PLAT_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 702;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_ERROR_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 703;
    public static final int MEDIA_SRV_BT_INTERFACE_EXIT_BRWSE_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 704;
    public static final int MEDIA_SRV_BT_INTERFACE_EXIT_LIST_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 705;
    public static final int MEDIA_SRV_MGR_SWITCH_TO_LAST_AVAILABLE_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 706;
    public static final int MEDIA_SRV_PA_MGR_SET_LAST_SOURCE_ITEMS
            = MEDIA_SRV_HEADER_ID_START + 707;
    public static final int MEDIA_SRV_PA_MGR_GET_LAST_SOURCE_ITEMS
            = MEDIA_SRV_HEADER_ID_START + 708;
    public static final int MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_FAST_PLAYLIST_READY
            = MEDIA_SRV_HEADER_ID_START + 709;
    public static final int MEDIA_SRV_MGR_USB_DEVICE_READY_MEDIA_SRV_NOT_READY
            = MEDIA_SRV_HEADER_ID_START + 710;
    public static final int MEDIA_SRV_MGR_USB_PLAYLIST_ACTV_SRV_TYPE_SAME
            = MEDIA_SRV_HEADER_ID_START + 711;
    public static final int MEDIA_SRV_MGR_ON_APP_STOP_IS_MEDIA_SRV_READY
            = MEDIA_SRV_HEADER_ID_START + 712;
    public static final int MEDIA_SRV_AUD_MGR_REQ_IGNR_VOL_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 713;
    public static final int MEDIA_SRV_BT_MGR_NTFY_A2DP_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 714;
    public static final int MEDIA_SRV_BT_MGR_NTFY_A2DP_CONN_USB
            = MEDIA_SRV_HEADER_ID_START + 715;
    public static final int MEDIA_SRV_BT_MGR_NTFY_A2DP_CONN_RESULT
            = MEDIA_SRV_HEADER_ID_START + 716;
    public static final int MEDIA_SRV_IPOD_MGR_NTFY_A2DP_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 717;
    public static final int MEDIA_SRV_IPOD_MGR_NTFY_A2DP_CONN_PORT
            = MEDIA_SRV_HEADER_ID_START + 718;
    public static final int MEDIA_SRV_BT_MGR_NTFY_A2DP_CONN_SAME_STATUS
            = MEDIA_SRV_HEADER_ID_START + 719;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_IPOD_A2DP_STATUS
            = MEDIA_SRV_HEADER_ID_START + 720;
    public static final int MEDIA_SRV_USB_MGR_IS_MEDIA_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 721;
    public static final int MEDIA_SRV_USB_MGR_UPDATE_INDEXING_SCAN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 722;
    public static final int MEDIA_SRV_USB_MGR_NO_FILE_PARTITION_NEXT_VOLUME
            = MEDIA_SRV_HEADER_ID_START + 723;
    public static final int MEDIA_SRV_MGR_LAST_AMM_AUD_SRC_ID
            = MEDIA_SRV_HEADER_ID_START + 724;
    public static final int MEDIA_SRV_MGR_ON_APP_START
            = MEDIA_SRV_HEADER_ID_START + 725;
    public static final int MEDIA_SRV_MGR_ON_APP_RESTART
            = MEDIA_SRV_HEADER_ID_START + 726;
    public static final int MEDIA_SRV_MGR_ON_APP_RESUME
            = MEDIA_SRV_HEADER_ID_START + 727;
    public static final int MEDIA_SRV_MGR_START_APPLICATION
            = MEDIA_SRV_HEADER_ID_START + 728;
    public static final int MEDIA_SRV_ON_CREATE
            = MEDIA_SRV_HEADER_ID_START + 729;
    public static final int MEDIA_SRV_ON_START_COMMAND
            = MEDIA_SRV_HEADER_ID_START + 730;
    public static final int MEDIA_SRV_REG_ESM_SRV_MNGR
            = MEDIA_SRV_HEADER_ID_START + 731;
    public static final int MEDIA_SRV_ON_REG_ESM_SRV_MNGR
            = MEDIA_SRV_HEADER_ID_START + 732;
    public static final int MEDIA_SRV_BIND_ESM_SRV_MNGR
            = MEDIA_SRV_HEADER_ID_START + 733;
    public static final int MEDIA_SRV_MGR_LAST_AUX_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 734;
    public static final int MEDIA_SRV_MGR_LAST_USB1_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 735;
    public static final int MEDIA_SRV_MGR_LAST_USB2_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 736;
    public static final int MEDIA_SRV_MGR_LAST_CONNECTED_USB_SOURCE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 737;
    public static final int MEDIA_SRV_SETTINGS_MGR_FADE_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 738;
    public static final int MEDIA_SRV_IPOD_MGR_GET_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 739;
    public static final int MEDIA_SRV_IPOD_MGR_CHK_IPOD_LIST_EMPTY
            = MEDIA_SRV_HEADER_ID_START + 740;
    public static final int MEDIA_SRV_IPOD_INTERFACE_PLAY
            = MEDIA_SRV_HEADER_ID_START + 741;
    public static final int MEDIA_SRV_IPOD_INTERFACE_PAUSE
            = MEDIA_SRV_HEADER_ID_START + 742;
    public static final int MEDIA_SRV_IPOD_MGR_ON_IPOD_INIT_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 743;
    public static final int MEDIA_SRV_MGR_IGNORE_VOLUME_CHANGE_MUTE_ON_NOT_SEND
            = MEDIA_SRV_HEADER_ID_START + 744;
    public static final int MEDIA_SRV_MGR_IGNORE_VOLUME_CHANGE_MUTE_OFF_NOT_SEND
            = MEDIA_SRV_HEADER_ID_START + 745;
    public static final int MEDIA_SRV_PROJ_LISTNR_DEV_STATUS_DATA
            = MEDIA_SRV_HEADER_ID_START + 746;
    public static final int MEDIA_SRV_PROJ_LISTNR_DEV_CHANGE_ADDED_DATA
            = MEDIA_SRV_HEADER_ID_START + 747;
    public static final int MEDIA_SRV_PROJ_LISTNR_DEV_CHANGE_REMOVED_DATA
            = MEDIA_SRV_HEADER_ID_START + 748;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_USB_PORT_CORRECTED
            = MEDIA_SRV_HEADER_ID_START + 749;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_CAT_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 750;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_CAT_SONG_ID_LEN
            = MEDIA_SRV_HEADER_ID_START + 751;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_FLDR_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 752;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_FLDR_SONG_ID_LEN
            = MEDIA_SRV_HEADER_ID_START + 753;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_CAT_SONG_ID_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 754;
    public static final int MEDIA_SRV_SRC_ST_CAT_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 755;
    public static final int MEDIA_SRV_SRC_ST_CAT_SONG_ID_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 756;
    public static final int MEDIA_SRV_SRC_ST_GET_LAST_FLDR_SONG_ID_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 757;
    public static final int MEDIA_SRV_SRC_ST_FLDR_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 758;
    public static final int MEDIA_SRV_SRC_ST_FLDR_SONG_ID_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 759;
    public static final int MEDIA_SRV_USB_SCR_LAST_FOLDER_SONG_ID_FROM_HMI_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 760;
    public static final int MEDIA_SRV_USB_SCR_LAST_FOLDER_SONG_ID_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 761;
    public static final int MEDIA_SRV_USB_SCR_LAST_FOLDER_SONG_ID_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 762;
    public static final int MEDIA_SRV_USB_SCR_LAST_CAT_SONG_ID_FROM_HMI_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 763;
    public static final int MEDIA_SRV_USB_SCR_LAST_CAT_SONG_ID_FROM_HMI
            = MEDIA_SRV_HEADER_ID_START + 764;
    public static final int MEDIA_SRV_USB_SCR_LAST_CAT_SONG_ID_FROM_HMI_DB_SET_FAILED
            = MEDIA_SRV_HEADER_ID_START + 765;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_CAT_SONG_ID_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 766;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_CAT_SONG_ID_HASHCODE
            = MEDIA_SRV_HEADER_ID_START + 767;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_FLDR_SONG_ID_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 768;
    public static final int MEDIA_SRV_USB_SCR_GET_LAST_FLDR_SONG_ID_HASHCODE
            = MEDIA_SRV_HEADER_ID_START + 769;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 770;
    public static final int MEDIA_SRV_USB_SCR_GET_FOLDER_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 771;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_SONG_ROOT_ID
            = MEDIA_SRV_HEADER_ID_START + 772;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_SONG_ROOT_ID
            = MEDIA_SRV_HEADER_ID_START + 773;
    public static final int MEDIA_SRV_AUX_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 774;
    public static final int MEDIA_SRV_AUX_MGR_START
            = MEDIA_SRV_HEADER_ID_START + 775;
    public static final int MEDIA_SRV_AUX_MGR_STOP
            = MEDIA_SRV_HEADER_ID_START + 776;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_MOUNT_RECVD
            = MEDIA_SRV_HEADER_ID_START + 777;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_RECVD
            = MEDIA_SRV_HEADER_ID_START + 778;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_FILE_PATH_LAST_SONG_ID_HASH_CODE
            = MEDIA_SRV_HEADER_ID_START + 779;
    public static final int MEDIA_SRV_PROJ_MGR_SRV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 780;
    public static final int MEDIA_SRV_PROJ_MGR_DEV_MIRROR_MGR_SRV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 781;
    public static final int MEDIA_SRV_PROJ_MGR_DEV_MIRROR_MGR_SRV_DISCONNECTED
            = MEDIA_SRV_HEADER_ID_START + 782;
    public static final int MEDIA_SRV_PROJ_MGR_MUSIC_STATUS_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 783;
    public static final int MEDIA_SRV_PROJ_MGR_MEDIA_METADATA_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 784;
    public static final int MEDIA_SRV_PROJ_MGR_DEV_MIRROR_SRV_MGR_BIND
            = MEDIA_SRV_HEADER_ID_START + 785;
    public static final int MEDIA_SRV_PROJ_MGT_START
            = MEDIA_SRV_HEADER_ID_START + 786;
    public static final int MEDIA_SRV_PROJ_MGT_STOP
            = MEDIA_SRV_HEADER_ID_START + 787;
    public static final int MEDIA_SRV_PROJ_MGR_DEVICE_STATUS_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 788;
    public static final int MEDIA_SRV_PROJ_MGR_PLAY
            = MEDIA_SRV_HEADER_ID_START + 789;
    public static final int MEDIA_SRV_PROJ_MGR_SET_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 790;
    public static final int MEDIA_SRV_PROJ_MGR_SET_REPEAT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 791;
    public static final int MEDIA_SRV_PROJ_MGR_SKIP_DETAILS
            = MEDIA_SRV_HEADER_ID_START + 792;
    public static final int MEDIA_SRV_PROJ_MGR_GET_PLAY_STATUS
            = MEDIA_SRV_HEADER_ID_START + 793;
    public static final int MEDIA_SRV_PROJ_MGR_GET_CURRENT_TRACK_INFO
            = MEDIA_SRV_HEADER_ID_START + 794;
    public static final int MEDIA_SRV_PROJ_MGR_WIRED_DEV_CONNECTED_PORT_NUMBER
            = MEDIA_SRV_HEADER_ID_START + 795;
    public static final int MEDIA_SRV_PROJ_MGR_GET_ALBUM_ART_PATH_SAVE_IMAGE
            = MEDIA_SRV_HEADER_ID_START + 796;
    public static final int MEDIA_SRV_PROJ_MGR_SAVE_IMG_ALBUM_ART_PATH
            = MEDIA_SRV_HEADER_ID_START + 797;
    public static final int MEDIA_SRV_PROJ_MGR_SAVE_IMG_NEW_DIR
            = MEDIA_SRV_HEADER_ID_START + 798;
    public static final int MEDIA_SRV_PROJ_MGR_FAST_REWIND
            = MEDIA_SRV_HEADER_ID_START + 799;
    public static final int MEDIA_SRV_PROJ_MGR_FAST_FORWARD
            = MEDIA_SRV_HEADER_ID_START + 800;
    public static final int MEDIA_SRV_PROJ_MGR_STOP_FAST_FORWARD_OR_REWIND
            = MEDIA_SRV_HEADER_ID_START + 801;
    public static final int MEDIA_SRV_PROJ_MGR_GET_REPEAT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 802;
    public static final int MEDIA_SRV_PROJ_MGR_GET_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 803;
    public static final int MEDIA_SRV_USB_PLYR_ERR_EXTRA
            = MEDIA_SRV_HEADER_ID_START + 804;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_FILE_PATH_FOLDER_ROOT_ID_HASH_CODE
            = MEDIA_SRV_HEADER_ID_START + 805;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_FILE_PATH_LAST_SONG_ID_HASH_CODE
            = MEDIA_SRV_HEADER_ID_START + 806;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_FILE_PATH_CATG_ROOT_ID_HASH_CODE
            = MEDIA_SRV_HEADER_ID_START + 807;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_SUBSCRIBE_LSNR
            = MEDIA_SRV_HEADER_ID_START + 808;
    public static final int MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_SWTCH_TO_USB
            = MEDIA_SRV_HEADER_ID_START + 809;
    public static final int MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_MEDIA_INIT_WAITING
            = MEDIA_SRV_HEADER_ID_START + 810;
    public static final int MEDIA_SRV_PROJ_MGR_CONNECTED_DEV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 811;
    public static final int MEDIA_SRV_PROJ_MGR_WIRELESS_DEV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 812;
    public static final int MEDIA_SRV_PROJ_MGR_EIS_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 813;
    public static final int MEDIA_SRV_PROJ_MGR_PAUSE
            = MEDIA_SRV_HEADER_ID_START + 814;
    public static final int MEDIA_SRV_PROJ_MGR_IS_METADATA_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 815;
    public static final int MEDIA_SRV_PROJ_MGR_PROJ_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 816;
    public static final int MEDIA_SRV_MGR_USB_DEVICE_READY
            = MEDIA_SRV_HEADER_ID_START + 817;
    public static final int MEDIA_SRV_SETTINGS_MGR_IS_SETTING_ABSENT
            = MEDIA_SRV_HEADER_ID_START + 818;
    public static final int MEDIA_SRV_MGR_SERVICE_INIT_COMPLETE
            = MEDIA_SRV_HEADER_ID_START + 819;
    public static final int MEDIA_SRV_IPOD_MGR_GET_REPEAT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 820;
    public static final int MEDIA_SRV_IPOD_MGR_GET_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 821;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_REPEAT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 822;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 823;
    public static final int MEDIA_SRV_IPOD_MGR_GET_PLAY_STATUS
            = MEDIA_SRV_HEADER_ID_START + 824;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_PLAY_STATUS
            = MEDIA_SRV_HEADER_ID_START + 825;
    public static final int MEDIA_SRV_PROJ_MGR_METADATA_INFO
            = MEDIA_SRV_HEADER_ID_START + 826;
    public static final int MEDIA_SRV_PROJ_MGR_DEVICE_ID_INFO
            = MEDIA_SRV_HEADER_ID_START + 827;
    public static final int MEDIA_SRV_DB_CREATE
            = MEDIA_SRV_HEADER_ID_START + 828;
    public static final int MEDIA_SRV_DB_UPGRADE
            = MEDIA_SRV_HEADER_ID_START + 829;
    public static final int MEDIA_SRV_SRC_ST_TABLE_ALTRD
            = MEDIA_SRV_HEADER_ID_START + 830;
    public static final int MEDIA_SRV_SRC_ST_TABLE_ALTRD_ADD_NEW_CLMN
            = MEDIA_SRV_HEADER_ID_START + 831;
    public static final int MEDIA_SRV_SRC_ST_TABLE_ALTRD_ADD_NEW_CLMN_INVALID
            = MEDIA_SRV_HEADER_ID_START + 832;
    public static final int MEDIA_SRV_SRC_ST_TABLE_ALTRD_ADD_NEW_CLMN_ALREADY_EXISTS
            = MEDIA_SRV_HEADER_ID_START + 833;
    public static final int MEDIA_SRV_SRC_ST_IS_CLMN_EXISTS_CLMN
            = MEDIA_SRV_HEADER_ID_START + 834;
    public static final int MEDIA_SRV_SRC_ST_IS_CLMN_EXISTS_STATUS
            = MEDIA_SRV_HEADER_ID_START + 835;
    public static final int MEDIA_SRV_DIAG_DT_TABLE_ALTRD
            = MEDIA_SRV_HEADER_ID_START + 836;
    public static final int MEDIA_SRV_DIAG_DT_IS_CLMN_EXISTS_CLMN
            = MEDIA_SRV_HEADER_ID_START + 837;
    public static final int MEDIA_SRV_DIAG_DT_GET_ST_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 838;
    public static final int MEDIA_SRV_DIAG_DT_GET_ST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 839;
    public static final int MEDIA_SRV_DIAG_DT_IS_CLMN_EXISTS_STATUS
            = MEDIA_SRV_HEADER_ID_START + 840;
    public static final int MEDIA_SRV_SHORT_DT_TABLE_ALTRD
            = MEDIA_SRV_HEADER_ID_START + 841;
    public static final int MEDIA_SRV_SHORT_DT_GET_CLMN_CLMN
            = MEDIA_SRV_HEADER_ID_START + 842;
    public static final int MEDIA_SRV_SHORT_DT_GET_ST_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 843;
    public static final int MEDIA_SRV_SHORT_DT_GET_ST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 844;
    public static final int MEDIA_SRV_SHORT_DT_IS_CLMN_EXISTS_STATUS
            = MEDIA_SRV_HEADER_ID_START + 845;
    public static final int MEDIA_SRV_DB_MGR_CREATE_DIAG_ENTRY_EXIST
            = MEDIA_SRV_HEADER_ID_START + 846;
    public static final int MEDIA_SRV_DIAG_DT_GET_ALL_CURSOR_INVALD
            = MEDIA_SRV_HEADER_ID_START + 847;
    public static final int MEDIA_SRV_DIAG_DT_GET_ALL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 848;
    public static final int MEDIA_SRV_DB_CONSTRUCTOR
            = MEDIA_SRV_HEADER_ID_START + 849;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_SCAN_INFO_UPDT_RECVD
            = MEDIA_SRV_HEADER_ID_START + 850;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_CONT_INFO_UPDT_RECVD
            = MEDIA_SRV_HEADER_ID_START + 851;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_MOUNT_START
            = MEDIA_SRV_HEADER_ID_START + 852;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_MOUNT_END
            = MEDIA_SRV_HEADER_ID_START + 853;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_START
            = MEDIA_SRV_HEADER_ID_START + 854;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_ON_UNMOUNT_END
            = MEDIA_SRV_HEADER_ID_START + 855;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_SCAN_INFO_UPDATE_START
            = MEDIA_SRV_HEADER_ID_START + 856;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_SCAN_INFO_UPDATE_END
            = MEDIA_SRV_HEADER_ID_START + 857;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_START
            = MEDIA_SRV_HEADER_ID_START + 858;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_CONTENT_UPDATE_END
            = MEDIA_SRV_HEADER_ID_START + 859;
    public static final int MEDIA_SRV_USB_MGR_SAVE_RESUME_PLAYBK_INFO_LAST_SONG_INFO
            = MEDIA_SRV_HEADER_ID_START + 860;
    public static final int MEDIA_SRV_USB_MGR_UPDATE_RESUME_PLAYBK_INFO_LAST_SONG_INFO
            = MEDIA_SRV_HEADER_ID_START + 861;
    public static final int MEDIA_SRV_USB_MGR_UPDATE_RESUME_PLAYBK_INFO_LAST_FILE_NAME
            = MEDIA_SRV_HEADER_ID_START + 862;
    public static final int MEDIA_SRV_PROJ_MGR_MEDIA_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 863;
    public static final int MEDIA_SRV_PROJ_MGR_MEDIA_REPEAT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 864;
    public static final int MEDIA_SRV_MGR_PROJ_DETACHED_DEV_INFO_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 865;
    public static final int MEDIA_SRV_MGR_PROJ_ATTACHED_DEV_INFO_SERIAL_NUM
            = MEDIA_SRV_HEADER_ID_START + 866;
    public static final int MEDIA_SRV_AUX_MGR_IS_SERVICE_INITIALIZED
            = MEDIA_SRV_HEADER_ID_START + 867;
    public static final  int MEDIA_SRV_PROJ_MGR_GET_DEVICE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 868;
    public static final  int MEDIA_SRV_PROJ_MGR_GET_CONNECTION_STATUS
            = MEDIA_SRV_HEADER_ID_START + 869;
    public static final  int MEDIA_SRV_PROJ_MGR_GET_RECEIVED_SOURCE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 870;
    public static final  int MEDIA_SRV_MGR_SERVICE_RESTARTED
            = MEDIA_SRV_HEADER_ID_START + 871;
    public static final  int MEDIA_SRV_MGR_ON_SRV_INIT_LAST_SRC_SET
            = MEDIA_SRV_HEADER_ID_START + 872;
    public static final  int MEDIA_SRV_MGR_ON_SRV_INIT_LAST_SRC_SET_ALREADY
            = MEDIA_SRV_HEADER_ID_START + 873;
    public static final  int MEDIA_SRV_MGR_HANDLE_PROJ_SRC_SRV_INVALID
            = MEDIA_SRV_HEADER_ID_START + 874;
    public static final  int MEDIA_SRV_MGR_HANDLE_PROJ_SRC_SRV_STILL_INVALID
            = MEDIA_SRV_HEADER_ID_START + 875;
    public static final  int MEDIA_SRV_PROJ_MGT_START_END
            = MEDIA_SRV_HEADER_ID_START + 876;
    public static final  int MEDIA_SRV_MGR_LAST_ACTIVE_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 877;
    public static final  int MEDIA_SRV_AUX_MGR_STOP_TIMER_ELAPSED_TIME
            = MEDIA_SRV_HEADER_ID_START + 878;
    public static final  int MEDIA_SRV_AUX_MGR_TIMER_NULL
            = MEDIA_SRV_HEADER_ID_START + 879;
    public static final  int MEDIA_SRV_BT_MGR_STOP_TIMER_ELAPSED_TIME
            = MEDIA_SRV_HEADER_ID_START + 880;
    public static final  int MEDIA_SRV_USB_MGR_PL_NORMAL_PLAY
            = MEDIA_SRV_HEADER_ID_START + 881;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_AUDIO_REPETITION
            = MEDIA_SRV_HEADER_ID_START + 882;
    public static final  int MEDIA_SRV_INTERFACE_SHOW_PROJECTION
            = MEDIA_SRV_HEADER_ID_START + 883;
    public static final  int MEDIA_SRV_USB_MGR_SET_SONG_TO_PLAYER
            = MEDIA_SRV_HEADER_ID_START + 884;
    public static final  int MEDIA_SRV_USB_MGR_POP_UP_THREAD_START
            = MEDIA_SRV_HEADER_ID_START + 885;
    public static final  int MEDIA_SRV_USB_MGR_PLAY_ON_STATUS
            = MEDIA_SRV_HEADER_ID_START + 886;
    public static final  int MEDIA_SRV_MGR_USB_TRACK_SHUFFLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 887;
    public static final  int MEDIA_SRV_MGR_USB_TRACK_SHUFFLE_LIST_MEDIA_LIST
            = MEDIA_SRV_HEADER_ID_START + 888;
    public static final  int MEDIA_SRV_MGR_USB_GET_SHUFFLED_SONG_INDEX
            = MEDIA_SRV_HEADER_ID_START + 889;
    public static final  int MEDIA_SRV_MGR_USB_GET_UNSHUFFLED_SONG_INDEX
            = MEDIA_SRV_HEADER_ID_START + 890;
    public static final  int MEDIA_USB_MGR_PL_CNTXT_IS_CRNT_LIST
            = MEDIA_SRV_HEADER_ID_START + 891;
    public static final  int MEDIA_USB_MGR_CRNT_TRK_INDEX_COUNT
            = MEDIA_SRV_HEADER_ID_START + 892;
    public static final  int MEDIA_USB_SCR_GET_TRK_LST_SIZE
            = MEDIA_SRV_HEADER_ID_START + 893;
    public static final int MEDIA_SRV_SCRN_MGR_TOP_ACTIVITY
            = MEDIA_SRV_HEADER_ID_START + 894;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_PROJECTION_MODE
            = MEDIA_SRV_HEADER_ID_START + 895;
    public static final int MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_RESPONSE_GROUP
            = MEDIA_SRV_HEADER_ID_START + 896;
    public static final int MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_RESPONSE_VOLUME_SIZE
            = MEDIA_SRV_HEADER_ID_START + 897;
    public static final int MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR
            = MEDIA_SRV_HEADER_ID_START + 898;
    public static final int MEDIA_SRV_SRC_FAC_AUDIO_MODE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 899;
    public static final int MEDIA_SRV_USB_MGR_AUDIO_MODE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 900;
    public static final int MEDIA_SRV_BT_MGR_AUDIO_MODE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 901;
    public static final int MEDIA_SRV_MTP_MGR_AUDIO_MODE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 902;
    public static final int MEDIA_SRV_IPOD_MGR_AUDIO_MODE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 903;
    public static final int MEDIA_SRV_AUX_MGR_AUDIO_MODE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 904;
    public static final int MEDIA_SRV_BT_MGR_NOTIFY_CONN_BTA_SOURCE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 905;
    public static final int MEDIA_SRV_BT_MGR_PAUSE_CALL_ON_NO_CARPLAY
            = MEDIA_SRV_HEADER_ID_START + 906;
    public static final int MEDIA_SRV_MGR_USB_HANDLE_SONG
            = MEDIA_SRV_HEADER_ID_START + 907;
    public static final int MEDIA_SRV_MTP_INTERFACE_IS_CURR_PLAY_LIST_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 908;
    public static final int MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_RESPONSE_VOLUME_REQUESTED_ID
            = MEDIA_SRV_HEADER_ID_START + 909;
    public static final int MEDIA_SRV_SETTINGS_MGR_VOL_ENTERTAINMENT_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 910;
    public static final int MEDIA_SRV_SETTINGS_MGR_VOL_NAVIGATION_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 911;
    public static final int MEDIA_SRV_SETTINGS_MGR_VOL_PHONE_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 912;
    public static final int MEDIA_SRV_SETTINGS_MGR_VOL_VR_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 913;
    public static final int MEDIA_SRV_MNGR_START_APP
            = MEDIA_SRV_HEADER_ID_START + 914;
    public static final int MEDIA_SRV_BT_INTERFACE_FORCE_STOP_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 915;
    public static final int MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR_PHONE_CALL
            = MEDIA_SRV_HEADER_ID_START + 916;
    public static final int MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR_PROJECTION_SOURCE_ACTION
            = MEDIA_SRV_HEADER_ID_START + 917;
    public static final int MEDIA_SRV_BT_INTERFACE_INIT_BTSERVICE_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 918;
    public static final int MEDIA_SRV_PROJ_MGR_DEVICE_STATUS_CHANGED_IS_ACTIVE
            = MEDIA_SRV_HEADER_ID_START + 919;
    public static final int MEDIA_SRV_PROJ_MGR_METADATA
            = MEDIA_SRV_HEADER_ID_START + 920;
    public static final int MEDIA_SRV_USB_SCR_RESUME_NEED
            = MEDIA_SRV_HEADER_ID_START + 921;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST_FIND_SIZE
            = MEDIA_SRV_HEADER_ID_START + 922;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST_ITEM_BROWSE_LOOP_START
            = MEDIA_SRV_HEADER_ID_START + 923;
    public static final int MEDIA_SRV_MTP_MGR_CHK_MTP_STATUS_SRC_STATUS
            = MEDIA_SRV_HEADER_ID_START + 924;
    public static final int MEDIA_SRV_MTP_MGR_MTP_DEVICE_NOT_CONNECTED_IN_THIS_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 925;
    public static final int MEDIA_SRV_MGR_AUDIO_MODE_VOLUME_INFO_NULL
            = MEDIA_SRV_HEADER_ID_START + 926;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST_ITEM_BROWSE_LOOP_STOP
            = MEDIA_SRV_HEADER_ID_START + 927;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_LOOP_START
            = MEDIA_SRV_HEADER_ID_START + 928;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_LOOP_STOP
            = MEDIA_SRV_HEADER_ID_START + 929;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_PLIST_LOOP_START
            = MEDIA_SRV_HEADER_ID_START + 930;
    public static final int MEDIA_SRV_USB_SCR_GET_CAT_PLIST_LOOP_STOP
            = MEDIA_SRV_HEADER_ID_START + 931;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_LOOP_START
            = MEDIA_SRV_HEADER_ID_START + 932;
    public static final int MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_LOOP_STOP
            = MEDIA_SRV_HEADER_ID_START + 933;
    public static final int MEDIA_SRV_USB_SCR_CAT_LIST1_ITEM_NUM_FIND_START
            = MEDIA_SRV_HEADER_ID_START + 934;
    public static final int MEDIA_SRV_USB_MGR_DEV_ATTACH_RESUME_SONG_INFO1
            = MEDIA_SRV_HEADER_ID_START + 935;
    public static final int MEDIA_SRV_USB_MGR_DEV_ATTACH_RESUME_SONG_INFO2
            = MEDIA_SRV_HEADER_ID_START + 936;
    public static final int MEDIA_SRV_MGR_EXTERNAL_INPUT_KEY_REGISTERED
            = MEDIA_SRV_HEADER_ID_START + 937;
    public static final int MEDIA_SRV_MGR_EXTERNAL_INPUT_KEY_UNREGISTERED
            = MEDIA_SRV_HEADER_ID_START + 938;
    public static final int MEDIA_SRV_MGR_EXTERNAL_INPUT_KEY_ALREADY_UNREGISTERED
            = MEDIA_SRV_HEADER_ID_START + 939;
    public static final int MEDIA_SRV_USB_MGR_PLAY_ON_STATUS_PLAYBACK_NOT_DONE
            = MEDIA_SRV_HEADER_ID_START + 940;
    public static final int MEDIA_SRV_USB_MGR_IS_PLAYLIST_READY_USB_NOT_ATTACHED
            = MEDIA_SRV_HEADER_ID_START + 941;
    public static final int MEDIA_SRV_USB_MGR_ON_CNT_UPDATE_LIST_SIZE
            = MEDIA_SRV_HEADER_ID_START + 942;
    public static final int MEDIA_SRV_AM_MGR_START_WAVE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 943;
    public static final int MEDIA_SRV_AM_MGR_PLAY_AM
            = MEDIA_SRV_HEADER_ID_START + 944;
    public static final int MEDIA_SRV_FM_MGR_START_WAVE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 945;
    public static final int MEDIA_SRV_FM_MGR_PLAY_FM
            = MEDIA_SRV_HEADER_ID_START + 946;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_COUNTRY_CODE
            = MEDIA_SRV_HEADER_ID_START + 947;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_VEHICLE_LINE_CONFIGURATION
            = MEDIA_SRV_HEADER_ID_START + 948;
    public static final int MEDIA_SRV_PROJ_MGR_COUNTRY_CODE
            = MEDIA_SRV_HEADER_ID_START + 949;
    public static final int MEDIA_SRV_PROJ_MGR_VEHICLE_MODEL
            = MEDIA_SRV_HEADER_ID_START + 950;
    public static final int MEDIA_SRV_PROJ_MGR_CARLIFE_NOT_SUPPORTED
            = MEDIA_SRV_HEADER_ID_START + 951;
    public static final int MEDIA_SRV_USB_MGR_START_NOTIFCTN_AVAIL
            = MEDIA_SRV_HEADER_ID_START + 952;
    public static final int MEDIA_SRV_SETTINGS_MGR_AUTO_PLAY_STATUS
            = MEDIA_SRV_HEADER_ID_START + 953;
    public static final int MEDIA_SRV_MGR_USB_DEVICE_READY_SOURCES
            = MEDIA_SRV_HEADER_ID_START + 954;
    public static final int MEDIA_SRV_USB_MGR_START_PLBK_HNDLR_THREAD
            = MEDIA_SRV_HEADER_ID_START + 955;
    public static final int MEDIA_SRV_USB_MGR_STOP_PLBK_HNDLR_THREAD
            = MEDIA_SRV_HEADER_ID_START + 956;
    public static final int MEDIA_SRV_USB_SCR_IS_VALID_FILE_PATH
            = MEDIA_SRV_HEADER_ID_START + 957;
    public static final int MEDIA_SRV_USB_MGR_PLAY_ON_STATUS_NULL_OBJECT
            = MEDIA_SRV_HEADER_ID_START + 958;
    public static final int MEDIA_SRV_MGR_SERVICE_RCVR_LAST_SRC
            = MEDIA_SRV_HEADER_ID_START + 959;
    public static final int MEDIA_SRV_MGR_SERVICE_IS_LAST_SRC_SET
            = MEDIA_SRV_HEADER_ID_START + 960;
    public static final int MEDIA_SRV_SCRN_MGR_ACTIVITY_STACK_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 961;
    public static final int MEDIA_SRV_SCRN_MGR_FOREGROUND_ACTIVITIES_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 962;
    public static final int MEDIA_SRV_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 963;
    public static final int MEDIA_SRV_PA_MGR_FAV_LIST_NULL
            = MEDIA_SRV_HEADER_ID_START + 964;
    public static final int MEDIA_SRV_MGR_SWITCH_SOURCE_PROF_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 965;
    public static final int MEDIA_SRV_PROJ_MGR_REPLACE_IMG_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 966;
    public static final int MEDIA_SRV_PA_MGR_SET_SHORTCUT_DATA
            = MEDIA_SRV_HEADER_ID_START + 967;
    public static final int MEDIA_SRV_PA_MGR_ADD_SHORTCUT_DATA
            = MEDIA_SRV_HEADER_ID_START + 968;
    public static final int MEDIA_SRV_PA_MGR_REMOVE_SHORTCUT_DATA
            = MEDIA_SRV_HEADER_ID_START + 969;
    public static final int MEDIA_SRV_PA_MGR_GET_SHORTCUT_DATA
            = MEDIA_SRV_HEADER_ID_START + 970;
    public static final int MEDIA_SRV_USB_MGR_REPLACE_IMG_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 971;
    public static final int MEDIA_SRV_MGR_SRC_HNDLE_MODE_ADVANCE_EMPTY_SRC_ITMS
            = MEDIA_SRV_HEADER_ID_START + 972;
    public static final int MEDIA_SRV_MGR_SRC_HNDLE_MODE_ADVANCE_EMPTY_FAV_SRC
            = MEDIA_SRV_HEADER_ID_START + 973;
    public static final int MEDIA_SRV_MGR_SRC_HNDLE_MODE_ADVANCE_DEF_SRC_ITEMS
            = MEDIA_SRV_HEADER_ID_START + 974;
    public static final int MEDIA_SRV_MGR_SRC_GET_DEF_SRC_SET
            = MEDIA_SRV_HEADER_ID_START + 975;
    public static final int MEDIA_SRV_PA_MGR_GET_DEF_FAV_SRCS
            = MEDIA_SRV_HEADER_ID_START + 976;
    public static final int MEDIA_SRV_PA_MGR_GET_DEF_FAV_SRCS_MARKET_AREA
            = MEDIA_SRV_HEADER_ID_START + 977;
    public static final int MEDIA_SRV_PA_MGR_GET_DEF_FAV_SRCS_LIST
            = MEDIA_SRV_HEADER_ID_START + 978;
    public static final int MEDIA_SRV_PROJ_MGR_PRESS_STATUS
            = MEDIA_SRV_HEADER_ID_START + 979;
    public static final int MEDIA_SRV_USB_MGR_EXTRACT_METADATA
            = MEDIA_SRV_HEADER_ID_START + 980;
    public static final int MEDIA_SRV_USB_MGR_EXTRACT_METADATA_SET_DATA_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 981;
    public static final int MEDIA_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_INIT
            = MEDIA_SRV_HEADER_ID_START + 982;
    public static final int MEDIA_SRV_PA_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 983;
    public static final int MEDIA_SRV_VF_SRV_MGR_CONNECTED_SIRI_SXM_STATUS
            = MEDIA_SRV_HEADER_ID_START + 984;
    public static final int MEDIA_SRV_VF_SRV_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 985;
    public static final int MEDIA_SRV_PA_MGR_SRV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 986;
    public static final int MEDIA_SRV_VF_SRV_MGR_SRV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 987;
    public static final int MEDIA_SRV_IPC_SRV_INIT
            = MEDIA_SRV_HEADER_ID_START + 988;
    public static final int MEDIA_SRV_USB_SCR_ON_MOUNTD_ACT_PLAY_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 989;
    public static final int MEDIA_SRV_PROJ_MGR_START_NOTIF_ALREADY_EXISTS
            = MEDIA_SRV_HEADER_ID_START + 990;
    public static final int MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 991;
    public static final int MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE_ERROR
            = MEDIA_SRV_HEADER_ID_START + 992;
    public static final int MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE_NULL
            = MEDIA_SRV_HEADER_ID_START + 993;
    public static final int MEDIA_SRV_INTERFACE_SHOW_PROJECTION_HIDPLAY
            = MEDIA_SRV_HEADER_ID_START + 994;
    public static final int MEDIA_SRV_INTERFACE_SHOW_PROJECTION_PLAY
            = MEDIA_SRV_HEADER_ID_START + 995;
    public static final int MEDIA_SRV_PROJ_MGR_HIDPLAY
            = MEDIA_SRV_HEADER_ID_START + 996;
    public static final int MEDIA_SRV_SCRN_MGR_SEND_BROADCAST_TO_HMI
            = MEDIA_SRV_HEADER_ID_START + 997;
    public static final int MEDIA_SRV_SCRN_MGR_START_TOP_ACTIVITY_HANDLER_THREAD
            = MEDIA_SRV_HEADER_ID_START + 998;
    public static final int MEDIA_SRV_MGR_ON_KEY_CB_CANCELLED
            = MEDIA_SRV_HEADER_ID_START + 999;
    public static final int MEDIA_SRV_SCRN_MGR_STOP_TOP_ACTIVITY_HANDLER_THREAD
            = MEDIA_SRV_HEADER_ID_START + 999;
    public static final int MEDIA_SRV_USB_SCR_GET_SEARCH_ITEM_SIZE_VALUES
            = MEDIA_SRV_HEADER_ID_START + 1000;
    public static final int MEDIA_SRV_USB_SCR_GET_SEARCH_ITEM_SIZE
            = MEDIA_SRV_HEADER_ID_START + 1001;
    public static final int MEDIA_SRV_USB_SCR_TEAR_DOWN_SEARCH_TOKEN_START
            = MEDIA_SRV_HEADER_ID_START + 1002;
    public static final int MEDIA_SRV_USB_SCR_TEAR_DOWN_SEARCH_TOKEN_END
            = MEDIA_SRV_HEADER_ID_START + 1003;
    public static final int MEDIA_SRV_USB_SCR_SETUP_SEARCH_TOKEN_START
            = MEDIA_SRV_HEADER_ID_START + 1004;
    public static final int MEDIA_SRV_USB_SCR_SETUP_SEARCH_TOKEN_END
            = MEDIA_SRV_HEADER_ID_START + 1005;
    public static final int MEDIA_SRV_MTP_MGR_GET_CON_STAT
            = MEDIA_SRV_HEADER_ID_START + 1006;
    public static final int MEDIA_SRV_USB_SCR_START_OR_STOP_SEARCH
            = MEDIA_SRV_HEADER_ID_START + 1007;
    public static final int MEDIA_SRV_PROJ_MGR_DEVICE_MERGE_EVENT_NOT_HANDLED
            = MEDIA_SRV_HEADER_ID_START + 1008;
    public static final int MEDIA_SRV_USB_SCR_START_OR_STOP_SEARCH_END
            = MEDIA_SRV_HEADER_ID_START + 1009;
    public static final int MEDIA_SRV_USB_SCR_UPDT_SRCH_CHAR_CAND_START
            = MEDIA_SRV_HEADER_ID_START + 1010;
    public static final int MEDIA_SRV_USB_SCR_UPDT_SRCH_CHAR_CAND_END
            = MEDIA_SRV_HEADER_ID_START + 1011;
    public static final int MEDIA_SRV_USB_SCR_UPDT_SRCH_RESULT_START
            = MEDIA_SRV_HEADER_ID_START + 1012;
    public static final int MEDIA_SRV_USB_SCR_UPDT_SRCH_RESULT_END
            = MEDIA_SRV_HEADER_ID_START + 1013;
    public static final int MEDIA_SRV_USB_PLYR_PRE_PLYR_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 1014;
    public static final int MEDIA_SRV_DAB_PRESENCE
            = MEDIA_SRV_HEADER_ID_START + 1015;
    public static final int MEDIA_SRV_USB_SCR_IS_VALID_CATEGORY
            = MEDIA_SRV_HEADER_ID_START + 1016;
    public static final int MEDIA_SRV_BT_MGR_PAUSE_GET_PLAY_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1017;
    public static final int MEDIA_SRV_BT_MGR_PLAY
            = MEDIA_SRV_HEADER_ID_START + 1018;
    public static final int MEDIA_SRV_FS_SRV_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 1019;
    public static final int MEDIA_SRV_FS_SRV_BIND_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 1020;
    public static final int MEDIA_SRV_FS_SRV_BIND_FAILED
            = MEDIA_SRV_HEADER_ID_START + 1021;
    public static final int MEDIA_SRV_FS_SRV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1022;
    public static final int MEDIA_SRV_FS_SRV_DISCONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1023;
    public static final int MEDIA_SRV_FS_SRV_FEATURE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1024;
    public static final int MEDIA_SRV_PA_MGR_FEATURE_PRESENCE_MISMATCH
            = MEDIA_SRV_HEADER_ID_START + 1025;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_USB_PRESENCE
            = MEDIA_SRV_HEADER_ID_START + 1026;
    public static final int MEDIA_SRV_SRC_FAC_USB_SOURCE_ONE_IS_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1027;
    public static final int MEDIA_SRV_SRC_FAC_USB_SOURCE_TWO_IS_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1028;
    public static final int MEDIA_SRV_SRC_FAC_AUX_IS_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1029;
    public static final int MEDIA_SRV_SRC_FAC_DAB_IS_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1030;
    public static final int MEDIA_SRV_SRC_FAC_SXM_IS_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1031;
    public static final int MEDIA_SRV_PA_MGR_USB_FEATURE_PRESENCE_MISMATCH
            = MEDIA_SRV_HEADER_ID_START + 1032;
    public static final int MEDIA_SRV_CONFIG_MGR_IS_PORT_NUM_EXIST
            = MEDIA_SRV_HEADER_ID_START + 1033;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_PORT_NUM
            = MEDIA_SRV_HEADER_ID_START + 1034;
    public static final int MEDIA_SRV_CONFIG_MGR_UPDT_PORT_LIST_VHCL_MODEL
            = MEDIA_SRV_HEADER_ID_START + 1035;
    public static final int MEDIA_SRV_CONFIG_MGR_UPDT_PORT_LIST
            = MEDIA_SRV_HEADER_ID_START + 1036;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_USB_PORT_RECEIVED
            = MEDIA_SRV_HEADER_ID_START + 1037;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_VEHICLE_MODEL
            = MEDIA_SRV_HEADER_ID_START + 1038;
    public static final int MEDIA_SRV_PA_MGR_DAB_FEATURE_PRESENCE_MISMATCH
            = MEDIA_SRV_HEADER_ID_START + 1039;
    public static final int MEDIA_SRV_REG_OR_BIND_ESM
            = MEDIA_SRV_HEADER_ID_START + 1040;
    public static final int MEDIA_SRV_REG_OR_BIND_ESM_REG_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1041;
    public static final int MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL
            = MEDIA_SRV_HEADER_ID_START + 1042;
    public static final int MEDIA_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL
            = MEDIA_SRV_HEADER_ID_START + 1043;
    public static final int MEDIA_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA
            = MEDIA_SRV_HEADER_ID_START + 1044;
    public static final int MEDIA_SRV_MEDIA_AUDIO_MODE_MNGR_SET_BINDER_NULL
            = MEDIA_SRV_HEADER_ID_START + 1045;
    public static final int MEDIA_SRV_MEDIA_AUDIO_MODE_MNGR_SET_BINDER
            = MEDIA_SRV_HEADER_ID_START + 1046;
    public static final int MEDIA_SRV_MEDIA_CPU_COM_MNGR_SET_BINDER_NULL
            = MEDIA_SRV_HEADER_ID_START + 1047;
    public static final int MEDIA_SRV_MEDIA_CPU_COM_MNGR_SET_BINDER
            = MEDIA_SRV_HEADER_ID_START + 1048;
    public static final int MEDIA_SRV_MEDIA_DRIVER_DISTRACTION_MNGR_SET_BINDER_NULL
            = MEDIA_SRV_HEADER_ID_START + 1049;
    public static final int MEDIA_SRV_MEDIA_DRIVER_DISTRACTION_MNGR_SET_BINDER
            = MEDIA_SRV_HEADER_ID_START + 1050;
    public static final int MEDIA_SRV_MEDIA_EXTERNAL_KEY_MNGR_SET_BINDER_NULL
            = MEDIA_SRV_HEADER_ID_START + 1051;
    public static final int MEDIA_SRV_MEDIA_EXTERNAL_KEY_MNGR_SET_BINDER
            = MEDIA_SRV_HEADER_ID_START + 1052;
    public static final int MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_SET_BINDER_NULL
            = MEDIA_SRV_HEADER_ID_START + 1053;
    public static final int MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_SET_BINDER
            = MEDIA_SRV_HEADER_ID_START + 1054;
    public static final int MEDIA_SRV_MGR_STOP_PROJ_SRCS
            = MEDIA_SRV_HEADER_ID_START + 1055;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT2
            = MEDIA_SRV_HEADER_ID_START + 1056;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT3
            = MEDIA_SRV_HEADER_ID_START + 1057;
    public static final int MEDIA_SRV_AUX_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1058;
    public static final int MEDIA_SRV_AUX_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1059;
    public static final int MEDIA_SRV_BT_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1060;
    public static final int MEDIA_SRV_BT_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1061;
    public static final int MEDIA_SRV_USB_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1062;
    public static final int MEDIA_SRV_USB_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1063;
    public static final int MEDIA_SRV_MTP_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1064;
    public static final int MEDIA_SRV_MTP_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1065;
    public static final int MEDIA_SRV_IPOD_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1066;
    public static final int MEDIA_SRV_IPOD_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1067;
    public static final int MEDIA_SRV_USB_MGR_SHOW_IPC_INFO
            = MEDIA_SRV_HEADER_ID_START + 1068;
    public static final int MEDIA_SRV_BT_MGR_SHOW_IPC_INFO
            = MEDIA_SRV_HEADER_ID_START + 1069;
    public static final int MEDIA_SRV_AUX_MGR_SHOW_IPC_INFO
            = MEDIA_SRV_HEADER_ID_START + 1070;
    public static final int MEDIA_SRV_MTP_MGR_SHOW_IPC_INFO
            = MEDIA_SRV_HEADER_ID_START + 1071;
    public static final int MEDIA_SRV_IPOD_MGR_SHOW_IPC_INFO
            = MEDIA_SRV_HEADER_ID_START + 1072;
    public static final int MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_WL_MX
            = MEDIA_SRV_HEADER_ID_START + 1073;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_SXM_PRESENCE
            = MEDIA_SRV_HEADER_ID_START + 1074;
    public static final int MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF_SET_SXM_SETTINGS
            = MEDIA_SRV_HEADER_ID_START + 1075;
    public static final int MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF_SET_SXM_SETTINGS_NULL
            = MEDIA_SRV_HEADER_ID_START + 1076;
    public static final int MEDIA_SRV_MGR_GET_LAST_ATTACHED_DEV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1077;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_PORT
            = MEDIA_SRV_HEADER_ID_START + 1078;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEV_INFO
            = MEDIA_SRV_HEADER_ID_START + 1079;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_SRC_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1080;
    public static final int MEDIA_SRV_MED_CONN_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 1081;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_DEVICE_LIST
            = MEDIA_SRV_HEADER_ID_START + 1082;
    public static final int MEDIA_SRV_MED_CONN_MGR_SET_BINDER_SUCC
            = MEDIA_SRV_HEADER_ID_START + 1083;
    public static final int MEDIA_SRV_MGR_DEV_DETACHED
            = MEDIA_SRV_HEADER_ID_START + 1084;
    public static final int MEDIA_SRV_USB_MGR_SET_SONG_TO_PLAYER_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 1085;
    public static final int MEDIA_SRV_USB_MGR_PL_CNTXT_SHFL_SONG_INDEX
            = MEDIA_SRV_HEADER_ID_START + 1086;
    public static final int MEDIA_SRV_USB_MGR_PL_CNTXT_SONG_INDICES
            = MEDIA_SRV_HEADER_ID_START + 1087;
    public static final int MEDIA_SRV_USB_MGR_PL_CNTXT_CURR_SONG_ID
            = MEDIA_SRV_HEADER_ID_START + 1088;
    public static final int MEDIA_SRV_USB_MGR_ERR_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1089;
    public static final int MEDIA_SRV_USB_MGR_ON_ERR_IS_LAST_SONG
            = MEDIA_SRV_HEADER_ID_START + 1090;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_FROM_VEH_CONFG
            = MEDIA_SRV_HEADER_ID_START + 1091;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_STOP_STS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 1092;
    public static final int MEDIA_SRV_MTP_MGR_NOTIFY_SEEK_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1093;
    public static final int MEDIA_SRV_USB_MGR_NOTIFY_SEEK_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1094;
    public static final int MEDIA_SRV_BT_MGR_NOTIFY_SEEK_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1095;
    public static final int MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_500BEV_DUCATO
            = MEDIA_SRV_HEADER_ID_START + 1096;
    public static final int MEDIA_SRV_BT_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1097;
    public static final int MEDIA_SRV_BT_MGR_GET_TRACK_NAME
            = MEDIA_SRV_HEADER_ID_START + 1098;
    public static final int MEDIA_SRV_BT_MGR_GET_ARTIST_NAME
            = MEDIA_SRV_HEADER_ID_START + 1099;
    public static final int MEDIA_SRV_BT_MGR_GET_ALBUM_NAME
            = MEDIA_SRV_HEADER_ID_START + 1100;
    public static final int MEDIA_SRV_IPOD_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1101;
    public static final int MEDIA_SRV_IPOD_MGR_GET_TRACK_NAME
            = MEDIA_SRV_HEADER_ID_START + 1102;
    public static final int MEDIA_SRV_IPOD_MGR_GET_ARTIST_NAME
            = MEDIA_SRV_HEADER_ID_START + 1103;
    public static final int MEDIA_SRV_MTP_MGR_GET_TRACK_NAME
            = MEDIA_SRV_HEADER_ID_START + 1104;
    public static final int MEDIA_SRV_MTP_MGR_GET_ARTIST_NAME
            = MEDIA_SRV_HEADER_ID_START + 1105;
    public static final int MEDIA_SRV_MTP_MGR_GET_ALBUM_NAME
            = MEDIA_SRV_HEADER_ID_START + 1106;
    public static final int MEDIA_SRV_USB_MGR_GET_TRACK_NAME
            = MEDIA_SRV_HEADER_ID_START + 1107;
    public static final int MEDIA_SRV_USB_MGR_GET_ARTIST_NAME
            = MEDIA_SRV_HEADER_ID_START + 1108;
    public static final int MEDIA_SRV_USB_MGR_GET_ALBUM_NAME
            = MEDIA_SRV_HEADER_ID_START + 1119;
    public static final int MEDIA_SRV_IPC_SRV_MGR_DISCONNECTD
            = MEDIA_SRV_HEADER_ID_START + 1110;
    public static final int MEDIA_SRV_IPC_SRV_MGR_NOTIFY_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1111;
    public static final int MEDIA_SRV_IPC_SRV_MGR_NOTIFY_CURRENT_TIME_METADATA
            = MEDIA_SRV_HEADER_ID_START + 1112;
    public static final int MEDIA_SRV_IPC_SRV_BIND_TELEMATIC_REQUEST
            = MEDIA_SRV_HEADER_ID_START + 1113;
    public static final int MEDIA_SRV_IPC_SRV_BIND_TELEMATIC_REQUEST_INTERFACE_SUBS
            = MEDIA_SRV_HEADER_ID_START + 1114;
    public static final int MEDIA_SRV_IPC_SRV_IPC_SRV_CONNECTED_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 1115;
    public static final int MEDIA_SRV_IPC_SRV_UN_SUB_TELEMATIC_LISTENER
            = MEDIA_SRV_HEADER_ID_START + 1116;
    public static final int MEDIA_SRV_IPC_SRV_IPC_SRV_DISCONNECTED_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 1117;
    public static final int MEDIA_SRV_IPC_SRV_MGR_NOTIFY_ALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1118;
    public static final int MEDIA_SRV_USB_MGR_NTF_SEEK_CHG_SONG_DRN_NULL
            = MEDIA_SRV_HEADER_ID_START + 1119;
    public static final int MEDIA_SRV_IPOD_MGR_SIRI_EYES_FREE_MODE_REQUESTED_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1120;
    public static final int MEDIA_SRV_BT_MGR_SIRI_EYES_FREE_MODE_REQUESTED_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1121;
    public static final int MEDIA_SRV_PROJ_MGR_CHANGE_AUDIO_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1122;
    public static final int MEDIA_SRV_MGR_SWITCH_CURRENT_USB_PROJECTION_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1123;
    public static final int MEDIA_SRV_SOURCE_FACTORY_REGISTER_SERVICES_VHCL_MODEL
            = MEDIA_SRV_HEADER_ID_START + 1124;
    public static final int MEDIA_SRV_MTP_MGR_START_SRC_TYPE_CHANGD_PORT
            = MEDIA_SRV_HEADER_ID_START + 1125;
    public static final int MEDIA_COMMON_DATA_PORT_ID_IS_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1126;
    public static final int MEDIA_COMMON_DATA_PORT_ID_IS_NOT_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1127;
    public static final int MEDIA_COMMON_DATA_GET_ACTIVE_PORT_ID_OF_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1128;
    public static final int MEDIA_COMMON_DATA_SET_ACTIVE_PORT_ID_OF_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1129;
    public static final int MEDIA_COMMON_DATA_ACTIVE_PORT_ID_UPDATED_ON_CONNECTION
            = MEDIA_SRV_HEADER_ID_START + 1130;
    public static final int MEDIA_COMMON_DATA_ACTIVE_PORT_ID_UPDATED_ON_DISCONNECTION
            = MEDIA_SRV_HEADER_ID_START + 1131;
    public static final int MEDIA_SRV_USB_SCR_LISTNR_REGISTER_LISTNR
            = MEDIA_SRV_HEADER_ID_START + 1132;
    public static final int MEDIA_SRV_SRC_FAC_REG_AVAIL_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1133;
    public static final int MEDIA_COMMON_DATA_SET_GET_LAST_ACTIVE_SERVICE_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1134;
    public static final int MEDIA_COMMON_DATA_ACTIVE_PORT_ID_NOT_UPDATED_ON_DISCONNECTION
            = MEDIA_SRV_HEADER_ID_START + 1135;
    public static final int MEDIA_COMMON_DATA_IS_PROJECTION_DEVICE
            = MEDIA_SRV_HEADER_ID_START + 1136;
    public static final int MEDIA_SRV_MGR_DEV_DETACHED_IS_NOTIFY_DISCONNECT
            = MEDIA_SRV_HEADER_ID_START + 1137;
    public static final int MEDIA_SRV_MGR_SWITCH_NEW_USB_SRC
            = MEDIA_SRV_HEADER_ID_START + 1138;
    public static final int MEDIA_SRV_MGR_STOP_CURRENT_USB_SRC
            = MEDIA_SRV_HEADER_ID_START + 1139;
    public static final int MEDIA_SRV_USB_MGR_STOP
            = MEDIA_SRV_HEADER_ID_START + 1140;
    public static final int MEDIA_SRV_MTP_MGR_STOP
            = MEDIA_SRV_HEADER_ID_START + 1141;
    public static final int MEDIA_SRV_IPOD_MGR_STOP
            = MEDIA_SRV_HEADER_ID_START + 1142;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_USB_PORT_SRC_GP
            = MEDIA_SRV_HEADER_ID_START + 1143;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_USB_PORT_HUB_LIST
            = MEDIA_SRV_HEADER_ID_START + 1144;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_USB_PORT_ID_LIST
            = MEDIA_SRV_HEADER_ID_START + 1145;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_PORT_ID_LIST_FROM_VEH_CONFG
            = MEDIA_SRV_HEADER_ID_START + 1146;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_DVC_LIST
            = MEDIA_SRV_HEADER_ID_START + 1147;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_GET_MHD_LIST
            = MEDIA_SRV_HEADER_ID_START + 1148;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_TYPE_HUB_LIST
            = MEDIA_SRV_HEADER_ID_START + 1149;
    public static final int MEDIA_SRV_USB_MGR_SAVE_IS_FILE_EXST
            = MEDIA_SRV_HEADER_ID_START + 1150;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS_AUDIO_REPETITION_VALUES
            = MEDIA_SRV_HEADER_ID_START + 1151;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS_2_AUDIO_REPETITION_VALUES
            = MEDIA_SRV_HEADER_ID_START + 1152;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES
            = MEDIA_SRV_HEADER_ID_START + 1153;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_CURRENT_TIME_AUDIO_REPETITION_VALUES
            = MEDIA_SRV_HEADER_ID_START + 1154;
    public static final int MEDIA_SRV_PA_MGR_SRV_ACCOUNT_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1155;
    public static final int MEDIA_SRV_PA_MGR_LOADED
            = MEDIA_SRV_HEADER_ID_START + 1156;
    public static final int MEDIA_SRV_IPOD_MGR_GET_INFOCODE
            = MEDIA_SRV_HEADER_ID_START + 1157;
    public static final int MEDIA_SRV_EXT_KEY_MGR_LEFT_RIGHT_REG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 1158;
    public static final int MEDIA_SRV_EXT_KEY_MGR_LEFT_RIGHT_UNREG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 1159;
    public static final int MEDIA_SRV_EXT_KEY_MGR_OK_KEY_REG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 1160;
    public static final int MEDIA_SRV_EXT_KEY_MGR_OK_KEY_UNREG_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 1161;
    public static final int MEDIA_SRV_MGR_OK_KEY_VALUES
            = MEDIA_SRV_HEADER_ID_START + 1162;
    public static final int MEDIA_SRV_USB_MGR_INDEXING_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1163;
    public static final int MEDIA_SRV_IPOD_MGR_SAVE_IMG_ALBUM_ART_PATH
            = MEDIA_SRV_HEADER_ID_START + 1164;
    public static final int MEDIA_SRV_MGR_SWITCH_TO_USB_ON_CL_DISCONNECT
            = MEDIA_SRV_HEADER_ID_START + 1165;
    public static final int MEDIA_SRV_MGR_SWITCH_TO_USB_DIFF_SRV_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1166;
    public static final int MEDIA_SRV_PA_MGR_SRV_CONNECTED_RGSTR_PA_LSNR
            = MEDIA_SRV_HEADER_ID_START + 1167;
    public static final int MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_EMERGENCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1168;
    public static final int MEDIA_SRV_MGR_NOTIFY_EMERGENCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1169;
    public static final int MEDIA_SRV_MGR_SHOW_EMERGENCY_CALL_POPUP
            = MEDIA_SRV_HEADER_ID_START + 1170;
    public static final int MEDIA_SRV_SRC_NTYFN_NOTIFY_EMERGENCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1171;
    public static final int MEDIA_SRV_BT_INTERFACE_SHOW_EMERGENCY_CALL_POPUP
            = MEDIA_SRV_HEADER_ID_START + 1172;
    public static final int MEDIA_SRV_BT_MGR_SHOW_EMERGENCY_CALL_POPUP
            = MEDIA_SRV_HEADER_ID_START + 1173;
    public static final int MEDIA_SRV_BT_MGR_NOTIFY_EMERGENCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1174;
    public static final int MEDIA_SRV_BT_LSNR_NTFY_EMERGENCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1175;
    public static final int MEDIA_SRV_INTERFACE_SHOW_EMERGENCY_CALL_POPUP
            = MEDIA_SRV_HEADER_ID_START + 1176;
    public static final int MEDIA_SRV_INTERFACE_GET_EMGNCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1177;
    public static final int MEDIA_SRV_MGR_GET_EMGNCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1178;
    public static final int MEDIA_SRV_BT_MGR_GET_EMGNCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1179;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_EMGNCY_CALL_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1180;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_EMGNCY_CALL_STATUS_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 1181;
    public static final int MEDIA_SRV_BT_MGR_GET_EMGNCY_CALL_INSTANT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1182;
    public static final int MEDIA_SRV_MGR_GET_EMGNCY_CALL_INSTANT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1183;
    public static final int MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_MCA_RENAGADE
            = MEDIA_SRV_HEADER_ID_START + 1184;
    public static final int MEDIA_SRV_MTP_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1185;
    public static final int MEDIA_SRV_USB_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1186;
    public static final int MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_GEN_TWO
            = MEDIA_SRV_HEADER_ID_START + 1187;
    public static final int MEDIA_SRV_USB_MGR_SHOW_IPC_INFO_CALLED
            = MEDIA_SRV_HEADER_ID_START + 1188;
    public static final int MEDIA_SRV_BT_MGR_SHOW_IPC_INFO_CALLED
            = MEDIA_SRV_HEADER_ID_START + 1189;
    public static final int MEDIA_SRV_MTP_MGR_SHOW_IPC_INFO_CALLED
            = MEDIA_SRV_HEADER_ID_START + 1190;
    public static final int MEDIA_SRV_IPOD_MGR_SHOW_IPC_INFO_CALLED
            = MEDIA_SRV_HEADER_ID_START + 1191;
    public static final int MEDIA_SRV_IPOD_MGR_SND_IPC_TRACK_INFO
            = MEDIA_SRV_HEADER_ID_START + 1192;
    public static final int MEDIA_SRV_USB_MGR_SND_IPC_TRACK_INFO
            = MEDIA_SRV_HEADER_ID_START + 1193;
    public static final int MEDIA_SRV_MTP_MGR_SND_IPC_TRACK_INFO
            = MEDIA_SRV_HEADER_ID_START + 1194;
    public static final int MEDIA_SRV_BT_MGR_SND_IPC_TRACK_INFO
            = MEDIA_SRV_HEADER_ID_START + 1195;
    public static final int MEDIA_SRV_BT_MGR_HNL_IPC_TRACK_TLE_NOT_AVL
            = MEDIA_SRV_HEADER_ID_START + 1196;
    public static final int MEDIA_SRV_MTP_MGR_HNL_IPC_TRACK_TLE_NOT_AVL
            = MEDIA_SRV_HEADER_ID_START + 1197;
    public static final int MEDIA_SRV_IPOD_MGR_HNL_IPC_TRACK_TLE_NOT_AVL
            = MEDIA_SRV_HEADER_ID_START + 1198;
    public static final int MEDIA_SRV_USB_MGR_CLR_IPC_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1199;
    public static final int MEDIA_SRV_IPOD_MGR_CLR_IPC_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1200;
    public static final int MEDIA_SRV_MTP_MGR_CLR_IPC_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1201;
    public static final int MEDIA_SRV_BT_MGR_CLR_IPC_AUDIO
            = MEDIA_SRV_HEADER_ID_START + 1202;
    public static final int MEDIA_SRV_BT_MGR_IS_CL_DEVICE_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1203;
    public static final int MEDIA_SRV_PA_MGR_VEHICLE_MARKET_AREA
            = MEDIA_SRV_HEADER_ID_START + 1204;
    public static final int MEDIA_SRV_PA_MGR_PA_INFO_UPDATE
            = MEDIA_SRV_HEADER_ID_START + 1205;
    public static final int MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS1_INFO_CODE
            = MEDIA_SRV_HEADER_ID_START + 1206;
    public static final int MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS2_INFO_CODE
            = MEDIA_SRV_HEADER_ID_START + 1207;
    public static final int MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_INFO_CODE
            = MEDIA_SRV_HEADER_ID_START + 1208;
    public static final int MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS2_UTF_TEXT1
            = MEDIA_SRV_HEADER_ID_START + 1209;
    public static final int MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_UTF_TEXT1
            = MEDIA_SRV_HEADER_ID_START + 1210;
    public static final int MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_UTF_TEXT2
            = MEDIA_SRV_HEADER_ID_START + 1211;
    public static final int MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_UTF_TEXT3
            = MEDIA_SRV_HEADER_ID_START + 1212;
    public static final int MEDIA_SRV_IPOD_MGR_NOTIFY_PLAY_PORT
            = MEDIA_SRV_HEADER_ID_START + 1213;
    public static final int BT_MANAGER_IS_A2DPCONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1214;
    public static final int MEDIA_SRV_BT_MGR_BTPLAY
            = MEDIA_SRV_HEADER_ID_START + 1215;
    public static final int MEDIA_SRV_SETTINGS_MGR_VOL_RINGTONE_NO_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1216;
    public static final int MEDIA_SRV_USB_PLYR_GET_SONG_DUR_PL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 1217;
    public static final int MEDIA_SRV_USB_PLYR_SET_AUD_ATTR_PL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 1218;
    public static final int MEDIA_SRV_USB_PLYR_ON_CMPLT_PL_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 1219;
    public static final int MEDIA_SRV_USB_PLYR_SET_PB_SPEED_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 1220;
    public static final int MEDIA_SRV_USB_PLYR_RESET_SPEED_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 1221;
    public static final int MEDIA_SRV_USB_PLYR_SET_PLYR_ALRD_CRTD
            = MEDIA_SRV_HEADER_ID_START + 1222;
    public static final int MEDIA_SRV_USB_MGR_SET_SONG_TO_PLAYER_METADATA
            = MEDIA_SRV_HEADER_ID_START + 1223;
    public static final int MEDIA_SRV_USB_MGR_GET_CUR_TRK_INFO
            = MEDIA_SRV_HEADER_ID_START + 1224;
    public static final int MEDIA_SRV_INTERFACE_GET_FAV_SOURCES
            = MEDIA_SRV_HEADER_ID_START + 1225;
    public static final int MEDIA_SRV_INTERFACE_SET_FAV_SOURCES
            = MEDIA_SRV_HEADER_ID_START + 1226;
    public static final int MEDIA_SRV_INTERFACE_GET_SOURCE_ITEMS
            = MEDIA_SRV_HEADER_ID_START + 1227;
    public static final int MEDIA_SRV_INTERFACE_SET_SOURCE_ITEMS
            = MEDIA_SRV_HEADER_ID_START + 1228;
    public static final int MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1229;
    public static final int MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_1
            = MEDIA_SRV_HEADER_ID_START + 1230;
    public static final int MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_CRNT_META
            = MEDIA_SRV_HEADER_ID_START + 1231;
    public static final int MEDIA_SRV_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_DUV
            = MEDIA_SRV_HEADER_ID_START + 1232;
    public static final int MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_2
            = MEDIA_SRV_HEADER_ID_START + 1233;
    public static final int MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_3
            = MEDIA_SRV_HEADER_ID_START + 1234;
    public static final int MEDIA_SRV_USB_MGR_CURR_SCREEN_DIMEN
            = MEDIA_SRV_HEADER_ID_START + 1235;
    public static final int MEDIA_SRV_USB_MGR_SAVE_IMAGE
            = MEDIA_SRV_HEADER_ID_START + 1236;
    public static final int MEDIA_SRV_USB_MGR_GET_SCALED_BITMAP
            = MEDIA_SRV_HEADER_ID_START + 1237;
    public static final int MEDIA_SRV_MGR_ON_SERVICE_INITIALIZE_VEHICLE_STOP_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1238;
    public static final int MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_LOAD_INITIAL_BRW_SCR
            = MEDIA_SRV_HEADER_ID_START + 1239;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_BT_BRW_LT_CMPTN_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 1240;
    public static final int MEDIA_SRV_PROJ_MGT_INIT
            = MEDIA_SRV_HEADER_ID_START + 1241;
    public static final int MEDIA_SRV_PA_MGR_SET_CL_SOURCE_INFO
            = MEDIA_SRV_HEADER_ID_START + 1242;
    public static final int MEDIA_SRV_PA_MGR_GET_CL_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1243;
    public static final int MEDIA_SRV_PA_MGR_GET_CL_SOURCE_PORT
            = MEDIA_SRV_HEADER_ID_START + 1244;
    public static final int MEDIA_SRV_MED_CONN_MGR_HUB_INFO
            = MEDIA_SRV_HEADER_ID_START + 1245;
    public static final int MEDIA_SRV_MED_CONN_MGR_HUB_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1246;
    public static final int MEDIA_SRV_MED_CONN_MGR_EXPECTED_HUB_RECEIVED
            = MEDIA_SRV_HEADER_ID_START + 1247;
    public static final int MEDIA_SRV_BT_MGR_SIRI_EYES_FREE_NOT_SWITCHED
            = MEDIA_SRV_HEADER_ID_START + 1248;
    public static final int MEDIA_SRV_BT_MGR_SIRI_EYES_FREE_NOT_WORKED
            = MEDIA_SRV_HEADER_ID_START + 1249;
    public static final int MEDIA_SRV_MGR_NOTIFY_DAB_PRESENCE_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1250;
    public static final int MEDIA_SRV_SRC_NTYFN_NOTIFY_DAB_PRESENCE
            = MEDIA_SRV_HEADER_ID_START + 1251;
    public static final int MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_DAB_PRESENCE_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1252;
    public static final int MEDIA_SRV_PA_MGR_DAB_PRESENCE_NOTIFIED
            = MEDIA_SRV_HEADER_ID_START + 1253;
    public static final int MEDIA_SRV_DAB_PRESENCE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1254;
    public static final int MEDIA_SRV_DAB_PRESENCE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1255;
    public static final int MEDIA_SRV_DAB_INITIALIZED
            = MEDIA_SRV_HEADER_ID_START + 1256;
    public static final int MEDIA_SRV_DAB_PRESENCE_CONNECT
            = MEDIA_SRV_HEADER_ID_START + 1257;
    public static final int MEDIA_SRV_DAB_PRESENCE_INITIALZ
            = MEDIA_SRV_HEADER_ID_START + 1258;
    public static final int MEDIA_SRV_MGR_CHK_LST_SRC_BFR
            = MEDIA_SRV_HEADER_ID_START + 1259;
    public static final int MEDIA_SRV_MGR_CHK_LST_SRC_AFR
            = MEDIA_SRV_HEADER_ID_START + 1260;
    public static final int MEDIA_SRV_PH_MGR_ON_SRV_CONNECT_SUCCESS
            = MEDIA_SRV_HEADER_ID_START + 1261;
    public static final int MEDIA_SRV_PH_MGR_ON_DCNCT_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 1262;
    public static final int MEDIA_SRV_PH_MGR_ON_SRV_CONNECT_RUNTIME_EXCEPTION
            = MEDIA_SRV_HEADER_ID_START + 1263;
    public static final int MEDIA_SRV_PH_MGR_ON_NOTIFY_SIRI_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1264;
    public static final int MEDIA_SRV_PH_MGR_ON_DCNCT
            = MEDIA_SRV_HEADER_ID_START + 1265;
    public static final int MEDIA_SRV_PH_MGR_SIRI_TIMER_EXIT
            = MEDIA_SRV_HEADER_ID_START + 1266;
    public static final int MEDIA_SRV_PH_MGR_BIND_SERVICE
            = MEDIA_SRV_HEADER_ID_START + 1267;
    public static final int MEDIA_SRV_PH_MGR_INIT_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1268;
    public static final int MEDIA_SRV_PH_MGR_SIRI_ACTIVE_DEVICE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1269;
    public static final int MEDIA_SRV_PH_MGR_UNBIND_SERVICE
            = MEDIA_SRV_HEADER_ID_START + 1270;
    public static final int MEDIA_SRV_BT_MGR_NOT_SIRI_EYES_FREE_MODE_PAUSE
            = MEDIA_SRV_HEADER_ID_START + 1271;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_USB1_PORT_LIST
            = MEDIA_SRV_HEADER_ID_START + 1272;
    public static final int MEDIA_SRV_MED_CONN_MGR_GET_SRC_USB2_PORT_LIST
            = MEDIA_SRV_HEADER_ID_START + 1273;
    public static final int MEDIA_SRV_DAB_MGR_START_WAVE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1274;
    public static final int MEDIA_SRV_DAB_MGR_PLAY
            = MEDIA_SRV_HEADER_ID_START + 1275;
    public static final int MEDIA_SRV_DAB_MGR_EXCEPTN
            = MEDIA_SRV_HEADER_ID_START + 1276;
    public static final int MEDIA_SRV_EXT_KEY_MGR_TUNE_SCROLL_REG_START
            = MEDIA_SRV_HEADER_ID_START + 1277;
    public static final int MEDIA_SRV_EXT_KEY_MGR_MODE_ADV_REG_START
            = MEDIA_SRV_HEADER_ID_START + 1278;
    public static final int MEDIA_SRV_EXT_KEY_MGR_SEEK_UP_DWN_REG_START
            = MEDIA_SRV_HEADER_ID_START + 1279;
    public static final int MEDIA_SRV_EXT_KEY_MGR_LEFT_RIGHT_REG_START
            = MEDIA_SRV_HEADER_ID_START + 1280;
    public static final int MEDIA_SRV_EXT_KEY_MGR_OK_KEY_REG_START
            = MEDIA_SRV_HEADER_ID_START + 1281;
    public static final int MEDIA_SRV_EXT_KEY_MGR_PRIORITY_REG
            = MEDIA_SRV_HEADER_ID_START + 1282;
    public static final int MEDIA_SRV_EXT_KEY_MGR_LONG_PRESS_REG
            = MEDIA_SRV_HEADER_ID_START + 1283;
    public static final int MEDIA_SRV_EXT_KEY_MGR_LONG_PRESS_REG_RETRY
            = MEDIA_SRV_HEADER_ID_START + 1284;
    public static final int MEDIA_SRV_EXT_KEY_MGR_RETRY_COUNT
            = MEDIA_SRV_HEADER_ID_START + 1285;
    public static final int MEDIA_HMI_EXT_KEY_MGR_SET_SHT_EXT_RUNN
            = MEDIA_SRV_HEADER_ID_START + 1286;
    public static final int MEDIA_HMI_EXT_KEY_MGR_REM_SHT_EXT_RUNN
            = MEDIA_SRV_HEADER_ID_START + 1287;
    public static final int MEDIA_HMI_EXT_KEY_MGR_SET_LNG_EXT_RUNN
            = MEDIA_SRV_HEADER_ID_START + 1288;
    public static final int MEDIA_HMI_EXT_KEY_MGR_REM_LNG_EXT_RUNN
            = MEDIA_SRV_HEADER_ID_START + 1289;
    public static final int MEDIA_SRV_PA_MGR_INIT_PROFILE
            = MEDIA_SRV_HEADER_ID_START + 1290;
    public static final int MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_MEDIA_HMI_IS_LIVE
            = MEDIA_SRV_HEADER_ID_START + 1291;
    public static final int MEDIA_SRV_MS_MGR_SEND_BROADCAST_TO_HMI
            = MEDIA_SRV_HEADER_ID_START + 1292;
    public static final int MEDIA_SRV_MEDIA_SCN_POST_HMI_ALIVE
            = MEDIA_SRV_HEADER_ID_START + 1293;
    public static final int MEDIA_SRV_MEDIA_SCN_SET_HMI_ALIVE
            = MEDIA_SRV_HEADER_ID_START + 1294;
    public static final int MEDIA_SRV_MEDIA_SCN_SET_HMI_READY
            = MEDIA_SRV_HEADER_ID_START + 1295;
    public static final int MEDIA_SRV_MEDIA_SCN_TIMER_STOP
            = MEDIA_SRV_HEADER_ID_START + 1296;
    public static final int MEDIA_SRV_BT_INTERFACE_IS_BT_PAIRED_DEVICE_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1297;
    public static final int MEDIA_SRV_BT_INTERFACE_IS_BT_PAIRED_DEVICE_AVAILABLE_EXCP
            = MEDIA_SRV_HEADER_ID_START + 1298;
    public static final int MEDIA_SRV_BT_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1299;
    public static final int MEDIA_SRV_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1300;
    public static final int MEDIA_SRV_INTERFACE_IS_BT_PAIRED_DEVICE_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1301;
    public static final int MEDIA_SRV_IPOD_MGR_DEVICE_NAME
            = MEDIA_SRV_HEADER_ID_START + 1302;
    public static final int MEDIA_SRV_USB_SCR_DEVICE_NAME
            = MEDIA_SRV_HEADER_ID_START + 1303;
    public static final int MEDIA_SRV_MTP_MNGR_DEVICE_NAME
            = MEDIA_SRV_HEADER_ID_START + 1304;
    public static final int MEDIA_SRV_IPOD_MGR_START_SLCT_IPOD_SRC
            = MEDIA_SRV_HEADER_ID_START + 1305;
    public static final int MEDIA_SRV_IPOD_MGR_NTFY_CONN_SLT_IPOD
            = MEDIA_SRV_HEADER_ID_START + 1306;
    public static final int MEDIA_SRV_IPOD_INTERFACE_SLT_IPOD_SRC_EXCP
            = MEDIA_SRV_HEADER_ID_START + 1307;
    public static final int MEDIA_SRV_IPOD_INTERFACE_SLT_IPOD_SRC
            = MEDIA_SRV_HEADER_ID_START + 1308;
    public static final int MEDIA_SRV_IPOD_MGR_START_SLCT_IPOD_SRC_READY
            = MEDIA_SRV_HEADER_ID_START + 1309;
    public static final int MEDIA_SRV_BT_MGR_TASK_EXE_START
            = MEDIA_SRV_HEADER_ID_START + 1310;
    public static final int MEDIA_SRV_BT_MGR_STOP_TMR
            = MEDIA_SRV_HEADER_ID_START + 1311;
    public static final int MEDIA_SRV_BT_MGR_START_TMR_PRESS_PLAY
            = MEDIA_SRV_HEADER_ID_START + 1312;
    public static final int MEDIA_SRV_BT_MGR_GET_EROOR_STATUS_PRESS_PLAY
            = MEDIA_SRV_HEADER_ID_START + 1313;
    public static final int MEDIA_SRV_BT_MGR_NOTIFY_ERROR
            = MEDIA_SRV_HEADER_ID_START + 1314;
    public static final int MEDIA_SRV_BT_MGR_NTFY_PLY_STS
            = MEDIA_SRV_HEADER_ID_START + 1315;
    public static final int MEDIA_SRV_MGR_E_CALL_ACTION_PERFORMED
            = MEDIA_SRV_HEADER_ID_START + 1316;
    public static final int MEDIA_SRV_MGR_USB_NOTIFY_LAST_SEEK_PROGRESS
            = MEDIA_SRV_HEADER_ID_START + 1317;
    public static final int MEDIA_SRV_MGR_IS_GT_VLE_PW_SRV_STS
            = MEDIA_SRV_HEADER_ID_START + 1318;
    public static final int MEDIA_STNGS_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 1319;
    public static final int MEDIA_SRV_PROJ_MGR_IPOD_SRV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1320;
    public static final int MEDIA_SRV_PROJ_MGR_IPOD_SRV_DIS_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1321;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_BINDING
            = MEDIA_SRV_HEADER_ID_START + 1322;
    public static final int MEDIA_SRV_PROJ_MGR_DESTROY
            = MEDIA_SRV_HEADER_ID_START + 1323;
    public static final int MEDIA_SRV_PROJ_MGR_BIND_IPOD_SRV
            = MEDIA_SRV_HEADER_ID_START + 1324;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_TRK_LIST_SIZE
            = MEDIA_SRV_HEADER_ID_START + 1325;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_TRK_LIST_ITEMS
            = MEDIA_SRV_HEADER_ID_START + 1326;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_PLAY_USING_CNTXT
            = MEDIA_SRV_HEADER_ID_START + 1327;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_TRK_LIST_HMI
            = MEDIA_SRV_HEADER_ID_START + 1328;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_CUR_PL_LIST_HMI
            = MEDIA_SRV_HEADER_ID_START + 1329;
    public static final int MEDIA_SRV_PROJ_MGR_IS_PRO_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1330;
    public static final int MEDIA_SRV_PROJ_MGR_RGSTR_LISTR_START
            = MEDIA_SRV_HEADER_ID_START + 1331;
    public static final int MEDIA_SRV_PROJ_MGR_RGSTR_LISTR_END
            = MEDIA_SRV_HEADER_ID_START + 1332;
    public static final int MEDIA_SRV_PROJ_MGR_UN_RGSTR_LISTR
            = MEDIA_SRV_HEADER_ID_START + 1333;
    public static final int MEDIA_STNGS_MGR_UNREG_ELMT
            = MEDIA_SRV_HEADER_ID_START + 1334;
    public static final int MEDIA_SRV_VF_SRV_MGR_NFY_STS
            = MEDIA_SRV_HEADER_ID_START + 1335;
    public static final int MEDIA_SRV_USB_SCR_CHK_FOR_PREV_CONN
            = MEDIA_SRV_HEADER_ID_START + 1336;
    public static final int MEDIA_KEY_SNS_MNGR_VOL_EX_STAT_LISNR
            = MEDIA_SRV_HEADER_ID_START + 1337;
    public static final int MEDIA_SRV_KEY_SNS_MNGR_ICPU_SRV_LSNR_STUB_CPU_COM
            = MEDIA_SRV_HEADER_ID_START + 1338;
    public static final int MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_KEY_SENSE_VOLUME_LIMIT
            = MEDIA_SRV_HEADER_ID_START + 1339;
    public static final int MEDIA_SRV_MEDIA_SRV_HLR_NOTIFY_KEY_SENSE_ENTERTAINMENT_MUTE
            = MEDIA_SRV_HEADER_ID_START + 1340;
    public static final int MEDIA_SRV_MGR_SRC_ADVANCE_LIST_LOG
            = MEDIA_SRV_HEADER_ID_START + 1341;
    public static final int MEDIA_SRV_MGR_SRC_HANDLE_MODE_KEY_VALUES
            = MEDIA_SRV_HEADER_ID_START + 1342;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_CLEAR_AUDIO_NOT_CALLED
            = MEDIA_SRV_HEADER_ID_START + 1343;
    public static final int MEDIA_SRV_RADIO_SRV_MNGR
            = MEDIA_SRV_HEADER_ID_START + 1344;
    public static final int MEDIA_SRV_DIAG_SRV_MANAGER_SOURCE_SWITCH
            = MEDIA_SRV_HEADER_ID_START + 1345;
    public static final int MEDIA_SRV_MGR_SWITCH_SOURCE_PROF_CHANGE_ACT_SRC
            = MEDIA_SRV_HEADER_ID_START + 1346;
    public static final int MEDIA_SRV_REGISTER_FOR_LOCALE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1347;
    public static final int MEDIA_SRV_MGR_SRC_ADVANCE_PROJ_STATUS_PLAY
            = MEDIA_SRV_HEADER_ID_START + 1348;
    public static final int MEDIA_SRV_MGR_SRC_ADVANCE_PROJ_STATUS_PLAY_STARTED
            = MEDIA_SRV_HEADER_ID_START + 1349;
    public static final int MEDIA_SRV_MGR_SRC_ADVANCE_PROJ_STATUS_PLAY_START_REQ
            = MEDIA_SRV_HEADER_ID_START + 1350;
    public static final int MEDIA_SRV_REGISTER_MUTE_LISTENER_FOR_SIRI
            = MEDIA_SRV_HEADER_ID_START + 1351;
    public static final int MEDIA_SRV_UNREGISTER_MUTE_LISTENER_FOR_SIRI
            = MEDIA_SRV_HEADER_ID_START + 1352;
    public static final int MEDIA_SRV_AUDIO_MODE_REQUEST_MUTE_STATE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1353;
    public static final int MEDIA_COMMON_DATA_SET_ACTIVE_PORT_ID
            = MEDIA_SRV_HEADER_ID_START + 1354;
    public static final int MEDIA_COMMON_DATA_SET_ACTIVE_USB_TYPE
            = MEDIA_SRV_HEADER_ID_START + 1355;
    public static final int MEDIA_SRV_MGR_ON_APP_STOP_EXIT
            = MEDIA_SRV_HEADER_ID_START + 1356;
    public static final int MEDIA_SRV_ALEXA_MNGR_START
            = MEDIA_SRV_HEADER_ID_START + 1357;
    public static final int MEDIA_SRV_ALEXA_MNGR_START_SRC_NOTIF_ALREADY_EXISTS
            = MEDIA_SRV_HEADER_ID_START + 1358;
    public static final int MEDIA_SRV_ALEXA_MNGR_START_END
            = MEDIA_SRV_HEADER_ID_START + 1359;
    public static final int MEDIA_SRV_ALEXA_MNGR_SRV_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1360;
    public static final int MEDIA_SRV_ALEXA_MNGR_SRV_DISCONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1361;
    public static final int MEDIA_SRV_ALEXA_MNGR_SRV_BIND
            = MEDIA_SRV_HEADER_ID_START + 1362;
    public static final int MEDIA_SRV_ALEXA_MNGR_DESTROY_BIND_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1363;
    public static final int MEDIA_SRV_ALEXA_MNGR_STOP
            = MEDIA_SRV_HEADER_ID_START + 1364;
    public static final int MEDIA_SRV_ALEXA_MNGR_EXTRACT_METADATA_INFO
            = MEDIA_SRV_HEADER_ID_START + 1365;
    public static final int MEDIA_SRV_ALEXA_MNGR_ON_AUTH_STATE_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1366;
    public static final int MEDIA_SRV_APP_RESTORE_MGR_SERVICE_CONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1367;
    public static final int MEDIA_SRV_APP_RESTORE_MGR_SERVICE_DISCONNECTED
            = MEDIA_SRV_HEADER_ID_START + 1368;
    public static final int MEDIA_SRV_APP_RESTORE_MGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 1369;
    public static final int MEDIA_SRV_APP_RESTORE_MGR_UN_REG_CALLBACK
            = MEDIA_SRV_HEADER_ID_START + 1370;
    public static final int MEDIA_SRV_APP_RESTORE_MGR_BIND_APP_MANAGER_SERVICE
            = MEDIA_SRV_HEADER_ID_START + 1371;
    public static final int MEDIA_SRV_APP_RESTORE_MGR_REG_CALLBACK
            = MEDIA_SRV_HEADER_ID_START + 1372;
    public static final int MEDIA_SRV_RESTORE_STATUS_LISTENER
            = MEDIA_SRV_HEADER_ID_START + 1373;
    public static final int MEDIA_SRV_ALEXA_MNGR_REGISTER_APP_RESTORE_CALLBACK
            = MEDIA_SRV_HEADER_ID_START + 1374;
    public static final int MEDIA_SRV_ALEXA_MNGR_APP_RESTORE_CALLBACK
            = MEDIA_SRV_HEADER_ID_START + 1375;
    public static final int MEDIA_SRV_ALEXA_MNGR_RESTORE_MNGR_IS_ALEXA_APP_INSTALLED
            = MEDIA_SRV_HEADER_ID_START + 1376;
    public static final int MEDIA_SRV_MGR_IS_ALEXA_LINKED
            = MEDIA_SRV_HEADER_ID_START + 1377;
    public static final int MEDIA_SRV_PA_MGR_UPDATE_SRC_BASED_ALEXA_PRESENCE
            = MEDIA_SRV_HEADER_ID_START + 1378;
    public static final int MEDIA_SRV_PA_MGR_UPDATE_SRC_BASED_ALEXA_PRESENCE_MISMATCH
            = MEDIA_SRV_HEADER_ID_START + 1379;
    public static final int MEDIA_SRV_MGR_NOTIFY_ALEXA_PRESENCE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1380;
    public static final int MEDIA_SRV_ALEXA_MNGR_INIT
            = MEDIA_SRV_HEADER_ID_START + 1381;
    public static final int MEDIA_SRV_AUD_MGR_SURROUND_AVAILABLE_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1382;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_SOURCE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1383;
    public static final int MEDIA_SRV_PROJ_MGR_METADATA_PROGRESS_VAL
            = MEDIA_SRV_HEADER_ID_START + 1384;
    public static final int MEDIA_SRV_PROJ_MGR_PROGRESS_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1385;
    public static final int MEDIA_SRV_ALEXA_MGR_SAVE_IMG_ALBUM_ART_PATH
            = MEDIA_SRV_HEADER_ID_START + 1386;
    public static final int MEDIA_SRV_ALEXA_MGR_NTFY_TRK_HMI
            = MEDIA_SRV_HEADER_ID_START + 1387;
    public static final int MEDIA_SRV_ON_CONFIG_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1388;
    public static final int MEDIA_SRV_ALEXA_MGR_SAVE_IMG_MSP_LOGO_PATH
            = MEDIA_SRV_HEADER_ID_START + 1389;
    public static final int MEDIA_SRV_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR_ALEXA_SOURCE_ACTION
            = MEDIA_SRV_HEADER_ID_START + 1390;
    public static final int MEDIA_SRV_MGR_STOP_ALEXA
            = MEDIA_SRV_HEADER_ID_START + 1391;
    public static final int MEDIA_SRV_MGR_START_ALEXA
            = MEDIA_SRV_HEADER_ID_START + 1392;
    public static final int MEDIA_SRV_MGR_LAST_SOURCE_ALEXA
            = MEDIA_SRV_HEADER_ID_START + 1393;
    public static final int MEDIA_SRV_MGR_ALEXA_START_REQ
            = MEDIA_SRV_HEADER_ID_START + 1394;
    public static final int MEDIA_SRV_ALEXA_MGR_CHANGE_AUDIO_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1395;
    public static final int MEDIA_SRV_ALEXA_MGR_RGSTR_LISTR
            = MEDIA_SRV_HEADER_ID_START + 1396;
    public static final int MEDIA_SRV_ALEXA_MGR_UN_RGSTR_LISTR
            = MEDIA_SRV_HEADER_ID_START + 1397;
    public static final int MEDIA_SRV_ALEXA_MGR_GET_STARTED
            = MEDIA_SRV_HEADER_ID_START + 1398;
    public static final int MEDIA_SRV_ALEXA_MGR_PLAY
            = MEDIA_SRV_HEADER_ID_START + 1399;
    public static final int MEDIA_SRV_ALEXA_MGR_PAUSE
            = MEDIA_SRV_HEADER_ID_START + 1400;
    public static final int MEDIA_SRV_ALEXA_MGR_SKIP_DETAILS
            = MEDIA_SRV_HEADER_ID_START + 1401;
    public static final int MEDIA_SRV_ALEXA_MGR_ON_THUMB_DOWN_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1402;
    public static final int MEDIA_SRV_ALEXA_MGR_ON_THUMB_UP_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1403;
    public static final int MEDIA_SRV_ALEXA_MGR_ON_SHUFFLE_MODE_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1404;
    public static final int MEDIA_SRV_ALEXA_MGR_ON_LOOP_MODE_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1405;
    public static final int MEDIA_SRV_ALEXA_MGR_ON_PLAY_STATE_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1406;
    public static final int MEDIA_SRV_ALEXA_MGR_ON_CONTROLLER_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1407;
    public static final int MEDIA_SRV_PA_CLOUD_SRV_CONNECTED_RGSTR_PA_LSNR
            = MEDIA_SRV_HEADER_ID_START + 1408;
    public static final int MEDIA_SRV_PA_MGR_PROFILE_CHANGE_CLOUD
            = MEDIA_SRV_HEADER_ID_START + 1409;
    public static final int MEDIA_SRV_PA_MGR_PROFILE_PROPERTY_CHANGES
            = MEDIA_SRV_HEADER_ID_START + 1410;
    public static final int MEDIA_SRV_PA_CLOUD_SRV_CONNECTED_RGSTR_UTIL_LSNR
            = MEDIA_SRV_HEADER_ID_START + 1411;
    public static final int MEDIA_SRV_PA_CLOUD_UNRGSTR_LSNR
            = MEDIA_SRV_HEADER_ID_START + 1412;
    public static final int MEDIA_SRV_PA_INVALID_KEY
            = MEDIA_SRV_HEADER_ID_START + 1413;
    public static final int MEDIA_SRV_PA_MGR_NOTIFY_KEY_VALUE_CHANGE
            = MEDIA_SRV_HEADER_ID_START + 1414;
    public static final int MEDIA_SRV_PA_MGR_NOTIFY_PROPERTY_CHANGES
            = MEDIA_SRV_HEADER_ID_START + 1415;
    public static final int MEDIA_SRV_PA_MGR_INVALID_NOTIFY_PROPERTY_CHANGES
            = MEDIA_SRV_HEADER_ID_START + 1416;
    public static final int MEDIA_SRV_LAUNCH_BT
            = MEDIA_SRV_HEADER_ID_START + 1417;
    public static final int MEDIA_SRV_INTERFACE_GET_CURR_TRACK_ILLEGAL_EXC
            = MEDIA_SRV_HEADER_ID_START + 1418;
    public static final int MEDIA_SRV_PA_CLOUD_DATA_MGR_PROFILE_CHANGE_CLOUD_IS_NOTIFIED
            = MEDIA_SRV_HEADER_ID_START + 1420;
    public static final int MEDIA_SRV_PA_CLOUD_DATA_MGR_IS_SETTING_DATA_VALID
            = MEDIA_SRV_HEADER_ID_START + 1421;
    public static final int MEDIA_SRV_PA_CLOUD_DATA_MGR_IS_CLOUD_DATA_CHANGED
            = MEDIA_SRV_HEADER_ID_START + 1422;
    public static final int MEDIA_SRV_PA_MGR_PROFILE_CHANGE_CLOUD_SETTINGS
            = MEDIA_SRV_HEADER_ID_START + 1423;
    public static final int MEDIA_SRV_ALEXA_ACC_NOT_LKD_PLAY_CNTRL_NOT_UPDATED
            = MEDIA_SRV_HEADER_ID_START + 1424;
    public static final int MEDIA_SRV_ALEXA_ACC_LKD_PLAY_CNTRL_UPDATED
            = MEDIA_SRV_HEADER_ID_START + 1425;
    public static final int MEDIA_SRV_MGR_NTFY_DEV_CONN
            = MEDIA_SRV_HEADER_ID_START + 1426;
    public static final int MEDIA_SRV_MGR_DEV_ATTACHED_IN_NEXT_PORT
            = MEDIA_SRV_HEADER_ID_START + 1427;
    public static final int MEDIA_COMMON_DATA_HANDLE_CONN_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1428;
    public static final int MEDIA_COMMON_DATA_NEXT_PORT_DEVICE_CONN_AVAILABLE
            = MEDIA_SRV_HEADER_ID_START + 1429;
    public static final int MEDIA_COMMON_DATA_USB_DEVICE_ADDED
            = MEDIA_SRV_HEADER_ID_START + 1430;
    public static final int MEDIA_COMMON_DATA_USB_DEVICE_REMOVED
            = MEDIA_SRV_HEADER_ID_START + 1431;
    public static final int MEDIA_SRV_IPOD_MGR_COVER_ART_PATH
            = MEDIA_SRV_HEADER_ID_START + 1432;
    public static final int MEDIA_SRV_PROJ_MGR_GET_ALBUM_ART_IMAGE_SIZE
            = MEDIA_SRV_HEADER_ID_START + 1433;
    public static final int MEDIA_SRV_SRC_STATE_RESET_DATA_COMPLETED
            = MEDIA_SRV_HEADER_ID_START + 1434;
    public static final int MEDIA_SRV_ALEXA_MGR_FORCE_CHANGE_AUDIO_SOURCE
            = MEDIA_SRV_HEADER_ID_START + 1435;
    public static final int MEDIA_SRV_ALEXA_MNGR_EXTRACT_CONTROLLER_LIST
            = MEDIA_SRV_HEADER_ID_START + 1436;
    public static final int MEDIA_SRV_CHECK_PREVIOUS_CONNECTION
            = MEDIA_SRV_HEADER_ID_START + 1437;
    public static final int MEDIA_SRV_CHECK_PLAYBACK_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1438;
    public static final int MEDIA_SRV_PA_MGR_SRV_UNREGISTER_PA_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1439;
    public static final int MEDIA_SRV_PA_MGR_SRV_REGISTER_PA_STATUS
            = MEDIA_SRV_HEADER_ID_START + 1440;
    public static final int MEDIA_SRV_USB_MGR_ISFASTPLAYLIST
            = MEDIA_SRV_HEADER_ID_START + 1441;
    public static final int MEDIA_SRV_USB_MGR_PLAYBACKSTART
            = MEDIA_SRV_HEADER_ID_START + 1442;
    public static final  int MEDIA_SRV_ALEXA_MNGR_SRV_CONN_INITIALIZE
            = MEDIA_SRV_HEADER_ID_START + 1443;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_VEHICLE_MODEL_YEAR
            = MEDIA_SRV_HEADER_ID_START + 1444;
    public static final int MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_MODEL_YEAR
            = MEDIA_SRV_HEADER_ID_START + 1445;
    public static final int MEDIA_SRV_ALEXA_MNGR_ON_AUTH_STATE_CHANGED_RECEIVED
            = MEDIA_SRV_HEADER_ID_START + 1446;
    public static final int MEDIA_SRV_USB_MGR_GET_ALBUM_ART_PIXEL_VALUE
            = MEDIA_SRV_HEADER_ID_START + 1447;
    public static final int MEDIA_SRV_USB_MGR_ALBUM_ART_PIXEL_VALUE_EXCEEDS
            = MEDIA_SRV_HEADER_ID_START + 1448;
    public static final int MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE_NOT_HANDLED
            = MEDIA_SRV_HEADER_ID_START + 1449;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_VOL_ADJ
            = MEDIA_SRV_HEADER_ID_START + 1450;
    public static final int MEDIA_SRV_SETTINGS_MGR_NOTIFY_VOL_ADJ_VOL_DATA
            = MEDIA_SRV_HEADER_ID_START + 1451;
    public static final int MEDIA_SRV_SETTINGS_MGR_SET_VOL_ADJ_FEATURES
            = MEDIA_SRV_HEADER_ID_START + 1452;
    public static final int MEDIA_SRV_SETTINGS_VOLUME_DATA
            = MEDIA_SRV_HEADER_ID_START + 1453;
    public static final int MEDIA_SRV_SET_VOL_GRP_LVL
            = MEDIA_SRV_HEADER_ID_START + 1454;
    public static final int MEDIA_SRV_SETTINGS_MGR_VOL_DATA
            = MEDIA_SRV_HEADER_ID_START + 1455;
    public static final int MEDIA_SRV_SETTINGS_MGR_REQ_CHNG_VOL_SETTING_VOL_DATA
            = MEDIA_SRV_HEADER_ID_START + 1456;



    /**
     * Log id for DabManager class
     */
    public static final int MEDIA_SRV_DAB_MGR_SRV_CONNECTD = MEDIA_SRV_DAB_MGR_START + 1;
    public static final int MEDIA_SRV_DAB_MGR_PLAY_EIS_ABNORMAL_STATE
            = MEDIA_SRV_DAB_MGR_START + 2;
    public static final int MEDIA_SRV_DAB_MGR_PLAY_EXCEPTN = MEDIA_SRV_DAB_MGR_START + 3;
    public static final int MEDIA_SRV_DAB_MGR_PAUSE_EXCEPTN = MEDIA_SRV_DAB_MGR_START + 4;
    public static final int MEDIA_SRV_DAB_MGR_START_EIS_ABNORMAL_STATE
            = MEDIA_SRV_DAB_MGR_START + 5;
    public static final int MEDIA_SRV_DAB_MGR_START_EXCEPTN = MEDIA_SRV_DAB_MGR_START + 6;
    public static final int MEDIA_SRV_DAB_MGR_STOP_EXCEPTN = MEDIA_SRV_DAB_MGR_START + 7;
    public static final int MEDIA_SRV_DAB_MGR_EIS_STATE_CHANGE
            = MEDIA_SRV_DAB_MGR_START + 8;
    public static final int MEDIA_SRV_DAB_MGR_REQ_BAND_CNG_BAND = MEDIA_SRV_DAB_MGR_START + 9;
    public static final int MEDIA_SRV_DAB_MGR_RADIO_INSTANCE_ALREADY_PRESENT = MEDIA_SRV_DAB_MGR_START + 10;
    public static final int MEDIA_SRV_DAB_MGR_RESUME_EXCEPTN = MEDIA_SRV_DAB_MGR_START + 11;

    // Define Siriusxmmanager Ids.

    public static final int MEDIA_SRV_SXM_MGR_START
            = MEDIA_SRV_DAB_MGR_END + 1;
    public static final int MEDIA_SRV_SXM_MGR_SRV_CONN_SUCCESS = MEDIA_SRV_SXM_MGR_START;
    public static final int MEDIA_SRV_SXM_MGR_SRV_DISCONN = MEDIA_SRV_SXM_MGR_START + 1;
    public static final int MEDIA_SRV_SXM_MGR_START_EIS_ABNORMAL_STATE = MEDIA_SRV_SXM_MGR_START + 2;
    public static final int MEDIA_SRV_SXM_MGR_START_EXCEPTN = MEDIA_SRV_SXM_MGR_START + 3;
    public static final int MEDIA_SRV_SXM_MGR_PLAY_EIS_ABNORMAL_STATE = MEDIA_SRV_SXM_MGR_START + 4;
    public static final int MEDIA_SRV_SXM_MGR_PLAY_EXCEPTN = MEDIA_SRV_SXM_MGR_START + 5;
    public static final int MEDIA_SRV_SXM_MGR_PAUSE_EXCEPTN = MEDIA_SRV_SXM_MGR_START + 6;

    public static final int MEDIA_SRV_SXM_MGR_END
            = MEDIA_SRV_DAB_MGR_END + 100;

    /**
     * Log Id for SR22 Media class are defined below
     */
    public static final int MEDIA_SRV_INTERFACE_FRW_REW_SKIP
            = MEDIA_SRV_SR22_HEADER_ID_START + 1;
    public static final int MEDIA_SRV_IPOD_MGR_SER_NO
            = MEDIA_SRV_SR22_HEADER_ID_START + 2;
    public static final int MEDIA_SRV_MTP_MGR_SER_NO
            = MEDIA_SRV_SR22_HEADER_ID_START + 3;
    public static final int MEDIA_SRV_MTP_MGR_DEV_ATCH
            = MEDIA_SRV_SR22_HEADER_ID_START + 4;
    public static final int MEDIA_SRV_MTP_MGR_DEV_DETCH
            = MEDIA_SRV_SR22_HEADER_ID_START + 5;
    public static final int MEDIA_SRV_USB_MGR_SER_NO
            = MEDIA_SRV_SR22_HEADER_ID_START + 6;
    public static final int MEDIA_SRV_MGR_GET_CON_DEV_NAME
            = MEDIA_SRV_SR22_HEADER_ID_START + 7;
    public static final int MEDIA_SRV_MGR_SWITCH_TO_PREV_AVAILABLE_SOURCE
            = MEDIA_SRV_SR22_HEADER_ID_START + 8;
    public static final int MEDIA_SRV_MGR_SWITCH_TO_AVAILABLE_SOURCE
            = MEDIA_SRV_SR22_HEADER_ID_START + 9;
    public static final int MEDIA_SRV_MGR_SWITCH_TO_LAST_USB_DEV
            = MEDIA_SRV_SR22_HEADER_ID_START + 10;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_CAT_LIST_SIZE
            = MEDIA_SRV_SR22_HEADER_ID_START + 11;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_CAT_LIST_ITEMS
            = MEDIA_SRV_SR22_HEADER_ID_START + 12;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_CAT_SER_LIST_HMI
            = MEDIA_SRV_SR22_HEADER_ID_START + 13;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_ALBUM_ID
            = MEDIA_SRV_SR22_HEADER_ID_START + 14;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_RESET_DATA
            = MEDIA_SRV_SR22_HEADER_ID_START + 15;
    public static final int MEDIA_SRV_PROJ_MGR_IS_CP_METADATA_CHANGED
            = MEDIA_SRV_SR22_HEADER_ID_START + 16;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_SERCH_LIST_SIZE
            = MEDIA_SRV_SR22_HEADER_ID_START + 17;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_SERCH_CANDIDATES_LIST_SIZE
            = MEDIA_SRV_SR22_HEADER_ID_START + 18;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_GET_ABC_TABLE
            = MEDIA_SRV_SR22_HEADER_ID_START + 19;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_EXIT_BRWS
            = MEDIA_SRV_SR22_HEADER_ID_START + 20;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_IDX_STATUS_HMI
            = MEDIA_SRV_SR22_HEADER_ID_START + 21;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_IDX_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 22;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_METADTA
            = MEDIA_SRV_SR22_HEADER_ID_START + 23;
    public static final int MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_TRK_HMI
            = MEDIA_SRV_SR22_HEADER_ID_START + 24;
    public static final int MEDIA_SRV_IPOD_MGR_REQ_INDX_STS
            = MEDIA_SRV_SR22_HEADER_ID_START + 25;
    public static final int MEDIA_SRV_IPOD_INTERFACE_REQ_INDX_STS_EXCEPTION
            = MEDIA_SRV_SR22_HEADER_ID_START + 26;
    public static final int MEDIA_SRV_PROJ_MGR_GET_PORT
            = MEDIA_SRV_SR22_HEADER_ID_START + 27;
    public static final int MEDIA_SRV_PROJ_MGR_GET_PORT_INFO
            = MEDIA_SRV_SR22_HEADER_ID_START + 28;
    public static final int MEDIA_SRV_PROJ_MGR_INDEX_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 29;
    public static final int MEDIA_SRV_CONFIG_MGR_GET_VCONFIG_CAN_ARCHITECTURE
            = MEDIA_SRV_SR22_HEADER_ID_START + 30;
    public static final int MEDIA_SRV_APP_DRAWER_SRC_SWITCH
            = MEDIA_SRV_SR22_HEADER_ID_START + 31;
    public static final int MEDIA_SRV_IPC_SRV_MGR_NOTIFY_STATUS_WITH_REQUEST_RES
            = MEDIA_SRV_SR22_HEADER_ID_START + 32;
    public static final int MEDIA_SRV_MNGR_KEY_SENSE_MSG
            = MEDIA_SRV_SR22_HEADER_ID_START + 33;
    public static final int MEDIA_SRV_SETTINGS_MGR_SET_LAST_ENT_VOLUME
            = MEDIA_SRV_SR22_HEADER_ID_START + 34;
    public static final int MEDIA_SRV_MNGR_VHCL_MDL_CHECK
            = MEDIA_SRV_SR22_HEADER_ID_START + 35;
    public static final int MEDIA_SRV_SETTINGS_MGR_SET_ENT_VOLUME
            = MEDIA_SRV_SR22_HEADER_ID_START + 36;
    public static final int MEDIA_SRV_USB_SCR_INTERFACE_EXIT_BROWSE
            = MEDIA_SRV_SR22_HEADER_ID_START + 37;
    public static final int MEDIA_SRV_MNGR_NTFY_KEY_SENSE_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 38;
    public static final int MEDIA_SRV_MNGR_IS_KEY_SENSE_MUTE
            = MEDIA_SRV_SR22_HEADER_ID_START + 39;
    public static final int MEDIA_SRV_MNGR_SHOW_KEY_SENSE_POPUP
            = MEDIA_SRV_SR22_HEADER_ID_START + 40;
    public static final int MEDIA_SRV_MNGR_GET_KEY_SENSE_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 41;
    public static final int MEDIA_SRV_AUD_MGR_PLAY_CONF_TONE
            = MEDIA_SRV_SR22_HEADER_ID_START + 42;
    public static final int MEDIA_SRV_MGR_HNDL_PRO_ATTACH
            = MEDIA_SRV_SR22_HEADER_ID_START + 43;
    public static final int MEDIA_SRV_AUD_MGR_REQ_CHNG_MUTE_STATE
            = MEDIA_SRV_SR22_HEADER_ID_START + 44;
    public static final int MEDIA_SRV_MNGR_NTFY_KEY_SENSE_PLAY_CHANGE
            = MEDIA_SRV_SR22_HEADER_ID_START + 45;
    public static final int MEDIA_SRV_MGR_NOTIFY_SERVICE_READY
            = MEDIA_SRV_SR22_HEADER_ID_START + 46;
    public static final int MEDIA_IS_PA_READY
            = MEDIA_SRV_SR22_HEADER_ID_START + 47;
    public static final int MEDIA_SRV_DB_MGR_SET_LAST_BRW_CNTXT_THREAD_DB_RESULT
            = MEDIA_SRV_SR22_HEADER_ID_START + 48;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_SHUFFLE_STS
            = MEDIA_SRV_SR22_HEADER_ID_START + 49;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_SHUFFLE_STS_ILLEGAL_STATE_EXCEPTN
            = MEDIA_SRV_SR22_HEADER_ID_START + 50;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_REPEAT_STS
            = MEDIA_SRV_SR22_HEADER_ID_START + 51;
    public static final int MEDIA_SRV_BT_INTERFACE_GET_REPEAT_STS_STATE_EXCEPTN
            = MEDIA_SRV_SR22_HEADER_ID_START + 52;
    public static final int MEDIA_SRV_MTP_MGR_INIT
            = MEDIA_SRV_SR22_HEADER_ID_START + 53;
    public static final int MEDIA_KEY_SNS_MNGR_INIT
            = MEDIA_SRV_SR22_HEADER_ID_START + 54;
    public static final int MEDIA_KEY_SNS_MNGR_VOL_REG_LSNR
            = MEDIA_SRV_SR22_HEADER_ID_START + 55;
    public static final int MEDIA_KEY_SNS_MNGR_VOL_UNREG_LSNR
            = MEDIA_SRV_SR22_HEADER_ID_START + 56;
    public static final int MEDIA_SRV_MGR_GET_MEDIA_INIT_DATA
            = MEDIA_SRV_SR22_HEADER_ID_START + 57;
    public static final int MEDIA_SRV_MGR_SEND_BRDST_TO_HMI
            = MEDIA_SRV_SR22_HEADER_ID_START + 58;
    public static final int MEDIA_SRV_BT_MGR_STOP
            = MEDIA_SRV_SR22_HEADER_ID_START + 59;
    public static final int MEDIA_SRV_AM_MGR_STOP
            = MEDIA_SRV_SR22_HEADER_ID_START + 60;
    public static final int MEDIA_SRV_SXM_MGR_STOP
            = MEDIA_SRV_SR22_HEADER_ID_START + 61;
    public static final int MEDIA_SRV_DAB_MGR_STOP
            = MEDIA_SRV_SR22_HEADER_ID_START + 62;
    public static final int MEDIA_SRV_FM_MGR_STOP
            = MEDIA_SRV_SR22_HEADER_ID_START + 63;
    public static final int MEDIA_SRV_BT_MGR_NTFY_CONN_STS_PLAY_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 64;
    public static final int MEDIA_SRV_MTP_MGR_START_SRC_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 65;
    public static final int MEDIA_SRV_MTP_MGR_ESTATE_CHNG
            = MEDIA_SRV_SR22_HEADER_ID_START + 66;
    public static final int MEDIA_SRV_MTP_MGR_NTFY_INDEX_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 67;
    public static final int MEDIA_SRV_MTP_MGR_NTFY_INDEX_STATUS_NOT_HANDLED
            = MEDIA_SRV_SR22_HEADER_ID_START + 68;
    public static final int MEDIA_SRV_MTP_MGR_NTFY_TRK_CHNG
            = MEDIA_SRV_SR22_HEADER_ID_START + 69;
    public static final int MEDIA_SRV_MTP_MGR_NTFY_CON_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 70;
    public static final int MEDIA_SRV_MTP_MGR_FORCE_STOP
            = MEDIA_SRV_SR22_HEADER_ID_START + 71;
    public static final int MEDIA_SRV_MGR_ATTACHED_USB_SRC_NOT_HANDLED
            = MEDIA_SRV_SR22_HEADER_ID_START + 72;
    public static final int MEDIA_SRV_BT_LSNR_NTFY_ACTV_DVC_CHNG
            = MEDIA_SRV_SR22_HEADER_ID_START + 73;
    public static final int MEDIA_SRV_BT_MGR_PLAY_NOT_READY
            = MEDIA_SRV_SR22_HEADER_ID_START + 74;
    public static final int MEDIA_SRV_BT_MGR_NTFY_ACTV_DEV_CHNG_ID
            = MEDIA_SRV_SR22_HEADER_ID_START + 75;
    public static final int MEDIA_SRV_BT_MGR_NTFY_CONN_STS_DEV_ID
            = MEDIA_SRV_SR22_HEADER_ID_START + 76;
    public static final int MEDIA_SRV_BT_MGR_BT_CONNECTION_HANDLER_PLAY
            = MEDIA_SRV_SR22_HEADER_ID_START + 77;
    public static final int MEDIA_SRV_PA_CLOUD_DATA_MGR_NOTIFY_AMM
            = MEDIA_SRV_SR22_HEADER_ID_START + 78;
    public static final int MEDIA_SRV_PA_CLOUD_DATA_MGR_NOTIFY_AMM_DEFAULT_KEY
            = MEDIA_SRV_SR22_HEADER_ID_START + 79;
    public static final int MEDIA_SRV_PROJ_MGR_SRC_NTFCN_AND_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 80;
    public static final int MEDIA_SRV_MGR_ACTV_PROJ_SRV_TYPE_AND_RECVD_SRV_TYPE
            = MEDIA_SRV_SR22_HEADER_ID_START + 81;
    public static final int MEDIA_SRV_USB_MGR_PAUSE
            = MEDIA_SRV_SR22_HEADER_ID_START + 82;
    public static final int MEDIA_SRV_USB_MGR_CURR_PLAY_STATUS
            = MEDIA_SRV_SR22_HEADER_ID_START + 83;

    /**
     * @brief private constructor for restricting other classes from creating object of this class
     */
    private MediaServiceLogIds() {
    }
}
