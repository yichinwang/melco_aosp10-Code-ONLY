/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.lib.efwutils;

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
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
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
        LogdogCyclic.class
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
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private ServiceConnectionLog mockServiceConnectionLog;

    private ServiceConnecter testClass;

    @Before
    public void init() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);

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

        // mock for Abstract class
        testClass = mock(ServiceConnecter.class, withSettings()
                .useConstructor(mockContext).defaultAnswer(CALLS_REAL_METHODS));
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
    public void disconnect1() {
        // call tested API
        testClass.disconnect();

        // verify test result
        verify(mockContext).unregisterReceiver(any(BroadcastReceiver.class));
    }

    private ServiceConnection obtainServiceConnection() {
        ArgumentCaptor<ServiceConnection> serviceConnectionCaptor = ArgumentCaptor.forClass(ServiceConnection.class);

        // call tested API
        testClass.connectToEsm();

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
    public void connectToEsm1() throws Exception {
        // mEsmDisconnect == true && intent == null
        // call tested API
        testClass.connectToEsm();

        // verify test result
        verify(mockContext).bindService((Intent)any(), (ServiceConnection) any(), eq(Context.BIND_AUTO_CREATE));
    }

    @Test
    public void connectToEsm2() throws Exception {
        // mEsmDisconnect == true && intent != null && NullPointerException
        // call tested API
        testClass.connectToEsm();

        // verify test result
        verifyPrivate(testClass, never()).invoke("setEsmBinder", any());
    }

    @Test
    public void connectToEsm4() {
        // mEsmDisconnect == false && intent == null
        Whitebox.setInternalState(testClass, "mEsmDisconnect", false);

        // call tested API
        testClass.connectToEsm();

        // verify test result
        verify(mockContext, never()).bindService((Intent)any(), (ServiceConnection) any(), eq(Context.BIND_AUTO_CREATE));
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
    public void connectToExtendedFw3() throws Exception {
        // serviceName !==null  and !mIBinderMap.containsKey(serviceName))
        Map<String, IBinder> mIBinderMap = new HashMap<>();
        mIBinderMap.put("test", mockIBinder);
        Whitebox.setInternalState(testClass, "mIBinderMap", mIBinderMap);

        // call tested API
        Whitebox.invokeMethod(testClass, "connectToExtendedFw", "test2");

    }


    @Test
    public void extendedFwConnected1() throws Exception {
        // serviceName != Const.VEHICLE_POWER_SERVICE

        // call tested API
        Whitebox.invokeMethod(testClass, "extendedFwConnected", "test", mockIBinder);

        // verify test result
        verify(testClass).onExtendedFwConnected("test", mockIBinder);
    }
}
