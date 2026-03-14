/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/**
 * File collection thread <br />
 * Notify each listener of the event and wait for the logging process to finish
 */
public class LogdogFileCollectionThread extends Thread {

    private static final int WATCHING_TIME_INTERVAL_FOR_FILE_COLLECTION_FINISHED  = 100;  // (msec)
    private boolean mIsActive = true;
    private boolean mIsCompleted = false;
    // Change the ID for each thread
    private final int mBackupid;

    private RemoteCallbackList<ILogdogFileCollectionNotificationListener> mListeners;

    /**
     * Whether complete
     * @return true: complete, false: no complete
     */
    public boolean isCompleted() {
        return mIsCompleted;
    }

    /**
     * Notification for normal complete
     */
    public void notifyComplete() {
        mIsCompleted = true;
        interrupt();
    }

    /**
     * Notification of stopping the thread.
     */
    public void notifyStop() {
        mIsActive = false;
        interrupt();
    }

    private int mNumListeners = 0;

    public int getNumListeners() {
        return mNumListeners;
    }
    /**
     * Constructor
     */
    public LogdogFileCollectionThread(RemoteCallbackList<ILogdogFileCollectionNotificationListener> listeners, int backupid) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCT_CONSTRUCTOR)
                        .put(backupid)
                        .make(), LogConstants.LOG_LEVEL_INFO);
        // clone listeners
        mListeners = new RemoteCallbackList<>();
        int count = listeners.beginBroadcast();
        try {
            for (int i = 0; i < count; ++i) {
                mListeners.register(listeners.getBroadcastItem(i),
                                    listeners.getBroadcastCookie(i));
            }
        } finally {
            listeners.finishBroadcast();
        }

        mBackupid = backupid;
    }

    @Override
    public void run() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCT_FILE_COLLECTION)
                        .put(mBackupid)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        if (mListeners != null) {
            // mListeners lock
            mNumListeners = mListeners.beginBroadcast();
            for (int i = 0; i < mNumListeners; i++) {
                try {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LFCT_ON_BACKUP_TRIGGERD)
                                    .put(mBackupid)
                                    .put(i)
                                    .put(mNumListeners)
                                    .make(), LogConstants.LOG_LEVEL_INFO);
                    ILogdogFileCollectionNotificationListener listener;
                    listener = mListeners.getBroadcastItem(i);
                    listener.onBackupTriggerd(mBackupid);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LFCT_ON_BACKUP_TRIGGERD_EXCEPTION)
                                    .put(mBackupid)
                                    .put(i)
                                    .put(mNumListeners)
                                    .make(), LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        }

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCT_FILE_COLLECTION_TRACE)
                        .put(mBackupid)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "Wait for the thread termination condition to be met.")
                        .make(), LogConstants.LOG_LEVEL_DEBUG);

        mListeners.kill();
        mListeners = null;

        // When file collection ends or timeout occurs, the thread ends.
        while(mIsActive && !mIsCompleted) {
            try {
                Thread.sleep(WATCHING_TIME_INTERVAL_FOR_FILE_COLLECTION_FINISHED);
            } catch(InterruptedException e) {
                // Thread has been interrupted
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LFCT_FILE_COLLECTION_INTERRUPTED)
                                .put(mBackupid)
                                .put(mIsActive)
                                .put(mIsCompleted)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, "Thread has been interrupted.")
                                .make(), LogConstants.LOG_LEVEL_INFO);
                Thread.currentThread().interrupt();
                break;
            }
        }

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LFCT_FILE_COLLECTION_COMPLETE)
                        .put(mBackupid)
                        .make(), LogConstants.LOG_LEVEL_INFO);
    }
}
