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
public class IVACallTerminatorTest {
    @Mock
    private ICallRequestSender mICallRequestSenderMock;

    private IVACallTerminator mIVACallTerminator;

    @Before
    public void createIVACallTerminator() {
        mIVACallTerminator = new IVACallTerminator(mICallRequestSenderMock);
    }

    @Test
    public void testSendCallRequestCall() {
        mIVACallTerminator.terminateIVACall();

        verify(mICallRequestSenderMock, times(1))
                .sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.TERMINATE);
    }

    @Test
    public void testIVACallTerminatorAlwaysSuccess() {
        assertTrue(mIVACallTerminator.terminateIVACall());
    }
}
