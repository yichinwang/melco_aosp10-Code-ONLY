///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LogUtil.java
/// @brief   Log tools.
/// @details Unified Log Recorder in the project.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-07                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common;

import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/**
 * Utilities and constants for Log.
 *
 * @author xiaoyu-wang
 */
public final class LogUtil {

    /**
     * APP aggregateLog TAG.
     */
    private static final String APP_TAG = "SmartProjection";

    /**
     * Refer to Logdog_ConfigFIle_Generator_R5_2-A-20181015.xlsm.
     */
    public static final int FUNC_ID_LINK_SERVICE = 1042;
    public static final int FUNC_ID_SHOW_PROJECTION = 1041;

    private static final int GENERAL_FUNC_ID = 19000;

    /**
     * mAggregateLog flag.
     */
    private static boolean mAggregateLog = true;

    // private static LogdogCyclic mLogdogCyclic;
    private static int mFuncId ;

    /**
     * The init method.
     * @param funcId Function ID Logdog_ConfigFIle_Generator_R5_2-A-20181015.xlsm.
     */
    public static void init(int funcId) {
        mFuncId = funcId;
        // mLogdogCyclic = LogdogCyclic.getInstance(funcId);
        // mLogdogCyclic.initialize();
        FixedLogdogCyclic.getInstance(mFuncId).initialize();
    }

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
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_INFO);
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
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_INFO);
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
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_INFO);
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
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_INFO);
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
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_WARN);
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
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_WARN);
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
        // Logdog does not allow log output with error level
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_WARN);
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
        // Logdog does not allow log output with error level
        writeLog(tag,msg,LogdogConstants.LOG_LEVEL_WARN);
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

    private static String getContent(String tag,String message) {
        StringBuffer content = new StringBuffer();
        if (!TextUtils.isEmpty(tag)) {
            content.append(tag);
        }
        if (!TextUtils.isEmpty(message)) {
            if (!TextUtils.isEmpty(tag)) {
                content.append(" : ");
            }
            content.append(message);
        }
        return content.toString();
    }

    private static void writeLog(String tag,String message,int logLevel) {
        String content = getContent(tag,message);
        if (!TextUtils.isEmpty(content)) {
            LogdogCyclicData logdogCyclicData = new LogdogCyclicData(GENERAL_FUNC_ID)
                    .put(content.length(),content).make();
            FixedLogdogCyclic.getInstance(mFuncId).write(logdogCyclicData, logLevel);
        }
    }

}
