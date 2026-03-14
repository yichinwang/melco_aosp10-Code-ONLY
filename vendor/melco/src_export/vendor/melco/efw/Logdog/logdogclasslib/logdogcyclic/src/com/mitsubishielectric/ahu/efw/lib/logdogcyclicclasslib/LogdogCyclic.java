/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Logdog class lib package of the Log Functions.
 * Log data output class for variable size cyclic log.
 */
public class LogdogCyclic extends AbstractLogdogCyclic {
    /**
     * Provides instance of the class.
     *
     * @param functionId [in] FunctionID
     * @return Class instance of variable size cyclic log output class.
     */
    public static synchronized LogdogCyclic getInstance(int functionId) {
        long key = getHashKey(functionId, LOG_FORMAT_VARIABLE);
        LogdogCyclic instance = null;
        try {
            instance = (LogdogCyclic)sHash.get(key);
        } catch (RuntimeException e) {
            sHash = null;
            sHash = new ConcurrentHashMap();
        }
        if (instance == null) {
            instance = new LogdogCyclic(functionId);
            sHash.put(key, instance);
        }
        return instance;
    }

    /**
     * Constructor.
     *
     * @param functionId [in] FunctionID
     */
    LogdogCyclic(int functionId) {
        super(functionId, LOG_FORMAT_VARIABLE);
    }

    /**
     * Requests for log output to variable size cyclic log file.
     *
     * @param data [in] log output data in JSON format
     * @param level [in] log level
     * @return true: success, false: failure (on failure in writing or invalid log level)
     */
    public boolean write(LogdogCyclicData data, int level) {
        String str = null;
        if (data == null) {
            return false;
        }

        // log data transformed from JSON format to String
        str = data.toString();

        return nativeWrite(mFunctionId, data.getLogId(), str, level);
    }

    /**
     * JNI function: Calls log output procedure of Logdog lib for variable size cyclic log.
     *
     * @param functionId [in] FunctionID
     * @param id [in] log ID
     * @param data [in] String data transformed from JSON format log output data
     * @param level [in] log level
     * @return true: success, false: failure
     */
    private native boolean nativeWrite(int functionId, int id, String data, int level);
}
