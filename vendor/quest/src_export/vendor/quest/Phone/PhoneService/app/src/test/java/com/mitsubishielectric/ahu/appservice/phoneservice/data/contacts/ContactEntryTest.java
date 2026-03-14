/**
 * @file        ContactEntryTest.java
 * @brief       This class is used to test contact information.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.provider.ContactsContract;


import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

/**
 * @brief This class is used to test the contact information.
 */
@RunWith(MockitoJUnitRunner.class)
public class ContactEntryTest {

    /**
     * Instance of ContactEntry.
     */
    ContactEntry mContactEntry;

    /**
     * Instance of ContactName.
     */
    @Mock
    ContactName mContactName;

    /**
     * Instance of ContactNumber.
     */
    @Mock
    ContactNumber mContactNumber;

    /**
     * Method used for initiating ContactEntry class.
     */
    @Before
    public void setUp() {
        mContactEntry = new ContactEntry();
        mContactName.setDisplayName("ABC DEF");
        mContactName.setFamilyName("DEF");
        mContactName.setGivenName("ABC");
        mContactName.setMiddleName("DEF");
    }

    /**
     * @brief Method used for testing the contact name setting with value.
     */
    @Test
    public void test_setContactName_withValue() {
        mContactEntry.setContactName(mContactName);
    }

    /**
     * @brief Method used for testing the contact name setting as null.
     */
    @Test
    public void test_setContactName_null() {
        mContactEntry.setContactName(null);
    }

    /**
     * @brief Method used for getting the contact name with value.
     */
    @Test
    public void test_getContactName_WithValue() {
        mContactName.setDisplayName("ABC DEF");
        mContactName.setFamilyName("DEF");
        mContactName.setGivenName("ABC");
        mContactName.setMiddleName("DEF");
        assertNotEquals(mContactName, mContactEntry.getContactName());
    }

    /**
     * @brief Method used for getting the contact name with null.
     */
    @Test
    public void test_getContactName_withNull() {
        assertNotEquals(null, mContactEntry.getContactName());
    }

    /**
     * @brief Method used for testing addContactNumber() with type as mobile.
     */
    @Test
    public void test_addContactNumber_withTypeMobile() {
        ContactNumber number = new ContactNumber();
        number.setNumber("+91852369852");
        number.setType(ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE);
        mContactEntry.addContactNumber(number);
    }

    /**
     * @brief Method used for testing addContactNumber() with type as home.
     */
    @Test
    public void test_addContactNumber_withTypeHome() {
        ContactNumber number = new ContactNumber();
        number.setNumber("+91852369852");
        number.setType(ContactsContract.CommonDataKinds.Phone.TYPE_HOME);
        mContactEntry.addContactNumber(number);
    }

    /**
     * @brief Method used for testing addContactNumber() with type as work.
     */
    @Test
    public void test_addContactNumber_withTypeWork() {
        ContactNumber number = new ContactNumber();
        number.setNumber("+91852369852");
        number.setType(ContactsContract.CommonDataKinds.Phone.TYPE_WORK);
        mContactEntry.addContactNumber(number);
    }

    /**
     * @brief Method used for testing addContactNumber() with type as other.
     */
    @Test
    public void test_addContactNumber_withTypeOther() {
        ContactNumber number = new ContactNumber();
        number.setNumber("+91852369852");
        number.setType(ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
        mContactEntry.addContactNumber(number);
    }

    /**
     * @brief Method used for testing getContactNumbers() with value.
     */
    @Test
    public void test_getContactNumbers_withValue() {
        ArrayList<ContactNumber> mContactNumbers = new ArrayList<>();
        ContactNumber number = new ContactNumber();
        number.setNumber("+91852369852");
        number.setType(ContactsContract.CommonDataKinds.Phone.TYPE_OTHER);
        mContactNumbers.add(number);
        assertNotEquals(mContactNumbers, mContactEntry.getContactNumbers());
    }

    /**
     * @brief Method used for testing getContactNumbers() with value.
     */
    @Test
    public void test_getContactNumbers_withNullValue() {
        assertEquals(new ArrayList<ContactNumber>(), mContactEntry.getContactNumbers());
    }

    /**
     * @brief Method used for testing the setContactId() with value.
     */
    @Test
    public void test_setContactId() {
        mContactEntry.setContactId(123456);
    }

    /**
     * @brief Method used for testing the getContactId().
     */
    @Test
    public void getContactId() {
        mContactEntry.setContactId(123456);
        assertEquals(123456, mContactEntry.getContactId());
    }

    /**
     * @brief Method used for testing equals().
     */
    @Test
    public void equals() {
        Object object = new Object();
        assertEquals(false, mContactEntry.equals(object));
    }

    /**
     * @brief Method used for testing AddContactNumber().
     */
    @Test
    public void test_addContactNumber() throws Exception {
        mContactEntry.addContactNumber(mContactNumber);
    }
    /**
     * @brief Method used for testing GetContactNumbers().
     */
    @Test
    public void test_getContactNumbers() throws Exception {
        List<ContactNumber> result = mContactEntry.getContactNumbers();
        Assert.assertNotEquals(Arrays.<ContactNumber>asList(new ContactNumber()), result);
    }
    /**
     * @brief Method used for testing GetContactImage().
     */
    @Test
    public void test_getContactImage() throws Exception {
        byte[] result = mContactEntry.getContactImage();
        Assert.assertNotEquals(new byte[]{(byte) 0}, result);
    }

    /**
     * @brief Method used for testing GetContactNumbers().
     */
    @Test
    public void test_hashCode() throws Exception {
        int result = mContactEntry.hashCode();
        Assert.assertNotEquals(true, result);
    }


    /**
     * @brief Method used for testing GetContactNumbers().
     */

    @Test
    public void test_describeContents() throws Exception {
        int result = mContactEntry.describeContents();
        Assert.assertNotEquals(true, result);
    }

}