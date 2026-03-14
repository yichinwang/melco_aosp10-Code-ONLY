/**
 * @file        ContactNumberTest.java
 * @brief       This class is used to test contact number information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.provider.ContactsContract;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;

/**
 * @brief This class is used to test the contact number information.
 */
@RunWith(MockitoJUnitRunner.class)
public class ContactNumberTest {

    /**
     * Instance of ContactNumber.
     */
    private ContactNumber mContactNumber;

    /**
     * @brief Method used for initiating ContactNumber class.
     */
    @Before
    public void setUp() {
        mContactNumber = new ContactNumber();
    }

    /**
     * @brief Method used for testing getType() with type as mobile.
     */
    @Test
    public void test_getType_withMobile() {
        mContactNumber.setType(ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);
        assertEquals(ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE, mContactNumber.getType());

    }

    /**
     * @brief Method used for testing getType() with type as home.
     */
    @Test
    public void test_getType_withHome() {
        mContactNumber.setType(ContactsContract.CommonDataKinds.Phone.TYPE_HOME);
        assertEquals(ContactsContract.CommonDataKinds.Phone.TYPE_HOME, mContactNumber.getType());
    }

    /**
     * @brief Method used for testing getType() with type as work.
     */
    @Test
    public void test_getType_withWork() {
        mContactNumber.setType(ContactsContract.CommonDataKinds.Phone.TYPE_WORK);
        assertEquals(ContactsContract.CommonDataKinds.Phone.TYPE_WORK, mContactNumber.getType());
    }

    /**
     * @brief Method used for testing getType() with type as other.
     */
    @Test
    public void test_getType_withOther() {
        mContactNumber.setType(ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
        assertEquals(ContactsContract.CommonDataKinds.Phone.TYPE_OTHER, mContactNumber.getType());
    }

    /**
     * @brief Method used for testing setType().
     */
    @Test
    public void test_setType() {
        mContactNumber.setType(ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
    }

    /**
     * @brief Method used for testing getNumber() with value.
     */
    @Test
    public void test_getNumber_withValue() {
        mContactNumber.setNumber("123");
        assertEquals("123", mContactNumber.getNumber());
    }

    /**
     * @brief Method used for testing getNumber() with value as null.
     */
    @Test
    public void test_getNumber_withNull() {
        assertEquals(null, mContactNumber.getNumber());
    }

    /**
     * @brief Method used for testing setNumber().
     */
    @Test
    public void test_setNumber() {
        mContactNumber.setNumber("+91925635686");
    }

    /**
     * @brief Method used for testing equals().
     */
    @Test
    public void test_equals_objectNull() {
        Object object = new Object();
        assertEquals(false, mContactNumber.equals(object));
    }

    /**
     * @brief Method used for testing equals().
     */
    @Test
    public void test_equals() throws Exception {
        boolean result = mContactNumber.equals("object");
        Assert.assertNotEquals(true, result);
    }
    /**
     * @brief Method used for testing ToString().
     */

    @Test
    public void test_toString() throws Exception {
        String result = mContactNumber.toString();
        Assert.assertNotNull(result);

    }
}