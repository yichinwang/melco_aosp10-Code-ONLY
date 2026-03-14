/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.lib.utillib.log.json.IJSONLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;

/**
 * It is used to unparse JSONObject as human-readable data and log it using LogdogCyclic.
 * This operation is performed in a background thread, so, the control is returned to
 * the calling thread as soon as it is created and started.
 */
public class JSONLogger implements IJSONLogger {

    private static final String KEY_VAL_DELIMITER =     " : ";
    private static final String ARR_LEFT_DELIMITER =    "[";
    private static final String ARR_RIGHT_DELIMITER =   "]";
    private static final String JSON_EXCEPTION_PREFIX = "JSONException: ";

    protected int mFuncId = 0;
    protected int mLogMessageId = 0;
    protected int mExceptionLogMessageId = 0;

    /**
     * This class requires LogdogCyclic identifiers to output the unparsed data correctly.
     *
     * @param funcId FunctionID that is initialized by a user of this class.
     * @param logMessageId MessageID in the scope of the specified FunctionID that is used to
     *                     output log entries. It must be declared in LogdogFormat as a log entry
     *                     with a single parameter - String (512 bytes)
     * @param exceptionLogMessageId it is used to log extra debug info when JSONExceptions occur.
     *                              LogdogFormat - String (256 bytes)
     */
    public JSONLogger(int funcId, int logMessageId, int exceptionLogMessageId) {
        mFuncId = funcId;
        mLogMessageId = logMessageId;
        mExceptionLogMessageId = exceptionLogMessageId;
        LogdogCyclic.getInstance(funcId).initialize();
    }

    // It is not meant to be overridden because logging must be performed
    // in a separate thread not to interfere with the business logic.
    @Override
    public void logJson(String tag, Object value) {
        new Thread(() -> {
            // to ensure consistency of output data, multiple requests must be processed by order
            synchronized (this) {
                logJsonAsync(tag, value);
            }
        }).start();
    }

    // override it if you need to perform extra actions BEFORE and/or AFTER unparsing process.
    protected void logJsonAsync(String tag, Object value) {
        logJsonRecursiveRoutine(tag, value);
    }

    // override it if you need to modify unparsing logic
    protected void logJsonRecursiveRoutine(String tag, Object value) {
        try {
            if (value instanceof JSONObject) {
                JSONObject valueJsonObj = (JSONObject) value;
                for (Iterator<String> entry = valueJsonObj.keys(); entry.hasNext();) {
                    String key = entry.next();
                    logJsonRecursiveRoutine(tag.isEmpty() ? key : (tag + KEY_VAL_DELIMITER + key),
                            valueJsonObj.get(key));
                }
            } else if (value instanceof JSONArray) {
                JSONArray profileDataJsonArr = (JSONArray) value;
                for (int i = 0; i < profileDataJsonArr.length(); i++) {
                    logJsonRecursiveRoutine(tag + ARR_LEFT_DELIMITER + i + ARR_RIGHT_DELIMITER,
                            profileDataJsonArr.get(i));
                }
            } else {
                doLog(tag + KEY_VAL_DELIMITER + value.toString());
            }
        } catch (JSONException e) {
            doLog(JSON_EXCEPTION_PREFIX + tag);
        }
    }

    // override it if you need to modify logging logic (communication with LogdogCyclic)
    protected boolean doLog(String logMsg) {
        return LogdogCyclic.getInstance(mFuncId).write(
                new LogdogCyclicData(mLogMessageId)
                    .put(logMsg.length(), logMsg)
                    .make(),
                LogdogConstants.LOG_LEVEL_INFO);
    }
}
