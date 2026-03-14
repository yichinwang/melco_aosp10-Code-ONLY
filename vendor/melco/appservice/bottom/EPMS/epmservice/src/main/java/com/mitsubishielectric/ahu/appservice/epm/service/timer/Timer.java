/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.timer;

import java.util.Objects;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/** Timer notifies a listener with ITimerEventListener events */
public final class Timer implements ITimer {
    private final long mTimeout;
    private final TimeUnit mTimeUnit;
    private final ITimerEventListener mListener;
    private final ScheduledExecutorService mExecutor;
    private ScheduledFuture<?> mScheduledFuture;

    /**
     * Constructor
     *
     * @param timeout delay after which a listener will be notified about onTimeout event
     * @param timeUnit timeout delay unit
     * @param executor scheduled executor
     * @param timerEventListener timer events listener
     */
    public Timer(
            long timeout,
            TimeUnit timeUnit,
            ScheduledExecutorService executor,
            ITimerEventListener timerEventListener) {
        mTimeout = timeout;
        mTimeUnit = Objects.requireNonNull(timeUnit, "EPMS. Timer: TimeUnit must not be null");
        mExecutor =
                Objects.requireNonNull(
                        executor, "EPMS. Timer: ScheduledExecutorService must not be null");
        mListener =
                Objects.requireNonNull(
                        timerEventListener, "EPMS. Timer: TimerEventListener must not be null");
        mScheduledFuture = null;
    }

    /**
     * Start timer. Schedules a timeout interval after which a listener will be notified about
     * onTimeout event.
     */
    @Override
    public synchronized void start() {
        if (mScheduledFuture == null || mScheduledFuture.isDone()) {
            mScheduledFuture = mExecutor.schedule(mListener::onTimeout, mTimeout, mTimeUnit);
        }
    }

    /**
     * Restart timer. A listener will not be notified about onTimeout event if timer is restarted
     * before its timeout exceeded. Schedules a new timeout interval.
     */
    @Override
    public synchronized void reset() {
        stop();
        start();
    }

    /**
     * Stop timer. A listener will not be notified about onTimeout event if timer is stopped before
     * its timeout exceeded.
     */
    @Override
    public synchronized void stop() {
        if (mScheduledFuture != null && !mScheduledFuture.isDone()) {
            mScheduledFuture.cancel(true);
        }
    }
}
