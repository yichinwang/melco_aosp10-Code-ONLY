/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiProvisioningReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private IProvisioningProcessor mListenerMock;

    @InjectMocks
    private AtlHiProvisioningReceiver uut;

    @Test
    public void invalidCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0)).onProvisioning(any(Boolean.class), any(ECallType.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0, 0));
        uut.onCpuCommand(createCommand(1, 0));
        uut.onCpuCommand(createCommand(256, 0));

        verify(mListenerMock, times(1)).onProvisioning(true, ECallType.TYPE_CALL_NO_CALL);
        verify(mListenerMock, times(2)).onProvisioning(false, ECallType.TYPE_CALL_NO_CALL);

        uut.onCpuCommand(createCommand(0, 1));
        uut.onCpuCommand(createCommand(0, 2));
        uut.onCpuCommand(createCommand(0, 3));
        uut.onCpuCommand(createCommand(0, 4));
        uut.onCpuCommand(createCommand(0, 5));
        uut.onCpuCommand(createCommand(0, 6));
        uut.onCpuCommand(createCommand(0, 7));

        verify(mListenerMock, times(1)).onProvisioning(false, ECallType.TYPE_CALL_ECALL);
        verify(mListenerMock, times(1)).onProvisioning(false, ECallType.TYPE_CALL_ACNCALL);
        verify(mListenerMock, times(1)).onProvisioning(false, ECallType.TYPE_CALL_ASSIST);
        verify(mListenerMock, times(1)).onProvisioning(false, ECallType.TYPE_CALL_ASSIST_1);
        verify(mListenerMock, times(1)).onProvisioning(false, ECallType.TYPE_CALL_ASSIST_2);
        verify(mListenerMock, times(1)).onProvisioning(false, ECallType.TYPE_CALL_ASSIST_3);
        verify(mListenerMock, times(1)).onProvisioning(false, ECallType.TYPE_CALL_SNA);
    }

    private CpuCommand createCommand(int provisioning, int callType) {
        final int cmd = 0x40;
        final int cmdType = 0x82;
        final int provisioningPosition = 24;
        final int callTypePosition = 2;

        CpuCommand command = new CpuCommand(cmd, cmdType, new byte[provisioningPosition + 1]);
        command.data[provisioningPosition] = (byte) provisioning;
        command.data[callTypePosition] = (byte) callType;

        return command;
    }
}