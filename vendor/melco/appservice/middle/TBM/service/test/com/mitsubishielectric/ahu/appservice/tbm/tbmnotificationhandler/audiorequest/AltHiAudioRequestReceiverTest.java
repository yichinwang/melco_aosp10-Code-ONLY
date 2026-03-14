/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public final class AltHiAudioRequestReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;

    @Mock
    private IAudioRequestProcessor mListenerMock;

    private AtlHiAudioRequestReceiver mReceiver;

    @Before
    public void setUp() {
        mReceiver = new AtlHiAudioRequestReceiver(mListenerMock, mValidatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void testNullPtrParams() {
        new AtlHiAudioRequestReceiver(null, null);
    }

    @Test
    public void testValidCommand() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        mReceiver.onCpuCommand(createCommand(true));
        verify(mListenerMock, times(1)).onAudioRequest(true);

        mReceiver.onCpuCommand(createCommand(false));
        verify(mListenerMock, times(1)).onAudioRequest(false);
    }

    @Test
    public void testInvalidCommand() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        mReceiver.onCpuCommand(null);
        verify(mListenerMock, times(0)).onAudioRequest(any(Boolean.class));
    }

    private CpuCommand createCommand(boolean active) {
        final int cmd = 0x40;
        final int cmdType = 0x83;
        final int position = 26;

        CpuCommand command = new CpuCommand(cmd, cmdType, new byte[position + 1]);
        command.data[position] = (byte)(active ? 1 : 0);

        return command;
    }
}
