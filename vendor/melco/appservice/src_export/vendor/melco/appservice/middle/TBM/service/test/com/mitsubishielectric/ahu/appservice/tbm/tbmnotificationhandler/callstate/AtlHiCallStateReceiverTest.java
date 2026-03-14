/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiCallStateReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private ICallStateProcessor mListenerMock;

    @InjectMocks
    private AtlHiCallStateReceiver uut;

    @Test
    public void invalidCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0)).onCallState(any(ECallType.class), any(ECallStatus.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0x0, 0x0));
        uut.onCpuCommand(createCommand(0x0, 0xA));
        uut.onCpuCommand(createCommand(0x1, 0x1));
        uut.onCpuCommand(createCommand(0x2, 0x2));
        uut.onCpuCommand(createCommand(0x3, 0x3));
        uut.onCpuCommand(createCommand(0x3, 0x4));
        uut.onCpuCommand(createCommand(0x3, 0x5));
        uut.onCpuCommand(createCommand(0x3, 0x6));
        uut.onCpuCommand(createCommand(0x7, 0x7));
        uut.onCpuCommand(createCommand(0x7, 0x8));
        uut.onCpuCommand(createCommand(0x7, 0x9));
        uut.onCpuCommand(createCommand(0x7, 0xB));
        uut.onCpuCommand(createCommand(0x7, 0xF));
        uut.onCpuCommand(createCommand(0x4, 0xF));
        uut.onCpuCommand(createCommand(0x5, 0xF));
        uut.onCpuCommand(createCommand(0x6, 0xF));

        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_MENU);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ACNCALL, ECallStatus.STATE_CALL_DIALING);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_ATTEMPT_FAIL);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_FAIL);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_CALL_ENDED);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_CALLBACK_WAIT);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_INCOMING_CALL);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_LOADING);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_SNA);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ASSIST_2, ECallStatus.STATE_CALL_SNA);
        verify(mListenerMock, times(1)).onCallState(ECallType.TYPE_CALL_ASSIST_3, ECallStatus.STATE_CALL_SNA);
    }

    private CpuCommand createCommand(int callType, int callState) {
        CpuCommand command = new CpuCommand(0x40, 0x81, new byte[4]);
        command.data[1] = (byte)callState;
        command.data[2] = (byte)callType;
        return command;
    }
}
