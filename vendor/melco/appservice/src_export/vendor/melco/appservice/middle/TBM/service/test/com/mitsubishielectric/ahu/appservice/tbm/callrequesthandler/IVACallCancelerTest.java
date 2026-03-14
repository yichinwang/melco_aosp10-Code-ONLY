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
public class IVACallCancelerTest {
    @Mock
    private ICallRequestSender mICallRequestSenderMock;

    private IVACallCanceler mIVACallCanceler;

    @Before
    public void createIVACallCanceler() {
        mIVACallCanceler = new IVACallCanceler(mICallRequestSenderMock);
    }

    @Test
    public void testSendCallRequestCall() {
        mIVACallCanceler.cancelIVACall();

        verify(mICallRequestSenderMock, times(1)).sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL,
                ECallAction.CANCEL);
    }

    @Test
    public void testIVACallCancelingAlwaysSuccess() {
        assertTrue(mIVACallCanceler.cancelIVACall());
    }
}
