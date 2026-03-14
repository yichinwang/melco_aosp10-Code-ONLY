/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/**
 * The class providing interfaces to control Logdog.
 */
public class LogdogLogRequestManager
{
    /**
     * Instance
     */
    private static LogdogLogRequestManager sInstance = null;

    /**
     * ILogdogLogRequestService connection
     */
    private static ILogdogLogRequest sService = null;

    /**
     * Lock object
     */
    private final Object mLock = new Object();

    /**
     * Constructor
     */
    private LogdogLogRequestManager() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).initialize();
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LRM_CONSTRUCTOR),
                LogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Gets an instance of the LogdogLogRequestManager class.
     *
     * @return Instance of the class which controls Logdog
     */
    public static synchronized LogdogLogRequestManager getInstance() {
        if (sInstance == null) {
            sInstance = new LogdogLogRequestManager();
        }
        return sInstance;
    }

    /**
     * Sets IBinder.
     *
     * @param binder Binder instance of ILogdogLogRequest
     */
    public static void setBinder(@NonNull IBinder binder) {
        if (binder == null) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LRM_NULL_BINDER_ERROR),
                    LogConstants.LOG_LEVEL_WARN);
            throw new NullPointerException("binder is null");
        }
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LRM_SET_BINDER),
                LogConstants.LOG_LEVEL_INFO);
        sService = ILogdogLogRequest.Stub.asInterface(binder);
    }

    /**
     * Requests for Snapshot Log [I/F for ISM]
     *
     * @param outputSink [in] Output media type for saving snapshot log
     * @param priority [in] priority in which log acquisition will be processed (PRIORITY_RESET, PRIORITY_HIGH, PRIORITY_LOW)
     * @param isInterrupt [in] true: current log processing will be interrupted with this request (only effective if priority = RESET)
     * @param tag [in] System Reset Factor to be used as the postfix of the Snapshot Log file name
     */
    public void requestSnapshotLog(int outputSink, int priority, boolean isInterrupt, String tag) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LRM_REQUEST_SNAPSHOT_LOG)
                        .put(outputSink)
                        .put(priority)
                        .put(isInterrupt)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, tag)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        synchronized (mLock) {
            try {
                if (sService != null) {
                    sService.requestSnapshotLog(outputSink, priority, isInterrupt, tag);
                }
                else {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LRM_REQUEST_SNAPSHOT_LOG_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LRM_REQUEST_SNAPSHOT_LOG_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }
    }

    /**
     * Request for store EventLog to eMMC
     */
    public void backupEventLog() throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LRM_BACHUP_EVENT_LOG),
                LogConstants.LOG_LEVEL_INFO);

        synchronized (mLock) {
            try {
                if (sService != null) {
                    sService.backupEventLog();
                }
                else {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LRM_BACHUP_EVENT_LOG_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LRM_BACHUP_EVENT_LOG_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }
    }
}
