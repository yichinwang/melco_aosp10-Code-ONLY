/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AtlMiSignalStrengthReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private ISignalStrengthProcessor mListenerMock;

    @InjectMocks
    private AtlMiSignalStrengthReceiver uut;

    @Test
    public void invalidCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0)).onSignalStrength(any(ESignalStrength.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0));
        uut.onCpuCommand(createCommand(1));
        uut.onCpuCommand(createCommand(2));
        uut.onCpuCommand(createCommand(3));
        uut.onCpuCommand(createCommand(4));
        uut.onCpuCommand(createCommand(5));
        uut.onCpuCommand(createCommand(7));
        uut.onCpuCommand(createCommand(256));

        verify(mListenerMock, times(2)).onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_0);
        verify(mListenerMock, times(1)).onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);
        verify(mListenerMock, times(1)).onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_2);
        verify(mListenerMock, times(1)).onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3);
        verify(mListenerMock, times(1)).onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_4);
        verify(mListenerMock, times(1)).onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_5);
        verify(mListenerMock, times(1)).onSignalStrength(ESignalStrength.fromInt(256));
        verify(mListenerMock, times(1)).onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA);
    }

    private CpuCommand createCommand(int signalStrength) {
        final int cmd = 0x40;
        final int cmdType = 0x81;
        final int position = 10;

        CpuCommand command = new CpuCommand(cmd, cmdType, new byte[position + 1]);
        command.data[position] = (byte) signalStrength;

        return command;
    }
}