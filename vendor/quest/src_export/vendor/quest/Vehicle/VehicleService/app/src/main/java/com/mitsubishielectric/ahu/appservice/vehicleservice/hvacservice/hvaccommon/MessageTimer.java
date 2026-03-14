/**
 * @file      MessageTimer.java
 * @brief     MessageTimer class to manage the timer schedule.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.hvaccommon;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;

/**
 * @brief Class to run the timer for the given time on start method.
 */
class MessageTimer {

    /**
     * Message id for the sending message.
     */
    private static final int MSG = 102;

    /**
     * ITimerCallBack instance to provide callback.
     */
    private ITimerHandler mTimerCallBack;

    /**
     * Final stop time for timer.
     */
    private long mStopTimeInFuture;

    /**
     * Boolean representing if the timer was cancelled
     */
    private boolean mCancelled = false;

    /**
     * String tag message.
     */
    private int mTag;

    /**
     * Boolean representing timer running status.
     */
    private boolean mIsRunning = false;

    /**
     * @brief Instance for sending message queue data.
     */
    @SuppressLint("HandlerLeak")
    private Handler mHandler = new Handler(Looper.getMainLooper()) {

        @Override
        public void handleMessage(Message msg) {
            synchronized (MessageTimer.this) {
                if (mCancelled) {
                    return;
                }

                final long millisLeft = mStopTimeInFuture - SystemClock.elapsedRealtime();

                if (millisLeft <= 0) {
                    mIsRunning = false;
                    if (mTimerCallBack != null) {
                        mTimerCallBack.onFinish(mTag);
                    }

                } else {
                    long lastTickStart = SystemClock.elapsedRealtime();
                    if (mTimerCallBack != null) {
                        mTimerCallBack.onTick(millisLeft, mTag);
                    }

                    /**
                     * @brief take into account user's onTick taking time to execute
                     */
                    long lastTickDuration = SystemClock.elapsedRealtime() - lastTickStart;
                    long delay;

                    long mCountdownInterval = 1;
                    delay = mCountdownInterval - lastTickDuration;

                    /**
                     * @brief special case: user's onTick took more than interval to
                     *        complete, skip to next interval.
                     */
                    while (delay < 0) {
                        delay += mCountdownInterval;
                    }
                    sendMessageDelayed(obtainMessage(MSG), delay);
                }
            }
        }
    };

    /**
     * @brief Default constructor.
     */
    MessageTimer(int tag) {
        mTag = tag;
    }

    /**
     * @brief Method to know that is timer is running.
     */
    boolean isMessageTimerRunning() {
        return mIsRunning;
    }

    /**
     * @brief Cancel the countdown.
     */
    public synchronized void cancel() {
        mCancelled = true;
        mIsRunning = false;
        mHandler.removeMessages(MSG);
    }

    /**
     * @brief Method to start the countdown.
     */
    public synchronized void start(int duration, ITimerHandler callBack) {
        if (isMessageTimerRunning()) {
            return;
        }
        mIsRunning = true;
        mTimerCallBack = callBack;
        mCancelled = false;
        if (duration <= 0) {
            mIsRunning = false;
            if (mTimerCallBack != null) {
                mTimerCallBack.onFinish(mTag);
            }
        } else {
            mStopTimeInFuture = SystemClock.elapsedRealtime() + duration;
            mHandler.sendMessage(mHandler.obtainMessage(MSG));
        }
    }
}

