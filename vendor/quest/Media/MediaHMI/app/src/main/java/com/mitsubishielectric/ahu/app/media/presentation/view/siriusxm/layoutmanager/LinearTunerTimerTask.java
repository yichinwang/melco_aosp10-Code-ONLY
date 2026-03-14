/**
 * @file      LinearTunerTimerTask.java.
 * @brief     This file contains LinearTunerTimerTask implementation
 *            for fast scroll in LinearTuner.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Sandra.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.layoutmanager;

import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This is to fast scroll LinearTuner.
 *        - The linear tuner will smoothly scroll forward through the channels
 *          at 1 channel/250ms until the button is released.
 *        - If a user continues to long press for 2 seconds, the scrolling shall
 *          accelerate to 1 channel/200ms.
 *        - If a user continues to long press for over 4 seconds, the scrolling shall
 *          accelerate to 1 channel/150ms.
 */
public class LinearTunerTimerTask {

    /**
     * Constant value for 250 ms.
     */
    private static final int TIME_250 = MediaConstants.SxmLinearTunerTimer.TIME_250;

    /**
     * Constant value for 200 ms.
     */
    private static final int TIME_200 = MediaConstants.SxmLinearTunerTimer.TIME_200;

    /**
     * Constant value for 150 ms.
     */
    private static final int TIME_150 = MediaConstants.SxmLinearTunerTimer.TIME_150;

    /**
     * Variable to store Handler instance.
     */
    private Handler mHandler;

    /**
     * Variable to store Runnable instance.
     */
    private Runnable mRunnable;

    /**
     * Variable to store LinearTunerTimerCallback instance.
     */
    private LinearTunerTimerCallback mTimerCallback;

    /**
     * Variable to store instance of HandlerThread
     */
    private HandlerThread mHandlerThread;

    /**
     * Variable to store milliseconds.
     */
    private int mTimeInMillisCounter = MediaConstants.CONST_ZERO;

    /**
     * Variable to store channel tile acceleration.
     */
    private int mTrackCounter = TIME_250;

    /**
     * Variable to check if timer is stopped.
     */
    private boolean mIsCancel;

    /**
     * Variable to check if timer is started.
     */
    private boolean mIsStarted = false;

    /**
     * @brief LinearTunerTimerTask constructor.
     */
    public LinearTunerTimerTask() {
        // Start a thread in every seconds.
        // If millisecond <= 4, then sent 250ms callback to LinearTunerFragment.
        // If millisecond <=8, then sent 200ms callback.
        // If millisecond >=18, then sent 150ms callback.
        mHandlerThread = new HandlerThread(LinearTunerTimerTask.class.getName());
        mHandlerThread.start();
        mHandler = new Handler(mHandlerThread.getLooper());
        mRunnable = () -> {
            if (mIsCancel) {
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Cancelled Runnable");
                return;
            }
            if (mTrackCounter != TIME_150) {
                if (mTimeInMillisCounter == MediaConstants.CONST_EIGHT) {
                    mTrackCounter = TIME_200;
                } else if (mTimeInMillisCounter == MediaConstants.CONST_EIGHTEEN) {
                    mTrackCounter = TIME_150;
                } else {
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Equal to 150");
                }
            }
            mTimeInMillisCounter++;
            mHandler.postDelayed(mRunnable, mTrackCounter);
            callback();
        };
    }

    /**
     * @brief Method to sent callback to LinearTunerFragment.
     */
    private void callback() {
        if (mTimerCallback != null) {
            mTimerCallback.onCallback();
        }
    }

    /**
     * @brief Method to clear counters.
     */
    private void clearCounters() {
        mTrackCounter = TIME_250;
        mTimeInMillisCounter = MediaConstants.CONST_ZERO;
    }

    /**
     * @brief Method to initialize listener.
     * @param listener : Instance of LinearTunerTimerCallback.
     */
    public void init(LinearTunerTimerCallback listener) {
        mTimerCallback = listener;
        clearCounters();
    }

    /**
     * @brief Method to start the timer.
     */
    public void startTimer() {
        mIsStarted = true;
        mIsCancel = false;
        clearCounters();
        mHandler.post(mRunnable);
    }

    /**
     * @brief Method to stop timer.
     */
    public void stopTimer() {
        clearCounters();
        mIsCancel = true;
        if (mIsStarted) {
            mHandler.postDelayed(this::callback, TIME_150);
        }
        mIsStarted = false;
    }

    /**
     * @brief Method to quit handler thread.
     */
    public void quitTimer() {
        if (mHandlerThread != null) {
            mHandlerThread.quit();
            mHandlerThread = null;
        }
    }

    /**
     * @brief This interface is used to pass a callback to SiriusxmLinearTunerFragment for FastScroll.
     */
    public interface LinearTunerTimerCallback {

        /**
         * @brief When callback is received in Fragment ,then call the method on UI thread.
         */
        void onCallback();
    }
}