/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.EPowerKeyOnPressEvent;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.IPowerKeyPressEventProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PowerKeyPressEventReceiverTest {
    @Mock private IPowerKeyPressEventProcessor mProcessorMock;

    @InjectMocks private PowerKeyPressEventReceiver mReceiver;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test
    public void notifyPowerOnKeyPress() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[7];
        command.data[0] = 0b00000010;

        mReceiver.notify(command);

        verify(mProcessorMock).onPowerKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
    }

    @Test
    public void notifyPowerOnKeyRelease() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[7];
        command.data[0] = 0b00000000;

        mReceiver.notify(command);

        verify(mProcessorMock).onPowerKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
    }

    @Test
    public void notifyPowerOnKeyPressWholeByteOfData() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[7];
        command.data[0] = 0b01111111;

        mReceiver.notify(command);

        verify(mProcessorMock).onPowerKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
    }

    @Test
    public void notifyPowerOnKeyReleaseWholeByteOfData() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[7];
        command.data[0] = 0b01111101;

        mReceiver.notify(command);

        verify(mProcessorMock).onPowerKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
    }

    @Test(expected = InvalidObjectException.class)
    public void validateCommandIsNull() throws InvalidObjectException {
        mReceiver.notify(null);
    }

    @Test(expected = InvalidObjectException.class)
    public void validateCommandDataIsNull() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();

        mReceiver.notify(command);
    }

    @Test(expected = InvalidObjectException.class)
    public void validateCommandDataLengthIsZero() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[0];

        mReceiver.notify(command);
    }

    @Test(expected = InvalidObjectException.class)
    public void validateWrongCommandDataLength() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[5];

        mReceiver.notify(command);
    }
}
