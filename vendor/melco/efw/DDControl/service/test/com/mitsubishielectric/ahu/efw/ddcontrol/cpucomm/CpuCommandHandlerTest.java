/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import static org.junit.Assert.*;
import static org.mockito.Mockito.spy;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

public class CpuCommandHandlerTest {
    @Mock private CpuNotificationReceiver receiverMock;

    private CpuCommandHandler uut;

    @Before
    public void setup() {
        uut = new CpuCommandHandler();
    }

    @Test
    public void subscriptionKeyTest() {
        uut.registerReceiver(0x8580, 0x8500, receiverMock);
        uut.registerReceiver(0x8584, 0, receiverMock);
        List<CpuCommand> requestList = uut.getRequestList();
        List<CpuCommand> subscriptionList = uut.getSubscriptionList();
        assertEquals(1, requestList.size());
        assertEquals(2, subscriptionList.size());

        assertEquals(0x85, requestList.get(0).cmd);
        assertEquals(0x00, requestList.get(0).subCmd);

        assertEquals(0x85, subscriptionList.get(0).cmd);
        assertEquals(0x84, subscriptionList.get(0).subCmd);

        assertEquals(0x85, subscriptionList.get(1).cmd);
        assertEquals(0x80, subscriptionList.get(1).subCmd);
    }

    @Test(expected = IllegalArgumentException.class)
    // Designate valid condition of calling receiver.notify method and calling as itself
    public void onReceiveCommandTest() throws RemoteException {
        int value = Integer.MAX_VALUE & 0xFFFF;

        CpuCommand command = new CpuCommand();
        command.cmd = value & 0xFF;
        command.subCmd = (value & 0xFF00) >> 8;

        CpuNotificationReceiver spyReceiver = spy(CpuNotificationReceiver.class);
        uut.registerReceiver(value, 0, spyReceiver);

        uut.onReceiveCmd(command);
        Mockito.verify(spyReceiver).notify(command);

        uut.onReceiveCmd(new CpuCommand());
        Mockito.verifyZeroInteractions(spyReceiver);
    }

    @Test(expected = IllegalArgumentException.class)
    public void onReceiveCmdWhenCommandDataIsNotNullTest() throws RemoteException {
        final CpuCommand cmd = new CpuCommand();

        final int value = Integer.MAX_VALUE & 0xFFFF;
        cmd.cmd = value & 0xFF;
        cmd.subCmd = (value & 0xFF00) >> 8;
        cmd.data = new byte[1];

        uut.onReceiveCmd(cmd);
    }
}
