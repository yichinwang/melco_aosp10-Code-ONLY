/**
 * @file TimerManager.java
 * @brief TimerManager interface method for timer.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.hvaccommon;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class to run the TimerManager for the given time on start method.
 */
public class TimerManager {

    /**
     * Instance of the listener.
     */
    private ITimerHandler mListener;

    /**
     * Instance of the Time.
     */
    private int mTimeThreshold;

    /**
     * Instance of the map.
     */
    private ConcurrentHashMap<Integer, MessageTimer> mTimerCacheMap;

    /**
     * Default manager.
     */
    public TimerManager(int timeThreshold, ITimerHandler listener) {
        mListener = listener;
        mTimeThreshold = timeThreshold;
        mTimerCacheMap = new ConcurrentHashMap<>();
    }

    /**
     * @brief Method to provide is timer running.
     */
    public boolean isTimerRunning(int tag) {
        MessageTimer timer = get(tag);
        boolean isRunning;
        if (timer == null) {
            isRunning = false;
        } else {
            isRunning = timer.isMessageTimerRunning();
        }
        return isRunning;
    }

    /**
     * @brief Method to provide is timer running.
     */
    public void startTimer(int time, int tag) {
        if (!isTimerRunning(tag)) {
            MessageTimer timer = get(tag);
            if (timer == null) {
                MessageTimer tempTimer = new MessageTimer(tag);
                add(tag, tempTimer);
                tempTimer.start(time, mListener);
            } else {
                timer.start(time, mListener);
            }
        }
    }

    /**
     * @brief Method to provide is timer running.
     */
    public void startTimer(int tag) {
        if (!isTimerRunning(tag)) {
            MessageTimer timer = get(tag);
            if (timer == null) {
                MessageTimer tempTimer = new MessageTimer(tag);
                add(tag, tempTimer);
                tempTimer.start(mTimeThreshold, mListener);
            } else {
                timer.start(mTimeThreshold, mListener);
            }
        }
    }

    /**
     * @brief Method to provide is timer running.
     */
    public void cancel(int tag) {
        MessageTimer timer = get(tag);
        if (timer != null) {
            timer.cancel();
        }
    }

    /**
     * @breif Method to collect the required data from the Cache map
     *        whit proper pre-condition to handle the hash map issue.
     * @param key requested data key.
     * @return Current data value.
     */
    private synchronized MessageTimer get(Integer key) {
        MessageTimer timer = null;
        if (null != mTimerCacheMap && null != key
            && mTimerCacheMap.containsKey(key)) {
            timer = mTimerCacheMap.get(key);
        }
        return timer;
    }

    /**
     * @breif Method to put in data from the Cache map
     *        whit proper pre-condition to handle the hash map issue.
     * @param key requested data key.
     */
    private synchronized void add(Integer key, MessageTimer value) {
        if (null != mTimerCacheMap && null != key) {
            mTimerCacheMap.put(key, value);
        }
    }
}
