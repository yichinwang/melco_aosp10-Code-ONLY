/**
 * @file        NotifyMediaListenerTest.java.java
 * @brief       This file contains the Junit test cases for NotifyMediaListenerTest.java class.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import junit.framework.TestCase;

import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyMedia;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)

public class NotifyMediaListenerTest {

    /**
     * Instance of NotifyMediaListener.
     */
    @InjectMocks
    NotifyMediaListener mNotifyMediaListener;

    /**
     * Instance of NotifySiriStatusListener.
     */
    @Mock
    MediaPhoneServiceManager.NotifySiriStatusListener mSiriStatusListener;

    /**
     * @brief Method to setup test
     */
    @Before
    public void setUp() throws Exception {
        mNotifyMediaListener = new NotifyMediaListener(mock(MediaPhoneServiceManager.NotifySiriStatusListener.class));
        Whitebox.setInternalState(mNotifyMediaListener, "mSiriStatusListener", mSiriStatusListener);
    }

    /**
     * @brief Testcase for test_notifyPhoneDataDownloadStateChanged method
     */
    @Test
    public void test_notifyPhoneDataDownloadStateChanged() throws Exception {
        mNotifyMediaListener.notifyPhoneDataDownloadStateChanged("", 1);
    }

    /**
     * @brief Testcase for test_notifySiriStatusToMedia method
     */
    @Test
    public void test_notifySiriStatusToMedia() throws Exception {
        mNotifyMediaListener.notifySiriStatusToMedia("", "");
    }
}
