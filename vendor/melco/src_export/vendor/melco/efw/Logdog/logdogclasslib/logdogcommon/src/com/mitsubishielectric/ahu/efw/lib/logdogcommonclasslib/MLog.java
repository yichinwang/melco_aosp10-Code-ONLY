/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib;

import java.util.List;
import java.util.Map;

public final class MLog {
    static {
        System.loadLibrary("logdogcommonjni");
    }

    public static class DisplayType {
        public enum Type {
            HEX(1), DEC(3), STRING(7), FLOAT(8);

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

    public static final void initialize(int functionID, Map<Integer, String> logMessageFormats) {
        nativeInitialize(functionID);
        for (Map.Entry<Integer, String> entry : logMessageFormats.entrySet()) {
            nativeAddLogMessageFormat(functionID, entry.getKey(), entry.getValue());
        }
    }

    public static final void initialize(int functionID, List<LogFormat> logMessageFormats) {
        nativeInitialize(functionID);
        for (LogFormat logFormat : logMessageFormats) {
            DisplayType[] params = null;
            if (logFormat.getLogParams() != null) {
                params = logFormat.getLogParams().toArray(new DisplayType[0]);
            }
            nativeAddLogMessageFormat(functionID, logFormat.getLogId(), logFormat.getLogMessage(), params);
        }
    }

    public static final void terminate(int functionID) {
        nativeTerminate(functionID);
    }

    public static final void dumpToCsv(int functionID, String filePath) {
        nativeDumpToCsv(functionID, filePath);
    }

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

    private final static int LOGLEVEL_FATAL = 0;
    private final static int LOGLEVEL_ERROR = 1;
    private final static int LOGLEVEL_WARNING = 2;
    private final static int LOGLEVEL_INFO = 3;
    private final static int LOGLEVEL_DEBUG = 4;
    private final static int LOGLEVEL_VERBOSE = 5;

    private static void printLog(int logLevel, int functionID, int logID, Object... args) {
        checkArgs(args);
        long p = nativeMessageStart(functionID, logID);
        putArgs(p, args);
        nativeMessageEnd(p, logLevel);
    }

    private static void checkArgs(Object... args) {
        for (Object arg : args) {
            if (!(arg.getClass() == Integer.class ||
                  arg.getClass() == Float.class ||
                  arg.getClass() == String.class)) {
                throw new IllegalArgumentException();
            }
        }
    }

    private static void putArgs(long nativeMessage, Object... args) {
        for (Object arg : args) {
            if (arg.getClass() == Integer.class) {
                nativeMessageIntArg(nativeMessage, (int)arg);
            } else if (arg.getClass() == Float.class) {
                nativeMessageFloatArg(nativeMessage, (float)arg);
            } else if (arg.getClass() == String.class) {
                nativeMessageStringArg(nativeMessage, (String)arg);
            } else {
                // Should not happen, just skip this arg
            }
        }
    }

    private static native void nativeInitialize(int functionID);
    private static native void nativeTerminate(int functionID);
    private static native void nativeDumpToCsv(int functionID, String filePath);
    private static native void nativeAddLogMessageFormat(int functionID, int logID, String logMessageFormat);
    private static native void nativeAddLogMessageFormat(int functionID, int logID, String logMessageFormat, DisplayType[] logParams);
    private static native long nativeMessageStart(int functionID, int logID);
    private static native void nativeMessageEnd(long p, int logLevel);
    private static native void nativeMessageIntArg(long p, int value);
    private static native void nativeMessageFloatArg(long p, float value);
    private static native void nativeMessageStringArg(long p, String value);
}
