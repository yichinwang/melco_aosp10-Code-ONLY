/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.*;
import static java.util.Arrays.asList;

/**
 * Log messages for libotacommon target
 */
public final class  LibOtaCommonLog {
    public static final class LogID {
        // BootControl Service (BCS)
        public static final Integer BC_SERVICE_NOT_FOUND              = 100;
        public static final Integer BC_SERVICE_NOT_RESPNDING          = 101;
        public static final Integer BC_GET_SLOT_ERROR                 = 102;
        public static final Integer BC_SLOT_IS                        = 103;
        public static final Integer BC_SET_SLOT_TO                    = 104;
        public static final Integer BC_SWAP_SLOT_ERROR                = 105;
        public static final Integer BC_IS_SLOT_BOOTABLE_RE            = 106;
        public static final Integer BC_SET_SLOT_AS_UNBOOTABLE_RE      = 107;
        public static final Integer BC_SLOT_SET_TO_UNBOOTABLE         = 108;
        public static final Integer BC_SET_ACTIVE_BOOT_SLOT_RE        = 109;
        public static final Integer BC_SLOT_SET_ACTIVE                = 110;
        public static final Integer BC_DIED_COOKIE_IS                 = 111;
        public static final Integer BC_GET_SLOT_NUMBER                = 112;
        public static final Integer BC_GET_SLOT_NUMBER_RE             = 113;
        public static final Integer BC_GET_SLOT_SUFFIX                = 114;
        public static final Integer BC_GET_SLOT_SUFFIX_RE             = 115;
        public static final Integer BC_IS_SLOT_SUCCESSFUL             = 116;
        public static final Integer BC_IS_SLOT_SUCCESSFUL_RE          = 117;
        public static final Integer BC_IS_SLOT_BOOTABLE               = 118;

        // HMIAdapter (HMIA)
        public static final Integer HMIA_GOT_WIFI_RELATED_INTENT      = 150;
        public static final Integer HMIA_GOT_OTA_CHECK_FOR_UPDATE_NOW = 151;
        public static final Integer HMIA_START_DOWNLOAD_RESPONCE_IS   = 152;
        public static final Integer HMIA_GOT_USB_RELATED_INTENT       = 153;
        public static final Integer HMIA_INTENT_SENT                  = 154;
        public static final Integer HMIA_EVENT_IGNORED                = 155;
        public static final Integer HMIA_MISSED_PARAMETER             = 156;
        public static final Integer HMIA_ERROR_SENT                   = 157;
        public static final Integer HMIA_COMMON_MESSAGE               = 158;

        // PackageInfoHelper (PH)
        public static final Integer PH_PKG_VERSION_UPDATED            = 175;
        public static final Integer PH_PKG_VERSION_UPDATE_FAILED      = 176;
        public static final Integer PH_VCPU_VERSION                   = 177;
        public static final Integer PH_SLOT_MCPU_VERSION              = 178;
        public static final Integer PH_PACKAGE_VERSION                = 179;
        public static final Integer PH_ERROR_IS                       = 180;

        // PackageUnpacker (PU)
        public static final Integer PU_OPEN_FILE_ERROR_IS             = 200;
        public static final Integer PU_EXTRACT_FWEKV_ERROR_IS         = 201;
        public static final Integer PU_DECRYPTION_ERROR               = 202;
        public static final Integer PU_VERIFYING_PATH_SIGN_CERT_ARE   = 203;
        public static final Integer PU_VERIFICATION_SUCCESS           = 204;
        public static final Integer PU_VERIFICATION_FAILED            = 205;
        public static final Integer PU_FILE_COPY_ERROR                = 206;
        public static final Integer PU_MCPU_DECRYPTION_SUCCESS        = 207;
        public static final Integer PU_MCPU_DECRYPTION_ERROR          = 208;
        public static final Integer PU_UNPACK_MCPU_ERROR              = 209;
        public static final Integer PU_MCPU_IGNORED_DELTA_ELEMENT     = 210;
        public static final Integer PU_UNPACK_MCPU_HEADER_ERROR       = 211;
        public static final Integer PU_SECURITY_MCPU_SIGNATURE_ERROR  = 212;
        public static final Integer PU_UNPACK_MCPU_FILELIST_ERROR_IS  = 213;
        public static final Integer PU_VCPU_COIED_BYTES_TO            = 214;
        public static final Integer PU_EXTRACT_VCPU_FILELIST_ERROR    = 215;
        public static final Integer PU_PARSE_VCPU_ERROR               = 216;
        public static final Integer PU_JSON_FILE_NOT_FOUND_ERROR_IS   = 217;
        public static final Integer PU_SECURITY_VCPU_SIGNATURE_ERROR  = 218;
        public static final Integer PU_VCPU_NO_SECURITY_SECTION_ERROR = 219;
        public static final Integer PU_UNPACK_VCPU_FILELIST_ERROR_IS  = 220;
        public static final Integer PU_VCPU_DECRYPTION_SUCCESS        = 221;
        public static final Integer PU_VCPU_DECRYPTION_ERROR          = 222;
        public static final Integer PU_LOAD_PACKAGE_HEADER_ERROR      = 223;
        public static final Integer PU_PARSE_PACKAGE_HEADER_ERROR_IS  = 224;
        public static final Integer PU_FILE_DELETE_ERROR_IS           = 225;
        public static final Integer ENCRYPTED_MCPU_FILE_PATH          = 226;
        public static final Integer FWEK_KEY_MCPU_FILE_PATH           = 227;
        public static final Integer DECRYPTED_MCPU_FILE_PATH          = 228;
        public static final Integer ENCRYPTED_VCPU_FILE_PATH          = 229;
        public static final Integer FWEK_KEY_VCPU_FILE_PATH           = 230;
        public static final Integer DECRYPTED_VCPU_FILE_PATH          = 231;
        public static final Integer PU_MCPU_IGNORED_MEMBER            = 232;
        public static final Integer PU_MCPU_PRESENT_MEMBER            = 233;
        public static final Integer PU_SIZE_OFFSET                    = 234;

        // PackageVersionInfo (PVI)
        public static final Integer PVI_NO_UPDATE                     = 257;
        public static final Integer PVI_VCPU_INTEGRITY_CHECK_ERROR    = 258;
        public static final Integer PVI_VCPU_INTEGRITY_CHECK_SUCCESS  = 259;
        public static final Integer PVI_PRINT_PACKAGE_VERSION         = 260;
        public static final Integer PVI_PRINT_MCPU_PACKAGE_VERSION    = 261;
        public static final Integer PVI_PRINT_MCPU_PN_MCPU            = 262;
        public static final Integer PVI_PRINT_MCPU_PN_VCPU            = 263;
        public static final Integer PVI_PRINT_VCPU_PN_VCPU            = 264;
        public static final Integer PVI_PRINT_PACKAGE_ERROR           = 265;
        public static final Integer PVI_PRINT_IS_VCPU_UPDATE_READY    = 266;
        public static final Integer PVI_PRINT_IS_MCPU_UPDATE_READY    = 267;
        public static final Integer PVI_PRINT_IS_FORCED_UPDATE        = 268;
        public static final Integer PVI_PRINT_UNPACK_BAD_FORMAT_VERSION = 269;

        // MCPUUpdaterGoogle (MUG)
        public static final Integer MUG_AGENT_FAILURE_IS              = 300;
        public static final Integer MUG_ON_STATUS_UPDATE_IS           = 301;
        public static final Integer MUG_ON_PAYLOAD_APP_COMPLETE_ERROR = 302;
        public static final Integer MUG_UPDATE_FINISHED               = 303;
        public static final Integer MUG_AGENT_ERROR_IS                = 304;
        public static final Integer MUG_UPDATE_FILE_IS                = 305;
        public static final Integer MUG_CORE_MAP_SIZE_IS              = 306;
        public static final Integer MUG_FILE_COPY_ERROR_IS            = 307;
        public static final Integer MUG_PAYLOAD_PROPERY_ENTRY_SIZE_IS = 308;
        public static final Integer MUG_ADD_LINE_TO_HEADER            = 309;
        public static final Integer MUG_METADATA_ENTRY_SIZE_IS        = 310;
        public static final Integer MUG_METADATA_ENTRY_NOT_FOUND      = 311;
        public static final Integer MUG_GENCONFIG_ERROR_IS            = 312;
        public static final Integer MUG_APPLY_PAYLOAD_ERROR_IS        = 313;
        public static final Integer MUG_UPDATE_CONFIG_ERROR           = 314;
        public static final Integer MUG_APPLY_SYNC_ERROR              = 315;

        // MCPUUpdaterRB (MUR)
        public static final Integer MUR_STARTING_UPDATE               = 350;
        public static final Integer MUR_UPDATE_FAILURE_IS             = 351;
        public static final Integer MUR_AGENT_AB_STARTED              = 352;
        public static final Integer MUR_AGENT_BA_STARTED              = 353;
        public static final Integer MUR_AGENT_INTERRUPT_ERROR_IS      = 354;
        public static final Integer MUR_AGENT_STOPED                  = 355;
        public static final Integer MUR_UPDATE_COMPLETED              = 356;
        public static final Integer MUR_ARGENT_REPORTED_ERROR         = 357;

