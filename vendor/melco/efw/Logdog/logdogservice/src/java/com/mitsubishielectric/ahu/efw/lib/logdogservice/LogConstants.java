/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

/**
 * Constant definitions for cyclic log output.
 */
public class LogConstants {

    private LogConstants() {
        throw new IllegalStateException("Constant class");
    }

    public static final int LOG_STRING_MAX_LENGTH           = 64;
    public static final int LOG_PATH_STRING_MAX_LENGTH      = 128;

    /**
     * Function ID for Logdog service
     */
    public static final int LOGDOG_FID = 1029;

    // LogdogServiceControler
    public static final int LOGID_LSC_INIT_CONTROLLER                           = 0x10010;
    public static final int LOGID_LSC_REQ_BACKUP                                = 0x10020;
    public static final int LOGID_LSC_REQ_BACKUP_ERROR                          = 0x10021;
    public static final int LOGID_LSC_REQ_SCREENSHOT                            = 0x10040;
    public static final int LOGID_LSC_REQ_SCREENSHOT_ERROR                      = 0x10041;
    public static final int LOGID_LSC_CAPTURE_SCREEN_IMAGE                      = 0x10050;
    public static final int LOGID_LSC_CAPTURE_SCREEN_IMAGE_ERROR                = 0x10051;
    public static final int LOGID_LSC_NOTIFY_CONFIG_CHANGE                      = 0x10070;
    public static final int LOGID_LSC_NOTIFY_CONFIG_CHANGE_ERROR                = 0x10071;
    public static final int LOGID_LSC_NOTIFY_TIME_UPDATE                        = 0x10080;
    public static final int LOGID_LSC_NOTIFY_TIME_UPDATE_ERROR                  = 0x10081;
    public static final int LOGID_LSC_NOTIFY_PIN_RULESET_RESULT                 = 0x10090;
    public static final int LOGID_LSC_NOTIFY_PIN_RULESET_RESULT_ERROR           = 0x10091;
    public static final int LOGID_LSC_SET_EXTLOGGING_ENABLED                    = 0x100A0;
    public static final int LOGID_LSC_SET_EXTLOGGING_ENABLED_ERROR              = 0x100A1;
    public static final int LOGID_LSC_GET_EXTLOGGING_ENABLED                    = 0x100B0;
    public static final int LOGID_LSC_GET_EXTLOGGING_ENABLED_ERROR              = 0x100B1;
    public static final int LOGID_LSC_REQ_SNAPSHOT_LOG                          = 0x100D0;
    public static final int LOGID_LSC_REQ_SNAPSHOT_LOG_ERROR                    = 0x100D1;
    public static final int LOGID_LSC_SET_LISTENER                              = 0x100E0;
    public static final int LOGID_LSC_SET_DIAG_LISTENER                         = 0x100F0;
    public static final int LOGID_LSC_GET_SYSTEM_INFO                           = 0x10100;
    public static final int LOGID_LSC_GET_SYSTEM_INFO_ERROR                     = 0x10101;
    public static final int LOGID_LSC_GET_SERIALNO                              = 0x10110;
    public static final int LOGID_LSC_GET_SERIALNO_ERROR                        = 0x10111;
    public static final int LOGID_LSC_BACKUP_EVENT_LOG                          = 0x10112;
    public static final int LOGID_LSC_BACKUP_EVENT_LOG_ERROR                    = 0x10113;
    public static final int LOGID_LSC_DST_PATH_NOT_FOUND_ERR                    = 0x10114;
    public static final int LOGID_LSC_SRC_PATH_EXISTS                           = 0x10115;
    public static final int LOGID_LSC_WIFI_LOG_EXCEPTION                        = 0x10116;


