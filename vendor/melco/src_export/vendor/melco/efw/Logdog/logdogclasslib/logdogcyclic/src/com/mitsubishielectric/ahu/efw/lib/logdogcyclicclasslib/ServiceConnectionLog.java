/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.system.Os;

/**
 * The class providing the methods which write standard logs for ServiceConnection class.
 */
public class ServiceConnectionLog {
    /** Maximum size of class name */
    private static final int CLASS_NAME_MAXIMUM = 32;

    /** Log ID (ServiceConnection#onServiceConnected()) */
    private static final int SERVICECONNECTION_SERVICECONNECTED    = 0xFF040001;
    /** Log ID (ServiceConnection#onServiceDisconnected()) */
    private static final int SERVICECONNECTION_SERVICEDISCONNECTED = 0xFF040002;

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
     * @param className Class name which inherit ServiceConnection class
     */
    public ServiceConnectionLog(int functionId, String className) {
        this.mFunctionId = functionId;
        this.mClassName = className;
        this.mProcessId = Os.getpid();
    }

    /**
     * Write log indicating that ServiceConnection#onServiceConnected is called.<br><br>
     *
     * This method should be called in onServiceConnected() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnServiceConnected() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(SERVICECONNECTION_SERVICECONNECTED)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write log indicating that ServiceConnection#onServiceDisconnected is called.<br><br>
     *
     * This method should be called in onServiceDisconnected() of inherited class.<br>
     * Before calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnServiceDisconnected() {
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(SERVICECONNECTION_SERVICEDISCONNECTED)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }


}
