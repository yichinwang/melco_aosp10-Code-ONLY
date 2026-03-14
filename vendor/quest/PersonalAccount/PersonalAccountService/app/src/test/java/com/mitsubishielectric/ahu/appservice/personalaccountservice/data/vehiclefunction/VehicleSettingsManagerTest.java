/**
 * @file        VehicleSettingsManagerTest.java
 * @brief       This file contains the Junit test cases for VehicleSettingsManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandeep CG
 * */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class VehicleSettingsManagerTest {

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;
    /**
     * Instance of LogUtility.
     */
    /**
     * Instance of VehicleFuncServiceManager.
     */
    @InjectMocks
    VehicleSettingManager mVehicleSettingManager;
    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    /**
     * @brief Test case for getInstance method
     */
    @Test
    public void testGetInstance() throws Exception {
        mVehicleSettingManager  = VehicleSettingManager.getInstance();
        Assert.assertNotNull(null, mVehicleSettingManager);
    }

    /**
     * @brief Test case for getInstance method
     */
    @Test
    public void testSetTouchBeep() throws Exception {
        mVehicleSettingManager  = VehicleSettingManager.getInstance();
        mVehicleSettingManager.setTouchScreenBeepValue(1);
        boolean enabled = mVehicleSettingManager.isTouchScreenBeepEnabled();
        Assert.assertSame(true, enabled);
        mVehicleSettingManager.setTouchScreenBeepValue(0);
        boolean disabled = mVehicleSettingManager.isTouchScreenBeepEnabled();
        Assert.assertSame(false, disabled);
    }

    @Test
    public void testSetGeoLocation() throws Exception {
        mVehicleSettingManager  = VehicleSettingManager.getInstance();
        mVehicleSettingManager.setGeolocationValue(1);
        int enabled = mVehicleSettingManager.getGeolocationValue();
        Assert.assertSame(1, enabled);
        mVehicleSettingManager.setGeolocationValue(0);
        int disabled = mVehicleSettingManager.getGeolocationValue();
        Assert.assertSame(0, disabled);
    }
}
