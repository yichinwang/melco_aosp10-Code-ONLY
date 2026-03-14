/**
 * @file       VehicleServiceInterfaceManagerTest.java
 * @brief      This file contains test implementation of VehicleServiceInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * @brief Test for VehicleServiceInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class VehicleServiceInterfaceManagerTest {

    /**
     * Variable to store object of ITripWidgetModelNotify
     */
    @Mock
    private ITripWidgetModelNotify mTripWidgetModel;

    @Mock
    ArrayList<ITripWidgetModelNotify> mTripWidgetModelList;

    /**
     * Variable to store object of ITripWidgetModelNotify
     */
    @Mock
    private Context mContetx;

    /**
     * variable to store service connection status.
     */
    boolean mServiceConnectionStatus ;

    /**
     * variable to store the instance of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of VehicleServiceInterfaceManager
     */
    private VehicleServiceInterfaceManager mVehicleServiceInterfaceManager;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleServiceInterfaceManager, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleServiceInterfaceManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        mVehicleServiceInterfaceManager = VehicleServiceInterfaceManager.getInstance();
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        VehicleServiceInterfaceManager result = VehicleServiceInterfaceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test addModelNotifier() method.
     */
    @Test
    public void test_addModelNotifier() {
        mVehicleServiceInterfaceManager.addModelNotifier(mTripWidgetModel);
    }

    /**
     * @brief Method to test bindService() method.
     */
    @Test
    public void test_bindService_invalid() {
        mContetx = null;
        mVehicleServiceInterfaceManager.bindService(mContetx);
    }

    /**
     * @brief Method to test bindService() method.
     */
    @Test
    public void test_bindService() {
        mVehicleServiceInterfaceManager.bindService(mContetx);
    }

    /**
     * @brief Method to test bindService() method with connection status true.
     */
    @Test
    public void test_bindService_withConnectionStatusTrue() throws Exception {
        setPrivateField("mServiceConnectionStatus", true);
        mVehicleServiceInterfaceManager.bindService(mContetx);
    }

    /**
     * @brief Method to test onServiceConnected() method.
     */
    @Test
    public void test_onServiceConnected() {
        ComponentName componentName = Mockito.mock(ComponentName.class);
        IBinder iBinder = Mockito.mock(IBinder.class);
        mVehicleServiceInterfaceManager.onServiceConnected(componentName, iBinder);
    }

    /**
     * @brief Method to test onServiceDisconnected() method.
     */
    @Test
    public void test_onServiceDisconnected() {
        ComponentName componentName = Mockito.mock(ComponentName.class);
        mVehicleServiceInterfaceManager.onServiceDisconnected(componentName);
    }

    /**
     * @brief Method to test removeModelNotifier() method.
     */
    @Test
    public void test_removeModelNotifier() {
        mVehicleServiceInterfaceManager.removeModelNotifier(mTripWidgetModel);
    }
}