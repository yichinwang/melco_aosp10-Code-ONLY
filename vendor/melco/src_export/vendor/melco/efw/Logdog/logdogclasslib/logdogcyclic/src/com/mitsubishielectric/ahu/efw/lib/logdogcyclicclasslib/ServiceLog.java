/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.system.Os;

/**
 * The class providing the methods which write standard logs for Service class.
 */
public class ServiceLog {
    /** Maximum size of class name */
    private static final int CLASS_NAME_MAXIMUM = 32;

    /** Log ID (Service#onCreate()) */
    private static final int SERVICE_CREATE          = 0xFF030001;
    /** Log ID (Service#onStartCommand()) */
    private static final int SERVICE_STARTCOMMAND    = 0xFF030002;
    /** Log ID (Service#onDestroy()) */
    private static final int SERVICE_DESTROY         = 0xFF030003;
    /** Log ID (Service#onBind()) */
    private static final int SERVICE_BIND            = 0xFF030004;


    /** Function ID */
    private int mFunctionId;
    /** Class name */
    private String mClassName;
    /** Process ID */
    private int mProcessId;

    /**
     * Constructor of ServiceLog class
     *
     * @param functionId Function ID
     * @param className Class name which inherit Service class
     */
    public ServiceLog(int functionId, String className) {
        this.mFunctionId = functionId;
        this.mClassName = className;
        this.mProcessId = Os.getpid();
    }

    /**
     * Write log indicating that Service#onCreate is called.<br><br>
     *
     * This method should be called in onCreate() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnCreate() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(SERVICE_CREATE)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Service#onStartCommand is called.<br><br>
     *
     * This method should be called in onStartCommand() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnStartCommand() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(SERVICE_STARTCOMMAND)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Service#onDestroy is called.<br><br>
     *
     * This method should be called in onDestroy() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnDestroy() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(SERVICE_DESTROY)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that Service#onBind is called.<br><br>
     *
     * This method should be called in onBind() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnBind() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(SERVICE_BIND)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }
}
