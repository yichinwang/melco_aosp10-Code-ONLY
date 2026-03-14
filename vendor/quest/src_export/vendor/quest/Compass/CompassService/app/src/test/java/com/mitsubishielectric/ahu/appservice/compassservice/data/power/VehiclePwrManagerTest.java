/**
 * @file       VehiclePwrManagerTest.java
 * @brief      This file contains the Junit test cases for VehiclePwrManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddare
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.power;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.compassservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/** 
 * @brief Class contains the JUnit test cases for VehiclePwrManager class.
 * All the test cases for methods in the VehiclePwrManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehiclePowerServiceManager.class,
        VehiclePwrManager.class, LogUtility.class,IVehiclePwrBinderReceiver.class})
public class VehiclePwrManagerTest {

    /**
     * Variable to store mocked object of IVehiclePwrBinderReceiver.
     */
    @Mock
    private IVehiclePwrBinderReceiver vehiclePwrBinderReceiver;

    /**
     * Variable to store mocked object of VehiclePowerServiceManager.
     */
    @Mock
    private VehiclePowerServiceManager vehiclePowerServiceManager, sInstance;

    /**
     * Variable to store mocked object of IVehiclePowerServiceListener.
     */
    @Mock
    private IVehiclePowerServiceListener vehiclePowerServiceListener;

    /**
     * Variable to hold ArrayList of IVehiclePwrBinderReceiver data type.
     */
    @Mock
    private ArrayList<IVehiclePwrBinderReceiver> mVehiclePwrBinderListener;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    private IBinder binder;

    /**
     * Variable to store mocked object of VehiclePwrManager.
     */
    @InjectMocks
    private VehiclePwrManager vehiclePwrManager;

    /**
     * Variable to hold LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        vehiclePwrManager =VehiclePwrManager.getInstance();
        Whitebox.setInternalState(VehiclePowerServiceManager.class, "sInstance", vehiclePowerServiceManager);
        Whitebox.setInternalState(vehiclePwrManager, "mLogUtility", mLogUtility);
    }

    /**
     * Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(vehiclePwrManager);
    }

    /**
     * Method to test registerVehiclePwrBinderListener() method.
     */
    @Test
    public void test_registerVehiclePwrBinderListener() {
        vehiclePwrManager.registerVehiclePwrBinderListener(vehiclePwrBinderReceiver);
       // verify(mVehiclePwrBinderListener, times(1)).add(vehiclePwrBinderReceiver);
    }

    /**
     * Method to test setVehiclePowerServiceBinder() method.
     */
    @Test
    public void test_setVehiclePowerServiceBinder() {
        vehiclePwrManager.setVehiclePowerServiceBinder(binder);
    }

    /**
     * Method to test setVehiclePowerServiceBinder() method with null data.
     */
    @Test
    public void test_setVehiclePowerServiceBinder_invalid() {
        vehiclePwrManager.setVehiclePowerServiceBinder(null);
    }

    /**
     * Method to test setVehiclePowerServiceBinder() method with null data.
     */
    @Test(expected = RuntimeException.class)
    public void test_notifyVehiclePwrBinderReceived() throws Exception {
        vehiclePwrManager.setVehiclePowerServiceBinder(binder);
        PowerMockito.verifyPrivate(vehiclePwrManager, Mockito.times(1))
                .invoke("notifyVehiclePwrBinderReceived");
    }

    /**
     * Method to test subscribeService() method.
     */
    @Test
    public void test_subscribeService() {
        try {
            doThrow(RemoteException.class).when(vehiclePowerServiceManager).subscribeApp(vehiclePowerServiceListener, CompassServiceConstants.CLASS_NAME);
            vehiclePwrManager.subscribeService(vehiclePowerServiceListener);
            verify(vehiclePowerServiceManager, times(1)).subscribeApp(vehiclePowerServiceListener, CompassServiceConstants.CLASS_NAME);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test subscribeService() method when instance of VehiclePowerServiceManager is null.
     */
    @Test
    public void test_subscribeService_nullInstance() {
        vehiclePwrManager.subscribeService(vehiclePowerServiceListener);
    }

    /**
     * Method to test subscribeService() method with null data.
     */
    @Test
    public void test_subscribeService_invalid() {
        try {
            vehiclePwrManager.subscribeService(null);
            verify(vehiclePowerServiceManager, times(0)).subscribeApp(vehiclePowerServiceListener,CompassServiceConstants.CLASS_NAME);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test stopProcessingComplete() method.
     */
    @Test
    public void test_stopProcessingComplete() {
        try {
        vehiclePwrManager.stopProcessingComplete();
        verify(vehiclePowerServiceManager, times(1)).stopCompleteApp(CompassServiceConstants.CLASS_NAME);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test stopProcessingComplete() method when instance of VehiclePowerServiceManager is null.
     */
    @Test
    public void test_stopProcessingComplete_nullInstance() {
        vehiclePwrManager.stopProcessingComplete();

    }

    /**
     * Method to test stopProcessingComplete() method in case of exception.
     */
    @Test
    public void test_stopProcessingComplete_error() {
        try {
            doThrow(new RemoteException()).when(vehiclePowerServiceManager).stopCompleteApp(CompassServiceConstants.CLASS_NAME);
            vehiclePwrManager.stopProcessingComplete();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test notifyStartComplete() method.
     */
    @Test
    public void test_notifyStartComplete() throws Exception {
            doThrow(RemoteException.class).when(vehiclePowerServiceManager).startComplete(CompassServiceConstants
                .CLASS_NAME);;
            vehiclePwrManager.notifyStartComplete();
            verify(vehiclePowerServiceManager, times(1)).startComplete(CompassServiceConstants
                    .CLASS_NAME);

    }

}