/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import static android.content.Context.BIND_AUTO_CREATE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static junit.framework.TestCase.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    VehiclePowerServiceManager.class,
    VehicleConfigServiceReader.class,
    ExtSrvManager.class
})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.vehicleconfigservice.IVehicleConfigServiceReaderImpl"
})
public class VehicleConfigServiceReaderTest {
    @Mock private Intent mIntentMock;
    @Mock private Bundle mBundleMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private Context mContextMock;
    @Mock private IBinder mIBinderMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private IVehicleConfigServiceReaderImpl mIVehicleConfigServiceReaderImplMock;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    private VehicleConfigServiceReader mVehicleConfigServiceReader;

    private VehicleConfigServiceReader.ServiceConnection mServiceConnection;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mockStatic(ExtSrvManager.class);
        mockStatic(VehiclePowerServiceManager.class);

        suppress(method(Service.class, "onStartCommand", Intent.class, int.class, int.class));

        whenNew(IVehicleConfigServiceReaderImpl.class)
                .withAnyArguments()
                .thenReturn(mIVehicleConfigServiceReaderImplMock);
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class)
                .withArguments(Const.ESM_REBOOT_ACTION_INTENT)
                .thenReturn(mIntentFilterMock);

        Whitebox.setInternalState(
                MLog.class, "VEHICLECONFIGREADER_SERVICE_FUNCTION_ID", 0); // Dummy value

        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(ExtSrvManager.class, "getInstance").thenReturn(mExtSrvManagerMock);
        when(VehiclePowerServiceManager.class, "getInstance")
                .thenReturn(mVehiclePowerServiceManagerMock);

        mVehicleConfigServiceReader = spy(new VehicleConfigServiceReader());
        mServiceConnection =
                new VehicleConfigServiceReader.ServiceConnection(mVehicleConfigServiceReader);
    }

    @Test
    public void onCreate() {
        mVehicleConfigServiceReader.onCreate();

        verify(mVehicleConfigServiceReader)
                .registerReceiver(
                        any(VehicleConfigServiceReader.BroadcastReceiver.class),
                        eq(mIntentFilterMock),
                        eq(ACCESS_MELCO_SERVICES),
                        eq(null));
        verify(mIVehicleConfigServiceReaderImplMock).initNativeResource();
    }

    @Test
    public void onDestroy() {
        mVehicleConfigServiceReader.onDestroy();
        verify(mIVehicleConfigServiceReaderImplMock).terminateNativeResource();
    }

    @Test
    public void onBind() {
        IBinder binder = mVehicleConfigServiceReader.onBind(mIntentMock);

        assertNull(binder);
        verify(mVehicleConfigServiceReader).onBind(mIntentMock);
        verifyNoMoreInteractions(mVehicleConfigServiceReader);
    }

    @Test
    public void onStartCommandWithValidArguments() throws Exception {
        mVehicleConfigServiceReader.onStartCommand(mIntentMock, 0, 0);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_READER_SERVICE, mIVehicleConfigServiceReaderImplMock);
        verify(mVehiclePowerServiceManagerMock)
                .subscribeFWService(
                        any(VehicleConfigServiceReader.VehiclePowerServiceListener.class),
                        eq(VehicleConfigServiceReader.class.getCanonicalName()));
    }

    @Test
    public void onStartCommandWithNullIntent() {
        mVehicleConfigServiceReader.onStartCommand(null, 0, 0);

        verify(mIntentMock).setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        verify(mVehicleConfigServiceReader)
                .bindService(
                        eq(mIntentMock),
                        any(VehicleConfigServiceReader.ServiceConnection.class),
                        eq(BIND_AUTO_CREATE));
    }

    @Test
    public void onStartCommandWithNullIntentExtras() {
        when(mIntentMock.getExtras()).thenReturn(null);

        mVehicleConfigServiceReader.onStartCommand(mIntentMock, 0, 0);

        verify(mIntentMock).setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        verify(mVehicleConfigServiceReader)
                .bindService(
                        eq(mIntentMock),
                        any(VehicleConfigServiceReader.ServiceConnection.class),
                        eq(BIND_AUTO_CREATE));
    }

    @Test(expected = IllegalArgumentException.class)
    public void onStartCommandWithException() {
        doThrow(IllegalArgumentException.class)
                .when(mExtSrvManagerMock)
                .addService(any(String.class), any(IBinder.class));

        mVehicleConfigServiceReader.onStartCommand(mIntentMock, 0, 0);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_READER_SERVICE, mIVehicleConfigServiceReaderImplMock);
        verifyNoMoreInteractions(mExtSrvManagerMock);
        verifyNoMoreInteractions(mVehiclePowerServiceManagerMock);
    }

    @Test
    public void onServiceConnected() throws Exception {
        mServiceConnection.onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_READER_SERVICE, mIVehicleConfigServiceReaderImplMock);
        verify(mVehiclePowerServiceManagerMock)
                .subscribeFWService(
                        any(VehicleConfigServiceReader.VehiclePowerServiceListener.class),
                        eq(VehicleConfigServiceReader.class.getCanonicalName()));
    }

    @Test
    public void onServiceConnectedTwice() throws Exception {
        mServiceConnection.onServiceConnected(mComponentNameMock, mIBinderMock);
        mServiceConnection.onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mExtSrvManagerMock, times(1))
                .addService(
                        Const.VEHICLE_CONFIG_READER_SERVICE, mIVehicleConfigServiceReaderImplMock);
        verify(mVehiclePowerServiceManagerMock, times(1))
                .subscribeFWService(
                        any(VehicleConfigServiceReader.VehiclePowerServiceListener.class),
                        eq(VehicleConfigServiceReader.class.getCanonicalName()));
    }

    @Test
    public void onServiceDisconnected() {
        mServiceConnection.onServiceDisconnected(mComponentNameMock);
        verifyNoMoreInteractions(mVehicleConfigServiceReader);
    }

    @Test
    public void onReceive() {
        new VehicleConfigServiceReader.BroadcastReceiver(mIVehicleConfigServiceReaderImplMock)
                .onReceive(mContextMock, mIntentMock);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_READER_SERVICE, mIVehicleConfigServiceReaderImplMock);
    }

    @Test
    public void onReceiveWithException() {
        doThrow(IllegalArgumentException.class)
                .when(mExtSrvManagerMock)
                .addService(any(String.class), any(IBinder.class));

        new VehicleConfigServiceReader.BroadcastReceiver(mIVehicleConfigServiceReaderImplMock)
                .onReceive(mContextMock, mIntentMock);
    }

    @Test
    public void onAppStart() throws RemoteException {
        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppStart();
        verify(mVehiclePowerServiceManagerMock)
                .startComplete(VehicleConfigServiceReader.class.getCanonicalName());
    }

    @Test
    public void onAppStartWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .startComplete(anyString());
        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppStart();
    }

    @Test
    public void onAppRestart() throws RemoteException {
        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppRestart();
        verify(mVehiclePowerServiceManagerMock)
                .restartCompleteEfw(VehicleConfigServiceReader.class.getCanonicalName());
    }

    @Test
    public void onAppRestartWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .restartCompleteEfw(anyString());

        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppRestart();
    }

    @Test
    public void onAppStop() throws RemoteException {
        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppStop();
        verify(mVehiclePowerServiceManagerMock)
                .stopCompleteEfw(VehicleConfigServiceReader.class.getCanonicalName());
    }

    @Test
    public void onAppStopWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .stopCompleteEfw(anyString());
        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppStop();
    }

    @Test
    public void onAppResume() throws RemoteException {
        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppResume();
        verify(mVehiclePowerServiceManagerMock)
                .resumeCompleteEfw(VehicleConfigServiceReader.class.getCanonicalName());
    }

    @Test
    public void onAppResumeWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .resumeCompleteEfw(anyString());
        new VehicleConfigServiceReader.VehiclePowerServiceListener().onAppResume();
    }

    @Test
    public void testVehicleConfigServiceReaderLogInstantiation() {
        new VehicleConfigServiceReaderLog();
    }

    @Test
    public void testVehicleConfigServiceReaderLogIdInstantiation() {
        new VehicleConfigServiceReaderLog.LogID();
    }
}
