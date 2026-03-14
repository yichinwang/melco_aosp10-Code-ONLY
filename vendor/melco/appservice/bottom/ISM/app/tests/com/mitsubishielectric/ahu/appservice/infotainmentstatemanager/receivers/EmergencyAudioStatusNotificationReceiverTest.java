/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IEmergencyAudioStatusNotificationProcessor;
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
public class EmergencyAudioStatusNotificationReceiverTest {
    @Mock private IEmergencyAudioStatusNotificationProcessor mProcessorMock;

    @InjectMocks private EmergencyAudioStatusNotificationReceiver mReceiver;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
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
        final byte[] data = new byte[0];
        final CpuCommand command = new CpuCommand();
        command.data = data;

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

    @Test(expected = InvalidObjectException.class)
    public void convertCommandDataToEECallStatusException() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x02;
        command.data[2] = 0x03;

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test
    public void notifyEECallStatusOff() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x02;

        mReceiver.notify(command);

        verify(mProcessorMock).onECallStatusNotification(EECallStatus.OFF);
    }

    @Test
    public void notifyEECallStatusNotUsed() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x02;
        command.data[2] = 0x01;

        mReceiver.notify(command);

        verify(mProcessorMock).onECallStatusNotification(EECallStatus.LEGISLATIVE_ON);
    }

    @Test
    public void notifyEECallStatusOn() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x02;
        command.data[2] = 0x02;

        mReceiver.notify(command);

        verify(mProcessorMock).onECallStatusNotification(EECallStatus.PRIVATE_ON);
    }

    @Test(expected = InvalidObjectException.class)
    public void mergeTwoTwoBytesTopLimit() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x03;
        command.data[1] = (byte) 0xff;
        command.data[2] = (byte) 0xff;

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test(expected = InvalidObjectException.class)
    public void convertCommandDataToEACallStatusException() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x03;
        command.data[2] = 0x02;

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }

    @Test
    public void notifyEACallStatusOff() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x03;

        mReceiver.notify(command);

        verify(mProcessorMock).onACallStatusNotification(EACallStatus.OFF);
    }

    @Test
    public void notifyEACallStatusOn() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x03;
        command.data[2] = 0x01;

        mReceiver.notify(command);

        verify(mProcessorMock).onACallStatusNotification(EACallStatus.ON);
    }

    @Test
    public void notifyDataTypeIsPhoneCall() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[3];
        command.data[0] = 0x01;

        mReceiver.notify(command);

        verifyZeroInteractions(mProcessorMock);
    }
}
