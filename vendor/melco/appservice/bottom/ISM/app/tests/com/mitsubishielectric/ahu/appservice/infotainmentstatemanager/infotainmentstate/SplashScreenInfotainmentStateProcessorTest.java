package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SplashScreenInfotainmentStateProcessorTest {
    @Mock IInfotainmentStateControl mInfotainmentStateControlMock;
    private SplashScreenInfotainmentStateProcessor uut;

    @Before
    public void init() {
        uut = new SplashScreenInfotainmentStateProcessor(mInfotainmentStateControlMock);
    }

    @Test
    public void onSplashscreenStateChanged() {
        uut.onSplashscreenStateChanged(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
        uut.onSplashscreenStateChanged(ESplashscreenState.SPLASH_SCREEN_NOT_DISPLAYED);
        uut.onSplashscreenStateChanged(ESplashscreenState.UNKNOWN);

        verify(mInfotainmentStateControlMock, times(1)).addState(EISState.Splash);
        verify(mInfotainmentStateControlMock, times(2)).removeState(EISState.Splash);
    }
}
