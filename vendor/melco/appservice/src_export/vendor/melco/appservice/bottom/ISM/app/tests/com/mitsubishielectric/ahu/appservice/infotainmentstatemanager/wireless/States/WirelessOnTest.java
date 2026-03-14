/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessContext;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.IWirelessStateMachine;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WirelessOnTest {

    @Mock private IWirelessStateMachine mMockWirelessStateMachine;

    @Mock private IConnectionManagerAdapter mMockConnectionManagerAdapter;

    @Mock private IWirelessContext mMockWirelessContext;

    @Before
    public void init() {
        WirelessOn.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
    }

    @Test
    public void getInstance() {
        assertNotNull(WirelessOn.getInstance());
    }

    @Test
    public void onEnter() {
        WirelessOn.getInstance().onEnter();
        verify(mMockConnectionManagerAdapter, times(1)).turnOnWireless();
    }

    @Test
    public void onInteractionStatusWirelessOff() {
        when(mMockWirelessStateMachine.getContext()).thenReturn(mMockWirelessContext);
        when(mMockWirelessContext.getFotaUpdateState()).thenReturn(EFotaUpdateState.NOT_AVAILABLE);

        WirelessOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        WirelessOn.getInstance().onInteractionStatusWirelessOff();
        verify(mMockWirelessStateMachine, times(1)).transitionTo(WirelessOff.getInstance());
    }

    @Test
    public void onInteractionStatusWirelessOffFotaUpdateUserOff() {
        when(mMockWirelessStateMachine.getContext()).thenReturn(mMockWirelessContext);
        when(mMockWirelessContext.getFotaUpdateState())
                .thenReturn(EFotaUpdateState.AVAILABLE_USER_OFF);

        BluetoothOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        WirelessOn.getInstance().onInteractionStatusWirelessOff();
        verify(mMockWirelessStateMachine, times(1)).transitionTo(BluetoothOff.getInstance());
    }
}
