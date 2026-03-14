/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate;

import static com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus.STATE_SOSCALL_NO_INDICATION;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AtlMiSosCallStateReceiverTest {

    private static final SOSCallStatus DEFAULT_SOS_STATUS = STATE_SOSCALL_NO_INDICATION;

    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private ISosCallStateProcessor mListenerMock;

    @InjectMocks
    private AtlMiSosCallStateReceiver uut;

    @Test
    public void nullCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0))
                .onSosCallState(any(SOSCallType.class), any(SOSCallStatus.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0x0));
        uut.onCpuCommand(createCommand(0x1));
        uut.onCpuCommand(createCommand(0x2));
        uut.onCpuCommand(createCommand(0x3));
        uut.onCpuCommand(createCommand(0x4));
        uut.onCpuCommand(createCommand(0x5));
        uut.onCpuCommand(createCommand(0x7));

        verify(mListenerMock, times(1)).onSosCallState(
                SOSCallType.TYPE_SOSCALL_INITIALIZATION, DEFAULT_SOS_STATUS);
        verify(mListenerMock, times(1)).onSosCallState(
                SOSCallType.TYPE_SOSCALL_NO_ACTIVE_SOS_CALL, DEFAULT_SOS_STATUS);
        verify(mListenerMock, times(1)).onSosCallState(
                SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL, DEFAULT_SOS_STATUS);
        verify(mListenerMock, times(1)).onSosCallState(
                SOSCallType.TYPE_SOSCALL_AUTOMATIC_SOS_CALL, DEFAULT_SOS_STATUS);
        verify(mListenerMock, times(1)).onSosCallState(
                SOSCallType.TYPE_SOSCALL_CALLBACK_SOS_CALL, DEFAULT_SOS_STATUS);
        verify(mListenerMock, times(1)).onSosCallState(
                SOSCallType.TYPE_SOSCALL_CALLBACK_WAIT, DEFAULT_SOS_STATUS);
        verify(mListenerMock, times(1)).onSosCallState(
                SOSCallType.TYPE_SOSCALL_SNA, DEFAULT_SOS_STATUS);
    }

    private CpuCommand createCommand(int sosCallType) {
        CpuCommand command = new CpuCommand(0x40, 0x81, new byte[13]);
        command.data[12] = (byte) sosCallType;
        return command;
    }
}
