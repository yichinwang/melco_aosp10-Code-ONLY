/**
 * @file        AppRestoreManagerTest.java
 * Class used to test app restore event.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SharedMemory;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import com.fca.uconnectservice.IRestoreStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to test app restore event.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class,
        ExtSrvManager.class, VehicleConfigManager.class})
public class AppRestoreManagerTest {

    /**
     * Variable to store the instance of IRestoreStatus.
     */
    @Mock
    private IRestoreStatus mRestoreStatus;

    /**
     * Variable to store the instance of RestoreStatusListener.
     */
    @Mock
    private RestoreStatusListener mRestoreStatusListener;

    /**
     * Variable to store the instance of AppRestoreManager.
     */
    private AppRestoreManager mAppRestoreManager;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.suppress(methodsDeclaredIn(AlexaAdapterLog.class));
        AlexaAdapterLog logUtility = PowerMockito.mock(AlexaAdapterLog.class);
        mAppRestoreManager = AppRestoreManager.getInstance();
        Whitebox.setInternalState(mAppRestoreManager, "mLogUtility",
                logUtility);
        MockitoAnnotations.openMocks(this);
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus",
                mRestoreStatus);
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatusListener",
                mRestoreStatusListener);
    }

    /**
     * Method to test init.
     */
    @Test
    public void test_init() throws RemoteException {
        AppRestoreManager.IRestoreCallback iRestoreCallback = mock(AppRestoreManager.IRestoreCallback.class);
        Context context = mock(Context.class);
        mAppRestoreManager.init(context, iRestoreCallback);
        verify(mRestoreStatus).registerCallback(mRestoreStatusListener);
    }

    /**
     * Method to test init null restore status.
     */
    @Test
    public void test_init_nullRestoreStatus() {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", (Object) null);
        AppRestoreManager.IRestoreCallback iRestoreCallback = mock(AppRestoreManager.IRestoreCallback.class);
        Context context = mock(Context.class);
        mAppRestoreManager.init(context, iRestoreCallback);
        verify(context).bindService(any(), any(), anyInt());
    }

    /**
     * Method to test init null restore status.
     */
    @Test
    public void test_init_nullRestoreStatus_bindServiceException() {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", (Object) null);
        AppRestoreManager.IRestoreCallback iRestoreCallback = mock(AppRestoreManager.IRestoreCallback.class);
        Context context = mock(Context.class);
        doThrow(SecurityException.class).when(context).bindService(any(), any(), anyInt());
        mAppRestoreManager.init(context, iRestoreCallback);
        verify(context).bindService(any(), any(), anyInt());
    }

    /**
     * Method to test get instance.
     */
    @Test
    public void test_getInstance() {
        AppRestoreManager result = AppRestoreManager.getInstance();
        assertEquals(mAppRestoreManager, result);
    }

    /**
     * Method to test register restore callback.
     */
    @Test
    public void test_registerRestoreCallback() throws Exception {
        Whitebox.invokeMethod(mAppRestoreManager,"registerRestoreCallback");
        verify(mRestoreStatus).registerCallback(mRestoreStatusListener);
    }

    /**
     * Method to test register restore callback.
     */
    @Test
    public void test_registerRestoreCallback_throwsException() throws Exception {
        doThrow(RemoteException.class).when(mRestoreStatus)
                .registerCallback(mRestoreStatusListener);
        Whitebox.invokeMethod(mAppRestoreManager,"registerRestoreCallback");
        verify(mRestoreStatus).registerCallback(mRestoreStatusListener);
    }

    /**
     * Method to test register restore callback.
     */
    @Test
    public void test_registerRestoreCallback_restoreStatusNull() throws Exception {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", (Object) null);
        Whitebox.invokeMethod(mAppRestoreManager,"registerRestoreCallback");
        verify(mRestoreStatus, never()).registerCallback(mRestoreStatusListener);
    }

    /**
     * Method to test registerRestoreCallback_restoreStatusListenerNull.
     */
    @Test
    public void test_registerRestoreCallback_restoreStatusListenerNull() throws Exception {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", mRestoreStatus);
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatusListener", (Object) null);
        Whitebox.invokeMethod(mAppRestoreManager,"registerRestoreCallback");
        verify(mRestoreStatus, never()).registerCallback(mRestoreStatusListener);
    }

    /**
     * Method to test un register restore callback.
     */
    @Test
    public void test_unRegisterRestoreCallback() throws Exception {
        Whitebox.invokeMethod(mAppRestoreManager,"unRegisterRestoreCallback");
        verify(mRestoreStatus).unregisterCallback(mRestoreStatusListener);
    }

    /**
     * Method to test un register restore callback.
     */
    @Test
    public void test_unRegisterRestoreCallback_remoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mRestoreStatus)
                .unregisterCallback(mRestoreStatusListener);
        mAppRestoreManager.unRegisterRestoreCallback();
        verify(mRestoreStatus).unregisterCallback(mRestoreStatusListener);
    }

    /**
     * Method to test un register restore callback.
     */
    @Test
    public void test_unRegisterRestoreCallback_restoreStatusNull() throws RemoteException {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", (Object) null);
        mAppRestoreManager.unRegisterRestoreCallback();
        verify(mRestoreStatus, never()).unregisterCallback(mRestoreStatusListener);
    }

    /**
     * Method to test unRegisterRestoreCallback_restoreStatusListenerNull.
     */
    @Test
    public void test_unRegisterRestoreCallback_restoreStatusListenerNull() throws RemoteException {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", mRestoreStatus);
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatusListener", (Object) null);
        mAppRestoreManager.unRegisterRestoreCallback();
        verify(mRestoreStatus, never()).unregisterCallback(mRestoreStatusListener);
    }

    /**
     * Method to test restore service connection.
     */
    @Test
    public void test_restoreService_onServiceConnected() throws RemoteException {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", (Object) null);
        ServiceConnection connection = Whitebox.getInternalState(mAppRestoreManager,
                "mRestoreConnection");
        IBinder mock = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(IRestoreStatus.Stub.asInterface(mock)).thenReturn(mRestoreStatus);
        connection.onServiceConnected(componentName, mock);
        mRestoreStatus = Whitebox.getInternalState(mAppRestoreManager, "mRestoreStatus");
        assertNotNull(mRestoreStatus);
        verify(mRestoreStatus).registerCallback(mRestoreStatusListener);
    }

    /**
     * Method to test restore service disconnection.
     */
    @Test
    public void test_restoreConnection_onServiceDisconnected() throws RemoteException {
        ServiceConnection connection = Whitebox.getInternalState(mAppRestoreManager,
                "mRestoreConnection");
        ComponentName componentName = mock(ComponentName.class);
        connection.onServiceDisconnected(componentName);
        verify(mRestoreStatus).unregisterCallback(mRestoreStatusListener);
        mRestoreStatus = Whitebox.getInternalState(mAppRestoreManager, "mRestoreStatus");
        assertNull(mRestoreStatus);
    }
}