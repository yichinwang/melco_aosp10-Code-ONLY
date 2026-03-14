/**
 * @file       FcaAppInfoTest.java
 * @brief      This file contains test implementation of FcaAppInfo class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model;

import org.junit.Assert;
import org.junit.Test;

/**
 * @brief Test for FcaAppInfo class.
 */
public class FcaAppInfoTest {

    /**
     * variable to store object of FcaAppInfo.
     */
    FcaAppInfo fcaAppInfo = new FcaAppInfo();

    /**
     * @brief Method to test compareTo() method.
     */
    @Test
    public void testCompareTo() throws Exception {
        int result = fcaAppInfo.compareTo(null);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to test setActivityName() method.
     */
    @Test
    public void test_removeShortcut() throws Exception {
        fcaAppInfo.setActivityName("shortcutId");
    }

    /**
     * @brief Method to test getActivityName() method.
     */
    @Test
    public void test_getActivityName() throws Exception {
        fcaAppInfo.getActivityName();
    }

    /**
     * @brief Method to test setPackageName() method.
     */
    @Test
    public void test_setPackageName() throws Exception {
        fcaAppInfo.setPackageName("packageName");
    }

    /**
     * @brief Method to test getPackageName() method.
     */
    @Test
    public void test_getPackageName() throws Exception {
        fcaAppInfo.getPackageName();
    }

    /**
     * @brief Method to test setTabName() method.
     */
    @Test
    public void test_setTabName() throws Exception {
        fcaAppInfo.setTabName("tabName");
    }

    /**
     * @brief Method to test getTabName() method.
     */
    @Test
    public void test_getTabName() throws Exception {
        fcaAppInfo.getTabName();
    }

    /**
     * @brief Method to test setTabSeqNo() method.
     */
    @Test
    public void test_setTabSeqNo() throws Exception {
        fcaAppInfo.setTabSeqNo(2);
    }

    /**
     * @brief Method to test getTabSeqNo() method.
     */
    @Test
    public void test_getTabSeqNo() throws Exception {
        fcaAppInfo.getTabSeqNo();
    }
}

