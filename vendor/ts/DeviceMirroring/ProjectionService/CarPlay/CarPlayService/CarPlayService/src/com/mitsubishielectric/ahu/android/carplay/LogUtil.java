package com.mitsubishielectric.ahu.android.carplay;

import android.util.Log;
import java.lang.String;


public class LogUtil {

    /**
     * APP aggregateLog TAG.
     */
    private static final String APP_TAG = "CarPlayJar";

    /**
     * mAggregateLog flag.
     */
    private static boolean mAggregateLog = true;

    /**
     * Verbose mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     */
    public static void verbose(String tag, String msg) {
        if (mAggregateLog) {
            Log.i(APP_TAG, tag + " " + msg);
        } else {
            Log.i(tag, msg);
        }
    }

    /**
     * Verbose mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param exc
     *            - The exception will be printed using stace trace.
     */
    public static void verbose(String tag, Exception exc) {
        verbose(tag, prepareStackTrace(exc));
    }

    /**
     * Debug mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     */
    public static void debug(String tag, String msg) {
        if (mAggregateLog) {
            Log.i(APP_TAG, tag + " " + msg);
        } else {
            Log.i(tag, msg);
        }
    }

    /**
     * Debug mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param exc
     *            - The exception will be printed using stace trace.
     */
    public static void debug(String tag, Exception exc) {
        debug(tag, prepareStackTrace(exc));
    }

    /**
     * Info mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     * @param throwable
     *            - Any Throwable instance.
     */
    public static void info(String tag, String msg, Throwable throwable) {
        if (mAggregateLog) {
            Log.i(APP_TAG, tag + " " + msg, throwable);
        } else {
            Log.i(tag, msg, throwable);
        }
    }

    /**
     * Info mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     */
    public static void info(String tag, String msg) {
        if (mAggregateLog) {
            Log.i(APP_TAG, tag + " " + msg);
        } else {
            Log.i(tag, msg);
        }
    }

    /**
     * Info mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param exc
     *            - The exception will be printed using stace trace.
     */
    public static void info(String tag, Exception exc) {
        info(tag, prepareStackTrace(exc));
    }

    /**
     * Warning mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     */
    public static void warning(String tag, String msg) {
        if (mAggregateLog) {
            Log.w(APP_TAG, tag + " " + msg);
        } else {
            Log.w(tag, msg);
        }
    }

    /**
     * Warning mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     * @param throwable
     *            - Any Throwable instance.
     */
    public static void warning(String tag, String msg, Throwable throwable) {
        if (mAggregateLog) {
            Log.w(APP_TAG, tag + " " + msg, throwable);
        } else {
            Log.w(tag, msg, throwable);
        }
    }

    /**
     * Warning mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param exc
     *            - The exception will be printed using stace trace.
     */
    public static void warning(String tag, Exception exc) {
        warning(tag, prepareStackTrace(exc));
    }

    /**
     * Error mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     * @param throwable
     *            - Any Throwable instance.
     */
    public static void error(String tag, String msg, Throwable throwable) {
        if (mAggregateLog) {
            Log.e(APP_TAG, tag + " " + msg, throwable);
        } else {
            Log.e(tag, msg, throwable);
        }
    }

    /**
     * Error mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param msg
     *            - Log statement for detailed info.
     */
    public static void error(String tag, String msg) {
        if (mAggregateLog) {
            Log.e(APP_TAG, tag + " " + msg);
        } else {
            Log.e(tag, msg);
        }
    }

    /**
     * Error mode log.
     *
     * @param tag
     *            - The Category of logging purpose.
     * @param exc
     *            - The exception will be printed using stace trace.
     */
    public static void error(String tag, Exception exc) {
        error(tag, prepareStackTrace(exc));
    }

    /**
     * Prepare to print stack trace. This method returns the stack trace.
     *
     * @param exc
     *            - Any exception instance.
     * @return String
     */
    public static String prepareStackTrace(Exception exc) {
        if (null == exc) {
            return null;
        }
        return Log.getStackTraceString(exc);
    }




}