        // UAHelper (UH)
        public static final Integer UH_ACCESS_RBUA_PROPRTIES_ERROR_IS = 400;
        public static final Integer UH_REMOVE_TMP_ARTIFACTS_ERROR_IS  = 401;
        public static final Integer UH_VALUE_FOR_KEY                  = 402;

        // UsbUpdateFileChecker
        public static final Integer UNABLE_TO_READ_USB_DRIVE          = 425;
        public static final Integer UPDATE_FILE_CHECKER               = 426;

        // CpuNotificationTask (CNT)
        public static final Integer CNT_REPLY_RECEIVED                = 450;
        public static final Integer CNT_REPLY_RECEIVED_ERROR          = 451;
        public static final Integer CNT_SEND_COMMAND_IS               = 452;
        public static final Integer CNT_IGNORING_SEND_COMMAND         = 453;
        public static final Integer CNT_USER_CHECK_FAIL_RESP_IGNORED  = 454;

        // EsmServiceManagerAdapter (ESM)
        public static final Integer ESM_BINDER_IS_NULL                = 475;
        public static final Integer ESM_CONNECTED                     = 476;
        public static final Integer ESM_DISCONNECTED                  = 477;
        public static final Integer ESM_CALL_TO_CONNECT               = 478;

        // VcpuInfoManager (VIM)
        public static final Integer VIM_ENG_MODE_REQUEST              = 480;
        public static final Integer VIM_ENG_MODE_REQUEST_PAYLOAD      = 481;
        public static final Integer VIM_ENG_MODE_REQUEST_FAILED       = 482;
        public static final Integer VIM_ENG_MODE_REPLY_CMD_PAYLOAD    = 483;

        // VCPUUpdater (VU)
        public static final Integer VU_ESM_BINDER_IS_NULL             = 504;
        public static final Integer VU_ESM_CONNECTED                  = 505;
        public static final Integer VU_CALL_CONNECT_TO_ESM            = 506;
        public static final Integer VU_CALL_CONNECT_TO_CPUCOMM        = 507;
        public static final Integer VU_CPUCOM_CONNECTED               = 508;
        public static final Integer VU_START_VCPU_UPDATE              = 509;
        public static final Integer VU_VPU_UPDATE_ERROR_IS            = 510;
        public static final Integer VU_DO_TASK_ERROR_IS               = 511;
        public static final Integer VU_DO_TASK_INTERRUPT_IS           = 512;
        public static final Integer VU_DO_TASK_TIMEOUT_IS             = 513;
        public static final Integer VU_START_SWDL                     = 514;
        public static final Integer VU_END_SWDL_SUCCESS               = 515;
        public static final Integer VU_PREPARE_TO_MOVE                = 516;
        public static final Integer VU_PREPARE_TO_MOVE_COMMAND_IS     = 517;
        public static final Integer VU_MAX_BLOCK_SIZE_ERROR           = 518;
        public static final Integer VU_ERASE_FLASH                    = 519;
        public static final Integer VU_ERASE_FLASH_COMMAND_PAYLOAD_IS = 520;
        public static final Integer VU_WRITE_FILE                     = 521;
        public static final Integer VU_INTERRUPT_ERROR                = 522;
        public static final Integer VU_OPEN_FILE_ERROR                = 523;
        public static final Integer VU_READ_FILE_ERROR                = 525;
        public static final Integer VU_BYTES_SENT                     = 526;
        public static final Integer VU_WRITE                          = 527;
        public static final Integer VU_SECURITY_CHECK                 = 528;
        public static final Integer VU_VCPU_UPDATE_STARTED            = 529;
        public static final Integer VU_UNATTENDED_VCPU_UPDATE_STARTED = 530;
        public static final Integer VU_END_SWDL_FAILURE               = 535;
        public static final Integer VU_SWDL_ERROR_NOTIFICATION        = 536;
        public static final Integer VU_DO_TASK_EXEC_TIMEOUT           = 537;

        // MelcoPL (MPL)
        public static final Integer MPL_ESM_GET_SERVICE_FAIL          = 540;
        public static final Integer MPL_VC_CONNECT_FAIL               = 541;
        public static final Integer MPL_CPUC_CONNECT_FAIL             = 542;
        public static final Integer MPL_CPUC_ERROR                    = 543;
        public static final Integer MPL_GET_ROOT_CERTIFICATE_PATH     = 544;
        public static final Integer MPL_GET_DEV_MODEL                 = 545;
        public static final Integer MPL_GET_MANUFACTURER              = 546;
        public static final Integer MPL_GET_FW_ID                     = 547;
        public static final Integer MPL_GET_FW_VERSION                = 548;
        public static final Integer MPL_GET_VIN_READ_ERROR            = 549;
        public static final Integer MPL_GET_VIN                       = 550;
        public static final Integer MPL_GET_BEARER                    = 551;
        public static final Integer MPL_GET_PKG_VERSION               = 552;
        public static final Integer MPL_SET_SW_VERSION_ERROR          = 553;
        public static final Integer MPL_VC_MANAGER_NULL               = 554;
        public static final Integer MPL_GET_VC_BYTES_SIZE_FAIL        = 555;
        public static final Integer MPL_GET_VC_BYTES_FAIL             = 556;
        public static final Integer MPL_GET_VC_STRING_FAIL            = 557;
        public static final Integer MPL_GET_VC_STRING_SUCCESS         = 558;
        public static final Integer MPL_GET_FREE_SPACE_FAIL           = 559;
        public static final Integer MPL_SET_PKG_VERSION_ERROR         = 560;
        public static final Integer MPL_GET_SW_VERSION                = 561;
        public static final Integer MPL_FREE_SPACE_AVAIL              = 562;
        public static final Integer MPL_DELETE_TEMP_ARTIFACTS         = 563;
        public static final Integer MPL_AUTO_UPDATE_STATUS            = 564;
        public static final Integer MPL_AUTO_UPDATE_DISABLED          = 565;
        public static final Integer MPL_GET_VC_BYTE_FAIL              = 566;
        public static final Integer MPL_GET_VC_BYTE_SUCCESS           = 567;
        public static final Integer MPL_EXCEPTION_IS                  = 568;
        public static final Integer MPL_SET_UPDATE_STATUS             = 569;
        public static final Integer MPL_GET_ECUSN                     = 570;
        public static final Integer MPL_GET_CAN_ARCHI                 = 571;
        public static final Integer MPL_GET_HW_NUMBER                 = 572;
        public static final Integer SCOMO_ID                          = 573;

        public static final Integer MPL_GET_MODEL_CODE                      = 574;
        public static final Integer MPL_GET_CAN_ARCHI_BY_MODEL              = 575;
        public static final Integer MPL_CALL_STACK                          = 576;
        public static final Integer MPL_CALL_STACK_ENTRY                    = 577;
        public static final Integer MPL_GET_DIAG_PN_TABLE_READ_ERROR        = 578;
        public static final Integer MPL_GET_DIAG_PN_TABLE_ENTRY             = 580;
        public static final Integer MPL_GET_DIAG_PN_TABLE_ENTRY_NOT_FOUND   = 581;
        public static final Integer MPL_GET_VEHICLE_LINE_ID                 = 582;
        public static final Integer MPL_GENERAL                             = 583;
        public static final Integer MPL_GET_VEHICLE_MODEL_NAME              = 584;

        // MelcoSecurityPL
        public static final Integer MSPL_EXCEPTION_IS                 = 590;
        public static final Integer MSPL_GET_FCA_CERTIFICATE_PATH     = 591;
        public static final Integer MSPL_GET_RB_CERTIFICATE_PATH      = 592;
        public static final Integer MPL_GET_ECU_NODE_ADDRESS          = 593;
        public static final Integer MSPL_GET_ECU_KEY_ALIAS            = 594;
        public static final Integer MSPL_GET_CERTIFICATE_CHAIN_SIZE   = 595;
        public static final Integer MSPL_GET_X509_CERTIFICATE         = 596;
        public static final Integer MSPL_KEY_ENTRY_IS_NOT_PRESENT     = 597;
        public static final Integer MSPL_SIGNATURE_SHA256_WITH_RSA    = 598;
        public static final Integer MSPL_SIGNATURE_VERIFIED           = 599;

        // LogDog related messages
        public static final Integer LD_REMOTE_EXCEPTION               = 600;
        public static final Integer LD_SNAPSHOT_REQUESTED             = 601;
        public static final Integer LD_VDM_LOG_FILE_ACCESS_EXCEPTION  = 602;
        public static final Integer LD_COPY_VDM_LOG_FILE_EXCEPTION    = 603;
        public static final Integer LD_COPY_CUSTOM_LOG_FILE_EXCEPTION = 604;

