/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.eiksampleappservice;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.efwutils.ServiceConnecter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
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

import static com.mitsubishielectric.ahu.appservice.eiksampleappservice.EIKSampleAppServiceLog.SAMPLE_FUNCTION_ID;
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
        ExtSrvManager.class,
        ExternalInputKeyManager.class,
        LogdogCyclic.class,
        EIKSampleServiceConnecter.class,
        VehiclePowerServiceManager.class,
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic"
})
public class EIKSampleServiceConnecterTest {

    @Mock
    private Context mockContext;

    @Mock
    private ExternalInputKeyManager mockExternalInputKeyManager;

    @Mock
    private IBinder mockIBinder;

    @Mock
    private IVehiclePowerServiceListener mockVehiclePowerServiceListener;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private VehiclePowerServiceManager mockVehiclePowerServiceManager;

    private EIKSampleServiceConnecter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.suppress(everythingDeclaredIn(ServiceConnecter.class));
        when(ExternalInputKeyManager.getInstance()).thenReturn(mockExternalInputKeyManager);
        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mockVehiclePowerServiceManager);

        testClass = PowerMockito.spy(new EIKSampleServiceConnecter(mockContext, "Test", SAMPLE_FUNCTION_ID));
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
        verifyPrivate(testClass).invoke("connectToExtendedFw", Const.EXTERNAL_INPUT_KEY_SERVICE);
    }

    @Test
    public void onExtendedFwConnected1() throws Exception {
        // serviceName == Const.EXTERNAL_INPUT_KEY_SERVICE

        // call tested API
        testClass.onExtendedFwConnected(Const.EXTERNAL_INPUT_KEY_SERVICE, mockIBinder);

        // verify test result
        verifyStatic(ExternalInputKeyManager.class);
        ExternalInputKeyManager.setBinder(mockIBinder);
    }

    @Test
    public void onExtendedFwConnected2() {
        // serviceName != Const.EXTERNAL_INPUT_KEY_SERVICE

        // call tested API
        testClass.onExtendedFwConnected("Test", mockIBinder);

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, EIKSampleAppServiceLog.LogID.UNKNOWN_SERVICE,"Test");
    }

    @Test
    public void onAppStart1() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppStart();

        // verify test result
        verify(mockVehiclePowerServiceManager).startComplete("Test");
    }

    @Test
    public void onAppStart2() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).startComplete(anyString());

        mVehiclePowerServiceListener.onAppStart();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, EIKSampleAppServiceLog.LogID.STARTCOMPLETE_ERROR);
    }

    @Test
    public void onAppStop1() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppStop();

        // verify test result
        verify(mockVehiclePowerServiceManager).stopCompleteApp("Test");
    }

    @Test
    public void onAppStop2() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).stopCompleteApp(anyString());

        // call tested API
        mVehiclePowerServiceListener.onAppStop();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, EIKSampleAppServiceLog.LogID.STOPCOMPLETE_ERROR);
    }

    @Test
    public void onAppRestart1() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppRestart();

        // verify test result
        verify(mockVehiclePowerServiceManager).restartCompleteApp("Test");
    }

    @Test
    public void onAppRestart2() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).restartCompleteApp(anyString());

        // call tested API
        mVehiclePowerServiceListener.onAppRestart();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, EIKSampleAppServiceLog.LogID.RESTARTCOMPLETE_ERROR);
    }

    @Test
    public void onAppResume1() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // call tested API
        mVehiclePowerServiceListener.onAppResume();

        // verify test result
        verify(mockVehiclePowerServiceManager).resumeCompleteApp("Test");
    }

    @Test
    public void onAppResume2() throws RemoteException {
        IVehiclePowerServiceListener mVehiclePowerServiceListener = Whitebox.getInternalState(testClass, "mVehiclePowerServiceListener");

        // catch RemoteException
        doThrow(new RemoteException()).when(mockVehiclePowerServiceManager).resumeCompleteApp(anyString());

        // call tested API
        mVehiclePowerServiceListener.onAppResume();

        // verify test result
        verifyStatic(MLog.class);
        MLog.w(SAMPLE_FUNCTION_ID, EIKSampleAppServiceLog.LogID.RESUMECOMPLETE_ERROR);
    }
}