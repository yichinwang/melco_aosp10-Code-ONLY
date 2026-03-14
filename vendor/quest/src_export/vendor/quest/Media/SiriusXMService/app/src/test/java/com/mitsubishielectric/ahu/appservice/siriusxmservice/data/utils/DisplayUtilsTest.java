/*
 * @file      DisplayUtilsTest.java
 * @brief     SiriusXM testing class file for DisplayUtils.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;

/**
 * @brief Junit Test class for DisplayUtils.
 */
public class DisplayUtilsTest {

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test isSeven.
     */
    @Test
    public void testIsSeven() throws Exception {
        boolean result = DisplayUtils.isSeven(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test isTenPointTwoFive.
     */
    @Test
    public void testIsTenPointTwoFive() throws Exception {
        boolean result = DisplayUtils.isTenPointTwoFive(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test isEightPointFour.
     */
    @Test
    public void testIsEightPointFour() throws Exception {
        boolean result = DisplayUtils.isEightPointFour(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test isTenPointOneP.
     */
    @Test
    public void testIsTenPointOneP() throws Exception {
        boolean result = DisplayUtils.isTenPointOneP(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test isTenPointOneL.
     */
    @Test
    public void testIsTenPointOneL() throws Exception {
        boolean result = DisplayUtils.isTenPointOneL(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test testgetTotalPresetCount.
     */
    @Test
    public void testgetTotalPresetCount() {
        DisplayUtils.getTotalPresetCount(null);
    }
}

