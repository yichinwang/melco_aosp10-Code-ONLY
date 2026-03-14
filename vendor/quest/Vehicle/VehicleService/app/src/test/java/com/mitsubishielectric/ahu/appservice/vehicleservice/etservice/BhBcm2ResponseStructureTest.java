/**
 * @file       BhBcm2ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for BhBcm2ResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Method;

/**
 * Test for BhBcm2ResponseStructure class.
 */
public class BhBcm2ResponseStructureTest {

    /**
     * Variable to store object of BhBcm2ResponseStructure
     */
    BhBcm2ResponseStructure bhBcm2ResponseStructure = new BhBcm2ResponseStructure();

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test setData
     */
    @Test
    public void testSetData() throws Exception {
        Method privateMethod = bhBcm2ResponseStructure.getClass().
                getDeclaredMethod("setData", byte[].class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(bhBcm2ResponseStructure, new byte[8]);
    }

    /**
     * @brief Method to test getExternalTemperatureCelsiusValue
     */
    @Test
    public void testGetExternalTemperatureCelsiusValue() throws Exception {
        bhBcm2ResponseStructure.setExternalTemperatureCelsiusValue(0);
        int result = bhBcm2ResponseStructure.getExternalTemperatureCelsiusValue();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getExternalTemperatureFahrenheitValue
     */
    @Test
    public void testGetExternalTemperatureFahrenheitValue() throws Exception {
        bhBcm2ResponseStructure.setExternalTemperatureFahrenheitValue(0);
        int result = bhBcm2ResponseStructure.getExternalTemperatureFahrenheitValue();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setExternalTemperatureCelsiusValue
     */
    @Test
    public void testSetExternalTemperatureCelsiusValue() throws Exception {
        bhBcm2ResponseStructure.setExternalTemperatureCelsiusValue(0);
    }

    /**
     * @brief Method to test setExternalTemperatureFahrenheitValue
     */
    @Test
    public void testSetExternalTemperatureFahrenheitValue() throws Exception {
        bhBcm2ResponseStructure.setExternalTemperatureFahrenheitValue(0);
    }
}
