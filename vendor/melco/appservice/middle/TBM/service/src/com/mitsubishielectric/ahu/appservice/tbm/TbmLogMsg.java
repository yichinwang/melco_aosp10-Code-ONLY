/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.HashMap;
import java.util.Map;

public class TbmLogMsg {
    public static final int TBM_FUNCTION_ID = 1127;

    public static final int TBMSA_MAKE_E_CALL = 1;
    public static final int TBMSA_CANCEL_E_CALL = 3;
    public static final int TBMSA_TERMINATE_E_CALL = 4;
    public static final int TBMSA_MAKE_A_CALL = 5;
    public static final int TBMSA_START_A_CALL = 6;
    public static final int TBMSA_CANCEL_A_CALL = 7;
    public static final int TBMSA_TERMINATE_A_CALL = 8;
    public static final int TBMSA_MAKE_IVA_CALL = 9;
    public static final int TBMSA_START_IVA_CALL = 10;
    public static final int TBMSA_CANCEL_IVA_CALL = 11;
    public static final int TBMSA_TERMINATE_IVA_CALL = 12;
    public static final int TBMSA_REG_SUBSCR_CHANGE = 20;
    public static final int TBMSA_REG_CALL_CHANGE = 21;
    public static final int TBMSA_UNREG_SUBSCR_CHANGE = 22;
    public static final int TBMSA_UNREG_CALL_CHANGE = 23;
    public static final int TBMSA_REG_SIG_CHANGE = 24;
    public static final int TBMSA_UNREG_SIG_CHANGE = 25;
    public static final int TBMSA_REG_ERROR_CHANGE = 26;
    public static final int TBMSA_UNREG_ERROR_CHANGE = 27;
    public static final int TBMSA_REG_WIFI_CHANGE = 28;
    public static final int TBMSA_UNREG_WIFI_CHANGE = 29;
    public static final int TBMSA_REG_DEVICE_LST_CHANGE = 30;
    public static final int TBMSA_UNREG_DEVICE_LST_CHANGE = 31;
    public static final int TBMSA_GET_CALL_STATE = 50;
    public static final int TBMSA_GET_CALL_TYPE = 51;
    public static final int TBMSA_GET_LTE_STATUS = 52;
    public static final int TBMSA_GET_SIGNAL_STATUS = 53;
    public static final int TBMSA_GET_PROVISION_STATUS = 54;
    public static final int TBMSA_GET_WIFI_SSID = 70;
    public static final int TBMSA_SET_WIFI_SSID = 71;
    public static final int TBMSA_GET_WIFI_PASSWRD = 72;
    public static final int TBMSA_SET_WIFI_PASSWRD = 73;
    public static final int TBMSA_GET_WIFI_DEVICES = 74;
    public static final int TBMSA_GET_WIFI_STATUS = 75;
    public static final int TBMSA_SET_WIFI_ONOFF = 77;
    public static final int TBMSA_GET_WIFI_FAIL_STS = 78;
    public static final int TBMSA_GET_GPS_FAIL_STS = 79;
    public static final int TBMSA_GET_ECALL_FAIL_STS = 80;
    public static final int TBMSA_GET_SYSTEM_FAIL_STS = 81;
    public static final int TBMSA_GET_BUB_FAIL_STS = 82;
    public static final int TBMSA_GET_SOS_CALL_TYPE = 83;
    public static final int TBMSA_GET_SOS_CALL_STATUS = 84;
    public static final int TBMSA_REG_SOS_CALL_CHANGE = 85;
    public static final int TBMSA_UNREG_SOS_CALL_CHANGE = 86;

    public static final int CP_GET_ARCH_CONFIG_EXCEPTION = 100;
    public static final int CP_ARCH_CONFIG_FAIL = 101;
    public static final int CP_GET_TBM_CONFIG_EXCEPTION = 102;
    public static final int CP_TBM_CONFIG_FAIL = 103;
    public static final int CP_ACALL_BUTTON_CONFIG_EXCEPTION = 104;
    public static final int CP_ACALL_BUTTON_CONFIG_FAIL = 105;
    public static final int CP_GET_USB_CONFIG_EXEPTION = 108;
    public static final int ENMN_SET_ENTITY_AVAILABLE_REMOTE_EXCEPTION = 106;
    public static final int ENMN_ADD_ENTITY_REMOTE_EXCEPTION = 107;
    public static final int TBMS_CONN_TO_ISM = 120;
    public static final int TBMS_ISM_DISCONNECT = 121;
    public static final int TBMS_ISM_BINDER_NULL = 122;
    public static final int TBMS_ISM_BIND_FAIL = 123;
    public static final int TBMS_ISM_BIND_SUCCESS = 124;
    public static final int TBMS_ISM_NOT_STARTED = 125;
    public static final int TBMS_EXCEPT_IN_VPS_MANAGER = 126;
    public static final int TBMS_EXCEPT_IN_VPS_NOTIFICATION = 127;
    public static final int TBMS_CONN_TO_IPC = 130;
    public static final int TBMS_IPC_DISCONNECT = 131;
    public static final int TBMS_IPC_BINDER_NULL = 132;
    public static final int TBMS_IPC_BIND_FAIL = 133;
    public static final int TBMS_IPC_BIND_SUCCESS = 134;
    public static final int TBMS_IPC_NOT_STARTED = 135;
    public static final int TBMS_EXCEPT_IN_VPS_MANAGER_IPC = 136;
    public static final int TBMS_CONN_TO_ESM = 137;
    public static final int TBMS_ESM_DISCONNECT = 138;
    public static final int TBMS_ESM_BINDER_NULL = 139;
    public static final int TBMS_ESM_BINDING_WAITING = 140;
    public static final int TBMS_IPC_BINDING_DIED = 141;
    public static final int TBMS_ISM_BINDING_DIED = 142;
    public static final int TBMS_TBM_NETWORK_NOT_FOUND = 143;
    public static final int TBMS_DEFAULT_ADAPTER = 144;
    public static final int TBMS_UNSUPPORTED_VEHICLE_MODEL = 145;
    public static final int TBMS_UNSUPPORTED_CAN_ARCHITECTURE = 146;
    public static final int TBMS_FAILED_TO_BIND_ISM = 147;
    public static final int TBMS_FAILED_TO_BIND_IPC = 148;
    public static final int TBMS_ESM_BINDING_ERROR = 149;

    public static final int TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_REQUEST = 200;
    public static final int TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_STATUS = 201;
    public static final int TBMCRS_SENDCALLREQUEST = 202;
    public static final int TBMTNRS_SENDTBMNOTIFICATIONREQUEST = 400;
    public static final int IPCMA_NOTIFY_IPCMANAGER = 450;
    public static final int IPCMA_SET_IPC_MANAGER = 451;
    public static final int CALL_ACTION_SET_SUCCESS = 452;
    public static final int CALL_REQUEST_SET_SUCCESS = 453;
    public static final int CALL_REQUEST_SET_EXCEPTION = 454;
    public static final int AHECM_NOTIFY_CALL_STATUS_FAIL = 460;
    public static final int AHECC_NOTIFY_CALL_STATUS_FAIL = 461;
    public static final int AHECS_NOTIFY_CALL_STATUS_FAIL = 462;
    public static final int AHECT_NOTIFY_CALL_STATUS_FAIL = 463;
    public static final int AHACM_NOTIFY_CALL_STATUS_FAIL = 470;
    public static final int AHACC_NOTIFY_CALL_STATUS_FAIL = 471;
    public static final int AHACS_NOTIFY_CALL_STATUS_FAIL = 472;
    public static final int AHACT_NOTIFY_CALL_STATUS_FAIL = 473;
    public static final int AHCF_NOTIFY_CALL_STATUS_FAIL = 474;
    public static final int TBMAMCCF_CREATE_COMMAND = 503;
    public static final int TBMWFP_ON_WIFI_FAIL_STATUS_CHANGE = 550;
    public static final int TBMWFP_ADD_LISTENER = 551;
    public static final int TBMWFP_ADD_LISTENER_ERROR = 552;
    public static final int TBMGP_ON_GPS_FAIL_STATUS_CHANGE = 590;
    public static final int TBMGP_ADD_LISTENER = 591;
    public static final int TBMGP_ADD_LISTENER_ERROR = 592;
    public static final int TBMBP_ON_BUB_FAIL_STATUS_CHANGE = 570;
    public static final int TBMBP_ADD_LISTENER = 571;
    public static final int TBMBP_ADD_LISTENER_ERROR = 572;
    public static final int TBMLSP_ON_LTE_STATUS_CHANGE = 530;
    public static final int TBMLSP_ADD_LISTENER = 531;
    public static final int TBMLSP_ADD_LISTENER_ERROR = 532;
    public static final int TBMCV_COMMAND_NULL = 600;
    public static final int TBMCV_COMMAND_NOT_ALLOWED = 601;
    public static final int TBMCV_COMMAND_DATA_NULL = 602;
    public static final int TBMCV_COMMAND_DATA_SIZE_INVALID = 603;
    public static final int TBMAVC_BUILD_FOR_ARCHITECTURE = 604;
    public static final int WIFI_STS_CONTAINS_THIS_LISTENER = 700;
    public static final int AHWF_STS_INVALID_COMMAND = 701;
    public static final int AMWF_STS_INVALID_COMMAND = 702;
    public static final int ACH_ILLEGAL_CALL_REQUEST = 800;
    public static final int ACH_START_CALL_ERROR = 801;
    public static final int ACH_CANCEL_CALL_ERROR = 802;
    public static final int ACH_TERM_CALL_ERROR = 803;
    public static final int ECH_CANCEL_CALL_ERROR = 812;
    public static final int ECH_TERM_CALL_ERROR = 813;
    public static final int IVACH_TERM_CALL_ERROR = 823;
    public static final int CSSC_CALL_STATUS_CHANGED_DURING_RVC = 900;
    public static final int PSC_PROVISIONING_CHANGED_DURING_RVC = 901;
    public static final int CSP_CONTAINS_THIS_LISTENER = 1101;
    public static final int AMCSR_INVALID_COMMAND = 1102;
    public static final int AHCSR_INVALID_COMMAND = 1103;
    public static final int SSP_CONTAINS_THIS_LISTENER = 1104;
    public static final int AMSS_INVALID_COMMAND = 1105;
    public static final int AHSS_INVALID_COMMAND = 1106;
    public static final int PP_CONTAINS_THIS_LISTENER = 1107;
    public static final int AMP_INVALID_COMMAND = 1108;
    public static final int AHP_INVALID_COMMAND = 1109;
    public static final int SFP_STATUS_CHANGED = 1110;
    public static final int SFP_CONTAINS_THIS_LISTENER = 1111;
    public static final int AMSFR_INVALID_COMMAND = 1112;
    public static final int AHSFR_INVALID_COMMAND = 1113;
    public static final int AHARR_INVALID_COMMAND = 1114;
    public static final int AMARR_INVALID_COMMAND = 1115;
    public static final int ARR_CONTAINS_THIS_LISTENER = 1116;
    public static final int MEL_MIC_EVENT = 1117;
    public static final int IAL_ACTION_NOTIFICATION = 1118;
    public static final int AMISR_INVALID_COMMAND = 1119;
    public static final int AHISR_INVALID_COMMAND = 1120;
    public static final int AMISR_IGNORED_COMMAND = 1121;
    public static final int ARP_NEW_AUDIO_REQUEST = 1130;
    public static final int ARP_SUBSCRIBE_LISTENER = 1131;
    public static final int ISMA_SUBSCRIBE_REAR_CAMERA_EXCEPTION = 1190;
    public static final int ISMA_UNSUBSCRIBE_REAR_CAMERA_EXCEPTION = 1191;
    public static final int ISMA_SUBSCRIBE_EXCEPTION = 1200;
    public static final int ISMA_UNSUBSCRIBE_EXCEPTION = 1201;
    public static final int ISMA_ACALL_EXCEPTION = 1202;
    public static final int ISMA_ECALL_EXCEPTION = 1203;
    public static final int ISMN_ACALL_NOTIFICATION = 1204;
    public static final int ISMN_ECALL_NOTIFICATION = 1205;
    public static final int RCSP_REAR_CAMERA_STATE_CHANGED = 1208;
    public static final int SYSSP_SYSTEM_STATE_CHANGED = 1210;
    public static final int ISMA_EERRORCALL_EXCEPTION = 1211;
    public static final int ISMA_GET_ECALL_ERROR_EXCEPTION = 1212;
    public static final int ISMA_FAILED_TO_SET_ERROR_STATUS = 1213;
    public static final int ISMA_EERRORCALL_SLEEP_EXCEPTION = 1214;
    public static final int ISMA_EERRORCALL_SUCCESS = 1215;
    public static final int CCI_SEND_COMMAND = 1301;
    public static final int CCI_REGISTER_CALLBACKS = 1302;
    public static final int CCI_UNREGISTER_CALLBACKS = 1303;
    public static final int CCI_NULL_CMD = 1304;
    public static final int CCI_RECEIVE_CMD = 1305;
    public static final int CCI_WRONG_CPUCOMMAND = 1306;
    public static final int CCI_REGISTER_ERROR_CALLBACK = 1307;
    public static final int CCI_UNREGISTER_ERROR_CALLBACK = 1308;
    public static final int AHDTR_INVALID_COMMAND = 1401;
    public static final int AMDTR_INVALID_COMMAND = 1402;
    public static final int DTP_CONTAINS_THIS_LISTENER = 1403;
    public static final int VPSADAPTER_START_RECEIVED = 1500;
    public static final int VPSADAPTER_RESTART_RECEIVED = 1501;
    public static final int VPSADAPTER_STOP_RECEIVED = 1502;
    public static final int VPSADAPTER_RESUME_RECEIVED = 1503;
    public static final int VPSADAPTER_VPS_SUBSCR = 1504;
    public static final int VPSADAPTER_VPS_SUBSCR_SUCCESS = 1505;
    public static final int VPSADAPTER_VPS_SUBSCR_FAIL = 1506;
    public static final int VPS_NOTIFY_START_COMPLETE = 1507;
    public static final int VPS_NOTIFY_START_REMOTE_EXCEPTION = 1508;
    public static final int VPS_NOTIFY_STOP_PROCESSING_REMOTE_EXCEPTION = 1509;
    public static final int VPS_NOTIFY_RESTART_REMOTE_EXCEPTION = 1510;
    public static final int VPS_NOTIFY_RESUME_REMOTE_EXCEPTION = 1511;

