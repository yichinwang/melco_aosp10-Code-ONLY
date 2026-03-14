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
public class AssistCallStarterTest {
    @Mock
    private ICallRequestSender mCallRequestSenderMock;

    private AssistCallStarter mAssistCallStarter;

    @Before
    public void setUp() {
        mAssistCallStarter = new AssistCallStarter(mCallRequestSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void callRequestSenderIsNull() {
        mAssistCallStarter = new AssistCallStarter(null);
    }

    @Test
    public void testACallIsEnabled() {
        ECallRequest callRequest = ECallRequest.CALL_REQUEST_B_CALL;
        assertTrue(mAssistCallStarter.startAssistCall(callRequest));
        verify(mCallRequestSenderMock, times(1)).sendCallRequest(callRequest, ECallAction.START);
    }
}