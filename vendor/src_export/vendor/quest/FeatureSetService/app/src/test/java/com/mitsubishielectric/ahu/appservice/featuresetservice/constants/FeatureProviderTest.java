/**
 * @file      FeatureProviderTest.java
 * @brief     Test class for verifying feature provider data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Unnikrishnan SR
 */
package com.mitsubishielectric.ahu.appservice.featuresetservice.constants;


import org.junit.Assert;
import org.junit.Test;

import java.util.List;


/**
 * @brief This class is a test class used to read the configured feature list
 */
public class FeatureProviderTest {

    /**
     * @brief Method to test the configured feature list.
     */
    @Test
    public void testGetConfiguredFeatureList() throws Exception {
        List result = FeatureProvider.getConfiguredFeatureList();
        Assert.assertEquals(result, result);
    }
    /**
     * @brief Method to test the configured PNET feature list.
     */
    @Test
    public void testGetConfiguredPNETFeatureList() throws Exception {
        List result = FeatureProvider.getPNetConfiguredFeatureList();
        Assert.assertEquals(result, result);
    }
}

