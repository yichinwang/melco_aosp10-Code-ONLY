/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.processor;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class EmergencyAudioStatusProcessorTest {
    @Spy private List<IEmergencyAudioStatusProcessorListener> mListenersSpy = new ArrayList<>();

    @Mock
    private IEmergencyAudioStatusProcessorListener mIEmergencyAudioStatusProcessorListenerMock;

    private EmergencyAudioStatusProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mProcessor = new EmergencyAudioStatusProcessor();
        Whitebox.setInternalState(mProcessor, "mListeners", mListenersSpy);
        mProcessor.addListener(mIEmergencyAudioStatusProcessorListenerMock);
    }

    @Test
    public void addListener() {
        mProcessor.addListener(mock(IEmergencyAudioStatusProcessorListener.class));

        assertEquals(2, mListenersSpy.size());
    }

    @Test
    public void onECallStatusNotificationNotUsed() {
        mProcessor.onECallStatusNotification(EECallStatus.LEGISLATIVE_ON);

        verify(mIEmergencyAudioStatusProcessorListenerMock)
                .onStateChanged(EmergencyAudioStatus.OFF);
    }

    @Test
    public void onECallStatusNotificationOff() {
        mProcessor.onECallStatusNotification(EECallStatus.OFF);

        verify(mIEmergencyAudioStatusProcessorListenerMock)
                .onStateChanged(EmergencyAudioStatus.OFF);
    }

    @Test
    public void onECallStatusNotificationOn() {
        mProcessor.onECallStatusNotification(EECallStatus.PRIVATE_ON);

        verify(mIEmergencyAudioStatusProcessorListenerMock).onStateChanged(EmergencyAudioStatus.ON);
    }

    @Test
    public void onACallStatusNotificationOff() {
        mProcessor.onACallStatusNotification(EACallStatus.OFF);

        verify(mIEmergencyAudioStatusProcessorListenerMock)
                .onStateChanged(EmergencyAudioStatus.OFF);
    }

    @Test
    public void onACallStatusNotificationOn() {
        mProcessor.onACallStatusNotification(EACallStatus.ON);

        verify(mIEmergencyAudioStatusProcessorListenerMock).onStateChanged(EmergencyAudioStatus.ON);
    }
}
