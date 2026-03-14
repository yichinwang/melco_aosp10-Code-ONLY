/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.suspendtoram;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.rtn.RtnExecutor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.fca.uconnectservice.log.Const.DELIMITER_ARROW_RIGHT;

import android.content.Context;
import android.os.AsyncTask;

/**
 * A singleton used for operating
 * with the system state transition to or from STANDBY.
 */
public final class SuspendToRamController {

    /** An instance of this singleton. */
    private static final SuspendToRamController sInstance =
            new SuspendToRamController();

    /** Actual state of the system. */
    private AtomicReference<ESystemState> mCurrentSystemState =
            new AtomicReference<>(ESystemState.UNKNOWN);

    /** Previous state of the system. */
    private AtomicReference<ESystemState> mPreviousSystemState =
            new AtomicReference<>(ESystemState.UNKNOWN);

    /** Indicates whether restore process must be interrupted. */
    private AtomicBoolean mRestoreMustBeInterrupted =
            new AtomicBoolean(false);

    /** Indicates whether the restore resume should be done on the exit from STANDBY. */
    private AtomicBoolean mRestoreResumeScheduled =
            new AtomicBoolean(false);

    /** Indicates whether the restore is in progress. */
    private AtomicBoolean mRestoreIsInProgress =
            new AtomicBoolean(false);

    /** Indicates whether we were suspended. */
    private AtomicBoolean mIsSuspended = new AtomicBoolean(false);

    /** An instance of SystemStateListener to be registered in the ISM service. */
    private ISystemStateListener mSystemStateListener =
            new StrSystemStateListener();

    /**
     * Private constructor. Use {@link #getInstance()}
     * to operate with this singleton.
     */
    private SuspendToRamController() {

    }

    /**
     * Getter for this' singleton instance.
     * @return instance of this singleton
     */
    public static SuspendToRamController getInstance() {
        return sInstance;
    }

    /**
     * Returns a result of checking whether
     * the system is in the STANDBY state or not.
     * @return true if system in the STANDBY state, false otherwise.
     */
    public boolean isRestoreMustBeInterrupted() {
        return mRestoreMustBeInterrupted.get();
    }

    /**
     * Tells this class that restore was interrupted.
     * May launch the {@link com.fca.uconnectservice.suspendtoram.StrAppRestoreResumeTask}
     * or schedule the restore resume.
     * Supposed to be called from within RTN or Restore itself.
     */
    public void setRestoreWasInterrupted() {
        if (isStateOperational(mCurrentSystemState.get())) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_STR_RUN_RESUME_TASK);
            startRestoreResume();
        } else if (mCurrentSystemState.get() == ESystemState.STANDBY) {
            mRestoreResumeScheduled.set(true);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_STR_RESUME_SCHEDULED);
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_STR_WRONG_STATE_ON_RESTORE_INTERRUPTION,
                    mCurrentSystemState.toString());
        }
    }

    /**
     * Sets the {@link #mRestoreIsInProgress} to true.
     * Supposed to be called from within RTN or Restore itself.
     */
    public void setRestoreStarted() {
        mRestoreIsInProgress.set(true);
    }

    /**
     * Sets the {@link #mRestoreIsInProgress} to false.
     * Supposed to be called from within RTN or Restore itself.
     */
    public void setRestoreEnded() {
        mRestoreIsInProgress.set(false);
    }

    /**
     * Updates system state, suspends or resumes the AppRestore process,
     * sends SDTR(ON).
     * Suspends the AppRestore if it is being executed while the system enters STANDBY.
     * Resumes the AppRestore if it was previously scheduled in {@link #setRestoreWasInterrupted()}
     * and system exits STANDBY.
     * Sends SDTR(ON) after the system exits the STANDBY.
     * @param state system state received from ISM.
     */
    void updateCurrentSystemState(ESystemState state) {
        mPreviousSystemState.set(mCurrentSystemState.get());
        mCurrentSystemState.set(state);
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_STR_ON_SYSTEM_STATE_CHANGE,
                mPreviousSystemState.toString() +
                DELIMITER_ARROW_RIGHT +
                mCurrentSystemState.toString());
        if (isExitedFromSuspend()) {
            mIsSuspended.set(false);
            if (mRestoreResumeScheduled.compareAndSet(true, false)) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_STR_RUN_SCHEDULED_RESUME_TASK);
                startRestoreResume();
            } else if (mRestoreIsInProgress.get()) {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_STR_WAIT_FOR_RESTORE_INTERRUPT);
            } else {
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_STR_SEND_SDTR_ON);
                mRestoreMustBeInterrupted.set(false);
                sendShutDownRequestOn();
            }
        } else if (isEnteredSuspend()) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_STR_CANCEL_RTN_TASKS);
            mIsSuspended.set(true);
            mRestoreMustBeInterrupted.set(true);
            cancelAllRtnTasks();
        } else {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_STR_NO_ACTIONS_ON_STATE_CHANGE);
        }
    }

    /**
     * Getter for {@link #mSystemStateListener}
     * @return {@link #mSystemStateListener}
     */
    public ISystemStateListener getSystemStateListener() {
        return mSystemStateListener;
    }

    /**
     * Cancels all RTN tasks registered in {@link #mRtnTasks}
     * with {@link #regRtnTask(RtnTask)}
     */
    private void cancelAllRtnTasks() {
        RtnExecutor.getInstance().cancelAllRtns();
    }

    /**
     * Runs the {@link com.fca.uconnectservice.suspendtoram.StrAppRestoreResumeTask}
     * on the serial executor.
     */
    private void startRestoreResume() {
        StrAppRestoreResumeTask task = new StrAppRestoreResumeTask();
        task.executeOnExecutor(AsyncTask.SERIAL_EXECUTOR);
    }

    /**
     * Checks whether given state is operational or not.
     * @param state state to check.
     * @return true if state is operational, false otherwise.
     */
    private boolean isStateOperational(ESystemState state) {
        switch (state) {
            case FULL:
            case IDLE:
            case PARTIAL:
            case TIMED:
                return true;

            default:
                return false;
        }
    }

    /**
     * Checks whether the system has exited STANDBY or not.
     * Check is performed based on {@link #mPreviousSystemState} and
     * {@link #mCurrentSystemState}.
     * @return true if system has exited from suspended state.
     */
    private boolean isExitedFromSuspend() {
        if (mIsSuspended.get()) {
            if (isStateOperational(mCurrentSystemState.get())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether the system has entered STANDBY or not.
     * Check is performed based on {@link #mPreviousSystemState} and
     * {@link #mCurrentSystemState}.
     * @return true if system has entered the suspended state.
     */
    private boolean isEnteredSuspend() {
        if (mCurrentSystemState.get() == ESystemState.STANDBY) {
            boolean prevNotBench =
                    mPreviousSystemState.get() != ESystemState.BENCH;
            boolean prevNotSleep =
                    mPreviousSystemState.get() != ESystemState.SLEEP;
            boolean prevNotStandby =
                    mPreviousSystemState.get() != ESystemState.STANDBY;
            if (prevNotBench && prevNotSleep && prevNotStandby) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sends SDTR(ON)
     */
    void sendShutDownRequestOn() {
        Context context = AppManagerService.getContext();
        new InfortaimentStateManager().sendShutDownRequestOn(context);
    }

    /**
     * Resets the {@link #mRestoreMustBeInterrupted} to false.
     */
    void resetRestoreMustBeInterrupted() {
        mRestoreMustBeInterrupted.set(false);
    }

}
