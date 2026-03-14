/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.testservice.log;

import static com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;
import static java.util.Arrays.asList;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;

public final class TestServiceLog {
    public static final int EPMS_FUNCTION_ID = 2000020;

    private static final int STR_MAX = 128;
    private static final List<LogFormat> logMessageFormats =
            asList(
                    new LogFormat(
                            LogID.EPMTESTAPP_LOGS,
                            "EPMTESTAPP:%s",
                            asList(new MLog.DisplayTypeString(STR_MAX, "message"))));

    public static void initialize() {
        MLog.initialize(EPMS_FUNCTION_ID, logMessageFormats);
    }

    public static void terminate() {
        MLog.terminate(EPMS_FUNCTION_ID);
    }

    public static void logException(int logId, Throwable e) {
        MLog.w(EPMS_FUNCTION_ID, logId, e.getMessage() != null ? e.getMessage() : e.toString());
    }

    public static final class LogID {
        public static final int EPMTESTAPP_LOGS = Integer.MAX_VALUE - 1;
    }
}