    // LogdogServiceControler -> LogdogFileCollectionManager
    public static final int LOGID_LSC_SET_FILECOLLECTION_LISTENER               = 0x10120;
    public static final int LOGID_LSC_SET_FILECOLLECTION_LISTENER_TRACE         = 0x10121;
    public static final int LOGID_LSC_REMOVE_FILECOLLECTION_STATE               = 0x10130;
    public static final int LOGID_LSC_REMOVE_FILECOLLECTION_STATE_TRACE         = 0x10131;
    public static final int LOGID_LSC_COLLECT_FILES                             = 0x10140;
    public static final int LOGID_LSC_COLLECT_FILES_ERROR                       = 0x10141;  // unused
    public static final int LOGID_LSC_COLLECT_FILES_EXCEPTION                   = 0x10142;
    public static final int LOGID_LSC_COLLECT_FILES_TRACE                       = 0x10143;
    public static final int LOGID_LSC_NOTIFY_LOGGING_COMPLETE                   = 0x10150;
    public static final int LOGID_LSC_NOTIFY_LOGGING_COMPLETE_ERROR             = 0x10151;
    public static final int LOGID_LSC_NOTIFY_LOGGING_COMPLETE_TRACE             = 0x10152;
    public static final int LOGID_LSC_COPY_COLLECT_FILES                        = 0x10160;
    public static final int LOGID_LSC_COPY_COLLECT_FILES_ERROR                  = 0x10161;
    public static final int LOGID_LSC_COPY_COLLECT_FILES_MKDIR_ERROR            = 0x10162;
    public static final int LOGID_LSC_COPY_COLLECT_FILES_EXCEPTION              = 0x10163;

    public static final int LOGID_LSC_GET_BT_LOG                                = 0x10180;
    public static final int LOGID_LSC_GET_BT_LOG_DSTDIR_ERROR                   = 0x10181;
    public static final int LOGID_LSC_GET_BT_LOG_CP_ERROR                       = 0x10182;
    public static final int LOGID_LSC_GET_BT_LOG_EXC_ERROR                      = 0x10183;

    public static final int LOGID_LSC_SET_IS_SYSTEM_RESET                       = 0x10200;
    public static final int LOGID_LSC_SET_ESM_BINDER                            = 0x10300;

    // LogdogServiceControler -> LogdogFileCollectionManager -> LogdogFileCollectionThread
    public static final int LOGID_LFCT_CONSTRUCTOR                              = 0x11010;
    public static final int LOGID_LFCT_ON_BACKUP_TRIGGERD                       = 0x11020;
    public static final int LOGID_LFCT_ON_BACKUP_TRIGGERD_EXCEPTION             = 0x11021;
    public static final int LOGID_LFCT_FILE_COLLECTION                          = 0x11030;
    public static final int LOGID_LFCT_FILE_COLLECTION_INTERRUPTED              = 0x11031;
    public static final int LOGID_LFCT_FILE_COLLECTION_COMPLETE                 = 0x11032;
    public static final int LOGID_LFCT_FILE_COLLECTION_TRACE                    = 0x11033;

