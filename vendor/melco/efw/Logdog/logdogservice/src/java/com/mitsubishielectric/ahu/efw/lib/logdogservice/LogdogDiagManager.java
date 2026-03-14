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
public class LogdogDiagManager
{
    /**
     * Instance
     */
    private static LogdogDiagManager sInstance = null;

    /**
     * ILogdogService connection
     */
    private static ILogdogDiagService sService = null;

    /**
     * Lock object
     */
    private final Object mLock = new Object();

    /**
     * Constructor
     */
    private LogdogDiagManager() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).initialize();
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_CONSTRUCTOR),
                LogConstants.LOG_LEVEL_INFO);
    }

    /**
     * Gets an instance of the LogdogDiagManager class.
     *
     * @return Instance of the class which controls Logdog
     */
    public static synchronized LogdogDiagManager getInstance() {
        if (sInstance == null) {
            sInstance = new LogdogDiagManager();
        }
        return sInstance;
    }

    /**
     * Sets IBinder.
     *
     * @param binder Binder instance of ILogdogDiagService
     */
    public static void setBinder(@NonNull IBinder binder) {
        LogdogDiagManager.getInstance();
        if (binder == null) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LMG_NULL_BINDER_ERROR),
                    LogConstants.LOG_LEVEL_WARN);
            throw new NullPointerException("binder is null");
        }
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_SET_BINDER),
                LogConstants.LOG_LEVEL_INFO);
        sService = ILogdogDiagService.Stub.asInterface(binder);
    }

    /**
     * Requests for registering the listener.
     *
     * @param listener Listener (ILogdogNotificationListener) for receiving method result
     *        (must not be null)
     * @return true on success, false on failure
     * @throws RemoteException Service connection error
     */
    public boolean registerListener(@NonNull ILogdogDiagNotificationListener listener) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_REGISTER_LISTENER),
                LogConstants.LOG_LEVEL_INFO);

        boolean ret = false;
        synchronized (mLock) {
            try {
                if (sService != null) {
                    ret = sService.registerListener(listener);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LMG_REGISTER_LISTENER_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }

        return ret;
    }

    /**
     * Requests for unregistering the listener.
     *
     * @param listener Listener (ILogdogNotificationListener) for receiving method result
     *        (must not be null)
     * @return true on success, false on failure
     * @throws RemoteException Service connection error
     */
    public boolean unregisterListener(@NonNull ILogdogDiagNotificationListener listener) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_UNREGISTER_LISTENER),
                LogConstants.LOG_LEVEL_INFO);

        boolean ret = false;
        synchronized (mLock) {
            try {
                if (sService != null) {
                    ret = sService.unregisterListener(listener);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LMG_UNREGISTER_LISTENER_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }

        return ret;
    }

    /**
     * Requests for snapshot log [I/F for Diag]
     *
     * @param outputKind [in] Output media type for backup request
     * @throws IllegalArgumentException Parameter error
     * @throws RemoteException Service connection error
     */
    public void requestSnapshotLog(int outputKind, int priority, boolean isInterrupt, String tag) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_REQ_BACKUP)
                        .put(outputKind)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        throwOnIllegalOutputKind(outputKind);

        synchronized (mLock) {
            try {
                if (sService != null) {
                    sService.requestSnapshotLog(outputKind, priority, isInterrupt, tag);
                }
                else {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LMG_REQ_BACKUP_NULL_SERVICE_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LMG_REQ_BACKUP_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }
    }

    /**
     * Requests for capturing screen image [I/F for Diag]
     *
     * @param outputKind [in] Output media type for screenshot
     * @throws IllegalArgumentException Parameter error
     * @throws RemoteException Service connection error
     */
    public void requestScreenCapture(int outputKind) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_REQ_SCREENSHOT)
                        .put(outputKind)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        throwOnIllegalOutputKind(outputKind);

        synchronized (mLock) {
            try {
                if (sService != null) {
                    sService.requestScreenCapture(outputKind);
                }
                else {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LMG_REQ_SCREENSHOT_NULL_SERVICE_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LMG_REQ_SCREENSHOT_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }
    }

    /**
     * Sets External Logging enabled [I/F for Diag]
     *
     * @param enabled [in] External Logger enabled
     */
    public void setExtLoggingEnabled(boolean enabled) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_SET_EXTLOGGING_ENABLED)
                        .put(enabled)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        synchronized (mLock) {
            try {
                if (sService != null) {
                    sService.setExtLoggingEnabled(enabled);
                }
                else {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LMG_SET_EXTLOGGING_ENABLED_NULL_SERVICE_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LMG_SET_EXTLOGGING_ENABLED_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }
    }

    /**
     * Gets External Logging enabled value [I/F for Diag]
     */
    public void getExtLoggingEnabled() throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LMG_GET_EXTLOGGING_ENABLED),
                LogConstants.LOG_LEVEL_INFO);

        synchronized (mLock) {
            try {
                if (sService != null) {
                    sService.getExtLoggingEnabled();
                }
                else {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LMG_GET_EXTLOGGING_ENABLED_NULL_SERVICE_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LMG_GET_EXTLOGGING_ENABLED_EXCEPTION),
                        LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }
    }

    private void throwOnIllegalOutputKind(int outputKind) {
        if ((outputKind != LogdogDiagConstants.OUTPUT_KIND_USB_MEMORY) &&
            (outputKind != LogdogDiagConstants.OUTPUT_KIND_SD_CARD) &&
            (outputKind != LogdogDiagConstants.OUTPUT_KIND_UFS) &&
            (outputKind != LogdogDiagConstants.OUTPUT_KIND_EXTERNALLOGGER) &&
            (outputKind != LogdogDiagConstants.OUTPUT_KIND_STANDARD)) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LMG_ARGUMENT_ERROR),
                    LogConstants.LOG_LEVEL_WARN);
            throw new IllegalArgumentException("Invalid OutputKind: " + outputKind);
        }
    }
}
