/**
 * @file      ContactDataTest.java
 * @brief     Test class for ContactData class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekala K S
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * @brief This class is used for testing methods in ContactData class
 */
@RunWith(MockitoJUnitRunner.class)
public class ContactDataTest {

    /**
     * Instance of ContactsData class.
     */
    private ContactEntry mContactEntry;

    /**
     * Constants used for storing contact details.
     */
    private static final String FIRST_NAME = "Test";
    private static final String DISPLAY_NAME = "TestUser";
    private static final String PHONE_NUMBER = "999999999";
    private static final int PHONE_TYPE = 1;
    private static final int INITIAL_VALUE = 0;
    private static final int INVALID_DATA = -1;
    private static final int MAX_CONTACT_NUM = 6;


    /**
     * @brief Method used to initialize class object
     */
    @Before
    public void setUp() {
        mContactEntry = new ContactEntry();
    }

    /**
     * @brief Method is used to check getContactName().
     */
    @Test
    public void test_getContactName() {
        ContactName contactName=new ContactName();
        contactName.setGivenName("Test");
        mContactEntry.setContactName(contactName);
        String expectedResult = mContactEntry.getContactName().getGivenName();
        assertEquals(expectedResult, FIRST_NAME);
    }

    /**
     * @brief Method is used to check setContactName().
     */
    @Test
    public void test_setContactName() {
        ContactName contactName = new ContactName();
        mContactEntry.setContactName(contactName);
    }

    /**
     * @brief Method is used to check getContactHashCode().
     */
    @Test
    public void test_getContactHashCode() {
       mContactEntry.getContactHashCode();
    }

    /**
     * @brief Method is used to check setContactHashCode().
     */
    @Test
    public void test_setContactHashCode() {
        mContactEntry.setContactHashCode(12);
    }

    /**
     * @brief Method is used to check getContactId.
     */
    @Test
    public void test_getContactId() {
        mContactEntry.getContactId();
    }

    /**
     * @brief Method is used to check setContactId.
     */
    @Test
    public void test_setContactId() {
        mContactEntry.setContactId(123);
    }

    /**
     * @brief Method is used to check the ensure ContactNumDetails class is not null.
     */
    @Test
    public void test_contactNumber_notNull() {
        ContactNumber contactNumber = new ContactNumber();
        assertNotNull(contactNumber);
        mContactEntry.addContactNumber(contactNumber);
    }

    /**
     * @brief Method is used to check more than one contact numbers
     * properly added in ContactNumDetails class.
     */
    @Test
    public void test_contactNumber_moreThanOneNumber() {
        for (int i = INITIAL_VALUE; i < MAX_CONTACT_NUM ; i++) {
            ContactNumber contactNumber
                    = new ContactNumber();
            assertNotNull(contactNumber);
            mContactEntry.addContactNumber(contactNumber);
        }
        assertEquals(mContactEntry.getContactNumbers().size(), 1);
    }

    /**
     * @brief Method is used to ensure null values properly handled in ContactNumDetails class.
     * class.
     */
    @Test
    public void test_contactNumber_contactNumberNullValue() {
        for (int i = INITIAL_VALUE; i < MAX_CONTACT_NUM ; i++) {
            ContactNumber contactNumber = new ContactNumber();
            assertNotNull(contactNumber);
            mContactEntry.addContactNumber(contactNumber);
        }
        assertNotEquals(INITIAL_VALUE, mContactEntry.getContactNumbers().size());

    }

    /**
     * @brief Method is used to check ContactNumDetails object.
     */
    @Test
    public void test_contactNumber_null() {
        ContactNumber contactNumber = null;
        assertNull(contactNumber);
        mContactEntry.addContactNumber(contactNumber);
    }
}