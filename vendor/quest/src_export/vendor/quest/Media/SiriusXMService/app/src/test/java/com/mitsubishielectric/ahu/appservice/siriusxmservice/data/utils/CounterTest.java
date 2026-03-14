/*
 * @file      CounterTest.java
 * @brief     SiriusXM testing class file for Counter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import org.junit.Test;

/**
 * @brief SiriusXM testing class file for SportsServiceListener.
 */
public class CounterTest {

    /**
     * Member variable for keeping the Counter instance
     */
    Counter counter = new Counter(3);

    /**
     * @brief Method to test incrementCount.
     */
    @Test
    public void testIncrementCount() throws Exception {
        long result = counter.incrementCount();
    }

    /**
     * @brief Method to test resetCount.
     */
    @Test
    public void testResetCount() throws Exception {
        counter.resetCount();
    }
    /**
     * @brief Method to test resetCount.
     */
    @Test
    public void testResetCount_without_param() throws Exception {
        Counter counter = new Counter();
        counter.resetCount();
    }

    /**
     * @brief Method to test getCount.
     */
    @Test
    public void testGetCount() throws Exception {
        counter.getCount();
    }

    /**
     * @brief Method to test setCount.
     */
    @Test
    public void testSetCount() throws Exception {
        counter.setCount(5);
    }
    /**
     * @brief Method to test setTop.
     */
    @Test
    public void test_setTop() throws Exception {
        counter.setTop(5);
    }

    /**
     * @brief Method to test getTop.
     */
    @Test
    public void test_getTop() throws Exception {
        counter.getTop();
    }

    /**
     * @brief Method to test isLimitReached.
     */
    @Test
    public void test_isLimitReached() throws Exception {
        counter.isLimitReached();
    }
}