        // Infotainment State Manager Adapter (ISM)
        public static final Integer ISM_BINDER_IS_NULL                = 625;
        public static final Integer ISM_CONNECTED                     = 626;
        public static final Integer ISM_EXCEPTION_IS                  = 627;
        public static final Integer ISM_CONNECT_TO_SERVICE            = 628;
        public static final Integer ISM_REPORT_VCPU_STATE_CHANGE      = 629;
        public static final Integer ISM_REPORT_FOTA_STATE_CHANGE      = 630;
        public static final Integer ISM_REPORT_MOTA_STATE_CHANGE      = 631;
        public static final Integer ISM_REPORT_TBM_STATE_CHANGE       = 632;
        public static final Integer ISM_REPORT_LOCK_STATE_CHANGE      = 633;
        public static final Integer ISM_SUBSCRIBED_FOR_REAR_CAMERA_STATE_CHANGE    = 635;
        public static final Integer ISM_UNSUBSCRIBED_FROM_REAR_CAMERA_STATE_CHANGE = 636;
        public static final Integer ISM_SUBSCRIBED_FOR_SYSTEM_STATE_CHANGE         = 637;
        public static final Integer ISM_UNSUBSCRIBED_FROM_SYSTEM_STATE_CHANGE      = 638;
        public static final Integer ISM_REAR_CAMERA_STATE_REQUESTED   = 640;
        public static final Integer ISM_FOTA_STATE_REQUESTED          = 641;

        //VpsManagerListener
        public static final Integer VPS_MANAGER_STOP_PROCESSING       = 651;
        public static final Integer VPS_MANAGER_IS_NULL               = 652;
        public static final Integer VPS_MANAGER_EXCEPTION             = 653;

        // UpdateSyncLock
        public static final Integer UPDATE_SYNC_LOCK_GENERAL          = 673;

        // UpdateArbiter
        public static final Integer UA_MESSAGE_GENERAL                = 674;
        public static final Integer UA_CREATE_NEW_FILE_EXCEPTION      = 675;
        public static final Integer UA_DELETE_FILE_ERROR              = 676;

        // ELockFile
        public static final Integer LF_CREATE_NEW_FILE_EXCEPTION      = 677;
        public static final Integer LF_DELETE_FILE_ERROR              = 678;

        // UsbReceiver
        public static final Integer UR_ACTION_MEDIA_MOUNTED           = 680;
        public static final Integer UR_STORAGE_IS_NOT_REMOVABLE       = 681;
        public static final Integer UR_STORAGE_PATH                   = 682;
        public static final Integer UR_ACTION_MEDIA_EJECT             = 683;

        // DoorStateHandler
        public static final Integer DOOR_STATE_HANDLER                = 690;

        // ArbiterService
        public static final Integer ARBITER_SERVICE_EVENT_MESSAGE     = 710;

        // SystemStateSM
        public static final Integer SYSTEM_STATE_GENERAL_MESSAGE      = 711;

        // PersistentStore
        public static final Integer PS_READ_KEY_INTEGER_VALUE         = 715;
        public static final Integer PS_READ_KEY_LONG_VALUE            = 716;
        public static final Integer PS_READ_KEY_BOOLEAN_VALUE         = 717;
        public static final Integer PS_READ_KEY_STRING_VALUE          = 718;
        public static final Integer PS_WRITE_KEY_INTEGER_VALUE        = 719;
        public static final Integer PS_WRITE_KEY_LONG_VALUE           = 720;
        public static final Integer PS_WRITE_KEY_BOOLEAN_VALUE        = 721;
        public static final Integer PS_WRITE_KEY_STRING_VALUE         = 722;
        public static final Integer PS_REMOVE_KEY                     = 723;

        // PersistentClock
        public static final Integer PC_START_CLOCK                    = 730;
        public static final Integer PC_STOP_CLOCK                     = 731;
        public static final Integer PC_IS_TIME_PASSED                 = 732;

        // SharedPersistentStore
        public static final Integer SPS_READ_DATA                     = 750;
        public static final Integer SPS_WRITE_DATA                    = 751;
        public static final Integer SPS_REMOVE_KEY                    = 752;
        public static final Integer SPS_ERROR_IS                      = 753;
        public static final Integer SPS_KEY_IN_USE                    = 754;
        public static final Integer SPS_PARSE_ERROR                   = 755;

        // General common String type message
        public static final Integer GENERAL_STRING                    = 800;

        //LogDog Error
        public static final Integer MLOG_ERROR                        = 810;

        // SiriusXMUpdater
        public static final Integer SXM_SERVICE_CONNECTED             = 900;
        public static final Integer SXM_REQ_STRING                    = 901;
        public static final Integer SXM_SERVICE_CONN_EXC              = 902;
        public static final Integer SXM_SERVICE_DISCONNECTED          = 903;
        public static final Integer SXM_MESSAGE_TIMEOUT               = 904;
        public static final Integer SXM_PROGRESS_UPD                  = 905;
        public static final Integer SXM_STATUS_UPD                    = 906;
        public static final Integer SXM_CONNECTED                     = 907;
        public static final Integer SXM_GENERAL                       = 908;

        //FeatureSet
        public static final Integer FeatureSetReturnValue             = 950;
        public static final Integer FeatureSetInternalError           = 951;
        public static final Integer FeatureSetNotAvailable            = 952;

        //EthernetEndpointUpdater(EEU)
        public static final Integer EEU_GENERAL                       = 980;
        public static final Integer EEU_BIND_EPM                      = 981;
        public static final Integer EEU_UNBIND_EPM                    = 982;
        public static final Integer EEU_EPM_CONNECTED                 = 983;
        public static final Integer EEU_EPM_DISCONNECTED              = 984;
        public static final Integer EEU_REQ_RESULT                    = 985;
        public static final Integer EEU_CALLBACK_RESULT               = 986;
        public static final Integer EEU_SERVICE_CONN_EXC              = 987;
        public static final Integer EEU_MESSAGE_UPDATE_TIMEOUT        = 988;
        public static final Integer EEU_MESSAGE_ROLLBACK_TIMEOUT      = 989;
        public static final Integer EEU_CALLBACK_IS_NULL              = 990;

    }

