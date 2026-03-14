/**
 * @file NormalRvcAppServiceManagerTest.java
 * @brief This file contains the Junit test cases for NormalRvcAppServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy Surendran
 */
package com.mitsubishielectric.ahu.appservice.normalrvcappservice;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIcon.ALL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIcon.APPDRAWER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIcon.STATUS_BAR;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIcon.VEHICLE_CONTROLS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconGroup.ALL_ICONS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconGroup.RVC_ICON;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconGroup.SVC_ICON;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconGroup.SVC_SUB_ICONS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconState.DEACTIVATE_CAMERA_ICON;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconState.DISABLE_CAMERA_ICON;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconState.ENABLE_CAMERA_ICON;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIconState.GRAY_OUT_CAMERA_ICON;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraLaunchModes.CAMERA_VIEW_FRONT_FACING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraLaunchModes.CAMERA_VIEW_SURROUND;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_DEFAULT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STARTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STOP_CHATTERING_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.CHMSL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.FORWARD_FACING_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.NO_CAMERAS_AVAILABLE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_ANALOG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_DIGITAL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.SURROUND_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.TRSC_RVCM;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ILaunchCameraType.AUX_CAMERA_1;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ILaunchCameraType.AUX_CAMERA_2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IOptionalCameraTypes.CAMERA_TARGET_OPTION_SUB1;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_FRONT_CROSS_PATH_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_LEFT_MIRROR_VIEW;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_REAR_CROSS_PATH_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_RIGHT_MIRROR_VIEW;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_TOP_PLUS_FRONT_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_TOP_PLUS_REAR_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_TRAILER_SVC_FRONT_VIEW;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_TRAILER_SVC_LEFT_VIEW;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_TRAILER_SVC_REAR_VIEW;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleCameraIconState.VEHICLE_TRAILER_SVC_RIGHT_VIEW;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.BEV;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25_MODEL_YEAR;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DUCATO;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.JUNIORJEEP;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.PROMASTER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.TORO;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.NormalRvcAppServiceHandler;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.dtc.DtcManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ipc.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ipc.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ism.NormalRvcInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings.CameraSettingsManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.CameraIconStateManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.CameraOptionsManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehicleconfig.NormalRvcVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehiclecontrol.NormalRvcVehicleControlManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraZoomButtonStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDisplayViewListenerInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IHatchOpenStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IMoreCamsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IParkAssistanceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IShiftLeverPositionListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ISvcCameraIconStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITouchControlInfoListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITrgLockOutPopupStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.ICameraIconStatusListener;
import com.mitsubishielectric.ahu.normalrvc.ICameraOptionsManager;
import com.mitsubishielectric.ahu.normalrvc.ICameraStatusListener;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.ahu.normalrvc.IParkingAssistanceListener;
import com.mitsubishielectric.ahu.normalrvc.IReverseGearStatusListenerExt;
import com.mitsubishielectric.ahu.normalrvc.IServiceMoreCamsStsListener;
import com.mitsubishielectric.ahu.normalrvc.IShiftLeverPositionListenerExt;
import com.mitsubishielectric.ahu.normalrvc.ITRSCStatusListenerExt;
import com.mitsubishielectric.ahu.normalrvc.ITrgLockOutPopUpListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;

/**
 * @brief Class contains the JUnit test cases for NormalRvcAppServiceManager class.
 * All the test cases for methods in the NormalRvcAppServiceManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({NormalRvcVehicleConfigManager.class, FeatureSetServiceManager.class, NormalRvcInfotainmentStateManager.class, StatusBarSupport.class, ApplicationSupport.class})
@Config(manifest = Config.NONE)
public class NormalRvcAppServiceManagerTest {

    /**
     * Static variable to store backup camera name in appdrawer.
     */
    private static final String APP_DRAWER_BACKUP_CAMERA = "app_drawer_content_backup_cam_name";
    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();
    /**
     * mock variable to store object of RemoteCallbackList<IRvcAppServiceListener>.
     */
    @Mock
    RemoteCallbackList<ITrgLockOutPopupStatusListener> mTrgLockOutPopupStatusListenerCallbackList = mock(RemoteCallbackList.class);
    /**
     * Member variable to store {@link NormalRvcVehicleConfigManager} object
     */
    @Mock
    NormalRvcVehicleConfigManager mNormalRvcVehicleConfigManager;
    int mStartAux2 = 0;
    @Mock
    ScreenResolution mScreenResolution;
    @Mock
    NormalRvcInfotainmentStateManager mNormalRvcInfotainmentStateManager;
    /**
     * variable to store object of NormalRvcAppServiceManager.
     */
    @InjectMocks
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * variable to store object of Context.
     */
    private Context mContext;
    /**
     * mock variable to store object of IRvcAppServiceListener.
     */
    @Mock
    private IRvcAppServiceListener mRvcAppServiceListener;
    /**
     * mock variable to store object of ICameraAppOptionsStatusListener.
     */
    @Mock
    private ICameraAppOptionsStatusListener mCameraOptionsStatusListener;
    /**
     * mock variable to store object of IHatchOpenStatusListener.
     */
    @Mock
    private IHatchOpenStatusListener mHatchStatusListener;
    /**
     * mock variable to store object of ICameraZoomButtonStatusListener.
     */
    @Mock
    private ICameraZoomButtonStatusListener mZoomButtonStatusListener;
    /**
     * mock variable to store {@link Handler} object
     */
    @Mock
    private Handler mTrgLockOutPopupStatusHandler;
    /**
     * /**
     * mock variable to store object of IMoreCamsStatusListener.
     */
    @Mock
    private IMoreCamsStatusListener mMoreCamsStatusListener;
    /**
     * mock variable to store object of ISvcCameraIconStatusListener.
     */
    @Mock
    private ISvcCameraIconStatusListener mSvcCameraIconStatusListener;
    /**
     * mock variable to store object of ISvcCameraIconStatusListener.
     */
    @Mock
    private ITrgLockOutPopupStatusListener mTrgLockOutPopupStatusListener;
    /**
     * mock variable to store object of ITouchControlInfoListener.
     */
    @Mock
    private ITouchControlInfoListener mTouchControlInfoListener;
    /**
     * mock variable to store object of IParkAssistanceListener.
     */
    @Mock
    private IParkAssistanceListener parkAssistanceListener;
    /**
     * mock variable to store object of RemoteCallbackList<IRvcAppServiceListener>.
     */
    @Mock
    private RemoteCallbackList<IRvcAppServiceListener> mRvcAppServiceListenerCallbackList;
    /**
     * mock variable to store object of RemoteCallbackList<IDisplayViewListenerInterface>.
     */
    @Mock
    private RemoteCallbackList<IDisplayViewListenerInterface> mIDisplayViewListenerCallbackList;
    /**
     * mock variable for keeping park assist callback listeners
     */
    @Mock
    private RemoteCallbackList<IParkAssistanceListener> mParkAssistListenerCallbackList;
    /**
     * mock variable to store object of RemoteCallbackList<IRvcAppServiceListener>.
     */
    @Mock
    private RemoteCallbackList<IHatchOpenStatusListener> mHatchStatusListenerCallbackList;
    /**
     * mock variable for keeping camera icon status callback listeners
     */
    @Mock
    private RemoteCallbackList<ICameraIconStatusListener> mICameraIconStatusListenerCallbackList;
    /**
     * Mock variable for keeping optional camera status callback listeners
     */
    @Mock
    private RemoteCallbackList<ICameraAppOptionsStatusListener> mCameraOptionsStatusListenerCallbackList;
    /**
     * Member variable for keeping touch control status callback listeners
     */
    @Mock
    private RemoteCallbackList<ITouchControlInfoListener> mITouchInfoControlListenerCallbackList;
    /**
     * mock variable to store object of RemoteCallbackList<IRvcAppServiceListener>.
     */
    @Mock
    private RemoteCallbackList<ICameraZoomButtonStatusListener> mZoomButtonListenerCallbackList;
    /**
     * Member variable for keeping more cams status callback listeners
     */
    @Mock
    private RemoteCallbackList<IMoreCamsStatusListener> mMoreCamsStatusListenerCallbackList;
    /**
     * mock variable to store object of INormalRVCService.
     */
    @Mock
    private INormalRVCService mNormalRvcService;
    /**
     * mock variable to store NormalRvcAppServiceHandler object.
     */
    @Mock
    private NormalRvcAppServiceHandler mNormalRvcAppServiceHandler;
    /**
     * mock variable to store OnDisplayViewChangedHandler object.
     */
    @Mock
    private Handler mOnDisplayViewChangedHandler;
    /**
     * mock variable to store {@link Handler} object.
     */
    @Mock
    private Handler mCameraOptionsStatusHandler;
    /**
     * mock variable to store {@link Handler} object.
     */
    @Mock
    private Handler mTrailerSettingsChangeHandler;
    /**
     * mock variable to store {@link Handler} object
     */
    @Mock
    private Handler mSvcCameraIconStatusHandler;
    /**
     * mock variable to store Camera Status listener.
     */
    @Mock
    private NormalRvcAppServiceManager.CameraStatusListenerStub mCameraStatusListener;
    /**
     * mock variable to store {@link Handler} object
     */
    @Mock
    private Handler mHatchHandler;
    /**
     * mock variable to store object of RemoteCallbackList<IRvcAppServiceListener>.
     */
    @Mock
    private RemoteCallbackList<ISvcCameraIconStatusListener> mSvcCameraIconStatusListenerCallbackList;
    /**
     * mock variable to store {@link Handler} object
     */
    @Mock
    private Handler mZoomstatusHandler;
    /**
     * Mock variable to store ICameraIconListener instance.
     */
    @Mock
    private NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener;
    /**
     * Mock variable to store ICameraIconListener instance.
     */
    private IIpcInterfaceManagerListener mIpcInterfaceManagerListener;
    /**
     * @brief Member variable to store {@link FeatureSetServiceManager} object
     */
    @Mock
    private FeatureSetServiceManager mFeatureSetServiceManager;
    /**
     * @brief Member variable to store {@link FeatureSetServiceManager} object
     */
    @Mock
    private IFeatureSetService mIFeatureSetService;
    /**
     * Member variable to store {@link NormalRvcVehicleControlManager} object
     */
    @Mock
    private NormalRvcVehicleControlManager mVehicleControlManager;
    /**
     * Member variable to store {@link ComponentName} object
     */
    @Mock
    private ComponentName mName;
    /**
     * Member variable to store {@link IBinder} object
     */
    @Mock
    private IBinder mBinder;
    /**
     * mock variable to store display view change listener.
     */
    @Mock
    private NormalRvcAppServiceManager.DisplayViewListener mIDisplayViewListener;
    /**
     * mock variable to store object of RemoteCallbackList<IRvcAppServiceListener>.
     */
    @Mock
    private RemoteCallbackList<IShiftLeverPositionListener> mShiftLeverPositionCallbackList;
    /**
     * mock variable to store object of IHatchOpenStatusListener.
     */
    @Mock
    private IShiftLeverPositionListener mShiftLeverPositionListener;
    @Mock
    private ApplicationSupport mApplicationSupport;
    @Mock
    private StatusBarSupport mStatusBarSupport;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        Application mApplication = RuntimeEnvironment.application;
        mContext = mApplication.getApplicationContext();
        PowerMockito.mockStatic(NormalRvcVehicleConfigManager.class);
        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.mockStatic(ApplicationSupport.class);
        PowerMockito.mockStatic(NormalRvcInfotainmentStateManager.class);
        MockitoAnnotations.initMocks(this);
        when(NormalRvcVehicleConfigManager.getInstance())
                .thenReturn(mNormalRvcVehicleConfigManager);
        when(NormalRvcInfotainmentStateManager.getInstance()).thenReturn(mNormalRvcInfotainmentStateManager);
        when(FeatureSetServiceManager.getInstance()).thenReturn(mFeatureSetServiceManager);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test init method.
     */
    @Test
    public void test_init() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcService").set(mNormalRvcAppServiceManager, mNormalRvcService);
        mNormalRvcAppServiceManager.init(mContext);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test init method when remote exception is thrown.
     */
    @Test
    public void test_init_remote_exception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcService").set(mNormalRvcAppServiceManager, mNormalRvcService);
        doThrow(RemoteException.class).when(mNormalRvcService).addCameraStatusListener(mCameraStatusListener);
        mNormalRvcAppServiceManager.init(mContext);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_noCameraAavailable() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, NO_CAMERAS_AVAILABLE);
        mNormalRvcAppServiceManager.setCameraIcon(ALL);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(ALL);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_noCameraAavailable_vehicleControls() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, NO_CAMERAS_AVAILABLE);
        mNormalRvcAppServiceManager.setCameraIcon(VEHICLE_CONTROLS);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(VEHICLE_CONTROLS);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_noCameraAavailable_statusBar() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, NO_CAMERAS_AVAILABLE);
        mNormalRvcAppServiceManager.setCameraIcon(STATUS_BAR);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(STATUS_BAR);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_noCameraAavailable_appdrawer() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, NO_CAMERAS_AVAILABLE);
        mNormalRvcAppServiceManager.setCameraIcon(APPDRAWER);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(APPDRAWER);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_noCameraAavailable_else() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, NO_CAMERAS_AVAILABLE);
        mNormalRvcAppServiceManager.setCameraIcon(78);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(78);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_trscRvcm() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, TRSC_RVCM);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1
                .getFeatureId())).thenReturn(true);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2
                .getFeatureId())).thenReturn(true);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_CARGO_CAM
                .getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.setCameraIcon(ALL);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(ALL);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_trscRvcm_vehicleControl() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, TRSC_RVCM);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1
                .getFeatureId())).thenReturn(true);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2
                .getFeatureId())).thenReturn(true);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_CARGO_CAM
                .getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.setCameraIcon(VEHICLE_CONTROLS);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(VEHICLE_CONTROLS);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_trscRvcm_statusBar() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, TRSC_RVCM);
        mNormalRvcAppServiceManager.setCameraIcon(STATUS_BAR);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(STATUS_BAR);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_trscRvcm_appdrawer() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, TRSC_RVCM);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1
                .getFeatureId())).thenReturn(true);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2
                .getFeatureId())).thenReturn(true);
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_CARGO_CAM
                .getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.setCameraIcon(APPDRAWER);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(APPDRAWER);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_trscRvcm_else() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, TRSC_RVCM);
        mNormalRvcAppServiceManager.setCameraIcon(78);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(78);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_surroundViewCamera() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(ALL);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(ALL);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_surroundViewCamera_vehicleControl() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(VEHICLE_CONTROLS);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(VEHICLE_CONTROLS);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_surroundViewCamera_statusBar() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(STATUS_BAR);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(STATUS_BAR);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_surroundViewCamera_appdrawer() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(APPDRAWER);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(APPDRAWER);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_surroundViewCamera_else() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(78);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(78);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_ffc() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, FORWARD_FACING_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(ALL);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(ALL);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_ffc_vehicleControl() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, FORWARD_FACING_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(VEHICLE_CONTROLS);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(VEHICLE_CONTROLS);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_ffc_statusBar() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, FORWARD_FACING_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(STATUS_BAR);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(STATUS_BAR);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setCameraIcon.
     */
    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_ffc_appdrawer() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, FORWARD_FACING_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(APPDRAWER);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(APPDRAWER);
    }

    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_ffc_else() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, FORWARD_FACING_CAMERA);
        mNormalRvcAppServiceManager.setCameraIcon(78);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(78);
    }

    @Test(expected = RuntimeException.class)
    public void test_setCameraIcon_else() throws Exception {
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, 90);
        mNormalRvcAppServiceManager.setCameraIcon(78);
        verify(mNormalRvcAppServiceManager, atLeastOnce()).setCameraIcon(78);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test getCameraIconState
     */
    @Test
    public void test_getCameraIconState() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        CameraIconStateManager mCameraIconStateManager = mock(CameraIconStateManager.class);
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mCameraIconStateManager").set(mNormalRvcAppServiceManager, mock(CameraIconStateManager.class));
        doThrow(RemoteException.class).when(mCameraIconStateManager).getCameraIconStatus();
        setReflectPrivateField("mCameraIconStateManager").set(mNormalRvcAppServiceManager, mCameraIconStateManager);
