/**
 * @file      DeviceServiceMediaEventListenerTest.java
 * @brief     Test class for DeviceServiceMediaEventListener class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  DeviceServiceMediaEventListener.
 */
@RunWith(RobolectricTestRunner.class)
public class DeviceServiceMediaEventListenerTest {
    /**
     * Instance of DeviceServiceMediaEventListener class.
     */
    @InjectMocks
    DeviceServiceMediaEventListener deviceServiceMediaEventListener;

    /**
     * Instance of DeviceServiceEventHandler class.
     */
    @Mock
    DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mDeviceServiceEventHandler = mock(DeviceServiceEventHandler.class) ;
    }

    /**
     * @brief method used to test NotifyProfileStatusChanged
     */
    @Test
    public void test_notifyProfileStatusChanged() throws Exception {
        deviceServiceMediaEventListener.notifyProfileStatusChanged(mDeviceId, 0, 0);
    }

    /**
     * @brief method used to test AsInterface
     */
    @Test
    public void test_asInterface() throws Exception {
        IDeviceManagerMediaCallbacks result = DeviceServiceMediaEventListener.asInterface(null);
    }

    /**
     * @brief method used to test AsBinder
     */
    @Test
    public void test_asBinder() throws Exception {
        IBinder result = deviceServiceMediaEventListener.asBinder();
    }

    /**
     * @brief method used to test OnTransact
     */
    @Test
    public void test_onTransact() throws Exception {
        boolean result = deviceServiceMediaEventListener.onTransact(0, null, null, 0);
        Assert.assertNotEquals(true, result);
    }
}