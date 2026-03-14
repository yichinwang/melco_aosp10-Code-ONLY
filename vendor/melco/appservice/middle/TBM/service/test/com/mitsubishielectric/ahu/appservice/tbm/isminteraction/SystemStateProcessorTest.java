/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class SystemStateProcessorTest {
    @Mock
    ISystemStateProcessorListener listener1;

    @Mock
    ISystemStateProcessorListener listener2;

    @Test
    public void onSystemStateChange() {
        List<ISystemStateProcessorListener> listeners = new ArrayList<>();
        listeners.add(listener1);
        listeners.add(listener2);
        SystemStateProcessor uut = new SystemStateProcessor(listeners);
        uut.onSystemStateChange(ESystemState.IDLE);
        uut.onSystemStateChange(ESystemState.BENCH);
        verify(listener1, times(1)).onSystemStateChanged(ESystemState.IDLE);
        verify(listener2, times(1)).onSystemStateChanged(ESystemState.IDLE);
        verify(listener1, times(1)).onSystemStateChanged(ESystemState.BENCH);
        verify(listener2, times(1)).onSystemStateChanged(ESystemState.BENCH);
    }

    @Test(expected = NullPointerException.class)
    public void invalidListenerListTest() {
        SystemStateProcessor uut = new SystemStateProcessor(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidListenerTest() {
        List<ISystemStateProcessorListener> listeners = new ArrayList<>();
        listeners.add(listener1);
        listeners.add(listener2);
        listeners.add(null);
        SystemStateProcessor uut = new SystemStateProcessor(listeners);
    }
}