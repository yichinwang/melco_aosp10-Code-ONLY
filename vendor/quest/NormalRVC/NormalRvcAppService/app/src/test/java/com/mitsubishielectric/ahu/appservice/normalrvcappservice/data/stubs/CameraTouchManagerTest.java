/**
 * @file      CameraTouchManagerTest.java
 * @brief     This file contains the Junit test cases for CameraTouchManagerTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Revathy Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.ahu.normalrvc.ITouchEventManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for CameraTouchManager class.
 * All the test cases for methods in the CameraTouchManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
public class CameraTouchManagerTest {
    /**
     * variable to store object of INormalRVCService.
     */
    @Mock
    INormalRVCService mNormalRvcService;
    /**
     * variable to store object of ITouchEventManager.
     */
    @Mock
    ITouchEventManager mTouchEventManager;
    /**
     * variable to store object of CameraTouchManager.
     */
    @InjectMocks
    CameraTouchManager cameraTouchManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test init method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testOnTouchEvent() throws Exception {
        PointValues point = new PointValues();
        point.set(10,100);
        when(mNormalRvcService.getTouchEventManager()).thenReturn(mTouchEventManager);
        cameraTouchManager.OnTouchEvent(true, point);
    }
}