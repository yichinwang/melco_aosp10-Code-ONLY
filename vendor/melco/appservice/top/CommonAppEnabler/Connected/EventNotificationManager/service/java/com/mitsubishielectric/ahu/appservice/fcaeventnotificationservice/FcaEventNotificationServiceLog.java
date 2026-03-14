/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

public final class FcaEventNotificationServiceLog {

    public static final int FUNC_ID = 1184;

    private static final int TAG_SIZE_STRING_8 = 8;
    private static final int TAG_SIZE_STRING_16 = 16;
    private static final int TAG_SIZE_STRING_32 = 32;
    private static final int TAG_SIZE_STRING_64 = 64;
    private static final int TAG_SIZE_STRING_128 = 128;
    private static final int TAG_SIZE_STRING_256 = 256;
    private static final int TAG_SIZE_STRING_512 = 512;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_ON_REMOTE_EXCEPTION = 7;

    public static final int LOG_ID_PERSONAL_ACC_CONNECTED_NULL = 8;
    public static final int LOG_ID_BOUND_ERR_PERSONAL_ACC_CONNECT = 9;
    public static final int LOG_ID_SECURITY_EXCEPTION = 10;
    public static final int LOG_ID_CONNECT_PERSONAL_ACC = 11;
    public static final int LOG_ID_DISCONNECT_PERSONAL_ACC = 12;

    public static final int LOG_ID_SAM_ONRECEIVE = 13;
    public static final int LOG_ID_SAM_ENABLED = 14;
    public static final int LOG_ID_SAM_DISABLED = 15;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 16;
    public static final int LOG_ID_SAM_REQUEST_SENT = 17;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 18;

    public static final int LOG_ID_BOUND_ERR_APPMANAGER_CONNECT = 19;
    public static final int LOG_ID_CONNECT_APPAMANAGER = 20;
    public static final int LOG_ID_DISCONNECT_APPAMANAGER = 21;
    public static final int LOG_ID_ON_SET_EVENT = 22;
    public static final int LOG_ID_ON_REMOVE_EVENT = 23;
    public static final int LOG_ID_ON_GET_EVENTS = 24;
    public static final int LOG_ID_SUBSCRIBERS_OBTAINED = 25;
    public static final int LOG_ID_ON_DATA_UPDATE = 26;
    public static final int LOG_ID_EVENT = 27;
    public static final int LOG_ID_PERSONAL_ACC_REGISTER_CALLBACKS = 28;
    public static final int LOG_ID_CONNECT_PERSONAL_ACC_NULL = 29;
    public static final int LOG_ID_PERSONAL_ACC_EXCEPTION_REG_CALLBACKS = 30;
    public static final int LOG_ID_PERSONAL_ACC_EXCEPTION_UNREG_CALLBACKS = 31;
    public static final int LOG_ID_ON_SENT_BROADCAST = 32;  // unused
    public static final int LOG_ID_SENT_BROADCAST = 33;
    public static final int LOG_ID_ON_UNDEFINED_CALLBACK = 34;  //unused
    public static final int LOG_ID_SENT_UNDEFINED_CALLBACK = 35;  //unused
    public static final int LOG_ID_SENT_START_ACTIVITY = 36;
    public static final int LOG_ID_FAILED_TO_NOTIFY_APP = 37;  // unused
    public static final int LOG_ID_CPU_LOAD_ACCEPTABLE_TRUE = 38;
    public static final int LOG_ID_CURRENT_SYSTEM_LOAD = 39;
    public static final int LOG_ID_IOEXCEPTION = 40;
    public static final int LOG_ID_START_MONITORING_SYSTEM_STATE = 41;
    public static final int LOG_ID_DETERMINE_CPU_LOAD_ERROR = 42;
    public static final int LOG_ID_INTERRUPTED_EXCEPTION = 43;

    public static final int LOG_ID_INIT_MANAGER = 44;
    public static final int LOG_ID_UNINIT_MANAGER = 45;
    public static final int LOG_ID_BOUND_ERR_FEATURESET_CONNECT = 46;
    public static final int LOG_ID_ON_PACKAGE_DATA_ADDED = 47;
    public static final int LOG_ID_ON_PACKAGE_DATA_REMOVED = 48;
    public static final int LOG_ID_SUBSCRIBERS_REMOVED = 49;
    public static final int LOG_ID_EVENT_ACTIVATED = 50;
    public static final int LOG_ID_EVENT_DEACTIVATED = 51;
    public static final int LOG_ID_EVENT_UNKNOWN = 52;
    public static final int LOG_ID_UNRESOLVED_ACTIVITY = 53;
    public static final int LOG_ID_EVENT_ADDED_INTO_QUEUE = 54;
    public static final int LOG_ID_IGNITION_STATUS_CHANGED = 55;
    public static final int LOG_ID_ACTIVATION_STATUS_CHANGED = 56;
    public static final int LOG_ID_USER_CONSENT_STATUS_CHANGED = 57;
    public static final int LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME = 58;

