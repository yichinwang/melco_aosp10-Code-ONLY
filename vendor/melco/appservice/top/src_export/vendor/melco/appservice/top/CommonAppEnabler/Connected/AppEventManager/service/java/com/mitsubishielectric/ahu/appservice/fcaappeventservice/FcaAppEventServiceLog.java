/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

public final class FcaAppEventServiceLog {

    public static final int FUNC_ID = 2000034;

    private static final int TAG_SIZE_STRING_64 = 64;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_NULL_INTENT_ACTION = 5;
    public static final int LOG_ID_UNKNOWN_INTENT_ACTION = 6;
    public static final int LOG_ID_INIT_MANAGER = 7;
    public static final int LOG_ID_UNINIT_MANAGER = 8;

    public final static List<LogFormat> logMessageFormats = Arrays.asList(
        new LogFormat(LOG_ID_ON_CREATE, "onCreate()"),
        new LogFormat(LOG_ID_ON_DESTROY, "onDestroy()"),
        new LogFormat(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x",
                Arrays.asList(new DisplayTypeHexInt("flags"))),
        new LogFormat(LOG_ID_ON_BIND, "onBind()"),
        new LogFormat(LOG_ID_NULL_INTENT_ACTION, "Received intent does not contain an action extra"),
        new LogFormat(LOG_ID_UNKNOWN_INTENT_ACTION, "Received intent contains an unknown action extra %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_64, "action"))),
        new LogFormat(LOG_ID_INIT_MANAGER, "initManager: className: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_64, "className"))),
        new LogFormat(LOG_ID_UNINIT_MANAGER, "uninitManager: className: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_STRING_64, "className")))
    );
}
