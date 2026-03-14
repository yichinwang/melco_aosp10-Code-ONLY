/**
 * @file       VehiclePwrManagerTest.java
 * @brief      This file contains the Junit test cases for VehiclePwrManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power;

import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/** 
 * @brief Class contains the JUnit test cases for VehiclePwrManager class.
 * All the test cases for methods in the VehiclePwrManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehiclePwrManager.class, VehiclePowerServiceManager.class, LogUtility.class,IBinder.class})
public class VehiclePwrManagerTest {

    /**
     * Variable to store mocked object of VehiclePwrManager.
     */
    @InjectMocks
     VehiclePwrManager vehiclePwrManager;

    /**
     * Variable to store mocked instance of IBinder.
     */
    @Mock
    private IBinder mbinder;

    /**
     * Variable to store mocked instance of IVehiclePowerServiceListener.
     */
    @Mock
    private IVehiclePowerServiceListener vehiclePowerServiceListener;

    /**
     * Variable to store mocked instance of IVehiclePwrBinderReceiver.
     */
    @Mock
    private IVehiclePwrBinderReceiver vehiclePwrBinderReceiver;

    /**
     * Variable to store mocked instance of VehiclePowerServiceManager.
     */
    @Mock
     VehiclePowerServiceManager vehiclePowerServiceManager;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
//        vehiclePwrManager = VehiclePwrManager.getInstance();
        MockitoAnnotations.initMocks(this);
//        when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void testGetInstance() {
        vehiclePwrManager = VehiclePwrManager.getInstance();
        Assert.assertNotNull(vehiclePwrManager);
    }

    /**
     * @brief Method to test registerVehiclePwrBinderListener method.
     */
    @Test
    public void testRegisterVehiclePwrBinderListener() {
        vehiclePwrManager.registerVehiclePwrBinderListener(vehiclePwrBinderReceiver);
    }

    /**
     * @brief Method to test setVehiclePowerServiceBinder method.
     */
    @Test
    public void testSetVehiclePowerServiceBinder() {
        vehiclePwrManager.setVehiclePowerServiceBinder(mbinder);
    }

    /**
     * @brief Method to test setVehiclePowerServiceBinder method with null.
     */
    @Test
    public void testSetVehiclePowerServiceBinderInvalid() {

        vehiclePwrManager.setVehiclePowerServiceBinder(null);
    }

    /**
     * @brief Method to test subscribeService method.
     */
    @Test
    public void testSubscribeServiceInvalid() {

        vehiclePwrManager.subscribeService(vehiclePowerServiceListener);
    }

    /**
     * @brief Method to test subscribeService method.
     */
    @Test
    public void testSubscribeService() throws RemoteException {

        vehiclePwrManager.subscribeService(vehiclePowerServiceListener);
    }

    /**
     * @brief Method to test subscribeService method for null.
     */
    @Test
    public void testSubscribeServiceNull() {
        vehiclePwrManager.subscribeService(null);
    }

    /**
     * @brief Method to test subscribeService method for invalid case.
     */
    @Test
    public void testSubscribeServiceInvalid1() {

        vehiclePwrManager.subscribeService(vehiclePowerServiceListener);
    }

    /**
     * @brief Method to test stopProcessingComplete method.
     */
    @Test
    public void testStopProcessingComplete() {

        vehiclePwrManager.stopProcessingComplete();
    }

    /**
     * @brief Method to test stopProcessingComplete method with null instance.
     */
    @Test
    public void testStopProcessingCompleteNull() {

        vehiclePwrManager.stopProcessingComplete();
    }

    /**
     * @brief Method to test stopProcessingComplete method invalid case.
     */
    @Test
    public void testStopProcessingCompleteException() {

        vehiclePwrManager.stopProcessingComplete();
    }

    /**
     * @brief Method to test notifyStartComplete method.
     */
    @Test
    public void testNotifyStartComplete() {

        vehiclePwrManager.notifyStartComplete();
    }

    /**
     * @brief Method to test notifyStartComplete method invalid case.
     */
    @Test(expected = RemoteException.class)
    public void testNotifyStartCompleteException() {

        vehiclePwrManager.notifyStartComplete();
    }


    /**
     * @brief Method to test notifyStartComplete method.
     */
    @Test
    public void testnotifyRestartComplete() {
        vehiclePwrManager.notifyRestartComplete();
    }  @Test
    public void testnotifyResumeComplete() {
        vehiclePwrManager.notifyResumeComplete();
    }


}
