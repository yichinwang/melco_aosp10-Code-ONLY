/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

import java.util.concurrent.atomic.AtomicBoolean;

public final class UtilLibraryLog {

    private static final AtomicBoolean mInitialized = new AtomicBoolean(false);
    public static final int FUNC_ID = 2000035;
    public static final String STR_WORD_DELIMITER = "/";

    // Should make process of adding new logs faster
    private static final int ESM_ID_OFFSET = 50;
    private static final int VCM_ADAPTER_OFFSET = 100;
    private static final int DYNAMIC_GEN_RESOLVER_OFFSET = 200;
    private static final int TAG_SIZE_CHARS = 256;
    private static final int TAG_SIZE_EXCEPTION_CAUSE_CHARS = 512;
    private static final int TAG_SIZE_32_CHARS = 32;
    private static final int TAG_SIZE_16_CHARS = 16;

    // For ServiceConnector
    public static final int LOG_ID_SERVICE_CONNECTOR_CTOR = 1;
    public static final int LOG_ID_SERVICE_CONNECTOR_CONNECT_TO_SERVICE = 2;
    public static final int LOG_ID_SERVICE_CONNECTOR_FAILED_TO_BIND_SERVICE = 3;
    public static final int LOG_ID_SERVICE_CONNECTOR_DISCONNECT_FROM_SERVICE = 4;
    public static final int LOG_ID_SERVICE_CONNECTOR_ON_SERVICE_CONNECTED = 5;
    public static final int LOG_ID_SERVICE_CONNECTOR_ON_SERVICE_DISCONNECTED = 6;
    public static final int LOG_ID_SERVICE_CONNECTOR_ON_NULL_BINDING = 7;
    public static final int LOG_ID_SERVICE_CONNECTOR_ON_BINDING_DIED = 8;

     // For ESMServiceConnector
    public static final int LOG_ID_ESM_SERVICE_CONNECTOR_CTOR = 1 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_INIT_MANAGER = 2 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_UNINIT_MANAGER = 3 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_CONNECT_TO_SERVICE = 4 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_FAILED_TO_GET_SERVICE = 5 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_FAILED_TO_SCHEDULE_CONNECTION = 6 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_DISCONNECT_FROM_SERVICE = 7 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_CREATE_AND_REGISTER_BROADCAST_RECEIVER = 8 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE = 9 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_INTENT = 10 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_BUNDLE = 11 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_BINDER = 12 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_UNREGISTER_BROADCAST_RECEIVER = 13 + ESM_ID_OFFSET;
    public static final int LOG_ID_ESM_SERVICE_ESM_IS_NOT_CONNECTED = 14 + ESM_ID_OFFSET;

    // For VehicleConfigAdapter
    public static final int LOG_ID_VCM_ADAPTER_INITIALIZED = 1 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_TERMINATED = 2 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED = 3 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REQUEST_COMPLETED = 4 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REQUEST_REPEATED = 5 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REQUEST_EXECUTED = 6 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED = 7 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID = 8 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE = 9 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_INT = 10 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_STRING = 11 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED = 12 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_EXCEPTION = 13 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_INTERRUPTED_EXCEPTION = 14 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REPEATING_TASK_FINISHED_WITH_INVALID_RESULT = 15 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REPEATING_TASK_IS_NOT_SET = 16 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_TASK_SENT_TO_COMPLETABLE_RESPONSE_MORE_THAN_ONCE = 17 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY = 18 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY_SIZE = 19 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_INVALID_BYTE_ARRAY_SIZE = 20 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED_STR = 21 + VCM_ADAPTER_OFFSET;
    public static final int LOG_ID_VCM_ADAPTER_REPEAT_REQUEST_WAS_CALLED = 22 + VCM_ADAPTER_OFFSET;

