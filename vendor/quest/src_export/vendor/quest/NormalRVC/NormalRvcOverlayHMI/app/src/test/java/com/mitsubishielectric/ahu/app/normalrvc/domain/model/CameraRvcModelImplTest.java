/**
 * @file CameraRvcModelImplTest.java
 * @brief Test class for CameraRvcModelImpl.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy S Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.domain.model;

import android.content.Context;
import android.os.RemoteException;
import android.view.Surface;

import com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.CameraRvcPresenterImpl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraZoomManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IParkAssistanceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceBaseAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITouchManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.HashMap;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STARTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_UNAVAILABLE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.SURROUND_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IOptionalCameraTypes.CAMERA_TARGET_OPTION_SUB1;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ITrailerCameraLaunchViews.DEFAULT_VIEW;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25_MODEL_YEAR;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.PROMASTER;
import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
/**
 * @brief Test for CameraRvcModelImpl class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class CameraRvcModelImplTest {

    CameraRvcModelImpl.CameraAppOptionListenerStub mCameraAppOptionListenerStub;
    CameraRvcModelImpl.DisplayViewListenerInterface mDisplayViewListenerInterface;
    CameraRvcModelImpl.TrgLockOutStatusListenerStub mTrgLockOutStatusListenerStub;
    CameraRvcModelImpl.MoreCamsStatusListenerStub mMoreCamsStatusListenerStub;
    /**
     * variable to store object of CameraRvcModelImpl.
     */
    @InjectMocks
    private CameraRvcModelImpl mCameraRvcModelImpl;
    /**
     * variable to store object of CameraRvcPresenterImpl.
     */
    @Mock
    private CameraRvcPresenterImpl mCameraRvcPresenterImpl;
    /**
     * mock variable to store object of Context.
     */
    @Mock
    private Context mContext;
    /**
     * mock variable to store object of IRvcAppServiceCameraInterface.
     */
    @Mock
    private IRvcAppServiceCameraInterface mRvcAppServiceCameraInterface;
    /**
     * mock variable to store object of NormalRvcServiceInterface.
     */
    @Mock
    private NormalRvcServiceInterface mNormalRvcServiceInterface;
    /**
     * variable to store object of IRvcAppServiceBaseAidl.
     */
    @Mock
    private IRvcAppServiceBaseAidl mRvcAppServiceBaseAidl;
    /**
     * mock variable to store object of Surface.
     */
    @Mock
    private Surface mSurface;
    /**
     * variable to store object of ICameraZoomManager.
     */
    @Mock
    private ICameraZoomManager mCameraZoomManager;
    /**
     * variable to store object of ICameraAppOptionsManager.
     */
    @Mock
    private ICameraAppOptionsManager mCameraAppOptionsManager;
    /**
     * variable to store object of IParkingAssistanceManager.
     */
    @Mock
    private IParkAssistanceManager mParkingAssistanceManager;
    /**
     * variable to store object of ICameraAppOptionsStatusListener.
     */
    @Mock
    private ICameraAppOptionsStatusListener mCameraOptionStateListener;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        mCameraAppOptionListenerStub = mCameraRvcModelImpl.new CameraAppOptionListenerStub();
        mDisplayViewListenerInterface = mCameraRvcModelImpl.new DisplayViewListenerInterface();
        mTrgLockOutStatusListenerStub = mCameraRvcModelImpl.new TrgLockOutStatusListenerStub();
        mMoreCamsStatusListenerStub = mCameraRvcModelImpl.new MoreCamsStatusListenerStub();
    }

    /**
     * @brief Method to test initialize method.
     */
    @Test
    public void test_initialize() {
        mCameraRvcModelImpl.initialize(mContext);
    }

    /**
     * @brief Method to test start camera method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_startCamera() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        int camera = SURROUND_VIEW_CAMERA;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.startCamera(camera);
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).startCamera(camera);
    }

    /**
     * @brief Method to test start camera method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_startCamera_remoteexception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        int camera = SURROUND_VIEW_CAMERA;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).startCamera(camera);
        mCameraRvcModelImpl.startCamera(camera);
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).startCamera(camera);
    }

    /**
     * @brief Method to test get surface method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getSurface() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getSurface()).thenReturn(mSurface);
        assertEquals(mSurface, mCameraRvcModelImpl.getSurface());
    }

    /**
     * @brief Method to test get surface method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getSurface_remoteexception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getSurface();
        mCameraRvcModelImpl.getSurface();
    }

    /**
     * @brief Method to test get camera status method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCameraStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getCameraStatus()).thenReturn(CAMERA_STARTED);
        assertEquals(CAMERA_STARTED, mCameraRvcModelImpl.getCameraStatus());
    }

    /**
     * @brief Method to test get camera status method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCameraStatus_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getCameraStatus();
        mCameraRvcModelImpl.getCameraStatus();
    }

    /**
     * @brief Method to test get video input status method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getVideoInputStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getVideoInputStatus()).thenReturn(CAMERA_UNAVAILABLE);
        assertEquals(CAMERA_UNAVAILABLE, mCameraRvcModelImpl.getVideoInputStatus());
    }

    /**
     * @brief Method to test get video input status method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getVideoInputStatus_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getVideoInputStatus();
        mCameraRvcModelImpl.getVideoInputStatus();
    }

    /**
     * @brief Method to test stop camera method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_stopCamera() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.stopCamera();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).stopCamera();
    }

    /**
     * @brief Method to test stop camera method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_stopCamera_remoteexception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).stopCamera();
        mCameraRvcModelImpl.stopCamera();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).stopCamera();
    }

    /**
     * @brief Method to test get hatch open method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getHatchOpenedStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getHatchOpenedStatus();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getHatchOpenedStatus();
    }

    /**
     * @brief Method to test get hatch open method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getHatchOpenedStatus_remoteexception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getHatchOpenedStatus();
        mCameraRvcModelImpl.getHatchOpenedStatus();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getHatchOpenedStatus();
    }

    /**
     * @brief Method to test get vehicle model method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getVehicleModel() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getVehicleModel();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getVehicleModel();
    }

    /**
     * @brief Method to test get vehicle model method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getVehicelModel_remoteexception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getVehicleModel();
        mCameraRvcModelImpl.getVehicleModel();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getVehicleModel();
    }

    /**
     * @brief Method to test get camera type method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCameraType() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getCameraType();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getCameraType();
    }

    /**
     * @brief Method to test get camera touch control status method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getTouchControlStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getTouchControlStatus();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getTouchControlStatus();
    }

    /**
     * @brief Method to test get camera type method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCameraType_remoteexception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getCameraType();
        mCameraRvcModelImpl.getCameraType();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getCameraType();
    }

    /**
     * @brief Method to test get zoom button status method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getZoomButtonStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        int ZOOM_VAL = CONST_ONE;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getZoomManager()).thenReturn(mCameraZoomManager);
        when(mCameraZoomManager.getZoomButtonStatus()).thenReturn(ZOOM_VAL);
        assertEquals(ZOOM_VAL, mCameraRvcModelImpl.getZoomButtonStatus());
    }

    /**
     * @brief Method to test onCameraStatusSet method.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_onCameraStatusSet() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        CameraRvcModelImpl.RvcAppServiceListenerStub rvcAppServiceListenerStub = mCameraRvcModelImpl.new RvcAppServiceListenerStub();
        rvcAppServiceListenerStub.onCameraStatusSet(CAMERA_ACTIVATED);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyCameraStatus(CAMERA_ACTIVATED);
    }

    /**
     * @brief Method to test onVideoInputMissing method.
     */
    @Test
    public void test_OnVideoInputMissing() {
        boolean miss = true;
        CameraRvcModelImpl.DtcListenerStub dtcListenerStub = mCameraRvcModelImpl.new DtcListenerStub();
        dtcListenerStub.onVideoInputMissing(miss);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyVideoInputMissing(miss);
    }

    /**
     * @brief Method to test onStatusPam method.
     */
    @Test
    public void test_onStatusPam() throws RemoteException {
        byte[] statusPam = new byte[CONST_ONE];
        CameraRvcModelImpl.ParkAssistanceListenerStub mParkAssistanceListener = mCameraRvcModelImpl.new ParkAssistanceListenerStub();
        mParkAssistanceListener.onStatusPam(statusPam);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).onStatusPam(statusPam);
    }

    /**
     * @brief Method to test onHatchStatusChanged method.
     */
    @Test
    public void test_OnHatchStatusChanged() throws RemoteException {
        boolean hatch = true;
        CameraRvcModelImpl.HatchStatusListenerStub hatchListenerStub = mCameraRvcModelImpl.new HatchStatusListenerStub();
        hatchListenerStub.onHatchStatusChanged(hatch);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyHatchStatusChanged(hatch);
    }

    /**
     * @brief Method to test onZoomButtonStatusUpdate method.
     */
    @Test
    public void test_OnZoomButtonStatusUpdate() throws RemoteException {
        int zoom = CONST_ONE;
        CameraRvcModelImpl.ZoomButtonListenerStub zoomListenerStub = mCameraRvcModelImpl.new ZoomButtonListenerStub();
        zoomListenerStub.onZoomButtonStatusUpdate(zoom);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyZoomButtonStatusUpdate(zoom);
    }

    /**
     * @brief Method to test OnRoleChanged method.
     */
    @Test
    public void test_OnRoleChanged() throws RemoteException {
        CameraRvcModelImpl.TouchInfoListenerStub zoomListenerStub = mCameraRvcModelImpl.new TouchInfoListenerStub();
        zoomListenerStub.onRoleChanged();
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).onRoleChanged();
    }

    /**
     * @brief Method to test deInitialize method.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_deInitialize() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceBaseAidl").set(mCameraRvcModelImpl, mRvcAppServiceBaseAidl);
        setReflectPrivateField("mNormalRvcServiceInterface").set(mCameraRvcModelImpl, mNormalRvcServiceInterface);
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getZoomManager()).thenReturn(mCameraZoomManager);
        when(mRvcAppServiceCameraInterface.getParkingAssistanceManager()).thenReturn(mParkingAssistanceManager);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mCameraAppOptionsManager);
        mCameraRvcModelImpl.deInitialize();
        Mockito.verify(mNormalRvcServiceInterface, times(CONST_ONE)).unbindRvcAppService();
    }


    /**
     * @brief Method to test deInitialize method when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_deInitialize_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceBaseAidl").set(mCameraRvcModelImpl, mRvcAppServiceBaseAidl);
        setReflectPrivateField("mNormalRvcServiceInterface").set(mCameraRvcModelImpl, mNormalRvcServiceInterface);
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getZoomManager()).thenReturn(mCameraZoomManager);
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).unregisterAsyncConnection(ArgumentMatchers.<IRvcAppServiceListener>any());
        mCameraRvcModelImpl.deInitialize();
    }

    /**
     * @brief Method to test onParkInfo method.
     */
    @Test
    public void test_OnParkInfo() throws RemoteException {
        byte[] parkInfo = new byte[CONST_ONE];
        CameraRvcModelImpl.ParkAssistanceListenerStub mParkAssistanceListener = mCameraRvcModelImpl.new ParkAssistanceListenerStub();
        mParkAssistanceListener.onParkInfo(parkInfo);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).onParkInfo(parkInfo);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mCameraRvcModelImpl.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test get optional camera
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getOptionalCamera() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        byte[] CAM_OPT_VAL = new byte[]{CONST_ZERO, CONST_ONE};
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mCameraAppOptionsManager);
        when(mCameraAppOptionsManager.getCameraOptions()).thenReturn(CAM_OPT_VAL);
        assertEquals(CAM_OPT_VAL, mCameraRvcModelImpl.getOptionalCamera());
    }

    /**
     * @brief Method to test get optional camera when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getOptionalCamera_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mCameraAppOptionsManager);
        doThrow(RemoteException.class).when(mCameraAppOptionsManager).getCameraOptions();
        mCameraRvcModelImpl.getOptionalCamera();
        verify(mCameraAppOptionsManager, times(CONST_ONE)).getCameraOptions();
    }

    /**
     * @brief Method to test get optional camera when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getOptionalCamera_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, null);
        mCameraRvcModelImpl.getOptionalCamera();
    }

    /**
     * @brief Method to test notify optional camera status.
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_notifyOptionalCamStatus() throws RemoteException {
        int status = CAMERA_UNAVAILABLE;
        int camera = CAMERA_TARGET_OPTION_SUB1;
        CameraRvcModelImpl.CameraAppOptionListenerStub optionalCamListenerStub = mCameraRvcModelImpl.new CameraAppOptionListenerStub();
        optionalCamListenerStub.onCameraStatusSet(status, camera);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyOptionalCamStatus(status, camera);
    }

    /**
     * @brief Method to test notify Trailer camera status.
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_notifyTrailerCamStatus() throws RemoteException {
        int info = NormalRvcAppServiceConstants.ITrailerSettingsStatus.PROGRAMMED;
        int view = NormalRvcAppServiceConstants.ITrailerCameraViewType.VIEW_SVC_1;
        CameraRvcModelImpl.CameraAppOptionListenerStub optionalCamListenerStub = mCameraRvcModelImpl.new CameraAppOptionListenerStub();
        optionalCamListenerStub.onTrailerViewStatusChanged(info, view);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyTrailerCamStatus(info, view);
    }

    /**
     * @brief Method to test start optional camera
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_startOptionalCamera() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        int camera = CAMERA_TARGET_OPTION_SUB1;
        int view = DEFAULT_VIEW;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraRvcModelImpl, DJ);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mCameraAppOptionsManager);
        mCameraRvcModelImpl.startOptionalCamera(camera, view);
    }

    /**
     * @brief Method to test start optional camera
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_startOptionalCamera_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        int camera = CAMERA_TARGET_OPTION_SUB1;
        int view = DEFAULT_VIEW;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, null);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraRvcModelImpl, PROMASTER);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mCameraAppOptionsManager);
        mCameraRvcModelImpl.startOptionalCamera(camera, view);
    }

    /**
     * @brief Method to test start optional camera when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_startOptionalCamera_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mCameraAppOptionsManager);
        doThrow(RemoteException.class).when(mCameraAppOptionsManager).start(CAMERA_TARGET_OPTION_SUB1, DEFAULT_VIEW);
        mCameraRvcModelImpl.startOptionalCamera(CAMERA_TARGET_OPTION_SUB1, DEFAULT_VIEW);
    }

    /**
     * @Test Method to test get aux camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getAuxCameraAvailability() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        HashMap hashMap = new HashMap();
        byte[] CAM_OPT_VAL = new byte[]{CONST_ZERO, CONST_ONE};
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mCameraAppOptionsManager);
        when(mCameraAppOptionsManager.getCameraOptions()).thenReturn(CAM_OPT_VAL);
        when(mRvcAppServiceCameraInterface.getAuxCameraAvailability()).thenReturn(hashMap);
        assertEquals(hashMap, mCameraRvcModelImpl.getAuxCameraAvailability());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getAuxCameraAvailability_remotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getAuxCameraAvailability();
        mCameraRvcModelImpl.getAuxCameraAvailability();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getAuxCameraAvailability();
    }

    /**
     * @Test Method to test get trailersvc  camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrailerSvcAvailability() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        assertFalse(mCameraRvcModelImpl.getTrailerSvcAvailability());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrailerSvcAvailabilityremotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getTrailerSvcAvailability();
        mCameraRvcModelImpl.getTrailerSvcAvailability();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getTrailerSvcAvailability();
    }

    /**
     * @Test Method to test get trailersvc  camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getBackupCamAvailability() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        assertFalse(mCameraRvcModelImpl.getBackupCamAvailability());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getBackupCamAvailabilityremotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getBackupCamAvailability();
        mCameraRvcModelImpl.getBackupCamAvailability();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getBackupCamAvailability();
    }

    /**
     * @Test Method to test get trailersvc  camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getSurroundViewCamAvailability() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        assertFalse(mCameraRvcModelImpl.getSurroundViewCamAvailability());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getSurroundViewCamAvailabilityremotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getSurroundViewCamAvailability();
        mCameraRvcModelImpl.getSurroundViewCamAvailability();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getSurroundViewCamAvailability();
    }

    /**
     * @Test Method to test get trailersvc  camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrgAvailability() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        assertFalse(mCameraRvcModelImpl.getTrgAvailability());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrgAvailabilityremotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getTrgAvailability();
        mCameraRvcModelImpl.getTrgAvailability();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getTrgAvailability();
    }

    /**
     * @Test Method to test get trailersvc  camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getCargoCamAvailability() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        assertFalse(mCameraRvcModelImpl.getCargoCamAvailability());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getCargoCamAvailabilityremotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getChmslCamAvailability();
        mCameraRvcModelImpl.getCargoCamAvailability();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getChmslCamAvailability();
    }

    /**
     * @Test Method to test get trailersvc  camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrailerSvcSettingsProgramStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        assertFalse(mCameraRvcModelImpl.getTrailerSvcSettingsProgramStatus());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrailerSvcSettingsProgramStatusremotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getTrailerSvcSettingsProgramStatus();
        mCameraRvcModelImpl.getTrailerSvcSettingsProgramStatus();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @Test Method to test get trailersvc  camera availability
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrailerSvcConnectionStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        assertFalse(mCameraRvcModelImpl.getTrailerSvcConnectionStatus());
    }

    /**
     * @Test Method to test get aux camera availability when remote exception is thrown.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_getTrailerSvcConnectionStatusremotexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getTrailerSvcConnectionStatus();
        mCameraRvcModelImpl.getTrailerSvcConnectionStatus();
        verify(mRvcAppServiceCameraInterface, times(CONST_ONE)).getTrailerSvcConnectionStatus();
    }

    /**
     * @brief Method to test get aux camera activation status method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getAuxCameraActivationStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getAuxCameraActivationStatus()).thenReturn(false);
        assertEquals(false, mCameraRvcModelImpl.getAuxCameraActivationStatus());
    }

    /**
     * @brief Method to test getMoreCamsSelectedCategory method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getMoreCamsSelectedCategory() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getMoreCamsSelectedCategory()).thenReturn(0);
        assertEquals(0, mCameraRvcModelImpl.getMoreCamsSelectedCategory());
    }

    /**
     * @brief Method to test getMoreCamsSelectedCategory method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getMoreCamsSelectedCategory_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getMoreCamsSelectedCategory();
        mCameraRvcModelImpl.getMoreCamsSelectedCategory();
    }

    /**
     * @brief Method to test get aux camera activation status method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getAuxCameraActivationStatus_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getAuxCameraActivationStatus();
        mCameraRvcModelImpl.getAuxCameraActivationStatus();
    }

    /**
     * @brief Method to test get camera icon status method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCameraIconStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        HashMap hashMap = new HashMap();
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getCameraIconStatus()).thenReturn(hashMap);
        assertEquals(hashMap, mCameraRvcModelImpl.getCameraIconStatus());
    }

    /**
     * @brief Method to test get camera icon status null method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCameraIconStatus_Null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        HashMap hashMap = null;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getCameraIconStatus()).thenReturn(hashMap);
        assertEquals(hashMap, mCameraRvcModelImpl.getCameraIconStatus());
    }

    /**
     * @brief Method to test get camera icon status method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCameraIconStatus_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getCameraIconStatus();
        mCameraRvcModelImpl.getCameraIconStatus();
    }

    /**
     * @brief Method to test getForwardCamAvailability method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getForwardCamAvailability() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean forwardFacingCamAvailability = false;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getForwardCamAvailability()).thenReturn(forwardFacingCamAvailability);
        assertEquals(forwardFacingCamAvailability, mCameraRvcModelImpl.getForwardCamAvailability());
    }

    /**
     * @brief Method to test getForwardCamAvailability is true method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getForwardCamAvailability_true() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean forwardFacingCamAvailability = true;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getForwardCamAvailability()).thenReturn(forwardFacingCamAvailability);
        assertEquals(forwardFacingCamAvailability, mCameraRvcModelImpl.getForwardCamAvailability());
    }

    /**
     * @brief Method to test getForwardCamAvailability  method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getForwardCamAvailability_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getForwardCamAvailability();
        mCameraRvcModelImpl.getForwardCamAvailability();
    }

    /**
     * @brief Method to test get OptionalCamera Values method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getOptionalCameraValues() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        HashMap hashMap = new HashMap();
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getOptionalCameraValues()).thenReturn(hashMap);
        assertEquals(hashMap, mCameraRvcModelImpl.getOptionalCameraValues());
    }

    /**
     * @brief Method to test get optional camera values for null values method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getOptionalCameraValues_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        HashMap status = null;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getOptionalCameraValues()).thenReturn(status);
        assertEquals(status, mCameraRvcModelImpl.getOptionalCameraValues());
    }

    /**
     * @brief Method to test get camera optional camera values method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getOptionalCameraValues_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getOptionalCameraValues();
        mCameraRvcModelImpl.getOptionalCameraValues();
    }

    /**
     * @brief Method to test getTrgLockOutStatus method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getTrgLockOutStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean trgStatus = false;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mCameraRvcModelImpl.getTrgLockOutStatus()).thenReturn(trgStatus);
        assertEquals(trgStatus, mCameraRvcModelImpl.getTrgLockOutStatus());
    }

    /**
     * @brief Method to test getTrgLockOutStatus is true method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getTrgLockOutStatus_true() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean trgStatus = true;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mCameraRvcModelImpl.getTrgLockOutStatus()).thenReturn(trgStatus);
        assertEquals(trgStatus, mCameraRvcModelImpl.getTrgLockOutStatus());
    }

    /**
     * @brief Method to test getTrgLockOutStatus method when remote exception is thrown.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getTrgLockOutStatus_remoteexception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getTrgLockOutPopupStatus();
        mCameraRvcModelImpl.getTrgLockOutStatus();
    }

    /**
     * @brief Method to test svcCameraIconStatusChanged method.
     * @throws RemoteException Handles unhandled RemoteException
     */
    @Test
    public void test_svcCameraIconStatusChanged() throws RemoteException {
        boolean status = true;
        int iconGroup = 0;
        CameraRvcModelImpl.CameraIconStatusListenerStub cameraIconStatusListenerStub = mCameraRvcModelImpl.new CameraIconStatusListenerStub();
        cameraIconStatusListenerStub.svcCameraIconStatusChanged(iconGroup, status);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyCameraIconStatus(iconGroup, status);
    }

    /**
     * @brief Method to test status all cameras are closed method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_ALlCameraAreClosed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean cameraStatus = false;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mCameraRvcModelImpl.isAllCamerasAreClosed()).thenReturn(cameraStatus);
        assertEquals(cameraStatus, mCameraRvcModelImpl.getTrgLockOutStatus());
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).isAllCamerasAreClosed();
        mCameraRvcModelImpl.isAllCamerasAreClosed();
    }

    /**
     * @brief Method to test status all cameras are closed method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_ALlCameraAreClosed_false() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean cameraStatus = false;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mCameraRvcModelImpl.isAllCamerasAreClosed()).thenReturn(cameraStatus);
        assertEquals(mCameraRvcModelImpl.getTrgLockOutStatus(), cameraStatus);
    }

    /**
     * @brief Method to test onLeverPositionStatusChanged method.
     */
    @Test
    public void test_onLeverPositionStatusChanged() throws RemoteException {
        int status = CONST_ONE;
        CameraRvcModelImpl.ShiftLeverPositionListenerStub shiftLeverPositionListenerStub = mCameraRvcModelImpl.new ShiftLeverPositionListenerStub();
        shiftLeverPositionListenerStub.onLeverPositionStatusChanged(status);
        verify(mCameraRvcPresenterImpl, times(CONST_ONE)).notifyLeverPositionChanged(status);
    }

    /**
     * @brief Method to test getPnetVehicleModel method.
     */
    @Test
    public void test_getPnetVehicleModel() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getPnetVehicleModel();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getPnetVehicleModel();
        mCameraRvcModelImpl.getPnetVehicleModel();
    }

    /**
     * @brief Method to test ogetPnetVehicleModel for null value method.
     */
    @Test
    public void test_getPnetVehicleModel_null() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, null);
        mCameraRvcModelImpl.getPnetVehicleModel();
    }

    /**
     * @brief Method to test getReverseGearActivatedStatus method.
     */
    @Test
    public void test_getReverseGearActivatedStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getReverseGearActivatedStatus();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getReverseGearActivatedStatus();
        mCameraRvcModelImpl.getReverseGearActivatedStatus();
    }

    /**
     * @brief Method to test getDisplayView method.
     */
    @Test
    public void test_getDisplayView() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getDisplayView();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getDisplayView();
        mCameraRvcModelImpl.getDisplayView();
    }

    /**
     * @brief Method to test getLastStartedOptionalCamera method.
     */
    @Test
    public void test_getLastStartedOptionalCamera() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getLastStartedOptionalCamera();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getLastStartedOptionalCamera();
        mCameraRvcModelImpl.getLastStartedOptionalCamera();
    }

    /**
     * @brief Method to test getSystemConfigChangedStatus method.
     */
    @Test
    public void test_getSystemConfigChangedStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getSystemConfigChangedStatus();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getSystemConfigChangedStatus();
        mCameraRvcModelImpl.getSystemConfigChangedStatus();
    }

    /**
     * @brief Method to test setIsFinishHmiSequenceStarted method.
     */
    @Test
    public void test_setIsFinishHmiSequenceStarted() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.setIsFinishHmiSequenceStarted(true);

        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).setIsFinishHmiSequenceStarted(anyBoolean());
        mCameraRvcModelImpl.setIsFinishHmiSequenceStarted(true);

    }

    /**
     * @brief Method to test setIsMoreCamsPopupActive method.
     */
    @Test
    public void test_setIsMoreCamsPopupActive() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.setIsMoreCamsPopupActive(true);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).setIsMoreCamsPopupActive(true);
        mCameraRvcModelImpl.setIsMoreCamsPopupActive(true);
    }

    /**
     * @brief Method to test setMoreCamsSelectedCategory method.
     */
    @Test
    public void test_setMoreCamsSelectedCategory() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.setMoreCamsSelectedCategory(7);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).setMoreCamsSelectedCategory(7);
        mCameraRvcModelImpl.setMoreCamsSelectedCategory(7);
    }

    /**
     * @brief Method to test sendMoreCamsCloseButtonPressedStatusToDaemon method.
     */
    @Test
    public void test_sendMoreCamsCloseButtonPressedStatusToDaemon() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.sendMoreCamsCloseButtonPressedStatusToDaemon();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).sendMoreCamsCloseButtonPressedStatusToDaemon();
        mCameraRvcModelImpl.sendMoreCamsCloseButtonPressedStatusToDaemon();
    }

    /**
     * @brief Method to test getFavCamType method.
     */
    @Test
    public void test_getFavCamType() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getFavCamType();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getFavouriteCameraList();
        mCameraRvcModelImpl.getFavCamType();
    }

    /**
     * @brief Method to test notifyTrailerSvcConnectionStatus method.
     */
    @Test
    public void test_notifyTrailerSvcConnectionStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraAppOptionListenerStub.notifyTrailerSvcConnectionStatus(true);
    }

    /**
     * @brief Method to test notifyAuxCameraButtonStatus method.
     */
    @Test
    public void test_notifyAuxCameraButtonStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraAppOptionListenerStub.notifyAuxCameraButtonStatus(1);
    }
    /**
     * @brief Method to test notifyThaStatus method.
     */
    @Test
    public void test_notifyThaStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraAppOptionListenerStub.notifyThaStatus(1);
    }

    /**
     * @brief Method to test notifyGearEngagedStatus method.
     */
    @Test
    public void test_notifyGearEngagedStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraAppOptionListenerStub.notifyGearEngagedStatus(1);
    }

    /**
     * @brief Method to test onDisplayViewChanged method.
     */
    @Test
    public void test_onDisplayViewChanged() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mDisplayViewListenerInterface.onDisplayViewChanged(1);
    }

    /**
     * @brief Method to test onDisplayViewChanged method.
     */
    @Test
    public void test_onDisplayViewChanged_else() throws Exception {
        setReflectPrivateField("mCameraRvcPresenter").set(mCameraRvcModelImpl, null);
        mDisplayViewListenerInterface.onDisplayViewChanged(1);
    }

    /**
     * @brief Method to test notifyTrgLockOutPopupStatusChange method.
     */
    @Test
    public void test_notifyTrgLockOutPopupStatusChange() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mTrgLockOutStatusListenerStub.notifyTrgLockOutPopupStatusChange(true);
    }

    /**
     * @brief Method to test notifyMoreCamsStatusChanged method.
     */
    @Test
    public void test_notifyMoreCamsStatusChanged() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mMoreCamsStatusListenerStub.notifyMoreCamsStatusChanged(1, 2);
    }

    /**
     * @brief Method to test updateStatusPam method.
     */
    @Test
    public void test_updateStatusPam() throws Exception {
        mCameraRvcModelImpl.updateStatusPam();
    }

    /**
     * @brief Method to test updateParkInfoStatus method.
     */
    @Test
    public void test_updateParkInfoStatus() throws Exception {
        mCameraRvcModelImpl.updateParkInfoStatus();
    }

    /**
     * @brief Method to test setZoomButtonPressState method.
     */
    @Test
    public void test_setZoomButtonPressState() throws Exception {
        mCameraRvcModelImpl.setZoomButtonPressState(true);
    }

    /**
     * @brief Method to test getVehicleConfigurationMatch method.
     */
    @Test
    public void test_getVehicleConfigurationMatch() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getVehicleConfigurationMatch();
    }

    /**
     * @brief Method to test getAuxCameraButtonStatus method.
     */
    @Test
    public void test_getAuxCameraButtonStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getAuxCameraButtonStatus();
    }
    /**
     * @brief Method to test getThaStatus method.
     */
    @Test
    public void test_getThaStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getThaStatus();
    }

    /**
     * @brief Method to test getGearEngagedStatus method.
     */
    @Test
    public void test_getGearEngagedStatus() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getGearEngagedStatus();
    }

    /**
     * @brief Method to test setTouchEvent method.
     */
    @Test
    public void test_setTouchEvent() throws Exception {
        mRvcAppServiceCameraInterface = mock(IRvcAppServiceCameraInterface.class);
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        ITouchManager iTouchManager = mock(ITouchManager.class);
        when(mRvcAppServiceCameraInterface.getTouchManager()).thenReturn(iTouchManager);
        doNothing().when(iTouchManager).OnTouchEvent(true, mock(PointValues.class));
        mCameraRvcModelImpl.setTouchEvent(true, mock(PointValues.class));
    }
    /**
     * @brief  Method to test isVehicleModelSupported method.
     */
    @Test
    public void test_isVehicleModelSupported_if() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mVehicleModel").set(mCameraRvcModelImpl,DT25);
        setReflectPrivateField("mVehicleModelYear").set(mCameraRvcModelImpl,DT25_MODEL_YEAR);
        mCameraRvcModelImpl.isVehicleModelSupported();
    }
    /**
     * @brief  Method to test isVehicleModelSupported method.
     */    @Test
    public void test_isVehicleModelSupported_else() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mPnetVehicleModel").set(mCameraRvcModelImpl,DT);
                mCameraRvcModelImpl.isVehicleModelSupported();
    }

    /**
     * @brief Method to test getVehicleModelYear method.
     */
    @Test
    public void test_getVehicleModelYear() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        mCameraRvcModelImpl.getVehicleModelYear();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getVehicleModelYear();
        mCameraRvcModelImpl.getVehicleModelYear();
    }

    /**
     * @brief Method to test getCameraLaunchMode method.
     */
    @Test
    public void test_getCameraLaunchMode() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mock(ICameraAppOptionsManager.class));
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getICameraOptionsManager();
        mCameraRvcModelImpl.getCameraLaunchMode();
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, null);
        mCameraRvcModelImpl.getCameraLaunchMode();
    }

    /**
     * @brief Method to test setCameraLaunchMode method.
     */
    @Test
    public void test_setCameraLaunchMode() throws Exception {
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mRvcAppServiceCameraInterface.getICameraOptionsManager()).thenReturn(mock(ICameraAppOptionsManager.class));
        mCameraRvcModelImpl.setCameraLaunchMode(6);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getICameraOptionsManager();
        mCameraRvcModelImpl.setCameraLaunchMode(6);
    }

    /**
     * @brief Method to test trailer hitch assist function available method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_TrailerHitchAssistFunctionAvailable() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean isTrailerHitchAssistFunctionAvailable = true;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mCameraRvcModelImpl.isTrailerHitchAssistFunctionAvailable()).thenReturn(isTrailerHitchAssistFunctionAvailable);
        assertEquals(true, mCameraRvcModelImpl.isTrailerHitchAssistFunctionAvailable());
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).isTrailerHitchAssistFunctionAvailable();
        mCameraRvcModelImpl.isTrailerHitchAssistFunctionAvailable();
    }

    /**
     * @brief Method to test trailer hitch assist function available method.
     * @throws RemoteException Handles unhandled RemoteException
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException Handles unhandled IllegalAccessException
     */
    @Test
    public void test_TrailerHitchAssistFunctionAvailable_false() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        boolean isTrailerHitchAssistFunctionAvailable = false;
        setReflectPrivateField("mRvcAppServiceCameraInterface").set(mCameraRvcModelImpl, mRvcAppServiceCameraInterface);
        when(mCameraRvcModelImpl.isTrailerHitchAssistFunctionAvailable()).thenReturn(isTrailerHitchAssistFunctionAvailable);
        assertEquals(mCameraRvcModelImpl.isTrailerHitchAssistFunctionAvailable(), isTrailerHitchAssistFunctionAvailable);
    }

}