    public static final int LOGID_LSC_NOTIFY_BACKUP_START                       = 0x20010;
    public static final int LOGID_LSC_NOTIFY_BACKUP_START_ERROR                 = 0x20011;
    public static final int LOGID_LSC_NOTIFY_BACKUP_RESULT                      = 0x20020;
    public static final int LOGID_LSC_NOTIFY_BACKUP_RESULT_ERROR                = 0x20021;
    public static final int LOGID_LSC_NOTIFY_SCREENSHOT_RESULT                  = 0x20030;
    public static final int LOGID_LSC_NOTIFY_SCREENSHOT_RESULT_ERROR            = 0x20031;
    public static final int LOGID_LSC_NOTIFY_CONFIG_CHANGE_RESULT               = 0x20040;
    public static final int LOGID_LSC_NOTIFY_CONFIG_CHANGE_RESULT_ERROR         = 0x20041;
    public static final int LOGID_LSC_REQUEST_PIN_RULESET                       = 0x20050;
    public static final int LOGID_LSC_REQUEST_PIN_RULESET_ERROR                 = 0x20051;
    public static final int LOGID_LSC_RESULT_PIN_RULESET                        = 0x20052;
    public static final int LOGID_LSC_NOTIFY_EXTLOGGING_ENABLED                 = 0x20060;
    public static final int LOGID_LSC_NOTIFY_EXTLOGGING_ENABLED_ERROR           = 0x20061;
    public static final int LOGID_LSC_DMN_REQ_FOR_COLLECTING_SYSTEM_INFO        = 0x20070;
    public static final int LOGID_LSC_NOTIFY_COLLECTED_INFO_ERROR               = 0x20071;
    public static final int LOGID_LSC_NOTIFY_COLLECTED_INFO                     = 0x20072;
    public static final int LOGID_LSC_PIN_RULESET_GET_INTERFACE_NAME_LOOP       = 0x20081;
    public static final int LOGID_LSC_PIN_RULESET_GET_INTERFACE_NAME_LOOP_OUT   = 0x20082;
    public static final int LOGID_LSC_PIN_RULESET_GET_INTERFACE_NAME_ERROR      = 0x20083;
    public static final int LOGID_LSC_GET_FIREWALL_SERVICE_MANAGER_ERROR        = 0x20084;
    public static final int LOGID_LSC_GET_EXTNETWORK_SERVICE_MANAGER_ERROR      = 0x20085;
    public static final int LOGID_LSC_NOTIFY_BACKUP_START_DIAG                  = 0x20090;
    public static final int LOGID_LSC_NOTIFY_BACKUP_START_DIAG_ERROR            = 0x20091;
    public static final int LOGID_LSC_NOTIFY_BACKUP_RESULT_DIAG                 = 0x200A0;
    public static final int LOGID_LSC_NOTIFY_BACKUP_RESULT_DIAG_ERROR           = 0x200A1;
    public static final int LOGID_LSC_NOTIFY_SCREENSHOT_RESULT_DIAG             = 0x200B0;
    public static final int LOGID_LSC_NOTIFY_SCREENSHOT_RESULT_DIAG_ERROR       = 0x200B1;
    public static final int LOGID_LSC_SET_PERMISSION_ERROR                      = 0x200B2;
    public static final int LOGID_LSC_SET_OWNER_GROUP_ERROR                     = 0x200B3;
    public static final int LOGID_LSN_NOTIFY_PERIODIC_LOGGING_DIAG              = 0x200C0;

    // LogdogManager
    public static final int LOGID_LMG_CONSTRUCTOR                               = 0x30010;
    public static final int LOGID_LMG_SET_BINDER                                = 0x30020;
    public static final int LOGID_LMG_NULL_BINDER_ERROR                         = 0x30021;
    public static final int LOGID_LMG_REGISTER_LISTENER                         = 0x30030;
    public static final int LOGID_LMG_REGISTER_LISTENER_EXCEPTION               = 0x30031;
    public static final int LOGID_LMG_UNREGISTER_LISTENER                       = 0x30040;
    public static final int LOGID_LMG_UNREGISTER_LISTENER_EXCEPTION             = 0x30041;
    public static final int LOGID_LMG_REQ_BACKUP                                = 0x30050;
    public static final int LOGID_LMG_REQ_BACKUP_NULL_SERVICE_ERROR             = 0x30051;
    public static final int LOGID_LMG_REQ_BACKUP_EXCEPTION                      = 0x30052;
    public static final int LOGID_LMG_REQ_SCREENSHOT                            = 0x30060;
    public static final int LOGID_LMG_REQ_SCREENSHOT_NULL_SERVICE_ERROR         = 0x30061;
    public static final int LOGID_LMG_REQ_SCREENSHOT_EXCEPTION                  = 0x30062;
    public static final int LOGID_LMG_NOTIFY_CONF_CHANGE                        = 0x30070;
    public static final int LOGID_LMG_NOTIFY_CONF_CHANGE_NULL_SERVICE_ERROR     = 0x30071;
    public static final int LOGID_LMG_NOTIFY_CONF_CHANGE_EXCEPTION              = 0x30072;
    public static final int LOGID_LMG_SET_EXTLOGGING_ENABLED                    = 0x30080;
    public static final int LOGID_LMG_SET_EXTLOGGING_ENABLED_NULL_SERVICE_ERROR = 0x30081;
    public static final int LOGID_LMG_SET_EXTLOGGING_ENABLED_EXCEPTION          = 0x30082;
    public static final int LOGID_LMG_GET_EXTLOGGING_ENABLED                    = 0x30090;
    public static final int LOGID_LMG_GET_EXTLOGGING_ENABLED_NULL_SERVICE_ERROR = 0x30091;
    public static final int LOGID_LMG_GET_EXTLOGGING_ENABLED_EXCEPTION          = 0x30092;
    public static final int LOGID_LMG_ARGUMENT_ERROR                            = 0x31010;

