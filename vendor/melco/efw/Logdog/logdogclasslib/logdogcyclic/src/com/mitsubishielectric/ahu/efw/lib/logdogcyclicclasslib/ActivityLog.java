/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.system.Os;

/**
 * The class providing the methods which write standard logs for Activity class.
 */
public class ActivityLog {
    /** Maximum size of class name */
    private static final int CLASS_NAME_MAXIMUM = 32;

    /** Log ID (Activity#onCreate()) */
    private static final int ACTIVITY_CREATE         = 0xFF010001;
    /** Log ID (Activity#onStart()) */
    private static final int ACTIVITY_START          = 0xFF010002;
    /** Log ID (Activity#onResume()) */
    private static final int ACTIVITY_RESUME         = 0xFF010003;
    /** Log ID (Activity#onPause()) */
    private static final int ACTIVITY_PAUSE          = 0xFF010004;
    /** Log ID (Activity#onStop()) */
    private static final int ACTIVITY_STOP           = 0xFF010005;
    /** Log ID (Activity#onRestart()) */
    private static final int ACTIVITY_RESTART        = 0xFF010006;
    /** Log ID (Activity#onDestroy()) */
    private static final int ACTIVITY_DESTROY        = 0xFF010007;

    /** Function ID */
    private int mFunctionId;
    /** Class name */
    private String mClassName;
    /** Process ID */
    private int mProcessId;

    /**
     * Constructor of ActivityLog class
     *
     * @param functionId Function ID
     * @param className Class name which inherit Activity class
     */
    public ActivityLog(int functionId, String className) {
        this.mFunctionId = functionId;
        this.mClassName = className;
        this.mProcessId = Os.getpid();
    }

    /**
     * Write log indicating that Activity#onCreate i    9s called.<br><br>
     *
     * This method should be called in onCreate() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnCreate() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(ACTIVITY_CREATE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Activity#onStart is called.<br><br>
     *
     * This method should be called in onStart() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize<br>
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnStart() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(ACTIVITY_START)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Activity#onResume is called.<br><br>
     *
     * This method should be called in onResume() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize<br>
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnResume() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(ACTIVITY_RESUME)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Activity#onPause is called.<br><br>
     *
     * This method should be called in onPause() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnPause() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(ACTIVITY_PAUSE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Activity#onStop is called.<br><br>
     *
     * This method should be called in onStop() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnStop() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(ACTIVITY_STOP)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Activity#onRestart is called.<br><br>
     *
     * This method should be called in onRestart() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnRestart() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(ACTIVITY_RESTART)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Activity#onDestroy is called.<br><br>
     *
     * This method should be called in onDestroy() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnDestroy() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(ACTIVITY_DESTROY)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

}
