/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ProfilePropertyChangeMonitor {
    private static final ProfilePropertyChangeMonitor INSTANCE =
            new ProfilePropertyChangeMonitor();

    // this constant corresponds to the similar one on PAS side
    // (but it is not exposed in the public library, so we have to define our own)
    private static final int PAS_PROPERTY_UPDATED_SUCCESSFULLY = 2;

    // represents an amount of time in seconds to wait for affected sub-modules count notification
    private static final int PAS_MODULE_COUNT_RESPONSE_TIMEOUT = 45;

    // represents an amount of time in seconds to wait for notifications from all sub-modules
    // after receiving an amount of affected sub-modules
    private static final int PAS_ALL_MODULE_RESULT_RESPONSE_TIMEOUT = 50;

    private final ReentrantLock mLock = new ReentrantLock();
    private final Condition mMonitoringStartedCv = mLock.newCondition();

    // stores the number of affected modules that is notified with "start" request.
    // this value is returned to a client upon completion of "waitForStartAndGetModuleCount"
    // request. (CountDownLatch.getCount() cannot be used because we cannot guarantee that
    // it is not decremented before the completion of "waitForStartAndGetModuleCount" request)
    private int mInitialModuleCount = 0;

    private CountDownLatch mModuleCountDownLatch = new CountDownLatch(0);
    private final AtomicBoolean mIsMonitorCancelled = new AtomicBoolean(false);
    private Future<Void> mCurrentMonitorTaskFuture = null;
    private AtomicBoolean mResultOfMonitoring = new AtomicBoolean(false);

    // it is an Early Loading Singleton
    private ProfilePropertyChangeMonitor() {}

    public static ProfilePropertyChangeMonitor getInstance() {
        return INSTANCE;
    }

    // checks whether there is an active monitoring for the result of the "set" request
    public boolean isMonitoringActive() {
        return mModuleCountDownLatch.getCount() > 0;
    }

    public void start(int moduleCount) {
        mLock.lock();
        try {
            // notify that the number of affected "Other Services" has been received.
            mInitialModuleCount = moduleCount;
            mMonitoringStartedCv.signalAll();

            cancelActiveMonitor();

            if (mInitialModuleCount > 0) {
                mModuleCountDownLatch = new CountDownLatch(mInitialModuleCount);
                mCurrentMonitorTaskFuture = Executors.newSingleThreadExecutor()
                        .submit(() -> processMonitorAsync(), null);
            }
        } finally {
            mLock.unlock();
        }
    }

    public void receiveProfileChange(int status) {
        mLock.lock();
        try {
            mResultOfMonitoring.compareAndSet(false, status == PAS_PROPERTY_UPDATED_SUCCESSFULLY);
            mModuleCountDownLatch.countDown();
        } finally {
            mLock.unlock();
        }
    }

    // this method blocks the executing thread until the "start" command is received
    // (or timeout is elapsed). Having determined "start" event, the number of affected
    // sub-modules is returned as a result (it is specified by "start" event).
    public int waitForStartAndGetModuleCount() {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_WAIT_FOR_START_AND_GET_MODULE_COUNT);
        int res = -1;

        mLock.lock();
        try {
            if (mMonitoringStartedCv.await(PAS_MODULE_COUNT_RESPONSE_TIMEOUT, TimeUnit.SECONDS)) {
                res = mInitialModuleCount;
            } else {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_CONDVAR_TIMEOUT);
            }
        } catch (InterruptedException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_INTERRUPTED_EXCEPTION,
                    "waitForStartAndGetModuleCount()");
            /**
             * We can get here only from a remote AIDL-call context, i.e., from here:
             * setConnectedProfileData (FcaProfileService)
             * This means this code is executed in a thread pool the platform maintains
             * inside our process. Therefore, as we do not control the entire call stack of the
             * interrupted thread, we should propagate this exception to the upper level.
             */
            Thread.currentThread().interrupt();
        } finally {
            mLock.unlock();
        }

        return res;
    }

    public void receiveProfileChangeError() {
        mLock.lock();
        try {
            // unblock setConnectedProfileData() thread that waits for
            // the number of affected "Other Services" in the scope of
            // waitForStartAndGetModuleCount()
            mInitialModuleCount = -1;
            mMonitoringStartedCv.signalAll();

            // cancel the monitoring mechanism if the notification about
            // an error is obtained after the initiation of this mechanism
            cancelActiveMonitor();
        } finally {
            mLock.unlock();
        }
    }

    private void cancelActiveMonitor() {
        // skip operation if no monitor task is active
        if (mModuleCountDownLatch.getCount() > 0) {
            // unblock the waiting thread and specify that it is cancelled
            mIsMonitorCancelled.compareAndSet(false, true);
            final long missingModuleCount = mModuleCountDownLatch.getCount();
            for (int i = 0; i < missingModuleCount; ++i) {
                mModuleCountDownLatch.countDown();
            }

            try {
                // wait for the completion of a thread before starting a new one
                mCurrentMonitorTaskFuture.get(PAS_MODULE_COUNT_RESPONSE_TIMEOUT, TimeUnit.SECONDS);
            } catch (InterruptedException|ExecutionException|TimeoutException e) {
                String logMsg = e.getMessage();
                if (logMsg == null) {
                    logMsg = "Exception:message is empty";
                }

                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_CANCEL_ACTIVE_MONITOR_EXCEPTION,
                        logMsg);

                if (e instanceof InterruptedException) {
                    /**
                     * We can get here only from a remote AIDL-call context.
                     * The entry points are following:
                     * setConnectedProfileData (FcaProfileService)
                     * notifyErrorStatus (PersonalAccountAdapter)
                     * notifyProfilePropertyChangeNotificationCount (PersonalAccountAdapter)
                     * This means this code is executed in a thread pool the platform maintains
                     * inside our process. Therefore, as we do not control the entire call stack
                     * of the interrupted thread, we should propagate this exception
                     * to the upper level.
                     */
                    Thread.currentThread().interrupt();
                }
            }

            // cancel task forcibly (has no effect if it has ended in a normal way)
            mCurrentMonitorTaskFuture.cancel(true);
        }

        // reset cancellation flag if it was set previously
        mIsMonitorCancelled.compareAndSet(true, false);
        // reset result of monitoring
        mResultOfMonitoring.compareAndSet(true, false);
    }

    private void processMonitorAsync() {
        MLog.i(FcaProfileServiceLog.FUNC_ID,
                FcaProfileServiceLog.LOG_ID_PROCESS_MONITOR_ASYNC);
        try {
            boolean res = mModuleCountDownLatch.await(
                    PAS_ALL_MODULE_RESULT_RESPONSE_TIMEOUT,
                    TimeUnit.SECONDS);

            /**
             * Notify 2ndPartyApps about profileDataChange only if:
             * 1) All required notifications have been received before timeout
             * 2) This task has not been cancelled by a new task (start())
             * 3) At least one notifications from PAS (receiveProfileChange())
             *    has successfull status (PAS_PROPERTY_UPDATED_SUCCESSFULLY).
             */
            if (res && !mIsMonitorCancelled.get() && mResultOfMonitoring.get()) {
                PersonalAccountAdapter.getInstance().notifyProfileDataChange();
            } else {
                MLog.w(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_PROFILE_DATA_CHANGE_REJECTED);
            }
        } catch (InterruptedException e) {
            MLog.w(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_INTERRUPTED_EXCEPTION,
                    "processMonitorAsync()");
            /**
             * This re-interrupt affects only a thread run by an Executor
             * created in the start() method.
             */
            Thread.currentThread().interrupt();
        }
    }
}
