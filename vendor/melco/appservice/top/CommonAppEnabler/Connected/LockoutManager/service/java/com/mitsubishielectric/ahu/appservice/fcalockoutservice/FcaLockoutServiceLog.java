/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcalockoutservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaLockoutServiceLog {

    public static final int FUNC_ID = 1169;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_ON_GET_LOCKOUT_STATE = 5;
    public static final int LOG_ID_ON_REGISTER_LOCKOUT_LISTENER = 6;
    public static final int LOG_ID_ON_UNREGISTER_LOCKOUT_LISTENER = 7;
    public static final int LOG_ID_ESM_CONNECTED_NULL = 8;
    public static final int LOG_ID_ESM_GET_SERVICE_FAIL = 9;
    public static final int LOG_ID_ON_LOCKOUT_STATE_CHANGED = 10;
    public static final int LOG_ID_ON_REMOTE_EXCEPTION = 11;
    public static final int LOG_ID_SAM_ONRECEIVE = 12;
    public static final int LOG_ID_SAM_ENABLED = 13;
    public static final int LOG_ID_SAM_DISABLED = 14;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 15;
    public static final int LOG_ID_SAM_REQUEST_SENT = 16;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 17;

    public static final int LOG_ID_INIT_MANAGER = 18;
    public static final int LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME = 19;
    public static final int LOG_ID_UNINIT_MANAGER = 20;
    public static final int LOG_ID_DB_CONTROL_IS_NOT_INITIALIZED = 21;

    final static Map<Integer, String> logMessageFormats;

    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_ON_GET_LOCKOUT_STATE, "onGetLockoutState()\n");
        logMessageFormats.put(LOG_ID_ON_REGISTER_LOCKOUT_LISTENER, "onRegisterLockoutListener()\n");
        logMessageFormats.put(LOG_ID_ON_UNREGISTER_LOCKOUT_LISTENER, "onUnregisterLockoutListener()\n");
        logMessageFormats.put(LOG_ID_ESM_CONNECTED_NULL, "onESMConnectedNull()\n");
        logMessageFormats.put(LOG_ID_ESM_GET_SERVICE_FAIL, "onESMGetServiceFail()\n");
        logMessageFormats.put(LOG_ID_ON_LOCKOUT_STATE_CHANGED, "onLockoutStateChanged()\n");
        logMessageFormats.put(LOG_ID_ON_REMOTE_EXCEPTION, "onLockoutRemoteException()\n");
        logMessageFormats.put(LOG_ID_SAM_ONRECEIVE, "onReceive\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM is enabled\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM is disabled\n");
        logMessageFormats.put(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus\n");
        logMessageFormats.put(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission\n");
        logMessageFormats.put(LOG_ID_INIT_MANAGER,
                "initManager: %s\n");
        logMessageFormats.put(LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                "updateBinder: unknown class name %s\n");
        logMessageFormats.put(LOG_ID_UNINIT_MANAGER,
                "uninitManager: %s\n");
        logMessageFormats.put(LOG_ID_DB_CONTROL_IS_NOT_INITIALIZED,
                "getLockoutState: driver distraction Control is not initialized\n");
    }
}
