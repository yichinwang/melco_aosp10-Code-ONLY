/**
 * @file      ContactsObserverTest.java
 * @brief     Test class for ContactsObserver class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.app.Application;
import android.content.Context;
import android.net.Uri;
import android.os.Message;


import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsHandler;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsObserver;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;



import static junit.framework.Assert.assertNotNull;

/**
 * @brief This class used for testing the methods in ContactsObserver class.
 */
@RunWith(RobolectricTestRunner.class)
public class ContactsObserverTest {

    /**
     * Instance of ContactsObserver class.
     */
    @InjectMocks
    private ContactsObserver mContactsObserver;

    /**
     * Instance of ContactsManager
     */
    @Mock
    private ContactsManager mContactsManager;

    /**
     * @brief Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * @brief Instance of ContactsHandler class.
     */
    @Mock
    private ContactsHandler mContactsHandler;

    /**
     * Instance of IDeviceServiceStatus interface.
     */
    @Mock
    private IDeviceManagerServiceStatus mIDeviceServiceStatus;

    /**
     * Variable used for assigning the change value.
     */
    private boolean mSelfChange;

    /**
     * Instance of Message.
     */
    @Mock
    private Message mMsg;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        mContactsObserver = new ContactsObserver(mContactsHandler);
        mContactsHandler = new ContactsHandler(mContactsManager);
    }

    /**
     * @brief Method for testing onChange() method with change and Uri.
     */
    @Test
    public void test_onChange_withSelfChangeAndUri() {
        mSelfChange = true;
        Uri uri = Uri.parse("content://com.android.contacts/data?account_name=5C%3AF7%3AE6%3AA4%3A8C");
        mContactsObserver.onChange(mSelfChange, uri);
    }

    /**
     * @brief Method for testing onChange() method with change and Uri.
     */
    @Test
    public void test_onChange_withSelfChangeFalse() {
        mSelfChange = false;
        Uri uri = Uri.parse("content://com.android.contacts/data?account_name=5C%3AF7%3AE6%3AA4%3A8C");
        mContactsObserver.onChange(mSelfChange, uri);
    }

    /**
     * @brief Method for testing registerObserver() method with context.
     */
    @Test
    public void test_registerObserver_withContext() {
        mContactsObserver.registerObserver(mContext);
        assertNotNull(mContactsObserver);
    }

    /**
     * @brief Method for testing registerObserver() method with context as null.
     */
    @Test
    public void test_registerObserver_contextNull() {
        mContext = null;
        mContactsObserver.registerObserver(mContext);
        assertNotNull(mContactsObserver);
    }

    /**
     * @brief Method for testing registerObserver() method with context.
     */
    @Test
    public void test_unregisterObserver_withContext() {

        mContactsObserver.unregisterObserver(mContext);
        assertNotNull(mContactsObserver);

    }

    /**
     * @brief Method for testing unregisterObserver() method with context as null.
     */
    @Test
    public void test_unregisterObserver_contextNull() {
        mContext = null;
        mContactsObserver.unregisterObserver(mContext);
    }
}