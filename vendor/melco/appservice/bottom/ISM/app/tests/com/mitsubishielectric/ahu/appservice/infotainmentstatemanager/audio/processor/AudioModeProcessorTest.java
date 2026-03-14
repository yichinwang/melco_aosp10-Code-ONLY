/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AudioModeProcessorTest {
    @Mock private IAudioModeProcessorListener mListenerMock;

    private AudioModeProcessor uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        uut = new AudioModeProcessor();
        uut.addListener(mListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void name() {
        uut.addListener(null);
    }

    @Test
    public void changeStatusTest() {
        uut.onAudioModeNotification(EAudioMode.On);
        uut.onAudioModeNotification(EAudioMode.On);
        uut.onAudioModeNotification(EAudioMode.OnExEnt);
        uut.onAudioModeNotification(EAudioMode.On);
        uut.onAudioModeNotification(EAudioMode.Off);
        uut.onAudioModeNotification(EAudioMode.Off);
        uut.onAudioModeNotification(EAudioMode.On);
        uut.onAudioModeNotification(EAudioMode.Off);

        verify(mListenerMock, times(3)).onStateChanged(EAudioMode.On);
        verify(mListenerMock, times(2)).onStateChanged(EAudioMode.Off);
        verify(mListenerMock, times(1)).onStateChanged(EAudioMode.OnExEnt);
    }

    @Test
    public void onVcpuActivationTypePBL() {
        EAudioMode newState = EAudioMode.On;
        EAudioMode defaultState = EAudioMode.Off;
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.PBL);
        uut.onAudioModeNotification(newState);
        verify(mListenerMock, times(1)).onStateChanged(defaultState);
        verify(mListenerMock, times(0)).onStateChanged(newState);
    }

    @Test
    public void onVcpuActivationTypeOfficialSW() {
        uut.onVcpuActivationTypeChanged(EVcpuActivationType.OFFICIAL_SW);
        EAudioMode state = EAudioMode.On;
        uut.onAudioModeNotification(state);
        verify(mListenerMock, times(1)).onStateChanged(state);
    }
}
