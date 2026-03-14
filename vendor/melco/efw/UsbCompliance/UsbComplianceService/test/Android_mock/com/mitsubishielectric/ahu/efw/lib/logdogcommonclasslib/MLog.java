/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib;

import java.util.List;

public final class MLog {

    public static final Integer USBCOMPLIANCE_SERVICE_FUNCTION_ID = 1111;

    public static final void initialize(int i, List<LogFormat> map) {
    }

    public static final void e(int x, int y) {
    }

    public static final void e(int x, int y, int z) {
    }

    public static final void e(int x, int y, String s) {
    }

    public static final void w(int x, int y) {
    }

    public static final void w(int x, int y, String s) {
    }

    public static final void w(int x, int y, int z) {
    }

    public static final void i(int x, int y) {
    }

    public static final void i(int x, int y, String s) {
    }

    public static final void i(int x, int y, int z) {
    }

    public static final void i(int x, int y, int z, int q) {
    }

    public static final void i(int x, int y, int z, float f, int q) {
    }

    public static final void i(int x, int y, int z, float f) {
    }

    public static final void d(int x, int y) {
    }

    public static final void f(int x, int y) {
    }

    public static void terminate(int x) {
    }

    public static void dumpToCsv(int x, String y) {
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
}
