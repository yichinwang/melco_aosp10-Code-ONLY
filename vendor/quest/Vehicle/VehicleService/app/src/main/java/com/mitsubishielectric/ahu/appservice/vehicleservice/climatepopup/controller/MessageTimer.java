/**
 * @file      MessageTimer.java
 * @brief     MessageTimer class to manage the timer schedule.
 * @see RequestQueueManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to run the timer for the given time on start method.
 */
public class MessageTimer {

    /**
     * Message id for the sending message.
     */
    private static final int MSG = 1;

    /**
     * Instance of the MessageTimer class.
     */
    private static MessageTimer sMessageTimer;

    /**
     * ITimerCallBack instance to provide callback.
     */
    private ITimerCallBack mTimerCallBack;

    /**
     * Final stop time for timer.
     */
    private long mStopTimeInFuture;

    /**
     * Boolean representing if the timer was cancelled
     */
    private boolean mCancelled = false;

    /**
     * @breif Method to hold current duration
     */
    private int mCurrentDuration;

    /**
     * String tag message.
     */
    private int mStatus;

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
                        mCurrentDuration = 0;
                        mTimerCallBack.onFinish(mStatus);
                    }

                } else {
                    long lastTickStart = SystemClock.elapsedRealtime();
                    if (mTimerCallBack != null) {
                        mTimerCallBack.onTick(millisLeft);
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
    private MessageTimer() {
    }

    /**
     * @brief Method to provide the class instance
     */
    public static MessageTimer getInstance() {
        synchronized (MessageTimer.class) {
            if (sMessageTimer == null) {
                sMessageTimer = new MessageTimer();
            }
        }
        return sMessageTimer;
    }

    /**
     * @brief Method to know that is timer is running.
     */
    public boolean isMessageTimerRunning() {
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
     * @breif Method to restart the timer.
     * @param status current status value to be updated.
     */
    public synchronized void reStart(int status) {
        if (isMessageTimerRunning()) {
            mStatus = status;
            mStopTimeInFuture = SystemClock.elapsedRealtime() + mCurrentDuration;
        } else {
            TraceLog.log(this.getClass().getName(), "Timer is not running");
        }
    }

    /**
     * @brief Method to start the countdown.
     */
    public synchronized void start(int duration, int status, ITimerCallBack callBack) {
        if (isMessageTimerRunning()) {
            return;
        }
        mStatus = status;
        mIsRunning = true;
        mTimerCallBack = callBack;
        mCurrentDuration = duration;
        mCancelled = false;
        if (duration <= 0) {
            mIsRunning = false;
            if (mTimerCallBack != null) {
                mTimerCallBack.onFinish(mStatus);
            }
        } else {
            mStopTimeInFuture = SystemClock.elapsedRealtime() + duration;
            mHandler.sendMessage(mHandler.obtainMessage(MSG));
        }
    }
}
