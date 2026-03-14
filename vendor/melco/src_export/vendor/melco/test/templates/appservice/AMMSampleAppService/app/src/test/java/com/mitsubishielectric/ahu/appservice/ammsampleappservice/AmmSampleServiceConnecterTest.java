/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ammsampleappservice;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.efwutils.ServiceConnecter;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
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

import static com.mitsubishielectric.ahu.appservice.ammsampleappservice.AmmSampleAppServiceLog.SAMPLE_FUNCTION_ID;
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
        AudioMicManager.class,
        AudioModeManager.class,
        AudioSignalProcessingService.class,
        ExtSrvManager.class,
        LogdogCyclic.class,
        AmmSampleServiceConnecter.class,
        VehiclePowerServiceManager.class,
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic"
})
public class AmmSampleServiceConnecterTest {

    @Mock
    private Context mockContext;

    @Mock
    private IBinder mockIBinder;

    @Mock
    private IServiceConnectionListener mockIseIServiceConnectionListener;

    @Mock
    private LogdogCyclic mockLogdogCyclic;

    @Mock
    private VehiclePowerServiceManager mockVehiclePowerServiceManager;

    private AmmSampleServiceConnecter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AudioMicManager.class);
        PowerMockito.mockStatic(AudioModeManager.class);
        PowerMockito.mockStatic(AudioSignalProcessingService.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogdogCyclic.class);
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.suppress(everythingDeclaredIn(ServiceConnecter.class));

        when(LogdogCyclic.getInstance(anyInt())).thenReturn(mockLogdogCyclic);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mockVehiclePowerServiceManager);

        testClass = PowerMockito.spy(new AmmSampleServiceConnecter(mockContext, "Test", SAMPLE_FUNCTION_ID));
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
        verifyPrivate(testClass).invoke("connectToExtendedFw", Const.AUDIO_MIC_SERVICE);
        verifyPrivate(testClass).invoke("connectToExtendedFw", Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
        verifyPrivate(testClass).invoke("connectToExtendedFw", Const.AUDIO_MODE_SERVICE);
    }

    @Test
    public void onExtendedFwConnected1() throws Exception {
        // serviceName == Const.AUDIO_MIC_SERVICE
        // call tested API
        testClass.onExtendedFwConnected(Const.AUDIO_MIC_SERVICE, mockIBinder);
        // verify test result
        verifyStatic(AudioMicManager.class);
        AudioMicManager.setBinder(mockIBinder);
    }

    @Test
    public void onExtendedFwConnected2() {
        // call tested API
        testClass.onExtendedFwConnected("Test", mockIBinder);
        // verify test result
        verifyStatic(MLog.class);
        MLog.i(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.UNKNOWN_SERVICE,"Test");
    }

    @Test
    public void onExtendedFwConnected3() throws Exception {
        // serviceName == Const.AUDIO_SIGNAL_PROCESSING_SERVICE
        // call tested API
        testClass.onExtendedFwConnected(Const.AUDIO_SIGNAL_PROCESSING_SERVICE, mockIBinder);
        // verify test result
        verifyStatic(AudioSignalProcessingService.class);
        AudioSignalProcessingService.setBinder(mockIBinder);
    }

    @Test
    public void onExtendedFwConnected4() throws Exception {
        Whitebox.setInternalState(testClass, "mServiceListener", mockIseIServiceConnectionListener);
        // serviceName == Const.AUDIO_MODE_SERVICE
        // call tested API
        testClass.onExtendedFwConnected(Const.AUDIO_MODE_SERVICE, mockIBinder);
        // verify test result
        verifyStatic(AudioModeManager.class);
        AudioModeManager.setBinder(mockIBinder);
        verify(mockIseIServiceConnectionListener).onConnected();
    }

    @Test
    public void setServiceListener() {
        // call tested API
        testClass.setServiceListener(any(IServiceConnectionListener.class));
        // verify test result
        // do nothing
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
        MLog.w(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.STARTCOMPLETE_ERROR);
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
        MLog.w(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.STOPCOMPLETE_ERROR);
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
        MLog.w(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.RESTARTCOMPLETE_ERROR);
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
        MLog.w(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.RESUMECOMPLETE_ERROR);
    }
}