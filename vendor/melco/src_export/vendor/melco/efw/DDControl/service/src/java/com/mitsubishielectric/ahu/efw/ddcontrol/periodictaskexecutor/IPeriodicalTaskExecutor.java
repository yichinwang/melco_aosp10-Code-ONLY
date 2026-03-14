/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor;

/**
 * IPeriodicalTaskExecutor represent periodical executor of passed Runnable {@code task} object with
 * zero delay by passed period in milliseconds.
 *
 * @see java.lang.Runnable
 */
public interface IPeriodicalTaskExecutor {
    /**
     * Starts periodical triggering of passed Runnable {@code task}.
     *
     * @param task Runnable object that gonna be triggered
     * @param periodMilliseconds Period in milliseconds in which will be triggered Runnable object
     * @return {@code true} if task execution never was fired before for this object; {@code false}
     *     if task execution was fired for this object.
     */
    boolean start(Runnable task, long periodMilliseconds);

    /**
     * Stops periodical triggering of passed Runnable {@code task}. Awaits end of passed Runnable
     * {@code task} execution {@link #start(Runnable, long)}.
     *
     * @return {@code false} if the task could not be cancelled, typically because it has already
     *     completed normally; {@code true} otherwise.
     * @see #start(Runnable, long)
     */
    boolean stop();
}
