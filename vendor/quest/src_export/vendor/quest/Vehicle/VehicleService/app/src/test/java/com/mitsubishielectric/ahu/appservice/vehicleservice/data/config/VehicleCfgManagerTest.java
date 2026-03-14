package com.mitsubishielectric.ahu.appservice.vehicleservice.data.config;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.EtServiceManager;


import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Class contains the JUnit test cases for VehicleCfgManager class.
 * All the test cases for methods in the VehicleCfgManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ EtServiceManager.class,VehicleCfgManager.class})

public class VehicleCfgManagerTest {
    /**
     * Variable to store mocked object of VehiclePwrManager.
     */

    private VehicleCfgManager vehicleCfgManager;

    /**
     * Variable to store mocked instance of IBinder.
     */
    @Mock
    private IBinder mBinder;


    private VehicleCfgManager mVehicleCfgManager;
    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        mVehicleCfgManager = VehicleCfgManager.getInstance();
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        VehicleCfgManager result = VehicleCfgManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test setVehicleConfigBinder() method.
     */
    @Test(expected = Exception.class)
    public void test_setVehicleConfigBinder() {
        vehicleCfgManager.setVehicleConfigBinder(mBinder);
    }

    /**
     * @brief Method to test setVehicleConfigBinder() method.
     */
    @Test(expected = Exception.class)
    public void test_setVehicleConfigBinder_invalid()  {
        PowerMockito.mockStatic(VehicleCfgManager.class);
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mVehicleCfgManager.setVehicleConfigBinder(mBinder);
    }

}