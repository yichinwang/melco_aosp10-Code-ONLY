/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection;

import com.mitsubishielectric.ahu.appservice.tbm.ENetConnectionStatus;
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
public class AtlHiNetConnectionReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private INetConnectionProcessor mListenerMock;

    @InjectMocks
    private AtlHiNetConnectionReceiver uut;

    @Test
    public void nullCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0)).onNetConnection(any(ENetConnectionStatus.class));
    }

    @Test (expected = IllegalArgumentException.class)
    public void invalidCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);
        uut.onCpuCommand(createCommand(0xA));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0x0));
        uut.onCpuCommand(createCommand(0x1));
        uut.onCpuCommand(createCommand(0x2));
        uut.onCpuCommand(createCommand(0x3));
        uut.onCpuCommand(createCommand(0xFF));

        verify(mListenerMock, times(1)).onNetConnection(ENetConnectionStatus.NETCONN_STATUS_DEFAULT);
        verify(mListenerMock, times(1)).onNetConnection(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_FAILED);
        verify(mListenerMock, times(1)).onNetConnection(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_ONGOING);
        verify(mListenerMock, times(1)).onNetConnection(ENetConnectionStatus.NETCONN_STATUS_CONNECTED);
        verify(mListenerMock, times(1)).onNetConnection(ENetConnectionStatus.NETCONN_STATUS_NOT_CONNECTED);
    }

    private CpuCommand createCommand(int netConnectionStatus) {
        CpuCommand command = new CpuCommand(0x40, 0x83, new byte[23]);
        command.data[22] = (byte) netConnectionStatus;
        return command;
    }
}