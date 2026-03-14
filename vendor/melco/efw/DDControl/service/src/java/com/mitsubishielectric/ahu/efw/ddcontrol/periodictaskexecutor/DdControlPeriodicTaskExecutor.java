/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor;

import java.util.Objects;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * DdControlPeriodicTaskExecutor represent periodical executor of passed Runnable {@code task}
 * object with zero delay by passed period in milliseconds.
 *
 * @see IPeriodicalTaskExecutor
 * @see java.lang.Runnable
 */
public final class DdControlPeriodicTaskExecutor implements IPeriodicalTaskExecutor {
    private boolean mIsStarted;
    private final ScheduledThreadPoolExecutor mScheduledExecutorService;
    private ScheduledFuture mScheduledFuture;

    public DdControlPeriodicTaskExecutor(ScheduledThreadPoolExecutor scheduledExecutorService) {
        mScheduledExecutorService =
                Objects.requireNonNull(
                        scheduledExecutorService,
                        "DdControlPeriodicTaskExecutor: scheduledExecutorService parameter is null");
    }

    /**
     * Starts periodical triggering of passed Runnab le {@code task}.
     *
     * @param task Runnable object that gonna be triggered
     * @param periodMilliseconds Period in milliseconds in which will be triggered Runnable object
     * @return {@code true} if task execution never was fired before for this object; {@code false}
     *     if task execution was fired for this object.
     */
    @Override
    public boolean start(Runnable task, long periodMilliseconds) {
        if (mIsStarted) {
            return false;
        }
        mIsStarted = true;
        mScheduledFuture =
                mScheduledExecutorService.scheduleWithFixedDelay(
                        task, 0, periodMilliseconds, TimeUnit.MILLISECONDS);
        return true;
    }

    /**
     * Stops periodical triggering of passed Runnable {@code task}. Awaits end of passed Runnable
     * {@code task} execution {@link #start(Runnable, long)}.
     *
     * @return {@code false} if the task could not be cancelled, typically because it has already
     *     completed normally; {@code true} otherwise.
     * @see #start(Runnable, long)
     */
    @Override
    public boolean stop() {
        if (!mIsStarted) {
            return false;
        }
        /**
         * {@link java.util.concurrent.Future#cancel(boolean)} return true if cancellation is
         * succeed, it's means for us that our Runnable task is stopped so {@link #mIsStarted}
         * variable has to be set to false. Otherwise, it's mirrored action.
         */
        mIsStarted = !mScheduledFuture.cancel(false);
        return !mIsStarted;
    }
}
