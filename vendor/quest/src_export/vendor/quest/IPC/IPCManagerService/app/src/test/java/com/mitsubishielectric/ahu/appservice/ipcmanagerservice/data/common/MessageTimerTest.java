/**
 * @file       MessageTimerTest.java
 * @brief      Test class for MessageTimer.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import android.os.Looper;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the MessageTimer.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(Looper.class)
public class MessageTimerTest {

    MessageTimer mMessageTimer;

    /**
     * Variable to store instance of callBack.
     */
    @Mock
    ITimerCallBack callBack;

    /**
     * Variable to store instance of Looper.
     */
    @Mock
    Looper mLooper;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Looper.class);
        PowerMockito.when(Looper.getMainLooper()).thenReturn(mLooper);
        mMessageTimer = MessageTimer.getInstance();
    }

    /**
     * @brief Method to check the get instance.
     */
    @Test
    public void test_getInstance() throws Exception {
        Assert.assertNotNull(mMessageTimer);
    }

    /**
     * @brief Method to check the get isMessageTimerRunning.
     */
    @Test
    public void test_IsMessageRunning() {
        boolean isRunning = mMessageTimer.isMessageTimerRunning();
    }

    /**
     * @brief Method to check the cancel.
     */
    @Test
    public void test_cancelMethodCall() {
        mMessageTimer.cancel();
    }

    /**
     * @brief Method to check start method.
     */
    @Test
    public void test_startMethod() {
        MessageTimer result = MessageTimer.getInstance();
        result.start(20,1,callBack);
    }

}