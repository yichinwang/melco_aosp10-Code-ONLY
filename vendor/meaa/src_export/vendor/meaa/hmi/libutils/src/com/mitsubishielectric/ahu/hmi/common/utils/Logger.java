/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.utils;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.text.TextUtils;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * <p>
 * Wrapper for LogDog
 */
public final class Logger {
    private static final String TAG = Logger.class.getSimpleName();

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({MEAA_APPDRAWER_FUNCTION_ID, MEAA_HOME_FUNCTION_ID, MEAA_SYSTEM_UI_FUNCTION_ID, MEAA_APP_HMI_FUNCTION_ID})
    public @interface FunctionId {
    }

    public static final int MEAA_APPDRAWER_FUNCTION_ID = 1105;
    public static final int MEAA_HOME_FUNCTION_ID = 1106;
    public static final int MEAA_SYSTEM_UI_FUNCTION_ID = 1133;
    public static final int MEAA_APP_HMI_FUNCTION_ID = 1134;
    public static final int MEAA_TRUNCATION_FUNCTION_ID = 1107;
    public static final int MEAA_LATIN_IME_FUNCTION_ID = 1181;
    public static final int MEAA_OPENWNN_IME_FUNCTION_ID = 1182;
    private static final int LENGTH_DEFAULT_MSG = 125;
    private static final int LENGTH_TAG_MSG = 32;
    private static String sTag;
    private int mFunctionId = -1;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CREATED, DESTROYED, BINDER_IS_NULL, CONNECTED, DISCONNECTED, SUBSCRIBE_FAILED,
            SUBSCRIBE, DEBUG, WRONG_BEHAVIORS, ERROR, SUCCESSFUL, TRUNCATED, VERBOSE, INFO, WARNING})
    @interface LogType {
    }

    public static final int CREATED = 1;
    public static final int DESTROYED = 2;
    public static final int BINDER_IS_NULL = 3;
    public static final int CONNECTED = 4;
    public static final int DISCONNECTED = 5;
    public static final int SUBSCRIBE_FAILED = 6;
    public static final int SUBSCRIBE = 7;
    public static final int WRONG_BEHAVIORS = 8;
    public static final int ERROR = 9;
    public static final int DEBUG = 10;
    public static final int SUCCESSFUL = 11;
    public static final int TRUNCATED = 12;
    public static final int VERBOSE = 13;
    public static final int INFO = 14;
    public static final int WARNING = 15;
    private static List<String> sLogMessageFormats;

    /**
     * Creates Logger with custom tag
     *
     * @param functionId predefined in {@link Logger.FunctionId}
     * @param tag        custom tag, usually uses simple name of the class
     */
    public Logger(@FunctionId int functionId, @NonNull String tag) {
        init(functionId, tag);
    }

    /**
     * Creates Logger with default tag(simple name of {@link Logger} will be used)
     *
     * @param functionId predefined in {@link Logger.FunctionId}
     */
    public Logger(@FunctionId int functionId) {
        this(functionId, TAG);
    }

    private void init(@FunctionId int functionId, @NonNull String tag) {
        sTag = TextUtils.isEmpty(tag) ? TAG : tag;
        mFunctionId = functionId;
        if (mFunctionId == 0) {
            GLog.w(TAG, "Function Id not installed: ", new IllegalStateException());
        }
        FixedLogdogCyclic.getInstance(mFunctionId).initialize();
        if (sLogMessageFormats == null) {
            sLogMessageFormats = Collections.synchronizedList(new ArrayList<>());
            sLogMessageFormats.add("%s created");//CREATED
            sLogMessageFormats.add("%s destroyed");//DESTROYED
            sLogMessageFormats.add("%s %s binder is null");//BINDER_IS_NULL
            sLogMessageFormats.add("%s connected");//CONNECTED
            sLogMessageFormats.add("%s");//DISCONNECTED
            sLogMessageFormats.add("%s subscribe failed");//SUBSCRIBE_FAILED
            sLogMessageFormats.add("%s subscribe");//SUBSCRIBE
            sLogMessageFormats.add("%s");//WRONG_BEHAVIORS
            sLogMessageFormats.add("%s");//ERROR
            sLogMessageFormats.add("%s");//DEBUG
            sLogMessageFormats.add("%s successful");//SUCCESSFUL
            sLogMessageFormats.add("%s");//TRUNCATED
            sLogMessageFormats.add("%s");//VERBOSE
            sLogMessageFormats.add("%s");//INFO
            sLogMessageFormats.add("%s");//WARNING
        }
    }

    public void d(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    public void d(String tag, @LogType int logId) {
        sendLog(tag, logId, null, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    public void d(@LogType int logId) {
        sendLog(sTag, logId, null, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    public void d(@LogType int logId, String msg) {
        sendLog(sTag, logId, msg, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    public void i(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_INFO);
    }

    public void i(@LogType int logId, String msg) {
        sendLog(sTag, logId, msg, LogdogConstants.LOG_LEVEL_INFO);
    }

    public void e(String tag, @LogType int logId, String msg, Throwable tr) {
        sendLog(tag, logId, msg + '\n' + GLog.getStackTraceString(tr), LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void e(@LogType int logId, String msg, Throwable tr) {
        sendLog(sTag, logId, msg + '\n' + GLog.getStackTraceString(tr), LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void e(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void e(@LogType int logId, String msg) {
        sendLog(sTag, logId, msg, LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void w(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_WARN);
    }

    public void w(@LogType int logId, String msg) {
        sendLog(sTag, logId, msg, LogdogConstants.LOG_LEVEL_WARN);
    }

    public void v(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_VERBOSE);
    }

    public void v(@LogType int logId, String msg) {
        sendLog(sTag, logId, msg, LogdogConstants.LOG_LEVEL_VERBOSE);
    }

    private void sendLog(String tag, @LogType int logId, @Nullable String msg, int log_level) {
        final LogdogCyclicData put = new LogdogCyclicData(logId)
                .put(LENGTH_TAG_MSG, tag);
        final int logMessageFormatsSize = sLogMessageFormats.size();
        final String logMessageFormat = logId < logMessageFormatsSize ?
                sLogMessageFormats.get(logId) : "%s";
        if (!TextUtils.isEmpty(msg) && logMessageFormat != null) {
            String formatMsg = String.format(logMessageFormat, msg);
            put.put(formatMsg.length(), formatMsg);
        }

        FixedLogdogCyclic.getInstance(mFunctionId).write(put.make(), log_level);
    }

    public void sendLog(String tag, @Nullable String msg, int log_level) {
        sendLog(tag, DEBUG, msg, log_level);
    }

}