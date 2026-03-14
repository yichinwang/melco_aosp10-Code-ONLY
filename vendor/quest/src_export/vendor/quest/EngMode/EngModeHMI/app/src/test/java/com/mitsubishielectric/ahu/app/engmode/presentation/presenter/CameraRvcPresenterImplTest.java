package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.cameramode.CameraRvcModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.cameramode.ICameraRvcModel;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.ICameraRvcView;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayControlInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEngineeringModeInterface;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@RunWith(RobolectricTestRunner.class)
@PrepareForTest({CameraRvcPresenterImpl.class, CameraRvcModel.class})
public class CameraRvcPresenterImplTest {

    /**
     * variable to store object of CameraRvcPresenterImpl
     */
    @InjectMocks
    CameraRvcPresenterImpl mCameraRvcPresenterImpl;

    /**
     * variable store object of ICameraRvcView
     */
    @Mock
    private ICameraRvcView mCameraRvcView;

    /**
     * variable store object of ICameraRvcModel
     */
    @Mock
    private CameraRvcModel mCameraRvcModel;

    /**
     * variable store object of Context
     */
    @Mock
    private Context mContext;

    /**
     * variable to store object of CameraRvcModel
     */
    CameraRvcModel mNormalRvcServiceManager;

    /**
     * variable to store object of NormalRvcServiceInterface
     */
    @Mock
    NormalRvcServiceInterface mNormalRvcServiceInterface;

    /**
     * variable to store object of IRvcAppServiceCameraInterface.
     */
    @Mock
    private IRvcAppServiceCameraInterface mRvcAppServiceCameraInterface;

    /**
     * Instance of IEngineeringModeInterface.
     */
    @Mock
    private IEngineeringModeInterface mIEngineeringModeInterface;

    /**
     * Instance of IEMDisplayConfigInterface.
     */
    @Mock
    private IEMDisplayConfigInterface mDisplayConfigInterface;

    /**
     * Instance of IEMDisplayControlInterface.
     */
    @Mock
    private IEMDisplayControlInterface mDisplayControlInterface;


    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test case to check initialize()
     */
    @Test
    public void test_initialize() {
        mCameraRvcPresenterImpl.initialize(mContext);
    }

    /**
     * @brief Test case to check updateBindStatus()
     */
    @Test
    public void test_updateBindStatus() {
        mCameraRvcPresenterImpl.updateBindStatus(1);
        verify(mCameraRvcView, times(1)).updateBindStatus(1);
    }

    /**
     * @brief Test case to check getSurface()
     */
    @Test
    public void test_getSurface() {
        mCameraRvcModel = Mockito.mock(CameraRvcModel.class);

        try {
            Field field = mCameraRvcPresenterImpl.getClass().getDeclaredField("mCameraRvcModel");
            field.setAccessible(true);
            field.set(mCameraRvcPresenterImpl, mCameraRvcModel);

            Whitebox.setInternalState(mCameraRvcModel, "mRvcAppServiceCameraInterface",
                    mRvcAppServiceCameraInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mCameraRvcPresenterImpl.getSurface();
        verify(mCameraRvcModel, times(1)).getSurface();

    }

    /**
     * @brief Test case to check notifyCameraStatus()
     */
    @Test
    public void test_notifyCameraStatus() {
        mCameraRvcPresenterImpl.notifyCameraStatus(2);
        verify(mCameraRvcView,times(1)).notifyCameraStatus(2);
    }

    /**
     * @brief Test case to check endConfig()
     */
    @Test
    public void test_endConfig() {
        boolean status = true;
        try {
            Field field = mCameraRvcPresenterImpl.getClass()
                    .getDeclaredField("mCameraRvcModel");
            field.setAccessible(true);
            field.set(mCameraRvcPresenterImpl, mCameraRvcModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mCameraRvcPresenterImpl.endConfig(true);
        verify(mCameraRvcModel, times(1)).endConfig(status);
    }

    /**
     * @brief Test case to check deInitialize()
     */
    @Test
    public void test_deInitialize() {
        try {
            Field field = mCameraRvcPresenterImpl.getClass()
                    .getDeclaredField("mCameraRvcModel");
            field.setAccessible(true);
            field.set(mCameraRvcPresenterImpl, mCameraRvcModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mCameraRvcPresenterImpl.deInitialize();
        verify(mCameraRvcModel, times(1)).deInitialize();
    }

    /**
     * @brief Test case to check setCameraModeInfo()
     */
    @Test
    public void test_setCameraModeInfo() throws RemoteException {
        try {
            Field field = mCameraRvcPresenterImpl.getClass()
                    .getDeclaredField("mCameraRvcModel");
            field.setAccessible(true);
            field.set(mCameraRvcPresenterImpl, mCameraRvcModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mDisplayConfigInterface.select()).thenReturn(mDisplayControlInterface);
        mCameraRvcPresenterImpl.setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                .CAMERAMODE_BRIGHTNESS, 2);
        verify(mCameraRvcModel, times(1))
                .setCameraModeInfo(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_BRIGHTNESS, 2);
    }

    /**
     * @brief Test case to check getCameraModeInfo()
     */
    @Test
    public void test_getCameraModeInfo() throws RemoteException {
        try {
            Field field = mCameraRvcPresenterImpl.getClass()
                    .getDeclaredField("mCameraRvcModel");
            field.setAccessible(true);
            field.set(mCameraRvcPresenterImpl, mCameraRvcModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mDisplayConfigInterface.select()).thenReturn(mDisplayControlInterface);
        mCameraRvcPresenterImpl.getCameraModeInfo(EngModeHmiConstants.EngModeMainList
                .CAMERAMODE_BRIGHTNESS);
        verify(mCameraRvcModel, times(1))
                .getCameraModeInfo(EngModeHmiConstants.EngModeMainList
                .CAMERAMODE_BRIGHTNESS);
    }

    /**
     * @brief Test case to check setEngModeStatus()
     */
    @Test
    public void test_setEngModeStatus() throws NoSuchFieldException, IllegalAccessException {
        mCameraRvcPresenterImpl.setEngModeStatus(mContext, true);
    }

    /**
     * @brief Test case to check exportCameraConfiguration()
     */
    @Test
    public void test_exportCameraConfiguration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        mCameraRvcPresenterImpl.exportCameraConfiguration(mContext);
    }

    /**
     * @brief Test case to check getEngModeStatus()
     */
    @Test
    public void test_getEngModeStatus() throws NoSuchFieldException, IllegalAccessException {
        mCameraRvcPresenterImpl.getEngModeStatus();
    }

    /**
     * @brief Test case to check getCameraConfigList()
     */
    @Test
    public void test_getCameraConfigList() throws NoSuchFieldException, IllegalAccessException, RemoteException {
       mCameraRvcPresenterImpl.getCameraConfigList(false);
    }

    /**
     * @brief Test case to check getCameraConfigList()
     */
    @Test
    public void test_setSaturation() throws NoSuchFieldException, IllegalAccessException {
        Field field3 = mCameraRvcPresenterImpl.getClass()
                .getDeclaredField("mCameraRvcModel");
        field3.setAccessible(true);
        field3.set(mCameraRvcPresenterImpl, mCameraRvcModel);

        mCameraRvcPresenterImpl.setSaturation(25,0.25f);
        verify(mCameraRvcModel, times(1))
                .setSaturation(25,0.25f);

    }
}