/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice;

import static android.app.Service.START_STICKY;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.externalinputkeyservice.IExternalInputKeyServiceImpl",
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"
})
@PrepareForTest({
    IExternalInputKeyService.Stub.class,
    IExternalInputKeyServiceImpl.class,
    ExternalInputKeyServiceLog.class,
    MLog.class,
    ExtSrvManager.class,
    VehiclePowerServiceManager.class
})
public class ExternalInputKeyServiceTest {
    @Mock private Intent mIntentMock;

    @Mock private Bundle mBundleMock;

    @Mock private IBinder mIBinderMock;

    @Mock private Context mContextMock;

    @Mock private ExtSrvManager mExtSrvManagerMock;

    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    private BroadcastReceiver mExternalInputKeyBroadcastReceiver;
    private IVehiclePowerServiceListener mVehiclePowerServiceListener;
    private IExternalInputKeyServiceImpl mServiceImpl;
    private ExternalInputKeyService mService;
    private ExternalInputKeyService mServiceSpy;

    @Before
    public void setUp() throws Exception {
        MemberModifier.suppress(
                MemberMatcher.everythingDeclaredIn(IExternalInputKeyService.Stub.class));
        MemberModifier.suppress(
                MemberMatcher.everythingDeclaredIn(IExternalInputKeyServiceImpl.class));
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        Whitebox.setInternalState(MLog.class, "EXTERNALINPUTKEY_SERVICE_FUNCTION_ID", 1);
        PowerMockito.mockStatic(IExternalInputKeyServiceImpl.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(ExtSrvManager.class, "getInstance").thenReturn(mExtSrvManagerMock);
        when(VehiclePowerServiceManager.class, "getInstance")
                .thenReturn(mVehiclePowerServiceManagerMock);

        mServiceImpl = PowerMockito.mock(IExternalInputKeyServiceImpl.class);

        mService = new ExternalInputKeyService(mServiceImpl);

        mExternalInputKeyBroadcastReceiver = mService.new ExternalInputKeyBroadcastReceiver();
        mVehiclePowerServiceListener = new ExternalInputKeyService.VehiclePowerServiceListener();

        mServiceSpy = spy(mService);
    }

    @Test
    public void createDefaultInstance() {
        new ExternalInputKeyService();
    }

    /** Expected result: There are no exceptions. */
    @Test
    public void serviceOnCreate() {
        mService.onCreate();
        verify(mServiceImpl).initNativeResource();
    }

    /** Expected result: There are no exceptions. */
    @Test
    public void serviceOnDestroy() {
        mService.onDestroy();
        verify(mServiceImpl).terminateNativeResource();
    }

    /** Expected result: There are no exceptions. */
    @Test
    public void serviceOnBind() {
        assertNull(mService.onBind(new Intent()));
    }

    /** Expected result: There are no exceptions. */
    @Test
    public void serviceOnStartCommand() {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(Const.ESM_SERVICE)).thenReturn(mIBinderMock);

        assertEquals(START_STICKY, mService.onStartCommand(mIntentMock, 0, 0));

        verify(mExtSrvManagerMock).addService(Const.EXTERNAL_INPUT_KEY_SERVICE, mServiceImpl);
    }

    @Test
    public void serviceOnStartCommandIntentIsNull() {
        assertEquals(START_STICKY, mService.onStartCommand(null, 0, 0));
    }

    @Test
    public void serviceOnStartCommandIntentExtrasIsNull() {
        when(mIntentMock.getExtras()).thenReturn(null);

        assertEquals(START_STICKY, mService.onStartCommand(mIntentMock, 0, 0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void serviceOnStartCommandWithException() {
        doThrow(new IllegalArgumentException("Test exception"))
                .when(mExtSrvManagerMock)
                .addService(any(String.class), any(IBinder.class));

        mService.onStartCommand(mIntentMock, 0, 0);

        verify(mExtSrvManagerMock).addService(Const.EXTERNAL_INPUT_KEY_SERVICE, mServiceImpl);
        verifyNoMoreInteractions(mExtSrvManagerMock);
        verifyNoMoreInteractions(mVehiclePowerServiceManagerMock);
    }

    @Test
    public void serviceOnReceive() {
        mExternalInputKeyBroadcastReceiver.onReceive(mContextMock, mIntentMock);

        verify(mExtSrvManagerMock).addService(Const.EXTERNAL_INPUT_KEY_SERVICE, mServiceImpl);
    }

    @Test
    public void serviceOnAppStart() throws RemoteException {
        mVehiclePowerServiceListener.onAppStart();

        verify(mVehiclePowerServiceManagerMock)
                .startComplete(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void serviceOnAppStartWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .startComplete(anyString());

        mVehiclePowerServiceListener.onAppStart();

        verify(mVehiclePowerServiceManagerMock)
                .startComplete(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void serviceOnAppRestart() throws RemoteException {
        mVehiclePowerServiceListener.onAppRestart();

        verify(mVehiclePowerServiceManagerMock)
                .restartCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void serviceOnAppRestartWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .restartCompleteEfw(anyString());

        mVehiclePowerServiceListener.onAppRestart();

        verify(mVehiclePowerServiceManagerMock)
                .restartCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void serviceOnAppStop() throws RemoteException {
        mVehiclePowerServiceListener.onAppStop();

        verify(mVehiclePowerServiceManagerMock)
                .stopCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void serviceOnAppStopWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .stopCompleteEfw(anyString());

        mVehiclePowerServiceListener.onAppStop();

        verify(mVehiclePowerServiceManagerMock)
                .stopCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void serviceOnAppResume() throws RemoteException {
        mVehiclePowerServiceListener.onAppResume();

        verify(mVehiclePowerServiceManagerMock)
                .resumeCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void serviceOnAppResumeWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .resumeCompleteEfw(anyString());

        mVehiclePowerServiceListener.onAppResume();

        verify(mVehiclePowerServiceManagerMock)
                .resumeCompleteEfw(ExternalInputKeyService.class.getCanonicalName());
    }

    @Test
    public void getAndroidEventNotificationListener() {
        assertNotNull(ExternalInputKeyService.getAndroidEventNotificationListener());
    }

    @Test
    public void registerServiceWithException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .subscribeFWService(any(IVehiclePowerServiceListener.class), anyString());

        mService.onStartCommand(mIntentMock, 0, 0);

        verify(mVehiclePowerServiceManagerMock)
                .subscribeFWService(any(IVehiclePowerServiceListener.class), anyString());
    }

    @Test
    public void serviceOnStartCommandServiceConnected() {
        Answer<Boolean> answer =
                invocation -> {
                    ServiceConnection connection = (ServiceConnection) invocation.getArgument(1);
                    connection.onServiceConnected(null, null);
                    connection.onServiceDisconnected(null);
                    return true;
                };
        when(mServiceSpy.bindService(any(Intent.class), any(ServiceConnection.class), anyInt()))
                .thenAnswer(answer);

        mServiceSpy.onStartCommand(null, 0, 0);

        verify(mServiceSpy).bindService(any(Intent.class), any(ServiceConnection.class), anyInt());
        verifyNoMoreInteractions(mBundleMock);
    }
}