    public static final int CONCIERGE_PROCESSOR_EXISTING_LISTENER = 1600;
    public static final int AMCP_INVALID_COMMAND = 1601;
    public static final int AHCP_INVALID_COMMAND = 1602;
    public static final int AHNCR_INVALID_COMMAND = 1701;
    public static final int AMNCR_INVALID_COMMAND = 1702;
    public static final int NCP_CONTAINS_THIS_LISTENER = 1703;
    public static final int AHSYSFR_INVALID_COMMAND = 1901;
    public static final int AMSYSFR_INVALID_COMMAND = 1902;
    public static final int SYSFP_CONTAINS_THIS_LISTENER = 1903;
    public static final int AHSCR_INVALID_COMMAND = 1800;
    public static final int AMSCR_INVALID_COMMAND = 1801;
    public static final int SCTP_CONTAINS_THIS_LISTENER = 1802;
    public static final int CSS_SUBSCRIBE_LISTENER_NULL = 2000;
    public static final int CSS_UNSUBSCRIBE_LISTENER_NULL = 2001;
    public static final int CSS_NOTIFY_SUBSCRIBERS = 2002;
    public static final int CSS_ERROR_NOTIFYING_SUBSCRIBER = 2003;
    public static final int ESS_SUBSCRIBE_LISTENER_NULL = 2010;
    public static final int ESS_UNSUBSCRIBE_LISTENER_NULL = 2011;
    public static final int ESS_NOTIFY_SUBSCRIBERS = 2012;
    public static final int ESS_ERROR_NOTIFYING_SUBSCRIBER = 2013;
    public static final int SSS_SUBSCRIBE_LISTENER_NULL = 2101;
    public static final int SSS_UNSUBSCRIBE_LISTENER_NULL = 2102;
    public static final int SSS_ON_DATA_TX_STATUS_NULL = 2103;
    public static final int SSS_ON_LTE_STATUS_NULL = 2104;
    public static final int SSS_ON_NET_CONNECTION_NULL = 2105;
    public static final int SSS_ON_WIFI_STATUS_NULL = 2106;
    public static final int SSS_ON_SIGNAL_STRENGTH_NULL = 2107;
    public static final int SSS_NOTIFY_LISTENER = 2108;
    public static final int SSS_ERROR_NOTIFYING_SUBSCRIBER = 2109;
    public static final int SSS_SUBSCRIBE_LISTENER = 2200;
    public static final int SSS_UNSUBSCRIBE_LISTENER = 2201;
    public static final int SSS_CONSIERGE_NOTIFIED = 2202;
    public static final int SSS_PROVISIONING_NOTIFIED = 2203;
    public static final int SSS_CONSIERGE_NOTIFICATION_FAIL = 2204;
    public static final int SSS_PROVISIONING_NOTIFICATION_FAIL = 2205;
    public static final int SSS_LISTENER_NULL = 2206;
    public static final int SSS_CONCIERGE_STATUS_CHANGED = 2207;
    public static final int SSS_PROVISIONING_STATUS_CHANGED = 2208;
    public static final int CCSEL_ON_ERROR = 2300;
    public static final int SSA_SEND_SNA = 2400;
    public static final int OTT_STARTING_TIMER = 2500;
    public static final int OTT_ALREADY_STARTED = 2501;
    public static final int OTT_CANCELING_TIMER = 2502;
    public static final int OTT_TIMER_NOT_STARTED = 2503;
    public static final int OTT_TIMER_EXPIRED = 2504;
    public static final int ECST_STOP_TIMER = 2550;
    public static final int CPST_START_TIMER = 2551;
    public static final int ECSDT_START_TIMER = 2552;
    public static final int ATLMWFDLR_ONCPUCMD_NOTVALID = 2700;
    public static final int ATLMWFDLR_ONCPUCMD_TOMUCHDEVIES = 2701;
    public static final int WFDLP_ADD_EXISTS_LISTENERS = 2702;
    public static final int ATLHWFDLR_ONCPUCMD = 2703;
    public static final int WFCDLS_SUBSCRIBE_WITH_NULL = 2704;
    public static final int WFCDLS_UNSUBSCRIBE_WITH_NULL = 2705;
    public static final int WFCDLS_NOTIFY_EXCEPTION = 2706;
    public static final int WFSS_SUBSCR_LISTENER_NULL = 2600;
    public static final int WFSS_UNSUBSCR_LISTENER_NULL = 2601;
    public static final int WFSS_EXCEPTION = 2602;
    public static final int WFSS_CONTROLLER_EXCEPTION = 2603;
    public static final int WFSS_NOTIF_PROC_LISTENER_EXISTS = 2604;
    public static final int WFSS_CONTROLLER_TIME_OUT = 2605;
    public static final int WFCS_SETWIFIONOFF = 2606;
    public static final int WFCS_SETWIFIONOFF_EXCEPTION = 2607;
    public static final int WFSS_CONTROLLER_WRONG_SSID_LENGTH = 2608;

    public static final int WFSDS_SUBSCR_LISTENER_FAIL = 2610;
    public static final int WFSDS_UNSUBSCR_LISTENER_FAIL = 2611;
    public static final int WFCDDI_SUBSCR_LISTENER_FAIL = 2612;
    public static final int WFCDDI_UNSUBSCR_LISTENER_FAIL = 2613;
    public static final int WFCDDI_GET_WIFI_CONNECTED_DEVICES_FAIL = 2614;
    public static final int WFSDH_GET_WIFI_STATUS = 2615;
    public static final int WFSDH_SET_WIFI_ON_OFF = 2617;
    public static final int WFDPH_GET_PASSWORD = 2618;
    public static final int WFDPH_SET_PASSWORD = 2619;
    public static final int WFDSC_GET_WIFI_SSID = 2620;
    public static final int WFDSC_SET_WIFI_SSID = 2621;

    public static final int TPM_SHOW_REQUEST = 2800;
    public static final int TPM_SHOW_INVALID_ID = 2801;
    public static final int TPM_SHOW_REMOTE_EXCEPTION = 2802;
    public static final int PC_ADD_EXISTS = 2804;
    public static final int PC_ADD = 2805;
    public static final int PC_REMOVE_BY_POPUP_ID = 2806;
    public static final int PC_REMOVE_FAIL = 2807;
    public static final int ISMA_AVAL_SUBSCRIBE_EXCEPTION = 2808;
    public static final int ISMA_AVAL_UNSUBSCRIBE_EXCEPTION = 2809;
    public static final int PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_CANCEL_RESULT = 2810;
    public static final int PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_EXCEPTION = 2811;
    public static final int PC_REMOVE_BY_POPUP_ID_KEY_NOT_FOUND = 2812;
    public static final int PC_REMOVE_BY_SEQUENCE_NUMBER = 2813;
    public static final int PC_REMOVE_BY_SEQUENCE_NUMBER_KEY_NOT_FOUND = 2814;
    public static final int TPM_RECEIVE_INTENT_WITH_SEQUENCE_NUMBER = 2815;
    public static final int TPM_RECEIVE_INTENT_WITHOUT_SEQUENCE_NUMBER = 2816;
    public static final int TPM_PNL_ON_STATE_CHANGED = 2817;
    public static final int TPM_ADD_POPUP_TO_QUEUE = 2818;
    public static final int TPM_SHOW_POPUP_FROM_QUEUE = 2819;
    public static final int TPM_CALL_APP_PACKAGE_NOT_FOUND = 2820;
    public static final int PN_BUB_NO_FAIL = 2821;
    public static final int TPM_REQUEST_PM_SHOW = 2822;
    public static final int ISMA_EMERGENCY_AUDIO_SUBSCRIBE_EXCEPTION = 2823;
    public static final int ISMA_EMERGENCY_AUDIO_UNSUBSCRIBE_EXCEPTION = 2824;
    public static final int PN_SOS_FAIL_SCHEDULED = 2825;
    public static final int PN_SOS_FAIL_CANCELLED = 2826;
    public static final int TPM_BACKLIGHT_NOT_NEEDED = 2827;
    public static final int TPM_FNA_ALREADY_REQUESTED = 2828;

    public static final int IVACH_MAKE = 3000;
    public static final int IVACH_START = 3001;
    public static final int IVACH_CANCEL = 3002;
    public static final int IVACH_TERMINATE = 3003;
    public static final int AHIVACC_NOTIFY_CALL_STATUS_FAIL = 3004;
    public static final int AHIVACM_NOTIFY_CALL_STATUS_FAIL = 3005;
    public static final int AHIVACS_NOTIFY_CALL_STATUS_FAIL = 3006;
    public static final int AHIVACT_NOTIFY_CALL_STATUS_FAIL = 3007;

    public static final int SOCKAD_CONNECTING_TO = 2900;
    public static final int SOCKAD_SUCCESSFULLY_CONNECTED_TO = 2901;
    public static final int SOCKAD_UNABLE_TO_CONNECT_TO = 2902;
    public static final int SOCKAD_DISCONNECTING_FROM = 2903;
    public static final int SOCKAD_DISCONNECTING_SOCKET_NULL = 2904;
    public static final int SOCKAD_DISCONNECTING_SOCKET_CLOSED = 2905;
    public static final int SOCKAD_DISCONNECTING_DISCONNECTED = 2906;
    public static final int SOCKAD_DISCONNECTING_EXCEPTION = 2907;
    public static final int SOCKAD_READ_EXCEPTION = 2908;
    public static final int SOCKAD_WRITE_EXCEPTION = 2909;

    public static final int WPSC_SENDING_GET_PASSWORD_REQUEST = 3100;
    public static final int WPSC_OBTAINING_PASSWORD = 3101;
    public static final int WPSC_OBTAINING_PASSWORD_EXCEPTION = 3102;
    public static final int WPSC_SET_PASSWORD_TOO_LONG = 3103;
    public static final int WPSC_SENDING_SET_PASSWORD_REQUEST = 3104;
    public static final int WPSC_OBTAINING_SET_RESULT = 3105;
    public static final int WPSC_OBTAINING_SET_RESULT_EXCEPTION = 3106;

    public static final int SPRP_WRONG_START_SEQUENCE = 3200;
    public static final int SPRP_WRONG_MESSAGE_ID = 3201;

    public static final int GPRP_WRONG_START_SEQUENCE = 3300;
    public static final int GPRP_WRONG_MESSAGE_ID = 3301;

    public static final int WPH_PASSWORD_SET_RESULT = 3400;
    public static final int WPH_WRONG_PASSWORD_LENGTH = 3401;
    public static final int WPH_PASSWORD_RESET = 3402;

    public static final int ECSIKI_INTERCEPTION_ON = 3501;
    public static final int ECSIKI_INTERCEPTION_OFF = 3502;

    public static final int ECEIKSL_ONKEYCB_IGNORE = 3601;
    public static final int ECEIKSL_ONKEYLONGPRESSCB_IGNORE = 3602;

    public static final int AMMA_REQUEST_MIC = 3700;
    public static final int AMMA_RELEASE_MIC = 3701;
    public static final int AMMA_SET_VOLUME = 3702;
    public static final int AMMA_ROUTE_AUDIO = 3703;
    public static final int AMMA_UNROUTE_AUDIO = 3704;
    public static final int AMMA_SET_MODE = 3705;
    public static final int AMMA_STOP_SIGNAL_PROCESSING = 3706;
    public static final int AMMA_SET_CONFIG_DATA = 3707;
    public static final int AMMA_START_SIGNAL_PROCESSING = 3708;
    public static final int AMMA_GET_ATTRIBUTES = 3709;
    public static final int ASC_ERROR = 3710;
    public static final int ASC_INFO = 3711;
    public static final int ATF_INFO = 3712;
    public static final int ARF_INFO = 3713;
    public static final int AS_INFO = 3714;
    public static final int AS_ERROR = 3715;
    public static final int AMMC_AUDIO_REQ_EXCEPTION = 3720;
    public static final int AMMC_CALL_STATE_EXCEPTION = 3721;
    public static final int AMMC_AUDIO_REQUEST_DURING_RVC = 3722;
    public static final int AMMC_CALL_STATE_CHANGED_DURING_RVC = 3723;
    public static final int AMMC_NEW_AUDIO_REQUEST = 3725;
    public static final int DAMMC_NEW_AUDIO_REQUEST = 3750;
    public static final int DAMMC_RVC_CHANGED = 3751;
    public static final int DAMMC_CALL_STATE_CHANGED = 3752;
    public static final int AMMA_EXCEPTION_CAN_NOT_UNROUTE_AUDIO = 3753;
    public static final int AMMC_VOICE_CALL_SIGNAL_PROC_NOT_STARTED = 3754;
    public static final int AMMA_FAILED_TO_RELEASE_MIC = 3755;
    public static final int AMMC_NOT_ALLOWED_TO_ROUTE_AUDIO = 3756;
    public static final int DAMMC_SYSTEM_STATE_CHANGED = 3757;
    public static final int DAMMC_EMERGENCY_AUDIO_STATUS_CHANGED = 3758;

    public static final int TBM_EXNTM_REGISTER_PLUGIN = 3800;
    public static final int TBM_EXNTM_ON_PLUGIN_REGISTERED = 3801;
    public static final int TBM_EXNTM_REGISTER_ENTITY_EVENT_LSTNR = 3802;
    public static final int TBM_EXNTM_SET_ENTITY_AVAILABLE = 3803;
    public static final int TBM_EXNTM_ADD_TOP_ENTITY = 3804;
    public static final int TBM_EXNTM_ON_APP_START = 3805;
    public static final int TBM_EXNTM_ON_APP_STOP = 3806;
    public static final int TBM_EXNTM_ON_SIGNAL_STRENGTH = 3807;
    public static final int TBM_EXNTM_FAILED_TO_PARSE_CAPS = 3808;
    public static final int TBM_EXNTM_TCU_CAPS_ABSENT = 3809;
    public static final int TBM_EXNTM_ENTITY_NOT_FOUND = 3810;
    public static final int TBM_EXNTM_CONTROLLER_IS_NULL = 3811;
    public static final int TBM_EXNTM_ADD_ENTITY_CB = 3812;
    public static final int TBM_EXNTM_ADD_ENTITY_TIMEOUT = 3813;

