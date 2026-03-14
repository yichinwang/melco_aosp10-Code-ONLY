package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.LinkCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.LinkCommand;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.lang.reflect.Field;
import java.lang.reflect.Method;


@RunWith(PowerMockRunner.class)
@PrepareForTest({DeviceMirrorInterfaceManager.class, EngModePropertyPool.class, DeviceMirrorManager.class, LogUtility.class, ComponentName.class})
public class DeviceMirrorInterfaceManagerTest {

    /**
     * variable to store object of DeviceMirrorInterfaceManagerTest
     */
    @InjectMocks
    DeviceMirrorInterfaceManager mDeviceMirrorInterfaceManager;

    /**
     * Instance of DeviceManagerService.
     */
    @Mock
    DeviceMirrorManager mDeviceMirrorManager;

    /**
     * instance of ServiceConnection
     */
    @Mock
    ServiceConnection mDeviceMirrorServiceConnection;

    /**
     * Instance of EngModePropertyPool.
     */
    @Mock
    EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;
    /**
     * instance of ComponentName
     */
    @Mock
    ComponentName mComponentName;
    /**
     * Instance of EngModePropertyPool.
     */
    @Mock
    DeviceMirrorListener listener;
    /**
     * Instance to store mock object of EngModeDataStub.
     */
    @Mock
    EngModeDataSource mEngModeDataStub;
    /**
     * Instance to store mock object of DeviceMirrorDevice.
     */
    @Mock
    DeviceMirrorDevice mConnectedDevices;
    /**
     * Instance to store mock object of LinkCommand.
     */
    @Mock
    LinkCommand mLinkCommand;
    /**
     * instance of IBinder
     */
    @Mock
    IBinder mIBinder;
    /**
     * instance of Intent
     */
    @Mock
    Intent mIntent;
    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;
    /**
     * Instance of LinkCallback.
     */
    @Mock
    DeviceMirrorDevice mDeviceMirrorDevice;
    /**
     * Instance of DeviceMirrorListener.
     */

    DeviceMirrorListener mDeviceMirrorListener;
    /**
     * Instance of DeviceMirrorListener.
     */
    Object mDeviceMirrorListenerObject;
    /**
     * Instance of EngModeProperty.
     */

    @Mock
    private EngModeProperty mChangedEngModeId;
    /**
     * Instance of LinkCallback.
     */
    @Mock
    private LinkCallback mLinkCallback;

    /**
     * Method to setPrivateMethod
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mDeviceMirrorInterfaceManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }


    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mDeviceMirrorInterfaceManager = DeviceMirrorInterfaceManager.getInstance();
        mDeviceMirrorListenerObject = setField("mDeviceMirrorListener");
    }

    /**
     * @brief Private Method used to initialize
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mDeviceMirrorInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mDeviceMirrorInterfaceManager);
    }

    /**
     * @brief Test case to check getInstance() method
     */
    @Test
    public void test_getInstance() {
        mDeviceMirrorInterfaceManager = DeviceMirrorInterfaceManager.getInstance();
    }

    /**
     * Method to get bind service
     */
    @Test
    public void test_bindService() throws Exception {
        Intent in = mock(Intent.class);
        whenNew(Intent.class).withNoArguments().thenReturn(in);
        Field privateField = mDeviceMirrorInterfaceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        privateField.setAccessible(true);
        privateField.set(mDeviceMirrorInterfaceManager, null);
        mDeviceMirrorInterfaceManager.bindService(mContext);
    }

    /**
     * Method to test getProjectionModeStatus
     */
    @Test
    public void test_getProjectionModeStatus() {
        Whitebox.setInternalState(mDeviceMirrorInterfaceManager, "mDeviceMirrorManager",
                mDeviceMirrorManager);
        when(mDeviceMirrorManager.getConnectedDevice()).thenReturn(mConnectedDevices);
        mDeviceMirrorInterfaceManager.getProjectionModeStatus();
    }

    /**
     * Method to test getProjectionModeStatus
     */
    @Test
    public void test_getProjectionModeStatus_null() throws NoSuchFieldException, IllegalAccessException {
        Whitebox.setInternalState(mDeviceMirrorInterfaceManager, "mDeviceMirrorManager",
                mDeviceMirrorManager);
        when(mDeviceMirrorManager.getConnectedDevice()).thenReturn(null);
        mDeviceMirrorInterfaceManager.getProjectionModeStatus();
    }

