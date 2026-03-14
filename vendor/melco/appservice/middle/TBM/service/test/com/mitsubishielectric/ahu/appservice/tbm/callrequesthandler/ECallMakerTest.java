/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public final class ECallMakerTest {
    @Mock
    private ICallRequestSender mCallRequestSenderMock;

    private ECallMaker mECallMaker;

    @Test
    public void testMakeECall() {
        mECallMaker = new ECallMaker(mCallRequestSenderMock);
        assertTrue(mECallMaker.makeECall());
    }

    @Test(expected = NullPointerException.class)
    public void testNullArguments() {
        mECallMaker = new ECallMaker(null);
    }
}
