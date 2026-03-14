/**
 * @file CameraZoomManagerTest.java
 * @brief This file contains the Junit test cases for CameraZoomManagerTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy Surendran
 */
package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraZoomButtonStatusListener;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.ahu.normalrvc.IZoomManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

/**
 * @brief Class contains the JUnit test cases for CameraZoomManager class.
 * All the test cases for methods in the CameraZoomManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
public class CameraZoomManagerTest {
    /**
     * variable to store object of INormalRVCService.
     */
    @Mock
    INormalRVCService mNormalRvcService;
    /**
     * variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * variable to store object of IZoomManager.
     */
    @Mock
    IZoomManager mZoomManager;
    /**
     * variable to store object of ICameraZoomButtonStatusListener.
     */
    @Mock
    ICameraZoomButtonStatusListener listener;
    /**
     * variable to store object of CameraZoomManager.
     */
    @InjectMocks
    CameraZoomManager cameraZoomManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_SetZoomButtonPressState_if() throws Exception {
        when(mNormalRvcService.getZoomManager()).thenReturn(mZoomManager);
        cameraZoomManager.setZoomButtonPressState(true);
    }

    @Test
    public void test_SetZoomButtonPressState_else() throws Exception {
        when(mNormalRvcService.getZoomManager()).thenReturn(null);
        cameraZoomManager.setZoomButtonPressState(true);
    }


    @Test
    public void testGetZoomButtonStatus() throws Exception {
        when(mNormalRvcService.getZoomManager()).thenReturn(mZoomManager);
        int result = cameraZoomManager.getZoomButtonStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetZoomButtonStatus_null() throws Exception {
        when(mNormalRvcService.getZoomManager()).thenReturn(null);
        cameraZoomManager.getZoomButtonStatus();
    }

    @Test
    public void test_GetZoomButtonStatus_else() throws Exception {
        Whitebox.setInternalState(cameraZoomManager, "mNormalRvcService", (Object[]) null);
        cameraZoomManager.getZoomButtonStatus();
    }

    @Test
    public void testAddZoomButtonStatusListener() {
        cameraZoomManager.addZoomButtonStatusListener(listener);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).registerAsyncConnectionForZoom(listener);
    }

    @Test
    public void testRemoveZoomButtonStatusListener() {
        cameraZoomManager.removeZoomButtonStatusListener(listener);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).unregisterAsyncConnectionForZoom(listener);
    }
}