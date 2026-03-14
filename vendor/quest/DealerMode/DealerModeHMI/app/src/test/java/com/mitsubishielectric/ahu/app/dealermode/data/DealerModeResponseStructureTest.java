/**
 * @file       DealerModeResponseStructureTest.java
 * @brief      This file contains test implementation of DealerModeResponseStructure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */
package com.mitsubishielectric.ahu.app.dealermode.data;

import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @brief Test for DealerModeResponseStructureTest class.
 */
public class DealerModeResponseStructureTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote DATA VALUE FOUR.
     */
    public static final int DATA_VALUE_FOUR = 4;

    /**
     * variable to store mock object of DealerModeResponseStructure.
     */
    @InjectMocks
    DealerModeResponseStructure dealerModeResponseStructure;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test the getData method.
     */
    @Test
    public void test_getData() throws Exception {
        for (int i = DATA_VALUE_ZERO; i < DATA_VALUE_FOUR; i++) {
            String result = dealerModeResponseStructure.getData(i);

        }
    }

    /**
     * Method to test the getHwPartNumber method.
     */
    @Test
    public void test_getHwPartNumber() throws Exception {
        String result = dealerModeResponseStructure.getHwPartNumber();
        Assert.assertEquals(DealerModeServiceInterfaceConstants.INVALID_VALUE, result);
    }

    /**
     * Method to test the getSerialNumber method.
     */
    @Test
    public void test_getSerialNumber() throws Exception {
        String result = dealerModeResponseStructure.getSerialNumber();
        Assert.assertEquals(DealerModeServiceInterfaceConstants.INVALID_VALUE, result);
    }

    /**
     * Method to test the getEqVersion method.
     */
    @Test
    public void test_getEqVersion() throws Exception {
        String result = dealerModeResponseStructure.getEqVersion();
        Assert.assertEquals(DealerModeServiceInterfaceConstants.INVALID_VALUE, result);
    }

    /**
     * Method to test the setEqVersion method.
     */
    @Test
    public void test_setHwPartNumber() throws Exception {
        dealerModeResponseStructure.setHwPartNumber(DealerModeServiceInterfaceConstants.INVALID_VALUE);
        String result = dealerModeResponseStructure.getHwPartNumber();
        Assert.assertEquals("NA", result);
    }

    /**
     * Method to test the setSerialNumber method.
     */
    @Test
    public void test_setSerialNumber() throws Exception {
        dealerModeResponseStructure.setSerialNumber(DealerModeServiceInterfaceConstants.INVALID_VALUE);
        String result = dealerModeResponseStructure.getSerialNumber();
        Assert.assertEquals("NA", result);
    }

    /**
     * Method to test the SetEqVersion method.
     */
    @Test
    public void test_setEqVersion() throws Exception {
        dealerModeResponseStructure.setEqVersion(DealerModeServiceInterfaceConstants.INVALID_VALUE);
        String result = dealerModeResponseStructure.getEqVersion();
        Assert.assertEquals("NA", result);
    }
}

