/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.MESSAGE_NOT_FOUND;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.getLogdogMessageById;

import android.util.Log;

public final class DebugLogger {

    private DebugLogger() {}

    public static void d(String tag, String msg) {
        Log.d(tag, msg);
    }

    public static void i(String tag, String msg) {
        Log.i(tag, msg);
    }

    public static void i(int logId, String tag, String msg) {
        i(tag, formatLogMessage(logId, msg));
    }

    public static void e(int logId, String tag, Throwable e) {
        String logMessage =
                formatLogMessage(logId, e.getMessage() != null ? e.getMessage() : e.toString());
        Log.e(tag, logMessage);
    }

    private static String formatLogMessage(int logId, String param) {
        String logMessage = getLogdogMessageById(logId);
        if (!logMessage.contains(MESSAGE_NOT_FOUND)) {
            logMessage = String.format(logMessage, param);
        }
        return logMessage;
    }
}
