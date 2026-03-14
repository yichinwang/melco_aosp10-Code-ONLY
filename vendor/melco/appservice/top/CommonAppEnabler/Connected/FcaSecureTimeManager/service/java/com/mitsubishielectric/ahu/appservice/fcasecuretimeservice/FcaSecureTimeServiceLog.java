/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecuretimeservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaSecureTimeServiceLog {

    public static final int FUNC_ID = 1137;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_GET_TIME_MILLI = 5;
    public static final int LOG_ID_ESM_CONNECTED = 6;
    public static final int LOG_ID_CPU_COMM_BINDER_IS_NULL = 7;
    public static final int LOG_ID_DATA_NOT_VALID = 8;
    public static final int LOG_ID_THREAD_INTERRUPTED = 9;
    public static final int LOG_ID_TIMER_EXPIRED = 10;
    public static final int LOG_ID_TIMER_FINISHED_BEFORE_EXPIRED = 11;
    public static final int LOG_ID_SAM_ONRECEIVE = 12;
    public static final int LOG_ID_SAM_ENABLED = 13;
    public static final int LOG_ID_SAM_DISABLED = 14;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 15;
    public static final int LOG_ID_SAM_REQUEST_SENT = 16;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 17;

    protected static final Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_GET_TIME_MILLI, "getTimeMilli(): %d.%d\n");
        logMessageFormats.put(LOG_ID_ESM_CONNECTED, "ESM connected\n");
        logMessageFormats.put(LOG_ID_CPU_COMM_BINDER_IS_NULL, "CpuComManager binder is null\n");
        logMessageFormats.put(LOG_ID_DATA_NOT_VALID, "Data from V-CPU is not correct\n");
        logMessageFormats.put(LOG_ID_THREAD_INTERRUPTED, "Thread is interrupted\n");
        logMessageFormats.put(LOG_ID_TIMER_EXPIRED, "Timer is expired\n");
        logMessageFormats.put(LOG_ID_TIMER_FINISHED_BEFORE_EXPIRED, "Timer is finished before expired\n");
        logMessageFormats.put(LOG_ID_SAM_ONRECEIVE, "onReceive\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM is enabled\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM is disabled\n");
        logMessageFormats.put(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus\n");
        logMessageFormats.put(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission\n");
    }
}
