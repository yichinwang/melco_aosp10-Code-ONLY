/**
 * @file        EmDisplayInfoListInterfaceTest.java
 * @brief       This file contains the Junit test cases for EmDisplayInfoListInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayInfoListInterface;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayInfoList;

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
 * @brief Class contains the JUnit test cases for EmDisplayInfoListInterface class.
 * All the test cases for methods in the EmDisplayInfoListInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class EmDisplayInfoListInterfaceTest {
    /**
     * variable to store object of IEMDisplayInfoList.
     */
    @Mock
    IEMDisplayInfoList mIEmDisplayInfoList;
    /**
     * variable to store object of EmDisplayInfoListInterface.
     */
    @InjectMocks
    EmDisplayInfoListInterface emDisplayInfoListInterface;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getSize method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetSize() throws Exception {
        when(mIEmDisplayInfoList.getSize()).thenReturn(0);
        int result = emDisplayInfoListInterface.getSize();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getItem method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetItem() throws Exception {
        when(mIEmDisplayInfoList.getItem(anyInt())).thenReturn(null);
        IEMDisplayConfigInterface result = emDisplayInfoListInterface.getItem(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test asInterface method.
     */
    @Test
    public void testAsInterface() {
        IEMDisplayInfoListInterface result = EmDisplayInfoListInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }
}