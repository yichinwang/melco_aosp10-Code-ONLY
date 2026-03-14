package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashMap;
import java.util.Map;

public class ISMLogMsg {

    public static final int ISM_FUNCTION_ID = 1059;

    public static final int ISS_CONN_TO_ESM = 0;
    public static final int ISS_ESM_BINDER_NULL = 1;
    public static final int ISS_ESM_DISCONNECT = 2;
    public static final int ISS_ON_CREATE = 6;
    public static final int ISS_ON_DESTROY = 7;
    public static final int ISS_BIND_TO_ESM = 8;
    public static final int ISS_PERF_VCPU_SUBSCR = 9;
    public static final int ISS_SUBSCR_INIT = 10;

    public static final int ISSI_DEVICE_MIRRORING_PROCESSOR_NULL = 16;
    public static final int ISSI_AUDIO_MODE_SUBSCR_NOT_INIT = 17;
    public static final int ISSI_AVAIL_SUBSCR_NOT_INIT = 18;
    public static final int ISSI_INFO_STATE_SUBSCR_NOT_INIT = 19;
    public static final int ISSI_SYS_STATE_SUBSCR_NOT_INIT = 20;

    public static final int CPUH_SYS_STATE_SUBSCR_NOT_INIT = 21;
    public static final int CPUH_INV_CMD_RECV = 22;

    public static final int ASNP_NEW_ABNORM_STATUS = 24;

    public static final int CMA_CONN_MGR_RES = 29;
    public static final int CMA_CONN_MGR_RADIO_ON = 30;
    public static final int CMA_CONN_MGR_RADIO_OFF = 31;
    public static final int CMA_CONN_MGR_BT_OFF = 32;

    public static final int AMP_NEW_AU_MODE = 33;

    public static final int AMS_LISTENER_NULL = 34;
    public static final int AMS_REM_EXC_CALL_FAIL = 35;

    public static final int ATP_NEW_RADIO_STATE = 36;
    public static final int ATP_NEW_USER_STATE = 37;
    public static final int ATP_AVAIL_OFF = 38;
    public static final int ATP_AVAIL_ON = 39;

    public static final int AVS_NULL_OBJ_LISTENER_SUBS = 40;
    public static final int AVS_NULL_OBJ_LISTENER_UNSUBS = 41;
    public static final int AVS_REM_CB_CALL_FAIL = 42;

    public static final int ISP_NEW_INFO_STATE = 43;

    public static final int ISB_LISTENER_SUB_NULL = 48;
    public static final int ISB_LISTENER_UNSUB_NULL = 49;
    public static final int ISB_REM_EXC_CALL_FAIL = 50;

    public static final int SSP_NEW_SYS_STATE = 51;

    public static final int SSS_NULL_OBJ_LISTENER_SUBS = 52;
    public static final int SSS_NULL_OBJ_LISTENER_UNSUBS = 53;
    public static final int SSS_REM_CB_CALL_FAIL = 54;

    public static final int POPUP_SHOW_FAILED = 64;

    public static final int PDS_NEW_SYS_STATE = 65;

    public static final int PDS_NULL_OBJ_LISTENER_SUBS = 66;
    public static final int PDS_NULL_OBJ_LISTENER_UNSUBS = 67;
    public static final int PDS_REM_CB_CALL_FAIL = 68;

    public static final int FUSP_NEW_FU_STATE = 69;
    public static final int FUSS_NULL_OBJ_LISTENER_SUBS = 70;
    public static final int FUSS_NULL_OBJ_LISTENER_UNSUBS = 71;
    public static final int FUSS_REM_CB_CALL_FAIL = 72;

    public static final int PCSP_NOTIF_LISTENER_NULL = 73;
    public static final int PCSP_NOTIF_STATE_OK = 74;

    public static final int PCSS_NOTIF_SUBS_NULL = 75;
    public static final int PCSS_NOTIF_UNSUBS_NULL = 76;
    public static final int PCSS_NOTIF_REMOTE_FAIL = 77;

    public static final int PCSNP_NOTIF_LISTENER_NULL = 78;
    public static final int PCSNP_NOTIF_STATE_OK = 79;

    public static final int IC_ON_IGNITION = 87;
    public static final int ICVL_IGNITION_CYCLE_NUMBER = 88;
    public static final int IC_RESET_IGN_COUNTER = 89;

    public static final int ANR_USER_SYSTEM_MISMATCH = 100;
    public static final int CCA_SEND_CPU_COMMAND = 101;

    public static final int RCDS_NOTIF_LISTENER_NULL = 102;
    public static final int RCDS_NOTIF_STATE_OK = 103;

    public static final int RCDSS_NOTIF_SUBS_NULL = 104;
    public static final int RCDSS_NOTIF_UNSUBS_NULL = 105;
    public static final int RCDSS_NOTIF_REMOTE_FAIL = 106;

    public static final int RCDS_NOTIF_LISTENER_FAIL = 107;
    public static final int RCDS_VCPU_NOTIF_STATE_OK = 108;

    public static final int RCDS_RESET_CAMERA_STATE_APP_STOP = 110;

    public static final int SPOP_ON_SYS_PWR_OFF_RES = 120;

    public static final int SOTS_ON_SWITCH_OFF_T_OUT = 121;
    public static final int SOTS_ON_SWITCH_OFF_T_OUT_VALUE = 122;
    public static final int SOTS_ON_SWITCH_OFF_T_OUT_VALUE_WRONG_VALUE = 123;

    public static final int LFP_LOGGING_FEASIBILITY_CHANGED = 125;
    public static final int LFP_NOTIFY_LISTENER_FAIL = 126;

    public static final int HU_STATUS_REPLY_PROC_REASON = 152;
    public static final int LOGDOG_SNAPSHOT_ADP_REM_EXC = 153;
    public static final int HU_STATUS_REPLY_INV_REASON = 154;
    public static final int LOGDOG_REQUEST_SNAPSHOT = 155;

    public static final int VUSP_NOTIF_LISTENER_FAIL = 160;
    public static final int VUSP_NOTIF_STATE_OK = 161;
    public static final int VUSS_NULL_OBJ_LISTENER_SUBS = 162;
    public static final int VUSS_NULL_OBJ_LISTENER_UNSUBS = 163;
    public static final int VUSS_REM_CB_CALL_FAIL = 164;

    public static final int OLSP_NOTIF_LISTENER_FAIL = 170;
    public static final int OLSP_NEW_OTA_LOCK_STATE = 171;
    public static final int OLSP_NEW_CONFIG_OTA_LOCK_STATE = 172;
    public static final int OLSS_NULL_OBJ_LISTENER_SUBS = 173;
    public static final int OLSS_NULL_OBJ_LISTENER_UNSUBS = 174;
    public static final int OLSS_REM_CB_CALL_FAIL = 175;
    public static final int OLVCPUS_SEND_OTA_LOCK_VCPU_COMMAND = 176;

    public static final int OLPVPSL_READ_OTA_LOCK_ON = 180;
    public static final int OLSS_WRITE_OTA_LOCK = 181;

    public static final int SRP_CREATE_SELF_REBOOT_PROCESSOR = 200;
    public static final int SRP_READ_TIMER_LIMIT_FROM_CONFIG = 203;
    public static final int SRP_TIMER_LIMIT_VALUE = 204;
    public static final int SRP_TIMER_COUNTING_ENABLED = 205;
    public static final int SRP_SELF_REBOOT_REQUIRED = 206;
    public static final int SRP_SELF_REBOOT_NO_REACHED = 207;
    public static final int SRP_SEND_SELF_REBOOT_VCPU_COMMAND = 209;

    public static final int VCA_FAILED_READ_SELF_REBOOT_PROPERTY = 210;

    public static final int ASNTF_START_WAITING = 300;
    public static final int ASNTF_FW_SERVICES_STARTED_WAITING = 301;
    public static final int ASNTF_FW_SERVICES_STARTED_DELAY_FAILED = 302;
    public static final int ASNTF_APP_SERVICES_STARTED_WAITING = 304;
    public static final int ASNTF_APP_SERVICES_STARTED_DELAY_FAILED = 305;
    public static final int ASNTF_WAITING_ALL_SERVICES_REMOTE_EXCEPTION = 307;

    public static final int ASNTF_FW_SERVICES_STARTED = 312;
    public static final int ASNTF_APP_SERVICES_STARTED = 313;

    public static final int CPUS_REGISTER_LISTENERS = 315;
    public static final int CPUS_UNREGISTER_LISTENERS = 316;

    public static final int ISSI_LOCK_API_CALL = 320;
    public static final int ISSI_UNLOCK_API_CALL = 321;
    public static final int ISSI_API_CALL_DISABLED = 322;
    public static final int ISSI_SUBSCRIBE_IN_APP_STOP = 323;
    public static final int ISSI_ISM_LOCK_LISTENER_NOT_INIT = 324;

    public static final int ISSI_VCPU_STATE_SUBSCR_NOT_INIT = 330;
    public static final int ISSI_OTA_LOCK_STATE_SUBSCR_NOT_INIT = 331;
    public static final int ISSI_FOTA_STATE_SUBSCR_NOT_INIT = 332;
    public static final int ISSI_PHONE_CALL_STATE_SUBSCR_NOT_INIT = 333;
    public static final int ISSI_PHONE_DISP_STATE_SUBSCR_NOT_INIT = 334;
    public static final int ISSI_REAR_CAM_STATE_SUBSCR_NOT_INIT = 335;
    public static final int ISSI_SYS_POWER_OFF_STATE_SUBSCR_NOT_INIT = 336;
    public static final int ISSI_E_CALL_STATUS_SUBSCR_NOT_INIT = 337;
    public static final int ISSI_A_CALL_STATUS_SUBSCR_NOT_INIT = 338;
    public static final int ISSI_SYSTEM_UI_SUBSCR_NOT_INIT = 339;
    public static final int ISSI_ABN_DISP_TEMP_POPUP_SUBSCR_NOT_INIT = 340;

    public static final int ISSI_SUBSCR_RADIO_OFF_DELAY = 341;
    public static final int ISSI_UNSUBSCR_RADIO_OFF_DELAY = 342;
    public static final int ISSI_RADIO_OFF_DELAY_SUBSCR_NOT_INIT = 343;
    public static final int ISSI_SUBSCR_AUDIO_MODE = 350;
    public static final int ISSI_UNSUBSCR_AUDIO_MODE = 351;
    public static final int ISSI_SUBSCR_AVAIL = 352;
    public static final int ISSI_UNSUBSCR_AVAIL = 353;
    public static final int ISSI_SUBSCR_INFO_STATE = 354;
    public static final int ISSI_UNSUBSCR_INFO_STATE = 355;
    public static final int ISSI_SUBSCR_SYS_STATE = 356;
    public static final int ISSI_UNSUBSCR_SYS_STATE = 357;
    public static final int ISSI_SUBSCR_VCPU_UPDATE_STATE = 358;
    public static final int ISSI_UNSUBSCR_VCPU_UPDATE_STATE = 359;
    public static final int ISSI_SUBSCR_OTA_LOCK_STATE = 360;
    public static final int ISSI_UNSUBSCR_OTA_LOCK_STATE = 361;
    public static final int ISSI_SUBSCR_FOTA_UPDATE_STATE = 362;
    public static final int ISSI_UNSUBSCR_FOTA_UPDATE_STATE = 363;
    public static final int ISSI_SUBSCR_PHONE_CALL_STATE = 364;
    public static final int ISSI_UNSUBSCR_PHONE_CALL_STATE = 365;
    public static final int ISSI_SUBSCR_PHONE_DISP_STATE = 366;
    public static final int ISSI_UNSUBSCR_PHONE_DISP_STATE = 367;
    public static final int ISSI_SUBSCR_REAR_CAMERA_STATE = 368;
    public static final int ISSI_UNSUBSCR_REAR_CAMERA_STATE = 369;
    public static final int ISSI_SUBSCR_SYS_POWER_OFF_STATE = 370;
    public static final int ISSI_UNSUBSCR_SYS_POWER_OFF_STATE = 371;
    public static final int ISSI_SUBSCR_E_CALL_STATUS = 373;
    public static final int ISSI_UNSUBSCR_E_CALL_STATUS = 374;
    public static final int ISSI_SUBSCR_A_CALL_STATUS = 375;
    public static final int ISSI_UNSUBSCR_A_CALL_STATUS = 376;
    public static final int ISSI_SUBSCR_SYSTEM_UI = 377;
    public static final int ISSI_UNSUBSCR_SYSTEM_UI = 378;

    public static final int ISSI_FOTA_UPDATE_STATE_CHANGED = 380;
    public static final int ISSI_OTA_LOCK_STATE_CHANGED = 381;
    public static final int ISSI_VCPU_UPDATE_STATE_CHANGED = 382;
    public static final int ISSI_PHONE_CALL_STATE_CHANGED = 383;
    public static final int ISSI_PHONE_DISPLAY_STATE_CHANGED = 384;
    public static final int ISSI_SYS_POWER_OFF_STATE_CHANGED = 385;
    public static final int ISSI_REAR_CAMERA_STATE_CHANGED = 386;
    public static final int ISSI_SPLASH_DISPLAY_END = 387;
    public static final int ISSI_SWITCH_OFF_TIMEOUT_CHANGED = 388;
    public static final int ISSI_SWITCH_OFF_DOOR_MODE_CHANGED = 389;
    public static final int ISSI_AUTO_SWITCH_ON_MODE_CHANGED = 390;
    public static final int ISSI_BLACK_SCREEN_STATE_CHANGED = 391;
    public static final int ISSI_DEVICE_MIRRORING_STATE_CHANGED = 392;
    public static final int ISSI_E_CALL_STATUS_CHANGED = 393;
    public static final int ISSI_A_CALL_STATUS_CHANGED = 394;

    public static final int ISSI_SUBSCR_E_CALL_ERROR_STATUS = 395;
    public static final int ISSI_E_CALL_ERROR_STATUS_SUBSCR_NOT_INIT = 396;
    public static final int ISSI_UNSUBSCR_E_CALL_ERROR_STATUS = 397;
    public static final int ISSI_E_CALL_ERROR_STATUS_CHANGED = 398;
    public static final int ISSI_SWITCH_OFF_TIMEOUT_VALUE_CHANGED = 399;

    public static final int ISP_ON_INFO_STATE = 400;
    public static final int ISP_ADD_INFOTAINMENT_STATE = 406;
    public static final int ISP_REMOVE_INFOTAINMENT_STATE = 407;

    public static final int HMCS_SEND_DISPLAY_STATUS_COMMAND = 410;
    public static final int HMCS_SEND_SHUTDOWN_ANIMATION_COMMAND = 411;
    public static final int HMCS_SEND_SPLASH_COMMAND = 412;
    public static final int HDMC_BLACK_SCREEN_NOT_SET = 415;
    public static final int HDMC_SHUTDOWN_ANIMATION_NOT_SET = 416;
    public static final int HDMC_TURN_BACKLIGHT_ON = 417;

    public static final int ISSI_BLACK_SCREEN_DISPLAYED = 420;
    public static final int ISSI_FULL_HMI_DISPLAYED = 421;
    public static final int ISSI_READY_TO_DISPLAY_FULL_HMI = 422;
    public static final int ISSI_SHUTDOWN_SCREEN_DISPLAY_END = 423;
    public static final int ISSI_BLACK_SCREEN_DATE_TIME_DISPLAYED = 424;

    public static final int ISSI_LOGGING_FEASIBILITY_CHANGED = 425;

    public static final int ISSI_STARTUP_ANIMATION_DISPLAY_END = 426;
    public static final int ISSI_SCREEN_OFF_DISPLAYED = 427;

    public static final int ISSI_SUBSCR_ABN_DISP_TEMP_POPUP = 430;
    public static final int ISSI_UNSUBSCR_ABN_DISP_TEMP_POPUP = 431;

    public static final int ECVCPUS_SEND_E_CALL_VCPU_COMMAND = 450;
    public static final int ECSP_NEW_ECALL_STATUS = 451;
    public static final int ECSP_NOTIF_LISTENER_FAIL = 452;
    public static final int ECSS_NULL_OBJ_LISTENER_SUBS = 453;
    public static final int ECSS_NULL_OBJ_LISTENER_UNSUBS = 454;
    public static final int ECSS_REM_CB_CALL_FAIL = 455;

    public static final int ACVCPUS_SEND_A_CALL_VCPU_COMMAND = 456;
    public static final int ACSP_NEW_ACALL_STATUS = 457;
    public static final int ACSP_NOTIF_LISTENER_FAIL = 458;
    public static final int ACSS_NULL_OBJ_LISTENER_SUBS = 459;
    public static final int ACSS_NULL_OBJ_LISTENER_UNSUBS = 460;
    public static final int ACSS_REM_CB_CALL_FAIL = 461;

    public static final int HAS_NULL_OBJ_LISTENER_SUBS = 470;
    public static final int HAS_NULL_OBJ_LISTENER_UNSUBS = 471;
    public static final int HAS_REM_CB_SHOW_HMI_FAIL = 472;
    public static final int SUIWS_DISPLAY_MODE_CHANGING = 473;

    public static final int ADTPS_NULL_OBJ_LISTENER_SUBS = 476;
    public static final int ADTPS_NULL_OBJ_LISTENER_UNSUBS = 477;
    public static final int ADTPS_REM_CB_SHOW_ABNORMAL_FAIL = 478;
    public static final int ADTPS_DISPLAY_ABNORMAL_STATUS_CHANGING = 479;

    public static final int RODS_NULL_OBJ_LISTENER_SUBS = 480;
    public static final int RODS_NULL_OBJ_LISTENER_UNSUBS = 481;
    public static final int RODS_REM_CB_CALL_FAIL = 482;
    public static final int RODP_RADIO_OFF_DELAY_CHANGED = 483;
    public static final int RODP_NOTIF_LISTENER_FAIL = 484;

    public static final int SUIA_SHOW_FULL_HMI = 500;
    public static final int SUIA_SHOW_STARTUP_ANIMATION = 501;
    public static final int SUIA_SHOW_FULL_HMI_NO_DISCLAIMER = 502;

    public static final int HMIEP_ON_SPLASH_DIPLAY_END = 600;
    public static final int HMIEP_STARTUP_ANIMATION_DIPLAY_END = 601;
    public static final int HMIEP_SCREEN_OFF_IS_DISPLAYED = 602;

    public static final int SPSCP_SPLASH_SCREEN_STATE_CHANGED = 605;

    public static final int HMIEP_READY_TO_DISPLAY_FULL_HMI = 606;
    public static final int HMIEP_SHUTDOWN_SCREEN_DISPLAY_END = 607;
    public static final int HMIEP_FULL_HMI_IS_DISPLAYED = 608;
    public static final int HMIEP_BLACK_SCREEN_IS_DISPLAYED = 609;
    public static final int HMIEP_BLACK_SCREEN_DATE_TIME_IS_DISPLAYED = 610;

    public static final int HBC_BLACK_SCREEN_ON = 611;
    public static final int HBC_BLACK_SCREEN_OFF = 612;
    public static final int HBC_USER_OFF_STATE_CHANGED = 613;
    public static final int HBC_ABNORMAL_DISP_STATUS_CHANGED = 614;
    public static final int HBC_CONTAINS_CONDITION = 615;
    public static final int HBC_HIDING_CONDITION_CHANGED = 616;
    public static final int HBC_SCREEN_OFF_STATE_CHANGED = 617;

    public static final int HBC_HIDING_CONDITION_NOT_PRESENT = 619;

    public static final int HBD_NOTIFY_USER_STATE = 630;
    public static final int HBD_USER_STATE_CHANGE_IGNORED = 631;

    public static final int SODS_NOTIF_LISTENER_NULL = 700;
    public static final int SODS_NOTIF_STATE_OK = 701;

    public static final int ASOSR_NOTIF_LISTENER_NULL = 800;
    public static final int ASOSR_NOTIF_STATE_OK = 801;

    public static final int AP_SYSTEM_STATE_NULL = 900;
    public static final int AP_ANTITHEFT_AUDIO_SETTINGS = 901;

    public static final int ASR_STATE_CHANGED = 1100;

