package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Limits the rate of calling some Runnable object
 * If call() method is called multiple times with intervals less than delayMillis parameter,
 * the actual callback object is called once, in delayMillis milliseconds after the last call().
 */

public class CallbackRateLimiter {
    private final Runnable mCallback;
    private final int mDelay;
    private final Timer mTimer = new Timer();
    private TimerTask mTask;

    /**
     * Creates the call rate limiter
     *
     * @param delayMillis limiting delay in ms
     * @param callback callback object
     */

    public CallbackRateLimiter(int delayMillis, Runnable callback) {
        DLog.getInstanceForAudModeSrv().d(DLog.LOG_ID_AUDIOMODESERVICE_2201);
        mDelay = delayMillis;
        mCallback = callback;
    }

    /**
     * Request a call. Actual call will occur after the timeout, if no further request arrive.
     */

    public synchronized void call() {
        DLog.getInstanceForAudModeSrv().d(DLog.LOG_ID_AUDIOMODESERVICE_2202);
        if (mTask != null)
            mTask.cancel();

        mTask = new TimerTask() {
            @Override
            public void run() {
                doRun();
            }
        };
        mTimer.schedule(mTask, mDelay);
    }

    private synchronized void doRun() {
        DLog.getInstanceForAudModeSrv().d(DLog.LOG_ID_AUDIOMODESERVICE_2203);
        mCallback.run();
    }
}
