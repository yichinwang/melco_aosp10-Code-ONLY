/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.hamcrest.core.IsInstanceOf.instanceOf;
import static org.junit.Assert.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class AssistCallHandlerFactoryTest {
    @Mock
    private ICallRequestSender mICallRequestSenderMock;

    private AssistCallHandlerFactory mFactory;

    @Before
    public void setUp() {
        mFactory = new AssistCallHandlerFactory(mICallRequestSenderMock);
    }

    @Test
    public void createCallMaker() {
        assertThat(mFactory.createCallMaker(), instanceOf(AssistCallMaker.class));
    }

    @Test
    public void createCallStarter() {
        assertThat(mFactory.createCallStarter(), instanceOf(AssistCallStarter.class));
    }

    @Test
    public void createCallCanceller() {
        assertThat(mFactory.createCallCanceller(), instanceOf(AssistCallCanceller.class));
    }

    @Test
    public void createCallTerminator() {
        assertThat(mFactory.createCallTerminator(), instanceOf(AssistCallTerminator.class));
    }

}