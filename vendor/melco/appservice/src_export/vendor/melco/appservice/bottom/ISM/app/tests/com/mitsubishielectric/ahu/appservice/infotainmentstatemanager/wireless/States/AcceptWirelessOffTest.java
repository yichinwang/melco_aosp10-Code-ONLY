/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessStateMachine;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AcceptWirelessOffTest {

    @Mock private IWirelessStateMachine mMockWirelessStateMachine;

    @Mock private IConnectionManagerAdapter mMockConnectionManagerAdapter;

    @Before
    public void init() {
        AcceptWirelessOff.initInstance(mMockWirelessStateMachine);
    }

    @Test
    public void getInstance() {
        assertNotNull(AcceptWirelessOff.getInstance());
    }

    @Test
    public void onInteractionStatusWirelessOn() {
        WirelessOn.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        AcceptWirelessOff.getInstance().onInteractionStatusWirelessOn();
        verify(mMockWirelessStateMachine, times(1)).transitionTo(WirelessOn.getInstance());
    }

    @Test
    public void onInteractionStatusWirelessOff() {
        WirelessOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        AcceptWirelessOff.getInstance().onInteractionStatusWirelessOff();
        verify(mMockWirelessStateMachine, times(1)).transitionTo(WirelessOff.getInstance());
    }
}
