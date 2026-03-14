/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;

import com.mitsubishielectric.ahu.appservice.tbm.EDataTXStatus;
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
public class AtlHiDataTxReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private IDataTxProcessor mListenerMock;

    @InjectMocks
    private AtlHiDataTxReceiver uut;

    @Test
    public void nullCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0)).onDataTx(any(EDataTXStatus.class));
    }

    @Test (expected = IllegalArgumentException.class)
    public void invalidCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0xFF));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0x0));
        uut.onCpuCommand(createCommand(0x1));
        uut.onCpuCommand(createCommand(0x2));
        uut.onCpuCommand(createCommand(0x3));

        verify(mListenerMock, times(1)).onDataTx(EDataTXStatus.DATATX_STATUS_FAIL);
        verify(mListenerMock, times(1)).onDataTx(EDataTXStatus.DATATX_STATUS_IDLE);
        verify(mListenerMock, times(1)).onDataTx(EDataTXStatus.DATATX_STATUS_ONGOING);
        verify(mListenerMock, times(1)).onDataTx(EDataTXStatus.DATATX_STATUS_SNA);
    }

    private CpuCommand createCommand(int datatxStatus) {
        CpuCommand command = new CpuCommand(0x40, 0x83, new byte[6]);
        command.data[5] = (byte) datatxStatus;
        return command;
    }
}