/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class AssistCallTerminatorTest {
    @Mock
    private ICallRequestSender mCallRequestSenderMock;

    private AssistCallTerminator mAssistCallTerminator;

    @Before
    public void setUp() {
        mAssistCallTerminator = new AssistCallTerminator(mCallRequestSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void callRequestSenderIsNull() {
        mAssistCallTerminator = new AssistCallTerminator(null);
    }

    @Test
    public void testACallIsEnabled() {
        ECallRequest callRequest = ECallRequest.CALL_REQUEST_B_CALL;
        assertTrue(mAssistCallTerminator.terminateAssistCall(callRequest));
        verify(mCallRequestSenderMock, times(1)).sendCallRequest(callRequest, ECallAction.TERMINATE);
    }
}