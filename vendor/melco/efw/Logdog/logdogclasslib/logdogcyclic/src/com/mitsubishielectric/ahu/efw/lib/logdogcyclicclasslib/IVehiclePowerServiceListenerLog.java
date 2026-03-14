/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib;

import android.system.Os;

/**
 * The class providing the methods which write standard logs for IVehiclePowerServiceListener class.
 */
public class IVehiclePowerServiceListenerLog {
    /** Maximum size of class name */
    private static final int CLASS_NAME_MAXIMUM = 32;

    /** Log ID (IVehiclePowerServiceListener#onAppStart()) */
    private static final int IVehiclePowerServiceListener_APPSTART      = 0xFF070001;
    /** Log ID (IVehiclePowerServiceListener#onAppRestart()) */
    private static final int IVehiclePowerServiceListener_APPRESTART    = 0xFF070002;
    /** Log ID (IVehiclePowerServiceListener#onAppStop()) */
    private static final int IVehiclePowerServiceListener_APPSTOP       = 0xFF070003;
    /** Log ID (IVehiclePowerServiceListener#onAppResume()) */
    private static final int IVehiclePowerServiceListener_APPRESUME     = 0xFF070004;


    /** Function ID */
    private int mFunctionId;
    /** Class name */
    private String mClassName;
    /** Process ID */
    private int mProcessId;

    /**
     * Constructor IVehiclePowerServiceListenerLog
     *
     * @param functionId Function ID
     * @param className Class name which inherit IVehiclePowerServiceListener class
     */
    public IVehiclePowerServiceListenerLog(int functionId, String className) {
        this.mFunctionId = functionId;
        this.mClassName = className;
        this.mProcessId = Os.getpid();
    }

    /**
     * Write Log indicating that IVehiclePowerServiceListener#onAppStart() is called.<br><br>
     *
     * This method should be called in onAppStart() of inherited class.<br>
     * Befor calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnAppStart(){
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(IVehiclePowerServiceListener_APPSTART)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write Log indicating that IVehiclePowerServiceListener#onAppRestart() is called.<br><br>
     *
     * This method should be called in onAppRestart() of inherited class.<br>
     * Befor calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnAppRestart(){
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(IVehiclePowerServiceListener_APPRESTART)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write Log indicating that IVehiclePowerServiceListener#onAppStop() is called.<br><br>
     *
     * This method should be called in onAppStop() of inherited class.<br>
     * Befor calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnAppStop(){
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(IVehiclePowerServiceListener_APPSTOP)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Write Log indicating that IVehiclePowerServiceListener#onAppResume() is called.<br><br>
     *
     * This method should be called in onAppResume() of inherited class.<br>
     * Befor calling this function, the caller needs to call LogdogCyclic#initialize
     *
     * @return The writing log result<br>
     *          - True:Success<br>
     *          - False:Fail
     */
    public boolean logOnAppResume(){
        return LogdogCyclic.getInstance(this.mFunctionId).write(new LogdogCyclicData(IVehiclePowerServiceListener_APPRESUME)
                .put(CLASS_NAME_MAXIMUM, this.mClassName)
                .put(this.mProcessId)
                .put(Thread.currentThread().getId())
                .make(), LogdogConstants.LOG_LEVEL_INFO);
    }
}
