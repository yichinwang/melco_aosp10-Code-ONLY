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
public class IVACallMakerTest {
    @Mock
    private ICallRequestSender mICallRequestSenderMock;

    private IVACallMaker mIVACallMaker;

    @Before
    public void createIVACallMaker() {
        mIVACallMaker = new IVACallMaker(mICallRequestSenderMock);
    }

    @Test
    public void testSendCallRequestCall() {
        mIVACallMaker.makeIVACall();

        verify(mICallRequestSenderMock, times(1))
                .sendCallRequest(ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.INIZIATE);
    }

    @Test
    public void testIVACallMakerAlwaysSuccess() {
        assertTrue(mIVACallMaker.makeIVACall());
    }
}
