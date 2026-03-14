/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiAudioRequestReceiverTest {

    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private IAudioRequestProcessor mListenerMock;

    @InjectMocks
    private AtlHiAudioRequestReceiver uut;

    @Test
    public void nullCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void onCpuCommandNotActive() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0x0));

        verify(mListenerMock, times(1)).onAudioRequest(false);
    }

    @Test
    public void onCpuCommandActive() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0x1));

        verify(mListenerMock, times(1)).onAudioRequest(true);
    }

    private CpuCommand createCommand(int datatxStatus) {
        final int dataPosition = 26;

        CpuCommand command = new CpuCommand(0x40, 0x83, new byte[dataPosition + 1]);
        command.data[dataPosition] = (byte) datatxStatus;
        return command;
    }
}