    public static final int SPOSS_STATE_BLOCKED = 1300;
    public static final int SPOSS_SUBSCRIBING_NULL_LISTENER = 1301;
    public static final int SPOSS_UNSUBSCRIBING_NULL_LISTENER = 1302;
    public static final int SPOSS_NOTIFYING_ERROR = 1303;

    public static final int VATP_VCPU_ACTIVATION_TYPE = 1350;
    public static final int VATN_NOTIF_LISTENER_FAIL = 1351;
    public static final int VATP_VCPU_ACTIVATION_TYPE_IGNORED = 1352;

    public static final int VATRS_NOT_SEND_ENG_MODE_REQUEST = 1355;

    public static final int LCP_PERSIST_STORAGE_EXCEPTION = 1400;
    public static final int LCP_SAVE_LOCATION_STATUS = 1401;
    public static final int LCP_READ_LOCATION_STATUS = 1402;

    public static final int OLCP_PERSIST_STORAGE_EXCEPTION = 1450;
    public static final int OLCP_PERSIST_STORAGE_FAIL = 1451;

    public static final int VPSNP_ANTITHEFT_COLD_BOOT_FULL_HMI = 1480;
    public static final int VPSNP_ANTITHEFT_COLD_BOOT_ANIMATION = 1481;
    public static final int VPSNP_ANTITHEFT_RESUME_ANIMATION = 1482;
    public static final int VPSNP_COLD_BOOT_FULL_HMI = 1500;
    public static final int VPSNP_COLD_BOOT_ANIMATION = 1501;
    public static final int VPSNP_RESUME_ANIMATION = 1502;
    public static final int VPSNP_AUTO_SWITCH_ON_ACTIVE = 1503;
    public static final int VPSNP_AUTO_SWITCH_ON_NOT_ACTIVE = 1504;
    public static final int VPSNP_AUTO_SWITCH_ON_RECALL_LAST = 1505;
    public static final int VPSNP_AUTO_SWITCH_ON = 1506;
    public static final int VPSNP_USER_ON = 1507;

    public static final int LOCCTRL_APP_START_RECV = 1600;
    public static final int LOCCTRL_ATTEPT_TO_DISABLE_LOCATION = 1601;
    public static final int LOCCTRL_APP_MODE_ERROR = 1602;

    public static final int LOCCTRLD_DISABLE_UNSUCCESSFULL = 1603;
    public static final int LOCCTRLD_DISABLED = 1604;
    public static final int LOCCTRLD_INTERUPTED_EXCEPTION = 1605;

    public static final int LCVPSL_LOADED_STATUS_NOT_ENABLED = 1610;

    public static final int VPSLMC_VPS_START_SUCCESS = 1700;
    public static final int VPSLMC_VPS_START_FAIL = 1701;
    public static final int VPSLMC_VPS_STOP_SUCCESS = 1702;
    public static final int VPSLMC_VPS_STOP_FAIL = 1703;
    public static final int VPSLMC_VPS_RESUME_SUCCESS = 1704;
    public static final int VPSLMC_VPS_RESUME_FAIL = 1705;
    public static final int VPSLMC_VPS_RESTART_SUCCESS = 1706;
    public static final int VPSLMC_VPS_RESTART_FAIL = 1707;

    public static final int ESVN_ISM_READY = 1720;
    public static final int ESVN_ISM_READY_FAIL = 1721;
    public static final int ESVN_EARLY_SERVICES_COMPLETION = 1722;
    public static final int ESVN_EARLY_SERVICES_COMPLETION_FAIL = 1723;
    public static final int ESVN_END_EARLY_HMI = 1724;
    public static final int ESVN_END_EARLY_HMI_FAIL = 1725;
    public static final int ESVN_HMI_NOTIFICATION_IGNORED = 1726;

    public static final int BDSP_BOOT_DAEMON_STATE_CHANGED = 1730;
    public static final int BDSP_NOTIFY_BOOT_DAEMON_STATE_FAIL = 1731;
    public static final int BDSP_ILLEGAL_SCREEN_PROGRESS = 1732;

    public static final int VPSP_LISTENER_ERROR_START = 1800;
    public static final int VPSP_LISTENER_ERROR_RESTART = 1801;
    public static final int VPSP_LISTENER_ERROR_STOP = 1802;
    public static final int VPSP_LISTENER_ERROR_RESUME = 1803;

    public static final int VPSP_VPS_SUBSCR = 1900;
    public static final int VPSP_VPS_SUBSCR_SUCCESS = 1901;
    public static final int VPSP_VPS_SUBSCR_FAIL = 1902;

    public static final int VPSP_APP_START_RECV = 1903;
    public static final int VPSP_APP_RESTART_RECV = 1904;
    public static final int VPSP_APP_STOP_RECV = 1905;
    public static final int VPSP_APP_RESUME_RECV = 1906;

    public static final int LCDEP_ON_LCD_ERROR = 2000;

    public static final int ISS_ON_START_CMD = 2200;

    public static final int ICS_PERSISTENT_STORAGE_EXCEPTION = 2300;

    public static final int ATSERV_SERV_STARTING = 2400;
    public static final int ATSERV_SERV_STARTED = 2401;
    public static final int ATSERV_SERV_START_FAILED = 2402;
    public static final int ATSERV_CANNOT_START_SERV = 2403;

    public static final int ANP_NOTIF_LISTENER_FAIL = 2450;
    public static final int AUNP_NOTIF_LISTENER_FAIL = 2455;

    public static final int PSN_ON_LIST_VIEW_GET_VIEW = 2601;
    public static final int PSN_ON_SEEK_BAR_PROGRESS_CHANGED = 2602;
    public static final int PSN_ON_STATE_CHANGED = 2603;
    public static final int PSN_POPUP_MANAGER_SHOW_RETURN = 2604;
    public static final int PSN_POPUP_MANAGER_CANCEL_RETURN = 2605;
    public static final int POPUP_CANCEL_FAILED = 2607;
    public static final int PSN_STACK_OVERFLOW_ERROR = 2609;
    public static final int PSN_CANCEL_POPUP_NOT_DISPLAYING = 2610;
    public static final int PSN_ON_STATE_CHANGED_CANCEL = 2611;
    public static final int PSN_POPUP_MANAGER_CANCEL = 2612;
    public static final int PSN_SHOW_RETURN_EXISTING_NUMBER = 2613;

    public static final int PSN_STARTUP_RESTRICTION_ACTIVE = 2615;

    public static final int PRCP_POPUP_RESTRICTION_STATE_CHANGED = 2620;

    public static final int CCSEL_ON_ERROR = 2700;

    public static final int CCA_SUBSCRIBE_ERROR_CALLBACK = 2710;
    public static final int CCA_UNSUBSCRIBE_ERROR_CALLBACK = 2711;

    public static final int EIKI_INTERCEPTION_ON = 2850;
    public static final int EIKI_INTERCEPTION_OFF = 2851;
    public static final int EIKIEL_IGNORE_ONKEYCB = 2852;
    public static final int EIKIEL_IGNORE_ONKEYLONGCB = 2853;
    public static final int EIKIC_FW_SERVICE_RESTARTED = 2860;

    public static final int EIKNR_ON_SYSTEM_STATE = 2890;
    public static final int EIKNR_SCREEN_OFF_IGNORED_IDLE = 2891;
    public static final int EIKNR_ON_INF_STATE = 2892;
    public static final int EIKNR_SCREEN_OFF_IGNORED_EMERGENCY = 2893;
    public static final int EIKNR_SCREEN_OFF_NOTIFY_LISTENER = 2894;
    public static final int EIKNR_LOGGING_FEASIBILITY_CHANGED = 2895;
    public static final int EIKNR_SCREEN_OFF_IGNORED_LOGGING_FEASIBILITY = 2896;
    public static final int EIKNR_SCREEN_OFF_UNEXPECTED_KEY_RELEASE = 2897;
    public static final int EIKNR_BOOT_DAEMON_FINISHED = 2898;
    public static final int EIKNR_SCREEN_OFF_IGNORED_BOOTD_NOT_FINISHED = 2899;

    public static final int EIKNR_ON_KEY_CB = 2900;
    public static final int EIKNR_ON_LONG_KEY_CB = 2901;
    public static final int EIKNR_SUNSCRIBED = 2902;
    public static final int SOISP_ON_SCREEN_OFF_CLICKED = 2903;
    public static final int SOISP_ON_SCREEN_OFF_CLICKED_CAMERA = 2904;
    public static final int SOISP_PROCESS_SCREEN_OFF = 2905;
    public static final int SOISP_ON_BLACK_SCREEN_CHANGED = 2906;
    public static final int SOISP_ON_DMR_STATE_CHANGED = 2907;
    public static final int SOISP_APP_START = 2908;
    public static final int SOISP_APP_RESUME = 2909;
    public static final int SOISP_APP_RESTART = 2910;
    public static final int SOISP_USER_ON = 2911;
    public static final int SOISP_APP_STOP = 2912;
    public static final int SOISP_PHONE_CALL_ACTIVE = 2913;

    public static final int WSM_NULL_STATE = 3000;
    public static final int WSM_TRANSITION_FROM_TO = 3001;
    public static final int WSM_AVAILABILITY_TYPE_CHANGE_RECEIVED = 3005;
    public static final int WSM_APP_RESTART_RECEIVED = 3006;
    public static final int WSM_APP_RESUME_RECEIVED = 3007;
    public static final int WSM_FOTA_UPDATE_STATE_CHANGED = 3008;

    public static final int PBL_DEC_WIRELESS_ON = 3050;
    public static final int PBL_DEC_WIRELESS_ON_PBL = 3051;
    public static final int PBL_DEC_WIRELESS_OFF = 3052;
    public static final int PBL_DEC_WIRELESS_OFF_PBL = 3053;
    public static final int PBL_DEC_PBL_STATE_ACTIVATED = 3054;
    public static final int PBL_DEC_BT_OFF = 3055;
    public static final int PBL_DEC_BT_OFF_PBL = 3056;

    public static final int CMA_CONN_SET_MANAGER = 3100;
    public static final int CMA_CONN_RADIO_ON_CMS_NULL = 3101;
    public static final int CMA_CONN_RADIO_OFF_CMS_NULL = 3102;
    public static final int CMA_CONN_STATE_CHANGED = 3103;
    public static final int CMA_FW_SERVICE_RESTARTED = 3104;
    public static final int CMA_CMS_IS_NULL = 3105;
    public static final int CMA_APP_START = 3107;
    public static final int CMA_APP_RESUME = 3108;
    public static final int CMA_APP_RESTART = 3109;
    public static final int CMA_CONN_BT_OFF_CMS_NULL = 3110;
    public static final int CMA_WIRELESS_DISABLE_CMS_NULL = 3111;
    public static final int CMA_WIRELESS_ENABLE_CMS_NULL = 3112;
    public static final int CMA_CONN_MGR_FORCE_WIRELESS_DISABLE = 3113;
    public static final int CMA_CONN_MGR_FORCE_WIRELESS_ENABLE = 3114;
    public static final int CMA_CONN_MGR_DISABLE_OFF_MODE = 3115;
    public static final int CMA_CONN_MGR_ENABLE_OFF_MODE = 3116;
    public static final int CMA_CONN_MGR_OFF_MODE_RES = 3117;
    public static final int CMA_CONN_MGR_OFF_MODE_RES_EXC = 3118;
    public static final int CMA_CONN_MGR_GET_OFF_MODE = 3119;
    public static final int CMA_CONN_MGR_OFF_MODE_STATE = 3120;
    public static final int CMA_CONN_MGR_OFF_MODE_NULL = 3121;
    public static final int CMA_OFF_MODE_ALREADY_ENABLED = 3122;
    public static final int CMA_OFF_MODE_ALREADY_DISABLED = 3123;

    public static final int CMS_RDY_NTF_WAITING_STARTED = 3200;
    public static final int CMS_RDY_NTF_INTERRUPTED_EXCEPTION = 3201;
    public static final int CMS_RDY_NTF_CMS_READY = 3202;

    public static final int LSWCP_IGNORE_LOAD_SHED = 3250;
    public static final int LSWCP_NOTIFY_LOAD_SHED = 3251;

    public static final int SRP_SAVE_UPTIME = 3301;

    public static final int CPUS_SEND_INT_CMD_VCPU = 3400;

    public static final int ECERRORSP_NEW_ECALLERROR_STATUS = 3600;
    public static final int ECERRORSP_NOTIFY_LISTENER_FAIL = 3601;
    public static final int ECERRORSP_APP_STOP = 3602;

    public static final int ECERRORSTATUSVCPUS_SEND_E_CALL_ERROR_STAT = 3700;

    public static final int ECERRORSTATUSSUBSCR_SUBSCR_SUBSCRIBED = 3800;
    public static final int ECERRORSTATUSSUBSCR_SUBSCR_LISTENER_NULL = 3801;
    public static final int ECERRORSTATUSSUBSCR_UNSUBSCR_UNSUBSCRIBED = 3802;
    public static final int ECERRORSTATUSSUBSCR_UNSUBSCR_LISTENER_NULL = 3803;
    public static final int ECERRORSTATUSSUBSCR_LISTENER_NOTIFIED = 3804;
    public static final int ECERRORSTATUSSUBSCR_REMOTE_CALL_FAIL = 3805;

    public static final int ASPSN_ABNORMAL_REASON_NO_POPUP_INITIATE = 4000;
    public static final int ASPSN_ABNORMAL_REASON_NO_POPUP_TERMINATE = 4100;

    public static final int SAR_NOTIFY_CMD = 4500;
    public static final int SAR_NOTIFY_INVALID_COMMAND = 4501;
    public static final int SAC_ON_SHUTDOWN_ANIM_CANCEL = 4510;
    public static final int SAC_ON_SHUTDOWN_ANIM_REQUEST = 4511;
    public static final int SAP_ON_SHUTDOWN_ANIM_CANCEL_BEGIN_NOTIFY = 4520;
    public static final int SAP_ON_SHUTDOWN_ANIM_CANCEL_FINISH_NOTIFY = 4521;
    public static final int SAP_ON_SHUTDOWN_ANIM_REQUEST_BEGIN_NOTIFY = 4522;
    public static final int SAP_ON_SHUTDOWN_ANIM_REQUEST_FINISH_NOTIFY = 4523;
    public static final int SAP_SUBSCRIBE = 4524;
    public static final int SAP_SUBSCRIBE_ERROR = 4525;
    public static final int SAP_UNSUBSCRIBE = 4526;
    public static final int SAP_UNSUBSCRIBE_ERROR = 4527;

    public static final int FW_SERV_RESTART_SRV_NAME = 4600;
    public static final int FW_SERV_RESTART_BUND_NULL = 4601;

    public static final int SEMA_WAIT_CMS_BEGIN = 4650;
    public static final int SEMA_WAIT_CMS_FINISH = 4651;
    public static final int SEMA_WAIT_CMS_EXCEPTION = 4652;
    public static final int EMA_ESM_GET_SERVICE = 4655;

    public static final int ESMA_ON_FW_SER_RESTARTED = 4700;
    public static final int ESMA_ON_FW_SER_RESTARTED_BINDER_NULL = 4701;
    public static final int ESMA_ON_FW_SER_RESTARTED_BINDER = 4702;
    public static final int ESMA_ON_FW_SER_RESTARTED_UNKNOWN_SERVICE = 4703;

    public static final int VATUL_VCPU_ACTIVATION_TYPE_CHANGE = 4800;

    public static final int CCRM_FW_SERVICE_RESTARTED = 4803;

    public static final int VPSP_FW_SERVICE_RESTARTED = 4804;

    public static final int EIKNR_FW_SERVICE_RESTARTED = 4805;

    public static final int VATP_SUBSCRIBE = 4806;
    public static final int VATP_SUBSCRIBE_FAIL = 4807;

    public static final int LSISP_REMOVE_LOAD_SHED_STATE = 4900;

    public static final int ILPVL_ON_BOOTD_FINISH = 5210;

    public static final int ISSI_SHEL_CALL_IS_READY = 5300;
    public static final int ISSI_SHEL_CALL_IS_READY_ERROR = 5301;

    public static final int ISS_SET_PROPERTY_FAIL = 5305;

    public static final int ISSI_SLFP_NOTIFY_LOGGING_FEASIBILITY = 5310;
    public static final int ISSI_SRCP_NOTIFY_CAMERA_STATUS = 5315;

    public static final int SAPSP_NEW_POPUP_STATUS = 5400;
    public static final int SAPSP_NOTIF_LISTENER_FAIL = 5401;
    public static final int SAPSS_NULL_OBJ_LISTENER_SUBS = 5402;
    public static final int SAPSS_NULL_OBJ_LISTENER_UNSUBS = 5403;
    public static final int SAPSS_REM_CB_CALL_FAIL = 5404;
    public static final int SAPSCPUS_SEND_E_CALL_VCPU_COMMAND = 5405;
    public static final int ISSI_SUBSCR_SECOND_APP_POPUP = 5406;
    public static final int ISSI_UNSUBSCR_SECOND_APP_POPUP = 5407;
    public static final int ISSI_SECOND_APP_POPUP_SUBSCR_NOT_INIT = 5408;
    public static final int ISSI_SECOND_APP_POPUP_CHANGED = 5409;
    public static final int SDTRSP_NEW_POPUP_STATUS = 5410;
    public static final int SDTRSP_NOTIF_LISTENER_FAIL = 5411;
    public static final int SDTRSP_NULL_OBJ_LISTENER_SUBS = 5412;
    public static final int SDTRSP_NULL_OBJ_LISTENER_UNSUBS = 5413;
    public static final int SDTRSP_REM_CB_CALL_FAIL = 5414;
    public static final int ISSI_SUBSCR_SHUTDOWN_TIMER_REQUEST = 5415;
    public static final int ISSI_UNSUBSCR_SHUTDOWN_TIMER_REQUEST = 5416;
    public static final int ISSI_SHUTDOWN_TIMER_REQUEST_SUBSCR_NOT_INIT = 5417;
    public static final int ISSI_SHUTDOWN_TIMER_REQUEST_CHANGED = 5418;
    public static final int SDTRSCPUS_SEND_E_CALL_VCPU_COMMAND = 5419;

    public static final int TFSU_NEW_STATUS = 5500;
    public static final int TFSU_NOTIF_LISTENER_FAIL = 5501;
    public static final int TFSU_SUBSCR_LISTENER_NOTIFIED = 5502;
    public static final int TFSU_SUBSCR_REMOTE_CALL_FAIL = 5503;
    public static final int TFSU_SUBSCR_LISTENER_SUBSCRIBED = 5504;
    public static final int TFSU_SUBSCR_LISTENER_NULL = 5505;
    public static final int TFSU_UNSUBSCR_LISTENER_UNSUBSCRIBED = 5506;
    public static final int TFSU_UNSUBSCR_LISTENER_NULL = 5507;
    public static final int ISSI_SUBSCR_TBM_FOTA_UPD = 5508;
    public static final int ISSI_TBM_FOTA_UPD_SUBSCR_NOT_INIT = 5509;
    public static final int ISSI_UNSUBSCR_TBM_FOTA_UPD = 5510;
    public static final int ISSI_TBM_FOTA_UPDATE_STATUS_CHANGED = 5511;

    public static final int TFPSP_NEW_STATUS = 5520;
    public static final int TFPSP_NOTIF_LISTENER_FAIL = 5521;
    public static final int TFPSS_SUBSCR_LISTENER_NOTIFIED = 5522;
    public static final int TFPSS_SUBSCR_REMOTE_CALL_FAIL = 5523;
    public static final int TFPSS_SUBSCR_LISTENER_SUBSCRIBED = 5524;
    public static final int TFPSS_SUBSCR_LISTENER_NULL = 5525;
    public static final int TFPSS_UNSUBSCR_LISTENER_UNSUBSCRIBED = 5526;
    public static final int TFPSS_UNSUBSCR_LISTENER_NULL = 5527;
    public static final int ISSI_SUBSCR_TBM_FOTA_POPUP = 5528;
    public static final int ISSI_TBM_FOTA_POPUP_SUBSCR_NOT_INIT = 5529;
    public static final int ISSI_UNSUBSCR_TBM_FOTA_POPUP = 5530;
    public static final int ISSI_TBM_FOTA_POPUP_STATUS_CHANGED = 5531;
    public static final int TFPSS_SEND_NEW_STATUS = 5535;

