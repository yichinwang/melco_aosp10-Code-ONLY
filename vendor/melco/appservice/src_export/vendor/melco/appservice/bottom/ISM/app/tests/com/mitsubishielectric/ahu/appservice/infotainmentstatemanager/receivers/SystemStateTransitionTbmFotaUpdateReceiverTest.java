/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionTbmFotaUpdateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SystemStateTransitionTbmFotaUpdateReceiverTest {
    @Mock private ISystemStateTransitionTbmFotaUpdateNotificationProcessor mProcessorMock;

    @InjectMocks private SystemStateTransitionTbmFotaUpdateReceiver mReceiver;

    @Test(expected = InvalidObjectException.class)
    public void testNotifyInvalidObjectException() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[2];
        command.data[0] = 3;
        command.data[1] = 2;

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test
    public void testNotify() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[2];
        command.data[0] = 3;
        command.data[1] = 1;

        mReceiver.notify(command);

        verify(mProcessorMock).notifyPowerButtonPressedTbmFotaUpdate();
    }

    @Test(expected = InvalidObjectException.class)
    public void validateCommandIsNull() throws InvalidObjectException {
        mReceiver.notify(null);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test(expected = InvalidObjectException.class)
    public void validateCommandDataIsNull() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test(expected = InvalidObjectException.class)
    public void validateCommandDataIsZero() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[0];

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test(expected = InvalidObjectException.class)
    public void validateCommandWrongDataLength() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[4];

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test
    public void validateWrongCauseValue() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[2];
        command.data[0] = 1;

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }
}
