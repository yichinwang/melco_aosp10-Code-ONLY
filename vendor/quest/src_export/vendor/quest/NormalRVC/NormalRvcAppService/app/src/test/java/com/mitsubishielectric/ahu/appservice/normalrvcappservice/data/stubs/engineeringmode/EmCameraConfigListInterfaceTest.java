/**
 * @file        EmCameraConfigListInterfaceTest.java
 * @brief       This file contains the Junit test cases for EmCameraConfigListInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfigList;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for EmCameraConfigListInterface class.
 * All the test cases for methods in the EmCameraConfigListInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class EmCameraConfigListInterfaceTest {

    /**
     * variable to store object of IEMCameraConfig.
     */
    @Mock
    IEMCameraConfigList mEmCameraConfigList;
    /**
     * variable to store object of EmCameraConfigListInterface.
     */
    @InjectMocks
    EmCameraConfigListInterface emCameraConfigListInterface;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test getSize method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetSize() throws Exception {
        when(mEmCameraConfigList.getSize()).thenReturn(0);
        int result = emCameraConfigListInterface.getSize();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief  Method to test getItem method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetItem() throws Exception {
        when(mEmCameraConfigList.getItem(anyInt())).thenReturn(null);
        IEMCameraConfigInterface result = emCameraConfigListInterface.getItem(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief  Method to test asInterface method.
     */
    @Test
    public void testAsInterface() {
        IEMCameraConfigListInterface result = EmCameraConfigListInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }
}