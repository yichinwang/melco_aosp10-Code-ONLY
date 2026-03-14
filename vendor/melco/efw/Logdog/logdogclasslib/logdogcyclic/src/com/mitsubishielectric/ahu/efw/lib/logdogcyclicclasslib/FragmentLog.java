/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.system.Os;

/**
 * The class providing the methods which write standard logs for Fragment class.
 */
public class FragmentLog {
    /** Maximum size of class name */
    private static final int CLASS_NAME_MAXIMUM = 32;

    /** Log ID (Fragment#onAttach()) */
    private static final int FRAGMENT_ATTACH            = 0xFF020001;
    /** Log ID (Fragment#onCreate()) */
    private static final int FRAGMENT_CREATE            = 0xFF020002;
    /** Log ID (Fragment#onCreateView()) */
    private static final int FRAGMENT_CREATEVIEW        = 0xFF020003;
    /** Log ID (Fragment#onActivityCreated()) */
    private static final int FRAGMENT_ACTIVITYCREATED   = 0xFF020004;
    /** Log ID (Fragment#onStart()) */
    private static final int FRAGMENT_START             = 0xFF020005;
    /** Log ID (Fragment#onResume()) */
    private static final int FRAGMENT_RESUME            = 0xFF020006;
    /** Log ID (Fragment#onPause()) */
    private static final int FRAGMENT_PAUSE             = 0xFF020007;
    /** Log ID (Fragment#onStop()) */
    private static final int FRAGMENT_STOP              = 0xFF020008;
    /** Log ID (Fragment#onDestroyView()) */
    private static final int FRAGMENT_DESTROYVIEW       = 0xFF020009;
    /** Log ID (Fragment#onDestory()) */
    private static final int FRAGMENT_DESTROY           = 0xFF02000A;
    /** Log ID (Fragment#onDetach()) */
    private static final int FRAGMENT_DETACH            = 0xFF02000B;

    /** Function ID */
    private int mFunctionId;
    /** Class name */
    private String mClassName;
    /** Process ID */
    private int mProcessId;

    /**
     * Constructor of FragmentLog class
     *
     * @param functionId Function ID
     * @param className Class name which inherit Fragment class
     */
    public FragmentLog(int functionId, String className) {
        this.mFunctionId = functionId;
        this.mClassName = className;
        this.mProcessId = Os.getpid();
    }

    /**
     * Write log indicating that Fragment#onAttach is called.<br><br>
     *
     * This method should be called in onAttach() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnAttach() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_ATTACH)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onCreate is called.<br><br>
     *
     * This method should be called in onCreate() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnCreate() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_CREATE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onCreateView is called.<br><br>
     *
     * This method should be called in onCreateView() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnCreateView() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_CREATEVIEW)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onActivityCreated is called.<br><br>
     *
     * This method should be called in onActivityCreated() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnActivityCreated() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_ACTIVITYCREATED)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onStart is called.<br><br>
     *
     * This method should be called in onStart() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean  logOnStart() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_START)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onResume is called.<br><br>
     *
     * This method should be called in onResume() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnResume() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_RESUME)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onPause is called.<br><br>
     *
     * This method should be called in onPause() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnPause() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_PAUSE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onStop is called.<br><br>
     *
     * This method should be called in onStop() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnStop() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_STOP)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onDestroyView is called.<br><br>
     *
     * This method should be called in onDestroyView() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnDestroyView() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_DESTROYVIEW)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onDestory is called.<br><br>
     *
     * This method should be called in onDestory() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnDestroy() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_DESTROY)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Fragment#onDetach is called.<br><br>
     *
     * This method should be called in onDetach() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnDetach() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(FRAGMENT_DETACH)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }
}
