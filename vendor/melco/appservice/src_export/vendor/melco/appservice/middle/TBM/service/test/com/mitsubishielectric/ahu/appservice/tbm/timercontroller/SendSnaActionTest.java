/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;

import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class SendSnaActionTest {

    private ICallStateProcessor mICallStateProcessorMock = mock(ICallStateProcessor.class);

    private SendSnaAction mSendSnaAction;

    public SendSnaActionTest() {
        mSendSnaAction = new SendSnaAction(mICallStateProcessorMock);
    }

    @Test (expected =  NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new SendSnaAction(null);
    }

    @Test
    public void run() {
        mSendSnaAction.run();

        verify(mICallStateProcessorMock, times(1)).onCallState(
                ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);
        verifyNoMoreInteractions(mICallStateProcessorMock);
    }
}
