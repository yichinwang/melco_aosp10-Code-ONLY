/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static junit.framework.TestCase.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public final class ECallCancellerTest {
    @Mock
    private ICallRequestSender mCallRequestSenderMock;

    private ECallCanceller mECallCanceller;

    @Test
    public void testECallCancellingSuccessful() {
        mECallCanceller = new ECallCanceller(mCallRequestSenderMock);
        assertTrue(mECallCanceller.cancelECall());
        verify(mCallRequestSenderMock, times(1))
                .sendCallRequest(ECallRequest.CALL_REQUEST_E_CALL, ECallAction.CANCEL);
    }

    @Test(expected = NullPointerException.class)
    public void testNullArguments() {
        mECallCanceller = new ECallCanceller(null);
    }
}
