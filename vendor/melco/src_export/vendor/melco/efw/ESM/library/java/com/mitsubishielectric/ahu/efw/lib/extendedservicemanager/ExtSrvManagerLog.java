/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

/**
 * Container for all log-related data for ExtSrvManager. Holds function ID, lod IDs and string
 * formats when tracing into Logcat (like the LogdogViewer.exe and its CSV files).
 */
public final class ExtSrvManagerLog {

    public static final int FUNC_ID = 2001;

    public static void initializeLogFormat() {
        MLog.initialize(FUNC_ID, logMessageFormats);
    }

    public static List<LogFormat> getLogMessageFormats() {
        return logMessageFormats;
    }

    public static final int LOG_ID_ADD_SERVICE_OK = 1;
    public static final int LOG_ID_ADD_SERVICE_NULL_NAME = 2;
    public static final int LOG_ID_ADD_SERVICE_REJECTED = 3;
    public static final int LOG_ID_ADD_SERVICE_REMOTE_EXCEPTION = 4;
    public static final int LOG_ID_GET_SERVICE_OK = 5;
    public static final int LOG_ID_GET_SERVICE_NULL_NAME = 6;
    public static final int LOG_ID_GET_SERVICE_REMOTE_EXCEPTION = 7;

    private static final List<LogFormat> logMessageFormats =
            asList(
                    new LogFormat(
                            LOG_ID_ADD_SERVICE_OK,
                            "addService(): %s\n",
                            asList(new DisplayTypeString(1024, "service"))),
                    new LogFormat(
                            LOG_ID_ADD_SERVICE_NULL_NAME, "addService(): Null name is given\n"),
                    new LogFormat(
                            LOG_ID_ADD_SERVICE_REJECTED,
                            "addService(): Rejected: %s\n",
                            asList(new DisplayTypeString(1024, "service"))),
                    new LogFormat(
                            LOG_ID_ADD_SERVICE_REMOTE_EXCEPTION, "addService(): RemoteException\n"),
                    new LogFormat(
                            LOG_ID_GET_SERVICE_OK,
                            "getService(): %s\n",
                            asList(new DisplayTypeString(1024, "service"))),
                    new LogFormat(
                            LOG_ID_GET_SERVICE_NULL_NAME, "getService(): Null name is given\n"),
                    new LogFormat(
                            LOG_ID_GET_SERVICE_REMOTE_EXCEPTION,
                            "getService(): RemoteException\n"));
}
