/**
 * @file        EmCameraConfigInterfaceTest.java
 * @brief       This file contains the Junit test cases for EmCameraConfigInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayInfoListInterface;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfig;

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
 * @brief Class contains the JUnit test cases for EmCameraConfigInterface class.
 * All the test cases for methods in the EmCameraConfigInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class EmCameraConfigInterfaceTest {

    /**
     * variable to store object of IEMCameraConfig.
     */
    @Mock
    IEMCameraConfig mIEmCameraConfig;
    /**
     * variable to store object of EmCameraConfigInterface.
     */
    @InjectMocks
    EmCameraConfigInterface mEmCameraConfigInterface;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test getCameraResolutionWidth method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetCameraResolutionWidth() throws Exception {
        setReflectPrivateField("mIEmCameraConfig").set(mEmCameraConfigInterface, mIEmCameraConfig);
        when(mIEmCameraConfig.getCameraResolutionWidth()).thenReturn(1);
        int result = mEmCameraConfigInterface.getCameraResolutionWidth();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief  Method to test getCameraResolutionHeight method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetCameraResolutionHeight() throws Exception {
        setReflectPrivateField("mIEmCameraConfig").set(mEmCameraConfigInterface, mIEmCameraConfig);
        when(mIEmCameraConfig.getCameraResolutionHeight()).thenReturn(1);
        int result = mEmCameraConfigInterface.getCameraResolutionHeight();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief  Method to test getName method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetName() throws Exception {
        setReflectPrivateField("mIEmCameraConfig").set(mEmCameraConfigInterface, mIEmCameraConfig);
        when(mIEmCameraConfig.getName()).thenReturn("getNameResponse");
        String result = mEmCameraConfigInterface.getName();
        Assert.assertEquals("getNameResponse", result);
    }

    /**
     * @brief  Method to test select method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSelect() throws Exception {
        when(mIEmCameraConfig.select()).thenReturn(null);
        IEMDisplayInfoListInterface result = mEmCameraConfigInterface.select();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief  Method to test asInterface method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testAsInterface() {
        IEMCameraConfigInterface result = EmCameraConfigInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mEmCameraConfigInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}