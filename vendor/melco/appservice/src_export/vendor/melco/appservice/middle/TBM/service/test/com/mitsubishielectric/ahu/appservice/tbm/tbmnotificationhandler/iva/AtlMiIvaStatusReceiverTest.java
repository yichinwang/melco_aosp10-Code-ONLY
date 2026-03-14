/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public final class AtlMiIvaStatusReceiverTest {
    private final static int CMD = 0x40;
    private final static int SUB_CMD = 0x81;
    private final static int IVA_CMD_POSITION = 5;

    @Mock
    private IIvaStatusProcessor mProcessorMock;

    @Mock
    private ICpuCommandValidator mValidatorMock;

    private AtlMiIvaStatusReceiver mReceiver;

    @Before
    public void setUp() {
        mReceiver = new AtlMiIvaStatusReceiver(mProcessorMock, mValidatorMock);
    }

    @Test
    public void invalidCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        mReceiver.onCpuCommand(null);
        verify(mProcessorMock, times(0)).onIvaStatusChanged(any(ECallType.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        mReceiver.onCpuCommand(createCommand(0x0));
        mReceiver.onCpuCommand(createCommand(0x1));
        mReceiver.onCpuCommand(createCommand(0x3));

        verify(mProcessorMock, times(1)).onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
        verify(mProcessorMock, times(1)).onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
        verify(mProcessorMock, times(1)).onIvaStatusChanged(ECallType.TYPE_CALL_SNA);
    }

    @Test
    public void testIgnoredCommand() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);
        mReceiver.onCpuCommand(createCommand(0x2));
        verify(mProcessorMock, times(0)).onIvaStatusChanged(any(ECallType.class));
    }

    private CpuCommand createCommand(int callType) {
        CpuCommand command = new CpuCommand(CMD, SUB_CMD, new byte[IVA_CMD_POSITION + 1]);
        command.data[IVA_CMD_POSITION] = (byte) callType;
        return command;
    }
}
