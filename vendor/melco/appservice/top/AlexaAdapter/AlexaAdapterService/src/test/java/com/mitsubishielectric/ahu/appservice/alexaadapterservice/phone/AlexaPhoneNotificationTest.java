/**
 * @file        AlexaPhoneNotificationTest.java
 * Class used to test AlexaPhoneNotification.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.phone;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteCallbackList;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to test AlexaPhoneNotification.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class})
public class AlexaPhoneNotificationTest {

    /**
     * Variable to store the object IAlexaPhoneListener.
     */
    @Mock
    private IAlexaPhoneListener mAlexaPhoneListener;

    /**
     * Variable to store the object RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IAlexaPhoneListener> mIAlexaPhoneListeners;

    /**
     * Variable to store the object AlexaPhoneNotification.
     */
    @InjectMocks
    private AlexaPhoneNotification mAlexaPhoneNotification;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mAlexaPhoneNotification = new AlexaPhoneNotification();
        Whitebox.setInternalState(mAlexaPhoneNotification, "mIAlexaPhoneListeners",
                mIAlexaPhoneListeners);
        when(mIAlexaPhoneListeners.beginBroadcast()).thenReturn(1);
        when(mIAlexaPhoneListeners.getBroadcastItem(0))
                .thenReturn(mAlexaPhoneListener);
    }

    /**
     * Method to test_register alexa phone listener.
     */
    @Test
    public void test_registerAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAlexaPhoneNotification.registerAlexaPhoneListener(listener);
        verify(mIAlexaPhoneListeners).register(listener);
    }

    /**
     * Method to test_un_register alexa phone listener.
     */
    @Test
    public void test_unRegisterAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAlexaPhoneNotification.unRegisterAlexaPhoneListener(listener);
        verify(mIAlexaPhoneListeners).unregister(listener);
    }
}