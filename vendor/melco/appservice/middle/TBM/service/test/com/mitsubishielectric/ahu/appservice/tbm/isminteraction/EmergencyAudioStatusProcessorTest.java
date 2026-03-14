/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

@RunWith(MockitoJUnitRunner.class)
public class EmergencyAudioStatusProcessorTest {

    @Mock
    private IEmergencyAudioStatusProcessorListener mProcessorListener;

    @Test
    public void testProcessorListenersNotification() {
        EmergencyAudioStatusProcessor processor =
                new EmergencyAudioStatusProcessor(Collections.singletonList(mProcessorListener));
        processor.onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);
        processor.onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);
        processor.onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);
        processor.onEmergencyAudioStatusChanged(EmergencyAudioStatus.ON);
        processor.onEmergencyAudioStatusChanged(EmergencyAudioStatus.ON);
        processor.onEmergencyAudioStatusChanged(EmergencyAudioStatus.ON);
        Mockito.verify(mProcessorListener).onEmergencyAudioStatusChanged(EmergencyAudioStatus.ON);
        Mockito.verify(mProcessorListener).onEmergencyAudioStatusChanged(EmergencyAudioStatus.OFF);
        Mockito.verifyNoMoreInteractions(mProcessorListener);
    }
}
