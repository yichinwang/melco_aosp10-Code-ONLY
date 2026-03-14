/**
 * @file        ContactsDataHandlerTest.java
 * @brief       Test class for ContactsDataHandler.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda T
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDataHandler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * @brief This class is used to test the ContactsDataHandler.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class ContactsDataHandlerTest {

    /**
     * String constant for device id
     */
    private String CONST_DEVICE_ID = "00:1A:05:0B";

    /**
     * Instance of ContactsHandler class.
     */
    @Mock
    ContactsDataHandler contactsDataHandler;

    /**
     * @brief Method that run before @Test method.
     *
     */
    @Before
    public void setUp() {
        contactsDataHandler = ContactsDataHandler.getInstance();
    }

    /**
     * @brief Test Method for setCachedContactList.
     */
    @Test
    public void test_setCachedContactList() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(0);
        contactEntries.add(contactEntry);
        contactsDataHandler.setCachedContactList(CONST_DEVICE_ID, contactEntries);
        assertEquals(1 ,contactsDataHandler.getCachedContactList(CONST_DEVICE_ID).size());

    }

    /**
     * @brief Test Method for getCachedContactList.
     */
    @Test
    public void test_getCachedContactList() {
        contactsDataHandler.getCachedContactList(CONST_DEVICE_ID);
    }

    /**
     * @brief Test Method for removeCachedContactList.
     */
    @Test
    public void test_removeCachedContactList() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        contactsDataHandler.setNewContactList(CONST_DEVICE_ID, contactEntries);
        contactsDataHandler.removeCachedContactList(CONST_DEVICE_ID);
        assertEquals(null,contactsDataHandler.getCachedContactList(CONST_DEVICE_ID));
    }

    /**
     * @brief Test Method for setNewContactList.
     */
    @Test
    public void test_setNewContactList() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(0);
        contactEntries.add(contactEntry);
        contactsDataHandler.setNewContactList(CONST_DEVICE_ID, contactEntries);
        assertEquals(1 ,contactsDataHandler.getNewContactList(CONST_DEVICE_ID).size());

    }

    /**
     * @brief Test Method for getNewContactList.
     */
    @Test
    public void test_getNewContactList() {
        contactsDataHandler.getNewContactList(CONST_DEVICE_ID);
    }


    /**
     * @brief Test Method for removeNewContactList.
     */
    @Test
    public void test_removeNewContactList() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        contactsDataHandler.setNewContactList(CONST_DEVICE_ID, contactEntries);
        contactsDataHandler.removeNewContactList(CONST_DEVICE_ID);
        assertEquals(null,contactsDataHandler.getNewContactList(CONST_DEVICE_ID));

    }

    /**
     * @brief Test Method for getContactHashCodeList.
     */
    @Test
    public void test_getContactHashCodeList() {
        List<ContactEntry> contactEntries = new ArrayList<>();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactId(0);
        contactEntries.add(new ContactEntry());
        assertEquals(contactEntry.hashCode(), contactsDataHandler
                .getContactHashCodeList(contactEntries).get(0).hashCode());


    }
}