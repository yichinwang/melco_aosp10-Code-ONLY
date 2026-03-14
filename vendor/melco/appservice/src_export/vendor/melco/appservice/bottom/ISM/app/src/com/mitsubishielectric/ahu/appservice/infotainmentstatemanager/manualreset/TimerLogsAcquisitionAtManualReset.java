/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.manualreset;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TLAMR_RESET_TIMER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TLAMR_START_TIMER;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ILogSnapshotWriter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.EPowerKeyOnPressEvent;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.IPowerKeyPressEventListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.Timer;

/** Class is responsible to acquire logs at manual reset after specified timeout */
public class TimerLogsAcquisitionAtManualReset implements IPowerKeyPressEventListener {
    private static final long DELAY = 8000;
    private final Timer mTimer;
    private TimerTaskLogAcquisition mTimerTaskLogAcquisition;
    private final ILogSnapshotWriter mLogSnapshotWriter;

    public TimerLogsAcquisitionAtManualReset(ILogSnapshotWriter logSnapshotWriter) {
        mLogSnapshotWriter =
                Objects.requireNonNull(
                        logSnapshotWriter,
                        "ISM. TimerLogsAcquisitionAtManualReset: logSnapshotWriter is NULL");
        mTimer = new Timer();
    }

    @Override
    public synchronized void onPowerOnKeyPressEvent(EPowerKeyOnPressEvent event) {
        if (event == EPowerKeyOnPressEvent.PRESSED) {
            startTimer();
        } else {
            resetTimer();
        }
    }

    private void startTimer() {
        MLog.i(ISM_FUNCTION_ID, TLAMR_START_TIMER);

        mTimerTaskLogAcquisition = new TimerTaskLogAcquisition(mLogSnapshotWriter);
        mTimer.schedule(mTimerTaskLogAcquisition, DELAY);
    }

    private void resetTimer() {
        final boolean resetCondition =
                mTimerTaskLogAcquisition != null && !mTimerTaskLogAcquisition.isTaskFinished();

        if (resetCondition) {
            MLog.i(ISM_FUNCTION_ID, TLAMR_RESET_TIMER);

            mTimerTaskLogAcquisition.cancel();
            mTimer.purge();
        }
    }
}
