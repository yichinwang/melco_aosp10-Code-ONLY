/**
 * @file       BcmFd10ResponseStructureTest.java
 * @brief      This file contains the Junit test cases for BcmFd10ResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;

/**
 * Test for BcmFd10ResponseStructureTest class.
 */
public class BcmFd10ResponseStructureTest {

    /**
     * Variable to store object of BcmFd10ResponseStructure
     */
    BcmFd10ResponseStructure mBcmFd10ResponseStructure = new BcmFd10ResponseStructure();

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mBcmFd10ResponseStructure.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test setData.
     * @throws Exception : exception
     */
    @Test
    public void testSetData_if() throws Exception {
        Method privateMethod = mBcmFd10ResponseStructure.getClass().
                getDeclaredMethod("setData", byte[].class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mBcmFd10ResponseStructure, new byte[]{1,2,3,4});
    }

    @Test
    public void testSetData_elseIf() throws Exception {
        Util util = Mockito.mock(Util.class);
        Mockito.when(util.isPNetArchitecture()).thenReturn(false);
        Whitebox.setInternalState(mBcmFd10ResponseStructure,"mUtil",util);
        Method privateMethod = mBcmFd10ResponseStructure.getClass().
                getDeclaredMethod("setData", byte[].class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mBcmFd10ResponseStructure, new byte[]{1,2,3,4,5});
    }

    /**
     * @brief Method to test setData.
     * @throws Exception : exception
     */
    @Test
    public void testSetDataError() throws Exception {
        Method privateMethod = mBcmFd10ResponseStructure.getClass().
                getDeclaredMethod("setData", byte[].class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mBcmFd10ResponseStructure, new byte[0]);
    }

    /**
     * @brief Method to test getConvertedTemperatureValue.
     * @throws Exception : exception
     */
    @Test
    public void testGetConvertedTemperatureValue() throws Exception {
        Method privateMethod = mBcmFd10ResponseStructure.getClass().
                getDeclaredMethod("getConvertedTemperatureValue", byte.class, byte.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mBcmFd10ResponseStructure, (byte) 0, (byte) 0);
    }

    /**
     * @brief Method to test getExternalTemperatureCelsiusValue.
     * @throws Exception : exception
     */
    @Test
    public void testGetExternalTemperatureCelsiusValue() throws Exception {
        mBcmFd10ResponseStructure.setExternalTemperatureCelsiusValue(0);
        int result = mBcmFd10ResponseStructure.getExternalTemperatureCelsiusValue();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getExternalTemperatureFahrenheitValue.
     * @throws Exception : exception
     */
    @Test
    public void testGetExternalTemperatureFahrenheitValue() throws Exception {
        mBcmFd10ResponseStructure.setExternalTemperatureFahrenheitValue(0);
        int result = mBcmFd10ResponseStructure.getExternalTemperatureFahrenheitValue();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setExternalTemperatureCelsiusValue.
     * @throws Exception : exception
     */
    @Test
    public void testSetExternalTemperatureCelsiusValue() throws Exception {
        mBcmFd10ResponseStructure.setExternalTemperatureCelsiusValue(0);
    }

    /**
     * @brief Method to test setExternalTemperatureFahrenheitValue.
     * @throws Exception : exception
     */
    @Test
    public void testSetExternalTemperatureFahrenheitValue() throws Exception {
        mBcmFd10ResponseStructure.setExternalTemperatureFahrenheitValue(0);
    }

    /**
     * @brief Method to test checkFahrenheitRange.
     * @throws Exception : exception
     */
    @Test
    public void test_checkFahrenheitRange() throws Exception {
        setPrivateMethod("checkFahrenheitRange", float.class)
                .invoke(mBcmFd10ResponseStructure, -40);
    }

    /**
     * @brief Method to test checkFahrenheitRange with parameter 185.
     * @throws Exception : exception
     */
    @Test
    public void test_checkFahrenheitRange_elseCase() throws Exception {
        setPrivateMethod("checkFahrenheitRange", float.class)
                .invoke(mBcmFd10ResponseStructure, 185);
    }

    /**
     * @brief Method to test checkFahrenheitRange with default parameter.
     * @throws Exception : exception
     */
    @Test
    public void test_checkFahrenheitRange_defaultParameter() throws Exception {
        setPrivateMethod("checkFahrenheitRange", float.class)
                .invoke(mBcmFd10ResponseStructure, 1);
    }

    /**
     * @brief Method to test checkCelsiusRange.
     * @throws Exception : exception
     */
    @Test
    public void test_checkCelsiusRange() throws Exception {
        setPrivateMethod("checkCelsiusRange", float.class)
                .invoke(mBcmFd10ResponseStructure, -40);
    }

    /**
     * @brief Method to test checkCelsiusRange with parameter 85.
     * @throws Exception : exception
     */
    @Test
    public void test_checkCelsiusRange_elseCase() throws Exception {
        setPrivateMethod("checkCelsiusRange", float.class)
                .invoke(mBcmFd10ResponseStructure, 85);
    }

    /**
     * @brief Method to test checkCelsiusRange with default parameter.
     * @throws Exception : exception
     */
    @Test
    public void test_checkCelsiusRange_defaultParameter() throws Exception {
        setPrivateMethod("checkCelsiusRange", float.class)
                .invoke(mBcmFd10ResponseStructure, 1);
    }
}
