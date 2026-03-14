/*
 * @file       TraceLog.java
 * @brief      Stub Class for handling TraceLog test cases
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Arun P R
 */

package com.mitsubishielectric.ahu.lib.utilities.logutils;

import android.util.Log;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * @brief Class used for Log the class and method name with message.
 */
public final class TraceLog {

    /**
     * Constant String value to store tag name for INFO
     */
    private static final String TAG_INFO = "AppInfo";

    /**
     * Constant String value to store tag name for ERROR
     */
    private static final String TAG_ERROR = "AppError";

    /**
     * Constant String value to store tag name for ASSERT
     */
    private static final String TAG_ASSERT = "AppAssert ";

    /**
     * Constant String value to store system property
     */
    private static final String CLASS_SYSTEM_PROPERTY = "android.os.SystemProperties";

    /**
     * Constant String value to store name of the method
     */
    private static final String GET = "get";

    /**
     * Constant String value to store system property package name
     */
    private static final String PROPERTY_PACKAGE = "persist.r1l.enable.quest.logs";

    /**
     * Constant integer value to store default of log
     */
    private static final int LOG_LEVEL_INVALID = 99;

    /**
     * Constant integer value to store log level of mandatory logs such as WARNING,ERROR and
     * EXCEPTION
     */
    private static final int LOG_LEVEL_WEE = 1;

    /**
     * String value to store persistent property
     */
    private static int sLogPropertyValue = LOG_LEVEL_INVALID;

    private static boolean sIsProduction = false;

    private TraceLog() {
        // default constructor
    }

    /**
     * @brief Function to log the message
     * @param message To display the message content in log
     */
    public static void log(String message) {
        if (isUnitTest()) {
            return;
        }
        int minLevel = getPropertyValue();
        if (minLevel != LOG_LEVEL_WEE) {
            final StackTraceElement e = Thread.currentThread().getStackTrace()[3];
            final String s = e.getClassName();
            log(Log.INFO, TAG_INFO, s.substring(s.lastIndexOf('.') + 1,
                    s.length()) + " " + e.getMethodName()
                    + " " + message);
        }
    }

    /**
     * @brief Function to log the message with tag
     * @param tag To display the tag value of the message
     * @param message To display the message content in log
     */
    public static void log(String tag, String message) {
        if (isUnitTest()) {
            return;
        }
        int minLevel = getPropertyValue();
        if (minLevel != LOG_LEVEL_WEE) {
            final StackTraceElement e = Thread.currentThread().getStackTrace()[3];
            final String s = e.getClassName();
            log(Log.INFO, tag, s.substring(s.lastIndexOf('.') + 1,
                    s.length()) + " " + e.getMethodName()
                    + " " + message);
        }
    }

