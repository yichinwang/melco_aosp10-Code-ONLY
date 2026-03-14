/**
 * @file        EmDisplayConfigInterfaceTest.java
 * @brief       This file contains the Junit test cases for EmDisplayConfigInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayControlInterface;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayConfig;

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
 * @brief Class contains the JUnit test cases for EmDisplayConfigInterface class.
 * All the test cases for methods in the EmDisplayConfigInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)

public class EmDisplayConfigInterfaceTest {
    /**
     * variable to store object of IEMDisplayConfig.
     */
    @Mock
    IEMDisplayConfig mIEmDisplayConfig;
    /**
     * variable to store object of EmDisplayConfigInterface.
     */
    @InjectMocks
    EmDisplayConfigInterface mEmDisplayConfigInterface;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test getDisplayResolutionWidth method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetDisplayResolutionWidth() throws Exception {
        when(mIEmDisplayConfig.getDisplayResolutionWidth()).thenReturn(1);
        int result = mEmDisplayConfigInterface.getDisplayResolutionWidth();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief  Method to test getDisplayResolutionHeight method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetDisplayResolutionHeight() throws Exception {
        when(mIEmDisplayConfig.getDisplayResolutionHeight()).thenReturn(1);
        int result = mEmDisplayConfigInterface.getDisplayResolutionHeight();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief  Method to test select method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testSelect() throws Exception {
        when(mIEmDisplayConfig.select()).thenReturn(null);
        IEMDisplayControlInterface result = mEmDisplayConfigInterface.select();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief  Method to test asInterface method.
     */
    @Test
    public void testAsInterface() {
        IEMDisplayConfigInterface result = EmDisplayConfigInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }
}