/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice.utils;

import com.mitsubishielectric.ahu.efw.popupservice.Configuration;

public final class Logger {

    private static final boolean LOGGING_ENABLED = Configuration.DEBUG;

    private Logger() {
    }

    /**
     * Log.i
     */
    public static void i(String tag, String msg) {
        if (LOGGING_ENABLED) {
            Log.i(tag, msg);
        }
    }

    /**
     * Log.i
     */
    public static void i(String tag, String msg, Throwable throwable) {
        if (LOGGING_ENABLED) {
            Log.i(tag, msg, throwable);
        }
    }

    /**
     * Log.d
     */
    public static void d(String tag, String msg) {
        if (LOGGING_ENABLED) {
            Log.d(tag, msg);
        }
    }

    /**
     * Log.d
     */
    public static void d(String tag, String msg, Throwable throwable) {
        if (LOGGING_ENABLED) {
            Log.d(tag, msg, throwable);
        }
    }

    /**
     * Log.v
     */
    public static void v(String tag, String msg) {
        if (LOGGING_ENABLED) {
            Log.v(tag, msg);
        }
    }

    /**
     * Log.v
     */
    public static void v(String tag, String msg, Throwable throwable) {
        if (LOGGING_ENABLED) {
            Log.v(tag, msg, throwable);
        }
    }

    /**
     * Log.e
     */
    public static void e(String tag, String msg) {
        if (LOGGING_ENABLED) {
            Log.e(tag, msg);
        }
    }

    /**
     * Log.e
     */
    public static void e(String tag, String msg, Throwable throwable) {
        if (LOGGING_ENABLED) {
            Log.e(tag, msg, throwable);
        }
    }
}

