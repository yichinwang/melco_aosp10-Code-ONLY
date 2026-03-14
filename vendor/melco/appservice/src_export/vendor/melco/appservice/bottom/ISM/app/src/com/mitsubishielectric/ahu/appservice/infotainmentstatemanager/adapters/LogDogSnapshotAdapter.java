/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOGDOG_REQUEST_SNAPSHOT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOGDOG_SNAPSHOT_ADP_BACKUP_EVENT_LOG;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOGDOG_SNAPSHOT_ADP_REM_EXC;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;
import java.util.Objects;

/** This class requests Snapshot Log acquisition to LogDogService */
public class LogDogSnapshotAdapter implements ILogSnapshotWriter {
    private LogdogLogRequestManager mLogdogLogRequestManager;

    public LogDogSnapshotAdapter(LogdogLogRequestManager logRequestManager) {
        mLogdogLogRequestManager =
                Objects.requireNonNull(
                        logRequestManager,
                        "ISM: LogDogSnapshotAdapter. LogdogLogRequestManager is null");
    }

    @Override
    public void doSnapshot(String tag) {
        try {
            MLog.i(ISM_FUNCTION_ID, LOGDOG_REQUEST_SNAPSHOT);
            mLogdogLogRequestManager.requestSnapshotLog(
                    LogdogConstants.OUTPUT_KIND_STANDARD,
                    LogdogConstants.PRIORITY_RESET,
                    false,
                    tag);
        } catch (RemoteException e) {
            logException(LOGDOG_SNAPSHOT_ADP_REM_EXC, e);
        }
    }

    @Override
    public void backupEventLog() {
        MLog.i(ISM_FUNCTION_ID, LOGDOG_SNAPSHOT_ADP_BACKUP_EVENT_LOG);

        try {
            mLogdogLogRequestManager.backupEventLog();
        } catch (RemoteException e) {
            logException(LOGDOG_SNAPSHOT_ADP_REM_EXC, e);
        }
    }
}
