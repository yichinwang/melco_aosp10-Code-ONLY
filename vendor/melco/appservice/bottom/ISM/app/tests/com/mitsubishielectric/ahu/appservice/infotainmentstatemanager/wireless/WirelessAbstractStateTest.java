/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WirelessAbstractStateTest {
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private WirelessAbstractState mWirelessAbstractStateMock;

    @Mock private IWirelessStateMachine mStateMachineMock;

    @Mock private IWirelessState mIWirelessStateMock;

    private static final class WirelessConcreteState extends WirelessAbstractState {
        WirelessConcreteState(IWirelessStateMachine stateMachine) {
            super(stateMachine);
        }
    }

    @InjectMocks private WirelessConcreteState mWirelessConcreteState;

    @Test
    public void transitionTo() {
        mWirelessConcreteState.transitionTo(mIWirelessStateMock);
        verify(mStateMachineMock).transitionTo(mIWirelessStateMock);
    }

    @Test
    public void onEnter() {
        mWirelessAbstractStateMock.onEnter();
        verify(mWirelessAbstractStateMock).onEnter();
    }

    @Test
    public void onExit() {
        mWirelessAbstractStateMock.onExit();
        verify(mWirelessAbstractStateMock).onExit();
    }

    @Test
    public void stateName() {
        assertEquals(
                mWirelessAbstractStateMock.getClass().getSimpleName(),
                mWirelessAbstractStateMock.stateName());
        verify(mWirelessAbstractStateMock).stateName();
    }

    @Test
    public void onInteractionStatusWirelessOn() {
        mWirelessAbstractStateMock.onInteractionStatusWirelessOn();
        verify(mWirelessAbstractStateMock).onInteractionStatusWirelessOn();
    }

    @Test
    public void onInteractionStatusWirelessOff() {
        mWirelessAbstractStateMock.onInteractionStatusWirelessOff();
        verify(mWirelessAbstractStateMock).onInteractionStatusWirelessOff();
    }

    @Test
    public void onFotaUpdateStateChanged() {
        mWirelessAbstractStateMock.onFotaUpdateStateChanged();
        verify(mWirelessAbstractStateMock).onFotaUpdateStateChanged();
    }
}