    public static final int UMRP_NOTIFY_NEW_STATUS = 5600;
    public static final int UMUSS_NOTIFY_LISTENER_EXCEPTION = 5601;
    public static final int UMUSS_SUBSCRIBE_LISTENER_EXCEPTION = 5602;
    public static final int UMUSS_UNSUBSCRIBE_LISTENER_EXCEPTION = 5603;
    public static final int ISSI_USB_MAP_CHANGED = 5604;
    public static final int ISSI_USB_MAP_SUBSCRIBED = 5605;
    public static final int ISSI_USB_MAP_UNSUBSCRIBED = 5606;
    public static final int ISSI_USB_MAP_SUBSCRIBED_ERROR = 5607;
    public static final int ISSI_USB_MAP_UNSUBSCRIBED_ERROR = 5608;

    public static final int MSS_NULL_OBJ_LISTENER_SUBS = 5700;
    public static final int MSS_NULL_OBJ_LISTENER_UNSUBS = 5701;
    public static final int MSS_REM_CB_CALL_FAIL = 5702;
    public static final int ISSI_MOTA_STATUS_CHANGED = 5703;
    public static final int ISSI_SUBSCR_MOTA_STATUS = 5704;
    public static final int ISSI_MOTA_STATUS_SUBSCR_NOT_INIT = 5705;
    public static final int ISSI_UNSUBSCR_MOTA_STATUS = 5706;
    public static final int MSP_NEW_MOTA_STATUS = 5707;
    public static final int MSP_NOTIF_LISTENER_FAIL = 5708;

    public static final int GLP_NEW_STATUS = 5800;
    public static final int GLP_NOTIFY_LISTENERS_FAIL = 5801;
    public static final int GLPS_SEND_NEW_STATUS = 5802;
    public static final int ISSI_GEOLOCATION_POPUP_STATUS_CHANGED = 5803;

    public static final int GPBSD_GEOLOCATION_POPUP_STATUS_CHANGED = 5820;
    public static final int GPBSD_SYSTEM_STATE_CHANGED = 5821;
    public static final int GPBSD_BLACK_SCREEN_DISABLED = 5822;

    public static final int SBSD_SPLASH_STATUS_CHANGED = 5825;
    public static final int SBSD_SYSTEM_STATE_CHANGED = 5826;
    public static final int SBSD_BLACK_SCREEN_DISABLED = 5827;

    public static final int RSBSD_SPLASH_STATUS_CHANGED = 5828;
    public static final int RSBSD_BLACK_SCREEN_DISABLED = 5829;

    public static final int EEBSD_ECALL_ERROR_STATUS_CHANGED = 5830;
    public static final int EEBSD_SYSTEM_STATE_CHANGED = 5831;
    public static final int EEBSD_BLACK_SCREEN_DISABLED = 5832;

    public static final int TFPBSD_TBM_FOTA_POPUP_STATUS_CHANGED = 5840;
    public static final int TFPBSD_SYSTEM_STATE_CHANGED = 5841;
    public static final int TFPBSD_BLACK_SCREEN_DISABLED = 5842;

    public static final int ATBSD_ANTITHEFT_STATUS_CHANGED = 5850;
    public static final int ATBSD_BLACK_SCREEN_DISABLED = 5851;

    public static final int EBSD_BLACK_SCREEN_DISABLED = 5872;
    public static final int EBSD_EMERGENCY_STATE_CHANGED = 5873;

    public static final int ISSI_FULL_HMI_DISPLAY_SUBSCR = 5900;
    public static final int ISSI_FULL_HMI_DISPLAY_SUBSCR_ERROR = 5901;
    public static final int ISSI_FULL_HMI_DISPLAY_UNSUBSCR = 5902;
    public static final int ISSI_FULL_HMI_DISPLAY_UNSUBSCR_ERROR = 5903;
    public static final int FULL_HMI_SUBSCR_LISTENER_SUBSCRIBED = 5904;
    public static final int FULL_HMI_SUBSCR_LISTENER_NOTIFIED = 5905;
    public static final int FULL_HMI_SUBSCR_NOTIFY_LISTENER_FAIL = 5906;
    public static final int FULL_HMI_SUBSCR_LISTENER_NULL = 5907;
    public static final int FULL_HMI_SUBSCR_LISTENER_UNSUBSCRIBED = 5908;
    public static final int FULL_HMI_UNSUBSCR_LISTENER_NULL = 5909;
    public static final int FULL_HMI_CONTROLLER_NEW_STATUS = 5910;

    public static final int ISSI_ISM_AVAILABILITY_SUBSCR = 5920;
    public static final int ISSI_ISM_AVAILABILITY_SUBSCR_ERROR = 5921;
    public static final int ISSI_ISM_AVAILABILITY_UNSUBSCR = 5922;
    public static final int ISSI_ISM_AVAILABILITY_UNSUBSCR_ERROR = 5923;
    public static final int ISM_AVAIL_SUBSCR_LISTENER_SUBSCRIBED = 5924;
    public static final int ISM_AVAIL_SUBSCR_LISTENER_NOTIFIED = 5925;
    public static final int ISM_AVAIL_SUBSCR_NOTIFY_LISTENER_FAIL = 5926;
    public static final int ISM_AVAIL_SUBSCR_LISTENER_NULL = 5927;
    public static final int ISM_AVAIL_SUBSCR_LISTENER_UNSUBSCRIBED = 5928;
    public static final int ISM_AVAIL_UNSUBSCR_LISTENER_NULL = 5929;
    public static final int ISM_AVAIL_SUBSCR_NEW_STATUS = 5930;

    public static final int SCCVL_CMD_SENT = 6000;

    public static final int TFUS_SS_NEW_STATUS_SENT = 6100;

    public static final int UMUS_SS_NEW_STATUS_SENT = 6200;

    public static final int MOTAUS_SS_NEW_STATUS_SENT = 6300;

    public static final int ISSI_HMI_LAST_MODE_SUBSCR = 6400;
    public static final int ISSI_HMI_LAST_MODE_UNSUBSCR = 6401;
    public static final int ISSI_HMI_LAST_MODE_SUBSCR_ERROR = 6402;
    public static final int ISSI_HMI_LAST_MODE_UNSUBSCR_ERROR = 6403;

    public static final int HLMRL_NOTIFY_LISTENER_EXCEPTION = 6450;
    public static final int HLMRL_HMI_LAST_MODE_READY = 6451;
    public static final int HLMRL_SUBSCRIPTION_FAILED_LISTENER_IS_NULL = 6452;
    public static final int HLMRL_UNSUBSCRIPTION_FAILED_LISTENER_IS_NULL = 6453;
    public static final int HLMRP_NOTIFY_READY = 6454;
    public static final int HLMRP_NOTIFY_LISTENER_FAIL = 6455;
    public static final int HLMRP_NORMAL_APP_STARTED = 6456;
    public static final int HLMRP_READY_DISPLAY_FULL_HMI = 6457;

    public static final int MSPC_SETTING_PROPERTY = 6500;

    public static final int HVAC_PROCESSOR_NEW_STATUS = 6600;
    public static final int HVAC_SENDER_RECEIVED_NEW_STATUS = 6601;
    public static final int HVAC_PROCESSOR_NOTIFY_LISTENER_FAIL = 6602;
    public static final int ISSI_HVAC_POPUP_STATUS_CHANGED = 6603;

    public static final int SSTFUS_LISTENER_NULL = 6630;
    public static final int SSTFUS_REM_EXC_CALL_FAIL = 6631;

    public static final int SSTTFUS_LISTENER_NULL = 6640;
    public static final int SSTTFUS_REM_EXC_CALL_FAIL = 6641;

    public static final int SSTUMUS_LISTENER_NULL = 6650;
    public static final int SSTUMUS_REM_EXC_CALL_FAIL = 6651;

    public static final int SSTFUP_POWER_BUTTON_PRESSED = 6670;
    public static final int SSTTFUP_POWER_BUTTON_PRESSED = 6671;
    public static final int SSTUMUP_POWER_BUTTON_PRESSED = 6672;

    public static final int ISSI_SUBSCR_SST_FOTA_UPDATE = 6700;
    public static final int ISSI_SST_FOTA_UPDATE_SUBSCR_NOT_INIT = 6701;
    public static final int ISSI_UNSUBSCR_SST_FOTA_UPDATE = 6702;
    public static final int ISSI_SUBSCR_SST_TBM_FOTA_UPDATE = 6703;
    public static final int ISSI_SST_TBM_FOTA_UPDATE_SUBSCR_NOT_INIT = 6704;
    public static final int ISSI_UNSUBSCR_SST_TBM_FOTA_UPDATE = 6705;
    public static final int ISSI_SUBSCR_SST_USB_MAP_UPDATE = 6706;
    public static final int ISSI_SST_USB_MAP_UPDATE_SUBSCR_NOT_INIT = 6707;
    public static final int ISSI_UNSUBSCR_SST_USB_MAP_UPDATE = 6708;

    public static final int ISMSM_TRANSITION_TO = 6800;
    public static final int ISMSM_READY_TO_DISPLAY_FULL_HMI = 6801;
    public static final int ISMSM_SHUTDOWN_SCREEN_DISPLAY_END = 6802;
    public static final int ISMSM_SPLASH_SCREEN_DISPLAY_END = 6803;
    public static final int ISMSM_STARTUP_ANIMATION_DISPLAY_END = 6804;
    public static final int ISMSM_FULL_HMI_DISPLAYED = 6805;
    public static final int ISMSM_BLACK_SCREEN_DISPLAYED = 6806;
    public static final int ISMSM_BLACK_SCREEN_DATE_AND_TIME_DISPLAYED = 6807;
    public static final int ISMSM_APP_START = 6808;
    public static final int ISMSM_APP_RESUME = 6809;
    public static final int ISMSM_APP_RESTART = 6810;
    public static final int ISMSM_APP_STOP = 6811;
    public static final int ISMSM_ANTITHEFT_USER_STATUS_CHANGED = 6812;
    public static final int ISMSM_SYSTEM_STATE_CHANGED = 6813;
    public static final int ISMSM_BOOTD_FINISHED = 6814;
    public static final int ISMSM_DRIVER_DOOR_STATUS_CHANGED = 6815;
    public static final int ISMSM_SHOW_BLACK_SCREEN = 6816;
    public static final int ISMSM_VCPU_ACTIVATION_TYPE_CHANGED = 6817;
    public static final int ISMSM_HIDE_BLACK_SCREEN = 6818;
    public static final int ISMSM_REMOVE_BLACK_SCREEN = 6819;

    public static final int STE_EXCEPTION = 6850;

    public static final int EASS_LISTENER_NULL = 6900;
    public static final int EASS_REM_EXC_CALL_FAIL = 6901;
    public static final int ISSI_SUBSCR_EMERGENCY_AUDIO_STATUS = 6902;
    public static final int ISSI_UNSUBSCR_EMERGENCY_AUDIO_STATUS = 6903;
    public static final int ISSI_EMERGENCY_AUDIO_STATUS_SUBSCR_NOT_INIT = 6904;
    public static final int ISSI_DISCLAIMER_DISPLAYED = 6905;

    public static final int EASP_NEW_E_CALL_INFO_STATUS = 6910;
    public static final int EASP_NEW_A_CALL_INFO_STATUS = 6911;
    public static final int EASP_NEW_EMERGENCY_AUDIO_STATUS = 6912;

    public static final int EASNR_NOTIFY_CMD = 6920;

    public static final int HMIEP_DISCLAIMER_IS_DISPLAYED = 6930;

    public static final int DSNP_DRIVER_DOOR_STATUS = 7000;
    public static final int DSNP_SUBSCRIBE = 7001;
    public static final int DSNP_SUBSCRIBE_FAIL = 7002;
    public static final int DSCP_DRIVER_DOOR_STATUS = 7003;

    public static final int FUSP_APP_STOP = 7010;
    public static final int TFSU_APP_STOP = 7011;
    public static final int UMRP_APP_STOP = 7012;
    public static final int MSP_APP_STOP = 7013;
    public static final int SDTRSP_APP_STOP = 7014;
    public static final int SAPSP_APP_STOP = 7015;

    public static final int PKPER_NOTIFY_CMD = 7030;
    public static final int PKPEP_POWER_KEY_PRESS = 7031;
    public static final int PKPEP_NOTIFY_LISTENER_FAIL = 7032;
    public static final int TLAMR_START_TIMER = 7033;
    public static final int TLAMR_RESET_TIMER = 7034;

    public static final int SSTSAPRP_POWER_BUTTON_PRESSED_OR_DOOR_OPENED_IN_TIMED = 7050;
    public static final int SSTSAPRS_LISTENER_NULL = 7051;
    public static final int SSTSAPRS_REM_EXC_CALL_FAIL = 7052;
    public static final int ISSI_SUBSCR_SST_SECOND_APP_POPUP_REQUEST = 7053;
    public static final int ISSI_UNSUBSCR_SST_SECOND_APP_POPUP_REQUEST = 7054;
    public static final int ISSI_SST_SECOND_APP_POPUP_REQUEST_SUBSCR_NOT_INIT = 7055;

    public static final int LOGDOG_SNAPSHOT_ADP_BACKUP_EVENT_LOG = 7071;

    public static final int ISMS_CONNECT_TO_LCDSTATUSDAEMON_REMOTE_EXCEPTION = 7100;
    public static final int ISMS_CONNECT_TO_LCDSTATUSDAEMON_NULL = 7101;
    public static final int ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUCCESS = 7102;
    public static final int ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_REMOTE_EXCEPTION = 7103;
    public static final int ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE = 7104;
    public static final int ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_UNAVAILABLE = 7105;

    public static final int LEL_ON_STATUS_CHANGED_ERROR = 7110;
    public static final int LEL_ON_STATUS_CHANGED = 7111;

    static final Map<Integer, String> MESSAGES = new HashMap<>();

    public static void logException(int logId, Exception e) {
        MLog.w(ISM_FUNCTION_ID, logId, e.getMessage() != null ? e.getMessage() : e.toString());
    }

    public static void logThrowable(int logId, Throwable e) {
        MLog.e(ISM_FUNCTION_ID, logId, e.getMessage() != null ? e.getMessage() : e.toString());
    }