    /**
     * Method to connect to Service.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        mDeviceMirrorInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Test case to check onServiceDisconnected()
     */
    @Test
    public void test_onServiceDisconnected() {
        mDeviceMirrorInterfaceManager.onServiceDisconnected(mComponentName);
    }

    /**
     * Method to test unbindService.
     */
    @Test
    public void test_unbindService() {
        Context context = Mockito.spy(Context.class);
        Whitebox.setInternalState(mDeviceMirrorInterfaceManager, "mDeviceMirrorManager",
                mDeviceMirrorManager);
        Whitebox.setInternalState(mDeviceMirrorInterfaceManager, "mDeviceMirrorListener",
                mDeviceMirrorListener);

        mDeviceMirrorInterfaceManager.unbindService(context);
        verify(mDeviceMirrorManager, times(1)).unregisterListener(mDeviceMirrorListener);
    }

    /**
     * Method to test addMainDetailNotifyListener.
     */
    @Test
    public void test_addMainDetailNotifyListener() throws Exception {
        EngModeDetailModel engModeDetailModel = mock(EngModeDetailModel.class);
        mDeviceMirrorInterfaceManager.addMainDetailNotifyListener(engModeDetailModel);

    }

    /**
     * Method to test addMainModelNotifyListener.
     */
    @Test
    public void test_addMainModelNotifyListener() throws Exception {
        EngModeMainModel engModeMainModel = mock(EngModeMainModel.class);
        mDeviceMirrorInterfaceManager.addMainModelNotifyListener(engModeMainModel);

    }

    /**
     * Method to test getProjectionModeSwversion.
     */
    @Test
    public void test_getProjectionModeSwversion() throws Exception {
        Field privateField = mDeviceMirrorInterfaceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        privateField.setAccessible(true);
        privateField.set(mDeviceMirrorInterfaceManager, mDeviceMirrorManager);
        when(mDeviceMirrorManager.getSoftwareVersion()).thenReturn("null");
        mDeviceMirrorInterfaceManager.getProjectionModeSwversion();
    }

    /**
     * Method to test getProjectionModeSwversion.
     */
    @Test
    public void test_getProjectionModeSwversion_null() throws NoSuchFieldException, IllegalAccessException {
        Field privateField = mDeviceMirrorInterfaceManager.getClass().getDeclaredField("mDeviceMirrorManager");
        privateField.setAccessible(true);
        privateField.set(mDeviceMirrorInterfaceManager, mDeviceMirrorManager);
        when(mDeviceMirrorManager.getSoftwareVersion()).thenReturn(null);
        mDeviceMirrorInterfaceManager.getProjectionModeSwversion();
    }

    /**
     * Method to test onStatusChanged.
     */
    @Test
    public void test_onStatusChanged() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "onStatusChanged", mDeviceMirrorDevice, 1, 1);
    }

    /**
     * Method to test onStatusChanged.
     */
    @Test
    public void test_onStatusChanged_else() throws Exception {
        mDeviceMirrorDevice = null;
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "onStatusChanged", mDeviceMirrorDevice, 1, 1);
    }

    /**
     * Method to test onVideoFocusStatusChanged.
     */
    @Test
    public void test_onVideoFocusStatusChanged() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject,"onVideoFocusStatusChanged",1);
    }

    /**
     * Method to test startingSwitchMode.
     */
    @Test
    public void test_startingSwitchMode() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "startingSwitchMode", mDeviceMirrorDevice, 1);
    }

    /**
     * Method to test roleSwitchFinished.
     */
    @Test
    public void test_roleSwitchFinished() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "roleSwitchFinished", mDeviceMirrorDevice, true);
    }

    /**
     * Method to test startingResetUsbBus.
     */
    @Test
    public void test_startingResetUsbBus() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "startingResetUsbBus", mDeviceMirrorDevice);
    }

    /**
     * Method to test resetUsbFinished.
     */
    @Test
    public void test_resetUsbFinished() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "resetUsbFinished", mDeviceMirrorDevice);
    }

    /**
     * Method to test onDeviceNameUpdated.
     */
    @Test
    public void test_onDeviceNameUpdated() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "onDeviceNameUpdated", mDeviceMirrorDevice);
    }

    /**
     * Method to test notifyCarLifeProgressChange.
     */
    @Test
    public void test_notifyCarLifeProgressChange() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject, "notifyCarLifeProgressChange", 1);
    }

    /**
     * Method to test notifyCarLifeProgressChange.
     */
    @Test
    public void test_updateData() throws Exception {
        Whitebox.invokeMethod(mDeviceMirrorListenerObject,"updateData",1,"null");
    }

}