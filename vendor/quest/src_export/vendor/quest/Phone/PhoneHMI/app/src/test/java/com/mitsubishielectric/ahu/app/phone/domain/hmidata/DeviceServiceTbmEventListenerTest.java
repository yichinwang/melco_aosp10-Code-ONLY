/**
 * @file      DeviceServiceTbmEventListenerTest.java
 * @brief     Test class for DeviceServiceTbmEventListener class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reima Benedict
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;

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
 *@brief   This class is for JUNIT testcases of  DeviceServiceTbmEventListener.
 */
@RunWith(RobolectricTestRunner.class)
public class DeviceServiceTbmEventListenerTest {

    /**
     * Instance of DeviceServiceTbmEventListener class.
     */
    @InjectMocks
    DeviceServiceTbmEventListener mDeviceServiceTbmEventListener;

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
    public void test_notifyTbmCallStateChanged() throws Exception {
        mDeviceServiceTbmEventListener.notifyTbmCallStateChanged(0);
    }
}