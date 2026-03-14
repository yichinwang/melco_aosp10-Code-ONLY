/**
 * @file        UsbDetailsTest.java
 * @brief       This file contains the Junit test cases for UsbDetails class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

/**
 * @brief Class contains the JUnit test cases for UsbDetails class.
 * All the test cases for methods in the UsbDetails is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class UsbDetailsTest {

    /**
     * @brief Method to UsbDetails all object
     */
    private UsbDetails mUsbDetails;

    @Before
    public void setup() {
        mUsbDetails = new UsbDetails("101", "USB1:1001:ALT", "path");
    }

    /**
     * @brief Method to test get USB1 id.
     */
    @Test
    public void test_getUSBId() throws Exception {
        assertEquals("101", mUsbDetails.getUsbId());
    }

    /**
     * @brief Method to test get USB1 name.
     */
    @Test
    public void test_getUSBName() throws Exception {
        assertEquals("USB1:1001:ALT", mUsbDetails.getUsbName());
    }

    /**
     * @brief Method to test get USB1 RootPath.
     */
    @Test
    public void test_getUSBRootPath() throws Exception {
        assertEquals("path", mUsbDetails.getUsbRootPath());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mUsbDetails = null;
    }


}