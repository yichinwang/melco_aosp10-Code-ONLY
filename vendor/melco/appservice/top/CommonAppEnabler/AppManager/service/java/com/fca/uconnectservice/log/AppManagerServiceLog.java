/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.log;

import static com.fca.uconnectservice.log.Const.DELIMITER_ARROW_RIGHT;
import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_128_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_16_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_24_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_256_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_32_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_64_CHARS;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

public final class AppManagerServiceLog {

    public static final int FUNC_ID = 1148;

    // AppManagerService (AMS)
    private static final String AMS_PREFIX = "AMS: ";
    private static final int AMS_OFFSET = 0;
    public static final int LOG_ID_AMS_ON_CREATE = AMS_OFFSET + 1;
    public static final int LOG_ID_AMS_ON_DESTROY = AMS_OFFSET + 2;
    public static final int LOG_ID_AMS_ON_START_COMMAND = AMS_OFFSET + 3;
    public static final int LOG_ID_AMS_ON_BIND = AMS_OFFSET + 4;
    public static final int LOG_ID_AMS_SET_DEBUG_MODE = AMS_OFFSET + 5;
    public static final int LOG_ID_AMS_SET_SECURE_MODE = AMS_OFFSET + 6;
    public static final int LOG_ID_AMS_RESET_MODE = AMS_OFFSET + 7;
    public static final int LOG_ID_AMS_BOUND_TO_MRD = AMS_OFFSET + 8;
    public static final int LOG_ID_AMS_BOUND_TO_RESTORE_STATUS = AMS_OFFSET + 9;

    // CheckAvailabilityAsyncTask (CAAT)
    private static final String CAAT_PREFIX = "CAAT: ";
    private static final int CAAT_OFFSET = 100;
    public static final int LOG_ID_CAAT_NULLED_MESSANGER = CAAT_OFFSET + 1;
    public static final int LOG_ID_CAAT_DO_IN_BACKGROUND = CAAT_OFFSET + 2;
    public static final int LOG_ID_CAAT_SAM_ENABLED = CAAT_OFFSET + 3;
    public static final int LOG_ID_CAAT_RESULT = CAAT_OFFSET + 4;
    public static final int LOG_ID_CAAT_NULLED_PACKAGE = CAAT_OFFSET + 5;
    public static final int LOG_ID_CAAT_PACKAGENAME = CAAT_OFFSET + 6;
    public static final int LOG_ID_CAAT_THIRD_PARTY_APP_RESULT_AVAILABLE = CAAT_OFFSET + 7;

    // Launcher (LAUNCHER)
    private static final String LAUNCHER_PREFIX = "LAUNCHER: ";
    private static final int LAUNCHER_OFFSET = 200;
    public static final int LOG_ID_LAUNCHER_IGNORE_LAUNCH = LAUNCHER_OFFSET + 1;
    public static final int LOG_ID_LAUNCHER_HASH_ERROR = LAUNCHER_OFFSET + 2;
    public static final int LOG_ID_LAUNCHER_LAUNCHING = LAUNCHER_OFFSET + 3;
    public static final int LOG_ID_LAUNCHER_SECURITY_EXCEPTION = LAUNCHER_OFFSET + 4;
    public static final int LOG_ID_LAUNCHER_LAUNCH_DONE = LAUNCHER_OFFSET + 5;
    public static final int LOG_ID_LAUNCHER_SAM_IS_ENABLED = LAUNCHER_OFFSET + 6;
    public static final int LOG_ID_LAUNCHER_NOT_INSTALLED = LAUNCHER_OFFSET + 7;
    public static final int LOG_ID_LAUNCHER_SIGNATURE_ERROR = LAUNCHER_OFFSET + 8;
    public static final int LOG_ID_LAUNCHER_DELAY_LAUNCH = LAUNCHER_OFFSET + 9;

    // AppManagerSAM (SAM)
    private static final String SAM_PREFIX = "SAM: ";
    private static final int SAM_OFFSET = 300;
    public static final int LOG_ID_SAM_REQUEST_OBTAINED = SAM_OFFSET + 1;
    public static final int LOG_ID_SAM_ON_NOTIFY_ENABLED = SAM_OFFSET + 2;
    public static final int LOG_ID_SAM_ON_NOTIFY_DISABLED = SAM_OFFSET + 3;
    public static final int LOG_ID_SAM_REQUEST_OBTAINED_NOT_ALLOWED = SAM_OFFSET + 4;
    public static final int LOG_ID_SAM_STATUS_SENT_TO_ALL_CLIENTS = SAM_OFFSET + 5;

    // PackageManagerApi (PMAPI)
    private static final String PMAPI_PREFIX = "PMAPI: ";
    private static final int PMAPI_OFFSET = 400;
    public static final int LOG_ID_PMAPI_NAME_NOT_FOUND_EXCEPTION = PMAPI_OFFSET + 1;
    public static final int LOG_ID_PMAPI_NULLED_PACKAGE_INFO = PMAPI_OFFSET + 2;

    // Utils (UTILS)
    private static final String UTILS_PREFIX = "UTILS: ";
    private static final int UTILS_OFFSET = 500;
    public static final int LOG_ID_UTILS_GET_FILE_HASH_IO_EXCEPTION = UTILS_OFFSET + 1;
    public static final int LOG_ID_UTILS_GET_FILE_HASH_NO_SUCH_ALGORITHM = UTILS_OFFSET + 2;
    public static final int LOG_ID_UTILS_GET_STRING_HASH_NO_SUCH_ALGORITHM = UTILS_OFFSET + 3;
    public static final int LOG_ID_UTILS_REMOTE_EXCEPTION = UTILS_OFFSET + 4;
    public static final int LOG_ID_UTILS_GET_FILE_CONTENT_RAW_EXCEPTION = UTILS_OFFSET + 5;
    public static final int LOG_ID_UTILS_NULLED_ARG = UTILS_OFFSET + 6;

    // InfortaimentStateManager (ISM)
    private static final String ISM_PREFIX = "ISM: ";
    private static final int ISM_OFFSET = 600;
    public static final int LOG_ID_ISM_SDRON = ISM_OFFSET + 1;
    public static final int LOG_ID_ISM_ON_CONNECTED_BINDER_NULL = ISM_OFFSET + 2;
    public static final int LOG_ID_ISM_SEND_SDTR_BINDER_NULL = ISM_OFFSET + 3;
    public static final int LOG_ID_ISM_CONNECTED = ISM_OFFSET + 4;
    public static final int LOG_ID_ISM_DISCONNECTED = ISM_OFFSET + 5;
    public static final int LOG_ID_ISM_SEND_SDTR_REMOTE_EXCEPTION = ISM_OFFSET + 6;
    public static final int LOG_ID_ISM_SUBSCRIBE_ECALL_REMOTE_EXCEPTION = ISM_OFFSET + 7;
    public static final int LOG_ID_ISM_UNSUBSCRIBE_ECALL_REMOTE_EXCEPTION = ISM_OFFSET + 8;
    public static final int LOG_ID_ISM_SDROFF = ISM_OFFSET + 9;
    public static final int LOG_ID_ISM_SDRERROR = ISM_OFFSET + 10;
    public static final int LOG_ID_ISM_NET_ERROR = ISM_OFFSET + 11;
    public static final int LOG_ID_ISM_TBM_ABSENT = ISM_OFFSET + 12;
    public static final int LOG_ID_ISM_SDTRON_DECLINED = ISM_OFFSET + 13;
    public static final int LOG_ID_ISM_ECALL_OFF = ISM_OFFSET + 14;
    public static final int LOG_ID_ISM_ECALL_ON = ISM_OFFSET + 15;
    public static final int LOG_ID_ISM_SUBSCRIBE_SYSTEM_STATE = ISM_OFFSET + 16;
    public static final int LOG_ID_ISM_SUBSCRIBE_SYSTEM_STATE_EXCEPTION = ISM_OFFSET + 17;
    public static final int LOG_ID_ISM_UNSUBSCRIBE_SYSTEM_STATE = ISM_OFFSET + 18;
    public static final int LOG_ID_ISM_UNSUBSCRIBE_SYSTEM_STATE_EXCEPTION = ISM_OFFSET + 19;
    public static final int LOG_ID_ISM_SUBSCRIBE_SERVICE_IS_NULL = ISM_OFFSET + 20;
    public static final int LOG_ID_ISM_UNSUBSCRIBE_SERVICE_IS_NULL = ISM_OFFSET + 21;
    public static final int LOG_ID_ISM_SDTROFF_RECEIVED = ISM_OFFSET + 22;
    public static final int LOG_ID_ISM_ECALL_UNKNOWN = ISM_OFFSET + 23;
    public static final int LOG_ID_ISM_SEND_SDTR = ISM_OFFSET + 24;

