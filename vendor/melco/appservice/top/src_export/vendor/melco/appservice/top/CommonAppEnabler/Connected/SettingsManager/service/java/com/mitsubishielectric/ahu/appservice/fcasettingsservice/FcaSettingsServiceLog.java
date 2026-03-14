/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasettingsservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaSettingsServiceLog {

    public static final int FUNC_ID = 1188;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_ON_REMOTE_EXCEPTION = 5;
    public static final int LOG_ID_GET_DRIVE_MODE = 10;
    public static final int LOG_ID_REG_CALLBACK = 11;
    public static final int LOG_ID_UNREG_CALLBACK = 12;

    final static Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_ON_REMOTE_EXCEPTION, "RemoteException occurred()\n");
        logMessageFormats.put(LOG_ID_GET_DRIVE_MODE, "getDriveModeTransitionPopups\n");
        logMessageFormats.put(LOG_ID_REG_CALLBACK, "registerSettingsManagerCallback\n");
        logMessageFormats.put(LOG_ID_UNREG_CALLBACK, "unregisterSettingsManagerCallback\n");
    }
}
