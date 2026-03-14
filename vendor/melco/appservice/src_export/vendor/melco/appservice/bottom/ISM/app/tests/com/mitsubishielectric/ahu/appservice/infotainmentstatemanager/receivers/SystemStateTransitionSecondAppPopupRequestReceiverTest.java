/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionSecondAppPopupRequestNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SystemStateTransitionSecondAppPopupRequestReceiverTest {
    @Mock private ISystemStateTransitionSecondAppPopupRequestNotificationProcessor mProcessorMock;

    @InjectMocks private SystemStateTransitionSecondAppPopupRequestReceiver mReceiver;

    @Test
    public void notifyPowerButtonPressedOrDoorClosedInTimed() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[2];
        command.data[0] = 5;
        command.data[1] = 1;

        mReceiver.notify(command);

        verify(mProcessorMock).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test
    public void notifyWrongCauseValue() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[2];
        command.data[0] = 4;
        command.data[1] = 1;

        mReceiver.notify(command);

        verify(mProcessorMock, times(0)).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyWrongDataValue() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[2];
        command.data[0] = 5;
        command.data[1] = 2;

        mReceiver.notify(command);

        verify(mProcessorMock, times(0)).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyNullCommand() throws InvalidObjectException {
        mReceiver.notify(null);

        verify(mProcessorMock, times(0)).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyCommandDataIsNull() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = null;

        mReceiver.notify(command);

        verify(mProcessorMock, times(0)).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyCommandDataLengthIsZero() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[0];

        mReceiver.notify(command);

        verify(mProcessorMock, times(0)).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyWrongDataLength() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 5;
        command.data[1] = 2;

        mReceiver.notify(command);

        verify(mProcessorMock, times(0)).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }
}