    // Restore (RESTORE)
    private static final String RESTORE_PREFIX = "RESTORE: ";
    private static final int RESTORE_OFFSET = 700;
    public static final int LOG_ID_RESTORE_PREV_CHECK_INSTALLED = RESTORE_OFFSET + 1;
    public static final int LOG_ID_RESTORE_PREV_CHECK_NOT_INSTALLED = RESTORE_OFFSET + 2;
    public static final int LOG_ID_RESTORE_PREV_CHECK_FILE_CORRUPTED = RESTORE_OFFSET + 3;
    public static final int LOG_ID_RESTORE_INIT_APP = RESTORE_OFFSET + 4;
    public static final int LOG_ID_RESTORE_DRM_RESETED = RESTORE_OFFSET + 5;
    public static final int LOG_ID_RESTORE_DRM_HASH_UPDATED = RESTORE_OFFSET + 6;
    public static final int LOG_ID_RESTORE_DRM_HASH_NOT_UPDATED = RESTORE_OFFSET + 7;
    public static final int LOG_ID_RESTORE_ID_UPDATE_DRM = RESTORE_OFFSET + 8;
    public static final int LOG_ID_RESTORE_DRM_HASH_ORIGINAL = RESTORE_OFFSET + 9;
    public static final int LOG_ID_RESTORE_DRM_HASH_SAVED = RESTORE_OFFSET + 10;
    public static final int LOG_ID_RESTORE_ALL_APP_IN = RESTORE_OFFSET + 11;
    public static final int LOG_ID_RESTORE_APP_INSTALLED = RESTORE_OFFSET + 12;
    public static final int LOG_ID_RESTORE_APP_UNINSTALL = RESTORE_OFFSET + 13;
    public static final int LOG_ID_RESTORE_CAN_EMPTY = RESTORE_OFFSET + 14;
    public static final int LOG_ID_RESTORE_APP_INSTALL = RESTORE_OFFSET + 15;
    public static final int LOG_ID_RESTORE_CAN_ARCHI_TYPE_IS_ERROR = RESTORE_OFFSET + 16;
    public static final int LOG_ID_RESTORE_SAVED_DRM_PROPS_HASH = RESTORE_OFFSET + 17;
    public static final int LOG_ID_RESTORE_SUSPENDED = RESTORE_OFFSET + 18;
    public static final int LOG_ID_RESTORE_SUSPENDED_WITHIN_CYCLE = RESTORE_OFFSET + 19;
    public static final int LOG_ID_RESTORE_APP_IS_IN_APP_PACKAGE = RESTORE_OFFSET + 20;
    public static final int LOG_ID_RESTORE_APP_NOT_INSTALLED_NOT_IN_DRM = RESTORE_OFFSET + 21;
    public static final int LOG_ID_RESTORE_PREV_UPDATES = RESTORE_OFFSET + 22;

    // AppManagerCertVerifier (AMCV)
    private static final String AMCV_PREFIX = "AMCV: ";
    private static final int AMCV_OFFSET = 800;
    public static final int LOG_ID_AMCV_NO_CERT = AMCV_OFFSET + 1;
    public static final int LOG_ID_AMCV_CERT_READING_ISSUE = AMCV_OFFSET + 2;
    public static final int LOG_ID_AMCV_GET_CERTS_FROM_APK_NO_SIGNATURES = AMCV_OFFSET + 3;
    public static final int LOG_ID_AMCV_GET_CERTS_FROM_JAR_NO_SIGNATURES = AMCV_OFFSET + 4;
    public static final int LOG_ID_AMCV_GET_CERTS_FROM_JAR_NO_FILE = AMCV_OFFSET + 5;
    public static final int LOG_ID_AMCV_GET_CERTS_FROM_JAR_EXCEPTION = AMCV_OFFSET + 6;
    public static final int LOG_ID_AMCV_GET_CERTS_FROM_APK_NO_FILE = AMCV_OFFSET + 7;
    public static final int LOG_ID_AMCV_CERT_EXCEPTION = AMCV_OFFSET + 8;
    public static final int LOG_ID_AMCV_IS_CERTIFIED = AMCV_OFFSET + 9;
    public static final int LOG_ID_AMCV_IS_NOT_CERTIFIED = AMCV_OFFSET + 10;

    // SecondAppStsManagerImpl (APPSTS)
    private static final String APPSTS_PREFIX = "APPSTS: ";
    private static final int APPSTS_OFFSET = 900;
    public static final int LOG_ID_APPSTS_REG_LISTENER = APPSTS_OFFSET + 1;
    public static final int LOG_ID_APPSTS_UNREG_LISTENER = APPSTS_OFFSET + 2;
    public static final int LOG_ID_APPSTS_SEND_STS_EXCEPTION = APPSTS_OFFSET + 3;
    public static final int LOG_ID_APPSTS_REG_LISTENER_NULLED = APPSTS_OFFSET + 4;
    public static final int LOG_ID_APPSTS_UNREG_LISTENER_NULLED = APPSTS_OFFSET + 5;

    // ESM (ExtendedServiceManager)
    private static final String ESM_PREFIX = "ESM: ";
    private static final int ESM_OFFSET = 1000;
    public static final int LOG_ID_ESM_CONNECT = ESM_OFFSET + 1;
    public static final int LOG_ID_ESM_DISCONNECT = ESM_OFFSET + 2;

    // PesonalAccountService (PAS)
    private static final String PAS_PREFIX = "PAS: ";
    private static final int PAS_OFFSET = 1100;
    public static final int LOG_ID_PAS_ON_DISCONNECTED = PAS_OFFSET + 1;
    public static final int LOG_ID_PAS_ON_CONNECTED_REMOTE_EXCEPTION = PAS_OFFSET + 2;
    public static final int LOG_ID_PAS_ON_DISCONNECTED_REMOTE_EXCEPTION = PAS_OFFSET + 3;
    public static final int LOG_ID_PAS_ON_CONNECTED = PAS_OFFSET + 4;
    public static final int LOG_ID_PAS_UNREG_CB_NULLED_CB = PAS_OFFSET + 5;
    public static final int LOG_ID_PAS_REG_CB_NULLED_CB = PAS_OFFSET + 6;
    public static final int LOG_ID_PAS_VALETMODE_ON = PAS_OFFSET + 7;
    public static final int LOG_ID_PAS_VALETMODE_OFF = PAS_OFFSET + 8;
    public static final int LOG_ID_PAS_SET_SERVICE_REMOTE_EXCEPTION = PAS_OFFSET + 9;

    // FcaSecureTime (FST)
    private static final String FST_PREFIX = "FST: ";
    private static final int FST_OFFSET = 1200;
    public static final int LOG_ID_FST_GET_TIME_MILLI = FST_OFFSET + 1;

    // AppManagerLoader (AML)
    private static final String AML_PREFIX = "AML: ";
    private static final int AML_OFFSET = 1300;
    public static final int LOG_ID_AML_BIND_ISM_SECURITY_EXCEPTION = AML_OFFSET + 1;
    public static final int LOG_ID_AML_BIND_ISM_RESULT = AML_OFFSET + 2;
    public static final int LOG_ID_AML_BIND_ESM_RESULT = AML_OFFSET + 3;
    public static final int LOG_ID_AML_BIND_CAR_SERVICE_RESULT = AML_OFFSET + 4;
    public static final int LOG_ID_AML_BIND_CAR_SERVICE_SECURITY_EXCEPTION = AML_OFFSET + 5;
    public static final int LOG_ID_AML_BIND_TBM_RESULT = AML_OFFSET + 6;
    public static final int LOG_ID_AML_BIND_TBM_SECURITY_EXCEPTION = AML_OFFSET + 7;
    public static final int LOG_ID_AML_LAUNCHING = AML_OFFSET + 8;
    public static final int LOG_ID_AML_LAUNCHED = AML_OFFSET + 9;
    public static final int LOG_ID_AML_TERMINATE = AML_OFFSET + 10;
    public static final int LOG_ID_AML_BIND_FOTA_SECURITY_EXCEPTION = AML_OFFSET + 11;
    public static final int LOG_ID_AML_BIND_PAS_SECURITY_EXCEPTION = AML_OFFSET + 12;
    public static final int LOG_ID_AML_BIND_PAS_RESULT = AML_OFFSET + 13;
    public static final int LOG_ID_AML_BIND_TBM_FOTA_RESULT = AML_OFFSET + 14;
    public static final int LOG_ID_AML_BIND_ESM_SECURITY_EXCEPTION = AML_OFFSET + 15;

    // VariantInfo (VI)
    private static final String VI_PREFIX = "VI: ";
    private static final int VI_OFFSET = 1400;
    public static final int LOG_ID_VI_DISCONNECTED = VI_OFFSET + 1;
    public static final int LOG_ID_VI_CONNECTED = VI_OFFSET + 2;
    public static final int LOG_ID_VI_NULLED_BINDER = VI_OFFSET + 3;
    public static final int LOG_ID_VI_INIT_MANAGER_TBM_VAL = VI_OFFSET + 4;
    public static final int LOG_ID_VI_FINISH_TBM_PRESENT_VAL = VI_OFFSET + 5;
    public static final int LOG_ID_VI_START = VI_OFFSET + 6;
    public static final int LOG_ID_VI_FINISH = VI_OFFSET + 7;
    public static final int LOG_ID_VI_MAX_REPEATS = VI_OFFSET + 8;
    public static final int LOG_ID_VI_STOPPED = VI_OFFSET + 9;
    public static final int LOG_ID_VI_AWAIT_INTERRUPTED = VI_OFFSET + 10;
    public static final int LOG_ID_VI_GET_TBM_NO_CACHE_VI_NULL = VI_OFFSET + 11;
    public static final int LOG_ID_VI_GET_TBM_NO_CACHE_NOT_SUPPORTED = VI_OFFSET + 12;
    public static final int LOG_ID_VI_GET_TBM_VI_NULL = VI_OFFSET + 13;
    public static final int LOG_ID_VI_GET_TBM_NOT_SUPPORTED = VI_OFFSET + 14;

    // FcaCarService (FCS)
    private static final int TAG_SIZE_LID_ERROR =
            TAG_SIZE_64_CHARS + DELIMITER_TWO_COLONS.length() + TAG_SIZE_32_CHARS;

    private static final int TAG_SIZE_LID_REMOTE_EXCEPTION =
            TAG_SIZE_64_CHARS + DELIMITER_TWO_COLONS.length() + TAG_SIZE_128_CHARS;