    static {
        MESSAGES.put(ISS_CONN_TO_ESM, "ISM. InfotainmentStateService. Connected to ESM");
        MESSAGES.put(ISS_ESM_BINDER_NULL, "ISM. InfotainmentStateService. ESM Binder is null");
        MESSAGES.put(ISS_ESM_DISCONNECT, "ISM. InfotainmentStateService. Disconnected from ESM");
        MESSAGES.put(ISS_ON_CREATE, "ISM. InfotainmentStateService. onCreate");
        MESSAGES.put(ISS_ON_DESTROY, "ISM. InfotainmentStateService. onDestroy");
        MESSAGES.put(ISS_BIND_TO_ESM, "ISM. InfotainmentStateService. Binding to ESM");
        MESSAGES.put(
                ISS_PERF_VCPU_SUBSCR,
                "ISM. InfotainmentStateService. Perform the V-CPU " + "subscription");
        MESSAGES.put(ISS_SUBSCR_INIT, "ISM. InfotainmentStateService. " + "Subscription is built");

        MESSAGES.put(
                ISSI_DEVICE_MIRRORING_PROCESSOR_NULL,
                "ISM. InfotainmentStateServiceImpl. "
                        + "DeviceMirroringRunningStateProcessor not initialized yet");
        MESSAGES.put(
                ISSI_AUDIO_MODE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl."
                        + " Audio mode subscription not initialized yet");
        MESSAGES.put(
                ISSI_AVAIL_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Availability subscription not initialized yet");
        MESSAGES.put(
                ISSI_INFO_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl."
                        + " Infotainment state subscription not initialized yet");
        MESSAGES.put(
                ISSI_SYS_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl."
                        + " System state subscription not initialized yet");

        MESSAGES.put(
                CPUH_SYS_STATE_SUBSCR_NOT_INIT,
                "ISM. CpuCommandHandler. Received " + "from V-CPU: Command %s");
        MESSAGES.put(
                CPUH_INV_CMD_RECV,
                "ISM. CpuCommandHandler. Received Invalid command" + " from CpuComm %s");

        MESSAGES.put(
                ASNP_NEW_ABNORM_STATUS,
                "ISM. AbnormalStatusNotificationProcessor." + " New abnormal status. Status: %s");

        MESSAGES.put(
                CMA_CONN_MGR_RES,
                "ISM. ConnectionManagerAdapter. Connection " + "manager result: %d");
        MESSAGES.put(
                CMA_CONN_MGR_RADIO_ON,
                "ISM. ConnectionManagerAdapter. Request " + "ConnectionManager to turn on BT/WiFi");
        MESSAGES.put(
                CMA_CONN_MGR_RADIO_OFF,
                "ISM. ConnectionManagerAdapter. Request "
                        + "ConnectionManager to turn off BT/WiFi.");
        MESSAGES.put(
                CMA_CONN_MGR_BT_OFF,
                "ISM. ConnectionManagerAdapter. Request "
                        + "ConnectionManager to turn off Bluetooth.");

        MESSAGES.put(
                CMA_CONN_SET_MANAGER,
                "ISM. ConnectionManagerAdapter. Setting CMS manager"
                        + " instance, wireless state is: %s");
        MESSAGES.put(
                CMA_CONN_RADIO_ON_CMS_NULL,
                "ISM. ConnectionManagerAdapter. Turn on" + " wireless, but CMS manager is null");
        MESSAGES.put(
                CMA_CONN_RADIO_OFF_CMS_NULL,
                "ISM. ConnectionManagerAdapter. Turn off" + " wireless, but CMS manager is null");
        MESSAGES.put(
                CMA_CONN_STATE_CHANGED, "ISM. ConnectionManagerAdapter. State changed" + " to %s");
        MESSAGES.put(
                CMA_FW_SERVICE_RESTARTED,
                "ISM. ConnectionManagerAdapter. " + "onFwServiceRestarted(). Current state is %s");
        MESSAGES.put(
                CMA_CMS_IS_NULL,
                "ISM. ConnectionManagerAdapter. "
                        + "CMS manager is null. Current state is not notified");
        MESSAGES.put(
                CMA_APP_START,
                "ISM. ConnectionManagerAdapter. " + "APP_START received. Current state is %s");
        MESSAGES.put(
                CMA_APP_RESUME,
                "ISM. ConnectionManagerAdapter. " + "APP_RESUME received. Current state is %s");
        MESSAGES.put(
                CMA_APP_RESTART,
                "ISM. ConnectionManagerAdapter. " + "APP_RESTART received. Current state is %s");
        MESSAGES.put(
                CMA_CONN_BT_OFF_CMS_NULL,
                "ISM. ConnectionManagerAdapter. Turn off" + " bluetooth, but CMS manager is null");
        MESSAGES.put(
                CMA_WIRELESS_DISABLE_CMS_NULL,
                "ISM. ConnectionManagerAdapter. " + "Enable Off Mode, but CMS manager is null");
        MESSAGES.put(
                CMA_WIRELESS_ENABLE_CMS_NULL,
                "ISM. ConnectionManagerAdapter. " + "Disable Off Mode, but CMS manager is null");
        MESSAGES.put(
                CMA_CONN_MGR_FORCE_WIRELESS_DISABLE,
                "ISM. ConnectionManagerAdapter. " + "forceWirelessDisable");
        MESSAGES.put(
                CMA_CONN_MGR_FORCE_WIRELESS_ENABLE,
                "ISM. ConnectionManagerAdapter. " + "forceWirelessEnable");
        MESSAGES.put(
                CMA_CONN_MGR_DISABLE_OFF_MODE,
                "ISM. ConnectionManagerAdapter. Request "
                        + "ConnectionManager to disable 'Off mode'");
        MESSAGES.put(
                CMA_CONN_MGR_ENABLE_OFF_MODE,
                "ISM. ConnectionManagerAdapter. Request "
                        + "ConnectionManager to enable 'Off mode'");
        MESSAGES.put(
                CMA_CONN_MGR_OFF_MODE_RES,
                "ISM. ConnectionManagerAdapter. Connection " + "manager 'Off mode' result: %s");
        MESSAGES.put(
                CMA_CONN_MGR_OFF_MODE_RES_EXC,
                "ISM. ConnectionManagerAdapter. " + "Failed to convert 'Off mode' result. %s");
        MESSAGES.put(CMA_CONN_MGR_GET_OFF_MODE, "ISM. ConnectionManagerAdapter. Get 'Off mode'");
        MESSAGES.put(
                CMA_CONN_MGR_OFF_MODE_STATE,
                "ISM. ConnectionManagerAdapter. " + "Current 'Off mode' value: %s");
        MESSAGES.put(
                CMA_CONN_MGR_OFF_MODE_NULL,
                "ISM. ConnectionManagerAdapter. " + "'Off mode' is null");
        MESSAGES.put(
                CMA_OFF_MODE_ALREADY_ENABLED,
                "ISM. ConnectionManagerAdapter. " + "Off Mode already enabled");
        MESSAGES.put(
                CMA_OFF_MODE_ALREADY_DISABLED,
                "ISM. ConnectionManagerAdapter. " + "Off Mode already disabled");

        MESSAGES.put(AMP_NEW_AU_MODE, "ISM. AudioModeProcessor. New audio mode: %s");

        MESSAGES.put(
                AMS_LISTENER_NULL,
                "ISM. AudioModeSubscription. Listener in " + "subscription is null");
        MESSAGES.put(
                AMS_REM_EXC_CALL_FAIL,
                "ISM. AudioModeSubscription. Problem calling" + " remote exception. Skipping: %s");

        MESSAGES.put(ATP_NEW_RADIO_STATE, "ISM. AvailabilityTypeProcessor. New BT/WiFi state: %s");
        MESSAGES.put(ATP_NEW_USER_STATE, "ISM. AvailabilityTypeProcessor. New user state: %s");
        MESSAGES.put(ATP_AVAIL_OFF, "ISM. AvailabilityTypeProcessor. Availability is OFF");
        MESSAGES.put(ATP_AVAIL_ON, "ISM. AvailabilityTypeProcessor. Availability is ON");

        MESSAGES.put(
                AVS_NULL_OBJ_LISTENER_SUBS,
                "ISM. AvailabilityStateSubscription. Got"
                        + " null object instead of listener in subscription!");
        MESSAGES.put(
                AVS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. AvailabilityStateSubscription."
                        + " Got null object instead of listener in unsubscription!");
        MESSAGES.put(
                AVS_REM_CB_CALL_FAIL,
                "ISM. AvailabilityStateSubscription. Problem "
                        + "calling remote callback. Skipping. %s");

        MESSAGES.put(
                ISP_NEW_INFO_STATE,
                "ISM. InfotainmentStateProcessor. New infotainment " + "state: %s");

        MESSAGES.put(
                ISB_LISTENER_SUB_NULL,
                "ISM. InfotainmentStateSubscription. Listener" + " in subscription is null");
        MESSAGES.put(
                ISB_LISTENER_UNSUB_NULL,
                "ISM. InfotainmentStateSubscription. Listener" + " in unsubscription is null");
        MESSAGES.put(
                ISB_REM_EXC_CALL_FAIL,
                "ISM. InfotainmentStateSubscription. Problem "
                        + "calling remote exception. Skipping: %s");

        MESSAGES.put(
                SSP_NEW_SYS_STATE,
                "ISM. SystemStateNotificationProcessor. New system" + " state: %s");

        MESSAGES.put(
                SSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. SystemStateSubscription. Got null "
                        + "object instead of listener in subscription!");
        MESSAGES.put(
                SSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. SystemStateSubscription. Got null "
                        + "object instead of listener in unsubscription!");
        MESSAGES.put(
                SSS_REM_CB_CALL_FAIL,
                "ISM. SystemStateSubscription. Problem calling " + "remote callback. Skipping. %s");

        MESSAGES.put(POPUP_SHOW_FAILED, "ISM. PopupServiceNotificator. Show popup failed: %s");

        MESSAGES.put(PDS_NEW_SYS_STATE, "ISM. PhoneDisplayStateProcessor. New system state: %s");

        MESSAGES.put(
                PDS_NULL_OBJ_LISTENER_SUBS,
                "ISM. PhoneDisplayStateSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                PDS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. PhoneDisplayStateSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                PDS_REM_CB_CALL_FAIL,
                "ISM. PhoneDisplayStateSubscription. "
                        + "Problem calling remote callback. Skipping. %s");

        MESSAGES.put(
                FUSP_NEW_FU_STATE, "ISM. FotaUpdateStateProcessor. " + "New FOTA update state: %s");
        MESSAGES.put(
                FUSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. FotaUpdateStateSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                FUSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. FotaUpdateStateSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                FUSS_REM_CB_CALL_FAIL,
                "ISM. FotaUpdateStateSubscription. "
                        + "Problem calling remote callback. Skipping. %s");

        MESSAGES.put(
                PCSP_NOTIF_LISTENER_NULL, "ISM. PhoneCallStateProcessor. " + "Listener is null.");
        MESSAGES.put(
                PCSP_NOTIF_STATE_OK,
                "ISM. PhoneCallStateProcessor. EPhoneCallState " + "successfully processed: %s");

        MESSAGES.put(
                PCSS_NOTIF_SUBS_NULL,
                "ISM. PhoneCallStateSubscription. Listener null " + "in subscription.");
        MESSAGES.put(
                PCSS_NOTIF_UNSUBS_NULL,
                "ISM. PhoneCallStateSubscription. Listener null " + "in unsubscription.");
        MESSAGES.put(
                PCSS_NOTIF_REMOTE_FAIL,
                "ISM. PhoneCallStateSubscription. " + "RemoteException in notifyListener: %s");

        MESSAGES.put(
                PCSNP_NOTIF_LISTENER_NULL,
                "ISM. PhoneCallStateNotificationProcessor. " + "Listener is null.");
        MESSAGES.put(
                PCSNP_NOTIF_STATE_OK,
                "ISM. PhoneCallStateNotificationProcessor. "
                        + "EPhoneCallState successfully processed: %s");

        MESSAGES.put(IC_ON_IGNITION, "ISM. IgnitionCounter. Ignition count: %s");
        MESSAGES.put(
                ICVL_IGNITION_CYCLE_NUMBER,
                "ISM. IgnitionControlVpsListener. " + "Ignition count: %s");
        MESSAGES.put(IC_RESET_IGN_COUNTER, "ISM. IgnitionCounter. Reset ignition counter");

        MESSAGES.put(
                ANR_USER_SYSTEM_MISMATCH,
                "ISM. SystemStateNewReceiver. " + "User status and system state don't match: %s");
        MESSAGES.put(CCA_SEND_CPU_COMMAND, "ISM. CpuComAdapter. Send Cpu Command %s");

        MESSAGES.put(
                RCDS_NOTIF_LISTENER_NULL, "ISM. RearCameraDisplayState. " + "Listener is null.");
        MESSAGES.put(
                RCDS_NOTIF_STATE_OK,
                "ISM. RearCameraDisplayState. ERearCameraDisplayState "
                        + "successfully processed: %s");

        MESSAGES.put(
                RCDSS_NOTIF_SUBS_NULL,
                "ISM. RearCameraDisplayStateSubscription. Listener " + "null in subscription.");
        MESSAGES.put(
                RCDSS_NOTIF_UNSUBS_NULL,
                "ISM. RearCameraDisplayStateSubscription. Listener " + "null in unsubscription.");
        MESSAGES.put(
                RCDSS_NOTIF_REMOTE_FAIL,
                "ISM. RearCameraDisplayStateSubscription. "
                        + "RemoteException in notifyListener: %s");

        MESSAGES.put(
                RCDS_NOTIF_LISTENER_FAIL,
                "ISM. RearCameraDisplayState. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                RCDS_VCPU_NOTIF_STATE_OK,
                "ISM. RearCameraDisplayState. "
                        + "Notification from VCPU processed. ERearCameraDisplayState: %s");
        MESSAGES.put(
                RCDS_RESET_CAMERA_STATE_APP_STOP,
                "ISM. RearCameraDisplayState. " + "AppStop. Set Rear Camera display state to %s");

        MESSAGES.put(
                SPOP_ON_SYS_PWR_OFF_RES,
                "ISM. SystemPowerOffPopupProcessor. Power off " + "popup result: %s");

        MESSAGES.put(
                SOTS_ON_SWITCH_OFF_T_OUT,
                "ISM. SwitchOffTimeoutSettingProcessor. " + "Timeout value: %s");
        MESSAGES.put(
                SOTS_ON_SWITCH_OFF_T_OUT_VALUE,
                "ISM. SwitchOffTimeoutSettingProcessor. " + "Timeout value: %d");
        MESSAGES.put(
                SOTS_ON_SWITCH_OFF_T_OUT_VALUE_WRONG_VALUE,
                "ISM. SwitchOffTimeoutSettingProcessor. " + "Notification FAILED: %s");

        MESSAGES.put(
                LFP_LOGGING_FEASIBILITY_CHANGED,
                "ISM. LoggingFeasibilityProcessor. " + "Logging feasibility status changed: %s");
        MESSAGES.put(
                LFP_NOTIFY_LISTENER_FAIL,
                "ISM. LoggingFeasibilityProcessor. " + "Exception while notifying listener: %s");

        MESSAGES.put(
                VUSP_NOTIF_LISTENER_FAIL,
                "ISM. VcpuUpdateStateProcessor. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                VUSP_NOTIF_STATE_OK,
                "ISM. VcpuUpdateStateProcessor. EVcpuUpdateState " + "successfully processed: %s");
        MESSAGES.put(
                VUSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. VcpuUpdateStateSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                VUSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. VcpuUpdateStateSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                VUSS_REM_CB_CALL_FAIL,
                "ISM. VcpuUpdateStateSubscription. "
                        + "Problem calling remote callback. Skipping. %s");

        MESSAGES.put(
                OLSP_NOTIF_LISTENER_FAIL,
                "ISM. OtaLockStateProcessor. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                OLSP_NEW_OTA_LOCK_STATE,
                "ISM. OtaLockStateProcessor. OTA lock state " + "changed: %s");
        MESSAGES.put(
                OLSP_NEW_CONFIG_OTA_LOCK_STATE,
                "ISM. OtaLockStateProcessor. OTA lock state " + "read from config: %s");
        MESSAGES.put(
                OLSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. OtaLockStateSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                OLSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. OtaLockStateSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                OLSS_REM_CB_CALL_FAIL,
                "ISM. OtaLockStateSubscription. "
                        + "Problem calling remote callback. Skipping. %s");
        MESSAGES.put(
                OLVCPUS_SEND_OTA_LOCK_VCPU_COMMAND,
                "ISM. OtaLockStateCpuComSender. " + "Send OTA lock status to V-CPU: %s");

        MESSAGES.put(
                OLPVPSL_READ_OTA_LOCK_ON,
                "ISM. OtaLockProcessorVpsListener. " + "Read OTA lock status ON from config");
        MESSAGES.put(
                OLSS_WRITE_OTA_LOCK,
                "ISM. OtaLockStateSaver. " + "Write OTA lock status to config: %s");

        MESSAGES.put(
                SRP_CREATE_SELF_REBOOT_PROCESSOR,
                "ISM. SelfRebootProcessor. Creating " + "self-reboot processor");
        MESSAGES.put(
                SRP_READ_TIMER_LIMIT_FROM_CONFIG,
                "ISM. SelfRebootProcessor. Read timer" + " limit from config");
        MESSAGES.put(SRP_TIMER_LIMIT_VALUE, "ISM. SelfRebootProcessor. Timer limit: %s");
        MESSAGES.put(
                SRP_TIMER_COUNTING_ENABLED,
                "ISM. SelfRebootProcessor. Timer counting" + " enabled: %s");
        MESSAGES.put(
                SRP_SELF_REBOOT_REQUIRED, "ISM. SelfRebootProcessor. Self-reboot is" + " needed");
        MESSAGES.put(
                SRP_SELF_REBOOT_NO_REACHED,
                "ISM. SelfRebootProcessor. To early for" + " self-reboot");
        MESSAGES.put(
                SRP_SEND_SELF_REBOOT_VCPU_COMMAND,
                "ISM. SelfRebootProcessor. Send " + "self-reboot V-CPU command");
        MESSAGES.put(SRP_SAVE_UPTIME, "ISM. SelfRebootProcessor. Save current uptime: %s");

        MESSAGES.put(
                VCA_FAILED_READ_SELF_REBOOT_PROPERTY,
                "ISM. VehicleConfigAdapter. Failed" + " to read self-reboot limit property");

        MESSAGES.put(
                ASNTF_START_WAITING,
                "ISM. AllServicesStartedNotifier. " + "Start waiting for AllServicesStarted");
        MESSAGES.put(
                ASNTF_FW_SERVICES_STARTED_WAITING,
                "ISM. AllServicesStartedNotifier. "
                        + "Waiting until all Normal FW services started");
        MESSAGES.put(
                ASNTF_FW_SERVICES_STARTED_DELAY_FAILED,
                "ISM. AllServicesStartedNotifier. "
                        + "Waiting for Normal FW services: delay failed: %s");
        MESSAGES.put(
                ASNTF_APP_SERVICES_STARTED_WAITING,
                "ISM. AllServicesStartedNotifier. "
                        + "Waiting until all Normal App services started");
        MESSAGES.put(
                ASNTF_APP_SERVICES_STARTED_DELAY_FAILED,
                "ISM. AllServicesStartedNotifier. "
                        + "Waiting for Normal App services: delay failed: %s");
        MESSAGES.put(
                ASNTF_WAITING_ALL_SERVICES_REMOTE_EXCEPTION,
                "ISM. AllServicesStartedNotifier. " + "Waiting for all services failed: %s");

        MESSAGES.put(
                ASNTF_FW_SERVICES_STARTED,
                "ISM. AllServicesStartedNotifier. " + "All Normal FW services were started");
        MESSAGES.put(
                ASNTF_APP_SERVICES_STARTED,
                "ISM. AllServicesStartedNotifier. " + "All Normal App services were started");

        MESSAGES.put(
                CPUS_REGISTER_LISTENERS,
                "ISM. CpuCommSubscription. " + "Register CPU commands listeners");
        MESSAGES.put(
                CPUS_UNREGISTER_LISTENERS,
                "ISM. CpuCommSubscription. " + "Unregister CPU commands listeners");

        MESSAGES.put(
                ISSI_LOCK_API_CALL,
                "ISM. InfotainmentStateServiceImpl. " + "API processing suspended in APP_STOP");
        MESSAGES.put(
                ISSI_UNLOCK_API_CALL,
                "ISM. InfotainmentStateServiceImpl. " + "API processing restored");
        MESSAGES.put(
                ISSI_API_CALL_DISABLED,
                "ISM. InfotainmentStateServiceImpl. " + "API call ignored in APP_STOP state: %s");
        MESSAGES.put(
                ISSI_SUBSCRIBE_IN_APP_STOP,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe a listener in APP_STOP state: %s");
        MESSAGES.put(
                ISSI_ISM_LOCK_LISTENER_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. " + "ISM lock listener not initialized yet");
        MESSAGES.put(
                ISSI_VCPU_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "V-CPU update state subscription not initialized yet");
        MESSAGES.put(
                ISSI_OTA_LOCK_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "OTA Lock state subscription not initialized yet");
        MESSAGES.put(
                ISSI_FOTA_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "FOTA update state subscription not initialized yet");
        MESSAGES.put(
                ISSI_PHONE_CALL_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Phone call state subscription not initialized yet");
        MESSAGES.put(
                ISSI_PHONE_DISP_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Phone display state subscription not initialized yet");
        MESSAGES.put(
                ISSI_REAR_CAM_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Rear camera display state subscription not initialized yet");
        MESSAGES.put(
                ISSI_SYS_POWER_OFF_STATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "System power off state subscription not initialized yet");
        MESSAGES.put(
                ISSI_E_CALL_STATUS_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "E-Call status subscription not initialized yet");
        MESSAGES.put(
                ISSI_A_CALL_STATUS_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "A-Call status subscription not initialized yet");
        MESSAGES.put(
                ISSI_SYSTEM_UI_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "SystemUIWindows subscription not initialized yet");
        MESSAGES.put(
                ISSI_ABN_DISP_TEMP_POPUP_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Abnormal display temperature popup subscription not initialized yet");

        MESSAGES.put(
                ISSI_SUBSCR_RADIO_OFF_DELAY,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe Radio Off Delay called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_RADIO_OFF_DELAY,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe Radio Off Delay called from: %s");
        MESSAGES.put(
                ISSI_RADIO_OFF_DELAY_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Radio Off Delay subscription not initialized yet");
        MESSAGES.put(
                ISSI_SUBSCR_AUDIO_MODE,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe audio mode called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_AUDIO_MODE,
                "ISM. InfotainmentStateServiceImpl. " + "Unsubscribe audio mode called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_AVAIL,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe availability called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_AVAIL,
                "ISM. InfotainmentStateServiceImpl. " + "Unsubscribe availability called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_INFO_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe infotainment state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_INFO_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe infotainment state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_SYS_STATE,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe system state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_SYS_STATE,
                "ISM. InfotainmentStateServiceImpl. " + "Unsubscribe system state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_VCPU_UPDATE_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe V-CPU update state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_VCPU_UPDATE_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe V-CPU update state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_OTA_LOCK_STATE,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe OTA lock state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_OTA_LOCK_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe OTA lock state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_FOTA_UPDATE_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe FOTA update state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_FOTA_UPDATE_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe FOTA update state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_PHONE_CALL_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe phone call state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_PHONE_CALL_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe phone call state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_PHONE_DISP_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe phone display state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_PHONE_DISP_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe phone display state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_REAR_CAMERA_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe rear camera display state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_REAR_CAMERA_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe rear camera display state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_SYS_POWER_OFF_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe system power off state called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_SYS_POWER_OFF_STATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe system power off state called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_E_CALL_STATUS,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe E-Call status called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_E_CALL_STATUS,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe E-Call status called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_A_CALL_STATUS,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe A-Call status called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_A_CALL_STATUS,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe A-Call status called from: %s");
        MESSAGES.put(
                ISSI_SUBSCR_SYSTEM_UI,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe SystemUIWindows called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_SYSTEM_UI,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe SystemUIWindows called from: %s");

        MESSAGES.put(
                ISSI_FOTA_UPDATE_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "FOTA update state changed to %s");
        MESSAGES.put(
                ISSI_OTA_LOCK_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "OTA lock state changed to %s");
        MESSAGES.put(
                ISSI_VCPU_UPDATE_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "V-CPU update state changed to %s");
        MESSAGES.put(
                ISSI_PHONE_CALL_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Phone call state changed to %s");
        MESSAGES.put(
                ISSI_PHONE_DISPLAY_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Phone display state changed to %s");
        MESSAGES.put(
                ISSI_SYS_POWER_OFF_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "System power off state changed to %s");
        MESSAGES.put(
                ISSI_REAR_CAMERA_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Rear camera display state changed to %s");
        MESSAGES.put(
                ISSI_SPLASH_DISPLAY_END,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Splash screen display end. Called from: %s");
        MESSAGES.put(
                ISSI_SWITCH_OFF_TIMEOUT_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Switch off timeout changed to %s");
        MESSAGES.put(
                ISSI_SWITCH_OFF_DOOR_MODE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Switch off door mode changed to %s");
        MESSAGES.put(
                ISSI_AUTO_SWITCH_ON_MODE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Auto switch on mode changed to %s");
        MESSAGES.put(
                ISSI_BLACK_SCREEN_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Black screen state changed to %s");
        MESSAGES.put(
                ISSI_DEVICE_MIRRORING_STATE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Device mirroring is %s");
        MESSAGES.put(
                ISSI_E_CALL_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "E-Call status changed to %s");
        MESSAGES.put(
                ISSI_A_CALL_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "A-Call status changed to %s");
        MESSAGES.put(
                ISSI_SWITCH_OFF_TIMEOUT_VALUE_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Switch off timeout changed to %s");

        MESSAGES.put(
                ISSI_SUBSCR_E_CALL_ERROR_STATUS,
                "ISM. InfotainmentStateServiceImpl. Subscribe E-Call Error status called from: %s");
        MESSAGES.put(
                ISSI_E_CALL_ERROR_STATUS_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. E-Call Error status subscription not ready");
        MESSAGES.put(
                ISSI_UNSUBSCR_E_CALL_ERROR_STATUS,
                "ISM. InfotainmentStateServiceImpl. Unsubscribe E-Call Error status called from: %s");
        MESSAGES.put(
                ISSI_E_CALL_ERROR_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl. E-Call Error status changed to %s");

        MESSAGES.put(
                ISP_ON_INFO_STATE,
                "ISM. InfotainmentStateProcessor. Following states are" + " active: %s");
        MESSAGES.put(
                ISP_ADD_INFOTAINMENT_STATE,
                "ISM. InfotainmentStateProcessor. Infotainment"
                        + " state added to active list: %s");
        MESSAGES.put(
                ISP_REMOVE_INFOTAINMENT_STATE,
                "ISM. InfotainmentStateProcessor."
                        + " Infotainment state removed from active list: %s");

        MESSAGES.put(
                HMCS_SEND_DISPLAY_STATUS_COMMAND,
                "ISM. HmiModeCommandSender. " + "Send black screen status to V-CPU: %s");
        MESSAGES.put(
                HMCS_SEND_SHUTDOWN_ANIMATION_COMMAND,
                "ISM. HmiModeCommandSender. " + "Send shutdown animation status to V-CPU: %s");
        MESSAGES.put(
                HMCS_SEND_SPLASH_COMMAND,
                "ISM. HmiModeCommandSender. " + "Send splash status ON to V-CPU");
        MESSAGES.put(
                HDMC_BLACK_SCREEN_NOT_SET,
                "ISM. HmiDisplayModeController. "
                        + "blackScreenIsDisplayed() notification is not processed! Black Screen was not set");
        MESSAGES.put(
                HDMC_SHUTDOWN_ANIMATION_NOT_SET,
                "ISM. HmiDisplayModeController. "
                        + "shutdownScreenDisplayEnd() notification is not processed! "
                        + "Shutdown animation was not requested");
        MESSAGES.put(HDMC_TURN_BACKLIGHT_ON, "ISM. HmiDisplayModeController. Turn Backlight ON");

        MESSAGES.put(
                ISSI_BLACK_SCREEN_DISPLAYED,
                "ISM. InfotainmentStateServiceImpl. " + "Black screen displayed. Called from: %s");
        MESSAGES.put(
                ISSI_FULL_HMI_DISPLAYED,
                "ISM. InfotainmentStateServiceImpl. " + "Full HMI displayed. Called from: %s");
        MESSAGES.put(
                ISSI_READY_TO_DISPLAY_FULL_HMI,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Ready to display full HMI. Called from: %s");
        MESSAGES.put(
                ISSI_SHUTDOWN_SCREEN_DISPLAY_END,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Shutdown screen display end. Called from: %s");
        MESSAGES.put(
                ISSI_BLACK_SCREEN_DATE_TIME_DISPLAYED,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Black screen with Date and Time displayed. Called from: %s");
        MESSAGES.put(
                ISSI_DISCLAIMER_DISPLAYED,
                "ISM. InfotainmentStateServiceImpl. " + "Disclaimer displayed. Called from: %s");

        MESSAGES.put(
                ISSI_LOGGING_FEASIBILITY_CHANGED,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Logging combination feasibility changed to %s");

        MESSAGES.put(
                ISSI_STARTUP_ANIMATION_DISPLAY_END,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Startup animation display end. Called from: %s");
        MESSAGES.put(
                ISSI_SCREEN_OFF_DISPLAYED,
                "ISM. InfotainmentStateServiceImpl. " + "Screen Off displayed. Called from: %s");

        MESSAGES.put(
                ISSI_SUBSCR_ABN_DISP_TEMP_POPUP,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe Abnormal display temperature popup status called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_ABN_DISP_TEMP_POPUP,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe Abnormal display temperature popup status called from: %s");

        MESSAGES.put(
                ECVCPUS_SEND_E_CALL_VCPU_COMMAND,
                "ISM. ECallStatusCpuComSender. " + "Send E-Call status to V-CPU: %s");
        MESSAGES.put(
                ECSP_NEW_ECALL_STATUS, "ISM. ECallStatusProcessor. " + "New E-Call status: %s");
        MESSAGES.put(
                ECSP_NOTIF_LISTENER_FAIL,
                "ISM. ECallStatusProcessor. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                ECSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. ECallStatusSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                ECSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. ECallStatusSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                ECSS_REM_CB_CALL_FAIL,
                "ISM. ECallStatusSubscription. " + "Problem calling remote callback. Skipping. %s");

        MESSAGES.put(
                ACVCPUS_SEND_A_CALL_VCPU_COMMAND,
                "ISM. ACallStatusCpuComSender. " + "Send A-Call status to V-CPU: %s");
        MESSAGES.put(
                ACSP_NEW_ACALL_STATUS, "ISM. ACallStatusProcessor. " + "New A-Call status: %s");
        MESSAGES.put(
                ACSP_NOTIF_LISTENER_FAIL,
                "ISM. ACallStatusProcessor. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                ACSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. ACallStatusSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                ACSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. ACallStatusSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                ACSS_REM_CB_CALL_FAIL,
                "ISM. ACallStatusSubscription. " + "Problem calling remote callback. Skipping. %s");

        MESSAGES.put(
                HAS_NULL_OBJ_LISTENER_SUBS,
                "ISM. SystemUIWindowsSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                HAS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. SystemUIWindowsSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                HAS_REM_CB_SHOW_HMI_FAIL,
                "ISM. SystemUIWindowsSubscription. "
                        + "Problem calling 'changeHmiMode' remote callback. Skipping. %s");

        MESSAGES.put(
                ADTPS_NULL_OBJ_LISTENER_SUBS,
                "ISM. AbnormalDisplayTempPopupSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                ADTPS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. AbnormalDisplayTempPopupSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                ADTPS_REM_CB_SHOW_ABNORMAL_FAIL,
                "ISM. AbnormalDisplayTempPopupSubscription. "
                        + "Problem calling 'showAbnormalDisplayTemperaturePopup' callback. Skipping. %s");
        MESSAGES.put(
                ADTPS_DISPLAY_ABNORMAL_STATUS_CHANGING,
                "ISM. AbnormalDisplayTempPopupSubscription. "
                        + "Display Abnormal Temperature status changed: %s");

        MESSAGES.put(
                RODS_NULL_OBJ_LISTENER_SUBS,
                "ISM. RadioOffDelaySubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                RODS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. RadioOffDelaySubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                RODS_REM_CB_CALL_FAIL,
                "ISM. RadioOffDelaySubscription. "
                        + "Problem calling remote callback. Skipping. %s");
        MESSAGES.put(
                RODP_RADIO_OFF_DELAY_CHANGED,
                "ISM. RadioOffDelayProcessor. " + "Radio Off Delay value changed: %d");
        MESSAGES.put(
                RODP_NOTIF_LISTENER_FAIL,
                "ISM. RadioOffDelayProcessor. " + "Exception in notifyListener: %s");

        MESSAGES.put(SUIA_SHOW_FULL_HMI, "ISM. SystemUIAdapter. Show full HMI");
        MESSAGES.put(
                SUIA_SHOW_STARTUP_ANIMATION, "ISM. SystemUIAdapter. " + "Show startup animation");
        MESSAGES.put(
                SUIA_SHOW_FULL_HMI_NO_DISCLAIMER,
                "ISM. SystemUIAdapter. Show full HMI with no disclaimer");

        MESSAGES.put(
                HMIEP_ON_SPLASH_DIPLAY_END,
                "ISM. HmiEventProcessor. " + "Splash Screen Display End");
        MESSAGES.put(
                HMIEP_STARTUP_ANIMATION_DIPLAY_END,
                "ISM. HmiEventProcessor. " + "Startup animation Display End");
        MESSAGES.put(
                HMIEP_SCREEN_OFF_IS_DISPLAYED,
                "ISM. HmiEventProcessor. " + "Screen Off is displayed");

        MESSAGES.put(
                SPSCP_SPLASH_SCREEN_STATE_CHANGED,
                "ISM. SplashscreenControlProcessor. " + "Splash screen state changed to %s");

        MESSAGES.put(
                HMIEP_READY_TO_DISPLAY_FULL_HMI,
                "ISM. HmiEventProcessor. " + "Ready to display Full HMI");
        MESSAGES.put(
                HMIEP_SHUTDOWN_SCREEN_DISPLAY_END,
                "ISM. HmiEventProcessor. " + "Shutdown screen display end");
        MESSAGES.put(
                HMIEP_FULL_HMI_IS_DISPLAYED, "ISM. HmiEventProcessor. " + "Full HMI is displayed");
        MESSAGES.put(
                HMIEP_BLACK_SCREEN_IS_DISPLAYED,
                "ISM. HmiEventProcessor. " + "Black screen is displayed");
        MESSAGES.put(
                HMIEP_BLACK_SCREEN_DATE_TIME_IS_DISPLAYED,
                "ISM. HmiEventProcessor. " + "Black screen with date and time is displayed");
        MESSAGES.put(
                HMIEP_DISCLAIMER_IS_DISPLAYED,
                "ISM. HmiEventProcessor. " + "Disclaimer is displayed");

        MESSAGES.put(
                HBC_BLACK_SCREEN_ON, "ISM. HmiBlackScreenController. " + "Set Black screen ON");
        MESSAGES.put(
                HBC_BLACK_SCREEN_OFF, "ISM. HmiBlackScreenController. " + "Set Black screen OFF");
        MESSAGES.put(
                HBC_USER_OFF_STATE_CHANGED,
                "ISM. HmiBlackScreenController. " + "UserOff state changed: %s");
        MESSAGES.put(
                HBC_ABNORMAL_DISP_STATUS_CHANGED,
                "ISM. HmiBlackScreenController. " + "Abnormal display temperature status: %s");
        MESSAGES.put(
                HBC_CONTAINS_CONDITION,
                "ISM. HmiBlackScreenController already contains " + "this listener");
        MESSAGES.put(
                HBC_HIDING_CONDITION_CHANGED,
                "ISM. HmiBlackScreenController. " + "Hiding condition changed.");
        MESSAGES.put(
                HBC_SCREEN_OFF_STATE_CHANGED,
                "ISM. HmiBlackScreenController. " + "ScreenOff state changed: %s");
        MESSAGES.put(
                HBC_HIDING_CONDITION_NOT_PRESENT,
                "ISM. HmiBlackScreenController. " + "Hiding condition is not active");

        MESSAGES.put(
                HBD_NOTIFY_USER_STATE,
                "ISM. HmiBlackScreenDecorator. " + "Process current User status: %s");
        MESSAGES.put(
                HBD_USER_STATE_CHANGE_IGNORED,
                "ISM. HmiBlackScreenDecorator. "
                        + "Do not process User status until handOffResponsibility notified");

        MESSAGES.put(
                SODS_NOTIF_LISTENER_NULL,
                "ISM. SwitchOffDoorState. Listener null in " + "subscription.");
        MESSAGES.put(SODS_NOTIF_STATE_OK, "ISM. SwitchOffDoorState. Send command for state: %s");

        MESSAGES.put(
                ASOSR_NOTIF_LISTENER_NULL,
                "ISM. AutoSwitchOnSettingReqState. Listener null " + "in subscription.");
        MESSAGES.put(
                ASOSR_NOTIF_STATE_OK,
                "ISM. AutoSwitchOnSettingReqState. Send command for " + "state: %s");

        MESSAGES.put(AP_SYSTEM_STATE_NULL, "ISM. AntithefProcessor. Received NULL ESystemState");
        MESSAGES.put(
                AP_ANTITHEFT_AUDIO_SETTINGS,
                "ISM. AntithefProcessor. Change audio settings "
                        + "according to Antithef mode: %s");

        MESSAGES.put(ASR_STATE_CHANGED, "ISM. AntitheftStateReceiver. AntitheftState is:" + " %s");

        MESSAGES.put(
                SPOSS_STATE_BLOCKED,
                "ISM. SystemPowerOffStateSubscription. Blocked " + "transition to system state %s");
        MESSAGES.put(
                SPOSS_SUBSCRIBING_NULL_LISTENER,
                "ISM. SystemPowerOffStateSubscription. " + "Attempt to subscribe null listener");
        MESSAGES.put(
                SPOSS_UNSUBSCRIBING_NULL_LISTENER,
                "ISM. SystemPowerOffStateSubscription. " + "Attempt to unsubscribe null listener");
        MESSAGES.put(
                SPOSS_NOTIFYING_ERROR,
                "ISM. SystemPowerOffStateSubscription. " + "Error while notifying listener");

        MESSAGES.put(
                VATP_VCPU_ACTIVATION_TYPE,
                "ISM. VcpuActivationTypeProcessor. " + "V-Cpu activation type is: %s");
        MESSAGES.put(
                VATN_NOTIF_LISTENER_FAIL,
                "ISM. VcpuActivationTypeNotifier. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                VATP_VCPU_ACTIVATION_TYPE_IGNORED,
                "ISM. VcpuActivationTypeProcessor. "
                        + "V-Cpu activation type notification ignored: %s");

        MESSAGES.put(
                VATRS_NOT_SEND_ENG_MODE_REQUEST,
                "ISM. VcpuActivationTypeRequestSender. "
                        + "No need to send 'Engineering mode request'");

        MESSAGES.put(
                LCP_PERSIST_STORAGE_EXCEPTION,
                "ISM. LocationConfigProvider. " + "PersistentStorageException: %s");
        MESSAGES.put(
                LCP_SAVE_LOCATION_STATUS,
                "ISM. LocationConfigProvider: " + "Save current location status: %s");
        MESSAGES.put(
                LCP_READ_LOCATION_STATUS,
                "ISM. LocationConfigProvider: "
                        + "Read current location status from persistent storage: %s");

        MESSAGES.put(
                OLCP_PERSIST_STORAGE_EXCEPTION,
                "ISM. OtaLockConfigProvider. " + "PersistentStorageException: %s");
        MESSAGES.put(
                OLCP_PERSIST_STORAGE_FAIL,
                "ISM. OtaLockConfigProvider. "
                        + "The value of OTA Lock state is invalid or doesn't exist");

        MESSAGES.put(
                VPSNP_ANTITHEFT_COLD_BOOT_FULL_HMI,
                "ISM. AutoSwitchOnProcessor. Cold Boot. Full HMI shown in Antitheft");
        MESSAGES.put(
                VPSNP_ANTITHEFT_COLD_BOOT_ANIMATION,
                "ISM. AutoSwitchOnProcessor. Cold Boot. Startup Animation shown in Antitheft");
        MESSAGES.put(
                VPSNP_ANTITHEFT_RESUME_ANIMATION,
                "ISM. AutoSwitchOnProcessor. Resume. Startup Animation shown in Antitheft");
        MESSAGES.put(
                VPSNP_COLD_BOOT_FULL_HMI, "ISM. AutoSwitchOnProcessor. Cold Boot. Full HMI shown");
        MESSAGES.put(
                VPSNP_COLD_BOOT_ANIMATION,
                "ISM. AutoSwitchOnProcessor. Cold Boot. Startup Animation shown");
        MESSAGES.put(
                VPSNP_RESUME_ANIMATION,
                "ISM. AutoSwitchOnProcessor. Resume. Startup Animation shown");
        MESSAGES.put(
                VPSNP_AUTO_SWITCH_ON_ACTIVE,
                "ISM. AutoSwitchOnProcessor. Auto_SwitchOn command received from V-CPU: ACTIVE");
        MESSAGES.put(
                VPSNP_AUTO_SWITCH_ON_NOT_ACTIVE,
                "ISM. AutoSwitchOnProcessor. Auto_SwitchOn command received from V-CPU: NOT_ACTIVE");
        MESSAGES.put(
                VPSNP_AUTO_SWITCH_ON_RECALL_LAST,
                "ISM. AutoSwitchOnProcessor. Auto_SwitchOn command received from V-CPU: RECALL_LAST");
        MESSAGES.put(
                VPSNP_AUTO_SWITCH_ON,
                "ISM. AutoSwitchOnProcessor. Auto_SwitchOn command received from V-CPU %s");
        MESSAGES.put(
                VPSNP_USER_ON, "ISM. AutoSwitchOnProcessor. User_On command received from V-CPU");

        MESSAGES.put(LOCCTRL_APP_START_RECV, "ISM. LocationControl. Enable location");
        MESSAGES.put(
                LOCCTRL_ATTEPT_TO_DISABLE_LOCATION,
                "ISM. LocationControl. Attempt to " + "disable location");
        MESSAGES.put(LOCCTRL_APP_MODE_ERROR, "ISM. LocationControl. Location mode error");

        MESSAGES.put(
                LOCCTRLD_DISABLE_UNSUCCESSFULL,
                "ISM. LocationControlRetryDecorator: " + "Location still not disabled...");
        MESSAGES.put(
                LOCCTRLD_DISABLED,
                "ISM. LocationControlRetryDecorator: Location " + "successfully disabled.");
        MESSAGES.put(
                LOCCTRLD_INTERUPTED_EXCEPTION,
                "ISM. LocationControlRetryDecorator: " + "InterruptedException has occurred.");

        MESSAGES.put(
                LCVPSL_LOADED_STATUS_NOT_ENABLED,
                "ISM. LocationControlVpsListener. "
                        + "Enable location even though the last saved status is %s");

        MESSAGES.put(VPSLMC_VPS_START_SUCCESS, "ISM. VpsListenerVpsManagerControl. Start success");
        MESSAGES.put(VPSLMC_VPS_START_FAIL, "ISM. VpsListenerVpsManagerControl. Start fail");
        MESSAGES.put(VPSLMC_VPS_STOP_SUCCESS, "ISM. VpsListenerVpsManagerControl. Stop success");
        MESSAGES.put(VPSLMC_VPS_STOP_FAIL, "ISM. VpsListenerVpsManagerControl. Stop fail");
        MESSAGES.put(
                VPSLMC_VPS_RESUME_SUCCESS, "ISM. VpsListenerVpsManagerControl. Resume success");
        MESSAGES.put(VPSLMC_VPS_RESUME_FAIL, "ISM. VpsListenerVpsManagerControl. Resume fail");
        MESSAGES.put(
                VPSLMC_VPS_RESTART_SUCCESS, "ISM. VpsListenerVpsManagerControl. Restart success");
        MESSAGES.put(VPSLMC_VPS_RESTART_FAIL, "ISM. VpsListenerVpsManagerControl. Restart fail");

        MESSAGES.put(ESVN_ISM_READY, "ISM. EarlySequenceVpsNotificator. Notify ISM ready to VPS");
        MESSAGES.put(
                ESVN_ISM_READY_FAIL,
                "ISM. EarlySequenceVpsNotificator. " + "Failed to notify ISM ready to VPS: %s");
        MESSAGES.put(
                ESVN_EARLY_SERVICES_COMPLETION,
                "ISM. EarlySequenceVpsNotificator. "
                        + "Request forced completion of early services");
        MESSAGES.put(
                ESVN_EARLY_SERVICES_COMPLETION_FAIL,
                "ISM. EarlySequenceVpsNotificator. "
                        + "Forced completion of early services failed: %s");
        MESSAGES.put(
                ESVN_END_EARLY_HMI,
                "ISM. EarlySequenceVpsNotificator. " + "Request to end Early HMI");
        MESSAGES.put(
                ESVN_END_EARLY_HMI_FAIL,
                "ISM. EarlySequenceVpsNotificator. " + "Request to end Early HMI failed: %s");
        MESSAGES.put(
                ESVN_HMI_NOTIFICATION_IGNORED,
                "ISM. EarlySequenceVpsNotificator. "
                        + "Notification from SystemUI ignored. ISM is not ready yet");

        MESSAGES.put(
                BDSP_BOOT_DAEMON_STATE_CHANGED,
                "ISM. BootDaemonStatusProcessor. BootDaemon state changed: %s");
        MESSAGES.put(
                BDSP_NOTIFY_BOOT_DAEMON_STATE_FAIL,
                "ISM. BootDaemonStatusProcessor. Failed to notify listener: %s");
        MESSAGES.put(
                BDSP_ILLEGAL_SCREEN_PROGRESS,
                "ISM. BootDaemonStatusProcessor. Illegal Screen Progress state: %s");

        MESSAGES.put(
                VPSP_LISTENER_ERROR_START,
                "ISM. VehiclePowerServiceProcessor. Listener #%d %s fails on APP_START");
        MESSAGES.put(
                VPSP_LISTENER_ERROR_RESTART,
                "ISM. VehiclePowerServiceProcessor. Listener #%d %s fails on APP_RESTART");
        MESSAGES.put(
                VPSP_LISTENER_ERROR_STOP,
                "ISM. VehiclePowerServiceProcessor. Listener #%d %s fails on APP_STOP");
        MESSAGES.put(
                VPSP_LISTENER_ERROR_RESUME,
                "ISM. VehiclePowerServiceProcessor. Listener #%d %s fails on APP_RESUME");

        MESSAGES.put(
                VPSP_VPS_SUBSCR,
                "ISM. VehiclePowerServiceProcessor. Subscribing to Vehicle" + "PowerService");
        MESSAGES.put(
                VPSP_VPS_SUBSCR_SUCCESS,
                "ISM. VehiclePowerServiceProcessor. Successfully "
                        + "subscribed to VehiclePowerService");
        MESSAGES.put(
                VPSP_VPS_SUBSCR_FAIL,
                "ISM. VehiclePowerServiceProcessor. Unable to subscribe "
                        + "to the VehiclePowerService: %s");

        MESSAGES.put(VPSP_APP_START_RECV, "ISM. VehiclePowerServiceProcessor. AppStart received");
        MESSAGES.put(
                VPSP_APP_RESTART_RECV, "ISM. VehiclePowerServiceProcessor. AppRestart received");
        MESSAGES.put(VPSP_APP_STOP_RECV, "ISM. VehiclePowerServiceProcessor. AppStop received");
        MESSAGES.put(VPSP_APP_RESUME_RECV, "ISM. VehiclePowerServiceProcessor. AppResume received");

        MESSAGES.put(LCDEP_ON_LCD_ERROR, "ISM. LcdErrorProcessor. On LcdError: %s");

        MESSAGES.put(ISS_ON_START_CMD, "ISM. InfotainmentStateService. onStartCommand");

        MESSAGES.put(
                ICS_PERSISTENT_STORAGE_EXCEPTION,
                "ISM. IgnitionCountStorage. " + "PersistentStorageException: %s");

        MESSAGES.put(ATSERV_SERV_STARTING, "ISM. AntitheftService. Starting Service ...");
        MESSAGES.put(ATSERV_SERV_STARTED, "ISM. AntitheftService. Intent to start Service sent");
        MESSAGES.put(ATSERV_SERV_START_FAILED, "ISM. AntitheftService. Start FAILED: %s");
        MESSAGES.put(ATSERV_CANNOT_START_SERV, "ISM. AntitheftService. Cannot start Service");

        MESSAGES.put(
                ANP_NOTIF_LISTENER_FAIL,
                "ISM. AntitheftNotificationProcessor. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                AUNP_NOTIF_LISTENER_FAIL,
                "ISM. AntitheftUserNotificationProcessor. " + "Exception in notifyListener: %s");

        MESSAGES.put(
                HU_STATUS_REPLY_PROC_REASON,
                "ISM. HuStatusReplyProcessor " + "process reset reason: %s");
        MESSAGES.put(
                LOGDOG_SNAPSHOT_ADP_REM_EXC,
                "ISM. LogDogSnapshotAdapter. " + "Remote Exception: %s");
        MESSAGES.put(
                LOGDOG_SNAPSHOT_ADP_BACKUP_EVENT_LOG,
                "ISM. LogDogSnapshotAdapter: " + "Backup event log");
        MESSAGES.put(
                HU_STATUS_REPLY_INV_REASON,
                "ISM. HuStatusReplyProcessor " + "not relevant process reset reason: %s");
        MESSAGES.put(
                LOGDOG_REQUEST_SNAPSHOT, "ISM. LogDogSnapshotAdapter " + "Request snapshot log");

        MESSAGES.put(
                PSN_ON_LIST_VIEW_GET_VIEW,
                "ISM. PopupServiceNotificator. "
                        + "ExtPopupNotificationListener.onListViewGetView(position: %d, receiptNumber: %d, "
                        + "resourceId: %d)");
        MESSAGES.put(
                PSN_ON_SEEK_BAR_PROGRESS_CHANGED,
                "ISM. PopupServiceNotificator. "
                        + "ExtPopupNotificationListener.onSeekBarProgressChanged(progress: %d, "
                        + "receiptNumber: %d, resourceId: %d)");
        MESSAGES.put(
                PSN_ON_STATE_CHANGED,
                "ISM. PopupServiceNotificator. "
                        + "ExtPopupNotificationListener.onStateChanged(displayStatus: %d, extInfo: %d, "
                        + "receiptNumber: %d)");
        MESSAGES.put(
                PSN_POPUP_MANAGER_SHOW_RETURN,
                "ISM. PopupServiceNotificator. mPopupManager"
                        + ".show() return to mRestrictionPopupReceiptNumber: %d");
        MESSAGES.put(
                PSN_POPUP_MANAGER_CANCEL_RETURN,
                "ISM. PopupServiceNotificator. "
                        + "mPopupManager cancel() [receiptNumber: %d] return %s");
        MESSAGES.put(
                POPUP_CANCEL_FAILED, "ISM. PopupServiceNotificator. Cancel popup " + "failed: %s");
        MESSAGES.put(
                PSN_STACK_OVERFLOW_ERROR,
                "ISM. PopupServiceNotificator: PopupManager.show() raised StackOverflowError: %s");

        MESSAGES.put(
                PSN_CANCEL_POPUP_NOT_DISPLAYING,
                "ISM. PopupServiceNotificator: "
                        + "Popup can't be cancelled. ReceiptNumber: %d, status: %s");
        MESSAGES.put(
                PSN_ON_STATE_CHANGED_CANCEL,
                "ISM. PopupServiceNotificator. "
                        + "ExtPopupNotificationListener.onStateChanged. Request popup cancel");
        MESSAGES.put(
                PSN_POPUP_MANAGER_CANCEL,
                "ISM. PopupServiceNotificator. " + "Request popup cancel");
        MESSAGES.put(
                PSN_SHOW_RETURN_EXISTING_NUMBER,
                "ISM. PopupServiceNotificator. "
                        + "mPopupManager.show() returned already existing number: %d");

        MESSAGES.put(
                PSN_STARTUP_RESTRICTION_ACTIVE,
                "ISM. PopupServiceNotificator: "
                        + "Do not process state change during startup popup restriction");

        MESSAGES.put(
                PRCP_POPUP_RESTRICTION_STATE_CHANGED,
                "ISM. PopupRestrictionControlProcessor. "
                        + "Startup popup restriction state change: %s");

        MESSAGES.put(
                CCSEL_ON_ERROR,
                "ISM. CpuComServiceErrorListener.onError: Errors: %d, " + "CpuCommand: %x %x");
        MESSAGES.put(
                CCA_SUBSCRIBE_ERROR_CALLBACK,
                "ISM. CpuComAdapter: Subscribe CpuCom Error callback");
        MESSAGES.put(
                CCA_UNSUBSCRIBE_ERROR_CALLBACK,
                "ISM. CpuComAdapter: Unsubscribe CpuCom Error callback");

        MESSAGES.put(
                EIKI_INTERCEPTION_ON,
                "ISM. ExternalInputKeyInterceptor. " + "Turn interception ON");
        MESSAGES.put(
                EIKI_INTERCEPTION_OFF,
                "ISM. ExternalInputKeyInterceptor. " + "Turn interception OFF");
        MESSAGES.put(
                EIKIEL_IGNORE_ONKEYCB,
                "ISM. EikInterceptedEventLogger. "
                        + "The following key input is ignored: key = %d, value = %d, priority = %d");
        MESSAGES.put(
                EIKIEL_IGNORE_ONKEYLONGCB,
                "ISM. EikInterceptedEventLogger. "
                        + "The following long keystroke is ignored: key = %d");

        MESSAGES.put(
                EIKIC_FW_SERVICE_RESTARTED,
                "ISM. ExternalInputKeyInterceptorControl. " + "On F/W services restarted");

        MESSAGES.put(
                EIKNR_ON_SYSTEM_STATE,
                "ISM. EikScreenOffNotificationReceiver. System state changed to: %s");
        MESSAGES.put(
                EIKNR_SCREEN_OFF_IGNORED_IDLE,
                "ISM. EikScreenOffNotificationReceiver. "
                        + "Screen Off key is ignored in IDLE state");
        MESSAGES.put(
                EIKNR_ON_INF_STATE,
                "ISM. EikScreenOffNotificationReceiver. Infotainment state changed to: %s");
        MESSAGES.put(
                EIKNR_SCREEN_OFF_IGNORED_EMERGENCY,
                "ISM. EikScreenOffNotificationReceiver. "
                        + "Screen Off key is ignored during Emergency state");
        MESSAGES.put(
                EIKNR_SCREEN_OFF_NOTIFY_LISTENER,
                "ISM. EikScreenOffNotificationReceiver. "
                        + "Call onScreenOffKeyClicked from listener.");
        MESSAGES.put(
                EIKNR_LOGGING_FEASIBILITY_CHANGED,
                "ISM. EikScreenOffNotificationReceiver. Logging feasibility state changed to: %s");
        MESSAGES.put(
                EIKNR_SCREEN_OFF_IGNORED_LOGGING_FEASIBILITY,
                "ISM. EikScreenOffNotificationReceiver. "
                        + "Screen Off key long press is ignored while Logging Feasibility is Valid");
        MESSAGES.put(
                EIKNR_SCREEN_OFF_UNEXPECTED_KEY_RELEASE,
                "ISM. EikScreenOffNotificationReceiver. "
                        + "Key release event is notified without prior short/long press");
        MESSAGES.put(
                EIKNR_BOOT_DAEMON_FINISHED,
                "ISM. EikScreenOffNotificationReceiver. Boot Daemon finished");
        MESSAGES.put(
                EIKNR_SCREEN_OFF_IGNORED_BOOTD_NOT_FINISHED,
                "ISM. EikScreenOffNotificationReceiver. "
                        + "Screen Off key is ignored until Boot Daemon finished");

        MESSAGES.put(
                EIKNR_ON_KEY_CB, "ISM. EikScreenOffNotificationReceiver: " + "Invoke onKeyCB, %s");
        MESSAGES.put(
                EIKNR_ON_LONG_KEY_CB,
                "ISM. EikScreenOffNotificationReceiver: onKeyLongPressCB, key: %d");

        MESSAGES.put(
                EIKNR_SUNSCRIBED,
                "ISM. EikScreenOffNotificationReceiver: Subscribed to ExternalInputKey");
        MESSAGES.put(
                SOISP_ON_SCREEN_OFF_CLICKED,
                "ISM. ScreenOffInfotainmentStateProcessor: onScreenOffKeyClicked");
        MESSAGES.put(
                SOISP_ON_SCREEN_OFF_CLICKED_CAMERA,
                "ISM. ScreenOffInfotainmentStateProcessor: "
                        + "onScreenOffKeyClicked. Camera displayed");
        MESSAGES.put(
                SOISP_PROCESS_SCREEN_OFF,
                "ISM. ScreenOffInfotainmentStateProcessor: processScreenOffState. %s");
        MESSAGES.put(
                SOISP_ON_BLACK_SCREEN_CHANGED,
                "ISM. ScreenOffInfotainmentStateProcessor: onBlackScreenStateChanged: %s");
        MESSAGES.put(
                SOISP_ON_DMR_STATE_CHANGED,
                "ISM. ScreenOffInfotainmentStateProcessor: "
                        + "onDeviceMirroringRunningStateChanged: %s");
        MESSAGES.put(
                SOISP_APP_START,
                "ISM. ScreenOffInfotainmentStateProcessor: onAppStart: screenOff set to false");
        MESSAGES.put(
                SOISP_APP_RESUME,
                "ISM. ScreenOffInfotainmentStateProcessor: onAppResume: screenOff set to false");
        MESSAGES.put(
                SOISP_APP_RESTART,
                "ISM. ScreenOffInfotainmentStateProcessor: onAppRestart: screenOff set to false");
        MESSAGES.put(
                SOISP_USER_ON,
                "ISM. ScreenOffInfotainmentStateProcessor: "
                        + "UserOn received. ScreenOff set to false");
        MESSAGES.put(
                SOISP_APP_STOP,
                "ISM. ScreenOffInfotainmentStateProcessor: onAppStop: ScreenOff set to false");
        MESSAGES.put(
                SOISP_PHONE_CALL_ACTIVE,
                "ISM. ScreenOffInfotainmentStateProcessor: "
                        + "Phone call state changed to Active: ScreenOff set to false");

        MESSAGES.put(WSM_NULL_STATE, "ISM. WirelessStateMachine. Attempt transition to null state");
        MESSAGES.put(WSM_TRANSITION_FROM_TO, "ISM. WirelessStateMachine. Transition from %s");
        MESSAGES.put(
                WSM_AVAILABILITY_TYPE_CHANGE_RECEIVED,
                "ISM. WirelessStateMachine. " + "Availability type %s");
        MESSAGES.put(WSM_APP_RESTART_RECEIVED, "ISM. WirelessStateMachine. AppRestart received");
        MESSAGES.put(WSM_APP_RESUME_RECEIVED, "ISM. WirelessStateMachine. AppResume received");
        MESSAGES.put(
                WSM_FOTA_UPDATE_STATE_CHANGED,
                "ISM. WirelessStateMachine. " + "FOTA update state changed: %s");

        MESSAGES.put(PBL_DEC_WIRELESS_ON, "ISM. PblDecorator. Wireless on");
        MESSAGES.put(
                PBL_DEC_WIRELESS_ON_PBL, "ISM. PblDecorator. Wireless on, but PBL state is active");
        MESSAGES.put(PBL_DEC_WIRELESS_OFF, "ISM. PblDecorator. Wireless off");
        MESSAGES.put(
                PBL_DEC_WIRELESS_OFF_PBL,
                "ISM. PblDecorator. Wireless off, but PBL state is active");
        MESSAGES.put(PBL_DEC_PBL_STATE_ACTIVATED, "ISM. PblDecorator. PBL state activated");
        MESSAGES.put(PBL_DEC_BT_OFF, "ISM. PblDecorator. Bluetooth Off");
        MESSAGES.put(
                PBL_DEC_BT_OFF_PBL, "ISM. PblDecorator. Bluetooth Off, but PBL state is active");

        MESSAGES.put(CMS_RDY_NTF_WAITING_STARTED, "ISM. CmsReadyNotifier. Waiting for CMS ready.");
        MESSAGES.put(
                CMS_RDY_NTF_INTERRUPTED_EXCEPTION,
                "ISM. CmsReadyNotifier. "
                        + "InterruptedException occurred during waiting for CMS.");
        MESSAGES.put(CMS_RDY_NTF_CMS_READY, "ISM. CmsReadyNotifier. CMS ready.");

        MESSAGES.put(
                LSWCP_IGNORE_LOAD_SHED,
                "ISM. LoadShedWirelessControlProcessor. "
                        + "Ignore Load Shed state during active E-Call/A-Call.");
        MESSAGES.put(
                LSWCP_NOTIFY_LOAD_SHED,
                "ISM. LoadShedWirelessControlProcessor. "
                        + "Notify Load Shed state to Wireless Control: %s.");

        MESSAGES.put(
                CPUS_SEND_INT_CMD_VCPU,
                "ISM. CpuCommSubscription. Send command 0x8500 " + "to V-CPU");
        MESSAGES.put(
                ECERRORSP_NEW_ECALLERROR_STATUS,
                "ISM. ECallErrorStatusProcessor. New E-Call Error Status received: %s");
        MESSAGES.put(
                ECERRORSP_NOTIFY_LISTENER_FAIL,
                "ISM. ECallErrorStatusProcessor. Notification FAILED: %s");
        MESSAGES.put(
                ECERRORSP_APP_STOP,
                "ISM. ECallErrorStatusProcessor. App_stop: Set E-Call Error status to OFF");

        MESSAGES.put(
                ECERRORSTATUSVCPUS_SEND_E_CALL_ERROR_STAT,
                "ISM. ECallErrorStatusCpuComSender. Sending E-Call Error Status to VCPU %s");

        MESSAGES.put(
                ECERRORSTATUSSUBSCR_SUBSCR_SUBSCRIBED,
                "ISM. ECallErrorStatusSubscription. Listener subscribed %s");
        MESSAGES.put(
                ECERRORSTATUSSUBSCR_SUBSCR_LISTENER_NULL,
                "ISM. ECallErrorStatusSubscription. Subscription failed.");
        MESSAGES.put(
                ECERRORSTATUSSUBSCR_UNSUBSCR_UNSUBSCRIBED,
                "ISM. ECallErrorStatusSubscription. Listener unsubscribed %s");
        MESSAGES.put(
                ECERRORSTATUSSUBSCR_UNSUBSCR_LISTENER_NULL,
                "ISM. ECallErrorStatusSubscription. Unsubscription failed.");
        MESSAGES.put(
                ECERRORSTATUSSUBSCR_LISTENER_NOTIFIED,
                "ISM. ECallErrorStatusSubscription. Listener Notified %s");
        MESSAGES.put(
                ECERRORSTATUSSUBSCR_REMOTE_CALL_FAIL,
                "ISM. ECallErrorStatusSubscription. Notification FAILED %s");

        MESSAGES.put(
                ASPSN_ABNORMAL_REASON_NO_POPUP_INITIATE,
                "ISM. "
                        + "AbnormalStatusPopupControl. No Popup to SHOW for "
                        + "EAbnormalStatusReason: %s");
        MESSAGES.put(
                ASPSN_ABNORMAL_REASON_NO_POPUP_TERMINATE,
                "ISM. "
                        + "AbnormalStatusPopupControl. No Popup to CANCEL for "
                        + "EAbnormalStatusReason: %s");

        MESSAGES.put(SAR_NOTIFY_CMD, "ISM. ShutdownAnimationReceiver.notify: Command: %x %x");
        MESSAGES.put(
                SAR_NOTIFY_INVALID_COMMAND,
                "ISM. ShutdownAnimationReceiver.notify: " + "Invalid command");
        MESSAGES.put(
                SAC_ON_SHUTDOWN_ANIM_CANCEL,
                "ISM. " + "ShutdownAnimationController.onShutdownAnimationCancel()");
        MESSAGES.put(
                SAC_ON_SHUTDOWN_ANIM_REQUEST,
                "ISM. " + "ShutdownAnimationController.onShutdownAnimationRequest()");
        MESSAGES.put(
                SAP_ON_SHUTDOWN_ANIM_CANCEL_BEGIN_NOTIFY,
                "ISM. "
                        + "ShutdownAnimationProcessor.onShutdownAnimationCancel: begin notify listeners.");
        MESSAGES.put(
                SAP_ON_SHUTDOWN_ANIM_CANCEL_FINISH_NOTIFY,
                "ISM. "
                        + "ShutdownAnimationProcessor.onShutdownAnimationCancel: finish notify listeners.");
        MESSAGES.put(
                SAP_ON_SHUTDOWN_ANIM_REQUEST_BEGIN_NOTIFY,
                "ISM. "
                        + "ShutdownAnimationProcessor.onShutdownAnimationRequest: begin notify listeners.");
        MESSAGES.put(
                SAP_ON_SHUTDOWN_ANIM_REQUEST_FINISH_NOTIFY,
                "ISM. "
                        + "ShutdownAnimationProcessor.onShutdownAnimationRequest: finish notify listeners.");
        MESSAGES.put(SAP_SUBSCRIBE, "ISM. ShutdownAnimationProcessor.subscribe. Add new listener");
        MESSAGES.put(
                SAP_SUBSCRIBE_ERROR,
                "ISM. ShutdownAnimationProcessor.subscribe. "
                        + "Try to add new listener. Listener already exist.");
        MESSAGES.put(
                SAP_UNSUBSCRIBE,
                "ISM. ShutdownAnimationProcessor.unsubscribe. " + "Remove listener");
        MESSAGES.put(
                SAP_UNSUBSCRIBE_ERROR,
                "ISM. ShutdownAnimationProcessor.unsubscribe. "
                        + "Try to remove listener. Listener already removed.");

        MESSAGES.put(
                SEMA_WAIT_CMS_BEGIN,
                "ISM.ExtendedServiceManagerAdapter.waitCms: "
                        + "Start waiting when CMS register binber in ESM");
        MESSAGES.put(
                SEMA_WAIT_CMS_FINISH,
                "ISM.ExtendedServiceManagerAdapter.waitCms: " + "CMS registered binber in ESM!");
        MESSAGES.put(
                SEMA_WAIT_CMS_EXCEPTION,
                "ISM.ExtendedServiceManagerAdapter.waitCms: "
                        + "Occurred exception when wait CMS: %s");
        MESSAGES.put(
                EMA_ESM_GET_SERVICE,
                "ISM.ExtendedServiceManagerAdapter. " + "Get service from ESM: %s");

        MESSAGES.put(
                ESMA_ON_FW_SER_RESTARTED,
                "ISM.ExtendedServiceManagerAdapter.onFwServiceRestarted: Service name: %s");
        MESSAGES.put(
                ESMA_ON_FW_SER_RESTARTED_BINDER_NULL,
                "ISM.ExtendedServiceManagerAdapter.onFwServiceRestarted: IBinder is null");
        MESSAGES.put(
                ESMA_ON_FW_SER_RESTARTED_BINDER,
                "ISM.ExtendedServiceManagerAdapter.onFwServiceRestarted: IBinder: %s");
        MESSAGES.put(
                ESMA_ON_FW_SER_RESTARTED_UNKNOWN_SERVICE,
                "ISM.ExtendedServiceManagerAdapter.onFwServiceRestarted: Unknown service");

        MESSAGES.put(
                FW_SERV_RESTART_SRV_NAME,
                "ISM. FwServiceRestartBroadcastReceiver. " + "onReceive. Service is: %s");
        MESSAGES.put(
                FW_SERV_RESTART_BUND_NULL,
                "ISM. FwServiceRestartBroadcastReceiver. " + "onReceive. Bundle is NULL");

        MESSAGES.put(
                VATUL_VCPU_ACTIVATION_TYPE_CHANGE,
                "ISM. VcpuActivationTypeUpdateListener: "
                        + "vcpuActivationTypeChange: New type: %s");

        MESSAGES.put(
                CCRM_FW_SERVICE_RESTARTED,
                "ISM. CpuComResubscribeManager: " + "onFwServiceRestarted");
        MESSAGES.put(
                VPSP_FW_SERVICE_RESTARTED,
                "ISM. VehiclePowerServiceProcessor: " + "onFwServiceRestarted()");
        MESSAGES.put(
                EIKNR_FW_SERVICE_RESTARTED,
                "ISM. EikScreenOffNotificationReceiver: " + "onFwServiceRestarted()");
        MESSAGES.put(VATP_SUBSCRIBE, "ISM. VcpuActivationTypeProcessor: subscribe");
        MESSAGES.put(
                VATP_SUBSCRIBE_FAIL,
                "ISM. VcpuActivationTypeProcessor: subscribe. listener exists");

        MESSAGES.put(
                LSISP_REMOVE_LOAD_SHED_STATE,
                "ISM. LoadShedInfotainmentStateProcessor. " + "onAppStop(): Remove LoadShed state");

        MESSAGES.put(
                SUIWS_DISPLAY_MODE_CHANGING,
                "ISM. SystemUiWindowsSubscription. " + "HMI display mode changed: %s");

        MESSAGES.put(
                ILPVL_ON_BOOTD_FINISH,
                "ISM. IsmLockProcessorVpsListener: " + "onBootDaemonFinish()");

        MESSAGES.put(
                ISSI_SHEL_CALL_IS_READY,
                "ISM. InfotainmentStateServiceImpl_setHmiEventReceiver: "
                        + "Report to ISMD that ISM is ready");
        MESSAGES.put(
                ISSI_SHEL_CALL_IS_READY_ERROR,
                "ISM. InfotainmentStateServiceImpl_setHmiEventReceiver: "
                        + "Report to ISMD that ISM is ready failed. IHmiEventReceiver is null");

        MESSAGES.put(ISS_SET_PROPERTY_FAIL, "ISM. InfotainmentStateService: Runtime exception: %s");

        MESSAGES.put(
                ISSI_SLFP_NOTIFY_LOGGING_FEASIBILITY,
                "ISM. InfotainmentStateServiceImpl. " + "Process Logging feasibility status VALID");
        MESSAGES.put(
                ISSI_SRCP_NOTIFY_CAMERA_STATUS,
                "ISM. InfotainmentStateServiceImpl. " + "Process Rear Camera display status: %s");

        MESSAGES.put(
                SAPSP_NEW_POPUP_STATUS,
                "ISM. SecondAppPopupStatusProcessor. " + "New second app popup status: %s");
        MESSAGES.put(
                SAPSP_NOTIF_LISTENER_FAIL,
                "ISM. SecondAppPopupStatusProcessor. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                SAPSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. SecondAppPopupStatusSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                SAPSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. SecondAppPopupStatusSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                SAPSS_REM_CB_CALL_FAIL,
                "ISM. SecondAppPopupStatusSubscription. "
                        + "Problem calling remote callback. Skipping. %s");
        MESSAGES.put(
                SAPSCPUS_SEND_E_CALL_VCPU_COMMAND,
                "ISM. SecondAppPopupStatusCpuComSender. "
                        + "Send second app popup status to V-CPU: %s");
        MESSAGES.put(
                ISSI_SUBSCR_SECOND_APP_POPUP,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe second app popup called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_SECOND_APP_POPUP,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe second app popup called from: %s");
        MESSAGES.put(
                ISSI_SECOND_APP_POPUP_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Second app popup subscription not initialized yet");
        MESSAGES.put(
                ISSI_SECOND_APP_POPUP_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Second app popup status changed to %s");

        MESSAGES.put(
                SDTRSP_NEW_POPUP_STATUS,
                "ISM. ShutDownTimerRequestStatusProcessor. "
                        + "New shutdown timer request status: %s");
        MESSAGES.put(
                SDTRSP_NOTIF_LISTENER_FAIL,
                "ISM. ShutDownTimerRequestStatusProcessor. " + "Exception in notifyListener: %s");
        MESSAGES.put(
                SDTRSP_NULL_OBJ_LISTENER_SUBS,
                "ISM. ShutDownTimerRequestStatusProcessor. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                SDTRSP_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. ShutDownTimerRequestStatusProcessor. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                SDTRSP_REM_CB_CALL_FAIL,
                "ISM. ShutDownTimerRequestStatusProcessor. "
                        + "Problem calling remote callback. Skipping. %s");
        MESSAGES.put(
                ISSI_SUBSCR_SHUTDOWN_TIMER_REQUEST,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe shutdown timer request called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_SHUTDOWN_TIMER_REQUEST,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe shutdown timer request called from: %s");
        MESSAGES.put(
                ISSI_SHUTDOWN_TIMER_REQUEST_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Shutdown timer request subscription not initialized yet");
        MESSAGES.put(
                ISSI_SHUTDOWN_TIMER_REQUEST_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Shutdown timer request changed to %s");
        MESSAGES.put(
                SDTRSCPUS_SEND_E_CALL_VCPU_COMMAND,
                "ISM. ShutDownTimerRequestStatusCpuComSender. "
                        + "Send shutdown timer request status to V-CPU: %s");
        MESSAGES.put(UMRP_NOTIFY_NEW_STATUS, "ISM.UsbMapRequestProcessor: Receive new status: %s");
        MESSAGES.put(
                UMUSS_NOTIFY_LISTENER_EXCEPTION,
                "ISM.UsbMapUpdateStatusSubscription: " + "Got exception while notify listener: %s");
        MESSAGES.put(
                UMUSS_SUBSCRIBE_LISTENER_EXCEPTION,
                "ISM.UsbMapUpdateStatusSubscription:" + "Can't subscribe null listener");
        MESSAGES.put(
                UMUSS_UNSUBSCRIBE_LISTENER_EXCEPTION,
                "ISM.UsbMapUpdateStatusSubscription:" + "Can't unsubscribe null listener");
        MESSAGES.put(
                ISSI_USB_MAP_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Usb map changed to %s");
        MESSAGES.put(
                ISSI_USB_MAP_SUBSCRIBED,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribed to usb map changes %s");
        MESSAGES.put(
                ISSI_USB_MAP_UNSUBSCRIBED,
                "ISM. InfotainmentStateServiceImpl. " + "Unsubscribed to usb map changes %s");
        MESSAGES.put(
                ISSI_USB_MAP_SUBSCRIBED_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribed error. Usb map subscription is not ready");
        MESSAGES.put(
                ISSI_USB_MAP_UNSUBSCRIBED_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribed error. Usb map subscription is not ready");
        MESSAGES.put(
                TFSU_NEW_STATUS,
                "ISM. TbmFotaUpdateStatusProcessor. New TBM FOTA Update status: %s");
        MESSAGES.put(
                TFSU_NOTIF_LISTENER_FAIL,
                "ISM. TbmFotaUpdateStatusProcessor. Exception in notifyListener: %s");
        MESSAGES.put(
                TFSU_SUBSCR_LISTENER_NOTIFIED,
                "ISM. TbmFotaUpdateStatusSubscription. Listener Notified %s");
        MESSAGES.put(
                TFSU_SUBSCR_REMOTE_CALL_FAIL,
                "ISM. TbmFotaUpdateStatusSubscription. Notification FAILED %s");
        MESSAGES.put(
                TFSU_SUBSCR_LISTENER_SUBSCRIBED,
                "ISM. TbmFotaUpdateStatusSubscription. Listener subscribed %s");
        MESSAGES.put(
                TFSU_SUBSCR_LISTENER_NULL,
                "ISM. TbmFotaUpdateStatusSubscription. Subscription failed. Listener is null object");
        MESSAGES.put(
                TFSU_UNSUBSCR_LISTENER_UNSUBSCRIBED,
                "ISM. TbmFotaUpdateStatusSubscription. Listener unsubscribed %s");
        MESSAGES.put(
                TFSU_UNSUBSCR_LISTENER_NULL,
                "ISM. TbmFotaUpdateStatusSubscription. Unsubscription failed. Listener is null object");
        MESSAGES.put(
                ISSI_SUBSCR_TBM_FOTA_UPD,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe TbmFotaUpdateStatus called from: %s");
        MESSAGES.put(
                ISSI_TBM_FOTA_UPD_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "TbmFotaUpdateStatus subscription not initialized yet");
        MESSAGES.put(
                ISSI_UNSUBSCR_TBM_FOTA_UPD,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe TbmFotaUpdateStatus called from: %s");
        MESSAGES.put(
                ISSI_TBM_FOTA_UPDATE_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "TBM FOTA Update status changed to %s");

        MESSAGES.put(
                TFPSP_NEW_STATUS,
                "ISM. TbmFotaPopupStatusProcessor. New TBM FOTA popup status: %s");
        MESSAGES.put(
                TFPSP_NOTIF_LISTENER_FAIL,
                "ISM. TbmFotaPopupStatusProcessor. Exception in notifyListener: %s");
        MESSAGES.put(
                TFPSS_SUBSCR_LISTENER_NOTIFIED,
                "ISM. TbmFotaPopupStatusSubscription. Listener Notified");
        MESSAGES.put(
                TFPSS_SUBSCR_REMOTE_CALL_FAIL,
                "ISM. TbmFotaPopupStatusSubscription. Notification FAILED %s");
        MESSAGES.put(
                TFPSS_SUBSCR_LISTENER_SUBSCRIBED,
                "ISM. TbmFotaPopupStatusSubscription. Listener subscribed");
        MESSAGES.put(
                TFPSS_SUBSCR_LISTENER_NULL,
                "ISM. TbmFotaPopupStatusSubscription. "
                        + "Subscription failed. Listener is null object");
        MESSAGES.put(
                TFPSS_UNSUBSCR_LISTENER_UNSUBSCRIBED,
                "ISM. TbmFotaPopupStatusSubscription. Listener unsubscribed");
        MESSAGES.put(
                TFPSS_UNSUBSCR_LISTENER_NULL,
                "ISM. TbmFotaPopupStatusSubscription. "
                        + "Unsubscription failed. Listener is null object");
        MESSAGES.put(
                ISSI_SUBSCR_TBM_FOTA_POPUP,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe TbmFotaPopupStatus called from: %s");
        MESSAGES.put(
                ISSI_TBM_FOTA_POPUP_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "TbmFotaPopupStatus subscription not initialized yet");
        MESSAGES.put(
                ISSI_UNSUBSCR_TBM_FOTA_POPUP,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe TbmFotaPopupStatus called from: %s");
        MESSAGES.put(
                ISSI_TBM_FOTA_POPUP_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl. "
                        + "TBM FOTA Popup display status changed to %s");
        MESSAGES.put(
                TFPSS_SEND_NEW_STATUS,
                "ISM. TbmFotaPopupStatusSender. "
                        + "Notify V-CPU with new TBM FOTA Popup display status: %s");

        MESSAGES.put(
                MSS_NULL_OBJ_LISTENER_SUBS,
                "ISM. MotaStatusSubscription. Got null object "
                        + "instead of listener in subscription.");
        MESSAGES.put(
                MSS_NULL_OBJ_LISTENER_UNSUBS,
                "ISM. MotaStatusSubscription. Got null object "
                        + "instead of listener in unsubscription.");
        MESSAGES.put(
                MSS_REM_CB_CALL_FAIL,
                "ISM. MotaStatusSubscription. Problem calling remote " + "callback. Skipping. %s");
        MESSAGES.put(
                ISSI_SUBSCR_MOTA_STATUS,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe MOTA status called from: %s");
        MESSAGES.put(
                ISSI_MOTA_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "MOTA status state changed to %s");
        MESSAGES.put(
                ISSI_MOTA_STATUS_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "MOTA status subscription not initialized yet");
        MESSAGES.put(
                ISSI_UNSUBSCR_MOTA_STATUS,
                "ISM. InfotainmentStateServiceImpl. " + "Unsubscribe MOTA status called from: %s");
        MESSAGES.put(MSP_NEW_MOTA_STATUS, "ISM. MotaStatusProcessor. New MOTA update status: %s");
        MESSAGES.put(
                MSP_NOTIF_LISTENER_FAIL,
                "ISM. MotaStatusProcessor. Exception in " + "notifyListener: %s");
        MESSAGES.put(
                GLP_NEW_STATUS,
                "ISM. GeolocationPopupStatusProcessor. " + "New Geolocation Popup status: %s");
        MESSAGES.put(
                GLP_NOTIFY_LISTENERS_FAIL,
                "ISM. GeolocationPopupStatusProcessor. Exception " + "in notifyListener: %s");
        MESSAGES.put(
                GLPS_SEND_NEW_STATUS,
                "ISM. GeolocationPopupStatusCpuComSender. Send to "
                        + "V-CPU new GeolocationPopupStatus: %s");

        MESSAGES.put(
                ISSI_GEOLOCATION_POPUP_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl. " + "Geolocation popup status changed to %s");

        MESSAGES.put(
                GPBSD_GEOLOCATION_POPUP_STATUS_CHANGED,
                "ISM. GeolocationPopupBlackScreenDisabler. Geolocation popup status changed to %s");
        MESSAGES.put(
                GPBSD_SYSTEM_STATE_CHANGED,
                "ISM. GeolocationPopupBlackScreenDisabler. System state changed to %s");
        MESSAGES.put(
                GPBSD_BLACK_SCREEN_DISABLED,
                "ISM. GeolocationPopupBlackScreenDisabler. Black Screen is disabled.");

        MESSAGES.put(
                SBSD_SPLASH_STATUS_CHANGED,
                "ISM. SplashBlackScreenDisabler. Splash state changed to %s");
        MESSAGES.put(
                SBSD_SYSTEM_STATE_CHANGED,
                "ISM. SplashBlackScreenDisabler. System state changed to %s");
        MESSAGES.put(
                SBSD_BLACK_SCREEN_DISABLED,
                "ISM. SplashBlackScreenDisabler. Black Screen is disabled.");

        MESSAGES.put(
                RSBSD_SPLASH_STATUS_CHANGED,
                "ISM. ResumeSplashBlackScreenDisabler. Splash state changed to %s");
        MESSAGES.put(
                RSBSD_BLACK_SCREEN_DISABLED,
                "ISM. ResumeSplashBlackScreenDisabler. Black Screen is disabled.");

        MESSAGES.put(
                EEBSD_ECALL_ERROR_STATUS_CHANGED,
                "ISM. ECallErrorBlackScreenDisabler. E-Call Error status changed to %s");
        MESSAGES.put(
                EEBSD_SYSTEM_STATE_CHANGED,
                "ISM. ECallErrorBlackScreenDisabler. System state changed to %s");
        MESSAGES.put(
                EEBSD_BLACK_SCREEN_DISABLED,
                "ISM. ECallErrorBlackScreenDisabler. Black Screen is disabled.");

        MESSAGES.put(
                TFPBSD_TBM_FOTA_POPUP_STATUS_CHANGED,
                "ISM. TbmFotaPopupBlackScreenDisabler. " + "TBM FOTA popup status changed to: %s");
        MESSAGES.put(
                TFPBSD_SYSTEM_STATE_CHANGED,
                "ISM. TbmFotaPopupBlackScreenDisabler. System state changed to %s");
        MESSAGES.put(
                TFPBSD_BLACK_SCREEN_DISABLED,
                "ISM. TbmFotaPopupBlackScreenDisabler. " + "Black screen is disabled.");

        MESSAGES.put(
                ATBSD_ANTITHEFT_STATUS_CHANGED,
                "ISM. AntitheftBlackScreenDisabler. " + "Antitheft status changed to: %s");
        MESSAGES.put(
                ATBSD_BLACK_SCREEN_DISABLED,
                "ISM. AntitheftBlackScreenDisabler. " + "Black screen is disabled.");

        MESSAGES.put(
                EBSD_BLACK_SCREEN_DISABLED,
                "ISM. EmergencyBlackScreenDisabler. " + "Black screen is disabled.");
        MESSAGES.put(
                EBSD_EMERGENCY_STATE_CHANGED,
                "ISM. EmergencyBlackScreenDisabler. " + "Emergency state changed to: %s");

        MESSAGES.put(
                ISSI_FULL_HMI_DISPLAY_SUBSCR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe Full HMI display status called from: %s");
        MESSAGES.put(
                ISSI_FULL_HMI_DISPLAY_SUBSCR_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Full HMI display subscription error. Subscription not initialized yet");
        MESSAGES.put(
                ISSI_FULL_HMI_DISPLAY_UNSUBSCR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe Full HMI display status called from: %s");
        MESSAGES.put(
                ISSI_FULL_HMI_DISPLAY_UNSUBSCR_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Full HMI display unsubscription error. Subscription not initialized yet");

        MESSAGES.put(
                FULL_HMI_SUBSCR_LISTENER_SUBSCRIBED,
                "ISM. FullHmiDisplayStatusSubscription. " + "Listener subscribed.");
        MESSAGES.put(
                FULL_HMI_SUBSCR_LISTENER_NOTIFIED,
                "ISM. FullHmiDisplayStatusSubscription. " + "Listener notified.");
        MESSAGES.put(
                FULL_HMI_SUBSCR_NOTIFY_LISTENER_FAIL,
                "ISM. FullHmiDisplayStatusSubscription. " + "Notification FAILED: %s");
        MESSAGES.put(
                FULL_HMI_SUBSCR_LISTENER_NULL,
                "ISM. FullHmiDisplayStatusSubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                FULL_HMI_SUBSCR_LISTENER_UNSUBSCRIBED,
                "ISM. FullHmiDisplayStatusSubscription. " + "Listener unsubscribed.");
        MESSAGES.put(
                FULL_HMI_UNSUBSCR_LISTENER_NULL,
                "ISM. FullHmiDisplayStatusSubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                FULL_HMI_CONTROLLER_NEW_STATUS,
                "ISM. FullHmiDisplayStatusController. "
                        + "Received new full HMI display status: %s");

        MESSAGES.put(
                ISSI_ISM_AVAILABILITY_SUBSCR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe ISM Service availability called from: %s");
        MESSAGES.put(
                ISSI_ISM_AVAILABILITY_SUBSCR_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "ISM Service availability subscription error. Subscription not initialized yet");
        MESSAGES.put(
                ISSI_ISM_AVAILABILITY_UNSUBSCR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe ISM Service availability called from: %s");
        MESSAGES.put(
                ISSI_ISM_AVAILABILITY_UNSUBSCR_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "ISM Service availability unsubscription error. Subscription not initialized yet");

        MESSAGES.put(
                ISM_AVAIL_SUBSCR_LISTENER_SUBSCRIBED,
                "ISM. IsmAvailabilitySubscription. " + "Listener subscribed.");
        MESSAGES.put(
                ISM_AVAIL_SUBSCR_LISTENER_NOTIFIED,
                "ISM. IsmAvailabilitySubscription. " + "Listener notified.");
        MESSAGES.put(
                ISM_AVAIL_SUBSCR_NOTIFY_LISTENER_FAIL,
                "ISM. IsmAvailabilitySubscription. " + "Notification FAILED: %s");
        MESSAGES.put(
                ISM_AVAIL_SUBSCR_LISTENER_NULL,
                "ISM. IsmAvailabilitySubscription. "
                        + "Got null object instead of listener in subscription.");
        MESSAGES.put(
                ISM_AVAIL_SUBSCR_LISTENER_UNSUBSCRIBED,
                "ISM. IsmAvailabilitySubscription. " + "Listener unsubscribed.");
        MESSAGES.put(
                ISM_AVAIL_UNSUBSCR_LISTENER_NULL,
                "ISM. IsmAvailabilitySubscription. "
                        + "Got null object instead of listener in unsubscription.");
        MESSAGES.put(
                ISM_AVAIL_SUBSCR_NEW_STATUS,
                "ISM. IsmAvailabilitySubscription. "
                        + "Received new ISM Service availability status: %s");

        MESSAGES.put(
                SCCVL_CMD_SENT,
                "ISM. ShutdownCancelCompletionVpsListener. The command "
                        + "Shutdown cancel completion (0x710D) was sent to VCPU.");

        MESSAGES.put(
                TFUS_SS_NEW_STATUS_SENT,
                "ISM. TbmFotaUpdateStatusSender. "
                        + "The command Main Status Change (0x858F) was sent to VCPU: %s");

        MESSAGES.put(
                UMUS_SS_NEW_STATUS_SENT,
                "ISM. UsbMapUpdateStatusSender. "
                        + "The command Main Status Change (0x858F) was sent to VCPU: %s");

        MESSAGES.put(
                MOTAUS_SS_NEW_STATUS_SENT,
                "ISM. MotaUpdateStatusSender. "
                        + "The command Main Status Change (0x858F) was sent to VCPU: %s");

        MESSAGES.put(
                ISSI_HMI_LAST_MODE_SUBSCR,
                "ISM. InfotainmentStateServiceImpl. " + "Subscribe HMI last mode called from: %s");
        MESSAGES.put(
                ISSI_HMI_LAST_MODE_UNSUBSCR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe HMI last mode called from: %s");
        MESSAGES.put(
                ISSI_HMI_LAST_MODE_SUBSCR_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe HMI last mode called failed. Subscription not initialized yet.");
        MESSAGES.put(
                ISSI_HMI_LAST_MODE_UNSUBSCR_ERROR,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe HMI last mode called failed. Subscription not initialized yet.");

        MESSAGES.put(
                HLMRL_NOTIFY_LISTENER_EXCEPTION,
                "ISM.HmiLastModeReadySubscription: "
                        + "Remote exception during listener notification: '%s'");
        MESSAGES.put(
                HLMRL_HMI_LAST_MODE_READY,
                "ISM.HmiLastModeReadySubscription: " + "Notify all listeners with ready status");
        MESSAGES.put(
                HLMRL_SUBSCRIPTION_FAILED_LISTENER_IS_NULL,
                "ISM.HmiLastModeReadySubscription: " + "Can't subscribe null pointer listener");
        MESSAGES.put(
                HLMRL_UNSUBSCRIPTION_FAILED_LISTENER_IS_NULL,
                "ISM.HmiLastModeReadySubscription: " + "Can't unsubscribe null pointer listener");
        MESSAGES.put(HLMRP_NOTIFY_READY, "ISM. HmiLastModeReadyProcessor: notifyLastModeReady()");
        MESSAGES.put(
                HLMRP_NOTIFY_LISTENER_FAIL,
                "ISM. HmiLastModeReadyProcessor. Exception in notifyListener: %s");
        MESSAGES.put(
                HLMRP_NORMAL_APP_STARTED,
                "ISM. HmiLastModeReadyProcessor: Normal App Services started");
        MESSAGES.put(
                HLMRP_READY_DISPLAY_FULL_HMI,
                "ISM. HmiLastModeReadyProcessor: Ready to display full HMI");

        MESSAGES.put(
                MSPC_SETTING_PROPERTY, "ISM. MelcoStartupPropControl. " + "Setting property %s");

        MESSAGES.put(
                HVAC_PROCESSOR_NEW_STATUS,
                "ISM. HvacPopupStatusProcessor. " + "Received new popup status: %s");

        MESSAGES.put(
                HVAC_SENDER_RECEIVED_NEW_STATUS,
                "ISM. HvacPopupStatusCpuComSender. " + "Sending new status to V-CPU: %s");

        MESSAGES.put(
                HVAC_PROCESSOR_NOTIFY_LISTENER_FAIL,
                "ISM. HvacPopupStatusProcessor." + "Exception in notifyListener: %s");

        MESSAGES.put(
                ISSI_HVAC_POPUP_STATUS_CHANGED,
                "ISM. InfotainmentStateServiceImpl." + "HVAC popup status changed to : %s");

        MESSAGES.put(
                DSNP_DRIVER_DOOR_STATUS,
                "ISM. DoorStatusNotificationProcessor. " + "Driver door status is: %s");
        MESSAGES.put(DSNP_SUBSCRIBE, "ISM. DoorStatusNotificationProcessor: subscribe");
        MESSAGES.put(
                DSNP_SUBSCRIBE_FAIL,
                "ISM. DoorStatusNotificationProcessor: subscribe. listener exists");
        MESSAGES.put(
                DSCP_DRIVER_DOOR_STATUS,
                "ISM. DoorStatusControlProcessor. " + "Driver's door CLOSED");

        MESSAGES.put(ISMSM_TRANSITION_TO, "ISM. IsmStateMachine. Transition from %s");

        MESSAGES.put(
                ISMSM_READY_TO_DISPLAY_FULL_HMI,
                "ISM. IsmStateMachine. readyToDisplayFullHmi received. Current state: %s");
        MESSAGES.put(
                ISMSM_SHUTDOWN_SCREEN_DISPLAY_END,
                "ISM. IsmStateMachine. shutdownScreenDisplayEnd received. Current state: %s");
        MESSAGES.put(
                ISMSM_SPLASH_SCREEN_DISPLAY_END,
                "ISM. IsmStateMachine. splashScreenDisplayEnd received. Current state: %s");
        MESSAGES.put(
                ISMSM_STARTUP_ANIMATION_DISPLAY_END,
                "ISM. IsmStateMachine. startupAnimationDisplayEnd received. Current state: %s");
        MESSAGES.put(
                ISMSM_FULL_HMI_DISPLAYED,
                "ISM. IsmStateMachine. fullHmiIsDisplayed received. Current state: %s");
        MESSAGES.put(
                ISMSM_BLACK_SCREEN_DISPLAYED,
                "ISM. IsmStateMachine. blackScreenIsDisplayed received. Current state: %s");
        MESSAGES.put(
                ISMSM_BLACK_SCREEN_DATE_AND_TIME_DISPLAYED,
                "ISM. IsmStateMachine. "
                        + "blackScreenDateAndTimeDisplayed received. Current state: %s");
        MESSAGES.put(
                ISMSM_APP_START,
                "ISM. IsmStateMachine. " + "APP_START received. Current state: %s");
        MESSAGES.put(
                ISMSM_APP_RESUME,
                "ISM. IsmStateMachine. " + "APP_RESUME received. Current state: %s");
        MESSAGES.put(
                ISMSM_APP_RESTART,
                "ISM. IsmStateMachine. " + "APP_RESTART received. Current state: %s");
        MESSAGES.put(
                ISMSM_APP_STOP, "ISM. IsmStateMachine. " + "APP_STOP received. Current state: %s");
        MESSAGES.put(
                ISMSM_ANTITHEFT_USER_STATUS_CHANGED,
                "ISM. IsmStateMachine. " + "Antitheft state: %s");
        MESSAGES.put(
                ISMSM_SYSTEM_STATE_CHANGED,
                "ISM. IsmStateMachine. " + "System state changed to %s");
        MESSAGES.put(
                ISMSM_BOOTD_FINISHED,
                "ISM. IsmStateMachine. " + "BootDaemon finish received. Current state: %s");
        MESSAGES.put(
                ISMSM_DRIVER_DOOR_STATUS_CHANGED,
                "ISM. IsmStateMachine. " + "Driver door status changed to %s");
        MESSAGES.put(
                ISMSM_SHOW_BLACK_SCREEN,
                "ISM. IsmStateMachine. " + "Show Black Screen received. Current state: %s");
        MESSAGES.put(
                ISMSM_VCPU_ACTIVATION_TYPE_CHANGED,
                "ISM. IsmStateMachine. " + "Vcpu Activation Type changed to %s");
        MESSAGES.put(
                ISMSM_HIDE_BLACK_SCREEN,
                "ISM. IsmStateMachine. " + "Hide Black Screen received. Current state: %s");
        MESSAGES.put(
                ISMSM_REMOVE_BLACK_SCREEN,
                "ISM. IsmStateMachine. " + "Remove Black Screen received. Current state: %s");

        MESSAGES.put(
                STE_EXCEPTION,
                "ISM. SingleThreadExecutor. " + "Exception while executing task: %s");

        MESSAGES.put(
                SSTFUS_LISTENER_NULL,
                "ISM. SystemStateTransitionFotaUpdateSubscription. "
                        + "Listener in subscription is null");
        MESSAGES.put(
                SSTFUS_REM_EXC_CALL_FAIL,
                "ISM. "
                        + "SystemStateTransitionFotaUpdateSubscription. "
                        + "Problem calling remote exception. Skipping: %s");

        MESSAGES.put(
                ISSI_SUBSCR_SST_FOTA_UPDATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe system state transition FOTA Update called from: %s");
        MESSAGES.put(
                ISSI_SST_FOTA_UPDATE_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "System state transition FOTA Update subscription not initialized yet");
        MESSAGES.put(
                ISSI_UNSUBSCR_SST_FOTA_UPDATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe system state transition FOTA Update status called from: %s");

        MESSAGES.put(
                SSTFUP_POWER_BUTTON_PRESSED,
                "ISM. "
                        + "SystemStateTransitionFotaUpdateProcessor. "
                        + "Power Button was pressed during FOTA update");

        MESSAGES.put(
                SSTTFUS_LISTENER_NULL,
                "ISM. "
                        + "SystemStateTransitionTbmFotaUpdateSubscription. "
                        + "Listener in subscription is null");
        MESSAGES.put(
                SSTTFUS_REM_EXC_CALL_FAIL,
                "ISM. "
                        + "SystemStateTransitionTbmFotaUpdateSubscription. "
                        + "Problem calling remote callback. Skipping: %s");

        MESSAGES.put(
                ISSI_SUBSCR_SST_TBM_FOTA_UPDATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe system state transition TBM FOTA Update called from: %s");
        MESSAGES.put(
                ISSI_SST_TBM_FOTA_UPDATE_SUBSCR_NOT_INIT,
                "ISM. "
                        + "InfotainmentStateServiceImpl. "
                        + "System state transition TBM FOTA Update subscription not initialized yet");
        MESSAGES.put(
                ISSI_UNSUBSCR_SST_TBM_FOTA_UPDATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe system state transition TBM FOTA Update status called from: %s");

        MESSAGES.put(
                SSTTFUP_POWER_BUTTON_PRESSED,
                "ISM. "
                        + "SystemStateTransitionTbmFotaUpdateProcessor. "
                        + "Power Button was pressed during TBM FOTA update");

        MESSAGES.put(
                SSTUMUS_LISTENER_NULL,
                "ISM. "
                        + "SystemStateTransitionUsbMapUpdateSubscription. "
                        + "Listener in subscription is null");
        MESSAGES.put(
                SSTUMUS_REM_EXC_CALL_FAIL,
                "ISM. "
                        + "SystemStateTransitionUsbMapUpdateSubscription. "
                        + "Problem calling remote callback. Skipping: %s");

        MESSAGES.put(
                ISSI_SUBSCR_SST_USB_MAP_UPDATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe system state transition USB MAP Update called from: %s");
        MESSAGES.put(
                ISSI_SST_USB_MAP_UPDATE_SUBSCR_NOT_INIT,
                "ISM. "
                        + "InfotainmentStateServiceImpl. "
                        + "System state transition USB MAP Update subscription not initialized yet");
        MESSAGES.put(
                ISSI_UNSUBSCR_SST_USB_MAP_UPDATE,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe system state transition USB MAP Update status called from: %s");

        MESSAGES.put(
                SSTUMUP_POWER_BUTTON_PRESSED,
                "ISM. "
                        + "SystemStateTransitionUsbMapUpdateProcessor. "
                        + "Power Button was pressed during USB MAP update");

        // Emergency Audio Status Subscription
        MESSAGES.put(
                EASS_LISTENER_NULL,
                "ISM. EmergencyAudioStatusSubscription. Listener in " + "subscription is null");
        MESSAGES.put(
                EASS_REM_EXC_CALL_FAIL,
                "ISM. EmergencyAudioStatusSubscription. "
                        + "Problem calling remote exception. Skipping: %s");
        MESSAGES.put(
                ISSI_SUBSCR_EMERGENCY_AUDIO_STATUS,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe Emergency audio status called from: %s");
        MESSAGES.put(
                ISSI_UNSUBSCR_EMERGENCY_AUDIO_STATUS,
                "ISM. "
                        + "InfotainmentStateServiceImpl. Unsubscribe Emergency audio status called from: %s");
        MESSAGES.put(
                ISSI_EMERGENCY_AUDIO_STATUS_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Emergency audio status subscription not initialized yet");

        // Emergency Audio Status Processor
        MESSAGES.put(
                EASP_NEW_E_CALL_INFO_STATUS,
                "ISM. EmergencyAudioStatusProcessor. " + "New E-Call status: %s");
        MESSAGES.put(
                EASP_NEW_A_CALL_INFO_STATUS,
                "ISM. EmergencyAudioStatusProcessor. " + "New A-Call status: %s");
        MESSAGES.put(
                EASP_NEW_EMERGENCY_AUDIO_STATUS,
                "ISM. EmergencyAudioStatusProcessor. " + "New EmergencyAudio status: %s");

        // Emergency Audio Status Receiver
        MESSAGES.put(
                EASNR_NOTIFY_CMD,
                "ISM. EmergencyAudioStatusNotificationReceiver.notify: " + "Command: [%x,%x]");

        MESSAGES.put(
                FUSP_APP_STOP,
                "ISM. FotaUpdateStateProcessor. App_stop: Set FOTA Update status to: %s");
        MESSAGES.put(
                TFSU_APP_STOP,
                "ISM. TbmFotaUpdateStatusProcessor. "
                        + "App_stop: Set TBM FOTA Update status to: %s");
        MESSAGES.put(
                UMRP_APP_STOP,
                "ISM. UsbMapRequestProcessor. " + "App_stop: Set USB MAP Update status to: %s");
        MESSAGES.put(
                MSP_APP_STOP,
                "ISM. MotaStatusProcessor. " + "App_stop: Set MOTA Update status to: %s");
        MESSAGES.put(
                SDTRSP_APP_STOP,
                "ISM. ShutDownTimerRequestStatusProcessor. "
                        + "App_stop: Set Shut Down Timer Request Status to: %s");
        MESSAGES.put(
                SAPSP_APP_STOP,
                "ISM. SecondAppPopupStatusProcessor. "
                        + "App_stop: Set Second App Popup Status to: %s");

        // System State Transition Second App Popup Request
        MESSAGES.put(
                SSTSAPRP_POWER_BUTTON_PRESSED_OR_DOOR_OPENED_IN_TIMED,
                "ISM. "
                        + "SystemStateTransitionSecondAppPopupRequestProcessor. "
                        + "Power Button was pressed or door was opened in Timed "
                        + "during 2nd App Popup Request");

        MESSAGES.put(
                SSTSAPRS_LISTENER_NULL,
                "ISM. "
                        + "SystemStateTransitionSecondAppPopupRequestSubscription. "
                        + "Listener in subscription is null");
        MESSAGES.put(
                SSTSAPRS_REM_EXC_CALL_FAIL,
                "ISM. "
                        + "SystemStateTransitionSecondAppPopupRequestSubscription. "
                        + "Problem calling remote callback. Skipping: %s");

        MESSAGES.put(
                ISSI_SUBSCR_SST_SECOND_APP_POPUP_REQUEST,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Subscribe system state transition 2nd App Popup Request called from: %s");
        MESSAGES.put(
                ISSI_SST_SECOND_APP_POPUP_REQUEST_SUBSCR_NOT_INIT,
                "ISM. InfotainmentStateServiceImpl. "
                        + "System state transition 2nd App Popup Request subscription not initialized yet");
        MESSAGES.put(
                ISSI_UNSUBSCR_SST_SECOND_APP_POPUP_REQUEST,
                "ISM. InfotainmentStateServiceImpl. "
                        + "Unsubscribe system state transition 2nd App Popup Request called from: %s");

        // PowerKeyPressEventReceiver
        MESSAGES.put(
                PKPER_NOTIFY_CMD, "ISM. PowerKeyPressEventReceiver.notify: " + "Command: [%x,%x]");

        // PowerKeyPressEventProcessor
        MESSAGES.put(
                PKPEP_POWER_KEY_PRESS,
                "ISM. PowerKeyPressEventProcessor. "
                        + "onPowerKeyPressEvent(): Power Key press event: %s");
        MESSAGES.put(
                PKPEP_NOTIFY_LISTENER_FAIL,
                "ISM. PowerKeyPressEventProcessor"
                        + ".onPowerKeyPressEvent(): Notifying listener failed. %s");

        // TimerLogsAcquisitionAtManualReset
        MESSAGES.put(TLAMR_START_TIMER, "ISM. TimerLogsAcquisitionAtManualReset: " + "Start Timer");
        MESSAGES.put(TLAMR_RESET_TIMER, "ISM. TimerLogsAcquisitionAtManualReset: " + "Reset Timer");

        // Connect to LcdStatusDaemon
        MESSAGES.put(
                ISMS_CONNECT_TO_LCDSTATUSDAEMON_REMOTE_EXCEPTION,
                "ISM. Connect to " + "LcdStatusDaemon: RemoteException: '%s'");
        MESSAGES.put(
                ISMS_CONNECT_TO_LCDSTATUSDAEMON_NULL,
                "ISM. Connect to LcdStatusDaemon: " + "obtained instance is null.");

        MESSAGES.put(
                ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUCCESS,
                "ISM. Connect to " + "LcdStatusDaemon: instance obtained.");

        MESSAGES.put(
                ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_REMOTE_EXCEPTION,
                "ISM. Subscribe for updated from LcdStatusDaemon: RemoteException: '%s'");
        MESSAGES.put(
                ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE,
                "ISM. Subscribe for updates from LcdStatusDaemon.");
        MESSAGES.put(
                ISMS_CONNECT_TO_LCDSTATUSDAEMON_SUBSCRIBE_UNAVAILABLE,
                "ISM. Subscription is unavailable. LcdStatusDaemon instance is null.");

        MESSAGES.put(LEL_ON_STATUS_CHANGED_ERROR, "ISM.LcdErrorListener: New status: ERROR");
        MESSAGES.put(LEL_ON_STATUS_CHANGED, "ISM.LcdErrorListener: New status: '%s'");
    }
}
