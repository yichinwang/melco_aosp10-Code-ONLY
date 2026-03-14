/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import java.nio.ByteBuffer;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Logdog class lib package of the Log Functions.
 * Log data output class for binary log.
 */
public class BinaryLogdogCyclic extends AbstractLogdogCyclic {
    /**
     * Provides instance of the class.
     *
     * @param functionId [in] FunctionID
     * @return Class instance of binary log output class.
     */
    public static synchronized BinaryLogdogCyclic getInstance(int functionId) {
        long key = getHashKey(functionId, LOG_FORMAT_BINARY);
        BinaryLogdogCyclic instance = null;
        try {
            instance = (BinaryLogdogCyclic)sHash.get(key);
        } catch (RuntimeException e) {
            sHash = null;
            sHash = new ConcurrentHashMap();
        }
        if (instance == null) {
            instance = new BinaryLogdogCyclic(functionId);
            sHash.put(key, instance);
        }
        return instance;
    }

    /**
     * Constructor.
     *
     * @param functionId [in] FunctionID
     */
    BinaryLogdogCyclic(int functionId) {
        super(functionId, LOG_FORMAT_BINARY);
    }

    /**
     * Requests for log output to binary log file.
     *
     * @param data [in] arbitrary binary data
     * @return true: success, false: failure (on failure in writing or invalid log level)
     */
    public boolean write(ByteBuffer data) {
        if (data == null) {
            return false;
        }
        return nativeWrite(mFunctionId, data);
    }

    /**
     * JNI function: Calls log output procedure of Logdog lib for binary log.
     *
     * @param functionId [in] FunctionID
     * @param data [in] arbitrary binary data
     * @return true: success, false: failure
     */
    private native boolean nativeWrite(int functionId, ByteBuffer data);
}
