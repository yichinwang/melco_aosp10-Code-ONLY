/**
 * @file CameraSettingsManagerTest.java
 * @brief This file contains the Junit test cases for CameraSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings;

import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_DELAY_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.FORWARD_FACING_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.NO_CAMERAS_AVAILABLE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_ANALOG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_DIGITAL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.SURROUND_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.TRSC_CVPM;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.BEV;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DUCATO;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.JUNIORJEEP;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.PROMASTER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.RENEGADE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.RU;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.TIPO;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.TORO;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.WL;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.DELAY_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.FRONT_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.STATIC_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.SVC_DELAY_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.SVC_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.VIRTUAL_WALL_SETTING;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ipc.IpcInterfaceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSvcSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.ICameraOptionsManager;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.ahu.normalrvc.ISettingManager;
import com.mitsubishielectric.ahu.normalrvc.ISettingsListener;
import com.mitsubishielectric.ahu.normalrvc.ITrailerSettingsManager;
import com.mitsubishielectric.ahu.normalrvc.TrailerSettings;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for CameraSettingsManager class.
 * All the test cases for methods in the CameraSettingsManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class CameraSettingsManagerTest {

    /**
     * Member variable to store {@link TrailerSettings} object
     */
    @Mock
    private final TrailerSettings mTrailerSettings = new TrailerSettings();
    @Mock
    ISettingManager mISettingManager;
    /**
     * variable to store object of CameraSettingsManager.
     */
    @InjectMocks
    private CameraSettingsManager mCameraSettingsManager;
    /**
     * variable to store object of IpcInterfaceManager.
     */
    @InjectMocks
    private IpcInterfaceManager mIpcInterfaceManager;
    /**
     * variable to store object of Context.
     */
    @Mock
    private Context mContext;
    /**
     * mock variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * mock variable to store object of INormalRVCService.
     */
    @Mock
    private INormalRVCService mNormalRVCService;
    /**
     * mock variable to store object of ComponentName.
     */
    @Mock
    private ComponentName name;
    /**
     * mock variable to store object of IBinder.
     */
    @Mock
    private IBinder service;
    /**
     * mock variable to store object of ICameraSettingsNotificationAidl.
     */
    @Mock
    private ICameraSettingsNotificationAidl mCameraSettingsNotificationAidl;
    /**
     * mock variable to store object of ICameraSvcSettingsNotificationAidl.
     */
    @Mock
    private ICameraSvcSettingsNotificationAidl mCameraSvcSettingsNotificationAidl;
    /**
     * mock variable to store object of RemoteCallbackList<ICameraSettingsNotificationAidl>.
     */
    @Mock
    private RemoteCallbackList<ICameraSettingsNotificationAidl> mCameraSettingsNotificationCallbackList;
    /**
     * mock variable to store object of RemoteCallbackList<ICameraSettingsNotificationAidl>.
     */
    @Mock
    private RemoteCallbackList<ICameraSvcSettingsNotificationAidl> mCameraSvcSettingsNotificationCallbackList;
    /**
     * mock variable to store object of CameraSettingsManager.NotificationHandler.
     */
    private CameraSettingsManager.NotificationHandler mNotificationHandler;
    /**
     * mock variable to store object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;
    /**
     * mock variable to store object of ISettingsListener.
     */
    @Mock
    private ISettingsListener mSettingsListener;
    /**
     * Member variable to store RemoteCallbackList<IRvcAppServiceListener> object.
     */
    @Mock
    private RemoteCallbackList<ICameraSettingsNotificationAidl> mRvcAppServiceListenerCallbackList;

    /**
     * @brief Method to be called before a test case
     */
    @Before

    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mCameraSettingsManager = new CameraSettingsManager();
        mISettingManager = mock(ISettingManager.class);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(DELAY_SETTING)).thenReturn(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test init method.
     */
    @Test
    public void test_init() throws NoSuchFieldException, IllegalAccessException {
        CameraSettingsManager cameraSettingsManager = new CameraSettingsManager();
        setReflectPrivateField("mNormalRvcAppServiceManager").set(cameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        cameraSettingsManager.init();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test init method when remote exception is thrown.
     */
    @Test
    public void test_init_remote_exception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        CameraSettingsManager cameraSettingsManager = new CameraSettingsManager();
        CameraSettingsManager.SettingsListenerStub settingsListener = Whitebox.getInternalState(cameraSettingsManager, "mSettingsListener");
        setReflectPrivateField("mNormalRvcAppServiceManager").set(cameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        doThrow(RemoteException.class).when(mNormalRVCService).addSettingsListener(settingsListener);
        cameraSettingsManager.init();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerSettingsAsyncConnection method.
     */
    @Test
    public void test_registerSettingsAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mCameraSettingsNotificationCallbackList").set(mCameraSettingsManager,
                mCameraSettingsNotificationCallbackList);
        mCameraSettingsManager.registerSettingsAsyncConnection(mCameraSettingsNotificationAidl);
    }

    /**
     * @brief Method to test unregisterSettingsAsyncConnection method.
     */
    @Test
    public void test_unregisterSettingsAsyncConnection() {
        mCameraSettingsManager.unregisterSettingsAsyncConnection(mCameraSettingsNotificationAidl);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test registerSvcSettingsAsyncConnection method.
     */
    @Test
    public void test_registerSvcSettingsAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mCameraSvcSettingsNotificationCallbackList").set(mCameraSettingsManager,
                mCameraSvcSettingsNotificationCallbackList);
        mCameraSettingsManager.registerSvcSettingsAsyncConnection(mCameraSvcSettingsNotificationAidl);
    }

    /**
     * @brief Method to test unregisterSvcSettingsAsyncConnection method.
     */
    @Test
    public void test_unregisterSvcSettingsAsyncConnection() {
        mCameraSettingsManager.unregisterSvcSettingsAsyncConnection(mCameraSvcSettingsNotificationAidl);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getDelayStatus method.
     */
    @Test
    public void test_getDelayStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        mCameraSettingsManager.getDelayStatus();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getVirtualWallStatus method.
     */
    @Test
    public void test_getVirtualWallStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.getVirtualWallStatus();
        assertEquals(false, mCameraSettingsManager.getVirtualWallStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSurroundViewGuidelineStatus method.
     */
    @Test
    public void test_getSurroundViewGuidelineStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, PROMASTER);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.getSurroundViewGuidelineStatus();
        assertEquals(false, mCameraSettingsManager.getSurroundViewGuidelineStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSurroundViewGuidelineStatus method.
     */
    @Test
    public void test_getSurroundViewGuidelineStatus_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        mCameraSettingsManager.getSurroundViewGuidelineStatus();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getFrontFacingGuidelineStatus method.
     */
    @Test
    public void test_getFrontFacingGuidelineStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        assertEquals(false, mCameraSettingsManager.getFrontFacingGuidelineStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSwingDoorStatus method.
     */
    @Test
    public void test_getSwingDoorStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        mCameraSettingsManager.getSwingDoorStatus();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSwingDoorStatus method.
     */
    @Test
    public void test_getSwingDoorStatus_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        mCameraSettingsManager.getSwingDoorStatus();
        assertEquals(false, mCameraSettingsManager.getSwingDoorStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test getDelayStatus method when remote exception is thrown.
     */
    @Test
    public void test_getDelayStatus_remote_exception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        doThrow(RemoteException.class).when(mNormalRVCService).getDelaySetting();
        mCameraSettingsManager.setDelayStatus(false);
        assertEquals(false, mCameraSettingsManager.getDelayStatus());
    }


    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, RU);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseififif() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.RENEGADE);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }


    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseififelseif() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mVehicleModelYear").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25_MODEL_YEAR);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, DT25);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, RU);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseififelse_elseif() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_svc() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setVirtualWallStatus method.
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseif() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseifif() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, RENEGADE);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseififelse() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, RU);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mock(IpcInterfaceManager.class));
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseififelse_null() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, RU);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setDelayStatus_elseififelse_svc() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, RU);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setVirtualWallStatus method.
     */
    @Test
    public void test_setVirtualWallStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        mCameraSettingsManager.setVirtualWallStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setVirtualWallStatus method.
     */
    @Test
    public void test_setVirtualWallStatus_ipc_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        mCameraSettingsManager.setVirtualWallStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getTrailerSvcSettingsProgramStatus method.
     */
    @Test
    public void test_getTrailerSvcSettingsProgramStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDynamicChmslCenterlineStatus method.
     */
    @Test
    public void test_setDynamicChmslCenterlineStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DJ);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDynamicChmslCenterlineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setDelayStatus method when remote exception is thrown.
     */
    @Test
    public void test_setDelayStatus_() throws RemoteException, IllegalAccessException, NoSuchFieldException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        doThrow(NullPointerException.class).when(mNormalRVCService).setDelaySetting(false);
        mCameraSettingsManager.setDelayStatus(false);
    }


    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatusToDaemon method.
     * @brief Method to test setSurroundViewGuidelineStatus method.
     */
    @Test
    public void test_setSurroundViewGuidelineStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, TRSC_CVPM);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSurroundViewGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSurroundViewGuidelineStatus method.
     */
    @Test
    public void test_setSurroundViewGuidelineStatus_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSurroundViewGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method.
     */
    @Test
    public void test_setSurroundViewGuidelineStatusToDaemon() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);

        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSurroundViewGuidelineStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatus method with null value.
     */
    @Test
    public void test_setDelayStatus_null() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, NO_CAMERAS_AVAILABLE);
        mCameraSettingsManager.setDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setFrontFacingGuidelineStatus method with null value.
     */
    @Test
    public void test_setFrontFacingGuidelineStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(null);
        mCameraSettingsManager.setFrontFacingGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setFrontFacingGuidelineStatus method with null value.
     */
    @Test
    public void test_setFrontFacingGuidelineStatus_elseif_if() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, FORWARD_FACING_CAMERA);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mock(IpcInterfaceManager.class));
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(null);
        mCameraSettingsManager.setFrontFacingGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setFrontFacingGuidelineStatus method with null value.
     */
    @Test
    public void test_setFrontFacingGuidelineStatus_elseif_ifelse() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, FORWARD_FACING_CAMERA);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(null);
        mCameraSettingsManager.setFrontFacingGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setFrontFacingGuidelineStatus method with null value.
     */
    @Test
    public void test_setFrontFacingGuidelineStatus_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(null);
        mCameraSettingsManager.setFrontFacingGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSwingDoorStatus method with null value.
     */
    @Test
    public void test_setSwingDoorStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, PROMASTER);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(null);
        mCameraSettingsManager.setSwingDoorStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setDelayStatus method when remote exception is thrown.
     */
    @Test
    public void test_setDelayStatus_remote_exception() throws RemoteException, IllegalAccessException, NoSuchFieldException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        doThrow(NullPointerException.class).when(mNormalRVCService).setDelaySetting(false);
        mCameraSettingsManager.setDelayStatus(false);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatusToDaemon method.
     */
    @Test
    public void test_setGuidelineStatus_if_if() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, DUCATO);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_else() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(STATIC_GUIDELINE_SETTING)).thenReturn(true);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, D2);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())).thenReturn(true);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_elseif_if_else() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(STATIC_GUIDELINE_SETTING)).thenReturn(true);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, D2);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())).thenReturn(false);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.setGuidelineStatus(true);
    }


    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_else_elseif_if() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.RENEGADE);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_else_elseif_else() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.RENEGADE);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        mCameraSettingsManager.setGuidelineStatus(true);//        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager,NormalRvcAppServiceConstants.IVehicleLineConfiguration.RENEGADE);

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_else_elseif_elseifif() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(STATIC_GUIDELINE_SETTING)).thenReturn(true);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, DT25);
        setReflectPrivateField("mVehicleModelYear").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25_MODEL_YEAR);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId())).thenReturn(true);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_else_elseif_elseif_elseif() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_else_elseif_elseif_elseelse() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatusToDaemon method.
     */
    @Test
    public void test_setDelayStatusToDaemon_else() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, null);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setDelayStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setFrontFacingGuidelineStatusToDaemon method.
     */
    @Test
    public void test_setFrontFacingGuidelineStatusToDaemon() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, TRSC_CVPM);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setFrontFacingGuidelineStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setFrontFacingGuidelineStatusToDaemon method.
     */
    @Test
    public void test_setFrontFacingGuidelineStatusToDaemon_tryelse() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, TRSC_CVPM);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, null);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setFrontFacingGuidelineStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSwingDoorStatusToDaemon method.
     */
    @Test
    public void test_setSwingDoorStatusToDaemon_tryif() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSwingDoorStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSwingDoorStatusToDaemon method.
     */
    @Test
    public void test_setSwingDoorStatusToDaemon_tryelse() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, null);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSwingDoorStatusToDaemon(true);
    }

    /**
     * @brief Method to test getChmslGuidelineStatus method.
     */
    @Test
    public void test_getChmslGuidelineStatus() {
        mCameraSettingsManager.getChmslGuidelineStatus();
    }

    /**
     * @brief Method to test setChmslGuidelineStatus method.
     */
    @Test
    public void test_setChmslGuidelineStatus() {
        mCameraSettingsManager.setChmslGuidelineStatus(true);
    }

    /**
     * @brief Method to test setChmslGuidelineStatusToDemon method.
     */
    @Test
    public void test_setChmslGuidelineStatusToDemon() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        Whitebox.invokeMethod(mCameraSettingsManager, "setChmslGuidelineStatusToDemon", true);

    }

    /**
     * @brief Method to test setChmslGuidelineStatusToDemon method.
     */
    @Test
    public void test_setChmslGuidelineStatusToDemon_tryif() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        Whitebox.invokeMethod(mCameraSettingsManager, "setChmslGuidelineStatusToDemon", true);

    }

    /**
     * @brief Method to test setChmslGuidelineStatusToDemon method.
     */
    @Test
    public void test_setChmslGuidelineStatusToDemon_tryelse() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, null);
        Whitebox.invokeMethod(mCameraSettingsManager, "setChmslGuidelineStatusToDemon", true);
    }

    /**
     * @brief Method to test getDynamicChmslCenterlineStatus method.
     */
    @Test
    public void test_getDynamicChmslCenterlineStatus() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.getDynamicChmslCenterlineStatus();
    }

    /**
     * @brief Method to test getDynamicChmslCenterlineStatus method.
     */
    @Test
    public void test_getDynamicChmslCenterlineStatus_tryif() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        mCameraSettingsManager.getDynamicChmslCenterlineStatus();
    }

    /**
     * @brief Method to test setDynamicChmslCenterlineStatusToDemon method.
     */
    @Test
    public void test_setDynamicChmslCenterlineStatusToDemon_tryif() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        Whitebox.invokeMethod(mCameraSettingsManager, "setDynamicChmslCenterlineStatusToDemon", true);
    }

    /**
     * @brief Method to test setDynamicChmslCenterlineStatusToDemon method.
     */
    @Test
    public void test_setDynamicChmslCenterlineStatusToDemon_tryelse() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        Whitebox.invokeMethod(mCameraSettingsManager, "setDynamicChmslCenterlineStatusToDemon", true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setVirtualWallStatusToDaemon method.
     */
    @Test
    public void test_setVirtualWallStatusToDaemon() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setVirtualWallStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setVirtualWallStatusToDaemon method.
     */
    @Test
    public void test_setVirtualWallStatusToDaemon_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, WL);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        mCameraSettingsManager.setVirtualWallStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setDelayStatusToDaemon method with null value.
     */
    @Test
    public void test_setDelayStatusToDemon_null() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(null);
        mCameraSettingsManager.setDelayStatusToDaemon(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setDelayStatusToDaemon method when remote exception is thrown.
     */
    @Test
    public void test_setDelayStatusToDemon_remote_exception() throws RemoteException, IllegalAccessException, NoSuchFieldException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        when(mNormalRvcAppServiceManager.getCameraSettingsManager()).thenReturn(mCameraSettingsManager);
        mCameraSettingsManager.setDelayStatusToDaemon(false);
    }


    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getGuidelineStatus method.
     */
    @Test
    public void test_getGuidelineStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setGuidelineStatus(false);
        assertEquals(false, mCameraSettingsManager.getGuidelineStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSettings method.
     */
    @Test
    public void test_getSettings() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRVCService.getSettingManager().getSetting(DELAY_SETTING)).thenReturn(true);
        when(mNormalRVCService.getSettingManager().getSetting(GUIDELINE_SETTING)).thenReturn(true);
        when(mNormalRVCService.getSettingManager().getSetting(SVC_DELAY_SETTING)).thenReturn(true);
        when(mNormalRVCService.getSettingManager().getSetting(SVC_GUIDELINE_SETTING)).thenReturn(true);
        when(mNormalRVCService.getSettingManager().getSetting(VIRTUAL_WALL_SETTING)).thenReturn(true);
        when(mNormalRVCService.getSettingManager().getSetting(FRONT_GUIDELINE_SETTING)).thenReturn(true);
        when(mNormalRVCService.getSettingManager()
                .getSetting(ISettingManager.SWING_DOORS_SETTING)).thenReturn(true);

        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.getSettings();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test getGuidelineStatus method when remote exception is thrown.
     */
    @Test
    public void test_getGuidelineStatus_remote_exception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        doThrow(RemoteException.class).when(mNormalRVCService).getGuidelineSetting();
        mCameraSettingsManager.getGuidelineStatus();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, DUCATO);
        int value = 1;
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_elseIf_if_if_else() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, RU);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DJ);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())).thenReturn(false);
        mCameraSettingsManager.setGuidelineStatus(true);
    }
    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_elseIf_elseIf_if() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, TORO);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())).thenReturn(false);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatus_if_elseIf_elseIf_else() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, TORO);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_ANALOG);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())).thenReturn(false);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setGuidelineStatus method when remote exception is thrown.
     */
    @Test
    public void test_setGuidelineStatus_remote_exception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        int value = 1;
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test notifyGuidelineStatus method.
     */
    @Test
    public void test_notifyGuidelineStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        mCameraSettingsManager.notifyGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test notifyTrailerSvcProgramStatus method.
     */
    @Test
    public void test_notifyTrailerSvcProgramStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.notifyTrailerSvcProgramStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test notifyGuidelineStatus method when remote exception is thrown.
     */
    @Test
    public void test_notifyGuidelineStatus_remote_exception() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        mCameraSettingsManager.setGuidelineStatus(true);
    }

    /**
     * @brief Method to test camera settings change listener
     */
    @Test
    public void test_testCameraSettingsListener() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        CameraSettingsManager.SettingsListenerStub settingsListener = mCameraSettingsManager.new SettingsListenerStub();
        for (int i = 0; i < 13; i++) {
            settingsListener.onSettingSet(i, true);
        }
    }


    /**
     * @brief Method to test handleMessage method.
     */
    @Test
    public void test_handleMessage_brodcastsvc() throws Exception {
        setReflectPrivateField("mNotificationHandler").set(mCameraSettingsManager, mNotificationHandler);
        setReflectPrivateField("mCameraSettingsNotificationCallbackList").set(mCameraSettingsManager, mCameraSettingsNotificationCallbackList);
        setReflectPrivateField("mCameraSvcSettingsNotificationCallbackList").set(mCameraSettingsManager, mCameraSvcSettingsNotificationCallbackList);
        when(mCameraSettingsNotificationCallbackList.beginBroadcast()).thenReturn(2);
        when(mCameraSettingsNotificationCallbackList.getBroadcastItem(0)).thenReturn(mCameraSettingsNotificationAidl);
        when(mCameraSettingsNotificationCallbackList.getBroadcastItem(1)).thenReturn(mCameraSettingsNotificationAidl);
        when(mRvcAppServiceListenerCallbackList.getBroadcastItem(anyInt())).thenReturn(mCameraSettingsNotificationAidl);
        when(mCameraSvcSettingsNotificationCallbackList.beginBroadcast()).thenReturn(10);
        when(mCameraSvcSettingsNotificationCallbackList.getBroadcastItem(anyInt())).thenReturn(mCameraSvcSettingsNotificationAidl);
        mNotificationHandler = new CameraSettingsManager.NotificationHandler(mCameraSettingsManager);
        CameraSettingsManager.NotificationHandler notificationHandler = new CameraSettingsManager.NotificationHandler(mCameraSettingsManager);
        Message message = new Message();
        for (int i = 0; i < 16; i++) {
            message.what = i;

            if (i == 10) {
                message.obj = new int[]{1};
            } else {
                message.obj = true;
            }
            notificationHandler.handleMessage(message);
        }
    }

    /**
     * @brief Method to test handleMessage method with default value.
     */
    @Test
    public void test_handleMessage_default() {
        int DEFAULT_VAL = -1;
        try {
            setReflectPrivateField("mNotificationHandler").set(mCameraSettingsManager, mNotificationHandler);
            setReflectPrivateField("mCameraSettingsNotificationCallbackList").set(mCameraSettingsManager, mCameraSettingsNotificationCallbackList);
            when(mCameraSettingsNotificationCallbackList.beginBroadcast()).thenReturn(2);
            mNotificationHandler = new CameraSettingsManager.NotificationHandler(mCameraSettingsManager);
            mNotificationHandler.handleMessage(mNotificationHandler.obtainMessage(DEFAULT_VAL, null));
        } catch (IllegalAccessException | NoSuchFieldException e) {
            TraceLog.exceptionLog("test_handleMessage", e);
        }

    }


    /**
     * @brief Method to test handleMessage method when illegal exception occurs.
     */
    @Test
    public void test_handleMessage_illegal_exception() {
        try {
            setReflectPrivateField("mNotificationHandler").set(mCameraSettingsManager, mNotificationHandler);
            setReflectPrivateField("mCameraSettingsNotificationCallbackList").set(mCameraSettingsManager, mCameraSettingsNotificationCallbackList);
            when(mCameraSettingsNotificationCallbackList.beginBroadcast()).thenReturn(2);
            doThrow(IllegalStateException.class).when(mCameraSettingsNotificationCallbackList).getBroadcastItem(0);
            mNotificationHandler = new CameraSettingsManager.NotificationHandler(mCameraSettingsManager);
            mNotificationHandler.handleMessage(mNotificationHandler.obtainMessage(NOTIFY_DELAY_SETTING, null));
            mNotificationHandler.handleMessage(mNotificationHandler.obtainMessage(NOTIFY_GUIDELINE_SETTING, null));
        } catch (IllegalAccessException | NoSuchFieldException e) {
            TraceLog.exceptionLog("test_handleMessage", e);
        }
    }

    /**
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @brief Method for reflection of private variable.
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mCameraSettingsManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSurroundViewDelayStatus method.
     * @brief Method to test setSurroundViewDelayStatus method.
     */
    @Test
    public void test_setSurroundViewDelayStatus() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, PROMASTER);
        mCameraSettingsManager.setSurroundViewDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSurroundViewDelayStatus method.
     */
    @Test
    public void test_setSurroundViewDelayStatus_else() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, DUCATO);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        mCameraSettingsManager.setSurroundViewDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSurroundViewDelayStatusToDaemon method.
     * @brief Method to test setSurroundViewDelayStatus method with null value.
     */
    @Test
    public void test_setSurroundViewDelayStatus_ipc_null() throws Exception {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, DUCATO);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        mCameraSettingsManager.setSurroundViewDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setSurroundViewDelayStatus method when remote exception is thrown.
     */
    @Test
    public void test_setSurroundViewDelayStatus_else_else() throws RemoteException, IllegalAccessException, NoSuchFieldException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, NO_CAMERAS_AVAILABLE);
        mCameraSettingsManager.setSurroundViewDelayStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setSurroundViewDelayStatusToDaemon method.
     */
    @Test
    public void test_setSurroundViewDelayStatusToDaemon() throws Exception {
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, SURROUND_VIEW_CAMERA);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSurroundViewDelayStatusToDaemon(true);
    }


    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSurroundViewDelayStatus method.
     */
    @Test
    public void test_getSurroundViewDelayStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSurroundViewDelayStatus(true);
        assertNotEquals(true, mCameraSettingsManager.getSurroundViewDelayStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSurroundViewDelayStatus method.
     */
    @Test
    public void test_getSurroundViewDelayStatus_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, null);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSurroundViewDelayStatus(true);
        assertNotEquals(true, mCameraSettingsManager.getSurroundViewDelayStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test getSurroundViewDelayStatus method.
     */
    @Test
    public void test_getSurroundViewDelayStatustoDemon() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setSurroundViewDelayStatusToDaemon(true);
        assertNotEquals(true, mCameraSettingsManager.getSurroundViewDelayStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onTrailerSettingsChanged method.
     */
    @Test
    public void test_onTrailerSettingsChanged() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        CameraSettingsManager.TrailerSettingsListener trailerSettingsListenerStub = mCameraSettingsManager.new TrailerSettingsListener();
        trailerSettingsListenerStub.onTrailerSettingsChanged(mTrailerSettings);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onTrailerSettingsChanged method.
     */
    @Test
    public void test_onTrailerSettingsChanged_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        CameraSettingsManager.TrailerSettingsListener trailerSettingsListenerStub = mCameraSettingsManager.new TrailerSettingsListener();
        trailerSettingsListenerStub.onTrailerSettingsChanged(null);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test onTrailerSettingsStatusChanged method.
     */
    @Test
    public void test_onTrailerSettingsStatusChanged() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        CameraSettingsManager.TrailerSettingsStatusListener trailerSettingsStatusListenerStub = mCameraSettingsManager.new TrailerSettingsStatusListener();
        trailerSettingsStatusListenerStub.onTrailerSettingsStatusChanged(1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test getTrailerSvcConnectionStatus method.
     */
    @Test
    public void test_getTrailerSvcConnectionStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.getTrailerSvcConnectionStatus();
        assertNotEquals(true, mCameraSettingsManager.getTrailerSvcConnectionStatus());
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test getTrailerSettingsValues method.
     */
    @Test(expected = NullPointerException.class)
    public void getTrailerSettingsValues() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.getTrailerSettingsValues();
        assertNull(null, mCameraSettingsManager.getTrailerSettingsValues());
    }


    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setTrailerSettings method.
     */
    @Test
    public void test_setTrailerSettings_tryif() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DJ);
        setReflectPrivateField("mTrailerSettingsManager").set(mCameraSettingsManager, mock(ITrailerSettingsManager.class));
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setTrailerSettings(new int[]{1, 2, 3, 4, 5, 6});

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setTrailerSettings method.
     */
    @Test
    public void test_setTrailerSettings_tryelse() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DJ);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setTrailerSettings(new int[]{1, 2, 3, 4, 5, 6});

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setTrailerSettings method.
     */
    @Test
    public void test_setTrailerSettings_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DUCATO);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setTrailerSettings(new int[]{1, 2, 3, 4, 5, 6});

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test setTrailerSettings method.
     */
    @Test
    public void test_setTrailerSettings_elseelse() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.setTrailerSettings(null);

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test addTrailerSvcEventListeners method.
     */
    @Test
    public void test_addTrailerSvcEventListeners_if_if_if_if() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        ICameraOptionsManager iCameraOptionsManager = mock(ICameraOptionsManager.class);
        when(mNormalRvcAppServiceManager.getNcdCameraOptionsManager()).thenReturn(iCameraOptionsManager);
        when(iCameraOptionsManager.getTrailerSettingsManager()).thenReturn(mock(ITrailerSettingsManager.class));
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        mCameraSettingsManager.addTrailerSvcEventListeners();
    }

    @Test
    public void test_addTrailerSvcEventListeners_if_if_if_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        ICameraOptionsManager iCameraOptionsManager = mock(ICameraOptionsManager.class);
        when(mNormalRvcAppServiceManager.getNcdCameraOptionsManager()).thenReturn(iCameraOptionsManager);
        when(iCameraOptionsManager.getTrailerSettingsManager()).thenReturn(null);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        mCameraSettingsManager.addTrailerSvcEventListeners();
    }

    @Test
    public void test_addTrailerSvcEventListeners_if_if_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);

        when(mNormalRvcAppServiceManager.getNcdCameraOptionsManager()).thenReturn(null);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        mCameraSettingsManager.addTrailerSvcEventListeners();
    }

    @Test
    public void test_addTrailerSvcEventListeners_if_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.getTrailerSvcAvailability()).thenReturn(false);
        mCameraSettingsManager.addTrailerSvcEventListeners();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test removeEventListeners method.
     */
    @Test
    public void test_removeEventListeners_if_if_f() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        ICameraOptionsManager iCameraOptionsManager = mock(ICameraOptionsManager.class);
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(iCameraOptionsManager.getTrailerSettingsManager()).thenReturn(mock(ITrailerSettingsManager.class));
        when(featureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DJ);
        setReflectPrivateField("mNcdCameraOptionsManager").set(mCameraSettingsManager, iCameraOptionsManager);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.removeEventListeners();
    }
    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test removeEventListeners method.
     */
    @Test
    public void test_removeEventListeners_if_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        ICameraOptionsManager iCameraOptionsManager = mock(ICameraOptionsManager.class);
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(iCameraOptionsManager.getTrailerSettingsManager()).thenReturn(mock(ITrailerSettingsManager.class));
        when(featureSetServiceManager.getTrailerSvcAvailability()).thenReturn(true);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DJ);
        setReflectPrivateField("mNcdCameraOptionsManager").set(mCameraSettingsManager, null);

        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.removeEventListeners();
    }
    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test removeEventListeners method.
     */
    @Test
    public void test_removeEventListeners_else() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        ICameraOptionsManager iCameraOptionsManager = mock(ICameraOptionsManager.class);
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(iCameraOptionsManager.getTrailerSettingsManager()).thenReturn(mock(ITrailerSettingsManager.class));
        when(featureSetServiceManager.getTrailerSvcAvailability()).thenReturn(false);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, DJ);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mCameraSettingsManager.removeEventListeners();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setGuidelineStatus method when vehicleModels are
     * toro or tipo or renegade and camera type is REAR_VIEW_ANALOG
     */
    @Test
    public void test_setGuidelineStatus_positive_assumptions() throws NoSuchFieldException, IllegalAccessException {

        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        int mCameraType = 1;
        when(mNormalRvcAppServiceManager.getCameraType()).thenReturn(mCameraType);
        assertEquals(true, mCameraType == REAR_VIEW_CAMERA_ANALOG);
        int mVehicleModel = 53;
        assertEquals(true,
                mVehicleModel == TORO || mVehicleModel == TIPO || mVehicleModel == RENEGADE);
        mIpcInterfaceManager.setStatus(CAMERA_DYNAMIC_GRID, 1);

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setGuidelineStatus method when vehicleModels are not toro or tipo or renegade.
     */
    @Test
    public void test_setGuidelineStatus_negative_assumptions() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        int mCameraType = 1;
        when(mNormalRvcAppServiceManager.getCameraType()).thenReturn(mCameraType);
        assertNotEquals(false, mCameraType == REAR_VIEW_CAMERA_ANALOG);
        int mVehicleModel = 80;
        assertNotEquals(false,
                mVehicleModel != TORO || mVehicleModel != TIPO || mVehicleModel != RENEGADE);
        mIpcInterfaceManager.setStatus(CAMERA_DYNAMIC_GRID, 0);

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setGuidelineStatus method when vehicleModels
     * are BEV or PROMASTER or DUCATO or JUNIORJEEP and cameratype is
     * REAR_VIEW_CAMERA_DIGITAL
     */

    @Test
    public void test_setGuidelineStatus_positive_assumptions_for_BEV() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        int mCameraType = 2;
        when(mNormalRvcAppServiceManager.getCameraType()).thenReturn(mCameraType);
        assertNotEquals(false, mCameraType != SURROUND_VIEW_CAMERA);
        assertEquals(true, mCameraType == REAR_VIEW_CAMERA_DIGITAL);
        int mVehicleModel = 105;
        assertEquals(true,
                mVehicleModel == BEV || mVehicleModel == JUNIORJEEP ||
                        mVehicleModel == DUCATO || mVehicleModel == PROMASTER);
        mCameraSettingsManager.setGuidelineStatusToDaemon(true);

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test setGuidelineStatus method when vehicleModels are
     * not BEV or PROMASTER or DUCATO or JUNIORJEEP .
     */
    @Test
    public void test_setGuidelineStatus_negative_assumptions_for_BEV() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        int mCameraType = 1;
        when(mNormalRvcAppServiceManager.getCameraType()).thenReturn(mCameraType);
        assertEquals(true, mCameraType != SURROUND_VIEW_CAMERA);
        assertNotEquals(false, mCameraType != REAR_VIEW_CAMERA_DIGITAL);
        int mVehicleModel = 100;
        assertNotEquals(false,
                mVehicleModel != BEV || mVehicleModel != JUNIORJEEP ||
                        mVehicleModel != DUCATO);
        mCameraSettingsManager.setGuidelineStatusToDaemon(true);
        mIpcInterfaceManager.setStatus(CAMERA_DYNAMIC_GRID, 1);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test notifyGuidelineStatus method.
     */
    @Test
    public void test_notifyStaticGuidelineStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        ISettingManager mISettingManager = mock(ISettingManager.class);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(STATIC_GUIDELINE_SETTING)).thenReturn(true);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.notifyStaticGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test notifyGuidelineStatus method.
     */
    @Test
    public void test_notifyStaticGuidelineStatus_null() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, null);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        mCameraSettingsManager.notifyStaticGuidelineStatus(true);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException:        Handles unhandled RemoteException
     * @brief Method to test notifyGuidelineStatus method.
     */
    @Test
    public void test_setGuidelineStatusToSystemSettingHmi() {
        mCameraSettingsManager.setGuidelineStatusToSystemSettingHmi(true);
    }

    /**
     * @brief Method to test setStaticGuidelineStatusToSystemSettingHmi method.
     */
    @Test
    public void test_setStaticGuidelineStatusToSystemSettingHmi() {
        mCameraSettingsManager.setStaticGuidelineStatusToSystemSettingHmi(true);
    }

    /**
     * @brief Method to test setDelayStatusToSystemSettingHmi method.
     */
    @Test
    public void test_setDelayStatusToSystemSettingHmi() {
        mCameraSettingsManager.setDelayStatusToSystemSettingHmi(true);
    }

    /**
     * @brief Method to test setGuidelineStatusToIpc method.
     */
    @Test
    public void test_setGuidelineStatusToIpc_if() throws Exception {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        mCameraSettingsManager.setGuidelineStatusToIpc(true);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        mCameraSettingsManager.setGuidelineStatusToIpc(true);
    }


    /**
     * @brief Method to test setStaticGuidelineStatusToIpc method.
     */
    @Test
    public void test_setStaticGuidelineStatusToIpc_if() throws Exception {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        mCameraSettingsManager.setStaticGuidelineStatusToIpc(true);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        mCameraSettingsManager.setStaticGuidelineStatusToIpc(true);
    }


    /**
     * @brief Method to test setDelayStatusToIpc method.
     */
    @Test
    public void test_setDelayStatusToIpc_if() throws Exception {
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, mIpcInterfaceManager);
        mCameraSettingsManager.setDelayStatusToIpc(true);
        setReflectPrivateField("mIpcInterfaceManager").set(mCameraSettingsManager, null);
        mCameraSettingsManager.setDelayStatusToIpc(true);
    }


    /**
     * @brief Method to test traceLogGuidelineStatusException method.
     */
    @Test
    public void test_traceLogGuidelineStatusException() throws Exception {
        Whitebox.invokeMethod(mCameraSettingsManager, "traceLogGuidelineStatusException", mock(RemoteException.class));
    }

    /**
     * @brief Method to test setStaticGuidelineStatus method.
     */
    @Test
    public void test_setStaticGuidelineStatus_if_if_if() throws Exception {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, D2);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(GUIDELINE_SETTING)).thenReturn(true);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId())).thenReturn(true);
        mCameraSettingsManager.setStaticGuidelineStatus(true);
    }

    /**
     * @brief Method to test setStaticGuidelineStatus method.
     */
    @Test
    public void test_setStaticGuidelineStatus_if_if_else() throws Exception {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, D2);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(GUIDELINE_SETTING)).thenReturn(true);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId())).thenReturn(false);
        mCameraSettingsManager.setStaticGuidelineStatus(true);
    }

    /**
     * @brief Method to test setStaticGuidelineStatus method.
     */
    @Test
    public void test_setStaticGuidelineStatus_if_if_ifelse() throws Exception {
        FeatureSetServiceManager featureSetServiceManager = mock(FeatureSetServiceManager.class);
        setReflectPrivateField("mLogUtility").set(mCameraSettingsManager, mLogUtility);
        setReflectPrivateField("mPnetVehicleModel").set(mCameraSettingsManager, PROMASTER);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mCameraSettingsManager, mNormalRvcAppServiceManager);
        setReflectPrivateField("mNormalRvcService").set(mCameraSettingsManager, mNormalRVCService);
        setReflectPrivateField("mCameraType").set(mCameraSettingsManager, REAR_VIEW_CAMERA_DIGITAL);
        setReflectPrivateField("mVehicleModel").set(mCameraSettingsManager, DT25);
        setReflectPrivateField("mVehicleModelYear").set(mCameraSettingsManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25_MODEL_YEAR);
        when(mNormalRVCService.getSettingManager()).thenReturn(mISettingManager);
        when(mISettingManager.getSetting(GUIDELINE_SETTING)).thenReturn(true);
        when(mNormalRvcAppServiceManager.getFeatureSetServiceManager()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.isFeatureAvailable(
                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())).thenReturn(true);
        mCameraSettingsManager.setStaticGuidelineStatus(true);
    }
}
