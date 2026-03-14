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
public final class IvaCallHandlerFactoryTest {
    @Mock
    public ICallRequestSender mCallRequestSenderMock;

    public IvaCallHandlerFactory mAtlMiICACallHandlerFactory;

    @Before
    public void setUp() {
        mAtlMiICACallHandlerFactory = new IvaCallHandlerFactory(mCallRequestSenderMock);
    }

    @Test
    public void testCreateCallMaker() {
        assertThat(mAtlMiICACallHandlerFactory.createCallMaker(), instanceOf(IVACallMaker.class));
    }

    @Test
    public void testCreateCallCanceller() {
        assertThat(mAtlMiICACallHandlerFactory.createCallCanceller(),
                instanceOf(IVACallCanceler.class));
    }

    @Test
    public void testCreateCallStarter() {
        assertThat(mAtlMiICACallHandlerFactory.createCallStarter(), instanceOf(IVACallStarter.class));
    }

    @Test
    public void testCreateCallTerminator() {
        assertThat(mAtlMiICACallHandlerFactory.createCallTerminator(),
                instanceOf(IVACallTerminator.class));
    }
}
