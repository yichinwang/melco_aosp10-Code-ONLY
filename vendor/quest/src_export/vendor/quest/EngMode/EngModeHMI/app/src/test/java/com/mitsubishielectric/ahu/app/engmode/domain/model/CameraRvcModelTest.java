package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.res.Resources;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.cameramode.CameraRvcModel;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.ICameraRvcPresenter;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceBaseAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayControlInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayInfoListInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEngineeringModeInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({CameraRvcModel.class,ServiceConnection.class,NormalRvcServiceInterface.class,IRvcAppServiceListener.class,
        IRvcAppServiceCameraInterface.class,IEngineeringModeInterface.class,IEMDisplayConfigInterface.class,IEMDisplayControlInterface.class,
        ComponentName.class,Context.class, LogUtility.class})
public class CameraRvcModelTest {

    /**
     * variable to store object of CameraRvcModel
     */
    CameraRvcModel mCameraRvcModel;

    /**
     * variable to store object of NormalRvcServiceInterface
     */
    @Mock
    NormalRvcServiceInterface mNormalRvcServiceInterface;

    /**
     * instance of ServiceConnection
     */
    @Mock
    ServiceConnection mNormalRVCServiceConnection;

    /**
     * instance of IRvcAppServiceListener
     */
    @Mock
    private IRvcAppServiceListener mRvcListener;

    /**
     * variable to store object of IRvcAppServiceCameraInterface.
     */
    @Mock
    private IRvcAppServiceCameraInterface mRvcAppServiceCameraInterface;

    /**
     * Instance of IEMCameraConfigListInterface.
     */
    @Mock
    private IEMCameraConfigListInterface mCameraConfigListInterface;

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
     * Instance of IEMDisplayConfigInterface.
     */
    @Mock
    private IEMDisplayInfoListInterface mDisplayInfoListInterface;

    /**
     * Instance of IEMDisplayConfigInterface.
     */
    @Mock
    private IEMCameraConfigInterface mCameraConfigInterface;

    /**
     * Instance of IEMDisplayControlInterface.
     */
    @Mock
    private IEMDisplayControlInterface mDisplayControlInterface;

    /**
     * instance of ComponentName
     */
    @Mock
    ComponentName mComponentName;

    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * instance of IBinder
     */
    @Mock
    IBinder mIBinder;

    /**
     * instance of Resources
     */
    @Mock
    Resources mResources;

    /**
     * variable to store object of IRvcAppServiceBaseAidl.
     */
    @Mock
    private IRvcAppServiceBaseAidl mRvcAppServiceBaseAidl;

    /**
     * instance of RvcListener
     */
    Object mRvcListenerObject;

