package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.audiomodehmi;

import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.ammsampleappmanager.AmmSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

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
        AudioModeHmiPresenter.class
})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt"
})
public class AudioModeHmiPresenterTest {

    @Mock
    private AmmSampleAppManager mockAmmSampleAppManager;

    @Mock
    private AudioModeHmiContract.View mockView;

    private AudioModeHmiPresenter testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AmmSampleAppManager.class);
        PowerMockito.mockStatic(LogdogSerialExt.class);
        when(AmmSampleAppManager.getInstance()).thenReturn(mockAmmSampleAppManager);
        testClass = PowerMockito.spy(new AudioModeHmiPresenter(mockView));
    }

    @Test
    public void setSource1() throws RemoteException {
        // call tested API
        testClass.playPauseAudio(AudioModeHmiContract.MediaControl.PLAY);
        // verify test result
        verify(mockAmmSampleAppManager).playAudio();
    }

    @Test
    public void setSource2() throws RemoteException {
        // call tested API
        testClass.playPauseAudio(AudioModeHmiContract.MediaControl.PAUSE);
        // verify test result
        verify(mockAmmSampleAppManager).stopAudio();
    }

    @Test
    public void setSource3() throws RemoteException {
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.playPauseAudio(AudioModeHmiContract.MediaControl.PAUSE);
        // verify test result
        verify(mockAmmSampleAppManager).stopAudio();
        verify(mockView).setPlayButton(AudioModeHmiContract.MediaControl.STOP);
    }

    @Test
    public void setSource4() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).stopAudio();
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.playPauseAudio(AudioModeHmiContract.MediaControl.PAUSE);
        // verify test result
        verify(mockAmmSampleAppManager).stopAudio();
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in playPauseAudio()"));
    }

    @Test
    public void setSource5() throws RemoteException {
        Whitebox.setInternalState(testClass, "mPlayStatus", true);
        // call tested API
        testClass.playPauseAudio(AudioModeHmiContract.MediaControl.PLAY);
        // verify test result
        verify(mockAmmSampleAppManager).pauseAudio();
    }

    @Test
    public void interruptAudio1() throws RemoteException {
        // call tested API
        testClass.interruptAudio(true);
        // verify test result
        verify(mockAmmSampleAppManager).startInterrupt();
    }

    @Test
    public void interruptAudio2() throws RemoteException {
        // call tested API
        testClass.interruptAudio(false);
        // verify test result
        verify(mockAmmSampleAppManager).stopInterrupt();
    }

    @Test
    public void interruptAudio3() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).stopInterrupt();
        // call tested API
        testClass.interruptAudio(false);
        // verify test result
        verify(mockAmmSampleAppManager).stopInterrupt();
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in interruptAudio()"));
    }

    @Test
    public void getAudioAttribute1() throws RemoteException {
        doReturn(true).when(mockView).isActive();
        // call tested API
        testClass.getAudioAttribute();
        // verify test result
        verify(mockAmmSampleAppManager).getAudioAttributes(any(Bundle.class));
        verify(mockView).setResultTextView(anyString());
    }

    @Test
    public void getAudioAttribute2() throws RemoteException {
        doReturn(false).when(mockView).isActive();
        // call tested API
        testClass.getAudioAttribute();
        // verify test result
        verify(mockAmmSampleAppManager).getAudioAttributes(any(Bundle.class));
    }

    @Test
    public void getAudioAttribute3() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).getAudioAttributes(any(Bundle.class));
        // call tested API
        testClass.getAudioAttribute();
        // verify test result
        verify(mockAmmSampleAppManager).getAudioAttributes(any(Bundle.class));
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in getAudioAttribute()"));
    }

    @Test
    public void onVolumeChange1() throws RemoteException {
        // call tested API
        testClass.onVolumeChange(1);
        // verify test result
        verify(mockAmmSampleAppManager).requestChangeVolume(anyInt(),anyInt());
    }

    @Test
    public void onVolumeChange2() throws RemoteException {
        doThrow(new RemoteException()).when(mockAmmSampleAppManager).requestChangeVolume(anyInt(),anyInt());
        // call tested API
        testClass.onVolumeChange(1);
        // verify test result
        verify(mockAmmSampleAppManager).requestChangeVolume(anyInt(),anyInt());
        verifyStatic(LogdogSerialExt.class);
        LogdogSerialExt.d(anyInt(), anyString(),  eq("RemoteException in onVolumeChange()"));
    }
}