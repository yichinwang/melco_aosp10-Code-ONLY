/**
 * @file        AlexaAdapterServiceLogId.java
 * Class sued to store the value of the AlexaAdapter service logdog id's.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

/**
 * Class sued to store the value of the AlexaAdapter service logdog id's.
 */

public class AlexaAdapterServiceLogId {

    /**
     * Logdog Id 2000050 is the function Id defined for AlexaAdapter.
     * The header 2000050 is reserved for test debug logs.
     * Alexa Adapter Manager(AAM) logdog header value range is 2000051 ~ 2000150.
     * Alexa Adapter Service(AAS) logdog header value range starts from 2000151.
     */
    public static final int ALEXA_ADAPTER_SRV_HEADER_ID_START
            = AlexaAdapterManagerLogId.ALEXA_ADAPTER_HEADER_ID_END;

    public static final int AAS_ON_CREATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 1;
    public static final int AAS_START_COMMAND
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 2;
    public static final int AAS_ON_BIND
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 3;
    public static final int AAS_REG_OR_BIND_ESM
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 4;
    public static final int AAS_REG_EXTENDED_SRV_MGR
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 5;
    public static final int AAS_REG_ESM_SUCCESS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 6;
    public static final int AAS_REG_ESM_FAILED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 7;
    public static final int AAS_REGISTERED_EXTENDED_SRV_MGR
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 8;
    public static final int AAS_FW_SRV_CRASH_RECEIVER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 9;
    public static final int AAS_FW_SRV_CRASH_AUDIO_MODE_SRV
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 10;
    public static final int AAS_FW_SRV_CRASH_ESM_SRV
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 11;
    public static final int AAS_FW_SRV_CRASH_EXTERNAL_INPUT_KEY_SRV
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 12;
    public static final int AAS_FW_SRV_CRASH_VEHICLE_CONFIG_READER_SRV
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 13;
    public static final int AAS_FW_SRV_EXT_SRV_MGN_BROADCAST_RECEIVER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 14;
    public static final int AAS_EXT_SRV_MGR_CONNECTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 15;
    public static final int AAS_EXT_SRV_MGR_DISCONNECTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 16;
    public static final int AAS_REG_OR_BIND_ESM_STATUS_FALSE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 17;
    public static final int AAS_MED_MGR_INIT_NOT_SERVICE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 18;
    public static final int AAS_MED_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 19;
    public static final int AAS_MED_MGR_REG_MED_LIST
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 20;
    public static final int AAS_MED_MGR_CHANGE_AUD_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 21;
    public static final int AAS_MED_MGR_CHANGE_SHUFFLE_MODE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 22;
    public static final int AAS_MED_MGR_CHANGE_LOOP_MODE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 23;
    public static final int AAS_MED_MGR_CHANGE_THUMB_UP_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 24;
    public static final int AAS_MED_MGR_CHANGE_THUMB_DOWN_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 25;
    public static final int AAS_MED_MGR_PLAY_NEXT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 26;
    public static final int AAS_MED_MGR_PLAY_PREVIOUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 27;
    public static final int AAS_MED_MGR_PLAY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 28;
    public static final int AAS_MED_MGR_PAUSE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 29;
    public static final int AAS_MED_MGR_UPDATE_PLAYBACK_CONTROLLER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 30;
    public static final int AAS_MED_MGR_UN_REGISTER_ALEXA_MEDIA_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 31;
    public static final int AAS_MED_MGR_GET_COVER_ART
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 32;
    public static final int AAS_MED_MGR_GET_MSP_LOGO_DAY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 33;
    public static final int AAS_MED_MGR_GET_MSP_LOGO_NIGHT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 34;
    public static final int AAS_MED_MGR_GET_MEDIA_MGR_TYPE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 35;
    public static final int AAS_MED_MGR_REQUEST_METADATA
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 36;
    public static final int AAS_MED_MGR_REQUEST_PLAYBACK_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 37;
    public static final int AAS_MED_MGR_IS_METADATA_EXISTS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 38;
    public static final int AAS_MED_MGR_ACCOUNT_LINKED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 39;
    public static final int AAS_MED_MGR_METADATA_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 40;
    public static final int AAS_MED_MGR_PLAYBACK_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 41;
    public static final int AAS_MED_MGR_BROW_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 42;
    public static final int AAS_MED_MGR_BROW_SUSPENDED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 43;
    public static final int AAS_MED_MGR_BROW_FAILED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 44;
    public static final int AAS_MED_MGR_IS_CONTROLLER_NOT_EMPTY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 45;
    public static final int AAS_MED_MGR_SEND_CUSTOM_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 46;
    public static final int AAS_APP_MGR_REQ_AUTH_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 47;
    public static final int AAS_APP_MGR_REGISTER_ALEXA_APP_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 48;
    public static final int AAS_APP_MGR_ON_ALEXA_SOURCE_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 49;
    public static final int AAS_APP_MGR_INTERRUPT_ALEXA_SESSION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 50;
    public static final int AAS_APP_MGR_CLOSE_ALEXA_SESSION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 51;
    public static final int AAS_APP_MGR_UN_REGISTER_ALEXA_APP_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 52;
    public static final int AAS_APP_RESTORE_MGR_SERVICE_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 53;
    public static final int AAS_APP_RESTORE_MGR_SERVICE_DISCONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 54;
    public static final int AAS_APP_RESTORE_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 55;
    public static final int AAS_APP_RESTORE_MGR_REG_CALLBACK
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 56;
    public static final int AAS_APP_RESTORE_MGR_UN_REG_CALLBACK
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 57;
    public static final int AAS_APP_RESTORE_MGR_BIND_APP_MANAGER_SERVICE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 58;
    public static final int AAS_EIK_MANAGER_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 59;
    public static final int AAS_EIK_MANAGER_SET_BINDER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 60;
    public static final int AAS_EIK_MANAGER_SUBSCRIBE_PHONE_KEY_PRESS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 61;
    public static final int AAS_EIK_MANAGER_SUBSCRIBE_VOICE_KEY_PRESS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 62;
    public static final int AAS_REGISTER_ALEXA_PHONE_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 63;
    public static final int AAS_UNREGISTER_ALEXA_PHONE_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 64;
    public static final int AAS_FSS_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 65;
    public static final int AAS_FSS_BIND_FEATURE_SET_SERVICE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 66;
    public static final int AAS_FSS_ON_SERVICE_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 67;
    public static final int AAS_FSS_ON_SERVICE_DISCONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 68;
    public static final int AAS_FSS_REQUEST_FEATURES_AVAILABILITY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 69;
    public static final int AAS_FSS_GET_INT_FEATURE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 70;
    public static final int AAS_FSS_IS_FEATURE_AVAILABLE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 71;
    public static final int AAS_RESTORE_MANAGER_RESTORE_COMPLETE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 72;
    public static final int AAS_RESTORE_MANAGER_IS_ALEXA_APP_INSTALLED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 73;
    public static final int AAS_VPS_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 74;
    public static final int AAS_VPS_MGR_SUBSCRIBE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 75;
    public static final int AAS_VPS_MGR_NOTIFY_START_COMPLETE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 76;
    public static final int AAS_VPS_MGR_NOTIFY_STOP_PROCESSING_COMPLETE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 77;
    public static final int AAS_MGR_VPS_START
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 78;
    public static final int AAS_MGR_VPS_RESTART
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 79;
    public static final int AAS_MGR_VPS_RESUME
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 80;
    public static final int AAS_MGR_VPS_STOP
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 81;
    public static final int AAS_MGR_FSS_SERVICE_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 82;
    public static final int AAS_MGR_APP_RESTORE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 83;
    public static final int AAS_MGR_ON_KEY_EVENT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 84;
    public static final int AAS_MGR_ON_KEY_LONG_PRESS_EVENT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 85;
    public static final int AAS_MGR_REGISTER_ALEXA_APP_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 86;
    public static final int AAS_MGR_UN_REGISTER_ALEXA_APP_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 87;
    public static final int AAS_MGR_REGISTER_ALEXA_MEDIA_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 88;
    public static final int AAS_MGR_UN_REGISTER_ALEXA_MEDIA_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 89;
    public static final int AAS_MGR_REGISTER_ALEXA_PHONE_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 90;
    public static final int AAS_MGR_UNREGISTER_ALEXA_PHONE_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 91;
    public static final int AAS_MED_MGR_IS_AUTH_STATE_EXISTS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 92;
    public static final int AAS_MGR_UPDATE_PLAYBACK_CONTROLLER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 93;
    public static final int AAS_MGR_REQUEST_AUTH_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 94;
    public static final int AAS_MGR_REQUEST_AUDIO_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 95;
    public static final int AAS_MGR_ABANDON_ALEXA_SESSION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 96;
    public static final int AAS_MGR_REGISTER_APP_RESTORE_CALLBACK
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 97;
    public static final int AAS_MGR_ON_ALEXA_SOURCE_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 98;
    public static final int AAS_MGR_INTERRUPT_ALEXA_SESSION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 99;
    public static final int AAS_MGR_CLOSE_ALEXA_SESSION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 100;
    public static final int AAS_MGR_REQUEST_METADATA
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 101;
    public static final int AAS_MGR_REQUEST_PLAYBACK_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 102;
    public static final int AAS_MGR_CHANGE_AUDIO_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 103;
    public static final int AAS_MGR_CHANGE_SHUFFLE_MODE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 104;
    public static final int AAS_MGR_CHANGE_LOOP_MODE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 105;
    public static final int AAS_MGR_CHANGE_THUMB_UP_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 106;
    public static final int AAS_MGR_CHANGE_THUMB_DOWN_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 107;
    public static final int AAS_MGR_PLAY_NEXT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 108;
    public static final int AAS_MGR_PLAY_PREVIOUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 109;
    public static final int AAS_MGR_PLAY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 110;
    public static final int AAS_MGR_PAUSE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 111;
    public static final int AAS_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 112;
    public static final int AAS_APP_MGR_OPEN_ALEXA_SESSION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 113;
    public static final int AAS_MNGR_START_APP
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 114;
    public static final int AAS_MGR_INIT_MEDIA_MANAGER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 115;
    public static final int AAS_ON_DESTROY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 116;
    public static final int AAS_MGR_GET_MEDIA_MANAGER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 117;
    public static final int AAS_MGR_TRY_START
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 118;
    public static final int AAS_MGR_TRY_START_THREAD_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 119;
    public static final int AAS_MGR_IS_ALEXA_APP_INSTALLED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 120;
    public static final int AAS_MGR_HANDLE_BROWSE_BUTTONS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 121;
    public static final int AAS_AMM_SET_BINDER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 122;
    public static final int AAS_AMM_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 123;
    public static final int AAS_MED_MGR_PLAYBACK_STATE_EVENT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 124;
    public static final int AAS_VEH_CONFIG_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 125;
    public static final int AAS_APP_RESTORE_MGR_UN_REG_CALLBACK_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 126;
    public static final int AAS_APP_RESTORE_MGR_BIND_APP_MANAGER_SERVICE_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 127;
    public static final int AAS_APP_RESTORE_MGR_REG_CALLBACK_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 128;
    public static final int AAS_EIK_MANAGER_RUNNABLE_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 129;
    public static final int AAS_FSS_REQUEST_FEATURES_AVAILABILITY_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 130;
    public static final int AAS_FSS_GET_INT_FEATURE_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 131;
    public static final int AAS_FSS_IS_FEATURE_AVAILABLE_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 132;
    public static final int AAS_VPS_MGR_SUBSCRIBE_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 133;
    public static final int AAS_VPS_MGR_NOTIFY_START_COMPLETE_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 134;
    public static final int AAS_VPS_MGR_NOTIFY_STOP_PROCESSING_COMPLETE_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 135;
    public static final int AAS_MED_MGR_BROW_CONNECTED_CONTROLLER_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 136;
    public static final int AAS_VEH_CONFIG_SET_BINDER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 137;
    public static final int AAS_VPS_MGR_NOTIFY_START_COMPLETE_EVENT_NOT_HANDLED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 138;
    public static final int AAS_VPS_MGR_UN_SUBSCRIBE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 139;
    public static final int AAS_VPS_MGR_UN_SUBSCRIBE_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 140;
    public static final int AAS_VPS_MGR_SUBSCRIBE_FAILURE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 141;
    public static final int AAS_VPS_MGR_UN_SUBSCRIBE_FAILURE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 142;
    public static final int AAS_VPS_MGR_SUBSCRIBE_SUCCESS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 143;
    public static final int AAS_VPS_MGR_UN_SUBSCRIBE_SUCCESS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 144;
    public static final int AAS_IPC_SRV_MGR_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 145;
    public static final int AAS_IPC_SRV_MGR_DISCONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 146;
    public static final int AAS_IPC_SRV_UN_SUB_TELE_MATIC_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 147;
    public static final int AAS_IPC_SRV_IPC_SRV_DISCONNECTED_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 148;
    public static final int AAS_IPC_SRV_MGR_NOTIFY_STATUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 149;
    public static final int AAS_IPC_SRV_MGR_NOTIFY_ALL_STATUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 150;
    public static final int AAS_IPC_SRV_MGR_NOTIFY_STATUS_WITH_REQUEST_RES
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 151;
    public static final int AAS_SRV_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 152;
    public static final int AAS_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_1
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 153;
    public static final int AAS_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 154;
    public static final int AAS_IPC_SRV_NOTIFY_AUDIO_STATUS2_INFO_CODE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 155;
    public static final int AAS_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT1
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 156;
    public static final int AAS_AUD_BUFFER_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 157;
    public static final int AAS_AUD_BUFFER_MGR_START_RECORDING
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 158;
    public static final int AAS_IPC_SRV_BIND_SUCCESS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 159;
    public static final int AAS_IPC_SRV_BIND_FAILED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 160;
    public static final int AAS_IPC_SRV_BIND_TELE_MATIC_REQUEST
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 161;
    public static final int AAS_IPC_SRV_BIND_TELE_MATIC_REQUEST_INTERFACE_SUBS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 162;
    public static final int AAS_IPC_SRV_IPC_SRV_CONNECTED_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 163;
    public static final int AAS_MED_MGR_EXTRACT_METADATA
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 164;
    public static final int AAS_CONFIG_MGR_GET_VCONFIG_PROJECTION_MODE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 165;
    public static final int AAS_CONFIG_MGR_GET_VCONFIG_VEHICLE_MODEL
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 166;
    public static final int AAS_MEDIA_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_WL_MX
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 167;
    public static final int AAS_INFOTNMNT_STATE_MGR_IS_STATE_CHNG_LISTNR
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 168;
    public static final int AAS_INFOTNMNT_STATE_MGR_ISM_SRV_CONNECTD
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 169;
    public static final int AAS_INFOTNMNT_STATE_MGR_ON_SRV_CONNECTD_EXCEPTN
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 170;
    public static final int AAS_INFOTNMNT_STATE_MGR_ISM_SRV_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 171;
    public static final int AAS_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_SUCCESS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 172;
    public static final int AAS_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_FAILED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 173;
    public static final int AAS_MED_MGR_ON_AUDIO_MODE_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 174;
    public static final int AAS_MED_MGR_ON_SYSTEM_STATE_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 175;
    public static final int AAS_MED_MGR_ON_EISSTATE_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 176;
    public static final int AAS_MGR_ISM_NOTIFY_SERVICE_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 177;
    public static final int AAS_MGR_ISM_ON_AUDIO_MODE_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 178;
    public static final int AAS_MGR_ISM_ON_SYSTEM_STATE_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 179;
    public static final int AAS_MGR_ISM_ON_EIS_STATE_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 180;
    public static final int AAS_MGR_IPC_SERVICE_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 181;
    public static final int AAS_MED_MGR_SND_IPC_TRACK_INFO
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 182;
    public static final int AAS_MED_MGR_SHOW_IPC_INFO
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 183;
    public static final int AAS_AUD_BUFFER_MGR_STOP_RECORDING
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 184;
    public static final int AAS_AMM_IS_ALEXA_SSESSION_ACTIVE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 185;
    public static final int AAS_MED_MGR_HNL_IPC_TRACK_TLE_NOT_AVL
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 186;
    public static final int AAS_AMM_IS_TOM_TOM_VR_ACTIVE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 187;
    public static final int AAS_APP_MGR_PRIMARY_DEVICE_CHANGED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 188;
    public static final int AAS_BROADCAST_ON_RECEIVE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 189;
    public static final int AAS_DEV_MGR_SRV_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 190;
    public static final int AAS_DEV_MGR_SRV_CONNECTED_EXCEPTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 191;
    public static final int AAS_DEV_MGR_SRV_DISCONN_EXCEPTN
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 192;
    public static final int AAS_DEV_MGR_SRV_DISCONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 193;
    public static final int AAS_DEV_MGR_SRV_PROFILE_STATUS_CHANGED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 194;
    public static final int AAS_PHONE_DEV_MGR_SRV_BIND
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 195;
    public static final int AAS_APP_MGR_CAR_PLAY_CONNECTION_STATE_CHANGED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 196;
    public static final int AAS_BIND_DEVICE_MANAGER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 197;
    public static final int AAS_CONFIG_MGR_GET_VCONFIG_VEHICLE_YEAR
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 198;
    public static final int AAS_MED_MGR_ON_AUDIO_MODE_CHANGE_SERVICE_NOT_READY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 199;
    public static final int AAS_MED_MGR_ON_SYSTEM_STATE_CHANGE_SERVICE_NOT_READY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 200;
    public static final int AAS_DEINIT_DEVICE_MANAGER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 201;
    public static final int AAS_APP_MGR_DE_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 202;
    public static final int AAS_APP_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 203;
    public static final int AAS_REG_FOR_LOC_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 204;
    public static final int AAS_EXCEPTION_LOG
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 205;
    public static final int AAS_MGR_GET_STARTED_BUTTON_ACTIVATED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 206;
    public static final int AAS_MED_MGR_GET_STARTED_BUTTON_ACTIVATED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 207;
    public static final int AAS_AUD_SIG_PROCESS_SET_BINDER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 209;
    public static final int AAS_AUD_SIG_PROCESS_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 210;
    public static final int AAS_FW_SRV_CRASH_ASP_SERVICE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 211;
    public static final int AAS_AUD_MGR_AUD_SOURCE_STATE_CHANGE_LISNR
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 212;
    public static final int AAS_AMM_IS_ALEXA_MUSIC_ACTIVE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 213;
    public static final int AAS_AMM_IS_WUW_ACTIVE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 214;
    public static final int AAS_AUD_MGR_CONVERT_AUDIO_SOURCE_ID
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 215;
    public static final int AAS_AUD_MGR_ON_ENTERTAINMENT_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 216;
    public static final int ASS_SCRN_MGR_ACTIVITY_STACK_CHANGED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 217;
    public static final int ASS_SCRN_MGR_FOREGROUND_ACTIVITIES_CHANGED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 218;
    public static final int ASS_SCRN_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 219;
    public static final int ASS_SCRN_MGR_GET_TOP_ACTIVITY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 220;
    public static final int ASS_SCRN_MGR_TOP_ACTIVITY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 221;
    public static final int AAS_EXT_KEY_MGR_REM_SHT_EXT_RUNN
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 222;
    public static final int AAS_AMM_IS_CALL_ACTIVE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 223;
    public static final int AAS_APP_MGR_NOTIFY_SHARED_MEMORY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 224;
    public static final int AAS_AUD_MIC_MGR_REQUEST_MIC
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 225;
    public static final int AAS_AUD_MIC_MGR_RELEASE_MIC
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 226;
    public static final int AAS_AUD_MIC_MGR_SET_TRANSIENT_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 227;
    public static final int AAS_CONFIG_MGR_GET_CORE_UNIQUIE_STEERING_WHEEL
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 228;
    public static final int AAS_AMM_ON_INFORMATION_ACTION_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 229;
    public static final int AAS_AMM_ENTERTAINMENT_MUTE_STATE_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 230;
    public static final int AAS_AMM_REQUEST_AUDIO_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 231;
    public static final int AAS_AMM_REGISTER_AUDIO_SOURCE_STATE_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 232;
    public static final int AAS_AMM_RELEASE_AUDIO_OUTPUT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 233;
    public static final int AAS_AMM_START_WUW_PROCESSING
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 234;
    public static final int AAS_AMM_REGISTER_MUTE_STATE_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 235;
    public static final int AAS_AMM_UN_REGISTER_CALLBACKS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 236;
    public static final int AAS_AMM_UPDATE_ALEXA_SOURCE_STATUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 237;
    public static final int AAS_AMM_START_INTERRUPT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 238;
    public static final int AAS_AUD_SIG_PROCESS_START
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 239;
    public static final int AAS_AUD_SIG_PROCESS_STOP
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 240;
    public static final int AAS_EIK_MANAGER_SUBSCRIBE_HK_FOR_ALEXA_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 241;
    public static final int AAS_EIK_MANAGER_UNSUBSCRIBE_HK_FOR_ALEXA_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 242;
    public static final int AAS_EIK_MANAGER_SUBSCRIBE_HK_FOR_ALEXA_VR
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 243;
    public static final int AAS_EIK_MANAGER_UNSUBSCRIBE_HK_FOR_ALEXA_VR
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 244;
    public static final int AAS_EIK_MANAGER_GET_HYBRID_KEY_TYPE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 245;
    public static final int AAS_MGR_AUDIO_FOCUS_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 246;
    public static final int AAS_MGR_MUTE_STATE_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 247;
    public static final int AAS_MGR_REQUEST_INFORMATION_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 248;
    public static final int AAS_MGR_MIC_EVENT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 249;
    public static final int AAS_MGR_HANDLE_VR_ACTIONS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 250;
    public static final int AAS_MGR_HANDLE_MEDIA_SOURCE_ACTIONS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 251;
    public static final int AAS_BROADCAST_ON_RECEIVE_PRIMARY_DEVICE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 252;
    public static final int AAS_BROADCAST_CLOSE_ALEXA_SESSION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 253;
    public static final int AAS_AUD_MGR_AUD_SOURCE_STATE_CALL_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 254;
    public static final int AAS_REG_SAM_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 255;
    public static final int AAS_STOP_SAM_LISTENER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 256;
    public static final int ASS_BT_CLINT_MGR_CONNECTED_DEVICE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 257;
    public static final int AAS_GET_SAM_STATE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 258;
    public static final int AAS_MGR_ALEXA_BUTTON_ACTIVATED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 259;
    public static final int AAS_REG_SAM_LISTENER_CALL
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 260;
    public static final int AAS_AUD_MIC_MGR_SET_BINDER
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 261;
    public static final int AAS_AUD_MIC_MGR_INIT
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 262;
    public static final int AAS_MGR_ALEXA_AUDIO_BUFFER_SHARED_MEMORY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 263;
    public static final int AAS_MGR_FORCE_CHANGE_AUDIO_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 264;
    public static final int AAS_MED_MGR_FORCE_CHANGE_AUD_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 265;
    public static final int AAS_AMM_ABANDON_AUDIO_SOURCE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 266;
    public static final int AAS_MED_BROWSER_NOT_CONNECTED
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 267;
    public static final int AAS_DISPLAY_CARD_STATUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 268;
    public static final int AAS_MGR_IS_VPS_COMPLETE_STATUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 269;
    public static final int AAS_BUFFER_READY
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 270;
    public static final int AAS_MGR_VOICE_LAST_STOP_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 271;
    public static final int AAS_MGR_CAMERA_ALEXA_STATUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 272;
    public static final int AAS_MGR_SET_ALEXA_STATUS
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 273;
    public static final int AAS_MGR_CAMERA_STATUS_CHANGE
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 274;
    public static final int AAS_APP_MGR_SEND_ALEXA_SOURCE_ACTION
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 275;
    public static final int AAS_MGR_LAST_MEDIA_SOURCE_ID
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 276;
    public static final int AAS_MGR_LAST_MEDIA_SOURCE_INFO
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 277;
    public static final int AAS_MGR_CHANGE_AUDIO_SOURCE_ON_STARTUP
            = ALEXA_ADAPTER_SRV_HEADER_ID_START + 278;

    private AlexaAdapterServiceLogId() {
    }
}
