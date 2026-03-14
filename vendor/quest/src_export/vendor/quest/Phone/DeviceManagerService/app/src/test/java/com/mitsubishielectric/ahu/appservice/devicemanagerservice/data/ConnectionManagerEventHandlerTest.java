/**
 * @file        ConnectionManagerEventHandlerTest.java
 * @brief       This file is for JUNIT test cases of ConnectionManagerEventHandler
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.ConnectionManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.os.Message;

import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief This class is for JUNIT test cases of ConnectionManagerEventHandler
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class})
public class ConnectionManagerEventHandlerTest {

    /**
     * Instance of ConnectionManagerEventHandler.
     */

    ConnectionManagerEventHandler mConnectionManagerEventHandler;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Message.
     */
    @Mock
    Message mMessage;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of ConnectionManager.
     */
    @Mock
    ConnectionManager mConnectionManager1;

    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mConnectionManagerEventHandler = new ConnectionManagerEventHandler(mConnectionManager1);
    }

    /**
     * @brief Test case for handleMessage() with msg null
     */
    @Test
    public void test_handleMessage_msgNull() throws Exception {
        Message mMessage=new Message();
        mMessage.what=2;
        mConnectionManagerEventHandler.handleMessage(mMessage);
        mMessage.what=9;
        mConnectionManagerEventHandler.handleMessage(mMessage);

    }

    /**
     * @brief Test case for handleMessage()
     */
    @Test
    public void test_handleMessage() throws Exception {
        mIntent= new Intent();
        ConnectionManager connectionManager = Mockito.mock(ConnectionManager.class);
        WeakReference<ConnectionManager> mConnectionManager = new WeakReference<>(connectionManager);
        Field field = mConnectionManagerEventHandler.getClass().getDeclaredField("mConnectionManager");
        field.setAccessible(true);
        field.set(mConnectionManagerEventHandler,mConnectionManager);
        mConnectionManagerEventHandler.handleMessage(mMessage);
    }
}