    /**
     * instance of Callback
     */
    Object mCallbackObject;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        ICameraRvcPresenter mockC = mock(ICameraRvcPresenter.class);
        mCameraRvcModel = new CameraRvcModel(mockC);
        Whitebox.setInternalState(mCameraRvcModel, "mContext", mContext);
        Whitebox.setInternalState(mCameraRvcModel, "mNormalRvcServiceInterface", mNormalRvcServiceInterface);
        Whitebox.setInternalState(mCameraRvcModel, "mDisplayControlInterface", mDisplayControlInterface);
        Whitebox.setInternalState(mCameraRvcModel, "mRvcAppServiceCameraInterface", mRvcAppServiceCameraInterface);
        Whitebox.setInternalState(mCameraRvcModel, "mIEngineeringModeInterface", mIEngineeringModeInterface);
        mRvcListenerObject = setField("mRvcListener");
        mCallbackObject = setField("mCallback");
    }

    /**
     * Method to setField.
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mCameraRvcModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mCameraRvcModel);
    }

    /**
     * Method to test bind service.
     */
    @Test
    public void test_intialize() {
        mCameraRvcModel.initialize(mContext);
    }

   /**
     * Method to connect to Service.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        when(IRvcAppServiceBaseAidl.Stub.asInterface(mIBinder)).thenReturn(mRvcAppServiceBaseAidl);
        Mockito.doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).registerAsyncConnection(any(IRvcAppServiceListener.class));
        Whitebox.invokeMethod(mCallbackObject, "onServiceConnected",mComponentName,mIBinder);
    }

    /**
     * Method to connect to Service.
     */
    @Test
    public void test_onServiceConnected_catch() throws Exception {
        when(IRvcAppServiceBaseAidl.Stub.asInterface(mIBinder)).thenReturn(mRvcAppServiceBaseAidl);
        Mockito.doThrow(IllegalStateException.class).when(mRvcAppServiceBaseAidl).registerAsyncConnection(any(IRvcAppServiceListener.class));
        Whitebox.invokeMethod(mCallbackObject, "onServiceConnected",mComponentName,mIBinder);
    }

    /**
     * @brief Test case to check onServiceDisconnected()
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Whitebox.invokeMethod(mCallbackObject, "onServiceDisconnected",mComponentName);
    }

    /**
     * @brief Test case to check getSurface()
     */
    @Test
    public void test_getSurface() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mCameraRvcModel.getSurface();
        when(mNormalRvcServiceInterface.getCameraInterface())
                .thenReturn(mRvcAppServiceCameraInterface);
        verify(mRvcAppServiceCameraInterface,times(1)).getSurface();
    }

    /**
     * @brief Test case to check getSurface()
     */
    @Test
    public void test_getSurfaceRemoteException() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        mCameraRvcModel.getSurface();
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getSurface();
        mCameraRvcModel.getSurface();
    }

    /**
     * @brief Test case to check EndConfig()
     */
    @Test
    public void test_SuccesCase_EndConfig() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mCameraRvcModel
                .getClass().getDeclaredField("mIEngineeringModeInterface");
        field.setAccessible(true);
        field.set(mCameraRvcModel, mIEngineeringModeInterface);
        Field field1 = mCameraRvcModel
                .getClass().getDeclaredField("mRvcAppServiceCameraInterface");
        field1.setAccessible(true);
        field1.set(mCameraRvcModel, null);
        mCameraRvcModel.endConfig(true);
        mCameraRvcModel.endConfig(false);
        when(mRvcAppServiceCameraInterface.getEngineeringMode())
                .thenReturn(mIEngineeringModeInterface);
    }

    /**
     * @brief Test case to check EndConfig()
     */
    @Test
    public void test_FailureCase_EndConfig() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Field field = mCameraRvcModel
                .getClass().getDeclaredField("mIEngineeringModeInterface");
        field.setAccessible(true);
        field.set(mCameraRvcModel, mIEngineeringModeInterface);
        mCameraRvcModel.endConfig(false);
        when(mRvcAppServiceCameraInterface.getEngineeringMode())
                .thenReturn(mIEngineeringModeInterface);
        verify(mIEngineeringModeInterface, times(1))
                .endConfig(false);
    }

    @Test
    public void test_Endconfig_catch() throws Exception{
        mCameraRvcModel.endConfig(false);
        doThrow(RemoteException.class).when(mIEngineeringModeInterface).endConfig(false);
        mCameraRvcModel.endConfig(false);
    }
    /**
     * @brief Test case to check getCameraConfigList()
     */
    @Test
    public  void  test_getCameraConfigList() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        Field field2 = mCameraRvcModel
                .getClass().getDeclaredField("mCameraConfigListInterface");
        field2.setAccessible(true);
        field2.set(mCameraRvcModel, mCameraConfigListInterface);
        Field field = mCameraRvcModel
                .getClass().getDeclaredField("mIEngineeringModeInterface");
        field.setAccessible(true);
        field.set(mCameraRvcModel, mIEngineeringModeInterface);
        when(mRvcAppServiceCameraInterface.getEngineeringMode()).thenReturn(mIEngineeringModeInterface);
        when(mIEngineeringModeInterface.getCameraConfigList(false)).thenReturn(mCameraConfigListInterface);

        Field fields = mCameraRvcModel
                .getClass().getDeclaredField("mCameraConfigInterface");
        fields.setAccessible(true);
        fields.set(mCameraRvcModel, mCameraConfigInterface);
        Field field1 = mCameraRvcModel
                .getClass().getDeclaredField("mDisplayConfigInterface");
        field1.setAccessible(true);
        field1.set(mCameraRvcModel, mDisplayConfigInterface);
        Field field3 = mCameraRvcModel
                .getClass().getDeclaredField("mDisplayInfoListInterface");
        field3.setAccessible(true);
        field3.set(mCameraRvcModel, mDisplayInfoListInterface);
        when(mCameraConfigInterface.select()).thenReturn(mDisplayInfoListInterface);
        when(mDisplayInfoListInterface.getSize()).thenReturn(0);
        mCameraRvcModel.getCameraConfigList(false);

    }

    /**
     * @brief Test case to check getCameraConfigList()
     */
    @Test
    public  void  test_getCameraConfigList_else() throws RemoteException, NoSuchFieldException, IllegalAccessException {

        Field field2 = mCameraRvcModel
                .getClass().getDeclaredField("mCameraConfigListInterface");
        field2.setAccessible(true);
        field2.set(mCameraRvcModel, mCameraConfigListInterface);
        Field field = mCameraRvcModel
                .getClass().getDeclaredField("mIEngineeringModeInterface");
        field.setAccessible(true);
        field.set(mCameraRvcModel, mIEngineeringModeInterface);
        when(mRvcAppServiceCameraInterface.getEngineeringMode()).thenReturn(mIEngineeringModeInterface);
        when(mIEngineeringModeInterface.getCameraConfigList(false)).thenReturn(mCameraConfigListInterface).thenReturn(null);
        when(mCameraConfigListInterface.getSize()).thenReturn(1);
        Field fields = mCameraRvcModel
                .getClass().getDeclaredField("mCameraConfigInterface");
        fields.setAccessible(true);
        fields.set(mCameraRvcModel, mCameraConfigInterface);
        Field field1 = mCameraRvcModel
                .getClass().getDeclaredField("mDisplayConfigInterface");
        field1.setAccessible(true);
        field1.set(mCameraRvcModel, mDisplayConfigInterface);
        Field field3 = mCameraRvcModel
                .getClass().getDeclaredField("mDisplayInfoListInterface");
        field3.setAccessible(true);
        field3.set(mCameraRvcModel, mDisplayInfoListInterface);
        when(mCameraConfigInterface.select()).thenReturn(mDisplayInfoListInterface);
        when(mDisplayInfoListInterface.getSize()).thenReturn(1);
        mCameraRvcModel.getCameraConfigList(false);

    }

    /**
     * @brief Test case to check getCameraConfigList()
     */
    @Test
    public  void  test_getCameraConfigList_failure() throws RemoteException, NoSuchFieldException, IllegalAccessException {

        Field field2 = mCameraRvcModel
                .getClass().getDeclaredField("mCameraConfigListInterface");
        field2.setAccessible(true);
        field2.set(mCameraRvcModel, null);
        Field field3 = mCameraRvcModel
                .getClass().getDeclaredField("mDisplayInfoListInterface");
        field3.setAccessible(true);
        field3.set(mCameraRvcModel, null);
        mCameraRvcModel.getCameraConfigList(false);

    }

    /**
     * @brief Test case to check getCameraConfigList()
     */
    @Test
    public void test_getCameraConfigList_catch() throws Exception{
        Whitebox.setInternalState(mCameraRvcModel,"mIEngineeringModeInterface",mIEngineeringModeInterface);
        mCameraRvcModel.getCameraConfigList(true);
        doThrow(RemoteException.class).when(mIEngineeringModeInterface).getCameraConfigList(true);
        mCameraRvcModel.getCameraConfigList(true);
    }

    /**
     * @brief Test case to check deInitialize()
     */
    @Test
    public void test_deInitialize() throws Exception {
        Field field = mCameraRvcModel
                .getClass().getDeclaredField("mRvcAppServiceBaseAidl");
        field.setAccessible(true);
        field.set(mCameraRvcModel, mRvcAppServiceBaseAidl);
        Field field1 = mCameraRvcModel
                .getClass().getDeclaredField("mNormalRvcServiceInterface");
        field1.setAccessible(true);
        field1.set(mCameraRvcModel, mNormalRvcServiceInterface);
        mCameraRvcModel.deInitialize();
        verify(mRvcAppServiceBaseAidl, atMost(1))
                .unregisterAsyncConnection(mRvcListener);
        verify(mNormalRvcServiceInterface,times(1)).unbindRvcAppService();
    }

    /**
     * @brief Test case to check deInitialize()
     */
    @Test
    public void test_deInitialize_catch() throws Exception{
        Whitebox.setInternalState(mCameraRvcModel,"mRvcAppServiceBaseAidl",mRvcAppServiceBaseAidl);
        mCameraRvcModel.deInitialize();
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).unregisterAsyncConnection(any(IRvcAppServiceListener.class));
        mCameraRvcModel.deInitialize();
    }
    /**
     * @brief Test case to check setCameraModeInfo()
     */
    @Test
    public void test_setCameraModeInfo() throws Exception {
        int[] propertyIds = new int[]{EngModeHmiConstants.EngModeMainList.CAMERAMODE_BRIGHTNESS,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_HUE,EngModeHmiConstants.EngModeMainList.CAMERAMODE_CONTRAST,EngModeHmiConstants.EngModeMainList.CAMERAMODE_SCALE,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_ASPECT,EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_X,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_Y,EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_TOP,EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_BOTTOM,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_LEFT,EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_RIGHT,EngModeHmiConstants.EngModeMainList.CAMERAMODE_CAMERA_RESOLUTION,

        };
        for (int i : propertyIds
        ) {
            mCameraRvcModel.setCameraModeInfo(i,1);
        }
    }

    /**
     * @brief Test case to check setCameraModeInfo()
     */
    @Test
    public void test_setCameraModeInfo_else() throws Exception {
        Field mSharedPreferences = mCameraRvcModel.getClass().getDeclaredField("mDisplayControlInterface");
        mSharedPreferences.setAccessible(true);
        mSharedPreferences.set(mCameraRvcModel, null);
        mCameraRvcModel.setCameraModeInfo(1,1);

    }

    /**
     * @brief Test case to check getCameraModeInfo()
     */
    @Test
    public void test_getCameraModeInfo() throws RemoteException {
        try {
            Field displayControlInterface = mCameraRvcModel.getClass().getDeclaredField("mDisplayControlInterface");
            displayControlInterface.setAccessible(true);
            displayControlInterface.set(mCameraRvcModel, mDisplayControlInterface);
            Field cameraConfigInterface = mCameraRvcModel.getClass().getDeclaredField("mCameraConfigInterface");
            cameraConfigInterface.setAccessible(true);
            cameraConfigInterface.set(mCameraRvcModel, mCameraConfigInterface);
            Field displayConfigInterface = mCameraRvcModel.getClass().getDeclaredField("mDisplayConfigInterface");
            displayConfigInterface.setAccessible(true);
            displayConfigInterface.set(mCameraRvcModel, mDisplayConfigInterface);
            Field contex = mCameraRvcModel.getClass().getDeclaredField("mContext");
            contex.setAccessible(true);
            contex.set(mCameraRvcModel, mContext);
            Field utl = mCameraRvcModel.getClass().getDeclaredField("mUtil");
            utl.setAccessible(true);
            utl.set(mCameraRvcModel, Mockito.mock(Util.class));
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mContext.getResources()).thenReturn(Mockito.mock(Resources.class));
        when(mDisplayControlInterface.getBrightness()).thenReturn(20);
        int[] propertyIds = new int[]{EngModeHmiConstants.EngModeMainList.CAMERAMODE_BRIGHTNESS,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_HUE,EngModeHmiConstants.EngModeMainList.CAMERAMODE_SATURATION,EngModeHmiConstants.EngModeMainList.CAMERAMODE_CONTRAST,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_SCALE,EngModeHmiConstants.EngModeMainList.CAMERAMODE_ASPECT,EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_X,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_Y,EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_TOP,EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_BOTTOM,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_LEFT,EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_RIGHT,EngModeHmiConstants.EngModeMainList.CAMERAMODE_CAMERA_RESOLUTION,
                EngModeHmiConstants.EngModeMainList.CAMERAMODE_DISPLAY_RESOLUTION, 0
        };
        for (int i : propertyIds
        ) {
            mCameraRvcModel.getCameraModeInfo(i);
        }
    }

    /**
     * @brief Test case to check getCameraModeInfo()
     */
    @Test
    public void test_getCameraModeInfo_else() throws Exception {
            Field displayControlInterface = mCameraRvcModel.getClass().getDeclaredField("mDisplayControlInterface");
            displayControlInterface.setAccessible(true);
            displayControlInterface.set(mCameraRvcModel, null);
            mCameraRvcModel.getCameraModeInfo(1);

        }

    /**
     * @brief Test case to check setEngModeStatus()
     */
    @Test
    public void test_setEngModeStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Whitebox.setInternalState(mCameraRvcModel, "mNormalRvcServiceInterface", mNormalRvcServiceInterface);
        Whitebox.setInternalState(mCameraRvcModel, "mRvcAppServiceCameraInterface", mRvcAppServiceCameraInterface);
        when(mNormalRvcServiceInterface.getCameraInterface()).thenReturn(mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).getEngineeringMode();
        when(mRvcAppServiceCameraInterface.enableEngineeringMode()).thenReturn(true);
        mCameraRvcModel.setEngModeStatus(mContext, true);
        mCameraRvcModel.setEngModeStatus(mContext, false);
        Whitebox.setInternalState(mCameraRvcModel, "mNormalRvcServiceInterface", (Object[]) null);
        mCameraRvcModel.setEngModeStatus(mContext, false);
        verify(mRvcAppServiceCameraInterface,times(1)).enableEngineeringMode();
    }

    /**
     * @brief Test case to check exportCameraConfiguration()
     */
    @Test
    public void test_exportCameraConfiguration() throws Exception {
        Whitebox.setInternalState(mCameraRvcModel, "mIEngineeringModeInterface", mIEngineeringModeInterface);
        doThrow(RemoteException.class).when(mIEngineeringModeInterface).exportConfig();
        mCameraRvcModel.exportCameraConfiguration(mContext);
        verify(mIEngineeringModeInterface, times(1)).exportConfig();
    }


    /**
     * @brief Test case to check exportCameraConfiguration()
     */
    @Test
    public void test_exportCameraConfigurationillegalStateException() throws Exception {
        Whitebox.setInternalState(mCameraRvcModel, "mIEngineeringModeInterface", mIEngineeringModeInterface);
        doThrow(IllegalStateException.class).when(mIEngineeringModeInterface).exportConfig();
        mCameraRvcModel.exportCameraConfiguration(mContext);
        verify(mIEngineeringModeInterface, times(1)).exportConfig();
    }

    /**
     * @brief Test case to check exportCameraConfiguration()
     */
    @Test
    public void test_exportCameraConfigurationNull() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        Whitebox.setInternalState(mCameraRvcModel, "mIEngineeringModeInterface", (Object[]) null);
        mCameraRvcModel.exportCameraConfiguration(mContext);
    }

    /**
     * @brief Test case to check getEngModeStatus()
     */
    @Test
    public void test_getEngModeStatus() throws Exception {
        when(mNormalRvcServiceInterface.getCameraInterface())
                .thenReturn(mRvcAppServiceCameraInterface);
        doThrow(RemoteException.class).when(mRvcAppServiceCameraInterface).isEngineeringMode();
        mCameraRvcModel.getEngModeStatus();
        verify(mRvcAppServiceCameraInterface, times(1)).isEngineeringMode();
    }

    /**
     * @brief Test case to check setSaturation()
     */
    @Test
    public void test_setSaturation() throws Exception {
        when(mContext.getResources()).thenReturn(mResources);
        mCameraRvcModel.setSaturation(1,1.0f);
        Whitebox.setInternalState(mCameraRvcModel, "mDisplayControlInterface",(Object[]) null);
        mCameraRvcModel.setSaturation(1,1.0f);
    }

    /**
     * @brief Test case to check setSaturation()
     */
    @Test
    public void test_setSaturationException() throws Exception {
        doThrow(RemoteException.class).when(mDisplayControlInterface).setSaturation(Math.round(1.0f));
        mCameraRvcModel.setSaturation(1,1.0f);
    }

    /**
     * @brief Test case to check onServiceReady()
     */
    @Test
    public void test_onServiceReady() throws Exception {
        Whitebox.invokeMethod(mRvcListenerObject, "onServiceReady");
    }

    /**
     * @brief Test case to check onCameraStatusSet()
     */
    @Test
    public void test_onCameraStatusSet() throws Exception {
        Whitebox.invokeMethod(mRvcListenerObject, "onCameraStatusSet",1);
    }


}