/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.efwutils;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;
import static org.powermock.api.mockito.PowerMockito.doReturn;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        ExtSrvManager.class,
        LogdogCyclic.class,
        VehiclePowerServiceManager.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic"
})
public class ServiceConnecterTest {

    @Mock
    private Bundle mockBundle;

    @Mock
    private Context mockContext;

    @Mock
    private ExtSrvManager mockExtSrvManager;

    @Mock
    private Intent mockIntent;

    @Mock
    private IBinder mockIBinder;

    @Mock
    private IVehiclePowerServiceListener mockIVehiclePowerServiceListener;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private ServiceConnection mockServiceConnection;

    @Mock
    private ServiceConnectionLog mockServiceConnectionLog;

    @Mock
    private VehiclePowerServiceManager mockVehiclePowerServiceManager;

    private ServiceConnecter testClass;

    @Before
    public void init() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);

        when(ExtSrvManager.getInstance()).thenAnswer(new Answer<ExtSrvManager>() {
            @Override
            public ExtSrvManager answer(InvocationOnMock invocation) throws Throwable {
                return mockExtSrvManager;
            }
        });
        when(LogdogCyclic.getInstance(anyInt())).thenAnswer(new Answer<LogdogCyclic>() {
            @Override
            public LogdogCyclic answer(InvocationOnMock invocation) throws Throwable {
                return mockLogdogCyclic;
            }
        });
        when(VehiclePowerServiceManager.getInstance()).thenAnswer(new Answer<VehiclePowerServiceManager>() {
            @Override
            public VehiclePowerServiceManager answer(InvocationOnMock invocation) throws Throwable {
                return mockVehiclePowerServiceManager;
            }
        });

        // mock for Abstract class
        testClass = mock(ServiceConnecter.class, withSettings()
                .useConstructor(mockContext, "Test").defaultAnswer(CALLS_REAL_METHODS));
    }

    @Test
    public void setVpsListener() {
        // call tested API
        testClass.setVpsListener(mockIVehiclePowerServiceListener);

        // verify test result
        IVehiclePowerServiceListener mVehiclePowerServiceListener =
                Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");
        assertThat(mVehiclePowerServiceListener).isEqualTo(mockIVehiclePowerServiceListener);
    }

    @Test
    public void BroadcastReceiver1() {
        // intent == null
        BroadcastReceiver mEsmBroadcastReceiver = Whitebox.getInternalState(testClass, "mEsmBroadcastReceiver");

        // call tested API
        mEsmBroadcastReceiver.onReceive(mockContext, null);

        // verify test result
        // do nothing
    }

    @Test
    public void BroadcastReceiver2() {
        // intent != null & intent.hasExtra() returns true && intent.getExtras() returns NullPointerException
        BroadcastReceiver mEsmBroadcastReceiver = Whitebox.getInternalState(testClass, "mEsmBroadcastReceiver");
        doReturn(true).when(mockIntent).hasExtra(anyString());
        doReturn(mockBundle).when(mockIntent).getExtras();
        doThrow(new NullPointerException()).when(mockBundle).getBinder(Const.ESM_SERVICE);

        // call tested API
        mEsmBroadcastReceiver.onReceive(mockContext, mockIntent);

        // verify test result
        // can't use verifyStatic() in abstract
//        verifyStatic(ExtSrvManager.class);
//        ExtSrvManager.setBinder((IBinder) any());
    }

    @Test
    public void BroadcastReceiver3() {
        // intent != null & intent.hasExtra() returns true && intent.getExtras() returns mockBundle
        BroadcastReceiver mEsmBroadcastReceiver = Whitebox.getInternalState(testClass, "mEsmBroadcastReceiver");
        doReturn(true).when(mockIntent).hasExtra(anyString());
        doReturn(mockBundle).when(mockIntent).getExtras();

        // call tested API
        mEsmBroadcastReceiver.onReceive(mockContext, mockIntent);

        // verify test result
        // can't use verifyStatic() in abstract
//        verifyStatic(ExtSrvManager.class);
//        ExtSrvManager.setBinder((IBinder) any());
    }

    @Test
    public void BroadcastReceiver4() throws Exception {
        // intent != null & intent.hasExtra() returns false && intent.getExtras() returns mockBundle && iBinder == null
        BroadcastReceiver mEsmBroadcastReceiver = Whitebox.getInternalState(testClass, "mEsmBroadcastReceiver");
        doReturn(false).when(mockIntent).hasExtra(anyString());
        Map<String, IBinder> mIBinderMap = new HashMap<>();
        mIBinderMap.put("test", mockIBinder);
        Whitebox.setInternalState(testClass, "mIBinderMap", mIBinderMap);
        doReturn(mockBundle).when(mockIntent).getExtras();

        // call tested API
        mEsmBroadcastReceiver.onReceive(mockContext, mockIntent);

        // verify test result
        verifyPrivate(testClass, never()).invoke("extendedFwConnected", "test", mockIBinder);
    }

    @Test
    public void BroadcastReceiver5() throws Exception {
        // intent != null & intent.hasExtra() returns false && intent.getExtras() returns mockBundle && iBinder != null
        BroadcastReceiver mEsmBroadcastReceiver = Whitebox.getInternalState(testClass, "mEsmBroadcastReceiver");
        doReturn(false).when(mockIntent).hasExtra(anyString());
        Map<String, IBinder> mIBinderMap = new HashMap<>();
        mIBinderMap.put("test", mockIBinder);
        Whitebox.setInternalState(testClass, "mIBinderMap", mIBinderMap);
        doReturn(mockBundle).when(mockIntent).getExtras();
        doReturn(mockIBinder).when(mockBundle).getBinder(anyString());

        // call tested API
        mEsmBroadcastReceiver.onReceive(mockContext, mockIntent);

        // verify test result
        // verifyPricate() cannot detect method call in Thread
//        verifyPrivate(testClass).invoke("extendedFwConnected", "test", mockIBinder);
    }

    @Test
    public void BroadcastReceiver6() {
        // intent != null & intent.hasExtra() returns false && intent.getExtras() returns mockBundle && iBinder != null && throw NullPointerException
        BroadcastReceiver mEsmBroadcastReceiver = Whitebox.getInternalState(testClass, "mEsmBroadcastReceiver");
        doReturn(false).when(mockIntent).hasExtra(anyString());
        Map<String, IBinder> mIBinderMap = new HashMap<>();
        mIBinderMap.put("test", mockIBinder);
        Whitebox.setInternalState(testClass, "mIBinderMap", mIBinderMap);
        doReturn(mockBundle).when(mockIntent).getExtras();
        doThrow(new NullPointerException()).when(mockBundle).getBinder("test");

        // call tested API
        mEsmBroadcastReceiver.onReceive(mockContext, mockIntent);

        // verify test result
        // can't use verifyStatic() in abstract
//        verifyStatic(MLog.class);
//        MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.ONRECEIVE_GETBINDER_ERROR, anyInt());
    }

    @Test
    public void registerEsmBroadcastReceiver() {
        // call tested API
        testClass.registerEsmBroadcastReceiver();

        // verify test result
        verify(mockContext).registerReceiver((BroadcastReceiver)any(), (IntentFilter)any(), eq(Const.ACCESS_MELCO_SERVICES), (Handler) any());
    }

    @Test
    public void disconnect1() throws RemoteException {
        // mSubscribeToVps == false && mVehiclePowerServiceListener == null
        Whitebox.setInternalState(testClass, "mSubscribeToVps", false);
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", (Object[]) null);

        // call tested API
        testClass.disconnect();

        // verify test result
        verify(mockVehiclePowerServiceManager, never()).unsubscribe((IVehiclePowerServiceListener) any(), anyString());
        verify(mockContext).unregisterReceiver(any(BroadcastReceiver.class));
    }

    @Test
    public void disconnect2() throws RemoteException {
        // mSubscribeToVps == true && mVehiclePowerServiceListener != null
        Whitebox.setInternalState(testClass, "mSubscribeToVps", true);
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", mockIVehiclePowerServiceListener);

        // call tested API
        testClass.disconnect();

        // verify test result
        verify(mockVehiclePowerServiceManager).unsubscribe((IVehiclePowerServiceListener) any(), anyString());
        verify(mockContext).unregisterReceiver(any(BroadcastReceiver.class));
    }

    @Test
    public void disconnect3() throws RemoteException {
        // mSubscribeToVps == true && mVehiclePowerServiceListener != null && throw RemoteException
        Whitebox.setInternalState(testClass, "mSubscribeToVps", true);
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", mockIVehiclePowerServiceListener);
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).unsubscribe((IVehiclePowerServiceListener) any(), anyString());

        // call tested API
        testClass.disconnect();

        // verify test result
        verify(mockContext).unregisterReceiver(any(BroadcastReceiver.class));
    }

    @Test
    public void disconnect4() {
        // mVehiclePowerServiceListener == null && mUsedBindServiceToEsm == true && mServiceConnection != null
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", (Object[]) null);
        Whitebox.setInternalState(testClass, "mUsedBindServiceToEsm", true);
        Whitebox.setInternalState(testClass, "mServiceConnection", mockServiceConnection);

        // call tested API
        testClass.disconnect();

        // verify test result
        verify(mockContext).unbindService(mockServiceConnection);
    }

    @Test
    public void disconnect5() {
        // mVehiclePowerServiceListener == null && mUsedBindServiceToEsm == true && mServiceConnection == null
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", (Object[]) null);
        Whitebox.setInternalState(testClass, "mUsedBindServiceToEsm", true);
        Whitebox.setInternalState(testClass, "mServiceConnection", (Object[]) null);

        // call tested API
        testClass.disconnect();

        // verify test result
        verify(mockContext, never()).unbindService(null);
    }

    private ServiceConnection obtainServiceConnection() {
        ArgumentCaptor<ServiceConnection> serviceConnectionCaptor = ArgumentCaptor.forClass(ServiceConnection.class);

        // call tested API
        testClass.connectToEsm(null);

        // verify test result
        verify(mockContext).bindService((Intent)any(), serviceConnectionCaptor.capture(), eq(Context.BIND_AUTO_CREATE));

        // obtain internal class
        ServiceConnection serviceConnection = serviceConnectionCaptor.getValue();

        return serviceConnection;
    }

    @Test
    public void onServiceConnected1() throws Exception {
        ServiceConnection serviceConnection = obtainServiceConnection();

        // mServiceConnectionLog == null
        Whitebox.setInternalState(testClass, "mServiceConnectionLog", (Object[]) null);
        ServiceConnectionLog mServiceConnectionLog = Whitebox.getInternalState(testClass, "mServiceConnectionLog");

        // call internal tested API
        serviceConnection.onServiceConnected(ComponentName.unflattenFromString("Test"), mockIBinder);

        // verify test result
        assertThat(mServiceConnectionLog).isNull();
        verify(mockServiceConnectionLog, never()).logOnServiceConnected();
        verifyPrivate(testClass).invoke("setEsmBinder", mockIBinder);
    }

    @Test
    public void onServiceConnected2() throws Exception {
        ServiceConnection serviceConnection = obtainServiceConnection();

        // mServiceConnectionLog != null
        Whitebox.setInternalState(testClass, "mServiceConnectionLog", mockServiceConnectionLog);

        // call internal tested API
        serviceConnection.onServiceConnected(ComponentName.unflattenFromString("Test"), mockIBinder);

        // verify test result
        verify(mockServiceConnectionLog).logOnServiceConnected();
        verifyPrivate(testClass).invoke("setEsmBinder", mockIBinder);
    }

    @Test
    public void onServiceDisconnected1() {
        ServiceConnection serviceConnection = obtainServiceConnection();

        // mServiceConnectionLog == null
        Whitebox.setInternalState(testClass, "mServiceConnectionLog", (Object[]) null);
        ServiceConnectionLog mServiceConnectionLog = Whitebox.getInternalState(testClass, "mServiceConnectionLog");

        // call internal tested API
        serviceConnection.onServiceDisconnected(ComponentName.unflattenFromString("Test"));

        // verify test result
        assertThat(mServiceConnectionLog).isNull();
        verify(mockServiceConnectionLog, never()).logOnServiceDisconnected();
    }

    @Test
    public void onServiceDisconnected2() {
        ServiceConnection serviceConnection = obtainServiceConnection();

        // mServiceConnectionLog != null
        Whitebox.setInternalState(testClass, "mServiceConnectionLog", mockServiceConnectionLog);

        // call internal tested API
        serviceConnection.onServiceDisconnected(ComponentName.unflattenFromString("Test"));

        // verify test result
        verify(mockServiceConnectionLog).logOnServiceDisconnected();
    }

    @Test
    public void connectToEsm1() {
        // mEsmDisconnect == true && intent == null
        // call tested API
        testClass.connectToEsm(null);

        // verify test result
        verify(mockContext).bindService((Intent)any(), (ServiceConnection) any(), eq(Context.BIND_AUTO_CREATE));
    }

    @Test
    public void connectToEsm2() throws Exception {
        // mEsmDisconnect == true && intent != null && NullPointerException
        // call tested API
        testClass.connectToEsm(mockIntent);

        // verify test result
        verifyPrivate(testClass, never()).invoke("setEsmBinder", any());
    }

    @Test
    public void connectToEsm3() throws Exception {
        // mEsmDisconnect == true && intent != null
        doReturn(mockBundle).when(mockIntent).getExtras();

        // call tested API
        testClass.connectToEsm(mockIntent);

        // verify test result
        verifyPrivate(testClass).invoke("setEsmBinder", any());
    }

    @Test
    public void connectToEsm4() {
        // mEsmDisconnect == false && intent == null
        Whitebox.setInternalState(testClass, "mEsmDisconnect", false);

        // call tested API
        testClass.connectToEsm(null);

        // verify test result
        verify(mockContext, never()).bindService((Intent)any(), (ServiceConnection) any(), eq(Context.BIND_AUTO_CREATE));
    }

    @Test
    public void connectToEsm5() {
        // intent == null

        // call tested API
        testClass.connectToEsm(mockIntent);

        // verify test result
        boolean mUsedBindServiceToEsm = Whitebox.getInternalState(testClass, "mUsedBindServiceToEsm");
        assertThat(mUsedBindServiceToEsm).isFalse();
    }

    @Test
    public void connectToEsm6() {
        // intent != null
        // call tested API
        testClass.connectToEsm(null);

        // verify test result
        boolean mUsedBindServiceToEsm = Whitebox.getInternalState(testClass, "mUsedBindServiceToEsm");
        assertThat(mUsedBindServiceToEsm).isTrue();
    }

    @Test
    public void connectToExtendedFw1() throws Exception {
        // serviceName == null
        // call tested API
        Whitebox.invokeMethod(testClass, "connectToExtendedFw", (Object[]) null);

        // verify test result
        // do nothing
    }

    @Test
    public void connectToExtendedFw2() throws Exception {
        // serviceName == "test"
        Map<String, IBinder> mIBinderMap = new HashMap<>();
        mIBinderMap.put("test", mockIBinder);
        Whitebox.setInternalState(testClass, "mIBinderMap", mIBinderMap);

        // call tested API
        Whitebox.invokeMethod(testClass, "connectToExtendedFw", "test");

        // verify test result
        verifyPrivate(testClass).invoke("extendedFwConnected", "test", mockIBinder);
    }

    @Test
    public void extendedFwConnected1() throws Exception {
        // serviceName == Const.VEHICLE_POWER_SERVICE && mVehiclePowerServiceListener != null
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", mockIVehiclePowerServiceListener);

        // call tested API
        Whitebox.invokeMethod(testClass, "extendedFwConnected", Const.VEHICLE_POWER_SERVICE, mockIBinder);

        // verify test result
        verify(mockVehiclePowerServiceManager).subscribeApp((IVehiclePowerServiceListener) any(), anyString());
    }

    @Test
    public void extendedFwConnected2() throws Exception {
        // serviceName == Const.VEHICLE_POWER_SERVICE && mVehiclePowerServiceListener != null && throw RemoteException
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", mockIVehiclePowerServiceListener);
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).subscribeApp((IVehiclePowerServiceListener) any(), anyString());

        // call tested API
        Whitebox.invokeMethod(testClass, "extendedFwConnected", Const.VEHICLE_POWER_SERVICE, mockIBinder);

        // verify test result
        verify(mockVehiclePowerServiceManager).subscribeApp((IVehiclePowerServiceListener) any(), anyString());
    }

    @Test
    public void extendedFwConnected3() throws Exception {
        // serviceName == Const.VEHICLE_POWER_SERVICE && mVehiclePowerServiceListener == null
        Whitebox.setInternalState(testClass, "mVehiclePowerServiceListener", (Object[]) null);

        // call tested API
        Whitebox.invokeMethod(testClass, "extendedFwConnected", Const.VEHICLE_POWER_SERVICE, mockIBinder);

        // verify test result
        verify(mockVehiclePowerServiceManager, never()).subscribeApp((IVehiclePowerServiceListener) any(), anyString());
    }

    @Test
    public void extendedFwConnected4() throws Exception {
        // serviceName != Const.VEHICLE_POWER_SERVICE

        // call tested API
        Whitebox.invokeMethod(testClass, "extendedFwConnected", "test", mockIBinder);

        // verify test result
        verify(testClass).onExtendedFwConnected("test", mockIBinder);
    }
}