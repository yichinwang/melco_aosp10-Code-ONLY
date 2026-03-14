/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.simpleupdateservice;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.util.ILogger;

import static com.mitsubishielectric.ahu.appservice.ota.common.util.LoggerFactory.getCommonLogFunctionID;
import static com.mitsubishielectric.ahu.appservice.ota.common.util.LoggerFactory.makeLoggersAccordingToBuildType;

import java.util.Set;

public class SimpleUpdateOtaLog {
    private static final int FUNCTION_ID = getCommonLogFunctionID();
    private static Set<ILogger> sLoggers;

    private SimpleUpdateOtaLog() {}

    public static Set<ILogger> getAllLoggers() {
        if (sLoggers == null) {
            sLoggers = makeLoggersAccordingToBuildType();
            for (ILogger logger: sLoggers) {

                logger.initialize(FUNCTION_ID, LibOtaCommonLog.logMessageFormats);

            }
        }
        return sLoggers;
    }

    public static void terminate() {
        for (ILogger logger: getAllLoggers()) {
            logger.terminate(FUNCTION_ID);
        }
    }

    public static void e(int logID, Object... args) {
        for (ILogger logger: getAllLoggers()) {
            logger.e(FUNCTION_ID, logID, args);
        }
    }

    public static void w(int logID, Object... args) {
        for (ILogger logger: getAllLoggers()) {
            logger.w(FUNCTION_ID, logID, args);
        }
    }

    public static void i(int logID, Object... args) {
        for (ILogger logger: getAllLoggers()) {
            logger.i(FUNCTION_ID, logID, args);
        }
    }

    public static void d(int logID, Object... args) {
        for (ILogger logger: getAllLoggers()) {
            logger.d(FUNCTION_ID, logID, args);
        }
    }

    public static void v(int logID, Object... args) {
        for (ILogger logger: getAllLoggers()) {
            logger.v(FUNCTION_ID, logID, args);
        }
    }
}
