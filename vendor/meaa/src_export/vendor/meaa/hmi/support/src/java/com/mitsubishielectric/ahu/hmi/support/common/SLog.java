/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.support.common;

import android.os.Build;
import android.util.Log;

import com.mitsubishielectric.ahu.hmi.common.utils.Logger.FunctionId;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public final class SLog {
    private static final String USER_DEBUG = "userdebug";
    private static com.mitsubishielectric.ahu.hmi.common.utils.Logger sLogger;

    private SLog() {
    }

    public static void initLogdog(@FunctionId int functionalId) {
        sLogger = new com.mitsubishielectric.ahu.hmi.common.utils.Logger(functionalId);
    }

    public static void v(String tag, String msg) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.v(tag, msg);
        }
        logDog(LogdogConstants.LOG_LEVEL_VERBOSE, tag, msg);
    }

    public static void v(String tag, String msg, Throwable tr) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.v(tag, msg, tr);
        }
        logDog(LogdogConstants.LOG_LEVEL_VERBOSE, tag, msg, tr);
    }

    public static void d(String tag, String msg) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.d(tag, msg);
        }
        logDog(LogdogConstants.LOG_LEVEL_DEBUG, tag, msg);
    }

    public static void d(String tag, String msg, Throwable tr) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.d(tag, msg, tr);
        }
        logDog(LogdogConstants.LOG_LEVEL_DEBUG, tag, msg, tr);
    }

    public static void i(String tag, String msg) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.i(tag, msg);
        }
        logDog(LogdogConstants.LOG_LEVEL_INFO, tag, msg);
    }

    public static void i(String tag, String msg, Throwable tr) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.i(tag, msg, tr);
        }
        logDog(LogdogConstants.LOG_LEVEL_INFO, tag, msg, tr);
    }

    public static void w(String tag, String msg) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.w(tag, msg);
        }
        logDog(LogdogConstants.LOG_LEVEL_WARN, tag, msg);
    }

    public static void w(String tag, String msg, Throwable tr) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.w(tag, msg, tr);
        }
        logDog(LogdogConstants.LOG_LEVEL_WARN, tag, msg, tr);
    }

    public static void w(String tag, Throwable tr) {
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.w(tag, tr);
        }
        logDog(tag, tr);
    }

    public static void e(String tag, String msg) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.e(tag, msg);
        }
        logDog(LogdogConstants.LOG_LEVEL_ERROR, tag, msg);
    }

    public static void e(String tag, String msg, Throwable tr) {
        msg = nullToEmpty(msg);
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.e(tag, msg, tr);
        }
        logDog(LogdogConstants.LOG_LEVEL_ERROR, tag, msg);
    }

    public static void wtf(String tag, String msg) {
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.wtf(tag, nullToEmpty(msg));
        }
    }

    public static void wtf(String tag, Throwable tr) {
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.wtf(tag, tr);
        }
    }

    public static void wtf(String tag, String msg, Throwable tr) {
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.wtf(tag, nullToEmpty(msg), tr);
        }
    }

    public static int println(int priority, String tag, String msg) {
        return Log.println(priority, tag, nullToEmpty(msg));
    }

    public static String getStackTraceString(Throwable tr) {
        return Log.getStackTraceString(tr);
    }

    private static void logDog(int logDogLogLevel, String tag, String msg) {
        if (sLogger != null) {
            sLogger.sendLog(tag, nullToEmpty(msg), logDogLogLevel);
        }
    }

    private static void logDog(String tag, Throwable tr) {
        logDog(LogdogConstants.LOG_LEVEL_WARN, tag, SLog.getStackTraceString(tr));
    }

    private static void logDog(int logDogLogLevel, String tag, String msg, Throwable tr) {
        logDog(logDogLogLevel, tag, nullToEmpty(msg) + '\n' + SLog.getStackTraceString(tr));
    }

    private static String nullToEmpty(String msg) {
        return msg != null ? msg : "msg null";
    }
}
