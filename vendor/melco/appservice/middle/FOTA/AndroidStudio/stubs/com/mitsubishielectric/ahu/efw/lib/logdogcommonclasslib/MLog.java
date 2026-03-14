package com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib;

import java.util.List;
import java.util.Map;

public final class MLog {
    public static final Integer CPUCOM_SERVICE_FUNCTION_ID = 0;
    public static final Integer EXTERNALINPUTKEY_SERVICE_FUNCTION_ID = 0;
    public static final Integer VEHICLECONFIGREADER_SERVICE_FUNCTION_ID = 0;
    public static final Integer VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID = 0;
    public static final Integer VEHICLECONFIG_MANAGER_FUNCTION_ID = 0;
    public static final Integer USBCOMPLIANCE_SERVICE_FUNCTION_ID = 0;
    public static final Integer LIB_OTA_COMMON_FUNCTION_ID = 0;
    public static final Integer OTA_USB_UPDATE_FUNCTION_ID = 0;
    public static final Integer OTA_WIFI_RB_UPDATE_FUNCTION_ID = 0;
    public static final Integer EXTERNALINPUTKEY_MANAGER_FUNCTION_ID = 0;
    private static final int LOGLEVEL_FATAL = 0;
    private static final int LOGLEVEL_ERROR = 1;
    private static final int LOGLEVEL_WARNING = 2;
    private static final int LOGLEVEL_INFO = 3;
    private static final int LOGLEVEL_DEBUG = 4;
    private static final int LOGLEVEL_VERBOSE = 5;

    public MLog() {
    }

    public static final void initialize(int functionID, Map<Integer, String> logMessageFormats) {
    }

    public static final void initialize(int functionID, List<MLog.LogFormat> logMessageFormats) {

    }

    public static final void terminate(int functionID) {
        // Stub method
    }

    public static final void dumpToCsv(int functionID, String filePath) {
        // Stub method
    }

    public static final void f(int functionID, int logID, Object... args) {
        // Stub method
    }

    public static final void e(int functionID, int logID, Object... args) {
        // Stub method
    }

    public static final void w(int functionID, int logID, Object... args) {
        // Stub method
    }

    public static final void i(int functionID, int logID, Object... args) {
        // Stub method
    }

    public static final void d(int functionID, int logID, Object... args) {
        // Stub method
    }

    public static final void v(int functionID, int logID, Object... args) {
        // Stub method

    }

    public static final class LogFormat {
        private int mLogId;
        private String mLogMessage;
        private List<MLog.DisplayType> mLogParams;

        public LogFormat(int logId, String logMessage) {
            this(logId, logMessage, (List)null);
        }

        public LogFormat(int logId, String logMessage, List<MLog.DisplayType> logParams) {
            this.mLogId = logId;
            this.mLogMessage = logMessage;
            this.mLogParams = logParams;
        }

        public int getLogId() {
            return this.mLogId;
        }

        public String getLogMessage() {
            return this.mLogMessage;
        }

        public List<MLog.DisplayType> getLogParams() {
            return this.mLogParams;
        }
    }

    public static final class DisplayTypeFloat extends MLog.DisplayType {
        public DisplayTypeFloat(String paramName) {
            super(4, paramName, MLog.DisplayType.Type.FLOAT);
        }
    }

    public static final class DisplayTypeString extends MLog.DisplayType {
        public DisplayTypeString(int size, String paramName) {
            super(size, paramName, MLog.DisplayType.Type.STRING);
        }
    }

    public static final class DisplayTypeHexInt extends MLog.DisplayType {
        public DisplayTypeHexInt(String paramName) {
            super(4, paramName, MLog.DisplayType.Type.HEX);
        }
    }

    public static final class DisplayTypeDecInt extends MLog.DisplayType {
        public DisplayTypeDecInt(String paramName) {
            super(4, paramName, MLog.DisplayType.Type.DEC);
        }
    }

    public static class DisplayType {
        private int mSize;
        private String mName;
        private int mType;

        public DisplayType(int size, String name, MLog.DisplayType.Type type) {
            this.mSize = size;
            this.mName = name;
            this.mType = type.getValue();
        }

        public static enum Type {
            HEX(1),
            DEC(3),
            STRING(7),
            FLOAT(8);

            private int mValue;

            private Type(int value) {
                this.mValue = value;
            }

            public int getValue() {
                return this.mValue;
            }
        }
    }
}