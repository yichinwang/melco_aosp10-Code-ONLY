/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class CpuComAdapterTest {

    @Mock
    private CpuCommandAbstractHandler mCpuCommandAbstractHandler;
    @Mock
    private CpuComManager mCpuComManager;

    @InjectMocks
    private CpuComAdapter mCpuComAdapter;

    @Test (expected = NullPointerException.class)
    public void CpuComAdapterNullArg1() {
        // when
        new CpuComAdapter(null, mCpuComManager);
    }

    @Test (expected = NullPointerException.class)
    public void CpuComAdapterNullArg2() {
        // when
        new CpuComAdapter( mCpuCommandAbstractHandler, null);
    }

    @Test
    public void registerCallbacks() {
        // given
        List<CpuCommand> givenSubscriptionListMock = Arrays.asList(new CpuCommand(1, 1, null),
                new CpuCommand(2, 2, null));

        // action
        when(mCpuCommandAbstractHandler.getSubscriptionList()).
                thenReturn(givenSubscriptionListMock);

        // when
        mCpuComAdapter.registerCallbacks();

        // then
        verify(mCpuComManager, times(1)).subscribeListCB(givenSubscriptionListMock,
                mCpuCommandAbstractHandler);
    }

    @Test
    public void unregisterCallbacks() {
        // given
        List<CpuCommand> givenSubscriptionListMock = Arrays.asList(new CpuCommand(1, 1, null),
                new CpuCommand(2, 2, null));

        // action
        when(mCpuCommandAbstractHandler.getSubscriptionList()).
                thenReturn(givenSubscriptionListMock);

        // when
        mCpuComAdapter.unregisterCallbacks();

        // then
        verify(mCpuComManager, times(1)).unsubscribeListCB(givenSubscriptionListMock,
                mCpuCommandAbstractHandler);
    }

    @Test
    public void testSendCmd() {
        CpuCommand command = new CpuCommand();
        mCpuComAdapter.sendCommand(command);
        verifyZeroInteractions(mCpuComManager);

        mCpuComAdapter.updateCpuComAvailability(true);
        mCpuComAdapter.sendCommand(command);
        verify(mCpuComManager, times(1)).sendCmd(command);
    }
}
