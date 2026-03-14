/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.EDriverDoorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.IDoorStatusNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DoorStatusNotificationReceiverTest {
    private static final int DATA_LENGTH = 2;
    private static final byte INVALID_DATA = (byte) 0xaa;

    @Mock private IDoorStatusNotificationProcessor mProcessor;

    private DoorStatusNotificationReceiver mReceiver;

    @Before
    public void setUp() {
        mReceiver = new DoorStatusNotificationReceiver(mProcessor);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullProcessor() {
        mReceiver = new DoorStatusNotificationReceiver(null);
    }

    @Test
    public void verifyDoorStatusClosed() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[DATA_LENGTH];
        command.data[0] = 0x00;

        mReceiver.notify(command);
        verify(mProcessor, times(1)).onDoorStatusNotification(EDriverDoorStatus.CLOSED);
    }

    @Test
    public void verifyDoorStatusOpen() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[DATA_LENGTH];
        command.data[0] = 0x01;

        mReceiver.notify(command);
        verify(mProcessor, times(1)).onDoorStatusNotification(EDriverDoorStatus.OPEN);
    }

    @Test
    public void verifyDoorStatusDefault() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[DATA_LENGTH];
        command.data[0] = (byte) 0xff;

        mReceiver.notify(command);
        verify(mProcessor, times(1)).onDoorStatusNotification(EDriverDoorStatus.DEFAULT);
    }

    @Test(expected = InvalidObjectException.class)
    public void commandIsNull() throws InvalidObjectException {
        mReceiver.notify(null);
        verify(mProcessor, times(0)).onDoorStatusNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void commandDataIsNull() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = null;

        mReceiver.notify(command);
        verify(mProcessor, times(0)).onDoorStatusNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void commandDataIsZero() throws InvalidObjectException {
        final byte[] data = new byte[0];
        final CpuCommand command = new CpuCommand();
        command.data = data;

        mReceiver.notify(command);
    }

    @Test(expected = InvalidObjectException.class)
    public void invalidCommandDataLength() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[DATA_LENGTH + 1];
        command.data[0] = (byte) 0xff;

        mReceiver.notify(command);
        verify(mProcessor, times(0)).onDoorStatusNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void invalidCommandDataStatus() throws InvalidObjectException {
        final CpuCommand command = new CpuCommand();
        command.data = new byte[DATA_LENGTH];
        command.data[0] = INVALID_DATA;

        mReceiver.notify(command);
        verify(mProcessor, times(0)).onDoorStatusNotification(any());
    }
}