    public static List<LogFormat> logMessageFormats = asList(
        // BootControl (BC)
        new LogFormat(LogID.BC_SERVICE_NOT_FOUND,
            "BootControl: getBootCtlService: boot control hal service not found. Failed to start?"),
        new LogFormat(LogID.BC_SERVICE_NOT_RESPNDING,
            "BootControl: getBootCtlService: boot control hal service not responding!"),
        new LogFormat(LogID.BC_GET_SLOT_ERROR,
            "BootControl: cant get current slot!"),
        new LogFormat(LogID.BC_SLOT_IS,
            "BootControl: current active slot is %d",
            asList(new DisplayTypeDecInt("Slot"))),
        new LogFormat(LogID.BC_SET_SLOT_TO,
            "BootControl: active slot is set to %d",
            asList(new DisplayTypeDecInt("Slot"))),
        new LogFormat(LogID.BC_SWAP_SLOT_ERROR,
            "BootControl: cant swap slots"),
        new LogFormat(LogID.BC_IS_SLOT_BOOTABLE_RE,
            "BootControl: isSlotBootable: RemoteException %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.BC_SET_SLOT_AS_UNBOOTABLE_RE,
            "BootControl: setSlotAsUnbootable: RemoteException %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.BC_SLOT_SET_TO_UNBOOTABLE,
            "BootControl: setSlotAsUnbootable: Slot is set to unbootable %d",
            asList(new DisplayTypeDecInt("Slot"))),
        new LogFormat(LogID.BC_SET_ACTIVE_BOOT_SLOT_RE,
            "BootControl: setActiveBootSlot: RemoteException %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.BC_SLOT_SET_ACTIVE,
            "BootControl: setActiveBootSlot: Slot is set active %d",
            asList(new DisplayTypeDecInt("Slot"))),
        new LogFormat(LogID.BC_DIED_COOKIE_IS,
            "BootControl: got IBootControl hal service died cookie: %d", // TODO: fix casting from long
            asList(new DisplayTypeDecInt("Cookie"))),
        new LogFormat(LogID.BC_GET_SLOT_NUMBER,
            "BootControl: slots quantity is %d",
            asList(new DisplayTypeDecInt("numSlots"))),
        new LogFormat(LogID.BC_GET_SLOT_NUMBER_RE,
            "BootControl: getSlotsQuantity: RemoteException %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.BC_GET_SLOT_SUFFIX,
            "BootControl: suffix of the slot %d is %s",
            asList(new DisplayTypeDecInt("Slot"),
            new DisplayTypeString(128, "Suffix"))),
        new LogFormat(LogID.BC_GET_SLOT_SUFFIX_RE,
            "BootControl: getSuffix(%d): RemoteException %s",
            asList(new DisplayTypeDecInt("Slot"),
            new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.BC_IS_SLOT_SUCCESSFUL,
            "BootControl: is slot %d marked as successful: %s",
            asList(new DisplayTypeDecInt("Slot"),
            new DisplayTypeString(128, "IsMarkedSuccessfull"))),
        new LogFormat(LogID.BC_IS_SLOT_SUCCESSFUL_RE,
            "BootControl: isSlotMarkedSuccessful(%d): RemoteException %s",
            asList(new DisplayTypeDecInt("Slot"),
            new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.BC_IS_SLOT_BOOTABLE,
            "BootControl: is slot %d bootable: %s",
            asList(new DisplayTypeDecInt("Slot"),
            new DisplayTypeString(128, "IsBootable"))),

            // HMIAdapter (HMIA)
        new LogFormat(LogID.HMIA_GOT_WIFI_RELATED_INTENT,
            "HMIAdapter: got WIFI related category intent: %s",
            asList(new DisplayTypeString(128, "Intent"))),
        new LogFormat(LogID.HMIA_GOT_OTA_CHECK_FOR_UPDATE_NOW,
            "HMIAdapter: received ACTION_OTA_CHECK_FOR_UPDATE_NOW"),
        new LogFormat(LogID.HMIA_START_DOWNLOAD_RESPONCE_IS,
            "HMIAdapter: ACTION_OTA_DM_START_DOWNLOAD_RESPONSE: %d [0 - rejected / 1 - accepted]", // TODO: fix casting from boolean
            asList(new DisplayTypeDecInt("Response"))),
        new LogFormat(LogID.HMIA_GOT_USB_RELATED_INTENT,
            "HMIAdapter: got USB related category intent: %s",
            asList(new DisplayTypeString(128, "Intent"))),
        new LogFormat(LogID.HMIA_INTENT_SENT,
            "HMIAdapter: intent sent to HMI, intent: %s",
            asList(new DisplayTypeString(128, "Intent"))),
        new LogFormat(LogID.HMIA_EVENT_IGNORED,
            "HMIAdapter: HMI event is ignored %d",
            asList(new DisplayTypeDecInt("Event"))),
        new LogFormat(LogID.HMIA_MISSED_PARAMETER,
            "HMIAdapter: Missed parameter for the %s intent action",
            asList(new DisplayTypeString(128, "IntentAction"))),

        new LogFormat(LogID.HMIA_ERROR_SENT,
            "HMIAdapter: error sent to HMI: %d, %s",
            asList(new DisplayTypeDecInt("ErrorCode"),
                   new DisplayTypeString(128, "ErrorMsg"))),
        new LogFormat(LogID.HMIA_COMMON_MESSAGE,
            "HMIAdapter: %s",
            asList(new DisplayTypeString(128, "Msg"))),

        // PackageInfoHelper (PH)
        new LogFormat(LogID.PH_PKG_VERSION_UPDATED,
            "PackageInfoHelper: Package version updated by %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.PH_PKG_VERSION_UPDATE_FAILED,
            "PackageInfoHelper: Package version update failed with %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.PH_VCPU_VERSION,
            "PackageInfoHelper: VCPU version %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.PH_SLOT_MCPU_VERSION,
            "PackageInfoHelper: Slot %d MCPU version %s",
            asList(new DisplayTypeDecInt("Slot"),
                    new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.PH_PACKAGE_VERSION,
            "PackageInfoHelper: Package version %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.PH_ERROR_IS,
            "PackageInfoHelper: error: %s",
            asList(new DisplayTypeString(128, "Error"))),

        // PackageUnpacker (PU)
        new LogFormat(LogID.PU_OPEN_FILE_ERROR_IS,
            "PackageUnpacker: failed to open file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.PU_EXTRACT_FWEKV_ERROR_IS,
            "PackageUnpacker: extractFWEKV() error: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.PU_DECRYPTION_ERROR,
            "PackageUnpacker: decryption failed: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.PU_VERIFYING_PATH_SIGN_CERT_ARE,
            "PackageUnpacker: verifying file: %s",
            asList(new DisplayTypeString(128, "Msg"))),
        new LogFormat(LogID.PU_VERIFICATION_SUCCESS,
            "PackageUnpacker: verification success!"),
        new LogFormat(LogID.PU_VERIFICATION_FAILED,
            "PackageUnpacker: verification failed: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.PU_FILE_COPY_ERROR,
            "PackageUnpacker: fileCopy(), %s",
            asList(new DisplayTypeString(256, "Msg"))),
        new LogFormat(LogID.PU_MCPU_DECRYPTION_SUCCESS,
            "PackageUnpacker: MCPU decrypted successfully!"),
        new LogFormat(LogID.PU_MCPU_DECRYPTION_ERROR,
            "PackageUnpacker: MCPU decryption failed!"),
        new LogFormat(LogID.PU_UNPACK_MCPU_ERROR,
            "PackageUnpacker: MCPU part of package is wrong!"),
        new LogFormat(LogID.PU_MCPU_IGNORED_DELTA_ELEMENT,
            "PackageUnpacker: using delta.mld instead of deltaElement: %s, this file has been ignored.",
            asList(new DisplayTypeString(128, "Delta element"))),
        new LogFormat(LogID.PU_UNPACK_MCPU_HEADER_ERROR,
            "PackageUnpacker: delta M header not found!"),
        new LogFormat(LogID.PU_SECURITY_MCPU_SIGNATURE_ERROR,
            "PackageUnpacker: delta M verification failed!"),
        new LogFormat(LogID.PU_UNPACK_MCPU_FILELIST_ERROR_IS,
            "PackageUnpacker: failed to parseMCPU with error: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.PU_VCPU_COIED_BYTES_TO,
            "PackageUnpacker: VCPUPackage: copied: %d bytes to: %s",
            asList(new DisplayTypeDecInt("Bytes"),
                    new DisplayTypeString(128, "Destination"))),
        new LogFormat(LogID.PU_EXTRACT_VCPU_FILELIST_ERROR,
            "PackageUnpacker: extract VCPU FileList failed!"),
        new LogFormat(LogID.PU_PARSE_VCPU_ERROR,
            "PackageUnpacker: parse VCPU failed!"),
        new LogFormat(LogID.PU_JSON_FILE_NOT_FOUND_ERROR_IS,
            "PackageUnpacker: Json not found at the: %s",
            asList(new DisplayTypeString(128, "Path"))),
        new LogFormat(LogID.PU_SECURITY_VCPU_SIGNATURE_ERROR,
            "PackageUnpacker: VCPU: verification failed but we are ignoring result and going further"),
        new LogFormat(LogID.PU_VCPU_NO_SECURITY_SECTION_ERROR,
            "PackageUnpacker: VCPU: no security section found for file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.PU_UNPACK_VCPU_FILELIST_ERROR_IS,
            "PackageUnpacker: failed to parse VCPU with error: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.PU_VCPU_DECRYPTION_SUCCESS,
            "PackageUnpacker: VCPU decrypted successfully!"),
        new LogFormat(LogID.PU_VCPU_DECRYPTION_ERROR,
            "PackageUnpacker: VCPU decryption failed!"),
        new LogFormat(LogID.PU_LOAD_PACKAGE_HEADER_ERROR,
            "PackageUnpacker: package header not found!"),
        new LogFormat(LogID.PU_PARSE_PACKAGE_HEADER_ERROR_IS,
            "PackageUnpacker: package header parser error: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.PU_FILE_DELETE_ERROR_IS,
            "PackageUnpacker: cant delete file: %s",
            asList(new DisplayTypeString(128, "Msg"))),
        new LogFormat(LogID.ENCRYPTED_MCPU_FILE_PATH,
            "PackageUnpacker: Encrypted M-CPU file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.FWEK_KEY_MCPU_FILE_PATH,
            "PackageUnpacker: FWEK key M-CPU: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.DECRYPTED_MCPU_FILE_PATH,
            "PackageUnpacker: Decrypted M-CPU file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.ENCRYPTED_VCPU_FILE_PATH,
            "PackageUnpacker: Encrypted V-CPU file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.FWEK_KEY_VCPU_FILE_PATH,
            "PackageUnpacker: FWEK key V-CPU: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.DECRYPTED_VCPU_FILE_PATH,
            "PackageUnpacker: Decrypted V-CPU file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.PU_MCPU_IGNORED_MEMBER,
            "PackageUnpacker: MCPU package member ignored: %s",
            asList(new DisplayTypeString(128, "MemberName"))),
        new LogFormat(LogID.PU_MCPU_PRESENT_MEMBER,
            "PackageUnpacker: MCPU package member present: %s",
            asList(new DisplayTypeString(128, "MemberName"))),
        new LogFormat(LogID.PU_SIZE_OFFSET,
            "PackageUnpacker: var %s",
            asList(new DisplayTypeString(128, "Variable"))),

        // PackageVersionInfo (PVI)
        new LogFormat(LogID.PVI_NO_UPDATE,
            "PackageVersionInfo: update not needed. Current package version: %s",
            asList(new DisplayTypeString(128, "Package Version"))),
        new LogFormat(LogID.PVI_VCPU_INTEGRITY_CHECK_ERROR,
            "PackageVersionInfo: %d: VCPU data integrity check failed %s",
            asList(new DisplayTypeDecInt("DlVC_UC"),
                    new DisplayTypeString(128, "Msg"))),
        new LogFormat(LogID.PVI_VCPU_INTEGRITY_CHECK_SUCCESS,
            "PackageVersionInfo: %d: VCPU data integrity is OK on %s",
            asList(new DisplayTypeDecInt("DlVC_UC"),
                    new DisplayTypeString(128, "vcpuSoftware_PN_VCPU"))),
        new LogFormat(LogID.PVI_PRINT_PACKAGE_VERSION,
            "PackageVersionInfo: package version: %s",
            asList(new DisplayTypeString(128, "Package Version"))),
        new LogFormat(LogID.PVI_PRINT_MCPU_PACKAGE_VERSION,
            "PackageVersionInfo: MCPU header: package version: %s",
            asList(new DisplayTypeString(128, "MCPU Package Version"))),
        new LogFormat(LogID.PVI_PRINT_MCPU_PN_MCPU,
            "PackageVersionInfo: MCPU header: PN_MCPU: %s",
            asList(new DisplayTypeString(128, "mcpuSoftware_PN_MCPU"))),
        new LogFormat(LogID.PVI_PRINT_MCPU_PN_VCPU,
            "PackageVersionInfo: MCPU header: PN_VCPU: %s",
            asList(new DisplayTypeString(128, "mcpuSoftware_PN_VCPU"))),
        new LogFormat(LogID.PVI_PRINT_VCPU_PN_VCPU,
            "PackageVersionInfo: VCPU header: DlVC_UC: %d.bin, PN_VCPU: %s",
            asList(new DisplayTypeDecInt("DlVC_UC"),
                    new DisplayTypeString(128, "PN_VCPU"))),
        new LogFormat(LogID.PVI_PRINT_PACKAGE_ERROR,
            "PackageVersionInfo: package error, with code: %d",
            asList(new DisplayTypeDecInt("Error code"))),
        new LogFormat(LogID.PVI_PRINT_IS_VCPU_UPDATE_READY,
            "PackageVersionInfo: isVCPUUpdateReady: %d [0 - not ready / 1 - ready]", // TODO: fix cast from boolean
            asList(new DisplayTypeDecInt("Is VCPU update ready"))),
        new LogFormat(LogID.PVI_PRINT_IS_MCPU_UPDATE_READY,
            "PackageVersionInfo: isMCPUUpdateReady: %d [0 - not ready / 1 - ready]", // TODO: fix cast from boolean
            asList(new DisplayTypeDecInt("Is MCPU update ready"))),
        new LogFormat(LogID.PVI_PRINT_IS_FORCED_UPDATE,
            "PackageVersionInfo: isRollbackIgnored: %d [0 - no / 1 - yes]", // TODO: fix cast from boolean
            asList(new DisplayTypeDecInt("Is forced update"))),
        new LogFormat(LogID.PVI_PRINT_UNPACK_BAD_FORMAT_VERSION,
            "PackageVersionInfo: MCPU unpack error bad format version"),

        // MCPUUpdaterGoogle (MUG)
        new LogFormat(LogID.MUG_AGENT_FAILURE_IS,
            "MCPUUpdaterGoogle: update agent failure code: %d, msg: %s",
            asList(new DisplayTypeDecInt("Error code"),
                    new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.MUG_ON_STATUS_UPDATE_IS,
            "MCPUUpdaterGoogle: onStatusUpdate: %d, percent: %f %%",
            asList(new DisplayTypeDecInt("Return code"),
                    new DisplayTypeFloat("Percent"))),
        new LogFormat(LogID.MUG_ON_PAYLOAD_APP_COMPLETE_ERROR,
            "MCPUUpdaterGoogle: onPayloadApplicationComplete(errorCode: %d)",
            asList(new DisplayTypeDecInt("Error code"))),
        new LogFormat(LogID.MUG_UPDATE_FINISHED,
            "MCPUUpdaterGoogle: MCPU update finished!"),
        new LogFormat(LogID.MUG_AGENT_ERROR_IS,
            "MCPUUpdaterGoogle: agent reported error: %d",
            asList(new DisplayTypeDecInt("Error code"))),
        new LogFormat(LogID.MUG_UPDATE_FILE_IS,
            "MCPUUpdaterGoogle: update file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.MUG_CORE_MAP_SIZE_IS,
            "MCPUUpdaterGoogle: core_map size: %d", // TODO: fix cast from long
            asList(new DisplayTypeDecInt("Size"))),
        new LogFormat(LogID.MUG_FILE_COPY_ERROR_IS,
            "MCPUUpdaterGoogle: fileCopy() error: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.MUG_PAYLOAD_PROPERY_ENTRY_SIZE_IS,
            "MCPUUpdaterGoogle: payloadPropertiesEntry size: %d", // TODO: fix cast from long
            asList(new DisplayTypeDecInt("Size"))),
        new LogFormat(LogID.MUG_ADD_LINE_TO_HEADER,
            "MCPUUpdaterGoogle: add line to header: %s",
            asList(new DisplayTypeString(128, "Line"))),
        new LogFormat(LogID.MUG_METADATA_ENTRY_SIZE_IS,
            "MCPUUpdaterGoogle: metadataEntry size: %d", // TODO: fix cast from long
            asList(new DisplayTypeDecInt("Size"))),
        new LogFormat(LogID.MUG_METADATA_ENTRY_NOT_FOUND,
            "MCPUUpdaterGoogle: metadataEntry not found!"),
        new LogFormat(LogID.MUG_GENCONFIG_ERROR_IS,
            "MCPUUpdaterGoogle: genConfig() exception: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.MUG_APPLY_PAYLOAD_ERROR_IS,
            "MCPUUpdaterGoogle: UpdateEngine failed to applyPayload, exception: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.MUG_UPDATE_CONFIG_ERROR,
            "MCPUUpdaterGoogle: update config failed!"),
        new LogFormat(LogID.MUG_APPLY_SYNC_ERROR,
            "MCPUUpdaterGoogle: UpdateEngine failed to apply sync: %s",
            asList(new DisplayTypeString(128, "Error"))),

        // MCPUUpdaterRB (MUR)
        new LogFormat(LogID.MUR_STARTING_UPDATE,
            "MCPUUpdaterRB: starting MCPU update..."),
        new LogFormat(LogID.MUR_UPDATE_FAILURE_IS,
            "MCPUUpdaterRB: update failure code: %d, msg: %s",
            asList(new DisplayTypeDecInt("Error code"),
                    new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.MUR_AGENT_AB_STARTED,
            "MCPUUpdaterRB: ub_ua_ab agent started"),
        new LogFormat(LogID.MUR_AGENT_BA_STARTED,
            "MCPUUpdaterRB: ub_ua_ba agent started"),
        new LogFormat(LogID.MUR_AGENT_INTERRUPT_ERROR_IS,
            "MCPUUpdaterRB: Interrupted during agent launch completion with exception: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.MUR_AGENT_STOPED,
            "MCPUUpdaterRB: agent stopped"),
        new LogFormat(LogID.MUR_UPDATE_COMPLETED,
            "MCPUUpdaterRB: update completed"),
        new LogFormat(LogID.MUR_ARGENT_REPORTED_ERROR,
            "MCPUUpdaterRB: agent reported error with code: %d",
            asList(new DisplayTypeDecInt("Error code"))),

        // UAHelper (UH)
        new LogFormat(LogID.UH_ACCESS_RBUA_PROPRTIES_ERROR_IS,
            "UAHelper: cant access rb_ua properties: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.UH_REMOVE_TMP_ARTIFACTS_ERROR_IS,
            "UAHelper: cant remove temporary artifacts: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.UH_VALUE_FOR_KEY,
            "UAHelper: %s",
            asList(new DisplayTypeString(128, "Msg"))),

        // UsbUpdateFileChecker
        new LogFormat(LogID.UNABLE_TO_READ_USB_DRIVE,
            "UsbUpdateFileChecker: Unable to read USB drive. %s",
            asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.UPDATE_FILE_CHECKER,
            "UsbUpdateFileChecker: %s",
            asList(new DisplayTypeString(128, "Message"))),

        // CpuNotificationTask (CNT)
        new LogFormat(LogID.CNT_REPLY_RECEIVED,
            "CpuNotificationTask: reply received: [0x%02x, 0x%02x]",
            asList(new DisplayTypeHexInt("Command"),
                    new DisplayTypeHexInt("Subcommand"))),
        new LogFormat(LogID.CNT_REPLY_RECEIVED_ERROR,
            "CpuNotificationTask: error %d received: [0x%02x, 0x%02x]",
            asList(new DisplayTypeDecInt("Error code"),
                    new DisplayTypeHexInt("Command"),
                    new DisplayTypeHexInt("Subcommand"))),
        new LogFormat(LogID.CNT_SEND_COMMAND_IS,
            "CpuNotificationTask: sending command: [0x%02x, 0x%02x]",
            asList(new DisplayTypeHexInt("Command"),
                    new DisplayTypeHexInt("Subcommand"))),
        new LogFormat(LogID.CNT_IGNORING_SEND_COMMAND,
            "CpuNotificationTask: ignoring send command. Just waiting for notification"),
        new LogFormat(LogID.CNT_USER_CHECK_FAIL_RESP_IGNORED,
            "CpuNotificationTask: user-defined check failed, ignore command: [0x%02x, 0x%02x], payload: %s",
            asList(new DisplayTypeHexInt("Command"),
                    new DisplayTypeHexInt("Subcommand"),
                    new DisplayTypeString(128, "Payload"))),

        // EsmServiceManagerAdapter (ESM)
        new LogFormat(LogID.ESM_BINDER_IS_NULL,
                "EsmServiceManagerAdapter: ESM binder is null!"),
        new LogFormat(LogID.ESM_CONNECTED,
                "EsmServiceManagerAdapter: ESM connected!"),
        new LogFormat(LogID.ESM_DISCONNECTED,
                "EsmServiceManagerAdapter: ESM disconnected!"),
        new LogFormat(LogID.ESM_CALL_TO_CONNECT,
                "EsmServiceManagerAdapter: connect to ESM!"),

        // VcpuInfoManager (VIM)
        new LogFormat(LogID.VIM_ENG_MODE_REQUEST,
            "VcpuInfoManager: ENGINEERING MODE REQUEST"),
        new LogFormat(LogID.VIM_ENG_MODE_REQUEST_PAYLOAD,
            "VcpuInfoManager: Engineering mode request command payload is %s",
            asList(new DisplayTypeString(128, "Request"))),
        new LogFormat(LogID.VIM_ENG_MODE_REQUEST_FAILED,
            "VcpuInfoManager: Engineering mode request has failed. %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.VIM_ENG_MODE_REPLY_CMD_PAYLOAD,
            "VcpuInfoManager: Engineering mode reply command payload is %s",
            asList(new DisplayTypeString(128, "Data"))),

        // VCPUUpdater (VU)
        new LogFormat(LogID.VU_ESM_BINDER_IS_NULL,
            "VCPUUpdater: ESM binder is null!"),
        new LogFormat(LogID.VU_ESM_CONNECTED,
            "VCPUUpdater: ESM connected!"),
        new LogFormat(LogID.VU_CALL_CONNECT_TO_ESM,
            "VCPUUpdater: connect to ESM!"),
        new LogFormat(LogID.VU_CALL_CONNECT_TO_CPUCOMM,
            "VCPUUpdater: connect to CpuComm!"),
        new LogFormat(LogID.VU_CPUCOM_CONNECTED,
            "VCPUUpdater: CpuComm connected!"),
        new LogFormat(LogID.VU_START_VCPU_UPDATE,
            "VCPUUpdater: starting VCPU update..."),
        new LogFormat(LogID.VU_VPU_UPDATE_ERROR_IS,
            "VCPUUpdater: update fail with exception: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.VU_DO_TASK_ERROR_IS,
            "VCPUUpdater: task failed, retry: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.VU_DO_TASK_INTERRUPT_IS,
            "VCPUUpdater: task failed, interrupted, retry: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.VU_DO_TASK_TIMEOUT_IS,
            "VCPUUpdater: task failed, timeout, retry: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.VU_START_SWDL,
            "VCPUUpdater: start SWDL"),
        new LogFormat(LogID.VU_END_SWDL_SUCCESS,
            "VCPUUpdater: end SWDL success"),
        new LogFormat(LogID.VU_END_SWDL_FAILURE,
            "VCPUUpdater: end SWDL failure"),
        new LogFormat(LogID.VU_SWDL_ERROR_NOTIFICATION,
            "VCPUUpdater: SWDL error notification"),
        new LogFormat(LogID.VU_DO_TASK_EXEC_TIMEOUT,
                "VCPUUpdater: task execution timeout expired: %d",
                asList(new DisplayTypeDecInt("Timeout"))),
        new LogFormat(LogID.VU_PREPARE_TO_MOVE,
            "VCPUUpdater: PREPARE_TO_MOVE"),
        new LogFormat(LogID.VU_PREPARE_TO_MOVE_COMMAND_IS,
            "VCPUUpdater: PREPARE_TO_MOVE command reported max block size: %d [0x%02x, 0x%02x]",
            asList(new DisplayTypeDecInt("Size"),
                    new DisplayTypeHexInt("Command"),
                    new DisplayTypeHexInt("Subcommand"))),
        new LogFormat(LogID.VU_MAX_BLOCK_SIZE_ERROR,
            "VCPUUpdater: PREPARE_TO_MOVE command did not report max block size"),
        new LogFormat(LogID.VU_ERASE_FLASH,
            "VCPUUpdater: ERASE FLASH"),
        new LogFormat(LogID.VU_ERASE_FLASH_COMMAND_PAYLOAD_IS,
            "VCPUUpdater: erase flash command payload is %s",
            asList(new DisplayTypeString(128, "Data"))),
        new LogFormat(LogID.VU_WRITE_FILE,
            "VCPUUpdater: file write: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.VU_INTERRUPT_ERROR,
            "VCPUUpdater: InterruptedException: %s",
            asList(new DisplayTypeString(128, "Error"))),

        new LogFormat(LogID.VU_OPEN_FILE_ERROR,
            "VCPUUpdater: filed to open file: %s",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.VU_READ_FILE_ERROR,
            "VCPUUpdater: filed to open file: %s",
            asList(new DisplayTypeString(128, "File"))),

        new LogFormat(LogID.VU_BYTES_SENT,
            "VCPUUpdater: bytes were sent %d, filename: %s",
            asList(new DisplayTypeDecInt("Bytes"),
                    new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.VU_WRITE,
            "VCPUUpdater: WRITE"),
        new LogFormat(LogID.VU_SECURITY_CHECK,
            "VCPUUpdater: SECURITY CHECK"),
        new LogFormat(LogID.VU_VCPU_UPDATE_STARTED,
            "VCPUUpdater: Starting VCPU update to version: %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.VU_UNATTENDED_VCPU_UPDATE_STARTED,
            "VCPUUpdater: Starting unattended VCPU update to version %s",
            asList(new DisplayTypeString(128, "Version"))),

        // MelcoPL (MPL)
        new LogFormat(LogID.MPL_ESM_GET_SERVICE_FAIL,
            "MelcoPL: Esm get service return null"),
        new LogFormat(LogID.MPL_VC_CONNECT_FAIL,
            "MelcoPL: cant connect to Vehicle config service"),
        new LogFormat(LogID.MPL_CPUC_CONNECT_FAIL,
            "MelcoPL: cannot connect to CpuCom service"),
        new LogFormat(LogID.MPL_CPUC_ERROR,
            "MelcoPL: error: %d cmd: %d subcmd: %d",
            asList(new DisplayTypeDecInt("Error code"),
                    new DisplayTypeHexInt("Command"),
                    new DisplayTypeHexInt("Subcommand"))),
        new LogFormat(LogID.MPL_GET_ROOT_CERTIFICATE_PATH,
            "MelcoPL: getRootCertificatePath(): %s",
            asList(new DisplayTypeString(128, "Certificate"))),
        new LogFormat(LogID.MPL_GET_DEV_MODEL,
            "MelcoPL: getDevModel(): %s",
            asList(new DisplayTypeString(128, "devModel"))),
        new LogFormat(LogID.MPL_GET_MANUFACTURER,
            "MelcoPL: getManufacturer(): %s",
            asList(new DisplayTypeString(128, "Manufacturer"))),
        new LogFormat(LogID.MPL_GET_FW_ID,
            "MelcoPL: getFwId(): %s",
            asList(new DisplayTypeString(128, "FwId"))),
        new LogFormat(LogID.MPL_GET_FW_VERSION,
            "MelcoPL: getFwVersion(): %s",
            asList(new DisplayTypeString(128, "FwVersion"))),
        new LogFormat(LogID.MPL_GET_VIN_READ_ERROR,
            "MelcoPL: getVin(): Error reading file %s",
            asList(new DisplayTypeString(128, "Msg"))),
        new LogFormat(LogID.MPL_GET_VIN,
            "MelcoPL: getVin(): %s",
            asList(new DisplayTypeString(128, "VIN"))),
        new LogFormat(LogID.MPL_GET_BEARER,
            "MelcoPL: getBearer(): %s",
            asList(new DisplayTypeString(128, "Bearer"))),
        new LogFormat(LogID.MPL_GET_PKG_VERSION,
            "MelcoPL: Get %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.MPL_SET_SW_VERSION_ERROR,
            "MelcoPL: bad part number version string %s",
            asList(new DisplayTypeString(128, "Package version"))),
        new LogFormat(LogID.MPL_VC_MANAGER_NULL,
            "MelcoPL: VehicleConfigManager is null"),
        new LogFormat(LogID.MPL_GET_VC_BYTES_SIZE_FAIL,
            "MelcoPL: get %s failed",
            asList(new DisplayTypeString(128, "Key"))),
        new LogFormat(LogID.MPL_GET_VC_BYTES_FAIL,
            "MelcoPL: get %s failed: %d",
            asList(new DisplayTypeString(128, "Key"),
                    new DisplayTypeDecInt("Result"))),
        new LogFormat(LogID.MPL_GET_VC_STRING_FAIL,
            "MelcoPL: get %s failed: %d",
            asList(new DisplayTypeString(128, "Key"),
                    new DisplayTypeDecInt("Result"))),
        new LogFormat(LogID.MPL_GET_VC_STRING_SUCCESS,
            "MelcoPL: get %s success: %d",
            asList(new DisplayTypeString(128, "Key"),
                    new DisplayTypeDecInt("Result"))),
        new LogFormat(LogID.MPL_GET_FREE_SPACE_FAIL,
            "MelcoPL: Cant get free space: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.MPL_SET_PKG_VERSION_ERROR,
            "MelcoPL: bad package version string %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.MPL_GET_SW_VERSION,
            "MelcoPL: Get %s",
            asList(new DisplayTypeString(128, "Version String"))),
        new LogFormat(LogID.MPL_FREE_SPACE_AVAIL,
            "MelcoPL: Free space available %s",
            asList(new DisplayTypeString(128, "Size"))),
        new LogFormat(LogID.MPL_DELETE_TEMP_ARTIFACTS,
            "MelcoPL: deleteTempArtifacts() file: %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.MPL_AUTO_UPDATE_STATUS,
            "MelcoPL: automatic USB update status - enabled"),
        new LogFormat(LogID.MPL_AUTO_UPDATE_DISABLED,
            "MelcoPL: automatic USB update was disabled"),
        new LogFormat(LogID.MPL_GET_VC_BYTE_FAIL,
            "MelcoPL: get %s failed: %d",
            asList(new DisplayTypeString(128, "Key"),
                    new DisplayTypeDecInt("Result"))),
        new LogFormat(LogID.MPL_GET_VC_BYTE_SUCCESS,
            "MelcoPL: get %s success: %d",
            asList(new DisplayTypeString(128, "Key"),
                    new DisplayTypeDecInt("Result"))),
        new LogFormat(LogID.MPL_EXCEPTION_IS,
            "MelcoPL: WifiModeServiceManager RemoteException: %s",
            asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.MPL_SET_UPDATE_STATUS,
            "MelcoPL: Set update status: %d",
            asList(new DisplayTypeDecInt("Status"))),

        new LogFormat(LogID.MPL_GET_ECUSN,
            "MelcoPL: getECUSN(): %s",
            asList(new DisplayTypeString(128, "ECUSN"))),

        new LogFormat(LogID.MPL_GET_CAN_ARCHI,
            "MelcoPL: getCanArchitecture(): %s",
            asList(new DisplayTypeString(128, "CAN_ARCHI"))),
        new LogFormat(LogID.MPL_GET_HW_NUMBER,
            "MelcoPL: getHWNumber(): %s",
            asList(new DisplayTypeString(128, "HW_NUMBER"))),
        new LogFormat(LogID.SCOMO_ID,
            "SCOMO_ID: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.MPL_GET_MODEL_CODE,
                "MelcoPL: getModelCode: %s",
                asList(new DisplayTypeString(128, "Value"))),

        new LogFormat(LogID.MPL_GET_CAN_ARCHI_BY_MODEL,
            "MelcoPL: getCanArchitecture by model code %s",
            asList(new DisplayTypeString(128, "Value"))),

        new LogFormat(LogID.MPL_CALL_STACK,
                "MelcoPL: Call stack:"),
        new LogFormat(LogID.MPL_CALL_STACK_ENTRY,
                "MelcoPL: --- %s",
                asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.MPL_GET_DIAG_PN_TABLE_READ_ERROR,
                "MelcoPL: Error reading Diag PN Table file %s",
                asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.MPL_GET_DIAG_PN_TABLE_ENTRY_NOT_FOUND,
                "MelcoPL: Diag PN Table file %s",
                asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.MPL_GET_DIAG_PN_TABLE_ENTRY,
                "MelcoPL: %s",
                asList(new DisplayTypeString(128, "Msg"))),
        new LogFormat(LogID.MPL_GET_VEHICLE_LINE_ID,
                "MelcoPL: Model line ID: %d",
                asList(new DisplayTypeDecInt("Value"))),
        new LogFormat(LogID.MPL_GENERAL,
                "MelcoPL: %s",
                asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.MPL_GET_VEHICLE_MODEL_NAME,
                "MelcoPL: Model name: %s",
                asList(new DisplayTypeString(128, "Value"))),

        // MelcoSecurityPL
        new LogFormat(LogID.MSPL_EXCEPTION_IS,
                "MelcoSecurityPL: Exception: %s",
                asList(new DisplayTypeString(128, "Exception"))),

        new LogFormat(LogID.MSPL_GET_FCA_CERTIFICATE_PATH,
            "MelcoSecurityPL: getFCACertificatePath()"),
        new LogFormat(LogID.MSPL_GET_RB_CERTIFICATE_PATH,
                "MelcoSecurityPL: getRedBendCertificatePath()"),
        new LogFormat(LogID.MPL_GET_ECU_NODE_ADDRESS,
            "MelcoPL: Get ECU node address: %s",
             asList(new DisplayTypeString(128, "ECU node address"))),
        new LogFormat(LogID.MSPL_GET_ECU_KEY_ALIAS,
            "MelcoSecurityPL: ECU GetKeyAlias: %s",
            asList(new DisplayTypeString(128, "KeyAlias"))),
        new LogFormat(LogID.MSPL_GET_CERTIFICATE_CHAIN_SIZE,
            "MelcoSecurityPL: getX509CertificateChainSize size: %d",
            asList(new DisplayTypeDecInt( "CertificateChainSize"))),
        new LogFormat(LogID.MSPL_GET_X509_CERTIFICATE,
            "MelcoSecurityPL: getX509Certificate: %s",
            asList(new DisplayTypeString(128, "Certificate"))),
        new LogFormat(LogID.MSPL_KEY_ENTRY_IS_NOT_PRESENT,
            "MelcoSecurityPL: KeyStore: key entry is not present"),
        new LogFormat(LogID.MSPL_SIGNATURE_SHA256_WITH_RSA,
            "MelcoSecurityPL: signatureSHA256withRSA: %s",
            asList(new DisplayTypeString(128, "Signature"))),
        new LogFormat(LogID.MSPL_SIGNATURE_VERIFIED,
            "MelcoSecurityPL: signature verified: %s",
            asList(new DisplayTypeString(128, "Verification status"))),

        // LogDog related messages
        new LogFormat(LogID.LD_REMOTE_EXCEPTION,
            "Logdog: Access to logdog failed due to remote exception: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.LD_SNAPSHOT_REQUESTED,
            "Logdog: Snapshot requested"),
        new LogFormat(LogID.LD_VDM_LOG_FILE_ACCESS_EXCEPTION,
            "Logdog: Accessing vdm log file failed: %s",
            asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.LD_COPY_VDM_LOG_FILE_EXCEPTION,
            "Logdog: Copying vdm log file to logdog failed: %s",
            asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.LD_COPY_CUSTOM_LOG_FILE_EXCEPTION,
            "Logdog: Copying custom log file to logdog failed: %s",
            asList(new DisplayTypeString(128, "Exception"))),

        // Infotainment State Manager Adapter (ISM)
        new LogFormat(LogID.ISM_BINDER_IS_NULL,
            "ISMAdapter: ISM binder is null! (not an error during unattended VCPU update because it is no chance to get ISM object)"),
        new LogFormat(LogID.ISM_CONNECTED,
            "ISMAdapter: ISM connected!"),
        new LogFormat(LogID.ISM_EXCEPTION_IS,
            "ISMAdapter: ISM RemoteException: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.ISM_CONNECT_TO_SERVICE,
            "ISMAdapter: connect to ISM!"),
        new LogFormat(LogID.ISM_REPORT_VCPU_STATE_CHANGE,
            "ISMAdapter: report VCPU state change to ISM: %s",
            asList(new DisplayTypeString(128, "State"))),
        new LogFormat(LogID.ISM_REPORT_FOTA_STATE_CHANGE,
            "ISMAdapter: report FOTA state change to ISM: %s",
            asList(new DisplayTypeString(128, "State"))),
        new LogFormat(LogID.ISM_REPORT_MOTA_STATE_CHANGE,
            "ISMAdapter: report MOTA state change to ISM: %s",
            asList(new DisplayTypeString(128, "State"))),
        new LogFormat(LogID.ISM_REPORT_TBM_STATE_CHANGE,
            "ISMAdapter: report TBM state change to ISM: %s",
            asList(new DisplayTypeString(128, "State"))),
        new LogFormat(LogID.ISM_REPORT_LOCK_STATE_CHANGE,
            "ISMAdapter: report LOCK state change to ISM: %s",
            asList(new DisplayTypeString(128, "State"))),
        new LogFormat(LogID.ISM_SUBSCRIBED_FOR_REAR_CAMERA_STATE_CHANGE,
            "ISMAdapter: subscribed for rear camera state change"),
        new LogFormat(LogID.ISM_UNSUBSCRIBED_FROM_REAR_CAMERA_STATE_CHANGE,
            "ISMAdapter: unsubscribed from rear camera state change"),
        new LogFormat(LogID.ISM_SUBSCRIBED_FOR_SYSTEM_STATE_CHANGE,
            "ISMAdapter: subscribed for system state change"),
        new LogFormat(LogID.ISM_UNSUBSCRIBED_FROM_SYSTEM_STATE_CHANGE,
            "ISMAdapter: unsubscribed from system state change"),
        new LogFormat(LogID.ISM_REAR_CAMERA_STATE_REQUESTED,
            "ISMAdapter: Rear camera state requested: %s",
            asList(new DisplayTypeString(128, "State"))),
        new LogFormat(LogID.ISM_FOTA_STATE_REQUESTED,
            "ISMAdapter: FOTA state: %s",
            asList(new DisplayTypeString(128, "State"))),

        // VpsManagerListener
        new LogFormat(LogID.VPS_MANAGER_STOP_PROCESSING,
            "VpsManagerListener: stop processing complete"),
        new LogFormat(LogID.VPS_MANAGER_IS_NULL,
            "VpsManagerListener: mVpsManager is null"),
        new LogFormat(LogID.VPS_MANAGER_EXCEPTION,
            "VpsManagerListener: VPSManager RemoteException: %s",
            asList(new DisplayTypeString(128, "Error"))),

        // UpdateArbiter
        new LogFormat(LogID.UA_MESSAGE_GENERAL,
            "UpdateArbiter: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.UA_CREATE_NEW_FILE_EXCEPTION,
            "UpdateArbiter: Create new file IOException: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.UA_DELETE_FILE_ERROR,
            "UpdateArbiter: Lock file: \"/data/vendor/ota/usbupdateservice/update.lock\" may not be removed"),

        // UpdateSyncLock
        new LogFormat(LogID.UPDATE_SYNC_LOCK_GENERAL,
                "UpdateSyncLock: %s",
                asList(new DisplayTypeString(128, "Message"))),

        // ELockFile
        new LogFormat(LogID.LF_CREATE_NEW_FILE_EXCEPTION,
            "LockFile: Create new file IOException: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.LF_DELETE_FILE_ERROR,
            "LockFile: Lock file may not be removed: \"%s\"",
            asList(new DisplayTypeString(128, "FilePath"))),

        // UsbReceiver
        new LogFormat(LogID.UR_ACTION_MEDIA_MOUNTED,
            "UsbReceiver: ACTION_MEDIA_MOUNTED"),
        new LogFormat(LogID.UR_STORAGE_IS_NOT_REMOVABLE,
            "UsbReceiver: The storage is not removable"),
        new LogFormat(LogID.UR_STORAGE_PATH,
            "UsbReceiver: USB mass storage path: %s",
            asList(new DisplayTypeString(128, "Path"))),
        new LogFormat(LogID.UR_ACTION_MEDIA_EJECT,
            "UsbReceiver: ACTION_MEDIA_EJECT"),

        // DoorStateHandler
        new LogFormat(LogID.DOOR_STATE_HANDLER,
            "DoorStateHandler: %s",
            asList(new DisplayTypeString(128, "Message"))),

        // ArbiterService
        new LogFormat(LogID.ARBITER_SERVICE_EVENT_MESSAGE,
            "ArbiterService: %s",
            asList(new DisplayTypeString(128, "Message"))),

        // SystemStateSM
        new LogFormat(LogID.SYSTEM_STATE_GENERAL_MESSAGE,
                "SystemStateSM: %s",
                asList(new DisplayTypeString(128, "Message"))),

        // PersistentStore
        new LogFormat(LogID.PS_READ_KEY_INTEGER_VALUE,
            "PersistentStore: read integer key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_READ_KEY_LONG_VALUE,
            "PersistentStore: read long key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_READ_KEY_BOOLEAN_VALUE,
            "PersistentStore: read boolean key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_READ_KEY_STRING_VALUE,
            "PersistentStore: read String key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_WRITE_KEY_INTEGER_VALUE,
            "PersistentStore: write integer key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_WRITE_KEY_LONG_VALUE,
            "PersistentStore: write long key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_WRITE_KEY_BOOLEAN_VALUE,
            "PersistentStore: write boolean key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_WRITE_KEY_STRING_VALUE,
            "PersistentStore: write String key: %s",
            asList(new DisplayTypeString(128, "Value"))),
        new LogFormat(LogID.PS_REMOVE_KEY,
            "PersistentStore: Remove %s",
            asList(new DisplayTypeString(128, "Key"))),

        // PersistentClock
        new LogFormat(LogID.PC_START_CLOCK,
            "PersistentClock: Start clock"),
        new LogFormat(LogID.PC_STOP_CLOCK,
            "PersistentClock: Stop clock"),
        new LogFormat(LogID.PC_IS_TIME_PASSED,
            "PersistentClock: Is time passed: %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.GENERAL_STRING,
            "Common library info: %s",
            asList(new DisplayTypeString(128, "Info"))),

        // SharedPersistentStore
        new LogFormat(LogID.SPS_READ_DATA,
            "SharedPersistentStore: read %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.SPS_WRITE_DATA,
            "SharedPersistentStore: %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.SPS_REMOVE_KEY,
            "SharedPersistentStore: remove %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.SPS_ERROR_IS,
                "SharedPersistentStore: Error: %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.SPS_KEY_IN_USE,
            "SharedPersistentStore: key %s",
            asList(new DisplayTypeString(128, "In use"))),
        new LogFormat(LogID.SPS_PARSE_ERROR,
            "SharedPersistentStore: Parse error, data: %s",
            asList(new DisplayTypeString(128, "Error"))),

        // LogDog error
        new LogFormat(LogID.MLOG_ERROR,
             "MLog error: %s",
             asList(new DisplayTypeString(128, "Error"))),

        // SiriusXMUpdater
        new LogFormat(LogID.SXM_SERVICE_CONNECTED,
            "SiriusXMService connected"),
        new LogFormat(LogID.SXM_REQ_STRING,
            "RequestSiriusUpdate result=%s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.SXM_SERVICE_CONN_EXC,
            "onServiceConnected: RemoteException %s",
            asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.SXM_SERVICE_DISCONNECTED,
            "onServiceDisconnected"),
        new LogFormat(LogID.SXM_MESSAGE_TIMEOUT,
            "MESSAGE_TIMEOUT"),
        new LogFormat(LogID.SXM_PROGRESS_UPD,
            "onProgressUpdate: %d",
            asList(new DisplayTypeDecInt("Progress"))),
        new LogFormat(LogID.SXM_STATUS_UPD,
            "onStatusUpdate: %d",
            asList(new DisplayTypeDecInt("Status"))),
        new LogFormat(LogID.SXM_CONNECTED,
            "SXM connected"),
        new LogFormat(LogID.SXM_GENERAL,
                "SiriusXMUpdater: %s",
                asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.FeatureSetNotAvailable,
                "WifiUpdateService: FeatureSet is not available"),
        new LogFormat(LogID.FeatureSetInternalError,
                "WifiUpdateService: FeatureSet internal error"),
        new LogFormat(LogID.FeatureSetReturnValue,
                "WifiUpdateService: Feature set value: %s",
                asList(new DisplayTypeString(128, "Value"))),

        // EthernetEndpointUpdater(EEU)
        new LogFormat(LogID.EEU_GENERAL,
                "EthernetEndpointUpdater: %s",
                asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.EEU_BIND_EPM,
                "EthernetEndpointUpdater: bind to EndPointManager"),
        new LogFormat(LogID.EEU_UNBIND_EPM,
                "EthernetEndpointUpdater: unbind from EndPointManager"),
        new LogFormat(LogID.EEU_EPM_CONNECTED,
                "EthernetEndpointUpdater: EndPointManager connected"),
        new LogFormat(LogID.EEU_EPM_DISCONNECTED,
                "EthernetEndpointUpdater: EndPointManager disconnected"),
        new LogFormat(LogID.EEU_REQ_RESULT,
                "EthernetEndpointUpdater: startUpdate request result=%s",
                asList(new DisplayTypeString(128, "Request Result"))),
        new LogFormat(LogID.EEU_CALLBACK_RESULT,
                "EthernetEndpointUpdater: startUpdate callback result=%s",
                asList(new DisplayTypeString(128, "CallBack Result"))),
        new LogFormat(LogID.EEU_SERVICE_CONN_EXC,
                "EthernetEndpointUpdater: onServiceConnected RemoteException %s",
                asList(new DisplayTypeString(128, "Exception"))),
        new LogFormat(LogID.EEU_MESSAGE_UPDATE_TIMEOUT,
                "EthernetEndpointUpdater: triggered update timeout"),
        new LogFormat(LogID.EEU_MESSAGE_ROLLBACK_TIMEOUT,
                "EthernetEndpointUpdater: triggered rollback timeout"),
        new LogFormat(LogID.EEU_CALLBACK_IS_NULL,
                "EthernetEndpointUpdater: callback result is NULL -> %s",
                asList(new DisplayTypeString(128, "Exception")))
    );
}
