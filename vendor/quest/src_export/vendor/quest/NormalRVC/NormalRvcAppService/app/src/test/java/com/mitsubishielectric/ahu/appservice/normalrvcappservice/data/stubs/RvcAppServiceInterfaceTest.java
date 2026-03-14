/**
 * @file RvcAppServiceInterfaceTest.java
 * @brief This file contains the Junit test cases for RvcAppServiceInterface class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static com.mitsubishielectric.ahu.normalrvc.INormalRVCService.CAMERA_VIEW_REAR;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import android.view.Surface;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.dtc.DtcManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.engineeringmode.EngineeringModeManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings.CameraSettingsManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode.EngineeringModeInterface;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDisplayViewListenerInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IHatchOpenStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IMoreCamsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IShiftLeverPositionListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ISvcCameraIconStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITouchControlInfoListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITrgLockOutPopupStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEngineeringModeInterface;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for RvcAppServiceInterface class.
 * All the test cases for methods in the RvcAppServiceInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
@PrepareForTest({VehicleConfigManager.class})
public class RvcAppServiceInterfaceTest {

    /**
     * Member variable to store RvcAppServiceInterface object.
     */
    @Mock
    RvcAppServiceInterface mRvcAppServiceInterface;
    /**
     * Member variable to store NormalRvcAppServiceManager object.
     */
    @Mock
    NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * Member variable to store IEngineeringMode object.
     */
    @Mock
    IEngineeringMode mIEngineeringMode;
    /**
     * Member variable to store EngineeringModeManager object.
     */
    @Mock
    EngineeringModeManager mEngineeringModeManager;
    /**
     * Member variable to store DtcManager object.
     */
    @Mock
    DtcManager mDtcManager;
    /**
     * Member variable to store IHatchOpenStatusListener object.
     */
    @Mock
    IHatchOpenStatusListener mHatchOpenStatusListener;
    /**
     * Member variable to store ITouchControlInfoListener object.
     */
    @Mock
    ITouchControlInfoListener mTouchControlInfoListener;
    /**
     * Member variable to store IShiftLeverPositionListener object.
     */
    @Mock
    IShiftLeverPositionListener mShiftLeverPositionListener;


    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mRvcAppServiceInterface = new RvcAppServiceInterface();


    }

    /**
     * @brief Method to test getCameraType method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testGetCameraType() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.getCameraType();
        verify(mNormalRvcAppServiceManager, atLeast(1)).getCameraType();
    }

    /**
     * @brief Method to test startCamera method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testStartCamera() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.startCamera(CAMERA_VIEW_REAR);
        verify(mNormalRvcAppServiceManager, atLeast(1)).startCamera(CAMERA_VIEW_REAR);
    }

    /**
     * @brief Method to test stopCamera method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testStopCamera() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.stopCamera();
        verify(mNormalRvcAppServiceManager, atLeast(1)).stopCamera();
    }

    /**
     * @brief Method to test getSurface method.
     */
    @Test
    public void testGetSurface() {
        when(mNormalRvcAppServiceManager.getSurface()).thenReturn(null);
        Surface result = mRvcAppServiceInterface.getSurface();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getCameraStatus method.
     */
    @Test
    public void testGetCameraStatus() {
        when(mNormalRvcAppServiceManager.getCameraStatus()).thenReturn(0);
        int result = mRvcAppServiceInterface.getCameraStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getVideoInputStatus method.
     */
    @Test
    public void testGetVideoInputStatus() {
        when(mNormalRvcAppServiceManager.getVideoInputStatus()).thenReturn(0);
        int result = mRvcAppServiceInterface.getVideoInputStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getHatchOpenedStatus method.
     */
    @Test
    public void testGetHatchOpenedStatus() {
        when(mNormalRvcAppServiceManager.getHatchOpenedStatus()).thenReturn(false);
        boolean result = mRvcAppServiceInterface.getHatchOpenedStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test enableEngineeringMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testEnableEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getEngineeringModeManager()).thenReturn(mEngineeringModeManager);
        boolean result = mRvcAppServiceInterface.enableEngineeringMode();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test disableEngineeringMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testDisableEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getEngineeringModeManager()).thenReturn(mEngineeringModeManager);
        boolean result = mRvcAppServiceInterface.disableEngineeringMode();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test getEngineeringModeManager method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test(expected = NullPointerException.class)
    public void testGetEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        IEngineeringModeInterface result = mRvcAppServiceInterface.getEngineeringMode();
        Assert.assertEquals(new EngineeringModeInterface(mIEngineeringMode), result);
    }

    /**
     * @brief Method to test isEngineeringMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testIsEngineeringMode() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getEngineeringModeManager()).thenReturn(mEngineeringModeManager);
        boolean result = mRvcAppServiceInterface.isEngineeringMode();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test addDtcListener method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testAddDtcListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getDtcManager()).thenReturn(mDtcManager);
        mRvcAppServiceInterface.addDtcListener(null);
        verify(mDtcManager, atLeast(1)).registerAsyncConnection(null);
    }

    /**
     * @brief Method to test removeDtcListener method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testRemoveDtcListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getDtcManager()).thenReturn(mDtcManager);
        mRvcAppServiceInterface.removeDtcListener(null);
        verify(mDtcManager, atLeast(1)).unregisterAsyncConnection(null);
    }

    /**
     * @brief Method to test getDiagnostic method.
     */
    @Test
    public void testGetDiagnostic() {
        mRvcAppServiceInterface.getDiagnostic();
        assertNotNull(mRvcAppServiceInterface.getDiagnostic());
    }

    /**
     * @brief Method to test addHatchStatusListener method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testAddHatchStatusListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.addHatchStatusListener(mHatchOpenStatusListener);
        verify(mNormalRvcAppServiceManager, atLeast(1)).registerAsyncConnectionForHatch(mHatchOpenStatusListener);
    }

    /**
     * @brief Method to test addTouchControl StatusListener method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testAddTouchControlListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.addTouchControlListener(mTouchControlInfoListener);
        verify(mNormalRvcAppServiceManager, atLeast(1)).registerAsyncConnectionForTouchControl(mTouchControlInfoListener);
    }

    /**
     * @brief Method to test removeTouchControlStatus method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testRemoveTouchControlStatusListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.removeTouchControlListener(mTouchControlInfoListener);
        verify(mNormalRvcAppServiceManager, atLeast(1)).unregisterAsyncConnectionForTouchControl(mTouchControlInfoListener);
    }

    /**
     * @brief Method to test removeHatchStatusListener method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testRemoveHatchStatusListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.removeHatchStatusListener(mHatchOpenStatusListener);
        verify(mNormalRvcAppServiceManager, atLeast(1)).unregisterAsyncConnectionForHatch(mHatchOpenStatusListener);
    }

    /**
     * @brief Method to test getZoomManager method.
     */
    @Test
    public void testGetZoomManager() {
        mRvcAppServiceInterface.getZoomManager();
        assertNotNull(mRvcAppServiceInterface.getZoomManager());
    }

    /**
     * @brief Method to test getTouchControlStatus method.
     */
    @Test
    public void testGetTouchControlStatus() {
        mRvcAppServiceInterface.getTouchControlStatus();
        assertNotNull(mRvcAppServiceInterface.getTouchControlStatus());
    }

    /**
     * @brief Method to test getTouchManager method.
     */
    @Test
    public void testGetTouchManager() {
        mRvcAppServiceInterface.getTouchManager();
        assertNotNull(mRvcAppServiceInterface.getTouchManager());
    }

    /**
     * @brief Method for reflection of private variable.
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mRvcAppServiceInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * Method to test get display view method
     */
    @Test
    public void getDisplayView_Test() throws Exception {
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        Field field = mNormalRvcAppServiceManager.getClass().getDeclaredField("mNormalRvcService");
        field.setAccessible(true);
        field.set(mNormalRvcAppServiceManager, mock(INormalRVCService.class));

        mRvcAppServiceInterface.getDisplayView();
        int result = mRvcAppServiceInterface.getDisplayView();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test addShiftLeverPositionStatusListener method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testAddShiftLeverPositionStatusListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.addShiftLeverPositionStatusListener(mShiftLeverPositionListener);
        verify(mNormalRvcAppServiceManager, atLeast(1)).registerAsyncConnectionForShiftLeverPositionStatus(mShiftLeverPositionListener);
    }

    /**
     * @brief Method to test removeShiftLeverPositionStatusListener method.
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testRemoveShiftLeverPositionStatusListener() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.removeShiftLeverPositionStatusListener(mShiftLeverPositionListener);
        verify(mNormalRvcAppServiceManager, atLeast(1)).unregisterAsyncConnectionForShiftLeverPositionStatus(mShiftLeverPositionListener);
    }

    /**
     * @brief Method to test getVehicleConfigurationMatch method.
     */
    @Test
    public void test_getVehicleConfigurationMatch() {
        mRvcAppServiceInterface.getVehicleConfigurationMatch();
    }

    /**
     * @brief Method to test getFrontCameraManager method.
     */
    @Test
    public void test_getFrontCameraManager() {
        mRvcAppServiceInterface.getFrontCameraManager();
    }

    /**
     * @brief Method to test getVehicleModel method.
     */
    @Test
    public void test_getVehicleModel()throws Exception {
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(mock(FeatureSetServiceManager.class));
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface,mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.getVehicleModel();
    }

    /**
     * @brief Method to test getParkingAssistanceManager method.
     */
    @Test
    public void test_getParkingAssistanceManager() {
        mRvcAppServiceInterface.getParkingAssistanceManager();
    }

    /**
     * @brief Method to test getICameraOptionsManager method.
     */
    @Test
    public void test_getICameraOptionsManager() throws RemoteException {
        mRvcAppServiceInterface.getICameraOptionsManager();
    }

    /**
     * @brief Method to test getAuxCameraAvailability method.
     */
    @Test
    public void test_getAuxCameraAvailability() {
        mRvcAppServiceInterface.getAuxCameraAvailability();
    }

    /**
     * @brief Method to test getTrailerSvcAvailability method.
     */
    @Test
    public void test_getTrailerSvcAvailability() throws Exception{
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(mock(FeatureSetServiceManager.class));
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface,mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.getTrailerSvcAvailability();
    }

    /**
     * @brief Method to test getTrgAvailability method.
     */
    @Test
    public void test_getTrgAvailability() throws Exception {
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        Field field = mNormalRvcAppServiceManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field.setAccessible(true);
        field.set(mNormalRvcAppServiceManager, mock(FeatureSetServiceManager.class));


        mRvcAppServiceInterface.getTrgAvailability();
    }

    /**
     * @brief Method to test getBackupCamAvailability method.
     */
    @Test
    public void test_getBackupCamAvailability() {
        mRvcAppServiceInterface.getBackupCamAvailability();
    }

    /**
     * @brief Method to test getPnetVehicleModel method.
     */
    @Test
    public void test_getPnetVehicleModel() throws Exception {
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(mock(FeatureSetServiceManager.class));
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface,mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.getPnetVehicleModel();
    }

    /**
     * @brief Method to test getSurroundViewCamAvailability method.
     */
    @Test
    public void test_getSurroundViewCamAvailability() throws Exception {
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(mock(FeatureSetServiceManager.class));
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface,mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.getSurroundViewCamAvailability();
    }

    /**
     * @brief Method to test getChmslCamAvailability method.
     */
    @Test
    public void test_getChmslCamAvailability() throws Exception{
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(mock(FeatureSetServiceManager.class));
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface,mNormalRvcAppServiceManager);
        mRvcAppServiceInterface.getChmslCamAvailability();
    }

    /**
     * @brief Method to test getTrailerSvcSettingsProgramStatus method.
     */
    @Test
    public void test_getTrailerSvcSettingsProgramStatus() throws Exception {
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        Field field = mNormalRvcAppServiceManager.getClass().getDeclaredField("mCameraSettingsManager");
        field.setAccessible(true);
        field.set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));

        mRvcAppServiceInterface.getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @brief Method to test removeMoreCamsStatusListener method.
     */
    @Test
    public void test_removeMoreCamsStatusListener() {
        mRvcAppServiceInterface.removeMoreCamsStatusListener(mock(IMoreCamsStatusListener.class));
    }

    /**
     * @brief Method to test getFavouriteCameraList method.
     */
    @Test
    public void test_getFavouriteCameraList() throws Exception {
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        Field field = mNormalRvcAppServiceManager.getClass().getDeclaredField("mFeatureSetServiceManager");
        field.setAccessible(true);
        field.set(mNormalRvcAppServiceManager, mock(FeatureSetServiceManager.class));
        mRvcAppServiceInterface.getFavouriteCameraList();
    }

    /**
     * @brief Method to test getTrailerSvcConnectionStatus method.
     */
    @Test
    public void test_getTrailerSvcConnectionStatus() throws Exception {
        mRvcAppServiceInterface.getTrailerSvcConnectionStatus();
    }

    /**
     * @brief Method to test sendMoreCamsCloseButtonPressedStatusToDaemon method.
     */
    @Test
    public void test_sendMoreCamsCloseButtonPressedStatusToDaemon() {
        mRvcAppServiceInterface.sendMoreCamsCloseButtonPressedStatusToDaemon();
    }

    /**
     * @brief Method to test getForwardCamAvailability method.
     */
    @Test
    public void test_getForwardCamAvailability() {
        mRvcAppServiceInterface.getForwardCamAvailability();
    }

    /**
     * @brief Method to test getAuxCameraButtonStatus method.
     */
    @Test
    public void test_getAuxCameraButtonStatus() {
        mRvcAppServiceInterface.getAuxCameraButtonStatus();
    }
    /**
     * @brief Method to test getThaStatus method.
     */
    @Test
    public void test_getThaStatus() {
        mRvcAppServiceInterface.getThaStatus();
    }
    /**
     * @brief Method to test getGearEngagedStatus method.
     */
    @Test
    public void test_getGearEngagedStatus() {
        mRvcAppServiceInterface.getGearEngagedStatus();
    }
    /**
     * @brief Method to test getCameraIconStatus method.
     */
    @Test
    public void test_getCameraIconStatus() {
        mRvcAppServiceInterface.getCameraIconStatus();
    }

    /**
     * @brief Method to test getOptionalCameraValues method.
     */
    @Test
    public void test_getOptionalCameraValues() {
        mRvcAppServiceInterface.getOptionalCameraValues();
    }

    /**
     * @brief Method to test addTrgLockOutStatusListener method.
     */
    @Test
    public void test_addTrgLockOutStatusListener() throws Exception {
        doNothing().when(mNormalRvcAppServiceManager).registerAsyncConnectionForTrgLockOutStatus(any());
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);

        mRvcAppServiceInterface.addTrgLockOutStatusListener(mock(ITrgLockOutPopupStatusListener.class));
    }

    /**
     * @brief Method to test addTrgLockOutStatusListener method.
     */
    @Test
    public void test_removeTrgLockOutStatusListener() {
        mRvcAppServiceInterface.removeTrgLockOutStatusListener(mock(ITrgLockOutPopupStatusListener.class));
    }

    /**
     * @brief Method to test addSvcCameraIconStatusListener method.
     */
    @Test
    public void test_addSvcCameraIconStatusListener() throws Exception {

        doNothing().when(mNormalRvcAppServiceManager).registerAsyncConnectionForCameraIconStatus(any());
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);

        mRvcAppServiceInterface.addSvcCameraIconStatusListener(mock(ISvcCameraIconStatusListener.class));
    }

    /**
     * @brief Method to test removeSvcCameraIconStatusListener method.
     */
    @Test
    public void test_removeSvcCameraIconStatusListener() {
        mRvcAppServiceInterface.removeSvcCameraIconStatusListener(mock(ISvcCameraIconStatusListener.class));
    }

    /**
     * @brief Method to test getTrgLockOutPopupStatus method.
     */
    @Test
    public void test_getTrgLockOutPopupStatus() throws Exception {
        mRvcAppServiceInterface.getTrgLockOutPopupStatus();
    }

    /**
     * @brief Method to test setMoreCamsSelectedCategory method.
     */
    @Test
    public void test_setMoreCamsSelectedCategory() {
        mRvcAppServiceInterface.setMoreCamsSelectedCategory(1);
    }

    /**
     * @brief Method to test getMoreCamsSelectedCategory method.
     */
    @Test
    public void test_getMoreCamsSelectedCategory() {
        mRvcAppServiceInterface.getMoreCamsSelectedCategory();
    }

    /**
     * @brief Method to test setIsMoreCamsPopupActive method.
     */
    @Test
    public void test_setIsMoreCamsPopupActive() {
        mRvcAppServiceInterface.setIsMoreCamsPopupActive(true);
    }

    /**
     * @brief Method to test setIsFinishHmiSequenceStarted method.
     */
    @Test
    public void test_setIsFinishHmiSequenceStarted() {
        mRvcAppServiceInterface.setIsFinishHmiSequenceStarted(true);
    }

    /**
     * @brief Method to test getAuxCameraActivationStatus method.
     */
    @Test
    public void test_getAuxCameraActivationStatus() {
        mRvcAppServiceInterface.getAuxCameraActivationStatus();
    }

    /**
     * @brief Method to test getSystemConfigChangedStatus method.
     */
    @Test
    public void test_getSystemConfigChangedStatus() {
        mRvcAppServiceInterface.getSystemConfigChangedStatus();
    }

    /**
     * @brief Method to test getLastStartedOptionalCamera method.
     */
    @Test
    public void test_getLastStartedOptionalCamera() {
        mRvcAppServiceInterface.getLastStartedOptionalCamera();
    }

    /**
     * @brief Method to test getDisplayView method.
     */
    @Test
    public void test_getDisplayView() {
        mRvcAppServiceInterface.getDisplayView();
    }

    /**
     * @brief Method to test addDisplayViewListener method.
     */
    @Test
    public void test_addDisplayViewListener() throws Exception {
        doNothing().when(mNormalRvcAppServiceManager).registerDisplayViewChangedStatus(any());
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);

        mRvcAppServiceInterface.addDisplayViewListener(mock(IDisplayViewListenerInterface.class));
    }

    /**
     * @brief Method to test removeDisplayViewListener method.
     */
    @Test
    public void test_removeDisplayViewListener() {
        mRvcAppServiceInterface.removeDisplayViewListener(mock(IDisplayViewListenerInterface.class));
    }

    /**
     * @brief Method to test getReverseGearActivatedStatus method.
     */
    @Test
    public void test_getReverseGearActivatedStatus() {
        mRvcAppServiceInterface.getReverseGearActivatedStatus();
    }

    /**
     * @brief Method to test isAllCamerasAreClosed method.
     */
    @Test
    public void test_isAllCamerasAreClosed() throws Exception {
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        Field field = mNormalRvcAppServiceManager.getClass().getDeclaredField("mNormalRvcService");
        field.setAccessible(true);
        field.set(mNormalRvcAppServiceManager, mock(INormalRVCService.class));
        mRvcAppServiceInterface.isAllCamerasAreClosed();
    }

    /**
     * @brief Method to test isTrailerHitchAssistFunctionAvailable method.
     */
    @Test
    public void test_isTrailerHitchAssistFunctionAvailable() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mRvcAppServiceInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable()).thenReturn(false);
        boolean isTrailerHitchAssistFunctionAvailable = mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable();
        Assert.assertEquals(false, isTrailerHitchAssistFunctionAvailable);
    }
}