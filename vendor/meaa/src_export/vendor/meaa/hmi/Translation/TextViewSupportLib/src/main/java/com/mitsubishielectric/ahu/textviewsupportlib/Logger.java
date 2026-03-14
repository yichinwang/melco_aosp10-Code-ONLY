/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.textviewsupportlib;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * <p>
 * Wrapper for LogDog
 */
public final class Logger {
    private static final String TAG = Logger.class.getSimpleName();

    public static final int MEAA_TRUNCATION_FUNCTION_ID = 1107;
    private static final int LENGTH_DEFAULT_MSG = 125;
    private static final int LENGTH_TAG_MSG = 32;
    private final String mTag;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CREATED, DESTROYED, BINDER_IS_NULL, CONNECTED, DISCONNECTED, SUBSCRIBE_FAILED,
            SUBSCRIBE, DEBUG, WRONG_BEHAVIORS, ERROR, SUCCESSFUL, TRUNCATED})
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
    private static Map<Integer, String> sLogMessageFormats;

    /**
     * Creates Logger with default tag(simple name of {@link Logger} will be used)
     */
    public Logger() {
        this(TAG);
    }

    /**
     * Creates Logger with custom tag
     *
     * @param tag custom tag, usually uses simple name of the class
     */
    public Logger(@NonNull String tag) {
        mTag = TextUtils.isEmpty(tag) ? TAG : tag;
        FixedLogdogCyclic.getInstance(MEAA_TRUNCATION_FUNCTION_ID).initialize();
        sLogMessageFormats = new HashMap<>();
        sLogMessageFormats.put(CREATED, "%s created");
        sLogMessageFormats.put(DESTROYED, "%s destroyed");
        sLogMessageFormats.put(BINDER_IS_NULL, "%s %s binder is null");
        sLogMessageFormats.put(CONNECTED, "%s connected");
        sLogMessageFormats.put(SUBSCRIBE_FAILED, "%s subscribe failed");
        sLogMessageFormats.put(SUBSCRIBE, "%s subscribe");
        sLogMessageFormats.put(WRONG_BEHAVIORS, "%s");
        sLogMessageFormats.put(DEBUG, "%s");
        sLogMessageFormats.put(SUCCESSFUL, "%s successful");
        sLogMessageFormats.put(TRUNCATED, "%s");
        sLogMessageFormats.put(ERROR, "%s");
        sLogMessageFormats.put(DISCONNECTED, "%s");
    }

    public void d(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    private void sendLog(String tag, @LogType int logId, @Nullable String msg, int log_level) {
        final LogdogCyclicData put = new LogdogCyclicData(logId)
                .put(LENGTH_TAG_MSG, tag);
        if (!TextUtils.isEmpty(msg)) {
            String formatMsg = String.format(sLogMessageFormats.get(logId), String.valueOf(msg));
            put.put(LENGTH_DEFAULT_MSG, formatMsg);
        }

        FixedLogdogCyclic.getInstance(MEAA_TRUNCATION_FUNCTION_ID).write(put.make(), log_level);
    }

    public void d(String tag, @LogType int logId) {
        sendLog(tag, logId, null, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    public void d(@LogType int logId) {
        sendLog(mTag, logId, null, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    public void d(@LogType int logId, String msg) {
        sendLog(mTag, logId, msg, LogdogConstants.LOG_LEVEL_DEBUG);
    }

    public void i(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_INFO);
    }

    public void i(@LogType int logId, String msg) {
        sendLog(mTag, logId, msg, LogdogConstants.LOG_LEVEL_INFO);
    }

    public void e(String tag, @LogType int logId, String msg, Throwable tr) {
        sendLog(tag, logId, msg + '\n' + Log.getStackTraceString(tr), LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void e(@LogType int logId, String msg, Throwable tr) {
        sendLog(mTag, logId, msg + '\n' + Log.getStackTraceString(tr), LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void e(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void e(@LogType int logId, String msg) {
        sendLog(mTag, logId, msg, LogdogConstants.LOG_LEVEL_ERROR);
    }

    public void w(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_WARN);
    }

    public void w(@LogType int logId, String msg) {
        sendLog(mTag, logId, msg, LogdogConstants.LOG_LEVEL_WARN);
    }

    public void v(String tag, @LogType int logId, String msg) {
        sendLog(tag, logId, msg, LogdogConstants.LOG_LEVEL_VERBOSE);
    }

    public void v(@LogType int logId, String msg) {
        sendLog(mTag, logId, msg, LogdogConstants.LOG_LEVEL_VERBOSE);
    }
}