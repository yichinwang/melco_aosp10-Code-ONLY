/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.IInternalVcpuSubscription;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.hamcrest.core.IsInstanceOf.instanceOf;
import static org.junit.Assert.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiECallHandlerFactoryTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiECallHandlerFactory mFactory;

    @Before
    public void setUp() {
        mFactory = new AtlHiECallHandlerFactory(mIpcManagerAdapterMock);
    }

    @Test
    public void createCallMaker() {
        assertThat(mFactory.createCallMaker(), instanceOf(AtlHiECallMaker.class));
    }

    @Test
    public void createCallCanceller() {
        assertThat(mFactory.createCallCanceller(), instanceOf(AtlHiECallCanceller.class));
    }

    @Test
    public void createCallTerminator() {
        assertThat(mFactory.createCallTerminator(), instanceOf(AtlHiECallTerminator.class));
    }

}