/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public final class ECallTerminatorTest {
    @Mock
    private ICallRequestSender mCallRequestSenderMock;

    private ECallTerminator mECallTerminator;

    @Test
    public void testECallEnabled() {
        mECallTerminator = new ECallTerminator(mCallRequestSenderMock);
        assertTrue(mECallTerminator.terminateECall());
    }


    @Test(expected = NullPointerException.class)
    public void testNullArguments() {
        mECallTerminator = new ECallTerminator(null);
    }
}