    public static final int BC_TURNON = 3901;
    public static final int BC_TURNOFF = 3902;

    public static final int TBM_FSRBR_ON_RECEIVE = 4100;
    public static final int TBM_FSRBR_ON_RECEIVE_NOTIFY_LISTENERS = 4101;
    public static final int TBM_FSRBR_ON_RECEIVE_NULL_INTENT_BUNDLE = 4102;

    public static final int TBM_EA_ON_FW_RESTARTED = 4103;
    public static final int TBM_ECSPLB_ON_FW_RESRART = 4104;
    public static final int TBM_ECSPL_ON_FW_RESRART = 4105;
    public static final int TBM_ENMN_ON_FW_RESTART = 4106;
    public static final int TBM_AMMA_ON_FW_RESTART = 4107;
    public static final int TBM_CCI_ON_APP_START = 4108;
    public static final int TBM_CCI_ON_FW_RESTARTED = 4109;
    public static final int TBM_EA_RECEIVE_ESM_REBOOT = 4110;
    public static final int TBM_EA_RECEIVE_ESM_REBOOT_OK = 4111;
    public static final int TBM_EA_RECEIVE_ESM_REBOOT_ERROR = 4112;
    public static final int TBM_CCI_ON_APP_STOP = 4113;
    public static final int TBM_CCI_ON_APP_RESTART = 4114;
    public static final int TBM_SD_INFO = 4200;

    public static final int TBM_CSS_WAIT_NEW_DATA = 4300;
    public static final int TBM_CSS_WAIT_GO_TO_COLLECT = 4301;
    public static final int TBM_CSS_COLLECT_DATA = 4302;
    public static final int TBM_CSS_COLLECT_FINISHED = 4304;
    public static final int TBM_CSS_SEND_STATE_WITH_REASON = 4305;
    public static final int TBM_CSS_SEND_STATE_EMPTY_WAIT_LIST = 4306;

    public static final int TBM_CSP_CHANGE_ECALL_STATUS = 4400;

    public static final int CP_GET_MARKET_AREA_CONFIG_EXCEPTION = 4500;
    public static final int CP_GET_MARKET_AREA_CONFIG_FAIL = 4501;
    public static final int CP_GET_VEHICLE_MODEL_CONFIG_EXCEPTION = 4502;
    public static final int CP_GET_VEHICLE_MODEL_CONFIG_FAIL = 4503;
    public static final int CP_GET_ECALL_BUTTON_VARIANT_EXCEPTION = 4504;
    public static final int CP_GET_ECALL_BUTTON_VARIANT_FAIL = 4505;

    public static final int PHN_ICON_ECALL_START = 4600;
    public static final int PHN_ICON_ACALL_START = 4601;
    public static final int PHN_ICON_ECALL_IGNORE_STATE = 4602;
    public static final int PHN_ICON_ACALL_IGNORE_STATE = 4603;
    public static final int PHN_ICON_INVALID_CALL = 4604;
    public static final int PHN_ICON_NO_CALL = 4605;
    public static final int PHN_ICON_RESET_FAILED = 4606;
    public static final int PHN_ICON_NULL_SUPPORTERS = 4607;

    public static final int WF_SSID_CTRL_GET_SSID_ALREADY_NOTIFIED = 4700;
    public static final int WF_SSID_CTRL_GET_SSID_UNKNOWN = 4701;
    public static final int WF_SSID_CTRL_GET_SSID_LOCK_FAILED = 4702;
    public static final int WF_SSID_CTRL_GET_SSID_SEND_CMD = 4703;
    public static final int WF_SSID_CTRL_GET_SSID_TIMEOUT = 4704;
    public static final int WF_SSID_CTRL_GET_SSID_NOTIFICATION = 4705;
    public static final int WF_SSID_CTRL_GET_SSID_REQUEST_INTERRUPTED = 4706;

    public static final int WF_ERROR_REASON_TIMEOUT = 4800;
    public static final int WF_ERROR_REASON_UNEXPECTED_FRAME = 4801;
    public static final int WF_ERROR_REASON_UNKNOWN = 4802;
    public static final int WF_ERROR_INVALID_CMD = 4803;

    public static final int ATL_HI_WF_DEV_INVALID_CMD = 4900;
    public static final int ATL_HI_WF_DEV_TOO_MANY_DEVICES = 4901;
    public static final int WF_DEV_LIST_PROC_NOTIFICATION = 4902;
    public static final int ISM_INTERACTION_APP_START = 4903;
    public static final int EASP_EMERGENCY_AUDIO_STATUS = 4904;

    public static final int TNBP_CONNECTIVITY_IS_NULL = 4950;
    public static final int TNBP_BIND_SUCCESS = 4951;
    public static final int TNBP_BIND_FAILED = 4952;
    public static final int TNBP_NETWORK_NOT_FOUND = 4953;
    public static final int TNBP_UNBIND = 4954;

    public static final int TBMS_ON_CREATE = 5000;
    public static final int PNET_IVA_STS_VALIDATION_ERROR = 5001;
    public static final int PNET_AUDIO_REQUEST_VALIDATION_ERROR = 5002;
    public static final int PNET_WIFI_STATE_VALIDATION_ERROR = 5003;
    public static final int PNET_SIGNAL_STRENGTH_VALIDATION_ERROR = 5004;
    public static final int PNET_LTE_STATUS_VALIDATION_ERROR = 5005;

    public static final int PNET_CALL_REQUEST_NOT_SUPPORTED = 5100;
    public static final int PNET_CALL_STS_RECEIVER_UNEXPECTED_CMD = 5101;
    public static final int PNET_CALL_STATE_IGNORED = 5102;

    public static final int FSS_CONN_SERVICE_CONNECTED_SUCCESS = 5200;
    public static final int FSS_CONN_SERVICE_CONNECTED_NULL_BINDER = 5201;
    public static final int FSS_CONN_SERVICE_DISCONNECTED = 5202;
    public static final int FSS_CONN_TRY_BIND_SERVICE_NOT_FOUND = 5203;
    public static final int FSS_ADAPTER_GET_MARKET_AREA_EXCEPTION = 5204;
    public static final int FSS_ADAPTER_GET_MARKET_AREA_BINDER_IS_NULL = 5205;
    public static final int FSS_ADAPTER_GET_MARKET_AREA_VALUE_RECEIVED = 5206;
    public static final int FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_EXCEPTION = 5207;
    public static final int FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_BINDER_IS_NULL = 5208;
    public static final int FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_RECEIVED = 5209;

    public static final int PALS_SERVICE_CONNECTED = 6000;
    public static final int PALS_SERVICE_CONNECTED_REMOTE_EXCEPTION = 6001;
    public static final int PALS_NULL_BINDER = 6002;
    public static final int PALS_SERVICE_DISCONNECTED = 6003;
    public static final int PALS_SERVICE_DISCONNECTED_REMOTE_EXCEPTION = 6004;
    public static final int PALS_SERVICE_NOT_FOUND = 6005;
    public static final int PALS_LISTENER_CLEAR_DATA_EVENT_RECEIVED = 6006;

    public static final int SCSS_SUBSCRIBE_NULL_CB = 6100;
    public static final int SCSS_UNSUBSCRIBE_NULL_CB = 6101;
    public static final int SCSS_NOTIFY_REMOTE_EXCEPTION = 6102;

    public static final int HFP_CALL_STATE_CHANGED = 6200;
    public static final int TBMS_TELEPHONY_MGR_IS_NULL = 6201;

    public static final int ICON_SWITCH_RESET_ICON_MENU_BAR_NULL = 7000;
    public static final int ICON_SWITCH_RESET_ICON_APP_DRAWER_NULL = 7001;
    public static final int ICON_SWITCH_SET_ICON_MENU_BAR_NULL = 7002;
    public static final int ICON_SWITCH_SET_ICON_APP_DRAWER_NULL = 7003;
    public static final int ICON_SWITCH_MENU_BAR_ON_READY = 7004;
    public static final int ICON_SWITCH_APP_DRAWER_ON_READY = 7005;

    static final Map<Integer, String> MESSAGES = new HashMap<>();

    public static void logException(int logId, Exception e) {
        MLog.w(TBM_FUNCTION_ID, logId, e.getMessage() != null ? e.getMessage() : e.toString());
    }

