/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.system.Os;

/**
 * The class providing the methods which write standard logs for Application class.
 */
public class ApplicationLog {
    /** Maximum size of class name */
    private static final int CLASS_NAME_MAXIMUM = 32;

    /** Log ID (Application$#onCreate()) */
    private static final int APPLICATION_CREATE       = 0xFF060001;
    /** Log ID (Application$#onLowMemory()) */
    private static final int APPLICATION_LOWMEMORY    = 0xFF060002;
    /** Log ID (Application$#onTerminate()) */
    private static final int APPLICATION_TERMINATE    = 0xFF060003;

    /** Function ID */
    private int mFunctionId;
    /** Class name */
    private String mClassName;
    /** Process ID */
    private int mProcessId;

    /**
     * Constructor of ApplicationLog class
     *
     * @param functionId Function ID
     * @param className Class name which inherit Application class
     */
    public ApplicationLog(int functionId, String className) {
        this.mFunctionId = functionId;
        this.mClassName = className;
        this.mProcessId = Os.getpid();
    }

    /**
     * Write log indicating that Application#onCreate is called.<br><br>
     *
     * This method should be called in onCreate() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnCreate() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(APPLICATION_CREATE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Application#onLowMemory is called.<br><br>
     *
     * This method should be called in onLowMemory() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnLowMemory() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(APPLICATION_LOWMEMORY)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Application#onTerminate is called.<br><br>
     *
     * This method should be called in onTerminate() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnTerminate() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(APPLICATION_TERMINATE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }
}