    /**
     * @brief Function to log the messages based on log type
     * @param logLevel To differentiate log type. ex: verbose,debug,error,info
     * @param tag To display the tag value of the message
     * @param message To display the message content in log
     */
    public static void log(int logLevel, String tag, String message) {
        if (isUnitTest()) {
            return;
        }
        int minLevel = getPropertyValue();
        switch (logLevel) {
            case Log.VERBOSE:
                if (Log.isLoggable(tag, Log.VERBOSE) && minLevel != LOG_LEVEL_WEE) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.v(tag, s.substring(s.lastIndexOf('.') + 1, s.length())
                            + " " + e.getMethodName() + " " + message);
                }
                break;
            case Log.DEBUG:
                if (Log.isLoggable(tag, Log.DEBUG) && minLevel != LOG_LEVEL_WEE) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.d(tag, s.substring(s.lastIndexOf('.') + 1,
                            s.length()) + " " + e.getMethodName() + " " + message);
                }
                break;
            case Log.ERROR:
                if (Log.isLoggable(tag, Log.ERROR)) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.e(tag, s.substring(s.lastIndexOf('.') + 1,
                            s.length()) + " " + e.getMethodName() + " " + message);
                }
                break;
            case Log.INFO:
                if (Log.isLoggable(tag, Log.INFO) && minLevel != LOG_LEVEL_WEE) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.i(tag, s.substring(s.lastIndexOf('.') + 1,
                            s.length()) + " " + e.getMethodName() + " " + message);
                }
                break;
            case Log.ASSERT:
                if (Log.isLoggable(tag, Log.ASSERT)) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.wtf(tag, s.substring(s.lastIndexOf('.') + 1,
                            s.length()) + " " + e.getMethodName() + " " + message);
                }
                break;
            default:
                if (Log.isLoggable(tag, Log.WARN)) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.w(tag, s.substring(s.lastIndexOf('.') + 1,
                            s.length()) + " " + e.getMethodName() + " " + message);
                }
                break;
        }
    }

    /**
     * @brief Function to log the messages based on log restriction state/condition
     *        This method will function same as log() method for all log levels except ERROR and WARN
     *        This will output ERROR and WARN logs to logcat only if quest log is enabled.
     * @param logLevel To differentiate log type. ex: verbose,debug,error,info
     * @param tag To display the tag value of the message
     * @param message To display the message content in log
     */
    public static void qLog(int logLevel, String tag, String message) {
        if (isUnitTest()) {
            return;
        }
        int minLevel = getPropertyValue();
        switch (logLevel) {
            case Log.ERROR:
                //Do not
                if (Log.isLoggable(tag, Log.ERROR) && minLevel != LOG_LEVEL_WEE) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.e(tag, s.substring(s.lastIndexOf('.') + 1,
                            s.length()) + " " + e.getMethodName() + " " + message);
                }
                break;
            case Log.WARN:
                if (Log.isLoggable(tag, Log.WARN) && minLevel != LOG_LEVEL_WEE) {
                    final StackTraceElement e = getStackTraceElement();
                    final String s = e.getClassName();
                    Log.w(tag, s.substring(s.lastIndexOf('.') + 1,
                            s.length()) + " " + e.getMethodName() + " " + message);
                }
                break;
            default:
                log(logLevel, tag, message);
                break;
        }
    }

    private static StackTraceElement getStackTraceElement() {
        return Thread.currentThread().getStackTrace()[3];
    }

    /**
     * @brief Function will display entry message once user enter into particular module
     */
    public static void entryLog() {
        if (isUnitTest()) {
            return;
        }
        int minLevel = getPropertyValue();
        if (minLevel <= Log.VERBOSE && minLevel != LOG_LEVEL_WEE) {
            final StackTraceElement e = Thread.currentThread().getStackTrace()[3];
            final String s = e.getClassName();
            Log.v(TAG_INFO, s.substring(s.lastIndexOf('.') + 1,
                    s.length()) + " " + e.getMethodName() + " Entry");
        }
    }

    /**
     * @brief Function will display exist message once user exit from particular module
     */
    public static void exitLog() {
        if (isUnitTest()) {
            return;
        }
        int minLevel = getPropertyValue();
        if (minLevel <= Log.VERBOSE && minLevel != LOG_LEVEL_WEE) {
            final StackTraceElement e = Thread.currentThread().getStackTrace()[3];
            final String s = e.getClassName();
            Log.v(TAG_INFO, s.substring(s.lastIndexOf('.') + 1,
                    s.length()) + " " + e.getMethodName() + " Exit");
        }
    }

    /**
     * @brief Function will log the exception with message
     * @param message To display message along with exception
     * @param exception To display exception message
     */
    public static void exceptionLog(String message, Throwable exception) {
        if (isUnitTest()) {
            return;
        }
        final StackTraceElement e = Thread.currentThread().getStackTrace()[3];
        final String s = e.getClassName();
        Log.wtf(TAG_ASSERT, s.substring(s.lastIndexOf('.') + 1,
                s.length()) + "." + e.getMethodName()
                + " " + message, exception);
    }


    /**
     * @brief Function to get the system property value
     * @return int: System property value
     */
    public static int getPropertyValue() {
        if (sLogPropertyValue == LOG_LEVEL_INVALID) {
            try {
                Class property = Class.forName(CLASS_SYSTEM_PROPERTY);
                Method method = property.getDeclaredMethod(GET, String.class);
                sLogPropertyValue = Integer.parseInt((String) method.invoke(null,
                        PROPERTY_PACKAGE));
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException
                    | InvocationTargetException | NumberFormatException e) {
                sLogPropertyValue = LOG_LEVEL_WEE;
                //Log.e(TAG_ERROR, "No value for property " + e);
            }
            if (sLogPropertyValue < LOG_LEVEL_WEE || sLogPropertyValue > Log.ASSERT) {
                sLogPropertyValue = LOG_LEVEL_WEE;
            }
        }
        return sLogPropertyValue;
    }

    /**
     * @brief Function to check unit test
     * @return boolean : unit test
     */
    public static boolean isUnitTest() {
        if (sIsProduction == false) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            List<StackTraceElement> list = Arrays.asList(stackTrace);
            for (StackTraceElement element : list) {
                if (element.getClassName().startsWith("org.junit.")) {
                    sIsProduction = false;
                    break;
                } else {
                    sIsProduction = true;
                }
            }
        }
        return !sIsProduction;
    }
}