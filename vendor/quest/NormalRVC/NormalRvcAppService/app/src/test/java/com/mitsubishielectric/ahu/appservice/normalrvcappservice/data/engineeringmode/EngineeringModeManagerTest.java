/**
 * @file        EngineeringModeManagerTest.java
 * @brief       This file contains the Junit test cases for EngineeringModeManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.engineeringmode;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for EngineeringModeManager class.
 * All the test cases for methods in the EngineeringModeManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class EngineeringModeManagerTest {

    /**
     * variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * variable to store object of EngineeringModeManager.
     */
    @InjectMocks
    EngineeringModeManager mEngineeringModeManager;
    /**
     * variable to store object of INormalRVCService.
     */
    @Mock
    INormalRVCService mINormalRVCService;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test enableEngineeringMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testEnableEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mEngineeringModeManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mINormalRVCService);
        boolean result = mEngineeringModeManager.enableEngineeringMode();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief  Method to test disableEngineeringMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testDisableEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mEngineeringModeManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mINormalRVCService);
        boolean result = mEngineeringModeManager.disableEngineeringMode();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief  Method to test getEngineeringMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mEngineeringModeManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mINormalRVCService);
        IEngineeringMode result = mEngineeringModeManager.getEngineeringMode();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief  Method to test isEngineeringMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testIsEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mEngineeringModeManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mINormalRVCService);
        boolean result = mEngineeringModeManager.isEngineeringMode();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mEngineeringModeManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}