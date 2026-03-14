/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

/**
 * Wrapper for a BlockingQueue that allows only polling of the queue
 *
 * @param <E> the type of elements held in BlockingQueue queue
 */
public class QueuePoller<E> {
    private final BiFunction<Integer, Integer, E> mPollFunction;
    private final DLog mDLog;

    public QueuePoller(BlockingQueue<E> queue, DLog dLog) {
        mPollFunction = (timeout, interruptedLogId) -> doPoll(queue, timeout, interruptedLogId);
        mDLog = dLog;
    }

    public E pollWithTimeout(int timeoutSeconds, int interruptedLogId) {
        return mPollFunction.apply(timeoutSeconds, interruptedLogId);
    }

    private E doPoll(BlockingQueue<E> queue, int timeoutSeconds, int interruptedLogId) {
        // wait for a response with timeout
        try {
            return queue.poll(timeoutSeconds, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            mDLog.w(interruptedLogId);
            // Restore interrupted state...
            Thread.currentThread().interrupt();
            return null;
        }

    }
}
