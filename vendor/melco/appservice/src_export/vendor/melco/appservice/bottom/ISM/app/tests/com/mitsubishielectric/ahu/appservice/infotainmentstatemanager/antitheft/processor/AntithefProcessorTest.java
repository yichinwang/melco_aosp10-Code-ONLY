package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAudioModeNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AntithefProcessorTest {
    @Mock IAudioModeNotificationProcessor mIAudioModeNotificationProcessor;

    @Mock IAntitheftHMI mIAntitheftHMI;

    @InjectMocks AntithefProcessor mAntithefProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void AntithefProcessorNullArg1() {
        AntithefProcessor localAntithefProcessor = new AntithefProcessor(null, mIAntitheftHMI);
    }

    @Test(expected = IllegalArgumentException.class)
    public void AntithefProcessorNullArg2() {
        AntithefProcessor localAntithefProcessor =
                new AntithefProcessor(mIAudioModeNotificationProcessor, null);
    }

    @Test
    public void onStateChanged() {
        mAntithefProcessor.onStateChanged(null);
        mAntithefProcessor.onStateChanged(ESystemState.UNKNOWN);
    }

    @Test
    public void onAntitheftStateChangedON() {
        mAntithefProcessor.onStateChanged(ESystemState.FULL);
        mAntithefProcessor.onAntitheftStateChanged(true);
        verify(mIAudioModeNotificationProcessor, times(1))
                .onAudioModeNotification(EAudioMode.OnExEnt);
        mAntithefProcessor.onStateChanged(ESystemState.TIMED);
        mAntithefProcessor.onAntitheftStateChanged(true);
        verify(mIAudioModeNotificationProcessor, times(2))
                .onAudioModeNotification(EAudioMode.OnExEnt);
        verify(mIAudioModeNotificationProcessor, times(0)).onAudioModeNotification(EAudioMode.Off);
        mAntithefProcessor.onStateChanged(ESystemState.BENCH);
        mAntithefProcessor.onAntitheftStateChanged(true);
        verify(mIAudioModeNotificationProcessor, times(1)).onAudioModeNotification(EAudioMode.Off);
    }

    @Test
    public void onAntitheftStateChangedOff() {
        mAntithefProcessor.onStateChanged(ESystemState.FULL);
        mAntithefProcessor.onAntitheftStateChanged(false);
        verify(mIAudioModeNotificationProcessor, times(1)).onAudioModeNotification(EAudioMode.On);
        mAntithefProcessor.onStateChanged(ESystemState.TIMED);
        mAntithefProcessor.onAntitheftStateChanged(false);
        verify(mIAudioModeNotificationProcessor, times(2)).onAudioModeNotification(EAudioMode.On);
        verify(mIAudioModeNotificationProcessor, times(0)).onAudioModeNotification(EAudioMode.Off);
        mAntithefProcessor.onStateChanged(ESystemState.BENCH);
        mAntithefProcessor.onAntitheftStateChanged(false);
        verify(mIAudioModeNotificationProcessor, times(1)).onAudioModeNotification(EAudioMode.Off);
    }
}
