/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiConciergeReceiverTest {
    @Mock
    private IConciergeProcessor mockConciergeProcessor;

    @Mock
    private ICpuCommandValidator mockCpuCommandValidator;

    @InjectMocks
    private AtlHiConciergeReceiver conciergeReceiver;

    @Test
    public void invalidCommandTest() {
        // Arrange
        CpuCommand cpuCommand = null;
        when(mockCpuCommandValidator.validate(cpuCommand)).thenReturn(false);

        // Act
        conciergeReceiver.onCpuCommand(cpuCommand);

        // Assert
        verify(mockConciergeProcessor, times(0)).onConcierge(any(EConciergeStatus.class));
    }

    @Test
    public void enabledCommandTest() {
        // Arrange
        CpuCommand cpuCommand = createCpuCommand((byte) 0x01);
        when(mockCpuCommandValidator.validate(cpuCommand)).thenReturn(true);

        // Act
        conciergeReceiver.onCpuCommand(cpuCommand);

        // Assert
        verify(mockConciergeProcessor, times(1)).onConcierge(EConciergeStatus.CONCIERGE_STATUS_ENABLE);
    }

    @Test
    public void disabledCommandTest() {
        // Arrange
        CpuCommand cpuCommand = createCpuCommand((byte) 0x00);
        when(mockCpuCommandValidator.validate(cpuCommand)).thenReturn(true);

        // Act
        conciergeReceiver.onCpuCommand(cpuCommand);

        // Assert
        verify(mockConciergeProcessor, times(1)).onConcierge(EConciergeStatus.CONCIERGE_STATUS_DISABLE);
    }

    @Test
    public void snaCommandTest() {
        // Arrange
        CpuCommand cpuCommand = createCpuCommand((byte) 0x03);
        when(mockCpuCommandValidator.validate(cpuCommand)).thenReturn(true);

        // Act
        conciergeReceiver.onCpuCommand(cpuCommand);

        // Assert
        verify(mockConciergeProcessor, times(1)).onConcierge(EConciergeStatus.CONCIERGE_STATUS_SNA);
    }

    @Test(expected = IllegalArgumentException.class)
    public void strangeValueTest() {
        // Arrange
        CpuCommand cpuCommand = createCpuCommand((byte) 0x05);
        when(mockCpuCommandValidator.validate(cpuCommand)).thenReturn(true);

        // Act
        conciergeReceiver.onCpuCommand(cpuCommand);
    }

    private CpuCommand createCpuCommand(byte value) {
        final int cmd = 0x40;
        final int cmdType = 0x82;
        final int position = 3;

        CpuCommand command = new CpuCommand(cmd, cmdType, new byte[position + 1]);
        command.data[position] = value;

        return command;
    }
}