    private static final String FCS_PREFIX = "FCS: ";
    private static final int FCS_OFFSET = 1500;
    public static final int LOG_ID_FCS_ON_CONNECTED = FCS_OFFSET + 1;
    public static final int LOG_ID_FCS_ON_DISCONNECTED = FCS_OFFSET + 2;
    public static final int LOG_ID_FCS_GET_LID_ERROR = FCS_OFFSET + 3;
    public static final int LOG_ID_FCS_GET_LID_REMOTE_EXCEPTION = FCS_OFFSET + 4;
    public static final int LOG_ID_FCS_GET_LID_NOT_CONNECTED = FCS_OFFSET + 5;
    public static final int LOG_ID_FCS_GET_LID_LIST_ERROR = FCS_OFFSET + 6;
    public static final int LOG_ID_FCS_GET_LID_LIST_REMOTE_EXCEPTION = FCS_OFFSET + 7;
    public static final int LOG_ID_FCS_GET_LID_LIST_REMOTE_EXCEPTION_LID = FCS_OFFSET + 8;
    public static final int LOG_ID_FCS_GET_LID_LIST_NOT_CONNECTED = FCS_OFFSET + 9;
    public static final int LOG_ID_FCS_GET_CAN_CONFIG_REMOTE_EXCEPTION = FCS_OFFSET + 10;

    // TBMController (TBM)
    private static final String TBM_PREFIX = "TBM: ";
    private static final int TBM_OFFSET = 1600;
    public static final int LOG_ID_TBM_ON_CONNECTED_NULLED_BINDER = TBM_OFFSET + 1;
    public static final int LOG_ID_TBM_ON_CONNECTED = TBM_OFFSET + 2;
    public static final int LOG_ID_TBM_ON_DISCONNECTED = TBM_OFFSET + 3;
    public static final int LOG_ID_TBM_GET_ECALL_STS_EXCEPTION = TBM_OFFSET + 4;
    public static final int LOG_ID_TBM_CLBK_ECALLFAILSTS = TBM_OFFSET + 5;
    public static final int LOG_ID_TBM_CLBK_WIFIFAILSTS = TBM_OFFSET + 6;
    public static final int LOG_ID_TBM_CLBK_SYSFAILSTS = TBM_OFFSET + 7;
    public static final int LOG_ID_TBM_CLBK_CALL_STS = TBM_OFFSET + 8;

    // TbmFotaService (FOTA)
    private static final String FOTA_PREFIX = "FOTA: ";
    private static final int FOTA_OFFSET = 1700;
    public static final int LOG_ID_FOTA_ON_CONNECTED = FOTA_OFFSET + 1;
    public static final int LOG_ID_FOTA_ON_DISCONNECTED = FOTA_OFFSET + 2;
    public static final int LOG_ID_FOTA_ON_UPDATE_STS_CHANGE = FOTA_OFFSET + 3;

    // ConfigurationSaver (CFGS)
    /** LID.name::LID.value */
    private static final int TAG_SIZE_LID_UPDATE =
            TAG_SIZE_64_CHARS + DELIMITER_TWO_COLONS.length() + TAG_SIZE_24_CHARS;

    /** LID.name::LID.type */
    private static final int TAG_SIZE_USUPPORTED_LID =
            TAG_SIZE_64_CHARS + DELIMITER_TWO_COLONS.length() + TAG_SIZE_16_CHARS;

    private static final String CFGS_PREFIX = "CFGS: ";
    private static final int CFGS_OFFSET = 1800;
    public static final int LOG_ID_CFGS_CONFIG_UPDATED = CFGS_OFFSET + 1;
    public static final int LOG_ID_CFGS_NO_LIDS_IN_CACHE = CFGS_OFFSET + 2;
    public static final int LOG_ID_CFGS_NO_LIDS_FROM_CARSERVICE = CFGS_OFFSET + 3;
    public static final int LOG_ID_CFGS_UNSUPPORTED_LID_TYPE = CFGS_OFFSET + 4;
    public static final int LOG_ID_CFGS_TBM_UPDATED = CFGS_OFFSET + 5;
    public static final int LOG_ID_CFGS_CAN_ARCHI_UPDATED = CFGS_OFFSET + 6;
    public static final int LOG_ID_CFGS_LID_UPDATED = CFGS_OFFSET + 7;

    // AppManagerConnector (AMC)
    private static final String AMC_PREFIX = "AMC: ";
    private static final int AMC_OFFSET = 1900;
    public static final int LOG_ID_AMC_SET_CUR_STS_EXCEPTION = AMC_OFFSET + 1;
    public static final int LOG_ID_AMC_UNREG_FOTA_CB_EXCEPTION = AMC_OFFSET + 2;
    public static final int LOG_ID_AMC_REG_FOTA_CB_EXCEPTION = AMC_OFFSET + 3;
    public static final int LOG_ID_AMC_UNREG_FOTA_CB_DONE = AMC_OFFSET + 4;
    public static final int LOG_ID_AMC_REG_FOTA_CB_DONE = AMC_OFFSET + 5;
    public static final int LOG_ID_AMC_UNREG_TBM_CB_EXCEPTION = AMC_OFFSET + 6;
    public static final int LOG_ID_AMC_REG_TBM_CB_EXCEPTION = AMC_OFFSET + 7;
    public static final int LOG_ID_AMC_REG_TBM_CB_DONE = AMC_OFFSET + 8;
    public static final int LOG_ID_AMC_UNREG_TBM_CB_DONE = AMC_OFFSET + 9;
    public static final int LOG_ID_AMC_REG_TBM_CB = AMC_OFFSET + 10;
    public static final int LOG_ID_AMC_REG_CALL_CHANGE = AMC_OFFSET + 11;
    public static final int LOG_ID_AMC_REG_ERROR_CHANGE = AMC_OFFSET + 12;
    public static final int LOG_ID_AMC_UNREG_TBM_CB = AMC_OFFSET + 13;
    public static final int LOG_ID_AMC_REG_FOTA_CB = AMC_OFFSET + 14;
    public static final int LOG_ID_AMC_UNREG_FOTA_CB = AMC_OFFSET + 15;

    // ApplicationManager (AM)
    private static final String AM_PREFIX = "AM: ";
    private static final int AM_OFFSET = 2000;
    public static final int LOG_ID_AM_INIT = AM_OFFSET + 1;
    public static final int LOG_ID_AM_ADD_INIT_APP = AM_OFFSET + 2;
    public static final int LOG_ID_AM_ADD_APP = AM_OFFSET + 3;
    public static final int LOG_ID_AM_REMOVE = AM_OFFSET + 4;
    public static final int LOG_ID_AM_AOTA_UPDATE = AM_OFFSET + 5;
    public static final int LOG_ID_AM_TBM_UPDATE = AM_OFFSET + 6;
    public static final int LOG_ID_AM_WIFI_ERR = AM_OFFSET + 7;
    public static final int LOG_ID_AM_SYS_ERR = AM_OFFSET + 8;
    public static final int LOG_ID_AM_ECALL_ERR = AM_OFFSET + 9;
    public static final int LOG_ID_AM_ECALL_ACTIVE = AM_OFFSET + 10;
    public static final int LOG_ID_AM_STATUS = AM_OFFSET + 11;
    public static final int LOG_ID_AM_SEND = AM_OFFSET + 12;
    public static final int LOG_ID_AM_SET_INIT_STS = AM_OFFSET + 13;
    public static final int LOG_ID_AM_INIT_EMPTY_LIST = AM_OFFSET + 14;
    public static final int LOG_ID_AM_SET_INIT_STATUS_ALL = AM_OFFSET + 15;
    public static final int LOG_ID_AM_SET_APKHASHERROR = AM_OFFSET + 16;
    public static final int LOG_ID_AM_SET_SIGERROR = AM_OFFSET + 17;
    public static final int LOG_ID_AM_RESET_APKHASHERROR = AM_OFFSET + 18;
    public static final int LOG_ID_AM_RESET_SIGERROR = AM_OFFSET + 19;
    public static final int LOG_ID_AM_SET_WIFI_ERR_FORCED = AM_OFFSET + 20;
    public static final int LOG_ID_AM_REMOVE_ALL = AM_OFFSET + 21;
    public static final int LOG_ID_AM_INITIALIZING = AM_OFFSET + 22;

    // ManifestReceiverDeclaration (MRD)
    private static final String MRD_PREFIX = "MRD: ";
    private static final int MRD_OFFSET = 2100;
    public static final int LOG_ID_MRD_NOTIFY_ALL_EXCEPTION = MRD_OFFSET + 1;
    public static final int LOG_ID_MRD_NOTIFY_ADD_EXCEPTION = MRD_OFFSET + 2;
    public static final int LOG_ID_MRD_NOTIFY_REMOVE_EXCEPTION = MRD_OFFSET + 3;
    public static final int LOG_ID_MRD_CALLBACK_ADDED = MRD_OFFSET + 4;
    public static final int LOG_ID_MRD_CALLBACK_REMOVED = MRD_OFFSET + 5;
    public static final int LOG_ID_MRD_NO_METADATA_IN_APK = MRD_OFFSET + 6;
    public static final int LOG_ID_MRD_INVALID_TAGS_COUNT = MRD_OFFSET + 7;
    public static final int LOG_ID_MRD_INVALID_EVENTS_COUNT = MRD_OFFSET + 8;
    public static final int LOG_ID_MRD_FAILED_TO_GET_VALUE = MRD_OFFSET + 9;
    public static final int LOG_ID_MRD_NO_PACKAGE_NAME_IN_CLASS_NAME = MRD_OFFSET + 10;
    public static final int LOG_ID_MRD_NO_CLASS_NAME_IN_CLASS_NAME = MRD_OFFSET + 11;
    public static final int LOG_ID_MRD_ENTRY_ADDED = MRD_OFFSET + 12;
    public static final int LOG_ID_MRD_NO_EVENT_NAMES = MRD_OFFSET + 13;
    public static final int LOG_ID_MRD_NO_ENTRIES = MRD_OFFSET + 14;
    public static final int LOG_ID_MRD_NOTIFICATION_SENT = MRD_OFFSET + 15;

