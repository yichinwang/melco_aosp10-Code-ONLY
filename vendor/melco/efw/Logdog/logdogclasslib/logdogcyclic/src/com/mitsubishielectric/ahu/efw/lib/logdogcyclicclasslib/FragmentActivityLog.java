/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.system.Os;

/**
 * The class providing the methods which write standard logs for FragmentActivity class.
 */
public class FragmentActivityLog {
    private static final int CLASS_NAME_MAXIMUM = 32;

    /** Log ID (FragmentActivity#onCreate()) */
    private static final int FRAGMENTACTIVITY_CREATE   = 0xFF050001;
    /** Log ID (FragmentActivity#onStart()) */
    private static final int FRAGMENTACTIVITY_START    = 0xFF050002;
    /** Log ID (FragmentActivity#onResume()) */
    private static final int FRAGMENTACTIVITY_RESUME   = 0xFF050003;
    /** Log ID (FragmentActivity#onPause()) */
    private static final int FRAGMENTACTIVITY_PAUSE    = 0xFF050004;
    /** Log ID (FragmentActivity#onStop()) */
    private static final int FRAGMENTACTIVITY_STOP     = 0xFF050005;
    /** Log ID (FragmentActivity#onDestroy()) */
    private static final int FRAGMENTACTIVITY_DESTROY  = 0xFF050006;

    /** Function ID */
    private int mFunctionId;
    /** Class name */
    private String mClassName;
    /** Process ID */
    private int mProcessId;

    /**
     * Constructor of FragmentActivityLog class
     *
     * @param functionId Function ID
     * @param className Class name which inherit FragmentActivity class
     */
    public FragmentActivityLog(int functionId, String className) {
        this.mFunctionId = functionId;
        this.mClassName = className;
        this.mProcessId = Os.getpid();
    }

    /**
     * Write log indicating that FragmentActivity#onCreate is called.<br><br>
     *
     * This method should be called in onCreate() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnCreate() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENTACTIVITY_CREATE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that FragmentActivity#onStart is called.<br><br>
     *
     * This method should be called in onStart() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnStart() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENTACTIVITY_START)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that FragmentActivity#onResume is called.<br><br>
     *
     * This method should be called in onResume() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnResume() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENTACTIVITY_RESUME)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that FragmentActivity#onPause is called.<br><br>
     *
     * This method should be called in onPause() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnPause() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENTACTIVITY_PAUSE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that FragmentActivity#onStop is called.<br><br>
     *
     * This method should be called in onStop() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnStop() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENTACTIVITY_STOP)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that FragmentActivity#onDestory is called.<br><br>
     *
     * This method should be called in onDestory() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnDestroy() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENTACTIVITY_DESTROY)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }
}