    // For DynamicGenResolver
    public static final int LOG_ID_DYNAMIC_GEN_PROXI_KEYS_INVALID = 1 + DYNAMIC_GEN_RESOLVER_OFFSET;
    public static final int LOG_ID_DYNAMIC_GEN_RESOLVER_SETTINGS = 2 + DYNAMIC_GEN_RESOLVER_OFFSET;
    public static final int LOG_ID_DYNAMIC_GEN_RESOLVER_RESULT = 3 + DYNAMIC_GEN_RESOLVER_OFFSET;
    public static final int LOG_ID_DYNAMIC_GEN_RESOLVER_BY_DEFAULT = 4 + DYNAMIC_GEN_RESOLVER_OFFSET;
    public static final int LOG_ID_DYNAMIC_GEN_IS_ALREADY_KNOWN = 5 + DYNAMIC_GEN_RESOLVER_OFFSET;
    public static final int LOG_ID_DYNAMIC_GEN_SWITCHING_NOTIFICATION = 6 + DYNAMIC_GEN_RESOLVER_OFFSET;

    public final static List<LogFormat> logMessageFormats = Arrays.asList(
            // For ServiceConnector
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_CTOR, "SC: cnstr: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_CONNECT_TO_SERVICE,
                    "SC: connectToService: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_FAILED_TO_BIND_SERVICE,
                    "SC: connectToService: %s: failed to bind required service\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_DISCONNECT_FROM_SERVICE,
                    "SC: disconnectFromService: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_ON_SERVICE_CONNECTED,
                    "SC: onServiceConnected: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_ON_SERVICE_DISCONNECTED,
                    "SC: onServiceDisconnected: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_ON_NULL_BINDING,
                    "SC: onNullBinding: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_SERVICE_CONNECTOR_ON_BINDING_DIED,
                    "SC: onBindingDied: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),

            // For ESMServiceConnector
            new LogFormat(LOG_ID_ESM_SERVICE_CONNECTOR_CTOR, "ESMSC: cnstr: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_INIT_MANAGER,
                    "ESMSC: initManager: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_UNINIT_MANAGER,
                    "ESMSC: uninitManager: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_CONNECT_TO_SERVICE,
                    "ESMSC: connectToService: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_FAILED_TO_GET_SERVICE,
                    "ESMSC: connectToService: %s: failed to get ESM depended service\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_FAILED_TO_SCHEDULE_CONNECTION,
                    "ESMSC: connectToService: %s: failed to schedule connection to ESM depended service\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_DISCONNECT_FROM_SERVICE,
                    "ESMSC: disconnectFromService: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_CREATE_AND_REGISTER_BROADCAST_RECEIVER,
                    "ESMSC: createAndRegisterBroadcastReceiver: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE,
                    "ESMSC: receiver: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_INTENT,
                    "ESMSC: receiver: %s: null intent\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_BUNDLE,
                    "ESMSC: receiver: %s: null bundle\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_BROADCAST_RECEIVER_ON_RECEIVE_NULL_BINDER,
                    "ESMSC: receiver: %s: null binder\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_UNREGISTER_BROADCAST_RECEIVER,
                    "ESMSC: unregisterBroadcastReceiver: %s\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),
            new LogFormat(LOG_ID_ESM_SERVICE_ESM_IS_NOT_CONNECTED,
                    "ESMSC: connectToService: %s: ESM is not yet connected\n",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "Tag"))),