    // Suspend to RAM (STR)
    /** ESystemState->ESystemState */
    private static final int TAG_SIZE_SYS_STATE_CHANGE =
            TAG_SIZE_16_CHARS + DELIMITER_ARROW_RIGHT.length() + TAG_SIZE_16_CHARS;

    private static final String STR_PREFIX = "STR: ";
    private static final int STR_OFFSET = 2200;
    public static final int LOG_ID_STR_ON_SYSTEM_STATE_CHANGE = STR_OFFSET + 1;
    public static final int LOG_ID_STR_RESTORE_RESUME_STARTED = STR_OFFSET + 2;
    public static final int LOG_ID_STR_RESTORE_RESUME_FINISHED = STR_OFFSET + 3;
    public static final int LOG_ID_STR_RUN_RESUME_TASK = STR_OFFSET + 4;
    public static final int LOG_ID_STR_SEND_SDTR_ON = STR_OFFSET + 5;
    public static final int LOG_ID_STR_CANCEL_RTN_TASKS = STR_OFFSET + 6;
    public static final int LOG_ID_STR_NO_ACTIONS_ON_STATE_CHANGE = STR_OFFSET + 7;
    public static final int LOG_ID_STR_DECLINE_RESUME_TASK_NO_CONNECTION = STR_OFFSET + 8;
    public static final int LOG_ID_STR_RESUME_SCHEDULED = STR_OFFSET + 9;
    public static final int LOG_ID_STR_WRONG_STATE_ON_RESTORE_INTERRUPTION = STR_OFFSET + 10;
    public static final int LOG_ID_STR_RUN_SCHEDULED_RESUME_TASK = STR_OFFSET + 11;
    public static final int LOG_ID_STR_WAIT_FOR_RESTORE_INTERRUPT = STR_OFFSET + 12;

    // Return To New (RTN)
    private static final String RTN_PREFIX = "RTN: ";
    private static final int RTN_OFFSET = 2300;
    public static final int LOG_ID_RTN_REQUEST_RECEIVED = RTN_OFFSET + 1;
    public static final int LOG_ID_RTN_IS_COMPLETED = RTN_OFFSET + 2;
    public static final int LOG_ID_RTN_LAST_RESET_LOADED = RTN_OFFSET + 3;
    public static final int LOG_ID_RTN_INIT_TBM_CONN_NOT_SUPPORTED = RTN_OFFSET + 4;
    public static final int LOG_ID_RTN_TERM_TBM_CONN_NOT_SUPPORTED = RTN_OFFSET + 5;
    public static final int LOG_ID_RTN_RESET_TBM_NOT_SUPPORTED = RTN_OFFSET + 6;
    public static final int LOG_ID_RTN_TBM_COMM_TIMEOUT_EXPIRED = RTN_OFFSET + 7;
    public static final int LOG_ID_RTN_TBM_RESET_ACK = RTN_OFFSET + 8;
    public static final int LOG_ID_RTN_TBM_RESET_FAILED = RTN_OFFSET + 9;
    public static final int LOG_ID_RTN_LAST_RESET_CHANGE = RTN_OFFSET + 10;
    public static final int LOG_ID_RTN_TBM_RESET_REQUESTED = RTN_OFFSET + 11;
    public static final int LOG_ID_RTN_SEND_OK_STATUS = RTN_OFFSET + 12;
    public static final int LOG_ID_RTN_SEND_NOK_STATUS = RTN_OFFSET + 13;
    public static final int LOG_ID_RTN_PARSE_INTENT_ERROR = RTN_OFFSET + 14;
    public static final int LOG_ID_RTN_DECLINE_HMI_RTN = RTN_OFFSET + 15;
    public static final int LOG_ID_RTN_DECLINE_APP_RTN = RTN_OFFSET + 16;
    public static final int LOG_ID_RTN_DECLINE_CLEAR_PERSONAL_DATA_RTN = RTN_OFFSET + 17;

    // AppManagerSaver (AMSVR)
    private static final String AMSVR_PREFIX = "AMSVR: ";
    private static final int AMSVR_OFFSET = 2400;
    public static final int LOG_ID_AMSVR_SAVE_FLOAT_DATA_INVALID_INPUT = AMSVR_OFFSET + 1;
    public static final int LOG_ID_AMSVR_SAVE_INT_DATA_INVALID_INPUT = AMSVR_OFFSET + 2;

    // AppManager common logs (AMCL)
    private static final String AMCL_PREFIX = "AMCL: ";
    private static final int AMCL_OFFSET = 2500;
    public static final int LOG_ID_AMCL_LOG_UTIL_INVALID_CHUNK_SIZE = AMCL_OFFSET + 1;

