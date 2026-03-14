/**
 * @file      ClimatePopUpConstant.java
 * @brief     This is constant class for comfort related pop up and handling from it.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @breif Class to provide the pop up constant.
 */
public class ClimatePopUpConstantTest {

    /**
     * Instance of the class.
     */
    @InjectMocks
    ClimatePopUpConstant climatePopUpConstant;

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_getInstance() throws Exception {
        int value = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        Assert.assertEquals(0, value);
    }
}
