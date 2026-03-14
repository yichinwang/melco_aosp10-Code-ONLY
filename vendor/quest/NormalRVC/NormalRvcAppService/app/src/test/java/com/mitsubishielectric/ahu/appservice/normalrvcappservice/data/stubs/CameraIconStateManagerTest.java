/**
 * @file CameraIconStateManagerTest.java
 * @brief This file contains the Junit test cases for CameraTouchManagerTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen John
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.normalrvc.ICameraIconManager;
import com.mitsubishielectric.ahu.normalrvc.ICameraIconStatusListener;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;


/**
 * @brief Class contains the JUnit test cases for CameraTouchManager class.
 * All the test cases for methods in the CameraTouchManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
public class CameraIconStateManagerTest {
    /**
     * variable to store object of ICameraIconStatusListener.
     */
    @Mock
    ICameraIconStatusListener listener;
    /**
     * variable to store object of CameraTouchManager.
     */
    @InjectMocks
    CameraIconStateManager cameraIconStateManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test addCameraIconStatusListener method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_addCameraIconStatusListener() throws Exception {
        Field field = cameraIconStateManager.getClass().getDeclaredField("mNormalRvcAppServiceManager");
        field.setAccessible(true);
        field.set(cameraIconStateManager, mock(NormalRvcAppServiceManager.class));
        cameraIconStateManager.addCameraIconStatusListener(listener);
    }

    /**
     * @brief Method to test removeCameraIconStatusListener method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_removeCameraIconStatusListener() throws Exception {
        cameraIconStateManager.removeCameraIconStatusListener(listener);
    }

    /**
     * @brief Method to test getCameraIconStatus method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_getCameraIconStatus_ifIf() throws Exception {
        INormalRVCService iNormalRVCService = mock(INormalRVCService.class);
        when(iNormalRVCService.getCameraIconManager()).thenReturn(mock(ICameraIconManager.class));
        Field field = cameraIconStateManager.getClass().getDeclaredField("mNormalRvcService");
        field.setAccessible(true);
        field.set(cameraIconStateManager, iNormalRVCService);
        cameraIconStateManager.getCameraIconStatus();
    }
    /**
     * @brief Method to test getCameraIconStatus method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_getCameraIconStatus_ifElse() throws Exception {
        INormalRVCService iNormalRVCService = mock(INormalRVCService.class);
        when(iNormalRVCService.getCameraIconManager()).thenReturn(null);
        Field field = cameraIconStateManager.getClass().getDeclaredField("mNormalRvcService");
        field.setAccessible(true);
        field.set(cameraIconStateManager, iNormalRVCService);
        cameraIconStateManager.getCameraIconStatus();
    }
    /**
     * @brief Method to test getCameraIconStatus method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_getCameraIconStatus_else() throws Exception {
        INormalRVCService iNormalRVCService = mock(INormalRVCService.class);
        when(iNormalRVCService.getCameraIconManager()).thenReturn(null);
        Field field = cameraIconStateManager.getClass().getDeclaredField("mNormalRvcService");
        field.setAccessible(true);
        field.set(cameraIconStateManager, null);
        cameraIconStateManager.getCameraIconStatus();
    }
}