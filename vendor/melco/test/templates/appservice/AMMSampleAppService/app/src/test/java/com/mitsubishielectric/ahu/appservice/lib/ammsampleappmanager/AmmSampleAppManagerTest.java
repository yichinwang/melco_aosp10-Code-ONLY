/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.ammsampleappmanager;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ammsampleappservice.IAmmSampleAppService;
import com.mitsubishielectric.ahu.appservice.ammsampleappservice.IAudioResponseListener;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt")
public class AmmSampleAppManagerTest {

    @Mock
    private IBinder mockIBinder;

    @Mock
    private IAudioResponseListener mockIAudioResponseListener;

    @Mock
    private IAmmSampleAppService mockIAmmSampleAppService;

    @InjectMocks
    private AmmSampleAppManager testClass;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(LogdogSerialExt.class);
    }

    @Test
    public void getInstance1() {
        // sInstance == null
        ReflectionTestUtils.setField(testClass, "sInstance", null);
        // call tested API
        // verify test result
        assertThat(testClass.getInstance()).isNotNull();
    }

    @Test
    public void getInstance2() {
        // sInstance =! null
        ReflectionTestUtils.setField(testClass, "sInstance", new AmmSampleAppManager());
        // call tested API
        // verify test result
        assertThat(testClass.getInstance()).isNotNull();
    }

    @Test
    public void setBinder1() {
        // iBinder == null
        try {
            // call tested API
            testClass.setBinder(null);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("binder is null.");
        }
    }

    @Test
    public void setBinder2() {
        // iBinder != null
        // call tested API
        testClass.setBinder(mockIBinder);
        // verify test result
        IAmmSampleAppService sService = (IAmmSampleAppService) ReflectionTestUtils.getField(testClass, "sService");
        assertThat(sService).isNotNull();
    }

    @Test
    public void requestChangeVolume1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.requestChangeVolume(10,10);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void requestChangeVolume2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.requestChangeVolume(10,10);
        // verify test result
        verify(mockIAmmSampleAppService).changeVolume(eq(10),eq(10));
    }

    @Test
    public void getAudioAttributes1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.getAudioAttributes(new Bundle());
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void getAudioAttributes2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.getAudioAttributes(new Bundle());
        // verify test result
        verify(mockIAmmSampleAppService).getAudioAttributes(any(Bundle.class));
    }

    @Test
    public void startInterrupt1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.startInterrupt();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void startInterrupt2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.startInterrupt();
        // verify test result
        verify(mockIAmmSampleAppService).startInterrupt();
    }

    @Test
    public void stopInterrupt1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.stopInterrupt();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void stopInterrupt2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.stopInterrupt();
        // verify test result
        verify(mockIAmmSampleAppService).stopInterrupt();
    }

    @Test
    public void playAudio1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.playAudio();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void playAudio2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.playAudio();
        // verify test result
        verify(mockIAmmSampleAppService).playAudio();
    }

    @Test
    public void pauseAudio1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.pauseAudio();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void pauseAudio2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.pauseAudio();
        // verify test result
        verify(mockIAmmSampleAppService).pauseAudio();
    }

    @Test
    public void stopAudio1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.stopAudio();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void stopAudio2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.stopAudio();
        // verify test result
        verify(mockIAmmSampleAppService).stopAudio();
    }

    @Test
    public void setSource1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.setSource(1);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void setSource2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.setSource(1);
        // verify test result
        verify(mockIAmmSampleAppService).setSource(eq(1));
    }

    @Test
    public void setMicGain1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.setMicGain(1);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void setMicGain2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.setMicGain(1);
        // verify test result
        verify(mockIAmmSampleAppService).setSource(eq(1));
    }

    @Test
    public void setMicMute1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.setMicMute(mockIAudioResponseListener);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void setMicMute2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.setMicMute(mockIAudioResponseListener);
        // verify test result
        verify(mockIAmmSampleAppService).setMicMute(eq(mockIAudioResponseListener));
    }

    @Test
    public void setConfigData1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.setConfigData();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void setConfigData2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.setConfigData();
        // verify test result
        verify(mockIAmmSampleAppService).setConfigData();
    }

    @Test
    public void enableAsp1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.enableAsp();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void enableAsp2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.enableAsp();
        // verify test result
        verify(mockIAmmSampleAppService).enable();
    }

    @Test
    public void setMode1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.setMode();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void setMode2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.setMode();
        // verify test result
        verify(mockIAmmSampleAppService).setMode();
    }

    @Test
    public void disableAsp1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.disableAsp();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void disableAsp2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.disableAsp();
        // verify test result
        verify(mockIAmmSampleAppService).disable();
    }

    @Test
    public void startAsp1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.startAsp(mockIAudioResponseListener);
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void startAsp2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.startAsp(mockIAudioResponseListener);
        // verify test result
        verify(mockIAmmSampleAppService).startAsp(eq(mockIAudioResponseListener));
    }

    @Test
    public void stopAsp1() throws RemoteException {
        // sService == null
        ReflectionTestUtils.setField(testClass, "sService", null);
        try {
            // call tested API
            testClass.stopAsp();
        } catch (NullPointerException ex) {
            // verify test result
            assertThat(ex.getMessage()).isEqualTo("sService is null.");
        }
    }

    @Test
    public void stopAsp2() throws RemoteException {
        // sService != null
        ReflectionTestUtils.setField(testClass, "sService", mockIAmmSampleAppService);
        // call tested API
        testClass.stopAsp();
        // verify test result
        verify(mockIAmmSampleAppService).stopAsp();
    }
}
