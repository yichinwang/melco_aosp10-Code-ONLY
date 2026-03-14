/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.States.RejectWirelessOff;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({WirelessStateMachine.class, RejectWirelessOff.class})
public class WirelessStateMachineTest {
    @Mock private IWirelessState mInitialStateMock;

    @Mock private IWirelessState mFinalStateMock;

    @Mock private RejectWirelessOff mRejectWirelessOffMock;

    @Mock private WirelessContext mWirelessContextMock;

    @InjectMocks private WirelessStateMachine mWirelessStateMachine;

    @Before
    public void init() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        PowerMockito.mockStatic(RejectWirelessOff.class);
        mWirelessStateMachine.transitionTo(mInitialStateMock);
    }

    @Test
    public void onFotaUpdateStateChanged() {
        for (EFotaUpdateState state : EFotaUpdateState.values()) {
            mWirelessStateMachine.onFotaUpdateStateChanged(state);
            verify(mWirelessContextMock, times(1)).setFotaUpdateState(state);
        }
        verify(mInitialStateMock, times(EFotaUpdateState.values().length))
                .onFotaUpdateStateChanged();
    }

    @Test
    public void onAvailablityTypeChangedBtWifiTrue() {
        mWirelessStateMachine.onStateChanged(EAvailabilityType.BtWifiOnOff, true);
        verify(mInitialStateMock, times(1)).onInteractionStatusWirelessOn();
        verify(mInitialStateMock, times(0)).onInteractionStatusWirelessOff();
    }

    @Test
    public void onAvailablityTypeChangedBtWifiFalse() {
        mWirelessStateMachine.onStateChanged(EAvailabilityType.BtWifiOnOff, false);
        verify(mInitialStateMock, times(0)).onInteractionStatusWirelessOn();
        verify(mInitialStateMock, times(1)).onInteractionStatusWirelessOff();
    }

    @Test
    public void onAvailablityTypeIsNotChangedBtWifi() {
        mWirelessStateMachine.onStateChanged(EAvailabilityType.ScreenOnOff, false);
        verify(mInitialStateMock, times(0)).onInteractionStatusWirelessOn();
        verify(mInitialStateMock, times(0)).onInteractionStatusWirelessOff();
    }

    @Test
    public void transitionTo() {
        mWirelessStateMachine.transitionTo(mFinalStateMock);
        verify(mInitialStateMock, times(1)).onExit();
        verify(mFinalStateMock, times(1)).onEnter();
    }

    @Test
    public void onAppResume() {
        when(RejectWirelessOff.getInstance()).thenReturn(mRejectWirelessOffMock);
        mWirelessStateMachine.onAppResume();
        verify(mRejectWirelessOffMock).onEnter();
    }

    @Test
    public void onAppStart() {
        mWirelessStateMachine.onAppStart();
        verifyZeroInteractions(mFinalStateMock);
    }

    @Test
    public void onAppRestart() {
        mWirelessStateMachine.onAppRestart();
        verifyZeroInteractions(mFinalStateMock);
    }

    @Test
    public void onAppStop() {
        mWirelessStateMachine.onAppStop();
        verifyZeroInteractions(mRejectWirelessOffMock);
        verifyZeroInteractions(mFinalStateMock);
    }

    @Test
    public void transitionToStateIsNull() {
        mWirelessStateMachine.transitionTo(null);
        verifyZeroInteractions(mRejectWirelessOffMock);
        verifyZeroInteractions(mFinalStateMock);
    }

    @Test
    public void getContext() {
        assertEquals(mWirelessStateMachine.getContext(), mWirelessContextMock);
    }
}
