/*
 * @file      EmmaHelperTest.java
 * @brief     SiriusXM testing class file for EmmaHelper.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Handler;
import android.os.Message;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

/**
 * @brief SiriusXM testing class file for EmmaHelper.
 */
public class EmmaHelperTest {

    /**
     * Member variable for keeping the Handler instance
     */
    @Mock
    Handler mHandler;

    /**
     * Member variable for keeping the Message instance
     */
    @Mock
    Message message;

    /**
     * Member variable for keeping the EmmaHelper instance
     */
    @InjectMocks
    EmmaHelper emmaHelper;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test init.
     */
    @Test
    public void testInit() throws Exception {
        Whitebox.setInternalState(emmaHelper,"mHandler",mHandler);
        Whitebox.invokeMethod(emmaHelper,"addAndProcess",message);
        mHandler.handleMessage(message);
        emmaHelper.init();
    }

    /**
     * @brief Method to test sendMessages.
     */
    @Test
    public void testSendMessages() throws Exception {
        TestUtils.setFieldValue("mHandler", emmaHelper, mHandler);
        Message message = mock(Message.class);
        when(mHandler.obtainMessage()).thenReturn(message);
        emmaHelper.sendMessages(0);
    }

    /**
     * @brief Method to test addAndProcess.
     */
    @Test
    public void testAddAndProcess() throws Exception {
        Method method = EmmaHelper.class.getDeclaredMethod("addAndProcess",
                Message.class);
        method.setAccessible(true);
        method.invoke(emmaHelper, message);
    }

    /**
     * @brief Method to test logCurrentStatus.
     */
    @Test
    public void testLogCurrentStatus() throws Exception {
        Method method = EmmaHelper.class.getDeclaredMethod("logCurrentStatus");
        method.setAccessible(true);
        method.invoke(emmaHelper);
    }

    /**
     * @brief Method to test getString.
     */
    @Test
    public void testGetString() throws Exception {
        Method method = EmmaHelper.class.getDeclaredMethod("getString", int.class);
        method.setAccessible(true);
        method.invoke(emmaHelper,message.what);
    }

    /**
     * @brief Method to test process.
     */
    @Test
    public void testProcess() throws Exception {
        Method method = EmmaHelper.class.getDeclaredMethod("process");
        method.setAccessible(true);
        method.invoke(emmaHelper);
    }

    /**
     * @brief Method to test clearQueue.
     */
    @Test
    public void testclearQueue() {
        emmaHelper.clearQueue();
    }

}
