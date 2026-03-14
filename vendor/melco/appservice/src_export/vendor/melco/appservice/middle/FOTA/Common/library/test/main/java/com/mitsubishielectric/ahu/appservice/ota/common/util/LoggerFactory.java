/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import static org.mockito.Mockito.mock;

/*
 * This is a STUB implementation, needed for unit tests
 */
public class LoggerFactory {

    private LoggerFactory() {
    }

    public static int getCommonLogFunctionID() {
        return 0;
    }

    public static int getUsbOtaLogFunctionID() {
        return 0;
    }

    public static int getOtaWifiLogFunctionID() {
        return 0;
    }

    public static ILogger makeLoggerAccordingToBuildType() {
        return mock(ILogger.class);
    }
}
