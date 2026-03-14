/**
 * @file      ContactNumDetailsTest.java
 * @brief     Test class for ContactNumDetails class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekala K S
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;

/**
 * @brief This class is used for testing methods in ContactNumDetails class
 */
@RunWith(RobolectricTestRunner.class)
public class ContactNumDetailsTest {

    /**
     * Constants used for storing contact details.
     */
    private static final String PHONE_NUMBER = "999999999";
    private static final int PHONE_TYPE = 1;

    /**
     * Instance of ContactsData class.
     */
    private ContactNumber mContactNumber;

    /**
     * @brief Method used to initialize class object
     */
    @Before
    public void setUp() {
        mContactNumber = new ContactNumber();
    }

    /**
     * @brief Method used to check a phone number.
     */
    @Test
    public void test_getNumber() {
        mContactNumber.setNumber(PHONE_NUMBER);
        String expectedResult = mContactNumber.getNumber();
        assertEquals(expectedResult, PHONE_NUMBER);
    }

    /**
     * @brief Method used to check a phone number type
     */
    @Test
    public void test_getType() {
        mContactNumber.setType(PHONE_TYPE);
        int expectedResult = mContactNumber.getType();
        assertEquals(expectedResult, PHONE_TYPE);
    }
}