/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MLog {
    public static class DisplayType {
        public enum Type {
            HEX(1),
            DEC(3),
            STRING(7),
            FLOAT(8);

            Type(int value) {
                mValue = value;
            }

            public int getValue() {
                return mValue;
            }

            private int mValue;
        }

        public DisplayType(int size, String name, Type type) {
            mSize = size;
            mName = name;
            mType = type.getValue();
        }

        private int mSize;
        private String mName;
        private int mType;
    }

    public static final class DisplayTypeDecInt extends DisplayType {
        public DisplayTypeDecInt(String paramName) {
            super(4, paramName, Type.DEC);
        }
    }

    public static final class DisplayTypeHexInt extends DisplayType {
        public DisplayTypeHexInt(String paramName) {
            super(4, paramName, Type.HEX);
        }
    }

    public static final class DisplayTypeString extends DisplayType {
        public DisplayTypeString(int size, String paramName) {
            super(size, paramName, Type.STRING);
        }
    }

    public static final class DisplayTypeFloat extends DisplayType {
        public DisplayTypeFloat(String paramName) {
            super(4, paramName, Type.FLOAT);
        }
    }

    public static final class LogFormat {
        public LogFormat(int logId, String logMessage) {
            this(logId, logMessage, null);
        }

        public LogFormat(int logId, String logMessage, List<DisplayType> logParams) {
            mLogId = logId;
            mLogMessage = logMessage;
            mLogParams = logParams;
        }

        public int getLogId() {
            return mLogId;
        }

        public String getLogMessage() {
            return mLogMessage;
        }

        public List<DisplayType> getLogParams() {
            return mLogParams;
        }

        private int mLogId;
        private String mLogMessage;
        private List<DisplayType> mLogParams;
    }

    public static final Integer CPUCOM_SERVICE_FUNCTION_ID = 1048;
    public static final Integer EXTERNALINPUTKEY_SERVICE_FUNCTION_ID = 1054;
    public static final Integer VEHICLECONFIGREADER_SERVICE_FUNCTION_ID = 1061;
    public static final Integer VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID = 1062;
    public static final Integer VEHICLECONFIG_MANAGER_FUNCTION_ID = 1165;
    public static final Integer USBCOMPLIANCE_SERVICE_FUNCTION_ID = 1111;
    public static final Integer LIB_OTA_COMMON_FUNCTION_ID = 1123;
    public static final Integer OTA_USB_UPDATE_FUNCTION_ID = 1122;
    public static final Integer OTA_WIFI_RB_UPDATE_FUNCTION_ID = 1164;
    public static final Integer EXTERNALINPUTKEY_MANAGER_FUNCTION_ID = 10130;

    private static Map<Integer, String> sMessageFormats;

    public static final void initialize(int functionID, Map<Integer, String> logMessageFormats) {
        sMessageFormats = logMessageFormats;
    }

    public static final void initialize(int functionID, List<LogFormat> logMessageFormats) {
        sMessageFormats = new HashMap<>();
        for (LogFormat logFormat : logMessageFormats) {
            sMessageFormats.put(logFormat.mLogId, logFormat.mLogMessage);
        }
    }

    public static final void terminate(int functionID) {}

    public static final void dumpToCsv(int functionID, String filePath) {}

    public static final void f(int functionID, int logID, Object... args) {
        printLog(LOGLEVEL_FATAL, functionID, logID, args);
    }

    public static final void e(int functionID, int logID, Object... args) {
        printLog(LOGLEVEL_ERROR, functionID, logID, args);
    }

    public static final void w(int functionID, int logID, Object... args) {
        printLog(LOGLEVEL_WARNING, functionID, logID, args);
    }

    public static final void i(int functionID, int logID, Object... args) {
        printLog(LOGLEVEL_INFO, functionID, logID, args);
    }

    public static final void d(int functionID, int logID, Object... args) {
        printLog(LOGLEVEL_DEBUG, functionID, logID, args);
    }

    public static final void v(int functionID, int logID, Object... args) {
        printLog(LOGLEVEL_VERBOSE, functionID, logID, args);
    }

    private static final int LOGLEVEL_FATAL = 0;
    private static final int LOGLEVEL_ERROR = 1;
    private static final int LOGLEVEL_WARNING = 2;
    private static final int LOGLEVEL_INFO = 3;
    private static final int LOGLEVEL_DEBUG = 4;
    private static final int LOGLEVEL_VERBOSE = 5;

    private static void printLog(int logLevel, int functionID, int logID, Object... args) {
        checkArgs(args);
        if (sMessageFormats != null) {
            final String message = sMessageFormats.get(logID);
            if (message != null) {
                System.out.printf(message, args);
                System.out.println();
            } else {
                System.out.println(logID);
            }
        } else {
            System.out.println(logID);
        }
    }

    private static void checkArgs(Object... args) {
        for (Object arg : args) {
            if (!(arg.getClass() == Integer.class
                    || arg.getClass() == Float.class
                    || arg.getClass() == String.class)) {
                throw new IllegalArgumentException();
            }
        }
    }
}
