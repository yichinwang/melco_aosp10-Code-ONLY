/**
 * @file        HardKeyData.java
 * @brief       This class used to store properties of hardkeys.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Midhun Mohan
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

/**
 * @brief This class used to store properties of hardkeys.
 */
public class HardKeyData {

    /**
     * Variable to store key of hardkey
     */
    private int mKey;

    /**
     * Variable to store runnable proces of hardkey subscribe
     */
    private Runnable mRunnable;

    /**
     * Variable to store runnable proces of hardkey subscribe
     */
    private int mTask;

    /**
     * @brief constructor of class HardKeyData
     * @param key : key of hardkey.
     * @param runnable : runnable object of subscribe process.
     * @param task : variable to decide subscribe/unsubsribe.
     */
    public HardKeyData(int key, Runnable runnable, int task) {
        this.mKey = key;
        this.mRunnable = runnable;
        this.mTask = task;
    }

    /**
     * @brief Method to get key of hardkey
     * @return int: key of external hard key data
     */
    public int getKey() {
        return mKey;
    }

    /**
     * @brief Method for set key of hardkey
     * @param key :key of external hard key data
     */
    public void setKey(int key) {
        this.mKey = key;
    }

    /**
     * @brief Method to get runnable object of subscribe process
     * @return Runnable: runnabel of external hard key
     */
    public Runnable getRunnable() {
        return mRunnable;
    }

    /**
     * @brief Method for set runnable process of subscribe process
     * @param runnable : runnable object
     */
    public void setRunnable(Runnable runnable) {
        this.mRunnable = runnable;
    }

    /**
     * @brief Method to get task type.subscribe/unsubscribe
     * @return int: task type of the runnable process
     */
    public int getTask() {
        return mTask;
    }

    /**
     * @brief Method for set runnable process of subscribe process
     * @param task : task type of external input key
     */
    public void setTask(int task) {
        this.mTask = task;
    }

}
