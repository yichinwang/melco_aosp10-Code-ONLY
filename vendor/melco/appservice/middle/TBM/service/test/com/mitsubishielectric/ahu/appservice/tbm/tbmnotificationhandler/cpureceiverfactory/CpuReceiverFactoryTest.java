/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IArchitectureProvider;

import org.junit.Test;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CpuReceiverFactoryTest {

    private IArchitectureProvider mIArchitectureProviderMock = mock(IArchitectureProvider.class);

    private CpuReceiverFactory mCpuReceiverFactory;

    public void initCpuReceiverFactoryClass() {
        mCpuReceiverFactory = new CpuReceiverFactory(mIArchitectureProviderMock);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new CpuReceiverFactory(null);
    }

    @Test
    public void createCpuComReceiverForAtlHi() {
        when(mIArchitectureProviderMock.getArchitecture()).thenReturn(EArchitectureType.ATL_HI);
        initCpuReceiverFactoryClass();

        assertThat(mCpuReceiverFactory.getCpuReceiverFactory(),
                instanceOf(AtlHiCpuReceiverFactory.class));
    }

    @Test
    public void createCpuComReceiverForAtlMi() {
        when(mIArchitectureProviderMock.getArchitecture()).thenReturn(EArchitectureType.ATL_MI);
        initCpuReceiverFactoryClass();

        assertThat(mCpuReceiverFactory.getCpuReceiverFactory(),
                instanceOf(AtlMiCpuReceiverFactory.class));
    }

    @Test
    public void createCpuComReceiverForAtlLo() {
        when(mIArchitectureProviderMock.getArchitecture()).thenReturn(EArchitectureType.ATL_LO);
        initCpuReceiverFactoryClass();

        assertNull(mCpuReceiverFactory.getCpuReceiverFactory());
    }

    @Test
    public void createCpuComReceiverForPnet() {
        when(mIArchitectureProviderMock.getArchitecture()).thenReturn(EArchitectureType.PNET);
        initCpuReceiverFactoryClass();

        assertThat(mCpuReceiverFactory.getCpuReceiverFactory(),
                instanceOf(PNetCpuReceiverFactory.class));
    }

    @Test
    public void createCpuComReceiverForCusw() {
        when(mIArchitectureProviderMock.getArchitecture()).thenReturn(EArchitectureType.CUSW);
        initCpuReceiverFactoryClass();

        assertNull(mCpuReceiverFactory.getCpuReceiverFactory());
    }

    @Test
    public void createCpuComReceiverForUnknown() {
        when(mIArchitectureProviderMock.getArchitecture()).thenReturn(EArchitectureType.UNKNOWN);
        initCpuReceiverFactoryClass();

        assertNull(mCpuReceiverFactory.getCpuReceiverFactory());
    }

}
