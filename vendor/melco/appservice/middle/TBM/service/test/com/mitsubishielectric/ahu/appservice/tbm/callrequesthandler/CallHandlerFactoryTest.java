/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IArchitectureProvider;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ICallRequestSender;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.hamcrest.core.IsInstanceOf.instanceOf;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CallHandlerFactoryTest {
    @Mock
    private IArchitectureProvider mArchitectureProviderMock;
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;
    @Mock
    private ICallRequestSender mCallRequestSenderMock;

    private CallHandlerFactory mFactory;

    @Test(expected = NullPointerException.class)
    public void architectureProviderIsNull() {
        mFactory = new CallHandlerFactory(null, mIpcManagerAdapterMock, mCallRequestSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void ipcManagerAdapterIsNull() {
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, null, mCallRequestSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void callRequestIsNull() {
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock, null);
    }

    @Test
    public void getAtlHiAssistCallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_HI;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertThat(mFactory.getAssistCallHandlerFactory(), instanceOf(AtlHiAssistCallHandlerFactory.class));
    }

    @Test
    public void getAtlMiAssistCallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_MI;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertThat(mFactory.getAssistCallHandlerFactory(), instanceOf(AssistCallHandlerFactory.class));
    }

    @Test
    public void getInvalidAssistCallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_LO;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertNull(mFactory.getAssistCallHandlerFactory());
    }

    @Test
    public void getAtlHiECallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_HI;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertThat(mFactory.getECallHandlerFactory(), instanceOf(AtlHiECallHandlerFactory.class));
    }

    @Test
    public void getAtlMiECallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_MI;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertThat(mFactory.getECallHandlerFactory(), instanceOf(ECallHandlerFactory.class));
    }

    @Test
    public void getInvalidECallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_LO;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertNull(mFactory.getECallHandlerFactory());
    }

    @Test
    public void getAtlHiIVACallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_HI;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertThat(mFactory.getIVACallHandlerFactory(),
                instanceOf(AtlHiIVACallHandlerFactory.class));
    }

    @Test
    public void getAtlMiIVACallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_MI;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertThat(mFactory.getIVACallHandlerFactory(),
                instanceOf(IvaCallHandlerFactory.class));
    }

    @Test
    public void getInvalidIVACallHandlerFactory() {
        EArchitectureType architecture = EArchitectureType.ATL_LO;
        when(mArchitectureProviderMock.getArchitecture()).thenReturn(architecture);
        mFactory = new CallHandlerFactory(mArchitectureProviderMock, mIpcManagerAdapterMock,
                mCallRequestSenderMock);
        assertNull(mFactory.getIVACallHandlerFactory());
    }
}
