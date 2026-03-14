/**
 * @file      DeviceServiceVehicleEventListenerTest.java
 * @brief     Test class for DeviceServiceVehicleEventListenerTest class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;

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
 *@brief   This class is for JUNIT testcases of  DeviceServiceVehicleEventListener.
 */
@RunWith(RobolectricTestRunner.class)
public class DeviceServiceVehicleEventListenerTest {
    /**
     * Instance of DeviceServiceVehicleEventListener class.
     */
    @InjectMocks
    DeviceServiceVehicleEventListener deviceServiceVehicleEventListener;

    /**
     * Instance of DeviceServiceEventHandler class.
     */
    @Mock
    DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mDeviceServiceEventHandler = mock(DeviceServiceEventHandler.class) ;
    }

    /**
     * @brief method used to test NotifyGlobalDndStatusChanged
     */
    @Test
    public void test_notifyGlobalDndStatusChanged() throws Exception {
        deviceServiceVehicleEventListener.notifyGlobalDndStatusChanged(true);
    }

    /**
     * @brief method used to test NotifyActivePhoneDndStatusChanged
     */
    @Test
    public void test_notifyActivePhoneDndStatusChanged() throws Exception {
        deviceServiceVehicleEventListener.notifyActivePhoneDndStatusChanged(true);
    }

    /**
     * @brief method used to test NotifyMultiPhoneSupportChanged
     */
    @Test
    public void test_notifyMultiPhoneSupportChanged() throws Exception {
        deviceServiceVehicleEventListener.notifyMultiPhoneSupportChanged(true);
    }

    /**
     * @brief method used to test AsInterface
     */
    @Test
    public void test_asInterface() throws Exception {
        IDeviceManagerVehicleCallbacks result = DeviceServiceVehicleEventListener.asInterface(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief method used to test AsBinder
     */
    @Test
    public void test_asBinder() throws Exception {
        IBinder result = deviceServiceVehicleEventListener.asBinder();
    }

    /**
     * @brief method used to test OnTransact
     */
    @Test
    public void test_onTransact() throws Exception {
        boolean result = deviceServiceVehicleEventListener.onTransact(0, null, null, 0);
    }
}