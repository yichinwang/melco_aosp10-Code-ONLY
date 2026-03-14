/**
 * @file CameraOptionsManagerTest.java
 * @brief Test class for CameraOptionsManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anju Das
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppService;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IParkAssistanceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.normalrvc.ICameraOptionsManager;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({NormalRvcAppService.class, VehicleConfigManager.class})
@Config(manifest = Config.NONE)
public class CameraOptionsManagerTest {
    @Mock
    CameraOptionsManager mCameraOptionsManager;
    @Mock
    Context mContext;
    @Mock
    LogUtility mLogUtility;
    @Mock
    NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    @Mock
    INormalRVCService mNormalRvcService;
    @Mock
    ICameraAppOptionsStatusListener mListener;
    @Mock
    ICameraOptionsManager mICameraOptionsManager = mock(ICameraOptionsManager.class);
    @Mock
    private RemoteCallbackList<IParkAssistanceListener> mParkAssistListenerCallbackList;

    @Before
    public void setUp() throws Exception {
        suppress(methodsDeclaredIn(VehicleConfigManager.class));
        MockitoAnnotations.initMocks(this);
        mCameraOptionsManager = new CameraOptionsManager();
        mContext = Mockito.mock(Context.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        mNormalRvcAppServiceManager = Mockito.mock(NormalRvcAppServiceManager.class);
        mNormalRvcService = Mockito.mock(INormalRVCService.class);
        mListener = Mockito.mock(ICameraAppOptionsStatusListener.class);

    }
    /**
     * @brief Method to test Start method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_Start_if_if() throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcAppServiceManager", mNormalRvcAppServiceManager);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcService", Mockito.mock(INormalRVCService.class));
        mCameraOptionsManager.start(1, 1);
    }
    /**
     * @brief Method to test Start method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_Start_else() throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcAppServiceManager", mNormalRvcAppServiceManager);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcService", (Object[]) null);
        mCameraOptionsManager.start(1, 1);
    }
    /**
     * @brief Method to test Start method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_Start_exception() throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcService.getICameraOptionsManager()).thenReturn(mICameraOptionsManager);
        when(mNormalRvcAppServiceManager.isVehicleModelSupported()).thenReturn(true);
        Mockito.doThrow(RemoteException.class).when(mICameraOptionsManager).start(1, 1);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcAppServiceManager", mNormalRvcAppServiceManager);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcService", mNormalRvcService);
        mCameraOptionsManager.start(1, 1);
    }
    /**
     * @brief Method to test Start method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_Start_run_exception() throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcService.getICameraOptionsManager()).thenReturn(mICameraOptionsManager);
        when(mNormalRvcAppServiceManager.isVehicleModelSupported()).thenReturn(true);
        Mockito.doThrow(RuntimeException.class).when(mICameraOptionsManager).start(1, 1);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcAppServiceManager", mNormalRvcAppServiceManager);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcService", mNormalRvcService);
        mCameraOptionsManager.start(1, 1);
    }
    /**
     * @brief Method to test GetCameraoption method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_GetCameraOptions_ifIfIf() throws RemoteException {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcService.getICameraOptionsManager()).thenReturn(mICameraOptionsManager);
        when(mICameraOptionsManager.getCameraOptions()).thenReturn(new byte[]{1});
        when(mNormalRvcAppServiceManager.isVehicleModelSupported()).thenReturn(true);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcAppServiceManager", mNormalRvcAppServiceManager);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcService", mNormalRvcService);
        mCameraOptionsManager.getCameraOptions();
    }
    /**
     * @brief Method to test GetCameraoption method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_GetCameraOptions_ifIfElse() throws RemoteException {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        when(mNormalRvcService.getICameraOptionsManager()).thenReturn(mICameraOptionsManager);
        when(mICameraOptionsManager.getCameraOptions()).thenReturn(null);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcAppServiceManager", mNormalRvcAppServiceManager);
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcService", mNormalRvcService);
        mCameraOptionsManager.getCameraOptions();
    }
    /**
     * @brief Method to test GetCameraoption method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_GetCameraOptions_else() throws RemoteException {
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcService", (Object[]) null);
        mCameraOptionsManager.getCameraOptions();
    }
    /**
     * @brief Method to test AddCameraOptionsStatusListener method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_AddCameraOptionsStatusListener() throws RemoteException {
        Whitebox.setInternalState(mCameraOptionsManager, "mNormalRvcAppServiceManager", mNormalRvcAppServiceManager);
        mCameraOptionsManager.addCameraOptionsStatusListener(mListener);
    }
    /**
     * @brief Method to test RemoveCameraOptionsStatusListener method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_RemoveCameraOptionsStatusListener() throws RemoteException {
        mCameraOptionsManager.removeCameraOptionsStatusListener(mock(ICameraAppOptionsStatusListener.class));
    }

    /**
     * @brief Method to test getCameraLaunchMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_getCameraLaunchMode() throws RemoteException {
        Whitebox.setInternalState(mCameraOptionsManager, "mLogUtility", mLogUtility);
        mCameraOptionsManager.getCameraLaunchMode();
    }

    /**
     * @brief Method to test setLaunchMode method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void test_setLaunchMode() throws RemoteException {
        Whitebox.setInternalState(mCameraOptionsManager, "mLogUtility", mLogUtility);
        mCameraOptionsManager.setLaunchMode(1);
    }

}