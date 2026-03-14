/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CallFinalizerTest {

    @Test
    public void testOnCallEnded() {
        ICallRequestSender callRequestSender = Mockito.mock(ICallRequestSender.class);
        CallFinalizer finalizer = new CallFinalizer(callRequestSender);
        finalizer.onCallEnded();
        Mockito.verify(callRequestSender, Mockito.times(1))
                .sendCallRequest(ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.NO_ACTION);
    }
}
