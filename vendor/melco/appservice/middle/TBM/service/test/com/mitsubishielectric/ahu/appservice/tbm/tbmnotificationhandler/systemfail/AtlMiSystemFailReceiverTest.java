/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AtlMiSystemFailReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private ISystemFailProcessor mListenerMock;

    @InjectMocks
    private AtlMiSystemFailReceiver uut;

    @Test
    public void nullCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0)).onSystemFail(any(EFailStatus.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0x0));
        uut.onCpuCommand(createCommand(0x1));
        uut.onCpuCommand(createCommand(0xFF));

        verify(mListenerMock, times(1)).onSystemFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        verify(mListenerMock, times(1)).onSystemFail(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mListenerMock, times(1)).onSystemFail(EFailStatus.DEFAULT);
    }

    private CpuCommand createCommand(int systemFailStatus) {
        CpuCommand command = new CpuCommand(0x40, 0x83, new byte[15]);
        command.data[14] = (byte) systemFailStatus;
        return command;
    }
}