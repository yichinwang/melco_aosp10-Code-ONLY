/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class NoCallHandlerTest {

    @Test
    public void testOnCallStateChanged() {
        ICallFinalizer finalizer = Mockito.mock(ICallFinalizer.class);
        NoCallHandler noCallHandler = new NoCallHandler(finalizer);

        noCallHandler.resetCallRequest();
        Mockito.verify(finalizer, Mockito.times(1)).onCallEnded();
    }
}