            // For VehicleConfigManager
            new LogFormat(LOG_ID_VCM_ADAPTER_INITIALIZED, "VCMA: initialized"),
            new LogFormat(LOG_ID_VCM_ADAPTER_TERMINATED, "VCMA: terminated"),
            new LogFormat(LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                    "VCMA: (%x) submitted with type %s",
                    Arrays.asList(
                            new DisplayTypeHexInt("hashcode"),
                            new DisplayTypeString(TAG_SIZE_32_CHARS, "type"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REQUEST_COMPLETED,
                    "VCMA: (%x) completed, result = %s",
                    Arrays.asList(
                            new DisplayTypeHexInt("hashcode"),
                            new DisplayTypeString(TAG_SIZE_16_CHARS, "result"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REQUEST_REPEATED,
                    "VCMA: (%x) repeated",
                    Arrays.asList(new DisplayTypeHexInt("hashcode"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REQUEST_EXECUTED,
                    "VCMA: (%x) executed, data = %s",
                    Arrays.asList(
                            new DisplayTypeHexInt("hashcode"),
                            new DisplayTypeString(TAG_SIZE_32_CHARS, "data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED,
                    "VCMA: (%x) data %x is cached",
                    Arrays.asList(
                            new DisplayTypeHexInt("hashcode"),
                            new DisplayTypeHexInt("data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REQUEST_DATA_INVALID,
                    "VCMA: (%x) data %x is invalid",
                    Arrays.asList(
                            new DisplayTypeHexInt("hashcode"),
                            new DisplayTypeHexInt("data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE,
                    "VCMA: byte %x is received in receiver but is not processed",
                    Arrays.asList(new DisplayTypeHexInt("data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_INT,
                    "VCMA: int %d is received in receiver but is not processed",
                    Arrays.asList(new DisplayTypeHexInt("data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_STRING,
                    "VCMA: string %s is received in receiver but is not processed",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_NOT_SUPPORTED,
                    "VCMA: not supported data is received in receiver but is not processed"),
            new LogFormat(LOG_ID_VCM_ADAPTER_EXCEPTION,
                    "VCMA: exception occured: %s",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_EXCEPTION_CAUSE_CHARS, "caused by"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_INTERRUPTED_EXCEPTION,
                    "VCMA: interrupted exception occured in: %s",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "method"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REPEATING_TASK_FINISHED_WITH_INVALID_RESULT,
                    "VCMA: repeating task finished with an invalid result: %s",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "result"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REPEATING_TASK_IS_NOT_SET,
                    "VCMA: repeating task is not set"),
            new LogFormat(LOG_ID_VCM_ADAPTER_TASK_SENT_TO_COMPLETABLE_RESPONSE_MORE_THAN_ONCE,
                    "VCMA: DeferredTask is allowed to be submitted to the specific CompletableResponse object only once"),
            new LogFormat(LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY,
                    "VCMA: byte array %s is received in receiver but is not processed",
                    Arrays.asList(new DisplayTypeString(TAG_SIZE_CHARS, "data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_DATA_UNPROCESSED_BYTE_ARRAY_SIZE,
                    "VCMA: byte array size receiver is not processed"),
            new LogFormat(LOG_ID_VCM_ADAPTER_INVALID_BYTE_ARRAY_SIZE,
                    "VCMA: byte array size is invalid"),
            new LogFormat(LOG_ID_VCM_ADAPTER_REQUEST_DATA_CACHED_STR,
                    "VCMA: (%x) data %s is cached",
                    Arrays.asList(
                            new DisplayTypeHexInt("hashcode"),
                            new DisplayTypeString(TAG_SIZE_CHARS, "data"))),
            new LogFormat(LOG_ID_VCM_ADAPTER_REPEAT_REQUEST_WAS_CALLED,
                    "VCMA: A repeat request was called with a timeout in ms: %d",
                    Arrays.asList(new DisplayTypeDecInt("timeout"))),

            // For DynamicGenResolver
            new LogFormat(LOG_ID_DYNAMIC_GEN_PROXI_KEYS_INVALID,
                    "DGR: processProxiKeys: canArchi or vehLine is null"),
            new LogFormat(LOG_ID_DYNAMIC_GEN_RESOLVER_SETTINGS,
                    "DGR: canArchi/vehLine/gen: %s",
                    Arrays.asList(
                            new DisplayTypeString(TAG_SIZE_32_CHARS, "canArchi/vehLine/gen"))),
            new LogFormat(LOG_ID_DYNAMIC_GEN_RESOLVER_RESULT,
                    "DGR: getGeneration: genResult: %s",
                    Arrays.asList(
                            new DisplayTypeString(TAG_SIZE_16_CHARS, "genResult"))),
            new LogFormat(LOG_ID_DYNAMIC_GEN_RESOLVER_BY_DEFAULT,
                    "DGR: Gen by default: %s",
                    Arrays.asList(
                            new DisplayTypeString(TAG_SIZE_16_CHARS, "gen"))),
            new LogFormat(LOG_ID_DYNAMIC_GEN_IS_ALREADY_KNOWN,
                    "DGR: skip: the client is already know the Gen"),
            new LogFormat(LOG_ID_DYNAMIC_GEN_SWITCHING_NOTIFICATION,
                    "DGR: sent onGenSwitch notification about Gen switching")
        );

    public static void initialize() {
        if (mInitialized.compareAndSet(false, true)) {
            MLog.initialize(FUNC_ID, logMessageFormats);
        }
    }

    public static void terminate() {
        if (mInitialized.compareAndSet(true, false)) {
            MLog.terminate(FUNC_ID);
        }
    }
}
