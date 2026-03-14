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

import static org.hamcrest.core.IsInstanceOf.instanceOf;
import static org.junit.Assert.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiAssistCallHandlerFactoryTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiAssistCallHandlerFactory mFactory;

    @Before
    public void setUp() {
        mFactory = new AtlHiAssistCallHandlerFactory(mIpcManagerAdapterMock);
    }

    @Test
    public void createCallMaker() {
        assertThat(mFactory.createCallMaker(), instanceOf(AtlHiAssistCallMaker.class));
    }

    @Test
    public void createCallStarter() {
        assertThat(mFactory.createCallStarter(), instanceOf(AtlHiAssistCallStarter.class));
    }

    @Test
    public void createCallCanceller() {
        assertThat(mFactory.createCallCanceller(), instanceOf(AtlHiAssistCallCanceller.class));
    }

    @Test
    public void createCallTerminator() {
        assertThat(mFactory.createCallTerminator(), instanceOf(AtlHiAssistCallTerminator.class));
    }

}