/**
 * @file NormalRvcVehicleConfigManagerTest.java
 * @brief This file contains the Junit test cases for NormalRvcVehicleConfigManagerTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy S Surendran
 */
package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehicleconfig;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for NormalRvcVehicleConfigManagerTest class.
 * All the test cases for methods in the NormalRvcVehicleConfigManagerTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehicleConfigManager.class})
public class NormalRvcVehicleConfigManagerTest {

    /**
     * Member variable to store IDtcListener.
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Member variable to store IDtcListener.
     */
    @InjectMocks
    NormalRvcVehicleConfigManager mNormalRvcVehicleConfigManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        MockitoAnnotations.openMocks(this);
        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(mLogUtility);
        when(VehicleConfigManager.getInstance())
                .thenReturn(mock(VehicleConfigManager.class));
    }

    /**
     * @brief Method to test get instance method.
     */
    @Test
    public void testGetInstance() {
        NormalRvcVehicleConfigManager result = NormalRvcVehicleConfigManager.getInstance();
    }

    /**
     * @brief Method to test connect to vehicle config manager method.
     */
    @Test(expected = RuntimeException.class)
    public void testConnectToVehicleConfigManager() {
        mNormalRvcVehicleConfigManager.connectToVehicleConfigManager();
    }

    /**
     * @brief Method to test get vehicle model method.
     */
    @Test
    public void testGetVehicleModel() {
        Assert.assertEquals(0, mNormalRvcVehicleConfigManager.getVehicleModel());
    }

    /**
     * @brief Method to test get vehicle model method.
     */
    @Test(expected = RuntimeException.class)
    public void testGetPnetVehicleModel() {
        doReturn(0).when(mNormalRvcVehicleConfigManager.getPnetVehicleModel());
        Assert.assertEquals(0, mNormalRvcVehicleConfigManager.getPnetVehicleModel());
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mNormalRvcVehicleConfigManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}