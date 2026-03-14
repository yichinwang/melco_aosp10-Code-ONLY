/**
 * @file        ContactNameTest.java
 * @brief       This class is used to test contact name information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;


import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;

/**
 * @brief This class is used to test the contact name information.
 */
@RunWith(MockitoJUnitRunner.class)
public class ContactNameTest {

    /**
     * Instance of ContactName.
     */
    private ContactName mContactName;

    /**
     * @brief Method used for initiating ContactName class.
     */
    @Before
    public void setUp() {
        mContactName = new ContactName();
    }

    /**
     * @brief Method used for test getDisplayName().
     */
    @Test
    public void test_getDisplayName() {
        mContactName.setDisplayName("ABC");
        assertEquals("ABC", mContactName.getDisplayName());
    }

    /**
     * @brief Method used for test setDisplayName() with value.
     */
    @Test
    public void test_setDisplayName_withValue() {
        mContactName.setDisplayName("DEF");
    }

    /**
     * @brief Method used for test setDisplayName() with value null.
     */
    @Test
    public void test_setDisplayName_withValueNull() {
        mContactName.setDisplayName(null);
    }

    /**
     * @brief Method used for test getGivenName().
     */
    @Test
    public void test_getGivenName() {
        mContactName.setGivenName("AA BB");
        assertEquals("AA BB", mContactName.getGivenName());
    }

    /**
     * @brief Method used for testing setGivenName().
     */
    @Test
    public void test_setGivenName() {
        mContactName.setGivenName("DDD");
    }

    /**
     * @brief Method used for testing getFamilyName() with value.
     */
    @Test
    public void test_getFamilyName_withValue() {
        mContactName.setFamilyName("AAA");
        assertEquals("AAA", mContactName.getFamilyName());
    }

    /**
     * @brief Method used for testing getFamilyName() with value as null.
     */
    @Test
    public void test_getFamilyName_withValueNull() {
        mContactName.setFamilyName(null);
        assertEquals("", mContactName.getFamilyName());
    }

    /**
     * @brief Method used for testing setFamilyName() with value.
     */
    @Test
    public void test_setFamilyName_withValue() {
        mContactName.setFamilyName("AAA");
    }

    /**
     * @brief Method used for testing setFamilyName() with value as null.
     */
    @Test
    public void test_setFamilyName_withValueNull() {
        mContactName.setFamilyName(null);
    }

    /**
     * @brief Method used for testing getMiddleName() with value.
     */
    @Test
    public void test_getMiddleName_withValue() {
        mContactName.setMiddleName("BBB");
        assertEquals("BBB", mContactName.getMiddleName());
    }

    /**
     * @brief Method used for testing getMiddleName() with value null.
     */
    @Test
    public void test_getMiddleName_withValueNull() {
        assertEquals(null, mContactName.getMiddleName());
    }

    /**
     * @brief Method used for testing setMiddleName() with value.
     */
    @Test
    public void test_setMiddleName_withValue() {
        mContactName.setMiddleName("CCCC");
    }

    /**
     * @brief Method used for testing setMiddleName() with value as null.
     */
    @Test
    public void test_setMiddleName_withValueNull() {
        mContactName.setMiddleName(null);
    }

    /**
     * @brief Method used for testing equals().
     */
    @Test
    public void test_equals() {
        Object object = new Object();
        assertEquals(false, mContactName.equals(object));
    }

    /**
     * @brief Method used for testing Equal().
     */

    @Test
    public void test_equals_objectNotNull() throws Exception {
        boolean result = mContactName.equals("object");
        Assert.assertNotEquals(true, result);
    }
    /**
     * @brief Method used for testing HashCode().
     */
    @Test
    public void test_hashCode() throws Exception {
        int result = mContactName.hashCode();
        Assert.assertEquals(0, result);
    }
    /**
     * @brief Method used for testing ToString().
     */
    @Test
    public void test_toString() throws Exception {
        String result = mContactName.toString();

    }
    /**
     * @brief Method used for testing DescribeContents().
     */
    @Test
    public void test_describeContents() throws Exception {
        int result = mContactName.describeContents();
        Assert.assertEquals(0, result);
    }

}