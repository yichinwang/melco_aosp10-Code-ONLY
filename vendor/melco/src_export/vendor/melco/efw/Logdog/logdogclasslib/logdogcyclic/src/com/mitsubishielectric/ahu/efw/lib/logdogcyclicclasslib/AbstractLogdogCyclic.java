/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Logdog class lib package of the Log Functions.
 * Parent class of the classes providing log output interface
 * for ODM/Melco Apps.
 */
abstract class AbstractLogdogCyclic {
    /**
     * Types of log format.
     */
    public static final int LOG_FORMAT_VARIABLE   = 0;    // variable size
    public static final int LOG_FORMAT_FIXED      = 1;    // fixed size
    public static final int LOG_FORMAT_BINARY     = 2;    // binary

    /**
     * Common initial value of the member variables.
     */
    private static final int INITIAL_VALUE = -1;

    /**
     * Holding FunctionID.
     */
    protected int mFunctionId = INITIAL_VALUE;

    /**
     * Holding log format.
     */
    protected int mFormat = INITIAL_VALUE;

    /**
     * Loading the interface JNI to Logdog lib.
     */
    static {
        System.loadLibrary("logdogcyclicjni");
    }

    /**
     * The Hash table holding generated instances.
     */
    protected static ConcurrentHashMap sHash = new ConcurrentHashMap();

    /**
     * Providing Hash key for managing instances.
     *
     * @param functionId [in] FunctionID
     * @param format [in] log format
     *
     * @return Hash key for managing instances
     */
    protected static long getHashKey(int functionId, int format) {
        return ((long)(functionId) << 32) + format;
    }

    /**
     * Constructor.
     *
     * @param functionId [in] FunctionID
     * @param format [in] log format
     */
    AbstractLogdogCyclic(int functionId, int format) {
        mFunctionId = functionId;
        mFormat = format;
    }

    /**
     * Requests initialization of Logdog lib.
     *
     * @return true: success / false: failure (on invalid FunctionID)
     */
    public boolean initialize() {
        return nativeInitialize(mFunctionId);
    }

    /**
     * Requests termination of Logdog lib.
     *
     * @return true: success / false: failure (on termination failure or call before initialization)
     */
    public boolean terminate() {
        return nativeTerminate(mFunctionId);
    }

    /**
     * JNI function: Calls initialization procedure of Logdog lib.
     *
     * @param functionId [in] FunctionID
     * @return true: success / false: failure
     */
    private native boolean nativeInitialize(int functionId);

    /**
     * JNI function: Calls termination procedure of Logdog lib.
     *
     * @param functionId [in] FunctionID
     * @return true: success / false: failure
     */
    public native boolean nativeTerminate(int functionId);
}
