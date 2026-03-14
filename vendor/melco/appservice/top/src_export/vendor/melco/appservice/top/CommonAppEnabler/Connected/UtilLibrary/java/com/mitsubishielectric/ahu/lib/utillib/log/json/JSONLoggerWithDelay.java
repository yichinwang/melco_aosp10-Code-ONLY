/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.log.json;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.log.json.JSONLogger;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Queue;

/*
 * In addition to the functionality of JSONLogger, it manages requests to LogdogCyclic
 * and executes logging commands with the given delay. As a result, it prevents
 * Logdog driver's buffer from being overflowed with input data by making
 * the input data stream extended in time.
 */
public class JSONLoggerWithDelay extends JSONLogger {

    private final Lock mPeriodicLoggingExecutorLock = new ReentrantLock();
    private final Queue<Runnable> mLogCommandsQueue = new ConcurrentLinkedQueue<>();
    private ScheduledExecutorService mPeriodicLoggingExecutor = null;

    private static final long INITIAL_DELAY_MS = 0;
    private static final long LOGGING_DELAY_MS_DEFAULT = 10;

    private final long mLoggingDelay;

    /**
     * It is the same to the constructor in JSONLogger class but delay parameter is added.
     *
     * @param delay a delay in milliseconds that is taken between requests to Logdog.
     */
    public JSONLoggerWithDelay(int funcId, int logMessageId,
            int exceptionLogMessageId, long delay) {
        super(funcId, logMessageId, exceptionLogMessageId);
        mLoggingDelay = delay;
    }

    public JSONLoggerWithDelay(int funcId, int logMessageId, int exceptionLogMessageId) {
        super(funcId, logMessageId, exceptionLogMessageId);
        mLoggingDelay = LOGGING_DELAY_MS_DEFAULT;
    }

    private final Runnable mLoggingTask = () -> {
        mPeriodicLoggingExecutorLock.lock();
        try {
            if (!mLogCommandsQueue.isEmpty()) {
                mLogCommandsQueue.poll().run();
            } else {
                // executor will not be shutdown until all pending tasks are executed
                mPeriodicLoggingExecutor.shutdown();
            }
        } finally {
            mPeriodicLoggingExecutorLock.unlock();
        }
    };

    @Override
    protected void logJsonAsync(String tag, Object value) {
        mPeriodicLoggingExecutorLock.lock();

        try {
            // when pool is shutdown, it means that it has completed all pending tasks
            if (mPeriodicLoggingExecutor == null || mPeriodicLoggingExecutor.isShutdown()) {
                mPeriodicLoggingExecutor =
                        Executors.newSingleThreadScheduledExecutor();
                mPeriodicLoggingExecutor.scheduleWithFixedDelay(mLoggingTask,
                        INITIAL_DELAY_MS, mLoggingDelay, TimeUnit.MILLISECONDS);
            }

            // this invocation will add to the logCommandsQueue all generated log commands
            logJsonRecursiveRoutine(tag, value);
        } finally {
            mPeriodicLoggingExecutorLock.unlock();
        }
    }

    @Override
    protected boolean doLog(String logMsg) {
        mLogCommandsQueue.offer(() -> super.doLog(logMsg));

        return true;
    }
}
