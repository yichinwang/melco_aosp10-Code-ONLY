/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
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
public class BluetoothOffTest {
    @Mock private IWirelessStateMachine mMockWirelessStateMachine;

    @Mock private IConnectionManagerAdapter mMockConnectionManagerAdapter;

    @Mock private IWirelessContext mMockWirelessContext;

    @Before
    public void init() {
        BluetoothOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
    }

    @Test
    public void getInstance() {
        assertNotNull(BluetoothOff.getInstance());
    }

    @Test
    public void onEnter() {
        BluetoothOff.getInstance().onEnter();
        verify(mMockConnectionManagerAdapter, times(1)).turnOffBluetooth();
    }

    @Test
    public void onInteractionStatusWirelessOn() {
        WirelessOn.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        BluetoothOff.getInstance().onInteractionStatusWirelessOn();
        verify(mMockWirelessStateMachine, times(1)).transitionTo(WirelessOn.getInstance());
    }

    @Test
    public void onFotaUpdateFinished() {
        when(mMockWirelessStateMachine.getContext()).thenReturn(mMockWirelessContext);
        when(mMockWirelessContext.getFotaUpdateState()).thenReturn(EFotaUpdateState.FINISHED);
        WirelessOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        BluetoothOff.getInstance().onFotaUpdateStateChanged();
        verify(mMockWirelessStateMachine, times(1)).transitionTo(WirelessOff.getInstance());
    }

    @Test
    public void onFotaUpdateNotAvailable() {
        when(mMockWirelessStateMachine.getContext()).thenReturn(mMockWirelessContext);
        when(mMockWirelessContext.getFotaUpdateState()).thenReturn(EFotaUpdateState.NOT_AVAILABLE);
        WirelessOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        BluetoothOff.getInstance().onFotaUpdateStateChanged();
        verify(mMockWirelessStateMachine, times(1)).transitionTo(WirelessOff.getInstance());
    }

    @Test
    public void onFotaUpdateAvailable() {
        when(mMockWirelessStateMachine.getContext()).thenReturn(mMockWirelessContext);
        when(mMockWirelessContext.getFotaUpdateState()).thenReturn(EFotaUpdateState.AVAILABLE);
        WirelessOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        BluetoothOff.getInstance().onFotaUpdateStateChanged();
        verify(mMockWirelessStateMachine, times(0)).transitionTo(WirelessOff.getInstance());
    }

    @Test
    public void onFotaUpdateAvailableUserOff() {
        when(mMockWirelessStateMachine.getContext()).thenReturn(mMockWirelessContext);
        when(mMockWirelessContext.getFotaUpdateState())
                .thenReturn(EFotaUpdateState.AVAILABLE_USER_OFF);
        WirelessOff.initInstance(mMockWirelessStateMachine, mMockConnectionManagerAdapter);
        BluetoothOff.getInstance().onFotaUpdateStateChanged();
        verify(mMockWirelessContext).getFotaUpdateState();
        verify(mMockWirelessStateMachine, times(0)).transitionTo(WirelessOff.getInstance());
    }
}
