/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.manualreset;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ILogSnapshotWriter;
import java.util.TimerTask;

/** Class which represents Timer Task and allows to request LogDog to acquire logs */
public final class TimerTaskLogAcquisition extends TimerTask {
    private final ILogSnapshotWriter mLogSnapshotWriter;
    private boolean mIsTaskFinished = false;

    TimerTaskLogAcquisition(ILogSnapshotWriter logSnapshotWriter) {
        mLogSnapshotWriter = logSnapshotWriter;
    }

    @Override
    public void run() {
        mLogSnapshotWriter.backupEventLog();
        mIsTaskFinished = true;
    }

    @Override
    public boolean cancel() {
        mIsTaskFinished = true;
        return super.cancel();
    }

    boolean isTaskFinished() {
        return mIsTaskFinished;
    }
}