    /**
     * JNI-related logs, used only for CSV generation
     * Should be the same as the definitions in events_jni_log.h
     */
    private static final int LOG_ID_TOUCH_JENV_ERROR = 101;
    private static final int LOG_ID_TOUCH_JAVA_CLASS_ERROR = 102;
    private static final int LOG_ID_TOUCH_NATIVE_METHODS_ERROR = 103;
    private static final int LOG_ID_TOUCH_WORKER_THREAD_ERROR = 104;
    private static final int LOG_ID_KEY_JENV_ERROR = 105;
    private static final int LOG_ID_KEY_JAVA_CLASS_ERROR = 106;
    private static final int LOG_ID_KEY_NATIVE_METHODS_ERROR = 107;
    private static final int LOG_ID_KEY_WORKER_THREAD_ERROR = 108;

    public final static List<LogFormat> logMessageFormats = Arrays.asList(
        new LogFormat(LOG_ID_ON_CREATE, "onCreate()"),
        new LogFormat(LOG_ID_ON_DESTROY, "onDestroy()"),
        new LogFormat(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x",
                Arrays.asList(new DisplayTypeHexInt("flags"))),
        new LogFormat(LOG_ID_ON_BIND, "onBind()"),
        new LogFormat(LOG_ID_ON_REMOTE_EXCEPTION, "RemoteException occurred, method: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_256, "method"))),

        new LogFormat(LOG_ID_PERSONAL_ACC_CONNECTED_NULL, "PersonalAccoutConnection is null"),
        new LogFormat(LOG_ID_BOUND_ERR_PERSONAL_ACC_CONNECT, "PersonalAccout was not bound"),
        new LogFormat(LOG_ID_SECURITY_EXCEPTION, "SecurityException occurred"),
        new LogFormat(LOG_ID_CONNECT_PERSONAL_ACC, "PersonalAccout connected"),
        new LogFormat(LOG_ID_DISCONNECT_PERSONAL_ACC, "PersonalAccout disconnected"),

        new LogFormat(LOG_ID_SAM_ONRECEIVE, "onReceive"),
        new LogFormat(LOG_ID_SAM_ENABLED, "SAM is enabled"),
        new LogFormat(LOG_ID_SAM_DISABLED, "SAM is disabled"),
        new LogFormat(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus"),
        new LogFormat(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast"),
        new LogFormat(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission"),

        new LogFormat(LOG_ID_BOUND_ERR_APPMANAGER_CONNECT, "AppManager was not bound"),
        new LogFormat(LOG_ID_CONNECT_APPAMANAGER, "AppManager connected"),
        new LogFormat(LOG_ID_DISCONNECT_APPAMANAGER, "AppManager disconnected"),
        new LogFormat(LOG_ID_ON_SET_EVENT, "set %d event",
                Arrays.asList(new DisplayTypeDecInt("event"))),
        new LogFormat(LOG_ID_ON_REMOVE_EVENT, "remove %d event",
                Arrays.asList(new DisplayTypeDecInt("event"))),
        new LogFormat(LOG_ID_ON_GET_EVENTS, "getEvents"),
        new LogFormat(LOG_ID_SUBSCRIBERS_OBTAINED, "Subscibers from AppManager (event / packageName : className): %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_512, "subscriber"))),
        new LogFormat(LOG_ID_ON_DATA_UPDATE, "onDataListUpdated"),
        new LogFormat(LOG_ID_EVENT, "notifyPersonalAccountChange %d received",
                Arrays.asList(new DisplayTypeDecInt("status"))),

        new LogFormat(LOG_ID_PERSONAL_ACC_REGISTER_CALLBACKS, "PersonalAccout callbacks registered"),
        new LogFormat(LOG_ID_CONNECT_PERSONAL_ACC_NULL, "PersonalAccout is null"),
        new LogFormat(LOG_ID_PERSONAL_ACC_EXCEPTION_REG_CALLBACKS, "PersonalAccout registring remoteException"),
        new LogFormat(LOG_ID_PERSONAL_ACC_EXCEPTION_UNREG_CALLBACKS, "PersonalAccout unregistring remoteException"),
        new LogFormat(LOG_ID_ON_SENT_BROADCAST, "sendBroadcastToSubscribers"),
        new LogFormat(LOG_ID_SENT_BROADCAST, "Broadcast is sent, event hashcode = %d",
                Arrays.asList(new DisplayTypeDecInt("hashcode"))),
        new LogFormat(LOG_ID_ON_UNDEFINED_CALLBACK, "sendActivityUndefCallback"),
        new LogFormat(LOG_ID_SENT_UNDEFINED_CALLBACK, "UndefCallback is sent for package:%s, class:%s",
                Arrays.asList(  // two strings should not be logged as different parameters
                        new DisplayTypeString(TAG_SIZE_STRING_128, "packageName"),
                        new DisplayTypeString(TAG_SIZE_STRING_128, "className"))),
        new LogFormat(LOG_ID_SENT_START_ACTIVITY, "startActivity is sent to %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_256, "(package : class)"))),
        new LogFormat(LOG_ID_FAILED_TO_NOTIFY_APP,"Failed to notify an app. package:%s, class:%s",
                Arrays.asList(  // two strings should not be logged as different parameters
                        new DisplayTypeString(TAG_SIZE_STRING_128, "packageName"),
                        new DisplayTypeString(TAG_SIZE_STRING_128, "className"))),
        new LogFormat(LOG_ID_CPU_LOAD_ACCEPTABLE_TRUE,"CPU load is acceptable"),
        new LogFormat(LOG_ID_CURRENT_SYSTEM_LOAD, "Current system load(cpu): usage = %d",
                Arrays.asList(new DisplayTypeDecInt("usage"))),
        new LogFormat(LOG_ID_IOEXCEPTION, "SystemLoadMonitor: IOException"),
        new LogFormat(LOG_ID_START_MONITORING_SYSTEM_STATE, "Start monitoring system state"),
        new LogFormat(LOG_ID_DETERMINE_CPU_LOAD_ERROR, "Error of determine cpu load"),
        new LogFormat(LOG_ID_INTERRUPTED_EXCEPTION, "SystemLoadMonitor: InterruptedException"),

        new LogFormat(LOG_ID_INIT_MANAGER, "initManager: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_128, "className"))),
        new LogFormat(LOG_ID_UNINIT_MANAGER, "uninitManager: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_128, "className"))),
        new LogFormat(LOG_ID_BOUND_ERR_FEATURESET_CONNECT, "FeatureSet was not bound"),
        new LogFormat(LOG_ID_ON_PACKAGE_DATA_ADDED, "onPackageDataAdded"),
        new LogFormat(LOG_ID_ON_PACKAGE_DATA_REMOVED, "onPackageDataRemoved"),
        new LogFormat(LOG_ID_SUBSCRIBERS_REMOVED, "Subscibers removed: package %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_128, "packageName"))),
        new LogFormat(LOG_ID_EVENT_ACTIVATED, "Event activated: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_64, "eventName"))),
        new LogFormat(LOG_ID_EVENT_DEACTIVATED, "Event deactivated: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_64, "eventName"))),
        new LogFormat(LOG_ID_EVENT_UNKNOWN, "Event unknown: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_64, "eventName"))),
        new LogFormat(LOG_ID_UNRESOLVED_ACTIVITY, "Cannot resolve activity: className = %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_128, "className"))),
        new LogFormat(LOG_ID_EVENT_ADDED_INTO_QUEUE, "Event %d for %s added into queue",
                Arrays.asList(
                        new DisplayTypeHexInt("hashcode"),
                        new DisplayTypeString(TAG_SIZE_STRING_128, "className"))),
        new LogFormat(LOG_ID_IGNITION_STATUS_CHANGED, "Ignition status has been changed: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_8, "status"))),
        new LogFormat(LOG_ID_ACTIVATION_STATUS_CHANGED, "Activation status has been changed: eventName/status = %s",
                Arrays.asList(
                        new DisplayTypeString(TAG_SIZE_STRING_64, "eventName/status"))),
        new LogFormat(LOG_ID_USER_CONSENT_STATUS_CHANGED, "User consent status has been changed: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_16, "status"))),
        new LogFormat(LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME, "Unknown class name for update binder request"),

        /**
         * JNI-related logs, used only for CSV generation
         * Should be the same as the LogMessageFormats in events_jni_log.h
         */
        new LogFormat(LOG_ID_TOUCH_JENV_ERROR, "TOUCH: Unable to get Java environment"),
        new LogFormat(LOG_ID_TOUCH_JAVA_CLASS_ERROR, "TOUCH: Unable to find Java class"),
        new LogFormat(LOG_ID_TOUCH_NATIVE_METHODS_ERROR, "TOUCH: Unable to register native methods"),
        new LogFormat(LOG_ID_TOUCH_WORKER_THREAD_ERROR, "TOUCH: Unable to attach worker thread"),
        new LogFormat(LOG_ID_KEY_JENV_ERROR, "KEY: Unable to get Java environment"),
        new LogFormat(LOG_ID_KEY_JAVA_CLASS_ERROR, "KEY: Unable to find Java class"),
        new LogFormat(LOG_ID_KEY_NATIVE_METHODS_ERROR, "KEY: Unable to register native methods"),
        new LogFormat(LOG_ID_KEY_WORKER_THREAD_ERROR, "KEY: Unable to attach worker thread")
    );
}
