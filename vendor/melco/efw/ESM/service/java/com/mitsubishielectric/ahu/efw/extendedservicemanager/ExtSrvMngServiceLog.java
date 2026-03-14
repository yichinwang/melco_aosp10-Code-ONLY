/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extendedservicemanager;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

/**
 * Container for all log-related data for ExtSrvMngService. Holds function ID, lod IDs and string
 * formats when tracing into Logcat (like the LogdogViewer.exe and its CSV files).
 */
public final class ExtSrvMngServiceLog {

    public static final int FUNC_ID = 2000;

    public static void initializeLogFormat() {
        MLog.initialize(FUNC_ID, logMessageFormats);
    }

    public static void terminateLogFormat() {
        MLog.terminate(FUNC_ID);
    }

    public static List<LogFormat> getLogMessageFormats() {
        return logMessageFormats;
    }

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_ADD_SERVICE_NULL_NAME = 5;
    public static final int LOG_ID_ADD_SERVICE_REJECTED = 6;
    public static final int LOG_ID_ADD_SERVICE = 7;
    public static final int LOG_ID_GET_SERVICE_NULL_NAME = 8;
    public static final int LOG_ID_GET_SERVICE_NOT_REGISTERED = 9;
    public static final int LOG_ID_GET_SERVICE = 10;
    public static final int LOG_ID_RE_REGISTER = 11;

    private static final List<LogFormat> logMessageFormats =
            asList(
                    new LogFormat(LOG_ID_ON_CREATE, "onCreate()\n"),
                    new LogFormat(LOG_ID_ON_DESTROY, "onDestroy()\n"),
                    new LogFormat(
                            LOG_ID_ON_START_COMMAND,
                            "onStartCommand(): flags: %x, intent: %d\n",
                            asList(
                                    new DisplayTypeHexInt("flags"),
                                    new DisplayTypeDecInt("intent"))),
                    new LogFormat(LOG_ID_ON_BIND, "onBind()\n"),
                    new LogFormat(
                            LOG_ID_ADD_SERVICE_NULL_NAME,
                            "addService(): A name of service is null\n"),
                    new LogFormat(
                            LOG_ID_ADD_SERVICE_REJECTED,
                            "addService(): Rejected: %s\n",
                            asList(new DisplayTypeString(1024, "service"))),
                    new LogFormat(
                            LOG_ID_ADD_SERVICE,
                            "addService(): Added: %s\n",
                            asList(new DisplayTypeString(1024, "service"))),
                    new LogFormat(
                            LOG_ID_GET_SERVICE_NULL_NAME,
                            "getService(): A name of service is null\n"),
                    new LogFormat(
                            LOG_ID_GET_SERVICE_NOT_REGISTERED,
                            "getService(): Not Registered: %s\n",
                            asList(new DisplayTypeString(1024, "service"))),
                    new LogFormat(
                            LOG_ID_GET_SERVICE,
                            "getService(): Returned: %s\n",
                            asList(new DisplayTypeString(1024, "service"))),
                    new LogFormat(
                            LOG_ID_RE_REGISTER,
                            "addService(): Re-register service: %s\n",
                            asList(new DisplayTypeString(1024, "service"))));
}