    public final static List<LogFormat> logMessageFormats = Arrays.asList(

        // AppManagerService (AMS)
        new LogFormat(LOG_ID_AMS_ON_CREATE, AMS_PREFIX +
                "onCreate"),
        new LogFormat(LOG_ID_AMS_ON_DESTROY, AMS_PREFIX +
                "onDestroy"),
        new LogFormat(LOG_ID_AMS_ON_START_COMMAND, AMS_PREFIX +
                "onStartCommand: flags: %x",
                Arrays.asList(new DisplayTypeHexInt("flags"))),
        new LogFormat(LOG_ID_AMS_ON_BIND, AMS_PREFIX +
                "onBind"),
        new LogFormat(LOG_ID_AMS_SET_DEBUG_MODE, AMS_PREFIX +
                "setDebugMode: set"),
        new LogFormat(LOG_ID_AMS_SET_SECURE_MODE, AMS_PREFIX +
                "setSecureMode: set"),
        new LogFormat(LOG_ID_AMS_RESET_MODE, AMS_PREFIX +
                "resetMode: reset"),
        new LogFormat(LOG_ID_AMS_BOUND_TO_MRD, AMS_PREFIX +
                "onBind: ManifestReceiverDeclaration"),
        new LogFormat(LOG_ID_AMS_BOUND_TO_RESTORE_STATUS, AMS_PREFIX +
                "onBind: RestoreStatus"),

        // CheckAvailabilityAsyncTask (CAAT)
        new LogFormat(LOG_ID_CAAT_NULLED_MESSANGER, CAAT_PREFIX +
                "doInBackground: nulled messanger"),
        new LogFormat(LOG_ID_CAAT_DO_IN_BACKGROUND, CAAT_PREFIX +
                "doInBackground: request code is %x",
                Arrays.asList(new DisplayTypeHexInt("requestCode"))),
        new LogFormat(LOG_ID_CAAT_SAM_ENABLED, CAAT_PREFIX +
                "isPackageValid: SAM enabled, hash and signature checks skipped, result is %x",
                Arrays.asList(new DisplayTypeHexInt("result"))),
        new LogFormat(LOG_ID_CAAT_RESULT, CAAT_PREFIX +
                "isPackageValid: result is %x",
                Arrays.asList(new DisplayTypeHexInt("result"))),
        new LogFormat(LOG_ID_CAAT_NULLED_PACKAGE, CAAT_PREFIX +
                "doInBackground: package name is null"),
        new LogFormat(LOG_ID_CAAT_PACKAGENAME, CAAT_PREFIX +
                "doInBackground: package name is %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_CAAT_THIRD_PARTY_APP_RESULT_AVAILABLE, CAAT_PREFIX +
                "isPackageValid: app is first or third party, result is AVAILABLE (0x0)"),

        // Launcher (LAUNCHER)
        new LogFormat(LOG_ID_LAUNCHER_IGNORE_LAUNCH, LAUNCHER_PREFIX +
                "launchApp: ingnore launching of %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_LAUNCHER_HASH_ERROR, LAUNCHER_PREFIX +
                "launchApp: hash mismatch for %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_LAUNCHER_LAUNCHING, LAUNCHER_PREFIX +
                "launchApp: try to launch %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_LAUNCHER_SECURITY_EXCEPTION, LAUNCHER_PREFIX +
                "launchApp: SecurityException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "details"))),
        new LogFormat(LOG_ID_LAUNCHER_LAUNCH_DONE, LAUNCHER_PREFIX +
                "doInBackground: launch task finished"),
        new LogFormat(LOG_ID_LAUNCHER_SAM_IS_ENABLED, LAUNCHER_PREFIX +
                "launch: SAM is enabled"),
        new LogFormat(LOG_ID_LAUNCHER_NOT_INSTALLED, LAUNCHER_PREFIX +
                "launch: not installed, ignore %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_LAUNCHER_SIGNATURE_ERROR, LAUNCHER_PREFIX +
                "launchApp: signature error for %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_LAUNCHER_DELAY_LAUNCH, LAUNCHER_PREFIX +
                "launchApp: moved to delayed queue %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),

        // AppManagerSAM (SAM)
        new LogFormat(LOG_ID_SAM_REQUEST_OBTAINED, SAM_PREFIX +
                "onReceive: request for service %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "service"))),
        new LogFormat(LOG_ID_SAM_ON_NOTIFY_ENABLED, SAM_PREFIX +
                "onNotify: SAM enabled"),
        new LogFormat(LOG_ID_SAM_ON_NOTIFY_DISABLED, SAM_PREFIX +
                "onNotify: SAM disabled"),
        new LogFormat(LOG_ID_SAM_REQUEST_OBTAINED_NOT_ALLOWED, SAM_PREFIX +
                "onReceive: not allowed client"),
        new LogFormat(LOG_ID_SAM_STATUS_SENT_TO_ALL_CLIENTS, SAM_PREFIX +
                "sendSamStatus: sent to all clients"),

        // PackageManagerApi (PMAPI)
        new LogFormat(LOG_ID_PMAPI_NAME_NOT_FOUND_EXCEPTION, PMAPI_PREFIX +
                "launchingApkPath: NameNotFoundException for %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_PMAPI_NULLED_PACKAGE_INFO, PMAPI_PREFIX +
                "getPackageName: packageArchiveInfo is null for %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "apkName"))),

        // Utils (UTILS)
        new LogFormat(LOG_ID_UTILS_GET_FILE_HASH_IO_EXCEPTION, UTILS_PREFIX +
                "getFileHash: IOException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_UTILS_GET_FILE_HASH_NO_SUCH_ALGORITHM, UTILS_PREFIX +
                "getFileHash: NoSuchAlgorithmException"),
        new LogFormat(LOG_ID_UTILS_GET_STRING_HASH_NO_SUCH_ALGORITHM, UTILS_PREFIX +
                "getStringHash: NoSuchAlgorithmException"),
        new LogFormat(LOG_ID_UTILS_REMOTE_EXCEPTION, UTILS_PREFIX +
                "sendMessage: RemoteException, requestCode %x, message %s",
                Arrays.asList(
                        new DisplayTypeHexInt("requestCode"),
                        new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_UTILS_GET_FILE_CONTENT_RAW_EXCEPTION, UTILS_PREFIX +
                "getFileContentRaw: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_UTILS_NULLED_ARG, UTILS_PREFIX +
                "getStringHash: nulled argument"),

        // InfortaimentStateManager (ISM)
        new LogFormat(LOG_ID_ISM_SDRON, ISM_PREFIX +
                "sendShutDownRequest: ON"),
        new LogFormat(LOG_ID_ISM_ON_CONNECTED_BINDER_NULL, ISM_PREFIX +
                "onServiceConnected: binder is null"),
        new LogFormat(LOG_ID_ISM_SEND_SDTR_BINDER_NULL, ISM_PREFIX +
                "sendShutDownRequest: service is null"),
        new LogFormat(LOG_ID_ISM_CONNECTED, ISM_PREFIX +
                "onServiceConnected"),
        new LogFormat(LOG_ID_ISM_DISCONNECTED, ISM_PREFIX +
                "onServiceDisconnected"),
        new LogFormat(LOG_ID_ISM_SEND_SDTR_REMOTE_EXCEPTION, ISM_PREFIX +
                "sendShutDownRequest: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_ISM_SUBSCRIBE_ECALL_REMOTE_EXCEPTION, ISM_PREFIX +
                "subscribeECallStatus: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_ISM_UNSUBSCRIBE_ECALL_REMOTE_EXCEPTION, ISM_PREFIX +
                "unsubscribeECallStatus: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_ISM_SDROFF, ISM_PREFIX +
                "sendShutDownRequest: OFF"),
        new LogFormat(LOG_ID_ISM_SDRERROR, ISM_PREFIX +
                "sendShutDownRequest: ERROR_VALUE"),
        new LogFormat(LOG_ID_ISM_NET_ERROR, ISM_PREFIX +
                "IsShutdownTimerRequestAllowed: TBM network is not available"),
        new LogFormat(LOG_ID_ISM_TBM_ABSENT, ISM_PREFIX +
                "IsShutdownTimerRequestAllowed: TBM is not available"),
        new LogFormat(LOG_ID_ISM_SDTRON_DECLINED, ISM_PREFIX +
                "sendShutDownRequestOn: declined due to isRestoreMustBeInterrupted"),
        new LogFormat(LOG_ID_ISM_ECALL_OFF, ISM_PREFIX +
                "onECallStatusChanged: EECallStatus.OFF"),
        new LogFormat(LOG_ID_ISM_ECALL_ON, ISM_PREFIX +
                "onECallStatusChanged: EECallStatus.LEGISLATIVE_ON"),
        new LogFormat(LOG_ID_ISM_SUBSCRIBE_SYSTEM_STATE, ISM_PREFIX +
                "subscribeSystemStatusChange"),
        new LogFormat(LOG_ID_ISM_SUBSCRIBE_SYSTEM_STATE_EXCEPTION, ISM_PREFIX +
                "subscribeSystemStatusChange: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_ISM_UNSUBSCRIBE_SYSTEM_STATE, ISM_PREFIX +
                "unsubscribeSystemStatusChange"),
        new LogFormat(LOG_ID_ISM_UNSUBSCRIBE_SYSTEM_STATE_EXCEPTION, ISM_PREFIX +
                "unsubscribeSystemStatusChange: RemoteException: ",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_ISM_SUBSCRIBE_SERVICE_IS_NULL, ISM_PREFIX +
                "subscribeSystemStatusChange: service is null"),
        new LogFormat(LOG_ID_ISM_UNSUBSCRIBE_SERVICE_IS_NULL, ISM_PREFIX +
                "unsubscribeSystemStatusChange: service is null"),
        new LogFormat(LOG_ID_ISM_SDTROFF_RECEIVED, ISM_PREFIX +
                "onReceive: SDTROFF"),
        new LogFormat(LOG_ID_ISM_ECALL_UNKNOWN, ISM_PREFIX +
                "onECallStatusChanged: unknown status: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "status"))),
        new LogFormat(LOG_ID_ISM_SEND_SDTR, ISM_PREFIX +
                "sendShutDownRequest: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "EShutDownTimerRequest"))),

        // Restore (RESTORE)
        new LogFormat(LOG_ID_RESTORE_PREV_CHECK_INSTALLED, RESTORE_PREFIX +
                "File from prev session was installed"),
        new LogFormat(LOG_ID_RESTORE_PREV_CHECK_NOT_INSTALLED, RESTORE_PREFIX +
                "File from prev session was not installed"),
        new LogFormat(LOG_ID_RESTORE_PREV_CHECK_FILE_CORRUPTED, RESTORE_PREFIX +
                "File from prev session is corrupted"),
        new LogFormat(LOG_ID_RESTORE_INIT_APP, RESTORE_PREFIX +
                "Initializing of predownload applications"),
        new LogFormat(LOG_ID_RESTORE_DRM_RESETED, RESTORE_PREFIX +
                "DRM was restored"),
        new LogFormat(LOG_ID_RESTORE_DRM_HASH_UPDATED, RESTORE_PREFIX +
                "DRM hash is updated"),
        new LogFormat(LOG_ID_RESTORE_DRM_HASH_NOT_UPDATED, RESTORE_PREFIX +
                "DRM hash is not updated"),
        new LogFormat(LOG_ID_RESTORE_ID_UPDATE_DRM, RESTORE_PREFIX +
                "Need to update DRM file"),
        new LogFormat(LOG_ID_RESTORE_DRM_HASH_ORIGINAL, RESTORE_PREFIX +
                "drm.jar hash: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS, "hash"))),
        new LogFormat(LOG_ID_RESTORE_DRM_HASH_SAVED, RESTORE_PREFIX +
                "Saved hash: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS, "hash"))),
        new LogFormat(LOG_ID_RESTORE_ALL_APP_IN, RESTORE_PREFIX +
                "ALL 2nd party application was installed"),
        new LogFormat(LOG_ID_RESTORE_APP_INSTALLED, RESTORE_PREFIX +
                "App %s is exist",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_RESTORE_APP_UNINSTALL, RESTORE_PREFIX +
                "App %s does not apply installConditions. Uninstall",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_RESTORE_CAN_EMPTY, RESTORE_PREFIX +
                "No data of CAN lids was saved before"),
        new LogFormat(LOG_ID_RESTORE_APP_INSTALL, RESTORE_PREFIX +
                "Install app %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_RESTORE_CAN_ARCHI_TYPE_IS_ERROR, RESTORE_PREFIX +
                "Restore: CAN architecture type is error, received values via %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "CanArchi values via"))),
        new LogFormat(LOG_ID_RESTORE_SAVED_DRM_PROPS_HASH, RESTORE_PREFIX +
                "drm.properties saved hash is %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS, "hash"))),
        new LogFormat(LOG_ID_RESTORE_SUSPENDED, RESTORE_PREFIX +
                "RestoreApplication#restore(): suspended"),
        new LogFormat(LOG_ID_RESTORE_SUSPENDED_WITHIN_CYCLE, RESTORE_PREFIX +
                "RestoreApplication#checkPreDownloadApps(): suspended"),
        new LogFormat(LOG_ID_RESTORE_APP_IS_IN_APP_PACKAGE, RESTORE_PREFIX +
                "%s is exist in app_package",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_RESTORE_APP_NOT_INSTALLED_NOT_IN_DRM, RESTORE_PREFIX +
                "%s is not installed and absent in drm props",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_RESTORE_PREV_UPDATES, RESTORE_PREFIX +
                "previous updates status: cfg = %d, drm = %d",
                Arrays.asList(
                        new DisplayTypeDecInt("cfg"),
                        new DisplayTypeDecInt("drm"))),

        // AppManagerCertVerifier (AMCV)
        new LogFormat(LOG_ID_AMCV_NO_CERT, AMCV_PREFIX +
                "isCertificateValid: no certificates in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "fileName"))),
        new LogFormat(LOG_ID_AMCV_CERT_READING_ISSUE, AMCV_PREFIX +
                "isCertificateValid: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "details"))),
        new LogFormat(LOG_ID_AMCV_GET_CERTS_FROM_APK_NO_SIGNATURES, AMCV_PREFIX +
                "getCertificatesFromApk: no signatures in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "fileName"))),
        new LogFormat(LOG_ID_AMCV_GET_CERTS_FROM_JAR_NO_SIGNATURES, AMCV_PREFIX +
                "getCertificatesFromJar: no signatures in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "fileName"))),
        new LogFormat(LOG_ID_AMCV_GET_CERTS_FROM_JAR_NO_FILE, AMCV_PREFIX +
                "getCertificatesFromJar: file not found"),
        new LogFormat(LOG_ID_AMCV_GET_CERTS_FROM_JAR_EXCEPTION, AMCV_PREFIX +
                "getCertificatesFromJar: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "details"))),
        new LogFormat(LOG_ID_AMCV_GET_CERTS_FROM_APK_NO_FILE, AMCV_PREFIX +
                "getCertificatesFromApk: file not found"),
        new LogFormat(LOG_ID_AMCV_CERT_EXCEPTION, AMCV_PREFIX +
                "getCerificatesFromSignatures: CertificateException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AMCV_IS_CERTIFIED, AMCV_PREFIX +
                "isApkCertified: %s is certified",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AMCV_IS_NOT_CERTIFIED, AMCV_PREFIX +
                "isApkCertified: %s is NOT certified",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),

        // SecondAppStsManagerImpl (APPSTS)
        new LogFormat(LOG_ID_APPSTS_REG_LISTENER, APPSTS_PREFIX +
                "registerSecondAppStsListener: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "caller"))),
        new LogFormat(LOG_ID_APPSTS_UNREG_LISTENER, APPSTS_PREFIX +
                "unregisterSecondAppStsListener: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "caller"))),
        new LogFormat(LOG_ID_APPSTS_SEND_STS_EXCEPTION, APPSTS_PREFIX +
                "sendAppStatuses: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_APPSTS_REG_LISTENER_NULLED, APPSTS_PREFIX +
                "registerSecondAppStsListener: callback is null"),
        new LogFormat(LOG_ID_APPSTS_UNREG_LISTENER_NULLED, APPSTS_PREFIX +
                "unregisterSecondAppStsListener: callback is null"),

        // ESM (ExtendedServiceManager)
        new LogFormat(LOG_ID_ESM_CONNECT, ESM_PREFIX +
                "onServiceConnected"),
        new LogFormat(LOG_ID_ESM_DISCONNECT, ESM_PREFIX +
                "onServiceDisconnected"),

        // PesonalAccountService (PAS)
        new LogFormat(LOG_ID_PAS_ON_DISCONNECTED, PAS_PREFIX +
                "onServiceDisconnected"),
        new LogFormat(LOG_ID_PAS_ON_CONNECTED_REMOTE_EXCEPTION, PAS_PREFIX +
                "onServiceConnected: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_PAS_ON_DISCONNECTED_REMOTE_EXCEPTION, PAS_PREFIX +
                "onServiceDisconnected: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_PAS_ON_CONNECTED, PAS_PREFIX +
                "onServiceConnected"),
        new LogFormat(LOG_ID_PAS_UNREG_CB_NULLED_CB, PAS_PREFIX +
                "unregisterCallBack: callback is null"),
        new LogFormat(LOG_ID_PAS_REG_CB_NULLED_CB, PAS_PREFIX +
                "registerCallBack: callback and cloud interface are null"),
        new LogFormat(LOG_ID_PAS_VALETMODE_ON, PAS_PREFIX +
                "determineCurrentValetMode: ValetMode ON"),
        new LogFormat(LOG_ID_PAS_VALETMODE_OFF, PAS_PREFIX +
                "determineCurrentValetMode: ValetMode OFF"),
        new LogFormat(LOG_ID_PAS_SET_SERVICE_REMOTE_EXCEPTION, PAS_PREFIX +
                "setService: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),

        // FcaSecureTime (FST)
        new LogFormat(LOG_ID_FST_GET_TIME_MILLI, FST_PREFIX +
                "getTimeMilli: system time: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "time"))),

        // AppManagerLoader (AML)
        new LogFormat(LOG_ID_AML_BIND_ISM_SECURITY_EXCEPTION, AML_PREFIX +
                "bindToIsm: SecurityException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AML_BIND_ISM_RESULT, AML_PREFIX +
                "bindToIsm: bound %d",
                Arrays.asList(new DisplayTypeDecInt("bound"))),
        new LogFormat(LOG_ID_AML_BIND_ESM_RESULT, AML_PREFIX +
                "bindToEsm: bound %d",
                Arrays.asList(new DisplayTypeDecInt("bound"))),
        new LogFormat(LOG_ID_AML_BIND_CAR_SERVICE_RESULT, AML_PREFIX +
                "bindFcaCarService: bound %d",
                Arrays.asList(new DisplayTypeDecInt("bound"))),
        new LogFormat(LOG_ID_AML_BIND_CAR_SERVICE_SECURITY_EXCEPTION, AML_PREFIX +
                "bindFcaCarService: SecurityException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AML_BIND_TBM_RESULT, AML_PREFIX +
                "bindTbmControlService: bound %d",
                Arrays.asList(new DisplayTypeDecInt("bound"))),
        new LogFormat(LOG_ID_AML_BIND_TBM_SECURITY_EXCEPTION, AML_PREFIX +
                "bindTbmControlService: SecurityException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AML_LAUNCHING, AML_PREFIX +
                "launch: launching"),
        new LogFormat(LOG_ID_AML_LAUNCHED, AML_PREFIX +
                "launch: launched"),
        new LogFormat(LOG_ID_AML_TERMINATE, AML_PREFIX +
                "terminate"),
        new LogFormat(LOG_ID_AML_BIND_FOTA_SECURITY_EXCEPTION, AML_PREFIX +
                "bindTBMFotaService: SecurityException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AML_BIND_PAS_SECURITY_EXCEPTION, AML_PREFIX +
                "bindPersonalAccontService: SecurityException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AML_BIND_PAS_RESULT, AML_PREFIX +
                "bindPersonalAccontService: bound %d",
                Arrays.asList(new DisplayTypeDecInt("bound"))),
        new LogFormat(LOG_ID_AML_BIND_TBM_FOTA_RESULT, AML_PREFIX +
                "bindTBMFotaService: bound %d",
                Arrays.asList(new DisplayTypeDecInt("bound"))),
        new LogFormat(LOG_ID_AML_BIND_ESM_SECURITY_EXCEPTION, AML_PREFIX +
                "bindToEsm: SecurityException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),

        // VariantInfo (VI)
        new LogFormat(LOG_ID_VI_DISCONNECTED, VI_PREFIX +
                "uninitManager"),
        new LogFormat(LOG_ID_VI_CONNECTED, VI_PREFIX +
                "initManager"),
        new LogFormat(LOG_ID_VI_NULLED_BINDER, VI_PREFIX +
                "initManager: nulled binder"),
        new LogFormat(LOG_ID_VI_INIT_MANAGER_TBM_VAL, VI_PREFIX +
                "initManager: TBM_PRESENT %d",
                Arrays.asList(new DisplayTypeDecInt("TBM_PRESENT"))),
        new LogFormat(LOG_ID_VI_FINISH_TBM_PRESENT_VAL, VI_PREFIX +
                "VariantInfoConnectionEstablisher: finish: TBM_PRESENT %d",
                Arrays.asList(new DisplayTypeDecInt("TBM_PRESENT"))),
        new LogFormat(LOG_ID_VI_START, VI_PREFIX +
                "VariantInfoConnectionEstablisher: start"),
        new LogFormat(LOG_ID_VI_FINISH, VI_PREFIX +
                "VariantInfoConnectionEstablisher: finish"),
        new LogFormat(LOG_ID_VI_MAX_REPEATS, VI_PREFIX +
                "VariantInfoConnectionEstablisher: max repeats"),
        new LogFormat(LOG_ID_VI_STOPPED, VI_PREFIX +
                "VariantInfoConnectionEstablisher: stopped"),
        new LogFormat(LOG_ID_VI_AWAIT_INTERRUPTED, VI_PREFIX +
                "VariantInfoConnectionEstablisher: stop: InterruptedException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_VI_GET_TBM_NO_CACHE_VI_NULL, VI_PREFIX +
                "getTBMPresentAvoidingCache: VariantInfo is null"),
        new LogFormat(LOG_ID_VI_GET_TBM_NO_CACHE_NOT_SUPPORTED, VI_PREFIX +
                "getTBMPresentAvoidingCache: PropertyNotSupported"),
        new LogFormat(LOG_ID_VI_GET_TBM_VI_NULL, VI_PREFIX +
                "getTBMPresent: VariantInfo is null"),
        new LogFormat(LOG_ID_VI_GET_TBM_NOT_SUPPORTED, VI_PREFIX +
                "getTBMPresent: PropertyNotSupported"),

        // FcaCarService (FCS)
        new LogFormat(LOG_ID_FCS_ON_CONNECTED, FCS_PREFIX +
                "onServiceConnected"),
        new LogFormat(LOG_ID_FCS_ON_DISCONNECTED, FCS_PREFIX +
                "onServiceDisconnected"),
        new LogFormat(LOG_ID_FCS_GET_LID_ERROR, FCS_PREFIX +
                "getLid: error: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_LID_ERROR, "lidError"))),
        new LogFormat(LOG_ID_FCS_GET_LID_REMOTE_EXCEPTION, FCS_PREFIX +
                "getLid: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_LID_REMOTE_EXCEPTION, "lidAndMsg"))),
        new LogFormat(LOG_ID_FCS_GET_LID_NOT_CONNECTED, FCS_PREFIX +
                "getLid: not connected"),
        new LogFormat(LOG_ID_FCS_GET_LID_LIST_ERROR, FCS_PREFIX +
                "getLidAsList: error: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_LID_ERROR, "lidError"))),
        new LogFormat(LOG_ID_FCS_GET_LID_LIST_REMOTE_EXCEPTION, FCS_PREFIX +
                "getLidAsList: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_FCS_GET_LID_LIST_REMOTE_EXCEPTION_LID, FCS_PREFIX +
                "getLidAsList: RemoteException: LID: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS, "lidName"))),
        new LogFormat(LOG_ID_FCS_GET_LID_LIST_NOT_CONNECTED, FCS_PREFIX +
                "getLidAsList: not connected"),
        new LogFormat(LOG_ID_FCS_GET_CAN_CONFIG_REMOTE_EXCEPTION, FCS_PREFIX +
                "getCanConfig: RemoteException: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),

        // TBMController (TBM)
        new LogFormat(LOG_ID_TBM_ON_CONNECTED_NULLED_BINDER, TBM_PREFIX +
                "onServiceConnected: nulled binder"),
        new LogFormat(LOG_ID_TBM_ON_CONNECTED, TBM_PREFIX +
                "onServiceConnected"),
        new LogFormat(LOG_ID_TBM_ON_DISCONNECTED, TBM_PREFIX +
                "onServiceDisconnected"),
        new LogFormat(LOG_ID_TBM_GET_ECALL_STS_EXCEPTION, TBM_PREFIX +
                "getCurrentECallStatus: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_TBM_CLBK_ECALLFAILSTS, TBM_PREFIX +
                "onEcallFailStsChanged"),
        new LogFormat(LOG_ID_TBM_CLBK_WIFIFAILSTS, TBM_PREFIX +
                "onWiFiFailStsChanged"),
        new LogFormat(LOG_ID_TBM_CLBK_SYSFAILSTS, TBM_PREFIX +
                "onSystemFailStsChanged"),
        new LogFormat(LOG_ID_TBM_CLBK_CALL_STS, TBM_PREFIX +
                "onCallStateChanged: %x",
                Arrays.asList(new DisplayTypeHexInt("state"))),

        // TbmFotaService (FOTA)
        new LogFormat(LOG_ID_FOTA_ON_CONNECTED, FOTA_PREFIX +
                "onServiceConnected"),
        new LogFormat(LOG_ID_FOTA_ON_DISCONNECTED, FOTA_PREFIX +
                "onServiceDisconnected"),
        new LogFormat(LOG_ID_FOTA_ON_UPDATE_STS_CHANGE, FOTA_PREFIX +
                "onTbmFotaActualUpdateStsChange: isAvailable: %d",
                Arrays.asList(new DisplayTypeDecInt("isAvailable"))),

        // ConfigurationSaver (SAVER_CFG)
        new LogFormat(LOG_ID_CFGS_CONFIG_UPDATED, CFGS_PREFIX +
                "detectConfigurationUpdate: "
                + "isConfigurationUpdated %d, lidsChanged %d, tbmChanged %d, canArchiUpdated %d",
                Arrays.asList(
                        new DisplayTypeDecInt("isConfigurationUpdated"),
                        new DisplayTypeDecInt("lidsChanged"),
                        new DisplayTypeDecInt("tbmChanged"),
                        new DisplayTypeDecInt("canArchiUpdated"))),
        new LogFormat(LOG_ID_CFGS_NO_LIDS_IN_CACHE, CFGS_PREFIX +
                "detectLidsUpdate: No LIDs were found in cache"),
        new LogFormat(LOG_ID_CFGS_NO_LIDS_FROM_CARSERVICE, CFGS_PREFIX +
                "detectLidsUpdate: No LIDs were returned from CarServiceCan"),
        new LogFormat(LOG_ID_CFGS_UNSUPPORTED_LID_TYPE, CFGS_PREFIX +
                "detectLidsUpdate: unsupported type: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_USUPPORTED_LID, "unsupportedLid"))),
        new LogFormat(LOG_ID_CFGS_TBM_UPDATED, CFGS_PREFIX +
                "detectTbmPresenceUpdate: %d",
                Arrays.asList(new DisplayTypeDecInt("TBM_PRESENCE"))),
        new LogFormat(LOG_ID_CFGS_CAN_ARCHI_UPDATED, CFGS_PREFIX +
                "detectCanArchiUpdate: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "CAN_ARCHI"))),
        new LogFormat(LOG_ID_CFGS_LID_UPDATED, CFGS_PREFIX +
                "detectLidsUpdate: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_LID_UPDATE, "updatedLid"))),

        // AppManagerConnector (AMC)
        new LogFormat(LOG_ID_AMC_SET_CUR_STS_EXCEPTION, AMC_PREFIX +
                "setCurrentStatuses: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AMC_UNREG_FOTA_CB_EXCEPTION, AMC_PREFIX +
                "unregisterTbmFotaCallback: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AMC_REG_FOTA_CB_EXCEPTION, AMC_PREFIX +
                "registerTbmFotaCallback: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AMC_UNREG_FOTA_CB_DONE, AMC_PREFIX +
                "unregisterTbmFotaCallback: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AMC_REG_FOTA_CB_DONE, AMC_PREFIX +
                "registerTbmFotaCallback: done"),
        new LogFormat(LOG_ID_AMC_UNREG_TBM_CB_EXCEPTION, AMC_PREFIX +
                "unregisterTbmCallbacks: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AMC_REG_TBM_CB_EXCEPTION, AMC_PREFIX +
                "registerTbmCallbacks: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_AMC_REG_TBM_CB_DONE, AMC_PREFIX +
                "registerTbmCallbacks: done"),
        new LogFormat(LOG_ID_AMC_UNREG_TBM_CB_DONE, AMC_PREFIX +
                "unregisterTbmCallbacks: done"),
        new LogFormat(LOG_ID_AMC_REG_TBM_CB, AMC_PREFIX +
                "registerTbmCallbacks"),
        new LogFormat(LOG_ID_AMC_REG_CALL_CHANGE, AMC_PREFIX +
                "registerTbmCallbacks: registerCallChange: %d",
                Arrays.asList(new DisplayTypeDecInt("result"))),
        new LogFormat(LOG_ID_AMC_REG_ERROR_CHANGE, AMC_PREFIX +
                "registerTbmCallbacks: registerErrorChange: %d",
                Arrays.asList(new DisplayTypeDecInt("result"))),
        new LogFormat(LOG_ID_AMC_UNREG_TBM_CB, AMC_PREFIX +
                "unregisterTbmCallbacks"),
        new LogFormat(LOG_ID_AMC_REG_FOTA_CB, AMC_PREFIX +
                "registerTbmFotaCallback"),
        new LogFormat(LOG_ID_AMC_UNREG_FOTA_CB, AMC_PREFIX +
                "unregisterTbmFotaCallback"),

        // ApplicationManager (AM)
        new LogFormat(LOG_ID_AM_INIT, AM_PREFIX +
                "init"),
        new LogFormat(LOG_ID_AM_ADD_INIT_APP, AM_PREFIX +
                "addInitApplication: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_ADD_APP, AM_PREFIX +
                "addApplication: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_REMOVE, AM_PREFIX +
                "removeApplication: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_AOTA_UPDATE, AM_PREFIX +
                "setAOTA_UPDATE: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_TBM_UPDATE, AM_PREFIX +
                "setTBMupdate: %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_AM_WIFI_ERR, AM_PREFIX +
                "setWIFI_ERR: %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_AM_SYS_ERR, AM_PREFIX +
                "setSYSTEM_ERR: %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_AM_ECALL_ERR, AM_PREFIX +
                "setECALL_ERR: %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_AM_ECALL_ACTIVE, AM_PREFIX +
                "setECALL_ACTIVE: %d",
                Arrays.asList(new DisplayTypeDecInt("status"))),
        new LogFormat(LOG_ID_AM_STATUS, AM_PREFIX +
                "sendToSubscribers: dec: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "applications"))),
        new LogFormat(LOG_ID_AM_SEND, AM_PREFIX +
                "sendToSubscribers: bool: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "applications"))),
        new LogFormat(LOG_ID_AM_SET_INIT_STS, AM_PREFIX +
                "setInitialStatusToApps"),
        new LogFormat(LOG_ID_AM_INIT_EMPTY_LIST, AM_PREFIX +
                "initEmptyList"),
        new LogFormat(LOG_ID_AM_SET_INIT_STATUS_ALL, AM_PREFIX +
                "setInitManualApps"),
        new LogFormat(LOG_ID_AM_SET_APKHASHERROR, AM_PREFIX +
                "setAPKHASH_ERR: set: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_SET_SIGERROR, AM_PREFIX +
                "setSIGNATURE_ERR: set: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_RESET_APKHASHERROR, AM_PREFIX +
                "setAPKHASH_ERR: reset: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_RESET_SIGERROR, AM_PREFIX +
                "setSIGNATURE_ERR: reset: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_AM_SET_WIFI_ERR_FORCED, AM_PREFIX +
                "setWIFI_ERR: Forcibly set WIFI_ERR to true"),
        new LogFormat(LOG_ID_AM_REMOVE_ALL, AM_PREFIX +
                "removeAllApplications"),
        new LogFormat(LOG_ID_AM_INITIALIZING, AM_PREFIX +
                "setINITIALIZING: %d, %s",
                Arrays.asList(
                        new DisplayTypeDecInt("status"),
                        new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),

        // ManifestReceiverDeclaration (MRD)
        new LogFormat(LOG_ID_MRD_NOTIFY_ALL_EXCEPTION, MRD_PREFIX +
                "notifyEntriesAll: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_MRD_NOTIFY_ADD_EXCEPTION, MRD_PREFIX +
                "notifyEntryAdd: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_MRD_NOTIFY_REMOVE_EXCEPTION, MRD_PREFIX +
                "noitifyEntryRemove: exception: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "message"))),
        new LogFormat(LOG_ID_MRD_CALLBACK_ADDED, MRD_PREFIX +
                "registerListener: called by: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "package"))),
        new LogFormat(LOG_ID_MRD_CALLBACK_REMOVED, MRD_PREFIX +
                "unregisterListener: called by: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "package"))),
        new LogFormat(LOG_ID_MRD_NO_METADATA_IN_APK, MRD_PREFIX +
                "addFromManifest: no metadata in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_MRD_INVALID_TAGS_COUNT, MRD_PREFIX +
                "getEventNames: invalid tags count (package = %d, class = %d)",
                Arrays.asList(
                        new DisplayTypeDecInt("packageTags"),
                        new DisplayTypeDecInt("classTags"))),
        new LogFormat(LOG_ID_MRD_INVALID_EVENTS_COUNT, MRD_PREFIX +
                "getEventNames: invalid events count: %d, expected %d",
                Arrays.asList(
                        new DisplayTypeDecInt("events"),
                        new DisplayTypeDecInt("packageTags"))),
        new LogFormat(LOG_ID_MRD_FAILED_TO_GET_VALUE, MRD_PREFIX +
                "getEntries: failed to get value of %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "tag"))),
        new LogFormat(LOG_ID_MRD_NO_PACKAGE_NAME_IN_CLASS_NAME, MRD_PREFIX +
                "getEntries: package name part is absent in class name value"),
        new LogFormat(LOG_ID_MRD_NO_CLASS_NAME_IN_CLASS_NAME, MRD_PREFIX +
                "getEntries: class name part is absent in class name value"),
        new LogFormat(LOG_ID_MRD_ENTRY_ADDED, MRD_PREFIX +
                "getEntries: new entry: %s",
                Arrays.asList(
                        new DisplayTypeString(TAG_SIZE_128_CHARS, "entry"))),
        new LogFormat(LOG_ID_MRD_NO_EVENT_NAMES, MRD_PREFIX +
                "addFromManifest: no event names in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_MRD_NO_ENTRIES, MRD_PREFIX +
                "addFromManifest: no entries in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_MRD_NOTIFICATION_SENT, MRD_PREFIX +
                "addFromManifest: notification sent, count %d",
                Arrays.asList(new DisplayTypeDecInt("entries"))),

        // Suspend to RAM (STR)
        new LogFormat(LOG_ID_STR_ON_SYSTEM_STATE_CHANGE, STR_PREFIX +
                "updateCurrentSystemState: state change: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_SYS_STATE_CHANGE, "stateChange"))),
        new LogFormat(LOG_ID_STR_RESTORE_RESUME_STARTED, STR_PREFIX +
                "doInBackground: started"),
        new LogFormat(LOG_ID_STR_RESTORE_RESUME_FINISHED, STR_PREFIX +
                "doInBackground: finished"),
        new LogFormat(LOG_ID_STR_RUN_RESUME_TASK, STR_PREFIX +
                "setRestoreWasInterrupted: startRestoreResume"),
        new LogFormat(LOG_ID_STR_SEND_SDTR_ON, STR_PREFIX +
                "updateCurrentSystemState: resume not required, send SDTR(ON)"),
        new LogFormat(LOG_ID_STR_CANCEL_RTN_TASKS, STR_PREFIX +
                "updateCurrentSystemState: entered STANDBY, cancel RTN tasks"),
        new LogFormat(LOG_ID_STR_NO_ACTIONS_ON_STATE_CHANGE, STR_PREFIX +
                "updateCurrentSystemState: skip"),
        new LogFormat(LOG_ID_STR_DECLINE_RESUME_TASK_NO_CONNECTION, STR_PREFIX +
                "doInBackground: declined, connections: CAN %d, TMB %d, VI %d",
                Arrays.asList(
                        new DisplayTypeDecInt("fcaCarService"),
                        new DisplayTypeDecInt("tbmController"),
                        new DisplayTypeDecInt("variantInfo"))),
        new LogFormat(LOG_ID_STR_RESUME_SCHEDULED, STR_PREFIX +
                "setRestoreWasInterrupted: restore resume scheduled"),
        new LogFormat(LOG_ID_STR_WRONG_STATE_ON_RESTORE_INTERRUPTION, STR_PREFIX +
                "setRestoreWasInterrupted: wrong system state %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "state"))),
        new LogFormat(LOG_ID_STR_RUN_SCHEDULED_RESUME_TASK, STR_PREFIX +
                "updateCurrentSystemState: run scheduled restore resume"),
        new LogFormat(LOG_ID_STR_WAIT_FOR_RESTORE_INTERRUPT, STR_PREFIX +
                "updateCurrentSystemState: wait for restore to be interrupted"),

        // Return To New (RTN)
        new LogFormat(LOG_ID_RTN_REQUEST_RECEIVED, RTN_PREFIX +
                "execute: received request: code %d, type %s",
                Arrays.asList(
                        new DisplayTypeDecInt("code"),
                        new DisplayTypeString(TAG_SIZE_24_CHARS, "type"))),
        new LogFormat(LOG_ID_RTN_IS_COMPLETED, RTN_PREFIX +
                "execute: completed: code %d",
                Arrays.asList(new DisplayTypeDecInt("code"))),
        new LogFormat(LOG_ID_RTN_LAST_RESET_LOADED, RTN_PREFIX +
                "executeCheckLastRtnTimestamp: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "time"))),
        new LogFormat(LOG_ID_RTN_INIT_TBM_CONN_NOT_SUPPORTED, RTN_PREFIX +
                "registerResetCallback: PropertyNotSupported"),
        new LogFormat(LOG_ID_RTN_TERM_TBM_CONN_NOT_SUPPORTED, RTN_PREFIX +
                "unregisterResetCallback: PropertyNotSupported"),
        new LogFormat(LOG_ID_RTN_RESET_TBM_NOT_SUPPORTED, RTN_PREFIX +
                "tbmReset: PropertyNotSupported"),
        new LogFormat(LOG_ID_RTN_TBM_COMM_TIMEOUT_EXPIRED, RTN_PREFIX +
                "waitForTbmCommCompletion: communication timeout expired"),
        new LogFormat(LOG_ID_RTN_TBM_RESET_ACK, RTN_PREFIX +
                "onResetAckReceived: resetType: %d",
                Arrays.asList(new DisplayTypeDecInt("resetType"))),
        new LogFormat(LOG_ID_RTN_TBM_RESET_FAILED, RTN_PREFIX +
                "onResetFail: resetType: %d",
                Arrays.asList(new DisplayTypeDecInt("resetType"))),
        new LogFormat(LOG_ID_RTN_LAST_RESET_CHANGE, RTN_PREFIX +
                "restoreApps: last reset time changed: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "time"))),
        new LogFormat(LOG_ID_RTN_TBM_RESET_REQUESTED, RTN_PREFIX +
                "requestTbmReset: resetType: %d",
                Arrays.asList(new DisplayTypeDecInt("resetType"))),
        new LogFormat(LOG_ID_RTN_SEND_OK_STATUS, RTN_PREFIX +
                "sendResponse: OK"),
        new LogFormat(LOG_ID_RTN_SEND_NOK_STATUS, RTN_PREFIX +
                "sendResponse: NOK"),
        new LogFormat(LOG_ID_RTN_PARSE_INTENT_ERROR, RTN_PREFIX +
                "execute: intent error, requestCode: %d",
                Arrays.asList(new DisplayTypeDecInt("requestCode"))),
        new LogFormat(LOG_ID_RTN_DECLINE_HMI_RTN, RTN_PREFIX +
                "onReceive: HMI_RTN declined by STR"),
        new LogFormat(LOG_ID_RTN_DECLINE_APP_RTN, RTN_PREFIX +
                "onReceive: APP_RTN declined by STR"),
        new LogFormat(LOG_ID_RTN_DECLINE_CLEAR_PERSONAL_DATA_RTN, RTN_PREFIX +
                "onReceive: CLEAR_PERSONAL_DATA_RTN declined by STR"),

        // AppManagerSaver (AMSVR)
        new LogFormat(LOG_ID_AMSVR_SAVE_FLOAT_DATA_INVALID_INPUT, AMSVR_PREFIX +
                "saveFloatData: invalid input: keys.length = %d, values.length = %d",
                Arrays.asList(
                        new DisplayTypeDecInt("keys.length"),
                        new DisplayTypeDecInt("values.length"))),
        new LogFormat(LOG_ID_AMSVR_SAVE_INT_DATA_INVALID_INPUT, AMSVR_PREFIX +
                "saveIntData: invalid input: keys.length = %d, values.length = %d",
                Arrays.asList(
                        new DisplayTypeDecInt("keys.length"),
                        new DisplayTypeDecInt("values.length"))),

        // AppManager common logs (AMCL)
        new LogFormat(LOG_ID_AMCL_LOG_UTIL_INVALID_CHUNK_SIZE, AMCL_PREFIX +
                "logLongString: invalid chunk size: funcId %d, logId %d, chunkSize %d",
                Arrays.asList(
                        new DisplayTypeDecInt("funcId"),
                        new DisplayTypeDecInt("logId"),
                        new DisplayTypeDecInt("chunkSize")))
    );
}
