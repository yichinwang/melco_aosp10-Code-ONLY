/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/**
 * The class providing interfaces to control Logdog.
 */
public class LogdogFileCollectionManager {

    /**
     * Parent path name of client application log.
     */
    public static final String LOG_COLLECTION_DIR_NAME = "logdogcollect";

    /**
     * Parent path of client application log.
     */
    public static final String LOG_COLLECTION_PATH = "/dev/vendor/"+LOG_COLLECTION_DIR_NAME+"/";

    /**
     * Instance.
     */
    private static LogdogFileCollectionManager sInstance = null;

    /**
     * ILogdogFileCollection connection.
     */
    private static ILogdogFileCollection sService = null;

    /**
     * Lock object.
     */
    private final Object mLock = new Object();

    /**
     * Client ID.
     */
    private static int mClientID = -1;

    /**
     * Constructor
     */
    private LogdogFileCollectionManager() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).initialize();
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCM_CONSTRUCTOR),
                LogConstants.LOG_LEVEL_INFO);

    }

    /**
     * Gets an instance of the LogdogFileCollectionManager class.
     *
     * @return Instance of the class which controls Logdog
     */
    public static synchronized LogdogFileCollectionManager getInstance() {
        if (sInstance == null) {
            sInstance = new LogdogFileCollectionManager();
        }
        return sInstance;
    }

    /**
     * Sets IBinder.
     *
     * @param binder Binder instance of ILogdogFileCollection
     */
    public static void setBinder(@NonNull IBinder binder) {
        if (binder == null) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LFCM_NULL_BINDER_ERROR),
                    LogConstants.LOG_LEVEL_WARN);
            throw new NullPointerException("binder is null");
        }
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCM_SET_BINDER),
                LogConstants.LOG_LEVEL_INFO);
        sService = ILogdogFileCollection.Stub.asInterface(binder);
    }

    /**
     * Requests for registering the listener. <br>
     * A registerListener() request other than the directory name managed by Logdog is discarded.
     *
     * @param listener Listener (ILogdogFileCollectionNotificationListener) for receiving method result
     *        (must not be null)
     * @param dirName File collection directory name of client
     * @return true on success, false on failure
     * @throws RemoteException Service connection error
     */
    public boolean registerListener(@NonNull ILogdogFileCollectionNotificationListener listener, String dirName) throws RemoteException {
        boolean result = false;
        int pid = Binder.getCallingPid();
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCM_REGISTER_LISTENER)
                        .put(pid)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, dirName)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        synchronized (mLock) {
            try {
                if (sService != null) {
                    mClientID = sService.registerListener(listener, dirName);
                }
                if (mClientID != -1) {
                    result = true;

                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LFCM_REGISTER_LISTENER_SUCCESS)
                                    .put(pid)
                                    .put(mClientID)
                                    .put(LogConstants.LOG_STRING_MAX_LENGTH, dirName)
                                    .make(), LogConstants.LOG_LEVEL_INFO);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LFCM_REGISTER_LISTENER_EXCEPTION)
                                .put(pid)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, dirName)
                                .make(), LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }

        if (!result) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LFCM_REGISTER_LISTENER_ERROR)
                            .put(pid)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, dirName)
                            .make(), LogConstants.LOG_LEVEL_WARN);
        }

        return result;
    }

    /**
     * Requests for unregistering the listener.
     *
     * @param listener Listener (ILogdogNotificationListener) for receiving method result
     *        (must not be null)
     * @return true on success, false on failure
     * @throws RemoteException Service connection error
     */
    public boolean unregisterListener(@NonNull ILogdogFileCollectionNotificationListener listener) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCM_UNREGISTER_LISTENER)
                        .put(mClientID)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        boolean result = false;
        synchronized (mLock) {
            try {
                if (sService != null) {
                    result = sService.unregisterListener(listener, mClientID);
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LFCM_UNREGISTER_LISTENER_EXCEPTION)
                                .put(mClientID)
                                .make(), LogConstants.LOG_LEVEL_WARN);
                e.printStackTrace();
                throw e;
            }
        }

        return result;
    }

    /**
     * Notification that logging is complete by client.
     *
     * @param backupid ID identifying each backup execution
     * @throws RemoteException Service connection error
     */
    public void notifyLoggingComplete(int backupid) throws RemoteException {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCM_NOTIFY_LOGGING_COMPLETE)
                        .put(mClientID)
                        .put(backupid)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        try {
            if (sService != null) {
                sService.notifyLoggingComplete(mClientID, backupid);
            } else {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LFCM_NOTIFY_LOGGING_COMPLETE_ERROR)
                                .put(mClientID)
                                .put(backupid)
                                .make(), LogConstants.LOG_LEVEL_WARN);
            }
        } catch (RemoteException e) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LFCM_NOTIFY_LOGGING_COMPLETE_EXCEPTION)
                            .put(mClientID)
                            .put(backupid)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            e.printStackTrace();
            throw e;
        }
    }
}
