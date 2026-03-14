/**
 * @file       Climate1ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for Climate1ResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Test;

/**
 * Test for Climate1ResponseStructure class.
 */
public class Climate1ResponseStructureTest {

    /**
     * Variable to store object of Climate1ResponseStructure
     */
    Climate1ResponseStructure climate1ResponseStructure =
            new Climate1ResponseStructure();

    /**
     * @brief Method to test getMaxDefrost
     */
    @Test
    public void testGetMaxDefrost() throws Exception {
        climate1ResponseStructure.setMaxDefrost((byte) 1f);
        byte result = climate1ResponseStructure.getMaxDefrost();
        Assert.assertEquals((byte) 1f, result);
    }

    /**
     * @brief Method to test setMaxDefrost
     */
    @Test
    public void testSetMaxDefrost() throws Exception {
        climate1ResponseStructure.setMaxDefrost((byte) 0);
    }
}
