/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.assertThat;

@RunWith(MockitoJUnitRunner.class)
public final class AtlHiIVACallHandlerFactoryTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapter;

    private AtlHiIVACallHandlerFactory mAtlHiIVACallHandlerFactory;

    @Before
    public void setUp() {
        mAtlHiIVACallHandlerFactory = new AtlHiIVACallHandlerFactory(mIpcManagerAdapter);
    }

    @Test
    public void testCreateCallMaker() {
        assertThat(mAtlHiIVACallHandlerFactory.createCallMaker(),
                instanceOf(AtlHiIVACallMaker.class));
    }

    @Test
    public void testCreateCallStarter() {
        assertThat(mAtlHiIVACallHandlerFactory.createCallStarter(),
                instanceOf(AtlHiIVACallStarter.class));
    }

    @Test
    public void testCreateCallCanceller() {
        assertThat(mAtlHiIVACallHandlerFactory.createCallCanceller(),
                instanceOf(AtlHiIVACallCanceler.class));
    }

    @Test
    public void testCreateCallTerminator() {
        assertThat(mAtlHiIVACallHandlerFactory.createCallTerminator(),
                instanceOf(AtlHiIVACallTerminator.class));
    }
}
