/**
 * @file CameraSettingsInterfaceTest.java
 * @brief This file contains the Junit test cases for CameraSettingsInterface class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings.CameraSettingsManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * @brief Class contains the JUnit test cases for CameraSettingsInterfaceTest class.
 * All the test cases for methods in the CameraSettingsInterfaceTest is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class CameraSettingsInterfaceTest {

    /**
     * Member variable to store CameraSettingsManager object.
     */
    @Mock
    CameraSettingsManager mCameraSettingsManager;
    /**
     * Member variable to store CameraSettingsInterface object.
     */
    @InjectMocks
    CameraSettingsInterface cameraSettingsInterface;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getDelayStatus method.
     */
    @Test
    public void testGetDelayStatus() {
        when(mCameraSettingsManager.getDelayStatus()).thenReturn(true);
        boolean result = cameraSettingsInterface.getDelayStatus();
        assertEquals(true, result);
    }

    /**
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void testSetDelayStatus() {
        cameraSettingsInterface.setDelayStatus(true);
    }

    /**
     * @brief Method to test getGuidelineStatus method.
     */
    @Test
    public void testGetGuidelineStatus() {
        when(mCameraSettingsManager.getGuidelineStatus()).thenReturn(true);
        boolean result = cameraSettingsInterface.getGuidelineStatus();
        assertEquals(true, result);
    }

    /**
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_SetGuidelineStatus() {
        cameraSettingsInterface.setGuidelineStatus(true);
    }

    /**
     * @brief Method to test getStaticGuidelineStatus method.
     */
    @Test
    public void test_getStaticGuidelineStatus() {
        cameraSettingsInterface.getStaticGuidelineStatus();
    }

    /**
     * @brief Method to test setStaticGuidelineStatus method.
     */
    @Test
    public void test_setStaticGuidelineStatus() {
        cameraSettingsInterface.setStaticGuidelineStatus(true);
    }

    /**
     * @brief Method to test getSurroundViewDelayStatus method.
     */
    @Test
    public void test_getSurroundViewDelayStatus() throws Exception {
        cameraSettingsInterface.getSurroundViewDelayStatus();
    }

    /**
     * @brief Method to test setSurroundViewDelayStatus method.
     */
    @Test
    public void test_setSurroundViewDelayStatus() throws Exception {
        cameraSettingsInterface.setSurroundViewDelayStatus(true);
    }

    /**
     * @brief Method to test getSurroundViewGuidelineStatus method.
     */
    @Test
    public void test_getSurroundViewGuidelineStatus() throws Exception {
        cameraSettingsInterface.getSurroundViewGuidelineStatus();
    }

    /**
     * @brief Method to test setSurroundViewGuidelineStatus method.
     */
    @Test
    public void test_setSurroundViewGuidelineStatus() throws Exception {
        cameraSettingsInterface.setSurroundViewGuidelineStatus(true);
    }

    /**
     * @brief Method to test getFrontFacingGuidelineStatus method.
     */
    @Test
    public void test_getFrontFacingGuidelineStatus() throws Exception {
        cameraSettingsInterface.getFrontFacingGuidelineStatus();
    }

    /**
     * @brief Method to test setVirtualWallStatus method.
     */
    @Test
    public void test_setVirtualWallStatus() throws Exception {
        cameraSettingsInterface.setVirtualWallStatus(true);
    }

    /**
     * @brief Method to test getVirtualWallStatus method.
     */
    @Test
    public void test_getVirtualWallStatus() throws Exception {
        cameraSettingsInterface.getVirtualWallStatus();
    }

    /**
     * @brief Method to test setFrontFacingGuidelineStatus method.
     */
    @Test
    public void test_setFrontFacingGuidelineStatus() throws Exception {
        cameraSettingsInterface.setFrontFacingGuidelineStatus(true);
    }

    /**
     * @brief Method to test getSwingDoorStatus method.
     */
    @Test
    public void test_getSwingDoorStatus() throws Exception {
        cameraSettingsInterface.getSwingDoorStatus();
    }

    /**
     * @brief Method to test setSwingDoorStatus method.
     */
    @Test
    public void test_setSwingDoorStatus() throws Exception {
        cameraSettingsInterface.setSwingDoorStatus(true);
    }

    /**
     * @brief Method to test getSettings method.
     */
    @Test
    public void test_getSettings() throws Exception {
        cameraSettingsInterface.getSettings();
    }

    /**
     * @brief Method to test setTrailerSettings method.
     */
    @Test
    public void test_setTrailerSettings() throws Exception {
        int[] a = {1, 2, 3};
        cameraSettingsInterface.setTrailerSettings(a);
    }

    /**
     * @brief Method to test getTrailerSvcSettingsProgramStatus method.
     */
    @Test
    public void test_getTrailerSvcSettingsProgramStatus() throws Exception {
        cameraSettingsInterface.getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @brief Method to test getTrailerSvcConnectionStatus method.
     */
    @Test
    public void test_getTrailerSvcConnectionStatus() throws Exception {
        cameraSettingsInterface.getTrailerSvcConnectionStatus();
    }

    /**
     * @brief Method to test getTrailerSettingsValues method.
     */
    @Test
    public void test_getTrailerSettingsValues() throws Exception {
        cameraSettingsInterface.getTrailerSettingsValues();
    }

    /**
     * @brief Method to test setChmslGuidelineStatus method.
     */
    @Test
    public void test_setChmslGuidelineStatus() throws Exception {
        cameraSettingsInterface.setChmslGuidelineStatus(true);
    }

    /**
     * @brief Method to test getChmslGuidelineStatus method.
     */
    @Test
    public void test_getChmslGuidelineStatus() throws Exception {
        cameraSettingsInterface.getChmslGuidelineStatus();
    }

    /**
     * @brief Method to test setDynamicChmslCenterlineStatus method.
     */
    @Test
    public void test_setDynamicChmslCenterlineStatus() throws Exception {
        cameraSettingsInterface.setDynamicChmslCenterlineStatus(true);
    }

    /**
     * @brief Method to test getDynamicChmslCenterlineStatus method.
     */
    @Test
    public void test_getDynamicChmslCenterlineStatus() throws Exception {
        cameraSettingsInterface.getDynamicChmslCenterlineStatus();
    }
}