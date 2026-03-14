/**
 * @file      ContactsHandlerTest.java
 * @brief     Test class for ContactsHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.app.Application;
import android.content.Context;
import android.os.Message;


import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import static junit.framework.Assert.assertNotNull;

/**
 * @brief This class used for testing the methods in ContactsHandler class.
 */
@RunWith(RobolectricTestRunner.class)
public class ContactsHandlerTest {

    /**
     * Instance of ContactsHandler class.
     */
    @Mock
    private ContactsHandler mContactsHandler;

    /**
     * Instance of ContactsHandler class.
     */
    @Mock
    private ContactsManager mContactsManager;

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of IDeviceServiceStatus interface.
     */
    @Mock
    private IDeviceManagerServiceStatus mIDeviceServiceStatus;

    /**
     * @brief Instance of message class.
     */
    @Mock
    private Message mMsg;

    /**
     * @brief Method that run before @Test method.
     *
     */
    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        mMsg = new Message();
        mContactsHandler = new ContactsHandler(mContactsManager);
    }

    /**
     * @brief Method used for testing handleMessage() with contacts change.
     *
     */
    @Test
    public void test_handleMessage_contactsChange() {
        mMsg.obj =  "content://com.android.contacts";
        mContactsHandler.handleMessage(mMsg);
        assertNotNull(mContactsHandler);
    }

    /**
     * @brief Method used for testing handleMessage() with provider change.
     *
     */
    @Test
    public void test_handleMessage_providerChange() {
        mMsg.obj =  "content://com.android.providerstatus";
        mContactsHandler.handleMessage(mMsg);
    }

}