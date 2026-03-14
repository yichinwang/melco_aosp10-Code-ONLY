/*
 * @file      Counter.java
 * @brief     This class contains a integer counter features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

/**
 * @brief This class contains a integer counter features.
 */
public class Counter {

    /**
     * Member variable for keeping the count.
     */
    private long mCount;

    /**
     * Member variable for keeping the highest value.
     */
    private long mTop;

    /**
     * @brief Constructor for the class
     */
    public Counter(long top) {
        mTop = top;
        mCount = 0;
    }

    /**
     * @brief Constructor for the class
     */
    public Counter() {
        mCount = 0;
    }

    /**
     * @brief This method is called to increment the counter.
     * @return mCount : The value after count is incremented.
     */
    public long incrementCount() {
        mCount++;
        return mCount;
    }

    /**
     * @brief  This method is called for getting the counter.
     * @return mCount : The integer containing the counter.
     */
    public long getCount() {
        return mCount;
    }

    /**
     * @brief This method is called for set the counter.
     * @param count : The integer containing the counter.
     */
    public void setCount(long count) {
        mCount = count;
    }

    /**
     * @brief This method is called for reset the counter.
     */
    public void resetCount() {
        mCount = 0;
    }

    /**
     * @brief  This method is called for getting the top value.
     * @return mTop : The integer containing the top value.
     */
    public long getTop() {
        return mTop;
    }

    /**
     * @brief This method is called for setting the top value.
     * @param top : The integer containing the top value.
     */
    public void setTop(long top) {
        mTop = top;
    }

    /**
     * @brief This method is called to check top value reached or not.
     * @return Boolean : The top value reached or not.
     */
    public boolean isLimitReached() {
        return mCount >= mTop;
    }
}
