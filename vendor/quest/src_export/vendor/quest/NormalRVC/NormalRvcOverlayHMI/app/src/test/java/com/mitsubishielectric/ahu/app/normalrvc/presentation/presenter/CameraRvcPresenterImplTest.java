/**
 * @file       CameraRvcPresenterImplTest.java
 * @brief      Test class for CameraRvcPresenterImpl.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter;

import android.content.Context;
import android.view.Surface;

import com.mitsubishielectric.ahu.app.normalrvc.domain.model.ICameraRvcModel;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.view.ICameraRvcView;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.BIND_SUCCESS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STARTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_UNAVAILABLE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_DIGITAL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IGearEngagedStatus.INITIALIZE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IOptionalCameraTypes.CAMERA_TARGET_OPTION_SUB1;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ITrailerCameraLaunchViews.DEFAULT_VIEW;
import static org.junit.Assert.*;
import static org.mockito.Mockito.times;

/**
 * @brief Test for CameraRvcPresenterImpl class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class CameraRvcPresenterImplTest {

    /**
     * variable to store object of CameraRvcPresenterImpl.
     */
    @InjectMocks
    private CameraRvcPresenterImpl mCameraRvcPresenterImpl;
    /**
     * mock variable to store object of ICameraRvcView.
     */
    @Mock
    private ICameraRvcView mCameraRvcView;

    /**
     * mock variable to store object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * mock variable to store object of ICameraRvcModel.
     */
    @Mock
    private ICameraRvcModel mCameraRvcModel;

    /**
     * mock variable to store object of Surface.
     */
    @Mock
    private Surface mSurface;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        setReflectPrivateField("mCameraRvcModel").set(mCameraRvcPresenterImpl, mCameraRvcModel);
    }

    /**
     * @brief  Method to test initialize method.
     */
    @Test
    public void test_initialize() {
        mCameraRvcPresenterImpl.initialize(mContext);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).initialize(mContext);
    }

    /**
     * @brief  Method to test update bind status method.
     */
    @Test
    public void test_updateBindStatus() {
        mCameraRvcPresenterImpl.updateBindStatus(BIND_SUCCESS);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).updateBindStatus(BIND_SUCCESS);
    }

    /**
     * @brief  Method to test start camera method.
     */
    @Test
    public void test_startCamera() {
        mCameraRvcPresenterImpl.startCamera(REAR_VIEW_CAMERA_DIGITAL);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).startCamera(REAR_VIEW_CAMERA_DIGITAL);
    }

    /**
     * @brief  Method to test get surface method.
     */
    @Test
    public void test_getSurface() {
        Mockito.when(mCameraRvcModel.getSurface()).thenReturn(mSurface);
        assertEquals(mSurface, mCameraRvcPresenterImpl.getSurface());
    }

    /**
     * @brief  Method to test get camera status method.
     */
    @Test
    public void test_getCameraStatus() {
        Mockito.when(mCameraRvcModel.getCameraStatus()).thenReturn(CAMERA_STARTED);
        assertEquals(CAMERA_STARTED, mCameraRvcPresenterImpl.getCameraStatus());
    }

    /**
     * @brief  Method to test get video input status method.
     */
    @Test
    public void test_getVideoInputStatus() {
        Mockito.when(mCameraRvcModel.getVideoInputStatus()).thenReturn(CAMERA_UNAVAILABLE);
        assertEquals(CAMERA_UNAVAILABLE, mCameraRvcPresenterImpl.getVideoInputStatus());
    }

    /**
     * @brief  Method to test getAuxCameraButtonStatus method.
     */
    @Test
    public void test_getAuxCameraButtonStatus() {
        Mockito.when(mCameraRvcModel.getAuxCameraButtonStatus()).thenReturn(CAMERA_UNAVAILABLE);
        assertEquals(CAMERA_UNAVAILABLE, mCameraRvcPresenterImpl.getAuxCameraButtonStatus());
    }
    /**
     * @brief  Method to test getThaStatus method.
     */
    @Test
    public void test_getThaStatus() {
        Mockito.when(mCameraRvcModel.getThaStatus()).thenReturn(CAMERA_UNAVAILABLE);
        assertEquals(CAMERA_UNAVAILABLE, mCameraRvcPresenterImpl.getThaStatus());
    }

    /**
     * @brief  Method to test getGearEngagedStatus method.
     */
    @Test
    public void test_getGearEngagedStatus() {
        Mockito.when(mCameraRvcModel.getGearEngagedStatus()).thenReturn(INITIALIZE);
        assertEquals(INITIALIZE, mCameraRvcPresenterImpl.getGearEngagedStatus());
    }

    /**
     * @brief  Method to test stop camera method.
     */
    @Test
    public void test_stopCamera() {
        mCameraRvcPresenterImpl.stopCamera();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).stopCamera();
    }

    /**
     * @brief  Method to test get hatch opened status method.
     */
    @Test
    public void test_getHatchOpenedStatus() {
        mCameraRvcPresenterImpl.getHatchOpenedStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getHatchOpenedStatus();
    }

    /**
     * @brief  Method to test getVehicleConfigurationMatch  method.
     */
    @Test
    public void test_getVehicleConfigurationMatch() {
        mCameraRvcPresenterImpl.getVehicleConfigurationMatch();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getVehicleConfigurationMatch();
    }

    /**
     * @brief  Method to test get touch control status status method.
     */
    @Test
    public void test_getZoomButtonStatus() {
        mCameraRvcPresenterImpl.getZoomButtonStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getZoomButtonStatus();
    }

    /**
     * @brief  Method to test set zoom status status method.
     */
    @Test
    public void test_setZoomButtonStatus() throws Exception {
        boolean ispressed = true;
        mCameraRvcPresenterImpl.setZoomButtonPressState(ispressed);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setZoomButtonPressState(ispressed);
    }

    /**
     * @brief  Method to test set zoom status status method false.
     */
    @Test
    public void test_setZoomButtonStatus_false() throws Exception {
        boolean ispressed = false;
        mCameraRvcPresenterImpl.setZoomButtonPressState(ispressed);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setZoomButtonPressState(ispressed);
    }

    /**
     * @brief  Method to test setIsMoreCamsPopupActive status method.
     */
    @Test
    public void test_setIsMoreCamsPopupActive() throws Exception {
        boolean status = true;
        mCameraRvcPresenterImpl.setIsMoreCamsPopupActive(status);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setIsMoreCamsPopupActive(status);
    }

    /**
     * @brief  Method to test setMoreCamsSelectedCategory method.
     */
    @Test
    public void test_setMoreCamsSelectedCategory() throws Exception {
        int category = 1;
        mCameraRvcPresenterImpl.setMoreCamsSelectedCategory(category);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setMoreCamsSelectedCategory(category);
    }

    /**
     * @brief  Method to test setIsFinishHmiSequenceStarted status method.
     */
    @Test
    public void test_setIsFinishHmiSequenceStarted() throws Exception {
        boolean status = true;
        mCameraRvcPresenterImpl.setIsFinishHmiSequenceStarted(status);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setIsFinishHmiSequenceStarted(status);
    }

    /**
     * @brief  Method to test setIsFinishHmiSequenceStarted status false method.
     */
    @Test
    public void test_setIsFinishHmiSequenceStarted_false() throws Exception {
        boolean status = false;
        mCameraRvcPresenterImpl.setIsFinishHmiSequenceStarted(status);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setIsFinishHmiSequenceStarted(status);
    }

    /**
     * @brief  Method to test set touch control status status method.
     */
    @Test
    public void test_setTouchControlStatus() throws Exception {
        boolean ispressed = true;
        int x = CONST_ONE;
        int y = CONST_ONE;
        PointValues pointValues = new PointValues();
        pointValues.set(x, y);
        mCameraRvcPresenterImpl.setTouchEvent(ispressed, pointValues);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setTouchEvent(ispressed, pointValues);
    }

    /**
     * @brief  Method to test get camera type method.
     */
    @Test
    public void test_getCameraType() {
        mCameraRvcPresenterImpl.getCameraType();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getCameraType();
    }

    /**
     * @brief  Method to test notify camera status method.
     */
    @Test
    public void test_notifyCameraStatus() {
        mCameraRvcPresenterImpl.notifyCameraStatus(CAMERA_STARTED);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyCameraStatus(CAMERA_STARTED);
    }

    /**
     * @brief  Method to test notifyAuxCameraButtonStatus method.
     */
    @Test
    public void test_notifyAuxCameraButtonStatus() {
        mCameraRvcPresenterImpl.notifyAuxCameraButtonStatus(CAMERA_STARTED);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyAuxCameraButtonStatus(CAMERA_STARTED);
    }
    /**
     * @brief  Method to test notifyThaStatus method.
     */
    @Test
    public void test_notifyThaStatus() {
        mCameraRvcPresenterImpl.notifyThaStatus(CAMERA_STARTED);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyThaStatus(CAMERA_STARTED);
    }

    /**
     * @brief  Method to test notifyGearEngagedStatus method.
     */
    @Test
    public void test_notifyGearEngagedStatus() {
        mCameraRvcPresenterImpl.notifyGearEngagedStatus(INITIALIZE);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyGearEngagedStatus(INITIALIZE);
    }

    /**
     * @brief  Method to test notify video input missing method.
     */
    @Test
    public void test_notifyVideoInputMissing() {
        boolean CAMERA_VIDEO_MISSING = true;
        mCameraRvcPresenterImpl.notifyVideoInputMissing(CAMERA_VIDEO_MISSING);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyVideoInputMissing(CAMERA_VIDEO_MISSING);
    }

    /**
     * @brief  Method to test notify hatch status method.
     */
    @Test
    public void test_notifyHatchStatusChanged() {
        boolean HATCH_STATUS = true;
        mCameraRvcPresenterImpl.notifyHatchStatusChanged(HATCH_STATUS);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyHatchStatusChanged(HATCH_STATUS);
    }

    /**
     * @brief  Method to test notifyZoomButtonStatusUpdate method.
     */
    @Test
    public void test_notifyZoomButtonStatusUpdate() {
        int ZOOM_STATUS = CONST_ONE;
        mCameraRvcPresenterImpl.notifyZoomButtonStatusUpdate(ZOOM_STATUS);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyZoomButtonStatusUpdate(ZOOM_STATUS);
    }

    /**
     * @brief  Method to test notifyTrailerSvcConnectionStatus method.
     */
    @Test
    public void test_notifyTrailerSvcConnectionStatus() {
        boolean Status = true;
        mCameraRvcPresenterImpl.notifyTrailerSvcConnectionStatus(Status);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyTrailerSvcConnectionStatus(Status);
    }

    /**
     * @brief  Method to test notifyTrailerSvcConnectionStatus false method.
     */
    @Test
    public void test_notifyTrailerSvcConnectionStatus_false() {
        boolean Status = false;
        mCameraRvcPresenterImpl.notifyTrailerSvcConnectionStatus(Status);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyTrailerSvcConnectionStatus(Status);
    }

    /**
     * @brief  Method to test notifyLockOutPopupStatusChange method.
     */
    @Test
    public void test_notifyLockOutPopupStatusChange() {
        boolean Status = true;
        mCameraRvcPresenterImpl.notifyLockOutPopupStatusChange(Status);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyLockOutPopupStatusChange(Status);
    }

    /**
     * @brief  Method to test notifyLockOutPopupStatusChange false method.
     */
    @Test
    public void test_notifyLockOutPopupStatusChange_false() {
        boolean Status = false;
        mCameraRvcPresenterImpl.notifyLockOutPopupStatusChange(Status);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyLockOutPopupStatusChange(Status);
    }

    /**
     * @brief  Method to test deInitialize method.
     */
    @Test
    public void test_deInitialize() {
        mCameraRvcPresenterImpl.deInitialize();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).deInitialize();
    }

    /**
     * @brief  Method to test vehicle Model method.
     */
    @Test
    public void test_vehicleModel() {
        mCameraRvcPresenterImpl.getVehicleModel();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getVehicleModel();
    }

    /**
     * @brief  Method to test p net vehicle Model method.
     */
    @Test
    public void test_pnetvehicleModel() {
        mCameraRvcPresenterImpl.getPnetVehicleModel();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getPnetVehicleModel();
    }
    /**
     * @brief  Method to test getTouchControlState method.
     */
    @Test
    public void test_getTouchControlState() {
        mCameraRvcPresenterImpl.getTouchControlStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getTouchControlStatus();
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mCameraRvcPresenterImpl.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief  Method to test onParkInfo status method.
     */
    @Test
    public void test_onParkInfo() {
        byte [] parkInfo = new byte[CONST_ONE];
        mCameraRvcPresenterImpl.onParkInfo(parkInfo);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).onParkInfo(parkInfo);
    }

    /**
     * @brief  Method to test onStatusPam status method.
     */
    @Test
    public void test_onStatusPam() {
        byte [] statusPam = new byte[CONST_ONE];
        mCameraRvcPresenterImpl.onStatusPam(statusPam);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).onStatusPam(statusPam);
    }

    /**
     * @brief  Method to test getParkInfoStatus method.
     */
    @Test
    public void test_getParkInfoStatus() {
        mCameraRvcPresenterImpl.updateParkInfoStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).updateParkInfoStatus();
    }

    /**
     * @brief  Method to test getStatusPam method.
     */
    @Test
    public void test_getStatusPam() {
        mCameraRvcPresenterImpl.updateStatusPam();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).updateStatusPam();
    }

    /**
     * @brief  Method to test Role Changed status method.
     */
    @Test
    public void test_onRoleChanged() {
        mCameraRvcPresenterImpl.onRoleChanged();
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).onRoleChanged();
    }

    /**
     * @brief Method to test get optional camera
     */
    @Test
    public void test_getOptionalCamera() {
        mCameraRvcPresenterImpl.getOptionalCamera();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getOptionalCamera();
    }

    /**
     * @brief Method to test getMoreCamsSelectedCategory
     */
    @Test
    public void test_getMoreCamsSelectedCategory() {
        mCameraRvcPresenterImpl.getMoreCamsSelectedCategory();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getMoreCamsSelectedCategory();
    }

    /**
     * @brief Method to test notify optional camera status.
     */
    @Test
    public void test_notifyOptionalCamStatus() {
        int status = CAMERA_UNAVAILABLE;
        int camera = CAMERA_TARGET_OPTION_SUB1;
        mCameraRvcPresenterImpl.notifyOptionalCamStatus(status, camera);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyOptionalCamStatus(status, camera);
    }

    /**
     * @brief Method to test notifyMoreCamPopupActivated status.
     */
    @Test
    public void test_notifyMoreCamPopupActivated() {
        int status = CAMERA_UNAVAILABLE;
        int camera = CAMERA_TARGET_OPTION_SUB1;
        mCameraRvcPresenterImpl.notifyMoreCamPopupActivated(status, camera);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyMoreCamPopupActivated(status, camera);
    }

    /**
     * @brief Method to test notify Trailer Camera Status.
     */
    @Test
    public void test_notifyTrailerCamStatus() {
        int info = NormalRvcAppServiceConstants.ITrailerSettingsStatus.PROGRAMMED;
        int view = NormalRvcAppServiceConstants.ITrailerCameraViewType.VIEW_SVC_1;
        mCameraRvcPresenterImpl.notifyTrailerCamStatus(info, view);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyTrailerCamStatus(info, view);
    }


    /**
     * @brief Method to test start optional camera
     */
    @Test
    public void test_startOptionalCamera() {
        int targetCamera = CAMERA_TARGET_OPTION_SUB1;
        int view = DEFAULT_VIEW;
        mCameraRvcPresenterImpl.startOptionalCamera(targetCamera, view);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).startOptionalCamera(targetCamera, view);
    }

    /**
     * @Test Method to test get aux camera availability
     */
    @Test
    public void test_getAuxCameraAvailability() {
        mCameraRvcPresenterImpl.getAuxCameraAvailability();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getAuxCameraAvailability();
    }

    /**
     * @Test Method to test getForwardCamAvailability
     */
    @Test
    public void test_getForwardCamAvailability() {
        mCameraRvcPresenterImpl.getForwardCamAvailability();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getForwardCamAvailability();
    }

    /**
     * @Test Method to test get trailer camera availability
     */
    @Test
    public void test_getTrailerSvcAvailability() {
        mCameraRvcPresenterImpl.getTrailerSvcAvailability();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getTrailerSvcAvailability();
    }

    /**
     * @Test Method to test get backup camera availability
     */
    @Test
    public void test_getBackupCamAvailability() {
        mCameraRvcPresenterImpl.getBackupCamAvailability();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getBackupCamAvailability();
    }

    /**
     * @Test Method to test get surround camera availability
     */
    @Test
    public void test_getSurroundViewCamAvailability() {
        mCameraRvcPresenterImpl.getSurroundViewCamAvailability();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getSurroundViewCamAvailability();
    }

    /**
     * @Test Method to test get cargo camera availability
     */
    @Test
    public void test_getCargoCamAvailability() {
        mCameraRvcPresenterImpl.getCargoCamAvailability();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getCargoCamAvailability();
    }

    /**
     * @Test Method to test get trg camera availability
     */
    @Test
    public void test_getTrgAvailability() {
        mCameraRvcPresenterImpl.getTrgAvailability();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getTrgAvailability();
    }

    /**
     * @Test Method to test get trg camera availability
     */
    @Test
    public void test_getFavoriteCamList() {
        mCameraRvcPresenterImpl.getFavoriteCamList();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getFavCamType();
    }

    /**
     * @Test Method to test get getTrailerSvcSettingsProgramStatus camera availability
     */
    @Test
    public void test_getTrailerSvcSettingsProgramStatus() {
        mCameraRvcPresenterImpl.getTrailerSvcSettingsProgramStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @Test Method to test get getTrailerSvcSettingsProgramStatus camera availability
     */
    @Test
    public void test_getTrailerSvcConnectionStatus() {
        mCameraRvcPresenterImpl.getTrailerSvcConnectionStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getTrailerSvcConnectionStatus();
    }

    /**
     * @brief  Method to test get aux camera activation status method.
     */
    @Test
    public void test_getAuxCameraActivationStatus() {
        Mockito.when(mCameraRvcModel.getAuxCameraActivationStatus()).thenReturn(false);
        assertEquals(false, mCameraRvcPresenterImpl.getAuxCameraActivationStatus());
    }

    /**
     * @brief  Method to test getTrgLockOut status method.
     */
    @Test
    public void test_getTrgLockOutStatus() {
        Mockito.when(mCameraRvcModel.getTrgLockOutStatus()).thenReturn(false);
        assertEquals(false, mCameraRvcPresenterImpl.getTrgLockOutStatus());
    }

    /**
     * @brief  Method to test getOptionalCameraValues method.
     */
    @Test
    public void test_getOptionalCameraValues() {
        mCameraRvcPresenterImpl.getOptionalCameraValues();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getOptionalCameraValues();
    }

    /**
     * @Test Method to test get getCameraIconStatus method
     */
    @Test
    public void test_getCameraIconStatus() {
        mCameraRvcPresenterImpl.getCameraIconStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getCameraIconStatus();
    }

    /**
     * @Test Method to test get getSystemConfigChangedStatus method
     */
    @Test
    public void test_getSystemConfigChangedStatus() {
        mCameraRvcPresenterImpl.getSystemConfigChangedStatus();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getSystemConfigChangedStatus();
    }

    /**
     * @Test Method to test get getLastStartedOptionalCamera method
     */
    @Test
    public void test_getLastStartedOptionalCamera() {
        mCameraRvcPresenterImpl.getLastStartedOptionalCamera();
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).getLastStartedOptionalCamera();
    }

    /**
     * @Test Method to test notifyCameraIconStatus method
     */
    @Test
    public void test_notifyCameraIconStatus() {
        int iconGroup = 0;
        boolean status = true;
        mCameraRvcPresenterImpl.notifyCameraIconStatus(iconGroup, status);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyCameraIconStatus(iconGroup, status);
    }

    /**
     * Method to test get display view method
     */
    @Test
    public void getDisplayView_Test() {
        mCameraRvcPresenterImpl.getDisplayView();
        Mockito.verify(mCameraRvcModel, times(NormalRvcAppServiceConstants.CONST_ONE)).getDisplayView();
    }

    /**
     * Method to test on display view changed method
     */
    @Test
    public void onDisplayView_Test() {
        mCameraRvcPresenterImpl.getDisplayView();
    }

    /**
     * Method to test get display view method
     */
    @Test
    public void isAllCamerasAreClosed_Test() {
        Mockito.when(mCameraRvcModel.isAllCamerasAreClosed()).thenReturn(false);
        assertEquals(false, mCameraRvcPresenterImpl.isAllCamerasAreClosed());
    }

    /**
     * Method to test get display view method
     */
    @Test
    public void isAllCamerasAreClosed_Test_true() {
        Mockito.when(mCameraRvcModel.isAllCamerasAreClosed()).thenReturn(true);
        assertEquals(true, mCameraRvcPresenterImpl.isAllCamerasAreClosed());
    }

    /**
     * @brief  Method to test notifyLeverPositionChanged method.
     */
    @Test
    public void test_notifyLeverPositionChanged() {
        int LEVER_POSITION = CONST_ONE;
        mCameraRvcPresenterImpl.notifyLeverPositionChanged(LEVER_POSITION);
        Mockito.verify(mCameraRvcView, times(CONST_ONE)).notifyLeverPositionChanged(LEVER_POSITION);
    }

    /**
     * Method to test isTrailerHitchAssistFunctionAvailable method
     */
    @Test
    public void isTrailerHitchAssistFunctionAvailable_Test() {
        Mockito.when(mCameraRvcModel.isTrailerHitchAssistFunctionAvailable()).thenReturn(false);
        assertEquals(false, mCameraRvcPresenterImpl.isTrailerHitchAssistFunctionAvailable());
    }

    /**
     * Method to test isTrailerHitchAssistFunctionAvailable method
     */
    @Test
    public void isTrailerHitchAssistFunctionAvailable_Test_true() {
        Mockito.when(mCameraRvcModel.isTrailerHitchAssistFunctionAvailable()).thenReturn(true);
        assertEquals(true, mCameraRvcPresenterImpl.isTrailerHitchAssistFunctionAvailable());
    }

    /**
     * Method to test get camera launch mode method
     */
    @Test
    public void getCameraLaunchMode_Test() {
        mCameraRvcPresenterImpl.getCameraLaunchMode();
        Mockito.verify(mCameraRvcModel, times(NormalRvcAppServiceConstants.CONST_ONE)).getCameraLaunchMode();
    }

    /**
     * @brief  Method to test setCameraLaunchMode method.
     */
    @Test
    public void test_setCameraLaunchMode() throws Exception {
        int category = 1;
        mCameraRvcPresenterImpl.setCameraLaunchMode(category);
        Mockito.verify(mCameraRvcModel, times(CONST_ONE)).setCameraLaunchMode(category);
    }
}