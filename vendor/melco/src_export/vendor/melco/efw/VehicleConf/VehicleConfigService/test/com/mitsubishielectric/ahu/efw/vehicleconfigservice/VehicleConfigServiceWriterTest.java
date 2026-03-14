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
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.vehicleconfigservice.IVehicleConfigServiceWriterImpl"
})
@PrepareForTest({
    VehiclePowerServiceManager.class,
    VehicleConfigServiceWriter.class,
    ExtSrvManager.class
})
public class VehicleConfigServiceWriterTest {
    @Mock private IBinder mIBinderMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private Bundle mBundleMock;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private IVehicleConfigServiceWriterImpl mIVehicleConfigServiceWriterImplMock;
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    private VehicleConfigServiceWriter mVehicleConfigServiceWriter;
    private VehicleConfigServiceWriter.ServiceConnection mServiceConnection;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mockStatic(ExtSrvManager.class);
        mockStatic(VehiclePowerServiceManager.class);

        suppress(method(Service.class, "onStartCommand", Intent.class, int.class, int.class));

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class)
                .withArguments(Const.ESM_REBOOT_ACTION_INTENT)
                .thenReturn(mIntentFilterMock);
        whenNew(IVehicleConfigServiceWriterImpl.class)
                .withAnyArguments()
                .thenReturn(mIVehicleConfigServiceWriterImplMock);

        Whitebox.setInternalState(
                MLog.class, "VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID", 0); // Dummy value

        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(ExtSrvManager.class, "getInstance").thenReturn(mExtSrvManagerMock);
        when(VehiclePowerServiceManager.class, "getInstance")
                .thenReturn(mVehiclePowerServiceManagerMock);

        mVehicleConfigServiceWriter = spy(new VehicleConfigServiceWriter());
        mServiceConnection =
                new VehicleConfigServiceWriter.ServiceConnection(mVehicleConfigServiceWriter);
    }

    @Test
    public void onCreate() {
        mVehicleConfigServiceWriter.onCreate();

        verify(mVehicleConfigServiceWriter)
                .registerReceiver(
                        any(VehicleConfigServiceWriter.BroadcastReceiver.class),
                        eq(mIntentFilterMock),
                        eq(ACCESS_MELCO_SERVICES),
                        eq(null));
        verify(mIVehicleConfigServiceWriterImplMock).initNativeResource();
    }

    @Test
    public void onDestroy() {
        mVehicleConfigServiceWriter.onDestroy();
        verify(mIVehicleConfigServiceWriterImplMock).terminateNativeResource();
    }

    @Test
    public void onBind() {
        IBinder binder = mVehicleConfigServiceWriter.onBind(mIntentMock);

        assertNull(binder);
        verify(mVehicleConfigServiceWriter).onBind(mIntentMock);
        verifyNoMoreInteractions(mVehicleConfigServiceWriter);
    }

    @Test
    public void onStartCommandWithValidArguments() throws Exception {
        mVehicleConfigServiceWriter.onStartCommand(mIntentMock, 0, 0);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_WRITER_SERVICE, mIVehicleConfigServiceWriterImplMock);
        verify(mVehiclePowerServiceManagerMock)
                .subscribeFWService(
                        any(VehicleConfigServiceWriter.VehiclePowerServiceListener.class),
                        eq(VehicleConfigServiceWriter.class.getCanonicalName()));
    }

    @Test
    public void onStartCommandWithNullIntent() {
        mVehicleConfigServiceWriter.onStartCommand(null, 0, 0);

        verify(mIntentMock).setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        verify(mVehicleConfigServiceWriter)
                .bindService(
                        eq(mIntentMock),
                        any(VehicleConfigServiceWriter.ServiceConnection.class),
                        eq(BIND_AUTO_CREATE));
    }

    @Test
    public void onStartCommandWithNullIntentExtras() {
        when(mIntentMock.getExtras()).thenReturn(null);

        mVehicleConfigServiceWriter.onStartCommand(mIntentMock, 0, 0);

        verify(mIntentMock).setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        verify(mVehicleConfigServiceWriter)
                .bindService(
                        eq(mIntentMock),
                        any(VehicleConfigServiceWriter.ServiceConnection.class),
                        eq(BIND_AUTO_CREATE));
    }

    @Test(expected = IllegalArgumentException.class)
    public void onStartCommandWithException() {
        doThrow(IllegalArgumentException.class)
                .when(mExtSrvManagerMock)
                .addService(any(String.class), any(IBinder.class));

        mVehicleConfigServiceWriter.onStartCommand(mIntentMock, 0, 0);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_WRITER_SERVICE, mIVehicleConfigServiceWriterImplMock);
        verifyNoMoreInteractions(mExtSrvManagerMock);
        verifyNoMoreInteractions(mVehiclePowerServiceManagerMock);
    }

    @Test
    public void onServiceConnected() throws Exception {
        mServiceConnection.onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_WRITER_SERVICE, mIVehicleConfigServiceWriterImplMock);
        verify(mVehiclePowerServiceManagerMock)
                .subscribeFWService(
                        any(VehicleConfigServiceWriter.VehiclePowerServiceListener.class),
                        eq(VehicleConfigServiceWriter.class.getCanonicalName()));
    }

    @Test
    public void onServiceConnectedTwice() throws Exception {
        mServiceConnection.onServiceConnected(mComponentNameMock, mIBinderMock);
        mServiceConnection.onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mExtSrvManagerMock, times(1))
                .addService(
                        Const.VEHICLE_CONFIG_WRITER_SERVICE, mIVehicleConfigServiceWriterImplMock);
        verify(mVehiclePowerServiceManagerMock, times(1))
                .subscribeFWService(
                        any(VehicleConfigServiceWriter.VehiclePowerServiceListener.class),
                        eq(VehicleConfigServiceWriter.class.getCanonicalName()));
    }

    @Test
    public void onServiceDisconnected() {
        mServiceConnection.onServiceDisconnected(mComponentNameMock);
        verifyNoMoreInteractions(mVehicleConfigServiceWriter);
    }

    @Test
    public void onReceive() {
        new VehicleConfigServiceWriter.BroadcastReceiver(mIVehicleConfigServiceWriterImplMock)
                .onReceive(mContextMock, mIntentMock);

        verify(mExtSrvManagerMock)
                .addService(
                        Const.VEHICLE_CONFIG_WRITER_SERVICE, mIVehicleConfigServiceWriterImplMock);
    }

    @Test
    public void onReceiveWithException() {
        doThrow(IllegalArgumentException.class)
                .when(mExtSrvManagerMock)
                .addService(any(String.class), any(IBinder.class));

        new VehicleConfigServiceWriter.BroadcastReceiver(mIVehicleConfigServiceWriterImplMock)
                .onReceive(mContextMock, mIntentMock);
    }

    @Test
    public void onAppStart() throws RemoteException {
        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppStart();
        verify(mVehiclePowerServiceManagerMock)
                .startComplete(VehicleConfigServiceWriter.class.getCanonicalName());
    }

    @Test
    public void onAppStartWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .startComplete(anyString());
        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppStart();
    }

    @Test
    public void onAppRestart() throws RemoteException {
        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppRestart();
        verify(mVehiclePowerServiceManagerMock)
                .restartCompleteEfw(VehicleConfigServiceWriter.class.getCanonicalName());
    }

    @Test
    public void onAppRestartWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .restartCompleteEfw(anyString());

        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppRestart();
    }

    @Test
    public void onAppStop() throws RemoteException {
        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppStop();
        verify(mVehiclePowerServiceManagerMock)
                .stopCompleteEfw(VehicleConfigServiceWriter.class.getCanonicalName());
    }

    @Test
    public void onAppStopWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .stopCompleteEfw(anyString());
        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppStop();
    }

    @Test
    public void onAppResume() throws RemoteException {
        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppResume();
        verify(mVehiclePowerServiceManagerMock)
                .resumeCompleteEfw(VehicleConfigServiceWriter.class.getCanonicalName());
    }

    @Test
    public void onAppResumeWithException() throws Exception {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .resumeCompleteEfw(anyString());
        new VehicleConfigServiceWriter.VehiclePowerServiceListener().onAppResume();
    }

    @Test
    public void testVehicleConfigServiceWriterLogInstantiation() {
        new VehicleConfigServiceWriterLog();
    }

    @Test
    public void testVehicleConfigServiceWriterLogIdInstantiation() {
        new VehicleConfigServiceWriterLog.LogID();
    }
}
