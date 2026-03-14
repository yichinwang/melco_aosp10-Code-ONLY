package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class MmiOffInfotainmentStateProcessorTest {
    @Mock IInfotainmentStateControl mInfotainmentStateControlMock;
    private MmiOffInfotainmentStateProcessor uut;

    @Before
    public void init() {
        uut = new MmiOffInfotainmentStateProcessor(mInfotainmentStateControlMock);
    }

    @Test
    public void onStateChanged() {
        uut.onStateChanged(EAvailabilityType.UserOnOff, false);
        uut.onStateChanged(EAvailabilityType.UserOnOff, true);
        uut.onStateChanged(EAvailabilityType.BtWifiOnOff, true);
        uut.onStateChanged(EAvailabilityType.BtWifiOnOff, false);
        uut.onStateChanged(EAvailabilityType.ScreenOnOff, true);
        uut.onStateChanged(EAvailabilityType.ScreenOnOff, false);

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.MMI_OFF);
        verify(mInfotainmentStateControlMock, times(1)).removeState(EISState.MMI_OFF);
    }
}
