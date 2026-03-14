/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcahardkeyservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaHardKeyServiceLog {

    public static final int FUNC_ID = 1150;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;

    public static final int LOG_ID_ON_REGISTER_KEY_CHANGE = 5;
    public static final int LOG_ID_ON_UNREGISTER_KEY_CHANGE = 6;
    public static final int LOG_ID_ON_REGISTER_SCROLL_KNOB_CHANGE = 7;
    public static final int LOG_ID_ON_UNREGISTER_SCROLL_KNOB_CHANGE = 8;
    public static final int LOG_ID_ESM_CONNECTED_NULL = 9;
    public static final int LOG_ID_ESM_GET_SERVICE_FAIL = 10;
    public static final int LOG_ID_SAM_ONRECEIVE = 11;
    public static final int LOG_ID_SAM_ENABLED = 12;
    public static final int LOG_ID_SAM_DISABLED = 13;
    public static final int LOG_ID_IN_REQUEST_SAM_STATUS = 14;
    public static final int LOG_ID_SAM_REQUEST_SENT = 15;
    public static final int LOG_ID_SAM_DISABLED_CHECK_PERMISSION = 16;
    public static final int LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME = 17;
    public static final int LOG_ID_INIT_MANAGER = 18;
    public static final int LOG_ID_UNINIT_MANAGER = 19;

    protected static final Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_ON_REGISTER_KEY_CHANGE, "registerKeyChange()\n");
        logMessageFormats.put(LOG_ID_ON_UNREGISTER_KEY_CHANGE, "unregisterKeyChange()\n");
        logMessageFormats.put(LOG_ID_ON_REGISTER_SCROLL_KNOB_CHANGE,
            "registerScrollKnobChange()\n");
        logMessageFormats.put(LOG_ID_ON_UNREGISTER_SCROLL_KNOB_CHANGE,
            "unregisterScrollKnobChange()\n");
        logMessageFormats.put(LOG_ID_ESM_CONNECTED_NULL, "ESM connected binder=null\n");
        logMessageFormats.put(LOG_ID_ESM_GET_SERVICE_FAIL, "ESM connected get service fail\n");
        logMessageFormats.put(LOG_ID_SAM_ONRECEIVE, "onReceive\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM is enabled\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM is disabled\n");
        logMessageFormats.put(LOG_ID_IN_REQUEST_SAM_STATUS, "requestSamStatus\n");
        logMessageFormats.put(LOG_ID_SAM_REQUEST_SENT, "sendBroadcast\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED_CHECK_PERMISSION, "enforceCallingPermission\n");
        logMessageFormats.put(LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME, "updateBinder: unknown class name %s\n");
        logMessageFormats.put(LOG_ID_INIT_MANAGER, "initManager: %s\n");
        logMessageFormats.put(LOG_ID_UNINIT_MANAGER, "uninitManager: %s\n");
    }
}
