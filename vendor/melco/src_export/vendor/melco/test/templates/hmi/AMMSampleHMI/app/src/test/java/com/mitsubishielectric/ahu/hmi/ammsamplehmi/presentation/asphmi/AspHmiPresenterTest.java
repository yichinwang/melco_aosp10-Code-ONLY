package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.asphmi;

import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ammsampleappservice.IAudioResponseListener;
import com.mitsubishielectric.ahu.appservice.lib.ammsampleappmanager.AmmSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        AmmSampleAppManager.class,
        LogdogSerialExt.class,
        AspHmiPresenter.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class AspHmiPresenterTest {

    private static final int MICGAIN_VALUE      = 0;

    @Mock
    private AmmSampleAppManager mockAmmSampleAppManager;

    @Mock
    private AspHmiContract.View mockView;

    @Mock
    private Bundle mockBundle;

    private AspHmiPresenter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AmmSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        when(AmmSampleAppManager.getInstance()).thenReturn(mockAmmSampleAppManager);
        testClass = PowerMockito.spy(new AspHmiPresenter(mockView));
    }

    @Test
    public void setSource1() throws RemoteException {
        // call tested API
        testClass.setSource(1);
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
        verify(mockAmmSampleAppManager).setSource(1);
    }

    @Test
    public void setSource2() throws RemoteException {
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.setSource(1);
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
        verify(mockAmmSampleAppManager).setSource(1);

    }

    @Test
    public void setSource3() throws RemoteException {
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.setSource(1);
        // verify test result
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(), anyString());
        verify(mockAmmSampleAppManager).setSource(1);
        verify(mockView).setSampleRateTextView(anyInt());
    }

    @Test
    public void setSource4() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).setSource(anyInt());
        // call tested API
        testClass.setSource(1);
        // verify test result
        verify(mockAmmSampleAppManager).setSource(1);
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in setSource()"));
    }

    @Test
    public void toggleAsp1() throws RemoteException {
        // call tested API
        testClass.toggleAsp(true);
        // verify test result
        verify(mockAmmSampleAppManager).enableAsp();
    }

    @Test
    public void toggleAsp2() throws RemoteException {
        // call tested API
        testClass.toggleAsp(false);
        // verify test result
        verify(mockAmmSampleAppManager).disableAsp();
    }

    @Test
    public void toggleAsp3() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).disableAsp();
        // call tested API
        testClass.toggleAsp(false);
        // verify test result
        verify(mockAmmSampleAppManager).disableAsp();
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in toggleAsp()"));
    }

    @Test
    public void setMicGain1() throws RemoteException {
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
    }

    @Test
    public void setMicGain2() throws RemoteException {
        doReturn(MICGAIN_VALUE).when(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
    }

    @Test
    public void setMicGain3() throws RemoteException {
        doReturn(-1).when(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
    }

    @Test
    public void setMicGain4() throws RemoteException {
        doReturn(true).when(mockView).isActive();
        doReturn(-1).when(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        verify(mockView).setResultTextView(anyString());
    }

    @Test
    public void setMicGain5() throws RemoteException {
        doReturn(false).when(mockView).isActive();
        doReturn(-1).when(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
    }

    @Test
    public void setMicGain6() throws RemoteException {
        doReturn(true).when(mockView).isActive();
        doReturn(MICGAIN_VALUE).when(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        verify(mockView).setResultTextView(anyString());
    }

    @Test
    public void setMicGain7() throws RemoteException {
        doReturn(false).when(mockView).isActive();
        doReturn(MICGAIN_VALUE).when(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
    }

    @Test
    public void setMicGain8() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        // call tested API
        testClass.setMicGain();
        // verify test result
        verify(mockAmmSampleAppManager).setMicGain(MICGAIN_VALUE);
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in setMicGain()"));
    }

    @Test
    public void setMicMute1() throws RemoteException {
        // call tested API
        testClass.setMicMute();
        // verify test result
        verify(mockAmmSampleAppManager).setMicMute(any(IAudioResponseListener.class));
    }

    @Test
    public void setMicMute2() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).setMicMute(any(IAudioResponseListener.class));
        // call tested API
        testClass.setMicMute();
        // verify test result
        verify(mockAmmSampleAppManager).setMicMute(any(IAudioResponseListener.class));
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in setMicMute()"));
    }

    @Test
    public void setMicMute3() throws RemoteException {
        ArgumentCaptor<IAudioResponseListener> iAudioResponseListenerArgumentCaptor = ArgumentCaptor.forClass(IAudioResponseListener.class);
        // call tested API
        testClass.setMicMute();
        // verify test result
        verify(mockAmmSampleAppManager).setMicMute(iAudioResponseListenerArgumentCaptor.capture());
        IAudioResponseListener captured1 = iAudioResponseListenerArgumentCaptor.getValue();
        captured1.onResponse(new Bundle());
    }

    @Test
    public void setMicMute4() throws RemoteException {
        doReturn(true).when(mockView).isActive();
        ArgumentCaptor<IAudioResponseListener> iAudioResponseListenerArgumentCaptor = ArgumentCaptor.forClass(IAudioResponseListener.class);
        // call tested API
        testClass.setMicMute();
        // verify test result
        verify(mockAmmSampleAppManager).setMicMute(iAudioResponseListenerArgumentCaptor.capture());
        IAudioResponseListener captured1 = iAudioResponseListenerArgumentCaptor.getValue();
        doReturn("Test").when(mockBundle).getString("Response_Value");
        captured1.onResponse(mockBundle);
    }

    @Test
    public void setMicMute5() throws RemoteException {
        doReturn(false).when(mockView).isActive();
        ArgumentCaptor<IAudioResponseListener> iAudioResponseListenerArgumentCaptor = ArgumentCaptor.forClass(IAudioResponseListener.class);
        // call tested API
        testClass.setMicMute();
        // verify test result
        verify(mockAmmSampleAppManager).setMicMute(iAudioResponseListenerArgumentCaptor.capture());
        IAudioResponseListener captured1 = iAudioResponseListenerArgumentCaptor.getValue();
        doReturn("Test").when(mockBundle).getString("Response_Value");
        captured1.onResponse(mockBundle);
    }

    @Test
    public void setConfigData1() throws RemoteException {
        // call tested API
        testClass.setConfigData();
        // verify test result
        verify(mockAmmSampleAppManager).setConfigData();
    }

    @Test
    public void setConfigData2() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).setConfigData();
        // call tested API
        testClass.setConfigData();
        // verify test result
        verify(mockAmmSampleAppManager).setConfigData();
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in setConfigData()"));
    }

    @Test
    public void setMode1() throws RemoteException {
        // call tested API
        testClass.setMode();
        // verify test result
        verify(mockAmmSampleAppManager).setMode();
    }

    @Test
    public void setMode2() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).setMode();
        // call tested API
        testClass.setMode();
        // verify test result
        verify(mockAmmSampleAppManager).setMode();
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in setMode()"));
    }

    @Test
    public void enableAsp1() throws RemoteException {
        // call tested API
        testClass.enableAsp(true);
        // verify test result
        verify(mockAmmSampleAppManager).startAsp(any(IAudioResponseListener.class));
    }

    @Test
    public void enableAsp2() throws RemoteException {
        // call tested API
        testClass.enableAsp(false);
        // verify test result
        verify(mockAmmSampleAppManager).stopAsp();
    }

    @Test
    public void enableAsp3() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).stopAsp();
        // call tested API
        testClass.enableAsp(false);
        // verify test result
        verify(mockAmmSampleAppManager).stopAsp();
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in enableAsp()"));
    }

    @Test
    public void enableAsp4() throws RemoteException {
        doReturn(true).when(mockView).isActive();
        ArgumentCaptor<IAudioResponseListener> iAudioResponseListenerArgumentCaptor = ArgumentCaptor.forClass(IAudioResponseListener.class);
        // call tested API
        testClass.enableAsp(true);
        // verify test result
        verify(mockAmmSampleAppManager).startAsp(iAudioResponseListenerArgumentCaptor.capture());
        IAudioResponseListener captured1 = iAudioResponseListenerArgumentCaptor.getValue();
        doReturn("Test").when(mockBundle).getString("Response_Value");
        captured1.onResponse(mockBundle);
        verify(mockView).setResultTextView(anyString());
    }

    @Test
    public void enableAsp5() throws RemoteException {
        doReturn(false).when(mockView).isActive();
        ArgumentCaptor<IAudioResponseListener> iAudioResponseListenerArgumentCaptor = ArgumentCaptor.forClass(IAudioResponseListener.class);
        // call tested API
        testClass.enableAsp(true);
        // verify test result
        verify(mockAmmSampleAppManager).startAsp(iAudioResponseListenerArgumentCaptor.capture());
        IAudioResponseListener captured1 = iAudioResponseListenerArgumentCaptor.getValue();
        doReturn("Test").when(mockBundle).getString("Response_Value");
        captured1.onResponse(mockBundle);
    }

    @Test
    public void enableAsp6() throws RemoteException {
        doReturn(false).when(mockView).isActive();
        ArgumentCaptor<IAudioResponseListener> iAudioResponseListenerArgumentCaptor = ArgumentCaptor.forClass(IAudioResponseListener.class);
        // call tested API
        testClass.enableAsp(true);
        // verify test result
        verify(mockAmmSampleAppManager).startAsp(iAudioResponseListenerArgumentCaptor.capture());
        IAudioResponseListener captured1 = iAudioResponseListenerArgumentCaptor.getValue();
        doReturn(null).when(mockBundle).getString("Response_Value");
        captured1.onResponse(mockBundle);
    }

}