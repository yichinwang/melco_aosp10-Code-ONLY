/**
 * @file FeatureSetServiceManagerTest.java
 * @brief This file contains the Junit test cases for FeatureSetServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy Surendran
 */
package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.featureset;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehicleconfig.NormalRvcVehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for FeatureSetServiceManager class.
 * All the test cases for methods in the FeatureSetServiceManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class FeatureSetServiceManagerTest {

    /**
     * variable to store object of FeatureSetServiceManager.
     */
    @InjectMocks
    private FeatureSetServiceManager mFeatureSetServiceManager;
    /**
     * variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * variable to store object of Context.
     */
    @Mock
    private Context mContext;
    /**
     * variable to store object of ComponentName.
     */
    @Mock
    private ComponentName componentName;
    /**
     * variable to store object of IBinder.
     */
    @Mock
    private IBinder iBinder;
    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    @Mock
    private IFeatureSetService mIFeatureSetService;

    /**
     * Member variable to hold the instance on NormalRvcVehicleConfigManager.
     */
    @Mock
    private NormalRvcVehicleConfigManager vehicleConfigManager;


    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        Application mApplication = RuntimeEnvironment.application;
        mContext = mApplication.getApplicationContext();
    }

    /**
     * @brief Method to test bindFeatureSetService.
     */
    @Test
    public void test_bindFeatureSetService() {
        mFeatureSetServiceManager.bindFeatureSetService(mContext);
    }

    /**
     * @brief Method to test test_onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() throws Exception{
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(1);
        setReflectPrivateField("mNormalRvcAppServiceManager").set(mFeatureSetServiceManager,mNormalRvcAppServiceManager);
        mFeatureSetServiceManager.onServiceConnected(componentName, iBinder);
    }

    /**
     * @brief Method to test onServiceDisConnected.
     */
    @Test
    public void test_onServiceDisConnected() {
        mFeatureSetServiceManager.onServiceDisconnected(componentName);
    }

    /**
     * @brief Method to test isFeatureAvailable.
     */
    @Test
    public void test_isFeatureAvailable_ifif() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mFeatureSetServiceManager, D2);
        setReflectPrivateField("mIsVehicleModelSupported").set(mFeatureSetServiceManager, true);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(1);
        mFeatureSetServiceManager.isFeatureAvailable(1);
    }

    /**
     * @brief Method to test isFeatureAvailable.
     */
    @Test
    public void test_isFeatureAvailable_ifif_else() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.isFeatureAvailable(1);
    }

    /**
     * @brief Method to test isFeatureAvailable.
     */
    @Test
    public void test_isFeatureAvailable() throws Exception {
        mFeatureSetServiceManager.isFeatureAvailable(1);
    }


    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        FeatureSetServiceManager.getInstance();
    }

    /**
     * @brief Method to test requestAuxCameraAvailability.
     */
    @Test
    public void test_requestAuxCameraAvailability_ifif() throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(D2);
        setReflectPrivateField("mPnetVehicleModel").set(mFeatureSetServiceManager, D2);
        setReflectPrivateField("mIsVehicleModelSupported").set(mFeatureSetServiceManager,true);
        mFeatureSetServiceManager.requestAuxCameraAvailability();
        assertNotNull(mFeatureSetServiceManager.requestAuxCameraAvailability());
    }
    /**
     * @brief Method to test requestAuxCameraAvailability.
     */
    @Test
    public void test_requestAuxCameraAvailability_remoteexception() throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(D2);
        setReflectPrivateField("mPnetVehicleModel").set(mFeatureSetServiceManager, D2);
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, mIFeatureSetService);
        setReflectPrivateField("mIsVehicleModelSupported").set(mFeatureSetServiceManager,true);
        mFeatureSetServiceManager.requestAuxCameraAvailability();
        assertNotNull(mFeatureSetServiceManager.requestAuxCameraAvailability());
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId());
        mFeatureSetServiceManager.requestAuxCameraAvailability();
    }

    /**
     * @brief Method to test requestAuxCameraAvailability.
     */
    @Test
    public void test_requestAuxCameraAvailability_else1() throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(D2);
        mFeatureSetServiceManager.requestAuxCameraAvailability();
        assertNotNull(mFeatureSetServiceManager.requestAuxCameraAvailability());
    }

    /**
     * @brief Method to test requestAuxCameraAvailability.
     */
    @Test
    public void test_requestAuxCameraAvailability_else2() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.requestAuxCameraAvailability();
        assertNotNull(mFeatureSetServiceManager.requestAuxCameraAvailability());
    }


    /**
     * @brief Method to test test_gettrailersvcAvailablity
     */
    @Test
    public void test_gettrailersvcAvailablity_if() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mFeatureSetServiceManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT);
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, mIFeatureSetService);
        when(mIFeatureSetService.isAvailable(
                FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId())).thenReturn(true);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId());
        mFeatureSetServiceManager.getTrailerSvcAvailability();
    }

    /**
     * @brief Method to test test_gettrailersvcAvailablity
     */
    @Test
    public void test_gettrailersvcAvailablity_else() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.getTrailerSvcAvailability();
    }

    /**
     * @brief Method to test surroundviewCamera
     */
    @Test
    public void test_getsurroundviewCameraAvailablity()throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, mIFeatureSetService);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());
        mFeatureSetServiceManager.getSurroundCamAvailability();
    }

    /**
     * @brief Method to test surroundviewCamera
     */
    @Test
    public void test_getsurroundviewCameraAvailablity_else() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.getSurroundCamAvailability();
    }

    /**
     * @brief Method to test chmsl camera
     */
    @Test
    public void test_getchmslCameraAvailablity()throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, mIFeatureSetService);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId());
        mFeatureSetServiceManager.getChmslCameraAvailability();
    }

    /**
     * @brief Method to test chmsl camera
     */
    @Test
    public void test_getchmslCameraAvailablity_else() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.getChmslCameraAvailability();
    }

    /**
     * @brief Method to test backup camera
     */
    @Test
    public void test_getbackupCameraAvailablity()throws Exception {
        when(mNormalRvcAppServiceManager.getPnetVehicleModel()).thenReturn(DJ);
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, mIFeatureSetService);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId());
        mFeatureSetServiceManager.getBackupCamAvailability();
    }

    /**
     * @brief Method to test backup camera
     */
    @Test
    public void test_getbackupCameraAvailablity_else() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.getBackupCamAvailability();
    }

    /**
     * @brief Method to test trg camera
     */
    @Test
    public void test_gettrgCameraAvailablity_if() throws Exception {
        setReflectPrivateField("mPnetVehicleModel").set(mFeatureSetServiceManager, NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT);
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, mIFeatureSetService);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId());
        mFeatureSetServiceManager.getTrgAvailability();
    }

    /**
     * @brief Method to test trg camera
     */
    @Test
    public void test_gettrgCameraAvailablity_else() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.getTrgAvailability();
    }

    /**
     * @brief Method to test getForwardCamAvailability method.
     */
    @Test
    public void test_getForwardCamAvailability_if()throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, mIFeatureSetService);
        doThrow(RemoteException.class).when(mIFeatureSetService).isAvailable(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId());
        mFeatureSetServiceManager.getForwardCamAvailability();
    }

    /**
     * @brief Method to test getForwardCamAvailability method.
     */
    @Test
    public void test_getForwardCamAvailability_else() throws Exception {
        setReflectPrivateField("mIFeatureSetService").set(mFeatureSetServiceManager, null);
        mFeatureSetServiceManager.getForwardCamAvailability();
    }

    /**
     * @brief Method to test isFeatureSetServiceInitialized method.
     */
    @Test
    public void test_isFeatureSetServiceInitialized() {
        mFeatureSetServiceManager.isFeatureSetServiceInitialized();
    }


    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mFeatureSetServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}