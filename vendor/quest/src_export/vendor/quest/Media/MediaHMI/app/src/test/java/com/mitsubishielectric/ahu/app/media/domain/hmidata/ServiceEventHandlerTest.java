/**
 * @file       ServiceEventHandlerTest.java
 * @brief      This file contains test implementation of ServiceEventHandler class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.os.Message;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

/**
 * @brief Test for ServiceEventHandler class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceEventHandler.class})

public class ServiceEventHandlerTest extends MediaBaseTest {

    /**
     * Variable to store object of ServiceEventHandler
     */
    ServiceEventHandler mMediaServiceEventHandler;

    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mMediaServiceEventManager;

    /**
     * Variable to store mock object of Message
     */
    @Mock
    Message msg;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        mMediaServiceEventHandler = new ServiceEventHandler(mMediaServiceEventManager);
    }

    /**
     * @brief Method to test handleMessage()
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_handleMessage() throws Exception {
        mMediaServiceEventHandler.handleMessage(msg);
        Field mServiceEventManagerField = mMediaServiceEventHandler.getClass().getDeclaredField("mServiceEventManager");
        mServiceEventManagerField.setAccessible(true);
        WeakReference<ServiceEventManager> srEvntMgr = (WeakReference) mServiceEventManagerField.get(mMediaServiceEventHandler);
        //TODO verify if notifyEvent is called from handleMessage
    }

    /**
     * @brief Method to test handleMessage() with null
     */
    @Test
    public void test_handleMessage_mediaServiceEventManager_null() {
        ServiceEventManager srEvntMgr = null;
        ServiceEventHandler srEvntHdlr = new ServiceEventHandler(srEvntMgr);
        srEvntHdlr.handleMessage(msg);
    }
}