    // LogdogLogRequestManager
    public static final int LOGID_LRM_CONSTRUCTOR                               = 0x32010;
    public static final int LOGID_LRM_SET_BINDER                                = 0x32020;
    public static final int LOGID_LRM_NULL_BINDER_ERROR                         = 0x32021;
    public static final int LOGID_LRM_REQUEST_SNAPSHOT_LOG                      = 0x32030;
    public static final int LOGID_LRM_REQUEST_SNAPSHOT_LOG_ERROR                = 0x32031;
    public static final int LOGID_LRM_REQUEST_SNAPSHOT_LOG_EXCEPTION            = 0x32032;
    public static final int LOGID_LRM_BACHUP_EVENT_LOG                          = 0x32040;
    public static final int LOGID_LRM_BACHUP_EVENT_LOG_ERROR                    = 0x32041;
    public static final int LOGID_LRM_BACHUP_EVENT_LOG_EXCEPTION                = 0x32042;

    // LogdogFileCollectionManager
    public static final int LOGID_LFCM_CONSTRUCTOR                              = 0x33010;
    public static final int LOGID_LFCM_CONSTRUCTOR_ERROR                        = 0x33011;
    public static final int LOGID_LFCM_SET_BINDER                               = 0x33020;
    public static final int LOGID_LFCM_NULL_BINDER_ERROR                        = 0x33021;
    public static final int LOGID_LFCM_REGISTER_LISTENER                        = 0x33030;
    public static final int LOGID_LFCM_REGISTER_LISTENER_ERROR                  = 0x33031;
    public static final int LOGID_LFCM_REGISTER_LISTENER_EXCEPTION              = 0x33032;
    public static final int LOGID_LFCM_REGISTER_LISTENER_SUCCESS                = 0x33033;
    public static final int LOGID_LFCM_UNREGISTER_LISTENER                      = 0x33040;
    public static final int LOGID_LFCM_UNREGISTER_LISTENER_EXCEPTION            = 0x33041;
    public static final int LOGID_LFCM_NOTIFY_LOGGING_COMPLETE                  = 0x33050;
    public static final int LOGID_LFCM_NOTIFY_LOGGING_COMPLETE_ERROR            = 0x33051;
    public static final int LOGID_LFCM_NOTIFY_LOGGING_COMPLETE_EXCEPTION        = 0x33052;

    // LogdogService
    public static final int LOGID_LSV_CONSTRUCTOR                               = 0x40010;
    public static final int LOGID_LSV_CONSTRUCTOR_WARN                          = 0x40011;
    public static final int LOGID_LFCM_CONSTRUCTOR_TRACE                        = 0x40012;
    public static final int LOGID_LSV_ON_BIND                                   = 0x40020;
    public static final int LOGID_LSV_ON_START_COMMAND                          = 0x40030;
    public static final int LOGID_LSV_ON_START_COMMAND_EXCEPTION                = 0x40031;
    public static final int LOGID_LSV_ON_START_COMMAND_VPS_SUBSCRIBE            = 0x40032;
    public static final int LOGID_LSV_ONAPPSTART_START                          = 0x40040;
    public static final int LOGID_LSV_ONAPPSTART_FINISH                         = 0x40041;
    public static final int LOGID_LSV_ONAPPSTART_EXCEPTION                      = 0x40042;
    public static final int LOGID_LSV_ONAPPRESTART_START                        = 0x40050;
    public static final int LOGID_LSV_ONAPPRESTART_FINISH                       = 0x40051;
    public static final int LOGID_LSV_ONAPPRESTART_EXCEPTION                    = 0x40052;
    public static final int LOGID_LSV_ONAPPSTOP_START                           = 0x40060;
    public static final int LOGID_LSV_ONAPPSTOP_FINISH                          = 0x40061;
    public static final int LOGID_LSV_ONAPPSTOP_EXCEPTION                       = 0x40062;
    public static final int LOGID_LSV_ONAPPRESUME_START                         = 0x40070;
    public static final int LOGID_LSV_ONAPPRESUME_FINISH                        = 0x40071;
    public static final int LOGID_LSV_ONAPPRESUME_EXCEPTION                     = 0x40072;
    public static final int LOGID_LSV_ONSERVICECONNECTED_START                  = 0x40080;
    public static final int LOGID_LSV_ONSERVICECONNECTED_FINISH                 = 0x40081;
    public static final int LOGID_LSV_ONSERVICEDISCONNECTED                     = 0x40090;
    public static final int LOGID_LSV_ONBINDERESMSET                            = 0x40100;
    public static final int LOGID_LSV_ONBINDERESMDIED                           = 0x40101;
    public static final int LOGID_LSV_ONBINDERVPSSET                            = 0x40102;
    public static final int LOGID_LSV_ONBINDERVPSDIED                           = 0x40103;
    public static final int LOGID_LSV_ONBINDERESMEXCEPTIONPOSTDELAYED           = 0x40104;
    public static final int LOGID_LSV_ONBINDERVPSEXCEPTIONPOSTDELAYED           = 0x40105;
    public static final int LOGID_LSV_ONBINDERESMEXCEPTIONILLEGALSTATE          = 0x40106;