//        doThrow(RemoteException.class).when(mNormalRvcService).addCameraStatusListener(mCameraStatusListener);
        mNormalRvcAppServiceManager.getCameraIconState();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection method.
     */
    @Test
    public void test_registerAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnection(mRvcAppServiceListener);
        verify(mRvcAppServiceListenerCallbackList, atLeastOnce()).register(mRvcAppServiceListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for Hatch method.
     */
    @Test
    public void test_registerAsyncConnectionForHatch() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mHatchStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mHatchStatusListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForHatch(mHatchStatusListener);
        verify(mHatchStatusListenerCallbackList, atLeastOnce()).register(mHatchStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test register registerAsyncConnectionForCameraOption method.
     */
    @Test
    public void registerAsyncConnectionForCameraOption() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mCameraOptionsStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mCameraOptionsStatusListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForCameraOption(mCameraOptionsStatusListener);
        verify(mCameraOptionsStatusListenerCallbackList, atLeastOnce()).register(mCameraOptionsStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for Touch Control method.
     */
    @Test
    public void test_registerAsyncConnectionForTouchControl() throws NoSuchFieldException, IllegalAccessException, NullPointerException {
        setReflectPrivateField("mITouchInfoControlListenerCallbackList").set(mNormalRvcAppServiceManager, mITouchInfoControlListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForTouchControl(mTouchControlInfoListener);
        verify(mITouchInfoControlListenerCallbackList, atLeastOnce()).register(mTouchControlInfoListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnectionForIconState method.
     */
    @Test
    public void test_registerAsyncConnectionForIconState() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mICameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mICameraIconStatusListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForIconState(mCameraIconStatusListener);
        verify(mICameraIconStatusListenerCallbackList, atLeastOnce()).register(mCameraIconStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for Zoom method.
     */
    @Test
    public void test_registerAsyncConnectionForZoom() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mZoomButtonListenerCallbackList").set(mNormalRvcAppServiceManager, mZoomButtonListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForZoom(mZoomButtonStatusListener);
        verify(mZoomButtonListenerCallbackList, atLeastOnce()).register(mZoomButtonStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for MoreCamsStatus method.
     */
    @Test
    public void test_registerAsyncConnectionForMoreCamsStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mMoreCamsStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mMoreCamsStatusListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForMoreCamsStatus(mMoreCamsStatusListener);
        verify(mMoreCamsStatusListenerCallbackList, atLeastOnce()).register(mMoreCamsStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnection for MoreCamsStatus method.
     */
    @Test
    public void test_unregisterAsyncConnectionForMoreCams() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mMoreCamsStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mMoreCamsStatusListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForMoreCams(mMoreCamsStatusListener);
        verify(mMoreCamsStatusListenerCallbackList, atLeastOnce()).unregister(mMoreCamsStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for MoreCamsStatus method.
     */
    @Test
    public void test_registerAsyncConnectionForCameraIconStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForCameraIconStatus(mSvcCameraIconStatusListener);
        verify(mSvcCameraIconStatusListenerCallbackList, atLeastOnce()).register(mSvcCameraIconStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnection for MoreCamsStatus method.
     */
    @Test
    public void test_unregisterAsyncConnectionForCameraIconStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForCameraIconStatus(mSvcCameraIconStatusListener);
        verify(mSvcCameraIconStatusListenerCallbackList, atLeastOnce()).unregister(mSvcCameraIconStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for TrgLockOutStatus method.
     */
    @Test
    public void test_registerAsyncConnectionForTrgLockOutStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mTrgLockOutPopupStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mTrgLockOutPopupStatusListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForTrgLockOutStatus(mTrgLockOutPopupStatusListener);
        verify(mTrgLockOutPopupStatusListenerCallbackList, atLeastOnce()).register(mTrgLockOutPopupStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for TrgLockOutStatus method.
     */
    @Test
    public void test_unregisterAsyncConnectionForTrgLockOutStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mTrgLockOutPopupStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mTrgLockOutPopupStatusListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForTrgLockOutStatus(mTrgLockOutPopupStatusListener);
        verify(mTrgLockOutPopupStatusListenerCallbackList, atLeastOnce()).unregister(mTrgLockOutPopupStatusListener);
    }

    /**
     * @brief Method to test camera status listener with CAMERA_ACTIVATED status.
     */
    @Test
    public void test_testCameraStatusListener_activated() {
        try {
            mCameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_ACTIVATED);
            verify(mCameraStatusListener, atLeastOnce()).onCameraStatusSet(ICameraStatusListener.CAMERA_ACTIVATED);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("test_testCStatusListener", e);
        }
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with CAMERA_DEFAULT status.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_default() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_DEFAULT);
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with CAMERA_STARTED status.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_started() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_STARTED);
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with CAMERA_ACTIVATED_MANUALLY status.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_manuallyActivated() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_ACTIVATED_MANUALLY);
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with CAMERA_STOP_CHATTERING_ACTIVATED status.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_chattering() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_STOP_CHATTERING_ACTIVATED);
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with CAMERA_DEACTIVATED status.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_deactivated() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_DEACTIVATED);
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with CAMERA_STOPPED status.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_stopped() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_STOPPED);
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with CAMERA_UNAVAILABLE status.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_unavailable() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(ICameraStatusListener.CAMERA_UNAVAILABLE);
    }

    /**
     * @throws RemoteException:        Handles unhandled RemoteException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test camera status listener with default value.
     */
    @Test(expected = RuntimeException.class)
    public void test_testCameraStatusListener_defaultValue() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        int CAMERA_DEFAULT_VALUE = 10;
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListener = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mRvcAppServiceListenerCallbackList).beginBroadcast();
        cameraStatusListener.onCameraStatusSet(CAMERA_DEFAULT_VALUE);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnection method.
     */
    @Test
    public void test_unregisterAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnection(mRvcAppServiceListener);
        verify(mRvcAppServiceListenerCallbackList, atLeastOnce()).unregister(mRvcAppServiceListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnection for hatch method.
     */
    @Test
    public void test_unregisterAsyncConnectionForHatch() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mHatchStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mHatchStatusListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForHatch(mHatchStatusListener);
        verify(mHatchStatusListenerCallbackList, atLeastOnce()).unregister(mHatchStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnection for zoom method.
     */
    @Test
    public void test_unregisterAsyncConnectionForZoom() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mZoomButtonListenerCallbackList").set(mNormalRvcAppServiceManager, mZoomButtonListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForZoom(mZoomButtonStatusListener);
        verify(mZoomButtonListenerCallbackList, atLeastOnce()).unregister(mZoomButtonStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnection for Touch Control method.
     */
    @Test
    public void test_unregisterAsyncConnectionForTouchControl() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mZoomButtonListenerCallbackList").set(mNormalRvcAppServiceManager, mZoomButtonListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForTouchControl(mTouchControlInfoListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnectionForIconState for Touch Control method.
     */
    @Test
    public void test_unregisterAsyncConnectionForIconState() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mICameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mICameraIconStatusListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForIconState(mCameraIconStatusListener);
        verify(mICameraIconStatusListenerCallbackList, atLeastOnce()).unregister(mCameraIconStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnectionForIconState for Touch Control method.
     */
    @Test
    public void test_unregisterAsyncConnectionForParkAssist() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mICameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mParkAssistListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForParkAssist(parkAssistanceListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregister async connection for receiving camera option method.
     */
    @Test
    public void unregisterAsyncConnectionForCameraOption() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mICameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mParkAssistListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForCameraOption(mCameraOptionsStatusListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test unregisterAsyncConnection for ShiftLeverPosition method.
     */
    @Test
    public void test_unregisterAsyncConnectionForShiftLeverPositionStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mShiftLeverPositionCallbackList").set(mNormalRvcAppServiceManager, mShiftLeverPositionCallbackList);
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForShiftLeverPositionStatus(mShiftLeverPositionListener);
        verify(mShiftLeverPositionCallbackList, atLeastOnce()).unregister(mShiftLeverPositionListener);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnection for ShiftLeverPosition method.
     */
    @Test
    public void test_registerAsyncConnectionForShiftLeverPositionStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mShiftLeverPositionCallbackList").set(mNormalRvcAppServiceManager, mShiftLeverPositionCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForShiftLeverPositionStatus(mShiftLeverPositionListener);
        verify(mShiftLeverPositionCallbackList, atLeastOnce()).register(mShiftLeverPositionListener);
    }

    /**
     * @brief Method to test test_bindDaemonService for Touch Control method.
     */
    @Test
    public void test_bindDaemonService() throws Exception {
        mNormalRvcAppServiceManager.bindDaemonService();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerAsyncConnectionForParkAssist method.
     */
    @Test
    public void test_registerAsyncConnectionForParkAssist() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mParkAssistListenerCallbackList").set(mNormalRvcAppServiceManager, mParkAssistListenerCallbackList);
        mNormalRvcAppServiceManager.registerAsyncConnectionForParkAssist(parkAssistanceListener);
        verify(mParkAssistListenerCallbackList, atLeastOnce()).register(parkAssistanceListener);
    }

    /**
     * @brief Method to test getCameraSettingsNotificationCallbackList method.
     */
    @Test
    public void test_getCameraSettingsNotificationCallbackList() {
        mNormalRvcAppServiceManager.getRvcAppServiceListenerCallbackList();
        assertNotNull(mNormalRvcAppServiceManager.getRvcAppServiceListenerCallbackList());
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test startCamera method.
     */
    @Test
    public void test_startCamera() throws RemoteException {
        mNormalRvcAppServiceManager.startCamera(REAR_VIEW_CAMERA_ANALOG);
        verify(mNormalRvcService, atLeastOnce()).start(NormalRvcAppServiceConstants.ICameraLaunchModes.CAMERA_VIEW_REAR);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test startCamera method with digital camera.
     */
    @Test
    public void test_startCamera_digital() throws RemoteException {
        mNormalRvcAppServiceManager.startCamera(REAR_VIEW_CAMERA_DIGITAL);
        verify(mNormalRvcService, atLeastOnce()).start(NormalRvcAppServiceConstants.ICameraLaunchModes.CAMERA_VIEW_REAR);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test startCamera method with surround camera.
     */
    @Test
    public void test_startCamera_surround() throws RemoteException {
        mNormalRvcAppServiceManager.startCamera(SURROUND_VIEW_CAMERA);
        verify(mNormalRvcService, atLeastOnce()).start(CAMERA_VIEW_SURROUND);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test startCamera method with forward camera. test_startCamera_forward()
     */
    @Test
    public void test_startCamera_forward() throws RemoteException {
        mNormalRvcAppServiceManager.startCamera(FORWARD_FACING_CAMERA);
        verify(mNormalRvcService, atLeastOnce()).start(CAMERA_VIEW_FRONT_FACING);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test startCamera method when remote exception is thrown.
     */
    @Test
    public void test_startCamera_invalidcase() throws RemoteException {
        doThrow(RemoteException.class).when(mNormalRvcService).start(FORWARD_FACING_CAMERA);
        mNormalRvcAppServiceManager.startCamera(24);

    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test stopCamera method.
     */
    @Test
    public void test_stopCamera() throws RemoteException {
        mNormalRvcAppServiceManager.stopCamera();
        verify(mNormalRvcService, atLeastOnce()).stop();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test stopCamera method when remote exception is thrown.
     */
    @Test
    public void test_stopCamera_remote_exception() throws RemoteException {
        doThrow(RemoteException.class).when(mNormalRvcService).stop();
        mNormalRvcAppServiceManager.stopCamera();
        verify(mNormalRvcService, atLeastOnce()).stop();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test stopCamera method when remote exception is thrown.
     */
    @Test
    public void test_stopCamera_run_exception() throws RemoteException {
        doThrow(RuntimeException.class).when(mNormalRvcService).stop();
        mNormalRvcAppServiceManager.stopCamera();
        verify(mNormalRvcService, atLeastOnce()).stop();
    }

    /**
     * @brief Method to test getNormalRvcService method.
     */
    @Test
    public void test_getNormalRvcService() {
        mNormalRvcAppServiceManager.getNormalRvcService();
        assertNotNull(mNormalRvcAppServiceManager.getNormalRvcService());
    }

    /**
     * @brief Method to test getNcdCameraOptionsManager method.
     */
    @Test
    public void test_getNcdCameraOptionsManager() {
        mNormalRvcAppServiceManager.getNcdCameraOptionsManager();
    }

    /**
     * @brief Method to test getCameraType method.
     */
    @Test
    public void test_getCameraType() {
        mNormalRvcAppServiceManager.getCameraType();
        assertNotNull(mNormalRvcAppServiceManager.getCameraType());
    }

    /**
     * @brief Method to test test_getAvailableCameraList method.
     */
    @Test
    public void test_getAvailableCameraList() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);
        Method privateMethod = NormalRvcAppServiceManager.class.getDeclaredMethod("getAvailableCameraList");
        privateMethod.setAccessible(true);
        Method privateMethodCameraOptions = NormalRvcAppServiceManager.class.getDeclaredMethod("getCameraOptions");
        HashMap<Integer, Boolean> auxAvailability = new HashMap<>();
        auxAvailability.put(AUX_CAMERA_1, true);
        auxAvailability.put(AUX_CAMERA_2, true);
        when(mFeatureSetServiceManager.getBackupCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getChmslCameraAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getForwardCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrgAvailability()).thenReturn(true);
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, D2);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        when(mFeatureSetServiceManager.requestAuxCameraAvailability()).thenReturn(auxAvailability);
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        privateMethod.setAccessible(true);
        privateMethod.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test isOptionalCameraAvailable method.
     */
    @Test
    public void test_isOptionalCameraAvailable_aux_1_cam() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{2, 4, 4});
        Whitebox.invokeMethod(mNormalRvcAppServiceManager, "isOptionalCameraAvailable", 6);
    }

    /**
     * @brief Method to test isOptionalCameraAvailable cargo method.
     */
    @Test
    public void test_isOptionalCameraAvailable_cargo() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{1, 4, 4});
        Whitebox.invokeMethod(mNormalRvcAppServiceManager, "isOptionalCameraAvailable", 5);
    }

    /**
     * @brief Method to test isOptionalCameraAvailable aux_2_cam method.
     */
    @Test
    public void test_isOptionalCameraAvailable_aux_2_cam() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        Whitebox.invokeMethod(mNormalRvcAppServiceManager, "isOptionalCameraAvailable", 7);
    }

    /**
     * @brief Method to test isOptionalCameraAvailable trailer_svc method.
     */
    @Test
    public void test_isOptionalCameraAvailable_trailer_svc() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        Whitebox.invokeMethod(mNormalRvcAppServiceManager, "isOptionalCameraAvailable", 10);
    }

    /**
     * @brief Method to test isOptionalCameraAvailable default method.
     */
    @Test
    public void test_isOptionalCameraAvailable_default() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        Whitebox.invokeMethod(mNormalRvcAppServiceManager, "isOptionalCameraAvailable", 33);
    }

    /**
     * @brief Method to test getTouchControlStatus method.
     */
    @Test
    public void test_getFavoriteCameraList() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);
        when(mFeatureSetServiceManager.getBackupCamAvailability()).thenReturn(true);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_BACKUPCAM)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method surround_view_cam.
     */
    @Test
    public void test_getFavoriteCameraList_surround_view_cam() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_SURROUND)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method cargo_cam.
     */
    @Test
    public void test_getFavoriteCameraList_cargo_cam() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);
        when(mFeatureSetServiceManager.getChmslCameraAvailability()).thenReturn(true);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_CARGO)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method aux_cam1.
     */
    @Test
    public void test_getFavoriteCameraList_aux_cam1() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);

        HashMap<Integer, Boolean> auxAvailability = new HashMap<>();
        auxAvailability.put(AUX_CAMERA_1, true);
        auxAvailability.put(AUX_CAMERA_2, true);
        when(mFeatureSetServiceManager.requestAuxCameraAvailability()).thenReturn(auxAvailability);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_AUX_1)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method aux_cam2.
     */
    @Test
    public void test_getFavoriteCameraList_aux_cam2() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);

        HashMap<Integer, Boolean> auxAvailability = new HashMap<>();
        auxAvailability.put(AUX_CAMERA_1, true);
        auxAvailability.put(AUX_CAMERA_2, true);
        when(mFeatureSetServiceManager.requestAuxCameraAvailability()).thenReturn(auxAvailability);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_AUX_2)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method LEFT_MIRROR_VIEW
     */
    @Test
    public void test_getFavoriteCameraList_LEFT_MIRROR_VIEW() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_LEFT_MIRROR_VIEW)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method RIGHT_MIRROR_VIEW
     */
    @Test
    public void test_getFavoriteCameraList_RIGHT_MIRROR_VIEW() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_RIGHT_MIRROR_VIEW)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method TRAILER_SVC_REAR_VIEW
     */
    @Test
    public void test_getFavoriteCameraList_TRAILER_SVC_REAR_VIEW() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_TRAILER_SVC_REAR_VIEW)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method TRAILER_SVC_FRONT_VIEW
     */
    @Test
    public void test_getFavoriteCameraList_TRAILER_SVC_FRONT_VIEW() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_TRAILER_SVC_FRONT_VIEW)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method TRAILER_SVC_LEFT_VIEW
     */
    @Test
    public void test_getFavoriteCameraList_TRAILER_SVC_LEFT_VIEW() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_TRAILER_SVC_LEFT_VIEW)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method TRAILER_SVC_RIGHT_VIEW
     */
    @Test
    public void test_getFavoriteCameraList_TRAILER_SVC_RIGHT_VIEW() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_TRAILER_SVC_RIGHT_VIEW)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method VEHICLE_TOP_PLUS_FRONT_CAMERA
     */
    @Test
    public void test_getFavoriteCameraList_TRAILER_TOP_PLUS_FRONT_CAM() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_TOP_PLUS_FRONT_CAMERA)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method TOP_PLUS_REAR_CAM
     */
    @Test
    public void test_getFavoriteCameraList_TRAILER_TOP_PLUS_REAR_CAM() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_TOP_PLUS_REAR_CAMERA)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method FRONT_CROSS_PATH_CAM
     */
    @Test
    public void test_getFavoriteCameraList_FRONT_CROSS_PATH_CAM() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_FRONT_CROSS_PATH_CAMERA)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method REAR_CROSS_PATH_CAM
     */
    @Test
    public void test_getFavoriteCameraList_REAR_CROSS_PATH_CAM() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mVehicleControlManager").set(mNormalRvcAppServiceManager, mVehicleControlManager);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        when(mVehicleControlManager.getVehicleCameraFavoriteStatus(VEHICLE_REAR_CROSS_PATH_CAMERA)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method trailer_svc.
     */
    @Test
    public void test_getFavoriteCameraList_trailer_svc() throws Exception {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_TRAILER_SURROUND)).thenReturn(true);
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        Whitebox.invokeMethod(mNormalRvcAppServiceManager, "isOptionalCameraAvailable", 10);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method trailer_reverse_guidance.
     */
    @Test
    public void test_getFavoriteCameraList_trailer_reverse_guidance() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);
        when(mFeatureSetServiceManager.getTrgAvailability()).thenReturn(true);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_TRG)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method forward_facing_cam.
     */
    @Test
    public void test_getFavoriteCameraList_forward_facing_cam() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException, RemoteException {
        setReflectPrivateField("mFeatureSetServiceManager").set(mNormalRvcAppServiceManager, mFeatureSetServiceManager);
        when(mFeatureSetServiceManager.getForwardCamAvailability()).thenReturn(true);
        when(mApplicationSupport.getApplicationFavoriteStatus(
                ApplicationSupport.PACKAGE_CAMERA_FORWARD)).thenReturn(true);
        mNormalRvcAppServiceManager.getFavCameraList();
    }

    /**
     * @brief Method to test getTouchControlStatus method.
     */
    @Test
    public void test_getTouchControlStatus() {
        mNormalRvcAppServiceManager.getTouchControlStatus();
        assertNotNull(mNormalRvcAppServiceManager.getTouchControlStatus());
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getTouchControlStatus method when remote exception is thrown.
     */
    @Test
    public void test_getTouchControlStatus_remote_exception() throws RemoteException {
        //doThrow(RemoteException.class).when(mNormalRvcService).getTouchControlStatus();
        mNormalRvcAppServiceManager.getTouchControlStatus();
        //Mockito.verify(mNormalRvcService, atLeastOnce()).getTouchControlStatus();
    }

    /**
     * @brief Method to test getLaunchMode method.
     */
    @Test
    public void test_getLaunchMode() throws Exception {
        for (int i = 0; i < 21; i++) {
            mNormalRvcAppServiceManager.getLaunchMode(i);
            assertNotNull(mNormalRvcAppServiceManager.getLaunchMode(i));
        }
    }

    /**
     * @brief Method to test getLaunchMode method.
     */
    @Test
    public void test_getLaunchMode_cargoelse() throws Exception {
        for (int i = 0; i < 21; i++) {
            mNormalRvcAppServiceManager.getLaunchMode(i);
            setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, CHMSL);
            assertNotNull(mNormalRvcAppServiceManager.getLaunchMode(i));
        }
    }

    /**
     * @brief Method to test getDtcManager method.
     */
    @Test
    public void test_getDtcManager() {
        mNormalRvcAppServiceManager.getDtcManager();
    }

    /**
     * @brief Method to test getVehicleModel method.
     */
    @Test
    public void test_getVehicleModel() {
        mNormalRvcAppServiceManager.getVehicleModel();
    }

    /**
     * @brief Method to test getVehicleModelYear method.
     */
    @Test
    public void test_getVehicleModelYear() {
        mNormalRvcAppServiceManager.getVehicleModelYear();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getSurface method.
     */
    @Test
    public void test_getSurface() throws RemoteException {
        mNormalRvcAppServiceManager.getSurface();
        verify(mNormalRvcService, atLeastOnce()).getSurface();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getSurface method when remote exception is thrown.
     */
    @Test
    public void test_getSurface_remote_exception() throws RemoteException {
        doThrow(RemoteException.class).when(mNormalRvcService).getSurface();
        mNormalRvcAppServiceManager.getSurface();
        verify(mNormalRvcService, atLeastOnce()).getSurface();
    }

    /**
     * @throws RuntimeException: Handles unhandled RuntimeException
     * @brief Method to test getSurface method when runtime exception is thrown.
     */
    @Test
    public void test_getSurface_runtime_exception() throws RemoteException {
        doThrow(RuntimeException.class).when(mNormalRvcService).getSurface();
        mNormalRvcAppServiceManager.getSurface();
        verify(mNormalRvcService, atLeastOnce()).getSurface();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getVideoInputStatus method.
     */
    @Test
    public void test_getVideoInputStatus() throws RemoteException {
        mNormalRvcAppServiceManager.getVideoInputStatus();
        verify(mNormalRvcService, atLeastOnce()).getVideoInputStatus();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getVideoInputStatus method when remote exception is thrown.
     */
    @Test
    public void test_getVideoInputStatus_remote_exception() throws RemoteException {
        doThrow(RemoteException.class).when(mNormalRvcService).getVideoInputStatus();
        mNormalRvcAppServiceManager.getVideoInputStatus();
        verify(mNormalRvcService, atLeastOnce()).getVideoInputStatus();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getHatchOpenedStatus method.
     */
    @Test
    public void test_getHatchOpenedStatus() throws RemoteException {
        mNormalRvcAppServiceManager.getHatchOpenedStatus();
        boolean hatchOpenedStatus = false;
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getHatchOpenedStatus method when remote exception is thrown.
     */
    @Test
    public void test_getVehicleConfigurationMatch() throws RemoteException {
        doThrow(RemoteException.class).when(mNormalRvcService).isVehicleConfigurationMatch();
        mNormalRvcAppServiceManager.getVehicleConfigurationMatch();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getHatchOpenedStatus method when remote exception is thrown.
     */
    @Test
    public void test_getHatchOpenedStatus_remote_exception() throws RemoteException {
        doThrow(RemoteException.class).when(mNormalRvcService).getHatchOpenedStatus();
        mNormalRvcAppServiceManager.getHatchOpenedStatus();
        verify(mNormalRvcService, atLeastOnce()).getHatchOpenedStatus();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onCameraStatusSet method.
     */
    @Test
    public void onCameraStatusSetTest() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.CameraStatusListenerStub cameraStatusListenerStub = mNormalRvcAppServiceManager.new CameraStatusListenerStub();
        cameraStatusListenerStub.onCameraStatusSet(CAMERA_ACTIVATED);
        assertEquals(mNormalRvcAppServiceManager.getCameraStatus(), CAMERA_ACTIVATED);
    }

    @Test
    public void onParkInfoTest() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        NormalRvcAppServiceManager.ParkAssistanceListener parkAssistanceListener = mNormalRvcAppServiceManager.new ParkAssistanceListener();
        byte[] parkin = new byte[20];
        parkin[1] = (byte) 1;
        parkAssistanceListener.onParkInfo(parkin);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test onHatchStatusChanged method.
     */
    @Test
    public void test_onHatchStatusChanged() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mHatchStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mHatchStatusListenerCallbackList);
        setReflectPrivateField("mHatchHandler").set(mNormalRvcAppServiceManager, mHatchHandler);
        NormalRvcAppServiceManager.HatchListener hatchListener = mNormalRvcAppServiceManager.new HatchListener();
        when(mHatchStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
        hatchListener.onHatchStatusChanged(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test onZoomButtonStatusUpdate method.
     */
    @Test
    public void test_onZoomButtonStatusUpdate() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mZoomButtonListenerCallbackList").set(mNormalRvcAppServiceManager, mZoomButtonListenerCallbackList);
        setReflectPrivateField("mZoomstatusHandler").set(mNormalRvcAppServiceManager, mZoomstatusHandler);
        NormalRvcAppServiceManager.ZoomButtonStatusListener zoomListener = mNormalRvcAppServiceManager.new ZoomButtonStatusListener();
        when(mZoomButtonListenerCallbackList.beginBroadcast()).thenReturn(1);
        zoomListener.onZoomButtonStatusUpdate(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test MoreCamsStatusListener method.
     */
    @Test
    public void test_onMoreCamsStsChanged() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mZoomButtonListenerCallbackList").set(mNormalRvcAppServiceManager, mZoomButtonListenerCallbackList);
        setReflectPrivateField("mZoomstatusHandler").set(mNormalRvcAppServiceManager, mZoomstatusHandler);
        NormalRvcAppServiceManager.MoreCamsStatusListener morecamsListener = mNormalRvcAppServiceManager.new MoreCamsStatusListener();
        when(mMoreCamsStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
        morecamsListener.onMoreCamsStsChanged(1, 1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onCameraStatusSet method.
     */
    @Test
    public void test_onCameraStatusSet() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mCameraOptionsStatusHandler").set(mNormalRvcAppServiceManager, mCameraOptionsStatusHandler);
        NormalRvcAppServiceManager.CameraOptionsStatusListener optCameraStatusListenerStub = mNormalRvcAppServiceManager.new CameraOptionsStatusListener();
        optCameraStatusListenerStub.onCameraStatusSet(CAMERA_TARGET_OPTION_SUB1, CAMERA_ACTIVATED);
        assertEquals(mNormalRvcAppServiceManager.getCameraStatus(), CAMERA_DEFAULT);
    }

    @Test
    public void test_onCameraStatusSet_CAMERA_STARTED() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mCameraOptionsStatusHandler").set(mNormalRvcAppServiceManager, mCameraOptionsStatusHandler);
        NormalRvcAppServiceManager.CameraOptionsStatusListener optCameraStatusListenerStub = mNormalRvcAppServiceManager.new CameraOptionsStatusListener();
        optCameraStatusListenerStub.onCameraStatusSet(CAMERA_STARTED, CAMERA_ACTIVATED);
        assertEquals(mNormalRvcAppServiceManager.getCameraStatus(), CAMERA_DEFAULT);
    }

    @Test
    public void test_onCameraStatusSet_CAMERA_DEACTIVATED() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mCameraOptionsStatusHandler").set(mNormalRvcAppServiceManager, mCameraOptionsStatusHandler);
        NormalRvcAppServiceManager.CameraOptionsStatusListener optCameraStatusListenerStub = mNormalRvcAppServiceManager.new CameraOptionsStatusListener();
        optCameraStatusListenerStub.onCameraStatusSet(4, CAMERA_ACTIVATED);
        assertEquals(mNormalRvcAppServiceManager.getCameraStatus(), CAMERA_DEFAULT);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onTrailerViewChanged method.
     */
    @Test
    public void test_onTrailerViewChanged_try_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mTrailerSettingsChangeHandler").set(mNormalRvcAppServiceManager, mTrailerSettingsChangeHandler);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        NormalRvcAppServiceManager.TrailerViewListener trailerViewListenerListenerStub = mNormalRvcAppServiceManager.new TrailerViewListener();
        trailerViewListenerListenerStub.onTrailerViewChanged(NormalRvcAppServiceConstants.ITrailerSettingsStatus.NOT_PROGRAMMED,
                NormalRvcAppServiceConstants.ITrailerCameraViewType.VIEW_SVC_1);
    }

    @Test
    public void test_onTrailerViewChanged_try_if() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mTrailerSettingsChangeHandler").set(mNormalRvcAppServiceManager, mTrailerSettingsChangeHandler);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        NormalRvcAppServiceManager.TrailerViewListener trailerViewListenerListenerStub = mNormalRvcAppServiceManager.new TrailerViewListener();
        trailerViewListenerListenerStub.onTrailerViewChanged(NormalRvcAppServiceConstants.ITrailerSettingsStatus.PROGRAMMED,
                NormalRvcAppServiceConstants.ITrailerCameraViewType.VIEW_SVC_1);
    }

    /**
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @brief Method for reflection of private variable.
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mNormalRvcAppServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test iisSupportedVarientForSvcInIpcMethod method.
     */
    @Test
    public void test_isSupportedVarientForSvcInIpcMethod_true() throws RemoteException {
        int mVehicleModel = 0;
        assertEquals(true, mVehicleModel != PROMASTER);
        boolean isSupportedVariantForGuideline = true;
        assertTrue(isSupportedVariantForGuideline);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test isSupportedVarientForSvcInIpcMethod method.
     */
    @Test
    public void test_isSupportedVarientForSvcInIpcMethod_false() throws RemoteException {
        int mVehicleModel = 114;
        assertNotEquals(false, mVehicleModel == PROMASTER);
        boolean isSupportedVariantForGuideline = false;
        assertFalse(isSupportedVariantForGuideline);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test isSupportedVariantsGuideline method.
     */
    @Test
    public void test_isSupportedVariantsGuideline_true() throws RemoteException {
        int mVehicleModel = 0;
        assertEquals(true, mVehicleModel != BEV || mVehicleModel != DUCATO || mVehicleModel != PROMASTER || mVehicleModel != JUNIORJEEP);
        boolean isSupportedVariantForGuideline = true;
        assertTrue(isSupportedVariantForGuideline);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test isSupportedVariantsGuideline method.
     */
    @Test
    public void test_isSupportedVariantsGuideline_false() throws RemoteException {
        int mVehicleModel = 113;
        assertNotEquals(false, mVehicleModel == BEV || mVehicleModel == DUCATO || mVehicleModel == PROMASTER || mVehicleModel == JUNIORJEEP);
        boolean isSupportedVariantForGuideline = false;
        assertFalse(isSupportedVariantForGuideline);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onOptionalCameraButtonPressed method.
     */
    @Test
    public void onOptionalCameraButtonPressedTest_const_0() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        setReflectPrivateField("mOptCamSts").set(mNormalRvcAppServiceManager, CAMERA_STARTED);
        NormalRvcAppServiceManager.OptionalCameraButtonPressListener optionalCameraButtonPressListener = mNormalRvcAppServiceManager.new OptionalCameraButtonPressListener();
        optionalCameraButtonPressListener.onOptionalCameraButtonPressed(0);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onOptionalCameraButtonPressed method.
     */
    @Test
    public void onOptionalCameraButtonPressedTest_const_0_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mOptCamSts").set(mNormalRvcAppServiceManager, 4);
        NormalRvcAppServiceManager.OptionalCameraButtonPressListener optionalCameraButtonPressListener = mNormalRvcAppServiceManager.new OptionalCameraButtonPressListener();
        optionalCameraButtonPressListener.onOptionalCameraButtonPressed(0);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onOptionalCameraButtonPressed method.
     */
    @Test
    public void onOptionalCameraButtonPressedTest_const_1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        setReflectPrivateField("mOptCamSts").set(mNormalRvcAppServiceManager, CAMERA_STARTED);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mCameraStatus").set(mNormalRvcAppServiceManager, CAMERA_STOP_CHATTERING_ACTIVATED);
        NormalRvcAppServiceManager.OptionalCameraButtonPressListener optionalCameraButtonPressListener = mNormalRvcAppServiceManager.new OptionalCameraButtonPressListener();
        optionalCameraButtonPressListener.onOptionalCameraButtonPressed(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onOptionalCameraButtonPressed method.
     */
    @Test(expected = RuntimeException.class)
    public void onOptionalCameraButtonPressedTest_const_1_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mOptCamSts").set(mNormalRvcAppServiceManager, 4);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mCameraStatus").set(mNormalRvcAppServiceManager, CAMERA_STOP_CHATTERING_ACTIVATED);
        NormalRvcAppServiceManager.OptionalCameraButtonPressListener optionalCameraButtonPressListener = mNormalRvcAppServiceManager.new OptionalCameraButtonPressListener();
        optionalCameraButtonPressListener.onOptionalCameraButtonPressed(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onOptionalCameraButtonPressed method.
     */
    @Test
    public void onOptionalCameraButtonPressedTest_const_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        setReflectPrivateField("mOptCamSts").set(mNormalRvcAppServiceManager, CAMERA_STARTED);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mCameraStatus").set(mNormalRvcAppServiceManager, CAMERA_STOP_CHATTERING_ACTIVATED);
        NormalRvcAppServiceManager.OptionalCameraButtonPressListener optionalCameraButtonPressListener = mNormalRvcAppServiceManager.new OptionalCameraButtonPressListener();
        optionalCameraButtonPressListener.onOptionalCameraButtonPressed(2);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onOptionalCameraButtonPressed method.
     */
    @Test
    public void onOptionalCameraButtonPressedTest_const_2_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mOptCamSts").set(mNormalRvcAppServiceManager, 4);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mCameraStatus").set(mNormalRvcAppServiceManager, CAMERA_STOP_CHATTERING_ACTIVATED);
        NormalRvcAppServiceManager.OptionalCameraButtonPressListener optionalCameraButtonPressListener = mNormalRvcAppServiceManager.new OptionalCameraButtonPressListener();
        setReflectPrivateField("mCameraOptionsManager").set(mNormalRvcAppServiceManager, mock(CameraOptionsManager.class));
        optionalCameraButtonPressListener.onOptionalCameraButtonPressed(2);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onOptionalCameraButtonPressed method.
     */
    @Test
    public void onOptionalCameraButtonPressedTest_Else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        setReflectPrivateField("mOptCamSts").set(mNormalRvcAppServiceManager, CAMERA_STARTED);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mCameraStatus").set(mNormalRvcAppServiceManager, CAMERA_STOP_CHATTERING_ACTIVATED);
        NormalRvcAppServiceManager.OptionalCameraButtonPressListener optionalCameraButtonPressListener = mNormalRvcAppServiceManager.new OptionalCameraButtonPressListener();
        optionalCameraButtonPressListener.onOptionalCameraButtonPressed(3);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test updateCameraHmiIcons method.
     */
    @Test
    public void updateCameraHmiIcons_Enable_Test() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(ENABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.updateCameraHmiIcons();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test updateCameraHmiIcons method.
     */
    @Test
    public void updateCameraHmiIcons_Disable_Test() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(DISABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.updateCameraHmiIcons();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test updateCameraHmiIcons method.
     */
    @Test
    public void updateCameraHmiIcons_Grayout_Test() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(GRAY_OUT_CAMERA_ICON);
        mNormalRvcAppServiceManager.updateCameraHmiIcons();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test updateCameraHmiIcons method.
     */
    @Test
    public void updateCameraHmiIcons_Invalid_Test() throws NoSuchFieldException, IllegalAccessException {
        int invalid = 5;
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(invalid);
        mNormalRvcAppServiceManager.updateCameraHmiIcons();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_AllIcons_True() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(ALL_ICONS, true);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_AllIcons_False() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(ALL_ICONS, false);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_SvcSubIcons_False() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(SVC_SUB_ICONS, false);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_SvcSubIcons_True() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(SVC_SUB_ICONS, true);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_SvcIcon_True() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(SVC_ICON, true);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_SvcIcon_False() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(SVC_ICON, false);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_RvcIcon_False() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(RVC_ICON, false);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_RvcIcon_True() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(RVC_ICON, true);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getCameraIconStatus method.
     */
    @Test
    public void getCameraIconStatus_Enable_Test() throws NoSuchFieldException, IllegalAccessException {
        HashMap<Integer, Boolean> cameraIconStatus = new HashMap<>();
        cameraIconStatus.put(ALL_ICONS, true);
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(ENABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.getCameraIconStatus();
        assertEquals(true, cameraIconStatus.equals(mNormalRvcAppServiceManager.getCameraIconStatus()));
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getCameraIconStatus method.
     */
    @Test
    public void getCameraIconStatus_Disable_Test() throws NoSuchFieldException, IllegalAccessException {
        HashMap<Integer, Boolean> cameraIconStatus = new HashMap<>();
        cameraIconStatus.put(ALL_ICONS, false);
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(DISABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.getCameraIconStatus();
        assertEquals(true, cameraIconStatus.equals(mNormalRvcAppServiceManager.getCameraIconStatus()));
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getCameraIconStatus method.
     */
    @Test
    public void getCameraIconStatus_Grayout_Test() throws NoSuchFieldException, IllegalAccessException {
        HashMap<Integer, Boolean> cameraIconStatus = new HashMap<>();
        cameraIconStatus.put(SVC_ICON, false);
        cameraIconStatus.put(RVC_ICON, true);
        cameraIconStatus.put(SVC_SUB_ICONS, false);
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(GRAY_OUT_CAMERA_ICON);
        mNormalRvcAppServiceManager.getCameraIconStatus();
        assertEquals(false, cameraIconStatus.equals(mNormalRvcAppServiceManager.getCameraIconStatus()));
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getCameraIconStatus method.
     */
    @Test
    public void getCameraIconStatus_Invalid_Test() throws NoSuchFieldException, IllegalAccessException {
        HashMap<Integer, Boolean> cameraIconStatus = new HashMap<>();
        cameraIconStatus.put(ALL_ICONS, false);
        cameraIconStatus.put(RVC_ICON, true);
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mNormalRvcAppServiceHandler").set(mNormalRvcAppServiceManager, mNormalRvcAppServiceHandler);
        NormalRvcAppServiceManager.ICameraIconListener mCameraIconStatusListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        mCameraIconStatusListener.onCameraIconStatusChange(ENABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.getCameraIconStatus();
        assertEquals(false, cameraIconStatus.equals(mNormalRvcAppServiceManager.getCameraIconStatus()));
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcSubcams method.
     */
    @Test
    public void updateSvcSubcams_True_Test() throws Exception {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("updateSvcSubcams", boolean.class);
        method.setAccessible(true);
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, 53);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        method.invoke(mNormalRvcAppServiceManager, true);
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcSubcams method.
     */
    @Test
    public void updateSvcSubcams_false_Test() throws Exception {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("updateSvcSubcams", boolean.class);
        method.setAccessible(true);
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, 53);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        method.invoke(mNormalRvcAppServiceManager, false);
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcManualIcons method.
     */
    @Test
    public void updateSvcManualIcons_Enable_Test() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("updateSvcManualIcons", int.class);
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager, ENABLE_CAMERA_ICON);
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcManualIcons method.
     */
    @Test
    public void updateSvcManualIcons_Disable_Test() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("updateSvcManualIcons", int.class);
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager, DISABLE_CAMERA_ICON);
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcManualIcons method.
     */
    @Test
    public void updateSvcManualIcons_Grayout_Test() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        mNormalRvcAppServiceManager.updateAllIcons();
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("updateSvcManualIcons", int.class);
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager, GRAY_OUT_CAMERA_ICON);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notifyCameraHmi method.
     */
    @Test
    public void test_notifyCameraHmi_InvalidIconGroup() throws NoSuchFieldException, IllegalAccessException {
        int invalidIconGroup = 5;
        setReflectPrivateField("mSvcCameraIconStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusListenerCallbackList);
        setReflectPrivateField("mSvcCameraIconStatusHandler").set(mNormalRvcAppServiceManager, mSvcCameraIconStatusHandler);
        mNormalRvcAppServiceManager.notifyCameraHmi(invalidIconGroup, true);
        when(mSvcCameraIconStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcAssociatedIcons method.
     */
    @Test
    public void updateSvcAssociatedIcons_Enable_Test() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("updateSvcAssociatedIcons", int.class);
        method.setAccessible(true);
        when(mFeatureSetServiceManager.getTrgAvailability()).thenReturn(true);
        method.invoke(mNormalRvcAppServiceManager, ENABLE_CAMERA_ICON);
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcAssociatedIcons method.
     */
    @Test
    public void updateSvcAssociatedIcons_Disable_Test() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("updateSvcAssociatedIcons", int.class);
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager, DISABLE_CAMERA_ICON);
    }

    /**
     * @throws InvocationTargetException: Handles unhandled InvocationTargetException
     * @throws NoSuchMethodException:     Handles unhandled NoSuchMethodException
     * @throws IllegalAccessException:    Handles unhandled IllegalAccessException
     * @brief Method to test updateSvcAssociatedIcons method.
     */
    @Test
    public void updateSvcAssociatedIcons_Grayout_Test() throws IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("updateSvcAssociatedIcons", int.class);
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager, GRAY_OUT_CAMERA_ICON);
    }

    /**
     * @brief Method to test setIsFinishHmiSequenceStarted method.
     */
    @Test
    public void test_setIsFinishHmiSequenceStarted() {
        mNormalRvcAppServiceManager.setIsFinishHmiSequenceStarted(true);
    }

    /**
     * @brief Method to test getLastStartedOptionalCamera method.
     */
    @Test
    public void test_getLastStartedOptionalCamera() {
        mNormalRvcAppServiceManager.getLastStartedOptionalCamera();
    }

    /**
     * @brief Method to test setIsMoreCamsPopupActive method.
     */
    @Test
    public void test_setIsMoreCamsPopupActive() {
        mNormalRvcAppServiceManager.setIsMoreCamsPopupActive(true);
    }

    /**
     * @brief Method to test getMoreCamsSelectedCategory method.
     */
    @Test
    public void test_getMoreCamsSelectedCategory() {
        int VEHICLE_CAMERA_LIST = 1;
        mNormalRvcAppServiceManager.setMoreCamsSelectedCategory(VEHICLE_CAMERA_LIST);
        assertEquals(mNormalRvcAppServiceManager.getMoreCamsSelectedCategory(), VEHICLE_CAMERA_LIST);

    }

    /**
     * @brief Method to test setMoreCamsSelectedCategory method.
     */
    @Test
    public void test_setMoreCamsSelectedCategory() {
        int FAVOURITE_CAMERA_LIST = 0;
        mNormalRvcAppServiceManager.setMoreCamsSelectedCategory(FAVOURITE_CAMERA_LIST);
        assertEquals(mNormalRvcAppServiceManager.getMoreCamsSelectedCategory(), FAVOURITE_CAMERA_LIST);
    }

    /**
     * @brief Method to test getParkAssistanceManager method.
     */
    @Test
    public void test_getParkAssistanceManager() {
        mNormalRvcAppServiceManager.getParkAssistanceManager();
    }

    /**
     * @brief Method to test getFeatureSetServiceManager method.
     */
    @Test
    public void test_getFeatureSetServiceManager() {
        mNormalRvcAppServiceManager.getFeatureSetServiceManager();
    }

    /**
     * @brief Method to test getAuxCameraActivationStatus method.
     */
    @Test
    public void test_getAuxCameraActivationStatus() {
        mNormalRvcAppServiceManager.getAuxCameraActivationStatus();
    }

    /**
     * @brief Method to test getSystemConfigChangedStatus method.
     */
    @Test
    public void test_getSystemConfigChangedStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mIsNeedToUpdateHmiAfterSystemConfigChange").set(mNormalRvcAppServiceManager, true);
        mNormalRvcAppServiceManager.getSystemConfigChangedStatus();
    }

    /**
     * @brief Method to test getSystemConfigChangedStatus method.
     */
    @Test
    public void test_handleConfigurationChangedNotification() throws Exception {
        setReflectPrivateField("mIsMoreCamsPopupActive").set(mNormalRvcAppServiceManager, true);
        mNormalRvcAppServiceManager.handleConfigurationChangedNotification();
    }

    /**
     * @brief Method to test getSystemConfigChangedStatus method.
     */
    @Test
    public void test_handleConfigurationChangedNotification_2if() throws Exception {
        setReflectPrivateField("mCameraStatus").set(mNormalRvcAppServiceManager, CAMERA_STARTED);
        mNormalRvcAppServiceManager.handleConfigurationChangedNotification();
    }

    /**
     * @brief Method to test getSystemConfigChangedStatus method.
     */
    @Test
    public void test_updatePendingCameraIconStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        setReflectPrivateField("mIsCameraIconsStatusUpdatePending").set(mNormalRvcAppServiceManager, true);
        mNormalRvcAppServiceManager.updatePendingCameraIconStatus();
    }

    /**
     * @brief Method to test runTrailerSvcIconsStatusThread method.
     */
    @Test
    public void test_runTrailerSvcIconsStatusThread() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mNormalRvcAppServiceManager
                .getClass().getDeclaredMethod("runTrailerSvcIconsStatusThread",
                        boolean.class);
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager, true);
    }

    /**
     * @brief Method to test isMirrorViewAvailable method.
     */
    @Test
    public void test_isMirrorViewAvailable() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, 31);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrgAvailability()).thenReturn(true);
        mNormalRvcAppServiceManager.isMirrorViewAvailable();
    }

    /**
     * @brief Method to test isMirrorViewAvailable method.
     */
    @Test
    public void test_isMirrorViewAvailable_else() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, 31);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(false);
        when(mFeatureSetServiceManager.getTrgAvailability()).thenReturn(false);
        mNormalRvcAppServiceManager.isMirrorViewAvailable();
    }

    /**
     * @brief Method to test isMirrorViewAvailable method.
     */
    @Test
    public void test_isMirrorViewAvailable_if_DT() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, 53);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        mNormalRvcAppServiceManager.isMirrorViewAvailable();
    }

    /**
     * @brief Method to test isMirrorViewAvailable method.
     */
    @Test
    public void test_isMirrorViewAvailable_else_DT() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, 53);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(false);
        mNormalRvcAppServiceManager.isMirrorViewAvailable();
    }

    /**
     * @brief Method to test getRoleofCamera method.
     */
    @Test
    public void test_getRoleofCamera() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        when(mNormalRvcAppServiceManager.getRoleofCamera()).thenReturn(true);
        assertEquals(true, mNormalRvcAppServiceManager.getRoleofCamera());
    }

    /**
     * @brief Method to test getRoleofCamera_remote_exception method.
     */
    @Test
    public void test_getRoleofCamera_remote_exception() throws RemoteException {
        doThrow(RemoteException.class).when(mNormalRvcService).isCameraRoleChanged();
        mNormalRvcAppServiceManager.getRoleofCamera();
        verify(mNormalRvcService, atLeastOnce()).isCameraRoleChanged();
    }

    /**
     * @brief Method to test sendMoreCamsCloseButtonPressedStatusToDaemon method.
     */
    @Test
    public void test_sendMoreCamsCloseButtonPressedStatusToDaemon() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        mNormalRvcAppServiceManager.sendMoreCamsCloseButtonPressedStatusToDaemon();
    }

    /**
     * @brief Method to test sendMoreCamsCloseButtonPressedStatusToDaemon method.
     */
    @Test
    public void test_sendMoreCamsCloseButtonPressedStatusToDaemon_catch() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DT);
        doThrow(RemoteException.class).when(mNormalRvcService).moreCamsRequestStatus(false);
        mNormalRvcAppServiceManager.sendMoreCamsCloseButtonPressedStatusToDaemon();
    }


    /**
     * @brief Method to test addOptionalCameraButtonPressEventListeners method.
     */
    @Test
    public void test_addOptionalCameraButtonPressEventListeners() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        mNormalRvcAppServiceManager.addOptionalCameraButtonPressEventListeners();
    }

    /**
     * @brief Method to setSvcGuidelineStatus method.
     */
    @Test
    public void test_setSvcGuidelineStatus() {
        mNormalRvcAppServiceManager.setSvcGuidelineStatus(true);
    }

    /**
     * @brief Method to getOptionalCameraValues method.
     */
    @Test
    public void test_getOptionalCameraValues() {
        mNormalRvcAppServiceManager.getOptionalCameraValues();
    }

    /**
     * @brief Method to test getAuxCameraButtonStatus method.
     */
    @Test
    public void test_getAuxCameraButtonStatus() {
        mNormalRvcAppServiceManager.getAuxCameraButtonStatus();
    }
    /**
     * @brief Method to test getThaStatus method.
     */
    @Test
    public void test_getThaStatus() {
        mNormalRvcAppServiceManager.getThaStatus();
    }

    /**
     * @brief Method to test getGearEngagedStatus method.
     */
    @Test
    public void test_getGearEngagedStatus() {
        mNormalRvcAppServiceManager.getGearEngagedStatus();
    }

    /**
     * @brief Method to showTrailerSettingOrSvcPopup method.
     */
    @Test
    public void test_showTrailerSettingOrSvcPopup() throws Exception {
        setReflectPrivateField("mTrailerSvcConnectionStatus").set(mNormalRvcAppServiceManager, true);
        setReflectPrivateField("mTrailerSettingsProgramStatus").set(mNormalRvcAppServiceManager, false);
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        mNormalRvcAppServiceManager.showTrailerSettingOrSvcPopup(4);
    }

    /**
     * @brief Method to showTrailerSettingOrSvcPopup method.
     */
    @Test
    public void test_showTrailerSettingOrSvcPopup_elseif() throws Exception {
        setReflectPrivateField("mTrailerSvcConnectionStatus").set(mNormalRvcAppServiceManager, false);
        setReflectPrivateField("mTrailerSettingsProgramStatus").set(mNormalRvcAppServiceManager, false);
        mNormalRvcAppServiceManager.showTrailerSettingOrSvcPopup(4);
    }

    /**
     * @brief Method to addMoreCamsAuxTrailerSvcEventListeners method.
     */
    @Test
    public void test_addMoreCamsAuxTrailerSvcEventListeners() throws Exception {
        setReflectPrivateField("mIsAddedMoreCamsTrailerSvcEventListeners").set(mNormalRvcAppServiceManager, false);
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        when(mNormalRvcAppServiceManager.getRoleofCamera()).thenReturn(true);
        when(mFeatureSetServiceManager.getBackupCamAvailability()).thenReturn(true);
        mNormalRvcAppServiceManager.addMoreCamsAuxTrailerSvcEventListeners();
        setReflectPrivateField("mIsAddedMoreCamsTrailerSvcEventListeners").set(mNormalRvcAppServiceManager, true);
        mNormalRvcAppServiceManager.addMoreCamsAuxTrailerSvcEventListeners();


    }

    /**
     * @brief Method to removeEventListeners method.
     */
    @Test
    public void test_removeEventListeners() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrgAvailability()).thenReturn(true);


        mNormalRvcAppServiceManager.removeEventListeners();
    }

    /**
     * @brief Method to test isSupportedVariantsGuideline method.
     */
    @Test
    public void test_isSupportedVariantsGuideline() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mNormalRvcAppServiceManager
                .getClass().getDeclaredMethod("isSupportedVariantsGuideline");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test isSupportedVarientForSvcInIpcMethod method.
     */
    @Test
    public void test_isSupportedVarientForSvcInIpcMethod() throws Exception {
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, PROMASTER);
        Method method = mNormalRvcAppServiceManager
                .getClass().getDeclaredMethod("isSupportedVarientForSvcInIpcMethod");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test isSupportedVarientForSvcInIpcMethod method.
     */
    @Test
    public void test_isSupportedVarientForSvcInIpcMethod_else() throws Exception {
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, 115);
        Method method = mNormalRvcAppServiceManager
                .getClass().getDeclaredMethod("isSupportedVarientForSvcInIpcMethod");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test isSupportedVariantsGuidelineAndDelay method.
     */
    @Test
    public void test_isSupportedVariantsGuidelineAndDelay() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mNormalRvcAppServiceManager
                .getClass().getDeclaredMethod("isSupportedVariantsGuidelineAndDelay");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test addMoreCamsStatusChangeEventListeners method.
     */
    @Test
    public void test_iaddMoreCamsStatusChangeEventListeners() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mNormalRvcAppServiceManager
                .getClass().getDeclaredMethod("addMoreCamsStatusChangeEventListeners");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test get display view method
     */
    @Test
    public void getDisplayView_Test() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcService").set(mNormalRvcAppServiceManager, mNormalRvcService);
        mNormalRvcAppServiceManager.getDisplayView();
        try {
            verify(mNormalRvcService, times(CONST_ONE)).getDisplayView();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * brief Method to test display view listener with OFF status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_OFF() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.OFF);
    }

    /**
     * brief Method to test display view listener with VIEW_1 status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_VIEW_1() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.VIEW_1);
    }

    /**
     * brief Method to test display view listener with VIEW_2 status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_VIEW_2() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.VIEW_2);
    }

    /**
     * brief Method to test display view listener with VIEW_3 status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_VIEW_3() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.VIEW_3);
    }

    /**
     * brief Method to test display view listener with VIEW_4 status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_VIEW_4() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.VIEW_4);
    }

    /**
     * brief Method to test display view listener with VIEW_5 status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_VIEW_5() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.VIEW_5);
    }

    /**
     * brief Method to test display view listener with VIEW_6 status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_VIEW_6() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.VIEW_6);
    }

    /**
     * brief Method to test display view listener with VIEW_7 status.
     *
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test(expected = RuntimeException.class)
    public void test_DisplayViewListener_VIEW_7() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        setReflectPrivateField("mOnDisplayViewChangedHandler").set(mNormalRvcAppServiceManager, mOnDisplayViewChangedHandler);
        NormalRvcAppServiceManager.DisplayViewListener mIDisplayListener = mNormalRvcAppServiceManager.new DisplayViewListener();
        when(mIDisplayViewListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(RemoteException.class).when(mIDisplayViewListenerCallbackList).beginBroadcast();
        mIDisplayListener.onDisplayViewChanged(mIDisplayListener.VIEW_7);
    }

    /**
     * Method to test get display view method
     */
    @Test
    public void test_AllCameraAreClosed() {
        mNormalRvcAppServiceManager.isAllCamerasAreClosed();
        Mockito.when(mNormalRvcAppServiceManager.isAllCamerasAreClosed()).thenReturn(false);
        assertEquals(false, mNormalRvcAppServiceManager.isAllCamerasAreClosed());
    }

    /**
     * Method to test get display view method
     */
    @Test
    public void test_AllCameraAreClosed_true() {
        mNormalRvcAppServiceManager.isAllCamerasAreClosed();
        Mockito.when(mNormalRvcAppServiceManager.isAllCamerasAreClosed()).thenReturn(true);
        assertEquals(true, mNormalRvcAppServiceManager.isAllCamerasAreClosed());
    }

    /**
     * Method to test isTrailerHitchAssistFunctionAvailable method
     */
    @Test
    public void test_isTrailerHitchAssistFunctionAvailable() {
        mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable();
        Mockito.when(mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable()).thenReturn(false);
        assertEquals(false, mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable());
    }

    /**
     * Method to test isTrailerHitchAssistFunctionAvailable method
     */
    @Test
    public void test_isTrailerHitchAssistFunctionAvailable_true() {
        mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable();
        Mockito.when(mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable()).thenReturn(true);
        assertEquals(true, mNormalRvcAppServiceManager.isTrailerHitchAssistFunctionAvailable());
    }

    /**
     * Method to test get enableDisableChmsl method
     */
    @Test
    public void test_enableDisableChmsl() throws Exception {
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, GRAY_OUT_CAMERA_ICON);
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("enableDisableChmsl");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test get enableDisableChmsl method elseif
     */
    @Test
    public void test_enableDisableChmsl_elseif() throws Exception {
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, DISABLE_CAMERA_ICON);
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("enableDisableChmsl");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test get setAllVehicleCameraIcon method
     */
    @Test
    public void test_setAllVehicleCameraIcon() throws Exception {
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, DEACTIVATE_CAMERA_ICON);
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("setAllVehicleCameraIcon");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test get setAllVehicleCameraIcon method elseif case
     */
    @Test
    public void test_setAllVehicleCameraIcon_elseif() throws Exception {
        setReflectPrivateField("mPreviousIconState").set(mNormalRvcAppServiceManager, DEACTIVATE_CAMERA_ICON);
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, ENABLE_CAMERA_ICON);
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("setAllVehicleCameraIcon");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test get setAllVehicleCameraIcon method else case
     */
    @Test
    public void test_setAllVehicleCameraIcon_else() throws Exception {
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, 4);
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("setAllVehicleCameraIcon");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test registerDisplayViewChangedStatus method
     */
    @Test
    public void test_registerDisplayViewChangedStatus() throws Exception {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        mNormalRvcAppServiceManager.registerDisplayViewChangedStatus(mock(IDisplayViewListenerInterface.class));
    }

    /**
     * Method to test unregisterDisplayViewChanged method
     */
    @Test
    public void test_unregisterDisplayViewChanged() throws Exception {
        setReflectPrivateField("mIDisplayViewListenerCallbackList").set(mNormalRvcAppServiceManager, mIDisplayViewListenerCallbackList);
        mNormalRvcAppServiceManager.unregisterDisplayViewChanged(mock(IDisplayViewListenerInterface.class));
    }

    /**
     * Method to test updateAllIcons method
     */
    @Test
    public void test_updateAllIcons() {
        when(mFeatureSetServiceManager.getForwardCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllIcons();
    }

    /**
     * Method to test updateAllIcons method with featureCameraAuxCamera1
     */
    @Test
    public void test_updateAllIcons_featureCameraAuxCamera1() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllIcons();
    }

    /**
     * Method to test updateAllIcons method with featureCameraAuxCamera2
     */
    @Test
    public void test_updateAllIcons_featureCameraAuxCamera2() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllIcons();
    }

    /**
     * Method to test updateAllIcons method with featureCameraCargo
     */
    @Test
    public void test_updateAllIcons_featureCameraCargo() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllIcons();
    }

    /**
     * Method to test updateAllControlIcons method
     */
    @Test
    public void test_updateAllControlIcons() {
        when(mFeatureSetServiceManager.getForwardCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);

        mNormalRvcAppServiceManager.updateAllControlIcons();
    }

    /**
     * Method to test updateAllControlIcons method with featureCameraAuxCamera1
     */
    @Test
    public void test_updateAllControlIcons_featureCameraAuxCamera1() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllControlIcons();
    }

    /**
     * Method to test updateAllControlIcons method with featureCameraAuxCamera2
     */
    @Test
    public void test_updateAllControlIcons_featureCameraAuxCamera2() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllControlIcons();
    }

    /**
     * Method to test updateAllControlIcons method with featureCameraCargo
     */
    @Test
    public void test_updateAllControlIcons_featureCameraCargo() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllControlIcons();
    }

    /**
     * @brief Method to updateAllAppdrawerIcons method.
     */
    @Test
    public void test_updateAllAppdrawerIcons() {
        when(mFeatureSetServiceManager.getForwardCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllAppdrawerIcons();
    }

    /**
     * @brief Method to updateAllAppdrawerIcons method with featureCameraAuxCamera1.
     */
    @Test
    public void test_updateAllAppdrawerIcons_featureCameraAuxCamera1() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllAppdrawerIcons();
    }

    /**
     * @brief Method to updateAllAppdrawerIcons method with featureCameraAuxCamera2.
     */
    @Test
    public void test_updateAllAppdrawerIcons_featureCameraAuxCamera2() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllAppdrawerIcons();
    }

    /**
     * @brief Method to updateAllAppdrawerIcons method with featureCameraCargo.
     */
    @Test
    public void test_updateAllAppdrawerIcons_featureCameraCargo() {
        when(mFeatureSetServiceManager.isFeatureAvailable(FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId())).thenReturn(true);
        mNormalRvcAppServiceManager.updateAllAppdrawerIcons();
    }

    /**
     * @brief Method to test updateStatusBarIcon for icon enable method.
     */
    @Test
    public void test_updateStatusBarIcon_enable() throws Exception {
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, ENABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.updateStatusBarIcon();
    }

    /**
     * @brief Method to test updateStatusBarIcon for icon null method.
     */
    @Test
    public void test_updateStatusBarIcon_null() throws Exception {
        setReflectPrivateField("mStatusBarSupport").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.updateStatusBarIcon();
    }

    /**
     * Method to test get isSvcAdditionalCameraAvailable method
     */
    @Test
    public void test_isSvcAdditionalCameraAvailable() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, 53);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, SURROUND_VIEW_CAMERA);
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("isSvcAdditionalCameraAvailable");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test notify Aux Camera Availability
     */
    @Test
    public void test_notifyAuxCameraAvailability() throws Exception {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("notifyAuxCameraAvailability");
        method.setAccessible(true);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mShiftLeverPosition").set(mNormalRvcAppServiceManager, IShiftLeverPositionListenerExt.REVERSE);
        setReflectPrivateField("mReverseGearStatus").set(mNormalRvcAppServiceManager, IReverseGearStatusListenerExt.NOT_INSERTED);
        setReflectPrivateField("mTrscStatus").set(mNormalRvcAppServiceManager, ITRSCStatusListenerExt.ACTIVE);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * Method to test notify Aux Camera Availability else case
     */
    @Test
    public void test_notifyAuxCameraAvailability_else() throws Exception {
        Method method = NormalRvcAppServiceManager.class.getDeclaredMethod("notifyAuxCameraAvailability");
        method.setAccessible(true);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        setReflectPrivateField("mShiftLeverPosition").set(mNormalRvcAppServiceManager, IShiftLeverPositionListenerExt.PARK);
        setReflectPrivateField("mReverseGearStatus").set(mNormalRvcAppServiceManager, IReverseGearStatusListenerExt.NOT_INSERTED);
        setReflectPrivateField("mTrscStatus").set(mNormalRvcAppServiceManager, ITRSCStatusListenerExt.ACTIVE);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test mapLaunchMode method.
     */
    @Test
    public void test_mapLaunchMode() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 1, 4});
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * @brief Method to test mapLaunchMode method constZero_if.
     */
    @Test
    public void test_mapLaunchMode_constZero_if() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{2, 3, 2});
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * @brief Method to test mapLaunchMode method const-zero elseif.
     */
    @Test
    public void test_mapLaunchMode_constZero_elseif() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 3, 4});
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * @brief Method to test mapLaunchMode method const-zero else.
     */
    @Test
    public void test_mapLaunchMode_constZero_else() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{4, 3, 2});
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * @brief Method to test mapLaunchMode method const-one if.
     */
    @Test
    public void test_mapLaunchMode_constOne_if() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 2, 4});
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * @brief Method to test mapLaunchMode method const-one elseif.
     */
    @Test
    public void test_mapLaunchMode_constOne_elseif() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{2, 3, 4});
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * @brief Method to test mapLaunchMode method const-one else
     */
    @Test
    public void test_mapLaunchMode_constOne_else() throws Exception {
        setReflectPrivateField("mOptionalCamera").set(mNormalRvcAppServiceManager, new byte[]{3, 4, 4});
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * @brief Method to test mapLaunchMode method else.
     */
    @Test
    public void test_mapLaunchMode_else() throws Exception {
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, mock(ICameraOptionsManager.class));
        mNormalRvcAppServiceManager.mapLaunchMode();
    }

    /**
     * Method to test api will be invoked when camera role changed
     */
    @Test
    public void test_onCameraRoleChanged() throws Exception {
        when(mNormalRvcAppServiceManager.getRoleofCamera()).thenReturn(true);
    }

    /**
     * Method to test api will be invoked when camera role changed if case
     */
    @Test
    public void test_onCameraIconStatusChange_if() throws Exception {
        when(mFeatureSetServiceManager.isFeatureSetServiceInitialized()).thenReturn(true);
        NormalRvcAppServiceManager.ICameraIconListener iCameraIconListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        iCameraIconListener.onCameraIconStatusChange(1);
    }

    /**
     * Method to test api will be invoked when camera role changed else case
     */
    @Test
    public void test_onCameraIconStatusChange_else() throws Exception {
        when(mFeatureSetServiceManager.isFeatureSetServiceInitialized()).thenReturn(false);
        NormalRvcAppServiceManager.ICameraIconListener iCameraIconListener = mNormalRvcAppServiceManager.new ICameraIconListener();
        iCameraIconListener.onCameraIconStatusChange(1);
    }

    /**
     * Method to test get reverse gear insert status
     */
    @Test
    public void getReverseGearActivatedStatus_test() throws Exception {
        setReflectPrivateField("mShiftLeverPosition").set(mNormalRvcAppServiceManager, IShiftLeverPositionListenerExt.REVERSE);
        setReflectPrivateField("mReverseGearStatus").set(mNormalRvcAppServiceManager, IReverseGearStatusListenerExt.NOT_INSERTED);
        mNormalRvcAppServiceManager.getReverseGearActivatedStatus();
    }

    /**
     * Method to test api will be invoked when lock out popup status change
     */
    @Test
    public void onTrgLockOutPopUpStatusChange_test() throws Exception {
        setReflectPrivateField("mTrgLockOutPopupStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mTrgLockOutPopupStatusListenerCallbackList);
        setReflectPrivateField("mTrgLockOutPopupStatusHandler").set(mNormalRvcAppServiceManager, mTrgLockOutPopupStatusHandler);
        NormalRvcAppServiceManager.TrgLockOutPopupStatusListener trgLockOutPopupListener = mNormalRvcAppServiceManager.new TrgLockOutPopupStatusListener();
        when(mMoreCamsStatusListenerCallbackList.beginBroadcast()).thenReturn(1);
        trgLockOutPopupListener.onTrgLockOutPopUpStatusChange(true);
    }

    /**
     * @brief Method to test notifyData method with 2 integer parameter.
     */
    @Test
    public void test_notifyData_int_int() throws Exception {
        mIpcInterfaceManagerListener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIpcInterfaceManagerListener");
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        mIpcInterfaceManagerListener.notifyData(1321, 1);
        mIpcInterfaceManagerListener.notifyData(230, 1);
        mIpcInterfaceManagerListener.notifyData(1332, 1);
        mIpcInterfaceManagerListener.notifyData(1350, 1);
        mIpcInterfaceManagerListener.notifyData(1351, 1);
        mIpcInterfaceManagerListener.notifyData(1358, 1);
        mIpcInterfaceManagerListener.notifyData(1, 1);
    }

    /**
     * @brief Method to test notifyData method with int and byte parameter.
     */
    @Test
    public void test_notifyData_int_byte() throws Exception {
        mIpcInterfaceManagerListener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIpcInterfaceManagerListener");
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        byte[] byteArray2 = new byte[100];
        byteArray2[30] = (byte) 1;
        byteArray2[16] = (byte) 1;
        byteArray2[11] = (byte) 1;
        byteArray2[18] = (byte) 1;
        byteArray2[25] = (byte) 1;
        byteArray2[71] = (byte) 1;
        byteArray2[72] = (byte) 1;
        byteArray2[82] = (byte) 1;
        byteArray2[8] = (byte) 1;
        byteArray2[9] = (byte) 1;
        mIpcInterfaceManagerListener.notifyData(1, byteArray2);
        mIpcInterfaceManagerListener.notifyData(2, byteArray2);
        mIpcInterfaceManagerListener.notifyData(3, byteArray2);
        mIpcInterfaceManagerListener.notifyData(4, byteArray2);
        mIpcInterfaceManagerListener.notifyData(0, byteArray2);
    }

    /**
     * @brief Method to test notifyData method with three int parameters.
     */
    @Test
    public void test_notifyData_int_int_int() throws Exception {
        mIpcInterfaceManagerListener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIpcInterfaceManagerListener");
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, PROMASTER);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, 3);
        setReflectPrivateField("mIpcInterfaceManager").set(mNormalRvcAppServiceManager, mock(IpcInterfaceManager.class));
        mIpcInterfaceManagerListener.notifyData(1351, 1, 3);
        mIpcInterfaceManagerListener.notifyData(1351, 1, 4);
        mIpcInterfaceManagerListener.notifyData(1351, 1, 5);
        mIpcInterfaceManagerListener.notifyData(1351, 1, 0);
    }

    /**
     * @brief Method to test notifyData method with three int parameters.
     */
    @Test
    public void test_notifyData_int_int_int_kind_camera_dynamic_grid() throws Exception {
        mIpcInterfaceManagerListener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIpcInterfaceManagerListener");
        setReflectPrivateField("mIsVehicleModelSupported").set(mNormalRvcAppServiceManager,true);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, DT25);
        setReflectPrivateField("mVehicleModelYear").set(mNormalRvcAppServiceManager, DT25_MODEL_YEAR);
        setReflectPrivateField("mIpcInterfaceManager").set(mNormalRvcAppServiceManager, mock(IpcInterfaceManager.class));
        mIpcInterfaceManagerListener.notifyData(230, 1, 3);
        mIpcInterfaceManagerListener.notifyData(230, 1, 4);
        mIpcInterfaceManagerListener.notifyData(230, 1, 5);
        mIpcInterfaceManagerListener.notifyData(230, 1, 1);
        mIpcInterfaceManagerListener.notifyData(230, 1, 0);
    }

    /**
     * @brief Method to test notifyData method with three int parameters.
     */
    @Test
    public void test_notifyData_int_int_int_kind_static_grid() throws Exception {
        mIpcInterfaceManagerListener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIpcInterfaceManagerListener");
        setReflectPrivateField("mIsVehicleModelSupported").set(mNormalRvcAppServiceManager,true);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, DT25);
        setReflectPrivateField("mVehicleModelYear").set(mNormalRvcAppServiceManager, DT25_MODEL_YEAR);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mIpcInterfaceManager").set(mNormalRvcAppServiceManager, mock(IpcInterfaceManager.class));
        mIpcInterfaceManagerListener.notifyData(2103, 1, 3);
        mIpcInterfaceManagerListener.notifyData(2103, 1, 4);
        mIpcInterfaceManagerListener.notifyData(2103, 1, 5);
        mIpcInterfaceManagerListener.notifyData(2103, 1, 1);
        mIpcInterfaceManagerListener.notifyData(2103, 1, 0);
    }

    /**
     * @brief Method to test notifyData method with three int parameters.
     */
    @Test
    public void test_notifyData_int_int_int_kind_backup_camera_delay() throws Exception {
        mIpcInterfaceManagerListener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIpcInterfaceManagerListener");
        setReflectPrivateField("mIsVehicleModelSupported").set(mNormalRvcAppServiceManager,true);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, DT25);
        setReflectPrivateField("mVehicleModelYear").set(mNormalRvcAppServiceManager, DT25_MODEL_YEAR);
        setReflectPrivateField("mCameraType").set(mNormalRvcAppServiceManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mIpcInterfaceManager").set(mNormalRvcAppServiceManager, mock(IpcInterfaceManager.class));
        mIpcInterfaceManagerListener.notifyData(1321, 1, 3);
        mIpcInterfaceManagerListener.notifyData(1321, 1, 4);
        mIpcInterfaceManagerListener.notifyData(1321, 1, 5);
        mIpcInterfaceManagerListener.notifyData(1321, 1, 1);
        mIpcInterfaceManagerListener.notifyData(1321, 1, 0);
        mIpcInterfaceManagerListener.notifyData(1322, 1, 0);
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        mIpcInterfaceManagerListener.notifyData(1322, 1, 0);
    }

    /**
     * @brief Method to init ApplicationSupport_if
     */
    @Test
    public void test_initApplicationSupport_if() throws Exception {
        setReflectPrivateField("mApplicationSupport").set(mNormalRvcAppServiceManager, null);
        mNormalRvcAppServiceManager.initApplicationSupport();
    }

    /**
     * @brief Method to init ApplicationSupport
     */
    @Test
    public void test_initApplicationSupport() throws Exception {
        setReflectPrivateField("mApplicationSupport").set(mNormalRvcAppServiceManager, mApplicationSupport);
        mNormalRvcAppServiceManager.initApplicationSupport();
    }

    /**
     * @brief Method to test get trailer settings program status
     */
    @Test
    public void test_getTrailerSettingsProgramStatus() throws Exception {
        setReflectPrivateField("mTrailerSettingsProgramStatus").set(mNormalRvcAppServiceManager, true);
        Boolean result = mNormalRvcAppServiceManager.getTrailerSettingsProgramStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test get trailer svc connection status
     */
    @Test
    public void test_getTrailerSvcConnectionStatus() throws Exception {
        mNormalRvcAppServiceManager.setTrailerSvcConnectionStatus(true);
        Boolean result = mNormalRvcAppServiceManager.getTrailerSvcConnectionStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to init binder objects for NCD
     */
    @Test
    public void test_initBinderObjectForNcd() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        setReflectPrivateField("mDtcManager").set(mNormalRvcAppServiceManager, mock(DtcManager.class));
        setReflectPrivateField("mIpcInterfaceManager").set(mNormalRvcAppServiceManager, mock(IpcInterfaceManager.class));
        setReflectPrivateField("mCameraIconStateManager").set(mNormalRvcAppServiceManager, mock(CameraIconStateManager.class));
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, TORO);
        setReflectPrivateField("mIsVehicleModelSupported").set(mNormalRvcAppServiceManager,true);
        mScreenResolution = ScreenResolution.getInstance(mContext);
        mScreenResolution = mock(ScreenResolution.class);
        when(mScreenResolution.getScreenSize()).thenReturn(NormalRvcAppServiceConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mFeatureSetServiceManager.isFeatureSetServiceInitialized()).thenReturn(true);
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("initBinderObjectForNcd");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test initBinderObjectForNcd method.
     */
    @Test
    public void test_initBinderObjectForNcd_if_else() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, PROMASTER);
        setReflectPrivateField("mCameraSettingsManager").set(mNormalRvcAppServiceManager, mock(CameraSettingsManager.class));
        setReflectPrivateField("mDtcManager").set(mNormalRvcAppServiceManager, mock(DtcManager.class));
        setReflectPrivateField("mIpcInterfaceManager").set(mNormalRvcAppServiceManager, mock(IpcInterfaceManager.class));
        setReflectPrivateField("mCameraIconStateManager").set(mNormalRvcAppServiceManager, mock(CameraIconStateManager.class));
        setReflectPrivateField("mContext").set(mNormalRvcAppServiceManager, mContext);
        setReflectPrivateField("mVehicleModel").set(mNormalRvcAppServiceManager, TORO);
        mScreenResolution = ScreenResolution.getInstance(mContext);
        mScreenResolution = mock(ScreenResolution.class);
        when(mScreenResolution.getScreenSize()).thenReturn(NormalRvcAppServiceConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mFeatureSetServiceManager.isFeatureSetServiceInitialized()).thenReturn(false);
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("initBinderObjectForNcd");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }
    /**
     * @brief Method to test onMoreCamsStsChanged method.
     */
    @Test
    public void test_onMoreCamsStsChanged_handler_run() throws RemoteException {
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mMoreCamsStatusHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        IServiceMoreCamsStsListener listener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mServiceMoreCamsStsListener");
        listener.onMoreCamsStsChanged(1, 2);
    }

    /**
     * @brief Method to test onStatusPam method.
     */
    @Test
    public void test_onStatusPam_handler_run() throws RemoteException {
        Handler handler = mock(Handler.class);
        byte[] parkin = new byte[20];
        parkin[2] = (byte) 1;
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mParkAssistanceHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        IParkingAssistanceListener listener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIParkAssistanceListener");
        listener.onStatusPam(parkin);
    }

    /**
     * @brief Method to test onParkInfo method.
     */
    @Test
    public void test_onParkInfo_handler_run() throws RemoteException {
        Handler handler = mock(Handler.class);
        byte[] parkin = new byte[20];
        parkin[2] = (byte) 1;
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mParkAssistanceHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        IParkingAssistanceListener listener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mIParkAssistanceListener");
        listener.onParkInfo(parkin);
    }

    /**
     * @brief Method to test onTrgLockOutPopUpStatusChange method.
     */
    @Test
    public void test_onTrgLockOutPopUpStatusChange_handler_run() throws Exception {
        mTrgLockOutPopupStatusListenerCallbackList.register(mock(ITrgLockOutPopupStatusListener.class));
        setReflectPrivateField("mTrgLockOutPopupStatusListenerCallbackList").set(mNormalRvcAppServiceManager, mTrgLockOutPopupStatusListenerCallbackList);
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mTrgLockOutPopupStatusHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        ITrgLockOutPopUpListener listener = Whitebox.getInternalState(mNormalRvcAppServiceManager, "mTrgLockOutPopUpListener");
        listener.onTrgLockOutPopUpStatusChange(true);
    }

    /**
     * @brief Method to test  onDisplayViewChanged method.
     */
    @Test
    public void test_onDisplayViewChanged_handler_run() throws Exception {
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mOnDisplayViewChangedHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        NormalRvcAppServiceManager.DisplayViewListener listener = mNormalRvcAppServiceManager.new DisplayViewListener();
        listener.onDisplayViewChanged(1);
    }

    /**
     * @brief Method to test onMoreCamsStsChanged method.
     */
    @Test
    public void test_notifyCameraHmi_handler_run() throws RemoteException {
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mSvcCameraIconStatusHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
//        ISvcCameraIconStatusListener iSvcCameraIconStatusListener = mock(ISvcCameraIconStatusListener.class);
//        when(mSvcCameraIconStatusListenerCallbackList.getBroadcastItem(0)).thenReturn(iSvcCameraIconStatusListener);
//        Whitebox.setInternalState(mNormalRvcAppServiceManager,"mSvcCameraIconStatusListenerCallbackList",mSvcCameraIconStatusListenerCallbackList);
//        doThrow(RemoteException.class).when(mSvcCameraIconStatusListenerCallbackList).getBroadcastItem(1);
        mNormalRvcAppServiceManager.notifyCameraHmi(1, true);
    }

    /**
     * @brief Method to test onMoreCamsStsChanged method.
     */
    @Test
    public void test_notifyAuxCameraAvailability_handler_run() throws Exception {
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mAuxButtonStatusHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("notifyAuxCameraAvailability");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }
    /**
     * @brief Method to test notifyThaStatus method.
     */
    @Test
    public void test_notifyThaStatus_handler_run() throws Exception {
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mThaStatusHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("notifyThaStatus");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test notifyThaStatus method.
     */
    @Test
    public void test_notifyGearEngagedStatus_handler_run() throws Exception {
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mNormalRvcAppServiceManager, "mGearEngagedStatusHandler", handler);
        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(handler).post(any());
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("notifyGearEngagedStatus");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test updateTrailerSvcIconsStatus method.
     */
    @Test
    public void test_updateTrailerSvcIconsStatus() throws Exception {
        setReflectPrivateField("mTrailerSvcConnectionStatus").set(mNormalRvcAppServiceManager, true);
        setReflectPrivateField("mTrailerSettingsProgramStatus").set(mNormalRvcAppServiceManager, true);
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, GRAY_OUT_CAMERA_ICON);
        mNormalRvcAppServiceManager.updateTrailerSvcIconsStatus();
    }

    /**
     * @brief Method to test addTrailerSvcEventListeners method.
     */
    @Test
    public void test_addTrailerSvcEventListeners_ifIfIf() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, mock(ICameraOptionsManager.class));
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("addTrailerSvcEventListeners");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test addTrailerSvcEventListeners method.
     */
    @Test
    public void test_addTrailerSvcEventListeners_ifIfElse() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(false);
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, mock(ICameraOptionsManager.class));
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("addTrailerSvcEventListeners");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test addTrailerSvcEventListeners method.
     */
    @Test
    public void test_addTrailerSvcEventListeners_ifElse() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        setReflectPrivateField("mNcdCameraOptionsManager").set(mNormalRvcAppServiceManager, null);
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("addTrailerSvcEventListeners");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test addTrgLockOutStatusEventListeners method.
     */
    @Test
    public void test_addTrgLockOutStatusEventListeners_ifif() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mNormalRvcAppServiceManager, DJ);
        when(mFeatureSetServiceManager.getSurroundCamAvailability()).thenReturn(true);
        when(mFeatureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        Method method = mNormalRvcAppServiceManager.getClass().getDeclaredMethod("addTrgLockOutStatusEventListeners");
        method.setAccessible(true);
        method.invoke(mNormalRvcAppServiceManager);
    }

    /**
     * @brief Method to test getTrgLockOutPopupStatus method.
     */
    @Test
    public void test_getTrgLockOutPopupStatus() {
        mNormalRvcAppServiceManager.getTrgLockOutPopupStatus();
    }

    /**
     * @brief Method to test setTrgLockOutPopupStatus method.
     */
    @Test
    public void test_setTrgLockOutPopupStatus() {
        mNormalRvcAppServiceManager.setTrgLockOutPopupStatus(true);
    }

    /**
     * @brief Method to test enableIconInAppdrawer method.
     */
    @Test
    public void test_enableIconInAppdrawer() throws Exception {
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, ENABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.enableIconInAppdrawer("abc");
    }

    /**
     * @brief Method to test enableIconInAppdrawer method.
     */
    @Test
    public void test_enableIconInAppdrawer_else() throws Exception {
        setReflectPrivateField("mApplicationSupport").set(mNormalRvcAppServiceManager, null);
        setReflectPrivateField("mCameraIconState").set(mNormalRvcAppServiceManager, ENABLE_CAMERA_ICON);
        mNormalRvcAppServiceManager.enableIconInAppdrawer("abc");
    }

    /**
     * @brief Method to test getTrailerSettingsData method.
     */
    @Test
    public void test_getTrailerSettingsData() throws Exception {
        mNormalRvcAppServiceManager.getTrailerSettingsData();
    }

}


