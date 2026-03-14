/**
 * @file IpcPhoneServiceManagerEventHandlerTest.java
 * @brief This file contains implementation of IpcPhoneServiceManagerEventHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.os.Message;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class includes JUNIT testcase for IpcPhoneServiceManagerEventHandler
 *         and all its related methods
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
public class IpcPhoneServiceManagerEventHandlerTest {
    /**
     * WeakReference Instance of IpcPhoneServiceManager.
     */
    @Mock
    WeakReference<IpcPhoneServiceManager> mIpcPhoneServiceManagerWeakReference;
    /**
     * Instance of IpcPhoneServiceManager.
     */
    @Mock
    IpcPhoneServiceManager mIpcPhoneServiceManager;
    /**
     * Instance of IpcPhoneServiceManagerEventHandler.
     */
    @InjectMocks
    IpcPhoneServiceManagerEventHandler mIpcPhoneServiceManagerEventHandler;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        Field field = mIpcPhoneServiceManagerEventHandler.getClass().getDeclaredField("mIpcPhoneServiceManager");
        field.setAccessible(true);
        field.set(mIpcPhoneServiceManagerEventHandler, mIpcPhoneServiceManagerWeakReference);
    }

    /**
     * @brief Method to test handleMessage with null IpcPhoneServiceManager.
     */
    @Test
    public void test_handleMessage_withIpcPhoneServiceManagerNull() throws Exception {
        Message msg = new Message();
        msg.obj = new Object();
        msg.what = PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CLEAR_PHONE;
        mIpcPhoneServiceManagerEventHandler.handleMessage(msg);
    }

    /**
     * @brief Method to test handleMessage .
     */
    @Test
    public void test_handleMessage_withMessageTypeFullListCall() throws Exception {
        mIpcPhoneServiceManagerWeakReference = new WeakReference<>(mIpcPhoneServiceManager);
        Field field = mIpcPhoneServiceManagerEventHandler.getClass().getDeclaredField("mIpcPhoneServiceManager");
        field.setAccessible(true);
        field.set(mIpcPhoneServiceManagerEventHandler, mIpcPhoneServiceManagerWeakReference);

        int[] arr ={PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CLEAR_PHONE,
                PhoneServiceConstants.IpcManagerHandlerCallback.IPC_ON_CALL_STS_CLEAR_NOTIFICATION,
                PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_FULL_LIST_LAST_CALL,
                PhoneServiceConstants.IpcManagerHandlerCallback.IPC_BROWSING_UPDATE_ROW_FAVORITE, -1};

        for (int value : arr) {
            Message msg = new Message();
            msg.obj = new ConcurrentHashMap<>();
            msg.what = value;
            mIpcPhoneServiceManagerEventHandler.handleMessage(msg);
        }
    }

}
