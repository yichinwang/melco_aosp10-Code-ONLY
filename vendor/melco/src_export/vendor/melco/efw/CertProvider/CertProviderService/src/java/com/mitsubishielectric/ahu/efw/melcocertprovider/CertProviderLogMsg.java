/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.melcocertprovider;

import java.util.HashMap;
import java.util.Map;

public final class CertProviderLogMsg {

    public static final int CERT_PROVIDER_SERVICE_FUNCTION_ID = 10051;

    public static final int ON_BIND = 1;
    public static final int ON_CREATE = 2;
    public static final int ON_START_COMMAND = 3;
    public static final int ON_DESTROY = 4;
    public static final int VPS_START_COMPLETE_NOTIFY_ERROR = 5;
    public static final int PACKAGE_NAME = 6;
    public static final int KEY_ID = 7;
    public static final int ORIGINAL_KEY_ID = 8;
    public static final int UNKNOWN_KEY_ID_ERROR = 9;
    public static final int GET_KEY_BLOB_ERROR = 10;
    public static final int ON_APP_START_ERROR = 11;
    public static final int ON_APP_STOP_ERROR = 12;
    public static final int ON_SERVICE_CONNECTED_ERROR = 13;
    public static final int ON_APP_START = 14;
    public static final int ON_APP_RESTART = 15;
    public static final int ON_APP_STOP = 16;
    public static final int ON_APP_RESUME = 17;
    public static final int EXEC_REGISTER_SERVICE = 18;
    public static final int ON_APP_RESTART_ERROR = 19;
    public static final int ON_APP_RESUME_ERROR = 20;
    public static final int ALREADY_CONNECTED = 21;

    protected static final Map<Integer, String> MESSAGES = new HashMap<>();

    private CertProviderLogMsg() {
        throw new IllegalStateException("Utility class");
    }

    static {
        MESSAGES.put(ON_BIND, "onBind()");
        MESSAGES.put(ON_CREATE, "onCreate()");
        MESSAGES.put(ON_START_COMMAND, "onStartCommand()");
        MESSAGES.put(ON_DESTROY, "onDestroy()");
        MESSAGES.put(VPS_START_COMPLETE_NOTIFY_ERROR, "Error: %s");
        MESSAGES.put(PACKAGE_NAME, "Package name: %s");
        MESSAGES.put(KEY_ID, "Key ID: %d");
        MESSAGES.put(ORIGINAL_KEY_ID, "Original key ID: %d");
        MESSAGES.put(UNKNOWN_KEY_ID_ERROR, "Unknown Key ID or package name");
        MESSAGES.put(GET_KEY_BLOB_ERROR, "Get key blob error");
        MESSAGES.put(ON_APP_START_ERROR, "onAppStart() Error: %s");
        MESSAGES.put(ON_APP_STOP_ERROR, "onAppStop() Error: %s");
        MESSAGES.put(ON_SERVICE_CONNECTED_ERROR, "onServiceConnected() Error: %s");
        MESSAGES.put(ON_APP_START, "onAppStart()");
        MESSAGES.put(ON_APP_RESTART, "onAppRestart()");
        MESSAGES.put(ON_APP_STOP, "onAppStop()");
        MESSAGES.put(ON_APP_RESUME, "onAppResume()");
        MESSAGES.put(EXEC_REGISTER_SERVICE, "registerService(), Remote exception.");
        MESSAGES.put(ON_APP_RESTART_ERROR, "onAppRestart() Error: %s");
        MESSAGES.put(ON_APP_RESUME_ERROR, "onAppResume() Error: %s");
        MESSAGES.put(ALREADY_CONNECTED, "onServiceConnected: already registered");
    }
}
