/**
 * @file PersonalAccountVehicleConfigManagerTest.java
 * @brief test case for PersonalAccountVehicleConfigManager.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountPowerManager.class, LogUtility.class, VehiclePowerServiceManager.class})
public class PersonalAccountPowerManagerTest {

    /**
     * instance of PersonalAccountPowerManager
     */
    @Mock
    PersonalAccountPowerManager sInstance;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * instance of PersonalAccountPowerManager
     */
    @InjectMocks
    PersonalAccountPowerManager personalAccountPowerManager;

    /**
     * instance of VehiclePowerServiceManager
     */
    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        PersonalAccountPowerManager result = PersonalAccountPowerManager.getInstance();
    }

    /**
     * @brief Method to test notifyStartComplete
     */
    @Test
    public void testNotifyStartComplete() throws Exception {
        personalAccountPowerManager.notifyStartComplete();
    }

    /**
     * @brief Method to test notifyStartComplete exception
     */
    @Test
    public void testNotifyStartComplete_exception() throws Exception {
        doThrow(RemoteException.class).when(vehiclePowerServiceManager).startComplete(PersonalAccountServiceConstants.CLASS_NAME);
        personalAccountPowerManager.notifyStartComplete();
    }
}

//Generated with love by TestMe :) Please report issues and submit feature requests at: http://weirddev.com/forum#!/testme