    //LogdogServicePopup
    public static final int LOGDID_LSVPP_INIT                                   = 0x50010;
    public static final int LOGDID_LSVPP_SHOW_POPUP                             = 0x50020;
    public static final int LOGDID_LSVPP_CANCEL_POPUP_REMOTE_EXCEPTION          = 0x50021;
    public static final int LOGDID_LSVPP_SHOW_POPUP_REMOTE_EXCEPTION            = 0x50022;
    public static final int LOGDID_LSVPP_SHOW_POPUP_ILLEGALARGUMENT_EXCEPTION   = 0x50023;
    public static final int LOGDID_LSVPP_SHOW_POPUP_NULLPOINTER_EXCEPTION       = 0x50024;
    public static final int LOGDID_LSVPP_NOTIFY_BACKUP_START                    = 0x50030;
    public static final int LOGDID_LSVPP_NOTIFY_BACKUP_START_SUCCESS            = 0x50031;
    public static final int LOGDID_LSVPP_NOTIFY_BACKUP_START_FAILURE            = 0x50032;
    public static final int LOGDID_LSVPP_NOTIFY_BACKUP_RESULT                   = 0x50040;
    public static final int LOGDID_LSVPP_NOTIFY_BACKUP_RESULT_SUCCESS           = 0x50041;
    public static final int LOGDID_LSVPP_NOTIFY_BACKUP_RESULT_FAILURE           = 0x50042;
    public static final int LOGDID_LSVPP_NOTIFY_GET_SCREENSHOT                  = 0x50050;
    public static final int LOGDID_LSVPP_NOTIFY_GET_SCREENSHOT_RESULT_SUCCESS   = 0x50051;
    public static final int LOGDID_LSVPP_NOTIFY_GET_SCREENSHOT_RESULT_FAILURE   = 0x50052;
    public static final int LOGDID_LSVPP_ON_SEEK_BAR_PROGRESS_CHANGED           = 0x50060;
    public static final int LOGDID_LSVPP_ON_STATE_CHANGED                       = 0x50061;
    public static final int LOGDID_LSVPP_ON_LIST_VIE_GET_VIEW                   = 0x50062;
    public static final int LOGDID_LSVPP_ONBINDERPOPUPSET                       = 0x50100;
    public static final int LOGDID_LSVPP_ONBINDERPOPUPDIED                      = 0x50101;
    public static final int LOGDID_LSVPP_ONBINDERPOPUPEXCEPTIONPOSTDELAYED      = 0x50102;
    /**
     * Constants for log levels
     */
    public static final int LOG_LEVEL_FATAL = com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants.LOG_LEVEL_FATAL;
    public static final int LOG_LEVEL_ERROR = com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants.LOG_LEVEL_ERROR;
    public static final int LOG_LEVEL_WARN  = com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants.LOG_LEVEL_WARN;
    public static final int LOG_LEVEL_INFO  = com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants.LOG_LEVEL_INFO;
    public static final int LOG_LEVEL_DEBUG = com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants.LOG_LEVEL_DEBUG;
    public static final int LOG_LEVEL_VERBOSE = com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants.LOG_LEVEL_VERBOSE;
}
