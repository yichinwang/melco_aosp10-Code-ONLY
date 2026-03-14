/**
 * @file      PhoneServiceVehicleEventListenerTest.java
 * @brief     Test class for PhoneServiceVehicleEventListener class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyVehicle;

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
 *@brief   This class is for JUNIT testcases of  PhoneServiceVehicleEventListener.
 */
@RunWith(RobolectricTestRunner.class)
public class PhoneServiceVehicleEventListenerTest {
    /**
     * Instance of PhoneServiceVehicleEventListener class.
     */
    @InjectMocks
    PhoneServiceVehicleEventListener phoneServiceVehicleEventListener;
    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    /**
     * @brief Test function used to test ActiveCallAvailabilityChanged
     */
    @Test
    public void testActiveCallAvailabilityChanged() throws Exception {
        phoneServiceVehicleEventListener.activeCallAvailabilityChanged(true);
    }
    /**
     * @brief Test function used to test ActiveThreeWayCallAvailabilityChanged
     */
    @Test
    public void testActiveThreeWayCallAvailabilityChanged() throws Exception {
        phoneServiceVehicleEventListener.activeThreeWayCallAvailabilityChanged(true);
    }
    /**
     * @brief Test function used to test AsInterface
     */
    @Test
    public void testAsInterface() throws Exception {
        INotifyVehicle result = PhoneServiceVehicleEventListener.asInterface(null);
        Assert.assertEquals(null, result);
    }
    /**
     * @brief Test function used to test AsBinder
     */
    @Test
    public void testAsBinder() throws Exception {
        IBinder result = phoneServiceVehicleEventListener.asBinder();

    }
    /**
     * @brief Test function used to test OnTransact
     */
    @Test
    public void testOnTransact() throws Exception {
        boolean result = phoneServiceVehicleEventListener.onTransact(0, null, null, 0);

    }
}