    static {
        MESSAGES.put(TBMSA_MAKE_E_CALL, "TBM. TbmServiceAdapter. Make E-Call called from: %s");
        MESSAGES.put(TBMSA_CANCEL_E_CALL, "TBM. TbmServiceAdapter. Cancel E-Call called from: %s");
        MESSAGES.put(TBMSA_TERMINATE_E_CALL, "TBM. TbmServiceAdapter. Terminate E-Call called from: %s");
        MESSAGES.put(TBMSA_MAKE_A_CALL, "TBM. TbmServiceAdapter. Make Assist Call called from: %s");
        MESSAGES.put(TBMSA_START_A_CALL, "TBM. TbmServiceAdapter. Start Assist Call called from: %s");
        MESSAGES.put(TBMSA_CANCEL_A_CALL, "TBM. TbmServiceAdapter. Cancel Assist Call called from: %s");
        MESSAGES.put(TBMSA_TERMINATE_A_CALL, "TBM. TbmServiceAdapter. Terminate Assist Call called from: %s");
        MESSAGES.put(TBMSA_MAKE_IVA_CALL, "TBM. TbmServiceAdapter. Make IVA Call called from: %s");
        MESSAGES.put(TBMSA_START_IVA_CALL, "TBM. TbmServiceAdapter. Start IVA Call called from: %s");
        MESSAGES.put(TBMSA_CANCEL_IVA_CALL, "TBM. TbmServiceAdapter. Cancel IVA Call called from: %s");
        MESSAGES.put(TBMSA_TERMINATE_IVA_CALL, "TBM. TbmServiceAdapter. Terminate IVA Call called from: %s");
        MESSAGES.put(TBMSA_REG_SUBSCR_CHANGE, "TBM. TbmServiceAdapter. "
                + "Register subscription status listener called from: %s");
        MESSAGES.put(TBMSA_REG_CALL_CHANGE, "TBM. TbmServiceAdapter. "
                + "Register call status listener called from: %s");
        MESSAGES.put(TBMSA_UNREG_SUBSCR_CHANGE, "TBM. TbmServiceAdapter. "
                + "Unregister subscription status listener called from: %s");
        MESSAGES.put(TBMSA_UNREG_CALL_CHANGE, "TBM. TbmServiceAdapter. "
                + "Unregister call status listener called from: %s");
        MESSAGES.put(TBMSA_REG_SIG_CHANGE, "TBM. TbmServiceAdapter. "
                + "Register signal status listener called from: %s");
        MESSAGES.put(TBMSA_UNREG_SIG_CHANGE, "TBM. TbmServiceAdapter. "
                + "Unregister signal status listener called from: %s");
        MESSAGES.put(TBMSA_REG_ERROR_CHANGE, "TBM. TbmServiceAdapter. " +
                "Register error change listener called from: %s");
        MESSAGES.put(TBMSA_UNREG_ERROR_CHANGE, "TBM. TbmServiceAdapter. " +
                "Unregister error change listener called from: %s");
        MESSAGES.put(TBMSA_REG_WIFI_CHANGE, "TBM. TbmServiceAdapter. "
                + "Register WiFi state listener called from: %s");
        MESSAGES.put(TBMSA_UNREG_WIFI_CHANGE, "TBM. TbmServiceAdapter. "
                + "Unregister WiFi state listener called from: %s");
        MESSAGES.put(TBMSA_REG_DEVICE_LST_CHANGE, "TBM. TbmServiceAdapter. "
                + "Register device list change listener called from: %s");
        MESSAGES.put(TBMSA_UNREG_DEVICE_LST_CHANGE, "TBM. TbmServiceAdapter. "
                + "Unregister device list change listener called from: %s");

        MESSAGES.put(TBMSA_GET_CALL_STATE, "TBM. TbmServiceAdapter. "
                + "Get call state called from: %s");
        MESSAGES.put(TBMSA_GET_CALL_TYPE, "TBM. TbmServiceAdapter. "
                + "Get call type called from: %s");
        MESSAGES.put(TBMSA_GET_LTE_STATUS, "TBM. TbmServiceAdapter. "
                + "Get LTE status called from: %s");
        MESSAGES.put(TBMSA_GET_SIGNAL_STATUS, "TBM. TbmServiceAdapter. "
                + "Get signal status called from: %s");
        MESSAGES.put(TBMSA_GET_PROVISION_STATUS, "TBM. TbmServiceAdapter. "
                + "Get call provisioning status called from: %s");

        MESSAGES.put(TBMSA_GET_WIFI_SSID, "TBM. TbmServiceAdapter. "
                + "Get WiFi SSID called from: %s");
        MESSAGES.put(TBMSA_SET_WIFI_SSID, "TBM. TbmServiceAdapter. "
                + "Set WiFi SSID called from: %s");
        MESSAGES.put(TBMSA_GET_WIFI_PASSWRD, "TBM. TbmServiceAdapter. "
                + "Get WiFi password called from: %s");
        MESSAGES.put(TBMSA_SET_WIFI_PASSWRD, "TBM. TbmServiceAdapter. "
                + "Set WiFi password called from: %s");
        MESSAGES.put(TBMSA_GET_WIFI_DEVICES, "TBM. TbmServiceAdapter. "
                + "Get WiFi connected devices called from: %s");
        MESSAGES.put(TBMSA_GET_WIFI_STATUS, "TBM. TbmServiceAdapter. "
                + "Get WiFi status called from: %s");
        MESSAGES.put(TBMSA_SET_WIFI_ONOFF, "TBM. TbmServiceAdapter. "
                + "Set WiFi On/Off called from: %s");
        MESSAGES.put(TBMSA_GET_WIFI_FAIL_STS, "TBM. TbmServiceAdapter. "
                + "Get WI-FI fail status called from: %s");
        MESSAGES.put(TBMSA_GET_GPS_FAIL_STS, "TBM. TbmServiceAdapter. "
                + "Get GPS fail status called from: %s");
        MESSAGES.put(TBMSA_GET_ECALL_FAIL_STS, "TBM. TbmServiceAdapter. "
                + "Get Emergency call fail status called from: %s");
        MESSAGES.put(TBMSA_GET_SYSTEM_FAIL_STS, "TBM. TbmServiceAdapter. "
                + "Get System fail status called from: %s");
        MESSAGES.put(TBMSA_GET_BUB_FAIL_STS, "TBM. TbmServiceAdapter. "
                + "Get BUB fail status called from: %s");
        MESSAGES.put(TBMSA_GET_SOS_CALL_TYPE, "TBM. TbmServiceAdapter. "
                + "Get SOS Call Type called from: %s");
        MESSAGES.put(TBMSA_GET_SOS_CALL_STATUS, "TBM. TbmServiceAdapter. "
                + "Get SOS Call Status called from: %s");
        MESSAGES.put(TBMSA_REG_SOS_CALL_CHANGE, "TBM. TbmServiceAdapter. "
                + "Register SOS Call State change called from: %s");
        MESSAGES.put(TBMSA_UNREG_SOS_CALL_CHANGE, "TBM. TbmServiceAdapter. "
                + "Unregister SOS Call State change called from: %s");

        MESSAGES.put(CP_GET_ARCH_CONFIG_EXCEPTION, "TBM. ConfigProvider. "
                + "VehicleConfigException while reading architecture type: %s");
        MESSAGES.put(CP_ARCH_CONFIG_FAIL, "TBM. ConfigProvider. "
                + "The value of architecture type is invalid: %d");
        MESSAGES.put(CP_GET_TBM_CONFIG_EXCEPTION, "TBM. ConfigProvider. "
                + "VehicleConfigException while reading TBM_Present: %s");
        MESSAGES.put(CP_TBM_CONFIG_FAIL, "TBM. ConfigProvider. "
                + "The value for 'TBM_Present' is invalid: %d");
        MESSAGES.put(CP_ACALL_BUTTON_CONFIG_EXCEPTION, "TBM. ConfigProvider. "
                + "VehicleConfigException while reading Assist_Call_Button_Config: %s");
        MESSAGES.put(CP_ACALL_BUTTON_CONFIG_FAIL, "TBM. ConfigProvider. "
                + "The value for 'Assist_Call_Button_Config' is invalid: %d");
        MESSAGES.put(CP_GET_USB_CONFIG_EXEPTION, "TBM. ConfigProvider. "
                + "VehicleConfigException while reading USB_connection_present: %s");

        MESSAGES.put(ENMN_SET_ENTITY_AVAILABLE_REMOTE_EXCEPTION, "TBM. ExtNetworkManagerNotificator. "
                + "Exception while trying to [un]set Entity available: %s");
        MESSAGES.put(ENMN_ADD_ENTITY_REMOTE_EXCEPTION, "TBM. ExtNetworkManagerNotificator. "
                + "Exception while trying to add top Entity: %s");
        MESSAGES.put(TBMS_CONN_TO_ISM, "TBM. TbmService. "
                + "Connected to ISM");
        MESSAGES.put(TBMS_ISM_DISCONNECT, "TBM. TbmService. "
                + "Disconnected from ISM");
        MESSAGES.put(TBMS_ISM_BINDER_NULL, "TBM. TbmService. "
                + "ISM binder is null");
        MESSAGES.put(TBMS_ISM_BIND_FAIL, "TBM. TbmService. "
                + "Failed to bind to ISM");
        MESSAGES.put(TBMS_ISM_BIND_SUCCESS, "TBM. TbmService. "
                + "Successfully bound to ISM");
        MESSAGES.put(TBMS_ISM_NOT_STARTED, "TBM. TbmService. "
                + "ISM not started! Binding is forbidden!");
        MESSAGES.put(TBMS_EXCEPT_IN_VPS_MANAGER, "TBM. TbmService. "
                + "Exception while trying to check if ISM is started: %s");
        MESSAGES.put(TBMS_CONN_TO_ESM, "TBM. TbmService. Connected to ESM: %s");
        MESSAGES.put(TBMS_ESM_DISCONNECT, "TBM. TbmService. Disconnected from ESM");
        MESSAGES.put(TBMS_ESM_BINDER_NULL, "TBM. TbmService. ESM binder is null");
        MESSAGES.put(TBMS_ESM_BINDING_ERROR, "TBM. TbmService. Couldn't bind to ESM!");
        MESSAGES.put(TBMS_ESM_BINDING_WAITING, "TBM. TbmService. Waiting for ESM to bind: %s");
        MESSAGES.put(TBMS_IPC_BINDING_DIED, "TBM. TbmService. "
                + "Binding to IpcManagerService has died.");
        MESSAGES.put(TBMS_ISM_BINDING_DIED, "TBM. TbmService. Binding to ISM has died.");
        MESSAGES.put(TBMS_EXCEPT_IN_VPS_NOTIFICATION, "TBM. TbmService. "
                + "Exception while trying to get NotifiedEvent from VpsManger: %s");
        MESSAGES.put(TBMS_CONN_TO_IPC, "TBM. TbmService. "
                + "Connected to IpcManagerService");
        MESSAGES.put(TBMS_IPC_DISCONNECT, "TBM. TbmService. "
                + "Disconnected from IpcManagerService");
        MESSAGES.put(TBMS_IPC_BINDER_NULL, "TBM. TbmService. "
                + "IpcManagerService binder is null");
        MESSAGES.put(TBMS_IPC_BIND_FAIL, "TBM. TbmService. "
                + "Failed to bind to IpcManagerService");
        MESSAGES.put(TBMS_IPC_BIND_SUCCESS, "TBM. TbmService. "
                + "Successfully bound to IpcManagerService");
        MESSAGES.put(TBMS_IPC_NOT_STARTED, "TBM. TbmService. "
                + "IpcManagerService not started! Binding is forbidden!");
        MESSAGES.put(TBMS_EXCEPT_IN_VPS_MANAGER_IPC, "TBM. TbmService. "
                + "Exception while trying to check if IpcManagerService is started: %s");
        MESSAGES.put(TBMS_TBM_NETWORK_NOT_FOUND, "TBM. TbmService. "
                + "TBM network not found!");
        MESSAGES.put(TBMS_DEFAULT_ADAPTER, "TBM. TbmService. "
                + "Warning: PROXI data contains unsupported values. "
                + "Default adapter is used: TBM related features are disabled.");
        MESSAGES.put(TBMS_UNSUPPORTED_VEHICLE_MODEL, "TBM. TbmService. "
                + "Detected unsupported vehicle model: %s");
        MESSAGES.put(TBMS_UNSUPPORTED_CAN_ARCHITECTURE, "TBM. TbmService. "
                + "Detected unsupported CAN architecture: %d");
        MESSAGES.put(TBMS_FAILED_TO_BIND_ISM, "TBM. TbmService. "
                + "Failed to bind ISM!");
        MESSAGES.put(TBMS_FAILED_TO_BIND_IPC, "TBM. TbmService. "
                + "Failed to bind IpcManagerService!");

        MESSAGES.put(CSSC_CALL_STATUS_CHANGED_DURING_RVC, "TBM. CallStateSubscriptionControl. "
                + "Rear Camera is active. The following status is not notified to subscribers: %s");
        MESSAGES.put(PSC_PROVISIONING_CHANGED_DURING_RVC, "TBM. ProvisioningSubscriptionControl. "
                + "Rear Camera is active. The following status is not notified to subscribers: %s");
        MESSAGES.put(CSP_CONTAINS_THIS_LISTENER, "TBM. CallStateProcessor. "
                + "already contains this listener");
        MESSAGES.put(AMCSR_INVALID_COMMAND, "TBM. AtlMiCallStateReceiver. "
                + "already contains this listener");
        MESSAGES.put(AHCSR_INVALID_COMMAND, "TBM. AtlHiCallStateReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(SSP_CONTAINS_THIS_LISTENER, "TBM. SignalStrengthProcessor. "
                + "already contains this listener");
        MESSAGES.put(AMSS_INVALID_COMMAND, "TBM. AtlMiSignalStrengthReceiver. "
                + "already contains this listener");
        MESSAGES.put(AHSS_INVALID_COMMAND, "TBM. AtlHiSignalStrengthReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(PP_CONTAINS_THIS_LISTENER, "TBM. ProvisioningProcessor. "
                + "already contains this listener");
        MESSAGES.put(AMP_INVALID_COMMAND, "TBM. AtlMiProvisioningReceiver. "
                + "already contains this listener");
        MESSAGES.put(AHP_INVALID_COMMAND, "TBM. AtlHiProvisioningReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(SFP_STATUS_CHANGED, "TBM. SosFailProcessor. "
                + "SOS fail status: %s");
        MESSAGES.put(SFP_CONTAINS_THIS_LISTENER, "TBM. SosFailProcessor. "
                + "already contains this listener");
        MESSAGES.put(AMSFR_INVALID_COMMAND, "TBM. AtlMiSosFailReceiver. "
                + "already contains this listener");
        MESSAGES.put(AHSFR_INVALID_COMMAND, "TBM. AtlHiSosFailReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(AHARR_INVALID_COMMAND, "TBM. AtlHiAudioRequestReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(AMARR_INVALID_COMMAND, "TBM. AtlMiAudioRequestReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(ARR_CONTAINS_THIS_LISTENER, "TBM. AudioRequestReceiver. "
                + "already contains this listener");
        MESSAGES.put(MEL_MIC_EVENT, "TBM. MicEventListener. "
                + "Received following event from microphone: %s");
        MESSAGES.put(IAL_ACTION_NOTIFICATION, "TBM. InformationActionListener. "
                + "Received following event from AudioModeManager: %s");
        MESSAGES.put(AMISR_INVALID_COMMAND, "TBM. AtlMiIvaStatusReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(AHISR_INVALID_COMMAND, "TBM. AtlHiIvaStatusReceiver. "
                + "invalid CpuCommand received.");
        MESSAGES.put(AMISR_IGNORED_COMMAND, "TBM. AtlMiIvaStatusReceiver. "
                + "IVA status received: IVA_REVERSER, ignoring");
        MESSAGES.put(ARP_NEW_AUDIO_REQUEST, "TBM. AudioRequestProcessor. "
                + "Audio request status changed to: %s");
        MESSAGES.put(ARP_SUBSCRIBE_LISTENER, "TBM. AudioRequestProcessor. "
                + "Subscribe new Audio Request listener: %s");
        MESSAGES.put(ISMA_SUBSCRIBE_REAR_CAMERA_EXCEPTION, "TBM. IsmAdapter" +
                " caught remote exception while trying to subscribe Rear Camera status");
        MESSAGES.put(ISMA_UNSUBSCRIBE_REAR_CAMERA_EXCEPTION, "TBM. IsmAdapter" +
                " caught remote exception while trying to unsubscribe from Rear Camera status");
        MESSAGES.put(ISMA_SUBSCRIBE_EXCEPTION, "TBM. IsmAdapter" +
                " caught remote exception in subscribe system state");
        MESSAGES.put(ISMA_UNSUBSCRIBE_EXCEPTION, "TBM. IsmAdapter" +
                " caught remote exception in unsubscribe system state");
        MESSAGES.put(ISMA_ACALL_EXCEPTION, "TBM. IsmAdapter" +
                " caught remote exception trying to notify ACall update");
        MESSAGES.put(ISMA_ECALL_EXCEPTION, "TBM. IsmAdapter" +
                " caught remote exception trying to notify ECall update");
        MESSAGES.put(ISMN_ACALL_NOTIFICATION, "TBM. IsmNotificator:" +
                " notifying ISM with following A-Call state: %s");
        MESSAGES.put(ISMN_ECALL_NOTIFICATION, "TBM. IsmNotificator:" +
                " notifying ISM with following E-Call state: %s");
        MESSAGES.put(ISMA_EERRORCALL_EXCEPTION, "TBM. IsmAdapter: " +
                "Caught exception during eCallErrorStatusChanged: %s");
        MESSAGES.put(ISMA_GET_ECALL_ERROR_EXCEPTION, "TBM. IsmAdapter: " +
                "Caught exception during getECallErrorStatus: %s");
        MESSAGES.put(ISMA_FAILED_TO_SET_ERROR_STATUS, "TBM. IsmAdapter: " +
                "TBMS failed to switch backlight %s. Retrying...");
        MESSAGES.put(ISMA_EERRORCALL_SLEEP_EXCEPTION, "TBM. IsmAdapter: " +
                "Caught exception during Thread.sleep(): %s");
        MESSAGES.put(ISMA_EERRORCALL_SUCCESS, "TBM. IsmAdapter: " +
                "Successfully switched backlight to %s");
        MESSAGES.put(RCSP_REAR_CAMERA_STATE_CHANGED, "TBM. RearCameraStatusProcessor:" +
                " Rear Camera display state changed to: %s");
        MESSAGES.put(SYSSP_SYSTEM_STATE_CHANGED, "TBM. SystemStateProcessor:" +
                " System state changed to: %s");
        MESSAGES.put(TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_REQUEST,
                "TBM. CallRequestSender: Invoke sendCallRequest with null ECallType");
        MESSAGES.put(TBMCRS_SENDCALLREQUEST_WITH_NULL_CALL_STATUS,
                "TBM. CallRequestSender: Invoke sendCallRequest with null ECallStatus");
        MESSAGES.put(TBMCRS_SENDCALLREQUEST, "TBM.CallRequestSender: %s");
        MESSAGES.put(TBMTNRS_SENDTBMNOTIFICATIONREQUEST,
                "TBM. TbmNotificationRequestSender: Invoke sendTbmNotificationRequest");

        MESSAGES.put(IPCMA_NOTIFY_IPCMANAGER,
                "TBM. IpcManagerAdapter. Notify Ipc Manager: %s");
        MESSAGES.put(IPCMA_SET_IPC_MANAGER,
                "TBM. IpcManagerAdapter. Set IPC Manager Service Manager");
        MESSAGES.put(CALL_ACTION_SET_SUCCESS,
                "TBM. IpcManagerAdapter. Successfully set CallAction to %d");
        MESSAGES.put(CALL_REQUEST_SET_SUCCESS,
                "TBM. IpcManagerAdapter. Successfully set CallRequest to %d");
        MESSAGES.put(CALL_REQUEST_SET_EXCEPTION, "TBM. IpcManagerAdapter. "
                + "Exception while notifying CallRequest to Ipc Manager: %s");
        MESSAGES.put(AHECM_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiECallMaker. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHECC_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiECallCanceller. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHECS_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiECallStarter. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHECT_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiECallTerminator. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHACM_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiAssistCallMaker. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHACC_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiAssistCallCanceller. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHACS_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiAssistCallStarter. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHACT_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiAssistCallTerminator. Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHCF_NOTIFY_CALL_STATUS_FAIL,
                "TBM. AtlHiCallFinalizer. Exception while notifying call status to Ipc Manager: %s");

        MESSAGES.put(TBMAMCCF_CREATE_COMMAND,
                "TBM. AtlMiCallCommandFactory: %s");
        MESSAGES.put(CCI_SEND_COMMAND,
                "TBM. CpuComAdapter: Send CpuCommand ---> : %s");
        MESSAGES.put(CCI_REGISTER_CALLBACKS,
                "TBM. CpuComAdapter: Register callbacks (CpuCommands): %s");
        MESSAGES.put(CCI_UNREGISTER_CALLBACKS,
                "TBM. CpuComAdapter: Unregister callbacks (CpuCommands): %s");
        MESSAGES.put(CCI_NULL_CMD,
                "TBM. CpuCommandHandler: CpuCommand is NULL");
        MESSAGES.put(CCI_RECEIVE_CMD,
                "TBM. CpuCommandHandler: Receive CpuCommand <--: %s");
        MESSAGES.put(CCI_WRONG_CPUCOMMAND,
                "TBM. CpuCommandHandler: Wrong CpuCommand: %s");
        MESSAGES.put(CCI_REGISTER_ERROR_CALLBACK,
                "TBM. CpuComAdapter: Register CpuCom Error callback");
        MESSAGES.put(CCI_UNREGISTER_ERROR_CALLBACK,
                "TBM. CpuComAdapter: Unregister CpuCom Error callback");
        MESSAGES.put(AHDTR_INVALID_COMMAND, "TBM. AtlHiDataTxReceiver. Invalid CpuCommand.");
        MESSAGES.put(AMDTR_INVALID_COMMAND, "TBM. AtlMiDataTxReceiver. Invalid CpuCommand.");
        MESSAGES.put(DTP_CONTAINS_THIS_LISTENER, "TBM. DataTxProcessor. already contains this " +
                "listener");
        MESSAGES.put(TBMCV_COMMAND_NULL,
                "TBM. CommandValidator: Invoke validate with null CpuCmd");
        MESSAGES.put(TBMCV_COMMAND_NOT_ALLOWED,
                "TBM. CommandValidator: Command - %x %x is not allowed.");
        MESSAGES.put(TBMCV_COMMAND_DATA_NULL,
                "TBM. CommandValidator: Invoke validate with null CpuCmd.data, " +
                        "Command: %x %x.");
        MESSAGES.put(TBMCV_COMMAND_DATA_SIZE_INVALID,
                "TBM. CommandValidator: Invoke validate with invalid CpuCmd.data size" +
                        "Expected: %d, Actual: %d. Command: %x %x");
        MESSAGES.put(TBMAVC_BUILD_FOR_ARCHITECTURE,
                "TBM. AtlValidatorConstants: Build for architecture: %s");
        MESSAGES.put(CONCIERGE_PROCESSOR_EXISTING_LISTENER,
                "TBM. ConciergeProcessor: Attempt to add already existing listener");
        MESSAGES.put(AMCP_INVALID_COMMAND,
                "TBM. AtlMiConciergeReceiver: Invalid CpuCommand received");
        MESSAGES.put(AHCP_INVALID_COMMAND,
                "TBM. AtlHiConciergeReceiver: Invalid CpuCommand received");
        MESSAGES.put(AHNCR_INVALID_COMMAND, "TBM. AtlHiNetConnectionReceiver. Invalid CpuCommand.");
        MESSAGES.put(AMNCR_INVALID_COMMAND, "TBM. AtlMiNetConnectionReceiver. Invalid CpuCommand.");
        MESSAGES.put(NCP_CONTAINS_THIS_LISTENER, "TBM. NetConnectionProcessor. Already contains " +
                "this listener");
        MESSAGES.put(AHSYSFR_INVALID_COMMAND, "TBM. AtlHiSystemFailReceiver. Invalid CpuCommand.");
        MESSAGES.put(AMSYSFR_INVALID_COMMAND, "TBM. AtlMiSystemFailReceiver. Invalid CpuCommand.");
        MESSAGES.put(SYSFP_CONTAINS_THIS_LISTENER, "TBM. SystemFailProcessor. Already contains " +
                "this listener");
        MESSAGES.put(TBMWFP_ON_WIFI_FAIL_STATUS_CHANGE,
                "TBM. WiFiFailProcessor: WiFi fail status change %s");
        MESSAGES.put(TBMWFP_ADD_LISTENER,
                "TBM. WiFiFailProcessor: Add new listener: %s");
        MESSAGES.put(TBMWFP_ADD_LISTENER_ERROR,
                "TBM. WiFiFailProcessor: Can't add new listener. This listener already exist: %s");

        MESSAGES.put(TBMGP_ON_GPS_FAIL_STATUS_CHANGE,
                "TBM. GpsFailProcessor: Gps fail status change %s");
        MESSAGES.put(TBMGP_ADD_LISTENER,
                "TBM. GpsFailProcessor: Add new listener: %s");
        MESSAGES.put(TBMGP_ADD_LISTENER_ERROR,
                "TBM. GpsFailProcessor: Can't add new listener. This listener already exist: %s");
        MESSAGES.put(TBMBP_ON_BUB_FAIL_STATUS_CHANGE,
                "TBM. BubFailProcessor: Bub fail status change %s");
        MESSAGES.put(TBMBP_ADD_LISTENER,
                "TBM. BubFailProcessor: Add new listener: %s");
        MESSAGES.put(TBMBP_ADD_LISTENER_ERROR,
                "TBM. BubFailProcessor: Can't add new listener. This listener already exist: %s");
        MESSAGES.put(TBMLSP_ON_LTE_STATUS_CHANGE,
                "TBM. LteStatusProcessor: LTE status change %s");
        MESSAGES.put(TBMLSP_ADD_LISTENER,
                "TBM. LteStatusProcessor: Add new listener: %s");
        MESSAGES.put(TBMLSP_ADD_LISTENER_ERROR,
                "TBM. LteStatusProcessor: Can't add new listener. This listener already exist: %s");
        MESSAGES.put(AHSCR_INVALID_COMMAND,
                "TBM. AtlHiSosCallTypeReceiver: Invalid command");
        MESSAGES.put(AMSCR_INVALID_COMMAND,
                "TBM. AtlMiSosCallTypeReceiver: Invalid command");
        MESSAGES.put(SCTP_CONTAINS_THIS_LISTENER,
                "TBM. SosCallTypeProcessor: already contains this listener");
        MESSAGES.put(WIFI_STS_CONTAINS_THIS_LISTENER, "TBM. WiFiStatusProcessor. "
                + "already contains this listener");
        MESSAGES.put(AHWF_STS_INVALID_COMMAND, "TBM. AltHiWiFiStatusReceiver. "
                + "invalid CpuCommand received");
        MESSAGES.put(AMWF_STS_INVALID_COMMAND, "TBM. AltMiWiFiStatusReceiver. "
                + "invalid CpuCommand received");

        MESSAGES.put(ACH_ILLEGAL_CALL_REQUEST, "TBM. AssistCallHandler. "
                + "Illegal call type request: %s");
        MESSAGES.put(ACH_START_CALL_ERROR, "TBM. AssistCallHandler. "
                + "Failed to start Assist Call. Wrong system state or TBM is not present.");
        MESSAGES.put(ACH_CANCEL_CALL_ERROR, "TBM. AssistCallHandler. "
                + "Failed to cancel Assist Call. Wrong system state or TBM is not present.");
        MESSAGES.put(ACH_TERM_CALL_ERROR, "TBM. AssistCallHandler. "
                + "Failed to terminate Assist Call. Not possible in current CallStatus");

        MESSAGES.put(ECH_CANCEL_CALL_ERROR, "TBM. ECallHandler. "
                + "Failed to cancel E-Call. TBM is not present.");
        MESSAGES.put(ECH_TERM_CALL_ERROR, "TBM. ECallHandler. "
                + "Failed to terminate E-Call. Not possible in current CallStatus");

        MESSAGES.put(IVACH_TERM_CALL_ERROR, "TBM. IVACallHandler. "
                + "Failed to terminate IVA Call. Not possible in current CallStatus");

        MESSAGES.put(CSS_SUBSCRIBE_LISTENER_NULL, "TBM. CallStateSubscription. "
                + "subscribe listener is null.");
        MESSAGES.put(CSS_UNSUBSCRIBE_LISTENER_NULL, "TBM. CallStateSubscription. "
                + "unsubscribe listener is null.");
        MESSAGES.put(CSS_NOTIFY_SUBSCRIBERS, "TBM. CallStateSubscription. "
                + "notifying subscribers on: %s");
        MESSAGES.put(CSS_ERROR_NOTIFYING_SUBSCRIBER, "TBM. CallStateSubscription. "
                + "Error notifying subscriber %s");
        MESSAGES.put(VPSADAPTER_START_RECEIVED, "TBM. VpsAdapter: APP_START received from VPS.");
        MESSAGES.put(VPSADAPTER_RESTART_RECEIVED, "TBM. VpsAdapter: "
                + "APP_RESTART received from VPS.");
        MESSAGES.put(VPSADAPTER_STOP_RECEIVED, "TBM. VpsAdapter: APP_STOP received from VPS.");
        MESSAGES.put(VPSADAPTER_RESUME_RECEIVED, "TBM. VpsAdapter: APP_RESUME received from VPS.");
        MESSAGES.put(VPSADAPTER_VPS_SUBSCR, "TBM. VpsAdapter: Subscribing to VPS...");
        MESSAGES.put(VPSADAPTER_VPS_SUBSCR_SUCCESS, "TBM. VpsAdapter: Subscription success.");
        MESSAGES.put(VPSADAPTER_VPS_SUBSCR_FAIL, "TBM. VpsAdapter: Subscription fail: %s");
        MESSAGES.put(VPS_NOTIFY_START_COMPLETE, "TBM. VpsAdapter. Notify start complete "
                + "to VPS: %s");
        MESSAGES.put(VPS_NOTIFY_START_REMOTE_EXCEPTION, "TBM. VpsAdapter. "
                + "Failed to notify start complete to VPS: Exception occurred: %s");
        MESSAGES.put(VPS_NOTIFY_STOP_PROCESSING_REMOTE_EXCEPTION, "TBM. VpsAdapter. "
                + "Failed to notify stop processing to VPS: Exception occurred: %s");
        MESSAGES.put(VPS_NOTIFY_RESTART_REMOTE_EXCEPTION, "TBM. VpsAdapter. "
                + "Failed to notify restart complete to VPS: Exception occurred: %s");
        MESSAGES.put(VPS_NOTIFY_RESUME_REMOTE_EXCEPTION, "TBM. VpsAdapter. "
                + "Failed to notify resume complete to VPS: Exception occurred: %s");

        MESSAGES.put(ESS_SUBSCRIBE_LISTENER_NULL, "TBM. ErrorStatusSubscription. "
                + "subscribe listener is null.");
        MESSAGES.put(ESS_UNSUBSCRIBE_LISTENER_NULL, "TBM. ErrorStatusSubscription. "
                + "unsubscribe listener is null.");
        MESSAGES.put(ESS_NOTIFY_SUBSCRIBERS, "TBM. ErrorStatusSubscription. "
                + "Notifying subscribers on %s");
        MESSAGES.put(ESS_ERROR_NOTIFYING_SUBSCRIBER, "TBM. ErrorStatusSubscription. "
                + "Error notifying subscriber on %s");
        MESSAGES.put(SSS_SUBSCRIBE_LISTENER_NULL, "TBM. SignalStatusSubsctiption. "
                + "Subscribe listener is null.");
        MESSAGES.put(SSS_UNSUBSCRIBE_LISTENER_NULL, "TBM. SignalStatusSubsctiption. "
                + "Unsubscribe listener is null.");
        MESSAGES.put(SSS_ON_DATA_TX_STATUS_NULL, "TBM. SignalStatusSubsctiption. "
                + "EDataTXStatus is null.");
        MESSAGES.put(SSS_ON_LTE_STATUS_NULL, "TBM. SignalStatusSubsctiption. "
                + "ELTEStatus is null.");
        MESSAGES.put(SSS_ON_NET_CONNECTION_NULL, "TBM. SignalStatusSubsctiption. "
                + "ENetConnectionStatus is null.");
        MESSAGES.put(SSS_ON_WIFI_STATUS_NULL, "TBM. SignalStatusSubsctiption. "
                + "EWifiStatus is null.");
        MESSAGES.put(SSS_ON_SIGNAL_STRENGTH_NULL, "TBM. SignalStatusSubsctiption. "
                + "ESignalStrength is null.");
        MESSAGES.put(SSS_NOTIFY_LISTENER, "TBM. SignalStatusSubsctiption. "
                + "Notify listener [%d] with enum %s");
        MESSAGES.put(SSS_ERROR_NOTIFYING_SUBSCRIBER, "TBM. CallStateSubscription. "
                + "Error notifying subscriber %s");
        MESSAGES.put(SSS_SUBSCRIBE_LISTENER,
                "TBM. SubscriptionStatusSubscription: Listener %s subscribed.");
        MESSAGES.put(SSS_UNSUBSCRIBE_LISTENER,
                "TBM. SubscriptionStatusSubscription: Listener %s unsubscribed.");
        MESSAGES.put(SSS_CONSIERGE_NOTIFIED,
                "TBM. SubscriptionStatusSubscription: Consierge listener %s notified.");
        MESSAGES.put(SSS_PROVISIONING_NOTIFIED,
                "TBM. SubscriptionStatusSubscription: Provisioning listener %s notified.");
        MESSAGES.put(SSS_CONSIERGE_NOTIFICATION_FAIL,
                "TBM. SubscriptionStatusSubscription: Consierge %s");
        MESSAGES.put(SSS_PROVISIONING_NOTIFICATION_FAIL,
                "TBM. SubscriptionStatusSubscription: Provisioning %s");
        MESSAGES.put(SSS_LISTENER_NULL,
                "TBM. SubscriptionStatusSubscription: pointer to listener is null.");
        MESSAGES.put(SSS_CONCIERGE_STATUS_CHANGED,
                "TBM. SubscriptionStatusSubscription: Concierge status changed. New status %s");
        MESSAGES.put(SSS_PROVISIONING_STATUS_CHANGED,
                "TBM. SubscriptionStatusSubscription: Provisioning status changed. New status %s");
        MESSAGES.put(CCSEL_ON_ERROR,
                "TBM. CpuComServiceErrorListener.onError: Errors: %d, CpuCommand: %x %x");
        MESSAGES.put(SSA_SEND_SNA, "TBM. SendSnaAction: Sending SNA call state");
        MESSAGES.put(OTT_STARTING_TIMER, "TBM. OneTimerTimer: Starting timer %d for %d %s");
        MESSAGES.put(OTT_ALREADY_STARTED,
                "TBM. OneTimerTimer: Attempt to start already started timer %d");
        MESSAGES.put(OTT_TIMER_NOT_STARTED,
                "TBM. OneTimerTimer: Attempt to cancel not started timer %d");
        MESSAGES.put(OTT_CANCELING_TIMER, "TBM. OneTimerTimer: Cancelling timer %d");
        MESSAGES.put(OTT_TIMER_EXPIRED, "TBM. OneTimerTimer: Timer %d has expired");
        MESSAGES.put(ECST_STOP_TIMER, "TBM. ECallStateTimerStopHandler: stop timer. Call status: %s");
        MESSAGES.put(CPST_START_TIMER, "TBM. CallProvisioningStatusTimerStartHandler: start timer");
        MESSAGES.put(ECSDT_START_TIMER, "TBM. ECallStateDialingTimerStartHandler: start timer");
        MESSAGES.put(ATLMWFDLR_ONCPUCMD_NOTVALID, "TBM. AtlMiWiFiDeviceListReceiver: " +
                "onCpuCommand(): Receive invalid cpu command");
        MESSAGES.put(ATLMWFDLR_ONCPUCMD_TOMUCHDEVIES, "TBM. AtlMiWiFiDeviceListReceiver: " +
                "onCpuCommand(): To much devices. Max - %d, Actual %d");
        MESSAGES.put(WFDLP_ADD_EXISTS_LISTENERS, "TBM. WiFiDeviceListProcessor: " +
                "Add listener that already exists");
        MESSAGES.put(ATLHWFDLR_ONCPUCMD, "TBM. AtlHiWiFiDeviceListReceiver: onCpuCommand(): " +
                "not implemented");
        MESSAGES.put(WFCDLS_SUBSCRIBE_WITH_NULL, "TBM. WiFiConnectedDeviceListStorage:" +
                "Receive subscription request with null pointer listener");
        MESSAGES.put(WFCDLS_UNSUBSCRIBE_WITH_NULL, "TBM. WiFiConnectedDeviceListStorage:" +
                "Receive unsubscription request with null pointer listener");
        MESSAGES.put(WFCDLS_NOTIFY_EXCEPTION, "TBM. WiFiConnectedDeviceListStorage:" +
                "Receive exception when notify listener about new status: %s");
        MESSAGES.put(WFSS_SUBSCR_LISTENER_NULL, "TBM. WiFiStateSubscription: subscribe:" +
                " listener is null");
        MESSAGES.put(WFSS_UNSUBSCR_LISTENER_NULL, "TBM. WiFiStateSubscription: unsubscribe:" +
                " listener is null");
        MESSAGES.put(WFSS_EXCEPTION, "TBM. WiFiStateSubscription. "
                + "Exception while trying to notify listener: %s");
        MESSAGES.put(WFSS_CONTROLLER_EXCEPTION, "TBM. WiFiSsidController. "
                + "Exception on waiting for setWifiSSID timeout: %s");
        MESSAGES.put(WFSS_NOTIF_PROC_LISTENER_EXISTS, "TBM. WiFiSsidNotificationProcessor: " +
                "listener exists. %s");
        MESSAGES.put(WFSS_CONTROLLER_TIME_OUT, "TBM. WiFiSsidController: Timeout on set SSID");
        MESSAGES.put(WFSS_CONTROLLER_WRONG_SSID_LENGTH, "TBM. WifiSsidController: " +
                "Wrong length of SSID: %d");

        MESSAGES.put(WFSDS_SUBSCR_LISTENER_FAIL, "TBM. WiFiStateDisabledSubscription. "
                + "WiFi feature is disabled. Subscription to WiFi status cannot be processed");
        MESSAGES.put(WFSDS_UNSUBSCR_LISTENER_FAIL, "TBM. WiFiStateDisabledSubscription. "
                + "WiFi feature is disabled. Unsubscription to WiFi status cannot be processed");
        MESSAGES.put(WFCDDI_SUBSCR_LISTENER_FAIL,
                "TBM. WiFiConnectedDeviceDisabledInfo. WiFi feature is disabled. "
                        + "Subscription to WiFi connected devices list cannot be processed");
        MESSAGES.put(WFCDDI_UNSUBSCR_LISTENER_FAIL,
                "TBM. WiFiConnectedDeviceDisabledInfo. WiFi feature is disabled. "
                        + "Unsubscription to WiFi connected devices list cannot be processed");
        MESSAGES.put(WFCDDI_GET_WIFI_CONNECTED_DEVICES_FAIL,
                "TBM. WiFiConnectedDeviceDisabledInfo. WiFi feature is disabled. "
                        + "Get WiFi connected devices list request cannot be processed");
        MESSAGES.put(WFSDH_GET_WIFI_STATUS, "TBM. WiFiStatusDisabledHandler. "
                + "WiFi feature is disabled. Get WiFi status request cannot be processed");
        MESSAGES.put(WFSDH_SET_WIFI_ON_OFF, "TBM. WiFiStatusDisabledHandler. "
                + "WiFi feature is disabled. Set WiFi On/Off request cannot be processed");
        MESSAGES.put(WFDPH_GET_PASSWORD, "TBM. WiFiDisabledPasswordHandler. "
                + "WiFi feature is disabled. Get WiFi password request cannot be processed");
        MESSAGES.put(WFDPH_SET_PASSWORD, "TBM. WiFiDisabledPasswordHandler. "
                + "WiFi feature is disabled. Set WiFi password request cannot be processed");
        MESSAGES.put(WFDSC_GET_WIFI_SSID, "TBM. WiFiDisabledSsidController. "
                + "WiFi feature is disabled. Get WiFi SSID request cannot be processed");
        MESSAGES.put(WFDSC_SET_WIFI_SSID, "TBM. WiFiDisabledSsidController. "
                + "WiFi feature is disabled. Set WiFi SSID request cannot be processed");

        MESSAGES.put(TPM_SHOW_REQUEST,
                "TBM. TbmPopupManager: Request to show popup with id: %s");
        MESSAGES.put(TPM_SHOW_INVALID_ID,
                "TBM. TbmPopupManager: Invalid internal popupID: %s");
        MESSAGES.put(TPM_SHOW_REMOTE_EXCEPTION,
                "TBM. TbmPopupManager: Catch RemoteException while PopupManager.show(): %s");
        MESSAGES.put(PC_ADD_EXISTS,
                "TBM. PopupContainer: Add external popup id that already exist. " +
                        "Data will be replaced. ID: '%d', Sequence number: '%d', backlightOff: %s");
        MESSAGES.put(PC_ADD, "TBM.PopupContainer: Add with ID: '%d', SequenceNumber: '%d', " +
                "backlightOff: %s");
        MESSAGES.put(PC_REMOVE_BY_POPUP_ID, "TBM. PopupContainer: Remove popup with id: '%d'.");
        MESSAGES.put(PC_REMOVE_FAIL, "TBM. PopupContainer: Remove popup with id: '%d', " +
                "Sequence number: '%d'. This is is invalid.");
        MESSAGES.put(ISMA_AVAL_SUBSCRIBE_EXCEPTION,
                "TBM. IsmAdapter: Exception during subscribeAvailability: %s");
        MESSAGES.put(ISMA_AVAL_UNSUBSCRIBE_EXCEPTION,
                "TBM. IsmAdapter: Exception during unsubscribeAvailability: %s");
        MESSAGES.put(PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_CANCEL_RESULT,
                "TBM. PopupContainer: Remove popup in popup manager. Result: %s");
        MESSAGES.put(PC_REMOVE_FROM_CONTAINER_POPUP_MANAGER_EXCEPTION,
                "TBM. PopupContainer: Remove popup in popup manager. Exception: %s");
        MESSAGES.put(PC_REMOVE_BY_POPUP_ID_KEY_NOT_FOUND, "TBM. PopupContainer: " +
                "Remove by popupId. Id: '%d'. Key not found.");
        MESSAGES.put(PC_REMOVE_BY_SEQUENCE_NUMBER, "TBM. PopupContainer: " +
                "Remove popup with SequenceNumber: '%d'.");
        MESSAGES.put(PC_REMOVE_BY_SEQUENCE_NUMBER_KEY_NOT_FOUND,
                "TBM. PopupContainer: Remove popup with SequenceNumber: '%d'. Key not found.");
        MESSAGES.put(TPM_RECEIVE_INTENT_WITH_SEQUENCE_NUMBER,
                "TBM. TbmPopupManager: Receive intent 'close popup' with sequence number: '%d'");
        MESSAGES.put(TPM_RECEIVE_INTENT_WITHOUT_SEQUENCE_NUMBER,
                "TBM. TbmPopupManager: Receive intent 'close popup' without sequence number. Error");
        MESSAGES.put(TPM_PNL_ON_STATE_CHANGED, "TBM. TbmPopupManager.PopupNotificationListener: " +
                "OnStateChanged. displayStatus: '%d', extInfo: '%d', receiptNumber: '%d'");
        MESSAGES.put(TPM_ADD_POPUP_TO_QUEUE, "TBM. TbmPopupManager: " +
                "Another popup is already displayed, adding popup to queue: %s");
        MESSAGES.put(TPM_SHOW_POPUP_FROM_QUEUE, "TBM. TbmPopupManager: " +
                "Requesting to show the next popup from queue.");
        MESSAGES.put(TPM_CALL_APP_PACKAGE_NOT_FOUND, "TBM. TbmPopupManager: " +
                "Can not find 2nd party App to launch. Make sure that Call Apps are installed");
        MESSAGES.put(PN_BUB_NO_FAIL, "TBM. PopupNotificator: " +
                "Received Fail_No_Present for BUB status");
        MESSAGES.put(TPM_REQUEST_PM_SHOW, "TBM. TbmPopupManager: " +
                "Executing PopupManager#show request.");
        MESSAGES.put(ISMA_EMERGENCY_AUDIO_SUBSCRIBE_EXCEPTION,
                "TBM. IsmAdapter: Exception during subscribeEmergencyAudioStatus: %s");
        MESSAGES.put(ISMA_EMERGENCY_AUDIO_UNSUBSCRIBE_EXCEPTION,
                "TBM. IsmAdapter: Exception during unsubscribeEmergencyAudioStatus: %s");
        MESSAGES.put(PN_SOS_FAIL_SCHEDULED, "TBM. PopupNotificator: " +
                "Scheduled SOS_FAIL_STS popup with 10 sec timer.");
        MESSAGES.put(PN_SOS_FAIL_CANCELLED, "TBM. PopupNotificator: " +
                "Cancelling scheduled SOS_FAIL_STS popup.");
        MESSAGES.put(TPM_BACKLIGHT_NOT_NEEDED, "TBM. TbmPopupManager: " +
                "Not STANDBY/IDLE state, no need to turn backlight ON.");
        MESSAGES.put(TPM_FNA_ALREADY_REQUESTED, "TBM. TbmPopupManager: " +
                "Feature Not Available Popup is already requested to PM.");

        MESSAGES.put(WFCS_SETWIFIONOFF, "TBM. WiFiCommandSender: Setting WiFi On/Off to %s");
        MESSAGES.put(WFCS_SETWIFIONOFF_EXCEPTION,
                "TBM. AtlHiWiFiCommandSender: got an exception from IPCManager: %s");
        MESSAGES.put(IVACH_MAKE, "TBM. IVACallHandler. IVA Call Action MAKE received.");
        MESSAGES.put(IVACH_START, "TBM. IVACallHandler. IVA Call Action START received.");
        MESSAGES.put(IVACH_CANCEL, "TBM. IVACallHandler. IVA Call Action CANCEL received.");
        MESSAGES.put(IVACH_TERMINATE, "TBM. IVACallHandler. IVA Call Action TERMINATE received.");
        MESSAGES.put(AHIVACC_NOTIFY_CALL_STATUS_FAIL, "TBM. AtlHiIVACallCanceler. " +
                "Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHIVACM_NOTIFY_CALL_STATUS_FAIL, "TBM. AtlHiIVACallMaker. " +
                "Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHIVACS_NOTIFY_CALL_STATUS_FAIL, "TBM. AtlHiIVACallStarter. " +
                "Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(AHIVACT_NOTIFY_CALL_STATUS_FAIL, "TBM. AtlHiIVACallTerminator. " +
                "Exception while notifying call status to Ipc Manager: %s");
        MESSAGES.put(SOCKAD_CONNECTING_TO, "TBM. SocketAdapter: Connecting to %s");
        MESSAGES.put(SOCKAD_SUCCESSFULLY_CONNECTED_TO,
                "TBM. SocketAdapter: Successfully connected to %s");
        MESSAGES.put(SOCKAD_UNABLE_TO_CONNECT_TO, "TBM. SocketAdapter: Unable to connect to %s");
        MESSAGES.put(SOCKAD_DISCONNECTING_FROM, "TBM. SocketAdapter: Disconnecting from %s");
        MESSAGES.put(SOCKAD_DISCONNECTING_SOCKET_NULL,
                "TBM. SocketAdapter: Disconnecting from %s - socket null.");
        MESSAGES.put(SOCKAD_DISCONNECTING_SOCKET_CLOSED,
                "TBM. SocketAdapter: Disconnecting from %s - socket closed.");
        MESSAGES.put(SOCKAD_DISCONNECTING_DISCONNECTED,
                "TBM. SocketAdapter: Successfully disconnected from %s");
        MESSAGES.put(SOCKAD_DISCONNECTING_EXCEPTION,
                "TBM. SocketAdapter: Exception occurred when disconnecting from %s");
        MESSAGES.put(SOCKAD_READ_EXCEPTION, "TBM. SocketAdapter: Exception when reading from %s");
        MESSAGES.put(SOCKAD_WRITE_EXCEPTION, "TBM. SocketAdapter: Exception when writing to %s");
        MESSAGES.put(WPSC_SENDING_GET_PASSWORD_REQUEST,
                "TBM. WiFiPasswordSocketClient: Sending get password request.");
        MESSAGES.put(WPSC_OBTAINING_PASSWORD,
                "TBM. WiFiPasswordSocketClient: Obtaining password.");
        MESSAGES.put(WPSC_OBTAINING_PASSWORD_EXCEPTION,
                "TBM. WiFiPasswordSocketClient: Obtaining password error: %s");
        MESSAGES.put(WPSC_SET_PASSWORD_TOO_LONG,
                "TBM. WiFiPasswordSocketClient: Attempt to set too long password.");
        MESSAGES.put(WPSC_SENDING_SET_PASSWORD_REQUEST,
                "TBM. WiFiPasswordSocketClient: Sending set password request.");
        MESSAGES.put(WPSC_OBTAINING_SET_RESULT,
                "TBM. WiFiPasswordSocketClient: Obtaining set request result.");
        MESSAGES.put(WPSC_OBTAINING_SET_RESULT_EXCEPTION,
                "TBM. WiFiPasswordSocketClient: Obtaining set result error: %s");
        MESSAGES.put(SPRP_WRONG_START_SEQUENCE,
                "TBM. SetPasswordResponseParser: Wrong start frame sequence.");
        MESSAGES.put(SPRP_WRONG_MESSAGE_ID,
                "TBM. SetPasswordResponseParser: Wrong message ID.");
        MESSAGES.put(GPRP_WRONG_START_SEQUENCE,
                "TBM. GetPasswordResponseParser: Wrong start frame sequence.");
        MESSAGES.put(GPRP_WRONG_MESSAGE_ID, "TBM. GetPasswordResponseParser: Wrong message ID");
        MESSAGES.put(WPH_PASSWORD_SET_RESULT,
                "TBM. WiFiPasswordHandler: Password set result: %s");
        MESSAGES.put(WPH_WRONG_PASSWORD_LENGTH,
                "TBM. WifiPasswordHandler: Wrong password length: %d");
        MESSAGES.put(WPH_PASSWORD_RESET,
                "TBM. WifiPasswordHandler: Reset Wi-Fi password.");

        MESSAGES.put(ECSIKI_INTERCEPTION_ON,
                "TBM. ECallStateInputKeyInterceptor: Key interception is ON");
        MESSAGES.put(ECSIKI_INTERCEPTION_OFF,
                "TBM. ECallStateInputKeyInterceptor: Key interception is OFF");

        MESSAGES.put(ECEIKSL_ONKEYCB_IGNORE,
                "TBM. ECallExternalInputKeyServiceListener: onKeyCB(key = %d; value = %d; " +
                        "priority = %d) IGNORE INPUT.");
        MESSAGES.put(ECEIKSL_ONKEYLONGPRESSCB_IGNORE,
                "TBM. ECallExternalInputKeyServiceListener: onKeyLongPressCB(key = %d) IGNORE " +
                        "INPUT");

        MESSAGES.put(AMMA_REQUEST_MIC, "TBM. AudioModeManagerAdapter: " +
                "Requesting AudioMicManager to get microphone with source ID: %d");
        MESSAGES.put(AMMA_RELEASE_MIC, "TBM. AudioModeManagerAdapter: " +
                "Requesting AudioMicManager to release microphone with source ID: %d");
        MESSAGES.put(AMMA_SET_VOLUME,
                "TBM. AudioModeManagerAdapter: Requesting AudioModeManager to set volume to %d");
        MESSAGES.put(AMMA_ROUTE_AUDIO,
                "TBM. AudioModeManagerAdapter: Requesting AudioModeManager to start interrupt %d");
        MESSAGES.put(AMMA_UNROUTE_AUDIO,
                "TBM. AudioModeManagerAdapter: Requesting AudioModeManager to stop interrupt %d");
        MESSAGES.put(AMMA_SET_MODE,
                "TBM. AudioModeManagerAdapter: Requesting AudioSignalProcessingService to set mode"
                + " to: %d, sample rate: %d");
        MESSAGES.put(AMMA_STOP_SIGNAL_PROCESSING,
                "TBM. AudioModeManagerAdapter: Requesting AudioSignalProcessingService to stop"
                + " signal processing.");
        MESSAGES.put(AMMA_SET_CONFIG_DATA,
                "TBM. AudioModeManagerAdapter: Requesting AudioSignalProcessingService to set"
                + " config data file to %s");
        MESSAGES.put(AMMA_START_SIGNAL_PROCESSING,
                "TBM. AudioModeManagerAdapter: Requesting AudioSignalProcessingService to"
                + " start processing");
        MESSAGES.put(AMMA_GET_ATTRIBUTES,
                "TBM. AudioModeManagerAdapter: Requesting AudioSignalProcessingService to get"
                + " audio attributes for audio source %d");
        MESSAGES.put(ASC_ERROR, "TBM. AudioStreamController: something went wrong %s");
        MESSAGES.put(ASC_INFO, "TBM. AudioStreamController: %s");
        MESSAGES.put(ATF_INFO, "TBM. AudioTrackFactory: %s");
        MESSAGES.put(ARF_INFO, "TBM. AudioRecordFactory: %s");
        MESSAGES.put(AS_INFO, "TBM. AudioStream: %s");
        MESSAGES.put(AS_ERROR, "TBM. AudioRecord. Something went wrong: %s");

        MESSAGES.put(AMMC_AUDIO_REQ_EXCEPTION, "TBM. AudioModeManagerController. "
                + "Caught an exception in onAudioRequest(): %s");
        MESSAGES.put(AMMC_CALL_STATE_EXCEPTION, "TBM. AudioModeManagerController. "
                + "Caught an exception in onCallStateChanged(): %s");
        MESSAGES.put(AMMC_AUDIO_REQUEST_DURING_RVC, "TBM. AudioModeManagerController. "
                + "Rear Camera is active. The following Audio request is not handled: %s");
        MESSAGES.put(AMMC_CALL_STATE_CHANGED_DURING_RVC, "TBM. AudioModeManagerController. "
                + "Rear Camera is active. The following status is not handled: %s");
        MESSAGES.put(AMMC_NEW_AUDIO_REQUEST, "TBM. AudioModeManagerController. "
                + "Audio request status changed to: %s");
        MESSAGES.put(DAMMC_NEW_AUDIO_REQUEST, "TBM. DummyAudioModeManagerController. "
                + "Audio request status is not handled: %s");
        MESSAGES.put(DAMMC_RVC_CHANGED, "TBM. DummyAudioModeManagerController. "
                + "Rear View Camera status is not handled: %s");
        MESSAGES.put(DAMMC_CALL_STATE_CHANGED, "TBM. DummyAudioModeManagerController. "
                + "Call state is not handled: %s");
        MESSAGES.put(AMMA_EXCEPTION_CAN_NOT_UNROUTE_AUDIO, "TBM. AudioModeManagerAdapter. "
                + "Caught an exception in unrouteAudioForCall(): %s");
        MESSAGES.put(AMMC_VOICE_CALL_SIGNAL_PROC_NOT_STARTED, "TBM. AudioModeManagerController. "
                + "AudioSignalProcessingService is not used in USECASE_ECALL_EAVB "
                + "or USECASE_ECALL_USB: Do Nothing.");
        MESSAGES.put(AMMA_FAILED_TO_RELEASE_MIC, "TBM. AudioModeManagerAdapter. "
                + "Caught an exception in releaseMic(): %s");
        MESSAGES.put(AMMC_NOT_ALLOWED_TO_ROUTE_AUDIO, "TBM. AudioModeManagerController. "
                + "It is not allowed to route audio in current state.");
        MESSAGES.put(DAMMC_SYSTEM_STATE_CHANGED, "TBM. DummyAudioModeManagerController. "
                + "System state is not handled: %s");
        MESSAGES.put(DAMMC_EMERGENCY_AUDIO_STATUS_CHANGED, "TBM. DummyAudioModeManagerController. "
                + "Emergency Audio status is not handled: %s");

        MESSAGES.put(TBM_EXNTM_REGISTER_PLUGIN, "TBM. ExtNetworkManagerNotificator: " +
                "Requesting ExtNetworkManager to register plugin");
        MESSAGES.put(TBM_EXNTM_ON_PLUGIN_REGISTERED, "TBM. ExtNetworkManagerNotificator: " +
                "ExtNetworkManager plugin registered");
        MESSAGES.put(TBM_EXNTM_REGISTER_ENTITY_EVENT_LSTNR,
                "TBM. ExtNetworkManagerNotificator: Requesting ExtNetworkManager to register " +
                "EntityEventListener with query: %s");
        MESSAGES.put(TBM_EXNTM_SET_ENTITY_AVAILABLE,
                "TBM. TbmEntityController: Requesting IExtNetworkControllerBinder " +
                "to set Entity available to %s");
        MESSAGES.put(TBM_EXNTM_ADD_TOP_ENTITY, "TBM. TbmEntityProcessor: Requesting " +
                "ExtNetworkControllerBinder to add top Entity: %s");
        MESSAGES.put(TBM_EXNTM_ON_APP_START, "TBM. AppStartListener: " +
                "Start registering plugin in ExtNetworkManager");
        MESSAGES.put(TBM_EXNTM_ON_APP_STOP, "TBM. AppStopListener: onAppStop(): requesting " +
                "EntityController to set Entity available to false");
        MESSAGES.put(TBM_EXNTM_ON_SIGNAL_STRENGTH, "TBM. SignalStrengthProcessorListener: " +
                "Received onSignalStrengthChanged(), value: %d");
        MESSAGES.put(TBM_EXNTM_FAILED_TO_PARSE_CAPS, "TBM. TbmEntityProcessor: " +
                "Failed to parse network capabilities.");
        MESSAGES.put(TBM_EXNTM_TCU_CAPS_ABSENT, "TBM. TbmEntityProcessor: " +
                "Retrieved entity does not have TCU network capabilities");
        MESSAGES.put(TBM_EXNTM_ENTITY_NOT_FOUND, "TBM. TbmEntityProcessor: " +
                "Can not find Entity in ExtNetworkManager by passed UUID.");
        MESSAGES.put(TBM_EXNTM_CONTROLLER_IS_NULL, "TBM. TbmEntityProcessor: " +
                "ExtNetworkControllerBinder is null, can not process entities");
        MESSAGES.put(TBM_EXNTM_ADD_ENTITY_CB, "TBM. TbmEntityProcessor: " +
                "addTopEntity finished with: %s");
        MESSAGES.put(TBM_EXNTM_ADD_ENTITY_TIMEOUT, "TBM. TbmEntityProcessor: " +
                "addTopEntity failed due to timeout!");

        MESSAGES.put(BC_TURNON, "TBM. BacklightController: Turn back light on");
        MESSAGES.put(BC_TURNOFF, "TBM. BacklightController: Turn back light off");

        MESSAGES.put(TBM_FSRBR_ON_RECEIVE, "TBM. FwServiceRestartBroadcastReceiver_onReceive");
        MESSAGES.put(TBM_FSRBR_ON_RECEIVE_NOTIFY_LISTENERS, "TBM. " +
                "FwServiceRestartBroadcastReceiver_onReceive: Notify listeners: %s");
        MESSAGES.put(TBM_FSRBR_ON_RECEIVE_NULL_INTENT_BUNDLE,
                "TBM. FwServiceRestartBroadcastReceiver_onReceive: Intent bundle is null");
        MESSAGES.put(TBM_EA_ON_FW_RESTARTED, "TBM. EsmAdapter: onFwServiceRestarted: %s");
        MESSAGES.put(TBM_ECSPLB_ON_FW_RESRART, "TBM. ECallStateProcessorListenerBuilder_" +
                "onFwServiceRestarted()");
        MESSAGES.put(TBM_ECSPL_ON_FW_RESRART, "TBM. ECallStateProcessorListener_" +
                "resubscribeToExtInpKey()");
        MESSAGES.put(TBM_ENMN_ON_FW_RESTART, "TBM. ExtNetworkManagerNotificator: " +
                "onFwServiceRestarted()");
        MESSAGES.put(TBM_AMMA_ON_FW_RESTART, "TBM. AudioModeManagerAdapter_onFwServiceRestarted()");
        MESSAGES.put(TBM_CCI_ON_APP_START, "TBM. CpuComInteraction: onAppStart received");
        MESSAGES.put(TBM_CCI_ON_FW_RESTARTED, "TBM. CpuComInteraction: onFwServiceRestarted: %s");
        MESSAGES.put(TBM_EA_RECEIVE_ESM_REBOOT, "TBM. EsmAdapter: Receive ESM reboot intent");
        MESSAGES.put(TBM_EA_RECEIVE_ESM_REBOOT_OK, "TBM. EsmAdapter: ESM manager re-init successful");
        MESSAGES.put(TBM_EA_RECEIVE_ESM_REBOOT_ERROR, "TBM. EsmAdapter: Can't re-init ESM manager");
        MESSAGES.put(TBM_CCI_ON_APP_STOP, "TBM. CpuComInteraction: Received APP_STOP. " +
                "Commands sending to CpuCom was disabled.");
        MESSAGES.put(TBM_CCI_ON_APP_RESTART, "TBM. CpuComInteraction: " +
                "Enable commands sending to CpuCom.");

        MESSAGES.put(TBM_SD_INFO, "TBM. TbmServiceDecorator: %s");

        MESSAGES.put(TBM_CSS_WAIT_NEW_DATA, "TBM. CallStateSubscription: Received new data");
        MESSAGES.put(TBM_CSS_WAIT_GO_TO_COLLECT, "TBM. CallStateSubscription:" +
                "Received not new data. Go to collect state");
        MESSAGES.put(TBM_CSS_COLLECT_DATA, "TBM. CallStateSubscription: Collect data: %s");
        MESSAGES.put(TBM_CSS_COLLECT_FINISHED, "TBM. CallStateSubscription: Collect data finished");
        MESSAGES.put(TBM_CSS_SEND_STATE_WITH_REASON, "TBM. CallStateSubscription: Send state. %s");
        MESSAGES.put(TBM_CSS_SEND_STATE_EMPTY_WAIT_LIST, "TBM. CallStateSubscription: Send state." +
                "Empty WaitList");
        MESSAGES.put(TBM_CSP_CHANGE_ECALL_STATUS, "TBM.CallStateProcessor: ACall is active and " +
                "ECall is Dialing == > change to ECall Upgrade");

        MESSAGES.put(CP_GET_MARKET_AREA_CONFIG_EXCEPTION, "TBM. ConfigProvider. " +
                "Caught an exception in getMarketArea(): %s");
        MESSAGES.put(CP_GET_MARKET_AREA_CONFIG_FAIL, "TBM. ConfigProvider. " +
                "The value of market area is invalid: %d");
        MESSAGES.put(CP_GET_VEHICLE_MODEL_CONFIG_EXCEPTION, "TBM. ConfigProvider. " +
                "Caught an exception in getVehicleModel(): %s");
        MESSAGES.put(CP_GET_VEHICLE_MODEL_CONFIG_FAIL, "TBM. ConfigProvider. " +
                "The value of vehicle model is invalid: %s");
        MESSAGES.put(CP_GET_ECALL_BUTTON_VARIANT_EXCEPTION, "TBM. ConfigProvider. " +
                "Caught an exception in getECallButtonVariant(): %s");
        MESSAGES.put(CP_GET_ECALL_BUTTON_VARIANT_FAIL, "TBM. ConfigProvider. " +
                "The value of ECall button variant is invalid: %d");

        MESSAGES.put(PHN_ICON_ECALL_START, "TBM. PhoneIconSwitcher. " +
                "Switching Phone icon to E-Call; retrieved call status: %d");
        MESSAGES.put(PHN_ICON_ACALL_START, "TBM. PhoneIconSwitcher. " +
                "Switching Phone icon to A-Call; retrieved call status: %d");
        MESSAGES.put(PHN_ICON_ECALL_IGNORE_STATE, "TBM. PhoneIconSwitcher. " +
                "Ignoring retrieved E-Call status: %d");
        MESSAGES.put(PHN_ICON_ACALL_IGNORE_STATE, "TBM. PhoneIconSwitcher. " +
                "Ignoring retrieved A-Call status: %d");
        MESSAGES.put(PHN_ICON_INVALID_CALL, "TBM. PhoneIconSwitcher. " +
                "Received call type: %d. Switching phone icon to default value.");
        MESSAGES.put(PHN_ICON_NO_CALL, "TBM. PhoneIconSwitcher. " +
                "Switching Phone icon to default one.");
        MESSAGES.put(PHN_ICON_RESET_FAILED, "TBM. PhoneIconSwitcher. " +
                "Phone icon reset to default value is failed or redundant.");
        MESSAGES.put(PHN_ICON_NULL_SUPPORTERS, "TBM. PhoneIconSwitcher. " +
                "Failed to change Phone icon: HMI supporters are NULL.");

        MESSAGES.put(WF_SSID_CTRL_GET_SSID_ALREADY_NOTIFIED, "TBM. WiFiSsidController. " +
                "WiFi SSID is already known, returning stored value.");
        MESSAGES.put(WF_SSID_CTRL_GET_SSID_UNKNOWN, "TBM. WiFiSsidController. " +
                "WiFi SSID was not notified. Preparing request to get WiFi SSID.");
        MESSAGES.put(WF_SSID_CTRL_GET_SSID_LOCK_FAILED, "TBM. WiFiSsidController. " +
                "Failed to acquire lock on SSID getting.");
        MESSAGES.put(WF_SSID_CTRL_GET_SSID_SEND_CMD, "TBM. WiFiSsidController. " +
                "Sending Get WiFi SSID Request to CpuCom.");
        MESSAGES.put(WF_SSID_CTRL_GET_SSID_TIMEOUT, "TBM. WiFiSsidController. " +
                "Timeout on SSID notification waiting after Get WiFi SSID Request.");
        MESSAGES.put(WF_SSID_CTRL_GET_SSID_NOTIFICATION, "TBM. WiFiSsidController. " +
                "New SSID was notified from TBM.");
        MESSAGES.put(WF_SSID_CTRL_GET_SSID_REQUEST_INTERRUPTED, "TBM. WiFiSsidController. " +
                "Error: Get WiFi SSID Request was interrupted.");

        MESSAGES.put(WF_ERROR_REASON_TIMEOUT, "TBM. WifiErrorProcessor. " +
                "Received WiFi Error notification from TBM. Reason: Timeout.");
        MESSAGES.put(WF_ERROR_REASON_UNEXPECTED_FRAME, "TBM. WifiErrorProcessor. " +
                "Received WiFi Error notification from TBM. " +
                "Reason: Non-expected frame was received.");
        MESSAGES.put(WF_ERROR_REASON_UNKNOWN, "TBM. WifiErrorProcessor. " +
                "Received WiFi Error notification from TBM with unknown reason data.");
        MESSAGES.put(WF_ERROR_INVALID_CMD, "TBM. WifiErrorReceiver. " +
                "Received unexpected CpuCommand.");

        MESSAGES.put(ATL_HI_WF_DEV_INVALID_CMD, "TBM. AtlHiWiFiDeviceListReceiver. " +
                "Received invalid CpuCommand.");
        MESSAGES.put(ATL_HI_WF_DEV_TOO_MANY_DEVICES, "TBM. AtlHiWiFiDeviceListReceiver. " +
                "Notified amount of WiFi connected devices is more that allowed.");
        MESSAGES.put(WF_DEV_LIST_PROC_NOTIFICATION, "TBM. WiFiDeviceListProcessor. " +
                "WiFi Connected Device list was notified: %s");

        MESSAGES.put(ISM_INTERACTION_APP_START, "TBM. IsmInteraction. " +
                "Subscribing to ISM for SystemState, " +
                "RVC, Availability and Emergency Audio status.");
        MESSAGES.put(EASP_EMERGENCY_AUDIO_STATUS, "TBM. EmergencyAudioStatusProcessor. " +
                "Received Emergency Audio status from ISM: %s");

        MESSAGES.put(TNBP_CONNECTIVITY_IS_NULL, "TBM. TbmNetworkBindingProcessor. " +
                "Can not bind TBM network: ConnectivityManager is NULL.");
        MESSAGES.put(TNBP_BIND_SUCCESS, "TBM. TbmNetworkBindingProcessor. " +
                "Successfully bound TBMS process to TBM network.");
        MESSAGES.put(TNBP_BIND_FAILED, "TBM. TbmNetworkBindingProcessor. " +
                "Failed to bind TBMS process to TBM network.");
        MESSAGES.put(TNBP_NETWORK_NOT_FOUND, "TBM. TbmNetworkBindingProcessor. " +
                "Network with TBM capabilities not found in ConnectivityManager.");
        MESSAGES.put(TNBP_UNBIND, "TBM. TbmNetworkBindingProcessor. " +
                "Unbinding TBMS from Connectivity's network.");

        MESSAGES.put(TBMS_ON_CREATE, "TBM. TbmService. " +
                "Executing onCreate().");

        MESSAGES.put(PNET_IVA_STS_VALIDATION_ERROR, "TBM. PNetIvaStatusReceiver. "
                + "Invalid CpuCommand received.");
        MESSAGES.put(PNET_AUDIO_REQUEST_VALIDATION_ERROR, "TBM. PNetAudioRequestReceiver. "
                + "Invalid CpuCommand received.");
        MESSAGES.put(PNET_WIFI_STATE_VALIDATION_ERROR, "TBM. PNetWiFiStatusReceiver. "
                + "Invalid CpuCommand received.");
        MESSAGES.put(PNET_SIGNAL_STRENGTH_VALIDATION_ERROR, "TBM. PNetSignalStrengthReceiver. "
                + "Invalid CpuCommand received.");
        MESSAGES.put(PNET_LTE_STATUS_VALIDATION_ERROR, "TBM. PNetLteStatusReceiver. "
                + "Invalid CpuCommand received.");

        MESSAGES.put(PNET_CALL_REQUEST_NOT_SUPPORTED, "TBM. PNetCallRequestSender. "
                + "Following call request is not supported: %s");
        MESSAGES.put(PNET_CALL_STS_RECEIVER_UNEXPECTED_CMD, "TBM. PNetCallStateReceiver. "
                + "Unexpected CpuCommand was received!");
        MESSAGES.put(PNET_CALL_STATE_IGNORED, "TBM. PNetCallStateReceiver. "
                + "Ignoring call state notification: %s");

        MESSAGES.put(FSS_CONN_SERVICE_CONNECTED_SUCCESS, "TBM. FssConnector. "
                + "Successfully connected to FeatureSetService.");
        MESSAGES.put(FSS_CONN_SERVICE_CONNECTED_NULL_BINDER, "TBM. FssConnector. "
                + "Received NULL during FeaturesSetService connection!");
        MESSAGES.put(FSS_CONN_SERVICE_DISCONNECTED, "TBM. FssConnector. "
                + "FeatureSetService disconnected.");
        MESSAGES.put(FSS_CONN_TRY_BIND_SERVICE_NOT_FOUND, "TBM. FssConnector. "
                + "bindService() returned false!");
        MESSAGES.put(FSS_ADAPTER_GET_MARKET_AREA_EXCEPTION, "TBM. FssAdapter. "
                + "Exception occurred during getMarketArea(): %s");
        MESSAGES.put(FSS_ADAPTER_GET_MARKET_AREA_BINDER_IS_NULL, "TBM. FssAdapter. "
                + "Can not get market area from FSS: binder is NULL!");
        MESSAGES.put(FSS_ADAPTER_GET_MARKET_AREA_VALUE_RECEIVED, "TBM. FssAdapter. "
                + "Received market area value from FeatureSetService: %d");
        MESSAGES.put(FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_EXCEPTION, "TBM. FssAdapter. "
                + "Exception occurred during isHybridButtonAvailable(): %s");
        MESSAGES.put(FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_BINDER_IS_NULL, "TBM. FssAdapter. "
                + "Can not get hybrid button availability from FSS: binder is NULL!");
        MESSAGES.put(FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_RECEIVED, "TBM. FssAdapter. "
                + "Received hybrid button availability value from FeatureSetService: %d");

        MESSAGES.put(ICON_SWITCH_RESET_ICON_MENU_BAR_NULL, "TBM. PhoneIconSwitcher. "
                + "resetPhoneIcon: MenuBarSupport is NULL!");
        MESSAGES.put(ICON_SWITCH_RESET_ICON_APP_DRAWER_NULL, "TBM. PhoneIconSwitcher. "
                + "resetPhoneIcon: ApplicationSupport is NULL!");
        MESSAGES.put(ICON_SWITCH_SET_ICON_MENU_BAR_NULL, "TBM. PhoneIconSwitcher. "
                + "switchToCallIcon: MenuBarSupport is NULL!");
        MESSAGES.put(ICON_SWITCH_SET_ICON_APP_DRAWER_NULL, "TBM. PhoneIconSwitcher. "
                + "switchToCallIcon: ApplicationSupport is NULL!");
        MESSAGES.put(ICON_SWITCH_MENU_BAR_ON_READY, "TBM. PhoneIconSwitcher. "
                + "MenuBarSupport.OnInitializedListener#onReady. %s");
        MESSAGES.put(ICON_SWITCH_APP_DRAWER_ON_READY, "TBM. PhoneIconSwitcher. "
                + "ApplicationSupport.OnInitializedListener#onReady. %s");

        MESSAGES.put(PALS_SERVICE_CONNECTED, "TBM. PersonalAccountListenerServiceConnector. "
                + "Successfully connected. Requesting to register listener.");
        MESSAGES.put(PALS_SERVICE_CONNECTED_REMOTE_EXCEPTION,
                "TBM. PersonalAccountListenerServiceConnector. "
                        + "Exception occurred during registerCallBack(): %s");
        MESSAGES.put(PALS_NULL_BINDER, "TBM. PersonalAccountListenerServiceConnector. "
                + "onServiceConnected(): binder is NULL");
        MESSAGES.put(PALS_SERVICE_DISCONNECTED, "TBM. PersonalAccountListenerServiceConnector. "
                + "Service disconnected. Unregistering callback.");
        MESSAGES.put(PALS_SERVICE_DISCONNECTED_REMOTE_EXCEPTION,
                "TBM. PersonalAccountListenerServiceConnector. "
                        + "Exception occurred during unregisterCallback(): %s");
        MESSAGES.put(PALS_SERVICE_NOT_FOUND, "TBM. PersonalAccountListenerServiceConnector. "
                + "Failed to bind: service not found by name.");
        MESSAGES.put(PALS_LISTENER_CLEAR_DATA_EVENT_RECEIVED, "TBM. PersonalAccountListener. "
                + "Received ACCOUNT_CHANGED_VIA_DELETE_ALL.");

        MESSAGES.put(SCSS_SUBSCRIBE_NULL_CB, "TBM. SosCallStateSubscription. "
                + "Can not register NULL listener.");
        MESSAGES.put(SCSS_UNSUBSCRIBE_NULL_CB, "TBM. SosCallStateSubscription. "
                + "Can not unregister NULL listener.");
        MESSAGES.put(SCSS_NOTIFY_REMOTE_EXCEPTION, "TBM. SosCallStateSubscription. "
                + "RemoteException occurred during notification: %s.");

        MESSAGES.put(HFP_CALL_STATE_CHANGED, "TBM. LegislativeECallPopupHandler. "
                + "HFP Call state changed: %d.");
        MESSAGES.put(TBMS_TELEPHONY_MGR_IS_NULL, "TBM. TbmService. "
                + "Can not obtain TelephonyManager frm AOSP!");
    }
}
