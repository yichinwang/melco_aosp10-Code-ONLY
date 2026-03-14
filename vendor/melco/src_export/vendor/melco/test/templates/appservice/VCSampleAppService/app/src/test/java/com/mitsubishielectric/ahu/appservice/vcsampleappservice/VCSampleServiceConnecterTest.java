/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.vcsampleappservice;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.efwutils.ServiceConnecter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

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

import static com.mitsubishielectric.ahu.appservice.vcsampleappservice.VCSampleAppServiceLog.SAMPLE_FUNCTION_ID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VehicleConfigManager.class,
        ExtSrvManager.class,
        LogdogCyclic.class,
        VCSampleServiceConnecter.class,
        VehiclePowerServiceManager.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic"
})
public class VCSampleServiceConnecterTest {

    @Mock
    private Context mockContext;

    @Mock
    private VehicleConfigManager mockVehicleConfigManager;

    @Mock
    private IBinder mockIBinder;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private VehiclePowerServiceManager mockVehiclePowerServiceManager;

    private VCSampleServiceConnecter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.suppress(everythingDeclaredIn(ServiceConnecter.class));

        when(VehicleConfigManager.getInstance()).thenReturn(mockVehicleConfigManager);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mockVehiclePowerServiceManager);

        testClass = PowerMockito.spy(new VCSampleServiceConnecter(mockContext, "Test", SAMPLE_FUNCTION_ID));
    }

    @Test
    public void registerEsmBroadcastReceiver() {
        // call tested API
        testClass.registerEsmBroadcastReceiver();

        // verify test result
        verify(testClass).setVpsListener((IVehiclePowerServiceListener) any());
        verify(testClass).registerEsmBroadcastReceiver();
    }

    @Test
    public void onEsmConnected() throws Exception {
        // call tested API
        testClass.onEsmConnected();

        // verify test result
        verifyPrivate(testClass).invoke("connectToExtendedFw", Const.VEHICLE_CONFIG_READER_SERVICE);
    }

    @Test
    public void onExtendedFwConnected1() throws Exception {
        // serviceName == Const.VEHICLE_CONFIG_READER_SERVICE

        // call tested API
        testClass.onExtendedFwConnected(Const.VEHICLE_CONFIG_READER_SERVICE, mockIBinder);

        // verify test result
        verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(mockIBinder);

        // verify test result
        verifyStatic(MLog.class);
        MLog.i(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.LogID.CONNECTED_SERVICE, Const.VEHICLE_CONFIG_READER_SERVICE);
      }

    @Test
    public void onExtendedFwConnected2() {
        // serviceName != Const.VEHICLE_CONFIG_READER_SERVICE

        // call tested API
        testClass.onExtendedFwConnected("Test", mockIBinder);

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.LogID.UNKNOWN_SERVICE, "Test");
    }

    @Test
    public void disconnect1() {
        // call tested API
        testClass.disconnect();

        verify(testClass).disconnect();
    }

    @Test
    public void disconnect2() {
        // mVehicleConfigServiceErrorListener == null

        // call tested API
        testClass.disconnect();

        // verify test result
        verify(testClass).disconnect();
    }

    @Test
    public void onAppStart1() throws RemoteException {
        // Normal

        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppStart();

        // verify test result
        verify(mockVehiclePowerServiceManager).startComplete("Test");
    }

    @Test
    public void onAppStart2() throws RemoteException {
        // occur RemoteException

        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).startComplete(anyString());

        mVehiclePowerServiceListener.onAppStart();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.LogID.STARTCOMPLETE_ERROR);
    }

    @Test
    public void onAppStop1() throws RemoteException {
        // Normal

        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppStop();

        // verify test result
        verify(mockVehiclePowerServiceManager).stopCompleteApp("Test");
    }

    @Test
    public void onAppStop2() throws RemoteException {
        // occur RemoteException

        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).stopCompleteApp(anyString());

        // call tested API
        mVehiclePowerServiceListener.onAppStop();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.LogID.STOPCOMPLETE_ERROR);
    }

    @Test
    public void onAppRestart1() throws RemoteException {
        // Normal
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppRestart();

        // verify test result
        verify(mockVehiclePowerServiceManager).restartCompleteApp("Test");
    }

    @Test
    public void onAppRestart2() throws RemoteException {
        // occur RemoteException

        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).restartCompleteApp(anyString());

        // call tested API
        mVehiclePowerServiceListener.onAppRestart();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.LogID.RESTARTCOMPLETE_ERROR);
    }

    @Test
    public void onAppResume1() throws RemoteException {
        // Normal

        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppResume();

        // verify test result
        verify(mockVehiclePowerServiceManager).resumeCompleteApp("Test");
    }

    @Test
    public void onAppResume2() throws RemoteException {
        // occur RemoteException

        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).resumeCompleteApp(anyString());

        // call tested API
        mVehiclePowerServiceListener.onAppResume();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.LogID.RESUMECOMPLETE_ERROR);
    }
}
