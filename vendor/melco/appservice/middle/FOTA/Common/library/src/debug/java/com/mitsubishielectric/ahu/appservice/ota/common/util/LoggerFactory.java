/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.HashSet;
import java.util.Set;

public class LoggerFactory {

    private LoggerFactory() {}

    public static int getCommonLogFunctionID() {
        return MLog.LIB_OTA_COMMON_FUNCTION_ID;
    }

    public static int getUsbOtaLogFunctionID() {
        return MLog.OTA_USB_UPDATE_FUNCTION_ID;
    }

    public static int getOtaWifiLogFunctionID() {
        return MLog.OTA_WIFI_RB_UPDATE_FUNCTION_ID;
    }

    public static Set<ILogger> makeLoggersAccordingToBuildType() {
        Set<ILogger> loggers = new HashSet<>();
        loggers.add(new LogdogLogger());
        loggers.add(new LogToFilesystem());
        loggers.add(new LogcatLogger());
        return loggers;
    }
}