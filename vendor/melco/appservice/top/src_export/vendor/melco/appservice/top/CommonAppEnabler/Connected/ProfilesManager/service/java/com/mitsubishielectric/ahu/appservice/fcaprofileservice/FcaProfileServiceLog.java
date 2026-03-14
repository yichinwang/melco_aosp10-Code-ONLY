/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public final class FcaProfileServiceLog {

    public static final int FUNC_ID = 1153;
    public static final int FUNC_ID_CAE_PROFILE_DATA = 2000037;

    private static final int TAG_SIZE_STRING_256 = 256;
    private static final int TAG_SIZE_STRING_512 = 512;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_GET_CURRENT_PROFILE = 5;
    public static final int LOG_ID_GET_PROFILE_LIST = 6;
    public static final int LOG_ID_GET_CONNECTED_PROFILE_DATA = 7;
    public static final int LOG_ID_SET_CONNECTED_PROFILE_DATA = 8;
    public static final int LOG_ID_PROFILE_DATA = 9;
    public static final int LOG_ID_PROFILE_DATA_IS_NULL = 10;
    public static final int LOG_ID_GET_UPLOAD_SYNC_TYPE = 14;
    public static final int LOG_ID_SET_UPLOAD_SYNC_TYPE = 15;
    public static final int LOG_ID_GET_DOWNLOAD_SYNC_TYPE = 16;
    public static final int LOG_ID_SET_DOWNLOAD_SYNC_TYPE = 17;
    public static final int LOG_ID_REGISTER_SYNC_TYPE_CHANGE = 18;
    public static final int LOG_ID_UNREGISTER_SYNC_TYPE_CHANGE = 19;
    public static final int LOG_ID_REGISTER_PROFILE_CHANGE = 20;
    public static final int LOG_ID_UNREGISTER_PROFILE_CHANGE = 21;
    public static final int LOG_ID_ON_UPLOAD_SYNC_TYPE = 22;
    public static final int LOG_ID_ON_DOWNLOAD_SYNC_TYPE = 23;
    public static final int LOG_ID_REGISTER_PROFILE_LIST_CHANGE = 24;
    public static final int LOG_ID_UNREGISTER_PROFILE_LIST_CHANGE = 25;
    public static final int LOG_ID_REGISTER_FAIL_CALLBACK = 26;
    public static final int LOG_ID_UNREGISTER_FAIL_CALLBACK = 27;

    public static final int LOG_ID_SAM_ONRECEIVE = 28;
    public static final int LOG_ID_SAM_ENABLED = 29;
    public static final int LOG_ID_SAM_DISABLED = 30;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 31;
    public static final int LOG_ID_SAM_REQUEST_SENT = 32;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 33;

    public static final int LOG_ID_PERSONAL_ACC_CONNECTED_NULL = 34;
    public static final int LOG_ID_BOUND_ERR_PERSONAL_ACC_CONNECT = 35;
    public static final int LOG_ID_SECURITY_EXCEPTION = 36;
    public static final int LOG_ID_CONNECT_PERSONAL_ACC = 37;
    public static final int LOG_ID_DISCONNECT_PERSONAL_ACC = 38;
    public static final int LOG_ID_REMOTE_EXCEPTION = 39;
    public static final int LOG_ID_CONNECT_PERSONAL_ACC_NULL = 40;
    public static final int LOG_ID_GET_CLOUD_AIDL = 41;
    public static final int LOG_ID_NOTIFY_PROFILE_CHANGE = 42;
    public static final int LOG_ID_NOTIFY_PROFILE_LIST = 43;
    public static final int LOG_ID_PERSONAL_ACC_FCAPROFILE_NULL = 44;
    public static final int LOG_ID_PERSONAL_ACC_FCAPROFILE_LIST_NULL = 45;
    public static final int LOG_ID_GET_ALL_PROFILE_DATA = 46;
    public static final int LOG_ID_JSON_EXCEPTION = 47;
    public static final int LOG_ID_NOTIFY_SETTINGS_CHANGE = 48;
    public static final int LOG_ID_NOTIFY_ERROR_STATUS = 49;

    public static final int LOG_ID_NOTIFY_PAS_STATUS_CHANGED = 50;
    public static final int LOG_ID_PROFILE_DATA_IS_LOCKED = 51;
    public static final int LOG_ID_PROFILE_DATA_IS_NOT_LOCKED = 52;
    public static final int LOG_ID_NOTIFY_PAS_STATUS_SKIPPED = 53;
    public static final int LOG_ID_GET_CURRENT_PROFILE_DATA_LOCKED = 54;
    public static final int LOG_ID_GET_PROFILE_LIST_DATA_LOCKED = 55;
    public static final int LOG_ID_GET_CONNECTED_PROFILE_DATA_DATA_LOCKED = 56;
    public static final int LOG_ID_SET_CONNECTED_PROFILE_DATA_DATA_LOCKED = 57;
    public static final int LOG_ID_PAS_STATUS_BOUND_FAIL = 58;
    public static final int LOG_ID_PAS_STATUS_BOUND_FAIL_EXCEPTION = 59;
    public static final int LOG_ID_PAS_STATUS_CONN_SERVICE_NULL = 60;
    public static final int LOG_ID_PAS_STATUS_CONN_CONNECTED = 61;
    public static final int LOG_ID_PAS_STATUS_CONN_CLBCK_REGISTERED = 62;
    public static final int LOG_ID_PAS_STATUS_CONN_CLBCK_NOT_REGISTERED_EXCEPT = 63;
    public static final int LOG_ID_PAS_STATUS_CONN_LISTENER_SERVICE_NULL = 64;
    public static final int LOG_ID_PAS_STATUS_CONN_DISCONNECTED = 65;
    public static final int LOG_ID_PAS_STATUS_LISTENER_UNREG_EXCEPT = 66;
    public static final int LOG_ID_PROFILE_DATA_MAP_KEY_NOT_SUPPORTED = 67;
    public static final int LOG_ID_PROFILE_DATA_MAP_CONVERTED_KEY_NOT_FOUND = 68;
    public static final int LOG_ID_PROFILE_DATA_MAP_VALUE_NOT_SUPPORTED = 69;
    public static final int LOG_ID_PROFILE_DATA_MAP_ALL_ENTRIES_NOT_SUPPORTED = 70;

    public static final int LOG_ID_MAP_DIFF_ERR = 71;
    public static final int LOG_ID_BINDING_DIED_PERSONAL_ACC = 72;

    public static final int LOG_ID_CONDVAR_TIMEOUT = 73;
    public static final int LOG_ID_INTERRUPTED_EXCEPTION = 74;
    public static final int LOG_ID_WAIT_FOR_START_AND_GET_MODULE_COUNT = 75;
    public static final int LOG_ID_CANCEL_ACTIVE_MONITOR_EXCEPTION = 76;
    public static final int LOG_ID_PROFILE_DATA_CHANGE_REJECTED = 77;
    public static final int LOG_ID_PROCESS_MONITOR_ASYNC  = 78;
    public static final int LOG_ID_PACKAGES_IS_NULL  = 79;
    public static final int LOG_ID_ILLEGAL_STATE_EXCEPTION  = 80;
    public static final int LOG_ID_DETERMINE_CALLING_PACKAGE_NAME  = 81;
    public static final int LOG_ID_DETERMINE_CALLING_PACKAGE_NAME_SELECTED_NAME  = 82;
    public static final int LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_NOTIFICATION_COUNT  = 83;
    public static final int LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_TO_CLOUD  = 84;
    public static final int LOG_ID_NOTIFY_ERROR_STATUS_SET_PROFILE_DATA_ERROR  = 85;
    public static final int LOG_ID_SET_CONNECTED_PROFILE_DATA_PAS_HAS_NOT_BEEN_REQUESTED  = 86;
    public static final int LOG_ID_AFFECTED_MODULE_COUNT_FUTURE_GET_EXCEPTION  = 87;
    public static final int LOG_ID_AFFECTED_MODULE_COUNT_IS_NOT_POSITIVE = 88;
    public static final int LOG_ID_GET_DOWNLOAD_SYNC_TYPE_FAILED_BINDER_IS_NULL = 89;
    public static final int LOG_ID_PROFILE_DATA_LOG = 90;
    public static final int LOG_ID_JSON_EXCEPTION_WITH_ARGUMENT = 91;
    public static final int LOG_ID_INIT_MANAGER = 92;
    public static final int LOG_ID_UNINIT_MANAGER = 93;
    public static final int LOG_ID_UNKNOWN_CLASS_NAME = 94;
    public static final int LOG_ID_TIMEOUT_IS_OVER = 95;
    public static final int LOG_ID_RTN_EVENT_RECEIVED = 96;
    public static final int LOG_ID_RTN_IO_EXCEPTION = 97;
    public static final int LOG_ID_PROFILE_DATA_LOCKED = 98;

    protected static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_GET_CURRENT_PROFILE,
            "getCurrentProfile()\n");
        logMessageFormats.put(LOG_ID_GET_PROFILE_LIST,
            "getProfileList()\n");
        logMessageFormats.put(LOG_ID_GET_CONNECTED_PROFILE_DATA,
            "getConnectedProfileData(): type: %x\n");
        logMessageFormats.put(LOG_ID_SET_CONNECTED_PROFILE_DATA,
            "setConnectedProfileData(): type: %x\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA, "ProfileData: %s\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_IS_NULL, "profileData is null\n");
        logMessageFormats.put(LOG_ID_GET_UPLOAD_SYNC_TYPE,
            "getUploadSyncType()\n");
        logMessageFormats.put(LOG_ID_SET_UPLOAD_SYNC_TYPE,
            "setUploadSyncType(): type: %x\n");
        logMessageFormats.put(LOG_ID_GET_DOWNLOAD_SYNC_TYPE,
            "getDownloadSyncType()\n");
        logMessageFormats.put(LOG_ID_SET_DOWNLOAD_SYNC_TYPE,
            "setDownloadSyncType(): type: %x\n");
        logMessageFormats.put(LOG_ID_REGISTER_SYNC_TYPE_CHANGE,
            "registerSyncTypeChange()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_SYNC_TYPE_CHANGE,
            "unregisterSyncTypeChange()\n");
        logMessageFormats.put(LOG_ID_REGISTER_PROFILE_CHANGE,
            "registerProfileChange()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_PROFILE_CHANGE,
            "unregisterProfileChange()\n");
        logMessageFormats.put(LOG_ID_ON_UPLOAD_SYNC_TYPE,
            "onUploadSyncTypeChange: newSyncType: %d\n");
        logMessageFormats.put(LOG_ID_ON_DOWNLOAD_SYNC_TYPE,
            "onDownloadSyncTypeChange: newSyncType: %d\n");
        logMessageFormats.put(LOG_ID_REGISTER_PROFILE_LIST_CHANGE,
            "registerProfileListChange()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_PROFILE_LIST_CHANGE,
            "unregisterProfileListChange()\n");
        logMessageFormats.put(LOG_ID_REGISTER_FAIL_CALLBACK,
            "registerFailCallback()\n");
        logMessageFormats.put(LOG_ID_UNREGISTER_FAIL_CALLBACK,
            "unregisterFailCallback()\n");

        logMessageFormats.put(LOG_ID_SAM_ONRECEIVE, "onReceive\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM is enabled\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM is disabled\n");
        logMessageFormats.put(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus\n");
        logMessageFormats.put(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission\n");

        logMessageFormats.put(LOG_ID_PERSONAL_ACC_CONNECTED_NULL, "PersonalAccoutConnection is null\n");
        logMessageFormats.put(LOG_ID_BOUND_ERR_PERSONAL_ACC_CONNECT, "PersonalAccout was not bound\n");
        logMessageFormats.put(LOG_ID_SECURITY_EXCEPTION, "SecurityException occurred\n");
        logMessageFormats.put(LOG_ID_CONNECT_PERSONAL_ACC, "PersonalAccout connected\n");
        logMessageFormats.put(LOG_ID_DISCONNECT_PERSONAL_ACC, "PersonalAccout disconnected\n");
        logMessageFormats.put(LOG_ID_REMOTE_EXCEPTION, "RemoteException occurred\n");
        logMessageFormats.put(LOG_ID_CONNECT_PERSONAL_ACC_NULL, "PersonalAccout is null\n");
        logMessageFormats.put(LOG_ID_GET_CLOUD_AIDL, "Get cloud intrface from PersonalAccout\n");
        logMessageFormats.put(LOG_ID_NOTIFY_PROFILE_CHANGE, "notifyProfileChange\n");
        logMessageFormats.put(LOG_ID_NOTIFY_PROFILE_LIST, "notifyProfileList\n");
        logMessageFormats.put(LOG_ID_PERSONAL_ACC_FCAPROFILE_NULL,
            "FCAProfile from PersonalAccout is null\n");
        logMessageFormats.put(LOG_ID_PERSONAL_ACC_FCAPROFILE_LIST_NULL,
            "FCAProfile list from PersonalAccout is null\n");
        logMessageFormats.put(LOG_ID_GET_ALL_PROFILE_DATA,
            "Get all profile data from PersonalAccout\n");
        logMessageFormats.put(LOG_ID_JSON_EXCEPTION, "JSONException occurred in method %s\n");
        logMessageFormats.put(LOG_ID_NOTIFY_SETTINGS_CHANGE, "notifySettingsChange\n");
        logMessageFormats.put(LOG_ID_NOTIFY_ERROR_STATUS, "notifyErrorStatus: errorType: %d\n");

        logMessageFormats.put(LOG_ID_NOTIFY_PAS_STATUS_CHANGED,
                "notifyPersonalAccountChange(): status: %d\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_IS_LOCKED, "Profile data is LOCKED\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_IS_NOT_LOCKED, "Profile data is NOT_LOCKED\n");
        logMessageFormats.put(LOG_ID_NOTIFY_PAS_STATUS_SKIPPED,
                "notifyPersonalAccountChange(): status skipped\n");
        logMessageFormats.put(LOG_ID_GET_CURRENT_PROFILE_DATA_LOCKED,
                "getCurrentProfile(): profile data is locked\n");
        logMessageFormats.put(LOG_ID_GET_PROFILE_LIST_DATA_LOCKED,
                "getProfileList(): profile data is locked\n");
        logMessageFormats.put(LOG_ID_GET_CONNECTED_PROFILE_DATA_DATA_LOCKED,
                "getConnectedProfileData(): profile data is locked\n");
        logMessageFormats.put(LOG_ID_SET_CONNECTED_PROFILE_DATA_DATA_LOCKED,
                "setConnectedProfileData(): profile data is locked\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_BOUND_FAIL,
                "bindPersonalAccountServiceStatus(): failed\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_BOUND_FAIL_EXCEPTION,
                "bindPersonalAccountServiceStatus(): failed (SecurityException)\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_CONN_SERVICE_NULL,
                "PasStatusConnection: service is null\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_CONN_CONNECTED,
                "PasStatusConnection: connected\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_CONN_CLBCK_REGISTERED,
                "PasStatusConnection: status callback registered\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_CONN_CLBCK_NOT_REGISTERED_EXCEPT,
                "PasStatusConnection: status callback NOT registered (RemoteException)\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_CONN_LISTENER_SERVICE_NULL,
                "PasStatusConnection: PersonalAccountListenerService is null\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_CONN_DISCONNECTED,
                "PasStatusConnection: disconnected\n");
        logMessageFormats.put(LOG_ID_PAS_STATUS_LISTENER_UNREG_EXCEPT,
                "IPersonalAccountListenerService#unregisterCallBack(): RemoteException\n");

        logMessageFormats.put(LOG_ID_PROFILE_DATA_MAP_KEY_NOT_SUPPORTED,
                "ProfileData conversion: data entry skipped: key not found = %s\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_MAP_CONVERTED_KEY_NOT_FOUND,
                "ProfileData conversion: data entry skipped: converted_key is not found\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_MAP_VALUE_NOT_SUPPORTED,
                "ProfileData conversion: data entry skipped: value not found = %s\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_MAP_ALL_ENTRIES_NOT_SUPPORTED,
                "ProfileData conversion: ALL data entries are invalid and were skipped\n");

        logMessageFormats.put(LOG_ID_MAP_DIFF_ERR,
                "mapDifference(): diff cannot be calculated. The size of PAS data is less than the size of local data\n");
        logMessageFormats.put(LOG_ID_BINDING_DIED_PERSONAL_ACC, "PersonalAccout: binding died\n");

        logMessageFormats.put(LOG_ID_CONDVAR_TIMEOUT, "Condition timeout\n");
        logMessageFormats.put(LOG_ID_INTERRUPTED_EXCEPTION, "InterruptedException: method = %s\n");
        logMessageFormats.put(LOG_ID_WAIT_FOR_START_AND_GET_MODULE_COUNT,
                "waitForStartAndGetModuleCount()\n");
        logMessageFormats.put(LOG_ID_CANCEL_ACTIVE_MONITOR_EXCEPTION,
                "Exception in cancelActiveMonitor: %s\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_CHANGE_REJECTED,
                "processMonitorAsync(): profile data change regected\n");
        logMessageFormats.put(LOG_ID_PROCESS_MONITOR_ASYNC, "processMonitorAsync()\n");
        logMessageFormats.put(LOG_ID_PACKAGES_IS_NULL,
                "determineCallingPackageName(): packages in null\n");
        logMessageFormats.put(LOG_ID_ILLEGAL_STATE_EXCEPTION, "IllegalStateException\n");
        logMessageFormats.put(LOG_ID_DETERMINE_CALLING_PACKAGE_NAME,
                "determineCallingPackageName()\n");
        logMessageFormats.put(LOG_ID_DETERMINE_CALLING_PACKAGE_NAME_SELECTED_NAME,
                "determineCallingPackageName() selected name: %s\n");
        logMessageFormats.put(LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_NOTIFICATION_COUNT,
                "notifyProfilePropertyChangeNotificationCount() count: %d\n");
        logMessageFormats.put(LOG_ID_NOTIFY_PROFILE_PROPERTY_CHANGE_TO_CLOUD,
                "notifyProfilePropertyChangeToCloud() moduleId: (%d) status: (%d)\n");
        logMessageFormats.put(LOG_ID_NOTIFY_ERROR_STATUS_SET_PROFILE_DATA_ERROR,
                "notifyErrorStatusAsync(): SET_PROFILE_DATA_ERROR\n");
        logMessageFormats.put(LOG_ID_SET_CONNECTED_PROFILE_DATA_PAS_HAS_NOT_BEEN_REQUESTED,
                "setConnectedProfileData(): PAS has not been requested\n");
        logMessageFormats.put(LOG_ID_AFFECTED_MODULE_COUNT_FUTURE_GET_EXCEPTION,
                "setConnectedProfileData(): Future's get() exception: %s\n");
        logMessageFormats.put(LOG_ID_AFFECTED_MODULE_COUNT_IS_NOT_POSITIVE,
                "setConnectedProfileData(): affected module count is not positive: count(%d)\n");
        logMessageFormats.put(LOG_ID_GET_DOWNLOAD_SYNC_TYPE_FAILED_BINDER_IS_NULL,
                "isAdapterInitialized(): binder is null\n");
        logMessageFormats.put(LOG_ID_INIT_MANAGER, "initManager(): %s\n");
        logMessageFormats.put(LOG_ID_UNINIT_MANAGER, "uninitManager(): %s\n");
        logMessageFormats.put(LOG_ID_UNKNOWN_CLASS_NAME, "Unknown class name: %s\n");
        logMessageFormats.put(LOG_ID_TIMEOUT_IS_OVER, "Timeout of Profile unlock state is over\n");
        logMessageFormats.put(LOG_ID_RTN_EVENT_RECEIVED, "RTN event is received\n");
        logMessageFormats.put(LOG_ID_RTN_IO_EXCEPTION, "IOException occurred in method %s\n");
        logMessageFormats.put(LOG_ID_PROFILE_DATA_LOCKED, "Profile data is not available\n");
    }

    public final static List<LogFormat> caeProfileData = Arrays.asList(
        new LogFormat(LOG_ID_PROFILE_DATA_LOG, "%s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_512, "value"))),
        new LogFormat(LOG_ID_JSON_EXCEPTION_WITH_ARGUMENT, "JSONException occurred, tag: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_256, "tag")))
    );
}
