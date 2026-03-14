/* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.sam;

import java.util.HashMap;
import java.util.Map;

public final class SamLogMsg {

    public static final int SAM_SERVICE_FUNCTION_ID = 10100;

    public static final int ON_BIND = 1;
    public static final int ON_CREATE = 2;
    public static final int ON_START_COMMAND = 3;
    public static final int ON_DESTROY = 4;
    public static final int ON_APP_START_ERROR = 5;
    public static final int ON_APP_STOP_ERROR = 6;
    public static final int ON_APP_START = 7;
    public static final int ON_APP_RESTART = 8;
    public static final int ON_APP_STOP = 9;
    public static final int ON_APP_RESUME = 10;
    public static final int EXEC_REGISTER_SERVICE = 11;
    public static final int ON_APP_RESTART_ERROR = 12;
    public static final int ON_APP_RESUME_ERROR = 13;
    public static final int ALREADY_CONNECTED = 14;
    public static final int START = 15;
    public static final int STOP = 16;
    public static final int ON_NOTIFY_REMOTE_EXCEPTION = 17;
    public static final int NOT_AVAILABLE_PACKAGE_NAME = 18;
    public static final int PACKAGE_NAME_TO_MAP = 19;
    public static final int STOP_NOTIFICATION_FOR_CLIENT = 20;
    public static final int RECEIVER_IS_NULL = 21;
    public static final int SEC_NOTIFICATION_RECEIVER_NULL = 22;

    protected static final Map<Integer, String> MESSAGES = new HashMap<>();

    private SamLogMsg() {
        throw new IllegalStateException("Utility class");
    }

    static {
        MESSAGES.put(ON_BIND, "onBind()");
        MESSAGES.put(ON_CREATE, "onCreate()");
        MESSAGES.put(ON_START_COMMAND, "onStartCommand()");
        MESSAGES.put(ON_DESTROY, "onDestroy()");
        MESSAGES.put(ON_APP_START_ERROR, "onAppStart() Error: %s");
        MESSAGES.put(ON_APP_STOP_ERROR, "onAppStop() Error: %s");
        MESSAGES.put(ON_APP_START, "onAppStart()");
        MESSAGES.put(ON_APP_RESTART, "onAppRestart()");
        MESSAGES.put(ON_APP_STOP, "onAppStop()");
        MESSAGES.put(ON_APP_RESUME, "onAppResume()");
        MESSAGES.put(EXEC_REGISTER_SERVICE, "registerService(), Remote exception: %s");
        MESSAGES.put(ON_APP_RESTART_ERROR, "onAppRestart() Error: %s");
        MESSAGES.put(ON_APP_RESUME_ERROR, "onAppResume() Error: %s");
        MESSAGES.put(ALREADY_CONNECTED, "onServiceConnected: already registered");
        MESSAGES.put(START, "start()");
        MESSAGES.put(STOP, "stop()");
        MESSAGES.put(ON_NOTIFY_REMOTE_EXCEPTION, "onNotify(), Remote exception: %s");
        MESSAGES.put(NOT_AVAILABLE_PACKAGE_NAME, "startImpl(), Not available package name");
        MESSAGES.put(PACKAGE_NAME_TO_MAP, "Put %s to map");
        MESSAGES.put(STOP_NOTIFICATION_FOR_CLIENT, "Stop notification for client: %s");
        MESSAGES.put(RECEIVER_IS_NULL, "No receiver in map");
        MESSAGES.put(SEC_NOTIFICATION_RECEIVER_NULL, "Security notification reveiver is null");
    }
}
