/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.vcsampleappservice;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VehicleConfigManager.class,
        VCSampleAppService.class,
        VCSampleServiceConnecter.class,
        LogdogCyclic.class,
        ServiceLog.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic"
})
public class VCSampleAppServiceTest {

    @Mock
    private VehicleConfigManager mockVehicleConfigManager;

    @Mock
    private VCSampleServiceConnecter mockVCSampleServiceConnecter;

    @Mock
    private Intent mockIntent;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private ServiceLog mockServiceLog;

    private VCSampleAppService testClass;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(MLog.class);

        when(VehicleConfigManager.getInstance()).thenReturn(mockVehicleConfigManager);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);

        whenNew(VCSampleServiceConnecter.class).withAnyArguments().thenReturn(mockVCSampleServiceConnecter);
        whenNew(ServiceLog.class).withAnyArguments().thenReturn(mockServiceLog);

        testClass = new VCSampleAppService();
    }

    @Test
    public void onCreate() {
        // call tested API
        testClass.onCreate();

        // verify test result
        verify(mockServiceLog).logOnCreate();
        verify(mockVCSampleServiceConnecter).registerEsmBroadcastReceiver();
    }

    @Test
    public void onDestroy() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockVCSampleServiceConnecter);

        // call tested API
        testClass.onDestroy();

        // verify test result
        verify(mockServiceLog).logOnDestroy();
        verify(mockVCSampleServiceConnecter).disconnect();
    }

    @Test
    public void onStartCommand() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockVCSampleServiceConnecter);

        // call tested API
        int actual = testClass.onStartCommand(mockIntent, 0, 1);

        // verify test result
        verify(mockServiceLog).logOnStartCommand();
        verify(mockVCSampleServiceConnecter).connectToEsm(mockIntent);
        assertThat(actual).isEqualTo(Service.START_STICKY);
    }

    @Test
    public void onBind() {
        Whitebox.setInternalState(testClass, "mServiceLog", mockServiceLog);
        Whitebox.setInternalState(testClass, "mServiceConnecter", mockVCSampleServiceConnecter);

        // call tested API
        IVCSampleAppService.Stub actual = (IVCSampleAppService.Stub) testClass.onBind(mockIntent);

        // verify test result
        verify(mockServiceLog).logOnBind();
        verify(mockVCSampleServiceConnecter).connectToEsm(null);
        assertThat(actual).isNotNull();
    }

    @Test
    public void getVehicleConfig1() throws RemoteException {
        IVCSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        assertThat(mBinder.getVehicleConfig( null, /* INT */ 0, new Bundle())).isEqualTo(-1);
    }

    @Test
    public void getVehicleConfig2() throws RemoteException {
        IVCSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        assertThat(mBinder.getVehicleConfig( "TEST", /* INT */ 0, null)).isEqualTo(-1);
    }

    @Test
    public void getVehicleConfigInt() throws RemoteException {
        IVCSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.getVehicleConfig("TEST", /* INT */ 0, new Bundle() );
    }

    @Test
    public void getVehicleConfigByte() throws RemoteException {
        IVCSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.getVehicleConfig( "TEST", /* BYTE */ 1, new Bundle());
    }

    @Test
    public void getVehicleConfigByteArray() throws RemoteException {
        IVCSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.getVehicleConfig( "TEST", /* BYTE_ARRAY */  2, new Bundle());
    }

    @Test
    public void getVehicleConfigString() throws RemoteException {
        IVCSampleAppService.Stub mBinder = Whitebox.getInternalState(testClass, "mBinder");

        // call tested API
        mBinder.getVehicleConfig( "TEST", /* STRING */  3, new Bundle());
    }
}
